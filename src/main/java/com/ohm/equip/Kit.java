package com.ohm.equip;

import com.ohm.OhmMod;
import com.ohm.campaign.Guild;
import com.ohm.progress.Path;
import com.ohm.yard.Yard;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Unbreakable;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Empréstimo da Guilda (024, 02-Caminhos): uma arma por personagem. A arma leva o dono e a série; o anexo da Guilda guarda a
 * série em vigor. Peça de outra pessoa, de série vencida ou repetida some, então ela não se perde, não se vende e não se
 * multiplica. Largada, guardada num baú ou perdida na morte, volta à bolsa assim que houver lugar.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Kit {
    private static final String ITEM = "kit_arma", SERIAL = "kit_serie";

    private Kit() {}

    /** Emprestada pela Guilda: sem encaixe, melhoria, venda ou desmonte. Vale nos dois lados. */
    public static boolean lent(ItemStack s) { return !s.isEmpty() && s.has(Loadout.LENT.get()); }

    private static boolean valid(ServerPlayer sp, ItemStack s) {
        Loadout.Lent l = s.get(Loadout.LENT.get());
        CompoundTag t = Guild.tag(sp);
        return l != null && l.owner().equals(sp.getUUID()) && l.serial() == t.getInt(SERIAL)
                && BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals(t.getString(ITEM));
    }

    private static ItemStack issue(ServerPlayer sp, ItemStack s) {
        CompoundTag t = Guild.tag(sp);
        int n = t.getInt(SERIAL) + 1;
        t.putInt(SERIAL, n); // a série anterior deixa de valer onde quer que esteja
        t.putString(ITEM, BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
        s.set(Loadout.LENT.get(), new Loadout.Lent(sp.getUUID(), n));
        s.set(DataComponents.UNBREAKABLE, new Unbreakable(false));
        return s;
    }

    private static int find(ServerPlayer sp) {
        Inventory inv = sp.getInventory();
        for (int i = 0; i < inv.items.size(); i++) if (valid(sp, inv.items.get(i))) return i;
        return -1;
    }

    /**
     * Passa a lutar por este caminho. A arma do próprio jogador vem antes do empréstimo; nesse caso a emprestada é devolvida.
     * Confere tudo antes de mudar qualquer coisa.
     * @return null se deu certo, ou a chave do aviso
     */
    public static String choose(ServerPlayer sp, Path path) {
        if (Yard.in(sp) || com.ohm.combat.Arms.scripted(sp)) return "ohm.caminho.agora_nao";
        com.ohm.combat.Support.cancel(sp); // a arma do apoio volta ao lugar antes de mexer na bolsa
        Inventory inv = sp.getInventory();
        int first = Loadout.slotOf(inv, Loadout.Role.PRINCIPAL), kit = find(sp), at = path.own(inv);
        if (at < 0) {
            ItemStack loan = path.lend();
            if (kit >= 0 && inv.items.get(kit).is(loan.getItem())) at = kit;
            else {
                at = kit >= 0 ? kit : inv.getFreeSlot();
                if (at < 0) return "ohm.caminho.sem_espaco";
                inv.items.set(at, issue(sp, loan));
            }
        } else if (kit >= 0 || !Guild.tag(sp).getString(ITEM).isEmpty()) {
            if (kit >= 0) inv.items.set(kit, ItemStack.EMPTY);
            Guild.tag(sp).putString(ITEM, "");
        }
        boolean reserve = false;
        for (int i = 0; i < inv.items.size(); i++) reserve |= i != at && Loadout.roleOf(inv.items.get(i)) == Loadout.Role.SECUNDARIA.id && Loadout.weapon(inv.items.get(i));
        Loadout.assign(sp, Loadout.Role.PRINCIPAL.id << 8 | menu(at));
        // Quem não tinha reserva fica com a principal de antes nela.
        if (!reserve && first >= 0 && first != at && Loadout.weapon(inv.items.get(first))) Loadout.assign(sp, Loadout.Role.SECUNDARIA.id << 8 | menu(first));
        Loadout.bring(sp, at);
        sp.inventoryMenu.broadcastChanges();
        return null;
    }

    /** Lugar da bolsa no contêiner do jogador. */
    private static int menu(int slot) { return slot < 9 ? 36 + slot : slot; }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 10 != 6 || !sp.isAlive() || Yard.in(sp)) return;
        Inventory inv = sp.getInventory();
        boolean seen = lent(sp.containerMenu.getCarried()) && valid(sp, sp.containerMenu.getCarried());
        if (!seen && lent(sp.containerMenu.getCarried())) sp.containerMenu.setCarried(ItemStack.EMPTY);
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!lent(s)) continue;
            if (seen || !valid(sp, s)) inv.setItem(i, ItemStack.EMPTY);
            else seen = true;
        }
        // Com um recipiente aberto a arma pode estar nele; a conferência espera fechar.
        if (seen || sp.containerMenu != sp.inventoryMenu || com.ohm.combat.Support.active(sp)) return;
        String id = Guild.tag(sp).getString(ITEM);
        int free = id.isEmpty() ? -1 : inv.getFreeSlot();
        if (free < 0) return;
        ItemStack back = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
        if (com.ohm.combat.Arms.of(back) == null) return; // arma que este jogo não conhece mais: o empréstimo fica anotado
        boolean main = true;
        for (ItemStack s : inv.items) main &= Loadout.roleOf(s) != Loadout.Role.PRINCIPAL.id;
        inv.items.set(free, issue(sp, back));
        if (main) Loadout.assign(sp, Loadout.Role.PRINCIPAL.id << 8 | menu(free));
        sp.inventoryMenu.broadcastChanges();
    }

    // ------------------------------------------------------------------ por onde ela poderia sair
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void toss(ItemTossEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer sp) || Yard.in(sp) || !lent(event.getEntity().getItem())) return;
        event.setCanceled(true); // some do chão; a conferência devolve outra à bolsa
        com.ohm.campaign.Journey.say(sp, 1, "", "ohm.caminho.presa");
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void death(LivingDropsEvent event) { event.getDrops().removeIf(e -> lent(e.getItem())); }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void join(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof ItemEntity e && lent(e.getItem())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void close(PlayerContainerEvent.Close event) {
        if (!(event.getEntity() instanceof ServerPlayer) || event.getContainer() == event.getEntity().inventoryMenu) return;
        for (Slot s : event.getContainer().slots) if (!(s.container instanceof Inventory) && lent(s.getItem())) { s.set(ItemStack.EMPTY); s.setChanged(); }
    }
}
