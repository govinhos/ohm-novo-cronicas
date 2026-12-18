package com.ohm.profile;

/**
 * Catálogo de opções do editor e paletas. Tons de pele por povo; demais paletas comuns.
 * Cores em ARGB. Tudo aqui é PROPOSTA visual (docs 26/27), sem efeito em atributos.
 */
public final class Catalog {
    private Catalog() {}

    public static final int[] HEIGHTS_PCT = {-8, -4, 0, 4, 8};
    public static final int[] BUILDS = {0, 1, 2}; // esguio, médio, robusto

    private static final int[] HUMAN_SKIN = {0xFFF2D3BC, 0xFFE6B896, 0xFFD39A72, 0xFFB57650, 0xFF8D5636, 0xFF64391F, 0xFF472414, 0xFFF0C7A6};
    private static final int[] THALARII_SKIN = {0xFFC9D6CF, 0xFF9CB8B0, 0xFF7FA3A6, 0xFF5E8D96, 0xFFD8B79A, 0xFF9A7764, 0xFF6C8C7C, 0xFF4D6E78};
    private static final int[] KETHRAI_SKIN = {0xFFB7B0A6, 0xFF9C948A, 0xFF857B70, 0xFFC4A98E, 0xFF8E7461, 0xFF6E5E55, 0xFFA59E9B, 0xFF5D5552};
    private static final int[] RHYVEN_SKIN = {0xFFCFC39A, 0xFFB3A57A, 0xFF96895E, 0xFFD8B896, 0xFF9C7A55, 0xFF7A6B4A, 0xFFA9B68C, 0xFF6F7D58};
    private static final int[] NHARIS_SKIN = {0xFFD9CCD6, 0xFFBBA7B9, 0xFF9C8AA0, 0xFFE0C2B0, 0xFFA57E77, 0xFF6F5A69, 0xFFC4B1A2, 0xFF52464F};
    private static final int[] TAUREN_SKIN = {0xFF8A6A50, 0xFF6E513B, 0xFF4F3828, 0xFFB79978, 0xFFD8C8B2, 0xFF3A2C24, 0xFF9C8068, 0xFF2A211C};

    public static int[] skins(Race r) {
        return switch (r) {
            case THALARII -> THALARII_SKIN;
            case KETHRAI -> KETHRAI_SKIN;
            case RHYVEN -> RHYVEN_SKIN;
            case NHARIS -> NHARIS_SKIN;
            case TAUREN -> TAUREN_SKIN;
            default -> HUMAN_SKIN;
        };
    }

    public static final int[] EYES = {0xFF3B2A1E, 0xFF2F5B7A, 0xFF4E6B3A, 0xFF7A5A2E, 0xFF6A6A72, 0xFF7E4FA0};
    public static final int[] HAIR_COLORS = {0xFF1E1714, 0xFF3A2519, 0xFF6A3F22, 0xFFA8703E, 0xFFD9B36C, 0xFF8A2E22, 0xFFBFB8AE, 0xFF2E3B44};
    public static final String[] HAIR = {"raspado", "curto", "longo", "rabo", "trancas", "coque"};
    public static final String[] BEARD = {"nenhuma", "curta", "cheia", "trancada"};
    public static final String[] MARKS = {"nenhuma", "cicatriz", "sardas", "pintura"};
    public static final String[] PRESENTATION = {"a", "b", "c"};
    public static final int[] CLOTH = {0xFF5B2A2E, 0xFF2D3D52, 0xFF3D4A2E, 0xFF5A4630, 0xFF3B3340, 0xFF6B6153, 0xFF27303A, 0xFF7A3F1E};
    public static final int[] ACCENT = {0xFFC9A55A, 0xFFB8BEC6, 0xFF9C5A33, 0xFF6F8F6A, 0xFF8C6BB0, 0xFFD9CDB4};
    public static final String[] CLOAK = {"sem", "manto", "capuz"};

    public static final String[] ORIGINS = {"vareth", "skaldheim", "myrval", "velmora", "drakhar", "liria", "nharvoss"};
    public static final String[] BACKGROUNDS = {"mercenario", "estudioso", "exilado", "artesao", "peregrino", "explorador"};
    public static final String[] PREDISPOSITIONS = {"aethr", "orun", "nhar", "indefinida"};
    public static final String[] MOTIVATIONS = {"recomeco", "divida", "busca", "promessa", "fuga", "curiosidade"};

    public static int featureCount(Race r) {
        return switch (r.feature) {
            case LONG_EARS, ANIMAL_EARS_TAIL, HORNS_SNOUT, MINERAL, BRANCHES, GILLS_FINS, ABYSSAL_PLATES -> 3;
            default -> 1;
        };
    }

    public static int optionCount(int idx, Race race) {
        return switch (idx) {
            case OhmProfile.PRESENTATION -> PRESENTATION.length;
            case OhmProfile.RACE -> Race.values().length;
            case OhmProfile.HEIGHT -> HEIGHTS_PCT.length;
            case OhmProfile.BUILD -> BUILDS.length;
            case OhmProfile.SKIN -> skins(race).length;
            case OhmProfile.EYES -> EYES.length;
            case OhmProfile.HAIR -> HAIR.length;
            case OhmProfile.HAIR_COLOR -> HAIR_COLORS.length;
            case OhmProfile.BEARD -> BEARD.length;
            case OhmProfile.MARKS -> MARKS.length;
            case OhmProfile.CLOTH -> CLOTH.length;
            case OhmProfile.ACCENT -> ACCENT.length;
            case OhmProfile.ORIGIN -> ORIGINS.length;
            case OhmProfile.BACKGROUND -> BACKGROUNDS.length;
            case OhmProfile.PREDISPOSITION -> PREDISPOSITIONS.length;
            case OhmProfile.MOTIVATION -> MOTIVATIONS.length;
            case OhmProfile.FEATURE -> featureCount(race);
            case OhmProfile.CLOAK -> CLOAK.length;
            default -> 1;
        };
    }

    /** Escala vertical final (povo × faixa de altura). */
    public static float heightScale(OhmProfile p) {
        return p.race().height * (1f + HEIGHTS_PCT[Math.floorMod(p.get(OhmProfile.HEIGHT), HEIGHTS_PCT.length)] / 100f);
    }

    public static float widthScale(OhmProfile p) {
        float b = switch (Math.floorMod(p.get(OhmProfile.BUILD), 3)) {
            case 0 -> 0.92f;
            case 2 -> 1.08f;
            default -> 1f;
        };
        return p.race().width * b;
    }
}
