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

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/devorador_ecos.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class DevoradorMalha {
    private DevoradorMalha() {}

    public static LayerDefinition create() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition p1 = raiz.addOrReplaceChild("raiz", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        PartDefinition p2 = p1.addOrReplaceChild("corpo", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8, -7, -5, 16, 12, 16)
                .texOffs(64, 0).addBox(-6, 4, -2, 12, 3, 11)
                .texOffs(110, 0).addBox(-3, -9, -6, 6, 3, 17), PartPose.offset(0, -28, 6));
        PartDefinition p3 = p2.addOrReplaceChild("torax", CubeListBuilder.create()
                .texOffs(156, 0).addBox(-10, -12, -19, 20, 9, 20)
                .texOffs(0, 29).addBox(-12, -11, -16, 24, 5, 11)
                .texOffs(70, 29).addBox(-6, -4, -15, 12, 11, 13)
                .texOffs(120, 29).addBox(-3, -14, -17, 6, 3, 18), PartPose.offsetAndRotation(0, -4, -2, -0.384f, 0, 0));
        p3.addOrReplaceChild("orgao", CubeListBuilder.create()
                .texOffs(168, 29).addBox(-4, -5, -3, 8, 9, 6)
                .texOffs(196, 29).addBox(-2, 3, -2, 4, 3, 4), PartPose.offset(0, 2, -15));
        p3.addOrReplaceChild("costelas_d", CubeListBuilder.create()
                .texOffs(212, 29).addBox(-2, -1, -9, 3, 13, 3)
                .texOffs(224, 29).addBox(-1, 11, -9, 8, 3, 3, new CubeDeformation(-0.3f))
                .texOffs(0, 53).addBox(-1.5f, -1, -4, 3, 12, 3)
                .texOffs(12, 53).addBox(-1, 10, -4, 8, 3, 3, new CubeDeformation(-0.3f))
                .texOffs(34, 53).addBox(-1, -1, 1, 3, 11, 3)
                .texOffs(46, 53).addBox(-1, 9, 1, 8, 3, 3, new CubeDeformation(-0.3f))
                .texOffs(68, 53).addBox(-0.5f, -1, 6, 3, 10, 3)
                .texOffs(80, 53).addBox(-1, 8, 6, 8, 3, 3, new CubeDeformation(-0.3f))
                .texOffs(102, 53).addBox(-3, -2, -9, 3, 5, 18), PartPose.offset(-9, -5, -10));
        p3.addOrReplaceChild("costelas_e", CubeListBuilder.create()
                .texOffs(212, 29).mirror().addBox(-1, -1, -9, 3, 13, 3).mirror(false)
                .texOffs(224, 29).mirror().addBox(-7, 11, -9, 8, 3, 3, new CubeDeformation(-0.3f)).mirror(false)
                .texOffs(0, 53).mirror().addBox(-1.5f, -1, -4, 3, 12, 3).mirror(false)
                .texOffs(12, 53).mirror().addBox(-7, 10, -4, 8, 3, 3, new CubeDeformation(-0.3f)).mirror(false)
                .texOffs(34, 53).mirror().addBox(-2, -1, 1, 3, 11, 3).mirror(false)
                .texOffs(46, 53).mirror().addBox(-7, 9, 1, 8, 3, 3, new CubeDeformation(-0.3f)).mirror(false)
                .texOffs(68, 53).mirror().addBox(-2.5f, -1, 6, 3, 10, 3).mirror(false)
                .texOffs(80, 53).mirror().addBox(-7, 8, 6, 8, 3, 3, new CubeDeformation(-0.3f)).mirror(false)
                .texOffs(102, 53).mirror().addBox(0, -2, -9, 3, 5, 18).mirror(false), PartPose.offset(9, -5, -10));
        PartDefinition p7 = p3.addOrReplaceChild("placa_0", CubeListBuilder.create()
                .texOffs(144, 53).addBox(-8, -6, -2, 16, 7, 4)
                .texOffs(184, 53).addBox(-6, -10, -1, 12, 4, 3), PartPose.offsetAndRotation(0, -12, -15, -0.4887f, 0, 0));
        p7.addOrReplaceChild("ponta_0_0", CubeListBuilder.create()
                .texOffs(214, 53).addBox(-1.5f, -5, -1, 3, 6, 2), PartPose.offsetAndRotation(6, -8, 0, 0, 0, 0.2304f));
        p7.addOrReplaceChild("ponta_0_1", CubeListBuilder.create()
                .texOffs(224, 53).addBox(-1.5f, -7, -1, 3, 8, 2), PartPose.offset(0, -8, 0));
        p7.addOrReplaceChild("ponta_0_2", CubeListBuilder.create()
                .texOffs(234, 53).addBox(-1.5f, -9, -1, 3, 10, 2), PartPose.offsetAndRotation(-6, -8, 0, 0, 0, -0.2304f));
        PartDefinition p11 = p3.addOrReplaceChild("placa_1", CubeListBuilder.create()
                .texOffs(0, 76).addBox(-10, -10, -2, 20, 11, 4)
                .texOffs(48, 76).addBox(-8, -14, -1, 16, 4, 3), PartPose.offsetAndRotation(0, -13, -8, -0.6283f, 0, 0));
        p11.addOrReplaceChild("ponta_1_0", CubeListBuilder.create()
                .texOffs(86, 76).addBox(-1.5f, -7, -1, 3, 8, 2), PartPose.offsetAndRotation(8, -12, 0, 0, 0, 0.3072f));
        p11.addOrReplaceChild("ponta_1_1", CubeListBuilder.create()
                .texOffs(96, 76).addBox(-1.5f, -9, -1, 3, 10, 2), PartPose.offset(0, -12, 0));
        p11.addOrReplaceChild("ponta_1_2", CubeListBuilder.create()
                .texOffs(106, 76).addBox(-1.5f, -5, -1, 3, 6, 2), PartPose.offsetAndRotation(-8, -12, 0, 0, 0, -0.3072f));
        PartDefinition p15 = p3.addOrReplaceChild("placa_2", CubeListBuilder.create()
                .texOffs(116, 76).addBox(-9, -11, -2, 18, 12, 4)
                .texOffs(160, 76).addBox(-7, -15, -1, 14, 4, 3), PartPose.offsetAndRotation(0, -12, -1, -0.8029f, 0, 0));
        p15.addOrReplaceChild("ponta_2_0", CubeListBuilder.create()
                .texOffs(194, 76).addBox(-1.5f, -9, -1, 3, 10, 2), PartPose.offsetAndRotation(7, -13, 0, 0, 0, 0.2688f));
        p15.addOrReplaceChild("ponta_2_1", CubeListBuilder.create()
                .texOffs(204, 76).addBox(-1.5f, -5, -1, 3, 6, 2), PartPose.offset(0, -13, 0));
        p15.addOrReplaceChild("ponta_2_2", CubeListBuilder.create()
                .texOffs(214, 76).addBox(-1.5f, -7, -1, 3, 8, 2), PartPose.offsetAndRotation(-7, -13, 0, 0, 0, -0.2688f));
        PartDefinition p19 = p3.addOrReplaceChild("pescoco1", CubeListBuilder.create()
                .texOffs(168, 92).addBox(-5, -5, -11, 10, 9, 12)
                .texOffs(212, 92).addBox(-3, 3, -10, 6, 3, 10), PartPose.offsetAndRotation(0, -8, -17, -0.1396f, 0, 0));
        PartDefinition p20 = p19.addOrReplaceChild("pescoco2", CubeListBuilder.create()
                .texOffs(0, 113).addBox(-4, -4, -11, 8, 8, 12)
                .texOffs(40, 113).addBox(-2, 3, -10, 4, 3, 10), PartPose.offsetAndRotation(0, -1, -10, 0.384f, 0, 0));
        p20.addOrReplaceChild("nuca_1", CubeListBuilder.create()
                .texOffs(78, 113).addBox(-1.5f, -5, -1, 3, 6, 2), PartPose.offsetAndRotation(0, -3, -4, -0.6981f, 0, 0));
        p20.addOrReplaceChild("nuca_2", CubeListBuilder.create()
                .texOffs(88, 113).addBox(-1.5f, -4, -1, 3, 5, 2), PartPose.offsetAndRotation(0, -3, -9, -0.6981f, 0, 0));
        PartDefinition p23 = p20.addOrReplaceChild("cabeca", CubeListBuilder.create()
                .texOffs(98, 113).addBox(-6, -4, -9, 12, 7, 10)
                .texOffs(142, 113).addBox(-5, -3, -16, 10, 7, 8)
                .texOffs(178, 113).addBox(-3, 0, -23, 6, 4, 8)
                .texOffs(206, 113).addBox(2, 3.5f, -22, 1, 4, 1)
                .texOffs(210, 113).addBox(2, 3.5f, -18, 1, 3, 1)
                .texOffs(214, 113).addBox(3, 3.5f, -14, 1, 3, 1)
                .texOffs(218, 113).addBox(3, 3.5f, -10, 1, 3, 1)
                .texOffs(222, 113).addBox(-3, 3.5f, -22, 1, 4, 1)
                .texOffs(226, 113).addBox(-3, 3.5f, -18, 1, 3, 1)
                .texOffs(230, 113).addBox(-4, 3.5f, -14, 1, 3, 1)
                .texOffs(234, 113).addBox(-4, 3.5f, -10, 1, 3, 1), PartPose.offsetAndRotation(0, 0, -10, 0.3491f, 0, 0));
        PartDefinition p24 = p23.addOrReplaceChild("coroa", CubeListBuilder.create(), PartPose.offset(0, -3, -3));
        p24.addOrReplaceChild("coroa_0", CubeListBuilder.create()
                .texOffs(238, 113).addBox(-1.5f, -14, -1, 3, 15, 2), PartPose.offsetAndRotation(0, 1, 0, -1.0821f, 0, 0));
        p24.addOrReplaceChild("coroa_1", CubeListBuilder.create()
                .texOffs(0, 133).addBox(-1.5f, -12, -1, 3, 13, 2), PartPose.offsetAndRotation(-3, 1, 0, -1.0123f, 0, 0.384f));
        p24.addOrReplaceChild("coroa_2", CubeListBuilder.create()
                .texOffs(10, 133).addBox(-1.5f, -12, -1, 3, 13, 2), PartPose.offsetAndRotation(3, 1, 0, -1.0123f, 0, -0.384f));
        p24.addOrReplaceChild("coroa_3", CubeListBuilder.create()
                .texOffs(20, 133).addBox(-1.5f, -10, -1, 3, 11, 2), PartPose.offsetAndRotation(-5, 1, 0, -0.8727f, 0, 0.8378f));
        p24.addOrReplaceChild("coroa_4", CubeListBuilder.create()
                .texOffs(30, 133).addBox(-1.5f, -10, -1, 3, 11, 2), PartPose.offsetAndRotation(5, 1, 0, -0.8727f, 0, -0.8378f));
        p24.addOrReplaceChild("coroa_5", CubeListBuilder.create()
                .texOffs(40, 133).addBox(-1.5f, -7, -1, 3, 8, 2), PartPose.offsetAndRotation(-6, 1, 0, -0.6981f, 0, 1.2915f));
        p24.addOrReplaceChild("coroa_6", CubeListBuilder.create()
                .texOffs(50, 133).addBox(-1.5f, -7, -1, 3, 8, 2), PartPose.offsetAndRotation(6, 1, 0, -0.6981f, 0, -1.2915f));
        PartDefinition p32 = p23.addOrReplaceChild("mandibula", CubeListBuilder.create()
                .texOffs(60, 133).addBox(-5, 0, -4, 10, 3, 6), PartPose.offsetAndRotation(0, 4, -3, 0.1396f, 0, 0));
        p32.addOrReplaceChild("mandibula_d", CubeListBuilder.create()
                .texOffs(92, 133).addBox(-1, 0, -15, 4, 3, 16)
                .texOffs(132, 133).addBox(2, -3, -15, 1, 4, 1)
                .texOffs(136, 133).addBox(2, -1, -11, 1, 2, 1)
                .texOffs(140, 133).addBox(2, -1, -7, 1, 2, 1)
                .texOffs(144, 133).addBox(2, -1, -3, 1, 2, 1)
                .texOffs(148, 133).addBox(-1, -3, -17, 1, 5, 2), PartPose.offsetAndRotation(-3, 1, -3, 0, -0.0698f, 0));
        p32.addOrReplaceChild("mandibula_e", CubeListBuilder.create()
                .texOffs(92, 133).mirror().addBox(-3, 0, -15, 4, 3, 16).mirror(false)
                .texOffs(132, 133).mirror().addBox(-3, -3, -15, 1, 4, 1).mirror(false)
                .texOffs(136, 133).mirror().addBox(-3, -1, -11, 1, 2, 1).mirror(false)
                .texOffs(140, 133).mirror().addBox(-3, -1, -7, 1, 2, 1).mirror(false)
                .texOffs(144, 133).mirror().addBox(-3, -1, -3, 1, 2, 1).mirror(false)
                .texOffs(148, 133).mirror().addBox(0, -3, -17, 1, 5, 2).mirror(false), PartPose.offsetAndRotation(3, 1, -3, 0, 0.0698f, 0));
        p19.addOrReplaceChild("nuca_0", CubeListBuilder.create()
                .texOffs(68, 113).addBox(-1.5f, -6, -1, 3, 7, 2), PartPose.offsetAndRotation(0, -4, -7, -0.6981f, 0, 0));
        PartDefinition p36 = p3.addOrReplaceChild("braco_d", CubeListBuilder.create()
                .texOffs(100, 159).addBox(-3, -1, -3, 6, 20, 6)
                .texOffs(124, 159).addBox(-4.5f, -2, -4.5f, 9, 5, 9), PartPose.offsetAndRotation(-11, -8, -12, -0.5397f, 0, 2.1426f));
        PartDefinition p37 = p36.addOrReplaceChild("antebraco_d", CubeListBuilder.create()
                .texOffs(160, 159).addBox(-2.5f, -1, -2.5f, 5, 37, 5)
                .texOffs(180, 159).addBox(-3.5f, -2, -3.5f, 7, 5, 7), PartPose.offsetAndRotation(0, 19, 0, -0.3892f, 0, -2.0405f));
        p37.addOrReplaceChild("gancho_d", CubeListBuilder.create()
                .texOffs(208, 159).addBox(-2, -1, -3, 4, 9, 6)
                .texOffs(228, 159).addBox(-1.5f, 7, -2, 3, 8, 5)
                .texOffs(244, 159).addBox(-1, 14, -1, 2, 11, 3)
                .texOffs(0, 201).addBox(-1, -4, 2, 2, 6, 5), PartPose.offsetAndRotation(0, 36, 0, 0.2187f, 0, -0.284f));
        PartDefinition p39 = p3.addOrReplaceChild("bracinho_d", CubeListBuilder.create()
                .texOffs(14, 201).addBox(-1, -1, -1, 2, 19, 2), PartPose.offsetAndRotation(-6, -1, -18, -0.2423f, 0, 0.1688f));
        p39.addOrReplaceChild("maozinha_d", CubeListBuilder.create()
                .texOffs(22, 201).addBox(-1, -1, -1, 2, 14, 2)
                .texOffs(30, 201).addBox(-1.5f, -2, -1.5f, 3, 5, 3)
                .texOffs(42, 201).addBox(0.5f, 11, -0.5f, 1, 6, 1)
                .texOffs(46, 201).addBox(-1.5f, 11, -0.5f, 1, 6, 1), PartPose.offsetAndRotation(0, 18, 0, -0.499f, 0, -0.7055f));
        PartDefinition p41 = p3.addOrReplaceChild("braco_e", CubeListBuilder.create()
                .texOffs(100, 159).mirror().addBox(-3, -1, -3, 6, 20, 6).mirror(false)
                .texOffs(124, 159).mirror().addBox(-4.5f, -2, -4.5f, 9, 5, 9).mirror(false), PartPose.offsetAndRotation(11, -8, -12, -0.5397f, 0, -2.1426f));
        PartDefinition p42 = p41.addOrReplaceChild("antebraco_e", CubeListBuilder.create()
                .texOffs(160, 159).mirror().addBox(-2.5f, -1, -2.5f, 5, 37, 5).mirror(false)
                .texOffs(180, 159).mirror().addBox(-3.5f, -2, -3.5f, 7, 5, 7).mirror(false), PartPose.offsetAndRotation(0, 19, 0, -0.3892f, 0, 2.0405f));
        p42.addOrReplaceChild("gancho_e", CubeListBuilder.create()
                .texOffs(208, 159).mirror().addBox(-2, -1, -3, 4, 9, 6).mirror(false)
                .texOffs(228, 159).mirror().addBox(-1.5f, 7, -2, 3, 8, 5).mirror(false)
                .texOffs(244, 159).mirror().addBox(-1, 14, -1, 2, 11, 3).mirror(false)
                .texOffs(0, 201).mirror().addBox(-1, -4, 2, 2, 6, 5).mirror(false), PartPose.offsetAndRotation(0, 36, 0, 0.2187f, 0, 0.284f));
        PartDefinition p44 = p3.addOrReplaceChild("bracinho_e", CubeListBuilder.create()
                .texOffs(14, 201).mirror().addBox(-1, -1, -1, 2, 19, 2).mirror(false), PartPose.offsetAndRotation(6, -1, -18, -0.2423f, 0, -0.1688f));
        p44.addOrReplaceChild("maozinha_e", CubeListBuilder.create()
                .texOffs(22, 201).mirror().addBox(-1, -1, -1, 2, 14, 2).mirror(false)
                .texOffs(30, 201).mirror().addBox(-1.5f, -2, -1.5f, 3, 5, 3).mirror(false)
                .texOffs(42, 201).mirror().addBox(-1.5f, 11, -0.5f, 1, 6, 1).mirror(false)
                .texOffs(46, 201).mirror().addBox(0.5f, 11, -0.5f, 1, 6, 1).mirror(false), PartPose.offsetAndRotation(0, 18, 0, -0.499f, 0, 0.7055f));
        PartDefinition p46 = p2.addOrReplaceChild("placa_3", CubeListBuilder.create()
                .texOffs(0, 92).addBox(-7, -7, -2, 14, 8, 4)
                .texOffs(36, 92).addBox(-5, -11, -1, 10, 4, 3), PartPose.offsetAndRotation(0, -6, 3, -0.8378f, 0, 0));
        p46.addOrReplaceChild("ponta_3_0", CubeListBuilder.create()
                .texOffs(62, 92).addBox(-1.5f, -5, -1, 3, 6, 2), PartPose.offsetAndRotation(5, -9, 0, 0, 0, 0.192f));
        p46.addOrReplaceChild("ponta_3_1", CubeListBuilder.create()
                .texOffs(72, 92).addBox(-1.5f, -7, -1, 3, 8, 2), PartPose.offset(0, -9, 0));
        p46.addOrReplaceChild("ponta_3_2", CubeListBuilder.create()
                .texOffs(82, 92).addBox(-1.5f, -9, -1, 3, 10, 2), PartPose.offsetAndRotation(-5, -9, 0, 0, 0, -0.192f));
        PartDefinition p50 = p2.addOrReplaceChild("placa_4", CubeListBuilder.create()
                .texOffs(92, 92).addBox(-5, -4, -2, 10, 5, 4)
                .texOffs(120, 92).addBox(-3, -8, -1, 6, 4, 3), PartPose.offsetAndRotation(0, -5, 9, -1.0123f, 0, 0));
        p50.addOrReplaceChild("ponta_4_0", CubeListBuilder.create()
                .texOffs(138, 92).addBox(-1.5f, -7, -1, 3, 8, 2), PartPose.offsetAndRotation(3, -6, 0, 0, 0, 0.1152f));
        p50.addOrReplaceChild("ponta_4_1", CubeListBuilder.create()
                .texOffs(148, 92).addBox(-1.5f, -9, -1, 3, 10, 2), PartPose.offset(0, -6, 0));
        p50.addOrReplaceChild("ponta_4_2", CubeListBuilder.create()
                .texOffs(158, 92).addBox(-1.5f, -5, -1, 3, 6, 2), PartPose.offsetAndRotation(-3, -6, 0, 0, 0, -0.1152f));
        PartDefinition p54 = p2.addOrReplaceChild("perna_m_d", CubeListBuilder.create()
                .texOffs(154, 133).addBox(-2.5f, -1, -2.5f, 5, 20, 5)
                .texOffs(174, 133).addBox(-3.5f, -2, -3.5f, 7, 5, 7), PartPose.offsetAndRotation(-8, 1, 0, 0.108f, 0, 2.433f));
        p54.addOrReplaceChild("canela_m_d", CubeListBuilder.create()
                .texOffs(202, 133).addBox(-2, -1, -2, 4, 22, 4)
                .texOffs(218, 133).addBox(-1.5f, 21, -1.5f, 3, 15, 3)
                .texOffs(230, 133).addBox(-1, 35, -1, 2, 7, 2)
                .texOffs(238, 133).addBox(-3, 0, -1, 2, 8, 2), PartPose.offsetAndRotation(0, 19, 0, 0.0963f, 0, -2.3148f));
        PartDefinition p56 = p2.addOrReplaceChild("perna_t_d", CubeListBuilder.create()
                .texOffs(0, 159).addBox(-3, -1, -3, 6, 20, 6)
                .texOffs(24, 159).addBox(-4, -2, -4, 8, 5, 8), PartPose.offsetAndRotation(-7, 2, 9, 0.5552f, 0, 2.6225f));
        p56.addOrReplaceChild("canela_t_d", CubeListBuilder.create()
                .texOffs(56, 159).addBox(-2, -1, -2, 4, 21, 4)
                .texOffs(72, 159).addBox(-1.5f, 20, -1.5f, 3, 15, 3)
                .texOffs(84, 159).addBox(-1, 34, -1, 2, 7, 2)
                .texOffs(92, 159).addBox(-3, 0, -1, 2, 8, 2), PartPose.offsetAndRotation(0, 19, 0, 0.5852f, 0, -2.3204f));
        PartDefinition p58 = p2.addOrReplaceChild("perna_m_e", CubeListBuilder.create()
                .texOffs(154, 133).mirror().addBox(-2.5f, -1, -2.5f, 5, 20, 5).mirror(false)
                .texOffs(174, 133).mirror().addBox(-3.5f, -2, -3.5f, 7, 5, 7).mirror(false), PartPose.offsetAndRotation(8, 1, 0, 0.108f, 0, -2.433f));
        p58.addOrReplaceChild("canela_m_e", CubeListBuilder.create()
                .texOffs(202, 133).mirror().addBox(-2, -1, -2, 4, 22, 4).mirror(false)
                .texOffs(218, 133).mirror().addBox(-1.5f, 21, -1.5f, 3, 15, 3).mirror(false)
                .texOffs(230, 133).mirror().addBox(-1, 35, -1, 2, 7, 2).mirror(false)
                .texOffs(238, 133).mirror().addBox(1, 0, -1, 2, 8, 2).mirror(false), PartPose.offsetAndRotation(0, 19, 0, 0.0963f, 0, 2.3148f));
        PartDefinition p60 = p2.addOrReplaceChild("perna_t_e", CubeListBuilder.create()
                .texOffs(0, 159).mirror().addBox(-3, -1, -3, 6, 20, 6).mirror(false)
                .texOffs(24, 159).mirror().addBox(-4, -2, -4, 8, 5, 8).mirror(false), PartPose.offsetAndRotation(7, 2, 9, 0.5552f, 0, -2.6225f));
        p60.addOrReplaceChild("canela_t_e", CubeListBuilder.create()
                .texOffs(56, 159).mirror().addBox(-2, -1, -2, 4, 21, 4).mirror(false)
                .texOffs(72, 159).mirror().addBox(-1.5f, 20, -1.5f, 3, 15, 3).mirror(false)
                .texOffs(84, 159).mirror().addBox(-1, 34, -1, 2, 7, 2).mirror(false)
                .texOffs(92, 159).mirror().addBox(1, 0, -1, 2, 8, 2).mirror(false), PartPose.offsetAndRotation(0, 19, 0, 0.5852f, 0, 2.3204f));
        PartDefinition p62 = p2.addOrReplaceChild("cauda1", CubeListBuilder.create()
                .texOffs(50, 201).addBox(-5, -4, -1, 10, 9, 12), PartPose.offsetAndRotation(0, -2, 10, -0.2443f, 0, 0));
        PartDefinition p63 = p62.addOrReplaceChild("cauda2", CubeListBuilder.create()
                .texOffs(94, 201).addBox(-4, -4, -1, 8, 7, 13), PartPose.offsetAndRotation(0, 0, 10, -0.2793f, 0, 0));
        PartDefinition p64 = p63.addOrReplaceChild("cauda3", CubeListBuilder.create()
                .texOffs(136, 201).addBox(-2, -2, -1, 4, 4, 13)
                .texOffs(170, 201).addBox(-1, -5, 9, 2, 9, 14), PartPose.offsetAndRotation(0, 0, 11, 0.3142f, 0, 0));
        p64.addOrReplaceChild("crista_2", CubeListBuilder.create()
                .texOffs(222, 201).addBox(-1.5f, -5, -1, 3, 6, 2), PartPose.offsetAndRotation(0, -1, 4, -0.8727f, 0, 0));
        p63.addOrReplaceChild("crista_1", CubeListBuilder.create()
                .texOffs(212, 201).addBox(-1.5f, -6, -1, 3, 7, 2), PartPose.offsetAndRotation(0, -2, 4, -0.8727f, 0, 0));
        p62.addOrReplaceChild("crista_0", CubeListBuilder.create()
                .texOffs(202, 201).addBox(-1.5f, -7, -1, 3, 8, 2), PartPose.offsetAndRotation(0, -3, 3, -0.8727f, 0, 0));
        return LayerDefinition.create(malha, 256, 256);
    }


}
