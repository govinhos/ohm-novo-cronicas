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

import java.util.List;

/**
 * Ficha do viajante (tecla E na campanha): equipamento e inventário à direita, sobre o mesmo
 * contêiner do jogador — toda movimentação passa pela validação do servidor — e, à esquerda,
 * as abas Povo, Atributos e Técnicas.
 */
public class FichaScreen extends AbstractContainerScreen<InventoryMenu> {
    private static final String[] TABS = {"povo", "atributos", "tecnicas"};
    private static final int PANEL = 168, GOLD = 0xFFC9A55A, INK = 0xFFE8DCC0, MUTED = 0xFF9A8F78;
    private final Player player;
    private int tab;
    private float mx, my;

    public FichaScreen(Player player) {
        super(player.inventoryMenu, player.getInventory(), Component.translatable("ohm.ficha.titulo"));
        this.player = player;
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        leftPos = (width - imageWidth + PANEL) / 2;
        titleLabelX = 98;
        titleLabelY = 6;
        inventoryLabelY = 73;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float pt) {
        this.mx = mouseX;
        this.my = mouseY;
        super.render(g, mouseX, mouseY, pt);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        // Painel principal: couro escuro com fio dourado.
        frame(g, x, y, imageWidth, imageHeight);
        frame(g, x - PANEL - 4, y, PANEL, imageHeight);
        for (Slot s : menu.slots) {
            int sx = x + s.x - 1, sy = y + s.y - 1;
            g.fill(sx, sy, sx + 18, sy + 18, 0xFF0E0B09);
            g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF221B15);
        }
        // Retrato do viajante (o próprio avatar por povo).
        g.fill(x + 26, y + 8, x + 75, y + 78, 0xFF0B0908);
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, x + 26, y + 8, x + 75, y + 78, 30, 0.0625f, mx, my, player);
        // Abas.
        int tx = x - PANEL - 4 + 6;
        for (int i = 0; i < TABS.length; i++) {
            Component c = Component.translatable("ohm.ficha.aba." + TABS[i]);
            int w = (PANEL - 12) / 3;
            boolean sel = i == tab;
            g.fill(tx + i * w, y + 6, tx + (i + 1) * w - 2, y + 20, sel ? 0xFF3A2C1C : 0xFF1A1511);
            if (sel) g.fill(tx + i * w, y + 19, tx + (i + 1) * w - 2, y + 20, GOLD);
            g.drawString(font, c, tx + i * w + (w - 2 - font.width(c)) / 2, y + 10, sel ? 0xFFFFF0C8 : MUTED, false);
        }
        int cy = y + 28;
        switch (tab) {
            case 0 -> povo(g, tx, cy);
            case 1 -> atributos(g, tx, cy);
            default -> tecnicas(g, tx, cy);
        }
    }

    private void frame(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFF000000);
        g.fill(x, y, x + w, y + h, 0xF0161210);
        g.renderOutline(x - 1, y - 1, w + 2, h + 2, 0xFF5A4A30);
        g.fill(x + 4, y, x + w - 4, y + 1, GOLD);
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
        y = para(g, Component.translatable("ohm.povo." + p.race().id + ".desc"), x, y, PANEL - 14, 0xFFBDB09A) + 4;
        y = line(g, x, y, "origem", "ohm.origem." + Catalog.ORIGINS[p.get(OhmProfile.ORIGIN)]);
        y = line(g, x, y, "antecedente", "ohm.antecedente." + Catalog.BACKGROUNDS[p.get(OhmProfile.BACKGROUND)]);
        y = line(g, x, y, "predisposicao", "ohm.predisposicao." + Catalog.PREDISPOSITIONS[p.get(OhmProfile.PREDISPOSITION)]);
        line(g, x, y, "motivacao", "ohm.motivacao." + Catalog.MOTIVATIONS[p.get(OhmProfile.MOTIVATION)]);
    }

    private int line(GuiGraphics g, int x, int y, String field, String valueKey) {
        g.drawString(font, Component.translatable("ohm.criacao.campo." + field), x, y, MUTED, false);
        g.drawString(font, Component.translatable(valueKey), x + 70, y, INK, false);
        return y + 11;
    }

    private void atributos(GuiGraphics g, int x, int y) {
        y = stat(g, x, y, "vida", String.format("%.0f / %.0f", player.getHealth(), player.getMaxHealth()));
        y = stat(g, x, y, "vigor", player.getFoodData().getFoodLevel() + " / 20");
        y = stat(g, x, y, "ataque", fmt(Attributes.ATTACK_DAMAGE));
        y = stat(g, x, y, "cadencia", fmt(Attributes.ATTACK_SPEED) + "/s");
        y = stat(g, x, y, "alcance", fmt(Attributes.ENTITY_INTERACTION_RANGE));
        y = stat(g, x, y, "armadura", fmt(Attributes.ARMOR));
        y = stat(g, x, y, "movimento", String.format("%.2f", player.getAttributeValue(Attributes.MOVEMENT_SPEED) * 43.17) + " b/s");
        y += 6;
        para(g, Component.translatable("ohm.ficha.energia"), x, y, PANEL - 14, 0xFFB8A8D8);
    }

    private String fmt(Holder<Attribute> a) {
        return String.format("%.1f", player.getAttributeValue(a));
    }

    private int stat(GuiGraphics g, int x, int y, String key, String value) {
        g.drawString(font, Component.translatable("ohm.ficha.atributo." + key), x, y, MUTED, false);
        g.drawString(font, value, x + PANEL - 14 - font.width(value), y, INK, false);
        g.fill(x, y + 9, x + PANEL - 14, y + 10, 0x303A2C1C);
        return y + 12;
    }

    private void tecnicas(GuiGraphics g, int x, int y) {
        g.drawString(font, Component.translatable("ohm.tecnica.corte"), x, y, 0xFFD8CCF5, false);
        String key = OhmClient.TECHNIQUE.getTranslatedKeyMessage().getString();
        g.drawString(font, "[" + key + "]", x + PANEL - 14 - font.width("[" + key + "]"), y, 0xFFA58AF0, false);
        y += 11;
        y = para(g, Component.translatable("ohm.tecnica.corte.desc"), x, y, PANEL - 14, 0xFFBDB09A) + 4;
        int res = ClientState.resonance();
        g.drawString(font, Component.translatable("ohm.tecnica.cargas"), x, y, MUTED, false);
        for (int i = 0; i < Technique.MAX_CHARGES; i++) {
            g.fill(x + 60 + i * 9, y + 1, x + 66 + i * 9, y + 7, i < res ? 0xFFA58AF0 : 0xFF2A2633);
        }
        y += 16;
        g.drawString(font, Component.translatable("ohm.tecnica.manifestacao"), x, y, 0xFF6E6878, false);
        y += 10;
        para(g, Component.translatable("ohm.tecnica.manifestacao.desc"), x, y, PANEL - 14, 0xFF6E6878);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, Component.translatable("ohm.ficha.equipamento"), 8 + 18 + 2, -10 + 2, GOLD, false);
        g.drawString(font, Component.translatable("ohm.ficha.bolsa"), 98, 8, MUTED, false);
        g.drawString(font, Component.translatable("ohm.ficha.inventario"), 8, 73, MUTED, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int tx = leftPos - PANEL - 4 + 6, w = (PANEL - 12) / 3;
        if (mouseY >= topPos + 6 && mouseY < topPos + 20 && mouseX >= tx && mouseX < tx + w * 3) {
            tab = (int) ((mouseX - tx) / w);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        boolean inPanel = mouseX >= left - PANEL - 4 && mouseX < left && mouseY >= top && mouseY < top + imageHeight;
        return !inPanel && super.hasClickedOutside(mouseX, mouseY, left, top, button);
    }
}
