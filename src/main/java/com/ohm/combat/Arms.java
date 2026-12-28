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
        RESSONANCIA, ESTOCADA, CONTRAGOLPE,
        /** 0.10.0: uma por arma aprovada, em {@link Gestures}. Tocar o G é a técnica do corpo; segurar gasta Energia e dá a ela a forma de {@link #power}. */
        MERGULHO, REVERBERACAO, REFRACAO, OUTRA_MARGEM, LUZ_DE_GUARDA, COMPORTA, ANEL_MUDO, MOLDE_PARTIDO,
        /** Doc 024: magias do cajado, do grimório e do foco, em {@link Spells}. Gastam só Energia e não têm segunda forma. */
        PRISMA, ENTRELINHAS, ABRIGO,
        /** 0.10.4: Fenda na Casca, do arco ({@link Bow}). Prepara a próxima flecha e cobra só no disparo. */
        FENDA;
        /** Energia que o G cobra (0: a técnica é do corpo e gasta vigor ou cargas). */
        public int energy() { return switch (this) { case PRISMA -> 18; case ENTRELINHAS -> 16; case ABRIGO -> 20; default -> 0; }; }
        /** Nome da forma com Energia, ou null se segurar não muda nada nesta arma. */
        public String power() { return this == ESTOCADA || this == CONTRAGOLPE || this == FENDA || energy() > 0 ? null : "ohm.arma.poder." + name().toLowerCase(java.util.Locale.ROOT); }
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

    /** INTERRUPT para um golpe leve em preparo; HOLD prende os pés por um instante; DEFLECT desvia um golpe comum até o contato. */
    public enum Trick { NONE, INTERRUPT, HOLD, DEFLECT }

    /**
     * Golpe de apoio (F).
     * @param cone       cosseno do meio-ângulo (1 = só em linha)
     * @param animations animações, da preferida à reserva: campo de Animations do Epic Fight ou id próprio (com ":")
     * @param hit        tick do contato, contado do F; acompanha a animação
     * @param trick      o que este apoio faz além de ferir
     */
    public record Aid(double reach, double cone, float damage, double push, float posture, List<String> animations, int hit, Trick trick) {
        public Aid(double reach, double cone, float damage, double push, float posture, List<String> animations, int hit) { this(reach, cone, damage, push, posture, animations, hit, Trick.NONE); }
        public Aid(double reach, double cone, float damage, double push, float posture, List<String> animations) { this(reach, cone, damage, push, posture, animations, 6); }
    }

    /** Golpes próprios da arma, na ordem do tipo do Epic Fight: assets/ohm/animmodels/animations/biped/combat/&lt;id&gt;_N.json. */
    private static List<String> own(String id, int n) { return java.util.stream.IntStream.rangeClosed(1, n).mapToObj(i -> id + "_" + i).toList(); }
    private static List<String> aid(String clip) { return List.of("ohm:biped/combat/" + clip, "SWORD_AUTO3", "SWEEPING_EDGE"); }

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
        /** Arma de treino da Guilda: a mecânica central de uma arma rara, sem inscrição e com números menores. */
        public boolean training() { return rarity == Rarity.COMMON; }
        /** Versão colossal: desde a 0.10.7 é a única jogável destas armas, também na campanha. */
        public boolean colossal() { return id.endsWith("_colossal"); }
        /** Massa de colossal, contando as de treino: decide peso de som, pó e o tranco da câmera. */
        public boolean great() { return colossal() || id.equals("malho_treino") || id.equals("foice_alta_treino"); }
        /** O que segurar o G faz nesta arma, ou null: sem inscrição não há forma com Energia. */
        public String power() { return training() ? null : art.power(); }
        /** Arma que explica esta no guia: a de treino aponta para a original. */
        public String guide() { if (id.equals("sabre_veu")) return id; for (Profile p : ALL) if (!p.training() && p.art == art) return p.id; return id; }
        /** A técnica gasta cargas da inscrição (senão, só vigor e espera). */
        public boolean charges() { return costs.charges > 0; }
        /** Modelo do item, no lugar em que o jogo já procura: assets/&lt;ns&gt;/models/item/&lt;nome&gt;.json. */
        public ResourceLocation model() { return BuiltInRegistries.ITEM.getKey(item.get()).withPrefix("item/"); }
    }

    private static final double SOFT = 0.8;
    private static Profile training(String id, Profile of, Supplier<? extends Item> item) {
        Stats s = of.stats;
        Aid a = of.aid;
        return new Profile(id, of.family, Rarity.COMMON, item, "ohm:" + id, new Stats(s.damage * SOFT, s.speed, s.reach, id + "_alcance"), (float) (of.posture * SOFT), of.costs, of.art,
                new Aid(a.reach, a.cone, (float) (a.damage * SOFT), a.push, (float) (a.posture * SOFT), a.animations, a.hit, a.trick));
    }

    /** 0.10.1: corte lateral com passo. */
    private static final Aid SWORD_AID = new Aid(3.4, 0.45, 5f, 0.35, 14f, aid("espada_viagem_3"), 8);
    /**
     * 0.6.6 (doc 013 §1): o Epic Fight usa a velocidade de ataque para tocar os cortes. −2,57 (1,43/s) deixava a espada
     * mais lenta que uma comum; −2,2 (1,8/s) acelera pose, contato e recuperação juntos, e o dano caiu de 5 para 4,2.
     */
    private static final Stats SWORD_STATS = new Stats(4.2, -2.2, -0.5, "espada_alcance");
    private static final List<Float> SWORD_CHAIN = List.of(9f, 11f, 14f);

    public static final Profile SWORD = new Profile("espada", Family.ESPADA, Rarity.UNCOMMON, OhmItems.ESPADA_VIAGEM, "ohm:espada_viagem",
            SWORD_STATS, 8, new Costs(SWORD_CHAIN, own("espada_viagem", 3), 0, Technique.MAX_CHARGES, Technique.COOLDOWN, 15), Art.RESSONANCIA, SWORD_AID);
    /** A lança paga mais no terceiro golpe, que é a estocada com o corpo todo. Sem a ponta de ferro; {@code LancaPatrulha} soma a ponta. */
    public static final Profile LANCE = new Profile("lanca", Family.LANCA, Rarity.UNCOMMON, OhmItems.LANCA_PATRULHA, "ohm:lanca_patrulha",
            new Stats(3.2, -2.5, 0.8, "lanca_alcance"), 7, new Costs(List.of(11f, 9f, 16f), own("lanca_patrulha", 3), 20, 0, 70, 15), Art.ESTOCADA,
            new Aid(3.6, 0.9, 5.5f, 1.0, 16f, List.of("ohm:biped/combat/lanca_patrulha_3", "SPEAR_DASH"), 10, Trick.HOLD));
    /** Espada de treino: divide família, corpo e maestria com a de viagem, sem a inscrição. O G dela é só corpo. */
    public static final Profile PRACTICE = new Profile("espada_treino", Family.ESPADA, Rarity.COMMON, OhmItems.ESPADA_TREINO, "ohm:espada_treino",
            SWORD_STATS.damage(3.4), 8, new Costs(SWORD_CHAIN, own("espada_treino", 3), 14, 0, 50, 15), Art.CONTRAGOLPE,
            new Aid(3.0, 0.45, 4f, 0.35, 12f, aid("espada_treino_1"), 6, Trick.DEFLECT));

    /**
     * Armas aprovadas pelo criador em 23/12/2026 (0.9.9): por ora só na Arena. Vigor por golpe e custo do G vêm do caderno da
     * orientação 022; dano, velocidade, alcance e postura são valores de teste. Desde a 0.10.0
     * cada uma tem golpes, G e F próprios (tools/anim/golpes.py e {@link Gestures}); na 0.10.1, também família da maestria própria.
     * Dano por conta (doc 024, Espada de Viagem = 100, sequência completa e pausa de vigor): todas entre 90 e 110.
     * Mudar a velocidade aqui acelera os golpes; mude também em golpes.py se quiser só outro número.
     */
    public static final Profile DENTES = new Profile("dentes_vau", Family.ADAGA, Rarity.UNCOMMON, OhmItems.DENTES_VAU, "ohm:dentes_vau",
            new Stats(1.7, -1.8, -0.6, "dentes_vau_alcance"), 5, new Costs(List.of(7f, 8f, 12f), own("dentes_vau", 3), 13, 0, 40, 15), Art.MERGULHO,
            new Aid(2.9, 0.35, 4f, 0.2, 9f, aid("dentes_vau_corrida"), 7));
    public static final Profile BATIDA = new Profile("decima_batida", Family.MARTELO, Rarity.EPIC, OhmItems.DECIMA_BATIDA, "ohm:decima_batida",
            new Stats(8.6, -3.1, 0.0, "decima_batida_alcance"), 18, new Costs(List.of(17f, 25f, 25f), own("decima_batida", 2), 30, 0, 90, 15), Art.REVERBERACAO,
            new Aid(3.4, 0.4, 3f, 0.6, 26f, aid("decima_batida_1"), 15));
    public static final Profile FAROL = new Profile("farol_submerso", Family.LANCA, Rarity.EPIC, OhmItems.FAROL_SUBMERSO, "ohm:farol_submerso",
            new Stats(4.2, -2.5, 0.8, "farol_submerso_alcance"), 7, new Costs(List.of(11f, 9f, 16f), own("farol_submerso", 3), 26, 0, 80, 15), Art.REFRACAO,
            new Aid(4.2, 0.9, 5.5f, 0.6, 14f, aid("farol_submerso_1"), 7, Trick.HOLD));
    public static final Profile HORIZONTE = new Profile("horizonte_partido", Family.CURVA, Rarity.EPIC, OhmItems.HORIZONTE_PARTIDO, "ohm:horizonte_partido",
            new Stats(4.4, -2.2, 0.0, "horizonte_partido_alcance"), 8, new Costs(List.of(8f, 12f, 13f), own("horizonte_partido", 3), 25, 0, 70, 15), Art.OUTRA_MARGEM,
            new Aid(3.6, 0.45, 5f, 0.35, 12f, aid("horizonte_partido_apoio"), 7));
    /** 0.10.38 (orientação 057): o que Iven deixa. Mesma família e mesma técnica do Horizonte; os golpes são os dele e o fecho deixa um fio ({@link Veil}). */
    public static final Profile SABRE = new Profile("sabre_veu", Family.CURVA, Rarity.EPIC, OhmItems.SABRE_VEU, "ohm:sabre_veu",
            new Stats(4.1, -2.1, 0.0, "sabre_veu_alcance"), 8, new Costs(List.of(8f, 10f, 13f), own("sabre_veu", 3), 25, 0, 70, 15), Art.OUTRA_MARGEM,
            new Aid(3.8, 0.4, 5f, 0.3, 12f, aid("horizonte_partido_apoio"), 8));
    public static final Profile VIGILIA = new Profile("fio_vigilia", Family.ESPADA, Rarity.RARE, OhmItems.FIO_VIGILIA, "ohm:fio_vigilia",
            new Stats(4.8, -2.4, 0.2, "fio_vigilia_alcance"), 9, new Costs(List.of(9f, 11f, 14f), own("fio_vigilia", 3), 18, 0, 60, 15), Art.LUZ_DE_GUARDA,
            new Aid(3.4, 0.6, 4f, 0.35, 16f, aid("fio_vigilia_1"), 8, Trick.DEFLECT));
    public static final Profile COSTELA = new Profile("costela_acude", Family.MONTANTE, Rarity.RARE, OhmItems.COSTELA_ACUDE, "ohm:costela_acude",
            new Stats(7.4, -2.9, 0.3, "costela_acude_alcance"), 14, new Costs(List.of(18f, 20f, 22f), own("costela_acude", 3), 26, 0, 80, 15), Art.COMPORTA,
            new Aid(3.0, 0.5, 4f, 1.1, 20f, aid("costela_acude_3"), 12));
    public static final Profile LUA = new Profile("lua_cobre", Family.FOICE, Rarity.RARE, OhmItems.LUA_COBRE, "ohm:lua_cobre",
            new Stats(5, -2.7, 0.5, "lua_cobre_alcance"), 9, new Costs(List.of(12f, 10f, 16f), own("lua_cobre", 3), 27, 0, 80, 15), Art.ANEL_MUDO,
            new Aid(4.2, 0.3, 5f, -0.4, 14f, aid("lua_cobre_2"), 9));
    public static final Profile PUNHOS = new Profile("punhos_fundidor", Family.MANOPLA, Rarity.RARE, OhmItems.PUNHOS_FUNDIDOR, "ohm:punhos_fundidor",
            new Stats(2.9, -1.6, -0.8, "punhos_fundidor_alcance"), 8, new Costs(List.of(6f, 9f, 14f), own("punhos_fundidor", 3), 24, 0, 60, 15), Art.MOLDE_PARTIDO,
            new Aid(2.2, 0.6, 3.5f, 0.4, 16f, aid("punhos_fundidor_apoio"), 5, Trick.INTERRUPT));

    /**
     * Catalisadores (doc 024): o ataque básico é um feitiço que sai no contato do golpe ({@link Spells#swing}); o dano dele está em
     * {@link Spells}, e o do item só vale sem o Epic Fight. O tick do F é 1 + 2 de ligação + o contato da animação.
     */
    public static final Profile CAJADO = new Profile("cajado_vidro", Family.CAJADO, Rarity.UNCOMMON, OhmItems.CAJADO_VIDRO, "ohm:cajado_vidro",
            new Stats(1, -2.4, 0, "cajado_vidro_alcance"), 5, new Costs(List.of(0f, 0f, 0f), own("cajado_vidro", 3), 0, 0, 30, 0), Art.PRISMA,
            new Aid(5, 0.9, 3f, 0.7, 10f, aid("cajado_vidro_1"), 7));
    public static final Profile GRIMORIO = new Profile("grimorio_margens", Family.GRIMORIO, Rarity.UNCOMMON, OhmItems.GRIMORIO_MARGENS, "ohm:grimorio_margens",
            new Stats(1, -2.3, 0, "grimorio_margens_alcance"), 5, new Costs(List.of(0f, 0f, 0f), own("grimorio_margens", 3), 0, 0, 40, 0), Art.ENTRELINHAS,
            new Aid(2.5, 0.5, 0f, 0, 8f, aid("grimorio_margens_2"), 7));
    /** Foco da Lanterna; o nome não é FOCO para não se confundir com a família. */
    public static final Profile SINO = new Profile("foco_lanterna", Family.FOCO, Rarity.UNCOMMON, OhmItems.FOCO_LANTERNA, "ohm:foco_lanterna",
            new Stats(1, -2.3, 0, "foco_lanterna_alcance"), 5, new Costs(List.of(0f, 0f, 0f), own("foco_lanterna", 3), 0, 0, 100, 0), Art.ABRIGO,
            new Aid(8, 0.5, 0f, 0, 0f, aid("foco_lanterna_1"), 7));

    /**
     * Armas de treino da Guilda (024, 02-Caminhos): mesmos golpes, G, F e família da arma de origem, com {@link #SOFT} do dano e
     * da postura e sem a forma com Energia. Modelo e arquivos saem de tools/gen_treino.py. Números de teste.
     */
    public static final Profile ADAGAS = training("adagas_treino", DENTES, OhmItems.ADAGAS_TREINO), MARTELO = training("martelo_pratica", BATIDA, OhmItems.MARTELO_PRATICA),
            MONTANTE = training("montante_treino", COSTELA, OhmItems.MONTANTE_TREINO), LAMINA = training("lamina_treino", HORIZONTE, OhmItems.LAMINA_TREINO),
            FOICE = training("foice_treino", LUA, OhmItems.FOICE_TREINO), MANOPLAS = training("manoplas_treino", PUNHOS, OhmItems.MANOPLAS_TREINO);

    /**
     * Arco da Mata (0.10.4, orientação 026). Não tem cadeia: segurar e soltar é de {@link Bow}, que também guarda dano, postura e
     * vigor de cada tensão. O dano do item só vale sem o Epic Fight.
     */
    public static final Profile ARCO = new Profile("arco_mata", Family.ARCO, Rarity.UNCOMMON, OhmItems.ARCO_MATA, "ohm:arco_mata",
            new Stats(1, -2.4, 0, "arco_mata_alcance"), 4, new Costs(List.of(0f, 0f, 0f), 18, 0, 60, 15), Art.FENDA,
            new Aid(12, 0.9, 3.5f, 0.3, 8f, aid("arco_mata_apoio"), 7));

    /**
     * Versões colossais (026): mesma família, técnica e dano da original. O alcance maior se paga em preparo, volta e
     * vigor; os golpes são os de tools/anim/colossais.py.
     */
    public static final Profile BATIDA_COLOSSAL = colossal(BATIDA, OhmItems.DECIMA_COLOSSAL, List.of(19f, 28f, 28f), 34, 21f, 17),
            COSTELA_COLOSSAL = colossal(COSTELA, OhmItems.COSTELA_COLOSSAL, List.of(20f, 22f, 25f), 30, 17f, 14),
            LUA_COLOSSAL = colossal(LUA, OhmItems.LUA_COLOSSAL, List.of(14f, 12f, 19f), 31, 11f, 11);

    private static Profile colossal(Profile of, Supplier<? extends Item> item, List<Float> chain, float art, float posture, int hit) {
        String id = of.id + "_colossal";
        Aid a = of.aid;
        return new Profile(id, of.family, of.rarity, item, "ohm:" + id, new Stats(of.stats.damage, of.stats.speed, of.stats.reach + 0.4, id + "_alcance"), posture,
                new Costs(chain, own(id, of.costs.cuts.size()), art, 0, of.costs.cool, of.costs.aid), of.art,
                new Aid(a.reach + 0.5, a.cone, a.damage, a.push, a.posture, a.animations.stream().map(n -> n.replace(of.id + "_", id + "_")).toList(), hit, a.trick));
    }

    /** As grandes em versão de treino (0.10.8): comuns, sem inscrição, para quem já tinha o martelo ou a foice de prática. */
    public static final Profile MALHO = training("malho_treino", BATIDA_COLOSSAL, OhmItems.MALHO_TREINO), FOICE_ALTA = training("foice_alta_treino", LUA_COLOSSAL, OhmItems.FOICE_ALTA_TREINO);

    /** Só acrescente no fim. */
    public static final List<Profile> ALL = List.of(SWORD, LANCE, PRACTICE, DENTES, BATIDA, FAROL, HORIZONTE, VIGILIA, COSTELA, LUA, PUNHOS, CAJADO, GRIMORIO, SINO,
            ADAGAS, MARTELO, MONTANTE, LAMINA, FOICE, MANOPLAS, ARCO, BATIDA_COLOSSAL, COSTELA_COLOSSAL, LUA_COLOSSAL, MALHO, FOICE_ALTA, SABRE);

    /**
     * O que sai de circulação (0.10.7, doc 029 §2) e o que fica no lugar: havendo duas escalas da mesma arma, fica a grande. Os
     * registros antigos continuam existindo só para ler saves; {@link com.ohm.equip.Retired} os converte.
     */
    public static final java.util.Map<Profile, Profile> RETIRED = java.util.Map.of(BATIDA, BATIDA_COLOSSAL, COSTELA, COSTELA_COLOSSAL, LUA, LUA_COLOSSAL,
            PRACTICE, MONTANTE, MARTELO, MALHO, FOICE, FOICE_ALTA);
    /** Uma linha por arma jogável: seletor, Atlas, guia e fichas leem daqui. Índice de rede e save é sempre o de {@link #ALL}. */
    public static final List<Profile> PLAYABLE = ALL.stream().filter(p -> !RETIRED.containsKey(p) && p != MALHO && p != FOICE_ALTA).toList(); // as duas de treino repetem as grandes: existem, mas não abrem linha própria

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
        return Encore.active(sp) || Technique.active(sp) || Thrust.active(sp) || Counter.active(sp) || Gestures.active(sp) || Spells.active(sp) || Support.active(sp) || Bow.active(sp) || Javelin.active(sp);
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
