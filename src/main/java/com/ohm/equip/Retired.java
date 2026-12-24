package com.ohm.equip;

import com.ohm.OhmMod;
import com.ohm.campaign.Guild;
import com.ohm.combat.Arms;
import com.ohm.yard.Yard;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Armas que saíram de circulação (0.10.7, doc 029 §2, {@link Arms#RETIRED}): cada exemplar vira a versão grande no próprio lugar,
 * uma vez só, porque depois da troca ele já não é da lista. Nome, papel, encaixe, vínculo e encantamentos vão juntos (são componentes
 * do item) e o desgaste continua na mesma proporção. Nada é criado: a pilha é trocada, não somada.
 *
 * <p>Desde a 0.10.9 vale também para o martelo e a foice de treino: onde existe a grande, a menor não fica em lugar nenhum. Elas viram
 * a versão grande de treino, também comum.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Retired {
    private Retired() {}

    /** A pilha que deve ficar no lugar desta, ou null se ela continua valendo. */
    private static ItemStack turn(ServerPlayer sp, ItemStack s) {
        Arms.Profile a = Arms.of(s);
        if (a == null || !Arms.RETIRED.containsKey(a)) return null;
        boolean lent = Kit.lent(s);
        // A espada emprestada continua sendo uma espada, para não mudar a família de quem está aprendendo com ela.
        Arms.Profile b = lent && a == Arms.PRACTICE ? Arms.SWORD : Arms.RETIRED.get(a);
        return cast(s, b);
    }

    private static ItemStack cast(ItemStack s, Arms.Profile b) {
        int was = s.getDamageValue(), max = s.getMaxDamage();
        ItemStack out = s.transmuteCopy(b.item().get(), s.getCount());
        if (max > 0 && was > 0) out.setDamageValue(Math.min(out.getMaxDamage() - 1, Math.round(was * (float) out.getMaxDamage() / max)));
        return out;
    }

    private static boolean sweep(ServerPlayer sp, Container c) {
        boolean any = false;
        for (int i = 0; i < c.getContainerSize(); i++) {
            ItemStack out = turn(sp, c.getItem(i));
            if (out == null) continue;
            c.setItem(i, out);
            any = true;
        }
        if (any) c.setChanged();
        return any;
    }

    /** Antes da conferência do empréstimo ({@link Kit#tick}, em outro tick), para ela já achar a arma certa. */
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 10 != 2 || !sp.isAlive() || Yard.in(sp) || Arms.scripted(sp)) return;
        String lent = Guild.tag(sp).getString("kit_arma");
        if (!lent.isEmpty()) for (Arms.Profile a : Arms.RETIRED.keySet()) if (lent.equals(id(a))) {
            Guild.tag(sp).putString("kit_arma", id(a == Arms.PRACTICE ? Arms.SWORD : Arms.RETIRED.get(a)));
            break;
        }
        if (sweep(sp, sp.getInventory())) sp.inventoryMenu.broadcastChanges();
    }

    private static String id(Arms.Profile a) { return BuiltInRegistries.ITEM.getKey(a.item().get()).toString(); }

    /** Baús e outros recipientes: quando alguém os abre. */
    @SubscribeEvent
    public static void open(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || event.getContainer() == sp.inventoryMenu || Yard.in(sp)) return;
        for (Slot s : event.getContainer().slots) {
            if (s.container instanceof Inventory || !s.mayPickup(sp)) continue;
            ItemStack out = turn(sp, s.getItem());
            if (out != null) s.set(out);
        }
    }
}
