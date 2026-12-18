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
                k = Mth.clamp(sa / Math.max(1, Rastejante.prepTicks(atk)), 0, 1);
                anticipation(atk, k, age);
            }
            case Rastejante.ACTIVE -> strike(atk, Mth.clamp(sa / Math.max(1, Rastejante.activeTicks(atk)), 0, 1), age);
            case Rastejante.RECOVER -> {
                k = 1 - Mth.clamp(sa / Math.max(1, Rastejante.recoverTicks(atk)), 0, 1);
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
            case Rastejante.BROKEN -> {
                body.y += 3.5f;
                head.xRot = 0.45f;
                carapace.xRot = -0.25f;
                membrane.y -= 1.2f;
                for (int i = 0; i < 6; i++) legs[i].zRot *= -0.3f;
            }
            default -> { }
        }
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
