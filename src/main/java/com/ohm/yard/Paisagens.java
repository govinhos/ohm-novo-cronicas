package com.ohm.yard;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * 0.10.46 (orientação 065): o lugar aberto de cada chefe. Quando a sala se abre ({@link SalaViva}), a parede desce a um resto de muro com o limite invisível por
 * cima, e em volta aparece o que existe ali: o adro do campanário, o açude seco com a barragem, a pedreira em degraus, a mata morta, o rio sob a ponte. Só forma
 * e matéria, por coluna; quem põe os blocos, em anel, é a sala. O chefe entra pelo lado {@code +x}: é lá que fica a peça que dá nome ao lugar.
 */
final class Paisagens {
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    private Paisagens() {}

    static boolean has(Arena.Terrain t) {
        return switch (t) { case CAMPANARIO, ACUDE, MINA, CLAREIRA, PONTE -> true; default -> false; };
    }

    /** Quantos blocos esta coluna está além do piso da luta. */
    private static int past(Arena.Terrain t, int dx, int dz) { return Math.max(Math.abs(dx) - t.hx, Math.abs(dz) - t.hz); }

    /** O que sobrou da parede: rente ao chão, com um toco mais alto a cada seis; daí para cima o limite não se vê. */
    static BlockState wall(Arena.Terrain t, int dx, int dz, int k, boolean door, Block stump, Block rubble) {
        int h = hash(dx, dz), top = door || t == Arena.Terrain.PONTE && Math.abs(dx) == t.hx + 1 && Math.abs(dz) < t.hz ? 0 : t == Arena.Terrain.PONTE ? 1 : (dx + dz) % 6 == 0 ? 2 + h % 4 : h % 3;
        return k > top ? Blocks.BARRIER.defaultBlockState() : ((dx + dz) % 6 == 0 ? stump : rubble).defaultBlockState();
    }

    /** Altura do que se ergue nesta coluna. */
    static int top(Arena.Terrain t, int dx, int dz) {
        int d = past(t, dx, dz), h = hash(dx, dz);
        switch (t) {
            case CAMPANARIO -> {
                if (tower(t, dx, dz)) return 10 + (dz + 4) * 9 / 8 + h % 3; // partida na diagonal
                int[] c = house(dx, dz);
                if (c == null || Math.max(Math.abs(c[0]) - t.hx, Math.abs(c[1]) - t.hz) < 8 || dx > 0 && Math.abs(dz) < 10) return 0;
                return c[2] + 4 - Math.abs(dz - c[1]); // duas águas, com a cumeeira no meio
            }
            case ACUDE -> {
                int w = wallOf(t, dx, dz);
                if (w >= 0) return Math.abs(dz) <= 2 ? 9 : w == 0 && dz % 3 == 0 ? 14 : 13;
                if (dx > t.hx + 3 && Math.abs(dz) < t.hz + 10) return 0;
                return d < 5 ? 0 : (int) Math.max(0, (d - 5) * 0.75 + Reinos.noise(dx, dz, 6, 4) * 4 - 1);
            }
            case MINA -> {
                if (crane(t, dx, dz) == 0) return 14;
                return d < 3 ? 0 : (int) ((d + Reinos.noise(dx, dz, 8, 6) * 2.5) / 4) * 3;
            }
            case CLAREIRA -> { return Math.max(tree(t, dx, dz)[1], d < 4 ? 0 : (int) (Reinos.noise(dx, dz, 7, 3) * 3.4 - 1)); }
            case PONTE -> {
                if (Math.abs(dx) >= t.hx + 9 && Math.abs(dx) <= t.hx + 11 && Math.abs(dz) >= t.hz - 1 && Math.abs(dz) <= t.hz + 1) return dx < 0 ? 12 : 7 + h % 4; // as torres do meio da ponte
                if (Math.abs(dz) == t.hz && deck(t, dx, dz)) return dx % 6 == 0 ? 3 : 1;
                int back = Math.abs(dz) - t.hz - 12;
                return back < 0 ? 0 : 6 + (Math.floorDiv(dx + 60, 5) * 7 + (dz > 0 ? 3 : 0)) % 5 + Math.min(back, 2);
            }
            default -> { return 0; }
        }
    }

    /** O chão de fora, no nível do piso. */
    static BlockState ground(Arena.Terrain t, int dx, int dz) {
        int h = hash(dx, dz);
        double blot = Reinos.noise(dx, dz, 5, 2);
        return (switch (t) {
            case CAMPANARIO -> blot > 0.6 ? Blocks.GRAVEL : h % 9 == 0 ? Blocks.CRACKED_STONE_BRICKS : h % 5 == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE;
            case ACUDE -> Math.abs(Reinos.noise(dx, dz, 4, 1) - 0.5) < 0.05 ? Blocks.SOUL_SOIL : blot > 0.6 ? Blocks.MUD : Blocks.PACKED_MUD;
            case MINA -> blot > 0.62 ? Blocks.GRAVEL : h % 7 == 0 ? Blocks.TUFF : Blocks.COBBLED_DEEPSLATE;
            case CLAREIRA -> h % 61 == 0 ? Blocks.SHROOMLIGHT : blot > 0.6 ? Blocks.PODZOL : h % 4 == 0 ? Blocks.COARSE_DIRT : Blocks.ROOTED_DIRT;
            default -> deck(t, dx, dz) ? h % 6 == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS : top(t, dx, dz) > 0 ? Blocks.STONE_BRICKS : Blocks.WATER;
        }).defaultBlockState();
    }

    /** O que há nesta coluna na altura {@code k}; ar onde é vão. O miolo das casas e da torre fica vazio: ninguém o vê. */
    static BlockState rise(Arena.Terrain t, int dx, int dz, int k) {
        int top = top(t, dx, dz), h = hash(dx * 3 + k, dz * 3 - k);
        if (k > top) return top == 0 && k == 1 && dx % 6 == 0 && dz % 6 == 0 ? Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 9) : AIR; // o bastante para o contorno se ler à noite
        return switch (t) {
            case CAMPANARIO -> {
                if (tower(t, dx, dz)) {
                    int x = dx - t.hx - 10;
                    boolean edge = Math.abs(x) == 4 || Math.abs(dz) == 4, arch = k >= 8 && k <= 13 && (Math.abs(x) <= 1 || Math.abs(dz) <= 1);
                    yield !edge || arch ? AIR : (k % 7 == 0 ? Blocks.CHISELED_STONE_BRICKS : h % 6 == 0 ? Blocks.CRACKED_STONE_BRICKS : h % 11 == 0 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState();
                }
                int[] c = house(dx, dz);
                if (k >= top - 1) yield Blocks.DEEPSLATE_TILES.defaultBlockState();
                boolean side = Math.abs(dx - c[0]) == 4 || Math.abs(dz - c[1]) == 3;
                yield !side ? AIR : ((Math.abs(dx - c[0]) + Math.abs(dz - c[1])) % 4 == 0 && k == 3 && h % 3 == 0 ? Blocks.SHROOMLIGHT : Math.abs(dx - c[0]) == 4 && Math.abs(dz - c[1]) == 3 ? Blocks.DARK_OAK_LOG : Blocks.WHITE_TERRACOTTA).defaultBlockState();
            }
            case ACUDE -> {
                if (wallOf(t, dx, dz) < 0) yield (k == top && h % 3 == 0 ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD).defaultBlockState();
                if (Math.abs(dz) <= 2) yield (k == top ? Blocks.WAXED_WEATHERED_CUT_COPPER : k % 3 == 0 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.STRIPPED_DARK_OAK_WOOD).defaultBlockState(); // a comporta grande
                yield (k == 13 ? Blocks.CHISELED_STONE_BRICKS : k < 8 + h % 3 ? h % 5 == 0 ? Blocks.DARK_PRISMARINE : Blocks.MOSSY_STONE_BRICKS : h % 7 == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState(); // a marca d'água diz até onde o açude já foi
            }
            case MINA -> {
                int g = crane(t, dx, dz);
                if (g == 0) yield Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
                yield (h % 23 == 0 ? Blocks.DEEPSLATE_COPPER_ORE : k % 3 == 0 ? k == top && h % 19 == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.TUFF : h % 5 == 0 ? Blocks.COBBLED_DEEPSLATE : Blocks.STONE).defaultBlockState();
            }
            case CLAREIRA -> {
                int[] q = tree(t, dx, dz);
                if (q[1] == 0) yield (h % 3 == 0 ? Blocks.COARSE_DIRT : Blocks.ROOTED_DIRT).defaultBlockState();
                boolean limb = q[0] == 0 || k <= 1 + (q[0] == 1 ? 1 : 0) && q[0] == 1 || k == q[1];
                yield limb ? (h % 4 == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.DARK_OAK_WOOD).defaultBlockState() : AIR;
            }
            default -> {
                int back = Math.abs(dz) - t.hz - 12, at = Math.floorMod(dx + 60, 5);
                if (back < 0) yield (Math.abs(dz) == t.hz && k == 3 && top == 3 ? Blocks.LANTERN : h % 6 == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState();
                yield (k >= top - 1 ? Blocks.DARK_OAK_PLANKS : back > 0 ? Blocks.STONE_BRICKS : at == 0 ? Blocks.DARK_OAK_LOG : k % 3 == 0 && at % 2 == 0 && h % 3 != 0 ? Blocks.SHROOMLIGHT : Blocks.GRAY_TERRACOTTA).defaultBlockState();
            }
        };
    }

    // ------------------------------------------------------------------ peças
    /** A torre do sino, partida, nove por nove, atrás de onde ele entra. */
    private static boolean tower(Arena.Terrain t, int dx, int dz) { return t == Arena.Terrain.CAMPANARIO && Math.abs(dx - t.hx - 10) <= 4 && Math.abs(dz) <= 4; }

    /** Casa que cobre esta coluna, {centro x, centro z, altura do beiral}, ou nulo: uma por quadra de doze, com quadras vazias por onde se vê longe. */
    private static int[] house(int dx, int dz) {
        int cx = Math.floorDiv(dx, 12) * 12 + 6, cz = Math.floorDiv(dz, 12) * 12 + 6, h = hash(cx, cz);
        return h % 4 == 0 || Math.abs(dx - cx) > 4 || Math.abs(dz - cz) > 3 ? null : new int[] {cx, cz, 4 + h / 7 % 4};
    }

    /** Barragem em arco no fundo do açude: 0 e 2, as faces; 1, o miolo; −1 fora dela. */
    private static int wallOf(Arena.Terrain t, int dx, int dz) {
        int x = dx - t.hx - 11 + dz * dz / 180;
        return x < 0 || x > 2 ? -1 : x;
    }

    /** Mastro que ficou de pé na pedreira: 0 nele, −1 fora. */
    private static int crane(Arena.Terrain t, int dx, int dz) { return dx == t.hx + 8 && dz == 9 ? 0 : -1; }

    /** {distância ao tronco mais próximo, altura desta coluna}: o tronco, as raízes em cruz e dois galhos curtos. */
    private static int[] tree(Arena.Terrain t, int dx, int dz) {
        int cx = Math.floorDiv(dx, 6), cz = Math.floorDiv(dz, 6);
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
            int h = hash(cx + i + 13, cz + j - 29), x = (cx + i) * 6 + h % 5, z = (cz + j) * 6 + (h >> 4) % 5, tall = 8 + (h >> 7) % 8, ox = Math.abs(dx - x), oz = Math.abs(dz - z);
            if (h % 4 == 0 || past(t, x, z) < 3 || ox + oz > 2 || ox == 1 && oz == 1) continue;
            if (ox + oz == 0) return new int[] {0, tall};
            boolean arm = (h >> 9 & 1) == 0 ? oz == 0 : ox == 0;
            if (ox + oz == 1) return new int[] {1, arm ? tall - 3 : 2};
            if (arm) return new int[] {2, tall - 2};
        }
        return new int[] {9, 0};
    }

    /** A ponte segue para os dois lados e acaba quebrada. */
    private static boolean deck(Arena.Terrain t, int dx, int dz) { return Math.abs(dz) <= t.hz && Math.abs(dx) - t.hx < 11 + hash(Math.abs(dz), dx > 0 ? 5 : 11) % 5; }

    private static int hash(int x, int z) { int h = x * 73428767 ^ z * 912931; h ^= h >>> 13; h *= 0x5bd1e995; return (h ^ h >>> 15) & 0x7fffffff; }
}
