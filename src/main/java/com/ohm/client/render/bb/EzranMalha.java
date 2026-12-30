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

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/ezran_manto.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class EzranMalha {
    private EzranMalha() {}

    public static LayerDefinition create() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition p1 = raiz.addOrReplaceChild("raiz", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
        PartDefinition p2 = p1.addOrReplaceChild("corpo", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, 0, -3, 8, 17, 6)
                .texOffs(28, 0).addBox(-3, 17, -2, 6, 6, 4)
                .texOffs(56, 23).addBox(-5, -1, -4, 10, 3, 8, new CubeDeformation(0.35f))
                .texOffs(92, 23).addBox(-1.5f, -1, -5, 3, 3, 1, new CubeDeformation(0.3f))
                .texOffs(28, 116).addBox(-4.5f, 2, -5, 1, 6, 1)
                .texOffs(32, 116).addBox(-5, 8, -5.5f, 2, 2, 2)
                .texOffs(154, 116).addBox(3.5f, 2, -5, 1, 6, 1)
                .texOffs(158, 116).addBox(3, 8, -5.5f, 2, 2, 2), PartPose.offset(0, -28, 0));
        PartDefinition p3 = p2.addOrReplaceChild("saia_frente", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-4.5f, -1, -1, 9, 15, 1), PartPose.offsetAndRotation(0, 0, -3.6f, -0.1571f, 0, 0));
        p3.addOrReplaceChild("barra_frente", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-4.5f, 0, -1, 9, 12, 1), PartPose.offsetAndRotation(0, 14, 0, -0.11f, 0, 0));
        PartDefinition p5 = p2.addOrReplaceChild("saia_tras", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-4.5f, -1, 0, 9, 15, 1), PartPose.offsetAndRotation(0, 0, 3.6f, 0.192f, 0, 0));
        p5.addOrReplaceChild("barra_tras", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-4.5f, 0, 0, 9, 12, 1), PartPose.offsetAndRotation(0, 14, 0, 0.1344f, 0, 0));
        PartDefinition p7 = p2.addOrReplaceChild("saia_d", CubeListBuilder.create()
                .texOffs(128, 0).addBox(-1, -1, -3.5f, 1, 15, 7), PartPose.offsetAndRotation(-4.8f, 0, 0, 0, 0, 0.1745f));
        p7.addOrReplaceChild("barra_d", CubeListBuilder.create()
                .texOffs(144, 0).addBox(-1, 0, -3.5f, 1, 12, 7), PartPose.offsetAndRotation(0, 14, 0, 0, 0, 0.1222f));
        PartDefinition p9 = p2.addOrReplaceChild("saia_e", CubeListBuilder.create()
                .texOffs(160, 0).addBox(0, -1, -3.5f, 1, 15, 7), PartPose.offsetAndRotation(4.8f, 0, 0, 0, 0, -0.1745f));
        p9.addOrReplaceChild("barra_e", CubeListBuilder.create()
                .texOffs(176, 0).addBox(0, 0, -3.5f, 1, 12, 7), PartPose.offsetAndRotation(0, 14, 0, 0, 0, -0.1222f));
        PartDefinition p11 = p2.addOrReplaceChild("saia_fd", CubeListBuilder.create()
                .texOffs(192, 0).addBox(-3, -1, -1, 6, 15, 1), PartPose.offsetAndRotation(-4.2f, 0, -3.2f, -0.1745f, -0.7854f, 0));
        p11.addOrReplaceChild("barra_fd", CubeListBuilder.create()
                .texOffs(206, 0).addBox(-3, 0, -1, 6, 13, 1), PartPose.offsetAndRotation(0, 14, 0, -0.1396f, 0, 0));
        PartDefinition p13 = p2.addOrReplaceChild("saia_fe", CubeListBuilder.create()
                .texOffs(220, 0).addBox(-3, -1, -1, 6, 15, 1), PartPose.offsetAndRotation(4.2f, 0, -3.2f, -0.1745f, 0.7854f, 0));
        p13.addOrReplaceChild("barra_fe", CubeListBuilder.create()
                .texOffs(234, 0).addBox(-3, 0, -1, 6, 13, 1), PartPose.offsetAndRotation(0, 14, 0, -0.1396f, 0, 0));
        PartDefinition p15 = p2.addOrReplaceChild("saia_td", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-3, -1, 0, 6, 15, 1), PartPose.offsetAndRotation(-4.2f, 0, 3.2f, 0.2094f, 0.7854f, 0));
        p15.addOrReplaceChild("barra_td", CubeListBuilder.create()
                .texOffs(14, 23).addBox(-3, 0, 0, 6, 13, 1), PartPose.offsetAndRotation(0, 14, 0, 0.1676f, 0, 0));
        PartDefinition p17 = p2.addOrReplaceChild("saia_te", CubeListBuilder.create()
                .texOffs(28, 23).addBox(-3, -1, 0, 6, 15, 1), PartPose.offsetAndRotation(4.2f, 0, 3.2f, 0.2094f, -0.7854f, 0));
        p17.addOrReplaceChild("barra_te", CubeListBuilder.create()
                .texOffs(42, 23).addBox(-3, 0, 0, 6, 13, 1), PartPose.offsetAndRotation(0, 14, 0, 0.1676f, 0, 0));
        p2.addOrReplaceChild("estola", CubeListBuilder.create()
                .texOffs(100, 23).addBox(-2.5f, 0, -0.6f, 5, 21, 1, new CubeDeformation(0.05f)), PartPose.offsetAndRotation(0, 1, -5, -0.1396f, 0, 0));
        PartDefinition p20 = p2.addOrReplaceChild("tronco", CubeListBuilder.create()
                .texOffs(112, 23).addBox(-5, -15, -3, 10, 15, 6)
                .texOffs(144, 23).addBox(-5.5f, -13, -3.5f, 11, 6, 7, new CubeDeformation(0.1f))
                .texOffs(180, 23).addBox(-1, -10, -4, 2, 9, 1)
                .texOffs(186, 23).addBox(-2, -13, -4.4f, 4, 4, 1, new CubeDeformation(0.1f)), PartPose.offset(0, -1, 0));
        PartDefinition p21 = p20.addOrReplaceChild("manto", CubeListBuilder.create()
                .texOffs(196, 23).addBox(-9, -1, -5, 18, 3, 10), PartPose.offset(0, -15, 0));
        p21.addOrReplaceChild("manto_f", CubeListBuilder.create()
                .texOffs(0, 45).addBox(-8, 0, -0.6f, 16, 7, 1), PartPose.offsetAndRotation(0, 1, -5, -0.2443f, 0, 0));
        p21.addOrReplaceChild("manto_t", CubeListBuilder.create()
                .texOffs(34, 45).addBox(-8, 0, -0.4f, 16, 9, 1), PartPose.offsetAndRotation(0, 1, 5, 0.2443f, 0, 0));
        PartDefinition p24 = p21.addOrReplaceChild("ombreira_d", CubeListBuilder.create()
                .texOffs(68, 45).addBox(-3.5f, -2, -4.5f, 7, 3, 9)
                .texOffs(100, 45).addBox(-2.5f, -2.6f, -3, 5, 1, 6)
                .texOffs(122, 45).addBox(-2, -6.4f, -1.5f, 1, 4, 3)
                .texOffs(130, 45).addBox(-3.1f, -4.4f, -1, 1, 3, 2), PartPose.offsetAndRotation(-8, 0, 0, 0, 0, 0.2793f));
        p24.addOrReplaceChild("placa_d", CubeListBuilder.create()
                .texOffs(176, 105).addBox(-2.5f, 0.4f, -4, 5, 2, 8)
                .texOffs(202, 105).addBox(-1.9f, -2.6f, -3.4f, 1, 4, 1)
                .texOffs(206, 105).addBox(-1.9f, -3.6f, 2.4f, 1, 5, 1), PartPose.offsetAndRotation(-2, 1, 0, 0, 0, 0.4189f));
        PartDefinition p26 = p21.addOrReplaceChild("ombreira_e", CubeListBuilder.create()
                .texOffs(136, 45).addBox(-3.5f, -2, -4.5f, 7, 3, 9)
                .texOffs(168, 45).addBox(-2.5f, -2.6f, -3, 5, 1, 6)
                .texOffs(190, 45).addBox(1, -6.4f, -1.5f, 1, 4, 3)
                .texOffs(198, 45).addBox(2.1f, -4.4f, -1, 1, 3, 2), PartPose.offsetAndRotation(8, 0, 0, 0, 0, -0.2793f));
        p26.addOrReplaceChild("placa_e", CubeListBuilder.create()
                .texOffs(56, 116).addBox(-2.5f, 0.4f, -4, 5, 2, 8)
                .texOffs(82, 116).addBox(0.9f, -2.6f, -3.4f, 1, 4, 1)
                .texOffs(86, 116).addBox(0.9f, -3.6f, 2.4f, 1, 5, 1), PartPose.offsetAndRotation(2, 1, 0, 0, 0, -0.4189f));
        p21.addOrReplaceChild("gola_d", CubeListBuilder.create()
                .texOffs(160, 105).addBox(-2.5f, -10, -0.4f, 5, 10, 1)
                .texOffs(172, 105).addBox(-2.7f, -12, -0.7f, 1, 9, 1), PartPose.offsetAndRotation(-5, 0, 3, 0.2094f, -0.4189f, 0.2269f));
        p21.addOrReplaceChild("lasca_d0", CubeListBuilder.create()
                .texOffs(210, 105).addBox(-0.5f, -2, -0.5f, 1, 4, 1)
                .texOffs(214, 105).addBox(-1, -1, -1, 2, 2, 2), PartPose.offsetAndRotation(-14, -3, -3.5f, -0.2443f, 0, 0.3142f));
        p21.addOrReplaceChild("lasca_d1", CubeListBuilder.create()
                .texOffs(222, 105).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1)
                .texOffs(226, 105).addBox(-1, -1.5f, -1, 2, 3, 2), PartPose.offsetAndRotation(-15.5f, 2, 1, 0, 0.5236f, 0.4712f));
        p21.addOrReplaceChild("lasca_d2", CubeListBuilder.create()
                .texOffs(234, 105).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1)
                .texOffs(238, 105).addBox(-1, -0.5f, -1, 2, 1, 2), PartPose.offsetAndRotation(-13.5f, -7, 2.5f, 0.2443f, 1.0472f, 0.6283f));
        p21.addOrReplaceChild("gola_e", CubeListBuilder.create()
                .texOffs(40, 116).addBox(-2.5f, -10, -0.4f, 5, 10, 1)
                .texOffs(52, 116).addBox(1.7f, -12, -0.7f, 1, 9, 1), PartPose.offsetAndRotation(5, 0, 3, 0.2094f, 0.4189f, -0.2269f));
        p21.addOrReplaceChild("lasca_e0", CubeListBuilder.create()
                .texOffs(90, 116).addBox(-0.5f, -2, -0.5f, 1, 4, 1)
                .texOffs(94, 116).addBox(-1, -1, -1, 2, 2, 2), PartPose.offsetAndRotation(14, -3, -3.5f, -0.2443f, 0, -0.3142f));
        p21.addOrReplaceChild("lasca_e1", CubeListBuilder.create()
                .texOffs(102, 116).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1)
                .texOffs(106, 116).addBox(-1, -1.5f, -1, 2, 3, 2), PartPose.offsetAndRotation(15.5f, 2, 1, 0, 0.5236f, -0.4712f));
        p21.addOrReplaceChild("lasca_e2", CubeListBuilder.create()
                .texOffs(114, 116).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1)
                .texOffs(118, 116).addBox(-1, -0.5f, -1, 2, 1, 2), PartPose.offsetAndRotation(13.5f, -7, 2.5f, 0.2443f, 1.0472f, -0.6283f));
        PartDefinition p36 = p20.addOrReplaceChild("capa", CubeListBuilder.create()
                .texOffs(204, 45).addBox(-8, 0, 0.2f, 16, 14, 1), PartPose.offsetAndRotation(0, -15, 4.6f, 0.1222f, 0, 0));
        PartDefinition p37 = p36.addOrReplaceChild("capa2", CubeListBuilder.create()
                .texOffs(0, 60).addBox(-9, 0, -0.4f, 18, 14, 1), PartPose.offsetAndRotation(0, 14, 0.6f, 0.1047f, 0, 0));
        p37.addOrReplaceChild("capa3", CubeListBuilder.create()
                .texOffs(38, 60).addBox(-9, 0, -0.4f, 18, 12, 1), PartPose.offsetAndRotation(0, 14, 0, 0.1396f, 0, 0));
        PartDefinition p39 = p20.addOrReplaceChild("braco_d", CubeListBuilder.create()
                .texOffs(76, 60).addBox(-2, -1, -2, 4, 11, 4, new CubeDeformation(0.25f)), PartPose.offsetAndRotation(-7.5f, -14, 0, 0, 0, 0.1222f));
        PartDefinition p40 = p39.addOrReplaceChild("antebraco_d", CubeListBuilder.create()
                .texOffs(92, 60).addBox(-2, 0, -2, 4, 9, 4)
                .texOffs(108, 60).addBox(-2.5f, 0, -2.5f, 5, 5, 5, new CubeDeformation(0.1f))
                .texOffs(128, 60).addBox(-3.5f, 4, -3.5f, 7, 7, 7, new CubeDeformation(0.1f))
                .texOffs(0, 116).addBox(-3, 5, -3, 6, 1, 6, new CubeDeformation(0.05f)), PartPose.offsetAndRotation(0, 10, 0, -0.2443f, 0, 0));
        p40.addOrReplaceChild("manga_d", CubeListBuilder.create()
                .texOffs(156, 60).addBox(-3, 0, -0.1f, 6, 10, 1), PartPose.offsetAndRotation(0, 10, 2.5f, 0.1745f, 0, 0));
        PartDefinition p42 = p40.addOrReplaceChild("mao_d", CubeListBuilder.create()
                .texOffs(170, 60).addBox(-1.5f, 0, -1.5f, 3, 4, 3)
                .texOffs(182, 60).addBox(-2, 1, -2, 4, 1, 4)
                .texOffs(214, 60).addBox(-2.55f, 2, -0.5f, 1, 1, 1), PartPose.offsetAndRotation(0, 10, 0, 0.1396f, 0, 0));
        p42.addOrReplaceChild("dedos_d", CubeListBuilder.create()
                .texOffs(198, 60).addBox(-0.5f, 0, -1.6f, 1, 3, 1, new CubeDeformation(-0.05f))
                .texOffs(202, 60).addBox(-0.5f, 0, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f))
                .texOffs(206, 60).addBox(-0.5f, 0, 0.6f, 1, 3, 1, new CubeDeformation(-0.05f)), PartPose.offsetAndRotation(0, 4, 0, -0.1745f, 0, 0));
        p42.addOrReplaceChild("polegar_d", CubeListBuilder.create()
                .texOffs(210, 60).addBox(-0.5f, 0, -0.7f, 1, 3, 1, new CubeDeformation(-0.05f)), PartPose.offsetAndRotation(0, 2, -1.5f, -0.5934f, 0, 0));
        PartDefinition p45 = p20.addOrReplaceChild("braco_e", CubeListBuilder.create()
                .texOffs(218, 60).addBox(-2, -1, -2, 4, 11, 4, new CubeDeformation(0.25f)), PartPose.offsetAndRotation(7.5f, -14, 0, 0, 0, -0.1222f));
        PartDefinition p46 = p45.addOrReplaceChild("antebraco_e", CubeListBuilder.create()
                .texOffs(234, 60).addBox(-2, 0, -2, 4, 9, 4)
                .texOffs(0, 75).addBox(-2.5f, 0, -2.5f, 5, 5, 5, new CubeDeformation(0.1f))
                .texOffs(20, 75).addBox(-3.5f, 4, -3.5f, 7, 7, 7, new CubeDeformation(0.1f))
                .texOffs(126, 116).addBox(-3, 5, -3, 6, 1, 6, new CubeDeformation(0.05f)), PartPose.offsetAndRotation(0, 10, 0, -0.2443f, 0, 0));
        p46.addOrReplaceChild("manga_e", CubeListBuilder.create()
                .texOffs(48, 75).addBox(-3, 0, -0.1f, 6, 10, 1), PartPose.offsetAndRotation(0, 10, 2.5f, 0.1745f, 0, 0));
        PartDefinition p48 = p46.addOrReplaceChild("mao_e", CubeListBuilder.create()
                .texOffs(62, 75).addBox(-1.5f, 0, -1.5f, 3, 4, 3)
                .texOffs(74, 75).addBox(-2, 1, -2, 4, 1, 4)
                .texOffs(106, 75).addBox(1.55f, 2, -0.5f, 1, 1, 1), PartPose.offsetAndRotation(0, 10, 0, 0.1396f, 0, 0));
        p48.addOrReplaceChild("dedos_e", CubeListBuilder.create()
                .texOffs(90, 75).addBox(-0.5f, 0, -1.6f, 1, 3, 1, new CubeDeformation(-0.05f))
                .texOffs(94, 75).addBox(-0.5f, 0, -0.5f, 1, 3, 1, new CubeDeformation(-0.05f))
                .texOffs(98, 75).addBox(-0.5f, 0, 0.6f, 1, 3, 1, new CubeDeformation(-0.05f)), PartPose.offsetAndRotation(0, 4, 0, -0.1745f, 0, 0));
        p48.addOrReplaceChild("polegar_e", CubeListBuilder.create()
                .texOffs(102, 75).addBox(-0.5f, 0, -0.7f, 1, 3, 1, new CubeDeformation(-0.05f)), PartPose.offsetAndRotation(0, 2, -1.5f, -0.5934f, 0, 0));
        PartDefinition p51 = p20.addOrReplaceChild("cabeca", CubeListBuilder.create()
                .texOffs(110, 75).addBox(-3, -8, -2.6f, 6, 8, 6)
                .texOffs(134, 75).addBox(-4.5f, -9, -4, 9, 10, 8, new CubeDeformation(0.3f))
                .texOffs(168, 75).addBox(-5.5f, -10.4f, -5.6f, 11, 2, 7)
                .texOffs(204, 75).addBox(-5.5f, -9, -5, 1, 9, 4)
                .texOffs(220, 75).addBox(4.5f, -9, -5, 1, 9, 4)
                .texOffs(116, 105).addBox(-5, -8.6f, -5.9f, 10, 1, 1, new CubeDeformation(0.1f))
                .texOffs(138, 105).addBox(3, -10.4f, -5.8f, 1, 2, 1, new CubeDeformation(0.05f))
                .texOffs(142, 105).addBox(1, -11.4f, -5.8f, 1, 3, 1, new CubeDeformation(0.05f))
                .texOffs(146, 105).addBox(-2, -11.4f, -5.8f, 1, 3, 1, new CubeDeformation(0.05f))
                .texOffs(150, 105).addBox(-4, -10.4f, -5.8f, 1, 2, 1, new CubeDeformation(0.05f))
                .texOffs(154, 105).addBox(-1, -11, -6.3f, 2, 3, 1, new CubeDeformation(0.05f)), PartPose.offset(0, -16, 0));
        p51.addOrReplaceChild("olho_d", CubeListBuilder.create()
                .texOffs(214, 75).addBox(-1, -0.5f, -0.3f, 2, 1, 1, new CubeDeformation(-0.12f)), PartPose.offsetAndRotation(-1.7f, -4, -2.8f, 0, 0, 0.1745f));
        p51.addOrReplaceChild("olho_e", CubeListBuilder.create()
                .texOffs(230, 75).addBox(-1, -0.5f, -0.3f, 2, 1, 1, new CubeDeformation(-0.12f)), PartPose.offsetAndRotation(1.7f, -4, -2.8f, 0, 0, -0.1745f));
        PartDefinition p54 = p51.addOrReplaceChild("capuz_ponta", CubeListBuilder.create()
                .texOffs(0, 93).addBox(-3.5f, -3, -1, 7, 6, 6), PartPose.offsetAndRotation(0, -9, 2, -0.4189f, 0, 0));
        p54.addOrReplaceChild("capuz_fim", CubeListBuilder.create()
                .texOffs(26, 93).addBox(-2, -1.5f, -0.5f, 4, 4, 6)
                .texOffs(46, 93).addBox(-1, -0.5f, 5.5f, 2, 2, 2), PartPose.offsetAndRotation(0, -1, 4.5f, -0.5236f, 0, 0));
        PartDefinition p56 = p20.addOrReplaceChild("aro", CubeListBuilder.create(), PartPose.offset(0, -18, 10));
        p56.addOrReplaceChild("aro_0", CubeListBuilder.create()
                .texOffs(54, 93).addBox(-3, -15, -0.5f, 6, 1, 1)
                .texOffs(68, 93).addBox(-0.5f, -18, -0.5f, 1, 3, 1), PartPose.offset(0, 0, 0));
        p56.addOrReplaceChild("aro_1", CubeListBuilder.create()
                .texOffs(72, 93).addBox(-3, -15, -0.5f, 6, 1, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.5236f));
        p56.addOrReplaceChild("aro_2", CubeListBuilder.create()
                .texOffs(86, 93).addBox(-3, -15, -0.5f, 6, 1, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.0472f));
        p56.addOrReplaceChild("aro_3", CubeListBuilder.create()
                .texOffs(100, 93).addBox(-3, -15, -0.5f, 6, 1, 1)
                .texOffs(114, 93).addBox(-0.5f, -18, -0.5f, 1, 3, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.5708f));
        p56.addOrReplaceChild("aro_4", CubeListBuilder.create()
                .texOffs(118, 93).addBox(-3, -15, -0.5f, 6, 1, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 2.0944f));
        p56.addOrReplaceChild("aro_5", CubeListBuilder.create()
                .texOffs(132, 93).addBox(-3, -15, -0.5f, 6, 1, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 2.618f));
        p56.addOrReplaceChild("aro_6", CubeListBuilder.create()
                .texOffs(146, 93).addBox(-3, -15, -0.5f, 6, 1, 1)
                .texOffs(160, 93).addBox(-0.5f, -18, -0.5f, 1, 3, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 3.1416f));
        p56.addOrReplaceChild("aro_7", CubeListBuilder.create()
                .texOffs(164, 93).addBox(-3, -15, -0.5f, 6, 1, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 3.6652f));
        p56.addOrReplaceChild("aro_8", CubeListBuilder.create()
                .texOffs(178, 93).addBox(-3, -15, -0.5f, 6, 1, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 4.1888f));
        p56.addOrReplaceChild("aro_9", CubeListBuilder.create()
                .texOffs(192, 93).addBox(-3, -15, -0.5f, 6, 1, 1)
                .texOffs(206, 93).addBox(-0.5f, -18, -0.5f, 1, 3, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 4.7124f));
        p56.addOrReplaceChild("aro_10", CubeListBuilder.create()
                .texOffs(210, 93).addBox(-3, -15, -0.5f, 6, 1, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 5.236f));
        p56.addOrReplaceChild("aro_11", CubeListBuilder.create()
                .texOffs(224, 93).addBox(-3, -15, -0.5f, 6, 1, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 5.7596f));
        p56.addOrReplaceChild("nucleo_0", CubeListBuilder.create()
                .texOffs(238, 93).addBox(-1.5f, -1.5f, -1.5f, 3, 3, 3)
                .texOffs(0, 105).addBox(-2.5f, -2.5f, -2.5f, 5, 5, 5), PartPose.offsetAndRotation(-10.253f, -10.253f, 0, 0.7854f, 0, 0.7854f));
        p56.addOrReplaceChild("nucleo_1", CubeListBuilder.create()
                .texOffs(20, 105).addBox(-1.5f, -1.5f, -1.5f, 3, 3, 3)
                .texOffs(32, 105).addBox(-2.5f, -2.5f, -2.5f, 5, 5, 5), PartPose.offsetAndRotation(-10.253f, 10.253f, 0, 0.7854f, 0, 0.7854f));
        p56.addOrReplaceChild("nucleo_2", CubeListBuilder.create()
                .texOffs(52, 105).addBox(-1.5f, -1.5f, -1.5f, 3, 3, 3)
                .texOffs(64, 105).addBox(-2.5f, -2.5f, -2.5f, 5, 5, 5), PartPose.offsetAndRotation(10.253f, 10.253f, 0, 0.7854f, 0, 0.7854f));
        p56.addOrReplaceChild("nucleo_3", CubeListBuilder.create()
                .texOffs(84, 105).addBox(-1.5f, -1.5f, -1.5f, 3, 3, 3)
                .texOffs(96, 105).addBox(-2.5f, -2.5f, -2.5f, 5, 5, 5), PartPose.offsetAndRotation(10.253f, -10.253f, 0, 0.7854f, 0, 0.7854f));
        p56.addOrReplaceChild("raio_0", CubeListBuilder.create()
                .texOffs(188, 116).addBox(-0.5f, -13, -0.4f, 1, 6, 1)
                .texOffs(192, 116).addBox(-1, -14, -0.8f, 2, 1, 2), PartPose.offset(0, 0, 0));
        p56.addOrReplaceChild("raio_1", CubeListBuilder.create()
                .texOffs(200, 116).addBox(-0.5f, -13, -0.4f, 1, 6, 1)
                .texOffs(204, 116).addBox(-1, -14, -0.8f, 2, 1, 2), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.5708f));
        p56.addOrReplaceChild("raio_2", CubeListBuilder.create()
                .texOffs(212, 116).addBox(-0.5f, -13, -0.4f, 1, 6, 1)
                .texOffs(216, 116).addBox(-1, -14, -0.8f, 2, 1, 2), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 3.1416f));
        p56.addOrReplaceChild("raio_3", CubeListBuilder.create()
                .texOffs(224, 116).addBox(-0.5f, -13, -0.4f, 1, 6, 1)
                .texOffs(228, 116).addBox(-1, -14, -0.8f, 2, 1, 2), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 4.7124f));
        p20.addOrReplaceChild("corrente_d", CubeListBuilder.create()
                .texOffs(24, 116).addBox(-0.5f, -8, -0.3f, 1, 8, 1), PartPose.offsetAndRotation(0, -12, -4.6f, 0, 0, 0.9076f));
        p20.addOrReplaceChild("corrente_e", CubeListBuilder.create()
                .texOffs(150, 116).addBox(-0.5f, -8, -0.3f, 1, 8, 1), PartPose.offsetAndRotation(0, -12, -4.6f, 0, 0, -0.9076f));
        p20.addOrReplaceChild("peito", CubeListBuilder.create()
                .texOffs(166, 116).addBox(-1.5f, -1.5f, -0.8f, 3, 3, 2)
                .texOffs(176, 116).addBox(-2.5f, -2.5f, -0.4f, 5, 5, 1), PartPose.offsetAndRotation(0, -11, -4.8f, 0, 0, 0.7854f));
        return LayerDefinition.create(malha, 256, 256);
    }


}
