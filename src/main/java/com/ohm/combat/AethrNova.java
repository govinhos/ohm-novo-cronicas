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
 *
 * <p>0.10.8 (030): o golpe guardado é pego antes de ferir ({@link #take}). O inimigo não sente nada até a devolução ({@link #give}),
 * e aí recebe uma vez só o dano e a postura que aquele golpe tinha.</p>
 */
final class AethrNova implements Manifest.Kit {
    static final int KEPT = 15, FOLD = 16, FALL = 17, HORIZON = 18;
    private static final Power A = Power.AETHR;
    private static final double WELL = 3.4, MOUTH = 3.2;
    /** Ticks entre as ações que o Horizonte devolve. */
    private static final int BEAT = 8;
    /** Quanto o alvo pode ter se afastado do ponto suspenso, e em quantos ticks outro corpo ainda é do mesmo gesto. */
    private static final double LEASH = 6;
    private static final int GESTURE = 3;

    /** Um toque que ainda não feriu. */
    private record Blow(LivingEntity foe, float damage, float posture, Vec3 way, double push) {}
    /** Um gesto parado no ar: onde, para onde e quem ele ia ferir. */
    static final class Pause {
        final Vec3 at, dir;
        final int when;
        final List<Blow> blows = new java.util.ArrayList<>();
        Pause(Vec3 at, Vec3 dir, int when) { this.at = at; this.dir = dir; this.when = when; }
    }
    /** O que está sendo devolvido agora não pode ser guardado de novo. */
    private static boolean giving;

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
            default -> { s.paused.clear(); s.latest = null; s.dueAt = -1; Manifest.draw(sp, s, k, 0, me, me, 0, life, true); }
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

    /** Há uma janela aberta esperando golpe: o próximo toque não vai ferir agora. */
    static boolean waits(ServerPlayer sp, State s) {
        int n = now(sp);
        return !giving && (s.open(KEPT, n) && s.n[KEPT] == 0 || s.open(HORIZON, n) && s.dueAt < 0 && s.paused.size() < 3);
    }

    /** Antes do dano. Verdadeiro se o golpe ficou suspenso: quem chamou não fere, não soma postura e não toca impacto. */
    static boolean take(ServerPlayer sp, State s, LivingEntity e, float damage, float posture, Vec3 way, double push) {
        if (giving || damage <= 0 || !e.isAlive()) return false;
        int n = now(sp);
        Pause p = s.latest;
        if (p == null || n - p.when > GESTURE) {
            if (!waits(sp, s)) return false;
            Vec3 at = e.getBoundingBox().getCenter();
            s.latest = p = new Pause(at, Forms.flat(Spells.dir(sp)), n);
            if (s.open(KEPT, n) && s.n[KEPT] == 0) { s.still = p; keep(sp, s, at, 1); } else store(sp, s, p);
        }
        for (Blow b : p.blows) if (b.foe == e) { s.tookAt = n; return true; } // o mesmo gesto não conta duas vezes no mesmo corpo
        if (p.blows.size() < 8) p.blows.add(new Blow(e, damage, posture, way, push));
        s.tookAt = n;
        return true;
    }

    /** Devolve o que estava parado, uma vez: só em quem continua vivo, por perto e sem parede no caminho. */
    private static boolean give(ServerPlayer sp, Pause p) {
        boolean any = false;
        giving = true;
        try {
            for (Blow b : p.blows) {
                LivingEntity e = b.foe;
                if (!e.isAlive() || e.isRemoved() || e.level() != sp.level() || e.getBoundingBox().getCenter().distanceTo(p.at) > LEASH + e.getBbWidth() / 2 || !Spells.clear(sp, p.at, e)) continue;
                any |= Spells.wound(sp, e, b.damage, b.posture, b.way, b.push);
            }
        } finally { giving = false; }
        p.blows.clear();
        return any;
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
        else {
            Pause p = s.still;
            s.still = s.latest = null;
            if (p != null && give(sp, p)) Manifest.sound(sp, at, "aethr_contato", 1f, 0.9f); // o peso só soa se chegou em alguém
            from(sp, s, A, KEPT, at, s.to[KEPT], 1);
            Manifest.react(sp, s);
        }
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
    private static void store(ServerPlayer sp, State s, Pause p) {
        s.paused.add(p);
        int size = s.paused.size();
        Vec3 at = Forms.ground(sp, p.at);
        Manifest.draw(sp, s, HORIZON, 10 + size, at, at.add(p.dir), 0, left(sp, s, HORIZON) + 30, false);
        Manifest.draw(sp, s, HORIZON, size, sp.position(), sp.position(), 0, left(sp, s, HORIZON), true);
        Manifest.sound(sp, p.at, "poder_aethr_16_para", 0.8f, 0.85f + 0.12f * size);
        if (size == 3) release(sp, s);
        else Manifest.sync(sp);
    }

    /** Começa a devolver: uma ação a cada {@link #BEAT} ticks, na ordem em que foram feitas. */
    private static void release(ServerPlayer sp, State s) {
        if (s.dueAt >= 0 || s.paused.isEmpty()) return;
        s.dueAt = now(sp) + 4;
        s.until[HORIZON] = s.dueAt + BEAT * s.paused.size() + 2;
        Manifest.sync(sp);
    }

    // ------------------------------------------------------------------ o combate avisa
    @Override public void contact(ServerPlayer sp, State s, Vec3 at, LivingEntity e) {
        int n = now(sp);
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
    }

    @Override public void tick(ServerPlayer sp, State s, int n) {
        if (s.open(KEPT, n) && s.n[KEPT] == 0 && Bow.wields(s.arm)) catches(sp, s);
        if (s.open(FALL, n) && n % 5 == 0) for (LivingEntity e : Spells.near(sp, s.at[FALL], WELL)) if (!Spells.heavy(e)) Forms.pull(e, s.at[FALL], 0.10); else Spells.bind(e, 0.2, 8);
        if (!s.open(HORIZON, n)) return;
        if (s.dueAt < 0 && s.until[HORIZON] - n <= 2) release(sp, s);
        if (s.dueAt < 0 || n < s.dueAt || s.paused.isEmpty()) return;
        Pause one = s.paused.remove(0);
        if (s.latest == one) s.latest = null;
        s.dueAt = n + BEAT;
        Vec3 at = Forms.ground(sp, one.at);
        give(sp, one);
        from(sp, s, A, HORIZON, at, one.dir, 1);
        Manifest.react(sp, s);
        Manifest.draw(sp, s, HORIZON, 20, at, at.add(one.dir), 0, 24, false);
        Manifest.sound(sp, one.at, "poder_aethr_19_devolve", 1.2f, 1.15f - 0.1f * s.paused.size());
    }

    @Override public int shape(State s, int n) { return s.open(HORIZON, n) ? 1 : 0; }

    @Override public void shut(ServerPlayer sp, State s, int k) {
        if (k == KEPT) {
            if (!s.quit) loose(sp, s); // o tempo acabou: sai sozinho
            else if (s.n[KEPT] == 2) Bow.release(sp); // trocou de arma, caiu ou saiu: o golpe se perde, a flecha só volta a voar
            s.still = null;
        }
        if (k == HORIZON) { s.paused.clear(); s.dueAt = -1; }
    }
}
