package com.ohm.client.ficha;

import com.ohm.client.ClientState;
import com.ohm.equip.Loadout;
import com.ohm.client.OhmClient;
import com.ohm.combat.Technique;
import com.ohm.profile.Catalog;
import com.ohm.profile.OhmProfile;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.core.Holder;

import com.mojang.blaze3d.systems.RenderSystem;
import com.ohm.OhmMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Ficha do viajante (tecla E na campanha), sem o visual do inventário do Minecraft (doc 19):
 * à esquerda as abas Povo / Atributos / Técnicas; ao centro o viajante sobre um círculo de luz,
 * com o equipamento ao redor; à direita a Bolsa, o Cinto e os detalhes do item sob o cursor.
 * Os espaços continuam sendo os do contêiner do jogador (o servidor valida tudo); só a posição
 * deles na tela muda enquanto a ficha está aberta, e volta ao fechar.
 */
public class FichaScreen extends AbstractContainerScreen<InventoryMenu> {
    // 0.6.5: marcadores laterais. 0.6.5.1 (doc 012 P1): aba Equipamentos explícita, com os espaços reais.
    private static final String[] TABS = {"equipamentos", "maestrias", "tecnicas", "jornada", "guia", "povo", "teclas"};
    private static final int T_EQUIP = 0, T_MAESTRIAS = 1, T_TECNICAS = 2, T_JORNADA = 3, T_GUIA = 4, T_POVO = 5, T_TECLAS = 6;
    /** Tela estreita (GUI grande): abas no alto e uma página de cada vez (texto OU equipamento), nada sai da tela. */
    private boolean compact;
    private static final int RIGHT = 174, GAP = 6, TAB_W = 58, TAB_H = 18;
    private net.minecraft.client.gui.components.Button replay, controls, lessons, moves;
    /** 0.9.0 (doc 019): árvores de técnicas, na área larga. */
    private final TreeView trees = new TreeView();
    /** 0.7.2 (doc 017): papel de arma sendo escolhido (0 = nenhum); o próximo clique numa arma da bolsa o preenche. */
    private int arming;
    /** 0.6.7 (doc 014 §1): linhas da aba atual, foco (mouse ou setas), rolagem do conteúdo e área recortada. */
    private record Row(Component label, String value, int color, Component detail, boolean head, String follow) {
        Row(Component label, String value, int color, Component detail) {
            this(label, value, color, detail, false, null);
        }
    }
    private List<Row> rows = List.of();
    private int focus = -1, scroll, contentTop, contentBottom, detailTop;
    private boolean keyFocus;
    /** Detalhe longo demais para o painel: desenhado por cima de tudo no fim do quadro. */
    private Component tip;
    private int tipX, tipY;
    /** Larguras do painel esquerdo e do centro: encolhem em telas estreitas (720p com escala 3). */
    private int PANEL = 162, MID = 104;
    // 0.7.0 (doc 015 §4): carvão azulado, marfim no principal, cinza claro no secundário, ouro só no foco,
    // jade/coral com símbolo para variação e violeta para inscrições.
    private static final int GOLD = 0xFFD9B25F, INK = 0xFFF2E8D5, MUTED = 0xFFB4B8BE, DIM = 0xFF7C828C,
            JADE_UP = 0xFF6FD39A, CORAL_DN = 0xFFF08A78, VIOLET = 0xFFB59CF2, RULE = 0x60707C90;
    private static final ResourceLocation SLOT = hud("slot"), CORNER = hud("corner"), PEDESTAL = hud("pedestal"), GLOW = hud("glow");
    private static Field SX, SY;
    private final Player player;
    private final int[][] original;
    private int tab;
    private float mx, my;

    private static ResourceLocation hud(String n) {
        return ResourceLocation.fromNamespaceAndPath(OhmMod.MOD_ID, "textures/gui/hud/" + n + ".png");
    }

    /** Abre na árvore: a do viajante ou a da arma na mão. */
    public static FichaScreen techniques(Player player, boolean traveller) {
        FichaScreen f = new FichaScreen(player);
        f.tab = T_TECNICAS;
        TreeView.show(traveller);
        return f;
    }

    public FichaScreen(Player player) {
        super(player.inventoryMenu, player.getInventory(), Component.translatable("ohm.ficha.titulo"));
        this.player = player;
        this.imageWidth = PANEL + GAP + MID + GAP + RIGHT;
        this.imageHeight = 204;
        this.original = new int[menu.slots.size()][2];
        for (int i = 0; i < original.length; i++) {
            original[i][0] = menu.slots.get(i).x;
            original[i][1] = menu.slots.get(i).y;
        }
    }

    private static boolean move(Slot s, int x, int y) {
        try {
            if (SX == null) {
                SX = Slot.class.getDeclaredField("x");
                SY = Slot.class.getDeclaredField("y");
                SX.setAccessible(true);
                SY.setAccessible(true);
            }
            SX.setInt(s, x);
            SY.setInt(s, y);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            OhmMod.LOGGER.warn("[OHM] ficha: não foi possível reposicionar os espaços ({})", e.toString());
            return false;
        }
    }

    /** 0.7.0 (doc 015 §4): Teclas ocupa toda a área útil, sem personagem nem bolsa. */
    private boolean wide() {
        return tab == T_TECLAS || tab == T_TECNICAS || tab == T_JORNADA;
    }

    private int listW() {
        return (wide() ? imageWidth : PANEL) - 18;
    }

    private int midX() {
        return compact ? 0 : PANEL + GAP;
    }

    private int rightX() {
        return compact ? MID + GAP : PANEL + GAP + MID + GAP;
    }

    @Override
    protected void init() {
        // 0.6.7: altura acompanha a tela (GUI grande); o conteúdo rola e nada sai do quadro.
        imageHeight = net.minecraft.util.Mth.clamp(height - 30, 168, 204);
        int avail = width - 12 - TAB_W;
        compact = avail < 118 + 84 + RIGHT + 2 * GAP;
        if (compact) {
            MID = 84;
            PANEL = MID + GAP + RIGHT;
            imageWidth = PANEL;
            super.init();
            topPos = Math.max(topPos, 20); // a fileira de abas fica acima do livro
        } else {
            PANEL = Math.max(118, Math.min(162, avail - RIGHT - 2 * GAP - 104));
            MID = Math.max(84, Math.min(104, avail - RIGHT - 2 * GAP - PANEL));
            imageWidth = PANEL + GAP + MID + GAP + RIGHT;
            super.init();
            leftPos += TAB_W / 2; // os marcadores ficam à esquerda do livro
        }
        titleLabelX = -9999;
        int fy = topPos + imageHeight - 24, half = (PANEL - 20) / 2;
        replay = addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.translatable("ohm.ficha.rever"),
                b -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.ohm.net.Payloads.Action("tutorial", 0)))
                .bounds(leftPos + 8, fy, PANEL - 16, 18).build());
        boolean ef = com.ohm.compat.Compat.epicFight();
        controls = addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.translatable("ohm.ficha.controles"),
                b -> minecraft.setScreen(new net.minecraft.client.gui.screens.options.controls.KeyBindsScreen(this, minecraft.options)))
                .bounds(leftPos + 8, fy, Math.min(PANEL - 16, 150), 18).build());
        lessons = addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.translatable("ohm.ficha.licoes"),
                b -> minecraft.setScreen(com.ohm.client.hud.LessonScreen.review(this)))
                .bounds(leftPos + 8, fy, PANEL - 16, 18).build());
        moves = addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.translatable("ohm.golpes.ver"),
                b -> minecraft.setScreen(com.ohm.client.hud.GuideScreen.weapon(this, com.ohm.combat.Arms.of(player.getMainHandItem()))))
                .bounds(leftPos + 8, fy, PANEL - 16, 18).build());
        replay.visible = controls.visible = lessons.visible = moves.visible = false;
        trees.init(this::addRenderableWidget, leftPos + 8, topPos + 26, imageWidth - 16, imageHeight - 34);
        trees.visible(tab == T_TECNICAS);
        inventoryLabelX = -9999;
        layoutSlots();
    }

    /** Posição dos espaços reais (um lugar só para cada; nada duplicado). Na tela estreita, só na aba Equipamentos. */
    private void layoutSlots() {
        boolean hide = (compact && tab != T_EQUIP) || wide();
        int r = rightX() + 6;
        for (int i = 0; i < menu.slots.size(); i++) {
            Slot sl = menu.slots.get(i);
            int x, y;
            if (i <= 4 || hide) { x = -10000; y = -10000; }               // bancada 2x2 (e página de texto): fora
            else if (i <= 8) { x = midX() + 6; y = 40 + (i - 5) * 24; }  // cabeça, peito, pernas, pés
            else if (i <= 35) { x = r + ((i - 9) % 9) * 18; y = 34 + ((i - 9) / 9) * 18; }
            else if (i <= 44) { x = r + (i - 36) * 18; y = 34 + 3 * 18 + 18; }
            else { x = midX() + MID - 24; y = 40 + 3 * 24; }             // mão secundária
            if (!move(sl, x, y)) break;
        }
    }

    @Override
    public void removed() {
        super.removed();
        for (int i = 0; i < original.length; i++) move(menu.slots.get(i), original[i][0], original[i][1]);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float pt) {
        this.mx = mouseX;
        this.my = mouseY;
        super.render(g, mouseX, mouseY, pt);
        renderTooltip(g, mouseX, mouseY);
        if (tip != null && menu.getCarried().isEmpty()) g.renderTooltip(font, font.split(tip, 200), tipX, tipY);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float pt) {
        // Sem o desfoque do Minecraft: escurece o mundo com um degradê quente.
        g.fillGradient(0, 0, width, height, 0xB0070A0E, 0xE0030507);
        renderBg(g, pt, mouseX, mouseY);
    }

    @Override
    protected void renderSlot(GuiGraphics g, Slot slot) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(SLOT, slot.x - 1, slot.y - 1, 18, 18, 0f, 0f, 80, 80, 80, 80);
        super.renderSlot(g, slot);
        int role = Loadout.roleOf(slot.getItem());
        if (arming > 0 && !choosable(slot)) g.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0xA00A0D12); // não é arma: apagado
        else if (arming > 0) g.renderOutline(slot.x - 1, slot.y - 1, 18, 18, GOLD);
        if (role > 0) {
            g.pose().pushPose();
            g.pose().translate(0, 0, 250); // acima do ícone do item
            g.drawString(font, role == 1 ? "A" : "B", slot.x + 1, slot.y, role == Loadout.space(player).id ? GOLD : MUTED, true);
            g.pose().popPose();
        }
    }

    // ------------------------------------------------------------------ armas (0.7.2, doc 017)

    private static boolean choosable(Slot s) {
        return s.index >= 9 && s.index <= 44 && Loadout.weapon(s.getItem());
    }

    private static final int SOCK = 28;

    /** Canto do espaço A ou B, na coluna da direita do retrato (também na tela estreita). */
    private int[] socket(int role) {
        return new int[] {leftPos + midX() + MID - 36, topPos + 38 + (role - 1) * 36};
    }

    private int socketAt(double x, double y) {
        if (wide() || compact && tab != T_EQUIP) return 0;
        for (int r = 1; r <= 2; r++) {
            int[] s = socket(r);
            if (x >= s[0] && x < s[0] + SOCK && y >= s[1] && y < s[1] + SOCK) return r;
        }
        return 0;
    }

    private static Loadout.Role role(int r) { return r == 1 ? Loadout.Role.PRINCIPAL : Loadout.Role.SECUNDARIA; }

    /** A arma do espaço, como o servidor a vê: a marcada ou, sem marca, a que vale pela ordem do cinto. */
    private ItemStack chosen(int role) {
        int at = Loadout.slotOf(player.getInventory(), role(role));
        return at < 0 ? ItemStack.EMPTY : player.getInventory().items.get(at);
    }

    /** 0.10.41: os dois espaços fixos. Moldura dourada e lâmina acesa: em uso. Moldura de latão e a tecla do apoio: reserva. */
    private void sockets(GuiGraphics g, int mouseX, int mouseY) {
        int over = socketAt(mouseX, mouseY), used = Loadout.space(player).id;
        for (int r = 1; r <= 2; r++) {
            int[] s = socket(r);
            ItemStack st = chosen(r);
            boolean on = r == used && !st.isEmpty();
            RenderSystem.enableBlend();
            if (on) {
                g.setColor(0.95f, 0.78f, 0.4f, 0.55f);
                g.blit(GLOW, s[0] - 10, s[1] - 10, SOCK + 20, SOCK + 20, 0f, 0f, 136, 160, 136, 160);
                g.setColor(1, 1, 1, 1);
            }
            g.fill(s[0], s[1], s[0] + SOCK, s[1] + SOCK, 0xE80C141E);
            g.renderOutline(s[0], s[1], SOCK, SOCK, arming == r ? INK : on ? GOLD : over == r ? MUTED : 0xFF5A4A2C);
            if (on) g.renderOutline(s[0] - 1, s[1] - 1, SOCK + 2, SOCK + 2, 0x80D9B25F);
            if (!st.isEmpty()) icon(g, st, s[0] + 3, s[1] + 3, 1.375f);
            String letter = r == 1 ? "A" : "B";
            g.pose().pushPose();
            g.pose().translate(0, 0, 250);
            if (st.isEmpty()) g.drawCenteredString(font, letter, s[0] + SOCK / 2, s[1] + 10, DIM);
            else {
                g.fill(s[0] - 3, s[1] - 3, s[0] + 6, s[1] + 7, on ? GOLD : 0xFF2A2F3A);
                g.drawString(font, letter, s[0] - 1, s[1] - 2, on ? 0xFF14181F : MUTED, false);
                if (!on) { // a reserva: a tecla que a chama
                    String f = com.ohm.client.QuickSwap.SUPPORT.getTranslatedKeyMessage().getString();
                    int w = font.width(f) + 4;
                    g.fill(s[0] + SOCK - w + 2, s[1] + SOCK - 8, s[0] + SOCK + 2, s[1] + SOCK + 2, 0xFF2A2F3A);
                    g.drawString(font, f, s[0] + SOCK - w + 4, s[1] + SOCK - 7, GOLD, false);
                }
            }
            g.pose().popPose();
        }
        if (arming > 0 || over > 0) {
            int r = arming > 0 ? arming : over;
            boolean any = false;
            for (int i = 9; i <= 44 && !any; i++) any = choosable(menu.slots.get(i));
            tip = Component.translatable(!any ? "ohm.ficha.arma.nenhuma" : arming > 0 ? "ohm.ficha.arma.escolha"
                    : chosen(r).isEmpty() ? "ohm.ficha.arma.vazia" : "ohm.ficha.arma.trocar", Component.translatable("ohm.hud.troca." + (r == 1 ? "principal" : "secundaria")));
            tipX = mouseX;
            tipY = mouseY;
        }
    }

    private static void icon(GuiGraphics g, ItemStack st, float x, float y, float scale) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        g.renderItem(st, 0, 0);
        g.pose().popPose();
    }

    /** Uma barra da carta de arma: figura, medida, topo da escala e casas decimais. NaN quando a arma não usa aquilo. */
    private record Bar(String key, Item figure, double value, double top) {}

    private static List<Bar> bars(ItemStack st) {
        var p = com.ohm.combat.Arms.of(st);
        double nan = Double.NaN;
        var hand = net.minecraft.world.entity.EquipmentSlot.MAINHAND;
        if (p == null) return List.of(new Bar("dano", net.minecraft.world.item.Items.IRON_SWORD, 1 + sum(st, hand, Attributes.ATTACK_DAMAGE), 10), new Bar("ritmo", net.minecraft.world.item.Items.FEATHER, 4 + sum(st, hand, Attributes.ATTACK_SPEED), 2.6));
        boolean magic = com.ohm.combat.Spells.wields(p), body = !magic && p.family() != com.ohm.progress.Family.ARCO;
        return List.of(new Bar("dano", net.minecraft.world.item.Items.IRON_SWORD, body ? p.stats().damage() : nan, 10),
                new Bar("ritmo", net.minecraft.world.item.Items.FEATHER, body ? 4 + p.stats().speed() : nan, 2.6),
                new Bar("alcance", net.minecraft.world.item.Items.SPYGLASS, body ? 3 + p.stats().reach() : nan, 4.4),
                new Bar("postura", net.minecraft.world.item.Items.ANVIL, p.posture(), 22),
                new Bar("energia", net.minecraft.world.item.Items.AMETHYST_SHARD, magic ? com.ohm.combat.Spells.cost(st) : nan, 40));
    }

    /**
     * Carta de arma: figura grande, nome, estado e uma barra por medida. Com {@code against}, o trecho ganho aparece em jade e o
     * perdido em coral, com a diferença ao lado; o nome de cada medida só aparece sob o cursor.
     * @return onde a próxima coisa pode começar
     */
    private int card(GuiGraphics g, ItemStack st, ItemStack against, int x, int y, int w) {
        int r = st == chosen(1) ? 1 : st == chosen(2) ? 2 : 0;
        boolean on = r > 0 && r == Loadout.space(player).id;
        g.fill(x - 2, y - 2, x + 22, y + 22, 0xC00C141E);
        g.renderOutline(x - 2, y - 2, 24, 24, on ? GOLD : 0xFF3A4252);
        icon(g, st, x, y, 1.25f);
        List<FormattedCharSequence> name = font.split(st.getHoverName(), w - 28);
        for (int i = 0; i < Math.min(2, name.size()); i++) g.drawString(font, name.get(i), x + 27, y - 1 + i * 9, INK, false);
        if (r > 0 && name.size() < 2) g.drawString(font, Component.literal(r == 1 ? "A \u00B7 " : "B \u00B7 ").append(Component.translatable(on ? "ohm.ficha.arma.uso" : "ohm.ficha.arma.reserva")), x + 27, y + 10, on ? GOLD : DIM, false);
        y += 27;
        List<Bar> own = bars(st), other = against.isEmpty() || against == st ? List.of() : bars(against);
        for (Bar b : own) {
            if (Double.isNaN(b.value)) continue;
            double was = other.stream().filter(o -> o.key.equals(b.key)).mapToDouble(o -> o.value).findFirst().orElse(Double.NaN);
            boolean compare = !Double.isNaN(was) && Math.abs(was - b.value) > 0.04, better = b.key.equals("energia") ? b.value < was : b.value > was;
            String v = compare ? String.format("%+.1f", b.value - was) : String.format("%.1f", b.value);
            int bx = x + 13, bw = w - 13 - 34, now = (int) Math.round(bw * Math.min(1, b.value / b.top)), old = compare ? (int) Math.round(bw * Math.min(1, was / b.top)) : now;
            icon(g, new ItemStack(b.figure), x, y - 1, 0.6f);
            g.fill(bx, y + 2, bx + bw, y + 6, 0xFF1D222C);
            g.fill(bx, y + 2, bx + Math.min(now, old), y + 6, 0xFFC8A766);
            if (compare) g.fill(bx + Math.min(now, old), y + 2, bx + Math.max(now, old), y + 6, better ? JADE_UP : CORAL_DN);
            g.drawString(font, v, x + w - font.width(v), y, compare ? better ? JADE_UP : CORAL_DN : MUTED, false);
            if (mx >= x && mx < x + w && my >= y - 1 && my < y + 10) {
                tip = Component.translatable("ohm.ficha.barra." + b.key).append(String.format(" %.1f", b.value));
                tipX = (int) mx;
                tipY = (int) my;
            }
            y += 11;
        }
        return y + 5;
    }

    /** Com quem a arma sob o cursor é comparada: a do espaço que está sendo escolhido ou a que está em uso. */
    private ItemStack rival(ItemStack st) {
        ItemStack r = chosen(arming > 0 ? arming : Loadout.space(player).id);
        return r == st ? ItemStack.EMPTY : r;
    }

    @Override
    protected void slotClicked(Slot slot, int id, int button, net.minecraft.world.inventory.ClickType type) {
        if (arming > 0) { // escolhendo: o clique marca a arma, não a tira do lugar
            if (slot != null && choosable(slot)) {
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.ohm.net.Payloads.Action("arma", arming << 8 | slot.index));
                arming = 0;
            }
            return;
        }
        // 0.8.0 (doc 018 §5): arma não entra na mão secundária; a que já estava lá sai com um clique, pelo servidor.
        var swap = net.minecraft.world.inventory.ClickType.SWAP;
        boolean off = slot != null && slot.index == net.minecraft.world.inventory.InventoryMenu.SHIELD_SLOT;
        if (type == swap && button == 40 && slot != null && Loadout.weapon(slot.getItem())) return;
        if (off) {
            if (type != swap && Loadout.weapon(menu.getCarried())) return;
            if (type == swap && button >= 0 && button < 9 && Loadout.weapon(player.getInventory().getItem(button))) return;
            if (Loadout.weapon(slot.getItem()) && menu.getCarried().isEmpty()) {
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.ohm.net.Payloads.Action("recuperar", 0));
                return;
            }
        }
        super.slotClicked(slot, id, button, type);
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        boolean showPanel = !compact || tab != T_EQUIP, showInv = (!compact || tab == T_EQUIP) && !wide();
        RenderSystem.enableBlend();
        if (showPanel) frame(g, x, y, wide() ? imageWidth : PANEL, imageHeight);
        if (showInv) {
            frame(g, x + midX(), y, MID, imageHeight);
            frame(g, x + rightX(), y, RIGHT, imageHeight);
        }
        // 0.7.0: o título fica dentro da margem do painel (cabeçalho da aba); nada desenhado fora do quadro.
        tabs(g, x, y);
        tip = null;
        trees.visible(tab == T_TECNICAS);
        if (showInv) { inventoryView(g, x, y); sockets(g, mouseX, mouseY); }
        if (!showPanel) {
            replay.visible = controls.visible = lessons.visible = moves.visible = false;
            return;
        }
        int tx = x + 6;
        Component head = Component.translatable("ohm.ficha.aba." + TABS[tab]);
        g.drawString(font, head, tx + 2, y + 10, INK, false);
        g.fill(tx, y + 21, x + listW() + 12, y + 22, RULE);
        replay.visible = tab == T_JORNADA;
        controls.visible = tab == T_TECLAS;
        lessons.visible = tab == T_MAESTRIAS;
        moves.visible = tab == T_EQUIP && com.ohm.combat.Arms.of(player.getMainHandItem()) != null;
        boolean footer = moves.visible || replay.visible || controls.visible || lessons.visible;
        // Rodapé fixo para ações; acima dele, o painel de detalhe do foco; o resto é a lista, recortada e rolável.
        int bottom = y + imageHeight - (footer ? 30 : 8);
        contentTop = y + 28;
        if (tab == T_EQUIP) {
            contentBottom = bottom;
            detailTop = bottom;
            equipFocus(g, tx + 2, contentTop, bottom);
            return;
        }
        if (tab == T_TECNICAS) {
            rows = List.of();
            trees.render(g, font, mouseX, mouseY);
            return;
        }
        rows = rows(tab);
        if (focus >= rows.size()) focus = -1;
        // Teclas: sem bloco de instrução repetido; a lista usa a área inteira.
        detailTop = wide() ? bottom : bottom - Math.min(60, Math.max(30, (bottom - contentTop) / 3));
        contentBottom = detailTop - 4;
        list(g, tx + 2, mouseX, mouseY);
        if (wide()) return;
        g.fill(tx, detailTop - 2, x + PANEL - 6, detailTop - 1, RULE);
        Row f = focus >= 0 ? rows.get(focus) : null;
        Component d = f == null ? Component.translatable("ohm.ficha.foco.vazio") : f.detail() != null ? f.detail()
                : Component.empty().append(f.label()).append(": ").append(f.value());
        List<FormattedCharSequence> dl = font.split(d, PANEL - 18);
        int room = Math.max(1, (bottom - detailTop) / 9);
        for (int i = 0; i < Math.min(room, dl.size()); i++) {
            g.drawString(font, dl.get(i), tx + 2, detailTop + 1 + i * 9, f == null ? DIM : MUTED, false);
        }
        if (dl.size() > room && tip == null) {
            // Não cabe: o texto inteiro fica num balão junto ao foco (mouse ou teclado), nunca cortado sem leitura.
            g.drawString(font, "…", x + PANEL - 14, bottom - 9, GOLD, false);
            tip = d;
            tipX = keyFocus ? x + PANEL : mouseX;
            tipY = keyFocus && f != null ? rowY(focus) : mouseY;
        }
    }

    // ------------------------------------------------------------------ linhas (0.6.7, doc 014 §1)

    private int[] heights;

    /** Altura de cada linha medida pela fonte ativa: rótulo e valor juntos, ou valor quebrado embaixo. */
    private int rowH(Row r) {
        if (r.head()) return 15;
        int w = listW();
        if (r.value().isEmpty() || font.width(r.label()) + font.width(r.value()) + 8 <= w) return 12;
        return 10 + font.split(Component.literal(r.value()), w - 6).size() * 9 + 3;
    }

    private int rowY(int i) {
        int y = contentTop - scroll;
        for (int k = 0; k < i && k < heights.length; k++) y += heights[k];
        return y;
    }

    private void list(GuiGraphics g, int x, int mouseX, int mouseY) {
        heights = new int[rows.size()];
        int total = 0;
        for (int i = 0; i < rows.size(); i++) total += heights[i] = rowH(rows.get(i));
        int area = contentBottom - contentTop;
        scroll = Math.max(0, Math.min(scroll, total - area));
        int w = listW();
        if (!keyFocus && mouseX >= x && mouseX < x + w && mouseY >= contentTop && mouseY < contentBottom) {
            for (int i = 0, yy = contentTop - scroll; i < rows.size(); yy += heights[i], i++) {
                if (mouseY >= yy && mouseY < yy + heights[i]) focus = i;
            }
        }
        g.enableScissor(x - 2, contentTop, x + w + 2, contentBottom);
        int y = contentTop - scroll;
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            if (y + heights[i] > contentTop && y < contentBottom) {
                if (r.head()) { // cabeçalho de grupo
                    g.drawString(font, r.label(), x, y + 4, VIOLET, false);
                    g.fill(x + font.width(r.label()) + 4, y + 8, x + w, y + 9, RULE);
                    y += heights[i];
                    continue;
                }
                if (i == focus) {
                    g.fill(x - 2, y - 1, x + w + 2, y + heights[i] - 2, 0x30D9B25F);
                    g.fill(x - 2, y - 1, x - 1, y + heights[i] - 2, GOLD);
                }
                g.drawString(font, r.label(), x, y, i == focus ? INK : MUTED, false);
                if (heights[i] == 12) g.drawString(font, r.value(), x + w - font.width(r.value()), y, r.color(), false);
                else {
                    int vy = y + 10;
                    for (FormattedCharSequence s : font.split(Component.literal(r.value()), w - 6)) {
                        g.drawString(font, s, x + 6, vy, r.color(), false);
                        vy += 9;
                    }
                }
                g.fill(x, y + heights[i] - 3, x + w, y + heights[i] - 2, 0x20707C90);
            }
            y += heights[i];
        }
        g.disableScissor();
        if (total > area) { // barra de rolagem discreta
            int bh = Math.max(10, area * area / total), by = contentTop + (area - bh) * scroll / Math.max(1, total - area);
            g.fill(x + w + 3, by, x + w + 5, by + bh, 0xA0B4B8BE);
        }
    }

    private List<Row> rows(int t) {
        List<Row> out = new java.util.ArrayList<>();
        switch (t) {
            case T_POVO -> {
                OhmProfile p = ClientState.profileOf(player.getUUID());
                if (p == null) p = OhmProfile.DEFAULT;
                String race = "ohm.povo." + p.race().id;
                out.add(new Row(Component.translatable("ohm.ficha.nome"), p.name(), GOLD, null));
                com.ohm.progress.Path way = com.ohm.progress.Path.of(chosen(1)); // descreve a arma principal; não é classe fixa
                if (way != null) out.add(new Row(Component.translatable("ohm.ficha.caminho"), tr(way.key()), INK, Component.translatable("ohm.ficha.caminho.desc")));
                out.add(new Row(Component.translatable("ohm.ficha.povo"), tr(race), INK, Component.translatable(race + ".desc")));
                field(out, "origem", "ohm.origem." + Catalog.ORIGINS[p.get(OhmProfile.ORIGIN)]);
                field(out, "antecedente", "ohm.antecedente." + Catalog.BACKGROUNDS[p.get(OhmProfile.BACKGROUND)]);
                field(out, "predisposicao", "ohm.predisposicao." + Catalog.PREDISPOSITIONS[p.get(OhmProfile.PREDISPOSITION)]);
                field(out, "motivacao", "ohm.motivacao." + Catalog.MOTIVATIONS[p.get(OhmProfile.MOTIVATION)]);
                group(out, "ohm.ficha.aba.atributos");
                out.add(stat("vida", String.format("%.0f / %.0f", player.getHealth(), player.getMaxHealth()), Attributes.MAX_HEALTH));
                out.add(stat("ataque", fmt(Attributes.ATTACK_DAMAGE), Attributes.ATTACK_DAMAGE));
                out.add(stat("cadencia", fmt(Attributes.ATTACK_SPEED) + "/s", Attributes.ATTACK_SPEED));
                out.add(stat("alcance", fmt(Attributes.ENTITY_INTERACTION_RANGE), Attributes.ENTITY_INTERACTION_RANGE));
                out.add(stat("armadura", fmt(Attributes.ARMOR), Attributes.ARMOR));
                out.add(stat("movimento", String.format("%.2f b/s", player.getAttributeValue(Attributes.MOVEMENT_SPEED) * 43.17), Attributes.MOVEMENT_SPEED));
                out.add(new Row(Component.translatable("ohm.ficha.atributo.energia"), ClientState.energy() + " / 60", 0xFF7FA8F0,
                        Component.translatable("ohm.ficha.energia")));
            }
            case T_MAESTRIAS -> {
                var m = com.ohm.client.ClientGuild.mastery();
                int lv = m.level(), per = com.ohm.progress.Mastery.PER_LEVEL;
                out.add(new Row(Component.translatable("ohm.ficha.nivel"), lv >= com.ohm.progress.Mastery.MAX_LEVEL ? String.valueOf(lv)
                        : lv + " · " + m.journeyXp() % per + "/" + per, GOLD, Component.translatable("ohm.ficha.nivel.desc")));
                for (var f : com.ohm.progress.Family.values()) {
                    if (f.ordinal() > 1 && m.xp(f) == 0) continue; // espada e lança sempre; as outras, depois de usadas
                    int gr = m.grade(f);
                    boolean top = gr >= com.ohm.progress.Family.GRADES.length;
                    out.add(new Row(Component.translatable("ohm.familia." + f.id), top ? TreeView.roman(gr) : TreeView.roman(gr) + " · " + m.xp(f) + "/" + com.ohm.progress.Family.GRADES[gr], INK,
                            Component.translatable("ohm.ficha.maestria.desc")));
                }
                group(out, "ohm.ficha.grupo.combate");
                String k = "[" + OhmClient.TECHNIQUE.getTranslatedKeyMessage().getString() + "]";
                int res = ClientState.resonance();
                out.add(new Row(Component.translatable("ohm.tecnica.corte"), k + " " + res + "/" + Technique.MAX_CHARGES, VIOLET,
                        Component.translatable("ohm.tecnica.corte.desc")));
                out.add(new Row(Component.translatable("ohm.tecnica.manifestacao"), "—", 0xFF6E6878,
                        Component.translatable("ohm.tecnica.manifestacao.desc")));
            }
            case T_JORNADA -> {
                // 0.9.1: diário das missões. O passo em aberto diz o que fazer, por quê e onde; clicar nele escolhe o que seguir.
                var goal = com.ohm.client.map.Tracker.goal();
                for (var q : com.ohm.campaign.Quest.diary(ClientState.journey(), com.ohm.client.ClientGuild.guild())) {
                    var name = Component.translatable("ohm.missao." + q.quest());
                    name.append(" · ").append(Component.translatable(q.done() ? "ohm.diario.concluida" : q.def().kind().key()));
                    out.add(new Row(name, "", INK, null, true, null));
                    for (var l : q.lines()) {
                        if (l.done()) { out.add(new Row(Component.literal("\u2713 ").append(Component.translatable(l.key())), "", JADE_UP, null)); continue; }
                        boolean on = goal != null && goal.step() != null && goal.step().quest().equals(q.quest());
                        out.add(new Row(Component.literal("\u25C6 ").append(Component.translatable(l.key())).append(on ? Component.literal(" · ").append(Component.translatable("ohm.mapa.seguindo")) : Component.empty()),
                                tr(l.key() + ".detalhe"), INK, null, false, on ? "-" : q.quest()));
                    }
                    // O que ela rendeu e o que mudou, só depois de terminada.
                    if (q.done() && q.def().reward() != null) out.add(new Row(Component.translatable("ohm.diario.recompensa"), tr(q.def().title() + ".recompensa"), GOLD, null));
                    if (q.done() && net.minecraft.client.resources.language.I18n.exists(q.def().title() + ".consequencia")) {
                        out.add(new Row(Component.translatable("ohm.diario.consequencia"), tr(q.def().title() + ".consequencia"), INK, null));
                    }
                }
                if (out.isEmpty() || com.ohm.client.map.Tracker.steps().isEmpty()) out.add(0, new Row(Component.translatable("ohm.ficha.objetivo.livre"), "", INK, null));
                group(out, "ohm.ficha.grupo.sobreviver");
                String k = OhmClient.GameBus.drinkBlocked() ? tr("ohm.ficha.tecla.conflito")
                        : "[" + OhmClient.DRINK.getTranslatedKeyMessage().getString() + "] " + ClientState.potions() + "/3";
                out.add(new Row(Component.translatable("ohm.ficha.estojo"), k, 0xFFE8A0A0, Component.translatable("ohm.ficha.estojo.desc")));
            }
            default -> {
                // 0.7.0 (doc 015 §4): ação à esquerda, tecla à direita, agrupadas por função.
                var o = minecraft.options;
                boolean ef = com.ohm.compat.Compat.epicFight();
                group(out, "ohm.ficha.grupo.combate");
                key(out, "ohm.ficha.tecla.ataque", o.keyAttack, null);
                if (ef) {
                    key(out, "ohm.ficha.tecla.guarda", com.ohm.client.hud.Subtitles.efMapping("guard"), null);
                    key(out, "ohm.ficha.tecla.esquiva", com.ohm.client.hud.Subtitles.efMapping("dodge"), null);
                    key(out, "ohm.ficha.tecla.alvo", com.ohm.client.LockOn.TARGET, "ohm.ficha.tecla.alvo.desc");
                    key(out, "ohm.tecla.alvo_proximo", com.ohm.client.LockOn.NEXT, "ohm.ficha.tecla.proximo.desc");
                }
                key(out, "ohm.tecla.tecnica", OhmClient.TECHNIQUE, null);
                key(out, "ohm.tecla.troca_arma", com.ohm.client.QuickSwap.SWAP, "ohm.ficha.tecla.troca.desc");
                key(out, "ohm.tecla.apoio", com.ohm.client.QuickSwap.SUPPORT, "ohm.ficha.tecla.apoio.desc");
                out.add(new Row(Component.translatable("ohm.ficha.tecla.canalizar"),
                        "[" + OhmClient.TECHNIQUE.getTranslatedKeyMessage().getString() + "] " + tr("ohm.ficha.tecla.segurar"), INK, null));
                group(out, "ohm.ficha.grupo.sobreviver");
                key(out, "ohm.tecla.pocao", OhmClient.DRINK, null);
                key(out, "ohm.ficha.tecla.usar", o.keyUse, null);
                group(out, "ohm.ficha.grupo.camera");
                key(out, "ohm.tecla.ombro", com.ohm.client.ShoulderCam.SWAP, null);
                key(out, "ohm.ficha.tecla.perspectiva", o.keyTogglePerspective, null);
                group(out, "ohm.ficha.grupo.guilda");
                key(out, "ohm.tecla.guia", com.ohm.client.ClientGuild.GUIDE, null);
                key(out, "ohm.tecla.arvore", com.ohm.client.ClientGuild.TREE, null);
                key(out, "ohm.tecla.montaria", com.ohm.client.ClientGuild.MOUNT, null);
                key(out, "ohm.tecla.mapa", com.ohm.client.map.Tracker.MAP, null);
                group(out, "ohm.ficha.grupo.conversa");
                key(out, "ohm.tecla.avancar", com.ohm.client.hud.Subtitles.ADVANCE, null);
                key(out, "ohm.ficha.tecla.ficha", o.keyInventory, null);
            }
        }
        return out;
    }

    private String fmt(Holder<Attribute> a) {
        return String.format("%.1f", player.getAttributeValue(a));
    }

    private static String tr(String key) {
        return Component.translatable(key).getString();
    }

    private void field(List<Row> out, String field, String valueKey) {
        out.add(new Row(Component.translatable("ohm.criacao.campo." + field), tr(valueKey), INK,
                net.minecraft.client.resources.language.I18n.exists(valueKey + ".desc") ? Component.translatable(valueKey + ".desc") : null));
    }

    private Row stat(String key, String value, Holder<Attribute> a) {
        // Detalhe: explicação curta e os modificadores ativos (equipamento, efeitos).
        net.minecraft.network.chat.MutableComponent d = Component.translatable("ohm.ficha.atributo." + key + ".desc");
        var inst = player.getAttribute(a);
        if (inst != null) {
            for (var m : inst.getModifiers()) {
                d.append("\n").append(String.format("%+.2f", m.amount())).append(" · ").append(m.id().getPath().replace('_', ' '));
            }
        }
        return new Row(Component.translatable("ohm.ficha.atributo." + key), value, INK, d);
    }

    private static void group(List<Row> out, String key) {
        out.add(new Row(Component.translatable(key), "", INK, null, true, null));
    }

    private void key(List<Row> out, String label, net.minecraft.client.KeyMapping k, String descKey) {
        String v = k == null ? "—" : "[" + k.getTranslatedKeyMessage().getString() + "]";
        out.add(new Row(Component.translatable(label), v, INK, descKey == null ? null : Component.translatable(descKey)));
    }

    /**
     * Equipamentos (0.7.0, doc 015 §4): só o item focado mostra detalhe: nome, efeito principal e a comparação com o
     * que está em uso, com símbolo e cor (▲ jade melhora, ▼ coral piora). Sem blocos de instrução repetidos.
     */
    private void equipFocus(GuiGraphics g, int x, int top, int bottom) {
        ItemStack st = hoveredSlot != null ? hoveredSlot.getItem() : ItemStack.EMPTY;
        int w = PANEL - 18;
        if (st.isEmpty() || Loadout.weapon(st)) {
            g.enableScissor(x - 4, top - 4, x + w + 2, bottom);
            int y = top + 2;
            if (!st.isEmpty()) {
                y = card(g, st, rival(st), x, y, w);
                if (!rival(st).isEmpty()) y = para(g, Component.translatable("ohm.ficha.comparar", rival(st).getHoverName()), x, y, w, DIM) + 3;
                if (com.ohm.combat.Arms.of(st) != null) para(g, com.ohm.client.hud.Subtitles.keyed("ohm.golpes.tecla"), x, y, w, GOLD);
            } else { // sem nada sob o cursor: o par inteiro, a arma em uso primeiro
                int used = Loadout.space(player).id;
                for (int r : new int[] {used, 3 - used}) if (!chosen(r).isEmpty()) y = card(g, chosen(r), ItemStack.EMPTY, x, y, w) + 3;
                if (y == top + 2) para(g, Component.translatable("ohm.ficha.arma.nenhuma"), x, top, w, DIM);
            }
            g.disableScissor();
            return;
        }
        g.enableScissor(x - 2, top, x + w + 2, bottom);
        g.fill(x - 2, top - 1, x - 1, top + 9, GOLD);
        int y = para(g, st.getHoverName(), x + 2, top, w - 2, INK) + 4;
        List<Component> lines = st.getTooltipLines(Item.TooltipContext.of(player.level()), player, TooltipFlag.NORMAL);
        Component main = null; // efeito principal: a primeira linha que não seja vazia nem só o cabeçalho de slot
        for (int i = 1; i < lines.size(); i++) {
            String t = lines.get(i).getString().trim();
            if (!t.isEmpty() && !t.endsWith(":")) { main = lines.get(i); break; }
        }
        if (main != null) y = para(g, main, x, y, w, MUTED) + 3;
        var es = player.getEquipmentSlotForItem(st);
        ItemStack worn = player.getItemBySlot(es);
        if (!worn.isEmpty() && worn != st) {
            y = para(g, Component.translatable("ohm.ficha.comparar", worn.getHoverName()), x, y, w, DIM);
            y = delta(g, "ohm.ficha.comparar.dano", sum(st, es, Attributes.ATTACK_DAMAGE) - sum(worn, es, Attributes.ATTACK_DAMAGE), x, y, w);
            y = delta(g, "ohm.ficha.comparar.armadura", sum(st, es, Attributes.ARMOR) - sum(worn, es, Attributes.ARMOR), x, y, w);
        }
        g.disableScissor();
    }

    private int delta(GuiGraphics g, String key, double d, int x, int y, int w) {
        if (Math.abs(d) <= 0.01) return y;
        String sym = d > 0 ? "\u25B2 " : "\u25BC ";
        return para(g, Component.literal(sym).append(Component.translatable(key, String.format("%+.1f", d))), x, y, w, d > 0 ? JADE_UP : CORAL_DN);
    }

    private static double sum(ItemStack s, net.minecraft.world.entity.EquipmentSlot es, Holder<Attribute> a) {
        double[] t = {0};
        s.forEachModifier(es, (attr, mod) -> {
            if (attr.equals(a) && mod.operation() == net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE) t[0] += mod.amount();
        });
        return t[0];
    }

    /** Área de clique e desenho de cada aba: a mesma conta para os dois (doc 012: clique segue o visual). */
    private int[] tabRect(int i) {
        if (compact) {
            int tw = imageWidth / TABS.length;
            int x0 = leftPos + i * tw;
            return new int[] {x0, topPos - 18, x0 + tw - 2, topPos - 2};
        }
        int by = topPos + 8 + i * (TAB_H + 3);
        return new int[] {leftPos - TAB_W - 4, by, leftPos - 1, by + TAB_H};
    }

    private void tabs(GuiGraphics g, int x, int y) {
        for (int i = 0; i < TABS.length; i++) {
            Component c = Component.translatable("ohm.ficha.aba." + TABS[i]);
            boolean sel = i == tab;
            int[] r = tabRect(i);
            int bx = compact || sel ? r[0] : r[0] + 4, by = r[1], ex = r[2], ey = r[3];
            g.fill(bx, by, ex, ey, sel ? 0xF0262D3A : 0xE0141820);
            if (i == T_GUIA && com.ohm.client.ClientGuild.freshPage()) com.ohm.client.ui.Serif.diamond(g, ex - 5, by + 5, 2, GOLD);
            if (compact) g.fill(bx, ey - 2, ex, ey, sel ? GOLD : 0xFF3A4252);
            else g.fill(bx, by, bx + 2, ey, sel ? GOLD : 0xFF3A4252);
            g.fill(bx, by, ex, by + 1, RULE);
            int inner = ex - bx - 6;
            float sc = Math.min(1f, inner / (float) font.width(c));
            g.pose().pushPose();
            g.pose().translate(compact ? bx + (ex - bx - font.width(c) * sc) / 2f : bx + 5, by + (ey - by - 8 * sc) / 2f, 0);
            g.pose().scale(sc, sc, 1);
            g.drawString(font, c, 0, 0, sel ? INK : MUTED, false);
            g.pose().popPose();
        }
    }

    /** Equipamento: retrato no centro com os espaços reais ao redor; bolsa, cinto e detalhes à direita. */
    private void inventoryView(GuiGraphics g, int x, int y) {
        int cx = x + midX(), time = player.tickCount;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.setColor(0.9f, 0.75f, 0.45f, 0.18f + 0.05f * net.minecraft.util.Mth.sin(time * 0.08f));
        g.blit(GLOW, cx + 10, y + 30, MID - 20, 140, 0f, 0f, 136, 160, 136, 160);
        g.setColor(1, 1, 1, 1);
        RenderSystem.enableBlend();
        int foot = y + imageHeight - 54; // 0.6.7: acompanha a altura adaptada
        g.blit(PEDESTAL, cx + 18, foot, 68, 20, 0f, 0f, 384, 112, 384, 112);
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, cx + 26, y + 26, cx + MID - 26, foot + 16, 44, 0.0625f, mx, my, player);
        Component eq = Component.translatable("ohm.ficha.equipamento");
        g.drawString(font, eq, cx + MID / 2 - font.width(eq) / 2, y + 12, INK, false);
        g.fill(cx + 12, y + 24, cx + MID - 12, y + 25, RULE);
        // Direita: rótulos e detalhes do item sob o cursor.
        int rx = x + rightX() + 6;
        g.drawString(font, Component.translatable("ohm.ficha.bolsa"), rx, y + 22, MUTED, false);
        g.drawString(font, Component.translatable("ohm.ficha.cinto"), rx, y + 34 + 3 * 18 + 6, MUTED, false);
        if (compact) details(g, rx, y + 34 + 4 * 18 + 26); // fora da tela estreita o foco vai ao painel da esquerda
    }

    private void details(GuiGraphics g, int x, int y) {
        g.fill(x, y - 6, x + RIGHT - 12, y - 5, RULE);
        ItemStack st = hoveredSlot != null ? hoveredSlot.getItem() : ItemStack.EMPTY;
        if (st.isEmpty()) {
            para(g, Component.translatable("ohm.ficha.detalhes.vazio"), x, y, RIGHT - 12, DIM);
            return;
        }
        if (Loadout.weapon(st)) { card(g, st, rival(st), x + 2, y, RIGHT - 16); return; }
        List<Component> lines = st.getTooltipLines(Item.TooltipContext.of(player.level()), player, TooltipFlag.NORMAL);
        int maxY = topPos + imageHeight - 10;
        for (int i = 0; i < lines.size() && y < maxY; i++) {
            y = para(g, lines.get(i), x, y, RIGHT - 12, i == 0 ? INK : MUTED) + (i == 0 ? 3 : 0);
        }
    }

    @Override
    protected void renderTooltip(GuiGraphics g, int x, int y) {
        // Os detalhes já aparecem no painel da direita; o balão só aparece com item na mão do cursor.
        if (!menu.getCarried().isEmpty()) super.renderTooltip(g, x, y);
    }

    private void frame(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xE0000000);
        g.fillGradient(x, y, x + w, y + h, 0xF41A1F27, 0xF40F1218);
        g.renderOutline(x - 1, y - 1, w + 2, h + 2, 0xFF2E3644);
        // Cantos ornamentados (a mesma textura girada em cada canto).
        int c = 14;
        corner(g, x - 2, y - 2, c, 0);
        corner(g, x + w + 2, y - 2, c, 90);
        corner(g, x + w + 2, y + h + 2, c, 180);
        corner(g, x - 2, y + h + 2, c, 270);
    }

    private void corner(GuiGraphics g, int x, int y, int size, int rot) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(rot));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(CORNER, 0, 0, size, size, 0f, 0f, 96, 96, 96, 96);
        g.pose().popPose();
    }

    private int para(GuiGraphics g, Component c, int x, int y, int w, int color) {
        List<FormattedCharSequence> lines = font.split(c, w);
        for (FormattedCharSequence s : lines) {
            g.drawString(font, s, x, y, color, false);
            y += 9;
        }
        return y;
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
    }

    /** Muda de aba. O guia é uma tela própria: abre por cima e devolve à aba de onde saiu. */
    private void turn(int i) {
        if (i == T_GUIA) {
            if (menu.getCarried().isEmpty()) minecraft.setScreen(new com.ohm.client.hud.GuideScreen(this));
            return;
        }
        tab = i;
        focus = -1;
        scroll = 0;
        keyFocus = false;
        arming = 0;
        layoutSlots(); // na tela estreita os espaços entram/saem com a página
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int sock = menu.getCarried().isEmpty() ? socketAt(mouseX, mouseY) : 0;
        if (sock == 0 && Loadout.weapon(menu.getCarried()) && socketAt(mouseX, mouseY) > 0) { // soltou uma arma sobre o espaço: a que estava nele vem para o cursor
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.ohm.net.Payloads.Action("arma", socketAt(mouseX, mouseY) << 8 | Loadout.CARRIED));
            return true;
        }
        if (sock > 0) {
            if (button == 1) { // botão direito: a arma do espaço desce para a mochila
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.ohm.net.Payloads.Action("arma", sock << 8));
                arming = 0;
            } else arming = arming == sock ? 0 : sock;
            return true;
        }
        for (int i = 0; i < TABS.length; i++) {
            int[] r = tabRect(i);
            if (mouseX >= r[0] && mouseX < r[2] && mouseY >= r[1] && mouseY < r[3]) {
                if (tab != i) turn(i);
                return true;
            }
        }
        if (tab == T_TECNICAS && trees.click(mouseX, mouseY)) return true;
        if (tab == T_JORNADA && button == 0 && mouseX < leftPos + listW() + 12 && mouseY >= contentTop && mouseY < contentBottom && follow()) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** Diário: seguir (ou deixar de seguir) a missão da linha em foco. */
    private boolean follow() {
        String f = focus >= 0 && focus < rows.size() ? rows.get(focus).follow() : null;
        if (f == null) return false;
        com.ohm.client.map.Tracker.follow(f);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double dx, double dy) {
        if (tab == T_TECNICAS) return trees.scroll(mouseX, mouseY, dy);
        if (mouseX >= leftPos && mouseX < leftPos + listW() + 18 && mouseY >= contentTop && mouseY < contentBottom && !(compact && tab == T_EQUIP)) {
            scroll = Math.max(0, scroll - (int) Math.round(dy * 12));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, dx, dy);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        keyFocus = false; // o mouse volta a mandar no foco
        super.mouseMoved(mouseX, mouseY);
    }

    /** Setas: foco por teclado nas linhas (a lista rola até a linha focada); Tab troca de aba. */
    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE && arming > 0) { arming = 0; return true; }
        if (tab == T_TECNICAS && trees.key(key)) return true;
        if (tab == T_EQUIP && OhmClient.TECHNIQUE.matches(key, scan) && hoveredSlot != null && com.ohm.combat.Arms.of(hoveredSlot.getItem()) != null) { // a arma sob o cursor
            minecraft.setScreen(com.ohm.client.hud.GuideScreen.weapon(this, com.ohm.combat.Arms.of(hoveredSlot.getItem())));
            return true;
        }
        if (tab == T_JORNADA && key == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER && follow()) return true;
        if ((key == org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN || key == org.lwjgl.glfw.GLFW.GLFW_KEY_UP) && !rows.isEmpty() && tab != T_EQUIP) {
            keyFocus = true;
            int dir = key == org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN ? 1 : -1;
            focus = Math.floorMod(focus + dir, rows.size());
            if (rows.get(focus).head()) focus = Math.floorMod(focus + dir, rows.size()); // cabeçalho não recebe foco
            if (heights != null && focus < heights.length) {
                int top = rowY(focus) + scroll - contentTop, area = contentBottom - contentTop;
                if (top < scroll) scroll = top;
                else if (top + heights[focus] > scroll + area) scroll = top + heights[focus] - area;
            }
            return true;
        }
        if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_TAB) {
            int step = (mods & org.lwjgl.glfw.GLFW.GLFW_MOD_SHIFT) != 0 ? TABS.length - 1 : 1, next = (tab + step) % TABS.length;
            turn(next == T_GUIA ? (next + step) % TABS.length : next);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
