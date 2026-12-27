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

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/iven_duelista_veu.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class IvenMalha {
    private IvenMalha() {}

    public static LayerDefinition create() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition p1 = raiz.addOrReplaceChild("raiz_iven", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        PartDefinition p2 = p1.addOrReplaceChild("quadril", CubeListBuilder.create()
                .texOffs(0, 62).addBox(-4.5f, -2.9f, -2.5f, 9, 4, 5, new CubeDeformation(-0.27f, -0.45f, -0.18f))
                .texOffs(0, 71).addBox(-4.5f, -3.43f, -3, 9, 2, 6, new CubeDeformation(-0.11f, -0.19f, -0.485f))
                .texOffs(116, 121).addBox(-1.26f, -3.48f, -3.16f, 3, 2, 1, new CubeDeformation(-0.37f, -0.085f, -0.265f))
                .texOffs(0, 124).addBox(-0.76f, -3.46f, -3.44f, 2, 2, 1, new CubeDeformation(-0.285f, -0.465f, -0.44f))
                .texOffs(106, 129).addBox(0.17f, -2.96f, -3.58f, 1, 1, 1, new CubeDeformation(-0.08f, -0.39f, -0.395f)), PartPose.offset(0, -12, 0));
        PartDefinition p3 = p2.addOrReplaceChild("tronco", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-4, -11.4f, -2.5f, 8, 12, 5, new CubeDeformation(0, -0.2f, -0.275f))
                .texOffs(110, 124).addBox(-1.15f, -4.1f, -3.04f, 1, 1, 1, new CubeDeformation(-0.21f, -0.21f, -0.34f))
                .texOffs(114, 124).addBox(-0.97f, -5.95f, -3.04f, 1, 1, 1, new CubeDeformation(-0.21f, -0.21f, -0.34f))
                .texOffs(118, 124).addBox(-0.79f, -7.8f, -3.04f, 1, 1, 1, new CubeDeformation(-0.21f, -0.21f, -0.34f))
                .texOffs(0, 117).addBox(-4.5f, -9.5f, 1.82f, 9, 3, 1, new CubeDeformation(-0.44f, -0.25f, -0.345f))
                .texOffs(78, 71).addBox(-0.5f, -8.1f, 1.78f, 1, 6, 1, new CubeDeformation(-0.31f, -0.23f, -0.385f))
                .texOffs(94, 62).addBox(-4.5f, -11.82f, -4.28f, 9, 2, 6, new CubeDeformation(-0.14f, -0.055f, -0.055f))
                .texOffs(74, 99).addBox(-5.18f, -12.91f, 2.06f, 3, 3, 3, new CubeDeformation(-0.205f, -0.335f, -0.175f)), PartPose.offset(0, -1, 0));
        p3.addOrReplaceChild("tronco_r0", CubeListBuilder.create().texOffs(76, 53).addBox(-1, -4, -0.5f, 2, 8, 1, new CubeDeformation(-0.425f, -0.45f, -0.375f)), PartPose.offsetAndRotation(0.3f, -6, -2.32f, 0, 0, -0.1571f));
        p3.addOrReplaceChild("tronco_r1", CubeListBuilder.create().texOffs(16, 105).addBox(-4.5f, -4.95f, -0.45f, 9, 5, 1, new CubeDeformation(0, -0.05f, -0.3f)), PartPose.offsetAndRotation(0, -10.7f, 5.2f, -0.2269f, 0, 0));
        p3.addOrReplaceChild("tronco_r2", CubeListBuilder.create().texOffs(22, 30).addBox(-0.5f, -4.55f, -3.6f, 1, 5, 7, new CubeDeformation(-0.3f, -0.45f, -0.2f)), PartPose.offsetAndRotation(-5.2f, -10.8f, 2, 0, 0, -0.2443f));
        p3.addOrReplaceChild("tronco_r3", CubeListBuilder.create().texOffs(94, 30).addBox(-0.25f, -3.95f, -3.6f, 1, 4, 7, new CubeDeformation(-0.43f, -0.25f, -0.4f)), PartPose.offsetAndRotation(-5.2f, -10.8f, 2, 0, 0, -0.2443f));
        p3.addOrReplaceChild("tronco_r4", CubeListBuilder.create().texOffs(38, 30).addBox(-0.5f, -4.55f, -3.6f, 1, 5, 7, new CubeDeformation(-0.3f, -0.45f, -0.2f)), PartPose.offsetAndRotation(5.2f, -10.8f, 2, 0, 0, 0.2443f));
        p3.addOrReplaceChild("tronco_r5", CubeListBuilder.create().texOffs(110, 30).addBox(-0.75f, -3.95f, -3.6f, 1, 4, 7, new CubeDeformation(-0.43f, -0.25f, -0.4f)), PartPose.offsetAndRotation(5.2f, -10.8f, 2, 0, 0, 0.2443f));
        PartDefinition p4 = p3.addOrReplaceChild("cabeca", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5f, -8.74f, -3.94f, 9, 9, 8, new CubeDeformation(-0.45f, -0.47f, -0.02f))
                .texOffs(0, 53).addBox(-4.5f, -8.68f, 2.6f, 9, 7, 2, new CubeDeformation(-0.28f, -0.035f, -0.305f))
                .texOffs(40, 17).addBox(-4.5f, -9.61f, -4.5f, 9, 3, 9, new CubeDeformation(-0.06f, -0.38f, -0.155f))
                .texOffs(60, 0).addBox(3.01f, -7.92f, -3.93f, 2, 5, 8, new CubeDeformation(-0.435f, -0.065f, -0.235f))
                .texOffs(52, 53).addBox(3.13f, -7.05f, -0.2f, 2, 5, 4, new CubeDeformation(-0.405f, -0.025f, -0.095f))
                .texOffs(80, 0).addBox(-5.01f, -7.92f, -3.93f, 2, 5, 8, new CubeDeformation(-0.435f, -0.065f, -0.235f))
                .texOffs(64, 53).addBox(-5.13f, -7.05f, -0.2f, 2, 5, 4, new CubeDeformation(-0.405f, -0.025f, -0.095f))
                .texOffs(68, 111).addBox(2.63f, -8.1f, -5.15f, 2, 2, 2, new CubeDeformation(-0.395f, -0.165f, -0.485f))
                .texOffs(76, 111).addBox(1.47f, -8.67f, -5.15f, 2, 2, 2, new CubeDeformation(-0.37f, -0.305f, -0.485f))
                .texOffs(86, 86).addBox(-4.68f, -8.75f, -5.15f, 2, 4, 2, new CubeDeformation(-0.435f, -0.115f, -0.485f))
                .texOffs(0, 17).addBox(-5, -2.93f, -5.09f, 10, 3, 10, new CubeDeformation(-0.475f, -0.03f, -0.33f))
                .texOffs(58, 71).addBox(-2, -12.1f, 0.45f, 4, 3, 4, new CubeDeformation(-0.4f, -0.1f, -0.45f))
                .texOffs(42, 111).addBox(-2, -10.5f, 0.45f, 4, 1, 4, new CubeDeformation(-0.25f, -0.2f, -0.3f)), PartPose.offset(0, -11, 0));
        p4.addOrReplaceChild("cabeca_r0", CubeListBuilder.create().texOffs(22, 53).addBox(-3.5f, -0.5f, -4, 7, 1, 8, new CubeDeformation(-0.335f, -0.035f, -0.415f)), PartPose.offsetAndRotation(-0.68f, -9.2f, 0.34f, 0, 0, 0.0698f));
        p4.addOrReplaceChild("cabeca_r1", CubeListBuilder.create().texOffs(84, 111).addBox(-2.5f, -1, -1, 5, 2, 2, new CubeDeformation(-0.055f, -0.02f, -0.485f)), PartPose.offsetAndRotation(-0.4f, -7.73f, -4.15f, 0, 0, 0.1047f));
        p4.addOrReplaceChild("cabeca_r2", CubeListBuilder.create().texOffs(34, 111).addBox(-1, -1.5f, -1, 2, 3, 2, new CubeDeformation(-0.29f, -0.095f, -0.485f)), PartPose.offsetAndRotation(-2.14f, -7.1f, -4.15f, 0, 0, 0.1222f));
        p4.addOrReplaceChild("cabeca_r3", CubeListBuilder.create().texOffs(98, 111).addBox(-2.5f, -1, -1, 5, 2, 2, new CubeDeformation(-0.12f, -0.32f, -0.485f)), PartPose.offsetAndRotation(-1.23f, -8.72f, -4.15f, 0, 0, 0.1222f));
        p4.addOrReplaceChild("cabeca_r4", CubeListBuilder.create().texOffs(86, 117).addBox(-4.5f, -1, -0.5f, 9, 2, 1, new CubeDeformation(-0.035f, -0.48f, -0.23f)), PartPose.offsetAndRotation(0, -1.62f, -4.8f, 0, 0, 0.1222f));
        p4.addOrReplaceChild("cabeca_r5", CubeListBuilder.create().texOffs(68, 124).addBox(-4.5f, -0.5f, -0.5f, 9, 1, 1, new CubeDeformation(-0.065f, -0.31f, -0.28f)), PartPose.offsetAndRotation(0, -2.53f, -4.79f, 0, 0, -0.0524f));
        p4.addOrReplaceChild("cabeca_r6", CubeListBuilder.create().texOffs(88, 124).addBox(-5, -0.5f, -0.5f, 10, 1, 1, new CubeDeformation(-0.4f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, -10.9f, 2.4f, 0, 0, 0.2443f));
        p4.addOrReplaceChild("cabeca_r7", CubeListBuilder.create().texOffs(106, 117).addBox(-5.15f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.05f, -0.3f, 0)), PartPose.offsetAndRotation(0, -10.9f, 2.4f, 0, 0, 0.2443f));
        p4.addOrReplaceChild("cabeca_r8", CubeListBuilder.create().texOffs(90, 62).addBox(-0.45f, 0, -0.49f, 1, 7, 1, new CubeDeformation(-0.05f, 0, -0.39f)), PartPose.offsetAndRotation(0.8f, -10.2f, 4.6f, -0.1571f, 0, -0.0873f));
        p4.addOrReplaceChild("cabeca_r9", CubeListBuilder.create().texOffs(74, 71).addBox(-0.55f, -0.3f, -0.49f, 1, 6, 1, new CubeDeformation(-0.05f, -0.3f, -0.39f)), PartPose.offsetAndRotation(-0.8f, -10.2f, 4.6f, -0.2094f, 0, 0.1047f));
        p4.addOrReplaceChild("mascara", CubeListBuilder.create()
                .texOffs(72, 62).addBox(-4, -3.62f, -0.63f, 8, 7, 1, new CubeDeformation(-0.01f, -0.085f, -0.085f))
                .texOffs(54, 71).addBox(1.66f, -3.57f, -1.08f, 1, 6, 1, new CubeDeformation(-0.345f, -0.135f, -0.45f))
                .texOffs(26, 124).addBox(1.51f, -2.5f, -1.11f, 1, 1, 1, new CubeDeformation(-0.4f, -0.22f, -0.45f))
                .texOffs(30, 124).addBox(0.64f, -0.89f, -1.17f, 3, 1, 1, new CubeDeformation(-0.365f, -0.155f, -0.39f))
                .texOffs(38, 124).addBox(-3.64f, -0.89f, -1.17f, 3, 1, 1, new CubeDeformation(-0.365f, -0.155f, -0.39f))
                .texOffs(46, 124).addBox(-4, -3.65f, -1.45f, 8, 1, 1, new CubeDeformation(-0.3f, -0.25f, -0.35f))
                .texOffs(58, 111).addBox(-1, -6.05f, -1.525f, 2, 3, 1, new CubeDeformation(-0.45f, -0.15f, -0.325f))
                .texOffs(64, 124).addBox(-0.5f, -3.95f, -1.75f, 1, 1, 1, new CubeDeformation(-0.15f, -0.05f, -0.4f))
                .texOffs(64, 111).addBox(-2.625f, -0.35f, -1.115f, 1, 3, 1, new CubeDeformation(-0.325f, -0.25f, -0.455f)), PartPose.offset(0, -4, -3.9f));
        PartDefinition p6 = p3.addOrReplaceChild("braco_dir", CubeListBuilder.create()
                .texOffs(76, 17).addBox(-2.5f, -1.5f, -2.5f, 5, 7, 5, new CubeDeformation(-0.425f, -0.43f, -0.37f)), PartPose.offset(-6.34f, -10, 0));
        PartDefinition p7 = p6.addOrReplaceChild("cotovelo_dir", CubeListBuilder.create()
                .texOffs(44, 42).addBox(-2, -0.6f, -2.5f, 4, 5, 5, new CubeDeformation(-0.03f, -0.15f, -0.46f))
                .texOffs(102, 71).addBox(-2.5f, 2.66f, -2.5f, 5, 2, 5, new CubeDeformation(-0.405f, -0.345f, -0.36f))
                .texOffs(54, 93).addBox(-2.5f, 2.65f, -2.5f, 5, 1, 5, new CubeDeformation(-0.375f, -0.38f, -0.34f)), PartPose.offsetAndRotation(0, 5, 0, -0.384f, 0, 0));
        p7.addOrReplaceChild("cotovelo_dir_r0", CubeListBuilder.create().texOffs(0, 93).addBox(-2, -0.5f, -2.5f, 4, 1, 5, new CubeDeformation(0.005f, -0.205f, -0.435f)), PartPose.offsetAndRotation(0, 0.32f, 0, 0, 0, -0.0698f));
        p7.addOrReplaceChild("cotovelo_dir_r1", CubeListBuilder.create().texOffs(18, 93).addBox(-2, -0.5f, -2.5f, 4, 1, 5, new CubeDeformation(0.005f, -0.205f, -0.435f)), PartPose.offsetAndRotation(0, 1.5f, 0, 0, 0, 0.0698f));
        p7.addOrReplaceChild("cotovelo_dir_r2", CubeListBuilder.create().texOffs(36, 93).addBox(-2, -0.5f, -2.5f, 4, 1, 5, new CubeDeformation(0.005f, -0.205f, -0.435f)), PartPose.offsetAndRotation(0, 2.68f, 0, 0, 0, -0.0698f));
        PartDefinition p8 = p7.addOrReplaceChild("mao_dir", CubeListBuilder.create()
                .texOffs(82, 71).addBox(-2, -0.19f, -2, 4, 3, 4, new CubeDeformation(-0.155f, -0.075f, -0.1f))
                .texOffs(20, 117).addBox(0.59f, 0.04f, -2.57f, 2, 2, 2, new CubeDeformation(-0.48f, -0.26f, -0.36f)), PartPose.offset(0, 4, 0));
        PartDefinition p9 = p8.addOrReplaceChild("contratempo", CubeListBuilder.create(), PartPose.offsetAndRotation(0, 1.39f, 0, 0, 0.8901f, 0));
        PartDefinition p10 = p9.addOrReplaceChild("inclinacao", CubeListBuilder.create(), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 2.2864f));
        p10.addOrReplaceChild("empunhadura", CubeListBuilder.create()
                .texOffs(98, 71).addBox(-0.5f, -2.9285f, -0.5f, 1, 6, 1, new CubeDeformation(-0.0174f, -0.0327f, 0.0005f))
                .texOffs(110, 117).addBox(-1, 2.7174f, -1, 2, 1, 2, new CubeDeformation(-0.3136f, -0.1354f, -0.3494f))
                .texOffs(122, 124).addBox(-0.5f, 3.1822f, -0.5f, 1, 1, 1, new CubeDeformation(-0.0174f, -0.3392f, -0.0066f))
                .texOffs(118, 117).addBox(-1, 1.8952f, -1, 2, 1, 2, new CubeDeformation(-0.4745f, -0.3605f, -0.4495f))
                .texOffs(0, 121).addBox(-1, 1.0515f, -1, 2, 1, 2, new CubeDeformation(-0.4745f, -0.3605f, -0.4495f))
                .texOffs(8, 121).addBox(-1, 0.2078f, -1, 2, 1, 2, new CubeDeformation(-0.4745f, -0.3605f, -0.4495f))
                .texOffs(16, 121).addBox(-1, -0.6359f, -1, 2, 1, 2, new CubeDeformation(-0.4745f, -0.3605f, -0.4495f))
                .texOffs(24, 121).addBox(-1, -1.4795f, -1, 2, 1, 2, new CubeDeformation(-0.4745f, -0.3606f, -0.4495f))
                .texOffs(32, 121).addBox(-1, -2.3232f, -1, 2, 1, 2, new CubeDeformation(-0.4745f, -0.3605f, -0.4495f)), PartPose.offset(0, 0, 0));
        p10.addOrReplaceChild("guarda_latao", CubeListBuilder.create()
                .texOffs(40, 121).addBox(-1, -0.1425f, -1, 2, 1, 2, new CubeDeformation(-0.2492f, -0.0352f, -0.2421f))
                .texOffs(48, 121).addBox(-2.5f, -0.7717f, -1, 5, 1, 2, new CubeDeformation(-0.212f, -0.2283f, -0.0419f))
                .texOffs(62, 121).addBox(-2.5f, -1.1078f, -1, 5, 1, 2, new CubeDeformation(-0.2263f, -0.4213f, -0.024f))
                .texOffs(28, 117).addBox(1.6235f, -1.0501f, -1, 1, 2, 2, new CubeDeformation(-0.2748f, -0.3422f, -0.0526f))
                .texOffs(34, 117).addBox(-2.6236f, -1.0501f, -1, 1, 2, 2, new CubeDeformation(-0.2748f, -0.3422f, -0.0526f))
                .texOffs(0, 127).addBox(-1, -1.6225f, -0.5f, 2, 1, 1, new CubeDeformation(-0.2314f, -0.0889f, -0.0388f)), PartPose.offset(0, -2.86f, 0));
        p10.addOrReplaceChild("lamina", CubeListBuilder.create()
                .texOffs(94, 86).addBox(-1.0251f, -5.7175f, -0.5f, 1, 5, 1, new CubeDeformation(-0.2958f, 0.0025f, -0.2354f))
                .texOffs(98, 86).addBox(-0.4417f, -5.7175f, -0.5f, 1, 5, 1, new CubeDeformation(-0.1208f, 0.0025f, -0.2308f))
                .texOffs(102, 86).addBox(0.0835f, -5.7175f, -0.5f, 1, 5, 1, new CubeDeformation(-0.3541f, 0.0025f, -0.3016f))
                .texOffs(106, 86).addBox(-0.6574f, -5.7175f, -0.5f, 1, 5, 1, new CubeDeformation(-0.45f, 0.0025f, -0.2179f))
                .texOffs(110, 86).addBox(-1.0019f, -10.365f, -0.5f, 1, 5, 1, new CubeDeformation(-0.3048f, -0.355f, -0.2447f))
                .texOffs(114, 86).addBox(-0.4442f, -10.365f, -0.5f, 1, 5, 1, new CubeDeformation(-0.1375f, -0.355f, -0.2401f))
                .texOffs(118, 86).addBox(0.0577f, -10.365f, -0.5f, 1, 5, 1, new CubeDeformation(-0.3606f, -0.355f, -0.3086f))
                .texOffs(122, 86).addBox(-0.6574f, -10.365f, -0.5f, 1, 5, 1, new CubeDeformation(-0.45f, -0.355f, -0.2272f))
                .texOffs(40, 117).addBox(-1.0385f, -12.94f, -0.5f, 1, 3, 1, new CubeDeformation(-0.3129f, -0.07f, -0.254f))
                .texOffs(44, 117).addBox(-0.5038f, -12.94f, -0.5f, 1, 3, 1, new CubeDeformation(-0.1524f, -0.07f, -0.2494f))
                .texOffs(48, 117).addBox(-0.0224f, -12.94f, -0.5f, 1, 3, 1, new CubeDeformation(-0.3663f, -0.07f, -0.3155f))
                .texOffs(52, 117).addBox(-0.7146f, -12.94f, -0.5f, 1, 3, 1, new CubeDeformation(-0.45f, -0.07f, -0.2365f))
                .texOffs(56, 117).addBox(-1.1226f, -15.4425f, -0.5f, 1, 3, 1, new CubeDeformation(-0.3218f, -0.4275f, -0.2633f))
                .texOffs(60, 117).addBox(-0.6135f, -15.4425f, -0.5f, 1, 3, 1, new CubeDeformation(-0.1691f, -0.4275f, -0.2587f))
                .texOffs(64, 117).addBox(-0.1554f, -15.4425f, -0.5f, 1, 3, 1, new CubeDeformation(-0.3727f, -0.4275f, -0.3225f))
                .texOffs(68, 117).addBox(-0.8217f, -15.4425f, -0.5f, 1, 3, 1, new CubeDeformation(-0.4499f, -0.4275f, -0.2458f))
                .texOffs(6, 127).addBox(-0.4142f, -1.7156f, -0.5f, 1, 1, 1, new CubeDeformation(-0.3355f, -0.3355f, -0.2069f))
                .texOffs(10, 127).addBox(-0.4142f, -2.3162f, -0.5f, 1, 1, 1, new CubeDeformation(-0.3355f, -0.3355f, -0.2069f))
                .texOffs(14, 127).addBox(-0.4142f, -2.9167f, -0.5f, 1, 1, 1, new CubeDeformation(-0.3355f, -0.3356f, -0.2069f))
                .texOffs(18, 127).addBox(-0.4142f, -3.5174f, -0.5f, 1, 1, 1, new CubeDeformation(-0.3355f, -0.3355f, -0.2069f))
                .texOffs(22, 127).addBox(-0.4142f, -3.9321f, -0.5f, 1, 1, 1, new CubeDeformation(-0.2712f, -0.4642f, -0.2069f))
                .texOffs(26, 127).addBox(-0.2211f, -4.1179f, -0.5f, 1, 1, 1, new CubeDeformation(-0.4643f, -0.3391f, -0.2069f))
                .texOffs(30, 127).addBox(-0.4142f, -4.3038f, -0.5f, 1, 1, 1, new CubeDeformation(-0.2712f, -0.4642f, -0.2069f))
                .texOffs(34, 127).addBox(-0.6073f, -4.1179f, -0.5f, 1, 1, 1, new CubeDeformation(-0.4643f, -0.3391f, -0.2069f)), PartPose.offset(0, -3.575f, 0));
        p10.addOrReplaceChild("ponta", CubeListBuilder.create()
                .texOffs(76, 121).addBox(-1.2179f, -1.9295f, -0.5f, 1, 2, 1, new CubeDeformation(-0.3348f, -0.0705f, -0.2726f))
                .texOffs(80, 121).addBox(-0.746f, -1.9295f, -0.5f, 1, 2, 1, new CubeDeformation(-0.1933f, -0.0705f, -0.268f))
                .texOffs(84, 121).addBox(-0.3213f, -1.9295f, -0.5f, 1, 2, 1, new CubeDeformation(-0.3821f, -0.0705f, -0.3295f))
                .texOffs(88, 121).addBox(-0.9505f, -1.9295f, -0.5f, 1, 2, 1, new CubeDeformation(-0.45f, -0.0705f, -0.2551f))
                .texOffs(92, 121).addBox(-1.31f, -3.6097f, -0.5f, 1, 2, 1, new CubeDeformation(-0.3519f, -0.2492f, -0.2819f))
                .texOffs(96, 121).addBox(-0.8867f, -3.6097f, -0.5f, 1, 2, 1, new CubeDeformation(-0.2248f, -0.2492f, -0.2773f))
                .texOffs(100, 121).addBox(-0.5057f, -3.6097f, -0.5f, 1, 2, 1, new CubeDeformation(-0.3942f, -0.2492f, -0.3364f))
                .texOffs(104, 121).addBox(-1.3789f, -5.004f, -0.5f, 1, 2, 1, new CubeDeformation(-0.3779f, -0.3565f, -0.2912f))
                .texOffs(108, 121).addBox(-1.03f, -5.004f, -0.5f, 1, 2, 1, new CubeDeformation(-0.2732f, -0.3565f, -0.2866f))
                .texOffs(112, 121).addBox(-0.716f, -5.004f, -0.5f, 1, 2, 1, new CubeDeformation(-0.4127f, -0.3565f, -0.3434f))
                .texOffs(38, 127).addBox(-1.4584f, -5.5407f, -0.5f, 1, 1, 1, new CubeDeformation(-0.4109f, -0.1067f, -0.3005f))
                .texOffs(42, 127).addBox(-1.2039f, -5.5407f, -0.5f, 1, 1, 1, new CubeDeformation(-0.3346f, -0.1067f, -0.2959f))
                .texOffs(46, 127).addBox(-0.9748f, -5.5407f, -0.5f, 1, 1, 1, new CubeDeformation(-0.4364f, -0.1067f, -0.3504f))
                .texOffs(50, 127).addBox(-1.5528f, -6.1663f, -0.5f, 1, 1, 1, new CubeDeformation(-0.4409f, -0.2676f, -0.3098f))
                .texOffs(54, 127).addBox(-1.384f, -6.1663f, -0.5f, 1, 1, 1, new CubeDeformation(-0.3903f, -0.2676f, -0.3052f))
                .texOffs(58, 127).addBox(-1.2322f, -6.1663f, -0.5f, 1, 1, 1, new CubeDeformation(-0.4579f, -0.2676f, -0.3574f))
                .texOffs(62, 127).addBox(-1.6232f, -6.5953f, -0.5f, 1, 1, 1, new CubeDeformation(-0.472f, -0.3034f, -0.3191f))
                .texOffs(66, 127).addBox(-1.5431f, -6.5953f, -0.5f, 1, 1, 1, new CubeDeformation(-0.448f, -0.3034f, -0.3145f))
                .texOffs(70, 127).addBox(-1.471f, -6.5953f, -0.5f, 1, 1, 1, new CubeDeformation(-0.48f, -0.3034f, -0.3643f)), PartPose.offset(0, -18.59f, 0));
        p6.addOrReplaceChild("ombreira", CubeListBuilder.create()
                .texOffs(0, 79).addBox(-2.5f, 1.08f, -2.5f, 5, 2, 5, new CubeDeformation(-0.09f, -0.065f, -0.05f))
                .texOffs(74, 93).addBox(-2.5f, 2.39f, -2.5f, 5, 1, 5, new CubeDeformation(-0.05f, -0.34f, -0.01f))
                .texOffs(82, 53).addBox(-3, -0.93f, -3, 6, 3, 6, new CubeDeformation(-0.435f, -0.38f, -0.42f))
                .texOffs(94, 93).addBox(-2.5f, -1.16f, -2.5f, 5, 1, 5, new CubeDeformation(-0.26f, -0.24f, -0.155f))
                .texOffs(74, 127).addBox(1.26f, 0.07f, -3.14f, 1, 1, 1, new CubeDeformation(-0.235f, -0.23f, -0.39f))
                .texOffs(78, 127).addBox(-2.26f, 0.07f, -3.14f, 1, 1, 1, new CubeDeformation(-0.235f, -0.23f, -0.39f)), PartPose.offset(0, -0.8f, 0));
        PartDefinition p16 = p3.addOrReplaceChild("braco_esq", CubeListBuilder.create()
                .texOffs(96, 17).addBox(-2.5f, -1.5f, -2.5f, 5, 7, 5, new CubeDeformation(-0.425f, -0.43f, -0.37f))
                .texOffs(0, 30).addBox(-2.39f, -1.6f, -3, 5, 6, 6, new CubeDeformation(0, 0, -0.25f))
                .texOffs(56, 79).addBox(-2.89f, -1.825f, -3, 6, 1, 6, new CubeDeformation(-0.4f, -0.075f, -0.15f)), PartPose.offset(6.34f, -10, 0));
        PartDefinition p17 = p16.addOrReplaceChild("cotovelo_esq", CubeListBuilder.create()
                .texOffs(62, 42).addBox(-2, -0.6f, -2.5f, 4, 5, 5, new CubeDeformation(-0.03f, -0.15f, -0.46f))
                .texOffs(36, 79).addBox(-2.5f, 2.66f, -2.5f, 5, 2, 5, new CubeDeformation(-0.405f, -0.345f, -0.36f))
                .texOffs(54, 99).addBox(-2.5f, 2.65f, -2.5f, 5, 1, 5, new CubeDeformation(-0.375f, -0.38f, -0.34f)), PartPose.offsetAndRotation(0, 5, 0, -0.1396f, 0, 0));
        p17.addOrReplaceChild("cotovelo_esq_r0", CubeListBuilder.create().texOffs(0, 99).addBox(-2, -0.5f, -2.5f, 4, 1, 5, new CubeDeformation(0.005f, -0.205f, -0.435f)), PartPose.offsetAndRotation(0, 0.32f, 0, 0, 0, -0.0698f));
        p17.addOrReplaceChild("cotovelo_esq_r1", CubeListBuilder.create().texOffs(18, 99).addBox(-2, -0.5f, -2.5f, 4, 1, 5, new CubeDeformation(0.005f, -0.205f, -0.435f)), PartPose.offsetAndRotation(0, 1.5f, 0, 0, 0, 0.0698f));
        p17.addOrReplaceChild("cotovelo_esq_r2", CubeListBuilder.create().texOffs(36, 99).addBox(-2, -0.5f, -2.5f, 4, 1, 5, new CubeDeformation(0.005f, -0.205f, -0.435f)), PartPose.offsetAndRotation(0, 2.68f, 0, 0, 0, -0.0698f));
        p17.addOrReplaceChild("mao_esq", CubeListBuilder.create()
                .texOffs(20, 79).addBox(-2, -0.19f, -2, 4, 3, 4, new CubeDeformation(-0.155f, -0.075f, -0.1f))
                .texOffs(72, 117).addBox(-2.59f, 0.04f, -2.57f, 2, 2, 2, new CubeDeformation(-0.48f, -0.26f, -0.36f)), PartPose.offset(0, 4, 0));
        PartDefinition p19 = p3.addOrReplaceChild("veu_raiz", CubeListBuilder.create()
                .texOffs(0, 105).addBox(-6.5f, -2.5f, -0.5f, 7, 5, 1, new CubeDeformation(-0.315f, -0.3f, -0.22f))
                .texOffs(74, 129).addBox(-6.5f, 1.55f, -0.5f, 7, 1, 1, new CubeDeformation(-0.315f, -0.335f, -0.195f))
                .texOffs(90, 129).addBox(-6.5f, -2.37f, -0.5f, 7, 1, 1, new CubeDeformation(-0.315f, -0.31f, -0.205f)), PartPose.offsetAndRotation(-3.4f, -11.75f, 4.47f, 0, 0.2094f, 0.2269f));
        PartDefinition p20 = p19.addOrReplaceChild("veu_meio", CubeListBuilder.create()
                .texOffs(106, 99).addBox(-7, -2.5f, -0.5f, 8, 5, 1, new CubeDeformation(-0.165f, -0.3f, -0.23f))
                .texOffs(38, 129).addBox(-7, 1.55f, -0.5f, 8, 1, 1, new CubeDeformation(-0.165f, -0.335f, -0.205f))
                .texOffs(56, 129).addBox(-7, -2.37f, -0.5f, 8, 1, 1, new CubeDeformation(-0.165f, -0.31f, -0.215f)), PartPose.offsetAndRotation(-6, 0, 0, 0, -0.1222f, -0.4014f));
        p20.addOrReplaceChild("veu_ponta", CubeListBuilder.create()
                .texOffs(86, 99).addBox(-8.8f, -2.5f, -0.5f, 9, 5, 1, new CubeDeformation(-0.02f, -0.3f, -0.22f))
                .texOffs(82, 127).addBox(-8.8f, 1.55f, -0.5f, 9, 1, 1, new CubeDeformation(-0.02f, -0.335f, -0.195f))
                .texOffs(102, 127).addBox(-8.8f, -2.37f, -0.5f, 9, 1, 1, new CubeDeformation(-0.02f, -0.31f, -0.205f))
                .texOffs(122, 127).addBox(-8.59f, 0.05f, -0.5f, 2, 1, 1, new CubeDeformation(-0.485f, 0.01f, -0.1775f))
                .texOffs(0, 129).addBox(-7.04f, 0.05f, -0.5f, 2, 1, 1, new CubeDeformation(-0.485f, 0.01f, -0.1775f))
                .texOffs(6, 129).addBox(-5.49f, 0.05f, -0.5f, 2, 1, 1, new CubeDeformation(-0.485f, 0.01f, -0.1775f))
                .texOffs(12, 129).addBox(-3.94f, 0.05f, -0.5f, 2, 1, 1, new CubeDeformation(-0.485f, 0.01f, -0.1775f))
                .texOffs(18, 129).addBox(-2.39f, 0.51f, -0.5f, 2, 1, 1, new CubeDeformation(-0.455f, -0.415f, -0.1775f))
                .texOffs(24, 129).addBox(-1.43f, 0.05f, -0.5f, 1, 1, 1, new CubeDeformation(-0.415f, -0.12f, -0.1775f))
                .texOffs(28, 129).addBox(-2.39f, -0.41f, -0.5f, 2, 1, 1, new CubeDeformation(-0.455f, -0.415f, -0.1775f))
                .texOffs(34, 129).addBox(-2.35f, 0.05f, -0.5f, 1, 1, 1, new CubeDeformation(-0.415f, -0.12f, -0.1775f)), PartPose.offsetAndRotation(-6, 0, 0, 0, -0.1745f, 0.2443f));
        p2.addOrReplaceChild("perfurador", CubeListBuilder.create()
                .texOffs(6, 124).addBox(-0.51f, -0.71f, -0.61f, 1, 2, 1, new CubeDeformation(-0.16f, -0.11f, -0.29f))
                .texOffs(80, 117).addBox(-1.01f, 0.38f, -0.67f, 2, 3, 1, new CubeDeformation(-0.195f, -0.27f, -0.245f))
                .texOffs(110, 129).addBox(-1.01f, 0.28f, -0.98f, 2, 1, 1, new CubeDeformation(-0.09f, -0.305f, -0.36f))
                .texOffs(116, 129).addBox(-0.19f, 1.05f, -0.97f, 1, 1, 1, new CubeDeformation(-0.34f, -0.31f, -0.42f))
                .texOffs(120, 129).addBox(-0.8f, 1.05f, -0.97f, 1, 1, 1, new CubeDeformation(-0.34f, -0.31f, -0.42f))
                .texOffs(124, 129).addBox(-0.19f, 1.74f, -0.97f, 1, 1, 1, new CubeDeformation(-0.34f, -0.31f, -0.42f))
                .texOffs(0, 131).addBox(-0.8f, 1.74f, -0.97f, 1, 1, 1, new CubeDeformation(-0.34f, -0.31f, -0.42f)), PartPose.offsetAndRotation(-2.99f, -2, -2.7f, 0, 0, -0.1222f));
        PartDefinition p23 = p2.addOrReplaceChild("coxa_dir", CubeListBuilder.create()
                .texOffs(54, 30).addBox(-2.5f, -0.49f, -2.5f, 5, 7, 5, new CubeDeformation(-0.43f, -0.2f, -0.42f)), PartPose.offset(-2.24f, -0.7f, 0));
        p23.addOrReplaceChild("joelho_dir", CubeListBuilder.create()
                .texOffs(80, 42).addBox(-2.5f, -0.34f, -2.5f, 5, 5, 5, new CubeDeformation(-0.48f, 0.01f, -0.475f))
                .texOffs(80, 79).addBox(-2.5f, -0.49f, -2.5f, 5, 2, 5, new CubeDeformation(-0.355f, -0.34f, -0.32f))
                .texOffs(36, 105).addBox(-2.5f, -0.61f, -2.5f, 5, 1, 5, new CubeDeformation(-0.335f, -0.385f, -0.295f))
                .texOffs(28, 62).addBox(-2.5f, 3.32f, -3.48f, 5, 3, 6, new CubeDeformation(-0.37f, -0.47f, -0.41f))
                .texOffs(100, 79).addBox(-2.5f, 5.61f, -3.49f, 5, 1, 6, new CubeDeformation(-0.345f, -0.13f, -0.37f))
                .texOffs(56, 105).addBox(-2.5f, 3.05f, -2.5f, 5, 1, 5, new CubeDeformation(-0.38f, -0.13f, -0.39f))
                .texOffs(4, 131).addBox(-2.65f, 3.04f, -1.5f, 1, 1, 1, new CubeDeformation(-0.385f, -0.245f, -0.245f)), PartPose.offset(0, 6.22f, 0));
        PartDefinition p25 = p2.addOrReplaceChild("aba_dir", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-2.5f, -0.08f, -3, 5, 5, 6, new CubeDeformation(-0.4f, -0.1f, -0.44f))
                .texOffs(0, 86).addBox(-2.5f, 4.24f, -3, 5, 1, 6, new CubeDeformation(-0.38f, -0.305f, -0.42f))
                .texOffs(76, 105).addBox(1.41f, -0.24f, -3.12f, 1, 5, 1, new CubeDeformation(-0.36f, -0.235f, -0.425f)), PartPose.offsetAndRotation(-2.24f, -1.62f, 0, 0, 0, 0.1047f));
        p25.addOrReplaceChild("aba_dir_r0", CubeListBuilder.create().texOffs(30, 71).addBox(-2.5f, -3.5f, -0.5f, 5, 7, 1, new CubeDeformation(-0.46f, -0.16f, -0.195f)), PartPose.offsetAndRotation(0, 4.1f, 2.82f, 0.1047f, 0, 0));
        p25.addOrReplaceChild("aba_dir_r1", CubeListBuilder.create().texOffs(80, 105).addBox(-2.05f, -0.3f, -0.48f, 4, 5, 1, new CubeDeformation(-0.1f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0.04f, 7.12f, 2.8f, 0.1745f, 0, 0));
        p25.addOrReplaceChild("aba_dir_r2", CubeListBuilder.create().texOffs(10, 124).addBox(-2.075f, 3.95f, -0.48f, 3, 2, 1, new CubeDeformation(-0.125f, -0.35f, -0.34f)), PartPose.offsetAndRotation(0.04f, 7.12f, 2.8f, 0.1745f, 0, 0));
        PartDefinition p26 = p2.addOrReplaceChild("coxa_esq", CubeListBuilder.create()
                .texOffs(74, 30).addBox(-2.5f, -0.49f, -2.5f, 5, 7, 5, new CubeDeformation(-0.43f, -0.2f, -0.42f)), PartPose.offset(2.24f, -0.7f, 0));
        p26.addOrReplaceChild("joelho_esq", CubeListBuilder.create()
                .texOffs(100, 42).addBox(-2.5f, -0.34f, -2.5f, 5, 5, 5, new CubeDeformation(-0.48f, 0.01f, -0.475f))
                .texOffs(22, 86).addBox(-2.5f, -0.49f, -2.5f, 5, 2, 5, new CubeDeformation(-0.355f, -0.34f, -0.32f))
                .texOffs(90, 105).addBox(-2.5f, -0.61f, -2.5f, 5, 1, 5, new CubeDeformation(-0.335f, -0.385f, -0.295f))
                .texOffs(50, 62).addBox(-2.5f, 3.32f, -3.48f, 5, 3, 6, new CubeDeformation(-0.37f, -0.47f, -0.41f))
                .texOffs(42, 86).addBox(-2.5f, 5.61f, -3.49f, 5, 1, 6, new CubeDeformation(-0.345f, -0.13f, -0.37f))
                .texOffs(0, 111).addBox(-2.5f, 3.05f, -2.5f, 5, 1, 5, new CubeDeformation(-0.38f, -0.13f, -0.39f))
                .texOffs(8, 131).addBox(1.65f, 3.04f, -1.5f, 1, 1, 1, new CubeDeformation(-0.385f, -0.245f, -0.245f)), PartPose.offset(0, 6.22f, 0));
        PartDefinition p28 = p2.addOrReplaceChild("aba_esq", CubeListBuilder.create()
                .texOffs(22, 42).addBox(-2.5f, -0.08f, -3, 5, 5, 6, new CubeDeformation(-0.4f, -0.1f, -0.44f))
                .texOffs(64, 86).addBox(-2.5f, 4.24f, -3, 5, 1, 6, new CubeDeformation(-0.38f, -0.305f, -0.42f))
                .texOffs(20, 111).addBox(-2.41f, -0.24f, -3.12f, 1, 5, 1, new CubeDeformation(-0.36f, -0.235f, -0.425f)), PartPose.offsetAndRotation(2.24f, -1.62f, 0, 0, 0, -0.1047f));
        p28.addOrReplaceChild("aba_esq_r0", CubeListBuilder.create().texOffs(42, 71).addBox(-2.5f, -3.5f, -0.5f, 5, 7, 1, new CubeDeformation(-0.46f, -0.16f, -0.195f)), PartPose.offsetAndRotation(0, 4.1f, 2.82f, 0.1047f, 0, 0));
        p28.addOrReplaceChild("aba_esq_r1", CubeListBuilder.create().texOffs(24, 111).addBox(-1.95f, -0.3f, -0.48f, 4, 5, 1, new CubeDeformation(-0.1f, -0.3f, -0.3f)), PartPose.offsetAndRotation(-0.04f, 7.12f, 2.8f, 0.1745f, 0, 0));
        p28.addOrReplaceChild("aba_esq_r2", CubeListBuilder.create().texOffs(18, 124).addBox(-0.925f, 3.95f, -0.48f, 3, 2, 1, new CubeDeformation(-0.125f, -0.35f, -0.34f)), PartPose.offsetAndRotation(-0.04f, 7.12f, 2.8f, 0.1745f, 0, 0));
        return LayerDefinition.create(malha, 128, 256);
    }

    public static final AnimationDefinition VIGILIA = AnimationDefinition.Builder.withLength(3).looping()
            .addAnimation("tronco", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.5f, KeyframeAnimations.posVec(0, 0.22f, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(3, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(2, -3, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(3, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("braco_dir", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(3, 0, 2), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(3, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("veu_raiz", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 5, 3), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(3, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("veu_meio", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, -5, -3), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.75f, KeyframeAnimations.degreeVec(0, 4, 7), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(3, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("veu_ponta", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 8, 7), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, -6, -10), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(3, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR))).build();

    public static final AnimationDefinition SAUDACAO = AnimationDefinition.Builder.withLength(1.8f)
            .addAnimation("tronco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-12, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.98f, KeyframeAnimations.degreeVec(-12, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.65f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("cotovelo_dir", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(36, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1, KeyframeAnimations.degreeVec(36, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("inclinacao", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 0, -36), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 0, -36), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("veu_ponta", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(0, 7, -14), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR))).build();

    public static final AnimationDefinition INTERVALO = AnimationDefinition.Builder.withLength(1.6f)
            .addAnimation("tronco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 14, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, -9, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(0, -9, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("inclinacao", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, -64), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 4), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(0, 0, 4), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("braco_dir", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(23, 0, 13), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(10, 0, 2), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(10, 0, 2), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("veu_meio", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 17), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(0, 0, 17), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(0, 0, -8), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("veu_ponta", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, 0, 12), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR))).build();
}
