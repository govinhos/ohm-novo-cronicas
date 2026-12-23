package com.ohm.campaign;

import net.minecraft.world.phys.Vec3;

/**
 * Lugares que o mapa conhece (0.9.1). Um lugar só aparece depois que o viajante esteve nele ou foi informado dele: quem
 * decide é o servidor ({@link Atlas}). Só acrescente no fim: o ordinal vai no destino seguido ("l3") e nos saves da 0.9.1.
 */
public enum Place {
    GUILDA(Kind.CASA, Quest.Mark.GUILD, 12), PATIO(Kind.CASA, Quest.Mark.TRAIN, 14), ESTABULO(Kind.CASA, Quest.Mark.STABLE, 10), FORJA(Kind.CASA, Quest.Mark.SMITH, 9),
    BOTICA(Kind.CASA, Quest.Mark.APOTHECARY, 9), TEMPLO(Kind.CASA, Quest.Mark.TEMPLE, 14), PRACA(Kind.PONTO, Quest.Mark.SQUARE, 14), PORTAO(Kind.PONTO, Quest.Mark.GATE, 12),
    MERROW(Kind.PONTO, Quest.Mark.ROAD, 9), CLAREIRA(Kind.PONTO, Quest.Mark.STAR, 18), MIRANTE(Kind.PONTO, Quest.Mark.CAMP, 8), DESTROCO(Kind.PONTO, Quest.Mark.FLAG, 12),
    SUPORTE(Kind.PONTO, Quest.Mark.TRAIN, 6);

    /** Estabelecimento (há alguém ou um serviço) ou ponto de interesse. */
    public enum Kind { CASA, PONTO }

    public final Kind kind;
    public final Quest.Mark mark;
    /** Distância em que o lugar conta como visitado. */
    public final int reach;

    Place(Kind kind, Quest.Mark mark, int reach) { this.kind = kind; this.mark = mark; this.reach = reach; }

    /** Nome no save: não muda, mesmo que o texto na tela mude. */
    public String id() { return "lugar." + name().toLowerCase(java.util.Locale.ROOT); }
    /** Dimensão em que o lugar existe. */
    public net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim() { return Layout.ELDHOLLOW; }
    public String key() { return "ohm.lugar." + name().toLowerCase(java.util.Locale.ROOT); }

    /** Porta ou entrada, no traçado deste mundo; null se ele não tem o lugar. */
    public Vec3 at() {
        double cz = Havenfall.cz();
        boolean walled = Havenfall.walled();
        return switch (this) {
            case GUILDA -> City.door();
            case PATIO -> City.gate();
            case ESTABULO -> City.stable();
            case FORJA -> Havenfall.forge();
            case BOTICA -> walled ? new Vec3(Layout.HAVENFALL_X + VillageBuilder.APO_U + 3.5, Layout.GROUND, cz + VillageBuilder.APO_V + 7.5) : null;
            case TEMPLO -> walled ? new Vec3(Layout.HAVENFALL_X + VillageBuilder.TEMPLE_U - 2, Layout.GROUND, cz + VillageBuilder.TEMPLE_V + 6) : Havenfall.temple();
            case PRACA -> Havenfall.plaza();
            case PORTAO -> new Vec3(Havenfall.gateX() + 2.5, Layout.GROUND, cz + 0.5);
            case MERROW -> walled ? new Vec3(Layout.HAVENFALL_X + 35, Layout.GROUND, cz + 52) : null;
            case CLAREIRA -> Layout.road(Layout.CLEARING_CENTER_X, Layout.GROUND);
            case MIRANTE -> Layout.VERSION >= 9 ? Vec3.atBottomCenterOf(Mirante.camp()) : null;
            case SUPORTE -> City.rack();
            case DESTROCO -> Layout.road(Layout.CRASH_X, Layout.GROUND);
        };
    }
}
