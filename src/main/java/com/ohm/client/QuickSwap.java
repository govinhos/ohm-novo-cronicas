package com.ohm.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.ohm.OhmMod;
import com.ohm.client.cinema.Cinema;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

/**
 * 0.7.1 (doc 016 P2): estrutura de troca rápida entre arma principal, arma secundária e consumível, sem mover itens
 * nem perder atalhos: só muda o atalho ativo do cinto. Os papéis são lidos do próprio cinto a cada toque (a primeira
 * arma é a principal, a segunda é a secundária, o primeiro comestível/bebível é o consumível). Poção (V) e técnica
 * (G) continuam independentes. Toque = alterna principal ↔ secundária; Shift + toque = consumível.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class QuickSwap {
    public static final KeyMapping SWAP = new KeyMapping("ohm.tecla.troca_arma", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, "ohm.tecla.categoria");
    public enum Role { PRINCIPAL, SECUNDARIA, CONSUMIVEL }

    private static Role shown;
    private static float shownAt = -100;

    private QuickSwap() {}

    static boolean weapon(ItemStack s) {
        if (s.isEmpty()) return false;
        if (s.is(com.ohm.registry.OhmItems.ESPADA_VIAGEM.get())) return true;
        var it = s.getItem();
        return it instanceof net.minecraft.world.item.SwordItem || it instanceof net.minecraft.world.item.AxeItem
                || it instanceof net.minecraft.world.item.TridentItem || it instanceof net.minecraft.world.item.ProjectileWeaponItem;
    }

    static boolean consumable(ItemStack s) {
        if (s.isEmpty()) return false;
        var u = s.getUseAnimation();
        return u == net.minecraft.world.item.UseAnim.EAT || u == net.minecraft.world.item.UseAnim.DRINK;
    }

    /** Atalho do cinto que faz o papel pedido, ou −1. */
    public static int slotOf(Inventory inv, Role r) {
        int seen = 0;
        for (int i = 0; i < Inventory.getSelectionSize(); i++) {
            ItemStack s = inv.items.get(i);
            if (r == Role.CONSUMIVEL ? consumable(s) : weapon(s)) {
                if (r != Role.SECUNDARIA || seen++ == 1) return i;
                if (r == Role.SECUNDARIA) continue;
            }
        }
        return -1;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean pressed = false;
        while (SWAP.consumeClick()) pressed = true;
        if (!pressed || mc.player == null || mc.screen != null || Cinema.active() || InputGate.locked() || !ClientState.inCampaign()) return;
        Inventory inv = mc.player.getInventory();
        Role want;
        if (net.minecraft.client.gui.screens.Screen.hasShiftDown()) want = Role.CONSUMIVEL;
        else want = inv.selected == slotOf(inv, Role.PRINCIPAL) ? Role.SECUNDARIA : Role.PRINCIPAL;
        int slot = slotOf(inv, want);
        if (slot < 0 && want == Role.SECUNDARIA) { want = Role.PRINCIPAL; slot = slotOf(inv, want); }
        if (slot < 0 || slot == inv.selected) return;
        inv.selected = slot; // o servidor recebe a troca de atalho pelo pacote vanilla de seleção
        shown = want;
        shownAt = mc.player.tickCount;
    }

    /** Faixa breve com o papel do item escolhido (some em 1,5 s). */
    public static void render(GuiGraphics g, Font font, int w, int y, float now) {
        if (shown == null) return;
        float age = now - shownAt;
        if (age > 30) return;
        float a = Mth.clamp(age < 22 ? 1 : 1 - (age - 22) / 8f, 0, 1);
        String t = Component.translatable("ohm.hud.troca." + shown.name().toLowerCase()).getString();
        int tw = font.width(t) + 12;
        g.fill(w / 2 - tw / 2, y - 2, w / 2 + tw / 2, y + 10, ((int) (a * 0xC0) << 24) | 0x141820);
        g.drawString(font, t, w / 2 - font.width(t) / 2, y, com.ohm.client.hud.Subtitles.alpha(0xD9B25F, a), false);
    }
}
