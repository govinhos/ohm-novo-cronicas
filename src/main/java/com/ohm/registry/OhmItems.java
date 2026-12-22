package com.ohm.registry;

import com.ohm.OhmMod;
import com.ohm.item.EspadaViagem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class OhmItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(OhmMod.MOD_ID);

    /** Primeira arma: espada leve de viagem com inscrição rúnica (Corte de Ressonância). */
    public static final DeferredItem<EspadaViagem> ESPADA_VIAGEM = ITEMS.register("espada_viagem",
            () -> new EspadaViagem(weapon(com.ohm.combat.Arms.SWORD)));

    /** 0.8.0: segunda arma da campanha (emprestada na fogueira) e a ponta achada no Mirante. */
    public static final DeferredItem<com.ohm.item.LancaPatrulha> LANCA_PATRULHA = ITEMS.register("lanca_patrulha",
            () -> new com.ohm.item.LancaPatrulha(weapon(com.ohm.combat.Arms.LANCE)));
    /** 0.9.0: espada de treino do Garrick (sem inscrição). */
    public static final DeferredItem<com.ohm.item.EspadaTreino> ESPADA_TREINO = ITEMS.register("espada_treino",
            () -> new com.ohm.item.EspadaTreino(weapon(com.ohm.combat.Arms.PRACTICE)));
    public static final DeferredItem<Item> PONTA_PATRULHA = ITEMS.registerSimpleItem("ponta_patrulha", new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));

    // Materiais do Rastejante de Sílex (D-039).
    public static final DeferredItem<Item> FLINT_PLATE = ITEMS.registerSimpleItem("flint_plate");
    public static final DeferredItem<Item> SENSORY_CRYSTAL = ITEMS.registerSimpleItem("sensory_crystal");
    public static final DeferredItem<Item> VIBRATIONAL_MEMBRANE = ITEMS.registerSimpleItem("vibrational_membrane");
    /** Recompensa do Devorador de Ecos: o órgão que ecoava, ainda morno. */
    public static final DeferredItem<Item> NUCLEO_ECO = ITEMS.registerSimpleItem("nucleo_eco",
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant());
    public static final DeferredItem<Item> PAO_DE_VIAGEM = ITEMS.registerSimpleItem("pao_de_viagem",
            new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).alwaysEdible()
                    .effect(() -> new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.HEAL, 1, 0), 1.0f).build()));

    static {
        for (var b : OhmBlocks.BLOCKS.getEntries()) {
            ITEMS.registerSimpleBlockItem(b);
        }
    }

    /** Raridade e atributos vêm do perfil; o item não repete os números. */
    private static Item.Properties weapon(com.ohm.combat.Arms.Profile p) {
        return new Item.Properties().stacksTo(1).durability(420).rarity(p.rarity()).attributes(p.stats().modifiers());
    }

    private OhmItems() {}

    public static void init(IEventBus bus) {
        ITEMS.register(bus);
    }
}
