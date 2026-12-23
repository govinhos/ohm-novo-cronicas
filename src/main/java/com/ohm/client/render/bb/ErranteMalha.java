package com.ohm.client.render.bb;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/errante_constelacao.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class ErranteMalha {
    private ErranteMalha() {}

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
                        .texOffs(84, 18).addBox(-5, -9.65f, -4.95f, 10, 2, 10, new CubeDeformation(-0.2f, -0.25f, -0.2f))
                        .texOffs(14, 33).addBox(-5, -8.3f, 3.475f, 10, 9, 2, new CubeDeformation(-0.3f, -0.3f, -0.425f))
                        .texOffs(0, 0).addBox(-4.985f, -8.525f, -4.4f, 1, 9, 9, new CubeDeformation(-0.065f, -0.475f, 0))
                        .texOffs(20, 0).addBox(3.985f, -8.525f, -4.4f, 1, 9, 9, new CubeDeformation(-0.065f, -0.475f, 0))
                        .texOffs(54, 70).addBox(-5, -8.3f, -5.575f, 10, 2, 2, new CubeDeformation(-0.14f, -0.1f, -0.475f))
                        .texOffs(102, 45).addBox(-5.37f, -6.8f, -5.01f, 2, 7, 1, new CubeDeformation(-0.33f, -0.3f, 0.01f))
                        .texOffs(108, 45).addBox(3.37f, -6.8f, -5.01f, 2, 7, 1, new CubeDeformation(-0.33f, -0.3f, 0.01f))
                        .texOffs(0, 45).addBox(-3.5f, -10.35f, -4.4f, 7, 1, 9, new CubeDeformation(-0.1f, -0.05f, -0.4f))
                        .texOffs(78, 70).addBox(-1.5f, -9.6f, -5.775f, 3, 3, 1, new CubeDeformation(-0.4f, -0.4f, -0.175f))
                        .texOffs(102, 70).addBox(-1, -9.1f, -6.225f, 2, 2, 1, new CubeDeformation(-0.45f, -0.4f, -0.275f))
                        .texOffs(0, 70).addBox(-5.5f, -6.4f, -1.75f, 1, 4, 1, new CubeDeformation(-0.35f, 0, -0.15f))
                        .texOffs(4, 70).addBox(4.5f, -6.4f, -1.75f, 1, 4, 1, new CubeDeformation(-0.35f, 0, -0.15f))
                        .texOffs(8, 70).addBox(-1, -6.5f, 4.45f, 2, 2, 3, new CubeDeformation(-0.4f, -0.4f, -0.45f))
                        .texOffs(108, 70).addBox(-2.5f, -14.9f, 6.4f, 5, 2, 1, new CubeDeformation(-0.15f, -0.4f, -0.1f))
                        .texOffs(80, 63).addBox(-1, -17.9f, 5.9f, 2, 4, 2, new CubeDeformation(-0.25f, -0.3f, -0.3f)), PartPose.offset(0, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r0", CubeListBuilder.create().texOffs(108, 63).addBox(-3.5f, -1.65f, -0.5f, 7, 3, 2, new CubeDeformation(-0.3f, -0.25f, -0.1f)), PartPose.offsetAndRotation(0, -8.5f, 5, 0.2793f, 0, 0));
                p1.addOrReplaceChild("capuz_cabeca_r1", CubeListBuilder.create().texOffs(100, 78).addBox(-8.35f, -0.5f, -0.55f, 8, 1, 1, new CubeDeformation(-0.15f, -0.2f, -0.25f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, 0.2443f));
                p1.addOrReplaceChild("capuz_cabeca_r2", CubeListBuilder.create().texOffs(0, 81).addBox(0.35f, -0.5f, -0.55f, 8, 1, 1, new CubeDeformation(-0.15f, -0.2f, -0.25f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -0.2443f));
                p1.addOrReplaceChild("capuz_cabeca_r3", CubeListBuilder.create().texOffs(0, 75).addBox(-2.5f, -9.4f, -0.5f, 5, 2, 1, new CubeDeformation(-0.15f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -0.5236f));
                p1.addOrReplaceChild("capuz_cabeca_r4", CubeListBuilder.create().texOffs(12, 75).addBox(-1.5f, -8.9f, -1, 3, 1, 2, new CubeDeformation(-0.2f, -0.2f, -0.35f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -0.5236f));
                p1.addOrReplaceChild("capuz_cabeca_r5", CubeListBuilder.create().texOffs(22, 75).addBox(-2.5f, -9.4f, -0.5f, 5, 2, 1, new CubeDeformation(-0.15f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -1.0472f));
                p1.addOrReplaceChild("capuz_cabeca_r6", CubeListBuilder.create().texOffs(34, 75).addBox(-2.5f, -9.4f, -0.5f, 5, 2, 1, new CubeDeformation(-0.15f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -1.5708f));
                p1.addOrReplaceChild("capuz_cabeca_r7", CubeListBuilder.create().texOffs(18, 70).addBox(-1, -11.4f, -1, 2, 3, 2, new CubeDeformation(-0.25f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -1.5708f));
                p1.addOrReplaceChild("capuz_cabeca_r8", CubeListBuilder.create().texOffs(46, 75).addBox(-2.5f, -9.4f, -0.5f, 5, 2, 1, new CubeDeformation(-0.15f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -2.0944f));
                p1.addOrReplaceChild("capuz_cabeca_r9", CubeListBuilder.create().texOffs(58, 75).addBox(-1.5f, -8.9f, -1, 3, 1, 2, new CubeDeformation(-0.2f, -0.2f, -0.35f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -2.0944f));
                p1.addOrReplaceChild("capuz_cabeca_r10", CubeListBuilder.create().texOffs(68, 75).addBox(-2.5f, -9.4f, -0.5f, 5, 2, 1, new CubeDeformation(-0.15f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -2.618f));
                p1.addOrReplaceChild("capuz_cabeca_r11", CubeListBuilder.create().texOffs(80, 75).addBox(-2.5f, -9.4f, -0.5f, 5, 2, 1, new CubeDeformation(-0.15f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -3.1416f));
                p1.addOrReplaceChild("capuz_cabeca_r12", CubeListBuilder.create().texOffs(26, 70).addBox(-1, -11.4f, -1, 2, 3, 2, new CubeDeformation(-0.25f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -3.1416f));
                p1.addOrReplaceChild("capuz_cabeca_r13", CubeListBuilder.create().texOffs(92, 75).addBox(-2.5f, -9.4f, -0.5f, 5, 2, 1, new CubeDeformation(-0.15f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -3.6652f));
                p1.addOrReplaceChild("capuz_cabeca_r14", CubeListBuilder.create().texOffs(104, 75).addBox(-1.5f, -8.9f, -1, 3, 1, 2, new CubeDeformation(-0.2f, -0.2f, -0.35f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -3.6652f));
                p1.addOrReplaceChild("capuz_cabeca_r15", CubeListBuilder.create().texOffs(114, 75).addBox(-2.5f, -9.4f, -0.5f, 5, 2, 1, new CubeDeformation(-0.15f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -4.1888f));
                p1.addOrReplaceChild("capuz_cabeca_r16", CubeListBuilder.create().texOffs(0, 78).addBox(-2.5f, -9.4f, -0.5f, 5, 2, 1, new CubeDeformation(-0.15f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -4.7124f));
                p1.addOrReplaceChild("capuz_cabeca_r17", CubeListBuilder.create().texOffs(34, 70).addBox(-1, -11.4f, -1, 2, 3, 2, new CubeDeformation(-0.25f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -4.7124f));
                p1.addOrReplaceChild("capuz_cabeca_r18", CubeListBuilder.create().texOffs(12, 78).addBox(-2.5f, -9.4f, -0.5f, 5, 2, 1, new CubeDeformation(-0.15f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -5.236f));
                p1.addOrReplaceChild("capuz_cabeca_r19", CubeListBuilder.create().texOffs(24, 78).addBox(-1.5f, -8.9f, -1, 3, 1, 2, new CubeDeformation(-0.2f, -0.2f, -0.35f)), PartPose.offsetAndRotation(0, -5.5f, 6.9f, 0, 0, -5.236f));
            }
            case "gibao" -> {
                PartDefinition p1 = body.addOrReplaceChild("gibao_corpo", CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-4.5f, -0.55f, -2.5f, 9, 13, 5, new CubeDeformation(-0.14f, -0.45f, -0.14f))
                        .texOffs(0, 33).addBox(-3, 0.25f, -3.1f, 6, 11, 1, new CubeDeformation(-0.3f, -0.35f, -0.2f))
                        .texOffs(68, 45).addBox(-5, -0.65f, -3.5f, 10, 2, 7, new CubeDeformation(-0.25f, -0.05f, -0.4f)), PartPose.offset(0, 0, 0));
                p1.addOrReplaceChild("gibao_corpo_r0", CubeListBuilder.create().texOffs(34, 78).addBox(-1, -1, -0.5f, 2, 2, 1, new CubeDeformation(0, 0, -0.2f)), PartPose.offsetAndRotation(0, 1.3f, -3.3f, 0, 0, 0.7854f));
                PartDefinition p2 = body.addOrReplaceChild("gibao_costas", CubeListBuilder.create()
                        .texOffs(64, 18).addBox(-2.45f, 0.65f, 2.325f, 7, 12, 1, new CubeDeformation(-0.05f, -0.35f, -0.175f))
                        .texOffs(80, 18).addBox(-3.05f, 0.6f, 2.325f, 1, 12, 1, new CubeDeformation(-0.15f, -0.35f, -0.125f)), PartPose.offset(0, 0, 0));
                p2.addOrReplaceChild("gibao_costas_r0", CubeListBuilder.create().texOffs(18, 81).addBox(-0.5f, -0.5f, -0.5f, 1, 1, 1, new CubeDeformation(0, 0, -0.3f)), PartPose.offsetAndRotation(2.7f, 2.9f, 3.2f, 0, 0, 0.7854f));
                p2.addOrReplaceChild("gibao_costas_r1", CubeListBuilder.create().texOffs(22, 81).addBox(-0.5f, -0.5f, -0.5f, 1, 1, 1, new CubeDeformation(0, 0, -0.3f)), PartPose.offsetAndRotation(-0.1f, 4.7f, 3.2f, 0, 0, 0.7854f));
                p2.addOrReplaceChild("gibao_costas_r2", CubeListBuilder.create().texOffs(26, 81).addBox(-0.5f, -0.5f, -0.5f, 1, 1, 1, new CubeDeformation(0, 0, -0.3f)), PartPose.offsetAndRotation(1.7f, 7.3f, 3.2f, 0, 0, 0.7854f));
                p2.addOrReplaceChild("gibao_costas_r3", CubeListBuilder.create().texOffs(30, 81).addBox(-0.5f, -0.5f, -0.5f, 1, 1, 1, new CubeDeformation(0, 0, -0.3f)), PartPose.offsetAndRotation(-1.3f, 9.3f, 3.2f, 0, 0, 0.7854f));
                PartDefinition p3 = right_arm.addOrReplaceChild("gibao_braco_d", CubeListBuilder.create()
                        .texOffs(82, 0).addBox(-3.52f, -2.425f, -2.5f, 5, 11, 5, new CubeDeformation(-0.22f, -0.175f, -0.2f))
                        .texOffs(40, 55).addBox(-4.225f, -3, -3, 6, 2, 6, new CubeDeformation(-0.275f, 0, -0.15f))
                        .texOffs(0, 63).addBox(-4.3f, -1.2f, -3, 6, 1, 6, new CubeDeformation(-0.1f, -0.1f, 0))
                        .texOffs(38, 33).addBox(-3.61f, 3.95f, -3, 5, 5, 6, new CubeDeformation(0.01f, -0.05f, -0.38f))
                        .texOffs(42, 70).addBox(-4.15f, 4.4f, -0.5f, 1, 4, 1, new CubeDeformation(-0.35f, -0.4f, 0)), PartPose.offset(0, 0, 0));
                p3.addOrReplaceChild("gibao_braco_d_r0", CubeListBuilder.create().texOffs(24, 63).addBox(-3.5f, -1.4f, -2.5f, 4, 2, 5, new CubeDeformation(-0.3f, -0.4f, -0.3f)), PartPose.offsetAndRotation(-1.6f, -3, 0, 0, 0, 0.3491f));
                p3.addOrReplaceChild("gibao_braco_d_r1", CubeListBuilder.create().texOffs(86, 70).addBox(-1, -1, -1, 2, 2, 2, new CubeDeformation(-0.25f, -0.25f, -0.25f)), PartPose.offsetAndRotation(-2.95f, -6.35f, 0, -0.7854f, 0, 0.7854f));
                p3.addOrReplaceChild("gibao_braco_d_r2", CubeListBuilder.create().texOffs(34, 81).addBox(-0.5f, -0.5f, -0.5f, 1, 1, 1, new CubeDeformation(-0.1f, -0.1f, -0.1f)), PartPose.offsetAndRotation(-5, -4.6f, -1.5f, -0.7854f, 0, 0.7854f));
                PartDefinition p4 = left_arm.addOrReplaceChild("gibao_braco_e", CubeListBuilder.create()
                        .texOffs(102, 0).addBox(-1.48f, -2.425f, -2.5f, 5, 11, 5, new CubeDeformation(-0.22f, -0.175f, -0.2f))
                        .texOffs(64, 55).addBox(-1.775f, -3, -3, 6, 2, 6, new CubeDeformation(-0.275f, 0, -0.15f))
                        .texOffs(42, 63).addBox(-1.7f, -1.2f, -3, 6, 1, 6, new CubeDeformation(-0.1f, -0.1f, 0))
                        .texOffs(68, 0).addBox(3.15f, -1.4f, -2.975f, 1, 11, 6, new CubeDeformation(-0.1f, -0.2f, -0.075f))
                        .texOffs(32, 45).addBox(-0.75f, -1.3f, -3.25f, 5, 9, 1, new CubeDeformation(-0.25f, -0.3f, -0.2f))
                        .texOffs(66, 63).addBox(3.2f, 9.25f, -2.975f, 1, 1, 6, new CubeDeformation(0, -0.05f, -0.025f)), PartPose.offset(0, 0, 0));
                p4.addOrReplaceChild("gibao_braco_e_r0", CubeListBuilder.create().texOffs(94, 70).addBox(-1, -1, -1, 2, 2, 2, new CubeDeformation(-0.25f, -0.25f, -0.25f)), PartPose.offsetAndRotation(2.95f, -6.35f, 0, -0.7854f, 0, -0.7854f));
                p4.addOrReplaceChild("gibao_braco_e_r1", CubeListBuilder.create().texOffs(38, 81).addBox(-0.5f, -0.5f, -0.5f, 1, 1, 1, new CubeDeformation(-0.1f, -0.1f, -0.1f)), PartPose.offsetAndRotation(5, -4.6f, -1.5f, -0.7854f, 0, -0.7854f));
            }
            case "calca" -> {
                body.addOrReplaceChild("calca_cinto", CubeListBuilder.create()
                        .texOffs(0, 55).addBox(-5, 10.6f, -3, 10, 2, 6, new CubeDeformation(-0.4f, -0.2f, -0.4f))
                        .texOffs(40, 78).addBox(-1.5f, 10.6f, -3.275f, 3, 2, 1, new CubeDeformation(-0.4f, 0, -0.275f))
                        .texOffs(32, 55).addBox(-1.5f, 12.25f, -3.625f, 3, 7, 1, new CubeDeformation(-0.4f, -0.05f, -0.275f))
                        .texOffs(48, 78).addBox(-4.4f, 10.6f, -3.275f, 2, 2, 1, new CubeDeformation(-0.4f, -0.2f, -0.275f))
                        .texOffs(54, 78).addBox(2.4f, 10.6f, -3.275f, 2, 2, 1, new CubeDeformation(-0.4f, -0.2f, -0.275f)), PartPose.offset(0, 0, 0));
                right_leg.addOrReplaceChild("calca_perna_d", CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-2.69f, -0.1f, -2.5f, 5, 10, 5, new CubeDeformation(-0.31f, -0.1f, -0.188f))
                        .texOffs(88, 55).addBox(-2.65f, 0, -3, 4, 7, 1, new CubeDeformation(-0.05f, -0.2f, -0.238f))
                        .texOffs(42, 81).addBox(-3.15f, 6.65f, -3.025f, 5, 1, 1, new CubeDeformation(-0.45f, -0.05f, -0.163f))
                        .texOffs(40, 18).addBox(-3.025f, -0.2f, -2.3f, 1, 9, 5, new CubeDeformation(-0.225f, -0.4f, -0.088f))
                        .texOffs(44, 45).addBox(-2.85f, 0.025f, 2.125f, 5, 9, 1, new CubeDeformation(-0.25f, -0.225f, -0.213f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("calca_perna_e", CubeListBuilder.create()
                        .texOffs(20, 18).addBox(-2.31f, -0.1f, -2.5f, 5, 10, 5, new CubeDeformation(-0.31f, -0.1f, -0.2f))
                        .texOffs(98, 55).addBox(-1.35f, 0, -3, 4, 7, 1, new CubeDeformation(-0.05f, -0.2f, -0.25f))
                        .texOffs(54, 81).addBox(-1.85f, 6.65f, -3.025f, 5, 1, 1, new CubeDeformation(-0.45f, -0.05f, -0.175f))
                        .texOffs(52, 18).addBox(2.025f, -0.2f, -2.3f, 1, 9, 5, new CubeDeformation(-0.225f, -0.4f, -0.1f))
                        .texOffs(56, 45).addBox(-2.15f, 0.025f, 2.125f, 5, 9, 1, new CubeDeformation(-0.25f, -0.225f, -0.225f)), PartPose.offset(0, 0, 0));
            }
            case "bota" -> {
                right_leg.addOrReplaceChild("bota_pe_d", CubeListBuilder.create()
                        .texOffs(60, 33).addBox(-2.73f, 6.515f, -2.5f, 5, 6, 5, new CubeDeformation(-0.21f, -0.485f, -0.038f))
                        .texOffs(60, 78).addBox(-2.2f, 9.99f, -3.3f, 4, 2, 1, new CubeDeformation(0, -0.01f, -0.088f))
                        .texOffs(88, 63).addBox(-2.2f, 5.5f, -3.15f, 4, 5, 1, new CubeDeformation(-0.3f, -0.3f, -0.188f))
                        .texOffs(46, 70).addBox(-0.7f, 6, -3.525f, 1, 4, 1, new CubeDeformation(-0.2f, -0.4f, -0.363f))
                        .texOffs(70, 78).addBox(-2.2f, 10.275f, -3.85f, 4, 2, 1, new CubeDeformation(-0.2f, -0.325f, -0.238f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("bota_pe_e", CubeListBuilder.create()
                        .texOffs(80, 33).addBox(-2.27f, 6.515f, -2.5f, 5, 6, 5, new CubeDeformation(-0.21f, -0.485f, -0.05f))
                        .texOffs(80, 78).addBox(-1.8f, 9.99f, -3.3f, 4, 2, 1, new CubeDeformation(0, -0.01f, -0.1f))
                        .texOffs(98, 63).addBox(-1.8f, 5.5f, -3.15f, 4, 5, 1, new CubeDeformation(-0.3f, -0.3f, -0.2f))
                        .texOffs(50, 70).addBox(-0.3f, 6, -3.525f, 1, 4, 1, new CubeDeformation(-0.2f, -0.4f, -0.375f))
                        .texOffs(90, 78).addBox(-1.8f, 10.275f, -3.85f, 4, 2, 1, new CubeDeformation(-0.2f, -0.325f, -0.25f)), PartPose.offset(0, 0, 0));
            }
            default -> throw new IllegalArgumentException(peca);
        }
        return LayerDefinition.create(malha, 128, 128);
    }
}
