package com.ohm.client.render.bb;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/manto_ezran.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class MantoMalha {
    private MantoMalha() {}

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
                PartDefinition p1 = head.addOrReplaceChild("capuz_cabeca", CubeListBuilder.create()
                        .texOffs(76, 18).addBox(-5, -9.75f, -4.95f, 10, 2, 10, new CubeDeformation(-0.2f, -0.15f, -0.2f))
                        .texOffs(48, 34).addBox(-5, -8.3f, 3.475f, 10, 9, 2, new CubeDeformation(-0.3f, -0.3f, -0.425f))
                        .texOffs(0, 0).addBox(-4.985f, -8.525f, -4.4f, 1, 9, 9, new CubeDeformation(-0.065f, -0.475f, 0))
                        .texOffs(20, 0).addBox(3.985f, -8.525f, -4.4f, 1, 9, 9, new CubeDeformation(-0.065f, -0.475f, 0))
                        .texOffs(0, 74).addBox(-5, -8.3f, -5.575f, 10, 2, 2, new CubeDeformation(-0.14f, -0.1f, -0.475f))
                        .texOffs(24, 57).addBox(-5.37f, -6.8f, -5.01f, 2, 7, 1, new CubeDeformation(-0.33f, -0.3f, 0.01f))
                        .texOffs(30, 57).addBox(3.37f, -6.8f, -5.01f, 2, 7, 1, new CubeDeformation(-0.33f, -0.3f, 0.01f))
                        .texOffs(40, 78).addBox(-2, -13.7f, 7.5f, 4, 1, 1, new CubeDeformation(-0.05f, -0.1f, -0.2f))
                        .texOffs(46, 74).addBox(-1, -15.1f, 7, 2, 2, 2, new CubeDeformation(-0.2f, -0.2f, -0.4f))
                        .texOffs(106, 66).addBox(-0.5f, -6.5f, 4.6f, 1, 1, 4, new CubeDeformation(-0.1f, -0.1f, -0.4f)), PartPose.offset(0, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r0", CubeListBuilder.create().texOffs(52, 66).addBox(-3.5f, -1.55f, -0.8f, 7, 3, 3, new CubeDeformation(-0.1f, -0.05f, -0.2f)), PartPose.offsetAndRotation(0, -8.6f, 5, 0.384f, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r1", CubeListBuilder.create().texOffs(72, 66).addBox(-2, -1.3f, -0.6f, 4, 3, 3, new CubeDeformation(-0.2f, -0.3f, 0)), PartPose.offsetAndRotation(0, -8, 7, 0.6981f, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r2", CubeListBuilder.create().texOffs(24, 74).addBox(-4.5f, -1.1f, -1.3f, 9, 2, 2, new CubeDeformation(-0.3f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, -8.6f, -5, -0.1745f, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r3", CubeListBuilder.create().texOffs(50, 78).addBox(-2, -7.7f, -0.5f, 4, 1, 1, new CubeDeformation(-0.05f, -0.1f, -0.2f)), PartPose.offsetAndRotation(0, -6, 8, 0, 0, -0.5236f));
                p1.addOrReplaceChild("capuz_cabeca_r4", CubeListBuilder.create().texOffs(60, 78).addBox(-2, -7.7f, -0.5f, 4, 1, 1, new CubeDeformation(-0.05f, -0.1f, -0.2f)), PartPose.offsetAndRotation(0, -6, 8, 0, 0, -1.0472f));
                p1.addOrReplaceChild("capuz_cabeca_r5", CubeListBuilder.create().texOffs(70, 78).addBox(-2, -7.7f, -0.5f, 4, 1, 1, new CubeDeformation(-0.05f, -0.1f, -0.2f)), PartPose.offsetAndRotation(0, -6, 8, 0, 0, -1.5708f));
                p1.addOrReplaceChild("capuz_cabeca_r6", CubeListBuilder.create().texOffs(54, 74).addBox(-1, -9.1f, -1, 2, 2, 2, new CubeDeformation(-0.2f, -0.2f, -0.4f)), PartPose.offsetAndRotation(0, -6, 8, 0, 0, -1.5708f));
                p1.addOrReplaceChild("capuz_cabeca_r7", CubeListBuilder.create().texOffs(80, 78).addBox(-2, -7.7f, -0.5f, 4, 1, 1, new CubeDeformation(-0.05f, -0.1f, -0.2f)), PartPose.offsetAndRotation(0, -6, 8, 0, 0, -2.0944f));
                p1.addOrReplaceChild("capuz_cabeca_r8", CubeListBuilder.create().texOffs(90, 78).addBox(-2, -7.7f, -0.5f, 4, 1, 1, new CubeDeformation(-0.05f, -0.1f, -0.2f)), PartPose.offsetAndRotation(0, -6, 8, 0, 0, -2.618f));
                p1.addOrReplaceChild("capuz_cabeca_r9", CubeListBuilder.create().texOffs(100, 78).addBox(-2, -7.7f, -0.5f, 4, 1, 1, new CubeDeformation(-0.05f, -0.1f, -0.2f)), PartPose.offsetAndRotation(0, -6, 8, 0, 0, -3.1416f));
                p1.addOrReplaceChild("capuz_cabeca_r10", CubeListBuilder.create().texOffs(62, 74).addBox(-1, -9.1f, -1, 2, 2, 2, new CubeDeformation(-0.2f, -0.2f, -0.4f)), PartPose.offsetAndRotation(0, -6, 8, 0, 0, -3.1416f));
                p1.addOrReplaceChild("capuz_cabeca_r11", CubeListBuilder.create().texOffs(110, 78).addBox(-2, -7.7f, -0.5f, 4, 1, 1, new CubeDeformation(-0.05f, -0.1f, -0.2f)), PartPose.offsetAndRotation(0, -6, 8, 0, 0, -3.6652f));
                p1.addOrReplaceChild("capuz_cabeca_r12", CubeListBuilder.create().texOffs(0, 81).addBox(-2, -7.7f, -0.5f, 4, 1, 1, new CubeDeformation(-0.05f, -0.1f, -0.2f)), PartPose.offsetAndRotation(0, -6, 8, 0, 0, -4.1888f));
                p1.addOrReplaceChild("capuz_cabeca_r13", CubeListBuilder.create().texOffs(10, 81).addBox(-2, -7.7f, -0.5f, 4, 1, 1, new CubeDeformation(-0.05f, -0.1f, -0.2f)), PartPose.offsetAndRotation(0, -6, 8, 0, 0, -4.7124f));
                p1.addOrReplaceChild("capuz_cabeca_r14", CubeListBuilder.create().texOffs(70, 74).addBox(-1, -9.1f, -1, 2, 2, 2, new CubeDeformation(-0.2f, -0.2f, -0.4f)), PartPose.offsetAndRotation(0, -6, 8, 0, 0, -4.7124f));
                p1.addOrReplaceChild("capuz_cabeca_r15", CubeListBuilder.create().texOffs(20, 81).addBox(-2, -7.7f, -0.5f, 4, 1, 1, new CubeDeformation(-0.05f, -0.1f, -0.2f)), PartPose.offsetAndRotation(0, -6, 8, 0, 0, -5.236f));
                p1.addOrReplaceChild("capuz_cabeca_r16", CubeListBuilder.create().texOffs(30, 81).addBox(-2, -7.7f, -0.5f, 4, 1, 1, new CubeDeformation(-0.05f, -0.1f, -0.2f)), PartPose.offsetAndRotation(0, -6, 8, 0, 0, -5.7596f));
            }
            case "gibao" -> {
                PartDefinition p1 = body.addOrReplaceChild("gibao_corpo", CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-4.5f, -0.55f, -2.5f, 9, 13, 5, new CubeDeformation(-0.14f, -0.45f, -0.14f))
                        .texOffs(20, 46).addBox(-5, -1.25f, -3.5f, 10, 3, 7, new CubeDeformation(-0.1f, -0.35f, -0.3f))
                        .texOffs(116, 18).addBox(-2.5f, 0.6f, -3.175f, 5, 11, 1, new CubeDeformation(-0.3f, -0.2f, -0.225f)), PartPose.offset(0, 0, 0));
                p1.addOrReplaceChild("gibao_corpo_r0", CubeListBuilder.create().texOffs(78, 74).addBox(-1.5f, -1.5f, -0.5f, 3, 3, 1, new CubeDeformation(-0.4f, -0.4f, -0.2f)), PartPose.offsetAndRotation(0, 1.1f, -3.4f, 0, 0, 0.7854f));
                PartDefinition p2 = body.addOrReplaceChild("gibao_costas", CubeListBuilder.create()
                        .texOffs(54, 18).addBox(-5, 0.5f, 2.45f, 10, 12, 1, new CubeDeformation(-0.3f, -0.1f, -0.15f))
                        .texOffs(40, 81).addBox(-5, 12.25f, 2.45f, 10, 1, 1, new CubeDeformation(-0.1f, -0.05f, -0.05f)), PartPose.offset(0, 0, 0));
                p2.addOrReplaceChild("gibao_costas_r0", CubeListBuilder.create().texOffs(116, 74).addBox(-1, -1, -0.5f, 2, 2, 1, new CubeDeformation(-0.4f, -0.4f, -0.2f)), PartPose.offsetAndRotation(2, 5.4f, 3.5f, 0, 0, 0.7854f));
                p2.addOrReplaceChild("gibao_costas_r1", CubeListBuilder.create().texOffs(122, 74).addBox(-1, -1, -0.5f, 2, 2, 1, new CubeDeformation(-0.4f, -0.4f, -0.2f)), PartPose.offsetAndRotation(-2, 5.4f, 3.5f, 0, 0, 0.7854f));
                PartDefinition p3 = right_arm.addOrReplaceChild("gibao_braco_d", CubeListBuilder.create()
                        .texOffs(68, 0).addBox(-3.52f, -2.425f, -2.5f, 5, 11, 5, new CubeDeformation(-0.22f, -0.175f, -0.2f))
                        .texOffs(82, 46).addBox(-4.3f, -3.4f, -3, 6, 3, 6, new CubeDeformation(-0.2f, -0.2f, 0))
                        .texOffs(68, 57).addBox(-4.35f, -0.9f, -3.5f, 6, 1, 7, new CubeDeformation(-0.05f, -0.1f, -0.4f))
                        .texOffs(0, 34).addBox(-4.15f, 3, -3, 6, 6, 6, new CubeDeformation(-0.25f, -0.4f, 0))
                        .texOffs(94, 57).addBox(-4.15f, 8.4f, -3.5f, 6, 1, 7, new CubeDeformation(-0.05f, 0, -0.3f)), PartPose.offset(0, 0, 0));
                p3.addOrReplaceChild("gibao_braco_d_r0", CubeListBuilder.create().texOffs(86, 74).addBox(-1, -1, -1, 2, 2, 2, new CubeDeformation(-0.3f, -0.3f, -0.3f)), PartPose.offsetAndRotation(-2.3f, -4.7f, 0, -0.7854f, 0, 0.7854f));
                PartDefinition p4 = left_arm.addOrReplaceChild("gibao_braco_e", CubeListBuilder.create()
                        .texOffs(88, 0).addBox(-1.48f, -2.425f, -2.5f, 5, 11, 5, new CubeDeformation(-0.22f, -0.175f, -0.2f))
                        .texOffs(0, 57).addBox(-1.7f, -3.4f, -3, 6, 3, 6, new CubeDeformation(-0.2f, -0.2f, 0))
                        .texOffs(0, 66).addBox(-1.65f, -0.9f, -3.5f, 6, 1, 7, new CubeDeformation(-0.05f, -0.1f, -0.4f))
                        .texOffs(24, 34).addBox(-1.85f, 3, -3, 6, 6, 6, new CubeDeformation(-0.25f, -0.4f, 0))
                        .texOffs(26, 66).addBox(-1.85f, 8.4f, -3.5f, 6, 1, 7, new CubeDeformation(-0.05f, 0, -0.3f)), PartPose.offset(0, 0, 0));
                p4.addOrReplaceChild("gibao_braco_e_r0", CubeListBuilder.create().texOffs(94, 74).addBox(-1, -1, -1, 2, 2, 2, new CubeDeformation(-0.3f, -0.3f, -0.3f)), PartPose.offsetAndRotation(2.3f, -4.7f, 0, -0.7854f, 0, 0.7854f));
            }
            case "calca" -> {
                body.addOrReplaceChild("calca_cinto", CubeListBuilder.create()
                        .texOffs(36, 57).addBox(-5, 10.6f, -3, 10, 2, 6, new CubeDeformation(-0.4f, -0.2f, -0.4f))
                        .texOffs(102, 74).addBox(-1.5f, 10.6f, -3.275f, 3, 2, 1, new CubeDeformation(-0.4f, 0, -0.275f))
                        .texOffs(54, 46).addBox(-1.5f, 11.8f, -3.675f, 3, 9, 1, new CubeDeformation(-0.3f, -0.4f, -0.275f))
                        .texOffs(110, 74).addBox(-1, 17.8f, -3.95f, 2, 2, 1, new CubeDeformation(-0.4f, -0.4f, -0.35f)), PartPose.offset(0, 0, 0));
                right_leg.addOrReplaceChild("calca_perna_d", CubeListBuilder.create()
                        .texOffs(14, 18).addBox(-2.69f, -0.1f, -2.5f, 5, 10, 5, new CubeDeformation(-0.31f, -0.1f, -0.188f))
                        .texOffs(62, 46).addBox(-2.75f, 0, -3.075f, 4, 9, 1, new CubeDeformation(-0.05f, -0.2f, -0.213f))
                        .texOffs(108, 0).addBox(-3.1f, -0.2f, -2.8f, 1, 10, 6, new CubeDeformation(-0.2f, -0.4f, -0.388f))
                        .texOffs(72, 34).addBox(-2.9f, -0.1f, 2.2f, 5, 10, 1, new CubeDeformation(-0.2f, -0.3f, -0.188f))
                        .texOffs(62, 81).addBox(-3.25f, 8.6f, -3.1f, 5, 1, 1, new CubeDeformation(-0.45f, -0.1f, -0.138f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("calca_perna_e", CubeListBuilder.create()
                        .texOffs(34, 18).addBox(-2.31f, -0.1f, -2.5f, 5, 10, 5, new CubeDeformation(-0.31f, -0.1f, -0.2f))
                        .texOffs(72, 46).addBox(-1.25f, 0, -3.075f, 4, 9, 1, new CubeDeformation(-0.05f, -0.2f, -0.225f))
                        .texOffs(0, 18).addBox(2.1f, -0.2f, -2.8f, 1, 10, 6, new CubeDeformation(-0.2f, -0.4f, -0.4f))
                        .texOffs(104, 34).addBox(-2.1f, -0.1f, 2.2f, 5, 10, 1, new CubeDeformation(-0.2f, -0.3f, -0.2f))
                        .texOffs(74, 81).addBox(-1.75f, 8.6f, -3.1f, 5, 1, 1, new CubeDeformation(-0.45f, -0.1f, -0.15f)), PartPose.offset(0, 0, 0));
            }
            case "bota" -> {
                right_leg.addOrReplaceChild("bota_pe_d", CubeListBuilder.create()
                        .texOffs(84, 34).addBox(-2.73f, 6.515f, -2.5f, 5, 6, 5, new CubeDeformation(-0.21f, -0.485f, -0.038f))
                        .texOffs(0, 78).addBox(-2.2f, 9.99f, -3.3f, 4, 2, 1, new CubeDeformation(0, -0.01f, -0.088f))
                        .texOffs(86, 66).addBox(-2.2f, 5.8f, -3.15f, 4, 5, 1, new CubeDeformation(-0.2f, -0.4f, -0.188f))
                        .texOffs(10, 78).addBox(-2.2f, 10.275f, -3.85f, 4, 2, 1, new CubeDeformation(-0.1f, -0.325f, -0.138f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("bota_pe_e", CubeListBuilder.create()
                        .texOffs(0, 46).addBox(-2.27f, 6.515f, -2.5f, 5, 6, 5, new CubeDeformation(-0.21f, -0.485f, -0.05f))
                        .texOffs(20, 78).addBox(-1.8f, 9.99f, -3.3f, 4, 2, 1, new CubeDeformation(0, -0.01f, -0.1f))
                        .texOffs(96, 66).addBox(-1.8f, 5.8f, -3.15f, 4, 5, 1, new CubeDeformation(-0.2f, -0.4f, -0.2f))
                        .texOffs(30, 78).addBox(-1.8f, 10.275f, -3.85f, 4, 2, 1, new CubeDeformation(-0.1f, -0.325f, -0.15f)), PartPose.offset(0, 0, 0));
            }
            default -> throw new IllegalArgumentException(peca);
        }
        return LayerDefinition.create(malha, 128, 128);
    }
}
