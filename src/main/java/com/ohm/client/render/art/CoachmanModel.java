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
import net.minecraft.world.phys.Vec3;

/**
 * Hale no banco do condutor: sentado de verdade (coxas na horizontal, joelhos dobrados, botas no
 * apoio), casaco longo com cinto de latão e, desde a 0.6.1 (prancha caravana), capuz e manto azul-petróleo,
 * barba cheia, luvas de couro e as rédeas nas duas mãos — o mesmo visual do destroço (GearLayer). Respira, acompanha os solavancos e às vezes olha para a mata.
 * Origem no assento (px, y para cima, frente em -z).
 */
public final class CoachmanModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OhmMod.id("condutor"), "main");
    private final ModelPart root, torso, head, armL, armR, foreL, foreR;

    public CoachmanModel(ModelPart root) {
        this.root = root;
        torso = root.getChild("torso");
        head = torso.getChild("head");
        armL = torso.getChild("arm_l");
        armR = torso.getChild("arm_r");
        foreL = armL.getChild("fore");
        foreR = armR.getChild("fore");
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        Mat m = new Mat("d");
        m.box(r, Mat.COAT, -4, 0, -3, 8, 3, 6);                               // quadril
        m.box(r, Mat.COAT, -4.4f, -1.5f, 2, 8.8f, 4, 1.2f);                   // aba do casaco no banco
        // Pernas: coxas para a frente, canelas para baixo, botas.
        for (int s = -1; s <= 1; s += 2) {
            PartDefinition th = m.rot(r, Mat.COAT, s * 2.1f, 1.6f, -1, 0, s * 0.06f, 0, -1.8f, -1.8f, -8.6f, 3.6f, 3.6f, 9);
            PartDefinition sh = m.rot(th, Mat.COAT, 0, 0, -8, 0.12f, 0, 0, -1.6f, -9, -1.6f, 3.2f, 9.2f, 3.2f);
            m.box(sh, Mat.BOOTS, -1.8f, -11.4f, -2.8f, 3.6f, 3, 4.6f);
            m.box(sh, Mat.BOOTS, -1.9f, -8.6f, -1.9f, 3.8f, 2.6f, 3.8f);
        }
        // Tronco levemente inclinado para a frente.
        PartDefinition torso = Mat.named(r, "torso", Mat.COAT, 0, 3, 0, -0.14f, 0, 0, -4, 0, -2.5f, 8, 11, 5);
        m.box(torso, Mat.BRASS_DARK, -4.2f, 1.2f, -2.7f, 8.4f, 1.2f, 5.4f);   // cinto
        m.box(torso, Mat.BRASS, -0.8f, 1, -2.9f, 1.6f, 1.6f, 0.4f);           // fivela
        m.box(torso, Mat.COAT, -4.3f, 4, -2.8f, 1.4f, 7, 0.4f);               // lapelas
        m.box(torso, Mat.COAT, 2.9f, 4, -2.8f, 1.4f, 7, 0.4f);
        m.box(torso, Mat.SCARF, -4.3f, 9.2f, -2.9f, 8.6f, 2.4f, 5.8f);        // cachecol
        m.rot(torso, Mat.SCARF, 1.5f, 9.4f, -2.9f, 0.1f, 0, 0.12f, -1, -5, -0.4f, 2.2f, 5, 0.6f);
        PartDefinition head = Mat.named(torso, "head", Mat.SKIN, 0, 11.2f, 0, 0.1f, 0, 0, -3.5f, 0, -3.5f, 7, 7, 7);
        m.box(head, Mat.HAIR, -3.7f, 1.5f, -0.5f, 7.4f, 5.4f, 4.2f);          // cabelo atrás e dos lados
        m.box(head, Mat.HAIR, -3.6f, 1.6f, -3.6f, 1.4f, 2, 0.4f);
        m.box(head, Mat.HAIR, 2.2f, 1.6f, -3.6f, 1.4f, 2, 0.4f);
        m.box(head, Mat.EYE, -2.4f, 3.6f, -3.62f, 1.4f, 0.9f, 0.2f);
        m.box(head, Mat.EYE, 1.0f, 3.6f, -3.62f, 1.4f, 0.9f, 0.2f);
        m.box(head, Mat.HAIR, -2.6f, 4.7f, -3.62f, 1.8f, 0.5f, 0.2f);         // sobrancelhas
        m.box(head, Mat.HAIR, 0.8f, 4.7f, -3.62f, 1.8f, 0.5f, 0.2f);
        m.box(head, Mat.SKIN, -0.6f, 2.2f, -4.4f, 1.2f, 1.8f, 1);             // nariz
        // Capuz azul-petróleo (prancha caravana), borda caída sobre a testa, ponta nas costas.
        m.box(head, Mat.CLOAK_TEAL, -4.2f, 7.0f, -4.0f, 8.4f, 1.2f, 8.2f);
        m.box(head, Mat.CLOAK_TEAL, -4.3f, 0.6f, -3.8f, 0.9f, 7.0f, 8.0f);
        m.box(head, Mat.CLOAK_TEAL, 3.4f, 0.6f, -3.8f, 0.9f, 7.0f, 8.0f);
        m.box(head, Mat.CLOAK_TEAL, -4.2f, -0.6f, 3.4f, 8.4f, 8.2f, 0.9f);
        m.box(head, Mat.CLOAK_TEAL, -4.4f, 6.6f, -4.4f, 8.8f, 1.4f, 0.9f);
        m.rot(head, Mat.CLOAK_TEAL, 0, 0.4f, 3.9f, -0.4f, 0, 0, -2.4f, -4, -0.5f, 4.8f, 4, 1);
        m.box(head, Mat.BEARD, -3.7f, -0.4f, -3.9f, 7.4f, 3.0f, 1.2f);       // barba cheia
        m.box(head, Mat.BEARD, -2.8f, -1.6f, -3.7f, 5.6f, 1.4f, 2.0f);
        // Manto sobre os ombros e caindo nas costas até o banco.
        m.box(torso, Mat.CLOAK_TEAL, -4.8f, 7.0f, -2.9f, 9.6f, 4.4f, 5.8f);
        m.box(torso, Mat.CLOAK_TEAL, -4.8f, -2.6f, 2.4f, 9.6f, 13.6f, 1.0f);
        m.box(torso, Mat.BRASS, -0.8f, 9.6f, -3.2f, 1.6f, 1.4f, 0.4f);
        // Braços para a frente, rédeas nas mãos.
        for (int s = -1; s <= 1; s += 2) {
            PartDefinition arm = Mat.named(torso, s < 0 ? "arm_l" : "arm_r", Mat.COAT, s * 5.2f, 9.6f, 0, 0.75f, 0, s * 0.08f,
                    -1.6f, -7, -1.6f, 3.2f, 8, 3.2f);
            PartDefinition fore = Mat.named(arm, "fore", Mat.COAT, 0, -6.4f, 0, 0.95f, 0, 0, -1.4f, -6.2f, -1.4f, 2.8f, 6.4f, 2.8f);
            m.box(fore, Mat.HARNESS, -1.5f, -8.4f, -1.5f, 3, 2.4f, 3);        // luva
            m.box(fore, Mat.COAT, -1.7f, -6.4f, -1.7f, 3.4f, 1.2f, 3.4f);     // punho
        }
        return LayerDefinition.create(mesh, 512, 512);
    }

    /** @param jolt solavanco da caixa (px) para o corpo responder com atraso. */
    public void animate(float t, float jolt, float alarm) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float breathe = Mth.sin(t * 0.08f);
        torso.xRot += breathe * 0.015f - jolt * 0.04f;
        torso.zRot = jolt * 0.03f;
        head.xRot -= torso.xRot * 0.6f;
        // Às vezes olha para a mata, à direita e à esquerda.
        float look = Mth.sin(t * 0.017f);
        head.yRot = (Math.abs(look) > 0.7f ? Math.signum(look) * (Math.abs(look) - 0.7f) * 2.2f : 0) * (1 - alarm);
        float tug = Mth.sin(t * 0.09f) * 0.04f;
        armL.xRot += tug;
        armR.xRot -= tug;
        if (alarm > 0) {
            // Puxa as rédeas com força e se inclina para trás.
            torso.xRot += 0.35f * alarm;
            armL.xRot -= 0.55f * alarm;
            armR.xRot -= 0.55f * alarm;
            foreL.xRot += 0.35f * alarm;
            foreR.xRot += 0.35f * alarm;
            head.yRot = 0.5f * alarm;
        }
    }

    public void render(PoseStack pose, VertexConsumer vc, int light) {
        root.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
    }

    /** Mão (px, espaço do assento), para prender as rédeas. Aproximação pela pose do braço. */
    public Vec3 hand(int side) {
        ModelPart arm = side < 0 ? armL : armR, fore = side < 0 ? foreL : foreR;
        double a = torso.xRot, b = a + arm.xRot, c = b + fore.xRot;
        double y = 3 + 9.6 * Math.cos(a) - 6.4 * Math.cos(b) - 7.4 * Math.cos(c);
        double z = 9.6 * Math.sin(a) - 6.4 * Math.sin(b) - 7.4 * Math.sin(c);
        return new Vec3(side * 5.2, y, z);
    }
}
