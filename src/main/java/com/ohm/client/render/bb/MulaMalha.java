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

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/mula_merrow.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class MulaMalha {
    private MulaMalha() {}

    public static LayerDefinition create() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition p1 = raiz.addOrReplaceChild("raiz", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        PartDefinition p2 = p1.addOrReplaceChild("corpo", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5, -5, -10, 10, 10, 20, new CubeDeformation(0, 0, 0))
                .texOffs(18, 81).addBox(-4.5f, -5.05f, -12.35f, 9, 10, 3, new CubeDeformation(0, -0.45f, -0.15f))
                .texOffs(68, 67).addBox(-5, -5.95f, 9.05f, 10, 10, 4, new CubeDeformation(-0.3f, -0.25f, -0.45f))
                .texOffs(22, 30).addBox(-4.5f, 4.15f, -8.25f, 9, 2, 17, new CubeDeformation(-0.3f, -0.45f, -0.25f))
                .texOffs(56, 107).addBox(-3, -6.4f, -10.8f, 6, 2, 7, new CubeDeformation(-0.4f, -0.2f, -0.2f)), PartPose.offset(0, -16, 0));
        PartDefinition p3 = p2.addOrReplaceChild("pescoco", CubeListBuilder.create(), PartPose.offset(0, -3, -10));
        p3.addOrReplaceChild("pescoco_r0", CubeListBuilder.create().texOffs(0, 30).addBox(-2.5f, -11.7f, -3.3f, 5, 13, 6, new CubeDeformation(-0.1f, -0.3f, -0.3f)), PartPose.offsetAndRotation(0, 1, -1, 0.5585f, 0, 0));
        p3.addOrReplaceChild("pescoco_r1", CubeListBuilder.create().texOffs(62, 49).addBox(-1, -13.25f, 1.95f, 2, 13, 2, new CubeDeformation(-0.2f, -0.25f, -0.15f)), PartPose.offsetAndRotation(0, 1, -1, 0.5585f, 0, 0));
        PartDefinition p4 = p3.addOrReplaceChild("cabeca", CubeListBuilder.create()
                .texOffs(32, 49).addBox(-3, -3, -7, 6, 6, 9, new CubeDeformation(-0.3f, -0.1f, 0))
                .texOffs(0, 107).addBox(-2.5f, -1.4f, -11.5f, 5, 5, 5, new CubeDeformation(-0.3f, -0.3f, -0.1f))
                .texOffs(90, 126).addBox(-2, 0, -12.05f, 4, 3, 1, new CubeDeformation(-0.1f, -0.1f, -0.25f))
                .texOffs(100, 126).addBox(-3.25f, -1.75f, -4.5f, 1, 2, 2, new CubeDeformation(-0.3f, -0.35f, -0.3f))
                .texOffs(106, 126).addBox(2.25f, -1.75f, -4.5f, 1, 2, 2, new CubeDeformation(-0.3f, -0.35f, -0.3f))
                .texOffs(112, 126).addBox(-3.35f, -2.2f, -5, 1, 1, 3, new CubeDeformation(-0.25f, -0.2f, -0.4f))
                .texOffs(120, 126).addBox(2.35f, -2.2f, -5, 1, 1, 3, new CubeDeformation(-0.25f, -0.2f, -0.4f))
                .texOffs(80, 117).addBox(-1.5f, -4.5f, -2.55f, 3, 2, 5, new CubeDeformation(-0.3f, 0, -0.05f))
                .texOffs(96, 117).addBox(-2.5f, -1.45f, -9.4f, 5, 5, 1, new CubeDeformation(0, -0.05f, 0))
                .texOffs(80, 95).addBox(-3.3f, 0.5f, -8.8f, 1, 1, 10, new CubeDeformation(-0.3f, 0, -0.2f))
                .texOffs(102, 95).addBox(2.3f, 0.5f, -8.8f, 1, 1, 10, new CubeDeformation(-0.3f, 0, -0.2f))
                .texOffs(0, 132).addBox(-3.4f, 0, -10, 1, 2, 2, new CubeDeformation(-0.1f, -0.3f, -0.2f))
                .texOffs(6, 132).addBox(2.4f, 0, -10, 1, 2, 2, new CubeDeformation(-0.1f, -0.3f, -0.2f)), PartPose.offset(0, -8.5f, -6));
        PartDefinition p5 = p4.addOrReplaceChild("orelha_d", CubeListBuilder.create(), PartPose.offset(-1.8f, -2.5f, 0.6f));
        p5.addOrReplaceChild("orelha_d_r0", CubeListBuilder.create().texOffs(64, 95).addBox(-1, -8.6f, -1, 2, 9, 2, new CubeDeformation(-0.1f, -0.2f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.2793f));
        p5.addOrReplaceChild("orelha_d_r1", CubeListBuilder.create().texOffs(12, 117).addBox(-0.5f, -7.5f, -1.15f, 1, 7, 1, new CubeDeformation(0, -0.3f, -0.35f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.2793f));
        PartDefinition p6 = p4.addOrReplaceChild("orelha_e", CubeListBuilder.create(), PartPose.offset(1.8f, -2.5f, 0.6f));
        p6.addOrReplaceChild("orelha_e_r0", CubeListBuilder.create().texOffs(72, 95).addBox(-1, -8.6f, -1, 2, 9, 2, new CubeDeformation(-0.1f, -0.2f, -0.4f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.2793f));
        p6.addOrReplaceChild("orelha_e_r1", CubeListBuilder.create().texOffs(16, 117).addBox(-0.5f, -7.5f, -1.15f, 1, 7, 1, new CubeDeformation(0, -0.3f, -0.35f)), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.2793f));
        PartDefinition p7 = p2.addOrReplaceChild("cauda", CubeListBuilder.create(), PartPose.offset(0, -4.5f, 12.4f));
        p7.addOrReplaceChild("cauda_r0", CubeListBuilder.create().texOffs(42, 81).addBox(-1, -0.3f, -0.6f, 2, 10, 2, new CubeDeformation(-0.3f, -0.2f, -0.3f)), PartPose.offsetAndRotation(0, 0, 0.2f, 0.1396f, 0, 0));
        p7.addOrReplaceChild("cauda_r1", CubeListBuilder.create().texOffs(20, 107).addBox(-1.5f, 7.7f, 0.4f, 3, 7, 3, new CubeDeformation(-0.2f, -0.2f, -0.2f)), PartPose.offsetAndRotation(0, 0, 0.2f, 0.1396f, 0, 0));
        p2.addOrReplaceChild("carga", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-5.5f, -0.55f, -7, 11, 8, 14, new CubeDeformation(-0.1f, -0.05f, -0.4f))
                .texOffs(50, 81).addBox(-4, -2.1f, -5, 8, 2, 10, new CubeDeformation(0, -0.3f, 0))
                .texOffs(70, 49).addBox(-6, -0.8f, -1.4f, 12, 12, 2, new CubeDeformation(-0.45f, -0.2f, -0.2f))
                .texOffs(74, 30).addBox(-10.05f, 1.9f, -5.5f, 5, 7, 11, new CubeDeformation(-0.25f, -0.1f, -0.1f))
                .texOffs(0, 49).addBox(5.05f, 1.9f, -5.5f, 5, 7, 11, new CubeDeformation(-0.25f, -0.1f, -0.1f))
                .texOffs(0, 67).addBox(-10.2f, 0.8f, -6, 5, 2, 12, new CubeDeformation(0, -0.4f, -0.2f))
                .texOffs(34, 67).addBox(5.2f, 0.8f, -6, 5, 2, 12, new CubeDeformation(0, -0.4f, -0.2f))
                .texOffs(86, 81).addBox(-10.05f, 0.4f, -5.5f, 5, 1, 11, new CubeDeformation(-0.45f, 0, -0.4f))
                .texOffs(0, 95).addBox(5.05f, 0.4f, -5.5f, 5, 1, 11, new CubeDeformation(-0.45f, 0, -0.4f))
                .texOffs(12, 132).addBox(-7.4f, -1.5f, -2.2f, 3, 3, 1, new CubeDeformation(-0.4f, -0.1f, 0))
                .texOffs(20, 132).addBox(4.4f, -1.5f, -2.2f, 3, 3, 1, new CubeDeformation(-0.4f, -0.1f, 0))
                .texOffs(28, 132).addBox(-7.4f, -1.5f, 1.2f, 3, 3, 1, new CubeDeformation(-0.4f, -0.1f, 0))
                .texOffs(36, 132).addBox(4.4f, -1.5f, 1.2f, 3, 3, 1, new CubeDeformation(-0.4f, -0.1f, 0))
                .texOffs(20, 117).addBox(-7, -5.3f, 0.3f, 14, 4, 4, new CubeDeformation(0, -0.3f, -0.3f))
                .texOffs(56, 117).addBox(-5, -5.3f, 0.3f, 2, 4, 4, new CubeDeformation(-0.4f, -0.1f, -0.1f))
                .texOffs(68, 117).addBox(3, -5.3f, 0.3f, 2, 4, 4, new CubeDeformation(-0.4f, -0.1f, -0.1f))
                .texOffs(32, 107).addBox(-3.3f, -6.25f, -4.6f, 7, 5, 5, new CubeDeformation(-0.1f, -0.45f, -0.2f))
                .texOffs(0, 126).addBox(-3.8f, -4.2f, -4.6f, 8, 1, 5, new CubeDeformation(-0.4f, 0, 0))
                .texOffs(82, 126).addBox(-12, 4.5f, -7.6f, 2, 3, 2, new CubeDeformation(0, -0.1f, 0))
                .texOffs(44, 132).addBox(-12.5f, 3.7f, -8.1f, 3, 1, 3, new CubeDeformation(-0.3f, -0.1f, -0.3f))
                .texOffs(68, 132).addBox(-11.4f, 2, -7.1f, 2, 2, 1, new CubeDeformation(-0.2f, -0.2f, -0.2f))
                .texOffs(56, 132).addBox(-12.5f, 7.15f, -8.1f, 3, 1, 3, new CubeDeformation(-0.3f, -0.15f, -0.3f)), PartPose.offset(0, -5, 0));
        PartDefinition p9 = p1.addOrReplaceChild("perna_frente_d", CubeListBuilder.create()
                .texOffs(32, 95).addBox(-2, -1.65f, -2, 4, 8, 4, new CubeDeformation(-0.3f, -0.15f, -0.1f)), PartPose.offset(-3.1f, -12, -8.2f));
        p9.addOrReplaceChild("canela_frente_d", CubeListBuilder.create()
                .texOffs(82, 107).addBox(-1.5f, -0.8f, -1.5f, 3, 6, 3, new CubeDeformation(-0.35f, -0.4f, -0.3f))
                .texOffs(26, 126).addBox(-1.5f, 4.4f, -2.15f, 3, 2, 4, new CubeDeformation(0, 0, -0.4f)), PartPose.offset(0, 5.6f, 0));
        PartDefinition p11 = p1.addOrReplaceChild("perna_frente_e", CubeListBuilder.create()
                .texOffs(48, 95).addBox(-2, -1.65f, -2, 4, 8, 4, new CubeDeformation(-0.3f, -0.15f, -0.1f)), PartPose.offset(3.1f, -12, -8.2f));
        p11.addOrReplaceChild("canela_frente_e", CubeListBuilder.create()
                .texOffs(94, 107).addBox(-1.5f, -0.8f, -1.5f, 3, 6, 3, new CubeDeformation(-0.35f, -0.4f, -0.3f))
                .texOffs(40, 126).addBox(-1.5f, 4.4f, -2.15f, 3, 2, 4, new CubeDeformation(0, 0, -0.4f)), PartPose.offset(0, 5.6f, 0));
        PartDefinition p13 = p1.addOrReplaceChild("perna_tras_d", CubeListBuilder.create()
                .texOffs(96, 67).addBox(-2, -1.65f, -2.5f, 4, 9, 5, new CubeDeformation(-0.3f, -0.15f, -0.25f)), PartPose.offset(-3.1f, -13, 9));
        p13.addOrReplaceChild("canela_tras_d", CubeListBuilder.create()
                .texOffs(106, 107).addBox(-1.5f, -0.8f, -1.5f, 3, 6, 3, new CubeDeformation(-0.35f, -0.4f, -0.3f))
                .texOffs(54, 126).addBox(-1.5f, 4.4f, -2.15f, 3, 2, 4, new CubeDeformation(0, 0, -0.4f)), PartPose.offset(0, 6.6f, 0));
        PartDefinition p15 = p1.addOrReplaceChild("perna_tras_e", CubeListBuilder.create()
                .texOffs(0, 81).addBox(-2, -1.65f, -2.5f, 4, 9, 5, new CubeDeformation(-0.3f, -0.15f, -0.25f)), PartPose.offset(3.1f, -13, 9));
        p15.addOrReplaceChild("canela_tras_e", CubeListBuilder.create()
                .texOffs(0, 117).addBox(-1.5f, -0.8f, -1.5f, 3, 6, 3, new CubeDeformation(-0.35f, -0.4f, -0.3f))
                .texOffs(68, 126).addBox(-1.5f, 4.4f, -2.15f, 3, 2, 4, new CubeDeformation(0, 0, -0.4f)), PartPose.offset(0, 6.6f, 0));
        return LayerDefinition.create(malha, 128, 256);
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
