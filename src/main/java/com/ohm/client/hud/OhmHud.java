package com.ohm.client.hud;

import com.ohm.OhmMod;
import com.ohm.campaign.JourneyData;
import com.ohm.client.ClientState;
import com.ohm.client.OhmClient;
import com.ohm.client.cinema.Cinema;
import com.ohm.combat.Poised;
import com.ohm.combat.Technique;
import com.ohm.entity.Rastejante;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.Set;

/**
 * HUD própria da campanha (doc 19, cores aprovadas): vitais e técnica no canto inferior
 * esquerdo, cinto compacto ao centro, objetivo no alto à direita e a barra do inimigo em
 * foco com vida e postura. Substitui as barras do Minecraft só dentro de Eldhollow.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class OhmHud {
    /** Quando o frasco foi entregue (ms): a HUD o ilumina uma vez. */
    public static long flaskAt;

    private static final int VIDA = 0xB64B48, VIGOR = 0xC5AD64, POSTURA = 0xA9BAC8, AETHR = 0xA58AF0, INK = 0xE8DCC0, GOLD = 0xC9A55A;
    private static final Set<ResourceLocation> HIDDEN = Set.of(VanillaGuiLayers.PLAYER_HEALTH, VanillaGuiLayers.ARMOR_LEVEL,
            VanillaGuiLayers.FOOD_LEVEL, VanillaGuiLayers.AIR_LEVEL, VanillaGuiLayers.EXPERIENCE_BAR, VanillaGuiLayers.EXPERIENCE_LEVEL,
            VanillaGuiLayers.HOTBAR, VanillaGuiLayers.VEHICLE_HEALTH, VanillaGuiLayers.JUMP_METER, VanillaGuiLayers.SELECTED_ITEM_NAME);
    private static float shownHp = -1;
    private static net.minecraft.world.entity.LivingEntity focus;
    private static long focusSeen;

    private OhmHud() {}

    @SubscribeEvent
    public static void hide(RenderGuiLayerEvent.Pre event) {
        if (!ClientState.inCampaign()) return;
        ResourceLocation n = event.getName();
        if (HIDDEN.contains(n)) {
            event.setCanceled(true);
            return;
        }
        // Ficha aberta: o HUD do mundo fica suspenso (doc 015 §4).
        if (Minecraft.getInstance().screen instanceof com.ohm.client.ficha.FichaScreen) {
            event.setCanceled(true);
            return;
        }
        // 0.7.0 (doc 015 §4): indicadores do Epic Fight duplicados (vigor, modo, alvo) somem só enquanto a HUD do
        // OHM aparece; cada camada é registrada uma vez no log antes de esconder, para conferir o que foi oculto.
        if ("epicfight".equals(n.getNamespace()) && ohmHudShown()) {
            if (EF_LAYERS.add(n)) OhmMod.LOGGER.info("[OHM] HUD: camada do Epic Fight ocultada: {}", n);
            event.setCanceled(true);
        }
    }

    private static final java.util.Set<ResourceLocation> EF_LAYERS = new java.util.HashSet<>();

    private static boolean ohmHudShown() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && !Cinema.active() && !mc.options.hideGui && ClientState.journey().stage() >= JourneyData.FREE;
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
        if (mc.screen instanceof com.ohm.client.ficha.FichaScreen) return; // doc 015 §4: ficha suspende o HUD do mundo
        JourneyData j = ClientState.journey();
        if (j.stage() < JourneyData.FREE) return;
        GuiGraphics g = event.getGuiGraphics();
        Font font = mc.font;
        int w = g.guiWidth(), h = g.guiHeight();
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        composition(g, font, p, w, h, pt);
        // 0.9.1: o canto do mapa some durante falas, telas de lição e no pátio (que tem o próprio quadro); em luta vira bússola.
        boolean quiet = Subtitles.speaking() || Subtitles.inConversation() || mc.screen instanceof LessonScreen || mc.screen instanceof com.ohm.client.map.MapScreen;
        boolean calm = !quiet && calm(mc, p);
        int[] box = quiet || com.ohm.client.ClientGuild.inYard() ? new int[] {w - 6, 6} : com.ohm.client.map.MapHud.render(g, font, p, w, h, !calm, pt);
        LanternHud.render(g, font, p, w, h, calm, box[0], box[1], pt);
        enemy(g, font, mc, p, w);
        if (!quiet && !com.ohm.client.ClientGuild.inYard()) LessonHud.render(g, font, p, w, h, pt);
        if (mc.screen == null) com.ohm.client.yard.EffectsScreen.panel(g, font, w, h);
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
            RUBY = 0xD0283C, JADE = 0x2FCF7A, ENERGY_BLUE = 0x4F86E8, AMETHYST = 0x9B3CF0;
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

    static void keyCap(GuiGraphics g, Font font, String key, int x, int y) {
        int kw = Math.max(11, font.width(key) + 6);
        g.fill(x, y, x + kw, y + 12, 0xFF141A2E);
        g.renderOutline(x, y, kw, 12, IVORY & 0xC0FFFFFF);
        g.drawString(font, key, x + kw / 2 - font.width(key) / 2, y + 2, IVORY, false);
    }

    static int keyCapW(Font font, String key) { return Math.max(11, font.width(key) + 6); }

    /**
     * 0.7.0 (doc 015 §4, prancha HUD/combate-01): o centro fica livre para os sinais do inimigo.
     * Inferior esquerdo: medalhão + vida rubi, vigor jade e Energia azul, e um único frasco com o número restante.
     * Inferior direito: a técnica com três entalhes de carga no próprio ícone. Centro inferior: cinto compacto,
     * que se recolhe com inimigo por perto e volta ao trocar de item.
     */
    private static void composition(GuiGraphics g, Font font, LocalPlayer p, int w, int h, float pt) {
        RenderSystem.enableBlend();
        float time = p.tickCount + pt;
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
        // O alto fica todo para o chefe e os inimigos: a regra de faixa (band) passa a centrar sempre.
        topLeftRight = 0;
        topLeftBottom = 0;

        // ---- inferior esquerdo: medalhão, três barras e o frasco.
        int barW = Mth.clamp(w / 5, 80, 130);
        int mx = 22, my = h - 26;
        medallion(g, mx, my, time);
        int bx = mx + 20;
        heart(g, bx, my - 15);
        longBar(g, bx + 11, my - 14, barW, 5, hp, shownHp, heal > flash ? 0xE8C878 : RUBY);
        float stamina = com.ohm.compat.EpicFightBridge.stamina();
        if (stamina >= 0) {
            boolean denied = p.tickCount - com.ohm.client.CombatIntent.deniedAt < 10; // golpe negado por falta de vigor
            feather(g, bx, my - 4);
            longBar(g, bx + 11, my - 3, Math.round(barW * 0.85f), 4, stamina, 0, denied && (p.tickCount / 2) % 2 == 0 ? 0xE05050 : JADE);
        }
        if (stamina >= 0 && bodyPays(com.ohm.combat.Arms.of(p.getMainHandItem()))) { // quanto custa uma esquiva: abaixo do risco não há saída
            int dx = bx + 11 + Math.round(Math.round(barW * 0.85f) * com.ohm.combat.Vigor.DODGE / 100f);
            g.fill(dx, my - 5, dx + 1, my + 3, stamina * 100 < com.ohm.combat.Vigor.DODGE ? 0xFFF08A78 : 0xFFF5ECD8);
        }
        float energy = manaIsReserve() ? com.ohm.client.AethrKeys.reserve() / com.ohm.combat.Powers.RESERVE : ClientState.energy() / 60f;
        g.drawString(font, "\u2726", bx + 1, my + 5, 0xFF7FA8F0, true);
        longBar(g, bx + 11, my + 7, Math.round(barW * 0.7f), 3, energy, 0, ENERGY_BLUE);
        // Frasco único: só o número restante; vazio escurece, mostra 0 e não anima.
        int pots = ClientState.potions();
        boolean blocked = com.ohm.client.OhmClient.GameBus.drinkBlocked();
        int fx = bx + 11 + barW + 10, fy = my - 14;
        panel(g, fx - 3, fy - 2, 30, 28);
        if (pots == 0) g.setColor(0.35f, 0.35f, 0.4f, 1f);
        long since = System.currentTimeMillis() - flaskAt;
        if (since < 2200) { // 0.7.2: um brilho só, quando Tessa entrega o frasco
            float k = Mth.sin(since / 2200f * Mth.PI);
            g.setColor(1f, 0.86f, 0.5f, 0.75f * k);
            img(g, GLOW, fx - 14, fy - 12, 44, 44);
            g.setColor(1, 1, 1, 1);
        }
        flask(g, fx, fy, pots > 0, pots > 0 ? time : 0);
        g.setColor(1, 1, 1, 1);
        g.drawString(font, String.valueOf(pots), fx + 17, fy + 14, pots > 0 ? IVORY : 0xFF6A6A70, true);
        String drinkKey = blocked ? "!" : com.ohm.client.OhmClient.DRINK.getTranslatedKeyMessage().getString();
        if (font.width(drinkKey) > 20) drinkKey = font.plainSubstrByWidth(drinkKey, 16) + "\u2026";
        if (blocked) g.drawString(font, drinkKey, fx + 22, fy - 1, 0xFFFF9090, true);
        else if (pots > 0) keyCap(g, font, drinkKey, fx + 4, fy - 15);
        int armor = p.getArmorValue();
        if (armor > 0) g.drawString(font, "\u25C6" + armor, mx - 14, my - 30, 0xFFA9BAC8, true);
        if (p.getAirSupply() < p.getMaxAirSupply()) {
            float air = Math.max(0, p.getAirSupply() / (float) p.getMaxAirSupply());
            int ax = bx + 11, ay = my - 22;
            g.fill(ax, ay, ax + 30, ay + 2, 0xFF202838);
            g.fill(ax, ay, ax + Math.round(30 * air), ay + 2, 0xFF7FC8E8);
        }

        // ---- inferior direito (0.8.0, doc 018 §5): arma em uso grande, a da reserva menor à esquerda.
        int ts = 26, tx = w - ts - 14, ty = h - ts - 18;
        int rightStart = weapons(g, font, p, w, tx, ty, ts, time, pt); // borda esquerda do bloco, reservada antes do cinto

        // ---- 0.7.1 (doc 016 P0·3): cinto sem sobreposição. As caixas do frasco (esquerda) e da técnica (direita) são
        // reservadas antes; a faixa completa só aparece se couber entre elas. Sem espaço: item anterior, ativo e
        // próximo; sem nem isso, a faixa sobe uma linha. Os nove atalhos e o inventário não mudam.
        int selIdx = p.getInventory().selected;
        if (selIdx != lastSelected) {
            lastSelected = selIdx;
            selectedAt = p.tickCount;
        }
        float age = p.tickCount - selectedAt + pt;
        boolean threat = foes(p)[0];
        int s = 16, margin = 8;
        int leftEnd = fx + 27 + margin; // frasco + tecla + margem
        ItemStack off = p.getOffhandItem();
        int offW = off.isEmpty() ? 0 : s + 8;
        int fullW = 9 * s + 6 + offW, shortW = 3 * s + 6 + offW;
        int room = rightStart - margin - leftEnd;
        int y = h - s - 6;
        int mode; // 0 completa, 1 curta (anterior/ativo/próximo), 2 completa uma linha acima
        if (fullW <= room) mode = 0;
        else if (shortW <= room) mode = 1;
        else mode = 2;
        int bw = mode == 1 ? shortW : fullW;
        int x0 = mode == 2 ? w / 2 - bw / 2 : Mth.clamp(w / 2 - bw / 2, leftEnd, rightStart - margin - bw);
        if (mode == 2) y = Math.min(fy, ty) - s - 14;
        // Em combate o centro fica livre: a faixa recolhe e volta 3 s ao trocar (o item escolhido não muda ao recolher).
        float beltA = !threat || age < 60 ? 1 : Mth.clamp(1 - (age - 60) / 20f, 0, 1);
        if (beltA > 0.05f) {
            int[] slots = mode == 1 ? new int[] {Math.floorMod(selIdx - 1, 9), selIdx, (selIdx + 1) % 9} : new int[] {0, 1, 2, 3, 4, 5, 6, 7, 8};
            panel(g, x0, y - 3, bw, s + 6);
            for (int k = 0; k < slots.length; k++) {
                int i = slots[k];
                int x = x0 + 3 + k * s;
                boolean sel = selIdx == i;
                g.fill(x + 1, y + 1, x + s - 1, y + s - 1, 0xFF10141C);
                g.renderOutline(x, y, s, s, sel ? 0xFFE8C060 : 0xFF2A3040);
                ItemStack st = p.getInventory().items.get(i);
                if (!st.isEmpty()) {
                    g.pose().pushPose();
                    g.pose().translate(x + 1, y + 1, 0);
                    g.pose().scale(0.875f, 0.875f, 1);
                    g.renderItem(st, 0, 0);
                    g.renderItemDecorations(font, st, 0, 0);
                    g.pose().popPose();
                }
            }
            if (!off.isEmpty()) {
                int ox = x0 + 3 + slots.length * s + 6;
                g.renderOutline(ox - 1, y - 1, s + 2, s + 2, 0xFF3A4252);
                g.pose().pushPose();
                g.pose().translate(ox, y, 0);
                g.pose().scale(0.875f, 0.875f, 1);
                g.renderItem(off, 0, 0);
                g.pose().popPose();
            }
        }
        // Item escolhido: nome curto e quantidade, breve (também em combate, quando a faixa está recolhida).
        ItemStack sel = p.getMainHandItem();
        float a = age < 50 ? 1 : Mth.clamp(1 - (age - 50) / 30f, 0, 1);
        if (!sel.isEmpty() && a > 0.05f && com.ohm.combat.Arms.of(sel) == null) { // a arma se apresenta no bloco dela
            String nm = sel.getHoverName().getString();
            if (font.width(nm) > 120) nm = font.plainSubstrByWidth(nm, 112) + "\u2026";
            if (sel.getCount() > 1) nm += " \u00D7" + sel.getCount();
            int ny = (beltA > 0.05f ? y - 3 : h - 20) - 11;
            g.drawString(font, nm, w / 2 - font.width(nm) / 2, ny, Subtitles.alpha(0xE8DCC0, a), true);
        }
        // Troca rápida: faixa breve só para o consumível (0.8.0: a arma se apresenta no bloco da direita).
        com.ohm.client.QuickSwap.render(g, font, w, (beltA > 0.05f ? y - 3 : h - 20) - 24, p.tickCount + pt);
    }

    /** Entalhes de Ressonância sob a espada, esteja ela na mão ou na reserva. */
    /** Arco fino em volta de um quadro, do alto e no sentido do relógio; {@code a} e {@code b} de 0 a 1. */
    static void arc(GuiGraphics g, float cx, float cy, float r, float a, float b, int col) {
        a = Mth.clamp(a, 0, 1);
        b = Mth.clamp(b, 0, 1);
        int n = 36;
        for (int i = Math.round(a * n); i < Math.round(b * n); i++) {
            double t = i / (double) n * Math.PI * 2 - Math.PI / 2;
            int x = Math.round(cx + (float) Math.cos(t) * r - 0.5f), y = Math.round(cy + (float) Math.sin(t) * r - 0.5f);
            g.fill(x, y, x + 1, y + 1, col);
        }
    }

    private static void charges(GuiGraphics g, int cx, int y, int r) {
        int res = ClientState.resonance(), step = r * 2 + 2, x = cx - step * (Technique.MAX_CHARGES - 1) / 2;
        for (int i = 0; i < Technique.MAX_CHARGES; i++) {
            diamond(g, x + i * step, y, r, 0xFF0A0E16);
            diamond(g, x + i * step, y, r - 1, i < res ? 0xFF000000 | AETHR : 0xFF2A2633);
        }
    }

    private static void item(GuiGraphics g, ItemStack st, int x, int y, float scale) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        g.renderItem(st, 0, 0);
        g.pose().popPose();
    }

    /**
     * 0.9.1: a oportunidade do apoio, acima da reserva e longe do inimigo. Ícone aceso, anel que se fecha com o tempo,
     * tecla de verdade e a palavra. Sem vigor o anel fica cinza e a janela continua.
     */
    private static void support(GuiGraphics g, Font font, ItemStack spare, int cx, int cy, float open, float a, float time) {
        float st = com.ohm.compat.EpicFightBridge.stamina();
        boolean tired = com.ohm.combat.Spells.wields(com.ohm.combat.Arms.of(spare)) ? ClientState.energy() < com.ohm.combat.Spells.AID : st >= 0 && st * 100 < com.ohm.combat.Support.cost(spare);
        int al = (int) (a * 255) << 24, gold = tired ? 0x9AA0A8 : 0xE8C060;
        g.setColor(tired ? 0.6f : 0.95f, tired ? 0.62f : 0.78f, tired ? 0.66f : 0.4f, a * (tired ? 0.2f : 0.4f + 0.12f * Mth.sin(time * 0.5f)));
        img(g, GLOW, cx - 26, cy - 26, 52, 52);
        g.setColor(1, 1, 1, 1);
        com.ohm.client.ui.Ink.disc(g, cx, cy, 13, (int) (a * 0xD8) << 24 | 0x0C141E);
        com.ohm.client.ui.Ink.ring(g, cx, cy, 13, 15.5f, 1, (int) (a * 0x90) << 24 | 0x2A2218);
        com.ohm.client.ui.Ink.ring(g, cx, cy, 13, 15.5f, open, al | gold);
        if (a > 0.5f) item(g, spare, cx - 8, cy - 8, 1f);
        String f = com.ohm.client.QuickSwap.SUPPORT.getTranslatedKeyMessage().getString(), n = Component.translatable("ohm.hud.apoio").getString();
        int kw = keyCapW(font, f), x = cx - (kw + 4 + font.width(n)) / 2;
        if (a > 0.5f) {
            keyCap(g, font, f, x, cy - 31);
            g.drawString(font, n, x + kw + 4, cy - 29, al | (tired ? 0xB4B8BE : 0xF5ECD8), true);
        }
    }

    private static com.ohm.combat.Arms.Profile lastArm;
    private static int armAt = -100;

    /**
     * 0.8.0 (doc 018 §5): par de armas. Em uso: ícone grande e G embaixo; reserva: ícone menor e C. O F só existe na tela
     * enquanto a abertura dura. O nome da arma e da técnica aparece 1,5 s ao trocar e some.
     * @return borda esquerda do bloco (o cinto não passa dela)
     */
    private static int weapons(GuiGraphics g, Font font, LocalPlayer p, int w, int tx, int ty, int ts, float time, float pt) {
        ItemStack held = p.getMainHandItem();
        var arm = com.ohm.combat.Arms.of(held);
        if (arm != lastArm) {
            lastArm = arm;
            armAt = p.tickCount;
        }
        if (arm == null) return w - 8;
        boolean lit = arm.charges() && ClientState.resonance() >= Technique.MAX_CHARGES;
        float ch = OhmClient.channelProgress();
        if (lit || ch > 0) {
            g.setColor(0.65f, 0.54f, 0.94f, ch > 0 ? 0.35f + 0.5f * ch : 0.35f + 0.2f * Mth.sin(time * 0.3f));
            img(g, GLOW, tx - 10, ty - 10, ts + 20, ts + 20);
            g.setColor(1, 1, 1, 1);
        }
        g.fill(tx, ty, tx + ts, ty + ts, 0xE00C141E);
        boolean ready = arm.art().energy() > 0 && ClientState.energy() >= arm.art().energy() && com.ohm.client.QuickSwap.waiting(pt) <= 0;
        g.renderOutline(tx, ty, ts, ts, lit || ready ? 0xFF000000 | AETHR : 0xFF5A4A2C);
        g.fill(tx - 2, ty, tx, ty + ts, 0xFFC8A766); // filete dourado à esquerda, como na prancha 018
        item(g, held, tx + 3, ty + 2, 1.25f);
        float wait = arm.charges() ? 0 : com.ohm.client.QuickSwap.waiting(pt);
        if (wait > 0) g.fill(tx + 1, ty + ts - 1 - Math.round((ts - 2) * wait), tx + ts - 1, ty + ts - 1, 0x90101820);
        if (arm.charges()) charges(g, tx + ts / 2, ty + ts - 1, 3);
        float rivet = com.ohm.client.QuickSwap.rivet(pt); // rebite armado: moldura de latão que se apaga em 4 s
        if (rivet > 0) {
            g.renderOutline(tx - 1, ty - 1, ts + 2, ts + 2, 0xFFE3C27A);
            g.fill(tx, ty + ts + 1, tx + Math.round(ts * rivet), ty + ts + 2, 0xFFE3C27A);
        }
        if (ch > 0) g.fill(tx, ty - 3, tx + Math.round(ts * ch), ty - 2, 0xFF7FA8F0); // 0,35 s segurando = canalizado
        String key = OhmClient.TECHNIQUE.getTranslatedKeyMessage().getString();
        keyCap(g, font, key, tx + ts / 2 - keyCapW(font, key) / 2, ty + ts + 4);
        int left = tx - 12;

        int slot = com.ohm.equip.Loadout.reserveSlot(p.getInventory());
        if (slot >= 0) {
            ItemStack spare = p.getInventory().items.get(slot);
            var other = com.ohm.combat.Arms.of(spare);
            int rs = 18, rx = tx - rs - 8, ry = ty + ts - rs;
            float open = com.ohm.client.QuickSwap.opening(pt);
            g.fill(rx, ry, rx + rs, ry + rs, 0xC00C141E);
            g.renderOutline(rx, ry, rs, rs, 0xFF2E3848);
            item(g, spare, rx + 2, ry + 1, 0.875f);
            if (other != null && other.charges()) charges(g, rx + rs / 2, ry + rs - 1, 2);
            // 0.10.3: a troca enche o vigor. Pronta: filete verde do vigor sobre a reserva. Em espera: cortina que desce e os segundos.
            float rest = com.ohm.client.QuickSwap.renewLeft(pt);
            if (rest > 0) {
                g.pose().pushPose();
                g.pose().translate(0, 0, 200);
                float part = com.ohm.client.QuickSwap.renewPart(pt), jump = com.ohm.client.QuickSwap.jump(pt);
                g.fill(rx + 1, ry + 1, rx + rs - 1, ry + rs - 1, 0xA0101820);
                arc(g, rx + rs / 2f, ry + rs / 2f, rs / 2f + 1.5f, 0, 1 - part, 0xFF7DB98A);
                if (jump > 0) arc(g, rx + rs / 2f, ry + rs / 2f, rs / 2f + 2.5f, 1 - part - com.ohm.client.QuickSwap.jumpPart(), 1 - part, Subtitles.alpha(0xF5ECD8, jump)); // o salto da Mão firme
                String sec = String.valueOf((int) Math.ceil(rest));
                g.drawString(font, sec, rx + rs / 2 - font.width(sec) / 2, ry + 5, 0xFFF5ECD8, true);
                g.pose().popPose();
            } else if (other != null && other != arm) arc(g, rx + rs / 2f, ry + rs / 2f, rs / 2f + 1.5f, 0, 1, 0xFF7DB98A);
            float no = com.ohm.client.QuickSwap.denied(pt);
            if (no > 0) g.renderOutline(rx - 1, ry - 1, rs + 2, rs + 2, Subtitles.alpha(0xF5ECD8, no));
            String c = com.ohm.client.QuickSwap.SWAP.getTranslatedKeyMessage().getString();
            keyCap(g, font, c, rx + rs / 2 - keyCapW(font, c) / 2, ty + ts + 4);
            float glow = other == null ? 0 : com.ohm.client.QuickSwap.glow(pt);
            if (glow > 0.03f) support(g, font, spare, rx + rs / 2, ry - 34, open, glow, time);
            left = rx - 6;
        }
        if (com.ohm.client.AethrKeys.on()) left = manifest(g, font, left, ty + ts - 18, ty + ts + 4, time, pt);
        // Nome da arma e da técnica, 1,5 s ao trocar, por cima do bloco.
        float age = p.tickCount + pt - armAt, a = Mth.clamp(age < 24 ? 1 : 1 - (age - 24) / 6f, 0, 1);
        if (a > 0.05f && com.ohm.client.QuickSwap.glow(pt) <= 0) {
            String nm = held.getHoverName().getString(), tq = key + " \u00B7 " + Component.translatable(arm.art().key()).getString();
            int right = w - 14;
            int up = ty - 15;
            if (arm.art().energy() > 0) { // doc 024: o G gasta Energia; no Modelo B da Arena, vigor
                String pw = bodyPays(arm) ? Component.translatable("ohm.hud.custo.vigor", arm.art() == com.ohm.combat.Arms.Art.PRISMA ? com.ohm.combat.Spells.BODY_PRISM : com.ohm.combat.Spells.BODY_SEAL).getString()
                        : Component.translatable("ohm.hud.custo.energia", com.ohm.combat.Spells.cost(held)).getString();
                g.drawString(font, pw, right - font.width(pw), up, Subtitles.alpha(ENERGY_BLUE, a), true);
                up -= 10;
            }
            if (arm.power() != null) { // 0.10.0: o que a arma faz com Energia, segurando a mesma tecla
                String pw = Component.translatable("ohm.arma.segurar", key, Component.translatable(arm.power())).getString();
                g.drawString(font, pw, right - font.width(pw), up, Subtitles.alpha(AETHR, a), true);
                up -= 10;
            }
            g.drawString(font, tq, right - font.width(tq), up, Subtitles.alpha(0xC8A766, a), true);
            g.drawString(font, nm, right - font.width(nm), up - 10, Subtitles.alpha(0xF5ECD8, a), true);
        }
        // Esquiva real do Epic Fight, compacta, à esquerda do bloco.
        if (com.ohm.compat.Compat.epicFight()) {
            var dk = Subtitles.efMapping("dodge");
            int kind = (ClientState.tutorial() >> 16) & 7; // 5 = ROLL, 6 = OTHER
            if (dk != null && (kind == 5 || kind == 6)) {
                String k = dk.getTranslatedKeyMessage().getString();
                String lab = Component.translatable(kind == 5 ? "ohm.hud.tecla.rolar" : "ohm.hud.tecla.esquivar").getString();
                int lx = left - 4 - (keyCapW(font, k) + 4 + font.width(lab));
                keyCap(g, font, k, lx, ty + 10);
                g.drawString(font, lab, lx + keyCapW(font, k) + 4, ty + 12, 0xFFB8B4AC, true);
                left = lx - 4;
            }
        }
        return left;
    }

    /**
     * Manifestação (0.10.9, doc 031 §III): três sinais, a suprema e o traço da página. Cada casa diz a tecla, a recarga pelo preenchimento e,
     * se houver segundo toque, um aviso só: o fio claro que se esgota em cima dela. Custo e segundos ficam no Atlas. Por baixo, o arco fino
     * da reserva própria (Modelo A; no B ela é a barra de Mana). Um traço cortando o sinal diz que falta reserva.
     */
    private static int manifest(GuiGraphics g, Font font, int right, int y, int keyY, float time, float pt) {
        var p = com.ohm.client.AethrKeys.power();
        boolean second = com.ohm.client.AethrKeys.page();
        int s = 18, x0 = right - 4 * (s + 5), tint = com.ohm.client.ui.PowerMark.tint(p);
        float have = com.ohm.client.ClientGuild.lab(com.ohm.yard.Lab.RESERVE) && !com.ohm.client.ClientGuild.lab(com.ohm.yard.Lab.SIM) ? com.ohm.combat.Powers.RESERVE : com.ohm.client.AethrKeys.reserve();
        boolean freeSurge = com.ohm.client.ClientGuild.lab(com.ohm.yard.Lab.SURGE) && !com.ohm.client.ClientGuild.lab(com.ohm.yard.Lab.SIM);
        int surge = freeSurge ? 100 : com.ohm.client.AethrKeys.surge();
        for (int i0 = 0; i0 < 4; i0++) { // três técnicas da página à vista e a suprema
            int slot = com.ohm.client.AethrKeys.place(i0, second), k = com.ohm.client.AethrKeys.slot(slot), x = x0 + i0 * (s + 5), cx = x + s / 2, cy = y + s / 2;
            String cap = com.ohm.client.AethrKeys.KEYS[i0].getTranslatedKeyMessage().getString();
            if (k < 0) { // tecla sem habilidade
                g.fill(x, y, x + s, y + s, 0x900C141E);
                g.renderOutline(x, y, s, s, 0xFF2E3848);
                keyCap(g, font, cap, cx - keyCapW(font, cap) / 2, keyY);
                continue;
            }
            boolean crown = com.ohm.combat.Powers.crown(p, k);
            int cost = com.ohm.combat.Powers.cost(p, k);
            float cool = com.ohm.client.AethrKeys.cool(slot, pt), open = com.ohm.client.AethrKeys.open(slot, pt), all = com.ohm.combat.Powers.cool(p, k);
            boolean again = open > 0, held = p == com.ohm.combat.Powers.Power.AETHR && k == 1 && com.ohm.client.AethrKeys.heavy(pt) > 0, poor = (crown ? surge < 100 : have < cost) && !again && !held;
            boolean waits = p == com.ohm.combat.Powers.Power.NHAR && k == 1 && !com.ohm.client.AethrKeys.memory() && !again; // nada guardado para defender
            if (p == com.ohm.combat.Powers.Power.ORUN && k == 15) { waits = com.ohm.client.AethrKeys.matter(0) < 0; int up = Math.round(s * com.ohm.client.AethrKeys.meeting()); g.fill(x - 2, y + s - up, x - 1, y + s, 0xFFF8F0DE); } // sem matéria, nada a encontrar; o fio sobe enquanto junta
            boolean can = cool <= 0 && !poor && !waits;
            g.fill(x, y, x + s, y + s, 0xC00C141E);
            com.ohm.client.ui.PowerMark.draw(g, p, sign(p, k), cx, cy + (held ? 2 : 0), again || held ? 0xF8F0DE : can ? tint : 0x6B6880, 1);
            if (cool > 0 && !again) g.fill(x + 1, y + 1, x + s - 1, y + 1 + Math.round((s - 2) * Math.min(1, cool / all)), 0xB0101820);
            if (crown && surge < 100) g.fill(x + 1, y + 1 + Math.round((s - 2) * (1 - surge / 100f)), x + s - 1, y + s - 1, 0x50000000 | tint);
            else if (crown && can) g.renderOutline(x - 2, y - 2, s + 4, s + 4, 0xC0F8F0DE); // pronta
            if (poor && !crown) for (int i = 0; i < s - 4; i++) g.fill(x + 2 + i, y + s - 3 - i, x + 3 + i, y + s - 2 - i, 0xFFF08A78);
            g.renderOutline(x, y, s, s, again || held ? 0xFFF8F0DE : can ? 0xFF000000 | tint : 0xFF2E3848);
            if (again) g.fill(x, y - 3, x + Math.round(s * Math.min(1, open / Math.max(1, com.ohm.combat.Powers.window(p, k)))), y - 1, 0xFFF8F0DE);
            if (k == 0 && p == com.ohm.combat.Powers.Power.AETHR && com.ohm.client.AethrKeys.turning()) for (int i = 0; i < 4; i++) { // a curva já escolhida: um canto dobrado, sem pedir a tecla
                g.fill(x + s - 7 + i, y + 2, x + s - 6 + i, y + 3, 0xFFF8F0DE);
                g.fill(x + s - 4, y + 2 + i, x + s - 3, y + 3 + i, 0xFFF8F0DE);
            }
            keyCap(g, font, cap, cx - keyCapW(font, cap) / 2, keyY);
        }
        boolean rests = com.ohm.client.AethrKeys.wait(pt) > 0; // gasto recente: a reserva ainda não começou a voltar
        int wide = 3 * s + 10;
        if (!manaIsReserve()) for (int i = 0; i < wide; i++) { // o arco cede no meio, como uma corda
            double u = i / (double) (wide - 1) * 2 - 1;
            int ay = y + s + 1 + (int) Math.round(2 * (1 - u * u));
            g.fill(x0 + i, ay, x0 + i + 1, ay + 1, i < wide * have / com.ohm.combat.Powers.RESERVE ? rests && i % 3 == 2 ? 0xFF2E3848 : 0xFF000000 | tint : 0xFF2E3848);
        }
        // O traço da página: em cima a primeira, embaixo a segunda. A que não está à vista ganha cor quando já tem técnica pronta.
        String hint = com.ohm.client.AethrKeys.PAGE.getTranslatedKeyMessage().getString();
        boolean ready = false;
        for (int i0 = 0; i0 < 3; i0++) {
            int o = com.ohm.client.AethrKeys.place(i0, !second);
            ready |= com.ohm.client.AethrKeys.slot(o) >= 0 && com.ohm.client.AethrKeys.cool(o, pt) <= 0;
        }
        for (int i = 0; i < 2 && (second || hasOther(false)); i++) {
            boolean here = second == (i == 1);
            g.fill(x0 - (here ? 7 : 6), y + 1 + i * 9, x0 - 4, y + 8 + i * 9, here ? 0xFFF8F0DE : ready ? 0xFF000000 | tint : 0xFF2E3848);
        }
        if (hasOther(second)) keyCap(g, font, hint, x0 - 6 - keyCapW(font, hint), keyY);
        // O que está fora do normal fica à vista: resultado com recurso infinito não se compara.
        int bits = com.ohm.client.ClientGuild.lab();
        if ((bits & com.ohm.yard.Lab.SIM) == 0 && (bits & 15) != 0) {
            StringBuilder b = new StringBuilder();
            String[] names = {"mana", "vigor", "reserva", "recarga"};
            if ((bits & com.ohm.yard.Lab.FREE) != 0) b.append(Component.translatable("ohm.livre.titulo").getString());
            else for (int i = 0; i < 4; i++) if ((bits >> i & 1) != 0) b.append(b.length() > 0 ? " \u00B7 " : "").append(Component.translatable("ohm.lab.hud." + names[i]).getString());
            g.drawString(font, b.toString(), x0 + wide - font.width(b.toString()), y - 21, 0xFFE8C878, true);
        }
        int out = x0 - (hasOther(second) ? 10 + keyCapW(font, hint) : 14);
        if (p == com.ohm.combat.Powers.Power.ORUN && !com.ohm.client.AethrKeys.four()) matters(g, font, x0, y, s + 5, second);
        return out;
    }

    /** O sinal da casa: o Encontro mostra o que vai sair dele agora, e o Vestígio não muda. */
    private static int sign(com.ohm.combat.Powers.Power p, int k) { return p == com.ohm.combat.Powers.Power.ORUN && k == 15 && com.ohm.client.AethrKeys.fruit() >= 0 ? com.ohm.client.AethrKeys.fruit() : k; }

    /** Orun: as duas matérias em cima do Encontro, a da frente maior. A tecla da coleta e o nome só aparecem com algo a colher na mira. */
    private static void matters(GuiGraphics g, Font font, int x0, int y, int step, boolean second) {
        var o = com.ohm.combat.Powers.Power.ORUN;
        int at = 0, tint = com.ohm.client.ui.PowerMark.tint(o);
        for (int i = 0; i < 3; i++) if (com.ohm.client.AethrKeys.slot(com.ohm.client.AethrKeys.place(i, second)) == 15) at = i;
        int x = x0 + at * step;
        for (int i = 0; i < 2; i++) {
            int m = com.ohm.client.AethrKeys.matter(i), z = i == 0 ? 11 : 8, a = i == 0 ? x - 1 : x + 11, b = y - 5 - z;
            g.fill(a, b, a + z, b + z, 0xC00C141E);
            g.renderOutline(a, b, z, z, m < 0 ? 0xFF2E3848 : i == 0 ? 0xFFF8F0DE : 0xFF000000 | tint);
            if (m < 0) continue;
            g.pose().pushPose();
            g.pose().translate(a + z / 2f, b + z / 2f, 0);
            g.pose().scale(z / 18f, z / 18f, 1);
            com.ohm.client.ui.PowerMark.draw(g, o, 16 + m, 0, 0, i == 0 ? 0xF8F0DE : tint, 1);
            g.pose().popPose();
        }
        int up = Math.round(11 * com.ohm.client.AethrKeys.gathering()), aim = com.ohm.client.AethrKeys.aimed();
        if (up > 0) g.fill(x - 3, y - 5 - up, x - 2, y - 5, 0xFFF8F0DE);
        if (aim < 0) return;
        String t = com.ohm.client.ui.PowerMark.skill(o, 16 + aim).getString(), cap = com.ohm.client.AethrKeys.GATHER.getTranslatedKeyMessage().getString();
        int left = x - 6 - font.width(t);
        g.drawString(font, t, left, y - 14, 0xFFF5ECD8, true);
        keyCap(g, font, cap, left - 4 - keyCapW(font, cap), y - 16);
    }
    /** A outra página tem alguma técnica? */
    private static boolean hasOther(boolean second) { for (int i = 0; i < 3; i++) if (com.ohm.client.AethrKeys.slot(com.ohm.client.AethrKeys.place(i, !second)) >= 0) return true; return false; }

    /** Modelo B da Arena: a barra de Mana mostra a reserva das habilidades. Com o Foco na mão ela segue sendo a Energia dele. */
    private static boolean manaIsReserve() {
        var p = Minecraft.getInstance().player;
        var arm = p == null ? null : com.ohm.combat.Arms.of(p.getMainHandItem());
        return com.ohm.client.ClientGuild.lab(com.ohm.yard.Lab.MODEL_B) && com.ohm.client.AethrKeys.on() && (arm == null || arm.art() != com.ohm.combat.Arms.Art.ABRIGO);
    }

    /** Modelo B: cajado e grimório gastam vigor. */
    private static boolean bodyPays(com.ohm.combat.Arms.Profile arm) {
        return com.ohm.client.ClientGuild.lab(com.ohm.yard.Lab.MODEL_B) && arm != null && (arm.art() == com.ohm.combat.Arms.Art.PRISMA || arm.art() == com.ohm.combat.Arms.Art.ENTRELINHAS);
    }

    /** Uma informação por vez: objetivo e guia somem durante falas e quando há inimigo por perto (a barra dele ocupa o alto). */
    private static boolean calm(Minecraft mc, LocalPlayer p) {
        return !Subtitles.speaking() && !foes(p)[1];
    }

    private static final boolean[] foes = new boolean[2];
    private static int foesAt = -1;
    private static LocalPlayer foesOf;

    /** Inimigo a até 16 blocos e a até 22: uma busca por tick (0.9.3), não duas por quadro. */
    private static boolean[] foes(LocalPlayer p) {
        if (foesOf != p || foesAt != p.tickCount) {
            foesOf = p;
            foesAt = p.tickCount;
            foes[0] = foes[1] = false;
            var near = p.getBoundingBox().inflate(16);
            for (var e : p.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(22),
                    e -> e instanceof com.ohm.entity.Devorador || (e instanceof Poised r && r.state() != Rastejante.FLEE))) {
                foes[1] = true;
                if (e.getBoundingBox().intersects(near)) foes[0] = true;
            }
        }
        return foes;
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
        // 0.7.0 (doc 015 §4): barra pequena no centro do alto: margem de 4% da altura, 32% da largura,
        // nome logo abaixo, tudo dentro do 1/8 superior. O objetivo some durante o chefe.
        int hh = g.guiHeight();
        int bw = Math.max(100, Math.round(w * 0.32f));
        int x = w / 2 - bw / 2, y = Math.round(hh * 0.04f);
        int cx = x + bw / 2;
        Component name = Component.translatable("entity.ohm.devorador_ecos");
        float hp = dv.getHealth() / dv.getMaxHealth();
        diamond(g, x - 5, y + 2, 3, 0xFF000000 | AMETHYST);
        longBar(g, x, y, bw, 4, hp, 0, AMETHYST);
        g.fill(x + bw / 2, y - 1, x + bw / 2 + 1, y + 5, 0x80F5ECD8); // marca da segunda fase
        g.drawString(font, name, cx - font.width(name) / 2, y + 6, IVORY, true);
        y -= 3; // estado da cura/órgão logo abaixo do nome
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
        g.pose().pushPose(); // estado em corpo menor, para o conjunto caber no 1/8 superior
        g.pose().translate(cx, y + 19, 0);
        g.pose().scale(0.75f, 0.75f, 1);
        g.drawString(font, st, -font.width(st) / 2, 0, col, true);
        g.pose().popPose();
        return true;
    }

    private static void enemy(GuiGraphics g, Font font, Minecraft mc, LocalPlayer p, int w) {
        if (boss(g, font, mc, p, w)) return;
        if (mc.crosshairPickEntity instanceof Poised) {
            focus = (net.minecraft.world.entity.LivingEntity) mc.crosshairPickEntity;
            focusSeen = p.tickCount;
        }
        if (focus == null) {
            for (var e : mc.level.getEntitiesOfClass(net.minecraft.world.entity.PathfinderMob.class, p.getBoundingBox().inflate(10), e -> e instanceof Poised q && q.roused())) {
                focus = e;
                focusSeen = p.tickCount;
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
        Poised guard = (Poised) focus;
        float post = guard.posture() / guard.maxPosture();
        boolean broken = guard.broken();
        bar(g, x + 20, y + 19, bw - 40, 3, post, 0, broken ? 0xF5ECD8 : POSTURA);
        if (guard.exposed()) {
            Component t = Component.translatable(broken ? "ohm.hud.postura_quebrada" : "ohm.hud.exposto");
            int a = (int) (200 + 55 * Mth.sin(p.tickCount * 0.6f));
            g.drawString(font, t, w / 2 - font.width(t) / 2, y + 25, (a << 24) | 0xC7869E, true);
        }
    }
}
