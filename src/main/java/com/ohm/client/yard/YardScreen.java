package com.ohm.client.yard;

import com.ohm.campaign.JourneyData;
import com.ohm.client.ClientGuild;
import com.ohm.client.ClientState;
import com.ohm.client.hud.LessonScreen;
import com.ohm.client.hud.Subtitles;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Plate;
import com.ohm.entity.Devorador;
import com.ohm.registry.OhmEntities;
import com.ohm.yard.Arena;
import com.ohm.yard.Yard;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

/**
 * Pátio da Lanterna: Aprender (um golpe por vez), Duelo (a luta de verdade) e Montar encontro (Arena do Criador, 0.9.1).
 * Garrick abre esta tela; dentro do pátio ela volta na tecla do guia. Só aparecem as opções que mudam o exercício.
 */
public final class YardScreen extends Folio {
    private static final List<Yard.Mode> LEARN = List.of(Yard.Mode.DUMMY, Yard.Mode.BLUE, Yard.Mode.RED, Yard.Mode.APOIO),
            DUEL = List.of(Yard.Mode.PAIR, Yard.Mode.BOSS_FULL, Yard.Mode.BOSS_P1, Yard.Mode.BOSS_P2, Yard.Mode.BOSS_P3, Yard.Mode.LANTERN, Yard.Mode.POSTURE, Yard.Mode.SURVIVE);
    private static final String[] TABS = {"aprender", "duelo", "encontro"};
    /** Golpes do Devorador que o pátio sabe repetir, na ordem do número do golpe (1 a 5). */
    private static final int REPEATS = 6;
    private static int tab;
    private static Yard.Mode mode = Yard.Mode.BLUE;
    private static int plate, pace = 1, repeat;
    private static boolean loan = true, lessons;
    private static Arena.Setup setup = Arena.Setup.FIRST;
    private static int blow;
    private int rx, rw, oy, column;
    private LivingEntity portrait;

    public YardScreen() { super(Component.translatable("ohm.patio.titulo"), null, 420, 240); }

    /** Dentro do pátio o exercício espera enquanto a tela está aberta (mundo de um jogador). */
    @Override public boolean isPauseScreen() { return ClientGuild.inYard(); }

    public static void use(Yard.Spec s) {
        if (s == null || s.mode().trial()) return;
        pace = s.pace();
        loan = s.loan();
        lessons = s.lessons();
        if (s.mode() == Yard.Mode.ARENA) {
            tab = 2;
            setup = s.setup();
            blow = s.repeat();
            return;
        }
        tab = LEARN.contains(s.mode()) ? 0 : 1;
        mode = s.mode();
        plate = s.plate();
        repeat = s.repeat();
    }

    private static boolean creator() { return ClientGuild.guild().getBoolean("criador"); }
    private static boolean open() { return ClientGuild.q2() >= 2; }
    /** Antes de a prova abrir o pátio só existem a lição e a própria prova: a tela vira um menu de pausa delas. */
    private static boolean guided() { return !open() && !creator(); }
    private static Yard.Mode running() { return Yard.Mode.values()[Math.floorMod(ClientGuild.yard().getInt("modo"), Yard.Mode.values().length)]; }

    private static boolean met(Arena.Creature c) {
        JourneyData j = ClientState.journey();
        return creator() || switch (c) {
            case BONECO -> true;
            case SILEX -> j.crawlerResolved();
            case DEVORADOR -> j.has(JourneyData.F_BOSS_DEFEATED);
            case JAVALI -> ClientGuild.guild().getBoolean("javali");
        };
    }

    @Override
    protected void init() {
        super.init();
        portrait = null;
        if (guided()) { lesson(); return; }
        if (!open()) tab = 2;
        int tw = (w - 16 - 8) / 3;
        for (int i = 0; i < 3; i++) {
            int k = i;
            Plate p = plate(left + 8 + i * (tw + 4), top + 28, tw, 15, "ohm.patio.aba." + TABS[i], () -> { tab = k; rebuildWidgets(); }).chosen(tab == i);
            p.active = i == 2 || open();
        }
        int lw = Math.min(150, w * 2 / 5);
        rx = left + lw + 18;
        rw = left + w - 10 - rx;
        if (tab == 2) arena(lw);
        else drill(lw);
    }

    private void lesson() {
        rx = left + 14;
        rw = w - 28;
        boolean support = running() == Yard.Mode.APOIO;
        int n = support ? 3 : 2;
        foot(0, n, support ? "ohm.patio.apoio.repetir" : "ohm.patio.repetir", () -> send("patio_repetir", 0));
        if (support) foot(1, n, ClientGuild.q2() == 0 ? "ohm.patio.apoio.prova" : "ohm.patio.apoio.pular", () -> send("patio_seguir", 0));
        foot(n - 1, n, "ohm.patio.sair", () -> send("patio_sair", 0));
    }

    private void send(String action, int arg) {
        ClientGuild.ask(action, arg);
        minecraft.setScreen(null);
    }

    // ------------------------------------------------------------------ aprender e duelo
    private void drill(int lw) {
        boolean boss = ClientState.journey().has(JourneyData.F_BOSS_DEFEATED);
        List<Yard.Mode> shown = (tab == 0 ? LEARN : DUEL).stream().filter(m -> boss || !m.boss()).toList();
        if (!shown.contains(mode)) { mode = shown.get(tab == 0 ? 1 : 0); repeat = 0; }
        int row = Math.min(17, (h - 50 - 32) / shown.size()), y = top + 50;
        for (Yard.Mode m : shown) {
            plate(left + 8, y, lw, row - 1, "ohm.patio.modo." + m.id(), () -> { mode = m; if (!m.boss()) repeat = 0; rebuildWidgets(); }).left().chosen(m == mode);
            y += row;
        }
        int options = mode.boss() ? 4 : 2;
        oy = top + h - 28 - options * 18;
        int o = oy;
        if (mode == Yard.Mode.DUMMY) o = option(o, "ohm.patio.armadura." + plate, () -> plate = (plate + 1) % 3);
        if (mode.boss()) {
            o = option(o, "ohm.patio.golpe." + repeat, () -> repeat = (repeat + 1) % REPEATS);
            o = option(o, "ohm.patio.ritmo." + pace, () -> pace = (pace + 1) % 3);
        }
        o = option(o, arms(), () -> loan = !loan);
        if (mode != Yard.Mode.DUMMY) option(o, cards(), () -> lessons = !lessons);
        boolean in = ClientGuild.inYard();
        int n = in ? 4 : 3;
        foot(0, n, in ? "ohm.patio.trocar" : "ohm.patio.comecar", () -> send("patio", new Yard.Spec(mode, plate, pace, repeat, loan, lessons).pack()));
        if (in) foot(1, n, "ohm.patio.repetir", () -> send("patio_repetir", 0));
        foot(in ? 2 : 1, n, "ohm.patio.sinais", () -> minecraft.setScreen(LessonScreen.review(this)));
        foot(in ? 3 : 2, n, in ? "ohm.patio.sair" : "ohm.patio.fechar", this::quit);
    }

    private void quit() {
        if (ClientGuild.inYard()) ClientGuild.ask("patio_sair", 0);
        minecraft.setScreen(null);
    }

    private static String arms() { return loan ? "ohm.patio.arma.emprestada" : "ohm.patio.arma.minha"; }
    private static String cards() { return lessons ? "ohm.patio.licao.sim" : "ohm.patio.licao.nao"; }

    private int option(int y, String key, Runnable r) {
        plate(rx, y, rw, 16, key, () -> { r.run(); rebuildWidgets(); }).left();
        return y + 18;
    }

    // ------------------------------------------------------------------ montar encontro
    private void arena(int lw) {
        if (!met(setup.creature())) setup = pick(Arena.Creature.BONECO);
        blow = Math.min(blow, setup.creature().attacks);
        int total = Arena.Creature.values().length + Arena.FUTURE.length, row = Math.min(16, (h - 50 - 32) / total), y = top + 50;
        for (Arena.Creature c : Arena.Creature.values()) {
            Plate p = plate(left + 8, y, lw, row - 1, "ohm.arena.criatura." + c.id(), () -> { setup = pick(c); blow = 0; rebuildWidgets(); }).left().chosen(c == setup.creature());
            if (!met(c)) dim(p, "ohm.arena.nao_vista");
            y += row;
        }
        for (String f : Arena.FUTURE) { // previstas: identificadas, sem botão que não faz nada
            dim(plate(left + 8, y, lw, row - 1, "ohm.arena.criatura." + f, () -> { }).left(), "ohm.arena.preparo");
            y += row;
        }
        Arena.Creature c = setup.creature();
        column = 0;
        int rows = (3 + (c.attacks > 0 ? 1 : 0) + (c.phases > 1 ? 2 : 0) + (c.max > 1 ? 1 : 0) + (creator() ? 3 : 0) + 1) / 2;
        oy = top + h - 28 - rows * 17;
        pair("ohm.arena.terreno." + setup.terrain().id(), () -> {
            Arena.Terrain[] ts = Arena.Terrain.values();
            int next = (setup.terrain().ordinal() + 1) % ts.length;
            if (c == Arena.Creature.DEVORADOR && ts[next] == Arena.Terrain.PISO) next = (next + 1) % ts.length;
            change(setup.count(), ts[next], setup.phase(), setup.passive(), setup.immune(), setup.posture());
        });
        if (c.max > 1) pair("ohm.arena.quantos." + setup.count(), () -> change(setup.count() % c.max + 1, setup.terrain(), 0, setup.passive(), setup.immune(), setup.posture()));
        if (c.attacks > 0) pair(blowKey(), () -> blow = (blow + 1) % (c.attacks + 1));
        if (c.phases > 1) {
            pair("ohm.arena.fase." + setup.phase(), () -> change(1, setup.terrain(), (setup.phase() + 1) % (c.phases + 1), setup.passive(), setup.immune(), setup.posture()));
            pair("ohm.patio.ritmo." + pace, () -> pace = (pace + 1) % 3);
        }
        pair(arms(), () -> loan = !loan);
        pair(cards(), () -> lessons = !lessons);
        if (creator()) {
            pair(setup.passive() ? "ohm.arena.passivo.sim" : "ohm.arena.passivo.nao", () -> change(setup.count(), setup.terrain(), setup.phase(), !setup.passive(), setup.immune(), setup.posture()));
            pair(setup.immune() ? "ohm.arena.imune.sim" : "ohm.arena.imune.nao", () -> change(setup.count(), setup.terrain(), setup.phase(), setup.passive(), !setup.immune(), setup.posture()));
            pair("ohm.arena.postura." + setup.posture(), () -> change(setup.count(), setup.terrain(), setup.phase(), setup.passive(), setup.immune(), (setup.posture() + 1) % 3));
        }
        boolean in = ClientGuild.inYard();
        int n = in ? 5 : 3;
        foot(0, n, "ohm.arena.invocar", () -> send("patio", new Yard.Spec(Yard.Mode.ARENA, 0, pace, blow, loan, lessons, setup.pack()).pack()));
        if (in) {
            foot(1, n, "ohm.patio.repetir", () -> send("patio_repetir", 0));
            foot(2, n, "ohm.arena.limpar", () -> send("patio_limpar", 0));
        }
        foot(in ? 3 : 1, n, "ohm.patio.sinais", () -> minecraft.setScreen(LessonScreen.review(this)));
        foot(in ? 4 : 2, n, in ? "ohm.patio.sair" : "ohm.patio.fechar", this::quit);
        portrait = body(c);
    }

    private static Arena.Setup pick(Arena.Creature c) {
        return new Arena.Setup(c, 1, setup.terrain(), 0, creator() && setup.passive(), creator() && setup.immune(), creator() ? setup.posture() : 0).fit();
    }

    private static void change(int count, Arena.Terrain t, int phase, boolean passive, boolean immune, int posture) {
        setup = new Arena.Setup(setup.creature(), count, t, phase, passive, immune, posture).fit();
    }

    private static String blowKey() {
        if (blow == 0) return "ohm.arena.golpe.livre";
        return setup.creature() == Arena.Creature.DEVORADOR ? "ohm.patio.golpe." + blow : "ohm.arena.golpe." + setup.creature().id() + "." + blow;
    }

    private void dim(Plate p, String why) {
        p.active = false;
        p.setMessage(Component.empty().append(p.getMessage()).append(" (").append(Component.translatable(why)).append(")"));
    }

    /** Opções em duas colunas: a lista cabe mesmo com a interface grande. */
    private void pair(String key, Runnable r) {
        int cw = (rw - 4) / 2;
        plate(rx + (column & 1) * (cw + 4), oy + (column >> 1) * 17, cw, 15, key, () -> { r.run(); rebuildWidgets(); }).left();
        column++;
    }

    private LivingEntity body(Arena.Creature c) {
        if (minecraft.level == null) return null;
        LivingEntity e = switch (c) {
            case BONECO -> OhmEntities.BONECO.get().create(minecraft.level);
            case SILEX -> OhmEntities.RASTEJANTE.get().create(minecraft.level);
            case JAVALI -> OhmEntities.JAVALI.get().create(minecraft.level);
            case DEVORADOR -> OhmEntities.DEVORADOR.get().create(minecraft.level);
        };
        if (e instanceof Devorador d) d.asMemory(BlockPos.ZERO, 0, 0, 1); // de pé, sem a cena de entrada
        if (e != null) { e.setYRot(0); e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = 0; }
        return e;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        if (guided()) {
            Yard.Mode m = running();
            int y = para(g, Component.translatable("ohm.patio.modo." + m.id()), rx, top + 36, rw, GOLD) + 4;
            if (m == Yard.Mode.APOIO) y = para(g, Subtitles.keyed("ohm.patio.apoio.passo." + ClientGuild.yard().getInt("passo")), rx, y, rw, INK) + 6;
            else y = para(g, Component.translatable("ohm.fala.garrick.prova.3"), rx, y, rw, INK) + 6;
            para(g, Component.translatable("ohm.patio.regra"), rx, y, rw, DIM);
            return;
        }
        if (tab == 2) { summary(g); return; }
        int y = para(g, Component.translatable("ohm.patio.aba." + TABS[tab] + ".desc"), rx, top + 50, rw, DIM) + 3;
        y = para(g, Component.translatable("ohm.patio.modo." + mode.id()), rx, y, rw, GOLD) + 3;
        g.enableScissor(rx, y, rx + rw, oy - 4);
        y = para(g, Component.translatable("ohm.patio.modo." + mode.id() + ".desc"), rx, y, rw, INK) + 4;
        para(g, Component.translatable("ohm.patio.regra"), rx, y, rw, DIM);
        g.disableScissor();
    }

    /** Retrato, sinais da criatura e o resumo do que vai começar. */
    private void summary(GuiGraphics g) {
        int a = top + 48, b = oy - 4, pw = Math.min(74, rw / 3), px = rx + rw - pw;
        g.fill(px, a, px + pw, b, 0x90080A10);
        g.renderOutline(px, a, pw, b - a, RULE);
        if (portrait != null && b - a > 24) {
            float size = Math.min((b - a - 10) / portrait.getBbHeight(), (pw - 12) / (portrait.getBbWidth() * 1.5f));
            g.enableScissor(px + 1, a + 1, px + pw - 1, b - 1);
            InventoryScreen.renderEntityInInventory(g, px + pw / 2f, b - 6, size, new Vector3f(), new Quaternionf().rotationXYZ(0.2f, (float) Math.toRadians(35), (float) Math.PI), null, portrait);
            g.disableScissor();
        }
        int tw = rw - pw - 6;
        g.enableScissor(rx, a, rx + tw, b);
        int y = para(g, Component.translatable("ohm.arena.nota." + setup.creature().id()), rx, a + 2, tw, INK) + 4;
        if (creator()) y = para(g, Component.translatable("ohm.arena.modo_criador"), rx, y, tw, VIOLET) + 2;
        MutableComponent line = Component.empty().append(setup.count() + " \u00D7 ").append(Component.translatable("ohm.arena.criatura." + setup.creature().id()))
                .append(" \u00B7 ").append(Component.translatable("ohm.arena.terreno." + setup.terrain().id()));
        para(g, line, rx, y, tw, MUTED);
        g.disableScissor();
    }
}
