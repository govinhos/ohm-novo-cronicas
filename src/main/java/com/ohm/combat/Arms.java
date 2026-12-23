package com.ohm.combat;

import com.google.gson.JsonParser;
import com.ohm.OhmMod;
import com.ohm.progress.Family;
import com.ohm.registry.OhmItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.List;
import java.util.function.Supplier;

/**
 * Perfis de arma da campanha (0.8.0; completos desde a 0.9.2, doc 022 §2). Uma arma nova entra com um perfil aqui, o item em
 * OhmItems e os arquivos citados em docs/GUIAS/arma.md. HUD, troca, vigor, técnica, apoio, maestria e a postura das
 * criaturas leem o perfil; nenhum deles conhece a arma pelo nome.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Arms {
    /** Habilidade do G. Arma nova pode usar uma destas; habilidade nova é um valor aqui e um ramo em {@link Technique#use}. */
    public enum Art {
        RESSONANCIA, ESTOCADA, CONTRAGOLPE;
        public String key() { return "ohm.arma.tecnica." + name().toLowerCase(java.util.Locale.ROOT); }
    }

    /** Atributos do item. {@code reach} soma ao alcance de mão; {@code reachId} é o nome antigo do modificador (não mude: está em saves). */
    public record Stats(double damage, double speed, double reach, String reachId) {
        public ItemAttributeModifiers modifiers() {
            return ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, damage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, speed, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(OhmMod.id(reachId), reach, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                    .build();
        }

        public Stats damage(double d) { return new Stats(d, speed, reach, reachId); }
    }

    /**
     * O que cada gesto cobra, por recurso. O vigor sai de um saldo só ({@link Vigor}).
     * @param chain   vigor de cada um dos três cortes da cadeia
     * @param cuts    animação de cada corte, na ordem do tipo de arma; vazio quando os nomes já trazem o número
     * @param art     vigor do G
     * @param charges cargas de Ressonância do G (0: a arma não tem inscrição)
     * @param cool    espera do G, em ticks
     * @param aid     vigor do F
     */
    public record Costs(List<Float> chain, List<String> cuts, float art, int charges, int cool, float aid) {
        /** Golpes com número no nome (auto1, auto2, auto3): a ordem sai do próprio nome. */
        public Costs(List<Float> chain, float art, int charges, int cool, float aid) { this(chain, List.of(), art, charges, cool, aid); }

        /** Posição (0 a 2) deste golpe na sequência, ou −1 se o nome dele não está em {@link #cuts}. */
        public int position(String animation) {
            for (int i = 0; i < cuts.size(); i++) if (animation.contains(cuts.get(i))) return i;
            return -1;
        }
    }

    /**
     * Golpe de apoio (F).
     * @param cone       cosseno do meio-ângulo (1 = só em linha)
     * @param animations animações do Epic Fight, da preferida à reserva
     */
    public record Aid(double reach, double cone, float damage, double push, float posture, List<String> animations) {}

    /**
     * @param id      nome estável (textos e guia)
     * @param family  família da maestria e da árvore de técnicas; armas da mesma família dividem as duas
     * @param rarity  raridade do item
     * @param preset  tipo de arma do Epic Fight: data/&lt;ns&gt;/capabilities/weapons/types/&lt;nome&gt;.json
     * @param posture postura que cada corte comum tira de uma criatura
     */
    public record Profile(String id, Family family, Rarity rarity, Supplier<? extends Item> item, String preset,
                          Stats stats, float posture, Costs costs, Art art, Aid aid) {
        public boolean is(ItemStack s) { return s.is(item.get()); }
        /** A técnica gasta cargas da inscrição (senão, só vigor e espera). */
        public boolean charges() { return costs.charges > 0; }
        /** Modelo do item, no lugar em que o jogo já procura: assets/&lt;ns&gt;/models/item/&lt;nome&gt;.json. */
        public ResourceLocation model() { return BuiltInRegistries.ITEM.getKey(item.get()).withPrefix("item/"); }
    }

    private static final Aid SWORD_AID = new Aid(3.4, 0.45, 5f, 0.35, 14f, List.of("SWORD_AUTO3", "SWORD_AUTO2", "SWEEPING_EDGE"));
    /**
     * 0.6.6 (doc 013 §1): o Epic Fight usa a velocidade de ataque para tocar os cortes. −2,57 (1,43/s) deixava a espada
     * mais lenta que uma comum; −2,2 (1,8/s) acelera pose, contato e recuperação juntos, e o dano caiu de 5 para 4,2.
     */
    private static final Stats SWORD_STATS = new Stats(4.2, -2.2, -0.5, "espada_alcance");
    private static final List<Float> SWORD_CHAIN = List.of(9f, 11f, 14f);

    public static final Profile SWORD = new Profile("espada", Family.ESPADA, Rarity.UNCOMMON, OhmItems.ESPADA_VIAGEM, "ohm:espada_viagem",
            SWORD_STATS, 8, new Costs(SWORD_CHAIN, 0, Technique.MAX_CHARGES, Technique.COOLDOWN, 15), Art.RESSONANCIA, SWORD_AID);
    /** 0.9.8: três estocadas. As de duas mãos do Epic Fight são cortes laterais, quase iguais aos da espada. Mesma ordem do JSON do tipo. */
    private static final List<String> LANCE_CUTS = List.of("spear_onehand_auto", "trident_auto1", "spear_dash");
    /** A lança paga mais no terceiro golpe, que é a estocada com o corpo todo. Sem a ponta de ferro; {@code LancaPatrulha} soma a ponta. */
    public static final Profile LANCE = new Profile("lanca", Family.LANCA, Rarity.UNCOMMON, OhmItems.LANCA_PATRULHA, "ohm:lanca_patrulha",
            new Stats(3.2, -2.5, 0.8, "lanca_alcance"), 7, new Costs(List.of(11f, 9f, 16f), LANCE_CUTS, 20, 0, 70, 15), Art.ESTOCADA,
            new Aid(5.4, 0.9, 5.5f, 1.0, 16f, List.of("SPEAR_DASH", "SPEAR_TWOHAND_AUTO1", "SPEAR_ONEHAND_AUTO", "SWORD_DASH")));
    /** Espada de treino: divide família, corpo e maestria com a de viagem, sem a inscrição. O G dela é só corpo. */
    public static final Profile PRACTICE = new Profile("espada_treino", Family.ESPADA, Rarity.COMMON, OhmItems.ESPADA_TREINO, "ohm:espada_viagem",
            SWORD_STATS, 8, new Costs(SWORD_CHAIN, 14, 0, 50, 15), Art.CONTRAGOLPE,
            new Aid(3.4, 0.45, 4f, 0.35, 12f, SWORD_AID.animations()));

    /**
     * Armas aprovadas pelo criador em 23/12/2026 (0.9.9): por ora só na Arena. Vigor por golpe e custo do G vêm do caderno da
     * orientação 022; dano, velocidade, alcance e postura são valores de teste. Família e técnica são provisórias: a mais
     * próxima das que existem, até cada arma ter as próprias.
     */
    public static final Profile DENTES = new Profile("dentes_vau", Family.ESPADA, Rarity.UNCOMMON, OhmItems.DENTES_VAU, "ohm:dentes_vau",
            new Stats(2.6, -1.8, -0.6, "dentes_vau_alcance"), 5, new Costs(List.of(7f, 8f, 12f), 13, 0, 40, 15), Art.CONTRAGOLPE,
            new Aid(2.9, 0.35, 4f, 0.2, 9f, SWORD_AID.animations()));
    public static final Profile BATIDA = new Profile("decima_batida", Family.ESPADA, Rarity.EPIC, OhmItems.DECIMA_BATIDA, "ohm:decima_batida",
            new Stats(8, -3.1, 0.0, "decima_batida_alcance"), 18, new Costs(List.of(17f, 25f, 25f), List.of("greatsword_auto2", "greatsword_auto1"), 30, 0, 90, 15), Art.CONTRAGOLPE,
            new Aid(3.4, 0.4, 3f, 0.6, 26f, SWORD_AID.animations()));
    public static final Profile FAROL = new Profile("farol_submerso", Family.LANCA, Rarity.EPIC, OhmItems.FAROL_SUBMERSO, "ohm:farol_submerso",
            new Stats(4.2, -2.5, 0.8, "farol_submerso_alcance"), 7, new Costs(List.of(11f, 9f, 16f), LANCE_CUTS, 26, 0, 80, 15), Art.ESTOCADA,
            new Aid(5.4, 0.9, 5.5f, 1.0, 16f, LANCE.aid().animations()));
    public static final Profile HORIZONTE = new Profile("horizonte_partido", Family.ESPADA, Rarity.EPIC, OhmItems.HORIZONTE_PARTIDO, "ohm:horizonte_partido",
            new Stats(4.4, -2.2, 0.0, "horizonte_partido_alcance"), 8, new Costs(List.of(8f, 12f, 13f), 25, 0, 70, 15), Art.CONTRAGOLPE,
            new Aid(3.6, 0.45, 5f, 0.35, 12f, SWORD_AID.animations()));
    public static final Profile VIGILIA = new Profile("fio_vigilia", Family.ESPADA, Rarity.RARE, OhmItems.FIO_VIGILIA, "ohm:fio_vigilia",
            new Stats(4.8, -2.4, 0.2, "fio_vigilia_alcance"), 9, new Costs(List.of(9f, 11f, 14f), 18, 0, 60, 15), Art.CONTRAGOLPE,
            new Aid(3.6, 0.45, 5f, 0.35, 14f, SWORD_AID.animations()));
    public static final Profile COSTELA = new Profile("costela_acude", Family.ESPADA, Rarity.RARE, OhmItems.COSTELA_ACUDE, "ohm:costela_acude",
            new Stats(7, -2.9, 0.3, "costela_acude_alcance"), 14, new Costs(List.of(18f, 22f, 22f), 26, 0, 80, 15), Art.CONTRAGOLPE,
            new Aid(3.8, 0.2, 5f, 0.9, 20f, SWORD_AID.animations()));
    public static final Profile LUA = new Profile("lua_cobre", Family.LANCA, Rarity.RARE, OhmItems.LUA_COBRE, "ohm:lua_cobre",
            new Stats(5, -2.7, 0.5, "lua_cobre_alcance"), 9, new Costs(List.of(12f, 10f, 16f), List.of("spear_twohand_auto1", "spear_twohand_auto2", "tachi_auto3"), 27, 0, 80, 15), Art.ESTOCADA,
            new Aid(4.2, 0.3, 5f, -0.4, 14f, LANCE.aid().animations()));
    public static final Profile PUNHOS = new Profile("punhos_fundidor", Family.ESPADA, Rarity.RARE, OhmItems.PUNHOS_FUNDIDOR, "ohm:punhos_fundidor",
            new Stats(2.4, -1.6, -0.8, "punhos_fundidor_alcance"), 8, new Costs(List.of(6f, 9f, 14f), 24, 0, 60, 15), Art.CONTRAGOLPE,
            new Aid(2.8, 0.5, 3.5f, 0.5, 20f, SWORD_AID.animations()));

    /** Só acrescente no fim. */
    public static final List<Profile> ALL = List.of(SWORD, LANCE, PRACTICE, DENTES, BATIDA, FAROL, HORIZONTE, VIGILIA, COSTELA, LUA, PUNHOS);

    private Arms() {}

    /** Perfil da arma, ou null se não é uma arma da campanha. */
    public static Profile of(ItemStack s) {
        if (s.isEmpty()) return null;
        for (Profile p : ALL) if (p.is(s)) return p;
        return null;
    }

    /** Perfil da arma na mão, se a habilidade dela for esta; senão null. */
    static Profile holding(ServerPlayer sp, Art art) {
        Profile p = of(sp.getMainHandItem());
        return p != null && p.art == art ? p : null;
    }

    /**
     * Um gesto dirigido pelo OHM está em curso (técnica ou apoio). A animação do Epic Fight que o acompanha é só corpo:
     * não cobra vigor de corte comum nem fere por conta própria; o dano sai uma vez, de quem dirige o gesto.
     */
    public static boolean scripted(ServerPlayer sp) {
        return Technique.active(sp) || Thrust.active(sp) || Counter.active(sp) || Support.active(sp);
    }

    /** Arma sem arquivo do Epic Fight vira soco sem avisar (aconteceu na 0.6.5). Aqui o log diz qual e por quê. */
    @SubscribeEvent
    public static void audit(ServerStartedEvent event) {
        for (Profile p : ALL) {
            ResourceLocation item = BuiltInRegistries.ITEM.getKey(p.item.get()), type = ResourceLocation.parse(p.preset);
            String at = "capabilities/weapons/" + item.getPath() + ".json";
            if (!p.preset.equals(preset(event.getServer(), item.withPath(at)))) OhmMod.LOGGER.warn("[OHM] arma {}: data/{}/{} falta ou não usa o tipo {}", p.id, item.getNamespace(), at, p.preset);
            ResourceLocation t = type.withPath("capabilities/weapons/types/" + type.getPath() + ".json");
            if (event.getServer().getResourceManager().getResource(t).isEmpty()) OhmMod.LOGGER.warn("[OHM] arma {}: falta o tipo {}", p.id, t);
        }
    }

    private static String preset(MinecraftServer s, ResourceLocation at) {
        var r = s.getResourceManager().getResource(at);
        if (r.isEmpty()) return null;
        try (var in = r.get().openAsReader()) {
            return JsonParser.parseReader(in).getAsJsonObject().get("type").getAsString();
        } catch (Exception e) {
            return null;
        }
    }
}
