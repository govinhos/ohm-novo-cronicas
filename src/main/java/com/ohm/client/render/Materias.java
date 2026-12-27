package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ohm.entity.Elemental;
import com.ohm.entity.Fera;
import com.ohm.entity.Orbe;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.inventory.InventoryMenu;

/** 0.10.39: o que Ezran faz com a própria matéria do mundo. Blocos do jogo, girados e quebrados: o elemento se lê sem textura nova. */
final class Materias {
    private static final Block[] CORE = {Blocks.SHROOMLIGHT, Blocks.SEA_LANTERN, Blocks.OCHRE_FROGLIGHT, Blocks.PEARLESCENT_FROGLIGHT}, SHELL = {Blocks.MAGMA_BLOCK, Blocks.PACKED_ICE, Blocks.MUD_BRICKS, Blocks.AMETHYST_BLOCK};

    private Materias() {}

    /** Um bloco centrado na origem, do tamanho pedido. */
    private static void cube(BlockRenderDispatcher r, Block b, PoseStack pose, MultiBufferSource buf, int light, float x, float y, float z) {
        pose.pushPose();
        pose.scale(x, y, z);
        pose.translate(-0.5, -0.5, -0.5);
        r.renderSingleBlock(b.defaultBlockState(), pose, buf, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /** Lança de gelo ou rochedo. O azul tem o coração aceso. */
    static final class Atirado extends EntityRenderer<Orbe> {
        private final BlockRenderDispatcher blocks;
        Atirado(EntityRendererProvider.Context c) { super(c); blocks = c.getBlockRenderDispatcher(); }
        @Override public ResourceLocation getTextureLocation(Orbe e) { return InventoryMenu.BLOCK_ATLAS; }

        @Override
        public void render(Orbe e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            float age = e.tickCount + pt;
            boolean blue = e.blue();
            int l = blue ? LightTexture.FULL_BRIGHT : light;
            pose.pushPose();
            pose.translate(0, e.getBbHeight() / 2, 0);
            if (e.rock()) {
                pose.mulPose(Axis.YP.rotationDegrees(age * 7 + e.getId() * 40));
                pose.mulPose(Axis.XP.rotationDegrees(age * 13));
                cube(blocks, blue ? Blocks.LAPIS_BLOCK : Blocks.COBBLED_DEEPSLATE, pose, buf, l, 1.25f, 1.25f, 1.25f);
                for (int i = 0; i < 5; i++) { // placas tortas em volta, e a tempestade que o segura
                    pose.pushPose();
                    pose.mulPose(Axis.YP.rotationDegrees(i * 72));
                    pose.mulPose(Axis.ZP.rotationDegrees(24 * (i % 2 == 0 ? 1 : -1)));
                    pose.translate(0.62, 0.2 * (i - 2), 0);
                    cube(blocks, i % 2 == 0 ? Blocks.TUFF : Blocks.AMETHYST_BLOCK, pose, buf, i % 2 == 0 ? l : LightTexture.FULL_BRIGHT, 0.55f, 0.8f, 0.7f);
                    pose.popPose();
                }
            } else {
                pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(pt, e.yRotO, e.getYRot())));
                pose.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(pt, e.xRotO, e.getXRot())));
                pose.mulPose(Axis.ZP.rotationDegrees(age * 24));
                float k = blue ? 1.35f : 1;
                cube(blocks, blue ? Blocks.BLUE_ICE : Blocks.PACKED_ICE, pose, buf, LightTexture.FULL_BRIGHT, 0.24f * k, 0.24f * k, 1.7f * k);
                pose.mulPose(Axis.ZP.rotationDegrees(45));
                cube(blocks, Blocks.PACKED_ICE, pose, buf, l, 0.36f * k, 0.36f * k, 0.8f * k);
            }
            pose.popPose();
            super.render(e, yaw, pt, pose, buf, light);
        }
    }

    /** O elemental: um coração aceso e seis lascas. Armando, elas se fecham e recuam; batendo, saem todas para a frente; vencido, caem. */
    static final class Vivo extends EntityRenderer<Elemental> {
        private final BlockRenderDispatcher blocks;
        Vivo(EntityRendererProvider.Context c) { super(c); blocks = c.getBlockRenderDispatcher(); shadowRadius = 0.45f; }
        @Override public ResourceLocation getTextureLocation(Elemental e) { return InventoryMenu.BLOCK_ATLAS; }

        @Override
        public void render(Elemental e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            float age = e.tickCount + pt + e.getId() * 11, t = e.stateAge(pt), open = 1, out = 0, sink = Math.min(1, (e.deathTime + (e.deathTime > 0 ? pt : 0)) / 18f);
            int k = e.kind();
            if (e.state() == Fera.PREP) { float p = Mth.clamp(t / e.beat(1).prep(), 0, 1); open = 1 - 0.45f * p; out = -0.4f * p; }
            else if (e.state() == Fera.ACTIVE) { open = 0.7f; out = 1.1f; }
            else if (e.state() == Fera.RECOVER) { float p = Mth.clamp(t / 12, 0, 1); open = 0.7f + 0.3f * p; out = 1.1f * (1 - p); }
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot)));
            pose.translate(0, (0.85 + 0.08 * Mth.sin(age * 0.14f)) * (1 - sink) + 0.15 * sink, out);
            pose.pushPose();
            float s = 0.52f * (1 - 0.7f * sink) + (e.hurtTime > 0 ? 0.12f : 0);
            pose.mulPose(Axis.YP.rotationDegrees(age * 4));
            pose.mulPose(Axis.XP.rotationDegrees(38));
            cube(blocks, CORE[k], pose, buf, LightTexture.FULL_BRIGHT, s, s, s);
            pose.popPose();
            for (int i = 0; i < 6; i++) {
                double g = i * Math.PI / 3 + age * (e.state() == Fera.ACTIVE ? 0.5 : 0.07), r = (0.62 + 0.4 * sink) * open, up = (0.32 * Math.sin(age * 0.09 + i * 2.1) + (i % 2 == 0 ? 0.22 : -0.22)) * (1 - sink);
                pose.pushPose();
                pose.translate(Math.cos(g) * r, up, Math.sin(g) * r);
                pose.mulPose(Axis.YP.rotation((float) -g));
                pose.mulPose(Axis.ZP.rotationDegrees((k == 1 ? 12 : 24) * (i % 2 == 0 ? 1 : -1)));
                float w = k == 1 ? 0.2f : k == 2 ? 0.44f : 0.3f, h = k == 1 ? 0.85f : k == 2 ? 0.4f : 0.5f; // gelo comprido, terra larga
                cube(blocks, SHELL[k], pose, buf, k == 2 ? light : LightTexture.FULL_BRIGHT, w * 0.6f, h, w);
                pose.popPose();
            }
            pose.popPose();
            super.render(e, yaw, pt, pose, buf, light);
        }
    }
}
