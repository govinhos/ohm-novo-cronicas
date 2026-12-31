package com.ohm.registry;

import com.ohm.OhmMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Sons autorais (sintetizados em tools/gen_sounds.py). */
public final class OhmSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, OhmMod.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> WAGON_WHEELS = reg("wagon_wheels");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOOVES = reg("hooves");
    public static final DeferredHolder<SoundEvent, SoundEvent> WAGON_CREAK = reg("wagon_creak");
    public static final DeferredHolder<SoundEvent, SoundEvent> FOREST_NIGHT = reg("forest_night");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTIF_WAGON = reg("motif_wagon");
    public static final DeferredHolder<SoundEvent, SoundEvent> STARS_FADE = reg("stars_fade");
    public static final DeferredHolder<SoundEvent, SoundEvent> SIGNAL = reg("signal");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRASH = reg("crash");
    public static final DeferredHolder<SoundEvent, SoundEvent> TINNITUS = reg("tinnitus");
    public static final DeferredHolder<SoundEvent, SoundEvent> UI_TICK = reg("ui_tick");
    public static final DeferredHolder<SoundEvent, SoundEvent> UI_CONFIRM = reg("ui_confirm");
    public static final DeferredHolder<SoundEvent, SoundEvent> SWORD_SWING = reg("sword_swing");
    public static final DeferredHolder<SoundEvent, SoundEvent> SWORD_HIT = reg("sword_hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> RESONANCE_CHARGE = reg("resonance_charge");
    public static final DeferredHolder<SoundEvent, SoundEvent> RESONANCE_CUT = reg("resonance_cut");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSTURE_BREAK = reg("posture_break");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_CLICK = reg("crawler_click");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_RUMBLE = reg("crawler_rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_CRACK = reg("crawler_crack");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_STEP = reg("crawler_step");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_HURT = reg("crawler_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_DEATH = reg("crawler_death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_STUN = reg("crawler_stun");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEVOURER_ROAR = reg("devourer_roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEVOURER_PULSE = reg("devourer_pulse");
    public static final DeferredHolder<SoundEvent, SoundEvent> QUAKE = reg("quake");
    // 0.6.1 (doc GPT 006, seção 4)
    public static final DeferredHolder<SoundEvent, SoundEvent> STAR_WHISTLE = reg("star_whistle");
    public static final DeferredHolder<SoundEvent, SoundEvent> THUNDER_FAR = reg("thunder_far");
    public static final DeferredHolder<SoundEvent, SoundEvent> WAVE_RUMBLE = reg("wave_rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> AXLE_SNAP = reg("axle_snap");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOOD_IMPACT = reg("wood_impact");
    public static final DeferredHolder<SoundEvent, SoundEvent> CANVAS_FLAP = reg("canvas_flap");
    public static final DeferredHolder<SoundEvent, SoundEvent> AXLE_CREAK = reg("axle_creak");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOOF_L = reg("hoof_l");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOOF_R = reg("hoof_r");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_SCRATCH = reg("crawler_scratch");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRYSTAL_TINKLE = reg("crystal_tinkle");
    public static final DeferredHolder<SoundEvent, SoundEvent> GRAVEL_BURST = reg("gravel_burst");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_WARN = reg("crawler_warn");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_CHARGE_HIT = reg("crawler_charge_hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEVOURER_STEP = reg("devourer_step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ROOT_SNAP = reg("root_snap");
    public static final DeferredHolder<SoundEvent, SoundEvent> SLAB_FALL = reg("slab_fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEVOURER_INHALE = reg("devourer_inhale");
    public static final DeferredHolder<SoundEvent, SoundEvent> CLAW_WHOOSH = reg("claw_whoosh");
    public static final DeferredHolder<SoundEvent, SoundEvent> GROUND_SLAM = reg("ground_slam");
    public static final DeferredHolder<SoundEvent, SoundEvent> PILLAR_HIT = reg("pillar_hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> PULSE_MUFFLED = reg("pulse_muffled");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEATH_ECHO = reg("death_echo");
    public static final DeferredHolder<SoundEvent, SoundEvent> ROAR_FULL = reg("roar_full");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRICKET = reg("cricket");
    // 0.7.2 (doc 017): a viagem sem falas
    public static final DeferredHolder<SoundEvent, SoundEvent> ROAD_STRINGS = reg("road_strings");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSE_STRINGS = reg("tense_strings");
    public static final DeferredHolder<SoundEvent, SoundEvent> BIRD_CALL = reg("bird_call");
    public static final DeferredHolder<SoundEvent, SoundEvent> BIRDS_FLEE = reg("birds_flee");
    public static final DeferredHolder<SoundEvent, SoundEvent> HIGH_WIND = reg("high_wind");
    /** 0.9.0: vozes distantes da praça de Havenfall. */
    public static final DeferredHolder<SoundEvent, SoundEvent> CITY_MURMUR = reg("city_murmur");

    /** 0.9.1: a oportunidade do golpe de apoio. */
    public static final DeferredHolder<SoundEvent, SoundEvent> SUPPORT_READY = reg("support_ready");

    // 0.10.1 (doc 024): técnicas
    public static final DeferredHolder<SoundEvent, SoundEvent> BLADES_CROSS = reg("laminas_cruzam");
    public static final DeferredHolder<SoundEvent, SoundEvent> HAMMER_ECHO = reg("martelo_eco");
    public static final DeferredHolder<SoundEvent, SoundEvent> LENS_BEAM = reg("lente_feixe");
    public static final DeferredHolder<SoundEvent, SoundEvent> WAVE_BACK = reg("onda_volta");

    /** 0.10.1: balanço e impacto de cada tipo de arma (tools/gen_sounds2.py, ARMAS). O tipo do Epic Fight cita os mesmos ids. */
    private static final java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> ARMS = new java.util.HashMap<>();
    static {
        for (String a : new String[] {"espada_viagem", "espada_treino", "lanca_patrulha", "dentes_vau", "decima_batida", "farol_submerso",
                "horizonte_partido", "fio_vigilia", "costela_acude", "lua_cobre", "punhos_fundidor", "adagas_treino", "martelo_pratica", "montante_treino",
                "lamina_treino", "foice_treino", "manoplas_treino", "decima_batida_colossal", "costela_acude_colossal", "lua_cobre_colossal", "arco_mata", "sabre_veu"}) {
            ARMS.put("golpe_" + a, reg("golpe_" + a));
            ARMS.put("impacto_" + a, reg("impacto_" + a));
        }
    }
    /** Som do tipo de arma (Arms.Profile.preset, com ou sem "ohm:"); o da espada de viagem se o tipo não tem o seu. */
    public static SoundEvent swing(String preset) { return arm("golpe_", preset); }
    public static SoundEvent impact(String preset) { return arm("impacto_", preset); }
    private static SoundEvent arm(String kind, String preset) {
        String id = switch (preset.substring(preset.indexOf(':') + 1)) { case "malho_treino" -> "martelo_pratica"; case "foice_alta_treino" -> "foice_treino"; case String s -> s; }; // as grandes de treino são da mesma matéria
        return ARMS.getOrDefault(kind + id, ARMS.get(kind + "espada_viagem")).get();
    }

    /** 0.10.4 (doc 026): matéria das técnicas físicas, do arco e do Aethr com arma física. Todos sintetizados e provisórios. */
    private static final java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> EXTRA = new java.util.HashMap<>();
    static {
        for (String m : new String[] {"prensa", "latao_encaixe", "laje_arrasto", "anel_cobre", "arco_tensao", "arco_fenda", "aethr_eixo", "aethr_peso", "aethr_ancora", "aethr_retorno",
                "aethr_corte", "aethr_poco", "orun_brasa", "orun_raiz", "orun_vapor", "orun_acende", "nhar_garra", "nhar_placa", "nhar_fibra", "nhar_muda",
                // 0.10.6 (doc 028): o que as supremas e a casca fazem depois do gesto, o Ímpeto cheio e as reações de grupo
                "poder_aethr_13_dobra", "poder_aethr_14_queda", "poder_aethr_15_volta", "poder_orun_7_racha", "poder_orun_12_solta", "poder_orun_13_impacto",
                "poder_nhar_13_fecho", "poder_nhar_14_racha", "poder_nhar_15_vira", "poder_nhar_15_resposta", "impeto", "pacto", "pacto_trio",
                // 0.10.7 (doc 029): as matérias novas e o que cada habilidade faz depois do gesto
                "orun_agua", "orun_terra", "orun_ar", "orun_gelo", "avesso_papel", "avesso_tinta", "poder_aethr_16_para", "poder_aethr_16_solta", "poder_aethr_17_sai", "poder_aethr_18_cai", "poder_aethr_19_devolve",
                "poder_orun_22_parte", "poder_orun_27_1", "poder_orun_27_2", "poder_orun_27_3", "poder_orun_27_4", "poder_nhar_16_golpe", "poder_nhar_17_fecha", "poder_nhar_18_1", "poder_nhar_18_2", "poder_nhar_18_3", "poder_nhar_19_casca",
                "poder_avesso_16_assina", "poder_avesso_16_cobra", "poder_avesso_17_nome", "poder_avesso_18_rasga", "poder_avesso_19_guarda", "poder_avesso_19_gasta", "poder_avesso_20_fala", "poder_avesso_21_caca", "poder_avesso_22_vale",
                // 0.10.8 (doc 030): a resposta de quem levou, o peso das colossais, o contato separado da matéria e as três vozes do Avesso
                "golpe_imune", "golpe_cede", "golpe_quebra", "colosso_peso", "aethr_contato", "orun_choque", "orun_fusao", "nhar_tendao", "nhar_encaixe", "nhar_apara", "avesso_cumpre", "avesso_expira",
                // 0.10.9 (doc 031): o cabo sob tensão, a queda, o chão e a volta do eco; na foice, o fio, a captura e a haste
                "madeira_tensa", "marreta_queda", "marreta_chao", "eco_chao", "foice_cabo", "foice_prende",
                // 0.10.14: Aethr, Nhar e o G do novo combate
                "aethr4_volta", "aethr4_cai", "aethr4_corre", "nhar4_rasga", "nhar4_talho", "nhar4_salto", "nhar4_quatro", "nhar4_estoura", "nhar4_mortos", "nhar4_volta",
                "g4_lamina", "g4_haste", "g4_peso", "g4_cobre", "g4_farol", "g4_punho",
                // 0.10.15: contato por matéria, combate aéreo e as fases de Aethr
                "toque5_lamina", "toque5_haste", "toque5_peso", "toque5_foice", "toque5_punho", "ar5_lanca", "ar5_salto", "ar5_giro", "ar5_mergulho", "ar5_pouso_peso", "ar5_pouso_foice", "ar6_sobe", "ar6_parte", "ar6_chega", "ar6_fenda", "ar6_vento", "ar6_sombra", "ar6_impacto_peso", "ar6_impacto_foice",
                "aethr5_concentra", "aethr5_traco", "aethr5_ceu", "aethr5_firmamento", "ar7_rompe",
                // 0.10.18: Marreta e Foice Colossais em camadas; a passagem e a ressonância saem pelo Epic Fight
                "toque8_peso", "toque8_peso_fim", "toque8_foice", "toque8_foice_fim", "ar8_arma_peso", "ar8_arma_foice", "ar8_desce_peso", "ar8_desce_foice",
                // 0.10.19: o corpo atingido também soa (creature/Matter)
                "toque9_pedra", "toque9_metal",
                // 0.10.20: carne e pano, o corpo que cai do alto e o desfecho de cada arma (combat/Coda)
                "toque20_carne", "queda20_corpo", "desfecho20_peso", "desfecho20_foice",
                // 0.10.21 (orientação 040): a Espada Grande
                "toque21_folha", "toque21_folha_fim", "ar8_arma_folha", "ar8_desce_folha", "ar5_pouso_folha", "ar6_impacto_folha", "desfecho21_folha",
                // 0.10.22 (orientação 041): o Horizonte Partido
                "corte22_linha", "corte22_espera", "toque22_corte", "toque22_corte_fim", "ar8_arma_corte", "ar8_desce_corte", "ar5_pouso_corte", "ar6_impacto_corte", "desfecho22_corte",
                // 0.10.23 (orientação 042): o enlace entre habilidade e arma
                "enlace23_fogo", "enlace23_agua", "enlace23_terra", "enlace23_ar", "enlace23_aethr", "enlace23_nhar",
                // 0.10.24 (orientação 043): a Lança de Patrulha, o arremesso dela e os Punhos do Fundidor
                "haste24_ar", "toque24_haste", "toque24_haste_fim", "ar8_arma_haste", "ar8_desce_haste", "ar5_pouso_haste", "ar6_impacto_haste", "desfecho24_haste", "punho24_ar", "toque24_punho", "toque24_punho_fim", "ar8_arma_punho", "ar8_desce_punho", "ar5_pouso_punho", "ar6_impacto_punho", "desfecho24_punho", "lanca24_solta", "lanca24_crava", "lanca24_parede", "lanca24_volta", "lanca24_mao",
                // 0.10.25 (orientação 044): o choque do aparo azul
                "aparo25_aco", "aparo25_haste", "aparo25_peso", "aparo25_punho", "aparo25_arcano", "aparo25_papel", "aparo25_arco", "aparo25_grave", "aparo25_bota",
                // 0.10.26 (045): segundas fases dos chefes
                "chefe26_fissura", "badalo26_trava", "badalo26_solta", "badalo26_corrente", "badalo26_pendulo", "badalo26_chao", "badalo26_fenda", "badalo26_boca", "badalo26_rachado", "badalo26_fim", "roda26_parte", "roda26_solta", "roda26_sulco", "roda26_volta", "roda26_vapor", "roda26_encaixe", "roda26_recolhe", "roda26_eixo", "roda26_estoca", "dorso26_muda", "dorso26_vibra", "dorso26_arco", "dorso26_ricochete", "dorso26_esfria", "dorso26_tomba", "dorso26_testa", "devora26_cascalho", "devora26_boca", "devora26_costura", "devora26_garra",
                // 0.10.27: salto, saraivada e voz dos chefes; o Devorador novo
                "chefe27_queda", "chefe27_salto", "chefe27_passo", "chefe27_lanca", "badalo27_voz", "roda27_voz", "dorso27_voz", "devora27_voz", "devora27_engasgo", "devora27_cuspe", "devora27_cauda", "devora27_coro", "devora27_cava",
                "iven_corte", "iven_aco", "iven_tinido", "iven_pano", "iven_passo", "iven_crava", "iven_bilhete",
                // 0.10.30 (orientação 049): onda aparada, passo rápido dos colossos, segundo tempo de Orun e a saída dos poderes
                "aparo30_onda", "onda30_chega", "passo30_bronze", "passo30_cobre", "passo30_casca", "orun30_elo", "orun30_irrompe", "orun30_rebenta", "orun30_placas", "orun30_estoca", "orun30_quatro", "manifesta30_solta",
                // 0.10.33 (orientação 052): o segundo tempo do G; cajado, grimório e lanterna seguem com os sons deles
                "dente33_ar", "toque33_dente", "toque33_dente_fim", "ar8_arma_dente", "ar8_desce_dente", "ar5_pouso_dente", "ar6_impacto_dente", "desfecho33_dente",
                "g32_tempo", "g32_compasso", "g32_corda", "g32_roda", "g32_corrente", "g32_arranca", "g32_lente", "g32_margem", "g32_vela", "g32_represa", "g32_colheita", "g32_rasgo",
                // 0.10.37 (orientação 056): Espada de Viagem, Fio da Vigília, Farol Submerso e o arco sem tensão
                "via37_ar", "toque37_via", "toque37_via_fim", "ar8_arma_via", "ar8_desce_via", "ar5_pouso_via", "ar6_impacto_via", "desfecho37_via", "vela37_ar", "toque37_vela", "toque37_vela_fim", "ar8_arma_vela", "ar8_desce_vela", "ar5_pouso_vela", "ar6_impacto_vela", "desfecho37_vela", "farol37_ar", "toque37_farol", "toque37_farol_fim", "ar8_arma_farol", "ar8_desce_farol", "ar5_pouso_farol", "ar6_impacto_farol", "desfecho37_farol", "coronha37_ar", "toque37_coronha", "arco37_exata",
                // 0.10.38 (orientação 057): Sabre do Véu
                "veu38_ar", "toque38_veu", "toque38_veu_fim", "veu38_fecha", "ar8_arma_veu", "ar8_desce_veu", "ar5_pouso_veu", "ar6_impacto_veu", "desfecho38_veu",
                // 0.10.31 (orientação 050): entrada do Último Badalo e a sala que muda
                "badalo31_longe", "badalo31_fenda", "badalo31_queda", "badalo31_mundo", "badalo31_nome", "badalo31_fala", "badalo31_pilar",
                // 0.10.34 (orientação 053): a entrada dos outros, a queda de todos e o golpe que encerra a luta
                "roda34_longe", "roda34_fenda", "roda34_queda", "roda34_nome", "dorso34_longe", "dorso34_fenda", "dorso34_queda", "dorso34_nome", "iven34_longe", "iven34_fenda", "iven34_queda", "iven34_nome",
                "chefe34_golpe", "chefe34_quebra", "chefe34_cede", "chefe34_tomba", "chefe34_silencio", "mina34_pilar",
                // 0.10.36 (orientação 055): beber a poção
                "pocao36_tira", "pocao36_rolha", "pocao36_gole", "pocao36_alivio",
                // 0.10.39 (orientação 058): Ezran, o Manto de Orun
                "ezran39_longe", "ezran39_fenda", "ezran39_queda", "ezran39_nome", "ezran_fogo_arma", "ezran_fogo", "ezran_gelo_arma", "ezran_gelo", "ezran_terra_arma", "ezran_terra", "ezran_raio_arma", "ezran_raio",
                "ezran_vapor", "ezran_manto", "ezran_voo", "ezran_passo", "ezran_pancada", "ezran_invoca", "ezran_uniao", "ezran_volta", "ezran_ferido", "aethr47_instante", "aethr47_engole", "aethr47_desaba", "aethr47_solta", "ruptura51", "embate51", "flanco51", "retoma51", "ruptura54_marreta", "ruptura54_foice", "ruptura54_folha", "ruptura54_linha", "ruptura54_haste", "ruptura54_punho", "ruptura54_dente", "ruptura54_via", "ruptura54_vela",
                "ruptura54_farol", "ruptura54_veu", "ruptura54_arco", "ruptura54_magia", "fere54", "eco54"}) EXTRA.put(m, reg(m));
        // O gesto de cada técnica, de 4 até a última. O Encontro (orun_16) não tem voz: fala com a do que sai dele. Nomes soltos: consultar Powers aqui carregaria as armas cedo demais.
        Object[][] own = {{"aethr", 4, 23}, {"orun", 4, 27}, {"nhar", 4, 24}, {"avesso", 16, 25}};
        for (Object[] o : own) for (int k = (int) o[1]; k <= (int) o[2]; k++) { String m = "poder_" + o[0] + "_" + k; if (!m.equals("poder_orun_16")) EXTRA.put(m, reg(m)); }
    }
    public static SoundEvent extra(String name) { return EXTRA.get(name).get(); }

    /** 0.10.3 (doc 025 §5): vidro e papel. Cada magia tem preparo, saída, contato e dissipação próprios (gen_sounds2.py, MAGIAS). */
    private static final java.util.Map<String, DeferredHolder<SoundEvent, SoundEvent>> SPELLS = new java.util.HashMap<>();
    static {
        for (String m : new String[] {"faisca", "faisca_contato", "prisma_preparo", "prisma_fixa", "prisma_feixe", "prisma_contato", "prisma_dissipa",
                "folha", "folha_corte", "folha_solta", "selo_preparo", "selo_escreve", "selo_arma", "selo_fecha"}) SPELLS.put(m, reg("magia_" + m));
    }
    public static SoundEvent spell(String name) { return SPELLS.get(name).get(); }

    /** Vozes sem palavras (gen_sounds.py): uma frase = um grupo de 2 a 4 sílabas. "_q" sobe no fim (pergunta). */
    public static final String[] VOICES = {"hale", "tess", "tessa", "grave", "media", "aguda", "iven"};

    static {
        for (String v : VOICES) {
            reg("voz_" + v);
            reg("voz_" + v + "_q");
        }
    }

    private static DeferredHolder<SoundEvent, SoundEvent> reg(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(OhmMod.id(name)));
    }

    private OhmSounds() {}

    public static void init(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
