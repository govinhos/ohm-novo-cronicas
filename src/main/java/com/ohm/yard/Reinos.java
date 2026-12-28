package com.ohm.yard;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * 0.10.45 (orientação 064): a arena inteira veste o elemento do chefe. Cada reino troca o piso, a borda, os espigões e o que há em volta: a parede desce até virar
 * um parapeito rasgado, o resto dela fica invisível e ainda segura, e atrás dela se abre um mar com montes. O fogo é uma caldeira com lava em volta.
 *
 * <p>A forma (rachaduras, espigões, montes) é sempre a mesma; só a matéria muda, então a troca mexe em poucos blocos. Junção mistura os dois reinos em manchas, e
 * {@link #ALL} dá um quadrante a cada um, na ordem das colunas. Outro chefe que queira o mesmo pede {@link SalaViva#wear}. Espelhado, só no desenho, em
 * {@code tools/vfx/previa/arena.js}.</p>
 */
final class Reinos {
    static final int FIRE = 0, ICE = 1, EARTH = 2, STORM = 3, ALL = 8;
    /** Quanto o reino passa da parede, em blocos, e a altura do monte mais alto. */
    static final int WIDE = 15, PEAK = 20;
    private static final int[][] PAIR = {{FIRE, ICE}, {EARTH, FIRE}, {ICE, STORM}, {STORM, EARTH}};

    /**
     * @param base worn chip, piso: o comum, as manchas e os cacos; @param vein rachadura acesa; @param rim parapeito; @param rib espigões da borda
     * @param sea e crust, o que há em volta: a rachadura do mar e a crosta; @param mount monte; @param seam veio do monte; @param tall altura dos montes
     */
    private record Realm(Block base, Block worn, Block chip, Block vein, Block rim, Block rib, Block sea, Block crust, Block mount, Block seam, double tall) {}
    private static final Realm[] OF = {
            new Realm(Blocks.BLACKSTONE, Blocks.SMOOTH_BASALT, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, Blocks.MAGMA_BLOCK, Blocks.BLACKSTONE, Blocks.BASALT, Blocks.LAVA, Blocks.MAGMA_BLOCK, Blocks.BLACKSTONE, Blocks.MAGMA_BLOCK, 1),
            new Realm(Blocks.POLISHED_DEEPSLATE, Blocks.SNOW_BLOCK, Blocks.CALCITE, Blocks.SEA_LANTERN, Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.BLUE_ICE, Blocks.SNOW_BLOCK, Blocks.PACKED_ICE, Blocks.BLUE_ICE, 0.95),
            new Realm(Blocks.PACKED_MUD, Blocks.COARSE_DIRT, Blocks.MUD_BRICKS, Blocks.OCHRE_FROGLIGHT, Blocks.PACKED_MUD, Blocks.DRIPSTONE_BLOCK, Blocks.MUD, Blocks.COARSE_DIRT, Blocks.DRIPSTONE_BLOCK, Blocks.BROWN_TERRACOTTA, 0.8),
            new Realm(Blocks.DEEPSLATE_TILES, Blocks.OBSIDIAN, Blocks.CRACKED_DEEPSLATE_TILES, Blocks.PEARLESCENT_FROGLIGHT, Blocks.CRYING_OBSIDIAN, Blocks.AMETHYST_BLOCK, Blocks.AMETHYST_BLOCK, Blocks.OBSIDIAN, Blocks.OBSIDIAN, Blocks.AMETHYST_BLOCK, 1.2)};

    private Reinos() {}

    /** Que reino manda nesta coluna. */
    private static Realm at(int robe, int dx, int dz) {
        if (robe < 4) return OF[robe];
        if (robe >= ALL) return OF[dz > 0 ? dx < 0 ? FIRE : STORM : dx < 0 ? ICE : EARTH];
        return OF[PAIR[robe - 4][noise(dx, dz, 9, 5) < 0.5 ? 0 : 1]];
    }

    static BlockState floor(int robe, int dx, int dz) {
        Realm n = at(robe, dx, dz);
        if (crack(dx, dz, n.vein == Blocks.MAGMA_BLOCK ? 0.035 : 0.02)) return n.vein.defaultBlockState();
        double blot = noise(dx, dz, 5, 2);
        return (blot > 0.62 ? n.worn : hash(dx, dz) % 13 == 0 ? n.chip : n.base).defaultBlockState();
    }

    /** A parede: um parapeito baixo e rasgado, com um espigão a cada seis; o que falta é invisível. */
    static BlockState wall(int robe, int dx, int dz, int k, boolean door) {
        Realm n = at(robe, dx, dz);
        boolean rib = (dx + dz) % 6 == 0;
        int top = door ? 0 : rib ? 4 + hash(dx, dz) % 5 : hash(dx, dz) % 3;
        if (k <= top) return (rib ? k == top && n.vein == Blocks.MAGMA_BLOCK ? Blocks.NETHERRACK : n.rib : n.rim).defaultBlockState();
        return (k == top + 1 && rib && n.vein == Blocks.MAGMA_BLOCK ? Blocks.FIRE : Blocks.BARRIER).defaultBlockState();
    }

    /** O mar em volta, no nível do piso. */
    static BlockState sea(int robe, int dx, int dz) {
        Realm n = at(robe, dx, dz);
        return (mount(dx, dz) * n.tall >= 1 ? n.mount : crack(dx, dz, n.sea == Blocks.LAVA ? 0.2 : 0.09) ? n.sea : n.crust == Blocks.MAGMA_BLOCK && hash(dx, dz) % 3 != 0 ? Blocks.BLACKSTONE : n.crust).defaultBlockState();
    }

    /** O que se ergue do mar, na altura {@code k}. */
    static BlockState rise(int robe, int dx, int dz, int k) {
        Realm n = at(robe, dx, dz);
        int top = (int) (mount(dx, dz) * n.tall);
        if (n.sea != Blocks.LAVA && top <= 0 && k == 1 && dx % 6 == 0 && dz % 6 == 0) return Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 11); // sem lava, os montes ainda se leem
        if (k > top) return (n.sea == Blocks.LAVA && k == top + 1 && top > 0 && hash(dx, dz) % 9 == 0 ? Blocks.FIRE : Blocks.AIR).defaultBlockState();
        if (n.sea == Blocks.LAVA && k == top && hash(dx, dz) % 9 == 0) return Blocks.NETHERRACK.defaultBlockState(); // a chama precisa de quem a sustente
        return (noise(dx * 2 + k, dz * 2 - k, 5, 9) > 0.7 || k == top && hash(dx, dz) % 5 == 0 ? n.seam : n.mount).defaultBlockState();
    }

    /** Altura do monte nesta coluna, em blocos: cones em malha de dez, mais altos quanto mais longe da arena. */
    static double mount(int dx, int dz) {
        int cx = Math.floorDiv(dx, 10), cz = Math.floorDiv(dz, 10);
        double best = 0;
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
            int h = hash(cx + i + 71, cz + j - 37);
            if (h % 5 == 0) continue; // uma falha em cinco: por ali se vê o mar até o fim
            double x = (cx + i) * 10 + 2 + h % 7, z = (cz + j) * 10 + 2 + (h >> 4) % 7, far = Math.max(Math.abs(x), Math.abs(z)), r = 2.6 + (h >> 8) % 100 / 45.0;
            if (far < 25) continue; // nada encosta no parapeito
            best = Math.max(best, (6 + (far - 25) * 0.8 + (h >> 12) % 5) * (1 - Math.hypot(dx - x, dz - z) / r) + hash(dx, dz) % 3 - 1);
        }
        return Math.min(PEAK, best);
    }

    private static boolean crack(int dx, int dz, double half) { return Math.abs(noise(dx, dz, 7, 1) * 0.7 + noise(dx, dz, 3, 3) * 0.3 - 0.5) < half; }

    /** Mancha suave, de 0 a 1. */
    static double noise(int x, int z, int cell, int seed) {
        int ax = Math.floorDiv(x, cell), az = Math.floorDiv(z, cell);
        double u = smooth(Math.floorMod(x, cell) / (double) cell), v = smooth(Math.floorMod(z, cell) / (double) cell);
        double a = grain(ax, az, seed), b = grain(ax + 1, az, seed), c = grain(ax, az + 1, seed), d = grain(ax + 1, az + 1, seed);
        return (a + (b - a) * u) * (1 - v) + (c + (d - c) * u) * v;
    }
    private static double grain(int x, int z, int seed) { return hash(x + seed * 131, z - seed * 57) % 1024 / 1023.0; }
    private static double smooth(double k) { return k * k * (3 - 2 * k); }
    private static int hash(int x, int z) { int h = x * 73428767 ^ z * 912931; h ^= h >>> 13; h *= 0x5bd1e995; return (h ^ h >>> 15) & 0x7fffffff; }
}
