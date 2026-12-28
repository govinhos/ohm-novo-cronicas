package com.ohm.client.render;

import com.ohm.OhmMod;
import com.ohm.client.render.bb.DevoradorChefe;
import com.ohm.creature.Blow;
import com.ohm.creature.Creatures;
import com.ohm.entity.Devorador;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/**
 * Devorador de Ecos, refeito na 0.10.27: malha do Blockbench ({@code arte/blockbench/devorador_ecos.bbmodel}) e movimentos do Blender
 * ({@code tools/blender/chefes.py}). Cada golpe é um movimento só, desenhado nos tempos originais da espécie; aqui ele é cortado em preparo, contato e
 * volta, e cada trecho se estica até a duração em vigor, como em {@link ColossoModel}. O que o modelo soma por cima é o que não cabe num movimento
 * pronto: para onde ele olha, o órgão que bate, o tremor do desespero e as juntas que respondem à pancada.
 */
public class DevoradorModel extends HierarchicalModel<Devorador> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OhmMod.id("devorador_ecos"), "main");

    /** Na ordem dos números dos golpes ({@link Devorador#CLAW} é o 1). */
    private static final AnimationDefinition[] BLOWS = {DevoradorChefe.GARRA, DevoradorChefe.INVESTIDA, DevoradorChefe.PULSO, DevoradorChefe.ECO, DevoradorChefe.GANCHO, DevoradorChefe.BOCA_NO_CHAO,
            DevoradorChefe.COSTURA, DevoradorChefe.SALTO, DevoradorChefe.CUSPE, DevoradorChefe.CHICOTE, DevoradorChefe.MERGULHO, DevoradorChefe.CORO};
    /** Duração do ciclo da andadura em ms ÷ (200 × blocos andados por ciclo). */
    private static final float STRIDE = 2.3f;
    private static final int ROAR = 40;
    private static final String[] LIMBS = {"braco_", "perna_m_", "perna_t_"}, ENDS = {"antebraco_", "canela_m_", "canela_t_"};

    private final ModelPart root;
    private final Blend blend;
    private final Vector3f cache = new Vector3f();
    private final Map<String, ModelPart> named = new HashMap<>();

    public DevoradorModel(ModelPart root) {
        this.root = root;
        blend = new Blend(root);
    }

    @Override public ModelPart root() { return root; }

    private ModelPart part(String name) { return named.computeIfAbsent(name, n -> getAnyDescendantWithName(n).orElseThrow()); }

    @Override
    public void setupAnim(Devorador e, float limb, float limbAmt, float age, float yawHead, float pitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float pt = age - e.tickCount;
        part("placa_2").visible = !e.phase2(); // no chão da arena, como bloco
        float fell = e.fallen(pt);
        if (fell > 0) {
            at(DevoradorChefe.MORTE, Math.max(0, fell - 1));
            blend.pass(e.getId(), -9, 0, age, 5);
            heart(Math.max(0.55f, 1 - 0.012f * fell));
            return;
        }
        int st = e.state(), atk = e.attack();
        float t = e.stateTick() + pt;
        float roar = blend.since(e.getId(), e.phase2(), age);
        boolean last = e.wild() && e.stage() == 2;
        float rage = blend.since(-1 - e.getId(), last, age); // 0.10.31: o Desespero ruge de novo; conta à parte da mesma criatura
        if (last) roar = Math.min(roar, rage);
        boolean blow = atk > 0 && atk <= BLOWS.length && (st == Devorador.WINDUP || st == Devorador.ACTIVE || st == Devorador.RECOVER);
        int key = -st, stage = 0;
        if (st == Devorador.INTRO) {
            at(DevoradorChefe.EMERSAO, Math.max(0, e.age() + pt));
            if (e.age() >= 150) animateWalk(DevoradorChefe.ANDA, limb, limbAmt, STRIDE, 2.5f);
        } else if (st == Devorador.FINISHING) { // 0.10.34: o golpe que encerra a luta
            finish(e, t);
            if (t < com.ohm.entity.Palco.STRIDE) animateWalk(DevoradorChefe.ANDA, limb, limbAmt, STRIDE, 2.5f);
            key = -10;
        } else if (e.phase2() && roar < ROAR) { // a virada passa por cima de tudo: o servidor também espera por ela
            at(DevoradorChefe.RUGIDO, roar);
            key = -8;
        } else if (blow) {
            stage = blow(e, st, atk, t);
            key = atk;
        } else if (st == Devorador.STUNNED) {
            at(DevoradorChefe.ATORDOADO, Math.min(t, Devorador.STUN) * 70f / Devorador.STUN);
        } else {
            boolean open = e.exposed();
            loop(open ? DevoradorChefe.EXPOSTO : DevoradorChefe.RESPIRA, age);
            animateWalk(DevoradorChefe.ANDA, limb, limbAmt, STRIDE, 2.5f);
            key = open ? -7 : -2;
            // Os olhos que ele não tem: o crânio aponta para quem ele caça, primeiro o pescoço, depois a cabeça.
            float look = Mth.clamp(yawHead, -50, 50) * Mth.DEG_TO_RAD;
            part("pescoco1").yRot += look * 0.25f;
            part("pescoco2").yRot += look * 0.3f;
            part("cabeca").yRot += look * 0.35f;
        }
        if (e.phase2() && roar >= ROAR && st != Devorador.STUNNED && !e.buried()) loop(DevoradorChefe.FENDIDO, age); // o peito não fecha mais
        blend.pass(e.getId(), key, stage, age, st == Devorador.ACTIVE ? 1 : 5);
        alive(e, age, st, atk);
        if (st != Devorador.INTRO && !e.buried()) cede(e, pt, st);
    }

    /** Arma cedo o golpe da garra, segura no alto e desce em {@code Palco.HIT}; depois fica sobre a pessoa. */
    private void finish(Devorador e, float t) {
        final int from = com.ohm.entity.Palco.STRIDE, hit = com.ohm.entity.Palco.HIT;
        if (t < from) return;
        int atk = Devorador.HOOK;
        Blow.Beat drawn = Creatures.original(e.species().id()).beat(atk, 0);
        float prep = drawn.prep(), act = drawn.active(), end = BLOWS[atk - 1].lengthInSeconds() * 20;
        at(BLOWS[atk - 1], t < hit ? prep * poise(share(t - from, (hit - from) * 0.8f)) : t < hit + act ? prep + t - hit : Math.min(prep + act + (t - hit - act) * 0.25f, prep + act + (end - prep - act) * 0.3f));
    }

    /** @return em que trecho do golpe ele está, para {@link Blend} */
    private int blow(Devorador e, int st, int atk, float t) {
        Blow.Beat drawn = Creatures.original(e.species().id()).beat(atk, 0);
        float prep = drawn.prep(), hit = prep + drawn.active();
        boolean p2 = e.phase2();
        float end = BLOWS[atk - 1].lengthInSeconds() * 20;
        at(BLOWS[atk - 1], switch (st) {
            case Devorador.WINDUP -> prep * (e.poised(atk) ? poise(share(t, e.prepOf(atk, p2))) : share(t, e.prepOf(atk, p2)));
            case Devorador.ACTIVE -> prep + drawn.active() * share(t, e.activeOf(atk, p2));
            default -> hit + (end - hit) * share(t, e.species().beat(atk, p2 ? 1 : 0).recover());
        });
        return st == Devorador.WINDUP ? Blend.PREP : st == Devorador.ACTIVE ? Blend.ACTIVE : Blend.RECOVER;
    }

    /** O órgão bate mais depressa quando ele apanha; no desespero incha e o corpo treme. */
    private void alive(Devorador e, float age, int st, int atk) {
        boolean last = e.stage() == 2;
        float beat = Mth.sin(age * (last ? 0.62f : e.exposed() ? 0.42f : 0.2f)), size = 1 + 0.06f * Math.max(0, beat);
        if (e.exposed()) size += 0.14f;
        if (last) {
            size += 0.16f;
            part("torax").zRot += Mth.sin(age * 1.7f) * 0.022f;
            part("cabeca").zRot += Mth.sin(age * 1.3f + 1) * 0.03f;
        }
        if (st == Devorador.WINDUP && (atk == Devorador.PULSE || atk == Devorador.CHOIR)) size += 0.35f * share(e.stateTick(), e.prepOf(atk, e.phase2()));
        heart(size);
    }

    private void heart(float size) { ModelPart o = part("orgao"); o.xScale = o.yScale = o.zScale = size; }

    /**
     * O que o golpe faz nele ({@link Joints}). O corpo pesa demais para girar inteiro; quem responde é o que está solto: as placas batem umas nas outras em
     * atraso, o pescoço chicoteia, a mandíbula cai, a cauda chega por último. De guarda aberta cede mais; armando um golpe, quase nada.
     */
    private void cede(Devorador e, float pt, int st) {
        float[] j = Joints.of(e, pt);
        if (j == null) return;
        float k = st == Devorador.WINDUP || st == Devorador.ACTIVE ? 0.45f : e.exposed() ? 1.7f : 1.15f;
        float in = Math.max(0, j[Joints.PRESS] * k), roll = j[Joints.ROLL] * k, pitch = j[Joints.PITCH] * k, back = j[Joints.LIMB_PITCH] * k, side = j[Joints.LIMB_ROLL] * k;
        ModelPart body = part("corpo"), chest = part("torax"), n1 = part("pescoco1"), n2 = part("pescoco2"), head = part("cabeca"), jaw = part("mandibula");
        float lean = pitch * 0.25f, tilt = roll * 0.35f;
        body.xRot += lean;
        body.zRot += tilt;
        body.y += 2.4f * in;
        chest.yRot += j[Joints.TWIST] * 0.4f * k;
        chest.xRot += pitch * 0.25f;
        chest.zRot += roll * 0.25f;
        n1.xRot += j[Joints.HEAD_PITCH] * 0.5f * k + 0.1f * in;
        n2.xRot += j[Joints.HEAD_PITCH] * 0.5f * k;
        n1.yRot += j[Joints.HEAD_YAW] * 0.5f * k;
        n2.yRot += j[Joints.HEAD_YAW] * 0.5f * k;
        head.xRot += j[Joints.HEAD_PITCH] * 0.5f * k;
        head.yRot += j[Joints.HEAD_YAW] * 0.5f * k;
        head.zRot += roll * 0.4f;
        jaw.xRot += Math.min(0.5f, Math.abs(j[Joints.HEAD_PITCH]) * 0.9f * k + 0.25f * in); // solta, só abre
        for (int i = 0; i < 5; i++) {
            float late = 0.6f + 0.22f * i;
            ModelPart p = part("placa_" + i);
            p.xRot -= Math.abs(back) * 0.4f * late + 0.24f * in * late;
            p.zRot += side * 0.5f * late;
        }
        part("cauda1").yRot -= j[Joints.TWIST] * 0.4f * k;
        part("cauda2").xRot += back * 0.5f;
        part("cauda3").xRot += back * 0.7f;
        part("cauda3").yRot -= side * 0.8f;
        for (int i = 0; i < 6; i++) { // apoio: o corpo desce entre as patas, o joelho sobe e a canela fecha, e o pé fica onde estava
            boolean right = i < 3;
            float s = right ? 1 : -1, bent = Mth.clamp(in * 0.16f + Math.max(0, s * tilt) * 0.6f, 0, 0.35f);
            String end = right ? "d" : "e";
            ModelPart leg = part(LIMBS[i % 3] + end), shin = part(ENDS[i % 3] + end);
            leg.xRot -= lean;
            leg.zRot += -tilt * 0.8f + s * bent;
            shin.zRot -= s * bent * 1.1f;
        }
    }

    /**
     * 0.10.29: a postura conta o golpe. O corpo chega a quase toda a pose armada em pouco mais da metade do preparo e a segura, apertando devagar, até soltar.
     */
    static float poise(float x) {
        if (x >= 0.55f) return 0.93f + 0.07f * (x - 0.55f) / 0.45f;
        float u = x / 0.55f;
        return 0.93f * u * (1.5f - 0.5f * u);
    }
    private static float share(float t, float of) { return Mth.clamp(t / Math.max(1, of), 0, 1); }
    /** @param tick no tempo do desenho */
    private void at(AnimationDefinition d, float tick) { KeyframeAnimations.animate(this, d, (long) (Mth.clamp(tick, 0, d.lengthInSeconds() * 20) * 50), 1, cache); }
    private void loop(AnimationDefinition d, float age) { KeyframeAnimations.animate(this, d, (long) (age * 50), 1, cache); }
}
