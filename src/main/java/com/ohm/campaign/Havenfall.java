package com.ohm.campaign;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Fachada única para Havenfall (0.6.2): o traçado 6 usa a cidade antiga ({@link HavenfallBuilder}, presa a x 252);
 * o traçado 7 usa a vila murada ({@link VillageBuilder}). Câmeras, Journey e o portão consultam só esta classe.
 */
public final class Havenfall {
    private Havenfall() {}

    public static boolean walled() {
        return Layout.VERSION >= 7;
    }

    static int build(ServerLevel level) {
        if (walled()) return new VillageBuilder(level).build();
        HavenfallBuilder hb = new HavenfallBuilder(level);
        hb.build();
        return hb.placed;
    }

    public static int gateX() {
        return Layout.HAVENFALL_X;
    }

    public static int cz() {
        return (int) Math.round(Layout.roadZ(Layout.HAVENFALL_X));
    }

    /** 0.6.4 (doc 010 §2): o suporte de poções da botica (Havenfall murada) ou, na cidade antiga, qualquer um dentro dela. */
    public static boolean apothecaryStand(net.minecraft.core.BlockPos p) {
        if (!walled()) return p.getX() > gateX() && p.getX() < farX();
        return p.getX() == Layout.HAVENFALL_X + VillageBuilder.APO_U + 1 && p.getZ() == cz() + VillageBuilder.APO_V + 7;
    }

    private static Vec3 uv(double u, double v, double y) {
        return new Vec3(gateX() + u, Layout.GROUND + y, cz() + v);
    }

    /** Dentro da cidade (muralha ou, no traçado antigo, a faixa das casas). */
    public static boolean contains(double x, double z) {
        if (x < gateX() + 1 || x > farX() + 2) return false;
        return Math.abs(z - cz()) < (walled() ? VillageBuilder.HALF_W + 1 : HavenfallBuilder.HALF);
    }

    /** Ponto seguro logo depois do portão, na rua. */
    public static Vec3 inside() {
        return walled() ? uv(12.5, VillageBuilder.mainStreetV(12) + 0.5, 0) : new Vec3(gateX() + 12.5, Layout.GROUND, cz() + 0.5);
    }

    public static Vec3 plaza() {
        return walled() ? uv(VillageBuilder.MKT_U + 0.5, VillageBuilder.MKT_V + 0.5, 0)
                : new Vec3(HavenfallBuilder.PLAZA_X + 0.5, Layout.GROUND, cz() + 0.5);
    }

    public static Vec3 forge() {
        return walled() ? uv(VillageBuilder.FORGE_U + 3.5, VillageBuilder.FORGE_V + 3.5, 1)
                : new Vec3(HavenfallBuilder.PLAZA_X + 0.5, Layout.GROUND + 1, cz() + 16.5);
    }

    /** Estandarte da Guilda (azul, lanterna dourada). */
    public static Vec3 guildBanner() {
        return walled() ? uv(VillageBuilder.GUILD_U + VillageBuilder.GUILD_W / 2 + 4.5, VillageBuilder.GUILD_V + VillageBuilder.GUILD_D + 1, 6)
                : new Vec3(HavenfallBuilder.PLAZA_X + 0.5, Layout.GROUND + 6, cz() - 13);
    }

    public static Vec3 temple() {
        return walled() ? uv(VillageBuilder.TEMPLE_U + 8, VillageBuilder.TEMPLE_V + 6, 3 + 12)
                : new Vec3(HavenfallBuilder.TEMPLE_X + 4, Layout.GROUND + 12, cz());
    }

    /** Fim da vila (para enquadrar o céu sobre os telhados). */
    public static double farX() {
        return walled() ? gateX() + VillageBuilder.LEN : HavenfallBuilder.XE;
    }

    // ------------------------------------------------------------------ portão
    /** Abre as folhas do portão (vitória sobre o Devorador). Idempotente. */
    public static void openGate(ServerLevel level) {
        int gx = gateX(), c = cz(), g = Layout.GROUND - 1;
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
        return level.getBlockState(new BlockPos(gateX() + 1, Layout.GROUND + 1, cz())).isAir();
    }
}
