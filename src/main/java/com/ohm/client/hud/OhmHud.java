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

    private static void composition(GuiGraphics g, Font font, LocalPlayer p, int w, int h, float pt) {
        RenderSystem.enableBlend();
        float time = p.tickCount + pt;
        int n = 9, s = 20, x0 = w / 2 - n * s / 2, y = h - s - 6;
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
        // Bordas da tela: dano recente e vida baixa.
        float low = hp < 0.3f ? (0.25f + 0.15f * Mth.sin(time * 0.25f)) * (1 - hp / 0.3f) : 0;
        float edge = Math.max(flash * 0.55f, low);
        if (edge > 0.01f) {
            g.setColor(0.55f, 0.04f, 0.05f, edge);
            RenderSystem.enableBlend();
            g.blit(VIGNETTE, 0, 0, w, h, 0f, 0f, 256, 144, 256, 144);
            g.setColor(1, 1, 1, 1);
        }
        // Placa do cinto (sem barra de fome: na campanha comer é hospitalidade, não obrigação).
        img(g, PLATE, x0 - 8, y - 3, n * s + 16, 26);
        // 0.6.5: estojo da caravana como módulo próprio à esquerda do cinto: três frascos de vidro com o líquido
        // balançando, contagem e a tecla atual numa plaqueta (o jogador sempre vê com o que beber).
        int pots = com.ohm.client.ClientState.potions();
        int bx = x0 - 70, by = y - 4;
        // 0.6.5.1 (doc 012 P1): GUI grande ou janela estreita: o estojo sobe para cima do cinto em vez de sair da tela.
        if (bx < 4) { bx = Math.max(4, x0); by = y - 60; } // acima também da fileira de técnicas
        g.fill(bx - 2, by - 2, bx + 58, by + 28, 0xD0080606);
        g.renderOutline(bx - 2, by - 2, 60, 30, 0xFF5A4422);
        g.fill(bx - 1, by - 1, bx + 57, by, 0x40C9A55A);
        for (int i = 0; i < 3; i++) flask(g, bx + 2 + i * 13, by + 1, i < pots, time + i * 9);
        String count = pots + "/3";
        g.drawString(font, count, bx + 42, by + 3, pots > 0 ? 0xFFE8DCC0 : 0xFF8A5A5A, true);
        // A tecla efetiva (nome longo é cortado para caber na plaqueta); em conflito, aviso vermelho no lugar.
        boolean blocked = com.ohm.client.OhmClient.GameBus.drinkBlocked();
        String drinkKey = blocked ? "!" : com.ohm.client.OhmClient.DRINK.getTranslatedKeyMessage().getString();
        if (font.width(drinkKey) > 26) drinkKey = font.plainSubstrByWidth(drinkKey, 22) + "…";
        int kw = Math.max(9, font.width(drinkKey) + 4), kx = Math.min(bx + 49 - kw / 2, bx + 57 - kw);
        g.fill(kx, by + 13, kx + kw, by + 24, blocked ? 0xFF4A1010 : 0xFF2A2018);
        g.renderOutline(kx, by + 13, kw, 11, blocked ? 0xFFE05050 : 0xFFC9A55A);
        g.drawString(font, drinkKey, kx + kw / 2 - font.width(drinkKey) / 2, by + 15, blocked ? 0xFFFF9090 : 0xFFFFF0C8, false);
        // Cinto.
        int selIdx = p.getInventory().selected;
        if (selIdx != lastSelected) {
            lastSelected = selIdx;
            selectedAt = p.tickCount;
        }
        for (int i = 0; i < n; i++) {
            int x = x0 + i * s;
            boolean sel = selIdx == i;
            if (sel) {
                g.setColor(0.95f, 0.8f, 0.45f, 0.35f + 0.1f * Mth.sin(time * 0.15f));
                img(g, GLOW, x - 8, y - 8, s + 16, s + 16);
                g.setColor(1, 1, 1, 1);
            }
            img(g, sel ? SLOT_SEL : SLOT, x, y, s, s);
            ItemStack st = p.getInventory().items.get(i);
            if (!st.isEmpty()) {
                g.renderItem(st, x + 2, y + 2);
                g.renderItemDecorations(font, st, x + 2, y + 2);
            }
        }
        ItemStack off = p.getOffhandItem();
        if (!off.isEmpty()) {
            img(g, SLOT, x0 - 8 - CW - 30, y, s, s);
            g.renderItem(off, x0 - 8 - CW - 28, y + 2);
        }
        // Núcleo de vida (esquerda).
        int lx = x0 - 8 - CW - 4, cy = h - CH - 3;
        float pulse = hp < 0.3f ? 0.35f + 0.25f * Mth.sin(time * 0.3f) : 0;
        float glowA = Math.max(Math.max(flash * 0.8f, pulse), heal * 0.6f);
        core(g, lx, cy, hp, shownHp, CORE_LIFE, 0xC0FFD0C8, glowA, heal > flash ? 0xE8C878 : 0xD04040);
        String hpTxt = Integer.toString(Mth.ceil(hpNow));
        g.drawString(font, hpTxt, lx + CW / 2 - font.width(hpTxt) / 2, cy + CH / 2 - 4, 0xFFFFF0E8, true);
        // Nome e armadura acima do núcleo de vida.
        {
            var prof = ClientState.profileOf(p.getUUID());
            String name = prof != null ? prof.name() : p.getName().getString();
            g.drawString(font, name, lx + CW / 2 - font.width(name) / 2, cy - 11, 0xFF000000 | GOLD, true);
        }
        int armor = p.getArmorValue();
        if (armor > 0) g.drawString(font, "\u25C6" + armor, lx - 16, cy + CH - 9, 0xFFA9BAC8, true);
        if (p.getAirSupply() < p.getMaxAirSupply()) {
            float air = Math.max(0, p.getAirSupply() / (float) p.getMaxAirSupply());
            g.fill(lx - 6, cy + CH - Math.round(CH * air), lx - 4, cy + CH, 0xFF7FC8E8);
        }
        boolean holding = p.getMainHandItem().is(OhmItems.ESPADA_VIAGEM.get());
        // A inscrição só aparece com a espada na mão.
        int res = ClientState.resonance();
        boolean full = res >= Technique.MAX_CHARGES;
        if (holding) {
        // Núcleo de energia (direita): antes do despertar mostra a inscrição da espada (doc 19).
        int rx = x0 + n * s + 8 + 4;
        float rk = res / (float) Technique.MAX_CHARGES;
        core(g, rx, cy, rk, 0, CORE_AETHR, 0xC0F0E8FF, full ? 0.45f + 0.25f * Mth.sin(time * 0.3f) : 0, 0xA58AF0);
        String rTxt = res + "/" + Technique.MAX_CHARGES;
        g.drawString(font, rTxt, rx + CW / 2 - font.width(rTxt) / 2, cy + CH / 2 - 4, full ? 0xFFF5ECFF : 0xFFB8A8D8, true);
        Component ins = Component.translatable("ohm.hud.inscricao");
        g.drawString(font, ins, rx + CW / 2 - font.width(ins) / 2, cy - 11, 0xFFB8A8D8, true);
        }
        // Quatro técnicas centrais.
        int ty = y - 24, tw = 20, gap = 26, tx0 = w / 2 - (4 * gap - (gap - tw)) / 2;
        for (int i = 0; i < 4; i++) {
            int tx = tx0 + i * gap;
            boolean lit = i == 0 && holding && full;
            if (lit) {
                g.setColor(0.65f, 0.54f, 0.94f, 0.4f + 0.2f * Mth.sin(time * 0.3f));
                img(g, GLOW, tx - 8, ty - 8, tw + 16, tw + 16);
                g.setColor(1, 1, 1, 1);
            }
            img(g, lit ? TECH_LIT : TECH, tx, ty, tw, tw);
            if (i == 0) {
                String key = OhmClient.TECHNIQUE.getTranslatedKeyMessage().getString();
                g.drawString(font, key, tx + tw / 2 - font.width(key) / 2, ty + 6, lit ? 0xFFF5ECFF : holding ? 0xFFB8A8D8 : 0xFF5E5868, true);
            } else {
                g.fill(tx + tw / 2 - 1, ty + tw / 2 - 1, tx + tw / 2 + 1, ty + tw / 2 + 1, 0xFF3A3040);
            }
        }
        // Nome do item escolhido: aparece ao trocar e some devagar.
        ItemStack sel = p.getMainHandItem();
        float age = p.tickCount - selectedAt + pt;
        float a = age < 50 ? 1 : Mth.clamp(1 - (age - 50) / 30f, 0, 1);
        if (!sel.isEmpty() && a > 0.05f) {
            Component name = sel.getHoverName();
            g.drawString(font, name, w / 2 - font.width(name) / 2, ty - 12, Subtitles.alpha(0xE8DCC0, a), true);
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

    /** Barra do Devorador: vida, estado da cura (o ponto central do confronto) e o órgão exposto. */
    private static boolean boss(GuiGraphics g, Font font, Minecraft mc, LocalPlayer p, int w) {
        com.ohm.entity.Devorador dv = null;
        for (var e : mc.level.getEntitiesOfClass(com.ohm.entity.Devorador.class, p.getBoundingBox().inflate(40))) {
            if (e.isAlive() && e.fighting()) dv = e;
        }
        if (dv == null) return false;
        // Centralizada; em telas estreitas, à esquerda do painel de objetivo (nunca por cima dele).
        int bw = Math.min(260, w - 2 * 174), x;
        if (bw >= 160) {
            x = w / 2 - bw / 2;
        } else {
            bw = Math.min(260, w - 174 - 24);
            x = 12 + (w - 174 - 24 - bw) / 2;
        }
        int y = 12, cx = x + bw / 2;
        Component name = Component.translatable("entity.ohm.devorador_ecos");
        g.drawString(font, name, cx - font.width(name) / 2, y, 0xFFE0D2B8, true);
        float hp = dv.getHealth() / dv.getMaxHealth();
        g.fill(x - 1, y + 10, x + bw + 1, y + 17, 0xC0000000);
        bar(g, x, y + 11, bw, 5, hp, 0, VIDA);
        g.fill(x + bw / 2, y + 10, x + bw / 2 + 1, y + 17, 0x80F5ECD8); // marca da segunda fase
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
        int bw = 180, x = w / 2 - bw / 2, y = 14;
        Component name = focus.getDisplayName();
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
