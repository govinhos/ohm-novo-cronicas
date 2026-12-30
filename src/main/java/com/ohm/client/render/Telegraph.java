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
 *   <li><b>0.10.26:</b> círculo vermelho com dentes no chão, linha âmbar entre dois pontos e segundo aro tracejado. O que o golpe deixou no mundo
 *       ({@link Cue.Source#extra}) é desenhado junto, cada um no próprio relógio.</li>
 *   <li><b>0.10.27, chefes ({@link Cue.Source#veiled}):</b> nada de contorno nem de enchimento durante o preparo. Desde a 0.10.29 há uma marca
 *       miúda aos pés do chefe, que diz a forma e o rumo do golpe e escurece quando a direção trava. Nos últimos ticks, uma fissura curta, uma sombra ou um
 *       brilho pequeno no aço, em cores apagadas. O dano, o alcance e o tempo são os mesmos.</li>
 *   <li><b>0.10.50, aviso cheio ({@link Cue.Source#vivid}, Ezran primeiro):</b> a forma toda desde o começo, na cor da resposta: âmbar sai ou apara, vermelho só sai,
 *       azul apara. O miolo enche até a borda no instante do contato, então o tempo se lê no chão; perto da hora clareia, e no contato estoura. Lugar seguro
 *       dentro de um anel tem borda clara tracejada.</li>
 * </ul>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Telegraph {
    private static final int DARK = 0x080B12, BLUE = 0x8FB8D6, BLUE_HOT = 0xE2EDF4, RED = 0xC8574A, RED_DEEP = 0x8E2A24, AMBER = 0xC99A5A, AMBER_HOT = 0xF0DDB4;
    /** 0.10.27: paleta dos chefes, tirada da pedra, do osso e do aço. */
    private static final int BONE = 0xB9A58C, ASH = 0x8F8A84, EMBER = 0xB04A3A;
    /** Ticks finais em que o chefe deixa ver onde o golpe cai. Antes disso só o corpo dele conta. */
    private static final float HINT = 13;
    private static final int RING_STEPS = 48;
    private static final double RANGE = 48;

    /** Medidas do terreno de um sinal, refeitas a cada tick. */
    private static final class Shot {
        LivingEntity who;
        Cue.Source source;
        /** Perigo solto: o número dele em {@link Cue.Source#extra}. O golpe do corpo é zero. */
        int loose;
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
            Cue main = src.cue(1);
            if (main != null) now.add(measure(mc.level, le, src, main, 0));
            for (Cue x : src.extra(1)) now.add(measure(mc.level, le, src, x, x.id()));
        }
        shots = now;
    }

    private static Shot measure(Level lvl, LivingEntity e, Cue.Source src, Cue c, int loose) {
        Shot s = new Shot();
        s.who = e;
        s.source = src;
        s.loose = loose;
        switch (c.kind()) {
            case BLUE -> {
                s.fanFree = new double[Cue.FAN_RAYS];
                for (int i = 0; i < Cue.FAN_RAYS; i++) s.fanFree[i] = c.low() ? c.reach() : Cue.fanRay(lvl, e, c.origin(), Cue.fanAngle(c.yaw(), c.half(), i), c.reach());
            }
            case RED -> s.free = Cue.lane(lvl, e, c.origin(), Cue.dir(c.yaw()), c.reach(), c.half(), src.heights());
            case AMBER_RING -> {
                s.ringFree = new double[RING_STEPS + 1];
                for (int i = 0; i <= RING_STEPS; i++)
                    s.ringFree[i] = i == RING_STEPS ? s.ringFree[0] : Cue.ring(lvl, e, c.origin(), i * Mth.TWO_PI / RING_STEPS, c.reach(), e.getY());
            }
            case AMBER_FAN -> {
                s.fanFree = new double[Cue.FAN_RAYS];
                for (int i = 0; i < Cue.FAN_RAYS; i++) s.fanFree[i] = c.low() ? c.reach() : Cue.fanRay(lvl, e, c.origin(), Cue.fanAngle(c.yaw(), c.half(), i), c.reach());
            }
            case RED_SPOT, AMBER_SPOT, AMBER_LINE -> { }
        }
        return s;
    }

    private static Cue read(Shot s, float pt) {
        pt = com.ohm.combat.Lei.part(s.who, pt);
        if (s.loose == 0) return s.source.cue(pt);
        for (Cue c : s.source.extra(pt)) if (c.id() == s.loose) return c;
        return null;
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        Entity locked = mc.level == null ? null : LockMark.target();
        if (shots.isEmpty() && locked == null && !Chains.any() && !BreachMark.any() || mc.level == null) return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        RenderType type = RenderType.debugQuads();
        Pen pen = new Pen(buf.getBuffer(type), pose.last().pose(), cam);
        Chains.draw(pen);
        BreachMark.draw(pen, pt);
        for (Shot s : shots) {
            if (!s.who.isAlive() || s.who.isRemoved()) continue;
            Cue c = read(s, pt);
            if (c == null || c.age() < 0 || c.age() > c.until()) continue;
            if (s.source.vivid()) { vivid(pen, mc.level, s, c, pt); continue; }
            if (s.source.veiled()) { veiled(pen, mc.level, s, c, pt); continue; }
            switch (c.kind()) {
                case BLUE -> { blue(pen, s, c, pt); reach(pen, mc.level, s, c); }
                case RED -> red(pen, mc.level, s, c, pt);
                case AMBER_RING -> ring(pen, mc.level, s, c);
                case AMBER_FAN -> fan(pen, mc.level, s, c);
                case RED_SPOT, AMBER_SPOT -> spot(pen, mc.level, c);
                case AMBER_LINE -> line(pen, mc.level, c);
            }
        }
        crest(pen, mc, pt);
        if (locked != null) LockMark.draw(pen, locked, pt, mc.player.tickCount + pt);
        buf.endBatch(type);
        pose.popPose();
    }

    // ------------------------------------------------------------------ o instante, aos pés de quem joga (0.10.30)
    /**
     * Só o golpe mais próximo de pegar VOCÊ. Aparável: duas meias-luas azuis que se fecham em volta dos pés e clareiam na janela do toque de guarda; a onda
     * de longe chega depois, e o anel espera por ela. Vermelho: quatro cantos abertos que não fecham, porque ali não há toque que resolva. A ponta diz de onde vem.
     */
    private static void crest(Pen pen, Minecraft mc, float pt) {
        Entity me = mc.player;
        Vec3 at = me.getPosition(pt);
        Cue soon = null;
        LivingEntity by = null;
        float left = CREST;
        for (Shot s : shots) {
            if (!s.who.isAlive() || s.who.isRemoved()) continue;
            Cue c = read(s, pt);
            if (c == null || c.age() < 0) continue;
            double free = c.kind() == Cue.Kind.RED ? s.free : c.reach(), a = Math.atan2(at.z - c.origin().z, at.x - c.origin().x);
            if (s.ringFree != null) free = s.ringFree[Math.floorMod((int) Math.round(a / Mth.TWO_PI * RING_STEPS), RING_STEPS)];
            else if (s.fanFree != null && c.kind() == Cue.Kind.AMBER_FAN && c.half() > 0) {
                double off = Mth.wrapDegrees(Math.toDegrees(a) - 90 - c.yaw()) / c.half();
                free = s.fanFree[Mth.clamp((int) Math.round((off + 1) / 2 * (Cue.FAN_RAYS - 1)), 0, Cue.FAN_RAYS - 1)];
            }
            float t = c.arrival(at, s.who.getY(), free);
            if (t > -1.5f && t < left) { left = t; soon = c; by = s.who; }
        }
        if (soon == null) return;
        boolean flee = soon.kind().fled(), now = !flee && left <= com.ohm.client.ParryClient.window() && com.ohm.client.ParryClient.faces(soon.kind() == Cue.Kind.BLUE ? by.position() : soon.origin()); // só acende quando um toque agora aparia de verdade
        float in = Mth.clamp((CREST - left) / 4, 0, 1), u = Mth.clamp(left / CREST, 0, 1);
        double r = 0.85 + (flee ? 0.35 : 1.15 * u), to = Math.atan2(by.getZ() - at.z, by.getX() - at.x);
        int col = flee ? RED : now ? BLUE_HOT : BLUE;
        double w = now ? 0.10 : 0.06, span = flee ? 0.32 : 0.5 + 0.95 * (1 - u); // as meias-luas crescem até se tocarem
        for (int g = 0; g < (flee ? 4 : 2); g++) {
            double mid = to + (flee ? Mth.HALF_PI * g + Mth.HALF_PI / 2 : Mth.HALF_PI + Mth.PI * g);
            for (int i = -3; i < 3; i++) arc(pen, mc.level, at, at.y, mid + span * i / 3, mid + span * (i + 1) / 3, r, w, col, 0.9f * in, true, false);
        }
        Vec3 tip = floor(mc.level, at, at.y, to, r + 0.5);
        for (int g = -1; g <= 1; g += 2) {
            Vec3 b = floor(mc.level, at, at.y, to + g * 0.22, r + 0.18), d = b.subtract(tip).multiply(1, 0, 1).normalize(), out = new Vec3(-d.z, 0, d.x);
            pen.strip(tip, b, out, 0.11, DARK, 0.55f * in, 0.04);
            pen.strip(tip, b, out, 0.06, col, 0.9f * in, 0.055);
        }
    }
    /** Ticks em que o anel dos pés aparece antes do contato. */
    private static final float CREST = 14;

    // ------------------------------------------------------------------ aviso cheio (0.10.50)
    private static final float SOON = 7;
    private static void vivid(Pen pen, Level lvl, Shot s, Cue c, float pt) {
        float left = c.contact() - c.age(), u = Mth.clamp(c.age() / Math.max(1, c.contact()), 0, 1), in = Mth.clamp(c.age() / 4, 0, 1);
        float gone = left > 0 ? 0 : Mth.clamp(-left / Math.max(1, c.until() - c.contact()), 0, 1);
        boolean soon = left <= SOON, hit = left <= 0;
        int col = soon ? AMBER_HOT : AMBER;
        float wide = (0.09f + 0.07f * u) * in * (1 - gone), full = hit ? 0.55f * (1 - gone) : (0.10f + (soon ? 0.12f : 0)) * in, core = hit ? 0 : 0.22f * in, line = 0.95f * in * (1 - gone);
        Vec3 o = c.origin();
        double base = s.who.getY();
        switch (c.kind()) {
            case RED -> { red(pen, lvl, s, c, pt); return; }
            case RED_SPOT -> { spot(pen, lvl, c); return; }
            case BLUE -> { reach(pen, lvl, s, c); veiled(pen, lvl, s, c, pt); return; }
            case AMBER_SPOT -> {
                base = o.y;
                final int n = 28;
                double r = c.reach();
                for (int i = 0; i < n; i++) {
                    double a0 = i * Mth.TWO_PI / n, a1 = (i + 1) * Mth.TWO_PI / n;
                    slab(pen, lvl, o, base, a0, a1, 0, 0, r, r, col, full);
                    slab(pen, lvl, o, base, a0, a1, 0, 0, r * u, r * u, col, core);
                    arc(pen, lvl, o, base, a0, a1, r, wide, col, line, true, false);
                }
            }
            case AMBER_RING -> {
                if (s.ringFree == null) return;
                double safe = c.inner(), front = safe + (c.reach() - safe) * gone;
                boolean runs = c.until() - c.contact() > SOON; // onda que anda depois do contato: a frente é o golpe
                for (int i = 0; i < RING_STEPS; i++) {
                    double a0 = i * Mth.TWO_PI / RING_STEPS, a1 = (i + 1) * Mth.TWO_PI / RING_STEPS, r0 = s.ringFree[i], r1 = s.ringFree[i + 1];
                    if (Math.min(r0, r1) <= safe) continue;
                    if (hit && runs) {
                        slab(pen, lvl, o, base, a0, a1, Math.min(front, r0), Math.min(front, r1), r0, r1, col, 0.14f);
                        if (Math.min(r0, r1) >= front) arc(pen, lvl, o, base, a0, a1, front, 0.22, AMBER_HOT, 0.9f, true, c.low());
                        continue;
                    }
                    slab(pen, lvl, o, base, a0, a1, safe, safe, r0, r1, col, full);
                    slab(pen, lvl, o, base, a0, a1, safe, safe, safe + (r0 - safe) * u, safe + (r1 - safe) * u, col, core);
                    arc(pen, lvl, o, base, a0, a1, Math.min(r0, r1), wide, col, line, true, false);
                    if (safe > 0.5 && i % 2 == 0) arc(pen, lvl, o, base, a0, a1, safe, 0.09, BONE, line, true, false); // daqui para dentro é abrigo
                }
            }
            case AMBER_FAN -> {
                if (s.fanFree == null) return;
                final int sub = 4, n = (Cue.FAN_RAYS - 1) * sub;
                double safe = Math.max(c.inner(), 0.5), was = 0, wasA = 0;
                for (int i = 0; i <= n; i++) {
                    int k = Math.min(Cue.FAN_RAYS - 2, i / sub);
                    double r = Math.max(safe, i % sub == 0 ? s.fanFree[i / sub] : Math.min(s.fanFree[k], s.fanFree[k + 1])), a = Math.toRadians(c.yaw() + 90 + (i / (double) n * 2 - 1) * c.half());
                    if (i > 0) {
                        slab(pen, lvl, o, base, wasA, a, safe, safe, was, r, col, full);
                        slab(pen, lvl, o, base, wasA, a, safe, safe, safe + (was - safe) * u, safe + (r - safe) * u, col, core);
                        if (c.locked() || i % 2 == 0) arc(pen, lvl, o, base, wasA, a, Math.min(was, r), wide, col, line, true, false);
                    }
                    if (i == 0 || i == n) for (double t = safe; t < r - 0.05; t += 1.5) {
                        Vec3 p = floor(lvl, o, base, a, t), q = floor(lvl, o, base, a, Math.min(r, t + (c.locked() ? 1.5 : 0.9))), out = new Vec3(-Math.sin(a), 0, Math.cos(a));
                        pen.strip(p, q, out, wide * 1.8, DARK, line * 0.6f, 0.035);
                        pen.strip(p, q, out, wide, col, line, 0.05);
                    }
                    was = r;
                    wasA = a;
                }
            }
            case AMBER_LINE -> { // parede: enche no preparo e fica acesa enquanto fere
                float lit = hit ? 1 : u, off = hit ? Mth.clamp((c.until() - c.age()) / 5, 0, 1) : in;
                Vec3 d = Cue.dir(c.yaw()), side = new Vec3(-d.z, 0, d.x), pl = null, pr = null;
                for (double t = 1; t <= c.reach() + 1e-3; t += (c.reach() - 1) / 10) {
                    Vec3 l = o.add(d.scale(t)).add(side.scale(-c.half())), r = o.add(d.scale(t)).add(side.scale(c.half()));
                    l = at(l, ground(lvl, l, o.y));
                    r = at(r, ground(lvl, r, o.y));
                    if (pl != null) {
                        pen.quad(up(pl, 0.03), up(pr, 0.03), up(r, 0.03), up(l, 0.03), hit ? AMBER_HOT : AMBER, (0.12f + 0.3f * lit * (t <= 1 + (c.reach() - 1) * lit ? 1 : 0)) * off);
                        pen.strip(pl, l, side, 0.07, hit ? AMBER_HOT : AMBER, 0.95f * off, 0.05);
                        pen.strip(pr, r, side, 0.07, hit ? AMBER_HOT : AMBER, 0.95f * off, 0.05);
                    }
                    pl = l;
                    pr = r;
                }
            }
        }
    }

    /** Fatia pintada no chão, entre dois ângulos e dois raios por lado. */
    private static void slab(Pen pen, Level lvl, Vec3 o, double base, double a0, double a1, double in0, double in1, double out0, double out1, int col, float alpha) {
        if (alpha <= 0.004f || Math.max(out0 - in0, out1 - in1) < 0.05) return;
        pen.quad(up(floor(lvl, o, base, a0, in0), 0.028), up(floor(lvl, o, base, a1, in1), 0.028), up(floor(lvl, o, base, a1, out1), 0.028), up(floor(lvl, o, base, a0, out0), 0.028), col, alpha);
    }

    // ------------------------------------------------------------------ chefes
    private static void veiled(Pen pen, Level lvl, Shot s, Cue c, float pt) {
        float left = c.contact() - c.age(), hint = Mth.clamp(1 - left / HINT, 0, 1); // 0 antes da hora, 1 no contato
        float gone = left > 0 ? 0 : Mth.clamp(-left / Math.max(1, c.until() - c.contact()), 0, 1);
        double base = s.who.getY();
        int seed = Math.abs(c.id()) % 19;
        if (s.loose == 0 && left > 0) mark(pen, lvl, s, c, base, Mth.clamp((c.age() / Math.max(1, c.contact()) - 0.3f) / 0.12f, 0, 1));
        switch (c.kind()) {
            case BLUE -> {
                float early = Mth.clamp((c.age() / Math.max(1, c.contact()) - 0.3f) / 0.12f, 0, 1);
                if (early <= 0 || left < -2) return;
                double[] jaw = s.source.jaw();
                Vec3 f = Cue.dir(Mth.rotLerp(pt, s.who.yBodyRotO, s.who.yBodyRot)), r = new Vec3(-f.z, 0, f.x), at = s.who.getPosition(pt).add(f.scale(jaw[1])).add(0, jaw[0], 0);
                double z = jaw[2] * (0.16 + 0.34 * hint);
                float a = (0.28f + 0.62f * hint) * early; // cedo, só um fio no aço; perto da hora, abre
                pen.tube(at.add(r.scale(-z * 1.6)), at, 0.004, z * 0.14, BLUE, a, 0.05);
                pen.tube(at, at.add(r.scale(z * 1.6)), z * 0.14, 0.004, BLUE, a, 0.05);
                pen.tube(at.add(0, -z * 0.7, 0), at, 0.004, z * 0.10, BLUE_HOT, a, 0.05);
                pen.tube(at, at.add(0, z * 0.7, 0), z * 0.10, 0.004, BLUE_HOT, a, 0.05);
            }
            case RED -> {
                if (hint <= 0) return;
                double a = Math.toRadians(c.yaw() + 90), start = s.loose == 0 ? s.who.getBbWidth() * 0.4 : 0;
                Vec3 side = new Vec3(-Math.sin(a), 0, Math.cos(a));
                double len = Math.max(0, s.free - start) * (0.3 + 0.7 * hint);
                for (int sg = -1; sg <= 1; sg += 2)
                    crack(pen, lvl, c.origin().add(Math.cos(a) * start, 0, Math.sin(a) * start).add(side.scale(sg * c.half() * 0.8)), c.origin().y, a, len, 0.035, EMBER, 0.6f * hint * (1 - 0.6f * gone), seed + sg, false);
            }
            case AMBER_RING -> {
                if (s.ringFree == null || hint <= 0) return;
                double in = c.inner(), front = in + (c.reach() - in) * gone;
                if (in > 0.5) for (int i = 0; i < RING_STEPS; i += 2) // daqui para dentro é abrigo
                    arc(pen, lvl, c.origin(), base, i * Mth.TWO_PI / RING_STEPS, (i + 1) * Mth.TWO_PI / RING_STEPS, in, 0.05, BONE, 0.7f * hint * (1 - gone), true, false);
                if (left > 0) for (int i = 0; i < RING_STEPS; i += 6) {
                    double a = i * Mth.TWO_PI / RING_STEPS;
                    crack(pen, lvl, c.origin().add(Math.cos(a) * in, 0, Math.sin(a) * in), base, a, Math.min(s.ringFree[i] - in, 2.2 * hint), 0.04, ASH, 0.55f * hint, i + seed, c.low());
                } else for (int i = 0; i < RING_STEPS; i++) { // a frente da onda é o golpe: ela se vê, em poeira
                    if (Math.min(s.ringFree[i], s.ringFree[i + 1]) < front) continue;
                    double a0 = i * Mth.TWO_PI / RING_STEPS, a1 = (i + 1) * Mth.TWO_PI / RING_STEPS;
                    arc(pen, lvl, c.origin(), base, a0, a1, front, 0.20, BONE, 0.62f * (1 - 0.5f * gone), true, c.low());
                    arc(pen, lvl, c.origin(), base, a0, a1, front - 0.5, 0.10, ASH, 0.35f * (1 - gone), false, c.low());
                }
            }
            case AMBER_FAN -> {
                if (s.fanFree == null || hint <= 0) return;
                double in = c.inner();
                boolean again = c.until() - c.contact() > 24; // a fissura fica até a repetição
                float a = left > 0 ? 0.5f * hint : again ? 0.28f + 0.42f * gone * (0.7f + 0.3f * Mth.sin(c.age() * 0.9f)) : 0.5f * (1 - gone);
                for (int i = 0; i < Cue.FAN_RAYS; i++)
                    crack(pen, lvl, c.origin().add(Math.cos(Cue.fanAngle(c.yaw(), c.half(), i)) * in, 0, Math.sin(Cue.fanAngle(c.yaw(), c.half(), i)) * in), base, Cue.fanAngle(c.yaw(), c.half(), i),
                            Math.max(0, s.fanFree[i] - in) * (left > 0 ? 0.35 * hint : 1), 0.045, left > 0 || !again ? ASH : EMBER, a, i * 7 + seed, false);
            }
            case RED_SPOT, AMBER_SPOT -> {
                float near = 0.35f + 0.65f * Mth.clamp(c.age() / Math.max(1, c.contact()), 0, 1); // a sombra aparece assim que o lugar para de seguir
                shadow(pen, lvl, c, near, 1 - gone);
                if (c.low() && left < 6) teeth(pen, lvl, c, near, BONE);
            }
            case AMBER_LINE -> {
                if (hint > 0) crack(pen, lvl, c.origin(), c.origin().y, Math.toRadians(c.yaw() + 90), c.reach() * (left > 0 ? hint : 1), left > 0 ? 0.04 : 0.14, left > 0 ? ASH : BONE, (left > 0 ? 0.5f * hint : 0.9f) * (1 - gone), seed, false);
            }
        }
    }

    /**
     * A marca miúda do preparo (0.10.29), rente ao chão e colada ao chefe: seta para investida ou estocada, arco curto para leque, quatro traços em roda para onda. Não
     * mostra alcance: diz o que vem e para onde, e muda de cinza para brasa quando a direção já não muda.
     */
    private static void mark(Pen pen, Level lvl, Shot s, Cue c, double base, float in) {
        if (in <= 0) return;
        double a = Math.toRadians(c.yaw() + 90), r = s.who.getBbWidth() * 0.5 + 0.9;
        Vec3 o = at(s.who.position(), base);
        int col = c.locked() ? EMBER : BONE;
        float al = (c.locked() ? 0.85f : 0.65f) * in;
        switch (c.kind()) {
            case RED -> {
                Vec3 tip = floor(lvl, o, base, a, r + 0.55);
                for (int g = -1; g <= 1; g += 2) {
                    Vec3 b = floor(lvl, o, base, a + g * 0.45 / r, r), d = b.subtract(tip).multiply(1, 0, 1).normalize(), out = new Vec3(-d.z, 0, d.x);
                    pen.strip(tip, b, out, 0.10, DARK, al * 0.6f, 0.04);
                    pen.strip(tip, b, out, 0.055, col, al, 0.055);
                }
            }
            case BLUE -> { // duas meias-luas viradas uma para a outra: aqui a resposta é o aparo
                for (int g = -1; g <= 1; g += 2) for (int i = 0; i < 3; i++)
                    arc(pen, lvl, o, base, a + g * (0.10 + 0.11 * i), a + g * (0.10 + 0.11 * (i + 1)), r + 0.12 * i, 0.06, BLUE, al, true, false);
            }
            case AMBER_FAN -> {
                double w = Math.min(Math.toRadians(c.half()), 1.4) * 0.6;
                for (int i = -3; i < 3; i++) arc(pen, lvl, o, base, a + w * i / 3, a + w * (i + 1) / 3, r, 0.055, col, al, true, false);
            }
            case AMBER_RING -> { for (int i = 0; i < 4; i++) arc(pen, lvl, o, base, a + i * Mth.HALF_PI - 0.16, a + i * Mth.HALF_PI + 0.16, r, 0.055, BONE, al, true, false); }
            default -> { }
        }
    }

    /** Algo cobre a luz ali: a sombra fecha à medida que cai. Só a borda fina diz até onde pega. */
    private static void shadow(Pen pen, Level lvl, Cue c, float near, float fade) {
        Vec3 o = c.origin(), m = at(o, ground(lvl, o, o.y));
        final int n = 24;
        double r = c.reach();
        for (int i = 0; i < n; i++) {
            double a0 = i * Mth.TWO_PI / n, a1 = (i + 1) * Mth.TWO_PI / n;
            for (int k = 0; k < 3; k++) { // mais escura no meio
                double q = r * (1 - 0.3 * k) * (0.55 + 0.45 * near);
                pen.quad(up(m, 0.024 + 0.004 * k), up(floor(lvl, o, o.y, a0, q), 0.024 + 0.004 * k), up(floor(lvl, o, o.y, a1, q), 0.024 + 0.004 * k), up(m, 0.024 + 0.004 * k), DARK, 0.15f * near * fade);
            }
            if (i % 2 == 0) arc(pen, lvl, o, o.y, a0, a1, r, 0.035, ASH, 0.55f * near * fade, false, false);
        }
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
        int slits = s.source.slits();
        if (slits > 0) for (int i = 0; i < 3; i++) { // de fora para dentro: conta até o aparo sem depender da cor
            Vec3 m = at.add(r.scale((i - 1) * size * 0.62)).add(up.scale(size * 1.45));
            boolean on = i < slits;
            pen.tube(m.add(0, -size * 0.3, 0), m.add(0, size * 0.3, 0), w * 1.2, w * 1.2, DARK, 0.85f, -0.02);
            pen.tube(m.add(0, -size * 0.26, 0), m.add(0, size * 0.26, 0), w * (on ? 0.8 : 0.3), w * (on ? 0.8 : 0.3), on ? BLUE_HOT : BLUE, on ? 1 : 0.5f, 0.03);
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
        if (s.loose == 0) for (int sg = -1; sg <= 1; sg += 2) { // o perigo solto não é o corpo: sem V nas costas
            Vec3 tip = low.add(br.scale(sg * back[1] * 0.55 * pulse)).add(bf.scale(-back[1] * 0.45)).add(0, back[1] * 0.75 * pulse, 0);
            pen.tube(low, tip, back[1] * 0.17, back[1] * 0.10, DARK, 0.8f * in, -0.02);
            pen.tube(low, tip, back[1] * 0.09, back[1] * 0.05, c.locked() ? RED : RED_DEEP, in, 0.02);
        }
        // Chão: da frente do corpo ao fim real da investida.
        Vec3 d = Cue.dir(c.yaw()), side = new Vec3(-d.z, 0, d.x);
        double start = s.loose == 0 ? s.who.getBbWidth() * 0.4 : 0, end = Math.max(start + 0.6, s.free), half = c.half();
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
        boolean after = s.loose != 0 && !c.locked(); // o aro que vem depois
        for (int i = 0; i < RING_STEPS; i++) {
            if (after && i % 3 == 2) continue;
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

    /** 0.10.26: mordida num lugar fixo. O cascalho corre para o centro e, no contato, os dentes fecham. */
    private static void spot(Pen pen, Level lvl, Cue c) {
        Vec3 o = c.origin();
        double r = c.reach(), base = o.y;
        float in = Mth.clamp(c.age() / 4f, 0, 1), u = Mth.clamp(c.age() / Math.max(1, c.contact()), 0, 1);
        final int n = 28, col = c.kind() == Cue.Kind.RED_SPOT ? RED : AMBER, deep = c.kind() == Cue.Kind.RED_SPOT ? RED_DEEP : AMBER;
        boolean bite = c.age() >= c.contact();
        for (int i = 0; i < n; i++) {
            double a0 = i * Mth.TWO_PI / n, a1 = (i + 1) * Mth.TWO_PI / n;
            arc(pen, lvl, o, base, a0, a1, r, 0.085, col, 0.95f * in, true, false);
            Vec3 p = floor(lvl, o, base, a0, r), q = floor(lvl, o, base, a1, r), m = at(o, ground(lvl, o, base));
            pen.quad(up(m, 0.025), up(p, 0.025), up(q, 0.025), up(m, 0.025), deep, 0.12f + 0.26f * u);
            if (!bite) arc(pen, lvl, o, base, a0, a1, r * (1 - u), 0.05, col, 0.8f * in, false, false); // chega ao centro na mordida
        }
        if (c.kind() == Cue.Kind.RED_SPOT) teeth(pen, lvl, c, in, RED);
    }

    private static void teeth(Pen pen, Level lvl, Cue c, float in, int col) {
        Vec3 o = c.origin();
        double r = c.reach(), base = o.y;
        boolean bite = c.age() >= c.contact();
        double close = bite ? 1 : Mth.clamp((c.age() - c.contact() + 6) / 6, 0, 1), sink = bite ? Mth.clamp((c.age() - c.contact()) / Math.max(1, c.until() - c.contact()), 0, 1) : 0;
        for (int i = 0; i < 9; i++) { // dentes de sílex: apontam para dentro antes de subir, então a borda perigosa se lê sem cor
            double a = (i + 0.5) * Mth.TWO_PI / 9;
            Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a)), side = new Vec3(-out.z, 0, out.x), root = floor(lvl, o, base, a, r);
            Vec3 tip = root.add(out.scale(-r * (0.25 + 0.55 * close))).add(0, (0.12 + 1.15 * close) * (1 - sink), 0);
            pen.tube(root, tip, 0.22, 0.03, DARK, 0.9f * in * (float) (1 - sink), -0.01);
            pen.tube(root, tip, 0.14, 0.015, bite ? 0xE4D8C4 : col, 0.95f * in * (float) (1 - sink), 0.02);
        }
    }

    /** 0.10.26: linha acesa no chão. Corre do começo ao fim no preparo; no contato enche a largura que fere. */
    private static void line(Pen pen, Level lvl, Cue c) {
        Vec3 o = c.origin(), d = Cue.dir(c.yaw()), side = new Vec3(-d.z, 0, d.x);
        float in = Mth.clamp(c.age() / 3f, 0, 1), u = Mth.clamp(c.age() / Math.max(1, c.contact()), 0, 1);
        boolean hit = c.age() >= c.contact();
        float fade = hit ? 1 - Mth.clamp((c.age() - c.contact()) / Math.max(1, c.until() - c.contact()), 0, 1) : 1;
        double len = c.reach(), run = len * Math.min(1, u * 1.6);
        Vec3 pl = null, pr = null;
        for (double t = 0; t <= len + 1e-3; t += Math.min(0.8, Math.max(0.05, len / 24 * 2))) {
            Vec3 l = o.add(d.scale(t)).add(side.scale(-c.half())), r = o.add(d.scale(t)).add(side.scale(c.half()));
            l = at(l, ground(lvl, l, o.y));
            r = at(r, ground(lvl, r, o.y));
            if (pl != null) {
                pen.strip(pl, l, side, 0.10, DARK, 0.55f * in * fade, 0.035);
                pen.strip(pr, r, side, 0.10, DARK, 0.55f * in * fade, 0.035);
                pen.strip(pl, l, side, 0.05, AMBER, 0.9f * in * fade, 0.05);
                pen.strip(pr, r, side, 0.05, AMBER, 0.9f * in * fade, 0.05);
                if (hit) pen.quad(up(pl, 0.03), up(pr, 0.03), up(r, 0.03), up(l, 0.03), AMBER_HOT, 0.55f * fade);
            }
            pl = l;
            pr = r;
        }
        crack(pen, lvl, o, o.y, Math.toRadians(c.yaw() + 90), run, 0.08 + 0.08 * u, u > 0.8f || hit ? AMBER_HOT : AMBER, (0.55f + 0.45f * u) * in * fade, Math.abs(c.id()) % 17, false);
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
