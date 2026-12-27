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
 * <p>0.10.0 (024): cada conjunto protege conforme o porte ({@link #guard}); a carga e a vantagem de duas peças ficam em
 * {@code equip/Suits}. O Couro continua a referência e não mudou.</p>
 */
public final class OhmArmor {
    /** @param id nome do material, do projeto do Blockbench e do texto {@code ohm.arsenal.conjunto.<id>}; peças da cabeça aos pés */
    public record Suit(String id, List<DeferredItem<ArmorItem>> pieces) {}

    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, OhmMod.MOD_ID);
    /** Proteção de cada peça, da cabeça aos pés, pelo porte do conjunto. Conjunto sem linha própria protege como o Couro. */
    private static Map<ArmorItem.Type, Integer> guard(String id) {
        return switch (id) {
            case "cais", "arquivo", "cacador_sulco", "manto_ezran" -> guard(1, 2, 2, 1);
            case "sineiro_bellmoor" -> guard(1, 4, 2, 1);
            case "mergulhador_farol", "casca_ecos" -> guard(1, 3, 3, 1);
            case "guarda" -> guard(2, 4, 2, 1);
            case "haldrik" -> guard(2, 4, 3, 1);
            default -> guard(1, 3, 2, 1);
        };
    }
    private static Map<ArmorItem.Type, Integer> guard(int head, int chest, int legs, int feet) {
        return Map.of(ArmorItem.Type.HELMET, head, ArmorItem.Type.CHESTPLATE, chest, ArmorItem.Type.LEGGINGS, legs, ArmorItem.Type.BOOTS, feet, ArmorItem.Type.BODY, chest);
    }

    /** Os ids do Couro estão em mundos salvos: não mudam. */
    public static final Suit COURO = suit("couro_estrada", SoundEvents.ARMOR_EQUIP_LEATHER, "capuz_estrada", "gibao_estrada", "calca_estrada", "botas_estrada");
    /** Só acrescente no fim. */
    public static final List<Suit> SUITS = List.of(COURO, suit("cais", SoundEvents.ARMOR_EQUIP_LEATHER), suit("guarda", SoundEvents.ARMOR_EQUIP_IRON),
            suit("haldrik", SoundEvents.ARMOR_EQUIP_NETHERITE), suit("arquivo", SoundEvents.ARMOR_EQUIP_LEATHER), suit("vigilia", SoundEvents.ARMOR_EQUIP_CHAIN),
            // 0.9.9: estudos aprovados pelo criador em 23/12/2026
            suit("cacador_sulco", SoundEvents.ARMOR_EQUIP_LEATHER), suit("sineiro_bellmoor", SoundEvents.ARMOR_EQUIP_GOLD),
            suit("mergulhador_farol", SoundEvents.ARMOR_EQUIP_IRON), suit("errante_constelacao", SoundEvents.ARMOR_EQUIP_ELYTRA),
            // 0.10.39: o que Ezran deixa (equip/Trophies)
            suit("manto_ezran", SoundEvents.ARMOR_EQUIP_LEATHER),
            suit("casca_ecos", SoundEvents.ARMOR_EQUIP_TURTLE)); // 0.10.38: o Devorador de Ecos deixa (equip/Trophies)

    private OhmArmor() {}

    private static Suit suit(String id, Holder<SoundEvent> sound) { return suit(id, sound, "cabeca_" + id, "peito_" + id, "pernas_" + id, "botas_" + id); }

    private static Suit suit(String id, Holder<SoundEvent> sound, String head, String chest, String legs, String feet) {
        DeferredHolder<ArmorMaterial, ArmorMaterial> m = material(id, sound);
        return new Suit(id, List.of(piece(m, head, ArmorItem.Type.HELMET), piece(m, chest, ArmorItem.Type.CHESTPLATE), piece(m, legs, ArmorItem.Type.LEGGINGS), piece(m, feet, ArmorItem.Type.BOOTS)));
    }

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> material(String id, Holder<SoundEvent> sound) {
        return MATERIALS.register(id, () -> new ArmorMaterial(guard(id), 12, sound, () -> Ingredient.EMPTY, List.of(new ArmorMaterial.Layer(OhmMod.id(id))), 0, 0));
    }

    private static DeferredItem<ArmorItem> piece(Holder<ArmorMaterial> material, String id, ArmorItem.Type type) {
        return OhmItems.ITEMS.register(id, () -> new ArmorItem(material, type, new Item.Properties().durability(type.getDurability(15)).rarity(Rarity.UNCOMMON)));
    }

    /** Entrega o conjunto; o que não couber na bolsa cai aos pés, só para ele. */
    public static void give(ServerPlayer sp, Suit suit) { for (var p : suit.pieces()) RpgLoot.give(sp, new ItemStack(p.get())); }

    /** Chamado antes de {@link OhmItems#init}: as peças entram no mesmo registro de itens. */
    public static void init(IEventBus bus) { MATERIALS.register(bus); }
}
