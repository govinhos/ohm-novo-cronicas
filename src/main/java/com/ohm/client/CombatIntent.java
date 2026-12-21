package com.ohm.client;

import com.ohm.OhmMod;
import com.ohm.compat.EpicFightBridge;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;

/**
 * 0.6.7 (doc 014 §1): nenhum golpe vanilla durante a exploração da campanha com o Epic Fight.
 *
 * <p>O clique de ataque contra uma criatura, fora do modo de combate do Epic Fight, é anulado aqui (sem soco, braço,
 * dano ou empurrão); o servidor confere a mesma regra em {@code CampaignEvents.vanillaAttack}. Blocos, coleta, baús,
 * uso de itens e conversas não passam por esta regra.</p>
 *
 * <p>Variante "prontidão" ({@link Controls#readiness}): com arma na mão, o clique guarda a intenção (alvo e instante),
 * pede o modo de combate uma vez e, quando o Epic Fight confirmar, entrega o clique uma única vez se o alvo ainda for o
 * mesmo. Diálogo, cena, tela, morte, troca de alvo ou mais de 10 ticks descartam a intenção. O repouso volta sozinho só
 * se foi o OHM que entrou em combate, depois de 6 s sem inimigo perto, sem guarda, golpe ou dano.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class CombatIntent {
    private static final int MAX_WAIT = 10, CALM_TICKS = 120;
    private static int pendingTarget = -1, pendingAge, calm;
    private static boolean autoEntered;

    private CombatIntent() {}

    static boolean weapon(ItemStack s) {
        return s.getItem() instanceof SwordItem || s.getItem() instanceof AxeItem || s.is(com.ohm.registry.OhmItems.ESPADA_VIAGEM.get());
    }

    private static boolean applies(Minecraft mc) {
        return mc.player != null && ClientState.inCampaign() && com.ohm.compat.Compat.epicFight();
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void attack(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) return;
        Minecraft mc = Minecraft.getInstance();
        if (!applies(mc) || EpicFightBridge.isCombat()) return; // em combate o Epic Fight decide o golpe
        if (!(mc.hitResult instanceof EntityHitResult eh) || !(eh.getEntity() instanceof LivingEntity target)) return;
        event.setCanceled(true);
        event.setSwingHand(false);
        if (!Controls.readiness() || InputGate.locked() || !weapon(mc.player.getMainHandItem())) return;
        if (pendingTarget >= 0) return; // já há uma intenção esperando: sem golpe duplicado
        pendingTarget = target.getId();
        pendingAge = 0;
        if (EpicFightBridge.enterCombat()) autoEntered = true;
        else pendingTarget = -1;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!applies(mc)) {
            pendingTarget = -1;
            autoEntered = false;
            calm = 0;
            return;
        }
        boolean combat = EpicFightBridge.isCombat();
        if (pendingTarget >= 0) {
            boolean valid = ++pendingAge <= MAX_WAIT && !InputGate.locked() && mc.screen == null && mc.player.isAlive()
                    && mc.hitResult instanceof EntityHitResult eh && eh.getEntity().getId() == pendingTarget
                    && weapon(mc.player.getMainHandItem());
            if (!valid) pendingTarget = -1;
            else if (combat) {
                pendingTarget = -1;
                KeyMapping.click(mc.options.keyAttack.getKey()); // um único clique, já no modo do Epic Fight
            }
        }
        if (!Controls.readiness() || !autoEntered) { calm = 0; return; }
        if (!combat) {
            if (!InputGate.locked() && pendingTarget < 0) autoEntered = false; // o jogador saiu à mão: respeita
            calm = 0;
            return;
        }
        var p = mc.player;
        boolean threat = !mc.level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(14),
                e -> e instanceof Enemy && e.isAlive() && e != p).isEmpty();
        boolean busy = threat || p.isUsingItem() || p.swinging || p.hurtTime > 0 || InputGate.locked() || pendingTarget >= 0;
        calm = busy ? 0 : calm + 1;
        if (calm >= CALM_TICKS) {
            calm = 0;
            if (EpicFightBridge.leaveCombat()) autoEntered = false;
        }
    }
}
