package com.ohm.client.ficha;

import com.ohm.client.ClientState;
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
    private static final String[] TABS = {"equipamentos", "povo", "atributos", "tecnicas", "jornada", "teclas"};
    private static final int T_EQUIP = 0, T_JORNADA = 4, T_TECLAS = 5;
    /** Tela estreita (GUI grande): abas no alto e uma página de cada vez (texto OU equipamento), nada sai da tela. */
    private boolean compact;
    private static final int RIGHT = 174, GAP = 6, TAB_W = 58, TAB_H = 18;
    private net.minecraft.client.gui.components.Button replay, controls;
    /** Larguras do painel esquerdo e do centro: encolhem em telas estreitas (720p com escala 3). */
    private int PANEL = 162, MID = 104;
    private static final int GOLD = 0xFFC9A55A, INK = 0xFFE8DCC0, MUTED = 0xFF9A8F78;
    private static final ResourceLocation SLOT = hud("slot"), CORNER = hud("corner"), PEDESTAL = hud("pedestal"), GLOW = hud("glow");
    private static Field SX, SY;
    private final Player player;
    private final int[][] original;
    private int tab;
    private float mx, my;

    private static ResourceLocation hud(String n) {
        return ResourceLocation.fromNamespaceAndPath(OhmMod.MOD_ID, "textures/gui/hud/" + n + ".png");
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

    private int midX() {
        return compact ? 0 : PANEL + GAP;
    }

    private int rightX() {
        return compact ? MID + GAP : PANEL + GAP + MID + GAP;
    }

    @Override
    protected void init() {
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
        replay = addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.translatable("ohm.ficha.rever"),
                b -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.ohm.net.Payloads.Action("tutorial", 0)))
                .bounds(leftPos + 8, topPos + imageHeight - 26, PANEL - 16, 18).build());
        controls = addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.translatable("ohm.ficha.controles"),
                b -> minecraft.setScreen(new net.minecraft.client.gui.screens.options.controls.KeyBindsScreen(this, minecraft.options)))
                .bounds(leftPos + 8, topPos + imageHeight - 26, PANEL - 16, 18).build());
        replay.visible = controls.visible = false;
        inventoryLabelX = -9999;
        layoutSlots();
    }

    /** Posição dos espaços reais (um lugar só para cada; nada duplicado). Na tela estreita, só na aba Equipamentos. */
    private void layoutSlots() {
        boolean hide = compact && tab != T_EQUIP;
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
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float pt) {
        // Sem o desfoque do Minecraft: escurece o mundo com um degradê quente.
        g.fillGradient(0, 0, width, height, 0xB0080605, 0xE0040302);
        renderBg(g, pt, mouseX, mouseY);
    }

    @Override
    protected void renderSlot(GuiGraphics g, Slot slot) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(SLOT, slot.x - 1, slot.y - 1, 18, 18, 0f, 0f, 80, 80, 80, 80);
        super.renderSlot(g, slot);
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        boolean showPanel = !compact || tab != T_EQUIP, showInv = !compact || tab == T_EQUIP;
        RenderSystem.enableBlend();
        if (showPanel) frame(g, x, y, PANEL, imageHeight);
        if (showInv) {
            frame(g, x + midX(), y, MID, imageHeight);
            frame(g, x + rightX(), y, RIGHT, imageHeight);
        }
        // Título no alto, como um cabeçalho de livro (na tela estreita o lugar é das abas).
        Component t = Component.translatable("ohm.ficha.titulo");
        if (!compact) g.drawString(font, t, x + imageWidth / 2 - font.width(t) / 2, y - 14, GOLD, true);
        tabs(g, x, y);
        if (showInv) inventoryView(g, x, y);
        if (!showPanel) {
            replay.visible = controls.visible = false;
            return;
        }
        int tx = x + 6;
        Component head = Component.translatable("ohm.ficha.aba." + TABS[tab]);
        g.drawString(font, head, tx + 2, y + 10, GOLD, false);
        g.fill(tx, y + 21, x + PANEL - 6, y + 22, 0x605A4422);
        int cy = y + 30;
        replay.visible = tab == T_JORNADA;
        controls.visible = tab == T_TECLAS;
        switch (tab) {
            case T_EQUIP -> equipamentos(g, tx + 2, cy);
            case 1 -> povo(g, tx + 2, cy);
            case 2 -> atributos(g, tx + 2, cy);
            case 3 -> tecnicas(g, tx + 2, cy);
            case T_JORNADA -> jornada(g, tx + 2, cy);
            default -> teclas(g, tx + 2, cy);
        }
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
            g.fill(bx, by, ex, ey, sel ? 0xF03A2C1C : 0xE01A1511);
            if (compact) g.fill(bx, ey - 2, ex, ey, sel ? GOLD : 0xFF4A3B28);
            else g.fill(bx, by, bx + 2, ey, sel ? GOLD : 0xFF4A3B28);
            g.fill(bx, by, ex, by + 1, 0x805A4422);
            int inner = ex - bx - 6;
            float sc = Math.min(1f, inner / (float) font.width(c));
            g.pose().pushPose();
            g.pose().translate(compact ? bx + (ex - bx - font.width(c) * sc) / 2f : bx + 5, by + (ey - by - 8 * sc) / 2f, 0);
            g.pose().scale(sc, sc, 1);
            g.drawString(font, c, 0, 0, sel ? 0xFFFFF0C8 : MUTED, false);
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
        g.blit(PEDESTAL, cx + 18, y + 150, 68, 20, 0f, 0f, 384, 112, 384, 112);
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, cx + 26, y + 26, cx + MID - 26, y + 166, 44, 0.0625f, mx, my, player);
        Component eq = Component.translatable("ohm.ficha.equipamento");
        g.drawString(font, eq, cx + MID / 2 - font.width(eq) / 2, y + 12, GOLD, false);
        g.fill(cx + 12, y + 24, cx + MID - 12, y + 25, 0x605A4422);
        // Direita: rótulos e detalhes do item sob o cursor.
        int rx = x + rightX() + 6;
        g.drawString(font, Component.translatable("ohm.ficha.bolsa"), rx, y + 22, GOLD, false);
        g.drawString(font, Component.translatable("ohm.ficha.cinto"), rx, y + 34 + 3 * 18 + 6, GOLD, false);
        details(g, rx, y + 34 + 4 * 18 + 26);
    }

    private void details(GuiGraphics g, int x, int y) {
        g.fill(x, y - 6, x + RIGHT - 12, y - 5, 0x605A4422);
        ItemStack st = hoveredSlot != null ? hoveredSlot.getItem() : ItemStack.EMPTY;
        if (st.isEmpty()) {
            para(g, Component.translatable("ohm.ficha.detalhes.vazio"), x, y, RIGHT - 12, 0xFF6E6450);
            return;
        }
        List<Component> lines = st.getTooltipLines(Item.TooltipContext.of(player.level()), player, TooltipFlag.NORMAL);
        int maxY = topPos + imageHeight - 10;
        for (int i = 0; i < lines.size() && y < maxY; i++) {
            y = para(g, lines.get(i), x, y, RIGHT - 12, i == 0 ? 0xFFFFF0C8 : 0xFFBDB09A) + (i == 0 ? 3 : 0);
        }
    }

    @Override
    protected void renderTooltip(GuiGraphics g, int x, int y) {
        // Os detalhes já aparecem no painel da direita; o balão só aparece com item na mão do cursor.
        if (!menu.getCarried().isEmpty()) super.renderTooltip(g, x, y);
    }

    private void frame(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xE0000000);
        g.fillGradient(x, y, x + w, y + h, 0xF01C1612, 0xF00E0B09);
        g.renderOutline(x - 1, y - 1, w + 2, h + 2, 0xFF3A2C18);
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

    private void povo(GuiGraphics g, int x, int y) {
        OhmProfile p = ClientState.profileOf(player.getUUID());
        if (p == null) p = OhmProfile.DEFAULT;
        g.drawString(font, Component.literal(p.name()), x, y, GOLD, false);
        y += 11;
        g.drawString(font, Component.translatable("ohm.povo." + p.race().id), x, y, INK, false);
        y += 10;
        y = para(g, Component.translatable("ohm.povo." + p.race().id + ".desc"), x, y, PANEL - 18, 0xFFBDB09A) + 4;
        y = line(g, x, y, "origem", "ohm.origem." + Catalog.ORIGINS[p.get(OhmProfile.ORIGIN)]);
        y = line(g, x, y, "antecedente", "ohm.antecedente." + Catalog.BACKGROUNDS[p.get(OhmProfile.BACKGROUND)]);
        y = line(g, x, y, "predisposicao", "ohm.predisposicao." + Catalog.PREDISPOSITIONS[p.get(OhmProfile.PREDISPOSITION)]);
        line(g, x, y, "motivacao", "ohm.motivacao." + Catalog.MOTIVATIONS[p.get(OhmProfile.MOTIVATION)]);
    }

    private int line(GuiGraphics g, int x, int y, String field, String valueKey) {
        g.drawString(font, Component.translatable("ohm.criacao.campo." + field), x, y, MUTED, false);
        Component v = Component.translatable(valueKey);
        Component l = Component.translatable("ohm.criacao.campo." + field);
        if (font.width(l) + font.width(v) + 6 > PANEL - 18) {
            y += 9; // não cabe na mesma linha: valor embaixo, alinhado à direita
        }
        g.drawString(font, v, x + PANEL - 18 - font.width(v), y, INK, false);
        return y + 11;
    }

    private void atributos(GuiGraphics g, int x, int y) {
        y = stat(g, x, y, "vida", String.format("%.0f / %.0f", player.getHealth(), player.getMaxHealth()));
        y = stat(g, x, y, "ataque", fmt(Attributes.ATTACK_DAMAGE));
        y = stat(g, x, y, "cadencia", fmt(Attributes.ATTACK_SPEED) + "/s");
        y = stat(g, x, y, "alcance", fmt(Attributes.ENTITY_INTERACTION_RANGE));
        y = stat(g, x, y, "armadura", fmt(Attributes.ARMOR));
        y = stat(g, x, y, "movimento", String.format("%.2f", player.getAttributeValue(Attributes.MOVEMENT_SPEED) * 43.17) + " b/s");
        y += 6;
        para(g, Component.translatable("ohm.ficha.energia"), x, y, PANEL - 18, 0xFFB8A8D8);
    }

    private String fmt(Holder<Attribute> a) {
        return String.format("%.1f", player.getAttributeValue(a));
    }

    private int stat(GuiGraphics g, int x, int y, String key, String value) {
        g.drawString(font, Component.translatable("ohm.ficha.atributo." + key), x, y, MUTED, false);
        g.drawString(font, value, x + PANEL - 18 - font.width(value), y, INK, false);
        g.fill(x, y + 9, x + PANEL - 18, y + 10, 0x303A2C1C);
        return y + 12;
    }

    private void tecnicas(GuiGraphics g, int x, int y) {
        g.drawString(font, Component.translatable("ohm.tecnica.corte"), x, y, 0xFFD8CCF5, false);
        String key = OhmClient.TECHNIQUE.getTranslatedKeyMessage().getString();
        g.drawString(font, "[" + key + "]", x + PANEL - 18 - font.width("[" + key + "]"), y, 0xFFA58AF0, false);
        y += 11;
        y = para(g, Component.translatable("ohm.tecnica.corte.desc"), x, y, PANEL - 18, 0xFFBDB09A) + 4;
        int res = ClientState.resonance();
        g.drawString(font, Component.translatable("ohm.tecnica.cargas"), x, y, MUTED, false);
        for (int i = 0; i < Technique.MAX_CHARGES; i++) {
            g.fill(x + 60 + i * 9, y + 1, x + 66 + i * 9, y + 7, i < res ? 0xFFA58AF0 : 0xFF2A2633);
        }
        y += 16;
        g.drawString(font, Component.translatable("ohm.tecnica.manifestacao"), x, y, 0xFF6E6878, false);
        y += 10;
        para(g, Component.translatable("ohm.tecnica.manifestacao.desc"), x, y, PANEL - 18, 0xFF6E6878);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
    }

    /** Jornada: objetivo atual, estojo de poções com a tecla e a revisão do tutorial. */
    private void jornada(GuiGraphics g, int x, int y) {
        var j = ClientState.journey();
        String obj = j == null ? null : j.objectiveKey();
        g.drawString(font, Component.translatable("ohm.ficha.objetivo"), x, y, MUTED, false);
        y += 10;
        y = para(g, Component.translatable(obj == null ? "ohm.ficha.objetivo.livre" : obj), x, y, PANEL - 18, INK) + 8;
        g.drawString(font, Component.translatable("ohm.ficha.estojo"), x, y, MUTED, false);
        String k = OhmClient.GameBus.drinkBlocked() ? Component.translatable("ohm.ficha.tecla.conflito").getString()
                : "[" + OhmClient.DRINK.getTranslatedKeyMessage().getString() + "]";
        g.drawString(font, k, x + PANEL - 18 - font.width(k), y, 0xFFE8A0A0, false);
        y += 12;
        int pots = ClientState.potions();
        for (int i = 0; i < 3; i++) com.ohm.client.hud.OhmHud.flask(g, x + i * 16, y, i < pots, player.tickCount + i * 7);
        y += 24;
        para(g, Component.translatable("ohm.ficha.estojo.desc"), x, y, PANEL - 18, 0xFFBDB09A);
    }

    /**
     * Equipamentos (0.6.5.1): lista o que está em cada espaço real. Os espaços em si ficam no centro, ao redor do
     * retrato (nunca duplicados aqui); na tela estreita a aba mostra a página do retrato com eles.
     */
    private void equipamentos(GuiGraphics g, int x, int y) {
        net.minecraft.world.entity.EquipmentSlot[] slots = {net.minecraft.world.entity.EquipmentSlot.MAINHAND,
                net.minecraft.world.entity.EquipmentSlot.OFFHAND, net.minecraft.world.entity.EquipmentSlot.HEAD,
                net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.LEGS,
                net.minecraft.world.entity.EquipmentSlot.FEET};
        for (var es : slots) {
            g.drawString(font, Component.translatable("ohm.ficha.espaco." + es.getName()), x, y, MUTED, false);
            ItemStack st = player.getItemBySlot(es);
            String v = st.isEmpty() ? Component.translatable("ohm.ficha.espaco.vazio").getString() : st.getHoverName().getString();
            int room = PANEL - 18 - 52;
            if (font.width(v) > room) v = font.plainSubstrByWidth(v, room - 6) + "…";
            g.drawString(font, v, x + PANEL - 18 - font.width(v), y, st.isEmpty() ? 0xFF6E6450 : INK, false);
            g.fill(x, y + 9, x + PANEL - 18, y + 10, 0x303A2C1C);
            y += 13;
        }
        y += 4;
        para(g, Component.translatable("ohm.ficha.equipamentos.desc"), x, y, PANEL - 18, 0xFFBDB09A);
    }

    /** Teclas: as que a campanha usa, com o nome atual de cada uma, e o atalho para Controles. */
    private void teclas(GuiGraphics g, int x, int y) {
        var o = minecraft.options;
        y = key(g, x, y, "ohm.tecla.pocao", OhmClient.DRINK);
        y = key(g, x, y, "ohm.tecla.tecnica", OhmClient.TECHNIQUE);
        y = key(g, x, y, "ohm.tecla.avancar", com.ohm.client.hud.Subtitles.ADVANCE);
        y = key(g, x, y, "ohm.ficha.tecla.ataque", o.keyAttack);
        y = key(g, x, y, "ohm.ficha.tecla.usar", o.keyUse);
        if (com.ohm.compat.Compat.epicFight()) {
            var d = com.ohm.client.hud.Subtitles.efMapping("dodge");
            var m = com.ohm.client.hud.Subtitles.efMapping("mode");
            y = key(g, x, y, "ohm.ficha.tecla.esquiva", d);
            y = key(g, x, y, "ohm.ficha.tecla.modo", m);
            key(g, x, y, "ohm.ficha.tecla.guarda", o.keyUse); // guarda/aparo do Epic Fight: segurar usar
        }
    }

    private int key(GuiGraphics g, int x, int y, String label, net.minecraft.client.KeyMapping k) {
        g.drawString(font, Component.translatable(label), x, y, MUTED, false);
        String v = k == null ? "—" : "[" + k.getTranslatedKeyMessage().getString() + "]";
        g.drawString(font, v, x + PANEL - 18 - font.width(v), y, INK, false);
        g.fill(x, y + 9, x + PANEL - 18, y + 10, 0x303A2C1C);
        return y + 13;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (int i = 0; i < TABS.length; i++) {
            int[] r = tabRect(i);
            if (mouseX >= r[0] && mouseX < r[2] && mouseY >= r[1] && mouseY < r[3]) {
                if (tab != i) {
                    tab = i;
                    layoutSlots(); // na tela estreita os espaços entram/saem com a página
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
