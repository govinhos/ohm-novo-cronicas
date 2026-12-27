package com.ohm.entity;

/**
 * Quanto tempo um golpe de chefe tem de dar a quem foge a pé (0.10.29). O criador mediu na mão: um golpe que mira até o fim não deixa saída nem correndo nem
 * esquivando. A regra é uma só para todos: o lugar do golpe para de seguir a pessoa cedo o bastante para ela reagir e sair dele correndo, sem rolar.
 */
final class Fuga {
    /** Blocos por tick de quem corre, já com folga para virar o corpo. */
    static final double RUN = 0.24;
    /** Ticks até a pessoa perceber e começar a correr. */
    static final int REACT = 7;

    private Fuga() {}

    /** Ticks para reagir e andar esta distância. */
    static int ticks(double blocks) { return REACT + (int) Math.ceil((Math.max(0, blocks) + 0.4) / RUN); }
}
