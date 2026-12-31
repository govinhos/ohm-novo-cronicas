package com.ohm.client.yard;

import com.ohm.client.AethrKeys;
import com.ohm.client.ClientGuild;
import com.ohm.client.hud.Subtitles;
import com.ohm.client.render.Rehearsal;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Ink;
import com.ohm.client.ui.Plate;
import com.ohm.client.ui.PowerMark;
import com.ohm.combat.Arms;
import com.ohm.combat.Codex;
import com.ohm.combat.Powers;
import com.ohm.combat.Powers.Power;
import com.ohm.progress.Caminho;
import com.ohm.progress.Elar;
import com.ohm.yard.Lab;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

/**
 * A árvore dos Caminhos (0.10.43, foto do criador): a Manifestação no centro e três troncos a 120°, cada um da sua cor, com ramos de ícones
 * redondos e um emblema na ponta. À direita, a prévia animada, o que a habilidade faz e o único passo possível: abrir o trajeto ou pôr numa
 * tecla. O que veio de outros RPGs (0.10.44) está na orientação 063: ver antes de gastar, trajeto com preço, testar. O que está em cada
 * lugar vem de {@link Caminho}; esta tela não conhece habilidade nenhuma pelo nome.
 *
 * <p>0.10.54: as passivas são losangos, e as habilidades, círculos. A de base fica sobre o tronco; a do domínio, ao lado da suprema.</p>
 */
public final class TrailScreen extends Folio {
    private static final int[] TINTS = {0x8FB4E0, 0x86C49A, 0xE09A84};
    /** Direção dos troncos: em cima, embaixo à esquerda, embaixo à direita. */
    private static final double[] TURN = {-Math.PI / 2, Math.PI * 5 / 6, Math.PI / 6};
    /** Primeiro lugar das passivas de base e das do domínio. */
    private static final int BASE = Powers.TREE, HIGH = BASE + 3;
    private static int pick;
    private int tw, areaY, keysY, dx, dw;
    private float cx, cy, reach, node;
    private final float[] nx = new float[Caminho.PLACES], ny = new float[Caminho.PLACES];

    public TrailScreen(Screen back) { super(Component.translatable("ohm.caminho.titulo"), back, 540, 320); }
    /** Já com esta habilidade escolhida (−1: a última que se olhava). */
    static TrailScreen at(Screen back, Power p, int k) {
        int n = k < 0 ? -1 : Caminho.place(p, k);
        if (n >= 0) pick = n;
        return new TrailScreen(back);
    }

    /** A sala continua andando: a resposta do servidor precisa chegar. */
    @Override public boolean isPauseScreen() { return false; }

    /** A árvore à vista: a da Manifestação em uso ou, para quem usa o Avesso (sem árvore), a de Aethr. */
    private static Power power() { return on() ? AethrKeys.power() : Power.AETHR; }
    private static boolean on() { return AethrKeys.on() && Caminho.has(AethrKeys.power()); }
    private static int slot(int i) { return on() ? AethrKeys.slot(i) : -1; }
    public void refresh() { rebuildWidgets(); }
    private static void ask(String what, int arg) { ClientGuild.ask(what, arg); }

    // ------------------------------------------------------------------ situação de cada lugar
    private static boolean learned(int n) { int k = Caminho.skill(power(), n); return k >= 0 && on() && AethrKeys.learned(k); }
    private static boolean reached(int n) { return on() && Caminho.reached(power(), n, AethrKeys::learned); }
    private static java.util.List<Integer> route(int n) { return on() ? Caminho.route(power(), n, AethrKeys::learned) : java.util.List.of(); }
    private static boolean buy(int n) { return on() && Caminho.skill(power(), n) >= 0 && !learned(n) && reached(n) && Caminho.price(n) <= AethrKeys.points(); }

    // Prévia: a mesma do Atlas, com a arma da mão. Só neste computador.
    private Rehearsal play;
    private String staged = "";
    private int ph;

    private void stage(int k) {
        Codex.Entry e = k < 0 || Caminho.passive(k) ? null : Codex.at(Codex.index(power(), k));
        Arms.Profile held = Arms.of(minecraft.player.getMainHandItem()), a = e == null ? null : held != null && Arms.PLAYABLE.contains(held) ? held : Codex.show(e);
        String key = a == null ? "" : e.id() + '|' + a.id();
        if (!key.equals(staged)) { play = a == null ? null : Rehearsal.of(e, a, Math.max(0, Math.min(Rehearsal.start(e), Rehearsal.versions(e, a).size() - 1))); staged = key; }
        int room = keysY - areaY;
        ph = play == null || room < 130 ? 0 : Mth.clamp(room * 42 / 100, 50, 100);
    }

    @Override public void removed() { super.removed(); Rehearsal.forget(); }

    /** O instante em que cada lugar abriu, para o clarão. */
    private final long[] flash = new long[Caminho.PLACES];
    private final boolean[] had = new boolean[Caminho.PLACES];
    private Power seen;
    private void watch() {
        Power p = on() ? power() : null;
        for (int n = 0; n < Caminho.PLACES; n++) {
            boolean now = p != null && learned(n);
            if (now && !had[n] && seen == p) flash[n] = net.minecraft.Util.getMillis();
            had[n] = now;
        }
        if (seen != p) java.util.Arrays.fill(flash, 0);
        seen = p;
    }

    @Override
    protected void init() {
        super.init();
        watch();
        boolean in = ClientGuild.inLab();
        Power p = power();
        int bw = Math.min(64, (w - 150) / 4);
        for (Power q : Power.values()) if (Caminho.has(q)) plate(left + w - 8 - (4 - q.ordinal()) * (bw + 3), top + 7, bw, 15, "ohm.poder." + q.id(), () -> ask("manifestacao", q.ordinal())).chosen(on() && q == p).active = in;
        tw = w * 57 / 100;
        areaY = top + 28;
        keysY = top + h - 50;
        layout();
        dx = left + tw + 14;
        dw = left + w - 12 - dx;
        int k = Caminho.skill(p, pick);
        stage(k);
        if (k >= 0 && !learned(pick)) {
            Plate a = plate(dx, keysY + 1, dw, 17, "", () -> ask("elar_aprender", p.ordinal() << 8 | k)).chosen(true);
            var way = route(pick);
            int cost = Caminho.price(way);
            boolean can = on() && cost <= AethrKeys.points();
            a.setMessage(Component.translatable(!on() ? "ohm.trilha.escolha" : !can ? "ohm.caminho.pouco" : way.size() > 1 ? "ohm.caminho.trajeto" : "ohm.caminho.abrir", cost, way.size()));
            a.active = in && can;
        } else if (Caminho.passive(k)) { // não vai para tecla: já está valendo
            Plate a = plate(dx, keysY + 1, dw, 17, "ohm.caminho.passiva.ativa", () -> {});
            a.active = false;
        } else if (k >= 0) { // em que tecla fica
            boolean crown = Powers.crown(p, k);
            int count = crown ? 1 : Elar.CROWN_SLOT, each = (dw - (count - 1) * 3) / count, x = dx;
            for (int i = 0; i < Elar.SLOTS; i++) {
                if (crown != (i == Elar.CROWN_SLOT)) continue;
                int slot = i;
                Plate a = plate(x, keysY + 1, each, 17, "", () -> ask("elar_tecla", Elar.pack(p, slot, k))).chosen(slot(i) == k);
                a.setMessage(crown ? Component.translatable("ohm.trilha.usar", AethrKeys.label(i)) : AethrKeys.label(i));
                a.setTooltip(Tooltip.create(Component.translatable("ohm.trilha.usar", AethrKeys.label(i))));
                a.active = in;
                x += each + 3;
            }
        }
        // Três configurações por Manifestação: trocar não gasta nem recarrega nada.
        for (int i = 0; i < Elar.SETUPS; i++) {
            int which = i;
            Plate a = plate(left + 8 + i * 17, areaY + 14, 15, 13, "", () -> ask("elar_config", p.ordinal() << 4 | which)).chosen(on() && AethrKeys.setup() == i);
            a.setMessage(Component.literal(String.valueOf(i + 1)));
            a.setTooltip(Tooltip.create(Component.translatable("ohm.trilha.config", i + 1)));
            a.active = in && on();
        }
        int n = 6;
        Plate test = foot(5, n, "ohm.atlas.experimentar", () -> {
            Arms.Profile held = Arms.of(minecraft.player.getMainHandItem());
            ask("atlas", Codex.index(p, k) | (held != null && Arms.PLAYABLE.contains(held) ? Arms.ALL.indexOf(held) + 1 : 0) << 12);
            minecraft.setScreen(null);
        });
        test.setTooltip(Tooltip.create(Component.translatable("ohm.caminho.testar")));
        test.active = in && k >= 0 && !Caminho.passive(k) && !ClientGuild.lab(Lab.SIM) && ClientGuild.guild().getBoolean("criador");
        Plate again = foot(4, n, "ohm.caminho.refazer", () -> ask("elar_refazer", p.ordinal()));
        again.setTooltip(Tooltip.create(Component.translatable("ohm.caminho.refazer.desc")));
        again.active = in && on();
        Plate echo = foot(3, n, "ohm.trilha.eco." + AethrKeys.echo(), () -> ask("elar_eco", AethrKeys.echo() + 1));
        echo.setTooltip(Tooltip.create(Component.translatable("ohm.trilha.eco.desc")));
        echo.active = in;
        boolean free = ClientGuild.lab(Lab.SURGE) && !ClientGuild.lab(Lab.SIM);
        Plate surge = foot(2, n, free ? "ohm.trilha.impeto.livre" : "ohm.trilha.impeto.normal", () -> ask("bancada", Lab.SURGE)).chosen(free);
        surge.setTooltip(Tooltip.create(Component.translatable("ohm.trilha.impeto.desc")));
        surge.active = in && !ClientGuild.lab(Lab.SIM);
        foot(1, n, "ohm.trilha.ficha", () -> { if (k >= 0) minecraft.setScreen(AtlasScreen.at(this, p, k)); }).active = k >= 0 && !Caminho.passive(k);
        foot(0, n, "ohm.patio.fechar", this::onClose);
    }

    /** Lugares na tela: tudo sai do centro e do comprimento do tronco. */
    private void layout() {
        float tall = keysY - 6 - areaY;
        reach = Math.min((tall - 44) / 1.5f, (tw / 2f - 18) / 0.87f);
        node = Mth.clamp(reach * 0.098f, 7.5f, 12);
        cx = left + 8 + tw / 2f;
        cy = areaY + 22 + reach + Math.max(0, (tall - 44 - reach * 1.5f) / 2);
        for (int n = 0; n < Caminho.PLACES; n++) {
            int b = Caminho.branch(n), t = Caminho.tier(n);
            double far = new double[]{0.29, 0.56, 0.68, 1, 0.49, 0.86}[t] * reach, aside = (t == 1 ? (n - Powers.SIDE) % 2 == 0 ? -0.27 : 0.27 : t == 5 ? b == 1 ? 0.24 : -0.24 : 0) * reach, // a do domínio foge do nome do Caminho
                     c = Math.cos(TURN[b]), s = Math.sin(TURN[b]);
            nx[n] = (float) (cx + c * far - s * aside);
            ny[n] = (float) (cy + s * far + c * aside);
        }
    }

    private float size(int n) { return switch (Caminho.tier(n)) { case 3 -> node * 1.6f; case 0 -> node * 1.15f; case 4, 5 -> node * 0.9f; default -> node; }; }
    private static boolean gem(int n) { return Caminho.tier(n) > 3; }

    private boolean freeSurge;
    /** O pedido do Ímpeto livre volta por outra mensagem: a tela se refaz quando ela muda. */
    @Override
    public void tick() {
        super.tick();
        boolean now = ClientGuild.lab(Lab.SURGE);
        if (now != freeSurge) { freeSurge = now; rebuildWidgets(); }
    }

    // ------------------------------------------------------------------ entrada
    private int at(double mx, double my) {
        for (int n = 0; n < Caminho.PLACES; n++) { double x = mx - nx[n], y = my - ny[n], r = size(n) + 2; if (gem(n) ? Math.abs(x) + Math.abs(y) <= r + 1 : x * x + y * y <= r * r) return n; }
        return -1;
    }

    private void choose(int n) { if (n != pick) { pick = n; scroll = 0; rebuildWidgets(); } }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int n = at(mx, my);
        if (n >= 0 && button == 0) { choose(n); return true; }
        return super.mouseClicked(mx, my, button);
    }

    /** Setas para os lados: passa pelos lugares sem o mouse. */
    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_LEFT) { choose(Math.floorMod(pick + (key == GLFW.GLFW_KEY_RIGHT ? 1 : -1), Caminho.PLACES)); return true; }
        if (ClientGuild.TREE.matches(key, scan)) { onClose(); return true; } // a mesma tecla abre e fecha
        return super.keyPressed(key, scan, mods);
    }

    // ------------------------------------------------------------------ desenho
    /** Linha reta de qualquer inclinação. */
    private static void line(GuiGraphics g, float x0, float y0, float x1, float y1, float wide, int color) {
        float x = x1 - x0, y = y1 - y0;
        g.pose().pushPose();
        g.pose().translate(x0, y0, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotation((float) Math.atan2(y, x)));
        g.pose().scale(Mth.sqrt(x * x + y * y), wide, 1);
        g.pose().translate(0, -0.5f, 0);
        g.fill(0, 0, 1, 1, color);
        g.pose().popPose();
    }

    /** Losango cheio de meia diagonal {@code r}: a forma das passivas. */
    private static void diamond(GuiGraphics g, float x, float y, float r, int color) {
        float side = r * Mth.SQRT_OF_TWO;
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(45));
        g.pose().scale(side, side, 1);
        g.pose().translate(-0.5f, -0.5f, 0);
        g.fill(0, 0, 1, 1, color);
        g.pose().popPose();
    }

    private void link(GuiGraphics g, int a, int b, int rgb, java.util.List<Integer> way) {
        boolean from = learned(a) || Caminho.skill(power(), a) < 0 && reached(b), lit = learned(b) && from, near = from; // lugar reservado não corta o fio
        if (way.contains(b) && (near || way.contains(a))) line(g, nx[a], ny[a], nx[b], ny[b], 2.6f, 0xD0F2E8D5); // o trajeto até o lugar sob o mouse
        if (lit) line(g, nx[a], ny[a], nx[b], ny[b], 4, 0x30000000 | rgb);
        line(g, nx[a], ny[a], nx[b], ny[b], lit ? 1.6f : 1, (lit ? 0xF0000000 : near ? 0x90000000 : 0x48000000) | rgb);
    }

    private void tree(GuiGraphics g, int mx, int my) {
        Power p = power();
        float beat = 0.5f + 0.5f * Mth.sin(net.minecraft.Util.getMillis() / 600f);
        int over = at(mx, my), core = PowerMark.tint(p);
        var way = route(over >= 0 ? over : pick);
        g.enableScissor(left + 4, areaY, left + 8 + tw, keysY - 3);
        Ink.ring(g, cx, cy, reach * 0.985f, reach * 0.985f + 1, 1, 0x38000000 | core);
        Ink.ring(g, cx, cy, reach * 0.985f + 4, reach * 0.985f + 5, 1, 0x24000000 | core);
        for (int b = 0; b < 3; b++) { // o feixe do tronco vai até onde o Caminho foi aberto; daí em diante, só o traço
            int rgb = TINTS[b], end = Powers.CROWN + b;
            float far = learned(end) ? 1 : learned(Powers.MASTER + b) ? 0.68f : learned(Powers.SIDE + 2 * b) || learned(Powers.SIDE + 2 * b + 1) ? 0.5f : learned(b) ? 0.29f : 0.12f;
            line(g, cx, cy, nx[end], ny[end], 1, 0x48000000 | rgb);
            float ex = cx + (nx[end] - cx) * far, ey = cy + (ny[end] - cy) * far;
            line(g, cx, cy, ex, ey, 7, 0x20000000 | rgb);
            line(g, cx, cy, ex, ey, 3.5f, 0x48000000 | rgb);
            line(g, cx, cy, ex, ey, 1.4f, 0xF0000000 | rgb);
            for (int i = 0; i < 2; i++) { link(g, b, Powers.SIDE + 2 * b + i, rgb, way); link(g, Powers.SIDE + 2 * b + i, Powers.MASTER + b, rgb, way); }
            if (way.contains(end)) line(g, nx[Powers.MASTER + b], ny[Powers.MASTER + b], nx[end], ny[end], 2.6f, 0xD0F2E8D5);
            if (way.contains(BASE + b)) line(g, nx[b], ny[b], nx[BASE + b], ny[BASE + b], 2.6f, 0xD0F2E8D5);
            link(g, Powers.MASTER + b, HIGH + b, rgb, way);
        }
        Ink.disc(g, cx, cy, node * 1.75f, 0xFF0C121B);
        Ink.ring(g, cx, cy, node * 1.55f, node * 1.75f, 1, 0xFF000000 | core);
        Ink.ring(g, cx, cy, node * 2.0f, node * 2.08f, 1, 0x90000000 | core);
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().scale(node / 6.5f, node / 6.5f, 1);
        g.pose().translate(-0.5f, -0.5f, 0);
        PowerMark.emblem(g, p, 0, 0, 1);
        g.pose().popPose();
        for (int n = 0; n < Caminho.PLACES; n++) {
            int k = Caminho.skill(p, n), rgb = TINTS[Caminho.branch(n)];
            boolean own = learned(n), buy = buy(n), big = Caminho.tier(n) == 3;
            float r = size(n), x = nx[n], y = ny[n];
            float since = (net.minecraft.Util.getMillis() - flash[n]) / 700f;
            if (gem(n)) {
                if (own) diamond(g, x, y, r + 5 + beat, 0x26000000 | rgb);
                if (n == pick) diamond(g, x, y, r + 3.4f, INK);
                else if (n == over) diamond(g, x, y, r + 2.8f, 0x90F2E8D5);
                diamond(g, x, y, r + 1.4f, 0xFF0B1018);
                diamond(g, x, y, r, (own ? 0xFF000000 : buy ? 0xC0000000 : 0x60000000) | rgb);
                diamond(g, x, y, r - 1.4f, own ? 0xFF1C2737 : 0xFF0B1018);
                PowerMark.icon(g, p, k, x, y, r * 1.45f, rgb, own ? 1 : buy || way.contains(n) ? 0.75f : 0.38f);
                if (flash[n] > 0 && since < 1) diamond(g, x, y, r + since * 14, (int) (150 * (1 - since)) << 24 | 0xF2E8D5);
                if (buy) badge(g, "+", x + r * 0.8f, y - r * 0.8f, 0xFFD9B25F);
                continue;
            }
            if (own) { Ink.disc(g, x, y, r + (big ? 7 : 3), 0x22000000 | rgb); if (big) Ink.disc(g, x, y, r + 3 + 2 * beat, 0x30000000 | rgb); }
            Ink.disc(g, x, y, r, own ? 0xFF1C2737 : 0xFF0B1018);
            Ink.ring(g, x, y, r - (big ? 1.6f : 1.1f), r, 1, (own ? 0xFF000000 : buy ? 0xC0000000 : 0x60000000) | rgb);
            if (n == pick) Ink.ring(g, x, y, r + 1.4f, r + 2.6f, 1, INK);
            else if (n == over) Ink.ring(g, x, y, r + 1.4f, r + 2.2f, 1, 0x90F2E8D5);
            if (k >= 0) PowerMark.icon(g, p, k, x, y, r * 1.5f, own ? 0xF2E8D5 : rgb, own ? 1 : buy || way.contains(n) ? 0.75f : 0.38f);
            else g.fill((int) x - 1, (int) y - 1, (int) x + 1, (int) y + 1, 0x60000000 | rgb); // reservado
            if (flash[n] > 0 && since < 1) { Ink.ring(g, x, y, r + since * 26, r + since * 26 + 2.5f * (1 - since) + 0.5f, 1, (int) (230 * (1 - since)) << 24 | 0xF2E8D5); Ink.disc(g, x, y, r, (int) (170 * (1 - since)) << 24 | 0xFFFFFF); }
            if (buy) badge(g, "+", x + r * 0.75f, y - r * 0.75f, 0xFFD9B25F);
            else if (own) for (int i = 0; i < Elar.SLOTS; i++) if (slot(i) == k) badge(g, AethrKeys.label(i).getString(), x + r * 0.75f, y - r * 0.75f, 0xFF000000 | rgb);
        }
        g.disableScissor();
        for (int b = 0; b < 3; b++) { // nome do Caminho fora do tronco, longe dos ramos: embaixo, na margem e acima da passiva
            Component c = Component.translatable("ohm.caminho." + p.id() + "." + b);
            int e = Powers.CROWN + b, tx = b == 0 ? Math.round(nx[e] + size(e) + 8) : b == 1 ? left + 8 : left + tw, ty = b == 0 ? Math.round(ny[e] - 4) : Math.round(ny[HIGH + b] - size(HIGH + b) - 13);
            g.drawString(font, c, Mth.clamp(tx, left + 8, left + tw - font.width(c)), ty, 0xFF000000 | TINTS[b], true);
        }
        if (on()) g.drawString(font, Component.translatable("ohm.caminho.pontos", AethrKeys.points()), left + 9, areaY + 3, AethrKeys.points() > 0 ? GOLD : MUTED, false);
    }

    private void badge(GuiGraphics g, String s, float x, float y, int color) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(0.75f, 0.75f, 1);
        int half = font.width(s) / 2 + 2;
        g.fill(-half, -5, half + 1, 5, color);
        g.drawString(font, s, -font.width(s) / 2, -4, 0xFF17120A, false);
        g.pose().popPose();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        Power p = power();
        g.fill(left + tw + 9, areaY + 4, left + tw + 10, keysY + 18, RULE);
        tree(g, mx, my);
        // O que o lugar escolhido faz.
        int k = Caminho.skill(p, pick), b = Caminho.branch(pick), tint = 0xFF000000 | TINTS[b], a = areaY + 5 + (ph > 0 ? ph + 4 : 0), end = keysY - 3, y = a - scroll;
        String path = "ohm.caminho." + p.id() + "." + b;
        if (ph > 0) play.draw(g, dx, areaY + 3, dw, ph, RULE);
        g.enableScissor(dx - 2, a, left + w - 4, end);
        if (k >= 0) PowerMark.icon(g, p, k, dx + 8, y + 7, 18, TINTS[b], 1);
        y = para(g, k >= 0 ? PowerMark.skill(p, k) : Component.translatable("ohm.caminho.reservado"), dx + 21, y + 3, dw - 21, tint) + 4;
        y = para(g, Component.translatable("ohm.trilha.nivel." + Caminho.tier(pick)).append(" · ").append(Component.translatable(path)).append(k < 0 ? Component.empty() : Component.literal(" · ").append(role(p, k))), dx, y, dw, GOLD) + 2;
        if (k >= 0) {
            y = para(g, brief(p, k), dx, y, dw, tint) + 2;
            y = para(g, Subtitles.keyed("ohm.poder." + p.id() + "." + (k + 1) + ".faz"), dx, y, dw, INK) + 3;
            String cool = Caminho.passive(k) ? "" : Powers.cool(p, k) / 20 + " s";
            y = para(g, Caminho.passive(k) ? Component.translatable("ohm.caminho.passiva.regra") : Powers.crown(p, k) ? Component.translatable("ohm.trilha.custo.suprema", cool) : Component.translatable("ohm.trilha.custo", Powers.cost(p, k), cool), dx, y, dw, MUTED) + 3;
            y = para(g, Subtitles.keyed("ohm.poder." + p.id() + "." + (k + 1) + ".como"), dx, y, dw, MUTED) + 3;
        } else y = para(g, Component.translatable("ohm.caminho.reservado.desc"), dx, y, dw, MUTED) + 3;
        y = para(g, Component.translatable(path + ".frase"), dx, y, dw, tint);
        g.disableScissor();
        limit(y, a, end);
        bar(g, left + w - 8);
        // As cinco teclas.
        int kx = left + 8, kw = (tw - 8) / Elar.SLOTS;
        for (int i = 0; i < Elar.SLOTS; i++) {
            int s = slot(i), x = kx + i * kw, n = Caminho.place(p, s), c = n < 0 ? PowerMark.tint(p) : TINTS[Caminho.branch(n)];
            g.fill(x, keysY, x + kw - 3, keysY + 19, 0xB0101722);
            g.renderOutline(x, keysY, kw - 3, 19, s >= 0 ? 0xFF000000 | c : RULE);
            g.drawString(font, AethrKeys.label(i), x + 4, keysY + 6, GOLD, false);
            if (s >= 0) PowerMark.icon(g, p, s, x + kw - 14, keysY + 9.5f, 17, c, 1);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int n = at(mx, my), k = n < 0 ? -1 : Caminho.skill(power(), n);
        if (n < 0) return;
        if (k < 0) { g.renderTooltip(font, Component.translatable("ohm.caminho.reservado"), mx, my); return; }
        Power p = power();
        java.util.List<Component> tip = new java.util.ArrayList<>();
        tip.add(PowerMark.skill(p, k).copy().withStyle(st -> st.withColor(TINTS[Caminho.branch(n)])));
        tip.add(brief(p, k));
        int cost = Caminho.price(route(n));
        var state = learned(n) ? Component.translatable("ohm.caminho.aberta") : Component.translatable("ohm.caminho.custa", cost);
        tip.add(role(p, k).copy().append(" · ").append(state).withStyle(net.minecraft.ChatFormatting.GRAY));
        g.renderComponentTooltip(font, tip, mx, my);
    }

    /** O que ela faz em poucas palavras, as mesmas que o ícone desenha. */
    private static Component brief(Power p, int k) { return Component.translatable("ohm.caminho.resumo." + p.id() + "." + (k + 1)); }
    private static Component role(Power p, int k) { if (Caminho.passive(k)) return Component.translatable("ohm.caminho.passiva"); Codex.Entry e = Codex.at(Codex.index(p, k)); return Component.translatable("ohm.atlas.funcao." + e.role().id()); }
}
