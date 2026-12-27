package com.ohm.equip;

import com.ohm.creature.Creatures;
import com.ohm.net.Payloads;
import com.ohm.registry.OhmArmor;
import com.ohm.registry.OhmItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * O que cada chefe deixa ao cair (0.10.38, orientação 057): uma arma ou uma peça de armadura dele, uma vez por personagem. Chefe novo é uma linha em
 * {@link #OF}, com o id da espécie. A peça sobe do corpo na queda ({@code client/render/TrophyView}) e é do jogador de verdade: vencida na
 * Arena, espera na guarda ({@link Relics}) e entra na bolsa quando ele volta à campanha.
 */
public final class Trophies {
    private static final Map<String, Supplier<? extends Item>> OF = new HashMap<>();
    static {
        OF.put(Creatures.BELL, OhmItems.DECIMA_COLOSSAL);
        OF.put(Creatures.WHEEL, OhmItems.COSTELA_COLOSSAL);
        OF.put(Creatures.COPPER_CHIEF, OhmItems.LUA_COLOSSAL);
        OF.put(Creatures.IVEN, OhmItems.SABRE_VEU);
        OF.put(Creatures.DEVOURER_YARD, OhmArmor.SUITS.stream().filter(s -> s.id().equals("casca_ecos")).findFirst().orElseThrow().pieces().get(1)); // o peito; as outras vêm juntas
        OF.put(Creatures.EZRAN, OhmArmor.SUITS.stream().filter(s -> s.id().equals("manto_ezran")).findFirst().orElseThrow().pieces().get(1)); // o conjunto inteiro vem junto
    }

    private Trophies() {}

    /** A peça desta espécie, ou null. */
    public static Item of(String species) {
        Supplier<? extends Item> s = OF.get(species);
        return s == null ? null : s.get();
    }

    /** O corpo acabou de encontrar o chão: a peça aparece sobre ele para quem lutou. */
    public static void rise(ServerPlayer sp, String species, LivingEntity foe) {
        Item item = of(species);
        if (item == null || Spoils.received(sp, item)) return; // 0.10.41: quem já tem a peça não a vê subir de novo
        CompoundTag t = new CompoundTag();
        t.putString("item", Spoils.id(item));
        t.putDouble("x", foe.getX());
        t.putDouble("y", foe.getY());
        t.putDouble("z", foe.getZ());
        PacketDistributor.sendToPlayer(sp, new Payloads.State("trofeu", t));
    }

    /** Luta inteira vencida. Falso se não há peça ou se ela já foi entregue a este personagem. */
    public static boolean won(ServerPlayer sp, String species) {
        Item item = of(species);
        if (item == null || !Spoils.trophy(sp, item)) return false;
        OhmArmor.Suit suit = Suits.of(new ItemStack(item)); // armadura vem inteira, com um aviso só
        if (suit != null) for (var p : suit.pieces()) if (p.get() != item) Relics.give(sp, new ItemStack(p.get()), true);
        return true;
    }
}
