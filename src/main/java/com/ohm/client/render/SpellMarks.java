package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ohm.OhmMod;
import com.ohm.combat.SpellFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 0.10.3 (doc 025 §5): o corpo das magias do cajado e do grimório, em malha, como os sinais inimigos do {@link Telegraph}.
 * Vidro facetado, luz que dobra e se separa, papel com letras e margem. O servidor diz o acontecimento ({@link SpellFx});
 * aqui só se conta o tempo desde a chegada dele. Cores do jogador: marfim, violeta e latão claro.
 *
 * <p>Nada cobre a visão: o que fica no ar é fino ou dura menos de meio segundo, e o selo é rente ao chão.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class SpellMarks {
    private static final int IVORY = 0xF8F0DE, PAPER = 0xEFE3C6, INK = 0x3A2A66, VIOLET = 0xB79AF0, DEEP = 0x6E4FC4, BRASS = 0xE6D3A0, DARK = 0x140F26, WHITE = 0xFFFFFF;
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final int LIMIT = 80;

    private static final class Fx {
        final int kind, id;
        float[] v, old;
        final int born;
        int seen, life;
        Fx(int kind, int id, float[] v, int now) { this.kind = kind; this.id = id; this.v = old = v; born = seen = now; }
        Vec3 at(int i) { return new Vec3(v[i], v[i + 1], v[i + 2]); }
        /** Entre a prévia anterior e a atual: a mira chega a cada dois ticks. */
        Vec3 at(int i, float k) { return new Vec3(old[i], old[i + 1], old[i + 2]).lerp(at(i), k); }
    }

    private static final int[] SIZE = {7, 11, 9, 11, 4, 6, 7, 7, 4, 4, 4, 0};
    private static final List<Fx> list = new ArrayList<>();
    private static int now;

    private SpellMarks() {}

    /** Mensagem "feitico" do servidor. */
    public static void receive(CompoundTag t) {
        int kind = t.getInt("k"), id = t.getInt("i");
        int[] raw = t.getIntArray("v");
        if (kind == SpellFx.END) { list.removeIf(f -> f.id == id); return; }
        if (kind < 0 || kind > SpellFx.END || raw.length < SIZE[kind]) return;
        float[] v = new float[raw.length];
        for (int i = 0; i < v.length; i++) v[i] = Float.intBitsToFloat(raw[i]);
        if (id < 0) for (Fx f : list) if (f.id == id && f.kind == kind) { f.old = f.v; f.v = v; f.seen = now; return; }
        if (list.size() >= LIMIT) list.remove(0);
        Fx f = new Fx(kind, id, v, now);
        f.life = switch (kind) {
            case SpellFx.SPARK -> 7;
            case SpellFx.PAGE -> (int) v[10] + 2;
            case SpellFx.PRISM, SpellFx.PLACE -> 5;
            case SpellFx.BEAM -> 13;
            case SpellFx.SEAL -> (int) v[5] + 2;
            case SpellFx.FOLD -> (int) v[6] + 14;
            case SpellFx.LINE -> (int) v[6];
            case SpellFx.SHARD -> 11;
            case SpellFx.CUT -> 8;
            default -> 10;
        };
        list.add(f);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) { list.clear(); return; }
        if (mc.isPaused() || list.isEmpty()) return;
        now++;
        list.removeIf(f -> now - (f.id < 0 ? f.seen : f.born) > f.life);
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { list.clear(); }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || list.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        RenderType type = RenderType.debugQuads();
        Telegraph.Pen pen = new Telegraph.Pen(buf.getBuffer(type), pose.last().pose(), cam);
        for (Fx f : list) draw(pen, f, now - f.born + pt, Mth.clamp((now - f.seen + pt) / 2f, 0, 1), cam);
        buf.endBatch(type);
        pose.popPose();
    }

    private static void draw(Telegraph.Pen pen, Fx f, float age, float step, Vec3 cam) {
        switch (f.kind) {
            case SpellFx.SPARK -> spark(pen, f, age);
            case SpellFx.PAGE -> page(pen, f, age);
            case SpellFx.PRISM -> aiming(pen, f, age, step);
            case SpellFx.BEAM -> beam(pen, f, age);
            case SpellFx.PLACE -> { Vec3 c = f.at(0, step); glyphs(pen, c, f.v[3], age * 0.02, 1, 0.28f * in(age, 3)); ring(pen, c, f.v[3], 0.05, 1, IVORY, 0.75f * in(age, 3)); }
            case SpellFx.SEAL -> seal(pen, f, age);
            case SpellFx.FOLD -> fold(pen, f, age);
            case SpellFx.LINE -> line(pen, f, age);
            case SpellFx.CUT -> cut(pen, f, age, cam);
            case SpellFx.SHARD -> { flash(pen, f.at(0), f.v[3], age, cam); shards(pen, f.at(0), f.v[3], age, 11, f.id, 12); }
            case SpellFx.FADE -> { if (f.v[3] < 0.5f) shards(pen, f.at(0), 0.45, age, 10, f.id, 5); else scraps(pen, f.at(0), 0.5, age, 10, f.id, 5); }
            default -> { }
        }
    }

    private static float in(float age, float ticks) { return Mth.clamp(age / ticks, 0, 1); }
    /** 1 no começo, 0 no fim, caindo rápido. */
    private static float out(float age, float life) { float k = 1 - Mth.clamp(age / life, 0, 1); return k * k; }
    /** Número fixo entre 0 e 1 para a peça {@code i} deste desenho. */
    private static double rnd(int id, int i) { double s = Math.sin(id * 12.9898 + i * 78.233) * 43758.5453; return s - Math.floor(s); }
    private static Vec3 side(Vec3 d) { Vec3 s = new Vec3(-d.z, 0, d.x); return s.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : s.normalize(); }

    // ------------------------------------------------------------------ vidro
    /** Cristal de seis lados com duas pontas, inclinado e girando. Cada face tem o próprio tom, e as arestas acendem. */
    private static void crystal(Telegraph.Pen pen, Vec3 c, double size, double turn, float alpha, float glow) {
        Vec3 axis = new Vec3(0.22, 1, 0.12).normalize(), u = side(axis), w = axis.cross(u).normalize();
        Vec3 top = c.add(axis.scale(size)), low = c.subtract(axis.scale(size * 0.86));
        Vec3[] a = new Vec3[7], b = new Vec3[7];
        for (int i = 0; i <= 6; i++) {
            double t = turn + i * Math.PI / 3;
            Vec3 d = u.scale(Math.cos(t)).add(w.scale(Math.sin(t))).scale(size * 0.46);
            a[i] = c.add(d).add(axis.scale(size * 0.34));
            b[i] = c.add(d).subtract(axis.scale(size * 0.30));
        }
        for (int i = 0; i < 6; i++) {
            float light = 0.5f + 0.5f * (float) Math.sin(turn + i * Math.PI / 3 + 0.8);
            int face = mix(DEEP, IVORY, Mth.clamp(light * 0.75f + glow * 0.5f, 0, 1));
            pen.quad(a[i], a[i + 1], b[i + 1], b[i], face, alpha * 0.5f);
            pen.quad(top, a[i], a[i + 1], top, mix(face, WHITE, 0.25f), alpha * 0.6f);
            pen.quad(low, b[i], b[i + 1], low, mix(face, DARK, 0.25f), alpha * 0.6f);
            pen.tube(a[i], b[i], size * 0.02, size * 0.02, IVORY, alpha * 0.9f, 0.01);
            pen.tube(a[i], top, size * 0.02, size * 0.008, IVORY, alpha * 0.9f, 0.01);
            pen.tube(b[i], low, size * 0.02, size * 0.008, VIOLET, alpha * 0.8f, 0.01);
            pen.tube(a[i], a[i + 1], size * 0.014, size * 0.014, IVORY, alpha * 0.7f, 0.01);
        }
        pen.tube(c.subtract(axis.scale(size * 0.4)), c.add(axis.scale(size * 0.45)), size * (0.05 + 0.08 * glow), size * 0.02, WHITE, alpha * (0.45f + 0.5f * glow), 0.02);
    }

    /** Luz contínua: halo, corpo e núcleo. */
    private static void light(Telegraph.Pen pen, Vec3 a, Vec3 b, double w, int rgb, float alpha) {
        pen.tube(a, b, w * 2.6, w * 2.6, DEEP, alpha * 0.22f, 0);
        pen.tube(a, b, w, w, rgb, alpha * 0.75f, 0.02);
        pen.tube(a, b, w * 0.36, w * 0.36, WHITE, alpha, 0.04);
    }

    private static void aiming(Telegraph.Pen pen, Fx f, float age, float step) {
        Vec3 c = f.at(0), tip = f.at(3, step), end = f.at(6, step);
        float grow = in(age, 5), k = 1 - (1 - grow) * (1 - grow);
        crystal(pen, c, 0.42 * k, age * 0.16, 0.95f, 0.25f + 0.15f * Mth.sin(age * 0.5f));
        // A luz ainda não sai: o caminho aparece em traços que correm para onde o raio irá.
        dashes(pen, tip, c, age, 0.55f * grow);
        dashes(pen, c, end, age, 0.8f * grow);
        Vec3 d = end.subtract(c).normalize(), s = side(d), u = s.cross(d).normalize();
        for (int i = 0; i < 4; i++) { // onde ele para
            double t = Math.PI / 4 + i * Math.PI / 2;
            Vec3 o = s.scale(Math.cos(t)).add(u.scale(Math.sin(t)));
            pen.tube(end.add(o.scale(0.10)), end.add(o.scale(0.24)), 0.02, 0.006, IVORY, 0.8f * grow, 0.05);
        }
    }

    private static void dashes(Telegraph.Pen pen, Vec3 a, Vec3 b, float age, float alpha) {
        double len = a.distanceTo(b), gap = 0.7, from = (age * 0.09) % gap;
        if (len < 0.2) return;
        for (double t = from; t < len; t += gap)
            pen.tube(a.lerp(b, t / len), a.lerp(b, Math.min(1, (t + 0.32) / len)), 0.018, 0.008, IVORY, alpha, 0.02);
    }

    private static void beam(Telegraph.Pen pen, Fx f, float age) {
        Vec3 tip = f.at(0), c = f.at(3), end = f.at(6);
        boolean bent = f.v[9] > 0.5f;
        // Cheio no quadro em que o dano foi decidido; depois afina. O contato e o desenho são o mesmo instante.
        float hold = age < 2.5f ? 1 : out(age - 2.5f, 7);
        double w = 0.10 * (0.35 + 0.65 * hold) * (1 + 0.12 * Math.sin(age * 5));
        light(pen, tip, c, w, IVORY, hold);
        if (!bent) { star(pen, c, 0.5, age, f.id, 7); return; }
        // O segundo trecho se abre em três cores e volta a se juntar no fim: é a refração.
        Vec3 d = end.subtract(c).normalize(), s = side(d), u = s.cross(d).normalize();
        int[] tone = {VIOLET, IVORY, BRASS};
        final int n = 10;
        for (int k = -1; k <= 1; k++) {
            Vec3 off = s.scale(k * 0.8).add(u.scale(k * 0.6));
            Vec3 prev = c;
            for (int i = 1; i <= n; i++) {
                double t = i / (double) n;
                Vec3 p = c.lerp(end, t).add(off.scale(0.20 * Math.sin(Math.PI * t)));
                if (k == 0) light(pen, prev, p, w * 0.9, IVORY, hold);
                else {
                    pen.tube(prev, p, w * 1.2, w * 1.2, tone[k + 1], hold * 0.35f, 0);
                    pen.tube(prev, p, w * 0.42, w * 0.42, tone[k + 1], hold * 0.95f, 0.02);
                }
                prev = p;
            }
        }
        if (age < 3) crystal(pen, c, 0.42 + 0.10 * age, age * 0.9, 1 - age * 0.18f, 1);
        else shards(pen, c, 0.8, age - 3, 9, f.id, 10); // o cristal se parte depois de deixar a luz passar
        for (int i = 0; i < 6; i++) { // reflexos curtos nas faces
            double t = rnd(f.id, i) * Math.PI * 2, e = rnd(f.id, i + 20) * 2 - 1;
            Vec3 o = new Vec3(Math.cos(t) * Math.sqrt(1 - e * e), e, Math.sin(t) * Math.sqrt(1 - e * e));
            pen.tube(c.add(o.scale(0.3)), c.add(o.scale(0.3 + 0.8 * in(age, 3))), 0.03 * hold, 0.004, tone[i % 3], hold * 0.8f, 0.02);
        }
        star(pen, end, 0.5, age, f.id, 7);
    }

    private static void spark(Telegraph.Pen pen, Fx f, float age) {
        Vec3 a = f.at(0), b = f.at(3);
        float fade = out(age, 7);
        double len = Math.max(0.01, a.distanceTo(b));
        // O dano já aconteceu: o caco é visto chegando e o traço fica atrás dele por um instante.
        double head = Math.min(1, 0.55 + age * 0.45), tail = Math.max(0, head - 3.2 / len - (1 - fade));
        Vec3 h = a.lerp(b, head), t = a.lerp(b, Mth.clamp(tail + age * 0.12, 0, head));
        pen.tube(t, h, 0.01, 0.10, DEEP, fade * 0.35f, 0);
        pen.tube(t, h, 0.004, 0.045, VIOLET, fade * 0.9f, 0.02);
        pen.tube(t, h, 0.002, 0.018, WHITE, fade, 0.03);
        if (age < 1.6f) crystal(pen, h, 0.17, age * 2, 1, 0.8f);
        star(pen, a, 0.22, age, f.id, 4);
    }

    /** Estrela de seis pontas finas, curta. */
    private static void star(Telegraph.Pen pen, Vec3 c, double size, float age, int id, float life) {
        float a = out(age, life);
        if (a <= 0.01f) return;
        for (int i = 0; i < 6; i++) {
            double t = rnd(id, i) * Math.PI * 2, e = rnd(id, i + 9) * 2 - 1, q = Math.sqrt(1 - e * e);
            Vec3 o = new Vec3(Math.cos(t) * q, e, Math.sin(t) * q);
            pen.tube(c, c.add(o.scale(size * (0.5 + in(age, 2)))), size * 0.07 * a, 0.002, i % 2 == 0 ? IVORY : VIOLET, a, 0.04);
        }
    }

    /** O choque: um aro que se abre virado para a lente e oito riscos. É o que diferencia acertar de errar. */
    private static void flash(Telegraph.Pen pen, Vec3 c, double size, float age, Vec3 cam) {
        float a = out(age, 7);
        if (a <= 0.01f) return;
        Vec3 to = cam.subtract(c).normalize(), r = to.cross(UP).normalize(), u = r.cross(to).normalize(), m = c.add(to.scale(0.25));
        double open = size * (0.25 + 0.65 * Math.sqrt(in(age, 6)));
        final int n = 18;
        Vec3 prev = null;
        for (int i = 0; i <= n; i++) {
            double t = Math.PI * 2 * i / n;
            Vec3 p = m.add(r.scale(Math.cos(t) * open)).add(u.scale(Math.sin(t) * open));
            if (prev != null) pen.tube(prev, p, 0.05 * a * size, 0.05 * a * size, VIOLET, a * 0.9f, 0.01);
            prev = p;
        }
        for (int i = 0; i < 8; i++) {
            double t = i * Math.PI / 4 + 0.3, reach = size * (i % 2 == 0 ? 1.15 : 0.7) * (0.6 + 0.4 * in(age, 3));
            Vec3 o = r.scale(Math.cos(t)).add(u.scale(Math.sin(t)));
            pen.tube(m.add(o.scale(size * 0.12)), m.add(o.scale(reach)), 0.075 * a * size, 0.004, i % 2 == 0 ? WHITE : IVORY, a, 0.03);
        }
    }

    /** Lascas que voam e caem. */
    private static void shards(Telegraph.Pen pen, Vec3 c, double size, float age, float life, int id, int n) {
        float a = Mth.clamp((1 - age / life) * 1.8f, 0, 1);
        if (age < 0 || a <= 0.01f) return;
        for (int i = 0; i < n; i++) {
            double t = rnd(id, i) * Math.PI * 2, e = rnd(id, i + 31) * 1.6 - 0.5, sp = (0.05 + 0.10 * rnd(id, i + 57)) * size;
            Vec3 v = new Vec3(Math.cos(t), e, Math.sin(t)).scale(sp), p = c.add(v.scale(age)).add(0, -0.006 * age * age, 0);
            double turn = age * (0.5 + rnd(id, i + 80)) + t, l = 0.09 * size * (0.6 + rnd(id, i + 40));
            Vec3 ax = new Vec3(Math.cos(turn), Math.sin(turn * 0.7), Math.sin(turn)).normalize(), s = side(ax).scale(l * 0.4);
            pen.quad(p.add(ax.scale(l)), p.add(s), p.subtract(ax.scale(l)), p.subtract(s), i % 3 == 0 ? WHITE : i % 3 == 1 ? VIOLET : IVORY, a * 0.85f);
        }
    }

    // ------------------------------------------------------------------ papel
    /** Folha com margem e letras, curvada em quatro tiras. {@code u} e {@code v} são meia largura e meia altura. */
    private static void sheet(Telegraph.Pen pen, Vec3 c, Vec3 u, Vec3 v, double bend, float alpha) {
        Vec3 n = u.cross(v).normalize();
        final int k = 4;
        for (int i = 0; i < k; i++) {
            double a = i * 2.0 / k - 1, b = (i + 1) * 2.0 / k - 1;
            Vec3 p = c.add(u.scale(a)).add(n.scale(bend * a * a)), q = c.add(u.scale(b)).add(n.scale(bend * b * b));
            int tone = mix(PAPER, i % 2 == 0 ? WHITE : BRASS, 0.18f);
            pen.quad(p.add(v), q.add(v), q.subtract(v), p.subtract(v), tone, alpha);
            for (int r = 0; r < 3; r++) { // três linhas de letras
                if ((i + r) % 4 == 3) continue;
                Vec3 h = v.scale(0.5 - r * 0.45), t = v.scale(0.06), o = n.scale(0.012);
                for (int s = -1; s <= 1; s += 2) pen.quad(p.lerp(q, 0.12).add(h).add(t).add(o.scale(s)), p.lerp(q, 0.88).add(h).add(t).add(o.scale(s)),
                        p.lerp(q, 0.88).add(h).subtract(t).add(o.scale(s)), p.lerp(q, 0.12).add(h).subtract(t).add(o.scale(s)), INK, alpha * 0.8f);
            }
            pen.tube(p.add(v), q.add(v), 0.012, 0.012, DEEP, alpha, 0.01);
            pen.tube(p.subtract(v), q.subtract(v), 0.012, 0.012, DEEP, alpha, 0.01);
        }
    }

    private static Vec3 flight(Fx f, double k) { return f.at(0).add(f.at(3).scale(f.v[9] * k)).add(f.at(6).scale(Math.sin(Math.PI * k))); }

    /** A folha segue a mesma curva que o servidor mede. */
    private static void page(Telegraph.Pen pen, Fx f, float age) {
        double k = Math.min(1, age / f.v[10]);
        Vec3 d = f.at(3), s = side(d), lean = f.at(6).normalize();
        float a = age <= f.v[10] ? 1 : out(age - f.v[10], 2);
        for (int i = 3; i >= 0; i--) {
            double q = k - i * 0.075;
            if (q < 0) continue;
            Vec3 c = flight(f, q), u = d.scale(0.30).add(lean.scale(0.10 * Math.cos(Math.PI * q)));
            double roll = q * 9;
            Vec3 v = s.scale(Math.cos(roll) * 0.20).add(UP.scale(Math.sin(roll) * 0.20));
            if (i == 0) sheet(pen, c, u, v, 0.07 * Math.sin(age * 1.9), a);
            else pen.quad(c.add(u).add(v), c.subtract(u).add(v), c.subtract(u).subtract(v), c.add(u).subtract(v), i % 2 == 0 ? VIOLET : IVORY, a * (0.32f - i * 0.08f));
        }
        Vec3 prev = null;
        for (int i = 0; i <= 5; i++) { // o ar cortado atrás dela
            double q = Math.max(0, k - 0.32 + i * 0.064);
            Vec3 p = flight(f, q);
            if (prev != null) pen.tube(prev, p, 0.006 * i, 0.006 * (i + 1), IVORY, a * 0.15f * i, 0);
            prev = p;
        }
    }

    /** Contato do papel: dois talhos cruzados e retalhos. */
    private static void cut(Telegraph.Pen pen, Fx f, float age, Vec3 cam) {
        Vec3 c = f.at(0);
        double z = f.v[3];
        float a = out(age, 7);
        Vec3 to = cam.subtract(c).normalize(), r = to.cross(UP).normalize(), u = r.cross(to).normalize(), m = c.add(to.scale(0.3));
        for (int i = 0; i < 2; i++) {
            float at = Mth.clamp(age * 0.9f - i * 0.6f, 0, 1);
            if (at <= 0) continue;
            Vec3 d = r.scale(i == 0 ? 0.92 : -0.86).add(u.scale(0.42)).scale(z), p = m.subtract(d), q = m.subtract(d).add(d.scale(2 * at)), mid = p.lerp(q, 0.5);
            pen.tube(p, mid, 0.004, 0.10 * z * a, DEEP, a * 0.6f, 0);
            pen.tube(mid, q, 0.10 * z * a, 0.004, DEEP, a * 0.6f, 0);
            pen.tube(p, mid, 0.002, 0.05 * z * a, WHITE, a, 0.03);
            pen.tube(mid, q, 0.05 * z * a, 0.002, WHITE, a, 0.03);
        }
        scraps(pen, c, z, age, 8, f.id, 7);
    }

    /** Retalhos que balançam ao cair. */
    private static void scraps(Telegraph.Pen pen, Vec3 c, double size, float age, float life, int id, int n) {
        float a = Mth.clamp((1 - age / life) * 1.6f, 0, 1);
        if (a <= 0.01f) return;
        for (int i = 0; i < n; i++) {
            double t = rnd(id, i) * Math.PI * 2, sp = 0.045 * size * (0.5 + rnd(id, i + 12)), sway = Math.sin(age * 0.8 + t) * 0.06;
            Vec3 p = c.add(Math.cos(t) * sp * age + sway, (0.05 - 0.007 * age) * age * (0.4 + rnd(id, i + 5)), Math.sin(t) * sp * age);
            double turn = age * 0.45 + t, l = 0.06 + 0.05 * rnd(id, i + 23);
            Vec3 u = new Vec3(Math.cos(turn), 0.4 * Math.sin(turn * 1.3), Math.sin(turn)).scale(l), v = new Vec3(-Math.sin(turn), 0.5, Math.cos(turn)).scale(l * 0.7);
            pen.quad(p.add(u).add(v), p.subtract(u).add(v), p.subtract(u).subtract(v), p.add(u).subtract(v), i % 3 == 0 ? VIOLET : PAPER, a);
        }
    }

    /** Aro rente ao chão até a parte {@code part} da volta. */
    private static void ring(Telegraph.Pen pen, Vec3 c, double r, double w, double part, int rgb, float alpha) {
        final int n = 40;
        for (int i = 0; i < n * part; i++) {
            double a = Math.PI * 2 * i / n, b = Math.PI * 2 * Math.min(n * part, i + 1) / n;
            Vec3 p = new Vec3(Math.cos(a), 0, Math.sin(a)), q = new Vec3(Math.cos(b), 0, Math.sin(b));
            pen.quad(c.add(p.scale(r - w)), c.add(p.scale(r + w)), c.add(q.scale(r + w)), c.add(q.scale(r - w)), rgb, alpha);
        }
    }

    /** Doze letras em volta, da primeira até a parte {@code part}. Cada uma são dois ou três traços. */
    private static void glyphs(Telegraph.Pen pen, Vec3 c, double r, double turn, double part, float alpha) {
        for (int i = 0; i < 12; i++) {
            float on = (float) Mth.clamp(part * 12 - i, 0, 1);
            if (on <= 0) return;
            double a = turn + i * Math.PI / 6;
            Vec3 o = new Vec3(Math.cos(a), 0, Math.sin(a)), s = new Vec3(-o.z, 0, o.x), m = c.add(o.scale(r * 0.8)).add(0, 0.015, 0);
            double h = r * 0.095;
            pen.strip(m.subtract(o.scale(h)), m.add(o.scale(h * (2 * on - 1))), s, 0.022, IVORY, alpha, 0);
            Vec3 bar = m.add(o.scale(h * (rnd(7, i) - 0.5)));
            pen.strip(bar.subtract(s.scale(h * 0.8)), bar.add(s.scale(h * (rnd(7, i + 12) > 0.5 ? 0.8 : 0.1))), o, 0.018, VIOLET, alpha, 0.004);
            if (rnd(7, i + 24) > 0.4) pen.strip(m.add(o.scale(h)), m.add(o.scale(h * 0.3)).add(s.scale(h * 0.9)), o, 0.018, IVORY, alpha, 0.004);
        }
    }

    /** O selo se escreve: a margem corre, as letras entram uma a uma e o miolo se preenche. Cheio, está armado. */
    private static void seal(Telegraph.Pen pen, Fx f, float age) {
        Vec3 c = f.at(0);
        double r = f.v[3], k = Mth.clamp(age / Math.max(1, f.v[4]), 0, 1);
        float left = f.v[5] - age, a = in(left, 8);
        boolean set = age >= f.v[4];
        float beat = set ? 0.5f + 0.5f * Mth.sin((age - f.v[4]) * 0.22f) : 0, ready = set ? out(age - f.v[4], 7) : 0;
        disc(pen, c, r * 0.68 * Math.sqrt(k), INK, a * (0.34f + 0.10f * beat));
        ring(pen, c.add(0, 0.006, 0), r, 0.055, k, IVORY, a * 0.95f);
        ring(pen, c.add(0, 0.004, 0), r * 0.94, 0.02, k, VIOLET, a * 0.9f);
        ring(pen, c.add(0, 0.008, 0), r * 0.68, 0.025, k, VIOLET, a * 0.9f);
        glyphs(pen, c, r, set ? (age - f.v[4]) * 0.012 : 0, k, a * 0.95f);
        // O livro aberto no meio: as duas folhas ainda deitadas.
        double w = r * 0.30 * k, h = r * 0.36 * k;
        for (int s = -1; s <= 1; s += 2) {
            Vec3 p = c.add(s * 0.03, 0.02, 0), q = c.add(s * (w + 0.03), 0.02 + 0.04 * beat, 0), z = new Vec3(0, 0, h);
            pen.quad(p.add(z), q.add(z), q.subtract(z), p.subtract(z), PAPER, a * 0.55f);
            for (int i = 0; i < 3; i++) pen.strip(p.lerp(q, 0.15).add(0, 0, h * (0.5 - i * 0.5)), p.lerp(q, 0.85).add(0, 0, h * (0.5 - i * 0.5)), new Vec3(0, 0, 1), 0.02, INK, a * 0.8f, 0.012);
        }
        if (ready > 0.01f) ring(pen, c.add(0, 0.03, 0), r * (1 + 0.12 * (1 - ready)), 0.10 * ready, 1, WHITE, ready); // armou
    }

    private static void disc(Telegraph.Pen pen, Vec3 c, double r, int rgb, float alpha) {
        for (int i = 0; i < 20; i += 1) {
            double a = Math.PI * i / 10, b = Math.PI * (i + 1) / 10;
            pen.quad(c, c.add(Math.cos(a) * r, 0, Math.sin(a) * r), c.add(Math.cos(b) * r, 0, Math.sin(b) * r), c, rgb, alpha);
        }
    }

    /** Duas folhas grandes, presas à lombada no chão, fecham sobre o alvo. Encontram-se no tick em que o servidor fere. */
    private static void fold(Telegraph.Pen pen, Fx f, float age) {
        Vec3 c = f.at(0), spine = new Vec3(f.v[4], 0, f.v[5]).normalize(), out = side(spine);
        double r = f.v[3], k = Mth.clamp(age / f.v[6], 0, 1), swing = k * k * (3 - 2 * k) * Math.toRadians(86);
        float after = age - f.v[6], a = after < 4 ? 0.95f : 0.95f * (1 - in(after - 4, 6));
        if (after > 0 && after < 3) swing -= Math.toRadians(5) * Math.sin(after / 3 * Math.PI); // o tranco da batida
        double h = Math.max(1.1, r * 0.62);
        for (int s = -1; s <= 1; s += 2) {
            Vec3 lean = out.scale(s * Math.cos(swing)).add(UP.scale(Math.sin(swing)));
            sheet(pen, c.add(lean.scale(h)).add(out.scale(s * 0.05)), spine.scale(r * 0.82), lean.scale(h), 0.16 * (1 - k) * s, a);
        }
        pen.tube(c.subtract(spine.scale(r * 0.86)), c.add(spine.scale(r * 0.86)), 0.05, 0.05, DEEP, a, 0.01);
        if (after < 0) return;
        float b = out(after, 7);
        ring(pen, c.add(0, 0.05, 0), r * (0.55 + 0.75 * Math.sqrt(in(after, 7))), 0.10 * b, 1, IVORY, b);
        for (int s = -1; s <= 1; s += 2) { // o ar espremido sai pelas pontas da lombada
            Vec3 e = c.add(spine.scale(s * r * 0.85)).add(0, h * 0.8, 0);
            for (int i = -1; i <= 1; i++) pen.tube(e.add(0, i * h * 0.45, 0), e.add(spine.scale(s * (0.4 + 1.1 * in(after, 4)))).add(0, i * h * 0.75, 0), 0.06 * b, 0.004, i == 0 ? WHITE : VIOLET, b, 0.02);
        }
        scraps(pen, c.add(0, h * 1.6, 0), 1.6, after, 13, f.id, 12);
    }

    /** Linha de atraso do apoio: uma frase escrita no chão. */
    private static void line(Telegraph.Pen pen, Fx f, float age) {
        Vec3 a = f.at(0), b = f.at(3), d = b.subtract(a).normalize(), s = side(d);
        double k = in(age, 5), len = a.distanceTo(b);
        float al = in(f.v[6] - age, 8);
        Vec3 end = a.lerp(b, k);
        pen.strip(a.add(s.scale(0.16)), end.add(s.scale(0.16)), s, 0.03, IVORY, al * 0.95f, 0.01);
        pen.strip(a.subtract(s.scale(0.16)), end.subtract(s.scale(0.16)), s, 0.03, VIOLET, al * 0.95f, 0.01);
        for (int i = 0; i < 14 * k; i++) {
            Vec3 m = a.add(d.scale(len * (i + 0.5) / 14));
            double tall = 0.05 + 0.06 * rnd(3, i);
            pen.strip(m.subtract(s.scale(tall)), m.add(s.scale(tall)), d, 0.02, i % 3 == 0 ? VIOLET : IVORY, al, 0.014);
        }
    }

    private static int mix(int a, int b, float k) {
        int r = Math.round(Mth.lerp(k, a >> 16 & 255, b >> 16 & 255)), g = Math.round(Mth.lerp(k, a >> 8 & 255, b >> 8 & 255)), l = Math.round(Mth.lerp(k, a & 255, b & 255));
        return r << 16 | g << 8 | l;
    }
}
