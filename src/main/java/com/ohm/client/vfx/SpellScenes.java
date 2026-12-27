package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * As formas grandes dos golpes de Cajado, Grimório e Lanterna (0.10.35, orientação 054; combat/SpellChain). A referência do criador pede formas que se leem na
 * hora: linhas que partem de um centro, um aro que se abre, um feixe reto, um círculo fino no chão. Cada instrumento tem duas cores e o escuro que as recorta;
 * o branco só existe no núcleo e só no contato. Nada de nuvem de partículas: se a forma não se lê, falta silhueta, não brilho.
 *
 * <p>Os traços finos de {@code client/render/SpellMarks} continuam por baixo e bastam sozinhos quando o Photon não desenha.</p>
 */
final class SpellScenes {
    private static final Vec3 O = Vec3.ZERO;
    private static final int WHITE = 0xFFFFFF, IVORY = 0xFFF4E2, VIOLET = 0xB79BFF, NIGHT = 0x221A44, PAPER = 0xF4EAD2, INK = 0x2A1C30, PLUM = 0xC79AD8, BRASS = 0xE9CF8E, BRONZE = 0x4A3520;

    private SpellScenes() {}

    /** quem, lugar xyz, frente xyz, qual, medida, quantos, outro lugar xyz. */
    static void mark(Vfx.Mark m) {
        var level = Minecraft.getInstance().level;
        Entity e = level == null ? null : level.getEntity(m.n(0));
        Vec3 d = m.at(4), to = m.at(10).subtract(m.at(1));
        d = d.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : d.normalize();
        double k = m.v()[8];
        int n = m.n(9);
        Stage c = Stage.at(m.at(1)).id(m.id());
        switch (m.n(7)) {
            case 0 -> bolt(c, to, k, n > 0);
            case 1 -> burst(c, m, k, n > 1);
            case 2 -> lance(c, d, to, k);
            case 3 -> { if (e == null) return; c.follow(e, new Vec3(0, e.getBbHeight() * 0.5, 0)).rule(); orbit(c, m, k, n, (float) m.v()[10]); }
            case 4 -> shatter(c, m, d, k, n);
            case 5 -> snare(c, k, n);
            case 6 -> pages(c, d, k, n);
            default -> bell(c, d, k, n > 0);
        }
        c.play();
    }

    /** Linhas que partem de um centro, no plano virado para {@code d}. */
    private static void rays(Stage c, Vec3 at, Vec3 d, int n, double r, int dark, int light, float life, double turn) {
        Vec3 s = Geo.side(d), u = s.cross(d).normalize();
        for (int i = 0; i < n; i++) {
            double w = turn + i * Math.PI * 2 / n, len = r * (i % 2 == 0 ? 1 : 0.62);
            Vec3 o = s.scale(Math.cos(w)).add(u.scale(Math.sin(w)));
            c.sheet("lua_sombra", Mode.VOID, dark, life, 0.35f, 10, 2, 1, 0, Geo.blade(at.add(o.scale(r * 0.12)), o, d.cross(o), len, 0.34 * r * 0.5, 2));
            c.sheet("corte_luz", Mode.GLOW, light, life - 2, 0.3f, 10, 1, 1, 0, Geo.blade(at.add(o.scale(r * 0.10)), o, d.cross(o), len * 1.08, 0.10 * r * 0.6, 2));
        }
    }

    // ------------------------------------------------------------------ Cajado: marfim e violeta
    private static void bolt(Stage c, Vec3 to, double k, boolean hit) {
        double len = to.length();
        if (len < 0.2) return;
        Vec3 d = to.scale(1 / len), s = Geo.side(d);
        c.sheet("lua_sombra", Mode.VOID, NIGHT, 8, 0.35f, 24, 2, 1, 0, Geo.blade(O, d, Geo.UP, len, 0.55 * k, 1.5f)).sheet("corte_luz", Mode.GLOW, VIOLET, 8, 0.35f, 24, 1, 1, 0, Geo.blade(O, d, s, len, 0.34 * k, 1.5f))
                .sheet("corte_luz", Mode.GLOW, IVORY, 6, 0.4f, 24, 1, 1, 0, Geo.blade(O, d, Geo.UP, len, 0.13 * k, 1.5f)).sheet("onda", Mode.GLOW, VIOLET, 6, 0.3f, 28, 1, 3, 0, Geo.gate(d.scale(0.15), d, 0.1, 0.55 * k, 0.07, 3));
        if (!hit) return;
        rays(c, to, d, 6, 1.0 * k, NIGHT, IVORY, 8, len);
        c.sheet("onda", Mode.GLOW, WHITE, 6, 0.25f, 30, 1, 3, 0, Geo.gate(to.subtract(d.scale(0.1)), d, 0.1, 0.8 * k, 0.12, 3));
    }

    /** O vidro se abre: linhas para todos os lados, um aro no chão que diz até onde feriu. */
    private static void burst(Stage c, Vfx.Mark m, double r, boolean crystal) {
        rays(c, O, Geo.UP, 8, r, NIGHT, VIOLET, 11, m.id());
        c.sheet("onda", Mode.GLOW, IVORY, 11, 0.35f, 48, 1, 1, 0, Geo.ring(0.05, r * 0.2, r, 0.14, 4, 0));
        for (int i = 0; crystal && i < 5; i++) {
            double w = i * Math.PI * 0.4;
            Vec3 o = new Vec3(Math.cos(w), 1.1, Math.sin(w)).normalize();
            c.sheet("lasca", Mode.GLOW, i % 2 == 0 ? IVORY : VIOLET, 13, 0.45f, 10, 2, 1, 0, Geo.blade(o.scale(0.2), o, Geo.side(o), r * 0.6, 0.35, 3));
        }
        c.jet(Stage.shards(IVORY, VIOLET, 10).ball(0.2).speed(3, 6)).light(VIOLET, 6, 5, 6);
    }

    /** O raio cheio: um só feixe reto, largo, com três aros que ele atravessa e um círculo fino sob quem o soltou. */
    private static void lance(Stage c, Vec3 d, Vec3 to, double k) {
        double len = Math.max(0.5, to.length());
        Vec3 s = Geo.side(d);
        c.sheet("lua_sombra", Mode.VOID, NIGHT, 15, 0.45f, 32, 4, 1, 0, Geo.blade(O, d, Geo.UP, len, 1.5 * k, 2)).sheet("lua_sombra", Mode.VOID, NIGHT, 15, 0.45f, 32, 4, 1, 0, Geo.blade(O, d, s, len, 1.2 * k, 2));
        c.sheet("corte_luz", Mode.GLOW, VIOLET, 13, 0.45f, 32, 1, 1, 0, Geo.blade(O, d, Geo.UP, len, 0.8 * k, 1.5f)).sheet("corte_luz", Mode.GLOW, VIOLET, 13, 0.45f, 32, 1, 1, 0, Geo.blade(O, d, s, len, 0.7 * k, 1.5f)).sheet("corte_luz", Mode.GLOW, WHITE, 9, 0.5f, 32, 1, 1, 0, Geo.blade(O, d, Geo.UP, len, 0.28 * k, 1.5f));
        for (int i = 0; i < 3; i++) c.sheet("onda", Mode.GLOW, i == 0 ? IVORY : VIOLET, 11, 0.35f, 36, 1, 3, 1.2f * i, Geo.gate(d.scale(Math.min(len * 0.9, 0.5 + len * 0.28 * i)), d, 0.25, (1.5 - 0.3 * i) * k, 0.12, 5));
        rays(c, to, d, 8, 1.5 * k, NIGHT, IVORY, 11, 0.3);
        c.light(VIOLET, 8, 6, 8);
    }

    /** Um caco por acerto, girando em volta do corpo: conta de longe quanto o raio vai valer. */
    private static void orbit(Stage c, Vfx.Mark m, double r, int n, float life) {
        for (int i = 0; i < n; i++) {
            double w0 = i * Math.PI * 2 / n;
            c.sheet("lasca", i % 2 == 0 ? Mode.GLOW : Mode.BODY, i % 2 == 0 ? IVORY : VIOLET, life, 0.92f, 3, 2, 1, 0, (u, v, age, o) -> {
                double w = w0 + age * 0.09, y = 0.12 * Math.sin(age * 0.11 + i(w0)), x = Math.cos(w), z = Math.sin(w), across = (v - 0.5) * 0.16;
                o[0] = x * r - z * across;
                o[1] = y + (u - 0.5) * 0.46;
                o[2] = z * r + x * across;
            });
        }
    }
    private static double i(double w0) { return w0 * 3; }

    /** Os cacos presos quebram juntos: uma linha por caco, atravessando o corpo, e um aro que diz o tamanho da conta. */
    private static void shatter(Stage c, Vfx.Mark m, Vec3 d, double r, int n) {
        for (int i = 0; i < n; i++) {
            double w = i * Math.PI / n + Geo.rnd(m.id(), i) * 0.3, lift = Geo.rnd(m.id(), i + 9) * 1.2 - 0.6;
            Vec3 o = new Vec3(Math.cos(w), lift, Math.sin(w)).normalize();
            c.sheet("lua_sombra", Mode.VOID, NIGHT, 12, 0.4f, 20, 2, 1, i * 0.6f, Geo.blade(o.scale(-r), o, Geo.UP, r * 2, 0.5, 1.5f)).sheet("corte_luz", Mode.GLOW, i % 2 == 0 ? IVORY : VIOLET, 10, 0.4f, 20, 1, 1, i * 0.6f, Geo.blade(o.scale(-r * 1.1), o, Geo.UP, r * 2.2, 0.17, 1.5f));
        }
        c.sheet("onda", Mode.GLOW, VIOLET, 12, 0.3f, 44, 1, 3, 1, Geo.gate(O, d, 0.2, r * 1.15, 0.16, 5));
        if (n >= 5) c.sheet("onda", Mode.GLOW, WHITE, 10, 0.3f, 44, 1, 3, 2.5f, Geo.gate(O, d, 0.2, r * 1.5, 0.10, 5)).sheet("dobra", Mode.WARP, WHITE, 10, 0.4f, 30, 3, 2, 0, Geo.dome(O, 0.3, r * 1.3, 5, -1.5, 1.5));
        c.jet(Stage.shards(IVORY, VIOLET, 6 + 3 * n).ball(0.3).speed(3, 7)).light(VIOLET, 5 + n, 5, 7);
    }

    /** O cristal largado no recuo: o círculo no chão é o que ele vai ferir, e o aro que se fecha é quando. */
    private static void snare(Stage c, double r, int t) {
        c.rule().sheet("corte_luz", Mode.GLOW, VIOLET, t + 1, 0.8f, 52, 1, 1, 0, Geo.ring(-0.62, r * 0.9, r, 0.08, 3, 0)).sheet("onda", Mode.GLOW, IVORY, t, 0.9f, 44, 1, 1, 0, Geo.ring(-0.61, r, 0.3, 0.06, t, 0));
        for (int i = 0; i < 3; i++) { double w = i * Math.PI / 3; Vec3 s = new Vec3(Math.cos(w), 0, Math.sin(w)); c.sheet("lasca", i == 0 ? Mode.GLOW : Mode.BODY, i == 0 ? IVORY : VIOLET, t + 1, 0.9f, 10, 2, 1, 0, Geo.blade(new Vec3(0, -0.65, 0), Geo.UP, s, 1.35, 0.42, 2)); }
    }

    // ------------------------------------------------------------------ Grimório: papel e tinta
    /** Um traço de tinta aberto na frente do livro, tantos quantas folhas saem dali. */
    private static void pages(Stage c, Vec3 d, double k, int n) {
        Vec3 s = Geo.side(d), u = s.cross(d).normalize();
        for (int i = 0; i < n; i++) {
            double w = n == 1 ? 0.25 : n == 2 ? (i == 0 ? 0.7 : -0.7) : (i - 1) * 1.05;
            Vec3 o = s.scale(Math.cos(w)).add(u.scale(Math.sin(w)));
            c.sheet("cerda_larga", Mode.VOID, INK, 11, 0.4f, 28, 3, 1, i * 0.8f, Geo.arc(d.scale(-0.7), d, o, 1.7 * k, 0.75 * k, 1.15, -1.15, 2, 0.1)).sheet("corte_luz", Mode.GLOW, i % 2 == 0 ? PAPER : PLUM, 9, 0.4f, 28, 1, 1, i * 0.8f, Geo.arc(d.scale(-0.7), d, o, 1.74 * k, 0.13 * k, 1.2, -1.2, 2, 0));
        }
        if (k > 1.2) c.sheet("onda", Mode.GLOW, PLUM, 10, 0.35f, 40, 1, 3, 0, Geo.gate(O, d, 0.3, 1.5, 0.10, 4));
        c.jet(Stage.shards(PAPER, 0xCDBE9A, 5 + 2 * n).cone(d, 30, 0.2).speed(2, 5).fall(0.2f));
    }

    // ------------------------------------------------------------------ Lanterna: latão
    /** O dobre: dois aros que saem do sino e um terceiro escuro atrás, para o som ter corpo. {@code around}: para todos os lados. */
    private static void bell(Stage c, Vec3 d, double k, boolean around) {
        if (around) {
            c.sheet("lua_sombra", Mode.VOID, BRONZE, 13, 0.4f, 48, 2, 1, 0, Geo.ring(-0.2, 0.6, 3.3 * k, 0.7, 5, 0.25)).sheet("onda", Mode.GLOW, BRASS, 12, 0.4f, 52, 1, 1, 0, Geo.ring(-0.1, 0.5, 3.4 * k, 0.18, 5, 0.1)).sheet("onda", Mode.GLOW, IVORY, 9, 0.35f, 52, 1, 1, 1.5f, Geo.ring(-0.1, 0.4, 2.5 * k, 0.08, 5, 0));
            return;
        }
        for (int i = 0; i < 2; i++) c.sheet("onda", Mode.GLOW, i == 0 ? BRASS : IVORY, 11, 0.35f, 40, 1, 3, 1.4f * i, Geo.gate(d.scale(0.9 + 0.9 * i), d, 0.25, (1.5 - 0.5 * i) * k, 0.16 - 0.06 * i, 5));
        c.sheet("lua_sombra", Mode.VOID, BRONZE, 11, 0.4f, 40, 2, 1, 0, Geo.gate(d.scale(0.7), d, 0.2, 1.35 * k, 0.5, 5));
    }
}
