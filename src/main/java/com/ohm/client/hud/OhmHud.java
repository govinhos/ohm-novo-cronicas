package com.ohm.client.hud;

import com.ohm.OhmMod;
import com.ohm.campaign.JourneyData;
import com.ohm.client.ClientState;
import com.ohm.client.OhmClient;
import com.ohm.client.cinema.Cinema;
import com.ohm.combat.Technique;
import com.ohm.entity.Rastejante;
import com.ohm.registry.OhmItems;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.List;
import java.util.Set;

/**
 * HUD própria da campanha (doc 19, cores aprovadas): vitais e técnica no canto inferior
 * esquerdo, cinto compacto ao centro, objetivo no alto à direita e a barra do inimigo em
 * foco com vida e postura. Substitui as barras do Minecraft só dentro de Eldhollow.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class OhmHud {
    private static final int VIDA = 0xB64B48, VIGOR = 0xC5AD64, POSTURA = 0xA9BAC8, AETHR = 0xA58AF0, INK = 0xE8DCC0, GOLD = 0xC9A55A;
    private static final Set<ResourceLocation> HIDDEN = Set.of(VanillaGuiLayers.PLAYER_HEALTH, VanillaGuiLayers.ARMOR_LEVEL,
            VanillaGuiLayers.FOOD_LEVEL, VanillaGuiLayers.AIR_LEVEL, VanillaGuiLayers.EXPERIENCE_BAR, VanillaGuiLayers.EXPERIENCE_LEVEL,
            VanillaGuiLayers.HOTBAR, VanillaGuiLayers.VEHICLE_HEALTH, VanillaGuiLayers.JUMP_METER, VanillaGuiLayers.SELECTED_ITEM_NAME);
    private static float shownHp = -1;
    private static Rastejante focus;
    private static long focusSeen;

    private OhmHud() {}

    @SubscribeEvent
    public static void hide(RenderGuiLayerEvent.Pre event) {
        if (ClientState.inCampaign() && HIDDEN.contains(event.getName())) event.setCanceled(true);
    }

    /** Balões de item com as cores do OHM (pergaminho escuro e fio dourado) dentro da campanha. */
    @SubscribeEvent
    public static void tooltipColors(net.neoforged.neoforge.client.event.RenderTooltipEvent.Color event) {
        if (!ClientState.inCampaign()) return;
        event.setBackground(0xF0140F0C);
        event.setBorderStart(0xFFC9A55A);
        event.setBorderEnd(0xFF5A4422);
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || !ClientState.inCampaign() || Cinema.active() || mc.options.hideGui || p.isSpectator()) return;
        JourneyData j = ClientState.journey();
        if (j.stage() < JourneyData.FREE) return;
        GuiGraphics g = event.getGuiGraphics();
        Font font = mc.font;
        int w = g.guiWidth(), h = g.guiHeight();
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        composition(g, font, p, w, h, pt);
        objective(g, font, j, w);
        enemy(g, font, mc, p, w);
    }

    /** Barra ornamentada: moldura escura com fio dourado, rastro claro do dano e pontas em losango. */
    private static void bar(GuiGraphics g, int x, int y, int w, int h, float k, float ghost, int rgb) {
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xD0080606);
        g.renderOutline(x - 2, y - 2, w + 4, h + 4, 0xFF5A4422);
        g.fill(x, y, x + w, y + h, 0xFF1B1714);
        if (ghost > k) g.fill(x, y, x + Math.round(w * Mth.clamp(ghost, 0, 1)), y + h, 0xFFE8DCC0);
        int fw = Math.round(w * Mth.clamp(k, 0, 1));
        g.fill(x, y, x + fw, y + h, 0xFF000000 | rgb);
        g.fill(x, y, x + fw, y + Math.max(1, h / 3), 0x50FFFFFF);
        g.fill(x, y + h - 1, x + fw, y + h, 0x40000000);
        if (h >= 4) {
            for (int side = 0; side < 2; side++) {
                int cx = side == 0 ? x - 3 : x + w + 2, cy = y + h / 2;
                for (int i = 0; i < 4; i++) g.fill(cx - (3 - i), cy - i, cx + (3 - i) + 1, cy - i + 1, 0xFFC9A55A);
                for (int i = 1; i < 4; i++) g.fill(cx - (3 - i), cy + i, cx + (3 - i) + 1, cy + i + 1, 0xFFC9A55A);
            }
        }
    }

    /** Frasco de poção (12x22): rolha, gargalo, bojo de vidro, dose vermelha com a superfície balançando e reflexo. */
    public static void flask(GuiGraphics g, int x, int y, boolean full, float time) {
        g.fill(x + 4, y, x + 8, y + 3, 0xFF7A5634);                       // rolha
        g.fill(x + 4, y + 3, x + 8, y + 6, 0xCC2A2420);                   // gargalo
        g.fill(x + 1, y + 6, x + 11, y + 22, 0xCC1A1410);                 // bojo
        g.fill(x, y + 8, x + 1, y + 20, 0xCC1A1410);
        g.fill(x + 11, y + 8, x + 12, y + 20, 0xCC1A1410);
        g.renderOutline(x + 1, y + 6, 10, 16, 0x806E5A44);
        if (full) {
            int wob = Math.round(Mth.sin(time * 0.12f));
            g.fill(x + 2, y + 10 + wob, x + 10, y + 21, 0xFFB02A34);
            g.fill(x + 2, y + 10 + wob, x + 10, y + 11 + wob, 0xFFE0606A); // superfície
            g.fill(x + 3, y + 15, x + 5, y + 20, 0x40FFD0D0);
        }
        g.fill(x + 2, y + 7, x + 3, y + 13, full ? 0x88FFFFFF : 0x44FFFFFF); // reflexo
    }

    // ------------------------------------------------------------------ composição inferior (doc 19)
    private static ResourceLocation tex(String n) {
        return ResourceLocation.fromNamespaceAndPath(OhmMod.MOD_ID, "textures/gui/hud/" + n + ".png");
    }

    private static final ResourceLocation CORE_FRAME = tex("core_frame"), CORE_LIFE = tex("core_life"), CORE_AETHR = tex("core_aethr"),
            CORE_EMPTY = tex("core_empty"), GLOW = tex("glow"), SLOT = tex("slot"), SLOT_SEL = tex("slot_sel"), TECH = tex("tech"),
            TECH_LIT = tex("tech_lit"), PLATE = tex("plate"), VIGNETTE = tex("vignette");
    private static final int CW = 34, CH = 40;
    private static float lastHp = -1, flash, heal;
    private static int lastSelected = -1;
    private static long selectedAt;

    private static void img(GuiGraphics g, ResourceLocation t, int x, int y, int w, int h) {
        RenderSystem.enableBlend(); // fill() desliga a mistura ao terminar; as texturas precisam dela
        RenderSystem.defaultBlendFunc();
        g.blit(t, x, y, w, h, 0f, 0f, w * 4, h * 4, w * 4, h * 4);
    }

    /** Parte de baixo da textura, de cut (pixels de interface) até o fim: a gema "enche" de baixo para cima. */
    private static void imgFrom(GuiGraphics g, ResourceLocation t, int x, int y, int w, int h, int cut) {
        if (cut >= h) return;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(t, x, y + cut, w, h - cut, 0f, cut * 4f, w * 4, (h - cut) * 4, w * 4, h * 4);
    }

    /** Meia largura do hexágono da gema na linha yy (0..h). */
    private static int halfWidth(int yy, int w, int h) {
        float f = yy / (float) h, hw = w / 2f - 3.5f;
        if (f < 0.27f) return Math.round(hw * f / 0.27f);
        if (f > 0.73f) return Math.round(hw * (1 - f) / 0.27f);
        return Math.round(hw);
    }

    private static void core(GuiGraphics g, int x, int y, float k, float ghost, ResourceLocation fill, int surface, float glowA, int glowRgb) {
        if (glowA > 0.01f) {
            g.setColor(((glowRgb >> 16) & 255) / 255f, ((glowRgb >> 8) & 255) / 255f, (glowRgb & 255) / 255f, glowA);
            img(g, GLOW, x - 14, y - 14, CW + 28, CH + 28);
            g.setColor(1, 1, 1, 1);
        }
        img(g, CORE_EMPTY, x, y, CW, CH);
        if (ghost > k) {
            g.setColor(1, 0.9f, 0.85f, 0.45f);
            imgFrom(g, fill, x, y, CW, CH, Math.round(CH * (1 - Mth.clamp(ghost, 0, 1))));
            g.setColor(1, 1, 1, 1);
        }
        int cut = Math.round(CH * (1 - Mth.clamp(k, 0, 1)));
        imgFrom(g, fill, x, y, CW, CH, cut);
        if (k > 0.02f && k < 0.98f) {
            int hw = halfWidth(cut, CW, CH);
            g.fill(x + CW / 2 - hw, y + cut, x + CW / 2 + hw, y + cut + 1, surface);
        }
        img(g, CORE_FRAME, x, y, CW, CH);
    }

    // ------------------------------------------------------------------ 0.6.6: HUD da prancha combate-01 (doc 013 §5)
    /** Paleta da prancha: fundo azul quase preto, filetes de latão, texto marfim, vida rubi, vigor verde, chefe violeta. */
    private static final int BG = 0xE00C1020, BRASS = 0xFFB48C4C, BRASS_DK = 0xFF5C4526, IVORY = 0xFFF2E6CC,
            RUBY = 0xD0283C, JADE = 0x2FCF7A, AMETHYST = 0x9B3CF0;
    /** Canto superior esquerdo ocupado pelo medalhão e pelas barras (o chefe desce se colidir). */
    private static int topLeftRight = 0, topLeftBottom = 0;

    /** Painel com moldura de latão (filete duplo) sobre o azul escuro. */
    private static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, BG);
        g.renderOutline(x, y, w, h, BRASS);
        g.renderOutline(x + 2, y + 2, w - 4, h - 4, BRASS_DK);
    }

    /** Barra longa da prancha: trilho escuro, preenchimento com brilho no alto, ponta em losango de latão. */
    private static void longBar(GuiGraphics g, int x, int y, int w, int h, float k, float ghost, int rgb) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF05070E);
        g.renderOutline(x - 2, y - 2, w + 4, h + 4, BRASS);
        g.fill(x, y, x + w, y + h, 0xFF141A2E);
        if (ghost > k) g.fill(x, y, x + Math.round(w * Mth.clamp(ghost, 0, 1)), y + h, 0xFFF2E6CC);
        int fw = Math.round(w * Mth.clamp(k, 0, 1));
        g.fill(x, y, x + fw, y + h, 0xFF000000 | rgb);
        g.fill(x, y, x + fw, y + Math.max(1, h / 3), 0x55FFFFFF);
        diamond(g, x + w + 3, y + h / 2, 3, BRASS);
    }

    private static void diamond(GuiGraphics g, int cx, int cy, int r, int col) {
        for (int i = 0; i <= r; i++) g.fill(cx - (r - i), cy - i, cx + (r - i) + 1, cy - i + 1, col);
        for (int i = 1; i <= r; i++) g.fill(cx - (r - i), cy + i, cx + (r - i) + 1, cy + i + 1, col);
    }

    /** Medalhão em losango com a estrela de oito pontas (pixel art desenhado, sem textura). */
    private static void medallion(GuiGraphics g, int cx, int cy, float time) {
        diamond(g, cx, cy, 13, BRASS);
        diamond(g, cx, cy, 11, 0xFF0C1020);
        diamond(g, cx, cy, 9, BRASS_DK);
        diamond(g, cx, cy, 8, 0xFF141A2E);
        int star = 0xFFE8C878;
        g.fill(cx, cy - 7, cx + 1, cy + 8, star);            // vertical
        g.fill(cx - 7, cy, cx + 8, cy + 1, star);            // horizontal
        for (int i = -4; i <= 4; i++) {                       // diagonais mais curtas
            g.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, star);
            g.fill(cx + i, cy - i, cx + i + 1, cy - i + 1, star);
        }
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFF4D8); // núcleo
    }

    /** Ícones de 7x7: coração (vida) e pena (vigor). */
    private static void heart(GuiGraphics g, int x, int y) {
        int c = 0xFFE04050;
        g.fill(x, y + 1, x + 3, y + 4, c); g.fill(x + 4, y + 1, x + 7, y + 4, c);
        g.fill(x + 1, y, x + 3, y + 1, c); g.fill(x + 4, y, x + 6, y + 1, c);
        g.fill(x + 1, y + 4, x + 6, y + 5, c); g.fill(x + 2, y + 5, x + 5, y + 6, c); g.fill(x + 3, y + 6, x + 4, y + 7, c);
    }

    private static void feather(GuiGraphics g, int x, int y) {
        int c = 0xFFE8E0D0;
        for (int i = 0; i < 6; i++) g.fill(x + 6 - i, y + i, x + 7 - i, y + i + 1, 0xFF9A8F78); // haste
        g.fill(x + 3, y, x + 7, y + 2, c); g.fill(x + 2, y + 2, x + 6, y + 4, c); g.fill(x + 1, y + 4, x + 4, y + 5, c);
    }

    private static void keyCap(GuiGraphics g, Font font, String key, int x, int y) {
        int kw = Math.max(11, font.width(key) + 6);
        g.fill(x, y, x + kw, y + 12, 0xFF141A2E);
        g.renderOutline(x, y, kw, 12, IVORY & 0xC0FFFFFF);
        g.drawString(font, key, x + kw / 2 - font.width(key) / 2, y + 2, IVORY, false);
    }

    private static int keyCapW(Font font, String key) { return Math.max(11, font.width(key) + 6); }

    private static void composition(GuiGraphics g, Font font, LocalPlayer p, int w, int h, float pt) {
        RenderSystem.enableBlend();
        float time = p.tickCount + pt;
        // Vida: dano pisca e deixa um rastro claro; cura brilha em ouro.
        float hpNow = p.getHealth();
        if (lastHp >= 0 && hpNow < lastHp - 0.01f) flash = 1;
        if (lastHp >= 0 && hpNow > lastHp + 0.01f) heal = 1;
        lastHp = hpNow;
        float hp = hpNow / p.getMaxHealth();
        if (shownHp < 0 || shownHp < hp) shownHp = hp;
        else shownHp = Math.max(hp, shownHp - 0.004f);
        flash = Math.max(0, flash - 0.02f);
        heal = Math.max(0, heal - 0.015f);
        float low = hp < 0.3f ? (0.25f + 0.15f * Mth.sin(time * 0.25f)) * (1 - hp / 0.3f) : 0;
        float edge = Math.max(flash * 0.55f, low);
        if (edge > 0.01f) {
            g.setColor(0.55f, 0.04f, 0.05f, edge);
            RenderSystem.enableBlend();
            g.blit(VIGNETTE, 0, 0, w, h, 0f, 0f, 256, 144, 256, 144);
            g.setColor(1, 1, 1, 1);
        }
        // ---- superior esquerdo: medalhão, vida rubi, vigor verde (real do Epic Fight), indicadores secundários.
        int mx = 18, my = 18;
        medallion(g, mx, my, time);
        int barX = mx + 20, barW = Mth.clamp(w / 4, 90, 150);
        float stamina = com.ohm.compat.EpicFightBridge.stamina();
        heart(g, barX, my - 11);
        longBar(g, barX + 11, my - 10, barW, 5, hp, shownHp, heal > flash ? 0xE8C878 : RUBY);
        int bottom = my - 2;
        if (stamina >= 0) {
            feather(g, barX, my + 2);
            longBar(g, barX + 11, my + 3, barW, 4, stamina, 0, JADE);
            bottom = my + 10;
        }
        // Secundários, só quando existem: armadura, Aethr com a espada na mão, fôlego debaixo d'água.
        int sx = barX + 11, sy = Math.max(bottom, my + 13) + 3;
        int armor = p.getArmorValue();
        if (armor > 0) { g.drawString(font, "\u25C6" + armor, sx, sy, 0xFFA9BAC8, true); sx += font.width("\u25C6" + armor) + 8; }
        boolean holding = p.getMainHandItem().is(OhmItems.ESPADA_VIAGEM.get());
        int res = ClientState.resonance();
        boolean full = res >= Technique.MAX_CHARGES;
        if (holding) {
            for (int i = 0; i < Technique.MAX_CHARGES; i++) diamond(g, sx + 3 + i * 9, sy + 4, 3, i < res ? 0xFF000000 | AETHR : 0xFF2A2633);
            sx += Technique.MAX_CHARGES * 9 + 6;
        }
        if (p.getAirSupply() < p.getMaxAirSupply()) {
            float air = Math.max(0, p.getAirSupply() / (float) p.getMaxAirSupply());
            g.fill(sx, sy + 3, sx + 30, sy + 5, 0xFF202838);
            g.fill(sx, sy + 3, sx + Math.round(30 * air), sy + 5, 0xFF7FC8E8);
        }
        // 0.6.7 (doc 014 §1): caixa inteira do jogador (medalhão, vida, vigor e a linha de secundários com o fôlego).
        int airEnd = p.getAirSupply() < p.getMaxAirSupply() ? sx + 30 : sx;
        topLeftRight = Math.max(barX + 11 + barW, airEnd);
        topLeftBottom = sy + 10;

        // ---- inferior: poções (esquerda), cinto (centro), teclas (direita). Larguras pelo texto real.
        int n = 9, s = 20, beltW = n * s, y = h - s - 8, x0 = w / 2 - beltW / 2;
        int pots = ClientState.potions();
        boolean blocked = com.ohm.client.OhmClient.GameBus.drinkBlocked();
        String drinkKey = blocked ? "!" : com.ohm.client.OhmClient.DRINK.getTranslatedKeyMessage().getString();
        if (font.width(drinkKey) > 26) drinkKey = font.plainSubstrByWidth(drinkKey, 22) + "\u2026";
        String count = pots + "/3";
        int potW = 8 + 3 * 15 + 6 + 1 + 6 + font.width(count) + 6 + keyCapW(font, drinkKey) + 8;
        // Teclas reais do Epic Fight; o rótulo da esquiva é o da esquiva equipada (sem esquiva: a dica some).
        String dodgeLabel = null, dodgeKey = null, modeLabel = null, modeKey = null;
        if (com.ohm.compat.Compat.epicFight()) {
            int kind = (ClientState.tutorial() >> 16) & 7; // 5 = ROLL, 6 = OTHER (ordem de EpicFightServer.Dodge + 1)
            var dk = Subtitles.efMapping("dodge");
            if (dk != null && (kind == 5 || kind == 6)) {
                dodgeKey = dk.getTranslatedKeyMessage().getString();
                dodgeLabel = Component.translatable(kind == 5 ? "ohm.hud.tecla.rolar" : "ohm.hud.tecla.esquivar").getString();
            }
            var mk = Subtitles.efMapping("mode");
            if (mk != null && !com.ohm.client.Controls.readiness()) { // 0.6.7: na prontidão não há troca manual
                modeKey = mk.getTranslatedKeyMessage().getString();
                modeLabel = Component.translatable(com.ohm.compat.EpicFightBridge.isCombat() ? "ohm.hud.tecla.explorar" : "ohm.hud.tecla.combate").getString();
            }
        }
        int keysW = 0;
        if (dodgeLabel != null) keysW += keyCapW(font, dodgeKey) + 4 + font.width(dodgeLabel) + 10;
        if (modeLabel != null) keysW += keyCapW(font, modeKey) + 4 + font.width(modeLabel) + 10;
        if (keysW > 0) keysW += 6;
        // Falta espaço: as poções sobem para uma linha própria; depois as dicas de tecla se recolhem.
        boolean potsAbove = 8 + potW + 8 + beltW + 8 + keysW + 8 > w;
        if (potsAbove) x0 = Math.max(8, w / 2 - beltW / 2);
        int beltRight = x0 + beltW + 8 + (potsAbove && !p.getOffhandItem().isEmpty() ? s + 12 : 0);
        boolean showKeys = keysW > 0 && w - 8 - keysW > beltRight; // sem lugar: as dicas se recolhem
        // Poções.
        int px = 8, py = potsAbove ? y - 34 : y - 4;
        panel(g, px, py, potW, 28);
        for (int i = 0; i < 3; i++) flask(g, px + 6 + i * 15, py + 3, i < pots, time + i * 9);
        int tx = px + 6 + 3 * 15 + 4;
        g.fill(tx, py + 6, tx + 1, py + 22, BRASS_DK);
        tx += 6;
        g.drawString(font, count, tx, py + 10, pots > 0 ? IVORY : 0xFF8A5A5A, true);
        tx += font.width(count) + 6;
        if (blocked) {
            int kw = keyCapW(font, drinkKey);
            g.fill(tx, py + 8, tx + kw, py + 20, 0xFF4A1010);
            g.renderOutline(tx, py + 8, kw, 12, 0xFFE05050);
            g.drawString(font, drinkKey, tx + kw / 2 - font.width(drinkKey) / 2, py + 10, 0xFFFF9090, false);
        } else keyCap(g, font, drinkKey, tx, py + 8);
        // Cinto: nove casas, seleção dourada.
        int selIdx = p.getInventory().selected;
        if (selIdx != lastSelected) {
            lastSelected = selIdx;
            selectedAt = p.tickCount;
        }
        panel(g, x0 - 4, y - 4, beltW + 8, s + 8);
        for (int i = 0; i < n; i++) {
            int x = x0 + i * s;
            boolean sel = selIdx == i;
            g.fill(x + 1, y + 1, x + s - 1, y + s - 1, 0xFF0A0E1A);
            g.renderOutline(x + 1, y + 1, s - 2, s - 2, sel ? 0xFFE8C060 : 0xFF2A3048);
            if (sel) {
                g.renderOutline(x, y, s, s, 0xFFE8C060);
                g.setColor(0.95f, 0.8f, 0.45f, 0.30f + 0.1f * Mth.sin(time * 0.15f));
                img(g, GLOW, x - 6, y - 6, s + 12, s + 12);
                g.setColor(1, 1, 1, 1);
            }
            ItemStack st = p.getInventory().items.get(i);
            if (!st.isEmpty()) {
                g.renderItem(st, x + 2, y + 2);
                g.renderItemDecorations(font, st, x + 2, y + 2);
            }
        }
        ItemStack off = p.getOffhandItem();
        if (!off.isEmpty()) {
            int ox = potsAbove ? x0 + beltW + 8 : x0 - s - 10;
            if (!potsAbove && ox < px + potW + 4) ox = x0 + beltW + 8; // nunca por cima das poções
            panel(g, ox - 2, y - 2, s + 4, s + 4);
            g.renderItem(off, ox, y);
        }
        // Teclas (direita).
        if (showKeys) {
            int kx = w - 8 - keysW, ky = y - 4;
            {
                panel(g, kx, ky, keysW, 28);
                int cx = kx + 6;
                if (dodgeLabel != null) {
                    keyCap(g, font, dodgeKey, cx, ky + 8);
                    cx += keyCapW(font, dodgeKey) + 4;
                    g.drawString(font, dodgeLabel, cx, ky + 10, IVORY, true);
                    cx += font.width(dodgeLabel) + 10;
                }
                if (modeLabel != null) {
                    keyCap(g, font, modeKey, cx, ky + 8);
                    cx += keyCapW(font, modeKey) + 4;
                    g.drawString(font, modeLabel, cx, ky + 10, IVORY, true);
                }
            }
        }
        // Técnicas: área reservada logo acima do cinto (só com a espada na mão).
        int ty = y - 30, tw = 18, gap = 22, tx0 = w / 2 - (4 * gap - (gap - tw)) / 2;
        if (holding) {
            for (int i = 0; i < 4; i++) {
                int ttx = tx0 + i * gap;
                boolean lit = i == 0 && full;
                if (lit) {
                    g.setColor(0.65f, 0.54f, 0.94f, 0.4f + 0.2f * Mth.sin(time * 0.3f));
                    img(g, GLOW, ttx - 8, ty - 8, tw + 16, tw + 16);
                    g.setColor(1, 1, 1, 1);
                }
                img(g, lit ? TECH_LIT : TECH, ttx, ty, tw, tw);
                if (i == 0) {
                    String key = OhmClient.TECHNIQUE.getTranslatedKeyMessage().getString();
                    g.drawString(font, key, ttx + tw / 2 - font.width(key) / 2, ty + 5, lit ? 0xFFF5ECFF : 0xFFB8A8D8, true);
                } else {
                    g.fill(ttx + tw / 2 - 1, ty + tw / 2 - 1, ttx + tw / 2 + 1, ty + tw / 2 + 1, 0xFF3A3040);
                }
            }
        }
        // Nome do item escolhido: aparece ao trocar e some devagar.
        ItemStack sel = p.getMainHandItem();
        float age = p.tickCount - selectedAt + pt;
        float a = age < 50 ? 1 : Mth.clamp(1 - (age - 50) / 30f, 0, 1);
        if (!sel.isEmpty() && a > 0.05f) {
            Component name = sel.getHoverName();
            g.drawString(font, name, w / 2 - font.width(name) / 2, (holding ? ty : y - 4) - 12, Subtitles.alpha(0xE8DCC0, a), true);
        }
    }

    private static void objective(GuiGraphics g, Font font, JourneyData j, int w) {
        // Uma informação por vez: some durante falas e quando há inimigo por perto (a barra dele ocupa o alto).
        if (Subtitles.speaking()) return;
        Minecraft mcc = Minecraft.getInstance();
        if (mcc.player != null && !mcc.level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, mcc.player.getBoundingBox().inflate(22),
                e -> (e instanceof com.ohm.entity.Devorador) || (e instanceof com.ohm.entity.Rastejante r && r.state() != com.ohm.entity.Rastejante.FLEE)).isEmpty()) return;
        String key = j.objectiveKey();
        if (key == null) return;
        List<FormattedCharSequence> lines = font.split(Component.translatable(key), 150);
        int x = w - 162, y = 10;
        g.fill(x - 6, y - 4, w - 6, y + 12 + lines.size() * 10, 0x70080606);
        g.fill(w - 8, y - 4, w - 6, y + 12 + lines.size() * 10, 0xFF000000 | GOLD);
        g.drawString(font, Component.translatable("ohm.hud.objetivo"), x, y, 0xFF000000 | GOLD, false);
        y += 11;
        for (FormattedCharSequence s : lines) {
            g.drawString(font, s, x, y, 0xFF000000 | INK, false);
            y += 10;
        }
    }

    /**
     * 0.6.7 (doc 014 §1): onde fica a caixa de um inimigo de largura {@code boxW}. Sempre centrada na tela; se a borda
     * esquerda ficar a menos de 20 unidades da caixa do jogador, desce para uma faixa 12 abaixo dela. Nunca comprime
     * contra a direita. Retorna {x, y, desceu}.
     */
    private static int[] band(int w, int boxW, int topY) {
        int left = w / 2 - boxW / 2;
        if (left - topLeftRight >= 20) return new int[] {left, topY, 0};
        boxW = Math.min(boxW, w - 24);
        return new int[] {w / 2 - boxW / 2, topLeftBottom + 12, 1};
    }

    /** Barra do Devorador: vida, estado da cura (o ponto central do confronto) e o órgão exposto. */
    private static boolean boss(GuiGraphics g, Font font, Minecraft mc, LocalPlayer p, int w) {
        com.ohm.entity.Devorador dv = null;
        for (var e : mc.level.getEntitiesOfClass(com.ohm.entity.Devorador.class, p.getBoundingBox().inflate(40))) {
            if (e.isAlive() && e.fighting()) dv = e;
        }
        if (dv == null) return false;
        // 0.6.7 (doc 014 §1): caixa inteira do chefe (nome ampliado, losangos, barra e estado do órgão) centrada na
        // TELA; se não sobrar 20 unidades até a caixa do jogador, o conjunto inteiro desce para baixo dela (+12).
        Component nm = Component.translatable("entity.ohm.devorador_ecos");
        int bw = Mth.clamp(w / 2 - 20, 120, 300);
        int statusW = Math.max(font.width(Component.translatable("ohm.hud.boss.orgao")),
                Math.max(font.width(Component.translatable("ohm.hud.boss.bloqueada")), font.width(Component.translatable("ohm.hud.boss.cura"))));
        int boxW = Math.max(bw + 16, Math.max(Math.round(font.width(nm) * 1.25f), statusW));
        int[] at = band(w, boxW, 8);
        if (at[2] == 1) bw = Math.min(bw, w - 40);
        int x = w / 2 - bw / 2, y = at[1];
        int cx = x + bw / 2;
        Component name = Component.translatable("entity.ohm.devorador_ecos");
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(1.25f, 1.25f, 1);
        g.drawString(font, name, -font.width(name) / 2, 0, IVORY, true);
        g.pose().popPose();
        float hp = dv.getHealth() / dv.getMaxHealth();
        diamond(g, x - 5, y + 16, 3, 0xFF000000 | AMETHYST);
        longBar(g, x, y + 14, bw, 5, hp, 0, AMETHYST);
        g.fill(x + bw / 2, y + 13, x + bw / 2 + 1, y + 20, 0x80F5ECD8); // marca da segunda fase
        y += 4; // espaço do sinal de vulnerabilidade logo abaixo da barra
        Component st;
        int col;
        if (dv.exposed()) {
            st = Component.translatable("ohm.hud.boss.orgao");
            int a = (int) (200 + 55 * Mth.sin(p.tickCount * 0.6f));
            col = (a << 24) | 0xC7869E;
        } else if (dv.healBlocked()) {
            st = Component.translatable("ohm.hud.boss.bloqueada");
            col = 0xFFC9A55A;
        } else {
            st = Component.translatable("ohm.hud.boss.cura");
            col = 0xFFA58AF0;
        }
        g.drawString(font, st, cx - font.width(st) / 2, y + 20, col, true);
        return true;
    }

    private static void enemy(GuiGraphics g, Font font, Minecraft mc, LocalPlayer p, int w) {
        if (boss(g, font, mc, p, w)) return;
        if (mc.crosshairPickEntity instanceof Rastejante r) {
            focus = r;
            focusSeen = p.tickCount;
        }
        if (focus == null) {
            for (Rastejante r : mc.level.getEntitiesOfClass(Rastejante.class, p.getBoundingBox().inflate(10))) {
                if (r.state() != Rastejante.IDLE && r.state() != Rastejante.HOME) {
                    focus = r;
                    focusSeen = p.tickCount;
                }
            }
        }
        if (focus == null || !focus.isAlive() || focus.isRemoved() || p.tickCount - focusSeen > 200 || focus.distanceTo(p) > 24) {
            focus = null;
            return;
        }
        Component name = focus.getDisplayName();
        // 0.6.7: mesma regra do chefe (Sílex e Rastejantes): caixa medida, centrada na tela, ou inteira abaixo do jogador.
        int boxW = Math.max(180, Math.max(font.width(name), font.width(Component.translatable("ohm.hud.postura_quebrada"))));
        int bw = Math.min(180, w - 40), x = w / 2 - bw / 2, y = band(w, boxW, 14)[1];
        g.drawString(font, name, w / 2 - font.width(name) / 2, y, 0xFFE0D2B8, true);
        bar(g, x, y + 11, bw, 5, focus.getHealth() / focus.getMaxHealth(), 0, VIDA);
        float post = focus.posture() / Rastejante.MAX_POSTURE;
        boolean broken = focus.state() == Rastejante.BROKEN;
        bar(g, x + 20, y + 19, bw - 40, 3, post, 0, broken ? 0xF5ECD8 : POSTURA);
        if (focus.exposed()) {
            Component t = Component.translatable(broken ? "ohm.hud.postura_quebrada" : "ohm.hud.exposto");
            int a = (int) (200 + 55 * Mth.sin(p.tickCount * 0.6f));
            g.drawString(font, t, w / 2 - font.width(t) / 2, y + 25, (a << 24) | 0xC7869E, true);
        }
    }
}
