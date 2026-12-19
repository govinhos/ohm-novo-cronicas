package com.ohm.client.render.art;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.ohm.OhmMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

/**
 * Passageiros sentados nos bancos da carruagem (0.6.1, doc GPT 006 / prancha caravana).
 *
 * <p>Tess: casaco vinho com debrum dourado, cabelo escuro cacheado, gesticula com a mão direita.
 * Viajante: capa verde e bolsa a tiracolo, sentado de frente para Tess, pés apoiados no assoalho.
 * O quadril acompanha a suspensão; ombros, cabeça e bolsa respondem com um pequeno atraso
 * (o chamador passa o solavanco atual e o de alguns ticks antes).</p>
 *
 * <p>Origem no tampo do banco (px, y para cima), frente em -z. O assoalho fica 5,8 px abaixo.</p>
 */
public final class PassengerModel {
    public static final ModelLayerLocation TESS = new ModelLayerLocation(OhmMod.id("passageiro_tess"), "main");
    public static final ModelLayerLocation TRAVELLER = new ModelLayerLocation(OhmMod.id("passageiro_viajante"), "main");

    private final ModelPart root, hips, torso, head, armL, armR, foreR, bag;

    public PassengerModel(ModelPart root) {
        this.root = root;
        hips = root.getChild("hips");
        torso = hips.getChild("torso");
        head = torso.getChild("head");
        armL = torso.getChild("arm_l");
        armR = torso.getChild("arm_r");
        foreR = armR.getChild("fore");
        bag = torso.getChild("bag");
    }

    public static LayerDefinition createTess() {
        return create(true);
    }

    public static LayerDefinition createTraveller() {
        return create(false);
    }

    private static LayerDefinition create(boolean tess) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        Mat m = new Mat(tess ? "t" : "v");
        int[] coat = tess ? Mat.WINE : Mat.COAT;
        int[] hair = tess ? Mat.CURLS : Mat.HAIR;
        PartDefinition hips = Mat.group(r, "hips", 0, 0, 0, 0, 0, 0);
        m.box(hips, coat, -4, 0, -3, 8, 3, 6);
        // Pernas: coxa sobre o banco, canela até o assoalho, bota apoiada.
        for (int s = -1; s <= 1; s += 2) {
            PartDefinition th = m.rot(hips, coat, s * 2.1f, 1.6f, -1, 0, s * 0.08f, 0, -1.8f, -1.8f, -7f, 3.6f, 3.6f, 7.4f);
            PartDefinition sh = m.rot(th, Mat.LEATHER, 0, 0, -6.6f, 0.1f, 0, 0, -1.6f, -6.4f, -1.6f, 3.2f, 6.6f, 3.2f);
            m.box(sh, Mat.BOOTS, -1.8f, -7.4f, -2.8f, 3.6f, 2.2f, 4.6f);
        }
        PartDefinition torso = Mat.named(hips, "torso", coat, 0, 3, 0, tess ? -0.18f : 0.05f, 0, 0, -4, 0, -2.4f, 8, 10.5f, 4.8f);
        if (tess) {
            m.box(torso, Mat.BRASS, -0.4f, 0.4f, -2.7f, 0.8f, 9.6f, 0.4f);           // debrum dourado
            m.box(torso, Mat.LEATHER, -4.2f, 1.2f, -2.6f, 8.4f, 1.2f, 5.2f);         // cinto
            m.box(torso, Mat.BRASS, -0.8f, 1.0f, -2.9f, 1.6f, 1.6f, 0.4f);
            m.box(torso, coat, -4.4f, -1.2f, 1.8f, 8.8f, 4, 1.2f);                   // aba do casaco no banco
        } else {
            m.box(torso, Mat.CAPE_GREEN, -4.6f, 6.4f, -2.8f, 9.2f, 4.4f, 5.6f);      // capa nos ombros
            m.box(torso, Mat.CAPE_GREEN, -4.6f, -2.0f, 2.2f, 9.2f, 12.4f, 1.0f);     // capa nas costas, cai no banco
            m.box(torso, Mat.BRASS, -0.8f, 9.2f, -3.0f, 1.6f, 1.4f, 0.4f);
        }
        PartDefinition head = Mat.named(torso, "head", Mat.SKIN, 0, 10.7f, 0, 0.08f, 0, 0, -3.5f, 0, -3.5f, 7, 7, 7);
        m.box(head, hair, -3.8f, 1.6f, -0.4f, 7.6f, 5.6f, 4.3f);
        m.box(head, hair, -3.9f, 5.6f, -3.9f, 7.8f, 2.0f, 7.8f);
        if (tess) {
            m.box(head, hair, -3.0f, 4.8f, -4.0f, 2.2f, 1.4f, 0.6f);               // cachos na testa
            m.box(head, hair, 0.6f, 4.9f, -4.0f, 2.4f, 1.3f, 0.6f);
            m.box(head, hair, -4.3f, 2.0f, -2.6f, 0.8f, 4.0f, 3.0f);
            m.box(head, hair, 3.5f, 2.0f, -2.6f, 0.8f, 4.0f, 3.0f);
        }
        m.box(head, Mat.EYE, -2.4f, 3.6f, -3.62f, 1.4f, 0.9f, 0.2f);
        m.box(head, Mat.EYE, 1.0f, 3.6f, -3.62f, 1.4f, 0.9f, 0.2f);
        m.box(head, hair, -2.6f, 4.7f, -3.62f, 1.8f, 0.5f, 0.2f);
        m.box(head, hair, 0.8f, 4.7f, -3.62f, 1.8f, 0.5f, 0.2f);
        m.box(head, Mat.SKIN, -0.6f, 2.2f, -4.4f, 1.2f, 1.8f, 1);
        // Braços: o esquerdo descansa no joelho, o direito gesticula (Tess) ou segura a alça da bolsa.
        for (int s = -1; s <= 1; s += 2) {
            PartDefinition arm = Mat.named(torso, s < 0 ? "arm_l" : "arm_r", coat, s * 5.1f, 9.4f, 0, 0.45f, 0, s * 0.1f,
                    -1.6f, -7, -1.6f, 3.2f, 8, 3.2f);
            PartDefinition fore = Mat.named(arm, "fore", coat, 0, -6.4f, 0, 0.9f, 0, 0, -1.4f, -6.2f, -1.4f, 2.8f, 6.4f, 2.8f);
            m.box(fore, Mat.SKIN, -1.2f, -7.6f, -1.2f, 2.4f, 1.6f, 2.4f);           // mão
            if (tess) m.box(fore, Mat.BRASS, -1.6f, -6.2f, -1.6f, 3.2f, 0.8f, 3.2f);  // punho dourado
        }
        // Bolsa a tiracolo (responde ao solavanco com atraso).
        PartDefinition bag = Mat.group(torso, "bag", 4.2f, 3.2f, 0, 0, 0, 0);
        m.box(bag, Mat.LEATHER, 0, -4.2f, -2.4f, 2.6f, 4.4f, 4.8f);
        m.box(bag, Mat.BRASS, 2.5f, -2.6f, -0.6f, 0.4f, 1.2f, 1.2f);
        m.rot(torso, Mat.LEATHER, 0, 5.4f, -2.5f, 0, 0, 0.8f, -0.8f, -7.2f, -0.3f, 1.6f, 14.5f, 0.5f);
        return LayerDefinition.create(mesh, 512, 512);
    }

    /**
     * @param jolt    solavanco da caixa agora (px)
     * @param lagged  solavanco de ~3 ticks antes (ombros e bolsa)
     * @param gesture 0..1 quanto o braço direito está gesticulando
     * @param freeze  se maior que 0, a mão para no meio do gesto (fala do poço seco)
     */
    public void animate(float t, float jolt, float lagged, float gesture, float freeze, float alarm) {
        root.getAllParts().forEach(ModelPart::resetPose);
        hips.y = jolt * 0.6f;
        float breathe = Mth.sin(t * 0.07f);
        torso.xRot += breathe * 0.015f - lagged * 0.05f;
        torso.zRot = lagged * 0.035f;
        head.xRot -= torso.xRot * 0.5f;
        head.zRot = -lagged * 0.02f;
        bag.xRot = -lagged * 0.12f;
        bag.zRot = lagged * 0.08f;
        if (gesture > 0) {
            // Gesto de quem conta: antebraço sobe e desce em arco; no "poço seco" a mão para no alto.
            float g = freeze > 0 ? 0.6f : Mth.sin(t * 0.21f) * 0.5f + 0.5f;
            armR.xRot -= gesture * (0.9f + g * 0.35f);
            armR.zRot -= gesture * 0.15f;
            foreR.xRot += gesture * (0.4f + g * 0.3f);
            head.yRot = gesture * Mth.sin(t * 0.05f) * 0.08f;
        }
        if (alarm > 0) {
            torso.xRot += 0.3f * alarm;
            armL.xRot -= 0.9f * alarm;
            armR.xRot -= 0.9f * alarm;
            head.xRot -= 0.35f * alarm;
        }
    }

    public void render(PoseStack pose, VertexConsumer vc, int light) {
        root.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
    }
}
