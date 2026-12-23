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

    private final ModelPart root, head;
    private final Vector3f cache = new Vector3f();

    public JavaliModel(ModelPart root) {
        this.root = root;
        head = root.getChild("raiz").getChild("corpo").getChild("cabeca");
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
    }

    private void loop(AnimationDefinition d, float ticks, float scale) { KeyframeAnimations.animate(this, d, (long) (ticks * 50), scale, cache); }

    /** @param k 0 a 1 do movimento inteiro */
    private void part(AnimationDefinition d, float k, float scale) { KeyframeAnimations.animate(this, d, (long) (Mth.clamp(k, 0, 1) * d.lengthInSeconds() * 1000), scale, cache); }
}
