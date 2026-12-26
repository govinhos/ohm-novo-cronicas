package com.ohm.client.render;

import com.ohm.creature.Blow;
import com.ohm.creature.Creatures;
import com.ohm.entity.Badalo;
import com.ohm.entity.Colosso;
import com.ohm.entity.Fera;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/**
 * Corpo de um {@link Colosso}: malha e movimentos do Blockbench. Cada golpe é um movimento só, desenhado nos tempos
 * originais da espécie; aqui ele é cortado em preparo, contato e volta, e cada trecho se estica até a duração em vigor.
 */
public final class ColossoModel<T extends Colosso> extends HierarchicalModel<T> {
    /**
     * @param opened abertura própria da espécie ({@link Colosso#span}); a mesma da postura quebrada quando ela não tem outra
     * @param stride quanto a andadura acompanha o passo: duração do ciclo em ms ÷ (200 × blocos andados por ciclo)
     * @param blows  na ordem dos números da criatura
     */
    public record Moves(AnimationDefinition breathe, AnimationDefinition walk, AnimationDefinition broken, AnimationDefinition opened, AnimationDefinition death, float stride, AnimationDefinition... blows) {}

    private final ModelPart root;
    private final Moves m;
    private final Vector3f cache = new Vector3f();

    public ColossoModel(ModelPart root, Moves moves) {
        this.root = root;
        m = moves;
    }

    @Override public ModelPart root() { return root; }

    @Override
    public void setupAnim(T e, float limb, float limbAmt, float age, float yawHead, float pitch) {
        pose(e, limb, limbAmt, age, yawHead, pitch);
        if (e instanceof com.ohm.entity.Dorso d && e.deathTime == 0 && d.solid()) cede(e, age - e.tickCount);
    }

    private ModelPart shell, brow, rear;
    private ModelPart[] plates;

    /** O golpe no Dorso de Cobre: a couraça inclina devagar e as placas chacoalham uma depois da outra, da cabeça para a cauda. */
    private void cede(T e, float pt) {
        float[] j = Joints.of(e, pt);
        if (j == null) return;
        if (plates == null) {
            shell = root.getChild("raiz").getChild("corpo");
            brow = shell.getChild("cabeca");
            rear = shell.getChild("cauda");
            plates = new ModelPart[7];
            for (int i = 0; i < 7; i++) plates[i] = shell.getChild("placa_" + i);
        }
        float press = j[Joints.PRESS], back = j[Joints.LIMB_PITCH], side = j[Joints.LIMB_ROLL];
        shell.yRot += j[Joints.TWIST] * 0.55f;
        shell.xRot += j[Joints.PITCH] * 0.6f;
        shell.zRot += j[Joints.ROLL] * 0.9f;
        shell.y += 2 * press;
        brow.xRot += j[Joints.HEAD_PITCH] * 0.7f;
        brow.yRot += j[Joints.HEAD_YAW] * 0.6f;
        rear.xRot += back * 0.6f;
        rear.yRot -= j[Joints.TWIST] * 0.5f;
        for (int i = 0; i < 7; i++) {
            float k = 0.25f + 0.11f * i;
            plates[i].xRot -= Math.max(0, press) * 0.10f + back * k * 0.35f;
            plates[i].zRot += side * k * 0.4f;
        }
    }

    private void pose(T e, float limb, float limbAmt, float age, float yawHead, float pitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float pt = age - e.tickCount, t = e.stateAge(pt);
        int a = e.attack();
        if (e.deathTime > 0) { at(m.death, Mth.clamp((e.deathTime + pt - 1) / (Colosso.FALL - 6f), 0, 1) * m.death.lengthInSeconds()); return; }
        if (a > 0 && a <= m.blows.length && (e.state() == Fera.PREP || e.state() == Fera.ACTIVE || e.state() == Fera.RECOVER)) {
            Blow.Beat drawn = Creatures.original(e.species().id()).beat(a, 0), now = e.beat(a);
            float prep = drawn.prep(), hit = prep + drawn.active();
            at(m.blows[a - 1], switch (e.state()) {
                case Fera.PREP -> prep * part(t, now.prep());
                case Fera.ACTIVE -> prep + drawn.active() * part(t, now.active());
                default -> hit + drawn.recover() * part(t, now.recover());
            } / 20f);
            if (e.rushing()) animateWalk(m.walk, limb, limbAmt, m.stride, 2.5f);
            detail(e, age);
            return;
        }
        if (e.exposed()) {
            boolean own = e.state() == Fera.STUNNED && e.span() > 0;
            held(own ? m.opened : m.broken, t, e.state() == Fera.BROKEN ? e.breakTicks() : own ? e.span() : Math.max(1, e.beat(a).recover()));
            at(m.breathe, age / 20f);
            detail(e, age);
            return;
        }
        at(m.breathe, age / 20f);
        animateWalk(m.walk, limb, limbAmt, m.stride, 2.5f);
        detail(e, age);
    }

    /** Queda e volta no tempo desenhado, com a pose segura no meio: abertura longa não vira câmera lenta. */
    private void held(AnimationDefinition d, float t, float of) {
        float len = d.lengthInSeconds() * 20, back = 8;
        at(d, (of <= len ? part(t, of) * len : Math.max(Math.min(t, len - back), len - (of - t))) / 20f);
    }

    /** As travas do Badalo mostram quanto já foi fechado; ajoelhado, a da vez pulsa. */
    private void detail(T e, float age) {
        if (!(e instanceof Badalo b)) return;
        int n = b.turnsDone();
        for (int k = 0; k < 2; k++) {
            ModelPart p = getAnyDescendantWithName(k == 0 ? "trava_d" : "trava_e").orElse(null);
            if (p == null) continue;
            int done = Mth.clamp(n - k * Badalo.TURNS, 0, Badalo.TURNS);
            p.xRot += done * Mth.HALF_PI / Badalo.TURNS;
            boolean next = e.state() == Fera.BROKEN && done < Badalo.TURNS && (k == 0 || n >= Badalo.TURNS);
            p.xScale = p.yScale = p.zScale = next ? 1.35f + 0.2f * Mth.sin(age * 0.4f) : 1;
        }
    }

    private static float part(float t, float of) { return Mth.clamp(t / Math.max(1, of), 0, 1); }
    private void at(AnimationDefinition d, float seconds) { KeyframeAnimations.animate(this, d, (long) (seconds * 1000), 1, cache); }
}
