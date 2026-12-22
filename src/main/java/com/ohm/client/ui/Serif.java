package com.ohm.client.ui;

import com.ohm.OhmMod;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

/**
 * Tipografia serifada do OHM (0.7.2, doc 017): EB Garamond (licença OFL, em assets/ohm/font), com a fonte padrão
 * como reserva de cada caractere que faltar. A linha de base fica 7 px abaixo do y pedido, como na fonte do jogo.
 */
public final class Serif {
    public static final ResourceLocation MENU = OhmMod.id("menu"), TEXT = OhmMod.id("texto"), TITLE = OhmMod.id("titulo"), MARK = OhmMod.id("marca");

    private Serif() {}

    public static Component of(Component c, ResourceLocation font) {
        return Component.empty().append(c).setStyle(Style.EMPTY.withFont(font));
    }

    public static Component of(String s, ResourceLocation font) {
        return Component.literal(s).setStyle(Style.EMPTY.withFont(font));
    }

    /** Texto com espaço extra entre letras (rótulos em caixa alta e a marca). Devolve a largura desenhada. */
    public static float spaced(GuiGraphics g, Font f, String s, ResourceLocation font, float x, float y, float gap, int color, boolean draw) {
        float cx = x;
        for (int i = 0; i < s.length(); i++) {
            Component c = of(String.valueOf(s.charAt(i)), font);
            if (draw) {
                g.pose().pushPose();
                g.pose().translate(cx, y, 0);
                g.drawString(f, c, 0, 0, color, false);
                g.pose().popPose();
            }
            cx += f.width(c) + (i < s.length() - 1 ? gap : 0);
        }
        return cx - x;
    }

    /** Losango cheio de raio r. */
    public static void diamond(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int d = -r; d <= r; d++) {
            int w = r - Math.abs(d);
            g.fill(cx - w, cy + d, cx + w + 1, cy + d + 1, color);
        }
    }

    /** Faixa horizontal que se apaga para a direita (ou para os dois lados, com {@code both}). */
    public static void fade(GuiGraphics g, int x0, int y0, int x1, int y1, int rgb, float alpha, boolean both) {
        int n = 32;
        for (int i = 0; i < n; i++) {
            int a = x0 + (x1 - x0) * i / n, b = x0 + (x1 - x0) * (i + 1) / n;
            float k = (i + 0.5f) / n;
            float v = both ? 1 - Math.abs(k * 2 - 1) : 1 - k;
            int al = (int) (255 * alpha * v);
            if (b > a && al > 0) g.fill(a, y0, b, y1, (al << 24) | (rgb & 0xFFFFFF));
        }
    }
}
