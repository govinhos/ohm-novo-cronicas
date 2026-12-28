package com.ohm.client.yard;

import com.ohm.client.AethrKeys;
import com.ohm.client.ClientGuild;
import com.ohm.client.hud.Subtitles;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Ink;
import com.ohm.client.ui.Plate;
import com.ohm.client.ui.PowerMark;
import com.ohm.combat.Powers;
import com.ohm.combat.Powers.Power;
import com.ohm.progress.Caminho;
import com.ohm.progress.Elar;
import com.ohm.yard.Lab;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

/**
 * A árvore dos Caminhos (0.10.43, foto do criador): a Manifestação no centro e três troncos a 120°, cada um da sua cor, com ramos de ícones
 * redondos e um emblema na ponta. À direita, o que a habilidade escolhida faz e o único passo possível: abrir ou pôr numa tecla. O que
 * está em cada lugar vem de {@link Caminho}; esta tela não conhece habilidade nenhuma pelo nome.
 */
public final class TrailScreen extends Folio {
    private static final int[] TINTS = {0x8FB4E0, 0x86C49A, 0xE09A84};
    /** Direção dos troncos: em cima, embaixo à esquerda, embaixo à direita. */
    private static final double[] TURN = {-Math.PI / 2, Math.PI * 5 / 6, Math.PI / 6};
    private static int pick;
    private int tw, areaY, keysY, dx, dw, foot;
    private float cx, cy, reach, node;
    private final float[] nx = new float[Powers.TREE], ny = new float[Powers.TREE];

    public TrailScreen(Screen back) { super(Component.translatable("ohm.caminho.titulo"), back, 540, 320); }

    /** A sala continua andando: a resposta do servidor precisa chegar. */
    @Override public boolean isPauseScreen() { return false; }

    /** A árvore à vista: a da Manifestação em uso ou, para quem usa o Avesso (sem árvore), a de Aethr. */
    private static Power power() { return on() ? AethrKeys.power() : Power.AETHR; }
    private static boolean on() { return AethrKeys.on() && Caminho.has(AethrKeys.power()); }
    private static int slot(int i) { return on() ? AethrKeys.slot(i) : -1; }
    public void refresh() { rebuildWidgets(); }
    private static void ask(String what, int arg) { ClientGuild.ask(what, arg); }

    // ------------------------------------------------------------------ situação de cada lugar
    private static boolean learned(int n) { int k = Caminho.skill(power(), n); return k >= 0 && on() && AethrKeys.learned(k); }
    private static boolean reached(int n) { return on() && Caminho.reached(power(), n, AethrKeys::learned); }
    private static boolean buy(int n) { return on() && Caminho.skill(power(), n) >= 0 && !learned(n) && reached(n) && Caminho.price(n) <= AethrKeys.points(); }

    @Override
    protected void init() {
        super.init();
        boolean in = ClientGuild.inLab();
        Power p = power();
        int bw = Math.min(64, (w - 150) / 4);
        for (Power q : Power.values()) if (Caminho.has(q)) plate(left + w - 8 - (4 - q.ordinal()) * (bw + 3), top + 7, bw, 15, "ohm.poder." + q.id(), () -> ask("manifestacao", q.ordinal())).chosen(on() && q == p).active = in;
        tw = w * 57 / 100;
        areaY = top + 28;
        keysY = top + h - 50;
        layout();
        dx = left + tw + 14;
        dw = left + w - 12 - dx;
        int k = Caminho.skill(p, pick);
        foot = keysY + 2;
        if (k >= 0 && !learned(pick)) {
            Plate a = plate(dx, keysY + 1, dw, 17, "", () -> ask("elar_aprender", p.ordinal() << 8 | k)).chosen(buy(pick));
            a.setMessage(Component.translatable(!on() ? "ohm.trilha.escolha" : !reached(pick) ? "ohm.caminho.antes" : buy(pick) ? "ohm.caminho.abrir" : "ohm.caminho.pouco", Caminho.price(pick)));
            a.active = in && buy(pick);
        } else if (k >= 0) { // em que tecla fica
            boolean crown = Powers.crown(p, k);
            int count = crown ? 1 : Elar.CROWN_SLOT, each = (dw - (count - 1) * 3) / count, x = dx;
            for (int i = 0; i < Elar.SLOTS; i++) {
                if (crown != (i == Elar.CROWN_SLOT)) continue;
                int slot = i;
                Plate a = plate(x, keysY + 1, each, 17, "", () -> ask("elar_tecla", Elar.pack(p, slot, k))).chosen(slot(i) == k);
                a.setMessage(crown ? Component.translatable("ohm.trilha.usar", AethrKeys.label(i)) : AethrKeys.label(i));
                a.setTooltip(Tooltip.create(Component.translatable("ohm.trilha.usar", AethrKeys.label(i))));
                a.active = in;
                x += each + 3;
            }
        }
        // Três configurações por Manifestação: trocar não gasta nem recarrega nada.
        for (int i = 0; i < Elar.SETUPS; i++) {
            int which = i;
            Plate a = plate(left + 8 + i * 17, areaY + 14, 15, 13, "", () -> ask("elar_config", p.ordinal() << 4 | which)).chosen(on() && AethrKeys.setup() == i);
            a.setMessage(Component.literal(String.valueOf(i + 1)));
            a.setTooltip(Tooltip.create(Component.translatable("ohm.trilha.config", i + 1)));
            a.active = in && on();
        }
        int n = 5;
        Plate again = foot(4, n, "ohm.caminho.refazer", () -> ask("elar_refazer", p.ordinal()));
        again.setTooltip(Tooltip.create(Component.translatable("ohm.caminho.refazer.desc")));
        again.active = in && on();
        Plate echo = foot(3, n, "ohm.trilha.eco." + AethrKeys.echo(), () -> ask("elar_eco", AethrKeys.echo() + 1));
        echo.setTooltip(Tooltip.create(Component.translatable("ohm.trilha.eco.desc")));
        echo.active = in;
        boolean free = ClientGuild.lab(Lab.SURGE) && !ClientGuild.lab(Lab.SIM);
        Plate surge = foot(2, n, free ? "ohm.trilha.impeto.livre" : "ohm.trilha.impeto.normal", () -> ask("bancada", Lab.SURGE)).chosen(free);
        surge.setTooltip(Tooltip.create(Component.translatable("ohm.trilha.impeto.desc")));
        surge.active = in && !ClientGuild.lab(Lab.SIM);
        foot(1, n, "ohm.trilha.ficha", () -> { if (k >= 0) minecraft.setScreen(AtlasScreen.at(this, p, k)); }).active = k >= 0;
        foot(0, n, "ohm.patio.fechar", this::onClose);
    }

    /** Lugares na tela: tudo sai do centro e do comprimento do tronco. */
    private void layout() {
        float tall = keysY - 6 - areaY;
        reach = Math.min((tall - 44) / 1.5f, (tw / 2f - 18) / 0.87f);
        node = Mth.clamp(reach * 0.085f, 7, 10);
        cx = left + 8 + tw / 2f;
        cy = areaY + 22 + reach + Math.max(0, (tall - 44 - reach * 1.5f) / 2);
        for (int n = 0; n < Powers.TREE; n++) {
            int b = Powers.branch(n), t = Powers.tier(n);
            double far = new double[]{0.33, 0.56, 0.68, 1}[t] * reach, aside = t == 1 ? ((n - Powers.SIDE) % 2 == 0 ? -0.27 : 0.27) * reach : 0, c = Math.cos(TURN[b]), s = Math.sin(TURN[b]);
            nx[n] = (float) (cx + c * far - s * aside);
            ny[n] = (float) (cy + s * far + c * aside);
        }
    }

    private float size(int n) { return Powers.tier(n) == 3 ? node * 1.7f : Powers.tier(n) == 0 ? node * 1.15f : node; }

    private boolean freeSurge;
    /** O pedido do Ímpeto livre volta por outra mensagem: a tela se refaz quando ela muda. */
    @Override
    public void tick() {
        super.tick();
        boolean now = ClientGuild.lab(Lab.SURGE);
        if (now != freeSurge) { freeSurge = now; rebuildWidgets(); }
    }

    // ------------------------------------------------------------------ entrada
    private int at(double mx, double my) {
        for (int n = 0; n < Powers.TREE; n++) { double x = mx - nx[n], y = my - ny[n], r = size(n) + 2; if (x * x + y * y <= r * r) return n; }
        return -1;
    }

    private void choose(int n) { if (n != pick) { pick = n; scroll = 0; rebuildWidgets(); } }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int n = at(mx, my);
        if (n >= 0 && button == 0) { choose(n); return true; }
        return super.mouseClicked(mx, my, button);
    }

    /** Setas para os lados: passa pelos lugares sem o mouse. */
    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_LEFT) { choose(Math.floorMod(pick + (key == GLFW.GLFW_KEY_RIGHT ? 1 : -1), Powers.TREE)); return true; }
        return super.keyPressed(key, scan, mods);
    }

    // ------------------------------------------------------------------ desenho
    /** Linha reta de qualquer inclinação. */
    private static void line(GuiGraphics g, float x0, float y0, float x1, float y1, float wide, int color) {
        float x = x1 - x0, y = y1 - y0;
        g.pose().pushPose();
        g.pose().translate(x0, y0, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotation((float) Math.atan2(y, x)));
        g.pose().scale(Mth.sqrt(x * x + y * y), wide, 1);
        g.pose().translate(0, -0.5f, 0);
        g.fill(0, 0, 1, 1, color);
        g.pose().popPose();
    }

    /** Sinal ampliado. */
    private static void mark(GuiGraphics g, Power p, int k, float x, float y, float z, int rgb, float alpha) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(z, z, 1);
        g.pose().translate(-0.5f, -0.5f, 0);
        PowerMark.draw(g, p, k, 0, 0, rgb, alpha);
        g.pose().popPose();
    }

    private void link(GuiGraphics g, int a, int b, int rgb) {
        boolean lit = learned(b), near = learned(a);
        if (lit) line(g, nx[a], ny[a], nx[b], ny[b], 4, 0x30000000 | rgb);
        line(g, nx[a], ny[a], nx[b], ny[b], lit ? 1.6f : 1, (lit ? 0xF0000000 : near ? 0x90000000 : 0x48000000) | rgb);
    }

    private void tree(GuiGraphics g, int mx, int my) {
        Power p = power();
        float beat = 0.5f + 0.5f * Mth.sin(net.minecraft.Util.getMillis() / 600f);
        int over = at(mx, my), core = PowerMark.tint(p);
        g.enableScissor(left + 4, areaY, left + 8 + tw, keysY - 3);
        Ink.ring(g, cx, cy, reach * 0.985f, reach * 0.985f + 1, 1, 0x38000000 | core);
        Ink.ring(g, cx, cy, reach * 0.985f + 4, reach * 0.985f + 5, 1, 0x24000000 | core);
        for (int b = 0; b < 3; b++) { // o feixe do tronco vai até onde o Caminho foi aberto; daí em diante, só o traço
            int rgb = TINTS[b], end = Powers.CROWN + b;
            float far = learned(end) ? 1 : learned(Powers.MASTER + b) ? 0.68f : learned(Powers.SIDE + 2 * b) || learned(Powers.SIDE + 2 * b + 1) ? 0.5f : learned(b) ? 0.33f : 0.12f;
            line(g, cx, cy, nx[end], ny[end], 1, 0x48000000 | rgb);
            float ex = cx + (nx[end] - cx) * far, ey = cy + (ny[end] - cy) * far;
            line(g, cx, cy, ex, ey, 7, 0x20000000 | rgb);
            line(g, cx, cy, ex, ey, 3.5f, 0x48000000 | rgb);
            line(g, cx, cy, ex, ey, 1.4f, 0xF0000000 | rgb);
            for (int i = 0; i < 2; i++) { link(g, b, Powers.SIDE + 2 * b + i, rgb); link(g, Powers.SIDE + 2 * b + i, Powers.MASTER + b, rgb); }
        }
        Ink.disc(g, cx, cy, node * 1.75f, 0xFF0C121B);
        Ink.ring(g, cx, cy, node * 1.55f, node * 1.75f, 1, 0xFF000000 | core);
        Ink.ring(g, cx, cy, node * 2.0f, node * 2.08f, 1, 0x90000000 | core);
        mark(g, p, p == Power.NHAR ? 2 : 0, cx, cy, node / 6.5f, core, 1);
        for (int n = 0; n < Powers.TREE; n++) {
            int k = Caminho.skill(p, n), rgb = TINTS[Powers.branch(n)];
            boolean own = learned(n), buy = buy(n), big = Powers.tier(n) == 3;
            float r = size(n), x = nx[n], y = ny[n];
            if (own) { Ink.disc(g, x, y, r + (big ? 7 : 3), 0x22000000 | rgb); if (big) Ink.disc(g, x, y, r + 3 + 2 * beat, 0x30000000 | rgb); }
            Ink.disc(g, x, y, r, own ? 0xFF1C2737 : 0xFF0B1018);
            Ink.ring(g, x, y, r - (big ? 1.6f : 1.1f), r, 1, (own ? 0xFF000000 : buy ? 0xC0000000 : 0x60000000) | rgb);
            if (n == pick) Ink.ring(g, x, y, r + 1.4f, r + 2.6f, 1, INK);
            else if (n == over) Ink.ring(g, x, y, r + 1.4f, r + 2.2f, 1, 0x90F2E8D5);
            if (k >= 0) mark(g, p, k, x, y, big ? r / 8f : r / 8.6f, own ? 0xF2E8D5 : rgb, own ? 1 : buy ? 0.8f : 0.4f);
            else g.fill((int) x - 1, (int) y - 1, (int) x + 1, (int) y + 1, 0x60000000 | rgb); // reservado
            if (buy) badge(g, "+", x + r * 0.75f, y - r * 0.75f, 0xFFD9B25F);
            else if (own) for (int i = 0; i < Elar.SLOTS; i++) if (slot(i) == k) badge(g, AethrKeys.label(i).getString(), x + r * 0.75f, y - r * 0.75f, 0xFF000000 | rgb);
        }
        g.disableScissor();
        for (int b = 0; b < 3; b++) { // nome do Caminho fora do tronco, longe dos ramos
            Component c = Component.translatable("ohm.caminho." + p.id() + "." + b);
            int e = Powers.CROWN + b, tx = b == 0 ? Math.round(nx[e] + size(e) + 8) : Math.round(nx[e] - font.width(c) / 2f), ty = b == 0 ? Math.round(ny[e] - 4) : Math.round(ny[e] - size(e) - 17);
            g.drawString(font, c, Mth.clamp(tx, left + 8, left + tw - font.width(c)), ty, 0xFF000000 | TINTS[b], true);
        }
        if (on()) g.drawString(font, Component.translatable("ohm.caminho.pontos", AethrKeys.points()), left + 9, areaY + 3, AethrKeys.points() > 0 ? GOLD : MUTED, false);
    }

    private void badge(GuiGraphics g, String s, float x, float y, int color) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(0.75f, 0.75f, 1);
        int half = font.width(s) / 2 + 2;
        g.fill(-half, -5, half + 1, 5, color);
        g.drawString(font, s, -font.width(s) / 2, -4, 0xFF17120A, false);
        g.pose().popPose();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        Power p = power();
        g.fill(left + tw + 9, areaY + 4, left + tw + 10, keysY + 18, RULE);
        tree(g, mx, my);
        // O que o lugar escolhido faz.
        int k = Caminho.skill(p, pick), b = Powers.branch(pick), tint = 0xFF000000 | TINTS[b], a = areaY + 5, end = foot - 5, y = a - scroll;
        String path = "ohm.caminho." + p.id() + "." + b;
        g.enableScissor(dx - 2, a, left + w - 4, end);
        if (k >= 0) PowerMark.draw(g, p, k, dx + 6, y + 6, TINTS[b], 1);
        y = para(g, k >= 0 ? PowerMark.skill(p, k) : Component.translatable("ohm.caminho.reservado"), dx + 17, y + 2, dw - 17, tint) + 3;
        y = para(g, Component.translatable("ohm.trilha.nivel." + Powers.tier(pick)).append(" · ").append(Component.translatable(path)), dx, y, dw, GOLD) + 2;
        if (k >= 0) {
            y = para(g, Subtitles.keyed("ohm.poder." + p.id() + "." + (k + 1) + ".faz"), dx, y, dw, INK) + 3;
            String cool = Powers.cool(p, k) / 20 + " s";
            y = para(g, Powers.crown(p, k) ? Component.translatable("ohm.trilha.custo.suprema", cool) : Component.translatable("ohm.trilha.custo", Powers.cost(p, k), cool), dx, y, dw, MUTED) + 3;
            y = para(g, Subtitles.keyed("ohm.poder." + p.id() + "." + (k + 1) + ".como"), dx, y, dw, MUTED) + 3;
        } else y = para(g, Component.translatable("ohm.caminho.reservado.desc"), dx, y, dw, MUTED) + 3;
        y = para(g, Component.translatable(path + ".frase"), dx, y, dw, tint);
        g.disableScissor();
        limit(y, a, end);
        bar(g, left + w - 8);
        // As cinco teclas.
        int kx = left + 8, kw = (tw - 8) / Elar.SLOTS;
        for (int i = 0; i < Elar.SLOTS; i++) {
            int s = slot(i), x = kx + i * kw, n = Caminho.place(p, s), c = n < 0 ? PowerMark.tint(p) : TINTS[Powers.branch(n)];
            g.fill(x, keysY, x + kw - 3, keysY + 19, 0xB0101722);
            g.renderOutline(x, keysY, kw - 3, 19, s >= 0 ? 0xFF000000 | c : RULE);
            g.drawString(font, AethrKeys.label(i), x + 4, keysY + 6, GOLD, false);
            if (s >= 0) PowerMark.draw(g, p, s, x + kw - 13, keysY + 9, c, 1);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int n = at(mx, my), k = n < 0 ? -1 : Caminho.skill(power(), n);
        if (n >= 0) g.renderTooltip(font, k >= 0 ? PowerMark.skill(power(), k) : Component.translatable("ohm.caminho.reservado"), mx, my);
    }
}
