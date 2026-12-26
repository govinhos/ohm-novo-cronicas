package com.ohm.client.render;

import com.ohm.OhmMod;
import com.ohm.client.render.bb.JavaliMalha;
import com.ohm.entity.Javali;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/**
 * Javali do Sulco: malha aprovada na orientação 023 e movimentos do Blockbench ({@link JavaliMalha}); aqui só se escolhe
 * qual toca. O tempo é o relógio da criatura, o mesmo do sinal no chão e do dano, e cada movimento se estica até a
 * duração do golpe: as duas raspadas, a trava e a partida caem sempre no tick certo.
 */
public final class JavaliModel extends HierarchicalModel<Javali> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OhmMod.id("javali_sulco"), "main");
    /** Ticks em que a pose do preparo se desfaz no galope. */
    private static final float BURST = 2.5f;

    private final ModelPart root, body, head, tail, earL, earR;
    private final ModelPart[] legs = new ModelPart[4], shins = new ModelPart[4];
    private static final String[] LEGS = {"dianteira_e", "dianteira_d", "traseira_e", "traseira_d"};
    private final Vector3f cache = new Vector3f();

    public JavaliModel(ModelPart root) {
        this.root = root;
        ModelPart base = root.getChild("raiz");
        body = base.getChild("corpo");
        head = body.getChild("cabeca");
        earL = head.getChild("orelha_e");
        earR = head.getChild("orelha_d");
        tail = body.getChild("rabo");
        for (int i = 0; i < 4; i++) { legs[i] = base.getChild(LEGS[i]); shins[i] = legs[i].getChild("canela_" + LEGS[i]); }
    }

    @Override public ModelPart root() { return root; }

    @Override
    public void setupAnim(Javali j, float limb, float limbAmt, float age, float yawHead, float pitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float pt = age - j.tickCount, t = j.stateAge(pt);
        int a = j.attack();
        boolean plough = a == Javali.PLOUGH;
        if (j.deathTime > 0) { part(JavaliMalha.MORTE, (j.deathTime + pt - 1) / 16f, 1); return; }
        switch (j.state()) {
            case Javali.PREP -> part(plough ? JavaliMalha.PREPARA : JavaliMalha.CABECADA_ARMA, t / Javali.PREP_T[a], 1);
            case Javali.ACTIVE -> {
                if (plough) {
                    float k = Mth.clamp(t / BURST, 0, 1);
                    if (k < 1) part(JavaliMalha.PREPARA, 1, 1 - k);
                    loop(JavaliMalha.CORRE, t, k);
                } else part(JavaliMalha.CABECADA_GOLPE, t / Javali.BUTT_ACTIVE, 1);
            }
            case Javali.RECOVER -> { if (a != Javali.NONE) part(plough ? JavaliMalha.RECUPERA : JavaliMalha.CABECADA_VOLTA, t / Javali.OPENING[a], 1); }
            case Javali.STUNNED -> part(JavaliMalha.IMPACTO, t / Javali.OPENING[Math.max(Javali.BUTT, a)], 1);
            case Javali.BROKEN -> part(JavaliMalha.QUEBRADA, t / Javali.BREAK_TICKS, 1);
            default -> {
                loop(JavaliMalha.RESPIRA, age, 1);
                if (j.state() == Javali.IDLE && limbAmt < 0.05f) loop(JavaliMalha.FAREJA, age, 1);
                animateWalk(JavaliMalha.ANDA, limb, limbAmt, 1.6f, 2.5f);
                head.yRot += Mth.clamp(yawHead, -35, 35) * Mth.DEG_TO_RAD * 0.6f;
            }
        }
        cede(j, pt);
    }

    /** O golpe no javali: as patas do lado atingido cedem sob o peso, o tronco balança e a cabeça maciça chega depois. */
    private void cede(Javali e, float pt) {
        float[] j = Joints.of(e, pt);
        if (j == null) return;
        float press = j[Joints.PRESS], in = Math.max(0, press), roll = j[Joints.ROLL], back = j[Joints.LIMB_PITCH];
        body.yRot += j[Joints.TWIST] * 0.7f;
        body.xRot += j[Joints.PITCH] * 0.7f;
        body.zRot += roll * 0.9f;
        body.y += 2.6f * press;
        head.xRot += j[Joints.HEAD_PITCH] * 0.8f;
        head.yRot += j[Joints.HEAD_YAW] * 0.8f;
        earL.zRot += j[Joints.LIMB_ROLL];
        earR.zRot += j[Joints.LIMB_ROLL];
        tail.xRot += back;
        boolean aloft = !e.onGround();
        for (int i = 0; i < 4; i++) {
            float k = in + Math.max(0, i % 2 == 0 ? roll : -roll) * 1.6f + (i >= 2 ? Math.max(0, -j[Joints.PITCH]) : 0), way = i < 2 ? -1 : 1; // empurrado para trás, quem segura é o apoio traseiro
            legs[i].xRot += way * 0.36f * k + (aloft ? back * (i < 2 ? 1 : 0.7f) : 0);
            shins[i].xRot += -way * 0.7f * k + (aloft ? back * 0.6f : 0);
        }
    }

    private void loop(AnimationDefinition d, float ticks, float scale) { KeyframeAnimations.animate(this, d, (long) (ticks * 50), scale, cache); }

    /** @param k 0 a 1 do movimento inteiro */
    private void part(AnimationDefinition d, float k, float scale) { KeyframeAnimations.animate(this, d, (long) (Mth.clamp(k, 0, 1) * d.lengthInSeconds() * 1000), scale, cache); }
}
