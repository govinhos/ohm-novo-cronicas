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
    private final ModelPart root, neck, head;
    private final Vector3f cache = new Vector3f();

    public GarcaModel(ModelPart root) {
        this.root = root;
        neck = root.getChild("raiz").getChild("corpo").getChild("pescoco1");
        head = neck.getChild("pescoco2").getChild("pescoco3").getChild("cabeca");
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
    }

    private void loop(AnimationDefinition d, float ticks) { KeyframeAnimations.animate(this, d, (long) (ticks * 50), 1, cache); }

    /** @param k 0 a 1 do movimento inteiro */
    private void part(AnimationDefinition d, float k) { KeyframeAnimations.animate(this, d, (long) (Mth.clamp(k, 0, 1) * d.lengthInSeconds() * 1000), 1, cache); }
}
