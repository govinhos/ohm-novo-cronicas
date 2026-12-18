package com.ohm.client.render;

import com.ohm.OhmMod;
import com.ohm.entity.Devorador;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Devorador de Ecos (doc 03/25): organismo alterado de seis membros, placas minerais nas
 * costas, pescoço longo com órgão regenerativo exposto (pulsa) e mandíbula pesada.
 */
public class DevoradorModel extends HierarchicalModel<Devorador> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OhmMod.id("devorador_ecos"), "main");
    private final ModelPart root, body, neck, head, jaw, organ;
    private final ModelPart[] legs = new ModelPart[6], shins = new ModelPart[6];

    public DevoradorModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        neck = body.getChild("neck");
        organ = neck.getChild("organ");
        head = neck.getChild("head");
        jaw = head.getChild("jaw");
        for (int i = 0; i < 6; i++) {
            legs[i] = root.getChild("leg" + i);
            shins[i] = legs[i].getChild("shin");
        }
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition body = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-14, -10, -18, 28, 20, 36), PartPose.offset(0, -12, 2));
        float[] pz = {-12, 0, 12};
        for (int i = 0; i < 3; i++) {
            PartDefinition plate = body.addOrReplaceChild("plate" + i, CubeListBuilder.create().texOffs(0, 56).addBox(-12, -4, -5, 24, 4, 10),
                    PartPose.offsetAndRotation(0, -10, pz[i], -0.18f, 0, 0));
            plate.addOrReplaceChild("spike_l", CubeListBuilder.create().texOffs(68, 56).addBox(-1, -6, -1, 2, 6, 2), PartPose.offsetAndRotation(-7, -4, 0, 0, 0, -0.3f));
            plate.addOrReplaceChild("spike_r", CubeListBuilder.create().texOffs(68, 56).addBox(-1, -6, -1, 2, 6, 2), PartPose.offsetAndRotation(7, -4, 0, 0, 0, 0.3f));
            plate.addOrReplaceChild("spike_c", CubeListBuilder.create().texOffs(68, 56).addBox(-1, -8, -1, 2, 8, 2), PartPose.offsetAndRotation(0, -4, 1, -0.2f, 0, 0));
        }
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(128, 0).addBox(-5, -5, -16, 10, 10, 16), PartPose.offsetAndRotation(0, -4, -16, 0.35f, 0, 0));
        neck.addOrReplaceChild("organ", CubeListBuilder.create().texOffs(128, 26).addBox(-3, -2, -12, 6, 4, 8), PartPose.offset(0, 5, -1));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(180, 0).addBox(-8, -6, -12, 16, 12, 12), PartPose.offsetAndRotation(0, 0, -15, -0.25f, 0, 0));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(180, 24).addBox(-7, 0, -11, 14, 4, 11), PartPose.offset(0, 5, -1));
        float[] lz = {-12, 0, 12};
        for (int i = 0; i < 6; i++) {
            boolean left = i < 3;
            PartDefinition leg = r.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(0, 72).addBox(-3, -2, -3, 6, 14, 6),
                    PartPose.offsetAndRotation(left ? 13 : -13, -6, lz[i % 3] + 2, 0, 0, left ? -0.45f : 0.45f));
            leg.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(24, 72).addBox(-2.5f, 0, -2.5f, 5, 15, 5),
                    PartPose.offsetAndRotation(0, 11, 0, 0, 0, left ? 0.55f : -0.55f));
        }
        return LayerDefinition.create(mesh, 256, 128);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Devorador e, float limb, float limbAmt, float ageInTicks, float yawHead, float pitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float a = e.age() + (ageInTicks - e.tickCount);
        float breathe = Mth.sin(ageInTicks * 0.06f);
        body.y += breathe * 0.8f;
        neck.xRot += breathe * 0.04f;
        organ.y += Math.max(0, Mth.sin(ageInTicks * 0.2f)) * 0.6f;
        if (a < Devorador.EMERGE) {
            // Escavando para fora: patas dianteiras agarram a borda.
            float k = a / Devorador.EMERGE;
            neck.xRot = -0.3f + 0.6f * k;
            legs[0].xRot = legs[3].xRot = -1.0f + Mth.sin(a * 0.4f) * 0.3f;
            jaw.xRot = 0.3f;
        }
        float roar = bell(a, Devorador.ROAR_AT - 10, Devorador.ROAR_AT + 50);
        neck.xRot -= 0.75f * roar;
        head.xRot -= 0.4f * roar;
        jaw.xRot += 0.9f * roar + Mth.sin(ageInTicks * 1.3f) * 0.05f * roar;
        float pulse = bell(a, Devorador.PULSE_AT - 25, Devorador.PULSE_AT + 15);
        body.y += 3 * pulse;
        for (ModelPart l : legs) l.zRot *= 1 + 0.4f * pulse;
        if (a > Devorador.PULSE_AT + 15) {
            head.yRot = Mth.sin(ageInTicks * 0.03f) * 0.25f;
            jaw.xRot += 0.15f + Mth.sin(ageInTicks * 0.1f) * 0.1f;
        }
    }

    private static float bell(float t, float a, float b) {
        if (t < a || t > b) return 0;
        float k = (t - a) / (b - a);
        return Mth.sin(k * Mth.PI);
    }
}
