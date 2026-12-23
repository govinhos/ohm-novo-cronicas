package com.ohm.client.render.bb;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/arquivo.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class ArquivoMalha {
    private ArquivoMalha() {}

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
                        .texOffs(0, 47).addBox(-5, -5.895f, -5.06f, 10, 1, 10, new CubeDeformation(-0.2f, -0.105f, -0.15f))
                        .texOffs(30, 76).addBox(-5, -5.35f, 3.15f, 10, 5, 2, new CubeDeformation(-0.35f, 0, -0.24f))
                        .texOffs(68, 0).addBox(-5.2f, -6.325f, -5, 2, 6, 10, new CubeDeformation(-0.325f, -0.325f, -0.4f))
                        .texOffs(0, 91).addBox(-4.82f, -5.4f, -5.19f, 2, 5, 1, new CubeDeformation(-0.33f, -0.15f, -0.17f))
                        .texOffs(52, 91).addBox(-5.4f, -4.625f, -2, 1, 2, 2, new CubeDeformation(-0.335f, -0.375f, -0.35f))
                        .texOffs(92, 0).addBox(3.2f, -6.325f, -5, 2, 6, 10, new CubeDeformation(-0.325f, -0.325f, -0.4f))
                        .texOffs(6, 91).addBox(2.82f, -5.4f, -5.19f, 2, 5, 1, new CubeDeformation(-0.33f, -0.15f, -0.17f))
                        .texOffs(58, 91).addBox(4.4f, -4.625f, -2, 1, 2, 2, new CubeDeformation(-0.335f, -0.375f, -0.35f))
                        .texOffs(84, 47).addBox(-4, -10.135f, -3.39f, 8, 2, 8, new CubeDeformation(-0.45f, -0.265f, 0))
                        .texOffs(96, 58).addBox(-2.5f, -11.39f, -1.57f, 5, 2, 6, new CubeDeformation(-0.05f, -0.44f, -0.05f))
                        .texOffs(64, 91).addBox(-1, -7.4f, -5.52f, 2, 3, 1, new CubeDeformation(-0.325f, -0.3f, -0.21f))
                        .texOffs(98, 91).addBox(-0.5f, -6.2f, -5.8f, 1, 1, 1, new CubeDeformation(-0.1f, 0, -0.255f))
                        .texOffs(0, 68).addBox(-1.5f, -12.675f, -0.5f, 3, 2, 6, new CubeDeformation(-0.075f, -0.225f, -0.475f)), PartPose.offset(0, 0, 0));
            }
            case "gibao" -> {
                body.addOrReplaceChild("gibao_corpo", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5f, -0.5f, -2.5f, 9, 13, 5, new CubeDeformation(-0.16f, -0.3f, -0.12f))
                        .texOffs(18, 68).addBox(-4.5f, 0.01f, -3, 9, 2, 6, new CubeDeformation(-0.025f, -0.11f, -0.18f))
                        .texOffs(0, 34).addBox(-3, 0.94f, -3.36f, 2, 12, 1, new CubeDeformation(-0.075f, -0.09f, -0.255f))
                        .texOffs(6, 34).addBox(-1.72f, 0.95f, -3.7f, 1, 12, 1, new CubeDeformation(-0.335f, -0.1f, -0.35f))
                        .texOffs(10, 34).addBox(1, 0.94f, -3.36f, 2, 12, 1, new CubeDeformation(-0.075f, -0.09f, -0.255f))
                        .texOffs(16, 34).addBox(0.72f, 0.95f, -3.7f, 1, 12, 1, new CubeDeformation(-0.335f, -0.1f, -0.35f))
                        .texOffs(70, 91).addBox(-1.5f, 1.68f, -3.7f, 3, 3, 1, new CubeDeformation(-0.175f, -0.18f, -0.23f))
                        .texOffs(84, 91).addBox(-1, 2.21f, -4.05f, 2, 2, 1, new CubeDeformation(-0.25f, -0.25f, -0.35f)), PartPose.offset(0, 0, 0));
                body.addOrReplaceChild("gibao_manto", CubeListBuilder.create()
                        .texOffs(20, 34).addBox(-4.5f, -0.3f, -0.01f, 9, 11, 1, new CubeDeformation(-0.3f, -0.1f, -0.185f))
                        .texOffs(40, 34).addBox(-3.93f, -0.3f, 0.41f, 1, 11, 1, new CubeDeformation(-0.24f, -0.1f, -0.345f))
                        .texOffs(44, 34).addBox(2.93f, -0.3f, 0.41f, 1, 11, 1, new CubeDeformation(-0.24f, -0.1f, -0.345f))
                        .texOffs(108, 91).addBox(-0.5f, 7, 0.44f, 1, 1, 1, new CubeDeformation(0, 0, -0.34f))
                        .texOffs(112, 91).addBox(-1.5f, 6, 0.44f, 3, 1, 1, new CubeDeformation(-0.245f, 0, -0.34f))
                        .texOffs(0, 97).addBox(-2, 5, 0.44f, 4, 1, 1, new CubeDeformation(0.01f, 0, -0.34f))
                        .texOffs(10, 97).addBox(-1.5f, 4, 0.44f, 3, 1, 1, new CubeDeformation(-0.245f, 0, -0.34f))
                        .texOffs(18, 97).addBox(-0.5f, 3, 0.44f, 1, 1, 1, new CubeDeformation(0, 0, -0.34f))
                        .texOffs(78, 91).addBox(-1, 4.1f, 0.67f, 2, 3, 1, new CubeDeformation(-0.315f, -0.3f, -0.36f)), PartPose.offset(0, 2, 2.7f));
                right_arm.addOrReplaceChild("gibao_braco_d", CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-3.5f, -2.625f, -2.5f, 5, 11, 5, new CubeDeformation(-0.18f, -0.355f, -0.065f))
                        .texOffs(0, 58).addBox(-4, -2.625f, -3, 6, 4, 6, new CubeDeformation(-0.475f, -0.045f, -0.3f))
                        .texOffs(54, 76).addBox(-4, 0.75f, -3, 6, 1, 6, new CubeDeformation(-0.445f, -0.2f, -0.24f))
                        .texOffs(40, 47).addBox(-3.5f, 4.08f, -3, 5, 5, 6, new CubeDeformation(-0.035f, -0.48f, -0.44f))
                        .texOffs(78, 76).addBox(-3.5f, 7.685f, -3, 5, 1, 6, new CubeDeformation(0.005f, -0.035f, -0.345f))
                        .texOffs(100, 76).addBox(-3.5f, 8.38f, -2.5f, 5, 2, 5, new CubeDeformation(-0.24f, -0.12f, -0.24f)), PartPose.offset(0, 0, 0));
                right_arm.addOrReplaceChild("gibao_livro_d", CubeListBuilder.create()
                        .texOffs(0, 84).addBox(-3, 3.15f, -3.96f, 4, 5, 2, new CubeDeformation(-0.17f, -0.15f, -0.46f))
                        .texOffs(12, 91).addBox(-2.5f, 3.675f, -4.08f, 3, 4, 1, new CubeDeformation(-0.14f, -0.085f, -0.395f)), PartPose.offset(0, 0, 0));
                left_arm.addOrReplaceChild("gibao_braco_e", CubeListBuilder.create()
                        .texOffs(20, 18).addBox(-1.5f, -2.625f, -2.5f, 5, 11, 5, new CubeDeformation(-0.18f, -0.355f, -0.065f))
                        .texOffs(24, 58).addBox(-2, -2.625f, -3, 6, 4, 6, new CubeDeformation(-0.475f, -0.045f, -0.3f))
                        .texOffs(12, 84).addBox(-2, 0.75f, -3, 6, 1, 6, new CubeDeformation(-0.445f, -0.2f, -0.24f))
                        .texOffs(62, 47).addBox(-1.5f, 4.08f, -3, 5, 5, 6, new CubeDeformation(-0.035f, -0.48f, -0.44f))
                        .texOffs(36, 84).addBox(-1.5f, 7.685f, -3, 5, 1, 6, new CubeDeformation(0.005f, -0.035f, -0.345f))
                        .texOffs(58, 84).addBox(-1.5f, 8.38f, -2.5f, 5, 2, 5, new CubeDeformation(-0.24f, -0.12f, -0.24f)), PartPose.offset(0, 0, 0));
            }
            case "calca" -> {
                body.addOrReplaceChild("calca_cinto", CubeListBuilder.create()
                        .texOffs(48, 68).addBox(-5, 9.295f, -3, 10, 2, 6, new CubeDeformation(-0.455f, -0.295f, -0.3f))
                        .texOffs(90, 91).addBox(-1.5f, 9.275f, -3.3f, 3, 2, 1, new CubeDeformation(-0.35f, -0.225f, -0.27f))
                        .texOffs(102, 91).addBox(-1, 9.8f, -3.6f, 2, 1, 1, new CubeDeformation(-0.275f, -0.05f, -0.375f)), PartPose.offset(0, 0, 0));
                right_leg.addOrReplaceChild("calca_perna_d", CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-2.55f, -0.785f, -2.5f, 5, 13, 5, new CubeDeformation(-0.175f, -0.465f, -0.143f))
                        .texOffs(80, 18).addBox(-2.55f, -1.065f, -3, 5, 8, 6, new CubeDeformation(-0.065f, -0.435f, -0.078f))
                        .texOffs(80, 68).addBox(-2.55f, 5.625f, -3.5f, 5, 1, 7, new CubeDeformation(0.005f, -0.115f, -0.428f))
                        .texOffs(104, 68).addBox(-0.12f, -0.865f, -3.48f, 2, 7, 1, new CubeDeformation(-0.32f, -0.365f, -0.263f)), PartPose.offset(0, 0, 0));
                right_leg.addOrReplaceChild("calca_aba_d", CubeListBuilder.create()
                        .texOffs(20, 91).addBox(-2.69f, 0, -0.06f, 5, 4, 1, new CubeDeformation(-0.41f, -0.1f, -0.185f))
                        .texOffs(32, 91).addBox(-2.03f, 0, 0.36f, 1, 4, 1, new CubeDeformation(-0.24f, -0.1f, -0.345f))
                        .texOffs(22, 97).addBox(-2, 3.01f, 0.38f, 4, 1, 1, new CubeDeformation(-0.1f, -0.17f, -0.37f)), PartPose.offset(0, 0, 2.7f));
                left_leg.addOrReplaceChild("calca_perna_e", CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-2.45f, -0.785f, -2.5f, 5, 13, 5, new CubeDeformation(-0.175f, -0.465f, -0.155f))
                        .texOffs(102, 18).addBox(-2.45f, -1.065f, -3, 5, 8, 6, new CubeDeformation(-0.065f, -0.435f, -0.09f))
                        .texOffs(0, 76).addBox(-2.45f, 5.625f, -3.5f, 5, 1, 7, new CubeDeformation(0.005f, -0.115f, -0.44f))
                        .texOffs(24, 76).addBox(-1.88f, -0.865f, -3.48f, 2, 7, 1, new CubeDeformation(-0.32f, -0.365f, -0.275f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("calca_aba_e", CubeListBuilder.create()
                        .texOffs(36, 91).addBox(-2.31f, 0, -0.06f, 5, 4, 1, new CubeDeformation(-0.41f, -0.1f, -0.185f))
                        .texOffs(48, 91).addBox(1.03f, 0, 0.36f, 1, 4, 1, new CubeDeformation(-0.24f, -0.1f, -0.345f))
                        .texOffs(32, 97).addBox(-2, 3.01f, 0.38f, 4, 1, 1, new CubeDeformation(-0.1f, -0.17f, -0.37f)), PartPose.offset(0, 0, 2.7f));
            }
            case "bota" -> {
                right_leg.addOrReplaceChild("bota_pe_d", CubeListBuilder.create()
                        .texOffs(48, 34).addBox(-2.55f, 6.655f, -3.19f, 5, 6, 6, new CubeDeformation(-0.06f, -0.445f, -0.148f))
                        .texOffs(48, 58).addBox(-2.55f, 10.715f, -3.71f, 5, 2, 7, new CubeDeformation(-0.015f, -0.445f, -0.433f))
                        .texOffs(78, 84).addBox(-3.05f, 6.675f, -3, 6, 1, 6, new CubeDeformation(-0.475f, -0.045f, -0.173f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("bota_pe_e", CubeListBuilder.create()
                        .texOffs(70, 34).addBox(-2.45f, 6.655f, -3.19f, 5, 6, 6, new CubeDeformation(-0.06f, -0.445f, -0.16f))
                        .texOffs(72, 58).addBox(-2.45f, 10.715f, -3.71f, 5, 2, 7, new CubeDeformation(-0.015f, -0.445f, -0.445f))
                        .texOffs(102, 84).addBox(-2.95f, 6.675f, -3, 6, 1, 6, new CubeDeformation(-0.475f, -0.045f, -0.185f)), PartPose.offset(0, 0, 0));
            }
            default -> throw new IllegalArgumentException(peca);
        }
        return LayerDefinition.create(malha, 128, 128);
    }
}
