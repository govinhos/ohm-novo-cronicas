package com.ohm.campaign;

import com.ohm.OhmMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 0.8.0 (doc 018 §1): a palavra final sobre alcance e obstrução é do servidor. A lente do ombro enxerga atrás de uma
 * quina que o personagem não alcança; aqui o caminho é medido dos olhos dele até o ponto clicado.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Reach {
    private Reach() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void block(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.level().dimension() != Layout.ELDHOLLOW) return;
        Vec3 eye = sp.getEyePosition(), at = event.getHitVec().getLocation();
        // Dois olhos possíveis (o do tick atual e o do anterior): o clique chega um pouco depois do movimento.
        if (open(sp, eye, event, at) || open(sp, eye.subtract(sp.getDeltaMovement()), event, at)) return;
        event.setCancellationResult(InteractionResult.FAIL);
        event.setCanceled(true);
    }

    private static boolean open(ServerPlayer sp, Vec3 eye, PlayerInteractEvent.RightClickBlock event, Vec3 at) {
        var h = sp.level().clip(new ClipContext(eye, at, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, sp));
        return h.getType() == HitResult.Type.MISS || h.getBlockPos().equals(event.getPos()) || h.getLocation().distanceTo(at) < 0.35;
    }
}
