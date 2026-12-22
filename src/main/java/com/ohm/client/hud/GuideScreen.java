package com.ohm.client.hud;

import com.ohm.campaign.Guide;
import com.ohm.campaign.JourneyData;
import com.ohm.client.ClientGuild;
import com.ohm.client.ClientState;
import com.ohm.client.Controls;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Serif;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Guia da Lanterna (0.9.0): páginas curtas, sempre na mesma ordem (o que faz, como usar, quando falha, praticar), com as
 * teclas do perfil. Só existem as páginas já abertas pela jornada; nada avisa do que ainda falta.
 */
public final class GuideScreen extends Folio {
    private static Guide.Page page = Guide.Page.CONTROLES;
    private final List<Guide.Page> pages = new ArrayList<>();
    private int tx, tw;

    public GuideScreen(Screen back) { super(Component.translatable("ohm.guia.titulo"), back, 410, 236); }

    @Override public boolean isPauseScreen() { return true; }

    @Override
    protected void init() {
        super.init();
        pages.clear();
        for (Guide.Page p : Guide.Page.values()) if (ClientGuild.pageOpen(p)) pages.add(p);
        if (pages.isEmpty()) return;
        if (!pages.contains(page)) page = pages.get(0);
        int lw = Math.min(118, w / 3), row = Math.min(17, (h - 40) / pages.size()), y = top + 32;
        for (Guide.Page p : pages) {
            plate(left + 8, y, lw, row - 1, "ohm.guia." + p.id(), () -> open(p)).left().chosen(p == page);
            y += row;
        }
        tx = left + lw + 20;
        tw = left + w - 14 - tx;
        int n = page == Guide.Page.ATAQUES || page.practice() && ClientGuild.q2() >= 2 ? 3 : 2;
        foot(0, n, "ohm.patio.fechar", this::onClose);
        foot(1, n, Controls.guideIcon() ? "ohm.guia.icone.sim" : "ohm.guia.icone.nao", () -> { Controls.flipGuideIcon(); rebuildWidgets(); });
        if (n == 3) {
            if (page.practice() && ClientGuild.q2() >= 2) foot(2, n, "ohm.guia.patio", () -> { ClientGuild.toYard(); minecraft.setScreen(null); });
            else foot(2, n, "ohm.patio.sinais", () -> minecraft.setScreen(LessonScreen.review(this)));
        }
        seen(page);
    }

    /** Abrir a página apaga o ponto dourado dela. */
    private static void seen(Guide.Page p) {
        if ((ClientGuild.guild().getInt("lidas") & 1 << p.ordinal()) == 0) ClientGuild.ask("guia_lida", p.ordinal());
    }

    private void open(Guide.Page p) {
        page = p;
        scroll = 0;
        rebuildWidgets();
    }

    private int section(GuiGraphics g, String part, int y) {
        String key = "ohm.guia." + page.id() + "." + part;
        if (!I18n.exists(key)) return y;
        g.drawString(font, Component.translatable("ohm.guia.parte." + part), tx, y, GOLD, false);
        return para(g, Subtitles.keyed(key), tx, y + 11, tw, INK) + 6;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        if (pages.isEmpty()) return;
        int a = top + 33, b = top + h - 30, y = a - scroll;
        g.enableScissor(tx - 2, a, left + w, b);
        g.drawString(font, Serif.of(Component.translatable("ohm.guia." + page.id()), Serif.TITLE), tx, y, INK, false);
        y += 18;
        if (page == Guide.Page.CRIATURAS) y = creatures(g, y);
        else for (String part : new String[] {"faz", "usar", "falha", "praticar"}) y = section(g, part, y);
        g.disableScissor();
        limit(y, a, b);
        bar(g, left + w - 6);
    }

    /** Só as criaturas que o personagem já enfrentou; as outras não deixam nem espaço em branco. */
    private int creatures(GuiGraphics g, int y) {
        JourneyData j = ClientState.journey();
        if (j.crawlerResolved()) y = creature(g, "rastejante", y);
        if (j.has(JourneyData.F_BOSS_DEFEATED)) y = creature(g, "devorador", y);
        if (ClientGuild.guild().getBoolean("javali")) y = creature(g, "javali", y);
        return y;
    }

    private int creature(GuiGraphics g, String id, int y) {
        g.drawString(font, Component.translatable("ohm.guia.criatura." + id), tx, y, GOLD, false);
        return para(g, Subtitles.keyed("ohm.guia.criatura." + id + ".texto"), tx, y + 11, tw, INK) + 8;
    }
}
