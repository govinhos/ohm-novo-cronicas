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
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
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
    public record Moves(AnimationDefinition breathe, AnimationDefinition walk, AnimationDefinition broken, AnimationDefinition opened, AnimationDefinition death, float stride, Second second, AnimationDefinition... blows) {}

    /**
     * 0.10.26 (045): o que só existe na segunda fase. {@code turn} é a transformação, {@code stance} a postura que fica por baixo de tudo dali em diante, e
     * {@code docked} uma abertura ganha no meio dela (nulo: a de sempre).
     */
    public record Second(AnimationDefinition turn, AnimationDefinition stance, AnimationDefinition docked) {}

    private final ModelPart root;
    private final Moves m;
    private final Vector3f cache = new Vector3f();
    private final Blend blend;

    public ColossoModel(ModelPart root, Moves moves) {
        this.root = root;
        blend = new Blend(root);
        m = moves;
    }

    @Override public ModelPart root() { return root; }

    @Override
    public void setupAnim(T e, float limb, float limbAmt, float age, float yawHead, float pitch) {
        pose(e, limb, limbAmt, age, yawHead, pitch);
        int fell = e.fallen();
        boolean blow = fell == 0 && (e.state() == Fera.PREP || e.state() == Fera.ACTIVE || e.state() == Fera.RECOVER);
        blend.pass(e.getId(), fell > 0 ? e.firm() && fell < Colosso.REEL ? -94 : -99 : e.state() == Fera.FINISHING ? e.finale(e.stateAge(age - e.tickCount)) == null ? -92 : -93 : blow ? e.attack() : e.exposed() ? -98 : e.state() == Fera.TURNING ? -97 : e.state() == Fera.ENTERING ? -95 : e instanceof com.ohm.entity.Iven i && i.flick(age - e.tickCount) >= 0 || e instanceof com.ohm.entity.Ezran z && z.changing(age - e.tickCount) >= 0 ? -96 : -1,
                !blow || e.state() == Fera.PREP ? Blend.PREP : e.state() == Fera.ACTIVE ? Blend.ACTIVE : Blend.RECOVER, age, e.state() == Fera.ACTIVE ? 1 : 4);
        if (fell > 0) return;
        float pt = age - e.tickCount, ahead = e.leanAhead(pt), aside = e.leanSide(pt);
        if (Math.abs(ahead) + Math.abs(aside) > 0.01f) { // 0.10.30: o corpo entra no passo rápido antes das patas
            ModelPart all = part(e instanceof com.ohm.entity.Iven ? "raiz_iven" : "raiz");
            float k = e instanceof Badalo ? 0.09f : 0.17f;
            all.xRot += ahead * k;
            all.zRot += aside * k;
        }
        switch (e) {
            case com.ohm.entity.Dorso d -> {
                boolean shed = PecasSoltas.shed(d, pt);
                part("placa_2").visible = part("placa_4").visible = !shed; // no chão, quem as desenha é PecasSoltas
                if (d.solid()) cede(e, pt);
            }
            case com.ohm.entity.QuebraRodas r -> { part("roda_solta").visible = r.peril() == 0; wheel(e, pt); }
            case Badalo b -> { bell(e, pt); hang(b, pt); }
            case com.ohm.entity.Iven i -> { part("veu_raiz").visible = i.peril() == 0 && i.later().quinta() == null; flutter(age); body(e, pt, "braco_esq"); }
            case com.ohm.entity.Ezran z -> { mantle(z, age, pt); body(e, pt, "braco_e"); }
            default -> { }
        }
    }

    private final java.util.Map<String, ModelPart> named = new java.util.HashMap<>();
    /** 0.10.30.1: peça que a malha não tem vira uma peça vazia e um aviso; um nome errado nunca mais fecha o jogo. */
    ModelPart part(String name) {
        return named.computeIfAbsent(name, n -> getAnyDescendantWithName(n).orElseGet(() -> {
            com.ohm.OhmMod.LOGGER.warn("[OHM] o modelo do chefe não tem a peça {}", n);
            return new ModelPart(java.util.List.of(), java.util.Map.of());
        }));
    }

    /** O sino solto: não atravessa o chão quando o corpo desce, corre pela faixa do pêndulo e deixa anotado onde a corrente começa e termina. */
    private void hang(Badalo b, float pt) {
        ModelPart body = part("corpo"), sino = part("sino");
        Vec3 pos = b.getPosition(pt);
        if (!b.late()) { Chains.drop(b.getId()); return; }
        boolean down = b.exposed();
        if (down) sino.y += 26; // de joelhos a corrente frouxa se recolhe
        float tall = 29 * Math.abs(Mth.cos(sino.xRot)) + 12 * Math.abs(Mth.sin(sino.xRot));
        sino.y = Math.min(sino.y, -body.y - tall - 1);
        double far = b.swing(pt) * 16 / b.size(), round = 0;
        if (b.attack() == Badalo.WHIRL) { // na revoada o bronze dá a volta por fora do corpo, com a frente do golpe
            float turned = b.state() == Fera.PREP ? 0 : b.state() == Fera.ACTIVE ? part(b.stateAge(pt), b.beat(Badalo.WHIRL).active()) : 1;
            round = Math.toRadians(-150 + 300 * turned);
        }
        Quaternionf turn = new Quaternionf().rotationZYX(body.zRot, body.yRot, body.xRot);
        if (far > 0) {
            Vector3f way = new Quaternionf(turn).conjugate().transform(new Vector3f((float) (-far * Math.sin(round)), 0, (float) (-far * Math.cos(round))));
            sino.x += way.x;
            sino.y += way.y;
            sino.z += way.z;
        }
        Vector3f tip = turn.transform(new Vector3f(sino.x, sino.y, sino.z)).add(body.x, body.y, body.z), top = new Vector3f(body.x, body.y - 6, body.z);
        Chains.hold(b.getId(), world(b, pos, pt, top), world(b, pos, pt, tip));
    }

    /** Ponto do modelo (filho de raiz) no mundo, pela mesma pilha do desenhista de seres vivos. */
    private static Vec3 world(Colosso e, Vec3 pos, float pt, Vector3f p) {
        double s = e.size() / 16.0, x = -p.x * s, y = (1.501 * 16 - 24 - p.y) * s, z = p.z * s, a = Math.toRadians(180 - Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot));
        return pos.add(x * Math.cos(a) + z * Math.sin(a), y, -x * Math.sin(a) + z * Math.cos(a));
    }

    /** O pano nunca para: uma onda curta que cresce para a ponta. */
    private void flutter(float age) {
        part("veu_raiz").zRot += 0.03f * Mth.sin(age * 0.17f);
        part("veu_meio").zRot += 0.07f * Mth.sin(age * 0.17f - 0.9f);
        part("veu_ponta").zRot += 0.11f * Mth.sin(age * 0.17f - 1.8f);
        part("veu_ponta").yRot += 0.06f * Mth.sin(age * 0.23f);
    }

    private static final String[] HEMS = {"frente", "tras", "d", "e", "fd", "fe", "td", "te"};

    /** 0.10.39: o manto de Ezran. O aro gira atrás da cabeça, a barra ondula com o vento dele e o núcleo do elemento em uso cresce; os outros se recolhem. */
    private void mantle(com.ohm.entity.Ezran z, float age, float pt) {
        part("raiz").visible = !z.gone(pt);
        boolean limp = z.exposed(), busy = z.busy();
        part("aro").zRot += limp ? 0.25f * Mth.sin(age * 0.05f) : age * (busy ? 0.11f : 0.03f);
        float wind = z.aloft() ? 1.7f : limp ? 0.4f : 1;
        for (int i = 0; i < HEMS.length; i++) {
            ModelPart p = part("barra_" + HEMS[i]);
            p.xRot += 0.07f * wind * Mth.sin(age * 0.13f + i * 0.8f);
            p.zRot += 0.05f * wind * Mth.sin(age * 0.11f + i * 1.3f);
        }
        // 0.10.41, vapor: a silhueta nunca está inteira. Cada pano some e volta no próprio tempo; a nuvem no lugar dele é de Ezran.tick
        boolean mist = z.robe() == com.ohm.entity.Ezran.MIST && !limp && z.fallen() == 0;
        for (int i = 0; i < HEMS.length; i++) part("barra_" + HEMS[i]).visible = !mist || Mth.sin(age * 0.09f + i * 2.3f) > 0.15f;
        part("capa3").visible = !mist;
        part("capuz_fim").visible = !mist || Mth.sin(age * 0.07f) > 0;
        part("manga_d").visible = !mist || Mth.sin(age * 0.11f + 1) > 0;
        part("manga_e").visible = !mist || Mth.sin(age * 0.11f + 3.4f) > 0;
        part("capa2").xRot += 0.05f * wind * Mth.sin(age * 0.12f - 0.8f);
        part("capa3").xRot += 0.09f * wind * Mth.sin(age * 0.12f - 1.7f);
        part("capuz_fim").xRot += 0.05f * wind * Mth.sin(age * 0.15f);
        int r = z.robe();
        for (int i = 0; i < 4; i++) {
            boolean lit = com.ohm.entity.Ezran.holds(r, i);
            ModelPart p = part("nucleo_" + i);
            float k = lit ? 1.35f + 0.12f * Mth.sin(age * 0.3f + i) + (busy ? 0.25f : 0) : 0.55f;
            p.xScale = p.yScale = p.zScale = k;
            p.yRot += age * (lit ? 0.12f : 0.03f);
            p.y += Mth.sin(age * 0.09f + i * 1.6f) * (lit ? 1.4f : 0.5f);
        }
    }

    /** Corpo de gente que apanha: o tronco cede, a cabeça chega depois e o braço livre abre. As pernas ficam onde o movimento as pôs. */
    private void body(T e, float pt, String free) {
        float[] j = Joints.of(e, pt);
        if (j == null) return;
        float k = give(e);
        ModelPart trunk = part("tronco"), head = part("cabeca"), arm = part(free);
        trunk.xRot += j[Joints.PITCH] * 0.7f * k;
        trunk.yRot += j[Joints.TWIST] * 0.7f * k;
        trunk.zRot += j[Joints.ROLL] * 0.6f * k;
        head.xRot += j[Joints.HEAD_PITCH] * 0.7f * k;
        head.yRot += j[Joints.HEAD_YAW] * 0.6f * k;
        arm.xRot += j[Joints.LIMB_PITCH] * 0.7f * k;
        arm.zRot -= Math.abs(j[Joints.LIMB_ROLL]) * 0.5f * k;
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
            legs[i].zRot += -tilt * 0.8f + s * bent * 0.55f; // o joelho sobe e a canela fecha: o pé não acompanha o corpo que desce
            shins[i].zRot -= s * bent * 0.35f; // 0.10.29: canela comprida, dobra menos para o mesmo pé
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
        if (e.fallen() > 0) {
            float fell = e.fallen() + pt - 1, from = e.firm() ? Colosso.REEL : 0;
            if (fell < from) { held(m.broken, fell, 400); at(m.breathe, fell / 7f); } // chefe: primeiro resiste
            else at(m.death, Mth.clamp((fell - from) / (Colosso.FALL - 6f), 0, 1) * m.death.lengthInSeconds());
            return;
        }
        Second two = m.second;
        if (two != null && e.state() == Fera.TURNING) { at(m.breathe, age / 20f); turn(e, two, t); detail(e, age); return; }
        if (e.state() == Fera.ENTERING) {
            float[] go = e.entry(t);
            if (e instanceof com.ohm.entity.Iven i && i.stroll(pt) > 0) { // chega andando
                KeyframeAnimations.animate(this, m.breathe, (long) (age * 50), 0.2f, cache);
                animateWalk(m.walk, i.strolled(pt) * 4, Math.min(1, i.stroll(pt) * 4), m.stride, 2.5f);
                return;
            }
            at(m.breathe, age / 20f);
            if (go != null) stroke(e, (int) go[0], (int) go[1], Mth.clamp(go[2], 0, 1));
            detail(e, age);
            return;
        }
        if (e.state() == Fera.FINISHING) { // o golpe que encerra a luta: anda até a pessoa, arma, segura e bate
            float[] go = e.finale(t);
            if (go == null) { at(m.breathe, age / 20f); animateWalk(m.walk, limb, limbAmt, m.stride, 2.5f); }
            else stroke(e, (int) go[0], (int) go[1], Mth.clamp(go[2], 0, 1));
            detail(e, age);
            return;
        }
        if (two != null && two.stance != null && e.late() && !e.exposed() && !e.posed()) at(two.stance, age / 20f);
        if (a > 0 && a <= m.blows.length && (e.state() == Fera.PREP || e.state() == Fera.ACTIVE || e.state() == Fera.RECOVER)) {
            Blow.Beat drawn = Creatures.original(e.species().id()).beat(a, 0), now = e.beat(a);
            float prep = drawn.prep(), hit = prep + drawn.active();
            at(m.blows[a - 1], switch (e.state()) {
                case Fera.PREP -> prep * (e.poised(a) ? DevoradorModel.poise(part(t, now.prep())) : part(t, now.prep()));
                case Fera.ACTIVE -> prep + drawn.active() * part(t, now.active());
                default -> hit + drawn.recover() * part(t, now.recover());
            } / 20f);
            if (e.rushing() && !e.posed()) animateWalk(m.walk, limb, limbAmt, m.stride, 2.5f);
            detail(e, age);
            return;
        }
        if (e.exposed()) {
            boolean own = e.state() == Fera.STUNNED && e.span() > 0;
            held(own && two != null && two.docked != null && e.brief() && e.span() < 60 ? two.docked : own ? m.opened : m.broken, t, e.state() == Fera.BROKEN ? e.breakTicks() : e.daze());
            if (!e.posed()) at(m.breathe, age / 20f);
            detail(e, age);
            return;
        }
        if (e.posed()) { // corpo inteiro em cada movimento: um cede lugar ao outro, sem somar
            float flick = e instanceof com.ohm.entity.Iven i ? i.flick(pt) : -1, gait = Math.min(limbAmt * 2.5f, 1);
            if (e instanceof com.ohm.entity.Ezran z && z.changing(pt) >= 0) { at(com.ohm.client.render.bb.EzranChefe.MUDA, z.changing(pt) / 20f); return; }
            if (flick >= 0) { at(com.ohm.client.render.bb.IvenChefe.CORTA, flick / 20f); return; }
            KeyframeAnimations.animate(this, e.late() && two != null && two.stance != null ? two.stance : m.breathe, (long) (age * 50), 1 - gait, cache);
            animateWalk(m.walk, limb, limbAmt, m.stride, 2.5f);
            return;
        }
        at(m.breathe, age / 20f);
        animateWalk(m.walk, limb, limbAmt, m.stride, 2.5f);
        detail(e, age);
    }

    /** 0.10.31: a transformação e, depois dela, a bravata com o gesto da resposta curta; no fim o corpo já está na postura nova. */
    private void turn(T e, Second two, float t) {
        if (two.turn == null) { kneel(e, t); return; }
        int own = Colosso.SHIFT, all = e.turnTicks();
        if (all <= own || t < own) { at(two.turn, part(t, Math.min(own, all)) * two.turn.lengthInSeconds()); return; }
        if (!e.posed()) at(two.stance, (e.tickCount + t - (int) t) / 20f);
        int a = e.flaunt();
        float k = part(t - own, all - own);
        if (a > 0 && a <= m.blows.length) stroke(e, a, k < 0.35f ? 0 : k < 0.5f ? 1 : 2, k < 0.35f ? k / 0.35f : k < 0.5f ? (k - 0.35f) / 0.15f : (k - 0.5f) / 0.5f);
    }

    /** 0.10.32: Iven baixa o joelho com o movimento da rendição, fica, volta pelo mesmo caminho e responde com o sabre. */
    private void kneel(T e, float t) {
        float all = e.turnTicks(), own = all - 26, k = t / own, down = Mth.clamp(k < 0.3f ? k / 0.3f : k < 0.72f ? 1 : (1 - k) / 0.28f, 0, 1);
        if (t < own) { at(m.death, down * down * (3 - 2 * down) * m.death.lengthInSeconds() * 0.75f); return; }
        k = part(t - own, 26);
        stroke(e, com.ohm.entity.Iven.REBUFF, k < 0.45f ? 0 : k < 0.58f ? 1 : 2, k < 0.45f ? k / 0.45f : k < 0.58f ? (k - 0.45f) / 0.13f : (k - 0.58f) / 0.42f);
    }

    /** A pose da Quinta, no mesmo corpo: chamada depois de o Iven ser desenhado, antes do próximo {@link #pose}. */
    void ghost(int a, int stage, float k) {
        root.getAllParts().forEach(ModelPart::resetPose);
        beat(Creatures.IVEN, a, stage, Mth.clamp(k, 0, 1));
        part("veu_raiz").visible = false;
        part("contratempo").visible = true;
    }

    /** Um trecho de um golpe fora da luta: 0 preparo, 1 contato, 2 volta. */
    private void stroke(T e, int a, int stage, float k) { beat(e.species().id(), a, stage, k); }
    private void beat(String id, int a, int stage, float k) {
        Blow.Beat b = Creatures.original(id).beat(a, 0);
        at(m.blows[a - 1], (stage == 0 ? b.prep() * k : stage == 1 ? b.prep() + b.active() * k : b.prep() + b.active() + b.recover() * k) / 20f);
    }

    /** Queda e volta no tempo desenhado, com a pose segura no meio: abertura longa não vira câmera lenta. */
    private void held(AnimationDefinition d, float t, float of) {
        float len = d.lengthInSeconds() * 20, back = 8;
        at(d, (of <= len ? part(t, of) * len : Math.max(Math.min(t, len - back), len - (of - t))) / 20f);
    }

    /** As ferragens do Badalo: solta, ela pende aberta para sempre; ajoelhado, as que ainda podem ser escolhidas pulsam. */
    private void detail(T e, float age) {
        if (!(e instanceof Badalo b)) return;
        for (int k = 0; k < 2; k++) {
            int side = k == 0 ? Badalo.RIGHT : Badalo.LEFT;
            ModelPart p = part(k == 0 ? "trava_d" : "trava_e");
            boolean freed = b.freed(side);
            if (freed) { p.xRot += 2.2f + 0.08f * Mth.sin(age * 0.21f + k); p.y += 2.5f; p.zRot += k == 0 ? 0.5f : -0.5f; }
            p.xScale = p.yScale = p.zScale = b.lit(side) ? 1.35f + 0.2f * Mth.sin(age * 0.4f) : 1;
        }
    }

    private static float part(float t, float of) { return Mth.clamp(t / Math.max(1, of), 0, 1); }
    private void at(AnimationDefinition d, float seconds) { KeyframeAnimations.animate(this, d, (long) (seconds * 1000), 1, cache); }
}
