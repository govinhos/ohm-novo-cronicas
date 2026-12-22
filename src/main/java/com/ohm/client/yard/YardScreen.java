package com.ohm.client.yard;

import com.ohm.campaign.JourneyData;
import com.ohm.client.ClientGuild;
import com.ohm.client.ClientState;
import com.ohm.client.hud.LessonScreen;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Plate;
import com.ohm.yard.Yard;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Pátio da Lanterna (0.9.0): escolher o exercício e as condições dele. Garrick abre esta tela; dentro do pátio ela volta
 * na tecla do guia. Só aparecem as opções que mudam o exercício escolhido.
 */
public final class YardScreen extends Folio {
    /** Golpes do Devorador que o pátio sabe repetir, na ordem do número do golpe (1 a 5). */
    private static final int REPEATS = 6;
    private static Yard.Mode mode = Yard.Mode.BLUE;
    private static int plate, pace = 1, repeat;
    private static boolean loan = true, lessons;
    private final List<Plate> modes = new ArrayList<>();
    private final List<Yard.Mode> shown = new ArrayList<>();
    private int rx, rw, oy;

    public YardScreen() { super(Component.translatable("ohm.patio.titulo"), null, 400, 232); }

    /** Dentro do pátio o exercício espera enquanto a tela está aberta (mundo de um jogador). */
    @Override public boolean isPauseScreen() { return ClientGuild.inYard(); }

    public static void use(Yard.Spec s) {
        if (s == null || s.mode().trial()) return;
        mode = s.mode();
        plate = s.plate();
        pace = s.pace();
        repeat = s.repeat();
        loan = s.loan();
        lessons = s.lessons();
    }

    @Override
    protected void init() {
        super.init();
        modes.clear();
        shown.clear();
        boolean boss = ClientState.journey().has(JourneyData.F_BOSS_DEFEATED);
        for (Yard.Mode m : Yard.Mode.values()) if (!m.trial() && (boss || !m.boss())) shown.add(m);
        if (!shown.contains(mode)) mode = Yard.Mode.BLUE;
        int lw = Math.min(150, w * 2 / 5), row = Math.min(16, (h - 34 - 32) / shown.size()), y = top + 32;
        for (Yard.Mode m : shown) {
            modes.add(plate(left + 8, y, lw, row - 1, "ohm.patio.modo." + m.id(), () -> { mode = m; if (!m.boss()) repeat = 0; rebuildWidgets(); }).left().chosen(m == mode));
            y += row;
        }
        rx = left + lw + 18;
        rw = left + w - 10 - rx;
        oy = top + h - 28 - options() * 18;
        int o = oy;
        if (mode == Yard.Mode.DUMMY) o = option(o, "ohm.patio.armadura." + plate, () -> plate = (plate + 1) % 3);
        if (mode.boss()) {
            o = option(o, "ohm.patio.golpe." + repeat, () -> repeat = (repeat + 1) % REPEATS);
            o = option(o, "ohm.patio.ritmo." + pace, () -> pace = (pace + 1) % 3);
        }
        o = option(o, loan ? "ohm.patio.arma.emprestada" : "ohm.patio.arma.minha", () -> loan = !loan);
        if (mode != Yard.Mode.DUMMY) option(o, lessons ? "ohm.patio.licao.sim" : "ohm.patio.licao.nao", () -> lessons = !lessons);
        boolean in = ClientGuild.inYard();
        int n = in ? 4 : 3;
        foot(0, n, in ? "ohm.patio.trocar" : "ohm.patio.comecar", () -> {
            ClientGuild.ask("patio", new Yard.Spec(mode, plate, pace, repeat, loan, lessons).pack());
            minecraft.setScreen(null);
        });
        if (in) foot(1, n, "ohm.patio.repetir", () -> { ClientGuild.ask("patio_repetir", 0); minecraft.setScreen(null); });
        foot(in ? 2 : 1, n, "ohm.patio.sinais", () -> minecraft.setScreen(LessonScreen.review(this)));
        foot(in ? 3 : 2, n, in ? "ohm.patio.sair" : "ohm.patio.fechar", () -> { if (ClientGuild.inYard()) ClientGuild.ask("patio_sair", 0); minecraft.setScreen(null); });
    }

    private static int options() { return mode == Yard.Mode.DUMMY ? 2 : mode.boss() ? 4 : 2; }

    private int option(int y, String key, Runnable r) {
        plate(rx, y, rw, 16, key, () -> { r.run(); rebuildWidgets(); }).left();
        return y + 18;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        int y = para(g, Component.translatable("ohm.patio.modo." + mode.id()), rx, top + 34, rw, GOLD) + 3;
        g.enableScissor(rx, y, rx + rw, oy - 4);
        y = para(g, Component.translatable("ohm.patio.modo." + mode.id() + ".desc"), rx, y, rw, INK) + 4;
        para(g, Component.translatable("ohm.patio.regra"), rx, y, rw, DIM);
        g.disableScissor();
    }
}
