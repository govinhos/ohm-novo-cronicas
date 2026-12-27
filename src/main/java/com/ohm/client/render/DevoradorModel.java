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
import com.ohm.client.render.art.Mat;
import com.ohm.client.render.bb.DevoradorChefe;

/**
 * Devorador de Ecos (doc 03/25): organismo alterado de seis membros, placas minerais nas
 * costas, pescoço longo com órgão regenerativo exposto (pulsa) e mandíbula pesada.
 */
public class DevoradorModel extends HierarchicalModel<Devorador> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OhmMod.id("devorador_ecos"), "main");
    private final ModelPart root, body, neck, head, jaw, organ;
    private final ModelPart[] legs = new ModelPart[6], shins = new ModelPart[6];

    private final ModelPart jawR, discL, discR;
    private float phaseAt = -1;
    private boolean phaseSeen;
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
        discL = head.getChild("disc_l");
        discR = head.getChild("disc_r");
        for (int i = 0; i < 6; i++) {
            legs[i] = root.getChild("leg" + i);
            shins[i] = legs[i].getChild("shin");
        }
    }

    /**
     * 0.6.0 — modelo novo sobre o atlas de materiais (client/render/art/Mat, devorador_ecos.png 512x256).
     * Anatomia: tórax largo e baixo, dorso alto em placas minerais irregulares com cristais incrustados,
     * abdômen em três anéis; pescoço com membrana pulsante sob três placas; cabeça em cunha com crista,
     * maxilar dividido com dentes voltados para dentro e dois discos sensoriais grandes.
     * Seis membros: dianteiras assimétricas de escavação (a esquerda menor), centrais em arco, traseiras
     * dobradas como molas. Terra acumulada nas articulações e argila nas extremidades.
     * Coordenadas do Minecraft (y para baixo), mesma árvore de nomes que as animações usam.
     */
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        Mat m = new Mat("v");
        // Tórax (raiz do corpo), barriga de anéis e o dorso alto.
        PartDefinition body = Mat.named(r, "body", Mat.BASALT, 0, -11, 2, 0, 0, 0, -15, -8, -20, 30, 16, 18);
        m.box(body, Mat.INNER, -12, 7.5f, -18, 24, 1.5f, 14);
        for (int i = 0; i < 3; i++) m.box(body, Mat.EARTH, -13 + i, 6.5f, -17 + i * 5, 26 - 2 * i, 2, 3);
        PartDefinition hump = Mat.named(body, "hump", Mat.BASALT, 0, 2, -4, -0.08f, 0, 0, -12, -14, 0, 24, 14, 16);
        m.box(hump, Mat.EARTH, -12.4f, -2, 1, 24.8f, 2.4f, 14);
        // Abdômen em três anéis que diminuem, bordas de argila.
        PartDefinition ab = Mat.named(body, "abdomen", Mat.BASALT, 0, 1, 11, 0.25f, 0, 0, -9, -6, 0, 18, 12, 6);
        m.box(ab, Mat.BASALT, -7.5f, -5, 5.5f, 15, 10, 5);
        m.box(ab, Mat.BASALT, -5.5f, -4, 10, 11, 8, 4);
        m.box(ab, Mat.CLAY, -9.3f, -6.3f, 5.2f, 18.6f, 1.2f, 1);
        m.box(ab, Mat.CLAY, -7.8f, -5.3f, 9.8f, 15.6f, 1.2f, 1);
        m.box(ab, Mat.FLINT, -1.5f, -3, 13.5f, 3, 5, 3);
        // Placas dorsais: três grandes (nomeadas; a do meio cai na fase 2) e quatro menores, irregulares.
        float[] pz = {-14, -3, 8};
        float[] py = {-8, -13, -12};
        for (int i = 0; i < 3; i++) {
            PartDefinition plate = Mat.named(body, "plate" + i, Mat.BASALT_PLATE, 0, py[i], pz[i], -0.22f + 0.1f * i, 0, (i - 1) * 0.04f,
                    -11 + i, -4, -5, 22 - i, 4, 10);
            m.rot(plate, Mat.BASALT_PLATE, -6, -4, 0, 0.1f, 0, -0.35f, -1.5f, -7, -1.5f, 3, 7, 3);
            m.rot(plate, Mat.BASALT_PLATE, 6, -4, 0, -0.1f, 0, 0.3f, -1.2f, -5.5f, -1.2f, 2.4f, 5.5f, 2.4f);
            m.rot(plate, Mat.CRYSTAL, 2 - 3 * i, -4, -2 + i, 0.3f, 0.4f, 0.2f, -0.6f, -3, -0.6f, 1.2f, 3, 1.2f);
            m.box(plate, Mat.EARTH, -10 + i, -0.5f, 4.6f, 20 - i, 1, 1);
        }
        float[][] small = {{-13, -6, -9, 0.4f}, {13, -6, -7, -0.4f}, {-11, -12, 2, 0.3f}, {11, -11, 4, -0.35f}};
        for (float[] sp : small) {
            m.rot(body, Mat.BASALT_PLATE, sp[0], sp[1], sp[2], -0.15f, 0, sp[3], -4, -2, -4, 8, 2.5f, 8);
        }
        // Fragmentos minerais incrustados (sílex e cristal).
        float[][] frag = {{-14, -3, -12}, {14, -1, -16}, {-9, -9, 6}, {8, -14, 0}, {0, -16, 5}, {12, -4, 10}};
        for (int i = 0; i < frag.length; i++) {
            float[] f = frag[i];
            m.rot(body, i % 2 == 0 ? Mat.FLINT : Mat.CRYSTAL, f[0], f[1], f[2], 0.3f * i, 0.5f * i, 0.4f - 0.2f * i,
                    -0.8f, -2.5f, -0.8f, 1.6f, 2.5f, 1.6f);
        }
        // Pescoço arqueado; membrana de garganta (órgão) com três placas que se afastam.
        PartDefinition neck = Mat.named(body, "neck", Mat.BASALT, 0, -2, -19, 0.3f, 0, 0, -5, -5, -14, 10, 10, 14);
        m.box(neck, Mat.BASALT_PLATE, -5.5f, -6, -13, 11, 2, 12);
        m.box(neck, Mat.EARTH, -5.2f, 3.8f, -1.5f, 10.4f, 1.4f, 2);
        Mat.named(neck, "organ", Mat.MEMBRANE, 0, 5, -1, 0, 0, 0, -3.5f, -2, -10, 7, 4.5f, 8.5f);
        for (int i = 0; i < 3; i++) {
            Mat.named(neck, "throat" + i, Mat.BASALT_PLATE, 0, 6, -10 + i * 3.5f, 0, 0, 0, -4, 0, -2, 8, 2, 4);
        }
        // Cabeça: crânio, crista, focinho estreito, maxilar bipartido e discos sensoriais.
        PartDefinition head = Mat.named(neck, "head", Mat.BASALT, 0, 0, -13, -0.2f, 0, 0, -7, -5, -10, 14, 10, 10);
        m.box(head, Mat.BASALT, -5, -3, -18, 10, 6, 8);
        m.box(head, Mat.BASALT_PLATE, -6, -6.5f, -11, 12, 2, 9);              // crista
        m.rot(head, Mat.BASALT_PLATE, 0, -6.5f, -2, -0.5f, 0, 0, -3, -4, -1, 6, 4, 3);
        m.box(head, Mat.DISC, -4.5f, -1.5f, -18.2f, 2.2f, 1, 0.3f);           // fendas de ressonância
        m.box(head, Mat.DISC, 2.3f, -1.5f, -18.2f, 2.2f, 1, 0.3f);
        for (int i = 0; i < 4; i++) m.box(head, Mat.IVORY, -4.4f + i * 2.4f, 2.6f, -17.6f, 1.2f, 1.6f, 1.2f);   // dentes de cima
        PartDefinition jaw = Mat.named(head, "jaw", Mat.BASALT, 0, 4, -4, 0, 0, 0, -6, 0, -12, 6, 3, 12);
        PartDefinition jawR = Mat.named(head, "jaw_r", Mat.BASALT, 0, 4, -4, 0, 0, 0, 0, 0, -12, 6, 3, 12);
        for (PartDefinition jw : new PartDefinition[] {jaw, jawR}) {
            boolean left = jw == jaw;
            float x0 = left ? -5 : 1;
            for (int i = 0; i < 3; i++) m.box(jw, Mat.IVORY, x0 + (left ? 3.4f : 0.6f) - i * (left ? 0 : 0), -1.4f, -11 + i * 3, 1, 1.6f, 1);
            m.rot(jw, Mat.IVORY, left ? -5.5f : 5.5f, 1, -12, -0.4f, 0, left ? 0.3f : -0.3f, -0.6f, -3, -0.6f, 1.2f, 3.5f, 1.2f);   // presa
            m.box(jw, Mat.CLAY, x0, 2.6f, -12, 5, 0.6f, 12);
        }
        for (int s = -1; s <= 1; s += 2) {
            PartDefinition disc = Mat.named(head, s < 0 ? "disc_r" : "disc_l", Mat.BASALT_PLATE, s * 7, -0.5f, -3, 0, s * -0.3f, 0,
                    s < 0 ? -1.2f : 0, -4, -4, 1.2f, 8, 8);
            m.box(disc, Mat.DISC, s < 0 ? -1.6f : 1.0f, -3, -3, 0.6f, 6, 6);
        }
        // Patas.
        float[] lz = {-14, -1, 10};
        for (int i = 0; i < 6; i++) {
            boolean left = i < 3;
            int pair = i % 3;
            float sx = left ? 14 : -14;
            float big = pair == 0 ? (left ? 0.85f : 1.15f) : 1f;      // dianteiras assimétricas
            float spread = pair == 1 ? 0.75f : pair == 2 ? 0.35f : 0.45f;
            float uw = pair == 0 ? 8 * big : 6;
            PartDefinition leg = Mat.named(r, "leg" + i, Mat.BASALT, sx, pair == 2 ? -8 : -6, lz[pair] + 2, pair == 2 ? 0.5f : 0, 0,
                    left ? -spread : spread, -uw / 2, -2, -uw / 2, uw, 14, uw);
            m.box(leg, Mat.BASALT_PLATE, -uw / 2 - 0.6f, -3, -uw / 2 - 0.6f, uw + 1.2f, 4, uw + 1.2f);        // ombreira
            m.box(leg, Mat.EARTH, -uw / 2 + 0.5f, 10.5f, -uw / 2 + 0.5f, uw - 1, 2, uw - 1);                   // terra na junta
            float sw = pair == 0 ? 5.5f * big : 5;
            PartDefinition shin = Mat.named(leg, "shin", Mat.BASALT, 0, 11, 0, pair == 2 ? -0.9f : 0, 0, left ? 0.6f : -0.6f,
                    -sw / 2, 0, -sw / 2, sw, 15 * (pair == 0 ? big : 1), sw);
            m.box(shin, Mat.CLAY, -sw / 2 - 0.2f, 11 * (pair == 0 ? big : 1), -sw / 2 - 0.2f, sw + 0.4f, 4, sw + 0.4f);
            if (pair == 0) {
                // Garras de escavação: dois ganchos de sílex, uma lâmina interna e uma unha de pá.
                float hook = (left ? 5 : 8) * big;
                m.rot(shin, Mat.FLINT, -1.6f, 15 * big - 1, -2, -0.5f, 0, 0, -1.1f, 0, -1.1f, 2.2f, hook, 2.2f);
                m.rot(shin, Mat.FLINT, 1.6f, 15 * big - 1, -2, -0.45f, 0, 0.1f, -1.1f, 0, -1.1f, 2.2f, hook - 1, 2.2f);
                m.rot(shin, Mat.IVORY, -1.6f, 15 * big + hook - 2, -2 - hook * 0.45f, -1.1f, 0, 0, -0.7f, 0, -0.7f, 1.4f, 2.4f, 1.4f);
                m.rot(shin, Mat.IVORY, 1.6f, 15 * big + hook - 3, -2 - hook * 0.4f, -1.1f, 0, 0, -0.7f, 0, -0.7f, 1.4f, 2.2f, 1.4f);
                m.rot(shin, Mat.FLINT, left ? 2.8f : -2.8f, 8, 0, 0, 0, left ? 0.25f : -0.25f, -0.5f, 0, -2.2f, 1, 6.5f, 4.4f);
                m.rot(shin, Mat.BASALT_PLATE, 0, 15 * big - 2, 0, 0.6f, 0, 0, -sw / 2, 0, -1, sw, 4, 2.5f);
            } else {
                // Pé: três dedos de pedra com terra.
                for (int t = -1; t <= 1; t++) {
                    m.rot(shin, Mat.FLINT, t * 1.6f, 14.5f, -0.5f, -0.6f, t * 0.4f, 0, -0.6f, 0, -0.6f, 1.2f, 3.2f, 1.2f);
                }
            }
        }
        return LayerDefinition.create(mesh, 512, 256);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Devorador e, float limb, float limbAmt, float ageInTicks, float yawHead, float pitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        organ.xScale = organ.yScale = organ.zScale = 1; // a escala não faz parte da pose inicial
        discL.xScale = discL.yScale = discL.zScale = discR.xScale = discR.yScale = discR.zScale = 1;
        float a = e.age() + (ageInTicks - e.tickCount);
        float breathe = Mth.sin(ageInTicks * 0.06f);
        body.y += breathe * 0.8f;
        neck.xRot += breathe * 0.04f;
        organ.y += Math.max(0, Mth.sin(ageInTicks * 0.2f)) * 0.6f;
        if (e.stage() == 2) {
            // 0.7.1 (doc 016): Desespero. Órgão inchado e mais à mostra, respiração curta e tremor de raiva no tórax.
            float pulse = 1.2f + 0.12f * Mth.sin(ageInTicks * 0.5f);
            organ.xScale = organ.yScale = organ.zScale = pulse;
            organ.z -= 0.8f;
            body.zRot += Mth.sin(ageInTicks * 1.7f) * 0.025f;
            neck.xRot -= 0.08f + Mth.sin(ageInTicks * 0.9f) * 0.05f;
            jaw.xRot += 0.12f + Math.max(0, Mth.sin(ageInTicks * 0.45f)) * 0.15f;
        }
        if (e.state() == Devorador.INTRO) intro(a, ageInTicks, limb, limbAmt);
        float roar = bell(a, Devorador.ROAR_AT - 4, Devorador.ROAR_AT + 22);
        neck.xRot -= 0.75f * roar;
        head.xRot -= 0.4f * roar;
        jaw.xRot += 0.9f * roar + Mth.sin(ageInTicks * 1.3f) * 0.05f * roar;
        if (roar > 0) {
            organ.xScale = organ.yScale = organ.zScale = Math.max(organ.xScale, 1 + 0.45f * roar);
            openThroat(roar);
        }
        if (a > Devorador.INTRO_END) {
            head.yRot = Mth.sin(ageInTicks * 0.03f) * 0.25f;
            jaw.xRot += 0.15f + Mth.sin(ageInTicks * 0.1f) * 0.1f;
        }
        // Abaixo de meia vida uma placa do dorso se solta (fica no chão como sinal da fase 2).
        plates[1].visible = !e.phase2();
        fight(e, limb, limbAmt, ageInTicks);
        listen(e, ageInTicks, limbAmt);
        phaseTransition(e, ageInTicks);
        cede(e, ageInTicks - e.tickCount);
        death(e, ageInTicks);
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
        // Doc 006. 2–4 s: um gancho de cada lado sobe, crava e TRAVA no ponto de contato (sem tremer).
        float ca = Mth.clamp((a - Devorador.HOOK_A + 6) / 6f, 0, 1), cb = Mth.clamp((a - Devorador.HOOK_B + 6) / 6f, 0, 1);
        float lockA = a >= Devorador.HOOK_A ? 0.55f : 0, lockB = a >= Devorador.HOOK_B ? 0.55f : 0;
        legs[0].xRot = -2.3f * ca + lockA;
        legs[3].xRot = -2.3f * cb + lockB;
        shins[0].xRot = a >= Devorador.HOOK_A ? -0.8f : 0;
        shins[3].xRot = a >= Devorador.HOOK_B ? -0.8f : 0;
        neck.xRot = -0.45f;
        jaw.xRot = 0.18f;
        if (a >= Devorador.HOOKS_END) {
            // 4–6 s: os ganchos seguram enquanto o corpo torce; os outros quatro membros empurram as lajes.
            float k = Mth.clamp((a - Devorador.HOOKS_END) / (float) (Devorador.EMERGE - Devorador.HOOKS_END), 0, 1);
            float twist = Mth.sin(k * Mth.PI);
            legs[0].xRot = legs[3].xRot = Mth.lerp(k, -1.75f, -0.15f);
            shins[0].xRot = shins[3].xRot = -0.8f * (1 - k);
            body.xRot = -0.35f * (1 - k);
            body.zRot = 0.22f * twist * Mth.sin(a * 0.25f);
            body.yRot = 0.18f * twist;
            for (int i : new int[] {1, 2, 4, 5}) {
                legs[i].xRot += 0.7f * twist * (i % 2 == 0 ? Mth.sin(a * 0.4f) : -Mth.sin(a * 0.4f));
                legs[i].zRot *= 1 + 0.5f * twist;
            }
            neck.xRot = Mth.lerp(k, -0.45f, -0.1f);
        }
        if (a >= Devorador.EMERGE && a < Devorador.EMERGE + 14) {
            // 6 s: o peso assenta nos seis apoios.
            float give = bell(a, Devorador.EMERGE, Devorador.EMERGE + 14);
            body.y += 2.5f * give;
            for (ModelPart l : legs) l.zRot *= 1 + 0.35f * give;
        }
        if (a >= Devorador.EMERGE + 8 && a < Devorador.ROAR_AT) {
            // A garganta infla antes do rugido (o órgão cresce devagar).
            float k = (a - Devorador.EMERGE - 8) / (float) (Devorador.ROAR_AT - Devorador.EMERGE - 8);
            organ.xScale = organ.yScale = organ.zScale = 1 + 0.35f * k;
            neck.xRot -= 0.2f * k;
        }
        if (a >= 150) {
            // Baixa a cabeça e vem: passos em tripé.
            float k = Mth.clamp((a - 150) / 10f, 0, 1);
            neck.xRot += 0.3f * k;
            gait(limb, limbAmt);
        }
    }

    /**
     * Escuta (0.6.0): parado, ele congela, abre os discos sensoriais e inclina a cabeça para o lado do som;
     * os discos tremem como membranas. Andando, o corpo pesa: abaixa e balança de um lado para o outro.
     */
    private void listen(Devorador e, float t, float limbAmt) {
        int st = e.state();
        if (st == Devorador.INTRO || e.isDeadOrDying()) return;
        float still = Mth.clamp(1 - limbAmt * 3, 0, 1);
        if (st == Devorador.WAIT || st == Devorador.CHASE || st == Devorador.RECOVER) {
            float cyc = Mth.sin(t * 0.045f);
            float listening = still * Mth.clamp((cyc - 0.2f) * 2, 0, 1);
            head.zRot += 0.28f * listening * Mth.sin(t * 0.011f + 1);
            neck.xRot -= 0.12f * listening;
            discL.yRot -= 0.5f * listening;
            discR.yRot += 0.5f * listening;
            discL.zRot = discR.zRot = Mth.sin(t * 2.1f) * 0.05f * listening;
            body.y += 0.6f * listening;
        }
        // Caminhada pesada: o peso passa de um tripé para o outro.
        float walk = Math.min(1, limbAmt * 2);
        body.zRot += Mth.sin(e.walkAnimation.position() * 0.5f) * 0.06f * walk;
        body.y += Math.abs(Mth.cos(e.walkAnimation.position() * 0.5f)) * 1.2f * walk;
        neck.xRot += Mth.sin(e.walkAnimation.position() * 1.0f) * 0.05f * walk;
    }

    /** Transição de fase: ao perder a placa ele se curva de dor, estremece e volta mais baixo e aberto. */
    private void phaseTransition(Devorador e, float t) {
        if (!e.phase2()) {
            phaseSeen = false;
            return;
        }
        if (!phaseSeen) {
            phaseSeen = true;
            phaseAt = t;
        }
        float k = t - phaseAt;
        // 0.6.5: os discos se abrem ANTES do rugido e ficam abertos (marca da fase 2).
        float discs = Mth.clamp(k / 10f, 0, 1);
        discL.zRot -= 0.5f * discs;
        discR.zRot += 0.5f * discs;
        discL.xScale = discR.xScale = discL.yScale = discR.yScale = 1 + 0.25f * discs;
        k -= 10;
        if (k >= 0 && k < 40) {
            float b = bell(k, 0, 40);
            body.xRot += 0.25f * b;
            body.zRot += Mth.sin(k * 1.9f) * 0.05f * b;
            neck.xRot -= 0.6f * b;
            jaw.xRot += 0.7f * b;
            openThroat(b);
        }
        // Fase 2: postura mais baixa, patas dianteiras mais abertas.
        body.y += 1.2f;
        legs[0].zRot -= 0.12f;
        legs[3].zRot += 0.12f;
    }

    /** Morte: as patas cedem uma a uma, o tórax desaba e o pescoço cai de lado; a membrana apaga. */
    private void death(Devorador e, float t) {
        if (!e.isDeadOrDying()) return;
        float d = e.deathTime + (t - e.tickCount);
        float k = Mth.clamp(d / 18f, 0, 1);
        for (int i = 0; i < 6; i++) {
            float ki = Mth.clamp((d - i * 2) / 12f, 0, 1);
            legs[i].zRot *= 1 + 1.4f * ki;
            shins[i].xRot += 0.6f * ki;
        }
        body.y += 7 * k * k;
        body.zRot += 0.18f * k;
        neck.xRot += 0.55f * k;
        neck.yRot += 0.6f * k;
        head.zRot += 0.4f * k;
        jaw.xRot += 0.45f * k;
        organ.xScale = organ.yScale = organ.zScale = 1 - 0.35f * k;
    }

    /** Seis patas em dois tripés alternados: dianteira e traseira de um lado com a central do outro. */
    private void gait(float limb, float limbAmt) {
        for (int i = 0; i < 6; i++) {
            float ph = ((i % 3) % 2 == (i < 3 ? 0 : 1)) ? 0 : Mth.PI;
            legs[i].xRot += Mth.sin(limb * 0.5f + ph) * 0.55f * Math.min(1, limbAmt);
        }
    }

    private final org.joml.Vector3f chave = new org.joml.Vector3f();

    /** Nos movimentos do Blender cada canela tem número; no modelo todas se chamam "shin". */
    @Override
    public java.util.Optional<ModelPart> getAnyDescendantWithName(String name) {
        return name.startsWith("shin") && name.length() == 5 ? java.util.Optional.of(shins[name.charAt(4) - '0']) : super.getAnyDescendantWithName(name);
    }

    /** 0.10.26: os dois golpes da segunda boca, feitos no Blender. Cada trecho se estica até a duração em vigor, como nos colossos. */
    private void boca(Devorador e, int st, int atk, float t) {
        boolean mouth = atk == Devorador.MOUTH, p2 = e.phase2();
        var clip = mouth ? DevoradorChefe.BOCA_NO_CHAO : DevoradorChefe.COSTURA;
        float prep = mouth ? 24 : 34, hit = mouth ? 8 : 6;
        float at = switch (st) {
            case Devorador.WINDUP -> prep * Mth.clamp(t / Math.max(1, e.prepOf(atk, p2)), 0, 1);
            case Devorador.ACTIVE -> prep + hit * Mth.clamp(t / Math.max(1, e.activeOf(atk, p2)), 0, 1);
            default -> Math.min(clip.lengthInSeconds() * 20, prep + hit + t);
        };
        net.minecraft.client.animation.KeyframeAnimations.animate(this, clip, (long) (at * 50), 1, chave);
    }

    /** Poses da luta: cada ataque tem um anúncio legível antes do golpe (doc 20/33). */
    private void fight(Devorador e, float limb, float limbAmt, float ageInTicks) {
        int st = e.state();
        if (st == Devorador.INTRO) return;
        float t = e.stateTick() + (ageInTicks - e.tickCount);
        gait(limb, limbAmt);
        int atk = e.attack();
        float k;
        boolean p2 = e.phase2();
        if ((atk == Devorador.MOUTH || atk == Devorador.SEAM) && (st == Devorador.WINDUP || st == Devorador.ACTIVE || st == Devorador.RECOVER)) boca(e, st, atk, t);
        switch (st) {
            case Devorador.WINDUP -> {
                // 0.6.5 (doc 011 §2, pranchas gestos/devorador/luta): o aviso dura o mesmo que no servidor.
                // Antecipação (o peso vai para trás), carga e um tremor de esforço no fim: lê-se pela silhueta.
                float len = Math.max(1, e.prepOf(atk, p2));
                float u = Mth.clamp(t / len, 0, 1);
                k = ease(u);
                float strain = u > 0.75f ? Mth.sin(ageInTicks * 2.4f) * (u - 0.75f) * 0.25f : 0; // músculos no limite
                if (atk == Devorador.CLAW) {
                    // 0,9 s: o peso passa para o lado oposto, o gancho abre bem alto e o tórax torce.
                    legs[0].xRot -= 1.7f * k;
                    legs[0].zRot -= 0.45f * k;
                    shins[0].xRot += 0.9f * k;                 // gancho aberto
                    legs[3].xRot += 0.35f * k;                 // o ombro oposto cede e recebe a carga
                    legs[3].zRot *= 1 - 0.5f * k;
                    legs[4].xRot += 0.2f * k;
                    body.zRot -= 0.18f * k;                    // inclina para o lado de apoio
                    body.yRot += 0.22f * k;                    // torção do tórax: a ponta vai descrever o arco do dano
                    body.y += 1.6f * k;
                    neck.yRot += 0.3f * k;
                    neck.xRot += 0.15f * k;
                    legs[0].xRot += strain;
                } else if (atk == Devorador.HOOK) {
                    // 0.7.0 (doc 015 §2): gancho de eco. A pata oposta sobe por cima da cabeça e o gancho se curva para
                    // dentro (o golpe vem de cima, não varre): leitura diferente da garra antes mesmo do azul.
                    legs[3].xRot -= 2.1f * k;
                    legs[3].zRot += 0.55f * k;
                    shins[3].xRot += 1.3f * k;                 // gancho bem fechado
                    legs[0].xRot += 0.3f * k;                  // o outro lado firma o apoio
                    body.zRot += 0.2f * k;
                    body.xRot -= 0.12f * k;                    // o tórax sobe com a pata
                    body.y += 1.2f * k;
                    neck.yRot -= 0.25f * k;
                    neck.xRot -= 0.2f * k;
                    jaw.xRot += 0.2f * k;
                    legs[3].xRot += strain;
                } else if (atk == Devorador.CHARGE && e.drag()) {
                    // Arraste: UM gancho cravado, corpo inclinado, passada assimétrica (só o lado livre pisa).
                    body.y += 3.4f * k;
                    body.xRot -= 0.3f * k;
                    body.zRot += 0.22f * k;
                    neck.xRot += 0.35f * k;
                    neck.yRot -= 0.22f * k;
                    legs[0].xRot = 0.75f * k;                  // cravado à frente, fixo
                    shins[0].xRot = -0.6f * k;
                    legs[3].xRot -= 0.7f * k;                  // o outro dobrado junto ao peito
                    legs[1].xRot += Mth.sin(t * 0.7f) * 0.35f * k; // o lado livre pisa, inquieto
                    legs[4].xRot += Mth.sin(t * 0.7f + 2) * 0.35f * k;
                } else if (atk == Devorador.CHARGE) {
                    // Investida longa: dois ganchos no alto, garupa baixa, cabeça alinhada; duas passadas no lugar
                    // que ganham velocidade (a rota já está fixada).
                    body.y += 2.8f * k;
                    body.xRot -= 0.24f * k;
                    neck.xRot += 0.5f * k;
                    head.xRot -= 0.2f * k;
                    legs[0].xRot -= 1.25f * k;
                    legs[3].xRot -= 1.25f * k;
                    shins[0].xRot += 0.6f * k;
                    shins[3].xRot += 0.6f * k;
                    float stride = Mth.sin(t * (0.35f + 0.5f * u)) * 0.45f * k; // acelera
                    legs[2].xRot += stride;
                    legs[5].xRot -= stride;
                    legs[1].xRot -= stride * 0.6f;
                    legs[4].xRot += stride * 0.6f;
                } else if (atk == Devorador.ECHO) {
                    // Eco: as patas sobem uma depois da outra; a primeira batida (fim do aviso) marca o leque.
                    float a1 = ease(Mth.clamp(u * 2, 0, 1)), a2 = ease(Mth.clamp(u * 2 - 1, 0, 1));
                    legs[0].xRot -= 1.3f * a1 * (1 - a2);
                    legs[0].xRot += 0.5f * a2;                 // a primeira já desceu quando a segunda sobe
                    legs[3].xRot -= 1.8f * a2;
                    shins[3].xRot += 0.9f * a2;
                    body.zRot += 0.12f * (a2 - a1 * 0.5f);
                    body.y += 1.0f * k;
                    neck.xRot += 0.3f * k;
                } else if (atk == Devorador.PULSE) {
                    // Duas inspirações em sequência: a garganta expande, as patas se afastam, o peito comprime.
                    float in1 = bell(u, 0.05f, 0.45f), in2 = bell(u, 0.5f, 0.95f);
                    float breath = Math.max(in1, in2 * 1.25f);
                    neck.xRot -= 0.75f * k;
                    head.xRot -= 0.15f * k;
                    jaw.xRot += 0.35f * k + 0.3f * breath;
                    float sw = 1 + 0.35f * k + 0.45f * breath;
                    organ.xScale = organ.yScale = organ.zScale = sw;
                    openThroat(0.35f + 0.65f * breath);
                    body.y -= 0.8f * breath;                   // o tórax sobe ao puxar o ar
                    for (ModelPart l : legs) l.zRot *= 1 + 0.6f * k; // patas abertas: firma o chão
                    body.xRot += strain * 0.5f;
                }
            }
            case Devorador.ACTIVE -> {
                float len = Math.max(1, e.activeOf(atk, p2));
                float u = Mth.clamp(t / len, 0, 1);
                if (atk == Devorador.CLAW) {
                    // Contato: o gancho desce no mesmo arco do dano em ~3 ticks, com o tórax indo junto e um tranco.
                    float hit = ease(Mth.clamp(t / 3f, 0, 1));
                    legs[0].xRot += -1.7f + 2.7f * hit;
                    shins[0].xRot += 0.9f - 1.3f * hit;
                    body.yRot += 0.22f - 0.45f * hit;          // destorce: a ponta varre o arco
                    body.zRot += -0.18f + 0.1f * hit;
                    body.y += 1.6f - 2.4f * hit + bounce(t - 3) * 0.6f; // o peso cai no apoio
                    neck.yRot -= 0.25f * hit;
                } else if (atk == Devorador.HOOK) {
                    // Contato de cima para baixo em ~2 ticks; o corpo afunda junto e o gancho crava à frente.
                    float hit = ease(Mth.clamp(t / 2f, 0, 1));
                    legs[3].xRot += -2.1f + 3.0f * hit;
                    shins[3].xRot += 1.3f - 1.6f * hit;
                    legs[3].zRot += 0.55f - 0.6f * hit;
                    body.xRot += -0.12f + 0.3f * hit;
                    body.y += 1.2f - 2.6f * hit + bounce(t - 2) * 0.5f;
                    neck.xRot += 0.35f * hit;
                } else if (atk == Devorador.CHARGE) {
                    neck.xRot += 0.6f;
                    head.xRot -= 0.15f;
                    body.y += e.drag() ? 3.2f : 2.2f;
                    float cad = e.drag() ? 1.1f : 1.6f;        // a longa corre mais
                    for (int i = 0; i < 6; i++) {
                        if (e.drag() && (i == 0 || i == 3)) continue;
                        legs[i].xRot += Mth.sin(ageInTicks * cad + i * 1.3f) * 0.85f;
                    }
                    body.y += Math.abs(Mth.sin(ageInTicks * cad)) * 0.9f; // cada passada pesa
                    if (e.drag()) {
                        body.zRot += 0.2f;                     // ombro primeiro
                        legs[0].xRot = 0.75f;                  // o gancho continua cravado: risca o sulco
                        shins[0].xRot = -0.6f;
                        legs[3].xRot -= 0.7f;
                    } else {
                        legs[0].xRot -= 1.0f;
                        legs[3].xRot -= 1.0f;
                    }
                    if (u > 0.85f) {                           // freada com as traseiras
                        float b = (u - 0.85f) / 0.15f;
                        body.xRot += 0.2f * b;
                        legs[2].xRot -= 0.6f * b;
                        legs[5].xRot -= 0.6f * b;
                    }
                } else if (atk == Devorador.ECHO) {
                    // A segunda pata crava; o corpo espera a resposta do chão, tenso.
                    float slam = Mth.clamp(1 - t / 5f, 0, 1);
                    legs[3].xRot += 0.8f * slam;
                    body.y += 1.4f - 0.8f * slam + bounce(t) * 0.5f;
                    neck.xRot += 0.3f;
                    jaw.xRot += 0.2f;
                } else if (atk == Devorador.PULSE) {
                    // A onda parte no contato: o peito comprime de uma vez e o corpo afunda.
                    float c = ease(Mth.clamp(t / 2f, 0, 1));
                    body.y += 3.2f * c;
                    float sw = 1.9f - 1.0f * c;
                    organ.xScale = organ.yScale = organ.zScale = sw;
                    openThroat(1 - 0.5f * c);
                    jaw.xRot += 0.7f;
                    for (ModelPart l : legs) l.zRot *= 1.6f;
                }
            }
            case Devorador.RECOVER -> {
                float u = Mth.clamp(t / 20f, 0, 1);
                if (atk == Devorador.CLAW && e.exposed()) {
                    // Garra presa: o gancho fica cravado; o ombro puxa DUAS vezes antes de soltar. Flanco livre.
                    legs[0].xRot += 1.0f;
                    shins[0].xRot -= 0.4f;
                    float tug = bell(t, 4, 12) + bell(t, 16, 24);
                    body.z += 2.2f * tug;                      // o corpo é puxado para trás
                    body.yRot += 0.2f + 0.08f * tug;
                    body.zRot -= 0.12f;
                    neck.xRot -= 0.2f * tug;
                    jaw.xRot += 0.4f * tug;
                } else if (atk == Devorador.PULSE) {
                    // A garganta desce depois do esforço.
                    neck.xRot += 0.35f * (1 - u);
                    head.xRot += 0.25f * (1 - u);
                    openThroat(0.6f * (1 - u));
                    body.y += 1.5f * (1 - u);
                } else if (atk == Devorador.CHARGE) {
                    // Freada: as traseiras firmam, a frente assenta; lado exposto para punir.
                    body.xRot += 0.15f * (1 - u);
                    body.y += 1.2f * (1 - u) + bounce(t) * 0.4f;
                }
            }
            case Devorador.STUNNED -> {
                // Bateu no pilar: as placas abrem por inércia, a cabeça cede, o corpo oscila.
                neck.xRot -= 0.6f;
                head.xRot += 0.5f;
                jaw.xRot += 0.6f;
                body.zRot = Mth.sin(ageInTicks * 0.25f) * 0.08f;
                body.y += 3;
                float open = Mth.clamp(t / 6f, 0, 1);
                // Recuperação: nos últimos 14 ticks as patas refazem o apoio, o corpo sobe e a cabeça vem por último.
                float up = Mth.clamp((t - (Devorador.STUN - 14)) / 9f, 0, 1), last = Mth.clamp((t - (Devorador.STUN - 8)) / 8f, 0, 1);
                up = ease(up);
                last = ease(last);
                body.zRot *= 1 - up;
                body.y -= 3 * up;
                neck.xRot += 0.6f * last;
                head.xRot -= 0.5f * last;
                jaw.xRot -= 0.6f * last;
                open *= 1 - up;
                float step = Mth.sin(up * Mth.PI);
                for (int i = 0; i < 6; i++) legs[i].zRot *= 1 + (i % 2 == 0 ? 0.30f : 0.12f) * step; // três apoios se abrem mais que os outros três
                for (int i = 0; i < plates.length; i++) plates[i].xRot -= (0.25f + 0.1f * i) * open;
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

    /**
     * 0.10.18: o que o golpe faz nele ({@link Joints}). O corpo pesa demais para girar inteiro; quem responde é o que está solto: as placas batem umas nas
     * outras em atraso, o pescoço chicoteia, a mandíbula cai e as patas do lado empurrado dobram. De guarda aberta cede mais; armando um golpe, quase
     * nada, para o aviso continuar legível.
     */
    private void cede(Devorador e, float pt) {
        if (e.state() == Devorador.INTRO || e.isDeadOrDying()) return;
        float[] j = Joints.of(e, pt);
        if (j == null) return;
        float k = e.state() == Devorador.WINDUP || e.state() == Devorador.ACTIVE ? 0.45f : e.exposed() ? 1.7f : 1.15f;
        float press = j[Joints.PRESS] * k, in = Math.max(0, press), roll = j[Joints.ROLL] * k, back = j[Joints.LIMB_PITCH] * k, side = j[Joints.LIMB_ROLL] * k;
        body.yRot += j[Joints.TWIST] * 0.45f * k;
        body.xRot += j[Joints.PITCH] * 0.5f * k;
        body.zRot += roll * 0.6f;
        body.y += 3.2f * in;
        neck.xRot += j[Joints.HEAD_PITCH] * 0.9f * k + 0.18f * in;
        neck.yRot += j[Joints.HEAD_YAW] * 1.0f * k;
        head.xRot += j[Joints.HEAD_PITCH] * 0.6f * k;
        head.yRot += j[Joints.HEAD_YAW] * 0.5f * k;
        head.zRot += roll * 0.4f;
        jaw.xRot += Math.min(0.5f, Math.abs(j[Joints.HEAD_PITCH]) * 0.9f * k + 0.25f * in); // solta, só abre
        for (int i = 0; i < plates.length; i++) {
            float late = 0.7f + 0.35f * i;
            plates[i].xRot -= Math.abs(back) * 0.45f * late + 0.30f * in * late;
            plates[i].zRot += side * 0.6f * late;
        }
        for (int i = 0; i < 6; i++) { // apoio: o corpo desce entre as patas, e o lado para onde ele foi carrega o peso
            float load = Mth.clamp(in + Math.max(0, i < 3 ? roll : -roll) * 1.8f, 0, 1);
            legs[i].zRot *= 1 + 0.45f * load;
            legs[i].xRot += j[Joints.PITCH] * -0.35f * k;
            shins[i].zRot *= 1 - 0.35f * load;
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

    private static float ease(float x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    /** Assentamento amortecido depois de um impacto (0 antes de t = 0). */
    private static float bounce(float t) {
        if (t < 0 || t > 14) return 0;
        return -Mth.sin(t * 0.9f) * (float) Math.exp(-t * 0.3f);
    }

    private static float bell(float t, float a, float b) {
        if (t < a || t > b) return 0;
        float k = (t - a) / (b - a);
        return Mth.sin(k * Mth.PI);
    }
}
