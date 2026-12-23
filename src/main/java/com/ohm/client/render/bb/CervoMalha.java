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

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/cervo_campanario.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class CervoMalha {
    private CervoMalha() {}

    public static LayerDefinition create() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition p1 = raiz.addOrReplaceChild("raiz", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        PartDefinition p2 = p1.addOrReplaceChild("corpo", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -5.7f, -8, 8, 9, 16, new CubeDeformation(0, -0.3f, 0))
                .texOffs(0, 41).addBox(-4, -6.4f, -11.05f, 8, 9, 4, new CubeDeformation(-0.3f, 0, -0.45f))
                .texOffs(84, 41).addBox(-4, -5.9f, 7.25f, 8, 8, 3, new CubeDeformation(-0.2f, -0.1f, -0.25f))
                .texOffs(36, 25).addBox(-3.5f, 2.75f, -7, 7, 1, 14, new CubeDeformation(-0.3f, -0.05f, 0))
                .texOffs(0, 25).addBox(-4.5f, -6.2f, -4.2f, 9, 7, 9, new CubeDeformation(-0.2f, -0.4f, -0.2f))
                .texOffs(26, 65).addBox(-3, -7.3f, -3.3f, 6, 2, 7, new CubeDeformation(-0.4f, -0.4f, -0.3f))
                .texOffs(62, 41).addBox(-4.5f, -5.95f, -2.05f, 9, 10, 2, new CubeDeformation(-0.05f, -0.05f, -0.45f)), PartPose.offset(0, -20, 0));
        PartDefinition p3 = p2.addOrReplaceChild("pescoco", CubeListBuilder.create(), PartPose.offset(0, -5, -8));
        p3.addOrReplaceChild("pescoco_r0", CubeListBuilder.create().texOffs(48, 0).addBox(-2.5f, -15, -2.6f, 5, 16, 5, new CubeDeformation(-0.4f, 0, -0.2f)), PartPose.offsetAndRotation(0, 2, -0.6f, 0.3491f, 0, 0));
        p3.addOrReplaceChild("pescoco_r1", CubeListBuilder.create().texOffs(48, 41).addBox(-2.5f, -8, -3.6f, 5, 10, 2, new CubeDeformation(0, 0, 0)), PartPose.offsetAndRotation(0, 2, -0.6f, 0.3491f, 0, 0));
        p3.addOrReplaceChild("pescoco_r2", CubeListBuilder.create().texOffs(0, 65).addBox(-3, -8.7f, -4.125f, 6, 2, 7, new CubeDeformation(-0.25f, -0.3f, -0.275f)), PartPose.offsetAndRotation(0, 2, -0.6f, 0.3491f, 0, 0));
        PartDefinition p4 = p3.addOrReplaceChild("cabeca", CubeListBuilder.create()
                .texOffs(24, 41).addBox(-2.5f, -3.2f, -5.8f, 5, 5, 7, new CubeDeformation(-0.3f, -0.2f, -0.2f))
                .texOffs(52, 65).addBox(-1.5f, -1.2f, -10, 3, 3, 5, new CubeDeformation(0, 0, -0.2f))
                .texOffs(112, 79).addBox(-1.5f, -1.4f, -10.4f, 3, 2, 1, new CubeDeformation(-0.4f, -0.4f, -0.3f))
                .texOffs(36, 74).addBox(-2.775f, -2.25f, -4.2f, 1, 2, 2, new CubeDeformation(-0.325f, -0.35f, -0.2f))
                .texOffs(42, 74).addBox(1.775f, -2.25f, -4.2f, 1, 2, 2, new CubeDeformation(-0.325f, -0.35f, -0.2f))
                .texOffs(120, 79).addBox(-1, -2.8f, -6.225f, 2, 2, 1, new CubeDeformation(-0.4f, -0.2f, -0.275f)), PartPose.offset(0, -12, -5));
        PartDefinition p5 = p4.addOrReplaceChild("orelha_d", CubeListBuilder.create(), PartPose.offset(-2, -2, 0.2f));
        p5.addOrReplaceChild("orelha_d_r0", CubeListBuilder.create().texOffs(0, 83).addBox(-4.4f, -1.2f, -0.6f, 5, 2, 1, new CubeDeformation(-0.4f, -0.2f, 0)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.384f));
        PartDefinition p6 = p4.addOrReplaceChild("orelha_e", CubeListBuilder.create(), PartPose.offset(2, -2, 0.2f));
        p6.addOrReplaceChild("orelha_e_r0", CubeListBuilder.create().texOffs(12, 83).addBox(-0.6f, -1.2f, -0.6f, 5, 2, 1, new CubeDeformation(-0.4f, -0.2f, 0)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.384f));
        PartDefinition p7 = p4.addOrReplaceChild("galhada", CubeListBuilder.create()
                .texOffs(48, 74).addBox(-4.1f, -13.2f, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.4f, -0.05f))
                .texOffs(52, 74).addBox(-14.5f, -14.8f, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.4f, -0.05f))
                .texOffs(56, 74).addBox(-6.3f, -17.2f, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.4f, -0.05f))
                .texOffs(60, 74).addBox(-15.1f, -21.2f, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.4f, -0.05f))
                .texOffs(64, 74).addBox(-6.7f, -6.6f, -0.5f, 1, 3, 1, new CubeDeformation(-0.35f, -0.2f, -0.35f))
                .texOffs(68, 74).addBox(-7.2f, -3.9f, -1, 2, 2, 2, new CubeDeformation(-0.25f, -0.1f, -0.25f))
                .texOffs(76, 74).addBox(-7.7f, -2.25f, -1.5f, 3, 1, 3, new CubeDeformation(-0.45f, -0.15f, -0.45f))
                .texOffs(88, 74).addBox(-12.1f, -11.2f, -0.5f, 1, 3, 1, new CubeDeformation(-0.35f, -0.2f, -0.35f))
                .texOffs(92, 74).addBox(-12.6f, -8.5f, -1, 2, 2, 2, new CubeDeformation(-0.25f, -0.1f, -0.25f))
                .texOffs(100, 74).addBox(-13.1f, -6.85f, -1.5f, 3, 1, 3, new CubeDeformation(-0.45f, -0.15f, -0.45f))
                .texOffs(112, 74).addBox(-13.2f, -17.2f, -0.5f, 1, 3, 1, new CubeDeformation(-0.35f, -0.2f, -0.35f))
                .texOffs(116, 74).addBox(-13.7f, -14.5f, -1, 2, 2, 2, new CubeDeformation(-0.25f, -0.1f, -0.25f))
                .texOffs(0, 79).addBox(-14.2f, -12.85f, -1.5f, 3, 1, 3, new CubeDeformation(-0.45f, -0.15f, -0.45f))
                .texOffs(12, 79).addBox(3.1f, -13.2f, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.4f, -0.05f))
                .texOffs(16, 79).addBox(13.5f, -14.8f, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.4f, -0.05f))
                .texOffs(20, 79).addBox(5.3f, -17.2f, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.4f, -0.05f))
                .texOffs(24, 79).addBox(14.1f, -21.2f, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f, -0.4f, -0.05f))
                .texOffs(28, 79).addBox(5.7f, -6.6f, -0.5f, 1, 3, 1, new CubeDeformation(-0.35f, -0.2f, -0.35f))
                .texOffs(32, 79).addBox(5.2f, -3.9f, -1, 2, 2, 2, new CubeDeformation(-0.25f, -0.1f, -0.25f))
                .texOffs(40, 79).addBox(4.7f, -2.25f, -1.5f, 3, 1, 3, new CubeDeformation(-0.45f, -0.15f, -0.45f))
                .texOffs(52, 79).addBox(11.1f, -11.2f, -0.5f, 1, 3, 1, new CubeDeformation(-0.35f, -0.2f, -0.35f))
                .texOffs(56, 79).addBox(10.6f, -8.5f, -1, 2, 2, 2, new CubeDeformation(-0.25f, -0.1f, -0.25f))
                .texOffs(64, 79).addBox(10.1f, -6.85f, -1.5f, 3, 1, 3, new CubeDeformation(-0.45f, -0.15f, -0.45f))
                .texOffs(76, 79).addBox(12.2f, -17.2f, -0.5f, 1, 3, 1, new CubeDeformation(-0.35f, -0.2f, -0.35f))
                .texOffs(80, 79).addBox(11.7f, -14.5f, -1, 2, 2, 2, new CubeDeformation(-0.25f, -0.1f, -0.25f))
                .texOffs(88, 79).addBox(11.2f, -12.85f, -1.5f, 3, 1, 3, new CubeDeformation(-0.45f, -0.15f, -0.45f))
                .texOffs(100, 79).addBox(-2, -1.3f, -1, 4, 2, 2, new CubeDeformation(-0.4f, -0.3f, -0.2f)), PartPose.offset(0, -3, -0.5f));
        p7.addOrReplaceChild("galhada_r0", CubeListBuilder.create().texOffs(68, 65).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.1f, -0.25f, -0.1f)), PartPose.offsetAndRotation(-2.95f, -1.8f, 0, 0, 0, -0.6435f));
        p7.addOrReplaceChild("galhada_r1", CubeListBuilder.create().texOffs(32, 54).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.225f, -0.452f, -0.225f)), PartPose.offsetAndRotation(-6.6f, -6.3f, 0, 0, 0, -0.7158f));
        p7.addOrReplaceChild("galhada_r2", CubeListBuilder.create().texOffs(40, 54).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.35f, -0.3679f, -0.35f)), PartPose.offsetAndRotation(-9.5f, -11.6f, 0, 0, 0, -0.2915f));
        p7.addOrReplaceChild("galhada_r3", CubeListBuilder.create().texOffs(76, 65).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.475f, -0.184f, -0.475f)), PartPose.offsetAndRotation(-9.6f, -17.3f, 0, 0, 0, 0.288f));
        p7.addOrReplaceChild("galhada_r4", CubeListBuilder.create().texOffs(16, 54).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.425f, -0.4645f, -0.425f)), PartPose.offsetAndRotation(-4.1f, -7.5f, 0, 0, 0, 0.1419f));
        p7.addOrReplaceChild("galhada_r5", CubeListBuilder.create().texOffs(48, 54).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.425f, -0.1399f, -0.425f)), PartPose.offsetAndRotation(-11.3f, -10.6f, 0, 0, 0, -0.9332f));
        p7.addOrReplaceChild("galhada_r6", CubeListBuilder.create().texOffs(56, 54).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.425f, -0.0072f, -0.425f)), PartPose.offsetAndRotation(-7.2f, -11.8f, 0, 0, 0, 0.4124f));
        p7.addOrReplaceChild("galhada_r7", CubeListBuilder.create().texOffs(64, 54).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.425f, -0.4586f, -0.425f)), PartPose.offsetAndRotation(-12.5f, -16.8f, 0, 0, 0, -0.7622f));
        p7.addOrReplaceChild("galhada_r8", CubeListBuilder.create().texOffs(84, 65).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.1f, -0.25f, -0.1f)), PartPose.offsetAndRotation(2.95f, -1.8f, 0, 0, 0, 0.6435f));
        p7.addOrReplaceChild("galhada_r9", CubeListBuilder.create().texOffs(72, 54).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.225f, -0.452f, -0.225f)), PartPose.offsetAndRotation(6.6f, -6.3f, 0, 0, 0, 0.7158f));
        p7.addOrReplaceChild("galhada_r10", CubeListBuilder.create().texOffs(80, 54).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.35f, -0.3679f, -0.35f)), PartPose.offsetAndRotation(9.5f, -11.6f, 0, 0, 0, 0.2915f));
        p7.addOrReplaceChild("galhada_r11", CubeListBuilder.create().texOffs(92, 65).addBox(-1, -3, -1, 2, 6, 2, new CubeDeformation(-0.475f, -0.184f, -0.475f)), PartPose.offsetAndRotation(9.6f, -17.3f, 0, 0, 0, -0.288f));
        p7.addOrReplaceChild("galhada_r12", CubeListBuilder.create().texOffs(24, 54).addBox(-1, -4, -1, 2, 8, 2, new CubeDeformation(-0.425f, -0.4645f, -0.425f)), PartPose.offsetAndRotation(4.1f, -7.5f, 0, 0, 0, -0.1419f));
        p7.addOrReplaceChild("galhada_r13", CubeListBuilder.create().texOffs(88, 54).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.425f, -0.1399f, -0.425f)), PartPose.offsetAndRotation(11.3f, -10.6f, 0, 0, 0, 0.9332f));
        p7.addOrReplaceChild("galhada_r14", CubeListBuilder.create().texOffs(96, 54).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.425f, -0.0072f, -0.425f)), PartPose.offsetAndRotation(7.2f, -11.8f, 0, 0, 0, -0.4124f));
        p7.addOrReplaceChild("galhada_r15", CubeListBuilder.create().texOffs(104, 54).addBox(-1, -3.5f, -1, 2, 7, 2, new CubeDeformation(-0.425f, -0.4586f, -0.425f)), PartPose.offsetAndRotation(12.5f, -16.8f, 0, 0, 0, 0.7622f));
        PartDefinition p8 = p2.addOrReplaceChild("cauda", CubeListBuilder.create(), PartPose.offset(0, -5, 9.6f));
        p8.addOrReplaceChild("cauda_r0", CubeListBuilder.create().texOffs(100, 65).addBox(-1.5f, -0.2f, -0.4f, 3, 4, 2, new CubeDeformation(-0.2f, 0, -0.2f)), PartPose.offsetAndRotation(0, -0.2f, 0.4f, 0.2443f, 0, 0));
        PartDefinition p9 = p1.addOrReplaceChild("perna_frente_d", CubeListBuilder.create()
                .texOffs(78, 25).addBox(-1.5f, -1.75f, -2, 3, 11, 4, new CubeDeformation(-0.15f, -0.25f, -0.24f)), PartPose.offset(-2.5f, -18, -7));
        p9.addOrReplaceChild("canela_frente_d", CubeListBuilder.create()
                .texOffs(106, 41).addBox(-1, -0.7f, -1, 2, 9, 2, new CubeDeformation(-0.2f, -0.3f, -0.15f))
                .texOffs(110, 65).addBox(-1.5f, 7.6f, -1.65f, 3, 2, 3, new CubeDeformation(-0.35f, 0, -0.25f)), PartPose.offset(0, 8.4f, 0));
        PartDefinition p11 = p1.addOrReplaceChild("perna_frente_e", CubeListBuilder.create()
                .texOffs(92, 25).addBox(-1.5f, -1.75f, -2, 3, 11, 4, new CubeDeformation(-0.15f, -0.25f, -0.24f)), PartPose.offset(2.5f, -18, -7));
        p11.addOrReplaceChild("canela_frente_e", CubeListBuilder.create()
                .texOffs(114, 41).addBox(-1, -0.7f, -1, 2, 9, 2, new CubeDeformation(-0.2f, -0.3f, -0.15f))
                .texOffs(0, 74).addBox(-1.5f, 7.6f, -1.65f, 3, 2, 3, new CubeDeformation(-0.35f, 0, -0.25f)), PartPose.offset(0, 8.4f, 0));
        PartDefinition p13 = p1.addOrReplaceChild("perna_tras_d", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-1.5f, -1.75f, -2.5f, 3, 12, 5, new CubeDeformation(-0.15f, -0.25f, -0.425f)), PartPose.offset(-2.5f, -19, 7.4f));
        p13.addOrReplaceChild("canela_tras_d", CubeListBuilder.create()
                .texOffs(0, 54).addBox(-1, -0.7f, -1, 2, 9, 2, new CubeDeformation(-0.2f, -0.3f, -0.15f))
                .texOffs(12, 74).addBox(-1.5f, 7.6f, -1.65f, 3, 2, 3, new CubeDeformation(-0.35f, 0, -0.25f)), PartPose.offset(0, 9.4f, 0));
        PartDefinition p15 = p1.addOrReplaceChild("perna_tras_e", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-1.5f, -1.75f, -2.5f, 3, 12, 5, new CubeDeformation(-0.15f, -0.25f, -0.425f)), PartPose.offset(2.5f, -19, 7.4f));
        p15.addOrReplaceChild("canela_tras_e", CubeListBuilder.create()
                .texOffs(8, 54).addBox(-1, -0.7f, -1, 2, 9, 2, new CubeDeformation(-0.2f, -0.3f, -0.15f))
                .texOffs(24, 74).addBox(-1.5f, 7.6f, -1.65f, 3, 2, 3, new CubeDeformation(-0.35f, 0, -0.25f)), PartPose.offset(0, 9.4f, 0));
        return LayerDefinition.create(malha, 128, 128);
    }

    public static final AnimationDefinition RESPIRA = AnimationDefinition.Builder.withLength(3.2f).looping()
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.posVec(0, 0.25f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.2f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6f, KeyframeAnimations.degreeVec(1.75f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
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
