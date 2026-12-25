package com.ohm.client.yard;

import com.ohm.client.ClientGuild;
import com.ohm.client.Graphics;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Plate;
import com.ohm.client.vfx.Vfx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * Efeitos da Arena (0.10.10, doc 032 §2). O perfil é do jogo inteiro; a comparação vale só aqui e volta ao normal na saída. Trocar o que
 * se compara encerra as cenas em curso e não mexe na luta.
 */
public final class EffectsScreen extends Folio {
    private int text;

    public EffectsScreen(Screen back) { super(Component.translatable("ohm.efeitos.titulo"), back, 400, 226); }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    protected void init() {
        super.init();
        boolean photon = Vfx.installed(), in = photon && ClientGuild.inYard();
        int x = left + 10, full = w - 20, n = Graphics.VFX.length, pw = (full - (n - 1) * 4) / n;
        for (int i = 0; i < n; i++) {
            int to = i;
            Plate b = plate(x + i * (pw + 4), top + 42, pw, 16, "ohm.efeitos." + Graphics.VFX[i], () -> { Graphics.setVfx(to); rebuildWidgets(); }).chosen(Graphics.vfx() == i);
            b.setTooltip(Tooltip.create(Component.translatable("ohm.efeitos.desc")));
            b.active = photon;
        }
        Vfx.Look[] all = Vfx.Look.values();
        int cw = (full - (all.length - 1) * 4) / all.length;
        for (int i = 0; i < all.length; i++) {
            Vfx.Look to = all[i];
            Plate b = plate(x + i * (cw + 4), top + 76, cw, 16, "ohm.efeitos.ver." + to.id(), () -> { Vfx.look(to); rebuildWidgets(); }).chosen(Vfx.look() == to);
            b.setTooltip(Tooltip.create(Component.translatable("ohm.efeitos.ver." + to.id() + ".desc")));
            b.active = in;
        }
        int hw = (full - 4) / 2;
        Plate one = plate(x, top + 98, hw, 16, "ohm.efeitos.isolado", () -> { onClose(); minecraft.setScreen(null); Vfx.sample(); });
        one.setTooltip(Tooltip.create(Component.translatable("ohm.efeitos.isolado.desc")));
        one.active = in;
        Plate line = plate(x + hw + 4, top + 98, hw, 16, Vfx.panel() ? "ohm.efeitos.painel.sim" : "ohm.efeitos.painel.nao", () -> { Vfx.panel(!Vfx.panel()); rebuildWidgets(); }).chosen(Vfx.panel());
        line.setTooltip(Tooltip.create(Component.translatable("ohm.efeitos.painel.desc")));
        line.active = in;
        boolean lab = ClientGuild.inLab(), fresh = ClientGuild.lab(com.ohm.yard.Lab.SAMPLE);
        Plate swap = plate(x, top + 120, full, 16, fresh ? "ohm.amostra.botao.sim" : "ohm.amostra.botao.nao", () -> { ClientGuild.ask("bancada", com.ohm.yard.Lab.SAMPLE); onClose(); minecraft.setScreen(null); }).chosen(fresh);
        swap.setTooltip(Tooltip.create(Component.translatable("ohm.amostra.desc")));
        swap.active = lab;
        text = top + 142;
        setInitialFocus(foot(0, 2, "ohm.patio.fechar", this::onClose));
        foot(1, 2, "ohm.lab.inicio", YardScreen::openArena);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        int x = left + 10, full = w - 20, y = text;
        g.drawString(font, Component.translatable("ohm.efeitos.perfil"), x, top + 31, 0xFFD9B25F, false);
        g.drawString(font, Component.translatable("ohm.efeitos.comparar"), x, top + 65, 0xFFD9B25F, false);
        if (Vfx.installed() && !ClientGuild.inYard()) { para(g, Component.translatable("ohm.efeitos.fora"), x, y, full, 0xFFB4B8BE); return; }
        for (Component c : Vfx.report()) y = lines(g, font, c, x, y, full, 0xFFE8DCC4) + 2;
    }

    private static int lines(GuiGraphics g, Font font, Component c, int x, int y, int width, int rgb) {
        for (FormattedCharSequence s : font.split(c, width)) { g.drawString(font, s, x, y, rgb, true); y += 10; }
        return y;
    }

    /** O mesmo diagnóstico durante a luta, no canto esquerdo, só quando pedido. */
    public static void panel(GuiGraphics g, Font font, int w, int h) {
        if (!Vfx.panel() || !ClientGuild.inYard()) return;
        int y = h / 3, wide = Math.min(210, w / 2);
        for (Component c : Vfx.report()) {
            int rows = font.split(c, wide).size();
            g.fill(4, y - 3, 12 + wide, y + rows * 10, 0x90100C0A);
            y = lines(g, font, c, 8, y, wide, 0xFFE8DCC4) + 5;
        }
    }
}
