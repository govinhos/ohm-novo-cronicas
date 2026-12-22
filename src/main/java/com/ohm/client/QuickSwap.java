package com.ohm.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.ohm.OhmMod;
import com.ohm.client.cinema.Cinema;
import com.ohm.equip.Loadout;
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
 * Troca rápida. Toque = principal ↔ secundária, as duas escolhidas na ficha (0.7.2, {@link Loadout}; sem escolha vale
 * a ordem do cinto); Shift + toque = primeiro consumível do cinto. Poção (V) e técnica (G) continuam independentes.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class QuickSwap {
    public static final KeyMapping SWAP = new KeyMapping("ohm.tecla.troca_arma", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, "ohm.tecla.categoria");
    public enum Role { PRINCIPAL, SECUNDARIA, CONSUMIVEL }

    private static Role shown;
    private static float shownAt = -100;

    private QuickSwap() {}

    static boolean consumable(ItemStack s) {
        if (s.isEmpty()) return false;
        var u = s.getUseAnimation();
        return u == net.minecraft.world.item.UseAnim.EAT || u == net.minecraft.world.item.UseAnim.DRINK;
    }

    private static int consumableSlot(Inventory inv) {
        for (int i = 0; i < Inventory.getSelectionSize(); i++) if (consumable(inv.items.get(i))) return i;
        return -1;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean pressed = false;
        while (SWAP.consumeClick()) pressed = true;
        if (!pressed || mc.player == null || mc.screen != null || Cinema.active() || InputGate.locked() || !ClientState.inCampaign()) return;
        Inventory inv = mc.player.getInventory();
        if (net.minecraft.client.gui.screens.Screen.hasShiftDown()) {
            int slot = consumableSlot(inv);
            if (slot < 0 || slot == inv.selected) return;
            inv.selected = slot; // o servidor recebe a troca de atalho pelo pacote vanilla de seleção
            show(Role.CONSUMIVEL, mc.player.tickCount);
            return;
        }
        int first = Loadout.slotOf(inv, Loadout.Role.PRINCIPAL), second = Loadout.slotOf(inv, Loadout.Role.SECUNDARIA);
        boolean toSecond = second >= 0 && (inv.selected == first || first < 0);
        int to = toSecond ? second : first;
        if (to < 0 || to == inv.selected) return;
        // 0.7.2: quem troca é o servidor (0,3 s fora de golpe; durante um golpe, na recuperação).
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.ohm.net.Payloads.Action("troca", 0));
        show(toSecond ? Role.SECUNDARIA : Role.PRINCIPAL, mc.player.tickCount);
    }

    private static void show(Role r, int at) {
        shown = r;
        shownAt = at;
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
