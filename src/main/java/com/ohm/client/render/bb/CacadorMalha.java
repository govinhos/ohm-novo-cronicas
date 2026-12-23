package com.ohm.client.render.bb;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/cacador_sulco.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class CacadorMalha {
    private CacadorMalha() {}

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
                        .texOffs(40, 18).addBox(-5, -9.5f, -4.95f, 10, 2, 10, new CubeDeformation(-0.2f, -0.4f, -0.2f))
                        .texOffs(0, 33).addBox(-5, -8.3f, 3.475f, 10, 9, 2, new CubeDeformation(-0.3f, -0.3f, -0.425f))
                        .texOffs(0, 0).addBox(-4.985f, -8.525f, -4.4f, 1, 9, 9, new CubeDeformation(-0.065f, -0.475f, 0))
                        .texOffs(20, 0).addBox(3.985f, -8.525f, -4.4f, 1, 9, 9, new CubeDeformation(-0.065f, -0.475f, 0))
                        .texOffs(98, 80).addBox(-5, -8.3f, -5.575f, 10, 2, 2, new CubeDeformation(-0.14f, -0.1f, -0.475f))
                        .texOffs(58, 55).addBox(-5.37f, -6.8f, -5.01f, 2, 7, 1, new CubeDeformation(-0.33f, -0.3f, 0.01f))
                        .texOffs(64, 55).addBox(3.37f, -6.8f, -5.01f, 2, 7, 1, new CubeDeformation(-0.33f, -0.3f, 0.01f))
                        .texOffs(76, 73).addBox(-2.5f, -9.35f, -7.8f, 5, 3, 3, new CubeDeformation(-0.3f, -0.35f, -0.2f))
                        .texOffs(62, 86).addBox(-2, -8.8f, -8.425f, 4, 2, 1, new CubeDeformation(-0.2f, -0.1f, -0.125f))
                        .texOffs(10, 90).addBox(-4.3f, -8.375f, -5.675f, 2, 1, 1, new CubeDeformation(-0.4f, -0.025f, -0.325f))
                        .texOffs(16, 90).addBox(2.3f, -8.375f, -5.675f, 2, 1, 1, new CubeDeformation(-0.4f, -0.025f, -0.325f))
                        .texOffs(24, 80).addBox(-3.65f, -7.55f, -7.75f, 2, 2, 3, new CubeDeformation(-0.45f, -0.45f, -0.45f))
                        .texOffs(34, 80).addBox(1.65f, -7.55f, -7.75f, 2, 2, 3, new CubeDeformation(-0.45f, -0.45f, -0.45f)), PartPose.offset(0, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r0", CubeListBuilder.create().texOffs(44, 80).addBox(-0.475f, -3.45f, -0.375f, 1, 4, 1, new CubeDeformation(-0.125f, -0.45f, -0.075f)), PartPose.offsetAndRotation(-2.7f, -6.4f, -7.7f, 0, 0, -0.2443f));
                p1.addOrReplaceChild("capuz_cabeca_r1", CubeListBuilder.create().texOffs(48, 80).addBox(-0.525f, -3.45f, -0.375f, 1, 4, 1, new CubeDeformation(-0.125f, -0.45f, -0.075f)), PartPose.offsetAndRotation(2.7f, -6.4f, -7.7f, 0, 0, 0.2443f));
                p1.addOrReplaceChild("capuz_cabeca_r2", CubeListBuilder.create().texOffs(122, 80).addBox(-1.2f, -2.8f, -0.5f, 2, 3, 1, new CubeDeformation(0, 0, 0)), PartPose.offsetAndRotation(-4.4f, -8.8f, 0.5f, -0.2094f, 0, -0.4887f));
                p1.addOrReplaceChild("capuz_cabeca_r3", CubeListBuilder.create().texOffs(0, 86).addBox(-0.8f, -2.8f, -0.5f, 2, 3, 1, new CubeDeformation(0, 0, 0)), PartPose.offsetAndRotation(4.4f, -8.8f, 0.5f, -0.2094f, 0, 0.4887f));
                p1.addOrReplaceChild("capuz_cabeca_r4", CubeListBuilder.create().texOffs(52, 80).addBox(-1, -2.5f, -0.95f, 2, 3, 2, new CubeDeformation(-0.3f, -0.4f, -0.35f)), PartPose.offsetAndRotation(0, -8.9f, -3.6f, -0.4189f, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r5", CubeListBuilder.create().texOffs(60, 80).addBox(-1, -2.9f, -0.95f, 2, 3, 2, new CubeDeformation(-0.3f, 0, -0.35f)), PartPose.offsetAndRotation(0, -8.9f, -1.95f, -0.4189f, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r6", CubeListBuilder.create().texOffs(92, 73).addBox(-1, -3.65f, -0.95f, 2, 4, 2, new CubeDeformation(-0.3f, -0.25f, -0.35f)), PartPose.offsetAndRotation(0, -8.9f, -0.3f, -0.4189f, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r7", CubeListBuilder.create().texOffs(100, 73).addBox(-1, -3.65f, -0.95f, 2, 4, 2, new CubeDeformation(-0.3f, -0.25f, -0.35f)), PartPose.offsetAndRotation(0, -8.9f, 1.35f, -0.4189f, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r8", CubeListBuilder.create().texOffs(108, 73).addBox(-1, -3.45f, -0.95f, 2, 4, 2, new CubeDeformation(-0.3f, -0.45f, -0.35f)), PartPose.offsetAndRotation(0, -8.9f, 3, -0.4189f, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r9", CubeListBuilder.create().texOffs(68, 80).addBox(-1, -2.7f, -0.95f, 2, 3, 2, new CubeDeformation(-0.3f, -0.2f, -0.35f)), PartPose.offsetAndRotation(0, -8.9f, 4.65f, -0.4189f, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r10", CubeListBuilder.create().texOffs(76, 80).addBox(-1, -1, -0.45f, 2, 2, 3, new CubeDeformation(-0.35f, -0.3f, -0.35f)), PartPose.offsetAndRotation(0, -6.3f, 5, -0.384f, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r11", CubeListBuilder.create().texOffs(6, 86).addBox(-1, -1, -0.125f, 2, 2, 2, new CubeDeformation(-0.35f, -0.3f, -0.025f)), PartPose.offsetAndRotation(0, -4.4f, 5, -0.384f, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r12", CubeListBuilder.create().texOffs(14, 86).addBox(-1, -1, -0.3f, 2, 2, 2, new CubeDeformation(-0.35f, -0.3f, -0.2f)), PartPose.offsetAndRotation(0, -2.5f, 5, -0.384f, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r13", CubeListBuilder.create().texOffs(22, 86).addBox(-1, -1, -0.475f, 2, 2, 2, new CubeDeformation(-0.35f, -0.3f, -0.375f)), PartPose.offsetAndRotation(0, -0.6f, 5, -0.384f, 0, 0));
            }
            case "gibao" -> {
                PartDefinition p1 = body.addOrReplaceChild("gibao_corpo", CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-4.5f, -0.55f, -2.5f, 9, 13, 5, new CubeDeformation(-0.14f, -0.45f, -0.14f))
                        .texOffs(40, 44).addBox(-4, 1.6f, -3.05f, 8, 9, 1, new CubeDeformation(-0.1f, 0, -0.25f))
                        .texOffs(58, 44).addBox(-4, 1.6f, 2.05f, 8, 9, 1, new CubeDeformation(-0.1f, 0, -0.25f))
                        .texOffs(76, 44).addBox(-5, -0.75f, -3.5f, 10, 3, 7, new CubeDeformation(-0.1f, -0.25f, -0.3f))
                        .texOffs(22, 90).addBox(-2, 8.1f, -3.475f, 4, 1, 1, new CubeDeformation(-0.3f, -0.1f, -0.275f))
                        .texOffs(32, 90).addBox(-2, 5.7f, -3.475f, 4, 1, 1, new CubeDeformation(-0.3f, -0.1f, -0.275f))
                        .texOffs(42, 90).addBox(-2, 3.3f, -3.475f, 4, 1, 1, new CubeDeformation(-0.3f, -0.1f, -0.275f)), PartPose.offset(0, 0, 0));
                p1.addOrReplaceChild("gibao_corpo_r0", CubeListBuilder.create().texOffs(20, 18).addBox(-1, -6.5f, -0.49f, 2, 13, 1, new CubeDeformation(-0.2f, -0.3f, -0.31f)), PartPose.offsetAndRotation(0, 6, -2.9f, 0, 0, -0.6632f));
                PartDefinition p2 = body.addOrReplaceChild("gibao_costas", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
                p2.addOrReplaceChild("gibao_costas_r0", CubeListBuilder.create().texOffs(12, 55).addBox(-1.9f, -0.3f, -0.7f, 2, 8, 1, new CubeDeformation(-0.1f, -0.3f, -0.3f)), PartPose.offsetAndRotation(4.6f, 2.2f, 3, 0.1571f, 0, 0));
                p2.addOrReplaceChild("gibao_costas_r1", CubeListBuilder.create().texOffs(110, 44).addBox(-1.9f, 0, -0.45f, 2, 9, 1, new CubeDeformation(-0.1f, 0, -0.3f)), PartPose.offsetAndRotation(2.75f, 2.2f, 3, 0.1571f, 0, 0));
                p2.addOrReplaceChild("gibao_costas_r2", CubeListBuilder.create().texOffs(24, 33).addBox(-1.9f, -0.1f, -0.7f, 2, 10, 1, new CubeDeformation(-0.1f, -0.1f, -0.3f)), PartPose.offsetAndRotation(0.9f, 2.2f, 3, 0.1571f, 0, 0));
                p2.addOrReplaceChild("gibao_costas_r3", CubeListBuilder.create().texOffs(116, 44).addBox(-1.9f, 0, -0.45f, 2, 9, 1, new CubeDeformation(-0.1f, 0, -0.3f)), PartPose.offsetAndRotation(-0.95f, 2.2f, 3, 0.1571f, 0, 0));
                p2.addOrReplaceChild("gibao_costas_r4", CubeListBuilder.create().texOffs(18, 55).addBox(-1.9f, -0.3f, -0.7f, 2, 8, 1, new CubeDeformation(-0.1f, -0.3f, -0.3f)), PartPose.offsetAndRotation(-2.8f, 2.2f, 3, 0.1571f, 0, 0));
                p2.addOrReplaceChild("gibao_costas_r5", CubeListBuilder.create().texOffs(26, 18).addBox(-2, -4.8f, -0.8f, 4, 10, 3, new CubeDeformation(-0.3f, -0.2f, -0.1f)), PartPose.offsetAndRotation(0, 6, 5, 0, 0, 0.8378f));
                p2.addOrReplaceChild("gibao_costas_r6", CubeListBuilder.create().texOffs(0, 80).addBox(-2, -5.1f, -1.3f, 4, 2, 4, new CubeDeformation(0, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 6, 5, 0, 0, 0.8378f));
                p2.addOrReplaceChild("gibao_costas_r7", CubeListBuilder.create().texOffs(86, 80).addBox(0.4f, -8.5f, -0.5f, 1, 4, 1, new CubeDeformation(-0.3f, -0.1f, -0.3f)), PartPose.offsetAndRotation(0, 6, 5, 0, 0, 0.8378f));
                p2.addOrReplaceChild("gibao_costas_r8", CubeListBuilder.create().texOffs(80, 86).addBox(-0.1f, -8.6f, -0.5f, 2, 2, 1, new CubeDeformation(-0.35f, 0, -0.38f)), PartPose.offsetAndRotation(0, 6, 5, 0, 0, 0.8378f));
                p2.addOrReplaceChild("gibao_costas_r9", CubeListBuilder.create().texOffs(16, 80).addBox(-1.2f, -9.25f, -0.7f, 1, 5, 1, new CubeDeformation(-0.3f, -0.35f, -0.3f)), PartPose.offsetAndRotation(0, 6, 5, 0, 0, 0.8378f));
                p2.addOrReplaceChild("gibao_costas_r10", CubeListBuilder.create().texOffs(86, 86).addBox(-1.7f, -9.1f, -0.7f, 2, 2, 1, new CubeDeformation(-0.35f, 0, -0.38f)), PartPose.offsetAndRotation(0, 6, 5, 0, 0, 0.8378f));
                p2.addOrReplaceChild("gibao_costas_r11", CubeListBuilder.create().texOffs(20, 80).addBox(-0.5f, -9.5f, 0.7f, 1, 5, 1, new CubeDeformation(-0.3f, -0.1f, -0.3f)), PartPose.offsetAndRotation(0, 6, 5, 0, 0, 0.8378f));
                p2.addOrReplaceChild("gibao_costas_r12", CubeListBuilder.create().texOffs(92, 86).addBox(-1, -9.6f, 0.7f, 2, 2, 1, new CubeDeformation(-0.35f, 0, -0.38f)), PartPose.offsetAndRotation(0, 6, 5, 0, 0, 0.8378f));
                PartDefinition p3 = right_arm.addOrReplaceChild("gibao_braco_d", CubeListBuilder.create()
                        .texOffs(68, 0).addBox(-3.52f, -2.425f, -2.5f, 5, 11, 5, new CubeDeformation(-0.22f, -0.175f, -0.2f))
                        .texOffs(24, 55).addBox(-4.2f, -3.35f, -3, 6, 3, 6, new CubeDeformation(-0.3f, -0.25f, -0.1f))
                        .texOffs(44, 33).addBox(-3.62f, 3.9f, -3, 5, 5, 6, new CubeDeformation(0, -0.1f, -0.4f))
                        .texOffs(48, 65).addBox(-4.14f, 6.95f, -3, 6, 1, 6, new CubeDeformation(-0.36f, -0.15f, -0.25f))
                        .texOffs(72, 65).addBox(-4.14f, 4.95f, -3, 6, 1, 6, new CubeDeformation(-0.36f, -0.15f, -0.25f)), PartPose.offset(0, 0, 0));
                p3.addOrReplaceChild("gibao_braco_d_r0", CubeListBuilder.create().texOffs(30, 33).addBox(-0.575f, -0.3f, -3, 1, 5, 6, new CubeDeformation(-0.225f, -0.3f, -0.3f)), PartPose.offsetAndRotation(-3.5f, -2, 0, 0, 0, 0.2793f));
                p3.addOrReplaceChild("gibao_braco_d_r1", CubeListBuilder.create().texOffs(0, 55).addBox(-0.575f, -0.3f, -2.5f, 1, 5, 5, new CubeDeformation(-0.225f, -0.3f, -0.15f)), PartPose.offsetAndRotation(-3.5f, 0.3f, 0, 0, 0, 0.2793f));
                p3.addOrReplaceChild("gibao_braco_d_r2", CubeListBuilder.create().texOffs(48, 55).addBox(-0.575f, -0.3f, -2, 1, 5, 4, new CubeDeformation(-0.225f, -0.3f, 0)), PartPose.offsetAndRotation(-3.5f, 2.6f, 0, 0, 0, 0.2793f));
                PartDefinition p4 = left_arm.addOrReplaceChild("gibao_braco_e", CubeListBuilder.create()
                        .texOffs(88, 0).addBox(-1.48f, -2.425f, -2.5f, 5, 11, 5, new CubeDeformation(-0.22f, -0.175f, -0.2f))
                        .texOffs(66, 33).addBox(-1.5f, -4.1f, -3.5f, 6, 4, 7, new CubeDeformation(-0.1f, -0.2f, -0.4f))
                        .texOffs(96, 65).addBox(3.85f, -3.15f, -2, 4, 3, 4, new CubeDeformation(-0.45f, -0.45f, -0.1f))
                        .texOffs(98, 86).addBox(1.55f, -3.3f, -3.675f, 2, 2, 1, new CubeDeformation(-0.15f, -0.3f, -0.375f))
                        .texOffs(104, 86).addBox(1.55f, -3.3f, 2.675f, 2, 2, 1, new CubeDeformation(-0.15f, -0.3f, -0.375f))
                        .texOffs(102, 55).addBox(-1.425f, -0.2f, -3, 5, 2, 6, new CubeDeformation(-0.025f, -0.4f, -0.45f))
                        .texOffs(92, 33).addBox(-1.38f, 3.9f, -3, 5, 5, 6, new CubeDeformation(0, -0.1f, -0.4f))
                        .texOffs(0, 73).addBox(-1.86f, 6.95f, -3, 6, 1, 6, new CubeDeformation(-0.36f, -0.15f, -0.25f))
                        .texOffs(24, 73).addBox(-1.86f, 4.95f, -3, 6, 1, 6, new CubeDeformation(-0.36f, -0.15f, -0.25f)), PartPose.offset(0, 0, 0));
                p4.addOrReplaceChild("gibao_braco_e_r0", CubeListBuilder.create().texOffs(90, 80).addBox(-0.5f, -3.75f, -0.5f, 1, 4, 1, new CubeDeformation(0, -0.15f, 0)), PartPose.offsetAndRotation(6.4f, -1.4f, -2.3f, 0, 0, 0.2793f));
                p4.addOrReplaceChild("gibao_braco_e_r1", CubeListBuilder.create().texOffs(94, 80).addBox(-0.5f, -3.75f, -0.5f, 1, 4, 1, new CubeDeformation(0, -0.15f, 0)), PartPose.offsetAndRotation(6.4f, -1.4f, 2.3f, 0, 0, 0.2793f));
            }
            case "calca" -> {
                body.addOrReplaceChild("calca_cinto", CubeListBuilder.create()
                        .texOffs(70, 55).addBox(-5, 10.6f, -3, 10, 2, 6, new CubeDeformation(-0.4f, -0.2f, -0.4f))
                        .texOffs(72, 86).addBox(-1.5f, 10.6f, -3.275f, 3, 2, 1, new CubeDeformation(-0.4f, 0, -0.275f))
                        .texOffs(30, 86).addBox(-4.4f, 11.6f, -3.5f, 2, 3, 1, new CubeDeformation(0, -0.2f, 0))
                        .texOffs(36, 86).addBox(2.4f, 11.6f, -3.5f, 2, 3, 1, new CubeDeformation(0, -0.2f, 0)), PartPose.offset(0, 0, 0));
                PartDefinition p2 = right_leg.addOrReplaceChild("calca_perna_d", CubeListBuilder.create()
                        .texOffs(108, 0).addBox(-2.69f, -0.1f, -2.5f, 5, 10, 5, new CubeDeformation(-0.31f, -0.1f, -0.188f))
                        .texOffs(48, 73).addBox(-4.15f, 4.2f, -1.2f, 2, 5, 2, new CubeDeformation(-0.35f, -0.4f, -0.2f))
                        .texOffs(42, 86).addBox(-3.9f, 1.8f, -0.7f, 1, 3, 1, new CubeDeformation(0, -0.2f, 0))
                        .texOffs(46, 86).addBox(-1.75f, 3.6f, -3.075f, 3, 3, 1, new CubeDeformation(-0.05f, -0.2f, -0.113f)), PartPose.offset(0, 0, 0));
                p2.addOrReplaceChild("calca_perna_d_r0", CubeListBuilder.create().texOffs(80, 18).addBox(-0.625f, -0.4f, -3, 1, 6, 6, new CubeDeformation(-0.075f, -0.4f, -0.288f)), PartPose.offsetAndRotation(-2.3f, 0.4f, 0, 0, 0, 0.1222f));
                p2.addOrReplaceChild("calca_perna_d_r1", CubeListBuilder.create().texOffs(56, 73).addBox(-2, -0.1f, -0.35f, 4, 6, 1, new CubeDeformation(-0.1f, -0.1f, -0.188f)), PartPose.offsetAndRotation(-0.1f, 0.4f, 2.4f, 0.1047f, 0, 0));
                PartDefinition p3 = left_leg.addOrReplaceChild("calca_perna_e", CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-2.31f, -0.1f, -2.5f, 5, 10, 5, new CubeDeformation(-0.31f, -0.1f, -0.2f))
                        .texOffs(54, 86).addBox(-1.25f, 3.6f, -3.075f, 3, 3, 1, new CubeDeformation(-0.05f, -0.2f, -0.125f)), PartPose.offset(0, 0, 0));
                p3.addOrReplaceChild("calca_perna_e_r0", CubeListBuilder.create().texOffs(94, 18).addBox(-0.375f, -0.4f, -3, 1, 6, 6, new CubeDeformation(-0.075f, -0.4f, -0.3f)), PartPose.offsetAndRotation(2.3f, 0.4f, 0, 0, 0, -0.1222f));
                p3.addOrReplaceChild("calca_perna_e_r1", CubeListBuilder.create().texOffs(66, 73).addBox(-2, -0.1f, -0.35f, 4, 6, 1, new CubeDeformation(-0.1f, -0.1f, -0.2f)), PartPose.offsetAndRotation(0.1f, 0.4f, 2.4f, 0.1047f, 0, 0));
            }
            case "bota" -> {
                right_leg.addOrReplaceChild("bota_pe_d", CubeListBuilder.create()
                        .texOffs(0, 44).addBox(-2.73f, 6.515f, -2.5f, 5, 6, 5, new CubeDeformation(-0.21f, -0.485f, -0.038f))
                        .texOffs(110, 86).addBox(-2.2f, 9.99f, -3.3f, 4, 2, 1, new CubeDeformation(0, -0.01f, -0.088f))
                        .texOffs(0, 65).addBox(-3.415f, 5.9f, -3, 6, 2, 6, new CubeDeformation(-0.465f, -0.1f, -0.138f))
                        .texOffs(52, 90).addBox(0.6f, 11.03f, -4.025f, 1, 1, 1, new CubeDeformation(-0.15f, -0.07f, -0.063f))
                        .texOffs(56, 90).addBox(-0.65f, 11.03f, -4.025f, 1, 1, 1, new CubeDeformation(-0.15f, -0.07f, -0.063f))
                        .texOffs(60, 90).addBox(-1.9f, 11.03f, -4.025f, 1, 1, 1, new CubeDeformation(-0.15f, -0.07f, -0.063f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("bota_pe_e", CubeListBuilder.create()
                        .texOffs(20, 44).addBox(-2.27f, 6.515f, -2.5f, 5, 6, 5, new CubeDeformation(-0.21f, -0.485f, -0.05f))
                        .texOffs(0, 90).addBox(-1.8f, 9.99f, -3.3f, 4, 2, 1, new CubeDeformation(0, -0.01f, -0.1f))
                        .texOffs(24, 65).addBox(-2.585f, 5.9f, -3, 6, 2, 6, new CubeDeformation(-0.465f, -0.1f, -0.15f))
                        .texOffs(64, 90).addBox(-1.6f, 11.03f, -4.025f, 1, 1, 1, new CubeDeformation(-0.15f, -0.07f, -0.075f))
                        .texOffs(68, 90).addBox(-0.35f, 11.03f, -4.025f, 1, 1, 1, new CubeDeformation(-0.15f, -0.07f, -0.075f))
                        .texOffs(72, 90).addBox(0.9f, 11.03f, -4.025f, 1, 1, 1, new CubeDeformation(-0.15f, -0.07f, -0.075f)), PartPose.offset(0, 0, 0));
            }
            default -> throw new IllegalArgumentException(peca);
        }
        return LayerDefinition.create(malha, 128, 128);
    }
}
