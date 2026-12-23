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
 * Árvore de técnicas dentro da ficha (0.9.0). À esquerda o desenho (losango da família ou trilhas do viajante); à
 * direita o nó em foco: o que muda, como executar, custo, requisito, antes e depois. Forma e símbolo dizem o estado
 * junto com a cor: ◆ aprendida, ◇ disponível, × falta requisito ou ponto.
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
    private Plate learn, trial, respec;
    private final Plate[] save = new Plate[Mastery.SETS], use = new Plate[Mastery.SETS];

    public static String roman(int g) { return new String[] {"0", "I", "II", "III", "IV", "V"}[Mth.clamp(g, 0, 5)]; }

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
        dw = Mth.clamp(w * 2 / 5, 96, 170);
        var arm = com.ohm.combat.Arms.of(Minecraft.getInstance().player.getMainHandItem());
        if (arm != null && arm.family() != held && Node.Tree.of(arm.family()) != null) { // trocou de arma: a árvore dela abre primeiro
            held = arm.family();
            pick(Node.Tree.of(held).ordinal());
        }
        int by = y + h - 16, bw = (w - dw - 14) / 2;
        add.accept(learn = new Plate(x + dw + 10, by, bw, 16, Component.empty(), this::learn));
        add.accept(trial = new Plate(x + dw + 14 + bw, by, bw, 16, Component.translatable("ohm.arvore.experimentar"), () -> {
            if (focus() == null) return;
            ClientGuild.ask("experimentar", focus().ordinal());
            Minecraft.getInstance().setScreen(null);
        }));
        // Sob o desenho: dois conjuntos guardados (usar / guardar) e refazer.
        int cw = (dw - 8) / 5;
        for (int i = 0; i < Mastery.SETS; i++) {
            int n = i, cx = x + i * 2 * (cw + 2);
            add.accept(use[i] = new Plate(cx, by, cw, 16, Component.literal(String.valueOf(i + 1)), () -> ClientGuild.ask("conjunto_usar", n)));
            add.accept(save[i] = new Plate(cx + cw + 2, by, cw, 16, Component.literal("+" + (i + 1)), () -> ClientGuild.ask("conjunto_salvar", n)));
            use[i].setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("ohm.arvore.conjunto.usar", i + 1)));
            save[i].setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("ohm.arvore.conjunto.salvar", i + 1)));
        }
        add.accept(respec = new Plate(x + 4 * (cw + 2), by, cw, 16, Component.literal("\u21BA"), () -> { if (tab < ELAR) ClientGuild.ask("refazer", tab); }));
        respec.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("ohm.arvore.refazer")));
    }

    void visible(boolean on) {
        if (learn == null) return;
        boolean t = on && tab < ELAR;
        Mastery m = ClientGuild.mastery();
        Node n = t ? focus() : null;
        learn.visible = t && n != null && !m.has(n);
        trial.visible = t && n != null && n.tree.family != null && ClientGuild.q2() >= 2;
        respec.visible = t;
        respec.active = t && m.spent(tree()) > 0;
        for (int i = 0; i < Mastery.SETS; i++) {
            save[i].visible = use[i].visible = t;
            use[i].active = m.set(i).getBoolean("ok");
        }
        if (n != null && learn.visible) {
            learn.active = m.canLearn(n);
            learn.setMessage(Component.translatable(confirm && learn.active ? "ohm.arvore.confirmar" : m.swaps(n) ? "ohm.arvore.trocar" : "ohm.arvore.aprender"));
        }
    }

    /** Dois toques: o primeiro mostra o que muda, o segundo gasta o ponto. */
    private void learn() {
        Node n = focus();
        if (n == null || !ClientGuild.mastery().canLearn(n)) return;
        if (!confirm) { confirm = true; scroll = 0; return; }
        confirm = false;
        ClientGuild.ask("aprender", n.ordinal());
    }

    // ------------------------------------------------------------------ desenho
    /** Três abas: a família (com setas para passar às outras), o viajante e Elar. */
    private int[] tabs() { int s = Math.min(76, w / 4), f = Math.min(140, w - 2 * s); return new int[] {x, x + f, x + f + s, x + f + 2 * s}; }
    private static int target(int cell) { return cell == 0 ? fam : cell == 1 ? Node.Tree.VIAJANTE.ordinal() : ELAR; }

    private int[] at(Node n) {
        int rows = n.tree.family == null || n.tree.forks ? 3 : 4, area = h - 16 - 30 - 20;
        return new int[] {x + dw * (n.col * 2 + 1) / 6, y + 30 + area * n.row / (rows - 1) + (rows == 3 ? 6 : 4)};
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
        Component pts = Component.translatable(m.points(tr) == 1 ? "ohm.arvore.ponto" : "ohm.arvore.pontos", m.points(tr));
        g.drawString(font, pts, x + 2, y + 16, m.points(tr) > 0 ? GOLD : DIM, false);
        g.fill(x + dw + 3, y + 20, x + dw + 4, y + h, RULE);
        for (Node n : tr.nodes()) for (Node r : n.requires) link(g, at(r), at(n), m.has(r) && m.has(n) ? GOLD : m.has(r) ? MUTED : 0xFF3A4252);
        for (Node n : tr.nodes()) node(g, font, n, at(n), m);
        detail(g, font, focus(), m);
    }

    /** Ligação em linha quebrada: desce, cruza, desce. */
    private static void link(GuiGraphics g, int[] a, int[] b, int c) {
        int my = (a[1] + b[1]) / 2;
        g.fill(a[0], a[1], a[0] + 1, my + 1, c);
        g.fill(Math.min(a[0], b[0]), my, Math.max(a[0], b[0]) + 1, my + 1, c);
        g.fill(b[0], my, b[0] + 1, b[1], c);
    }

    private static void node(GuiGraphics g, Font font, Node n, int[] p, Mastery m) {
        boolean has = m.has(n), can = m.canLearn(n), sel = n == focus();
        int r = 11;
        if (sel) Serif.diamond(g, p[0], p[1], r + 3, 0xFFF2E8D5);
        Serif.diamond(g, p[0], p[1], r + 1, has ? GOLD : can ? JADE : 0xFF3A4252);
        Serif.diamond(g, p[0], p[1], r, has ? 0xFF3A2F16 : 0xFF11161E);
        RenderSystem.enableBlend();
        float k = has ? 1 : can ? 0.85f : 0.4f;
        g.setColor(k, k * (has ? 0.88f : 1), k * (has ? 0.6f : 1), 1);
        g.blit(OhmMod.id("textures/gui/no/" + n.key.replace('.', '_') + ".png"), p[0] - 7, p[1] - 7, 14, 14, 0f, 0f, 64, 64, 64, 64);
        g.setColor(1, 1, 1, 1);
        g.drawString(font, has ? "\u25C6" : can ? "\u25C7" : "\u00D7", p[0] + 9, p[1] + 5, has ? GOLD : can ? JADE : DIM, true);
    }

    private void detail(GuiGraphics g, Font font, Node n, Mastery m) {
        int dx = x + dw + 10, wd = w - dw - 14, top = y + 18, bottom = y + h - 20, yy = top - scroll;
        g.enableScissor(dx - 2, top, x + w, bottom);
        String k = "ohm.no." + n.key;
        yy = para(g, font, Serif.of(Component.translatable(k), Serif.TITLE), dx, yy, wd, INK) + 5;
        boolean has = m.has(n), can = m.canLearn(n), ready = m.ready(n);
        Component st = has ? Component.translatable(n.free() ? "ohm.arvore.base" : "ohm.arvore.ativa")
                : m.swaps(n) ? Component.translatable("ohm.arvore.rival", Component.translatable("ohm.no." + n.rival().key))
                : can ? Component.translatable("ohm.arvore.livre", n.cost())
                : !ready ? Component.translatable("ohm.arvore.falta", needs(n, m)) : Component.translatable("ohm.arvore.sem_ponto", n.cost());
        yy = para(g, font, st, dx, yy, wd, has ? GOLD : can ? JADE : DIM) + 4;
        if (confirm && can) { // confirmação: só a mudança, grande
            yy = head(g, font, "ohm.arvore.antes", dx, yy, wd);
            yy = para(g, font, Subtitles.keyed(k + ".antes"), dx, yy, wd, MUTED) + 4;
            yy = head(g, font, "ohm.arvore.depois", dx, yy, wd);
            yy = para(g, font, Subtitles.keyed(k + ".depois"), dx, yy, wd, JADE) + 4;
            yy = para(g, font, Component.translatable("ohm.arvore.sobra", m.points(n.tree) - (m.swaps(n) ? 0 : n.cost())), dx, yy, wd, DIM);
        } else {
            yy = para(g, font, Subtitles.keyed(k + ".faz"), dx, yy, wd, INK) + 4;
            yy = head(g, font, "ohm.arvore.como", dx, yy, wd);
            yy = para(g, font, Subtitles.keyed(k + ".como"), dx, yy, wd, MUTED) + 4;
            if (!n.free()) {
                yy = head(g, font, "ohm.arvore.muda", dx, yy, wd);
                yy = para(g, font, Component.empty().append(Subtitles.keyed(k + ".antes")).append(" \u2192 ").append(Subtitles.keyed(k + ".depois")), dx, yy, wd, MUTED) + 4;
            }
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
        if (n == null || n == focusOf[tab]) return;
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
        for (Node n : tree().nodes()) {
            int[] p = at(n);
            if (Math.abs(mx - p[0]) + Math.abs(my - p[1]) <= 14) { focus(n); return true; }
        }
        return false;
    }

    boolean scroll(double mx, double my, double dy) {
        if (mx < x + dw || mx > x + w || my < y || my > y + h) return false;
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
