package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.ohm.OhmMod;
import com.ohm.client.ClientState;
import com.ohm.combat.Cue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * 0.8.0 (doc 018 §2): sinais de ataque em malha, no mundo e com profundidade. Não usam partículas (a opção de
 * partículas do jogo não os apaga) e uma parede os esconde. As medidas do terreno são tiradas uma vez por tick; o quadro
 * só anima.
 *
 * <ul>
 *   <li><b>Azul:</b> dois arcos presos à mandíbula ou à garra, com contorno escuro, que se encontram no instante do aparo.</li>
 *   <li><b>Vermelho:</b> V no dorso e faixa no chão até o fim real da investida. Tracejada enquanto mira; cheia, com
 *       setas correndo, quando a direção trava.</li>
 *   <li><b>Âmbar:</b> anel que avança e para nas pedras, ou fissuras em leque que respiram até a repetição.</li>
 * </ul>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Telegraph {
    private static final int DARK = 0x080B12, BLUE = 0x7CC4FF, BLUE_HOT = 0xEAF7FF, RED = 0xFF4A3A, RED_DEEP = 0xB81A18, AMBER = 0xFFB04A, AMBER_HOT = 0xFFE9B8;
    private static final int RING_STEPS = 48;
    private static final double RANGE = 48;

    /** Medidas do terreno de um sinal, refeitas a cada tick. */
    private static final class Shot {
        LivingEntity who;
        Cue.Source source;
        /** Faixa: {x, y, z} do eixo e a altura do chão nas duas bordas a cada meio bloco. */
        double free;
        double[] ringFree;
        double[] fanFree;
    }

    private static List<Shot> shots = List.of();

    private Telegraph() {}

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !ClientState.inCampaign()) { shots = List.of(); return; }
        if (mc.isPaused()) return;
        List<Shot> now = new ArrayList<>();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof Cue.Source src) || !(e instanceof LivingEntity le) || e.distanceToSqr(mc.player) > RANGE * RANGE) continue;
            Cue c = src.cue(1);
            if (c == null) continue;
            Shot s = new Shot();
            s.who = le;
            s.source = src;
            switch (c.kind()) {
                case BLUE -> {
                    s.fanFree = new double[Cue.FAN_RAYS];
                    for (int i = 0; i < Cue.FAN_RAYS; i++) s.fanFree[i] = Cue.fanRay(mc.level, e, c.origin(), Cue.fanAngle(c.yaw(), c.half(), i), c.reach());
                }
                case RED -> s.free = Cue.lane(mc.level, e, c.origin(), Cue.dir(c.yaw()), c.reach(), c.half(), src.heights());
                case AMBER_RING -> {
                    s.ringFree = new double[RING_STEPS + 1];
                    for (int i = 0; i <= RING_STEPS; i++)
                        s.ringFree[i] = i == RING_STEPS ? s.ringFree[0] : Cue.ring(mc.level, e, c.origin(), i * Mth.TWO_PI / RING_STEPS, c.reach(), e.getY());
                }
                case AMBER_FAN -> {
                    s.fanFree = new double[Cue.FAN_RAYS];
                    for (int i = 0; i < Cue.FAN_RAYS; i++) s.fanFree[i] = Cue.fanRay(mc.level, e, c.origin(), Cue.fanAngle(c.yaw(), c.half(), i), c.reach());
                }
                default -> { }
            }
            now.add(s);
        }
        shots = now;
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        Entity locked = mc.level == null ? null : LockMark.target();
        if (shots.isEmpty() && locked == null || mc.level == null) return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        RenderType type = RenderType.debugQuads();
        Pen pen = new Pen(buf.getBuffer(type), pose.last().pose(), cam);
        for (Shot s : shots) {
            if (!s.who.isAlive() || s.who.isRemoved()) continue;
            Cue c = s.source.cue(pt);
            if (c == null || c.age() > c.until()) continue;
            switch (c.kind()) {
                case BLUE -> { blue(pen, s, c, pt); reach(pen, mc.level, s, c); }
                case RED -> red(pen, mc.level, s, c, pt);
                case AMBER_RING -> ring(pen, mc.level, s, c);
                case AMBER_FAN -> fan(pen, mc.level, s, c);
            }
        }
        if (locked != null) LockMark.draw(pen, locked, pt, mc.player.tickCount + pt);
        buf.endBatch(type);
        pose.popPose();
    }

    // ------------------------------------------------------------------ azul
    private static void blue(Pen pen, Shot s, Cue c, float pt) {
        double[] jaw = s.source.jaw();
        Vec3 f = Cue.dir(Mth.rotLerp(pt, s.who.yBodyRotO, s.who.yBodyRot)), r = new Vec3(-f.z, 0, f.x), up = new Vec3(0, 1, 0);
        Vec3 at = s.who.getPosition(pt).add(f.scale(jaw[1])).add(0, jaw[0], 0);
        float u = Mth.clamp(c.age() / Math.max(1, c.contact()), 0, 1);
        float in = Mth.clamp(c.age() / 3f, 0, 1);
        double size = jaw[2], gap = size * 1.05 * (1 - u * u * (3 - 2 * u)); // abertos → encostados no contato
        boolean hit = c.age() >= c.contact() - 2.5f;
        int col = hit ? BLUE_HOT : BLUE;
        double w = size * (hit ? 0.17 : 0.13);
        for (int sg = -1; sg <= 1; sg += 2) {
            Vec3 center = at.add(r.scale(sg * gap));
            final int n = 14;
            Vec3 prev = null;
            double pw = 0;
            for (int i = 0; i <= n; i++) {
                double a = (i / (double) n * 2 - 1) * 1.25;            // meia-lua: aberta para dentro
                Vec3 p = center.add(r.scale(sg * Math.cos(a) * size - sg * size * 0.35)).add(up.scale(Math.sin(a) * size)).add(f.scale(0.22 * size * Math.cos(a)));
                double tw = w * (0.25 + 0.75 * Math.cos(a * 1.05));
                if (prev != null) {
                    pen.tube(prev, p, pw * 1.9, tw * 1.9, DARK, 0.75f * in, -0.02);
                    pen.tube(prev, p, pw, tw, col, in, 0.02);
                    pen.tube(prev, p, pw * 0.4, tw * 0.4, BLUE_HOT, in, 0.035);
                }
                prev = p;
                pw = tw;
            }
        }
        if (hit) { // o encontro: um traço vertical claro
            pen.tube(at.add(0, -size * 1.1, 0), at.add(0, size * 1.1, 0), w * 0.5, w * 0.5, BLUE_HOT, 0.95f, 0.05);
        }
    }

    /** 0.10.3: até onde o golpe azul chega, com o avanço. Borda pontilhada enquanto ela mira, cheia quando a direção trava. */
    private static void reach(Pen pen, Level lvl, Shot s, Cue c) {
        if (c.reach() <= 0 || s.fanFree == null) return;
        float in = Mth.clamp(c.age() / 4f, 0, 1);
        final int sub = 3, n = (Cue.FAN_RAYS - 1) * sub;
        double start = Math.min(c.reach() * 0.6, s.who.getBbWidth() * 0.5);
        Vec3 prev = null, prevIn = null;
        for (int i = 0; i <= n; i++) {
            int k = Math.min(Cue.FAN_RAYS - 2, i / sub);
            double free = i % sub == 0 ? s.fanFree[i / sub] : Math.min(s.fanFree[k], s.fanFree[k + 1]); // atrás da pedra não há golpe
            double a = Math.toRadians(c.yaw() + 90 + (i / (double) n * 2 - 1) * c.half());
            Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a));
            Vec3 out = c.origin().add(d.scale(Math.max(start, free))), near = c.origin().add(d.scale(start));
            out = at(out, ground(lvl, out, c.origin().y));
            near = at(near, ground(lvl, near, c.origin().y));
            if (prev != null) {
                if (c.locked()) pen.quad(up(prevIn, 0.025), up(near, 0.025), up(out, 0.025), up(prev, 0.025), BLUE, 0.16f * in);
                if (c.locked() || i % 2 == 0) {
                    pen.strip(prev, out, d, 0.13, DARK, 0.55f * in, 0.035);
                    pen.strip(prev, out, d, 0.06, c.locked() ? BLUE_HOT : BLUE, 0.95f * in, 0.05);
                }
            }
            if (c.locked() && (i == 0 || i == n)) pen.strip(near, out, new Vec3(-d.z, 0, d.x), 0.06, BLUE, 0.9f * in, 0.05);
            prev = out;
            prevIn = near;
        }
    }

    // ------------------------------------------------------------------ vermelho
    private static void red(Pen pen, Level lvl, Shot s, Cue c, float pt) {
        float in = Mth.clamp(c.age() / 4f, 0, 1);
        Vec3 pos = s.who.getPosition(pt);
        // Dorso: V cravado nas costas, da nuca às ancas, visto por cima e de frente.
        double[] back = s.source.back();
        Vec3 bf = Cue.dir(Mth.rotLerp(pt, s.who.yBodyRotO, s.who.yBodyRot)), br = new Vec3(-bf.z, 0, bf.x);
        double pulse = c.locked() ? 1.15 : 1 + 0.08 * Math.sin(c.age() * 0.7);
        Vec3 low = pos.add(0, back[0], 0).add(bf.scale(back[1] * 0.35));
        for (int sg = -1; sg <= 1; sg += 2) {
            Vec3 tip = low.add(br.scale(sg * back[1] * 0.55 * pulse)).add(bf.scale(-back[1] * 0.45)).add(0, back[1] * 0.75 * pulse, 0);
            pen.tube(low, tip, back[1] * 0.17, back[1] * 0.10, DARK, 0.8f * in, -0.02);
            pen.tube(low, tip, back[1] * 0.09, back[1] * 0.05, c.locked() ? RED : RED_DEEP, in, 0.02);
        }
        // Chão: da frente do corpo ao fim real da investida.
        Vec3 d = Cue.dir(c.yaw()), side = new Vec3(-d.z, 0, d.x);
        double start = s.who.getBbWidth() * 0.4, end = Math.max(start + 0.6, s.free), half = c.half();
        double step = 0.5;
        float flow = c.age() * 0.16f;
        double[] prev = null;
        for (double t = start; t <= end + 1e-3; t += step) {
            Vec3 m = c.origin().add(d.scale(t)), l = m.add(side.scale(-half)), rr = m.add(side.scale(half));
            double[] y = {ground(lvl, l, c.origin().y), ground(lvl, m, c.origin().y), ground(lvl, rr, c.origin().y)};
            if (prev != null) {
                Vec3 a = c.origin().add(d.scale(t - step));
                int k = (int) Math.round((t - start) / step);
                boolean dash = c.locked() || k % 3 != 0;
                Vec3 la = at(a.add(side.scale(-half)), prev[0]), lb = at(l, y[0]), ra = at(a.add(side.scale(half)), prev[2]), rb = at(rr, y[2]);
                if (dash) {
                    pen.strip(la, lb, side, 0.13, DARK, 0.6f * in, 0.035);
                    pen.strip(ra, rb, side, 0.13, DARK, 0.6f * in, 0.035);
                    pen.strip(la, lb, side, 0.065, RED, 0.95f * in, 0.05);
                    pen.strip(ra, rb, side, 0.065, RED, 0.95f * in, 0.05);
                }
                if (c.locked()) pen.quad(up(la, 0.025), up(ra, 0.025), up(rb, 0.025), up(lb, 0.025), RED_DEEP, 0.30f);
                // Setas: param enquanto ele mira, correm quando trava.
                double phase = c.locked() ? (k - flow * 4) % 5 : k % 5;
                if (phase < 0) phase += 5;
                if (phase < 1 && t + 0.6 < end) {
                    double mid = (y[1] + prev[1]) / 2;
                    Vec3 tip = at(m.add(d.scale(0.35)), mid), al = at(m.add(d.scale(-0.35)).add(side.scale(-half * 0.55)), mid), ar = at(m.add(d.scale(-0.35)).add(side.scale(half * 0.55)), mid);
                    pen.strip(al, tip, d, 0.10, RED, (c.locked() ? 0.95f : 0.55f) * in, 0.055);
                    pen.strip(ar, tip, d, 0.10, RED, (c.locked() ? 0.95f : 0.55f) * in, 0.055);
                }
            }
            prev = y;
        }
        // Barra do fim: até aqui ele chega.
        Vec3 e = c.origin().add(d.scale(end));
        double ey = ground(lvl, e, c.origin().y);
        pen.strip(at(e.add(side.scale(-half)), ey), at(e.add(side.scale(half)), ey), d, 0.10, RED, 0.95f * in, 0.05);
    }

    // ------------------------------------------------------------------ âmbar
    private static void ring(Pen pen, Level lvl, Shot s, Cue c) {
        if (s.ringFree == null) return;
        Vec3 o = c.origin();
        double base = s.who.getY();
        float in = Mth.clamp(c.age() / 6f, 0, 1);
        boolean wave = c.age() >= c.contact();
        double in0 = c.inner(), front = in0 + (c.reach() - in0) * (wave ? Mth.clamp((c.age() - c.contact()) / Math.max(1, c.until() - c.contact()), 0, 1) : Mth.clamp(c.age() / c.contact(), 0, 1));
        boolean low = c.low();
        for (int i = 0; i < RING_STEPS; i++) {
            double a0 = i * Mth.TWO_PI / RING_STEPS, a1 = (i + 1) * Mth.TWO_PI / RING_STEPS;
            double f0 = s.ringFree[i], f1 = s.ringFree[i + 1];
            boolean open = Math.min(f0, f1) >= c.reach() - 0.05;
            // Limite do alcance: arco contínuo; atrás da pedra ele some, e o vazio é o abrigo.
            if (open) arc(pen, lvl, o, base, a0, a1, c.reach(), 0.10, AMBER, 0.85f * in, true, low);
            if (in0 > 0 && Math.min(f0, f1) > in0) arc(pen, lvl, o, base, a0, a1, in0, 0.12, AMBER, 0.9f * in, true, low); // borda do abrigo do meio
            if (Math.min(f0, f1) >= front) arc(pen, lvl, o, base, a0, a1, front, wave ? 0.34 : 0.07, wave ? AMBER_HOT : AMBER, wave ? 0.95f : 0.55f * in, wave, low);
            double len = Math.min(f0, front) - in0;
            if (i % 4 == 0 && len > 0) crack(pen, lvl, o.add(Math.cos(a0) * in0, 0, Math.sin(a0) * in0), base, a0, len, 0.05 + (wave ? 0.05 : 0), AMBER, 0.8f * in, i, low);
        }
    }

    private static void arc(Pen pen, Level lvl, Vec3 o, double base, double a0, double a1, double r, double w, int col, float alpha, boolean dark, boolean low) {
        if (r < 0.4) return;
        Vec3 p = floor(lvl, o, base, a0, r), q = floor(lvl, o, base, a1, r);
        if (low && Math.max(p.y, q.y) > base + 0.6) return; // a pedra seca fica sem sinal
        Vec3 out = new Vec3(Math.cos((a0 + a1) / 2), 0, Math.sin((a0 + a1) / 2));
        if (dark) pen.strip(p, q, out, w * 1.8, DARK, alpha * 0.6f, 0.035);
        pen.strip(p, q, out, w, col, alpha, 0.05);
    }

    private static void fan(Pen pen, Level lvl, Shot s, Cue c) {
        if (s.fanFree == null) return;
        double base = s.who.getY();
        boolean struck = c.age() >= c.contact();
        // Antes da pata: contorno do leque. Depois dela: fissuras acesas que respiram mais rápido até a repetição.
        float k = struck ? Mth.clamp((c.age() - c.contact()) / Math.max(1, c.until() - c.contact()), 0, 1) : 0;
        float breath = struck ? 0.62f + 0.38f * Mth.sin(c.age() * (0.35f + 0.9f * k)) : 0.7f * Mth.clamp(c.age() / 5f, 0, 1);
        double grow = struck ? 1 : Mth.clamp(c.age() / c.contact(), 0.15, 1), in0 = c.inner();
        for (int i = 0; i < Cue.FAN_RAYS; i++) {
            double a = Cue.fanAngle(c.yaw(), c.half(), i), len = Math.max(in0, s.fanFree[i] * grow);
            boolean edge = i == 0 || i == Cue.FAN_RAYS - 1;
            if (struck) crack(pen, lvl, c.origin().add(Math.cos(a) * in0, 0, Math.sin(a) * in0), base, a, len - in0, 0.09 + 0.07 * k, k > 0.85f ? AMBER_HOT : AMBER, breath, i * 7, false);
            else if (edge) {
                Vec3 from = c.origin(), out = new Vec3(-Math.sin(a), 0, Math.cos(a));
                for (double t = Math.max(0.4, in0); t < len; t += 0.8) {
                    if (!c.locked() && (int) (t / 0.8) % 2 == 1) continue;
                    pen.strip(floor(lvl, from, base, a, t), floor(lvl, from, base, a, Math.min(len, t + 0.8)), out, 0.08, AMBER, breath, 0.05);
                }
            }
            if (i < Cue.FAN_RAYS - 1) { // fecho do leque no alcance real
                double b = Cue.fanAngle(c.yaw(), c.half(), i + 1), lb = Math.max(in0, s.fanFree[i + 1] * grow);
                Vec3 p = floor(lvl, c.origin(), base, a, len), q = floor(lvl, c.origin(), base, b, lb);
                pen.strip(p, q, new Vec3(Math.cos(a), 0, Math.sin(a)), 0.09, AMBER, breath * 0.9f, 0.05);
                if (in0 > 0) pen.strip(floor(lvl, c.origin(), base, a, in0), floor(lvl, c.origin(), base, b, in0), new Vec3(Math.cos(a), 0, Math.sin(a)), 0.12, AMBER, breath, 0.05); // daqui para dentro é seguro
            }
        }
    }

    /** Fissura: linha quebrada sempre com o mesmo desenho, contorno escuro e miolo claro. */
    private static void crack(Pen pen, Level lvl, Vec3 o, double base, double a, double len, double w, int col, float alpha, int seed, boolean low) {
        Vec3 out = new Vec3(-Math.sin(a), 0, Math.cos(a)), prev = null;
        int n = Math.max(1, (int) (len / 0.7));
        for (int i = 0; i <= n; i++) {
            double t = len * i / n, jag = i == 0 || i == n ? 0 : 0.22 * Math.sin(seed * 1.7 + i * 2.3);
            Vec3 p = floor(lvl, o.add(out.scale(jag)), base, a, t);
            if (low && p.y > base + 0.6) { prev = null; continue; }
            if (prev != null) {
                double ww = w * (1.15 - 0.6 * t / Math.max(1, len));
                pen.strip(prev, p, out, ww * 2, DARK, alpha * 0.7f, 0.03);
                pen.strip(prev, p, out, ww, col, alpha, 0.045);
            }
            prev = p;
        }
    }

    // ------------------------------------------------------------------ chão
    private static Vec3 floor(Level lvl, Vec3 o, double base, double a, double r) {
        Vec3 p = new Vec3(o.x + Math.cos(a) * r, base, o.z + Math.sin(a) * r);
        return at(p, ground(lvl, p, base));
    }

    private static Vec3 at(Vec3 p, double y) { return new Vec3(p.x, y, p.z); }
    private static Vec3 up(Vec3 p, double y) { return p.add(0, y, 0); }

    /** Topo do chão perto da altura de referência (degraus de até dois blocos): três leituras de bloco, sem busca. */
    private static double ground(Level lvl, Vec3 p, double ref) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int y0 = Mth.floor(ref + 0.01);
        for (int y = y0 + 1; y >= y0 - 3; y--) {
            m.set(Mth.floor(p.x), y, Mth.floor(p.z));
            var shape = lvl.getBlockState(m).getCollisionShape(lvl, m);
            if (!shape.isEmpty()) return y + shape.max(net.minecraft.core.Direction.Axis.Y);
        }
        return ref;
    }

    /** Traços em cor cheia, sem textura nem luz do mundo; o teste de profundidade é o do tipo de desenho. */
    static final class Pen {
        private final VertexConsumer vc;
        private final Matrix4f m;
        private final Vec3 cam;

        Pen(VertexConsumer vc, Matrix4f m, Vec3 cam) {
            this.vc = vc;
            this.m = m;
            this.cam = cam;
        }

        void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int rgb, float alpha) {
            int col = ((int) (Mth.clamp(alpha, 0, 1) * 255) << 24) | rgb;
            for (Vec3 p : new Vec3[] {a, b, c, d}) vc.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setColor(col);
        }

        /** Fita deitada no chão entre dois pontos, com largura ao longo de {@code out}. */
        void strip(Vec3 a, Vec3 b, Vec3 out, double w, int rgb, float alpha, double lift) {
            Vec3 o = out.scale(w);
            quad(a.add(o).add(0, lift, 0), b.add(o).add(0, lift, 0), b.subtract(o).add(0, lift, 0), a.subtract(o).add(0, lift, 0), rgb, alpha);
        }

        /** Haste com corpo: fita virada para a lente mais uma cruzada, para ter volume de qualquer lado. {@code near} aproxima da lente. */
        void tube(Vec3 a, Vec3 b, double wa, double wb, int rgb, float alpha, double near) {
            Vec3 ax = b.subtract(a);
            if (ax.lengthSqr() < 1e-8) return;
            Vec3 to = cam.subtract(a.add(b).scale(0.5)).normalize(), s = ax.cross(to);
            if (s.lengthSqr() < 1e-8) return;
            s = s.normalize();
            Vec3 n = to.scale(near), t = ax.cross(s).normalize();
            quad(a.add(s.scale(wa)).add(n), b.add(s.scale(wb)).add(n), b.subtract(s.scale(wb)).add(n), a.subtract(s.scale(wa)).add(n), rgb, alpha);
            quad(a.add(t.scale(wa * 0.7)).add(n), b.add(t.scale(wb * 0.7)).add(n), b.subtract(t.scale(wb * 0.7)).add(n), a.subtract(t.scale(wa * 0.7)).add(n), rgb, alpha * 0.8f);
        }
    }
}
