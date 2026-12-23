package com.ohm.campaign;

import net.minecraft.nbt.CompoundTag;

/**
 * Guia da Lanterna (0.9.0, doc 019 §Guia): quais páginas existem e quando se abrem. A regra fica fora da tela para o
 * ponto dourado da HUD e a lista de páginas nunca discordarem. Página fechada não aparece nem pelo nome.
 */
public final class Guide {
    /** Só acrescente no fim: o ordinal é gravado nas páginas lidas. */
    public enum Page {
        CONTROLES, COMBATE, ATAQUES, EQUIPAMENTOS, POCOES, MAESTRIAS, HABILIDADES, MONTARIA, EXPLORACAO, CRIATURAS, APOIO, MAPA, ARMAS;
        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
        /** Esta página tem exercício no pátio? */
        public boolean practice() { return this == APOIO || this == COMBATE || this == ATAQUES || this == HABILIDADES; }
    }

    private Guide() {}

    public static boolean open(Page p, JourneyData d, int tutorial, CompoundTag guild) {
        int q1 = guild.getInt(Guild.Q1), q2 = guild.getInt(Guild.Q2);
        return switch (p) {
            case CONTROLES, EXPLORACAO, MAPA -> d.stage() >= JourneyData.FREE;
            case COMBATE, EQUIPAMENTOS -> d.has(JourneyData.F_GOT_SWORD);
            case ATAQUES -> (tutorial & (com.ohm.combat.Lesson.BLUE_SEEN | com.ohm.combat.Lesson.RED_SEEN | com.ohm.combat.Lesson.AMBER_SEEN)) != 0;
            case POCOES -> d.has(JourneyData.F_TALKED_TESSA);
            case APOIO -> (tutorial & com.ohm.combat.Lesson.SUPPORT_SEEN) != 0 || guild.getInt(Guild.SUPPORT) != 0;
            case MAESTRIAS -> q1 >= 4;
            case HABILIDADES -> q2 >= 2;
            case MONTARIA -> guild.getBoolean(Guild.HALE);
            case ARMAS -> guild.getBoolean("criador"); // 0.10.0: as oito armas ainda só existem na Arena
            case CRIATURAS -> guild.getBoolean("bestiario") || d.crawlerResolved();
        };
    }

    public static boolean fresh(JourneyData d, int tutorial, CompoundTag guild) {
        for (Page p : Page.values()) if ((guild.getInt("lidas") & 1 << p.ordinal()) == 0 && open(p, d, tutorial, guild)) return true;
        return false;
    }
}
