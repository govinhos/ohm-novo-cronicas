package com.ohm.registry;

import com.ohm.OhmMod;
import com.ohm.campaign.RpgLoot;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Map;

/**
 * Armaduras do OHM. O Couro da Estrada (0.9.5) é entregue por Garrick; os outros cinco conjuntos da orientação 023
 * (0.9.7) só saem pela Arena e pelo comando do criador. O corpo de cada um vem de {@code arte/blockbench/<id>.bbmodel}.
 *
 * <p>Os números da 023 são experimentais e ficam fora daqui: enquanto a aparência é avaliada, todos os conjuntos
 * protegem o mesmo que o Couro. Mude {@link #GUARDA} e {@link #material} quando houver decisão.</p>
 */
public final class OhmArmor {
    /** @param id nome do material, do projeto do Blockbench e do texto {@code ohm.arsenal.conjunto.<id>}; peças da cabeça aos pés */
    public record Suit(String id, List<DeferredItem<ArmorItem>> pieces) {}

    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, OhmMod.MOD_ID);
    private static final Map<ArmorItem.Type, Integer> GUARDA = Map.of(ArmorItem.Type.HELMET, 1, ArmorItem.Type.CHESTPLATE, 3, ArmorItem.Type.LEGGINGS, 2, ArmorItem.Type.BOOTS, 1, ArmorItem.Type.BODY, 3);

    /** Os ids do Couro estão em mundos salvos: não mudam. */
    public static final Suit COURO = suit("couro_estrada", SoundEvents.ARMOR_EQUIP_LEATHER, "capuz_estrada", "gibao_estrada", "calca_estrada", "botas_estrada");
    /** Só acrescente no fim. */
    public static final List<Suit> SUITS = List.of(COURO, suit("cais", SoundEvents.ARMOR_EQUIP_LEATHER), suit("guarda", SoundEvents.ARMOR_EQUIP_IRON),
            suit("haldrik", SoundEvents.ARMOR_EQUIP_NETHERITE), suit("arquivo", SoundEvents.ARMOR_EQUIP_LEATHER), suit("vigilia", SoundEvents.ARMOR_EQUIP_CHAIN),
            // 0.9.9: estudos aprovados pelo criador em 23/12/2026
            suit("cacador_sulco", SoundEvents.ARMOR_EQUIP_LEATHER), suit("sineiro_bellmoor", SoundEvents.ARMOR_EQUIP_GOLD),
            suit("mergulhador_farol", SoundEvents.ARMOR_EQUIP_IRON), suit("errante_constelacao", SoundEvents.ARMOR_EQUIP_ELYTRA));

    private OhmArmor() {}

    private static Suit suit(String id, Holder<SoundEvent> sound) { return suit(id, sound, "cabeca_" + id, "peito_" + id, "pernas_" + id, "botas_" + id); }

    private static Suit suit(String id, Holder<SoundEvent> sound, String head, String chest, String legs, String feet) {
        DeferredHolder<ArmorMaterial, ArmorMaterial> m = material(id, sound);
        return new Suit(id, List.of(piece(m, head, ArmorItem.Type.HELMET), piece(m, chest, ArmorItem.Type.CHESTPLATE), piece(m, legs, ArmorItem.Type.LEGGINGS), piece(m, feet, ArmorItem.Type.BOOTS)));
    }

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> material(String id, Holder<SoundEvent> sound) {
        return MATERIALS.register(id, () -> new ArmorMaterial(GUARDA, 12, sound, () -> Ingredient.EMPTY, List.of(new ArmorMaterial.Layer(OhmMod.id(id))), 0, 0));
    }

    private static DeferredItem<ArmorItem> piece(Holder<ArmorMaterial> material, String id, ArmorItem.Type type) {
        return OhmItems.ITEMS.register(id, () -> new ArmorItem(material, type, new Item.Properties().durability(type.getDurability(15)).rarity(Rarity.UNCOMMON)));
    }

    /** Entrega o conjunto; o que não couber na bolsa cai aos pés, só para ele. */
    public static void give(ServerPlayer sp, Suit suit) { for (var p : suit.pieces()) RpgLoot.give(sp, new ItemStack(p.get())); }

    /** Chamado antes de {@link OhmItems#init}: as peças entram no mesmo registro de itens. */
    public static void init(IEventBus bus) { MATERIALS.register(bus); }
}
