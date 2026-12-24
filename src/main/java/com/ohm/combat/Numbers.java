package com.ohm.combat;

/**
 * Medidas das técnicas que mudam com o ramo da maestria (0.10.5, orientação 027): o combate e o diagrama da ficha leem daqui, então
 * o desenho não pode mais contar uma coisa e o golpe outra. Índice do vetor = ramo: 0 sem bifurcação, 1 o da esquerda, 2 o da direita.
 * Blocos, dano, postura e ticks. O que não muda com o ramo fica na classe da técnica.
 */
public final class Numbers {
    private Numbers() {}

    /** Décima Batida: raio e dano da cabeça, raio e dano do eco, e quando ele vem depois do contato. */
    public static final double[] SLAM = {2.4, 2.4, 1.6}, ECHO_WIDE = {2.4, 3.4, 1.6};
    public static final float[] SLAM_HURT = {9.1f, 9.1f, 11.4f}, ECHO_HURT = {4.9f, 3.7f, 4.9f};
    public static final int ECHO = 10, SLAM_REST = 8;

    /** Costela do Açude: comprimento e meia largura da faixa. */
    public static final double[] BAND = {5.5, 4.6, 7.5}, BAND_SIDE = {1.7, 2.4, 1.3};

    /** Horizonte Partido: alcance do arco, meio ângulo, ticks até a volta, dano dela e postura (comum e com o aperfeiçoamento). */
    public static final double[] SHORE = {3.6, 4.4, 3.6};
    public static final double SHORE_HALF = 1.25;
    public static final int[] SHORE_BACK = {8, 8, 5};
    public static final float[] SHORE_HURT = {5f, 4f, 5f}, SHORE_POSTURE = {12f, 22f};

    /** Lua de Cobre: borda, miolo fraco e dano nos dois. */
    public static final double[] RING = {3.2, 4, 2.6};
    public static final double RING_CORE = 1.7;
    public static final float[] RING_HURT = {7f, 5.5f, 7f}, RING_NEAR = {3f, 3f, 7f};

    /** Punhos do Fundidor: alcance, postura depois da sequência e fora dela. */
    public static final double[] PRESS = {1.9, 2.6, 1.9};
    public static final float[] PRESS_SHUT = {45f, 36f, 58f}, PRESS_LOOSE = {20f, 16f, 12f};

    /** Catalisadores: raio do selo, o que o abrigo ganha, o segundo trecho do Prisma e o passo de quem mira. */
    public static final double[] SEAL = {2, 2, 2.8}, SHELTER_MORE = {0, 1.2, 0};
    public static final int SEAL_LONGER = 60, SHELTER_LONGER = 40, PRISM_LONGER = 4;
    public static final double AIM_SLOW = -0.55, AIM_SLOW_FINE = -0.25;

    /** Arco da Mata: passo na tensão, postura do tiro e a recuperação do Prego de freixo. */
    public static final double[] DRAW_SLOW = {-0.45, -0.3, -0.45}, SHOT_POSTURE = {1, 0.7, 1.7};
    public static final int NAIL_REST = 10;
}
