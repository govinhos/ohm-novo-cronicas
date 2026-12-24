package com.ohm.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Plate;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Escolha guiada da tecla de colher: mostra com o que ela bate, oferece uma livre e aceita qualquer outra que a pessoa apertar. */
public final class KeyScreen extends Folio {
    private InputConstants.Key pick = AethrKeys.GATHER.getKey();
    private boolean listening;

    public KeyScreen() { super(Component.translatable("ohm.tecla.colher.titulo"), null, 330, 150); }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    protected void init() {
        super.init();
        InputConstants.Key free = KeyCare.free();
        int y = top + h - 48;
        plate(left + 8, y, w - 16, 18, listening ? "ohm.tecla.colher.aperte" : "ohm.tecla.colher.outra", () -> { listening = true; rebuildWidgets(); }).chosen(listening);
        Plate use = foot(1, 2, "", () -> { pick = free; keep(); });
        use.setMessage(free == null ? Component.translatable("ohm.tecla.colher.sem_livre") : Component.translatable("ohm.tecla.colher.usar", free.getDisplayName()));
        use.active = free != null && !free.equals(pick);
        Plate same = foot(0, 2, "", this::keep);
        same.setMessage(Component.translatable("ohm.tecla.colher.ficar", pick.getDisplayName()));
        same.active = !pick.equals(InputConstants.UNKNOWN);
    }

    private void keep() {
        KeyCare.set(pick);
        Controls.gatherKeep(pick.getName()); // não pergunta de novo por esta mesma tecla
        onClose();
    }

    private void take(InputConstants.Key key) { pick = key; listening = false; rebuildWidgets(); }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (!listening) return super.keyPressed(key, scan, mods);
        if (key == GLFW.GLFW_KEY_ESCAPE) { listening = false; rebuildWidgets(); }
        else take(InputConstants.getKey(key, scan));
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (listening && button > 2) { take(InputConstants.Type.MOUSE.getOrCreate(button)); return true; } // só os botões laterais: os três primeiros servem à tela
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        int y = para(g, Component.translatable("ohm.tecla.colher.agora", pick.getDisplayName()), left + 12, top + 34, w - 24, 0xFFF2E9D8) + 4;
        List<KeyMapping> with = KeyCare.rivals(pick);
        String names = String.join(", ", with.stream().map(k -> Component.translatable(k.getName()).getString()).toList());
        para(g, with.isEmpty() ? Component.translatable("ohm.tecla.colher.livre") : Component.translatable("ohm.tecla.colher.bate", names), left + 12, y, w - 24, with.isEmpty() ? 0xFF6FD39A : 0xFFE0805F);
    }
}
