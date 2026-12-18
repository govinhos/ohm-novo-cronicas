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

    private final ModelPart jawR;
    private final ModelPart[] throat = new ModelPart[3];
    private final ModelPart[] plates = new ModelPart[3];

    public DevoradorModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        neck = body.getChild("neck");
        organ = neck.getChild("organ");
        for (int i = 0; i < 3; i++) throat[i] = neck.getChild("throat" + i);
        for (int i = 0; i < 3; i++) plates[i] = body.getChild("plate" + i);
        head = neck.getChild("head");
        jaw = head.getChild("jaw");
        jawR = head.getChild("jaw_r");
        for (int i = 0; i < 6; i++) {
            legs[i] = root.getChild("leg" + i);
            shins[i] = legs[i].getChild("shin");
        }
    }

    /**
     * Ficha DEVORADOR-002: frente larga e baixa, dorso mais alto atrás dos ombros, abdômen curto;
     * garganta com três placas sobre a membrana; cabeça em cunha com maxilar bipartido e discos
     * sensoriais; antebraços pesados com dois ganchos de sílex (o esquerdo mais curto) e lâmina interna.
     */
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        // Peito (frente larga e baixa) como raiz do corpo; dorso e abdômen presos a ele.
        PartDefinition body = r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-15, -8, -20, 30, 16, 18), PartPose.offset(0, -11, 2));
        body.addOrReplaceChild("hump", CubeListBuilder.create().texOffs(0, 34).addBox(-12, -14, 0, 24, 14, 16), PartPose.offsetAndRotation(0, 2, -4, -0.08f, 0, 0));
        body.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(96, 0).addBox(-9, -6, 0, 18, 12, 12), PartPose.offsetAndRotation(0, 1, 11, 0.25f, 0, 0));
        float[] pz = {-14, -3, 8};
        float[] py = {-8, -13, -12};
        for (int i = 0; i < 3; i++) {
            PartDefinition plate = body.addOrReplaceChild("plate" + i, CubeListBuilder.create().texOffs(80, 34).addBox(-11, -4, -5, 22, 4, 10),
                    PartPose.offsetAndRotation(0, py[i], pz[i], -0.22f + 0.1f * i, 0, 0));
            plate.addOrReplaceChild("spike_l", CubeListBuilder.create().texOffs(144, 34).addBox(-1, -6, -1, 2, 6, 2), PartPose.offsetAndRotation(-6, -4, 0, 0, 0, -0.35f));
            plate.addOrReplaceChild("spike_r", CubeListBuilder.create().texOffs(144, 34).addBox(-1, -6, -1, 2, 6, 2), PartPose.offsetAndRotation(6, -4, 0, 0, 0, 0.3f));
        }
        // Pescoço arqueado; a garganta embaixo tem três placas que se afastam sobre a membrana.
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(156, 0).addBox(-5, -5, -14, 10, 10, 14), PartPose.offsetAndRotation(0, -2, -19, 0.3f, 0, 0));
        neck.addOrReplaceChild("organ", CubeListBuilder.create().texOffs(168, 44).addBox(-3, -2, -10, 6, 4, 8), PartPose.offset(0, 5, -1));
        for (int i = 0; i < 3; i++) {
            neck.addOrReplaceChild("throat" + i, CubeListBuilder.create().texOffs(144, 44).addBox(-4, 0, -2, 8, 2, 4), PartPose.offset(0, 6, -10 + i * 3.5f));
        }
        // Cabeça em cunha: crânio, focinho estreito, maxilar inferior bipartido e dois discos sensoriais.
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(204, 0).addBox(-7, -5, -10, 14, 10, 10)
                .texOffs(204, 20).addBox(-5, -3, -18, 10, 6, 8), PartPose.offsetAndRotation(0, 0, -13, -0.2f, 0, 0));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(156, 24).addBox(-6, 0, -12, 6, 3, 12), PartPose.offset(0, 4, -4));
        head.addOrReplaceChild("jaw_r", CubeListBuilder.create().texOffs(156, 24).mirror().addBox(0, 0, -12, 6, 3, 12), PartPose.offset(0, 4, -4));
        head.addOrReplaceChild("disc_l", CubeListBuilder.create().texOffs(192, 24).addBox(0, -2.5f, -2.5f, 1, 5, 5), PartPose.offsetAndRotation(7, 0, -3, 0, -0.3f, 0));
        head.addOrReplaceChild("disc_r", CubeListBuilder.create().texOffs(192, 24).mirror().addBox(-1, -2.5f, -2.5f, 1, 5, 5), PartPose.offsetAndRotation(-7, 0, -3, 0, 0.3f, 0));
        // Patas: dianteiras pesadas de escavação, centrais abertas em arco, traseiras dobradas como molas.
        float[] lz = {-14, -1, 10};
        for (int i = 0; i < 6; i++) {
            boolean left = i < 3;
            int pair = i % 3;
            float sx = left ? 14 : -14;
            CubeListBuilder upper = pair == 0
                    ? CubeListBuilder.create().texOffs(24, 64).addBox(-4, -2, -4, 8, 14, 8)
                    : CubeListBuilder.create().texOffs(0, 64).addBox(-3, -2, -3, 6, 14, 6);
            float spread = pair == 1 ? 0.75f : pair == 2 ? 0.35f : 0.45f;
            PartDefinition leg = r.addOrReplaceChild("leg" + i, upper,
                    PartPose.offsetAndRotation(sx, pair == 2 ? -8 : -6, lz[pair] + 2, pair == 2 ? 0.5f : 0, 0, left ? -spread : spread));
            PartDefinition shin = leg.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(56, 64).addBox(-2.5f, 0, -2.5f, 5, 15, 5),
                    PartPose.offsetAndRotation(0, 11, 0, pair == 2 ? -0.9f : 0, 0, left ? 0.6f : -0.6f));
            if (pair == 0) {
                // Dois ganchos de sílex quebrados e uma lâmina interna; a garra esquerda é mais curta.
                int hook = left ? 5 : 7;
                shin.addOrReplaceChild("hook_a", CubeListBuilder.create().texOffs(76, 64).addBox(-1, 0, -1, 2, hook, 2), PartPose.offsetAndRotation(-1.5f, 14, -2, -0.5f, 0, 0));
                shin.addOrReplaceChild("hook_b", CubeListBuilder.create().texOffs(76, 64).addBox(-1, 0, -1, 2, hook - 1, 2), PartPose.offsetAndRotation(1.5f, 14, -2, -0.45f, 0, 0.1f));
                shin.addOrReplaceChild("blade", CubeListBuilder.create().texOffs(84, 64).addBox(-0.5f, 0, -2, 1, 6, 4), PartPose.offsetAndRotation(left ? 2.5f : -2.5f, 8, 0, 0, 0, left ? 0.25f : -0.25f));
            }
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
        organ.xScale = organ.yScale = organ.zScale = 1; // a escala não faz parte da pose inicial
        float a = e.age() + (ageInTicks - e.tickCount);
        float breathe = Mth.sin(ageInTicks * 0.06f);
        body.y += breathe * 0.8f;
        neck.xRot += breathe * 0.04f;
        organ.y += Math.max(0, Mth.sin(ageInTicks * 0.2f)) * 0.6f;
        if (e.state() == Devorador.INTRO) intro(a, ageInTicks, limb, limbAmt);
        float roar = bell(a, Devorador.ROAR_AT - 8, Devorador.ROAR_AT + 30);
        neck.xRot -= 0.75f * roar;
        head.xRot -= 0.4f * roar;
        jaw.xRot += 0.9f * roar + Mth.sin(ageInTicks * 1.3f) * 0.05f * roar;
        if (roar > 0) {
            organ.xScale = organ.yScale = organ.zScale = 1 + 0.45f * roar;
            openThroat(roar);
        }
        if (a > Devorador.INTRO_END) {
            head.yRot = Mth.sin(ageInTicks * 0.03f) * 0.25f;
            jaw.xRot += 0.15f + Mth.sin(ageInTicks * 0.1f) * 0.1f;
        }
        // Abaixo de meia vida uma placa do dorso se solta (fica no chão como sinal da fase 2).
        plates[1].visible = e.getHealth() > e.getMaxHealth() / 2;
        fight(e, limb, limbAmt, ageInTicks);
        // Maxilar bipartido: as metades seguem a abertura e se afastam para os lados.
        jawR.xRot = jaw.xRot;
        jaw.yRot = 0.35f * Math.max(0, jaw.xRot - 0.2f);
        jawR.yRot = -jaw.yRot;
    }

    /**
     * Emergência articulada (relógio = idade da entidade, o mesmo do servidor, da câmera e da arena):
     * uma garra rompe a laje e prende a borda, a outra rasga outra junta, o tórax é puxado pelos ganchos,
     * as patas centrais firmam e as traseiras empurram; a barriga raspa a borda e os apoios cedem e voltam.
     */
    private void intro(float a, float ageInTicks, float limb, float limbAmt) {
        float ca = Mth.clamp((a - 14) / 10f, 0, 1), cb = Mth.clamp((a - 28) / 10f, 0, 1);
        // Garra esquerda (curta): sobe, crava; a direita repete em outra junta.
        legs[0].xRot = -2.3f * ca + (a > 24 ? 0.55f * Mth.clamp((a - 24) / 3f, 0, 1) : 0);
        legs[3].xRot = -2.3f * cb + (a > 38 ? 0.55f * Mth.clamp((a - 38) / 3f, 0, 1) : 0);
        neck.xRot = -0.45f;
        jaw.xRot = 0.18f;
        if (a >= 42) {
            float k = Mth.clamp((a - 42) / 34f, 0, 1);
            float grip = 0.12f * Mth.sin(a * 0.55f) * (1 - k); // os ganchos puxam em trancos
            legs[0].xRot = legs[3].xRot = Mth.lerp(k, -1.75f, -0.15f) + grip;
            shins[0].xRot = shins[3].xRot = -0.8f * (1 - k);
            body.xRot = -0.35f * (1 - k);
            for (int i : new int[] {1, 4}) legs[i].zRot *= 1 + 0.5f * (1 - k);
            for (int i : new int[] {2, 5}) legs[i].xRot += 0.6f * Mth.sin(k * Mth.PI);
            neck.xRot = Mth.lerp(k, -0.45f, -0.1f);
        }
        if (a >= 76 && a < 102) {
            // A barriga raspa a borda; os seis apoios cedem e recuperam a altura.
            float give = bell(a, 76, 102);
            body.y += 2.5f * give;
            for (ModelPart l : legs) l.zRot *= 1 + 0.35f * give;
        }
        if (a >= 132) {
            // Baixa a cabeça e vem: passos em tripé.
            float k = Mth.clamp((a - 132) / 20f, 0, 1);
            neck.xRot += 0.3f * k;
            gait(limb, limbAmt);
        }
    }

    /** Seis patas em dois tripés alternados: dianteira e traseira de um lado com a central do outro. */
    private void gait(float limb, float limbAmt) {
        for (int i = 0; i < 6; i++) {
            float ph = ((i % 3) % 2 == (i < 3 ? 0 : 1)) ? 0 : Mth.PI;
            legs[i].xRot += Mth.sin(limb * 0.5f + ph) * 0.55f * Math.min(1, limbAmt);
        }
    }

    /** Poses da luta: cada ataque tem um anúncio legível antes do golpe (doc 20/33). */
    private void fight(Devorador e, float limb, float limbAmt, float ageInTicks) {
        int st = e.state();
        if (st == Devorador.INTRO) return;
        float t = e.stateTick() + (ageInTicks - e.tickCount);
        gait(limb, limbAmt);
        int atk = e.attack();
        float k;
        switch (st) {
            case Devorador.WINDUP -> {
                k = Mth.clamp(t / 20f, 0, 1);
                if (atk == Devorador.CLAW) {
                    // Pata dianteira erguida bem alto.
                    legs[0].xRot -= 1.5f * k;
                    legs[0].zRot -= 0.4f * k;
                    neck.yRot += 0.25f * k;
                } else if (atk == Devorador.CHARGE) {
                    // Abaixa-se e cava com as patas da frente.
                    body.y += 4 * k;
                    neck.xRot += 0.45f * k;
                    legs[0].xRot += Mth.sin(t * 1.1f) * 0.6f * k;
                    legs[3].xRot += Mth.sin(t * 1.1f + Mth.PI) * 0.6f * k;
                } else if (atk == Devorador.PULSE) {
                    // Ergue o pescoço e o órgão incha, cada vez mais rápido.
                    neck.xRot -= 0.7f * k;
                    jaw.xRot += 0.5f * k;
                    // Duas inspirações, no ritmo da corrente do poço.
                    float breath = Math.max(0, Mth.sin(t * 0.32f));
                    float sw = 1 + 0.5f * k + 0.4f * breath;
                    organ.xScale = organ.yScale = organ.zScale = sw;
                    openThroat(0.5f * breath);
                    for (ModelPart l : legs) l.zRot *= 1 + 0.3f * k;
                }
            }
            case Devorador.ACTIVE -> {
                if (atk == Devorador.CLAW) {
                    legs[0].xRot += 0.9f;
                    neck.yRot -= 0.2f;
                } else if (atk == Devorador.CHARGE) {
                    neck.xRot += 0.55f;
                    body.y += 2;
                    for (int i = 0; i < 6; i++) legs[i].xRot += Mth.sin(ageInTicks * 1.4f + i * 1.3f) * 0.8f;
                } else if (atk == Devorador.PULSE) {
                    body.y += 3;
                    organ.xScale = organ.yScale = organ.zScale = 1.9f;
                }
            }
            case Devorador.STUNNED -> {
                // Cabeça no chão, corpo oscilando: o órgão fica à vista.
                neck.xRot -= 0.6f;
                head.xRot += 0.5f;
                jaw.xRot += 0.6f;
                body.zRot = Mth.sin(ageInTicks * 0.25f) * 0.08f;
                body.y += 3;
            }
            default -> { }
        }
        if (e.exposed() && st != Devorador.WINDUP) {
            // Guarda aberta: a garganta desce ao alcance da espada e as placas se afastam.
            neck.xRot += 0.35f;
            float sw = 1.35f + 0.12f * Mth.sin(ageInTicks * 0.25f);
            organ.xScale = organ.yScale = organ.zScale = sw;
            openThroat(1f);
        }
    }

    /** Afasta as três placas da garganta (0 fechada, 1 totalmente aberta). */
    private void openThroat(float k) {
        for (int i = 0; i < 3; i++) {
            throat[i].xRot = (0.5f + 0.25f * i) * k;
            throat[i].y += 1.5f * k;
            throat[i].x += (i - 1) * 1.5f * k;
        }
    }

    private static float bell(float t, float a, float b) {
        if (t < a || t > b) return 0;
        float k = (t - a) / (b - a);
        return Mth.sin(k * Mth.PI);
    }
}
