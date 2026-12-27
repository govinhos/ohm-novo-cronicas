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
 * Troca rápida. Toque = espaço A ↔ espaço B, escolhidos na ficha ({@link Loadout}); em combate a roda do mouse faz o mesmo.
 * Shift + toque = primeiro consumível do cinto. Poção (V) e técnica (G) continuam independentes.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class QuickSwap {
    public static final KeyMapping SWAP = new KeyMapping("ohm.tecla.troca_arma", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, "ohm.tecla.categoria");
    /** 0.8.0: golpe de apoio com a arma da reserva; só responde durante a abertura. */
    public static final KeyMapping SUPPORT = new KeyMapping("ohm.tecla.apoio", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F, "ohm.tecla.categoria");
    private static float openFrom, openTicks, closedAt = -100;
    private static final float FADE = 8;
    private static com.ohm.combat.Backup.Way openWay = com.ohm.combat.Backup.Way.PARRY;
    /** A defesa que abriu a janela: diz qual dos dois golpes da reserva o F fará. */
    public static com.ohm.combat.Backup.Way openWay() { return openWay; }

    /** Brilho do indicador: 1 enquanto a abertura dura e 0,4 s de saída suave depois dela. */
    public static float glow(float pt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return 0;
        if (opening(pt) > 0) return 1;
        float end = openTicks > 0 ? openFrom + openTicks : closedAt, age = mc.player.tickCount + pt - end;
        return age < 0 || age > FADE ? 0 : 1 - age / FADE;
    }

    /** O servidor abriu (ticks) ou encerrou (0) a janela do apoio. */
    public static void opening(int ticks, com.ohm.combat.Backup.Way way) {
        Minecraft mc = Minecraft.getInstance();
        if (ticks > 0) openWay = way; // ao fechar, o nome continua o mesmo enquanto apaga
        if (ticks == 0 && opening(0f) > 0) closedAt = mc.player.tickCount; // usado ou cancelado: apaga em vez de sumir
        openTicks = mc.player == null ? 0 : ticks;
        if (mc.player == null || ticks == 0) return;
        openFrom = mc.player.tickCount;
        mc.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(com.ohm.registry.OhmSounds.SUPPORT_READY.get(), 1f, 0.55f));
    }

    /** Sair do mundo esquece as janelas: a contagem do jogador recomeça e uma abertura antiga reapareceria. */
    @SubscribeEvent
    public static void left(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        ParryClient.forget();
        openTicks = waitTicks = renewTicks = rivetTicks = 0;
        deniedAt = jumpAt = -100;
        closedAt = -100;
    }

    private static float waitFrom, waitTicks, renewFrom, renewTicks;

    /** A troca encheu o vigor: começa a espera. */
    public static void renewing(int ticks) {
        Minecraft mc = Minecraft.getInstance();
        renewTicks = mc.player == null ? 0 : ticks;
        renewFrom = mc.player == null ? 0 : mc.player.tickCount;
    }

    private static float deniedAt = -100, jumpAt = -100, jumped, rivetFrom, rivetTicks;

    /** O servidor recusou a troca, ou a Mão firme adiantou a espera. O tempo certo vem junto. */
    public static void answered(boolean denied, int left) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        float before = renewLeft(0) * 20;
        renewing(left);
        if (denied) {
            deniedAt = mc.player.tickCount;
            mc.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.CHAIN_HIT, 0.7f, 0.4f));
        } else { jumped = Math.max(0, before - left); jumpAt = mc.player.tickCount; }
    }

    private static float since(float at, float pt) { Minecraft mc = Minecraft.getInstance(); return mc.player == null ? 1000 : mc.player.tickCount + pt - at; }
    /** Clarão da recusa (1 → 0). */
    public static float denied(float pt) { float a = since(deniedAt, pt); return a < 0 || a > 8 ? 0 : 1 - a / 8; }
    /** Pedaço do arco que a Mão firme acabou de tirar (parte da espera) e o brilho dele. */
    public static float jumpPart() { return jumped / Loadout.RENEW; }
    public static float jump(float pt) { float a = since(jumpAt, pt); return a < 0 || a > 14 ? 0 : 1 - a / 14; }

    /** O rebite armou o próximo golpe (ticks) ou já foi gasto (0). */
    public static void riveted(int ticks) { Minecraft mc = Minecraft.getInstance(); rivetTicks = mc.player == null ? 0 : ticks; rivetFrom = mc.player == null ? 0 : mc.player.tickCount; }
    public static float rivet(float pt) { float a = since(rivetFrom, pt); return rivetTicks <= 0 || a < 0 || a >= rivetTicks ? 0 : 1 - a / rivetTicks; }

    /** Segundos até a troca encher o vigor de novo (0: pronta) e a parte que falta (1 → 0). */
    public static float renewLeft(float pt) {
        Minecraft mc = Minecraft.getInstance();
        if (renewTicks <= 0 || mc.player == null) return 0;
        float age = mc.player.tickCount + pt - renewFrom;
        return age < 0 || age >= renewTicks ? 0 : (renewTicks - age) / 20f;
    }
    public static float renewPart(float pt) { return Math.min(1, renewLeft(pt) * 20 / Loadout.RENEW); }

    public static void waiting(int ticks) {
        Minecraft mc = Minecraft.getInstance();
        waitTicks = mc.player == null ? 0 : ticks;
        waitFrom = mc.player == null ? 0 : mc.player.tickCount;
    }

    /** Quanto falta para a técnica sem cargas voltar (1 → 0). */
    public static float waiting(float pt) {
        Minecraft mc = Minecraft.getInstance();
        if (waitTicks <= 0 || mc.player == null) return 0;
        float age = mc.player.tickCount + pt - waitFrom;
        return age < 0 || age >= waitTicks ? 0 : 1 - age / waitTicks;
    }

    /** Segundos que faltam, a partir da parte que {@link #opening(float)} devolve. */
    public static float openLeft(float part) { return part * openTicks / 20f; }

    /** Quanto resta da abertura (1 → 0); 0 = fechada. */
    public static float opening(float pt) {
        Minecraft mc = Minecraft.getInstance();
        if (openTicks <= 0 || mc.player == null) return 0;
        float age = mc.player.tickCount + pt - openFrom;
        return age < 0 || age >= openTicks ? 0 : 1 - age / openTicks;
    }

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

    // ------------------------------------------------------------------ roda e números (0.10.41, orientação 060)
    private static int heldAt = -1, rolledAt = -100;

    private static boolean live(Minecraft mc) { return mc.player != null && mc.screen == null && !mc.player.isSpectator() && !Cinema.active() && !InputGate.locked() && ClientState.inCampaign(); }

    /** Em combate a roda é a mesma troca do C, com a mesma espera: nunca passa por ferramenta, poção ou terceira arma. */
    @SubscribeEvent
    public static void roll(net.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (!live(mc) || event.getScrollDeltaY() == 0 || !Loadout.threatened(mc.player)) return;
        Inventory inv = mc.player.getInventory();
        int to = Loadout.target(inv);
        if (to < 0 || to == inv.selected) return; // sem par: a roda continua sendo a do jogo
        event.setCanceled(true);
        if (Math.abs(mc.player.tickCount - rolledAt) < 6) return; // uma volta da roda manda vários passos
        rolledAt = mc.player.tickCount;
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.ohm.net.Payloads.Action("troca", 0));
    }

    @SubscribeEvent
    public static void before(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        heldAt = mc.player == null ? -1 : mc.player.getInventory().selected;
    }

    /**
     * Número do cinto em combate. Só as teclas mudam o lugar escolhido dentro do tique (o servidor muda entre eles), e o jogo só o
     * manda no tique seguinte: dá para desfazer aqui. A arma do outro espaço vira a troca comum; terceira arma é recusada.
     */
    private static void numbers(Minecraft mc) {
        if (heldAt < 0 || !live(mc)) return;
        Inventory inv = mc.player.getInventory();
        int to = inv.selected;
        if (to == heldAt || com.ohm.combat.Arms.of(inv.items.get(to)) == null || !Loadout.threatened(mc.player)) return;
        int first = Loadout.slotOf(inv, Loadout.Role.PRINCIPAL), second = Loadout.slotOf(inv, Loadout.Role.SECUNDARIA);
        if (first < 0 || second < 0) return;
        inv.selected = heldAt;
        boolean pair = heldAt == first || heldAt == second;
        if (to != first && to != second) answered(true, Math.round(renewLeft(0) * 20));
        else if (pair) net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.ohm.net.Payloads.Action("troca", 0));
        else if (to != Loadout.target(inv) && renewLeft(0) > 0) answered(true, Math.round(renewLeft(0) * 20)); // poção no meio não encurta a espera
        else inv.selected = to;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        numbers(mc);
        boolean support = false;
        while (SUPPORT.consumeClick()) support = true;
        if (support && Airborne.barred()) { Airborne.refused(); support = false; }
        if (support && opening(0f) > 0 && mc.screen == null && !Cinema.active() && !InputGate.locked() && ClientState.inCampaign())
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.ohm.net.Payloads.Action("apoio", 0));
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
        int to = Loadout.target(inv);
        if (to < 0 && Loadout.weapon(mc.player.getOffhandItem())) { // 0.8.0: a única arma está na outra mão: o servidor a traz de volta
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.ohm.net.Payloads.Action("troca", 0));
            return;
        }
        if (to < 0 || to == inv.selected) return;
        // 0.7.2: quem troca é o servidor (0,3 s fora de golpe; durante um golpe, na recuperação).
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.ohm.net.Payloads.Action("troca", 0));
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
