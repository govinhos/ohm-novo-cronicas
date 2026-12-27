package com.ohm.combat;

import com.ohm.compat.EpicFightServer;
import com.ohm.registry.OhmSounds;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * O que o Arco da Mata faz sem puxar a corda inteira (0.10.37, orientação 056). O momento escolhe: saindo da esquiva, um leque de três; correndo, um tiro
 * rente que prende o passo do alvo; no salto, três flechas seguidas; com alguém colado, um toque rápido vira coronhada. Segurar continua sendo a tensão de
 * {@link Bow}, e soltar logo que ela fica plena paga melhor ({@link #timed}).
 *
 * <p>Cada momento sai uma vez: por esquiva, por salto, por corrida. Depois dele a corda volta a pedir a mão. Os gestos são de tools/blender/gestos_arco.py.
 * Só no novo combate da Arena.</p>
 */
final class Quiver {
    /** {@code beats}: ticks em que as flechas saem; {@code rest}: quando a corda aceita a mão de novo; {@code cost}: vigor. */
    private record Move(String step, int[] beats, int rest, float cost) {}
    private static final Move FAN = new Move("leque", new int[] {4}, 8, 9), LOW = new Move("rente", new int[] {5}, 10, 8), LEAP = new Move("salto", new int[] {4, 7, 10}, 14, 11), LIMB = new Move("coronha", new int[] {4}, 9, 4);
    /** Ticks depois do começo da esquiva em que o leque ainda sai, espera entre dois tiros de corrida e quanto um toque dado cedo demais espera o corpo. */
    private static final int DODGE = 26, RUN = 50, BUFFER = 9;
    /** Folga, em ticks, para soltar logo depois da tensão plena, e quanto o tiro seguinte já nasce puxado. */
    static final int TIMED = 5, HEAD = 4;
    private static final double REACH = 2.7, SPREAD = Math.toRadians(8);

    private static final class Self {
        Move move;
        int start, next, dodged = Integer.MIN_VALUE, ran = -1000, asked = -1000, hot = -1000;
        boolean aired;
    }
    private static final Map<UUID, Self> all = new HashMap<>();

    private Quiver() {}

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }
    static boolean busy(ServerPlayer sp) { Self s = all.get(sp.getUUID()); return s != null && s.move != null; }
    static void forget(UUID id) { all.remove(id); }
    static void clear() { all.clear(); }

    /** O ataque desceu. Verdadeiro: um dos momentos tomou o toque, e a corda não começa a ser puxada. */
    static boolean key(ServerPlayer sp) {
        if (!com.ohm.yard.Lab.sample(sp) || !com.ohm.compat.Compat.epicFight()) return false;
        Self s = all.computeIfAbsent(sp.getUUID(), k -> new Self());
        if (s.move != null) return true;
        if (EpicFightServer.dodging(sp)) { s.asked = now(sp); return true; } // guarda o toque: o leque sai quando o corpo levanta
        return open(sp, s);
    }

    private static boolean open(ServerPlayer sp, Self s) {
        int n = now(sp), dodge = n - Vigor.sinceDodgeStart(sp);
        if (!sp.isAlive() || !Field.allowed(sp) || com.ohm.campaign.Talk.busy(sp) || Arms.scripted(sp) || Support.active(sp) || Bow.active(sp) || Bow.cracked(sp) || Vigor.guarding(sp) || Juggle.in(sp) || !EpicFightServer.ready(sp)) return false;
        Move m;
        if (!sp.onGround() && !sp.isInWater()) { if (s.aired) return false; m = LEAP; }
        else if (n - dodge <= DODGE && dodge != s.dodged) m = FAN;
        else if (sp.isSprinting() && n - s.ran > RUN) m = LOW;
        else return false;
        float v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < m.cost || !EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/arco_mata_novo_" + m.step)) return false;
        if (m == LEAP) { s.aired = true; sp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 13, 0, false, false)); }
        if (m == FAN) s.dodged = dodge;
        if (m == LOW) s.ran = n;
        begin(sp, s, m);
        return true;
    }

    private static void begin(ServerPlayer sp, Self s, Move m) {
        s.move = m;
        s.start = now(sp);
        s.next = 0;
        s.asked = -1000;
        Vigor.spend(sp, m.cost);
        com.ohm.yard.Report.swing(sp);
        sound(sp, m == LIMB ? "coronha37_ar" : "arco_tensao", m == LIMB ? 0.7f : 0.5f, m == LIMB ? 1 : 1.6f);
    }

    /** Soltou depressa com alguém colado: a madeira bate, em vez de uma flecha fraca. {@link Bow} já largou a corda. */
    static boolean limb(ServerPlayer sp) {
        if (!com.ohm.yard.Lab.sample(sp) || near(sp) == null || !EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/arco_mata_novo_coronha")) return false;
        begin(sp, all.computeIfAbsent(sp.getUUID(), k -> new Self()), LIMB);
        return true;
    }

    private static LivingEntity near(ServerPlayer sp) {
        Vec3 at = sp.position().add(0, 1.1, 0), d = Vec3.directionFromRotation(0, sp.getYRot());
        var l = Spells.along(sp, at, at.add(d.scale(REACH)), 0.45);
        return l.isEmpty() ? null : l.get(0);
    }

    /** Soltou na hora em que a tensão ficou plena: a flecha pesa mais e o tiro seguinte já nasce puxado. {@code late}: ticks depois de plena. */
    static boolean timed(ServerPlayer sp, int late) {
        if (late < 0 || late > TIMED || !com.ohm.yard.Lab.sample(sp)) return false;
        all.computeIfAbsent(sp.getUUID(), k -> new Self()).hot = now(sp);
        Vigor.restore(sp, 3);
        sound(sp, "arco37_exata", 0.8f, 1);
        return true;
    }

    /** Quanto o tiro que começa agora já traz puxado. */
    static int head(ServerPlayer sp) {
        Self s = all.get(sp.getUUID());
        if (s == null || now(sp) - s.hot > 40) return 0;
        s.hot = -1000;
        return HEAD;
    }

    static void tick(ServerPlayer sp) {
        Self s = all.get(sp.getUUID());
        if (s == null) return;
        int n = now(sp);
        if (sp.onGround()) s.aired = false;
        boolean held = Bow.wields(Arms.of(sp.getMainHandItem()));
        if (s.move == null) {
            if (n - s.asked <= BUFFER && held && !EpicFightServer.dodging(sp)) { if (open(sp, s)) s.asked = -1000; }
            return;
        }
        int t = n - s.start;
        if (!held || !sp.isAlive() || Vigor.guarding(sp) || EpicFightServer.dodging(sp) || sp.hurtTime >= 9 || t >= s.move.rest) { s.move = null; return; }
        if (s.next >= s.move.beats.length || t < s.move.beats[s.next]) return;
        s.next++;
        shoot(sp, s.move);
    }

    private static void shoot(ServerPlayer sp, Move m) {
        Vec3 d = Spells.dir(sp);
        if (m == FAN) for (int i = -1; i <= 1; i++) Bow.loose(sp, d.yRot((float) (i * SPREAD)), 0.45, 4, 5, false);
        else if (m == LOW) Bow.loose(sp, d, 0.7, 6.5, 11, true);
        else if (m == LEAP) Bow.loose(sp, d, 0.5, 4, 5, false);
        else {
            LivingEntity e = near(sp);
            if (e == null) return;
            Vec3 way = Vec3.directionFromRotation(0, sp.getYRot()), on = e.position().add(0, Math.min(1.2, e.getBbHeight() * 0.6), 0).subtract(way.scale(e.getBbWidth() * 0.4));
            if (!Bow.lands(sp, e, 5)) return;
            if (e instanceof Poised p) p.addPosture(16);
            if (!Spells.heavy(e)) e.knockback(0.75, -way.x, -way.z);
            WeaponFx.send(sp.serverLevel(), on, WeaponFx.HIT, Arms.ARCO, com.ohm.progress.Arts.way(sp, com.ohm.progress.Family.ARCO), on, way.add(Spells.right(way).scale(-0.7)).normalize(), 1, sp.getId(), e.getId(), sp.tickCount, com.ohm.creature.Matter.of(e).ordinal());
            sound(sp, "toque37_coronha", 0.9f, 1);
        }
    }

    private static void sound(ServerPlayer sp, String s, float volume, float pitch) { sp.serverLevel().playSound(null, sp.getX(), sp.getY() + 1, sp.getZ(), OhmSounds.extra(s), SoundSource.PLAYERS, volume, pitch); }
}
