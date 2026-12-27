package com.ohm.client.yard;

import com.ohm.client.AethrKeys;
import com.ohm.client.ClientGuild;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Plate;
import com.ohm.combat.Powers.Power;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Escolha do Tudo livre (0.10.8): a tecla própria dela abre aqui. Nhar põe na mão qualquer vestígio, e a
 * Manifestação também troca sem voltar à página inicial. Quem decide continua sendo o servidor.
 */
public final class FreeScreen extends Folio {
    private static final int RELICS = 4;
    private int row, cell;

    public FreeScreen() { super(Component.translatable("ohm.livre.titulo"), null, 380, 190); }

    /** O mundo segue: a resposta precisa chegar, e o golpe inimigo não espera a escolha. */
    @Override public boolean isPauseScreen() { return false; }

    public static boolean on() { return ClientGuild.lab(com.ohm.yard.Lab.FREE); }
    public void refresh() { rebuildWidgets(); }

    @Override
    protected void init() {
        super.init();
        int x = left + 10, full = w - 20, n = Power.values().length - 1, pw = (full - (n - 1) * 4) / n;
        for (Power p : Power.values()) if (p != Power.NENHUMA)
            plate(x + (p.ordinal() - 1) * (pw + 4), top + 32, pw, 16, "ohm.poder." + p.id(), () -> ClientGuild.ask("manifestacao", p.ordinal())).chosen(p == AethrKeys.power());
        row = top + 66;
        if (AethrKeys.power() == Power.NHAR) {
            cell = (full - (RELICS - 1) * 4) / RELICS;
            for (int i = 0; i < RELICS; i++) {
                int at = i;
                plate(x + i * (cell + 4), row + 6, cell, 20, "ohm.livre.vestigio." + i, () -> ClientGuild.ask("livre_escolha", 64 + at)).chosen(AethrKeys.relic() == i);
            }
        }
        foot(3, 4, "ohm.atlas.abrir", () -> minecraft.setScreen(new AtlasScreen(this)));
        foot(2, 4, "ohm.lab.inicio", () -> { YardScreen.openArena(); });
        foot(1, 4, "ohm.livre.desligar", () -> { ClientGuild.ask("tudo_livre", 0); onClose(); });
        setInitialFocus(foot(0, 4, "ohm.patio.fechar", this::onClose));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        int x = left + 10, full = w - 20;
        Power p = AethrKeys.power();
        para(g, Component.translatable(p == Power.NHAR ? "ohm.livre.vestigio.desc" : p == Power.NENHUMA ? "ohm.livre.sem_poder" : "ohm.livre.pronto"), x, row + 34, full, 0xFFB4B8BE);
    }
}
