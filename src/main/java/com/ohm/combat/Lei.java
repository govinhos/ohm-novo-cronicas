package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.creature.Rank;
import com.ohm.entity.Arremesso;
import com.ohm.entity.Devorador;
import com.ohm.net.Payloads;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 0.10.47: as duas leis que o Aethr muda nos outros, e que valem também para chefe.
 *
 * <p><b>A hora.</b> {@link #slow} faz a criatura (ou o que ela atirou) viver mais devagar: ela só vive parte dos ticks, nos dois lados, e com isso o relógio do
 * golpe, o corpo, o passo e o sinal no chão desaceleram juntos. O golpe anunciado continua terminando; quem ganha tempo é o jogador. O desenho não anda aos
 * saltos porque o cliente reparte cada tick vivido pelo tempo que ele durou ({@link #part}).</p>
 *
 * <p><b>O peso.</b> {@link #pull} arrasta quem o empurrão comum não move, {@link #raise} tira do chão e {@link #drop} devolve com a queda. Num chefe isso larga o golpe
 * que ele ainda preparava ({@link Rank.Bearer#uproot}) e a queda o deixa aberto; depois ele resiste por {@link #RESIST} ticks. Golpe que já saiu não se interrompe.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Lei {
    /** Quem pede a lentidão. Cada pedido vence sozinho e vale o mais forte dos que estão de pé. */
    static final int WELL = 0, BUBBLE = 1, WEIGHT = 2, INSTANT = 3;
    private static final int ASKS = 4;
    /** Ticks em que um chefe não sai do chão nem se ajoelha outra vez. */
    public static final int RESIST = 160;

    // ------------------------------------------------------------------ a hora
    private static final class Warp {
        final float[] rate = new float[ASKS];
        final int[] until = new int[ASKS];
        /** Ritmo de agora, o que se quer, e quanto do próximo tick já foi vivido. */
        float now = 1, goal = 1, step = 1, acc, told = 1;
        double x, y, z;
        float yaw, pitch;
        { java.util.Arrays.fill(until, -1); }
    }

    /** Um mapa por lado: no mundo local os dois vivem no mesmo programa, e a entidade de um é "igual" à do outro. */
    private static final Map<Entity, Warp> served = new WeakHashMap<>(), drawn = new WeakHashMap<>();

    private Lei() {}

    /** A criatura vive a {@code rate} (0 a 1) do ritmo por {@code ticks}. */
    static void slow(Entity e, double rate, int ticks, int ask) {
        if (e.level().getServer() == null || !e.isAlive()) return;
        Warp w = served.computeIfAbsent(e, k -> new Warp());
        w.rate[ask] = (float) Mth.clamp(rate, 0.05, 1);
        w.until[ask] = e.level().getServer().getTickCount() + ticks;
    }

    /** O servidor avisou o ritmo novo desta entidade (cliente). */
    public static void heard(Entity e, float rate) {
        Warp w = drawn.get(e);
        if (w == null) { if (rate >= 1) return; drawn.put(e, w = new Warp()); }
        w.goal = rate;
    }

    /** Quanto do tick em curso já passou para esta entidade: é o {@code partialTick} dela. Só no cliente. */
    public static float part(Entity e, float pt) {
        if (drawn.isEmpty()) return pt;
        Warp w = drawn.get(e);
        return w == null ? pt : w.acc + w.step * pt;
    }

    /** 1 no ritmo de sempre, perto de 0 quase parada. Só no cliente. */
    public static float pace(Entity e) { Warp w = drawn.isEmpty() ? null : drawn.get(e); return w == null ? 1 : w.now; }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void live(EntityTickEvent.Pre event) {
        Entity e = event.getEntity();
        boolean client = e.level().isClientSide;
        Map<Entity, Warp> all = client ? drawn : served;
        if (all.isEmpty()) return;
        Warp w = all.get(e);
        if (w == null) return;
        if (!e.isAlive()) { all.remove(e); return; }
        w.acc += w.step;
        boolean lives = w.acc >= 0.9999f;
        if (lives) w.acc = Math.max(0, w.acc - 1);
        w.now += (w.goal - w.now) * 0.34f;
        if (Math.abs(w.goal - w.now) < 0.015f) w.now = w.goal;
        w.step = w.now;
        if (w.now >= 1) { // de volta ao ritmo: a fração que sobrou se gasta aos poucos, sem salto
            if (w.acc < 0.001f && lives) { all.remove(e); return; }
            w.step = 1 - Math.min(w.acc, 0.12f);
        }
        if (lives) {
            if (client) { w.x = e.xOld; w.y = e.yOld; w.z = e.zOld; w.yaw = e.yRotO; w.pitch = e.xRotO; }
            return;
        }
        event.setCanceled(true);
        e.tickCount--; // o relógio dela não andou
        if (e instanceof LivingEntity l) { // a carne é a mesma: quem bate nela bate no ritmo de quem está de fora
            if (l.invulnerableTime > 0) l.invulnerableTime--;
            if (l.hurtTime > 0) l.hurtTime--;
        }
        if (client) { // o mundo guardou a posição de agora como a anterior; o trecho que ela ainda percorre é o de antes
            e.xo = e.xOld = w.x; e.yo = e.yOld = w.y; e.zo = e.zOld = w.z;
            e.yRotO = w.yaw; e.xRotO = w.pitch;
        }
    }

    // ------------------------------------------------------------------ o peso
    private static final class Lift {
        final UUID by;
        final double from, high;
        final boolean mute;
        int age, fall = -1, floor;
        Lift(UUID by, double from, double high, boolean mute) { this.by = by; this.from = from; this.high = high; this.mute = mute; }
    }

    private static final Map<LivingEntity, Lift> aloft = new HashMap<>();
    private static final Map<LivingEntity, Integer> firm = new WeakHashMap<>();
    /** Ticks no ar antes de cair por conta própria. */
    private static final int MOST = 120;

    /** Está no ar por esta lei: não age. */
    public static boolean held(Entity e) { return !aloft.isEmpty() && e instanceof LivingEntity l && aloft.containsKey(l); }

    static boolean resists(LivingEntity e) { return e.level().getServer() != null && e.level().getServer().getTickCount() < firm.getOrDefault(e, 0); }

    /** O golpe dele já saiu, ou ele está em cena: nada o arrasta. */
    private static boolean striking(LivingEntity e) {
        if (e instanceof Devorador d) return d.state() == Devorador.ACTIVE || d.committed() && d.state() != Devorador.WINDUP;
        return e instanceof Rank.Bearer b && b.committed() && !(e instanceof Poised p && p.state() == 2);
    }

    /** Puxa para {@code to}. Chefe vem devagar, com o corpo inteiro, sem cair de beirada; enquanto prepara um golpe vem menos. */
    static void pull(LivingEntity e, Vec3 to, double light, double heavy) {
        if (held(e) || Juggle.held(e)) return;
        if (!Spells.heavy(e)) { if (light > 0) Forms.pull(e, to, light); return; }
        if (striking(e)) return;
        Vec3 v = new Vec3(to.x - e.getX(), 0, to.z - e.getZ());
        double d = v.length(), rest = 0.6 + e.getBbWidth() * 0.35;
        if (d < rest) return;
        v = v.scale(Math.min(heavy * (e instanceof Rank.Bearer b && b.committed() ? 0.45 : 1), d - rest) / d);
        AABB box = e.getBoundingBox().deflate(0.05, 0, 0.05).move(v);
        if (e.level().noCollision(e, box.move(0, -1.2, 0))) return;
        e.move(MoverType.SELF, v);
        e.hasImpulse = true;
    }

    /** Tira do chão. Falso se ela resiste, se o golpe já saiu ou se não há espaço em cima. */
    static boolean raise(ServerPlayer sp, LivingEntity e) {
        if (!(e instanceof Mob m) || held(e) || Juggle.held(e) || e.isPassenger() || e.isVehicle() || resists(e)) return false;
        boolean heavy = Spells.heavy(e);
        double want = heavy ? Mth.clamp(2.7 - e.getBbWidth() * 0.32, 1.0, 2.2) : 2.3 + 0.12 * (e.getId() % 6), high = 0;
        AABB box = e.getBoundingBox().deflate(0.05, 0, 0.05);
        while (high < want && e.level().noCollision(e, box.move(0, high + 0.3, 0))) high += 0.3;
        if (high < 0.6 || e instanceof Rank.Bearer b && !b.uproot()) return false;
        aloft.put(e, new Lift(sp.getUUID(), e.getY(), Math.min(want, high), m.isNoAi()));
        m.getNavigation().stop();
        m.setNoAi(true);
        e.getPersistentData().putBoolean(Juggle.HELD, true); // se o mundo fechar agora, quem a devolve ao abrir é o Juggle
        e.setDeltaMovement(Vec3.ZERO);
        return true;
    }

    /** O peso volta para tudo o que esta pessoa ergueu. {@code floor}: ticks que um chefe fica aberto depois do chão. */
    static void drop(ServerPlayer sp, int floor) {
        for (Lift l : aloft.values()) if (l.fall < 0 && l.by.equals(sp.getUUID())) { l.fall = 0; l.floor = floor; }
    }

    /** O peso o põe de joelhos onde está. Falso se resistiu ou se o golpe já tinha saído. */
    static boolean fell(LivingEntity e, int ticks) {
        if (held(e) || Juggle.held(e) || resists(e) || !(e instanceof Rank.Bearer b) || !b.uproot()) return false;
        b.land(ticks);
        if (Spells.heavy(e)) firm.put(e, e.level().getServer().getTickCount() + RESIST + ticks);
        return true;
    }

    private static void lift(LivingEntity e, Lift l) {
        l.age++;
        if (l.fall < 0 && (l.age > MOST || e instanceof Rank.Bearer b && b.committed())) { l.fall = 0; l.floor = 0; }
        double dy;
        if (l.fall < 0) {
            double g = Mth.clamp(l.age / 11.0, 0, 1);
            dy = l.from + l.high * (1 - Math.pow(1 - g, 3)) + 0.07 * Math.sin(l.age * 0.22 + e.getId()) * g - e.getY();
        } else dy = ++l.fall < 2 ? 0.06 : -0.42 * (l.fall - 1); // um instante sem peso nenhum, e ele volta inteiro
        e.move(MoverType.SELF, new Vec3(0, dy, 0));
        e.setDeltaMovement(Vec3.ZERO);
        e.fallDistance = 0; // quem fere é o golpe do chão, uma vez
        e.hasImpulse = true;
    }

    private static void land(LivingEntity e, Lift l) {
        if (e instanceof Mob m) m.setNoAi(l.mute);
        e.getPersistentData().remove(Juggle.HELD);
        if (!e.isAlive() || e.isRemoved()) return;
        if (e instanceof Rank.Bearer b) b.land(l.floor);
        if (Spells.heavy(e)) firm.put(e, e.level().getServer().getTickCount() + RESIST + l.floor);
    }

    /** O que os inimigos atiraram e ainda voa perto daqui. O que já foi devolvido por um aparo é do jogador. */
    static List<Projectile> shots(ServerPlayer sp, Vec3 c, double r) {
        return sp.level().getEntitiesOfClass(Projectile.class, new AABB(c, c).inflate(r), p -> p.isAlive() && !(p instanceof Arremesso a && a.returned()) && p.getOwner() instanceof Mob && !(p.getOwner() instanceof Player) && p.position().distanceTo(c) <= r);
    }

    // ------------------------------------------------------------------ andamento
    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        int n = event.getServer().getTickCount();
        if (!served.isEmpty()) for (Map.Entry<Entity, Warp> x : new ArrayList<>(served.entrySet())) {
            Warp w = x.getValue();
            float goal = 1;
            for (int i = 0; i < ASKS; i++) if (w.until[i] >= n) goal = Math.min(goal, w.rate[i]);
            w.goal = goal;
            if (Math.abs(goal - w.told) < 0.02f && (goal < 1 || w.told == 1)) continue;
            w.told = goal;
            CompoundTag t = new CompoundTag();
            t.putInt("id", x.getKey().getId());
            t.putFloat("ritmo", goal);
            PacketDistributor.sendToPlayersTrackingEntity(x.getKey(), new Payloads.State("hora", t));
        }
        if (aloft.isEmpty()) return;
        for (Map.Entry<LivingEntity, Lift> x : new ArrayList<>(aloft.entrySet())) {
            LivingEntity e = x.getKey();
            Lift l = x.getValue();
            boolean gone = !e.isAlive() || e.isRemoved();
            if (!gone) lift(e, l);
            if (!gone && (l.fall < 2 || !e.verticalCollisionBelow && l.fall < 24)) continue;
            aloft.remove(e);
            land(e, l);
        }
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { served.clear(); aloft.clear(); firm.clear(); }
}
