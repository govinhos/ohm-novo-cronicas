package com.ohm.client.vfx;

import com.ohm.client.render.JavelinView;
import com.ohm.client.vfx.Mats.Mode;
import com.ohm.combat.Javelin;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * 0.10.24: o que o arremesso deixa no mundo. O rastro é um fio que segue a curva do voo, com o ar enrolado nele; no corpo, a ponta sai pelas costas e os pés
 * riscam o chão enquanto ele é levado; na parede, a pedra se abre em volta de onde ele parou. A lança é o próprio modelo ({@link JavelinView}).
 */
final class JavelinScenes {
    private JavelinScenes() {}

    static void mark(Vfx.Mark m) {
        switch (m.n(0)) {
            case Javelin.FLY -> fly(m);
            case Javelin.PREY -> prey(m);
            case Javelin.WALL -> crack(m, 0.6);
            case Javelin.PIN -> crack(m, 1.25);
            case Javelin.BACK -> back(m);
            default -> { }
        }
    }

    /** Onde a ponta está, {@code t} ticks depois de sair, contado do lugar da saída. A mesma conta de combat/Javelin. */
    private static Vec3 path(Vec3 v, double g, double t) { return new Vec3(v.x * t, v.y * t - g * t * (t - 1) / 2, v.z * t); }

    private static void fly(Vfx.Mark m) {
        Vec3 v = m.at(5), d = v.normalize(), s = Geo.side(d), n = s.cross(d).normalize();
        double g = m.v()[8];
        float life = m.n(10);
        int who = m.n(1);
        Stage c = Stage.at(m.at(2)).id(m.id()).while_(() -> JavelinView.flying(who));
        c.sheet("cerda", Mode.VOID, Ink.ink(m.dust()), life, 0.8f, 30, 2, 1, 0, trail(v, g, s, 4.2, 0.26));
        c.sheet("fio_quente", Mode.GLOW, m.edge(), life, 0.8f, 30, 1, 1, 0, trail(v, g, n, 3.0, 0.10));
        c.sheet("fio_quente", Mode.BODY, m.core(), life, 0.7f, 44, 1, 1, 0, (u, w, age, o) -> { // o ar se enrola no caminho dela
            double t = Math.max(0, age - (1 - u) * 5), a = t * 2.1, r = 0.10 + 0.30 * (1 - u), k = (w - 0.5) * 0.07 * Math.sin(Math.PI * u);
            Vec3 p = path(v, g, t);
            double x = Math.cos(a) * (r + k), y = Math.sin(a) * (r + k);
            o[0] = p.x + s.x * x + n.x * y;
            o[1] = p.y + s.y * x + n.y * y;
            o[2] = p.z + s.z * x + n.z * y;
        });
        c.play();
        Stage.at(m.at(2)).id(m.id()) // a mão se abriu: o ar que ela deixou para trás
                .sheet("onda", Mode.WARP, 0xFFFFFF, 8, 0.4f, 28, 2, 2, 0, Geo.gate(d.scale(0.4), d, 0.15, 1.15, 0.4, 5))
                .sheet("cerda", Mode.VOID, Ink.ink(m.dust()), 7, 0.35f, 28, 2, 3, 0, Geo.gate(d.scale(0.2), d, 0.2, 0.85, 0.16, 4))
                .jet(Stage.sparks(m.edge(), m.core(), 6).cone(d, 12, 0.1)).play();
    }

    /** Fita que segue a curva do voo, com {@code late} ticks de cauda, e afina nas duas pontas. */
    private static Geo.Form trail(Vec3 v, double g, Vec3 across, double late, double width) {
        return (u, w, age, o) -> {
            Vec3 p = path(v, g, Math.max(0, age - (1 - u) * late));
            double k = (w - 0.5) * width * Math.sin(Math.PI * Geo.clamp(0.06 + 0.8 * u));
            o[0] = p.x + across.x * k;
            o[1] = p.y + across.y * k;
            o[2] = p.z + across.z * k;
        };
    }

    private static void prey(Vfx.Mark m) {
        Vec3 at = m.at(2), d = m.at(5), s = Geo.side(d);
        Stage.at(at).id(m.id()) // a ponta sai do outro lado
                .sheet("cerda", Mode.VOID, Ink.ink(m.dust()), 10, 0.4f, 20, 3, 1, 0, Geo.blade(d.scale(0.2), d, s, 2.6, 0.34, 2))
                .sheet("fio_quente", Mode.GLOW, m.edge(), 7, 0.35f, 20, 1, 1, 0, Geo.blade(d.scale(0.2), d, Geo.UP, 2.3, 0.10, 2))
                .sheet("onda", Mode.WARP, 0xFFFFFF, 8, 0.4f, 28, 2, 3, 0, Geo.gate(d.scale(0.5), d, 0.2, 1.5, 0.7, 5))
                .sheet("coroa", Mode.BODY, m.core(), 7, 0.35f, 24, 2, 3, 0.5f, Geo.gate(d.scale(0.7), d, 0.12, 0.7, 0.22, 4)).light(m.edge(), 4, 4, 3).play();
        var level = Minecraft.getInstance().level;
        Entity e = level == null ? null : level.getEntity(m.n(9));
        if (e == null) return;
        Vec3 flat = Geo.flat(d);
        int dust = Soil.dust(e.position());
        Stage.at(e.position()).id(m.id()).follow(e, Vec3.ZERO) // levado: os pés riscam o chão
                .jet(Stage.smoke(dust, dust, 7).cone(flat.scale(-1).add(0, 0.4, 0).normalize(), 26, 0.2).over(7).speed(1, 2.4f).size(0.18f, 0.36f))
                .jet(Stage.chunks(e.position(), 6).cone(flat.scale(-1).add(0, 0.8, 0).normalize(), 28, 0.2).over(6).speed(1.6f, 3.4f)).play();
    }

    /** Pedra que se abre em volta do lugar: aro baixo, lascas para fora e o pó que escorre. */
    private static void crack(Vfx.Mark m, double big) {
        Vec3 at = m.at(2), d = m.at(5), out = d.scale(-1);
        int rock = 0x9A948A, dark = 0x3A3630;
        Stage c = Stage.at(at).id(m.id());
        for (int i = 0; i < 5; i++) { // rachas que correm pela face
            double a = i * Math.PI * 2 / 5 + Geo.rnd(m.id(), i) * 0.9;
            Vec3 s = Geo.side(d), n = s.cross(d).normalize(), r = s.scale(Math.cos(a)).add(n.scale(Math.sin(a)));
            c.sheet("cerda", Mode.VOID, 0x1C1512, 30, 0.6f, 14, 2, 1, 0, Geo.blade(out.scale(0.03), r, r.cross(d).normalize(), big * (0.7 + 0.6 * Geo.rnd(m.id(), i + 7)), 0.13 * big, 2));
        }
        c.sheet("coroa", Mode.BODY, rock, 11, 0.4f, 34, 3, 4, 0, Geo.gate(out.scale(0.05), out, 0.15, 1.05 * big, 0.30 * big, 4));
        if (big > 1) c.sheet("onda", Mode.WARP, 0xFFFFFF, 9, 0.4f, 32, 2, 3, 0, Geo.gate(out.scale(0.1), out, 0.3, 1.9, 0.6, 6));
        c.jet(Stage.shards(rock, dark, (float) (9 * big)).cone(out, 48, 0.2)).jet(Stage.smoke(rock, dark, (float) (4 * big)).cone(out, 50, 0.25).speed(0.8f, 2)).play();
    }

    /** Arrancada: pouco pó, e o fio que a puxa de volta. */
    private static void back(Vfx.Mark m) {
        Vec3 at = m.at(2), d = m.at(5);
        Stage.at(at).id(m.id()).sheet("cerda", Mode.VOID, Ink.ink(m.dust()), 7, 0.35f, 22, 2, 2, 0, Geo.gate(d.scale(-0.4), d.scale(-1), 0.1, 0.5, 0.14, 3))
                .jet(Stage.shards(m.edge(), m.core(), 5).cone(d.scale(-1), 26, 0.1)).play();
    }
}
