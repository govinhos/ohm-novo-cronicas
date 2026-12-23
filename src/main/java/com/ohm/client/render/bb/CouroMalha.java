package com.ohm.client.render.bb;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Gerado por tools/bb/exporta.py a partir de arte/blockbench/couro_estrada.bbmodel. Não edite aqui: mude o projeto e exporte. */
public final class CouroMalha {
    private CouroMalha() {}

    /** @param peca capuz, gibao, calca, bota */
    public static LayerDefinition create(String peca) {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition raiz = malha.getRoot();
        PartDefinition head = raiz.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
        PartDefinition hat = raiz.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
        PartDefinition body = raiz.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
        PartDefinition right_arm = raiz.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, 2, 0));
        PartDefinition left_arm = raiz.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, 2, 0));
        PartDefinition right_leg = raiz.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12, 0));
        PartDefinition left_leg = raiz.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12, 0));
        switch (peca) {
            case "capuz" -> {
                PartDefinition p1 = head.addOrReplaceChild("capuz_touca", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(0.7f)), PartPose.offset(0, 0, 0));
                p1.addOrReplaceChild("capuz_bico", CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-2, -1, 0, 4, 4, 3, new CubeDeformation(0.2f)), PartPose.offsetAndRotation(0, -7, 4, -0.5585f, 0, 0));
            }
            case "gibao" -> {
                PartDefinition p1 = body.addOrReplaceChild("gibao_corpo", CubeListBuilder.create()
                        .texOffs(46, 0).addBox(-4, 0, -2, 8, 12, 4, new CubeDeformation(0.55f)), PartPose.offset(0, 0, 0));
                p1.addOrReplaceChild("gibao_gola", CubeListBuilder.create()
                        .texOffs(70, 0).addBox(-5, 0, -3, 10, 4, 6, new CubeDeformation(0.35f)), PartPose.offset(0, 0, 0));
                p1.addOrReplaceChild("gibao_broche", CubeListBuilder.create()
                        .texOffs(102, 0).addBox(-1, -1, -1, 2, 2, 1), PartPose.offset(0, 2, -3));
                right_arm.addOrReplaceChild("gibao_manga_right", CubeListBuilder.create()
                        .texOffs(42, 16).addBox(-3, -2, -2, 4, 6, 4, new CubeDeformation(0.4f)), PartPose.offset(0, 0, 0));
                right_arm.addOrReplaceChild("gibao_ombro_right", CubeListBuilder.create()
                        .texOffs(58, 16).addBox(-4, 0, -3, 5, 3, 6, new CubeDeformation(0.2f)), PartPose.offsetAndRotation(0, -2, 0, 0, 0, 0.1047f));
                right_arm.addOrReplaceChild("gibao_punho_right", CubeListBuilder.create()
                        .texOffs(80, 16).addBox(-3, 0, -2, 4, 4, 4, new CubeDeformation(0.45f)), PartPose.offset(0, 6, 0));
                left_arm.addOrReplaceChild("gibao_manga_left", CubeListBuilder.create()
                        .texOffs(42, 16).mirror().addBox(-1, -2, -2, 4, 6, 4, new CubeDeformation(0.4f)).mirror(false), PartPose.offset(0, 0, 0));
                left_arm.addOrReplaceChild("gibao_ombro_left", CubeListBuilder.create()
                        .texOffs(58, 16).mirror().addBox(-1, 0, -3, 5, 3, 6, new CubeDeformation(0.2f)).mirror(false), PartPose.offsetAndRotation(0, -2, 0, 0, 0, -0.1047f));
                left_arm.addOrReplaceChild("gibao_punho_left", CubeListBuilder.create()
                        .texOffs(80, 16).mirror().addBox(-1, 0, -2, 4, 4, 4, new CubeDeformation(0.45f)).mirror(false), PartPose.offset(0, 6, 0));
            }
            case "calca" -> {
                PartDefinition p1 = body.addOrReplaceChild("calca_cos", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-4, 0, -2, 8, 3, 4, new CubeDeformation(0.75f))
                        .texOffs(24, 16).addBox(-1, 0, -4, 2, 3, 1, new CubeDeformation(-0.1f)), PartPose.offset(0, 10, 0));
                p1.addOrReplaceChild("calca_bolsa", CubeListBuilder.create()
                        .texOffs(30, 16).addBox(0, 1, -2, 2, 4, 4), PartPose.offsetAndRotation(5, 1, 0, 0, 0, 0.0698f));
                right_leg.addOrReplaceChild("calca_perna_right", CubeListBuilder.create()
                        .texOffs(96, 16).addBox(-2, 0, -2, 4, 9, 4, new CubeDeformation(0.3f)), PartPose.offset(0, 0, 0));
                left_leg.addOrReplaceChild("calca_perna_left", CubeListBuilder.create()
                        .texOffs(96, 16).mirror().addBox(-2, 0, -2, 4, 9, 4, new CubeDeformation(0.3f)).mirror(false), PartPose.offset(0, 0, 0));
            }
            case "bota" -> {
                PartDefinition p1 = right_leg.addOrReplaceChild("bota_pe_right", CubeListBuilder.create()
                        .texOffs(112, 16).addBox(-2, 0, -2, 4, 6, 4, new CubeDeformation(0.55f)), PartPose.offset(0, 6, 0));
                p1.addOrReplaceChild("bota_dobra_right", CubeListBuilder.create()
                        .texOffs(0, 29).addBox(-2, 0, -2, 4, 2, 4, new CubeDeformation(0.85f)), PartPose.offset(0, -1, 0));
                p1.addOrReplaceChild("bota_fivela_right", CubeListBuilder.create()
                        .texOffs(16, 29).addBox(-1, -1, -1, 2, 2, 1, new CubeDeformation(-0.15f)), PartPose.offset(0, 3, -3));
                PartDefinition p4 = left_leg.addOrReplaceChild("bota_pe_left", CubeListBuilder.create()
                        .texOffs(112, 16).mirror().addBox(-2, 0, -2, 4, 6, 4, new CubeDeformation(0.55f)).mirror(false), PartPose.offset(0, 6, 0));
                p4.addOrReplaceChild("bota_dobra_left", CubeListBuilder.create()
                        .texOffs(0, 29).mirror().addBox(-2, 0, -2, 4, 2, 4, new CubeDeformation(0.85f)).mirror(false), PartPose.offset(0, -1, 0));
                p4.addOrReplaceChild("bota_fivela_left", CubeListBuilder.create()
                        .texOffs(16, 29).mirror().addBox(-1, -1, -1, 2, 2, 1, new CubeDeformation(-0.15f)).mirror(false), PartPose.offset(0, 3, -3));
            }
            default -> throw new IllegalArgumentException(peca);
        }
        return LayerDefinition.create(malha, 128, 64);
    }
}
