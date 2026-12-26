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
        if (e.deathTime > 0) return;
        float pt = age - e.tickCount;
        switch (e) {
            case com.ohm.entity.Dorso d -> { if (d.solid()) cede(e, pt); }
            case com.ohm.entity.QuebraRodas r -> wheel(e, pt);
            case Badalo b -> bell(e, pt);
            default -> { }
        }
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

    /** De guarda aberta cede mais; armando ou dando um golpe, quase nada, para o aviso continuar legível. */
    private static float give(Colosso e) { return e.state() == Fera.PREP || e.state() == Fera.ACTIVE ? 0.45f : e.exposed() ? 1.7f : 1.15f; }

    private ModelPart hub, load, wheel, hook, eyeL, eyeR, bell, clapper, crown, rope, weight;
    private ModelPart[] legs, shins, feet;

    /**
     * 0.10.24: o golpe no Quebra-Rodas ({@link Joints}). A roda que ele carrega é o que mostra a diferença: a pancada a derruba no braço e afunda o corpo entre as
     * seis patas; a estocada recua o corpo no eixo, encolhe os olhos e quase não mexe na carga. As patas desfazem o giro do corpo e ficam no chão.
     */
    private void wheel(T e, float pt) {
        float[] j = Joints.of(e, pt);
        if (j == null) return;
        if (hub == null) {
            hub = root.getChild("raiz").getChild("corpo");
            load = hub.getChild("roda_braco");
            wheel = load.getChild("roda_solta");
            hook = hub.getChild("gancho");
            eyeL = hub.getChild("olho_e");
            eyeR = hub.getChild("olho_d");
            legs = new ModelPart[6];
            shins = new ModelPart[6];
            for (int i = 0; i < 6; i++) {
                String n = i % 3 + (i < 3 ? "_d" : "_e");
                legs[i] = hub.getChild("perna_" + n);
                shins[i] = legs[i].getChild("canela_" + n);
            }
        }
        float k = give(e), press = j[Joints.PRESS] * k, in = Math.max(0, press), roll = j[Joints.ROLL] * k, pitch = j[Joints.PITCH] * k, back = j[Joints.LIMB_PITCH] * k, side = j[Joints.LIMB_ROLL] * k;
        float lean = pitch * 0.6f, tilt = roll * 0.7f;
        hub.yRot += j[Joints.TWIST] * 0.4f * k;
        hub.xRot += lean;
        hub.zRot += tilt;
        hub.y += 3.4f * in;
        load.xRot += back * 0.7f + 0.22f * in;
        load.zRot += side * 0.8f;
        wheel.xRot += back * 0.5f; // solta no braço, chega por último
        wheel.zRot += side * 0.9f + roll * 0.4f;
        hook.xRot += back * 0.6f - 0.25f * in;
        hook.zRot -= side * 0.5f;
        float flinch = Math.min(0.5f, Math.abs(pitch) * 1.4f);
        eyeL.xRot += flinch + j[Joints.HEAD_PITCH] * 0.8f * k;
        eyeR.xRot += flinch + j[Joints.HEAD_PITCH] * 0.8f * k;
        eyeL.zRot += j[Joints.HEAD_YAW] * 0.6f * k;
        eyeR.zRot += j[Joints.HEAD_YAW] * 0.6f * k;
        for (int i = 0; i < 6; i++) {
            float s = i < 3 ? 1 : -1, bent = Mth.clamp(in * 0.45f + Math.max(0, s * tilt), 0, 0.6f);
            legs[i].xRot -= lean * 0.9f;
            legs[i].zRot += -tilt * 0.8f + s * bent * 0.7f; // o joelho sobe e a canela fecha: o pé não acompanha o corpo que desce
            shins[i].zRot -= s * bent * 0.8f;
        }
    }

    /**
     * 0.10.24: o golpe no Badalo. É um sino: a pancada o balança e dobra os joelhos sob o bronze; a estocada passa por ele e quem dança é o badalo lá dentro,
     * de frente para trás. A corda e o contrapeso chegam depois, e os pés continuam onde estavam.
     */
    private void bell(T e, float pt) {
        float[] j = Joints.of(e, pt);
        if (j == null) return;
        if (bell == null) {
            hub = root.getChild("raiz").getChild("corpo");
            bell = hub.getChild("sino");
            clapper = bell.getChild("badalo");
            crown = hub.getChild("coroa");
            rope = hub.getChild("braco_corda");
            weight = rope.getChild("contrapeso");
            legs = new ModelPart[]{hub.getChild("coxa_d"), hub.getChild("coxa_e")};
            shins = new ModelPart[]{legs[0].getChild("canela_d"), legs[1].getChild("canela_e")};
            feet = new ModelPart[]{shins[0].getChild("pe_d"), shins[1].getChild("pe_e")};
        }
        float k = give(e), in = Math.max(0, j[Joints.PRESS] * k), roll = j[Joints.ROLL] * k, pitch = j[Joints.PITCH] * k, back = j[Joints.LIMB_PITCH] * k, side = j[Joints.LIMB_ROLL] * k;
        float lean = pitch * 0.25f, tilt = roll * 0.3f;
        hub.xRot += lean;
        hub.zRot += tilt;
        bell.yRot += j[Joints.TWIST] * 0.5f * k;
        bell.xRot += pitch * 0.35f;
        bell.zRot += roll * 0.6f;
        clapper.xRot += back * 1.5f - pitch * 0.9f;
        clapper.zRot += side * 1.5f - roll * 0.6f;
        crown.xRot += j[Joints.HEAD_PITCH] * 0.5f * k;
        crown.zRot += side * 0.4f;
        rope.xRot += back * 0.6f;
        rope.zRot += side * 0.6f;
        weight.xRot += back * 0.8f;
        weight.zRot += side * 0.8f;
        if (e.state() == Fera.BROKEN) return; // ajoelhado, as pernas são da pose dele e das travas
        for (int i = 0; i < 2; i++) {
            float bent = Mth.clamp(in * 0.28f + Math.max(0, i == 0 ? tilt : -tilt), 0, 0.4f);
            legs[i].xRot -= lean + bent;
            legs[i].zRot -= tilt;
            shins[i].xRot += 2 * bent;
            feet[i].xRot -= bent;
        }
        hub.y += 72 * (1 - Mth.cos(Mth.clamp(in * 0.28f, 0, 0.4f))); // a altura que os joelhos dobrados perdem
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
