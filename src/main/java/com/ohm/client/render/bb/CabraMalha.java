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

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/cabra_haldrik.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class CabraMalha {
    private CabraMalha() {}

    public static LayerDefinition create() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition p1 = raiz.addOrReplaceChild("raiz", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        PartDefinition p2 = p1.addOrReplaceChild("corpo", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5, -5, -8.2f, 10, 9, 17, new CubeDeformation(-0.4f, 0, -0.2f))
                .texOffs(44, 26).addBox(-4.5f, -6.1f, -10.4f, 9, 10, 3, new CubeDeformation(-0.3f, -0.3f, 0))
                .texOffs(44, 40).addBox(-3.5f, -7.4f, -8.8f, 7, 3, 8, new CubeDeformation(-0.1f, -0.2f, -0.2f))
                .texOffs(74, 40).addBox(-4.5f, -4.8f, 8, 9, 8, 2, new CubeDeformation(-0.3f, -0.2f, 0))
                .texOffs(24, 61).addBox(-3, -0.2f, -11, 6, 7, 1, new CubeDeformation(-0.4f, -0.2f, 0))
                .texOffs(76, 0).addBox(-5, -5.95f, -1, 10, 7, 7, new CubeDeformation(-0.05f, -0.45f, 0))
                .texOffs(38, 61).addBox(-3, -7.05f, -0.8f, 6, 2, 6, new CubeDeformation(0, -0.35f, -0.2f))
                .texOffs(32, 82).addBox(-2, -9, -1.65f, 4, 3, 2, new CubeDeformation(0, -0.4f, -0.45f))
                .texOffs(96, 40).addBox(-6.55f, -3.7f, 0.7f, 2, 5, 5, new CubeDeformation(-0.25f, -0.3f, -0.3f))
                .texOffs(110, 40).addBox(4.55f, -3.7f, 0.7f, 2, 5, 5, new CubeDeformation(-0.25f, -0.3f, -0.3f))
                .texOffs(78, 26).addBox(-5.5f, -5.6f, 0, 11, 10, 2, new CubeDeformation(-0.4f, 0, -0.4f)), PartPose.offset(0, -14, 0));
        p2.addOrReplaceChild("corpo_r0", CubeListBuilder.create().texOffs(0, 52).addBox(-0.5f, 0, -8.45f, 1, 5, 4, new CubeDeformation(0, 0, -0.45f)), PartPose.offsetAndRotation(-4.4f, 1.4f, 0, 0, 0, 0.0873f));
        p2.addOrReplaceChild("corpo_r1", CubeListBuilder.create().texOffs(10, 52).addBox(-0.5f, 0, -8.45f, 1, 5, 4, new CubeDeformation(0, 0, -0.45f)), PartPose.offsetAndRotation(4.4f, 1.4f, 0, 0, 0, -0.0873f));
        p2.addOrReplaceChild("corpo_r2", CubeListBuilder.create().texOffs(20, 52).addBox(-0.5f, -0.4f, -5.05f, 1, 5, 4, new CubeDeformation(0, -0.4f, -0.45f)), PartPose.offsetAndRotation(-4.4f, 1.4f, 0, 0, 0, 0.0873f));
        p2.addOrReplaceChild("corpo_r3", CubeListBuilder.create().texOffs(30, 52).addBox(-0.5f, -0.4f, -5.05f, 1, 5, 4, new CubeDeformation(0, -0.4f, -0.45f)), PartPose.offsetAndRotation(4.4f, 1.4f, 0, 0, 0, -0.0873f));
        p2.addOrReplaceChild("corpo_r4", CubeListBuilder.create().texOffs(40, 52).addBox(-0.5f, 0, -1.65f, 1, 5, 4, new CubeDeformation(0, 0, -0.45f)), PartPose.offsetAndRotation(-4.4f, 1.4f, 0, 0, 0, 0.0873f));
        p2.addOrReplaceChild("corpo_r5", CubeListBuilder.create().texOffs(50, 52).addBox(-0.5f, 0, -1.65f, 1, 5, 4, new CubeDeformation(0, 0, -0.45f)), PartPose.offsetAndRotation(4.4f, 1.4f, 0, 0, 0, -0.0873f));
        p2.addOrReplaceChild("corpo_r6", CubeListBuilder.create().texOffs(60, 52).addBox(-0.5f, -0.4f, 1.75f, 1, 5, 4, new CubeDeformation(0, -0.4f, -0.45f)), PartPose.offsetAndRotation(-4.4f, 1.4f, 0, 0, 0, 0.0873f));
        p2.addOrReplaceChild("corpo_r7", CubeListBuilder.create().texOffs(70, 52).addBox(-0.5f, -0.4f, 1.75f, 1, 5, 4, new CubeDeformation(0, -0.4f, -0.45f)), PartPose.offsetAndRotation(4.4f, 1.4f, 0, 0, 0, -0.0873f));
        p2.addOrReplaceChild("corpo_r8", CubeListBuilder.create().texOffs(80, 52).addBox(-0.5f, 0, 5.15f, 1, 5, 4, new CubeDeformation(0, 0, -0.45f)), PartPose.offsetAndRotation(-4.4f, 1.4f, 0, 0, 0, 0.0873f));
        p2.addOrReplaceChild("corpo_r9", CubeListBuilder.create().texOffs(90, 52).addBox(-0.5f, 0, 5.15f, 1, 5, 4, new CubeDeformation(0, 0, -0.45f)), PartPose.offsetAndRotation(4.4f, 1.4f, 0, 0, 0, -0.0873f));
        PartDefinition p3 = p2.addOrReplaceChild("pescoco", CubeListBuilder.create()
                .texOffs(0, 82).addBox(-1.5f, 2.8f, -8.1f, 3, 3, 3, new CubeDeformation(-0.2f, -0.2f, -0.3f))
                .texOffs(12, 82).addBox(-2, 5.45f, -8.6f, 4, 1, 4, new CubeDeformation(-0.3f, -0.05f, -0.4f))
                .texOffs(28, 82).addBox(-0.5f, -0.8f, -7.05f, 1, 4, 1, new CubeDeformation(-0.1f, -0.2f, -0.15f)), PartPose.offset(0, -4, -7));
        p3.addOrReplaceChild("pescoco_r0", CubeListBuilder.create().texOffs(54, 0).addBox(-3, -9, -3, 6, 10, 5, new CubeDeformation(-0.4f, 0, 0)), PartPose.offsetAndRotation(0, 1, -1, 0.4538f, 0, 0));
        p3.addOrReplaceChild("pescoco_r1", CubeListBuilder.create().texOffs(68, 26).addBox(-1.5f, -10.3f, 1.5f, 3, 10, 2, new CubeDeformation(-0.1f, -0.3f, -0.1f)), PartPose.offsetAndRotation(0, 1, -1, 0.4538f, 0, 0));
        p3.addOrReplaceChild("pescoco_r2", CubeListBuilder.create().texOffs(0, 61).addBox(-3, -2.8f, -3.55f, 6, 2, 6, new CubeDeformation(0, -0.2f, -0.05f)), PartPose.offsetAndRotation(0, 1, -1, 0.4538f, 0, 0));
        PartDefinition p4 = p3.addOrReplaceChild("cabeca", CubeListBuilder.create()
                .texOffs(18, 26).addBox(-3, -3.4f, -6, 6, 6, 7, new CubeDeformation(-0.4f, -0.4f, 0))
                .texOffs(100, 52).addBox(-2, -0.8f, -9.6f, 4, 4, 4, new CubeDeformation(-0.1f, 0, 0))
                .texOffs(0, 88).addBox(-1.5f, -0.7f, -10.25f, 3, 2, 1, new CubeDeformation(0, -0.3f, -0.25f))
                .texOffs(116, 52).addBox(-1, 2.7f, -8, 2, 5, 3, new CubeDeformation(-0.1f, -0.3f, -0.4f))
                .texOffs(92, 82).addBox(-3.15f, -1.8f, -4.75f, 1, 2, 2, new CubeDeformation(-0.3f, -0.4f, -0.15f))
                .texOffs(98, 82).addBox(2.15f, -1.8f, -4.75f, 1, 2, 2, new CubeDeformation(-0.3f, -0.4f, -0.15f))
                .texOffs(16, 40).addBox(-3.15f, -3.4f, -6.25f, 2, 6, 5, new CubeDeformation(-0.45f, -0.3f, -0.15f))
                .texOffs(30, 40).addBox(1.15f, -3.4f, -6.25f, 2, 6, 5, new CubeDeformation(-0.45f, -0.3f, -0.15f)), PartPose.offset(0, -7, -4));
        p4.addOrReplaceChild("cabeca_r0", CubeListBuilder.create().texOffs(110, 61).addBox(-1.5f, -9.5f, -2, 3, 3, 4, new CubeDeformation(-0.15f, -0.15f, -0.3f)), PartPose.offsetAndRotation(-1.7f, -0.6f, 6.2f, 0.9076f, 0, 0));
        p4.addOrReplaceChild("cabeca_r1", CubeListBuilder.create().texOffs(0, 69).addBox(-1.5f, -9.5f, -2, 3, 3, 4, new CubeDeformation(-0.15f, -0.15f, -0.3f)), PartPose.offsetAndRotation(1.7f, -0.6f, 6.2f, 0.9076f, 0, 0));
        p4.addOrReplaceChild("cabeca_r2", CubeListBuilder.create().texOffs(14, 69).addBox(-1.5f, -9.5f, -2, 3, 3, 4, new CubeDeformation(-0.24f, -0.24f, -0.3f)), PartPose.offsetAndRotation(-2.12f, -0.6f, 6.2f, 0.5585f, 0, 0));
        p4.addOrReplaceChild("cabeca_r3", CubeListBuilder.create().texOffs(28, 69).addBox(-1.5f, -9.5f, -2, 3, 3, 4, new CubeDeformation(-0.24f, -0.24f, -0.3f)), PartPose.offsetAndRotation(2.12f, -0.6f, 6.2f, 0.5585f, 0, 0));
        p4.addOrReplaceChild("cabeca_r4", CubeListBuilder.create().texOffs(42, 69).addBox(-1.5f, -9.5f, -2, 3, 3, 4, new CubeDeformation(-0.33f, -0.33f, -0.3f)), PartPose.offsetAndRotation(-2.54f, -0.6f, 6.2f, 0.2094f, 0, 0));
        p4.addOrReplaceChild("cabeca_r5", CubeListBuilder.create().texOffs(56, 69).addBox(-1.5f, -9.5f, -2, 3, 3, 4, new CubeDeformation(-0.33f, -0.33f, -0.3f)), PartPose.offsetAndRotation(2.54f, -0.6f, 6.2f, 0.2094f, 0, 0));
        p4.addOrReplaceChild("cabeca_r6", CubeListBuilder.create().texOffs(70, 69).addBox(-1.5f, -9.5f, -2, 3, 3, 4, new CubeDeformation(-0.42f, -0.42f, -0.3f)), PartPose.offsetAndRotation(-2.96f, -0.6f, 6.2f, -0.1396f, 0, 0));
        p4.addOrReplaceChild("cabeca_r7", CubeListBuilder.create().texOffs(84, 69).addBox(-1.5f, -9.5f, -2, 3, 3, 4, new CubeDeformation(-0.42f, -0.42f, -0.3f)), PartPose.offsetAndRotation(2.96f, -0.6f, 6.2f, -0.1396f, 0, 0));
        p4.addOrReplaceChild("cabeca_r8", CubeListBuilder.create().texOffs(108, 69).addBox(-1, -9, -2, 2, 2, 4, new CubeDeformation(-0.01f, -0.01f, -0.3f)), PartPose.offsetAndRotation(-3.38f, -0.6f, 6.2f, -0.4887f, 0, 0));
        p4.addOrReplaceChild("cabeca_r9", CubeListBuilder.create().texOffs(0, 76).addBox(-1, -9, -2, 2, 2, 4, new CubeDeformation(-0.01f, -0.01f, -0.3f)), PartPose.offsetAndRotation(3.38f, -0.6f, 6.2f, -0.4887f, 0, 0));
        p4.addOrReplaceChild("cabeca_r10", CubeListBuilder.create().texOffs(12, 76).addBox(-1, -9, -2, 2, 2, 4, new CubeDeformation(-0.1f, -0.1f, -0.3f)), PartPose.offsetAndRotation(-3.8f, -0.6f, 6.2f, -0.8378f, 0, 0));
        p4.addOrReplaceChild("cabeca_r11", CubeListBuilder.create().texOffs(24, 76).addBox(-1, -9, -2, 2, 2, 4, new CubeDeformation(-0.1f, -0.1f, -0.3f)), PartPose.offsetAndRotation(3.8f, -0.6f, 6.2f, -0.8378f, 0, 0));
        p4.addOrReplaceChild("cabeca_r12", CubeListBuilder.create().texOffs(36, 76).addBox(-1, -9, -2, 2, 2, 4, new CubeDeformation(-0.19f, -0.19f, -0.3f)), PartPose.offsetAndRotation(-4.22f, -0.6f, 6.2f, -1.1868f, 0, 0));
        p4.addOrReplaceChild("cabeca_r13", CubeListBuilder.create().texOffs(48, 76).addBox(-1, -9, -2, 2, 2, 4, new CubeDeformation(-0.19f, -0.19f, -0.3f)), PartPose.offsetAndRotation(4.22f, -0.6f, 6.2f, -1.1868f, 0, 0));
        p4.addOrReplaceChild("cabeca_r14", CubeListBuilder.create().texOffs(60, 76).addBox(-1, -9, -2, 2, 2, 4, new CubeDeformation(-0.28f, -0.28f, -0.3f)), PartPose.offsetAndRotation(-4.64f, -0.6f, 6.2f, -1.5359f, 0, 0));
        p4.addOrReplaceChild("cabeca_r15", CubeListBuilder.create().texOffs(72, 76).addBox(-1, -9, -2, 2, 2, 4, new CubeDeformation(-0.28f, -0.28f, -0.3f)), PartPose.offsetAndRotation(4.64f, -0.6f, 6.2f, -1.5359f, 0, 0));
        p4.addOrReplaceChild("cabeca_r16", CubeListBuilder.create().texOffs(84, 76).addBox(-1, -9, -2, 2, 2, 4, new CubeDeformation(-0.37f, -0.37f, -0.3f)), PartPose.offsetAndRotation(-5.06f, -0.6f, 6.2f, -1.885f, 0, 0));
        p4.addOrReplaceChild("cabeca_r17", CubeListBuilder.create().texOffs(96, 76).addBox(-1, -9, -2, 2, 2, 4, new CubeDeformation(-0.37f, -0.37f, -0.3f)), PartPose.offsetAndRotation(5.06f, -0.6f, 6.2f, -1.885f, 0, 0));
        p4.addOrReplaceChild("cabeca_r18", CubeListBuilder.create().texOffs(108, 76).addBox(-1.95f, -9.75f, -3.1f, 3, 4, 2, new CubeDeformation(-0.05f, -0.45f, -0.3f)), PartPose.offsetAndRotation(-2.5f, -0.6f, 6.2f, 0.1047f, 0, 0));
        p4.addOrReplaceChild("cabeca_r19", CubeListBuilder.create().texOffs(118, 76).addBox(-1.05f, -9.75f, -3.1f, 3, 4, 2, new CubeDeformation(-0.05f, -0.45f, -0.3f)), PartPose.offsetAndRotation(2.5f, -0.6f, 6.2f, 0.1047f, 0, 0));
        PartDefinition p5 = p4.addOrReplaceChild("orelha_d", CubeListBuilder.create(), PartPose.offset(-2.6f, -1.6f, -0.4f));
        p5.addOrReplaceChild("orelha_d_r0", CubeListBuilder.create().texOffs(104, 82).addBox(-3.7f, -1.1f, -1, 4, 2, 2, new CubeDeformation(-0.1f, -0.3f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.3142f));
        PartDefinition p6 = p4.addOrReplaceChild("orelha_e", CubeListBuilder.create(), PartPose.offset(2.6f, -1.6f, -0.4f));
        p6.addOrReplaceChild("orelha_e_r0", CubeListBuilder.create().texOffs(116, 82).addBox(-0.3f, -1.1f, -1, 4, 2, 2, new CubeDeformation(-0.1f, -0.3f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.3142f));
        PartDefinition p7 = p2.addOrReplaceChild("cauda", CubeListBuilder.create(), PartPose.offset(0, -5, 9));
        p7.addOrReplaceChild("cauda_r0", CubeListBuilder.create().texOffs(98, 69).addBox(-1.5f, -4.3f, -0.3f, 3, 5, 2, new CubeDeformation(-0.2f, -0.3f, -0.1f)), PartPose.offsetAndRotation(0, 0.6f, 0.6f, -0.384f, 0, 0));
        PartDefinition p8 = p1.addOrReplaceChild("perna_frente_d", CubeListBuilder.create()
                .texOffs(104, 26).addBox(-2, -1.85f, -2, 4, 8, 4, new CubeDeformation(-0.4f, -0.35f, -0.07f)), PartPose.offset(-2.9f, -11, -6.4f));
        p8.addOrReplaceChild("canela_frente_d", CubeListBuilder.create()
                .texOffs(62, 61).addBox(-1.5f, -0.6f, -1.5f, 3, 5, 3, new CubeDeformation(-0.45f, -0.2f, -0.4f))
                .texOffs(44, 82).addBox(-1.5f, 3.8f, -1.65f, 3, 2, 3, new CubeDeformation(-0.1f, 0, 0)), PartPose.offset(0, 5.2f, 0));
        PartDefinition p10 = p1.addOrReplaceChild("perna_frente_e", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-2, -1.85f, -2, 4, 8, 4, new CubeDeformation(-0.4f, -0.35f, -0.07f)), PartPose.offset(2.9f, -11, -6.4f));
        p10.addOrReplaceChild("canela_frente_e", CubeListBuilder.create()
                .texOffs(74, 61).addBox(-1.5f, -0.6f, -1.5f, 3, 5, 3, new CubeDeformation(-0.45f, -0.2f, -0.4f))
                .texOffs(56, 82).addBox(-1.5f, 3.8f, -1.65f, 3, 2, 3, new CubeDeformation(-0.1f, 0, 0)), PartPose.offset(0, 5.2f, 0));
        PartDefinition p12 = p1.addOrReplaceChild("perna_tras_d", CubeListBuilder.create()
                .texOffs(110, 0).addBox(-2, -1.85f, -2.5f, 4, 9, 5, new CubeDeformation(-0.4f, -0.35f, -0.2125f)), PartPose.offset(-2.9f, -12, 7));
        p12.addOrReplaceChild("canela_tras_d", CubeListBuilder.create()
                .texOffs(86, 61).addBox(-1.5f, -0.6f, -1.5f, 3, 5, 3, new CubeDeformation(-0.45f, -0.2f, -0.4f))
                .texOffs(68, 82).addBox(-1.5f, 3.8f, -1.65f, 3, 2, 3, new CubeDeformation(-0.1f, 0, 0)), PartPose.offset(0, 6.2f, 0));
        PartDefinition p14 = p1.addOrReplaceChild("perna_tras_e", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-2, -1.85f, -2.5f, 4, 9, 5, new CubeDeformation(-0.4f, -0.35f, -0.2125f)), PartPose.offset(2.9f, -12, 7));
        p14.addOrReplaceChild("canela_tras_e", CubeListBuilder.create()
                .texOffs(98, 61).addBox(-1.5f, -0.6f, -1.5f, 3, 5, 3, new CubeDeformation(-0.45f, -0.2f, -0.4f))
                .texOffs(80, 82).addBox(-1.5f, 3.8f, -1.65f, 3, 2, 3, new CubeDeformation(-0.1f, 0, 0)), PartPose.offset(0, 6.2f, 0));
        return LayerDefinition.create(malha, 128, 128);
    }

    public static final AnimationDefinition RESPIRA = AnimationDefinition.Builder.withLength(3.2f).looping()
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.posVec(0, 0.25f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(2.5f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cauda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 7), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(0, 0, -7), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("orelha_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.25f, KeyframeAnimations.degreeVec(0, 18, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition ANDA = AnimationDefinition.Builder.withLength(1).looping()
            .addAnimation("perna_frente_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(-4, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_frente_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(46, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_tras_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(-4, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_tras_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(46, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_frente_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-4, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_frente_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(46, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(12, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_tras_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-4, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(-24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_tras_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(46, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(12, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, -0.4f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.posVec(0, 0.3f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.posVec(0, -0.4f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.posVec(0, 0.3f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.posVec(0, -0.4f, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(4, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-3, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(4, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(-3, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(4, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();
}
