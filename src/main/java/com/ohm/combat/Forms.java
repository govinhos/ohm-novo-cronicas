package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.combat.Powers.Act;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Power;
import com.ohm.registry.OhmSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Executa os golpes da tabela {@link Powers} (0.10.5): marca o tempo, acha quem está na forma, fere, prende, puxa. O desenho sai com
 * as mesmas medidas. É dano secundário: não conta como golpe da arma, então não arma outro poder, não devolve vigor e não vale
 * como aparo ({@link #striking}).
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Forms {
    /** Ticks entre as batidas de uma zona. */
    public static final int PULSE = 10;
    private static final int LIMIT = 48;

    /** Uma habilidade em curso: quem usou, de onde e o que já tocou. */
    static final class Cast {
        final UUID owner;
        final ServerLevel level;
        final Power power;
        final int k, start;
        final Vec3 contact, dir;
        final Arms.Profile arm;
        final double scale;
        /** Quantos toques feriram: a ação que erra custa mais (Tendão de Caça). */
        int hits;
        /** Rente ao chão: o primeiro degrau alto para o golpe (Linha Rasante). */
        boolean low;
        /** Reação de grupo: fere, mas não deixa outra marca. */
        boolean quiet;
        Cast(ServerPlayer sp, Power power, int k, Vec3 contact, Vec3 dir, double scale) {
            owner = sp.getUUID(); level = sp.serverLevel(); start = now(sp); arm = Arms.of(sp.getMainHandItem());
            this.power = power; this.k = k; this.contact = contact; this.dir = dir;
            this.scale = scale * (arm == null ? 1 : Powers.Grip.scale(arm.family()));
        }
    }

    private record Task(Cast cast, Beat beat, int at) {}

    private static final List<Task> tasks = new ArrayList<>();
    private static boolean striking, crowning;

    private Forms() {}

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }
    /** Um golpe de poder está ferindo agora. */
    static boolean striking() { return striking; }
    /** E é de uma suprema: os pulsos dela não rendem Ímpeto. */
    static boolean crowning() { return crowning; }

    static Vec3 flat(Vec3 d) { Vec3 f = new Vec3(d.x, 0, d.z); return f.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : f.normalize(); }

    static Cast run(ServerPlayer sp, Power p, int k, Vec3 contact, double scale) {
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        Cast c = new Cast(sp, p, k, contact, flat(Spells.dir(sp)), scale);
        if (arm == null) return c;
        queue(c, Powers.beats(p, k, arm));
        return c;
    }

    /** Golpe de medidas próprias (reações de grupo, trajetos), com o corpo e as regras dos demais. */
    static Cast run(ServerPlayer sp, Power p, int k, Vec3 contact, Vec3 dir, double scale, List<Beat> beats) {
        Cast c = new Cast(sp, p, k, contact, flat(dir), scale);
        queue(c, beats);
        return c;
    }

    private static void queue(Cast c, List<Beat> beats) {
        for (Beat b : beats) {
            if (tasks.size() >= LIMIT) break;
            tasks.add(new Task(c, b, c.start + b.delay()));
        }
    }

    static void cancel(ServerPlayer sp) { tasks.removeIf(t -> t.cast.owner.equals(sp.getUUID())); }

    @SubscribeEvent
    public static void world(ServerTickEvent.Post event) {
        if (tasks.isEmpty()) return;
        int now = event.getServer().getTickCount();
        for (Task t : new ArrayList<>(tasks)) {
            if (now < t.at || !tasks.contains(t)) continue;
            ServerPlayer sp = event.getServer().getPlayerList().getPlayer(t.cast.owner);
            boolean zone = t.beat.shape() == Powers.Shape.ZONE;
            if (sp == null || !sp.isAlive() || sp.level() != t.cast.level || !zone || now - t.at >= t.beat.b()) tasks.remove(t);
            if (sp == null || !sp.isAlive() || sp.level() != t.cast.level || zone && ((now - t.at) % PULSE != 0 || now - t.at >= t.beat.b())) continue;
            beat(sp, t.cast, t.beat, now == t.at);
        }
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { tasks.clear(); }

    // ------------------------------------------------------------------ um golpe
    private static void beat(ServerPlayer sp, Cast c, Beat b, boolean first) {
        Vec3 base = b.self() ? sp.position() : ground(sp, c.contact), dir = b.self() && b.shape() != Powers.Shape.LINE ? flat(Spells.dir(sp)) : c.dir;
        Vec3 at = base.add(dir.scale(b.ahead()));
        double a = b.shape() == Powers.Shape.CHAIN ? b.a() : b.a() * c.scale, w = b.shape() == Powers.Shape.LINE || b.shape() == Powers.Shape.CROSS ? b.b() * c.scale : b.b();
        if (b.shape() == Powers.Shape.LINE) { // para na parede, na altura do peito
            Vec3 up = at.add(0, c.low ? 0.35 : 1, 0);
            a = Math.max(0.6, Spells.wall(sp, up, up.add(dir.scale(a))).distanceTo(up));
        }
        if (b.shape() == Powers.Shape.CHAIN) { chain(sp, c, b, b.self() ? at.add(0, 1.1, 0) : c.contact); return; }
        if (first) {
            WeaponFx.send(c.level, at, WeaponFx.FORM, c.arm, c.k, c.power.ordinal(), b.shape().ordinal(), at, dir, a, w, b.act().ordinal(), life(b));
            sound(c, at, b);
        }
        List<LivingEntity> in = new ArrayList<>(Spells.near(sp, at, a + 1.5));
        final double reach = a;
        in.removeIf(e -> !inside(b.shape(), at, dir, reach, w, e) || !Spells.clear(sp, at.add(0, 1, 0), e));
        for (LivingEntity e : in) hit(sp, c, b, e, at, dir);
    }

    static int life(Beat b) { return b.shape() == Powers.Shape.ZONE ? (int) b.b() : b.shape() == Powers.Shape.PILLAR ? 16 : 14; }

    /** A mesma conta para ferir e para o desenho da ficha: distância pela borda do corpo. */
    private static boolean inside(Powers.Shape s, Vec3 at, Vec3 dir, double a, double b, LivingEntity e) {
        Vec3 to = e.position().subtract(at);
        if (Math.abs(to.y) > 2.6) return false;
        Vec3 f = new Vec3(to.x, 0, to.z);
        double r = e.getBbWidth() / 2, along = f.dot(dir), off = Math.abs(f.dot(Spells.right(dir))), far = f.length();
        return switch (s) {
            case LINE -> along > -r && along < a + r && off < b + r;
            case CROSS -> far < a / 2 + r;
            case ARC -> far < a + r && (b >= Math.PI - 0.01 || far < 0.6 + r || along / Math.max(0.01, far) > Math.cos(Math.min(Math.PI, b + r / Math.max(0.5, far))));
            default -> far < a + r;
        };
    }

    private static void hit(ServerPlayer sp, Cast c, Beat b, LivingEntity e, Vec3 at, Vec3 dir) {
        boolean crown = c.k >= Powers.CROWN;
        if (crown && !crowned(c, e)) return;
        c.hits++;
        boolean big = Spells.heavy(e);
        Vec3 out = e.position().subtract(at), way = b.act() == Act.PUSH && out.horizontalDistanceSqr() > 0.01 ? out : dir;
        striking = true;
        crowning = crown;
        float part = !crown ? 1 : big && c.k == Powers.CROWN + 1 && c.power == Power.ORUN && c.hits > 1 ? 0.3f : 1; // Bosque: o chefe só sente inteiro o primeiro pulso
        try { Spells.wound(sp, e, b.damage(), part * b.posture() * (b.act() == Act.BREAK ? 1.3f : 1) + (big && b.act() != Act.NONE ? 3 : 0), way, b.act() == Act.PUSH ? 0.55 : 0.05); }
        finally { striking = false; }
        if (!c.quiet) Manifest.marked(sp, c, e);
        crowning = false;
        if (b.act() == Act.HOOK) hook(sp, c, e, big);
        if (big) return;
        switch (b.act()) {
            case PULL -> pull(e, at, 0.42);
            case PIN -> { if (e instanceof Poised p) p.interrupt(); Spells.bind(e, 1, b.shape() == Powers.Shape.ZONE ? PULSE + 2 : 26); }
            case LIFT -> { e.setDeltaMovement(0, 0.52 * (1 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)), 0); e.hurtMarked = true; if (e instanceof Poised p) p.interrupt(); }
            case BREAK -> { if (e instanceof Poised p) p.interrupt(); }
            default -> { }
        }
    }

    /** Duas supremas ao mesmo tempo não se somam no mesmo alvo: vale a de quem chegou primeiro, por dois segundos. */
    private static final java.util.Map<LivingEntity, Object[]> crowns = new java.util.WeakHashMap<>();
    private static boolean crowned(Cast c, LivingEntity e) {
        int n = c.level.getServer().getTickCount();
        Object[] was = crowns.get(e);
        if (was != null && !was[0].equals(c.owner) && n - (int) was[1] < 40) return false;
        crowns.put(e, new Object[] {c.owner, n});
        return true;
    }

    static void pull(LivingEntity e, Vec3 to, double k) {
        Vec3 v = new Vec3(to.x - e.getX(), 0, to.z - e.getZ());
        double d = v.length();
        if (d < 0.5) return;
        v = v.scale(Math.min(k, d * 0.25) * (1 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)) / d);
        e.setDeltaMovement(v.x, 0.12, v.z);
        e.hurtMarked = true;
    }

    /** O fio prende: o leve vem, o pesado traz o jogador até ele, sem atravessar parede nem sair do chão. */
    private static void hook(ServerPlayer sp, Cast c, LivingEntity e, boolean big) {
        Vec3 mid = e.getBoundingBox().getCenter();
        WeaponFx.send(c.level, mid, WeaponFx.THREAD, c.arm, c.k, c.power.ordinal(), sp.position().add(0, 1.1, 0), mid, 10);
        if (!big) { pull(e, sp.position().add(c.dir.scale(1.6)), 0.75); return; }
        if (c.hits > 1) return;
        Vec3 way = flat(e.position().subtract(sp.position()));
        double gap = Math.min(3, sp.distanceTo(e) - e.getBbWidth() / 2 - 1.2), far = gap < 0.3 ? 0 : Bow.room(sp, way, gap);
        if (far < 0.3) return;
        sp.setDeltaMovement(way.x * far * 0.36, 0.1, way.z * far * 0.36);
        sp.hurtMarked = true;
    }

    /** Salta de alvo em alvo a partir do contato, sem repetir. */
    private static void chain(ServerPlayer sp, Cast c, Beat b, Vec3 from) {
        Set<Integer> seen = new HashSet<>();
        if (!b.self()) for (LivingEntity e : Spells.near(sp, c.contact, 0.9)) seen.add(e.getId()); // quem já levou o contato
        for (int i = 0; i < (int) b.b(); i++) {
            LivingEntity to = null;
            for (LivingEntity e : Spells.near(sp, from, b.a())) if (!seen.contains(e.getId()) && Spells.clear(sp, from, e) && (to == null || e.distanceToSqr(from) < to.distanceToSqr(from))) to = e;
            if (to == null) {
                if (i > 0) return;
                for (LivingEntity e : Spells.near(sp, from, 1.6)) to = e; // um alvo só: volta nele
                if (to == null) return;
            }
            seen.add(to.getId());
            Vec3 at = to.getBoundingBox().getCenter();
            WeaponFx.send(c.level, at, WeaponFx.THREAD, c.arm, c.k, c.power.ordinal(), from, at, 12);
            hit(sp, c, b, to, from, flat(at.subtract(from)));
            if (i < 2) sound(c, at, b);
            if (!b.self()) from = at;
        }
    }

    /** O piso logo abaixo, para o desenho não flutuar. */
    static Vec3 ground(ServerPlayer sp, Vec3 p) {
        Vec3 top = p.add(0, 0.3, 0), low = Spells.wall(sp, top, top.add(0, -5, 0));
        return low.y <= top.y - 4.99 ? p : low;
    }

    private static final String[][] VOICE = {{}, {"aethr_corte", "aethr_poco", "aethr_corte"}, {"orun_brasa", "orun_raiz", "orun_vapor"}, {"nhar_garra", "nhar_placa", "nhar_garra"}};

    private static void sound(Cast c, Vec3 at, Beat b) {
        double wide = b.shape() == Powers.Shape.RING || b.shape() == Powers.Shape.ARC ? b.a() : b.shape() == Powers.Shape.LINE ? 2 : 1;
        c.level.playSound(null, at.x, at.y, at.z, OhmSounds.extra(VOICE[c.power.ordinal()][Powers.branch(c.k)]), SoundSource.PLAYERS, 0.9f, (float) Math.max(0.75, 1.2 - 0.08 * wide));
        if (!Spells.wields(c.arm)) c.level.playSound(null, at.x, at.y, at.z, OhmSounds.impact(c.arm.preset()), SoundSource.PLAYERS, 0.5f, c.k >= Powers.CROWN ? 0.7f : 0.85f); // a matéria da arma por baixo da do poder
    }
}
