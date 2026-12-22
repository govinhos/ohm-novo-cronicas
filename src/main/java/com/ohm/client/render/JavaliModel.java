package com.ohm.client.render;

import com.ohm.OhmMod;
import com.ohm.client.render.art.Mat;
import com.ohm.entity.Javali;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Javali do Sulco (0.9.1): cunha de peito largo, crista eriçada, presas claras contra a cabeça escura e barro seco até
 * o joelho. y para cima, frente em -z (mesmo padrão do cavalo). Materiais em tools/gen_javali.py.
 */
public final class JavaliModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OhmMod.id("javali_sulco"), "main");
    private static final int[] FUR = {0, 0, 128, 64}, DARK = {128, 0, 128, 64}, CREST = {0, 64, 64, 32}, PALE = {64, 64, 64, 32},
            MUD = {128, 64, 64, 32}, TUSK = {192, 64, 32, 16}, SNOUT = {224, 64, 32, 16}, EYE = {192, 80, 16, 16};

    private final ModelPart root, body, neck, ears, crest, tail;
    private final ModelPart[] thigh = new ModelPart[4], shin = new ModelPart[4];

    public JavaliModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        neck = body.getChild("neck");
        ears = neck.getChild("ears");
        crest = body.getChild("crest");
        tail = body.getChild("tail");
        for (int i = 0; i < 4; i++) {
            thigh[i] = root.getChild("leg" + i);
            shin[i] = thigh[i].getChild("shin");
        }
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        Mat m = new Mat("j");
        PartDefinition b = Mat.group(r, "body", 0, 0, 0, 0, 0, 0);
        m.box(b, FUR, -5.5f, 8.5f, 2, 11, 10.5f, 12);            // bacia, mais baixa
        m.box(b, FUR, -7, 8, -9, 14, 13, 13);                    // peito, mais alto e largo
        m.box(b, DARK, -6, 19, -8, 12, 3, 11);                   // cernelha
        m.box(b, PALE, -4, 7.4f, -7, 8, 1.2f, 18);               // ventre
        PartDefinition c = Mat.group(b, "crest", 0, 21.5f, -6, 0, 0, 0);
        for (int i = 0; i < 6; i++) m.rot(c, CREST, 0, 0.3f - i * 0.55f, -2 + i * 3.4f, -0.35f - i * 0.05f, 0, 0, -1.2f, 0, -0.8f, 2.4f, 4.6f - i * 0.45f, 2.8f);
        PartDefinition t = Mat.group(b, "tail", 0, 17, 14, 0.3f, 0, 0);
        m.box(t, DARK, -0.6f, -7, -0.4f, 1.2f, 7, 1.2f);
        m.box(t, CREST, -1, -9, -0.8f, 2, 2.6f, 2);
        PartDefinition n = Mat.group(b, "neck", 0, 15.5f, -8.5f, 0, 0, 0);
        m.box(n, DARK, -5.5f, -5.5f, -5, 11, 11, 7);             // pescoço
        m.box(n, DARK, -4.6f, -5, -11, 9.2f, 9, 6.5f);           // crânio
        m.rot(n, FUR, 0, 2.2f, -10.4f, -0.16f, 0, 0, -2.9f, -6.6f, -6, 5.8f, 5.6f, 7); // focinho
        m.box(n, SNOUT, -2.8f, -5.6f, -17, 5.6f, 4.6f, 1.2f);
        m.box(n, MUD, -3.1f, -5.4f, -15.4f, 6.2f, 1.6f, 3);
        for (int s = -1; s <= 1; s += 2) {
            m.box(n, EYE, s < 0 ? -4.8f : 4.4f, 0.9f, -9.4f, 0.4f, 1.3f, 1.3f);
            m.rot(n, TUSK, s * 2.9f, -4.4f, -14.2f, -0.25f, 0, -s * 0.55f, -0.7f, 0, -0.7f, 1.4f, 3.4f, 1.4f); // presa em dois lances
            m.rot(n, TUSK, s * 4.5f, -1.8f, -14.8f, -0.55f, 0, -s * 0.1f, -0.5f, 0, -0.5f, 1, 2.8f, 1);
        }
        PartDefinition e = Mat.group(n, "ears", 0, 4, -7, 0, 0, 0);
        m.rot(e, DARK, -3.4f, 0, 0, -0.2f, 0, 0.45f, -1.3f, 0, -0.4f, 2.6f, 3.6f, 0.9f);
        m.rot(e, DARK, 3.4f, 0, 0, -0.2f, 0, -0.45f, -1.3f, 0, -0.4f, 2.6f, 3.6f, 0.9f);
        float[][] legs = {{-4.4f, -5}, {4.4f, -5}, {-3.8f, 10}, {3.8f, 10}};
        for (int i = 0; i < 4; i++) {
            boolean hind = i > 1;
            PartDefinition up = Mat.named(r, "leg" + i, FUR, legs[i][0], 10.5f, legs[i][1], 0, 0, 0, -2, -6, -2.2f, 4, 8, hind ? 5.4f : 4.4f);
            PartDefinition lo = Mat.named(up, "shin", MUD, 0, -5.4f, hind ? 0.9f : 0, 0, 0, 0, -1.4f, -4.6f, -1.4f, 2.8f, 5.2f, 2.8f);
            m.box(lo, DARK, -1.6f, -5.1f, -2, 3.2f, 1.4f, 3.2f);
        }
        return LayerDefinition.create(mesh, 256, 128);
    }

    private static float ease(float a, float from, float to) {
        float k = Mth.clamp((a - from) / (to - from), 0, 1);
        return k * k * (3 - 2 * k);
    }

    public void animate(Javali j, float pt) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float t = j.tickCount + pt, age = j.stateAge(pt), speed = Math.min(1, j.walkAnimation.speed(pt)), step = j.walkAnimation.position(pt);
        int s = j.state(), a = j.attack();
        body.yScale = 1 + Mth.sin(t * 0.09f) * 0.012f;
        tail.zRot = Mth.sin(t * 0.18f) * 0.3f;
        ears.xRot = Mth.sin(t * 0.11f) * 0.12f;
        boolean run = s == Javali.ACTIVE && a == Javali.PLOUGH;
        float gait = run ? t * 1.15f : step * 0.75f, swing = run ? 1.1f : 0.75f * speed;
        for (int i = 0; i < 4; i++) { // trote em diagonais; na corrida, dianteiras e traseiras juntas
            float phase = run ? (i < 2 ? 0 : Mth.PI * 0.8f) + (i & 1) * 0.35f : i == 0 || i == 3 ? 0 : Mth.PI;
            float k = Mth.sin(gait + phase) * swing;
            thigh[i].xRot = k;
            shin[i].xRot = -Math.max(0, -k) * 0.9f;
        }
        if (s == Javali.IDLE) neck.xRot = -0.45f + Mth.sin(t * 0.12f) * 0.1f; // fareja o chão
        if (run) { neck.xRot = -0.62f; body.xRot = Mth.sin(gait) * 0.07f; crest.xRot = -0.25f; }
        if (s == Javali.PREP && a == Javali.PLOUGH) {
            // Duas raspadas (0–7 e 8–15), a cabeça desce (16–17) e o corpo se junta atrás até partir (26).
            int leg = age < 8 ? 0 : 1;
            float scrape = age < 16 ? Mth.sin((age % 8) / 8f * Mth.TWO_PI) : 0, low = ease(age, 14.5f, 18);
            thigh[leg].xRot = scrape * 0.95f;
            shin[leg].xRot = -Math.abs(scrape) * 0.5f;
            neck.xRot = Mth.lerp(low, 0.16f + scrape * 0.1f, -0.72f);
            neck.yRot = age < 16 ? scrape * 0.12f : 0;
            float coil = ease(age, 18, 25);
            body.xRot = -0.09f * coil;
            body.z = 2.2f * coil;
            crest.xRot = 0.35f * ease(age, 0, 6);
            if (age > 18) neck.zRot = Mth.sin(t * 2.4f) * 0.025f; // tensão com a direção já travada
        }
        if (a == Javali.BUTT) {
            if (s == Javali.PREP) { float k = ease(age, 2, 13); neck.xRot = -0.55f * k; neck.zRot = 0.3f * k; body.z = 1.8f * k; }
            if (s == Javali.ACTIVE) { float k = ease(age, 0, 3); neck.xRot = Mth.lerp(k, -0.55f, 0.62f); neck.zRot = Mth.lerp(k, 0.3f, -0.25f); body.z = -2.5f * k; }
            if (s == Javali.RECOVER) neck.xRot = 0.62f * (1 - ease(age, 2, 14));
        }
        if (s == Javali.RECOVER && a == Javali.PLOUGH) { neck.xRot = -0.35f; body.xRot = -0.05f; }
        if (s == Javali.STUNNED) { // sentado, cabeça balançando, flanco aberto
            body.xRot = 0.24f;
            body.y = -2;
            neck.xRot = -0.3f;
            neck.zRot = Mth.sin(t * 0.7f) * 0.3f;
            thigh[2].xRot = thigh[3].xRot = 1.0f;
        }
        if (s == Javali.BROKEN) { // cai de joelhos
            body.xRot = -0.2f;
            body.y = -2.5f;
            neck.xRot = -0.55f;
            thigh[0].xRot = thigh[1].xRot = 0.9f;
            shin[0].xRot = shin[1].xRot = -1.9f;
        }
    }

    public ModelPart root() { return root; }
}
