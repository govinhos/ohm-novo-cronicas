package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ohm.OhmMod;
import com.ohm.client.render.art.CarriageModel;
import com.ohm.client.render.art.Mat;
import com.ohm.yard.Boneco;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Boneco do pátio: poste, saco de palha e travessa. A armadura escolhida aparece no corpo, e o golpe o faz balançar. */
public final class BonecoRenderer extends EntityRenderer<Boneco> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OhmMod.id("boneco"), "main");
    private final ModelPart root, body, light, heavy;

    public BonecoRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        root = ctx.bakeLayer(LAYER);
        body = root.getChild("body");
        light = body.getChild("light");
        heavy = body.getChild("heavy");
        shadowRadius = 0.5f;
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        Mat m = new Mat("b");
        m.box(r, Mat.WOOD_DARK, -6, 0, -1.5f, 12, 2, 3);
        m.box(r, Mat.WOOD_DARK, -1.5f, 0, -6, 3, 2, 12);
        PartDefinition b = Mat.group(r, "body", 0, 2, 0, 0, 0, 0);
        m.box(b, Mat.WOOD, -1.5f, 0, -1.5f, 3, 27, 3);
        m.box(b, Mat.SACK, -4.5f, 9, -3, 9, 12, 6);
        m.box(b, Mat.ROPE, -4.8f, 14, -3.3f, 9.6f, 1.2f, 6.6f);
        m.box(b, Mat.WOOD, -11, 18, -1, 22, 2, 2);
        m.box(b, Mat.STRAW, -12, 17.4f, -1.6f, 4, 3.2f, 3.2f);
        m.box(b, Mat.STRAW, 8, 17.4f, -1.6f, 4, 3.2f, 3.2f);
        m.box(b, Mat.SACK, -3.2f, 22, -3.2f, 6.4f, 6.4f, 6.4f);
        m.box(b, Mat.ROPE, -2.4f, 21.2f, -2.4f, 4.8f, 1.2f, 4.8f);
        PartDefinition l = Mat.group(b, "light", 0, 0, 0, 0, 0, 0);
        m.box(l, Mat.LEATHER, -5, 9.5f, -3.5f, 10, 11.4f, 7);
        PartDefinition h = Mat.group(b, "heavy", 0, 0, 0, 0, 0, 0);
        m.box(h, Mat.IRON, -5.2f, 9.2f, -3.8f, 10.4f, 12, 7.6f);
        m.box(h, Mat.BRASS, -1, 10, -4.1f, 2, 10, 0.4f);
        m.box(h, Mat.IRON, -3.6f, 25.4f, -3.6f, 7.2f, 3.6f, 7.2f);
        return LayerDefinition.create(mesh, 512, 512);
    }

    @Override public ResourceLocation getTextureLocation(Boneco b) { return CarriageModel.TEX; }

    @Override
    public void render(Boneco b, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int packed) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - b.getYRot()));
        body.resetPose();
        float h = Math.max(0, b.hurtTime - pt);
        body.xRot = -Mth.sin(h * 0.9f) * h * 0.035f;
        light.visible = b.plate() == 1;
        heavy.visible = b.plate() == 2;
        root.render(pose, buf.getBuffer(RenderType.entityCutoutNoCull(CarriageModel.TEX)), packed, h > 0 ? OverlayTexture.pack(0, true) : OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(b, yaw, pt, pose, buf, packed);
    }
}
