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
 * Cervo de Eldhollow (0.7.2, doc 017): corpo esguio, garupa alta, pescoço que vai do pasto ao alerta e galhada curta em
 * forquilha. Só existe na cena da viagem. Coordenadas em px, y para cima, frente em -z (mesmo padrão do cavalo).
 */
public final class DeerModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OhmMod.id("cervo"), "main");

    private final ModelPart root, body, neck, head, ears, antlers, tail;
    private final ModelPart[] upper = new ModelPart[4], lower = new ModelPart[4];

    public DeerModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        neck = body.getChild("neck");
        head = neck.getChild("head");
        ears = head.getChild("ears");
        antlers = head.getChild("antlers");
        tail = body.getChild("tail");
        for (int i = 0; i < 4; i++) {
            upper[i] = root.getChild("leg" + i);
            lower[i] = upper[i].getChild("lower");
        }
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        Mat m = new Mat("c");
        PartDefinition b = Mat.group(r, "body", 0, 0, 0, 0, 0, 0);
        m.box(b, Mat.COAT_HORSE, -3.2f, 14, -8, 6.4f, 7, 16);        // tronco
        m.box(b, Mat.COAT_HORSE, -3, 13.4f, -9.4f, 6, 7.4f, 4);      // peito
        m.box(b, Mat.COAT_HORSE, -3.4f, 15, 4, 6.8f, 7, 5.4f);       // garupa
        m.box(b, Mat.BLAZE, -2.2f, 13.6f, -5, 4.4f, 0.6f, 11);       // ventre claro
        m.box(b, Mat.BLAZE, -2.4f, 16, 9.2f, 4.8f, 4.6f, 0.4f);      // espelho da garupa
        Mat.named(b, "tail", Mat.BLAZE, 0, 21, 9.4f, 0.5f, 0, 0, -0.9f, -3.4f, -0.2f, 1.8f, 3.8f, 1.2f);
        PartDefinition neck = Mat.named(b, "neck", Mat.COAT_HORSE, 0, 19, -8, -0.55f, 0, 0, -1.7f, -2, -2.2f, 3.4f, 11.5f, 4.2f);
        m.box(neck, Mat.BLAZE, -1.1f, 1, -2.5f, 2.2f, 5, 0.4f);
        PartDefinition head = Mat.named(neck, "head", Mat.COAT_HORSE, 0, 9, -0.4f, 0.35f, 0, 0, -1.8f, -1.4f, -4.6f, 3.6f, 3.8f, 5.4f);
        m.box(head, Mat.MUZZLE, -1.2f, -1.4f, -8, 2.4f, 2.6f, 3.6f);
        m.box(head, Mat.EYE, -1.95f, 0.6f, -3, 0.25f, 0.9f, 0.9f);
        m.box(head, Mat.EYE, 1.7f, 0.6f, -3, 0.25f, 0.9f, 0.9f);
        PartDefinition ears = Mat.group(head, "ears", 0, 2, 0, 0, 0, 0);
        m.rot(ears, Mat.COAT_HORSE, -1.7f, 0, 0, 0, 0, 0.95f, -0.8f, 0, -0.3f, 1.6f, 3.6f, 0.6f);
        m.rot(ears, Mat.COAT_HORSE, 1.7f, 0, 0, 0, 0, -0.95f, -0.8f, 0, -0.3f, 1.6f, 3.6f, 0.6f);
        PartDefinition an = Mat.group(head, "antlers", 0, 2.2f, -0.8f, 0, 0, 0);
        for (int s = -1; s <= 1; s += 2) {
            m.rot(an, Mat.ROPE, s, 0, 0, -0.25f, 0, -s * 0.45f, -0.4f, 0, -0.4f, 0.8f, 6.5f, 0.8f);
            m.rot(an, Mat.ROPE, s * 2.4f, 2.8f, -0.6f, -0.9f, 0, -s * 0.2f, -0.3f, 0, -0.3f, 0.6f, 3.4f, 0.6f);
            m.rot(an, Mat.ROPE, s * 3.6f, 5.4f, -1.4f, 0.35f, 0, -s * 0.7f, -0.3f, 0, -0.3f, 0.6f, 3.6f, 0.6f);
        }
        float[][] legs = {{-2, -6.6f}, {2, -6.6f}, {-2, 6.4f}, {2, 6.4f}};
        for (int i = 0; i < 4; i++) {
            boolean hind = i >= 2;
            PartDefinition up = Mat.named(r, "leg" + i, Mat.COAT_HORSE, legs[i][0], 16, legs[i][1], 0, 0, 0,
                    -1.2f, -8, -1.4f, 2.4f, 9, hind ? 3.4f : 2.6f);
            PartDefinition lo = Mat.named(up, "lower", Mat.COAT_HORSE, 0, -7.6f, hind ? 0.6f : 0, 0, 0, 0, -0.8f, -7.4f, -0.8f, 1.6f, 7.8f, 1.6f);
            m.box(lo, Mat.HOOF, -0.9f, -8.4f, -1.1f, 1.8f, 1.2f, 2);
        }
        return LayerDefinition.create(mesh, 512, 512);
    }

    /** @param alert 0 pastando, 1 cabeça erguida; @param run ticks de fuga (−1 parado); @param buck com galhada. */
    public void animate(float t, float alert, float run, boolean buck) {
        root.getAllParts().forEach(ModelPart::resetPose);
        antlers.visible = buck;
        float a = alert * alert * (3 - 2 * alert);
        neck.xRot = Mth.lerp(a, -2.25f, -0.32f) + Mth.sin(t * 0.16f) * 0.05f * (1 - a);
        head.xRot = Mth.lerp(a, 0.55f, 0.28f);
        head.yRot = a * Mth.sin(t * 0.09f) * 0.12f;
        ears.xRot = a * -0.15f + Mth.sin(t * 0.21f) * 0.1f * (1 - a);
        tail.zRot = Mth.sin(t * 0.3f) * 0.2f;
        if (run >= 0) {
            float g = run * 0.42f * 2, up = Mth.clamp(run / 3f, 0, 1);
            tail.xRot -= 2.0f * up; // bandeira branca: o sinal de alarme do cervo
            for (int i = 0; i < 4; i++) {
                float s = Mth.sin(g + (i < 2 ? 0 : Mth.PI)) * 0.95f * up;
                upper[i].xRot = s;
                lower[i].xRot = -Math.max(0, -s) * 1.1f;
            }
            neck.xRot += 0.22f * up;
            body.xRot = Mth.sin(g) * 0.10f * up;
        }
    }

    public void render(PoseStack pose, VertexConsumer vc, int light) {
        root.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
    }
}
