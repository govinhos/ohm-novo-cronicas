package com.ohm.client.render;

import com.ohm.client.render.PowerShapes.Matter;
import com.ohm.client.render.TrailShapes.Fx;
import com.ohm.combat.Powers;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import static com.ohm.client.render.PowerShapes.*;

/**
 * As habilidades da 0.10.7 (orientação 029): as matérias que Orun colhe e funde, o tempo e a gravidade de Aethr, os membros de Nhar e a
 * tinta do Avesso. Cada matéria tem corpo próprio (onda que enrola, cunha que rompe o piso, cristal, bolha, placa que esfria, papel que
 * rasga), para se reconhecer sem ler cor nenhuma. A água é verde-mar e o gelo é leitoso: azul continua sendo só o golpe do inimigo.
 */
final class NovaShapes {
    static final int SEA = 0x6FA79A, DEEP = 0x2E5A54, FOAM = 0xF1F7F2, SOIL = 0x6B5138, CLAY = 0xA58560, GUST = 0xE4EEDD, ICE = 0xCFE9E0, RIME = 0xFFFFFF;
    static final int MIRE = 0x4E3C2A, SHEEN = 0x8C7352, GRIT = 0xCDBB95, DUST = 0x8F7C58, PAPER = 0xECE6D6, INK = 0x16131C, PATINA = 0x9FB8A6;

    private NovaShapes() {}

    // ================================================================== peças
    private static Vec3 way(double t) { return new Vec3(Math.cos(t), 0, Math.sin(t)); }
    private static float fade(float age, float life) { return SpellMarks.out(age, life); }

    /** Onda que sobe, enrola e quebra em espuma. {@code curl} 0 a 1: quanto já virou. */
    static void wave(Telegraph.Pen pen, Vec3 c, Vec3 d, double tall, double half, double curl, float o) {
        Vec3 s = SpellMarks.side(d), was = null;
        final int n = 8;
        for (int i = 0; i <= n; i++) {
            double k = i / (double) n, t = k * (1.3 + 2.4 * curl), r = tall * (1 - 0.45 * k);
            Vec3 p = c.add(d.scale(tall * 0.55 * Math.sin(t) * (0.4 + curl) - tall * 0.25 * (1 - k))).add(0, k < 0.5 ? r * k * 2.4 : r * (0.85 + 0.35 * Math.cos((k - 0.5) * 2 * curl * 2.6)) * (1 - 0.35 * curl * (k - 0.5) * 2), 0);
            if (was != null) {
                double a = half * (1 - 0.25 * (k - 1.0 / n)), b = half * (1 - 0.25 * k);
                pen.quad(was.add(s.scale(a)), p.add(s.scale(b)), p.subtract(s.scale(b)), was.subtract(s.scale(a)), SpellMarks.mix(DEEP, SEA, (float) k), o * (float) (0.55 - 0.15 * k));
                for (int j = -1; j <= 1; j++) pen.tube(was.add(s.scale(a * 0.62 * j)), p.add(s.scale(b * 0.62 * j)), 0.018, 0.018, i > n - 3 ? FOAM : SEA, o * 0.9f, 0.01);
            }
            was = p;
        }
        for (int j = -4; j <= 4; j++) { Vec3 p = was.add(s.scale(half * 0.75 * j / 4)); pen.tube(p, p.add(d.scale(0.12)).add(0, -0.16 - 0.05 * (j & 1), 0), 0.07, 0.015, FOAM, o, 0.01); } // a crista desfia
    }

    /** Gota comprida, com brilho. */
    static void bead(Telegraph.Pen pen, Vec3 p, double r, int rgb, float o) {
        pen.tube(p.add(0, r * 1.8, 0), p, 0.004, r, rgb, o, 0);
        pen.tube(p, p.add(0, -r * 0.8, 0), r, r * 0.3, rgb, o, 0);
        pen.tube(p.add(0, r * 0.9, 0), p.add(0, r * 0.1, 0), 0.004, r * 0.35, FOAM, o, 0.02);
    }

    /** Cunha de terra que rompe o piso, inclinada para {@code d}. */
    static void slab(Telegraph.Pen pen, Vec3 c, Vec3 d, double tall, double half, float o) {
        if (tall < 0.05) return;
        Vec3 s = SpellMarks.side(d).scale(half), lean = d.scale(tall * 0.35), up = UP.scale(tall), b = d.scale(-half * 0.8);
        Vec3 f1 = c.add(s), f2 = c.subtract(s), t1 = c.add(up).add(lean).add(s.scale(0.55)), t2 = c.add(up.scale(0.86)).add(lean).subtract(s.scale(0.5)), b1 = f1.add(b), b2 = f2.add(b), u1 = t1.add(b.scale(0.35)), u2 = t2.add(b.scale(0.35));
        pen.quad(f1, t1, t2, f2, CLAY, o);
        pen.quad(b1, u1, u2, b2, SOIL, o);
        pen.quad(f1, t1, u1, b1, SOIL, o);
        pen.quad(f2, t2, u2, b2, 0x4A3826, o);
        pen.quad(t1, t2, u2, u1, 0xC4A880, o);
        pen.tube(f1.lerp(f2, 0.35).add(d.scale(0.02)), t1.lerp(t2, 0.6).add(d.scale(0.02)), 0.02, 0.008, 0x3A2C1E, o, 0.01);
    }

    /** Fita de vento que se torce em volta do caminho, com folhas no meio. */
    static void gust(Telegraph.Pen pen, Vec3 a, Vec3 b, double r, float age, int id, float o) {
        Vec3 d = b.subtract(a);
        if (d.lengthSqr() < 1e-4) return;
        Vec3 s = SpellMarks.side(d), u = s.cross(d.normalize());
        for (int f = 0; f < 3; f++) {
            Vec3 was = null, out = null;
            for (int i = 0; i <= 12; i++) {
                double k = i / 12.0, t = k * 8 + f * 2.1 - age * 0.45 + id, q = r * (0.35 + 0.65 * k);
                Vec3 w = s.scale(Math.cos(t)).add(u.scale(Math.sin(t))), p = a.add(d.scale(k)).add(w.scale(q)), e = p.add(w.scale(0.10 + 0.08 * k));
                if (was != null) pen.quad(was, p, e, out, f == 1 ? 0xFFFFFF : GUST, o * (float) (0.55 * Math.sin(Math.PI * Mth.clamp(k + 0.1, 0, 1))));
                was = p;
                out = e;
            }
        }
        for (int i = 0; i < 3; i++) { double k = (age * 0.06 + SpellMarks.rnd(id, i)) % 1, t = k * 8 - age * 0.45; leaf(pen, a.add(d.scale(k)).add(s.scale(Math.cos(t) * r)).add(u.scale(Math.sin(t) * r)), t, 0.2, o); }
    }

    /** Cristal de gelo de quatro faces, com aresta clara. */
    static void spike(Telegraph.Pen pen, Vec3 p, Vec3 d, double len, double w, float o) {
        if (len < 0.04) return;
        Vec3 n = d.normalize(), s = SpellMarks.side(n).scale(w), u = SpellMarks.side(n).cross(n).scale(w), m = p.add(n.scale(len * 0.35)), t = p.add(n.scale(len));
        Vec3[] q = {m.add(s), m.add(u), m.subtract(s), m.subtract(u)};
        for (int i = 0; i < 4; i++) {
            Vec3 a = q[i], b = q[(i + 1) % 4];
            pen.quad(p, a, t, b, i % 2 == 0 ? ICE : 0xA9CFC4, o * 0.72f);
            pen.tube(a, t, 0.014, 0.004, RIME, o, 0.01);
        }
        pen.tube(p, t, w * 0.25, 0.003, RIME, o * 0.8f, 0);
    }

    /** Bolha de lama que incha e estoura. */
    static void blob(Telegraph.Pen pen, Vec3 c, double r, float age, int id, float o) {
        double k = (age * 0.05 + SpellMarks.rnd(id, 3)) % 1, h = r * 0.8 * Math.sin(Math.PI * k), q = r * (0.5 + 0.5 * k);
        for (int i = 0; i < 6; i++) {
            Vec3 a = way(i * Math.PI / 3).scale(q), b = way((i + 1) * Math.PI / 3).scale(q);
            pen.quad(c.add(a), c.add(a.scale(0.5)).add(0, h, 0), c.add(b.scale(0.5)).add(0, h, 0), c.add(b), i % 2 == 0 ? MIRE : 0x5E4A34, o);
            pen.quad(c.add(a.scale(0.5)).add(0, h, 0), c.add(0, h * 1.15, 0), c.add(0, h * 1.15, 0), c.add(b.scale(0.5)).add(0, h, 0), SHEEN, o * 0.9f);
        }
        if (k > 0.85) for (int i = 0; i < 4; i++) pen.tube(c.add(0, h, 0), c.add(way(i * 1.57).scale(r * 0.8)).add(0, h + 0.2, 0), 0.05, 0.006, SHEEN, o, 0);
    }

    /** Placa de escória: preta, com veios que vão de incandescentes a cinza ({@code hot} 1 a 0). */
    static void slag(Telegraph.Pen pen, Vec3 c, Vec3 u, Vec3 s, float hot, float o) {
        Vec3 n = u.cross(s).normalize().scale(0.05);
        for (int h = -1; h <= 1; h += 2) {
            pen.quad(c.add(n.scale(h)).add(u).add(s.scale(0.8)), c.add(n.scale(h)).subtract(u).add(s), c.add(n.scale(h)).subtract(u).subtract(s), c.add(n.scale(h)).add(u.scale(0.85)).subtract(s.scale(0.75)), SpellMarks.mix(0x4A4644, 0x2A1C18, hot), o);
            int vein = SpellMarks.mix(0x77706A, HOT, hot);
            Vec3 m = c.add(n.scale(h * 1.2));
            pen.tube(m.add(u.scale(0.9)).add(s.scale(0.2)), m.subtract(s.scale(0.25)), 0.025, 0.035, vein, o, 0.01);
            pen.tube(m.subtract(s.scale(0.25)), m.subtract(u.scale(0.9)).add(s.scale(0.35)), 0.035, 0.02, vein, o, 0.01);
            pen.tube(m.subtract(s.scale(0.25)), m.subtract(s.scale(0.9)).add(u.scale(0.3)), 0.03, 0.008, vein, o, 0.01);
        }
    }

    /** Folha escrita: papel com linhas de tinta e a borda rasgada. {@code u} e {@code s} são as meias medidas. */
    static void paper(Telegraph.Pen pen, Vec3 c, Vec3 u, Vec3 s, int id, float o) {
        Vec3 n = u.cross(s);
        n = n.lengthSqr() < 1e-8 ? Vec3.ZERO : n.normalize().scale(0.012);
        for (int i = 0; i < 4; i++) { // quatro tiras de altura desigual: a folha nunca foi inteira
            double a = -1 + i * 0.5, top = 1 - 0.28 * SpellMarks.rnd(id, i), low = 1 - 0.22 * SpellMarks.rnd(id, i + 7);
            pen.quad(c.add(s.scale(a)).add(u.scale(top)), c.add(s.scale(a + 0.5)).add(u.scale(1 - 0.28 * SpellMarks.rnd(id, i + 1))), c.add(s.scale(a + 0.5)).subtract(u.scale(1 - 0.22 * SpellMarks.rnd(id, i + 8))), c.add(s.scale(a)).subtract(u.scale(low)), i % 2 == 0 ? PAPER : 0xDDD5C2, o);
        }
        double w = s.length() * 0.035;
        for (int h = -1; h <= 1; h += 2) for (int i = 0; i < 4; i++) { Vec3 l = c.add(n.scale(h)).add(u.scale(0.55 - 0.36 * i)); pen.tube(l.subtract(s.scale(0.7)), l.add(s.scale(0.1 + 0.55 * SpellMarks.rnd(id, i + 20))), w, w * 0.5, INK, o, 0.004); }
    }

    /** Pincelada: grossa no meio, com respingo no fim. */
    static void stroke(Telegraph.Pen pen, Vec3 a, Vec3 b, double w, float o) {
        Vec3 d = b.subtract(a), s = SpellMarks.side(d), was = a;
        for (int i = 1; i <= 7; i++) { double k = i / 7.0; Vec3 p = a.add(d.scale(k)).add(s.scale(0.06 * d.length() * Math.sin(k * Math.PI))); pen.tube(was, p, w * (0.25 + Math.sin(Math.PI * (k - 1 / 7.0))), w * (0.2 + Math.sin(Math.PI * k) * 0.95), INK, o, 0); pen.tube(was, p, w * 0.18, w * 0.18, PATINA, o * 0.85f, 0.03); was = p; }
        for (int i = 0; i < 3; i++) { Vec3 p = b.add(d.normalize().scale(0.1 + 0.12 * i)).add(s.scale(0.07 * (i - 1))); pen.tube(p, p.add(0, -0.06, 0), 0.03, 0.01, INK, o, 0); }
    }

    /** Braço de osso com ombro, cotovelo e garra. */
    static void arm(Telegraph.Pen pen, Vec3 a, Vec3 elbow, Vec3 hand, double w, float age, float o) {
        pen.tube(a, elbow, w * 1.1, w * 0.75, BONE, o, 0);
        pen.tube(elbow, hand, w * 0.9, w * 0.55, BONE, o, 0);
        fiber(pen, a, elbow, w * 1.3, age, o * 0.8f);
        for (Vec3 j : new Vec3[] {a, elbow, hand}) { pen.tube(j.add(0, w * 1.3, 0), j.subtract(0, w * 1.3, 0), w * 1.25, w * 1.25, HORN, o, 0); }
        Vec3 d = hand.subtract(elbow).normalize(), s = SpellMarks.side(d);
        for (int i = -1; i <= 1; i++) hook(pen, hand.add(s.scale(w * 0.9 * i)), d.add(s.scale(0.3 * i)).normalize(), w * 7, BONE, o);
    }

    // ================================================================== golpes da tabela
    /** Um ponto do golpe: onde, para onde aponta, quando nasce (0 a 1) e o tamanho. */
    private record Spot(Vec3 at, Vec3 way, double k, double size) {}

    /** O golpe na matéria {@code m}: a forma espalha pontos e cada matéria os veste do seu jeito. */
    static void form(Telegraph.Pen pen, Matter m, Powers.Shape s, Vec3 c, Vec3 d, double a, double b, float age, float life, int act, int id) {
        java.util.List<Spot> out = new java.util.ArrayList<>();
        Vec3 side = SpellMarks.side(d);
        float go = SpellMarks.in(age, s == Powers.Shape.LINE ? 5 : 4), o = s == Powers.Shape.ZONE ? SpellMarks.in(age, 4) * Mth.clamp((life - age) / 8, 0, 1) : fade(age, life);
        boolean in = act == Powers.Act.PULL.ordinal();
        switch (s) {
            case LINE -> { int n = Mth.clamp((int) Math.ceil(a / 0.9), 3, 11); for (int i = 0; i < n; i++) { double k = (i + 0.5) / n; if (k <= go) out.add(new Spot(c.add(d.scale(a * k)).add(side.scale((SpellMarks.rnd(id, i) - 0.5) * b * 0.9)), d, k, 0.45 + b * 0.45)); } }
            case ARC -> { int n = Mth.clamp((int) (a * b * 1.1), 4, 11); for (int i = 0; i < n; i++) { double k = (i + 0.5) / n; Vec3 w = turn(d, side, -b + 2 * b * k); if (k <= go) out.add(new Spot(c.add(w.scale(a * (0.62 + 0.24 * go))), w, k, 0.75)); } }
            case RING -> { int n = Mth.clamp((int) (a * 3), 6, 12); double r = in ? a * (1 - 0.75 * go) : a * (0.25 + 0.7 * go); for (int i = 0; i < n; i++) { Vec3 w = way(i * Math.PI * 2 / n + SpellMarks.rnd(id, 0)); out.add(new Spot(c.add(w.scale(r)), in ? w.scale(-1) : w, 0, 0.55 + a * 0.08)); } }
            case CROSS -> { for (int h = -1; h <= 1; h += 2) for (int i = 0; i < 5; i++) { double k = (i + 0.5) / 5; if (k <= SpellMarks.in(Math.max(0, age - (h > 0 ? 2 : 0)), 3)) out.add(new Spot(c.add(side.scale(h * a * 0.42 * (2 * k - 1))).add(0, 0.25 + 1.5 * k, 0), side.scale(h).add(0, 0.7, 0).normalize(), k, 0.6)); } }
            case PILLAR -> { for (int i = 0; i < 7; i++) { double k = i / 7.0, t = i * 2.4 + age * 0.05; if (k <= go) out.add(new Spot(c.add(way(t).scale(a * (0.85 - 0.4 * k))).add(0, k * Math.min(2.2, b * 0.7), 0), way(t).scale(0.3).add(0, 1, 0).normalize(), k, 0.65)); } }
            case ZONE -> { for (int i = 0; i < 9; i++) { double t = i * 2.4; out.add(new Spot(c.add(way(t).scale(a * Math.sqrt((i + 0.5) / 9))), way(t), 0, 0.7)); } }
            default -> { }
        }
        ground(pen, m, s, c, d, side, a, b, go, o);
        for (int i = 0; i < out.size(); i++) spot(pen, m, out.get(i), Math.max(0, age - (float) out.get(i).k * 4), i, id + i * 3, o, s);
    }

    /** O que a matéria faz com o piso, na medida exata do golpe. */
    private static void ground(Telegraph.Pen pen, Matter m, Powers.Shape s, Vec3 c, Vec3 d, Vec3 side, double a, double b, float go, float o) {
        int edge = switch (m) { case WATER -> FOAM; case EARTH, MUD -> CLAY; case WIND -> GUST; case ICE -> RIME; case SLAG, THERMAL -> HOT; case SAND -> GRIT; default -> INK; };
        int bed = switch (m) { case WATER -> DEEP; case EARTH, MUD -> MIRE; case WIND -> GUST; case ICE -> ICE; case SLAG, THERMAL -> COAL; case SAND -> DUST; default -> PAPER; };
        float q = m == Matter.WIND ? 0.12f : 0.34f;
        switch (s) {
            case LINE -> { pen.strip(c, c.add(d.scale(a * go)), side, b * 0.9, bed, o * q, 0.01); for (int h = -1; h <= 1; h += 2) pen.strip(c.add(side.scale(h * b)), c.add(side.scale(h * b)).add(d.scale(a * go)), side, 0.03, edge, o * 0.8f, 0.015); }
            case ARC -> { WeaponShapes.crescent(pen, c.add(0, 0.02, 0), d, side, a, b, 0.5, 0.05, bed, o * q * 1.4f, 0, go, 18); WeaponShapes.crescent(pen, c.add(0, 0.03, 0), d, side, a, b, 0.05, 0.02, edge, o * 0.9f, 0, go, 18); }
            case CROSS -> pen.strip(c.subtract(side.scale(a * 0.42)), c.add(side.scale(a * 0.42)), d, 0.10, edge, o * 0.7f, 0.01);
            default -> { SpellMarks.disc(pen, c.add(0, 0.01, 0), a * (s == Powers.Shape.ZONE ? 1 : go), bed, o * q); SpellMarks.ring(pen, c.add(0, 0.02, 0), a, 0.05, 1, edge, o * 0.85f); }
        }
    }

    private static void spot(Telegraph.Pen pen, Matter m, Spot p, float age, int i, int id, float o, Powers.Shape s) {
        Vec3 f = new Vec3(p.way.x, 0, p.way.z);
        f = f.lengthSqr() < 1e-4 ? way(id) : f.normalize();
        boolean air = s == Powers.Shape.CROSS;
        switch (m) {
            case WATER -> { if (i % 2 == 0 || s != Powers.Shape.LINE) wave(pen, p.at, f, p.size * (s == Powers.Shape.ZONE ? 0.5 : 1.25), p.size * 0.65, Mth.clamp(age / 12, 0, 1), o); else for (int j = 0; j < 3; j++) bead(pen, p.at.add(f.scale(0.09 * age)).add(0, 0.5 + 0.2 * j + 0.10 * age - 0.012 * age * age, 0), 0.06, SEA, o); }
            case EARTH -> { double h = p.size * 1.7 * Math.min(1, age / 3); slab(pen, air ? p.at.add(0, -0.3, 0) : p.at, f, air ? h * 0.5 : h, p.size * 0.5, Math.min(1, o * 1.8f)); if (age > 1) WeaponShapes.chip(pen, p.at.add(0, 0.3, 0), 0.08, id, age, CLAY, o); }
            case WIND -> gust(pen, p.at.add(0, air ? 0 : 0.5, 0), p.at.add(p.way.scale(1.1)).add(0, air ? 0 : 0.7, 0), 0.32 * p.size, age, id, o);
            case ICE -> { if (!air) for (int j = -1; j <= 1; j++) { Vec3 w = f.add(SpellMarks.side(f).scale(0.45 * j)).normalize(), bend = p.at.add(w.scale(0.55 * p.size * Math.min(1, age / 3))); pen.tube(p.at.add(0, 0.03, 0), bend.add(0, 0.03, 0), 0.035, 0.02, RIME, o, 0); pen.tube(bend.add(0, 0.03, 0), bend.add(w.scale(0.4 * p.size * Math.min(1, age / 5))).add(SpellMarks.side(f).scale(0.12 * (j == 0 ? 1 : -j))).add(0, 0.03, 0), 0.02, 0.003, ICE, o, 0); } for (int j = -1; j <= 1; j++) spike(pen, p.at, UP.scale(air ? 0.1 : 1).add(f.scale(0.35 + 0.1 * j)).add(SpellMarks.side(f).scale(0.45 * j)).normalize(), p.size * (j == 0 ? 1.6 : 0.95) * Math.min(1, age / 2.5), 0.12, Math.min(1, o * 1.6f)); if (age > 3) WeaponShapes.chip(pen, p.at.add(0, 0.6, 0), 0.05, id, age - 3, RIME, o); }
            case MUD -> blob(pen, p.at.add(0, 0.02, 0), p.size * 0.6, age, id, Math.min(1, o * 1.4f));
            case SLAG -> { if (age > 5) for (int j = -1; j <= 1; j++) shard(pen, p.at.add(SpellMarks.side(f).scale(0.24 * j)).add(0, 0.75 + 0.05 * j, 0), 0.10, j + i, 0x2A1C18, 0x77706A, o * SpellMarks.in(age - 5, 6)); slag(pen, p.at.add(0, 0.45 * Math.min(1, age / 3), 0), UP.scale(0.4).add(f.scale(0.15)), SpellMarks.side(f).scale(0.34), Mth.clamp(1 - age / 14, 0, 1), Math.min(1, o * 1.6f)); if (i % 2 == 0) flame(pen, p.at, 0.4, age, id, o); }
            case THERMAL -> { for (int j = 0; j < 3; j++) { double k = (age * 0.05 + j / 3.0 + SpellMarks.rnd(id, j)) % 1; Vec3 q = p.at.add(0, 2.4 * k, 0).add(SpellMarks.side(f).scale(0.2 * Math.sin(k * 9 + id))); pen.tube(q, q.add(SpellMarks.side(f).scale(0.12 * Math.cos(k * 9 + id))).add(0, 0.45, 0), 0.05, 0.015, j == 0 ? HOT : EMBER, o * (float) Math.sin(Math.PI * k), 0); } }
            case SAND -> { Vec3 q = SpellMarks.side(f); for (int j = 0; j < 4; j++) { double y = (air ? 0 : 0.3) + 0.32 * j, t = ((age * 0.14 + SpellMarks.rnd(id, j)) % 1 - 0.5) * 1.6; Vec3 u = p.at.add(q.scale(t)).add(0, y, 0); pen.tube(u, u.add(q.scale(0.55)), 0.035, 0.003, j % 2 == 0 ? GRIT : DUST, o, 0); } }
            default -> { if (i % 2 == 0) paper(pen, p.at.add(0, (air ? 0 : 0.7) + 0.03 * age, 0), UP.scale(0.34).add(f.scale(0.16 * Math.sin(age * 0.4 + id))), SpellMarks.side(f).scale(0.24), id, o); else stroke(pen, p.at.add(0, air ? -0.3 : 0.15, 0), p.at.add(p.way.scale(0.7)).add(0, air ? 0.4 : 0.95, 0), 0.08, o); }
        }
    }

    /** Peça que o poder prende nos pontos vivos da assinatura da arma ({@link ArmSeals}). */
    static void cling(Telegraph.Pen pen, Matter m, Vec3 p, Vec3 w, float age, int id, float o) {
        switch (m) {
            case WATER -> bead(pen, p.add(w.scale(0.05 * age)), 0.09, SEA, o);
            case EARTH -> slab(pen, p.add(0, -0.15, 0), SpellMarks.side(w), 0.34, 0.13, o);
            case WIND -> gust(pen, p, p.add(w.scale(0.6)), 0.12, age, id, o);
            case ICE -> spike(pen, p, w.add(0, 0.2, 0), 0.5, 0.07, o);
            case MUD -> pen.tube(p, p.add(0, -0.3 - 0.02 * age, 0), 0.08, 0.02, SHEEN, o, 0);
            case SLAG -> slag(pen, p, UP.scale(0.18), SpellMarks.side(new Vec3(w.x, 0, w.z)).scale(0.14), Mth.clamp(1 - age / 12, 0, 1), o);
            case THERMAL -> flame(pen, p, 0.4, age, id, o);
            case SAND -> pen.tube(p, p.add(SpellMarks.side(w).scale(0.5)), 0.04, 0.003, GRIT, o, 0);
            default -> paper(pen, p.add(w.scale(0.04 * age)), UP.scale(0.17), SpellMarks.side(new Vec3(w.x, 0, w.z)).scale(0.12), id, o);
        }
    }

    // ================================================================== técnicas
    static void draw(Fx x, int power, int k) {
        if (power <= 3 && k >= 16 && (x.phase == 16 || x.phase == 17) && !(power == 3 && k == 23)) { // enlace (combat/Bond): só o golpe que levou a matéria
            if (x.phase == 16) for (int i = -1; i <= 1; i += 2) WeaponShapes.crescent(x.pen, x.at.add(0, 0.12 * i, 0), x.d, x.s, 1.0, 0.8, 0.08, 0, power == 1 ? IVORY : power == 3 ? BONE : 0xE8C9A0, x.out, 0, x.go(3), 12);
            return;
        }
        if ((power == 1 || power == 3) && k >= 19) { four(x, power, k); return; }
        switch (power) {
            case 1 -> { switch (k) { case 15 -> kept(x); case 16 -> fold(x); case 17 -> fall(x); default -> horizon(x); } }
            case 2 -> orun(x, k);
            case 3 -> { switch (k) { case 15 -> arms(x); case 16 -> ribs(x); case 17 -> relic(x); default -> cortege(x); } }
            default -> { switch (k) { case 15 -> error(x); case 16 -> name(x); case 17 -> page(x); case 18 -> absence(x); case 19 -> witness(x); case 20 -> duel(x); case 21 -> clause(x); default -> loan(x, k); } }
        }
    }

    /** Aethr e Nhar do novo combate sem o Photon: só o que diz área, linha e contato. As cenas são de client/vfx. */
    private static void four(Fx x, int power, int k) {
        int phase = x.phase - 10, one = power == 1 ? IVORY : BONE, two = power == 1 ? VIOLET : SINEW;
        if (phase < 0 || phase == 9) return;
        if (power == 1 && k == 19 || power == 3 && k == 22) {
            Vec3 a = x.at.add(0, power == 1 ? 1.1 : 0.08, 0), b = x.to.add(0, power == 1 ? 1.1 : 0.08, 0);
            x.pen.tube(a, a.lerp(b, x.go(5)), 0.07, 0.03, one, x.out, 0);
            if (power == 3) SpellMarks.ring(x.pen, x.at.lerp(x.to, Mth.clamp((x.age - 12) / 20, 0, 1)).add(0, 0.05, 0), 1.2, 0.08, 1, one, x.out);
            return;
        }
        if (x.a > 1.1 && !(power == 1 && k == 21 && phase == 2)) SpellMarks.ring(x.pen, (x.hold > 0 && power == 3 && phase == 0 ? x.me : x.at).add(0, 0.05, 0), x.a, 0.10, 1, phase == 0 ? two : one, x.out);
        else for (int i = -1; i <= 1; i++) WeaponShapes.crescent(x.pen, x.at.add(0, power == 1 ? 0 : 0.9 + 0.2 * i, 0), x.d, x.s, 1.1, 0.8, 0.10, 0, i == 0 ? one : two, x.out, 0, x.go(3), 12);
    }

    // ------------------------------------------------------------------ Aethr
    /** Mostrador sem ponteiro que gira devagar e engasga: o tempo daquele ponto parou. */
    private static void dial(Fx x, Vec3 c, Vec3 s, Vec3 u, double r, float o) {
        double tick = Math.floor(x.age / 5) * 0.26 + 0.26 * Math.pow((x.age % 5) / 5, 6);
        WeaponShapes.halo(x.pen, c, s, u, r, 0.03, IVORY, o, 24);
        WeaponShapes.halo(x.pen, c, s, u, r * 0.62, 0.015, VIOLET, o, 20);
        for (int i = 0; i < 12; i++) { double t = i * Math.PI / 6 + tick; Vec3 w = s.scale(Math.cos(t)).add(u.scale(Math.sin(t))); x.pen.tube(c.add(w.scale(r * 0.78)), c.add(w.scale(r * (i % 3 == 0 ? 1.18 : 0.94))), 0.02, 0.006, i % 3 == 0 ? IVORY : VIOLET, o, 0.01); }
    }

    /** Ar que entorta a luz: três fatias marfim desencontradas, como olhar por um vidro grosso. */
    private static void refraction(Fx x, Vec3 c, Vec3 d, double r, float o) {
        for (int i = -1; i <= 1; i++) {
            Vec3 p = c.add(d.scale(0.16 * i)).add(x.s.scale(0.05 * i * Math.sin(x.age * 0.17 + i)));
            WeaponShapes.crescent(x.pen, p, UP, x.s, r * (1 - 0.18 * Math.abs(i)), 1.1, 0.045, 0.004, IVORY, o * (i == 0 ? 0.9f : 0.55f), 0, 1, 14);
            WeaponShapes.crescent(x.pen, p, UP.scale(-1), x.s, r * (1 - 0.18 * Math.abs(i)), 1.1, 0.045, 0.004, i == 0 ? IVORY : VIOLET, o * (i == 0 ? 0.9f : 0.55f), 0, 1, 14);
        }
    }

    private static void kept(Fx x) {
        if (x.phase == 0) { // à espera: o mostrador pequeno na mão
            if (!x.close) dial(x, x.me.add(x.side.scale(-0.5)).add(x.mine.scale(0.35)).add(0, 1.25, 0), x.side, UP, 0.26, x.hold);
            hexagon(x.pen, x.me.add(0, 0.04, 0), 0.6, 0.04, x.age * 0.03, VIOLET, x.hold);
            return;
        }
        if (x.phase == 3) { // solta: o traço interrompido termina de onde parou, e o ar atrasado chega de uma vez
            Vec3 c = x.at.add(0, x.at.y - Math.floor(x.at.y) < 0.2 ? 0.9 : 0, 0);
            refraction(x, c, x.d, 0.5 + 0.35 * x.go(3), x.out);
            x.pen.tube(c, c.add(x.d.scale(2.2 * x.go(2))), 0.10 * x.out, 0.01, IVORY, x.out, 0.06);
            for (int i = 0; i < 4; i++) { float a = Math.max(0, x.age - i * 1.5f); WeaponShapes.halo(x.pen, c.add(x.d.scale(0.45 * i)), x.s, UP, 0.18 + 0.10 * a, 0.045, i % 2 == 0 ? IVORY : VIOLET, fade(a, 14), 20); }
            return;
        }
        // guardado: o golpe (1) ou a flecha (2) pendurado no instante em que parou
        Vec3 c = x.at.add(0, x.phase == 1 ? 0.6 : 0, 0);
        float left = Mth.clamp((x.life - x.age) / x.life, 0, 1);
        dial(x, c, x.s, UP, 0.62, x.hold);
        SpellMarks.ring(x.pen, new Vec3(c.x, x.at.y - (x.phase == 2 ? 1 : 0) + 0.05, c.z), 0.7, 0.06, left, IVORY, x.hold); // quanto falta para soltar sozinho
        for (int i = 0; i < 5; i++) { double t = i * 1.257; Vec3 w = x.s.scale(Math.cos(t)).add(0, Math.sin(t), 0); shard(x.pen, c.add(w.scale(0.42)).subtract(x.d.scale(0.12 * i)), 0.08, t, STONE, IVORY, x.hold); } // lascas paradas no ar
        refraction(x, c, x.d, 0.34 + 0.02 * Math.sin(x.age * 0.2), x.hold);
        x.pen.tube(c.subtract(x.d.scale(1.5)), c, 0.004, 0.07, IVORY, x.hold, 0.04); // vinha dali e parou aqui: o traço acaba reto, contra nada
        WeaponShapes.halo(x.pen, c, x.s, UP, 0.12, 0.05, IVORY, x.hold, 6);
        for (int i = 1; i <= 4; i++) x.pen.tube(c.add(x.d.scale(0.3 * i)), c.add(x.d.scale(0.3 * i + 0.14)), 0.014, 0.014, VIOLET, x.hold * (0.8f - 0.16f * i), 0); // e iria para lá
        if (x.phase == 1) for (int h = -1; h <= 1; h += 2) lens(x.pen, c.subtract(x.s.scale(0.7)).add(0, -0.45 * h, 0), x.s.add(0, 0.62 * h, 0).normalize(), UP, 1.5, 0.08, NIGHT, x.hold * 0.8f, IVORY, x.hold); // o corte congelado
    }

    /** Uma face da dobra: janela de seis lados com outro lugar dentro. */
    private static void face(Fx x, Vec3 p, Vec3 n, double r, int glow, float o) {
        Vec3 c = p.add(0, 1.15, 0), s = SpellMarks.side(n), was = null;
        for (int i = 0; i <= 6; i++) {
            double t = i * Math.PI / 3 + Math.PI / 6;
            Vec3 q = c.add(s.scale(Math.cos(t) * r)).add(0, Math.sin(t) * r * 1.15, 0);
            if (was != null) { x.pen.quad(c, was, q, c, NIGHT, o * 0.55f); x.pen.tube(was, q, 0.045, 0.045, glow, o, 0.01); }
            was = q;
        }
        for (int i = 1; i <= 3; i++) { double q = ((x.age * 0.025 + i / 3.0) % 1); Vec3 z = null; for (int j = 0; j <= 6; j++) { double t = j * Math.PI / 3 + Math.PI / 6 + q; Vec3 e = c.subtract(n.scale(0.5 * (1 - q))).add(s.scale(Math.cos(t) * r * q)).add(0, Math.sin(t) * r * 1.15 * q, 0); if (z != null) x.pen.tube(z, e, 0.012, 0.012, VIOLET, o * (float) (0.9 - 0.6 * q), 0); z = e; } } // corredor que se afunda
        hexagon(x.pen, p.add(0, 0.04, 0), r * 0.7, 0.05, 0, glow, o);
    }

    private static void fold(Fx x) {
        if (x.phase == 0) { face(x, x.at, x.d, 0.95 * x.go(6), IVORY, x.hold); return; }
        if (x.phase == 1) {
            face(x, x.at, x.d, 0.95, IVORY, x.hold);
            face(x, x.to, x.d.scale(-1), 0.95 * x.go(6), VIOLET, x.hold);
            for (int i = 0; i < 7; i++) { double k = (i + (x.age * 0.05) % 1) / 7; WeaponShapes.diamond(x.pen, x.at.lerp(x.to, k).add(0, 0.12 + 0.25 * Math.sin(Math.PI * k), 0), 0.08, x.age * 0.2, x.hold * 0.7f); }
            return;
        }
        for (int h = 0; h < 2; h++) { Vec3 p = h == 0 ? x.at : x.to; float a = Math.max(0, x.age - h * 3); face(x, p, h == 0 ? x.d : x.d.scale(-1), 0.95 * (h == 0 ? 1 - 0.7 * x.go(8) : 1 + 0.25 * SpellMarks.in(a, 4)), h == 0 ? VIOLET : IVORY, fade(a, x.life)); }
        lens(x.pen, x.at.add(0, 1.1, 0), x.d, UP, 1.1 * (1 - x.go(5)), 0.6, NIGHT, x.out, IVORY, x.out); // entra
        for (int i = 0; i < 9; i++) { double t = i * 0.7; Vec3 w = x.s.scale(Math.cos(t)).add(0, Math.sin(t), 0); x.pen.tube(x.to.add(0, 1.1, 0), x.to.add(0, 1.1, 0).add(w.scale(0.4 + 0.12 * x.age)), 0.05, 0.004, i % 2 == 0 ? IVORY : VIOLET, x.out, 0); } // e estoura do outro lado
    }

    private static void fall(Fx x) {
        double r = x.a;
        if (x.phase == 0) { // o ponto pesa: tudo em volta se inclina para ele
            Vec3 c = x.at.add(0, 1.4, 0);
            double beat = 1 + 0.06 * Math.sin(x.age * 0.25);
            hexagon(x.pen, x.at.add(0, 0.04, 0), r, 0.06, x.age * 0.01, IVORY, x.hold);
            for (int i = 0; i < 3; i++) WeaponShapes.halo(x.pen, c, way(x.age * 0.05 + i * 2.1), way(x.age * 0.05 + i * 2.1 + 1.57).add(0, 0.7 - 0.5 * i, 0).normalize(), 0.42 * beat + 0.05 * i, 0.03, i == 1 ? VIOLET : IVORY, x.hold, 20);
            WeaponShapes.diamond(x.pen, c, 0.3 * beat, x.age * 0.1, x.hold);
            for (int i = 0; i < 12; i++) { double k = 1 - (x.age * 0.02 + x.r(i)) % 1, t = i * 2.4 + (1 - k) * 2.2; Vec3 p = x.at.add(way(t).scale(r * k)).add(0, 0.1 + 1.3 * (1 - k) * (1 - k), 0); shard(x.pen, p, 0.10 + 0.05 * x.r(i + 9), t, STONE, i % 3 == 0 ? IVORY : VIOLET, x.hold * (float) Math.min(1, 3 * k)); if (i % 3 == 0) x.pen.tube(p, p.lerp(c, 0.25), 0.02, 0.003, VIOLET, x.hold * 0.7f, 0); }
            for (int i = 0; i < 4; i++) { Vec3 w = way(i * Math.PI / 2 + 0.4); for (int h = 0; h < 2; h++) x.pen.tube(x.at.add(w.scale(r)).add(0, 0.05, 0), x.at.add(w.scale(r - 0.35)).add(SpellMarks.side(w).scale(h == 0 ? 0.2 : -0.2)).add(0, 0.05, 0), 0.04, 0.01, IVORY, x.hold, 0); } // setas: para onde pode cair
            return;
        }
        float g = x.go(5);
        if (x.phase == 2) { // cai de lado: colunas de peso atravessam a área
            for (int i = 0; i < 9; i++) { double y = 0.2 + 0.3 * (i % 4), z = (x.r(i) - 0.5) * 2 * r; Vec3 a = x.at.subtract(x.d.scale(r)).add(x.s.scale(z)).add(0, y, 0); x.pen.tube(a.add(x.d.scale(2 * r * Math.max(0, g - 0.35))), a.add(x.d.scale(2.2 * r * g)), 0.012, 0.07, i % 2 == 0 ? IVORY : VIOLET, x.out, 0); shard(x.pen, a.add(x.d.scale(2.2 * r * g)), 0.2, i + x.age * 0.3, STONE, IVORY, x.out); }
            WeaponShapes.crescent(x.pen, x.at.add(x.d.scale(r * g)).add(0, 1, 0), UP, x.s, 1.7, 1.4, 0.3, 0.02, NIGHT, x.out * 0.7f, 0, 1, 16);
            return;
        }
        boolean up = x.phase == 3;
        if (x.age < 5) for (int i = 0; i < 14; i++) { // o peso volta: a poeira da área inteira corre para o centro antes do baque
            double q = r * (1.05 - 0.85 * x.go(4)) * (0.7 + 0.3 * x.r(i + 30)), t = i * 0.449 + 0.25 * x.go(4);
            x.pen.tube(x.at.add(way(t).scale(q + 0.7)).add(0, 0.08, 0), x.at.add(way(t).scale(q)).add(0, 0.12 + 0.2 * x.r(i), 0), 0.004, 0.06, i % 3 == 0 ? IVORY : STONE, 1 - x.age / 6, 0);
        }
        for (int i = 0; i < 12; i++) { double t = i * Math.PI / 6 + 0.3 * x.r(i), q = r * (0.35 + 0.6 * x.r(i + 5)), y = up ? 3.2 * g * (0.5 + 0.5 * x.r(i + 20)) : 3.2 * Math.max(0, 1 - x.age / 3.5); Vec3 p = x.at.add(way(t).scale(q)).add(0, y, 0); x.pen.tube(p.add(0, up ? -0.9 : 0.9, 0), p, 0.004, 0.06, i % 2 == 0 ? IVORY : VIOLET, x.out, 0); shard(x.pen, p, 0.2, t + x.age * 0.1, STONE, IVORY, x.out); }
        if (!up && x.age > 3) for (int i = 0; i < 8; i++) { Vec3 w = way(i * Math.PI / 4 + 0.2 * x.r(i)); lens(x.pen, x.at.add(0, 0.05, 0), w, SpellMarks.side(w), r * x.go(3, 4), 0.14, NIGHT, x.out, IVORY, x.out); }
        hexagon(x.pen, x.at.add(0, 0.06 + (up ? 1.8 * g : 0), 0), r * (up ? 1 - 0.4 * g : 0.4 + 0.6 * g), 0.12, x.age * 0.04, up ? VIOLET : IVORY, x.out);
    }

    /** Horizonte Suspenso: um aro inclinado do tamanho da luta; cada ação guardada vira uma estrela parada nele. */
    private static void horizon(Fx x) {
        if (x.phase >= 20) { // devolvida
            Vec3 c = x.at.add(0, 1, 0);
            for (int i = 0; i < 3; i++) { float a = Math.max(0, x.age - 1.5f * i); WeaponShapes.halo(x.pen, c, x.s, UP, 0.3 + 0.22 * a, 0.10 - 0.02 * i, i == 1 ? NIGHT : i == 0 ? IVORY : VIOLET, fade(a, 18), 26); }
            for (int i = 0; i < 8; i++) { double t = i * Math.PI / 4 + 0.2; Vec3 w = x.s.scale(Math.cos(t)).add(0, Math.sin(t), 0); lens(x.pen, c, w, x.d, 2.4 * x.go(4), 0.10, NIGHT, x.out, i % 2 == 0 ? IVORY : VIOLET, x.out); }
            hexagon(x.pen, x.at.add(0, 0.05, 0), 0.5 + 0.2 * x.age, 0.14, 0, IVORY, x.out);
            return;
        }
        if (x.phase >= 10) { // guardada no lugar em que aconteceu
            Vec3 c = x.at.add(0, 1.1, 0);
            dial(x, c, x.s, UP, 0.5, x.hold);
            for (int i = 0; i < x.phase - 10; i++) WeaponShapes.diamond(x.pen, c.add(0, 0.85, 0).add(x.s.scale(0.22 * (i - (x.phase - 11) / 2.0))), 0.12, x.age * 0.1, x.hold); // a ordem
            for (int h = -1; h <= 1; h += 2) lens(x.pen, c.subtract(x.s.scale(0.8)).add(0, -0.5 * h, 0), x.s.add(0, 0.62 * h, 0).normalize(), UP, 1.7, 0.10, NIGHT, x.hold * 0.8f, h > 0 ? IVORY : VIOLET, x.hold);
            return;
        }
        float g = SpellMarks.in(x.age, 14);
        double r = 5.5 * g;
        Vec3 u = way(0.6), v = way(0.6 + Math.PI / 2).add(0, 0.12, 0).normalize(), c = x.me.add(0, 0.25, 0);
        WeaponShapes.halo(x.pen, c, u, v, r, 0.10, IVORY, x.hold, 56);
        WeaponShapes.halo(x.pen, c, u, v, r * 0.965, 0.22, NIGHT, x.hold * 0.55f, 56);
        WeaponShapes.halo(x.pen, c.add(0, 0.03, 0), u, v, r * 0.9, 0.03, VIOLET, x.hold, 48);
        for (int i = 0; i < 16; i++) { double t = i * Math.PI / 8 + x.age * 0.008; Vec3 p = c.add(u.scale(Math.cos(t) * r)).add(v.scale(Math.sin(t) * r)); x.pen.tube(p, p.add(0, 0.25 + 0.2 * x.r(i), 0), 0.03, 0.004, i % 4 == 0 ? IVORY : VIOLET, x.hold, 0); }
        for (int i = 0; i < 3; i++) { double t = 1.2 + i * Math.PI * 2 / 3; Vec3 p = c.add(u.scale(Math.cos(t) * r)).add(v.scale(Math.sin(t) * r)).add(0, 0.6, 0); boolean on = i < x.phase; WeaponShapes.diamond(x.pen, p, on ? 0.34 : 0.14, x.age * 0.08, x.hold * (on ? 1 : 0.6f)); if (on) WeaponShapes.halo(x.pen, p, u, UP, 0.5, 0.03, IVORY, x.hold, 18); }
    }

    // ------------------------------------------------------------------ Orun
    /** Uma matéria na palma: pequena, inteira e em movimento. */
    private static void charge(Fx x, int m, Vec3 c, double r, float o) {
        switch (m) {
            case 0 -> { for (int i = 0; i < 3; i++) flame(x.pen, c.add(way(i * 2.1 + x.age * 0.1).scale(r * 0.35)).add(0, -r, 0), r * 2.4, (x.age + i * 3) % 9, x.id + i, o); }
            case 1 -> { WeaponShapes.halo(x.pen, c, way(x.age * 0.08), UP, r, r * 0.35, SEA, o * 0.8f, 14); for (int i = 0; i < 4; i++) bead(x.pen, c.add(way(x.age * 0.16 + i * 1.57).scale(r * 0.8)).add(0, 0.08 * Math.sin(x.age * 0.2 + i), 0), r * 0.35, i % 2 == 0 ? SEA : DEEP, o); }
            case 2 -> { for (int i = 0; i < 4; i++) shard(x.pen, c.add(way(x.age * 0.05 + i * 1.57).scale(r * 0.55)).add(0, 0.12 * (i % 2) * r * 4, 0), r * 0.75, i + x.age * 0.03, SOIL, CLAY, o); }
            default -> { for (int i = 0; i < 2; i++) { Vec3 w = way(x.age * 0.25 + i * Math.PI); gust(x.pen, c.subtract(w.scale(r)).add(0, -r, 0), c.add(w.scale(r)).add(0, r, 0), r * 0.7, x.age, x.id + i, o); } }
        }
    }

    private static void orun(Fx x, int k) {
        Telegraph.Pen pen = x.pen;
        switch (k) {
            case 15 -> {
                if (x.phase < 4) { // colhida: a matéria corre da fonte até a mão
                    Vec3 hand = x.me.add(x.side.scale(-0.45)).add(x.mine.scale(0.4)).add(0, 1.1, 0), w = hand.subtract(x.at);
                    float g = x.go(14);
                    for (int i = 0; i < 6; i++) { double q = Mth.clamp(g * 1.35 - i * 0.07, 0, 1); Vec3 p = x.at.add(w.scale(q)).add(0, 0.7 * Math.sin(Math.PI * q), 0).add(x.s.scale(0.18 * Math.sin(q * 8 + i))); charge(x, x.phase, p, 0.12 - 0.012 * i, x.out > 0 ? Mth.clamp((x.life - x.age) / 8, 0, 1) : 0); }
                    SpellMarks.ring(pen, x.at.add(0, 0.05, 0), 0.8 * (1 - g) + 0.1, 0.06, 1, x.phase == 0 ? HOT : x.phase == 1 ? FOAM : x.phase == 2 ? CLAY : GUST, x.out);
                    return;
                }
                int code = x.phase - 40, a = code / 5 - 1, b = code % 5 - 1; // as cargas giram em volta de quem as leva
                if (x.close) return;
                for (int i = 0; i < 2; i++) { int m = i == 0 ? a : b; if (m >= 0) charge(x, m, x.me.add(way(x.age * 0.045 + i * Math.PI).scale(0.85)).add(0, 1.0 + 0.1 * Math.sin(x.age * 0.1 + i), 0), i == 0 ? 0.16 : 0.11, x.hold); }
            }
            case 16 -> { for (int i = 0; i < 7; i++) flame(pen, x.at.lerp(x.to, i / 6.0).add(x.s.scale((x.r(i) - 0.5) * 0.9)), 0.8 + 0.5 * x.r(i + 9), Math.max(0, x.age - i * 0.8f), x.id + i, x.out); for (int i = 0; i < 6; i++) { double q = x.r(i); Vec3 p = x.at.lerp(x.to, q).add(x.s.scale((x.r(i + 4) - 0.5) * 1.2)); lens(pen, p, way(i), SpellMarks.side(way(i)), 0.5, 0.06, HOT, x.out, EMBER, x.out); } } // brasas no rastro
            case 17 -> { for (int i = 0; i < 3; i++) { float a = Math.max(0, x.age - i * 2); double q = SpellMarks.in(a, 10); wave(pen, x.at.lerp(x.to, 0.2 + 0.8 * q), x.d, 1.25 - 0.25 * i, x.a * (1 - 0.12 * i), q, fade(a, x.life)); } SpellMarks.disc(pen, x.to.add(0, 0.03, 0), 1.2 * x.go(12), DEEP, x.hold * 0.35f); }
            case 18 -> {
                if (x.phase == 1) { for (int i = 0; i < 9; i++) WeaponShapes.chip(pen, x.at.add(0, 0.8, 0), 0.14, x.id + i, x.age, i % 2 == 0 ? CLAY : SOIL, x.out); for (int i = -1; i <= 1; i++) slab(pen, x.at.add(x.s.scale(0.9 * i)), x.d.scale(-1), 1.2 * (1 - x.go(14)), 0.42, Math.min(1, x.out * 1.5f)); return; }
                double h = x.go(4);
                for (int i = -2; i <= 2; i++) slab(pen, x.at.add(x.s.scale(0.6 * i)).subtract(x.d.scale(0.12 * i * i)), x.d, (x.close ? 0.75 : 1.35 - 0.16 * Math.abs(i)) * h, 0.36, x.hold);
                pen.strip(x.at.subtract(x.s.scale(1.6)), x.at.add(x.s.scale(1.6)), x.d, 0.5, MIRE, x.hold * 0.5f, 0.02);
            }
            case 19 -> { for (int i = 0; i < 3; i++) gust(pen, x.at.add(x.s.scale(0.35 * (i - 1))).add(0, 0.5 + 0.3 * i, 0), x.to.add(x.s.scale(0.35 * (i - 1))).add(0, 0.6 + 0.3 * i, 0), 0.32, x.age, x.id + i, x.out); for (int i = 0; i < 3; i++) SpellMarks.ring(pen, x.at.add(0, 0.05 + 0.25 * i, 0), 0.4 + 0.16 * x.age, 0.05, 1, GUST, x.out); }
            case 20 -> { // jato: a pressão acumula num bocal e sai de uma vez
                Vec3 a = x.at.add(0, 1.05, 0).add(x.d.scale(0.6));
                if (x.age < 6) { for (int i = 0; i < 3; i++) WeaponShapes.halo(pen, a, x.s, UP, 0.75 * (1 - x.age / 7) + 0.1 * i, 0.06, i == 1 ? HOT : 0xFFFFFF, 0.9f, 20); return; }
                float t = x.age - 6, o = fade(t, x.life - 6);
                for (int i = 0; i < 9; i++) { double q = Math.min(1, t / 4) * (i + 0.5) / 9; puff(pen, a.add(x.d.scale(5.5 * q)).add(0, -0.45, 0), 0.22 + 0.75 * q, t + i, x.id + i, o); }
                for (int i = 0; i < 4; i++) WeaponShapes.halo(pen, a.add(x.d.scale(1.3 * i * Math.min(1, t / 3))), x.s, UP, 0.16 + 0.17 * i, 0.05, i % 2 == 0 ? 0xFFFFFF : HOT, o, 20); // anéis de choque
                pen.tube(a, a.add(x.d.scale(5.5 * Math.min(1, t / 3))), 0.10, 0.02, 0xFFFFFF, o, 0);
            }
            case 21 -> rail(x);
            case 22 -> { SpellMarks.disc(pen, x.at.add(0, 0.025, 0), x.a * x.go(8), MIRE, x.hold * 0.75f); SpellMarks.ring(pen, x.at.add(0, 0.035, 0), x.a * x.go(8), 0.12, 1, SHEEN, x.hold); for (int i = 0; i < 10; i++) blob(pen, x.at.add(way(i * 2.4).scale(x.a * 0.9 * Math.sqrt((i + 0.5) / 10))).add(0, 0.03, 0), 0.28 + 0.16 * x.r(i), x.age, x.id + i, x.hold); for (int i = 0; i < 5; i++) { double t = i * 1.26 + 0.3; Vec3 p = x.at.add(way(t).scale(x.a * 0.75)); pen.tube(p, p.add(way(t + 2.6).scale(0.35)).add(0, 0.35 + 0.1 * Math.sin(x.age * 0.15 + i), 0), 0.09, 0.02, MIRE, x.hold, 0); } } // dedos de lama
            case 23 -> {
                if (x.phase == 3) { for (int i = 0; i < 12; i++) WeaponShapes.chip(pen, x.at.add(x.s.scale((x.r(i) - 0.5) * 2)).add(0, 0.9 * x.r(i + 3), 0), 0.15, x.id + i, x.age, i % 3 == 0 ? 0x77706A : 0x3A3432, x.out); return; }
                float hot = x.phase == 0 ? Mth.clamp(1.25f - x.age / 40, 0, 1) : 0;
                double h = x.phase == 0 ? x.go(5) : 1, tall = x.close ? 0.42 : 0.62;
                for (int i = -2; i <= 2; i++) for (int row = 0; row < 2; row++) { if (x.phase == 2 && (i + row & 1) == 0) continue; Vec3 w = turn(x.d, x.s, 0.28 * i); slag(pen, x.at.add(x.s.scale(0.62 * i)).add(x.d.scale(-0.1 * i * i)).add(0, (tall * 0.95 + row * tall * 1.7) * h, 0), UP.scale(tall * 0.8).add(w.scale(0.08)), SpellMarks.side(w).scale(0.34), hot, x.hold); }
                if (hot > 0.15) for (int i = 0; i < 6; i++) flame(pen, x.at.add(x.s.scale(0.5 * (i - 2.5))), 0.45 * hot + 0.1, (x.age + i * 2) % 10, x.id + i, x.hold * hot);
                else for (int i = 0; i < 3; i++) puff(pen, x.at.add(x.s.scale(i - 1)).add(0, 0.9, 0), 0.3, x.age + i * 7, x.id + i, x.hold * 0.5f);
            }
            case 24 -> { float g = x.go(10); for (int i = 0; i < 5; i++) { double q = (i / 5.0 + x.age * 0.03) % 1; WeaponShapes.halo(pen, x.at.add(0, 3.6 * q * g, 0), way(0), way(1.57), 0.7 + x.a * 0.45 * q, 0.10 * (1 - q) + 0.02, i % 2 == 0 ? HOT : EMBER, x.hold * (float) Math.sin(Math.PI * Mth.clamp(q + 0.1, 0, 1)), 24); } for (int i = 0; i < 6; i++) { Vec3 a = x.at.add(way(i * 1.05).scale(1.1)); gust(pen, a, x.at.add(way(i * 1.05 + 1.2).scale(1.5)).add(0, 3.4 * g, 0), 0.16, x.age, x.id + i, x.hold * 0.8f); } SpellMarks.disc(pen, x.at.add(0, 0.03, 0), 1.3, COAL, x.hold * 0.4f); }
            case 25 -> { // lixa: três voltas de areia em alturas diferentes
                if (x.phase == 1) { for (int i = 0; i < 14; i++) { double t = i * 0.45; Vec3 p = x.at.add(way(t + x.age * 0.3).scale(0.7)).add(0, 0.25 + 0.11 * i, 0); pen.tube(p, p.add(way(t + x.age * 0.3 + 1.57).scale(0.5)), 0.05, 0.004, i % 2 == 0 ? GRIT : DUST, x.out, 0); } return; }
                for (int j = 0; j < 3; j++) { float a = Math.max(0, x.age - j * 5); if (a <= 0 && j > 0) continue; for (int i = 0; i < 12; i++) { double t = -1.3 + 2.6 * (i + x.r(i)) / 12, q = 1.2 + 2 * x.r(i + 12); if (SpellMarks.in(a, 5) * 12 < i) break; Vec3 w = turn(x.d, x.s, j % 2 == 0 ? t : -t), p = x.at.add(w.scale(q)).add(0, 0.5 + 0.35 * j + 0.15 * x.r(i + 30), 0); pen.tube(p, p.add(SpellMarks.side(w).scale(j % 2 == 0 ? 0.8 : -0.8)), 0.045, 0.003, i % 3 == 0 ? FOAM : i % 3 == 1 ? GRIT : DUST, fade(a, 12), 0); } }
            }
            default -> cycle(x);
        }
    }

    /** Trilha de gelo: piso liso com estrias, cristais nas margens; partida, tudo salta. */
    private static void rail(Fx x) {
        int n = (int) Math.max(3, x.far / 0.9);
        if (x.phase == 1) {
            for (int i = 0; i < n; i++) { Vec3 p = x.at.lerp(x.to, (i + 0.5) / n); float a = Math.max(0, x.age - i * 0.5f); for (int h = -1; h <= 1; h += 2) spike(x.pen, p.add(x.s.scale(h * (0.5 + 0.06 * a))).add(0, 0.12 * a - 0.008 * a * a, 0), x.s.scale(h).add(0, 1.2 - 0.05 * a, 0), 0.6, 0.09, x.out); WeaponShapes.chip(x.pen, p.add(0, 0.2, 0), 0.10, x.id + i, a, i % 2 == 0 ? RIME : ICE, x.out); }
            return;
        }
        float g = x.go(10);
        x.pen.strip(x.at, x.at.add(x.d.scale(x.far * g)), x.s, x.a, ICE, x.hold * 0.55f, 0.03);
        for (int h = -1; h <= 1; h++) x.pen.strip(x.at.add(x.s.scale(0.5 * h)), x.at.add(x.s.scale(0.5 * h)).add(x.d.scale(x.far * g)), x.s, 0.018, RIME, x.hold * 0.9f, 0.04);
        for (int i = 0; i < n; i++) { double q = (i + 0.5) / n; if (q > g) break; for (int h = -1; h <= 1; h += 2) spike(x.pen, x.at.add(x.d.scale(x.far * q)).add(x.s.scale(h * x.a)), UP.add(x.s.scale(0.5 * h)).add(x.d.scale(0.4 * (x.r(i) - 0.5))), (0.35 + 0.35 * x.r(i + h + 3)) * Math.min(1, (g - q) * 6), 0.08, x.hold); }
        double q = (x.age * 0.03) % 1;
        WeaponShapes.diamond(x.pen, x.at.add(x.d.scale(x.far * q)).add(0, 0.1, 0), 0.09, x.age * 0.2, x.hold * 0.8f); // reflexo que corre no sentido da trilha
    }

    /** Ciclo das Águas: poça, vapor, chuva, gelo e o estilhaço, sempre no mesmo círculo. */
    private static void cycle(Fx x) {
        double r = x.a;
        float g = x.go(10);
        Vec3 c = x.at.add(0, 0.03, 0);
        switch (x.phase) {
            case 0 -> { SpellMarks.disc(x.pen, c, r * g, DEEP, x.hold * 0.55f); for (int i = 0; i < 3; i++) { double q = (x.age * 0.02 + i / 3.0) % 1; SpellMarks.ring(x.pen, c.add(0, 0.02, 0), r * q, 0.06, 1, FOAM, x.hold * (float) (1 - q)); } for (int i = 0; i < 9; i++) { Vec3 w = way(i * 0.7 + x.age * 0.02); wave(x.pen, c.add(w.scale(r * 0.92)), w.scale(-1), 0.55, 0.65, 0.35 + 0.25 * Math.sin(x.age * 0.12 + i), x.hold); } }
            case 1 -> { SpellMarks.ring(x.pen, c, r, 0.07, 1, 0xFFFFFF, x.hold); for (int i = 0; i < 16; i++) { double q = (x.age * 0.018 + x.r(i)) % 1; puff(x.pen, c.add(way(i * 2.4 + q * 2).scale(r * 0.85 * Math.sqrt(x.r(i + 20)))).add(0, 3.2 * q, 0), 0.5 + 0.5 * q, x.age + i, x.id + i, x.hold * (float) Math.sin(Math.PI * q)); } for (int i = 0; i < 5; i++) gust(x.pen, c.add(way(i * 1.26).scale(r * 0.5)), c.add(way(i * 1.26 + 1.6).scale(r * 0.6)).add(0, 3 * g, 0), 0.18, x.age, x.id + i, x.hold * 0.6f); }
            case 2 -> { // a nuvem fecha em cima e chove
                Vec3 top = c.add(0, 3.6, 0);
                for (int i = 0; i < 10; i++) puff(x.pen, top.add(way(i * 2.4).scale(r * 0.7 * Math.sqrt((i + 0.5) / 10))), 0.9, x.age * 0.6f + i, x.id + i, x.hold);
                for (int i = 0; i < 22; i++) { double q = (x.age * 0.07 + x.r(i)) % 1; Vec3 p = c.add(way(i * 2.4).scale(r * 0.9 * Math.sqrt(x.r(i + 30)))); bead(x.pen, p.add(0, 3.5 * (1 - q), 0), 0.05, SEA, x.hold); if (q > 0.88) SpellMarks.ring(x.pen, p.add(0, 0.02, 0), 0.25 * (q - 0.8) * 5, 0.02, 1, FOAM, x.hold); }
                SpellMarks.disc(x.pen, c, r, DEEP, x.hold * 0.4f);
            }
            case 3 -> { SpellMarks.disc(x.pen, c, r * g, ICE, x.hold * 0.6f); for (int i = 0; i < 6; i++) { Vec3 w = way(i * Math.PI / 3); lens(x.pen, c.add(0, 0.02, 0), w, SpellMarks.side(w), r * g, 0.05, RIME, x.hold, RIME, x.hold); } for (int i = 0; i < 16; i++) { double q = r * (0.35 + 0.62 * x.r(i)); Vec3 w = way(i * Math.PI / 8 + 0.2 * x.r(i + 5)); if (q < r * g) spike(x.pen, c.add(w.scale(q)), UP.add(w.scale(0.45)), (0.6 + 0.9 * x.r(i + 9)) * Math.min(1, (g * r - q) * 2), 0.14, x.hold); } }
            default -> { // tudo de uma vez
                for (int i = 0; i < 20; i++) { Vec3 w = way(i * Math.PI / 10 + 0.3 * x.r(i)); double q = r * (0.25 + 0.75 * x.go(7)) * (0.55 + 0.45 * x.r(i + 3)); spike(x.pen, c.add(w.scale(q)).add(0, 0.16 * x.age * x.r(i + 6) - 0.006 * x.age * x.age * x.r(i + 6), 0), w.add(0, 0.9 * x.r(i + 2), 0), 1.1, 0.14, Math.min(1, x.out * 1.5f)); }
                for (int i = 0; i < 3; i++) { float a = Math.max(0, x.age - 2 * i); SpellMarks.ring(x.pen, c.add(0, 0.05 + 0.3 * i, 0), 0.8 + r * 0.95 * SpellMarks.in(a, 8), 0.16, 1, i == 1 ? SEA : RIME, fade(a, 22)); }
                for (int i = 0; i < 8; i++) puff(x.pen, c.add(way(i * 0.785).scale(r * 0.6 * x.go(9))), 0.8, x.age + i, x.id + i, x.out);
            }
        }
    }

    // ------------------------------------------------------------------ Nhar
    /**
     * Braços da Ossatura. Os braços são peça do Blockbench ({@link NharBody}); aqui fica o que o osso faz com o ar: o tendão que estica
     * até o alvo, os três sulcos onde a garra entrou e a lasca que salta. Em primeira pessoa não há corpo, e eles entram pelas bordas.
     */
    private static void arms(Fx x) {
        if (x.phase == 1) {
            Vec3 goal = x.to.add(0, 1, 0), root = x.me.add(x.side.scale(0.62 * x.a)).add(0, 1.5, 0).add(x.mine.scale(0.3));
            float g = x.go(2, 3) * (1 - SpellMarks.in(Math.max(0, x.age - 8), 5));
            if (g > 0.02f) for (int i = -1; i <= 1; i++) fiber(x.pen, root.add(x.side.scale(0.07 * i)), root.lerp(goal, g).add(0, 0.13 * i, 0), 0.05, x.age * 2 + i, Mth.clamp((x.life - x.age) / 4, 0, 1));
            for (int i = 0; i < 3; i++) WeaponShapes.crescent(x.pen, goal.add(0, 0.25 * (i - 1), 0), x.d, x.s, 1.2, 0.9, 0.14, 0, i == 1 ? SINEW : BONE, x.out, 0, x.go(3, 4), 14);
            if (x.age > 4) for (int i = 0; i < 5; i++) WeaponShapes.chip(x.pen, goal, 0.07, x.id + i, x.age - 4, i % 2 == 0 ? BONE : HORN, x.out);
            return;
        }
        float g = SpellMarks.in(x.age, 10);
        if (x.close) for (int h = -1; h <= 1; h += 2) {
            double sway = 0.08 * Math.sin(x.age * 0.13 + h);
            Vec3 root = x.me.add(x.side.scale(0.95 * h)).add(x.mine.scale(0.2)).add(0, 0.7, 0), elbow = root.add(x.side.scale(0.25 * h)).add(x.mine.scale(0.45)).add(0, 0.3 * g + sway, 0);
            arm(x.pen, root, elbow, elbow.add(x.mine.scale(0.55 * g)).add(x.side.scale(-0.2 * h)), 0.07, x.age, x.hold);
        }
        else if (x.age < 12) for (int i = 0; i < 6; i++) { // a pele cede: fios das costas para fora
            Vec3 a = x.me.subtract(x.mine.scale(0.2)).add(0, 1.4 - 0.12 * i, 0);
            fiber(x.pen, a, a.add(x.side.scale((i % 2 == 0 ? 1 : -1) * 0.9 * g)).add(0, 0.5 * g - 0.1 * i, 0).subtract(x.mine.scale(0.3)), 0.07 * (1 - g), x.age * 2, x.out);
        }
        SpellMarks.ring(x.pen, x.me.add(0, 0.04, 0), 0.9, 0.05, Mth.clamp((x.life - x.age) / x.life, 0, 1), BONE, x.hold);
    }

    /** Costelas de Vigília: a peça mostra o lado; no chão, o arco coberto (largo) e o aberto (fio). */
    private static void ribs(Fx x) {
        if (x.phase == 1) { // a caixa (peça) fecha no inimigo: pó e choque só quando as pontas se encontram
            Vec3 c = x.at.add(0, 0.9, 0);
            if (x.age < 4) return;
            WeaponShapes.halo(x.pen, c, x.s, UP, 0.3 + 0.17 * (x.age - 4), 0.10, 0xFFFFFF, x.out, 22);
            for (int h = -1; h <= 1; h += 2) WeaponShapes.crescent(x.pen, c.add(0, 0.3 * h, 0), x.d, x.s.scale(h), 1.1 + 0.05 * x.age, 0.8, 0.10, 0, BONE, x.out, 0, 1, 14);
            for (int i = 0; i < 9; i++) WeaponShapes.chip(x.pen, c, 0.1, x.id + i, x.age - 4, i % 3 == 0 ? HORN : BONE, x.out);
            return;
        }
        double h = x.a >= 0 ? 1 : -1;
        if (x.phase == 2) { // absorveu: a onda corre pelas costelas, de fora para as costas
            Vec3 c = x.me.add(x.side.scale(0.75 * h)).add(0, 1.15, 0);
            WeaponShapes.halo(x.pen, c, x.mine, UP, 0.16 + 0.05 * x.age, 0.06, BONE, x.out, 16);
            for (int i = 0; i < 4; i++) WeaponShapes.chip(x.pen, c, 0.06, x.id + i, x.age, HORN, x.out);
            return;
        }
        float g = SpellMarks.in(x.age, 6), o = x.hold;
        if (x.close) for (int row = 0; row < 5; row++) {
            Vec3 c = x.me.add(x.side.scale(0.55 * h)).add(x.mine.scale(0.35)).add(0, 0.55, 0), was = null;
            double y = 0.114 * row, r = (0.62 + 0.05 * (2 - Math.abs(row - 2))) * g;
            for (int i = 0; i <= 7; i++) { double t = -1.35 + 2.5 * i / 7; Vec3 p = c.add(x.side.scale(h * Math.cos(t) * r)).add(x.mine.scale(Math.sin(t) * r)).add(0, y - 0.06 * i / 7, 0); if (was != null) x.pen.tube(was, p, 0.055 * (1.1 - i / 10.0), 0.05 * (1.05 - i / 9.0), BONE, o, 0); was = p; }
            hook(x.pen, was, x.mine.add(x.side.scale(-0.4 * h)).normalize(), 0.16, HORN, o);
        }
        WeaponShapes.crescent(x.pen, x.me.add(0, 0.05, 0), x.side.scale(h), x.mine, 1.05, 1.3, 0.09, 0.02, BONE, o, 0, g, 18); // coberto
        WeaponShapes.crescent(x.pen, x.me.add(0, 0.05, 0), x.side.scale(-h), x.mine, 1.05, 1.0, 0.025, 0.02, SINEW, o * 0.8f, 0, g, 14); // aberto
    }

    /** O molde do morto: a ossada é peça ({@link NharBody}); aqui, os fios que a puxam do chão e o que o gesto deixa. */
    private static void relic(Fx x) {
        if (x.phase == 20) { // o gesto sai do corpo que caiu
            for (int i = 0; i < 6; i++) { double q = Mth.clamp(x.age / 16 - 0.06 * i, 0, 1); Vec3 p = x.at.add(0, 0.6, 0).lerp(x.me.add(0, 1, 0), q).add(0, 0.6 * Math.sin(Math.PI * q), 0); hook(x.pen, p, x.d.add(0, 0.3, 0).normalize(), 0.3, BONE, Mth.clamp((x.life - x.age) / 10, 0, 1)); }
            fiber(x.pen, x.at.add(0, 0.6, 0), x.at.add(0, 0.6, 0).lerp(x.me.add(0, 1, 0), x.go(16)), 0.12, x.age, x.out);
            return;
        }
        float o = Mth.clamp((x.life - x.age) / 12, 0, 1);
        double run = SpellMarks.in(Math.max(0, x.age - 4), 9);
        Vec3 grave = x.at.add(x.d.scale(x.phase == 1 ? 0.9 : x.phase == 2 ? 0.6 : 0.4)).add(0, 0.03, 0);
        if (x.age < 9) for (int i = 0; i < 6; i++) { Vec3 w = way(i * 1.05); fiber(x.pen, grave.add(w.scale(1.1)), grave.add(w.scale(0.25)).add(0, 1.3 * x.go(5), 0), 0.08, x.age * 2, x.out); } // fios puxam a ossada para cima
        for (int i = 0; i < 7; i++) { Vec3 w = way(i * 0.9 + x.r(i)); double q = 0.25 + 0.55 * x.go(6); x.pen.tube(grave.add(w.scale(q * 0.5)), grave.add(w.scale(q * (0.9 + 0.5 * x.r(i + 9)))), 0.035, 0.004, HORN, o * 0.8f, 0); } // o chão rachado de onde ela saiu
        switch (x.phase) {
            case 1 -> { // Javali: torrões atrás do galope e o choque na ponta da carga
                Vec3 p = x.at.add(x.d.scale(0.9 + 7.5 * run));
                for (int h = -1; h <= 1; h += 2) x.pen.strip(grave.add(x.s.scale(0.35 * h)), p.add(x.s.scale(0.35 * h)).add(0, 0.03, 0), x.s, 0.09, HORN, o * 0.7f, 0.012);
                if (run < 1) for (int i = 0; i < 6; i++) x.pen.tube(p.subtract(x.d.scale(1.3 + 0.5 * i)).add(x.s.scale(x.r(i) - 0.5)).add(0, 0.1 + 0.7 * x.r(i + 6), 0), p.subtract(x.d.scale(2.0 + 0.5 * i)).add(x.s.scale(x.r(i) - 0.5)).add(0, 0.1 + 0.6 * x.r(i + 6), 0), 0.05, 0.003, i % 2 == 0 ? BONE : SINEW, x.out, 0);
                else for (int i = 0; i < 2; i++) WeaponShapes.crescent(x.pen, p.add(x.d.scale(0.6)).add(0, 0.7 + 0.4 * i, 0), x.d, x.s, 0.9 + 0.12 * (x.age - 13), 1.0, 0.12, 0, i == 0 ? BONE : HORN, SpellMarks.out(x.age - 13, 9), 0, 1, 14);
            }
            case 2 -> { // Rastejante: cai aberto e prende o chão em volta
                if (x.age > 9) for (int i = 0; i < 8; i++) { Vec3 w = way(i * 0.785); hook(x.pen, x.at.add(x.d.scale(3.5)).add(w.scale(0.6 + 0.14 * (x.age - 9))).add(0, 0.05, 0), w.add(0, 0.5, 0).normalize(), 0.6, BONE, x.out); }
                if (x.age > 9) SpellMarks.ring(x.pen, x.at.add(x.d.scale(3.5)).add(0, 0.05, 0), 0.6 + 2.0 * SpellMarks.in(x.age - 9, 5), 0.12, 1, SINEW, SpellMarks.out(x.age - 9, 12));
            }
            case 3 -> { for (int j = 0; j < 2; j++) if (x.age > 5 + 6 * j) WeaponShapes.crescent(x.pen, x.at.add(0, 0.9 + 0.2 * j, 0), x.d, j == 0 ? x.s : x.s.scale(-1), 4, 1.3, 0.35, 0, j == 0 ? BONE : SINEW, fade(x.age - 5 - 6 * j, 12), 0, SpellMarks.in(x.age - 5 - 6 * j, 4), 20); } // Garça: dois ceifes
            default -> { if (x.age > 8) for (int i = 0; i < 3; i++) WeaponShapes.crescent(x.pen, x.at.add(x.d.scale(1.6)).add(0, 0.8 + 0.22 * i, 0), x.d, x.s, 1.3, 1.0, 0.10, 0, i == 1 ? SINEW : BONE, SpellMarks.out(x.age - 8, 9), 0, SpellMarks.in(x.age - 8, 3), 14); }
        }
        if (x.age > x.life - 12) for (int i = 0; i < 6; i++) WeaponShapes.chip(x.pen, x.at.add(x.d.scale(1 + x.r(i) * 2)).add(0, 0.8, 0), 0.09, x.id + i, x.age - x.life + 12, i % 2 == 0 ? BONE : HORN, o);
    }

    /** Cortejo das Mudas: a ossatura e as cascas são peças; aqui, o chão que elas marcam e o fio que as liga ao dono. */
    private static void cortege(Fx x) {
        if (x.phase >= 30) { if (x.age > 11) for (int i = 0; i < 8; i++) WeaponShapes.chip(x.pen, x.at.add(0, 0.3, 0), 0.09, x.id + i, x.age - 11, i % 2 == 0 ? BONE : HORN, x.out); return; } // só racha quando bate no chão
        if (x.phase >= 20) { // três sulcos no lugar em que a casca acerta
            Vec3 w = facing(x.to.subtract(x.at));
            if (x.age > 5) for (int i = 0; i < 3; i++) WeaponShapes.crescent(x.pen, x.to.add(0, 0.8 + 0.25 * i, 0).subtract(w.scale(0.7)), w, SpellMarks.side(w), 1.1, 0.9, 0.10, 0, i == 1 ? SINEW : BONE, SpellMarks.out(x.age - 5, 9), 0, SpellMarks.in(x.age - 5, 3), 14);
            return;
        }
        if (x.phase >= 10) {
            SpellMarks.ring(x.pen, x.at.add(0, 0.04, 0), 0.8, 0.07, Mth.clamp((x.life - x.age) / x.life, 0, 1), BONE, x.hold);
            for (int i = 0; i < 5; i++) { Vec3 w = way(i * 1.257 + 0.4); x.pen.tube(x.at.add(w.scale(0.25)).add(0, 0.03, 0), x.at.add(w.scale(0.75 * x.go(6))).add(0, 0.03, 0), 0.03, 0.004, HORN, x.hold * 0.8f, 0); }
            fiber(x.pen, x.at.add(0, 1, 0), x.me.add(0, 1, 0), 0.10, x.age, x.hold * 0.35f);
            return;
        }
        float g = SpellMarks.in(x.age, 12);
        SpellMarks.ring(x.pen, x.me.add(0, 0.05, 0), 1.2, 0.09, 1, HORN, x.hold);
        if (x.close) { for (int h = -1; h <= 1; h += 2) hook(x.pen, x.me.add(x.side.scale(0.95 * h)).add(x.mine.scale(0.4)).add(0, 0.65, 0), x.mine.add(x.side.scale(-0.3 * h)).add(0, 0.2, 0).normalize(), 0.8 * g, BONE, x.hold); return; }
        if (x.age < 26) for (int i = 0; i < 10; i++) { // a entrada: o chão racha em leque e os fios sobem para vestir a ossatura
            Vec3 w = way(i * 0.628);
            x.pen.tube(x.me.add(0, 0.04, 0).add(w.scale(0.4)), x.me.add(0, 0.04, 0).add(w.scale(0.5 + 2.2 * SpellMarks.in(Math.max(0, x.age - 10), 5))), 0.06, 0.004, HORN, x.age > 10 ? SpellMarks.out(x.age - 10, 16) : 0, 0);
            if (x.age < 12) fiber(x.pen, x.me.add(w.scale(2.0 * (1 - g) + 0.3)).add(0, 0.05, 0), x.me.add(w.scale(0.25)).add(0, 2.2 * g, 0), 0.10, x.age * 2 + i, x.hold);
        }
    }

    // ------------------------------------------------------------------ Avesso
    /**
     * O cartão da regra em vigor, com três símbolos de cima para baixo: a condição (um desenho por regra), o preço (um peso, riscado
     * quando a Cláusula ou o Tudo livre o perdoam) e a janela (a barra que encurta). O anel no chão repete a janela.
     */
    private static void rule(Fx x, float o, boolean waived) {
        float left = Mth.clamp((x.life - x.age) / x.life, 0, 1), born = x.go(5);
        double z = x.close ? 0.62 : 1;
        Vec3 w = x.close ? x.mine.scale(1.05).add(x.side.scale(-0.85)).add(0, 0.55, 0) : x.side.scale(-0.75).add(0, 1.35 + 0.04 * Math.sin(x.age * 0.1), 0), c = x.me.add(w);
        Vec3 u = UP, s = SpellMarks.side(x.mine), n = x.mine.scale(-0.045);
        paper(x.pen, c, u.scale(0.30 * z * born).add(x.mine.scale(0.03)), s.scale(0.18 * z), x.id, o);
        for (int h = -1; h <= 1; h += 2) { // legível pela frente e pelas costas
            Vec3 at = c.add(n.scale(h));
            glyph(x, x.k, at.add(u.scale(0.15 * z)), u, s, 0.085 * z, INK, o * born);
            Vec3 p = at.add(u.scale(-0.05 * z));
            for (int i = 0; i < 6; i++) { double t0 = i * Math.PI / 3, t1 = t0 + Math.PI / 3; x.pen.tube(ringed(p, u, s, 0.045 * z, t0), ringed(p, u, s, 0.045 * z, t1), 0.010 * z, 0.010 * z, INK, o, 0); }
            x.pen.tube(p.add(u.scale(0.045 * z)), p.add(u.scale(0.075 * z)), 0.010 * z, 0.006 * z, INK, o, 0);
            if (waived) x.pen.tube(p.add(u.scale(0.07 * z)).add(s.scale(-0.09 * z)), p.add(u.scale(-0.05 * z)).add(s.scale(0.09 * z)), 0.014 * z, 0.014 * z, PATINA, o * x.go(4, 4), 0.01);
            Vec3 q = at.add(u.scale(-0.2 * z));
            x.pen.tube(q.add(s.scale(-0.12 * z)), q.add(s.scale(-0.12 * z + 0.24 * z * left)), 0.016 * z, 0.016 * z, INK, o, 0);
            x.pen.tube(q.add(s.scale(-0.12 * z)), q.add(s.scale(0.12 * z)), 0.005 * z, 0.005 * z, PATINA, o, 0);
        }
        SpellMarks.ring(x.pen, x.me.add(0, 0.04, 0), 0.75, 0.06, left, INK, o); // quanto da regra resta
        SpellMarks.ring(x.pen, x.me.add(0, 0.045, 0), 0.67, 0.02, 1, PATINA, o);
    }
    private static Vec3 ringed(Vec3 c, Vec3 u, Vec3 s, double r, double t) { return c.add(s.scale(Math.cos(t) * r)).add(u.scale(Math.sin(t) * r)); }

    /** O símbolo da condição: 15 linha rompida, 16 três sílabas, 17 folha que fecha, 18 moldura vazia, 19 olho, 20 círculo com saída. */
    private static void glyph(Fx x, int k, Vec3 c, Vec3 u, Vec3 s, double r, int rgb, float o) {
        double w = r * 0.14;
        switch (k) {
            case 15 -> { x.pen.tube(c.add(s.scale(-r)), c.add(s.scale(-r * 0.2)).add(u.scale(r * 0.5)), w, w, rgb, o, 0); x.pen.tube(c.add(s.scale(r * 0.2)).add(u.scale(-r * 0.5)), c.add(s.scale(r)), w, w, rgb, o, 0); x.pen.tube(c.add(u.scale(r)), c.add(u.scale(-r)), w * 0.6, w * 0.6, rgb, o, 0); }
            case 16 -> { for (int i = -1; i <= 1; i++) x.pen.tube(c.add(s.scale(r * 0.7 * i)).add(u.scale(r * 0.7)), c.add(s.scale(r * 0.7 * i)).add(u.scale(-r * (i == 0 ? 0.9 : 0.4))), w * 1.4, w * 0.5, rgb, o, 0); }
            case 17 -> { x.pen.tube(c.add(s.scale(-r)).add(u.scale(r * 0.7)), c.add(u.scale(-r * 0.8)), w, w, rgb, o, 0); x.pen.tube(c.add(s.scale(r)).add(u.scale(r * 0.7)), c.add(u.scale(-r * 0.8)), w, w, rgb, o, 0); x.pen.tube(c.add(s.scale(-r)).add(u.scale(r * 0.7)), c.add(s.scale(r)).add(u.scale(r * 0.7)), w, w, rgb, o, 0); }
            case 18 -> { for (int i = 0; i < 4; i++) x.pen.tube(ringed(c, u, s, r, i * Math.PI / 2 + Math.PI / 4), ringed(c, u, s, r, i * Math.PI / 2 + 3 * Math.PI / 4), w, w, rgb, o, 0); }
            case 19 -> { for (int h = -1; h <= 1; h += 2) { x.pen.tube(c.add(s.scale(-r)), c.add(u.scale(r * 0.55 * h)), w * 0.5, w, rgb, o, 0); x.pen.tube(c.add(u.scale(r * 0.55 * h)), c.add(s.scale(r)), w, w * 0.5, rgb, o, 0); } x.pen.tube(c.add(u.scale(r * 0.2)), c.add(u.scale(-r * 0.2)), w * 1.6, w * 1.6, rgb, o, 0); }
            default -> { for (int i = 0; i < 5; i++) x.pen.tube(ringed(c, u, s, r * 0.85, i * Math.PI / 3 + 0.5), ringed(c, u, s, r * 0.85, (i + 1) * Math.PI / 3 + 0.5), w, w, rgb, o, 0); x.pen.tube(c, c.add(s.scale(r * 1.15)).add(u.scale(-0.1 * r)), w, w * 0.3, rgb, o, 0); }
        }
    }

    /** A regra perde um pedaço: a tira rasgada cai. */
    private static boolean torn(Fx x) {
        if (x.phase == 41) { // expirou sem cumprir: a tinta escorre do cartão, e o papel limpo apaga. Nada estoura
            Vec3 c = x.me.add(x.side.scale(-0.75)).add(0, 1.35, 0), s = SpellMarks.side(x.mine);
            paper(x.pen, c, UP.scale(0.30 * (1 - 0.5 * x.go(20))), s.scale(0.18), x.id, x.out * 0.8f);
            glyph(x, x.k, c.add(0, 0.12 - 0.02 * x.age, 0), UP.scale(1 + 0.06 * x.age), s, 0.09, INK, x.out);
            for (int i = 0; i < 5; i++) { Vec3 a = c.add(s.scale(0.07 * (i - 2))).add(0, -0.05, 0); x.pen.tube(a, a.add(0, -(0.1 + 0.055 * x.age) * (0.5 + 0.7 * x.r(i)), 0), 0.018, 0.005, INK, x.out, 0); }
            SpellMarks.disc(x.pen, x.me.add(x.side.scale(-0.75)).add(0, 0.03, 0), 0.05 + 0.018 * x.age, INK, x.out * 0.6f);
            return true;
        }
        if (x.phase != 40) return false;
        for (int i = 0; i < 4; i++) paper(x.pen, x.me.add(x.side.scale(-0.75 - 0.05 * x.age * x.r(i))).add(0, 1.4 + 0.02 * x.age - 0.006 * x.age * x.age + 0.1 * i, 0), way(x.age * 0.3 + i).scale(0.05).add(0, 0.08, 0), way(x.age * 0.3 + i + 1.57).scale(0.07), x.id + i, x.out);
        return true;
    }

    private static void error(Fx x) {
        if (torn(x)) return;
        if (x.phase == 0) { rule(x, x.hold, x.a > 0); for (int i = 0; i < 1; i++) { Vec3 c = x.me.add(x.mine.scale(1.1)).add(0, 0.06, 0), w = x.mine.add(x.side.scale(i == 0 ? 1 : -1)).normalize(); stroke(x.pen, c.subtract(w.scale(0.3)), c.add(w.scale(0.3)), 0.05, x.hold); } return; } // uma linha só, à espera do erro
        Vec3 up = new Vec3(0, 0.05, 0);
        if (x.phase == 1) { // a assinatura atravessada no caminho
            float g = x.go(6);
            Vec3 was = x.at.add(up);
            for (int i = 1; i <= 18; i++) { double k = i / 18.0; if (k > g) break; Vec3 p = x.at.lerp(x.to, k).add(up).add(x.s.scale(0.22 * Math.sin(k * 17) * Math.sin(Math.PI * k))); x.pen.strip(was, p, x.s, 0.05 + 0.05 * Math.sin(k * 11), INK, x.hold, 0.01); x.pen.tube(was.add(0, 0.05, 0), p.add(0, 0.05, 0), 0.022, 0.022, PATINA, x.hold, 0); was = p; }
            for (int i = 0; i <= 4; i++) { Vec3 p = x.at.lerp(x.to, i / 4.0); x.pen.tube(p, p.add(0, 0.55 + 0.08 * Math.sin(x.age * 0.2 + i), 0), 0.03, 0.004, i % 2 == 0 ? INK : PATINA, x.hold * g, 0); }
            for (int i = 0; i < 4; i++) { double k = (x.age * 0.02 + i / 4.0) % 1; Vec3 p = x.at.lerp(x.to, k).add(0, 0.25 + 0.35 * Math.sin(Math.PI * k), 0); paper(x.pen, p, UP.scale(0.09), way(x.age * 0.1 + i).scale(0.07), x.id + i, x.hold); }
            return;
        }
        for (int i = 0; i < 7; i++) { Vec3 p = x.at.lerp(x.to, (i + 0.5) / 7); stroke(x.pen, p, p.add(x.s.scale((i % 2 == 0 ? 0.5 : -0.5) * x.go(4))).add(0, 1.7 * x.go(4) * (0.6 + 0.4 * x.r(i)), 0), 0.10, x.out); } // a tinta se levanta e cobra
        for (int i = 0; i < 6; i++) paper(x.pen, x.at.lerp(x.to, x.r(i)).add(0, 0.6 + 0.10 * x.age, 0), way(i + x.age * 0.2).scale(0.1).add(0, 0.12, 0), way(i + 1.57 + x.age * 0.2).scale(0.13), x.id + i, x.out);
    }

    private static void name(Fx x) {
        if (torn(x)) return;
        if (x.phase == 0) { rule(x, x.hold, x.a > 0); return; }
        Vec3 e = x.body(x.a, x.at);
        double top = x.tall(x.a, 1.8) + 0.5;
        if (x.phase < 10) { // a palavra vai sendo escrita sobre ele: três sílabas, uma por repetição
            Vec3 c = e.add(0, top, 0);
            for (int i = 0; i < 3; i++) { boolean on = i < x.phase; Vec3 p = c.add(x.side.scale(0.34 * (i - 1))); paper(x.pen, p, UP.scale(0.2), x.side.scale(0.13), x.id + i, x.hold * (on ? 1 : 0.45f)); if (on) { stroke(x.pen, p.add(x.side.scale(-0.09)).add(0, 0.12, 0).add(x.mine.scale(-0.03)), p.add(x.side.scale(0.09)).add(0, -0.12, 0).add(x.mine.scale(-0.03)), 0.04, x.hold); } }
            if (x.phase == 2) { SpellMarks.ring(x.pen, e.add(0, 0.05, 0), 1.0 + 0.06 * Math.sin(x.age * 0.3), 0.08, 1, INK, x.hold); SpellMarks.ring(x.pen, e.add(0, 0.055, 0), 0.88, 0.02, 1, PATINA, x.hold); } // a próxima tem nome
            return;
        }
        if (x.phase == 11) { // mudou de inimigo ou perdeu a conta: a palavra se desmancha onde estava escrita
            for (int i = 0; i < 6; i++) { Vec3 p = e.add(0, top - 0.004 * x.age * x.age, 0).add(x.side.scale(0.14 * (i - 2.5) * (1 + 0.05 * x.age))); stroke(x.pen, p, p.add(x.side.scale(0.07 * Math.cos(i * 2.2 + x.age * 0.2))).add(0, 0.10 * Math.sin(i * 2.2 + x.age * 0.2), 0), 0.04, x.out); }
            return;
        }
        Vec3 c = e.add(0, top * 0.5, 0);
        for (int i = 0; i < 3; i++) { Vec3 p = c.add(x.s.scale(1.1 * (i - 1) * (1 - 0.4 * x.go(5)))).add(0, 0.9 - 0.5 * x.go(5), 0); paper(x.pen, p, UP.scale(0.5), x.s.scale(0.36), x.id + i, x.out); }
        for (int h = -1; h <= 1; h += 2) stroke(x.pen, c.add(x.s.scale(-1.5 * h)).add(0, 1.1, 0), c.add(x.s.scale(-1.5 * h)).add(0, 1.1, 0).lerp(c.add(x.s.scale(1.5 * h)).add(0, -0.9, 0), x.go(3)), 0.2, x.out); // riscado por inteiro
        for (int i = 0; i < 2; i++) SpellMarks.ring(x.pen, e.add(0, 0.05, 0), 0.6 + 0.24 * x.age - 0.4 * i, 0.14, 1, i == 0 ? INK : PATINA, x.out);
    }

    private static void page(Fx x) {
        if (torn(x)) return;
        if (x.phase == 0) { // folha do tamanho de um escudo, à frente
            rule(x, x.hold * 0.8f, x.a > 0);
            double tall = x.close ? 0.32 : 0.75;
            for (int i = -1; i <= 1; i++) { Vec3 w = turn(x.mine, x.side, 0.42 * i); paper(x.pen, x.me.add(w.scale(1.15)).add(0, x.close ? 0.55 : 1.05, 0), UP.scale(tall * x.go(6)).add(w.scale(-0.05)), SpellMarks.side(w).scale(0.26), x.id + i, x.hold * 0.92f); }
            WeaponShapes.crescent(x.pen, x.me.add(0, 0.05, 0), x.mine, x.side, 1.3, 0.75, 0.06, 0.02, INK, x.hold, 0, 1, 16);
            return;
        }
        for (int i = 0; i < 12; i++) { double t = i * 0.52; Vec3 w = x.s.scale(Math.cos(t)).add(0, Math.sin(t), 0), p = x.at.add(0, 1.1, 0).add(x.d.scale(1 + 0.28 * x.age * (0.4 + x.r(i)))).add(w.scale(0.25 + 0.09 * x.age)); paper(x.pen, p, w.scale(0.16).add(x.d.scale(0.1 * Math.sin(x.age * 0.5 + i))), x.d.cross(w).scale(0.12), x.id + i, x.out); }
        for (int i = 0; i < 5; i++) { Vec3 a = x.at.add(0, 0.5 + 0.3 * i, 0).add(x.s.scale(0.3 * (i % 2 == 0 ? 1 : -1))); stroke(x.pen, a.add(x.d.scale(0.8)), a.add(x.d.scale(0.8 + 3.2 * x.go(4))), 0.09, x.out); } // o final que estava escrito
    }

    private static void absence(Fx x) {
        if (torn(x)) return;
        if (x.phase >= 10) { Vec3 c = x.at.add(0, 1, 0); for (int i = 0; i < 3; i++) lens(x.pen, c.subtract(x.s.scale(1.1)).add(0, 0.35 * (i - 1), 0), x.s, UP, 2.2 * SpellMarks.in(Math.max(0, x.age - i), 4), 0.16, INK, x.out, PAPER, x.out); for (int i = 0; i < 6; i++) WeaponShapes.diamond(x.pen, c.add(way(i * 1.05).scale(0.4 + 0.12 * x.age)), 0.10, x.age * 0.2, x.out); return; }
        rule(x, x.hold, x.a > 0);
        { // uma moldura vazia, do lado da arma entregue; a esquiva exata a enche
            int i = 0;
            Vec3 w = x.side.scale(0.8).subtract(x.mine.scale(0.55)).normalize(), p = x.me.add(w.scale(0.95)).add(0, x.close ? 0.35 : 0.9, 0), s = SpellMarks.side(w).scale(0.15), u = UP.scale(0.2);
            boolean full = i < x.phase;
            Vec3[] q = {p.add(s).add(u), p.subtract(s).add(u), p.subtract(s).subtract(u), p.add(s).subtract(u)};
            for (int j = 0; j < 4; j++) x.pen.tube(q[j], q[(j + 1) % 4], 0.018, 0.018, full ? PATINA : INK, x.hold, 0);
            if (full) { x.pen.quad(q[0], q[1], q[2], q[3], PAPER, x.hold * 0.8f); WeaponShapes.diamond(x.pen, p, 0.12, x.age * 0.15, x.hold); }
        }
    }

    /** Um olho desenhado em pé, que acompanha. */
    private static void eye(Fx x, Vec3 c, Vec3 look, double r, float o) {
        Vec3 s = SpellMarks.side(look);
        lens(x.pen, c.subtract(s.scale(r)), s, UP, 2 * r, r * 0.62 * Mth.clamp(1.2 - Math.pow(Math.max(0, Math.sin(x.age * 0.05)), 40), 0.1, 1), PAPER, o, INK, o);
        Vec3 p = c.add(look.scale(0.03));
        for (int i = 0; i < 6; i++) { Vec3 a = s.scale(Math.cos(i * 1.047)).add(0, Math.sin(i * 1.047), 0).scale(r * 0.3), b = s.scale(Math.cos((i + 1) * 1.047)).add(0, Math.sin((i + 1) * 1.047), 0).scale(r * 0.3); x.pen.quad(p, p.add(a), p.add(b), p, INK, o); x.pen.quad(p.subtract(look.scale(0.06)), p.subtract(look.scale(0.06)).add(a), p.subtract(look.scale(0.06)).add(b), p.subtract(look.scale(0.06)), INK, o); }
        for (int i = -2; i <= 2; i++) x.pen.tube(c.add(s.scale(0.35 * r * i)).add(0, r * 0.62, 0), c.add(s.scale(0.5 * r * i)).add(0, r * 1.05, 0), 0.02, 0.004, INK, o, 0);
    }

    private static void witness(Fx x) {
        if (torn(x)) return;
        Vec3 c = x.at.add(0, 1.3, 0);
        if (x.phase == 0) {
            rule(x, x.hold * 0.8f, x.a > 0);
            x.pen.tube(x.at, c.add(0, -0.4, 0), 0.05, 0.02, INK, x.hold, 0);
            Vec3 look = facing(x.me.subtract(x.at));
            eye(x, c, look, 0.42, x.hold);
            SpellMarks.ring(x.pen, x.at.add(0, 0.04, 0), 0.6, 0.05, 1, INK, x.hold);
            for (int i = 0; i < 3; i++) stroke(x.pen, x.at.add(way(i * 2.1).scale(0.55)).add(0, 0.05, 0), x.at.add(way(i * 2.1 + 0.5).scale(0.95)).add(0, 0.05, 0), 0.05, x.hold);
            return;
        }
        eye(x, c, x.d, 0.42 + 0.03 * x.age, x.out);
        for (int i = 0; i < 3; i++) stroke(x.pen, c.add(0, 0.25 * (i - 1), 0), c.add(0, 0.25 * (i - 1), 0).add(x.d.scale(x.far * x.go(3))), 0.12 - 0.03 * Math.abs(i - 1), x.out); // conta o mesmo golpe, do seu lado
        for (int i = 0; i < 5; i++) paper(x.pen, x.to.add(way(i * 1.26).scale(0.4 + 0.08 * x.age)).add(0, 1, 0), UP.scale(0.13), way(i * 1.26 + 1.57).scale(0.1), x.id + i, x.out);
    }
    private static Vec3 facing(Vec3 v) { Vec3 f = new Vec3(v.x, 0, v.z); return f.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : f.normalize(); }

    private static void duel(Fx x) {
        if (torn(x)) return;
        if (x.phase == 1) { // saiu do círculo: um fio de tinta o segue pelo chão e a marca aponta o caminho; nada o puxa
            Vec3 e = x.body(x.a, x.at), path = e.subtract(x.me), d = facing(path), s = SpellMarks.side(d);
            double far = Math.min(16, path.horizontalDistance());
            for (int i = 0; i < 9; i++) { double k = (i + (x.age * 0.04) % 1) / 9; Vec3 p = x.me.add(d.scale(far * k)).add(0, 0.06 + (e.y - x.me.y) * k, 0); for (int h = -1; h <= 1; h += 2) x.pen.strip(p, p.subtract(d.scale(0.28)).add(s.scale(0.2 * h)), s, 0.035, INK, x.hold * (float) Math.sin(Math.PI * k), 0.01); }
            SpellMarks.ring(x.pen, e.add(0, 0.05, 0), 0.9, 0.08, Mth.clamp((x.life - x.age) / x.life, 0, 1), INK, x.hold); // a janela
            for (int i = 0; i < 3; i++) { Vec3 w = way(i * 2.094 + x.age * 0.05); stroke(x.pen, e.add(w.scale(0.7)).add(0, 0.05, 0), e.add(w.scale(0.55)).add(0, 0.7, 0), 0.05, x.hold); }
            return;
        }
        if (x.phase == 2) { // alcançou: o círculo quebrado se fecha em volta da presa
            for (int i = 0; i < 6; i++) { Vec3 w = way(i * 1.047 + 0.3 * x.go(5)); stroke(x.pen, x.at.add(w.scale(1.5 - 0.9 * x.go(4))).add(0, 0.1, 0), x.at.add(w.scale(0.25)).add(0, 1.8, 0), 0.10, x.out); }
            for (int i = 0; i < 2; i++) SpellMarks.ring(x.pen, x.at.add(0, 0.05, 0), 1.6 - 1.0 * x.go(4) + (x.age > 5 ? 0.16 * (x.age - 5) : 0) + 0.25 * i, 0.12 - 0.05 * i, 1, i == 0 ? INK : PATINA, x.out);
            if (x.age > 4) for (int i = 0; i < 7; i++) paper(x.pen, x.at.add(way(i * 0.9).scale(0.4 + 0.10 * (x.age - 4))).add(0, 0.9 + 0.05 * x.age * x.r(i), 0), way(i + x.age * 0.2).scale(0.08).add(0, 0.10, 0), way(i + 1.57 + x.age * 0.2).scale(0.11), x.id + i, x.out);
            return;
        }
        double r = x.a > 0 ? x.a : 4.5;
        float g = x.go(10);
        Vec3 c = x.at.add(0, 0.05, 0);
        SpellMarks.ring(x.pen, c, r, 0.13, g, INK, x.hold);
        SpellMarks.ring(x.pen, c.add(0, 0.01, 0), r - 0.24, 0.03, g, PATINA, x.hold);
        for (int i = 0; i < 20; i++) { if (i / 20.0 > g) break; double t = i * Math.PI / 10; Vec3 w = way(t), p = c.add(w.scale(r)); if (i % 2 == 0) stroke(x.pen, p, p.add(w.scale(-0.1)).add(0, 0.55 + 0.15 * Math.sin(x.age * 0.12 + i), 0), 0.05, x.hold); else paper(x.pen, p.add(0, 0.3, 0), UP.scale(0.2), SpellMarks.side(w).scale(0.16), x.id + i, x.hold * 0.9f); }
        for (int h = 0; h < 2; h++) { Vec3 w = way(h * Math.PI / 2 + 0.785); x.pen.strip(c.subtract(w.scale(r * 0.3 * g)), c.add(w.scale(r * 0.3 * g)), SpellMarks.side(w), 0.05, INK, x.hold * 0.8f, 0.01); }
    }

    /** Cláusula Impossível: o livro inteiro aberto em volta, esperando a próxima regra. */
    private static void clause(Fx x) {
        float g = SpellMarks.in(x.age, 12);
        for (int ring = 0; ring < (x.close ? 1 : 2); ring++) for (int i = 0; i < 9; i++) {
            double t = i * Math.PI * 2 / 9 + x.age * (ring == 0 ? 0.03 : -0.022), r = (1.5 - 0.3 * ring) * g;
            Vec3 w = way(t);
            paper(x.pen, x.me.add(w.scale(r)).add(0, (x.close ? 0.35 : 0.75) + 0.95 * ring + 0.10 * Math.sin(x.age * 0.1 + i), 0), UP.scale(0.27).add(w.scale(-0.07)), SpellMarks.side(w).scale(0.19), x.id + i + 10 * ring, x.hold);
        }
        for (int i = 0; i < 6; i++) { double t = i * Math.PI / 3 - x.age * 0.02; stroke(x.pen, x.me.add(way(t).scale(1.75 * g)).add(0, 0.05, 0), x.me.add(way(t + 0.7).scale(1.75 * g)).add(0, 0.05, 0), 0.08, x.hold); }
        SpellMarks.ring(x.pen, x.me.add(0, 0.045, 0), 1.45 * g, 0.03, 1, PATINA, x.hold);
        if (x.age < 20) for (int i = 0; i < 10; i++) { Vec3 w = way(i * 0.628); x.pen.tube(x.me.add(w.scale(0.3 + 0.2 * x.age)).add(0, 0.8, 0), x.me.add(w.scale(0.7 + 0.24 * x.age)).add(0, 0.8, 0), 0.06, 0.004, i % 2 == 0 ? INK : PATINA, 1 - x.age / 20, 0); }
    }

    /** Empréstimos: a técnica de outra via copiada à mão, com o traço de quem não é dela. */
    private static void loan(Fx x, int k) {
        switch (k) {
            case 22 -> { for (int i = 0; i < 3; i++) stroke(x.pen, x.at.add(0, 0.5 + 0.45 * i, 0), x.at.add(0, 0.5 + 0.45 * i, 0).lerp(x.to.add(0, 0.5 + 0.45 * i, 0), x.go(4)), 0.08, x.out); hexagon(x.pen, x.at.add(0, 0.05, 0), 0.6 + 0.05 * x.age, 0.07, 0, INK, x.out); hexagon(x.pen, x.to.add(0, 0.05, 0), 0.4 + 0.08 * x.age, 0.05, 0.5, PATINA, x.out); }
            case 23 -> { for (int i = 0; i < 6; i++) { Vec3 p = x.at.add(x.d.scale(0.7 + 0.55 * i * x.go(4))); flame(x.pen, p, 0.8, Math.max(0, x.age - i), x.id + i, x.out); paper(x.pen, p.add(0, 0.7 + 0.06 * x.age, 0), UP.scale(0.12).add(x.d.scale(0.05)), x.s.scale(0.1), x.id + i, x.out * 0.9f); } }
            default -> {
                boolean hit = x.phase == 1;
                Vec3 c = hit ? x.to.add(0, 1.1, 0) : x.me.add(0, x.close ? 0.5 : 1.05, 0);
                for (int i = -2; i <= 2; i++) { Vec3 w = turn(hit ? facing(x.at.subtract(x.to)) : x.mine, hit ? SpellMarks.side(facing(x.at.subtract(x.to))) : x.side, 0.4 * i); plate(x.pen, c.add(w.scale(0.85 + (hit ? 0.07 * x.age : 0))), UP.scale(x.close ? 0.2 : 0.42), SpellMarks.side(w).scale(0.18), hit ? x.out : x.hold); stroke(x.pen, c.add(w.scale(0.9)).add(0, 0.2, 0), c.add(w.scale(0.9)).add(0, -0.2, 0), 0.03, hit ? x.out : x.hold); }
            }
        }
    }
}
