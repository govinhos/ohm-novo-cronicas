package com.ohm.equip;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.creature.Bestiary;
import com.ohm.registry.OhmAttachments;
import com.ohm.yard.Yard;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Guarda das peças protegidas (0.9.2, doc 022 §3). Tudo com a etiqueta {@code ohm:protegido} volta ao dono em vez de cair,
 * ficar num baú ou sumir na morte. Sem espaço na bolsa a peça espera aqui (anexo {@code ohm:reliquias}), e entra nela
 * assim que houver lugar. Quem não tem a peça não ganha outra: a guarda só devolve o que recebeu.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Relics {
    private static final String HELD = "guardadas";
    /** Protegidas que já estavam no recipiente quando este jogador o abriu: podem ser de outra pessoa. */
    private static final Map<UUID, Integer> before = new HashMap<>();

    private Relics() {}

    private static ListTag held(ServerPlayer sp) { return sp.getData(OhmAttachments.RELICS).getList(HELD, Tag.TAG_COMPOUND); }

    /** Entrega uma peça de história: bolsa ou, cheia, a guarda. Depois disto ela é do jogador, uma vez só. */
    public static void give(ServerPlayer sp, ItemStack s) { give(sp, s, false); }

    /** @param quiet guarda sem falar: outra peça da mesma entrega já avisou */
    static void give(ServerPlayer sp, ItemStack s, boolean quiet) {
        ItemStack one = s.copy();
        if (!Yard.in(sp) && sp.getInventory().add(one)) { Bestiary.material(sp, s); return; }
        ListTag l = held(sp);
        l.add(one.save(sp.registryAccess()));
        sp.getData(OhmAttachments.RELICS).put(HELD, l);
        if (!quiet) Journey.say(sp, 1, "", "ohm.reliquia.guardada");
    }

    /** A peça original está com o jogador (na bolsa ou na guarda)? */
    public static boolean has(ServerPlayer sp, Item item) {
        if (sp.getInventory().contains(new ItemStack(item))) return true;
        ListTag l = held(sp);
        for (int i = 0; i < l.size(); i++) if (ItemStack.parseOptional(sp.registryAccess(), l.getCompound(i)).is(item)) return true;
        return false;
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 20 != 11 || !sp.isAlive() || Yard.in(sp)) return;
        ListTag l = held(sp);
        if (l.isEmpty() || sp.getInventory().getFreeSlot() < 0) return;
        ItemStack s = ItemStack.parseOptional(sp.registryAccess(), l.getCompound(0));
        if (s.isEmpty()) { // item que este jogo não conhece mais: fica no fim da fila, intacto
            if (l.size() > 1) l.add(l.remove(0));
            return;
        }
        ItemStack seen = s.copy();
        if (!sp.getInventory().add(s)) return;
        l.remove(0);
        Bestiary.material(sp, seen);
    }

    // ------------------------------------------------------------------ por onde ela poderia sair
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void toss(ItemTossEvent event) {
        ItemStack s = event.getEntity().getItem();
        if (!(event.getPlayer() instanceof ServerPlayer sp) || !Kind.kept(s)) return;
        event.setCanceled(true); // cancelar apaga o item do chão: a cópia volta agora
        give(sp, s.copy());
        sp.containerMenu.sendAllDataToRemote(); // o cliente já tinha tirado a peça da tela
        Journey.say(sp, 1, "", "ohm.reliquia.presa");
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void death(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        event.getDrops().removeIf(e -> {
            if (!Kind.kept(e.getItem())) return false;
            ListTag l = held(sp);
            l.add(e.getItem().save(sp.registryAccess()));
            sp.getData(OhmAttachments.RELICS).put(HELD, l); // o anexo passa para o corpo novo
            return true;
        });
    }

    @SubscribeEvent
    public static void open(PlayerContainerEvent.Open event) {
        if (event.getEntity() instanceof ServerPlayer sp) before.put(sp.getUUID(), stored(event.getContainer()));
    }

    @SubscribeEvent
    public static void close(PlayerContainerEvent.Close event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || event.getContainer() == sp.inventoryMenu) return;
        Integer had = before.remove(sp.getUUID());
        int extra = had == null ? 0 : stored(event.getContainer()) - had;
        if (extra <= 0) return;
        for (Slot slot : event.getContainer().slots) {
            if (extra <= 0) break;
            if (slot.container instanceof Inventory || !Kind.kept(slot.getItem())) continue;
            ItemStack back = slot.remove(Math.min(extra, slot.getItem().getCount()));
            slot.setChanged();
            extra -= back.getCount();
            give(sp, back);
        }
        Journey.say(sp, 1, "", "ohm.reliquia.presa");
    }

    private static int stored(AbstractContainerMenu m) {
        int n = 0;
        for (Slot s : m.slots) if (!(s.container instanceof Inventory) && Kind.kept(s.getItem())) n += s.getItem().getCount();
        return n;
    }

    /** Peça que mesmo assim esteja no chão (save antigo, comando): não queima, não explode e não expira. */
    @SubscribeEvent
    public static void join(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof ItemEntity e) || !Kind.kept(e.getItem())) return;
        e.setUnlimitedLifetime();
        e.setInvulnerable(true);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { before.remove(event.getEntity().getUUID()); }
}
