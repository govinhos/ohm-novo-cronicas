package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ohm.client.render.art.CarriageModel;
import com.ohm.client.render.art.DraftHorseModel;
import com.ohm.mount.Bruma;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Bruma: ossatura e andadura dos cavalos da Companhia, mais leve, com sela e manta à escolha. */
public final class BrumaRenderer extends EntityRenderer<Bruma> {
    private static final float SCALE = 0.8f;
    private final DraftHorseModel model;

    public BrumaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        model = new DraftHorseModel(ctx.bakeLayer(DraftHorseModel.RIDING));
        shadowRadius = 0.85f;
    }

    @Override public ResourceLocation getTextureLocation(Bruma b) { return CarriageModel.TEX; }

    @Override
    protected boolean shouldShowName(Bruma b) { return false; }

    @Override
    public void render(Bruma b, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        pose.pushPose();
        float body = Mth.rotLerp(pt, b.yBodyRotO, b.yBodyRot);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180 - body)); // frente do modelo em -z
        pose.scale(SCALE, SCALE, SCALE);
        // A passada sai da distância percorrida: 1 ciclo a cada 2,2 blocos, mais longa no galope.
        float speed = Math.min(1, b.walkAnimation.speed(pt)), step = b.walkAnimation.position(pt) / (speed > 0.8f ? 9f : 7f);
        float alarm = b.mood() == Bruma.FLEEING ? 0.95f : b.mood() == Bruma.COMING ? 0.15f : 0;
        model.animate(b.tickCount + pt, step, speed, alarm);
        model.cloth(b.saddle());
        model.render(pose, buf.getBuffer(RenderType.entityCutoutNoCull(CarriageModel.TEX)), light);
        pose.popPose();
        super.render(b, yaw, pt, pose, buf, light);
    }
}
