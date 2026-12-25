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
    public static int replyUntil = -100;
    private static int lastClick = -100, combo, dodgeAt = -100;

    private CombatIntent() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void attack(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !ClientState.inCampaign() || !com.ohm.compat.Compat.epicFight()) return;
        if (mc.player.getVehicle() instanceof com.ohm.mount.Bruma || mc.player.getVehicle() instanceof com.ohm.entity.Manso) { // sem combate montado (0.9.0)
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        if (BowInput.holding() || SampleInput.on()) { // 0.10.4: segurar e soltar é do arco
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        boolean combat = EpicFightBridge.isCombat();
        if (!combat) {
            if (mc.hitResult instanceof EntityHitResult eh && eh.getEntity() instanceof LivingEntity) {
                event.setCanceled(true);
                event.setSwingHand(false);
            }
            return;
        }
        // 0.7.1 (doc 015 §2/016): esquiva pedida tem prioridade sobre o próximo corte. Com a esquiva apertada há até
        // 6 ticks, o clique de ataque é descartado para o Epic Fight executar a esquiva no fim da recuperação.
        net.minecraft.client.KeyMapping dk = com.ohm.client.hud.Subtitles.efMapping("dodge");
        if (dk != null && dk.isDown()) dodgeAt = mc.player.tickCount;
        if (mc.player.tickCount - dodgeAt <= 6) {
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        // 0.7.1 (doc 016 P1·4): o custo é o do PRÓXIMO corte do encadeamento (9, 11, 14), a mesma conta do servidor.
        var arm = com.ohm.combat.Arms.of(mc.player.getMainHandItem());
        float st = EpicFightBridge.stamina();
        int ago = mc.player.tickCount - lastClick;
        float cost = com.ohm.combat.Vigor.nextCost(ago, combo, arm, ClientGuild.mastery().has(com.ohm.progress.Node.ESPADA_FIO));
        int next = ago <= com.ohm.combat.Vigor.COMBO_GAP ? Math.min(2, combo + 1) : 0;
        cost += com.ohm.equip.Fittings.extra(mc.player.getMainHandItem(), next, mc.player.isSprinting()); // 0.10.0: encaixe da arma
        if (com.ohm.combat.Spells.wields(arm)) { // 0.10.3: magia gasta Energia, nunca vigor; sem ela o clique não vira soco
            if (ClientState.energy() < com.ohm.combat.Spells.BASIC) {
                event.setCanceled(true);
                event.setSwingHand(false);
                com.ohm.client.hud.Subtitles.say(1, "", "ohm.dica.feitico.sem_energia");
                return;
            }
            cost = 0;
        }
        if (mc.player.tickCount <= replyUntil) cost = 0; // réplica depois da defesa: o servidor também não cobra
        if (st >= 0 && st * 100f < cost) {
            event.setCanceled(true);
            event.setSwingHand(false);
            deniedAt = mc.player.tickCount;
            return;
        }
        combo = next;
        lastClick = mc.player.tickCount;
    }

    /** Marca a esquiva a cada tick (o clique de ataque pode chegar depois do toque na esquiva). */
    @SubscribeEvent
    public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !com.ohm.compat.Compat.epicFight()) return;
        net.minecraft.client.KeyMapping dk = com.ohm.client.hud.Subtitles.efMapping("dodge");
        if (dk != null && dk.isDown()) dodgeAt = mc.player.tickCount;
    }
}
