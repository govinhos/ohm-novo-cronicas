package com.ohm.client.yard;

import com.ohm.client.AethrKeys;
import com.ohm.client.ClientGuild;
import com.ohm.client.QuickSwap;
import com.ohm.client.hud.Subtitles;
import com.ohm.client.render.Rehearsal;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Ink;
import com.ohm.client.ui.Plate;
import com.ohm.client.ui.PowerMark;
import com.ohm.client.ui.Serif;
import com.ohm.combat.Arms;
import com.ohm.combat.Codex;
import com.ohm.combat.Codex.Entry;
import com.ohm.combat.Codex.Kind;
import com.ohm.combat.Powers;
import com.ohm.combat.Powers.Power;
import com.ohm.progress.Elar;
import com.ohm.progress.Family;
import com.ohm.progress.Node;
import com.ohm.yard.Arsenal;
import com.ohm.yard.Lab;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Todas as habilidades (0.10.7, doc 029 §1): lista à esquerda, ficha à direita. Ver não muda nada no personagem; equipar pede a tecla e
 * diz o que sai dela; experimentar usa a ação real na Arena. A lista vem inteira de {@link Codex}: esta tela não conhece habilidade
 * nenhuma pelo nome. Desde a 0.10.9 a ficha abre com a prévia ({@link Rehearsal}), o que faz e o preço; o resto fica em Detalhes. Busca, filtros e posição ficam guardados enquanto o jogo está aberto.
 */
public final class AtlasScreen extends Folio {
    private static final int ROW = 13;
    private static String query = "";
    /** Um valor por filtro (0: todos): tipo, poder, família, função, estado. */
    private static final int[] filter = new int[5];
    private static final String[] FILTERS = {"tipo", "poder", "arma", "funcao", "estado"};
    private static boolean onlyStarred;
    private static int from;
    private static Entry pick;
    private static Arms.Profile arm;

    /** Situação: o texto e o símbolo dizem o mesmo que a cor. */
    private enum Status { EM_USO("\u25C6", JADE), DISPONIVEL("\u25C7", INK), BLOQUEADA("\u2715", DIM);
        final String mark; final int color;
        Status(String m, int c) { mark = m; color = c; }
        String key() { return "ohm.atlas.estado." + name().toLowerCase(Locale.ROOT); }
    }

    private final List<Entry> shown = new ArrayList<>();
    private EditBox box;
    private Plate[] knobs;
    private int lx, ly, lw, rows, dx, dw;
    /** Equipar: à espera da tecla. */
    private boolean keys;

    // Prévia: a cena da habilidade escolhida, com a arma da ficha. Só neste computador.
    private Rehearsal play;
    private List<Component> versions = List.of();
    private String staged = "";
    private int version, ph;
    private static boolean details, slow, loud;

    /** Monta a cena só quando muda a habilidade, a arma ou a versão. */
    private void stage() {
        Arms.Profile a = pick == null || hidden(pick) ? null : pick.skill() ? shownArm() : Codex.show(pick);
        String key = a == null ? "" : pick.id() + '|' + a.id();
        if (!staged.startsWith(key + '|') || key.isEmpty()) {
            versions = a == null ? List.of() : Rehearsal.versions(pick, a);
            version = a == null ? 0 : Math.min(Rehearsal.start(pick), versions.size() - 1);
        }
        key += "|" + version;
        if (!key.equals(staged)) { play = a == null ? null : Rehearsal.of(pick, a, version); staged = key; }
        if (play != null) { play.slow = slow; play.sound = loud; }
        ph = play == null ? 0 : Mth.clamp((top + h - 30 - ly) * 48 / 100, 40, 110);
    }

    /** Fim da prévia e dos seus botões: daqui para baixo é texto. */
    private int text() { return play == null ? ly - 1 : ly + ph + 17; }

    private void controls() {
        if (play == null) return;
        int y = ly + ph + 1, n = versions.size() > 1 ? 5 : 4, bw = (dw - (n - 1) * 3) / n, x = dx;
        if (versions.size() > 1) {
            Plate v = plate(x, y, bw, 13, "", () -> { version = (version + (hasShiftDown() ? versions.size() - 1 : 1)) % versions.size(); rebuildWidgets(); }).chosen(version > 0);
            v.setMessage(versions.get(version));
            v.setTooltip(Tooltip.create(Component.translatable("ohm.previa.comparar")));
            x += bw + 3;
        }
        plate(x, y, bw, 13, "ohm.previa.repetir", play::replay);
        plate(x + bw + 3, y, bw, 13, "ohm.previa.lenta", () -> { slow = !slow; rebuildWidgets(); }).chosen(slow);
        plate(x + 2 * (bw + 3), y, bw, 13, "ohm.previa.som", () -> { loud = !loud; rebuildWidgets(); }).chosen(loud);
        plate(x + 3 * (bw + 3), y, bw, 13, "ohm.previa.detalhes", () -> { details = !details; scroll = 0; rebuildWidgets(); }).chosen(details);
    }

    @Override public void removed() { super.removed(); Rehearsal.forget(); }

    /** Aberto do painel da Arena, ou já dentro dela. Do Guia da campanha, nem o criador vê ou testa o que o personagem não descobriu (0.10.8). */
    private final boolean arena;

    public AtlasScreen(Screen back) {
        super(Component.translatable("ohm.atlas.titulo"), back, 500, 300);
        arena = !(back instanceof com.ohm.client.hud.GuideScreen) || lab();
    }

    public static AtlasScreen at(Screen back, Power p, int k) { pick = Codex.at(Codex.index(p, k)); return new AtlasScreen(back); }

    /** Até quando a tela não pausa: a resposta de um pedido precisa de um instante de jogo para chegar. */
    private static long waiting;
    @Override public boolean isPauseScreen() { return System.currentTimeMillis() > waiting; }

    private boolean trial, wasFree = FreeScreen.on();
    @Override
    public void tick() {
        super.tick();
        boolean now = ClientGuild.yard().getBoolean("vitrine"), all = FreeScreen.on();
        if (now != trial || all != wasFree) { trial = now; wasFree = all; refresh(); }
    }

    private static boolean creator() { return ClientGuild.guild().getBoolean("criador"); }
    /** Privilégio de criador, e só no contexto da Arena. */
    private boolean open() { return arena && creator(); }
    private static boolean lab() { return ClientGuild.inLab(); }
    private boolean hidden(Entry e) { return e.secret() && !open() && !ClientGuild.guild().getBoolean("avesso"); }

    @Override
    protected void init() {
        super.init();
        int bw = Mth.clamp(w / 4, 90, 118), y = top + 29;
        box = new EditBox(font, left + 9, y + 1, bw - 2, 13, Component.translatable("ohm.atlas.buscar"));
        box.setHint(Component.translatable("ohm.atlas.buscar").withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
        box.setMaxLength(32);
        box.setValue(query);
        box.setResponder(v -> { if (!v.equals(query)) { query = v; from = 0; sift(); } });
        addRenderableWidget(box);
        int x = left + 8 + bw + 4, fw = (left + w - 8 - x - 18 - FILTERS.length * 3) / FILTERS.length;
        knobs = new Plate[FILTERS.length];
        for (int i = 0; i < FILTERS.length; i++) {
            int f = i;
            knobs[i] = plate(x + i * (fw + 3), y, fw, 15, "", () -> turn(f, hasShiftDown() ? -1 : 1)).chosen(filter[i] != 0);
            knobs[i].setMessage(label(i));
            knobs[i].setTooltip(Tooltip.create(Component.translatable("ohm.atlas.filtro." + FILTERS[i]).append("\n").append(Component.translatable("ohm.atlas.filtro.como"))));
        }
        Plate star = plate(left + w - 8 - 18, y, 18, 15, "ohm.atlas.estrela", () -> { onlyStarred = !onlyStarred; from = 0; rebuildWidgets(); }).chosen(onlyStarred);
        star.setTooltip(Tooltip.create(Component.translatable("ohm.atlas.filtro.favoritas")));
        if (open()) {
            boolean free = FreeScreen.on();
            int fx = Math.min(96, w / 4);
            Plate all = plate(left + w - 70 - fx, top + 7, fx, 15, free ? "ohm.livre.desligar" : "ohm.livre.ligar", () -> ask("tudo_livre", 0)).chosen(free);
            all.setTooltip(Tooltip.create(Component.translatable("ohm.livre.desc")));
        }
        lx = left + 8;
        ly = top + 60;
        lw = Mth.clamp(w * 40 / 100, 132, 190);
        rows = (top + h - 30 - ly) / ROW;
        dx = lx + lw + 14;
        dw = left + w - 14 - dx;
        if (arm == null) { Arms.Profile held = Arms.of(minecraft.player.getMainHandItem()); arm = held != null && Arms.PLAYABLE.contains(held) ? held : null; }
        sift();
        if (pick != null && shown.contains(pick)) reveal();
        stage();
        controls();
        foot();
        if (!keys) setInitialFocus(box);
    }

    /** Rodapé conforme a habilidade: ação primeiro, consulta depois. */
    private void foot() {
        boolean can = pick != null && !hidden(pick) && open() && !ClientGuild.lab(Lab.SIM);
        if (keys && pick != null && pick.skill()) { // qual tecla? cada botão diz o que sai dela
            boolean crown = Powers.crown(pick.power(), pick.k()), mine = AethrKeys.on() && AethrKeys.power() == pick.power();
            int count = crown ? 1 : Elar.SLOTS - 1, bw = (w - 16 - 54 - count * 3) / count, x = left + 8;
            for (int i = 0; i < Elar.SLOTS; i++) {
                int slot = i;
                if (crown != (i == Elar.CROWN_SLOT)) continue;
                int was = mine ? AethrKeys.slot(i) : -1;
                Plate b = plate(x, top + h - 24, bw, 18, "", () -> { equip(slot); keys = false; rebuildWidgets(); }).chosen(was == pick.k());
                b.setMessage(AethrKeys.label(i).copy().append(was < 0 ? Component.empty() : Component.literal(" \u00B7 ").append(PowerMark.skill(pick.power(), was))));
                b.setTooltip(Tooltip.create(was < 0 ? Component.translatable("ohm.atlas.tecla.vazia", AethrKeys.label(i)) : was == pick.k() ? Component.translatable("ohm.atlas.tecla.mesma") : Component.translatable("ohm.atlas.tecla.troca", PowerMark.skill(pick.power(), was))));
                x += bw + 3;
            }
            plate(left + w - 8 - 50, top + h - 24, 50, 18, "ohm.atlas.cancelar", () -> { keys = false; rebuildWidgets(); });
            return;
        }
        int n = 5;
        foot(4, n, "ohm.atlas.experimentar", this::attempt).active = can;
        Plate eq = foot(3, n, "ohm.atlas.equipar", this::take);
        eq.active = can && lab() && (pick.power() == Power.NENHUMA || Elar.usable(pick.power(), pick.k())) && pick.kind() != Kind.GRUPO && (pick.node() == null || !pick.node().free());
        if (!lab() && open()) eq.setTooltip(Tooltip.create(Component.translatable("ohm.atlas.equipar.arena")));
        if (trial) foot(2, n, "ohm.atlas.restaurar", () -> ask("atlas_voltar", 0)).setTooltip(Tooltip.create(Component.translatable("ohm.atlas.restaurar.desc")));
        else foot(2, n, pick != null && Stars.has(pick.id()) ? "ohm.atlas.desfavoritar" : "ohm.atlas.favoritar", () -> { Stars.flip(pick.id()); sift(); rebuildWidgets(); }).active = pick != null;
        int half = (Math.min(110, (w - 16 - (n - 1) * 4) / n) - 3) / 2, x = left + w - 8 - 2 * Math.min(110, (w - 16 - (n - 1) * 4) / n) - 4;
        plate(x, top + h - 24, half, 18, "ohm.trilha.antes", () -> move(-1)).setTooltip(Tooltip.create(Component.translatable("ohm.atlas.anterior")));
        plate(x + half + 3, top + h - 24, half, 18, "ohm.trilha.depois", () -> move(1)).setTooltip(Tooltip.create(Component.translatable("ohm.atlas.proxima")));
        foot(0, n, "ohm.patio.fechar", this::onClose);
    }

    // ------------------------------------------------------------------ ações
    private void ask(String what, int arg) { waiting = System.currentTimeMillis() + 800; ClientGuild.ask(what, arg); }

    private void attempt() {
        ask("atlas", Codex.all().indexOf(pick) | (arm == null ? 0 : Arms.ALL.indexOf(arm) + 1) << 12);
        minecraft.setScreen(null);
    }

    private void take() {
        if (pick.skill()) { keys = true; rebuildWidgets(); return; }
        if (pick.node() != null) { ask("aprender", pick.node().ordinal()); return; }
        List<net.minecraft.world.item.ItemStack> arms = Arsenal.weapons();
        for (int i = 0; i < arms.size(); i++) if (Arms.of(arms.get(i)) == pick.arm()) { ask("arsenal", i); return; }
    }

    private void equip(int slot) {
        if (!AethrKeys.on() || AethrKeys.power() != pick.power()) ask("manifestacao", pick.power().ordinal());
        ask("elar_tecla", Elar.pack(pick.power(), slot, pick.k()));
    }

    public void refresh() { if (minecraft != null) { boolean f = box != null && box.isFocused(); rebuildWidgets(); if (!f) setFocused(null); } }

    // ------------------------------------------------------------------ filtros
    private static int options(int f) {
        return switch (f) { case 0 -> Kind.values().length; case 1 -> Power.values().length - 1; case 2 -> Family.values().length; case 3 -> Codex.Role.values().length; default -> Status.values().length; };
    }

    private static Component option(int f, int v) {
        return Component.translatable(switch (f) {
            case 0 -> "ohm.atlas.tipo." + Kind.values()[v].id();
            case 1 -> "ohm.poder." + Power.values()[v + 1].id();
            case 2 -> "ohm.familia." + Family.values()[v].id;
            case 3 -> "ohm.atlas.funcao." + Codex.Role.values()[v].id();
            default -> Status.values()[v].key();
        });
    }

    private static Component label(int f) { return filter[f] == 0 ? Component.translatable("ohm.atlas.filtro." + FILTERS[f]) : option(f, filter[f] - 1); }

    private void turn(int f, int step) {
        do filter[f] = Math.floorMod(filter[f] + step, options(f) + 1);
        while (f == 1 && filter[f] != 0 && Power.values()[filter[f]].secret() && !open() && !ClientGuild.guild().getBoolean("avesso"));
        if (f == 2 && filter[f] != 0) { // a ficha dos poderes passa a mostrar a arma do filtro
            Family fam = Family.values()[filter[f] - 1];
            if (shownArm().family() != fam) Arms.PLAYABLE.stream().filter(a -> a.family() == fam).findFirst().ifPresent(a -> arm = a);
        }
        from = 0;
        knobs[f].setMessage(label(f));
        knobs[f].chosen(filter[f] != 0);
        sift();
    }

    private static String plain(String s) { return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT); }

    private void sift() {
        shown.clear();
        String q = plain(query.trim());
        for (Entry e : Codex.all()) {
            if (hidden(e)) continue; // o que não foi descoberto não aparece, nem em silhueta
            if (filter[0] != 0 && e.kind().ordinal() != filter[0] - 1 || filter[1] != 0 && e.power().ordinal() != filter[1] || filter[3] != 0 && e.role().ordinal() != filter[3] - 1) continue;
            if (filter[2] != 0 && e.family() != Family.values()[filter[2] - 1] && !(e.family() == null && e.power() != Power.NENHUMA)) continue; // poder e reação servem a qualquer arma
            if (filter[4] != 0 && status(e).ordinal() != filter[4] - 1 || onlyStarred && !Stars.has(e.id())) continue;
            if (!q.isEmpty() && !plain(name(e).getString() + " " + owner(e).getString() + " " + Component.translatable("ohm.atlas.tipo." + e.kind().id()).getString()).contains(q)) continue;
            shown.add(e);
        }
        if (pick == null || !shown.contains(pick)) { pick = shown.isEmpty() ? null : shown.get(0); scroll = 0; }
        from = Mth.clamp(from, 0, Math.max(0, shown.size() - rows));
    }

    private void reveal() { int i = shown.indexOf(pick); if (i >= 0) from = Mth.clamp(i < from ? i : i >= from + rows ? i - rows + 1 : from, 0, Math.max(0, shown.size() - rows)); }

    private void choose(Entry e) {
        if (e == pick) return;
        boolean typing = box.isFocused();
        pick = e;
        scroll = 0;
        keys = false;
        reveal();
        rebuildWidgets();
        if (!typing) setFocused(null);
    }

    private void move(int d) { if (!shown.isEmpty()) choose(shown.get(Math.floorMod(shown.indexOf(pick) + d, shown.size()))); }

    // ------------------------------------------------------------------ o que cada uma é
    private Component name(Entry e) { return hidden(e) ? Component.translatable("ohm.atlas.oculta") : e.kind() == Kind.APOIO ? Component.translatable("ohm.atlas.apoio", Codex.stack(e.arm()).getHoverName()) : Component.translatable(e.key()); }

    /** De quem é: a arma, a família da maestria, a jornada ou a Manifestação. */
    private static Component owner(Entry e) {
        return e.arm() != null ? Codex.stack(e.arm()).getHoverName() : e.node() != null ? Component.translatable("ohm.familia." + (e.node().tree.family == null ? "jornada" : e.node().tree.family.id)) : PowerMark.name(e.power());
    }

    private Status status(Entry e) {
        if (hidden(e)) return Status.BLOQUEADA;
        if (e.arm() != null) {
            if (Arms.of(minecraft.player.getMainHandItem()) == e.arm()) return Status.EM_USO;
            return lab() || open() || minecraft.player.getInventory().items.stream().anyMatch(s -> Arms.of(s) == e.arm()) ? Status.DISPONIVEL : Status.BLOQUEADA;
        }
        if (e.node() != null) { var m = ClientGuild.mastery(); return m.has(e.node()) ? Status.EM_USO : lab() || m.canLearn(e.node()) ? Status.DISPONIVEL : Status.BLOQUEADA; }
        if (e.kind() == Kind.GRUPO) return lab() || open() ? Status.DISPONIVEL : Status.BLOQUEADA;
        if (AethrKeys.on() && AethrKeys.power() == e.power()) for (int k : AethrKeys.slots()) if (k == e.k() || Powers.fruit(e.power(), e.k()) && k == Powers.parent(e.power(), e.k())) return Status.EM_USO;
        if (open() && !FreeScreen.on() && AethrKeys.on() && AethrKeys.power() == e.power() && !AethrKeys.learned(e.k())) return Status.BLOQUEADA; // fechada no Caminho
        return open() ? Status.DISPONIVEL : Status.BLOQUEADA;
    }

    private int tint(Entry e) { return hidden(e) ? 0x7C828C : e.power() != Power.NENHUMA ? PowerMark.tint(e.power()) : e.node() != null ? 0x6FD39A : 0xD9B25F; }

    // ------------------------------------------------------------------ entrada
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int i = row(mx, my);
        if (i >= 0) {
            Entry e = shown.get(i);
            if (mx > lx + lw - 14 && !hidden(e)) { Stars.flip(e.id()); sift(); rebuildWidgets(); }
            else choose(e);
            return true;
        }
        if (pick != null && button == 0 && pick.arm() == null && pick.skill() && my >= arrowsY && my < arrowsY + 11 && mx >= dx && mx < dx + dw) { swing(mx < dx + dw / 2.0 ? -1 : 1); return true; }
        return super.mouseClicked(mx, my, button);
    }

    private int row(double mx, double my) { int i = (int) Math.floor((my - ly) / ROW); return mx >= lx && mx < lx + lw && i >= 0 && i < rows && from + i < shown.size() ? from + i : -1; }

    /** Outra arma na ficha: muda o desenho e a que vem à mão no teste. */
    private void swing(int d) { Arms.Profile a = shownArm(); arm = Arms.PLAYABLE.get(Math.floorMod(Arms.PLAYABLE.indexOf(a) + d, Arms.PLAYABLE.size())); boolean typing = box.isFocused(); rebuildWidgets(); if (!typing) setFocused(null); }
    private Arms.Profile shownArm() { return arm != null ? arm : Codex.show(pick); }

    @Override
    public boolean mouseScrolled(double mx, double my, double hx, double hy) {
        if (mx >= lx && mx < lx + lw + 6 && my >= ly - 12) { from = Mth.clamp(from - (int) Math.signum(hy) * 3, 0, Math.max(0, shown.size() - rows)); return true; }
        for (int i = 0; i < knobs.length; i++) if (knobs[i].isMouseOver(mx, my)) { turn(i, hy > 0 ? -1 : 1); return true; }
        return super.mouseScrolled(mx, my, hx, hy);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        switch (key) {
            case GLFW.GLFW_KEY_DOWN -> { move(1); return true; }
            case GLFW.GLFW_KEY_UP -> { move(-1); return true; }
            case GLFW.GLFW_KEY_PAGE_DOWN, GLFW.GLFW_KEY_PAGE_UP -> {
                if (shown.isEmpty()) return true;
                choose(shown.get(Mth.clamp(shown.indexOf(pick) + (key == GLFW.GLFW_KEY_PAGE_DOWN ? rows : -rows), 0, shown.size() - 1)));
                return true;
            }
            case GLFW.GLFW_KEY_ESCAPE -> { if (keys) { keys = false; rebuildWidgets(); return true; } }
            default -> { }
        }
        return super.keyPressed(key, scan, mods);
    }

    // ------------------------------------------------------------------ desenho
    private int arrowsY = -100;

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        String total = Component.translatable("ohm.atlas.total", shown.size(), Codex.all().size()).getString();
        g.drawString(font, total, left + w - 12 - font.width(total), top + 11, MUTED, false);
        count(g);
        g.fill(lx, ly, lx + lw, ly + rows * ROW, 0x60080B10);
        int over = row(mx, my);
        for (int i = 0; i < rows && from + i < shown.size(); i++) line(g, shown.get(from + i), ly + i * ROW, from + i == over);
        if (shown.isEmpty()) para(g, Component.translatable("ohm.atlas.nada"), lx + 6, ly + 6, lw - 12, MUTED);
        if (shown.size() > rows) { int area = rows * ROW, bh = Math.max(12, area * rows / shown.size()); g.fill(lx + lw + 2, ly + (area - bh) * from / (shown.size() - rows), lx + lw + 4, ly + (area - bh) * from / (shown.size() - rows) + bh, 0xA0B4B8BE); }
        if (pick != null) sheet(g);
    }

    /** Quantas de cada tipo há no que está filtrado. */
    private void count(GuiGraphics g) {
        int[] n = new int[Kind.values().length];
        for (Entry e : shown) if (!hidden(e)) n[e.kind().ordinal()]++;
        StringBuilder b = new StringBuilder();
        for (Kind k : Kind.values()) if (n[k.ordinal()] > 0) b.append(b.isEmpty() ? "" : "  \u00B7  ").append(I18n.get("ohm.atlas.tipo." + k.id())).append(' ').append(n[k.ordinal()]);
        String s = b.toString();
        float z = Math.min(1, (w - 20) / (float) Math.max(1, font.width(s)));
        g.pose().pushPose();
        g.pose().translate(left + 10, top + 48 + (1 - z) * 4, 0);
        g.pose().scale(z, z, 1);
        g.drawString(font, s, 0, 0, DIM, false);
        g.pose().popPose();
    }

    private void line(GuiGraphics g, Entry e, int y, boolean over) {
        boolean on = e == pick;
        if (on || over) g.fill(lx, y, lx + lw, y + ROW - 1, on ? 0xF0242C3A : 0x60303A4A);
        if (on) g.renderOutline(lx, y, lw, ROW - 1, GOLD);
        sign(g, e, lx + 8, y + 6, 0.75f);
        Status st = status(e);
        int room = lw - 42;
        Component c = name(e);
        float z = Math.min(1, room / (float) Math.max(1, font.width(c)));
        g.pose().pushPose();
        g.pose().translate(lx + 17, y + 2 + (1 - z) * 4, 0);
        g.pose().scale(z, z, 1);
        g.drawString(font, c, 0, 0, st == Status.BLOQUEADA ? DIM : on ? INK : 0xFFD8DADF, false);
        g.pose().popPose();
        g.drawString(font, st.mark, lx + lw - 23, y + 2, st.color, false);
        if (!hidden(e)) g.drawString(font, Component.translatable(Stars.has(e.id()) ? "ohm.atlas.estrela" : "ohm.atlas.estrela.vazia"), lx + lw - 11, y + 2, Stars.has(e.id()) ? GOLD : 0xFF4A5262, false);
    }

    /** Sinal: o da habilidade, o da arma ou o losango da maestria. */
    private void sign(GuiGraphics g, Entry e, int cx, int cy, float s) {
        if (hidden(e)) { g.drawString(font, "?", cx - 2, cy - 4, DIM, false); return; }
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().scale(s, s, 1);
        if (e.kind() == Kind.GRUPO) { Ink.ring(g, -2.5f, 0, 2.5f, 4, 1, 0xFF000000 | tint(e)); Ink.ring(g, 2.5f, 0, 2.5f, 4, 1, 0xFFD9B25F); }
        else if (e.skill()) PowerMark.icon(g, e.power(), e.k(), 0, 0, 15, tint(e), 1);
        else if (e.arm() != null) { g.pose().scale(0.8f, 0.8f, 1); g.renderItem(Codex.stack(e.arm()), -8, -8); }
        else Serif.diamond(g, 0, 0, e.kind() == Kind.PASSIVA ? 3 : 4, 0xFF000000 | tint(e));
        g.pose().popPose();
    }

    private void sheet(GuiGraphics g) {
        if (play != null) play.draw(g, dx, ly - 1, dw, ph, RULE);
        int a = text(), b = top + h - 30, y = a - scroll;
        g.enableScissor(dx - 3, a, left + w - 4, b);
        Entry e = pick;
        Status st = status(e);
        sign(g, e, dx + 7, y + 7, 1);
        y = para(g, Serif.of(name(e), Serif.TITLE), dx + 18, y + 2, dw - 18, 0xFF000000 | tint(e)) + 3;
        if (hidden(e)) {
            arrowsY = -100;
            y = para(g, Component.translatable("ohm.atlas.pista"), dx, y, dw, MUTED);
        } else {
            y = para(g, Component.translatable("ohm.atlas.tipo." + e.kind().id() + ".um").append(" \u00B7 ").append(owner(e)).append(" \u00B7 ").append(Component.translatable("ohm.atlas.funcao." + e.role().id())), dx, y, dw, GOLD);
            y = para(g, Component.literal(st.mark + " ").append(Component.translatable(st.key())), dx, y, dw, st.color) + 3;
            y = e.arm() != null ? weapon(g, e, y) : e.node() != null ? node(g, e.node(), y) : e.kind() == Kind.GRUPO ? pact(g, e, y) : skill(g, e, y);
        }
        if (play == null && !hidden(e)) y = para(g, Component.translatable("ohm.previa.sem"), dx, y + 2, dw, DIM);
        g.disableScissor();
        limit(y, a, b);
        bar(g, left + w - 8);
    }

    private int part(GuiGraphics g, String head, Component text, int y, int color) {
        if (text.getString().isBlank()) return y;
        g.drawString(font, Component.translatable(head), dx, y, GOLD, false);
        return para(g, text, dx, y + 10, dw, color) + 4;
    }

    private static String secs(int ticks) { return ticks % 20 == 0 ? ticks / 20 + " s" : String.format("%.1f s", ticks / 20f); }

    private int skill(GuiGraphics g, Entry e, int y) {
        Power p = e.power();
        int k = e.k(), win = Powers.window(p, k);
        boolean fruit = Powers.fruit(p, k), crown = Powers.crown(p, k);
        y = para(g, Subtitles.keyed(e.key() + ".faz"), dx, y, dw, INK) + 4;
        int source = fruit ? Powers.parent(p, k) : k;
        String life = win > 0 ? secs(win) : Component.translatable("ohm.poder.imediato").getString();
        var price = crown ? Component.translatable("ohm.poder.numeros.suprema", secs(Powers.cool(p, source)), life) : Component.translatable("ohm.poder.numeros", Powers.cost(p, source), secs(Powers.cool(p, source)), life);
        boolean free = FreeScreen.on();
        y = para(g, free ? price.withStyle(net.minecraft.ChatFormatting.STRIKETHROUGH) : price, dx, y, dw, MUTED) + (free ? 0 : 4);
        if (free) y = para(g, Component.translatable("ohm.livre.preco"), dx, y, dw, JADE) + 4;
        Arms.Profile a = shownArm();
        // A arma muda o gesto: setas trocam, e a cena e o desenho acompanham.
        arrowsY = y >= text() && y < top + h - 40 ? y : -100;
        Component w1 = Codex.stack(a).getHoverName();
        g.drawString(font, "\u25C0", dx, y, GOLD, false);
        g.drawString(font, "\u25B6", dx + dw - 8, y, GOLD, false);
        g.drawString(font, w1, dx + (dw - font.width(w1)) / 2, y, INK, false);
        y += 12;
        y = para(g, PowerSketch.gesture(p, k, a), dx, y, dw, INK) + 3;
        if (brief()) return y;
        y = part(g, "ohm.poder.gesto", Subtitles.keyed(e.key() + ".como"), y, INK);
        if (I18n.exists(e.key() + ".segunda")) y = part(g, "ohm.poder.segunda", Subtitles.keyed(e.key() + ".segunda"), y, INK);
        if (I18n.exists(e.key() + ".preco")) y = part(g, "ohm.atlas.preco", Subtitles.keyed(e.key() + ".preco"), y, VIOLET);
        y = part(g, "ohm.poder.falha", Subtitles.keyed(e.key() + ".falha"), y, CORAL);
        y = part(g, "ohm.atlas.requisito", need(p, k), y, MUTED);
        for (int i : Codex.pairs(p, k)) y = part(g, "ohm.atlas.reacao", Component.translatable("ohm.pacto." + i), y, INK);
        if (!Powers.beats(p, k, a).isEmpty()) { PowerSketch.scene(g, p, k, a, dx, y, dw, 66); y += 70; }
        return y;
    }

    /** Com a prévia na tela, a ficha mostra o essencial até pedirem os detalhes. */
    private boolean brief() { return play != null && !details; }

    private static Component need(Power p, int k) {
        if (Powers.fruit(p, k)) return Component.translatable("ohm.atlas.requisito.fruto", PowerMark.skill(p, Powers.parent(p, k)));
        if (p.secret()) return Component.translatable("ohm.atlas.requisito.avesso");
        int n = com.ohm.progress.Caminho.place(p, k);
        return n < 0 ? Component.translatable("ohm.caminho.fora") : Component.translatable("ohm.caminho.requisito", Component.translatable("ohm.caminho." + p.id() + "." + Powers.branch(n)), com.ohm.progress.Caminho.price(n));
    }

    private int weapon(GuiGraphics g, Entry e, int y) {
        Arms.Profile a = e.arm();
        String t = "ohm.guia.armas." + a.guide(), key = com.ohm.client.OhmClient.TECHNIQUE.getTranslatedKeyMessage().getString();
        boolean magic = a.art().energy() > 0;
        y = para(g, Subtitles.keyed(t + (e.kind() == Kind.APOIO ? ".apoio" : e.kind() == Kind.FORMA ? ".poder" : ".tecnica")), dx, y, dw, INK) + 4;
        Component press = e.kind() == Kind.APOIO ? QuickSwap.SUPPORT.getTranslatedKeyMessage() : e.kind() == Kind.FORMA ? Component.translatable("ohm.atlas.segurar", key) : Component.literal(key);
        y = part(g, "ohm.poder.gesto", press, y, INK);
        Component cost = e.kind() == Kind.APOIO ? magic ? Component.translatable("ohm.guia.armas.custo.apoio.energia", com.ohm.combat.Spells.AID) : Component.translatable("ohm.guia.armas.custo.vigor", (int) a.costs().aid())
                : e.kind() == Kind.FORMA ? Component.translatable("ohm.guia.armas.custo.energia", com.ohm.combat.Energy.CHANNEL)
                : a.charges() ? Component.translatable("ohm.guia.armas.custo.carga") : magic ? Component.translatable("ohm.guia.armas.custo.magia", a.art().energy()) : Component.translatable("ohm.guia.armas.custo.vigor", (int) a.costs().art());
        y = para(g, cost, dx, y, dw, MUTED);
        if (e.kind() != Kind.APOIO && a.costs().cool() > 0) y = para(g, Component.translatable("ohm.guia.armas.espera", secs(a.costs().cool()).replace(" s", "")), dx, y, dw, MUTED);
        if (e.kind() == Kind.APOIO) y = para(g, Component.translatable("ohm.atlas.alcance", String.format("%.1f", a.aid().reach())), dx, y, dw, MUTED);
        y += 4;
        if (e.kind() != Kind.APOIO && e.kind() != Kind.FORMA && com.ohm.combat.Encore.times(a) != null) { // 0.10.33: o segundo tempo do G
            String v = com.ohm.combat.Encore.key(a);
            y = para(g, Component.translatable("ohm.guia.armas.virada", key, Component.translatable(v)), dx, y, dw, JADE) + 1;
            y = para(g, Subtitles.keyed(v + ".texto"), dx, y, dw, INK) + 4;
        }
        if (brief()) return y;
        if (e.kind() != Kind.APOIO && I18n.exists(t + ".limite")) y = part(g, "ohm.poder.falha", Subtitles.keyed(t + ".limite"), y, CORAL);
        Node.Tree tree = Node.Tree.of(a.family()); // as maestrias que mudam esta técnica
        if (tree != null && e.kind() != Kind.APOIO) {
            g.drawString(font, Component.translatable("ohm.guia.armas.maestria"), dx, y, JADE, false);
            y += 11;
            for (Node n : tree.nodes()) if (!n.free()) y = para(g, Component.literal(ClientGuild.mastery().has(n) ? "\u25C6 " : "\u25C7 ").append(Component.translatable("ohm.no." + n.key)).append(": ").append(Subtitles.keyed("ohm.no." + n.key + ".depois")), dx, y, dw, ClientGuild.mastery().has(n) ? INK : DIM) + 1;
        }
        return y;
    }

    private int node(GuiGraphics g, Node n, int y) {
        String t = "ohm.no." + n.key;
        y = para(g, Subtitles.keyed(t + ".faz"), dx, y, dw, INK) + 4;
        y = part(g, "ohm.poder.gesto", Subtitles.keyed(t + ".como"), y, INK);
        y = part(g, "ohm.atlas.antes", Subtitles.keyed(t + ".antes"), y, MUTED);
        y = part(g, "ohm.atlas.depois", Subtitles.keyed(t + ".depois"), y, INK);
        if (!n.requires.isEmpty()) y = part(g, "ohm.atlas.requisito", Component.literal(String.join(n.any() ? " / " : " + ", n.requires.stream().map(r -> I18n.get("ohm.no." + r.key)).toList())), y, MUTED);
        if (n.rival() != null) y = part(g, "ohm.atlas.exclui", Component.translatable("ohm.no." + n.rival().key), y, CORAL);
        return y;
    }

    private int pact(GuiGraphics g, Entry e, int y) {
        y = para(g, Subtitles.keyed("ohm.atlas.pacto." + e.k()), dx, y, dw, INK) + 4;
        y = part(g, "ohm.poder.gesto", Component.translatable("ohm.atlas.pacto.abre", PowerMark.skill(e.power(), Codex.opener(e.k()))), y, INK);
        return para(g, Component.translatable("ohm.atlas.pacto.eco"), dx, y, dw, MUTED);
    }

    /** Favoritas deste computador, em config/ohm-favoritas.txt: um nome por linha. */
    private static final class Stars {
        private static java.util.Set<String> all;
        private static java.nio.file.Path file() { return net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("ohm-favoritas.txt"); }
        static boolean has(String id) {
            if (all == null) {
                all = new java.util.TreeSet<>();
                try { if (java.nio.file.Files.exists(file())) all.addAll(java.nio.file.Files.readAllLines(file())); } catch (java.io.IOException x) { com.ohm.OhmMod.LOGGER.warn("[OHM] favoritas não lidas: {}", x.toString()); }
            }
            return all.contains(id);
        }
        static void flip(String id) {
            if (!has(id)) all.add(id); else all.remove(id);
            try { java.nio.file.Files.write(file(), all); } catch (java.io.IOException x) { com.ohm.OhmMod.LOGGER.warn("[OHM] favoritas não gravadas: {}", x.toString()); }
        }
    }
}
