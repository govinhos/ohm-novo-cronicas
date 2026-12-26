package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import com.ohm.combat.Powers;
import net.minecraft.world.phys.Vec3;

/**
 * 0.10.16 · o ar do Shunpo: o que fica onde o corpo saiu, o que risca o caminho e o que se abre onde ele chega. O corpo e as silhuetas são de
 * {@code client/render/Shunpo}. Quatro matérias, uma por Manifestação; as folhas são estreitas e somem antes do primeiro golpe, para não
 * cobrir ninguém. Poeira só na origem, e da cor do chão dali.
 */
final class ShunpoScene {
    private ShunpoScene() {}

    /** quem, poder, origem xyz, destino xyz, alvo */
    static boolean play(Vfx.Mark m) {
        Vec3 from = m.at(2), to = m.at(5), way = to.subtract(from);
        double len = Math.max(0.5, way.length());
        Vec3 d = way.scale(1 / len), side = Geo.side(d), up = side.cross(d).normalize(), chest = new Vec3(0, 1, 0);
        Powers.Power p = Powers.Power.byId(m.n(1));
        int dust = Soil.dust(from);
        // partida: o chão cede sob o pé e o pó abre baixo
        Stage a = Stage.at(from).id(m.id());
        a.sheet("coroa", Mode.BODY, dust, 13, 0.4f, 36, 3, 4, 2, Geo.ring(0.04, 0.2, 1.5, 0.45, 4, 0.4));
        a.jet(Stage.smoke(dust, dust, 9).ring(0.35).speed(1.6f, 3.4f).size(0.22f, 0.45f).delay(2)).jet(Stage.chunks(from, 6).ring(0.3).speed(1.6f, 3.6f).delay(2));
        // caminho: três riscos finos, um por vez, que correm atrás do corpo
        int line = switch (p) { case AETHR -> 0xBFAEFF; case ORUN -> 0xCFEDE4; case NHAR -> 0x1A0C20; default -> 0xE9E1D2; };
        for (int i = 0; i < 3; i++) {
            Vec3 off = side.scale(0.34 * (i - 1)).add(up.scale(i == 1 ? 0.35 : -0.12));
            a.sheet(i == 1 ? "fio_quente" : "cerda", p == Powers.Power.NHAR || i != 1 ? Mode.VOID : Mode.BODY, i == 1 ? line : Ink.ink(line), 7, 0.35f, 30, 2, 1, 2 + 0.7f * i,
                    Geo.blade(chest.add(off).add(d.scale(0.5)), d, i == 1 ? up : side, len * (0.92 - 0.1 * i), i == 1 ? 0.10 : 0.26, 3));
        }
        switch (p) {
            case AETHR -> { // o espaço se rasga em pé e o corpo passa por dentro
                a.sheet("rachadura", Mode.VOID, 0x120A2C, 9, 0.5f, 8, 8, 1, 1, Geo.blade(new Vec3(0, -0.2, 0), Geo.UP, side, 2.5, 1.0, 2));
                a.sheet("fio_quente", Mode.GLOW, 0xBFAEFF, 8, 0.45f, 24, 1, 1, 1, Geo.blade(new Vec3(0, -0.2, 0), Geo.UP, side, 2.5, 0.16, 2));
                a.sheet("dobra", Mode.WARP, 0xFFFFFF, 9, 0.5f, 28, 2, 2, 1, Geo.gate(chest, Geo.flat(d), 1.3, 0.2, 0.7, 6));
            }
            case ORUN -> { // o vento se enrola no corpo antes de levá-lo
                for (int i = 0; i < 2; i++) a.sheet("cerda", Mode.BODY, i == 0 ? 0xDDF2EA : 0x8FBDB2, 11, 0.45f, 48, 2, 1, 0.5f + i, Geo.helix(Vec3.ZERO, 0.9, 0.35, 2.6, 1.6, 0.28, 6, Math.PI * i));
                a.sheet("onda", Mode.WARP, 0xFFFFFF, 8, 0.45f, 30, 2, 3, 1, Geo.ring(0.3, 0.3, 1.5, 0.6, 5, 0.7));
            }
            case NHAR -> { // a sombra fica de pé um instante e se desfaz em farrapos
                for (int i = 0; i < 4; i++) { double t = i * Math.PI / 2 + 0.4; Vec3 o = new Vec3(Math.cos(t), 0, Math.sin(t)); a.sheet("cerda_larga", Mode.VOID, 0x120818, 13, 0.4f, 18, 3, 1, 1 + i * 0.6f, Geo.blade(o.scale(0.25), Geo.UP.add(o.scale(0.35)).normalize(), Geo.side(o), 1.9 + 0.25 * i, 0.42, 4)); }
                a.jet(Stage.smoke(0x1C1024, 0x2C1C34, 6).ball(0.35).speed(0.3f, 1).life(9, 16).delay(2));
            }
            default -> a.sheet("onda", Mode.WARP, 0xFFFFFF, 7, 0.4f, 28, 2, 2, 2, Geo.gate(chest, d, 0.2, 1.1, 0.5, 4)); // só o ar que fechou atrás dele
        }
        boolean shown = a.play();
        // chegada: abre atrás do corpo, nunca entre ele e o alvo
        Stage b = Stage.at(to);
        switch (p) {
            case AETHR -> b.sheet("fio_quente", Mode.GLOW, 0xD6CBFF, 7, 0.4f, 24, 1, 1, 5, Geo.blade(new Vec3(0, -0.1, 0).subtract(Geo.flat(d).scale(0.45)), Geo.UP, side, 2.2, 0.14, 2))
                    .sheet("dobra", Mode.WARP, 0xFFFFFF, 8, 0.45f, 28, 2, 2, 5, Geo.gate(chest, Geo.flat(d), 0.2, 1.3, 0.6, 4));
            case ORUN -> b.sheet("cerda", Mode.BODY, 0xCDEBE0, 9, 0.4f, 40, 2, 1, 5, Geo.helix(new Vec3(0, -0.2, 0), 0.5, 1.2, 0.7, 1.2, 0.24, 5, 0));
            case NHAR -> b.sheet("cerda_larga", Mode.VOID, 0x140A1A, 9, 0.35f, 28, 3, 1, 4.5f, Geo.arc(chest, d.scale(-1), side, 1.1, 0.5, -1.2, 1.2, 3, 0.3));
            default -> b.sheet("cerda", Mode.VOID, Ink.ink(0xB9AE9C), 7, 0.35f, 28, 2, 1, 5, Geo.arc(chest, d.scale(-1), side, 0.95, 0.24, -1.1, 1.1, 2.5f, 0.2));
        }
        b.play();
        return shown;
    }
}
