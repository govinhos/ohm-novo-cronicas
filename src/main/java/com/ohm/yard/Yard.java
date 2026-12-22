package com.ohm.yard;

import com.ohm.OhmMod;
import com.ohm.campaign.City;
import com.ohm.campaign.Guild;
import com.ohm.campaign.Journey;
import com.ohm.campaign.JourneyData;
import com.ohm.campaign.Layout;
import com.ohm.campaign.Rest;
import com.ohm.campaign.Talk;
import com.ohm.combat.Arms;
import com.ohm.combat.Lesson;
import com.ohm.entity.Devorador;
import com.ohm.entity.Rastejante;
import com.ohm.equip.Loadout;
import com.ohm.mount.Mounts;
import com.ohm.net.Payloads;
import com.ohm.progress.Family;
import com.ohm.progress.Node;
import com.ohm.registry.OhmAttachments;
import com.ohm.registry.OhmEntities;
import com.ohm.registry.OhmItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Pátio da Lanterna (0.9.0, doc 019 §Pátio). Uma sala isolada por jogador, na mesma dimensão, onde os inimigos da
 * campanha lutam com as regras da campanha: mesma criatura, mesmo {@code Cue}, mesma lição, mesma defesa.
 *
 * <p>Ao entrar, tudo o que o jogador tem é copiado para o anexo {@code ohm:patio_volta}; ao sair, cair a conexão ou o
 * servidor, a cópia volta inteira. Por isso nada do que acontece aqui (dose, durabilidade, carga, arma emprestada)
 * chega à campanha. Os inimigos são marcados, não rendem nada e não voltam com o mundo.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Yard {
    /** Só acrescente no fim: o ordinal viaja no pedido e no relatório. */
    public enum Mode {
        DUMMY, BLUE, RED, PAIR, BOSS_FULL, BOSS_P1, BOSS_P2, BOSS_P3, LANTERN, POSTURE, SURVIVE, TRIAL, TRIAL_SHORT;
        public boolean boss() { return this == BOSS_FULL || this == BOSS_P1 || this == BOSS_P2 || this == BOSS_P3; }
        public boolean trial() { return this == TRIAL || this == TRIAL_SHORT; }
        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    /** Pedido do cliente num inteiro: modo 4 · armadura 2 · ritmo 2 · golpe repetido 3 · arma emprestada 1 · lições 1. */
    public record Spec(Mode mode, int plate, int pace, int repeat, boolean loan, boolean lessons) {
        public int pack() { return mode.ordinal() | plate << 4 | pace << 6 | repeat << 8 | (loan ? 1 << 11 : 0) | (lessons ? 1 << 12 : 0); }
        public static Spec unpack(int v) {
            int m = v & 15;
            return m >= Mode.values().length ? null : new Spec(Mode.values()[m], Math.min(2, v >> 4 & 3), Math.min(2, v >> 6 & 3),
                    Math.min(5, v >> 8 & 7), (v >> 11 & 1) != 0, (v >> 12 & 1) != 0);
        }
    }

    private static final String FOE = "ohm_patio";
    public static final int SIZE = 18, COUNTDOWN = 40, LANTERN_TICKS = 600;
    private static final int ROOM_X = 4000, ROOM_GAP = 256;

    static final class Session {
        final int slot;
        Spec spec;
        Report report = new Report();
        CompoundTag before;
        final List<LivingEntity> foes = new ArrayList<>();
        final Map<UUID, Integer> states = new HashMap<>();
        int clock = -COUNTDOWN, respawn, swordHits, lanceHits;
        float flame = 1;
        boolean over, flameStage;
        Node preview;

        Session(int slot, Spec spec) { this.slot = slot; this.spec = spec; }
        boolean running() { return clock >= 0 && !over; }
        Vec3 centre() { return new Vec3(ROOM_X + slot * ROOM_GAP + 0.5, Layout.GROUND, 0.5); }
    }

    private static final Map<UUID, Session> open = new HashMap<>();

    private Yard() {}

    static Session session(ServerPlayer sp) { return open.isEmpty() ? null : open.get(sp.getUUID()); }
    public static boolean in(ServerPlayer sp) { return session(sp) != null; }
    public static boolean owns(Entity e) { return e != null && e.getPersistentData().getBoolean(FOE); }
    /** Nó emprestado pelo "Experimentar" (null fora dele). */
    public static Node preview(ServerPlayer sp) { Session s = session(sp); return s == null ? null : s.preview; }

    // ------------------------------------------------------------------ entrada
    /** Pedido da tela do pátio. Perto do Garrick para entrar; de dentro, troca de exercício. */
    public static void request(ServerPlayer sp, int packed) {
        Spec spec = Spec.unpack(packed);
        if (spec == null || spec.mode.trial() || Guild.q2(sp) < 2) return;
        if (spec.mode.boss() && !Journey.data(sp).has(JourneyData.F_BOSS_DEFEATED)) return;
        if (!in(sp) && !City.nearYard(sp)) { Journey.say(sp, 1, "", "ohm.patio.longe"); return; }
        start(sp, spec, null);
    }

    public static void enter(ServerPlayer sp, Mode mode) { start(sp, new Spec(mode, 0, 1, 0, true, false), null); }

    /** "Experimentar" na árvore: o nó vale só aqui dentro, com a arma da família na mão. */
    public static void tryNode(ServerPlayer sp, int id) {
        Node n = Node.byId(id);
        if (n == null || n.tree.family == null || Guild.q2(sp) < 2) return;
        if (!in(sp) && !City.nearYard(sp)) { Journey.say(sp, 1, "", "ohm.patio.longe"); return; }
        // Nó que depende da defesa certa se experimenta contra o golpe; os outros, no boneco.
        boolean needsFoe = n == Node.ESPADA_REPLICA || n == Node.ESPADA_VOLTA || n == Node.ESPADA_RETORNO || n == Node.LANCA_CONTRA || n == Node.LANCA_ROTA || n == Node.LANCA_PASSO;
        start(sp, new Spec(needsFoe ? Mode.BLUE : Mode.DUMMY, 0, 1, 0, true, false), n);
    }

    private static void start(ServerPlayer sp, Spec spec, Node preview) {
        if (!sp.isAlive() || sp.isSpectator() || sp.level().dimension() != Layout.ELDHOLLOW) return;
        Session s = session(sp);
        if (s == null) {
            if (Rest.inCombat(sp) || Talk.busy(sp)) { Journey.say(sp, 1, "", "ohm.patio.luta"); return; }
            Mounts.stow(sp);
            if (sp.isPassenger()) sp.stopRiding();
            sp.closeContainer();
            int slot = 0;
            while (taken(slot)) slot++;
            s = new Session(slot, spec);
            sp.setData(OhmAttachments.YARD, snapshot(sp)); // primeiro a cópia, depois qualquer mudança
            open.put(sp.getUUID(), s);
            room(sp.serverLevel(), s.centre());
        }
        s.spec = spec;
        s.preview = preview;
        if (spec.loan) loan(sp, preview == null ? null : preview.tree.family);
        restart(sp);
    }

    private static boolean taken(int slot) {
        for (Session s : open.values()) if (s.slot == slot) return true;
        return false;
    }

    private static void loan(ServerPlayer sp, Family first) {
        boolean lance = first == Family.LANCA;
        int a = put(sp, new ItemStack(OhmItems.ESPADA_TREINO.get())), b = put(sp, new ItemStack(OhmItems.LANCA_PATRULHA.get()));
        if (a >= 0) Loadout.assign(sp, (lance ? Loadout.Role.SECUNDARIA : Loadout.Role.PRINCIPAL).id << 8 | (a < 9 ? 36 + a : a));
        if (b >= 0) Loadout.assign(sp, (lance ? Loadout.Role.PRINCIPAL : Loadout.Role.SECUNDARIA).id << 8 | (b < 9 ? 36 + b : b));
        int hand = Loadout.slotOf(sp.getInventory(), Loadout.Role.PRINCIPAL);
        if (hand >= 0 && hand < 9) {
            sp.getInventory().selected = hand;
            sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(hand));
        }
    }

    /** Coloca a arma emprestada na barra. Sem espaço, ocupa o lugar de um item comum: a cópia devolve tudo na saída. */
    private static int put(ServerPlayer sp, ItemStack st) {
        var items = sp.getInventory().items;
        for (int i = 0; i < 9; i++) if (items.get(i).is(st.getItem()) && Arms.of(items.get(i)) != null) return i;
        for (int i = 0; i < 9; i++) if (items.get(i).isEmpty()) { items.set(i, st); return i; }
        for (int i = 8; i >= 0; i--) if (Arms.of(items.get(i)) == null) { items.set(i, st); return i; }
        return -1;
    }

    // ------------------------------------------------------------------ encontro
    /** Recomeça só o exercício: vida, doses e Energia cheias, inimigos novos, relatório limpo. */
    public static void restart(ServerPlayer sp) {
        Session s = session(sp);
        if (s == null || !sp.isAlive()) return;
        clear(s);
        s.report = new Report();
        s.clock = -COUNTDOWN;
        s.respawn = s.swordHits = s.lanceHits = 0;
        s.flame = 1;
        s.over = false;
        s.flameStage = s.spec.mode == Mode.LANTERN || s.spec.mode == Mode.TRIAL_SHORT;
        sp.removeAllEffects();
        sp.clearFire();
        sp.setHealth(sp.getMaxHealth());
        sp.getFoodData().setFoodLevel(20);
        sp.setData(OhmAttachments.RESONANCE, 3);
        Rest.refill(sp);
        com.ohm.combat.Vigor.restore(sp, 100);
        Lesson.replay(sp, s.spec.lessons);
        Vec3 c = s.centre();
        sp.teleportTo(sp.serverLevel(), c.x - 7, c.y, c.z, Set.of(), -90, 0);
        lamp(sp.serverLevel(), c, s.flameStage);
        Journey.sync(sp);
        hud(sp, s);
    }

    private static void clear(Session s) {
        for (LivingEntity e : s.foes) if (!e.isRemoved()) e.discard();
        s.foes.clear();
        s.states.clear();
    }

    private static <T extends Mob> T foe(Session s, ServerLevel lvl, T e, double dx, double dz) {
        if (e == null) return null;
        Vec3 c = s.centre();
        e.getPersistentData().putBoolean(FOE, true);
        e.moveTo(c.x + dx, c.y, c.z + dz, 90, 0);
        e.setYBodyRot(90);
        e.setYHeadRot(90);
        s.foes.add(e);
        return e;
    }

    private static void crawler(Session s, ServerLevel lvl, int style, double dx, double dz) {
        Rastejante r = foe(s, lvl, OhmEntities.RASTEJANTE.get().create(lvl), dx, dz);
        if (r == null) return;
        r.asTrial(style);
        lvl.addFreshEntity(r);
    }

    private static void spawn(ServerPlayer sp, Session s) {
        ServerLevel lvl = sp.serverLevel();
        switch (s.spec.mode) {
            case DUMMY -> dummy(s, lvl);
            case TRIAL -> { if (s.flameStage) crawler(s, lvl, 1, 9, 0); else dummy(s, lvl); }
            case BLUE, SURVIVE -> crawler(s, lvl, s.spec.mode == Mode.BLUE ? 1 : 0, 6, 0);
            case RED -> crawler(s, lvl, 2, 7, 0);
            case PAIR -> { crawler(s, lvl, 1, 6, -5); crawler(s, lvl, 2, 7, 5); }
            case LANTERN, TRIAL_SHORT -> crawler(s, lvl, 1, 9, 0);
            case POSTURE -> crawler(s, lvl, 0, 6, 0);
            default -> {
                Devorador d = foe(s, lvl, OhmEntities.DEVORADOR.get().create(lvl), 8, 0);
                if (d == null) return;
                d.asMemory(BlockPos.containing(s.centre()), Math.max(0, s.spec.mode.ordinal() - Mode.BOSS_P1.ordinal()), s.spec.repeat, s.spec.pace);
                lvl.addFreshEntity(d);
            }
        }
    }

    private static void dummy(Session s, ServerLevel lvl) {
        Boneco b = foe(s, lvl, OhmEntities.BONECO.get().create(lvl), 0, 0);
        if (b == null) return;
        b.plate(s.spec.plate);
        lvl.addFreshEntity(b);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        Session s = session(sp);
        if (s == null) return;
        Vec3 c = s.centre();
        if (sp.level().dimension() != Layout.ELDHOLLOW || Math.abs(sp.getX() - c.x) > SIZE + 3 || Math.abs(sp.getZ() - c.z) > SIZE + 3 || sp.getY() < c.y - 4) {
            // Fora da sala por qualquer motivo (comando, outro mod): encerra pelo caminho seguro.
            leave(sp);
            return;
        }
        if (s.over) return;
        // Um cartão de lição aberto para este exercício inteiro, inclusive o relógio.
        for (LivingEntity f : s.foes) if (Lesson.holds(f)) return;
        s.clock++;
        if (s.clock == 0) spawn(sp, s);
        if (s.clock < 0) { if (s.clock % 10 == 0) hud(sp, s); return; }
        count(s);
        advance(sp, s);
        if (!s.over && s.clock % 10 == 0) hud(sp, s);
    }

    /** Golpes que chegaram ao fim, contados pelo estado da criatura: vale mesmo quando ninguém foi atingido. */
    private static void count(Session s) {
        for (LivingEntity f : s.foes) {
            int now = f instanceof Rastejante r ? r.state() : f instanceof Devorador d ? 100 + d.state() : -1;
            Integer was = s.states.put(f.getUUID(), now);
            if (was == null || was == now) continue;
            if (was == Rastejante.ACTIVE || was == 100 + Devorador.ACTIVE) s.report.attacks++;
            if (now == Rastejante.BROKEN || now == 100 + Devorador.STUNNED) {
                s.report.breaks++;
                if (s.report.firstBreak < 0) s.report.firstBreak = s.clock;
            }
        }
    }

    private static void advance(ServerPlayer sp, Session s) {
        ServerLevel lvl = sp.serverLevel();
        boolean alive = false;
        for (LivingEntity f : s.foes) alive |= f.isAlive();
        Mode m = s.spec.mode;
        if (m == Mode.TRIAL && !s.flameStage) {
            if (s.swordHits >= 3 && s.lanceHits >= 3) {
                clear(s);
                s.flameStage = true;
                s.clock = -COUNTDOWN;
                lamp(lvl, s.centre(), true);
                Journey.say(sp, 1, "", "ohm.patio.prova.chama");
            }
            return;
        }
        if (s.flameStage) {
            Vec3 c = s.centre();
            boolean near = false;
            for (LivingEntity f : s.foes) near |= f.isAlive() && f.position().distanceTo(c) < 3 && f instanceof Rastejante r && r.state() != Rastejante.BROKEN && r.state() != Rastejante.EMERGE;
            s.flame = Math.max(0, Math.min(1, s.flame + (near ? -1f / 100 : 1f / 400))); // 5 s com um inimigo em cima apagam a chama
            if (s.flame <= 0) { end(sp, false); return; }
            if (s.clock == LANTERN_TICKS / 2) crawler(s, lvl, 2, 9, s.clock % 2 == 0 ? 7 : -7);
            if (!alive && ++s.respawn >= 40) { s.respawn = 0; crawler(s, lvl, 1, 9, (s.clock % 13) - 6); }
            if (s.clock >= LANTERN_TICKS) end(sp, true);
            return;
        }
        switch (m) {
            case DUMMY -> { }
            case POSTURE -> {
                if (s.report.breaks >= 3) end(sp, true);
                else if (s.clock >= 1200) end(sp, false);
                else if (!alive && ++s.respawn >= 20) { s.respawn = 0; crawler(s, lvl, 0, 6, (s.clock % 9) - 4); }
            }
            case SURVIVE -> {
                if (s.report.doses > 0) end(sp, false);
                else if (s.report.attacks >= 5) end(sp, true);
                else if (!alive && ++s.respawn >= 20) { s.respawn = 0; crawler(s, lvl, 0, 6, 0); }
            }
            case BOSS_P1, BOSS_P2 -> {
                float stop = Devorador.MAX_HP * (m == Mode.BOSS_P1 ? Devorador.PRESSURE_AT : Devorador.DESPAIR_AT);
                if (!alive || s.foes.get(0).getHealth() < stop) end(sp, true);
            }
            default -> { if (!alive) end(sp, true); }
        }
    }

    /** Fecha o exercício e mostra o relatório; o jogador continua na sala para repetir, trocar ou sair. */
    private static void end(ServerPlayer sp, boolean won) {
        Session s = session(sp);
        if (s == null || s.over) return;
        s.over = true;
        clear(s);
        sp.setHealth(sp.getMaxHealth());
        sp.clearFire();
        CompoundTag t = s.report.tag(s.spec.mode, Math.max(0, s.clock), won);
        t.putInt("pedido", s.spec.pack());
        if (s.before != null && s.before.getInt("modo") == s.spec.mode.ordinal()) t.put("anterior", s.before);
        CompoundTag keep = t.copy();
        keep.remove("anterior");
        s.before = keep;
        PacketDistributor.sendToPlayer(sp, new Payloads.State("relatorio", t));
        if (won && s.spec.mode.trial()) Guild.trialDone(sp);
    }

    private static void hud(ServerPlayer sp, Session s) {
        CompoundTag t = new CompoundTag();
        t.putInt("modo", s.spec.mode.ordinal());
        t.putInt("pedido", s.spec.pack());
        t.putInt("relogio", s.clock);
        if (s.flameStage) t.putFloat("chama", s.flame);
        if (s.spec.mode == Mode.TRIAL && !s.flameStage) { t.putInt("espada", Math.min(3, s.swordHits)); t.putInt("lanca", Math.min(3, s.lanceHits)); }
        t.putInt("posturas", s.report.breaks);
        t.putInt("ataques", s.report.attacks);
        t.putFloat("dano", s.report.dealt);
        if (s.preview != null) t.putInt("no", s.preview.ordinal());
        PacketDistributor.sendToPlayer(sp, new Payloads.State("patio", t));
    }

    // ------------------------------------------------------------------ saída e proteção do progresso
    private static CompoundTag snapshot(ServerPlayer sp) {
        CompoundTag t = new CompoundTag();
        t.put("bolsa", sp.getInventory().save(new ListTag()));
        t.putInt("mao", sp.getInventory().selected);
        t.putFloat("vida", sp.getHealth());
        t.putFloat("absorcao", sp.getAbsorptionAmount());
        t.putInt("fome", sp.getFoodData().getFoodLevel());
        t.putInt("doses", sp.getData(OhmAttachments.POTIONS));
        t.putInt("energia", sp.getData(OhmAttachments.ENERGY));
        t.putInt("carga", sp.getData(OhmAttachments.RESONANCE));
        ListTag fx = new ListTag();
        sp.getActiveEffects().forEach(e -> fx.add(e.save()));
        t.put("efeitos", fx);
        t.putDouble("x", sp.getX());
        t.putDouble("y", sp.getY());
        t.putDouble("z", sp.getZ());
        t.putFloat("giro", sp.getYRot());
        return t;
    }

    private static void restore(ServerPlayer sp, boolean online) {
        CompoundTag t = sp.getData(OhmAttachments.YARD);
        if (t.isEmpty()) return;
        sp.getInventory().load(t.getList("bolsa", Tag.TAG_COMPOUND));
        sp.getInventory().selected = t.getInt("mao");
        sp.removeAllEffects();
        for (Tag e : t.getList("efeitos", Tag.TAG_COMPOUND)) {
            var fx = net.minecraft.world.effect.MobEffectInstance.load((CompoundTag) e);
            if (fx != null) sp.addEffect(fx);
        }
        sp.setHealth(Math.max(1, t.getFloat("vida")));
        sp.setAbsorptionAmount(t.getFloat("absorcao"));
        sp.getFoodData().setFoodLevel(t.getInt("fome"));
        sp.setData(OhmAttachments.POTIONS, t.getInt("doses"));
        sp.setData(OhmAttachments.ENERGY, t.getInt("energia"));
        sp.setData(OhmAttachments.RESONANCE, t.getInt("carga"));
        double x = t.getDouble("x"), y = t.getDouble("y"), z = t.getDouble("z");
        float yaw = t.getFloat("giro");
        sp.setData(OhmAttachments.YARD, new CompoundTag());
        ServerLevel lvl = sp.server.getLevel(Layout.ELDHOLLOW);
        if (online && lvl != null) {
            sp.teleportTo(lvl, x, y, z, Set.of(), yaw, 0);
            sp.inventoryMenu.broadcastFullState();
            sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(sp.getInventory().selected));
            Journey.sync(sp);
        } else sp.moveTo(x, y, z, yaw, 0); // desconectando: o arquivo é gravado logo depois, já com tudo de volta
    }

    public static void leave(ServerPlayer sp) {
        Session s = open.remove(sp.getUUID());
        if (s == null) return;
        clear(s);
        Lesson.replay(sp, false);
        sp.closeContainer();
        restore(sp, true);
        PacketDistributor.sendToPlayer(sp, new Payloads.State("patio", new CompoundTag()));
        if (Guild.q2(sp) == 1) Journey.say(sp, 1, "", "ohm.dica.garrick.volta");
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        Session s = open.remove(sp.getUUID());
        if (s == null) return;
        clear(s);
        restore(sp, false);
    }

    /** O servidor caiu com alguém lá dentro: a cópia estava no arquivo do jogador e volta agora. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && !in(sp)) restore(sp, true);
    }

    /** Cair no pátio encerra o exercício. Não é morte: nada da campanha a vê. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void death(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || !in(sp)) return;
        event.setCanceled(true);
        sp.setHealth(sp.getMaxHealth());
        end(sp, false);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void stale(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        Entity e = event.getEntity();
        if (event.loadedFromDisk() && owns(e) || e instanceof ItemEntity && e.getX() > ROOM_X - 64) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void toss(ItemTossEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer sp) || !in(sp)) return;
        event.setCanceled(true); // o item some da mão, mas a cópia da entrada devolve a bolsa inteira
        sp.getInventory().add(event.getEntity().getItem());
    }

    /** Baús e bancadas de fora (outros mods) ficam fechados aqui: nada entra nem sai. */
    @SubscribeEvent
    public static void container(PlayerContainerEvent.Open event) {
        if (event.getEntity() instanceof ServerPlayer sp && in(sp)) sp.server.execute(() -> { if (in(sp) && sp.containerMenu != sp.inventoryMenu) sp.closeContainer(); });
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void drops(LivingDropsEvent event) { if (owns(event.getEntity())) event.setCanceled(true); }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void xp(LivingExperienceDropEvent event) { if (owns(event.getEntity())) event.setCanceled(true); }

    // ------------------------------------------------------------------ medida
    @SubscribeEvent
    public static void damage(LivingDamageEvent.Post event) {
        if (open.isEmpty() || event.getNewDamage() <= 0) return;
        if (event.getEntity() instanceof ServerPlayer hurt) {
            Session s = session(hurt);
            if (s != null && s.running()) s.report.taken += event.getNewDamage();
        } else if (owns(event.getEntity()) && event.getSource().getEntity() instanceof ServerPlayer sp) {
            Session s = session(sp);
            if (s == null || !s.running()) return;
            s.report.dealt += event.getNewDamage();
            s.report.hits++;
            Arms.Profile a = Arms.of(sp.getMainHandItem());
            if (a != null && a.family() == Family.ESPADA) s.swordHits++;
            else if (a != null) s.lanceHits++;
        }
    }

    // ------------------------------------------------------------------ sala
    private static ServerLevel w;
    private static void set(int x, int y, int z, Block b) { set(x, y, z, b.defaultBlockState()); }
    private static void set(int x, int y, int z, BlockState b) { w.setBlock(new BlockPos(x, y, z), b, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); }

    /** A lanterna do meio existe só nos exercícios da chama; nos outros o centro fica livre. */
    private static void lamp(ServerLevel lvl, Vec3 c, boolean lit) {
        w = lvl;
        int x = (int) Math.floor(c.x), z = (int) Math.floor(c.z), y = Layout.GROUND;
        set(x, y, z, lit ? Blocks.POLISHED_DEEPSLATE_WALL : Blocks.AIR);
        set(x, y + 1, z, lit ? Blocks.LANTERN : Blocks.AIR);
        w = null;
    }

    /** Pátio coberto de 37 × 37: laje escura, quatro pilares que servem de abrigo do pulso, lanternas e estandartes. */
    private static void room(ServerLevel lvl, Vec3 c) {
        int cx = (int) Math.floor(c.x), cz = (int) Math.floor(c.z), g = Layout.GROUND - 1, h = 9;
        if (lvl.getBlockState(new BlockPos(cx, g - 1, cz)).is(Blocks.CHISELED_DEEPSLATE)) return;
        for (int x = cx - SIZE - 1 >> 4; x <= cx + SIZE + 1 >> 4; x++) for (int z = cz - SIZE - 1 >> 4; z <= cz + SIZE + 1 >> 4; z++) lvl.getChunk(x, z);
        w = lvl;
        for (int dx = -SIZE - 1; dx <= SIZE + 1; dx++) for (int dz = -SIZE - 1; dz <= SIZE + 1; dz++) {
            int x = cx + dx, z = cz + dz, e = Math.max(Math.abs(dx), Math.abs(dz));
            boolean wall = e == SIZE + 1;
            set(x, g - 1, z, Blocks.DEEPSLATE);
            boolean ring = Math.abs(Math.hypot(dx, dz) - 9) < 0.5;
            set(x, g, z, ring ? Blocks.CUT_COPPER : (dx * 7 + dz * 3 & 15) == 0 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES);
            for (int k = 1; k <= h; k++) set(x, g + k, z, !wall ? Blocks.AIR : k == 1 || k == h ? Blocks.POLISHED_DEEPSLATE : (dx + dz) % 6 == 0 ? Blocks.DARK_OAK_LOG : Blocks.BLUE_TERRACOTTA);
            set(x, g + h + 1, z, (dx % 6 == 0 || dz % 6 == 0) ? Blocks.DARK_OAK_PLANKS : Blocks.DEEPSLATE_TILES);
            if (!wall && dx % 6 == 0 && dz % 6 == 0) {
                set(x, g + h, z, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
                set(x, g + 4, z, Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 13));
            }
        }
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2)
            for (int dx = 0; dx < 2; dx++) for (int dz = 0; dz < 2; dz++) for (int k = 1; k <= 5; k++)
                set(cx + sx * 9 + dx, g + k, cz + sz * 9 + dz, k == 5 ? Blocks.CHISELED_DEEPSLATE : Blocks.POLISHED_DEEPSLATE);
        set(cx, g - 1, cz, Blocks.CHISELED_DEEPSLATE); // marca de sala pronta (por último)
        w = null;
        OhmMod.LOGGER.info("[OHM] sala do pátio montada em {} {}", cx, cz);
    }
}
