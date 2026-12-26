package com.ohm.client.render;

import com.ohm.OhmMod;
import com.ohm.client.render.bb.GarcaMalha;
import com.ohm.entity.Fera;
import com.ohm.entity.Garca;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/**
 * Garça-foice: malha e movimentos do Blockbench ({@link GarcaMalha}); aqui só se escolhe qual movimento toca. O tempo é o
 * relógio da criatura, e cada movimento se estica até a duração do golpe: mudar o preparo não solta o corpo do sinal.
 */
public final class GarcaModel extends HierarchicalModel<Garca> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OhmMod.id("garca_foice"), "main");
    private final ModelPart root, body, neck, fold, head, wingL, wingR, tipL, tipR, legL, legR;
    private final Vector3f cache = new Vector3f();

    public GarcaModel(ModelPart root) {
        this.root = root;
        ModelPart base = root.getChild("raiz");
        body = base.getChild("corpo");
        neck = body.getChild("pescoco1");
        fold = neck.getChild("pescoco2");
        head = fold.getChild("pescoco3").getChild("cabeca");
        wingL = body.getChild("asa_e");
        wingR = body.getChild("asa_d");
        tipL = wingL.getChild("ponta_e");
        tipR = wingR.getChild("ponta_d");
        legL = base.getChild("perna_e");
        legR = base.getChild("perna_d");
    }

    @Override public ModelPart root() { return root; }

    @Override
    public void setupAnim(Garca e, float limb, float limbAmt, float age, float yawHead, float pitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float pt = age - e.tickCount, t = e.stateAge(pt);
        int a = e.attack();
        boolean beak = a == Garca.BEAK;
        if (e.deathTime > 0) { part(GarcaMalha.MORTE, (e.deathTime + pt - 1) / 16f); return; }
        switch (e.state()) {
            case Fera.PREP -> part(beak ? GarcaMalha.BICO_ARMA : GarcaMalha.ASA_ARMA, t / e.beat(a).prep());
            case Fera.ACTIVE -> part(beak ? GarcaMalha.BICO_GOLPE : GarcaMalha.ASA_GOLPE, t / e.beat(a).active());
            case Fera.RECOVER -> { if (a != Fera.NONE) part(beak ? GarcaMalha.BICO_VOLTA : GarcaMalha.ASA_VOLTA, t / e.beat(a).recover()); }
            case Fera.STUNNED -> part(GarcaMalha.BICO_PRESO, t / 18f);
            case Fera.BROKEN -> part(GarcaMalha.QUEBRADA, t / Fera.BREAK_TICKS);
            default -> {
                loop(GarcaMalha.RESPIRA, age);
                if (e.state() == Fera.IDLE && limbAmt < 0.05f) loop(GarcaMalha.VIGIA, age); // de vigia num pé só
                animateWalk(GarcaMalha.ANDA, limb, limbAmt, 2.4f, 2.5f);
                neck.yRot += Mth.clamp(yawHead, -50, 50) * Mth.DEG_TO_RAD * 0.35f;
                head.yRot += Mth.clamp(yawHead, -50, 50) * Mth.DEG_TO_RAD * 0.5f;
            }
        }
        cede(e, pt);
    }

    /** O golpe na garça: o corpo leve gira muito, o pescoço se recolhe e a asa do lado atingido se fecha; no ar as duas sobram para trás. */
    private void cede(Garca e, float pt) {
        float[] j = Joints.of(e, pt);
        if (j == null) return;
        float press = j[Joints.PRESS], in = Math.max(0, press);
        body.yRot += j[Joints.TWIST];
        body.xRot += j[Joints.PITCH];
        body.zRot += j[Joints.ROLL];
        body.y += 3.2f * press;
        neck.xRot += j[Joints.HEAD_PITCH] * 0.5f - 0.35f * in;
        neck.yRot += j[Joints.HEAD_YAW] * 0.5f;
        fold.xRot += 0.6f * in;
        head.xRot += j[Joints.HEAD_PITCH] * 0.6f;
        head.yRot += j[Joints.HEAD_YAW] * 0.6f;
        float open = Math.max(0, -press) * 0.9f, side = j[Joints.LIMB_ROLL], back = j[Joints.LIMB_PITCH];
        wingL.zRot += Math.min(0, side) * 0.8f - open;
        wingR.zRot += Math.max(0, side) * 0.8f + open;
        wingL.xRot += back * 0.7f;
        wingR.xRot += back * 0.7f;
        tipL.xRot += back * 0.5f + in * 0.3f;
        tipR.xRot += back * 0.5f + in * 0.3f;
        boolean aloft = !e.onGround();
        bend(legL, "canela_e", in + Math.max(0, j[Joints.ROLL]), aloft ? back : 0);
        bend(legR, "canela_d", in + Math.max(0, -j[Joints.ROLL]), aloft ? back : 0);
    }

    private static void bend(ModelPart leg, String shin, float k, float swing) {
        leg.xRot += -0.42f * k + swing;
        leg.getChild(shin).xRot += 0.8f * k + swing * 0.6f;
    }

    private void loop(AnimationDefinition d, float ticks) { KeyframeAnimations.animate(this, d, (long) (ticks * 50), 1, cache); }

    /** @param k 0 a 1 do movimento inteiro */
    private void part(AnimationDefinition d, float k) { KeyframeAnimations.animate(this, d, (long) (Mth.clamp(k, 0, 1) * d.lengthInSeconds() * 1000), 1, cache); }
}
