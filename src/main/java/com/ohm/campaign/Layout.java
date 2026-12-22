package com.ohm.campaign;

import com.ohm.OhmMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Percurso do Capítulo Zero na dimensão {@code ohm:eldhollow}. Eixo X é a estrada.
 * Pontos-chave, curva da estrada e volumes de gatilho ficam aqui para o servidor,
 * o construtor do cenário e as câmeras usarem a mesma geometria.
 */
public final class Layout {
    public static final ResourceKey<Level> ELDHOLLOW = ResourceKey.create(Registries.DIMENSION, OhmMod.id("eldhollow"));
    public static final int GROUND = 64; // primeiro bloco de ar sobre o chão plano

    public static final int MIN_X = -96, MIN_Z = -72, MAX_Z = 72;
    /** Fim do cenário de Eldhollow (cresce no traçado 7 para caber a estrada longa e a Havenfall nova). */
    public static int MAX_X = 260;

    /**
     * Linha central da estrada. 0.6.0: percurso em S largo (duas curvas longas entre a partida e o acidente,
     * com retas curtas para contemplar e se preparar), mais uma ondulação miúda de estrada de terra.
     */
    public static double roadZ(double x) {
        return 15 * Math.sin((x + 60) / 50.0) + 2.2 * Math.sin(x / 13.0 + 1.3);
    }

    /** Altura do terreno (topo sólido). Traçado 9: soma a Trilha do Mirante e o relevo que fecha o vale. */
    public static int terrain(int x, int z) {
        int base = ground(x, z);
        if (VERSION < 9) return base;
        int m = overlook(x, z, base);
        return m != Integer.MIN_VALUE ? m : relief(x, z, base);
    }

    /** Ondulação suave; a estrada fica nivelada. */
    private static int ground(int x, int z) {
        double n = 1.6 * Math.sin(x / 17.0 + z / 23.0) + 1.3 * Math.sin(z / 11.0 - x / 29.0) + 0.9 * Math.sin((x + z) / 7.3);
        double d = Math.abs(z - roadZ(x));
        double lift = Mth.clamp((d - 4) / 10.0, 0, 1);
        return GROUND - 1 + (int) Math.round(Math.max(0, n + 1.2) * lift + lift * (d > 30 ? 2 : 0));
    }

    // Interior da carroça (cenário estático; criação de personagem)
    public static final BlockPos INTERIOR = new BlockPos(-10, 30, 40);
    public static final Vec3 SEAT_PLAYER = new Vec3(-10 + 3.5, 30 + 0.5, 40 + 0.6);
    public static final Vec3 SEAT_HALE = new Vec3(-10 + 3.5, 30 + 0.5, 40 + 4.4);

    // Viagem externa (só visual no cliente)
    public static final double RIDE_START_X = -60, RIDE_END_X = 40;

    // Acidente
    public static final double CRASH_X = 118;
    public static final Vec3 WAKE = new Vec3(113.5, GROUND, roadZ(113) - 3.5);
    public static final Vec3 TESSA = new Vec3(124.5, GROUND, roadZ(124) + 3.5);
    public static final Vec3 HALE_WRECK = new Vec3(128.5, GROUND, roadZ(128) - 2.5);
    public static final Vec3 INJURED = new Vec3(110.5, GROUND, roadZ(110) + 3.4);
    public static final BlockPos CHEST = BlockPos.containing(121, GROUND, roadZ(121) + 1); // na estrada, à vista

    // ---------------------------------------------------------------- traçado (0.6.2, doc 008 §3)
    /**
     * Versão da geometria do mundo. 6 = estrada em S da 0.6.0 (bloqueio a ~41 blocos do destroço);
     * 7 = estrada alongada (pistas a 25 e 50, bloqueio a 75–90, Tess 15–22 depois) e Havenfall nova.
     * O servidor decide pelo dado salvo do mundo (SceneBuilder) e avisa o cliente ("layout:N").
     */
    public static int VERSION = 9;
    /** Traçado dos mundos novos (0.8.0). Quem precisar saber "o mais recente" lê daqui. */
    public static final int LATEST = 9;
    /** Deslocamento da passagem e de tudo depois dela, por traçado. */
    private static double DP, DC;

    // Passagem do Rastejante (fenda entre rochas)
    public static double PASS_X, PASS_TRIGGER_X, PASS_EXIT_X;
    public static Vec3 FISSURE;
    /** Bloqueio: os dois da curva e o ponto de retorno depois de cair. */
    public static double BLOCK_X, BLOCKER_A_X, BLOCKER_B_X, BLOCK_RESPAWN_X;

    // Clareira e marco Aethari
    public static double CLEARING_X, CLEARING_CENTER_X;
    public static BlockPos NEEDLE;
    public static Vec3 TESS_CLEARING, BOSS_FISSURE;

    // Portões de Havenfall (fim do Capítulo Zero nesta versão)
    public static int HAVENFALL_X;

    static {
        use(LATEST);
    }

    /** Aplica o traçado do mundo (6 antigo, 7 novo). Idempotente. */
    public static void use(int version) {
        VERSION = version >= 9 ? 9 : version >= 8 ? 8 : version >= 7 ? 7 : 6;
        // 8 (0.6.4, doc 010 §4): ~230 blocos de trilha do destroço à clareira, com o tutorial em movimento
        // (bloqueio a ~165–200 do caminho, última fogueira e Tess depois). Mundos 6 e 7 continuam como estavam.
        DP = VERSION >= 8 ? 120 : VERSION >= 7 ? 34 : 0;
        DC = VERSION >= 8 ? 150 : VERSION >= 7 ? 17 : 0;
        PASS_X = 150 + DP;
        FISSURE = new Vec3(152.5 + DP, GROUND, roadZ(152 + DP) + 9.5);
        PASS_TRIGGER_X = 138 + DP;
        PASS_EXIT_X = 172 + DP;
        BLOCK_X = 158 + DP;
        BLOCKER_A_X = 165.5 + DP;
        BLOCKER_B_X = 169.5 + DP;
        BLOCK_RESPAWN_X = 150 + DP;
        CLEARING_X = 196 + DC;
        CLEARING_CENTER_X = 214 + DC;
        NEEDLE = new BlockPos((int) (226 + DC), GROUND - 1, (int) Math.round(roadZ(226 + DC)) - 4);
        TESS_CLEARING = new Vec3(204.5 + DC, GROUND, roadZ(204 + DC) + 4.5);
        BOSS_FISSURE = new Vec3(222.5 + DC, GROUND, roadZ(222 + DC) + 10.5);
        HAVENFALL_X = (int) (252 + DC);
        if (VERSION >= 9) {
            // 0.8.0 (doc 018): a luta saiu de cima da base da Agulha. O centro fica 24 blocos antes dela, com um disco
            // livre de 14; a Agulha marca o fundo, a entrada fica do lado oposto e a queda continua onde estava.
            CLEARING_CENTER_X = NEEDLE.getX() - 24;
            CLEARING_X = CLEARING_CENTER_X - 18;
            TESS_CLEARING = new Vec3(CLEARING_CENTER_X - 19.5, GROUND, roadZ(CLEARING_CENTER_X - 20) + 4.5);
            BOSS_FISSURE = new Vec3(CLEARING_CENTER_X + 13.5, GROUND, arenaZ() + 10.5);
        }
        MAX_X = VERSION >= 7 ? HAVENFALL_X + 8 : 260;
        PATH = null;
    }

    /** Distâncias de caminho dos gatilhos do prólogo, medidas pelo centro da pista a partir do destroço. */
    public static double cluePath() { return 25; }
    public static double fleePath() { return VERSION >= 8 ? 45 : VERSION >= 7 ? 50 : 30; }

    /** x da estrada para uma distância de caminho a partir do destroço (busca na tabela de pathLen). */
    public static double xAtPath(double p) {
        double lo = CRASH_X, hi = MAX_X;
        for (int i = 0; i < 40; i++) {
            double mid = (lo + hi) / 2;
            if (pathLen(mid) < p) lo = mid; else hi = mid;
        }
        return lo;
    }

    // ---------------------------------------------------------------- traçado 9 (0.8.0, doc 018)
    /** Trecho de estrada onde a carruagem espera durante a criação do personagem (a clareira já carrega à frente). */
    public static double stageX() { return NEEDLE.getX() - 82; }

    /** Disco central da arena sem obstáculos. */
    public static final int ARENA_FREE = 14;

    public static double arenaZ() { return Math.round(roadZ(CLEARING_CENTER_X)); }

    /** Coberturas (graus a partir do leste): entre a entrada (180), a Agulha (−22) e a fenda do chefe (38). */
    private static final double[] COVERS = {82, 136, 230, 290};

    /** Centro das quatro coberturas da arena, na borda do disco livre. */
    public static Vec3[] covers() {
        Vec3[] out = new Vec3[COVERS.length];
        for (int i = 0; i < out.length; i++) {
            double a = Math.toRadians(COVERS[i]);
            out[i] = new Vec3(CLEARING_CENTER_X + Math.cos(a) * (ARENA_FREE + 1), GROUND, arenaZ() + Math.sin(a) * (ARENA_FREE + 1));
        }
        return out;
    }

    /** Faixa montada na criação do mundo; o resto do vale cresce aos poucos ({@link Outland}). */
    public static int band() { return VERSION >= 9 ? 46 : MAX_Z; }

    public static final int OUTER_Z = 104, OUTER_MIN_X = -112;
    public static int outerMaxX() { return HAVENFALL_X + 172; }

    /** Alarga o vale em volta de Havenfall (a vila ocupa 72 blocos para cada lado). */
    private static double widen(double x) {
        double t = Mth.clamp((x - (HAVENFALL_X - 32)) / 22.0, 0, 1);
        return t * t * (3 - 2 * t);
    }

    /** Pé da escarpa do norte e beira do desfiladeiro do sul. */
    public static double cliffZ(double x) {
        return Mth.lerp(widen(x), -51 + 1.6 * Math.sin(x / 19.0) + 0.9 * Math.sin(x / 6.3 + 2), -75);
    }

    public static double gorgeZ(double x) {
        return Mth.lerp(widen(x), 52 + 2.4 * Math.sin(x / 21.0) + 1.2 * Math.sin(x / 7.7), 76);
    }

    public static final int RIVER_Y = GROUND - 11; // superfície da água

    /** Escarpa em patamares ao norte, rio encaixado e serra ao sul, morros nas pontas. Só fora da faixa da estrada. */
    private static int relief(int x, int z, int base) {
        double rough = 1.7 * Math.sin(x / 5.3 + z / 7.1) + 2.6 * Math.sin(x / 15.7 - z / 9.0);
        double up = 0;
        double n = cliffZ(x) - z, s = z - gorgeZ(x);
        if (n > 0) up = stair(n, 0, 2, 9) + stair(n, 9, 3, 11) + stair(n, 22, 4, 12) + stair(n, 36, 6, 7) + (n > 11 ? rough : 0);
        if (s > 0) {
            if (s <= 15) {
                double bank = Math.min(s, 15 - s) / 2.5;   // paredões curtos dos dois lados do leito
                return base - (int) Math.round(Mth.clamp(bank, 0, 1) * (base - (RIVER_Y - 2)));
            }
            up = Math.max(0, (s - 17) * 0.45) + stair(s, 27, 4, 12) + (s > 20 ? rough : 0);
        }
        double end = Math.max(OUTER_MIN_X + 14 - x, x - (outerMaxX() - 14));
        if (end > 0) up = Math.max(up, stair(end, 0, 3, 13) + stair(end, 7, 4, 14) + rough);
        return base + (int) Math.round(Math.max(0, up));
    }

    private static double stair(double d, double at, double run, double rise) {
        return Mth.clamp((d - at) / run, 0, 1) * rise;
    }

    /**
     * Trilha do Mirante: sai da estrada depois da passagem da terceira lição, sobe dez blocos pela mata do norte e
     * termina no patamar com vista para a Agulha. {@code TRAIL_LEDGES}: a volta desce em degraus de três blocos até a
     * fogueira; descer é seguro e subir por ali não dá, então não serve de entrada.
     */
    public static final double[][] TRAIL = {{242, -5}, {234, -15}, {228, -26}, {234, -36}, {246, -34}, {256, -39}, {264, -40}};
    private static final double[][] TRAIL_LEDGES = {{261, -31.5, GROUND + 6}, {257, -24, GROUND + 3}, {254, -16.5, GROUND}};
    /** Recuos planos à beira da trilha: a carroça abandonada e o acampamento frio. {x, z, raio} */
    private static final double[][] TRAIL_BAYS = {{231, -40, 4.2}, {250, -40, 3}};
    public static final int OVERLOOK_Y = GROUND + 9;
    private static final double TRAIL_LEN = trailLen(TRAIL.length - 1);

    private static double trailLen(int upTo) {
        double l = 0;
        for (int i = 1; i <= upTo; i++) l += Math.hypot(TRAIL[i][0] - TRAIL[i - 1][0], TRAIL[i][1] - TRAIL[i - 1][1]);
        return l;
    }

    /** {distância até o eixo da trilha, fração percorrida}. */
    public static double[] trail(double x, double z) {
        double best = 1e9, at = 0, acc = 0;
        for (int i = 1; i < TRAIL.length; i++) {
            double ax = TRAIL[i - 1][0], az = TRAIL[i - 1][1], dx = TRAIL[i][0] - ax, dz = TRAIL[i][1] - az, len = Math.hypot(dx, dz);
            double t = Mth.clamp(((x - ax) * dx + (z - az) * dz) / (len * len), 0, 1);
            double d = Math.hypot(ax + dx * t - x, az + dz * t - z);
            if (d < best) { best = d; at = acc + len * t; }
            acc += len;
        }
        return new double[] {best, at / TRAIL_LEN};
    }

    private static int overlook(int x, int z, int base) {
        if (VERSION < 9 || x < 215 || x > 282 || z > -4 || z < -46) return Integer.MIN_VALUE;
        double[] t = trail(x, z);
        double[] end = TRAIL[TRAIL.length - 1];
        double plat = Math.hypot(x - end[0], z - end[1]) - 4.6;
        double d = Math.min(t[0] - 2.3, plat);
        double h = plat <= 0 ? OVERLOOK_Y : climb(t[1]);
        for (double[] b : TRAIL_BAYS) {
            double e = Math.hypot(x - b[0], z - b[1]) - b[2];
            if (e < d) { d = e; h = climb(trail(b[0], b[1])[1]); }
        }
        if (d <= 0) return (int) Math.round(h);
        for (double[] l : TRAIL_LEDGES) if (Math.hypot(x - l[0], z - l[1]) <= 3.4) return (int) l[2];
        int skirt = (int) Math.round(h - Math.ceil(d) * 2.6);  // encosta de pedra: alta demais para subir
        for (double[] l : TRAIL_LEDGES) skirt = Math.max(skirt, (int) Math.round(l[2] - Math.ceil(Math.hypot(x - l[0], z - l[1]) - 3.4) * 2.6));
        return Math.max(base, skirt);
    }

    /** Altura do piso da trilha para a fração percorrida (dez blocos do começo ao patamar). */
    private static double climb(double k) {
        return GROUND - 1 + 10 * Mth.clamp((k - 0.06) / 0.84, 0, 1);
    }

    /** Mata aberta entre o mirante e a Agulha (a vista é o motivo de subir). */
    static boolean viewCorridor(int x, int z) {
        double[] end = TRAIL[TRAIL.length - 1];
        double dx = NEEDLE.getX() - end[0], dz = NEEDLE.getZ() - end[1];
        double t = Mth.clamp(((x - end[0]) * dx + (z - end[1]) * dz) / (dx * dx + dz * dz), 0, 1);
        return Math.hypot(end[0] + dx * t - x, end[1] + dz * t - z) < 9;
    }

    private Layout() {}

    /**
     * Comprimento real do caminho pela estrada em S, do destroço (CRASH_X) até x, em blocos (0.6.1, doc 006).
     * Tabela de 0,25 bloco calculada uma vez; fora do intervalo, cresce em linha reta.
     */
    public static double pathLen(double x) {
        if (PATH == null) {
            int n = (int) ((MAX_X - CRASH_X) / 0.25) + 2;
            double[] t = new double[n];
            for (int i = 1; i < n; i++) {
                double a = CRASH_X + (i - 1) * 0.25, b = a + 0.25;
                t[i] = t[i - 1] + Math.hypot(0.25, roadZ(b) - roadZ(a));
            }
            PATH = t;
        }
        if (x <= CRASH_X) return x - CRASH_X;
        double f = (x - CRASH_X) / 0.25;
        int i = (int) f;
        if (i >= PATH.length - 1) return PATH[PATH.length - 1] + (x - (CRASH_X + (PATH.length - 1) * 0.25));
        return PATH[i] + (PATH[i + 1] - PATH[i]) * (f - i);
    }

    private static double[] PATH;


    public static Vec3 road(double x, double y) {
        return new Vec3(x, y, roadZ(x));
    }
}
