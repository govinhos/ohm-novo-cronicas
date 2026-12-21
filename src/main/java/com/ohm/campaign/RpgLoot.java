package com.ohm.campaign;

import com.ohm.OhmMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Somente recompensas de RPG na campanha (0.6.4, doc 010 §2). Dentro de Eldhollow nenhum item comum nasce de
 * quebra, explosão, física, perda de suporte, água, folhas, lavouras, criaturas, recipientes ou destruição roteirizada.
 * As regras agem no servidor antes de o item existir (BlockDropsEvent, LivingDropsEvent) e uma última verificação
 * de origem barra as rotas indiretas na entrada do item no mundo. Itens já existentes (carregados do disco) e o
 * inventário do jogador não são tocados; outros mundos e regras globais também não.
 *
 * Passam: itens do OHM (saque RPG aprovado, como as placas de sílex do Rastejante), recompensas entregues por
 * {@link #give} (marcadas) e o que o próprio jogador joga ou deixa cair.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class RpgLoot {
    private static final String TAG = "ohm_rpg";

    private RpgLoot() {}

    private static boolean campaign(net.minecraft.world.level.Level l) {
        return l != null && l.dimension() == Layout.ELDHOLLOW;
    }

    /** 0.6.5 (doc 011 §3): saque aprovado por ORIGEM e tipo — só os materiais do Rastejante, só dele. */
    private static boolean crawlerMaterial(ItemStack s) {
        return s.is(com.ohm.registry.OhmItems.FLINT_PLATE.get()) || s.is(com.ohm.registry.OhmItems.SENSORY_CRYSTAL.get())
                || s.is(com.ohm.registry.OhmItems.VIBRATIONAL_MEMBRANE.get());
    }

    /**
     * Entrega de missão: mochila primeiro; cheia, o item cai aos pés do jogador já marcado e dono dele.
     * Devolve true só se o item chegou (mochila ou chão), para a missão marcar como recebida.
     */
    public static boolean give(ServerPlayer sp, ItemStack stack) {
        ItemStack copy = stack.copy();
        if (sp.getInventory().add(copy)) return true;
        ItemEntity e = new ItemEntity(sp.level(), sp.getX(), sp.getY() + 0.3, sp.getZ(), copy);
        e.setNoPickUpDelay();
        e.setTarget(sp.getUUID());
        e.setUnlimitedLifetime();
        e.getPersistentData().putBoolean(TAG, true);
        return sp.level().addFreshEntity(e);
    }

    @SubscribeEvent
    public static void blockDrops(BlockDropsEvent event) {
        if (!campaign(event.getLevel())) return;
        event.getDrops().clear(); // nenhum bloco da campanha solta item
    }

    @SubscribeEvent
    public static void livingDrops(LivingDropsEvent event) {
        if (!campaign(event.getEntity().level())) return;
        if (event.getEntity() instanceof Player) { // o que é do jogador continua dele
            event.getDrops().forEach(e -> e.getPersistentData().putBoolean(TAG, true));
            return;
        }
        if (event.getEntity() instanceof com.ohm.entity.Rastejante) {
            event.getDrops().removeIf(e -> !crawlerMaterial(e.getItem()));
            event.getDrops().forEach(e -> e.getPersistentData().putBoolean(TAG, true));
        } else {
            event.getDrops().clear();
        }
    }

    @SubscribeEvent
    public static void join(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof ItemEntity e) || event.loadedFromDisk() || !campaign(event.getLevel())) return;
        if (event.getLevel().isClientSide()) return;
        if (e.getPersistentData().getBoolean(TAG)) return;
        if (e.getOwner() instanceof Player) return; // o jogador jogou (Q / arrastar)
        event.setCanceled(true);
    }

    /** Lavouras cenográficas: sem pisoteio nem quebra (e, portanto, sem quebra em cadeia). */
    @SubscribeEvent
    public static void trample(BlockEvent.FarmlandTrampleEvent event) {
        if (event.getLevel() instanceof net.minecraft.world.level.Level l && campaign(l)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void breakCrop(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof net.minecraft.world.level.Level l) || !campaign(l)) return;
        if (event.getPlayer().isCreative()) return;
        var b = event.getState().getBlock();
        if (b instanceof CropBlock || b instanceof FarmBlock) event.setCanceled(true);
    }
}
