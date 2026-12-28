package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import com.ohm.combat.Powers;
import com.ohm.combat.WeaponFx;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * As Manifestações em Photon. {@link Stuff} diz de que é feita a energia; as formas da tabela ({@link Powers.Shape}) dizem onde ela está, com
 * as medidas do servidor. As ações que mais identificam cada via têm cena própria. Peças inteiras das malhas do OHM (osso, raiz, placa,
 * cristal, pedra) continuam e a cena se soma a elas; onde a malha só repetia a mesma energia em faixas chapadas, a cena toma o lugar dela.
 */
final class PowerScenes {
    /**
     * Matéria de uma energia. {@code sky} é o pincel que sobe, {@code floor} o que se deita; {@code body} quanto a matéria pega a luz do lugar.
     */
    private record Stuff(String sky, String floor, Mode body, int deep, int core, int edge, Mode line) {}
    /** Na ordem de {@code PowerShapes.Matter}. */
    private static final Stuff[] ALL = {
            new Stuff("dobra", "dobra", Mode.VOID, 0x2C2050, 0xB79AF0, 0xF8F0DE, Mode.GLOW),     // fenda
            new Stuff("chama", "chama", Mode.GLOW, 0x7A2E1E, 0xC8573A, 0xFFE4C0, Mode.GLOW),     // fogo
            new Stuff("tendao", "tendao", Mode.BODY, 0x5E4A32, 0x8FAE6A, 0xD8E4A8, Mode.GLOW),   // raiz
            new Stuff("fumo", "fumo", Mode.BODY, 0xC8D2D2, 0xE6ECEC, 0xFFFFFF, Mode.VEIL),       // vapor
            new Stuff("garra", "tendao", Mode.VOID, 0x3A1C22, 0x8E4A44, 0xEDE1C8, Mode.GLOW),    // garra
            new Stuff("corte_peso", "corte_peso", Mode.BODY, 0x57483C, 0xCFC0A2, 0xEDE1C8, Mode.VEIL), // placa
            new Stuff("agua", "agua", Mode.BODY, 0x2E5A54, 0x6FA79A, 0xF1F7F2, Mode.VEIL),       // água
            new Stuff("corte_peso", "corte_peso", Mode.BODY, 0x6B5138, 0xA58560, 0xCDBB95, Mode.VEIL), // terra
            new Stuff("onda", "onda", Mode.VEIL, 0x9FB8A6, 0xE4EEDD, 0xFFFFFF, Mode.VEIL),       // vento
            new Stuff("gelo", "gelo", Mode.BODY, 0x9CC8BC, 0xCFE9E0, 0xFFFFFF, Mode.GLOW),       // gelo
            new Stuff("agua", "agua", Mode.BODY, 0x4E3C2A, 0x6A5238, 0x8C7352, Mode.BODY),       // barro
            new Stuff("chama", "corte_peso", Mode.BODY, 0x3A3432, 0xC8573A, 0xFFE4C0, Mode.GLOW), // escória
            new Stuff("onda", "onda", Mode.VEIL, 0xC8573A, 0xFFB98A, 0xFFE4C0, Mode.GLOW),       // térmica
            new Stuff("fumo", "fumo", Mode.BODY, 0x8F7C58, 0xCDBB95, 0xF1F7F2, Mode.VEIL),       // areia
            new Stuff("tinta", "tinta", Mode.VOID, 0x16131C, 0x2C2050, 0x9FB8A6, Mode.GLOW)};    // tinta
    private static final int RIFT = 0, FIRE = 1, ROOT = 2, VAPOR = 3, CLAW = 4, PLATE = 5, WATER = 6, EARTH = 7, WIND = 8, ICE = 9, MUD = 10, SLAG = 11, THERMAL = 12, SAND = 13, INK = 14;
    private static final int IVORY = 0xF8F0DE, VIOLET = 0xB79AF0, NIGHT = 0x2C2050, STONE = 0x9A8E80, BONE = 0xEDE1C8, SINEW = 0x8E4A44;

    private PowerScenes() {}

    /** Matérias sem corpo sólido: a malha antiga delas era a mesma energia desenhada duas vezes. */
    private static boolean airy(int matter) { return switch (matter) { case RIFT, FIRE, VAPOR, WATER, WIND, THERMAL, SAND, INK -> true; default -> false; }; }

    /** Verdadeiro quando a cena diz tudo o que a malha antiga dizia. */
    static boolean mark(Vfx.Mark m, int matter) {
        return switch (m.kind()) {
            case WeaponFx.FORM -> { form(m, matter); yield airy(matter); }
            case WeaponFx.TRAIL -> { trail(m); yield alone(m.n(0), m.n(1)) || m.n(0) == 1 && m.n(1) == 13 && m.n(2) >= 5 || m.n(0) == 2 && m.n(1) >= 16 && m.n(2) >= 10 || (m.n(0) == 1 || m.n(0) == 3) && m.n(1) >= 19; }
            case WeaponFx.WEIGHT -> { weight(m); yield true; }
            case WeaponFx.AXIS -> { axis(m); yield true; }
            case WeaponFx.RETURN -> { back(m); yield true; }
            case WeaponFx.THREAD -> { thread(m, matter); yield airy(matter); }
            case WeaponFx.PACT -> { pact(m); yield false; }
            default -> false;
        };
    }

    /** Técnicas cuja cena própria substitui a malha: Aethr 15 a 18; em Orun, fogo, água, vento, vapor, térmica e areia. */
    private static boolean alone(int power, int k) { return power == 1 && k >= 15 && k <= 18 || power == 2 && (k == 16 || k == 17 || k == 19 || k == 20 || k == 24 || k == 25); }

    // ------------------------------------------------------------------ golpes da tabela
    private static void form(Vfx.Mark m, int matter) {
        float[] v = m.v();
        Powers.Shape[] shapes = Powers.Shape.values();
        Powers.Shape shape = shapes[Math.min(shapes.length - 1, Math.max(0, m.n(1)))];
        Stuff f = ALL[matter];
        Vec3 at = m.at(2), d = Geo.flat(m.at(5)), s = Geo.side(d), y = new Vec3(0, 0.07, 0), mid = new Vec3(0, 0.95, 0);
        double a = v[8], b = v[9];
        float life = Math.max(8, v[11] + 5);
        Stage c = Stage.at(at).id(m.id());
        switch (shape) {
            case LINE -> {
                c.sheet(f.floor, f.body, f.deep, life, 0.5f, 26, 2, 2, 0, Geo.lane(y, d, a, b * 1.6, 5, 0));
                if (matter == RIFT) { // o ar abre: vão escuro no meio, duas bordas acesas, imagem puxada em volta
                    c.sheet("dobra", Mode.VOID, NIGHT, life, 0.45f, 26, 3, 2, 0, Geo.blade(mid, d, Geo.UP, a, b * 1.5, 4)).sheet("corte_luz", Mode.GLOW, IVORY, life, 0.4f, 26, 2, 1, 0, Geo.blade(mid.add(0, b * 0.55, 0), d, Geo.UP, a, 0.3, 4)).sheet("corte_luz", Mode.GLOW, VIOLET, life, 0.4f, 26, 2, 1, 0, Geo.blade(mid.add(0, -b * 0.55, 0), d, Geo.UP, a, 0.3, 4)).sheet("dobra", Mode.WARP, 0xFFFFFF, life, 0.5f, 20, 3, 2, 0, Geo.blade(mid, d, Geo.UP, a, b * 2.6, 4));
                } else {
                    double h = tall(matter);
                    c.sheet(f.sky, f.body, f.core, life, 0.45f, 30, 4, 3, 0, Geo.wall(y, d.add(s.scale(0.05)), a, h, 5, 0.25, m.id())).sheet(f.sky, f.line, f.edge, life - 2, 0.35f, 30, 3, 3, 1, Geo.wall(y, d.add(s.scale(-0.05)), a, h * 0.75, 5, -0.25, m.id() + 5));
                    if (matter == CLAW || matter == PLATE) for (int i = -1; i <= 1; i++) c.sheet("garra", Mode.GLOW, i == 0 ? f.edge : f.core, life, 0.4f, 24, 2, 1, i + 1, Geo.blade(mid.add(s.scale(i * b * 0.45)).add(0, 0.15 * i, 0), d, Geo.UP, a, 0.35, 4));
                }
                burst(c, matter, at, (float) (6 + a * 1.5), d, 20, b * 0.4);
            }
            case ARC -> {
                double w = Math.min(1.1, a * 0.4), half = Math.min(Math.PI, b);
                c.sheet(f.sky, f.body, f.deep, life, 0.45f, 40, 4, 2, 0, Geo.arc(mid, d, s, a * 0.98, w * 1.3, -half, half, 5, 0.25)).sheet(f.sky, f.line, f.core, life, 0.4f, 40, 3, 2, 0.6f, Geo.arc(mid.add(0, 0.1, 0), d, s, a, w * 0.75, -half, half, 5, -0.15)).sheet("corte_luz", f.line, f.edge, life - 2, 0.4f, 40, 1, 1, 0, Geo.arc(mid, d, s, a, 0.15, -half, half, 4, 0));
                if (matter == RIFT || matter == THERMAL) c.sheet("dobra", Mode.WARP, 0xFFFFFF, life, 0.5f, 30, 3, 2, 0, Geo.arc(mid, d, s, a * 1.03, w * 1.6, -half, half, 5, 0));
                burst(c, matter, at, 14, half > 2 ? null : d, 55, a * 0.5);
            }
            case RING -> {
                c.sheet(f.floor, f.body, f.deep, life, 0.45f, 44, 3, 4, 0, Geo.ring(0.07, 0.3, a, Math.min(1.3, a * 0.5), 6, tall(matter) * 0.5)).sheet(f.sky, f.line, f.core, life - 1, 0.4f, 44, 2, 5, 1, Geo.ring(0.12, 0.2, a, Math.min(0.7, a * 0.3), 6, tall(matter) * 0.8)).sheet("onda", f.line, f.edge, life - 2, 0.35f, 44, 1, 4, 0, Geo.ring(0.10, 0.2, a, 0.14, 6, 0));
                if (matter == RIFT) c.sheet("dobra", Mode.WARP, 0xFFFFFF, life, 0.5f, 36, 3, 4, 0, Geo.dome(Vec3.ZERO, a, a * 0.3, 8, 0.02, 1.4));
                burst(c, matter, at, 16, null, 0, a * 0.7);
            }
            case CROSS -> {
                for (int h = -1; h <= 1; h += 2) {
                    Vec3 way = s.scale(h).add(0, 0.62, 0).normalize(), from = mid.add(0, 0.1, 0).subtract(way.scale(a / 2)), across = d.cross(way).normalize();
                    float wait = h < 0 ? 0 : 2;
                    c.sheet(matter == RIFT ? "dobra" : f.sky, f.body, f.deep, life, 0.4f, 26, 3, 1, wait, Geo.blade(from.add(d.scale(0.15)), way, across, a, 0.9, 3)).sheet("corte_luz", Mode.GLOW, h < 0 ? f.core : f.edge, life - 2, 0.35f, 26, 3, 1, wait, Geo.blade(from, way, across, a * 1.05, 0.55, 3)).sheet(f.sky, f.line, f.core, life, 0.4f, 26, 3, 1, wait, Geo.blade(from, way, way.cross(across).normalize(), a, 0.7, 3));
                }
                burst(c, matter, at.add(mid), 12, d, 45, 0.3);
            }
            case PILLAR -> {
                double h = Math.max(1.2, b);
                c.sheet(f.sky, f.body, f.deep, life, 0.5f, 28, 5, 3, 0, Geo.tube(y, a * 0.95, a * 0.55, h, 4, 1.4)).sheet(f.sky, f.line, f.core, life - 1, 0.4f, 28, 4, 3, 1, Geo.tube(y, a * 0.6, a * 0.35, h * 1.15, 5, -1.8)).sheet(f.floor, f.body, f.deep, life + 4, 0.5f, 32, 2, 4, 0, Geo.ring(0.07, 0.2, a, a * 0.6, 4, 0));
                for (int i = 0; i < 3; i++) c.sheet("tendao".equals(f.sky) ? "tendao" : "corte_luz", f.line, f.edge, life, 0.45f, 26, 2, 1, i, Geo.helix(y, a * 0.95, a * 0.45, h * 1.1, 0.9, 0.35, 6, i * 2.1));
                if (matter == RIFT || matter == THERMAL) c.sheet("dobra", Mode.WARP, 0xFFFFFF, life, 0.5f, 24, 4, 2, 0, Geo.tube(y, a * 1.2, a * 0.8, h, 3, 0.5));
                burst(c, matter, at, 16, Geo.UP, 30, a * 0.6);
                c.light(f.core, matter == FIRE || matter == SLAG ? 9 : 5, (float) a + 4, 7);
            }
            case ZONE -> {
                c.sheet(f.floor, f.body, f.deep, life, 0.7f, 40, 4, 4, 0, Geo.ring(0.06, 0.2, a, a, 7, 0)).sheet(f.sky, f.line, f.core, life, 0.65f, 44, 2, 6, 1, Geo.ring(0.08, a * 0.5, a, 0.3, 7, tall(matter) * 0.6));
                burst(c, matter, at, 18, null, 0, a * 0.8);
            }
            default -> burst(c, matter, at.add(mid), 8, null, 0, 0.3);
        }
        c.play();
    }

    private static double tall(int matter) { return switch (matter) { case FIRE, THERMAL, VAPOR -> 1.5; case WATER, WIND, SAND -> 1.25; case RIFT, INK -> 0.7; case CLAW -> 0.8; default -> 1; }; }

    /** O que se solta da matéria. Sem direção, sai do aro para fora. */
    static void burst(Stage c, int matter, Vec3 at, float n, Vec3 d, double angle, double r) {
        switch (matter) {
            case RIFT -> c.jet(aim(new Stage.Jet("lasca", Mode.BODY, STONE, 0x6E6358, n * 0.6f).size(0.05f, 0.14f).speed(0.4f, 1.6f).life(14, 26).fall(-0.12f).spin(120), d, angle, r)).jet(aim(Stage.motes(IVORY, VIOLET, n), d, angle, r));
            case FIRE, SLAG -> { c.jet(aim(Stage.sparks(0xFFE4C0, 0xC8573A, n), d, angle, r)).jet(aim(Stage.smoke(0x4A3A34, 0x6A5A50, n * 0.35f).fall(-0.12f), d, angle, r)).jet(aim(Stage.motes(0xFFB070, 0xC8573A, n * 0.7f).fall(-0.15f), d, angle, r)).light(0xE07040, 7, 6, 8); if (matter == SLAG) c.jet(Stage.chunks(at, n * 0.4f).ring(Math.max(0.2, r))); }
            case ROOT -> c.jet(aim(new Stage.Jet("lasca", Mode.BODY, 0x8FAE6A, 0x5E7A42, n).size(0.05f, 0.12f).speed(1, 3).life(18, 34).fall(0.25f).spin(260), d, angle, r)).jet(Stage.chunks(at, n * 0.4f).ring(Math.max(0.2, r)));
            case VAPOR, THERMAL -> c.jet(aim(Stage.smoke(0xE6ECEC, 0xFFFFFF, n * 0.8f).fall(-0.1f).speed(1, 3.5f), d, angle, r));
            case CLAW -> c.jet(aim(new Stage.Jet(Mats.SMOKE, Mode.BODY, 0x3A2028, 0x57303A, n * 0.5f).size(0.2f, 0.45f).life(14, 24).grow(1.6f), d, angle, r)).jet(aim(Stage.shards(BONE, SINEW, n * 0.5f), d, angle, r));
            case PLATE -> c.jet(aim(new Stage.Jet("lasca", Mode.BODY, BONE, 0x9A8A70, n * 0.8f).size(0.06f, 0.15f).speed(2, 5).life(12, 22).fall(1).spin(400), d, angle, r));
            case WATER, MUD -> c.jet(aim(new Stage.Jet(Mats.MOTE, Mode.BODY, matter == MUD ? 0x5A4630 : 0xBFE0D6, matter == MUD ? 0x3E2E1E : 0x6FA79A, n * 1.5f).size(0.05f, 0.13f).speed(2, 5.5f).life(10, 20).fall(1.1f), d, angle, r)).jet(aim(Stage.smoke(matter == MUD ? 0x6A5238 : 0xE4F0EC, 0xC8DCD4, n * 0.2f), d, angle, r));
            case EARTH -> c.jet(d == null ? Stage.chunks(at, n).ring(Math.max(0.2, r)) : Stage.chunks(at, n).cone(d.add(0, 0.8, 0).normalize(), 35, r)).jet(aim(Stage.smoke(Soil.dust(at), 0x8F7C58, n * 0.5f), d, angle, r));
            case WIND -> c.jet(aim(Stage.sparks(0xFFFFFF, 0xE4EEDD, n).fall(0).speed(5, 10), d, angle, r)).jet(aim(Stage.smoke(0xE4EEDD, 0xFFFFFF, n * 0.3f), d, angle, r));
            case ICE -> c.jet(aim(Stage.shards(0xFFFFFF, 0xCFE9E0, n * 1.2f), d, angle, r)).jet(aim(Stage.smoke(0xE8F6F2, 0xFFFFFF, n * 0.3f).fall(0.04f), d, angle, r));
            case SAND -> c.jet(aim(Stage.smoke(0xCDBB95, 0x8F7C58, n * 0.8f).speed(2, 5), d, angle, r)).jet(aim(Stage.sparks(0xF1E4C0, 0xCDBB95, n).fall(0.2f), d, angle, r));
            default -> c.jet(aim(new Stage.Jet("lasca", Mode.VOID, 0x16131C, 0x2C2050, n).size(0.06f, 0.18f).speed(0.8f, 2.4f).life(14, 28).spin(200), d, angle, r)).jet(aim(Stage.motes(0x9FB8A6, 0xECE6D6, n * 0.4f), d, angle, r));
        }
    }
    private static Stage.Jet aim(Stage.Jet j, Vec3 d, double angle, double r) { return d == null ? j.ring(Math.max(0.15, r)) : j.cone(d, angle, Math.max(0.05, r)); }

    // ------------------------------------------------------------------ Aethr
    private static Entity who(int id) { var l = Minecraft.getInstance().level; return l == null ? null : l.getEntity(id); }

    /** Peso Suspenso: 0 a massa espera em volta do corpo, 1 ela volta de uma vez, 2 acabou. */
    private static void weight(Vfx.Mark m) {
        Entity e = who(m.n(0));
        int phase = m.n(1);
        if (e == null || phase == 2) return;
        float life = Math.max(8, m.v()[2]);
        if (phase == 0) {
            Vec3 hip = new Vec3(0, 0.9, 0);
            Stage.at(e.position()).id(m.id()).follow(e, Vec3.ZERO)
                    .sheet("dobra", Mode.WARP, 0xFFFFFF, life, 0.92f, 28, 4, 2, 0, Geo.dome(hip, 0.5, 1.15, 8, -1.2, 1.4))
                    .sheet("dobra", Mode.VEIL, VIOLET, life, 0.9f, 32, 2, 3, 0, Geo.arc(hip, new Vec3(1, 0.25, 0).normalize(), new Vec3(0, 0, 1), 1.05, 0.22, 0, Math.PI * 2, 10, 0))
                    .sheet("corte_luz", Mode.VEIL, IVORY, life, 0.9f, 32, 2, 2, 3, Geo.arc(hip, new Vec3(1, -0.3, 0).normalize(), new Vec3(0, 0.2, 1).normalize(), 0.9, 0.12, Math.PI * 2, 0, 12, 0))
                    .jet(new Stage.Jet("lasca", Mode.BODY, STONE, 0x6E6358, 10).ring(0.9).speed(0, 0.05f).size(0.05f, 0.12f).life(life * 0.7f, life * 0.95f).drag(0).swirl(0.5f).from(new Vec3(0, 0.6, 0)).spin(40).grow(1)) // a poeira parada
                    .jet(Stage.motes(IVORY, VIOLET, 8).ring(0.8).speed(0, 0.1f).life(20, 36).over(Math.min(60, life * 0.6f)).swirl(-0.8f).from(hip)).play();
            return;
        }
        // a massa volta: o que flutuava é puxado para dentro, desce numa coluna e só então o chão responde
        Vec3 at = e.position(), hip = new Vec3(0, 1, 0);
        Stage c = Stage.at(at).id(m.id())
                .sheet("dobra", Mode.WARP, 0xFFFFFF, 9, 0.5f, 32, 5, 3, 0, Geo.dome(hip, 3, 0.4, 4, -1.4, 1.45))
                .sheet("pressao", Mode.VEIL, VIOLET, 7, 0.4f, 34, 4, 3, 0, Geo.dome(hip, 2.6, 0.35, 4, -0.9, 1.3))
                .sheet("pressao", Mode.VOID, NIGHT, 11, 0.5f, 34, 5, 3, 2, Geo.fall(1.5, 0.75, 4.6, 3, 0.8))
                .sheet("corte_luz", Mode.GLOW, IVORY, 8, 0.4f, 30, 4, 4, 2, Geo.fall(0.9, 0.5, 4.2, 3, -1.6))
                .sheet("coroa", Mode.GLOW, VIOLET, 11, 0.35f, 44, 3, 4, 4, Geo.ring(0.05, 0.3, 2, 0.6, 4, 0.7))
                .sheet("onda", Mode.GLOW, IVORY, 11, 0.3f, 44, 2, 4, 4, Geo.ring(0.08, 0.3, 2, 0.35, 5, 0.1))
                .sheet("rachadura", Mode.VOID, 0x120C22, 24, 0.7f, 2, 2, 1, 4, Geo.ground(new Vec3(0, 0.07, 0), new Vec3(0, 0, 1), 2, 2))
                .sheet("dobra", Mode.WARP, 0xFFFFFF, 9, 0.4f, 36, 4, 3, 4, Geo.dome(Vec3.ZERO, 0.3, 2.6, 5, 0.02, 1.4));
        for (int i = 0; i < 3; i++) c.sheet("tendao", Mode.GLOW, i == 1 ? IVORY : VIOLET, 7, 0.4f, 22, 2, 1, 0, Geo.helix(new Vec3(0, 0.2, 0), 2.3, 0.3, 1.2, 0.6, 0.25, 4, i * 2.1)); // os fios que o chamam
        c.jet(new Stage.Jet("lasca", Mode.BODY, STONE, 0x6E6358, 20).ring(2.2).from(hip).speed(-9, -6).drag(0).life(4, 6).size(0.07f, 0.16f).spin(300)).jet(Stage.chunks(at, 14).ring(0.9).speed(1.5f, 4).delay(4)).jet(Stage.smoke(Soil.dust(at), STONE, 10).ring(0.9).delay(4).speed(1.5f, 3.5f)).light(VIOLET, 7, 6, 7).play();
    }

    /** Eixo Desviado: a trajetória dobra num ponto do ar. */
    private static void axis(Vfx.Mark m) {
        if (m.v()[1] < 0.5f) return;
        Vec3 d = new Vec3(0, 0, 1);
        Stage.at(m.at(2)).id(m.id()).sheet("dobra", Mode.WARP, 0xFFFFFF, 11, 0.4f, 24, 3, 2, 0, Geo.dome(Vec3.ZERO, 0.2, 1.2, 5, -1.4, 1.4)).sheet("corte_luz", Mode.GLOW, IVORY, 9, 0.3f, 26, 2, 1, 0, Geo.arc(Vec3.ZERO, d, new Vec3(1, 0.4, 0).normalize(), 0.9, 0.3, -2, 1.2, 3, 0)).sheet("dobra", Mode.GLOW, VIOLET, 11, 0.3f, 26, 2, 2, 1, Geo.arc(Vec3.ZERO, d, new Vec3(1, -0.5, 0).normalize(), 0.7, 0.3, 2.4, -1, 4, 0)).jet(Stage.motes(IVORY, VIOLET, 10).ball(0.2).speed(1, 2.5f)).light(VIOLET, 4, 4, 4).play();
    }

    /** Ponto de Retorno: o corpo passa por um corredor que se fecha atrás dele. */
    private static void back(Vfx.Mark m) {
        Vec3 a = m.at(0), b = m.at(3).subtract(a), d = b.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : b.normalize();
        Stage.at(a).id(m.id()).sheet("dobra", Mode.VOID, NIGHT, 14, 0.3f, 30, 3, 3, 0, Geo.cord(Vec3.ZERO, b, 0.9, 4, 0.1, 0.05)).sheet("corte_luz", Mode.GLOW, IVORY, 10, 0.3f, 30, 2, 1, 0, Geo.cord(Vec3.ZERO, b, 0.3, 3, 0.1, 0.12)).sheet("onda", Mode.GLOW, VIOLET, 12, 0.3f, 26, 2, 2, 0, Geo.gate(Vec3.ZERO, d, 1, 0.1, 0.25, 7)).sheet("onda", Mode.GLOW, IVORY, 12, 0.3f, 26, 2, 2, 2, Geo.gate(b, d, 0.1, 1.1, 0.25, 6)).sheet("dobra", Mode.WARP, 0xFFFFFF, 12, 0.4f, 24, 3, 2, 2, Geo.dome(b, 0.2, 1.4, 6, -1.3, 1.4)).jet(Stage.motes(IVORY, VIOLET, 12).ball(0.4)).play();
    }

    // ------------------------------------------------------------------ técnicas com desenho próprio
    private static void trail(Vfx.Mark m) {
        float[] v = m.v();
        int power = m.n(0), k = m.n(1), phase = m.n(2);
        Vec3 at = m.at(4), b = m.at(7).subtract(at), d = b.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : b.normalize();
        double a = v[10];
        float life = Math.max(6, v[11]);
        Entity e = who(m.n(3));
        Stage c = Stage.at(at).id(m.id());
        if ((phase == 16 || phase == 17) && power <= 3 && k >= 16 && !(power == 3 && k == 23)) BondScenes.play(c, power, k, phase == 17, d, life, e);
        else if (power == 2 && k >= 16 && phase >= 10) OrunScenes.play(k, phase - 10, at, b, d, a, life, m.id());
        else if (power == 1 && k >= 19) AethrScenes.play(c, k, phase - 10, at, b, d, a, life, e);
        else if (power == 3 && k >= 19) NharScenes.play(k, phase - 10, at, b, d, a, life, m.id(), e);
        else if (power == 1) aethr(c, m, k, phase, b, d, a, life, e);
        else if (power == 2) orun(c, m, k, phase, at, b, d, a, life, e);
        else if (power == 3) nhar(c, m, k, phase, at, b, d, a, life, e);
        else avesso(c, k, b, d, life, e);
    }

    /**
     * Queda do Firmamento da amostra (0.10.11). Fase 5: o chão marcado, os fios que sobem e o céu que se abre em cima dele; no fim o céu
     * inteiro desce. Fase 6, no tick do dano: o choque.
     */
    private static void sky(Stage c, Vec3 at, int phase, double a, float life) {
        double top = 9;
        Vec3 up = new Vec3(0, top, 0), f = new Vec3(1, 0, 0.2).normalize(), s = new Vec3(-0.2, 0, 1).normalize();
        if (phase == 6) {
            c.sheet("dobra", Mode.WARP, 0xFFFFFF, 14, 0.4f, 40, 5, 3, 0, Geo.dome(Vec3.ZERO, 0.6, a * 1.8, 6, 0.02, 1.45)).sheet("pressao", Mode.VEIL, IVORY, 12, 0.35f, 40, 4, 3, 0, Geo.dome(Vec3.ZERO, 0.4, a * 1.25, 5, 0.02, 1.35));
            for (int i = 0; i < 3; i++) c.sheet("onda", i == 1 ? Mode.VOID : Mode.GLOW, i == 0 ? IVORY : i == 1 ? NIGHT : VIOLET, 14 + 3 * i, 0.4f, 48, 3, 5, 1.5f * i, Geo.ring(0.08 + 0.05 * i, 0.4, a * (1.0 + 0.35 * i), 1.1, 6 + i, 0.8 - 0.2 * i));
            c.sheet("estalo", Mode.GLOW, IVORY, 6, 0.3f, 48, 2, 6, 0, Geo.ring(0.15, 0.3, a * 1.1, 0.8, 4, 0.3)).sheet("cerda_larga", Mode.VOID, 0x120C22, 12, 0.35f, 36, 5, 3, 0, Geo.tube(Vec3.ZERO, a * 0.8, a * 0.2, 6, 2, 1.5)).sheet("fio_quente", Mode.GLOW, IVORY, 7, 0.3f, 36, 3, 5, 0, Geo.tube(Vec3.ZERO, a * 0.5, a * 0.1, 8, 2, -1.2));
            for (int i = 0; i < (c.has(1) ? 9 : 5); i++) { // o céu quebra no chão: as placas saltam para fora e caem
                double t0 = i * 0.698 + 0.2, v0 = 0.20 + 0.16 * Geo.rnd(71, i), up0 = 0.34 + 0.22 * Geo.rnd(72, i);
                c.sheet("abobada", i % 3 == 0 ? Mode.GLOW : Mode.VOID, i % 3 == 0 ? VIOLET : NIGHT, 24, 0.7f, 2, 2, 1, 0, AethrScenes.plate(t -> { double q = a * 0.45 + v0 * t, y = Math.max(0.1, 0.4 + up0 * t - 0.022 * t * t); return new Vec3(Math.cos(t0) * q, y, Math.sin(t0) * q); }, 0.4 + 0.4 * Geo.rnd(73, i), 80 + i, 0.25));
            }
            c.sheet("rachadura", Mode.VOID, 0x120C22, 30, 0.7f, 2, 2, 1, 0, Geo.ground(new Vec3(0, 0.07, 0), new Vec3(0, 0, 1), a * 1.25, 3)).sheet("rachadura", Mode.GLOW, VIOLET, 18, 0.4f, 2, 2, 1, 0, Geo.ground(new Vec3(0, 0.09, 0), new Vec3(0, 0, 1), a * 1.2, 3));
            c.jet(Stage.chunks(at, 34).ring(a * 0.55).speed(3, 8)).jet(Stage.smoke(Soil.dust(at), STONE, 26).ring(a * 0.8).speed(2.5f, 6)).jet(Stage.sparks(IVORY, VIOLET, 26).ball(0.6)).jet(Stage.motes(IVORY, VIOLET, 22).ring(a * 0.7).delay(5).speed(0.3f, 1.4f).fall(-0.12f).life(20, 34));
            c.light(IVORY, 12, (float) a + 9, 9).rule().play();
            return;
        }
        float fall = life - 6; // o servidor fere aqui
        c.sheet("onda", Mode.VEIL, IVORY, fall + 2, 0.92f, 48, 1, 8, 0, Geo.ring(0.06, a * 0.5, a, 0.14, 8, 0)).sheet("dobra", Mode.VOID, NIGHT, fall + 2, 0.9f, 44, 3, 4, 2, Geo.ring(0.05, 0.3, a * 0.96, a * 0.9, 26, 0));
        // o céu: um poço escuro com a borda acesa, girando em aros que não se fecham
        c.sheet("dobra", Mode.WARP, 0xFFFFFF, fall, 0.88f, 44, 4, 3, 4, Geo.ring(top - 0.2, 0.2, a * 1.35, a, 20, 0)).sheet("dobra", Mode.VOID, 0x120C22, fall - 2, 0.9f, 48, 4, 4, 5, Geo.ring(top, 0.1, a * 1.1, a * 1.1, 20, 0)).sheet("onda", Mode.GLOW, IVORY, fall - 2, 0.9f, 52, 2, 6, 6, Geo.ring(top - 0.05, 0.1, a * 1.12, 0.22, 20, 0));
        // a abóbada: seis setores de céu se descolam do centro para fora e mostram o que há por trás
        for (int i = 0; i < 6; i++) {
            double t0 = i * Math.PI / 3, away = a * (0.35 + 0.12 * (i % 2));
            c.sheet("abobada", i % 2 == 0 ? Mode.VOID : Mode.BODY, i % 2 == 0 ? NIGHT : 0x6E62A0, fall - 5, 0.92f, 10, 4, 1, 4 + i * 0.6f, (u, v, age, o) -> {
                double g = Geo.ease(age / 16), w = t0 + (u - 0.5) * 0.98 + 0.004 * age, q = a * (0.25 + 1.45 * v) + away * g * (0.4 + 0.6 * v), sag = Geo.smooth((age - (fall - 16)) / 9); // no fim os setores cedem antes de cair
                o[0] = Math.cos(w) * q; o[1] = top + 0.5 + 0.9 * g * (1 - v) - 1.6 * sag * (1 - v); o[2] = Math.sin(w) * q;
            });
        }
        c.sheet("fio_quente", Mode.GLOW, IVORY, fall - 5, 0.9f, 54, 1, 6, 6, Geo.ring(top + 0.4, 0.2, a * 0.62, 0.16, 16, 0));
        // a área é comprimida logo antes do impacto: o ar e o pó correm para o centro
        c.sheet("dobra", Mode.WARP, 0xFFFFFF, 8, 0.7f, 44, 4, 4, fall - 8, Geo.dome(Vec3.ZERO, a * 1.35, a * 0.4, 8, 0.02, 1.3)).sheet("cerda", Mode.VOID, 0x120C22, 8, 0.6f, 48, 3, 4, fall - 8, Geo.ring(0.1, a * 1.25, a * 0.3, 0.9, 8, 0.15));
        for (int i = 0; i < 3; i++) c.sheet("fio_quente", i == 1 ? Mode.GLOW : Mode.BODY, i == 1 ? IVORY : VIOLET, fall - 8, 0.85f, 40, 1, 1, 8 + 3 * i, Geo.arc(up.add(0, 0.35 * (i + 1), 0), f, s, a * (0.75 + 0.3 * i), 0.35, i * 2.1, i * 2.1 + 4.4, 16, 0));
        // o que liga o chão a ele: fios que sobem e pedras arrancadas que esperam no alto
        for (int i = 0; i < 5; i++) c.sheet("tendao", i % 2 == 0 ? Mode.GLOW : Mode.VEIL, i % 2 == 0 ? IVORY : VIOLET, fall - 6, 0.7f, 34, 2, 3, 3 + 2 * i, Geo.helix(new Vec3(0, 0.1, 0), a * 0.95, a * 0.35, top - 0.4, 0.8, 0.16, 18, i * 1.257));
        c.jet(Stage.chunks(at, 22).ring(a * 0.85).speed(0.2f, 0.8f).fall(-0.42f).life(24, 32).over(10)).jet(Stage.motes(IVORY, VIOLET, 40).ring(a * 0.9).speed(0.4f, 1.2f).fall(-0.5f).life(22, 34).over(fall - 14)).jet(new Stage.Jet("lasca", Mode.GLOW, IVORY, VIOLET, 26).from(up).ring(a * 0.8).speed(-0.6f, -0.2f).drag(0).size(0.08f, 0.2f).life(18, 26).fall(0).swirl(1.4f).spin(120).delay(8).over(12));
        // a queda, nos últimos seis ticks
        c.sheet("abobada", Mode.VOID, 0x120C22, 10, 0.7f, 40, 6, 3, fall - 6, Geo.fall(a, a * 0.75, top, 6, 0.4)).sheet("cerda_larga", Mode.VOID, NIGHT, 9, 0.6f, 36, 5, 3, fall - 5.5f, Geo.fall(a * 0.8, a * 0.5, top, 5.5f, -0.6)).sheet("fio_quente", Mode.GLOW, IVORY, 7, 0.6f, 36, 2, 7, fall - 5, Geo.fall(a * 0.55, a * 0.3, top, 5, 0.9));
        c.jet(new Stage.Jet(Mats.SPARK, Mode.GLOW, IVORY, VIOLET, 40).from(up).ring(a * 0.75).speed(0.1f, 0.6f).drag(0).size(0.06f, 0.14f).life(6, 8).fall(9).streak(5).delay(fall - 7));
        c.light(VIOLET, 5, (float) a + 8, (int) fall).rule().play();
    }

    private static void aethr(Stage c, Vfx.Mark m, int k, int phase, Vec3 b, Vec3 d, double a, float life, Entity e) {
        Vec3 mid = new Vec3(0, 1.1, 0);
        switch (k) {
            case 13 -> { if (phase >= 5) sky(c, m.at(4), phase, a, life); else spare(c, RIFT, m, life); }
            case 15 -> { // Instante Guardado
                if (phase == 0) return;
                if (phase == 3) c.sheet("dobra", Mode.WARP, 0xFFFFFF, 10, 0.4f, 26, 3, 2, 0, Geo.gate(mid, d, 0.2, 1.8, 0.8, 5)).sheet("onda", Mode.GLOW, IVORY, 9, 0.3f, 26, 2, 3, 0, Geo.gate(mid, d, 0.2, 1.4, 0.25, 5)).sheet("corte_luz", Mode.GLOW, IVORY, 9, 0.35f, 24, 3, 1, 0, Geo.blade(mid, d, Geo.UP, 3, 0.8, 3)).jet(Stage.motes(IVORY, VIOLET, 12).cone(d, 20, 0.3).from(mid).speed(3, 7)).light(IVORY, 5, 5, 4).play();
                else c.sheet("dobra", Mode.WARP, 0xFFFFFF, life, 0.9f, 26, 4, 2, 0, Geo.dome(mid, 0.2, 0.75, 6, -1.4, 1.4)).sheet("dobra", Mode.VOID, NIGHT, life, 0.9f, 26, 3, 2, 0, Geo.gate(mid, d, 0.1, 0.65, 0.45, 6)).sheet("onda", Mode.VEIL, VIOLET, life, 0.9f, 30, 2, 3, 0, Geo.gate(mid, d, 0.8, 0.7, 0.10, 6)).play();
            }
            case 16 -> { // Dobra: duas janelas com profundidade
                int last = phase == 2 ? 1 : phase;
                for (int i = 0; i <= last; i++) {
                    Vec3 p = (i == 0 ? Vec3.ZERO : b).add(mid), n = i == 0 ? d : d.scale(-1);
                    float t = phase == 2 ? 16 : life;
                    double r0 = phase == 2 ? 0.95 : 0.1, r1 = phase == 2 ? (i == 0 ? 0.1 : 1.6) : 0.95;
                    c.sheet("dobra", Mode.WARP, 0xFFFFFF, t, 0.9f, 30, 3, 3, 0, Geo.gate(p, n, r0, r1 * 1.25, 1.3, 7)).sheet("dobra", Mode.VOID, NIGHT, t, 0.9f, 30, 4, 3, 0, Geo.gate(p, n, r0, r1, 0.9, 7)).sheet("onda", Mode.GLOW, i == 0 ? IVORY : VIOLET, t, 0.9f, 34, 2, 4, 0, Geo.gate(p, n, r0, r1 * 1.05, 0.13, 7));
                    for (int j = 1; j <= 3; j++) c.sheet("onda", Mode.VEIL, VIOLET, t, 0.9f, 26, 1, 3, j, Geo.gate(p.subtract(n.scale(0.16 * j)), n, r0, r1 * (1 - 0.24 * j), 0.06, 8)); // o corredor
                }
                if (phase == 2) c.sheet("corte_luz", Mode.GLOW, IVORY, 9, 0.3f, 30, 2, 1, 0, Geo.cord(mid, b.add(mid), 0.35, 3, 0, 0.05)).jet(Stage.motes(IVORY, VIOLET, 16).from(b.add(mid)).ball(0.3).speed(2, 5)).light(VIOLET, 5, 6, 5);
                c.rule().play();
            }
            case 17 -> { // Queda Escolhida
                Vec3 up = new Vec3(0, 1.4, 0);
                if (phase == 0) {
                    c.sheet("dobra", Mode.WARP, 0xFFFFFF, life, 0.92f, 34, 5, 3, 0, Geo.dome(up, 0.2, 0.95, 8, -1.45, 1.45)).sheet("dobra", Mode.VOID, 0x120C22, life, 0.92f, 26, 5, 2, 0, Geo.dome(up, 0.05, 0.42, 8, -1.5, 1.5)).sheet("onda", Mode.GLOW, IVORY, life, 0.92f, 40, 2, 4, 0, Geo.arc(up, new Vec3(1, 0.25, 0).normalize(), new Vec3(0, 0.15, 1).normalize(), 0.75, 0.2, 0, Math.PI * 2, 8, 0)).sheet("dobra", Mode.VEIL, VIOLET, life, 0.92f, 40, 3, 4, 2, Geo.arc(up, new Vec3(1, 0.25, 0).normalize(), new Vec3(0, 0.15, 1).normalize(), 1.35, 0.6, Math.PI * 2, 0, 12, 0));
                    for (int i = 0; i < 4; i++) c.sheet("tendao", Mode.VEIL, i % 2 == 0 ? IVORY : VIOLET, life, 0.92f, 26, 2, 2, i, Geo.helix(new Vec3(0, 0.1, 0), a * 0.95, 0.25, 1.3, 0.7, 0.18, 12, i * 1.57)); // o chão escorre para o ponto
                    c.sheet("onda", Mode.VEIL, IVORY, life, 0.92f, 44, 1, 8, 0, Geo.ring(0.06, a * 0.6, a, 0.12, 8, 0)).jet(new Stage.Jet("lasca", Mode.BODY, STONE, 0x6E6358, 26).ring(a * 0.85).speed(-1.6f, -0.7f).drag(0).size(0.06f, 0.16f).life(24, 36).fall(-0.05f).swirl(0.9f).spin(160).over(Math.max(20, life - 30))).rule().play();
                    return;
                }
                if (phase == 2) c.sheet("dobra", Mode.WARP, 0xFFFFFF, 14, 0.4f, 28, 3, 3, 0, Geo.blade(up.subtract(d.scale(a)), d, Geo.UP, a * 2.2, 2.4, 6)).sheet("corte_peso", Mode.VOID, NIGHT, 14, 0.4f, 28, 3, 1, 0, Geo.blade(up.subtract(d.scale(a)), d, Geo.side(d), a * 2.2, a * 1.4, 6)).sheet("corte_luz", Mode.GLOW, IVORY, 11, 0.4f, 28, 2, 1, 0, Geo.blade(up.subtract(d.scale(a)), d, Geo.UP, a * 2.2, 0.5, 5));
                else {
                    boolean rise = phase == 3;
                    c.sheet("dobra", Mode.WARP, 0xFFFFFF, 12, 0.4f, 36, 4, 3, 0, Geo.dome(Vec3.ZERO, rise ? 0.5 : a * 1.2, rise ? a * 1.2 : 0.5, 5, 0.02, 1.45)).sheet("dobra", Mode.VOID, NIGHT, 18, 0.45f, 40, 3, 4, rise ? 0 : 3, Geo.ring(0.06, 0.3, a, a * 0.6, 5, 0)).sheet("onda", Mode.GLOW, IVORY, 13, 0.35f, 44, 2, 5, rise ? 0 : 3, Geo.ring(0.10, 0.3, a, 0.4, 5, rise ? 1.6 : 0.2)).sheet("dobra", Mode.VEIL, VIOLET, 13, 0.4f, 32, 4, 3, 0, Geo.tube(Vec3.ZERO, a * 0.9, a * 0.7, rise ? 3.6 : 2.6, rise ? 5 : 1, rise ? 1.4 : -0.6));
                    if (!rise) c.sheet("rachadura", Mode.VOID, 0x120C22, 30, 0.7f, 2, 2, 1, 3, Geo.ground(new Vec3(0, 0.07, 0), new Vec3(0, 0, 1), a * 1.1, 2));
                }
                c.jet(Stage.chunks(m.at(4), 16).ring(a * 0.6).delay(phase == 1 ? 3 : 0).speed(1, phase == 3 ? 3 : 4).fall(phase == 3 ? -0.6f : 1.6f)).jet(Stage.smoke(Soil.dust(m.at(4)), STONE, 12).ring(a * 0.7).delay(phase == 1 ? 3 : 0).speed(1.5f, 4)).light(VIOLET, 8, (float) a + 4, 7).rule().play();
            }
            case 18 -> { // Horizonte Suspenso
                if (phase >= 20) c.sheet("dobra", Mode.WARP, 0xFFFFFF, 12, 0.4f, 30, 3, 3, 0, Geo.gate(mid, d, 0.3, 2.6, 1.2, 6)).sheet("onda", Mode.GLOW, IVORY, 12, 0.3f, 34, 2, 4, 0, Geo.gate(mid, d, 0.2, 2.4, 0.3, 6)).sheet("dobra", Mode.VOID, NIGHT, 14, 0.4f, 34, 3, 3, 1, Geo.gate(mid, d, 0.2, 1.8, 0.7, 7)).jet(Stage.motes(IVORY, VIOLET, 18).from(mid).ball(0.4).speed(2, 6)).light(IVORY, 6, 6, 5).play();
                else if (phase < 10 && e != null) {
                    Vec3 f = new Vec3(1, 0.10, 0.3).normalize(), s = new Vec3(-0.3, 0.05, 1).normalize(), low = new Vec3(0, 0.3, 0);
                    c.follow(e, Vec3.ZERO).sheet("dobra", Mode.WARP, 0xFFFFFF, life, 0.94f, 56, 2, 6, 0, Geo.arc(low, f, s, 5.6, 0.9, 0, Math.PI * 2, 14, 0)).sheet("dobra", Mode.VOID, NIGHT, life, 0.94f, 56, 2, 6, 0, Geo.arc(low, f, s, 5.4, 0.5, 0, Math.PI * 2, 14, 0)).sheet("corte_luz", Mode.GLOW, IVORY, life, 0.94f, 56, 1, 3, 0, Geo.arc(low, f, s, 5.5, 0.14, 0, Math.PI * 2, 14, 0)).jet(Stage.motes(IVORY, VIOLET, 60).ring(5.4).speed(0, 0.2f).life(24, 40).over(Math.max(20, life - 30)).swirl(0.25f)).rule().play();
                }
            }
            default -> spare(c, RIFT, m, life);
        }
    }

    // ------------------------------------------------------------------ Orun
    private static void orun(Stage c, Vfx.Mark m, int k, int phase, Vec3 at, Vec3 b, Vec3 d, double a, float life, Entity e) {
        Vec3 y = new Vec3(0, 0.08, 0), s = Geo.side(d);
        double far = Math.max(0.5, b.length());
        switch (k) {
            case 15 -> { // Encontro: a matéria corre até a mão; depois gira em volta de quem a leva
                if (phase < 4) { int f = FEED[phase]; c.sheet(ALL[f].sky, ALL[f].body, ALL[f].core, 16, 0.6f, 28, 3, 2, 0, Geo.cord(Vec3.ZERO, b, 0.35, 10, 0.8, 0.15)).sheet(ALL[f].sky, ALL[f].line, ALL[f].edge, 14, 0.5f, 28, 2, 2, 1, Geo.cord(Vec3.ZERO, b, 0.16, 11, 0.8, -0.2)); burst(c, f, at, 8, Geo.UP, 40, 0.4); c.play(); }
                else if (e != null && life > 20) {
                    c.follow(e, new Vec3(0, 1, 0));
                    int code = phase - 40, one = code / 5 - 1, two = code % 5 - 1;
                    if (one >= 0) orbit(c, FEED[one & 3], 0, life);
                    if (two >= 0) orbit(c, FEED[two & 3], Math.PI, life);
                    c.play();
                }
            }
            case 16 -> { fire(c, y, d, far, life, m.id()); burst(c, FIRE, at, 18, d, 14, 0.4); c.play(); }
            case 17 -> { // água: três cristas com espessura, que quebram uma sobre a outra
                for (int i = 0; i < 3; i++) c.sheet("agua", i == 2 ? Mode.VEIL : Mode.BODY, i == 0 ? 0x2E5A54 : i == 1 ? 0x6FA79A : 0xF1F7F2, life, 0.55f, 24, 5, 2, i, crest(d, s, far, Math.max(1.2, a) * (1 - 0.12 * i), 1.5 - 0.3 * i, 10));
                burst(c, WATER, at, 22, d, 28, 0.6);
                c.play();
            }
            case 18 -> { burst(c, EARTH, at, phase == 1 ? 24 : 14, null, 0, 1); c.sheet("corte_peso", Mode.BODY, Soil.dust(at), 16, 0.4f, 30, 3, 3, 0, Geo.wall(y.subtract(s.scale(1.7)), s, 3.4, phase == 1 ? 1.6 : 0.9, 4, 0.5, m.id())).play(); }
            case 19 -> { for (int i = 0; i < 3; i++) c.sheet("onda", i == 1 ? Mode.WARP : Mode.VEIL, i == 1 ? 0xFFFFFF : 0xE4EEDD, 14, 0.4f, 30, 2, 2, i, spiral(new Vec3(0, 0.9, 0), d, s, far, 0.45 + 0.12 * i, 0.4, 7, i * 2.1)); burst(c, WIND, at, 14, d, 12, 0.4); c.play(); }
            case 20 -> { // jato de vapor: junta e sai; o servidor desenha a pressão nos seis primeiros ticks
                Vec3 n = new Vec3(0, 1.05, 0).add(d.scale(0.6));
                c.sheet("fumo", Mode.VEIL, 0xFFE4C0, 7, 0.6f, 24, 2, 3, 0, Geo.gate(n, d, 1.1, 0.15, 0.4, 6)).sheet("fumo", Mode.BODY, 0xF4F8F8, 20, 0.35f, 26, 4, 3, 6, cone(n, d, s, 5.5, 0.12, 1.1, 4)).sheet("onda", Mode.GLOW, 0xFFFFFF, 10, 0.3f, 26, 3, 2, 6, cone(n, d, s, 5.5, 0.05, 0.35, 3)).sheet("dobra", Mode.WARP, 0xFFFFFF, 14, 0.4f, 24, 3, 3, 6, cone(n, d, s, 6, 0.2, 1.5, 4));
                for (int i = 0; i < 3; i++) c.sheet("onda", Mode.GLOW, i == 1 ? 0xFFE4C0 : 0xFFFFFF, 9, 0.3f, 24, 1, 2, 6 + i, Geo.gate(n.add(d.scale(1 + 1.4 * i)), d, 0.2, 0.5 + 0.25 * i, 0.10, 4));
                c.jet(Stage.smoke(0xE6ECEC, 0xFFFFFF, 18).cone(d, 9, 0.1).from(n).speed(7, 13).drag(1.6f).delay(6)).play();
            }
            case 21 -> ice(c, m, phase, at, d, s, far, a, life);
            case 22 -> { c.sheet("agua", Mode.BODY, 0x4E3C2A, life, 0.92f, 40, 4, 3, 0, Geo.ring(0.05, 0.2, a, a, 8, 0)).sheet("agua", Mode.BODY, 0x8C7352, life, 0.9f, 40, 2, 5, 2, Geo.ring(0.09, a * 0.4, a, 0.5, 10, 0.1)); burst(c, MUD, at, 16, null, 0, a * 0.7); c.rule().play(); }
            case 23 -> { if (phase == 0) { c.sheet("chama", Mode.GLOW, 0xC8573A, 40, 0.5f, 30, 3, 4, 0, Geo.wall(y.subtract(s.scale(1.6)), s, 3.2, 1.7, 5, 0.2, m.id())); burst(c, SLAG, at, 18, Geo.UP, 45, 1); c.play(); } else if (phase >= 2) { burst(c, SLAG, at, 14, d, 50, 0.6); c.play(); } }
            case 24 -> { // térmica: coluna que sobe, com o ar tremendo em volta
                for (int i = 0; i < 4; i++) c.sheet("onda", i % 2 == 0 ? Mode.GLOW : Mode.VEIL, i % 2 == 0 ? 0xC8573A : 0xFFE4C0, 30, 0.6f, 32, 2, 2, i * 2, Geo.helix(y, 1.2, a * 0.55, 4, 1.3, 0.5, 14, i * 1.57));
                c.sheet("dobra", Mode.WARP, 0xFFFFFF, 34, 0.7f, 28, 5, 3, 0, Geo.tube(y, 1.3, a * 0.6, 4, 8, 1.2)).jet(Stage.motes(0xFFB070, 0xFFE4C0, 20).ring(1.1).fall(-0.5f).swirl(2).over(16).life(16, 28)).jet(Stage.smoke(0xE6ECEC, 0xD8C8B8, 10).ring(1).fall(-0.35f).swirl(1.4f).over(12)).play();
            }
            case 25 -> { for (int i = 0; i < (phase == 1 ? 2 : 3); i++) c.sheet("fumo", Mode.BODY, i % 2 == 0 ? 0xCDBB95 : 0x8F7C58, 18, 0.4f, 34, 3, 3, i * 5, phase == 1 ? Geo.helix(y, 0.8, 0.6, 1.9, 1.5, 0.5, 6, i * Math.PI) : Geo.arc(new Vec3(0, 0.5 + 0.35 * i, 0), d, s, 3.3, 1.7, i % 2 == 0 ? -1.3 : 1.3, i % 2 == 0 ? 1.3 : -1.3, 5, 0.3)); burst(c, SAND, at, 20, phase == 1 ? null : d, 60, phase == 1 ? 0.6 : 0.8); c.play(); }
            case 26 -> cycle(c, m, phase, at, a, life);
            default -> spare(c, k == 13 || k == 5 || k == 6 || k == 10 ? ROOT : k == 14 || k == 7 ? WATER : k == 8 || k == 11 || k == 4 ? VAPOR : FIRE, m, life);
        }
    }
    private static final int[] FEED = {FIRE, WATER, EARTH, WIND};

    /** Uma carga: fita de matéria que dá a volta no corpo e uma segunda, clara, por dentro. */
    private static void orbit(Stage c, int f, double phase, float life) {
        Geo.Form ribbon = (u, v, age, o) -> { double t = phase + age * 0.09 + u * 1.7, r = 0.88 + 0.05 * Math.sin(age * 0.2 + u * 6), w = 0.30 * Math.sin(Math.PI * Geo.clamp(0.05 + 0.9 * u)); o[0] = Math.cos(t) * r; o[1] = 0.1 * Math.sin(age * 0.1 + phase) + (v - 0.5) * w + 0.10 * Math.sin(u * 5 + age * 0.15); o[2] = Math.sin(t) * r; };
        c.sheet(ALL[f].sky, ALL[f].body, ALL[f].core, life, 0.95f, 22, 2, 1, 0, ribbon).sheet(ALL[f].sky, ALL[f].line, ALL[f].edge, life, 0.95f, 22, 1, 2, 0, (u, v, age, o) -> { ribbon.at(0.35 + 0.65 * u, 0.3 + 0.4 * v, age, o); o[0] *= 1.03; o[2] *= 1.03; });
    }

    static void fire(Stage c, Vec3 y, Vec3 d, double far, float life, int id) {
        for (int i = 0; i < 3; i++) c.sheet("chama", Mode.GLOW, i == 0 ? 0xA8401E : i == 1 ? 0xC8573A : 0xFFE4C0, life - i * 2, 0.45f, 32, 4, 4, i, Geo.wall(y.add(Geo.side(d).scale(0.22 * (i - 1))), d, far, 1.7 - 0.35 * i, 6, 0.3 * (i - 1), id + i * 7));
        c.sheet("dobra", Mode.WARP, 0xFFFFFF, life, 0.6f, 20, 3, 3, 0, Geo.wall(y, d, far, 2.4, 6, 0.2, id)).light(0xE07040, 8, 7, 10);
    }

    /** Onda com volume: sobe pela frente, dobra por cima e cai. */
    static Geo.Form crest(Vec3 d, Vec3 s, double far, double half, double h, float ticks) {
        return (u, v, age, o) -> {
            double g = Geo.ease(age / ticks), x = (u * 2 - 1) * half, t = v * 2.3, rise = h * Math.min(1, age / 3) * (1 - 0.55 * Geo.smooth((age - ticks) / 12)) * (1 - 0.35 * (u * 2 - 1) * (u * 2 - 1));
            double z = far * (0.12 + 0.88 * g) - 0.35 * x * x / half + rise * 0.55 * (1 - Math.cos(t)) - 0.6 * rise * (1 - v), q = rise * Math.sin(Math.min(Math.PI, t)) + 0.05;
            o[0] = d.x * z + s.x * x;
            o[1] = q;
            o[2] = d.z * z + s.z * x;
        };
    }

    /** Tubo que abre ao longo de um eixo qualquer. */
    private static Geo.Form cone(Vec3 a, Vec3 d, Vec3 s, double len, double r0, double r1, float ticks) {
        Vec3 n = s.cross(d).normalize();
        return (u, v, age, o) -> { double g = Geo.ease(age / ticks), z = len * v * g, r = r0 + (r1 - r0) * v * g + 0.02 * age * v, t = u * Math.PI * 2 + v * 1.5 + age * 0.1, x = Math.cos(t) * r, w = Math.sin(t) * r; o[0] = a.x + d.x * z + s.x * x + n.x * w; o[1] = a.y + d.y * z + s.y * x + n.y * w; o[2] = a.z + d.z * z + s.z * x + n.z * w; };
    }

    /** Fita que se enrola no caminho. */
    private static Geo.Form spiral(Vec3 a, Vec3 d, Vec3 s, double len, double r, double width, float ticks, double phase) {
        Vec3 n = s.cross(d).normalize();
        return (u, v, age, o) -> { double k = u * Geo.ease(age / ticks), z = len * k + (v - 0.5) * width, t = phase + k * 9 + age * 0.15, x = Math.cos(t) * r, w = Math.sin(t) * r; o[0] = a.x + d.x * z + s.x * x + n.x * w; o[1] = a.y + d.y * z + s.y * x + n.y * w; o[2] = a.z + d.z * z + s.z * x + n.z * w; };
    }

    /** Trilha de Gelo: a água corre em fita e endurece placa a placa; partida, salta com o jeito da arma que a partiu. */
    private static void ice(Stage c, Vfx.Mark m, int phase, Vec3 at, Vec3 d, Vec3 s, double far, double half, float life) {
        Vec3 y = new Vec3(0, 0.07, 0);
        if (phase == 1) {
            // a fratura anda: cada trecho racha, acende e salta um pouco depois do anterior, a partir de onde a arma bateu
            boolean both = m.style().equals("PEDRA");
            int parts = (int) Math.max(3, Math.min(7, far / 0.9));
            double each = far / parts;
            for (int i = 0; i < parts; i++) {
                double z = (i + 0.5) * each;
                float wait = (float) ((both ? Math.abs(z - far / 2) : m.style().equals("COBRE") ? far - z : z) * 1.1);
                Vec3 p = d.scale(z).add(s.scale((i % 2 == 0 ? 0.14 : -0.14) * half));
                double lean = i % 2 == 0 ? 0.45 : -0.45;
                c.sheet("rachadura", Mode.GLOW, 0xE8FBF6, 10, 0.4f, 2, 2, 1, wait, Geo.ground(y.add(p), d, Math.max(half, each * 0.7), 2));
                c.sheet("gelo", i % 2 == 0 ? Mode.GLOW : Mode.BODY, i % 2 == 0 ? 0xCFE9E0 : 0x9CC8BC, 13, 0.45f, 10, 4, 1, wait + 1, Geo.blade(y.add(p).subtract(s.scale(lean * 0.5)), Geo.UP.add(s.scale(lean)).normalize(), d, 0.9 + 0.5 * Geo.rnd(m.id(), i), each * 0.95, 3)); // a placa se ergue
                if (i % 2 == 0) c.jet(Stage.shards(0xFFFFFF, 0xCFE9E0, 9).cone(Geo.UP, 38, half * 0.5).from(p).delay(wait + 1).speed(3, 7));
            }
            if (both) {
                Vec3 mid = d.scale(far / 2);
                for (int h = -1; h <= 1; h += 2) c.sheet("gelo", Mode.GLOW, 0xCFE9E0, 14, 0.4f, 26, 4, 2, 0, Geo.wall(y.add(mid), d.scale(h), far / 2, 1.3, 5, 0.4 * h, m.id() + h));
                c.sheet("rachadura", Mode.VOID, 0x3E6A62, 26, 0.6f, 2, 2, 1, 0, Geo.ground(y.add(mid), d, 1.8, 2)).sheet("onda", Mode.WARP, 0xFFFFFF, 9, 0.4f, 30, 2, 3, 0, Geo.dome(mid, 0.3, 2.2, 5, 0.02, 1.2));
                c.jet(Stage.shards(0xFFFFFF, 0xCFE9E0, 14).cone(Geo.UP, 40, 0.8).from(mid).speed(3, 8));
            } else if (m.style().equals("COBRE")) c.sheet("gelo", Mode.GLOW, 0xFFFFFF, 12, 0.4f, 28, 3, 1, 0, Geo.blade(y.add(0, 0.5, 0), d, Geo.UP, far, 0.7, 4)).sheet("corte_cobre", Mode.GLOW, m.core(), 12, 0.4f, 30, 3, 1, 1, Geo.arc(d.scale(far * 0.5).add(0, 0.6, 0), d, s, far * 0.5, 0.6, -1.6, 1.6, 4, 0)).jet(Stage.shards(0xFFFFFF, 0xCFE9E0, 22).cone(d.scale(-1).add(0, 0.5, 0).normalize(), 24, 0.6).from(d.scale(far * 0.6)).speed(4, 9)); // recolhe leve: o estilhaço vem atrás do fio
            c.jet(Stage.smoke(0xE8F6F2, 0xFFFFFF, 8).cone(Geo.UP, 60, far * 0.35).from(d.scale(far / 2))).light(0xCFE9E0, 5, 6, 5).play();
            return;
        }
        int plates = (int) Math.max(3, far / 0.8);
        c.sheet("agua", Mode.BODY, 0x6FA79A, 22, 0.4f, 30, 2, 3, 0, Geo.lane(y, d, far, half * 2, 7, 0)) // primeiro a água
                .sheet("gelo", Mode.BODY, 0xCFE9E0, life, 0.95f, plates * 3, 3, plates, 3, (u, v, age, o) -> { // depois o gelo, uma placa por vez, cada uma com a sua inclinação
                    double run = Geo.ease(age / 12) * plates, i = Math.min(plates - 1, Math.floor(u * plates)), rise = Geo.clamp(run - i), z = far * u * Math.min(1, run / plates + 0.02), x = (v * 2 - 1) * half * rise;
                    o[0] = d.x * z + s.x * x; o[1] = 0.05 + 0.05 * rise + 0.03 * Math.sin(i * 2.4) * (v * 2 - 1); o[2] = d.z * z + s.z * x; });
        for (int h = -1; h <= 1; h += 2) c.sheet("gelo", Mode.VEIL, 0xFFFFFF, life, 0.95f, 34, 2, 4, 4, Geo.wall(y.add(s.scale(half * h)), d, far, 0.55, 12, 0.18 * h, m.id() + h));
        c.jet(Stage.smoke(0xE8F6F2, 0xFFFFFF, 14).cone(d, 12, half * 0.6).speed(2, 6).size(0.2f, 0.4f).over(8)).jet(Stage.motes(0xFFFFFF, 0xCFE9E0, 24).cone(d, 8, half * 0.8).speed(1, far > 5 ? 6 : 4).life(16, 30).over(12)).rule().play();
    }

    private static void cycle(Stage c, Vfx.Mark m, int phase, Vec3 at, double a, float life) {
        Vec3 y = new Vec3(0, 0.07, 0);
        switch (phase) {
            case 0 -> { c.sheet("agua", Mode.BODY, 0x2E5A54, life, 0.92f, 44, 4, 4, 0, Geo.ring(0.05, 0.2, a, a, 9, 0)).sheet("agua", Mode.BODY, 0x6FA79A, life, 0.9f, 44, 3, 5, 1, Geo.ring(0.08, 0.5, a, 0.9, 9, 0.7)).sheet("agua", Mode.VEIL, 0xF1F7F2, life, 0.9f, 44, 1, 6, 2, Geo.ring(0.12, 0.5, a, 0.25, 9, 0.8)); burst(c, WATER, at, 24, null, 0, a * 0.6); }
            case 1 -> { c.sheet("fumo", Mode.BODY, 0xE6ECEC, life, 0.85f, 36, 5, 4, 0, Geo.tube(y, a * 0.95, a * 0.6, 3.4, 12, 2)).sheet("fumo", Mode.VEIL, 0xFFFFFF, life, 0.85f, 32, 4, 3, 3, Geo.tube(y, a * 0.6, a * 0.8, 3.6, 14, -2.4)).jet(Stage.smoke(0xE6ECEC, 0xFFFFFF, 30).ring(a * 0.7).fall(-0.25f).swirl(0.8f).over(Math.max(10, life - 20))); }
            case 2 -> { c.sheet("fumo", Mode.BODY, 0x9FB0AE, life, 0.9f, 36, 4, 4, 0, Geo.ring(3.7, 0.4, a, a, 8, 0.5)).jet(new Stage.Jet(Mats.SPARK, Mode.BODY, 0xD8ECE6, 0x6FA79A, 90).ring(a * 0.95).from(new Vec3(0, 3.6, 0)).speed(-1.2f, 0).size(0.03f, 0.05f).life(9, 12).fall(3).drag(0).streak(6).over(Math.max(10, life - 14))).sheet("agua", Mode.BODY, 0x2E5A54, life, 0.9f, 40, 3, 5, 0, Geo.ring(0.05, a * 0.8, a, a, 4, 0)); }
            case 3 -> { c.sheet("gelo", Mode.BODY, 0xCFE9E0, life, 0.94f, 44, 5, 5, 0, Geo.ring(0.07, 0.3, a, a, 8, 0.12)).sheet("gelo", Mode.VEIL, 0xFFFFFF, life, 0.94f, 40, 3, 5, 3, Geo.tube(y, a, a * 1.06, 0.9, 6, 0)); burst(c, ICE, at, 20, null, 0, a * 0.8); }
            default -> { // os quatro estados de uma vez
                c.sheet("onda", Mode.WARP, 0xFFFFFF, 14, 0.4f, 44, 5, 4, 0, Geo.dome(Vec3.ZERO, 0.5, a * 1.3, 8, 0.02, 1.4)).sheet("gelo", Mode.GLOW, 0xFFFFFF, 18, 0.35f, 44, 4, 5, 0, Geo.ring(0.1, 0.4, a, 1.3, 7, 2.2)).sheet("agua", Mode.BODY, 0x6FA79A, 24, 0.4f, 44, 4, 5, 2, Geo.ring(0.08, 0.3, a, 1.1, 9, 1.3)).sheet("fumo", Mode.BODY, 0xE6ECEC, 28, 0.35f, 36, 5, 4, 3, Geo.tube(y, a * 0.4, a * 0.9, 4, 8, 2)).sheet("onda", Mode.GLOW, 0xF1F7F2, 14, 0.3f, 44, 1, 6, 0, Geo.ring(0.12, 0.3, a, 0.3, 7, 0));
                burst(c, ICE, at, 34, Geo.UP, 60, a * 0.4);
                burst(c, WATER, at, 24, null, 0, a * 0.6);
                c.light(0xDFF2EC, 9, (float) a + 4, 8);
            }
        }
        c.rule().play();
    }

    // ------------------------------------------------------------------ Nhar
    private static void nhar(Stage c, Vfx.Mark m, int k, int phase, Vec3 at, Vec3 b, Vec3 d, double a, float life, Entity e) {
        Vec3 s = Geo.side(d), chest = new Vec3(0, 1, 0);
        switch (k) {
            case 15 -> { // Braços da Ossatura: a energia dos membros é a fita de Blades.limb; aqui, o nascer e a garra que chega
                if (phase == 1) {
                    Vec3 goal = b.add(chest);
                    float reach = a > 0 ? 3 : 5; // os cotovelos têm tempos diferentes
                    for (int i = 0; i < 3; i++) c.sheet("garra", i == 1 ? Mode.VOID : Mode.GLOW, i == 1 ? 0x3A1C22 : i == 0 ? BONE : SINEW, 12, 0.4f, 22, 3, 1, reach + i * 0.6f, Geo.arc(goal.add(d.scale(-0.5)).add(0, 0.34 * (i - 1), 0), d, s.scale(a > 0 ? 1 : -1).add(0, 0.35, 0).normalize(), 1.7, 0.7, -1.35, 1.35, 3, 0.35));
                    c.sheet("fumo", Mode.VOID, 0x2A1B24, 16, 0.45f, 26, 4, 2, reach, Geo.arc(goal.add(d.scale(-0.35)), d, s.scale(a > 0 ? 1 : -1).add(0, 0.35, 0).normalize(), 1.9, 1.3, -1.4, 1.4, 4, 0.6)).sheet("onda", Mode.WARP, 0xFFFFFF, 8, 0.4f, 24, 2, 2, reach, Geo.gate(goal, d, 0.2, 1.4, 0.6, 4)).light(0xC98A78, 5, 5, 5);
                    c.sheet("tendao", Mode.BODY, SINEW, 11, 0.4f, 26, 2, 3, 1, Geo.cord(new Vec3(0, 1.5, 0).add(s.scale(a > 0 ? 0.5 : -0.5)), goal, 0.3, 4, 0.25, 0.08)).jet(Stage.shards(BONE, SINEW, 8).cone(d, 40, 0.1).from(goal).delay(reach)).jet(new Stage.Jet(Mats.SMOKE, Mode.BODY, 0x3A2028, 0x57303A, 5).size(0.25f, 0.5f).ball(0.2).from(goal).delay(reach).grow(1.6f)).play();
                } else if (e != null) c.follow(e, Vec3.ZERO).sheet("fumo", Mode.VOID, 0x2A1B24, 26, 0.4f, 30, 4, 3, 0, Geo.tube(new Vec3(0, 0.1, 0), 0.9, 0.4, 1.9, 8, 2.5)).sheet("tendao", Mode.GLOW, 0xC98A78, 20, 0.4f, 26, 2, 2, 2, Geo.helix(new Vec3(0, 0.3, 0), 0.75, 0.35, 1.6, 1.1, 0.22, 9, 0)).sheet("tendao", Mode.GLOW, BONE, 20, 0.4f, 26, 2, 2, 3, Geo.helix(new Vec3(0, 0.3, 0), 0.75, 0.35, 1.6, -1.1, 0.18, 10, 2)).jet(Stage.shards(BONE, 0x57483C, 8).ball(0.3).from(new Vec3(0, 1.3, 0))).play();
            }
            case 16 -> { // Costelas de Vigília
                if (phase == 1) c.sheet("garra", Mode.GLOW, BONE, 14, 0.4f, 26, 3, 1, 4, Geo.arc(chest, d, s, 1.3, 0.5, -1.4, 1.4, 3, 0)).sheet("onda", Mode.WARP, 0xFFFFFF, 9, 0.4f, 24, 2, 2, 4, Geo.gate(chest, d, 0.3, 1.8, 0.6, 5)).jet(Stage.shards(BONE, 0x57483C, 14).ball(0.4).from(chest).delay(4)).play();
                else if (phase == 2) c.sheet("onda", Mode.GLOW, BONE, 10, 0.3f, 24, 2, 2, 0, Geo.gate(chest, d, 0.2, 1.1, 0.2, 5)).jet(Stage.shards(BONE, SINEW, 6).cone(d, 45, 0.2).from(chest)).play();
                else if (e != null) c.follow(e, Vec3.ZERO).sheet("tendao", Mode.VOID, 0x3A1C22, Math.min(life, 24), 0.4f, 28, 3, 2, 0, Geo.helix(new Vec3(0, 0.4, 0), 0.9, 0.7, 1.1, 0.8, 0.4, 7, a > 0 ? 0 : Math.PI)).play();
            }
            case 17 -> { // Vestígio
                if (phase == 20) { c.sheet("fumo", Mode.VOID, 0x2A1B24, 26, 0.5f, 28, 3, 3, 0, Geo.cord(new Vec3(0, 0.6, 0), b.add(chest), 0.5, 16, 0.7, 0.2)).sheet("tendao", Mode.GLOW, BONE, 24, 0.5f, 28, 2, 3, 1, Geo.cord(new Vec3(0, 0.6, 0), b.add(chest), 0.2, 16, 0.7, -0.15)).play(); return; }
                Vec3 grave = d.scale(0.8).add(0, 0.07, 0);
                c.sheet("rachadura", Mode.VOID, 0x1C1216, life, 0.7f, 2, 2, 1, 0, Geo.ground(grave, d, 1.5, 4)).sheet("fumo", Mode.VOID, 0x2A1B24, life - 4, 0.5f, 30, 4, 3, 0, Geo.tube(grave, 0.4, 1.1, 1.9, 7, 2)).sheet("tendao", Mode.GLOW, SINEW, 18, 0.5f, 24, 2, 2, 1, Geo.helix(grave, 1, 0.3, 1.7, 1.2, 0.2, 8, 0));
                burst(c, CLAW, at, 14, Geo.UP, 45, 0.6);
                c.jet(Stage.chunks(at, 6).cone(Geo.UP, 45, 0.5).from(grave)).play();
            }
            case 18 -> { // Cortejo
                if (phase == 0 && e != null) c.follow(e, Vec3.ZERO).sheet("fumo", Mode.VOID, 0x2A1B24, Math.min(life, 60), 0.6f, 40, 3, 5, 0, Geo.ring(0.1, 0.4, 4.2, 1.4, 14, 0.8)).sheet("tendao", Mode.GLOW, SINEW, 34, 0.5f, 40, 2, 5, 2, Geo.ring(0.12, 0.4, 4.2, 0.25, 14, 0.3)).jet(Stage.motes(BONE, 0xC98A78, 40).ring(2.5).fall(-0.2f).swirl(0.7f).over(30)).light(0xC98A78, 6, 7, 10).play();
                else if (phase >= 20 && phase < 30) c.sheet("garra", Mode.GLOW, BONE, 13, 0.4f, 24, 3, 1, 6, Geo.arc(b.add(chest), d, s, 1.4, 0.5, -1.2, 1.2, 3, 0)).sheet("fumo", Mode.VOID, 0x2A1B24, 18, 0.5f, 24, 3, 2, 0, Geo.cord(chest, b.add(chest), 0.8, 8, 0.1, 0.1)).jet(Stage.shards(BONE, SINEW, 6).cone(d, 40, 0.2).from(b.add(chest)).delay(6)).play();
                else if (phase >= 10) { burst(c, CLAW, at, 8, Geo.UP, 45, 0.4); c.sheet("fumo", Mode.VOID, 0x2A1B24, 22, 0.4f, 24, 3, 3, 0, Geo.tube(new Vec3(0, 0.05, 0), 0.7, 0.4, 1.8, 7, 2)).play(); }
            }
            default -> spare(c, Powers.branch(k) == 1 ? PLATE : CLAW, m, life);
        }
    }

    private static void avesso(Stage c, int k, Vec3 b, Vec3 d, float life, Entity e) { // Avesso: a tinta toma o lugar e devolve torto
        Vec3 mid = new Vec3(0, 1, 0);
        c.sheet("tinta", Mode.VOID, 0x16131C, Math.min(life, 26), 0.5f, 32, 4, 2, 0, Geo.gate(mid, d, 0.2, 1.4, 0.9, 7)).sheet("tinta", Mode.GLOW, 0x9FB8A6, 14, 0.4f, 32, 2, 2, 1, Geo.gate(mid, d, 0.2, 1.5, 0.14, 7)).sheet("dobra", Mode.WARP, 0xFFFFFF, 18, 0.5f, 26, 3, 3, 0, Geo.dome(mid, 0.3, 1.6, 8, -1.3, 1.4));
        if (b.lengthSqr() > 2) c.sheet("tinta", Mode.VOID, 0x16131C, 20, 0.5f, 30, 2, 2, 0, Geo.cord(mid, b.add(mid), 0.4, 8, 0.2, 0.2));
        burst(c, INK, Vec3.ZERO, 12, null, 0, 0.6);
        c.play();
    }

    /** Técnicas sem cena própria: a matéria nasce em volta do lugar e corre até onde a técnica aponta. */
    private static void spare(Stage c, int matter, Vfx.Mark m, float life) {
        if (m.n(2) >= 10) return; // fases que só atualizam o que já está no mundo
        Stuff f = ALL[matter];
        Vec3 at = m.at(4), b = m.at(7).subtract(at), low = new Vec3(0, 0.1, 0);
        float t = Math.min(life, 24);
        c.sheet(f.sky, f.body, f.deep, t, 0.45f, 28, 3, 2, 0, Geo.helix(low, 0.95, 0.45, 1.7, 1, 0.5, 8, 0)).sheet(f.sky, f.line, f.edge, t, 0.4f, 28, 2, 2, 1, Geo.helix(low, 0.85, 0.5, 1.8, 1, 0.22, 9, Math.PI)).sheet(f.floor, f.line, f.core, t, 0.35f, 32, 2, 4, 0, Geo.ring(0.08, 0.2, 1.2, 0.3, 6, 0));
        if (b.lengthSqr() > 2.5) c.sheet(f.sky, f.body, f.core, t, 0.45f, 28, 3, 2, 0, Geo.cord(low.add(0, 0.7, 0), b.add(0, 0.8, 0), 0.5, 6, 0.2, 0.15));
        burst(c, matter, at, 9, null, 0, 0.6);
        c.play();
    }

    private static void thread(Vfx.Mark m, int matter) {
        Stuff f = ALL[matter];
        Vec3 a = m.at(1), b = m.at(4).subtract(a);
        Stage.at(a).id(m.id()).sheet(f.sky, f.body, f.core, Math.max(8, m.v()[7]), 0.5f, 28, 2, 3, 0, Geo.cord(Vec3.ZERO, b, 0.35, 4, 0.1, 0.12)).sheet("corte_luz", f.line, f.edge, Math.max(7, m.v()[7] - 1), 0.4f, 28, 1, 1, 0, Geo.cord(Vec3.ZERO, b, 0.12, 3, 0.1, 0.12)).play();
    }

    private static void pact(Vfx.Mark m) {
        Vec3 d = Geo.flat(m.at(4)), mid = new Vec3(0, 0.9, 0);
        Stage.at(m.at(1)).id(m.id()).sheet("onda", Mode.GLOW, IVORY, 14, 0.3f, 40, 2, 5, 0, Geo.ring(0.1, 0.3, 3, 0.4, 7, 0.3)).sheet("onda", Mode.WARP, 0xFFFFFF, 12, 0.4f, 30, 3, 3, 0, Geo.gate(mid, d, 0.3, 2.4, 1, 6)).jet(Stage.motes(IVORY, 0xFFE4C0, 20).from(mid).ball(0.4).speed(2, 6)).light(IVORY, 7, 7, 6).play();
    }
}
