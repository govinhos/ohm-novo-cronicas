package com.ohm.client.render.bb;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/cais.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class CaisMalha {
    private CaisMalha() {}

    /** @param peca capuz, gibao, calca, bota */
    public static LayerDefinition create(String peca) {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition head = raiz.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
        PartDefinition hat = raiz.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
        PartDefinition body = raiz.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
        PartDefinition right_arm = raiz.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, 2, 0));
        PartDefinition left_arm = raiz.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, 2, 0));
        PartDefinition right_leg = raiz.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12, 0));
        PartDefinition left_leg = raiz.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12, 0));
        switch (peca) {
            case "capuz" -> {
                head.addOrReplaceChild("capuz_cabeca", CubeListBuilder.create()
                        .texOffs(40, 18).addBox(-5, -8.96f, -5, 10, 4, 10, new CubeDeformation(-0.325f, -0.24f, -0.3f))
                        .texOffs(44, 34).addBox(-5, -5.895f, -5.06f, 10, 1, 10, new CubeDeformation(-0.2f, -0.105f, -0.15f))
                        .texOffs(62, 56).addBox(-5, -5.35f, 3.15f, 10, 5, 2, new CubeDeformation(-0.35f, 0, -0.24f))
                        .texOffs(68, 0).addBox(-5.2f, -6.325f, -5, 2, 6, 10, new CubeDeformation(-0.325f, -0.325f, -0.4f))
                        .texOffs(48, 71).addBox(-4.82f, -5.4f, -5.19f, 2, 5, 1, new CubeDeformation(-0.33f, -0.15f, -0.17f))
                        .texOffs(112, 71).addBox(-5.4f, -4.625f, -2, 1, 2, 2, new CubeDeformation(-0.335f, -0.375f, -0.35f))
                        .texOffs(92, 0).addBox(3.2f, -6.325f, -5, 2, 6, 10, new CubeDeformation(-0.325f, -0.325f, -0.4f))
                        .texOffs(54, 71).addBox(2.82f, -5.4f, -5.19f, 2, 5, 1, new CubeDeformation(-0.33f, -0.15f, -0.17f))
                        .texOffs(118, 71).addBox(4.4f, -4.625f, -2, 1, 2, 2, new CubeDeformation(-0.335f, -0.375f, -0.35f))
                        .texOffs(80, 18).addBox(-5, -7.625f, -5.2f, 10, 2, 10, new CubeDeformation(-0.225f, -0.375f, -0.2f))
                        .texOffs(84, 71).addBox(2.4f, -6, 3.42f, 3, 2, 3, new CubeDeformation(-0.35f, 0, -0.35f))
                        .texOffs(96, 71).addBox(3.15f, -4.4f, 4.95f, 2, 4, 1, new CubeDeformation(-0.12f, 0, -0.13f)), PartPose.offset(0, 0, 0));
            }
            case "gibao" -> {
                body.addOrReplaceChild("gibao_corpo", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5f, -0.5f, -2.5f, 9, 13, 5, new CubeDeformation(-0.16f, -0.3f, -0.12f))
                        .texOffs(0, 56).addBox(-4.5f, 0.01f, -3, 9, 2, 6, new CubeDeformation(-0.025f, -0.11f, -0.18f))
                        .texOffs(16, 78).addBox(-4.285f, 7.795f, -3.07f, 2, 2, 1, new CubeDeformation(-0.1f, -0.305f, -0.215f))
                        .texOffs(22, 78).addBox(-4.285f, 7.795f, 2.07f, 2, 2, 1, new CubeDeformation(-0.1f, -0.305f, -0.215f))
                        .texOffs(28, 78).addBox(-3.275f, 6.795f, -3.07f, 2, 2, 1, new CubeDeformation(-0.2f, -0.305f, -0.215f))
                        .texOffs(34, 78).addBox(-3.275f, 6.795f, 2.07f, 2, 2, 1, new CubeDeformation(-0.2f, -0.305f, -0.215f))
                        .texOffs(40, 78).addBox(-2.365f, 5.795f, -3.07f, 2, 2, 1, new CubeDeformation(-0.2f, -0.305f, -0.215f))
                        .texOffs(46, 78).addBox(-2.365f, 5.795f, 2.07f, 2, 2, 1, new CubeDeformation(-0.2f, -0.305f, -0.215f))
                        .texOffs(52, 78).addBox(-1.455f, 4.795f, -3.07f, 2, 2, 1, new CubeDeformation(-0.2f, -0.305f, -0.215f))
                        .texOffs(58, 78).addBox(-1.455f, 4.795f, 2.07f, 2, 2, 1, new CubeDeformation(-0.2f, -0.305f, -0.215f))
                        .texOffs(64, 78).addBox(-0.545f, 3.795f, -3.07f, 2, 2, 1, new CubeDeformation(-0.2f, -0.305f, -0.215f))
                        .texOffs(70, 78).addBox(-0.545f, 3.795f, 2.07f, 2, 2, 1, new CubeDeformation(-0.2f, -0.305f, -0.215f))
                        .texOffs(76, 78).addBox(0.365f, 2.795f, -3.07f, 2, 2, 1, new CubeDeformation(-0.2f, -0.305f, -0.215f))
                        .texOffs(82, 78).addBox(0.365f, 2.795f, 2.07f, 2, 2, 1, new CubeDeformation(-0.2f, -0.305f, -0.215f))
                        .texOffs(88, 78).addBox(1.275f, 1.795f, -3.07f, 2, 2, 1, new CubeDeformation(-0.2f, -0.305f, -0.215f))
                        .texOffs(94, 78).addBox(1.275f, 1.795f, 2.07f, 2, 2, 1, new CubeDeformation(-0.2f, -0.305f, -0.215f))
                        .texOffs(100, 78).addBox(2.285f, 0.795f, -3.07f, 2, 2, 1, new CubeDeformation(-0.1f, -0.305f, -0.215f))
                        .texOffs(106, 78).addBox(2.285f, 0.795f, 2.07f, 2, 2, 1, new CubeDeformation(-0.1f, -0.305f, -0.215f))
                        .texOffs(0, 46).addBox(-3.5f, 2.4f, 1.89f, 7, 7, 3, new CubeDeformation(-0.2f, -0.3f, -0.39f))
                        .texOffs(0, 78).addBox(-3.5f, 2.8f, 3.98f, 7, 3, 1, new CubeDeformation(-0.155f, -0.25f, -0.275f))
                        .texOffs(60, 71).addBox(-4.5f, 0.875f, 2.5f, 9, 3, 3, new CubeDeformation(-0.3f, -0.435f, -0.37f))
                        .texOffs(68, 46).addBox(-2.5f, 1.01f, 4.39f, 1, 8, 1, new CubeDeformation(-0.14f, -0.26f, -0.23f))
                        .texOffs(72, 46).addBox(1.5f, 1.01f, 4.39f, 1, 8, 1, new CubeDeformation(-0.14f, -0.26f, -0.23f)), PartPose.offset(0, 0, 0));
                right_arm.addOrReplaceChild("gibao_braco_d", CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-3.5f, -2.625f, -2.5f, 5, 11, 5, new CubeDeformation(-0.18f, -0.355f, -0.065f))
                        .texOffs(20, 46).addBox(-4, -2.625f, -3, 6, 4, 6, new CubeDeformation(-0.475f, -0.045f, -0.3f))
                        .texOffs(86, 56).addBox(-4, 0.75f, -3, 6, 1, 6, new CubeDeformation(-0.445f, -0.2f, -0.24f))
                        .texOffs(84, 34).addBox(-3.5f, 4.08f, -3, 5, 5, 6, new CubeDeformation(-0.035f, -0.48f, -0.44f))
                        .texOffs(0, 64).addBox(-3.5f, 7.685f, -3, 5, 1, 6, new CubeDeformation(0.005f, -0.035f, -0.345f))
                        .texOffs(22, 64).addBox(-3.5f, 8.38f, -2.5f, 5, 2, 5, new CubeDeformation(-0.24f, -0.12f, -0.24f)), PartPose.offset(0, 0, 0));
                left_arm.addOrReplaceChild("gibao_braco_e", CubeListBuilder.create()
                        .texOffs(20, 18).addBox(-1.5f, -2.625f, -2.5f, 5, 11, 5, new CubeDeformation(-0.18f, -0.355f, -0.065f))
                        .texOffs(44, 46).addBox(-2, -2.625f, -3, 6, 4, 6, new CubeDeformation(-0.475f, -0.045f, -0.3f))
                        .texOffs(42, 64).addBox(-2, 0.75f, -3, 6, 1, 6, new CubeDeformation(-0.445f, -0.2f, -0.24f))
                        .texOffs(106, 34).addBox(-1.5f, 4.08f, -3, 5, 5, 6, new CubeDeformation(-0.035f, -0.48f, -0.44f))
                        .texOffs(66, 64).addBox(-1.5f, 7.685f, -3, 5, 1, 6, new CubeDeformation(0.005f, -0.035f, -0.345f))
                        .texOffs(88, 64).addBox(-1.5f, 8.38f, -2.5f, 5, 2, 5, new CubeDeformation(-0.24f, -0.12f, -0.24f)), PartPose.offset(0, 0, 0));
            }
            case "calca" -> {
                body.addOrReplaceChild("calca_cinto", CubeListBuilder.create()
                        .texOffs(30, 56).addBox(-5, 9.295f, -3, 10, 2, 6, new CubeDeformation(-0.455f, -0.295f, -0.3f))
                        .texOffs(112, 78).addBox(-1.5f, 9.275f, -3.3f, 3, 2, 1, new CubeDeformation(-0.35f, -0.225f, -0.27f))
                        .texOffs(120, 78).addBox(-1, 9.8f, -3.6f, 2, 1, 1, new CubeDeformation(-0.275f, -0.05f, -0.375f))
                        .texOffs(102, 71).addBox(-4.25f, 9.65f, -3.79f, 3, 3, 2, new CubeDeformation(-0.295f, -0.05f, -0.175f))
                        .texOffs(0, 82).addBox(-4.35f, 10, -4.2f, 3, 1, 1, new CubeDeformation(-0.135f, 0, -0.36f))
                        .texOffs(8, 82).addBox(-3.25f, 10.31f, -4.4f, 1, 1, 1, new CubeDeformation(-0.24f, -0.23f, -0.35f)), PartPose.offset(0, 0, 0));
                right_leg.addOrReplaceChild("calca_perna_d", CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-2.55f, -0.785f, -2.5f, 5, 13, 5, new CubeDeformation(-0.175f, -0.465f, -0.143f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("calca_perna_e", CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-2.45f, -0.785f, -2.5f, 5, 13, 5, new CubeDeformation(-0.175f, -0.465f, -0.155f)), PartPose.offset(0, 0, 0));
            }
            case "bota" -> {
                right_leg.addOrReplaceChild("bota_pe_d", CubeListBuilder.create()
                        .texOffs(0, 34).addBox(-2.55f, 6.655f, -3.19f, 5, 6, 6, new CubeDeformation(-0.06f, -0.445f, -0.148f))
                        .texOffs(76, 46).addBox(-2.55f, 10.715f, -3.71f, 5, 2, 7, new CubeDeformation(-0.015f, -0.445f, -0.433f))
                        .texOffs(0, 71).addBox(-3.05f, 6.675f, -3, 6, 1, 6, new CubeDeformation(-0.475f, -0.045f, -0.173f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("bota_pe_e", CubeListBuilder.create()
                        .texOffs(22, 34).addBox(-2.45f, 6.655f, -3.19f, 5, 6, 6, new CubeDeformation(-0.06f, -0.445f, -0.16f))
                        .texOffs(100, 46).addBox(-2.45f, 10.715f, -3.71f, 5, 2, 7, new CubeDeformation(-0.015f, -0.445f, -0.445f))
                        .texOffs(24, 71).addBox(-2.95f, 6.675f, -3, 6, 1, 6, new CubeDeformation(-0.475f, -0.045f, -0.185f)), PartPose.offset(0, 0, 0));
            }
            default -> throw new IllegalArgumentException(peca);
        }
        return LayerDefinition.create(malha, 128, 128);
    }
}
