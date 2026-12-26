package com.ohm.client.render;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.ohm.OhmMod;
import com.ohm.client.Graphics;
import com.ohm.client.ui.Figure;
import com.ohm.client.ui.PowerMark;
import com.ohm.combat.Arms;
import com.ohm.combat.Codex;
import com.ohm.combat.Gestures;
import com.ohm.combat.Numbers;
import com.ohm.combat.Powers;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Power;
import com.ohm.progress.Node;
import com.ohm.registry.OhmItems;
import com.ohm.registry.OhmSounds;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Prévia de uma ação (0.10.9, doc 031 §III): o viajante, a arma, um alvo e um piso de um bloco por casa, em ciclos de dois a quatro
 * segundos. É uma cena só deste computador: lê os movimentos e as mesmas tabelas que ferem ({@link Powers}, {@link Numbers}), e nunca
 * chama o combate, cria criatura no mundo, gasta recurso ou mexe na mão do jogador.
 *
 * <p>Habilidade nova já aparece aqui se tiver movimento com o nome de sempre. Sem ele, {@link #of} devolve nulo e a tela diz isso.</p>
 */
public final class Rehearsal {
    private enum Shape { RING, COLUMN, LANE, SLASH, FAN, HOP, FIELD, ICE }
    /** Uma marca no chão ou no ar, medida em blocos à frente do corpo. {@code half}: meio ângulo ou meia largura. */
    private record Mark(Shape shape, float at, float life, float ahead, float size, float half, Powers.Act act, boolean hurts) {}
    private record Take(Marionette.Clip clip, float start) { float end() { return start + clip.length() * 20; } }

    private static final int LEAD = 6, REST = 12;
    private static final int GRAVITY = 1, ICE = 21, ARMS = 15;

    private final List<Take> takes = new ArrayList<>();
    private final List<Mark> marks = new ArrayList<>();
    /** Alcance da forma normal, para comparar com a melhorada no mesmo lugar. */
    private List<Mark> before = List.of();
    private final WeaponLook look;
    private final ItemStack right, left;
    private final int tint;
    private final Power power;
    private final int skill;
    private final boolean far;
    private float foe = 2.4f, hit, total;
    private float clock;
    private long last;
    public boolean slow, sound;
    private boolean held;

    private Rehearsal(Codex.Entry e, Arms.Profile arm) {
        look = WeaponLook.of(arm);
        right = Codex.stack(arm);
        left = switch (arm.id()) {
            case "dentes_vau" -> new ItemStack(OhmItems.DENTES_VAU_COPIA.get());
            case "punhos_fundidor" -> new ItemStack(OhmItems.PUNHOS_FUNDIDOR_COPIA.get());
            case "adagas_treino" -> new ItemStack(OhmItems.ADAGAS_TREINO_COPIA.get());
            case "manoplas_treino" -> new ItemStack(OhmItems.MANOPLAS_TREINO_COPIA.get());
            default -> ItemStack.EMPTY;
        };
        power = e.power();
        skill = base(e.k());
        tint = power != Power.NENHUMA ? PowerMark.tint(power) : look.core();
        far = Powers.Grip.of(arm.family()).far();
    }

    // ------------------------------------------------------------------ o que há para comparar
    /** Nome de cada versão desta ação: a normal e as que a árvore oferece. Uma só: não há melhoria a comparar. */
    public static List<Component> versions(Codex.Entry e, Arms.Profile arm) {
        List<Component> out = new ArrayList<>();
        out.add(e.skill() && e.k() >= Powers.SIDE && e.k() < Powers.CROWN ? PowerMark.skill(e.power(), base(e.k())) : Component.translatable("ohm.previa.normal"));
        if (e.skill() && e.k() < Powers.CROWN) for (int k : grown(base(e.k()))) out.add(PowerMark.skill(e.power(), k));
        else if (technique(e)) for (Node n : ways(arm)) out.add(Component.translatable("ohm.no." + n.key));
        return out;
    }

    /** Fundamento do ramo: melhorias e domínio se comparam com ele. */
    private static int base(int k) { return k < Powers.CROWN ? Powers.branch(k) : k; }
    private static int[] grown(int k) { return new int[] {Powers.SIDE + 2 * k, Powers.SIDE + 2 * k + 1, Powers.MASTER + k}; }
    private static boolean technique(Codex.Entry e) { return e.kind() == Codex.Kind.TECNICA || e.kind() == Codex.Kind.FORMA || e.node() != null && way(e.node()) > 0; }
    /** Ramos da técnica que mudam o que se vê: só onde a prévia sabe desenhar o alcance. */
    private static List<Node> ways(Arms.Profile arm) {
        Node.Tree t = Node.Tree.of(arm.family());
        return t == null || !t.forks || !drawn(arm) ? List.of() : t.nodes().stream().filter(n -> way(n) > 0).toList();
    }
    private static int way(Node n) { return !n.tree.forks || n.row != 1 ? 0 : n.col == 0 ? 1 : 2; }
    private static boolean drawn(Arms.Profile arm) { return arm.art() == Arms.Art.REVERBERACAO || arm.art() == Arms.Art.ANEL_MUDO; }

    /** A versão que a ficha aberta já representa: a de uma maestria é a dela. */
    public static int start(Codex.Entry e) {
        if (e.node() != null) return way(e.node());
        if (!e.skill() || e.k() >= Powers.CROWN || e.k() < Powers.SIDE) return 0;
        return e.k() >= Powers.MASTER ? 3 : 1 + (e.k() - Powers.SIDE) % 2;
    }

    // ------------------------------------------------------------------ montar
    /** @param version posição em {@link #versions}. Nulo: esta ação não tem movimento próprio. */
    public static Rehearsal of(Codex.Entry e, Arms.Profile arm, int version) {
        if (e == null || arm == null || e.kind() == Codex.Kind.APOIO || e.kind() == Codex.Kind.GRUPO) return null;
        Rehearsal r = new Rehearsal(e, arm);
        boolean ok = e.skill() ? r.spell(arm, version == 0 || e.k() >= Powers.CROWN ? base(e.k()) : grown(base(e.k()))[Math.min(version, 3) - 1]) : technique(e) && r.gesture(arm, version, e.kind() == Codex.Kind.FORMA);
        if (!ok) return null;
        if (version > 0) {
            Rehearsal plain = of(e, arm, 0);
            if (plain != null) { r.before = plain.marks.stream().filter(Mark::hurts).toList(); r.foe = plain.foe; } // mesmo alvo, no mesmo lugar
        }
        for (Take t : r.takes) r.total = Math.max(r.total, t.end());
        for (Mark m : r.marks) r.total = Math.max(r.total, m.at + m.life);
        r.total = Mth.clamp(r.total + REST, 40, 80);
        if (Graphics.vfx() == 0) { r.held = true; r.clock = r.hit; } // efeitos reduzidos: parado no contato até pedirem para repetir
        return r;
    }

    private boolean gesture(Arms.Profile arm, int way, boolean energy) {
        Marionette.Clip c = Marionette.clip("skill/" + Gestures.clip(arm));
        if (c == null) return false;
        takes.add(new Take(c, LEAD));
        hit = LEAD + (Gestures.timed(arm) ? Gestures.times(arm)[0] : c.length() * 9);
        aim(c);
        if (arm.art() == Arms.Art.REVERBERACAO) {
            foe = arm.colossal() ? 2.2f : 1.7f;
            add(Shape.RING, hit, 10, foe, Numbers.SLAM[way], 0, Powers.Act.BREAK, true);
            for (int n = 1; n <= (energy ? 2 : 1); n++) add(Shape.RING, hit + n * Numbers.ECHO, 12, foe, Numbers.ECHO_WIDE[way] + n - 1, 0, Powers.Act.LIFT, true);
        } else if (arm.art() == Arms.Art.ANEL_MUDO) {
            double r = Numbers.RING[way] + (arm.colossal() ? 0.5 : 0);
            foe = Math.min(foe, 2.6f);
            add(Shape.FAN, hit, 10, 0, r, Math.PI, Powers.Act.PULL, true);
            if (way != 2) add(Shape.RING, hit, 10, 0, Numbers.RING_CORE, 0, Powers.Act.NONE, false); // o miolo fraco
            if (energy) add(Shape.FIELD, hit + 5, 26, 0, 3.6, 0, Powers.Act.PIN, false);
        } else add(Shape.COLUMN, hit, 6, foe, 0.5, 0.6, Powers.Act.NONE, true); // sem tabela própria: só o ponto do contato
        return true;
    }

    private boolean spell(Arms.Profile arm, int k) {
        Marionette.Clip c = Marionette.clip("skill/" + (Powers.fresh(power, k) ? com.ohm.combat.Four.clip(power, k, 0) : "poder_" + power.id() + "_" + (k + 1)));
        if (c == null && Powers.fruit(power, k)) c = Marionette.clip("skill/poder_" + power.id() + "_" + (Powers.parent(power, k) + 1));
        if (c == null) return false;
        takes.add(new Take(c, LEAD));
        List<Beat> beats = Powers.beats(power, k, arm);
        hit = LEAD + 8;
        foe = far ? 5 : 2.4f;
        boolean lane = power == Power.ORUN && k == ICE, later = !beats.isEmpty() && !beats.get(0).self() && Powers.window(power, k) > 0;
        if (later && !far) { // o poder espera o próximo golpe da arma: a prévia mostra os dois
            Marionette.Clip blow = strike(arm);
            if (blow != null) {
                float start = LEAD + c.length() * 20 - 2;
                takes.add(new Take(blow, start));
                hit = start + Math.max(0.1f, blow.contact()) * 20;
                aim(blow);
            }
        }
        if (lane) add(Shape.ICE, LEAD + 8, hit - LEAD - 8 + 10, 0, 8, 0.8, Powers.Act.NONE, false);
        for (Beat b : beats) {
            float at = hit + b.delay(), ahead = (float) ((b.self() ? 0 : foe) + b.ahead());
            switch (b.shape()) {
                case RING -> add(Shape.RING, at, 12, ahead, b.a(), 0, b.act(), true);
                case PILLAR -> add(Shape.COLUMN, at, 12, ahead, b.a(), b.b(), b.act(), true);
                case LINE -> add(Shape.LANE, at, 10, ahead, b.a(), b.b(), b.act(), true);
                case CROSS -> add(Shape.SLASH, at, 9, ahead, b.a() * com.ohm.combat.Forms.CROSS_HALF, b.b(), b.act(), true);
                case ARC -> add(Shape.FAN, at, 10, ahead, b.a(), b.b(), b.act(), true);
                case CHAIN -> add(Shape.HOP, at, 12, ahead, b.a(), b.b(), b.act(), true);
                case ZONE -> add(Shape.FIELD, at, (float) Math.min(28, b.b()), ahead, b.a(), 0, b.act(), true);
            }
        }
        return true;
    }

    /** Primeiro golpe da arma: as de treino usam o da original. */
    private static Marionette.Clip strike(Arms.Profile arm) {
        for (String id : new String[] {arm.model().getPath().substring("item/".length()), arm.guide()}) {
            Marionette.Clip c = Marionette.clip("combat/" + id + "_1");
            if (c != null) return c;
        }
        return null;
    }

    /** O alvo fica onde a arma chega no contato, para o golpe encostar de verdade. */
    private void aim(Marionette.Clip c) {
        Vector3f tip = Marionette.blade(Marionette.stand(c.at((hit - takes.get(takes.size() - 1).start) / 20)), false, look.tip() * 0.85);
        foe = far ? 5 : Mth.clamp((float) Math.hypot(tip.x, tip.z), 1.6f, 3.4f);
    }

    private void add(Shape s, float at, float life, float ahead, double size, double half, Powers.Act act, boolean hurts) { marks.add(new Mark(s, at, life, ahead, (float) size, (float) half, act, hurts)); }

    // ------------------------------------------------------------------ tempo
    public void replay() { clock = 0; held = false; }
    /** Esvazia os movimentos guardados: ao sair do Atlas. */
    public static void forget() { Marionette.forget(); }

    private void advance() {
        long now = Util.getMillis();
        float step = last == 0 ? 0 : Math.min(100, now - last) / 50f * (slow ? 0.3f : 1); // aba parada não acumula tempo
        last = now;
        if (held) return;
        float from = clock;
        clock += step;
        if (sound) for (Mark m : marks) if (m.hurts && from < m.at && clock >= m.at) voice(m);
        if (clock < total) return;
        if (Graphics.vfx() == 0) { held = true; clock = hit; } else clock %= total;
    }

    private void voice(Mark m) {
        SoundEvent s = power == Power.AETHR ? OhmSounds.extra("aethr_contato") : power == Power.ORUN ? OhmSounds.extra(skill == ICE ? "orun_gelo" : "orun_choque") : power == Power.NHAR ? OhmSounds.extra("nhar_tendao")
                : look.kind() == WeaponLook.Kind.PEDRA ? m.at > hit + 1 ? OhmSounds.HAMMER_ECHO.get() : OhmSounds.extra("marreta_chao") : look.kind() == WeaponLook.Kind.COBRE ? OhmSounds.extra("anel_cobre") : null;
        if (s != null) Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s, 1, 0.5f));
    }

    private Matrix4f[] pose(float t) {
        int i = takes.size() - 1;
        while (i > 0 && t < takes.get(i).start) i--;
        Take k = takes.get(i);
        Matrix4f[] now = k.clip.at(Math.max(0, t - k.start) / 20);
        float in = (t - k.start) / 3;
        if (i > 0 && in < 1) { Take p = takes.get(i - 1); now = Marionette.blend(p.clip.at((t - p.start) / 20), now, Math.max(0, in)); }
        float back = (t - (total - 5)) / 5; // o fim volta à guarda do começo, sem salto
        return back > 0 ? Marionette.blend(now, takes.get(0).clip.at(0), Math.min(1, back)) : now;
    }

    // ------------------------------------------------------------------ desenho
    private static LivingEntity dummy;
    private static Object world;

    /** Câmera parada de três quartos: quem golpeia à esquerda, o alvo à direita. */
    public void draw(GuiGraphics g, int x, int y, int w, int h, int rule) {
        g.fillGradient(x, y, x + w, y + h, 0xFF1A222E, 0xFF0C1017);
        advance();
        float reach = foe + 1.4f;
        for (Mark m : marks) reach = Math.max(reach, Math.min(foe + 4, m.ahead + (m.shape == Shape.RING || m.shape == Shape.FIELD || m.shape == Shape.LANE || m.shape == Shape.ICE || m.shape == Shape.FAN ? m.size : 1)));
        float size = Math.min((w - 10) / ((reach + 1.9f) * 0.92f), (h - 8) / 3.6f);
        g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x + 5 + 1.9f * 0.92f * size, y + h - 8 - 0.45f * size, 250);
        pose.scale(size, size, -size);
        pose.mulPose(new Quaternionf().rotationXYZ(0.38f, (float) Math.toRadians(-62), (float) Math.PI));
        MultiBufferSource.BufferSource buf = g.bufferSource();
        g.flush();
        Lighting.setupForEntityInInventory();
        try {
            floor(pose, buf, reach);
            for (Mark m : before) outline(pose, buf, m);
            buf.endBatch();
            Matrix4f[] body = Marionette.stand(pose(clock));
            float tall = 1, wide = 1;
            var who = Minecraft.getInstance().player == null ? null : com.ohm.client.ClientState.profileOf(Minecraft.getInstance().player.getUUID());
            if (who != null) { tall = com.ohm.profile.Catalog.heightScale(who); wide = com.ohm.profile.Catalog.widthScale(who); }
            pose.pushPose();
            pose.scale(wide, tall, wide);
            Marionette.draw(pose, buf, body, right, left);
            if (power == Power.NHAR && skill == ARMS && clock > LEAD + 4) limbs(pose, buf, body);
            buf.endBatch();
            ribbon(pose, buf, false);
            if (!left.isEmpty()) ribbon(pose, buf, true);
            pose.popPose();
            target(pose, buf);
            buf.endBatch();
            for (Mark m : marks) if (clock >= m.at && clock < m.at + m.life) mark(pose, buf, m, clock - m.at);
            if (power == Power.AETHR && skill == GRAVITY) stones(pose, buf);
            buf.endBatch();
        } finally {
            pose.popPose();
            Lighting.setupFor3DItems();
            g.disableScissor();
        }
        g.renderOutline(x, y, w, h, rule);
        g.fill(x + 1, y + h - 2, x + 1 + Math.round((w - 2) * Mth.clamp(clock / total, 0, 1)), y + h - 1, 0xA0D9B25F);
        int tick = x + 1 + Math.round((w - 2) * hit / total);
        g.fill(tick, y + h - 4, tick + 1, y + h - 1, 0xFFF8F0DE); // o contato, na linha do tempo
    }

    private void target(PoseStack pose, MultiBufferSource.BufferSource buf) {
        var mc = Minecraft.getInstance();
        if (dummy == null || world != mc.level) { dummy = Figure.of((String) null); world = mc.level; }
        if (dummy == null) return;
        float lean = 0, up = 0, go = 0;
        for (Mark m : marks) {
            float a = clock - m.at;
            if (!m.hurts || a < 0 || a > 12) continue;
            float s = Mth.sin(a / 12 * Mth.PI) * (1 - a / 24);
            lean += s * 0.22f;
            if (m.act == Powers.Act.LIFT) up += s * 0.5f;
            if (m.act == Powers.Act.PUSH) go += s * 0.45f;
            if (m.act == Powers.Act.PULL || m.act == Powers.Act.HOOK) go -= s * 0.35f;
        }
        pose.pushPose();
        pose.translate(0, Math.min(0.8f, up), -foe - Mth.clamp(go, -0.6f, 0.8f));
        pose.mulPose(com.mojang.math.Axis.XP.rotation(-Math.min(0.5f, lean)));
        var all = mc.getEntityRenderDispatcher();
        all.setRenderShadow(false);
        RenderSystem.runAsFancy(() -> all.render(dummy, 0, 0, 0, 0, 1, pose, buf, Marionette.LIGHT));
        buf.endBatch();
        all.setRenderShadow(true);
        pose.popPose();
    }

    /** Os braços seguem as costas; cada um responde ao golpe no seu tempo. */
    private void limbs(PoseStack pose, MultiBufferSource buf, Matrix4f[] body) {
        float end = Mth.clamp((total - clock) / 6, 0, 1), blow = clock - hit;
        pose.pushPose();
        Marionette.at(pose, body[Marionette.CHEST], false);
        pose.translate(0, -0.4, 0);
        NharBody.rehearse(pose, buf, clock - LEAD - 4, blow, blow - 5, end, Marionette.LIGHT, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    // ---- pincéis: os mesmos de textures/fx, sem o Photon, para a prévia existir em qualquer instalação
    private static RenderType brush(String name) { return RenderType.entityTranslucentEmissive(OhmMod.id("textures/fx/" + name + ".png")); }

    private static void dot(VertexConsumer vc, PoseStack pose, float x, float y, float z, float u, float v, int argb) {
        vc.addVertex(pose.last(), x, y, z).setColor(argb).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(Marionette.LIGHT).setNormal(pose.last(), 0, 1, 0);
    }

    private static int ink(int rgb, float a) { return Mth.clamp(Math.round(a * 255), 0, 255) << 24 | rgb & 0xFFFFFF; }

    /** Fita da lâmina: as posições vêm do próprio movimento, um instante atrás do outro. */
    private void ribbon(PoseStack pose, MultiBufferSource buf, boolean off) {
        float span = Math.min(6, look.life());
        if (clock < LEAD || clock > hit + 14 && !held) return;
        VertexConsumer vc = buf.getBuffer(brush("corte_luz"));
        int n = 14;
        Vector3f a0 = null, b0 = null;
        for (int i = 0; i <= n; i++) {
            float back = span * i / n;
            if (clock - back < 0) break;
            Matrix4f[] then = Marionette.stand(pose(clock - back));
            Vector3f a = Marionette.blade(then, off, look.root()), b = Marionette.blade(then, off, look.tip());
            if (a0 != null) {
                float pace = Mth.clamp(b.distance(b0) * n / span * 1.6f - 0.25f, 0, 1); // parada, a arma não deixa fita
                float u1 = 1 - (float) (i - 1) / n, u0 = 1 - (float) i / n;
                int c1 = ink(look.edge(), 0.85f * u1 * pace), c0 = ink(look.core(), 0.85f * u0 * pace);
                dot(vc, pose, a0.x, a0.y, a0.z, u1, 0, c1);
                dot(vc, pose, b0.x, b0.y, b0.z, u1, 1, c1);
                dot(vc, pose, b.x, b.y, b.z, u0, 1, c0);
                dot(vc, pose, a.x, a.y, a.z, u0, 0, c0);
            }
            a0 = a;
            b0 = b;
        }
    }

    private static void quad(VertexConsumer vc, Matrix4f m, float x0, float z0, float x1, float z1, float y, int c) {
        vc.addVertex(m, x0, y, z0).setColor(c);
        vc.addVertex(m, x0, y, z1).setColor(c);
        vc.addVertex(m, x1, y, z1).setColor(c);
        vc.addVertex(m, x1, y, z0).setColor(c);
    }

    /** Uma casa por bloco. */
    private void floor(PoseStack pose, MultiBufferSource buf, float reach) {
        VertexConsumer vc = buf.getBuffer(RenderType.debugQuads());
        Matrix4f m = pose.last().pose();
        for (int i = -2; i < Mth.ceil(reach) + 1; i++) for (int j = -3; j < 3; j++)
            quad(vc, m, j + 0.02f, -i - 0.02f, j + 0.98f, -i - 0.98f, -0.02f, (i + j & 1) == 0 ? 0xFF2A3240 : 0xFF222A36);
    }

    private static final int SEG = 40;

    /** Contorno do alcance normal atrás do melhorado. */
    private void outline(PoseStack pose, MultiBufferSource buf, Mark m) {
        VertexConsumer vc = buf.getBuffer(RenderType.debugQuads());
        Matrix4f p = pose.last().pose();
        int c = 0xA0B4B8BE;
        if (m.shape == Shape.LANE) { // duas bordas
            quad(vc, p, -m.half - 0.03f, -m.ahead, -m.half + 0.03f, -m.ahead - m.size, 0.01f, c);
            quad(vc, p, m.half - 0.03f, -m.ahead, m.half + 0.03f, -m.ahead - m.size, 0.01f, c);
            return;
        }
        float half = m.shape == Shape.FAN ? m.half : Mth.PI;
        for (int i = 0; i < SEG; i += 2) band(vc, p, m.ahead, m.size - 0.03f, m.size + 0.03f, -half + 2 * half * i / SEG, -half + 2 * half * (i + 1) / SEG, 0.01f, c, c);
    }

    private static void band(VertexConsumer vc, Matrix4f p, float ahead, float r0, float r1, float a, float b, float y, int in, int out) {
        float sa = Mth.sin(a), ca = Mth.cos(a), sb = Mth.sin(b), cb = Mth.cos(b);
        vc.addVertex(p, sa * r0, y, -ahead - ca * r0).setColor(in);
        vc.addVertex(p, sa * r1, y, -ahead - ca * r1).setColor(out);
        vc.addVertex(p, sb * r1, y, -ahead - cb * r1).setColor(out);
        vc.addVertex(p, sb * r0, y, -ahead - cb * r0).setColor(in);
    }

    private void mark(PoseStack pose, MultiBufferSource buf, Mark m, float age) {
        float t = age / m.life, open = 1 - (1 - Math.min(1, t * 2.2f)) * (1 - Math.min(1, t * 2.2f)), fade = 1 - t * t;
        VertexConsumer flat = buf.getBuffer(RenderType.debugQuads());
        Matrix4f p = pose.last().pose();
        float y = 0.03f;
        switch (m.shape) {
            case RING, FIELD, FAN -> { // o fio no alcance exato; por dentro, a onda que chega até ele
                float half = m.shape == Shape.FAN ? m.half : Mth.PI, r = m.shape == Shape.FIELD ? m.size : m.size * open;
                float reveal = m.shape == Shape.FAN ? Math.min(1, t * 3) : 1; // o leque abre de um lado ao outro, como a lâmina
                for (int i = 0; i < SEG * reveal; i++) {
                    float a = -half + 2 * half * i / SEG, b = -half + 2 * half * (i + 1) / SEG;
                    band(flat, p, m.ahead, m.size - 0.05f, m.size, a, b, y, ink(0xF8F0DE, 0.8f * fade), ink(0xF8F0DE, 0.8f * fade));
                    band(flat, p, m.ahead, m.shape == Shape.FIELD ? 0 : r * 0.45f, r, a, b, y, ink(tint, 0), ink(tint, 0.55f * fade));
                }
                VertexConsumer vc = buf.getBuffer(brush("onda"));
                for (int i = 0; i < SEG * reveal; i++) wall(vc, pose, m.ahead, r, -half + 2 * half * i / SEG, -half + 2 * half * (i + 1) / SEG, (float) i / SEG * 4, 0.7f * (1 - t) + 0.05f, ink(tint, 0.7f * fade));
            }
            case COLUMN -> {
                VertexConsumer vc = buf.getBuffer(brush("corte_peso"));
                float drop = Math.max(0, 1 - age / 2) * 3, tall = Math.max(0.6f, m.half);
                pose.pushPose();
                pose.translate(0, drop, 0);
                for (int i = 0; i < 16; i++) wall(vc, pose, m.ahead, m.size * 0.8f, Mth.TWO_PI * i / 16, Mth.TWO_PI * (i + 1) / 16, i / 8f, tall, ink(tint, 0.75f * fade));
                pose.popPose();
                VertexConsumer q = buf.getBuffer(RenderType.debugQuads());
                for (int i = 0; i < SEG; i++) band(q, p, m.ahead, m.size * 0.2f, m.size * open, Mth.TWO_PI * i / SEG, Mth.TWO_PI * (i + 1) / SEG, y, ink(tint, 0), ink(0xF8F0DE, 0.6f * fade));
            }
            case LANE -> {
                float len = m.size * Math.min(1, age / 3);
                quad(flat, p, -m.half, -m.ahead, m.half, -m.ahead - len, y, ink(tint, 0.45f * fade));
                VertexConsumer vc = buf.getBuffer(brush("corte_luz"));
                int c = ink(0xF8F0DE, 0.9f * fade);
                dot(vc, pose, 0, 0.5f, -m.ahead, 0, 0, c); // o fio da linha, à altura do golpe
                dot(vc, pose, 0, 1.3f, -m.ahead, 0, 1, c);
                dot(vc, pose, 0, 1.3f, -m.ahead - len, 1, 1, c);
                dot(vc, pose, 0, 0.5f, -m.ahead - len, 1, 0, c);
            }
            case SLASH -> {
                VertexConsumer vc = buf.getBuffer(brush("corte_luz"));
                int c = ink(tint, 0.95f * fade);
                float r = m.size * open;
                for (int s = -1; s <= 1; s += 2) {
                    dot(vc, pose, -r, 1 - s * r * 0.7f - 0.18f, -m.ahead, 0, 0, c);
                    dot(vc, pose, -r, 1 - s * r * 0.7f + 0.18f, -m.ahead, 0, 1, c);
                    dot(vc, pose, r, 1 + s * r * 0.7f + 0.18f, -m.ahead, 1, 1, c);
                    dot(vc, pose, r, 1 + s * r * 0.7f - 0.18f, -m.ahead, 1, 0, c);
                }
            }
            case HOP -> {
                VertexConsumer vc = buf.getBuffer(brush("corte_luz"));
                float px = 0, pz = -m.ahead;
                for (int i = 1; i <= Math.min(3, (int) m.half); i++) { // de um alvo ao seguinte, dentro do alcance do salto
                    float qx = i % 2 == 0 ? 0 : 1.5f, qz = pz - 1.1f, on = Mth.clamp(age / 2 - i + 1, 0, 1);
                    int c = ink(tint, 0.9f * fade * on);
                    dot(vc, pose, px, 0.9f, pz, 0, 0, c);
                    dot(vc, pose, px, 1.3f, pz, 0, 1, c);
                    dot(vc, pose, qx, 1.3f, qz, 1, 1, c);
                    dot(vc, pose, qx, 0.9f, qz, 1, 0, c);
                    px = qx;
                    pz = qz;
                }
            }
            case ICE -> { // placa a placa, no passo de quem corre; parte-se do contato para as pontas
                VertexConsumer vc = buf.getBuffer(brush("gelo"));
                float gone = clock - hit;
                for (int i = 0; i < 8; i++) {
                    float born = Mth.clamp(age / 1.2f - i, 0, 1), die = gone < 0 ? 0 : Mth.clamp((gone - Math.abs(i + 0.5f - foe) * 0.8f) / 4, 0, 1);
                    float lift = die * 0.5f, half = m.half * born * (1 - die * 0.4f), z = -0.5f - i;
                    int c = ink(0xDDEFE8, 0.85f * born * (1 - die));
                    dot(vc, pose, -half, 0.05f + lift, z, 0, i * 0.5f, c);
                    dot(vc, pose, half, 0.05f + lift * 0.6f, z, 1, i * 0.5f, c);
                    dot(vc, pose, half, 0.05f + lift * 0.4f, z - 0.94f, 1, i * 0.5f + 0.5f, c);
                    dot(vc, pose, -half, 0.05f + lift, z - 0.94f, 0, i * 0.5f + 0.5f, c);
                }
            }
        }
    }

    /** Pedaço de cortina em volta de um centro. */
    private static void wall(VertexConsumer vc, PoseStack pose, float ahead, float r, float a, float b, float u, float tall, int c) {
        int top = c & 0xFFFFFF;
        float xa = Mth.sin(a) * r, za = -ahead - Mth.cos(a) * r, xb = Mth.sin(b) * r, zb = -ahead - Mth.cos(b) * r;
        dot(vc, pose, xa, 0.03f, za, u, 1, c);
        dot(vc, pose, xa, tall, za, u, 0, top);
        dot(vc, pose, xb, tall, zb, u + 0.1f, 0, top);
        dot(vc, pose, xb, 0.03f, zb, u + 0.1f, 1, c);
    }

    /** Peso Suspenso: a massa sai do corpo, para no alto e cai com o golpe. */
    private void stones(PoseStack pose, MultiBufferSource buf) {
        float up = Mth.clamp((clock - LEAD - 4) / 8, 0, 1), fall = Mth.clamp((clock - hit) / 2, 0, 1), gone = Mth.clamp((clock - hit - 8) / 8, 0, 1);
        if (up <= 0 || gone >= 1) return;
        up = up * up * (3 - 2 * up);
        VertexConsumer vc = buf.getBuffer(RenderType.debugQuads());
        for (int i = 0; i < 5; i++) {
            float a = i * 1.257f, r = 0.75f * (1 - fall), s = (0.10f + 0.03f * (i % 3)) * (1 - gone);
            float x = Mth.sin(a) * r, z = Mth.cos(a) * r - fall * foe, y = Mth.lerp(fall, 0.1f + up * (2.3f + 0.15f * (i % 2)), 0.1f);
            cube(vc, pose.last().pose(), x, y, z, s);
        }
    }

    private static void cube(VertexConsumer vc, Matrix4f m, float x, float y, float z, float s) {
        int top = 0xFF9A8F80, side = 0xFF6E665C, dark = 0xFF544E47;
        quad(vc, m, x - s, z - s, x + s, z + s, y + s, top);
        for (int k = 0; k < 4; k++) {
            float ax = k == 0 || k == 3 ? -s : s, az = k < 2 ? -s : s, bx = k < 2 ? s : -s, bz = k == 0 || k == 3 ? -s : s;
            int c = k % 2 == 0 ? side : dark;
            vc.addVertex(m, x + ax, y - s, z + az).setColor(c);
            vc.addVertex(m, x + ax, y + s, z + az).setColor(c);
            vc.addVertex(m, x + bx, y + s, z + bz).setColor(c);
            vc.addVertex(m, x + bx, y - s, z + bz).setColor(c);
        }
    }
}
