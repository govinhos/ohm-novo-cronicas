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
    private static final Map<UUID, Integer> bossTimer = new HashMap<>();
    /** Ticks até a fala de Tess depois da vitória (negativo = o Núcleo caiu no chão). */
    private static final Map<UUID, Integer> epilogue = new HashMap<>();
    private static final Map<UUID, Integer> reunionIdle = new HashMap<>();
    /** Rastejantes do bloqueio derrotados perto de cada jogador (o encontro exige as duas derrotas). */
    private static final Map<UUID, Integer> blockerKills = new HashMap<>();

    @SubscribeEvent
    public static void blockerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Rastejante r) || !r.blocker() || !(r.level() instanceof ServerLevel lvl)) return;
        for (ServerPlayer sp : lvl.getPlayers(p -> p.distanceTo(r) < 48)) blockerKills.merge(sp.getUUID(), 1, Integer::sum);
    }

    private Journey() {}

    static {
        // Falas do confronto, disparadas pelo próprio Devorador.
        Devorador.onPhase2 = dv -> near(dv, sp -> say(sp, 3, "ohm.npc.tess", "ohm.fala.boss.fase2"));
        Devorador.onFirstOrganHit = dv -> near(dv, sp -> say(sp, 1, "", "ohm.dica.boss.orgao"));
        Devorador.onHealing = dv -> near(dv, sp -> say(sp, 3, "ohm.npc.tess", "ohm.fala.boss.cura"));
        Devorador.onFirstPulse = dv -> near(dv, sp -> say(sp, 3, "ohm.npc.tess", "ohm.fala.boss.cobertura"));
        Devorador.onGuardOpen = dv -> near(dv, sp -> say(sp, 1, "", "ohm.dica.boss.guarda"));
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
            case "talk_end" -> Talk.end(sp, arg);
            case "talk_cancel" -> Talk.cancel(sp, arg);
            case "boss_skip" -> {
                if (sp.level() instanceof ServerLevel lvl) {
                    for (Devorador dv : lvl.getEntitiesOfClass(Devorador.class, new AABB(BlockPos.containing(Layout.BOSS_FISSURE)).inflate(64))) dv.skipIntro();
                }
                Integer bt = bossTimer.get(sp.getUUID());
                if (bt != null && bt < 0) bossTimer.put(sp.getUUID(), -Devorador.INTRO_END + 10);
            }
            case "dialog_end" -> {
                // O cliente avisa que a última fala do reencontro terminou: só então o Devorador entra.
                if (d.stage() == JourneyData.FREE && d.has(JourneyData.F_REUNION) && !d.has(JourneyData.F_BOSS_INTRO)
                        && !bossTimer.containsKey(sp.getUUID())) {
                    bossTimer.put(sp.getUUID(), 40);
                }
            }
            case "city_done" -> {
                // Fim da cena de Havenfall: controle devolvido dentro dos portões, voltado para a rua da Guilda.
                ServerLevel lvl = eldhollow(sp);
                if (lvl != null && d.has(JourneyData.F_HAVENFALL) && !d.has(JourneyData.F_CITY_DONE)) {
                    sp.teleportTo(lvl, Layout.HAVENFALL_X + 12.5, Layout.GROUND, HavenfallBuilder.cz() + 0.5, Set.of(), -90, 0);
                    set(sp, d.with(JourneyData.F_CITY_DONE));
                    sp.setRespawnPosition(Layout.ELDHOLLOW, BlockPos.containing(Layout.HAVENFALL_X + 12, Layout.GROUND, HavenfallBuilder.cz()), -90, true, false);
                }
            }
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
        SceneBuilder.wreck(lvl); // só agora a carroça tombada existe no mundo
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
        if (who.distanceTo(sp) > Talk.OPEN_REACH) return;
        // Entre "Agora bateu primeiro" e a devolução do controle na luta, ninguém abre outra conversa.
        if (transition(d)) return;
        // Uma conversa por vez: cliques repetidos ou em outro NPC durante a sessão são descartados.
        Runnable onEnd = null;
        String sp1 = "ohm.npc." + who.role().id;
        java.util.List<String[]> lines = new java.util.ArrayList<>();
        switch (who.role()) {
            case TESSA -> {
                if (!d.has(JourneyData.F_TALKED_TESSA)) {
                    lines.add(new String[] {sp1, "ohm.fala.tessa.1"});
                    lines.add(new String[] {"%jogador", "ohm.fala.tessa.1b"});
                    lines.add(new String[] {sp1, "ohm.fala.tessa.2"});
                    onEnd = () -> set(sp, data(sp).with(JourneyData.F_TALKED_TESSA));
                } else if (!d.has(JourneyData.F_GOT_SWORD)) {
                    lines.add(new String[] {sp1, "ohm.fala.tessa.bau"});
                } else if (!d.crawlerResolved()) {
                    lines.add(new String[] {sp1, d.has(JourneyData.F_BLOCK) ? "ohm.fala.tessa.estalos" : "ohm.fala.tessa.luz"});
                } else {
                    lines.add(new String[] {sp1, Talk.variant(sp, 2) == 0 ? "ohm.fala.tessa.venceu" : "ohm.fala.tessa.venceu.2"});
                }
            }
            case HALE, HALE_RIDE -> {
                if (d.has(JourneyData.F_BOSS_DEFEATED)) lines.add(new String[] {sp1, "ohm.fala.hale.havenfall"});
                else lines.add(new String[] {sp1, new String[] {"ohm.fala.hale.longe", "ohm.fala.hale.longe.2", "ohm.fala.hale.longe.3"}[Talk.variant(sp, 3)]});
            }
            case FERIDO -> {
                if (!d.has(JourneyData.F_RESCUED)) {
                    // Ajudar a levantar o eixo: o resgate só vale ao terminar a conversa.
                    lines.add(new String[] {sp1, "ohm.fala.ferido.1"});
                    lines.add(new String[] {"%jogador", "ohm.fala.ferido.1b"});
                    lines.add(new String[] {sp1, "ohm.fala.ferido.1c"});
                    onEnd = () -> {
                        if (!data(sp).has(JourneyData.F_RESCUED)) {
                            set(sp, data(sp).with(JourneyData.F_RESCUED));
                            say(sp, 1, "", "ohm.dica.resgate");
                        }
                    };
                } else {
                    lines.add(new String[] {sp1, Talk.variant(sp, 2) == 0 ? "ohm.fala.ferido.2" : "ohm.fala.ferido.3"});
                }
            }
            case TESS -> {
                if (d.has(JourneyData.F_BOSS_DEFEATED)) lines.add(new String[] {sp1, "ohm.fala.tess.havenfall"});
                else if (d.has(JourneyData.F_BOSS_INTRO)) lines.add(new String[] {sp1, "ohm.fala.boss.pedras"});
                else lines.add(new String[] {sp1, Talk.variant(sp, 2) == 0 ? "ohm.fala.tess.espera" : "ohm.fala.tess.espera.2"});
            }
            default -> {
            }
        }
        if (lines.isEmpty() || !Talk.begin(sp, who, onEnd)) return;
        for (String[] l : lines) say(sp, 0, l[0], l[1]);
    }

    /** Reencontro concluído ou em curso, chefe ainda sem luta: a transição está reservada. */
    public static boolean transition(JourneyData d) {
        return d.has(JourneyData.F_REUNION) && !d.has(JourneyData.F_BOSS_FIGHT) && !d.has(JourneyData.F_BOSS_DEFEATED);
    }

    /** Amarrar um pano na roda do destroço (botão direito numa roda perto do ferido): a segunda saída do resgate. */
    @SubscribeEvent
    public static void markWheel(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
        if (!sp.level().getBlockState(event.getPos()).is(com.ohm.registry.OhmBlocks.WAGON_WHEEL.get())) return;
        if (event.getPos().getCenter().distanceTo(Layout.INJURED) > 14) return;
        JourneyData d = data(sp);
        if (d.stage() < JourneyData.FREE || d.has(JourneyData.F_WRECK_MARKED)) return;
        event.setCanceled(true);
        set(sp, d.with(JourneyData.F_WRECK_MARKED));
        sp.level().playSound(null, event.getPos(), net.minecraft.sounds.SoundEvents.WOOL_PLACE, net.minecraft.sounds.SoundSource.PLAYERS, 0.8f, 1f);
        say(sp, 1, "", "ohm.dica.roda.marcada");
    }

    /** Qualquer viajante precisa alcançar a espada: o baú a devolve a quem ainda não a tem. */
    @SubscribeEvent
    public static void chest(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || !event.getPos().equals(Layout.CHEST)) return;
        JourneyData d = data(sp);
        if (d.stage() < JourneyData.FREE) return;
        // O baú entrega uma espada por viajante e não abre a tela (a espada de dentro não duplica).
        event.setCanceled(true);
        if (d.has(JourneyData.F_GOT_SWORD)) {
            say(sp, 1, "", "ohm.dica.bau.vazio");
            return;
        }
        net.minecraft.world.item.ItemStack sword = new net.minecraft.world.item.ItemStack(OhmItems.ESPADA_VIAGEM.get());
        if (!sp.getInventory().contains(sword)) {
            if (!sp.getInventory().add(sword)) sp.drop(sword, false);
        }
        sp.level().playSound(null, Layout.CHEST, net.minecraft.sounds.SoundEvents.CHEST_OPEN, net.minecraft.sounds.SoundSource.BLOCKS, 0.6f, 1f);
        set(sp, d.with(JourneyData.F_GOT_SWORD));
        say(sp, 1, "", "ohm.dica.espada");
    }

    // ------------------------------------------------------------------ gatilhos
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.level().dimension() != Layout.ELDHOLLOW) {
            return;
        }
        // Sem fome obrigatória na campanha: comer é hospitalidade, não gestão. Só vale neste mundo.
        if (sp.tickCount % 10 == 0) {
            var food = sp.getFoodData();
            if (food.getFoodLevel() < 20) food.setFoodLevel(20);
            if (food.getSaturationLevel() < 4f) food.setSaturation(5f);
        }
        if (sp.tickCount % 5 != 0) {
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
        // 0. Primeiro contato: sem falar com Tessa, ela chama (e as pistas do caminho esperam).
        if (!d.has(JourneyData.F_TALKED_TESSA)) {
            if (x > 126 && sp.tickCount % 120 == 0 && !Talk.busy(sp)) say(sp, 3, "ohm.npc.tessa", "ohm.fala.tessa.chama");
        }
        // 1. Pistas no caminho: pedrinhas pulam contra a ladeira, algo se move sob as raízes.
        if (d.has(JourneyData.F_TALKED_TESSA) && !d.has(JourneyData.F_PATH_CLUES) && Layout.pathLen(x) > Layout.CLUE_PATH) {
            d = d.with(JourneyData.F_PATH_CLUES);
            set(sp, d);
            say(sp, 2, "", "ohm.dica.pistas");
            sp.setRespawnPosition(Layout.ELDHOLLOW, BlockPos.containing(Layout.road(130, Layout.GROUND)), -90, true, false);
        }
        if (d.has(JourneyData.F_PATH_CLUES) && !d.has(JourneyData.F_BLOCK) && x > 128 && x < 168 && sp.tickCount % 10 == 0) {
            for (int k = 0; k < 3; k++) {
                double px = x + 7 + lvl.random.nextInt(14);
                Vec3 r = Layout.road(px, Layout.GROUND);
                double side = (lvl.random.nextBoolean() ? 1 : -1) * (2 + lvl.random.nextInt(5));
                lvl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,
                        net.minecraft.world.level.block.Blocks.GRAVEL.defaultBlockState()), px, r.y + 0.25, r.z + side, 5, 0.3, 0.05, 0.3, 0.09);
            }
            if (sp.tickCount % 60 == 0) {
                lvl.playSound(null, x + 14, Layout.GROUND, Layout.roadZ(x + 14), com.ohm.registry.OhmSounds.CRAWLER_CLICK.get(),
                        net.minecraft.sounds.SoundSource.HOSTILE, 0.5f, 0.7f);
            }
        }
        // 2. Um Rastejante cruza a estrada fugindo — a primeira surpresa: eles fogem de algo.
        if (d.has(JourneyData.F_PATH_CLUES) && !d.has(JourneyData.F_FLEE) && Layout.pathLen(x) > Layout.FLEE_PATH) {
            d = d.with(JourneyData.F_FLEE);
            set(sp, d);
            spawnFleer(lvl);
            say(sp, 3, "ohm.npc.tessa", "ohm.fala.tessa.fuga");
        }
        // 3. Dois ficam encurralados na curva: luta obrigatória e curta, um de cada vez.
        if (d.has(JourneyData.F_FLEE) && !d.has(JourneyData.F_BLOCK) && x > 158) {
            d = d.with(JourneyData.F_BLOCK);
            set(sp, d);
            spawnBlockers(lvl);
            OhmMod.LOGGER.info("[OHM] bloqueio da curva: dois Rastejantes");
            say(sp, 3, "ohm.npc.tessa", "ohm.fala.tessa.bloqueio");
            say(sp, 2, "", "ohm.dica.um_de_cada");
            sp.setRespawnPosition(Layout.ELDHOLLOW, BlockPos.containing(Layout.road(150, Layout.GROUND)), -90, true, false);
        }
        if (d.has(JourneyData.F_BLOCK) && !d.has(JourneyData.F_BLOCK_DONE)) {
            var box = new AABB(Layout.PASS_TRIGGER_X, Layout.GROUND - 8, Layout.roadZ(165) - 40, Layout.PASS_EXIT_X + 10, Layout.GROUND + 20, Layout.roadZ(165) + 40);
            var blockers = lvl.getEntitiesOfClass(Rastejante.class, box, r -> r.blocker() && r.isAlive());
            Rastejante first = null;
            for (Rastejante r : blockers) if (!r.held()) first = r;
            // O segundo só desperta quando o primeiro morre: um adversário ativo por vez.
            for (Rastejante r : blockers) {
                if (r.held() && first == null) { r.release(); break; }
            }
            int kills = blockerKills.getOrDefault(sp.getUUID(), 0);
            if (blockers.isEmpty() && kills < 2 && x > Layout.PASS_TRIGGER_X - 10 && x < Layout.PASS_EXIT_X + 40) {
                // A área ficou vazia sem as duas derrotas (fuga, recomeço): os que faltam voltam à curva.
                blockerKills.put(sp.getUUID(), 0);
                spawnBlockers(lvl);
            } else if (blockers.isEmpty() && kills >= 2 && x > Layout.PASS_TRIGGER_X - 10 && x < Layout.PASS_EXIT_X + 40) {
                d = d.with(JourneyData.F_BLOCK_DONE).with(JourneyData.F_CRAWLER_DEFEATED);
                set(sp, d);
                say(sp, 1, "", "ohm.dica.venceu");
                OhmMod.LOGGER.info("[OHM] bloqueio resolvido");
            } else if (x > Layout.PASS_EXIT_X) {
                // A curva está bloqueada: o corpo é empurrado de volta, sem dano, com uma dica.
                sp.setDeltaMovement(-0.8, 0.25, 0);
                sp.hurtMarked = true;
                if (sp.tickCount % 40 == 0) say(sp, 1, "", "ohm.dica.bloqueio");
            }
        }
        // 4. Tess aparece de joelhos na clareira.
        if (d.crawlerResolved() && !d.has(JourneyData.F_CLEARING) && x > Layout.CLEARING_X - 24) {
            d = d.with(JourneyData.F_CLEARING);
            set(sp, d);
            spawnTess(lvl);
            sp.setRespawnPosition(Layout.ELDHOLLOW, BlockPos.containing(Layout.road(Layout.CLEARING_X - 12, Layout.GROUND)), -90, true, false);
        }
        // 5. Reencontro: o diálogo é ensinado em fila; o Devorador só entra quando o cliente avisa que a última fala acabou.
        if (d.has(JourneyData.F_CLEARING) && !d.has(JourneyData.F_REUNION) && x > Layout.CLEARING_X - 8
                && sp.distanceToSqr(Layout.TESS_CLEARING) < 16 * 16 && !Talk.busy(sp) && tessNear(lvl, sp) != null) {
            set(sp, d.with(JourneyData.F_REUNION));
            OhmMod.LOGGER.info("[OHM] reencontro com Tess começou");
            Entity tess = tessNear(lvl, sp);
            if (tess != null) Talk.begin(sp, tess, null);
            for (String[] l : REENCONTRO) {
                if (l.length == 1) say(sp, 0, "", l[0]);
                else say(sp, 0, l[0], l[1]);
            }
        }
        if (x > Layout.HAVENFALL_X - 7) {
            if (d.has(JourneyData.F_BOSS_DEFEATED) && !d.has(JourneyData.F_HAVENFALL) && !d.has(JourneyData.F_CORE_HEARD)) {
                if (!Talk.busy(sp)) coreTalk(sp, tessNear(lvl, sp)); // retomada no portão, sem duplicar o item
            } else if (d.has(JourneyData.F_BOSS_DEFEATED) && !d.has(JourneyData.F_HAVENFALL) && !Talk.busy(sp)) {
                set(sp, d.with(JourneyData.F_HAVENFALL).stage(JourneyData.END));
                PacketDistributor.sendToPlayer(sp, new Payloads.Cine("city"));
                return;
            }
            if (!d.has(JourneyData.F_BOSS_DEFEATED) && d.has(JourneyData.F_CLEARING) && !d.has(JourneyData.F_GATE_WARNED)) {
                set(sp, d.with(JourneyData.F_GATE_WARNED));
                say(sp, 3, "ohm.npc.tess", "ohm.fala.portao.fechado");
            }
        }
        // A tampa de lajes da clareira existe antes de o viajante vê-la (mundos antigos incluídos).
        if (!d.has(JourneyData.F_BOSS_INTRO) && sp.tickCount % 40 == 0) Devorador.coverPit(lvl);
        // Reencontro interrompido (morte, perda do alvo): depois de 10 s sem conversa, Tess retoma do começo.
        if (d.has(JourneyData.F_REUNION) && !d.has(JourneyData.F_BOSS_INTRO) && !bossTimer.containsKey(sp.getUUID()) && !Talk.busy(sp)) {
            int idle = reunionIdle.merge(sp.getUUID(), 5, Integer::sum);
            if (idle >= 200) {
                reunionIdle.remove(sp.getUUID());
                Entity tess = tessNear(lvl, sp);
                if (tess != null && Talk.begin(sp, tess, null)) {
                    for (String[] l : REENCONTRO) {
                        if (l.length == 1) say(sp, 0, "", l[0]);
                        else say(sp, 0, l[0], l[1]);
                    }
                }
            }
        } else {
            reunionIdle.remove(sp.getUUID());
        }
        // Vitória do grupo para quem participou e estava longe (ou desconectado) quando o chefe caiu.
        if (d.has(JourneyData.F_BOSS_INTRO) && !d.has(JourneyData.F_BOSS_DEFEATED) && WorldFlags.get(sp.server).bossDefeated()) {
            grantVictory(sp);
            d = data(sp);
        }
        // Fala de Tess sobre o Núcleo: pendente até ser lida até o fim. Só abre com Tess ao alcance real;
        // se ela estiver longe, espera (no portão vira lembrança, sem interlocutor).
        Integer ep = epilogue.get(sp.getUUID());
        if (ep != null && ep > 0) epilogue.put(sp.getUUID(), ep - 5);
        else if (d.has(JourneyData.F_BOSS_DEFEATED) && !d.has(JourneyData.F_CORE_HEARD) && !Talk.busy(sp)) {
            Survivor tess = tessNear(lvl, sp);
            if (tess != null) coreTalk(sp, tess);
        }
        Integer t = bossTimer.get(sp.getUUID());
        if (t != null) {
            t -= 5;
            if (t <= 0 && !d.has(JourneyData.F_BOSS_INTRO)) {
                set(sp, d.with(JourneyData.F_BOSS_INTRO));
                spawnDevourer(lvl);
                PacketDistributor.sendToPlayer(sp, new Payloads.Cine("boss"));
                bossTimer.put(sp.getUUID(), -1);
            } else if (t <= -Devorador.INTRO_END + 10) { // controle devolvido ao fim da apresentação
                bossTimer.remove(sp.getUUID());
                set(sp, data(sp).with(JourneyData.F_BOSS_FIGHT));
                say(sp, 3, "ohm.npc.tess", "ohm.fala.boss.pedras");
                say(sp, 2, "", "ohm.dica.boss");
            } else {
                bossTimer.put(sp.getUUID(), t);
            }
        }
    }

    /** O reencontro com Tess (e a deixa final "@dialogo_fim"). "%jogador" vira o nome escolhido. */
    private static final String[][] REENCONTRO = {
        {"%jogador", "ohm.fala.reenc.1"}, {"ohm.npc.tess", "ohm.fala.reenc.2"},
        {"%jogador", "ohm.fala.reenc.3"}, {"ohm.npc.tess", "ohm.fala.reenc.4"},
        {"@pausa:30"}, {"@batida"}, {"@pausa:20"},
        {"%jogador", "ohm.fala.reenc.5"}, {"ohm.npc.tess", "ohm.fala.reenc.6"},
        {"@pausa:40"}, {"@batida"}, {"@pausa:20"},
        {"ohm.npc.tess", "ohm.fala.reenc.7"},
        {"@pausa:30"}, {"@dialogo_fim"},
    };

    /** Tess ao alcance da conversa (o mesmo alcance em reencontro, retomada e fala do Núcleo). */
    private static Survivor tessNear(ServerLevel lvl, ServerPlayer sp) {
        return lvl.getEntitiesOfClass(Survivor.class, sp.getBoundingBox().inflate(Talk.OPEN_REACH),
                        e -> e.role() == Survivor.Role.TESS && e.isAlive() && e.distanceTo(sp) <= Talk.OPEN_REACH)
                .stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(sp))).orElse(null);
    }

    /** Conversa do Núcleo (com Tess, ou como lembrança quando tess == null). Grava F_CORE_HEARD só ao concluir. */
    private static void coreTalk(ServerPlayer sp, Survivor tess) {
        boolean kept = sp.getInventory().contains(new net.minecraft.world.item.ItemStack(OhmItems.NUCLEO_ECO.get()));
        if (!Talk.begin(sp, tess, () -> set(sp, data(sp).with(JourneyData.F_CORE_HEARD)))) return;
        say(sp, 0, "ohm.npc.tess", "ohm.fala.boss.fim.1");
        say(sp, 0, "ohm.npc.tess", "ohm.fala.boss.fim.2");
        say(sp, 0, "ohm.npc.tess", kept ? "ohm.fala.nucleo.guardar" : "ohm.fala.nucleo.chao");
    }

    /** Vitória e entrega individual do Núcleo: uma vez por jogador, presente ou não. */
    private static void grantVictory(ServerPlayer sp) {
        JourneyData d = data(sp);
        if (d.has(JourneyData.F_BOSS_DEFEATED)) return;
        set(sp, d.with(JourneyData.F_BOSS_DEFEATED).with(JourneyData.F_BOSS_FIGHT));
        net.minecraft.world.item.ItemStack core = new net.minecraft.world.item.ItemStack(OhmItems.NUCLEO_ECO.get());
        if (!sp.getInventory().contains(core) && !sp.getInventory().add(core)) sp.drop(core, false);
        sp.heal(sp.getMaxHealth());
        sp.setRespawnPosition(Layout.ELDHOLLOW, BlockPos.containing(Layout.road(Layout.CLEARING_X + 30, Layout.GROUND)), -90, true, false);
        say(sp, 1, "", "ohm.dica.boss.vencido");
        epilogue.put(sp.getUUID(), 60); // silêncio antes de Tess falar
    }

    private static void spawnTess(ServerLevel lvl) {
        for (Survivor s : lvl.getEntitiesOfClass(Survivor.class, new AABB(BlockPos.containing(Layout.TESS_CLEARING)).inflate(30))) {
            if (s.role() == Survivor.Role.TESS) return;
        }
        Survivor tess = OhmEntities.SURVIVOR.get().create(lvl);
        if (tess != null) {
            tess.setup(Survivor.Role.TESS, true);
            tess.moveTo(Layout.TESS_CLEARING.x, Layout.TESS_CLEARING.y, Layout.TESS_CLEARING.z, 90, 0);
            lvl.addFreshEntity(tess);
        }
    }

    private static void spawnFleer(ServerLevel lvl) {
        Rastejante r = OhmEntities.RASTEJANTE.get().create(lvl);
        if (r != null) {
            Vec3 from = new Vec3(Layout.FISSURE.x, Layout.GROUND, Layout.FISSURE.z);
            r.moveTo(from.x, from.y, from.z, 0, 0);
            r.setPersistenceRequired();
            lvl.addFreshEntity(r);
            r.flee(Layout.road(Layout.FISSURE.x + 3, Layout.GROUND).add(0, 0, -11));
        }
    }

    private static void spawnBlockers(ServerLevel lvl) {
        var box = new AABB(Layout.PASS_TRIGGER_X, Layout.GROUND - 8, Layout.roadZ(165) - 40, Layout.PASS_EXIT_X + 10, Layout.GROUND + 20, Layout.roadZ(165) + 40);
        if (!lvl.getEntitiesOfClass(Rastejante.class, box, Rastejante::blocker).isEmpty()) return;
        double[] xs = {165.5, 169.5};
        double[] dz = {1.5, -1.5};
        for (int i = 0; i < 2; i++) {
            Rastejante r = OhmEntities.RASTEJANTE.get().create(lvl);
            if (r == null) continue;
            r.moveTo(xs[i], Layout.GROUND, Layout.roadZ(xs[i]) + dz[i], 90, 0);
            r.setHome(BlockPos.containing(Layout.FISSURE));
            r.asBlocker(i + 1, i == 1, i == 0 ? 26 : 30);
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
        WorldFlags.get(lvl.getServer()).setBossDefeated();
        for (ServerPlayer sp : lvl.getPlayers(p -> p.distanceTo(dv) < 64 || data(p).has(JourneyData.F_BOSS_INTRO))) {
            grantVictory(sp);
        }
        // O último eco falha: um pulso que não se completa, grave e fraco.
        lvl.playSound(null, dv.blockPosition(), com.ohm.registry.OhmSounds.DEVOURER_PULSE.get(), net.minecraft.sounds.SoundSource.HOSTILE, 1.6f, 0.42f);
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
        // Reconexão durante o reencontro: a conversa recomeça do início (ninguém fica sem o Devorador nem o vê duas vezes).
        if (d.stage() == JourneyData.FREE && d.has(JourneyData.F_REUNION) && !d.has(JourneyData.F_BOSS_INTRO)) {
            d = d.without(JourneyData.F_REUNION);
            sp.setData(OhmAttachments.JOURNEY, d);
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
