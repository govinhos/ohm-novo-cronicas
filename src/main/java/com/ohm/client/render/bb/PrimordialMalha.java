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

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/nhar_primordial.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class PrimordialMalha {
    private PrimordialMalha() {}

    public static LayerDefinition create() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        raiz.addOrReplaceChild("raiz", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        PartDefinition p2 = raiz.addOrReplaceChild("profana", CubeListBuilder.create()
                .texOffs(16, 108).addBox(-2, 0.5f, 2.3f, 4, 2, 3, new CubeDeformation(-0.3f, -0.1f, -0.4f))
                .texOffs(34, 108).addBox(-2, 2.9f, 2.3f, 4, 2, 3, new CubeDeformation(-0.3f, -0.1f, -0.4f))
                .texOffs(48, 108).addBox(-2, 5.3f, 2.3f, 4, 2, 3, new CubeDeformation(-0.3f, -0.1f, -0.4f))
                .texOffs(62, 108).addBox(-2, 7.7f, 2.3f, 4, 2, 3, new CubeDeformation(-0.3f, -0.1f, -0.4f))
                .texOffs(76, 108).addBox(-2, 10.1f, 2.3f, 4, 2, 3, new CubeDeformation(-0.3f, -0.1f, -0.4f))
                .texOffs(124, 22).addBox(-0.5f, 0.2f, 4.5f, 1, 11, 1, new CubeDeformation(-0.1f, -0.2f, -0.1f)), PartPose.offset(0, 0, 0));
        p2.addOrReplaceChild("profana_r0", CubeListBuilder.create().texOffs(30, 108).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(0, -0.4348f, 0)), PartPose.offsetAndRotation(0, 0.7f, 6, -1.1071f, 0, 0));
        p2.addOrReplaceChild("profana_r1", CubeListBuilder.create().texOffs(80, 119).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(0, -0.1108f, 0)), PartPose.offsetAndRotation(0, 3.1f, 5.8f, -1.0427f, 0, 0));
        p2.addOrReplaceChild("profana_r2", CubeListBuilder.create().texOffs(84, 119).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(0, -0.2793f, 0)), PartPose.offsetAndRotation(0, 5.5f, 5.6f, -0.9601f, 0, 0));
        p2.addOrReplaceChild("profana_r3", CubeListBuilder.create().texOffs(88, 119).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(0, -0.437f, 0)), PartPose.offsetAndRotation(0, 7.9f, 5.4f, -0.8519f, 0, 0));
        p2.addOrReplaceChild("profana_r4", CubeListBuilder.create().texOffs(68, 128).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(0, -0.078f, 0)), PartPose.offsetAndRotation(0, 10.3f, 5.2f, -0.7086f, 0, 0));
        PartDefinition p3 = p2.addOrReplaceChild("sp_ombro_d", CubeListBuilder.create()
                .texOffs(16, 77).addBox(-2, -2, -2, 4, 4, 4, new CubeDeformation(-0.215f, -0.215f, -0.215f)), PartPose.offset(-2.6f, 1.4f, 4.2f));
        p3.addOrReplaceChild("sp_ombro_d_r0", CubeListBuilder.create().texOffs(112, 0).addBox(-1.5f, -5.5f, -1.5f, 3, 11, 3, new CubeDeformation(-0.45f, -0.0438f, -0.45f)), PartPose.offsetAndRotation(-4.1f, -3.6f, 0, 0, 0, -0.8503f));
        p3.addOrReplaceChild("sp_ombro_d_r1", CubeListBuilder.create().texOffs(4, 36).addBox(-1, -5, -1, 2, 10, 2, new CubeDeformation(-0.475f, -0.0503f, -0.475f)), PartPose.offsetAndRotation(-3.9f, -2.2f, 0, 0, 0, -0.7854f));
        PartDefinition p4 = p3.addOrReplaceChild("sp_ante_d", CubeListBuilder.create()
                .texOffs(0, 77).addBox(-2, -2, -2, 4, 4, 4, new CubeDeformation(-0.32f, -0.32f, -0.32f)), PartPose.offset(-8.2f, -7.2f, 0));
        p4.addOrReplaceChild("sp_ante_d_r0", CubeListBuilder.create().texOffs(24, 93).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.37f, -0.0241f, -0.37f)), PartPose.offsetAndRotation(0, -1.7f, 1.8f, -0.814f, 0, 0));
        p4.addOrReplaceChild("sp_ante_d_r1", CubeListBuilder.create().texOffs(80, 0).addBox(-1, -6.5f, -1, 2, 13, 2, new CubeDeformation(-0.181f, -0.0154f, -0.181f)), PartPose.offsetAndRotation(0.4f, 2.9f, -5.8f, 2.0345f, 0, 0));
        p4.addOrReplaceChild("sp_ante_d_r2", CubeListBuilder.create().texOffs(88, 0).addBox(-1, -6.5f, -1, 2, 13, 2, new CubeDeformation(-0.4225f, -0.4172f, -0.4225f)), PartPose.offsetAndRotation(-1, 3.5f, -6, 2.0492f, 0, 0));
        p4.addOrReplaceChild("sp_ante_d_r3", CubeListBuilder.create().texOffs(0, 36).addBox(-0.5f, -5.5f, -0.5f, 1, 11, 1, new CubeDeformation(-0.08f, -0.088f, -0.08f)), PartPose.offsetAndRotation(-0.3f, 4.1f, -6.4f, 2.0509f, 0, 0));
        PartDefinition p5 = p4.addOrReplaceChild("sp_garra_d", CubeListBuilder.create()
                .texOffs(104, 68).addBox(-2, -1.8f, -2.4f, 4, 4, 4, new CubeDeformation(-0.425f, -0.425f, -0.425f)), PartPose.offset(0, 5.8f, -11.6f));
        p5.addOrReplaceChild("sp_garra_d_r0", CubeListBuilder.create().texOffs(90, 108).addBox(-1, -1.5f, -1, 2, 3, 2, new CubeDeformation(-0.475f, -0.3457f, -0.475f)), PartPose.offsetAndRotation(1.4f, 0.35f, -1.9f, 1.8788f, 0, 0));
        p5.addOrReplaceChild("sp_garra_d_r1", CubeListBuilder.create().texOffs(98, 108).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.08f, -0.2507f, -0.08f)), PartPose.offsetAndRotation(1.4f, 2.1f, -3.7f, 2.6012f, 0, 0));
        p5.addOrReplaceChild("sp_garra_d_r2", CubeListBuilder.create().texOffs(72, 128).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.269f, -0.1441f, -0.269f)), PartPose.offsetAndRotation(1.4f, 4.15f, -4.6f, 3.0245f, 0, 0));
        p5.addOrReplaceChild("sp_garra_d_r3", CubeListBuilder.create().texOffs(102, 108).addBox(-1, -1.5f, -1, 2, 3, 2, new CubeDeformation(-0.475f, -0.1152f, -0.475f)), PartPose.offsetAndRotation(0, 0.4025f, -2.125f, 1.8658f, 0, 0));
        p5.addOrReplaceChild("sp_garra_d_r4", CubeListBuilder.create().texOffs(24, 101).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1, new CubeDeformation(-0.08f, -0.4883f, -0.08f)), PartPose.offsetAndRotation(0, 2.415f, -4.255f, 2.6012f, 0, 0));
        p5.addOrReplaceChild("sp_garra_d_r5", CubeListBuilder.create().texOffs(76, 128).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.269f, -0.0158f, -0.269f)), PartPose.offsetAndRotation(0, 4.7725f, -5.29f, 3.0245f, 0, 0));
        p5.addOrReplaceChild("sp_garra_d_r6", CubeListBuilder.create().texOffs(110, 108).addBox(-1, -1.5f, -1, 2, 3, 2, new CubeDeformation(-0.475f, -0.3457f, -0.475f)), PartPose.offsetAndRotation(-1.4f, 0.35f, -1.9f, 1.8788f, 0, 0));
        p5.addOrReplaceChild("sp_garra_d_r7", CubeListBuilder.create().texOffs(118, 108).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.08f, -0.2507f, -0.08f)), PartPose.offsetAndRotation(-1.4f, 2.1f, -3.7f, 2.6012f, 0, 0));
        p5.addOrReplaceChild("sp_garra_d_r8", CubeListBuilder.create().texOffs(80, 128).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.269f, -0.1441f, -0.269f)), PartPose.offsetAndRotation(-1.4f, 4.15f, -4.6f, 3.0245f, 0, 0));
        PartDefinition p6 = p2.addOrReplaceChild("sp_ombro_e", CubeListBuilder.create()
                .texOffs(64, 77).addBox(-2, -2, -2, 4, 4, 4, new CubeDeformation(-0.215f, -0.215f, -0.215f)), PartPose.offset(2.6f, 1.4f, 4.2f));
        p6.addOrReplaceChild("sp_ombro_e_r0", CubeListBuilder.create().texOffs(0, 22).addBox(-1.5f, -5.5f, -1.5f, 3, 11, 3, new CubeDeformation(-0.45f, -0.0438f, -0.45f)), PartPose.offsetAndRotation(4.1f, -3.6f, 0, 0, 0, 0.8503f));
        p6.addOrReplaceChild("sp_ombro_e_r1", CubeListBuilder.create().texOffs(16, 36).addBox(-1, -5, -1, 2, 10, 2, new CubeDeformation(-0.475f, -0.0503f, -0.475f)), PartPose.offsetAndRotation(3.9f, -2.2f, 0, 0, 0, 0.7854f));
        PartDefinition p7 = p6.addOrReplaceChild("sp_ante_e", CubeListBuilder.create()
                .texOffs(48, 77).addBox(-2, -2, -2, 4, 4, 4, new CubeDeformation(-0.32f, -0.32f, -0.32f)), PartPose.offset(8.2f, -7.2f, 0));
        p7.addOrReplaceChild("sp_ante_e_r0", CubeListBuilder.create().texOffs(32, 93).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.37f, -0.0241f, -0.37f)), PartPose.offsetAndRotation(0, -1.7f, 1.8f, -0.814f, 0, 0));
        p7.addOrReplaceChild("sp_ante_e_r1", CubeListBuilder.create().texOffs(96, 0).addBox(-1, -6.5f, -1, 2, 13, 2, new CubeDeformation(-0.181f, -0.0154f, -0.181f)), PartPose.offsetAndRotation(-0.4f, 2.9f, -5.8f, 2.0345f, 0, 0));
        p7.addOrReplaceChild("sp_ante_e_r2", CubeListBuilder.create().texOffs(104, 0).addBox(-1, -6.5f, -1, 2, 13, 2, new CubeDeformation(-0.4225f, -0.4172f, -0.4225f)), PartPose.offsetAndRotation(1, 3.5f, -6, 2.0492f, 0, 0));
        p7.addOrReplaceChild("sp_ante_e_r3", CubeListBuilder.create().texOffs(12, 36).addBox(-0.5f, -5.5f, -0.5f, 1, 11, 1, new CubeDeformation(-0.08f, -0.088f, -0.08f)), PartPose.offsetAndRotation(0.3f, 4.1f, -6.4f, 2.0509f, 0, 0));
        PartDefinition p8 = p7.addOrReplaceChild("sp_garra_e", CubeListBuilder.create()
                .texOffs(32, 77).addBox(-2, -1.8f, -2.4f, 4, 4, 4, new CubeDeformation(-0.425f, -0.425f, -0.425f)), PartPose.offset(0, 5.8f, -11.6f));
        p8.addOrReplaceChild("sp_garra_e_r0", CubeListBuilder.create().texOffs(0, 114).addBox(-1, -1.5f, -1, 2, 3, 2, new CubeDeformation(-0.475f, -0.3457f, -0.475f)), PartPose.offsetAndRotation(-1.4f, 0.35f, -1.9f, 1.8788f, 0, 0));
        p8.addOrReplaceChild("sp_garra_e_r1", CubeListBuilder.create().texOffs(8, 114).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.08f, -0.2507f, -0.08f)), PartPose.offsetAndRotation(-1.4f, 2.1f, -3.7f, 2.6012f, 0, 0));
        p8.addOrReplaceChild("sp_garra_e_r2", CubeListBuilder.create().texOffs(84, 128).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.269f, -0.1441f, -0.269f)), PartPose.offsetAndRotation(-1.4f, 4.15f, -4.6f, 3.0245f, 0, 0));
        p8.addOrReplaceChild("sp_garra_e_r3", CubeListBuilder.create().texOffs(12, 114).addBox(-1, -1.5f, -1, 2, 3, 2, new CubeDeformation(-0.475f, -0.1152f, -0.475f)), PartPose.offsetAndRotation(0, 0.4025f, -2.125f, 1.8658f, 0, 0));
        p8.addOrReplaceChild("sp_garra_e_r4", CubeListBuilder.create().texOffs(28, 101).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1, new CubeDeformation(-0.08f, -0.4883f, -0.08f)), PartPose.offsetAndRotation(0, 2.415f, -4.255f, 2.6012f, 0, 0));
        p8.addOrReplaceChild("sp_garra_e_r5", CubeListBuilder.create().texOffs(88, 128).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.269f, -0.0158f, -0.269f)), PartPose.offsetAndRotation(0, 4.7725f, -5.29f, 3.0245f, 0, 0));
        p8.addOrReplaceChild("sp_garra_e_r6", CubeListBuilder.create().texOffs(20, 114).addBox(-1, -1.5f, -1, 2, 3, 2, new CubeDeformation(-0.475f, -0.3457f, -0.475f)), PartPose.offsetAndRotation(1.4f, 0.35f, -1.9f, 1.8788f, 0, 0));
        p8.addOrReplaceChild("sp_garra_e_r7", CubeListBuilder.create().texOffs(28, 114).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.08f, -0.2507f, -0.08f)), PartPose.offsetAndRotation(1.4f, 2.1f, -3.7f, 2.6012f, 0, 0));
        p8.addOrReplaceChild("sp_garra_e_r8", CubeListBuilder.create().texOffs(92, 128).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.269f, -0.1441f, -0.269f)), PartPose.offsetAndRotation(1.4f, 4.15f, -4.6f, 3.0245f, 0, 0));
        PartDefinition p9 = p2.addOrReplaceChild("if_ombro_d", CubeListBuilder.create()
                .texOffs(80, 77).addBox(-2, -2, -2, 4, 4, 4, new CubeDeformation(-0.47f, -0.47f, -0.47f)), PartPose.offset(-2.6f, 8.4f, 4.2f));
        p9.addOrReplaceChild("if_ombro_d_r0", CubeListBuilder.create().texOffs(92, 36).addBox(-1, -4.5f, -1, 2, 9, 2, new CubeDeformation(-0.1f, -0.4183f, -0.1f)), PartPose.offsetAndRotation(-3.5f, 2.1f, 0, 0, 0, -2.1112f));
        p9.addOrReplaceChild("if_ombro_d_r1", CubeListBuilder.create().texOffs(120, 58).addBox(-0.5f, -4, -0.5f, 1, 8, 1, new CubeDeformation(-0.05f, -0.3599f, -0.05f)), PartPose.offsetAndRotation(-3.3f, 3.5f, 0, 0, 0, -2.2197f));
        PartDefinition p10 = p9.addOrReplaceChild("if_ante_d", CubeListBuilder.create()
                .texOffs(44, 101).addBox(-1.5f, -1.5f, -1.5f, 3, 3, 3, new CubeDeformation(-0.06f, -0.06f, -0.06f)), PartPose.offset(-7, 4.2f, 0));
        p10.addOrReplaceChild("if_ante_d_r0", CubeListBuilder.create().texOffs(40, 93).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.46f, -0.0241f, -0.46f)), PartPose.offsetAndRotation(0, -1.7f, 1.8f, -0.814f, 0, 0));
        p10.addOrReplaceChild("if_ante_d_r1", CubeListBuilder.create().texOffs(12, 22).addBox(-1, -6, -1, 2, 12, 2, new CubeDeformation(-0.298f, -0.4891f, -0.298f)), PartPose.offsetAndRotation(0.4f, -1.1f, -5.4f, 1.3699f, 0, 0));
        p10.addOrReplaceChild("if_ante_d_r2", CubeListBuilder.create().texOffs(24, 36).addBox(-0.5f, -5.5f, -0.5f, 1, 11, 1, new CubeDeformation(-0.005f, -0.358f, -0.005f)), PartPose.offsetAndRotation(-1, -0.5f, -5.6f, 1.3352f, 0, 0));
        p10.addOrReplaceChild("if_ante_d_r3", CubeListBuilder.create().texOffs(88, 36).addBox(-0.5f, -5, -0.5f, 1, 10, 1, new CubeDeformation(-0.14f, -0.3513f, -0.14f)), PartPose.offsetAndRotation(-0.3f, 0.1f, -6, 1.2423f, 0, 0));
        PartDefinition p11 = p10.addOrReplaceChild("if_garra_d", CubeListBuilder.create()
                .texOffs(32, 101).addBox(-1.5f, -1.3f, -1.9f, 3, 3, 3, new CubeDeformation(-0.15f, -0.15f, -0.15f)), PartPose.offset(0, -2.2f, -10.8f));
        p11.addOrReplaceChild("if_garra_d_r0", CubeListBuilder.create().texOffs(96, 128).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.05f, -0.0758f, -0.05f)), PartPose.offsetAndRotation(1.4f, 0.2975f, -1.675f, 1.8986f, 0, 0));
        p11.addOrReplaceChild("if_garra_d_r1", CubeListBuilder.create().texOffs(92, 119).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.14f, -0.0131f, -0.14f)), PartPose.offsetAndRotation(1.4f, 1.785f, -3.145f, 2.6012f, 0, 0));
        p11.addOrReplaceChild("if_garra_d_r2", CubeListBuilder.create().texOffs(100, 128).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.302f, -0.2725f, -0.302f)), PartPose.offsetAndRotation(1.4f, 3.5275f, -3.91f, 3.0245f, 0, 0));
        p11.addOrReplaceChild("if_garra_d_r3", CubeListBuilder.create().texOffs(96, 119).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.3802f, -0.05f)), PartPose.offsetAndRotation(0, 0.3421f, -1.8662f, 1.8813f, 0, 0));
        p11.addOrReplaceChild("if_garra_d_r4", CubeListBuilder.create().texOffs(32, 114).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.14f, -0.2901f, -0.14f)), PartPose.offsetAndRotation(0, 2.0527f, -3.6167f, 2.6012f, 0, 0));
        p11.addOrReplaceChild("if_garra_d_r5", CubeListBuilder.create().texOffs(104, 128).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.302f, -0.1634f, -0.302f)), PartPose.offsetAndRotation(0, 4.0566f, -4.4965f, 3.0245f, 0, 0));
        p11.addOrReplaceChild("if_garra_d_r6", CubeListBuilder.create().texOffs(108, 128).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.05f, -0.0758f, -0.05f)), PartPose.offsetAndRotation(-1.4f, 0.2975f, -1.675f, 1.8986f, 0, 0));
        p11.addOrReplaceChild("if_garra_d_r7", CubeListBuilder.create().texOffs(100, 119).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.14f, -0.0131f, -0.14f)), PartPose.offsetAndRotation(-1.4f, 1.785f, -3.145f, 2.6012f, 0, 0));
        p11.addOrReplaceChild("if_garra_d_r8", CubeListBuilder.create().texOffs(112, 128).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.302f, -0.2725f, -0.302f)), PartPose.offsetAndRotation(-1.4f, 3.5275f, -3.91f, 3.0245f, 0, 0));
        PartDefinition p12 = p2.addOrReplaceChild("if_ombro_e", CubeListBuilder.create()
                .texOffs(96, 77).addBox(-2, -2, -2, 4, 4, 4, new CubeDeformation(-0.47f, -0.47f, -0.47f)), PartPose.offset(2.6f, 8.4f, 4.2f));
        p12.addOrReplaceChild("if_ombro_e_r0", CubeListBuilder.create().texOffs(104, 36).addBox(-1, -4.5f, -1, 2, 9, 2, new CubeDeformation(-0.1f, -0.4183f, -0.1f)), PartPose.offsetAndRotation(3.5f, 2.1f, 0, 0, 0, 2.1112f));
        p12.addOrReplaceChild("if_ombro_e_r1", CubeListBuilder.create().texOffs(124, 58).addBox(-0.5f, -4, -0.5f, 1, 8, 1, new CubeDeformation(-0.05f, -0.3599f, -0.05f)), PartPose.offsetAndRotation(3.3f, 3.5f, 0, 0, 0, 2.2197f));
        PartDefinition p13 = p12.addOrReplaceChild("if_ante_e", CubeListBuilder.create()
                .texOffs(68, 101).addBox(-1.5f, -1.5f, -1.5f, 3, 3, 3, new CubeDeformation(-0.06f, -0.06f, -0.06f)), PartPose.offset(7, 4.2f, 0));
        p13.addOrReplaceChild("if_ante_e_r0", CubeListBuilder.create().texOffs(48, 93).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.46f, -0.0241f, -0.46f)), PartPose.offsetAndRotation(0, -1.7f, 1.8f, -0.814f, 0, 0));
        p13.addOrReplaceChild("if_ante_e_r1", CubeListBuilder.create().texOffs(20, 22).addBox(-1, -6, -1, 2, 12, 2, new CubeDeformation(-0.298f, -0.4891f, -0.298f)), PartPose.offsetAndRotation(-0.4f, -1.1f, -5.4f, 1.3699f, 0, 0));
        p13.addOrReplaceChild("if_ante_e_r2", CubeListBuilder.create().texOffs(28, 36).addBox(-0.5f, -5.5f, -0.5f, 1, 11, 1, new CubeDeformation(-0.005f, -0.358f, -0.005f)), PartPose.offsetAndRotation(1, -0.5f, -5.6f, 1.3352f, 0, 0));
        p13.addOrReplaceChild("if_ante_e_r3", CubeListBuilder.create().texOffs(100, 36).addBox(-0.5f, -5, -0.5f, 1, 10, 1, new CubeDeformation(-0.14f, -0.3513f, -0.14f)), PartPose.offsetAndRotation(0.3f, 0.1f, -6, 1.2423f, 0, 0));
        PartDefinition p14 = p13.addOrReplaceChild("if_garra_e", CubeListBuilder.create()
                .texOffs(56, 101).addBox(-1.5f, -1.3f, -1.9f, 3, 3, 3, new CubeDeformation(-0.15f, -0.15f, -0.15f)), PartPose.offset(0, -2.2f, -10.8f));
        p14.addOrReplaceChild("if_garra_e_r0", CubeListBuilder.create().texOffs(116, 128).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.05f, -0.0758f, -0.05f)), PartPose.offsetAndRotation(-1.4f, 0.2975f, -1.675f, 1.8986f, 0, 0));
        p14.addOrReplaceChild("if_garra_e_r1", CubeListBuilder.create().texOffs(104, 119).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.14f, -0.0131f, -0.14f)), PartPose.offsetAndRotation(-1.4f, 1.785f, -3.145f, 2.6012f, 0, 0));
        p14.addOrReplaceChild("if_garra_e_r2", CubeListBuilder.create().texOffs(120, 128).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.302f, -0.2725f, -0.302f)), PartPose.offsetAndRotation(-1.4f, 3.5275f, -3.91f, 3.0245f, 0, 0));
        p14.addOrReplaceChild("if_garra_e_r3", CubeListBuilder.create().texOffs(108, 119).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.3802f, -0.05f)), PartPose.offsetAndRotation(0, 0.3421f, -1.8662f, 1.8813f, 0, 0));
        p14.addOrReplaceChild("if_garra_e_r4", CubeListBuilder.create().texOffs(36, 114).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.14f, -0.2901f, -0.14f)), PartPose.offsetAndRotation(0, 2.0527f, -3.6167f, 2.6012f, 0, 0));
        p14.addOrReplaceChild("if_garra_e_r5", CubeListBuilder.create().texOffs(124, 128).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.302f, -0.1634f, -0.302f)), PartPose.offsetAndRotation(0, 4.0566f, -4.4965f, 3.0245f, 0, 0));
        p14.addOrReplaceChild("if_garra_e_r6", CubeListBuilder.create().texOffs(0, 132).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.05f, -0.0758f, -0.05f)), PartPose.offsetAndRotation(1.4f, 0.2975f, -1.675f, 1.8986f, 0, 0));
        p14.addOrReplaceChild("if_garra_e_r7", CubeListBuilder.create().texOffs(112, 119).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.14f, -0.0131f, -0.14f)), PartPose.offsetAndRotation(1.4f, 1.785f, -3.145f, 2.6012f, 0, 0));
        p14.addOrReplaceChild("if_garra_e_r8", CubeListBuilder.create().texOffs(4, 132).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.302f, -0.2725f, -0.302f)), PartPose.offsetAndRotation(1.4f, 3.5275f, -3.91f, 3.0245f, 0, 0));
        PartDefinition p15 = raiz.addOrReplaceChild("viva", CubeListBuilder.create()
                .texOffs(112, 36).addBox(-2.5f, 1, 3.5f, 5, 7, 3, new CubeDeformation(-0.1f, -0.4f, -0.1f))
                .texOffs(56, 93).addBox(-1, 1.9f, 5.5f, 2, 5, 2, new CubeDeformation(-0.35f, -0.3f, -0.35f)), PartPose.offset(0, 0, 0));
        PartDefinition p16 = p15.addOrReplaceChild("vv_1_d", CubeListBuilder.create()
                .texOffs(116, 119).addBox(-3.5f, -5.5f, -0.45f, 1, 3, 1, new CubeDeformation(-0.1f, -0.1f, -0.25f)), PartPose.offset(-1.6f, 2.4f, 5));
        p16.addOrReplaceChild("vv_1_d_r0", CubeListBuilder.create().texOffs(112, 77).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.15f, 0.0017f, -0.15f)), PartPose.offsetAndRotation(-1.5f, -2.6f, 0, 0, 0, -0.5232f));
        p16.addOrReplaceChild("vv_1_d_r1", CubeListBuilder.create().texOffs(120, 77).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.45f, 0.0017f, -0.45f)), PartPose.offsetAndRotation(-4.5f, -7.8f, 0, 0, 0, -0.5232f));
        PartDefinition p17 = p15.addOrReplaceChild("vv_1_e", CubeListBuilder.create()
                .texOffs(120, 119).addBox(2.5f, -5.5f, -0.45f, 1, 3, 1, new CubeDeformation(-0.1f, -0.1f, -0.25f)), PartPose.offset(1.6f, 2.4f, 5));
        p17.addOrReplaceChild("vv_1_e_r0", CubeListBuilder.create().texOffs(0, 85).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.15f, 0.0017f, -0.15f)), PartPose.offsetAndRotation(1.5f, -2.6f, 0, 0, 0, 0.5232f));
        p17.addOrReplaceChild("vv_1_e_r1", CubeListBuilder.create().texOffs(8, 85).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.45f, 0.0017f, -0.45f)), PartPose.offsetAndRotation(4.5f, -7.8f, 0, 0, 0, 0.5232f));
        PartDefinition p18 = p15.addOrReplaceChild("vv_2_d", CubeListBuilder.create()
                .texOffs(124, 119).addBox(-5.1f, -2.8f, -0.45f, 1, 3, 1, new CubeDeformation(-0.1f, -0.1f, -0.25f)), PartPose.offset(-2.2f, 5.4f, 5));
        p18.addOrReplaceChild("vv_2_d_r0", CubeListBuilder.create().texOffs(16, 85).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.15f, -0.3823f, -0.15f)), PartPose.offsetAndRotation(-2.3f, -1.25f, 0, 0, 0, -1.073f));
        p18.addOrReplaceChild("vv_2_d_r1", CubeListBuilder.create().texOffs(24, 85).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.45f, -0.3823f, -0.45f)), PartPose.offsetAndRotation(-6.9f, -3.75f, 0, 0, 0, -1.073f));
        PartDefinition p19 = p15.addOrReplaceChild("vv_2_e", CubeListBuilder.create()
                .texOffs(0, 124).addBox(4.1f, -2.8f, -0.45f, 1, 3, 1, new CubeDeformation(-0.1f, -0.1f, -0.25f)), PartPose.offset(2.2f, 5.4f, 5));
        p19.addOrReplaceChild("vv_2_e_r0", CubeListBuilder.create().texOffs(32, 85).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.15f, -0.3823f, -0.15f)), PartPose.offsetAndRotation(2.3f, -1.25f, 0, 0, 0, 1.073f));
        p19.addOrReplaceChild("vv_2_e_r1", CubeListBuilder.create().texOffs(40, 85).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.45f, -0.3823f, -0.45f)), PartPose.offsetAndRotation(6.9f, -3.75f, 0, 0, 0, 1.073f));
        PartDefinition p20 = p15.addOrReplaceChild("vv_3_d", CubeListBuilder.create()
                .texOffs(4, 124).addBox(-4.6f, 1.1f, -0.45f, 1, 3, 1, new CubeDeformation(-0.1f, -0.1f, -0.25f)), PartPose.offset(-2, 8.2f, 5));
        p20.addOrReplaceChild("vv_3_d_r0", CubeListBuilder.create().texOffs(64, 93).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.15f, -0.3338f, -0.15f)), PartPose.offsetAndRotation(-2.05f, 0.7f, 0, 0, 0, -1.8998f));
        p20.addOrReplaceChild("vv_3_d_r1", CubeListBuilder.create().texOffs(72, 93).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.45f, -0.3338f, -0.45f)), PartPose.offsetAndRotation(-6.15f, 2.1f, 0, 0, 0, -1.8998f));
        PartDefinition p21 = p15.addOrReplaceChild("vv_3_e", CubeListBuilder.create()
                .texOffs(8, 124).addBox(3.6f, 1.1f, -0.45f, 1, 3, 1, new CubeDeformation(-0.1f, -0.1f, -0.25f)), PartPose.offset(2, 8.2f, 5));
        p21.addOrReplaceChild("vv_3_e_r0", CubeListBuilder.create().texOffs(80, 93).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.15f, -0.3338f, -0.15f)), PartPose.offsetAndRotation(2.05f, 0.7f, 0, 0, 0, 1.8998f));
        p21.addOrReplaceChild("vv_3_e_r1", CubeListBuilder.create().texOffs(88, 93).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.45f, -0.3338f, -0.45f)), PartPose.offsetAndRotation(6.15f, 2.1f, 0, 0, 0, 1.8998f));
        PartDefinition p22 = p15.addOrReplaceChild("vv_4_d", CubeListBuilder.create()
                .texOffs(12, 124).addBox(-1.4f, -7.35f, -0.45f, 1, 3, 1, new CubeDeformation(-0.1f, -0.1f, -0.25f)), PartPose.offset(-1.2f, 1.6f, 5));
        p22.addOrReplaceChild("vv_4_d_r0", CubeListBuilder.create().texOffs(0, 48).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.15f, -0.4464f, -0.15f)), PartPose.offsetAndRotation(-0.45f, -3.525f, 0, 0, 0, -0.1271f));
        p22.addOrReplaceChild("vv_4_d_r1", CubeListBuilder.create().texOffs(8, 48).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.45f, -0.4464f, -0.45f)), PartPose.offsetAndRotation(-1.35f, -10.575f, 0, 0, 0, -0.1271f));
        PartDefinition p23 = p15.addOrReplaceChild("vv_4_e", CubeListBuilder.create()
                .texOffs(16, 124).addBox(0.4f, -7.35f, -0.45f, 1, 3, 1, new CubeDeformation(-0.1f, -0.1f, -0.25f)), PartPose.offset(1.2f, 1.6f, 5));
        p23.addOrReplaceChild("vv_4_e_r0", CubeListBuilder.create().texOffs(16, 48).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.15f, -0.4464f, -0.15f)), PartPose.offsetAndRotation(0.45f, -3.525f, 0, 0, 0, 0.1271f));
        p23.addOrReplaceChild("vv_4_e_r1", CubeListBuilder.create().texOffs(24, 48).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.45f, -0.4464f, -0.45f)), PartPose.offsetAndRotation(1.35f, -10.575f, 0, 0, 0, 0.1271f));
        PartDefinition p24 = raiz.addOrReplaceChild("primordial", CubeListBuilder.create()
                .texOffs(40, 114).addBox(-2, -0.6f, 2.4f, 4, 2, 3, new CubeDeformation(0, 0, -0.2f))
                .texOffs(54, 114).addBox(-2, 2, 2.4f, 4, 2, 3, new CubeDeformation(0, 0, -0.2f))
                .texOffs(68, 114).addBox(-2, 4.6f, 2.4f, 4, 2, 3, new CubeDeformation(0, 0, -0.2f))
                .texOffs(90, 114).addBox(-2, 7.2f, 2.4f, 4, 2, 3, new CubeDeformation(0, 0, -0.2f))
                .texOffs(112, 114).addBox(-2, 9.8f, 2.4f, 4, 2, 3, new CubeDeformation(0, 0, -0.2f))
                .texOffs(44, 22).addBox(-0.5f, -0.5f, 4.8f, 1, 12, 1, new CubeDeformation(-0.05f, -0.1f, -0.05f))
                .texOffs(48, 85).addBox(-2, 2.4f, -3.15f, 4, 7, 1, new CubeDeformation(-0.4f, -0.2f, -0.15f)), PartPose.offset(0, 0, 0));
        p24.addOrReplaceChild("primordial_r0", CubeListBuilder.create().texOffs(32, 36).addBox(-3, -2, -4, 6, 4, 8, new CubeDeformation(0, -0.1f, -0.3f)), PartPose.offsetAndRotation(-6.4f, 0.3f, 0.7f, 0, 0, -0.2793f));
        p24.addOrReplaceChild("primordial_r1", CubeListBuilder.create().texOffs(60, 36).addBox(-3, -2, -4, 6, 4, 8, new CubeDeformation(0, -0.1f, -0.3f)), PartPose.offsetAndRotation(6.4f, 0.3f, 0.7f, 0, 0, 0.2793f));
        p24.addOrReplaceChild("primordial_r2", CubeListBuilder.create().texOffs(0, 68).addBox(-2, -1.5f, -3, 4, 3, 6, new CubeDeformation(-0.4f, -0.3f, -0.1f)), PartPose.offsetAndRotation(-9.2f, 0.4f, 0.7f, 0, 0, -0.2793f));
        p24.addOrReplaceChild("primordial_r3", CubeListBuilder.create().texOffs(20, 68).addBox(-2, -1.5f, -3, 4, 3, 6, new CubeDeformation(-0.4f, -0.3f, -0.1f)), PartPose.offsetAndRotation(9.2f, 0.4f, 0.7f, 0, 0, 0.2793f));
        PartDefinition p25 = p24.addOrReplaceChild("pm_crina0", CubeListBuilder.create(), PartPose.offset(0, 0.2f, 4.8f));
        p25.addOrReplaceChild("pm_crina0_r0", CubeListBuilder.create().texOffs(96, 93).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.05f, -0.3042f, -0.05f)), PartPose.offsetAndRotation(0, -1.53f, 1.375f, -0.7999f, 0, 0));
        p25.addOrReplaceChild("pm_crina0_r1", CubeListBuilder.create().texOffs(80, 101).addBox(-1, -2, -1, 2, 4, 2, new CubeDeformation(-0.354f, -0.1946f, -0.354f)), PartPose.offsetAndRotation(0, -3.842f, 3.755f, -0.7999f, 0, 0));
        p25.addOrReplaceChild("pm_crina0_r2", CubeListBuilder.create().texOffs(20, 124).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.139f, -0.0361f, -0.139f)), PartPose.offsetAndRotation(0, -5.78f, 5.75f, -0.7999f, 0, 0));
        PartDefinition p26 = p24.addOrReplaceChild("pm_crina1", CubeListBuilder.create(), PartPose.offset(0, 2.8f, 4.8f));
        p26.addOrReplaceChild("pm_crina1_r0", CubeListBuilder.create().texOffs(88, 101).addBox(-1, -2, -1, 2, 4, 2, new CubeDeformation(-0.14f, -0.1051f, -0.14f)), PartPose.offsetAndRotation(0, -1.2825f, 1.195f, -0.8275f, 0, 0));
        p26.addOrReplaceChild("pm_crina1_r1", CubeListBuilder.create().texOffs(96, 101).addBox(-1, -2, -1, 2, 4, 2, new CubeDeformation(-0.4152f, -0.4419f, -0.4152f)), PartPose.offsetAndRotation(0, -3.2205f, 3.303f, -0.8275f, 0, 0));
        p26.addOrReplaceChild("pm_crina1_r2", CubeListBuilder.create().texOffs(24, 124).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.1732f, -0.2367f, -0.1732f)), PartPose.offsetAndRotation(0, -4.845f, 5.07f, -0.8275f, 0, 0));
        PartDefinition p27 = p24.addOrReplaceChild("pm_crina2", CubeListBuilder.create(), PartPose.offset(0, 5.4f, 4.8f));
        p27.addOrReplaceChild("pm_crina2_r0", CubeListBuilder.create().texOffs(104, 101).addBox(-1, -2, -1, 2, 4, 2, new CubeDeformation(-0.23f, -0.4039f, -0.23f)), PartPose.offsetAndRotation(0, -1.035f, 1.015f, -0.8652f, 0, 0));
        p27.addOrReplaceChild("pm_crina2_r1", CubeListBuilder.create().texOffs(82, 114).addBox(-1, -1.5f, -1, 2, 3, 2, new CubeDeformation(-0.4764f, -0.1877f, -0.4764f)), PartPose.offsetAndRotation(0, -2.599f, 2.851f, -0.8652f, 0, 0));
        p27.addOrReplaceChild("pm_crina2_r2", CubeListBuilder.create().texOffs(28, 124).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.2074f, -0.436f, -0.2074f)), PartPose.offsetAndRotation(0, -3.91f, 4.39f, -0.8652f, 0, 0));
        PartDefinition p28 = p24.addOrReplaceChild("pm_crina3", CubeListBuilder.create(), PartPose.offset(0, 8, 4.8f));
        p28.addOrReplaceChild("pm_crina3_r0", CubeListBuilder.create().texOffs(104, 114).addBox(-1, -1.5f, -1, 2, 3, 2, new CubeDeformation(-0.32f, -0.1995f, -0.32f)), PartPose.offsetAndRotation(0, -0.7875f, 0.835f, -0.9203f, 0, 0));
        p28.addOrReplaceChild("pm_crina3_r1", CubeListBuilder.create().texOffs(32, 124).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.0376f, -0.4307f, -0.0376f)), PartPose.offsetAndRotation(0, -1.9775f, 2.399f, -0.9203f, 0, 0));
        p28.addOrReplaceChild("pm_crina3_r2", CubeListBuilder.create().texOffs(8, 132).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.2416f, -0.133f, -0.2416f)), PartPose.offsetAndRotation(0, -2.975f, 3.71f, -0.9203f, 0, 0));
        PartDefinition p29 = p24.addOrReplaceChild("pm_crina4", CubeListBuilder.create(), PartPose.offset(0, 10.6f, 4.8f));
        p29.addOrReplaceChild("pm_crina4_r0", CubeListBuilder.create().texOffs(0, 119).addBox(-1, -1.5f, -1, 2, 3, 2, new CubeDeformation(-0.41f, -0.4888f, -0.41f)), PartPose.offsetAndRotation(0, -0.54f, 0.655f, -1.0074f, 0, 0));
        p29.addOrReplaceChild("pm_crina4_r1", CubeListBuilder.create().texOffs(12, 132).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.0988f, -0.1685f, -0.0988f)), PartPose.offsetAndRotation(0, -1.356f, 1.947f, -1.0074f, 0, 0));
        p29.addOrReplaceChild("pm_crina4_r2", CubeListBuilder.create().texOffs(16, 132).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.2758f, -0.3258f, -0.2758f)), PartPose.offsetAndRotation(0, -2.04f, 3.03f, -1.0074f, 0, 0));
        PartDefinition p30 = p24.addOrReplaceChild("pm_costela_d", CubeListBuilder.create()
                .texOffs(36, 124).addBox(-5.6f, -4.4f, -1.15f, 6, 2, 2, new CubeDeformation(-0.4f, -0.2f, -0.35f))
                .texOffs(52, 124).addBox(-4.9f, -1.4f, -1.15f, 5, 2, 2, new CubeDeformation(-0.1f, -0.2f, -0.35f))
                .texOffs(66, 124).addBox(-4.7f, 1.6f, -1.15f, 5, 2, 2, new CubeDeformation(-0.3f, -0.2f, -0.35f)), PartPose.offset(-1.2f, 6, 3.4f));
        p30.addOrReplaceChild("pm_costela_d_r0", CubeListBuilder.create().texOffs(32, 48).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.325f, -0.4645f, -0.325f)), PartPose.offsetAndRotation(-4.6f, -2.9f, -3.7f, 1.7127f, 0, 0));
        p30.addOrReplaceChild("pm_costela_d_r1", CubeListBuilder.create().texOffs(8, 119).addBox(-0.5f, -0.5f, -2, 1, 1, 4, new CubeDeformation(-0.05f, -0.05f, -0.2971f)), PartPose.offsetAndRotation(-3.3f, -2.4f, -8.3f, 0, 2.4393f, 0));
        p30.addOrReplaceChild("pm_costela_d_r2", CubeListBuilder.create().texOffs(40, 48).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.325f, -0.4645f, -0.325f)), PartPose.offsetAndRotation(-4.2f, 0.1f, -3.7f, 1.7127f, 0, 0));
        p30.addOrReplaceChild("pm_costela_d_r3", CubeListBuilder.create().texOffs(18, 119).addBox(-0.5f, -0.5f, -2, 1, 1, 4, new CubeDeformation(-0.05f, -0.05f, -0.2971f)), PartPose.offsetAndRotation(-2.9f, 0.6f, -8.3f, 0, 2.4393f, 0));
        p30.addOrReplaceChild("pm_costela_d_r4", CubeListBuilder.create().texOffs(48, 48).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.325f, -0.4645f, -0.325f)), PartPose.offsetAndRotation(-3.8f, 3.1f, -3.7f, 1.7127f, 0, 0));
        p30.addOrReplaceChild("pm_costela_d_r5", CubeListBuilder.create().texOffs(28, 119).addBox(-0.5f, -0.5f, -2, 1, 1, 4, new CubeDeformation(-0.05f, -0.05f, -0.2971f)), PartPose.offsetAndRotation(-2.5f, 3.6f, -8.3f, 0, 2.4393f, 0));
        PartDefinition p31 = p24.addOrReplaceChild("pm_costela_e", CubeListBuilder.create()
                .texOffs(80, 124).addBox(-0.4f, -4.4f, -1.15f, 6, 2, 2, new CubeDeformation(-0.4f, -0.2f, -0.35f))
                .texOffs(96, 124).addBox(-0.1f, -1.4f, -1.15f, 5, 2, 2, new CubeDeformation(-0.1f, -0.2f, -0.35f))
                .texOffs(110, 124).addBox(-0.3f, 1.6f, -1.15f, 5, 2, 2, new CubeDeformation(-0.3f, -0.2f, -0.35f)), PartPose.offset(1.2f, 6, 3.4f));
        p31.addOrReplaceChild("pm_costela_e_r0", CubeListBuilder.create().texOffs(56, 48).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.325f, -0.4645f, -0.325f)), PartPose.offsetAndRotation(4.6f, -2.9f, -3.7f, 1.7127f, 0, 0));
        p31.addOrReplaceChild("pm_costela_e_r1", CubeListBuilder.create().texOffs(38, 119).addBox(-0.5f, -0.5f, -2, 1, 1, 4, new CubeDeformation(-0.05f, -0.05f, -0.2971f)), PartPose.offsetAndRotation(3.3f, -2.4f, -8.3f, 0, -2.4393f, 0));
        p31.addOrReplaceChild("pm_costela_e_r2", CubeListBuilder.create().texOffs(64, 48).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.325f, -0.4645f, -0.325f)), PartPose.offsetAndRotation(4.2f, 0.1f, -3.7f, 1.7127f, 0, 0));
        p31.addOrReplaceChild("pm_costela_e_r3", CubeListBuilder.create().texOffs(48, 119).addBox(-0.5f, -0.5f, -2, 1, 1, 4, new CubeDeformation(-0.05f, -0.05f, -0.2971f)), PartPose.offsetAndRotation(2.9f, 0.6f, -8.3f, 0, -2.4393f, 0));
        p31.addOrReplaceChild("pm_costela_e_r4", CubeListBuilder.create().texOffs(72, 48).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.325f, -0.4645f, -0.325f)), PartPose.offsetAndRotation(3.8f, 3.1f, -3.7f, 1.7127f, 0, 0));
        p31.addOrReplaceChild("pm_costela_e_r5", CubeListBuilder.create().texOffs(58, 119).addBox(-0.5f, -0.5f, -2, 1, 1, 4, new CubeDeformation(-0.05f, -0.05f, -0.2971f)), PartPose.offsetAndRotation(2.5f, 3.6f, -8.3f, 0, -2.4393f, 0));
        PartDefinition p32 = p24.addOrReplaceChild("pm_cranio", CubeListBuilder.create()
                .texOffs(48, 22).addBox(-5, -10.3f, -7.9f, 10, 3, 10, new CubeDeformation(-0.1f, -0.3f, -0.1f))
                .texOffs(80, 48).addBox(-5, -8.2f, 1.1f, 10, 8, 2, new CubeDeformation(-0.3f, -0.2f, -0.1f))
                .texOffs(0, 128).addBox(-3.9f, -9.85f, -9.2f, 3, 2, 2, new CubeDeformation(-0.4f, -0.15f, -0.4f))
                .texOffs(10, 128).addBox(0.9f, -9.85f, -9.2f, 3, 2, 2, new CubeDeformation(-0.4f, -0.15f, -0.4f))
                .texOffs(88, 22).addBox(-6.05f, -8.5f, -5.3f, 2, 6, 7, new CubeDeformation(-0.45f, -0.1f, -0.3f))
                .texOffs(106, 22).addBox(4.05f, -8.5f, -5.3f, 2, 6, 7, new CubeDeformation(-0.45f, -0.1f, -0.3f)), PartPose.offset(0, -1, 3.4f));
        p32.addOrReplaceChild("pm_cranio_r0", CubeListBuilder.create().texOffs(58, 85).addBox(-3, -1.5f, -2.5f, 6, 3, 5, new CubeDeformation(0, -0.3f, -0.2f)), PartPose.offsetAndRotation(0, -8.2f, -9.9f, -0.1396f, 0, 0));
        p32.addOrReplaceChild("pm_cranio_r1", CubeListBuilder.create().texOffs(68, 119).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.1f, -0.3875f, -0.1f)), PartPose.offsetAndRotation(-0.7f, -5.6f, -11.6f, 3.0172f, 0, 0));
        p32.addOrReplaceChild("pm_cranio_r2", CubeListBuilder.create().texOffs(20, 128).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.1f, -0.1847f, -0.1f)), PartPose.offsetAndRotation(-2.3f, -5.9f, -10.2f, 2.9889f, 0, 0));
        p32.addOrReplaceChild("pm_cranio_r3", CubeListBuilder.create().texOffs(72, 119).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.1f, -0.3875f, -0.1f)), PartPose.offsetAndRotation(0.7f, -5.6f, -11.6f, 3.0172f, 0, 0));
        p32.addOrReplaceChild("pm_cranio_r4", CubeListBuilder.create().texOffs(24, 128).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.1f, -0.1847f, -0.1f)), PartPose.offsetAndRotation(2.3f, -5.9f, -10.2f, 2.9889f, 0, 0));
        PartDefinition p33 = p32.addOrReplaceChild("pm_chifre_d", CubeListBuilder.create(), PartPose.offset(-4, -9, -1.4f));
        p33.addOrReplaceChild("pm_chifre_d_r0", CubeListBuilder.create().texOffs(104, 48).addBox(-1.5f, -3.5f, -1.5f, 3, 7, 3, new CubeDeformation(-0.4f, -0.1399f, -0.4f)), PartPose.offsetAndRotation(-2.7f, -2, 0, 0, 0, -0.9332f));
        p33.addOrReplaceChild("pm_chifre_d_r1", CubeListBuilder.create().texOffs(40, 68).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.15f, -0.0072f, -0.15f)), PartPose.offsetAndRotation(-6.6f, -6.8f, 0, 0, 0, -0.4124f));
        p33.addOrReplaceChild("pm_chifre_d_r2", CubeListBuilder.create().texOffs(48, 68).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.425f, -0.2871f, -0.425f)), PartPose.offsetAndRotation(-6.75f, -12.6f, 0, 0, 0, 0.366f));
        p33.addOrReplaceChild("pm_chifre_d_r3", CubeListBuilder.create().texOffs(80, 85).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.45f, -0.2705f, -0.45f)), PartPose.offsetAndRotation(-8.8f, -7.3f, 0, 0, 0, -1.0744f));
        PartDefinition p34 = p32.addOrReplaceChild("pm_chifre_e", CubeListBuilder.create(), PartPose.offset(4, -9, -1.4f));
        p34.addOrReplaceChild("pm_chifre_e_r0", CubeListBuilder.create().texOffs(116, 48).addBox(-1.5f, -3.5f, -1.5f, 3, 7, 3, new CubeDeformation(-0.4f, -0.1399f, -0.4f)), PartPose.offsetAndRotation(2.7f, -2, 0, 0, 0, 0.9332f));
        p34.addOrReplaceChild("pm_chifre_e_r1", CubeListBuilder.create().texOffs(56, 68).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.15f, -0.0072f, -0.15f)), PartPose.offsetAndRotation(6.6f, -6.8f, 0, 0, 0, 0.4124f));
        p34.addOrReplaceChild("pm_chifre_e_r2", CubeListBuilder.create().texOffs(64, 68).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.425f, -0.2871f, -0.425f)), PartPose.offsetAndRotation(6.75f, -12.6f, 0, 0, 0, -0.366f));
        p34.addOrReplaceChild("pm_chifre_e_r3", CubeListBuilder.create().texOffs(88, 85).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.45f, -0.2705f, -0.45f)), PartPose.offsetAndRotation(8.8f, -7.3f, 0, 0, 0, 1.0744f));
        PartDefinition p35 = p24.addOrReplaceChild("pb_ombro_d", CubeListBuilder.create()
                .texOffs(40, 58).addBox(-2.5f, -2.5f, -2.5f, 5, 5, 5, new CubeDeformation(-0.205f, -0.205f, -0.205f)), PartPose.offset(-4, 3.2f, 4.6f));
        p35.addOrReplaceChild("pb_ombro_d_r0", CubeListBuilder.create().texOffs(56, 0).addBox(-1.5f, -6.5f, -1.5f, 3, 13, 3, new CubeDeformation(-0.15f, -0.36f, -0.15f)), PartPose.offsetAndRotation(-5.3f, -3.1f, 0, 0, 0, -1.0416f));
        p35.addOrReplaceChild("pb_ombro_d_r1", CubeListBuilder.create().texOffs(28, 22).addBox(-1, -6, -1, 2, 12, 2, new CubeDeformation(-0.325f, -0.4242f, -0.325f)), PartPose.offsetAndRotation(-5.1f, -1.7f, 0, 0, 0, -1.0027f));
        PartDefinition p36 = p35.addOrReplaceChild("pb_ante_d", CubeListBuilder.create()
                .texOffs(20, 58).addBox(-2.5f, -2.5f, -2.5f, 5, 5, 5, new CubeDeformation(-0.34f, -0.34f, -0.34f)), PartPose.offset(-10.6f, -6.2f, 0));
        p36.addOrReplaceChild("pb_ante_d_r0", CubeListBuilder.create().texOffs(112, 93).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.19f, -0.0241f, -0.19f)), PartPose.offsetAndRotation(0, -1.7f, 1.8f, -0.814f, 0, 0));
        p36.addOrReplaceChild("pb_ante_d_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5f, -9.5f, -1.5f, 3, 19, 3, new CubeDeformation(-0.447f, -0.0952f, -0.447f)), PartPose.offsetAndRotation(0.4f, 6.7f, -6.6f, 2.3637f, 0, 0));
        p36.addOrReplaceChild("pb_ante_d_r2", CubeListBuilder.create().texOffs(24, 0).addBox(-1, -9.5f, -1, 2, 19, 2, new CubeDeformation(-0.2575f, -0.4446f, -0.2575f)), PartPose.offsetAndRotation(-1, 7.3f, -6.8f, 2.3874f, 0, 0));
        p36.addOrReplaceChild("pb_ante_d_r3", CubeListBuilder.create().texOffs(40, 0).addBox(-1, -8.5f, -1, 2, 17, 2, new CubeDeformation(-0.46f, -0.0709f, -0.46f)), PartPose.offsetAndRotation(-0.3f, 7.9f, -7.2f, 2.415f, 0, 0));
        PartDefinition p37 = p36.addOrReplaceChild("pb_garra_d", CubeListBuilder.create()
                .texOffs(0, 58).addBox(-2.5f, -2.3f, -2.9f, 5, 5, 5, new CubeDeformation(-0.475f, -0.475f, -0.475f)), PartPose.offset(0, 13.4f, -13.2f));
        p37.addOrReplaceChild("pb_garra_d_r0", CubeListBuilder.create().texOffs(112, 101).addBox(-1, -2, -1, 2, 4, 2, new CubeDeformation(-0.325f, -0.1539f, -0.325f)), PartPose.offsetAndRotation(1.4f, 0.5075f, -2.575f, 1.8494f, 0, 0));
        p37.addOrReplaceChild("pb_garra_d_r1", CubeListBuilder.create().texOffs(96, 85).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.46f, -0.4635f, -0.46f)), PartPose.offsetAndRotation(1.4f, 3.045f, -5.365f, 2.6012f, 0, 0));
        p37.addOrReplaceChild("pb_garra_d_r2", CubeListBuilder.create().texOffs(28, 128).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.203f, -0.259f, -0.203f)), PartPose.offsetAndRotation(1.4f, 6.0175f, -6.67f, 3.0245f, 0, 0));
        p37.addOrReplaceChild("pb_garra_d_r3", CubeListBuilder.create().texOffs(104, 93).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.325f, -0.3192f, -0.325f)), PartPose.offsetAndRotation(0, 0.5836f, -2.9012f, 1.8417f, 0, 0));
        p37.addOrReplaceChild("pb_garra_d_r4", CubeListBuilder.create().texOffs(104, 85).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.46f, -0.0831f, -0.46f)), PartPose.offsetAndRotation(0, 3.5017f, -6.1697f, 2.6012f, 0, 0));
        p37.addOrReplaceChild("pb_garra_d_r5", CubeListBuilder.create().texOffs(32, 128).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.203f, -0.0728f, -0.203f)), PartPose.offsetAndRotation(0, 6.9201f, -7.6705f, 3.0245f, 0, 0));
        p37.addOrReplaceChild("pb_garra_d_r6", CubeListBuilder.create().texOffs(120, 101).addBox(-1, -2, -1, 2, 4, 2, new CubeDeformation(-0.325f, -0.1539f, -0.325f)), PartPose.offsetAndRotation(-1.4f, 0.5075f, -2.575f, 1.8494f, 0, 0));
        p37.addOrReplaceChild("pb_garra_d_r7", CubeListBuilder.create().texOffs(112, 85).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.46f, -0.4635f, -0.46f)), PartPose.offsetAndRotation(-1.4f, 3.045f, -5.365f, 2.6012f, 0, 0));
        p37.addOrReplaceChild("pb_garra_d_r8", CubeListBuilder.create().texOffs(36, 128).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.203f, -0.259f, -0.203f)), PartPose.offsetAndRotation(-1.4f, 6.0175f, -6.67f, 3.0245f, 0, 0));
        PartDefinition p38 = p24.addOrReplaceChild("pb_ombro_e", CubeListBuilder.create()
                .texOffs(100, 58).addBox(-2.5f, -2.5f, -2.5f, 5, 5, 5, new CubeDeformation(-0.205f, -0.205f, -0.205f)), PartPose.offset(4, 3.2f, 4.6f));
        p38.addOrReplaceChild("pb_ombro_e_r0", CubeListBuilder.create().texOffs(68, 0).addBox(-1.5f, -6.5f, -1.5f, 3, 13, 3, new CubeDeformation(-0.15f, -0.36f, -0.15f)), PartPose.offsetAndRotation(5.3f, -3.1f, 0, 0, 0, 1.0416f));
        p38.addOrReplaceChild("pb_ombro_e_r1", CubeListBuilder.create().texOffs(36, 22).addBox(-1, -6, -1, 2, 12, 2, new CubeDeformation(-0.325f, -0.4242f, -0.325f)), PartPose.offsetAndRotation(5.1f, -1.7f, 0, 0, 0, 1.0027f));
        PartDefinition p39 = p38.addOrReplaceChild("pb_ante_e", CubeListBuilder.create()
                .texOffs(80, 58).addBox(-2.5f, -2.5f, -2.5f, 5, 5, 5, new CubeDeformation(-0.34f, -0.34f, -0.34f)), PartPose.offset(10.6f, -6.2f, 0));
        p39.addOrReplaceChild("pb_ante_e_r0", CubeListBuilder.create().texOffs(0, 101).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.19f, -0.0241f, -0.19f)), PartPose.offsetAndRotation(0, -1.7f, 1.8f, -0.814f, 0, 0));
        p39.addOrReplaceChild("pb_ante_e_r1", CubeListBuilder.create().texOffs(12, 0).addBox(-1.5f, -9.5f, -1.5f, 3, 19, 3, new CubeDeformation(-0.447f, -0.0952f, -0.447f)), PartPose.offsetAndRotation(-0.4f, 6.7f, -6.6f, 2.3637f, 0, 0));
        p39.addOrReplaceChild("pb_ante_e_r2", CubeListBuilder.create().texOffs(32, 0).addBox(-1, -9.5f, -1, 2, 19, 2, new CubeDeformation(-0.2575f, -0.4446f, -0.2575f)), PartPose.offsetAndRotation(1, 7.3f, -6.8f, 2.3874f, 0, 0));
        p39.addOrReplaceChild("pb_ante_e_r3", CubeListBuilder.create().texOffs(48, 0).addBox(-1, -8.5f, -1, 2, 17, 2, new CubeDeformation(-0.46f, -0.0709f, -0.46f)), PartPose.offsetAndRotation(0.3f, 7.9f, -7.2f, 2.415f, 0, 0));
        PartDefinition p40 = p39.addOrReplaceChild("pb_garra_e", CubeListBuilder.create()
                .texOffs(60, 58).addBox(-2.5f, -2.3f, -2.9f, 5, 5, 5, new CubeDeformation(-0.475f, -0.475f, -0.475f)), PartPose.offset(0, 13.4f, -13.2f));
        p40.addOrReplaceChild("pb_garra_e_r0", CubeListBuilder.create().texOffs(0, 108).addBox(-1, -2, -1, 2, 4, 2, new CubeDeformation(-0.325f, -0.1539f, -0.325f)), PartPose.offsetAndRotation(-1.4f, 0.5075f, -2.575f, 1.8494f, 0, 0));
        p40.addOrReplaceChild("pb_garra_e_r1", CubeListBuilder.create().texOffs(120, 85).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.46f, -0.4635f, -0.46f)), PartPose.offsetAndRotation(-1.4f, 3.045f, -5.365f, 2.6012f, 0, 0));
        p40.addOrReplaceChild("pb_garra_e_r2", CubeListBuilder.create().texOffs(40, 128).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.203f, -0.259f, -0.203f)), PartPose.offsetAndRotation(-1.4f, 6.0175f, -6.67f, 3.0245f, 0, 0));
        p40.addOrReplaceChild("pb_garra_e_r3", CubeListBuilder.create().texOffs(120, 93).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.325f, -0.3192f, -0.325f)), PartPose.offsetAndRotation(0, 0.5836f, -2.9012f, 1.8417f, 0, 0));
        p40.addOrReplaceChild("pb_garra_e_r4", CubeListBuilder.create().texOffs(0, 93).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.46f, -0.0831f, -0.46f)), PartPose.offsetAndRotation(0, 3.5017f, -6.1697f, 2.6012f, 0, 0));
        p40.addOrReplaceChild("pb_garra_e_r5", CubeListBuilder.create().texOffs(44, 128).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.203f, -0.0728f, -0.203f)), PartPose.offsetAndRotation(0, 6.9201f, -7.6705f, 3.0245f, 0, 0));
        p40.addOrReplaceChild("pb_garra_e_r6", CubeListBuilder.create().texOffs(8, 108).addBox(-1, -2, -1, 2, 4, 2, new CubeDeformation(-0.325f, -0.1539f, -0.325f)), PartPose.offsetAndRotation(1.4f, 0.5075f, -2.575f, 1.8494f, 0, 0));
        p40.addOrReplaceChild("pb_garra_e_r7", CubeListBuilder.create().texOffs(8, 93).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.46f, -0.4635f, -0.46f)), PartPose.offsetAndRotation(1.4f, 3.045f, -5.365f, 2.6012f, 0, 0));
        p40.addOrReplaceChild("pb_garra_e_r8", CubeListBuilder.create().texOffs(48, 128).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.203f, -0.259f, -0.203f)), PartPose.offsetAndRotation(1.4f, 6.0175f, -6.67f, 3.0245f, 0, 0));
        PartDefinition p41 = p24.addOrReplaceChild("pm_cauda0", CubeListBuilder.create(), PartPose.offset(0, 11.6f, 3.2f));
        p41.addOrReplaceChild("pm_cauda0_r0", CubeListBuilder.create().texOffs(72, 68).addBox(-1.5f, -3, -1.5f, 3, 6, 3, new CubeDeformation(-0.15f, -0.4446f, -0.15f)), PartPose.offsetAndRotation(0, 1.3f, 2.2f, -2.1045f, 0, 0));
        p41.addOrReplaceChild("pm_cauda0_r1", CubeListBuilder.create().texOffs(52, 128).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.0578f, -0.05f)), PartPose.offsetAndRotation(0, -1.25f, 3, -0.588f, 0, 0));
        PartDefinition p42 = p41.addOrReplaceChild("pm_cauda1", CubeListBuilder.create(), PartPose.offset(0, 2.6f, 4.4f));
        p42.addOrReplaceChild("pm_cauda1_r0", CubeListBuilder.create().texOffs(84, 68).addBox(-1.5f, -3, -1.5f, 3, 6, 3, new CubeDeformation(-0.34f, -0.4058f, -0.34f)), PartPose.offsetAndRotation(0, 1.2f, 2.3f, -2.0516f, 0, 0));
        p42.addOrReplaceChild("pm_cauda1_r1", CubeListBuilder.create().texOffs(56, 128).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.18f, -0.05f)), PartPose.offsetAndRotation(0, -1.01f, 3.1f, -0.651f, 0, 0));
        PartDefinition p43 = p42.addOrReplaceChild("pm_cauda2", CubeListBuilder.create(), PartPose.offset(0, 2.4f, 4.6f));
        p43.addOrReplaceChild("pm_cauda2_r0", CubeListBuilder.create().texOffs(8, 101).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.03f, -0.0813f, -0.03f)), PartPose.offsetAndRotation(0, 0.3f, 2.4f, -1.6952f, 0, 0));
        p43.addOrReplaceChild("pm_cauda2_r1", CubeListBuilder.create().texOffs(60, 128).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.2958f, -0.05f)), PartPose.offsetAndRotation(0, -1.57f, 3.2f, -0.7266f, 0, 0));
        PartDefinition p44 = p43.addOrReplaceChild("pm_cauda3", CubeListBuilder.create(), PartPose.offset(0, 0.6f, 4.8f));
        p44.addOrReplaceChild("pm_cauda3_r0", CubeListBuilder.create().texOffs(16, 101).addBox(-1, -2.5f, -1, 2, 5, 2, new CubeDeformation(-0.22f, -0.1591f, -0.22f)), PartPose.offsetAndRotation(0, -0.8f, 2.2f, -1.2221f, 0, 0));
        p44.addOrReplaceChild("pm_cauda3_r1", CubeListBuilder.create().texOffs(64, 128).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.4034f, -0.05f)), PartPose.offsetAndRotation(0, -2.33f, 3, -0.8177f, 0, 0));
        PartDefinition p45 = p44.addOrReplaceChild("pm_cauda4", CubeListBuilder.create(), PartPose.offset(0, -1.6f, 4.4f));
        p45.addOrReplaceChild("pm_cauda4_r0", CubeListBuilder.create().texOffs(16, 93).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.41f, -0.4388f, -0.41f)), PartPose.offsetAndRotation(0, -2, 1.6f, -0.6747f, 0, 0));
        p45.addOrReplaceChild("pm_cauda4_r1", CubeListBuilder.create().texOffs(20, 132).addBox(-0.5f, -1, -0.5f, 1, 2, 1, new CubeDeformation(-0.05f, 0, -0.05f)), PartPose.offsetAndRotation(0, -3.19f, 2.4f, -0.9273f, 0, 0));
        PartDefinition p46 = p45.addOrReplaceChild("pm_cauda5", CubeListBuilder.create(), PartPose.offset(0, -4, 3.2f));
        p46.addOrReplaceChild("pm_cauda5_r0", CubeListBuilder.create().texOffs(96, 68).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.4f, -0.4113f, -0.4f)), PartPose.offsetAndRotation(0, -2.7f, 1.5f, -0.507f, 0, 0));
        p46.addOrReplaceChild("pm_cauda5_r1", CubeListBuilder.create().texOffs(76, 119).addBox(-0.5f, -2, -0.5f, 1, 4, 1, new CubeDeformation(-0.15f, -0.0075f, -0.15f)), PartPose.offsetAndRotation(0, -7.1f, 2.2f, 0.306f, 0, 0));
        return LayerDefinition.create(malha, 128, 256);
    }

    public static final AnimationDefinition PROFANA_NASCE = AnimationDefinition.Builder.withLength(0.8f)
            .addAnimation("profana", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.scaleVec(1.12f, 1.12f, 1.12f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 50, -90), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 40, -60), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, -14, 26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 4, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -50, 90), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, -40, 60), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 14, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, -4, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(100, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(100, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ante_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(100, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(100, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 50, 70), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, -20, -18), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -50, -70), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 20, 18), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, -4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(100, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ante_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(100, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(22, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(22, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition PROFANA_RESPIRA = AnimationDefinition.Builder.withLength(2.6f).looping()
            .addAnimation("sp_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 5, 7), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(-9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(16, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(-12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(0, -5, -7), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ante_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(16, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(-12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, 5, 7), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(-9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(16, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(-12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, -5, -7), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ante_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(-9, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(16, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(-12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition PROFANA_GOLPE_D = AnimationDefinition.Builder.withLength(0.9f)
            .addAnimation("sp_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 38, 30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, -64, -16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, -68, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-56, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(28, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ante_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.12f, 1.12f, 1.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(64, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(72, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 38, 30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, -64, -16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, -68, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-56, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(28, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ante_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(1.12f, 1.12f, 1.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(64, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(72, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition PROFANA_GOLPE_E = AnimationDefinition.Builder.withLength(0.9f)
            .addAnimation("sp_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, -38, -30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 64, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 68, 20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ante_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-56, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(28, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ante_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.12f, 1.12f, 1.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(64, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(72, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, -38, -30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 64, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 68, 20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ante_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-56, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(28, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ante_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(1.12f, 1.12f, 1.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(64, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(72, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition PROFANA_GOLPE_TODOS = AnimationDefinition.Builder.withLength(0.9f)
            .addAnimation("sp_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, 20, 52), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, -46, -30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, -48, -32), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, -20, -52), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 46, 30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 48, 32), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(-70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(44, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ante_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.scaleVec(1.15f, 1.15f, 1.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ante_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(-70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(44, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_ante_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.scaleVec(1.15f, 1.15f, 1.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, 50, 20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, -52, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, -54, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, -50, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 52, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 54, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ante_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ante_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_ante_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("profana", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("sp_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("if_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition VIVA_SOBE_1 = AnimationDefinition.Builder.withLength(0.45f)
            .addAnimation("vv_1_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -70), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, 12), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("vv_1_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.15f, 1.2f, 1.15f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("vv_1_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 70), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, -12), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("vv_1_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.15f, 1.2f, 1.15f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR))).build();

    public static final AnimationDefinition VIVA_SOBE_2 = AnimationDefinition.Builder.withLength(0.45f)
            .addAnimation("vv_2_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -70), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, 12), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("vv_2_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.15f, 1.2f, 1.15f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("vv_2_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 70), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, -12), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("vv_2_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.15f, 1.2f, 1.15f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR))).build();

    public static final AnimationDefinition VIVA_SOBE_3 = AnimationDefinition.Builder.withLength(0.45f)
            .addAnimation("vv_3_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 70), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, -12), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("vv_3_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.15f, 1.2f, 1.15f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("vv_3_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -70), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, 12), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("vv_3_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.15f, 1.2f, 1.15f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR))).build();

    public static final AnimationDefinition VIVA_SOBE_4 = AnimationDefinition.Builder.withLength(0.45f)
            .addAnimation("vv_4_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -70), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, 12), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("vv_4_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.15f, 1.2f, 1.15f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("vv_4_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 70), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, -12), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("vv_4_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.15f, 1.2f, 1.15f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.35f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR))).build();

    public static final AnimationDefinition VIVA_NASCE = AnimationDefinition.Builder.withLength(0.5f)
            .addAnimation("viva", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.scaleVec(1.15f, 1.15f, 1.15f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition VIVA_BATE = AnimationDefinition.Builder.withLength(0.4f)
            .addAnimation("viva", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.05f, KeyframeAnimations.scaleVec(0.9f, 0.9f, 0.7f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.scaleVec(1.08f, 1.08f, 1.2f), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.4f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.LINEAR))).build();

    public static final AnimationDefinition PRIMORDIAL_NASCE = AnimationDefinition.Builder.withLength(1.5f)
            .addAnimation("primordial", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.3f, 0.3f, 0.1f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(1.05f, 1, 1.1f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-20, 24, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(10, -20, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(-6, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-20, 24, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(10, -20, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(-6, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-20, 24, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(10, -20, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(-6, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-20, 24, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(10, -20, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(-6, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-20, 24, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(10, -20, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(-6, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-20, 24, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(10, -20, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(-6, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_crina0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_crina1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_crina2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_crina3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_crina4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 70, -90), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 70, -80), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, -10, 40), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, -6, 20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 34, 36), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ombro_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(0.5f, 0.5f, 0.5f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.1f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -70, 90), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, -70, 80), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 10, -40), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, 6, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, -34, -36), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ombro_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(0.5f, 0.5f, 0.5f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.1f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(110, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(110, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ante_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(110, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(110, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_costela_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -60, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, -50, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, 34, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 44, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_costela_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 60, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 50, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, -34, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, -44, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cranio", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(100, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(100, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(90, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cranio", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.scaleVec(0.6f, 0.6f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.1f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_chifre_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.scaleVec(0.7f, 0.7f, 0.7f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.scaleVec(1.15f, 1.15f, 1.15f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_chifre_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.scaleVec(0.08f, 0.08f, 0.08f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.scaleVec(0.7f, 0.7f, 0.7f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.scaleVec(1.15f, 1.15f, 1.15f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition PRIMORDIAL_RESPIRA = AnimationDefinition.Builder.withLength(2.4f).looping()
            .addAnimation("pm_cauda0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(3, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(-3, 4, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, -12, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(3, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(-3, 4, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, -12, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(3, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.75f, KeyframeAnimations.degreeVec(-3, 4, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, -12, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(3, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.95f, KeyframeAnimations.degreeVec(-3, 4, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, -12, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(3, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(-3, 4, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, -12, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(3, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(-3, 4, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, -12, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_crina0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(7, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_crina1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.92f, KeyframeAnimations.degreeVec(7, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_crina2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.04f, KeyframeAnimations.degreeVec(7, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_crina3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.16f, KeyframeAnimations.degreeVec(7, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_crina4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.28f, KeyframeAnimations.degreeVec(7, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(0, 5, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_costela_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 9, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, -5, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_costela_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, -9, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition PRIMORDIAL_GARRA_D = AnimationDefinition.Builder.withLength(0.9f)
            .addAnimation("pb_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 44, 34), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, -62, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, -74, -10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ante_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.5f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1.05f, 1.05f, 1.35f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(56, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(64, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, -16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, -10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, -16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, -10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, -16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, -10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, -16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, -10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, -16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, -10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, -16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, -10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition PRIMORDIAL_GARRA_E = AnimationDefinition.Builder.withLength(0.9f)
            .addAnimation("pb_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, -44, -34), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 62, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 74, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ante_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(-6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ante_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.5f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1.05f, 1.05f, 1.35f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(56, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(64, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, -14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, -14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, -14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, -14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, -14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, -14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition PRIMORDIAL_ESMAGA = AnimationDefinition.Builder.withLength(1.2f)
            .addAnimation("pb_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, 64), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, -40, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(0, -40, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, -64), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 40, 26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(0, 40, 26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-80, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ante_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.4f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.3f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ante_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-80, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ante_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.4f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.3f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cranio", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(16, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_crina0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_crina1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_crina2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_crina3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_crina4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_costela_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 40, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, -14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_costela_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, -40, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition PRIMORDIAL_BOTE = AnimationDefinition.Builder.withLength(1.3f)
            .addAnimation("pb_ombro_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 44, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 60, 30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, -56, -12), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, -58, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ombro_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, -44, -10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, -60, -30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 56, 12), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 58, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ante_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ante_d", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.scaleVec(1.15f, 1.15f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.4f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ante_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_ante_e", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.scaleVec(1.15f, 1.15f, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.scaleVec(1.1f, 1.1f, 1.4f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.scaleVec(1, 1, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cauda5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pm_cranio", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_garra_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pb_garra_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(50, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();
}
