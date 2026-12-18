package com.ohm.client.hud;

import com.ohm.OhmMod;
import com.ohm.campaign.JourneyData;
import com.ohm.client.ClientState;
import com.ohm.client.OhmClient;
import com.ohm.client.cinema.Cinema;
import com.ohm.combat.Technique;
import com.ohm.entity.Rastejante;
import com.ohm.registry.OhmItems;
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
        vitals(g, font, p, h, pt);
        belt(g, font, p, w, h);
        objective(g, font, j, w);
        enemy(g, font, mc, p, w);
    }

    private static void bar(GuiGraphics g, int x, int y, int w, int h, float k, float ghost, int rgb) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xC0000000);
        g.fill(x, y, x + w, y + h, 0xFF1B1714);
        if (ghost > k) g.fill(x, y, x + Math.round(w * Mth.clamp(ghost, 0, 1)), y + h, 0xFFE8DCC0);
        g.fill(x, y, x + Math.round(w * Mth.clamp(k, 0, 1)), y + h, 0xFF000000 | rgb);
        g.fill(x, y, x + Math.round(w * Mth.clamp(k, 0, 1)), y + 1, 0x40FFFFFF);
    }

    private static void vitals(GuiGraphics g, Font font, LocalPlayer p, int h, float pt) {
        int x = 12, y = h - 46;
        float hp = p.getHealth() / p.getMaxHealth();
        if (shownHp < 0 || shownHp < hp) shownHp = hp;
        else shownHp = Math.max(hp, shownHp - 0.004f);
        g.fill(x - 6, y - 8, x + 128, y + 40, 0x70080606);
        g.fill(x - 6, y - 8, x - 4, y + 40, 0xFF000000 | GOLD);
        g.drawString(font, Component.literal(ClientState.profileOf(p.getUUID()) != null ? ClientState.profileOf(p.getUUID()).name() : p.getName().getString()), x, y - 5, 0xFF000000 | INK, false);
        bar(g, x, y + 6, 110, 5, hp, shownHp, VIDA);
        g.drawString(font, Mth.ceil(p.getHealth()) + "", x + 113, y + 4, 0xFFD9A3A0, false);
        float vigor = p.getFoodData().getFoodLevel() / 20f;
        bar(g, x, y + 15, 80, 3, vigor, 0, VIGOR);
        int armor = p.getArmorValue();
        if (armor > 0) g.drawString(font, "◆" + armor, x + 86, y + 13, 0xFFA9BAC8, false);
        // Técnica: Corte de Ressonância (cargas da inscrição).
        boolean holding = p.getMainHandItem().is(OhmItems.ESPADA_VIAGEM.get());
        int res = ClientState.resonance();
        int ty = y + 24;
        int keyCol = holding && res >= Technique.MAX_CHARGES ? 0xFF000000 | AETHR : 0xFF5E5868;
        String key = OhmClient.TECHNIQUE.getTranslatedKeyMessage().getString();
        g.fill(x, ty, x + 12, ty + 12, 0xC0000000);
        g.renderOutline(x, ty, 12, 12, keyCol);
        g.drawString(font, key, x + 6 - font.width(key) / 2, ty + 2, keyCol, false);
        g.drawString(font, Component.translatable("ohm.tecnica.corte"), x + 16, ty + 2, holding ? 0xFFD8CCF5 : 0xFF6E6878, false);
        for (int i = 0; i < Technique.MAX_CHARGES; i++) {
            int px = x + 16 + font.width(Component.translatable("ohm.tecnica.corte")) + 6 + i * 7;
            boolean on = i < res;
            float pulse = on && res >= Technique.MAX_CHARGES ? 0.75f + 0.25f * Mth.sin((p.tickCount + pt) * 0.3f) : 1;
            g.fill(px, ty + 3, px + 5, ty + 8, on ? Subtitles.alpha(AETHR, pulse) : 0xFF2A2633);
        }
    }

    private static void belt(GuiGraphics g, Font font, LocalPlayer p, int w, int h) {
        int n = 9, s = 18;
        int x0 = w / 2 - n * s / 2, y = h - s - 6;
        for (int i = 0; i < n; i++) {
            int x = x0 + i * s;
            boolean sel = p.getInventory().selected == i;
            g.fill(x + 1, y + 1, x + s - 1, y + s - 1, sel ? 0xB0302517 : 0x90100D0B);
            if (sel) g.renderOutline(x, y, s, s, 0xFF000000 | GOLD);
            ItemStack st = p.getInventory().items.get(i);
            if (!st.isEmpty()) {
                g.renderItem(st, x + 1, y + 1);
                g.renderItemDecorations(font, st, x + 1, y + 1);
            }
        }
        ItemStack off = p.getOffhandItem();
        if (!off.isEmpty()) {
            g.fill(x0 - 24, y + 1, x0 - 8, y + s - 1, 0x90100D0B);
            g.renderItem(off, x0 - 24, y + 1);
        }
        ItemStack sel = p.getMainHandItem();
        if (!sel.isEmpty()) {
            Component name = sel.getHoverName();
            g.drawString(font, name, w / 2 - font.width(name) / 2, y - 11, 0xC0E8DCC0, true);
        }
    }

    private static void objective(GuiGraphics g, Font font, JourneyData j, int w) {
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
