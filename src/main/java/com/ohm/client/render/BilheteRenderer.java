package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.ohm.OhmMod;
import com.ohm.entity.Bilhete;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Uma tira de latão que gira no próprio comprimento; a azul brilha fria. */
final class BilheteRenderer extends EntityRenderer<Bilhete> {
    private static final ResourceLocation SKIN = OhmMod.id("textures/entity/bilhete.png");
    private static final float LONG = 0.34f, WIDE = 0.075f;

    BilheteRenderer(EntityRendererProvider.Context c) { super(c); }

    @Override public ResourceLocation getTextureLocation(Bilhete e) { return SKIN; }

    @Override
    public void render(Bilhete e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(pt, e.yRotO, e.getYRot())));
        pose.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(pt, e.xRotO, e.getXRot())));
        pose.mulPose(Axis.ZP.rotationDegrees((e.tickCount + pt) * 38 + e.getId() * 50));
        VertexConsumer v = buf.getBuffer(RenderType.entityCutoutNoCull(SKIN));
        int l = e.blue() ? LightTexture.FULL_BRIGHT : light, col = e.blue() ? 0xFFBFDCF2 : 0xFFFFFFFF;
        for (int k = 0; k < 2; k++) { // duas faces cruzadas: há sempre uma à vista
            point(v, pose, -WIDE, -LONG, 0, 0, l, col);
            point(v, pose, WIDE, -LONG, 1, 0, l, col);
            point(v, pose, WIDE, LONG, 1, 1, l, col);
            point(v, pose, -WIDE, LONG, 0, 1, l, col);
            pose.mulPose(Axis.ZP.rotationDegrees(90));
        }
        pose.popPose();
        super.render(e, yaw, pt, pose, buf, light);
    }

    private static void point(VertexConsumer v, PoseStack pose, float x, float z, float u, float w, int light, int color) {
        PoseStack.Pose p = pose.last();
        v.addVertex(p, x, 0, z).setColor(color).setUv(u, w).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
    }
}
