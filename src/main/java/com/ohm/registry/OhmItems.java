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
    /** 0.9.9: armas aprovadas no Blockbench. O comportamento de cada uma está no perfil, não na classe. */
    public static final DeferredItem<Item> DENTES_VAU = arm("dentes_vau", () -> com.ohm.combat.Arms.DENTES);
    public static final DeferredItem<Item> DECIMA_BATIDA = arm("decima_batida", () -> com.ohm.combat.Arms.BATIDA);
    public static final DeferredItem<Item> FAROL_SUBMERSO = arm("farol_submerso", () -> com.ohm.combat.Arms.FAROL);
    public static final DeferredItem<Item> HORIZONTE_PARTIDO = arm("horizonte_partido", () -> com.ohm.combat.Arms.HORIZONTE);
    public static final DeferredItem<Item> FIO_VIGILIA = arm("fio_vigilia", () -> com.ohm.combat.Arms.VIGILIA);
    /** 0.10.38: a arma que Iven deixa ({@code equip/Trophies}). */
    public static final DeferredItem<Item> SABRE_VEU = arm("sabre_veu", () -> com.ohm.combat.Arms.SABRE);
    public static final DeferredItem<Item> COSTELA_ACUDE = arm("costela_acude", () -> com.ohm.combat.Arms.COSTELA);
    public static final DeferredItem<Item> LUA_COBRE = arm("lua_cobre", () -> com.ohm.combat.Arms.LUA);
    public static final DeferredItem<Item> PUNHOS_FUNDIDOR = arm("punhos_fundidor", () -> com.ohm.combat.Arms.PUNHOS);
    /** Doc 024: catalisadores das três classes mágicas. Modelos provisórios até o criador aprovar os do Blockbench. */
    public static final DeferredItem<Item> CAJADO_VIDRO = arm("cajado_vidro", () -> com.ohm.combat.Arms.CAJADO);
    public static final DeferredItem<Item> GRIMORIO_MARGENS = arm("grimorio_margens", () -> com.ohm.combat.Arms.GRIMORIO);
    public static final DeferredItem<Item> FOCO_LANTERNA = arm("foco_lanterna", () -> com.ohm.combat.Arms.SINO);
    /** Peça da mão esquerda das armas em par: {@code equip/Pair} a põe e a tira; nunca é do jogador. */
    public static final DeferredItem<Item> DENTES_VAU_COPIA = copy("dentes_vau_copia"), PUNHOS_FUNDIDOR_COPIA = copy("punhos_fundidor_copia");
    /** Armas de treino da Guilda (024): a forma das aprovadas em madeira e ferro, para a primeira escolha em Havenfall. */
    public static final DeferredItem<Item> ADAGAS_TREINO = arm("adagas_treino", () -> com.ohm.combat.Arms.ADAGAS);
    public static final DeferredItem<Item> MARTELO_PRATICA = arm("martelo_pratica", () -> com.ohm.combat.Arms.MARTELO);
    public static final DeferredItem<Item> MONTANTE_TREINO = arm("montante_treino", () -> com.ohm.combat.Arms.MONTANTE);
    public static final DeferredItem<Item> LAMINA_TREINO = arm("lamina_treino", () -> com.ohm.combat.Arms.LAMINA);
    public static final DeferredItem<Item> FOICE_TREINO = arm("foice_treino", () -> com.ohm.combat.Arms.FOICE);
    public static final DeferredItem<Item> MANOPLAS_TREINO = arm("manoplas_treino", () -> com.ohm.combat.Arms.MANOPLAS);
    public static final DeferredItem<Item> ADAGAS_TREINO_COPIA = copy("adagas_treino_copia"), MANOPLAS_TREINO_COPIA = copy("manoplas_treino_copia");
    public static final DeferredItem<Item> PONTA_PATRULHA = ITEMS.registerSimpleItem("ponta_patrulha", new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));

    // Materiais do Rastejante de Sílex (D-039).
    public static final DeferredItem<Item> FLINT_PLATE = ITEMS.registerSimpleItem("flint_plate");
    public static final DeferredItem<Item> SENSORY_CRYSTAL = ITEMS.registerSimpleItem("sensory_crystal");
    public static final DeferredItem<Item> VIBRATIONAL_MEMBRANE = ITEMS.registerSimpleItem("vibrational_membrane");
    /** Recompensa do Devorador de Ecos: o órgão que ecoava, ainda morno. */
    public static final DeferredItem<Item> NUCLEO_ECO = ITEMS.registerSimpleItem("nucleo_eco",
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant());
    /** 0.10.0 (024, 03-Oficina): um material por criatura, sempre com um uso. Quem entrega é {@code equip/Spoils}. */
    public static final DeferredItem<Item> PRESA_JAVALI = ITEMS.registerSimpleItem("presa_javali"), PENA_GARCA = ITEMS.registerSimpleItem("pena_garca"),
            LASCA_BICO = ITEMS.registerSimpleItem("lasca_bico"), PLACA_COBRE = ITEMS.registerSimpleItem("placa_cobre"),
            /** Do Devorador que volta. Não é um pedaço do Núcleo e não o refaz. */
            FRAGMENTO_ECO = ITEMS.registerSimpleItem("fragmento_eco");
    /** Únicos por personagem: protegidos, e devolvidos inteiros quando o encaixe é desfeito. */
    public static final DeferredItem<Item> EIXO_ACUDE = unique("eixo_acude"), BRONZE_AFINADO = unique("bronze_afinado");
    /** Peças que a oficina monta e que ficam na bolsa (as que entram na arma ou no traje são encaixes: {@code equip/Fittings}). */
    public static final DeferredItem<Item> SOLA_ABAFADA = ITEMS.registerSimpleItem("sola_abafada", new Item.Properties().stacksTo(1).durability(600)),
            GANCHO_RAIZES = ITEMS.registerSimpleItem("gancho_raizes", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> ISCA_SONORA = ITEMS.register("isca_sonora", () -> new com.ohm.item.IscaSonora(new Item.Properties().stacksTo(8)));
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

    /** 0.10.4 (orientação 026): arco e versões colossais. */
    public static final DeferredItem<Item> ARCO_MATA = arm("arco_mata", () -> com.ohm.combat.Arms.ARCO);
    public static final DeferredItem<Item> DECIMA_COLOSSAL = arm("decima_batida_colossal", () -> com.ohm.combat.Arms.BATIDA_COLOSSAL);
    public static final DeferredItem<Item> COSTELA_COLOSSAL = arm("costela_acude_colossal", () -> com.ohm.combat.Arms.COSTELA_COLOSSAL);
    public static final DeferredItem<Item> LUA_COLOSSAL = arm("lua_cobre_colossal", () -> com.ohm.combat.Arms.LUA_COLOSSAL);

    /** 0.10.8: as armas grandes de treino, em que a oficina converte o martelo e a foice antigos. */
    public static final DeferredItem<Item> MALHO_TREINO = arm("malho_treino", () -> com.ohm.combat.Arms.MALHO);
    public static final DeferredItem<Item> FOICE_ALTA_TREINO = arm("foice_alta_treino", () -> com.ohm.combat.Arms.FOICE_ALTA);

    private static DeferredItem<Item> arm(String id, java.util.function.Supplier<com.ohm.combat.Arms.Profile> profile) {
        return ITEMS.register(id, () -> new com.ohm.item.ArmaOhm(weapon(profile.get())));
    }

    private static DeferredItem<Item> unique(String id) { return ITEMS.registerSimpleItem(id, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()); }

    private static DeferredItem<Item> copy(String id) { return ITEMS.register(id, () -> new Item(new Item.Properties().stacksTo(1))); }

    private OhmItems() {}

    /** 0.10.34: nenhuma arma gasta nem quebra, nas de OHM, do jogo ou de outro mod. A marca é do item, então as que já estão nas bolsas também a têm. */
    private static void lasting(net.neoforged.neoforge.event.ModifyDefaultComponentsEvent event) {
        event.modifyMatching(i -> i instanceof com.ohm.item.ArmaOhm || i instanceof com.ohm.item.EspadaViagem || i instanceof com.ohm.item.LancaPatrulha || i instanceof com.ohm.item.EspadaTreino
                || i instanceof net.minecraft.world.item.SwordItem || i instanceof net.minecraft.world.item.AxeItem || i instanceof net.minecraft.world.item.ProjectileWeaponItem
                || i instanceof net.minecraft.world.item.TridentItem || i instanceof net.minecraft.world.item.MaceItem,
                b -> b.set(net.minecraft.core.component.DataComponents.UNBREAKABLE, new net.minecraft.world.item.component.Unbreakable(false)));
    }

    public static void init(IEventBus bus) {
        bus.addListener(OhmItems::lasting);
        ITEMS.register(bus);
    }
}
