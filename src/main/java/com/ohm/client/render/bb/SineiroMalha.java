package com.ohm.client.render.bb;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/sineiro_bellmoor.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class SineiroMalha {
    private SineiroMalha() {}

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
                        .texOffs(44, 18).addBox(-5, -10.7f, -5, 10, 3, 10, new CubeDeformation(0, -0.3f, 0))
                        .texOffs(0, 45).addBox(-4, -12.4f, -4, 8, 2, 8, new CubeDeformation(0, 0, 0))
                        .texOffs(88, 73).addBox(-2.5f, -13.95f, -2.5f, 5, 2, 5, new CubeDeformation(-0.1f, -0.45f, -0.1f))
                        .texOffs(46, 88).addBox(-1.8f, -15.45f, -1, 1, 2, 2, new CubeDeformation(-0.1f, -0.05f, -0.4f))
                        .texOffs(52, 88).addBox(0.8f, -15.45f, -1, 1, 2, 2, new CubeDeformation(-0.1f, -0.05f, -0.4f))
                        .texOffs(22, 93).addBox(-2, -16.3f, -1, 4, 1, 2, new CubeDeformation(-0.3f, -0.1f, -0.4f))
                        .texOffs(44, 32).addBox(-5.5f, -9.6f, -5.5f, 11, 1, 11, new CubeDeformation(-0.2f, -0.1f, -0.2f))
                        .texOffs(58, 88).addBox(-5.5f, -8.25f, -5.95f, 11, 2, 2, new CubeDeformation(0, -0.15f, -0.35f))
                        .texOffs(0, 88).addBox(-1, -6.85f, -5.5f, 2, 4, 1, new CubeDeformation(-0.4f, -0.35f, 0))
                        .texOffs(28, 0).addBox(-5.775f, -8.22f, -4.75f, 2, 6, 10, new CubeDeformation(-0.325f, -0.18f, -0.15f))
                        .texOffs(52, 0).addBox(3.775f, -8.22f, -4.75f, 2, 6, 10, new CubeDeformation(-0.325f, -0.18f, -0.15f))
                        .texOffs(28, 64).addBox(-5.5f, -8.26f, 3.75f, 11, 6, 2, new CubeDeformation(-0.1f, -0.18f, -0.25f))
                        .texOffs(84, 18).addBox(-6.8f, -2.65f, -5.35f, 3, 2, 11, new CubeDeformation(-0.4f, -0.15f, -0.25f))
                        .texOffs(0, 32).addBox(3.8f, -2.65f, -5.35f, 3, 2, 11, new CubeDeformation(-0.4f, -0.15f, -0.25f))
                        .texOffs(6, 88).addBox(-6.5f, -2.65f, 3.8f, 13, 2, 3, new CubeDeformation(-0.2f, -0.19f, -0.4f))
                        .texOffs(60, 81).addBox(-6.05f, -7, -1.5f, 1, 3, 3, new CubeDeformation(-0.35f, -0.4f, -0.3f))
                        .texOffs(68, 81).addBox(5.05f, -7, -1.5f, 1, 3, 3, new CubeDeformation(-0.35f, -0.4f, -0.3f)), PartPose.offset(0, 0, 0));
            }
            case "gibao" -> {
                body.addOrReplaceChild("gibao_corpo", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5f, -0.55f, -2.5f, 9, 13, 5, new CubeDeformation(-0.14f, -0.45f, -0.14f))
                        .texOffs(108, 73).addBox(-4.5f, 0.7f, -3.15f, 9, 6, 1, new CubeDeformation(-0.4f, -0.1f, -0.15f))
                        .texOffs(62, 93).addBox(-4.5f, 6.45f, -3.25f, 9, 1, 1, new CubeDeformation(-0.2f, -0.05f, -0.05f))
                        .texOffs(0, 55).addBox(-5, -0.75f, -3.5f, 10, 2, 7, new CubeDeformation(-0.3f, -0.25f, -0.4f))
                        .texOffs(76, 81).addBox(-0.5f, 1.3f, -3.725f, 1, 5, 1, new CubeDeformation(-0.15f, -0.1f, -0.225f))
                        .texOffs(38, 88).addBox(-1, 5.9f, -4.5f, 2, 3, 2, new CubeDeformation(0, -0.3f, -0.4f))
                        .texOffs(82, 93).addBox(2.1f, 2.6f, -3.625f, 1, 1, 1, new CubeDeformation(0, 0, -0.325f))
                        .texOffs(86, 93).addBox(-3.1f, 2.6f, -3.625f, 1, 1, 1, new CubeDeformation(0, 0, -0.325f)), PartPose.offset(0, 0, 0));
                body.addOrReplaceChild("gibao_costas", CubeListBuilder.create()
                        .texOffs(28, 32).addBox(-4.55f, 1, 1.95f, 2, 11, 2, new CubeDeformation(-0.45f, -0.4f, -0.35f))
                        .texOffs(36, 32).addBox(2.55f, 1, 1.95f, 2, 11, 2, new CubeDeformation(-0.45f, -0.4f, -0.35f))
                        .texOffs(84, 81).addBox(-5, 0.35f, 2.325f, 10, 2, 4, new CubeDeformation(-0.4f, -0.35f, -0.025f))
                        .texOffs(92, 88).addBox(-0.5f, 0.05f, 4.8f, 1, 3, 1, new CubeDeformation(0, -0.25f, 0))
                        .texOffs(112, 81).addBox(-2, 2.2f, 3.3f, 4, 2, 4, new CubeDeformation(-0.3f, -0.2f, -0.4f))
                        .texOffs(32, 45).addBox(-2.5f, 3.55f, 2.8f, 5, 5, 5, new CubeDeformation(0, -0.45f, -0.1f))
                        .texOffs(0, 81).addBox(-3, 4.6f, 2.3f, 6, 1, 6, new CubeDeformation(-0.3f, -0.2f, -0.4f))
                        .texOffs(86, 64).addBox(-3.5f, 7.85f, 2.5f, 7, 2, 6, new CubeDeformation(-0.3f, -0.25f, -0.1f))
                        .texOffs(96, 88).addBox(-1, 9.5f, 4.3f, 2, 2, 2, new CubeDeformation(-0.3f, -0.1f, -0.3f)), PartPose.offset(0, 0, 0));
                right_arm.addOrReplaceChild("gibao_braco_d", CubeListBuilder.create()
                        .texOffs(76, 0).addBox(-3.52f, -2.425f, -2.5f, 5, 11, 5, new CubeDeformation(-0.22f, -0.175f, -0.2f))
                        .texOffs(24, 81).addBox(-3.25f, -4.3f, -2.5f, 4, 2, 5, new CubeDeformation(-0.05f, -0.3f, -0.3f))
                        .texOffs(44, 55).addBox(-4.25f, -2.8f, -3, 6, 3, 6, new CubeDeformation(-0.35f, -0.2f, -0.05f))
                        .texOffs(68, 55).addBox(-4.95f, -0.35f, -3.5f, 7, 2, 7, new CubeDeformation(-0.35f, -0.35f, 0))
                        .texOffs(52, 45).addBox(-4.125f, 3.4f, -3, 6, 4, 6, new CubeDeformation(-0.375f, -0.2f, -0.25f))
                        .texOffs(0, 73).addBox(-3.6f, 7.05f, -3, 5, 2, 6, new CubeDeformation(-0.04f, -0.05f, -0.45f)), PartPose.offset(0, 0, 0));
                left_arm.addOrReplaceChild("gibao_braco_e", CubeListBuilder.create()
                        .texOffs(96, 0).addBox(-1.48f, -2.425f, -2.5f, 5, 11, 5, new CubeDeformation(-0.22f, -0.175f, -0.2f))
                        .texOffs(42, 81).addBox(-0.75f, -4.3f, -2.5f, 4, 2, 5, new CubeDeformation(-0.05f, -0.3f, -0.3f))
                        .texOffs(96, 55).addBox(-1.75f, -2.8f, -3, 6, 3, 6, new CubeDeformation(-0.35f, -0.2f, -0.05f))
                        .texOffs(0, 64).addBox(-2.05f, -0.35f, -3.5f, 7, 2, 7, new CubeDeformation(-0.35f, -0.35f, 0))
                        .texOffs(76, 45).addBox(-1.875f, 3.4f, -3, 6, 4, 6, new CubeDeformation(-0.375f, -0.2f, -0.25f))
                        .texOffs(22, 73).addBox(-1.4f, 7.05f, -3, 5, 2, 6, new CubeDeformation(-0.04f, -0.05f, -0.45f)), PartPose.offset(0, 0, 0));
            }
            case "calca" -> {
                body.addOrReplaceChild("calca_cinto", CubeListBuilder.create()
                        .texOffs(54, 64).addBox(-5, 10.6f, -3, 10, 2, 6, new CubeDeformation(-0.4f, -0.2f, -0.4f))
                        .texOffs(34, 93).addBox(-1.5f, 10.6f, -3.275f, 3, 2, 1, new CubeDeformation(-0.4f, 0, -0.275f))
                        .texOffs(34, 55).addBox(-2, 11.85f, -3.375f, 4, 8, 1, new CubeDeformation(0, -0.45f, -0.275f))
                        .texOffs(80, 81).addBox(2.65f, 12.1f, -3.4f, 1, 5, 1, new CubeDeformation(-0.05f, -0.1f, -0.2f))
                        .texOffs(84, 88).addBox(2.15f, 16.7f, -3.95f, 2, 2, 2, new CubeDeformation(-0.25f, -0.3f, -0.45f)), PartPose.offset(0, 0, 0));
                right_leg.addOrReplaceChild("calca_perna_d", CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-2.985f, -0.05f, -2.98f, 5, 8, 6, new CubeDeformation(-0.135f, -0.15f, -0.348f))
                        .texOffs(118, 88).addBox(-4.15f, 2.6f, -1, 2, 2, 2, new CubeDeformation(-0.45f, -0.2f, -0.288f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("calca_perna_e", CubeListBuilder.create()
                        .texOffs(22, 18).addBox(-2.015f, -0.05f, -2.98f, 5, 8, 6, new CubeDeformation(-0.135f, -0.15f, -0.36f))
                        .texOffs(14, 93).addBox(2.15f, 2.6f, -1, 2, 2, 2, new CubeDeformation(-0.45f, -0.2f, -0.3f)), PartPose.offset(0, 0, 0));
            }
            case "bota" -> {
                right_leg.addOrReplaceChild("bota_pe_d", CubeListBuilder.create()
                        .texOffs(88, 32).addBox(-2.73f, 6.515f, -2.5f, 5, 6, 5, new CubeDeformation(-0.21f, -0.485f, -0.038f))
                        .texOffs(42, 93).addBox(-2.2f, 9.99f, -3.3f, 4, 2, 1, new CubeDeformation(0, -0.01f, -0.088f))
                        .texOffs(104, 88).addBox(-2.725f, 10.125f, -3.9f, 5, 2, 2, new CubeDeformation(-0.375f, -0.175f, -0.388f))
                        .texOffs(44, 73).addBox(-2.85f, 6.75f, -3, 5, 2, 6, new CubeDeformation(-0.05f, -0.35f, -0.238f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("bota_pe_e", CubeListBuilder.create()
                        .texOffs(108, 32).addBox(-2.27f, 6.515f, -2.5f, 5, 6, 5, new CubeDeformation(-0.21f, -0.485f, -0.05f))
                        .texOffs(52, 93).addBox(-1.8f, 9.99f, -3.3f, 4, 2, 1, new CubeDeformation(0, -0.01f, -0.1f))
                        .texOffs(0, 93).addBox(-2.275f, 10.125f, -3.9f, 5, 2, 2, new CubeDeformation(-0.375f, -0.175f, -0.4f))
                        .texOffs(66, 73).addBox(-2.15f, 6.75f, -3, 5, 2, 6, new CubeDeformation(-0.05f, -0.35f, -0.25f)), PartPose.offset(0, 0, 0));
            }
            default -> throw new IllegalArgumentException(peca);
        }
        return LayerDefinition.create(malha, 128, 128);
    }
}
