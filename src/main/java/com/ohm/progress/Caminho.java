package com.ohm.progress;

import com.ohm.combat.Powers;
import com.ohm.combat.Powers.Power;

import java.util.function.IntPredicate;

/**
 * Os Caminhos de cada Manifestação (0.10.43): três por poder, cinco lugares em cada um, e o que abrir. É a única tabela: para mudar uma
 * habilidade de lugar, troque o número dela aqui. O lugar {@code n} segue {@link Powers#branch} e {@link Powers#tier}: 0 a 2 entradas,
 * 3 a 8 laterais (duas por Caminho), 9 a 11 domínios, 12 a 14 supremas. −1 é lugar reservado, sem habilidade ainda.
 */
public final class Caminho {
    private static final int[][] TREE = {{},
            // Órbita (gravidade), Hora (tempo), Rumo (trajetória)
            {20, 21, 19, /**/ 22, 17, 2, 15, 0, 4, /**/ 10, 7, 16, /**/ 13, 14, 12},
            // Corrente, Fusão, Morada: hoje só existem os quatro elementos e a Convergência
            {16, 17, 18, /**/ 19, -1, -1, -1, -1, -1, /**/ -1, -1, -1, /**/ -1, 26, -1},
            // Cortejo (mortos), Forma (corpo), Sombra
            {20, 19, 3, /**/ 22, 17, 21, 2, 7, 0, /**/ 15, 16, 9, /**/ 18, 23, 12}, {}};
    /** Com o que se começa nas teclas, em ordem; a última é a suprema. */
    private static final int[][] FIRST = {{-1, -1, -1, -1, -1}, {19, 20, 21, 22, 13}, {16, 17, 18, 19, 26}, {19, 20, 21, 22, 23}, {15, 16, 17, 18, 21}};
    /** Lugares já abertos na folha da Arena, para as teclas de início valerem. */
    private static final int[][] GIVEN = {{}, {3, 9, 12}, {3, 13}, {3, 5, 10, 13}, {}};

    private Caminho() {}

    public static boolean has(Power p) { return TREE[p.ordinal()].length > 0; }
    /** Habilidade do lugar, ou −1. */
    public static int skill(Power p, int n) { return has(p) ? TREE[p.ordinal()][n] : -1; }
    /** Lugar da habilidade, ou −1 se nenhum Caminho leva a ela. */
    public static int place(Power p, int k) { int[] t = TREE[p.ordinal()]; if (k >= 0) for (int n = 0; n < t.length; n++) if (t[n] == k) return n; return -1; }
    public static int[] first(Power p) { return FIRST[p.ordinal()].clone(); }
    static int[] given(Power p) { return GIVEN[p.ordinal()]; }
    /** Pontos que o lugar custa: a entrada é livre. */
    public static int price(int n) { return Powers.price(n); }

    /** O degrau de baixo já foi alcançado? Lugar reservado não barra: conta o que vem antes dele. */
    public static boolean reached(Power p, int n, IntPredicate learned) {
        int b = Powers.branch(n), side = Powers.SIDE + 2 * b;
        return switch (Powers.tier(n)) {
            case 0 -> true;
            case 1 -> open(p, b, learned);
            case 2 -> skill(p, side) < 0 && skill(p, side + 1) < 0 ? open(p, b, learned) : open(p, side, learned) || open(p, side + 1, learned);
            default -> skill(p, Powers.MASTER + b) < 0 ? reached(p, Powers.MASTER + b, learned) : open(p, Powers.MASTER + b, learned);
        };
    }

    /** O lugar que ainda falta logo abaixo deste, ou −1 se ele já pode ser aberto. */
    private static int below(Power p, int n, IntPredicate learned) {
        if (reached(p, n, learned)) return -1;
        int b = Powers.branch(n), side = Powers.SIDE + 2 * b, tier = Powers.tier(n);
        if (tier == 3) return skill(p, Powers.MASTER + b) >= 0 ? Powers.MASTER + b : below(p, Powers.MASTER + b, learned);
        return tier == 2 && skill(p, side) >= 0 ? side : tier == 2 && skill(p, side + 1) >= 0 ? side + 1 : b;
    }

    /** O trajeto mais curto até {@code n}, do primeiro lugar a abrir até ele mesmo. Vazio se ele já está aberto. */
    public static java.util.List<Integer> route(Power p, int n, IntPredicate learned) {
        java.util.List<Integer> out = new java.util.ArrayList<>();
        if (skill(p, n) < 0 || open(p, n, learned)) return out;
        for (int x = n; x >= 0; x = below(p, x, learned)) out.add(0, x);
        return out;
    }
    public static int price(java.util.List<Integer> route) { int c = 0; for (int n : route) c += price(n); return c; }

    private static boolean open(Power p, int n, IntPredicate learned) { int k = skill(p, n); return k >= 0 && learned.test(k); }
}
