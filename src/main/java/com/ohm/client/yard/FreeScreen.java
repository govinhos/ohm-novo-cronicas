package com.ohm.client.yard;

import com.ohm.client.AethrKeys;
import com.ohm.client.ClientGuild;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Plate;
import com.ohm.client.ui.PowerMark;
import com.ohm.combat.Matter;
import com.ohm.combat.Powers.Power;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Escolha do Tudo livre (0.10.8): a tecla de colher abre aqui. Orun põe na mão qualquer matéria ou par, Nhar qualquer vestígio, e a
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
        if (AethrKeys.power() == Power.ORUN) {
            int m = Matter.values().length;
            cell = (full - 62 - m * 4) / (m + 1);
            for (int line = 0; line < 2; line++) for (int i = line == 0 ? 0 : -1; i < m; i++) {
                int at = i, which = line;
                Plate b = plate(x + 62 + (i + 1) * (cell + 4), row + line * 24, cell, 20, "", () -> matter(which, at)).chosen(AethrKeys.matter(line) == i);
                b.setMessage(i < 0 ? Component.translatable("ohm.livre.nenhuma") : PowerMark.skill(Power.ORUN, 16 + i));
            }
        } else if (AethrKeys.power() == Power.NHAR) {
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

    /** Matéria da frente (0) ou de trás (1). As duas podem ser iguais: dão dois usos simples. */
    private static void matter(int which, int m) {
        int a = which == 0 ? m : Math.max(0, AethrKeys.matter(0)), b = which == 1 ? m : AethrKeys.matter(1);
        ClientGuild.ask("livre_escolha", a | b + 1 << 3);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        int x = left + 10, full = w - 20;
        Power p = AethrKeys.power();
        if (p == Power.ORUN) {
            g.drawString(font, Component.translatable("ohm.livre.frente"), x, row + 6, 0xFFD9B25F, false);
            g.drawString(font, Component.translatable("ohm.livre.tras"), x, row + 30, 0xFFD9B25F, false);
            int f = Matter.fruit(AethrKeys.matter(0), AethrKeys.matter(1));
            Component one = AethrKeys.matter(0) < 0 ? Component.empty() : PowerMark.skill(p, 16 + AethrKeys.matter(0));
            para(g, f < 0 ? Component.empty() : AethrKeys.matter(1) < 0 || AethrKeys.matter(0) == AethrKeys.matter(1) ? Component.translatable("ohm.livre.sai.uma", one) : Component.translatable("ohm.livre.sai", one, PowerMark.skill(p, f)), x, row + 54, full, 0xFFF2E8D5);
        } else para(g, Component.translatable(p == Power.NHAR ? "ohm.livre.vestigio.desc" : p == Power.NENHUMA ? "ohm.livre.sem_poder" : "ohm.livre.pronto"), x, row + 34, full, 0xFFB4B8BE);
    }
}
