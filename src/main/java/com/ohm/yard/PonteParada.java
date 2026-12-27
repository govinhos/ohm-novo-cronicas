package com.ohm.yard;

import com.ohm.campaign.Layout;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 0.10.32: a ponte que parou no meio da queda. Na virada do Iven pedras soltas ficam suspensas sobre o duelo e o piso racha. O chão continua inteiro: o corpo a
 * corpo dele não admite buraco. As pedras usam um bloco que não existe no resto da sala, então recomeçar as acha e as tira.
 */
final class PonteParada {
    private static final Arena.Terrain T = Arena.Terrain.PONTE;
    private static final int G = Layout.GROUND - 1, LOW = 7, ROOM = 5;

    private PonteParada() {}

    static void reset(ServerLevel lvl, Vec3 c, Arena.Terrain t) {
        if (t != T) return;
        for (int dx = -T.hx; dx <= T.hx; dx++) for (int dz = -T.hz; dz <= T.hz; dz++) {
            for (int k = LOW; k <= LOW + ROOM; k++) if (ours(lvl.getBlockState(at(c, dx, k, dz)))) put(lvl, at(c, dx, k, dz), Blocks.AIR.defaultBlockState());
            if (ours(lvl.getBlockState(at(c, dx, 0, dz)))) put(lvl, at(c, dx, 0, dz), Arena.floor(T, dx, dz).defaultBlockState());
        }
    }

    /** Uma faixa de colunas por tick, do meio para as pontas. */
    static void stop(ServerLevel lvl, Vec3 c, int age) {
        if (age > T.hx) return;
        for (int s = age == 0 ? 1 : -1; s <= 1; s += 2) for (int dz = -T.hz + 1; dz < T.hz; dz++) {
            int dx = s * age, h = hash(dx, dz);
            if (h % 5 == 0) put(lvl, at(c, dx, 0, dz), Blocks.TUFF_BRICKS.defaultBlockState());
            if (h % 13 != 3 || Math.abs(dx) == T.hx) continue;
            int k = LOW + (h >> 5) % ROOM;
            BlockState b = ((h >> 9) % 3 == 0 ? Blocks.TUFF_BRICK_SLAB : Blocks.TUFF_BRICKS).defaultBlockState();
            for (int i = 0; i <= (h >> 11) % 2; i++) if (lvl.getBlockState(at(c, dx + i, k, dz)).isAir()) put(lvl, at(c, dx + i, k, dz), b);
            lvl.sendParticles(ParticleTypes.WHITE_ASH, c.x + dx, G + k - 1, c.z + dz, 8, 0.5, 1.2, 0.5, 0);
        }
    }

    private static boolean ours(BlockState b) { return b.is(Blocks.TUFF_BRICKS) || b.is(Blocks.TUFF_BRICK_SLAB); }
    private static int hash(int x, int z) { int h = x * 73428767 ^ z * 912931; h ^= h >>> 13; h *= 0x5bd1e995; return (h ^ h >>> 15) & 0x7fffffff; }
    private static BlockPos at(Vec3 c, int dx, int k, int dz) { return new BlockPos((int) Math.floor(c.x) + dx, G + k, (int) Math.floor(c.z) + dz); }
    private static void put(ServerLevel lvl, BlockPos p, BlockState b) { if (lvl.getBlockState(p) != b) lvl.setBlock(p, b, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); }
}
