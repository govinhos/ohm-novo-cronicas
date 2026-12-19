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

    public static final int MIN_X = -96, MAX_X = 260, MIN_Z = -72, MAX_Z = 72;

    /**
     * Linha central da estrada. 0.6.0: percurso em S largo (duas curvas longas entre a partida e o acidente,
     * com retas curtas para contemplar e se preparar), mais uma ondulação miúda de estrada de terra.
     */
    public static double roadZ(double x) {
        return 15 * Math.sin((x + 60) / 50.0) + 2.2 * Math.sin(x / 13.0 + 1.3);
    }

    /** Altura do terreno (ondulação suave; a estrada fica nivelada). */
    public static int terrain(int x, int z) {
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

    // Passagem do Rastejante (fenda entre rochas)
    public static final double PASS_X = 150;
    public static final Vec3 FISSURE = new Vec3(152.5, GROUND, roadZ(152) + 9.5);
    public static final double PASS_TRIGGER_X = 138, PASS_EXIT_X = 172;

    // Clareira e marco Aethari
    public static final double CLEARING_X = 196;
    public static final BlockPos NEEDLE = new BlockPos(226, GROUND - 1, (int) Math.round(roadZ(226)) - 4);
    public static final Vec3 TESS_CLEARING = new Vec3(204.5, GROUND, roadZ(204) + 4.5);
    public static final Vec3 BOSS_FISSURE = new Vec3(222.5, GROUND, roadZ(222) + 10.5);

    // Portões de Havenfall (fim do Capítulo Zero nesta versão)
    public static final int HAVENFALL_X = 252;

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

    /** Distâncias de caminho dos gatilhos do prólogo (medidas a partir do destroço). */
    public static final double CLUE_PATH = 25, FLEE_PATH = 30;

    public static Vec3 road(double x, double y) {
        return new Vec3(x, y, roadZ(x));
    }
}
