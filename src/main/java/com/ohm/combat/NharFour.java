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

import java.util.List;

/**
 * Nhar do novo combate (0.10.14, pedido do criador): o corpo muda, uma parte por tecla. 1 as mãos viram garras e rasgam três vezes, 2 dois
 * pares de braços de osso repetem os seus golpes, 3 a carapaça guarda o que recebeu e estoura, 4 os mortos se levantam e marcham. A suprema
 * é a Forma Primordial: por alguns segundos o corpo, a postura e a sequência de ataque são outros ({@link #strike}).
 *
 * <p>As peças são de {@code client/render/NharBody} (Blockbench), as cenas de {@code client/vfx/NharScenes}, os gestos de
 * {@code tools/blender/gestos_poderes.py}. Os ticks de {@link #BLOWS} são os dos gestos {@code nhar4_fera_1} a {@code 4}.</p>
 */
final class NharFour implements Manifest.Kit {
    static final int CLAWS = 19, BONES = 20, SHELL = 21, MARCH = 22, PRIMAL = 23;
    private static final Power N = Power.NHAR;
    /** Quantos golpes a carapaça engole antes de estourar sozinha. */
    private static final int FULL = 4;
    /** Procissão: quantos se levantam, até onde vão e os ticks em que passam por você, chegam e batem. */
    private static final int DEAD = 5;
    private static final double ROAD = 8;
    private static final int RISE = 13, ARRIVE = 33;

    /** Um golpe da Forma Primordial: tick em que fere e tick em que o próximo já pode sair. */
    private record Blow(int hit, int next, Beat beat) {}
    private static final List<Blow> BLOWS = List.of(
            new Blow(5, 11, new Beat(Shape.ARC, 4.4, 1.3, 7, 12, Act.NONE, 5, true, 0)),
            new Blow(5, 11, new Beat(Shape.ARC, 4.4, 1.3, 7, 12, Act.NONE, 5, true, 0)),
            new Blow(9, 17, new Beat(Shape.RING, 3.4, 0, 10, 20, Act.BREAK, 9, true, 2.6)),
            new Blow(11, 22, new Beat(Shape.RING, 4.2, 0, 13, 28, Act.LIFT, 11, true, 1.2)));

    /** Forma Primordial (0.10.46): cada golpe que fere a estica, até {@code MOST} ticks no total; com {@code RAGE} acertos a outra garra acompanha. */
    private static final int HUNT = 14, MOST = 520, RAGE = 6, GIFT = 10;

    private static int now(ServerPlayer sp) { return Manifest.now(sp); }
    private static int left(ServerPlayer sp, State s, int k) { return Math.max(1, s.until[k] - now(sp)); }
    private static double scale(State s) { return 1 / Powers.Grip.scale(s.arm); } // a área é a mesma com qualquer arma
    private static Forms.Cast run(ServerPlayer sp, State s, int k, Vec3 at, Vec3 d, Beat... beats) { return Forms.run(sp, N, k, at, d, scale(s), List.of(beats)); }

    @Override public String refuse(ServerPlayer sp, State s, int k) { return null; }

    /** O que se vê enquanto o corpo ainda se abre, antes de a Forma existir. */
    static void omen(ServerPlayer sp, State s, int ticks) {
        Manifest.draw(sp, s, PRIMAL, Four.SCENE + 8, sp.position(), sp.position().add(Forms.flat(Spells.dir(sp))), 0, ticks + 2, false);
        Manifest.sound(sp, "nhar4_rasga", 0.8f, 0.85f);
        for (int i = 0; i < 3; i++) { // os três espasmos do gesto, cada um maior
            float up = i;
            Sample.later(sp, 8 + 7 * i, () -> Manifest.sound(sp, up < 2 ? "nhar_garra" : "nhar4_rasga", 0.9f + 0.2f * up, 0.7f + 0.1f * up));
        }
    }

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        int life = Powers.window(N, k);
        switch (k) {
            case CLAWS -> {
                run(sp, s, k, me, d, new Beat(Shape.ARC, 3.6, 1.2, 4, 8, Act.NONE, 1, true, 0), new Beat(Shape.ARC, 3.6, 1.2, 4, 8, Act.NONE, 7, true, 0), new Beat(Shape.ARC, 4.2, 1.0, 7, 18, Act.BREAK, 14, true, 0));
                if (!String.valueOf(EpicFightServer.animation(sp)).contains("nhar4_")) Manifest.step(sp, d, 3);
                Manifest.body(sp, N, 1, life, 0);
                Manifest.draw(sp, s, k, Four.SCENE, me, me.add(d), 3.6, 34, false);
            }
            case BONES -> {
                s.n[k] = 0;
                run(sp, s, k, me, d, new Beat(Shape.RING, 3.2, 0, 5, 14, Act.PUSH, 1, true, 0));
                Manifest.draw(sp, s, k, Four.SCENE, me, me.add(d), 3.2, life, true);
            }
            case SHELL -> {
                s.at[k] = me;
                s.n[k] = 0;
                Manifest.body(sp, N, 3, life, 2);
                Manifest.draw(sp, s, k, Four.SCENE, me, me.add(d), 0, life, true);
            }
            case MARCH -> {
                Vec3 r = Spells.right(d);
                double far = Math.max(1, Bow.room(sp, d, ROAD));
                for (int i = 0; i < DEAD; i++) {
                    int o = i - DEAD / 2;
                    Vec3 from = Forms.ground(sp, me.add(d.scale(1.2 - 0.45 * Math.abs(o))).add(r.scale(1.3 * o)));
                    Manifest.draw(sp, s, k, Four.SCENE + i, from, from.add(d.scale(far)), ARRIVE, 52, false);
                }
                run(sp, s, k, me, d, new Beat(Shape.RING, 2.9, 0, 3, 8, Act.NONE, RISE, false, 1.4), new Beat(Shape.RING, 2.9, 0, 3, 8, Act.NONE, RISE + 8, false, 1.2 + far * 0.4),
                        new Beat(Shape.RING, 2.9, 0, 3, 8, Act.PIN, RISE + 15, false, 1.2 + far * 0.8), new Beat(Shape.RING, 3.4, 0, 8, 20, Act.BREAK, ARRIVE, false, 1.2 + far));
                Sample.later(sp, ARRIVE, () -> Manifest.sound(sp, me.add(d.scale(far)), "nhar4_mortos", 1.2f, 1f));
            }
            default -> {
                int n = now(sp);
                s.blow = s.n[k] = 0;
                s.wildAt = n;
                s.wildEnd = n + MOST;
                s.freeAt = now(sp) + 8;
                s.poseAt = now(sp) + 24;
                run(sp, s, k, me, d, new Beat(Shape.RING, 5.5, 0, 8, 26, Act.PUSH, 1, true, 0));
                Manifest.draw(sp, s, k, Four.SCENE, me, me.add(d), 5.5, MOST, true); // o desenho dura o máximo; quem o encerra é shut
            }
        }
    }

    @Override public boolean again(ServerPlayer sp, State s, int k, int side) {
        if (!s.open(k, now(sp))) return false;
        if (k == SHELL) Manifest.close(sp, s, k); // abrir a carapaça é soltar o que ela guardou
        if (k == PRIMAL && now(sp) - s.wildAt > 20 && !Sample.waiting(sp)) { // de novo: a forma inteira vira um golpe só
            s.offer = true;
            Manifest.close(sp, s, k);
            s.offer = false;
        }
        return true;
    }

    // ------------------------------------------------------------------ Forma Primordial
    static boolean primal(ServerPlayer sp) {
        State s = Manifest.of(sp);
        return s != null && s.power == N && s.open(PRIMAL, now(sp)) && Four.on(sp, s);
    }

    /** O ataque da Forma: garra, garra, os quatro braços no chão e o bote. Verdadeiro se saiu. */
    static boolean strike(ServerPlayer sp) {
        State s = Manifest.of(sp);
        int n = now(sp);
        if (s == null || n < s.freeAt || Sample.waiting(sp) || !sp.onGround() || !EpicFightServer.ready(sp)) return false;
        int i = n - s.freeAt > 16 ? sp.isSprinting() ? BLOWS.size() - 1 : 0 : s.blow; // correndo, abre com o bote
        Blow b = BLOWS.get(i);
        if (!EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/nhar4_fera_" + (i + 1))) return false;
        s.blow = (i + 1) % BLOWS.size();
        s.freeAt = n + b.next;
        s.poseAt = n + b.next + 9;
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        boolean rage = s.n[PRIMAL] >= RAGE && i < 2;
        Forms.Cast c = rage ? run(sp, s, PRIMAL, me, d, b.beat, new Beat(Shape.ARC, 4.4, 1.3, 3.5f, 6, Act.NONE, b.hit + 5, true, 0)) : run(sp, s, PRIMAL, me, d, b.beat);
        if (rage) Sample.later(sp, 4, () -> Manifest.draw(sp, s, PRIMAL, Four.SCENE + 2 - i, sp.position(), sp.position().add(d), 6, 22, false));
        Sample.later(sp, b.hit + 2, () -> hunt(sp, s, c));
        Manifest.draw(sp, s, PRIMAL, Four.SCENE + 1 + i, me, me.add(d), b.hit, 26, false);
        Manifest.sound(sp, i < 2 ? "nhar4_talho" : "nhar4_salto", 1f, i == 1 ? 1.1f : 1f);
        return true;
    }

    /** A Forma vive da caça: golpe que fere empurra o fim para a frente; parado, ela se desfaz no tempo de sempre. */
    private static void hunt(ServerPlayer sp, State s, Forms.Cast c) {
        if (c == null || c.hits == 0 || s != Manifest.of(sp) || !s.open(PRIMAL, now(sp))) return;
        s.until[PRIMAL] = Math.max(s.until[PRIMAL], Math.min(s.wildEnd, s.until[PRIMAL] + HUNT));
        if (++s.n[PRIMAL] == RAGE) Manifest.sound(sp, "nhar4_rasga", 1.1f, 1.25f);
        Manifest.sync(sp);
    }

    // ------------------------------------------------------------------ o combate avisa
    @Override public void tick(ServerPlayer sp, State s, int n) {
        if (n == s.poseAt && s.open(PRIMAL, n) && left(sp, s, PRIMAL) > 12 && EpicFightServer.ready(sp)) EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/nhar4_postura"); // o corpo parado também é outro
    }

    @Override public void contact(ServerPlayer sp, State s, Vec3 at, LivingEntity e) {
        int n = now(sp);
        if (e == null) return;
        Vec3 d = Forms.flat(Spells.dir(sp));
        if (s.open(CLAWS, n) && n - s.beatAt >= 9) { // a garra continua na mão: entra junto com a arma
            s.beatAt = n;
            run(sp, s, CLAWS, e.position(), d, new Beat(Shape.PILLAR, 1.3, 2, 2, 5, Act.NONE, 2, false, 0)).quiet = true;
            Manifest.draw(sp, s, CLAWS, Four.SCENE + 1, at, at.add(d), 0, 14, false);
            Manifest.sound(sp, at, "nhar_garra", 0.6f, 1.2f);
        }
        if (s.open(BONES, n) && n - s.gapAt >= 7) { // um lado, o outro, e no terceiro os quatro braços juntos
            s.gapAt = n;
            boolean all = ++s.n[BONES] % 3 == 0;
            int side = all ? 0 : s.n[BONES] % 3 == 1 ? 1 : -1;
            run(sp, s, BONES, e.position(), d, all ? new Beat(Shape.RING, 2.8, 0, 6, 18, Act.BREAK, 5, false, 0) : new Beat(Shape.PILLAR, 1.5, 2, 3.5f, 8, Act.NONE, 4, false, 0));
            Manifest.draw(sp, s, BONES, Four.SCENE + 1, sp.position(), e.position(), side, 18, false);
            Manifest.sound(sp, e.position(), all ? "nhar4_quatro" : "poder_nhar_16_golpe", 1f, all ? 1f : 1.05f + 0.08f * side);
            Manifest.react(sp, s);
        }
    }

    @Override public float guard(ServerPlayer sp, State s, LivingEntity foe, boolean common) {
        int n = now(sp);
        if (s.open(PRIMAL, n)) return 0.65f;
        if (!s.open(SHELL, n)) return 1;
        s.n[SHELL]++;
        Manifest.draw(sp, s, SHELL, Four.SCENE + 1, sp.position(), foe.position(), s.n[SHELL], Math.max(14, left(sp, s, SHELL)), false);
        Manifest.sound(sp, "nhar_apara", 1.1f, 1.1f - 0.08f * s.n[SHELL]);
        Manifest.gain(sp, s, Manifest.SHIELD);
        if (s.n[SHELL] >= FULL) s.until[SHELL] = n + 1; // cheia: estoura no próximo tick, com este golpe já contado
        return common ? 0.3f : 0.7f;
    }

    @Override public void shut(ServerPlayer sp, State s, int k) {
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        switch (k) {
            case CLAWS -> Manifest.unbody(sp, 1);
            case SHELL -> {
                Manifest.unbody(sp, 3);
                if (s.quit || s.at[k] == null) return;
                int held = Math.min(FULL, s.n[k]);
                double wide = 3.6 + 0.35 * held;
                run(sp, s, k, me, d, new Beat(Shape.RING, wide, 0, 5 + 2.5f * held, 14 + 4 * held, Act.PUSH, 1, true, 0));
                Manifest.draw(sp, s, k, Four.SCENE + 2, me, me.add(d), wide, 30, false);
                Manifest.sound(sp, "nhar4_estoura", 1.2f, 1.1f - 0.05f * held);
            }
            case PRIMAL -> {
                s.poseAt = -1;
                if (s.quit || !sp.isAlive()) return;
                if (s.offer) { // sacrifício: tudo o que ela caçou sai de uma vez
                    int fed = Math.min(GIFT, s.n[k]);
                    double wide = 4 + 0.3 * fed;
                    run(sp, s, k, me, d, new Beat(Shape.RING, wide, 0, 10 + 2 * fed, 24 + 4 * fed, Act.BREAK, 4, true, 0));
                    Manifest.draw(sp, s, k, Four.SCENE + 5, me, me.add(d), wide, 34, false);
                    Manifest.sound(sp, "nhar4_estoura", 1.4f, 0.85f);
                } else Manifest.draw(sp, s, k, Four.SCENE + 7, me, me.add(d), 3, 30, false);
                Manifest.sound(sp, "nhar4_volta", 1f, 1f);
                if (EpicFightServer.ready(sp)) EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/nhar4_ergue");
            }
            default -> { }
        }
    }

    @Override public int shape(State s, int n) { return s.open(BONES, n) ? 6 : s.open(CLAWS, n) ? 5 : 0; }
}
