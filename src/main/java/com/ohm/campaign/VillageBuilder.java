package com.ohm.campaign;

import com.ohm.entity.Morador;
import com.ohm.registry.OhmBlocks;
import com.ohm.registry.OhmEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.chunk.status.ChunkStatus;

import java.util.Random;

/**
 * Havenfall murada do traçado 7 (0.6.2, doc 008 §5; prancha artbook "havenfall"). Vila de ~145×115 blocos:
 *
 * <pre>
 *   campos e cercados fora do muro          N (z-)  Guilda (estandarte azul, lanterna dourada) ─ rota norte
 *   portão com duas torres (x = HAVENFALL_X) ─ rua curva ─ mercado com poço ─ vielas subindo ─ botica ─ templo (terraço 3)
 *   saída de serviço ao sul ─ forja, estábulo, pátio de treino   S (z+)
 * </pre>
 *
 * O perímetro é uma elipse irregular que acompanha o terreno (base de pedra, passarela de madeira,
 * torres onde o muro vira). As casas variam fundação, altura, largura de fachada e inclinação de telhado
 * (madeira escura, reboco claro, ardósia, cobre envelhecido, janelas quentes). Coordenadas em (u, v):
 * u = x - HAVENFALL_X (estrada adentro), v = z - cz (cz = centro da estrada no portão).
 */
public final class VillageBuilder {
    public static final int GEOMETRY = 1; // versão da geometria da vila (salva pelo SceneBuilder via traçado 7)
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    static final int LEN = 145, HALF_W = 56;
    /** Centro do mercado, Guilda, forja, botica e templo em (u, v). */
    public static final int MKT_U = 66, MKT_V = 8, MKT_R = 11;
    public static final int GUILD_U = 58, GUILD_V = -19, GUILD_W = 17, GUILD_D = 12;
    public static final int FORGE_U = 22, FORGE_V = 22;
    public static final int APO_U = 92, APO_V = -12;
    public static final int TEMPLE_U = 116, TEMPLE_V = -4;

    private final ServerLevel level;
    private final BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
    private final Random rng = new Random(0x4A7E_F007L);
    private final int X0, cz, g;
    int placed;

    VillageBuilder(ServerLevel level) {
        this.level = level;
        this.X0 = Layout.HAVENFALL_X;
        this.cz = Havenfall.cz();
        this.g = Layout.GROUND - 1;
    }

    // ------------------------------------------------------------------ geometria
    /** Altura do chão (topo sólido) em (u, v): terraços subindo para o templo e um ressalto ao norte. */
    static int lift(int u, int v) {
        int t = (int) Mth.clamp((u - 84) / 8.0, 0, 3);
        if (v < -30 && u > 30 && u < 84) t += 1;
        return t;
    }

    private int H(int x, int z) {
        return g + lift(x - X0, z - cz);
    }

    private static double wob(double th) {
        double near = Math.min(1, Math.abs(Mth.wrapDegrees(Math.toDegrees(th) - 180)) / 20.0);
        return 1 + near * (0.05 * Math.sin(3 * th + 0.7) + 0.03 * Math.sin(5 * th + 2.1));
    }

    /** Distância aproximada (blocos) do ponto até o contorno, positiva por dentro. */
    private double inset(int x, int z) {
        int u = x - X0, v = z - cz;
        if (Math.abs(v) <= 8 && u <= 6) return u - 0.0; // trecho reto do portão
        double a = LEN / 2.0, b = HALF_W;
        double nx = (u - a) / a, nz = v / b;
        double th = Math.atan2(nz, nx), w = wob(th);
        double e = Math.sqrt(nx * nx + nz * nz) / w;
        return (1 - e) * w * Math.hypot(a * Math.cos(th), b * Math.sin(th));
    }

    // ------------------------------------------------------------------ util
    private void set(int x, int y, int z, BlockState s) {
        level.setBlock(m.set(x, y, z), s, FLAGS);
        placed++;
    }

    private void set(int x, int y, int z, Block b) {
        set(x, y, z, b.defaultBlockState());
    }

    private boolean air(int x, int y, int z) {
        return level.getBlockState(m.set(x, y, z)).isAir();
    }

    private static BlockState stair(Block b, Direction facing, boolean top) {
        return b.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing)
                .setValue(BlockStateProperties.HALF, top ? Half.TOP : Half.BOTTOM).setValue(BlockStateProperties.STAIRS_SHAPE, StairsShape.STRAIGHT);
    }

    private static BlockState slab(Block b, SlabType t) {
        return b.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE, t);
    }

    private static BlockState log(Block b, Direction.Axis a) {
        return b.defaultBlockState().setValue(BlockStateProperties.AXIS, a);
    }

    private BlockState light(int lvl) {
        return Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, lvl);
    }

    private BlockState wallStone() {
        int r = rng.nextInt(12);
        return r == 0 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : r == 1 ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                : Blocks.STONE_BRICKS.defaultBlockState();
    }

    private void door(int x, int y, int z, Direction outside) {
        BlockState low = Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, outside.getOpposite())
                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
        set(x, y, z, low);
        set(x, y + 1, z, low.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
    }

    private void lantern(int x, int y, int z, boolean hanging) {
        set(x, y, z, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, hanging));
    }

    // ------------------------------------------------------------------ montagem
    int build() {
        for (int cx = (X0 - 18) >> 4; cx <= (X0 + LEN + 14) >> 4; cx++)
            for (int c2 = (cz - HALF_W - 14) >> 4; c2 <= (cz + HALF_W + 14) >> 4; c2++) level.getChunk(cx, c2, ChunkStatus.FULL, true);
        ground();
        approach();
        streets();
        market();
        guild();
        forge();
        stables();
        yard();
        houses();
        apothecary();
        temple();
        walls();
        lamps();
        people();
        return placed;
    }

    private void ground() {
        int zMin = Math.max(Layout.MIN_Z, cz - HALF_W - 12), zMax = Math.min(Layout.MAX_Z, cz + HALF_W + 12);
        for (int x = X0; x <= X0 + LEN + 10; x++) {
            for (int z = zMin; z <= zMax; z++) {
                boolean inside = inset(x, z) > 0;
                int h = inside ? H(x, z) : g;
                for (int y = h + 1; y <= g + 30; y++) if (!air(x, y, z)) set(x, y, z, Blocks.AIR.defaultBlockState());
                for (int y = Layout.GROUND - 6; y < h; y++) set(x, y, z, Blocks.DIRT);
                double n = Math.sin(x * 0.31 + z * 0.17) + Math.sin(z * 0.23 - x * 0.11);
                set(x, h, z, n > 1.4 ? Blocks.COARSE_DIRT : n < -1.5 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
                if (!inside && rng.nextInt(5) == 0) set(x, h + 1, z, Blocks.SHORT_GRASS);
            }
        }
    }

    /** Lado de fora: clareira diante do portão, campos na altura da estrada, hortas e cercados junto ao muro. */
    private void approach() {
        for (int x = X0 - 16; x < X0; x++) {
            for (int z = cz - 40; z <= cz + 40; z++) {
                for (int y = g + 1; y <= g + 26; y++) if (!air(x, y, z)) set(x, y, z, Blocks.AIR.defaultBlockState());
                boolean road = Math.abs(z - Layout.roadZ(x)) <= 3;
                set(x, g, z, road ? OhmBlocks.WORN_COBBLE.get().defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState());
                if (!road && Math.abs(z - cz) >= 7 && Math.abs(z - cz) <= 36 && x < X0 - 4) field(x, z, Math.abs(z - cz) / 6);
            }
        }
        // Hortas nos cantos de fora (entre a elipse e o quadrado) e cercados de animais.
        for (int x = X0 + 2; x <= X0 + 34; x++)
            for (int z = cz - HALF_W - 6; z <= cz + HALF_W + 6; z++)
                if (Math.abs(z - cz) > 20 && inset(x, z) < -3 && inset(x, z) > -14 && Math.abs(z - cz) <= 66) field(x, z, (x / 5) & 3);
        pen(X0 + LEN / 2 - 8, cz + HALF_W + 4, 14, 6, EntityType.SHEEP, EntityType.COW);
        pen(X0 + LEN / 2 - 8, cz - HALF_W - 9, 14, 6, EntityType.PIG, EntityType.CHICKEN);
    }

    private void field(int x, int z, int crop) {
        if (Math.floorMod(z, 6) == 0) {
            set(x, g, z, Blocks.WATER);
            return;
        }
        set(x, g, z, Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7));
        Block c = switch (crop & 3) { case 0 -> Blocks.WHEAT; case 1 -> Blocks.CARROTS; case 2 -> Blocks.POTATOES; default -> Blocks.BEETROOTS; };
        BlockState s = c.defaultBlockState();
        if (c instanceof CropBlock cb) s = cb.getStateForAge(Math.min(cb.getMaxAge(), 4 + rng.nextInt(4)));
        set(x, g + 1, z, s);
    }

    private void pen(int x0, int z0, int w, int d, EntityType<? extends Mob> a, EntityType<? extends Mob> b) {
        int x1 = x0 + w, z1 = z0 + d;
        for (int x = x0; x <= x1; x++)
            for (int z = z0; z <= z1; z++) {
                if (Math.abs(z) > Layout.MAX_Z) continue;
                set(x, g, z, rng.nextInt(3) == 0 ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK);
                boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                if (edge) set(x, g + 1, z, Blocks.SPRUCE_FENCE.defaultBlockState()
                        .setValue(BlockStateProperties.EAST, (z == z0 || z == z1) && x < x1).setValue(BlockStateProperties.WEST, (z == z0 || z == z1) && x > x0)
                        .setValue(BlockStateProperties.SOUTH, (x == x0 || x == x1) && z < z1).setValue(BlockStateProperties.NORTH, (x == x0 || x == x1) && z > z0));
            }
        set(x0 + 2, g + 1, z0 + 2, Blocks.HAY_BLOCK);
        set(x0 + 3, g + 1, z0 + 2, Blocks.COMPOSTER);
        for (int i = 0; i < 2; i++) {
            animal(a, x0 + 4.5 + i * 3, g + 1, z0 + 3.5);
            animal(b, x0 + 8.5 + i * 2, g + 1, z0 + 2.5);
        }
    }

    // ------------------------------------------------------------------ ruas
    /** Centro da rua principal (curva) em v para u em [2, MKT_U - MKT_R]. */
    static double mainStreetV(double u) {
        double t = Mth.clamp(u / (MKT_U - MKT_R + 1.0), 0, 1);
        return MKT_V * (1 - Math.cos(Math.PI * t)) / 2;
    }

    private void stamp(double u, double v, double r, boolean main) {
        for (int x = (int) Math.floor(u - r - 1); x <= u + r + 1; x++)
            for (int z = (int) Math.floor(v - r - 1); z <= v + r + 1; z++) {
                double d = Math.hypot(x - u, z - v);
                if (d > r + 0.7) continue;
                int wx = X0 + x, wz = cz + z;
                if (inset(wx, wz) < 3) continue;
                int h = H(wx, wz);
                BlockState s;
                if (main) s = d > r ? Blocks.STONE_BRICKS.defaultBlockState() : switch (rng.nextInt(10)) {
                    case 0, 1, 2, 3 -> Blocks.POLISHED_ANDESITE.defaultBlockState();
                    case 4, 5, 6 -> OhmBlocks.WORN_COBBLE.get().defaultBlockState();
                    case 7, 8 -> Blocks.STONE_BRICKS.defaultBlockState();
                    default -> Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
                };
                else s = d > r ? Blocks.GRASS_BLOCK.defaultBlockState() : rng.nextInt(3) == 0 ? Blocks.GRAVEL.defaultBlockState()
                        : rng.nextInt(2) == 0 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.DIRT_PATH.defaultBlockState();
                if (d > r && !main) continue;
                set(wx, h, wz, s);
                // Degrau de meia altura onde a viela sobe um terraço.
                int up = Math.max(Math.max(H(wx + 1, wz), H(wx - 1, wz)), Math.max(H(wx, wz + 1), H(wx, wz - 1)));
                if (up > h && air(wx, h + 1, wz)) set(wx, h + 1, wz, slab(Blocks.STONE_BRICK_SLAB, SlabType.BOTTOM));
            }
    }

    private void path(double r, boolean main, double... uv) {
        for (int i = 0; i + 3 < uv.length; i += 2) {
            double u0 = uv[i], v0 = uv[i + 1], u1 = uv[i + 2], v1 = uv[i + 3];
            int n = (int) Math.ceil(Math.hypot(u1 - u0, v1 - v0) / 0.5);
            for (int k = 0; k <= n; k++) stamp(u0 + (u1 - u0) * k / n, v0 + (v1 - v0) * k / n, r, main);
        }
    }

    private void streets() {
        for (double u = -1; u <= MKT_U - MKT_R + 1; u += 0.5) stamp(u, mainStreetV(u), 2.4, true);
        // Rota norte até a lateral da Guilda (segundo caminho).
        path(1.4, false, 6, -2, 12, -14, 30, -24, 46, -24, GUILD_U - 2, GUILD_V + 6);
        // Caminho lateral: forja, estábulo e pátio.
        path(1.4, false, 20, 1, 22, 14, 30, 30, 44, 34);
        // Vielas subindo atrás do mercado para a botica e o templo; uma segunda volta pelo sul.
        path(1.3, false, MKT_U + MKT_R - 1, MKT_V - 4, 84, -2, APO_U + 3, APO_V + 7, 106, -6, TEMPLE_U - 2, TEMPLE_V + 4);
        path(1.3, false, MKT_U + MKT_R - 1, MKT_V + 6, 92, 16, 106, 14, TEMPLE_U - 2, TEMPLE_V + 9);
        path(1.2, false, MKT_U - 2, MKT_V + MKT_R, 60, 30, 46, 36);
    }

    // ------------------------------------------------------------------ mercado
    private void market() {
        int mx = X0 + MKT_U, mz = cz + MKT_V;
        for (int x = mx - MKT_R; x <= mx + MKT_R; x++)
            for (int z = mz - MKT_R; z <= mz + MKT_R; z++) {
                double d = Math.hypot(x - mx, z - mz);
                if (d > MKT_R + 0.4) continue;
                set(x, g, z, (int) d % 4 == 0 ? Blocks.STONE_BRICKS.defaultBlockState() : rng.nextInt(5) == 0 ? Blocks.CALCITE.defaultBlockState()
                        : Blocks.POLISHED_ANDESITE.defaultBlockState());
            }
        // Poço de pedra com sarilho de madeira (prancha: poço no centro da praça).
        for (int x = mx - 2; x <= mx + 2; x++)
            for (int z = mz - 2; z <= mz + 2; z++) {
                double d = Math.hypot(x - mx, z - mz);
                if (d > 2.6) continue;
                if (d > 1.5) set(x, g + 1, z, Blocks.COBBLESTONE_WALL.defaultBlockState().setValue(BlockStateProperties.UP, true));
                else { set(x, g, z, Blocks.WATER); set(x, g - 1, z, Blocks.WATER); }
            }
        for (int s = -1; s <= 1; s += 2) for (int y = 2; y <= 4; y++) set(mx + 2 * s, g + y, mz, Blocks.SPRUCE_FENCE);
        for (int x = mx - 2; x <= mx + 2; x++) set(x, g + 5, mz, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
        set(mx, g + 4, mz, Blocks.CHAIN);
        set(mx, g + 3, mz, Blocks.BARREL);
        lantern(mx - 2, g + 6, mz, false);
        lantern(mx + 2, g + 6, mz, false);
        // Barracas fechadas com toldo listrado.
        int[][] st = {{-7, -6}, {7, -6}, {-7, 6}, {7, 6}, {0, 9}};
        Block[][] cloth = {{Blocks.BLUE_WOOL, Blocks.WHITE_WOOL}, {Blocks.RED_WOOL, Blocks.WHITE_WOOL}, {Blocks.YELLOW_WOOL, Blocks.BROWN_WOOL},
                {Blocks.BLUE_WOOL, Blocks.YELLOW_WOOL}, {Blocks.RED_WOOL, Blocks.YELLOW_WOOL}};
        for (int i = 0; i < st.length; i++) stall(mx + st[i][0], mz + st[i][1], cloth[i]);
        // Bancos.
        for (Direction d : Direction.Plane.HORIZONTAL) {
            int bx = mx + d.getStepX() * 5, bz = mz + d.getStepZ() * 5;
            if (d == Direction.WEST || d == Direction.NORTH) continue;
            set(bx, g + 1, bz, stair(Blocks.DARK_OAK_STAIRS, d, false));
        }
    }

    private void stall(int sx, int sz, Block[] cloth) {
        for (int dx = -1; dx <= 1; dx += 2)
            for (int dz = -1; dz <= 1; dz += 2) for (int y = 1; y <= 3; y++) set(sx + dx, g + y, sz + dz, Blocks.DARK_OAK_FENCE);
        for (int x = sx - 1; x <= sx + 1; x++)
            for (int z = sz - 2; z <= sz + 1; z++) set(x, g + 4, z, cloth[(x + 64) % 2]);
        // Balcão fechado: tábuas de madeira e caixotes.
        for (int x = sx - 1; x <= sx + 1; x++) set(x, g + 1, sz - 1, Blocks.SPRUCE_PLANKS);
        set(sx, g + 2, sz - 1, Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(BlockStateProperties.HALF, Half.BOTTOM));
        set(sx, g + 1, sz, Blocks.BARREL);
        set(sx + 1, g + 1, sz, Blocks.CHEST);
        set(sx, g + 3, sz, light(12));
    }

    // ------------------------------------------------------------------ casas
    private static final Block[] PLASTER = {Blocks.CALCITE, Blocks.MUSHROOM_STEM, Blocks.WHITE_TERRACOTTA, Blocks.SMOOTH_SANDSTONE};

    /** Casas: u, v, largura (x), fundo (z), porta para (0 N, 1 S, 2 L, 3 O), andares, estilo. */
    private static final int[][] HOUSES = {
            // rua principal, lado norte (porta para o sul)
            {6, -12, 7, 6, 1, 2, 0}, {15, -11, 6, 6, 1, 1, 1}, {23, -10, 8, 6, 1, 2, 2}, {33, -8, 6, 5, 1, 2, 3}, {41, -7, 7, 6, 1, 1, 4},
            // rua principal, lado sul (porta para o norte)
            {7, 6, 6, 6, 0, 1, 5}, {27, 9, 7, 6, 0, 2, 6}, {36, 12, 6, 6, 0, 1, 7}, {44, 14, 7, 6, 0, 2, 8},
            // em volta do mercado
            {80, 0, 6, 7, 3, 2, 9}, {78, 18, 7, 6, 3, 1, 10}, {52, 22, 6, 6, 0, 2, 11},
            // vielas da subida (terraços)
            {86, -24, 6, 6, 1, 2, 12}, {98, 4, 6, 6, 3, 1, 13}, {94, 22, 7, 6, 0, 2, 14}, {104, -22, 6, 6, 1, 1, 15},
            // rota norte e fundos
            {20, -30, 7, 6, 1, 1, 16}, {38, -36, 6, 6, 1, 2, 17}, {70, -40, 7, 6, 1, 1, 18}, {120, 24, 6, 6, 0, 1, 19},
            {108, 28, 6, 5, 0, 2, 20},
    };

    /** Interior de uma casa pela semente do morador (rotina da noite). */
    static BlockPos home(int seed) {
        int[] h = HOUSES[seed % HOUSES.length];
        int hi = -99;
        for (int u = h[0]; u < h[0] + h[2]; u++) for (int v = h[1]; v < h[1] + h[3]; v++) hi = Math.max(hi, lift(u, v));
        return new BlockPos(Layout.HAVENFALL_X + h[0] + h[2] / 2, Layout.GROUND + hi + (h[6] % 4 == 2 ? 1 : 0), Havenfall.cz() + h[1] + h[3] / 2);
    }

    private void houses() {
        for (int[] h : HOUSES) {
            Direction front = switch (h[4]) { case 0 -> Direction.NORTH; case 1 -> Direction.SOUTH; case 2 -> Direction.EAST; default -> Direction.WEST; };
            house(X0 + h[0], cz + h[1], h[2], h[3], front, h[5], h[6]);
        }
    }

    private void house(int x0, int z0, int w, int d, Direction front, int floors, int style) {
        int x1 = x0 + w - 1, z1 = z0 + d - 1;
        if (inset(x0, z0) < 4 || inset(x1, z1) < 4 || inset(x0, z1) < 4 || inset(x1, z0) < 4) return; // nunca no muro
        int lo = 999, hi = -999;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) { lo = Math.min(lo, H(x, z)); hi = Math.max(hi, H(x, z)); }
        int base = hi + (style % 4 == 2 ? 1 : 0);
        Block found = switch (style % 4) { case 0 -> Blocks.COBBLESTONE; case 1 -> Blocks.STONE_BRICKS; case 2 -> Blocks.MOSSY_COBBLESTONE; default -> Blocks.DEEPSLATE_BRICKS; };
        BlockState plaster = PLASTER[(style / 2) % PLASTER.length].defaultBlockState();
        int wallH = floors * 4;
        for (int x = x0; x <= x1; x++)
            for (int z = z0; z <= z1; z++) {
                for (int y = H(x, z); y <= base; y++) set(x, y, z, found);
                boolean edgeX = x == x0 || x == x1, edgeZ = z == z0 || z == z1;
                for (int y = 1; y <= wallH; y++) {
                    int yy = base + y;
                    if (!edgeX && !edgeZ) {
                        set(x, yy, z, y == 4 && floors > 1 ? Blocks.SPRUCE_PLANKS.defaultBlockState() : Blocks.AIR.defaultBlockState());
                        continue;
                    }
                    BlockState s;
                    if (edgeX && edgeZ) s = Blocks.DARK_OAK_LOG.defaultBlockState();
                    else if (y % 4 == 0) s = log(Blocks.STRIPPED_DARK_OAK_LOG, edgeZ ? Direction.Axis.X : Direction.Axis.Z);
                    else if (y == 1 && style % 3 == 0) s = Blocks.STONE_BRICKS.defaultBlockState();
                    else {
                        int along = edgeZ ? x - x0 : z - z0, len = edgeZ ? w : d;
                        boolean win = (y % 4 == 2) && along > 0 && along < len - 1 && (along % 3 == 1) && along != len / 2;
                        if (win) {
                            s = (style % 3 == 1 ? Blocks.ORANGE_STAINED_GLASS_PANE : Blocks.GLASS_PANE).defaultBlockState()
                                    .setValue(BlockStateProperties.EAST, edgeZ).setValue(BlockStateProperties.WEST, edgeZ)
                                    .setValue(BlockStateProperties.NORTH, !edgeZ).setValue(BlockStateProperties.SOUTH, !edgeZ);
                        } else if ((along == 0 || along == len - 1) || (style % 2 == 0 && along % 4 == 0)) {
                            s = Blocks.DARK_OAK_LOG.defaultBlockState(); // enxaimel
                        } else s = plaster;
                    }
                    set(x, yy, z, s);
                }
                if (!edgeX && !edgeZ) set(x, base, z, Blocks.SPRUCE_PLANKS);
            }
        // Luz quente por dentro (janelas acesas à noite).
        set((x0 + x1) / 2, base + 3, (z0 + z1) / 2, light(13));
        if (floors > 1) set((x0 + x1) / 2, base + 7, (z0 + z1) / 2, light(13));
        // Porta no meio da fachada, lanterna ao lado e degrau de fundação.
        int dx = switch (front) { case EAST -> x1; case WEST -> x0; default -> (x0 + x1) / 2; };
        int dz = switch (front) { case SOUTH -> z1; case NORTH -> z0; default -> (z0 + z1) / 2; };
        door(dx, base + 1, dz, front);
        int ox = dx + front.getStepX(), oz = dz + front.getStepZ();
        for (int y = H(ox, oz) + 1; y <= base; y++) set(ox, y, oz, stair(Blocks.STONE_BRICK_STAIRS, front.getOpposite(), false));
        Direction side = front.getClockWise();
        int lx = ox + side.getStepX(), lz = oz + side.getStepZ();
        set(lx, base + 1, lz, Blocks.COBBLESTONE_WALL.defaultBlockState().setValue(BlockStateProperties.UP, true));
        lantern(lx, base + 2, lz, false);
        // Telhado de ardósia (alguns com cobre envelhecido), inclinação conforme o estilo.
        boolean copper = style % 5 == 3;
        Block st = copper ? Blocks.WEATHERED_CUT_COPPER_STAIRS : Blocks.DEEPSLATE_TILE_STAIRS;
        Block sl = copper ? Blocks.WEATHERED_CUT_COPPER_SLAB : Blocks.DEEPSLATE_TILE_SLAB;
        int top = roof(x0, z0, x1, z1, base + wallH + 1, w >= d, style % 2 == 0, st, sl, plaster);
        // Chaminé com fumaça, lenha empilhada e às vezes um varal.
        int cx = x1 - 1, cz2 = z0 + 1;
        for (int y = base + 1; y <= top + 1; y++) set(cx, y, cz2, style % 2 == 0 ? Blocks.BRICKS : Blocks.STONE_BRICKS);
        set(cx, top + 2, cz2, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, true).setValue(BlockStateProperties.SIGNAL_FIRE, false));
        Direction back = front.getOpposite();
        int fx = (front.getAxis() == Direction.Axis.Z ? x0 - 1 : (back.getStepX() > 0 ? x1 + 1 : x0 - 1));
        int fz = (front.getAxis() == Direction.Axis.Z ? z0 + 1 : z0 + 1);
        for (int k = 0; k < 3; k++) {
            int zz = fz + k;
            if (inset(fx, zz) > 3 && air(fx, H(fx, zz) + 1, zz)) {
                set(fx, H(fx, zz) + 1, zz, log(Blocks.OAK_LOG, Direction.Axis.Z));
                if (k < 2) set(fx, H(fx, zz) + 2, zz, log(Blocks.SPRUCE_LOG, Direction.Axis.Z));
            }
        }
        if (style % 3 == 2) washLine(x0, z0, x1, z1, back);
    }

    /** Telhado de duas águas. Retorna a altura da cumeeira. */
    private int roof(int x0, int z0, int x1, int z1, int y0, boolean alongX, boolean steep, Block st, Block sl, BlockState gable) {
        int a0 = alongX ? z0 : x0, a1 = alongX ? z1 : x1;
        int n = a1 - a0 + 3, topY = y0;
        for (int i = 0; i < n; i++) {
            int a = a0 - 1 + i, k = Math.min(i, n - 1 - i);
            boolean low = i < n - 1 - i, mid = i == n - 1 - i;
            Direction up = alongX ? (low ? Direction.SOUTH : Direction.NORTH) : (low ? Direction.EAST : Direction.WEST);
            int y;
            BlockState s;
            if (steep) {
                y = y0 + k;
                s = mid ? slab(sl, SlabType.BOTTOM) : stair(st, up, false);
            } else {
                y = y0 + k / 2;
                s = mid ? slab(sl, SlabType.BOTTOM) : slab(sl, k % 2 == 1 ? SlabType.TOP : SlabType.BOTTOM);
            }
            topY = Math.max(topY, y);
            int b0 = alongX ? x0 - 1 : z0 - 1, b1 = alongX ? x1 + 1 : z1 + 1;
            for (int b = b0; b <= b1; b++) {
                if (alongX) set(b, y, a, s); else set(a, y, b, s);
            }
            // Empena: fecha o triângulo nas pontas.
            if (a >= a0 && a <= a1) {
                for (int yy = y0; yy < y; yy++) {
                    if (alongX) { set(x0, yy, a, gable); set(x1, yy, a, gable); }
                    else { set(a, yy, z0, gable); set(a, yy, z1, gable); }
                }
            }
        }
        return topY;
    }

    private void washLine(int x0, int z0, int x1, int z1, Direction back) {
        int bz = back == Direction.NORTH ? z0 - 3 : back == Direction.SOUTH ? z1 + 3 : (z0 + z1) / 2;
        int bx0 = back.getAxis() == Direction.Axis.X ? (back == Direction.EAST ? x1 + 3 : x0 - 3) : x0;
        int bx1 = back.getAxis() == Direction.Axis.X ? bx0 : x1;
        if (back.getAxis() == Direction.Axis.X) return; // varal só nos quintais de fundo norte/sul
        if (inset(bx0, bz) < 4 || inset(bx1, bz) < 4) return;
        int h = Math.max(H(bx0, bz), H(bx1, bz));
        for (int y = 1; y <= 3; y++) { set(bx0, h + y, bz, Blocks.SPRUCE_FENCE); set(bx1, h + y, bz, Blocks.SPRUCE_FENCE); }
        Block[] cloth = {Blocks.WHITE_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.WHITE_WOOL, Blocks.BROWN_WOOL};
        for (int x = bx0 + 1; x < bx1; x++) {
            set(x, h + 3, bz, Blocks.CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
            if ((x - bx0) % 2 == 1) set(x, h + 2, bz, cloth[(x / 2) % cloth.length]);
        }
    }

    // ------------------------------------------------------------------ Guilda
    private void guild() {
        int x0 = X0 + GUILD_U, z0 = cz + GUILD_V, x1 = x0 + GUILD_W - 1, z1 = z0 + GUILD_D - 1;
        house(x0, z0, GUILD_W, GUILD_D, Direction.SOUTH, 2, 1);
        int base = H(x0, z1) , cx = (x0 + x1) / 2;
        // Base de pedra mais alta, escadaria larga e portal em arco.
        for (int x = x0; x <= x1; x++) for (int y = 1; y <= 2; y++) { set(x, base + y, z0, Blocks.STONE_BRICKS); set(x, base + y, z1, Blocks.STONE_BRICKS); }
        door(cx - 1, base + 1, z1, Direction.SOUTH);
        door(cx + 1, base + 1, z1, Direction.SOUTH);
        set(cx, base + 1, z1, Blocks.AIR.defaultBlockState());
        set(cx, base + 2, z1, Blocks.AIR.defaultBlockState());
        set(cx, base + 3, z1, Blocks.CHISELED_STONE_BRICKS);
        for (int x = cx - 3; x <= cx + 3; x++) set(x, base + 1, z1 + 1, stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, false));
        // Estandarte azul com a lanterna dourada pendurado na fachada (visível do portão).
        for (int y = 3; y <= 9; y++) for (int x = cx + 3; x <= cx + 5; x++)
            set(x, base + y, z1 + 1, y == 3 && x != cx + 4 ? Blocks.AIR.defaultBlockState() : Blocks.BLUE_WOOL.defaultBlockState());
        set(cx + 4, base + 6, z1 + 1, Blocks.GOLD_BLOCK);
        set(cx + 4, base + 10, z1 + 1, log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
        set(cx + 4, base + 7, z1 + 2, Blocks.DARK_OAK_FENCE.defaultBlockState().setValue(BlockStateProperties.NORTH, true));
        lantern(cx + 4, base + 6, z1 + 2, true);
        // Sacada de cobre (oriel) no canto oeste.
        for (int y = 5; y <= 7; y++) for (int z = z1 - 1; z <= z1 + 1; z++) set(x0 - 1, base + y, z, y == 6 ? Blocks.ORANGE_STAINED_GLASS.defaultBlockState()
                : Blocks.WEATHERED_CUT_COPPER.defaultBlockState());
        set(x0 - 1, base + 8, z1, Blocks.WEATHERED_COPPER_BULB);
        // Bandeira azul na cumeeira, acima dos telhados (rota visual desde a entrada).
        int ridge = base + 9 + (GUILD_D + 2) / 2;
        for (int y = ridge + 1; y <= ridge + 8; y++) set(cx, y, z0 + GUILD_D / 2, Blocks.DARK_OAK_FENCE);
        for (int y = ridge + 5; y <= ridge + 8; y++) for (int k = 1; k <= 4; k++) set(cx - k, y, z0 + GUILD_D / 2, Blocks.BLUE_WOOL);
        set(cx - 2, ridge + 6, z0 + GUILD_D / 2, Blocks.GOLD_BLOCK);
        lantern(cx, ridge + 9, z0 + GUILD_D / 2, false);
    }

    // ------------------------------------------------------------------ forja, estábulo, pátio
    private void forge() {
        int x0 = X0 + FORGE_U, z0 = cz + FORGE_V, x1 = x0 + 7, z1 = z0 + 6;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            set(x, g, z, Blocks.STONE_BRICKS);
            boolean back = z == z1 || x == x1;
            for (int y = 1; y <= 4; y++) {
                boolean post = (x == x0 || x == x1) && (z == z0 || z == z1);
                set(x, g + y, z, post ? Blocks.DARK_OAK_LOG.defaultBlockState() : back ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.AIR.defaultBlockState());
            }
        }
        roof(x0, z0, x1, z1, g + 5, true, true, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_SLAB, Blocks.COBBLESTONE.defaultBlockState());
        // Fornalha de tijolo com brasa, bigorna, tina e chaminé fumegante.
        for (int y = 1; y <= 3; y++) for (int z = z1 - 2; z <= z1 - 1; z++) set(x1 - 2, g + y, z, Blocks.BRICKS);
        set(x1 - 1, g + 1, z1 - 2, Blocks.MAGMA_BLOCK);
        set(x1 - 1, g + 1, z1 - 1, Blocks.BLAST_FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST)
                .setValue(BlockStateProperties.LIT, true));
        for (int y = 2; y <= 11; y++) set(x1 - 1, g + y, z1 - 2, y < 4 ? Blocks.BRICKS : Blocks.BRICKS);
        set(x1 - 1, g + 12, z1 - 2, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, true));
        set(x0 + 3, g + 1, z0 + 3, Blocks.ANVIL);
        set(x0 + 2, g + 1, z1 - 1, Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3));
        set(x0 + 1, g + 1, z1 - 1, Blocks.GRINDSTONE.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE,
                net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
        set(x0 + 4, g + 1, z1 - 1, Blocks.BARREL);
        set(x0 + 4, g + 2, z1 - 1, Blocks.IRON_BLOCK);
        set(x0 + 4, g + 3, z0 + 3, light(14));
        lantern(x0, g + 4, z0 - 1 + 1, true);
    }

    private void stables() {
        int x0 = X0 + 40, z0 = cz + 38, x1 = x0 + 12, z1 = z0 + 6;
        if (inset(x1, z1) < 3) z1 = z0 + 5;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            set(x, g, z, rng.nextInt(3) == 0 ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD);
            boolean back = z == z1;
            boolean stall = !back && (x - x0) % 4 == 0;
            for (int y = 1; y <= 3; y++) set(x, g + y, z, back ? Blocks.SPRUCE_PLANKS.defaultBlockState()
                    : stall ? Blocks.SPRUCE_FENCE.defaultBlockState() : Blocks.AIR.defaultBlockState());
            if (!back && !stall && z == z1 - 1 && (x - x0) % 4 == 2) set(x, g + 1, z, Blocks.HAY_BLOCK);
        }
        roof(x0, z0, x1, z1, g + 4, true, false, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.SPRUCE_PLANKS.defaultBlockState());
        animal(EntityType.HORSE, x0 + 2.5, g + 1, z0 + 2.5);
        animal(EntityType.HORSE, x0 + 6.5, g + 1, z0 + 2.5);
        lantern(x0 + 6, g + 3, z0 + 1, true);
    }

    private void yard() {
        int x0 = X0 + 14, x1 = X0 + 34, z0 = cz + 34, z1 = cz + 42;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            if (inset(x, z) < 3) continue;
            set(x, g, z, Blocks.COARSE_DIRT);
            boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
            if (edge && !(z == z0 && Math.abs(x - (x0 + 8)) <= 1)) set(x, g + 1, z, Blocks.DARK_OAK_FENCE);
        }
        for (int i = 0; i < 4; i++) {
            int x = x0 + 4 + i * 4;
            set(x, g + 1, z1 - 2, Blocks.HAY_BLOCK);
            set(x, g + 2, z1 - 2, Blocks.TARGET);
        }
        set(x1 - 2, g + 1, z0 + 2, Blocks.BARREL);
        lantern(x1 - 2, g + 2, z0 + 2, false);
    }

    // ------------------------------------------------------------------ botica e templo (alto)
    private void apothecary() {
        house(X0 + APO_U, cz + APO_V, 7, 6, Direction.SOUTH, 2, 3);
        int base = H(X0 + APO_U, cz + APO_V + 5);
        int fx = X0 + APO_U + 1, fz = cz + APO_V + 7;
        set(fx, base + 1, fz, Blocks.BREWING_STAND);
        set(fx + 1, base + 1, fz, Blocks.POTTED_ALLIUM);
        set(fx + 4, base + 1, fz, Blocks.POTTED_BLUE_ORCHID);
        set(fx + 5, base + 1, fz, Blocks.FLOWERING_AZALEA);
    }

    private void temple() {
        int x0 = X0 + TEMPLE_U, z0 = cz + TEMPLE_V, x1 = x0 + 15, z1 = z0 + 11;
        int base = H(x0, z0);
        for (int x = x0 - 2; x <= x1 + 2; x++) for (int z = z0 - 2; z <= z1 + 2; z++) {
            if (inset(x, z) < 2) continue;
            for (int y = H(x, z); y <= base; y++) set(x, y, z, Blocks.STONE_BRICKS);
            set(x, base, z, (x + z) % 3 == 0 ? Blocks.CALCITE : Blocks.POLISHED_ANDESITE);
        }
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
            for (int y = 1; y <= 9; y++) {
                if (!edge) { set(x, base + y, z, Blocks.AIR.defaultBlockState()); continue; }
                boolean buttress = (x - x0) % 4 == 0 && (z == z0 || z == z1);
                boolean win = !buttress && y >= 3 && y <= 7 && (z == z0 || z == z1) && (x - x0) % 4 == 2;
                set(x, base + y, z, win ? Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState() : buttress ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState()
                        : Blocks.CALCITE.defaultBlockState());
            }
        }
        roof(x0, z0, x1, z1, base + 10, true, true, Blocks.WEATHERED_CUT_COPPER_STAIRS, Blocks.WEATHERED_CUT_COPPER_SLAB, Blocks.CALCITE.defaultBlockState());
        // Portal para o oeste (de frente para quem sobe) e campanário.
        int dz = (z0 + z1) / 2;
        for (int y = 1; y <= 4; y++) for (int z = dz - 1; z <= dz + 1; z++) set(x0, base + y, z, Blocks.AIR.defaultBlockState());
        set(x0, base + 5, dz, Blocks.CHISELED_STONE_BRICKS);
        for (int y = 1; y <= 8; y++) for (int dx = 0; dx <= 1; dx++) for (int z = dz - 1; z <= dz + 1; z += 2) set(x0 - 1 - dx, base + y, z, Blocks.STONE_BRICKS);
        for (int y = 10; y <= 20; y++) for (int x = x0 + 1; x <= x0 + 3; x++) for (int z = dz - 1; z <= dz + 1; z++) {
            boolean edge = x != x0 + 2 || z != dz;
            set(x, base + y, z, y >= 15 && y <= 17 && !(x != x0 + 2 && z != dz) && edge ? Blocks.AIR.defaultBlockState()
                    : edge ? Blocks.CALCITE.defaultBlockState() : Blocks.AIR.defaultBlockState());
        }
        set(x0 + 2, base + 17, dz, Blocks.BELL);
        set(x0 + 2, base + 18, dz, Blocks.CALCITE);
        for (int k = 0; k < 3; k++) for (int x = x0 + 1 + k; x <= x0 + 3 - k; x++) for (int z = dz - 1 + k; z <= dz + 1 - k; z++)
            set(x, base + 21 + k, z, Blocks.WEATHERED_CUT_COPPER);
        set(x0 + 2, base + 24, dz, Blocks.LIGHTNING_ROD);
        set(x0 + 8, base + 5, dz, light(12));
        lantern(x0 - 1, base + 9, dz, false);
    }

    // ------------------------------------------------------------------ muralha
    /** Torres onde o muro vira (ângulos da elipse; o portão tem as suas). */
    private static final double[] TOWERS = {2.45, 3.83, 1.7, 4.58, 0.95, 5.33, 0.0};
    private static final double SERVICE = Math.PI / 2 + 0.55; // saída de serviço ao sul

    private void walls() {
        int zMin = cz - HALF_W - 2, zMax = cz + HALF_W + 2;
        int sx = X0 + (int) Math.round(LEN / 2.0 + Math.cos(SERVICE) * LEN / 2.0), sz = cz + (int) Math.round(Math.sin(SERVICE) * HALF_W);
        for (int x = X0 - 1; x <= X0 + LEN + 3; x++) {
            for (int z = zMin; z <= zMax; z++) {
                double d = inset(x, z);
                if (d < 0 || d >= 3.2) continue;
                int u = x - X0, v = z - cz;
                int base = H(x, z);
                boolean gate = u <= 2 && Math.abs(v) <= 3;
                boolean service = Math.hypot(x - sx, z - sz) <= 1.6;
                if (d < 2) {
                    for (int y = 1; y <= 9; y++) {
                        if (gate && y <= 7) continue;
                        if (service && y <= 4) { set(x, base + y, z, Blocks.AIR.defaultBlockState()); continue; }
                        set(x, base + y, z, y <= 2 ? Blocks.DEEPSLATE_BRICKS.defaultBlockState() : wallStone());
                    }
                    if (d < 1 && Math.floorMod(x + z, 2) == 0) set(x, base + 10, z, Blocks.STONE_BRICKS);
                } else if (!gate) {
                    // Passarela de madeira por dentro, com lanternas.
                    set(x, base + 8, z, slab(Blocks.DARK_OAK_SLAB, SlabType.TOP));
                    if (Math.floorMod(x * 7 + z * 3, 23) == 0) lantern(x, base + 9, z, false);
                }
            }
        }
        // Portão: duas torres, folhas de madeira escura e lanternas de frente para a estrada.
        int gx = X0;
        for (int z = cz - 3; z <= cz + 3; z++)
            for (int y = 1; y <= 7; y++) {
                boolean arch = y == 7 && Math.abs(z - cz) == 3;
                set(gx + 1, g + y, z, arch ? Blocks.STONE_BRICKS.defaultBlockState()
                        : (y == 2 || y == 5 ? log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z) : Blocks.DARK_OAK_PLANKS.defaultBlockState()));
            }
        for (int side = -1; side <= 1; side += 2) {
            tower(gx, cz + side * 6, 14, true);
            lantern(gx - 3, g + 7, cz + side * 6, true);
            set(gx - 3, g + 8, cz + side * 6, Blocks.DARK_OAK_FENCE.defaultBlockState().setValue(BlockStateProperties.EAST, true));
        }
        for (double th : TOWERS) {
            double a = LEN / 2.0, w = wob(th);
            int tx = X0 + (int) Math.round(a + Math.cos(th) * a * w - Math.cos(th) * 1.0);
            int tz = cz + (int) Math.round(Math.sin(th) * HALF_W * w - Math.sin(th) * 1.0);
            tower(tx, tz, 12 + (int) Math.round(Math.abs(Math.sin(th * 3)) * 3), false);
        }
        lantern(sx, H(sx, sz) + 5, sz, true);
    }

    private void tower(int tx, int tz, int h, boolean gate) {
        int base = H(tx, tz);
        for (int x = tx - 2; x <= tx + 2 + (gate ? 1 : 0); x++)
            for (int z = tz - 2; z <= tz + 2; z++) {
                boolean edge = x == tx - 2 || x == tx + 2 + (gate ? 1 : 0) || Math.abs(z - tz) == 2;
                for (int y = Math.min(0, H(x, z) - base); y <= 0; y++) set(x, base + y, z, Blocks.DEEPSLATE_BRICKS);
                for (int y = 1; y <= h; y++) set(x, base + y, z, edge || y == h ? (y <= 2 ? Blocks.DEEPSLATE_BRICKS.defaultBlockState() : wallStone())
                        : Blocks.AIR.defaultBlockState());
                if (edge && (x + z) % 2 == 0) set(x, base + h + 1, z, Blocks.STONE_BRICKS);
            }
        for (int k = 0; k < 3; k++)
            for (int x = tx - 2 + k; x <= tx + 2 - k; x++)
                for (int z = tz - 2 + k; z <= tz + 2 - k; z++) set(x, base + h + 2 + k, z, Blocks.DEEPSLATE_TILES);
        set(tx, base + h + 5, tz, Blocks.LIGHTNING_ROD);
        set(tx, base + h - 1, tz, light(13));
        set(tx - 2, base + h - 3, tz, Blocks.AIR.defaultBlockState()); // seteira acesa
        set(tx, base + h + 1, tz, Blocks.LANTERN);
    }

    private void lamps() {
        for (double u = 6; u < MKT_U - MKT_R; u += 9) {
            double v = mainStreetV(u);
            for (int side = -1; side <= 1; side += 2) {
                int x = X0 + (int) Math.round(u), z = cz + (int) Math.round(v + side * 3.6);
                if (!air(x, g + 1, z)) continue;
                set(x, g + 1, z, Blocks.STONE_BRICK_WALL.defaultBlockState().setValue(BlockStateProperties.UP, true));
                set(x, g + 2, z, Blocks.DARK_OAK_FENCE);
                set(x, g + 3, z, Blocks.DARK_OAK_FENCE);
                lantern(x, g + 4, z, false);
            }
        }
        int[][] alley = {{84, -4}, {98, -4}, {108, -8}, {92, 14}, {106, 12}, {14, -16}, {40, -26}, {24, 16}, {34, 32}};
        for (int[] p : alley) {
            int x = X0 + p[0], z = cz + p[1];
            int h = H(x, z);
            if (!air(x, h + 1, z)) continue;
            set(x, h + 1, z, Blocks.DARK_OAK_FENCE);
            set(x, h + 2, z, Blocks.DARK_OAK_FENCE);
            lantern(x, h + 3, z, false);
        }
    }

    // ------------------------------------------------------------------ vida
    private void morador(Morador.Job job, double u, double v, int radius) {
        Morador mo = OhmEntities.MORADOR.get().create(level);
        if (mo == null) return;
        double x = X0 + u, z = cz + v;
        int y = H((int) Math.floor(x), (int) Math.floor(z)) + 1;
        mo.setup(job, rng.nextInt(), BlockPos.containing(x, y, z), radius);
        mo.moveTo(x, y, z, rng.nextFloat() * 360f, 0);
        level.addFreshEntity(mo);
    }

    private void animal(EntityType<? extends Mob> type, double x, double y, double z) {
        Mob a = type.create(level);
        if (a == null) return;
        a.moveTo(x, y, z, rng.nextFloat() * 360f, 0);
        a.setPersistenceRequired();
        level.addFreshEntity(a);
    }

    private void people() {
        // Patrulha do portão (por dentro), vigia na praça e guarda no templo.
        morador(Morador.Job.GUARDA, 4.5, -4.5, 0);
        morador(Morador.Job.GUARDA, 4.5, 4.5, 0);
        morador(Morador.Job.GUARDA, MKT_U - 6.5, MKT_V - 9.5, 0);
        morador(Morador.Job.GUARDA, TEMPLE_U - 3.5, TEMPLE_V + 3.5, 0);
        morador(Morador.Job.MERCADOR, MKT_U - 7.5, MKT_V - 4.5, 0);
        morador(Morador.Job.MERCADOR, MKT_U + 7.5, MKT_V + 7.5, 0);
        morador(Morador.Job.FERREIRO, FORGE_U + 3.5, FORGE_V + 2.5, 0);
        morador(Morador.Job.SACERDOTE, TEMPLE_U - 2.5, TEMPLE_V + 6.5, 0);
        morador(Morador.Job.MERCADOR, APO_U + 3.5, APO_V + 7.5, 0);
        double[][] walk = {{14, 1}, {30, 4}, {44, 7}, {58, 6}, {62, 14}, {72, 2}, {88, -2}, {100, 14}, {20, -20}, {46, -24}, {30, 28}};
        for (double[] w : walk) morador(Morador.Job.PASSANTE, w[0] + 0.5, w[1] + 0.5, 9);
        morador(Morador.Job.CRIANCA, MKT_U - 4.5, MKT_V + 3.5, 6);
        morador(Morador.Job.CRIANCA, MKT_U + 4.5, MKT_V - 2.5, 6);
        animal(EntityType.CAT, X0 + MKT_U - 9.5, g + 1, cz + MKT_V + 3.5);
        animal(EntityType.CAT, X0 + 30.5, g + 1, cz - 3.5);
        animal(EntityType.CHICKEN, X0 + 30.5, g + 1, cz + 30.5);
    }
}
