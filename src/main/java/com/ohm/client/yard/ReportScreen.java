package com.ohm.client.yard;

import com.ohm.client.ClientGuild;
import com.ohm.client.ui.Folio;
import com.ohm.yard.Yard;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Relatório do pátio (0.9.0): o que foi medido nesta tentativa e, ao lado, a diferença para a anterior do mesmo
 * exercício. Assim se comparam duas armas ou duas árvores. O que não foi medido não vira zero: a linha não aparece.
 */
public final class ReportScreen extends Folio {
    /** {@code good}: +1 quando mais é melhor, −1 quando menos é melhor, 0 quando é só informação. */
    private record Line(String key, String value, float delta, int good, String unit) {}
    private final CompoundTag t;
    private final List<Line> lines = new ArrayList<>();

    public ReportScreen(CompoundTag tag) {
        super(Component.translatable(tag.getBoolean("venceu") ? "ohm.relatorio.venceu" : "ohm.relatorio.caiu"), null, 330, 236);
        t = tag;
        Yard.Spec s = Yard.Spec.unpack(t.getInt("pedido"));
        YardScreen.use(s);
        add("tempo", t.getInt("tempo") / 20f, "tempo", 20, 0, " s");
        add("dano", t.getFloat("dano"), "dano", 1, 1, "");
        if (t.getInt("tempo") > 0) {
            float dps = t.getFloat("dano") * 20 / t.getInt("tempo"), old = old().getInt("tempo") > 0 ? old().getFloat("dano") * 20 / old().getInt("tempo") : Float.NaN;
            lines.add(new Line("dps", num(dps), dps - old, 1, ""));
        }
        if (t.getFloat("postura") > 0) add("postura", t.getFloat("postura"), "postura", 1, 1, "");
        lines.add(new Line("custos", num(t.getFloat("vigor")) + " / " + t.getInt("energia"), Float.NaN, 0, ""));
        add("recebido", t.getFloat("recebido"), "recebido", 1, -1, "");
        int sw = t.getInt("golpes");
        if (sw > 0) {
            lines.add(new Line("golpes", t.getInt("acertos") + " / " + sw, Float.NaN, 0, ""));
            float v = t.getFloat("vigor") / sw, ov = old().getInt("golpes") > 0 ? old().getFloat("vigor") / old().getInt("golpes") : Float.NaN;
            lines.add(new Line("vigor", num(v), v - ov, -1, ""));
        }
        if (t.getInt("aparos_tentados") > 0) lines.add(new Line("aparos", t.getInt("aparos") + " / " + t.getInt("aparos_tentados"), t.getInt("aparos") - oldInt("aparos"), 1, ""));
        if (t.getInt("esquivas") > 0) lines.add(new Line("esquivas", t.getInt("esquivas") + " (" + Component.translatable("ohm.relatorio.perfeitas", t.getInt("perfeitas")).getString() + ")", t.getInt("perfeitas") - oldInt("perfeitas"), 1, ""));
        if (t.getInt("guardas") + t.getInt("quebradas") > 0) lines.add(new Line("guardas", t.getInt("guardas") + " / " + t.getInt("quebradas"), Float.NaN, 0, ""));
        if (t.getInt("atingido") > 0) add("atingido", t.getInt("atingido"), "atingido", 1, -1, "");
        if (t.getInt("posturas") > 0) add("posturas", t.getInt("posturas"), "posturas", 1, 1, "");
        if (t.getInt("primeira_quebra") >= 0) lines.add(new Line("quebra", num(t.getInt("primeira_quebra") / 20f) + " s", old().contains("primeira_quebra") && old().getInt("primeira_quebra") >= 0 ? (t.getInt("primeira_quebra") - old().getInt("primeira_quebra")) / 20f : Float.NaN, -1, " s"));
        // Recursos e Manifestação (0.10.5): o que se compara entre os modelos A e B.
        if (t.getInt("lancados") > 0) add("lancados", t.getInt("lancados"), "lancados", 1, 0, "");
        if (t.getInt("recusas") > 0) add("recusas", t.getInt("recusas"), "recusas", 1, -1, "");
        if (t.getInt("sem_esquiva") > 0) add("sem_esquiva", t.getInt("sem_esquiva") / 20f, "sem_esquiva", 20, -1, " s");
        if (t.getInt("poder") > 0) {
            var p = com.ohm.combat.Powers.Power.byId(t.getInt("poder"));
            lines.add(new Line("manifestacao", com.ohm.client.ui.PowerMark.name(p).getString(), Float.NaN, 0, ""));
            add("reacoes", t.getInt("poder_reacoes"), "poder_reacoes", 1, 1, "");
            add("reserva", t.getInt("poder_gasto"), "poder_gasto", 1, 0, "");
        }
        add("doses", t.getInt("doses"), "doses", 1, -1, "");
        // Momento do aparo, só quando houve aparo medido: quantos ticks antes do contato a guarda foi tocada.
        if (t.contains("folga")) lines.add(new Line("folga", num(t.getFloat("folga") / 20f) + " s", Float.NaN, 0, ""));
        if (t.contains("cedo")) lines.add(new Line("cedo", num(t.getFloat("cedo") / 20f) + " s", Float.NaN, 0, ""));
    }

    /** Recurso infinito em uma das tentativas: os números ficam, a comparação não. */
    private boolean fair() { return !t.contains("alterado") && !old().contains("alterado") && (old().isEmpty() || old().getInt("pedido") == t.getInt("pedido") && old().getInt("poder") == t.getInt("poder")); }
    private CompoundTag old() { return t.getCompound("anterior"); }
    private float oldInt(String k) { return old().contains(k) ? old().getInt(k) : Float.NaN; }
    private static String num(float v) { return Math.abs(v - Math.round(v)) < 0.05f ? String.valueOf(Math.round(v)) : String.format("%.1f", v); }

    private void add(String key, float v, String field, float div, int good, String unit) {
        float o = !fair() ? Float.NaN : old().contains(field) ? old().getFloat(field) / div : Float.NaN; // getFloat também lê inteiros
        lines.add(new Line(key, num(v) + unit, v - o, good, unit));
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    protected void init() {
        super.init();
        if (ClientGuild.inYard()) {
            foot(0, 3, "ohm.patio.repetir", () -> { ClientGuild.ask("patio_repetir", 0); minecraft.setScreen(null); });
            foot(1, 3, "ohm.patio.outro", () -> minecraft.setScreen(new YardScreen()));
            foot(2, 3, YardScreen.quitKey(), YardScreen::quit);
        } else foot(0, 3, "ohm.patio.fechar", this::onClose);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        Yard.Mode[] all = Yard.Mode.values();
        Component name = Component.translatable("ohm.patio.modo." + all[Math.floorMod(t.getInt("modo"), all.length)].id());
        g.drawString(font, name, left + w - 12 - font.width(name), top + 13, MUTED, false);
        int a = top + 32, b = top + h - 30, y = a - scroll;
        g.enableScissor(left, a, left + w, b);
        int vx = left + w - 78;
        for (Line l : lines) {
            g.drawString(font, Component.translatable("ohm.relatorio." + l.key), left + 12, y, MUTED, false);
            g.drawString(font, l.value, vx - font.width(l.value), y, INK, false);
            if (fair() && !Float.isNaN(l.delta) && Math.abs(l.delta) >= 0.05f) {
                boolean up = l.delta > 0, better = l.good != 0 && up == l.good > 0;
                String d = (up ? "\u25B2 " : "\u25BC ") + num(Math.abs(l.delta)) + l.unit;
                g.drawString(font, d, vx + 12, y, l.good == 0 ? DIM : better ? JADE : CORAL, false);
            }
            y += 12;
        }
        if (!fair()) y = para(g, Component.translatable("ohm.relatorio.alterado"), left + 12, y + 3, w - 24, CORAL);
        else if (!old().isEmpty() && old().getInt("modelo") != t.getInt("modelo")) y = para(g, Component.translatable("ohm.relatorio.modelos", old().getInt("modelo") == 1 ? "B" : "A", t.getInt("modelo") == 1 ? "B" : "A"), left + 12, y + 3, w - 24, GOLD);
        else if (!old().isEmpty()) y = para(g, Component.translatable("ohm.relatorio.comparado"), left + 12, y + 3, w - 24, DIM);
        g.disableScissor();
        limit(y, a, b);
        bar(g, left + w - 6);
    }
}
