package com.ohm.client.render;

import com.ohm.creature.Blow;
import com.ohm.creature.Creatures;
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
    /** @param blows na ordem dos números da criatura; @param stride quanto a andadura acompanha o passo */
    public record Moves(AnimationDefinition breathe, AnimationDefinition walk, AnimationDefinition broken, AnimationDefinition death, float stride, AnimationDefinition... blows) {}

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
        root.getAllParts().forEach(ModelPart::resetPose);
        float pt = age - e.tickCount, t = e.stateAge(pt);
        int a = e.attack();
        if (e.deathTime > 0) { at(m.death, Mth.clamp((e.deathTime + pt - 1) / 18f, 0, 1) * m.death.lengthInSeconds()); return; }
        if (a > 0 && a <= m.blows.length && (e.state() == Fera.PREP || e.state() == Fera.ACTIVE || e.state() == Fera.RECOVER)) {
            Blow.Beat drawn = Creatures.original(e.species().id()).beat(a, 0), now = e.beat(a);
            float prep = drawn.prep(), hit = prep + drawn.active();
            at(m.blows[a - 1], switch (e.state()) {
                case Fera.PREP -> prep * part(t, now.prep());
                case Fera.ACTIVE -> prep + drawn.active() * part(t, now.active());
                default -> hit + drawn.recover() * part(t, now.recover());
            } / 20f);
            return;
        }
        if (e.exposed()) { at(m.broken, part(t, e.state() == Fera.BROKEN ? Fera.BREAK_TICKS : Math.max(1, e.beat(a).recover())) * m.broken.lengthInSeconds()); return; }
        at(m.breathe, age / 20f);
        animateWalk(m.walk, limb, limbAmt, m.stride, 2.5f);
    }

    private static float part(float t, float of) { return Mth.clamp(t / Math.max(1, of), 0, 1); }
    private void at(AnimationDefinition d, float seconds) { KeyframeAnimations.animate(this, d, (long) (seconds * 1000), 1, cache); }
}
