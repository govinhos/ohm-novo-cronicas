package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import com.ohm.combat.Sample;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/**
 * 0.10.15 · o corte como pincelada, no lugar das cascas de luz somadas. Três matérias, cada uma com um trabalho: a tinta escura dá o volume e a
 * direção, o risco aceso existe só onde a lâmina corre depressa, e a terra ou o pó só aparece onde a arma passou rente ao chão. A largura sai
 * da velocidade da ponta ({@link Blades.Path#brush}); a borda e o fim saem da textura (cerda, cerda_larga, fio_quente em tools/gen_fx.py).
 * Raridade acrescenta riscos finos separados, nunca outra camada de brilho por cima da primeira.
 */
final class Ink {
    private Ink() {}

    /** Quantos ticks a cauda dura: some antes do golpe seguinte. */
    static float tail(Vfx.Cut c, boolean art) {
        float own = com.ohm.client.render.Impact.tail(c.clip(), c.step());
        return own > 0 ? own * (art ? 1.25f : 1) : old(c, art);
    }
    private static float old(Vfx.Cut c, boolean art) { return (c.great() ? 6.5f : 4.4f) * (art ? 1.25f : 1); }

    /** A cor da arma quase toda bebida pelo escuro. */
    static int ink(int rgb) { return ((rgb >> 16 & 255) * 34 / 100 + 10) << 16 | ((rgb >> 8 & 255) * 28 / 100 + 7) << 8 | (rgb & 255) * 32 / 100 + 10; }

    private static boolean in(String step, String... of) { for (String s : of) if (s.equals(step)) return true; return false; }

    static void cut(Stage s, Blades.Path p, Vfx.Cut c, float life, boolean art) {
        String step = c.step().equals("ruptura") ? "carregado" : c.step(); // 0.10.54: a fita é a da carga cheia; o que é só da ruptura está em BreachScenes
        int rank = Sample.rank(c.clip()), n = c.great() ? 44 : 32;
        boolean last = art || in(step, "5", "arremate", "mergulho", "final"), big = last || in(step, "4", "carregado", "queda", "lanca", "ar2", "ar4", "ar5");
        boolean stab = c.style().equals("HASTE") || c.style().equals("VIDRO") ? !step.equals("4") : step.equals("aparo") && !c.style().equals("HORIZONTE");
        boolean own = com.ohm.client.render.Impact.tail(c.clip(), step) > 0;
        if (own) {
            if (c.clip().startsWith("espada_viagem")) road(s, p, c, life, step, big); else if (c.clip().startsWith("fio_vigilia")) candle(s, p, c, life, step, big); else if (c.clip().startsWith("farol_submerso")) beacon(s, p, c, life, step, big); else if (c.clip().startsWith("sabre_veu")) shroud(s, p, c, life, step, big);
            else if (c.style().equals("PEDRA")) maul(s, p, c, life, step, big); else if (c.style().equals("LAJE")) slab(s, p, c, life, step, big); else if (c.style().equals("HORIZONTE")) horizon(s, p, c, life, step, big); else if (c.style().equals("HASTE")) pierce(s, p, c, life, step, big, stab); else if (c.style().equals("REBITE")) forge(s, p, c, life, step, big); else if (c.style().equals("PAR")) stitch(s, p, c, life, step, big); else reap(s, p, c, life, step, big);
            if (big) s.light(c.style().equals("PEDRA") ? 0xE39A5E : c.edge(), 4, 5, 3);
            return; // rastro de um a três ticks: raridade aqui é forma, não outra faixa por cima
        }
        if (c.style().equals("PEDRA")) stone(s, p, c, life, n, step, big);
        else {
            boolean moon = c.great() && c.style().equals("COBRE");
            double ref = c.great() ? 1.5 : 1.0, lo = moon ? 0.18 : big ? 0.26 : 0.40, bow = moon ? 0.34 : 0.14;
            s.sheet("cerda", Mode.VOID, ink(c.dust()), life, 0.6f, n, 5, 1, 0, p.brush(lo, 1.03, ref, bow, 0.15, 0));
            s.sheet("cerda", Mode.BODY, c.core(), life, 0.45f, n, 3, 1, 0, p.brush(0.74, 1.02, ref, bow * 0.5, 0, 0.25)); // a cor da arma, só junto do fio
            s.sheet("fio_quente", Mode.GLOW, c.edge(), life, 0.55f, n, 2, 1, 0, p.vein(1.0, moon ? 0.20 : 0.13, ref, 0, 0));
            if (big) {
                s.sheet("cerda", Mode.VOID, ink(c.dust()), life, 0.45f, n, 4, 1, 0, p.brush(0.66, 0.98, ref, -bow, moon ? 1.3 : 0.8, 1.3)); // o que se solta e segue
                s.sheet("dobra", Mode.WARP, 0xFFFFFF, life, 0.6f, n, 3, 2, 0, p.brush(0.3, 1.18, ref, bow, 0.5, 0.4));
            }
            if (p.low && (c.great() || big)) s.sheet("coroa", Mode.BODY, Soil.dust(p.origin), life, 0.55f, n, 3, 2, 0, p.skirt(moon ? 0.7 : 0.5, 1.2, 0.5)); // só sobe onde a lâmina passa baixa
            if (stab && !c.left()) lance(s, c, big, rank);
            signature(s, p, c, life, n, ref, big);
        }
        for (int i = 0; i < rank - 1; i++) // rara: um risco solto; épica: dois. Finos, atrasados e longe um do outro
            s.sheet("fio_quente", i == 0 ? Mode.GLOW : Mode.BODY, i == 0 ? c.core() : c.edge(), life, 0.5f, n, 1, 1, 0, p.vein(0.70 - 0.22 * i, 0.07, c.great() ? 1.5 : 1.0, 0.9 + 0.9 * i, 0.35 + 0.35 * i));
        if (rank >= 2 && big) s.light(c.edge(), 2 + rank, 4 + rank, 4);
    }

    /**
     * Marreta Colossal (0.10.18): curto e pesado. O que se vê é o ar que a cabeça empurra: uma mancha rasgada que engorda onde ela corre, a dobra logo
     * à frente e um fio de cobre quente só na borda. O chão responde para o lado do golpe, e nada disso existe onde a arma anda devagar.
     */
    private static void maul(Stage s, Blades.Path p, Vfx.Cut c, float life, String step, boolean big) {
        int n = 40, copper = 0xE08A4A;
        double fat = big ? 0.66 : 0.46, ref = 1.25;
        s.sheet("cerda_larga", Mode.VOID, ink(c.dust()), life, 0.5f, n, 6, 1, 0, p.brush(0.40, 1.10, ref, fat, 0.05, 0));
        s.sheet("cerda_larga", Mode.BODY, c.dust(), life, 0.4f, n, 4, 1, 0, p.brush(0.70, 1.05, ref, -fat * 0.7, 0.35, 0.45));
        s.sheet("fio_quente", Mode.GLOW, copper, life, 0.35f, n, 2, 1, 0, p.vein(1.02, 0.16, 1.7, 0, 0)); // a face de cima, e só no trecho rápido
        if (big) s.sheet("fio_quente", Mode.BODY, 0xB4602C, life, 0.35f, n, 2, 1, 0, p.vein(0.74, 0.12, 1.7, 0.3, 0)); // a outra aresta da cabeça
        if (s.has(1)) s.sheet("dobra", Mode.WARP, 0xFFFFFF, life, 0.5f, n, 4, 2, 0, p.brush(0.45, big ? 1.40 : 1.25, ref, fat, 0.3, 0)); // o ar que não coube na frente
        if (p.low) s.sheet("coroa", Mode.BODY, Soil.dust(p.origin), life + 4, 0.6f, n, 3, 2, 0, p.skirt(big ? 0.85 : 0.55, 0.9, 0.2));
        if (p.low && in(step, "3", "lanca", "carregado", "arremate")) s.jet(Stage.chunks(p.origin, big ? 10 : 7).ring(1.2).speed(2, 4.5f));
    }

    /**
     * Foice Colossal (0.10.18): crescentes finos. A borda de fora corre à frente do cabo, como a curva da lâmina ({@link Blades.Path#hook}); prata no
     * fio, cobre por dentro, uma pincelada escura que diz a direção. Quem volta ou fecha deixa um segundo corte, separado do primeiro.
     */
    private static void reap(Stage s, Blades.Path p, Vfx.Cut c, float life, String step, boolean big) {
        int n = 44, silver = 0xEEF2F6, copper = 0xD98A5A;
        double ref = 1.4;
        p.hook = 0.42;
        s.sheet("cerda", Mode.VOID, ink(c.dust()), life, 0.5f, n, 4, 1, 0, p.brush(big ? 0.46 : 0.58, 1.02, ref, 0.24, 0.05, 0));
        s.sheet("cerda", Mode.BODY, copper, life, 0.4f, n, 3, 1, 0, p.brush(0.84, 1.00, ref, 0.10, 0, 0.12));
        s.sheet("fio_quente", Mode.GLOW, silver, life, 0.45f, n, 2, 1, 0, p.vein(1.02, 0.13, ref, 0, 0));
        if (s.has(1) && (big || in(step, "2", "3", "ar2", "ar3", "esquiva"))) // o corte da volta: mais fino, mais perto do cabo e atrasado
            s.sheet("fio_quente", Mode.BODY, copper, life + 1, 0.4f, n, 1, 1, 0, p.vein(0.72, 0.10, ref, 0.8, 0.25)).sheet("cerda", Mode.VOID, ink(c.dust()), life + 1, 0.4f, n, 3, 1, 0, p.brush(0.62, 0.80, ref, -0.18, 0.4, 0.9));
        if (big && s.has(1)) s.sheet("dobra", Mode.WARP, 0xFFFFFF, life, 0.5f, n, 3, 2, 0, p.brush(0.5, 1.16, ref, 0.24, 0.3, 0.1));
        if (p.low && in(step, "3", "corrida", "baixo", "pouso", "carregado")) s.sheet("coroa", Mode.BODY, Soil.dust(p.origin), life + 3, 0.55f, n, 3, 2, 0, p.skirt(0.55, 1.1, 0.3));
    }

    /**
     * Espada Grande Colossal (0.10.21): uma chapa, não um fio. A mancha é larga, cheia e de borda reta; duas linhas correm paralelas, a do corte clara e a
     * das costas apagada, e entre elas se vê a largura da folha. Rente ao chão ela abre um sulco comprido; no golpe grande o ar fica atrás dela, em bloco.
     */
    private static void slab(Stage s, Blades.Path p, Vfx.Cut c, float life, String step, boolean big) {
        int n = 42;
        boolean heavy = big || in(step, "3", "ar3", "pouso");
        double lo = heavy ? 0.34 : 0.46, ref = 1.3;
        s.sheet("cerda_larga", Mode.VOID, ink(c.dust()), life, 0.55f, n, 5, 1, 0, p.brush(lo, 1.04, ref, 0.05, 0, 0));
        s.sheet("cerda_larga", Mode.BODY, c.dust(), life, 0.4f, n, 4, 1, 0, p.brush(lo + 0.12, 0.96, ref, 0.04, 0.12, 0.30));
        s.sheet("fio_quente", Mode.GLOW, c.edge(), life, 0.4f, n, 2, 1, 0, p.vein(1.02, 0.14, 1.5, 0, 0));
        s.sheet("fio_quente", Mode.BODY, c.core(), life, 0.35f, n, 1, 1, 0, p.vein(lo + 0.02, 0.10, 1.5, 0.15, 0));
        if (heavy && s.has(1)) s.sheet("dobra", Mode.WARP, 0xFFFFFF, life + 1, 0.5f, n, 4, 2, 0, p.brush(lo, 1.12, ref, -0.10, 0.6, 0.7));
        if (p.low) s.sheet("coroa", Mode.BODY, Soil.dust(p.origin), life + 5, 0.6f, n, 3, 2, 0, p.skirt(heavy ? 0.75 : 0.55, 1.25, 0.15));
        if (p.low && in(step, "1", "corrida", "lanca", "carregado", "arremate", "baixo")) s.jet(Stage.chunks(p.origin, heavy ? 9 : 5).ring(1.3).speed(1.6f, 3.8f));
        signature(s, p, c, life, n, ref, big); // a água do açude, só no golpe grande e rasteiro
    }

    /**
     * Horizonte Partido (0.10.22): quase nada de tinta e um fio só; o que conta é a linha que fica no ar, na altura e na inclinação daquele corte, até o golpe
     * seguinte nascer do outro lado dela. Quem fecha a deixa partida: metade num nível, metade no outro.
     */
    private static void horizon(Stage s, Blades.Path p, Vfx.Cut c, float life, String step, boolean big) {
        int n = 40;
        double ref = 1.2;
        s.sheet("cerda", Mode.VOID, 0x1E1638, life, 0.5f, n, 4, 1, 0, p.brush(big ? 0.52 : 0.66, 1.02, ref, 0.08, 0, 0));
        s.sheet("fio_quente", Mode.GLOW, c.edge(), life, 0.45f, n, 1, 1, 0, p.vein(1.02, 0.10, ref, 0, 0));
        if (big && s.has(1)) s.sheet("dobra", Mode.WARP, 0xFFFFFF, life, 0.5f, n, 3, 2, 0, p.brush(0.6, 1.12, ref, 0.08, 0.2, 0));
        if (p.low && in(step, "baixo", "pouso", "3", "lanca")) s.sheet("coroa", Mode.BODY, Soil.dust(p.origin), life + 3, 0.45f, n, 2, 2, 0, p.skirt(0.35, 1.0, 0.2));
        var level = Minecraft.getInstance().level;
        var me = level == null ? null : level.getEntity(c.who());
        if (me == null || in(step, "final", "mergulho", "pouso")) return; // a queda não deixa horizonte: ela o atravessa
        double high = switch (step) { case "2", "ar1" -> 1.35; case "3", "ar3" -> 1.15; case "baixo", "esquiva" -> 0.55; case "ar2" -> 0.95; case "4" -> 1.2; default -> 1.05; };
        double tilt = switch (step) { case "3", "ar3", "aparo" -> 0.42; case "2" -> -0.10; case "esquiva" -> -0.14; case "lanca" -> 2.6; default -> 0.05; };
        Vec3 d = Geo.flat(com.ohm.client.Focus.facing(me)), side = Geo.side(d).add(0, tilt, 0).normalize(), at = new Vec3(0, high, 0);
        double wide = big ? 1.45 : 1.15, r = big ? 2.0 : 1.75, gap = big ? 0.13 : 0;
        float stay = big ? 15 : 11, wait = in(step, "5") ? 3 : 2;
        for (int h = big ? -1 : 0; h <= (big ? 1 : 0); h += 2) { // inteira no golpe comum; partida em dois níveis no que fecha
            Vec3 half = at.add(0, h * gap, 0);
            double a = h <= 0 ? -wide : 0.02, b = h < 0 ? -0.02 : wide;
            s.sheet("cerda", Mode.VOID, 0x1E1638, stay + 2, 0.5f, 26, 2, 1, wait, Geo.arc(half, d, side, r, 0.17, a, b, 3, 0));
            s.sheet("fio_quente", Mode.GLOW, h > 0 ? c.core() : c.edge(), stay, 0.5f, 26, 1, 1, wait + 0.5f, Geo.arc(half, d, side, r + 0.02, 0.055, a, b, 3, 0));
        }
    }

    /**
     * Lança de Patrulha (0.10.24): nada de leque. A ponta deixa um risco fino e uma sombra estreita; o ar se fecha num cone à frente dela, em dois anéis que
     * encolhem, e a direção segue a altura de cada estocada. Só a varrida do quarto golpe tem corpo de corte.
     */
    private static void pierce(Stage s, Blades.Path p, Vfx.Cut c, float life, String step, boolean big, boolean stab) {
        int n = 34;
        s.sheet("cerda", Mode.VOID, ink(c.dust()), life, 0.5f, n, 4, 1, 0, p.brush(stab ? 0.82 : 0.55, 1.02, 1.1, 0.06, 0, 0));
        s.sheet("fio_quente", Mode.GLOW, c.edge(), life, 0.45f, n, 2, 1, 0, p.vein(1.0, stab ? 0.09 : 0.13, 1.1, 0, 0));
        if (!stab) {
            s.sheet("fio_quente", Mode.BODY, c.core(), life + 1, 0.4f, n, 1, 1, 0, p.vein(0.66, 0.08, 1.1, 0.7, 0.2)); // a madeira da haste, atrás do ferro
            if (p.low) s.sheet("coroa", Mode.BODY, Soil.dust(p.origin), life + 3, 0.5f, n, 3, 2, 0, p.skirt(0.45, 1.0, 0.3));
            return;
        }
        Vec3 d = bearing(c, switch (step) { case "ar2", "lanca" -> 1.4; case "ar3" -> -0.8; case "baixo" -> -0.25; case "final", "mergulho", "pouso" -> -2.2; default -> 0; }), chest = new Vec3(0, 1.15, 0);
        if (d == null) return;
        double len = big ? 2.7 : 2.0, r = big ? 0.62 : 0.42;
        s.sheet("cerda", Mode.VOID, ink(c.dust()), 6, 0.35f, 18, 3, 1, 1, Geo.blade(chest.add(d.scale(0.9)), d, Geo.side(d), len, 0.24, 2));
        s.sheet("fio_quente", Mode.GLOW, c.edge(), 5, 0.35f, 18, 2, 1, 1, Geo.blade(chest.add(d.scale(1.1)), d, Geo.UP, len, 0.09, 2));
        for (int i = 0; i < (big ? 3 : 2); i++) // o ar comprimido: anéis que se fecham sobre a ponta, o último mais à frente e menor
            s.sheet("onda", i == 0 && s.has(1) ? Mode.WARP : Mode.BODY, i == 0 ? 0xFFFFFF : c.core(), 5 + i, 0.35f, 24, 2, 2, 1 + 0.7f * i, Geo.gate(chest.add(d.scale(1.5 + 0.65 * i)), d, r * (1 - 0.25 * i), 0.10, 0.16, 4));
        if (p.low && big) s.sheet("coroa", Mode.BODY, Soil.dust(p.origin), 9, 0.45f, 20, 2, 2, 1, Geo.lane(new Vec3(0, 0.05, 0), Geo.flat(d), 2.2, 0.35, 3, 0)); // o passo que levou a estocada
    }

    /**
     * Punhos do Fundidor (0.10.24): curto, quente e perto do corpo. A mancha cobre o antebraço, a brasa corre só nos nós dos dedos, e cada soco abre um anel
     * na mão que bateu, virado para onde ele foi: à frente, de lado no gancho, para cima no golpe que sobe.
     */
    private static void forge(Stage s, Blades.Path p, Vfx.Cut c, float life, String step, boolean big) {
        int n = 26, ember = 0xFF9A4A;
        s.sheet("cerda_larga", Mode.VOID, 0x2A140C, life, 0.5f, n, 4, 1, 0, p.brush(-0.35, 1.05, 0.8, big ? 0.22 : 0.13, 0.05, 0));
        s.sheet("fio_quente", Mode.GLOW, ember, life, 0.45f, n, 2, 1, 0, p.vein(1.0, big ? 0.17 : 0.11, 0.8, 0, 0));
        if (big) s.sheet("fio_quente", Mode.BODY, 0xC2461E, life + 1, 0.4f, n, 1, 1, 0, p.vein(0.55, 0.10, 0.8, 0.5, 0.2));
        Vec3 d = bearing(c, switch (step) { case "lanca", "ar4" -> 2.2; case "baixo" -> 0.9; case "ar2" -> -0.35; case "4", "arremate" -> -0.5; case "final", "mergulho", "pouso" -> -2.2; default -> 0; });
        if (d == null) return;
        Vec3 side = Geo.side(d), hand = new Vec3(0, step.equals("3") || step.equals("ar3") ? 1.45 : 1.2, 0).add(d.scale(0.95)).add(side.scale(c.left() ? -0.20 : 0.20));
        Vec3 go = step.equals("3") || step.equals("ar3") ? d.scale(0.35).add(side.scale(c.left() ? 1 : -1)).normalize() : d; // o gancho atravessa
        s.sheet("coroa", Mode.GLOW, ember, 5, 0.3f, 20, 2, 2, 1, Geo.gate(hand, go, 0.08, big ? 0.62 : 0.34, big ? 0.20 : 0.13, 3));
        if (s.has(1)) s.sheet("onda", Mode.WARP, 0xFFFFFF, 6, 0.35f, 22, 2, 2, 1, Geo.gate(hand.add(go.scale(0.2)), go, 0.15, big ? 1.05 : 0.55, 0.32, 4));
        s.jet(Stage.sparks(0xFFE2B8, ember, big ? 11 : 4).from(hand).cone(go, big ? 34 : 22, 0.06));
        if (p.low && big) s.sheet("coroa", Mode.BODY, Soil.dust(p.origin), 11, 0.45f, 34, 3, 4, 1, Geo.ring(0.05, 0.3, step.equals("arremate") || step.equals("pouso") ? 1.7 : 1.1, 0.4, 5, 0.35)); // o pé que firma
    }

    /**
     * Dentes do Vau (0.10.33): linha e agulha. Cada lâmina deixa um fio só, estreito, cada mão na sua cor; atrás dele ficam pontos soltos atravessados no
     * caminho, como uma costura que fecha. Água só espirra onde ela passa rente ao chão. A tesoura do golpe que fecha puxa os dois fios num ponto.
     */
    private static void stitch(Stage s, Blades.Path p, Vfx.Cut c, float life, String step, boolean big) {
        int n = 26, own = c.left() ? 0xB9A8E6 : c.edge();
        s.sheet("cerda", Mode.VOID, 0x1D2422, life, 0.45f, n, 3, 1, 0, p.brush(big ? 0.62 : 0.76, 1.02, 1.0, 0.05, 0, 0));
        s.sheet("fio_quente", Mode.GLOW, own, life, 0.4f, n, 1, 1, 0, p.vein(1.0, big ? 0.10 : 0.07, 1.0, 0, 0));
        if (p.low) {
            s.sheet("coroa", Mode.BODY, 0xBFD6D8, life + 3, 0.4f, n, 2, 2, 0, p.skirt(0.28, 0.9, 0.2));
            if (big) s.sheet("coroa", Mode.BODY, Soil.dust(p.origin), life + 4, 0.4f, n, 2, 2, 0, p.skirt(0.45, 1.1, 0.4));
        }
        if (c.left() && !big || in(step, "final", "mergulho")) return; // um ponto por corte, não por mão
        Vec3 d = bearing(c, switch (step) { case "lanca", "ar2" -> 1.4; case "pouso" -> -0.6; case "baixo" -> -0.2; default -> 0; });
        if (d == null) return;
        Vec3 side = Geo.side(d), at = new Vec3(0, step.equals("baixo") || step.equals("corrida") ? 0.6 : 1.15, 0).add(d.scale(1.35));
        double tilt = switch (step) { case "1", "ar1" -> 0.25; case "2", "corrida", "baixo" -> 0; case "lanca", "ar2", "esquiva" -> 1.6; default -> -0.25; };
        Vec3 run = side.add(0, tilt, 0).normalize(), across = run.cross(d).normalize();
        int all = big ? 5 : 3;
        for (int i = 0; i < all; i++) { // os pontos: curtos, inclinados, um depois do outro
            double k = i - (all - 1) / 2.0;
            Vec3 lean = across.add(run.scale(i % 2 == 0 ? 0.5 : -0.5)).normalize();
            s.sheet("fio_quente", i % 2 == 0 ? Mode.GLOW : Mode.BODY, i % 2 == 0 ? c.edge() : 0xB9A8E6, 7, 0.4f, 10, 1, 1, 1 + 0.6f * i, Geo.blade(at.add(run.scale(0.34 * k)).subtract(lean.scale(0.15)), lean, run, big ? 0.36 : 0.26, 0.05, 1));
        }
    }

    /**
     * Espada de Viagem (0.10.37): uma fita só, que não se parte entre um corte e outro; a cor da arma ocupa o fio inteiro. O giro deixa um aro à volta de quem
     * girou, e quem fecha abre um leque grande na frente.
     */
    private static void road(Stage s, Blades.Path p, Vfx.Cut c, float life, String step, boolean big) {
        int n = 32, dark = ink(c.dust());
        s.sheet("cerda", Mode.VOID, dark, life + 1, 0.5f, n, 4, 1, 0, p.brush(big ? 0.40 : 0.55, 1.03, 1.0, 0.08, 0.1, 0));
        s.sheet("cerda", Mode.BODY, c.core(), life, 0.45f, n, 2, 1, 0, p.brush(0.80, 1.02, 1.0, 0.04, 0, 0.2));
        s.sheet("fio_quente", Mode.GLOW, c.edge(), life, 0.45f, n, 1, 1, 0, p.vein(1.0, 0.11, 1.0, 0, 0));
        if (p.low && in(step, "baixo", "pouso", "4", "corrida")) s.sheet("coroa", Mode.BODY, Soil.dust(p.origin), life + 3, 0.45f, n, 2, 2, 0, p.skirt(0.35, 1.0, 0.2));
        Vec3 d = bearing(c, switch (step) { case "4", "carregado", "ar4" -> 0.001; default -> 0.0001; });
        if (d == null) return;
        if (in(step, "3", "ar3")) s.sheet("corte_luz", Mode.GLOW, c.core(), 9, 0.4f, 48, 1, 1, 1, Geo.ring(1.05, 1.0, 1.75, 0.10, 4, 0));
        else if (in(step, "4", "carregado", "ar4")) Grand.fan(s, new Vec3(0, 1.15, 0), d, step.equals("carregado") ? 0.05 : 0.55, 2.3, 1.3, dark, c.edge(), 8, 1);
    }

    /**
     * Fio da Vigília (0.10.37): o corte passa depressa e a luz é que demora. Onde a lâmina desceu fica uma linha de pé, como um pavio aceso; o golpe que fecha
     * desenha um círculo fino no chão em volta dela.
     */
    private static void candle(Stage s, Blades.Path p, Vfx.Cut c, float life, String step, boolean big) {
        int n = 34, dark = 0x2A1E10;
        s.sheet("cerda", Mode.VOID, dark, life + 1, 0.5f, n, 4, 1, 0, p.brush(big ? 0.34 : 0.52, 1.03, 1.15, 0.10, 0.1, 0));
        s.sheet("fio_quente", Mode.GLOW, c.edge(), life, 0.45f, n, 2, 1, 0, p.vein(1.0, big ? 0.16 : 0.12, 1.15, 0, 0));
        s.sheet("fio_quente", Mode.BODY, 0xFFC860, life + 1, 0.4f, n, 1, 1, 0, p.vein(0.72, 0.07, 1.15, 0.7, 0.2));
        if (p.low && in(step, "baixo", "3", "arremate", "pouso")) s.sheet("coroa", Mode.BODY, Soil.dust(p.origin), life + 4, 0.45f, n, 3, 2, 0, p.skirt(0.45, 1.1, 0.2));
        if (in(step, "final", "mergulho", "lanca")) return;
        Vec3 d = bearing(c, 0.0001);
        if (d == null) return;
        Vec3 side = Geo.side(d);
        if (in(step, "carregado", "4")) { Grand.fan(s, new Vec3(0, 1.2, 0), d, 0, 2.5, 1.45, dark, c.edge(), 9, 1); return; } // corte deitado: a linha também deita
        if (!in(step, "3", "arremate", "ar3", "corrida", "aparo", "pouso")) return;
        boolean last = in(step, "arremate", "pouso");
        double far = step.equals("pouso") ? 0.7 : 1.55;
        Grand.pillar(s, d.scale(far).add(0, p.low ? 0.05 : -0.2, 0), side, last ? 3.4 : 2.3, last ? 0.15 : 0.10, dark, 0xFFE7B0, last ? 14 : 10, 1.5f);
        if (p.low && last) Grand.circle(s, 2.4, 0xFFC860, 14, 1);
    }

    /**
     * Farol Submerso (0.10.37): a luz vai com a cabeça de vidro. A varrida acende o setor inteiro que ela percorreu; no ar as duas primeiras ficam o bastante para
     * se cruzarem. A estocada é um feixe reto, e a volta completa, um aro. As duas cores que o vidro separa correm atrás do fio.
     */
    private static void beacon(Stage s, Blades.Path p, Vfx.Cut c, float life, String step, boolean big) {
        int n = 34, dark = 0x12242A, pale = 0x9FD8E8, warm = 0xF2D69A;
        s.sheet("cerda", Mode.VOID, dark, life + 1, 0.5f, n, 4, 1, 0, p.brush(0.62, 1.03, 1.2, 0.08, 0.1, 0));
        s.sheet("fio_quente", Mode.GLOW, c.edge(), life, 0.45f, n, 1, 1, 0, p.vein(1.0, 0.12, 1.2, 0, 0));
        s.sheet("fio_quente", Mode.GLOW, pale, life + 1, 0.45f, n, 1, 1, 0, p.vein(0.82, 0.07, 1.2, 0.7, 0.2)).sheet("fio_quente", Mode.GLOW, warm, life + 1, 0.45f, n, 1, 1, 0, p.vein(0.66, 0.07, 1.2, 1.3, 0.4));
        if (p.low && in(step, "1", "baixo", "corrida", "pouso")) s.sheet("coroa", Mode.BODY, Soil.dust(p.origin), life + 3, 0.45f, n, 2, 2, 0, p.skirt(0.35, 1.0, 0.2));
        if (in(step, "final", "mergulho", "pouso", "lanca", "g", "g2")) return;
        Vec3 d = bearing(c, 0.0001), chest = new Vec3(0, 1.1, 0);
        if (d == null) return;
        switch (step) {
            case "2", "5", "esquiva", "ar3" -> Grand.beam(s, new Vec3(0, step.equals("esquiva") ? 0.8 : 1.15, 0).add(d.scale(0.9)), step.equals("ar3") ? bearing(c, 0) : d, big ? 3.6 : 2.6, big ? 0.80 : 0.50, dark, c.edge(), big ? 9 : 7, 1);
            case "4", "ar4" -> s.sheet("corte_luz", Mode.GLOW, warm, 11, 0.4f, 52, 1, 1, 1, Geo.ring(step.equals("4") ? 1.35 : 1.05, 1.2, 2.5, 0.11, 5, 0)).sheet("pressao", Mode.VEIL, pale, 8, 0.35f, 48, 2, 1, 1, Geo.ring(step.equals("4") ? 1.33 : 1.03, 0.8, 2.4, 1.3, 5, 0));
            case "3", "ar2" -> Grand.sector(s, chest, d, step.equals("3") ? 0.35 : -0.6, 2.5, -1.15, 1.15, warm, c.edge(), step.equals("3") ? 7 : 9);
            case "carregado" -> Grand.sector(s, chest, d, 0, 3.1, 1.5, -1.5, warm, c.edge(), 10);
            case "arremate" -> { if (!c.left()) Grand.sector(s, chest, d, 0, 2.4, 1.4, -1.4, pale, c.edge(), 7); Grand.beam(s, chest.add(d.scale(0.9)), d, 4.0, 0.9, dark, c.edge(), 9, 6); }
            default -> Grand.sector(s, step.equals("baixo") || step.equals("1") ? new Vec3(0, 0.55, 0) : chest, d, step.equals("ar1") ? -0.5 : 0, 2.4, 1.15, -1.15, pale, c.edge(), step.equals("ar1") ? 13 : 7);
        }
    }

    /**
     * Sabre do Véu (0.10.38): a lâmina é um fio claro e estreito; o que tem corpo é o pano escuro, que chega atrasado e cobre o lugar de onde ela saiu. A
     * estocada é um feixe curto. Quem fecha deixa um fio parado no ar pelo prazo de {@code combat/Veil}, que o servidor fecha.
     */
    private static void shroud(Stage s, Blades.Path p, Vfx.Cut c, float life, String step, boolean big) {
        int n = 34, dark = 0x201C38;
        boolean stab = in(step, "2", "corrida", "aparo", "ar2", "ar") || step.equals("5") && c.track() == 2 || step.equals("arremate") && c.track() == 1;
        s.sheet("fio_quente", Mode.GLOW, c.edge(), life, 0.45f, n, 1, 1, 0, p.vein(1.0, 0.10, 1.15, 0, 0));
        s.sheet("cerda", Mode.VOID, dark, life, 0.45f, n, 3, 1, 0, p.brush(0.70, 1.02, 1.15, 0.08, 0.05, 0));
        if (!stab) s.sheet("cerda_larga", Mode.VOID, dark, life + 3, 0.5f, n, 5, 2, 0.6f, p.brush(big ? 0.20 : 0.34, 0.80, 1.15, -0.22, 0.7, 0.6)); // o pano vem depois
        if (p.low && in(step, "3", "baixo", "pouso", "lanca")) s.sheet("coroa", Mode.BODY, Soil.dust(p.origin), life + 3, 0.45f, n, 2, 2, 0, p.skirt(0.4, 1.0, 0.2));
        if (in(step, "final", "mergulho", "pouso")) return;
        Vec3 d = bearing(c, step.equals("ar") ? -0.5 : 0.0001), chest = new Vec3(0, 1.15, 0);
        if (d == null) return;
        boolean ends = stab && in(step, "5", "arremate") || step.equals("carregado");
        if (stab) Grand.beam(s, chest.add(d.scale(0.9)), d, ends ? 3.0 : 2.0, ends ? 0.42 : 0.26, dark, c.edge(), ends ? 8 : 5, 1.5f);
        else if (in(step, "carregado", "4", "ar4")) Grand.fan(s, chest, d, step.equals("4") ? 1.6 : 0.4, 2.2, 1.2, dark, c.edge(), 7, 1);
        if (ends) s.sheet("fio_quente", Mode.BODY, c.core(), 16, 0.7f, 18, 1, 1, 3, Geo.blade(chest.subtract(d.scale(0.6)), d, Geo.UP, 3.6, 0.05, 2)); // o fio à espera
    }

    /** O golpe em curso de quem bateu: só o nome do golpe. */
    private static String step(Vfx.Mark m) {
        var level = Minecraft.getInstance().level;
        if (level == null || !(level.getEntity(m.n(7)) instanceof net.minecraft.world.entity.player.Player p)) return "";
        var g = com.ohm.compat.EpicFightPose.playing(p);
        String step = g == null ? "" : g.clip().substring(g.clip().lastIndexOf('_') + 1);
        return step.equals("ruptura") ? "carregado" : step;
    }

    /** Para onde este golpe vai: a frente do corpo, inclinada {@code up} para cima ou para baixo. */
    private static Vec3 bearing(Vfx.Cut c, double up) {
        var level = Minecraft.getInstance().level;
        var me = level == null ? null : level.getEntity(c.who());
        return me == null ? null : (up == 0 ? me.getLookAngle() : Geo.flat(com.ohm.client.Focus.facing(me)).add(0, up, 0)).normalize();
    }

    /** Peso sem fio: o ar rasga em volta da cabeça, e a face só acende no trecho mais rápido da queda. */
    private static void stone(Stage s, Blades.Path p, Vfx.Cut c, float life, int n, String step, boolean big) {
        int dust = Soil.dust(p.origin);
        double fat = big ? 0.62 : 0.42;
        s.sheet("cerda_larga", Mode.VOID, ink(c.dust()), life, 0.6f, n, 6, 1, 0, p.brush(0.42, 1.12, 1.35, fat, 0.1, 0));
        s.sheet("cerda_larga", Mode.BODY, c.dust(), life, 0.45f, n, 5, 1, 0, p.brush(0.62, 1.06, 1.35, -fat * 0.8, 0.55, 0.9));
        s.sheet("fio_quente", Mode.GLOW, c.edge(), life, 0.4f, n, 2, 1, 0, p.vein(0.98, 0.20, 2.3, 0, 0)); // 2,3: o arrasto nunca chega a acender
        if (big) s.sheet("dobra", Mode.WARP, 0xFFFFFF, life, 0.6f, n, 4, 2, 0, p.brush(0.4, 1.42, 1.35, fat, 0.4, 0));
        if (p.low) s.sheet("coroa", Mode.BODY, dust, life, 0.6f, n, 4, 3, 0, p.skirt(big ? 0.95 : 0.65, 1.1, 0.2)); // o sulco do arrasto
        if (p.low && in(step, "3", "lanca", "carregado")) s.jet(Stage.chunks(p.origin, 9).ring(1.3).speed(2, 4.5f));
    }

    /** A estocada não varre: fura. Um traço de tinta no eixo e o ar que se abre em volta dele. */
    private static void lance(Stage s, Vfx.Cut c, boolean big, int rank) {
        var level = Minecraft.getInstance().level;
        var me = level == null ? null : level.getEntity(c.who());
        if (me == null) return;
        Vec3 d = me.getLookAngle(), chest = new Vec3(0, 1.15, 0), from = chest.add(d.scale(0.9));
        double len = big ? 2.6 : 1.9;
        s.sheet("cerda", Mode.VOID, ink(c.dust()), 7, 0.35f, 18, 3, 1, 1, Geo.blade(from, d, Geo.side(d), len, 0.42, 2));
        s.sheet("fio_quente", Mode.GLOW, c.edge(), 5, 0.35f, 18, 2, 1, 1, Geo.blade(from, d, Geo.UP, len, 0.16, 2));
        if (big || rank >= 2) s.sheet("onda", Mode.WARP, 0xFFFFFF, 7, 0.4f, 26, 2, 2, 1.5f, Geo.gate(chest.add(d.scale(1.5)), d, 0.1, big ? 1.0 : 0.7, 0.45, 4));
    }

    /** O que só aquela arma deixa. */
    private static void signature(Stage s, Blades.Path p, Vfx.Cut c, float life, int n, double ref, boolean big) {
        var level = Minecraft.getInstance().level;
        var me = level == null ? null : level.getEntity(c.who());
        Vec3 d = me == null ? new Vec3(0, 0, 1) : Geo.flat(com.ohm.client.Focus.facing(me)), chest = new Vec3(0, 1.15, 0);
        switch (c.style()) {
            case "VIGIA" -> { if (big) for (int i = -1; i <= 1; i++) s.sheet("fio_quente", i == 0 ? Mode.GLOW : Mode.BODY, i == 0 ? c.edge() : c.core(), 11, 0.4f, 16, 2, 1, 1 + Math.abs(i), Geo.blade(d.scale(1.6).add(Geo.side(d).scale(0.7 * i)), Geo.UP, Geo.side(d), i == 0 ? 2.6 : 1.8, 0.20, 5)); } // a vela: três luzes de pé
            case "HORIZONTE" -> { if (big) { // a linha fica no ar depois que a lâmina passou
                s.sheet("cerda", Mode.VOID, 0x1E1638, 15, 0.5f, 40, 3, 1, 2, Geo.arc(chest, d, Geo.side(d), 1.75, 0.34, -1.5, 1.5, 4, 0));
                s.sheet("fio_quente", Mode.GLOW, c.edge(), 13, 0.5f, 40, 1, 1, 3, Geo.arc(chest, d, Geo.side(d), 1.78, 0.09, -1.5, 1.5, 4, 0));
            } }
            case "VIDRO" -> { // o Farol: a luz atravessa o vidro e deixa as cores dele separadas no corte
                s.sheet("fio_quente", Mode.GLOW, 0x9FD8E8, life, 0.5f, n, 1, 1, 0, p.vein(0.76, 0.09, ref, 0.8, 0.3));
                s.sheet("fio_quente", Mode.GLOW, 0xF2D69A, life, 0.5f, n, 1, 1, 0, p.vein(0.54, 0.09, ref, 1.6, 0.6));
            }
            case "LAJE" -> { if (big && p.low) s.sheet("agua", Mode.BODY, 0xEAF6F2, life, 0.55f, n, 4, 3, 0, p.skirt(0.8, 1.1, 0.6)); } // a Costela arrasta água de comporta
            default -> { }
        }
    }

    // ------------------------------------------------------------------ contato
    /** O estilo de quem bateu, seja quem joga aqui ou quem luta ao lado. */
    private static Sample.Style style(Vfx.Mark m) {
        var level = Minecraft.getInstance().level;
        return level != null && level.getEntity(m.n(7)) instanceof net.minecraft.world.entity.player.Player p ? Sample.style(p) : null;
    }

    /** Este contato é de uma arma do estilo novo. */
    static boolean mine(Vfx.Mark m) {
        if (!com.ohm.client.SampleInput.on()) return false;
        var style = style(m);
        return style != null && style.arm().id().equals(m.arm());
    }

    /**
     * Um só gesto de luz, na direção em que a lâmina corria, e a tinta que o atravessa atrasada. O resto é a matéria de quem bateu. Errar não
     * passa por aqui; bater e não entrar é a resposta apagada de {@code reply}.
     */
    static boolean hit(Vfx.Mark m) {
        Vec3 at = m.at(0), d = m.at(3), s = Geo.side(d), run = Blades.heading(m.n(7));
        run = run.subtract(d.scale(run.dot(d) * 0.7)); // de perfil para quem olha
        run = run.lengthSqr() < 1e-4 ? s.add(0, (m.id() & 1) == 0 ? 0.6 : -0.6, 0).normalize() : run.normalize();
        int rank = style(m).rank();
        double big = m.great() ? 1.45 : 1, hard = 0.8 + 0.3 * m.v()[6];
        boolean heavy = m.v()[6] >= 1;
        Vec3 across = run.cross(d).lengthSqr() < 1e-4 ? s : run.cross(d).normalize();
        Stage c = Stage.at(at).id(m.id());
        boolean framed = m.n(7) == Minecraft.getInstance().player.getId() && com.ohm.client.render.Impact.framed(); // o clarão deste contato já é o quadro de impacto
        if (m.style().equals("PEDRA")) { // não corta: racha em estrela, e o ar sai pelas costas
            for (int i = framed ? 1 : 0; i < 3; i++) {
                double a = Math.PI * (i / 3.0 + 0.11 * (m.id() % 5));
                Vec3 q = run.scale(Math.cos(a)).add(across.scale(Math.sin(a)));
                c.sheet("estalo", i == 0 ? Mode.GLOW : Mode.BODY, i == 0 ? m.edge() : m.dust(), 5 + 2 * i, 0.3f, 18, 2, 1, 0.3f * i, WeaponScenes.slit(q, d, (1.15 - 0.2 * i) * big * hard, 0.55 * big));
            }
            c.sheet("cerda_larga", Mode.VOID, ink(m.dust()), 9, 0.35f, 26, 4, 1, 0.6f, WeaponScenes.bell(d, 0.2, 0.95 * big * hard, 1.2 * big, 4));
            c.sheet("onda", Mode.WARP, 0xFFFFFF, 7, 0.4f, 26, 2, 3, 0, Geo.gate(Vec3.ZERO, d, 0.2, 1.6 * big * hard, 0.8 * big, 4));
            c.jet(Stage.shards(m.core(), m.dust(), 6).cone(d, 40, 0.2)).jet(Stage.smoke(m.dust(), m.core(), 3).cone(d, 40, 0.2).speed(1.5f, 3.5f));
        } else {
            if (!framed) c.sheet("estalo", Mode.GLOW, warm(m.edge()), 5, 0.3f, 22, 2, 1, 0, WeaponScenes.slit(run, d, 1.35 * big * hard, 0.42 * big));
            c.sheet("cerda", Mode.VOID, ink(m.dust()), 9, 0.4f, 24, 4, 1, 0.8f, WeaponScenes.slit(run, d, 1.7 * big * hard, 0.7 * big));
            c.jet(Stage.sparks(m.edge(), m.core(), (float) (5 * hard)).cone(run, 20, 0.08));
            switch (m.style()) {
                case "COBRE", "LAJE" -> c.jet(Stage.shards(m.edge(), m.core(), 5).cone(run.add(d.scale(0.5)).normalize(), 26, 0.1));
                case "VIDRO", "CRISTAL" -> c.jet(Stage.shards(0xFFFFFF, m.core(), 8).cone(d, 50, 0.1));
                case "REBITE" -> { // o soco não corta: afunda, e o ar sai em anel com a brasa
                    c.sheet("chama", Mode.GLOW, m.core(), 6, 0.3f, 20, 2, 3, 0, Geo.gate(Vec3.ZERO, d, 0.1, 0.7 * hard, 0.28, 3));
                    c.jet(Stage.sparks(0xFFE2B8, 0xFF9A4A, heavy ? 14 : 8).cone(d, 45, 0.05));
                    if (heavy) c.sheet("onda", Mode.WARP, 0xFFFFFF, 7, 0.4f, 24, 2, 3, 0, Geo.gate(Vec3.ZERO, d, 0.2, 1.3, 0.6, 4));
                }
                case "HASTE" -> { // a ponta saiu do outro lado: um risco estreito nas costas do alvo
                    c.sheet("cerda", Mode.VOID, ink(m.dust()), 8, 0.35f, 16, 3, 1, 0.6f, Geo.blade(d.scale(0.15), d, across, (heavy ? 2.0 : 1.3) * hard, 0.20, 2));
                    c.sheet("fio_quente", Mode.GLOW, m.edge(), 6, 0.35f, 16, 1, 1, 0.6f, Geo.blade(d.scale(0.2), d, run, (heavy ? 1.7 : 1.1) * hard, 0.07, 2));
                }
                default -> { }
            }
        }
        body(c, m, d, run, heavy);
        boolean ends = rank >= 2 && in(step(m), "arremate", "final"); // 0.10.37: o fecho das raras cerca o alvo de talhos, no lugar do segundo talho e do aro
        if (ends) Grand.sphere(c, m.id(), d, 1.25 * big, rank >= 3 ? 6 : 4, ink(m.dust()), m.core(), m.edge());
        else if (heavy && rank >= 2) c.sheet("estalo", Mode.BODY, m.core(), 8, 0.4f, 20, 2, 1, 1.2f, WeaponScenes.slit(run.add(across.scale(0.8)).normalize(), d, 1.1 * big, 0.26)); // o segundo talho, só no golpe que fecha
        if (!ends && heavy && rank >= 3) c.sheet("onda", Mode.BODY, 0xF2E8D8, 7, 0.35f, 28, 1, 3, 0.8f, Geo.gate(Vec3.ZERO, d, 0.3, 1.5, 0.09, 4));
        c.light(m.edge(), heavy ? 5 : 3, 4, 3);
        return c.play();
    }

    /** O que salta do corpo atingido (creature/Matter). Serve também aos golpes de fora do estilo novo. @param run para onde a arma corria */
    static void body(Stage c, Vfx.Mark m, Vec3 d, Vec3 run, boolean heavy) {
        switch (com.ohm.creature.Matter.at(m.n(10))) { // o que salta é do corpo atingido, não da arma
            case STONE -> c.jet(Stage.shards(0x8E8A80, 0x4A4742, heavy ? 9 : 5).cone(d.scale(-1).add(run.scale(0.6)).normalize(), 38, 0.12)).jet(Stage.smoke(0x9A948A, 0x5E5A54, 2).cone(d.scale(-1), 40, 0.15).speed(0.8f, 2));
            case METAL -> c.jet(Stage.sparks(0xFFE7C2, 0xE08A3C, heavy ? 14 : 8).cone(run.subtract(d.scale(0.5)).normalize(), 16, 0.04)); // o fio resvala: um leque fino, de lado
            case ARMOR -> c.jet(Stage.sparks(0xFFF2DC, 0xB9C2CC, heavy ? 9 : 5).cone(run.subtract(d.scale(0.5)).normalize(), 14, 0.04)).jet(Stage.shards(0xC4CAD0, 0x6E747C, 3).cone(run, 30, 0.1));
            // carne e pano: nada voa longe nem brilha; o ar sai abafado, pó escuro e fiapos caem para o lado do corte
            case FLESH -> c.jet(Stage.smoke(0x5C4A3E, 0x2E241E, heavy ? 3 : 2).cone(run.add(d.scale(0.6)).normalize(), 34, 0.12).speed(0.6f, 1.6f)).jet(Stage.shards(0x6A5140, 0x33261E, heavy ? 5 : 3).cone(run, 24, 0.08));
        }
    }

    private static int warm(int rgb) { return 0xFF0000 | ((rgb >> 8 & 255) + 2 * 0xF4) / 3 << 8 | ((rgb & 255) + 2 * 0xE4) / 3; }
}
