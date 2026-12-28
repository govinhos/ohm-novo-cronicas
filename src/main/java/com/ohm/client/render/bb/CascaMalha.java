package com.ohm.client.render.bb;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/casca_ecos.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class CascaMalha {
    private CascaMalha() {}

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
                        .texOffs(40, 18).addBox(-5, -9.65f, -5, 10, 2, 10, new CubeDeformation(-0.1f, -0.25f, -0.1f))
                        .texOffs(0, 44).addBox(-5, -8.1f, 3.575f, 10, 8, 2, new CubeDeformation(-0.05f, -0.1f, -0.375f))
                        .texOffs(28, 0).addBox(-5.05f, -8.12f, -4.9f, 1, 7, 10, new CubeDeformation(0, -0.08f, -0.4f))
                        .texOffs(50, 0).addBox(4.05f, -8.12f, -4.9f, 1, 7, 10, new CubeDeformation(0, -0.08f, -0.4f))
                        .texOffs(80, 71).addBox(-5.5f, -8.75f, -5.85f, 11, 3, 2, new CubeDeformation(-0.4f, -0.45f, -0.25f))
                        .texOffs(76, 63).addBox(-2, -10.05f, -6.4f, 4, 5, 2, new CubeDeformation(-0.4f, -0.25f, -0.2f))
                        .texOffs(88, 63).addBox(-1, -12.05f, -4.3f, 2, 3, 4, new CubeDeformation(-0.3f, -0.25f, -0.3f))
                        .texOffs(106, 71).addBox(-1, -11.15f, -0.5f, 2, 2, 3, new CubeDeformation(-0.4f, -0.15f, -0.1f))
                        .texOffs(58, 78).addBox(-0.5f, -10.3f, 2.2f, 1, 1, 3, new CubeDeformation(0, 0, -0.4f))
                        .texOffs(116, 71).addBox(-7, -9.4f, -1.9f, 3, 2, 3, new CubeDeformation(-0.4f, -0.2f, -0.3f))
                        .texOffs(0, 78).addBox(4, -9.4f, -1.9f, 3, 2, 3, new CubeDeformation(-0.4f, -0.2f, -0.3f))
                        .texOffs(12, 78).addBox(-7.35f, -12, -1.35f, 2, 3, 2, new CubeDeformation(-0.45f, 0, -0.35f))
                        .texOffs(20, 78).addBox(5.35f, -12, -1.35f, 2, 3, 2, new CubeDeformation(-0.45f, 0, -0.35f))
                        .texOffs(28, 83).addBox(-2.85f, -6.5f, -5.65f, 1, 2, 1, new CubeDeformation(-0.05f, -0.2f, -0.15f))
                        .texOffs(32, 83).addBox(1.85f, -6.5f, -5.65f, 1, 2, 1, new CubeDeformation(-0.05f, -0.2f, -0.15f))
                        .texOffs(36, 83).addBox(-4.35f, -6.7f, -5.65f, 1, 2, 1, new CubeDeformation(-0.05f, -0.4f, -0.15f))
                        .texOffs(40, 83).addBox(3.35f, -6.7f, -5.65f, 1, 2, 1, new CubeDeformation(-0.05f, -0.4f, -0.15f))
                        .texOffs(24, 44).addBox(-6.1f, -2.4f, -5.5f, 2, 3, 7, new CubeDeformation(-0.4f, -0.2f, -0.1f))
                        .texOffs(42, 44).addBox(4.1f, -2.4f, -5.5f, 2, 3, 7, new CubeDeformation(-0.4f, -0.2f, -0.1f))
                        .texOffs(66, 78).addBox(-4.5f, -0.95f, -6.1f, 9, 2, 2, new CubeDeformation(0, -0.35f, -0.3f))
                        .texOffs(124, 83).addBox(-1.65f, -1.5f, -5.85f, 1, 1, 1, new CubeDeformation(-0.05f, 0, -0.15f))
                        .texOffs(0, 87).addBox(0.65f, -1.5f, -5.85f, 1, 1, 1, new CubeDeformation(-0.05f, 0, -0.15f))
                        .texOffs(44, 83).addBox(-3.55f, -2.25f, -5.85f, 1, 2, 1, new CubeDeformation(-0.05f, -0.25f, -0.15f))
                        .texOffs(48, 83).addBox(2.55f, -2.25f, -5.85f, 1, 2, 1, new CubeDeformation(-0.05f, -0.25f, -0.15f))
                        .texOffs(4, 87).addBox(-4.1f, -7.8f, -6.175f, 2, 1, 1, new CubeDeformation(-0.1f, -0.2f, -0.325f))
                        .texOffs(10, 87).addBox(2.1f, -7.8f, -6.175f, 2, 1, 1, new CubeDeformation(-0.1f, -0.2f, -0.325f)), PartPose.offset(0, 0, 0));
            }
            case "gibao" -> {
                body.addOrReplaceChild("gibao_corpo", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5f, -0.55f, -2.5f, 9, 13, 5, new CubeDeformation(-0.14f, -0.45f, -0.14f))
                        .texOffs(88, 78).addBox(-4.5f, 1.4f, -3.275f, 9, 3, 1, new CubeDeformation(-0.2f, 0, -0.025f))
                        .texOffs(108, 78).addBox(-4, 3.9f, -3.185f, 8, 3, 1, new CubeDeformation(-0.05f, 0, -0.115f))
                        .texOffs(0, 83).addBox(-4, 6.4f, -3.095f, 8, 3, 1, new CubeDeformation(-0.4f, 0, -0.205f))
                        .texOffs(0, 54).addBox(-5, -0.65f, -3.5f, 10, 2, 7, new CubeDeformation(-0.1f, -0.25f, -0.2f))
                        .texOffs(16, 87).addBox(-5.05f, 2.7f, -3.8f, 4, 1, 1, new CubeDeformation(-0.45f, -0.1f, -0.2f))
                        .texOffs(26, 87).addBox(1.05f, 2.7f, -3.8f, 4, 1, 1, new CubeDeformation(-0.45f, -0.1f, -0.2f))
                        .texOffs(36, 87).addBox(-5.05f, 5.1f, -3.725f, 4, 1, 1, new CubeDeformation(-0.45f, -0.1f, -0.275f))
                        .texOffs(46, 87).addBox(1.05f, 5.1f, -3.725f, 4, 1, 1, new CubeDeformation(-0.45f, -0.1f, -0.275f))
                        .texOffs(56, 87).addBox(-5.05f, 7.5f, -3.65f, 4, 1, 1, new CubeDeformation(-0.45f, -0.1f, -0.35f))
                        .texOffs(66, 87).addBox(1.05f, 7.5f, -3.65f, 4, 1, 1, new CubeDeformation(-0.45f, -0.1f, -0.35f))
                        .texOffs(28, 78).addBox(-1, 2.3f, -3.85f, 2, 4, 1, new CubeDeformation(-0.1f, -0.1f, -0.25f)), PartPose.offset(0, 0, 0));
                body.addOrReplaceChild("gibao_costas", CubeListBuilder.create()
                        .texOffs(80, 18).addBox(-4.5f, 0.3f, 2.3f, 9, 11, 1, new CubeDeformation(-0.3f, -0.3f, 0))
                        .texOffs(48, 71).addBox(-1, 0.6f, 3.2f, 2, 3, 3, new CubeDeformation(-0.4f, -0.4f, 0))
                        .texOffs(60, 83).addBox(-0.5f, 0.1f, 6, 1, 2, 1, new CubeDeformation(-0.1f, -0.3f, 0))
                        .texOffs(58, 71).addBox(-1, 3.8f, 2.9f, 2, 3, 3, new CubeDeformation(-0.4f, -0.4f, -0.3f))
                        .texOffs(64, 83).addBox(-0.5f, 3.3f, 5.4f, 1, 2, 1, new CubeDeformation(-0.1f, -0.3f, 0))
                        .texOffs(34, 78).addBox(-1, 6.8f, 3.05f, 2, 3, 2, new CubeDeformation(-0.4f, -0.4f, -0.15f))
                        .texOffs(68, 83).addBox(-0.5f, 6.3f, 4.7f, 1, 2, 1, new CubeDeformation(-0.1f, -0.3f, 0)), PartPose.offset(0, 0, 0));
                right_arm.addOrReplaceChild("gibao_braco_d", CubeListBuilder.create()
                        .texOffs(72, 0).addBox(-3.52f, -2.425f, -2.5f, 5, 11, 5, new CubeDeformation(-0.22f, -0.175f, -0.2f))
                        .texOffs(60, 44).addBox(-4.25f, -3.4f, -3.5f, 6, 3, 7, new CubeDeformation(-0.25f, 0, -0.4f))
                        .texOffs(34, 54).addBox(-4.7f, -0.95f, -3, 6, 3, 6, new CubeDeformation(-0.3f, -0.35f, -0.2f))
                        .texOffs(42, 78).addBox(-4.25f, -6, -1, 2, 3, 2, new CubeDeformation(-0.35f, -0.2f, 0))
                        .texOffs(100, 18).addBox(-3.6f, 4.1f, -3, 5, 5, 6, new CubeDeformation(0, -0.3f, -0.35f))
                        .texOffs(0, 71).addBox(-4.1f, 3.9f, -3, 6, 1, 6, new CubeDeformation(-0.4f, -0.1f, -0.25f))
                        .texOffs(68, 71).addBox(-4.4f, 5.5f, -1, 1, 4, 2, new CubeDeformation(0, -0.1f, -0.3f)), PartPose.offset(0, 0, 0));
                left_arm.addOrReplaceChild("gibao_braco_e", CubeListBuilder.create()
                        .texOffs(92, 0).addBox(-1.48f, -2.425f, -2.5f, 5, 11, 5, new CubeDeformation(-0.22f, -0.175f, -0.2f))
                        .texOffs(86, 44).addBox(-1.75f, -3.4f, -3.5f, 6, 3, 7, new CubeDeformation(-0.25f, 0, -0.4f))
                        .texOffs(58, 54).addBox(-1.3f, -0.95f, -3, 6, 3, 6, new CubeDeformation(-0.3f, -0.35f, -0.2f))
                        .texOffs(50, 78).addBox(2.25f, -6, -1, 2, 3, 2, new CubeDeformation(-0.35f, -0.2f, 0))
                        .texOffs(0, 33).addBox(-1.4f, 4.1f, -3, 5, 5, 6, new CubeDeformation(0, -0.3f, -0.35f))
                        .texOffs(24, 71).addBox(-1.9f, 3.9f, -3, 6, 1, 6, new CubeDeformation(-0.4f, -0.1f, -0.25f))
                        .texOffs(74, 71).addBox(3.4f, 5.5f, -1, 1, 4, 2, new CubeDeformation(0, -0.1f, -0.3f)), PartPose.offset(0, 0, 0));
            }
            case "calca" -> {
                body.addOrReplaceChild("calca_cinto", CubeListBuilder.create()
                        .texOffs(0, 63).addBox(-5, 10.6f, -3, 10, 2, 6, new CubeDeformation(-0.4f, -0.2f, -0.4f))
                        .texOffs(52, 83).addBox(-1.5f, 10.6f, -3.275f, 3, 2, 1, new CubeDeformation(-0.4f, 0, -0.275f))
                        .texOffs(100, 63).addBox(-2.5f, 11.95f, -3.4f, 5, 6, 1, new CubeDeformation(-0.4f, -0.35f, -0.2f)), PartPose.offset(0, 0, 0));
                right_leg.addOrReplaceChild("calca_perna_d", CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-2.69f, -0.1f, -2.5f, 5, 10, 5, new CubeDeformation(-0.31f, -0.1f, -0.188f))
                        .texOffs(22, 33).addBox(-3.325f, -0.25f, -3.025f, 5, 5, 6, new CubeDeformation(-0.375f, -0.35f, -0.263f))
                        .texOffs(82, 54).addBox(-2.85f, 3.9f, -3.025f, 4, 3, 6, new CubeDeformation(-0.05f, -0.3f, -0.363f))
                        .texOffs(18, 83).addBox(-1.9f, 5.6f, -3.9f, 3, 2, 2, new CubeDeformation(-0.2f, 0, -0.488f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("calca_perna_e", CubeListBuilder.create()
                        .texOffs(20, 18).addBox(-2.31f, -0.1f, -2.5f, 5, 10, 5, new CubeDeformation(-0.31f, -0.1f, -0.2f))
                        .texOffs(64, 33).addBox(-1.675f, -0.25f, -3.025f, 5, 5, 6, new CubeDeformation(-0.375f, -0.35f, -0.275f))
                        .texOffs(102, 54).addBox(-1.15f, 3.9f, -3.025f, 4, 3, 6, new CubeDeformation(-0.05f, -0.3f, -0.375f))
                        .texOffs(94, 83).addBox(-1.1f, 5.6f, -3.4f, 3, 2, 1, new CubeDeformation(-0.2f, 0, 0)), PartPose.offset(0, 0, 0));
            }
            case "bota" -> {
                right_leg.addOrReplaceChild("bota_pe_d", CubeListBuilder.create()
                        .texOffs(44, 33).addBox(-2.73f, 6.515f, -2.5f, 5, 6, 5, new CubeDeformation(-0.21f, -0.485f, -0.038f))
                        .texOffs(72, 83).addBox(-2.2f, 9.99f, -3.3f, 4, 2, 1, new CubeDeformation(0, -0.01f, -0.088f))
                        .texOffs(32, 63).addBox(-2.85f, 6.65f, -3, 5, 2, 6, new CubeDeformation(-0.05f, -0.35f, -0.238f))
                        .texOffs(82, 83).addBox(0.725f, 10.435f, -4.05f, 1, 2, 1, new CubeDeformation(-0.025f, -0.465f, -0.038f))
                        .texOffs(86, 83).addBox(-0.725f, 10.435f, -4.05f, 1, 2, 1, new CubeDeformation(-0.025f, -0.465f, -0.038f))
                        .texOffs(90, 83).addBox(-2.175f, 10.435f, -4.05f, 1, 2, 1, new CubeDeformation(-0.025f, -0.465f, -0.038f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("bota_pe_e", CubeListBuilder.create()
                        .texOffs(86, 33).addBox(-2.27f, 6.515f, -2.5f, 5, 6, 5, new CubeDeformation(-0.21f, -0.485f, -0.05f))
                        .texOffs(102, 83).addBox(-1.8f, 9.99f, -3.3f, 4, 2, 1, new CubeDeformation(0, -0.01f, -0.1f))
                        .texOffs(54, 63).addBox(-2.15f, 6.65f, -3, 5, 2, 6, new CubeDeformation(-0.05f, -0.35f, -0.25f))
                        .texOffs(112, 83).addBox(-1.725f, 10.435f, -4.05f, 1, 2, 1, new CubeDeformation(-0.025f, -0.465f, -0.05f))
                        .texOffs(116, 83).addBox(-0.275f, 10.435f, -4.05f, 1, 2, 1, new CubeDeformation(-0.025f, -0.465f, -0.05f))
                        .texOffs(120, 83).addBox(1.175f, 10.435f, -4.05f, 1, 2, 1, new CubeDeformation(-0.025f, -0.465f, -0.05f)), PartPose.offset(0, 0, 0));
            }
            default -> throw new IllegalArgumentException(peca);
        }
        return LayerDefinition.create(malha, 128, 128);
    }
}
