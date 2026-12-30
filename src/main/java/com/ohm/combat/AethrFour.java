package com.ohm.combat;

import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Act;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Power;
import com.ohm.combat.Powers.Shape;
import com.ohm.compat.EpicFightServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Aethr do novo combate (0.10.14, refeito na 0.10.47 a pedido do criador): quem luta com ele mexe no espaço, no tempo e no peso da luta, e chefe também sente.
 * As leis estão em {@link Lei}. Cada tecla abre algo e a segunda ordem fecha na hora que o jogador quiser:
 *
 * <ul><li>1 espaço: atravessa por uma fenda e pode voltar por ela. Atravessar no último instante de um golpe faz o tempo dele tropeçar.</li>
 * <li>2 massa: um centro que arrasta, engole o que atiram e fica mais pesado enquanto dura. A segunda ordem, ou atravessá-lo com a fenda, o desaba.</li>
 * <li>3 tempo: uma bolha em que só o jogador anda no próprio ritmo; os golpes dele ficam suspensos e a segunda ordem os solta juntos.</li>
 * <li>4 peso: tira todos do chão, chefe inclusive, e a segunda ordem devolve de uma vez.</li></ul>
 *
 * <p>A suprema é a Queda do Firmamento, em {@link AethrTrail}. Os golpes são de {@link Forms}; os desenhos, de {@code client/vfx/AethrScenes} e
 * {@code client/render/Lente}, com as mesmas medidas daqui.</p>
 */
final class AethrFour implements Manifest.Kit {
    static final int RUPTURE = 19, WELL = 20, INTERVAL = 21, INVERT = 22;
    private static final Power A = Power.AETHR;
    /** Fenda: quanto atravessa, e em que tick a cicatriz se fecha em quem ficou nela. */
    private static final double FAR = 7, WIDE = 1.3;
    private static final int SCAR = 14;
    /** O último instante: ticks antes e depois do contato em que atravessar vale, até onde o tempo tropeça e por quanto. */
    private static final int LATE = 9, PAST = 3, STUMBLE = 22;
    private static final double AROUND = 9;
    /** Singularidade: raio, ticks até o peso inteiro e ticks entre os apertos. */
    private static final double PIT = 5.2;
    private static final int FULL = 70, GRIP = 14;
    /** Intervalo: raio, quantos golpes ficam guardados e com quantos um chefe se ajoelha. */
    private static final double BUBBLE = 6;
    private static final int STORED = 8, ENOUGH = 5;
    /** Inversão: raio e ticks da queda, da ordem ao chão. */
    private static final double FIELD = 5;
    private static final int FALL = 4;
    /** Uma segunda ordem antes disto é a mesma mão ainda na tecla. */
    private static final int SETTLED = 8;

    private static int now(ServerPlayer sp) { return Manifest.now(sp); }
    private static double scale(State s) { return 1 / Powers.Grip.scale(s.arm); } // a área é a mesma com qualquer arma
    private static Beat ring(double r, double damage, double posture, Act act, int delay) { return new Beat(Shape.RING, r, 0, (float) damage, (float) posture, act, delay, false, 0); }
    private static int age(ServerPlayer sp, State s, int k) { return Powers.window(A, k) - (s.until[k] - now(sp)); }

    @Override public String refuse(ServerPlayer sp, State s, int k) { return null; }

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        switch (k) {
            case RUPTURE -> {
                Vec3 way = side == 1 ? Spells.right(d).scale(-1) : side == 2 ? Spells.right(d) : d;
                double far = Bow.room(sp, way, FAR);
                Vec3 end = me.add(way.scale(far));
                boolean late = last(sp);
                s.at[k] = me;
                s.to[k] = end;
                cross(sp, end);
                Forms.run(sp, A, k, me, way, scale(s), List.of(new Beat(Shape.LINE, Math.max(1.5, far), WIDE, 6, 14, Act.NONE, 1, false, 0), new Beat(Shape.LINE, Math.max(1.5, far), WIDE, 5, late ? 24 : 12, Act.BREAK, SCAR, false, 0)));
                Manifest.draw(sp, s, k, Four.SCENE, me, me.add(way.scale(Math.max(1, far))), WIDE, Powers.window(A, k), true);
                if (late) stumble(sp, s, me);
                through(sp, s, me, end);
            }
            case WELL -> {
                Vec3 c = Forms.ground(sp, Orun.aim(sp, 12));
                s.at[k] = c;
                Manifest.draw(sp, s, k, Four.SCENE, c, c.add(d), PIT, Powers.window(A, k), true);
            }
            case INTERVAL -> {
                s.at[k] = me;
                s.kept.clear();
                Forms.run(sp, A, k, me, d, scale(s), List.of(ring(BUBBLE, 2, 6, Act.PIN, 1)));
                Manifest.draw(sp, s, k, Four.SCENE, me, me.add(d), BUBBLE, Powers.window(A, k), true);
            }
            default -> {
                Vec3 c = Forms.ground(sp, me.add(d.scale(Bow.room(sp, d, 2.5))));
                s.at[k] = c;
                Forms.run(sp, A, k, c, d, scale(s), List.of(ring(FIELD, 2, 8, Act.NONE, 1)));
                Manifest.draw(sp, s, k, Four.SCENE, c, c.add(d), FIELD, Powers.window(A, k), true);
            }
        }
    }

    // ------------------------------------------------------------------ 1. espaço
    /** O corpo muda de lugar sem passar pelo meio. */
    private static void cross(ServerPlayer sp, Vec3 to) {
        Bow.cancel(sp);
        sp.teleportTo(to.x, to.y, to.z);
        sp.fallDistance = 0;
    }

    /** Um golpe anunciado, ou algo atirado, estava para tocar esta pessoa. Vale a conta do próprio sinal. */
    private static boolean last(ServerPlayer sp) {
        for (LivingEntity e : Spells.near(sp, sp.position(), 12)) {
            Cue c = e instanceof Cue.Source src ? src.cue(0) : null;
            if (c == null || c.contact() - c.age() > LATE || c.age() - c.contact() > PAST) continue;
            if (sp.position().subtract(c.origin()).horizontalDistance() <= c.reach() + 1.5) return true;
        }
        for (Projectile p : Lei.shots(sp, sp.position().add(0, 1, 0), 5)) if (p.getDeltaMovement().dot(sp.position().add(0, 1, 0).subtract(p.position())) > 0) return true;
        return false;
    }

    /** Quem atravessou na hora certa deixa o golpe para trás: por um instante só ele anda. */
    private static void stumble(ServerPlayer sp, State s, Vec3 from) {
        for (LivingEntity e : Spells.near(sp, from, AROUND)) Lei.slow(e, Spells.heavy(e) ? 0.18 : 0.08, STUMBLE, Lei.INSTANT);
        for (Projectile p : Lei.shots(sp, from, AROUND)) Lei.slow(p, 0.06, STUMBLE, Lei.INSTANT);
        Manifest.draw(sp, s, RUPTURE, Four.SCENE + 2, from, sp.position(), AROUND, STUMBLE + 8, false);
        Manifest.sound(sp, "aethr47_instante", 1.1f, 1f);
        Manifest.gain(sp, s, Manifest.PERFECT);
        Manifest.soon(sp, RUPTURE, 50);
    }

    /** A fenda passou por dentro da singularidade: os dois lugares não cabem no mesmo ponto. */
    private static void through(ServerPlayer sp, State s, Vec3 a, Vec3 b) {
        if (!s.open(WELL, now(sp)) || s.at[WELL] == null) return;
        Vec3 c = s.at[WELL], w = b.subtract(a).multiply(1, 0, 1);
        double u = w.lengthSqr() < 1e-4 ? 0 : Math.max(0, Math.min(1, c.subtract(a).multiply(1, 0, 1).dot(w) / w.lengthSqr()));
        if (a.add(w.scale(u)).subtract(c).horizontalDistance() > 2.4 || Math.abs(a.y - c.y) > 3) return;
        s.n[WELL] += FULL; // desaba com o peso inteiro
        Manifest.close(sp, s, WELL);
    }

    @Override public boolean again(ServerPlayer sp, State s, int k, int side) {
        if (!s.open(k, now(sp))) return false;
        if (s.at[k] == null) return true;
        if (k != RUPTURE) { // a ordem de fechar: a massa desaba, o tempo corre, o peso volta
            if (k >= WELL && k <= INVERT && age(sp, s, k) >= SETTLED) Manifest.close(sp, s, k);
            return true;
        }
        Vec3 from = sp.position(), to = s.at[k], way = to.subtract(from);
        if (way.length() > FAR + 8 || !sp.level().noCollision(sp, sp.getBoundingBox().move(way))) return true;
        double far = Math.max(1, way.horizontalDistance());
        boolean late = last(sp);
        Manifest.close(sp, s, k);
        cross(sp, to);
        EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/aethr4_volta");
        Forms.run(sp, A, k, from, way, scale(s), List.of(new Beat(Shape.LINE, far, WIDE, 7, 16, Act.BREAK, 1, false, 0)));
        Manifest.draw(sp, s, k, Four.SCENE + 1, from, to, WIDE, 24, false);
        Manifest.sound(sp, "aethr4_volta", 1f, 1f);
        if (late) stumble(sp, s, from);
        through(sp, s, from, to);
        return true;
    }

    // ------------------------------------------------------------------ o que dura
    @Override public void tick(ServerPlayer sp, State s, int n) {
        if (s.open(WELL, n) && s.at[WELL] != null) weigh(sp, s, age(sp, s, WELL));
        if (s.open(INTERVAL, n) && s.at[INTERVAL] != null) {
            for (LivingEntity e : inside(sp, s.at[INTERVAL], BUBBLE)) Lei.slow(e, Spells.heavy(e) ? 0.34 : 0.12, 3, Lei.BUBBLE);
            for (Projectile p : Lei.shots(sp, s.at[INTERVAL].add(0, 1, 0), BUBBLE + 0.6)) Lei.slow(p, 0.06, 3, Lei.BUBBLE);
        }
        if (s.open(INVERT, n) && s.at[INVERT] != null && age(sp, s, INVERT) > 1) for (LivingEntity e : inside(sp, s.at[INVERT], FIELD)) {
            if (!Lei.held(e) && !Lei.raise(sp, e)) Lei.slow(e, 0.5, 3, Lei.WEIGHT); // quem resiste ou já tinha soltado o golpe só fica pesado; se o golpe acabar a tempo, sobe
        }
    }

    private static List<LivingEntity> inside(ServerPlayer sp, Vec3 c, double r) {
        List<LivingEntity> in = new ArrayList<>(Spells.near(sp, c, r));
        in.removeIf(e -> e.position().subtract(c).horizontalDistance() > r + e.getBbWidth() / 2);
        return in;
    }

    // ------------------------------------------------------------------ 2. massa
    /** Quanto a singularidade já pesa, de 0 a 1: os ticks que durou e o que engoliu. */
    private static double mass(State s) { return Math.min(1, s.n[WELL] / (double) FULL); }

    private static void weigh(ServerPlayer sp, State s, int age) {
        Vec3 c = s.at[WELL];
        s.n[WELL]++;
        double m = mass(s);
        for (LivingEntity e : inside(sp, c, PIT)) {
            double near = 1 - Math.min(1, e.position().subtract(c).horizontalDistance() / PIT);
            Lei.slow(e, Spells.heavy(e) ? 0.82 - 0.30 * near : 0.7 - 0.45 * near, 3, Lei.WELL); // perto da massa o tempo anda menos
            Lei.pull(e, c, age % 2 == 0 ? 0.18 + 0.14 * m : 0, 0.10 + 0.10 * m);
        }
        Vec3 core = c.add(0, 1.7, 0);
        for (Projectile p : Lei.shots(sp, core, PIT + 1)) {
            Vec3 to = core.subtract(p.position());
            if (to.length() < 1.3) { // engolido: vira peso
                p.discard();
                s.n[WELL] += 14;
                Manifest.sound(sp, core, "aethr47_engole", 0.9f, 1f);
                continue;
            }
            Vec3 v = p.getDeltaMovement();
            p.setDeltaMovement(v.scale(0.72).add(to.normalize().scale(0.28 * Math.max(0.35, v.length()))));
            p.hasImpulse = p.hurtMarked = true;
        }
        if (age > 0 && age % GRIP == 0) Forms.run(sp, A, WELL, c, Forms.flat(Spells.dir(sp)), scale(s), List.of(ring(PIT, 1.2, 3, Act.NONE, 0)));
    }

    private static void collapse(ServerPlayer sp, State s, Vec3 c, double m) {
        Forms.run(sp, A, WELL, c, Forms.flat(Spells.dir(sp)), scale(s), List.of(ring(PIT, 6 + 8 * m, 14 + 18 * m, Act.BREAK, 3)));
        Manifest.draw(sp, s, WELL, Four.SCENE + 1, c, c.add(0.2 + m, 0, 0), PIT, 34, false);
        Manifest.sound(sp, c, "aethr47_desaba", 1.3f, (float) (1.12 - 0.2 * m));
        if (m >= 0.5) Sample.later(sp, 3, () -> { for (LivingEntity e : inside(sp, c, PIT)) if (Spells.heavy(e)) Lei.fell(e, 22 + (int) (20 * m)); });
    }

    // ------------------------------------------------------------------ 3. tempo
    /** Dentro do intervalo cada golpe seu deixa um corte parado no ar, no lugar em que tocou. */
    @Override public void contact(ServerPlayer sp, State s, Vec3 at, LivingEntity e) {
        int n = now(sp);
        if (e == null || !s.open(INTERVAL, n) || s.at[INTERVAL] == null || s.kept.size() >= STORED || n - s.gapAt < 4 || at.subtract(s.at[INTERVAL]).horizontalDistance() > BUBBLE + 1) return;
        s.gapAt = n;
        Vec3 d = Forms.flat(Spells.dir(sp));
        s.kept.add(new Vec3[] {e.position(), d});
        s.n[INTERVAL] = s.kept.size();
        Manifest.draw(sp, s, INTERVAL, Four.SCENE + 1, at, at.add(d), s.kept.size(), Math.max(2, s.until[INTERVAL] - n), false);
        Manifest.sound(sp, at, "poder_aethr_16_para", 0.6f, 0.9f + 0.07f * s.kept.size());
        Manifest.react(sp, s);
    }

    /** O tempo volta: tudo o que estava parado chega, um atrás do outro. */
    private static void flow(ServerPlayer sp, State s, Vec3 c) {
        int all = s.kept.size();
        for (int i = 0; i < all; i++) {
            Vec3[] cut = s.kept.get(i);
            boolean end = i == all - 1;
            Forms.run(sp, A, INTERVAL, cut[0], cut[1], scale(s), List.of(ring(1.9, 3.5, 8, end ? Act.BREAK : Act.NONE, 2 + 2 * i))).quiet = true;
            Manifest.draw(sp, s, INTERVAL, Four.SCENE + 2, cut[0], cut[0].add(cut[1]), 2 + 2 * i, 22 + 2 * i, false);
            float pitch = 0.85f + 0.06f * i;
            Sample.later(sp, 2 + 2 * i, () -> {
                Manifest.sound(sp, cut[0], "aethr5_traco", 0.7f, pitch); // cada risco fecha com a própria nota
                if (end && all >= ENOUGH) for (LivingEntity e : inside(sp, cut[0], 2.2)) if (Spells.heavy(e)) Lei.fell(e, 18 + 3 * all);
            });
        }
        Manifest.draw(sp, s, INTERVAL, Four.SCENE + 3, c, c.add(1, 0, 0), BUBBLE, 20, false);
        Manifest.sound(sp, c, "aethr4_corre", 1.2f, 1f);
    }

    // ------------------------------------------------------------------ 4. peso
    private static void slam(ServerPlayer sp, State s, Vec3 c) {
        Lei.drop(sp, 38);
        Forms.run(sp, A, INVERT, c, Forms.flat(Spells.dir(sp)), scale(s), List.of(ring(FIELD, 10, 24, Act.BREAK, FALL)));
        Manifest.draw(sp, s, INVERT, Four.SCENE + 1, c, c.add(1, 0, 0), FIELD, 34, false);
        Manifest.sound(sp, c, "aethr47_solta", 1f, 1f);
        Sample.later(sp, FALL, () -> Manifest.sound(sp, c, "aethr4_cai", 1.2f, 1f));
    }

    @Override public void shut(ServerPlayer sp, State s, int k) {
        Vec3 c = k < WELL || k > INVERT ? null : s.at[k];
        if (c != null && !s.quit) switch (k) {
            case WELL -> collapse(sp, s, c, mass(s));
            case INTERVAL -> flow(sp, s, c);
            default -> slam(sp, s, c);
        }
        if (k == INVERT) Lei.drop(sp, 0); // trocou de arma ou caiu: eles só descem
        if (k == INTERVAL) s.kept.clear();
    }

    /** A bolha protege quem a abriu: o golpe comum que vem de dentro dela chega sem pressa. */
    @Override public float guard(ServerPlayer sp, State s, LivingEntity foe, boolean common) {
        return common && s.open(INTERVAL, now(sp)) && s.at[INTERVAL] != null && foe.position().subtract(s.at[INTERVAL]).horizontalDistance() <= BUBBLE ? 0.6f : 1;
    }
}
