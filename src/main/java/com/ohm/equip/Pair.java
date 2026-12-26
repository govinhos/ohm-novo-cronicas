package com.ohm.equip;

import com.ohm.OhmMod;
import com.ohm.combat.Arms;
import com.ohm.registry.OhmItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Armas em par (0.9.9): um item só na bolsa, duas peças nas mãos. Enquanto a arma está na mão principal e a outra está
 * livre, o servidor mantém nela a peça da esquerda, que não pode ser guardada, largada nem perdida: fora dali ela some.
 * 0.10.1: com um baú, funil ou outra tela aberta a peça nem existe, então não há o que transferir; ela volta ao fechar.
 * Mão esquerda ocupada (tocha, escudo) é respeitada; a arma fica com uma peça só.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Pair {
    private Pair() {}

    /** Arma em par e a peça da esquerda. Par novo é uma linha aqui e {@code copy(...)} em OhmItems. */
    private static final Map<Arms.Profile, Supplier<Item>> PAIRS = Map.of(Arms.DENTES, OhmItems.DENTES_VAU_COPIA, Arms.PUNHOS, OhmItems.PUNHOS_FUNDIDOR_COPIA,
            Arms.ADAGAS, OhmItems.ADAGAS_TREINO_COPIA, Arms.MANOPLAS, OhmItems.MANOPLAS_TREINO_COPIA);

    /** Peça que esta arma põe na mão esquerda, ou null. */
    public static Item copyOf(ItemStack main) {
        Arms.Profile p = Arms.of(main);
        Supplier<Item> c = p == null ? null : PAIRS.get(p);
        return c == null ? null : c.get();
    }

    public static boolean copy(ItemStack s) {
        if (!s.isEmpty()) for (Supplier<Item> c : PAIRS.values()) if (s.is(c.get())) return true;
        return false;
    }

    /** Esta arma cabe nas mãos agora? A de par precisa da esquerda livre, ou já com uma peça de par. */
    public static boolean fits(ServerPlayer sp, Arms.Profile to) { ItemStack off = sp.getOffhandItem(); return !PAIRS.containsKey(to) || off.isEmpty() || copy(off); }

    /** A peça da esquerda no mesmo tick da troca: no ar, um tick com meio par seria outra arma (0.10.24). */
    public static void fit(ServerPlayer sp) {
        Item want = copyOf(sp.getMainHandItem());
        ItemStack off = sp.getOffhandItem();
        if (copy(off) && !(want != null && off.is(want))) sp.getInventory().offhand.set(0, off = ItemStack.EMPTY);
        if (want != null && off.isEmpty()) sp.getInventory().offhand.set(0, new ItemStack(want));
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || !sp.isAlive()) return;
        Inventory inv = sp.getInventory();
        for (int i = 0; i < inv.items.size(); i++) if (copy(inv.items.get(i))) inv.items.set(i, ItemStack.EMPTY);
        if (copy(sp.containerMenu.getCarried())) sp.containerMenu.setCarried(ItemStack.EMPTY);
        boolean elsewhere = sp.containerMenu != sp.inventoryMenu;
        ItemStack off = inv.offhand.get(0);
        Item want = copyOf(sp.getMainHandItem());
        if (copy(off) && !(want != null && off.is(want))) inv.offhand.set(0, off = ItemStack.EMPTY);
        if (elsewhere) { if (copy(off)) inv.offhand.set(0, ItemStack.EMPTY); return; }
        if (want != null && off.isEmpty()) inv.offhand.set(0, new ItemStack(want));
    }

    /** Antes do primeiro clique na tela que abriu. */
    @SubscribeEvent
    public static void opened(net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Open event) {
        Inventory inv = event.getEntity().getInventory();
        if (copy(inv.offhand.get(0))) inv.offhand.set(0, ItemStack.EMPTY);
    }

    /** Moldura, suporte de armadura e quem mais aceitasse a peça da mão esquerda. */
    @SubscribeEvent
    public static void give(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract event) { if (copy(event.getItemStack())) event.setCanceled(true); }
    @SubscribeEvent
    public static void give(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific event) { if (copy(event.getItemStack())) event.setCanceled(true); }
    @SubscribeEvent
    public static void put(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) { if (copy(event.getItemStack())) event.setCanceled(true); }

    @SubscribeEvent
    public static void toss(ItemTossEvent event) { if (copy(event.getEntity().getItem())) event.setCanceled(true); }

    @SubscribeEvent
    public static void drops(LivingDropsEvent event) { event.getDrops().removeIf(e -> copy(e.getItem())); }
}
