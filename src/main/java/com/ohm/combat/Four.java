package com.ohm.combat;

import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Power;
import com.ohm.yard.Lab;
import net.minecraft.server.level.ServerPlayer;

/**
 * O novo combate das Manifestações (Orun na 0.10.13, Aethr e Nhar na 0.10.14): quatro habilidades nas teclas 1 a 4 e a suprema na primeira
 * tecla da segunda página. Vale na Arena com {@link Lab#sample} ligado; desligado, voltam as técnicas antigas e as teclas do jogador.
 *
 * <p>Aqui fica só o que os três dividem: que habilidade está em que tecla, que gesto a faz e em que tick ele solta o efeito. O efeito é do
 * {@link Manifest.Kit} de cada via ({@link OrunFour}, {@link AethrFour}, {@link NharFour}). Os gestos saem de {@code tools/anim/elementos.py}
 * e {@code tools/anim/vias.py}: mudou um tempo lá, mude {@link #wait}.</p>
 */
public final class Four {
    /** Fase dos desenhos deste modo; as das técnicas antigas são menores. */
    static final int SCENE = 10;
    private static final int[] AETHR = {AethrFour.RUPTURE, AethrFour.WELL, AethrFour.INTERVAL, AethrFour.INVERT, AethrTrail.SKY, -1, -1};
    private static final int[] NHAR = {NharFour.CLAWS, NharFour.BONES, NharFour.SHELL, NharFour.MARCH, NharFour.PRIMAL, -1, -1};

    private Four() {}

    static boolean on(ServerPlayer sp, State s) { return s != null && of(s.power) != null && Lab.sample(sp); }
    private static int[] of(Power p) { return switch (p) { case AETHR -> AETHR; case ORUN -> OrunFour.KEYS; case NHAR -> NHAR; default -> null; }; }
    static int[] keys(Power p) { return of(p).clone(); }

    /** Tecla em que esta habilidade está neste modo, ou −1: ela é das antigas. */
    static int slot(Power p, int k) { int[] all = of(p); for (int i = 0; i < all.length; i++) if (all[i] == k) return i; return -1; }

    /** Gesto de corpo inteiro (biped/skill), ou null. {@code side}: 1 esquerda, 2 direita. */
    public static String clip(Power p, int k, int side) {
        return switch (p) {
            case ORUN -> { String own = OrunFour.clip(k, side); yield own == null ? null : "orun4_" + own; }
            case AETHR -> switch (k) {
                case AethrFour.RUPTURE -> "aethr4_ruptura"; case AethrFour.WELL -> "aethr4_singularidade"; case AethrFour.INTERVAL -> "aethr4_intervalo";
                case AethrFour.INVERT -> "aethr4_inversao"; case AethrTrail.SKY -> "aethr4_firmamento"; default -> null;
            };
            case NHAR -> switch (k) {
                case NharFour.CLAWS -> "nhar4_garras"; case NharFour.BONES -> "nhar4_ossatura"; case NharFour.SHELL -> "nhar4_carapaca";
                case NharFour.MARCH -> "nhar4_procissao"; case NharFour.PRIMAL -> "nhar4_primordial"; default -> null;
            };
            default -> null;
        };
    }

    /** Em que tick o gesto solta o efeito. */
    static int wait(Power p, int k) {
        return switch (p) {
            case ORUN -> OrunFour.wait(k);
            case AETHR -> switch (k) { case AethrFour.RUPTURE -> 6; case AethrTrail.SKY -> 4; default -> 8; };
            case NHAR -> switch (k) { case NharFour.CLAWS -> 4; case NharFour.BONES -> 12; case NharFour.PRIMAL -> 24; default -> 8; };
            default -> 0;
        };
    }

    /** Desenho do preparo: a mão junta o que vai soltar. A Forma Primordial tem o dela. */
    static void omen(ServerPlayer sp, State s, int k, int ticks) {
        if (s.power == Power.NHAR && k == NharFour.PRIMAL) NharFour.omen(sp, s, ticks);
        else {
            if (s.power == Power.AETHR) Manifest.sound(sp, "aethr5_concentra", 0.6f, 1f);
            Manifest.draw(sp, s, k, SCENE + 9, sp.position(), sp.position().add(Forms.flat(Spells.dir(sp))), 0, ticks + 2, false);
        }
    }

    /** Sem chão ou com a corda puxada não há gesto de corpo inteiro: a técnica veste o da antiga mais parecida. */
    static int plain(Power p, int k) { return !Powers.fresh(p, k) ? k : p == Power.NHAR && k == NharFour.PRIMAL ? NharTrail.ANCIENT : k - 4; }
}
