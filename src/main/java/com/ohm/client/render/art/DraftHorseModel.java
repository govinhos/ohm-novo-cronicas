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
 * Cavalo de tração da Companhia (0.6.0): tronco largo, peito fundo, garupa redonda, pescoço arqueado
 * com crina, cabeça com focinho, orelhas, mancha branca e antolhos; pernas em dois segmentos com
 * calçadeiras de pelo sobre os cascos; coalheira acolchoada com hames de latão, selote e retranca.
 *
 * Andadura em quatro tempos (posterior esquerda, anterior esquerda, posterior direita, anterior direita),
 * com o aceno de cabeça no ritmo dos passos. Coordenadas em px, y para cima, frente em -z.
 */
public final class DraftHorseModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OhmMod.id("cavalo_tracao"), "main"),
            /** 0.9.0: mesma ossatura sem os arreios de tração, com sela e três mantas (Bruma). */
            RIDING = new ModelLayerLocation(OhmMod.id("cavalo_sela"), "main");
    /** Onde as rédeas e os tirantes se prendem (px, espaço do cavalo, pose neutra). */
    public static final Vec3 BIT = new Vec3(0, 29.5, -33.5), TERRET = new Vec3(0, 35, -12.5), TRACE = new Vec3(6.6, 23, -13);

    private final ModelPart root, body, neck, head, tail, ears;
    private final ModelPart[] upper = new ModelPart[4], lower = new ModelPart[4];

    public DraftHorseModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        neck = body.getChild("neck");
        head = neck.getChild("head");
        ears = head.getChild("ears");
        tail = body.getChild("tail");
        for (int i = 0; i < 4; i++) {
            upper[i] = root.getChild("leg" + i);
            lower[i] = upper[i].getChild("lower");
        }
    }

    public static LayerDefinition create() { return build(false); }

    public static LayerDefinition createRiding() { return build(true); }

    private static final int[][] CLOTHS = {Mat.BLANKET, Mat.CLOAK_TEAL, Mat.WINE};

    /** Mostra só a manta escolhida (0..2). */
    public void cloth(int n) {
        for (int i = 0; i < CLOTHS.length; i++) body.getChild("manta" + i).visible = i == n;
    }

    private static LayerDefinition build(boolean riding) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        Mat m = new Mat("h");
        PartDefinition b = Mat.group(r, "body", 0, 0, 0, 0, 0, 0);
        m.box(b, Mat.COAT_HORSE, -6, 17, -13, 12, 12, 26);          // tronco
        m.box(b, Mat.COAT_HORSE, -5.5f, 16, -16.5f, 11, 11.5f, 4);  // peito
        m.box(b, Mat.COAT_HORSE, -6.5f, 19, 8, 13, 10.5f, 8);       // garupa
        m.box(b, Mat.COAT_HORSE, -5, 15.6f, -10, 10, 2, 20);        // barriga
        m.box(b, Mat.COAT_HORSE, -4.5f, 28.6f, -14, 9, 1.6f, 8);    // cernelha
        if (riding) {
            for (int i = 0; i < CLOTHS.length; i++) {
                PartDefinition c = Mat.group(b, "manta" + i, 0, 0, 0, 0, 0, 0);
                m.box(c, CLOTHS[i], -6.7f, 29.1f, -7, 13.4f, 0.8f, 14);
                m.box(c, CLOTHS[i], -6.8f, 20.5f, -6.5f, 0.6f, 9, 13);
                m.box(c, CLOTHS[i], 6.2f, 20.5f, -6.5f, 0.6f, 9, 13);
            }
            m.box(b, Mat.LEATHER, -4.4f, 29.8f, -4.5f, 8.8f, 1.6f, 9);   // assento
            m.box(b, Mat.LEATHER, -2.2f, 31, -5.6f, 4.4f, 2.4f, 1.6f);    // arção
            m.box(b, Mat.LEATHER, -3.8f, 31, 3.4f, 7.6f, 2, 1.8f);        // patilha
            m.box(b, Mat.HARNESS, -7.2f, 15.8f, -2, 14.4f, 0.6f, 3);      // cilha
            for (int s = -1; s <= 1; s += 2) {
                m.box(b, Mat.HARNESS, s < 0 ? -7.4f : 6.9f, 16, -2, 0.5f, 13, 2);
                m.box(b, Mat.LEATHER, s < 0 ? -7.8f : 7.2f, 18, -3.4f, 0.6f, 9, 5);
                m.box(b, Mat.BRASS_DARK, s < 0 ? -8.6f : 7, 15.4f, -2.2f, 1.6f, 0.6f, 3);
                m.box(b, Mat.LEATHER, s < 0 ? -9 : 6, 22, 7, 3, 5, 6);      // alforjes
            }
        } else {
            // Arreios: selote, cilha, retranca na garupa e manta carmesim da Companhia.
            m.box(b, Mat.HARNESS, -6.6f, 28.8f, -4, 13.2f, 1.4f, 7);
            m.box(b, Mat.BRASS, -1.2f, 30.1f, -1.5f, 2.4f, 1.4f, 2);
            m.box(b, Mat.HARNESS, -6.4f, 16.2f, -2, 0.6f, 13, 3);
            m.box(b, Mat.HARNESS, 5.8f, 16.2f, -2, 0.6f, 13, 3);
            m.box(b, Mat.HARNESS, -6.4f, 15.8f, -2, 12.8f, 0.6f, 3);
            m.box(b, Mat.HARNESS, -6.9f, 21, 15.4f, 13.8f, 1.4f, 1);
            m.box(b, Mat.HARNESS, -6.9f, 21, 6, 0.6f, 1.4f, 10);
            m.box(b, Mat.HARNESS, 6.3f, 21, 6, 0.6f, 1.4f, 10);
            m.box(b, Mat.RED, -6.4f, 26, -3.6f, 0.5f, 4, 6.2f);
            m.box(b, Mat.RED, 5.9f, 26, -3.6f, 0.5f, 4, 6.2f);
        }

        // Pescoço arqueado, crina e coalheira.
        PartDefinition neck = Mat.named(b, "neck", Mat.COAT_HORSE, 0, 25, -14, -0.62f, 0, 0, -3.5f, -3, -4.5f, 7, 15, 8);
        m.box(neck, Mat.MANE, -1.1f, -1, 3.3f, 2.2f, 16, 2.6f);
        m.rot(neck, Mat.MANE, 0, 12, 3, 0.3f, 0, 0, -1, 0, 0, 2, 4, 3);
        if (!riding) {
            m.box(neck, Mat.HARNESS, -4.6f, -1.5f, -5.6f, 1.6f, 9, 10);          // coalheira
            m.box(neck, Mat.HARNESS, 3, -1.5f, -5.6f, 1.6f, 9, 10);
            m.box(neck, Mat.HARNESS, -4.6f, 6.8f, -5.6f, 9.2f, 2, 10);
            m.box(neck, Mat.HARNESS, -4.6f, -2.5f, -6, 9.2f, 2, 3);
            m.box(neck, Mat.BRASS, -5.2f, -1, -2.5f, 0.8f, 11, 1.2f);            // hames
            m.box(neck, Mat.BRASS, 4.4f, -1, -2.5f, 0.8f, 11, 1.2f);
            m.box(neck, Mat.BRASS, -5.4f, 9.6f, -2.8f, 1.2f, 2.2f, 1.6f);
            m.box(neck, Mat.BRASS, 4.2f, 9.6f, -2.8f, 1.2f, 2.2f, 1.6f);
            m.box(neck, Mat.BRASS_DARK, -1, 9, -1, 2, 1.6f, 2);                  // passador das rédeas
        }

        // Cabeça: crânio, focinho, mancha branca, olhos, orelhas, topete, cabeçada e antolhos.
        PartDefinition head = Mat.named(neck, "head", Mat.COAT_HORSE, 0, 11.5f, -1, -0.25f, 0, 0, -3, -3.5f, -12, 6, 6.5f, 12);
        m.box(head, Mat.MUZZLE, -2.6f, -4, -16, 5.2f, 5.5f, 4.4f);
        m.box(head, Mat.BLAZE, -1, 3, -15.6f, 2, 0.3f, 12);
        m.box(head, Mat.BLAZE, -1.2f, -3.4f, -16.25f, 2.4f, 5, 0.3f);
        m.box(head, Mat.EYE, -3.15f, 0.4f, -7, 0.3f, 1.6f, 1.6f);
        m.box(head, Mat.EYE, 2.85f, 0.4f, -7, 0.3f, 1.6f, 1.6f);
        m.box(head, Mat.MANE, -1.5f, 2.6f, -3.5f, 3, 1.2f, 4);
        PartDefinition ears = Mat.group(head, "ears", 0, 3, -1.5f, 0, 0, 0);
        m.rot(ears, Mat.COAT_HORSE, -1.8f, 0, 0, 0.15f, 0, -0.2f, -0.7f, 0, -0.6f, 1.4f, 3.4f, 1.2f);
        m.rot(ears, Mat.COAT_HORSE, 1.8f, 0, 0, 0.15f, 0, 0.2f, -0.7f, 0, -0.6f, 1.4f, 3.4f, 1.2f);
        m.box(head, Mat.HARNESS, -3.3f, -3.6f, -4, 6.6f, 0.6f, 1);           // cabeçada
        m.box(head, Mat.HARNESS, -3.3f, 2.6f, -9, 6.6f, 0.6f, 1);            // testeira
        m.box(head, Mat.HARNESS, -2.9f, -2, -14, 5.8f, 0.6f, 1);             // focinheira
        if (!riding) {
            m.box(head, Mat.HARNESS, -3.6f, -0.8f, -9.5f, 0.5f, 3.4f, 4);        // antolhos
            m.box(head, Mat.HARNESS, 3.1f, -0.8f, -9.5f, 0.5f, 3.4f, 4);
        }
        m.box(head, Mat.BRASS, -3.4f, -3.8f, -14.6f, 0.8f, 1.2f, 1.2f);      // argolas do freio
        m.box(head, Mat.BRASS, 2.6f, -3.8f, -14.6f, 0.8f, 1.2f, 1.2f);

        // Cauda: sabugo e crina longa.
        PartDefinition tail = Mat.named(b, "tail", Mat.COAT_HORSE, 0, 27.5f, 15.6f, 0.45f, 0, 0, -1.5f, -4.5f, 0, 3, 5, 3);
        m.rot(tail, Mat.MANE, 0, -3.5f, 1.2f, 0.12f, 0, 0, -2, -14, -1.4f, 4, 14, 3);

        // Pernas: braço/coxa, canela, calçadeira e casco.
        float[][] legs = {{-3.6f, -10}, {3.6f, -10}, {-3.6f, 10.5f}, {3.6f, 10.5f}};
        for (int i = 0; i < 4; i++) {
            boolean hind = i >= 2;
            PartDefinition up = Mat.named(r, "leg" + i, Mat.COAT_HORSE, legs[i][0], 20, legs[i][1], 0, 0, 0,
                    -2.3f, -10, -2.4f, 4.6f, 11, hind ? 5.6f : 4.8f);
            PartDefinition lo = Mat.named(up, "lower", Mat.COAT_HORSE, 0, -9, hind ? 0.6f : 0, 0, 0, 0, -1.6f, -8, -1.6f, 3.2f, 8.2f, 3.2f);
            m.box(lo, Mat.FEATHER, -2.2f, -10.4f, -2.2f, 4.4f, 3.4f, 4.4f);
            m.box(lo, Mat.HOOF, -2, -11, -2.3f, 4, 1.4f, 4.3f);
        }
        return LayerDefinition.create(mesh, 512, 512);
    }

    /**
     * @param t     tempo (ticks)
     * @param step  ciclo da andadura (0..1 por passada completa), da distância percorrida
     * @param walk  0 parado, 1 andando
     * @param alarm 0 calmo .. 1 em pânico (cabeça alta, orelhas para trás, empinando)
     */
    public void animate(float t, float step, float walk, float alarm) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float w = step * Mth.TWO_PI;
        // Ordem dos cascos na andadura: posterior esq. (2), anterior esq. (0), posterior dir. (3), anterior dir. (1).
        float[] ph = {0.25f, 0.75f, 0f, 0.5f};
        for (int i = 0; i < 4; i++) {
            float a = w + ph[i] * Mth.TWO_PI;
            float swing = Mth.sin(a) * 0.42f * walk;
            float lift = Math.max(0, Mth.cos(a)) * walk;
            upper[i].xRot = swing;
            lower[i].xRot = -(i < 2 ? 1.0f : 0.7f) * lift * lift;
        }
        body.y += Math.abs(Mth.sin(w * 2)) * 0.45f * walk;
        body.xRot += Mth.sin(w * 2) * 0.012f * walk;
        neck.xRot += Mth.sin(w * 2 + 0.6f) * 0.07f * walk + Mth.sin(t * 0.04f) * 0.03f;
        head.xRot += Mth.sin(w * 2 + 1.0f) * 0.05f * walk;
        head.yRot = Mth.sin(t * 0.023f) * 0.08f * (1 - alarm);
        tail.xRot += Mth.sin(t * 0.11f) * 0.08f + walk * 0.1f;
        tail.zRot = Mth.sin(t * 0.07f) * 0.14f;
        ears.xRot = Mth.sin(t * 0.05f) * 0.15f;
        if (alarm > 0) {
            // Cabeça erguida, orelhas para trás, passo nervoso; no pico, empina.
            neck.xRot += 0.4f * alarm;
            head.xRot += 0.35f * alarm;
            ears.xRot += 0.6f * alarm;
            float rear = Mth.clamp((alarm - 0.6f) / 0.4f, 0, 1);
            upper[0].xRot = Mth.lerp(rear, upper[0].xRot, -1.1f + Mth.sin(t * 1.3f) * 0.35f);
            upper[1].xRot = Mth.lerp(rear, upper[1].xRot, -0.9f + Mth.cos(t * 1.3f) * 0.35f);
            lower[0].xRot = lower[1].xRot = -1.2f * rear;
            tail.xRot += 0.5f * alarm;
        }
    }

    public void render(PoseStack pose, VertexConsumer vc, int light) {
        root.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
    }

    /** Ponto do freio na pose atual (px, espaço do cavalo): acompanha o aceno da cabeça. */
    public Vec3 bit(float side) {
        // Argola do freio no espaço da cabeça → gira pela cabeça → soma o pivô da cabeça → gira pelo pescoço.
        double[] q = rotX(-3.2, -14, 0, head.xRot);
        q = rotX(q[0] + 11.5, q[1] - 1, 0, neck.xRot);
        return new Vec3(side * 3.1, 25 + body.y + q[0], -14 + q[1]);
    }

    /** Ponto do passador sobre a coalheira (px, espaço do cavalo). */
    public Vec3 terret() {
        double[] q = rotX(10, -1, 0, neck.xRot);
        return new Vec3(0, 25 + body.y + q[0], -14 + q[1]);
    }

    /** Gira (y, z) em torno de x; devolve {y, z}. O terceiro argumento é ignorado (legibilidade). */
    private static double[] rotX(double y, double z, double unused, float a) {
        return new double[] {y * Mth.cos(a) - z * Mth.sin(a), y * Mth.sin(a) + z * Mth.cos(a)};
    }
}
