package com.ohm.campaign;

import com.ohm.OhmMod;
import com.ohm.combat.Technique;
import com.ohm.entity.Devorador;
import com.ohm.entity.Rastejante;
import com.ohm.entity.Seat;
import com.ohm.entity.Survivor;
import com.ohm.net.Payloads;
import com.ohm.profile.OhmProfile;
import com.ohm.registry.OhmAttachments;
import com.ohm.registry.OhmEntities;
import com.ohm.registry.OhmItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Autoridade do servidor sobre o Capítulo Zero: estágios, marcos idempotentes, gatilhos
 * por posição, falas contextuais e checkpoints. O cliente só pede; aqui se decide.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Journey {
    /** Ticks até a entrada do Devorador após o reencontro na clareira. */
    private static final int BOSS_DELAY = 70, BOSS_CINE = 330;
    private static final Map<UUID, Integer> bossTimer = new HashMap<>();

    private Journey() {}

    static {
        // Falas do confronto, disparadas pelo próprio Devorador.
        Devorador.onPhase2 = dv -> near(dv, sp -> say(sp, 0, "ohm.npc.hale", "ohm.fala.boss.fase2"));
        Devorador.onFirstOrganHit = dv -> near(dv, sp -> say(sp, 1, "", "ohm.dica.boss.orgao"));
        Devorador.onHealing = dv -> near(dv, sp -> say(sp, 0, "ohm.npc.tessa", "ohm.fala.boss.cura"));
    }

    private static void near(Entity e, java.util.function.Consumer<ServerPlayer> f) {
        if (e.level() instanceof ServerLevel lvl) {
            for (ServerPlayer sp : lvl.getPlayers(p -> p.distanceTo(e) < 64)) f.accept(sp);
        }
    }

    public static JourneyData data(ServerPlayer sp) {
        return sp.getData(OhmAttachments.JOURNEY);
    }

    public static void set(ServerPlayer sp, JourneyData d) {
        sp.setData(OhmAttachments.JOURNEY, d);
        sync(sp);
    }

    public static void sync(ServerPlayer sp) {
        PacketDistributor.sendToPlayer(sp, new Payloads.Journey(data(sp), sp.getData(OhmAttachments.RESONANCE)));
    }

    public static void say(ServerPlayer sp, int kind, String speaker, String line) {
        PacketDistributor.sendToPlayer(sp, new Payloads.Say(kind, speaker, line));
    }

    private static ServerLevel eldhollow(ServerPlayer sp) {
        return sp.server.getLevel(Layout.ELDHOLLOW);
    }

    // ------------------------------------------------------------------ ações do cliente
    public static void onAction(ServerPlayer sp, String action, int arg) {
        JourneyData d = data(sp);
        OhmMod.LOGGER.info("[OHM] ação {} no estágio {}", action, d.stage());
        switch (action) {
            case "start" -> {
                if (d.stage() == JourneyData.NONE) {
                    begin(sp);
                } else if (d.stage() == JourneyData.CREATION) {
                    seat(sp);
                    PacketDistributor.sendToPlayer(sp, new Payloads.Cine("creation"));
                }
            }
            case "opening_done" -> set(sp, d.with(JourneyData.F_OPENING_SEEN));
            case "ride_done" -> {
                if (d.stage() == JourneyData.RIDE) {
                    wake(sp, false);
                }
            }
            case "skip" -> {
                if (d.stage() == JourneyData.RIDE) {
                    wake(sp, true);
                }
            }
            case "technique" -> Technique.use(sp);
            case "city_gate" -> {
                // O portão de Havenfall se abre durante a cena de chegada (só depois da vitória).
                ServerLevel lvl = eldhollow(sp);
                if (lvl != null && d.has(JourneyData.F_BOSS_DEFEATED) && !HavenfallBuilder.gateOpen(lvl)) {
                    HavenfallBuilder.openGate(lvl);
                    lvl.playSound(null, Layout.HAVENFALL_X + 1, Layout.GROUND + 2, HavenfallBuilder.cz(),
                            net.minecraft.sounds.SoundEvents.WOODEN_DOOR_OPEN, net.minecraft.sounds.SoundSource.BLOCKS, 2f, 0.5f);
                }
            }
            default -> OhmMod.LOGGER.debug("[OHM] ação ignorada: {}", action);
        }
    }

    public static void onSaveProfile(ServerPlayer sp, OhmProfile p) {
        JourneyData d = data(sp);
        if (d.stage() != JourneyData.CREATION) {
            return; // confirmação única: repetir não altera perfil nem concede nada
        }
        OhmProfile clean = p.sanitized().asConfirmed();
        sp.setData(OhmAttachments.PROFILE, clean);
        PacketDistributor.sendToAllPlayers(new Payloads.ProfileSync(sp.getUUID(), clean));
        set(sp, d.stage(JourneyData.RIDE));
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine("ride"));
        OhmMod.LOGGER.info("[OHM] Perfil confirmado: {} ({})", clean.name(), clean.race().id);
    }

    // ------------------------------------------------------------------ etapas
    private static void begin(ServerPlayer sp) {
        ServerLevel lvl = eldhollow(sp);
        if (lvl == null) {
            OhmMod.LOGGER.error("[OHM] Dimensão ohm:eldhollow ausente — o datapack do mod não carregou.");
            return;
        }
        long ms = SceneBuilder.ensure(lvl);
        campaignRules(sp);
        set(sp, data(sp).stage(JourneyData.CREATION));
        sp.setGameMode(GameType.ADVENTURE);
        seat(sp);
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine(data(sp).has(JourneyData.F_OPENING_SEEN) ? "creation" : "opening"));
        OhmMod.LOGGER.info("[OHM] Jornada iniciada para {} (cenário {} ms)", sp.getGameProfile().getName(), ms);
    }

    /** Na campanha, cair não custa a espada nem a bolsa: volta-se ao último ponto seguro. */
    private static void campaignRules(ServerPlayer sp) {
        sp.server.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY).set(true, sp.server);
    }

    /** Senta o jogador no banco da carroça (interior). */
    private static void seat(ServerPlayer sp) {
        ServerLevel lvl = eldhollow(sp);
        Vec3 s = Layout.SEAT_PLAYER;
        if (sp.level() != lvl) {
            sp.teleportTo(lvl, s.x, s.y, s.z, Set.of(), 0, 0);
        } else {
            sp.stopRiding();
            sp.teleportTo(s.x, s.y, s.z);
        }
        for (Seat old : lvl.getEntitiesOfClass(Seat.class, new AABB(BlockPos.containing(s)).inflate(2))) {
            old.discard();
        }
        Seat seat = new Seat(OhmEntities.SEAT.get(), lvl);
        seat.moveTo(s.x, s.y, s.z, 0, 0);
        lvl.addFreshEntity(seat);
        sp.startRiding(seat, true);
        sp.setYRot(0);
        sp.setYHeadRot(0);
    }

    /** Fim da viagem (cena completa ou pulada): controle em local seguro após o acidente. */
    private static void wake(ServerPlayer sp, boolean skipped) {
        ServerLevel lvl = eldhollow(sp);
        Entity v = sp.getVehicle();
        sp.stopRiding();
        if (v instanceof Seat) {
            v.discard();
        }
        Vec3 w = Layout.WAKE;
        sp.teleportTo(lvl, w.x, w.y, w.z, Set.of(), -70, 10);
        sp.setRespawnPosition(Layout.ELDHOLLOW, BlockPos.containing(w), -70, true, false);
        JourneyData d = data(sp).stage(JourneyData.FREE);
        if (skipped) {
            d = d.with(JourneyData.F_SKIPPED_RIDE);
        }
        set(sp, d);
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine("wake"));
    }

    // ------------------------------------------------------------------ conversa
    public static void talk(ServerPlayer sp, Survivor who) {
        JourneyData d = data(sp);
        String sp1 = "ohm.npc." + who.role().id;
        switch (who.role()) {
            case TESSA -> {
                if (!d.has(JourneyData.F_TALKED_TESSA)) {
                    say(sp, 0, sp1, "ohm.fala.tessa.1");
                    say(sp, 0, sp1, "ohm.fala.tessa.2");
                    set(sp, d.with(JourneyData.F_TALKED_TESSA));
                } else if (!d.has(JourneyData.F_GOT_SWORD)) {
                    say(sp, 0, sp1, "ohm.fala.tessa.bau");
                } else if (!d.crawlerResolved()) {
                    say(sp, 0, sp1, d.has(JourneyData.F_CRAWLER_AWAKE) ? "ohm.fala.tessa.estalos" : "ohm.fala.tessa.luz");
                } else {
                    say(sp, 0, sp1, d.has(JourneyData.F_CRAWLER_DEFEATED) ? "ohm.fala.tessa.venceu" : "ohm.fala.tessa.evitou");
                }
            }
            case HALE -> {
                if (d.stage() == JourneyData.END) {
                    say(sp, 0, sp1, "ohm.fala.hale.fim");
                } else if (d.has(JourneyData.F_BOSS_DEFEATED)) {
                    say(sp, 0, sp1, "ohm.fala.hale.havenfall");
                } else if (d.has(JourneyData.F_BOSS_INTRO)) {
                    say(sp, 0, sp1, "ohm.fala.boss.pedras");
                } else if (d.has(JourneyData.F_CLEARING)) {
                    say(sp, 0, sp1, "ohm.fala.hale.2");
                } else {
                    say(sp, 0, sp1, "ohm.fala.hale.longe");
                }
            }
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------ gatilhos
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 5 != 0 || sp.level().dimension() != Layout.ELDHOLLOW) {
            return;
        }
        JourneyData d = data(sp);
        if (d.stage() != JourneyData.FREE) {
            return;
        }
        ServerLevel lvl = (ServerLevel) sp.level();
        double x = sp.getX();
        if (!d.has(JourneyData.F_GOT_SWORD) && sp.getInventory().contains(new net.minecraft.world.item.ItemStack(OhmItems.ESPADA_VIAGEM.get()))) {
            d = d.with(JourneyData.F_GOT_SWORD);
            set(sp, d);
            say(sp, 1, "", "ohm.dica.espada");
        }
        if (!d.has(JourneyData.F_CRAWLER_AWAKE) && x > Layout.PASS_TRIGGER_X) {
            d = d.with(JourneyData.F_CRAWLER_AWAKE);
            set(sp, d);
            spawnCrawler(lvl);
            say(sp, 2, "", "ohm.dica.vibracao");
            sp.setRespawnPosition(Layout.ELDHOLLOW, BlockPos.containing(Layout.road(Layout.PASS_TRIGGER_X - 10, Layout.GROUND)), -90, true, false);
        }
        if (d.has(JourneyData.F_CRAWLER_AWAKE) && !d.crawlerResolved() && x > Layout.PASS_EXIT_X) {
            d = d.with(JourneyData.F_CRAWLER_EVADED);
            set(sp, d);
            for (Rastejante r : lvl.getEntitiesOfClass(Rastejante.class, sp.getBoundingBox().inflate(64))) {
                r.goHome();
            }
            say(sp, 1, "", "ohm.dica.evitou");
        }
        if (d.crawlerResolved() && !d.has(JourneyData.F_CLEARING) && x > Layout.CLEARING_X - 8) {
            d = d.with(JourneyData.F_CLEARING);
            set(sp, d);
            sp.setRespawnPosition(Layout.ELDHOLLOW, BlockPos.containing(Layout.road(Layout.CLEARING_X - 12, Layout.GROUND)), -90, true, false);
            say(sp, 0, "ohm.npc.hale", "ohm.fala.hale.1");
            bossTimer.put(sp.getUUID(), BOSS_DELAY);
        }
        if (x > Layout.HAVENFALL_X - 7) {
            if (d.has(JourneyData.F_BOSS_DEFEATED) && !d.has(JourneyData.F_HAVENFALL)) {
                set(sp, d.with(JourneyData.F_HAVENFALL).stage(JourneyData.END));
                PacketDistributor.sendToPlayer(sp, new Payloads.Cine("city"));
                return;
            }
            if (!d.has(JourneyData.F_BOSS_DEFEATED) && d.has(JourneyData.F_CLEARING) && !d.has(JourneyData.F_GATE_WARNED)) {
                set(sp, d.with(JourneyData.F_GATE_WARNED));
                say(sp, 0, "ohm.npc.tessa", "ohm.fala.portao.fechado");
            }
        }
        Integer t = bossTimer.get(sp.getUUID());
        if (t != null) {
            t -= 5;
            if (t <= 0 && !d.has(JourneyData.F_BOSS_INTRO)) {
                set(sp, d.with(JourneyData.F_BOSS_INTRO));
                spawnDevourer(lvl);
                PacketDistributor.sendToPlayer(sp, new Payloads.Cine("boss"));
                bossTimer.put(sp.getUUID(), -BOSS_CINE);
            } else if (t <= -BOSS_CINE * 2) {
                bossTimer.remove(sp.getUUID());
                set(sp, data(sp).with(JourneyData.F_BOSS_FIGHT));
                say(sp, 0, "ohm.npc.hale", "ohm.fala.boss.pedras");
                say(sp, 2, "", "ohm.dica.boss");
            } else {
                bossTimer.put(sp.getUUID(), t);
            }
        }
    }

    private static void spawnCrawler(ServerLevel lvl) {
        if (!lvl.getEntitiesOfClass(Rastejante.class, new AABB(BlockPos.containing(Layout.FISSURE)).inflate(48)).isEmpty()) {
            return;
        }
        Rastejante r = OhmEntities.RASTEJANTE.get().create(lvl);
        if (r != null) {
            r.moveTo(Layout.FISSURE.x, Layout.FISSURE.y, Layout.FISSURE.z + 1, 180, 0);
            r.setHome(BlockPos.containing(Layout.FISSURE));
            r.setPersistenceRequired();
            lvl.addFreshEntity(r);
        }
    }

    private static void spawnDevourer(ServerLevel lvl) {
        if (!lvl.getEntitiesOfClass(Devorador.class, new AABB(BlockPos.containing(Layout.BOSS_FISSURE)).inflate(40)).isEmpty()) {
            return;
        }
        Devorador dv = OhmEntities.DEVORADOR.get().create(lvl);
        if (dv != null) {
            dv.moveTo(Layout.BOSS_FISSURE.x, Layout.GROUND - 6, Layout.BOSS_FISSURE.z, 200, 0);
            dv.setPersistenceRequired();
            lvl.addFreshEntity(dv);
        }
    }

    @SubscribeEvent
    public static void bossDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Devorador dv) || !(dv.level() instanceof ServerLevel lvl)) {
            return;
        }
        for (ServerPlayer sp : lvl.getPlayers(p -> p.distanceTo(dv) < 64)) {
            JourneyData d = data(sp);
            if (d.has(JourneyData.F_BOSS_DEFEATED)) continue;
            set(sp, d.with(JourneyData.F_BOSS_DEFEATED).with(JourneyData.F_BOSS_FIGHT));
            net.minecraft.world.item.ItemStack core = new net.minecraft.world.item.ItemStack(OhmItems.NUCLEO_ECO.get());
            if (!sp.getInventory().add(core)) sp.drop(core, false);
            sp.heal(sp.getMaxHealth());
            sp.setRespawnPosition(Layout.ELDHOLLOW, BlockPos.containing(Layout.road(Layout.CLEARING_X + 30, Layout.GROUND)), -90, true, false);
            say(sp, 1, "", "ohm.dica.boss.vencido");
            say(sp, 0, "ohm.npc.hale", "ohm.fala.boss.fim.1");
            say(sp, 0, "ohm.npc.tessa", "ohm.fala.boss.fim.2");
        }
        lvl.playSound(null, dv.blockPosition(), com.ohm.registry.OhmSounds.DEVOURER_ROAR.get(), net.minecraft.sounds.SoundSource.HOSTILE, 4f, 0.5f);
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent event) {
        if (event.getEntity() instanceof Rastejante r && r.level() instanceof ServerLevel lvl) {
            for (ServerPlayer sp : lvl.getPlayers(p -> p.distanceTo(r) < 48)) {
                JourneyData d = data(sp);
                if (!d.crawlerResolved()) {
                    set(sp, d.with(JourneyData.F_CRAWLER_DEFEATED));
                    say(sp, 1, "", "ohm.dica.venceu");
                }
            }
        }
    }

    // ------------------------------------------------------------------ conexão
    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        for (ServerPlayer other : sp.server.getPlayerList().getPlayers()) {
            OhmProfile op = other.getData(OhmAttachments.PROFILE);
            if (op.confirmed()) {
                PacketDistributor.sendToPlayer(sp, new Payloads.ProfileSync(other.getUUID(), op));
            }
        }
        OhmProfile mine = sp.getData(OhmAttachments.PROFILE);
        if (mine.confirmed()) {
            PacketDistributor.sendToAllPlayers(new Payloads.ProfileSync(sp.getUUID(), mine));
        }
        JourneyData d = data(sp);
        if (d.stage() >= JourneyData.FREE) {
            campaignRules(sp);
            ServerLevel lvl = eldhollow(sp);
            if (lvl != null) {
                SceneBuilder.ensure(lvl); // acrescenta o que versões novas trouxerem ao cenário
                if (d.has(JourneyData.F_HAVENFALL)) HavenfallBuilder.openGate(lvl);
            }
        }
        // Save da 0.1.0: a fatia acabava na entrada do Devorador; agora a luta continua dali.
        if (d.stage() == JourneyData.END && !d.has(JourneyData.F_BOSS_DEFEATED)) {
            d = d.stage(JourneyData.FREE).with(JourneyData.F_BOSS_FIGHT);
            sp.setData(OhmAttachments.JOURNEY, d);
        }
        sync(sp);
        // Reconexão: nunca repetir a cena inteira nem a confirmação.
        if (d.stage() == JourneyData.CREATION) {
            seat(sp);
            PacketDistributor.sendToPlayer(sp, new Payloads.Cine("creation"));
        } else if (d.stage() == JourneyData.RIDE) {
            wake(sp, true);
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            bossTimer.remove(sp.getUUID());
            if (sp.getVehicle() instanceof Seat s) {
                sp.stopRiding();
                s.discard();
            }
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && data(sp).stage() >= JourneyData.FREE) {
            sync(sp);
            JourneyData d = data(sp);
            if (d.has(JourneyData.F_BOSS_INTRO) && !d.has(JourneyData.F_BOSS_DEFEATED) && sp.level() instanceof ServerLevel lvl) {
                for (Devorador dv : lvl.getEntitiesOfClass(Devorador.class, new AABB(BlockPos.containing(Layout.BOSS_FISSURE)).inflate(64))) {
                    dv.resetFight();
                }
                say(sp, 1, "", "ohm.dica.boss.recomeco");
            } else {
                say(sp, 1, "", "ohm.dica.checkpoint");
            }
        }
    }
}
