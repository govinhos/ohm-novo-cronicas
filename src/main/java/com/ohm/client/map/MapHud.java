package com.ohm.client.map;

import com.ohm.campaign.Place;
import com.ohm.client.Controls;
import com.ohm.client.ui.Ink;
import com.ohm.client.ui.Serif;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Canto superior direito da HUD (0.9.1): disco do mapa e, logo abaixo, a missão seguida. Em combate os dois se recolhem numa
 * bússola de uma linha. Ninguém mais desenha nessa faixa; quem vem ao lado recebe a borda livre.
 */
public final class MapHud {
    private static final int GOLD = 0xD9B25F, INK = 0xF2E8D5, MUTED = 0xB4B8BE, JADE = 0x6FD39A, NIGHT = 0x0B1018;
    /** Quanto do disco está aberto: 0 bússola, 1 disco. */
    private static float open = 1;

    private MapHud() {}

    /** @return {borda esquerda ocupada, y livre abaixo} */
    public static int[] render(GuiGraphics g, Font font, LocalPlayer p, int w, int h, boolean combat, float pt) {
        float dt = Math.min(3, net.minecraft.client.Minecraft.getInstance().getTimer().getRealtimeDeltaTicks());
        open = Mth.clamp(open + (combat ? -0.12f : 0.08f) * dt, 0, 1);
        if (combat && open < 0.5f) return compass(g, font, p, w, pt);
        int left = w - 8, y = 8;
        if (Tracker.disc() && MapData.ready()) {
            int r = h < 230 ? 42 : 58;
            float k = open * open * (3 - 2 * open);
            disc(g, font, p, w - 8 - r, 8 + r, r, k, pt);
            left = w - 8 - r * 2;
            y = 8 + r * 2 + 6;
        }
        int[] box = goal(g, font, p, w, y, pt);
        return new int[] {Math.min(left, box[0]), box[1]};
    }

    // ------------------------------------------------------------------ disco
    private static void disc(GuiGraphics g, Font font, LocalPlayer p, int cx, int cy, int r, float a, float pt) {
        Vec3 me = p.getPosition(pt);
        float range = Controls.mapRange(), px = r / range;
        Ink.disc(g, cx, cy, r, alpha(NIGHT, 0.62f * a));
        Ink.lens(g, MapData.texture(), cx, cy, r - 1, (float) (me.x - MapData.X0) / MapData.W, (float) (me.z - MapData.Z0) / MapData.H,
                range / MapData.W, range / MapData.H, 0.86f * a);
        // Caminho até o objetivo: um ponto a cada quatro blocos, só dentro do disco.
        int step = range > 100 ? 7 : range > 60 ? 5 : 3;
        int[] c = Tracker.route.cells;
        for (int i = c.length - 1; i >= 0; i -= step) {
            float x = (float) (Route.x(c[i]) - me.x) * px, z = (float) (Route.z(c[i]) - me.z) * px;
            if (x * x + z * z > (r - 5) * (r - 5) || x * x + z * z < 16) continue;
            int ix = Math.round(cx + x), iz = Math.round(cy + z);
            g.fill(ix - 1, iz - 1, ix + 1, iz + 1, alpha(0xFFE3A0, 0.85f * a));
        }
        for (Place pl : Place.values()) if (Tracker.knows(pl)) spot(g, pl.at(), me, cx, cy, r, px, pl.mark, 11, 0.95f * a, false);
        for (Tracker.Pin m : Tracker.pins()) spot(g, new Vec3(m.x() + 0.5, 0, m.z() + 0.5), me, cx, cy, r, px, m.mark(), 11, a, false);
        for (var s : Tracker.steps()) if (Tracker.goal() == null || Tracker.goal().step() != s) spot(g, s.at(), me, cx, cy, r, px, s.mark(), 12, 0.9f * a, false);
        // Aro fino de bronze gasto, com o norte marcado.
        Ink.ring(g, cx, cy, r - 1.2f, r + 1.2f, 1, alpha(0x2A2014, a));
        Ink.ring(g, cx, cy, r - 0.6f, r + 0.6f, 1, alpha(0x9C7B48, a));
        Component n = Component.translatable("ohm.mapa.norte");
        int nw = font.width(n);
        g.fill(cx - nw / 2 - 2, cy - r - 4, cx + nw / 2 + 2, cy - r + 5, alpha(NIGHT, 0.9f * a));
        g.drawString(font, n, cx - nw / 2, cy - r - 3, alpha(GOLD, a), false);
        if (Tracker.goal() != null) spot(g, Tracker.goal().at(), me, cx, cy, r, px, Tracker.goal().mark(), 15, a, true);
        Ink.arrow(g, cx, cy, 4.5f, p.getViewYRot(pt) - 180, alpha(INK, a), alpha(0x17120C, a));
    }

    private static void spot(GuiGraphics g, Vec3 at, Vec3 me, int cx, int cy, int r, float px, com.ohm.campaign.Quest.Mark m, int size, float a, boolean stick) {
        float x = (float) (at.x - me.x) * px, y = (float) (at.z - me.z) * px, d = Mth.sqrt(x * x + y * y);
        if (d > r - 7) {
            if (!stick) return;
            x *= (r - 2) / d; // o objetivo longe fica preso ao aro
            y *= (r - 2) / d;
        }
        Ink.icon(g, m, cx + x, cy + y, size, a);
    }

    private static int alpha(int rgb, float a) { return (int) (Mth.clamp(a, 0, 1) * 255) << 24 | rgb; }

    // ------------------------------------------------------------------ missão seguida
    private static int[] goal(GuiGraphics g, Font font, LocalPlayer p, int w, int y, float pt) {
        Tracker.Goal was = Tracker.done(), now = was != null ? was : Tracker.goal();
        if (now == null) return new int[] {w - 8, y};
        float a = was != null ? Mth.clamp((1 - Tracker.doneAge()) * 5, 0, 1) : Tracker.goalAge();
        if (a <= 0.04f) return new int[] {w - 8, y};
        int max = Math.min(150, w / 3);
        List<FormattedCharSequence> act = font.split(now.action(), max);
        String title = now.title().getString().toUpperCase(java.util.Locale.ROOT);
        float ts = 0.8f;
        int bw = Math.round(font.width(title) * ts) + 12;
        for (var s : act) bw = Math.max(bw, font.width(s));
        bw = Math.max(bw, 60) + 14;
        int x = w - 8 - bw + (was == null ? Math.round((1 - a) * 10) : 0), bh = 14 + Math.min(2, act.size()) * 10 + (was == null ? 11 : 0);
        g.fill(x, y, x + bw, y + bh, alpha(0x080A0E, 0.5f * a));
        g.fill(x + bw - 1, y, x + bw, y + bh, alpha(was != null ? JADE : GOLD, a));
        int c = was != null ? JADE : GOLD;
        Serif.diamond(g, x + 8, y + 7, 2, alpha(c, a));
        g.pose().pushPose();
        g.pose().translate(x + 14, y + 4, 0);
        g.pose().scale(ts, ts, 1);
        g.drawString(font, title, 0, 0, alpha(c, a), false);
        g.pose().popPose();
        int ty = y + 13;
        for (int i = 0; i < Math.min(2, act.size()); i++, ty += 10) {
            g.drawString(font, act.get(i), x + 6, ty, alpha(was != null ? MUTED : INK, a), false);
            // Concluído: um traço corre sobre a frase e ela sai.
            if (was != null) g.fill(x + 6, ty + 4, x + 6 + Math.round(font.width(act.get(i)) * Mth.clamp(Tracker.doneAge() * 4 - i * 0.6f, 0, 1)), ty + 5, alpha(JADE, a));
        }
        if (was == null) {
            Component d = Component.translatable("ohm.hud.metros", Math.round(Tracker.route.left(p.getPosition(pt))));
            Ink.arrow(g, x + 10, ty + 4, 3.2f, Tracker.bearing(p, pt), alpha(GOLD, a), alpha(0x17120C, a));
            g.pose().pushPose();
            g.pose().translate(x + 17, ty + 1, 0);
            g.pose().scale(0.85f, 0.85f, 1);
            g.drawString(font, d, 0, 0, alpha(MUTED, a), false);
            g.pose().popPose();
        }
        return new int[] {x, y + bh};
    }

    // ------------------------------------------------------------------ bússola (combate)
    private static int[] compass(GuiGraphics g, Font font, LocalPlayer p, int w, float pt) {
        float a = 1 - open * 2;
        int bw = w < 420 ? 56 : 92, x = w - 8 - bw, y = 8, cx = x + bw / 2;
        g.fill(x, y, x + bw, y + 11, alpha(0x080A0E, 0.45f * a));
        g.fill(x, y + 11, x + bw, y + 12, alpha(0x9C7B48, 0.8f * a));
        float yaw = p.getViewYRot(pt);
        String[] names = {"ohm.mapa.sul", "ohm.mapa.oeste", "ohm.mapa.norte", "ohm.mapa.leste"};
        for (int i = 0; i < 4; i++) {
            float t = Mth.wrapDegrees(i * 90 - yaw);
            if (Math.abs(t) > 80) continue;
            Component n = Component.translatable(names[i]);
            g.drawString(font, n, Math.round(cx + t / 90 * bw / 2) - font.width(n) / 2, y + 2, alpha(MUTED, a * (1 - Math.abs(t) / 100)), false);
        }
        g.fill(cx, y, cx + 1, y + 2, alpha(INK, a));
        if (Tracker.goal() != null) Ink.icon(g, Tracker.goal().mark(), cx + Mth.clamp(Tracker.bearing(p, pt), -85, 85) / 90 * bw / 2, y + 12, 9, a);
        return new int[] {x, y + 18};
    }
}
