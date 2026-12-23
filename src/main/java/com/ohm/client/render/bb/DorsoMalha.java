package com.ohm.client.render.bb;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/dorso_cobre.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class DorsoMalha {
    private DorsoMalha() {}

    public static LayerDefinition create() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition p1 = raiz.addOrReplaceChild("raiz", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        PartDefinition p2 = p1.addOrReplaceChild("corpo", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8, -4, -14, 16, 10, 32, new CubeDeformation(0, 0, 0))
                .texOffs(48, 90).addBox(-7, -4, -17.25f, 14, 9, 4, new CubeDeformation(0, 0, -0.25f))
                .texOffs(0, 42).addBox(-6, -7.25f, -12, 12, 4, 27, new CubeDeformation(0, -0.25f, 0)), PartPose.offset(0, -10, 0));
        PartDefinition p3 = p2.addOrReplaceChild("cabeca", CubeListBuilder.create()
                .texOffs(86, 73).addBox(-4, -3.2f, -6.75f, 8, 8, 6, new CubeDeformation(0, -0.2f, -0.25f))
                .texOffs(26, 117).addBox(-3, 0.3f, -11, 6, 5, 5, new CubeDeformation(-0.3f, -0.1f, 0))
                .texOffs(104, 238).addBox(-2, 1.45f, -14.35f, 4, 4, 4, new CubeDeformation(-0.3f, -0.35f, -0.35f))
                .texOffs(16, 282).addBox(-1.5f, 2.1f, -14.85f, 3, 3, 1, new CubeDeformation(-0.1f, -0.3f, -0.05f))
                .texOffs(48, 117).addBox(-4.5f, -4.6f, -6.3f, 9, 3, 7, new CubeDeformation(-0.1f, -0.4f, -0.3f))
                .texOffs(24, 282).addBox(-4.45f, 0, -5.4f, 1, 1, 1, new CubeDeformation(-0.25f, 0, 0))
                .texOffs(28, 282).addBox(3.45f, 0, -5.4f, 1, 1, 1, new CubeDeformation(-0.25f, 0, 0)), PartPose.offset(0, 0, -15));
        p3.addOrReplaceChild("cabeca_r0", CubeListBuilder.create().texOffs(24, 276).addBox(-3, -0.55f, -2.8f, 6, 2, 3, new CubeDeformation(-0.4f, -0.05f, 0)), PartPose.offsetAndRotation(0, -2, -5.8f, -0.2094f, 0, 0));
        p3.addOrReplaceChild("cabeca_r1", CubeListBuilder.create().texOffs(32, 282).addBox(-4.9f, -0.41f, -0.5f, 5, 1, 1, new CubeDeformation(0, -0.39f, -0.4f)), PartPose.offsetAndRotation(-2.5f, 3.6f, -9.9f, 0, -0.2793f, -0.2443f));
        p3.addOrReplaceChild("cabeca_r2", CubeListBuilder.create().texOffs(44, 282).addBox(-0.1f, -0.41f, -0.5f, 5, 1, 1, new CubeDeformation(0, -0.39f, -0.4f)), PartPose.offsetAndRotation(2.5f, 3.6f, -9.9f, 0, 0.2793f, 0.2443f));
        p3.addOrReplaceChild("cabeca_r3", CubeListBuilder.create().texOffs(56, 282).addBox(-4.9f, -0.41f, -0.5f, 5, 1, 1, new CubeDeformation(0, -0.39f, -0.4f)), PartPose.offsetAndRotation(-2.5f, 2.7f, -9.9f, 0, -0.2793f, -0.0349f));
        p3.addOrReplaceChild("cabeca_r4", CubeListBuilder.create().texOffs(68, 282).addBox(-0.1f, -0.41f, -0.5f, 5, 1, 1, new CubeDeformation(0, -0.39f, -0.4f)), PartPose.offsetAndRotation(2.5f, 2.7f, -9.9f, 0, 0.2793f, 0.0349f));
        p3.addOrReplaceChild("cabeca_r5", CubeListBuilder.create().texOffs(80, 282).addBox(-4.9f, -0.41f, -0.5f, 5, 1, 1, new CubeDeformation(0, -0.39f, -0.4f)), PartPose.offsetAndRotation(-2.5f, 1.8f, -9.9f, 0, -0.2793f, 0.1745f));
        p3.addOrReplaceChild("cabeca_r6", CubeListBuilder.create().texOffs(92, 282).addBox(-0.1f, -0.41f, -0.5f, 5, 1, 1, new CubeDeformation(0, -0.39f, -0.4f)), PartPose.offsetAndRotation(2.5f, 1.8f, -9.9f, 0, 0.2793f, -0.1745f));
        p2.addOrReplaceChild("cauda", CubeListBuilder.create()
                .texOffs(0, 117).addBox(-4, -3.92f, -1.1f, 8, 7, 5, new CubeDeformation(-0.4f, -0.48f, -0.1f))
                .texOffs(80, 117).addBox(-3, -1.06f, 2.9f, 6, 5, 5, new CubeDeformation(-0.2f, -0.04f, -0.1f))
                .texOffs(78, 129).addBox(-2, 1.3f, 6.9f, 4, 4, 5, new CubeDeformation(0, -0.1f, -0.1f))
                .texOffs(0, 247).addBox(-1.5f, 3.66f, 10.9f, 3, 3, 5, new CubeDeformation(-0.3f, -0.16f, -0.1f)), PartPose.offset(0, 1, 19));
        PartDefinition p5 = p2.addOrReplaceChild("placa_0", CubeListBuilder.create()
                .texOffs(52, 139).addBox(-3, -5.86f, -4.5f, 6, 2, 7, new CubeDeformation(-0.203f, -0.3f, -0.3f))
                .texOffs(64, 247).addBox(-1, -6.35f, -5.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offset(0, -2, -13.5f));
        p5.addOrReplaceChild("placa_0_r0", CubeListBuilder.create().texOffs(96, 129).addBox(-3, -10.8f, -1.5f, 6, 2, 7, new CubeDeformation(-0.203f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -1.3614f));
        p5.addOrReplaceChild("placa_0_r1", CubeListBuilder.create().texOffs(0, 139).addBox(-3, -10.86f, -1.5f, 6, 2, 7, new CubeDeformation(-0.203f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.9076f));
        p5.addOrReplaceChild("placa_0_r2", CubeListBuilder.create().texOffs(48, 247).addBox(-1, -11.35f, -2.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.9076f));
        p5.addOrReplaceChild("placa_0_r3", CubeListBuilder.create().texOffs(26, 139).addBox(-3, -10.8f, -1.5f, 6, 2, 7, new CubeDeformation(-0.203f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.4538f));
        p5.addOrReplaceChild("placa_0_r4", CubeListBuilder.create().texOffs(78, 139).addBox(-3, -10.8f, -1.5f, 6, 2, 7, new CubeDeformation(-0.203f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.4538f));
        p5.addOrReplaceChild("placa_0_r5", CubeListBuilder.create().texOffs(0, 148).addBox(-3, -10.86f, -1.5f, 6, 2, 7, new CubeDeformation(-0.203f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.9076f));
        p5.addOrReplaceChild("placa_0_r6", CubeListBuilder.create().texOffs(80, 247).addBox(-1, -11.35f, -2.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.9076f));
        p5.addOrReplaceChild("placa_0_r7", CubeListBuilder.create().texOffs(26, 148).addBox(-3, -10.8f, -1.5f, 6, 2, 7, new CubeDeformation(-0.203f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 1.3614f));
        PartDefinition p6 = p2.addOrReplaceChild("placa_1", CubeListBuilder.create()
                .texOffs(28, 157).addBox(-3.5f, -7.66f, -4.5f, 7, 2, 7, new CubeDeformation(-0.28f, -0.3f, -0.3f))
                .texOffs(112, 247).addBox(-1, -8.15f, -5.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offset(0, -2, -8.5f));
        p6.addOrReplaceChild("placa_1_r0", CubeListBuilder.create().texOffs(52, 148).addBox(-3.5f, -12.6f, -1.5f, 7, 2, 7, new CubeDeformation(-0.28f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -1.3614f));
        p6.addOrReplaceChild("placa_1_r1", CubeListBuilder.create().texOffs(80, 148).addBox(-3.5f, -12.66f, -1.5f, 7, 2, 7, new CubeDeformation(-0.28f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.9076f));
        p6.addOrReplaceChild("placa_1_r2", CubeListBuilder.create().texOffs(96, 247).addBox(-1, -13.15f, -2.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.9076f));
        p6.addOrReplaceChild("placa_1_r3", CubeListBuilder.create().texOffs(0, 157).addBox(-3.5f, -12.6f, -1.5f, 7, 2, 7, new CubeDeformation(-0.28f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.4538f));
        p6.addOrReplaceChild("placa_1_r4", CubeListBuilder.create().texOffs(56, 157).addBox(-3.5f, -12.6f, -1.5f, 7, 2, 7, new CubeDeformation(-0.28f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.4538f));
        p6.addOrReplaceChild("placa_1_r5", CubeListBuilder.create().texOffs(84, 157).addBox(-3.5f, -12.66f, -1.5f, 7, 2, 7, new CubeDeformation(-0.28f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.9076f));
        p6.addOrReplaceChild("placa_1_r6", CubeListBuilder.create().texOffs(0, 255).addBox(-1, -13.15f, -2.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.9076f));
        p6.addOrReplaceChild("placa_1_r7", CubeListBuilder.create().texOffs(0, 166).addBox(-3.5f, -12.6f, -1.5f, 7, 2, 7, new CubeDeformation(-0.28f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 1.3614f));
        PartDefinition p7 = p2.addOrReplaceChild("placa_2", CubeListBuilder.create()
                .texOffs(0, 175).addBox(-3.5f, -8.86f, -4.5f, 7, 2, 7, new CubeDeformation(0.002f, -0.3f, -0.3f))
                .texOffs(32, 255).addBox(-1, -9.35f, -5.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offset(0, -2, -3.3f));
        p7.addOrReplaceChild("placa_2_r0", CubeListBuilder.create().texOffs(28, 166).addBox(-3.5f, -13.8f, -1.5f, 7, 2, 7, new CubeDeformation(0.002f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -1.3614f));
        p7.addOrReplaceChild("placa_2_r1", CubeListBuilder.create().texOffs(56, 166).addBox(-3.5f, -13.86f, -1.5f, 7, 2, 7, new CubeDeformation(0.002f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.9076f));
        p7.addOrReplaceChild("placa_2_r2", CubeListBuilder.create().texOffs(16, 255).addBox(-1, -14.35f, -2.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.9076f));
        p7.addOrReplaceChild("placa_2_r3", CubeListBuilder.create().texOffs(84, 166).addBox(-3.5f, -13.8f, -1.5f, 7, 2, 7, new CubeDeformation(0.002f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.4538f));
        p7.addOrReplaceChild("placa_2_r4", CubeListBuilder.create().texOffs(28, 175).addBox(-3.5f, -13.8f, -1.5f, 7, 2, 7, new CubeDeformation(0.002f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.4538f));
        p7.addOrReplaceChild("placa_2_r5", CubeListBuilder.create().texOffs(56, 175).addBox(-3.5f, -13.86f, -1.5f, 7, 2, 7, new CubeDeformation(0.002f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.9076f));
        p7.addOrReplaceChild("placa_2_r6", CubeListBuilder.create().texOffs(48, 255).addBox(-1, -14.35f, -2.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.9076f));
        p7.addOrReplaceChild("placa_2_r7", CubeListBuilder.create().texOffs(84, 175).addBox(-3.5f, -13.8f, -1.5f, 7, 2, 7, new CubeDeformation(0.002f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 1.3614f));
        PartDefinition p8 = p2.addOrReplaceChild("placa_3", CubeListBuilder.create()
                .texOffs(90, 184).addBox(-4, -9.36f, -4.5f, 8, 2, 7, new CubeDeformation(-0.3805f, -0.3f, -0.3f))
                .texOffs(80, 255).addBox(-1, -9.85f, -5.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offset(0, -2, 2));
        p8.addOrReplaceChild("placa_3_r0", CubeListBuilder.create().texOffs(0, 184).addBox(-4, -14.3f, -1.5f, 8, 2, 7, new CubeDeformation(-0.3805f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -1.3614f));
        p8.addOrReplaceChild("placa_3_r1", CubeListBuilder.create().texOffs(30, 184).addBox(-4, -14.36f, -1.5f, 8, 2, 7, new CubeDeformation(-0.3805f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.9076f));
        p8.addOrReplaceChild("placa_3_r2", CubeListBuilder.create().texOffs(64, 255).addBox(-1, -14.85f, -2.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.9076f));
        p8.addOrReplaceChild("placa_3_r3", CubeListBuilder.create().texOffs(60, 184).addBox(-4, -14.3f, -1.5f, 8, 2, 7, new CubeDeformation(-0.3805f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.4538f));
        p8.addOrReplaceChild("placa_3_r4", CubeListBuilder.create().texOffs(0, 193).addBox(-4, -14.3f, -1.5f, 8, 2, 7, new CubeDeformation(-0.3805f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.4538f));
        p8.addOrReplaceChild("placa_3_r5", CubeListBuilder.create().texOffs(30, 193).addBox(-4, -14.36f, -1.5f, 8, 2, 7, new CubeDeformation(-0.3805f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.9076f));
        p8.addOrReplaceChild("placa_3_r6", CubeListBuilder.create().texOffs(96, 255).addBox(-1, -14.85f, -2.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.9076f));
        p8.addOrReplaceChild("placa_3_r7", CubeListBuilder.create().texOffs(60, 193).addBox(-4, -14.3f, -1.5f, 8, 2, 7, new CubeDeformation(-0.3805f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 1.3614f));
        PartDefinition p9 = p2.addOrReplaceChild("placa_4", CubeListBuilder.create()
                .texOffs(56, 202).addBox(-3.5f, -8.76f, -4.5f, 7, 2, 7, new CubeDeformation(-0.0215f, -0.3f, -0.3f))
                .texOffs(0, 262).addBox(-1, -9.25f, -5.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offset(0, -2, 7.4f));
        p9.addOrReplaceChild("placa_4_r0", CubeListBuilder.create().texOffs(90, 193).addBox(-3.5f, -13.7f, -1.5f, 7, 2, 7, new CubeDeformation(-0.0215f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -1.3614f));
        p9.addOrReplaceChild("placa_4_r1", CubeListBuilder.create().texOffs(0, 202).addBox(-3.5f, -13.76f, -1.5f, 7, 2, 7, new CubeDeformation(-0.0215f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.9076f));
        p9.addOrReplaceChild("placa_4_r2", CubeListBuilder.create().texOffs(112, 255).addBox(-1, -14.25f, -2.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.9076f));
        p9.addOrReplaceChild("placa_4_r3", CubeListBuilder.create().texOffs(28, 202).addBox(-3.5f, -13.7f, -1.5f, 7, 2, 7, new CubeDeformation(-0.0215f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.4538f));
        p9.addOrReplaceChild("placa_4_r4", CubeListBuilder.create().texOffs(84, 202).addBox(-3.5f, -13.7f, -1.5f, 7, 2, 7, new CubeDeformation(-0.0215f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.4538f));
        p9.addOrReplaceChild("placa_4_r5", CubeListBuilder.create().texOffs(0, 211).addBox(-3.5f, -13.76f, -1.5f, 7, 2, 7, new CubeDeformation(-0.0215f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.9076f));
        p9.addOrReplaceChild("placa_4_r6", CubeListBuilder.create().texOffs(16, 262).addBox(-1, -14.25f, -2.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.9076f));
        p9.addOrReplaceChild("placa_4_r7", CubeListBuilder.create().texOffs(28, 211).addBox(-3.5f, -13.7f, -1.5f, 7, 2, 7, new CubeDeformation(-0.0215f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 1.3614f));
        PartDefinition p10 = p2.addOrReplaceChild("placa_5", CubeListBuilder.create()
                .texOffs(28, 220).addBox(-3.5f, -7.26f, -4.5f, 7, 2, 7, new CubeDeformation(-0.374f, -0.3f, -0.3f))
                .texOffs(48, 262).addBox(-1, -7.75f, -5.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offset(0, -2, 12.8f));
        p10.addOrReplaceChild("placa_5_r0", CubeListBuilder.create().texOffs(56, 211).addBox(-3.5f, -12.2f, -1.5f, 7, 2, 7, new CubeDeformation(-0.374f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -1.3614f));
        p10.addOrReplaceChild("placa_5_r1", CubeListBuilder.create().texOffs(84, 211).addBox(-3.5f, -12.26f, -1.5f, 7, 2, 7, new CubeDeformation(-0.374f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.9076f));
        p10.addOrReplaceChild("placa_5_r2", CubeListBuilder.create().texOffs(32, 262).addBox(-1, -12.75f, -2.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.9076f));
        p10.addOrReplaceChild("placa_5_r3", CubeListBuilder.create().texOffs(0, 220).addBox(-3.5f, -12.2f, -1.5f, 7, 2, 7, new CubeDeformation(-0.374f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.4538f));
        p10.addOrReplaceChild("placa_5_r4", CubeListBuilder.create().texOffs(56, 220).addBox(-3.5f, -12.2f, -1.5f, 7, 2, 7, new CubeDeformation(-0.374f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.4538f));
        p10.addOrReplaceChild("placa_5_r5", CubeListBuilder.create().texOffs(84, 220).addBox(-3.5f, -12.26f, -1.5f, 7, 2, 7, new CubeDeformation(-0.374f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.9076f));
        p10.addOrReplaceChild("placa_5_r6", CubeListBuilder.create().texOffs(64, 262).addBox(-1, -12.75f, -2.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.9076f));
        p10.addOrReplaceChild("placa_5_r7", CubeListBuilder.create().texOffs(0, 229).addBox(-3.5f, -12.2f, -1.5f, 7, 2, 7, new CubeDeformation(-0.374f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 1.3614f));
        PartDefinition p11 = p2.addOrReplaceChild("placa_6", CubeListBuilder.create()
                .texOffs(0, 238).addBox(-3, -4.86f, -4.5f, 6, 2, 7, new CubeDeformation(-0.438f, -0.3f, -0.3f))
                .texOffs(96, 262).addBox(-1, -5.35f, -5.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offset(0, -2, 18));
        p11.addOrReplaceChild("placa_6_r0", CubeListBuilder.create().texOffs(28, 229).addBox(-3, -9.8f, -1.5f, 6, 2, 7, new CubeDeformation(-0.438f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -1.3614f));
        p11.addOrReplaceChild("placa_6_r1", CubeListBuilder.create().texOffs(54, 229).addBox(-3, -9.86f, -1.5f, 6, 2, 7, new CubeDeformation(-0.438f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.9076f));
        p11.addOrReplaceChild("placa_6_r2", CubeListBuilder.create().texOffs(80, 262).addBox(-1, -10.35f, -2.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.9076f));
        p11.addOrReplaceChild("placa_6_r3", CubeListBuilder.create().texOffs(80, 229).addBox(-3, -9.8f, -1.5f, 6, 2, 7, new CubeDeformation(-0.438f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, -0.4538f));
        p11.addOrReplaceChild("placa_6_r4", CubeListBuilder.create().texOffs(26, 238).addBox(-3, -9.8f, -1.5f, 6, 2, 7, new CubeDeformation(-0.438f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.4538f));
        p11.addOrReplaceChild("placa_6_r5", CubeListBuilder.create().texOffs(52, 238).addBox(-3, -9.86f, -1.5f, 6, 2, 7, new CubeDeformation(-0.438f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.9076f));
        p11.addOrReplaceChild("placa_6_r6", CubeListBuilder.create().texOffs(112, 262).addBox(-1, -10.35f, -2.15f, 2, 1, 6, new CubeDeformation(-0.2f, -0.05f, -0.25f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 0.9076f));
        p11.addOrReplaceChild("placa_6_r7", CubeListBuilder.create().texOffs(78, 238).addBox(-3, -9.8f, -1.5f, 6, 2, 7, new CubeDeformation(-0.438f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 5, -3, 0, 0, 1.3614f));
        PartDefinition p12 = p2.addOrReplaceChild("braco_d", CubeListBuilder.create()
                .texOffs(78, 42).addBox(-4.6f, -3.5f, -4.6f, 6, 8, 9, new CubeDeformation(0, -0.1f, -0.4f))
                .texOffs(0, 104).addBox(-5.8f, 2.4f, -6, 6, 6, 7, new CubeDeformation(-0.4f, 0, -0.4f)), PartPose.offset(-8, -1, -11));
        p12.addOrReplaceChild("braco_d_r0", CubeListBuilder.create().texOffs(30, 73).addBox(-3.6f, -2.8f, -5.2f, 4, 5, 10, new CubeDeformation(0, -0.4f, -0.4f)), PartPose.offsetAndRotation(-2, -2, 0, 0, 0, -0.3142f));
        p12.addOrReplaceChild("mao_d", CubeListBuilder.create()
                .texOffs(84, 90).addBox(-3.5f, -0.35f, -5.6f, 7, 5, 8, new CubeDeformation(-0.3f, -0.35f, 0))
                .texOffs(0, 269).addBox(1.55f, 1.3f, -10.15f, 2, 2, 5, new CubeDeformation(-0.45f, -0.1f, -0.05f))
                .texOffs(84, 269).addBox(2.05f, 1.95f, -12.5f, 1, 3, 3, new CubeDeformation(-0.1f, -0.45f, -0.2f))
                .texOffs(16, 247).addBox(-0.1f, 1.3f, -10.9f, 2, 2, 6, new CubeDeformation(-0.45f, -0.1f, -0.3f))
                .texOffs(92, 269).addBox(0.4f, 1.95f, -13, 1, 3, 3, new CubeDeformation(-0.1f, -0.45f, -0.2f))
                .texOffs(14, 269).addBox(-1.75f, 1.3f, -10.15f, 2, 2, 5, new CubeDeformation(-0.45f, -0.1f, -0.05f))
                .texOffs(100, 269).addBox(-1.25f, 1.95f, -12.5f, 1, 3, 3, new CubeDeformation(-0.1f, -0.45f, -0.2f))
                .texOffs(28, 269).addBox(-3.4f, 1.3f, -9.9f, 2, 2, 5, new CubeDeformation(-0.45f, -0.1f, -0.3f))
                .texOffs(108, 269).addBox(-2.9f, 1.95f, -12, 1, 3, 3, new CubeDeformation(-0.1f, -0.45f, -0.2f)), PartPose.offset(-2.8f, 6.4f, -3));
        PartDefinition p14 = p2.addOrReplaceChild("braco_e", CubeListBuilder.create()
                .texOffs(0, 73).addBox(-1.4f, -3.5f, -4.6f, 6, 8, 9, new CubeDeformation(0, -0.1f, -0.4f))
                .texOffs(56, 104).addBox(-0.2f, 2.4f, -6, 6, 6, 7, new CubeDeformation(-0.4f, 0, -0.4f)), PartPose.offset(8, -1, -11));
        p14.addOrReplaceChild("braco_e_r0", CubeListBuilder.create().texOffs(58, 73).addBox(-0.4f, -2.8f, -5.2f, 4, 5, 10, new CubeDeformation(0, -0.4f, -0.4f)), PartPose.offsetAndRotation(2, -2, 0, 0, 0, 0.3142f));
        p14.addOrReplaceChild("mao_e", CubeListBuilder.create()
                .texOffs(26, 104).addBox(-3.5f, -0.35f, -5.6f, 7, 5, 8, new CubeDeformation(-0.3f, -0.35f, 0))
                .texOffs(42, 269).addBox(-3.55f, 1.3f, -10.15f, 2, 2, 5, new CubeDeformation(-0.45f, -0.1f, -0.05f))
                .texOffs(116, 269).addBox(-3.05f, 1.95f, -12.5f, 1, 3, 3, new CubeDeformation(-0.1f, -0.45f, -0.2f))
                .texOffs(32, 247).addBox(-1.9f, 1.3f, -10.9f, 2, 2, 6, new CubeDeformation(-0.45f, -0.1f, -0.3f))
                .texOffs(0, 276).addBox(-1.4f, 1.95f, -13, 1, 3, 3, new CubeDeformation(-0.1f, -0.45f, -0.2f))
                .texOffs(56, 269).addBox(-0.25f, 1.3f, -10.15f, 2, 2, 5, new CubeDeformation(-0.45f, -0.1f, -0.05f))
                .texOffs(8, 276).addBox(0.25f, 1.95f, -12.5f, 1, 3, 3, new CubeDeformation(-0.1f, -0.45f, -0.2f))
                .texOffs(70, 269).addBox(1.4f, 1.3f, -9.9f, 2, 2, 5, new CubeDeformation(-0.45f, -0.1f, -0.3f))
                .texOffs(16, 276).addBox(1.9f, 1.95f, -12, 1, 3, 3, new CubeDeformation(-0.1f, -0.45f, -0.2f)), PartPose.offset(2.8f, 6.4f, -3));
        p2.addOrReplaceChild("pata_meio_d", CubeListBuilder.create()
                .texOffs(82, 104).addBox(-4.1f, -2.3f, -2.5f, 6, 8, 5, new CubeDeformation(-0.3f, -0.3f, -0.2f))
                .texOffs(102, 117).addBox(-4.5f, 5, -4.7f, 6, 3, 7, new CubeDeformation(-0.3f, 0, -0.4f))
                .texOffs(42, 276).addBox(-0.2f, 6.225f, -6.7f, 1, 2, 3, new CubeDeformation(0, -0.275f, -0.4f))
                .texOffs(50, 276).addBox(-1.9f, 6.225f, -6.7f, 1, 2, 3, new CubeDeformation(0, -0.275f, -0.4f))
                .texOffs(58, 276).addBox(-3.6f, 6.225f, -6.7f, 1, 2, 3, new CubeDeformation(0, -0.275f, -0.4f)), PartPose.offset(-7.6f, 2, 2));
        p2.addOrReplaceChild("pata_meio_e", CubeListBuilder.create()
                .texOffs(104, 104).addBox(-1.9f, -2.3f, -2.5f, 6, 8, 5, new CubeDeformation(-0.3f, -0.3f, -0.2f))
                .texOffs(0, 129).addBox(-1.5f, 5, -4.7f, 6, 3, 7, new CubeDeformation(-0.3f, 0, -0.4f))
                .texOffs(66, 276).addBox(-0.8f, 6.225f, -6.7f, 1, 2, 3, new CubeDeformation(0, -0.275f, -0.4f))
                .texOffs(74, 276).addBox(0.9f, 6.225f, -6.7f, 1, 2, 3, new CubeDeformation(0, -0.275f, -0.4f))
                .texOffs(82, 276).addBox(2.6f, 6.225f, -6.7f, 1, 2, 3, new CubeDeformation(0, -0.275f, -0.4f)), PartPose.offset(7.6f, 2, 2));
        p2.addOrReplaceChild("pata_tras_d", CubeListBuilder.create()
                .texOffs(0, 90).addBox(-4.1f, -2.3f, -3, 6, 8, 6, new CubeDeformation(-0.3f, -0.3f, -0.4f))
                .texOffs(26, 129).addBox(-4.5f, 5, -4.7f, 6, 3, 7, new CubeDeformation(-0.3f, 0, -0.1f))
                .texOffs(90, 276).addBox(-0.2f, 6.225f, -7, 1, 2, 3, new CubeDeformation(0, -0.275f, -0.4f))
                .texOffs(98, 276).addBox(-1.9f, 6.225f, -7, 1, 2, 3, new CubeDeformation(0, -0.275f, -0.4f))
                .texOffs(106, 276).addBox(-3.6f, 6.225f, -7, 1, 2, 3, new CubeDeformation(0, -0.275f, -0.4f)), PartPose.offset(-7.6f, 2, 12.6f));
        p2.addOrReplaceChild("pata_tras_e", CubeListBuilder.create()
                .texOffs(24, 90).addBox(-1.9f, -2.3f, -3, 6, 8, 6, new CubeDeformation(-0.3f, -0.3f, -0.4f))
                .texOffs(52, 129).addBox(-1.5f, 5, -4.7f, 6, 3, 7, new CubeDeformation(-0.3f, 0, -0.1f))
                .texOffs(114, 276).addBox(-0.8f, 6.225f, -7, 1, 2, 3, new CubeDeformation(0, -0.275f, -0.4f))
                .texOffs(0, 282).addBox(0.9f, 6.225f, -7, 1, 2, 3, new CubeDeformation(0, -0.275f, -0.4f))
                .texOffs(8, 282).addBox(2.6f, 6.225f, -7, 1, 2, 3, new CubeDeformation(0, -0.275f, -0.4f)), PartPose.offset(7.6f, 2, 12.6f));
        return LayerDefinition.create(malha, 128, 512);
    }

    public static final AnimationDefinition RESPIRA = AnimationDefinition.Builder.withLength(3.6f).looping()
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.posVec(0, 0.3f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.6f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(4, 8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.7f, KeyframeAnimations.degreeVec(4, -8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(-2, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(-2, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(-2, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(-2, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(-2, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(-2, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_6", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(-2, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition ANDA = AnimationDefinition.Builder.withLength(1.2f).looping()
            .addAnimation("braco_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_meio_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_meio_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_tras_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_tras_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 4, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, -4, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 4, 3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cauda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, -12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 12, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -7, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 7, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, -7, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition SINO_DE_MINA = AnimationDefinition.Builder.withLength(3.75f)
            .addAnimation("placa_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.98f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.95f, KeyframeAnimations.degreeVec(-8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.83f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.05f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(-8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.25f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.68f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.05f, KeyframeAnimations.degreeVec(-8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.53f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1f, KeyframeAnimations.degreeVec(-8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.38f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(-8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.23f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(-8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_6", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.08f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.25f, KeyframeAnimations.degreeVec(-8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-6, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-14, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(-25, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(3, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.posVec(0, 5, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.posVec(0, 5.4f, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.posVec(0, -2, -1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.posVec(0, -0.5f, -1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.posVec(0, -1.4f, -1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.75f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(-62, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(-64, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(-62, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(-64, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition CINZEL = AnimationDefinition.Builder.withLength(2.3f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-10, 6, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(-14, -6, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.posVec(0, 4, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.posVec(0, 4, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.posVec(0, -1.5f, -4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.posVec(0, -1.2f, -4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-50, 0, -10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(-26, 0, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-78, 0, -16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(-80, 0, -16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(10, -34, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(8, -30, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mao_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(-28, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(-54, 0, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-78, 0, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(-80, 0, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(10, 34, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(8, 30, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mao_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(-28, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(16, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cauda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition BOLA = AnimationDefinition.Builder.withLength(4.1f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(117.5f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.9f, KeyframeAnimations.degreeVec(205, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(292.5f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1f, KeyframeAnimations.degreeVec(380, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(467.5f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(555, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(642.5f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.5f, KeyframeAnimations.degreeVec(730, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(817.5f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.7f, KeyframeAnimations.degreeVec(905, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.8f, KeyframeAnimations.degreeVec(992.5f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(1080, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(1080, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.posVec(0, 3, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.posVec(0, 9, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.posVec(0, 9, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.posVec(0, 9, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(1.05f, 1.15f, 0.74f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.scaleVec(1.05f, 1.15f, 0.74f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.scaleVec(1.05f, 1.15f, 0.74f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(84, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(84, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(84, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.7f, KeyframeAnimations.degreeVec(10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cauda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-96, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(-96, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(-96, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.7f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(51, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(51, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(51, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(-17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(-17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_6", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-51, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(-51, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(-51, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_meio_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_meio_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_meio_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_meio_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_tras_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_tras_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_tras_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_tras_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.1f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition RICOCHETE = AnimationDefinition.Builder.withLength(3.35f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(-40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(17.1429f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(74.2857f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(131.4286f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(188.5714f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(245.7143f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(302.8571f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(360, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(420, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.05f, KeyframeAnimations.degreeVec(505, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.15f, KeyframeAnimations.degreeVec(590, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(675, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(760, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(845, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(930, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.65f, KeyframeAnimations.degreeVec(1015, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.75f, KeyframeAnimations.degreeVec(1100, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.85f, KeyframeAnimations.degreeVec(1185, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.95f, KeyframeAnimations.degreeVec(1270, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.05f, KeyframeAnimations.degreeVec(1355, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(1440, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(1440, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 9, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.05f, KeyframeAnimations.posVec(0, 11, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.posVec(0, 9, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.posVec(0, 9, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.posVec(0, 9, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1.05f, 1.15f, 0.74f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.scaleVec(1.05f, 1.15f, 0.74f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.scaleVec(1.05f, 1.15f, 0.74f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(84, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(84, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(84, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.95f, KeyframeAnimations.degreeVec(10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cauda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-96, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(-96, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(-96, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(51, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(51, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(51, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(-17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(-17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_6", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-51, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(-51, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(-51, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_meio_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_meio_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_meio_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_meio_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_tras_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_tras_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_tras_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_tras_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition VIRADO = AnimationDefinition.Builder.withLength(2.2f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, 0, 70), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, 176), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 188), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(0, 0, 173), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(0, 0, 186), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 180), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, 290), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 360), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 9, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.posVec(0, 13, 4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.posVec(0, 1.5f, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.posVec(0, 1.5f, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.posVec(0, 7, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1.05f, 1.15f, 0.74f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(84, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(-10, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(-26, -16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(-14, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cauda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-96, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(51, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_6", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-51, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_meio_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_meio_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_meio_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_meio_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_tras_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_tras_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_tras_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pata_tras_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition QUEBRADA = AnimationDefinition.Builder.withLength(1.7f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(8, 0, 9), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(8, 0, 8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.posVec(0, -3, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.posVec(0, -3, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(20, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(24, -10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-30, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-28, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("braco_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-30, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-28, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-16, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-22, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("placa_6", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition MORTE = AnimationDefinition.Builder.withLength(0.9f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(-6, 0, 20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 78), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 76), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.posVec(0, -1.5f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.posVec(0, -1.5f, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();
}
