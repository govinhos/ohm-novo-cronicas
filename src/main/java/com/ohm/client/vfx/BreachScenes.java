package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import com.ohm.combat.Breach;
import com.ohm.creature.Matter;
import net.minecraft.world.phys.Vec3;

/**
 * 0.10.51 (orientação 069): o que as brechas deixam no mundo, com a cor da arma e a matéria de quem levou. A ruptura tem dois tempos: a lâmina abre a
 * fenda de cima a baixo e, um instante depois, a força sai pelas costas. No embate as duas linhas se cruzam e a sobra foge pelas pontas. O flanco é só um
 * talho curvo rente ao corpo.
 *
 * <p>0.10.54 (orientação 071): cada arma rompe do seu jeito ({@link #own}). O primeiro tempo é só dela; a força que sai pelas costas é a de todas. Arma
 * nova: um ramo ali. Rara e épica ganham riscos separados em volta, nunca mais brilho no mesmo lugar.</p>
 */
final class BreachScenes {
    private static final int DARK = 0x141A24, WHITE = 0xFFF8EA;

    private BreachScenes() {}

    static void mark(Vfx.Mark m) {
        Vec3 at = m.at(2), way = Geo.flat(m.at(5)), side = Geo.side(way);
        Matter made = Matter.at(m.n(9));
        int hot = switch (made) { case METAL, ARMOR -> 0xFFD9A0; case STONE -> 0xE9E2D2; case FLESH -> 0xF0DCC8; }, dust = switch (made) { case METAL, ARMOR -> 0xC98A4E; case STONE -> 0x8E877B; case FLESH -> 0x8A6A58; };
        Stage c = Stage.at(at).id(m.id());
        switch (m.n(8)) {
            case Breach.RUPTURE -> rupture(c, m, at, way, side, made, hot, dust);
            case Breach.MEET -> meet(c, m, way, side, made, hot, dust);
            case Breach.BITE -> {
                Vec3 line = Geo.UP.scale((m.id() & 1) == 0 ? 0.6 : -0.6).add(side).normalize();
                c.sheet("cerda", Mode.VOID, DARK, 8, 0.4f, 16, 2, 1, 0, Geo.blade(line.scale(-0.8), line, side.cross(line).normalize(), 1.6, 0.30, 1.5f));
                c.sheet("lua_corpo", Mode.BODY, m.edge(), 7, 0.4f, 16, 2, 1, 0.5f, Geo.blade(line.scale(-0.75), line, side.cross(line).normalize(), 1.5, 0.12, 1.5f));
                c.jet(debris(made, hot, dust, 7).cone(way.add(0, 0.3, 0).normalize(), 30, 0.1));
            }
            case Breach.AFTER -> after(c, m, way, side, made, hot, dust);
            default -> {
                c.sheet("lua_corpo", Mode.BODY, m.edge(), 10, 0.45f, 22, 3, 1, 0, Geo.arc(way.scale(-0.7), way, side, 1.3, 0.30, -1.3, 1.3, 3, 0.25));
                c.sheet("fio_quente", Mode.GLOW, WHITE, 7, 0.4f, 22, 1, 1, 0, Geo.arc(way.scale(-0.7), way, side, 1.36, 0.07, -1.3, 1.3, 3, 0.25));
                c.jet(debris(made, hot, dust, 8).cone(side.add(0, 0.3, 0).normalize(), 28, 0.1).delay(1));
            }
        }
        c.play();
    }

    private static void rupture(Stage c, Vfx.Mark m, Vec3 at, Vec3 way, Vec3 side, Matter made, int hot, int dust) {
        Vec3 line = Geo.UP.add(side.scale(0.28)).normalize();
        double big = m.great() ? 1.35 : 1.1;
        int rank = com.ohm.combat.Sample.rank(m.arm() + "_novo_ruptura");
        if (!own(c, m, at, way, side, made, hot, dust, big)) cleave(c, m, line, side, big);
        if (rank >= 2) Grand.sphere(c, m.id(), way, 1.5 * big, rank >= 3 ? 5 : 3, DARK, m.core(), m.edge());
        // o segundo tempo, nas costas dele: o ar cede e a matéria sai inteira por onde a força passou
        Vec3 back = way.scale(0.9);
        c.sheet("onda", Mode.WARP, 0xFFFFFF, 14, 0.4f, 30, 2, 3, 5, Geo.gate(back, way, 0.2, 2.6 * big, 0.9 * big, 7));
        c.jet(debris(made, hot, dust, 22).cone(way.add(0, 0.25, 0).normalize(), 32, 0.25).delay(5));
        c.jet(Stage.smoke(dust, dust, 9).cone(way, 40, 0.3).delay(6).speed(1.4f, 3.6f).size(0.25f, 0.5f));
        c.light(hot, 5, 6, 5);
    }

    /** O primeiro tempo da ruptura, por arma. Falso: a arma não tem um, e vale a fenda comum. */
    private static boolean own(Stage c, Vfx.Mark m, Vec3 at, Vec3 way, Vec3 side, Matter made, int hot, int dust, double big) {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        var foe = level == null ? null : level.getEntity(m.n(1));
        Vec3 foot = new Vec3(0, foe == null ? -1 : foe.getY() - at.y + 0.06, 0);
        int ink = Ink.ink(m.dust());
        if (m.arm().equals("sabre_veu")) { // o pano se abre dos dois lados da lâmina, e o corte sai girando por dentro dele
            for (int h = -1; h <= 1; h += 2) c.sheet("pressao", Mode.VEIL, m.dust(), 15, 0.45f, 26, 4, 1, 0, Geo.arc(way.scale(-0.9), way, side.scale(h).add(0, 0.35, 0).normalize(), 1.9, 1.1, 0.1, 1.7, 4, 0.5));
            c.sheet("lua_corpo", Mode.BODY, m.core(), 11, 0.45f, 32, 3, 1, 1, Geo.arc(way.scale(-0.8), way, side.add(0, 0.5, 0).normalize(), 2.0, 0.42, -1.9, 1.9, 3, 0.3));
            c.sheet("fio_quente", Mode.GLOW, m.edge(), 9, 0.4f, 32, 1, 1, 1, Geo.arc(way.scale(-0.8), way, side.add(0, 0.5, 0).normalize(), 2.05, 0.07, -1.9, 1.9, 3, 0.3));
            return true;
        }
        switch (m.style()) {
            case "PEDRA" -> { // a torre desce, o chão parte em cinco e a borda sobe
                c.sheet("cerda_larga", Mode.VOID, ink, 14, 0.5f, 20, 4, 1, 0, Geo.blade(foot.add(0, 4.4, 0), Geo.UP.scale(-1), side, 4.4, 1.5, 2));
                c.sheet("cerda_larga", Mode.BODY, m.dust(), 11, 0.45f, 20, 4, 1, 0.5f, Geo.blade(foot.add(0, 3.9, 0), Geo.UP.scale(-1), way, 3.9, 0.9, 2));
                for (int i = 0; i < 5; i++) {
                    double a = i * Math.PI * 0.4 + Geo.rnd(m.id(), i) * 0.5;
                    c.sheet("rachadura", Mode.VOID, DARK, 40, 0.7f, 18, 2, 2, 2, Geo.lane(foot, new Vec3(Math.cos(a), 0, Math.sin(a)), 2.2 + Geo.rnd(m.id(), i + 9) * 1.6, 0.42, 4, 0.03));
                }
                c.sheet("coroa", Mode.BODY, dust, 14, 0.45f, 40, 3, 3, 2, Geo.ring(foot.y + 0.05, 0.5, 3.4, 0.8, 7, 0.9));
                c.jet(Stage.chunks(at.add(foot), 20).from(foot).ring(1.1).speed(3, 7).delay(2));
            }
            case "COBRE" -> { // a lua fecha pelas costas dele e volta para quem a puxou
                Vec3 lean = side.add(0, 0.55, 0).normalize();
                c.sheet("lua_sombra", Mode.VOID, DARK, 14, 0.5f, 36, 4, 1, 0, Geo.arc(way.scale(-0.7), way, lean, 2.3, 1.1, 1.9, -1.9, 4, 0.2));
                c.sheet("lua_corpo", Mode.BODY, m.core(), 12, 0.45f, 36, 3, 1, 0.5f, Geo.arc(way.scale(-0.7), way, lean, 2.2, 0.5, 1.9, -1.9, 4, 0.2));
                c.sheet("cerda", Mode.BODY, m.edge(), 10, 0.4f, 22, 2, 1, 3, Geo.blade(way.scale(0.9), way.scale(-1), lean, 3.6, 0.34, 3));
                c.jet(debris(made, hot, dust, 18).cone(way.scale(-1).add(0, 0.35, 0).normalize(), 24, 0.2).delay(3));
            }
            case "LAJE" -> { // duas paredes se afastam de uma folha inteira
                c.sheet("cerda_larga", Mode.VOID, ink, 14, 0.5f, 20, 5, 1, 0, Geo.blade(foot.add(0, 3.6, 0), Geo.UP.scale(-1), side, 3.6, 2.1, 2));
                c.sheet("lua_corpo", Mode.BODY, m.edge(), 11, 0.45f, 20, 3, 1, 0.5f, Geo.blade(foot.add(0, 3.5, 0), Geo.UP.scale(-1), side, 3.5, 0.5, 2));
                for (int h = -1; h <= 1; h += 2) {
                    c.sheet("coroa", Mode.BODY, dust, 15, 0.45f, 24, 3, 2, 2, Geo.arc(foot.add(0, 0.5, 0), side.scale(h), way, 1.9, 0.9, -0.9, 0.9, 6, 0.3));
                    c.jet(Stage.chunks(at.add(foot), 9).from(foot).cone(side.scale(h).add(0, 0.7, 0).normalize(), 24, 0.4).delay(2));
                }
            }
            case "HORIZONTE" -> { // uma linha deitada, comprida demais para o lugar; ela só abre quando o eco chega
                c.sheet("cerda", Mode.VOID, DARK, 22, 0.65f, 30, 2, 1, 0, Geo.blade(side.scale(-3.6), side, Geo.UP, 7.2, 0.26, 2));
                c.sheet("corte_luz", Mode.GLOW, m.edge(), 20, 0.7f, 30, 1, 1, 0, Geo.blade(side.scale(-3.8), side, Geo.UP, 7.6, 0.06, 2));
            }
            case "HASTE" -> { // a ponta sai do outro lado, e o ar marca cada palmo que ela andou
                c.sheet("cerda", Mode.VOID, DARK, 13, 0.5f, 24, 2, 1, 0, Geo.blade(way.scale(-1.2), way, side, 5.4, 0.42, 2)).sheet("cerda", Mode.BODY, m.core(), 11, 0.45f, 24, 2, 1, 0.5f, Geo.blade(way.scale(-1.2), way, Geo.UP, 5.6, 0.24, 2));
                for (int i = 0; i < 3; i++) c.sheet("onda", Mode.BODY, m.edge(), 9, 0.4f, 28, 1, 2, 1 + 1.5f * i, Geo.gate(way.scale(0.3 + 1.1 * i), way, 0.15, 1.15 - 0.28 * i, 0.12, 4));
                c.jet(debris(made, hot, dust, 14).cone(way, 9, 0.05).delay(1));
            }
            case "REBITE" -> { // nada por fora: o corpo fecha em volta do punho, e o molde racha por dentro no eco
                c.sheet("onda", Mode.WARP, 0xFFFFFF, 10, 0.4f, 30, 2, 3, 0, Geo.gate(way.scale(-0.2), way, 1.7, 0.2, 0.7, 5));
                c.sheet("rachadura", Mode.VOID, ink, 22, 0.6f, 30, 3, 3, 1, Geo.gate(way.scale(-0.2), way, 0.15, 1.35, 1.0, 3));
                c.sheet("coroa", Mode.BODY, m.core(), 12, 0.4f, 28, 2, 2, 2, Geo.gate(way.scale(-0.3), way, 0.3, 1.5, 0.22, 5));
                c.jet(debris(made, hot, dust, 14).cone(way.scale(-1).add(0, 0.4, 0).normalize(), 50, 0.2));
            }
            case "PAR" -> { // pontos de costura, um para cada lado, e o nó que os puxa
                for (int i = 0; i < 7; i++) {
                    Vec3 l = side.scale((i & 1) == 0 ? 1 : -1).add(0, 0.55, 0).normalize(), o = new Vec3(0, 1.05 - 0.35 * i, 0);
                    c.sheet("cerda", Mode.VOID, DARK, 10, 0.4f, 14, 2, 1, 0.6f * i, Geo.blade(o.subtract(l.scale(0.6)), l, side.cross(l).normalize(), 1.2, 0.20, 1));
                    c.sheet("corte_luz", Mode.GLOW, (i & 1) == 0 ? m.edge() : m.dust(), 8, 0.4f, 14, 1, 1, 0.6f * i, Geo.blade(o.subtract(l.scale(0.62)), l, side.cross(l).normalize(), 1.24, 0.06, 1));
                }
                c.sheet("fio_quente", Mode.BODY, m.dust(), 14, 0.5f, 20, 1, 1, 4, Geo.blade(new Vec3(0, -1.4, 0), Geo.UP, side, 2.8, 0.07, 3));
            }
            case "FIO", "FIBRA" -> { // uma frase só: dois laços e o ponto no fim
                for (int i = 0; i < 2; i++) c.sheet("lua_corpo", Mode.BODY, i == 0 ? m.dust() : m.core(), 11, 0.45f, 30, 2, 1, 1.2f * i, Geo.arc(way.scale(-0.8), way, side.add(0, i == 0 ? 0.6 : -0.6, 0).normalize(), 1.5 + 0.35 * i, 0.30, i == 0 ? -1.6 : 1.6, i == 0 ? 1.6 : -1.6, 3, 0.3));
                c.sheet("cerda", Mode.VOID, DARK, 12, 0.45f, 22, 2, 1, 2.5f, Geo.blade(way.scale(-1), way, Geo.UP, 4.2, 0.30, 2));
                c.sheet("fio_quente", Mode.GLOW, m.edge(), 9, 0.45f, 22, 1, 1, 2.5f, Geo.blade(way.scale(-1), way, Geo.UP, 4.4, 0.08, 2));
                c.jet(debris(made, hot, dust, 12).cone(way, 14, 0.05).delay(3));
            }
            case "VIGIA" -> { // uma linha de pé, inteira, e nada em volta: o corte já acabou quando ela aparece
                Grand.pillar(c, foot, side, 4.6, 0.16, DARK, m.edge(), 18, 0);
                c.sheet("cerda", Mode.BODY, m.dust(), 14, 0.5f, 22, 2, 1, 1, Geo.blade(foot, Geo.UP, side, 4.0, 0.40, 2));
                c.sheet("rachadura", Mode.VOID, DARK, 34, 0.7f, 18, 2, 2, 1, Geo.lane(foot.subtract(way.scale(1.4)), way, 4.2, 0.34, 3, 0.03));
                c.jet(Stage.motes(m.edge(), m.dust(), 12).from(foot).ring(0.5).speed(0.5f, 1.6f).fall(-0.15f).delay(4));
            }
            case "VIDRO" -> { // a luz entra pela ponta e sai em leque pelas costas dele
                c.sheet("cerda", Mode.VOID, DARK, 12, 0.5f, 22, 2, 1, 0, Geo.blade(way.scale(-1.3), way, side, 2.4, 0.40, 2));
                for (int i = -2; i <= 2; i++) {
                    Vec3 d = way.add(side.scale(0.34 * i)).add(0, 0.06 * (i & 1), 0).normalize();
                    c.sheet("corte_luz", Mode.GLOW, (i & 1) == 0 ? m.edge() : m.dust(), 12, 0.45f, 20, 1, 1, 2 + 0.4f * Math.abs(i), Geo.blade(way.scale(0.2), d, Geo.UP, 3.6 - 0.3 * Math.abs(i), 0.09, 3));
                }
                c.sheet("pressao", Mode.VEIL, m.core(), 13, 0.4f, 30, 3, 1, 2, Geo.arc(way.scale(0.2), way, side, 3.4, 2.4, -0.7, 0.7, 4, 0));
            }
            case "ARCO" -> { // a flecha atravessa e a casca abre em volta dela
                c.sheet("cerda", Mode.VOID, DARK, 13, 0.5f, 24, 2, 1, 0, Geo.blade(way.scale(-1.5), way, side, 5, 0.26, 1.5f));
                for (int i = 0; i < 4; i++) {
                    double a = Math.PI * (0.25 + 0.5 * i);
                    Vec3 d = side.scale(Math.cos(a)).add(0, Math.sin(a), 0);
                    c.sheet("rachadura", Mode.BODY, m.dust(), 15, 0.5f, 16, 2, 1, 1, Geo.blade(Vec3.ZERO, d, way.cross(d).normalize(), 1.5, 0.30, 3));
                }
                c.jet(Stage.shards(m.dust(), m.core(), 14).cone(way.scale(-1), 60, 0.1).delay(1));
            }
            case "CRISTAL" -> {
                for (int i = 0; i < 6; i++) {
                    Vec3 d = new Vec3(Geo.rnd(m.id(), i) - 0.5, Geo.rnd(m.id(), i + 11) - 0.35, Geo.rnd(m.id(), i + 23) - 0.5).normalize();
                    c.sheet("lua_corpo", Mode.BODY, (i & 1) == 0 ? m.core() : m.dust(), 12, 0.5f, 14, 2, 1, 0.4f * i, Geo.blade(Vec3.ZERO, d, d.cross(way).normalize(), 1.7, 0.26, 2));
                }
                c.jet(Stage.shards(m.edge(), m.core(), 24).ball(0.3).speed(3, 7).delay(2));
            }
            case "PAPEL" -> { // a margem se fecha sobre ele, dos dois lados
                for (int h = -1; h <= 1; h += 2) {
                    c.sheet("lua_corpo", Mode.BODY, m.core(), 14, 0.5f, 26, 4, 1, 0, Geo.arc(way.scale(-0.2), side.scale(h), Geo.UP, 1.5, 0.8, -1.2, 1.2, 4, 0.4));
                    c.sheet("cerda", Mode.VOID, m.dust(), 12, 0.5f, 26, 1, 1, 1, Geo.arc(way.scale(-0.2), side.scale(h), Geo.UP, 1.35, 0.12, -1.2, 1.2, 4, 0.4));
                }
            }
            case "LATAO" -> { // a badalada fica presa nele
                for (int i = 0; i < 3; i++) c.sheet(i == 0 ? "coroa" : "onda", Mode.BODY, i == 1 ? m.edge() : m.dust(), 13, 0.45f, 36, 1, 2, 1.6f * i, Geo.ring(foot.y + 0.5 + 0.7 * i, 0.5, 1.9 - 0.3 * i, 0.16, 5, 0));
                c.sheet("onda", Mode.WARP, 0xFFFFFF, 12, 0.4f, 30, 2, 3, 0, Geo.dome(foot, 0.4, 2.1, 6, 0, 1.4));
            }
            default -> { return false; }
        }
        return true;
    }

    /** O que a ruptura ainda devia: a linha que abre, o molde que racha por dentro, ou mais um ponto da ferida. */
    private static void after(Stage c, Vfx.Mark m, Vec3 way, Vec3 side, Matter made, int hot, int dust) {
        switch (m.style()) {
            case "HORIZONTE" -> {
                c.sheet("lua_sombra", Mode.VOID, DARK, 14, 0.5f, 30, 3, 1, 0, Geo.blade(side.scale(-2.6), side, Geo.UP, 5.2, 1.0, 1.5f));
                for (int h = -1; h <= 1; h += 2) c.sheet("cerda", Mode.BODY, h < 0 ? m.core() : m.dust(), 11, 0.45f, 30, 2, 1, 0, Geo.blade(side.scale(-2.7).add(0, 0.28 * h, 0), side, Geo.UP, 5.4, 0.18, 1.5f));
                c.sheet("onda", Mode.WARP, 0xFFFFFF, 12, 0.4f, 30, 2, 3, 0, Geo.gate(Vec3.ZERO, way, 0.2, 2.2, 0.7, 5));
                c.jet(debris(made, hot, dust, 16).cone(way, 45, 0.3));
            }
            case "REBITE" -> {
                c.sheet("rachadura", Mode.BODY, hot, 12, 0.45f, 30, 3, 3, 0, Geo.gate(way.scale(0.6), way, 0.2, 1.8, 1.0, 4));
                c.sheet("cerda_larga", Mode.VOID, Ink.ink(m.dust()), 12, 0.5f, 20, 3, 1, 0, Geo.blade(way.scale(0.2), way, side, 3.0, 1.0, 2));
                c.jet(debris(made, hot, dust, 20).cone(way.add(0, 0.2, 0).normalize(), 26, 0.2));
                c.light(hot, 4, 4, 4);
            }
            default -> {
                Vec3 l = side.scale((m.id() & 1) == 0 ? 1 : -1).add(0, 0.8, 0).normalize();
                c.sheet("cerda", Mode.BODY, m.dust(), 8, 0.4f, 14, 2, 1, 0, Geo.blade(l.scale(-0.45), l, side.cross(l).normalize(), 0.9, 0.12, 1.5f));
                c.jet(debris(made, hot, dust, 5).cone(new Vec3(0, -1, 0), 40, 0.2).speed(1, 3));
            }
        }
    }

    /** A fenda comum: abre de cima a baixo. Massa escura, corpo na cor da arma, fio. */
    private static void cleave(Stage c, Vfx.Mark m, Vec3 line, Vec3 side, double big) {
        c.sheet("cerda", Mode.VOID, DARK, 14, 0.5f, 20, 2, 1, 0, Geo.blade(line.scale(-1.5 * big), line, side, 3.0 * big, 0.62 * big, 2));
        c.sheet("lua_corpo", Mode.BODY, m.edge(), 12, 0.45f, 20, 2, 1, 0.5f, Geo.blade(line.scale(-1.45 * big), line, side, 2.9 * big, 0.34 * big, 2));
        c.sheet("fio_quente", Mode.GLOW, WHITE, 9, 0.5f, 20, 1, 1, 0.5f, Geo.blade(line.scale(-1.6 * big), line, side, 3.2 * big, 0.09 * big, 2));
    }

    private static void meet(Stage c, Vfx.Mark m, Vec3 way, Vec3 side, Matter made, int hot, int dust) {
        for (int h = -1; h <= 1; h += 2) { // a arma de quem jogou e a força de quem vinha: uma linha de cada lado
            Vec3 line = side.scale(h).add(0, 0.8, 0).normalize(), flat = way.cross(line).normalize(); // de frente para quem luta, não de perfil
            c.sheet("cerda", Mode.VOID, DARK, 11, 0.4f, 20, 2, 1, 0, Geo.blade(line.scale(-1.3), line, flat, 2.6, 0.42, 1.5f));
            c.sheet("corte_luz", Mode.GLOW, h < 0 ? m.edge() : hot, 8, 0.4f, 20, 2, 1, 0.5f, Geo.blade(line.scale(-1.2), line, flat, 2.4, 0.13, 1.5f));
            for (int e = -1; e <= 1; e += 2) c.jet(debris(made, hot, dust, 6).cone(line.scale(e).add(way.scale(0.3)).normalize(), 18, 0.08).delay(1));
        }
        c.sheet("onda", Mode.WARP, 0xFFFFFF, 12, 0.4f, 30, 2, 3, 1, Geo.gate(Vec3.ZERO, way, 0.15, 2.3, 0.8, 6));
        c.sheet("pressao", Mode.VEIL, m.dust(), 10, 0.4f, 28, 3, 2, 1, Geo.gate(way.scale(-0.1), way, 0.25, 1.5, 0.8, 4));
        c.light(WHITE, 5, 5, 4);
    }

    private static Stage.Jet debris(Matter made, int hot, int dust, float n) { return made == Matter.STONE ? Stage.shards(hot, dust, n) : Stage.sparks(hot, dust, n); }
}
