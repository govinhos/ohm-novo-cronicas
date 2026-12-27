package com.ohm.entity;

/** Números das cenas de chefe (0.10.26). O servidor pede por {@code WeaponFx.boss}; o desenho está em {@code client/vfx/BossScenes}. */
public final class BossScene {
    public static final int LOCK = 0, BELL_FREE = 1, PENDULUM = 2, BELL_LAND = 3, MOUTH = 4, TOLL = 5,
            WHEEL_OUT = 6, WHEEL_BACK = 7, STEAM = 8, AXLE = 9, DOCK = 10, AXLE_FREE = 11,
            SHED = 12, PLATE = 13, ARC = 14, CHILL = 15, BRAKE = 16, BROW = 17,
            GROUND_MOUTH = 18, SEAM = 19, SECOND_MOUTH = 20,
            FALL = 21, BURST = 22,
            VEIL = 23, CUT = 24, STUCK = 25,
            /** 0.10.30: a onda, a queda ou o jato se parte em volta de quem o aparou. */
            SPLIT = 26,
            /** 0.10.31: a fenda no teto por onde o Badalo entra, e a sala que muda em anel ({@code yard/Campanario}). */
            RIFT = 27, WORLD = 28;

    private BossScene() {}
}
