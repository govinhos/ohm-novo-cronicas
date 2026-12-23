package com.ohm.client.render.bb;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/mergulhador_farol.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class MergulhadorMalha {
    private MergulhadorMalha() {}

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
                        .texOffs(40, 18).addBox(-5.5f, -9.75f, -5.5f, 11, 2, 11, new CubeDeformation(-0.3f, -0.25f, -0.3f))
                        .texOffs(0, 33).addBox(-4, -11.15f, -4, 8, 2, 8, new CubeDeformation(-0.3f, -0.35f, -0.3f))
                        .texOffs(14, 85).addBox(-1, -12.4f, -1, 2, 2, 2, new CubeDeformation(-0.2f, -0.4f, -0.2f))
                        .texOffs(20, 94).addBox(-2, -12.85f, -0.5f, 4, 1, 1, new CubeDeformation(0, -0.15f, 0))
                        .texOffs(112, 78).addBox(-0.5f, -12.82f, -2, 1, 1, 4, new CubeDeformation(0, -0.16f, 0))
                        .texOffs(0, 0).addBox(-5.85f, -8.225f, -4.9f, 2, 8, 10, new CubeDeformation(-0.35f, -0.175f, 0))
                        .texOffs(24, 0).addBox(3.85f, -8.225f, -4.9f, 2, 8, 10, new CubeDeformation(-0.35f, -0.175f, 0))
                        .texOffs(32, 33).addBox(-5.5f, -8.26f, 3.825f, 11, 8, 2, new CubeDeformation(-0.1f, -0.18f, -0.275f))
                        .texOffs(22, 85).addBox(-5.5f, -8.2f, -5.8f, 11, 2, 2, new CubeDeformation(-0.2f, -0.1f, -0.4f))
                        .texOffs(48, 85).addBox(-5.5f, -1.45f, -5.825f, 11, 2, 2, new CubeDeformation(-0.15f, -0.25f, -0.375f))
                        .texOffs(74, 85).addBox(-4.5f, -7.6f, -6.8f, 9, 2, 2, new CubeDeformation(-0.1f, -0.4f, -0.3f))
                        .texOffs(96, 85).addBox(-4.5f, -1.7f, -6.8f, 9, 2, 2, new CubeDeformation(-0.1f, -0.4f, -0.3f))
                        .texOffs(24, 70).addBox(-5.1f, -6.15f, -6.52f, 2, 5, 2, new CubeDeformation(-0.4f, -0.05f, -0.08f))
                        .texOffs(32, 70).addBox(3.1f, -6.15f, -6.52f, 2, 5, 2, new CubeDeformation(-0.4f, -0.05f, -0.08f))
                        .texOffs(58, 33).addBox(-6.35f, -6.6f, -2.5f, 1, 5, 5, new CubeDeformation(-0.05f, -0.4f, -0.4f))
                        .texOffs(70, 33).addBox(5.35f, -6.6f, -2.5f, 1, 5, 5, new CubeDeformation(-0.05f, -0.4f, -0.4f))
                        .texOffs(66, 78).addBox(-6.875f, -5.6f, -1.5f, 1, 3, 3, new CubeDeformation(-0.325f, -0.3f, -0.3f))
                        .texOffs(74, 78).addBox(5.875f, -5.6f, -1.5f, 1, 3, 3, new CubeDeformation(-0.325f, -0.3f, -0.3f))
                        .texOffs(106, 90).addBox(-3.8f, -4.8f, 5.5f, 2, 2, 1, new CubeDeformation(-0.2f, -0.2f, 0))
                        .texOffs(112, 90).addBox(1.8f, -4.8f, 5.5f, 2, 2, 1, new CubeDeformation(-0.2f, -0.2f, 0))
                        .texOffs(118, 85).addBox(-4.05f, -2.5f, 5.2f, 2, 2, 2, new CubeDeformation(-0.15f, -0.2f, -0.2f))
                        .texOffs(0, 90).addBox(2.05f, -2.5f, 5.2f, 2, 2, 2, new CubeDeformation(-0.15f, -0.2f, -0.2f)), PartPose.offset(0, 0, 0));
            }
            case "gibao" -> {
                body.addOrReplaceChild("gibao_corpo", CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-4.5f, -0.55f, -2.5f, 9, 13, 5, new CubeDeformation(-0.14f, -0.45f, -0.14f))
                        .texOffs(82, 33).addBox(-5.5f, 0.1f, -4, 11, 2, 8, new CubeDeformation(0, 0, -0.4f))
                        .texOffs(76, 43).addBox(-5, 1.95f, -3.5f, 10, 2, 7, new CubeDeformation(-0.3f, -0.15f, -0.3f))
                        .texOffs(30, 94).addBox(3.7f, 0.6f, -4.275f, 1, 1, 1, new CubeDeformation(0, 0, -0.275f))
                        .texOffs(34, 94).addBox(3.7f, 0.6f, 3.275f, 1, 1, 1, new CubeDeformation(0, 0, -0.275f))
                        .texOffs(38, 94).addBox(0.9f, 0.6f, -4.275f, 1, 1, 1, new CubeDeformation(0, 0, -0.275f))
                        .texOffs(42, 94).addBox(0.9f, 0.6f, 3.275f, 1, 1, 1, new CubeDeformation(0, 0, -0.275f))
                        .texOffs(46, 94).addBox(-1.9f, 0.6f, -4.275f, 1, 1, 1, new CubeDeformation(0, 0, -0.275f))
                        .texOffs(50, 94).addBox(-1.9f, 0.6f, 3.275f, 1, 1, 1, new CubeDeformation(0, 0, -0.275f))
                        .texOffs(54, 94).addBox(-4.7f, 0.6f, -4.275f, 1, 1, 1, new CubeDeformation(0, 0, -0.275f))
                        .texOffs(58, 94).addBox(-4.7f, 0.6f, 3.275f, 1, 1, 1, new CubeDeformation(0, 0, -0.275f))
                        .texOffs(0, 85).addBox(-3, 4.9f, -3.2f, 6, 4, 1, new CubeDeformation(-0.4f, -0.1f, -0.1f))
                        .texOffs(110, 43).addBox(-3.7f, 3, -3.025f, 1, 8, 1, new CubeDeformation(0, 0, -0.275f))
                        .texOffs(114, 43).addBox(2.7f, 3, -3.025f, 1, 8, 1, new CubeDeformation(0, 0, -0.275f)), PartPose.offset(0, 0, 0));
                PartDefinition p2 = body.addOrReplaceChild("gibao_costas", CubeListBuilder.create()
                        .texOffs(40, 70).addBox(-3, 9.4f, 2.15f, 6, 2, 5, new CubeDeformation(-0.1f, -0.2f, -0.15f))
                        .texOffs(0, 53).addBox(-2, 4.9f, 2.6f, 4, 5, 4, new CubeDeformation(0, -0.3f, -0.3f))
                        .texOffs(82, 78).addBox(1.65f, 4.9f, 5.65f, 1, 5, 1, new CubeDeformation(-0.05f, -0.3f, -0.05f))
                        .texOffs(86, 78).addBox(-2.65f, 4.9f, 5.65f, 1, 5, 1, new CubeDeformation(-0.05f, -0.3f, -0.05f))
                        .texOffs(90, 78).addBox(1.65f, 4.9f, 2.45f, 1, 5, 1, new CubeDeformation(-0.05f, -0.3f, -0.05f))
                        .texOffs(94, 78).addBox(-2.65f, 4.9f, 2.45f, 1, 5, 1, new CubeDeformation(-0.05f, -0.3f, -0.05f))
                        .texOffs(98, 78).addBox(-0.5f, 4.9f, 5.95f, 1, 5, 1, new CubeDeformation(-0.15f, -0.28f, -0.25f))
                        .texOffs(62, 70).addBox(-3, 3.6f, 2.14f, 6, 2, 5, new CubeDeformation(-0.1f, -0.4f, -0.18f))
                        .texOffs(40, 90).addBox(-1.5f, 2.3f, 4.4f, 3, 2, 2, new CubeDeformation(-0.3f, -0.3f, 0))
                        .texOffs(50, 90).addBox(-4.4f, 4, 4.9f, 2, 2, 2, new CubeDeformation(-0.4f, -0.4f, 0))
                        .texOffs(58, 90).addBox(2.4f, 4, 4.9f, 2, 2, 2, new CubeDeformation(-0.4f, -0.4f, 0)), PartPose.offset(0, 0, 0));
                p2.addOrReplaceChild("gibao_costas_r0", CubeListBuilder.create().texOffs(84, 70).addBox(-1, -5, -1, 2, 5, 2, new CubeDeformation(-0.4f, 0, -0.4f)), PartPose.offsetAndRotation(-3.8f, 5, 6.3f, 0, 0, 0.1745f));
                p2.addOrReplaceChild("gibao_costas_r1", CubeListBuilder.create().texOffs(92, 70).addBox(-1, -5, -1, 2, 5, 2, new CubeDeformation(-0.4f, 0, -0.4f)), PartPose.offsetAndRotation(3.8f, 5, 6.3f, 0, 0, -0.1745f));
                right_arm.addOrReplaceChild("gibao_braco_d", CubeListBuilder.create()
                        .texOffs(76, 0).addBox(-3.52f, -2.425f, -2.5f, 5, 11, 5, new CubeDeformation(-0.22f, -0.175f, -0.2f))
                        .texOffs(16, 53).addBox(-4.225f, -3.3f, -3, 6, 3, 6, new CubeDeformation(-0.325f, -0.4f, -0.2f))
                        .texOffs(0, 62).addBox(-3.6f, 1.05f, -3, 5, 2, 6, new CubeDeformation(0, -0.45f, -0.4f))
                        .texOffs(22, 62).addBox(-3.62f, 2.85f, -3, 5, 2, 6, new CubeDeformation(0, -0.45f, -0.38f))
                        .texOffs(44, 62).addBox(-4.175f, 5, -3, 6, 2, 6, new CubeDeformation(-0.325f, -0.4f, -0.2f))
                        .texOffs(0, 43).addBox(-4.15f, 6.425f, -3, 6, 4, 6, new CubeDeformation(-0.45f, -0.175f, -0.32f)), PartPose.offset(0, 0, 0));
                left_arm.addOrReplaceChild("gibao_braco_e", CubeListBuilder.create()
                        .texOffs(96, 0).addBox(-1.48f, -2.425f, -2.5f, 5, 11, 5, new CubeDeformation(-0.22f, -0.175f, -0.2f))
                        .texOffs(40, 53).addBox(-1.775f, -3.3f, -3, 6, 3, 6, new CubeDeformation(-0.325f, -0.4f, -0.2f))
                        .texOffs(68, 62).addBox(-1.4f, 1.05f, -3, 5, 2, 6, new CubeDeformation(0, -0.45f, -0.4f))
                        .texOffs(90, 62).addBox(-1.38f, 2.85f, -3, 5, 2, 6, new CubeDeformation(0, -0.45f, -0.38f))
                        .texOffs(0, 70).addBox(-1.825f, 5, -3, 6, 2, 6, new CubeDeformation(-0.325f, -0.4f, -0.2f))
                        .texOffs(24, 43).addBox(-1.85f, 6.425f, -3, 6, 4, 6, new CubeDeformation(-0.45f, -0.175f, -0.32f))
                        .texOffs(102, 78).addBox(2.75f, -0.6f, -1.5f, 2, 3, 3, new CubeDeformation(-0.45f, -0.2f, -0.1f)), PartPose.offset(0, 0, 0));
            }
            case "calca" -> {
                body.addOrReplaceChild("calca_cinto", CubeListBuilder.create()
                        .texOffs(90, 53).addBox(-5, 10.6f, -3, 10, 2, 6, new CubeDeformation(-0.4f, -0.2f, -0.4f))
                        .texOffs(118, 90).addBox(-1.5f, 10.6f, -3.275f, 3, 2, 1, new CubeDeformation(-0.4f, 0, -0.275f))
                        .texOffs(8, 90).addBox(-4.45f, 11.1f, -3.45f, 3, 3, 1, new CubeDeformation(-0.25f, -0.3f, -0.05f))
                        .texOffs(16, 90).addBox(1.45f, 11.1f, -3.45f, 3, 3, 1, new CubeDeformation(-0.25f, -0.3f, -0.05f))
                        .texOffs(24, 90).addBox(-4.35f, 11.1f, 2.45f, 3, 3, 1, new CubeDeformation(-0.15f, -0.3f, -0.05f))
                        .texOffs(32, 90).addBox(1.35f, 11.1f, 2.45f, 3, 3, 1, new CubeDeformation(-0.15f, -0.3f, -0.05f)), PartPose.offset(0, 0, 0));
                right_leg.addOrReplaceChild("calca_perna_d", CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-2.69f, -0.1f, -2.5f, 5, 10, 5, new CubeDeformation(-0.31f, -0.1f, -0.188f))
                        .texOffs(100, 70).addBox(-2.875f, 5, -3, 5, 1, 6, new CubeDeformation(-0.025f, 0, -0.288f))
                        .texOffs(66, 90).addBox(-1.7f, 2.7f, -3.15f, 3, 3, 1, new CubeDeformation(-0.1f, -0.3f, -0.038f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("calca_perna_e", CubeListBuilder.create()
                        .texOffs(20, 18).addBox(-2.31f, -0.1f, -2.5f, 5, 10, 5, new CubeDeformation(-0.31f, -0.1f, -0.2f))
                        .texOffs(22, 78).addBox(-2.125f, 5, -3, 5, 1, 6, new CubeDeformation(-0.025f, 0, -0.3f))
                        .texOffs(86, 90).addBox(-1.3f, 2.7f, -3.15f, 3, 3, 1, new CubeDeformation(-0.1f, -0.3f, -0.05f)), PartPose.offset(0, 0, 0));
            }
            case "bota" -> {
                right_leg.addOrReplaceChild("bota_pe_d", CubeListBuilder.create()
                        .texOffs(84, 18).addBox(-2.73f, 6.515f, -2.5f, 5, 6, 5, new CubeDeformation(-0.21f, -0.485f, -0.038f))
                        .texOffs(0, 94).addBox(-2.2f, 9.99f, -3.3f, 4, 2, 1, new CubeDeformation(0, -0.01f, -0.088f))
                        .texOffs(48, 43).addBox(-3.43f, 10.28f, -4.5f, 6, 2, 8, new CubeDeformation(-0.43f, -0.22f, -0.488f))
                        .texOffs(74, 90).addBox(-2.25f, 8.85f, -4.05f, 4, 2, 2, new CubeDeformation(-0.15f, -0.35f, -0.238f))
                        .texOffs(0, 78).addBox(-2.85f, 7.65f, -3, 5, 1, 6, new CubeDeformation(-0.05f, -0.05f, -0.288f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("bota_pe_e", CubeListBuilder.create()
                        .texOffs(104, 18).addBox(-2.27f, 6.515f, -2.5f, 5, 6, 5, new CubeDeformation(-0.21f, -0.485f, -0.05f))
                        .texOffs(10, 94).addBox(-1.8f, 9.99f, -3.3f, 4, 2, 1, new CubeDeformation(0, -0.01f, -0.1f))
                        .texOffs(64, 53).addBox(-2.57f, 10.28f, -4, 6, 2, 7, new CubeDeformation(-0.43f, -0.22f, 0))
                        .texOffs(94, 90).addBox(-1.75f, 8.85f, -4.05f, 4, 2, 2, new CubeDeformation(-0.15f, -0.35f, -0.25f))
                        .texOffs(44, 78).addBox(-2.15f, 7.65f, -3, 5, 1, 6, new CubeDeformation(-0.05f, -0.05f, -0.3f)), PartPose.offset(0, 0, 0));
            }
            default -> throw new IllegalArgumentException(peca);
        }
        return LayerDefinition.create(malha, 128, 128);
    }
}
