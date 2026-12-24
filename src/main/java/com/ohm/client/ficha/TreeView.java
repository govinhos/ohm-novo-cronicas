package com.ohm.client.ficha;

import com.mojang.blaze3d.systems.RenderSystem;
import com.ohm.OhmMod;
import com.ohm.client.ClientGuild;
import com.ohm.client.hud.Subtitles;
import com.ohm.client.ui.Plate;
import com.ohm.client.ui.Serif;
import com.ohm.progress.Mastery;
import com.ohm.progress.Node;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;

/**
 * Árvore de técnicas dentro da ficha (0.9.0; refeita na 0.10.4, doc 026). No alto a arma, os pontos e o gesto; à esquerda a árvore;
 * à direita uma ficha só, com o golpe desenhado ({@link Diagram}), duas medidas e o comando. Forma diz o estado junto com a cor:
 * moldura cheia é sua, contorno aberto está disponível, cadeado falta requisito ou ponto. Em tela estreita, árvore e ficha se alternam.
 *
 * <p>Uma família nova aparece sozinha: a aba vem de {@link Node.Tree}, a posição de {@code col}/{@code row}.</p>
 */
public final class TreeView {
    private static final int GOLD = 0xFFD9B25F, INK = 0xFFF2E8D5, MUTED = 0xFFB4B8BE, DIM = 0xFF7C828C, JADE = 0xFF6FD39A, CORAL = 0xFFF08A78, RULE = 0x60707C90;
    /** Aba depois das árvores: Elar, ainda fechada pela história. */
    private static final int ELAR = Node.Tree.values().length;
    private static int tab, fam;
    /** Ordem das setas: as famílias, o viajante e Elar. */
    private static final int[] ORDER = java.util.stream.IntStream.concat(java.util.stream.IntStream.range(0, ELAR).filter(i -> family(i)),
            java.util.stream.IntStream.of(Node.Tree.VIAJANTE.ordinal(), ELAR)).toArray();
    private static com.ohm.progress.Family held;
    private static final Node[] focusOf = new Node[ELAR];

    private int x, y, w, h, dw, scroll, over;
    private boolean confirm;
    /** Dois ramos lado a lado; e, em tela estreita, a ficha no lugar da árvore. */
    private static boolean compare;
    private boolean narrow, card;
    private Plate learn, trial, respec, versus, flip, clear, copy;
    private final Plate[] save = new Plate[Mastery.SETS], use = new Plate[Mastery.SETS];

    public static String roman(int g) { return new String[] {"0", "I", "II", "III", "IV", "V"}[Mth.clamp(g, 0, 5)]; }

    /** Bancada da Arena: pontos à vontade, um clique liga ou desliga, nada é gravado na campanha. */
    private static boolean lab() { return ClientGuild.mastery().unlimited(); }

    /** Abre na árvore do viajante ou na da arma em mãos. */
    static void show(boolean traveller) { held = null; wantTraveller = traveller; }
    private static boolean wantTraveller;
    /** Nó sob o cursor. */
    private static Node hot;

    private static boolean family(int t) { return t < Node.Tree.values().length && Node.Tree.values()[t].family != null; }

    private static Node.Tree tree() { return Node.Tree.values()[tab]; }

    private static Node focus() { // o foco de cada árvore sobrevive a fechar a ficha
        if (tab == ELAR) return null;
        if (focusOf[tab] == null) focusOf[tab] = tree().nodes().get(0);
        return focusOf[tab];
    }

    /** Cria os botões na área dada (coordenadas de tela). */
    void init(Consumer<Plate> add, int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        narrow = w < 250;
        dw = narrow ? w : Mth.clamp(w * 2 / 5, 96, 170);
        var arm = com.ohm.combat.Arms.of(Minecraft.getInstance().player.getMainHandItem());
        if (arm != null && arm.family() != held && Node.Tree.of(arm.family()) != null) { // trocou de arma: a árvore dela abre primeiro
            held = arm.family();
            pick(Node.Tree.of(held).ordinal());
        }
        if (wantTraveller) { wantTraveller = false; pick(Node.Tree.VIAJANTE.ordinal()); }
        int by = y + h - 16, bx = cardX(), room = x + w - bx - (narrow ? 20 : 0), bw = (room - 8) / 3;
        add.accept(versus = new Plate(bx, by, bw, 16, Component.translatable("ohm.arvore.comparar"), () -> { compare = !compare; confirm = false; scroll = 0; }));
        add.accept(flip = new Plate(x + w - 16, by, 16, 16, Component.literal("\u21C4"), () -> card = !card));
        flip.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("ohm.arvore.alternar")));
        add.accept(learn = new Plate(bx + 2 * (bw + 4), by, bw, 16, Component.empty(), this::learn));
        add.accept(trial = new Plate(bx + bw + 4, by, bw, 16, Component.translatable("ohm.arvore.experimentar"), () -> {
            if (focus() == null) return;
            if (lab()) { minecraft().setScreen(new com.ohm.client.yard.YardScreen()); return; } // na bancada o nó já vale: volta à Arena
            ClientGuild.ask("experimentar", focus().ordinal());
            Minecraft.getInstance().setScreen(null);
        }));
        // Sob o desenho: dois conjuntos guardados (usar / guardar) e refazer.
        int cw = (dw - 8 - (narrow ? 20 : 0)) / 5;
        for (int i = 0; i < Mastery.SETS; i++) {
            int n = i, cx = x + i * 2 * (cw + 2);
            add.accept(use[i] = new Plate(cx, by, cw, 16, Component.literal(String.valueOf(i + 1)), () -> ClientGuild.ask("conjunto_usar", n)));
            add.accept(save[i] = new Plate(cx + cw + 2, by, cw, 16, Component.literal("+" + (i + 1)), () -> ClientGuild.ask("conjunto_salvar", n)));
            use[i].setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("ohm.arvore.conjunto.usar", i + 1)));
            save[i].setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("ohm.arvore.conjunto.salvar", i + 1)));
        }
        add.accept(respec = new Plate(x + 4 * (cw + 2), by, cw, 16, Component.literal("\u21BA"), () -> { if (tab < ELAR) ClientGuild.ask("refazer", tab); }));
        // Bancada: limpar tudo e trazer a árvore da campanha, no alto da ficha de detalhes.
        int hw = Math.min(92, (cardW() - 4) / 2);
        add.accept(clear = new Plate(x + w - 2 * hw - 4, y + 15, hw, 14, Component.translatable("ohm.lab.limpar"), () -> ClientGuild.ask("bancada", com.ohm.yard.Lab.CLEAR_ALL)));
        add.accept(copy = new Plate(x + w - hw, y + 15, hw, 14, Component.translatable("ohm.lab.copiar"), () -> ClientGuild.ask("bancada", com.ohm.yard.Lab.CAMPAIGN)));
        respec.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("ohm.arvore.refazer")));
    }

    void visible(boolean on) {
        if (learn == null) return;
        boolean t = on && tab < ELAR, side = t && (!narrow || card), tree = t && (!narrow || !card);
        flip.visible = t && narrow;
        versus.visible = side && pair() != null;
        versus.chosen(compare);
        Mastery m = ClientGuild.mastery();
        Node n = t ? focus() : null;
        learn.visible = side && n != null && (!m.has(n) || lab() && !n.free());
        clear.visible = copy.visible = t && lab();
        trial.visible = side && n != null && n.tree.family != null && (ClientGuild.q2() >= 2 || ClientGuild.inYard() && ClientGuild.guild().getBoolean("criador"));
        respec.visible = tree;
        respec.active = t && m.spent(tree()) > 0;
        for (int i = 0; i < Mastery.SETS; i++) {
            save[i].visible = use[i].visible = tree;
            use[i].active = m.set(i).getBoolean("ok");
        }
        if (n != null && learn.visible) {
            learn.active = lab() || m.canLearn(n);
            learn.setMessage(Component.translatable(lab() ? m.has(n) ? "ohm.lab.tirar" : m.swaps(n) ? "ohm.arvore.trocar" : "ohm.lab.por" : confirm && learn.active ? "ohm.arvore.confirmar" : m.swaps(n) ? "ohm.arvore.trocar" : "ohm.arvore.aprender"));
        }
    }

    private int cardX() { return narrow ? x : x + dw + 10; }
    private int cardW() { return x + w - cardX() - (narrow ? 2 : 4); }

    /** Os dois lados que se comparam: a bifurcação ou, na espada e na lança, os vizinhos da mesma linha do foco. */
    private static Node[] pair() {
        Node f = focus();
        if (f == null || f.tree.family == null) return null;
        int row = f.col == 1 ? 1 : f.row;
        Node a = null, b = null;
        for (Node n : f.tree.nodes()) if (n.row == row) { if (n.col == 0) a = n; else if (n.col == 2) b = n; }
        return a == null || b == null ? null : new Node[] {a, b};
    }

    /** Dois toques: o primeiro mostra o que muda, o segundo gasta o ponto. */
    private void learn() {
        Node n = focus();
        if (n != null && lab()) { ClientGuild.ask("aprender", n.ordinal()); return; }
        if (n == null || !ClientGuild.mastery().canLearn(n)) return;
        if (!confirm) { confirm = true; compare = false; scroll = 0; return; }
        confirm = false;
        ClientGuild.ask("aprender", n.ordinal());
    }

    // ------------------------------------------------------------------ desenho
    /** Três abas: a família (com setas para passar às outras), o viajante e Elar. */
    private int[] tabs() { int s = Math.min(76, w / 4), f = Math.min(140, w - 2 * s); return new int[] {x, x + f, x + f + s, x + f + 2 * s}; }
    private static int target(int cell) { return cell == 0 ? fam : cell == 1 ? Node.Tree.VIAJANTE.ordinal() : ELAR; }

    private int[] at(Node n) {
        int rows = n.tree.family == null || n.tree.forks ? 3 : 4, area = h - 16 - 44 - 20;
        return new int[] {x + dw * (n.col * 2 + 1) / 6, y + 44 + area * n.row / (rows - 1) + (rows == 3 ? 6 : 4)};
    }

    void render(GuiGraphics g, Font font, int mx, int my) {
        Mastery m = ClientGuild.mastery();
        int[] tx = tabs();
        for (int k = 0; k < 3; k++) {
            int i = target(k), tw = tx[k + 1] - tx[k];
            boolean sel = i == tab, open = i < ELAR;
            Component c = Component.translatable(open ? "ohm.arvore.aba." + Node.Tree.values()[i].name().toLowerCase(java.util.Locale.ROOT) : "ohm.arvore.aba.elar");
            if (k == 0) c = Component.literal("\u25C2 ").append(c).append(" \u25B8");
            float s = Math.min(1, (tw - 8f) / font.width(c));
            g.pose().pushPose();
            g.pose().translate(tx[k] + 2, y + 2, 0);
            g.pose().scale(s, s, 1);
            g.drawString(font, c, 0, 0, sel ? INK : open ? MUTED : DIM, false);
            g.pose().popPose();
            if (sel) g.fill(tx[k] + 2, y + 12, tx[k + 1] - 6, y + 13, GOLD);
        }
        if (tab == ELAR) {
            para(g, font, Component.translatable("ohm.arvore.elar"), x + 4, y + 30, Math.min(w - 8, 300), MUTED);
            return;
        }
        Node.Tree tr = tree();
        Component pts = lab() ? Component.translatable("ohm.lab.ilimitados") : Component.translatable(m.points(tr) == 1 ? "ohm.arvore.ponto" : "ohm.arvore.pontos", m.points(tr));
        top(g, font, tr, pts, m.points(tr) > 0);
        if (!narrow) g.fill(x + dw + 3, y + 34, x + dw + 4, y + h, RULE);
        if (!narrow || !card) {
            hot = null;
            for (Node n : tr.nodes()) { int[] p = at(n); if (Math.abs(mx - p[0]) + Math.abs(my - p[1]) <= 14) hot = n; }
            // o caminho de quem joga é contínuo; o outro lado da bifurcação e o que ainda falta, tracejado
            for (Node n : tr.nodes()) for (Node r : n.requires) {
                boolean mine = m.has(r) && m.has(n), other = tr.forks && (n.row == 1 && m.swaps(n) || r.row == 1 && !m.has(r) && m.has(r.rival()));
                link(g, at(r), at(n), mine ? GOLD : other ? DIM : m.has(r) ? MUTED : 0xFF3A4252, !mine);
            }
            for (Node n : tr.nodes()) node(g, font, n, at(n), m);
        }
        if (narrow && !card) return;
        if (compare && pair() != null) versus(g, font, pair(), m);
        else detail(g, font, focus(), m);
    }

    /** Arma da família, pontos livres e o gesto do G, com a tecla em uso. */
    private void top(GuiGraphics g, Font font, Node.Tree tr, Component pts, boolean any) {
        int at = x + 2;
        var mc = Minecraft.getInstance();
        var arm = com.ohm.combat.Arms.of(mc.player.getMainHandItem());
        if (tr.family != null) {
            if (arm == null || arm.family() != tr.family) arm = com.ohm.combat.Arms.PLAYABLE.stream().filter(a -> a.family() == tr.family).findFirst().orElse(null);
            if (arm != null) { g.renderItem(new net.minecraft.world.item.ItemStack(arm.item().get()), at, y + 15); at += 20; }
        }
        g.drawString(font, pts, at, y + 19, any ? GOLD : DIM, false);
        at += font.width(pts) + 10;
        if (tr.family == null || arm == null || lab()) return;
        Component c = Component.literal(com.ohm.client.OhmClient.TECHNIQUE.getTranslatedKeyMessage().getString() + " \u00B7 ").append(Component.translatable(arm.art().key()));
        if (at + font.width(c) <= x + w) g.drawString(font, c, x + w - font.width(c) - 2, y + 19, MUTED, false);
    }

    private static Minecraft minecraft() { return Minecraft.getInstance(); }

    /** Ligação em linha quebrada: desce, cruza, desce. */
    private static void link(GuiGraphics g, int[] a, int[] b, int c, boolean dashed) {
        int my = (a[1] + b[1]) / 2;
        run(g, a[0], a[1], a[0], my, c, dashed);
        run(g, Math.min(a[0], b[0]), my, Math.max(a[0], b[0]), my, c, dashed);
        run(g, b[0], my, b[0], b[1], c, dashed);
    }

    private static void run(GuiGraphics g, int x0, int y0, int x1, int y1, int c, boolean dashed) {
        if (!dashed) { g.fill(x0, y0, x1 + 1, y1 + 1, c); return; }
        for (int i = x0; x1 > x0 && i <= x1; i += 5) g.fill(i, y0, Math.min(x1 + 1, i + 3), y0 + 1, c);
        for (int i = y0; y1 > y0 && i <= y1; i += 5) g.fill(x0, i, x0 + 1, Math.min(y1 + 1, i + 3), c);
    }

    /** Os dois ramos na mesma escala, um sobre o outro: nome, desenho e medidas. O que vale agora leva o losango. */
    private void versus(GuiGraphics g, Font font, Node[] two, Mastery m) {
        int dx = cardX(), wd = cardW(), top = y + 36, each = (y + h - 20 - top) / 2;
        for (int i = 0; i < 2; i++) {
            Node n = two[i];
            int yy = top + i * each;
            boolean has = m.has(n);
            g.drawString(font, Component.literal(has ? "\u25C6 " : "\u25C7 ").append(Component.translatable("ohm.no." + n.key)), dx, yy, has ? GOLD : n == focus() ? INK : MUTED, false);
            Diagram.draw(g, n, dx, yy + 11, wd, Math.max(20, each - 26));
            Diagram.measures(g, font, n, dx, yy + each - 12, wd);
        }
    }

    private static void node(GuiGraphics g, Font font, Node n, int[] p, Mastery m) {
        boolean has = m.has(n), can = lab() || m.canLearn(n), sel = n == focus();
        int r = 11;
        if (sel) Serif.diamond(g, p[0], p[1], r + 4, 0xFFF2E8D5);
        else if (lab() && leaves(n, m)) Serif.diamond(g, p[0], p[1], r + 4, CORAL); // sai se o nó sob o cursor (ou em foco) entrar
        Serif.diamond(g, p[0], p[1], r + 2, 0xFF11161E);
        if (has) { // moldura completa, em dois fios, e fundo gravado
            Serif.diamond(g, p[0], p[1], r + 2, GOLD);
            Serif.diamond(g, p[0], p[1], r, 0xFF11161E);
            Serif.diamond(g, p[0], p[1], r - 1, 0xFF3A2F16);
        } else { // só o contorno; com as pontas abertas, se dá para aprender
            int c = can ? JADE : 0xFF3A4252;
            for (int d = can ? 3 : 0; d <= r + 1 - (can ? 3 : 0); d++) for (int s = 0; s < 4; s++) {
                int ax = (s & 1) == 0 ? d : -d, ay = (s & 2) == 0 ? r + 1 - d : d - r - 1;
                g.fill(p[0] + ax, p[1] + ay, p[0] + ax + 1, p[1] + ay + 1, c);
            }
        }
        RenderSystem.enableBlend();
        float k = has ? 1 : can ? 0.85f : 0.4f;
        g.setColor(k, k * (has ? 0.88f : 1), k * (has ? 0.6f : 1), 1);
        g.blit(OhmMod.id("textures/gui/no/" + n.key.replace('.', '_') + ".png"), p[0] - 7, p[1] - 7, 14, 14, 0f, 0f, 64, 64, 64, 64);
        g.setColor(1, 1, 1, 1);
        if (can && !has) g.drawString(font, m.swaps(n) ? "\u21C4" : lab() ? "+" : String.valueOf(n.cost()), p[0] + 10, p[1] + 5, JADE, true);
        else if (!has) lock(g, p[0] + 10, p[1] + 4);
    }

    /** Este nó cai se o que está em foco for ligado (ramo que não convive com ele e o que dependia dele). */
    private static boolean leaves(Node n, Mastery m) {
        Node f = hot != null ? hot : focus();
        return f != null && !n.free() && m.has(n) && !m.has(f) && f.tree == n.tree && (m.with(f) & n.bit()) == 0;
    }

    private static void lock(GuiGraphics g, int x, int y) {
        g.renderOutline(x + 1, y, 5, 5, MUTED);
        g.fill(x, y + 3, x + 7, y + 8, MUTED);
        g.fill(x + 3, y + 5, x + 4, y + 7, 0xFF11161E);
    }

    private void detail(GuiGraphics g, Font font, Node n, Mastery m) {
        int dx = cardX(), wd = cardW(), top = y + 34, bottom = y + h - 20, yy = top - scroll;
        g.enableScissor(dx - 2, top, x + w, bottom);
        String k = "ohm.no." + n.key;
        yy = para(g, font, Serif.of(Component.translatable(k), Serif.TITLE), dx, yy, wd, INK) + 5;
        boolean has = m.has(n), can = m.canLearn(n), ready = m.ready(n);
        if (lab() && !has) can = true;
        Component st = has ? Component.translatable(n.free() ? "ohm.arvore.base" : "ohm.arvore.ativa")
                : m.swaps(n) ? Component.translatable("ohm.arvore.rival", Component.translatable("ohm.no." + n.rival().key))
                : lab() ? Component.translatable(ready ? "ohm.lab.um_clique" : "ohm.lab.com_requisitos")
                : can ? Component.translatable("ohm.arvore.livre", n.cost())
                : !ready ? Component.translatable("ohm.arvore.falta", needs(n, m)) : Component.translatable("ohm.arvore.sem_ponto", n.cost());
        yy = para(g, font, st, dx, yy, wd, has ? GOLD : can ? JADE : DIM) + 4;
        if (confirm && can) { // confirmação: só a mudança, grande
            yy = head(g, font, "ohm.arvore.antes", dx, yy, wd);
            yy = para(g, font, Subtitles.keyed(k + ".antes"), dx, yy, wd, MUTED) + 4;
            yy = head(g, font, "ohm.arvore.depois", dx, yy, wd);
            yy = para(g, font, Subtitles.keyed(k + ".depois"), dx, yy, wd, JADE) + 4;
            if (m.swaps(n)) yy = para(g, font, Component.translatable("ohm.arvore.sai", Component.translatable("ohm.no." + n.rival().key), Component.translatable("ohm.no." + n.rival().key + ".depois")), dx, yy, wd, CORAL) + 4;
            yy = para(g, font, Component.translatable("ohm.arvore.sobra", m.points(n.tree) - (m.swaps(n) ? 0 : n.cost())), dx, yy, wd, DIM);
        } else {
            if (Diagram.has(n)) {
                int dh = Mth.clamp((bottom - top) * 2 / 5, 40, 76);
                Diagram.draw(g, n, dx, yy, wd, dh);
                yy = Diagram.measures(g, font, n, dx, yy + dh + 4, wd) + 2;
            }
            yy = para(g, font, Subtitles.keyed(k + (n.free() ? ".faz" : ".depois")), dx, yy, wd, INK) + 4;
            yy = para(g, font, Subtitles.keyed(k + ".como"), dx, yy, wd, MUTED) + 4;
        }
        g.disableScissor();
        over = Math.max(0, yy + scroll - bottom);
        scroll = Mth.clamp(scroll, 0, over);
        if (over > 0) {
            int area = bottom - top, bh = Math.max(8, area * area / (area + over)), by = top + (area - bh) * scroll / over;
            g.fill(x + w - 1, by, x + w + 1, by + bh, 0xA0B4B8BE);
        }
    }

    private static Component needs(Node n, Mastery m) {
        net.minecraft.network.chat.MutableComponent c = Component.empty();
        boolean first = true;
        for (Node r : n.requires) {
            if (m.has(r)) continue;
            if (!first) c.append(n.any() ? Component.translatable("ohm.arvore.ou") : Component.literal(", "));
            c.append(Component.translatable("ohm.no." + r.key));
            first = false;
        }
        return c;
    }

    private static int head(GuiGraphics g, Font font, String key, int x, int y, int w) {
        g.drawString(font, Component.translatable(key), x, y, GOLD, false);
        return y + 10;
    }

    private static int para(GuiGraphics g, Font font, Component c, int x, int y, int w, int color) {
        for (FormattedCharSequence s : font.split(c, w)) { g.drawString(font, s, x, y, color, false); y += 9; }
        return y;
    }

    // ------------------------------------------------------------------ entrada
    private void pick(int t) {
        tab = t;
        if (family(t)) fam = t;
        confirm = false;
        scroll = 0;
    }

    private void step(int d) {
        int i = 0;
        while (ORDER[i] != tab) i++;
        pick(ORDER[Math.floorMod(i + d, ORDER.length)]);
    }

    private void focus(Node n) {
        if (n == null) return;
        if (narrow) card = true; // em tela estreita, escolher o nó abre a ficha dele
        if (n == focusOf[tab]) return;
        focusOf[tab] = n;
        confirm = false;
        scroll = 0;
    }

    boolean click(double mx, double my) {
        int[] tx = tabs();
        if (my >= y && my < y + 14 && mx >= x && mx < tx[3]) {
            int cell = mx < tx[1] ? 0 : mx < tx[2] ? 1 : 2;
            if (cell > 0 || !family(tab)) { pick(target(cell)); return true; }
            int n = ORDER.length - 2, i = 0; // na aba da família, cada metade passa para a vizinha
            while (ORDER[i] != tab) i++;
            pick(ORDER[Math.floorMod(i + (mx < (tx[0] + tx[1]) / 2.0 ? -1 : 1), n)]);
            return true;
        }
        if (tab == ELAR) return false;
        if (narrow && card) return false;
        for (Node n : tree().nodes()) {
            int[] p = at(n);
            if (Math.abs(mx - p[0]) + Math.abs(my - p[1]) <= 14) {
                boolean again = n == focus();
                focus(n);
                if (lab() && !n.free() && (again || !narrow)) ClientGuild.ask("aprender", n.ordinal()); // um clique liga ou desliga
                return true;
            }
        }
        return false;
    }

    boolean scroll(double mx, double my, double dy) {
        if (compare || narrow && !card || mx < cardX() - 10 || mx > x + w || my < y || my > y + h) return false;
        scroll = Mth.clamp(scroll - (int) Math.round(dy * 12), 0, over);
        return true;
    }

    /** Setas: o vizinho mais próximo naquela direção. Tab continua trocando a aba da ficha. */
    boolean key(int key) {
        int dx = key == GLFW.GLFW_KEY_LEFT ? -1 : key == GLFW.GLFW_KEY_RIGHT ? 1 : 0, dy = key == GLFW.GLFW_KEY_UP ? -1 : key == GLFW.GLFW_KEY_DOWN ? 1 : 0;
        if (dx == 0 && dy == 0) return false;
        if (tab == ELAR) { if (dx != 0) step(dx); return true; }
        int[] at = at(focus());
        Node best = null;
        double bestD = 1e9;
        for (Node n : tree().nodes()) {
            int[] p = at(n);
            int ax = p[0] - at[0], ay = p[1] - at[1];
            if (ax * dx + ay * dy <= 2) continue;
            double d = Math.abs(ax) * (dx != 0 ? 1 : 2.2) + Math.abs(ay) * (dy != 0 ? 1 : 2.2);
            if (d < bestD) { bestD = d; best = n; }
        }
        if (best != null) focus(best);
        else if (dx != 0) step(dx); // na borda, passa para a árvore ao lado
        return true;
    }
}
