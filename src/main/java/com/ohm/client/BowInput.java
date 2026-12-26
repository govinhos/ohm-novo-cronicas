package com.ohm.client;

import com.ohm.OhmMod;
import com.ohm.combat.Arms;
import com.ohm.combat.Bow;
import com.ohm.net.Payloads;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Segurar e soltar do arco (0.10.4). Com ele na mão, o ataque não chega ao Minecraft nem ao Epic Fight: os cliques são gastos aqui,
 * antes dos dois. O servidor recebe só "desceu", "subiu" e "a guarda desfez"; tensão e disparo são dele ({@link Bow}).
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class BowInput {
    private static boolean down;
    /** A guarda desfez o tiro: o ataque precisa subir antes de valer de novo. */
    private static boolean spent;

    private BowInput() {}

    public static boolean holding() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && ClientState.inCampaign() && Bow.wields(Arms.of(mc.player.getMainHandItem()));
    }

    // Depois da trava de entrada (HIGHEST) e antes do jogo e do Epic Fight, que lêem as teclas mais tarde no mesmo tick.
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void tick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (!holding()) {
            if (down) { down = false; send(0); }
            spent = false;
            return;
        }
        KeyMapping hit = mc.options.keyAttack, ef = com.ohm.client.hud.Subtitles.efMapping("attack"), guard = com.ohm.client.hud.Subtitles.efMapping("guard");
        boolean tap = drain(hit) | drain(ef), held = hit.isDown() || ef != null && ef.isDown();
        boolean free = mc.screen == null && !com.ohm.client.cinema.Cinema.active() && !InputGate.locked() && !mc.isPaused()
                && !(mc.player.getVehicle() instanceof com.ohm.mount.Bruma) && !(mc.player.getVehicle() instanceof com.ohm.entity.Manso);
        boolean shield = guard != null ? guard.isDown() : mc.options.keyUse.isDown();
        if (!held) spent = false;
        if (down && (shield || !free)) { down = false; spent = held; send(2); return; }
        if (Airborne.barred()) { if (down) { down = false; send(2); } spent = held; return; }
        if (!free || shield || spent) return;
        if (!down && (held || tap)) {
            float v = com.ohm.compat.EpicFightBridge.stamina();
            if (v >= 0 && v * 100 < Bow.LOW) { CombatIntent.deniedAt = mc.player.tickCount; spent = held; return; }
            SpellAim.now(mc); // a direção chega antes do pedido
            down = true;
            send(1);
        }
        if (down && !held) { SpellAim.now(mc); down = false; send(0); }
    }

    private static boolean drain(KeyMapping k) {
        boolean any = false;
        while (k != null && k.consumeClick()) any = true;
        return any;
    }

    private static void send(int what) { PacketDistributor.sendToServer(new Payloads.Action("arco", what)); }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { down = spent = false; }
}
