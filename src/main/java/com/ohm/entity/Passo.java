package com.ohm.entity;

/**
 * 0.10.41: a curva de todo passo curto de chefe. Sai depressa, corre e assenta, e a soma das fatias é sempre um: o corpo anda exatamente
 * a distância que foi conferida antes, seja qual for a duração.
 */
final class Passo {
    /** Parte do tempo acelerando e parte assentando. */
    private static final double RISE = 0.18, FALL = 0.42;

    private Passo() {}

    /** Quanto do caminho já foi andado na fração {@code u} do tempo. */
    static double at(double u) {
        u = Math.max(0, Math.min(1, u));
        double top = 1 / (1 - RISE / 2 - FALL / 2);
        if (u < RISE) return top * u * u / (2 * RISE);
        if (u <= 1 - FALL) return top * (u - RISE / 2);
        double left = 1 - u;
        return 1 - top * left * left / (2 * FALL);
    }

    /** Fatia do tick {@code t} (de 1 a {@code n}). */
    static double slice(int t, int n) { return at(t / (double) n) - at((t - 1) / (double) n); }
}
