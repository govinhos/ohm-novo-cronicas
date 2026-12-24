package com.ohm.client.yard;

import com.ohm.client.AethrKeys;
import com.ohm.client.ClientGuild;
import com.ohm.client.hud.Subtitles;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Plate;
import com.ohm.client.ui.PowerMark;
import com.ohm.combat.Powers;
import com.ohm.combat.Powers.Power;
import com.ohm.progress.Elar;
import com.ohm.yard.Lab;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * As trilhas de Elar (0.10.6): uma coluna por ramo, do fundamento à suprema. Clicar mostra o que a habilidade faz; um botão a põe na
 * tecla. Na Arena tudo está aberto e a contagem embaixo diz quantos pontos a mesma escolha pediria na campanha.
 */
public final class TrailScreen extends Folio {
    private static int pick;
    private int tw, y0, row, dx, dw, keysY;
    private final int[] nx = new int[Powers.TREE], ny = new int[Powers.TREE], nw = new int[Powers.TREE];

    public TrailScreen(Screen back) { super(Component.translatable("ohm.trilha.titulo"), back, 460, 250); }

    /** A sala continua andando: a resposta do servidor precisa chegar. */
    @Override public boolean isPauseScreen() { return false; }

    /** A árvore à vista: a da Manifestação em uso ou, para quem usa o Avesso (sem árvore), a de Aethr. */
    private static Power power() { return on() ? AethrKeys.power() : Power.AETHR; }
    private static boolean on() { return AethrKeys.on() && !AethrKeys.power().secret(); }
    private static int slot(int i) { return on() ? AethrKeys.slot(i) : -1; }
    public void refresh() { rebuildWidgets(); }
    private static void ask(String what, int arg) { ClientGuild.ask(what, arg); }

    @Override
    protected void init() {
        super.init();
        boolean in = ClientGuild.inLab();
        Power p = power();
        int bw = Math.min(64, (w - 150) / 4);
        for (Power q : Power.values()) if (q != Power.NENHUMA && !q.secret()) plate(left + w - 8 - (4 - q.ordinal()) * (bw + 3), top + 7, bw, 15, "ohm.poder." + q.id(), () -> ask("manifestacao", q.ordinal())).chosen(on() && q == p).active = in;
        tw = Math.min(270, w * 58 / 100);
        y0 = top + 43;
        keysY = top + h - 48;
        row = Math.min(34, (keysY - 6 - y0) / 4);
        int cw = tw / 3, nh = Math.min(24, row - 8);
        for (int k = 0; k < Powers.TREE; k++) {
            int b = Powers.branch(k), t = Powers.tier(k), x = left + 8 + b * cw, n = k;
            nw[k] = t == 1 ? (cw - 8) / 2 : cw - 6;
            nx[k] = t == 1 ? x + (k - Powers.SIDE) % 2 * (nw[k] + 2) : x;
            ny[k] = y0 + t * row;
            Plate a = plate(nx[k], ny[k], nw[k], nh, "", () -> { pick = n; scroll = 0; rebuildWidgets(); }).chosen(k == pick);
            a.setMessage(Component.empty());
            a.setTooltip(Tooltip.create(PowerMark.skill(p, k).copy().append("\n").append(Subtitles.keyed("ohm.poder." + p.id() + "." + (k + 1) + ".faz"))));
        }
        dx = left + tw + 16;
        dw = left + w - 12 - dx;
        // Em que tecla fica o que está escolhido.
        boolean crown = Powers.tier(pick) == 3;
        int each = crown ? dw : (dw - 6) / 3;
        for (int i = 0; i < Elar.SLOTS; i++) { // em cima a primeira página, embaixo a segunda
            if (crown != (i == Elar.CROWN_SLOT)) continue;
            int slot = i, col = crown ? 0 : i % (Elar.CROWN_SLOT + 1); // a suprema fica no meio da lista: 0 a 2 e 4 a 6 caem nas mesmas colunas
            Plate a = plate(dx + col * (each + 3), keysY - (crown || i > Elar.CROWN_SLOT ? 17 : 33), each, 15, "", () -> ask("elar_tecla", Elar.pack(p, slot, pick))).chosen(slot(i) == pick);
            a.setMessage(Component.translatable("ohm.trilha.usar", AethrKeys.label(i)));
            a.active = in && on();
        }
        // Três configurações por Manifestação: trocar não gasta nem recarrega nada.
        for (int i = 0; i < Elar.SETUPS; i++) {
            int which = i;
            Plate a = plate(left + w - 12 - (Elar.SETUPS - i) * 19 + 3, keysY + 1, 16, 15, "", () -> ask("elar_config", p.ordinal() << 4 | which)).chosen(on() && AethrKeys.setup() == i);
            a.setMessage(Component.literal(String.valueOf(i + 1)));
            a.setTooltip(Tooltip.create(Component.translatable("ohm.trilha.config", i + 1)));
            a.active = in && on();
        }
        int n = 5;
        foot(4, n, "ohm.trilha.conjunto", () -> ask("elar_conjunto", p.ordinal())).active = in;
        Plate echo = foot(3, n, "ohm.trilha.eco." + AethrKeys.echo(), () -> ask("elar_eco", AethrKeys.echo() + 1));
        echo.setTooltip(Tooltip.create(Component.translatable("ohm.trilha.eco.desc")));
        echo.active = in;
        boolean free = ClientGuild.lab(Lab.SURGE) && !ClientGuild.lab(Lab.SIM);
        Plate surge = foot(2, n, free ? "ohm.trilha.impeto.livre" : "ohm.trilha.impeto.normal", () -> ask("bancada", Lab.SURGE)).chosen(free);
        surge.setTooltip(Tooltip.create(Component.translatable("ohm.trilha.impeto.desc")));
        surge.active = in && !ClientGuild.lab(Lab.SIM);
        foot(1, n, "ohm.trilha.ficha", () -> minecraft.setScreen(AtlasScreen.at(this, p, pick)));
        foot(0, n, "ohm.patio.fechar", this::onClose);
    }

    private boolean freeSurge;
    /** O pedido do Ímpeto livre volta por outra mensagem: a tela se refaz quando ela muda. */
    @Override
    public void tick() {
        super.tick();
        boolean now = ClientGuild.lab(Lab.SURGE);
        if (now != freeSurge) { freeSurge = now; rebuildWidgets(); }
    }

    private static int key(int k) { for (int i = 0; i < Elar.SLOTS; i++) if (slot(i) == k) return i; return -1; }
    private int floor() { return keysY - (Powers.tier(pick) == 3 ? 21 : 37); }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        Power p = power();
        int tint = 0xFF000000 | PowerMark.tint(p), cw = tw / 3, nh = Math.min(24, row - 8);
        for (int b = 0; b < 3; b++) {
            int x = left + 8 + b * cw, mid = x + (cw - 6) / 2;
            Component c = Component.translatable("ohm.trilha.ramo." + p.id() + "." + b);
            g.drawString(font, c, mid - font.width(c) / 2, top + 31, GOLD, false);
            for (int t = 0; t < 3; t++) { // o caminho de um nó ao outro
                int ay = y0 + t * row + nh, by = y0 + (t + 1) * row;
                g.fill(mid, ay, mid + 1, by, 0x80000000 | PowerMark.tint(p));
            }
        }
        // Detalhe do nó escolhido.
        String key = "ohm.poder." + p.id() + "." + (pick + 1);
        int a = top + 31, end = floor(), y = a - scroll;
        g.enableScissor(dx - 2, a, left + w - 4, end);
        PowerMark.draw(g, p, pick, dx + 6, y + 6, PowerMark.tint(p), 1);
        g.drawString(font, PowerMark.skill(p, pick), dx + 17, y + 2, tint, false);
        y += 15;
        y = para(g, Component.translatable("ohm.trilha.nivel." + Powers.tier(pick)), dx, y, dw, GOLD);
        y = para(g, Subtitles.keyed(key + ".faz"), dx, y, dw, INK) + 3;
        String cool = Powers.cool(p, pick) / 20 + " s";
        y = para(g, Powers.tier(pick) == 3 ? Component.translatable("ohm.trilha.custo.suprema", cool) : Component.translatable("ohm.trilha.custo", Powers.cost(p, pick), cool), dx, y, dw, MUTED) + 3;
        y = para(g, Subtitles.keyed(key + ".como"), dx, y, dw, MUTED);
        g.disableScissor();
        limit(y, a, end);
        bar(g, left + w - 8);
        // As teclas e o preço da mesma escolha na campanha.
        int kx = left + 8, kw = (tw - 12) / Elar.SLOTS;
        for (int i = 0; i < Elar.SLOTS; i++) {
            int k = slot(i), x = kx + i * (kw + 2);
            g.fill(x, keysY, x + kw, keysY + 18, 0xB0101722);
            g.renderOutline(x, keysY, kw, 18, k >= 0 ? tint : RULE);
            small(g, AethrKeys.label(i).getString().replace(" ", ""), x + 2, keysY + 2, kw - 4, GOLD);
            if (k >= 0) PowerMark.draw(g, p, k, x + kw - 8, keysY + 11, PowerMark.tint(p), 1);
        }
        int room = dw - Elar.SETUPS * 19 - 2;
        small(g, on() ? Component.translatable("ohm.trilha.pontos", Elar.price(AethrKeys.slots())).getString() : Component.translatable("ohm.trilha.escolha").getString(), dx, keysY + 5, room, on() ? MUTED : CORAL);
    }

    /** Uma linha que encolhe para caber. */
    private void small(GuiGraphics g, String s, int x, int y, int room, int color) {
        float z = Math.min(1, room / (float) Math.max(1, font.width(s)));
        g.pose().pushPose();
        g.pose().translate(x, y + (1 - z) * 4, 0);
        g.pose().scale(z, z, 1);
        g.drawString(font, s, 0, 0, color, false);
        g.pose().popPose();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        Power p = power();
        int nh = Math.min(24, row - 8);
        for (int k = 0; k < Powers.TREE; k++) { // sinal, nome e tecla por cima de cada placa
            int slot = key(k), cy = ny[k] + nh / 2;
            boolean on = slot >= 0 || k == pick;
            int c = on ? 0xF8F0DE : PowerMark.tint(p);
            if (Powers.tier(k) == 1) PowerMark.draw(g, p, k, nx[k] + nw[k] / 2, cy, c, 1);
            else {
                PowerMark.draw(g, p, k, nx[k] + 10, cy, c, 1);
                Component name = PowerMark.skill(p, k);
                int room = nw[k] - 21;
                var lines = font.split(name, room);
                float s = lines.size() > 2 ? 0.75f : 1;
                if (s < 1) lines = font.split(name, (int) (room / s));
                int n = Math.min(2, lines.size());
                g.pose().pushPose();
                g.pose().translate(nx[k] + 18, cy - n * 4.5f * s, 0);
                g.pose().scale(s, s, 1);
                for (int i = 0; i < n; i++) g.drawString(font, lines.get(i), 0, i * 9, on ? INK : MUTED, false);
                g.pose().popPose();
            }
            if (slot >= 0) {
                String t = AethrKeys.label(slot).getString().replace(" ", "");
                int x = nx[k] + nw[k] - font.width(t) - 3;
                g.fill(x - 2, ny[k] - 3, x + font.width(t) + 1, ny[k] + 6, 0xFFD9B25F);
                g.drawString(font, t, x, ny[k] - 2, 0xFF17120A, false);
            }
        }
    }
}
