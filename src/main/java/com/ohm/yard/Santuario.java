package com.ohm.yard;

import com.ohm.campaign.Layout;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 0.10.39: a sala que Ezran quebra. Quatro colunas, uma de cada elemento, crateras rasas, entulho, paredes mordidas e o que os golpes deixam por um tempo: monólito,
 * gelo em pé, neve e magma. Só mexe em blocos desta sala, e todo recomeço a refaz inteira. Nada do que ele põe prende alguém: bloco nunca nasce dentro de um corpo.
 *
 * <p>Chão, céu e matéria de cada ato continuam de {@link SalaViva}.</p>
 */
public final class Santuario {
    private static final Arena.Terrain T = Arena.Terrain.SANTUARIO;
    private static final int G = Layout.GROUND - 1;
    /** Colunas: distância do meio, meia largura, altura inteira e a menor a que chegam. */
    private static final int OUT = 13, HALF = 1, TALL = 7, STUMP = 2;
    /** Lado de cada coluna, na ordem dos elementos: fogo, gelo, terra, raio. Igual aos quadrantes de {@code Ezran}. */
    private static final int[][] SIDE = {{-1, 1}, {-1, -1}, {1, -1}, {1, 1}};
    private static final Block[] SHAFT = {Blocks.RED_NETHER_BRICKS, Blocks.PACKED_ICE, Blocks.MUD_BRICKS, Blocks.WAXED_WEATHERED_CUT_COPPER};
    private static final Block[] CORE = {Blocks.SHROOMLIGHT, Blocks.SEA_LANTERN, Blocks.OCHRE_FROGLIGHT, Blocks.PEARLESCENT_FROGLIGHT};
    /** Cratera de cada elemento: meio bloco abaixo do piso, então se atravessa andando. */
    private static final Block[] PIT = {Blocks.POLISHED_BLACKSTONE_SLAB, Blocks.DIORITE_SLAB, Blocks.COBBLED_DEEPSLATE_SLAB, Blocks.CUT_COPPER_SLAB};
    private static final int PITS = 420;

    private final ServerLevel lvl;
    private final Vec3 c;
    private final SalaViva live;
    private final int[] height = {TALL, TALL, TALL, TALL};
    /** O que some sozinho: lugar e tick em que se desfaz. */
    private final Map<BlockPos, Integer> brief = new HashMap<>();
    private final List<BlockPos> stones = new ArrayList<>();
    private int clock, pits;

    Santuario(ServerLevel lvl, Vec3 c, SalaViva live) {
        this.lvl = lvl;
        this.c = c;
        this.live = live;
    }

    // ------------------------------------------------------------------ montagem e recomeço
    void build() { for (int q = 0; q < 4; q++) for (int k = 1; k <= TALL; k++) row(q, k, true); }

    /** Refaz piso, vão e parede: o que não é da sala sai. */
    void reset() {
        for (int dx = -T.hx - 1; dx <= T.hx + 1; dx++) for (int dz = -T.hz - 1; dz <= T.hz + 1; dz++) {
            if (Math.abs(dx) > T.hx || Math.abs(dz) > T.hz) {
                boolean door = dx == -T.hx - 1 && Math.abs(dz) <= 2;
                for (int k = door ? 5 : 1; k < T.tall; k++) put(at(dx, k, dz), Arena.wall(T, dx, dz, k).defaultBlockState());
                continue;
            }
            put(at(dx, 0, dz), live.floor(dx, dz));
            if (dx == -T.hx && Math.abs(dz) <= 2) continue; // as lanternas da saída
            for (int k = 1; k <= TALL + 1; k++) {
                BlockState b = lvl.getBlockState(at(dx, k, dz));
                if (!b.isAir() && !b.is(Blocks.LIGHT) && column(dx, dz) < 0) put(at(dx, k, dz), Blocks.AIR.defaultBlockState());
            }
        }
        build();
    }

    /** Coluna a que este lugar pertence, ou −1. */
    private static int column(int dx, int dz) {
        for (int q = 0; q < 4; q++) if (Math.abs(dx - SIDE[q][0] * OUT) <= HALF && Math.abs(dz - SIDE[q][1] * OUT) <= HALF) return q;
        return -1;
    }

    private void row(int q, int k, boolean stone) {
        for (int x = -HALF; x <= HALF; x++) for (int z = -HALF; z <= HALF; z++) {
            boolean edge = Math.abs(x) + Math.abs(z) == 2;
            Block b = k == 1 || k == TALL ? Blocks.CHISELED_POLISHED_BLACKSTONE : edge ? Blocks.POLISHED_BLACKSTONE_BRICKS : k % 2 == 1 ? CORE[q] : SHAFT[q];
            put(at(SIDE[q][0] * OUT + x, k, SIDE[q][1] * OUT + z), (stone ? b : Blocks.AIR).defaultBlockState());
        }
    }

    // ------------------------------------------------------------------ leitura
    /** Meio da sala, na altura em que se pisa. */
    public Vec3 middle() { return c; }
    /** Pé da coluna deste elemento. */
    public Vec3 pillar(int q) { return c.add(SIDE[q][0] * OUT, 0, SIDE[q][1] * OUT); }

    // ------------------------------------------------------------------ o que os golpes fazem
    void tick() {
        clock++;
        if (clock % 5 != 0 || brief.isEmpty()) return;
        List<BlockPos> done = new ArrayList<>();
        brief.forEach((p, t) -> { if (clock >= t) done.add(p); });
        for (BlockPos p : done) undo(p);
    }

    private void undo(BlockPos p) {
        brief.remove(p);
        stones.remove(p);
        BlockState was = lvl.getBlockState(p);
        if (p.getY() == G) put(p, live.floor(p.getX() - ox(), p.getZ() - oz()));
        else if (!was.isAir()) {
            put(p, Blocks.AIR.defaultBlockState());
            dust(was, Vec3.atCenterOf(p), 6, 0.3);
        }
    }

    /** Cratera rasa com entulho na borda. Há um limite: a sala fica arruinada, não esburacada inteira. */
    public void crater(Vec3 at, double r, int element) {
        BlockState was = lvl.getBlockState(BlockPos.containing(at.x, G, at.z));
        if (!was.isAir()) dust(was, at.add(0, 0.4, 0), (int) (20 + 14 * r), r * 0.5);
        int n = (int) Math.ceil(r + 1);
        for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) {
            int dx = (int) Math.floor(at.x) - ox() + x, dz = (int) Math.floor(at.z) - oz() + z;
            double d = Math.hypot(x, z) + (hash(dx, dz) % 5) * 0.12;
            if (!inside(dx, dz) || d > r + 1) continue;
            BlockPos p = at(dx, 0, dz);
            if (d <= r) {
                if (pits >= PITS || lvl.getBlockState(p).getBlock() instanceof net.minecraft.world.level.block.SlabBlock || lvl.getBlockState(p.above()).isSolid()) continue;
                brief.remove(p);
                put(p, PIT[element].defaultBlockState());
                pits++;
            } else if (hash(dx * 3 + clock, dz) % 7 == 0 && lvl.getBlockState(p.above()).isAir() && lvl.getBlockState(p).isCollisionShapeFullBlock(lvl, p)) put(p.above(), PIT[element].defaultBlockState());
        }
    }

    /** Um monólito fica de pé onde caiu: serve de abrigo até o sismo ou até ceder. */
    public void monolith(Vec3 at, int ticks) {
        int bx = (int) Math.floor(at.x) - ox(), bz = (int) Math.floor(at.z) - oz();
        for (int x = 0; x < 2; x++) for (int z = 0; z < 2; z++) {
            int tall = 3 + hash(bx + x, bz + z) % 2;
            for (int k = 0; k <= tall; k++) {
                BlockPos p = at(bx + x, k, bz + z);
                if (!inside(bx + x, bz + z) || k > 0 && !free(p)) break;
                put(p, (k == tall ? Blocks.CHISELED_TUFF_BRICKS : k % 2 == 0 ? Blocks.TUFF_BRICKS : Blocks.POLISHED_TUFF).defaultBlockState());
                brief.put(p, clock + ticks);
                if (k > 0) stones.add(p);
            }
        }
    }

    /** Todos os monólitos vêm abaixo. */
    public void crumble() {
        if (stones.isEmpty()) return;
        lvl.playSound(null, stones.get(0), OhmSounds.extra("ezran_terra"), SoundSource.BLOCKS, 2.4f, 0.7f);
        for (BlockPos p : List.copyOf(stones)) undo(p);
    }

    /** Gelo em pé dos dois lados da faixa, alto e baixo. */
    public void spikes(Vec3 from, Vec3 dir, double len, int ticks) {
        Vec3 s = new Vec3(-dir.z, 0, dir.x);
        for (int i = 0; i * 1.8 + 2.5 < len; i++) {
            Vec3 p = from.add(dir.scale(i * 1.8 + 2.5)).add(s.scale(i % 2 == 0 ? 0.8 : -0.8));
            int dx = (int) Math.floor(p.x) - ox(), dz = (int) Math.floor(p.z) - oz();
            for (int k = 1; k <= 1 + i % 3 % 2 + (i % 4 == 2 ? 1 : 0); k++) {
                BlockPos b = at(dx, k, dz);
                if (!inside(dx, dz) || !free(b)) break;
                put(b, (k == 1 ? Blocks.BLUE_ICE : Blocks.PACKED_ICE).defaultBlockState());
                brief.put(b, clock + ticks + i * 4);
            }
        }
    }

    /** Cobre uma faixa do piso por um tempo. */
    public void coat(Vec3 from, Vec3 dir, double len, double half, Block with, int ticks) {
        for (int dx = -T.hx; dx <= T.hx; dx++) for (int dz = -T.hz; dz <= T.hz; dz++) {
            double x = c.x + dx - from.x, z = c.z + dz - from.z, on = x * dir.x + z * dir.z;
            // a neve do sopro se abre com a distância; a faixa de magma é reta
            double wide = with == Blocks.SNOW_BLOCK ? half * Math.max(0.15, on / len) : half;
            if (on > 0.8 && on <= len && Math.abs(x * -dir.z + z * dir.x) <= wide + 0.3) cover(dx, dz, with, ticks);
        }
    }

    public void coat(Vec3 at, double r, Block with, int ticks) {
        int n = (int) Math.ceil(r), bx = (int) Math.floor(at.x) - ox(), bz = (int) Math.floor(at.z) - oz();
        for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) if (Math.hypot(x, z) <= r) cover(bx + x, bz + z, with, ticks);
    }

    private void cover(int dx, int dz, Block with, int ticks) {
        BlockPos p = at(dx, 0, dz);
        if (!inside(dx, dz) || lvl.getBlockState(p).getBlock() instanceof net.minecraft.world.level.block.SlabBlock) return;
        put(p, with.defaultBlockState());
        brief.put(p, clock + ticks + hash(dx, dz) % 40);
    }

    /** Uma pancada perto de uma coluna arranca as fileiras de cima; ela nunca some, porque diz qual é o quadrante. */
    public void wound(Vec3 at, double r) {
        for (int q = 0; q < 4; q++) {
            Vec3 p = pillar(q);
            if (height[q] <= STUMP || Math.max(Math.abs(at.x - p.x), Math.abs(at.z - p.z)) > r + HALF + 0.5) continue;
            int to = Math.max(STUMP, height[q] - 2);
            for (int k = height[q]; k > to; k--) row(q, k, false);
            height[q] = to;
            dust(SHAFT[q].defaultBlockState(), p.add(0, to + 1, 0), 90, 1);
            lvl.playSound(null, BlockPos.containing(p), OhmSounds.extra("ezran_terra"), SoundSource.BLOCKS, 2.2f, 0.8f);
        }
    }

    /** Morde a parede: o que falta passa a ser céu, mas continua a segurar. */
    public void bite(Vec3 at, double r) {
        boolean any = false;
        int n = (int) Math.ceil(r) + 1, bx = (int) Math.floor(at.x) - ox(), bz = (int) Math.floor(at.z) - oz(), by = Math.max(2, (int) Math.floor(at.y) - G + 1);
        for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) for (int y = -n; y <= n; y++) {
            int dx = bx + x, dz = bz + z, k = by + y;
            boolean wall = Math.abs(dx) == T.hx + 1 && Math.abs(dz) <= T.hz || Math.abs(dz) == T.hz + 1 && Math.abs(dx) <= T.hx;
            if (!wall || k < 2 || k >= T.tall || dx < 0 && Math.abs(dz) <= 4 && k < 7 || Math.sqrt(x * x + y * y + z * z) + hash(dx + k, dz) % 4 * 0.25 > r + 0.6) continue;
            BlockPos p = at(dx, k, dz);
            BlockState was = lvl.getBlockState(p);
            if (was.is(Blocks.BARRIER) || was.isAir()) continue;
            put(p, Blocks.BARRIER.defaultBlockState());
            if (hash(dx, dz + k) % 3 == 0) dust(was, Vec3.atCenterOf(p), 12, 0.4);
            any = true;
        }
        if (any) lvl.playSound(null, BlockPos.containing(at), OhmSounds.extra("ezran_terra"), SoundSource.BLOCKS, 2f, 0.65f);
    }

    /** 0.10.45: a arena toda toma a matéria deste manto, em anel, a partir de quem o veste. O que os golpes deixaram no chão some quando o anel passa. */
    public void wear(int robe, Vec3 from) {
        live.wear(robe, from);
        pits = 0; // o anel fecha as crateras
    }

    /** O bloco quente sob este pé foi posto por um golpe? As rachaduras do reino de fogo são desenho: só queima o que acabou de irromper. */
    boolean burns(BlockPos p) { return brief.containsKey(p); }

    /** A virada: as quatro colunas racham, as paredes abrem e o chão cede em volta do meio. */
    public void ruin() {
        for (int q = 0; q < 4; q++) {
            wound(pillar(q), 1);
            Vec3 out = new Vec3(SIDE[q][0], 0, SIDE[q][1]);
            bite(c.add(out.x * (T.hx + 1), 5, out.z * 7), 3.4);
            crater(c.add(out.scale(6 + hash(q, clock) % 3)), 2.8, q);
        }
    }

    // ------------------------------------------------------------------ medidas
    /** Ninguém está neste lugar e nada o ocupa. */
    private boolean free(BlockPos p) { return lvl.getBlockState(p).canBeReplaced() && lvl.getEntitiesOfClass(LivingEntity.class, new AABB(p), LivingEntity::isAlive).isEmpty(); }
    private static boolean inside(int dx, int dz) { return Math.abs(dx) <= T.hx && Math.abs(dz) <= T.hz && column(dx, dz) < 0 && !(dx <= -T.hx + 1 && Math.abs(dz) <= 2); }
    private void dust(BlockState b, Vec3 at, int n, double wide) { lvl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, b), at.x, at.y, at.z, n, wide, 0.4, wide, 0.2); }
    private int ox() { return (int) Math.floor(c.x); }
    private int oz() { return (int) Math.floor(c.z); }
    private BlockPos at(int dx, int k, int dz) { return new BlockPos(ox() + dx, G + k, oz() + dz); }
    private static int hash(int x, int z) { int h = x * 73428767 ^ z * 912931; h ^= h >>> 13; h *= 0x5bd1e995; return (h ^ h >>> 15) & 0x7fffffff; }
    private void put(BlockPos p, BlockState b) { if (lvl.getBlockState(p) != b) lvl.setBlock(p, b, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); }
}
