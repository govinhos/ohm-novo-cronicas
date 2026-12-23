package com.ohm.client.creation;

import com.ohm.profile.Catalog;
import com.ohm.profile.OhmProfile;
import com.ohm.profile.Race;
import net.minecraft.util.RandomSource;

/**
 * Regras de edição da aparência que a criação na carroça e a aba Corpo da Arena dividem (0.9.8): nome de cada campo, texto e
 * cor do valor, passo para o lado e sorteio. Cada tela guarda só o próprio desenho.
 */
public final class Looks {
    private static final String[] FIELD = {"apresentacao", "povo", "altura", "compleicao", "pele", "olhos", "cabelo", "cor_cabelo", "barba", "marcas",
            "roupa", "detalhe", "origem", "antecedente", "predisposicao", "motivacao", "traco", "manto"};

    private Looks() {}

    public static String fieldKey(int idx) { return "ohm.criacao.campo." + FIELD[idx]; }

    /** Cor do valor escolhido, ou 0 quando o campo não é de cor. */
    public static int swatch(OhmProfile p, int idx) {
        int v = p.get(idx);
        int[] of = switch (idx) {
            case OhmProfile.SKIN -> Catalog.skins(p.race());
            case OhmProfile.EYES -> Catalog.EYES;
            case OhmProfile.HAIR_COLOR -> Catalog.HAIR_COLORS;
            case OhmProfile.CLOTH -> Catalog.CLOTH;
            case OhmProfile.ACCENT -> Catalog.ACCENT;
            default -> null;
        };
        return of == null ? 0 : of[Math.floorMod(v, of.length)];
    }

    public static String valueKey(int idx, int v, Race race) {
        return switch (idx) {
            case OhmProfile.RACE -> "ohm.povo." + Race.values()[v].id;
            case OhmProfile.HEIGHT -> "ohm.opt.altura." + v;
            case OhmProfile.BUILD -> "ohm.opt.compleicao." + v;
            case OhmProfile.HAIR -> "ohm.opt.cabelo." + Catalog.HAIR[v];
            case OhmProfile.BEARD -> "ohm.opt.barba." + Catalog.BEARD[v];
            case OhmProfile.MARKS -> "ohm.opt.marcas." + Catalog.MARKS[v];
            case OhmProfile.PRESENTATION -> "ohm.opt.apresentacao." + Catalog.PRESENTATION[v];
            case OhmProfile.CLOAK -> "ohm.opt.manto." + Catalog.CLOAK[v];
            case OhmProfile.ORIGIN -> "ohm.origem." + Catalog.ORIGINS[v];
            case OhmProfile.BACKGROUND -> "ohm.antecedente." + Catalog.BACKGROUNDS[v];
            case OhmProfile.PREDISPOSITION -> "ohm.predisposicao." + Catalog.PREDISPOSITIONS[v];
            case OhmProfile.MOTIVATION -> "ohm.motivacao." + Catalog.MOTIVATIONS[v];
            case OhmProfile.FEATURE -> "ohm.traco." + race.feature.name().toLowerCase(java.util.Locale.ROOT) + "." + v;
            default -> "ohm.opt." + v;
        };
    }

    /** Valor seguinte ou anterior, dando a volta. */
    public static OhmProfile step(OhmProfile p, int idx, int dir) {
        return pick(p, idx, Math.floorMod(p.get(idx) + dir, Catalog.optionCount(idx, p.race())));
    }

    /** Trocar de povo recomeça o traço e o tom de pele, que têm listas próprias em cada povo. */
    public static OhmProfile pick(OhmProfile p, int idx, int value) {
        OhmProfile n = p.with(idx, value);
        return idx == OhmProfile.RACE ? n.with(OhmProfile.FEATURE, 0).with(OhmProfile.SKIN, 0) : n;
    }

    private static boolean past(int idx) {
        return idx == OhmProfile.ORIGIN || idx == OhmProfile.BACKGROUND || idx == OhmProfile.PREDISPOSITION || idx == OhmProfile.MOTIVATION;
    }

    /** Sorteia o corpo (com o povo) ou, com {@code past}, só o passado. */
    public static OhmProfile random(OhmProfile p, RandomSource rnd, boolean past) {
        Race race = past ? p.race() : Race.values()[rnd.nextInt(Race.values().length)];
        OhmProfile n = p.with(OhmProfile.RACE, race.ordinal());
        for (int i = 0; i < OhmProfile.SIZE; i++)
            if (i != OhmProfile.RACE && past(i) == past) n = n.with(i, rnd.nextInt(Math.max(1, Catalog.optionCount(i, race))));
        return n;
    }
}
