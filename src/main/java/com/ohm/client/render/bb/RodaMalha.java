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

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/quebra_rodas.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class RodaMalha {
    private RodaMalha() {}

    public static LayerDefinition create() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition p1 = raiz.addOrReplaceChild("raiz", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        PartDefinition p2 = p1.addOrReplaceChild("corpo", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-18, -5, -13, 36, 9, 27, new CubeDeformation(0, 0, 0))
                .texOffs(0, 64).addBox(-14.5f, -9.5f, -10.5f, 29, 5, 22, new CubeDeformation(0, -0.1f, 0))
                .texOffs(0, 230).addBox(-9, -12, -7, 18, 3, 15, new CubeDeformation(0, 0, 0))
                .texOffs(0, 36).addBox(-14, 3.2f, -11, 28, 5, 23, new CubeDeformation(0, -0.2f, 0))
                .texOffs(34, 335).addBox(-11, -2.6f, -15.4f, 22, 9, 3, new CubeDeformation(0, 0, 0))
                .texOffs(0, 372).addBox(-7, 5.7f, -14, 14, 4, 5, new CubeDeformation(0, -0.3f, 0))
                .texOffs(0, 91).addBox(-19.5f, -4.3f, -10, 39, 3, 21, new CubeDeformation(-0.1f, -0.3f, 0))
                .texOffs(90, 381).addBox(14.5f, -3, -13.8f, 3, 5, 1, new CubeDeformation(-0.2f, 0, -0.1f))
                .texOffs(38, 372).addBox(10.9f, -3, -13.8f, 3, 8, 1, new CubeDeformation(-0.2f, 0, -0.1f))
                .texOffs(98, 381).addBox(6.1f, -3.3f, -13.8f, 3, 5, 1, new CubeDeformation(-0.2f, -0.3f, -0.1f))
                .texOffs(20, 381).addBox(-9.9f, -3.3f, -13.8f, 3, 7, 1, new CubeDeformation(-0.2f, -0.3f, -0.1f))
                .texOffs(106, 360).addBox(-14.5f, -3.2f, -13.8f, 3, 9, 1, new CubeDeformation(-0.2f, -0.2f, -0.1f))
                .texOffs(106, 381).addBox(-17.9f, -3, -13.8f, 3, 5, 1, new CubeDeformation(-0.2f, 0, -0.1f)), PartPose.offset(0, -22, 0));
        p2.addOrReplaceChild("corpo_r0", CubeListBuilder.create().texOffs(58, 372).addBox(-2.5f, -2.375f, -2.5f, 5, 3, 5, new CubeDeformation(0, -0.125f, 0)), PartPose.offsetAndRotation(11, -8.6f, -6, 0, 0, 0.1047f));
        p2.addOrReplaceChild("corpo_r1", CubeListBuilder.create().texOffs(58, 360).addBox(-3, -3.01f, -3, 6, 4, 6, new CubeDeformation(-0.2f, -0.49f, -0.2f)), PartPose.offsetAndRotation(-5, -11, -5, 0, -0.2967f, 0.0524f));
        p2.addOrReplaceChild("corpo_r2", CubeListBuilder.create().texOffs(82, 360).addBox(-3, -3.1f, -3, 6, 4, 6, new CubeDeformation(0, -0.4f, 0)), PartPose.offsetAndRotation(4, -11.4f, 2, 0, -0.5934f, 0));
        p2.addOrReplaceChild("corpo_r3", CubeListBuilder.create().texOffs(78, 372).addBox(-2.5f, -2.375f, -2.5f, 5, 3, 5, new CubeDeformation(0, -0.125f, 0)), PartPose.offsetAndRotation(-9.5f, -8.8f, 4, 0, -0.0175f, -0.0524f));
        p2.addOrReplaceChild("corpo_r4", CubeListBuilder.create().texOffs(98, 372).addBox(-2.5f, -2.24f, -2.5f, 5, 3, 5, new CubeDeformation(-0.3f, -0.26f, -0.3f)), PartPose.offsetAndRotation(13, -8.6f, 5, 0, -0.3142f, 0.1047f));
        p2.addOrReplaceChild("corpo_r5", CubeListBuilder.create().texOffs(28, 381).addBox(-2, -2.15f, -2, 4, 3, 4, new CubeDeformation(0, -0.35f, 0)), PartPose.offsetAndRotation(-1, -11.2f, 6, 0, -0.6109f, 0.0524f));
        p2.addOrReplaceChild("corpo_r6", CubeListBuilder.create().texOffs(0, 381).addBox(-2.5f, -2.24f, -2.5f, 5, 3, 5, new CubeDeformation(-0.3f, -0.26f, -0.3f)), PartPose.offsetAndRotation(-12.6f, -4.6f, -8.4f, 0, -0.0349f, 0));
        PartDefinition p3 = p2.addOrReplaceChild("olho_d", CubeListBuilder.create()
                .texOffs(114, 381).addBox(-2.4f, -6.7f, -3.6f, 3, 3, 3, new CubeDeformation(-0.2f, -0.3f, -0.3f)), PartPose.offset(-5, -2, -14));
        p3.addOrReplaceChild("olho_d_r0", CubeListBuilder.create().texOffs(44, 381).addBox(-1, -4.6f, -1, 2, 5, 2, new CubeDeformation(-0.3f, 0, -0.3f)), PartPose.offsetAndRotation(0, 0, -0.5f, 0.2443f, 0, -0.1745f));
        PartDefinition p4 = p2.addOrReplaceChild("olho_e", CubeListBuilder.create()
                .texOffs(0, 389).addBox(-0.6f, -6.7f, -3.6f, 3, 3, 3, new CubeDeformation(-0.2f, -0.3f, -0.3f)), PartPose.offset(5, -2, -14));
        p4.addOrReplaceChild("olho_e_r0", CubeListBuilder.create().texOffs(52, 381).addBox(-1, -4.6f, -1, 2, 5, 2, new CubeDeformation(-0.3f, 0, -0.3f)), PartPose.offsetAndRotation(0, 0, -0.5f, 0.2443f, 0, 0.1745f));
        p2.addOrReplaceChild("queixada_d", CubeListBuilder.create()
                .texOffs(12, 389).addBox(-1.6f, -1, -2.7f, 4, 3, 3, new CubeDeformation(0, 0, -0.3f))
                .texOffs(40, 389).addBox(0.8f, 1.1f, -3.2f, 2, 3, 2, new CubeDeformation(-0.2f, -0.3f, -0.2f)), PartPose.offset(-3, 6.6f, -14.6f));
        p2.addOrReplaceChild("queixada_e", CubeListBuilder.create()
                .texOffs(26, 389).addBox(-2.4f, -1, -2.7f, 4, 3, 3, new CubeDeformation(0, 0, -0.3f))
                .texOffs(48, 389).addBox(-2.8f, 1.1f, -3.2f, 2, 3, 2, new CubeDeformation(-0.2f, -0.3f, -0.2f)), PartPose.offset(3, 6.6f, -14.6f));
        PartDefinition p7 = p2.addOrReplaceChild("perna_0_d", CubeListBuilder.create(), PartPose.offset(-17, 0, -8));
        p7.addOrReplaceChild("perna_0_d_r0", CubeListBuilder.create().texOffs(0, 265).addBox(-15, -3.4f, -3.5f, 17, 7, 7, new CubeDeformation(-0.4f, -0.4f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.3665f));
        PartDefinition p8 = p7.addOrReplaceChild("canela_0_d", CubeListBuilder.create(), PartPose.offset(-13.4f, -5, 0));
        p8.addOrReplaceChild("canela_0_d_r0", CubeListBuilder.create().texOffs(90, 248).addBox(-3.9f, -2.6f, -4, 7, 6, 8, new CubeDeformation(-0.3f, 0, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.1745f));
        p8.addOrReplaceChild("canela_0_d_r1", CubeListBuilder.create().texOffs(60, 163).addBox(-2.8f, 1.8f, -3, 5, 17, 6, new CubeDeformation(0, -0.2f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.1745f));
        p8.addOrReplaceChild("canela_0_d_r2", CubeListBuilder.create().texOffs(48, 321).addBox(-1.6f, 17.75f, -2, 3, 9, 4, new CubeDeformation(0, -0.25f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.1745f));
        p8.addOrReplaceChild("canela_0_d_r3", CubeListBuilder.create().texOffs(84, 335).addBox(-3.5f, 3.3f, -1.6f, 1, 9, 3, new CubeDeformation(-0.1f, -0.3f, 0)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.1745f));
        PartDefinition p9 = p2.addOrReplaceChild("perna_0_e", CubeListBuilder.create(), PartPose.offset(17, 0, -8));
        p9.addOrReplaceChild("perna_0_e_r0", CubeListBuilder.create().texOffs(78, 265).addBox(-2, -3.4f, -3.5f, 17, 7, 7, new CubeDeformation(-0.4f, -0.4f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.3665f));
        PartDefinition p10 = p9.addOrReplaceChild("canela_0_e", CubeListBuilder.create(), PartPose.offset(13.4f, -5, 0));
        p10.addOrReplaceChild("canela_0_e_r0", CubeListBuilder.create().texOffs(48, 265).addBox(-3.1f, -2.6f, -4, 7, 6, 8, new CubeDeformation(-0.3f, 0, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        p10.addOrReplaceChild("canela_0_e_r1", CubeListBuilder.create().texOffs(82, 163).addBox(-2.2f, 1.8f, -3, 5, 17, 6, new CubeDeformation(0, -0.2f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        p10.addOrReplaceChild("canela_0_e_r2", CubeListBuilder.create().texOffs(62, 321).addBox(-1.4f, 17.75f, -2, 3, 9, 4, new CubeDeformation(0, -0.25f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        p10.addOrReplaceChild("canela_0_e_r3", CubeListBuilder.create().texOffs(92, 335).addBox(2.5f, 3.3f, -1.6f, 1, 9, 3, new CubeDeformation(-0.1f, -0.3f, 0)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        PartDefinition p11 = p2.addOrReplaceChild("perna_1_d", CubeListBuilder.create(), PartPose.offset(-17, 0, 1.4f));
        p11.addOrReplaceChild("perna_1_d_r0", CubeListBuilder.create().texOffs(30, 279).addBox(-15, -3.4f, -3.5f, 17, 7, 7, new CubeDeformation(-0.4f, -0.4f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.3665f));
        PartDefinition p12 = p11.addOrReplaceChild("canela_1_d", CubeListBuilder.create(), PartPose.offset(-13.4f, -5, 0));
        p12.addOrReplaceChild("canela_1_d_r0", CubeListBuilder.create().texOffs(0, 279).addBox(-3.9f, -2.6f, -4, 7, 6, 8, new CubeDeformation(-0.3f, 0, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.1745f));
        p12.addOrReplaceChild("canela_1_d_r1", CubeListBuilder.create().texOffs(104, 163).addBox(-2.8f, 1.8f, -3, 5, 17, 6, new CubeDeformation(0, -0.2f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.1745f));
        p12.addOrReplaceChild("canela_1_d_r2", CubeListBuilder.create().texOffs(76, 321).addBox(-1.6f, 17.75f, -2, 3, 9, 4, new CubeDeformation(0, -0.25f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.1745f));
        p12.addOrReplaceChild("canela_1_d_r3", CubeListBuilder.create().texOffs(100, 335).addBox(-3.5f, 3.3f, -1.6f, 1, 9, 3, new CubeDeformation(-0.1f, -0.3f, 0)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.1745f));
        PartDefinition p13 = p2.addOrReplaceChild("perna_1_e", CubeListBuilder.create(), PartPose.offset(17, 0, 1.4f));
        p13.addOrReplaceChild("perna_1_e_r0", CubeListBuilder.create().texOffs(0, 293).addBox(-2, -3.4f, -3.5f, 17, 7, 7, new CubeDeformation(-0.4f, -0.4f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.3665f));
        PartDefinition p14 = p13.addOrReplaceChild("canela_1_e", CubeListBuilder.create(), PartPose.offset(13.4f, -5, 0));
        p14.addOrReplaceChild("canela_1_e_r0", CubeListBuilder.create().texOffs(78, 279).addBox(-3.1f, -2.6f, -4, 7, 6, 8, new CubeDeformation(-0.3f, 0, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        p14.addOrReplaceChild("canela_1_e_r1", CubeListBuilder.create().texOffs(0, 187).addBox(-2.2f, 1.8f, -3, 5, 17, 6, new CubeDeformation(0, -0.2f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        p14.addOrReplaceChild("canela_1_e_r2", CubeListBuilder.create().texOffs(90, 321).addBox(-1.4f, 17.75f, -2, 3, 9, 4, new CubeDeformation(0, -0.25f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        p14.addOrReplaceChild("canela_1_e_r3", CubeListBuilder.create().texOffs(108, 335).addBox(2.5f, 3.3f, -1.6f, 1, 9, 3, new CubeDeformation(-0.1f, -0.3f, 0)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        PartDefinition p15 = p2.addOrReplaceChild("perna_2_d", CubeListBuilder.create(), PartPose.offset(-17, 0, 10.8f));
        p15.addOrReplaceChild("perna_2_d_r0", CubeListBuilder.create().texOffs(78, 293).addBox(-15, -3.4f, -3.5f, 17, 7, 7, new CubeDeformation(-0.4f, -0.4f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.3665f));
        PartDefinition p16 = p15.addOrReplaceChild("canela_2_d", CubeListBuilder.create(), PartPose.offset(-13.4f, -5, 0));
        p16.addOrReplaceChild("canela_2_d_r0", CubeListBuilder.create().texOffs(48, 293).addBox(-3.9f, -2.6f, -4, 7, 6, 8, new CubeDeformation(-0.3f, 0, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.1745f));
        p16.addOrReplaceChild("canela_2_d_r1", CubeListBuilder.create().texOffs(22, 187).addBox(-2.8f, 1.8f, -3, 5, 17, 6, new CubeDeformation(0, -0.2f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.1745f));
        p16.addOrReplaceChild("canela_2_d_r2", CubeListBuilder.create().texOffs(104, 321).addBox(-1.6f, 17.75f, -2, 3, 9, 4, new CubeDeformation(0, -0.25f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.1745f));
        p16.addOrReplaceChild("canela_2_d_r3", CubeListBuilder.create().texOffs(116, 335).addBox(-3.5f, 3.3f, -1.6f, 1, 9, 3, new CubeDeformation(-0.1f, -0.3f, 0)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.1745f));
        PartDefinition p17 = p2.addOrReplaceChild("perna_2_e", CubeListBuilder.create(), PartPose.offset(17, 0, 10.8f));
        p17.addOrReplaceChild("perna_2_e_r0", CubeListBuilder.create().texOffs(30, 307).addBox(-2, -3.4f, -3.5f, 17, 7, 7, new CubeDeformation(-0.4f, -0.4f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.3665f));
        PartDefinition p18 = p17.addOrReplaceChild("canela_2_e", CubeListBuilder.create(), PartPose.offset(13.4f, -5, 0));
        p18.addOrReplaceChild("canela_2_e_r0", CubeListBuilder.create().texOffs(0, 307).addBox(-3.1f, -2.6f, -4, 7, 6, 8, new CubeDeformation(-0.3f, 0, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        p18.addOrReplaceChild("canela_2_e_r1", CubeListBuilder.create().texOffs(44, 187).addBox(-2.2f, 1.8f, -3, 5, 17, 6, new CubeDeformation(0, -0.2f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        p18.addOrReplaceChild("canela_2_e_r2", CubeListBuilder.create().texOffs(0, 335).addBox(-1.4f, 17.75f, -2, 3, 9, 4, new CubeDeformation(0, -0.25f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        p18.addOrReplaceChild("canela_2_e_r3", CubeListBuilder.create().texOffs(0, 348).addBox(2.5f, 3.3f, -1.6f, 1, 9, 3, new CubeDeformation(-0.1f, -0.3f, 0)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        PartDefinition p19 = p2.addOrReplaceChild("gancho", CubeListBuilder.create()
                .texOffs(0, 321).addBox(-3.3f, -2.8f, -5.6f, 7, 7, 7, new CubeDeformation(-0.3f, -0.2f, 0)), PartPose.offset(-17, -3, -9));
        p19.addOrReplaceChild("gancho_r0", CubeListBuilder.create().texOffs(66, 230).addBox(-2.5f, -6.5f, -2.5f, 5, 13, 5, new CubeDeformation(0, -0.0969f, 0)), PartPose.offsetAndRotation(-6, -4, -3, 0, 0, -0.8961f));
        PartDefinition p20 = p19.addOrReplaceChild("gancho_mao", CubeListBuilder.create()
                .texOffs(78, 307).addBox(-3.5f, -4, -3.5f, 7, 7, 7, new CubeDeformation(-0.1f, 0, -0.1f)), PartPose.offset(-11, -9, -3));
        p20.addOrReplaceChild("gancho_mao_r0", CubeListBuilder.create().texOffs(14, 335).addBox(-2.5f, -4, -2.5f, 5, 8, 5, new CubeDeformation(-0.2f, -0.4645f, -0.2f)), PartPose.offsetAndRotation(-1.5f, -5.5f, 0, 0, 0, -0.1419f));
        p20.addOrReplaceChild("gancho_mao_r1", CubeListBuilder.create().texOffs(8, 348).addBox(-2, -4, -2, 4, 8, 4, new CubeDeformation(0, -0.3944f, 0)), PartPose.offsetAndRotation(0, -11, 0, 0, 0, 0.588f));
        p20.addOrReplaceChild("gancho_mao_r2", CubeListBuilder.create().texOffs(42, 360).addBox(-2, -3.5f, -2, 4, 7, 4, new CubeDeformation(-0.4f, -0.1474f, -0.4f)), PartPose.offsetAndRotation(4.4f, -14.4f, 0, 0, 0, 1.268f));
        p20.addOrReplaceChild("gancho_mao_r3", CubeListBuilder.create().texOffs(46, 372).addBox(-1.5f, -3, -1.5f, 3, 6, 3, new CubeDeformation(-0.4f, -0.1399f, -0.4f)), PartPose.offsetAndRotation(9.3f, -13.7f, 0, 0, 0, 2.2073f));
        PartDefinition p21 = p2.addOrReplaceChild("roda_braco", CubeListBuilder.create()
                .texOffs(32, 210).addBox(-4, -4.6f, -7.3f, 9, 9, 10, new CubeDeformation(-0.4f, 0, -0.3f)), PartPose.offset(17, -3, -9));
        p21.addOrReplaceChild("roda_braco_r0", CubeListBuilder.create().texOffs(66, 187).addBox(-4, -7, -4, 8, 14, 8, new CubeDeformation(-0.3f, -0.4808f, -0.3f)), PartPose.offsetAndRotation(6.5f, -4.5f, -3, 0, 0, 1.0041f));
        p21.addOrReplaceChild("roda_braco_r1", CubeListBuilder.create().texOffs(0, 210).addBox(-4, -6, -4, 8, 12, 8, new CubeDeformation(0, -0.4098f, 0)), PartPose.offsetAndRotation(13, -11.5f, -3, 0, 0, 0.1798f));
        p21.addOrReplaceChild("roda_braco_r2", CubeListBuilder.create().texOffs(70, 210).addBox(-2, -7.5f, -2, 4, 15, 4, new CubeDeformation(-0.4f, -0.4822f, -0.4f)), PartPose.offsetAndRotation(13.5f, -23, -3, 0, 0, -0.0714f));
        PartDefinition p22 = p21.addOrReplaceChild("roda_solta", CubeListBuilder.create(), PartPose.offset(13, -31, -3));
        PartDefinition p23 = p22.addOrReplaceChild("roda", CubeListBuilder.create()
                .texOffs(86, 230).addBox(-3, -3, -5.5f, 6, 6, 11, new CubeDeformation(0, 0, -0.1f)), PartPose.offset(0, 0, 0));
        p23.addOrReplaceChild("roda_r0", CubeListBuilder.create().texOffs(56, 389).addBox(-4.5f, -16, -4.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -1.7453f));
        p23.addOrReplaceChild("roda_r1", CubeListBuilder.create().texOffs(78, 389).addBox(-4.5f, -16, 2.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -1.7453f));
        p23.addOrReplaceChild("roda_r2", CubeListBuilder.create().texOffs(0, 115).addBox(-1, -21, -6.5f, 2, 11, 13, new CubeDeformation(-0.3f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -1.7453f));
        p23.addOrReplaceChild("roda_r3", CubeListBuilder.create().texOffs(58, 248).addBox(-1, -13.7f, -3.9f, 2, 13, 2, new CubeDeformation(0, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -1.7453f));
        p23.addOrReplaceChild("roda_r4", CubeListBuilder.create().texOffs(100, 389).addBox(-3, -16.4f, -5.3f, 6, 4, 1, new CubeDeformation(-0.4f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -1.7453f));
        p23.addOrReplaceChild("roda_r5", CubeListBuilder.create().texOffs(24, 348).addBox(-3.65f, -17.4f, -5.3f, 3, 2, 10, new CubeDeformation(-0.25f, -0.4f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -1.7453f));
        p23.addOrReplaceChild("roda_r6", CubeListBuilder.create().texOffs(0, 395).addBox(-4.5f, -16, -4.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -2.2689f));
        p23.addOrReplaceChild("roda_r7", CubeListBuilder.create().texOffs(22, 395).addBox(-4.5f, -16, 2.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -2.2689f));
        p23.addOrReplaceChild("roda_r8", CubeListBuilder.create().texOffs(30, 115).addBox(-1, -21, -6.5f, 2, 11, 13, new CubeDeformation(-0.3f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -2.2689f));
        p23.addOrReplaceChild("roda_r9", CubeListBuilder.create().texOffs(44, 395).addBox(-4.5f, -16, -4.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -2.7925f));
        p23.addOrReplaceChild("roda_r10", CubeListBuilder.create().texOffs(66, 395).addBox(-4.5f, -16, 2.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -2.7925f));
        p23.addOrReplaceChild("roda_r11", CubeListBuilder.create().texOffs(60, 115).addBox(-1, -21, -6.5f, 2, 11, 13, new CubeDeformation(-0.3f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -2.7925f));
        p23.addOrReplaceChild("roda_r12", CubeListBuilder.create().texOffs(50, 348).addBox(-3.65f, -17.4f, -5.3f, 3, 2, 10, new CubeDeformation(-0.25f, -0.4f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -2.7925f));
        p23.addOrReplaceChild("roda_r13", CubeListBuilder.create().texOffs(88, 395).addBox(-4.5f, -16, -4.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 2.9671f));
        p23.addOrReplaceChild("roda_r14", CubeListBuilder.create().texOffs(0, 400).addBox(-4.5f, -16, 2.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 2.9671f));
        p23.addOrReplaceChild("roda_r15", CubeListBuilder.create().texOffs(90, 115).addBox(-1, -21, -6.5f, 2, 11, 13, new CubeDeformation(-0.3f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 2.9671f));
        p23.addOrReplaceChild("roda_r16", CubeListBuilder.create().texOffs(66, 248).addBox(-1, -13.7f, -3.9f, 2, 13, 2, new CubeDeformation(0, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 2.9671f));
        p23.addOrReplaceChild("roda_r17", CubeListBuilder.create().texOffs(22, 400).addBox(-3, -16.4f, -5.3f, 6, 4, 1, new CubeDeformation(-0.4f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 2.9671f));
        p23.addOrReplaceChild("roda_r18", CubeListBuilder.create().texOffs(36, 400).addBox(-4.5f, -16, -4.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 2.4435f));
        p23.addOrReplaceChild("roda_r19", CubeListBuilder.create().texOffs(58, 400).addBox(-4.5f, -16, 2.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 2.4435f));
        p23.addOrReplaceChild("roda_r20", CubeListBuilder.create().texOffs(0, 139).addBox(-1, -21, -6.5f, 2, 11, 13, new CubeDeformation(-0.3f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 2.4435f));
        p23.addOrReplaceChild("roda_r21", CubeListBuilder.create().texOffs(76, 348).addBox(-3.65f, -17.4f, -5.3f, 3, 2, 10, new CubeDeformation(-0.25f, -0.4f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 2.4435f));
        p23.addOrReplaceChild("roda_r22", CubeListBuilder.create().texOffs(80, 400).addBox(-4.5f, -16, -4.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.9199f));
        p23.addOrReplaceChild("roda_r23", CubeListBuilder.create().texOffs(102, 400).addBox(-4.5f, -16, 2.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.9199f));
        p23.addOrReplaceChild("roda_r24", CubeListBuilder.create().texOffs(30, 139).addBox(-1, -21, -6.5f, 2, 11, 13, new CubeDeformation(-0.3f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.9199f));
        p23.addOrReplaceChild("roda_r25", CubeListBuilder.create().texOffs(0, 405).addBox(-4.5f, -16, -4.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.3963f));
        p23.addOrReplaceChild("roda_r26", CubeListBuilder.create().texOffs(22, 405).addBox(-4.5f, -16, 2.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.3963f));
        p23.addOrReplaceChild("roda_r27", CubeListBuilder.create().texOffs(60, 139).addBox(-1, -21, -6.5f, 2, 11, 13, new CubeDeformation(-0.3f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.3963f));
        p23.addOrReplaceChild("roda_r28", CubeListBuilder.create().texOffs(74, 248).addBox(-1, -13.7f, -3.9f, 2, 13, 2, new CubeDeformation(0, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.3963f));
        p23.addOrReplaceChild("roda_r29", CubeListBuilder.create().texOffs(44, 405).addBox(-3, -16.4f, -5.3f, 6, 4, 1, new CubeDeformation(-0.4f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.3963f));
        p23.addOrReplaceChild("roda_r30", CubeListBuilder.create().texOffs(102, 348).addBox(-3.65f, -17.4f, -5.3f, 3, 2, 10, new CubeDeformation(-0.25f, -0.4f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.3963f));
        p23.addOrReplaceChild("roda_r31", CubeListBuilder.create().texOffs(58, 405).addBox(-4.5f, -16, -4.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.8727f));
        p23.addOrReplaceChild("roda_r32", CubeListBuilder.create().texOffs(80, 405).addBox(-4.5f, -16, 2.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.8727f));
        p23.addOrReplaceChild("roda_r33", CubeListBuilder.create().texOffs(90, 139).addBox(-1, -21, -6.5f, 2, 11, 13, new CubeDeformation(-0.3f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.8727f));
        p23.addOrReplaceChild("roda_r34", CubeListBuilder.create().texOffs(102, 405).addBox(-4.5f, -16, -4.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.3491f));
        p23.addOrReplaceChild("roda_r35", CubeListBuilder.create().texOffs(0, 410).addBox(-4.5f, -16, 2.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.3491f));
        p23.addOrReplaceChild("roda_r36", CubeListBuilder.create().texOffs(0, 163).addBox(-1, -21, -6.5f, 2, 11, 13, new CubeDeformation(-0.3f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.3491f));
        p23.addOrReplaceChild("roda_r37", CubeListBuilder.create().texOffs(0, 360).addBox(-3.65f, -17.4f, -5.3f, 3, 2, 10, new CubeDeformation(-0.25f, -0.4f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.3491f));
        p23.addOrReplaceChild("roda_r38", CubeListBuilder.create().texOffs(22, 410).addBox(-4.5f, -16, -4.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        p23.addOrReplaceChild("roda_r39", CubeListBuilder.create().texOffs(44, 410).addBox(-4.5f, -16, 2.8f, 9, 3, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        p23.addOrReplaceChild("roda_r40", CubeListBuilder.create().texOffs(30, 163).addBox(-1, -21, -6.5f, 2, 11, 13, new CubeDeformation(-0.3f, -0.4f, -0.1f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        p23.addOrReplaceChild("roda_r41", CubeListBuilder.create().texOffs(82, 248).addBox(-1, -13.7f, -3.9f, 2, 13, 2, new CubeDeformation(0, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        p23.addOrReplaceChild("roda_r42", CubeListBuilder.create().texOffs(66, 410).addBox(-3, -16.4f, -5.3f, 6, 4, 1, new CubeDeformation(-0.4f, 0, -0.2f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        p23.addOrReplaceChild("roda_r43", CubeListBuilder.create().texOffs(0, 248).addBox(-1.5f, -1.5f, -7, 3, 3, 14, new CubeDeformation(-0.1f, -0.1f, 0)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.7854f));
        PartDefinition p24 = p21.addOrReplaceChild("roda_mandibula", CubeListBuilder.create(), PartPose.offset(7, -16, -3));
        p24.addOrReplaceChild("roda_mandibula_r0", CubeListBuilder.create().texOffs(34, 248).addBox(-3, -5, -3, 6, 10, 6, new CubeDeformation(0, -0.4294f, 0)), PartPose.offsetAndRotation(-0.5f, -0.8f, 0, 0, 0, -1.3949f));
        p24.addOrReplaceChild("roda_mandibula_r1", CubeListBuilder.create().texOffs(28, 321).addBox(-2.5f, -4.5f, -2.5f, 5, 9, 5, new CubeDeformation(0, -0.1988f, 0)), PartPose.offsetAndRotation(-7.5f, -3.5f, 0, 0, 0, -0.9505f));
        p24.addOrReplaceChild("roda_mandibula_r2", CubeListBuilder.create().texOffs(26, 360).addBox(-2, -4, -2, 4, 8, 4, new CubeDeformation(-0.2f, -0.2879f, -0.2f)), PartPose.offsetAndRotation(-11.9f, -8.7f, 0, 0, 0, -0.4758f));
        p24.addOrReplaceChild("roda_mandibula_r3", CubeListBuilder.create().texOffs(60, 381).addBox(-1, -2.6f, -1.5f, 2, 4, 3, new CubeDeformation(-0.1f, -0.4f, -0.3f)), PartPose.offsetAndRotation(-2, -4.4f, 0, 0, 0, 0.4189f));
        p24.addOrReplaceChild("roda_mandibula_r4", CubeListBuilder.create().texOffs(70, 381).addBox(-1, -2.6f, -1.5f, 2, 4, 3, new CubeDeformation(-0.1f, -0.4f, -0.3f)), PartPose.offsetAndRotation(-5.6f, -6, 0, 0, 0, 0.4189f));
        p24.addOrReplaceChild("roda_mandibula_r5", CubeListBuilder.create().texOffs(80, 381).addBox(-1, -2.6f, -1.5f, 2, 4, 3, new CubeDeformation(-0.1f, -0.4f, -0.3f)), PartPose.offsetAndRotation(-8.8f, -8.8f, 0, 0, 0, 0.4189f));
        return LayerDefinition.create(malha, 128, 512);
    }

    public static final AnimationDefinition RESPIRA = AnimationDefinition.Builder.withLength(4).looping()
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.posVec(0, -0.8f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, 5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda_mandibula", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho_mao", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 0, 7), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("olho_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, 14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.8f, KeyframeAnimations.degreeVec(0, -8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("olho_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, 8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.8f, KeyframeAnimations.degreeVec(0, -14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition ANDA = AnimationDefinition.Builder.withLength(1.4f).looping()
            .addAnimation("perna_0_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -22, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 0, 15), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 22, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.05f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, -22, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_0_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 22, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, -22, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.05f, KeyframeAnimations.degreeVec(0, 0, -15), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, 22, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 22, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, -22, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.05f, KeyframeAnimations.degreeVec(0, 0, 15), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, 22, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -22, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 0, -15), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 22, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.05f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, -22, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, -22, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 0, 15), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 22, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.05f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, -22, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 22, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, -22, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.05f, KeyframeAnimations.degreeVec(0, 0, -15), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, 22, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 3, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, -3, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, 3, 3), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, -1.2f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.posVec(0, 1, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.posVec(0, -1.2f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.05f, KeyframeAnimations.posVec(0, 1, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.posVec(0, -1.2f, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda_braco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(3, 0, -4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(-2, 0, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(3, 0, -4), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 12), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, 0, -8), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho_mao", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, 0, 8), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition PINCA = AnimationDefinition.Builder.withLength(2.2f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(-5, 20, 4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(-5, 21, 4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(9, -26, -2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(6, -18, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.posVec(0, -2, -5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(-10, 0, -10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(-38, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(-40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(98, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(88, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(84, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho_mao", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 0, 24), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(-32, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("queixada_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(0, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("queixada_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(0, 0, 20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda_braco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition REBOTE = AnimationDefinition.Builder.withLength(2.95f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-4, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(4, 2, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-6, 24, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(-6, 26, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.65f, KeyframeAnimations.degreeVec(7, -32, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(5, -24, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.65f, KeyframeAnimations.posVec(0, -2, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.95f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-20, 0, -46), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(-24, 0, -50), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.65f, KeyframeAnimations.degreeVec(94, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(80, 0, 8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho_mao", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 0, -36), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(0, 0, -40), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.65f, KeyframeAnimations.degreeVec(32, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.15f, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("queixada_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 0, -24), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.65f, KeyframeAnimations.degreeVec(0, 0, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("queixada_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 0, 24), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.65f, KeyframeAnimations.degreeVec(0, 0, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition RODA_SOLTA = AnimationDefinition.Builder.withLength(4.05f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-4, -14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-8, 10, 5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(-12, -10, 5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(-12, -10, 5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(-8, 0, 7), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.5f, KeyframeAnimations.degreeVec(3, 0, -2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.05f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda_braco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-16, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(-34, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(-56, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(-58, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.5f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.05f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, -60), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 60), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(0, 0, 280), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 360), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.75f, KeyframeAnimations.degreeVec(0, 0, 390), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.9f, KeyframeAnimations.degreeVec(0, 0, 486), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.05f, KeyframeAnimations.degreeVec(0, 0, 580), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 675), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(0, 0, 780), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, 860), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.55f, KeyframeAnimations.degreeVec(0, 0, 780), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.7f, KeyframeAnimations.degreeVec(0, 0, 690), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.85f, KeyframeAnimations.degreeVec(0, 0, 610), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.95f, KeyframeAnimations.degreeVec(0, 0, 570), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(0, 0, 60), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.05f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.4f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.85f, KeyframeAnimations.degreeVec(-40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.05f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda_solta", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.75f, KeyframeAnimations.degreeVec(0, 90, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.9f, KeyframeAnimations.degreeVec(0, 90, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.05f, KeyframeAnimations.degreeVec(0, 90, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 90, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(0, 90, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 90, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.55f, KeyframeAnimations.degreeVec(0, 90, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.7f, KeyframeAnimations.degreeVec(0, 90, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.85f, KeyframeAnimations.degreeVec(0, 90, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.95f, KeyframeAnimations.degreeVec(0, 90, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.05f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda_solta", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.75f, KeyframeAnimations.posVec(-30, -35.4f, 0.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.9f, KeyframeAnimations.posVec(-30, -35.4f, -32.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.05f, KeyframeAnimations.posVec(-30, -35.4f, -66.4f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.posVec(-30, -35.4f, -100), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.posVec(-30, -35.4f, -100), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.posVec(-30, -35.4f, -100), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.55f, KeyframeAnimations.posVec(-30, -35.4f, -69.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.7f, KeyframeAnimations.posVec(-30, -35.4f, -39.2f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.85f, KeyframeAnimations.posVec(-30, -35.4f, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.95f, KeyframeAnimations.posVec(-30, -35.4f, 7.2f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.05f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_0_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 10, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.05f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_0_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, -10, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.05f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.05f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.05f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, -10, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.05f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 10, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.05f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho_mao", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.3f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.85f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.05f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition VAZANTE = AnimationDefinition.Builder.withLength(2.65f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, -18, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-3, -38, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-3, -40, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(5, 42, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.9f, KeyframeAnimations.degreeVec(4, 34, -4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.65f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.posVec(0, 2, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.posVec(0, 2, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.posVec(0, -4, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.9f, KeyframeAnimations.posVec(0, -3, -2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.65f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda_braco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(20, -6, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(34, -16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(36, -16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(84, 12, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.9f, KeyframeAnimations.degreeVec(78, 8, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.65f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, -40), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 0, -120), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, -130), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(0, 0, 260), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.9f, KeyframeAnimations.degreeVec(0, 0, 330), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.65f, KeyframeAnimations.degreeVec(0, 0, 360), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda_mandibula", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 0, -18), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(0, 0, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.65f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(10, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(-16, 0, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.65f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_0_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(0, -8, -5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.65f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_0_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(0, 8, 5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.65f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(0, 0, -5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.65f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(0, 0, 5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.65f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(0, 8, -5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.65f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.55f, KeyframeAnimations.degreeVec(0, -8, 5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.65f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition ARRANCADA = AnimationDefinition.Builder.withLength(4.8f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 34, 4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 66, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 72, 12), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 72, 12), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.95f, KeyframeAnimations.degreeVec(0, 72, -10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 70, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.degreeVec(0, 72, -10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.5f, KeyframeAnimations.degreeVec(0, 70, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.8f, KeyframeAnimations.degreeVec(0, 58, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.posVec(0, 2, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.posVec(0, -5, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.posVec(0, 1, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.posVec(0, -7, 5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.posVec(0, -7, 5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.95f, KeyframeAnimations.posVec(0, 1, -4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.posVec(0, 2.5f, -4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.9f, KeyframeAnimations.posVec(0, 1, -4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.5f, KeyframeAnimations.posVec(0, 1, -4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.8f, KeyframeAnimations.posVec(0, -4, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.8f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda_braco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, -10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 0, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.95f, KeyframeAnimations.degreeVec(0, 0, -12), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.5f, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.8f, KeyframeAnimations.degreeVec(0, 0, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_0_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, -16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_0_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, -16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, -16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 0, 8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 0, 8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, -16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, -16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.95f, KeyframeAnimations.degreeVec(0, -16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(0, 16, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 0, 8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.95f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 0, 40), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 60), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.5f, KeyframeAnimations.degreeVec(0, 0, 600), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.8f, KeyframeAnimations.degreeVec(0, 0, 720), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 0, 24), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.95f, KeyframeAnimations.degreeVec(0, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("queixada_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 0, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("queixada_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 0, 26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.8f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition CHEIA = AnimationDefinition.Builder.withLength(4.3f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-14, 5, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(-17, -5, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(-18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.1f, KeyframeAnimations.degreeVec(7, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.posVec(0, 2, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.posVec(0, 5, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.posVec(0, 7, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.posVec(0, 8, 3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.posVec(0, -9, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.posVec(0, -6, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.1f, KeyframeAnimations.posVec(0, -8, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.3f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda_braco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-18, 0, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-30, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(-34, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(72, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(66, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.1f, KeyframeAnimations.degreeVec(70, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 120), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 480), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 900), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 1260), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(0, 0, 1440), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.3f, KeyframeAnimations.degreeVec(0, 0, 1440), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(-24, 0, -10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(-46, 0, -24), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(-50, 0, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(90, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.1f, KeyframeAnimations.degreeVec(84, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho_mao", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_0_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, -16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(0, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.1f, KeyframeAnimations.degreeVec(0, 0, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_0_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.1f, KeyframeAnimations.degreeVec(0, 0, -10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, -16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(0, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.1f, KeyframeAnimations.degreeVec(0, 0, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.1f, KeyframeAnimations.degreeVec(0, 0, -10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, -16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(0, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.1f, KeyframeAnimations.degreeVec(0, 0, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.35f, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.1f, KeyframeAnimations.degreeVec(0, 0, -10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4.3f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition EXPOSTO = AnimationDefinition.Builder.withLength(2.2f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 70, -8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, 52, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 14, 30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(0, 14, 25), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 14, 29), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.15f, KeyframeAnimations.degreeVec(0, 18, 27), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 12, 30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 14, 28), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(0, 4, -6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.posVec(0, 9, 5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.posVec(0, 11, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.posVec(0, 11, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.posVec(0, 2, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda_braco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, 0, -40), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 62), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(0, 0, 55), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 0, 60), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 60), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_0_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, 0, 26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, -22), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 10, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.15f, KeyframeAnimations.degreeVec(0, -10, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 10, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, -18), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_0_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, 0, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 22), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, -10, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.15f, KeyframeAnimations.degreeVec(0, 10, 26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, -10, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 18), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, 0, 26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, -22), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.15f, KeyframeAnimations.degreeVec(0, 0, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 0, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, -18), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, 0, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 22), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.15f, KeyframeAnimations.degreeVec(0, 0, 26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 18), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, 0, 26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, -22), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, -10, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.15f, KeyframeAnimations.degreeVec(0, 10, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, -10, -14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, -18), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, 0, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 22), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 10, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.15f, KeyframeAnimations.degreeVec(0, -10, 26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(0, 10, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 18), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 40), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(0, 0, 20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85f, KeyframeAnimations.degreeVec(0, 0, 30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda_mandibula", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, -46), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, -40), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(34, 0, -40), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.15f, KeyframeAnimations.degreeVec(20, 0, -30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.45f, KeyframeAnimations.degreeVec(36, 0, -42), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(30, 0, -36), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho_mao", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 40), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("queixada_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, -34), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, -26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("queixada_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45f, KeyframeAnimations.degreeVec(0, 0, 34), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.8f, KeyframeAnimations.degreeVec(0, 0, 26), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition QUEBRADA = AnimationDefinition.Builder.withLength(1.7f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(8, 0, 9), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(7, 0, 8), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.posVec(0, -9, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.posVec(0, -9, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda_braco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(34, 0, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(32, 0, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(40, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(38, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_0_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_0_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, 20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, 20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, -20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, 20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.3f, KeyframeAnimations.degreeVec(0, 0, 20), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition MORTE = AnimationDefinition.Builder.withLength(0.9f)
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(8, 0, 12), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(4, 0, 10), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.posVec(0, -13, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.posVec(0, -13, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("roda_braco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(60, 0, 30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(62, 0, 30), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("gancho", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(70, 0, -30), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(70, 0, -30), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_0_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, -32), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, -32), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_0_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 32), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 32), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, -32), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, -32), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_1_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 32), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 32), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, -32), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, -32), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_2_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(0, 0, 32), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 32), AnimationChannel.Interpolations.CATMULLROM))).build();
}
