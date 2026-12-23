package com.ohm.registry;

import com.ohm.OhmMod;
import com.ohm.campaign.RpgLoot;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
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
 * Armaduras do OHM (0.9.5). A primeira é o Couro da Estrada: proteção baixa e rolamento sem ajuste (laboratório da
 * orientação 022). O corpo vem de {@code arte/blockbench/couro_estrada.bbmodel}, uma malha por peça.
 */
public final class OhmArmor {
    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, OhmMod.MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> COURO = MATERIALS.register("couro_estrada", () -> new ArmorMaterial(
            Map.of(ArmorItem.Type.HELMET, 1, ArmorItem.Type.CHESTPLATE, 3, ArmorItem.Type.LEGGINGS, 2, ArmorItem.Type.BOOTS, 1, ArmorItem.Type.BODY, 3),
            12, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.EMPTY, List.of(new ArmorMaterial.Layer(OhmMod.id("couro_estrada"))), 0, 0));

    public static final DeferredItem<ArmorItem> CAPUZ = piece("capuz_estrada", ArmorItem.Type.HELMET), GIBAO = piece("gibao_estrada", ArmorItem.Type.CHESTPLATE),
            CALCA = piece("calca_estrada", ArmorItem.Type.LEGGINGS), BOTAS = piece("botas_estrada", ArmorItem.Type.BOOTS);

    private OhmArmor() {}

    private static DeferredItem<ArmorItem> piece(String id, ArmorItem.Type type) {
        return OhmItems.ITEMS.register(id, () -> new ArmorItem(COURO, type, new Item.Properties().durability(type.getDurability(15)).rarity(Rarity.UNCOMMON)));
    }

    public static List<DeferredItem<ArmorItem>> couro() { return List.of(CAPUZ, GIBAO, CALCA, BOTAS); }

    /** Entrega o conjunto; o que não couber na bolsa cai aos pés, só para ele. */
    public static void give(ServerPlayer sp) { for (var p : couro()) RpgLoot.give(sp, new ItemStack(p.get())); }

    /** Chamado antes de {@link OhmItems#init}: as peças entram no mesmo registro de itens. */
    public static void init(IEventBus bus) { MATERIALS.register(bus); }
}
