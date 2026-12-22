package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ohm.OhmMod;
import com.ohm.entity.Javali;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Javali do Sulco (0.9.1). */
public final class JavaliRenderer extends EntityRenderer<Javali> {
    private static final ResourceLocation TEX = OhmMod.id("textures/entity/javali_sulco.png");
    private final JavaliModel model;

    public JavaliRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        model = new JavaliModel(ctx.bakeLayer(JavaliModel.LAYER));
        shadowRadius = 0.95f;
    }

    @Override public ResourceLocation getTextureLocation(Javali j) { return TEX; }
    @Override protected boolean shouldShowName(Javali j) { return false; }

    @Override
    public void render(Javali j, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(pt, j.yBodyRotO, j.yBodyRot)));
        if (j.deathTime > 0) { // tomba de lado
            float k = Math.min(1, (j.deathTime + pt - 1) / 14f);
            pose.translate(0, 0.35f * k, 0);
            pose.mulPose(Axis.ZP.rotationDegrees(84 * k * k));
        }
        model.animate(j, pt);
        model.root().render(pose, buf.getBuffer(RenderType.entityCutoutNoCull(TEX)), light, OverlayTexture.pack(0, j.hurtTime > 0 || j.deathTime > 0));
        pose.popPose();
        super.render(j, yaw, pt, pose, buf, light);
    }
}
