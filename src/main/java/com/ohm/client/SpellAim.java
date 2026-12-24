package com.ohm.client;

import com.ohm.OhmMod;
import com.ohm.combat.Arms;
import com.ohm.combat.Spells;
import com.ohm.net.Payloads;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * O que o cliente conta às magias (doc 024): quando a tecla da técnica desce e sobe, e para onde a mira da tela aponta, vista
 * dos olhos do personagem. A câmera fica no ombro; sem isso o feitiço passaria ao lado do alvo. Só com um catalisador na mão.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class SpellAim {
    private static boolean down, sent;
    private static int last;

    private SpellAim() {}

    private static boolean holding(Minecraft mc) { return mc.player != null && ClientState.inCampaign() && Spells.wields(Arms.of(mc.player.getMainHandItem())); }
    /** A mira também viaja com o arco e enquanto há Manifestação para usar (0.10.4). */
    private static boolean aiming(Minecraft mc) { return holding(mc) || BowInput.holding() || AethrKeys.live(); }

    /** Manda a mira já, para um pedido que sai neste tick. */
    static void now(Minecraft mc) { if (mc.player != null) aim(mc); }

    /** @return a tecla é das magias neste tick (a técnica comum não deve contar o tempo dela) */
    static boolean key(Minecraft mc, boolean pressed) {
        boolean mine = holding(mc), want = mine && pressed;
        if (want != down) {
            if (want) aim(mc); // a direção chega antes do pedido
            down = want;
            PacketDistributor.sendToServer(new Payloads.Action("magia", want ? 1 : 0));
        }
        return mine && pressed;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (aiming(mc)) aim(mc); else sent = false;
    }

    private static void aim(Minecraft mc) {
        HitResult at = Aim.result();
        Vec3 eye = mc.player.getEyePosition(), d = at == null ? mc.player.getLookAngle() : at.getLocation().subtract(eye);
        // 0.10.3: com alvo fixado, a magia vai para ele; a câmera no ombro deixaria a mira ao lado.
        if (com.ohm.compat.EpicFightBridge.lockTarget() instanceof net.minecraft.world.entity.LivingEntity e && e.isAlive()) d = e.getBoundingBox().getCenter().subtract(eye);
        if (d.lengthSqr() < 0.25) d = mc.player.getLookAngle();
        int p = Spells.pack(d.normalize());
        if (sent && p == last) return;
        sent = true;
        last = p;
        PacketDistributor.sendToServer(new Payloads.Action("mira", p));
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { down = sent = false; }
}
