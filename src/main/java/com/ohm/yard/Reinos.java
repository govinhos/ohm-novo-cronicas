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

    /** 0.10.50: o que o lugar era antes dele: campo aberto, com um caminho antigo do meio até cada monólito. */
    static final int FIELD = 9;

    private Reinos() {}

    private static BlockState field(int dx, int dz) {
        int h = hash(dx, dz), far = Math.max(Math.abs(dx), Math.abs(dz));
        double r = Math.hypot(dx, dz), blot = noise(dx, dz, 6, 2);
        boolean way = Math.abs(Math.abs(dx) - Math.abs(dz)) <= 1 && far < 13;
        if (r < 4.5) return (r > 3.4 ? h % 4 == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.MOSSY_STONE_BRICKS : h % 3 == 0 ? Blocks.CRACKED_STONE_BRICKS : h % 5 == 0 ? Blocks.MOSS_BLOCK : Blocks.STONE_BRICKS).defaultBlockState();
        if (way && h % 5 != 0) return (h % 3 == 0 ? Blocks.MOSSY_COBBLESTONE : h % 3 == 1 ? Blocks.COARSE_DIRT : Blocks.GRAVEL).defaultBlockState();
        return (blot > 0.7 ? Blocks.MOSS_BLOCK : blot < 0.24 ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK).defaultBlockState();
    }

    /** Capim e flor sobre o campo, ou nulo. */
    static BlockState tuft(int dx, int dz) {
        if (!field(dx, dz).is(Blocks.GRASS_BLOCK)) return null;
        int h = hash(dx * 5 + 3, dz * 7 - 1) % 23;
        return h < 6 ? Blocks.SHORT_GRASS.defaultBlockState() : h == 6 ? Blocks.FERN.defaultBlockState() : h == 7 ? Blocks.OXEYE_DAISY.defaultBlockState() : h == 8 ? Blocks.CORNFLOWER.defaultBlockState() : null;
    }

    private static int past(int dx, int dz) { return Math.max(Math.abs(dx), Math.abs(dz)) - 21; }
    /** Colinas baixas, que sobem para longe. */
    private static int hill(int dx, int dz) { int d = past(dx, dz); return d < 3 ? 0 : (int) Math.max(0, (d - 2) * 0.55 * noise(dx, dz, 9, 4) + noise(dx, dz, 5, 6) * 2 - 1); }

    /** {pé da árvore, altura do tronco, distância em x e em z}, ou nulo: uma por quadra de nove, com quadras vazias. */
    private static int[] oak(int dx, int dz) {
        int cx = Math.floorDiv(dx, 9), cz = Math.floorDiv(dz, 9), h = hash(cx + 5, cz - 11), x = cx * 9 + 3 + h % 3, z = cz * 9 + 3 + (h >> 3) % 3;
        return h % 5 < 2 || past(x, z) < 5 ? null : new int[] {hill(x, z), 4 + (h >> 6) % 3, dx - x, dz - z};
    }

    /** O mais alto que esta coluna chega no campo. */
    static int wild(int dx, int dz) { int[] o = oak(dx, dz); return o == null ? hill(dx, dz) + 1 : Math.max(hill(dx, dz) + 1, o[0] + o[1] + 3); }

    private static BlockState wood(int dx, int dz, int k) {
        int g = hill(dx, dz);
        if (k <= g) return (k == g ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState();
        int[] o = oak(dx, dz);
        if (o != null) {
            int up = k - o[0], leaf = up - o[1];
            if (o[2] == 0 && o[3] == 0 && up <= o[1]) return Blocks.OAK_LOG.defaultBlockState();
            if (o[2] * o[2] + o[3] * o[3] + leaf * leaf * 1.3 <= 6.6 + hash(dx + k, dz) % 3 * 0.5 && leaf >= -2) return Blocks.OAK_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
        }
        if (k == g + 1 && g == 0 && dx % 6 == 0 && dz % 6 == 0) return Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 12);
        BlockState t = k == g + 1 ? tuft(dx, dz) : null;
        return t == null ? Blocks.AIR.defaultBlockState() : t;
    }

    /** Que reino manda nesta coluna. */
    private static Realm at(int robe, int dx, int dz) {
        if (robe < 4) return OF[robe];
        if (robe >= ALL) return OF[dz > 0 ? dx < 0 ? FIRE : STORM : dx < 0 ? ICE : EARTH];
        return OF[PAIR[robe - 4][noise(dx, dz, 9, 5) < 0.5 ? 0 : 1]];
    }

    static BlockState floor(int robe, int dx, int dz) {
        if (robe == FIELD) return field(dx, dz);
        Realm n = at(robe, dx, dz);
        if (crack(dx, dz, n.vein == Blocks.MAGMA_BLOCK ? 0.035 : 0.02)) return n.vein.defaultBlockState();
        double blot = noise(dx, dz, 5, 2);
        return (blot > 0.62 ? n.worn : hash(dx, dz) % 13 == 0 ? n.chip : n.base).defaultBlockState();
    }

    /** A parede: um parapeito baixo e rasgado, com um espigão a cada seis; o que falta é invisível. */
    static BlockState wall(int robe, int dx, int dz, int k, boolean door) {
        if (robe == FIELD) return (!door && (dx + dz) % 7 == 0 && k <= 1 + hash(dx, dz) % 2 ? Blocks.MOSSY_COBBLESTONE : Blocks.BARRIER).defaultBlockState(); // marcos velhos onde o limite passa
        Realm n = at(robe, dx, dz);
        boolean rib = (dx + dz) % 6 == 0;
        int top = door ? 0 : rib ? 4 + hash(dx, dz) % 5 : hash(dx, dz) % 3;
        if (k <= top) return (rib ? k == top && n.vein == Blocks.MAGMA_BLOCK ? Blocks.NETHERRACK : n.rib : n.rim).defaultBlockState();
        return (k == top + 1 && rib && n.vein == Blocks.MAGMA_BLOCK ? Blocks.FIRE : Blocks.BARRIER).defaultBlockState();
    }

    /** O mar em volta, no nível do piso. */
    static BlockState sea(int robe, int dx, int dz) {
        if (robe == FIELD) return hill(dx, dz) > 0 ? Blocks.DIRT.defaultBlockState() : field(dx, dz);
        Realm n = at(robe, dx, dz);
        if (n.sea == Blocks.LAVA && past(dx, dz) <= 4 && mount(dx, dz) * n.tall < 1) return (hash(dx, dz) % 11 == 0 ? Blocks.MAGMA_BLOCK : Blocks.LAVA).defaultBlockState(); // 0.10.50: um fosso de lava fecha a arena
        return (mount(dx, dz) * n.tall >= 1 ? n.mount : crack(dx, dz, n.sea == Blocks.LAVA ? 0.36 : 0.09) ? n.sea : n.crust == Blocks.MAGMA_BLOCK && hash(dx, dz) % 3 != 0 ? Blocks.BLACKSTONE : n.crust).defaultBlockState();
    }

    /** O que se ergue do mar, na altura {@code k}. */
    static BlockState rise(int robe, int dx, int dz, int k) {
        if (robe == FIELD) return wood(dx, dz, k);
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
