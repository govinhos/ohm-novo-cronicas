package com.ohm.client.render.bb;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/haldrik.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class HaldrikMalha {
    private HaldrikMalha() {}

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
                        .texOffs(72, 34).addBox(-5, -5.895f, -5.06f, 10, 1, 10, new CubeDeformation(-0.2f, -0.105f, -0.15f))
                        .texOffs(76, 66).addBox(-5, -5.35f, 3.15f, 10, 5, 2, new CubeDeformation(-0.35f, 0, -0.24f))
                        .texOffs(68, 0).addBox(-5.2f, -6.325f, -5, 2, 6, 10, new CubeDeformation(-0.325f, -0.325f, -0.4f))
                        .texOffs(110, 74).addBox(-4.82f, -5.4f, -5.19f, 2, 5, 1, new CubeDeformation(-0.33f, -0.15f, -0.17f))
                        .texOffs(30, 81).addBox(-5.4f, -4.625f, -2, 1, 2, 2, new CubeDeformation(-0.335f, -0.375f, -0.35f))
                        .texOffs(92, 0).addBox(3.2f, -6.325f, -5, 2, 6, 10, new CubeDeformation(-0.325f, -0.325f, -0.4f))
                        .texOffs(116, 74).addBox(2.82f, -5.4f, -5.19f, 2, 5, 1, new CubeDeformation(-0.33f, -0.15f, -0.17f))
                        .texOffs(36, 81).addBox(4.4f, -4.625f, -2, 1, 2, 2, new CubeDeformation(-0.335f, -0.375f, -0.35f))
                        .texOffs(42, 81).addBox(-4, -2.65f, -5.34f, 8, 3, 1, new CubeDeformation(-0.35f, -0.05f, 0))
                        .texOffs(10, 87).addBox(-2.5f, -2.25f, -5.9f, 1, 2, 1, new CubeDeformation(-0.24f, -0.15f, -0.355f))
                        .texOffs(14, 87).addBox(-1.5f, -2.25f, -5.9f, 1, 2, 1, new CubeDeformation(-0.24f, -0.15f, -0.355f))
                        .texOffs(18, 87).addBox(-0.5f, -2.25f, -5.9f, 1, 2, 1, new CubeDeformation(-0.24f, -0.15f, -0.355f))
                        .texOffs(22, 87).addBox(0.5f, -2.25f, -5.9f, 1, 2, 1, new CubeDeformation(-0.24f, -0.15f, -0.355f))
                        .texOffs(26, 87).addBox(1.5f, -2.25f, -5.9f, 1, 2, 1, new CubeDeformation(-0.24f, -0.15f, -0.355f))
                        .texOffs(38, 87).addBox(-5, -5.55f, -5.45f, 10, 1, 1, new CubeDeformation(-0.15f, -0.1f, -0.13f))
                        .texOffs(70, 46).addBox(-3.5f, -9.52f, -4, 7, 1, 8, new CubeDeformation(-0.1f, -0.18f, -0.35f)), PartPose.offset(0, 0, 0));
            }
            case "gibao" -> {
                body.addOrReplaceChild("gibao_corpo", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5f, -0.5f, -2.5f, 9, 13, 5, new CubeDeformation(-0.16f, -0.3f, -0.12f))
                        .texOffs(24, 57).addBox(-4.5f, 0.01f, -3, 9, 2, 6, new CubeDeformation(-0.025f, -0.11f, -0.18f))
                        .texOffs(60, 81).addBox(-3.5f, 6.775f, -3.1f, 7, 3, 1, new CubeDeformation(0, -0.355f, -0.15f))
                        .texOffs(60, 87).addBox(-3.5f, 8.72f, -3.56f, 7, 1, 1, new CubeDeformation(0, -0.3f, -0.35f))
                        .texOffs(76, 81).addBox(-4, 4.285f, -3.1f, 8, 3, 1, new CubeDeformation(-0.305f, -0.355f, -0.15f))
                        .texOffs(76, 87).addBox(-4, 6.23f, -3.56f, 8, 1, 1, new CubeDeformation(-0.305f, -0.3f, -0.35f))
                        .texOffs(94, 81).addBox(-4, 1.795f, -3.1f, 8, 3, 1, new CubeDeformation(-0.11f, -0.355f, -0.15f))
                        .texOffs(94, 87).addBox(-4, 3.74f, -3.56f, 8, 1, 1, new CubeDeformation(-0.11f, -0.3f, -0.35f))
                        .texOffs(8, 81).addBox(-2, 1.42f, -3.6f, 4, 4, 1, new CubeDeformation(-0.4f, 0, -0.05f))
                        .texOffs(112, 81).addBox(-0.5f, 1.715f, -4.11f, 1, 3, 1, new CubeDeformation(0, -0.015f, -0.395f))
                        .texOffs(44, 46).addBox(-4, 1.2f, 2.09f, 8, 9, 1, new CubeDeformation(-0.1f, -0.4f, -0.215f))
                        .texOffs(62, 46).addBox(-3.11f, 1.2f, 2.53f, 1, 9, 1, new CubeDeformation(-0.095f, -0.4f, -0.295f))
                        .texOffs(66, 46).addBox(2.11f, 1.2f, 2.53f, 1, 9, 1, new CubeDeformation(-0.095f, -0.4f, -0.295f))
                        .texOffs(0, 81).addBox(-1.5f, 3.235f, 2.66f, 3, 5, 1, new CubeDeformation(-0.33f, -0.415f, -0.2f))
                        .texOffs(116, 81).addBox(-1, 4.385f, 3.01f, 2, 3, 1, new CubeDeformation(-0.32f, -0.385f, -0.305f)), PartPose.offset(0, 0, 0));
                right_arm.addOrReplaceChild("gibao_braco_d", CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-3.5f, -2.625f, -2.5f, 5, 11, 5, new CubeDeformation(-0.18f, -0.355f, -0.065f))
                        .texOffs(80, 18).addBox(-4.5f, -3.225f, -3.5f, 7, 5, 7, new CubeDeformation(-0.415f, -0.445f, -0.415f))
                        .texOffs(86, 57).addBox(-4.5f, 0.75f, -3.5f, 7, 1, 7, new CubeDeformation(-0.34f, -0.2f, -0.37f))
                        .texOffs(0, 66).addBox(-4, 1.25f, -3, 6, 2, 6, new CubeDeformation(-0.38f, -0.35f, -0.19f))
                        .texOffs(118, 87).addBox(-1.5f, -1, -3.66f, 1, 1, 1, new CubeDeformation(0, 0, -0.3f))
                        .texOffs(0, 46).addBox(-3.5f, 4.08f, -3, 5, 5, 6, new CubeDeformation(-0.035f, -0.48f, -0.44f))
                        .texOffs(100, 66).addBox(-3.5f, 7.685f, -3, 5, 1, 6, new CubeDeformation(0.005f, -0.035f, -0.345f))
                        .texOffs(0, 74).addBox(-3.5f, 8.38f, -2.5f, 5, 2, 5, new CubeDeformation(-0.24f, -0.12f, -0.24f)), PartPose.offset(0, 0, 0));
                left_arm.addOrReplaceChild("gibao_braco_e", CubeListBuilder.create()
                        .texOffs(20, 18).addBox(-1.5f, -2.625f, -2.5f, 5, 11, 5, new CubeDeformation(-0.18f, -0.355f, -0.065f))
                        .texOffs(0, 34).addBox(-2.5f, -3.225f, -3.5f, 7, 5, 7, new CubeDeformation(-0.415f, -0.445f, -0.415f))
                        .texOffs(24, 66).addBox(-2.5f, 0.75f, -3.5f, 7, 1, 7, new CubeDeformation(-0.34f, -0.2f, -0.37f))
                        .texOffs(52, 66).addBox(-2, 1.25f, -3, 6, 2, 6, new CubeDeformation(-0.38f, -0.35f, -0.19f))
                        .texOffs(122, 87).addBox(0.5f, -1, -3.66f, 1, 1, 1, new CubeDeformation(0, 0, -0.3f))
                        .texOffs(22, 46).addBox(-1.5f, 4.08f, -3, 5, 5, 6, new CubeDeformation(-0.035f, -0.48f, -0.44f))
                        .texOffs(20, 74).addBox(-1.5f, 7.685f, -3, 5, 1, 6, new CubeDeformation(0.005f, -0.035f, -0.345f))
                        .texOffs(42, 74).addBox(-1.5f, 8.38f, -2.5f, 5, 2, 5, new CubeDeformation(-0.24f, -0.12f, -0.24f)), PartPose.offset(0, 0, 0));
            }
            case "calca" -> {
                body.addOrReplaceChild("calca_cinto", CubeListBuilder.create()
                        .texOffs(54, 57).addBox(-5, 9.295f, -3, 10, 2, 6, new CubeDeformation(-0.455f, -0.295f, -0.3f))
                        .texOffs(30, 87).addBox(-1.5f, 9.275f, -3.3f, 3, 2, 1, new CubeDeformation(-0.35f, -0.225f, -0.27f))
                        .texOffs(112, 87).addBox(-1, 9.8f, -3.6f, 2, 1, 1, new CubeDeformation(-0.275f, -0.05f, -0.375f)), PartPose.offset(0, 0, 0));
                right_leg.addOrReplaceChild("calca_perna_d", CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-2.55f, -0.785f, -2.5f, 5, 13, 5, new CubeDeformation(-0.175f, -0.465f, -0.143f))
                        .texOffs(18, 81).addBox(-2.1f, 4.58f, -3.8f, 4, 3, 2, new CubeDeformation(-0.26f, -0.2f, -0.488f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("calca_perna_e", CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-2.45f, -0.785f, -2.5f, 5, 13, 5, new CubeDeformation(-0.175f, -0.465f, -0.155f))
                        .texOffs(0, 87).addBox(-1.9f, 4.58f, -3.3f, 4, 3, 1, new CubeDeformation(-0.26f, -0.2f, 0)), PartPose.offset(0, 0, 0));
            }
            case "bota" -> {
                right_leg.addOrReplaceChild("bota_pe_d", CubeListBuilder.create()
                        .texOffs(28, 34).addBox(-2.55f, 6.655f, -3.19f, 5, 6, 6, new CubeDeformation(-0.06f, -0.445f, -0.148f))
                        .texOffs(100, 46).addBox(-2.55f, 10.715f, -3.71f, 5, 2, 7, new CubeDeformation(-0.015f, -0.445f, -0.433f))
                        .texOffs(62, 74).addBox(-3.05f, 6.675f, -3, 6, 1, 6, new CubeDeformation(-0.475f, -0.045f, -0.173f))
                        .texOffs(0, 91).addBox(-1.6f, 9.64f, -3.47f, 3, 1, 1, new CubeDeformation(-0.1f, 0, -0.208f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("bota_pe_e", CubeListBuilder.create()
                        .texOffs(50, 34).addBox(-2.45f, 6.655f, -3.19f, 5, 6, 6, new CubeDeformation(-0.06f, -0.445f, -0.16f))
                        .texOffs(0, 57).addBox(-2.45f, 10.715f, -3.71f, 5, 2, 7, new CubeDeformation(-0.015f, -0.445f, -0.445f))
                        .texOffs(86, 74).addBox(-2.95f, 6.675f, -3, 6, 1, 6, new CubeDeformation(-0.475f, -0.045f, -0.185f))
                        .texOffs(8, 91).addBox(-1.4f, 9.64f, -3.47f, 3, 1, 1, new CubeDeformation(-0.1f, 0, -0.22f)), PartPose.offset(0, 0, 0));
            }
            default -> throw new IllegalArgumentException(peca);
        }
        return LayerDefinition.create(malha, 128, 128);
    }
}
