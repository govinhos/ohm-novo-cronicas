package com.ohm.equip;

import com.ohm.OhmMod;
import com.ohm.creature.Bestiary;
import com.ohm.creature.Creatures;
import com.ohm.creature.Studied;
import com.ohm.net.Payloads;
import com.ohm.registry.OhmAttachments;
import com.ohm.registry.OhmItems;
import com.ohm.yard.Yard;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Materiais das criaturas (0.10.0, orientação 024 §oficina). Quem participou recebe a própria parte, uma vez por encontro, direto
 * na bolsa; com ela cheia, a parte vai para o depósito pessoal (anexo {@code ohm:oficina}), que se retira na oficina. Nada cai no
 * chão e aliado não rende nada. Criatura do Pátio e da Arena nunca passa daqui: {@link Yard#owns}.
 *
 * <p>Participar é ter ferido a criatura ou ter defendido um golpe dela. Um fim sem morte (porteira, contrato) chama
 * {@link #resolve} ou entrega com {@link #give}.</p>
 *
 * <pre>deposito: {item: quantidade} · recebeu: {item: true} (primeira vez mostrada; vale também para as peças únicas)</pre>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Spoils {
    private static final String FOUGHT = "ohm_lutou", PAID = "ohm_pago", STORE = "deposito", SEEN = "recebeu";
    /** A postura dela já quebrou uma vez neste encontro (a lasca do bico só sai assim). */
    public static final String BROKE = "ohm_quebrou";
    private static final double NEAR = 64 * 64;

    private Spoils() {}

    static CompoundTag tag(ServerPlayer sp) { return sp.getData(OhmAttachments.WORKSHOP); }
    private static CompoundTag in(ServerPlayer sp, String key) {
        CompoundTag t = tag(sp);
        if (!t.contains(key)) t.put(key, new CompoundTag());
        return t.getCompound(key);
    }
    static String id(Item i) { return BuiltInRegistries.ITEM.getKey(i).toString(); }

    // ------------------------------------------------------------------ participação
    public static void fought(LivingEntity foe, ServerPlayer sp) {
        if (!(foe instanceof Studied) || Yard.owns(foe) || Yard.in(sp)) return;
        CompoundTag by = foe.getPersistentData().getCompound(FOUGHT);
        if (by.contains(sp.getStringUUID())) return;
        by.putBoolean(sp.getStringUUID(), true);
        foe.getPersistentData().put(FOUGHT, by);
    }

    @SubscribeEvent
    public static void damage(LivingDamageEvent.Post event) {
        if (event.getNewDamage() > 0 && event.getSource().getEntity() instanceof ServerPlayer sp) fought(event.getEntity(), sp);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) { resolve(event.getEntity()); }

    /** O encontro terminou: cada participante por perto recebe a parte dele. Chamar de novo na mesma criatura não paga outra vez. */
    public static void resolve(LivingEntity foe) {
        if (!(foe.level() instanceof ServerLevel lvl) || !(foe instanceof Studied s) || Yard.owns(foe) || foe.getPersistentData().getBoolean(PAID)) return;
        CompoundTag by = foe.getPersistentData().getCompound(FOUGHT);
        foe.getPersistentData().putBoolean(PAID, true);
        for (ServerPlayer sp : lvl.players()) if (by.contains(sp.getStringUUID()) && sp.distanceToSqr(foe) < NEAR) { share(sp, s.species().page(), foe); Trophies.won(sp, s.species().id()); }
    }

    /** A parte de uma pessoa. O Devorador da campanha não está aqui: o Núcleo é da história e sai pela missão. */
    private static void share(ServerPlayer sp, String page, LivingEntity foe) {
        switch (page) {
            case Creatures.SILEX -> {
                give(sp, OhmItems.FLINT_PLATE.get(), 1);
                if (foe.getRandom().nextFloat() < 0.25f) give(sp, OhmItems.VIBRATIONAL_MEMBRANE.get(), 1); // até existirem as mudas da Primeira saída
                if (foe.getRandom().nextFloat() < 0.35f) give(sp, OhmItems.SENSORY_CRYSTAL.get(), 1);
            }
            case Creatures.BOAR -> give(sp, OhmItems.PRESA_JAVALI.get(), 1);
            case Creatures.HERON -> { if (foe.getPersistentData().getBoolean(BROKE)) give(sp, OhmItems.LASCA_BICO.get(), 1); }
            case Creatures.COPPER -> give(sp, OhmItems.PLACA_COBRE.get(), 1);
            case Creatures.WHEEL -> once(sp, OhmItems.EIXO_ACUDE.get());
            case Creatures.BELL -> once(sp, OhmItems.BRONZE_AFINADO.get());
            default -> { }
        }
    }

    /** Contrato do Devorador que volta: 2 fragmentos na primeira vez, 1 nas outras. */
    public static void fragments(ServerPlayer sp) { give(sp, OhmItems.FRAGMENTO_ECO.get(), received(sp, OhmItems.FRAGMENTO_ECO.get()) ? 1 : 2); }

    // ------------------------------------------------------------------ entrega
    public static boolean received(ServerPlayer sp, Item item) { return in(sp, SEEN).getBoolean(id(item)); }

    /** Peça única: uma por personagem, para sempre. Falso se ele já a teve. */
    public static boolean once(ServerPlayer sp, Item item) {
        if (Yard.in(sp) || received(sp, item)) return false;
        in(sp, SEEN).putBoolean(id(item), true);
        Relics.give(sp, new ItemStack(item));
        tell(sp, item, 1, true, false);
        return true;
    }

    /** Peça de chefe: como a única, mas vale também na Arena, onde espera na guarda até a pessoa voltar. */
    static boolean trophy(ServerPlayer sp, Item item) {
        if (received(sp, item)) return false;
        in(sp, SEEN).putBoolean(id(item), true);
        Relics.give(sp, new ItemStack(item));
        tell(sp, item, 1, true, false);
        return true;
    }

    public static void give(ServerPlayer sp, Item item, int n) {
        if (Yard.in(sp) || n <= 0) return;
        boolean first = !received(sp, item);
        in(sp, SEEN).putBoolean(id(item), true);
        int left = bag(sp, item, n);
        if (left > 0) store(sp, item, left);
        Bestiary.material(sp, new ItemStack(item));
        tell(sp, item, n, first, left > 0);
    }

    /** Aviso no canto: desenho, quantidade e, na primeira vez, o que dá para fazer ({@code ohm.achado.<item>}). */
    private static void tell(ServerPlayer sp, Item item, int n, boolean first, boolean stored) {
        CompoundTag t = new CompoundTag();
        t.putString("item", id(item));
        t.putInt("n", n);
        t.putBoolean("novo", first);
        t.putBoolean("guardado", stored);
        PacketDistributor.sendToPlayer(sp, new Payloads.State("achado", t));
    }

    /** Põe na bolsa e devolve o que não coube. */
    private static int bag(ServerPlayer sp, Item item, int n) {
        int max = new ItemStack(item).getMaxStackSize();
        while (n > 0) {
            ItemStack s = new ItemStack(item, Math.min(n, max));
            int asked = s.getCount();
            sp.getInventory().add(s);
            int put = asked - s.getCount();
            n -= put;
            if (put < asked) break;
        }
        return n;
    }

    // ------------------------------------------------------------------ depósito
    private static void store(ServerPlayer sp, Item item, int n) {
        CompoundTag d = in(sp, STORE);
        d.putInt(id(item), d.getInt(id(item)) + n);
    }

    static CompoundTag stock(ServerPlayer sp) { return tag(sp).getCompound(STORE).copy(); }
    static int stored(ServerPlayer sp, Item item) { return tag(sp).getCompound(STORE).getInt(id(item)); }

    /** Quanto o jogador tem, somando bolsa e depósito. */
    public static int count(ServerPlayer sp, Item item) { return sp.getInventory().countItem(item) + stored(sp, item); }

    /** Tira da bolsa e, no que faltar, do depósito. Confira {@link #count} antes. */
    static void take(ServerPlayer sp, Item item, int n) {
        for (ItemStack s : sp.getInventory().items) {
            if (n <= 0) return;
            if (!s.is(item)) continue;
            int k = Math.min(n, s.getCount());
            s.shrink(k);
            n -= k;
        }
        if (n > 0) store(sp, item, -Math.min(n, stored(sp, item)));
    }

    /** Leva para a bolsa tudo o que couber. */
    static void withdraw(ServerPlayer sp) {
        CompoundTag d = in(sp, STORE);
        for (String k : java.util.List.copyOf(d.getAllKeys())) {
            Item item = BuiltInRegistries.ITEM.getOptional(net.minecraft.resources.ResourceLocation.parse(k)).orElse(null);
            if (item == null) continue; // material que este jogo não conhece mais fica guardado, intacto
            int left = d.getInt(k) <= 0 ? 0 : bag(sp, item, d.getInt(k));
            if (left == 0) d.remove(k); else d.putInt(k, left);
        }
    }
}
