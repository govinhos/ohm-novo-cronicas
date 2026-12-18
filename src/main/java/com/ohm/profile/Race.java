package com.ohm.profile;

/**
 * Os onze povos do catálogo de trabalho (doc 01/26). Proporções visuais limitadas a ±26%
 * de altura e sem alterar a caixa de colisão (doc 26: não usar escala visual enganosa;
 * faixas maiores dependem de prova de hitbox/câmera). Traços anatômicos são PROPOSTA.
 */
public enum Race {
    //         id           altura largura cabeça  braço  traço
    HUMANO("humano", 1.00f, 1.00f, 1.00f, Feature.NONE),
    SYLVARI("sylvari", 1.06f, 0.90f, 0.96f, Feature.LONG_EARS),
    DURNAI("durnai", 0.84f, 1.18f, 1.06f, Feature.DURNAI_BROW),
    MIRI("miri", 0.74f, 0.92f, 1.20f, Feature.ROUND_EARS),
    KHARUN("kharun", 1.05f, 1.14f, 1.00f, Feature.TUSKS),
    TAUREN("tauren", 1.12f, 1.18f, 1.06f, Feature.HORNS_SNOUT),
    VEYRI("veyri", 0.98f, 0.95f, 1.00f, Feature.ANIMAL_EARS_TAIL),
    NHARIS("nharis", 1.03f, 1.00f, 1.00f, Feature.ABYSSAL_PLATES),
    THALARII("thalarii", 1.02f, 0.95f, 1.00f, Feature.GILLS_FINS),
    KETHRAI("kethrai", 1.00f, 1.06f, 1.00f, Feature.MINERAL),
    RHYVEN("rhyven", 1.04f, 0.94f, 1.00f, Feature.BRANCHES);

    public enum Feature { NONE, LONG_EARS, DURNAI_BROW, ROUND_EARS, TUSKS, HORNS_SNOUT, ANIMAL_EARS_TAIL, ABYSSAL_PLATES, GILLS_FINS, MINERAL, BRANCHES }

    public final String id;
    public final float height, width, head;
    public final Feature feature;

    Race(String id, float height, float width, float head, Feature feature) {
        this.id = id;
        this.height = height;
        this.width = width;
        this.head = head;
        this.feature = feature;
    }

    public String key() {
        return "ohm.povo." + id;
    }
}
