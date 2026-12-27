package com.ohm.client.render;

import com.ohm.combat.Arms;

/**
 * 0.10.4 (doc 026, Arsenal): a matéria de cada arma no ar. Uma linha por arma; o jeito de desenhar é do {@link Kind}.
 * Azul e vermelho são só dos inimigos.
 *
 * @param core corpo da fita
 * @param edge fio aceso
 * @param dust véu e estilhaço
 * @param root onde a fita nasce na arma, em blocos da mão
 * @param tip  onde ela acaba: a ponta que se vê
 * @param life ticks que a fita demora para sumir
 * @param raw  arma de treino: matéria sem luz própria
 */
record WeaponLook(Kind kind, int core, int edge, int dust, double root, double tip, float life, boolean raw) {
    enum Kind { FIO, FIBRA, HASTE, PAR, PEDRA, VIDRO, HORIZONTE, VIGIA, LAJE, COBRE, REBITE, CRISTAL, PAPEL, LATAO, ARCO }

    /** Massa de colossal (também as de treino): a fita dela é a que mais demora. */
    boolean great() { return life >= 11; }

    private static final int IVORY = 0xF8F0DE, VIOLET = 0xB79AF0, STRAW = 0xE2CFA4, IRON = 0xB9B4AC, ROPE = 0xC2A878;
    private static final WeaponLook BARE = new WeaponLook(Kind.FIBRA, STRAW, IVORY, ROPE, 0.4, 0.95, 5, true);

    static WeaponLook of(Arms.Profile arm) {
        if (arm == null) return BARE;
        return switch (arm.id()) {
            case "espada" -> new WeaponLook(Kind.FIO, VIOLET, IVORY, 0x7E64C8, 0.42, 0.98, 6, false);
            case "espada_treino" -> new WeaponLook(Kind.FIBRA, STRAW, 0xF2E4C2, ROPE, 0.42, 0.95, 5, true);
            case "lanca" -> new WeaponLook(Kind.HASTE, 0xDED4B8, IVORY, 0xA89878, 1.1, 1.95, 6, false);
            case "dentes_vau" -> new WeaponLook(Kind.PAR, 0xE8E0C8, IVORY, VIOLET, 0.3, 0.8, 4, false);
            case "decima_batida" -> new WeaponLook(Kind.PEDRA, 0xB89A78, 0xE8CFA4, 0x6E5C4C, 1.05, 1.9, 8, false);
            case "farol_submerso" -> new WeaponLook(Kind.VIDRO, 0xE9F0DC, 0xFFFFFF, 0xCDB98A, 1.1, 2.1, 7, false);
            case "horizonte_partido" -> new WeaponLook(Kind.HORIZONTE, 0xC496F0, IVORY, 0x7A56B8, 0.75, 1.7, 9, false);
            case "sabre_veu" -> new WeaponLook(Kind.FIO, 0xAEB9D6, IVORY, 0x4A4670, 0.6, 1.65, 6, false);
            case "fio_vigilia" -> new WeaponLook(Kind.VIGIA, 0xFFE7B0, 0xFFF8E4, 0xC9A45E, 0.55, 1.6, 6, false);
            case "costela_acude" -> new WeaponLook(Kind.LAJE, 0xD9CDB0, 0xF2EAD6, 0x8D8168, 0.75, 2.0, 8, false);
            case "lua_cobre" -> new WeaponLook(Kind.COBRE, 0xC98560, 0xF4C8A0, 0x7F4A34, 1.1, 1.75, 8, false);
            case "punhos_fundidor" -> new WeaponLook(Kind.REBITE, 0xD8A070, 0xFFE2B8, 0x7C5238, 0.0, 0.42, 5, false);
            case "adagas_treino" -> new WeaponLook(Kind.PAR, STRAW, 0xEADCB8, ROPE, 0.3, 0.8, 4, true);
            case "malho_treino" -> new WeaponLook(Kind.PEDRA, ROPE, STRAW, 0x7A6A54, 1.0, 1.85, 11, true);
            case "foice_alta_treino" -> new WeaponLook(Kind.COBRE, IRON, STRAW, ROPE, 0.9, 1.7, 11, true);
            case "martelo_pratica" -> new WeaponLook(Kind.PEDRA, ROPE, STRAW, 0x7A6A54, 1.05, 1.9, 7, true);
            case "montante_treino" -> new WeaponLook(Kind.LAJE, IRON, STRAW, 0x7C766C, 0.75, 2.0, 7, true);
            case "lamina_treino" -> new WeaponLook(Kind.HORIZONTE, STRAW, 0xF2E4C2, ROPE, 0.75, 1.7, 7, true);
            case "foice_treino" -> new WeaponLook(Kind.COBRE, IRON, STRAW, ROPE, 1.1, 1.75, 7, true);
            case "manoplas_treino" -> new WeaponLook(Kind.REBITE, ROPE, STRAW, 0x6E5C48, 0.0, 0.40, 4, true);
            case "cajado_vidro" -> new WeaponLook(Kind.CRISTAL, VIOLET, 0xFFFFFF, 0xDCCBFF, 0.75, 1.25, 7, false);
            case "grimorio_margens" -> new WeaponLook(Kind.PAPEL, 0xEFE3C6, IVORY, 0x3A2A66, 0.05, 0.5, 7, false);
            case "foco_lanterna" -> new WeaponLook(Kind.LATAO, 0xE6D3A0, 0xFFF0C4, 0xA07C40, 0.05, 0.55, 7, false);
            case "arco_mata" -> new WeaponLook(Kind.ARCO, 0xCDB98C, IVORY, 0x7D8F5A, 0.1, 0.5, 5, false);
            // colossais: a mesma matéria, medida no modelo maior
            case "decima_batida_colossal" -> new WeaponLook(Kind.PEDRA, 0xB89A78, 0xE8CFA4, 0x5E4E42, 1.0, 1.85, 11, false);
            case "costela_acude_colossal" -> new WeaponLook(Kind.LAJE, 0xD9CDB0, 0xF2EAD6, 0x7A705A, 0.6, 2.2, 11, false);
            case "lua_cobre_colossal" -> new WeaponLook(Kind.COBRE, 0xC98560, 0xF4C8A0, 0x6E3E2C, 0.9, 1.7, 11, false);
            default -> BARE;
        };
    }
}
