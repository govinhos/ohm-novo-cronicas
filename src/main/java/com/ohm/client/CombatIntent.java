package com.ohm.client;

import com.ohm.OhmMod;
import com.ohm.compat.EpicFightBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;

/**
 * 0.7.0 (doc 015 §1): um controle por ação. Com o Epic Fight, a campanha fica sempre em combate
 * ({@link EpicFightBridge#update}); este porteiro só cobre a transição (primeiro tick, volta de cena, perfil
 * carregando): enquanto o modo ainda não confirmou, o clique contra criatura é anulado (sem soco, braço, dano ou
 * empurrão) e nada é reemitido. O servidor repete a regra em {@code EpicFightServer.vanillaAttack}.
 *
 * <p>0.7.0 (§2): sem vigor para o próximo corte, o clique é negado antes da animação, com aviso na HUD.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class CombatIntent {
    /** Momento (tick do cliente) da última negação por falta de vigor: a HUD pisca a barra. */
    public static int deniedAt = -100;

    private CombatIntent() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void attack(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !ClientState.inCampaign() || !com.ohm.compat.Compat.epicFight()) return;
        boolean combat = EpicFightBridge.isCombat();
        if (!combat) {
            if (mc.hitResult instanceof EntityHitResult eh && eh.getEntity() instanceof LivingEntity) {
                event.setCanceled(true);
                event.setSwingHand(false);
            }
            return;
        }
        // Vigor: cada corte custa ao menos 9 em 100. Sem saldo, o golpe nem começa.
        float st = EpicFightBridge.stamina();
        if (st >= 0 && st * 100f < com.ohm.combat.Vigor.ATTACK_COST[0]) {
            event.setCanceled(true);
            event.setSwingHand(false);
            deniedAt = mc.player.tickCount;
        }
    }
}
