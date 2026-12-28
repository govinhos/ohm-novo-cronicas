package com.ohm.client.hud;

import com.ohm.OhmMod;
import com.ohm.client.Airborne;
import com.ohm.client.ClientState;
import com.ohm.client.LockOn;
import com.ohm.combat.Poised;
import com.ohm.compat.Compat;
import com.ohm.compat.EpicFightBridge;
import com.ohm.creature.Rank;
import com.ohm.entity.Colosso;
import com.ohm.entity.Devorador;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.util.TriState;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 0.10.16 (complemento da 035): onde a vida de cada inimigo aparece. Chefe e miniboss do encontro ficam no alto, um por vez; os outros têm uma
 * placa pequena sobre a cabeça, só quando estão na luta, à vista e perto. Quem decide é o papel ({@link Rank}), nunca o tamanho ou a vida.
 *
 * <p>Os candidatos e a linha de visão saem de uma busca por tick; por quadro só se projeta a cabeça na tela.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Plates {
    private static final double NEAR = 28, FIELD = 48;
    /** Ticks que a placa espera depois do último sinal de luta, e os que leva para sumir. */
    private static final int KEEP = 70, FADE = 14, MOST = 8;
    private static final int LINE = 0xFF100F15, BORDER = 0xFF867460, POSTURE = 0xFFACC4CF, HOOK = 0xF9E0AC, IVORY = 0xF5ECD8, GILT = 0xFFC9A55A;

    private static final class State {
        final LivingEntity e;
        final Rank rank;
        int active = -1000, signAt = -1000, sign;
        float hp, ghost, shown, was;
        boolean sight = true;
        State(LivingEntity e, Rank rank) { this.e = e; this.rank = rank; hp = ghost = part(e); }
    }

    private static final Map<Integer, State> all = new HashMap<>();
    private static LivingEntity top, focus;
    private static int time;
    private static Matrix4f view;
    private static Vec3 cam = Vec3.ZERO;

    private Plates() {}

    private static float part(LivingEntity e) { return e instanceof Colosso k ? k.bar(1) : e.getMaxHealth() <= 0 ? 0 : Mth.clamp(e.getHealth() / e.getMaxHealth(), 0, 1); }

    /** Orçamento de controle (0.10.17): 1 perto do limite, 2 rompeu o combo. O desenho é da interface, sem as formas dos sinais de golpe. */
    public static void control(int id, int kind) {
        State s = all.get(id);
        if (s == null) return;
        s.sign = kind;
        s.signAt = s.active = time;
    }

    /** Dois colchetes âmbar que apertam a placa; quando ela rompe, eles se partem e voam para fora. */
    private static void bond(GuiGraphics g, Font font, State s, int l, int bar, int bw, float a, float t, float age) {
        float life = s.sign == 2 ? 26 : 16;
        if (age < 0 || age > life) return;
        float k = age / life, burst = s.sign == 2 ? 1 - (1 - k) * (1 - k) : 0, shine = a * (s.sign == 2 ? 1 - k * k : 0.65f + 0.35f * Mth.sin(t * 1.1f));
        int c = fade(0xF2A93B, shine), out = 8 + Math.round(burst * 14), rise = Math.round(burst * 4);
        for (int d = -1; d <= 1; d += 2) {
            int x = d < 0 ? l - out : l + bw + out;
            for (int q = -1; q <= 1; q += 2) { // cada colchete são duas metades: juntas no aviso, separadas na quebra
                int y = bar + 1 + q * (2 + rise);
                g.fill(x, Math.min(y, y + q * 5), x + 1, Math.max(y, y + q * 5) + 1, c);
                g.fill(Math.min(x, x - d * 3), y + q * 5, Math.max(x, x - d * 3) + 1, y + q * 5 + 1, c);
            }
        }
        if (s.sign == 2) small(g, font, Component.translatable("ohm.hud.combo_rompido"), 0, bar + 11, fade(0xF2A93B, shine), 0.66f);
    }

    // ------------------------------------------------------------------ uma vez por tick
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        boolean on = p != null && mc.level != null && ClientState.inCampaign();
        foreign(on);
        outline();
        if (!on) { clear(); return; }
        if (mc.isPaused()) return;
        time++;
        Entity lock = EpicFightBridge.lockTarget() instanceof Entity e ? e : null, aim = mc.crosshairPickEntity, air = Airborne.target();
        boolean hurt = p.hurtTime == p.hurtDuration - 1 && p.hurtTime > 0;
        all.values().removeIf(s -> s.e.isRemoved() || s.e.level() != mc.level || s.e.distanceToSqr(p) > (s.rank.top() ? FIELD * FIELD : NEAR * NEAR) || !s.e.isAlive() && s.e.deathTime > 12);
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof Mob m) || all.containsKey(m.getId()) || !LockOn.hostile(m)) continue;
            Rank r = Rank.of(m);
            if (r != Rank.NONE && m.distanceToSqr(p) < (r.top() ? FIELD * FIELD : NEAR * NEAR)) all.put(m.getId(), new State(m, r));
        }
        LivingEntity near = null;
        for (State s : all.values()) {
            LivingEntity e = s.e;
            double d = e.distanceTo(p);
            float now = part(e);
            boolean pointed = e == lock || e == air || e == aim && d < 20;
            if (pointed || now < s.hp - 1e-4 || e.hurtTime > 0 || e instanceof Poised q && (q.roused() && d < 12 || q.winding() && d < 18) || hurt && d < 5) s.active = time;
            if (e instanceof Devorador v && v.fighting()) s.active = time;
            s.hp = now;
            s.ghost = Math.max(now, s.ghost - 0.012f);
            if (time - s.active < KEEP + FADE && !s.rank.top() && (time + e.getId()) % 3 == 0) s.sight = seen(mc, e); // a parede responde a cada três ticks
            s.was = s.shown;
            float want = s.sight && e.isAlive() ? Mth.clamp((KEEP + FADE - (time - s.active)) / (float) FADE, 0, 1) : 0;
            s.shown += Mth.clamp(want - s.shown, -0.22f, 0.25f);
            if (e == lock) near = e;
        }
        if (near == null && air instanceof LivingEntity l) near = l;
        if (near == null && aim instanceof LivingEntity l && all.containsKey(l.getId())) near = l;
        if (near != null) focus = near; // sem outro escolhido, o foco fica onde estava enquanto ele luta
        State f = focus == null ? null : all.get(focus.getId());
        if (f == null || time - f.active > KEEP) focus = null;
        crown(p, lock);
    }

    /** Quem ocupa o alto: o chefe do encontro, depois o miniboss em luta. Fica até a luta dele acabar; a mira não o troca. */
    private static void crown(LocalPlayer p, Entity lock) {
        State now = top == null ? null : all.get(top.getId());
        if (now != null && (!fights(now) || !now.e.isAlive() && now.e.deathTime > 10)) now = null;
        if (now == null || now.rank != Rank.BOSS) for (State s : all.values()) {
            if (!s.rank.top() || !s.e.isAlive() || !fights(s)) continue;
            if (now == null || s.rank == Rank.BOSS && now.rank != Rank.BOSS || now.e != top && s.rank == now.rank && (s.e == lock || now.e != lock && s.e.distanceToSqr(p) < now.e.distanceToSqr(p))) now = s;
        }
        top = now == null ? null : now.e;
    }

    private static boolean fights(State s) { return time - s.active < KEEP * 2 || s.e instanceof Devorador v && v.fighting() || s.e instanceof Poised q && q.roused(); }

    private static boolean seen(Minecraft mc, LivingEntity e) {
        Vec3 from = mc.gameRenderer.getMainCamera().getPosition();
        for (double k : new double[] {0.9, 0.45}) {
            Vec3 to = e.position().add(0, e.getBbHeight() * k, 0);
            if (mc.level.clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player)).getType() == HitResult.Type.MISS) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ da cena para a tela
    /** Guarda a lente com que o mundo deste quadro foi desenhado. */
    @SubscribeEvent
    public static void lens(RenderLevelStageEvent event) {
        if (all.isEmpty() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;
        view = new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix());
        cam = event.getCamera().getPosition();
    }

    /** Ponto do mundo em unidades de interface, ou null se está atrás da lente. */
    private static float[] project(Vec3 at, int w, int h) {
        if (view == null) return null;
        Vector4f v = view.transform(new Vector4f((float) (at.x - cam.x), (float) (at.y - cam.y), (float) (at.z - cam.z), 1));
        return v.w <= 0.05f ? null : new float[] {(v.x / v.w * 0.5f + 0.5f) * w, (0.5f - v.y / v.w * 0.5f) * h};
    }

    // ------------------------------------------------------------------ desenho
    static void render(GuiGraphics g, Font font, LocalPlayer p, int w, int h, float pt) {
        if (Subtitles.inConversation() || Minecraft.getInstance().screen instanceof LessonScreen) return;
        int free = 6;
        if (top != null) free = crest(g, font, p, w, h, all.get(top.getId()));
        var open = Minecraft.getInstance().screen;
        if (open != null && !(open instanceof net.minecraft.client.gui.screens.ChatScreen)) return;
        List<State> list = new ArrayList<>();
        for (State s : all.values()) if (!s.rank.top() && (s.shown > 0.02f || s.was > 0.02f)) list.add(s);
        else if (s.rank.top() && s.e != top && s.shown > 0.02f && s.rank == Rank.MINIBOSS) list.add(s); // com o alto ocupado, o miniboss vira placa
        if (list.isEmpty()) return;
        list.sort(Comparator.comparingDouble(s -> (s.e == focus ? -1000 : s.e instanceof Poised q && q.winding() ? -100 : 0) + s.e.distanceTo(p)));
        List<int[]> taken = new ArrayList<>();
        int n = 0;
        for (State s : list) {
            if (n >= MOST) break;
            Vec3 at = s.e.getPosition(pt).add(0, s.e.getBbHeight() + 0.38, 0);
            float[] o = project(at, w, h);
            if (o == null || o[0] < 8 || o[0] > w - 8 || o[1] < -h * 0.25f || o[1] > h - 60) continue; // embaixo ficam vida, vigor, Impulso e poções
            float far = (float) cam.distanceTo(at), scale = Mth.clamp(1.12f - far * 0.022f, 0.62f, 1);
            boolean full = s.e == focus, brief = !full && (n >= 3 || far > 18);
            plate(g, font, s, taken, o[0], o[1], scale, Mth.lerp(pt, s.was, s.shown), full, brief, w, h, free, p.tickCount + pt);
            n++;
        }
    }

    private static int fade(int rgb, float a) { return Math.max(4, Math.round((rgb >>> 24 == 0 ? 255 : rgb >>> 24) * a)) << 24 | rgb & 0xFFFFFF; }

    private static void plate(GuiGraphics g, Font font, State s, List<int[]> taken, float x, float y, float scale, float a, boolean full, boolean brief, int w, int h, int free, float t) {
        if (a < 0.03f) return;
        Component name = s.e.getDisplayName(), kind = Component.translatable(s.rank.key());
        boolean open = s.e instanceof Poised q && q.exposed();
        int bw = full ? 58 : brief ? 26 : 42, tall = full ? 26 : brief ? 5 : 14, wide = Math.max(bw + 18, brief ? 0 : Math.round(font.width(name) * 0.75f) + 6);
        int hw = Math.round(wide * scale / 2), hh = Math.round(tall * scale);
        float by = Math.max(y, free + hh); // a cabeça passou do alto da tela: a placa espera na borda
        for (int i = 0; i < 4; i++) {
            boolean hit = Math.abs(x - w / 2f) < hw + 7 && by > h / 2f - 8 && by - hh < h / 2f + 8; // a mira fica livre
            if (hit) by = h / 2f - 9;
            for (int[] r : taken) if (x - hw < r[2] && x + hw > r[0] && by - hh < r[3] && by > r[1]) { by = r[1] - 2; hit = true; }
            if (!hit) break;
        }
        if (by - hh < free) return; // não coube: a de quem está em foco já saiu antes
        taken.add(new int[] {Math.round(x) - hw, Math.round(by) - hh, Math.round(x) + hw, Math.round(by)});
        g.pose().pushPose();
        g.pose().translate(x, by, 0);
        g.pose().scale(scale, scale, 1);
        int l = -bw / 2, bar = full ? -6 : -3, col = s.rank.color;
        life(g, l, bar, bw, 2, s, a);
        emblem(g, l - (s.rank == Rank.HEAVY ? 12 : 8), bar + 1, s.rank, a);
        if (!brief) small(g, font, name, 0, bar - 9, fade(full ? IVORY : 0xD8CDB8, a), 0.75f);
        if (full) {
            small(g, font, kind, 0, bar - 17, fade(col, a * 0.95f), 0.62f);
            int k = fade(HOOK, a * 0.9f), x0 = l - 15, x1 = l + bw + 5, y0 = bar - 5, y1 = bar + 7; // colchetes do foco
            g.fill(x0, y0, x0 + 4, y0 + 1, k); g.fill(x0, y0, x0 + 1, y0 + 3, k); g.fill(x0, y1, x0 + 4, y1 + 1, k); g.fill(x0, y1 - 2, x0 + 1, y1, k);
            g.fill(x1 - 3, y0, x1 + 1, y0 + 1, k); g.fill(x1, y0, x1 + 1, y0 + 3, k); g.fill(x1 - 3, y1, x1 + 1, y1 + 1, k); g.fill(x1, y1 - 2, x1 + 1, y1, k);
            if (s.e instanceof Poised q && q.maxPosture() > 0) posture(g, l, bar + 4, bw, q, a, t);
        }
        bond(g, font, s, l, bar, bw, a, t, time - s.signAt + (t - (int) t));
        if (open && !brief) small(g, font, Component.translatable(((Poised) s.e).broken() ? "ohm.hud.postura_quebrada" : "ohm.hud.exposto"), 0, full ? 4 : 2, fade(0xE9A6BE, a * (0.8f + 0.2f * Mth.sin(t * 0.6f))), 0.62f);
        g.pose().popPose();
    }

    /** Filete de vida: contorno escuro, rubi em dois tons e o rastro claro do dano. */
    private static void life(GuiGraphics g, int x, int y, int w, int h, State s, float a) {
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, fade(BORDER, a * 0.8f));
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, fade(LINE, a));
        int lost = Math.round(w * s.ghost), now = s.hp > 0 ? Math.max(1, Math.round(w * s.hp)) : 0;
        if (lost > now) g.fill(x + now, y, x + lost, y + h, fade(0xFFEBDCC2, a));
        if (now > 0) g.fillGradient(x, y, x + now, y + h, late(s.e) ? fade(0xFF7FC7A6, a) : fade(0xFFDA6960, a), late(s.e) ? fade(0xFF2F7A63, a) : fade(0xFF993B46, a));
    }

    /** 0.10.31: a segunda fase enche a barra de novo, em verde de cobre velho. */
    private static boolean late(LivingEntity e) { return e instanceof Colosso k && k.split() && k.late(); }

    private static void posture(GuiGraphics g, int x, int y, int w, Poised q, float a, float t) {
        g.fill(x, y, x + w, y + 1, fade(0xFF2A2B33, a * 0.9f));
        float k = q.broken() ? 1 : Mth.clamp(q.posture() / q.maxPosture(), 0, 1);
        int half = Math.round(w * k / 2), mid = x + w / 2; // cresce do meio para as pontas: não se confunde com a vida
        g.fill(mid - half, y, mid + half, y + 1, fade(q.broken() ? 0xFF000000 | IVORY : POSTURE, a * (q.broken() ? 0.75f + 0.25f * Mth.sin(t * 0.7f) : 1)));
        if (q.cracked() && !q.broken()) for (int i = -1; i <= 1; i++) { // 0.10.26: fissura aberta. A postura já cedeu e a queda vem no fim deste golpe
            int c = mid + i * Math.max(4, w / 5), up = i == 0 ? 2 : 1;
            g.fill(c, y - up, c + 1, y + 1, fade(0xFF000000 | IVORY, a));
            g.fill(c + 1, y, c + 2, y + 1 + up, fade(0xFF000000 | IVORY, a));
        }
    }

    /** O sinal da categoria: círculo, losango ou dois losangos. */
    private static void emblem(GuiGraphics g, int x, int y, Rank r, float a) {
        int c = fade(r.color, a), k = fade(LINE, a);
        switch (r) {
            case COMMON -> { g.fill(x - 2, y - 3, x + 3, y + 4, k); g.fill(x - 3, y - 2, x + 4, y + 3, k); g.fill(x - 1, y - 2, x + 2, y + 3, c); g.fill(x - 2, y - 1, x + 3, y + 2, c); }
            case HEAVY -> { gem(g, x, y, 3, k); gem(g, x + 5, y, 3, k); gem(g, x, y, 2, c); gem(g, x + 5, y, 2, c); }
            default -> { gem(g, x, y, 4, k); gem(g, x, y, 3, c); }
        }
    }

    private static void gem(GuiGraphics g, int x, int y, int r, int c) { for (int i = -r; i <= r; i++) { int q = r - Math.abs(i); g.fill(x - q, y + i, x + q + 1, y + i + 1, c); } }

    private static void small(GuiGraphics g, Font font, Component t, int x, int y, int col, float k) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(k, k, 1);
        g.drawString(font, t, -font.width(t) / 2, 0, col, true);
        g.pose().popPose();
    }

    // ------------------------------------------------------------------ o alto da tela
    /** Barra do encontro: moldura, nome, marcas das fases e o que só este inimigo tem. Devolve onde ela termina. */
    private static int crest(GuiGraphics g, Font font, LocalPlayer p, int w, int h, State s) {
        if (s == null) return 6;
        boolean boss = s.rank == Rank.BOSS;
        LivingEntity e = s.e;
        int bw = Math.max(boss ? 110 : 84, Math.round(w * 0.34f * (boss ? 1 : 0.72f))), x = w / 2 - bw / 2, y = Math.max(8, Math.round(h * 0.04f)), th = boss ? 5 : 3, mid = y + th / 2;
        float t = p.tickCount;
        g.fill(x - 3, y - 3, x + bw + 3, y + th + 3, 0xC0080609);
        g.renderOutline(x - 3, y - 3, bw + 6, th + 6, boss ? GILT : 0xFF6E6258);
        life(g, x, y, bw, th, s, 1);
        if (boss) { // pontas de chefe: um losango cheio e um traço que se afina para fora
            for (int d = -1; d <= 1; d += 2) {
                int c = d < 0 ? x - 6 : x + bw + 5;
                gem(g, c, mid, 4, GILT); gem(g, c, mid, 2, 0xFF1A1216);
                for (int i = 0; i < 14; i++) g.fill(c + d * (6 + i), mid, c + d * (6 + i) + 1, mid + 1, 0xC9A55A | (220 - i * 15) << 24);
            }
        } else for (int d = 0; d < 2; d++) gem(g, d == 0 ? x - 4 : x + bw + 3, mid, 2, 0xFF6E6258);
        boolean split = e instanceof Colosso k && k.split();
        if (split && !late(e)) { gem(g, x + bw - 3, y - 7, 3, LINE); gem(g, x + bw - 3, y - 7, 2, 0xFF7FC7A6); } // ainda há outra barra depois desta
        int turns = split ? 0 : e instanceof Devorador v ? v.species().turns().size() : e instanceof Colosso k ? k.species().turns().size() : 0;
        for (int i = 1; i <= turns; i++) { // onde a luta muda; a marca já vencida escurece
            float at = (e instanceof Devorador v ? v.turnAt(i) : ((Colosso) e).turnAt(i)) / e.getMaxHealth();
            int m = x + Math.round(bw * at);
            g.fill(m, y - 1, m + 1, y + th + 1, s.hp > at ? 0xC0F5ECD8 : 0x60867460);
        }
        bond(g, font, s, x, y, bw, 1, t, time - s.signAt + (t - (int) t));
        int end = y + th + 5;
        if (e instanceof Poised q && q.maxPosture() > 0) { posture(g, x + bw / 6, y + th + 4, bw - bw / 3, q, 1, t); end += 3; }
        Component name = e.getDisplayName();
        g.drawString(font, name, w / 2 - font.width(name) / 2, end, 0xFF000000 | IVORY, true);
        end += 10;
        Component note = null;
        int col = 0;
        if (e instanceof Devorador v) { // o que decide esta luta: o órgão à vista ou a cura que o Selo bloqueia
            note = Component.translatable(v.exposed() ? "ohm.hud.boss.orgao" : v.healBlocked() ? "ohm.hud.boss.bloqueada" : "ohm.hud.boss.cura");
            col = v.exposed() ? 0xC7869E : v.healBlocked() ? 0xC9A55A : 0xA58AF0;
        } else if (e instanceof Poised q && q.exposed()) { note = Component.translatable(q.broken() ? "ohm.hud.postura_quebrada" : "ohm.hud.exposto"); col = 0xE9A6BE; }
        else if (!boss) { note = Component.translatable(s.rank.key()); col = s.rank.color; }
        if (note != null) { small(g, font, note, w / 2, end, fade(col, col == 0xC7869E || col == 0xE9A6BE ? 0.8f + 0.2f * Mth.sin(t * 0.6f) : 1), 0.75f); end += 8; }
        return end + 2;
    }

    // ------------------------------------------------------------------ outros donos da mesma informação
    private static java.lang.reflect.Field bars;
    private static Object before;
    private static boolean barsMissing;

    /** O Epic Fight também desenha vida sobre a cabeça. Na campanha e na Arena a dona é esta placa; fora delas a escolha do jogador volta. */
    private static void foreign(boolean on) {
        if (barsMissing || !Compat.epicFight() || !on && before == null || time % 20 != 0 && on && before != null) return;
        try {
            if (bars == null) bars = Class.forName("yesman.epicfight.config.ClientConfig").getField("healthBarVisibility");
            Object now = bars.get(null), none = null;
            for (Object o : bars.getType().getEnumConstants()) if (o.toString().equals("NONE")) none = o;
            if (on && none != null && now != none) { before = now; bars.set(null, none); }
            else if (on && before == null) before = now; // já estava desligada
            else if (!on) { bars.set(null, before); before = null; }
        } catch (ReflectiveOperationException | RuntimeException ex) {
            barsMissing = true;
            OhmMod.LOGGER.warn("[OHM] barra de vida do Epic Fight fora de alcance: {}", ex.toString());
        }
    }

    private static java.lang.reflect.Field guide;
    private static boolean guideMissing;

    /** 0.10.46, pedido do criador: o Epic Fight não contorna de vermelho quem está na mira. A escolha é relida a cada recarga da configuração dele, então aqui também. */
    private static void outline() {
        if (guideMissing || !Compat.epicFight() || time % 20 != 0 && guide != null) return;
        try {
            if (guide == null) guide = Class.forName("yesman.epicfight.config.ClientConfig").getField("enableTargetEntityGuide");
            if (guide.getBoolean(null)) guide.setBoolean(null, false);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            guideMissing = true;
            OhmMod.LOGGER.warn("[OHM] contorno de alvo do Epic Fight fora de alcance: {}", ex.toString());
        }
    }

    /** Quem tem placa ou barra não repete o nome na etiqueta do jogo. */
    @SubscribeEvent
    public static void tag(RenderNameTagEvent event) {
        State s = all.get(event.getEntity().getId());
        if (s != null && s.e == event.getEntity() && (s.shown > 0.02f || s.e == top)) event.setCanRender(TriState.FALSE);
    }

    static void clear() { all.clear(); top = focus = null; view = null; }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { clear(); }
}
