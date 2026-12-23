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

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/garca_foice.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class GarcaMalha {
    private GarcaMalha() {}

    public static LayerDefinition create() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition p1 = raiz.addOrReplaceChild("raiz", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        PartDefinition p2 = p1.addOrReplaceChild("corpo", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -4, -7, 8, 8, 12)
                .texOffs(40, 0).addBox(-3, -2, -9, 6, 7, 2)
                .texOffs(56, 0).addBox(-3, -5, -6, 6, 1, 11), PartPose.offsetAndRotation(0, -20, 1, -0.2094f, 0, 0));
        p2.addOrReplaceChild("cauda", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-3, -1, 0, 6, 2, 7), PartPose.offsetAndRotation(0, -2, 5, -0.1396f, 0, 0));
        PartDefinition p4 = p2.addOrReplaceChild("pescoco1", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-2, -7, -2, 4, 8, 4), PartPose.offsetAndRotation(0, -2, -7, 0.7854f, 0, 0));
        PartDefinition p5 = p4.addOrReplaceChild("pescoco2", CubeListBuilder.create()
                .texOffs(16, 20).addBox(-1.5f, -7, -1.5f, 3, 8, 3), PartPose.offsetAndRotation(0, -6, 0, -1.0472f, 0, 0));
        PartDefinition p6 = p5.addOrReplaceChild("pescoco3", CubeListBuilder.create()
                .texOffs(28, 20).addBox(-1.5f, -5, -1.5f, 3, 6, 3, new CubeDeformation(-0.1f)), PartPose.offsetAndRotation(0, -6, 0, 0.1745f, 0, 0));
        PartDefinition p7 = p6.addOrReplaceChild("cabeca", CubeListBuilder.create()
                .texOffs(40, 20).addBox(-2, -3, -4, 4, 4, 6), PartPose.offsetAndRotation(0, -4, 0, 0.3491f, 0, 0));
        PartDefinition p8 = p7.addOrReplaceChild("bico", CubeListBuilder.create()
                .texOffs(60, 20).addBox(-1, -1, -6, 2, 2, 6), PartPose.offsetAndRotation(0, -1, -4, 0.0698f, 0, 0));
        PartDefinition p9 = p8.addOrReplaceChild("bico_meio", CubeListBuilder.create()
                .texOffs(76, 20).addBox(-1, -1, -5, 2, 2, 5, new CubeDeformation(-0.1f)), PartPose.offsetAndRotation(0, 0, -6, 0.3491f, 0, 0));
        p9.addOrReplaceChild("bico_ponta", CubeListBuilder.create()
                .texOffs(90, 20).addBox(-0.5f, -0.5f, -5, 1, 1, 5, new CubeDeformation(0.1f)), PartPose.offsetAndRotation(0, 0, -5, 0.4538f, 0, 0));
        p7.addOrReplaceChild("mandibula", CubeListBuilder.create()
                .texOffs(102, 20).addBox(-1, 0, -5, 2, 1, 5, new CubeDeformation(-0.1f)), PartPose.offsetAndRotation(0, 0, -4, 0.0698f, 0, 0));
        PartDefinition p12 = p7.addOrReplaceChild("crista", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-1, 0, 0, 2, 1, 10), PartPose.offsetAndRotation(0, -3, 1, -0.1047f, 0, 0));
        p12.addOrReplaceChild("crista_fim", CubeListBuilder.create()
                .texOffs(24, 32).addBox(-0.5f, 0, 0, 1, 1, 8), PartPose.offsetAndRotation(0, 0, 10, -0.384f, 0, 0));
        p7.addOrReplaceChild("crista_baixa", CubeListBuilder.create()
                .texOffs(42, 32).addBox(-0.5f, 0, 0, 1, 1, 9), PartPose.offsetAndRotation(0, -1, 2, -0.4538f, 0, 0));
        PartDefinition p15 = p2.addOrReplaceChild("asa_e", CubeListBuilder.create()
                .texOffs(62, 32).addBox(0, 0, -1, 2, 9, 14), PartPose.offset(4, -4, -4));
        p15.addOrReplaceChild("ponta_e", CubeListBuilder.create()
                .texOffs(94, 32).addBox(-1, 0, 1, 1, 8, 14), PartPose.offsetAndRotation(2, 9, 0, 0, 0, -3.0369f));
        PartDefinition p17 = p2.addOrReplaceChild("asa_d", CubeListBuilder.create()
                .texOffs(62, 32).mirror().addBox(-2, 0, -1, 2, 9, 14).mirror(false), PartPose.offset(-4, -4, -4));
        p17.addOrReplaceChild("ponta_d", CubeListBuilder.create()
                .texOffs(94, 32).mirror().addBox(0, 0, 1, 1, 8, 14).mirror(false), PartPose.offsetAndRotation(-2, 9, 0, 0, 0, 3.0369f));
        PartDefinition p19 = p1.addOrReplaceChild("perna_e", CubeListBuilder.create()
                .texOffs(0, 55).addBox(-1, -1, -1, 2, 8, 2), PartPose.offsetAndRotation(2.5f, -17, 1, 0.1396f, 0, 0));
        PartDefinition p20 = p19.addOrReplaceChild("canela_e", CubeListBuilder.create()
                .texOffs(8, 55).addBox(-0.5f, 0, -0.5f, 1, 9, 1), PartPose.offsetAndRotation(0, 7, 0, -0.1396f, 0, 0));
        PartDefinition p21 = p20.addOrReplaceChild("pe_e", CubeListBuilder.create()
                .texOffs(12, 55).addBox(-1, 0, -1, 2, 1, 2)
                .texOffs(20, 55).addBox(-0.5f, 0, -5, 1, 1, 4)
                .texOffs(30, 55).addBox(-0.5f, 0, 1, 1, 1, 3), PartPose.offset(0, 9, 0));
        p21.addOrReplaceChild("dedo_a_e", CubeListBuilder.create()
                .texOffs(20, 55).addBox(-0.5f, -0.5f, -4, 1, 1, 4), PartPose.offsetAndRotation(0, 0.5f, -1, 0, 0.5585f, 0));
        p21.addOrReplaceChild("dedo_b_e", CubeListBuilder.create()
                .texOffs(20, 55).addBox(-0.5f, -0.5f, -4, 1, 1, 4), PartPose.offsetAndRotation(0, 0.5f, -1, 0, -0.5585f, 0));
        PartDefinition p24 = p1.addOrReplaceChild("perna_d", CubeListBuilder.create()
                .texOffs(0, 55).mirror().addBox(-1, -1, -1, 2, 8, 2).mirror(false), PartPose.offsetAndRotation(-2.5f, -17, 1, 0.1396f, 0, 0));
        PartDefinition p25 = p24.addOrReplaceChild("canela_d", CubeListBuilder.create()
                .texOffs(8, 55).mirror().addBox(-0.5f, 0, -0.5f, 1, 9, 1).mirror(false), PartPose.offsetAndRotation(0, 7, 0, -0.1396f, 0, 0));
        PartDefinition p26 = p25.addOrReplaceChild("pe_d", CubeListBuilder.create()
                .texOffs(12, 55).mirror().addBox(-1, 0, -1, 2, 1, 2).mirror(false)
                .texOffs(20, 55).mirror().addBox(-0.5f, 0, -5, 1, 1, 4).mirror(false)
                .texOffs(30, 55).mirror().addBox(-0.5f, 0, 1, 1, 1, 3).mirror(false), PartPose.offset(0, 9, 0));
        p26.addOrReplaceChild("dedo_a_d", CubeListBuilder.create()
                .texOffs(20, 55).mirror().addBox(-0.5f, -0.5f, -4, 1, 1, 4).mirror(false), PartPose.offsetAndRotation(0, 0.5f, -1, 0, 0.5585f, 0));
        p26.addOrReplaceChild("dedo_b_d", CubeListBuilder.create()
                .texOffs(20, 55).mirror().addBox(-0.5f, -0.5f, -4, 1, 1, 4).mirror(false), PartPose.offsetAndRotation(0, 0.5f, -1, 0, -0.5585f, 0));
        return LayerDefinition.create(malha, 128, 128);
    }

    public static final AnimationDefinition RESPIRA = AnimationDefinition.Builder.withLength(4).looping()
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.posVec(0, 0.35f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(2, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2f, KeyframeAnimations.degreeVec(-2, 6, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.6f, KeyframeAnimations.degreeVec(1, -7, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("crista_fim", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(5, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4f, KeyframeAnimations.degreeVec(-4, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cauda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(-3, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition VIGIA = AnimationDefinition.Builder.withLength(4).looping()
            .addAnimation("perna_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-62, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(-62, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(118, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(116, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(118, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pe_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(40, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2, KeyframeAnimations.degreeVec(46, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(40, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.degreeVec(0, 0, 4), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0.8f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(4, KeyframeAnimations.posVec(0.8f, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition ANDA = AnimationDefinition.Builder.withLength(1).looping()
            .addAnimation("perna_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(72, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pe_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(18, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(10, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(72, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(10, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pe_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-26, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, -0.6f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.posVec(0, 0.3f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.posVec(0, -0.6f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.posVec(0, 0.3f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.posVec(0, -0.6f, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(7, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(7, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(-6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(7, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-7, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.5f, KeyframeAnimations.degreeVec(-7, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-7, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition BICO_ARMA = AnimationDefinition.Builder.withLength(1)
            .addAnimation("raiz", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.posVec(0, 0, 1.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.posVec(0, 0, 2), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.posVec(0, 0, 2), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-6.4f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(-8, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-8, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-49.6f, -17.6f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(-62, -22, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(-62, -22, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(20.8f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(22.4f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(28, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(28, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(11.2f, 14.4f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(14, 18, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(14, 18, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("asa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, -49.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, -62), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 0, -62), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ponta_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, 112), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 140), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 0, 140), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("asa_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, 12.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(0, 0, 16), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("crista", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("crista_baixa", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(19.2f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cauda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(11.2f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition BICO_GOLPE = AnimationDefinition.Builder.withLength(0.2f)
            .addAnimation("raiz", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 2), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.posVec(0, 0, -4), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.posVec(0, 0, -4), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-8, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("pescoco1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-62, -22, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("pescoco2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("pescoco3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(28, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(14, 18, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-62, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-62, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("asa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -62), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 0, -34), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, -34), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("ponta_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 140), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 0, 60), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, 60), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("asa_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 16), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 0, 34), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, 34), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("crista", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(22, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(22, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("crista_baixa", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("cauda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("mandibula", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("ponta_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 0, -60), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, -60), AnimationChannel.Interpolations.LINEAR))).build();

    public static final AnimationDefinition BICO_VOLTA = AnimationDefinition.Builder.withLength(0.6f)
            .addAnimation("raiz", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, -4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.posVec(0, 0, -3.2f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(16, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(41.6f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-11.2f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-62, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-49.6f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mandibula", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(11.2f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("asa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -34), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, -27.2f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ponta_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 60), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, 48), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("asa_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 34), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, 27.2f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ponta_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -60), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, -48), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("crista", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(22, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(17.6f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cauda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(19.2f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.6f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition BICO_PRESO = AnimationDefinition.Builder.withLength(0.9f)
            .addAnimation("raiz", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, -4), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.posVec(0, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.posVec(0, 0, -2.82f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.posVec(0, 0, -3), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(24, 0, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(22.56f, 0, 5.64f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(24, 0, 6), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(62, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(58.28f, 9.4f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(62, 10, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(31.96f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(5.64f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(6, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-62, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(-34, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-31.96f, 0, 13.16f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(-34, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mandibula", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(14, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(24.44f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(26, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("asa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -34), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, 0, -48), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, -45.12f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(0, 0, -48), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ponta_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 60), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, 0, 118), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, 110.92f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(0, 0, 118), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("asa_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 34), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, 0, 48), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, 45.12f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(0, 0, 48), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ponta_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -60), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(0, 0, -118), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(0, 0, -110.92f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(0, 0, -118), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("crista", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(22, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(-18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(-16.92f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(-18, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cauda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(24, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.15f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4f, KeyframeAnimations.degreeVec(28.2f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition ASA_ARMA = AnimationDefinition.Builder.withLength(0.8f)
            .addAnimation("raiz", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.posVec(0, -1.7f, 0.85f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.posVec(0, -2, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.posVec(0, -2, 1), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(5.1f, -39.1f, 8.5f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(6, -46, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(6, -46, 10), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(-17, 20.4f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(-20, 24, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(-20, 24, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(6.8f, 18.7f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(8, 22, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(8, 22, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("asa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 0, -62.9f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 0, -74), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, -74), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ponta_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 0, 134.3f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 0, 158), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 158), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("asa_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(0, 0, 8.5f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(0, 0, 10), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 10), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(-27.2f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(-32, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(-32, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(44.2f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pe_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(-17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(-27.2f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(-32, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(-32, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(44.2f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pe_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(-17, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("crista", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.35f, KeyframeAnimations.degreeVec(13.6f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55f, KeyframeAnimations.degreeVec(16, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(16, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition ASA_GOLPE = AnimationDefinition.Builder.withLength(0.2f)
            .addAnimation("raiz", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, -2, 1), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.posVec(0, -2, 1), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.posVec(0, -2, 1), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, -46, 10), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(8, 58, 12), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(8, 58, 12), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("pescoco1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-20, 24, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-14, -34, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-14, -34, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(8, 22, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(6, -22, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(6, -22, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("asa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -74), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 0, -82), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, -82), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("ponta_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 158), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 0, 168), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, 168), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("asa_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 10), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(0, 0, 24), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(0, 0, 24), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("perna_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-32, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-32, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-32, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("canela_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("pe_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("perna_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-32, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-32, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-32, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("canela_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("pe_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("crista", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(16, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.1f, KeyframeAnimations.degreeVec(16, 0, 0), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.2f, KeyframeAnimations.degreeVec(16, 0, 0), AnimationChannel.Interpolations.LINEAR))).build();

    public static final AnimationDefinition ASA_VOLTA = AnimationDefinition.Builder.withLength(0.7f)
            .addAnimation("raiz", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, -2, 1), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.posVec(0, -1.2f, 0.6f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(8, 58, 12), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(4.8f, 34.8f, 7.2f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-14, -34, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-8.4f, -20.4f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(6, -22, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(3.6f, -13.2f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("asa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, -82), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, -49.2f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ponta_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 168), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, 100.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("asa_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 24), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, 14.4f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-32, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-19.2f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(31.2f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pe_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-32, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-19.2f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(52, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(31.2f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pe_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("crista", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(16, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(9.6f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition QUEBRADA = AnimationDefinition.Builder.withLength(1.7f)
            .addAnimation("raiz", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.posVec(0, -5, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.posVec(0, -4.8f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.posVec(0, -5, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("corpo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(12, 0, -5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(11.52f, 0, -4.8f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(12, 0, -5), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(34, 14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(32.64f, 13.44f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(34, 14, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(32.64f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(22, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(21.12f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(22, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-6, 0, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(-5.76f, 0, 15.36f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(-6, 0, 16), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("mandibula", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(22, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(21.12f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(22, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("asa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, -52), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, -49.92f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(0, 0, -52), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ponta_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, 128), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 122.88f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(0, 0, 128), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("asa_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, 44), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 42.24f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(0, 0, 44), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ponta_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(0, 0, -112), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, -107.52f), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(0, 0, -112), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(-57.6f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(108, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(103.68f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(108, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pe_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-48, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(-46.08f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(-48, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(-57.6f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(-60, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(108, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(103.68f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(108, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pe_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-48, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(-46.08f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(-48, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("crista", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(-19.2f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(-20, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cauda", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25f, KeyframeAnimations.degreeVec(-12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(-11.52f, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.35f, KeyframeAnimations.degreeVec(-12, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.7f, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();

    public static final AnimationDefinition MORTE = AnimationDefinition.Builder.withLength(0.8f)
            .addAnimation("raiz", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, 14), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.degreeVec(0, 0, 82), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 80), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("raiz", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0, KeyframeAnimations.posVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65f, KeyframeAnimations.posVec(4, 8.5f, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.posVec(4, 8.5f, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(30, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("pescoco2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(40, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("cabeca", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(-10, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("asa_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, -70), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, -12), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("ponta_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3f, KeyframeAnimations.degreeVec(0, 0, 120), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(0, 0, 30), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(-30, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_e", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(60, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("perna_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(18, 0, 0), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("canela_d", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0, KeyframeAnimations.degreeVec(0, 0, 0), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8f, KeyframeAnimations.degreeVec(34, 0, 0), AnimationChannel.Interpolations.CATMULLROM))).build();
}
