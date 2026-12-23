package com.ohm.client.hud;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Escolha de diálogo (0.6.2, doc 008 §4): opções selecionáveis por teclado (↑/↓ ou W/S, Enter/Espaço, 1–4) e
 * mouse (passar por cima foca, clicar escolhe), com o foco bem marcado. Só abre depois de a última fala ter
 * sido confirmada, então o toque que revela texto nunca é o mesmo que escolhe. Esc cancela a conversa
 * sem decidir nada pelo jogador.
 */
public final class ChoiceScreen extends Screen {
    private final int choiceId;
    private final String[] keys;
    private int focus;
    private int top, rowH = 18, left, width2;

    public ChoiceScreen(int choiceId, String[] keys) {
        super(Component.translatable("ohm.escolha.titulo"));
        this.choiceId = choiceId;
        this.keys = keys;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        width2 = Math.min(360, width - 40);
        left = width / 2 - width2 / 2;
        top = Math.max(20, Math.min((int) (height * 0.62f), height - keys.length * rowH - 18)); // cinco opções cabem em janela baixa
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        // sem desfoque nem escurecer: a cena continua visível atrás das opções
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        int hover = at(mx, my);
        if (hover >= 0) focus = hover;
        g.drawCenteredString(font, Component.translatable("ohm.escolha.titulo"), width / 2, top - 14, 0xC8B89A);
        for (int i = 0; i < keys.length; i++) {
            int y = top + i * rowH;
            boolean f = i == focus;
            g.fill(left, y, left + width2, y + rowH - 2, f ? 0xE0302418 : 0xB0140F0B);
            g.fill(left, y, left + 2, y + rowH - 2, f ? 0xFFE0A050 : 0xFF5A4A36);
            String label = (i + 1) + ".  " + Component.translatable(keys[i]).getString();
            g.drawString(font, (f ? "› " : "  ") + label, left + 8, y + 5, f ? 0xFFF2DFB8 : 0xFFB8A88C, false);
        }
        g.drawCenteredString(font, Component.translatable("ohm.escolha.dica"), width / 2, top + keys.length * rowH + 4, 0x8A7C66);
        super.render(g, mx, my, pt);
    }

    private int at(double mx, double my) {
        if (mx < left || mx > left + width2) return -1;
        int i = (int) Math.floor((my - top) / rowH);
        return i >= 0 && i < keys.length && my >= top ? i : -1;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int i = at(mx, my);
        if (button == 0 && i >= 0) {
            pick(i);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_W) { focus = (focus + keys.length - 1) % keys.length; return true; }
        if (key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_S) { focus = (focus + 1) % keys.length; return true; }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_SPACE) { pick(focus); return true; }
        if (key >= GLFW.GLFW_KEY_1 && key < GLFW.GLFW_KEY_1 + keys.length) { pick(key - GLFW.GLFW_KEY_1); return true; }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            Subtitles.cancelChoice();
            onClose();
            return true;
        }
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false; // Esc é tratado acima (cancela a conversa sem escolher)
    }

    private void pick(int i) {
        Subtitles.choose(choiceId, i);
        onClose();
    }
}
