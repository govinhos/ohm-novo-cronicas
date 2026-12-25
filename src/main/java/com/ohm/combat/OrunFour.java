package com.ohm.combat;

import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Act;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Power;
import com.ohm.combat.Powers.Shape;
import com.ohm.yard.Lab;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Orun simples (0.10.13, escolha do criador): uma tecla por elemento, sem coleta, sem carga e sem fusão. 1 fogo avança, 2 água puxa, 3 terra
 * ergue e protege, 4 ar lança e reposiciona; a primeira tecla da segunda página é a suprema, os quatro em sequência. Vale na Arena com o
 * novo combate ligado ({@link Lab#sample}); desligado, voltam as técnicas antigas e as teclas que o jogador escolheu.
 *
 * <p>Os números das habilidades são os que já existiam ({@link OrunNova}), então marca, proteção da cunha, custo e recarga continuam lá. Só o
 * gesto ({@code tools/anim/elementos.py}), a área e o desenho (fase {@link #SCENE} em diante, {@code client/vfx/OrunScenes}) são daqui.</p>
 */
final class OrunFour implements Manifest.Kit {
    static final OrunFour KIT = new OrunFour();
    /** Fase dos desenhos deste modo; as antigas são menores. */
    static final int SCENE = 10;
    private static final Power O = Power.ORUN;
    private static final int[] KEYS = {OrunNova.FIRE, OrunNova.WATER, OrunNova.EARTH, OrunNova.WIND, OrunNova.CYCLE, -1, -1};

    /** Suprema: raio, e em que tick cada elemento chega (água, ar, fogo, terra). O gesto e a cena seguem estes tempos. */
    private static final double WIDE = 5;
    private static final int PULL = 4, RISE = 16, BURN = 28, SHUT = 42;

    private OrunFour() {}

    static boolean on(ServerPlayer sp, State s) { return s != null && s.power == O && Lab.sample(sp); }
    static int[] keys() { return KEYS.clone(); }

    /** Tecla em que esta habilidade está neste modo, ou −1: ela é das antigas. */
    static int slot(int k) { for (int i = 0; i < KEYS.length; i++) if (KEYS[i] == k) return i; return -1; }

    /** Gesto de corpo inteiro e em que tick ele solta o efeito; null se não é deste modo. */
    static String clip(int k, int side) {
        return switch (k) { case OrunNova.FIRE -> "fogo"; case OrunNova.WATER -> "agua"; case OrunNova.EARTH -> "terra"; case OrunNova.WIND -> side == 1 ? "ar_esq" : side == 2 ? "ar_dir" : "ar"; case OrunNova.CYCLE -> "quatro"; default -> null; };
    }
    static int wait(int k) { return switch (k) { case OrunNova.EARTH -> 8; case OrunNova.WATER -> 7; default -> 6; }; }

    @Override public boolean again(ServerPlayer sp, State s, int k, int side) { return false; }
    @Override public String refuse(ServerPlayer sp, State s, int k) { return null; }
    @Override public void shut(ServerPlayer sp, State s, int k) {} // nada deste modo dura além da própria janela

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        double scale = 1 / Powers.Grip.scale(s.arm.family()); // a área é a mesma com qualquer arma
        boolean body = String.valueOf(com.ohm.compat.EpicFightServer.animation(sp)).contains("orun4_"); // o gesto já leva o corpo
        switch (k) {
            case OrunNova.FIRE -> {
                double far = Bow.room(sp, d, 6);
                run(sp, k, me, d, scale, new Beat(Shape.LINE, 6, 1.3, 6.5f, 12, Act.NONE, 2, true, 0));
                if (!body) Manifest.step(sp, d, 3.2);
                Orun.spot(sp, me.add(d.scale(far)).add(0, 0.2, 0), 0, 80);
                Manifest.draw(sp, s, k, SCENE, me, me.add(d.scale(Math.max(1, far))), 1.3, 24, false);
            }
            case OrunNova.WATER -> {
                double far = Bow.room(sp, d, 8);
                run(sp, k, me, d, scale, new Beat(Shape.LINE, 8, 1.8, 2, 8, Act.PULL, 4, true, 0), new Beat(Shape.RING, 2.8, 0, 3, 8, Act.NONE, 13, true, 0));
                Manifest.draw(sp, s, k, SCENE, me, me.add(d.scale(Math.max(1, far))), 1.8, 26, false);
            }
            case OrunNova.EARTH -> {
                s.at[k] = me; // a cunha segura um golpe comum de quem vier do outro lado (OrunNova.guard)
                s.to[k] = d;
                run(sp, k, me, d, scale, new Beat(Shape.ARC, 3.8, 1.2, 5, 20, Act.LIFT, 2, true, 0));
                Manifest.draw(sp, s, k, SCENE, me.add(d.scale(1.3)), me.add(d.scale(2.3)), 2, Powers.window(O, k), true);
            }
            case OrunNova.WIND -> {
                Vec3 way = side == 1 ? Spells.right(d).scale(-1) : side == 2 ? Spells.right(d) : d.scale(-1);
                run(sp, k, me, d, scale, new Beat(Shape.RING, 3.4, 0, 3, 8, Act.LIFT, 1, false, 0));
                if (!body) Manifest.step(sp, way, 3.2);
                Manifest.draw(sp, s, k, SCENE, me, me.add(way.scale(3)), 3.4, 26, false);
            }
            default -> {
                s.until[k] = -1; // sem segundo toque: os quatro vêm sozinhos
                Vec3 c = Forms.ground(sp, me.add(d.scale(Bow.room(sp, d, 3.5))));
                step(sp, OrunNova.WATER, c, d, scale, new Beat(Shape.RING, WIDE, 0, 3, 8, Act.PULL, PULL, false, 0));
                step(sp, OrunNova.WIND, c, d, scale, new Beat(Shape.RING, WIDE, 0, 3, 8, Act.LIFT, RISE, false, 0));
                step(sp, OrunNova.FIRE, c, d, scale, new Beat(Shape.RING, WIDE, 0, 6, 12, Act.NONE, BURN, false, 0));
                step(sp, OrunNova.EARTH, c, d, scale, new Beat(Shape.RING, WIDE, 0, 9, 24, Act.BREAK, SHUT, false, 0));
                Manifest.draw(sp, s, k, SCENE, c, c.add(d), WIDE, SHUT + 26, false);
                String[] voices = {"orun_agua", "orun_ar", "orun_brasa", "orun_terra"};
                int[] at = {PULL, RISE, BURN, SHUT};
                for (int i = 0; i < 4; i++) { String v = voices[i]; Sample.later(sp, at[i], () -> Manifest.sound(sp, c, v, 1.3f, 0.85f)); }
            }
        }
    }

    private static void run(ServerPlayer sp, int k, Vec3 at, Vec3 d, double scale, Beat... beats) { Forms.run(sp, O, k, at, d, scale, List.of(beats)); }

    /** Um tempo da suprema: usa a matéria do elemento, mas não marca nem devolve Ímpeto. */
    private static void step(ServerPlayer sp, int k, Vec3 at, Vec3 d, double scale, Beat b) { Forms.run(sp, O, k, at, d, scale, List.of(b)).quiet = true; }
}
