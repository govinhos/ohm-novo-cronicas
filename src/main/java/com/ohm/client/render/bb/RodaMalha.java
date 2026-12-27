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
                .texOffs(0, 0).addBox(-17, -11, -11, 34, 10, 27)
                .texOffs(122, 0).addBox(-13, -16, -8, 26, 6, 21)
                .texOffs(216, 0).addBox(-8, -18, -4, 16, 3, 14)
                .texOffs(276, 0).addBox(-12, -2, -9, 24, 7, 23)
                .texOffs(370, 0).addBox(-20, -9, -8, 40, 4, 21)
                .texOffs(126, 37).addBox(-9, -7, -16, 18, 12, 6), PartPose.offset(0, -26, 0));
        PartDefinition p3 = p2.addOrReplaceChild("testa", CubeListBuilder.create()
                .texOffs(0, 37).addBox(-11, -2, -10, 22, 5, 11), PartPose.offsetAndRotation(0, -11, -10, 0.2793f, 0, 0));
        p3.addOrReplaceChild("testa_0", CubeListBuilder.create()
                .texOffs(66, 37).addBox(-1.5f, -5, -1.5f, 3, 6, 3), PartPose.offsetAndRotation(9, 1, -9, 1.2915f, 0, -0.2513f));
        p3.addOrReplaceChild("testa_1", CubeListBuilder.create()
                .texOffs(78, 37).addBox(-1.5f, -8, -1.5f, 3, 9, 3), PartPose.offsetAndRotation(4.5f, 1, -9, 1.2915f, 0, -0.1257f));
        p3.addOrReplaceChild("testa_2", CubeListBuilder.create()
                .texOffs(90, 37).addBox(-1.5f, -5, -1.5f, 3, 6, 3), PartPose.offsetAndRotation(0, 1, -9, 1.2915f, 0, 0));
        p3.addOrReplaceChild("testa_3", CubeListBuilder.create()
                .texOffs(102, 37).addBox(-1.5f, -8, -1.5f, 3, 9, 3), PartPose.offsetAndRotation(-4.5f, 1, -9, 1.2915f, 0, 0.1257f));
        p3.addOrReplaceChild("testa_4", CubeListBuilder.create()
                .texOffs(114, 37).addBox(-1.5f, -5, -1.5f, 3, 6, 3), PartPose.offsetAndRotation(-9, 1, -9, 1.2915f, 0, 0.2513f));
        p2.addOrReplaceChild("recife_0", CubeListBuilder.create()
                .texOffs(174, 37).addBox(-3, -14, -3, 6, 15, 6), PartPose.offsetAndRotation(0, -16, 0, -0.5236f, 0, 0));
        p2.addOrReplaceChild("recife_1", CubeListBuilder.create()
                .texOffs(198, 37).addBox(-2.5f, -11, -2.5f, 5, 12, 5), PartPose.offsetAndRotation(7, -14, 5, -0.7679f, 0, 0.3491f));
        p2.addOrReplaceChild("recife_2", CubeListBuilder.create()
                .texOffs(218, 37).addBox(-2.5f, -12, -2.5f, 5, 13, 5), PartPose.offsetAndRotation(-7, -14, 5, -0.6981f, 0, -0.384f));
        p2.addOrReplaceChild("recife_3", CubeListBuilder.create()
                .texOffs(238, 37).addBox(-2, -8, -2, 4, 9, 4), PartPose.offsetAndRotation(11, -12, -3, -0.3142f, 0, 0.6283f));
        p2.addOrReplaceChild("recife_4", CubeListBuilder.create()
                .texOffs(254, 37).addBox(-2, -7, -2, 4, 8, 4), PartPose.offsetAndRotation(-11, -12, -3, -0.384f, 0, -0.6632f));
        p2.addOrReplaceChild("recife_5", CubeListBuilder.create()
                .texOffs(270, 37).addBox(-2.5f, -10, -2.5f, 5, 11, 5), PartPose.offsetAndRotation(0, -14, 9, -1.0821f, 0, -0.0698f));
        p2.addOrReplaceChild("recife_6", CubeListBuilder.create()
                .texOffs(290, 37).addBox(-1.5f, -6, -1.5f, 3, 7, 3), PartPose.offsetAndRotation(4, -15, -5, -0.1396f, 0, 0.2443f));
        p2.addOrReplaceChild("recife_7", CubeListBuilder.create()
                .texOffs(302, 37).addBox(-1.5f, -5, -1.5f, 3, 6, 3), PartPose.offsetAndRotation(-5, -15, -6, -0.0698f, 0, -0.2793f));
        p2.addOrReplaceChild("craca_0", CubeListBuilder.create()
                .texOffs(314, 37).addBox(-2, -3, -2, 4, 4, 4), PartPose.offsetAndRotation(13, -10, -6, -0.1047f, 0, 0.2723f));
        p2.addOrReplaceChild("craca_1", CubeListBuilder.create()
                .texOffs(330, 37).addBox(-1.5f, -2, -1.5f, 3, 3, 3), PartPose.offsetAndRotation(9, -15, 2, 0, 0, 0.1885f));
        p2.addOrReplaceChild("craca_2", CubeListBuilder.create()
                .texOffs(342, 37).addBox(-2, -3, -2, 4, 4, 4), PartPose.offsetAndRotation(-4, -17, 3, 0.1047f, 0, -0.0838f));
        p2.addOrReplaceChild("craca_3", CubeListBuilder.create()
                .texOffs(358, 37).addBox(-1.5f, -2, -1.5f, 3, 3, 3), PartPose.offsetAndRotation(-12, -15, 7, -0.1047f, 0, -0.2513f));
        p2.addOrReplaceChild("craca_4", CubeListBuilder.create()
                .texOffs(370, 37).addBox(-2, -3, -2, 4, 4, 4), PartPose.offsetAndRotation(-15, -10, 2, 0, 0, -0.3142f));
        p2.addOrReplaceChild("craca_5", CubeListBuilder.create()
                .texOffs(386, 37).addBox(-1.5f, -2, -1.5f, 3, 3, 3), PartPose.offsetAndRotation(16, -10, 6, 0.1047f, 0, 0.3351f));
        p2.addOrReplaceChild("craca_6", CubeListBuilder.create()
                .texOffs(398, 37).addBox(-1.5f, -2, -1.5f, 3, 3, 3), PartPose.offsetAndRotation(-9, -15, -5, -0.1047f, 0, -0.1885f));
        p2.addOrReplaceChild("craca_7", CubeListBuilder.create()
                .texOffs(410, 37).addBox(-1.5f, -2, -1.5f, 3, 3, 3), PartPose.offsetAndRotation(5, -17, 7, 0, 0, 0.1047f));
        p2.addOrReplaceChild("aba_0_d", CubeListBuilder.create()
                .texOffs(422, 37).addBox(-1.5f, -8, -1.5f, 3, 9, 3), PartPose.offsetAndRotation(-18, -7, -6, 0.4189f, 0, -1.3614f));
        p2.addOrReplaceChild("aba_1_d", CubeListBuilder.create()
                .texOffs(434, 37).addBox(-1.5f, -10, -1.5f, 3, 11, 3), PartPose.offsetAndRotation(-18, -7, 1, 0.0524f, 0, -1.3614f));
        p2.addOrReplaceChild("aba_2_d", CubeListBuilder.create()
                .texOffs(446, 37).addBox(-1.5f, -8, -1.5f, 3, 9, 3), PartPose.offsetAndRotation(-18, -7, 8, -0.3142f, 0, -1.3614f));
        p2.addOrReplaceChild("aba_3_d", CubeListBuilder.create()
                .texOffs(458, 37).addBox(-1.5f, -6, -1.5f, 3, 7, 3), PartPose.offsetAndRotation(-18, -7, 13, -0.576f, 0, -1.3614f));
        p2.addOrReplaceChild("alga_0_d", CubeListBuilder.create()
                .texOffs(470, 37).addBox(0, 0, -1.5f, 1, 9, 3), PartPose.offsetAndRotation(-19, -5, -5, 0, 0, -0.1047f));
        p2.addOrReplaceChild("alga_1_d", CubeListBuilder.create()
                .texOffs(478, 37).addBox(0, 0, -1.5f, 1, 12, 3), PartPose.offsetAndRotation(-19, -5, 4, 0, 0, -0.1047f));
        p2.addOrReplaceChild("alga_2_d", CubeListBuilder.create()
                .texOffs(486, 37).addBox(0, 0, -1.5f, 1, 8, 3), PartPose.offsetAndRotation(-18, -5, 11, 0, 0, -0.1047f));
        p2.addOrReplaceChild("alga_3_d", CubeListBuilder.create()
                .texOffs(494, 37).addBox(0, 0, -1.5f, 1, 11, 3), PartPose.offsetAndRotation(-12, -5, 14, 0, 0, -0.1047f));
        p2.addOrReplaceChild("aba_0_e", CubeListBuilder.create()
                .texOffs(0, 58).addBox(-1.5f, -8, -1.5f, 3, 9, 3), PartPose.offsetAndRotation(18, -7, -6, 0.4189f, 0, 1.3614f));
        p2.addOrReplaceChild("aba_1_e", CubeListBuilder.create()
                .texOffs(12, 58).addBox(-1.5f, -10, -1.5f, 3, 11, 3), PartPose.offsetAndRotation(18, -7, 1, 0.0524f, 0, 1.3614f));
        p2.addOrReplaceChild("aba_2_e", CubeListBuilder.create()
                .texOffs(24, 58).addBox(-1.5f, -8, -1.5f, 3, 9, 3), PartPose.offsetAndRotation(18, -7, 8, -0.3142f, 0, 1.3614f));
        p2.addOrReplaceChild("aba_3_e", CubeListBuilder.create()
                .texOffs(36, 58).addBox(-1.5f, -6, -1.5f, 3, 7, 3), PartPose.offsetAndRotation(18, -7, 13, -0.576f, 0, 1.3614f));
        p2.addOrReplaceChild("alga_0_e", CubeListBuilder.create()
                .texOffs(48, 58).addBox(0, 0, -1.5f, 1, 9, 3), PartPose.offsetAndRotation(19, -5, -5, 0, 0, 0.1047f));
        p2.addOrReplaceChild("alga_1_e", CubeListBuilder.create()
                .texOffs(56, 58).addBox(0, 0, -1.5f, 1, 12, 3), PartPose.offsetAndRotation(19, -5, 4, 0, 0, 0.1047f));
        p2.addOrReplaceChild("alga_2_e", CubeListBuilder.create()
                .texOffs(64, 58).addBox(0, 0, -1.5f, 1, 8, 3), PartPose.offsetAndRotation(18, -5, 11, 0, 0, 0.1047f));
        p2.addOrReplaceChild("alga_3_e", CubeListBuilder.create()
                .texOffs(72, 58).addBox(0, 0, -1.5f, 1, 11, 3), PartPose.offsetAndRotation(12, -5, 14, 0, 0, 0.1047f));
        PartDefinition p41 = p2.addOrReplaceChild("olho_d", CubeListBuilder.create()
                .texOffs(88, 58).addBox(-6, -14, -9, 4, 4, 4)
                .texOffs(104, 58).addBox(-6.5f, -14.4f, -8.5f, 5, 1, 5), PartPose.offset(-6, -11, -12));
        p41.addOrReplaceChild("haste_d", CubeListBuilder.create()
                .texOffs(80, 58).addBox(-1, -1, -1, 2, 14, 2), PartPose.offsetAndRotation(0, 0, 0, -0.4737f, 0, 2.7929f));
        PartDefinition p43 = p2.addOrReplaceChild("queixada_d", CubeListBuilder.create(), PartPose.offset(-7, -5, -15));
        p43.addOrReplaceChild("queixada_a_d", CubeListBuilder.create()
                .texOffs(124, 58).addBox(-2.5f, -1, -2.5f, 5, 11, 5), PartPose.offsetAndRotation(0, 0, 0, -0.4969f, 0, 0.2187f));
        p43.addOrReplaceChild("queixada_b_d", CubeListBuilder.create()
                .texOffs(144, 58).addBox(-1.5f, -1, -1.5f, 3, 11, 3), PartPose.offsetAndRotation(-2, 9, -5, -0.1974f, 0, -0.6435f));
        p43.addOrReplaceChild("presa_0_d", CubeListBuilder.create()
                .texOffs(156, 58).addBox(-0.5f, -3, -1, 1, 4, 2), PartPose.offsetAndRotation(0, 7, -5, 0, 0, 1.3265f));
        p43.addOrReplaceChild("presa_1_d", CubeListBuilder.create()
                .texOffs(162, 58).addBox(-0.5f, -3, -1, 1, 4, 2), PartPose.offsetAndRotation(1, 11, -5, 0, 0, 1.3265f));
        PartDefinition p48 = p2.addOrReplaceChild("palpo_d", CubeListBuilder.create(), PartPose.offset(-3, 3, -14));
        p48.addOrReplaceChild("palpo_a_d", CubeListBuilder.create()
                .texOffs(168, 58).addBox(-1, -1, -1, 2, 11, 2), PartPose.offsetAndRotation(0, 0, 0, -0.9018f, 0, 0.3217f));
        p48.addOrReplaceChild("palpo_b_d", CubeListBuilder.create()
                .texOffs(176, 58).addBox(-1, -1, -1, 2, 10, 2), PartPose.offsetAndRotation(-2, 6, -8, 0.2299f, 0, -0.3588f));
        PartDefinition p51 = p2.addOrReplaceChild("antena_d", CubeListBuilder.create(), PartPose.offset(-3, -12, -16));
        p51.addOrReplaceChild("antena_a_d", CubeListBuilder.create()
                .texOffs(184, 58).addBox(-1, -1, -1, 2, 24, 2), PartPose.offsetAndRotation(0, 0, 0, -0.8522f, 0, 2.7986f));
        PartDefinition p53 = p51.addOrReplaceChild("antena2_d", CubeListBuilder.create(), PartPose.offset(-5, -14, -17));
        p53.addOrReplaceChild("antena_b_d", CubeListBuilder.create()
                .texOffs(192, 58).addBox(-0.5f, -1, -0.5f, 1, 25, 1), PartPose.offsetAndRotation(0, 0, 0, -1.0502f, 0, 0.8442f));
        PartDefinition p55 = p2.addOrReplaceChild("olho_e", CubeListBuilder.create()
                .texOffs(196, 58).addBox(2, -14, -9, 4, 4, 4)
                .texOffs(212, 58).addBox(1.5f, -14.4f, -8.5f, 5, 1, 5), PartPose.offset(6, -11, -12));
        p55.addOrReplaceChild("haste_e", CubeListBuilder.create()
                .texOffs(80, 58).mirror().addBox(-1, -1, -1, 2, 14, 2).mirror(false), PartPose.offsetAndRotation(0, 0, 0, -0.4737f, 0, -2.7929f));
        PartDefinition p57 = p2.addOrReplaceChild("queixada_e", CubeListBuilder.create(), PartPose.offset(7, -5, -15));
        p57.addOrReplaceChild("queixada_a_e", CubeListBuilder.create()
                .texOffs(124, 58).mirror().addBox(-2.5f, -1, -2.5f, 5, 11, 5).mirror(false), PartPose.offsetAndRotation(0, 0, 0, -0.4969f, 0, -0.2187f));
        p57.addOrReplaceChild("queixada_b_e", CubeListBuilder.create()
                .texOffs(144, 58).mirror().addBox(-1.5f, -1, -1.5f, 3, 11, 3).mirror(false), PartPose.offsetAndRotation(2, 9, -5, -0.1974f, 0, 0.6435f));
        p57.addOrReplaceChild("presa_0_e", CubeListBuilder.create()
                .texOffs(232, 58).addBox(-0.5f, -3, -1, 1, 4, 2), PartPose.offsetAndRotation(0, 7, -5, 0, 0, -1.3265f));
        p57.addOrReplaceChild("presa_1_e", CubeListBuilder.create()
                .texOffs(238, 58).addBox(-0.5f, -3, -1, 1, 4, 2), PartPose.offsetAndRotation(-1, 11, -5, 0, 0, -1.3265f));
        PartDefinition p62 = p2.addOrReplaceChild("palpo_e", CubeListBuilder.create(), PartPose.offset(3, 3, -14));
        p62.addOrReplaceChild("palpo_a_e", CubeListBuilder.create()
                .texOffs(168, 58).mirror().addBox(-1, -1, -1, 2, 11, 2).mirror(false), PartPose.offsetAndRotation(0, 0, 0, -0.9018f, 0, -0.3217f));
        p62.addOrReplaceChild("palpo_b_e", CubeListBuilder.create()
                .texOffs(176, 58).mirror().addBox(-1, -1, -1, 2, 10, 2).mirror(false), PartPose.offsetAndRotation(2, 6, -8, 0.2299f, 0, 0.3588f));
        PartDefinition p65 = p2.addOrReplaceChild("antena_e", CubeListBuilder.create(), PartPose.offset(3, -12, -16));
        p65.addOrReplaceChild("antena_a_e", CubeListBuilder.create()
                .texOffs(184, 58).mirror().addBox(-1, -1, -1, 2, 24, 2).mirror(false), PartPose.offsetAndRotation(0, 0, 0, -0.8522f, 0, -2.7986f));
        PartDefinition p67 = p65.addOrReplaceChild("antena2_e", CubeListBuilder.create(), PartPose.offset(5, -14, -17));
        p67.addOrReplaceChild("antena_b_e", CubeListBuilder.create()
                .texOffs(192, 58).mirror().addBox(-0.5f, -1, -0.5f, 1, 25, 1).mirror(false), PartPose.offsetAndRotation(0, 0, 0, -1.0502f, 0, -0.8442f));
        PartDefinition p69 = p2.addOrReplaceChild("perna_0_d", CubeListBuilder.create(), PartPose.offset(-14, -2, -3));
        p69.addOrReplaceChild("coxa_0_d", CubeListBuilder.create()
                .texOffs(244, 58).addBox(-3, -1, -3.5f, 6, 18, 7), PartPose.offsetAndRotation(0, 0, 0, -0.181f, 0, 2.2265f));
        PartDefinition p71 = p69.addOrReplaceChild("canela_0_d", CubeListBuilder.create(), PartPose.offset(-13, -10, -3));
        p71.addOrReplaceChild("tibia_0_d", CubeListBuilder.create()
                .texOffs(270, 58).addBox(-2.5f, -1, -3, 5, 24, 6)
                .texOffs(292, 58).addBox(-4, -3, -4, 8, 6, 8), PartPose.offsetAndRotation(0, 0, 0, -0.2222f, 0, 0.3217f));
        p71.addOrReplaceChild("pata_0_d", CubeListBuilder.create()
                .texOffs(324, 58).addBox(-1.5f, -1, -2, 3, 19, 4), PartPose.offsetAndRotation(-7, 21, -5, -0.1702f, 0, 0.2311f));
        p71.addOrReplaceChild("espora_0_d", CubeListBuilder.create()
                .texOffs(338, 58).addBox(-1.5f, -7, -1.5f, 3, 8, 3), PartPose.offsetAndRotation(0, -1, 0, 0, 0, -0.4189f));
        PartDefinition p75 = p2.addOrReplaceChild("perna_0_e", CubeListBuilder.create(), PartPose.offset(14, -2, -3));
        p75.addOrReplaceChild("coxa_0_e", CubeListBuilder.create()
                .texOffs(244, 58).mirror().addBox(-3, -1, -3.5f, 6, 18, 7).mirror(false), PartPose.offsetAndRotation(0, 0, 0, -0.181f, 0, -2.2265f));
        PartDefinition p77 = p75.addOrReplaceChild("canela_0_e", CubeListBuilder.create(), PartPose.offset(13, -10, -3));
        p77.addOrReplaceChild("tibia_0_e", CubeListBuilder.create()
                .texOffs(270, 58).mirror().addBox(-2.5f, -1, -3, 5, 24, 6).mirror(false)
                .texOffs(292, 58).mirror().addBox(-4, -3, -4, 8, 6, 8).mirror(false), PartPose.offsetAndRotation(0, 0, 0, -0.2222f, 0, -0.3217f));
        p77.addOrReplaceChild("pata_0_e", CubeListBuilder.create()
                .texOffs(324, 58).mirror().addBox(-1.5f, -1, -2, 3, 19, 4).mirror(false), PartPose.offsetAndRotation(7, 21, -5, -0.1702f, 0, -0.2311f));
        p77.addOrReplaceChild("espora_0_e", CubeListBuilder.create()
                .texOffs(350, 58).addBox(-1.5f, -7, -1.5f, 3, 8, 3), PartPose.offsetAndRotation(0, -1, 0, 0, 0, 0.4189f));
        PartDefinition p81 = p2.addOrReplaceChild("perna_1_d", CubeListBuilder.create(), PartPose.offset(-15, -2, 6));
        p81.addOrReplaceChild("coxa_1_d", CubeListBuilder.create()
                .texOffs(362, 58).addBox(-3, -1, -3.5f, 6, 23, 7), PartPose.offsetAndRotation(0, 0, 0, 0.0899f, 0, 2.5161f));
        PartDefinition p83 = p81.addOrReplaceChild("canela_1_d", CubeListBuilder.create(), PartPose.offset(-13, -18, 2));
        p83.addOrReplaceChild("tibia_1_d", CubeListBuilder.create()
                .texOffs(388, 58).addBox(-2.5f, -1, -3, 5, 28, 6)
                .texOffs(410, 58).addBox(-4, -3, -4, 8, 6, 8), PartPose.offsetAndRotation(0, 0, 0, 0.0368f, 0, 0.2985f));
        p83.addOrReplaceChild("pata_1_d", CubeListBuilder.create()
                .texOffs(442, 58).addBox(-1.5f, -1, -2, 3, 21, 4), PartPose.offsetAndRotation(-8, 26, 1, 0, 0, 0.1974f));
        p83.addOrReplaceChild("espora_1_d", CubeListBuilder.create()
                .texOffs(456, 58).addBox(-1.5f, -7, -1.5f, 3, 8, 3), PartPose.offsetAndRotation(0, -1, 0, 0, 0, -0.4189f));
        p81.addOrReplaceChild("franja_1_d", CubeListBuilder.create()
                .texOffs(468, 58).addBox(-0.5f, 0, -2, 1, 10, 4), PartPose.offset(-9, -12, 2));
        PartDefinition p88 = p2.addOrReplaceChild("perna_1_e", CubeListBuilder.create(), PartPose.offset(15, -2, 6));
        p88.addOrReplaceChild("coxa_1_e", CubeListBuilder.create()
                .texOffs(362, 58).mirror().addBox(-3, -1, -3.5f, 6, 23, 7).mirror(false), PartPose.offsetAndRotation(0, 0, 0, 0.0899f, 0, -2.5161f));
        PartDefinition p90 = p88.addOrReplaceChild("canela_1_e", CubeListBuilder.create(), PartPose.offset(13, -18, 2));
        p90.addOrReplaceChild("tibia_1_e", CubeListBuilder.create()
                .texOffs(388, 58).mirror().addBox(-2.5f, -1, -3, 5, 28, 6).mirror(false)
                .texOffs(410, 58).mirror().addBox(-4, -3, -4, 8, 6, 8).mirror(false), PartPose.offsetAndRotation(0, 0, 0, 0.0368f, 0, -0.2985f));
        p90.addOrReplaceChild("pata_1_e", CubeListBuilder.create()
                .texOffs(442, 58).mirror().addBox(-1.5f, -1, -2, 3, 21, 4).mirror(false), PartPose.offsetAndRotation(8, 26, 1, 0, 0, -0.1974f));
        p90.addOrReplaceChild("espora_1_e", CubeListBuilder.create()
                .texOffs(478, 58).addBox(-1.5f, -7, -1.5f, 3, 8, 3), PartPose.offsetAndRotation(0, -1, 0, 0, 0, 0.4189f));
        p88.addOrReplaceChild("franja_1_e", CubeListBuilder.create()
                .texOffs(490, 58).addBox(-0.5f, 0, -2, 1, 10, 4), PartPose.offset(9, -12, 2));
        PartDefinition p95 = p2.addOrReplaceChild("perna_2_d", CubeListBuilder.create(), PartPose.offset(-13, -2, 14));
        p95.addOrReplaceChild("coxa_2_d", CubeListBuilder.create()
                .texOffs(0, 92).addBox(-3, -1, -3.5f, 6, 25, 7), PartPose.offsetAndRotation(0, 0, 0, 0.388f, 0, 2.4527f));
        PartDefinition p97 = p95.addOrReplaceChild("canela_2_d", CubeListBuilder.create(), PartPose.offset(-14, -17, 9));
        p97.addOrReplaceChild("tibia_2_d", CubeListBuilder.create()
                .texOffs(26, 92).addBox(-2.5f, -1, -3, 5, 27, 6)
                .texOffs(48, 92).addBox(-4, -3, -4, 8, 6, 8), PartPose.offsetAndRotation(0, 0, 0, 0.2293f, 0, 0.2356f));
        p97.addOrReplaceChild("pata_2_d", CubeListBuilder.create()
                .texOffs(80, 92).addBox(-1.5f, -1, -2, 3, 22, 4), PartPose.offsetAndRotation(-6, 25, 6, 0.1461f, 0, 0.1974f));
        p97.addOrReplaceChild("espora_2_d", CubeListBuilder.create()
                .texOffs(94, 92).addBox(-1.5f, -7, -1.5f, 3, 8, 3), PartPose.offsetAndRotation(0, -1, 0, 0, 0, -0.4189f));
        p95.addOrReplaceChild("franja_2_d", CubeListBuilder.create()
                .texOffs(106, 92).addBox(-0.5f, 0, -2, 1, 10, 4), PartPose.offset(-10, -11, 9));
        PartDefinition p102 = p2.addOrReplaceChild("perna_2_e", CubeListBuilder.create(), PartPose.offset(13, -2, 14));
        p102.addOrReplaceChild("coxa_2_e", CubeListBuilder.create()
                .texOffs(0, 92).mirror().addBox(-3, -1, -3.5f, 6, 25, 7).mirror(false), PartPose.offsetAndRotation(0, 0, 0, 0.388f, 0, -2.4527f));
        PartDefinition p104 = p102.addOrReplaceChild("canela_2_e", CubeListBuilder.create(), PartPose.offset(14, -17, 9));
        p104.addOrReplaceChild("tibia_2_e", CubeListBuilder.create()
                .texOffs(26, 92).mirror().addBox(-2.5f, -1, -3, 5, 27, 6).mirror(false)
                .texOffs(48, 92).mirror().addBox(-4, -3, -4, 8, 6, 8).mirror(false), PartPose.offsetAndRotation(0, 0, 0, 0.2293f, 0, -0.2356f));
        p104.addOrReplaceChild("pata_2_e", CubeListBuilder.create()
                .texOffs(80, 92).mirror().addBox(-1.5f, -1, -2, 3, 22, 4).mirror(false), PartPose.offsetAndRotation(6, 25, 6, 0.1461f, 0, -0.1974f));
        p104.addOrReplaceChild("espora_2_e", CubeListBuilder.create()
                .texOffs(116, 92).addBox(-1.5f, -7, -1.5f, 3, 8, 3), PartPose.offsetAndRotation(0, -1, 0, 0, 0, 0.4189f));
        p102.addOrReplaceChild("franja_2_e", CubeListBuilder.create()
                .texOffs(128, 92).addBox(-0.5f, 0, -2, 1, 10, 4), PartPose.offset(10, -11, 9));
        PartDefinition p109 = p2.addOrReplaceChild("gancho", CubeListBuilder.create()
                .texOffs(138, 92).addBox(-5, -5, -6, 9, 9, 9), PartPose.offset(-16, -5, -9));
        p109.addOrReplaceChild("gancho_braco", CubeListBuilder.create()
                .texOffs(174, 92).addBox(-3.5f, -1, -3.5f, 7, 19, 7), PartPose.offsetAndRotation(0, 0, 0, -0.2827f, 0, 2.1911f));
        PartDefinition p111 = p109.addOrReplaceChild("gancho_mao", CubeListBuilder.create()
                .texOffs(202, 92).addBox(-7, -8, -5, 12, 11, 10), PartPose.offset(-14, -10, -5));
        p111.addOrReplaceChild("anzol_0", CubeListBuilder.create()
                .texOffs(246, 92).addBox(-4, -1, -4, 8, 12, 8), PartPose.offsetAndRotation(-3, -6, 0, 0, 0, 2.8753f));
        p111.addOrReplaceChild("anzol_1", CubeListBuilder.create()
                .texOffs(278, 92).addBox(-3, -1, -3.5f, 6, 12, 7), PartPose.offsetAndRotation(-6, -16, 0, 0, 0, -2.5536f));
        p111.addOrReplaceChild("anzol_2", CubeListBuilder.create()
                .texOffs(304, 92).addBox(-2.5f, -1, -3, 5, 11, 6), PartPose.offsetAndRotation(0, -25, 0, 0, 0, -1.7682f));
        p111.addOrReplaceChild("anzol_3", CubeListBuilder.create()
                .texOffs(326, 92).addBox(-1.5f, -1, -2, 3, 12, 4), PartPose.offsetAndRotation(9, -27, 0, 0, 0, -0.8519f));
        p111.addOrReplaceChild("serra_0", CubeListBuilder.create()
                .texOffs(340, 92).addBox(-1, -3, -1, 2, 4, 2), PartPose.offsetAndRotation(-2, -11, 0, 0, 0, 1.3963f));
        p111.addOrReplaceChild("serra_1", CubeListBuilder.create()
                .texOffs(348, 92).addBox(-1, -3, -1, 2, 4, 2), PartPose.offsetAndRotation(-1, -16, 0, 0, 0, 1.6755f));
        p111.addOrReplaceChild("serra_2", CubeListBuilder.create()
                .texOffs(356, 92).addBox(-1, -3, -1, 2, 4, 2), PartPose.offsetAndRotation(3, -20, 0, 0, 0, 2.234f));
        p111.addOrReplaceChild("serra_3", CubeListBuilder.create()
                .texOffs(364, 92).addBox(-1, -3, -1, 2, 4, 2), PartPose.offsetAndRotation(8, -22, 0, 0, 0, 2.7925f));
        p111.addOrReplaceChild("espora_mao", CubeListBuilder.create()
                .texOffs(372, 92).addBox(-1.5f, -7, -1.5f, 3, 8, 3), PartPose.offsetAndRotation(-7, -5, 0, 0, 0, -1.117f));
        PartDefinition p121 = p111.addOrReplaceChild("gancho_dedo", CubeListBuilder.create(), PartPose.offset(3, -5, 0));
        p121.addOrReplaceChild("dedo_a", CubeListBuilder.create()
                .texOffs(384, 92).addBox(-2.5f, -1, -3, 5, 10, 6), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -2.1295f));
        p121.addOrReplaceChild("dedo_b", CubeListBuilder.create()
                .texOffs(406, 92).addBox(-1.5f, -1, -2, 3, 10, 4), PartPose.offsetAndRotation(8, -5, 0, 0, 0, -2.6779f));
        PartDefinition p124 = p2.addOrReplaceChild("roda_braco", CubeListBuilder.create()
                .texOffs(420, 92).addBox(-5, -6, -7, 11, 11, 11), PartPose.offset(16, -5, -9));
        p124.addOrReplaceChild("roda_umero", CubeListBuilder.create()
                .texOffs(464, 92).addBox(-4, -1, -4, 8, 16, 8), PartPose.offsetAndRotation(0, 0, 0, -0.1991f, 0, -1.9138f));
        p124.addOrReplaceChild("roda_cotovelo", CubeListBuilder.create()
                .texOffs(0, 125).addBox(-3.5f, -1, -3.5f, 7, 13, 7), PartPose.offsetAndRotation(14, -4, -3, 0, 0, -3.0585f));
        p124.addOrReplaceChild("roda_haste", CubeListBuilder.create()
                .texOffs(28, 125).addBox(-2, -1, -2, 4, 15, 4), PartPose.offsetAndRotation(15, -15, -3, 0, 0, 2.9997f));
        p124.addOrReplaceChild("roda_espora", CubeListBuilder.create()
                .texOffs(44, 125).addBox(-2, -7, -2, 4, 8, 4), PartPose.offsetAndRotation(18, -6, -3, 0, 0, 1.2217f));
        PartDefinition p129 = p124.addOrReplaceChild("roda_solta", CubeListBuilder.create(), PartPose.offset(13, -29, -3));
        PartDefinition p130 = p129.addOrReplaceChild("roda", CubeListBuilder.create()
                .texOffs(0, 169).addBox(-3, -3, -6, 6, 6, 12)
                .texOffs(36, 169).addBox(-1.5f, -1.5f, -9, 3, 3, 18), PartPose.offset(0, 0, 0));
        p130.addOrReplaceChild("aro_0", CubeListBuilder.create()
                .texOffs(60, 125).addBox(-4.5f, -16, -5, 9, 3, 2)
                .texOffs(82, 125).addBox(-4.5f, -16, 3, 9, 3, 2)
                .texOffs(104, 125).addBox(-1, -21, -6, 2, 10, 12)
                .texOffs(132, 125).addBox(-1, -14, -4, 2, 12, 2)
                .texOffs(140, 125).addBox(-3, -17, -6, 6, 5, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -1.7453f));
        p130.addOrReplaceChild("aro_1", CubeListBuilder.create()
                .texOffs(154, 125).addBox(-4.5f, -16, -5, 9, 3, 2, new CubeDeformation(0.02f))
                .texOffs(176, 125).addBox(-4.5f, -16, 3, 9, 3, 2, new CubeDeformation(0.02f))
                .texOffs(198, 125).addBox(-1, -21, -6, 2, 10, 12)
                .texOffs(226, 125).addBox(-4, -19, -3, 3, 3, 3), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -2.2689f));
        p130.addOrReplaceChild("aro_2", CubeListBuilder.create()
                .texOffs(238, 125).addBox(-4.5f, -16, -5, 9, 3, 2)
                .texOffs(260, 125).addBox(-4.5f, -16, 3, 9, 3, 2)
                .texOffs(282, 125).addBox(-1, -21, -6, 2, 10, 12)
                .texOffs(310, 125).addBox(0, -14, 4.5f, 3, 8, 1)
                .texOffs(318, 125).addBox(0, -17.5f, -7, 2, 2, 14), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -2.7925f));
        p130.addOrReplaceChild("aro_3", CubeListBuilder.create()
                .texOffs(350, 125).addBox(-4.5f, -16, -5, 9, 3, 2, new CubeDeformation(0.02f))
                .texOffs(372, 125).addBox(-4.5f, -16, 3, 9, 3, 2, new CubeDeformation(0.02f))
                .texOffs(394, 125).addBox(-1, -21, -6, 2, 10, 12)
                .texOffs(422, 125).addBox(-1, -14, -4, 2, 12, 2)
                .texOffs(430, 125).addBox(-3, -17, -6, 6, 5, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 2.9671f));
        p130.addOrReplaceChild("aro_4", CubeListBuilder.create()
                .texOffs(444, 125).addBox(-4.5f, -16, -5, 9, 3, 2)
                .texOffs(466, 125).addBox(-4.5f, -16, 3, 9, 3, 2)
                .texOffs(0, 147).addBox(-1, -19, -6, 2, 10, 12), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 2.4435f));
        p130.addOrReplaceChild("aro_5", CubeListBuilder.create()
                .texOffs(28, 147).addBox(-4.5f, -16, -5, 9, 3, 2, new CubeDeformation(0.02f))
                .texOffs(50, 147).addBox(-4.5f, -16, 3, 9, 3, 2, new CubeDeformation(0.02f))
                .texOffs(72, 147).addBox(-1, -21, -6, 2, 10, 12)
                .texOffs(100, 147).addBox(-4, -19, -3, 3, 3, 3)
                .texOffs(112, 147).addBox(0, -14, 4.5f, 3, 8, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.9199f));
        p130.addOrReplaceChild("aro_6", CubeListBuilder.create()
                .texOffs(120, 147).addBox(-4.5f, -16, -5, 9, 3, 2)
                .texOffs(142, 147).addBox(-4.5f, -16, 3, 9, 3, 2)
                .texOffs(164, 147).addBox(-1, -21, -6, 2, 10, 12)
                .texOffs(192, 147).addBox(-1, -14, -4, 2, 12, 2)
                .texOffs(200, 147).addBox(-3, -17, -6, 6, 5, 1)
                .texOffs(214, 147).addBox(0, -17.5f, -7, 2, 2, 14), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.3963f));
        p130.addOrReplaceChild("aro_7", CubeListBuilder.create()
                .texOffs(246, 147).addBox(-4.5f, -16, -5, 9, 3, 2, new CubeDeformation(0.02f))
                .texOffs(268, 147).addBox(-4.5f, -16, 3, 9, 3, 2, new CubeDeformation(0.02f))
                .texOffs(290, 147).addBox(-1, -19, -6, 2, 8, 12), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.8727f));
        p130.addOrReplaceChild("aro_8", CubeListBuilder.create()
                .texOffs(318, 147).addBox(-4.5f, -16, -5, 9, 3, 2)
                .texOffs(340, 147).addBox(-4.5f, -16, 3, 9, 3, 2)
                .texOffs(362, 147).addBox(-1, -21, -6, 2, 10, 12)
                .texOffs(390, 147).addBox(0, -14, 4.5f, 3, 8, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.3491f));
        p130.addOrReplaceChild("aro_9", CubeListBuilder.create()
                .texOffs(398, 147).addBox(-4.5f, -16, -5, 9, 3, 2, new CubeDeformation(0.02f))
                .texOffs(420, 147).addBox(-4.5f, -16, 3, 9, 3, 2, new CubeDeformation(0.02f))
                .texOffs(442, 147).addBox(-1, -21, -6, 2, 10, 12)
                .texOffs(470, 147).addBox(-1, -14, -4, 2, 12, 2)
                .texOffs(478, 147).addBox(-3, -17, -6, 6, 5, 1)
                .texOffs(492, 147).addBox(-4, -19, -3, 3, 3, 3), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.1745f));
        PartDefinition p141 = p124.addOrReplaceChild("roda_mandibula", CubeListBuilder.create(), PartPose.offset(8, -14, -3));
        p141.addOrReplaceChild("moenda_0", CubeListBuilder.create()
                .texOffs(78, 169).addBox(-3, -1, -3, 6, 11, 6), PartPose.offsetAndRotation(5, 2, 0, 0, 0, 1.7682f));
        p141.addOrReplaceChild("moenda_1", CubeListBuilder.create()
                .texOffs(102, 169).addBox(-2.5f, -1, -2.5f, 5, 11, 5), PartPose.offsetAndRotation(-4, 0, 0, 0, 0, 2.2143f));
        p141.addOrReplaceChild("moenda_2", CubeListBuilder.create()
                .texOffs(122, 169).addBox(-1.5f, -1, -1.5f, 3, 10, 3), PartPose.offsetAndRotation(-11, -5, 0, 0, 0, 2.6779f));
        p141.addOrReplaceChild("mo_0", CubeListBuilder.create()
                .texOffs(134, 169).addBox(-1, -3, -1.5f, 2, 4, 3), PartPose.offsetAndRotation(0, -1, 0, 0, 0, 0.3491f));
        p141.addOrReplaceChild("mo_1", CubeListBuilder.create()
                .texOffs(144, 169).addBox(-1, -3, -1.5f, 2, 4, 3), PartPose.offsetAndRotation(-4, -2, 0, 0, 0, 0.3491f));
        p141.addOrReplaceChild("mo_2", CubeListBuilder.create()
                .texOffs(154, 169).addBox(-1, -3, -1.5f, 2, 4, 3), PartPose.offsetAndRotation(-8, -5, 0, 0, 0, 0.3491f));
        PartDefinition p148 = p2.addOrReplaceChild("cauda1", CubeListBuilder.create()
                .texOffs(164, 169).addBox(-9, -2, -1, 18, 9, 11), PartPose.offsetAndRotation(0, -6, 14, -0.2793f, 0, 0));
        PartDefinition p149 = p148.addOrReplaceChild("cauda2", CubeListBuilder.create()
                .texOffs(222, 169).addBox(-7, -2, -1, 14, 7, 10), PartPose.offsetAndRotation(0, 1, 9, -0.4189f, 0, 0));
        PartDefinition p150 = p149.addOrReplaceChild("cauda3", CubeListBuilder.create()
                .texOffs(270, 169).addBox(-5, -1, -1, 10, 5, 7), PartPose.offsetAndRotation(0, 1, 8, -0.3491f, 0, 0));
        p150.addOrReplaceChild("leque_0", CubeListBuilder.create()
                .texOffs(304, 169).addBox(-2, -1, -1, 4, 2, 10), PartPose.offset(0, 2, 5));
        p150.addOrReplaceChild("leque_1", CubeListBuilder.create()
                .texOffs(332, 169).addBox(-2, -1.05f, -1, 4, 2, 10), PartPose.offsetAndRotation(3, 2, 5, 0, -0.4189f, 0));
        p150.addOrReplaceChild("leque_2", CubeListBuilder.create()
                .texOffs(360, 169).addBox(-2, -1.1f, -1, 4, 2, 10), PartPose.offsetAndRotation(-3, 2, 5, 0, 0.4189f, 0));
        p150.addOrReplaceChild("crista_2", CubeListBuilder.create()
                .texOffs(412, 169).addBox(-1.5f, -5, -1.5f, 3, 6, 3), PartPose.offsetAndRotation(0, -1, 2, -0.8029f, 0, 0));
        p149.addOrReplaceChild("crista_1", CubeListBuilder.create()
                .texOffs(400, 169).addBox(-1.5f, -6, -1.5f, 3, 7, 3), PartPose.offsetAndRotation(0, -1, 3, -0.8029f, 0, 0));
        p148.addOrReplaceChild("crista_0", CubeListBuilder.create()
                .texOffs(388, 169).addBox(-1.5f, -7, -1.5f, 3, 8, 3), PartPose.offsetAndRotation(0, -1, 3, -0.8029f, 0, 0));
        return LayerDefinition.create(malha, 512, 256);
    }


}
