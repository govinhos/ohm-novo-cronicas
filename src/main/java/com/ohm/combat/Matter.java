package com.ohm.combat;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * As quatro matérias que Orun carrega e o que nasce de cada par (0.10.7, orientação 029). A mesma conta roda no servidor, que colhe, e
 * no cliente, que mostra antes o que a mira alcança.
 */
public enum Matter {
    FOGO, AGUA, TERRA, AR;

    /** Até onde a mão alcança uma fonte, em blocos. */
    public static final double REACH = 8;
    /** Primeira matéria sozinha na lista de {@link Powers}; as seis fusões vêm depois. */
    private static final int FIRST = 16;
    private static final int[][] PAIRS = {{0, 1}, {1, 3}, {1, 2}, {0, 2}, {0, 3}, {2, 3}};

    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }

    /** Habilidade de Orun que sai de uma carga ({@code b} −1) ou de duas. −1: nada. */
    public static int fruit(int a, int b) {
        if (a < 0) return -1;
        if (b < 0 || a == b) return FIRST + a;
        for (int i = 0; i < PAIRS.length; i++) if (PAIRS[i][0] == Math.min(a, b) && PAIRS[i][1] == Math.max(a, b)) return FIRST + 4 + i;
        return -1;
    }

    /** As cargas que dão a habilidade {@code k}: a da frente e a de trás (−1: basta uma). */
    public static int[] parts(int k) { int i = k - FIRST; return i < 0 || i > 9 ? new int[] {-1, -1} : i < 4 ? new int[] {i, -1} : PAIRS[i - 4].clone(); }

    /** O que a mira colhe agora (ordinal), ou −1. Fogo aceso e água de verdade, chão ou rocha, e o vento de uma vela, ou do alto e da corrida onde o ar corre. */
    public static int aimed(Player p) {
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getLookAngle().scale(REACH));
        BlockHitResult h = p.level().clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, p));
        boolean hit = h.getType() != HitResult.Type.MISS;
        if (hit) {
            BlockPos at = h.getBlockPos();
            BlockState b = p.level().getBlockState(at), up = p.level().getBlockState(at.above());
            if (Orun.hot(b) || Orun.hot(up)) return FOGO.ordinal();
            if (b.getFluidState().is(FluidTags.WATER) || up.getFluidState().is(FluidTags.WATER)) return AGUA.ordinal();
            if (b.is(WIND)) return AR.ordinal();
            return soil(b) ? TERRA.ordinal() : -1;
        }
        return (p.getXRot() < -20 || p.isSprinting()) && airy(p) ? AR.ordinal() : -1;
    }

    /** Blocos que são vento preso num pano (0.10.8): lã de parede ou de cama não conta. */
    private static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> WIND = BlockTags.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("ohm", "fonte_vento"));

    /** Corre ar aqui: céu aberto sobre a cabeça ou uma vela a até 6 blocos. Debaixo de teto fechado não há vento a colher. */
    private static boolean airy(Player p) {
        BlockPos at = p.blockPosition().above();
        if (p.level().canSeeSky(at)) return true;
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-6, -1, -6), at.offset(6, 6, 6))) if (p.level().getBlockState(q).is(WIND)) return true;
        return false;
    }

    private static boolean soil(BlockState b) {
        if (b.is(BlockTags.MINEABLE_WITH_SHOVEL)) return true;
        SoundType s = b.getSoundType();
        return b.is(BlockTags.MINEABLE_WITH_PICKAXE) && s != SoundType.METAL && s != SoundType.COPPER && s != SoundType.LANTERN && s != SoundType.CHAIN && s != SoundType.GLASS;
    }

    /** Onde a mira toca a fonte, para o fio de matéria sair de lá. */
    static Vec3 from(Player p) {
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getLookAngle().scale(REACH));
        return p.level().clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, p)).getLocation();
    }
}
