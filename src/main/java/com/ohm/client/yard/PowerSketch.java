package com.ohm.client.yard;

import com.ohm.client.hud.Subtitles;
import com.ohm.client.ui.Ink;
import com.ohm.client.ui.PowerMark;
import com.ohm.combat.Arms;
import com.ohm.combat.Powers;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Grip;
import com.ohm.combat.Powers.Power;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * O golpe de uma habilidade visto de cima (0.10.5), para cada arma. Lê a mesma tabela que fere ({@link Powers}): mudou lá, muda aqui.
 */
public final class PowerSketch {
    private PowerSketch() {}

    /** O que a habilidade faz com esta arma: o gesto próprio dela, se houver, ou o do jeito de usar. */
    public static Component gesture(Power p, int k, Arms.Profile a) {
        String key = "ohm.poder." + p.id() + "." + (k + 1) + ".", id = Powers.root(a);
        return Subtitles.keyed(net.minecraft.client.resources.language.I18n.exists(key + id) ? key + id : key + Grip.of(a.family()).id());
    }

    // ------------------------------------------------------------------ desenho visto de cima
    /** Um ciclo: o viajante age, a habilidade alcança o alvo, e recomeça. */
    static void scene(GuiGraphics g, Power power, int k, Arms.Profile arm, int x, int y, int sw, int sh) {
        if (sh < 24) return;
        g.fill(x, y, x + sw, y + sh, 0xFF10161E);
        g.renderOutline(x, y, sw, sh, 0x60707C90);
        var beats = Powers.beats(power, k, arm);
        double foe = Grip.of(arm.family()).far() ? 7 : 2.4, min = -2, max = foe + 2;
        for (Beat b : beats) {
            double o = (b.self() ? 0 : foe) + b.ahead(), r = b.a();
            boolean round = b.shape() == Powers.Shape.RING || b.shape() == Powers.Shape.PILLAR || b.shape() == Powers.Shape.ZONE || b.shape() == Powers.Shape.ARC || b.shape() == Powers.Shape.CHAIN;
            if (round) { min = Math.min(min, o - r); max = Math.max(max, o + r); } else max = Math.max(max, o + r);
        }
        double s = Math.min((sw - 12) / (max - min), (sh - 12) / 7.0);
        float ox = (float) (x + sw / 2.0 - (max + min) / 2 * s), oy = y + sh / 2f;
        float t = (Util.getMillis() % 2600) / 50f; // 52 ticks por ciclo
        int tint = 0xFF000000 | PowerMark.tint(power);
        g.enableScissor(x + 1, y + 1, x + sw - 1, y + sh - 1);
        for (Beat b : beats) {
            float age = t - 8 - b.delay();
            double life = b.shape() == Powers.Shape.ZONE ? Math.min(28, b.b()) : 12;
            float on = age < 0 || age > life ? 0 : 1 - (float) (age / life) * 0.7f;
            int c = (int) (40 + 190 * on) << 24 | tint & 0xFFFFFF;
            float cx = ox + (float) (((b.self() ? 0 : foe) + b.ahead()) * s);
            switch (b.shape()) {
                case LINE -> { float len = (float) (b.a() * s), half = (float) Math.max(1.5, b.b() * s); if (on > 0) g.fill((int) cx, (int) (oy - half), (int) (cx + len * Math.min(1, age / 3)), (int) (oy + half), c); g.renderOutline((int) cx, (int) (oy - half), (int) len, (int) (2 * half), 0x80000000 | tint & 0xFFFFFF); }
                case CROSS -> { float half = (float) (b.a() * com.ohm.combat.Forms.CROSS_HALF * s), deep = (float) (Math.max(0.9, b.b()) * s); // visto de cima, os dois cortes de pé são uma faixa larga e rasa
                    if (on > 0) g.fill((int) (cx - 1), (int) (oy - half), (int) (cx + 1), (int) (oy + half), c);
                    g.renderOutline((int) (cx - deep), (int) (oy - half), (int) (2 * deep), (int) (2 * half), 0x80000000 | tint & 0xFFFFFF); }
                case ARC -> wedge(g, cx, oy, (float) (b.a() * s), b.b(), c);
                case CHAIN -> { for (int i = 0; i < Math.min(3, (int) b.b()); i++) { float px = ox + (float) ((foe + 1.2 * i) * s), py = oy + (i % 2 == 0 ? 0 : (float) (1.6 * s)), qx = i == 0 ? cx : ox + (float) ((foe + 1.2 * (i - 1)) * s), qy = i == 0 ? oy : oy + ((i - 1) % 2 == 0 ? 0 : (float) (1.6 * s)); stroke(g, qx, qy, px, py, c); Ink.ring(g, px, py, 2, 3.5f, 1, c); } }
                default -> { float r = (float) (b.a() * s); Ink.ring(g, cx, oy, Math.max(0, r - 1.2f), r, 1, 0x80000000 | tint & 0xFFFFFF); if (on > 0) Ink.disc(g, cx, oy, r * Math.min(1, 0.3f + age / 5), (int) (90 * on) << 24 | tint & 0xFFFFFF); }
            }
        }
        Ink.disc(g, ox, oy, 3, 0xFFF2E8D5);                       // quem usa
        Ink.ring(g, ox + (float) (foe * s), oy, 2.5f, 4, 1, 0xFFF08A78); // o alvo
        g.disableScissor();
        g.fill(x + 1, y + sh - 2, x + 1 + Math.round((sw - 2) * t / 52), y + sh - 1, 0x80D9B25F);
    }

    private static void stroke(GuiGraphics g, float ax, float ay, float bx, float by, int c) {
        int n = Math.max(1, (int) Math.max(Math.abs(bx - ax), Math.abs(by - ay)));
        for (int i = 0; i <= n; i++) { int px = Math.round(ax + (bx - ax) * i / n), py = Math.round(ay + (by - ay) * i / n); g.fill(px, py, px + 1, py + 1, c); }
    }

    private static void wedge(GuiGraphics g, float cx, float cy, float r, double half, int c) {
        for (int i = 0; i <= 40; i++) {
            double a = -half + 2 * half * i / 40;
            for (float q = r; q > r * 0.55f; q -= 1.5f) { int px = Math.round(cx + (float) Math.cos(a) * q), py = Math.round(cy + (float) Math.sin(a) * q); g.fill(px, py, px + 1, py + 1, c); }
        }
        if (half < 3) { stroke(g, cx, cy, cx + (float) Math.cos(half) * r, cy + (float) Math.sin(half) * r, c); stroke(g, cx, cy, cx + (float) Math.cos(half) * r, cy - (float) Math.sin(half) * r, c); }
    }
}
