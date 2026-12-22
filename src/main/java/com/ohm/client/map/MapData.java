package com.ohm.client.map;

import com.mojang.blaze3d.platform.NativeImage;
import com.ohm.OhmMod;
import com.ohm.campaign.Layout;
import com.ohm.campaign.Region;
import com.ohm.client.ClientState;
import com.ohm.registry.OhmBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;

/**
 * Terreno já percorrido (0.9.1): uma cor e uma altura de passagem por bloco do vale, numa grade só. Lê no máximo um
 * pedaço de mundo por tick e apenas os que o jogo já carregou em volta do jogador; o mapa nunca pede terreno ao servidor.
 * O desenho fica no computador do jogador, num arquivo por mundo e personagem.
 */
public final class MapData {
    /** A grade cobre o vale inteiro com folga. Região nova fora dela: aumente W/H (o arquivo antigo é relido pela origem). */
    public static final int X0 = -128, Z0 = -128, W = 1024, H = 256;
    /** Altura de passagem: não visto e fechado (parede, água, cerca, abismo). */
    public static final byte UNKNOWN = -128, CLOSED = -127;
    private static final int REACH = 4, VERSION = 1;
    /** Tinta de cada superfície. O resto sai da cor de mapa do bloco, envelhecida. */
    private static final int ROAD = 0xC79A5B, ROOF = 0x7D4B38, WOOD = 0x5B6A3C, WATER = 0x4E6F7A;

    private static final byte[] walk = new byte[W * H];
    private static final boolean[] road = new boolean[W * H];
    private static NativeImage img;
    private static DynamicTexture tex;
    private static ResourceLocation id;
    private static final short[] height = new short[W * H];
    private static String key = "";
    private static boolean dirty;
    private static int turn;
    /** Muda a cada pedaço lido: rotas antigas sabem que o terreno ficou mais conhecido. */
    static int revision;

    private static Set<Block> roads;

    private MapData() {}

    static ResourceLocation texture() {
        if (tex == null) {
            tex = new DynamicTexture(W, H, false);
            img = tex.getPixels();
            img.fillRect(0, 0, W, H, 0);
            tex.upload();
            id = Minecraft.getInstance().getTextureManager().register("ohm_mapa", tex);
        }
        return id;
    }

    static int cell(int x, int z) { return x < X0 || z < Z0 || x >= X0 + W || z >= Z0 + H ? -1 : (z - Z0) * W + x - X0; }
    static byte walk(int c) { return walk[c]; }
    static boolean road(int c) { return road[c]; }

    // ------------------------------------------------------------------ leitura do terreno
    static void tick(Minecraft mc, String world) {
        open(world + "-" + mc.player.getUUID());
        if (key.isEmpty() || Region.of(mc.player.getX(), mc.player.getZ()) == Region.PATIO) return;
        ClientLevel lvl = mc.level;
        int side = REACH * 2 + 1, i = turn++ % (side * side);
        // Metade dos ticks relê o pedaço onde ele está e os vizinhos; a outra metade varre a borda.
        int dx, dz;
        if ((turn & 1) == 0) { int n = turn / 2 % 9; dx = n % 3 - 1; dz = n / 3 - 1; }
        else { dx = i % side - REACH; dz = i / side - REACH; }
        int cx = (mc.player.getBlockX() >> 4) + dx, cz = (mc.player.getBlockZ() >> 4) + dz;
        LevelChunk ch = lvl.getChunkSource().getChunk(cx, cz, false);
        if (ch != null && !ch.isEmpty()) read(lvl, ch);
        if (mc.player.tickCount % 1200 == 0) save();
    }

    private static void read(ClientLevel lvl, LevelChunk ch) {
        int x0 = ch.getPos().getMinBlockX(), z0 = ch.getPos().getMinBlockZ();
        if (cell(x0, z0) < 0 || cell(x0 + 15, z0 + 15) < 0) return;
        texture();
        boolean changed = false;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
            int c = cell(x0 + x, z0 + z);
            int top = ch.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            p.set(x0 + x, top, z0 + z);
            BlockState s = ch.getBlockState(p);
            boolean leaves = s.getBlock() instanceof LeavesBlock || s.is(BlockTags.LOGS) && top > Layout.GROUND + 2;
            int under = top;
            if (leaves) while (under > Layout.GROUND - 12 && (s.getBlock() instanceof LeavesBlock || s.is(BlockTags.LOGS) || s.isAir() || !s.blocksMotion())) s = ch.getBlockState(p.setY(--under));
            boolean way = roads().contains(s.getBlock()) && under < Layout.GROUND + 5 && (under == top || leaves);
            boolean roof = !leaves && !way && top > Layout.GROUND + 3 && !natural(s);
            int rgb;
            if (!s.getFluidState().isEmpty()) rgb = WATER;
            else if (way) rgb = ROAD;
            else if (roof) rgb = ROOF;
            else if (leaves) rgb = WOOD;
            else { MapColor m = s.getMapColor(lvl, p); rgb = m == MapColor.NONE ? 0x6B665B : aged(m.col); }
            // Relevo: a encosta que olha para o noroeste recebe luz.
            int n = cell(x0 + x - 1, z0 + z - 1), hn = n < 0 || img.getPixelRGBA(n % W, n / W) == 0 ? top : height[n];
            float k = 1 + Mth.clamp(top - hn, -3, 3) * (way ? 0.05f : 0.09f) + ((x0 + x) * 31 + (z0 + z) * 17 & 7) * 0.008f - 0.03f;
            int abgr = 0xFF000000 | ch(rgb, 0, k) << 16 | ch(rgb, 8, k) << 8 | ch(rgb, 16, k);
            byte w = passage(lvl, ch, p, x0 + x, z0 + z, top);
            height[c] = (short) top;
            if (img.getPixelRGBA(c % W, c / W) != abgr || walk[c] != w) {
                img.setPixelRGBA(c % W, c / W, abgr);
                walk[c] = w;
                road[c] = way;
                changed = true;
            }
        }
        if (!changed) return;
        dirty = true;
        revision++;
        tex.bind();
        img.upload(0, x0 - X0, z0 - Z0, x0 - X0, z0 - Z0, 16, 16, false, false);
    }

    private static int ch(int rgb, int shift, float k) { return Mth.clamp(Math.round((rgb >> shift & 255) * k), 0, 255); }

    /** Tinta gasta: metade da cor do bloco, metade pergaminho escurecido pela mesma luz. */
    private static int aged(int col) {
        int r = col >> 16 & 255, g = col >> 8 & 255, b = col & 255;
        float l = (r * 0.3f + g * 0.59f + b * 0.11f) / 255f;
        return (int) (r * 0.45f + 196 * l * 0.55f + 14) << 16 | (int) (g * 0.45f + 176 * l * 0.55f + 13) << 8 | (int) (b * 0.45f + 136 * l * 0.55f + 11);
    }

    private static boolean natural(BlockState s) {
        return s.is(BlockTags.DIRT) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.SAND) || s.is(Blocks.GRAVEL) || s.is(Blocks.MOSS_BLOCK)
                || s.is(OhmBlocks.AEVYR_SLATE.get()) || s.is(OhmBlocks.AEVYR_SLATE_MOSSY.get());
    }

    private static Set<Block> roads() {
        if (roads == null) roads = Set.of(OhmBlocks.WORN_COBBLE.get(), OhmBlocks.ROAD_GRAVEL.get(), Blocks.DIRT_PATH, Blocks.GRAVEL, Blocks.COBBLESTONE,
                Blocks.POLISHED_ANDESITE, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS);
        return roads;
    }

    /** Primeiro lugar em que dá para ficar de pé, de baixo para cima (assim o térreo vence o telhado). Relativo a GROUND. */
    private static byte passage(ClientLevel lvl, LevelChunk ch, BlockPos.MutableBlockPos p, int x, int z, int top) {
        int max = Math.min(top + 1, Layout.GROUND + 40);
        double floor = support(lvl, ch, p.set(x, Layout.GROUND - 5, z));
        for (int y = Layout.GROUND - 4; y <= max; y++) {
            double here = support(lvl, ch, p.set(x, y, z));
            if (floor == 1 && here <= 0.5 && support(lvl, ch, p.set(x, y + 1, z)) <= 0) {
                if (!ch.getBlockState(p.set(x, y, z)).getFluidState().isEmpty()) return CLOSED;
                return (byte) (y - Layout.GROUND);
            }
            floor = here;
        }
        return CLOSED;
    }

    /** 0 vazio ou porta, 0..0,5 dá para pisar em cima, 1 bloco cheio, 2 cerca, muro ou grade (não passa nem sustenta). */
    private static double support(ClientLevel lvl, LevelChunk ch, BlockPos p) {
        BlockState s = ch.getBlockState(p);
        Block b = s.getBlock();
        if (s.isAir() || b instanceof DoorBlock || b instanceof FenceGateBlock) return 0;
        if (b instanceof FenceBlock || b instanceof WallBlock || b instanceof IronBarsBlock) return 2;
        VoxelShape v = s.getCollisionShape(lvl, p);
        if (v.isEmpty()) return 0;
        double h = v.max(net.minecraft.core.Direction.Axis.Y);
        return h <= 0.5 ? h : h > 1 ? 2 : 1;
    }

    // ------------------------------------------------------------------ arquivo
    private static Path file() { return Minecraft.getInstance().gameDirectory.toPath().resolve("ohm-mapa").resolve(key + ".dat"); }

    private static void open(String want) {
        if (want.equals(key) || want.startsWith("-")) return;
        close();
        key = want;
        try {
            if (!Files.exists(file())) return;
            CompoundTag t = NbtIo.readCompressed(file(), NbtAccounter.create(64L << 20));
            int x0 = t.getInt("x0"), z0 = t.getInt("z0"), w = t.getInt("w"), h = t.getInt("h");
            int[] col = t.getIntArray("cor");
            byte[] pass = t.getByteArray("passo"), way = t.getByteArray("via"), tall = t.getByteArray("alto");
            if (t.getInt("versao") != VERSION || w <= 0 || col.length != w * h || pass.length != w * h || way.length != w * h || tall.length != w * h) return;
            texture();
            for (int i = 0; i < col.length; i++) {
                int c = cell(x0 + i % w, z0 + i / w);
                if (c < 0) continue;
                img.setPixelRGBA(c % W, c / W, col[i]);
                walk[c] = pass[i];
                road[c] = way[i] != 0;
                height[c] = (short) (tall[i] + Layout.GROUND);
            }
            tex.upload();
            revision++;
        } catch (Exception e) {
            OhmMod.LOGGER.warn("[OHM] mapa ilegível, começando outro: {}", e.toString());
        }
    }

    static void save() {
        if (!dirty || key.isEmpty() || img == null) return;
        dirty = false;
        int[] col = new int[W * H];
        byte[] way = new byte[W * H], tall = new byte[W * H];
        for (int i = 0; i < col.length; i++) {
            col[i] = img.getPixelRGBA(i % W, i / W);
            way[i] = (byte) (road[i] ? 1 : 0);
            tall[i] = (byte) Mth.clamp(height[i] - Layout.GROUND, -128, 127);
        }
        CompoundTag t = new CompoundTag();
        t.putInt("versao", VERSION);
        t.putInt("x0", X0);
        t.putInt("z0", Z0);
        t.putInt("w", W);
        t.putInt("h", H);
        t.putIntArray("cor", col);
        t.putByteArray("passo", walk.clone());
        t.putByteArray("via", way);
        t.putByteArray("alto", tall);
        Path f = file();
        net.minecraft.Util.ioPool().execute(() -> {
            try {
                Files.createDirectories(f.getParent());
                Path tmp = f.resolveSibling(f.getFileName() + ".tmp");
                NbtIo.writeCompressed(t, tmp);
                Files.move(tmp, f, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception e) {
                OhmMod.LOGGER.warn("[OHM] não foi possível gravar o mapa: {}", e.toString());
            }
        });
    }

    /** Saída do mundo: grava e apaga a folha. O próximo mundo começa em branco até o arquivo dele ser lido. */
    static void close() {
        save();
        key = "";
        dirty = false;
        Arrays.fill(walk, UNKNOWN);
        Arrays.fill(road, false);
        Arrays.fill(height, (short) Layout.GROUND);
        if (img != null) { img.fillRect(0, 0, W, H, 0); tex.upload(); }
        revision++;
    }

    static boolean ready() { return ClientState.inCampaign() && !key.isEmpty(); }
}
