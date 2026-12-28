package com.ohm.yard;

import com.ohm.combat.Arms;
import com.ohm.combat.Support;
import com.ohm.equip.Loadout;
import com.ohm.item.LancaPatrulha;
import com.ohm.registry.OhmItems;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Guarda-roupa da Arena (0.9.6): tudo o que o mod registra como arma ou armadura, pronto para vestir. A lista sai do
 * registro de itens, então peça nova aparece sem mudar nada aqui. Cliente e servidor montam a mesma lista, na mesma ordem.
 *
 * <p>Só o criador usa, e só dentro da sala: a cópia feita na entrada ({@link Yard}) devolve a bolsa e a roupa na saída.</p>
 */
public final class Arsenal {
    /** Um conjunto: as peças do mesmo material, da cabeça aos pés. */
    public record Suit(String id, List<ItemStack> pieces) {
        public MutableComponent title() { return Component.translatableWithFallback("ohm.arsenal.conjunto." + id, pieces.get(0).getHoverName().getString()); }
    }

    /** Pedido: arma pelo número · {@code PIECE} + conjunto × 8 + peça · {@code SUIT} + conjunto · {@code BARE} tira tudo. */
    public static final int PIECE = 1000, SUIT = 5000, BARE = 9000;

    private Arsenal() {}

    /** Pilhas novas, sem uso, uma por arma. A lança vem com a ponta de ferro; pedir de novo troca a ponta. */
    public static List<ItemStack> weapons() {
        List<ItemStack> l = new ArrayList<>();
        for (var e : OhmItems.ITEMS.getEntries()) {
            ItemStack s = new ItemStack(e.get());
            Arms.Profile a = Arms.of(s);
            if (!Loadout.weapon(s) || a != null && !Arms.PLAYABLE.contains(a)) continue; // das duas escalas fica a grande
            if (Arms.LANCE.is(s)) LancaPatrulha.fitTip(s);
            l.add(s);
        }
        return l;
    }

    public static List<Suit> suits() {
        Map<Holder<ArmorMaterial>, List<ItemStack>> by = new LinkedHashMap<>();
        for (var e : OhmItems.ITEMS.getEntries())
            if (e.get() instanceof ArmorItem a) by.computeIfAbsent(a.getMaterial(), k -> new ArrayList<>()).add(new ItemStack(a));
        List<Suit> l = new ArrayList<>();
        by.forEach((m, pieces) -> {
            pieces.sort(java.util.Comparator.comparingInt(s -> -slot(s).getIndex())); // cabeça primeiro
            l.add(new Suit(m.unwrapKey().map(k -> k.location().getPath()).orElse("?"), pieces));
        });
        return l;
    }

    private static EquipmentSlot slot(ItemStack s) { return ((ArmorItem) s.getItem()).getEquipmentSlot(); }

    /** A mesma arma, com qualquer ponta. */
    public static boolean same(ItemStack a, ItemStack b) { return ItemStack.isSameItem(a, b); }

    public static boolean worn(net.minecraft.world.entity.LivingEntity e, ItemStack piece) { return e.getItemBySlot(slot(piece)).is(piece.getItem()); }

    // ------------------------------------------------------------------ servidor
    /** Pedido da aba Arsenal. De fora da sala, entra nela primeiro. */
    public static void take(ServerPlayer sp, int code) {
        if (!Yard.lab(sp)) return;
        if (Lab.locked(sp)) { com.ohm.campaign.Journey.say(sp, 1, "", "ohm.lab.congelada"); return; }
        if (!Yard.in(sp)) {
            String no = Arena.open(sp);
            if (no != null) { com.ohm.campaign.Journey.say(sp, 1, "", no); return; }
        }
        List<ItemStack> arms = weapons();
        List<Suit> suits = suits();
        if (code >= 0 && code < arms.size() && code < PIECE) {
            if (Arms.LANCE.is(arms.get(code)) && Arms.LANCE.is(sp.getMainHandItem()) && !Arms.scripted(sp)) LancaPatrulha.flipTip(sp.getMainHandItem()); // já na mão: troca a ponta
            else hold(sp, arms.get(code));
            Yard.chose(sp);
        }
        else if (code >= PIECE && code < SUIT) {
            int s = (code - PIECE) / 8, p = (code - PIECE) % 8;
            if (s >= suits.size() || p >= suits.get(s).pieces.size()) return;
            ItemStack piece = suits.get(s).pieces.get(p);
            sp.setItemSlot(slot(piece), worn(sp, piece) ? ItemStack.EMPTY : piece); // de novo na mesma peça: tira
        } else if (code >= SUIT && code < BARE) {
            if (code - SUIT >= suits.size()) return;
            for (ItemStack piece : suits.get(code - SUIT).pieces) sp.setItemSlot(slot(piece), piece);
        } else if (code == BARE) {
            for (EquipmentSlot e : EquipmentSlot.values()) if (e.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) sp.setItemSlot(e, ItemStack.EMPTY);
        } else return;
        sp.inventoryMenu.broadcastChanges();
    }

    /** A primeira arma da coleção com este perfil vem à mão. */
    static void give(ServerPlayer sp, Arms.Profile arm) {
        for (ItemStack s : weapons()) if (Arms.of(s) == arm) { hold(sp, s); sp.inventoryMenu.broadcastChanges(); return; }
    }

    /** Arma nova na mão, como principal. A que já estava na bolsa é trocada por uma inteira. */
    private static void hold(ServerPlayer sp, ItemStack arm) {
        Support.cancel(sp); // um apoio em curso está com a arma da reserva na mão
        Inventory inv = sp.getInventory();
        int at = -1;
        for (int i = 0; i < inv.items.size() && at < 0; i++) if (same(inv.items.get(i), arm)) at = i;
        if (at >= 0) arm = inv.items.get(at); // o exemplar que já é da pessoa fica como está, com tudo o que tem nele
        if (at > 8) { // da bolsa para o cinto: troca de lugar com o que está na mão
            inv.items.set(at, inv.items.get(inv.selected));
            at = inv.selected;
        }
        for (int i = 0; i < 9 && at < 0; i++) if (inv.items.get(i).isEmpty()) at = i;
        for (int i = 9; i < inv.items.size() && at < 0; i++) if (inv.items.get(i).isEmpty()) { // barra cheia: o que está na mão desce para a bolsa
            inv.items.set(i, inv.items.get(inv.selected));
            at = inv.selected;
        }
        if (at < 0) { com.ohm.campaign.Journey.say(sp, 1, "", "ohm.arsenal.cheio"); return; } // nada é trocado sem ter para onde ir
        inv.items.set(at, arm);
        Loadout.assign(sp, Loadout.Role.PRINCIPAL.id << 8 | 36 + at);
        inv.selected = at;
        sp.connection.send(new ClientboundSetCarriedItemPacket(at));
        Yard.ownArms(sp);
    }

    /** Bolsa do mundo da Arena: só as armas (0.10.48). As armaduras ficam na aba Equipamento, e a vestida continua no corpo. */
    static void stock(ServerPlayer sp) {
        Inventory inv = sp.getInventory();
        for (int i = 0; i < inv.items.size(); i++) inv.items.set(i, ItemStack.EMPTY);
        inv.offhand.set(0, ItemStack.EMPTY);
        List<ItemStack> all = weapons();
        for (int i = 0; i < all.size() && i < inv.items.size(); i++) inv.items.set(i, all.get(i));
        inv.selected = 0;
        sp.connection.send(new ClientboundSetCarriedItemPacket(0));
        Loadout.assign(sp, Loadout.Role.PRINCIPAL.id << 8 | 36);
        sp.inventoryMenu.broadcastChanges();
    }
}
