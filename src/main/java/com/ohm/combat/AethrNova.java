package com.ohm.combat;

import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Act;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Power;
import com.ohm.combat.Powers.Shape;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Aethr fora da árvore (0.10.7, orientação 029): tempo (Segundo Guardado e Horizonte Suspenso), espaço (Dobra de Margem) e gravidade
 * (Centro de Queda). Nada aqui para o mundo nem o inimigo: só o golpe do próprio jogador atrasa, muda de lugar ou de peso.
 */
final class AethrNova implements Manifest.Kit {
    static final int KEPT = 15, FOLD = 16, FALL = 17, HORIZON = 18;
    private static final Power A = Power.AETHR;
    private static final double WELL = 3.4, MOUTH = 3.2;
    /** Ticks entre as ações que o Horizonte devolve. */
    private static final int BEAT = 8;

    private static int now(ServerPlayer sp) { return Manifest.now(sp); }
    private static int left(ServerPlayer sp, State s, int k) { return Math.max(1, s.until[k] - now(sp)); }

    /** O golpe desta arma, saindo de {@code at} em vez do corpo. */
    static void from(ServerPlayer sp, State s, Power p, int k, Vec3 at, Vec3 way, double scale) { Forms.run(sp, p, k, at, way, scale, Powers.away(Powers.beats(p, k, s.arm))); }

    @Override public String refuse(ServerPlayer sp, State s, int k) { return null; }

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        int life = Powers.window(A, k);
        switch (k) {
            case KEPT -> { if (!catches(sp, s)) Manifest.draw(sp, s, k, 0, me, me.add(d), 0, life, true); }
            case FOLD -> {
                s.at[k] = Forms.ground(sp, me.add(d.scale(Bow.room(sp, d, 1.6))));
                Manifest.draw(sp, s, k, 0, s.at[k], s.at[k].add(d), 1.1, life, true);
            }
            case FALL -> {
                s.at[k] = Orun.aim(sp, 12);
                Manifest.draw(sp, s, k, 0, s.at[k], me, WELL, life, true);
            }
            default -> { s.kept.clear(); s.gapAt = -1000; s.dueAt = -1; Manifest.draw(sp, s, k, 0, me, me, 0, life, true); }
        }
    }

    @Override public boolean again(ServerPlayer sp, State s, int k, int side) {
        int n = now(sp);
        if (!s.open(k, n)) return false;
        switch (k) {
            case KEPT -> { if (s.n[k] > 0) Manifest.close(sp, s, k); } // sem nada guardado, a tecla espera
            case FOLD -> {
                if (s.to[k] != null) return true;
                Vec3 d = Forms.flat(Spells.dir(sp));
                s.to[k] = Orun.aim(sp, 12);
                Manifest.draw(sp, s, k, 1, s.at[k], s.to[k], 1.1, left(sp, s, k), true);
                Manifest.sound(sp, s.to[k], "aethr_eixo", 0.8f, 1.3f);
            }
            case FALL -> drop(sp, s, side);
            default -> release(sp, s);
        }
        return true;
    }

    // ------------------------------------------------------------------ Segundo Guardado
    /** Suspende a flecha que ainda voa. Verdadeiro se havia uma. */
    private static boolean catches(ServerPlayer sp, State s) {
        Vec3 at = Bow.hold(sp);
        if (at == null) return false;
        keep(sp, s, at, 2);
        return true;
    }

    private static void keep(ServerPlayer sp, State s, Vec3 at, int what) {
        s.at[KEPT] = at;
        s.to[KEPT] = Forms.flat(Spells.dir(sp));
        s.n[KEPT] = what;
        s.until[KEPT] = now(sp) + 40; // dois segundos, contados de quando parou
        Manifest.draw(sp, s, KEPT, what, at, at.add(s.to[KEPT]), 0, 40, true);
        Manifest.sound(sp, at, "poder_aethr_16_para", 0.9f, 1f);
        Manifest.sync(sp);
    }

    private static void loose(ServerPlayer sp, State s) {
        Vec3 at = s.at[KEPT];
        if (s.n[KEPT] == 0 || at == null || !sp.isAlive()) return;
        if (s.n[KEPT] == 2) Bow.release(sp);
        else { from(sp, s, A, KEPT, at, s.to[KEPT], 1); Manifest.react(sp, s); }
        Manifest.draw(sp, s, KEPT, 3, at, at.add(s.to[KEPT]), 0, 18, false);
        Manifest.sound(sp, at, "poder_aethr_16_solta", 1f, 1f);
    }

    // ------------------------------------------------------------------ Centro de Queda
    /** Escolhe para onde a gravidade aponta: um lado, para cima se você está no ar, ou para baixo. */
    private static void drop(ServerPlayer sp, State s, int side) {
        Vec3 c = s.at[FALL], d = Forms.flat(Spells.dir(sp));
        List<LivingEntity> in = Spells.near(sp, c, WELL);
        int way = side != 0 ? side : sp.onGround() ? 0 : 3;
        Manifest.close(sp, s, FALL);
        Manifest.sound(sp, c, "poder_aethr_18_cai", 1.1f, way == 0 ? 0.85f : 1.15f);
        Vec3 push = way == 1 ? Spells.right(d).scale(-1) : way == 2 ? Spells.right(d) : d;
        if (way == 0) { Forms.run(sp, A, FALL, c, 1); Manifest.draw(sp, s, FALL, 1, c, c.add(d), WELL, 28, false); }
        else {
            Forms.run(sp, A, FALL, c, push, 1, List.of(new Beat(Shape.RING, 3, 0, 4f, 14f, way == 3 ? Act.LIFT : Act.NONE, 1, false, 0)));
            if (way != 3) for (LivingEntity e : in) if (!Spells.heavy(e)) { // cai de lado, como quem escorrega por uma parede
                double k = 1.15 * (1 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                e.setDeltaMovement(push.x * k, 0.28, push.z * k);
                e.hurtMarked = true;
                if (e instanceof Poised p) p.interrupt();
            }
            Manifest.draw(sp, s, FALL, way == 3 ? 3 : 2, c, c.add(push), WELL, 28, false);
        }
        if (in.isEmpty()) Bow.slowFor(sp, 24); // o peso que ninguém levou volta para quem o pôs
        else Manifest.react(sp, s);
        Manifest.sync(sp);
    }

    // ------------------------------------------------------------------ Horizonte Suspenso
    private static void store(ServerPlayer sp, State s, Vec3 at) {
        int n = now(sp);
        if (s.kept.size() >= 3 || s.dueAt >= 0 || n - s.gapAt < 6) return;
        s.gapAt = n;
        Vec3 d = Forms.flat(Spells.dir(sp));
        s.kept.add(new Vec3[] {at, d});
        Manifest.draw(sp, s, HORIZON, 10 + s.kept.size(), at, at.add(d), 0, left(sp, s, HORIZON) + 30, false);
        Manifest.draw(sp, s, HORIZON, s.kept.size(), sp.position(), sp.position(), 0, left(sp, s, HORIZON), true);
        Manifest.sound(sp, at, "poder_aethr_16_para", 0.8f, 0.85f + 0.12f * s.kept.size());
        if (s.kept.size() == 3) release(sp, s);
    }

    /** Começa a devolver: uma ação a cada {@link #BEAT} ticks, na ordem em que foram feitas. */
    private static void release(ServerPlayer sp, State s) {
        if (s.dueAt >= 0 || s.kept.isEmpty()) return;
        s.dueAt = now(sp) + 4;
        s.until[HORIZON] = s.dueAt + BEAT * s.kept.size() + 2;
        Manifest.sync(sp);
    }

    // ------------------------------------------------------------------ o combate avisa
    @Override public void contact(ServerPlayer sp, State s, Vec3 at, LivingEntity e) {
        int n = now(sp);
        if (s.open(KEPT, n) && s.n[KEPT] == 0 && !Bow.landing()) keep(sp, s, at, 1);
        if (s.open(FOLD, n) && s.to[FOLD] != null) { // perto de uma face, o golpe sai pela outra
            Vec3 a = s.at[FOLD], b = s.to[FOLD], in = at.subtract(a).horizontalDistance() < MOUTH || sp.position().subtract(a).horizontalDistance() < MOUTH ? a : at.subtract(b).horizontalDistance() < MOUTH ? b : null;
            if (in != null) {
                Vec3 out = in == a ? b : a, d = Forms.flat(Spells.dir(sp));
                Manifest.close(sp, s, FOLD);
                from(sp, s, A, FOLD, out, d, 1);
                Manifest.draw(sp, s, FOLD, 2, in, out, 1.1, 24, false);
                Manifest.sound(sp, out, "poder_aethr_17_sai", 1f, 1f);
                Manifest.react(sp, s);
                Manifest.sync(sp);
            }
        }
        if (s.open(HORIZON, n)) store(sp, s, e == null ? at : e.position());
    }

    @Override public void tick(ServerPlayer sp, State s, int n) {
        if (s.open(KEPT, n) && s.n[KEPT] == 0 && Bow.wields(s.arm)) catches(sp, s);
        if (s.open(FALL, n) && n % 5 == 0) for (LivingEntity e : Spells.near(sp, s.at[FALL], WELL)) if (!Spells.heavy(e)) Forms.pull(e, s.at[FALL], 0.10); else Spells.bind(e, 0.2, 8);
        if (!s.open(HORIZON, n)) return;
        if (s.dueAt < 0 && s.until[HORIZON] - n <= 2) release(sp, s);
        if (s.dueAt < 0 || n < s.dueAt || s.kept.isEmpty()) return;
        Vec3[] one = s.kept.remove(0);
        s.dueAt = n + BEAT;
        from(sp, s, A, HORIZON, one[0], one[1], 1);
        Manifest.draw(sp, s, HORIZON, 20, one[0], one[0].add(one[1]), 0, 24, false);
        Manifest.sound(sp, one[0], "poder_aethr_19_devolve", 1.2f, 1.15f - 0.1f * s.kept.size());
    }

    @Override public int shape(State s, int n) { return s.open(HORIZON, n) ? 1 : 0; }

    @Override public void shut(ServerPlayer sp, State s, int k) {
        if (k == KEPT) loose(sp, s);
        if (k == HORIZON) { s.kept.clear(); s.dueAt = -1; }
    }
}
