package com.ohm.client.yard;

import com.ohm.client.hud.Subtitles;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Ink;
import com.ohm.client.ui.Plate;
import com.ohm.client.ui.PowerMark;
import com.ohm.combat.Arms;
import com.ohm.combat.Powers;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Grip;
import com.ohm.combat.Powers.Power;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Ficha de uma habilidade (0.10.5): o que faz, gesto, custo, duração, segunda ordem, por que falha e o golpe desenhado para cada tipo
 * de arma. O desenho lê a mesma tabela que fere ({@link Powers}): mudou lá, muda aqui.
 */
public final class PowerScreen extends Folio {
    private Power power;
    private int k;
    private Arms.Profile arm;
    private int lw;

    public PowerScreen(Screen back, Power power, int k) {
        super(Component.translatable("ohm.poder.ficha"), back, 420, 240);
        this.power = power == Power.NENHUMA ? Power.AETHR : power;
        this.k = k;
        var p = net.minecraft.client.Minecraft.getInstance().player;
        Arms.Profile held = p == null ? null : Arms.of(p.getMainHandItem());
        arm = held == null ? this.power.show() : held;
    }

    @Override public boolean isPauseScreen() { return true; }

    @Override
    protected void init() {
        super.init();
        int tw = (w - 16 - 8) / 3;
        for (Power p : Power.values()) if (p != Power.NENHUMA) plate(left + 8 + (p.ordinal() - 1) * (tw + 4), top + 28, tw, 15, "ohm.poder." + p.id(), () -> { power = p; turn(); }).chosen(p == power);
        lw = Mth.clamp(w * 2 / 5, 118, 160);
        int y = top + 47;
        // Duas setas: a habilidade (quinze por poder) e a arma (os vinte e quatro perfis).
        for (int line = 0; line < 2; line++) {
            boolean skill = line == 0;
            for (int d = -1; d <= 1; d += 2) { int step = d; plate(d < 0 ? left + 8 : left + 8 + lw - 15, y, 15, 15, d < 0 ? "ohm.trilha.antes" : "ohm.trilha.depois", () -> { if (skill) k = Math.floorMod(k + step, Powers.N); else arm = Arms.ALL.get(Math.floorMod(Arms.ALL.indexOf(arm) + step, Arms.ALL.size())); turn(); }); }
            Plate b = plate(left + 25, y, lw - 34, 15, "", () -> { if (skill) k = Math.floorMod(k + 1, Powers.N); else arm = Arms.ALL.get(Math.floorMod(Arms.ALL.indexOf(arm) + 1, Arms.ALL.size())); turn(); });
            b.setMessage(skill ? PowerMark.skill(power, k) : arm(arm));
            y += 16;
        }
        // Atalho por jeito de usar: cai na primeira arma da família.
        Grip[] all = Grip.values();
        int gw = (lw - 6) / 4;
        for (int i = 0; i < all.length; i++) {
            Grip a = all[i];
            plate(left + 8 + i % 4 * (gw + 2), y + 3 + i / 4 * 15, gw, 14, "ohm.poder.arma." + a.id(), () -> { for (Arms.Profile q : Arms.ALL) if (Grip.of(q.family()) == a) { arm = q; break; } turn(); }).chosen(a == Grip.of(arm.family()));
        }
        foot(0, 3, "ohm.patio.fechar", this::onClose);
    }

    private static Component arm(Arms.Profile a) { return new net.minecraft.world.item.ItemStack(a.item().get()).getHoverName(); }

    /** O que a habilidade faz com esta arma: o gesto próprio dela, se houver, ou o do jeito de usar. */
    public static Component gesture(Power p, int k, Arms.Profile a) {
        String key = "ohm.poder." + p.id() + "." + (k + 1) + ".", id = Powers.root(a);
        return Subtitles.keyed(net.minecraft.client.resources.language.I18n.exists(key + id) ? key + id : key + Grip.of(a.family()).id());
    }

    private void turn() { scroll = 0; rebuildWidgets(); }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        int dy = top + 47 + 32 + 36, db = top + h - 8;
        scene(g, left + 8, dy, lw, db - dy);
        int x = left + lw + 18, tw = left + w - 14 - x, a = top + 48, b = top + h - 30, y = a - scroll;
        String key = "ohm.poder." + power.id() + "." + (k + 1);
        g.enableScissor(x - 2, a, left + w - 4, b);
        PowerMark.draw(g, power, k, x + 6, y + 5, PowerMark.tint(power), 1);
        g.drawString(font, PowerMark.skill(power, k), x + 17, y + 1, 0xFF000000 | PowerMark.tint(power), false);
        y += 15;
        y = para(g, Subtitles.keyed(key + ".faz"), x, y, tw, INK) + 3;
        y = para(g, arm(arm).copy().append(": ").append(gesture(power, k, arm)), x, y, tw, GOLD) + 4;
        int win = Powers.window(power, k);
        String life = win > 0 ? secs(win) : Component.translatable("ohm.poder.imediato").getString();
        y = para(g, Powers.tier(k) == 3 ? Component.translatable("ohm.poder.numeros.suprema", secs(Powers.cool(power, k)), life) : Component.translatable("ohm.poder.numeros", Powers.cost(power, k), secs(Powers.cool(power, k)), life), x, y, tw, MUTED) + 4;
        y = part(g, "ohm.poder.gesto", key + ".como", x, y, tw, INK);
        y = part(g, "ohm.poder.segunda", key + ".segunda", x, y, tw, INK);
        y = part(g, "ohm.poder.falha", key + ".falha", x, y, tw, CORAL);
        g.disableScissor();
        limit(y, a, b);
        bar(g, left + w - 8);
    }

    private int part(GuiGraphics g, String head, String text, int x, int y, int tw, int color) {
        g.drawString(font, Component.translatable(head), x, y, GOLD, false);
        return para(g, Subtitles.keyed(text), x, y + 10, tw, color) + 4;
    }

    private static String secs(int ticks) { return ticks % 20 == 0 ? ticks / 20 + " s" : String.format("%.1f s", ticks / 20f); }

    // ------------------------------------------------------------------ desenho visto de cima
    /** Um ciclo: o viajante age, a habilidade alcança o alvo, e recomeça. */
    private void scene(GuiGraphics g, int x, int y, int sw, int sh) {
        if (sh < 24) return;
        g.fill(x, y, x + sw, y + sh, 0xFF10161E);
        g.renderOutline(x, y, sw, sh, RULE);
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
