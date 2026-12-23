package com.ohm.client.yard;

import com.ohm.campaign.Stand;
import com.ohm.client.ClientGuild;
import com.ohm.client.OhmClient;
import com.ohm.client.hud.Subtitles;
import com.ohm.client.ui.Figure;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Plate;
import com.ohm.client.ui.Serif;
import com.ohm.combat.Arms;
import com.ohm.combat.Gestures;
import com.ohm.equip.Pair;
import com.ohm.progress.Path;
import com.ohm.yard.Yard;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Escolha do jeito de lutar (0.10.0, doc 024): grupos em cima, caminhos à esquerda, o próprio personagem com a arma no meio e o
 * que ela faz à direita. A tela só mostra e pede; {@link Stand} confere o lugar e entrega a arma.
 */
public final class PathScreen extends Folio {
    private static Path path;
    private static float turn = 25;
    private int fx, fy, fw, fh, tx, tw;

    public PathScreen() {
        super(Component.translatable("ohm.caminho.titulo"), null, 440, 250);
        Path now = Path.of(ClientGuild.inYard() ? ClientGuild.yard().getString("caminho") : ClientGuild.guild().getString(Stand.PATH));
        if (now != null && now.available()) path = now;
        if (path == null || !path.available()) path = Path.ALL.get(0);
    }

    /** No treino o inimigo espera enquanto se lê; na praça o mundo segue, para o gesto da técnica aparecer no corpo. */
    @Override public boolean isPauseScreen() { return ClientGuild.inYard(); }

    private static List<Path> in(Path.Group g) { return Path.ALL.stream().filter(p -> p.group() == g && p.available()).toList(); }

    @Override
    protected void init() {
        super.init();
        List<Path.Group> groups = java.util.Arrays.stream(Path.Group.values()).filter(g -> !in(g).isEmpty()).toList();
        int gw = (w - 16 - (groups.size() - 1) * 4) / groups.size(), x = left + 8;
        for (Path.Group g : groups) {
            plate(x, top + 31, gw, 15, g.key(), () -> pick(in(g).get(0))).chosen(g == path.group());
            x += gw + 4;
        }
        List<Path> list = in(path.group());
        int y0 = top + 52, room = top + h - 30 - y0, lw = Math.min(104, w / 4), row = Math.min(19, room / list.size()), y = y0;
        String taken = ClientGuild.guild().getString(Stand.PATH);
        for (Path p : list) {
            Plate b = plate(left + 8, y, lw, row - 2, p.key(), () -> pick(p)).left().chosen(p == path);
            if (p.id().equals(taken)) b.setMessage(Component.translatable("ohm.caminho.atual", Component.translatable(p.key())));
            y += row;
        }
        fx = left + 8 + lw + 6;
        fy = y0;
        fw = Math.min(100, w / 4);
        fh = room - 19;
        plate(fx, fy + fh + 3, fw, 16, "ohm.golpes.ver", () -> minecraft.setScreen(com.ohm.client.hud.GuideScreen.weapon(this, arm())));
        tx = fx + fw + 8;
        tw = left + w - 12 - tx;
        if (ClientGuild.inYard()) {
            boolean foe = ClientGuild.yard().getInt("modo") != Yard.Mode.DUMMY.ordinal();
            foot(0, 4, "ohm.caminho.levar", () -> send("caminho_levar", path.index()));
            foot(1, 4, "ohm.caminho.experimentar", () -> send("caminho_provar", path.index()));
            foot(2, 4, foe ? "ohm.caminho.boneco" : "ohm.caminho.inimigo", () -> send("caminho_alvo", foe ? 0 : 1));
            foot(3, 4, "ohm.patio.sair", () -> send("patio_sair", 0));
            return;
        }
        foot(0, 4, "ohm.caminho.levar", () -> send("caminho_levar", path.index()));
        foot(1, 4, "ohm.caminho.experimentar", () -> send("caminho_provar", path.index()));
        foot(2, 4, "ohm.caminho.ver", () -> ClientGuild.ask("caminho_ver", path.index())).active = Gestures.shows(arm());
        if (Stand.chosen(ClientGuild.guild())) foot(3, 4, "ohm.patio.fechar", this::onClose);
        else foot(3, 4, "ohm.caminho.depois", () -> send("caminho_depois", 0));
    }

    private Arms.Profile arm() { return Arms.of(path.sample()); }

    private void pick(Path p) {
        path = p;
        scroll = 0;
        rebuildWidgets();
    }

    private void send(String action, int arg) {
        ClientGuild.ask(action, arg);
        minecraft.setScreen(null);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (mx < fx || mx >= fx + fw || my < fy || my >= fy + fh) return super.mouseDragged(mx, my, button, dx, dy);
        turn = (turn + (float) dx * 2) % 360;
        return true;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        figure(g);
        int a = fy, b = fy + fh + 19, y = a - scroll;
        g.enableScissor(tx, a, left + w - 6, b);
        y = card(g, y);
        g.disableScissor();
        limit(y, a, b);
        bar(g, left + w - 6);
    }

    /** O próprio personagem com a arma do cartão: a peça entra nas mãos só durante o desenho e sai em seguida. */
    private void figure(GuiGraphics g) {
        LocalPlayer p = minecraft.player;
        if (p == null) return;
        Inventory inv = p.getInventory();
        int own = path.own(inv), hand = inv.selected;
        ItemStack main = inv.items.get(hand), off = inv.offhand.get(0), show = own >= 0 ? inv.items.get(own) : path.lend();
        Item left = Pair.copyOf(show);
        try {
            inv.items.set(hand, show);
            if (left != null || Pair.copy(off)) inv.offhand.set(0, left == null ? ItemStack.EMPTY : new ItemStack(left));
            Figure.traveller(g, p, fx, fy, fw, fh, turn, RULE);
        } finally {
            inv.items.set(hand, main);
            inv.offhand.set(0, off);
        }
        Component tip = Component.translatable("ohm.corpo.girar");
        if (font.width(tip) < fw) g.drawString(font, tip, fx + (fw - font.width(tip)) / 2, fy + fh - 10, DIM, false);
    }

    /** Verbo, golpes, técnica com custo, apoio e o ponto fraco. Os textos da arma são os mesmos do guia. */
    private int card(GuiGraphics g, int y) {
        Arms.Profile arm = arm();
        String k = "ohm.guia.armas." + arm.guide(), key = OhmClient.TECHNIQUE.getTranslatedKeyMessage().getString();
        g.drawString(font, Serif.of(Component.translatable(path.key()), Serif.TITLE), tx, y + 2, INK, false);
        y = para(g, Component.translatable(path.key() + ".verbo"), tx, y + 18, tw, GOLD);
        y = para(g, Component.translatable(path.key() + ".desc"), tx, y + 2, tw, INK) + 5;
        y = part(g, Component.translatable("ohm.caminho.golpes"), Subtitles.keyed(k + ".golpes"), y);
        y = part(g, Component.literal(key + " \u00B7 ").append(Component.translatable(arm.art().key())), Subtitles.keyed(k + ".tecnica"), y - 5);
        y = para(g, cost(arm), tx, y - 5, tw, MUTED) + 5;
        y = part(g, Component.translatable("ohm.guia.armas.apoio"), Subtitles.keyed(k + ".apoio"), y);
        g.drawString(font, Component.translatable("ohm.guia.armas.limite"), tx, y, CORAL, false);
        y = para(g, Subtitles.keyed(k + ".limite"), tx, y + 11, tw, INK) + 6;
        boolean own = path.own(minecraft.player.getInventory()) >= 0;
        return para(g, Component.translatable(own ? "ohm.caminho.sua" : "ohm.caminho.emprestada"), tx, y, tw, DIM) + 4;
    }

    private static Component cost(Arms.Profile arm) {
        if (arm.art().energy() > 0) return Component.translatable("ohm.guia.armas.custo.magia", arm.art().energy());
        return arm.charges() ? Component.translatable("ohm.guia.armas.custo.carga") : Component.translatable("ohm.guia.armas.custo.vigor", (int) arm.costs().art());
    }

    private int part(GuiGraphics g, Component head, Component text, int y) {
        g.drawString(font, head, tx, y, GOLD, false);
        return para(g, text, tx, y + 11, tw, INK) + 5;
    }
}
