package com.ohm.combat;

import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Act;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Power;
import com.ohm.combat.Powers.Shape;
import com.ohm.yard.Lab;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Orun simples (0.10.13, escolha do criador): uma tecla por elemento, sem coleta, sem carga e sem fusão. 1 fogo avança, 2 água puxa, 3 terra
 * ergue e protege, 4 ar lança e reposiciona; a primeira tecla da segunda página é a suprema, os quatro em sequência. Vale na Arena com o
 * novo combate; desde a 0.10.30 é o único Orun que existe, com {@link Lab#sample} ligado ou não.
 *
 * <p>0.10.30: cada elemento tem dois tempos. O primeiro toque age na hora; o segundo, dentro de {@link #ECHO}, completa o gesto e não custa nada.
 * Nenhum elemento se colhe, se carrega ou espera por outro: cada tecla tem um papel inteiro.</p>
 * <ul>
 *   <li><b>Fogo, dano:</b> corta para a frente e põe em chamas; o segundo toque faz o rastro irromper.</li>
 *   <li><b>Água, resposta:</b> puxa quem está à frente e, enquanto a corrente dura, amortece o primeiro golpe comum que chegar e o devolve em onda
 *       ({@link #flow}); o segundo toque a solta antes e dá fôlego.</li>
 *   <li><b>Terra, postura:</b> as placas sobem e cobrem de um golpe comum; o segundo toque as arremessa.</li>
 *   <li><b>Ar, movimento:</b> passo para o lado pedido; o segundo toque volta em estocada, e a estocada que fere devolve o passo ({@link #touched}).</li>
 * </ul>
 *
 * <p>Os números das habilidades são os que já existiam ({@link OrunNova}), então marca, proteção da cunha, custo e recarga continuam lá. Só o
 * gesto ({@code tools/blender/gestos_poderes.py}), a área e o desenho (fase {@link #SCENE} em diante, {@code client/vfx/OrunScenes}) são daqui.</p>
 */
final class OrunFour implements Manifest.Kit {
    static final OrunFour KIT = new OrunFour();
    /** Fase dos desenhos deste modo; as antigas são menores. */
    static final int SCENE = 10;
    private static final Power O = Power.ORUN;
    static final int[] KEYS = {OrunNova.FIRE, OrunNova.WATER, OrunNova.EARTH, OrunNova.WIND, OrunNova.CYCLE, -1, -1};

    /** Suprema: raio, e em que tick cada elemento chega (água, ar, fogo, terra). O gesto e a cena seguem estes tempos. */
    private static final double WIDE = 6;
    private static final int PULL = 3, RISE = 10, BURN = 17, SHUT = 26;

    private OrunFour() {}

    static boolean on(ServerPlayer sp, State s) { return s != null && s.power == O; }

    /** Gesto de corpo inteiro e em que tick ele solta o efeito; null se não é deste modo. */
    static String clip(int k, int side) {
        return switch (k) { case OrunNova.FIRE -> "fogo"; case OrunNova.WATER -> "agua"; case OrunNova.EARTH -> "terra"; case OrunNova.WIND -> side == 1 ? "ar_esq" : side == 2 ? "ar_dir" : "ar"; case OrunNova.CYCLE -> "quatro"; default -> null; };
    }
    static int wait(int k) { return switch (k) { case OrunNova.EARTH, OrunNova.FIRE, OrunNova.WIND -> 3; default -> 4; }; }

    /** Janela do segundo tempo, em ticks. */
    private static final int ECHO = 34, FED_GAP = 10, AGAIN = 6;
    /** Ímpeto de cada habilidade que fere, qualquer que seja. */
    private static final float FED = 7;

    /** Uma habilidade daqui feriu alguém. */
    static void touched(ServerPlayer sp, State s, int k, LivingEntity e) {
        if (k < OrunNova.FIRE || k > OrunNova.WIND) return;
        int n = Manifest.now(sp);
        if (k == OrunNova.FIRE) e.igniteForSeconds(3);
        if (k == OrunNova.WIND && n - s.lungeAt <= 14) { // a estocada pegou: o passo volta, uma vez por estocada
            s.lungeAt = -1000;
            Manifest.soon(sp, k, AGAIN);
            Manifest.sound(sp, "orun30_elo", 0.7f, 1.2f);
        }
        if (n - s.litAt >= FED_GAP) { s.litAt = n; Manifest.light(sp, s, FED); }
        Manifest.sync(sp);
    }

    /** A corrente em volta de quem chamou a água: o primeiro golpe comum perde mais da metade da força e volta como onda. */
    static boolean flow(ServerPlayer sp, State s) {
        if (!s.open(OrunNova.WATER, Manifest.now(sp)) || s.to[OrunNova.WATER] == null) return false;
        Sample.later(sp, 1, () -> KIT.again(sp, s, OrunNova.WATER, 0));
        return true;
    }

    @Override public boolean again(ServerPlayer sp, State s, int k, int side) {
        if (k < OrunNova.FIRE || k > OrunNova.WIND || !s.open(k, Manifest.now(sp)) || s.at[k] == null || s.to[k] == null) return false;
        if (Sample.waiting(sp) || !sp.isAlive()) return true;
        Vec3 from = s.at[k], d = s.to[k], aim = Forms.flat(Spells.dir(sp));
        double scale = 1 / Powers.Grip.scale(s.arm);
        Manifest.close(sp, s, k);
        String clip = switch (k) { case OrunNova.FIRE -> "orun4_terra"; case OrunNova.WIND -> "orun4_fogo"; default -> "aethr4_ruptura"; };
        boolean body = sp.onGround() && !Arms.scripted(sp) && !Bow.active(sp) && !Spells.active(sp) && com.ohm.compat.EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + clip);
        Sample.later(sp, body ? 3 : 1, () -> {
            switch (k) {
                case OrunNova.FIRE -> {
                    double far = Math.max(2, Bow.room(sp, d, 6));
                    run(sp, k, from, d, scale, new Beat(Shape.LINE, far, 1.8, 8, 20, Act.LIFT, 1, false, 0));
                    Manifest.draw(sp, s, k, SCENE + 1, from, from.add(d.scale(far)), 1.8, 28, false);
                }
                case OrunNova.WATER -> {
                    Vec3 me = sp.position();
                    run(sp, k, me, aim, scale, new Beat(Shape.RING, 4, 0, 5, 14, Act.PUSH, 1, false, 0));
                    Vigor.restore(sp, 14); // a maré devolve o fôlego de quem a chamou
                    Manifest.draw(sp, s, k, SCENE + 1, me, me.add(aim), 4, 26, false);
                }
                case OrunNova.EARTH -> {
                    double far = Math.max(2, Bow.room(sp, d, 9));
                    run(sp, k, from, d, scale, new Beat(Shape.LINE, far, 1.8, 8, 26, Act.BREAK, 3, false, 0));
                    Manifest.draw(sp, s, k, SCENE + 1, from.add(d.scale(1.3)), from.add(d.scale(far)), 1.8, 26, false);
                }
                default -> {
                    Vec3 me = sp.position();
                    double far = Math.max(1, Bow.room(sp, aim, 5));
                    s.lungeAt = Manifest.now(sp);
                    run(sp, k, me, aim, scale, new Beat(Shape.LINE, 5.5, 1.3, 7, 14, Act.NONE, 2, true, 0));
                    if (!body) Manifest.step(sp, aim, 4);
                    Manifest.draw(sp, s, k, SCENE + 1, me, me.add(aim.scale(far)), 1.3, 22, false);
                }
            }
            Manifest.sound(sp, "orun30_" + switch (k) { case OrunNova.FIRE -> "irrompe"; case OrunNova.WATER -> "rebenta"; case OrunNova.EARTH -> "placas"; default -> "estoca"; }, 1.2f, 1f);
        });
        return true;
    }

    /** Guarda de onde o segundo tempo parte. */
    private static void echo(ServerPlayer sp, State s, int k, Vec3 at, Vec3 d) {
        s.at[k] = at;
        s.to[k] = d;
        s.until[k] = Math.max(s.until[k], Manifest.now(sp) + ECHO);
    }
    @Override public String refuse(ServerPlayer sp, State s, int k) { return null; }
    @Override public void shut(ServerPlayer sp, State s, int k) {} // o segundo tempo que ninguém pediu apenas se apaga

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        double scale = 1 / Powers.Grip.scale(s.arm); // a área é a mesma com qualquer arma
        if (k >= OrunNova.FIRE && k <= OrunNova.WIND) echo(sp, s, k, me, d);
        boolean body = String.valueOf(com.ohm.compat.EpicFightServer.animation(sp)).contains("orun4_"); // o gesto já leva o corpo
        switch (k) {
            case OrunNova.FIRE -> {
                double far = Bow.room(sp, d, 6);
                run(sp, k, me, d, scale, new Beat(Shape.LINE, 6, 1.5, 7, 14, Act.NONE, 2, true, 0));
                if (!body) Manifest.step(sp, d, 3.2);
                Manifest.draw(sp, s, k, SCENE, me, me.add(d.scale(Math.max(1, far))), 1.3, 24, false);
            }
            case OrunNova.WATER -> {
                double far = Bow.room(sp, d, 8);
                Orun.spot(sp, me.add(d.scale(far * 0.6)), 1, 60); // o chão fica molhado: esfria e freia o chefe que corre quente
                run(sp, k, me, d, scale, new Beat(Shape.LINE, 8, 2, 3, 10, Act.PULL, 3, true, 0), new Beat(Shape.RING, 3, 0, 4, 10, Act.NONE, 11, true, 0));
                Manifest.draw(sp, s, k, SCENE, me, me.add(d.scale(Math.max(1, far))), 1.8, 26, false);
            }
            case OrunNova.EARTH -> {
                s.at[k] = me; // a cunha segura um golpe comum de quem vier do outro lado (OrunNova.guard)
                s.to[k] = d;
                run(sp, k, me, d, scale, new Beat(Shape.ARC, 4, 1.3, 6, 24, Act.LIFT, 1, true, 0));
                Manifest.draw(sp, s, k, SCENE, me.add(d.scale(1.3)), me.add(d.scale(2.3)), 2, Powers.window(O, k), true);
            }
            case OrunNova.WIND -> {
                Vec3 way = side == 1 ? Spells.right(d).scale(-1) : side == 2 ? Spells.right(d) : d.scale(-1);
                run(sp, k, me, d, scale, new Beat(Shape.RING, 3.6, 0, 4, 12, Act.LIFT, 1, false, 0));
                if (!body) Manifest.step(sp, way, 3.2);
                Manifest.draw(sp, s, k, SCENE, me, me.add(way.scale(3)), 3.4, 26, false);
            }
            default -> {
                s.until[k] = -1; // sem segundo toque: os quatro vêm sozinhos
                Vec3 c = Forms.ground(sp, me.add(d.scale(Bow.room(sp, d, 3.5))));
                step(sp, OrunNova.WATER, c, d, scale, new Beat(Shape.RING, WIDE, 0, 4, 12, Act.PULL, PULL, false, 0));
                step(sp, OrunNova.WIND, c, d, scale, new Beat(Shape.RING, WIDE, 0, 5, 12, Act.LIFT, RISE, false, 0));
                step(sp, OrunNova.FIRE, c, d, scale, new Beat(Shape.RING, WIDE, 0, 8, 16, Act.NONE, BURN, false, 0));
                step(sp, OrunNova.EARTH, c, d, scale, new Beat(Shape.RING, WIDE, 0, 14, 40, Act.BREAK, SHUT, false, 0));
                Manifest.draw(sp, s, k, SCENE, c, c.add(d), WIDE, SHUT + 26, false);
                String[] voices = {"orun_agua", "orun_ar", "orun_brasa", "orun_terra"};
                int[] at = {PULL, RISE, BURN, SHUT};
                Sample.later(sp, SHUT, () -> Manifest.sound(sp, c, "orun30_quatro", 1.6f, 1f));
                for (int i = 0; i < 4; i++) { String v = voices[i]; Sample.later(sp, at[i], () -> Manifest.sound(sp, c, v, 1.3f, 0.85f)); }
            }
        }
    }

    private static void run(ServerPlayer sp, int k, Vec3 at, Vec3 d, double scale, Beat... beats) { Forms.run(sp, O, k, at, d, scale, List.of(beats)); }

    /** Um tempo da suprema: usa a matéria do elemento, mas não marca nem devolve Ímpeto. */
    private static void step(ServerPlayer sp, int k, Vec3 at, Vec3 d, double scale, Beat b) { Forms.run(sp, O, k, at, d, scale, List.of(b)).quiet = true; }
}
