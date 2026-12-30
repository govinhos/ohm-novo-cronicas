package com.ohm.client.yard;

import com.ohm.campaign.JourneyData;
import com.ohm.client.AethrKeys;
import com.ohm.client.ClientGuild;
import com.ohm.client.ClientState;
import com.ohm.client.hud.LessonScreen;
import com.ohm.client.hud.Subtitles;
import com.ohm.client.creation.Looks;
import com.ohm.client.ui.Figure;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Plate;
import com.ohm.client.ui.PowerMark;
import com.ohm.combat.Powers;
import com.ohm.item.LancaPatrulha;
import com.ohm.net.Payloads;
import com.ohm.profile.Catalog;
import com.ohm.profile.OhmProfile;
import com.ohm.profile.Race;
import com.ohm.yard.Arena;
import com.ohm.yard.Arsenal;
import com.ohm.yard.Lab;
import com.ohm.yard.Yard;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Arena de testes (0.10.48, orientação 067): as mesmas abas em todas as páginas. No Início, quem luta à esquerda, contra quem à direita e,
 * no meio, a Manifestação com a árvore de habilidades. Custos e modos ficam em Ajustes. Os exercícios do Pátio não aparecem no mundo da Arena.
 *
 * Pátio da Lanterna: Aprender (um golpe por vez), Duelo (a luta de verdade) e Montar encontro (Arena do Criador, 0.9.1).
 * Garrick abre esta tela; dentro do pátio ela volta na tecla do guia. Só aparecem as opções que mudam o exercício.
 */
public final class YardScreen extends Folio {
    private static final List<Yard.Mode> LEARN = List.of(Yard.Mode.DUMMY, Yard.Mode.BLUE, Yard.Mode.RED, Yard.Mode.APOIO),
            DUEL = List.of(Yard.Mode.PAIR, Yard.Mode.BOSS_FULL, Yard.Mode.BOSS_P1, Yard.Mode.BOSS_P2, Yard.Mode.BOSS_P3, Yard.Mode.LANTERN, Yard.Mode.POSTURE, Yard.Mode.SURVIVE);
    private static final int HOME = -1, SETTINGS = 5, TREE = 9;
    private static final String[] TABS = {"aprender", "duelo", "encontro", "arsenal", "corpo", "ajustes"};
    /** Golpes do Devorador que o pátio sabe repetir, na ordem do número do golpe (1 a 5). */
    private static final int REPEATS = 13;
    private static int tab;
    /** Página inicial já mostrada nesta sessão do jogo: daí em diante a tecla reabre a última seção. */
    private static boolean welcomed;
    /** Poder marcado antes de entrar na sala; lá dentro vale o que o servidor disse. */
    private static Powers.Power wish = Powers.Power.AETHR;
    private static boolean why;
    private static Yard.Mode mode = Yard.Mode.BLUE;
    private static int plate, pace = 1, repeat;
    private static boolean loan = true, lessons;
    private static Arena.Setup setup = Arena.Setup.FIRST;
    private static int blow;
    private int rx, rw, oy, column;
    private LivingEntity portrait;

    public YardScreen() { super(Component.translatable(creator() ? "ohm.lab.titulo" : "ohm.patio.titulo"), null, creator() ? 460 : 420, creator() ? 254 : 240); }

    /** Dentro do pátio o exercício espera enquanto a tela está aberta (mundo de um jogador). */
    @Override public boolean isPauseScreen() { return ClientGuild.inYard() && System.currentTimeMillis() > waiting; }

    public static void use(Yard.Spec s) {
        if (s == null || s.mode().trial()) return;
        pace = s.pace();
        loan = s.loan();
        lessons = s.lessons();
        if (s.mode() == Yard.Mode.ARENA) {
            if (tab != HOME) tab = 2;
            setup = s.setup();
            blow = s.repeat();
            return;
        }
        if (tab != HOME) tab = LEARN.contains(s.mode()) ? 0 : 1; // na Arena do criador a página inicial fica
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
        return creator() || c == Arena.Creature.BONECO || c.species() != null && com.ohm.creature.Bestiary.trains(ClientGuild.bestiary(), c.species());
    }

    @Override
    protected void init() {
        super.init();
        portrait = null;
        if (guided()) { lesson(); return; }
        if (creator() && !welcomed) { welcomed = true; tab = HOME; }
        if (!open() && tab >= 0 && tab < 2 || (tab >= 3 || tab == HOME) && !creator() || tab == 4 && !ClientGuild.inYard()) tab = creator() ? HOME : 2;
        if (testWorld() && (tab == 0 || tab == 1)) tab = HOME;
        icons.clear();
        colors.clear();
        int[] cells = !creator() ? new int[] {0, 1, 2} : testWorld() ? new int[] {HOME, TREE, 2, 3, 4, SETTINGS} : new int[] {HOME, TREE, 0, 2, 3, 4, SETTINGS};
        int tabs = cells.length, tw = (w - 16 - (tabs - 1) * 4) / tabs;
        for (int i = 0; i < tabs; i++) {
            int k = cells[i];
            boolean on = tab == k || creator() && k == 0 && tab == 1;
            String name = k == HOME ? "ohm.lab.inicio" : k == TREE ? "ohm.lab.aba.arvore" : creator() ? k == 0 ? "ohm.lab.exercicios" : "ohm.lab.aba." + TABS[k] : "ohm.patio.aba." + TABS[k];
            Plate p = plate(left + 8 + i * (tw + 4), top + 28, tw, 15, name, k == TREE ? () -> branches(-1) : () -> go(k)).chosen(on);
            if (creator()) p.tab();
            p.active = k == HOME || k == TREE || (k == 4 ? ClientGuild.inYard() : k >= 2 || open());
        }
        if (tab == HOME) { home(); return; }
        if (tab == SETTINGS) { settings(); return; }
        int lw = Math.min(150, w * 2 / 5);
        rx = left + lw + 18;
        rw = left + w - 10 - rx;
        if (tab == 4) body();
        else if (tab == 3) arsenal();
        else if (tab == 2) arena(lw);
        else drill(lw);
    }

    // ------------------------------------------------------------------ tela inicial da Arena (0.10.5)
    private static Powers.Power power() { return ClientGuild.inYard() && AethrKeys.on() ? AethrKeys.power() : wish; }
    /** Pedido que muda a sala com a tela aberta: a pausa espera a resposta do servidor. */
    private static void live(String action, int arg) {
        waiting = System.currentTimeMillis() + 700;
        ClientGuild.ask(action, arg);
    }
    private void go(int to) { tab = to; rebuildWidgets(); }

    /** A árvore de habilidades; o Avesso não tem uma, e mostra a lista dele. */
    private void branches(int k) { minecraft.setScreen(power().secret() ? k < 0 ? new AtlasScreen(this) : AtlasScreen.at(this, power(), k) : TrailScreen.at(this, power(), k)); }

    private static net.minecraft.client.gui.components.Tooltip tip(String key) { return net.minecraft.client.gui.components.Tooltip.create(Component.translatable(key)); }

    // Início: três colunas. Os lados são retratos; o meio é a Manifestação.
    private int side, midX, midW, areaA, areaB, cards, cardH, phrase, treeY, treeH, skills, skillH;

    private void home() {
        portrait = Figure.of(setup.creature());
        areaA = top + 49;
        areaB = top + h - 30;
        side = Math.max(62, Math.min(108, w * 23 / 100));
        midX = left + 8 + side + 8;
        midW = w - 32 - 2 * side;
        int room = areaB - areaA;
        boolean tight = room < 150;
        plate(left + 8, areaB - 16, side, 16, "ohm.lab.trocar_equipamento", () -> go(3));
        plate(left + w - 8 - side, areaB - 16, side, 16, "ohm.lab.trocar_inimigo", () -> go(2));
        Powers.Power now = power();
        cards = areaA + 11;
        cardH = tight ? 24 : 36;
        int n = Powers.Power.values().length, cw = (midW - (n - 1) * 3) / n;
        for (Powers.Power p : Powers.Power.values()) {
            Plate b = plate(midX + p.ordinal() * (cw + 3), cards, cw, cardH, "", () -> {
                wish = p;
                if (ClientGuild.inYard()) live("manifestacao", p.ordinal());
                rebuildWidgets();
            }).chosen(p == now);
            b.setMessage(Component.empty());
            b.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.empty().append(PowerMark.name(p)).append(": ").append(Component.translatable("ohm.poder." + p.id() + ".frase"))));
        }
        phrase = cards + cardH + 4;
        treeY = phrase + (tight ? 11 : 23);
        treeH = tight ? 18 : 24;
        // A árvore: o maior botão da página, sempre à vista.
        int points = AethrKeys.on() && AethrKeys.power() == now && !FreeScreen.on() ? AethrKeys.points() : 0;
        Plate tree = plate(midX, treeY, midW, treeH, "", () -> branches(-1)).main();
        Component key = ClientGuild.treeKey();
        tree.setMessage(now.secret() ? Component.translatable("ohm.lab.avesso_lista") : points > 0 ? Component.translatable("ohm.lab.arvore.pontos", key, points) : Component.translatable("ohm.lab.arvore", key));
        tree.setTooltip(tip("ohm.lab.arvore.desc"));
        skills = treeY + treeH + 5;
        skillH = Math.max(18, Math.min(34, areaB - 16 - 5 - skills));
        int sw = (midW - 12) / 5;
        for (int i = 0; i < AethrKeys.KEYS.length; i++) {
            int k = skill(i);
            Plate b = plate(midX + i * (sw + 3), skills, sw, skillH, "", () -> branches(k));
            b.setMessage(Component.empty());
            b.setTooltip(net.minecraft.client.gui.components.Tooltip.create(k < 0 ? Component.translatable("ohm.lab.tecla_vazia") : Component.empty().append(PowerMark.skill(now, k)).append(": ").append(Component.translatable("ohm.poder." + now.id() + "." + (k + 1) + ".faz"))));
            b.active = now != Powers.Power.NENHUMA;
        }
        plate(midX, areaB - 16, midW, 16, FreeScreen.on() ? "ohm.lab.modo.tudo" : ClientGuild.lab(Lab.SIM) ? "ohm.lab.modo.simulacao" : "ohm.lab.modo.livre", () -> go(SETTINGS));
        Plate fight = foot(0, 3, "ohm.lab.lutar", this::invoke).main();
        Plate trial = foot(1, 3, "", () -> send("poder_provar", (now == Powers.Power.NENHUMA ? Powers.Power.AETHR : now).ordinal()));
        trial.setMessage(Component.translatable("ohm.lab.experimentar", PowerMark.name(now == Powers.Power.NENHUMA ? Powers.Power.AETHR : now)));
        trial.setTooltip(tip("ohm.lab.experimentar.desc"));
        foot(2, 3, quitKey(), YardScreen::quit);
        setInitialFocus(fight);
    }

    /** O que está na tecla {@code i}: o que o servidor disse ou, antes de entrar, a escolha de fábrica. */
    private static int skill(int i) {
        Powers.Power now = power();
        if (AethrKeys.on() && ClientGuild.inYard()) return AethrKeys.slot(i);
        if (now == Powers.Power.NENHUMA || now.secret()) return -1;
        int[] first = com.ohm.progress.Caminho.first(now);
        return i < first.length ? first[i] : -1;
    }

    // Ajustes: custos à esquerda, modo e consultas à direita.
    private int setW;
    private void settings() {
        boolean in = ClientGuild.inLab(), sim = ClientGuild.lab(Lab.SIM), free = FreeScreen.on();
        int row = Math.min(20, (h - 30 - 62) / 6), y = top + 62, x = left + 10;
        setW = (w - 28) / 2;
        String[] names = {"mana", "vigor", "reserva", "recarga"};
        for (int i = 0; i < 4; i++) {
            int bit = 1 << i;
            boolean on = ClientGuild.lab(bit) && !sim;
            Plate b = plate(x, y + i * row, setW, row - 3, "ohm.lab." + names[i] + (on ? ".livre" : ".normal"), () -> live("bancada", bit)).left().chosen(on);
            b.setTooltip(tip("ohm.lab." + names[i] + ".desc"));
            b.active = in && !sim && !free;
        }
        Plate model = plate(x, y + 4 * row, setW, row - 3, ClientGuild.lab(Lab.MODEL_B) ? "ohm.lab.modelo.b" : "ohm.lab.modelo.a", () -> live("bancada", Lab.MODEL_B)).left();
        model.setTooltip(tip("ohm.lab.modelo.desc"));
        model.active = in;
        int rx = x + setW + 8;
        Plate all = plate(rx, y, setW, row - 3, free ? "ohm.livre.desligar" : "ohm.livre.ligar", () -> live("tudo_livre", 0)).left().chosen(free);
        all.setTooltip(tip("ohm.livre.desc"));
        plate(rx, y + row, setW, row - 3, sim ? "ohm.lab.para_livre" : "ohm.lab.para_simulacao", () -> live("bancada", Lab.SIM)).left().chosen(sim).active = in && !free;
        plate(rx, y + 2 * row, setW, row - 3, "ohm.atlas.abrir", () -> minecraft.setScreen(new AtlasScreen(this))).left().setTooltip(tip("ohm.atlas.abrir.desc"));
        int half = (setW - 4) / 2;
        plate(rx, y + 3 * row, half, row - 3, "ohm.lab.habilidades", () -> tree(true)).left().active = in;
        plate(rx + half + 4, y + 3 * row, half, row - 3, "ohm.lab.maestrias", () -> tree(false)).left().active = in;
        boolean photon = com.ohm.client.vfx.Vfx.installed();
        var shown = com.ohm.client.vfx.Vfx.look();
        plate(rx, y + 4 * row, setW, row - 3, !photon ? "ohm.efeitos.sem" : shown == com.ohm.client.vfx.Vfx.Look.NORMAL ? "ohm.efeitos.abrir" : "ohm.efeitos.abrir." + shown.id(), () -> minecraft.setScreen(new EffectsScreen(this)))
                .left().setTooltip(tip(photon ? "ohm.efeitos.abrir.desc" : "ohm.efeitos.sem.desc"));
        foot(0, 3, "ohm.lab.lutar", this::invoke).main();
        foot(1, 3, "ohm.lab.como", () -> minecraft.setScreen(new com.ohm.client.hud.GuideScreen(this)));
        foot(2, 3, quitKey(), YardScreen::quit);
    }

    private void invoke() { send("patio", new Yard.Spec(Yard.Mode.ARENA, 0, pace, blow, loan, lessons, setup.pack()).pack()); ClientGuild.ask("manifestacao_inicial", power().ordinal()); } // o servidor só a aplica se a sala abriu

    private void tree(boolean traveller) { minecraft.setScreen(com.ohm.client.ficha.FichaScreen.techniques(minecraft.player, traveller)); }

    /** Texto encolhido para caber, no meio de {@code cx}. */
    private void fit(GuiGraphics g, Component c, int cx, int y, int room, int color) {
        float k = Math.min(1, room / (float) Math.max(1, font.width(c)));
        g.pose().pushPose();
        g.pose().translate(cx - font.width(c) * k / 2f, y + (1 - k) * 4, 0);
        g.pose().scale(k, k, 1);
        g.drawString(font, c, 0, 0, color, false);
        g.pose().popPose();
    }

    private void homeText(GuiGraphics g) {
        int ex = left + w - 8 - side, end = areaB - 16 - 14;
        g.drawString(font, Component.translatable("ohm.lab.linha.personagem"), left + 8, areaA, GOLD, false);
        g.drawString(font, Component.translatable("ohm.lab.linha.manifestacao"), midX, areaA, GOLD, false);
        g.drawString(font, Component.translatable("ohm.lab.linha.encontro"), ex, areaA, GOLD, false);
        Figure.draw(g, portrait, ex, areaA + 11, side, end - areaA - 11, RULE);
        fit(g, Component.empty().append(setup.count() > 1 ? setup.count() + " \u00D7 " : "").append(Component.translatable("ohm.arena.criatura." + setup.creature().id())), ex + side / 2, end + 3, side, INK);
        int y = phrase;
        for (var line : font.split(Component.translatable("ohm.poder." + power().id() + ".frase"), midW)) { if (y + 9 > treeY) break; g.drawString(font, line, midX, y, MUTED, false); y += 10; }
    }

    /** Por cima das placas: emblemas, ícones das cinco teclas e o viajante. */
    private void homeCards(GuiGraphics g) {
        ItemStack arm = minecraft.player.getMainHandItem();
        fit(g, arm.isEmpty() ? Component.translatable("ohm.lab.sem_arma") : arm.getHoverName(), left + 8 + side / 2, areaB - 16 - 11, side, INK);
        int n = Powers.Power.values().length, cw = (midW - (n - 1) * 3) / n;
        for (Powers.Power p : Powers.Power.values()) {
            int cx = midX + p.ordinal() * (cw + 3) + cw / 2;
            boolean on = p == power();
            PowerMark.emblem(g, p, cx, cards + (cardH - 10) / 2 + 1, on ? 1 : 0.6f);
            fit(g, PowerMark.name(p), cx, cards + cardH - 10, cw - 4, on ? INK : MUTED);
        }
        Powers.Power now = power();
        int sw = (midW - 12) / 5, size = Math.min(20, Math.min(sw - 14, skillH - 2));
        for (int i = 0; i < AethrKeys.KEYS.length; i++) {
            int k = skill(i), x = midX + i * (sw + 3);
            g.drawString(font, AethrKeys.label(i), x + 3, skills + 3, now == Powers.Power.NENHUMA ? DIM : GOLD, false);
            float cx = x + sw / 2f + 3, cy = skills + skillH / 2f;
            if (k >= 0) PowerMark.icon(g, now, k, cx, cy, size, PowerMark.tint(now), 1);
            else if (now != Powers.Power.NENHUMA) g.drawCenteredString(font, "+", Math.round(cx), Math.round(cy) - 4, MUTED);
        }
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
        int row = Math.min(17, (h - 50 - 32) / (shown.size() + 1)), y = top + 50;
        if (creator()) { // Exercícios: as duas listas moram na mesma aba
            plate(left + 8, y, lw / 2 - 1, row - 1, "ohm.patio.aba.aprender", () -> go(0)).chosen(tab == 0);
            plate(left + 9 + lw / 2, y, lw - lw / 2 - 1, row - 1, "ohm.patio.aba.duelo", () -> go(1)).chosen(tab == 1);
            y += row;
        }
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
        foot(in ? 3 : 2, n, quitKey(), YardScreen::quit);
    }

    /** Sair da sala; no mundo da Arena, sair é voltar ao menu principal. */
    static void quit() {
        if (testWorld()) { com.ohm.client.menu.CampaignFlow.toMenu(); return; }
        if (ClientGuild.inYard()) ClientGuild.ask("patio_sair", 0);
        net.minecraft.client.Minecraft.getInstance().setScreen(null);
    }

    static String quitKey() { return testWorld() ? "ohm.arena.menu" : ClientGuild.inYard() ? "ohm.patio.sair" : "ohm.patio.fechar"; }
    private static boolean testWorld() { return ClientGuild.guild().getBoolean("arena"); }

    // ------------------------------------------------------------------ arsenal (0.9.6)
    private record Icon(int x, int y, ItemStack stack) {}
    private final List<Icon> icons = new java.util.ArrayList<>();
    /** Até quando a tela não pausa: o servidor precisa de um instante para entregar a peça pedida. */
    private static long waiting;
    private int wearing;
    private int suitX, suitW;
    /** Primeira linha à mostra nas listas do Arsenal; a roda do mouse anda. */
    private static int shelf;

    /** Chegada ao mundo da Arena: a página inicial, com os poderes à vista. */
    public static void openArena() {
        welcomed = true;
        tab = HOME;
        net.minecraft.client.Minecraft.getInstance().setScreen(new YardScreen());
    }

    private void pick(int code) {
        waiting = System.currentTimeMillis() + 600;
        loan = false; // a arma escolhida é a que vai para o encontro
        ClientGuild.ask("arsenal", code);
    }

    /** Muda quando a mão ou a roupa mudam. */
    private int worn() {
        int k = 1;
        for (EquipmentSlot e : EquipmentSlot.values()) {
            ItemStack s = minecraft.player.getItemBySlot(e);
            k = k * 31 + net.minecraft.world.item.Item.getId(s.getItem()) * 2 + (LancaPatrulha.tipped(s) ? 1 : 0);
        }
        return k;
    }

    @Override
    public void tick() {
        super.tick();
        if ((tab == 3 || tab == 4) && !guided() && worn() != wearing) rebuildWidgets();
    }

    private void arsenal() {
        wearing = worn();
        List<ItemStack> arms = Arsenal.weapons();
        List<Arsenal.Suit> suits = Arsenal.suits();
        int y0 = top + 62, room = top + h - 28 - y0, body = Math.min(96, w / 4), lw = (w - 24 - body) * 2 / 5;
        int row = 19, fit = Math.max(1, room / row), y = y0;
        shelf = Math.max(0, Math.min(shelf, Math.max(arms.size(), suits.size()) - fit)); // 0.9.9: a coleção rola em vez de encolher
        for (int i = Math.min(shelf, Math.max(0, arms.size() - fit)), end = Math.min(arms.size(), i + fit); i < end; i++) {
            int k = i;
            ItemStack s = arms.get(i);
            Plate p = plate(left + 8, y, lw, row - 1, "", () -> pick(k)).left().chosen(Arsenal.same(minecraft.player.getMainHandItem(), s));
            boolean lance = com.ohm.combat.Arms.LANCE.is(s), mine = lance && com.ohm.combat.Arms.LANCE.is(minecraft.player.getMainHandItem());
            p.setMessage(mine ? minecraft.player.getMainHandItem().getHoverName() : s.getHoverName());
            if (lance) p.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable(mine ? "ohm.arsenal.ponta" : "ohm.arsenal.ponta.antes")));
            y += row;
        }
        suitX = left + 8 + lw + 6;
        suitW = left + w - 8 - body - 6 - suitX;
        y = y0;
        for (int i = Math.min(shelf, Math.max(0, suits.size() - fit)), end = Math.min(suits.size(), i + fit); i < end; i++) {
            int k = i, n = suits.get(i).pieces().size(), nw = suitW - n * 19;
            boolean all = true;
            for (int j = 0; j < n; j++) {
                int c = Arsenal.PIECE + i * 8 + j;
                ItemStack s = suits.get(i).pieces().get(j);
                boolean on = Arsenal.worn(minecraft.player, s);
                all &= on;
                int x = suitX + nw + j * 19 + 1;
                plate(x, y, 18, row - 1, "", () -> pick(c)).chosen(on).setMessage(Component.empty());
                icons.add(new Icon(x + 1, y + (row - 17) / 2, s));
            }
            plate(suitX, y, nw, row - 1, "", () -> pick(Arsenal.SUIT + k)).left().chosen(all).setMessage(suits.get(i).title());
            y += row;
        }
        foot(0, 5, "ohm.arsenal.encontro", () -> go(2));
        foot(1, 5, "ohm.arsenal.tecnica", () -> minecraft.setScreen(com.ohm.client.hud.GuideScreen.weapon(this, com.ohm.combat.Arms.of(minecraft.player.getMainHandItem()))));
        foot(2, 5, "ohm.arsenal.tirar", () -> dress(Arsenal.BARE));
        foot(3, 5, "ohm.oficina.titulo", () -> ClientGuild.ask("oficina_abrir", 0));
        foot(4, 5, quitKey(), YardScreen::quit);
    }

    // ------------------------------------------------------------------ corpo (0.9.8)
    private record Color(int x, int y, int h, int argb) {}
    private final List<Color> colors = new java.util.ArrayList<>();
    private static final int[] LOOK = {OhmProfile.FEATURE, OhmProfile.HEIGHT, OhmProfile.BUILD, OhmProfile.PRESENTATION, OhmProfile.SKIN, OhmProfile.EYES, OhmProfile.MARKS,
            OhmProfile.HAIR, OhmProfile.HAIR_COLOR, OhmProfile.BEARD, OhmProfile.CLOTH, OhmProfile.ACCENT, OhmProfile.CLOAK};
    /** Giro do retrato, em graus: arrastar mostra os lados e as costas. */
    private static float turn = 25;
    private int lookX, lookW;

    private OhmProfile look() {
        OhmProfile p = ClientState.profileOf(minecraft.player.getUUID());
        return p == null ? OhmProfile.DEFAULT : p;
    }

    /** A tela e o corpo no mundo mudam na hora; o servidor confere e avisa os outros. */
    private void wear(OhmProfile p) {
        OhmProfile n = p.sanitized().asConfirmed();
        ClientState.profile(minecraft.player.getUUID(), n);
        PacketDistributor.sendToServer(new Payloads.SaveProfile(n));
        rebuildWidgets();
    }

    /** Pedido de roupa: não mexe na escolha entre arma emprestada e própria. */
    private void dress(int code) {
        waiting = System.currentTimeMillis() + 600;
        ClientGuild.ask("arsenal", code);
    }

    private void body() {
        wearing = worn();
        OhmProfile p = look();
        int y0 = top + 61, room = top + h - 28 - y0, frame = Math.min(96, w / 4), lw = (w - 24 - frame) / 3;
        Race[] races = Race.values();
        int row = Math.min(16, room / races.length), y = y0;
        for (Race r : races) {
            plate(left + 8, y, lw, row - 1, r.key(), () -> wear(Looks.pick(look(), OhmProfile.RACE, r.ordinal()))).left().chosen(r == p.race());
            y += row;
        }
        lookX = left + 8 + lw + 6;
        lookW = left + w - 8 - frame - 6 - lookX;
        row = Math.min(16, room / LOOK.length);
        y = y0;
        for (int idx : LOOK) {
            int n = Catalog.optionCount(idx, p.race()), color = Looks.swatch(p, idx);
            MutableComponent text = Component.translatable(Looks.fieldKey(idx)).append(": ");
            if (color != 0) text.append(p.get(idx) + 1 + "/" + n);
            else text.append(Component.translatable(Looks.valueKey(idx, p.get(idx), p.race())));
            plate(lookX, y, 13, row - 1, "", () -> wear(Looks.step(look(), idx, -1))).setMessage(Component.literal("<"));
            Plate value = plate(lookX + 14, y, lookW - 28, row - 1, "", () -> wear(Looks.step(look(), idx, 1))).left();
            value.setMessage(text);
            Plate next = plate(lookX + lookW - 13, y, 13, row - 1, "", () -> wear(Looks.step(look(), idx, 1)));
            next.setMessage(Component.literal(">"));
            if (color != 0) colors.add(new Color(lookX + lookW - 32, y + 2, row - 5, color));
            y += row;
        }
        foot(0, 4, "ohm.corpo.conjunto", this::nextSuit);
        foot(1, 4, "ohm.arsenal.tirar", () -> dress(Arsenal.BARE));
        foot(2, 4, "ohm.corpo.sortear", () -> wear(Looks.random(look(), RandomSource.create(), false)));
        foot(3, 4, quitKey(), YardScreen::quit);
    }

    /** Veste o conjunto depois do que está no corpo; sem nenhum inteiro, começa do primeiro. */
    private void nextSuit() {
        List<Arsenal.Suit> suits = Arsenal.suits();
        int at = -1;
        for (int i = 0; i < suits.size(); i++) if (suits.get(i).pieces().stream().allMatch(s -> Arsenal.worn(minecraft.player, s))) at = i;
        dress(Arsenal.SUIT + (at + 1) % suits.size());
    }

    /** Quadro do viajante nesta página: x, y, largura e altura; nulo onde ele não aparece. */
    private int[] frame() {
        if (guided()) return null;
        if (tab == HOME) return new int[] {left + 8, areaA + 11, side, areaB - 16 - 14 - areaA - 11};
        if (tab != 3 && tab != 4) return null;
        int body = Math.min(96, w / 4);
        return new int[] {left + w - 8 - body, top + 50, body, h - 78};
    }

    private boolean overBody(double mx, double my) {
        int[] f = frame();
        return f != null && mx >= f[0] && mx < f[0] + f[2] && my >= f[1] && my < f[1] + f[3];
    }

    /** A tecla da árvore também vale daqui. */
    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (creator() && !guided() && ClientGuild.TREE.matches(key, scan)) { branches(-1); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        if (tab != 3 || guided() || dy == 0) return super.mouseScrolled(mx, my, dx, dy);
        shelf = Math.max(0, shelf - (int) Math.signum(dy));
        rebuildWidgets();
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (!overBody(mx, my)) return super.mouseDragged(mx, my, button, dx, dy);
        turn = (turn + (float) dx * 2) % 360;
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int[] f = frame();
        if (f == null) return;
        if (tab == HOME) homeCards(g);
        for (Color c : colors) {
            g.fill(c.x, c.y, c.x + 14, c.y + c.h, 0xFF000000);
            g.fill(c.x + 1, c.y + 1, c.x + 13, c.y + c.h - 1, c.argb | 0xFF000000);
        }
        for (Icon i : icons) g.renderItem(i.stack, i.x, i.y);
        Figure.traveller(g, minecraft.player, f[0], f[1], f[2], f[3], turn, RULE);
        if (tab != HOME) fit(g, Component.translatable("ohm.corpo.girar"), f[0] + f[2] / 2, f[1] + 3, f[2] - 4, DIM);
        for (Icon i : icons) if (mx >= i.x - 1 && mx < i.x + 17 && my >= i.y - 1 && my < i.y + 17) g.renderTooltip(font, i.stack, mx, my);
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
        blow = Math.min(blow, setup.creature().attacks());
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
        int rows = (3 + (c.attacks() > 0 ? 1 : 0) + (c.phases() > 1 ? 1 : 0) + (c.devours() ? 1 : 0) + (c.max > 1 ? 1 : 0) + (creator() ? 3 : 1) + 1) / 2;
        oy = top + h - 28 - rows * 17;
        pair("ohm.arena.terreno." + setup.terrain().id(), () -> {
            Arena.Terrain[] ts = Arena.Terrain.values();
            int next = (setup.terrain().ordinal() + 1) % ts.length;
            while (c.devours() && (ts[next] == Arena.Terrain.PISO || ts[next] == Arena.Terrain.PONTE)) next = (next + 1) % ts.length;
            if (c.home() != null) while (ts[next].hx < c.home().hx || ts[next].tall < c.home().tall) next = (next + 1) % ts.length;
            change(setup.count(), ts[next], setup.phase(), setup.passive(), setup.immune(), setup.posture());
        });
        if (c.max > 1) pair("ohm.arena.quantos." + setup.count(), () -> change(setup.count() % c.max + 1, setup.terrain(), 0, setup.passive(), setup.immune(), setup.posture()));
        if (c.attacks() > 0) pair(blowKey(), () -> blow = (blow + 1) % (c.attacks() + 1));
        if (c.phases() > 1) {
            pair("ohm.arena.fase." + setup.phase(), () -> change(1, setup.terrain(), (setup.phase() + 1) % (c.phases() + 1), setup.passive(), setup.immune(), setup.posture()));
            if (c.devours()) pair("ohm.patio.ritmo." + pace, () -> pace = (pace + 1) % 3);
        }
        pair(arms(), () -> loan = !loan);
        pair(cards(), () -> lessons = !lessons);
        if (creator()) {
            pair(setup.passive() ? "ohm.arena.passivo.sim" : "ohm.arena.passivo.nao", () -> change(setup.count(), setup.terrain(), setup.phase(), !setup.passive(), setup.immune(), setup.posture()));
            pair(setup.immune() ? "ohm.arena.imune.sim" : "ohm.arena.imune.nao", () -> change(setup.count(), setup.terrain(), setup.phase(), setup.passive(), !setup.immune(), setup.posture()));
            pair("ohm.arena.postura." + setup.posture(), () -> change(setup.count(), setup.terrain(), setup.phase(), setup.passive(), setup.immune(), (setup.posture() + 1) % 3));
        } else pair("ohm.lab.local", () -> why = !why); // sem permissão: diz onde experimentar os poderes
        boolean in = ClientGuild.inYard();
        int n = in ? 5 : 3;
        foot(0, n, "ohm.arena.invocar", this::invoke);
        if (in) {
            foot(1, n, "ohm.patio.repetir", () -> send("patio_repetir", 0));
            foot(2, n, "ohm.arena.limpar", () -> send("patio_limpar", 0));
        }
        foot(in ? 3 : 1, n, "ohm.patio.sinais", () -> minecraft.setScreen(LessonScreen.review(this)));
        foot(in ? 4 : 2, n, quitKey(), YardScreen::quit);
        portrait = Figure.of(c);
    }

    private static Arena.Setup pick(Arena.Creature c) {
        return new Arena.Setup(c, 1, c.home() != null ? c.home() : setup.terrain().hx > 20 || setup.terrain() == Arena.Terrain.PONTE ? Arena.Terrain.PATIO : setup.terrain(), 0, creator() && setup.passive(), creator() && setup.immune(), creator() ? setup.posture() : 0).fit();
    }

    private static void change(int count, Arena.Terrain t, int phase, boolean passive, boolean immune, int posture) {
        setup = new Arena.Setup(setup.creature(), count, t, phase, passive, immune, posture).fit();
    }

    private static String blowKey() {
        if (blow == 0) return "ohm.arena.golpe.livre";
        return setup.creature().devours() ? "ohm.patio.golpe." + blow : "ohm.arena.golpe." + setup.creature().id() + "." + blow;
    }

    private void dim(Plate p, String why) {
        p.active = false;
        p.setMessage(Component.empty().append(p.getMessage()).append(" (").append(Component.translatable(why)).append(")"));
    }

    /** Opções em duas colunas: a lista cabe mesmo com a interface grande. */
    /** A resposta do servidor sobre a Manifestação chegou: o botão diz a verdade. */
    public void refresh() { rebuildWidgets(); }

    private void pair(String key, Runnable r) {
        int cw = (rw - 4) / 2;
        plate(rx + (column & 1) * (cw + 4), oy + (column >> 1) * 17, cw, 15, key, () -> { r.run(); rebuildWidgets(); }).left();
        column++;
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
        if (tab == HOME) { homeText(g); return; }
        if (tab == SETTINGS) {
            g.drawString(font, Component.translatable("ohm.lab.linha.recursos"), left + 10, top + 50, GOLD, false);
            g.drawString(font, Component.translatable("ohm.lab.linha.modo"), left + 18 + setW, top + 50, GOLD, false);
            return;
        }
        if (tab == 2) { summary(g); return; }
        if (tab == 3) {
            g.drawString(font, Component.translatable("ohm.arsenal.armas"), left + 10, top + 50, GOLD, false);
            g.drawString(font, Component.translatable("ohm.arsenal.armaduras"), suitX + 2, top + 50, GOLD, false);
            return;
        }
        if (tab == 4) {
            g.drawString(font, Component.translatable("ohm.criacao.campo.povo"), left + 10, top + 50, GOLD, false);
            g.drawString(font, Component.translatable("ohm.criacao.etapa.aparencia"), lookX + 2, top + 50, GOLD, false);
            return;
        }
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
        Figure.draw(g, portrait, px, a, pw, b - a, RULE);
        int tw = rw - pw - 6;
        g.enableScissor(rx, a, rx + tw, b);
        int y = para(g, Component.translatable("ohm.arena.nota." + setup.creature().id()), rx, a + 2, tw, INK) + 4;
        if (creator()) y = para(g, Component.translatable("ohm.arena.modo_criador"), rx, y, tw, VIOLET) + 2;
        else if (why) y = para(g, Component.translatable("ohm.lab.local.desc"), rx, y, tw, VIOLET) + 2;
        MutableComponent line = Component.empty().append(setup.count() + " \u00D7 ").append(Component.translatable("ohm.arena.criatura." + setup.creature().id()))
                .append(" \u00B7 ").append(Component.translatable("ohm.arena.terreno." + setup.terrain().id()));
        para(g, line, rx, y, tw, MUTED);
        g.disableScissor();
    }
}
