package com.ohm.client.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/**
 * Folha das telas da Guilda (0.9.0): quadro que se adapta à janela, título serifado e uma coluna de texto que rola.
 * Pátio, relatório e guia são folhas; uma tela nova só diz o conteúdo.
 */
public abstract class Folio extends Screen {
    protected static final int GOLD = 0xFFD9B25F, INK = 0xFFF2E8D5, MUTED = 0xFFB4B8BE, DIM = 0xFF7C828C, JADE = 0xFF6FD39A, CORAL = 0xFFF08A78, VIOLET = 0xFFB59CF2, RULE = 0x60707C90;
    protected final Screen back;
    protected int left, top, w, h, scroll, bottomOf;
    private final int wantW, wantH;

    protected Folio(Component title, Screen back, int wantW, int wantH) {
        super(title);
        this.back = back;
        this.wantW = wantW;
        this.wantH = wantH;
    }

    @Override
    protected void init() {
        w = Math.min(wantW, width - 16);
        h = Math.min(wantH, height - 16);
        left = (width - w) / 2;
        top = (height - h) / 2;
    }

    @Override public void onClose() { minecraft.setScreen(back); }

    protected Plate plate(int x, int y, int pw, int ph, String key, Runnable r) { return addRenderableWidget(new Plate(x, y, pw, ph, Component.translatable(key), r)); }

    /** Rodapé: botões de mesma largura, da direita para a esquerda. */
    protected Plate foot(int i, int of, String key, Runnable r) {
        int bw = Math.min(110, (w - 16 - (of - 1) * 4) / of);
        return plate(left + w - 8 - (i + 1) * bw - i * 4, top + h - 24, bw, 18, key, r);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        g.fillGradient(0, 0, width, height, 0xA0070A0E, 0xD8030507);
        g.fill(left - 2, top - 2, left + w + 2, top + h + 2, 0xE0000000);
        g.fillGradient(left, top, left + w, top + h, 0xF6182230, 0xF60C1118);
        g.renderOutline(left - 1, top - 1, w + 2, h + 2, 0xFF6A5C3C);
        g.fill(left, top, left + w, top + 1, GOLD);
        g.drawString(font, Serif.of(title, Serif.TITLE), left + 12, top + 11, INK, false);
        g.fill(left + 10, top + 26, left + w - 10, top + 27, RULE);
    }

    /** Parágrafo; devolve o y seguinte. */
    protected int para(GuiGraphics g, Component c, int x, int y, int pw, int color) {
        for (FormattedCharSequence s : font.split(c, pw)) { g.drawString(font, s, x, y, color, false); y += 10; }
        return y;
    }

    /** Fim da área rolável: {@code end} é o y do último texto já com a rolagem aplicada. */
    protected void limit(int end, int areaTop, int areaBottom) {
        bottomOf = Math.max(0, end + scroll - areaBottom);
        scroll = Mth.clamp(scroll, 0, bottomOf);
        if (bottomOf <= 0) return;
        int area = areaBottom - areaTop, bh = Math.max(10, area * area / (area + bottomOf));
        barY = areaTop + (area - bh) * scroll / bottomOf;
        barH = bh;
    }
    protected int barY, barH;

    protected void bar(GuiGraphics g, int x) { if (bottomOf > 0) g.fill(x, barY, x + 2, barY + barH, 0xA0B4B8BE); }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        scroll = Mth.clamp(scroll - (int) Math.round(dy * 14), 0, Math.max(0, bottomOf));
        return true;
    }
}
