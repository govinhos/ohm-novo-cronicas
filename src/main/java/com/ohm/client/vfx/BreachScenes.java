package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import com.ohm.combat.Breach;
import com.ohm.creature.Matter;
import net.minecraft.world.phys.Vec3;

/**
 * 0.10.51 (orientação 069): o que as brechas deixam no mundo, com a cor da arma e a matéria de quem levou. A ruptura tem dois tempos: a lâmina abre a
 * fenda de cima a baixo e, um instante depois, a força sai pelas costas. No embate as duas linhas se cruzam e a sobra foge pelas pontas. O flanco é só um
 * talho curvo rente ao corpo.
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
        // o talho abre de cima a baixo: massa escura, corpo na cor da arma, fio
        c.sheet("cerda", Mode.VOID, DARK, 14, 0.5f, 20, 2, 1, 0, Geo.blade(line.scale(-1.5 * big), line, side, 3.0 * big, 0.62 * big, 2));
        c.sheet("lua_corpo", Mode.BODY, m.edge(), 12, 0.45f, 20, 2, 1, 0.5f, Geo.blade(line.scale(-1.45 * big), line, side, 2.9 * big, 0.34 * big, 2));
        c.sheet("fio_quente", Mode.GLOW, WHITE, 9, 0.5f, 20, 1, 1, 0.5f, Geo.blade(line.scale(-1.6 * big), line, side, 3.2 * big, 0.09 * big, 2));
        // o segundo tempo, nas costas dele: o ar cede e a matéria sai inteira por onde a força passou
        Vec3 back = way.scale(0.9);
        c.sheet("onda", Mode.WARP, 0xFFFFFF, 14, 0.4f, 30, 2, 3, 5, Geo.gate(back, way, 0.2, 2.6 * big, 0.9 * big, 7));
        c.sheet("rachadura", Mode.VOID, Ink.ink(dust), 20, 0.5f, 28, 2, 3, 5, Geo.gate(way.scale(-0.15), way, 0.3, 1.7 * big, 0.7 * big, 4));
        c.sheet("coroa", Mode.BODY, m.core(), 11, 0.4f, 28, 1, 2, 5, Geo.gate(back.scale(1.3), way, 0.3, 1.9 * big, 0.16, 6));
        c.jet(debris(made, hot, dust, 16).cone(line, 20, 0.1).delay(1));
        c.jet(debris(made, hot, dust, 22).cone(way.add(0, 0.25, 0).normalize(), 32, 0.25).delay(5));
        c.jet(Stage.smoke(dust, dust, 9).cone(way, 40, 0.3).delay(6).speed(1.4f, 3.6f).size(0.25f, 0.5f));
        c.light(hot, 5, 6, 5);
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
