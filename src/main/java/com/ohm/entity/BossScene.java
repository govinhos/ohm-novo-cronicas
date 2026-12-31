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
            /** 0.10.31: a fenda no teto por onde o chefe entra, e a sala que muda em anel ({@code yard/SalaViva}). */
            RIFT = 27, WORLD = 28,
            /** 0.10.39: Ezran. Troca de manto (o tamanho é o número do manto), uma cena por golpe e as junções. */
            ROBE = 29, TONGUE = 30, EMBER = 31, EMBER_FIST = 32, SPIKES = 33, FROST = 34, MONOLITH = 35, QUAKE = 36, STONE_FIST = 37, BOLT = 38, WIND_STEP = 39, PALM = 40, REPULSE = 41,
            STEAM_CLOAK = 42, MAGMA = 43, BLIZZARD = 44, BOULDER = 45, SUMMON = 46, SAFE = 47, PILLAR = 48, UNION = 49, WINGS = 50,
            /**
             * 0.10.45: a arena que muda e ataca. ARENA leva o número do manto no tamanho. Rajada: a direção traz o elemento na altura; o tamanho, a meia largura
             * da sala. GEYSER é a pancada marcada da arena, com o elemento na altura da direção.
             */
            ARENA = 51, GUST_WARN = 52, GUST = 53, GEYSER = 54,
            /** 0.10.46: a sala que se desfaz para fora quando o lugar se abre (tamanho: meia largura), e a sombra de quem vem de cima. */
            WALLS = 55, SHADE = 56,
            /**
             * 0.10.50: antes de Ezran. WAKE é um monólito que acorda e AURA o que ele solta enquanto espera (tamanho: quantos já ardem). STREAM leva a energia do alto
             * do monólito até onde ele se forma (direção: rumo do meio; tamanho: distância). CORE é o nó no ar. O elemento vem na altura da direção.
             */
            WAKE = 57, AURA = 58, STREAM = 59, CORE = 60,
            /** 0.10.50: uma batida do compasso (direção: manto na altura, x = 1 perto ou 2 longe; tamanho: raio) e as paredes que giram (altura da direção: manto, mais 10 se giram ao contrário, mais 20 se são quatro; tamanho: alcance). */
            BEAT = 61, WHEEL = 62,
            /** 0.10.52: Ezran cai e a energia volta ao monólito (direção: rumo dele, com o elemento na altura; tamanho: distância). */
            RETURN = 63,
            /** 0.10.54: o que vem do lugar ou do alto, já a caminho da marca, e a pancada dele (direção: prazo em x e matéria em y, ver {@code BossScenes}; tamanho: raio). */
            OMEN = 64, HIT = 65;
    /** Matérias de {@link #OMEN} e {@link #HIT}. */
    public static final int TOWER = 0, POOL = 1, QUARRY = 2, FLINTS = 3, GRIT = 4;

    private BossScene() {}
}
