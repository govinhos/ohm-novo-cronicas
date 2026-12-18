package com.ohm.campaign;

import com.ohm.entity.Morador;
import com.ohm.registry.OhmBlocks;
import com.ohm.registry.OhmEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.chunk.status.ChunkStatus;

import java.util.Random;

/**
 * Havenfall por dentro (doc 28: "base de pedra clara, madeira escura e telhados austeros,
 * lanternas âmbar, detalhes institucionais azul/dourado; rua comercial, praça/guilda, forja,
 * botica, templo, pátio de treino"). A cidade fica atrás da muralha do fim da estrada:
 *
 * <pre>
 *   x 252 muralha/portão ─ rua comercial ─ praça (fonte) ─ rua ─ Templo das Estrelas (x ~330)
 *                         casas dos dois lados   Guilda ao norte, forja ao sul   pátio de treino a sudoeste
 * </pre>
 *
 * Posições exatas são PROPOSTA (o doc 28 não fixa posições). Tudo com blocos do jogo e
 * iluminação vanilla, sem shaders; vida vem de moradores, fumaça de chaminés e animais.
 */
public final class HavenfallBuilder {
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    public static final int X0 = Layout.HAVENFALL_X, XE = 342, HALF = 34;
    public static final int PLAZA_X = 300, TEMPLE_X = 322;

    private final ServerLevel level;
    private final BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
    private final Random rng = new Random(0x4A7E_FA11L);
    private final int cz, g;
    int placed;

    HavenfallBuilder(ServerLevel level) {
        this.level = level;
        this.cz = cz();
        this.g = Layout.GROUND - 1;
    }

    public static int cz() {
        return (int) Math.round(Layout.roadZ(Layout.HAVENFALL_X));
    }

    // ------------------------------------------------------------------ util
    private void set(int x, int y, int z, BlockState s) {
        level.setBlock(m.set(x, y, z), s, FLAGS);
        placed++;
    }

    private void set(int x, int y, int z, Block b) {
        set(x, y, z, b.defaultBlockState());
    }

    private void box(int x1, int y1, int z1, int x2, int y2, int z2, BlockState s) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) set(x, y, z, s);
    }

    private static BlockState stair(Block b, Direction facing, boolean top) {
        return b.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing)
                .setValue(BlockStateProperties.HALF, top ? Half.TOP : Half.BOTTOM).setValue(BlockStateProperties.STAIRS_SHAPE, StairsShape.STRAIGHT);
    }

    private static BlockState facing(Block b, Direction d) {
        return b.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, d);
    }

    private void door(int x, int y, int z, Direction d) {
        BlockState low = Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, d)
                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
        set(x, y, z, low);
        set(x, y + 1, z, low.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
    }

    private BlockState light(int lvl) {
        return Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, lvl);
    }

    /** Cerca com as ligações já marcadas (o construtor não atualiza vizinhos). */
    private void fenceLine(int x1, int z1, int x2, int z2, int y) {
        int dx = Integer.signum(x2 - x1), dz = Integer.signum(z2 - z1);
        int n = Math.max(Math.abs(x2 - x1), Math.abs(z2 - z1));
        for (int i = 0; i <= n; i++) {
            BlockState f = Blocks.DARK_OAK_FENCE.defaultBlockState();
            if (dx != 0) f = f.setValue(BlockStateProperties.EAST, i < n).setValue(BlockStateProperties.WEST, i > 0);
            if (dz != 0) f = f.setValue(BlockStateProperties.SOUTH, i < n).setValue(BlockStateProperties.NORTH, i > 0);
            if (dx < 0 || dz < 0) {
                f = f.setValue(BlockStateProperties.EAST, dx < 0 && i > 0).setValue(BlockStateProperties.WEST, dx < 0 && i < n)
                        .setValue(BlockStateProperties.SOUTH, dz < 0 && i > 0).setValue(BlockStateProperties.NORTH, dz < 0 && i < n);
            }
            set(x1 + dx * i, y, z1 + dz * i, f);
        }
    }

    // ------------------------------------------------------------------ montagem
    void build() {
        for (int cx = (X0 - 2) >> 4; cx <= (XE + 2) >> 4; cx++)
            for (int c2 = (cz - HALF - 6) >> 4; c2 <= (cz + HALF + 6) >> 4; c2++) level.getChunk(cx, c2, ChunkStatus.FULL, true);
        ground();
        outskirts();
        walls();
        street();
        plaza();
        houses();
        guild();
        forge();
        temple();
        yard();
        gardens();
        lamps();
        people();
    }

    private void ground() {
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        for (int x = X0 + 2; x <= XE; x++) {
            for (int z = cz - HALF; z <= cz + HALF; z++) {
                box(x, g + 1, z, x, g + 30, z, Blocks.AIR.defaultBlockState());
                for (int y = Layout.GROUND - 5; y < g; y++) set(x, y, z, Blocks.DIRT);
                double n = Math.sin(x * 0.31 + z * 0.17) + Math.sin(z * 0.23 - x * 0.11);
                set(x, g, z, n > 1.3 ? Blocks.COARSE_DIRT.defaultBlockState() : n < -1.5 ? Blocks.MOSS_BLOCK.defaultBlockState() : grass);
            }
        }
    }

    /** Campos e mata fora da muralha (o que a câmera vê do alto das torres). */
    private void outskirts() {
        int zMin = Math.max(Layout.MIN_Z, cz - HALF - 22), zMax = Math.min(Layout.MAX_Z, cz + HALF + 22);
        for (int x = X0 + 2; x <= XE + 18; x++) {
            for (int z = zMin; z <= zMax; z++) {
                boolean inside = x <= XE && Math.abs(z - cz) <= HALF;
                if (inside || x <= Layout.MAX_X && Math.abs(z - cz) <= 22) continue;
                if (x <= Layout.MAX_X) continue; // a mata original já cobre até MAX_X
                for (int y = Layout.GROUND - 5; y < g; y++) set(x, y, z, Blocks.DIRT);
                set(x, g, z, Blocks.GRASS_BLOCK);
            }
        }
        for (int i = 0; i < 70; i++) {
            int x = Layout.MAX_X + 2 + rng.nextInt(XE + 16 - Layout.MAX_X);
            int z = zMin + 2 + rng.nextInt(zMax - zMin - 4);
            if (x <= XE + 3 && Math.abs(z - cz) <= HALF + 3) continue;
            tree(x, z);
        }
    }

    private BlockState wallStone() {
        int r = rng.nextInt(12);
        return r == 0 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : r == 1 ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                : Blocks.STONE_BRICKS.defaultBlockState();
    }

    private void walls() {
        // Prolonga a muralha da frente até as laterais e fecha o perímetro.
        for (int z = cz - HALF; z <= cz + HALF; z++) {
            if (Math.abs(z - cz) <= 20) continue;
            for (int x = X0; x <= X0 + 1; x++) {
                for (int y = 1; y <= 9; y++) set(x, g + y, z, y <= 2 ? Blocks.DEEPSLATE_BRICKS.defaultBlockState() : wallStone());
                if (z % 2 == 0) set(x, g + 10, z, Blocks.STONE_BRICKS);
            }
        }
        for (int x = X0; x <= XE; x++) {
            for (int side = -1; side <= 1; side += 2) {
                int z = cz + side * HALF;
                for (int y = 1; y <= 9; y++) set(x, g + y, z, y <= 2 ? Blocks.DEEPSLATE_BRICKS.defaultBlockState() : wallStone());
                if (x % 2 == 0) set(x, g + 10, z, Blocks.STONE_BRICKS);
                // Passarela de madeira por dentro, com lanternas.
                set(x, g + 8, z - side, Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,
                        net.minecraft.world.level.block.state.properties.SlabType.TOP));
                if (x % 10 == 0) set(x, g + 9, z - side, Blocks.LANTERN);
            }
        }
        for (int z = cz - HALF; z <= cz + HALF; z++) {
            for (int y = 1; y <= 9; y++) set(XE, g + y, z, y <= 2 ? Blocks.DEEPSLATE_BRICKS.defaultBlockState() : wallStone());
            if (z % 2 == 0) set(XE, g + 10, z, Blocks.STONE_BRICKS);
        }
        // Torres nos cantos.
        int[][] corners = {{X0 + 1, cz - HALF}, {X0 + 1, cz + HALF}, {XE, cz - HALF}, {XE, cz + HALF}};
        for (int[] c : corners) tower(c[0], c[1], 16);
    }

    private void tower(int tx, int tz, int h) {
        for (int x = tx - 2; x <= tx + 2; x++) {
            for (int z = tz - 2; z <= tz + 2; z++) {
                boolean edge = Math.abs(x - tx) == 2 || Math.abs(z - tz) == 2;
                for (int y = 1; y <= h; y++) set(x, g + y, z, edge || y == h ? (y <= 2 ? Blocks.DEEPSLATE_BRICKS.defaultBlockState() : wallStone())
                        : Blocks.AIR.defaultBlockState());
                if (edge && (x + z) % 2 == 0) set(x, g + h + 1, z, Blocks.STONE_BRICKS);
            }
        }
        // Telhado pontudo de ardósia.
        for (int k = 0; k < 3; k++) {
            for (int x = tx - 2 + k; x <= tx + 2 - k; x++)
                for (int z = tz - 2 + k; z <= tz + 2 - k; z++) set(x, g + h + 2 + k, z, Blocks.DEEPSLATE_TILES);
        }
        set(tx, g + h + 5, tz, Blocks.LIGHTNING_ROD);
        set(tx, g + h - 2, tz - 3, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, false));
        set(tx, g + h + 1, tz, Blocks.LANTERN);
    }

    private void street() {
        // Rua comercial: pedra clara e escura alternadas, meio-fio de tijolo de pedra.
        for (int x = X0 + 2; x <= TEMPLE_X - 1; x++) {
            for (int z = cz - 3; z <= cz + 3; z++) {
                int r = rng.nextInt(10);
                BlockState s = Math.abs(z - cz) == 3 ? Blocks.STONE_BRICKS.defaultBlockState()
                        : r < 4 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : r < 7 ? OhmBlocks.WORN_COBBLE.get().defaultBlockState()
                        : r < 9 ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
                set(x, g, z, s);
            }
        }
        // Rua transversal pela praça e vielas.
        for (int z = cz - HALF + 1; z <= cz + HALF - 1; z++)
            for (int x = PLAZA_X - 2; x <= PLAZA_X + 2; x++) set(x, g, z, rng.nextInt(3) == 0 ? Blocks.STONE_BRICKS.defaultBlockState()
                    : Blocks.POLISHED_ANDESITE.defaultBlockState());
        for (int x = X0 + 2; x <= TEMPLE_X; x++) {
            for (int side = -1; side <= 1; side += 2) {
                int z = cz + side * 16;
                set(x, g, z, Blocks.DIRT_PATH);
                set(x, g, z + side, Blocks.DIRT_PATH);
            }
        }
    }

    private void plaza() {
        int r = 11;
        for (int x = PLAZA_X - r; x <= PLAZA_X + r; x++) {
            for (int z = cz - r; z <= cz + r; z++) {
                double d = Math.hypot(x - PLAZA_X, z - cz);
                if (d > r + 0.4) continue;
                boolean ring = (int) d % 4 == 0;
                set(x, g, z, ring ? Blocks.STONE_BRICKS.defaultBlockState() : rng.nextInt(5) == 0 ? Blocks.CALCITE.defaultBlockState()
                        : Blocks.POLISHED_ANDESITE.defaultBlockState());
            }
        }
        // Fonte: bacia redonda com água e um pilar de pedra clara com a Lanterna-Estrela.
        for (int x = PLAZA_X - 4; x <= PLAZA_X + 4; x++) {
            for (int z = cz - 4; z <= cz + 4; z++) {
                double d = Math.hypot(x - PLAZA_X, z - cz);
                if (d > 4.4) continue;
                if (d > 3.4) set(x, g + 1, z, Blocks.STONE_BRICKS);
                else {
                    set(x, g, z, Blocks.STONE_BRICKS);
                    set(x, g + 1, z, Blocks.WATER);
                }
            }
        }
        box(PLAZA_X, g + 1, cz, PLAZA_X, g + 5, cz, Blocks.CALCITE.defaultBlockState());
        set(PLAZA_X, g + 6, cz, Blocks.CHISELED_STONE_BRICKS);
        set(PLAZA_X, g + 7, cz, Blocks.LANTERN);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            set(PLAZA_X + d.getStepX(), g + 5, cz + d.getStepZ(), facing(Blocks.SOUL_WALL_TORCH, d));
        }
        // Bancos ao redor.
        for (Direction d : Direction.Plane.HORIZONTAL) {
            for (int k = -2; k <= 2; k++) {
                int x = PLAZA_X + d.getStepX() * 7 + (d.getStepZ() != 0 ? k : 0);
                int z = cz + d.getStepZ() * 7 + (d.getStepX() != 0 ? k : 0);
                if (Math.abs(x - PLAZA_X) <= 2 && Math.abs(z - cz) <= 2) continue;
                if (d.getStepX() != 0 && Math.abs(z - cz) <= 3) continue; // a rua passa
                if (d.getStepZ() != 0 && Math.abs(x - PLAZA_X) <= 2) continue;
                set(x, g + 1, z, stair(Blocks.DARK_OAK_STAIRS, d, false));
            }
        }
        // Barracas do mercado nos quatro cantos da praça.
        int[][] stalls = {{PLAZA_X - 7, cz - 7}, {PLAZA_X + 7, cz - 7}, {PLAZA_X - 7, cz + 7}, {PLAZA_X + 7, cz + 7}};
        Block[] canopy = {Blocks.BLUE_WOOL, Blocks.YELLOW_WOOL, Blocks.RED_WOOL, Blocks.LIGHT_BLUE_WOOL};
        for (int i = 0; i < 4; i++) stall(stalls[i][0], stalls[i][1], canopy[i]);
    }

    private void stall(int sx, int sz, Block canopy) {
        for (int dx = -1; dx <= 1; dx += 2)
            for (int dz = -1; dz <= 1; dz += 2) box(sx + dx, g + 1, sz + dz, sx + dx, g + 3, sz + dz, Blocks.DARK_OAK_FENCE.defaultBlockState());
        for (int x = sx - 1; x <= sx + 1; x++)
            for (int z = sz - 1; z <= sz + 1; z++) set(x, g + 4, z, canopy);
        set(sx, g + 1, sz, Blocks.BARREL);
        set(sx + 1, g + 1, sz, Blocks.COMPOSTER);
        set(sx - 1, g + 1, sz, Blocks.SMITHING_TABLE);
        set(sx, g + 3, sz, light(12));
    }

    // ------------------------------------------------------------------ casas
    private void houses() {
        int[] xs = {256, 266, 276, 312};
        for (int x0 : xs) {
            house(x0, cz - 6, 8, 8, -1);   // lado norte, porta para o sul
            house(x0, cz + 6, 8, 8, 1);    // lado sul, porta para o norte
        }
        // Segunda fileira, além das vielas.
        int[] xs2 = {258, 270, 310};
        for (int x0 : xs2) {
            house(x0, cz - 19, 9, 7, -1);
            house(x0, cz + 19, 9, 7, 1);
        }
    }

    /**
     * Casa de pedra clara e madeira escura. {@code side} -1 = ao norte da rua (cresce para -z),
     * +1 = ao sul (cresce para +z). Frente na linha zFront, voltada para a rua.
     */
    private void house(int x0, int zFront, int w, int d, int side) {
        int floors = 2 + (rng.nextInt(3) == 0 ? 1 : 0);
        int wallH = floors * 4;
        int x1 = x0 + w - 1;
        int zBack = zFront + side * (d - 1);
        int zMin = Math.min(zFront, zBack), zMax = Math.max(zFront, zBack);
        BlockState base = Blocks.STONE_BRICKS.defaultBlockState(), plaster = Blocks.CALCITE.defaultBlockState(),
                beam = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), floor = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        for (int x = x0; x <= x1; x++) {
            for (int z = zMin; z <= zMax; z++) {
                boolean edge = x == x0 || x == x1 || z == zMin || z == zMax;
                boolean corner = (x == x0 || x == x1) && (z == zMin || z == zMax);
                set(x, g, z, floor);
                for (int y = 1; y <= wallH; y++) {
                    if (!edge) {
                        set(x, g + y, z, y % 4 == 0 ? floor : Blocks.AIR.defaultBlockState());
                        continue;
                    }
                    BlockState s;
                    if (y <= 2) s = base;
                    else if (corner || y % 4 == 0) s = beam;
                    else s = plaster;
                    // Janelas acesas: duas por andar em cada face longa.
                    boolean longFace = z == zMin || z == zMax;
                    int along = longFace ? x - x0 : z - zMin;
                    int len = longFace ? w : d;
                    boolean win = !corner && (y % 4 == 2 || y % 4 == 3) && y > 1 && (along == 2 || along == len - 3);
                    if (win && !(y <= 2 && longFace && z == zFront)) s = Blocks.GLASS.defaultBlockState();
                    set(x, g + y, z, s);
                }
            }
        }
        // Luz por dentro de cada andar (janelas brilham à noite).
        for (int f = 0; f < floors; f++) {
            set(x0 + w / 2, g + f * 4 + 3, (zMin + zMax) / 2, light(13));
            set(x0 + 2, g + f * 4 + 2, (zMin + zMax) / 2, light(10));
        }
        // Porta e lanterna na frente.
        int dx = x0 + w / 2;
        Direction out = side < 0 ? Direction.SOUTH : Direction.NORTH;
        door(dx, g + 1, zFront, out.getOpposite());
        set(dx + 1, g + 3, zFront - side, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        set(dx + 1, g + 4, zFront - side, Blocks.DARK_OAK_FENCE);
        // Estandarte azul (detalhe institucional) em algumas fachadas.
        if (rng.nextInt(2) == 0) set(dx - 2, g + 6, zFront - side, facing(Blocks.BLUE_WALL_BANNER, out));
        // Telhado de duas águas ao longo de x (cumeeira paralela à rua), em ardósia escura.
        int span = d + 2;
        int zr0 = zMin - 1;
        for (int k = 0; k <= span / 2; k++) {
            for (int x = x0 - 1; x <= x1 + 1; x++) {
                int y = g + wallH + 1 + k;
                int za = zr0 + k, zb = zr0 + span - 1 - k;
                if (za < zb) {
                    set(x, y, za, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.SOUTH, false));
                    set(x, y, zb, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.NORTH, false));
                } else if (za == zb) {
                    set(x, y, za, Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState());
                }
                // Empena de madeira nas pontas.
                if ((x == x0 || x == x1) && za + 1 <= zb - 1) {
                    for (int z = za + 1; z <= zb - 1; z++) set(x, y, z, Blocks.DARK_OAK_PLANKS);
                }
            }
        }
        // Chaminé com fogueira: a fumaça sobe da cidade.
        int chx = rng.nextBoolean() ? x0 + 1 : x1 - 1, chz = (zMin + zMax) / 2 + side * 2;
        int top = g + wallH + span / 2 + 2;
        box(chx, g + wallH + 1, chz, chx, top, chz, Blocks.BRICKS.defaultBlockState());
        set(chx, top + 1, chz, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, true));
    }

    // ------------------------------------------------------------------ edifícios
    private void guild() {
        // Guilda da Lanterna: ao norte da praça, três andares, lanterna grande na frente.
        int x0 = PLAZA_X - 7, x1 = PLAZA_X + 7, zf = cz - 13, zb = cz - 27;
        for (int x = x0; x <= x1; x++) {
            for (int z = zb; z <= zf; z++) {
                boolean edge = x == x0 || x == x1 || z == zb || z == zf;
                set(x, g, z, Blocks.DARK_OAK_PLANKS);
                for (int y = 1; y <= 13; y++) {
                    if (!edge) {
                        set(x, g + y, z, y % 5 == 0 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : Blocks.AIR.defaultBlockState());
                        continue;
                    }
                    boolean pillar = (x - x0) % 4 == 0 && (z == zf || z == zb) || (z - zb) % 4 == 0 && (x == x0 || x == x1);
                    BlockState s = y <= 3 ? Blocks.STONE_BRICKS.defaultBlockState() : pillar ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState()
                            : y % 5 == 0 ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState() : Blocks.CALCITE.defaultBlockState();
                    if (!pillar && y % 5 >= 2 && y % 5 <= 3 && y > 3) s = Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
                    set(x, g + y, z, s);
                }
            }
        }
        for (int f = 0; f < 3; f++) {
            set(PLAZA_X, g + f * 5 + 3, cz - 20, light(14));
            set(PLAZA_X - 4, g + f * 5 + 3, cz - 16, light(12));
            set(PLAZA_X + 4, g + f * 5 + 3, cz - 24, light(12));
        }
        // Telhado em degraus de ardósia.
        for (int k = 0; k < 5; k++)
            for (int x = x0 - 1 + k; x <= x1 + 1 - k; x++)
                for (int z = zb - 1 + k; z <= zf + 1 - k; z++)
                    if (x == x0 - 1 + k || x == x1 + 1 - k || z == zb - 1 + k || z == zf + 1 - k || k == 4)
                        set(x, g + 14 + k, z, Blocks.DEEPSLATE_TILES);
        // Portal com arco e a grande lanterna da guilda.
        box(PLAZA_X - 1, g + 1, zf, PLAZA_X + 1, g + 3, zf, Blocks.AIR.defaultBlockState());
        set(PLAZA_X, g + 4, zf, Blocks.CHISELED_STONE_BRICKS);
        set(PLAZA_X - 2, g + 6, zf + 1, facing(Blocks.BLUE_WALL_BANNER, Direction.SOUTH));
        set(PLAZA_X + 2, g + 6, zf + 1, facing(Blocks.BLUE_WALL_BANNER, Direction.SOUTH));
        box(PLAZA_X, g + 9, zf + 1, PLAZA_X, g + 9, zf + 2, Blocks.DARK_OAK_FENCE.defaultBlockState());
        set(PLAZA_X, g + 8, zf + 2, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        set(PLAZA_X, g + 7, zf + 2, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        set(PLAZA_X, g + 9, zf, Blocks.GOLD_BLOCK);
        box(PLAZA_X, g + 15, cz - 20, PLAZA_X, g + 21, cz - 20, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState());
        set(PLAZA_X, g + 22, cz - 20, Blocks.LANTERN);
    }

    private void forge() {
        // Forja do Martelo Cinzento: ao sul da praça, frente aberta, brasa e bigorna.
        int x0 = PLAZA_X - 6, x1 = PLAZA_X + 6, zf = cz + 13, zb = cz + 23;
        for (int x = x0; x <= x1; x++) {
            for (int z = zf; z <= zb; z++) {
                boolean back = z == zb || x == x0 || x == x1;
                set(x, g, z, Blocks.POLISHED_DEEPSLATE);
                for (int y = 1; y <= 6; y++) {
                    boolean post = (x == x0 || x == x1) && (z == zf);
                    if (back || post) set(x, g + y, z, y <= 2 || post ? Blocks.DEEPSLATE_BRICKS.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState());
                    else set(x, g + y, z, Blocks.AIR.defaultBlockState());
                }
                set(x, g + 7, z, Blocks.DEEPSLATE_TILES);
            }
        }
        set(PLAZA_X - 3, g + 1, zb - 1, Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3));
        set(PLAZA_X, g + 1, zb - 1, Blocks.LAVA_CAULDRON);
        set(PLAZA_X + 1, g + 1, zb - 1, facing(Blocks.BLAST_FURNACE, Direction.NORTH));
        set(PLAZA_X + 3, g + 1, zb - 2, facing(Blocks.GRINDSTONE, Direction.NORTH));
        set(PLAZA_X - 1, g + 1, zf + 4, facing(Blocks.ANVIL, Direction.EAST));
        set(PLAZA_X + 2, g + 1, zf + 4, Blocks.SMITHING_TABLE);
        set(PLAZA_X - 4, g + 1, zf + 2, Blocks.BARREL);
        box(PLAZA_X, g + 8, zb - 1, PLAZA_X, g + 11, zb - 1, Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        set(PLAZA_X, g + 12, zb - 1, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, true));
        set(PLAZA_X - 2, g + 2, zb - 1, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, true));
        set(PLAZA_X, g + 5, zf + 3, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        set(PLAZA_X, g + 6, zf + 3, Blocks.DARK_OAK_FENCE);
        set(PLAZA_X + 1, g + 3, zf, facing(Blocks.BLUE_WALL_BANNER, Direction.SOUTH));
    }

    private void temple() {
        // Templo das Estrelas no fim da rua: nave alta de pedra clara, vitrais violeta e azuis,
        // torre com a luz das estrelas no topo.
        int x0 = TEMPLE_X, x1 = TEMPLE_X + 14, z0 = cz - 7, z1 = cz + 7;
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                set(x, g, z, Blocks.POLISHED_DIORITE);
                for (int y = 1; y <= 12; y++) {
                    if (!edge) {
                        set(x, g + y, z, Blocks.AIR.defaultBlockState());
                        continue;
                    }
                    boolean buttress = (x - x0) % 4 == 0 && (z == z0 || z == z1);
                    BlockState s = buttress ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.CALCITE.defaultBlockState();
                    if (!buttress && y >= 4 && y <= 9 && (z == z0 || z == z1)) s = y >= 8 ? Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState()
                            : Blocks.PURPLE_STAINED_GLASS.defaultBlockState();
                    set(x, g + y, z, s);
                }
            }
        }
        // Telhado pontiagudo.
        for (int k = 0; k <= 8; k++) {
            for (int x = x0 - 1; x <= x1 + 1; x++) {
                int za = z0 - 1 + k, zb = z1 + 1 - k;
                if (za < zb) {
                    set(x, g + 13 + k, za, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.SOUTH, false));
                    set(x, g + 13 + k, zb, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.NORTH, false));
                    if (x == x0 || x == x1) for (int z = za + 1; z < zb; z++) set(x, g + 13 + k, z, Blocks.CALCITE);
                } else if (za == zb) set(x, g + 13 + k, za, Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState());
            }
        }
        // Portal e rosácea na fachada (voltada para a rua, -x).
        box(x0, g + 1, cz - 1, x0, g + 4, cz + 1, Blocks.AIR.defaultBlockState());
        set(x0, g + 5, cz, Blocks.CHISELED_STONE_BRICKS);
        for (int dz = -2; dz <= 2; dz++) for (int dy = 0; dy <= 2; dy++)
            if (Math.abs(dz) + Math.abs(dy - 1) <= 2) set(x0, g + 8 + dy, cz + dz, Blocks.PURPLE_STAINED_GLASS);
        set(x0, g + 9, cz, Blocks.LIGHT_BLUE_STAINED_GLASS);
        // Interior: bancos, altar com a luz, lanternas.
        for (int x = x0 + 3; x <= x1 - 4; x += 2) {
            for (int z = z0 + 2; z <= z1 - 2; z++) if (Math.abs(z - cz) > 1) set(x, g + 1, z, stair(Blocks.DARK_OAK_STAIRS, Direction.EAST, false));
        }
        set(x1 - 2, g + 1, cz, Blocks.CHISELED_STONE_BRICKS);
        set(x1 - 2, g + 2, cz, Blocks.AMETHYST_CLUSTER);
        set(x1 - 2, g + 5, cz, light(15));
        set(x0 + 4, g + 8, cz, light(13));
        set(x0 + 9, g + 8, cz, light(13));
        // Torre das estrelas atrás.
        int tx = x1 + 2;
        for (int x = tx - 2; x <= tx + 2; x++)
            for (int z = cz - 2; z <= cz + 2; z++)
                for (int y = 1; y <= 26; y++) {
                    boolean edge = Math.abs(x - tx) == 2 || Math.abs(z - cz) == 2;
                    set(x, g + y, z, edge ? (y % 6 == 0 ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : Blocks.CALCITE.defaultBlockState())
                            : Blocks.AIR.defaultBlockState());
                }
        for (int k = 0; k < 4; k++)
            for (int x = tx - 2 + k / 2; x <= tx + 2 - k / 2; x++)
                for (int z = cz - 2 + k / 2; z <= cz + 2 - k / 2; z++) set(x, g + 27 + k, z, Blocks.DEEPSLATE_TILES);
        set(tx, g + 31, cz, Blocks.END_ROD);
        set(tx, g + 32, cz, Blocks.END_ROD);
        set(tx, g + 24, cz - 2, Blocks.AIR);
        set(tx, g + 24, cz + 2, Blocks.AIR);
        set(tx, g + 25, cz, Blocks.CHISELED_STONE_BRICKS);
        set(tx, g + 24, cz, Blocks.BELL.defaultBlockState().setValue(BlockStateProperties.BELL_ATTACHMENT,
                net.minecraft.world.level.block.state.properties.BellAttachType.CEILING));
        set(tx, g + 22, cz, light(15));
    }

    private void yard() {
        // Pátio de treino a sudoeste: cerca, alvos e fardos de palha.
        int x0 = 260, x1 = 284, z0 = cz + 27, z1 = cz + 32;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) set(x, g, z, Blocks.COARSE_DIRT);
        fenceLine(x0, z0, x1, z0, g + 1);
        fenceLine(x0, z1, x1, z1, g + 1);
        fenceLine(x0, z0, x0, z1, g + 1);
        fenceLine(x1, z0, x1, z1, g + 1);
        set(x0 + 12, g + 1, z0, Blocks.AIR);
        for (int i = 0; i < 4; i++) {
            int x = x0 + 4 + i * 5;
            set(x, g + 1, z1 - 2, Blocks.HAY_BLOCK);
            set(x, g + 2, z1 - 2, Blocks.TARGET);
            set(x, g + 3, z1 - 2, Blocks.CARVED_PUMPKIN);
        }
        set(x0 + 2, g + 1, z0 + 2, Blocks.HAY_BLOCK);
        set(x0 + 2, g + 2, z0 + 2, Blocks.HAY_BLOCK);
        set(x1 - 2, g + 1, z0 + 2, Blocks.BARREL);
        set(x1 - 2, g + 2, z0 + 2, Blocks.LANTERN);
    }

    private void gardens() {
        // Árvores e canteiros nas sobras de terreno.
        int[][] trees = {{290, cz - 9}, {310, cz - 9}, {290, cz + 9}, {310, cz + 9}, {286, cz + 28}, {320, cz + 26}, {262, cz - 29}, {300, cz + 30},
                {334, cz - 26}, {334, cz + 26}};
        for (int[] t : trees) tree(t[0], t[1]);
        Block[] flowers = {Blocks.POPPY, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.AZURE_BLUET, Blocks.ALLIUM};
        for (int i = 0; i < 160; i++) {
            int x = X0 + 3 + rng.nextInt(XE - X0 - 4), z = cz - HALF + 1 + rng.nextInt(2 * HALF - 1);
            if (level.getBlockState(m.set(x, g, z)).is(Blocks.GRASS_BLOCK) && level.getBlockState(m.set(x, g + 1, z)).isAir())
                set(x, g + 1, z, rng.nextInt(3) == 0 ? flowers[rng.nextInt(flowers.length)].defaultBlockState() : Blocks.SHORT_GRASS.defaultBlockState());
        }
    }

    private void tree(int x, int z) {
        int h = 5 + rng.nextInt(3);
        box(x, g + 1, z, x, g + h, z, Blocks.DARK_OAK_LOG.defaultBlockState());
        BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
        for (int dx = -2; dx <= 2; dx++)
            for (int dz = -2; dz <= 2; dz++)
                for (int dy = -1; dy <= 2; dy++) {
                    if (Math.abs(dx) + Math.abs(dz) + Math.max(0, dy) > 3) continue;
                    if (dx == 0 && dz == 0 && dy < 1) continue;
                    if (level.getBlockState(m.set(x + dx, g + h + dy, z + dz)).isAir()) set(x + dx, g + h + dy, z + dz, leaves);
                }
    }

    private void lamps() {
        for (int x = X0 + 6; x < TEMPLE_X; x += 8) {
            if (Math.abs(x - PLAZA_X) < 13) continue;
            for (int side = -1; side <= 1; side += 2) {
                int z = cz + side * 4;
                set(x, g + 1, z, Blocks.STONE_BRICK_WALL);
                set(x, g + 2, z, Blocks.DARK_OAK_FENCE);
                set(x, g + 3, z, Blocks.DARK_OAK_FENCE);
                set(x, g + 4, z, Blocks.LANTERN);
            }
        }
        for (int z = cz - 28; z <= cz + 28; z += 8) {
            if (Math.abs(z - cz) < 13) continue;
            set(PLAZA_X + 3, g + 1, z, Blocks.STONE_BRICK_WALL);
            set(PLAZA_X + 3, g + 2, z, Blocks.LANTERN);
        }
    }

    // ------------------------------------------------------------------ vida
    private void morador(Morador.Job job, double x, double z, int radius) {
        Morador mo = OhmEntities.MORADOR.get().create(level);
        if (mo == null) return;
        int seed = rng.nextInt();
        mo.setup(job, seed, BlockPos.containing(x, g + 1, z), radius);
        mo.moveTo(x, g + 1, z, rng.nextFloat() * 360f, 0);
        level.addFreshEntity(mo);
    }

    private void animal(EntityType<? extends Mob> type, double x, double z) {
        Mob a = type.create(level);
        if (a == null) return;
        a.moveTo(x, g + 1, z, rng.nextFloat() * 360f, 0);
        a.setPersistenceRequired();
        level.addFreshEntity(a);
    }

    private void people() {
        // Guardas no portão (por dentro), na guilda e no templo.
        morador(Morador.Job.GUARDA, X0 + 4.5, cz - 4.5, 0);
        morador(Morador.Job.GUARDA, X0 + 4.5, cz + 5.5, 0);
        morador(Morador.Job.GUARDA, PLAZA_X - 3.5, cz - 11.5, 0);
        morador(Morador.Job.GUARDA, TEMPLE_X - 2.5, cz + 3.5, 0);
        // Mercadores nas barracas, ferreiro na forja, sacerdote diante do templo.
        morador(Morador.Job.MERCADOR, PLAZA_X - 7.5, cz - 5.5, 0);
        morador(Morador.Job.MERCADOR, PLAZA_X + 7.5, cz - 5.5, 0);
        morador(Morador.Job.MERCADOR, PLAZA_X + 7.5, cz + 5.5, 0);
        morador(Morador.Job.FERREIRO, PLAZA_X + 0.5, cz + 16.5, 0);
        morador(Morador.Job.SACERDOTE, TEMPLE_X - 3.5, cz - 0.5, 0);
        // Passantes pela rua e pela praça; crianças em volta da fonte.
        double[][] walk = {{262, -1}, {272, 1}, {282, 0}, {292, 2}, {296, -9}, {305, 8}, {316, -1}, {318, 2}, {300, -20}, {300, 22}, {270, -16}, {290, 16}};
        for (double[] w : walk) morador(Morador.Job.PASSANTE, w[0] + 0.5, cz + w[1] + 0.5, 10);
        morador(Morador.Job.CRIANCA, PLAZA_X - 5.5, cz + 2.5, 7);
        morador(Morador.Job.CRIANCA, PLAZA_X + 5.5, cz - 1.5, 7);
        morador(Morador.Job.CRIANCA, PLAZA_X + 1.5, cz + 6.5, 7);
        // Animais da cidade.
        animal(EntityType.CAT, PLAZA_X - 9.5, cz + 3.5);
        animal(EntityType.CAT, 268.5, cz - 4.5);
        animal(EntityType.CHICKEN, 280.5, cz + 27.5);
        animal(EntityType.CHICKEN, 282.5, cz + 26.5);
        animal(EntityType.HORSE, X0 + 8.5, cz + 12.5);
    }

    // ------------------------------------------------------------------ portão
    /** Abre as folhas do portão (vitória sobre o Devorador). Idempotente. */
    public static void openGate(ServerLevel level) {
        int gx = Layout.HAVENFALL_X, c = cz(), g = Layout.GROUND - 1;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int z = c - 3; z <= c + 3; z++) {
            for (int y = 1; y <= 7; y++) {
                if (y == 7 && Math.abs(z - c) == 3) continue;
                p.set(gx + 1, g + y, z);
                if (!level.getBlockState(p).isAir()) level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }

    public static boolean gateOpen(ServerLevel level) {
        return level.getBlockState(new BlockPos(Layout.HAVENFALL_X + 1, Layout.GROUND + 1, cz())).isAir();
    }
}
