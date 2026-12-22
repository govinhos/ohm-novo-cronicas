package com.ohm.campaign;

import com.ohm.OhmMod;
import com.ohm.entity.Survivor;
import net.minecraft.world.phys.Vec3;
import com.ohm.registry.OhmBlocks;
import com.ohm.registry.OhmEntities;
import com.ohm.registry.OhmItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Random;

/**
 * Monta o percurso do Capítulo Zero na primeira entrada (uma vez por mundo).
 * Módulos: terreno e estrada, floresta antiga, interior da carroça, destroços do acidente,
 * passagem do Rastejante, clareira e a Agulha Aethari (marco visível acima das copas).
 */
public final class SceneBuilder {
    public static final int SCENE_VERSION = 10; // 0.8.0: traçado 9 só em mundo novo; 9 // 0.6.4: traçado 8 nos mundos novos (antigos só completam as fogueiras)
    // 7 // 0.6.2: traçado 7 (estrada longa, Agulha ativada pela estrela, Havenfall murada)
    /** Semente da Agulha: a do servidor e as placas que o cliente mostra na queda são a mesma forma. */
    public static final long NEEDLE_SEED = 7L;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private final ServerLevel level;
    private final Random rng = new Random(0xAE7A_2026L);
    private final BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
    private int placed;

    private SceneBuilder(ServerLevel level) {
        this.level = level;
    }

    /** Constrói se ainda não existe. Retorna o tempo gasto em ms (0 se já pronto). */
    public static long ensure(ServerLevel level) {
        State st = state(level);
        if (st.version == 0 && !st.layoutSet) { // mundo novo: traçado mais recente; a Agulha nasce no toque da estrela
            st.layout = Layout.LATEST;
            st.outer = 0; // o relevo em volta do vale cresce aos poucos (Outland)
            st.needle = false;
            st.layoutSet = true;
            st.setDirty();
        }
        Layout.use(st.layout);
        if (st.version >= SCENE_VERSION) {
            return 0;
        }
        long t0 = System.nanoTime();
        SceneBuilder b = new SceneBuilder(level);
        int city = 0;
        if (st.version >= 1 && st.version < 6) {
            OhmMod.LOGGER.warn("[OHM] Este mundo foi criado antes da 0.6.0 (estrada antiga). Comece um Novo Jogo para ver a estrada em S e a mata nova.");
        }
        if (st.version >= 1) {
            // Mundo antigo: mantém o traçado 6, a Agulha e as construções do jogador; só completa o que faltava.
            if (st.version == 1) b.havenfall(); // mundo da 0.1.0: acrescenta o portão de Havenfall
            if (st.version < 4) { st.wreck = true; b.migrate4(); } // destroço antigo já existe
            else if (st.version < 5) b.reseatTess(); // 0.4.x: Tess parecia de pé sobre o banco
            if (st.version < 6) {
                HavenfallBuilder hb = new HavenfallBuilder(level); // mundos antigos: acrescenta a cidade
                hb.build();
                city = hb.placed;
            }
        } else {
            b.build();
            city = Havenfall.build(level);
        }
        Rest.placeFires(level);
        b.placed += city;
        st.version = SCENE_VERSION;
        st.setDirty();
        long ms = (System.nanoTime() - t0) / 1_000_000;
        OhmMod.LOGGER.info("[OHM] Cenário de Eldhollow montado: {} blocos em {} ms (traçado {})", b.placed, ms, st.layout);
        return ms;
    }

    static State state(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(State::new, State::load), "ohm_cena");
    }

    /** Traçado salvo do mundo (6 antigo, 7 novo); usado para avisar o cliente. */
    public static int layout(ServerLevel level) {
        return state(level).layout;
    }

    /**
     * Ativa a Agulha uma vez por mundo (doc 008 §2): o chão da clareira já foi preparado em {@link #clearing()};
     * a estrutura só passa a existir no instante em que a estrela toca a base. Pular ou recarregar cai aqui
     * de novo e não duplica nada.
     */
    public static void activateNeedle(ServerLevel level) {
        State st = state(level);
        if (st.needle) return;
        st.needle = true;
        st.setDirty();
        SceneBuilder b = new SceneBuilder(level);
        b.needle();
        OhmMod.LOGGER.info("[OHM] Agulha ativada pela queda da estrela ({} blocos)", b.placed);
    }

    // ------------------------------------------------------------------ util
    private void set(int x, int y, int z, BlockState s) {
        level.setBlock(m.set(x, y, z), s, FLAGS);
        placed++;
    }

    private void set(int x, int y, int z, Block b) {
        set(x, y, z, b.defaultBlockState());
    }

    private BlockState get(int x, int y, int z) {
        return level.getBlockState(m.set(x, y, z));
    }

    private int surface(int x, int z) {
        return Layout.terrain(x, z);
    }

    private void build() {
        for (int cx = Layout.MIN_X >> 4; cx <= Layout.MAX_X >> 4; cx++) {
            for (int cz = -Layout.band() >> 4; cz <= Layout.band() >> 4; cz++) {
                level.getChunk(cx, cz, ChunkStatus.FULL, true);
            }
        }
        terrain();
        road();
        pass();
        clearing();
        if (Layout.VERSION >= 9) {
            covers();
            overlook();
        }
        if (Layout.VERSION < 7) needle(); // traçado 7: a Agulha nasce na queda (activateNeedle)
        forest();
        undergrowth();
        waystones();
        interior();
        bossFissure();
        if (Layout.VERSION < 7) havenfall(); // traçado 7: a vila murada tem o próprio portão
        riderTess(); // o destroço só nasce depois do tombamento (ver wreck)
        animals();
    }

    /** Pequenos animais da mata (0.6.0): coelhos e raposas longe da estrada, presos ao cenário. */
    private void animals() {
        for (int i = 0; i < 14; i++) {
            int x = Layout.MIN_X + 30 + rng.nextInt(Layout.MAX_X - Layout.MIN_X - 60);
            int side = rng.nextBoolean() ? 1 : -1;
            int z = (int) Math.round(Layout.roadZ(x) + side * (9 + rng.nextInt(20)));
            int y = surface(x, z) + 1;
            if (!get(x, y, z).isAir() || !get(x, y + 1, z).isAir()) continue;
            net.minecraft.world.entity.Mob mob = (i % 4 == 3 ? net.minecraft.world.entity.EntityType.FOX : net.minecraft.world.entity.EntityType.RABBIT).create(level);
            if (mob == null) continue;
            mob.moveTo(x + 0.5, y, z + 0.5, rng.nextFloat() * 360, 0);
            mob.setPersistenceRequired();
            level.addFreshEntity(mob);
        }
    }

    /** Mundos até a 0.3.x: o destroço já existe; troca o passageiro do interior e tira os NPCs antigos. */
    private void migrate4() {
        for (Survivor sv : level.getEntitiesOfClass(Survivor.class, new net.minecraft.world.phys.AABB(
                Layout.MIN_X, 0, Layout.MIN_Z, Layout.MAX_X, 200, Layout.MAX_Z))) {
            if (sv.role() == Survivor.Role.HALE_RIDE || sv.role() == Survivor.Role.HALE) sv.discard();
        }
        riderTess();
        spawn(Survivor.Role.HALE, false, Layout.HALE_WRECK, 270);
    }

    /** Constrói o destroço, o baú e os sobreviventes (uma vez), no instante em que a carroça tomba. */
    public static void wreck(ServerLevel level) {
        State st = state(level);
        activateNeedle(level); // a estrela já tocou o chão quando a carroça tomba
        if (st.wreck) return;
        st.wreck = true;
        st.setDirty();
        SceneBuilder b = new SceneBuilder(level);
        b.crash();
        b.spawn(Survivor.Role.TESSA, true, Layout.TESSA, 200);
        b.spawn(Survivor.Role.HALE, false, Layout.HALE_WRECK, 270);
        b.spawn(Survivor.Role.FERIDO, true, Layout.INJURED, 90);
        OhmMod.LOGGER.info("[OHM] Destroço montado após o tombamento ({} blocos)", b.placed);
    }

    // ------------------------------------------------------------------ terreno
    private void terrain() {
        for (int x = Layout.MIN_X; x <= Layout.MAX_X; x++) {
            for (int z = -Layout.band(); z <= Layout.band(); z++) {
                int h = surface(x, z);
                for (int y = Layout.GROUND - 1; y <= h; y++) {
                    set(x, y, z, y == h ? topSoil(x, z) : Blocks.DIRT.defaultBlockState());
                }
            }
        }
    }

    private BlockState topSoil(int x, int z) {
        double n = Math.sin(x * 0.37 + z * 0.11) + Math.sin(z * 0.29 - x * 0.07);
        if (n > 1.25) {
            return Blocks.PODZOL.defaultBlockState();
        }
        if (n < -1.4) {
            return Blocks.MOSS_BLOCK.defaultBlockState();
        }
        return OhmBlocks.FOREST_LOAM.get().defaultBlockState();
    }

    /**
     * Estrada da caravana (0.6.0): sulcos fundos das rodas, terra compactada com marcas de casco no meio,
     * cascalho irregular, pedras meio enterradas, poças nos sulcos e capim invadindo as margens.
     */
    private void road() {
        BlockState rut = OhmBlocks.RUT_EARTH.get().defaultBlockState();
        BlockState packed = OhmBlocks.PACKED_EARTH.get().defaultBlockState();
        BlockState gravel = OhmBlocks.ROAD_GRAVEL.get().defaultBlockState();
        for (int x = Layout.MIN_X + 20; x <= Layout.MAX_X; x++) {
            double cz = Layout.roadZ(x);
            for (int z = (int) Math.floor(cz - 4); z <= (int) Math.ceil(cz + 4); z++) {
                double d = Math.abs(z - cz);
                int y = Layout.GROUND - 1;
                if (d <= 2.4) {
                    for (int yy = y + 1; yy <= y + 4; yy++) {
                        set(x, yy, z, Blocks.AIR.defaultBlockState());
                    }
                    boolean inRut = Math.abs(d - 1.3) < 0.5;
                    double patch = Math.sin(x * 0.21 + z * 0.7) + Math.sin(x * 0.07);
                    BlockState s;
                    if (inRut) s = rut;
                    else if (patch > 1.1) s = gravel;
                    else if (d < 0.8) s = packed;                       // marcas de casco no meio
                    else s = rng.nextInt(6) == 0 ? Blocks.COARSE_DIRT.defaultBlockState()
                            : rng.nextInt(3) == 0 ? gravel : OhmBlocks.WORN_COBBLE.get().defaultBlockState();
                    set(x, y, z, s);
                    // Poças nos sulcos, nas partes baixas da curva.
                    if (inRut && rng.nextInt(26) == 0) set(x, y + 1, z, OhmBlocks.PUDDLE.get());
                } else if (d <= 3.6) {
                    // Margem: terra solta, pedras meio enterradas e capim tomando a beira.
                    int top = surface(x, z);
                    if (top <= y && rng.nextInt(3) == 0) set(x, y, z, Blocks.COARSE_DIRT.defaultBlockState());
                    if (rng.nextInt(17) == 0 && top <= y) set(x, y, z, OhmBlocks.AEVYR_SLATE_MOSSY.get());
                    if (rng.nextInt(4) == 0 && get(x, top + 1, z).isAir()) set(x, top + 1, z, rng.nextInt(5) == 0 ? Blocks.FERN : Blocks.SHORT_GRASS);
                }
            }
        }
        fences();
        tradeSigns();
    }

    /** Cercas antigas quebradas acompanhando trechos da estrada (com falhas e mourões caídos). */
    private void fences() {
        for (int x = -50; x < 130; x++) {
            if ((x / 22) % 3 == 1 || Math.abs(x - Layout.CRASH_X) < 14) continue;
            double cz = Layout.roadZ(x) + ((x / 66) % 2 == 0 ? 5.2 : -5.2);
            int z = (int) Math.round(cz);
            int y = surface(x, z) + 1;
            if (!get(x, y, z).isAir() || rng.nextInt(7) == 0) continue;   // falha na cerca
            if (x % 5 == 0) {
                set(x, y, z, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());   // mourão
                if (rng.nextInt(3) > 0) set(x, y + 1, z, Blocks.SPRUCE_FENCE);
            } else if (rng.nextInt(4) > 0) {
                set(x, y, z, Blocks.SPRUCE_FENCE);
            } else if (get(x, y - 1, z).isSolid()) {
                set(x, y, z, Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.TrapDoorBlock.HALF, net.minecraft.world.level.block.state.properties.Half.BOTTOM));   // tábua caída
            }
        }
    }

    /** Placas comerciais da Companhia nas curvas (voltadas para a estrada). */
    private void tradeSigns() {
        int[] xs = {-34, 30, 88, Layout.VERSION >= 7 ? 160 : 184};
        for (int x : xs) {
            double cz = Layout.roadZ(x);
            int z = (int) Math.round(cz - 4.6);
            int y = surface(x, z) + 1;
            set(x, y, z, OhmBlocks.TRADE_SIGN.get().defaultBlockState().setValue(OhmBlocks.Facing.FACING, Direction.SOUTH));
        }
    }

    // ------------------------------------------------------------------ floresta
    private boolean reserved(int x, int z) {
        double rz = Layout.roadZ(x);
        if (Math.abs(z - rz) < 7) {
            return true;
        }
        if (x > Layout.CLEARING_X - 12 && Mth.square(x - Layout.CLEARING_CENTER_X) + Mth.square(z - rz) < 30 * 30) {
            return true;
        }
        if (Math.abs(x - Layout.CRASH_X) < 10 && Math.abs(z - rz) < 12) {
            return true;
        }
        if (x > Layout.PASS_X - 14 && x < Layout.PASS_X + 20 && Math.abs(z - rz) < 16) return true; // passagem rochosa
        if (Layout.VERSION >= 9) {
            if (Mth.square(x - Layout.NEEDLE.getX()) + Mth.square(z - Layout.NEEDLE.getZ()) < 15 * 15) return true;
            if (onTrail(x, z, 6) || onLedges(x, z) || Layout.viewCorridor(x, z)) return true;
        }
        return fallCorridor(x, z);
    }

    private static boolean onTrail(int x, int z, double r) {
        return Layout.VERSION >= 9 && x > 215 && x < 282 && z < -2 && z > -47 && Layout.trail(x, z)[0] < r;
    }

    /** Volta do mirante até a fogueira, sem troncos no caminho. */
    private static boolean onLedges(int x, int z) {
        return x > 248 && x < 268 && z > -37 && z < 4;
    }

    /**
     * 0.7.0 (doc 015 §5): corredor de visão da queda, só em mundos novos (a mata só é plantada no build inicial;
     * saves antigos não perdem árvores e usam o plano alternativo validado). Liga o trecho da estrada onde a
     * carruagem está no recuo (5–9 s) à base da Agulha: sem troncos a menos de 10 blocos da linha, a lente baixa
     * enxerga o núcleo tocando o chão.
     */
    static boolean fallCorridor(int x, int z) {
        double ax = Layout.CRASH_X - 40, az = Layout.roadZ(ax);
        double bx = Layout.NEEDLE.getX() + 0.5, bz = Layout.NEEDLE.getZ() + 0.5;
        double dx = bx - ax, dz = bz - az, len2 = dx * dx + dz * dz;
        double t = Mth.clamp(((x - ax) * dx + (z - az) * dz) / len2, 0, 1);
        double px = ax + dx * t - x, pz = az + dz * t - z;
        return px * px + pz * pz < 10 * 10;
    }

    private void forest() {
        for (int gx = Layout.MIN_X + 4; gx < Layout.MAX_X - 4; gx += 9) {
            for (int gz = 4 - Layout.band(); gz < Layout.band() - 4; gz += 9) {
                int x = gx + rng.nextInt(6) - 3, z = gz + rng.nextInt(6) - 3;
                if (reserved(x, z) || rng.nextInt(10) < 2) {
                    continue;
                }
                double dRoad = Math.abs(z - Layout.roadZ(x));
                if (dRoad < 34 && rng.nextInt(100) < 45) {
                    copperTree(x, surface(x, z) + 1, z);     // a árvore característica de Eldhollow
                    continue;
                }
                boolean giant = dRoad < 18 && rng.nextInt(3) == 0;
                giantTree(x, surface(x, z) + 1, z, giant);
            }
        }
    }

    private void giantTree(int x, int y, int z, boolean ancient) {
        int w = ancient ? 3 : 2;
        int h = ancient ? 22 + rng.nextInt(7) : 14 + rng.nextInt(7);
        BlockState bark = OhmBlocks.ANCIENT_BARK.get().defaultBlockState();
        for (int dy = -1; dy < h; dy++) {
            for (int dx = 0; dx < w; dx++) {
                for (int dz = 0; dz < w; dz++) {
                    set(x + dx, y + dy, z + dz, bark);
                }
            }
        }
        // Raízes expostas: contrafortes em cada face, descendo em degrau.
        for (Direction d : Direction.Plane.HORIZONTAL) {
            int len = 2 + rng.nextInt(ancient ? 3 : 2);
            for (int i = 1; i <= len; i++) {
                int rx = x + (w - 1) / 2 + d.getStepX() * (i + (d.getStepX() > 0 ? w - 1 - (w - 1) / 2 : (w - 1) / 2));
                int rz = z + (w - 1) / 2 + d.getStepZ() * (i + (d.getStepZ() > 0 ? w - 1 - (w - 1) / 2 : (w - 1) / 2));
                int top = len - i;
                for (int yy = -1; yy <= top; yy++) {
                    set(rx, y + yy, rz, bark.setValue(RotatedPillarBlock.AXIS, d.getAxis()));
                }
            }
        }
        // Galhos e copa em camadas.
        int cy = y + h;
        double cxm = x + (w - 1) / 2.0, czm = z + (w - 1) / 2.0;
        int r = ancient ? 7 : 5;
        canopyBlob(cxm, cy, czm, r, 3);
        for (int i = 0; i < (ancient ? 4 : 3); i++) {
            double a = rng.nextDouble() * Math.PI * 2;
            int len = r - 1;
            int by = cy - 3 - rng.nextInt(4);
            for (int s = 1; s <= len; s++) {
                int bx = (int) Math.round(cxm + Math.cos(a) * s), bz = (int) Math.round(czm + Math.sin(a) * s);
                set(bx, by + s / 3, bz, bark.setValue(RotatedPillarBlock.AXIS, Math.abs(Math.cos(a)) > 0.7 ? Direction.Axis.X : Direction.Axis.Z));
            }
            canopyBlob(cxm + Math.cos(a) * len, by + len / 3.0 + 1, czm + Math.sin(a) * len, r - 2, 2);
        }
    }

    /**
     * Árvore-cobre de Eldhollow (0.6.0): tronco inclinado que afina, raízes expostas, galhos longos que sobem
     * em degrau e copas achatadas em camadas de folhas cor de cobre. A silhueta é de guarda-chuvas sobrepostos,
     * reconhecível de longe contra o céu.
     */
    private void copperTree(int x, int y, int z) {
        BlockState bark = OhmBlocks.COPPER_BARK.get().defaultBlockState();
        int h = 12 + rng.nextInt(10);
        double leanA = rng.nextDouble() * Math.PI * 2, lean = 0.12 + rng.nextDouble() * 0.18;
        double tx = x, tz = z;
        int thick = h > 17 ? 2 : 1;
        for (int dy = -1; dy < h; dy++) {
            if (dy > 2) {
                tx += Math.cos(leanA) * lean;
                tz += Math.sin(leanA) * lean;
            }
            int w = dy < h * 0.55 ? thick : 1;
            for (int ax = 0; ax < w; ax++) {
                for (int az = 0; az < w; az++) {
                    set((int) Math.round(tx) + ax, y + dy, (int) Math.round(tz) + az, bark);
                }
            }
        }
        // Raízes expostas que arqueiam e mergulham no solo.
        for (int i = 0; i < 4 + rng.nextInt(2); i++) {
            double a = i * Math.PI / 2 + rng.nextDouble() * 0.8;
            int len = 2 + rng.nextInt(3);
            for (int s = 1; s <= len; s++) {
                int rx = (int) Math.round(x + Math.cos(a) * s), rz = (int) Math.round(z + Math.sin(a) * s);
                int ry = y + (s == 1 ? 1 : 0) - (s == len ? 1 : 0);
                set(rx, ry, rz, bark.setValue(RotatedPillarBlock.AXIS, Math.abs(Math.cos(a)) > 0.7 ? Direction.Axis.X : Direction.Axis.Z));
                if (s == 2 && rng.nextInt(2) == 0) set(rx, ry + 1, rz, Blocks.MOSS_CARPET);
            }
        }
        int topX = (int) Math.round(tx), topZ = (int) Math.round(tz), topY = y + h;
        // Copa principal e três ou quatro galhos com camadas.
        flatCanopy(topX + 0.5, topY, topZ + 0.5, 5 + rng.nextInt(2));
        int branches = 3 + rng.nextInt(2);
        for (int i = 0; i < branches; i++) {
            double a = leanA + Math.PI * 0.4 + i * (Math.PI * 2 / branches) + rng.nextDouble() * 0.6;
            int by = y + (int) (h * (0.5 + 0.3 * rng.nextDouble()));
            double fx = x + (tx - x) * (by - y) / (double) h, fz = z + (tz - z) * (by - y) / (double) h;
            int len = 3 + rng.nextInt(4);
            double bx = fx, bz = fz;
            for (int s = 1; s <= len; s++) {
                bx = fx + Math.cos(a) * s;
                bz = fz + Math.sin(a) * s;
                set((int) Math.round(bx), by + s / 2, (int) Math.round(bz),
                        bark.setValue(RotatedPillarBlock.AXIS, Math.abs(Math.cos(a)) > 0.7 ? Direction.Axis.X : Direction.Axis.Z));
            }
            flatCanopy(bx + 0.5, by + len / 2 + 1, bz + 0.5, 3 + rng.nextInt(2));
        }
    }

    /** Copa achatada (raio r, uma camada e meia de altura) de folhas de cobre, com fios pendentes. */
    private void flatCanopy(double cx, double cy, double cz, int r) {
        BlockState leaves = OhmBlocks.COPPER_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        for (int x = (int) (cx - r); x <= cx + r; x++) {
            for (int z = (int) (cz - r); z <= cz + r; z++) {
                for (int y = (int) cy - 1; y <= cy + 1; y++) {
                    double dy = (y - cy) / 1.4;
                    double d = Mth.square((x - cx) / r) + Mth.square((z - cz) / r) + dy * dy * 1.2 + (y > cy ? 0.35 : 0);
                    if (d < 1 - rng.nextDouble() * 0.22 && get(x, y, z).isAir()) {
                        set(x, y, z, leaves);
                        if (y == (int) cy - 1 && rng.nextInt(14) == 0) vineDown(x, y - 1, z);
                    }
                }
            }
        }
    }

    private void canopyBlob(double cx, double cy, double cz, int r, int hr) {
        BlockState leaves = OhmBlocks.CANOPY_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        for (int x = (int) (cx - r); x <= cx + r; x++) {
            for (int z = (int) (cz - r); z <= cz + r; z++) {
                for (int y = (int) (cy - hr); y <= cy + hr; y++) {
                    double d = Mth.square((x - cx) / r) + Mth.square((z - cz) / r) + Mth.square((y - cy) / (hr + 0.5));
                    if (d < 1 - rng.nextDouble() * 0.18 && get(x, y, z).isAir()) {
                        set(x, y, z, leaves);
                        if (y == (int) (cy - hr) && rng.nextInt(9) == 0) {
                            vineDown(x, y - 1, z);
                        }
                    }
                }
            }
        }
    }

    private void vineDown(int x, int y, int z) {
        int len = 2 + rng.nextInt(6);
        for (int i = 0; i < len; i++) {
            if (!get(x, y - i, z).isAir()) {
                return;
            }
            set(x, y - i, z, Blocks.VINE.defaultBlockState().setValue(VineBlock.UP, true));
        }
    }

    private void undergrowth() {
        BlockState lume = OhmBlocks.LUME_BLOOM.get().defaultBlockState();
        for (int x = Layout.MIN_X; x <= Layout.MAX_X; x++) {
            for (int z = -Layout.band(); z <= Layout.band(); z++) {
                double d = Math.abs(z - Layout.roadZ(x));
                if (d < 3.5 || onTrail(x, z, 2.4)) {
                    continue;
                }
                int y = surface(x, z) + 1;
                if (!get(x, y, z).isAir() || !get(x, y - 1, z).isSolid()) {
                    continue;
                }
                int roll = rng.nextInt(100);
                if (roll < 7) {
                    set(x, y, z, Blocks.FERN);
                } else if (roll < 9 && get(x, y + 1, z).isAir()) {
                    set(x, y, z, Blocks.LARGE_FERN.defaultBlockState());
                    set(x, y + 1, z, Blocks.LARGE_FERN.defaultBlockState().setValue(net.minecraft.world.level.block.DoublePlantBlock.HALF,
                            net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
                } else if (roll < 13) {
                    set(x, y, z, Blocks.SHORT_GRASS);
                } else if (d < 7 && roll < 16 && (x / 6) % 3 != 0) {
                    // Lumes acompanham a beira da estrada: trilha luminosa até a clareira.
                    set(x, y, z, lume);
                } else if (roll < 18) {
                    set(x, y, z, OhmBlocks.ELD_FLOWER.get());                       // flor pequena de Eldhollow
                } else if (roll < 20 && d > 6) {
                    set(x, y, z, rng.nextInt(3) == 0 ? OhmBlocks.MOSS_MUSHROOM.get()
                            : rng.nextBoolean() ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM);
                } else if (roll < 24 && d > 5) {
                    set(x, y, z, Blocks.MOSS_CARPET);
                } else if (roll == 98 && d > 9 && rng.nextInt(3) == 0) {
                    fallenLog(x, y, z);
                } else if (roll == 99 && d > 8) {
                    boulder(x, y - 1, z, 1 + rng.nextInt(2));
                }
            }
        }
    }

    /** Tronco caído com musgo por cima e cogumelos nas pontas. */
    private void fallenLog(int x, int y, int z) {
        boolean alongX = rng.nextBoolean();
        int len = 4 + rng.nextInt(4);
        BlockState bark = (rng.nextBoolean() ? OhmBlocks.COPPER_BARK : OhmBlocks.ANCIENT_BARK).get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, alongX ? Direction.Axis.X : Direction.Axis.Z);
        for (int i = 0; i < len; i++) {
            int lx = alongX ? x + i : x, lz = alongX ? z : z + i;
            if (Math.abs(lz - Layout.roadZ(lx)) < 4 || !get(lx, y, lz).canBeReplaced()) return;
            set(lx, y, lz, bark);
            if (get(lx, y + 1, lz).isAir() && rng.nextInt(3) > 0) set(lx, y + 1, lz, Blocks.MOSS_CARPET);
        }
        int ex = alongX ? x + len : x, ez = alongX ? z : z + len;
        if (get(ex, y, ez).isAir()) set(ex, y, ez, OhmBlocks.MOSS_MUSHROOM.get());
    }

    private void boulder(int x, int y, int z, int r) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = 0; dy <= r; dy++) {
                    if (dx * dx + dz * dz + dy * dy * 2 <= r * r + 1) {
                        set(x + dx, y + dy, z + dz, (dy == r || rng.nextBoolean() ? OhmBlocks.AEVYR_SLATE_MOSSY : OhmBlocks.AEVYR_SLATE).get());
                        if (dy == r && get(x + dx, y + dy + 1, z + dz).isAir() && rng.nextBoolean()) {
                            set(x + dx, y + dy + 1, z + dz, Blocks.MOSS_CARPET);
                        }
                    }
                }
            }
        }
    }

    /** Marcos de estrada: pedras com lanterna a cada 26 blocos (leitura de caminho à noite). */
    private void waystones() {
        for (int x = -40; x < Layout.PASS_X + 50; x += 26) {
            if (Math.abs(x - Layout.CRASH_X) < 8 || (x > Layout.PASS_X - 14 && x < Layout.PASS_X + 20)) {
                continue;
            }
            int z = (int) Math.round(Layout.roadZ(x) + ((x / 26) % 2 == 0 ? 3.6 : -3.6));
            int y = surface(x, z) + 1;
            set(x, y, z, OhmBlocks.AEVYR_SLATE_MOSSY.get());
            set(x, y + 1, z, OhmBlocks.AEVYR_SLATE.get());
            set(x, y + 2, z, Blocks.SPRUCE_FENCE);
            set(x, y + 3, z, Blocks.LANTERN);
        }
    }

    // ------------------------------------------------------------------ passagem rochosa
    private void pass() {
        int p0 = (int) Layout.PASS_X - 14, p1 = (int) Layout.PASS_X + 20, pc = (int) Layout.PASS_X + 3;
        for (int x = p0; x <= p1; x++) {
            double cz = Layout.roadZ(x);
            double narrow = 1 - Math.abs(x - pc) / 17.0; // 1 no centro da passagem
            double half = 4.2 + (1 - narrow) * 6; // meia-largura livre
            for (int side = -1; side <= 1; side += 2) {
                for (int k = 0; k < 9; k++) {
                    int z = (int) Math.round(cz + side * (half + k));
                    int base = surface(x, z);
                    int top = Layout.GROUND + (int) Math.round(narrow * (5 + 3 * Math.sin(x * 0.7 + k))) + (k > 2 ? 1 : 0);
                    for (int y = base; y <= top; y++) {
                        boolean face = k == 0;
                        Block b = face ? (rng.nextInt(5) == 0 ? OhmBlocks.FISSURE_ROCK.get() : OhmBlocks.AEVYR_SLATE.get())
                                : (y == top ? OhmBlocks.AEVYR_SLATE_MOSSY.get() : OhmBlocks.AEVYR_SLATE.get());
                        set(x, y, z, b);
                    }
                }
            }
        }
        // Fenda: abertura escura com veios de sílex, de onde sai o Rastejante.
        int fx = (int) Layout.FISSURE.x, fz = (int) Layout.FISSURE.z;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 3; dz++) {
                for (int dy = 0; dy <= 2; dy++) {
                    set(fx + dx, Layout.GROUND + dy, fz + dz, Blocks.AIR.defaultBlockState());
                }
                set(fx + dx, Layout.GROUND - 1, fz + dz, OhmBlocks.FISSURE_ROCK.get());
            }
        }
        for (int dz = -2; dz <= 4; dz++) {
            for (int dy = -1; dy <= 3; dy++) {
                for (int dx = -3; dx <= 3; dx += 6) {
                    set(fx + dx, Layout.GROUND + dy, fz + dz, rng.nextInt(3) == 0 ? OhmBlocks.SILEX_VEIN.get() : OhmBlocks.FISSURE_ROCK.get());
                }
            }
            for (int dx = -3; dx <= 3; dx++) {
                set(fx + dx, Layout.GROUND + 3, fz + dz, OhmBlocks.FISSURE_ROCK.get());
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -1; dy <= 3; dy++) {
                set(fx + dx, Layout.GROUND + dy, fz + 4, OhmBlocks.SILEX_VEIN.get());
            }
        }
    }

    // ------------------------------------------------------------------ clareira e marco
    private void clearing() {
        if (Layout.VERSION >= 9) { arena(); return; }
        int cc = (int) Layout.CLEARING_CENTER_X;
        for (int x = cc - 28; x <= cc + 32; x++) {
            double cz = Layout.roadZ(x);
            for (int z = (int) cz - 30; z <= cz + 30; z++) {
                double d = Math.sqrt(Mth.square(x - cc) + Mth.square(z - cz));
                if (d > 28) {
                    continue;
                }
                int h = Layout.GROUND - 1;
                for (int y = h + 1; y <= h + 6; y++) {
                    set(x, y, z, Blocks.AIR.defaultBlockState());
                }
                set(x, h, z, d < 9 + rng.nextInt(3) ? OhmBlocks.WORN_COBBLE.get().defaultBlockState() : topSoil(x, z));
                if (d > 10 && rng.nextInt(14) == 0) {
                    set(x, h + 1, z, OhmBlocks.LUME_BLOOM.get());
                } else if (d > 10 && rng.nextInt(9) == 0) {
                    set(x, h + 1, z, Blocks.SHORT_GRASS);
                }
            }
        }
    }

    /**
     * 0.8.0 (doc 018 §3): arena própria. Disco central de laje gasta sem nada para prender o pé (raio 14), anel de terra
     * com mato baixo até 28 e o chão nivelado até a base da Agulha, no fundo. O desenho do piso só usa blocos cheios:
     * três anéis finos apontam as distâncias (o pulso alcança 10).
     */
    private void arena() {
        int cc = (int) Layout.CLEARING_CENTER_X, cz = (int) Layout.arenaZ(), h = Layout.GROUND - 1;
        BlockPos nd = Layout.NEEDLE;
        for (int x = cc - 29; x <= nd.getX() + 14; x++) {
            for (int z = cz - 29; z <= cz + 29; z++) {
                double d = Math.hypot(x - cc, z - cz), dn = Math.hypot(x - nd.getX(), z - nd.getZ());
                if (d > 28 && dn > 13) continue;
                for (int y = h + 1; y <= h + 8; y++) set(x, y, z, Blocks.AIR.defaultBlockState());
                BlockState floor;
                if (d <= Layout.ARENA_FREE + rng.nextDouble() * 1.5) {
                    boolean ring = Math.abs(d - 5) < 0.55 || Math.abs(d - 10) < 0.55;
                    floor = (ring ? OhmBlocks.ARENA_SLAB : rng.nextInt(9) == 0 ? OhmBlocks.AEVYR_SLATE_MOSSY : OhmBlocks.WORN_COBBLE).get().defaultBlockState();
                } else floor = topSoil(x, z);
                set(x, h, z, floor);
                if (d > Layout.ARENA_FREE + 2 && dn > 9) {
                    if (rng.nextInt(16) == 0) set(x, h + 1, z, OhmBlocks.LUME_BLOOM.get());
                    else if (rng.nextInt(8) == 0) set(x, h + 1, z, Blocks.SHORT_GRASS);
                }
            }
        }
    }

    /**
     * Quatro coberturas de pedra Aethari na borda do disco: 3 de largura por 4 de altura, atravessadas em relação ao
     * centro. Sobra bem mais que a largura do chefe entre elas, e nenhuma fica no eixo entrada–Agulha.
     */
    private void covers() {
        double cx = Layout.CLEARING_CENTER_X, cz = Layout.arenaZ();
        for (Vec3 c : Layout.covers()) {
            double a = Math.atan2(c.z - cz, c.x - cx), tx = -Math.sin(a), tz = Math.cos(a);
            for (double w = -1.5; w <= 1.5; w += 0.5) {
                for (double k = 0; k <= 0.8; k += 0.4) {
                    int x = Mth.floor(c.x + tx * w + Math.cos(a) * k), z = Mth.floor(c.z + tz * w + Math.sin(a) * k);
                    int top = Math.abs(w) > 1 ? 2 : 3;
                    for (int dy = 0; dy <= top; dy++) {
                        set(x, Layout.GROUND + dy, z, (dy == 1 && Math.abs(w) < 1 ? OhmBlocks.AETHARI_CARVED
                                : dy == top && rng.nextInt(3) == 0 ? OhmBlocks.AEVYR_SLATE_MOSSY : OhmBlocks.AETHARI_STONE).get());
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ Trilha do Mirante (0.8.0, doc 018 §7)
    /** Piso da trilha, encosta de pedra, carroça abandonada, sinais da Patrulha e o patamar da vista. */
    private void overlook() {
        for (int x = 215; x <= 282; x++) {
            for (int z = -46; z <= -4; z++) {
                int y = surface(x, z);
                double[] t = Layout.trail(x, z);
                double[] end = Layout.TRAIL[Layout.TRAIL.length - 1];
                boolean plat = Math.hypot(x - end[0], z - end[1]) <= 4.6;
                if (t[0] <= 2.3 || plat) {
                    for (int yy = y + 1; yy <= y + 4; yy++) set(x, yy, z, Blocks.AIR.defaultBlockState());
                    Block b = plat ? (rng.nextInt(4) == 0 ? OhmBlocks.AEVYR_SLATE_MOSSY.get() : OhmBlocks.AEVYR_SLATE.get())
                            : t[0] < 1.1 ? OhmBlocks.PACKED_EARTH.get() : rng.nextInt(3) == 0 ? Blocks.MOSS_BLOCK : Blocks.COARSE_DIRT;
                    set(x, y, z, b);
                } else {
                    // Encosta: onde o vizinho é bem mais baixo, aparece a rocha.
                    int low = Math.min(Math.min(surface(x + 1, z), surface(x - 1, z)), Math.min(surface(x, z + 1), surface(x, z - 1)));
                    for (int yy = Math.max(Layout.GROUND - 1, low); y - low >= 2 && yy <= y; yy++) {
                        set(x, yy, z, (yy == y || (yy + x / 3) % 4 == 0 ? OhmBlocks.AEVYR_SLATE_MOSSY : OhmBlocks.AEVYR_SLATE).get());
                    }
                }
            }
        }
        // Vegetação própria: abetos novos e samambaias altas (a estrada só tem árvore-cobre e gigantes).
        for (int i = 0; i < 46; i++) {
            int x = 217 + rng.nextInt(60), z = -45 + rng.nextInt(38);
            double d = Layout.trail(x, z)[0];
            if (d < 4 || d > 13 || onLedges(x, z) || Layout.viewCorridor(x, z)) continue;
            int y = surface(x, z) + 1;
            if (!get(x, y, z).isAir()) continue;
            sapling(x, y, z, 5 + rng.nextInt(5));
        }
        // Entrada: marco de pedra com a lanterna apagada da Patrulha e tábuas no chão.
        int ex = 245, ez = -7, ey = surface(ex, ez) + 1;
        set(ex, ey, ez, OhmBlocks.AEVYR_SLATE_MOSSY.get());
        set(ex, ey + 1, ez, OhmBlocks.AEVYR_SLATE_MOSSY.get());
        set(ex, ey + 2, ez, Blocks.SPRUCE_FENCE);
        set(ex, ey + 3, ez, Blocks.SOUL_LANTERN);
        // Carroça abandonada, tombada contra a encosta na segunda curva.
        BlockPos w = Mirante.wagon();
        int wx = w.getX(), wy = w.getY(), wz = w.getZ();
        for (int dx = -2; dx <= 2; dx++) {
            set(wx + dx, wy, wz, OhmBlocks.WAGON_PLANK.get());
            if (dx != 1) set(wx + dx, wy + 1, wz, OhmBlocks.WAGON_PLANK.get());
            if (Math.abs(dx) < 2) set(wx + dx, wy, wz - 1, dx == 0 ? OhmBlocks.WAGON_CANVAS_EMBLEM.get() : OhmBlocks.WAGON_CANVAS.get());
        }
        set(wx - 2, wy + 2, wz, OhmBlocks.WAGON_WHEEL.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
        set(wx + 3, wy, wz + 1, OhmBlocks.WAGON_WHEEL.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
        set(wx - 3, wy, wz + 1, Blocks.BARREL);
        set(wx + 1, wy + 1, wz, Blocks.VINE.defaultBlockState().setValue(VineBlock.SOUTH, true));
        // Acampamento da Patrulha: fogueira fria e troncos, no caminho entre a carroça e o patamar.
        BlockPos camp = Mirante.camp();
        set(camp.getX(), camp.getY(), camp.getZ(), Blocks.CAMPFIRE.defaultBlockState()
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT, false));
        set(camp.getX() + 2, camp.getY(), camp.getZ(), Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
        // Patamar: haste da lança cravada num monte de pedras, virada para a Agulha.
        BlockPos sp = Mirante.spear();
        set(sp.getX(), sp.getY(), sp.getZ(), OhmBlocks.AEVYR_SLATE_MOSSY.get());
        set(sp.getX(), sp.getY() + 1, sp.getZ(), Blocks.SPRUCE_FENCE);
        set(sp.getX(), sp.getY() + 2, sp.getZ(), Blocks.LIGHTNING_ROD);
        set(sp.getX() - 1, sp.getY(), sp.getZ() - 1, Blocks.LANTERN);
    }

    /** Abeto novo da encosta: tronco fino e saia de folhas em três camadas. */
    private void sapling(int x, int y, int z, int h) {
        BlockState leaf = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        for (int dy = 0; dy < h; dy++) set(x, y + dy, z, Blocks.SPRUCE_LOG);
        for (int dy = 2; dy <= h; dy++) {
            int r = dy == h ? 0 : (h - dy) % 3 == 0 ? 1 : (h - dy) % 3 == 2 ? 2 : 1;
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= r + (r > 1 ? 1 : 0) && get(x + dx, y + dy, z + dz).isAir()) set(x + dx, y + dy, z + dz, leaf);
            }
        }
        set(x, y + h + 1, z, leaf);
    }

    // ------------------------------------------------------------------ relevo em volta (0.8.0, doc 018 §6)
    /**
     * Uma fatia do relevo (2 blocos de largura, um lado do vale). Só escreve em coluna virgem (a camada do chão ainda é
     * ar): a vila, a estrada e o que o jogador construiu não mudam. {@code trees}: segunda passada, a mata das encostas.
     */
    static void outland(ServerLevel level, int x0, int side, boolean trees) {
        SceneBuilder b = new SceneBuilder(level);
        b.rng.setSeed(x0 * 31L + side * 7L + (trees ? 1 : 0));
        int from = x0 < Layout.MIN_X ? 0 : Layout.band() + 1;
        if (trees) b.outlandTrees(x0, side, from);
        else for (int x = x0; x < x0 + 2; x++) for (int k = from; k <= Layout.OUTER_Z; k++) b.outlandColumn(x, side * k);
    }

    private void outlandColumn(int x, int z) {
        int g = Layout.GROUND - 1;
        if (!get(x, g, z).isAir()) return;
        int h = surface(x, z);
        if (h < g) { // desfiladeiro: cava, reveste e enche de água
            for (int y = g; y > h; y--) set(x, y, z, y <= Layout.RIVER_Y ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState());
            for (int y = h; y > h - 2; y--) set(x, y, z, h <= Layout.RIVER_Y ? Blocks.GRAVEL.defaultBlockState() : rock(x, y, z));
            for (int[] o : new int[][] {{0, 1}, {0, -1}}) // parede do lado mais alto
                for (int y = surface(x, z + o[1]) - 1; y > h; y--) if (y < g) set(x, y, z + o[1], rock(x, y, z));
            return;
        }
        int low = Math.min(Math.min(surface(x + 1, z), surface(x - 1, z)), Math.min(surface(x, z + 1), surface(x, z - 1)));
        for (int y = g; y <= h; y++) {
            boolean top = y == h;
            set(x, y, z, h - low >= 3 && (!top || rng.nextInt(3) > 0) ? rock(x, y, z) : top ? topSoil(x, z) : y > h - 3 ? Blocks.DIRT.defaultBlockState() : Blocks.STONE.defaultBlockState());
        }
        if (h - low < 2 && get(x, h + 1, z).isAir()) {
            int r = rng.nextInt(20);
            if (r < 4) set(x, h + 1, z, r < 2 ? Blocks.FERN : Blocks.SHORT_GRASS);
            else if (r == 5) set(x, h + 1, z, Blocks.MOSS_CARPET);
        }
    }

    /** Rocha em camadas horizontais, para o paredão ler como encosta e não como muro. */
    private BlockState rock(int x, int y, int z) {
        int band = Math.floorMod(y + (int) Math.round(1.5 * Math.sin((x + z) / 9.0)), 7);
        return (band == 0 ? OhmBlocks.FISSURE_ROCK : band == 4 ? OhmBlocks.AEVYR_SLATE_MOSSY : OhmBlocks.AEVYR_SLATE).get().defaultBlockState();
    }

    private void outlandTrees(int x0, int side, int from) {
        if (Math.floorMod(x0, 8) != 0) return;
        for (int k = from + 4; k < Layout.OUTER_Z - 4; k += 8) {
            int x = x0 + rng.nextInt(5), z = side * (k + rng.nextInt(5));
            int h = surface(x, z);
            if (h < Layout.GROUND - 1 || Math.abs(surface(x + 2, z) - h) > 3 || Math.abs(surface(x, z + 2) - h) > 3) continue;
            if (!get(x, h + 1, z).canBeReplaced() || !get(x, h, z).isSolid() || Layout.viewCorridor(x, z)) continue;
            if (x > Layout.HAVENFALL_X - 22 && Math.abs(z) < 78 || rng.nextInt(8) == 0) continue;
            if (rng.nextInt(5) < 2) giantTree(x, h + 1, z, false);
            else sapling(x, h + 1, z, 9 + rng.nextInt(7));
        }
    }

    /**
     * Agulha Aethari: obelisco de pedra clara com faixas entalhadas e núcleo violeta no topo.
     * ~46 blocos de altura, acima das copas (≈ y 90), para orientar o caminho desde o acidente.
     */
    private void needle() {
        needleShape((p, st) -> set(p.getX(), p.getY(), p.getZ(), st), new Random(NEEDLE_SEED));
    }

    /** Forma da Agulha (servidor constrói; o cliente usa a mesma para as placas que brotam na queda, 0.6.2). */
    public static void needleShape(java.util.function.BiConsumer<BlockPos, BlockState> out, Random rng) {
        BlockPos c = Layout.NEEDLE;
        int x0 = c.getX(), y0 = c.getY(), z0 = c.getZ();
        Block stone = OhmBlocks.AETHARI_STONE.get(), carved = OhmBlocks.AETHARI_CARVED.get();
        // Plataforma octogonal em dois degraus.
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                int a = Math.abs(dx), b = Math.abs(dz);
                if (a + b <= 10) {
                    put(out, x0 + dx, y0, z0 + dz, stone);
                }
                if (a + b <= 7 && a <= 5 && b <= 5) {
                    put(out, x0 + dx, y0 + 1, z0 + dz, (a + b) % 4 == 0 ? carved : stone);
                }
            }
        }
        // Pilares arruinados no círculo externo.
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4 + 0.2;
            int px = x0 + (int) Math.round(Math.cos(a) * 9), pz = z0 + (int) Math.round(Math.sin(a) * 9);
            int ph = 2 + (int) Math.abs(Math.round(Math.sin(i * 2.1) * 5)) + (i % 3 == 0 ? 3 : 0);
            for (int y = 0; y <= ph; y++) {
                put(out, px, y0 + y, pz, y == ph - 1 && ph > 4 ? carved : (rng.nextInt(4) == 0 ? OhmBlocks.AEVYR_SLATE_MOSSY.get() : stone));
            }
        }
        // Fuste: 3×3 que afina para 1×1, com faixas entalhadas.
        int top = 44;
        for (int y = 2; y <= top; y++) {
            int r = y < 30 ? 1 : 0;
            if (y < 6) {
                r = 2;
            }
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (r == 2 && Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        continue;
                    }
                    boolean band = y % 7 == 0 || (r == 1 && Math.abs(dx) + Math.abs(dz) == 1 && y % 7 == 3);
                    put(out, x0 + dx, y0 + y, z0 + dz, band ? carved : stone);
                }
            }
        }
        // Coroa: quatro lâminas inclinadas em volta do núcleo.
        int cy = y0 + top + 1;
        put(out, x0, cy, z0, OhmBlocks.AETHARI_CORE.get());
        put(out, x0, cy + 1, z0, carved);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            for (int s = 1; s <= 4; s++) {
                put(out, x0 + d.getStepX() * (1 + s / 2), cy - 3 + s, z0 + d.getStepZ() * (1 + s / 2), s == 4 ? carved : stone);
            }
        }
        // Fragmentos suspensos (anel quebrado) a meia altura.
        for (int i = 0; i < 12; i++) {
            if (i % 4 == 3) {
                continue; // anel interrompido
            }
            double a = i * Math.PI / 6;
            put(out, x0 + (int) Math.round(Math.cos(a) * 5), y0 + 32 + (i % 2), z0 + (int) Math.round(Math.sin(a) * 5), i % 3 == 0 ? carved : stone);
        }
    }

    private static void put(java.util.function.BiConsumer<BlockPos, BlockState> out, int x, int y, int z, Block b) {
        out.accept(new BlockPos(x, y, z), b.defaultBlockState());
    }

    private void bossFissure() {
        int fx = (int) Layout.BOSS_FISSURE.x, fz = (int) Layout.BOSS_FISSURE.z;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > 5) {
                    continue;
                }
                for (int dy = -5; dy <= 0; dy++) {
                    set(fx + dx, Layout.GROUND - 1 + dy, fz + dz, Blocks.AIR.defaultBlockState());
                }
                set(fx + dx, Layout.GROUND - 7, fz + dz, OhmBlocks.SILEX_VEIN.get());
            }
        }
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (Math.abs(dx) + Math.abs(dz) == 6 || Math.abs(dx) + Math.abs(dz) == 7) {
                    set(fx + dx, Layout.GROUND - 1, fz + dz, rng.nextBoolean() ? OhmBlocks.FISSURE_ROCK.get() : OhmBlocks.SILEX_VEIN.get());
                    if (Layout.VERSION < 9 && rng.nextInt(3) == 0) { // traçado 9: nada solto no chão da luta
                        set(fx + dx, Layout.GROUND, fz + dz, OhmBlocks.FISSURE_ROCK.get());
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ Havenfall
    /**
     * Portões de Havenfall no fim da estrada: muralha de pedra escura atravessando a mata,
     * duas torres com lanternas âmbar e o portão de madeira fechado para a noite.
     */
    void havenfall() {
        int gx = Layout.HAVENFALL_X;
        int cz = (int) Math.round(Layout.roadZ(gx));
        int g = Layout.GROUND - 1;
        for (int cx = (gx - 12) >> 4; cx <= (gx + 8) >> 4; cx++) {
            for (int c2 = (cz - 24) >> 4; c2 <= (cz + 24) >> 4; c2++) {
                level.getChunk(cx, c2, ChunkStatus.FULL, true);
            }
        }
        BlockState brick = Blocks.STONE_BRICKS.defaultBlockState(), mossy = Blocks.MOSSY_STONE_BRICKS.defaultBlockState(),
                cracked = Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), dark = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        // Abre espaço (árvores) diante e atrás da muralha.
        for (int x = gx - 9; x <= gx + 6; x++) {
            for (int z = cz - 22; z <= cz + 22; z++) {
                for (int y = g + 1; y <= g + 22; y++) set(x, y, z, Blocks.AIR.defaultBlockState());
                set(x, g, z, Math.abs(z - Layout.roadZ(x)) <= 3 ? OhmBlocks.WORN_COBBLE.get().defaultBlockState() : topSoil(x, z));
                for (int y = Layout.GROUND - 8; y < g; y++) set(x, y, z, Blocks.DIRT);
            }
        }
        // Muralha (2 de espessura, 9 de altura, ameias).
        for (int z = cz - 20; z <= cz + 20; z++) {
            boolean opening = Math.abs(z - cz) <= 3;
            for (int x = gx; x <= gx + 1; x++) {
                for (int y = 1; y <= 9; y++) {
                    if (opening && y <= 7) continue;
                    BlockState b = y <= 2 ? dark : (rng.nextInt(7) == 0 ? mossy : rng.nextInt(9) == 0 ? cracked : brick);
                    set(x, g + y, z, b);
                }
                if (z % 2 == 0) set(x, g + 10, z, brick);
            }
        }
        // Torres ao lado do portão (5×5, 14 de altura).
        for (int side = -1; side <= 1; side += 2) {
            int tz = cz + side * 6;
            for (int x = gx - 2; x <= gx + 3; x++) {
                for (int z = tz - 2; z <= tz + 2; z++) {
                    boolean edge = x == gx - 2 || x == gx + 3 || Math.abs(z - tz) == 2;
                    for (int y = 1; y <= 14; y++) {
                        if (!edge && y < 14) {
                            set(x, g + y, z, Blocks.AIR.defaultBlockState());
                            continue;
                        }
                        set(x, g + y, z, y <= 2 ? dark : (rng.nextInt(6) == 0 ? mossy : brick));
                    }
                    if (edge && (x + z) % 2 == 0) set(x, g + 15, z, brick);
                }
            }
            // Seteiras com luz e lanternas penduradas na frente.
            set(gx - 2, g + 9, tz, Blocks.AIR.defaultBlockState());
            set(gx - 3, g + 8, tz, Blocks.DARK_OAK_FENCE);
            set(gx - 3, g + 7, tz, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
            set(gx - 1, g + 12, tz, Blocks.LANTERN);
        }
        // Portão fechado: duas folhas de madeira escura com reforços.
        for (int z = cz - 3; z <= cz + 3; z++) {
            for (int y = 1; y <= 7; y++) {
                boolean arch = y == 7 && Math.abs(z - cz) == 3;
                set(gx + 1, g + y, z, arch ? brick : (y == 2 || y == 5 ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState() : Blocks.DARK_OAK_PLANKS.defaultBlockState()));
            }
        }
        set(gx, g + 8, cz, Blocks.CHISELED_STONE_BRICKS);
        // Lanternas e postes junto da estrada, na chegada.
        for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < 2; k++) {
                int x = gx - 4 - k * 4, z = (int) Math.round(Layout.roadZ(x)) + side * 4;
                set(x, g + 1, z, Blocks.STONE_BRICK_WALL);
                set(x, g + 2, z, Blocks.STONE_BRICK_WALL);
                set(x, g + 3, z, Blocks.LANTERN);
            }
        }
    }

    // ------------------------------------------------------------------ carroça
    /** Interior estático, subterrâneo (nunca visto de fora), iluminado por lanternas âmbar. */
    private void interior() {
        BlockPos o = Layout.INTERIOR;
        int x0 = o.getX(), y0 = o.getY(), z0 = o.getZ();
        // Caixa de pedra em volta para isolar luz e terreno.
        for (int x = x0 - 3; x <= x0 + 9; x++) {
            for (int z = z0 - 3; z <= z0 + 7; z++) {
                for (int y = y0 - 2; y <= y0 + 5; y++) {
                    set(x, y, z, Blocks.BLACK_CONCRETE);
                }
            }
        }
        for (int x = x0 - 1; x <= x0 + 7; x++) {
            for (int z = z0 - 1; z <= z0 + 5; z++) {
                for (int y = y0; y <= y0 + 3; y++) {
                    set(x, y, z, Blocks.AIR.defaultBlockState());
                }
                set(x, y0 - 1, z, OhmBlocks.WAGON_PLANK.get());
            }
        }
        BlockState canvas = OhmBlocks.WAGON_CANVAS.get().defaultBlockState();
        for (int x = x0 - 1; x <= x0 + 7; x++) {
            for (int z = z0 - 1; z <= z0 + 5; z++) {
                boolean edgeZ = z == z0 - 1 || z == z0 + 5, edgeX = x == x0 - 1 || x == x0 + 7;
                if (edgeZ || edgeX) {
                    set(x, y0, z, OhmBlocks.WAGON_PLANK.get());
                    set(x, y0 + 1, z, edgeX && !edgeZ && x == x0 + 7 && z == z0 + 2 ? Blocks.SPRUCE_TRAPDOOR.defaultBlockState() : canvas);
                    set(x, y0 + 2, z, canvas);
                }
                // Teto arqueado: costelas de madeira a cada 2 blocos.
                set(x, y0 + 3, z, (x - x0) % 3 == 0 && !edgeX ? OhmBlocks.WAGON_PLANK.get().defaultBlockState()
                        : (x == x0 + 3 && z == z0 + 2 ? OhmBlocks.WAGON_CANVAS_EMBLEM.get().defaultBlockState() : canvas));
            }
        }
        // Bancos em lajes, frente a frente.
        BlockState bench = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        for (int x = x0; x <= x0 + 6; x++) {
            set(x, y0, z0, bench);
            set(x, y0, z0 + 4, bench);
        }
        // Tapete, carga e lanternas.
        for (int x = x0 + 1; x <= x0 + 5; x++) {
            for (int z = z0 + 1; z <= z0 + 3; z++) {
                set(x, y0, z, (x + z) % 2 == 0 ? Blocks.RED_CARPET.defaultBlockState() : Blocks.BROWN_CARPET.defaultBlockState());
            }
        }
        set(x0 + 6, y0, z0 + 1, Blocks.BARREL);
        set(x0 + 6, y0, z0 + 3, Blocks.BARREL);
        set(x0 + 6, y0 + 1, z0 + 3, OhmBlocks.WAGON_PLANK.get());
        set(x0, y0, z0 + 2, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));
        BlockState hanging = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        set(x0 + 1, y0 + 2, z0 + 2, hanging);
        set(x0 + 5, y0 + 2, z0 + 2, hanging);
        set(x0 + 3, y0 + 2, z0 + 1, hanging);
        // Cortina traseira (pano), fechada.
        for (int z = z0; z <= z0 + 4; z++) {
            set(x0 - 1, y0 + 1, z, OhmBlocks.WAGON_CANVAS_EMBLEM.get());
        }
    }

    /** Destroços: carroça tombada à beira da estrada, rodas soltas, baú com a espada. */
    private void crash() {
        int x0 = (int) Layout.CRASH_X;
        double cz = Layout.roadZ(x0);
        int z0 = (int) Math.round(cz) - 3;
        int y = Layout.GROUND;
        Block plank = OhmBlocks.WAGON_PLANK.get();
        BlockState canvas = OhmBlocks.WAGON_CANVAS.get().defaultBlockState();
        // Leito tombado de lado (parede de tábuas) e lona rasgada caída.
        for (int x = x0 - 3; x <= x0 + 3; x++) {
            set(x, y, z0 - 2, plank);
            set(x, y + 1, z0 - 2, x % 2 == 0 ? plank : Blocks.AIR);
            for (int z = z0 - 1; z <= z0 + 1; z++) {
                if ((x + z) % 3 != 0) {
                    set(x, y, z, x == x0 ? OhmBlocks.WAGON_CANVAS_EMBLEM.get().defaultBlockState() : canvas);
                }
            }
        }
        for (int x = x0 - 3; x <= x0 + 3; x += 2) {
            set(x, y + 1, z0 - 1, canvas);
            set(x, y + 2, z0 - 2, OhmBlocks.WAGON_PLANK.get());
        }
        // Rodas: uma presa ao leito, duas soltas na estrada.
        set(x0 - 3, y + 2, z0 - 2, OhmBlocks.WAGON_WHEEL.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
        set(x0 + 5, y, (int) Math.round(cz) + 1, OhmBlocks.WAGON_WHEEL.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
        set(x0 - 6, y, (int) Math.round(cz) + 2, OhmBlocks.WAGON_WHEEL.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
        // Carga espalhada.
        set(x0 + 2, y, z0 + 3, Blocks.BARREL);
        set(x0 - 1, y, z0 + 4, OhmBlocks.WAGON_PLANK.get());
        set(x0 + 6, y, z0 - 1, Blocks.HAY_BLOCK);
        // Sulcos de derrapagem.
        for (int x = x0 - 14; x < x0 - 3; x++) {
            set(x, y - 1, (int) Math.round(Layout.roadZ(x) - (x - (x0 - 14)) * 0.25), OhmBlocks.RUT_EARTH.get());
        }
        // Baú com a espada da caravana e mantimentos.
        BlockPos chest = Layout.CHEST;
        set(chest.getX(), chest.getY(), chest.getZ(), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        if (level.getBlockEntity(chest) instanceof ChestBlockEntity be) {
            be.setItem(11, new ItemStack(OhmItems.ESPADA_VIAGEM.get()));
            be.setItem(13, new ItemStack(OhmItems.PAO_DE_VIAGEM.get(), 3));
            be.setItem(15, new ItemStack(Items.TORCH, 4));
            be.setChanged();
        }
        set(chest.getX(), chest.getY() + 1, chest.getZ(), Blocks.LIGHT.defaultBlockState().setValue(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.LEVEL, 12));
        set(chest.getX() + 1, chest.getY(), chest.getZ() + 1, Blocks.LANTERN);
        // Lanterna caída ainda acesa, para o despertar não ser no breu.
        set(x0 - 2, y, (int) Math.round(cz) + 1, Blocks.LANTERN);
    }

    private void spawn(Survivor.Role role, boolean sitting, Vec3 pos, float yaw) {
        Survivor sv = OhmEntities.SURVIVOR.get().create(level);
        if (sv != null) {
            sv.setup(role, sitting);
            sv.moveTo(pos.x, pos.y, pos.z, yaw, 0);
            level.addFreshEntity(sv);
        }
    }

    private void riderTess() {
        // A bacia assenta na laje: a entidade fica meio bloco abaixo do tampo (a pose sentada sobe o quadril).
        spawn(Survivor.Role.TESS, true, new Vec3(Layout.SEAT_HALE.x, Layout.INTERIOR.getY() - 0.05, Layout.SEAT_HALE.z), 180);
    }

    private void reseatTess() {
        for (Survivor sv : level.getEntitiesOfClass(Survivor.class, new net.minecraft.world.phys.AABB(Layout.INTERIOR).inflate(12))) {
            if (sv.role() == Survivor.Role.TESS) sv.discard();
        }
        riderTess();
    }

    // ------------------------------------------------------------------ estado
    public static final class State extends SavedData {
        int version;
        boolean wreck;
        /** Traçado do mundo; mundos salvos antes da 0.6.2 continuam no 6. */
        int layout = 6;
        boolean layoutSet;
        /** A Agulha já existe (mundos antigos: sim). */
        boolean needle = true;
        /** Próxima fatia do relevo em volta (Outland); −1 = nada a fazer (mundos antigos e relevo pronto). */
        int outer = -1;

        static State load(CompoundTag tag, HolderLookup.Provider p) {
            State s = new State();
            s.version = tag.getInt("version");
            s.wreck = tag.getBoolean("wreck");
            if (tag.contains("layout")) {
                s.layout = tag.getInt("layout");
                s.layoutSet = true;
            }
            if (tag.contains("outer")) s.outer = tag.getInt("outer");
            if (tag.contains("needle")) s.needle = tag.getBoolean("needle");
            return s;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider p) {
            tag.putInt("version", version);
            tag.putBoolean("wreck", wreck);
            tag.putInt("layout", layout);
            tag.putBoolean("needle", needle);
            tag.putInt("outer", outer);
            return tag;
        }
    }
}
