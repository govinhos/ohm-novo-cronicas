package com.ohm.client.fx;

import com.ohm.OhmMod;
import com.ohm.campaign.Layout;
import com.ohm.client.Graphics;
import com.ohm.compat.Compat;
import com.ohm.registry.OhmBlocks;
import com.ohm.registry.OhmParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * A mata parece habitada antes de qualquer NPC (0.6.0): vagalumes entre os troncos, névoa baixa que escorre
 * pela beira da estrada e folhas de cobre caindo das copas. Tudo do lado do cliente, perto da câmera,
 * escalado por config/ohm-graficos.txt. Com o mod Falling Leaves instalado, as folhas ficam por conta dele.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class ForestAmbience {
    private ForestAmbience() {}

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused() || mc.level.dimension() != Layout.ELDHOLLOW) return;
        if (!Graphics.decor()) return;
        float scale = Graphics.particleScale();
        int dist = Graphics.distance();
        RandomSource r = mc.level.random;
        var cam = mc.gameRenderer.getMainCamera().getPosition();
        // Vagalumes: só fora da estrada, entre 1 e 3 blocos do chão.
        if (r.nextFloat() < 0.5f * scale) {
            double x = cam.x + (r.nextDouble() - 0.5) * dist, z = cam.z + (r.nextDouble() - 0.5) * dist;
            if (Math.abs(z - Layout.roadZ(x)) > 3.5) {
                int g = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
                mc.level.addParticle(OhmParticles.FIREFLY.get(), x, g + 0.8 + r.nextDouble() * 2.2, z, 0, 0, 0);
            }
        }
        // Névoa baixa: véus que descem a encosta em direção à estrada.
        if (r.nextFloat() < 0.22f * scale) {
            double a = r.nextDouble() * Math.PI * 2, d = 6 + r.nextDouble() * dist * 0.6;
            double x = cam.x + Math.cos(a) * d, z = cam.z + Math.sin(a) * d;
            int g = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
            double toward = Math.signum(Layout.roadZ(x) - z) * 0.004;
            mc.level.addParticle(OhmParticles.MIST.get(), x, g + 0.25 + r.nextDouble() * 0.5, z, 0.003, 0, toward);
        }
        // Folhas: procura folhagem acima da câmera com ar embaixo.
        if (!fallingLeavesMod()) {
            int tries = Math.max(1, Math.round(6 * scale));
            for (int i = 0; i < tries; i++) {
                BlockPos p = BlockPos.containing(cam.x + r.nextInt(33) - 16, cam.y + 3 + r.nextInt(22), cam.z + r.nextInt(33) - 16);
                BlockState s = mc.level.getBlockState(p);
                boolean copper = s.is(OhmBlocks.COPPER_LEAVES.get());
                if ((copper || (s.is(OhmBlocks.CANOPY_LEAVES.get()) && r.nextInt(4) == 0)) && mc.level.getBlockState(p.below()).isAir()) {
                    if (r.nextFloat() < 0.35f) {
                        mc.level.addParticle(OhmParticles.LEAF.get(), p.getX() + r.nextDouble(), p.getY() - 0.05, p.getZ() + r.nextDouble(),
                                0.012 + r.nextDouble() * 0.01, 0, (r.nextDouble() - 0.5) * 0.01);
                    }
                }
            }
        }
    }

    private static Boolean leaves;

    private static boolean fallingLeavesMod() {
        if (leaves == null) leaves = Compat.fallingLeaves();
        return leaves;
    }
}
