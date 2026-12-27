package com.ohm.client.hud;

import com.ohm.campaign.Guide;
import com.ohm.client.ClientGuild;
import com.ohm.client.Controls;
import com.ohm.client.ui.Figure;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Plate;
import com.ohm.client.ui.Serif;
import com.ohm.combat.Arms;
import com.ohm.creature.Bestiary;
import com.ohm.creature.Blow;
import com.ohm.creature.Creatures;
import com.ohm.creature.Species;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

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
        plate(left + w - 124, top + 7, 114, 15, "ohm.atlas.abrir", () -> minecraft.setScreen(new com.ohm.client.yard.AtlasScreen(this))).setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("ohm.atlas.abrir.desc")));
        int lw = Math.min(118, w / 3), row = Math.min(17, (h - 40) / pages.size()), y = top + 32;
        for (Guide.Page p : pages) {
            plate(left + 8, y, lw, row - 1, "ohm.guia." + p.id(), () -> open(p)).left().chosen(p == page);
            y += row;
        }
        tx = left + lw + 20;
        tw = left + w - 14 - tx;
        racks.clear();
        if (page == Guide.Page.CRIATURAS) beasts();
        if (page == Guide.Page.ARMAS) rack();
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
        int a = top + (page == Guide.Page.CRIATURAS ? 51 + shelf : page == Guide.Page.ARMAS ? 56 : 33), b = top + h - 30, y = a - scroll;
        g.enableScissor(tx - 2, a, left + w, b);
        if (page != Guide.Page.CRIATURAS && page != Guide.Page.ARMAS) {
            g.drawString(font, Serif.of(Component.translatable("ohm.guia." + page.id()), Serif.TITLE), tx, y, INK, false);
            y += 18;
        }
        if (page == Guide.Page.CRIATURAS) y = creatures(g, y);
        else if (page == Guide.Page.ARMAS) y = arm(g, y);
        else for (String part : new String[] {"faz", "usar", "falha", "praticar"}) y = section(g, part, y);
        g.disableScissor();
        limit(y, a, b);
        bar(g, left + w - 6);
    }

    // ------------------------------------------------------------------ armas (0.10.0)
    private record Rack(int x, int y, ItemStack stack) {}
    private static final List<Arms.Profile> SHOWN = Arms.PLAYABLE.stream().filter(a -> !a.training() && net.minecraft.client.resources.language.I18n.exists("ohm.guia.armas." + a.guide() + ".golpes")).toList();
    private static Arms.Profile arm = Arms.DENTES;
    private final List<Rack> racks = new ArrayList<>();

    /** Abre direto na arma dada; fechar volta para {@code back}. */
    public static GuideScreen weapon(Screen back, Arms.Profile a) {
        page = Guide.Page.ARMAS;
        if (a != null) for (Arms.Profile p : SHOWN) if (p.guide().equals(a.guide())) arm = p; // a de treino abre a página da original
        return new GuideScreen(back);
    }

    private void rack() {
        int step = Math.min(24, tw / SHOWN.size()), x = tx;
        for (Arms.Profile a : SHOWN) {
            Plate p = plate(x, top + 32, step - 2, 20, "", () -> { arm = a; scroll = 0; rebuildWidgets(); }).chosen(a == arm);
            p.setMessage(Component.empty());
            racks.add(new Rack(x + (step - 2 - 16) / 2, top + 34, new ItemStack(a.item().get())));
            x += step;
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        for (Rack r : racks) g.renderItem(r.stack, r.x, r.y);
        for (Rack r : racks) if (mx >= r.x && mx < r.x + 16 && my >= r.y && my < r.y + 16) g.renderTooltip(font, r.stack.getHoverName(), mx, my);
    }

    /**
     * "Ver golpes" (0.10.3): a página inteira de uma arma, a mesma no Guia, no Arsenal, na ficha e na escolha de caminho.
     * Combo, G, G segurado, F, ponto fraco e maestria, com as teclas em uso. Custos e esperas vêm do perfil da arma.
     */
    private int arm(GuiGraphics g, int y) {
        String k = "ohm.guia.armas." + arm.id(), key = com.ohm.client.OhmClient.TECHNIQUE.getTranslatedKeyMessage().getString();
        boolean magic = arm.art().energy() > 0;
        g.drawString(font, Serif.of(new ItemStack(arm.item().get()).getHoverName(), Serif.TITLE), tx, y, INK, false);
        y = move(g, key(minecraft.options.keyAttack, "ohm.caminho.golpes"), k + ".golpes", y + 17, GOLD);
        y = note(g, arm.art() == Arms.Art.FENDA ? Component.translatable("ohm.guia.armas.custo.arco", (int) com.ohm.combat.Bow.LOW, (int) com.ohm.combat.Bow.HIGH) : magic ? Component.translatable("ohm.guia.armas.custo.basico", com.ohm.combat.Spells.BASIC)
                : Component.translatable("ohm.guia.armas.custo.combo", String.join(" · ", java.util.stream.IntStream.range(0, 3).mapToObj(i -> String.valueOf(Math.round(com.ohm.combat.Vigor.cost(arm, i, false)))).toList())), y);
        y = move(g, Component.literal(key + " \u00B7 ").append(Component.translatable(arm.art().key())), k + ".tecnica", y, GOLD);
        y = para(g, arm.charges() ? Component.translatable("ohm.guia.armas.custo.carga") : magic ? Component.translatable("ohm.guia.armas.custo.magia", arm.art().energy())
                : Component.translatable("ohm.guia.armas.custo.vigor", (int) arm.costs().art()), tx, y, tw, MUTED);
        y = arm.costs().cool() > 0 ? note(g, Component.translatable("ohm.guia.armas.espera", seconds(arm.costs().cool())), y) : y + 6;
        if (arm.power() != null) {
            y = move(g, Component.translatable("ohm.arma.segurar", key, Component.translatable(arm.power())), k + ".poder", y, VIOLET);
            y = note(g, Component.translatable("ohm.guia.armas.custo.energia", com.ohm.combat.Energy.CHANNEL), y);
        }
        if (I18n.exists("ohm.arma.sequencia." + arm.id())) y = move(g, Component.translatable("ohm.guia.armas.sequencia"), "ohm.arma.sequencia." + arm.id(), y, GOLD) + 6; // 0.10.33: só no novo combate da Arena
        if (com.ohm.combat.Encore.times(arm) != null) { // 0.10.33: o segundo tempo do G
            String v = com.ohm.combat.Encore.key(arm);
            y = move(g, Component.translatable("ohm.guia.armas.virada", key, Component.translatable(v)), v + ".texto", y, GOLD);
            y = note(g, Component.translatable("ohm.guia.armas.virada.nota"), y);
        }
        y = move(g, key(com.ohm.client.QuickSwap.SUPPORT, "ohm.guia.armas.apoio"), k + ".apoio", y, GOLD);
        y = note(g, magic ? Component.translatable("ohm.guia.armas.custo.apoio.energia", com.ohm.combat.Spells.AID)
                : Component.translatable("ohm.guia.armas.custo.vigor", (int) arm.costs().aid()), y);
        if (I18n.exists(k + ".limite")) y = move(g, Component.translatable("ohm.guia.armas.limite"), k + ".limite", y, CORAL) + 6;
        y = mastery(g, y);
        y = para(g, Subtitles.keyed("ohm.guia.armas.troca"), tx, y, tw, MUTED) + 6;
        return para(g, Subtitles.keyed("ohm.guia.armas.praticar"), tx, y, tw, DIM) + 4;
    }

    /** Nós da família desta arma: o que cada um muda, aceso se já é seu. */
    private int mastery(GuiGraphics g, int y) {
        var tree = com.ohm.progress.Node.Tree.of(arm.family());
        if (tree == null) return y;
        var m = ClientGuild.mastery();
        // Ramo que vale agora: o que se experimenta na Arena passa à frente do aprendido.
        var trying = ClientGuild.inYard() && ClientGuild.yard().contains("no") ? com.ohm.progress.Node.byId(ClientGuild.yard().getInt("no")) : null;
        com.ohm.progress.Node now = null;
        if (tree.forks) for (var n : tree.nodes()) if (n.row == 1 && (trying != null && trying.tree == tree && trying.row < 2 ? n == trying : m.has(n))) now = n;
        if (now != null) y = para(g, Component.translatable("ohm.guia.armas.ramo", Component.translatable("ohm.no." + now.key), Subtitles.keyed("ohm.no." + now.key + ".depois")), tx, y, tw, GOLD) + 4;
        if (com.ohm.client.AethrKeys.on()) {
            var p = com.ohm.client.AethrKeys.power();
            for (int i = 0; i < com.ohm.progress.Elar.SLOTS; i++) { // o que cada habilidade escolhida faz com esta arma
                int k = com.ohm.client.AethrKeys.slot(i);
                if (k < 0) continue;
                y = para(g, com.ohm.client.AethrKeys.label(i).copy().append(" \u00B7 ").append(com.ohm.client.ui.PowerMark.skill(p, k)), tx, y, tw, VIOLET);
                y = para(g, com.ohm.client.yard.PowerSketch.gesture(p, k, arm), tx, y, tw, INK) + 2;
            }
            y += 2;
        }
        g.drawString(font, Component.translatable("ohm.guia.armas.maestria"), tx, y, JADE, false);
        y += 11;
        for (var n : tree.nodes()) {
            if (n.free()) continue;
            boolean has = m.has(n);
            Component line = Component.literal(has ? "\u2713 " : "\u00B7 ").append(Component.translatable("ohm.no." + n.key)).append(": ").append(Subtitles.keyed("ohm.no." + n.key + ".depois"));
            y = para(g, line, tx, y, tw, has ? INK : DIM) + 1;
        }
        return y + 6;
    }

    private static Component key(net.minecraft.client.KeyMapping k, String name) {
        return Component.literal(k.getTranslatedKeyMessage().getString() + " \u00B7 ").append(Component.translatable(name));
    }

    private int move(GuiGraphics g, Component head, String text, int y, int color) {
        y = para(g, head, tx, y, tw, color) + 1;
        return para(g, Subtitles.keyed(text), tx, y, tw, INK);
    }

    private int note(GuiGraphics g, Component c, int y) { return para(g, c, tx, y, tw, MUTED) + 6; }

    private static String seconds(int ticks) { return ticks % 20 == 0 ? String.valueOf(ticks / 20) : String.format(java.util.Locale.ROOT, "%.1f", ticks / 20f).replace('.', ','); }

    // ------------------------------------------------------------------ bestiário (0.9.2)
    private static String beast = Creatures.SILEX;
    private LivingEntity figure;
    /** Botões por linha no Bestiário e altura que as linhas a mais ocupam. */
    private static final int ROW = 4;
    private int shelf;

    /** Botão por espécie já observada; as outras não deixam nem espaço em branco. */
    private void beasts() {
        List<String> known = Bestiary.PAGES.stream().filter(p -> Bestiary.knows(ClientGuild.bestiary(), p)).toList();
        figure = null;
        shelf = 0;
        if (known.isEmpty()) return;
        if (!known.contains(beast)) beast = known.get(0);
        int per = known.size() > ROW ? ROW : known.size(), bw = Math.min(92, (tw - (per - 1) * 3) / per), i = 0;
        shelf = (known.size() - 1) / ROW * 17;
        for (String p : known) {
            int x = tx + i % ROW * (bw + 3), y = top + 32 + i++ / ROW * 17;
            plate(x, y, bw, 15, "ohm.bestiario." + p + ".curto", () -> { beast = p; scroll = 0; rebuildWidgets(); }).chosen(p.equals(beast));
        }
        figure = Figure.of(beast);
    }

    private int creatures(GuiGraphics g, int y) {
        CompoundTag book = ClientGuild.bestiary();
        if (!Bestiary.knows(book, beast)) return para(g, Component.translatable("ohm.bestiario.vazio"), tx, y, tw, INK);
        CompoundTag t = book.getCompound(beast);
        Species s = Creatures.of(beast);
        String k = "ohm.bestiario." + beast;
        int pw = Math.min(84, tw * 2 / 5), nw = tw - pw - 8, y0 = y;
        Figure.draw(g, figure, tx + nw + 8, y, pw - 4, 76, RULE);
        g.drawString(font, Component.translatable(k), tx, y, GOLD, false);
        y = para(g, Component.translatable(k + ".texto"), tx, y + 12, nw, INK) + 4;
        y = Math.max(y0 + 82, para(g, Component.translatable("ohm.bestiario.habitat", Component.translatable(k + ".habitat")), tx, y, nw, MUTED) + 4);

        y = head(g, "ohm.bestiario.golpes", y);
        int seen = t.getInt(Bestiary.BLOWS);
        boolean all = true;
        Species moves = beast.equals(Creatures.COPPER) ? Creatures.of(Creatures.COPPER_CHIEF) : s; // a mesma página guarda os golpes do chefe
        for (int i = 1; i <= moves.blows().size(); i++) {
            if ((seen & 1 << i) == 0) { all = false; continue; }
            Blow b = moves.blow(i);
            Component sign = Component.translatable("ohm.bestiario.sinal." + b.sign().id()).withColor(color(b.sign()));
            y = para(g, Component.empty().append(sign).append(" ").append(Component.translatable(k + "." + b.id())), tx, y, tw, INK) + 2;
        }
        if (!all) y = para(g, Component.translatable("ohm.bestiario.golpes.falta"), tx, y, tw, DIM);
        y = head(g, "ohm.bestiario.fraqueza", y + 4);
        y = para(g, Component.translatable(t.getInt(Bestiary.OPENED) != 0 ? k + ".fraqueza" : "ohm.bestiario.fraqueza.falta"), tx, y, tw, t.getInt(Bestiary.OPENED) != 0 ? INK : DIM);
        y = head(g, "ohm.bestiario.materiais", y + 4);
        int loot = t.getInt(Bestiary.LOOT);
        if (loot == 0) y = para(g, Component.translatable(s.rewards().isEmpty() ? "ohm.bestiario.materiais.treino" : "ohm.bestiario.materiais.falta"), tx, y, tw, DIM);
        for (int i = 0; i < s.rewards().size(); i++) {
            if ((loot & 1 << i) == 0) continue;
            ItemStack st = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(s.rewards().get(i).item())));
            g.renderItem(st, tx, y - 2);
            g.drawString(font, st.getHoverName(), tx + 20, y + 3, INK, false);
            y += 17;
        }
        if (beast.equals(Creatures.DEVOURER) && t.getInt(Bestiary.BEATEN) > 0) y = record(g, y + 4);
        y = head(g, "ohm.bestiario.encontros", y + 4);
        return para(g, Component.translatable("ohm.bestiario.contagem", t.getInt(Bestiary.MET), t.getInt(Bestiary.BEATEN), t.getInt(Bestiary.TRAINED)), tx, y, tw, INK) + 4;
    }

    /** O que Tess anotou do Núcleo fica com o viajante mesmo sem a peça; o texto diz se a original está com ele. */
    private int record(GuiGraphics g, int y) {
        y = head(g, "ohm.nucleo.registro", y);
        y = para(g, Component.translatable("ohm.nucleo.registro.texto"), tx, y, tw, INK) + 2;
        boolean here = minecraft.player != null && minecraft.player.getInventory().contains(new ItemStack(com.ohm.registry.OhmItems.NUCLEO_ECO.get()));
        return para(g, Component.translatable(here ? "ohm.nucleo.registro.peca" : "ohm.nucleo.registro.copia"), tx, y, tw, MUTED);
    }

    private int head(GuiGraphics g, String key, int y) {
        g.drawString(font, Component.translatable(key), tx, y, GOLD, false);
        return y + 12;
    }

    /** A cor repete o que a palavra já diz. */
    private static int color(Blow.Sign s) {
        return switch (s) { case BLUE -> 0xFF7FB4FF; case RED, SPOT -> 0xFFFF7A6B; case RING, FAN -> 0xFFF0B45A; case COMMON -> MUTED; };
    }
}
