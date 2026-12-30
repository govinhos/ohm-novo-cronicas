package com.ohm.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/**
 * Botão das telas do OHM (0.9.0): placa escura com fio dourado. Herda foco, teclado e narração do botão do jogo; muda só
 * o desenho. {@code chosen} marca a opção ativa com cor e com um losango, para não depender só da cor.
 */
public class Plate extends Button {
    private static final int GOLD = 0xFFD9B25F, INK = 0xFFF2E8D5, DIM = 0xFF7C828C, LINE = 0xFF3A4252;
    public boolean chosen, left;
    private boolean tab, main;

    public Plate(int x, int y, int w, int h, Component text, Runnable press) {
        super(x, y, w, h, text, b -> press.run(), DEFAULT_NARRATION);
    }

    /** Texto à esquerda (linhas de lista). */
    public Plate left() { left = true; return this; }
    /** Aba (0.10.48): sem caixa; a aberta tem um fio dourado embaixo. */
    public Plate tab() { tab = true; return this; }
    /** A ação principal da tela: uma só, em dourado apagado. */
    public Plate main() { main = true; return this; }
    public Plate chosen(boolean c) { chosen = c; return this; }

    @Override
    protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
        boolean hot = active && isHoveredOrFocused();
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        if (tab) {
            if (hot || chosen) g.fillGradient(x, y, x + w, y + h, 0x00242C3A, chosen ? 0xC0303A4C : 0x80242C3A);
            g.fill(x, y + h - 1, x + w, y + h, chosen ? GOLD : hot ? 0xA0D9B25F : LINE);
        } else {
            if (main && active) g.fillGradient(x, y, x + w, y + h, hot ? 0xF0665026 : 0xF04A3A1C, hot ? 0xF0463718 : 0xF02C2312);
            else g.fill(x, y, x + w, y + h, !active ? 0xC0101318 : hot ? 0xF02C3646 : chosen ? 0xF0242C3A : 0xE0171C25);
            g.renderOutline(x, y, w, h, hot || chosen || main && active ? GOLD : LINE);
        }
        Font f = Minecraft.getInstance().font;
        int pad = left ? 8 : 4, room = w - pad * 2 + (left ? 4 : 0);
        float s = Math.min(1f, room / (float) Math.max(1, f.width(getMessage())));
        if (left && chosen) Serif.diamond(g, x + 4, y + h / 2, 2, GOLD);
        g.pose().pushPose();
        g.pose().translate(left ? x + pad + 2 : x + (w - f.width(getMessage()) * s) / 2f, y + (h - 8 * s) / 2f, 0);
        g.pose().scale(s, s, 1);
        g.drawString(f, getMessage(), 0, 0, !active ? DIM : tab && !chosen && !hot ? 0xFFB4B8BE : INK, false);
        g.pose().popPose();
    }
}
