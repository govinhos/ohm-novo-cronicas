package com.ohm.combat;

import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Act;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Power;
import com.ohm.combat.Powers.Shape;
import com.ohm.compat.EpicFightServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Aethr do novo combate (0.10.14, pedido do criador): leis físicas, uma por tecla. 1 espaço (atravessa por uma fenda e pode voltar por ela),
 * 2 massa (um centro que atrai e desaba), 3 tempo (uma bolha em que os inimigos quase param e os seus golpes ficam suspensos, cobrados
 * juntos no fim), 4 gravidade (o chão solta todo mundo e o teto devolve). A suprema é a Queda do Firmamento, em {@link AethrTrail}.
 *
 * <p>Os golpes são de {@link Forms}; os desenhos, de {@code client/vfx/AethrScenes}, com as mesmas medidas e os mesmos ticks daqui.</p>
 */
final class AethrFour implements Manifest.Kit {
    static final int RUPTURE = 19, WELL = 20, INTERVAL = 21, INVERT = 22;
    private static final Power A = Power.AETHR;
    /** Fenda: quanto atravessa, e em que tick a cicatriz se fecha em quem ficou nela. */
    private static final double FAR = 7, WIDE = 1.3;
    private static final int SCAR = 14;
    /** Singularidade: raio e tick em que desaba. */
    private static final double PIT = 4.6;
    private static final int COLLAPSE = 46;
    /** Intervalo: raio e quantos golpes ficam guardados. */
    private static final double BUBBLE = 5.5;
    private static final int STORED = 8;
    /** Inversão: raio, altura em que o ar segura, tick em que a gravidade volta e tick do chão. */
    private static final double FIELD = 4.6, HIGH = 2.4;
    private static final int TURN = 25, GROUND = 30;

    private static int now(ServerPlayer sp) { return Manifest.now(sp); }
    private static double scale(State s) { return 1 / Powers.Grip.scale(s.arm); } // a área é a mesma com qualquer arma
    private static Beat ring(double r, double damage, double posture, Act act, int delay) { return new Beat(Shape.RING, r, 0, (float) damage, (float) posture, act, delay, false, 0); }

    @Override public String refuse(ServerPlayer sp, State s, int k) { return null; }

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        switch (k) {
            case RUPTURE -> {
                Vec3 way = side == 1 ? Spells.right(d).scale(-1) : side == 2 ? Spells.right(d) : d;
                double far = Bow.room(sp, way, FAR);
                Vec3 end = me.add(way.scale(far));
                s.at[k] = me;
                s.to[k] = end;
                cross(sp, end);
                Forms.run(sp, A, k, me, way, scale(s), List.of(new Beat(Shape.LINE, Math.max(1.5, far), WIDE, 6, 14, Act.NONE, 1, false, 0), new Beat(Shape.LINE, Math.max(1.5, far), WIDE, 5, 12, Act.BREAK, SCAR, false, 0)));
                Manifest.draw(sp, s, k, Four.SCENE, me, me.add(way.scale(Math.max(1, far))), WIDE, Powers.window(A, k), true);
            }
            case WELL -> {
                Vec3 c = Forms.ground(sp, Orun.aim(sp, 12));
                s.at[k] = c;
                Forms.run(sp, A, k, c, d, scale(s), List.of(ring(PIT, 1.5, 4, Act.NONE, 12), ring(PIT, 1.5, 4, Act.NONE, 26), ring(PIT, 9, 24, Act.BREAK, COLLAPSE)));
                Manifest.draw(sp, s, k, Four.SCENE, c, c.add(d), PIT, COLLAPSE + 24, false);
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
                Forms.run(sp, A, k, c, d, scale(s), List.of(ring(FIELD, 2, 8, Act.LIFT, 1), ring(FIELD, 9, 20, Act.BREAK, GROUND)));
                Manifest.draw(sp, s, k, Four.SCENE, c, c.add(d), FIELD, GROUND + 22, false);
            }
        }
    }

    /** O corpo muda de lugar sem passar pelo meio. */
    private static void cross(ServerPlayer sp, Vec3 to) {
        Bow.cancel(sp);
        sp.teleportTo(to.x, to.y, to.z);
        sp.fallDistance = 0;
    }

    @Override public boolean again(ServerPlayer sp, State s, int k, int side) {
        if (!s.open(k, now(sp))) return false;
        if (k != RUPTURE || s.at[k] == null) return true; // as outras correm sozinhas até o fim
        Vec3 from = sp.position(), to = s.at[k], way = to.subtract(from);
        if (way.length() > FAR + 8 || !sp.level().noCollision(sp, sp.getBoundingBox().move(way))) return true;
        double far = Math.max(1, way.horizontalDistance());
        Manifest.close(sp, s, k);
        cross(sp, to);
        EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/aethr4_volta");
        Forms.run(sp, A, k, from, way, scale(s), List.of(new Beat(Shape.LINE, far, WIDE, 7, 16, Act.BREAK, 1, false, 0)));
        Manifest.draw(sp, s, k, Four.SCENE + 1, from, to, WIDE, 24, false);
        Manifest.sound(sp, "aethr4_volta", 1f, 1f);
        return true;
    }

    // ------------------------------------------------------------------ o que dura
    @Override public void tick(ServerPlayer sp, State s, int n) {
        if (s.open(WELL, n) && s.at[WELL] != null && n % 2 == 0) for (LivingEntity e : Spells.near(sp, s.at[WELL], PIT)) {
            if (Spells.heavy(e)) Spells.bind(e, 0.4, 5); else Forms.pull(e, s.at[WELL], 0.24);
        }
        if (s.open(INTERVAL, n) && s.at[INTERVAL] != null && n % 2 == 0) for (LivingEntity e : inside(sp, s.at[INTERVAL])) Spells.bind(e, Spells.heavy(e) ? 0.55 : 0.92, 4);
        if (s.open(INVERT, n) && s.at[INVERT] != null) weigh(sp, s, Powers.window(A, INVERT) - (s.until[INVERT] - n));
    }

    private static List<LivingEntity> inside(ServerPlayer sp, Vec3 c) {
        List<LivingEntity> in = new ArrayList<>(Spells.near(sp, c, BUBBLE));
        in.removeIf(e -> e.position().subtract(c).horizontalDistance() > BUBBLE + e.getBbWidth() / 2);
        return in;
    }

    /** O peso aponta para cima, some, e volta de uma vez. Chefe não sai do chão: só fica preso a ele. */
    private static void weigh(ServerPlayer sp, State s, int age) {
        if (age < 1 || age > GROUND) return;
        Vec3 c = s.at[INVERT];
        if (age == GROUND) Manifest.sound(sp, c, "aethr4_cai", 0.8f, 1f);
        for (LivingEntity e : Spells.near(sp, c, FIELD)) {
            if (e.position().subtract(c).horizontalDistance() > FIELD + e.getBbWidth() / 2) continue;
            if (Spells.heavy(e)) { Spells.bind(e, 0.7, 4); continue; }
            Vec3 v = e.getDeltaMovement();
            double up = age < TURN ? Math.max(-0.12, Math.min(0.42, (c.y + HIGH + 0.25 * Math.sin(e.getId() + age * 0.3) - e.getY()) * 0.28)) + 0.04 : -1.5;
            e.setDeltaMovement(v.x * 0.3, up, v.z * 0.3);
            e.fallDistance = 0; // quem fere é o golpe do chão, uma vez
            e.hurtMarked = true;
        }
    }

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

    @Override public void shut(ServerPlayer sp, State s, int k) {
        if (k != INTERVAL) return;
        if (!s.quit && s.at[k] != null) { // o tempo volta: tudo o que estava parado chega, um atrás do outro
            for (int i = 0; i < s.kept.size(); i++) {
                Vec3[] cut = s.kept.get(i);
                Forms.run(sp, A, k, cut[0], cut[1], scale(s), List.of(ring(1.7, 3.5, 8, i == s.kept.size() - 1 ? Act.BREAK : Act.NONE, 2 + 2 * i))).quiet = true;
                Manifest.draw(sp, s, k, Four.SCENE + 2, cut[0], cut[0].add(cut[1]), 2 + 2 * i, 22 + 2 * i, false);
                float pitch = 0.85f + 0.06f * i;
                Sample.later(sp, 2 + 2 * i, () -> Manifest.sound(sp, cut[0], "aethr5_traco", 0.7f, pitch)); // cada risco fecha com a própria nota
            }
            Manifest.draw(sp, s, k, Four.SCENE + 3, s.at[k], s.at[k].add(1, 0, 0), BUBBLE, 20, false);
            Manifest.sound(sp, s.at[k], "aethr4_corre", 1.2f, 1f);
        }
        s.kept.clear();
    }

    /** A bolha protege quem a abriu: o golpe comum que vem de dentro dela chega sem pressa. */
    @Override public float guard(ServerPlayer sp, State s, LivingEntity foe, boolean common) {
        return common && s.open(INTERVAL, now(sp)) && s.at[INTERVAL] != null && foe.position().subtract(s.at[INTERVAL]).horizontalDistance() <= BUBBLE ? 0.6f : 1;
    }
}
