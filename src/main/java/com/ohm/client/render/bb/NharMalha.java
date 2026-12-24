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

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/nhar_formas.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class NharMalha {
    private NharMalha() {}

    public static LayerDefinition create() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        raiz.addOrReplaceChild("raiz", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        PartDefinition p2 = raiz.addOrReplaceChild("membros", CubeListBuilder.create()
                .texOffs(52, 114).addBox(-1.5f, 1, 2.6f, 3, 2, 2, new CubeDeformation(0, 0, -0.1f))
                .texOffs(62, 114).addBox(-1.5f, 3.6f, 2.6f, 3, 2, 2, new CubeDeformation(0, 0, -0.1f))
                .texOffs(72, 114).addBox(-1.5f, 6.2f, 2.6f, 3, 2, 2, new CubeDeformation(0, 0, -0.1f))
                .texOffs(82, 114).addBox(-1.5f, 8.8f, 2.6f, 3, 2, 2, new CubeDeformation(0, 0, -0.1f)), PartPose.offset(0, 0, 0));
        p2.addOrReplaceChild("membros_r0", CubeListBuilder.create().texOffs(36, 135).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.05f, -0.0513f, -0.05f)), PartPose.offsetAndRotation(0, 1.7f, 5.1f, -1.2491f, 0, 0));
        p2.addOrReplaceChild("membros_r1", CubeListBuilder.create().texOffs(40, 135).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.05f, -0.0513f, -0.05f)), PartPose.offsetAndRotation(0, 4.3f, 5.1f, -1.2491f, 0, 0));
        p2.addOrReplaceChild("membros_r2", CubeListBuilder.create().texOffs(44, 135).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.05f, -0.0513f, -0.05f)), PartPose.offsetAndRotation(0, 6.9f, 5.1f, -1.2491f, 0, 0));
        p2.addOrReplaceChild("membros_r3", CubeListBuilder.create().texOffs(48, 135).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.05f, -0.0513f, -0.05f)), PartPose.offsetAndRotation(0, 9.5f, 5.1f, -1.2491f, 0, 0));
        PartDefinition p3 = p2.addOrReplaceChild("mb_ombro_d", CubeListBuilder.create()
                .texOffs(90, 83).addBox(-1.7f, -1.5f, -1.5f, 3, 3, 3, new CubeDeformation(0, 0, 0)), PartPose.offset(-2.4f, 2.4f, 4));
        p3.addOrReplaceChild("mb_ombro_d_r0", CubeListBuilder.create().texOffs(92, 0).addBox(-1, -5, -1, 2, 10, 2, new CubeDeformation(-0.05f, -0.283f, -0.05f)), PartPose.offsetAndRotation(-4, -2.5f, 0, 0, 0, -1.0121f));
        p3.addOrReplaceChild("mb_ombro_d_r1", CubeListBuilder.create().texOffs(56, 20).addBox(-0.5f, -4.5f, -0.5f, 1, 9, 1, new CubeDeformation(-0.05f, -0.228f, -0.05f)), PartPose.offsetAndRotation(-3.6f, -1.1f, 0, 0, 0, -1.0023f));
        PartDefinition p4 = p3.addOrReplaceChild("mb_ante_d", CubeListBuilder.create()
                .texOffs(54, 60).addBox(-2, -2, -2, 4, 4, 4, new CubeDeformation(-0.45f, -0.45f, -0.45f)), PartPose.offset(-8, -5, 0));
        p4.addOrReplaceChild("mb_ante_d_r0", CubeListBuilder.create().texOffs(0, 69).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.45f, -0.374f, -0.45f)), PartPose.offsetAndRotation(0, -1.6f, 1.6f, -0.8519f, 0, 0));
        p4.addOrReplaceChild("mb_ante_d_r1", CubeListBuilder.create().texOffs(48, 0).addBox(-1, -6, -1, 2, 12, 2, new CubeDeformation(-0.3f, -0.3061f, -0.3f)), PartPose.offsetAndRotation(0.4f, 3.1f, -4.9f, 2.1052f, 0, 0));
        p4.addOrReplaceChild("mb_ante_d_r2", CubeListBuilder.create().texOffs(88, 0).addBox(-0.5f, -5.5f, -0.5f, 1, 11, 1, new CubeDeformation(0, -0.2f, 0)), PartPose.offsetAndRotation(-1.1f, 3.8f, -5.1f, 2.1274f, 0, 0));
        p4.addOrReplaceChild("mb_ante_d_r3", CubeListBuilder.create().texOffs(48, 20).addBox(-0.5f, -5, -0.5f, 1, 10, 1, new CubeDeformation(-0.15f, -0.3675f, -0.15f)), PartPose.offsetAndRotation(-0.3f, 4.3f, -5.5f, 2.1408f, 0, 0));
        PartDefinition p5 = p4.addOrReplaceChild("mb_garra_d", CubeListBuilder.create()
                .texOffs(78, 83).addBox(-1.7f, -1.3f, -1.9f, 3, 3, 3, new CubeDeformation(-0.15f, -0.15f, -0.15f)), PartPose.offset(0, 6.2f, -10));
        p5.addOrReplaceChild("mb_garra_d_r0", CubeListBuilder.create().texOffs(92, 114).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.025f, -0.0295f, -0.025f)), PartPose.offsetAndRotation(1.1f, 0.55f, -2.2f, 1.8818f, 0, 0));
        p5.addOrReplaceChild("mb_garra_d_r1", CubeListBuilder.create().texOffs(24, 108).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.15f, -0.2795f, -0.15f)), PartPose.offsetAndRotation(1.1f, 2.3f, -4.4f, 2.5213f, 0, 0));
        p5.addOrReplaceChild("mb_garra_d_r2", CubeListBuilder.create().texOffs(96, 114).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.025f, 0.0042f, -0.025f)), PartPose.offsetAndRotation(-0.2f, 0.65f, -2.2f, 1.9452f, 0, 0));
        p5.addOrReplaceChild("mb_garra_d_r3", CubeListBuilder.create().texOffs(28, 108).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.15f, -0.1972f, -0.15f)), PartPose.offsetAndRotation(-0.2f, 2.6f, -4.4f, 2.5536f, 0, 0));
        p5.addOrReplaceChild("mb_garra_d_r4", CubeListBuilder.create().texOffs(100, 114).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.025f, -0.0295f, -0.025f)), PartPose.offsetAndRotation(-1.5f, 0.55f, -2.2f, 1.8818f, 0, 0));
        p5.addOrReplaceChild("mb_garra_d_r5", CubeListBuilder.create().texOffs(32, 108).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.15f, -0.2795f, -0.15f)), PartPose.offsetAndRotation(-1.5f, 2.3f, -4.4f, 2.5213f, 0, 0));
        p5.addOrReplaceChild("mb_garra_d_r6", CubeListBuilder.create().texOffs(36, 108).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.1f, -0.4189f, -0.1f)), PartPose.offsetAndRotation(1.5f, 1.9f, -0.9f, 2.536f, 0, 0));
        PartDefinition p6 = p2.addOrReplaceChild("mb_ombro_e", CubeListBuilder.create()
                .texOffs(114, 83).addBox(-1.3f, -1.5f, -1.5f, 3, 3, 3, new CubeDeformation(0, 0, 0)), PartPose.offset(2.4f, 2.4f, 4));
        p6.addOrReplaceChild("mb_ombro_e_r0", CubeListBuilder.create().texOffs(104, 0).addBox(-1, -5, -1, 2, 10, 2, new CubeDeformation(-0.05f, -0.283f, -0.05f)), PartPose.offsetAndRotation(4, -2.5f, 0, 0, 0, 1.0121f));
        p6.addOrReplaceChild("mb_ombro_e_r1", CubeListBuilder.create().texOffs(60, 20).addBox(-0.5f, -4.5f, -0.5f, 1, 9, 1, new CubeDeformation(-0.05f, -0.228f, -0.05f)), PartPose.offsetAndRotation(3.6f, -1.1f, 0, 0, 0, 1.0023f));
        PartDefinition p7 = p6.addOrReplaceChild("mb_ante_e", CubeListBuilder.create()
                .texOffs(70, 60).addBox(-2, -2, -2, 4, 4, 4, new CubeDeformation(-0.45f, -0.45f, -0.45f)), PartPose.offset(8, -5, 0));
        p7.addOrReplaceChild("mb_ante_e_r0", CubeListBuilder.create().texOffs(8, 69).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.45f, -0.374f, -0.45f)), PartPose.offsetAndRotation(0, -1.6f, 1.6f, -0.8519f, 0, 0));
        p7.addOrReplaceChild("mb_ante_e_r1", CubeListBuilder.create().texOffs(56, 0).addBox(-1, -6, -1, 2, 12, 2, new CubeDeformation(-0.3f, -0.3061f, -0.3f)), PartPose.offsetAndRotation(-0.4f, 3.1f, -4.9f, 2.1052f, 0, 0));
        p7.addOrReplaceChild("mb_ante_e_r2", CubeListBuilder.create().texOffs(100, 0).addBox(-0.5f, -5.5f, -0.5f, 1, 11, 1, new CubeDeformation(0, -0.2f, 0)), PartPose.offsetAndRotation(1.1f, 3.8f, -5.1f, 2.1274f, 0, 0));
        p7.addOrReplaceChild("mb_ante_e_r3", CubeListBuilder.create().texOffs(52, 20).addBox(-0.5f, -5, -0.5f, 1, 10, 1, new CubeDeformation(-0.15f, -0.3675f, -0.15f)), PartPose.offsetAndRotation(0.3f, 4.3f, -5.5f, 2.1408f, 0, 0));
        PartDefinition p8 = p7.addOrReplaceChild("mb_garra_e", CubeListBuilder.create()
                .texOffs(102, 83).addBox(-1.3f, -1.3f, -1.9f, 3, 3, 3, new CubeDeformation(-0.15f, -0.15f, -0.15f)), PartPose.offset(0, 6.2f, -10));
        p8.addOrReplaceChild("mb_garra_e_r0", CubeListBuilder.create().texOffs(104, 114).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.025f, -0.0295f, -0.025f)), PartPose.offsetAndRotation(-1.1f, 0.55f, -2.2f, 1.8818f, 0, 0));
        p8.addOrReplaceChild("mb_garra_e_r1", CubeListBuilder.create().texOffs(40, 108).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.15f, -0.2795f, -0.15f)), PartPose.offsetAndRotation(-1.1f, 2.3f, -4.4f, 2.5213f, 0, 0));
        p8.addOrReplaceChild("mb_garra_e_r2", CubeListBuilder.create().texOffs(108, 114).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.025f, 0.0042f, -0.025f)), PartPose.offsetAndRotation(0.2f, 0.65f, -2.2f, 1.9452f, 0, 0));
        p8.addOrReplaceChild("mb_garra_e_r3", CubeListBuilder.create().texOffs(44, 108).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.15f, -0.1972f, -0.15f)), PartPose.offsetAndRotation(0.2f, 2.6f, -4.4f, 2.5536f, 0, 0));
        p8.addOrReplaceChild("mb_garra_e_r4", CubeListBuilder.create().texOffs(112, 114).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.025f, -0.0295f, -0.025f)), PartPose.offsetAndRotation(1.5f, 0.55f, -2.2f, 1.8818f, 0, 0));
        p8.addOrReplaceChild("mb_garra_e_r5", CubeListBuilder.create().texOffs(48, 108).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.15f, -0.2795f, -0.15f)), PartPose.offsetAndRotation(1.5f, 2.3f, -4.4f, 2.5213f, 0, 0));
        p8.addOrReplaceChild("mb_garra_e_r6", CubeListBuilder.create().texOffs(52, 108).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.1f, -0.4189f, -0.1f)), PartPose.offsetAndRotation(-1.5f, 1.9f, -0.9f, 2.536f, 0, 0));
        PartDefinition p9 = raiz.addOrReplaceChild("costelas", CubeListBuilder.create()
                .texOffs(116, 114).addBox(-1.5f, 0.9f, 2.525f, 3, 2, 2, new CubeDeformation(-0.25f, -0.1f, -0.225f))
                .texOffs(0, 119).addBox(-1.5f, 3.3f, 2.525f, 3, 2, 2, new CubeDeformation(-0.25f, -0.1f, -0.225f))
                .texOffs(10, 119).addBox(-1.5f, 5.7f, 2.525f, 3, 2, 2, new CubeDeformation(-0.25f, -0.1f, -0.225f))
                .texOffs(20, 119).addBox(-1.5f, 8.1f, 2.525f, 3, 2, 2, new CubeDeformation(-0.25f, -0.1f, -0.225f))
                .texOffs(30, 119).addBox(-1.5f, 10.5f, 2.525f, 3, 2, 2, new CubeDeformation(-0.25f, -0.1f, -0.225f)), PartPose.offset(0, 0, 0));
        PartDefinition p10 = p9.addOrReplaceChild("cost_d", CubeListBuilder.create(), PartPose.offset(-1.2f, 6.5f, 3.5f));
        PartDefinition p11 = p10.addOrReplaceChild("cost0_d", CubeListBuilder.create()
                .texOffs(44, 119).addBox(-6.5f, -0.95f, -1.1f, 7, 2, 2, new CubeDeformation(-0.3f, -0.25f, -0.4f)), PartPose.offset(0, -4.1f, 0));
        PartDefinition p12 = p11.addOrReplaceChild("cost0b_d", CubeListBuilder.create(), PartPose.offset(-5.8f, 0.5f, -0.4f));
        p12.addOrReplaceChild("cost0b_d_r0", CubeListBuilder.create().texOffs(64, 20).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.35f, -0.3159f, -0.35f)), PartPose.offsetAndRotation(0, 0.3f, -3.25f, 1.7069f, 0, 0));
        p12.addOrReplaceChild("cost0b_d_r1", CubeListBuilder.create().texOffs(40, 119).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.2f, -0.423f, -0.2f)), PartPose.offsetAndRotation(-0.05f, 1.5f, -2.1f, 2.7611f, 0, 0));
        PartDefinition p13 = p12.addOrReplaceChild("cost0c_d", CubeListBuilder.create(), PartPose.offset(0.3f, 0.8f, -6.7f));
        p13.addOrReplaceChild("cost0c_d_r0", CubeListBuilder.create().texOffs(0, 90).addBox(-1, -1, -2, 2, 2, 4, new CubeDeformation(-0.475f, -0.475f, -0.0277f)), PartPose.offsetAndRotation(1.6f, 0, -1, 0, 2.1026f, 0));
        p13.addOrReplaceChild("cost0c_d_r1", CubeListBuilder.create().texOffs(52, 135).addBox(-0.5f, -0.5f, -1, 1, 1, 2, new CubeDeformation(-0.15f, -0.15f, -0.0177f)), PartPose.offsetAndRotation(3.95f, 0, -2.05f, 0, 1.8281f, 0));
        PartDefinition p14 = p10.addOrReplaceChild("cost1_d", CubeListBuilder.create()
                .texOffs(66, 119).addBox(-7.35f, -0.95f, -1.1f, 8, 2, 2, new CubeDeformation(-0.45f, -0.25f, -0.4f)), PartPose.offset(0, -1.4f, 0));
        PartDefinition p15 = p14.addOrReplaceChild("cost1b_d", CubeListBuilder.create(), PartPose.offset(-6.5f, 0.5f, -0.4f));
        p15.addOrReplaceChild("cost1b_d_r0", CubeListBuilder.create().texOffs(72, 20).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.35f, -0.3159f, -0.35f)), PartPose.offsetAndRotation(0, 0.3f, -3.25f, 1.7069f, 0, 0));
        p15.addOrReplaceChild("cost1b_d_r1", CubeListBuilder.create().texOffs(62, 119).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.2f, -0.423f, -0.2f)), PartPose.offsetAndRotation(-0.05f, 1.5f, -2.1f, 2.7611f, 0, 0));
        PartDefinition p16 = p15.addOrReplaceChild("cost1c_d", CubeListBuilder.create(), PartPose.offset(0.3f, 0.8f, -6.7f));
        p16.addOrReplaceChild("cost1c_d_r0", CubeListBuilder.create().texOffs(12, 90).addBox(-1, -1, -2, 2, 2, 4, new CubeDeformation(-0.475f, -0.475f, -0.0277f)), PartPose.offsetAndRotation(1.6f, 0, -1, 0, 2.1026f, 0));
        p16.addOrReplaceChild("cost1c_d_r1", CubeListBuilder.create().texOffs(58, 135).addBox(-0.5f, -0.5f, -1, 1, 1, 2, new CubeDeformation(-0.15f, -0.15f, -0.0177f)), PartPose.offsetAndRotation(3.95f, 0, -2.05f, 0, 1.8281f, 0));
        PartDefinition p17 = p10.addOrReplaceChild("cost2_d", CubeListBuilder.create()
                .texOffs(90, 119).addBox(-6.75f, -0.95f, -1.1f, 7, 2, 2, new CubeDeformation(-0.05f, -0.25f, -0.4f)), PartPose.offset(0, 1.3f, 0));
        PartDefinition p18 = p17.addOrReplaceChild("cost2b_d", CubeListBuilder.create(), PartPose.offset(-6.3f, 0.5f, -0.4f));
        p18.addOrReplaceChild("cost2b_d_r0", CubeListBuilder.create().texOffs(80, 20).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.35f, -0.3159f, -0.35f)), PartPose.offsetAndRotation(0, 0.3f, -3.25f, 1.7069f, 0, 0));
        p18.addOrReplaceChild("cost2b_d_r1", CubeListBuilder.create().texOffs(86, 119).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.2f, -0.423f, -0.2f)), PartPose.offsetAndRotation(-0.05f, 1.5f, -2.1f, 2.7611f, 0, 0));
        PartDefinition p19 = p18.addOrReplaceChild("cost2c_d", CubeListBuilder.create(), PartPose.offset(0.3f, 0.8f, -6.7f));
        p19.addOrReplaceChild("cost2c_d_r0", CubeListBuilder.create().texOffs(24, 90).addBox(-1, -1, -2, 2, 2, 4, new CubeDeformation(-0.475f, -0.475f, -0.0277f)), PartPose.offsetAndRotation(1.6f, 0, -1, 0, 2.1026f, 0));
        p19.addOrReplaceChild("cost2c_d_r1", CubeListBuilder.create().texOffs(64, 135).addBox(-0.5f, -0.5f, -1, 1, 1, 2, new CubeDeformation(-0.15f, -0.15f, -0.0177f)), PartPose.offsetAndRotation(3.95f, 0, -2.05f, 0, 1.8281f, 0));
        PartDefinition p20 = p10.addOrReplaceChild("cost3_d", CubeListBuilder.create()
                .texOffs(108, 119).addBox(-5.8f, -0.95f, -1.1f, 6, 2, 2, new CubeDeformation(0, -0.25f, -0.4f)), PartPose.offset(0, 4, 0));
        PartDefinition p21 = p20.addOrReplaceChild("cost3b_d", CubeListBuilder.create(), PartPose.offset(-5.4f, 0.5f, -0.4f));
        p21.addOrReplaceChild("cost3b_d_r0", CubeListBuilder.create().texOffs(88, 20).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.35f, -0.3159f, -0.35f)), PartPose.offsetAndRotation(0, 0.3f, -3.25f, 1.7069f, 0, 0));
        PartDefinition p22 = p21.addOrReplaceChild("cost3c_d", CubeListBuilder.create(), PartPose.offset(0.3f, 0.8f, -6.7f));
        p22.addOrReplaceChild("cost3c_d_r0", CubeListBuilder.create().texOffs(36, 90).addBox(-1, -1, -2, 2, 2, 4, new CubeDeformation(-0.475f, -0.475f, -0.0277f)), PartPose.offsetAndRotation(1.6f, 0, -1, 0, 2.1026f, 0));
        p22.addOrReplaceChild("cost3c_d_r1", CubeListBuilder.create().texOffs(70, 135).addBox(-0.5f, -0.5f, -1, 1, 1, 2, new CubeDeformation(-0.15f, -0.15f, -0.0177f)), PartPose.offsetAndRotation(3.95f, 0, -2.05f, 0, 1.8281f, 0));
        PartDefinition p23 = p9.addOrReplaceChild("cost_e", CubeListBuilder.create(), PartPose.offset(1.2f, 6.5f, 3.5f));
        PartDefinition p24 = p23.addOrReplaceChild("cost0_e", CubeListBuilder.create()
                .texOffs(0, 123).addBox(-0.5f, -0.95f, -1.1f, 7, 2, 2, new CubeDeformation(-0.3f, -0.25f, -0.4f)), PartPose.offset(0, -4.1f, 0));
        PartDefinition p25 = p24.addOrReplaceChild("cost0b_e", CubeListBuilder.create(), PartPose.offset(5.8f, 0.5f, -0.4f));
        p25.addOrReplaceChild("cost0b_e_r0", CubeListBuilder.create().texOffs(96, 20).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.35f, -0.3159f, -0.35f)), PartPose.offsetAndRotation(0, 0.3f, -3.25f, 1.7069f, 0, 0));
        p25.addOrReplaceChild("cost0b_e_r1", CubeListBuilder.create().texOffs(124, 119).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.2f, -0.423f, -0.2f)), PartPose.offsetAndRotation(0.05f, 1.5f, -2.1f, 2.7611f, 0, 0));
        PartDefinition p26 = p25.addOrReplaceChild("cost0c_e", CubeListBuilder.create(), PartPose.offset(-0.3f, 0.8f, -6.7f));
        p26.addOrReplaceChild("cost0c_e_r0", CubeListBuilder.create().texOffs(48, 90).addBox(-1, -1, -2, 2, 2, 4, new CubeDeformation(-0.475f, -0.475f, -0.0277f)), PartPose.offsetAndRotation(-1.6f, 0, -1, 0, -2.1026f, 0));
        p26.addOrReplaceChild("cost0c_e_r1", CubeListBuilder.create().texOffs(76, 135).addBox(-0.5f, -0.5f, -1, 1, 1, 2, new CubeDeformation(-0.15f, -0.15f, -0.0177f)), PartPose.offsetAndRotation(-3.95f, 0, -2.05f, 0, -1.8281f, 0));
        PartDefinition p27 = p23.addOrReplaceChild("cost1_e", CubeListBuilder.create()
                .texOffs(22, 123).addBox(-0.65f, -0.95f, -1.1f, 8, 2, 2, new CubeDeformation(-0.45f, -0.25f, -0.4f)), PartPose.offset(0, -1.4f, 0));
        PartDefinition p28 = p27.addOrReplaceChild("cost1b_e", CubeListBuilder.create(), PartPose.offset(6.5f, 0.5f, -0.4f));
        p28.addOrReplaceChild("cost1b_e_r0", CubeListBuilder.create().texOffs(104, 20).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.35f, -0.3159f, -0.35f)), PartPose.offsetAndRotation(0, 0.3f, -3.25f, 1.7069f, 0, 0));
        p28.addOrReplaceChild("cost1b_e_r1", CubeListBuilder.create().texOffs(18, 123).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.2f, -0.423f, -0.2f)), PartPose.offsetAndRotation(0.05f, 1.5f, -2.1f, 2.7611f, 0, 0));
        PartDefinition p29 = p28.addOrReplaceChild("cost1c_e", CubeListBuilder.create(), PartPose.offset(-0.3f, 0.8f, -6.7f));
        p29.addOrReplaceChild("cost1c_e_r0", CubeListBuilder.create().texOffs(60, 90).addBox(-1, -1, -2, 2, 2, 4, new CubeDeformation(-0.475f, -0.475f, -0.0277f)), PartPose.offsetAndRotation(-1.6f, 0, -1, 0, -2.1026f, 0));
        p29.addOrReplaceChild("cost1c_e_r1", CubeListBuilder.create().texOffs(82, 135).addBox(-0.5f, -0.5f, -1, 1, 1, 2, new CubeDeformation(-0.15f, -0.15f, -0.0177f)), PartPose.offsetAndRotation(-3.95f, 0, -2.05f, 0, -1.8281f, 0));
        PartDefinition p30 = p23.addOrReplaceChild("cost2_e", CubeListBuilder.create()
                .texOffs(46, 123).addBox(-0.25f, -0.95f, -1.1f, 7, 2, 2, new CubeDeformation(-0.05f, -0.25f, -0.4f)), PartPose.offset(0, 1.3f, 0));
        PartDefinition p31 = p30.addOrReplaceChild("cost2b_e", CubeListBuilder.create(), PartPose.offset(6.3f, 0.5f, -0.4f));
        p31.addOrReplaceChild("cost2b_e_r0", CubeListBuilder.create().texOffs(112, 20).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.35f, -0.3159f, -0.35f)), PartPose.offsetAndRotation(0, 0.3f, -3.25f, 1.7069f, 0, 0));
        p31.addOrReplaceChild("cost2b_e_r1", CubeListBuilder.create().texOffs(42, 123).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.2f, -0.423f, -0.2f)), PartPose.offsetAndRotation(0.05f, 1.5f, -2.1f, 2.7611f, 0, 0));
        PartDefinition p32 = p31.addOrReplaceChild("cost2c_e", CubeListBuilder.create(), PartPose.offset(-0.3f, 0.8f, -6.7f));
        p32.addOrReplaceChild("cost2c_e_r0", CubeListBuilder.create().texOffs(72, 90).addBox(-1, -1, -2, 2, 2, 4, new CubeDeformation(-0.475f, -0.475f, -0.0277f)), PartPose.offsetAndRotation(-1.6f, 0, -1, 0, -2.1026f, 0));
        p32.addOrReplaceChild("cost2c_e_r1", CubeListBuilder.create().texOffs(88, 135).addBox(-0.5f, -0.5f, -1, 1, 1, 2, new CubeDeformation(-0.15f, -0.15f, -0.0177f)), PartPose.offsetAndRotation(-3.95f, 0, -2.05f, 0, -1.8281f, 0));
        PartDefinition p33 = p23.addOrReplaceChild("cost3_e", CubeListBuilder.create()
                .texOffs(64, 123).addBox(-0.2f, -0.95f, -1.1f, 6, 2, 2, new CubeDeformation(0, -0.25f, -0.4f)), PartPose.offset(0, 4, 0));
        PartDefinition p34 = p33.addOrReplaceChild("cost3b_e", CubeListBuilder.create(), PartPose.offset(5.4f, 0.5f, -0.4f));
        p34.addOrReplaceChild("cost3b_e_r0", CubeListBuilder.create().texOffs(120, 20).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.35f, -0.3159f, -0.35f)), PartPose.offsetAndRotation(0, 0.3f, -3.25f, 1.7069f, 0, 0));
        PartDefinition p35 = p34.addOrReplaceChild("cost3c_e", CubeListBuilder.create(), PartPose.offset(-0.3f, 0.8f, -6.7f));
        p35.addOrReplaceChild("cost3c_e_r0", CubeListBuilder.create().texOffs(84, 90).addBox(-1, -1, -2, 2, 2, 4, new CubeDeformation(-0.475f, -0.475f, -0.0277f)), PartPose.offsetAndRotation(-1.6f, 0, -1, 0, -2.1026f, 0));
        p35.addOrReplaceChild("cost3c_e_r1", CubeListBuilder.create().texOffs(94, 135).addBox(-0.5f, -0.5f, -1, 1, 1, 2, new CubeDeformation(-0.15f, -0.15f, -0.0177f)), PartPose.offsetAndRotation(-3.95f, 0, -2.05f, 0, -1.8281f, 0));
        PartDefinition p36 = raiz.addOrReplaceChild("predador", CubeListBuilder.create()
                .texOffs(80, 123).addBox(-1.5f, 0.4f, 2.3f, 3, 2, 2, new CubeDeformation(-0.4f, -0.2f, -0.3f))
                .texOffs(94, 123).addBox(-1.5f, 2.8f, 2.3f, 3, 2, 2, new CubeDeformation(-0.4f, -0.2f, -0.3f))
                .texOffs(104, 123).addBox(-1.5f, 5.2f, 2.3f, 3, 2, 2, new CubeDeformation(-0.4f, -0.2f, -0.3f))
                .texOffs(0, 127).addBox(-1.5f, 7.6f, 2.3f, 3, 2, 2, new CubeDeformation(-0.4f, -0.2f, -0.3f))
                .texOffs(10, 127).addBox(-1.5f, 10, 2.3f, 3, 2, 2, new CubeDeformation(-0.4f, -0.2f, -0.3f)), PartPose.offset(0, 0, 0));
        p36.addOrReplaceChild("predador_r0", CubeListBuilder.create().texOffs(56, 108).addBox(-1, -1.5f, -1, 2, 3, 2, new CubeDeformation(-0.35f, -0.2489f, -0.35f)), PartPose.offsetAndRotation(0, 0.635f, 4.79f, -0.913f, 0, 0));
        p36.addOrReplaceChild("predador_r1", CubeListBuilder.create().texOffs(90, 123).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.058f, -0.4713f, -0.058f)), PartPose.offsetAndRotation(0, -0.521f, 6.286f, -0.913f, 0, 0));
        p36.addOrReplaceChild("predador_r2", CubeListBuilder.create().texOffs(100, 135).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.253f, -0.1659f, -0.253f)), PartPose.offsetAndRotation(0, -1.49f, 7.54f, -0.913f, 0, 0));
        p36.addOrReplaceChild("predador_r3", CubeListBuilder.create().texOffs(64, 108).addBox(-1, -1.5f, -1, 2, 3, 2, new CubeDeformation(-0.41f, -0.4423f, -0.41f)), PartPose.offsetAndRotation(0, 3.1475f, 4.6325f, -0.906f, 0, 0));
        p36.addOrReplaceChild("predador_r4", CubeListBuilder.create().texOffs(104, 135).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.0988f, -0.1303f, -0.0988f)), PartPose.offsetAndRotation(0, 2.1615f, 5.8905f, -0.906f, 0, 0));
        p36.addOrReplaceChild("predador_r5", CubeListBuilder.create().texOffs(108, 135).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.2758f, -0.2948f, -0.2758f)), PartPose.offsetAndRotation(0, 1.335f, 6.945f, -0.906f, 0, 0));
        p36.addOrReplaceChild("predador_r6", CubeListBuilder.create().texOffs(114, 123).addBox(-1, -1, -1, 2, 2, 2, new CubeDeformation(-0.47f, -0.1356f, -0.47f)), PartPose.offsetAndRotation(0, 5.66f, 4.475f, -0.8961f, 0, 0));
        p36.addOrReplaceChild("predador_r7", CubeListBuilder.create().texOffs(112, 135).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.1396f, -0.2893f, -0.1396f)), PartPose.offsetAndRotation(0, 4.844f, 5.495f, -0.8961f, 0, 0));
        p36.addOrReplaceChild("predador_r8", CubeListBuilder.create().texOffs(116, 135).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.2986f, -0.4237f, -0.2986f)), PartPose.offsetAndRotation(0, 4.16f, 6.35f, -0.8961f, 0, 0));
        p36.addOrReplaceChild("predador_r9", CubeListBuilder.create().texOffs(120, 135).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.03f, -0.3288f, -0.03f)), PartPose.offsetAndRotation(0, 8.1725f, 4.3175f, -0.8803f, 0, 0));
        p36.addOrReplaceChild("predador_r10", CubeListBuilder.create().texOffs(124, 135).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.1804f, -0.4481f, -0.1804f)), PartPose.offsetAndRotation(0, 7.5265f, 5.0995f, -0.8803f, 0, 0));
        p36.addOrReplaceChild("predador_r11", CubeListBuilder.create().texOffs(24, 139).addBox(-0.5f, -0.5f, -0.5f, 1, 1, 1, new CubeDeformation(-0.3214f, -0.0525f, -0.3214f)), PartPose.offsetAndRotation(0, 6.985f, 5.755f, -0.8803f, 0, 0));
        p36.addOrReplaceChild("predador_r12", CubeListBuilder.create().texOffs(28, 139).addBox(-0.5f, -0.5f, -0.5f, 1, 1, 1, new CubeDeformation(-0.09f, -0.0216f, -0.09f)), PartPose.offsetAndRotation(0, 10.685f, 4.16f, -0.8519f, 0, 0));
        p36.addOrReplaceChild("predador_r13", CubeListBuilder.create().texOffs(32, 139).addBox(-0.5f, -0.5f, -0.5f, 1, 1, 1, new CubeDeformation(-0.2212f, -0.1067f, -0.2212f)), PartPose.offsetAndRotation(0, 10.209f, 4.704f, -0.8519f, 0, 0));
        p36.addOrReplaceChild("predador_r14", CubeListBuilder.create().texOffs(36, 139).addBox(-0.5f, -0.5f, -0.5f, 1, 1, 1, new CubeDeformation(-0.3442f, -0.1811f, -0.3442f)), PartPose.offsetAndRotation(0, 9.81f, 5.16f, -0.8519f, 0, 0));
        PartDefinition p37 = p36.addOrReplaceChild("pr_pa_d", CubeListBuilder.create(), PartPose.offset(-3.4f, 2.5f, 3));
        p37.addOrReplaceChild("pr_pa_d_r0", CubeListBuilder.create().texOffs(16, 69).addBox(-1.5f, -3, -0.5f, 3, 6, 1, new CubeDeformation(0, -0.2f, -0.05f)), PartPose.offsetAndRotation(0.3f, 1.9f, 0.15f, 0, 0, -0.2443f));
        p37.addOrReplaceChild("pr_pa_d_r1", CubeListBuilder.create().texOffs(96, 90).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1, new CubeDeformation(0, -0.374f, 0)), PartPose.offsetAndRotation(-0.8f, -1.9f, 1.8f, -0.8519f, 0, 0));
        PartDefinition p38 = p36.addOrReplaceChild("pr_pa_e", CubeListBuilder.create(), PartPose.offset(3.4f, 2.5f, 3));
        p38.addOrReplaceChild("pr_pa_e_r0", CubeListBuilder.create().texOffs(24, 69).addBox(-1.5f, -3, -0.5f, 3, 6, 1, new CubeDeformation(0, -0.2f, -0.05f)), PartPose.offsetAndRotation(-0.3f, 1.9f, 0.15f, 0, 0, 0.2443f));
        p38.addOrReplaceChild("pr_pa_e_r1", CubeListBuilder.create().texOffs(100, 90).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1, new CubeDeformation(0, -0.374f, 0)), PartPose.offsetAndRotation(0.8f, -1.9f, 1.8f, -0.8519f, 0, 0));
        PartDefinition p39 = p36.addOrReplaceChild("pr_cauda0", CubeListBuilder.create(), PartPose.offset(0, 11.8f, 2.8f));
        p39.addOrReplaceChild("pr_cauda0_r0", CubeListBuilder.create().texOffs(104, 90).addBox(-1, -2, -1, 2, 4, 2, new CubeDeformation(-0.05f, -0.2507f, -0.05f)), PartPose.offsetAndRotation(0, 0.9f, 1.5f, -2.1112f, 0, 0));
        p39.addOrReplaceChild("pr_cauda0_r1", CubeListBuilder.create().texOffs(20, 127).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.15f, -0.4596f, -0.15f)), PartPose.offsetAndRotation(0, -0.9f, 2.1f, -0.6147f, 0, 0));
        PartDefinition p40 = p39.addOrReplaceChild("pr_cauda1", CubeListBuilder.create(), PartPose.offset(0, 1.8f, 3));
        p40.addOrReplaceChild("pr_cauda1_r0", CubeListBuilder.create().texOffs(112, 90).addBox(-1, -2, -1, 2, 4, 2, new CubeDeformation(-0.2f, -0.1972f, -0.2f)), PartPose.offsetAndRotation(0, 0.6f, 1.7f, -1.9101f, 0, 0));
        p40.addOrReplaceChild("pr_cauda1_r1", CubeListBuilder.create().texOffs(0, 139).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.15f, -0.078f, -0.15f)), PartPose.offsetAndRotation(0, -0.9f, 2.3f, -0.7086f, 0, 0));
        PartDefinition p41 = p40.addOrReplaceChild("pr_cauda2", CubeListBuilder.create(), PartPose.offset(0, 1.2f, 3.4f));
        p41.addOrReplaceChild("pr_cauda2_r0", CubeListBuilder.create().texOffs(120, 90).addBox(-1, -2, -1, 2, 4, 2, new CubeDeformation(-0.35f, -0.2883f, -0.35f)), PartPose.offsetAndRotation(0, 0.2f, 1.7f, -1.6879f, 0, 0));
        p41.addOrReplaceChild("pr_cauda2_r1", CubeListBuilder.create().texOffs(4, 139).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.15f, -0.1861f, -0.15f)), PartPose.offsetAndRotation(0, -1, 2.3f, -0.8289f, 0, 0));
        PartDefinition p42 = p41.addOrReplaceChild("pr_cauda3", CubeListBuilder.create(), PartPose.offset(0, 0.4f, 3.4f));
        p42.addOrReplaceChild("pr_cauda3_r0", CubeListBuilder.create().texOffs(72, 108).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(0, -0.3508f, 0)), PartPose.offsetAndRotation(0, -0.4f, 1.6f, -1.3258f, 0, 0));
        p42.addOrReplaceChild("pr_cauda3_r1", CubeListBuilder.create().texOffs(8, 139).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.15f, -0.2789f, -0.15f)), PartPose.offsetAndRotation(0, -1.3f, 2.2f, -0.9828f, 0, 0));
        PartDefinition p43 = p42.addOrReplaceChild("pr_cauda4", CubeListBuilder.create(), PartPose.offset(0, -0.8f, 3.2f));
        p43.addOrReplaceChild("pr_cauda4_r0", CubeListBuilder.create().texOffs(0, 96).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1, new CubeDeformation(-0.1f, -0.4384f, -0.1f)), PartPose.offsetAndRotation(0, -1.6f, 1.3f, -0.6822f, 0, 0));
        PartDefinition p44 = raiz.addOrReplaceChild("pr_braco", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-2.9f, -0.5f, -2, 1, 6, 4, new CubeDeformation(0, -0.1f, -0.3f))
                .texOffs(4, 96).addBox(-2, 0.3f, 1.975f, 4, 5, 1, new CubeDeformation(-0.4f, -0.1f, -0.075f))
                .texOffs(32, 69).addBox(-3.7f, -1, -1, 1, 5, 2, new CubeDeformation(0, -0.2f, -0.2f)), PartPose.offset(0, 0, 0));
        p44.addOrReplaceChild("pr_braco_r0", CubeListBuilder.create().texOffs(76, 108).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(0, -0.4055f, 0)), PartPose.offsetAndRotation(-4.15f, -1.4f, 0, 0, 0, -0.7189f));
        PartDefinition p45 = raiz.addOrReplaceChild("pr_ante", CubeListBuilder.create()
                .texOffs(10, 32).addBox(-3.5f, 0.1f, -2, 2, 6, 4, new CubeDeformation(-0.4f, -0.3f, 0))
                .texOffs(14, 96).addBox(-2.05f, 0.6f, 2.05f, 4, 5, 1, new CubeDeformation(-0.15f, -0.2f, -0.05f))
                .texOffs(38, 69).addBox(-3.7f, 0.1f, -0.5f, 1, 6, 1, new CubeDeformation(-0.2f, -0.1f, 0)), PartPose.offset(0, 0, 0));
        p45.addOrReplaceChild("pr_ante_r0", CubeListBuilder.create().texOffs(42, 69).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.4f, -0.4482f, -0.4f)), PartPose.offsetAndRotation(-0.8f, -0.9f, 4, -0.751f, 0, 0));
        PartDefinition p46 = p45.addOrReplaceChild("pr_garras", CubeListBuilder.create(), PartPose.offset(-2.4f, 5.6f, 0));
        p46.addOrReplaceChild("pr_garras_r0", CubeListBuilder.create().texOffs(24, 96).addBox(-1, -2, -1, 2, 4, 2, new CubeDeformation(-0.475f, -0.3622f, -0.475f)), PartPose.offsetAndRotation(-0.55f, 1.4f, -1.5f, 0, 0, -2.9262f));
        p46.addOrReplaceChild("pr_garras_r1", CubeListBuilder.create().texOffs(32, 96).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1, new CubeDeformation(-0.1f, -0.3292f, -0.1f)), PartPose.offsetAndRotation(-0.35f, 4.9f, -1.5f, 0, 0, 2.8854f));
        p46.addOrReplaceChild("pr_garras_r2", CubeListBuilder.create().texOffs(36, 96).addBox(-1, -2, -1, 2, 4, 2, new CubeDeformation(-0.475f, -0.1663f, -0.475f)), PartPose.offsetAndRotation(-0.55f, 1.6f, 0, 0, 0, -2.9496f));
        p46.addOrReplaceChild("pr_garras_r3", CubeListBuilder.create().texOffs(44, 96).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1, new CubeDeformation(-0.1f, -0.1352f, -0.1f)), PartPose.offsetAndRotation(-0.35f, 5.5f, 0, 0, 0, 2.9068f));
        p46.addOrReplaceChild("pr_garras_r4", CubeListBuilder.create().texOffs(48, 96).addBox(-1, -2, -1, 2, 4, 2, new CubeDeformation(-0.475f, -0.3622f, -0.475f)), PartPose.offsetAndRotation(-0.55f, 1.4f, 1.5f, 0, 0, -2.9262f));
        p46.addOrReplaceChild("pr_garras_r5", CubeListBuilder.create().texOffs(56, 96).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1, new CubeDeformation(-0.1f, -0.3292f, -0.1f)), PartPose.offsetAndRotation(-0.35f, 4.9f, 1.5f, 0, 0, 2.8854f));
        PartDefinition p47 = raiz.addOrReplaceChild("carapaca", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
        p47.addOrReplaceChild("carapaca_r0", CubeListBuilder.create().texOffs(0, 102).addBox(-2, -2, -1, 4, 4, 2, new CubeDeformation(0, -0.35f, -0.35f)), PartPose.offsetAndRotation(-3.2f, -0.55f, 2.95f, 0.2094f, 0, 0));
        p47.addOrReplaceChild("carapaca_r1", CubeListBuilder.create().texOffs(12, 102).addBox(-2, -2, -1, 4, 4, 2, new CubeDeformation(0, -0.35f, -0.35f)), PartPose.offsetAndRotation(3.2f, -0.55f, 2.95f, 0.2094f, 0, 0));
        PartDefinition p48 = p47.addOrReplaceChild("ca_peito0", CubeListBuilder.create()
                .texOffs(80, 108).addBox(-1, -0.75f, -2.6f, 2, 4, 1, new CubeDeformation(-0.3f, -0.45f, 0)), PartPose.offset(0, 0.8f, -2.6f));
        p48.addOrReplaceChild("ca_peito0_r0", CubeListBuilder.create().texOffs(60, 96).addBox(-5, -2, -1, 10, 4, 2, new CubeDeformation(-0.4f, -0.25f, -0.2f)), PartPose.offsetAndRotation(0, 1.25f, -1, -0.0873f, 0, 0));
        PartDefinition p49 = p47.addOrReplaceChild("ca_dorso0", CubeListBuilder.create(), PartPose.offset(0, 0.8f, 2.6f));
        p49.addOrReplaceChild("ca_dorso0_r0", CubeListBuilder.create().texOffs(50, 69).addBox(-5.5f, -2.5f, -1, 11, 5, 2, new CubeDeformation(-0.4f, -0.45f, -0.125f)), PartPose.offsetAndRotation(0, 1.25f, 1.425f, 0.0873f, 0, 0));
        p49.addOrReplaceChild("ca_dorso0_r1", CubeListBuilder.create().texOffs(86, 108).addBox(-1, -1.5f, -1, 2, 3, 2, new CubeDeformation(-0.35f, -0.2793f, -0.35f)), PartPose.offsetAndRotation(0, 0.5f, 3.1f, -0.9601f, 0, 0));
        PartDefinition p50 = p47.addOrReplaceChild("ca_peito1", CubeListBuilder.create()
                .texOffs(94, 108).addBox(-1, -0.75f, -2.2f, 2, 4, 1, new CubeDeformation(-0.3f, -0.45f, 0)), PartPose.offset(0, 3.8f, -2.6f));
        p50.addOrReplaceChild("ca_peito1_r0", CubeListBuilder.create().texOffs(84, 96).addBox(-4.5f, -2, -1, 9, 4, 2, new CubeDeformation(-0.4f, -0.25f, -0.3f)), PartPose.offsetAndRotation(0, 1.25f, -0.7f, -0.0873f, 0, 0));
        PartDefinition p51 = p47.addOrReplaceChild("ca_dorso1", CubeListBuilder.create(), PartPose.offset(0, 3.8f, 2.6f));
        p51.addOrReplaceChild("ca_dorso1_r0", CubeListBuilder.create().texOffs(76, 69).addBox(-5, -2.5f, -1, 10, 5, 2, new CubeDeformation(-0.4f, -0.45f, -0.225f)), PartPose.offsetAndRotation(0, 1.25f, 1.125f, 0.0873f, 0, 0));
        p51.addOrReplaceChild("ca_dorso1_r1", CubeListBuilder.create().texOffs(100, 108).addBox(-1, -1.5f, -1, 2, 3, 2, new CubeDeformation(-0.35f, -0.2793f, -0.35f)), PartPose.offsetAndRotation(0, 0.5f, 2.7f, -0.9601f, 0, 0));
        PartDefinition p52 = p47.addOrReplaceChild("ca_peito2", CubeListBuilder.create()
                .texOffs(108, 108).addBox(-1, -0.75f, -1.8f, 2, 4, 1, new CubeDeformation(-0.3f, -0.45f, 0)), PartPose.offset(0, 6.6f, -2.6f));
        p52.addOrReplaceChild("ca_peito2_r0", CubeListBuilder.create().texOffs(106, 96).addBox(-3.5f, -2, -1, 7, 4, 2, new CubeDeformation(0, -0.25f, -0.4f)), PartPose.offsetAndRotation(0, 1.25f, -0.4f, -0.0873f, 0, 0));
        PartDefinition p53 = p47.addOrReplaceChild("ca_dorso2", CubeListBuilder.create(), PartPose.offset(0, 6.6f, 2.6f));
        p53.addOrReplaceChild("ca_dorso2_r0", CubeListBuilder.create().texOffs(100, 69).addBox(-4, -2.5f, -1, 8, 5, 2, new CubeDeformation(0, -0.45f, -0.325f)), PartPose.offsetAndRotation(0, 1.25f, 0.825f, 0.0873f, 0, 0));
        p53.addOrReplaceChild("ca_dorso2_r1", CubeListBuilder.create().texOffs(114, 108).addBox(-1, -1.5f, -1, 2, 3, 2, new CubeDeformation(-0.35f, -0.2793f, -0.35f)), PartPose.offsetAndRotation(0, 0.5f, 2.3f, -0.9601f, 0, 0));
        PartDefinition p54 = raiz.addOrReplaceChild("ca_braco", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
        PartDefinition p55 = p54.addOrReplaceChild("ca_lamina0", CubeListBuilder.create(), PartPose.offset(-0.5f, -0.8f, 0));
        p55.addOrReplaceChild("ca_lamina0_r0", CubeListBuilder.create().texOffs(22, 32).addBox(-2.5f, -1.5f, -3.5f, 5, 3, 7, new CubeDeformation(-0.45f, -0.15f, -0.1f)), PartPose.offsetAndRotation(-1.75f, 1.05f, 0, 0, 0, -0.1571f));
        p55.addOrReplaceChild("ca_lamina0_r1", CubeListBuilder.create().texOffs(24, 102).addBox(-1, -2, -1, 2, 4, 2, new CubeDeformation(-0.25f, -0.2308f, -0.25f)), PartPose.offsetAndRotation(-3.9f, -1.3f, 0, 0, 0, -0.7454f));
        PartDefinition p56 = p54.addOrReplaceChild("ca_lamina1", CubeListBuilder.create(), PartPose.offset(-0.5f, 1.3f, 0));
        p56.addOrReplaceChild("ca_lamina1_r0", CubeListBuilder.create().texOffs(94, 32).addBox(-2, -1.5f, -3, 4, 3, 6, new CubeDeformation(-0.3f, -0.15f, 0)), PartPose.offsetAndRotation(-1.4f, 1.05f, 0, 0, 0, -0.1571f));
        PartDefinition p57 = p54.addOrReplaceChild("ca_lamina2", CubeListBuilder.create(), PartPose.offset(-0.5f, 3.1f, 0));
        p57.addOrReplaceChild("ca_lamina2_r0", CubeListBuilder.create().texOffs(0, 42).addBox(-1.5f, -1.5f, -3, 3, 3, 6, new CubeDeformation(-0.1f, -0.15f, -0.3f)), PartPose.offsetAndRotation(-1.1f, 1.05f, 0, 0, 0, -0.1571f));
        raiz.addOrReplaceChild("ca_ante", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-3.675f, -0.55f, -2.5f, 2, 7, 5, new CubeDeformation(-0.275f, -0.35f, 0))
                .texOffs(86, 60).addBox(-2.65f, -0.05f, 1.675f, 5, 6, 2, new CubeDeformation(-0.45f, -0.25f, -0.475f))
                .texOffs(18, 42).addBox(-4.2f, -1.4f, -1, 1, 7, 2, new CubeDeformation(0, 0, -0.3f)), PartPose.offset(0, 0, 0));
        PartDefinition p59 = raiz.addOrReplaceChild("fera", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
        PartDefinition p60 = p59.addOrReplaceChild("fe_asa_d", CubeListBuilder.create(), PartPose.offset(-2.5f, 3, 3.6f));
        p60.addOrReplaceChild("fe_asa_d_r0", CubeListBuilder.create().texOffs(32, 0).addBox(-1, -7, -1, 2, 14, 2, new CubeDeformation(-0.25f, -0.3065f, -0.25f)), PartPose.offsetAndRotation(-4.55f, -5, 0.4f, 0, 0, -0.7273f));
        p60.addOrReplaceChild("fe_asa_d_r1", CubeListBuilder.create().texOffs(122, 108).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.05f, -0.0862f, -0.05f)), PartPose.offsetAndRotation(-9.85f, -8.2f, 0.4f, 0, 0, -2.5609f));
        p60.addOrReplaceChild("fe_asa_d_r2", CubeListBuilder.create().texOffs(0, 20).addBox(-1, -5, -1, 2, 10, 2, new CubeDeformation(-0.35f, -0.1562f, -0.35f)), PartPose.offsetAndRotation(-3.95f, -1.2f, 0.4f, 0, 0, -0.7927f));
        p60.addOrReplaceChild("fe_asa_d_r3", CubeListBuilder.create().texOffs(0, 114).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.05f, -0.25f, -0.05f)), PartPose.offsetAndRotation(-8.25f, -3, 0.4f, 0, 0, -2.4981f));
        p60.addOrReplaceChild("fe_asa_d_r4", CubeListBuilder.create().texOffs(24, 42).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.45f, -0.4599f, -0.45f)), PartPose.offsetAndRotation(-3.35f, 2.6f, 0.4f, 0, 0, -0.9372f));
        p60.addOrReplaceChild("fe_asa_d_r5", CubeListBuilder.create().texOffs(4, 114).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.05f, -0.4055f, -0.05f)), PartPose.offsetAndRotation(-6.65f, 2.2f, 0.4f, 0, 0, -2.4227f));
        p60.addOrReplaceChild("fe_asa_d_r6", CubeListBuilder.create().texOffs(100, 60).addBox(-0.5f, -3.5f, -0.5f, 1, 7, 1, new CubeDeformation(-0.15f, -0.2243f, -0.15f)), PartPose.offsetAndRotation(-4.6f, -0.4f, 0.3f, 0, 0, -2.9262f));
        PartDefinition p61 = p59.addOrReplaceChild("fe_asa_e", CubeListBuilder.create(), PartPose.offset(2.5f, 3, 3.6f));
        p61.addOrReplaceChild("fe_asa_e_r0", CubeListBuilder.create().texOffs(40, 0).addBox(-1, -7, -1, 2, 14, 2, new CubeDeformation(-0.25f, -0.3065f, -0.25f)), PartPose.offsetAndRotation(4.55f, -5, 0.4f, 0, 0, 0.7273f));
        p61.addOrReplaceChild("fe_asa_e_r1", CubeListBuilder.create().texOffs(8, 114).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.05f, -0.0862f, -0.05f)), PartPose.offsetAndRotation(9.85f, -8.2f, 0.4f, 0, 0, 2.5609f));
        p61.addOrReplaceChild("fe_asa_e_r2", CubeListBuilder.create().texOffs(8, 20).addBox(-1, -5, -1, 2, 10, 2, new CubeDeformation(-0.35f, -0.1562f, -0.35f)), PartPose.offsetAndRotation(3.95f, -1.2f, 0.4f, 0, 0, 0.7927f));
        p61.addOrReplaceChild("fe_asa_e_r3", CubeListBuilder.create().texOffs(12, 114).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.05f, -0.25f, -0.05f)), PartPose.offsetAndRotation(8.25f, -3, 0.4f, 0, 0, 2.4981f));
        p61.addOrReplaceChild("fe_asa_e_r4", CubeListBuilder.create().texOffs(32, 42).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.45f, -0.4599f, -0.45f)), PartPose.offsetAndRotation(3.35f, 2.6f, 0.4f, 0, 0, 0.9372f));
        p61.addOrReplaceChild("fe_asa_e_r5", CubeListBuilder.create().texOffs(16, 114).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.05f, -0.4055f, -0.05f)), PartPose.offsetAndRotation(6.65f, 2.2f, 0.4f, 0, 0, 2.4227f));
        p61.addOrReplaceChild("fe_asa_e_r6", CubeListBuilder.create().texOffs(104, 60).addBox(-0.5f, -3.5f, -0.5f, 1, 7, 1, new CubeDeformation(-0.15f, -0.2243f, -0.15f)), PartPose.offsetAndRotation(4.6f, -0.4f, 0.3f, 0, 0, 2.9262f));
        PartDefinition p62 = raiz.addOrReplaceChild("casco", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
        p62.addOrReplaceChild("casco_r0", CubeListBuilder.create().texOffs(40, 42).addBox(-5.5f, -3.5f, -1, 11, 7, 2, new CubeDeformation(-0.3f, -0.15f, -0.1f)), PartPose.offsetAndRotation(0, -0.85f, 5.1f, 0.2443f, 0, 0));
        p62.addOrReplaceChild("casco_r1", CubeListBuilder.create().texOffs(8, 76).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.2f, 0.006f, -0.2f)), PartPose.offsetAndRotation(0, -4.2f, 6.8f, -0.4993f, 0, 0));
        PartDefinition p63 = p62.addOrReplaceChild("cs_torre_d", CubeListBuilder.create(), PartPose.offset(-5, 4, 2));
        p63.addOrReplaceChild("cs_torre_d_r0", CubeListBuilder.create().texOffs(0, 0).addBox(-1, -7, -3, 2, 14, 6, new CubeDeformation(0, 0, 0)), PartPose.offsetAndRotation(-1.6f, -0.5f, 2.2f, 0, 0, -0.1745f));
        p63.addOrReplaceChild("cs_torre_d_r1", CubeListBuilder.create().texOffs(64, 0).addBox(-1, -5, -2, 2, 10, 4, new CubeDeformation(-0.35f, -0.05f, 0)), PartPose.offsetAndRotation(-2.95f, -0.45f, 2.2f, 0, 0, -0.1745f));
        p63.addOrReplaceChild("cs_torre_d_r2", CubeListBuilder.create().texOffs(120, 69).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.15f, -0.381f, -0.15f)), PartPose.offsetAndRotation(-0.5f, -9, 2.2f, 0, 0, 0.3367f));
        PartDefinition p64 = p62.addOrReplaceChild("cs_torre_e", CubeListBuilder.create(), PartPose.offset(5, 4, 2));
        p64.addOrReplaceChild("cs_torre_e_r0", CubeListBuilder.create().texOffs(16, 0).addBox(-1, -7, -3, 2, 14, 6, new CubeDeformation(0, 0, 0)), PartPose.offsetAndRotation(1.6f, -0.5f, 2.2f, 0, 0, 0.1745f));
        p64.addOrReplaceChild("cs_torre_e_r1", CubeListBuilder.create().texOffs(76, 0).addBox(-1, -5, -2, 2, 10, 4, new CubeDeformation(-0.35f, -0.05f, 0)), PartPose.offsetAndRotation(2.95f, -0.45f, 2.2f, 0, 0, 0.1745f));
        p64.addOrReplaceChild("cs_torre_e_r2", CubeListBuilder.create().texOffs(0, 76).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.15f, -0.381f, -0.15f)), PartPose.offsetAndRotation(0.5f, -9, 2.2f, 0, 0, -0.3367f));
        PartDefinition p65 = raiz.addOrReplaceChild("cortejo", CubeListBuilder.create()
                .texOffs(32, 102).addBox(-2, -1.05f, 2.7f, 4, 3, 3, new CubeDeformation(-0.3f, -0.35f, -0.3f))
                .texOffs(46, 102).addBox(-2, 1.75f, 2.7f, 4, 3, 3, new CubeDeformation(-0.3f, -0.35f, -0.3f))
                .texOffs(60, 102).addBox(-2, 4.55f, 2.7f, 4, 3, 3, new CubeDeformation(-0.3f, -0.35f, -0.3f))
                .texOffs(74, 102).addBox(-2, 7.35f, 2.7f, 4, 3, 3, new CubeDeformation(-0.3f, -0.35f, -0.3f))
                .texOffs(88, 102).addBox(-2, 10.15f, 2.7f, 4, 3, 3, new CubeDeformation(-0.3f, -0.35f, -0.3f))
                .texOffs(24, 127).addBox(-8.5f, -1.4f, 3.2f, 17, 2, 2, new CubeDeformation(0, -0.2f, -0.2f)), PartPose.offset(0, 0, 0));
        PartDefinition p66 = p65.addOrReplaceChild("co_chifre_d", CubeListBuilder.create(), PartPose.offset(-3.2f, -1, 4.2f));
        p66.addOrReplaceChild("co_chifre_d_r0", CubeListBuilder.create().texOffs(46, 32).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.1f, -0.2423f, -0.1f)), PartPose.offsetAndRotation(-1.6f, -3.2f, 0, 0, 0, -0.4398f));
        p66.addOrReplaceChild("co_chifre_d_r1", CubeListBuilder.create().texOffs(66, 42).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.325f, -0.0923f, -0.325f)), PartPose.offsetAndRotation(-2.25f, -9.7f, 0, 0, 0, 0.252f));
        p66.addOrReplaceChild("co_chifre_d_r2", CubeListBuilder.create().texOffs(102, 102).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1, new CubeDeformation(-0.075f, -0.3292f, -0.075f)), PartPose.offsetAndRotation(-2.55f, -14.5f, 0, 0, 0, -0.5049f));
        p66.addOrReplaceChild("co_chifre_d_r3", CubeListBuilder.create().texOffs(16, 76).addBox(-0.5f, -3, -0.5f, 1, 6, 1, new CubeDeformation(0, -0.2541f, 0)), PartPose.offsetAndRotation(-5.1f, -7.1f, 0, 0, 0, -0.9929f));
        p66.addOrReplaceChild("co_chifre_d_r4", CubeListBuilder.create().texOffs(106, 102).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1, new CubeDeformation(-0.1f, -0.0161f, -0.1f)), PartPose.offsetAndRotation(-3.9f, -11.8f, 0, 0, 0, -0.8709f));
        PartDefinition p67 = p65.addOrReplaceChild("co_chifre_e", CubeListBuilder.create(), PartPose.offset(3.2f, -1, 4.2f));
        p67.addOrReplaceChild("co_chifre_e_r0", CubeListBuilder.create().texOffs(54, 32).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.1f, -0.2423f, -0.1f)), PartPose.offsetAndRotation(1.6f, -3.2f, 0, 0, 0, 0.4398f));
        p67.addOrReplaceChild("co_chifre_e_r1", CubeListBuilder.create().texOffs(74, 42).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.325f, -0.0923f, -0.325f)), PartPose.offsetAndRotation(2.25f, -9.7f, 0, 0, 0, -0.252f));
        p67.addOrReplaceChild("co_chifre_e_r2", CubeListBuilder.create().texOffs(110, 102).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1, new CubeDeformation(-0.075f, -0.3292f, -0.075f)), PartPose.offsetAndRotation(2.55f, -14.5f, 0, 0, 0, 0.5049f));
        p67.addOrReplaceChild("co_chifre_e_r3", CubeListBuilder.create().texOffs(20, 76).addBox(-0.5f, -3, -0.5f, 1, 6, 1, new CubeDeformation(0, -0.2541f, 0)), PartPose.offsetAndRotation(5.1f, -7.1f, 0, 0, 0, 0.9929f));
        p67.addOrReplaceChild("co_chifre_e_r4", CubeListBuilder.create().texOffs(114, 102).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1, new CubeDeformation(-0.1f, -0.0161f, -0.1f)), PartPose.offsetAndRotation(3.9f, -11.8f, 0, 0, 0, 0.8709f));
        PartDefinition p68 = p65.addOrReplaceChild("co_arco_d", CubeListBuilder.create()
                .texOffs(62, 127).addBox(-8.5f, -5, -0.7f, 9, 2, 2, new CubeDeformation(-0.4f, -0.3f, -0.3f))
                .texOffs(84, 127).addBox(-7.5f, -1.6f, -0.7f, 8, 2, 2, new CubeDeformation(-0.4f, -0.3f, -0.3f))
                .texOffs(104, 127).addBox(-6.5f, 1.8f, -0.7f, 7, 2, 2, new CubeDeformation(-0.4f, -0.3f, -0.3f)), PartPose.offset(-1.5f, 6, 4.4f));
        p68.addOrReplaceChild("co_arco_d_r0", CubeListBuilder.create().texOffs(62, 32).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.4f, -0.1361f, -0.4f)), PartPose.offsetAndRotation(-7.7f, -3.3f, -3.4f, 1.753f, 0, 0));
        p68.addOrReplaceChild("co_arco_d_r1", CubeListBuilder.create().texOffs(70, 32).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.4f, -0.4307f, -0.4f)), PartPose.offsetAndRotation(-6.7f, 0.1f, -3.1f, 1.7682f, 0, 0));
        p68.addOrReplaceChild("co_arco_d_r2", CubeListBuilder.create().texOffs(82, 42).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.4f, -0.2243f, -0.4f)), PartPose.offsetAndRotation(-5.7f, 3.5f, -2.8f, 1.7862f, 0, 0));
        PartDefinition p69 = p65.addOrReplaceChild("co_arco_e", CubeListBuilder.create()
                .texOffs(0, 131).addBox(-0.5f, -5, -0.7f, 9, 2, 2, new CubeDeformation(-0.4f, -0.3f, -0.3f))
                .texOffs(22, 131).addBox(-0.5f, -1.6f, -0.7f, 8, 2, 2, new CubeDeformation(-0.4f, -0.3f, -0.3f))
                .texOffs(42, 131).addBox(-0.5f, 1.8f, -0.7f, 7, 2, 2, new CubeDeformation(-0.4f, -0.3f, -0.3f)), PartPose.offset(1.5f, 6, 4.4f));
        p69.addOrReplaceChild("co_arco_e_r0", CubeListBuilder.create().texOffs(78, 32).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.4f, -0.1361f, -0.4f)), PartPose.offsetAndRotation(7.7f, -3.3f, -3.4f, 1.753f, 0, 0));
        p69.addOrReplaceChild("co_arco_e_r1", CubeListBuilder.create().texOffs(86, 32).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.4f, -0.4307f, -0.4f)), PartPose.offsetAndRotation(6.7f, 0.1f, -3.1f, 1.7682f, 0, 0));
        p69.addOrReplaceChild("co_arco_e_r2", CubeListBuilder.create().texOffs(90, 42).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.4f, -0.2243f, -0.4f)), PartPose.offsetAndRotation(5.7f, 3.5f, -2.8f, 1.7862f, 0, 0));
        PartDefinition p70 = p65.addOrReplaceChild("co_fio0a", CubeListBuilder.create()
                .texOffs(98, 42).addBox(-1, -0.6f, -0.4f, 2, 8, 1, new CubeDeformation(0, -0.4f, -0.2f)), PartPose.offset(7.4f, 0.2f, 5.2f));
        PartDefinition p71 = p70.addOrReplaceChild("co_fio0b", CubeListBuilder.create()
                .texOffs(104, 42).addBox(-1, -0.6f, -0.4f, 2, 8, 1, new CubeDeformation(-0.2f, -0.4f, -0.2f)), PartPose.offset(0, 6.8f, 0.3f));
        p71.addOrReplaceChild("co_fio0c", CubeListBuilder.create()
                .texOffs(110, 42).addBox(-1, -0.6f, -0.4f, 2, 8, 1, new CubeDeformation(-0.4f, -0.4f, -0.2f)), PartPose.offset(0, 6.8f, 0.3f));
        PartDefinition p73 = p65.addOrReplaceChild("co_fio1a", CubeListBuilder.create()
                .texOffs(116, 42).addBox(-1, -0.6f, -0.4f, 2, 8, 1, new CubeDeformation(0, -0.4f, -0.2f)), PartPose.offset(3.7f, 0.2f, 5.2f));
        PartDefinition p74 = p73.addOrReplaceChild("co_fio1b", CubeListBuilder.create()
                .texOffs(122, 42).addBox(-1, -0.6f, -0.4f, 2, 8, 1, new CubeDeformation(-0.2f, -0.4f, -0.2f)), PartPose.offset(0, 6.8f, 0.3f));
        p74.addOrReplaceChild("co_fio1c", CubeListBuilder.create()
                .texOffs(0, 51).addBox(-1, -0.6f, -0.4f, 2, 8, 1, new CubeDeformation(-0.4f, -0.4f, -0.2f)), PartPose.offset(0, 6.8f, 0.3f));
        PartDefinition p76 = p65.addOrReplaceChild("co_fio2a", CubeListBuilder.create()
                .texOffs(6, 51).addBox(-1, -0.6f, -0.4f, 2, 8, 1, new CubeDeformation(0, -0.4f, -0.2f)), PartPose.offset(0, 0.2f, 5.2f));
        PartDefinition p77 = p76.addOrReplaceChild("co_fio2b", CubeListBuilder.create()
                .texOffs(12, 51).addBox(-1, -0.6f, -0.4f, 2, 8, 1, new CubeDeformation(-0.2f, -0.4f, -0.2f)), PartPose.offset(0, 6.8f, 0.3f));
        p77.addOrReplaceChild("co_fio2c", CubeListBuilder.create()
                .texOffs(18, 51).addBox(-1, -0.6f, -0.4f, 2, 8, 1, new CubeDeformation(-0.4f, -0.4f, -0.2f)), PartPose.offset(0, 6.8f, 0.3f));
        PartDefinition p79 = p65.addOrReplaceChild("co_fio3a", CubeListBuilder.create()
                .texOffs(24, 51).addBox(-1, -0.6f, -0.4f, 2, 8, 1, new CubeDeformation(0, -0.4f, -0.2f)), PartPose.offset(-3.7f, 0.2f, 5.2f));
        PartDefinition p80 = p79.addOrReplaceChild("co_fio3b", CubeListBuilder.create()
                .texOffs(30, 51).addBox(-1, -0.6f, -0.4f, 2, 8, 1, new CubeDeformation(-0.2f, -0.4f, -0.2f)), PartPose.offset(0, 6.8f, 0.3f));
        p80.addOrReplaceChild("co_fio3c", CubeListBuilder.create()
                .texOffs(36, 51).addBox(-1, -0.6f, -0.4f, 2, 8, 1, new CubeDeformation(-0.4f, -0.4f, -0.2f)), PartPose.offset(0, 6.8f, 0.3f));
        PartDefinition p82 = p65.addOrReplaceChild("co_fio4a", CubeListBuilder.create()
                .texOffs(42, 51).addBox(-1, -0.6f, -0.4f, 2, 8, 1, new CubeDeformation(0, -0.4f, -0.2f)), PartPose.offset(-7.4f, 0.2f, 5.2f));
        PartDefinition p83 = p82.addOrReplaceChild("co_fio4b", CubeListBuilder.create()
                .texOffs(48, 51).addBox(-1, -0.6f, -0.4f, 2, 8, 1, new CubeDeformation(-0.2f, -0.4f, -0.2f)), PartPose.offset(0, 6.8f, 0.3f));
        p83.addOrReplaceChild("co_fio4c", CubeListBuilder.create()
                .texOffs(54, 51).addBox(-1, -0.6f, -0.4f, 2, 8, 1, new CubeDeformation(-0.4f, -0.4f, -0.2f)), PartPose.offset(0, 6.8f, 0.3f));
        PartDefinition p85 = raiz.addOrReplaceChild("casca", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        PartDefinition p86 = p85.addOrReplaceChild("cx_tronco", CubeListBuilder.create()
                .texOffs(20, 114).addBox(-1, -3, 0.9f, 2, 3, 2, new CubeDeformation(-0.1f, -0.4f, -0.1f))
                .texOffs(72, 131).addBox(-4, -2.9f, -3.6f, 3, 2, 2, new CubeDeformation(0, -0.3f, -0.4f))
                .texOffs(82, 131).addBox(1, -2.9f, -3.6f, 3, 2, 2, new CubeDeformation(0, -0.3f, -0.4f))
                .texOffs(24, 76).addBox(-5.35f, -2.9f, -2.8f, 2, 2, 5, new CubeDeformation(-0.45f, -0.3f, 0))
                .texOffs(38, 76).addBox(3.35f, -2.9f, -2.8f, 2, 2, 5, new CubeDeformation(-0.45f, -0.3f, 0))
                .texOffs(28, 114).addBox(-1, -6, 0.9f, 2, 3, 2, new CubeDeformation(-0.1f, -0.4f, -0.1f))
                .texOffs(92, 131).addBox(-4.75f, -5.8f, -3.6f, 4, 2, 2, new CubeDeformation(-0.25f, -0.3f, -0.4f))
                .texOffs(104, 131).addBox(0.75f, -5.8f, -3.6f, 4, 2, 2, new CubeDeformation(-0.25f, -0.3f, -0.4f))
                .texOffs(52, 76).addBox(-5.85f, -5.8f, -2.8f, 2, 2, 5, new CubeDeformation(-0.45f, -0.3f, 0))
                .texOffs(66, 76).addBox(3.85f, -5.8f, -2.8f, 2, 2, 5, new CubeDeformation(-0.45f, -0.3f, 0))
                .texOffs(36, 114).addBox(-1, -9, 0.9f, 2, 3, 2, new CubeDeformation(-0.1f, -0.4f, -0.1f))
                .texOffs(116, 131).addBox(-5, -8.7f, -3.6f, 4, 2, 2, new CubeDeformation(0, -0.3f, -0.4f))
                .texOffs(0, 135).addBox(1, -8.7f, -3.6f, 4, 2, 2, new CubeDeformation(0, -0.3f, -0.4f))
                .texOffs(80, 76).addBox(-6.35f, -8.7f, -2.8f, 2, 2, 5, new CubeDeformation(-0.45f, -0.3f, 0))
                .texOffs(94, 76).addBox(4.35f, -8.7f, -2.8f, 2, 2, 5, new CubeDeformation(-0.45f, -0.3f, 0))
                .texOffs(44, 114).addBox(-1, -12, 0.9f, 2, 3, 2, new CubeDeformation(-0.1f, -0.4f, -0.1f))
                .texOffs(12, 135).addBox(-5, -11.6f, -3.6f, 4, 2, 2, new CubeDeformation(0, -0.3f, -0.4f))
                .texOffs(24, 135).addBox(1, -11.6f, -3.6f, 4, 2, 2, new CubeDeformation(0, -0.3f, -0.4f))
                .texOffs(108, 76).addBox(-6.35f, -11.6f, -2.8f, 2, 2, 5, new CubeDeformation(-0.45f, -0.3f, 0))
                .texOffs(0, 83).addBox(4.35f, -11.6f, -2.8f, 2, 2, 5, new CubeDeformation(-0.45f, -0.3f, 0))
                .texOffs(0, 108).addBox(-4, -1.1f, -1.8f, 8, 2, 4, new CubeDeformation(-0.4f, -0.1f, 0))
                .texOffs(44, 20).addBox(-0.5f, -12, -0.5f, 1, 11, 1, new CubeDeformation(-0.1f, 0, -0.1f)), PartPose.offset(0, -12, 0));
        PartDefinition p87 = p86.addOrReplaceChild("cx_cabeca", CubeListBuilder.create()
                .texOffs(60, 51).addBox(-3.5f, -7.1f, -4.2f, 7, 7, 2, new CubeDeformation(-0.1f, -0.1f, -0.2f))
                .texOffs(16, 20).addBox(-4, -7.8f, -3, 8, 6, 6, new CubeDeformation(-0.2f, -0.2f, -0.4f))
                .texOffs(60, 131).addBox(-2, -0.7f, -4, 4, 2, 2, new CubeDeformation(-0.2f, -0.3f, -0.2f))
                .texOffs(12, 139).addBox(-2.65f, -4.9f, -4.575f, 2, 2, 1, new CubeDeformation(-0.05f, -0.1f, -0.325f))
                .texOffs(18, 139).addBox(0.65f, -4.9f, -4.575f, 2, 2, 1, new CubeDeformation(-0.05f, -0.1f, -0.325f)), PartPose.offset(0, -13, 0));
        p87.addOrReplaceChild("cx_cabeca_r0", CubeListBuilder.create().texOffs(78, 51).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.35f, -0.3936f, -0.35f)), PartPose.offsetAndRotation(-4.9f, -8.8f, 0, 0, 0, -0.5791f));
        p87.addOrReplaceChild("cx_cabeca_r1", CubeListBuilder.create().texOffs(86, 51).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.35f, -0.3936f, -0.35f)), PartPose.offsetAndRotation(4.9f, -8.8f, 0, 0, 0, 0.5791f));
        PartDefinition p88 = p86.addOrReplaceChild("cx_braco_d", CubeListBuilder.create()
                .texOffs(102, 51).addBox(-3, -2, -2.5f, 4, 4, 5, new CubeDeformation(0, -0.2f, -0.1f))
                .texOffs(108, 60).addBox(-2, 0.7f, -1, 2, 6, 2, new CubeDeformation(-0.2f, -0.3f, -0.2f)), PartPose.offset(-5.6f, -11, 0));
        PartDefinition p89 = p88.addOrReplaceChild("cx_ante_d", CubeListBuilder.create()
                .texOffs(94, 51).addBox(-1, -0.7f, -1, 2, 7, 2, new CubeDeformation(-0.1f, -0.3f, 0))
                .texOffs(14, 83).addBox(-1.55f, -0.2f, -0.5f, 1, 6, 1, new CubeDeformation(-0.15f, -0.2f, -0.1f)), PartPose.offset(-1, 6, 0));
        p89.addOrReplaceChild("cx_ante_d_r0", CubeListBuilder.create().texOffs(18, 83).addBox(-0.5f, -3, -0.5f, 1, 6, 1, new CubeDeformation(-0.05f, -0.3827f, -0.05f)), PartPose.offsetAndRotation(0.3f, 8.2f, -1.2f, 0, 0, 3.0267f));
        p89.addOrReplaceChild("cx_ante_d_r1", CubeListBuilder.create().texOffs(22, 83).addBox(-0.5f, -3, -0.5f, 1, 6, 1, new CubeDeformation(-0.05f, -0.3827f, -0.05f)), PartPose.offsetAndRotation(0.3f, 8.2f, 0, 0, 0, 3.0267f));
        p89.addOrReplaceChild("cx_ante_d_r2", CubeListBuilder.create().texOffs(26, 83).addBox(-0.5f, -3, -0.5f, 1, 6, 1, new CubeDeformation(-0.05f, -0.3827f, -0.05f)), PartPose.offsetAndRotation(0.3f, 8.2f, 1.2f, 0, 0, 3.0267f));
        PartDefinition p90 = p86.addOrReplaceChild("cx_braco_e", CubeListBuilder.create()
                .texOffs(0, 60).addBox(-1, -2, -2.5f, 4, 4, 5, new CubeDeformation(0, -0.2f, -0.1f))
                .texOffs(116, 60).addBox(0, 0.7f, -1, 2, 6, 2, new CubeDeformation(-0.2f, -0.3f, -0.2f)), PartPose.offset(5.6f, -11, 0));
        PartDefinition p91 = p90.addOrReplaceChild("cx_ante_e", CubeListBuilder.create()
                .texOffs(120, 51).addBox(-1, -0.7f, -1, 2, 7, 2, new CubeDeformation(-0.1f, -0.3f, 0))
                .texOffs(30, 83).addBox(0.55f, -0.2f, -0.5f, 1, 6, 1, new CubeDeformation(-0.15f, -0.2f, -0.1f)), PartPose.offset(1, 6, 0));
        p91.addOrReplaceChild("cx_ante_e_r0", CubeListBuilder.create().texOffs(34, 83).addBox(-0.5f, -3, -0.5f, 1, 6, 1, new CubeDeformation(-0.05f, -0.3827f, -0.05f)), PartPose.offsetAndRotation(-0.3f, 8.2f, -1.2f, 0, 0, -3.0267f));
        p91.addOrReplaceChild("cx_ante_e_r1", CubeListBuilder.create().texOffs(38, 83).addBox(-0.5f, -3, -0.5f, 1, 6, 1, new CubeDeformation(-0.05f, -0.3827f, -0.05f)), PartPose.offsetAndRotation(-0.3f, 8.2f, 0, 0, 0, -3.0267f));
        p91.addOrReplaceChild("cx_ante_e_r2", CubeListBuilder.create().texOffs(42, 83).addBox(-0.5f, -3, -0.5f, 1, 6, 1, new CubeDeformation(-0.05f, -0.3827f, -0.05f)), PartPose.offsetAndRotation(-0.3f, 8.2f, 1.2f, 0, 0, -3.0267f));
        p85.addOrReplaceChild("cx_perna_d", CubeListBuilder.create()
                .texOffs(18, 60).addBox(-1, -0.6f, -1, 2, 7, 2, new CubeDeformation(-0.1f, -0.4f, -0.1f))
                .texOffs(26, 60).addBox(-1.5f, 5, -2.35f, 3, 7, 2, new CubeDeformation(-0.1f, 0, -0.35f))
                .texOffs(46, 83).addBox(-1.5f, 10.25f, -3.4f, 3, 2, 5, new CubeDeformation(-0.2f, -0.25f, 0)), PartPose.offset(-2, -12, 0));
        p85.addOrReplaceChild("cx_perna_e", CubeListBuilder.create()
                .texOffs(36, 60).addBox(-1, -0.6f, -1, 2, 7, 2, new CubeDeformation(-0.1f, -0.4f, -0.1f))
                .texOffs(44, 60).addBox(-1.5f, 5, -2.35f, 3, 7, 2, new CubeDeformation(-0.1f, 0, -0.35f))
                .texOffs(62, 83).addBox(-1.5f, 10.25f, -3.4f, 3, 2, 5, new CubeDeformation(-0.2f, -0.25f, 0)), PartPose.offset(2, -12, 0));
        return LayerDefinition.create(malha, 128, 256);
    }

    public static final AnimationDefinition MEMBROS_NASCE = AnimationDefinition.Builder.withLength(0.6f)
            .addAnimation("membros", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.15f, 1.15f, 1.15f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 50, -75), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 20, 22), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 0, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -50, 75), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, -20, -22), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 0, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(95, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(95, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_ante_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(95, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(95, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(80, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(80, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(80, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(80, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition MEMBROS_RESPIRA = AnimationDefinition.Builder.withLength(2.4f).looping()
            .addAnimation("mb_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 4, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, -4, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(-7, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_ante_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(-7, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.9f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition MEMBROS_GOLPE_D = AnimationDefinition.Builder.withLength(0.8f)
            .addAnimation("mb_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 34, 26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, -58, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, -62, -18), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 8, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-52, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_ante_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.75f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(62, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("membros", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, -14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, -12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition MEMBROS_GOLPE_E = AnimationDefinition.Builder.withLength(0.8f)
            .addAnimation("mb_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, -34, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 58, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 62, 18), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, -8, -10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_ante_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-52, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_ante_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.75f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mb_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(62, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("membros", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, -10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition COSTELAS_D = AnimationDefinition.Builder.withLength(0.5f)
            .addAnimation("cost0_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.06f, KeyframeAnimations.degreeVec(0, 95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.16f, KeyframeAnimations.degreeVec(0, -13, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.24f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost0_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.4f, 0.8f, 0.4f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.16f, KeyframeAnimations.scaleVec(1.32f, 1.1f, 1.32f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1.24f, 1.08f, 1.24f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost0c_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.27f, KeyframeAnimations.degreeVec(0, -8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost0_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.degreeVec(0, -88, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, -82, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost0_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost1_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.11f, KeyframeAnimations.degreeVec(0, 95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.21f, KeyframeAnimations.degreeVec(0, -13, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.29f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost1_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.4f, 0.8f, 0.4f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.21f, KeyframeAnimations.scaleVec(1.32f, 1.1f, 1.32f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1.24f, 1.08f, 1.24f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost1c_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.32f, KeyframeAnimations.degreeVec(0, -8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost1_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.degreeVec(0, -88, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, -82, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost1_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost2_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.16f, KeyframeAnimations.degreeVec(0, 95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.26f, KeyframeAnimations.degreeVec(0, -13, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.34f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost2_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.4f, 0.8f, 0.4f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.26f, KeyframeAnimations.scaleVec(1.32f, 1.1f, 1.32f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1.24f, 1.08f, 1.24f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost2c_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.37f, KeyframeAnimations.degreeVec(0, -8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost2_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.degreeVec(0, -88, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, -82, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost2_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost3_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.21f, KeyframeAnimations.degreeVec(0, 95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.31f, KeyframeAnimations.degreeVec(0, -13, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.39f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost3_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.4f, 0.8f, 0.4f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.31f, KeyframeAnimations.scaleVec(1.32f, 1.1f, 1.32f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1.24f, 1.08f, 1.24f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost3c_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.42f, KeyframeAnimations.degreeVec(0, -8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost3_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.degreeVec(0, -88, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, -82, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost3_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition COSTELAS_APARA_D = AnimationDefinition.Builder.withLength(0.45f)
            .addAnimation("cost_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.05f, KeyframeAnimations.degreeVec(0, 20, 7), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.14f, KeyframeAnimations.degreeVec(0, -7, -2), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.28f, KeyframeAnimations.degreeVec(0, 3, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("cost_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.05f, KeyframeAnimations.scaleVec(0.88f, 1, 0.92f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.16f, KeyframeAnimations.scaleVec(1.07f, 1, 1.05f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR))).build();

    public static final AnimationDefinition COSTELAS_E = AnimationDefinition.Builder.withLength(0.5f)
            .addAnimation("cost0_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.06f, KeyframeAnimations.degreeVec(0, -95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.16f, KeyframeAnimations.degreeVec(0, 13, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.24f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost0_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.4f, 0.8f, 0.4f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.16f, KeyframeAnimations.scaleVec(1.32f, 1.1f, 1.32f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1.24f, 1.08f, 1.24f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost0c_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, -70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.27f, KeyframeAnimations.degreeVec(0, 8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost0_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.degreeVec(0, 88, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 82, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost0_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost1_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.11f, KeyframeAnimations.degreeVec(0, -95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.21f, KeyframeAnimations.degreeVec(0, 13, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.29f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost1_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.4f, 0.8f, 0.4f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.21f, KeyframeAnimations.scaleVec(1.32f, 1.1f, 1.32f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1.24f, 1.08f, 1.24f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost1c_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, -70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.32f, KeyframeAnimations.degreeVec(0, 8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost1_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.degreeVec(0, 88, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 82, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost1_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost2_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.16f, KeyframeAnimations.degreeVec(0, -95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.26f, KeyframeAnimations.degreeVec(0, 13, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.34f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost2_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.4f, 0.8f, 0.4f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.26f, KeyframeAnimations.scaleVec(1.32f, 1.1f, 1.32f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1.24f, 1.08f, 1.24f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost2c_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, -70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.37f, KeyframeAnimations.degreeVec(0, 8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost2_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.degreeVec(0, 88, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 82, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost2_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost3_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.21f, KeyframeAnimations.degreeVec(0, -95, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.31f, KeyframeAnimations.degreeVec(0, 13, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.39f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost3_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.4f, 0.8f, 0.4f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.31f, KeyframeAnimations.scaleVec(1.32f, 1.1f, 1.32f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1.24f, 1.08f, 1.24f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost3c_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, -70, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.42f, KeyframeAnimations.degreeVec(0, 8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost3_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.degreeVec(0, 88, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 82, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost3_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(0.62f, 0.8f, 0.62f), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition COSTELAS_APARA_E = AnimationDefinition.Builder.withLength(0.45f)
            .addAnimation("cost_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.05f, KeyframeAnimations.degreeVec(0, -20, -7), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.14f, KeyframeAnimations.degreeVec(0, 7, 2), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.28f, KeyframeAnimations.degreeVec(0, -3, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("cost_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.05f, KeyframeAnimations.scaleVec(0.88f, 1, 0.92f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.16f, KeyframeAnimations.scaleVec(1.07f, 1, 1.05f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR))).build();

    public static final AnimationDefinition COSTELAS_FECHA = AnimationDefinition.Builder.withLength(0.7f)
            .addAnimation("cost0_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.08f, KeyframeAnimations.degreeVec(0, 46, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.degreeVec(0, -40, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, -36, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 80, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost0_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1.2f, 1.1f, 1.2f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.scaleVec(1.4f, 1.15f, 1.75f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1.35f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost0_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.08f, KeyframeAnimations.degreeVec(0, -46, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.degreeVec(0, 40, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 36, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, -80, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost0_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1.2f, 1.1f, 1.2f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.scaleVec(1.4f, 1.15f, 1.75f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1.35f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost1_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.08f, KeyframeAnimations.degreeVec(0, 46, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.degreeVec(0, -40, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, -36, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 80, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost1_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1.2f, 1.1f, 1.2f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.scaleVec(1.4f, 1.15f, 1.75f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1.35f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost1_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.08f, KeyframeAnimations.degreeVec(0, -46, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.degreeVec(0, 40, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 36, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, -80, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost1_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1.2f, 1.1f, 1.2f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.scaleVec(1.4f, 1.15f, 1.75f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1.35f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost2_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.08f, KeyframeAnimations.degreeVec(0, 46, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.degreeVec(0, -40, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, -36, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 80, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost2_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1.2f, 1.1f, 1.2f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.scaleVec(1.4f, 1.15f, 1.75f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1.35f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost2_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.08f, KeyframeAnimations.degreeVec(0, -46, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.degreeVec(0, 40, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 36, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, -80, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost2_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1.2f, 1.1f, 1.2f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.scaleVec(1.4f, 1.15f, 1.75f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1.35f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost3_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.08f, KeyframeAnimations.degreeVec(0, 46, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.degreeVec(0, -40, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, -36, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 80, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost3_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1.2f, 1.1f, 1.2f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.scaleVec(1.4f, 1.15f, 1.75f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1.35f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost3_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.08f, KeyframeAnimations.degreeVec(0, -46, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.degreeVec(0, 40, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 36, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, -80, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cost3_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1.2f, 1.1f, 1.2f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.17f, KeyframeAnimations.scaleVec(1.4f, 1.15f, 1.75f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1.35f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition PREDADOR_NASCE = AnimationDefinition.Builder.withLength(0.7f)
            .addAnimation("predador", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.3f, 0.3f, 0.05f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.scaleVec(1.05f, 1.08f, 1.25f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pr_cauda0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-22, 26, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(6, -18, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pr_cauda1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-22, 26, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(6, -18, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pr_cauda2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-22, 26, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(6, -18, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pr_cauda3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-22, 26, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(6, -18, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pr_cauda4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-22, 26, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(6, -18, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition PREDADOR_RESPIRA = AnimationDefinition.Builder.withLength(2).looping()
            .addAnimation("pr_cauda0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -11, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.12f, KeyframeAnimations.degreeVec(2, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 11, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.12f, KeyframeAnimations.degreeVec(-2, 4, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, -11, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pr_cauda1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -11, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.37f, KeyframeAnimations.degreeVec(2, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 11, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.32f, KeyframeAnimations.degreeVec(-2, 4, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, -11, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pr_cauda2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -11, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.62f, KeyframeAnimations.degreeVec(2, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 11, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.52f, KeyframeAnimations.degreeVec(-2, 4, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, -11, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pr_cauda3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -11, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.87f, KeyframeAnimations.degreeVec(2, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 11, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.72f, KeyframeAnimations.degreeVec(-2, 4, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, -11, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pr_cauda4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -11, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.12f, KeyframeAnimations.degreeVec(2, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 11, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.12f, KeyframeAnimations.degreeVec(-2, 4, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, -11, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pr_pa_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 5, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pr_pa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, -5, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition GARRA_NASCE = AnimationDefinition.Builder.withLength(0.45f)
            .addAnimation("pr_ante", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.6f, 0.3f, 0.6f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.12f, 1, 1.12f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("pr_garras", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, 16), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("pr_garras", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.5f, 0.02f, 0.5f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(0.8f, 0.25f, 0.8f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(1.05f, 1.22f, 1.05f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("pr_braco", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.6f, 0.4f, 0.6f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.1f, 1, 1.1f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR))).build();

    public static final AnimationDefinition CARAPACA_NASCE = AnimationDefinition.Builder.withLength(0.55f)
            .addAnimation("ca_peito0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.21f, KeyframeAnimations.degreeVec(-70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.39f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_peito0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.21f, KeyframeAnimations.scaleVec(0.7f, 0.7f, 0.7f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(1.06f, 1.06f, 1.1f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_dorso0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.21f, KeyframeAnimations.degreeVec(70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.39f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_dorso0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.21f, KeyframeAnimations.scaleVec(0.7f, 0.7f, 0.7f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(1.06f, 1.06f, 1.1f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_lamina0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 65), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.29f, KeyframeAnimations.degreeVec(0, 0, 65), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.37f, KeyframeAnimations.degreeVec(0, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_lamina0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.29f, KeyframeAnimations.scaleVec(0.8f, 0.8f, 0.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.37f, KeyframeAnimations.scaleVec(1.05f, 1.05f, 1.05f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_peito1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.13f, KeyframeAnimations.degreeVec(-70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.degreeVec(9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.31f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_peito1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.13f, KeyframeAnimations.scaleVec(0.7f, 0.7f, 0.7f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.scaleVec(1.06f, 1.06f, 1.1f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_dorso1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.13f, KeyframeAnimations.degreeVec(70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.degreeVec(-9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.31f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_dorso1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.13f, KeyframeAnimations.scaleVec(0.7f, 0.7f, 0.7f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22f, KeyframeAnimations.scaleVec(1.06f, 1.06f, 1.1f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_lamina1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 65), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.21f, KeyframeAnimations.degreeVec(0, 0, 65), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.29f, KeyframeAnimations.degreeVec(0, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_lamina1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.21f, KeyframeAnimations.scaleVec(0.8f, 0.8f, 0.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.29f, KeyframeAnimations.scaleVec(1.05f, 1.05f, 1.05f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_peito2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.05f, KeyframeAnimations.degreeVec(-70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.14f, KeyframeAnimations.degreeVec(9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.23f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_peito2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.05f, KeyframeAnimations.scaleVec(0.7f, 0.7f, 0.7f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.14f, KeyframeAnimations.scaleVec(1.06f, 1.06f, 1.1f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_dorso2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.05f, KeyframeAnimations.degreeVec(70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.14f, KeyframeAnimations.degreeVec(-9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.23f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_dorso2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.05f, KeyframeAnimations.scaleVec(0.7f, 0.7f, 0.7f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.14f, KeyframeAnimations.scaleVec(1.06f, 1.06f, 1.1f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_lamina2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 65), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.13f, KeyframeAnimations.degreeVec(0, 0, 65), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.21f, KeyframeAnimations.degreeVec(0, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_lamina2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.05f, 0.05f, 0.05f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.13f, KeyframeAnimations.scaleVec(0.8f, 0.8f, 0.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.21f, KeyframeAnimations.scaleVec(1.05f, 1.05f, 1.05f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_ante", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.6f, 0.05f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(0.8f, 0.5f, 0.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1.08f, 1.05f, 1.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition CARAPACA_RESPIRA = AnimationDefinition.Builder.withLength(2.8f).looping()
            .addAnimation("ca_peito0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-4, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_peito1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(-4, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_peito2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(-4, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_dorso0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(4, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_dorso1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(4, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ca_dorso2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(4, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition ANCESTRAL_NASCE = AnimationDefinition.Builder.withLength(0.9f)
            .addAnimation("fera", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.1f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("casco", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(1.1f, 0.7f, 1.1f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1, 1.08f, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fe_asa_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 60, -80), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 40, -50), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, -12, 22), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fe_asa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -60, 80), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, -40, 50), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 12, -22), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cs_torre_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -60), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 9), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cs_torre_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 60), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, -9), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition ANCESTRAL_RESPIRA = AnimationDefinition.Builder.withLength(2.6f).looping()
            .addAnimation("fe_asa_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 9, 7), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("fe_asa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, -9, -7), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cs_torre_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cs_torre_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition CORTEJO_NASCE = AnimationDefinition.Builder.withLength(1.2f)
            .addAnimation("cortejo", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(1, 1.12f, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_chifre_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -100), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, -100), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, -70), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_chifre_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 100), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, 100), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 70), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_arco_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 80, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 80, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, -14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_arco_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -80, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, -80, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition CORTEJO_RESPIRA = AnimationDefinition.Builder.withLength(3.2f).looping()
            .addAnimation("co_fio0a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(5, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(11, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_fio0b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(5, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(11, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_fio0c", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(5, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(11, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_fio1a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(5, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.1f, KeyframeAnimations.degreeVec(11, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_fio1b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(5, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(11, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_fio1c", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(5, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.5f, KeyframeAnimations.degreeVec(11, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_fio2a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(5, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(11, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_fio2b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(5, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(11, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_fio2c", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(5, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(11, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_fio3a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(5, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(11, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_fio3b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(5, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.5f, KeyframeAnimations.degreeVec(11, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_fio3c", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(5, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.7f, KeyframeAnimations.degreeVec(11, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_fio4a", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(5, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(11, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_fio4b", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.15f, KeyframeAnimations.degreeVec(17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(5, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(11, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_fio4c", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(5, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.8f, KeyframeAnimations.degreeVec(11, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(6, 0, -3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_arco_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("co_arco_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, -8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition CASCA_NASCE = AnimationDefinition.Builder.withLength(0.7f)
            .addAnimation("casca", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 0.05f, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(1, 1.1f, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_tronco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(28, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(-5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(-8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition CASCA_ESPERA = AnimationDefinition.Builder.withLength(3).looping()
            .addAnimation("cx_tronco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(8, 3, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3, KeyframeAnimations.degreeVec(5, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(9, 0, 4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(9, 0, 4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(4, 10, -5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(4, 10, -5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(9, 0, 4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3, KeyframeAnimations.degreeVec(9, 0, 4), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_braco_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-28, 0, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(-34, 0, 13), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3, KeyframeAnimations.degreeVec(-28, 0, 10), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-46, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(-40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3, KeyframeAnimations.degreeVec(-46, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_braco_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(10, 0, -10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3, KeyframeAnimations.degreeVec(6, 0, -8), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_perna_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3, KeyframeAnimations.degreeVec(9, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_perna_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3, KeyframeAnimations.degreeVec(-9, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition CASCA_GOLPE = AnimationDefinition.Builder.withLength(0.8f)
            .addAnimation("cx_tronco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(-14, 34, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(30, -42, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(34, -46, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_braco_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(-165, 0, 24), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-52, -30, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(-40, -36, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_braco_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(-40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(40, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(44, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_perna_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(22, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_perna_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(-18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-22, 20, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition CASCA_CAI = AnimationDefinition.Builder.withLength(1.1f)
            .addAnimation("casca", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.scaleVec(0.7f, 0.05f, 0.7f), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_tronco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(30, 0, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(86, 0, 12), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(90, 0, 12), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_tronco", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.posVec(0, -3, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.posVec(0, -9.5f, -2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.posVec(0, -10, -2), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(60, 30, 20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(70, 40, 20), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_cabeca", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.posVec(3, 0, -5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.posVec(4, 0, -7), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_braco_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-28, 0, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-80, 0, 60), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(-80, 0, 80), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_braco_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-60, 0, -70), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(-60, 0, -85), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_perna_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-50, 0, 24), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(-80, 0, 30), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cx_perna_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(40, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(70, 0, -26), AnimationChannel.Interpolations.CATMULLROM))).build();
}
