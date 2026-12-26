package com.ohm.client.render;

import com.ohm.OhmMod;
import com.ohm.entity.Rastejante;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Rastejante de Sílex: corpo baixo e largo, carapaça frontal de sílex, membrana dorsal rosada
 * entre as placas, cristais sensoriais violeta, seis patas articuladas e mandíbulas.
 * Cada golpe tem pose de antecipação própria, legível pela silhueta (doc 09/25).
 */
public class RastejanteModel extends HierarchicalModel<Rastejante> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OhmMod.id("rastejante_silex"), "main");
    private final ModelPart root, body, head, jawL, jawR, carapace, membrane, abdomen;
    private final ModelPart[] legs = new ModelPart[6];
    private final ModelPart[] shins = new ModelPart[6];

    public RastejanteModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        head = body.getChild("head");
        jawL = head.getChild("jaw_l");
        jawR = head.getChild("jaw_r");
        carapace = body.getChild("carapace");
        membrane = body.getChild("membrane");
        abdomen = body.getChild("abdomen");
        for (int i = 0; i < 6; i++) {
            legs[i] = root.getChild("leg" + i);
            shins[i] = legs[i].getChild("shin");
        }
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition body = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8, -4, -8, 16, 8, 16), PartPose.offset(0, 13, 0));
        body.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 24).addBox(-7, -3, 0, 14, 6, 14), PartPose.offsetAndRotation(0, 0, 7, -0.08f, 0, 0));
        body.addOrReplaceChild("carapace", CubeListBuilder.create().texOffs(0, 44).addBox(-9, -2, -1, 18, 4, 10, new CubeDeformation(0.1f)),
                PartPose.offsetAndRotation(0, -4, -9, 0.22f, 0, 0));
        PartDefinition mem = body.addOrReplaceChild("membrane", CubeListBuilder.create().texOffs(64, 0).addBox(-5, -1, 0, 10, 2, 12), PartPose.offset(0, -4.5f, 0));
        int[][] crystals = {{-6, -1, 1}, {3, -1, 3}, {-2, -1, 7}, {4, -1, 9}, {-4, 0, 11}};
        for (int i = 0; i < crystals.length; i++) {
            mem.addOrReplaceChild("crystal" + i, CubeListBuilder.create().texOffs(100, 26).addBox(-1, -5, -1, 2, 5, 2),
                    PartPose.offsetAndRotation(crystals[i][0], crystals[i][1], crystals[i][2], -0.25f + i * 0.1f, 0, (i % 2 == 0 ? -1 : 1) * 0.25f));
        }
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(64, 16).addBox(-6, -3, -6, 12, 6, 6), PartPose.offset(0, 1, -8));
        head.addOrReplaceChild("jaw_l", CubeListBuilder.create().texOffs(100, 16).addBox(-1, -1, -6, 2, 2, 6), PartPose.offsetAndRotation(4, 2, -5, 0, -0.2f, 0));
        head.addOrReplaceChild("jaw_r", CubeListBuilder.create().texOffs(100, 16).mirror().addBox(-1, -1, -6, 2, 2, 6), PartPose.offsetAndRotation(-4, 2, -5, 0, 0.2f, 0));
        float[] zs = {-6, 1, 8};
        for (int i = 0; i < 6; i++) {
            boolean left = i < 3;
            float z = zs[i % 3];
            PartDefinition leg = r.addOrReplaceChild("leg" + i,
                    left ? CubeListBuilder.create().texOffs(64, 30).addBox(0, -1, -1, 10, 2, 2)
                         : CubeListBuilder.create().texOffs(64, 30).mirror().addBox(-10, -1, -1, 10, 2, 2),
                    PartPose.offset(left ? 7 : -7, 14, z));
            leg.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(64, 36).addBox(-1, 0, -1, 2, 12, 2),
                    PartPose.offset(left ? 9.5f : -9.5f, 0, 0));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Rastejante e, float limb, float limbAmt, float age, float yawHead, float pitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float pt = age - e.tickCount;
        int st = e.state(), atk = e.attack();
        float sa = e.stateAge(pt);
        // Respiração e ociosidade.
        float breathe = Mth.sin(age * 0.08f) * 0.4f;
        body.y += breathe;
        membrane.y -= Math.abs(breathe) * 0.5f;
        head.yRot = yawHead * Mth.DEG_TO_RAD * 0.4f;
        // Passo: patas alternadas em tripé.
        float walk = limb * 0.9f;
        float amp = Math.min(1f, limbAmt * 1.6f);
        for (int i = 0; i < 6; i++) {
            boolean left = i < 3;
            float phase = (i % 2 == 0 ? 0 : Mth.PI) + (left ? 0 : Mth.PI);
            float swing = Mth.cos(walk + phase) * 0.45f * amp;
            float lift = Math.max(0, Mth.sin(walk + phase)) * 0.5f * amp;
            legs[i].yRot = swing * (left ? 1 : -1);
            legs[i].zRot = (left ? 1 : -1) * (0.35f - lift);
            shins[i].zRot = (left ? -1 : 1) * (0.35f - lift * 0.5f);
        }
        float k;
        switch (st) {
            case Rastejante.PREP -> {
                k = Mth.clamp(sa / Math.max(1, e.prepOf(atk)), 0, 1);
                anticipation(atk, k, age);
            }
            case Rastejante.ACTIVE -> strike(atk, Mth.clamp(sa / Math.max(1, e.activeOf(atk)), 0, 1), age);
            case Rastejante.RECOVER -> {
                k = 1 - Mth.clamp(sa / Math.max(1, e.recoverOf(atk)), 0, 1);
                strike(atk, 1, age);
                blend(k);
            }
            case Rastejante.STUNNED -> {
                // Bateu na parede: tomba de lado, placas abertas, membrana exposta.
                body.zRot = 0.32f + Mth.sin(age * 0.9f) * 0.03f;
                body.y += 2;
                carapace.xRot = -0.35f;
                membrane.y -= 1.6f;
                jawL.yRot = -0.7f;
                jawR.yRot = 0.7f;
                for (int i = 0; i < 6; i++) shins[i].zRot += Mth.sin(age * 1.7f + i) * 0.25f;
            }
            case Rastejante.EMERGE -> emerge(e, Mth.clamp(sa / Rastejante.EMERGE_TICKS, 0, 1), age);
            case Rastejante.BROKEN -> {
                body.y += 3.5f;
                head.xRot = 0.45f;
                carapace.xRot = -0.25f;
                membrane.y -= 1.2f;
                for (int i = 0; i < 6; i++) legs[i].zRot *= -0.3f;
            }
            default -> { }
        }
        if (e.deathTime == 0) cede(e, pt);
    }

    /** O golpe no Sílex: as seis patas dobram com o pé no lugar, as placas se abrem e batem de volta. No ar elas ficam penduradas. */
    private void cede(Rastejante e, float pt) {
        float[] j = Joints.of(e, pt);
        if (j == null) return;
        float press = j[Joints.PRESS], in = Math.max(0, press), roll = j[Joints.ROLL], back = j[Joints.LIMB_PITCH], side = j[Joints.LIMB_ROLL];
        body.yRot += j[Joints.TWIST] * 0.8f;
        body.xRot += j[Joints.PITCH] * 0.8f;
        body.zRot += roll;
        body.y += 2.2f * press;
        head.xRot += j[Joints.HEAD_PITCH] * 0.7f;
        head.yRot += j[Joints.HEAD_YAW] * 0.7f;
        jawL.yRot -= 0.35f * in;
        jawR.yRot += 0.35f * in;
        carapace.xRot -= 0.32f * in + Math.max(0, back) * 0.35f;
        carapace.zRot += side * 0.5f;
        membrane.zRot += side * 0.35f;
        abdomen.xRot += back * 0.5f;
        abdomen.yRot -= j[Joints.TWIST] * 0.5f;
        boolean aloft = !e.onGround();
        for (int i = 0; i < 6; i++) {
            float s = i < 3 ? 1 : -1, k = press + s * roll * 1.4f;
            if (aloft) {
                legs[i].zRot += s * 0.45f * Math.max(0, 0.4f + back) + side * 0.5f;
                shins[i].zRot -= s * 0.5f * Math.max(0, 0.4f + back);
                shins[i].xRot += back * 0.6f;
                continue;
            }
            legs[i].y += 2.2f * k;
            legs[i].zRot -= s * 0.23f * k;
            shins[i].zRot += s * 0.23f * k;
        }
    }

    /**
     * Saída de baixo da estrada em 3D (doc 008 §3, skill ohm-animacao-3d): cristais rompem a crosta, uma pata
     * dianteira tateia apoio enquanto a outra agarra a borda (contato fixo: a pata gira para baixo à medida que o
     * corpo sobe), o tórax torce, a carapaça empurra a pedra, a barriga arrasta e as traseiras empurram.
     * O lado que tateia e o ritmo alternam entre indivíduos.
     */
    private void emerge(Rastejante e, float k, float age) {
        int side = e.emergeSide();
        float rate = 0.55f + (e.getId() % 3) * 0.1f;
        int probe = side > 0 ? 0 : 3, grip = side > 0 ? 3 : 0, rearP = side > 0 ? 2 : 5, rearG = side > 0 ? 5 : 2;
        float a1 = Mth.clamp(k / 0.35f, 0, 1), a2 = Mth.clamp((k - 0.3f) / 0.4f, 0, 1), a3 = Mth.clamp((k - 0.65f) / 0.35f, 0, 1);
        float sp = probe < 3 ? 1 : -1, sg = grip < 3 ? 1 : -1;
        membrane.y -= 1.6f * (1 - a2);                       // cristais primeiro
        body.xRot = -0.5f * (1 - a3);                         // a frente sai antes
        head.xRot = 0.3f * (1 - a2);
        legs[probe].xRot = -0.9f * a1 * (1 - a3) + Mth.sin(age * rate) * 0.45f * (1 - a2);
        legs[probe].zRot = sp * (0.95f - 0.6f * a2);
        shins[probe].zRot = -sp * (0.2f + 0.3f * Mth.sin(age * rate + 1) * (1 - a2));
        legs[grip].xRot = -0.35f * (1 - k);
        legs[grip].zRot = sg * (1.2f - 0.8f * k);             // gancho preso na borda
        shins[grip].zRot = -sg * (1.05f - 0.65f * k);
        body.yRot = side * 0.38f * Mth.sin(a2 * Mth.PI);      // tórax torce
        carapace.zRot = side * 0.42f * Mth.sin(a2 * Mth.PI);  // a carapaça empurra a pedra
        abdomen.xRot += 0.35f * a2 * (1 - a3);                // a barriga arrasta a terra
        legs[rearP].xRot = 0.85f * Mth.sin(a3 * Mth.PI);      // as traseiras empurram, uma depois da outra
        legs[rearG].xRot = 0.85f * Mth.sin(Mth.clamp(a3 * 1.4f - 0.4f, 0, 1) * Mth.PI);
        legs[1].zRot *= 0.4f + 0.6f * a2;                     // as do meio vêm dobradas
        legs[4].zRot *= 0.4f + 0.6f * a2;
    }

    private void anticipation(int atk, float k, float age) {
        switch (atk) {
            case Rastejante.BITE -> {
                // Ergue a cabeça e abre as mandíbulas (dois estalos).
                head.xRot = -0.5f * k;
                head.z += 1.5f * k;
                float open = 0.2f + 0.9f * k + (k > 0.4f && k < 0.6f ? -0.4f : 0);
                jawL.yRot = -open;
                jawR.yRot = open;
                float gather = Mth.clamp((k - 0.72f) / 0.28f, 0, 1); // 0.8.0: contração curta: recolhe a cabeça e trava antes do bote
                head.z += 2.2f * gather * (2 - gather);
                head.xRot += 0.2f * gather;
            }
            case Rastejante.CHARGE -> {
                // Abaixa o corpo, patas abertas, tremor crescente.
                body.y += 3 * k;
                head.y += 1.5f * k;
                carapace.xRot = 0.22f + 0.25f * k;
                float tremble = Mth.sin(age * 3.1f) * 0.4f * k;
                body.x += tremble;
                for (int i = 0; i < 6; i++) legs[i].zRot *= 1 - 0.7f * k;
            }
            case Rastejante.FRACTURE -> {
                // Ergue a frente e os membros dianteiros, expondo o ventre.
                body.xRot = -0.55f * k;
                body.y -= 2 * k;
                legs[0].zRot = 1.1f * k + 0.2f;
                legs[3].zRot = -1.1f * k - 0.2f;
                shins[0].zRot = -1.3f * k;
                shins[3].zRot = 1.3f * k;
                jawL.yRot = -0.6f * k;
                jawR.yRot = 0.6f * k;
            }
            default -> { }
        }
    }

    private void strike(int atk, float k, float age) {
        switch (atk) {
            case Rastejante.BITE -> {
                head.xRot = 0.15f;
                head.z -= 3.5f;
                jawL.yRot = 0.15f;
                jawR.yRot = -0.15f;
            }
            case Rastejante.CHARGE -> {
                body.y += 2.5f;
                body.xRot = 0.12f;
                head.y += 1;
                carapace.xRot = 0.5f;
                for (int i = 0; i < 6; i++) legs[i].yRot = Mth.cos(age * 2.2f + i * 1.6f) * 0.7f;
            }
            case Rastejante.FRACTURE -> {
                body.xRot = 0.18f;
                body.y += 1.5f;
                legs[0].zRot = -0.1f;
                legs[3].zRot = 0.1f;
            }
            default -> { }
        }
    }

    /** Volta suave da pose do golpe para a neutra durante a recuperação. */
    private void blend(float k) {
        for (ModelPart p : new ModelPart[] {body, head, jawL, jawR, carapace, membrane}) {
            var init = p.getInitialPose();
            p.x = Mth.lerp(k, init.x, p.x);
            p.y = Mth.lerp(k, init.y, p.y);
            p.z = Mth.lerp(k, init.z, p.z);
            p.xRot = Mth.lerp(k, init.xRot, p.xRot);
            p.yRot = Mth.lerp(k, init.yRot, p.yRot);
            p.zRot = Mth.lerp(k, init.zRot, p.zRot);
        }
    }
}
