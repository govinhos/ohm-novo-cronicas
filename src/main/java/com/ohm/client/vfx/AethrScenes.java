package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Aethr do novo combate (0.10.14): cada lei tem um desenho que só ela tem. Espaço é uma fenda reta com bordas claras, massa é um disco que
 * roda para dentro, tempo é uma bolha com ponteiros e cortes parados, gravidade é chão que sobe e teto que desce. Áreas e ticks são os de
 * {@code combat/AethrFour}; a última cena de cada uma é o golpe, não um enfeite.
 */
final class AethrScenes {
    private static final int IVORY = 0xF8F0DE, VIOLET = 0xB79AF0, NIGHT = 0x2C2050, DEEP = 0x120C22, STONE = 0x9A8E80, WHITE = 0xFFFFFF;
    private static final Vec3 Y = new Vec3(0, 0.07, 0), MID = new Vec3(0, 1.1, 0), O = Vec3.ZERO;
    // os mesmos ticks do servidor
    private static final int SCAR = 14, FALL = 46, LIFT = 1, TURN = 25, GROUND = 30;

    private AethrScenes() {}

    static void play(Stage c, int k, int phase, Vec3 at, Vec3 b, Vec3 d, double a, float life, Entity e) {
        c.rule();
        if (phase == 9) omen(c, d, k, life, e);
        else switch (k) {
            case 19 -> rupture(c, at, b, d, a, life, phase == 1);
            case 20 -> well(c, at, a, life);
            case 21 -> { if (phase == 0) bubble(c, at, a, life); else if (phase == 3) shatter(c, at, a); else cut(c, d, phase == 1 ? (int) a : 0, phase == 1 ? 0 : (float) a, life, phase == 2); }
            default -> invert(c, at, a, life);
        }
        c.play();
    }

    /** Preparo: o ar se junta na mão, cada lei do seu jeito, até o tick em que ela sai. */
    private static void omen(Stage c, Vec3 d, int k, float life, Entity e) {
        if (e != null) c.follow(e, O);
        Vec3 h = d.scale(0.5).add(0, 1.3, 0);
        c.sheet("onda", Mode.GLOW, IVORY, life, 0.6f, 32, 1, 3, 0, Geo.gate(h, d, 1.5, 0.12, 0.16, life)).sheet("dobra", Mode.WARP, WHITE, life, 0.6f, 28, 2, 3, 0, Geo.gate(h, d, 1.7, 0.2, 0.6, life));
        if (k == 22) c.sheet("onda", Mode.GLOW, VIOLET, life, 0.7f, 40, 1, 6, 0, Geo.ring(0.07, 0.3, 1.9, 0.14, life, 0.2));
        else c.sheet("dobra", Mode.VOID, NIGHT, life, 0.6f, 26, 2, 2, 1, Geo.helix(Y, 1.1, 0.2, 1.5, 1.5, 0.22, life, 0));
        c.jet(Stage.motes(IVORY, VIOLET, 10).from(h).ball(0.8).swirl(3).over(life).life(5, 9).size(0.05f, 0.1f));
    }

    // ------------------------------------------------------------------ 1. Ruptura Espacial
    /** A fenda fica aberta de um ponto ao outro, com pedaços do lugar parados nas bordas, e no fim se fecha cortando. */
    private static void rupture(Stage c, Vec3 at, Vec3 b, Vec3 d, double a, float life, boolean back) {
        double far = Math.max(1, b.length()), h = back ? 1.5 : 2.3;
        Vec3 s = Geo.side(d), up = Geo.UP.add(s.scale(back ? -0.7 : 0.35)).normalize();
        c.sheet("corte_peso", Mode.VOID, DEEP, back ? 12 : life, back ? 0.4f : 0.86f, 34, 4, 1, 0, Geo.blade(MID, d, up, far, h * 0.62, 3))
                .sheet("corte_luz", Mode.GLOW, IVORY, back ? 10 : life, back ? 0.3f : 0.8f, 34, 2, 1, 0, Geo.blade(MID.add(up.scale(h * 0.17)), d, up, far, h * 0.30, 3))
                .sheet("corte_luz", Mode.GLOW, VIOLET, back ? 12 : life, back ? 0.3f : 0.8f, 34, 2, 1, 1, Geo.blade(MID.subtract(up.scale(h * 0.17)), d, up, far, h * 0.30, 3))
                .sheet("dobra", Mode.WARP, WHITE, back ? 14 : life, 0.7f, 34, 4, 3, 0, Geo.blade(MID, d, up, far, h * 1.7, 4));
        for (int i = 0; i < 2; i++) { // as duas portas: por onde entrou e por onde saiu
            Vec3 g = MID.add(i == 0 ? O : d.scale(far));
            float t = 2.5f * i, l = back ? 14 : i == 0 ? life : 16;
            c.sheet("dobra", Mode.VOID, NIGHT, l, 0.7f, 32, 2, 3, t, Geo.gate(g, d, 0.2, 1.25, 0.8, 5)).sheet("onda", Mode.GLOW, i == 0 ? VIOLET : IVORY, l, 0.7f, 36, 1, 5, t, Geo.gate(g, d, 0.2, 1.35, 0.16, 5));
        }
        for (int i = 0; i < 3; i++) c.sheet("rachadura", i == 1 ? Mode.GLOW : Mode.VOID, i == 1 ? VIOLET : DEEP, 26, 0.6f, 22, 2, 2, i, Geo.lane(Y.add(s.scale(0.35 * (i - 1))), d, far, 0.6, 4, 0.01 * i)); // o chão racha embaixo
        Stage.Jet dust = Stage.shards(IVORY, NIGHT, back ? 14 : 26).from(MID.add(d.scale(far * 0.5))).ball(far * 0.42).speed(0.1f, 0.5f).fall(-0.03f).drag(1).size(0.08f, 0.22f).life(18, back ? 22 : 40);
        c.jet(dust).jet(Stage.chunks(at, 10).from(d.scale(far * 0.4)).ball(far * 0.35).speed(0.2f, 0.8f).fall(-0.12f).life(24, 40)).light(VIOLET, 6, 9, 14);
        if (back) return;
        for (int i = 0; i < 5; i++) { // a cicatriz estoura de uma ponta à outra: cinco cortes que cruzam a linha
            Vec3 g = MID.add(d.scale(far * (0.1 + 0.2 * i)));
            Vec3 w = s.scale(i % 2 == 0 ? 1 : -1).add(0, 0.9, 0).normalize();
            c.sheet("corte_luz", Mode.GLOW, i % 2 == 0 ? IVORY : VIOLET, 9, 0.3f, 20, 2, 1, SCAR + 0.5f * i, Geo.blade(g.subtract(w.scale(a * 1.3)), w, d, a * 2.6, 0.5, 3));
        }
        c.sheet("dobra", Mode.WARP, WHITE, 12, 0.3f, 34, 3, 3, SCAR, Geo.blade(MID, d, s, far, a * 2.4, 3)).jet(Stage.sparks(IVORY, VIOLET, 30).from(MID.add(d.scale(far * 0.5))).ball(far * 0.4).delay(SCAR).speed(3, 8));
    }

    // ------------------------------------------------------------------ 2. Singularidade
    /** Um miolo sem luz, o disco que roda para dentro, pedras que sobem pela borda; dois apertos e o desabamento, que se espalha em aro. */
    private static void well(Stage c, Vec3 at, double a, float life) {
        Vec3 m = new Vec3(0, 1.7, 0), tilt = new Vec3(1, 0.18, 0).normalize(), z = new Vec3(0, 0.12, 1).normalize();
        c.sheet("lua_sombra", Mode.VOID, 0x05030C, FALL, 0.94f, 30, 12, 1, 0, Geo.dome(m, 0.05, 0.62, 10, -1.55, 1.55))
                .sheet("dobra", Mode.WARP, WHITE, FALL, 0.94f, 40, 6, 3, 0, Geo.dome(m, 0.2, 1.7, 10, -1.5, 1.5))
                .sheet("onda", Mode.GLOW, IVORY, FALL, 0.92f, 48, 1, 8, 2, spin(m, tilt, z, 0.95, 0.13, 0.5));
        for (int i = 0; i < 3; i++) c.sheet(i == 0 ? "corte_peso" : "fumo", i == 0 ? Mode.VOID : Mode.GLOW, i == 0 ? NIGHT : i == 1 ? VIOLET : IVORY, FALL, 0.9f, 44, 3, 2, i, inward(m, tilt, z, a * (0.95 - 0.2 * i), 0.7, 0.42 - 0.1 * i, i * 2.1));
        c.sheet("onda", Mode.VEIL, VIOLET, FALL, 0.92f, 60, 1, 14, 0, Geo.ring(0.07, a * 0.5, a, 0.14, 8, 0)); // a área
        for (int i = 0; i < 7; i++) c.sheet("rachadura", Mode.VOID, DEEP, FALL + 14, 0.85f, 14, 2, 1, 2 + i % 3, radial(i * 0.9, a * 0.9, 0.5, i % 2 == 0));
        for (int i = 0; i < 2; i++) c.sheet("onda", Mode.GLOW, IVORY, 10, 0.4f, 48, 1, 8, 12 + 14 * i, Geo.ring(0.12, a, 0.5, 0.35, 7, 0.4)).sheet("dobra", Mode.WARP, WHITE, 10, 0.4f, 44, 3, 4, 12 + 14 * i, Geo.dome(m, a * 0.9, 0.5, 7, -0.4, 1.4)); // cada aperto recolhe
        c.jet(Stage.chunks(at, 20).ring(a * 0.8).speed(0.3f, 1).fall(-0.45f).swirl(1.4f).over(26).life(20, 34)).jet(Stage.motes(IVORY, VIOLET, 40).from(m).ball(a * 0.7).swirl(4).over(36).life(10, 18)).light(VIOLET, 5, 9, FALL);
        // o desabamento
        c.sheet("lua_corpo", Mode.GLOW, IVORY, 7, 0.2f, 24, 8, 1, FALL, Geo.dome(m, 0.7, 0.05, 5, -1.5, 1.5))
                .sheet("corte_luz", Mode.GLOW, IVORY, 12, 0.3f, 54, 2, 3, FALL + 2, Geo.ring(1.2, 0.3, a * 1.05, 0.9, 6, 0.3))
                .sheet("dobra", Mode.VOID, NIGHT, 18, 0.4f, 48, 4, 4, FALL + 2, Geo.ring(0.08, 0.3, a, 1.6, 7, 1.5))
                .sheet("dobra", Mode.WARP, WHITE, 14, 0.4f, 44, 5, 3, FALL + 2, Geo.dome(m, 0.3, a * 1.1, 7, -0.6, 1.5));
        for (int i = 0; i < 6; i++) c.sheet("lasca", Mode.BODY, i % 2 == 0 ? STONE : NIGHT, 16, 0.4f, 12, 2, 1, FALL + 2, spike(i * 1.047 + 0.3, a * 0.75, 1.5));
        c.jet(Stage.shards(IVORY, NIGHT, 34).from(m).ball(0.4).delay(FALL + 1).speed(5, 12).drag(1.6f).fall(0.5f)).jet(Stage.smoke(Soil.dust(at), NIGHT, 16).ring(a * 0.6).delay(FALL + 3).speed(1, 3));
    }

    // ------------------------------------------------------------------ 3. Intervalo
    /** A bolha: casca quase transparente, dois ponteiros grandes que mal andam e o pó parado no ar. */
    private static void bubble(Stage c, Vec3 at, double a, float life) {
        c.sheet("dobra", Mode.WARP, WHITE, life, 0.95f, 48, 6, 4, 0, Geo.dome(O, 0.4, a, 7, 0.02, 1.5))
                .sheet("onda", Mode.VEIL, VIOLET, life, 0.95f, 48, 3, 6, 1, Geo.dome(O, 0.4, a * 0.985, 7, 0.02, 0.38))
                .sheet("onda", Mode.GLOW, IVORY, life, 0.95f, 72, 1, 24, 1, Geo.ring(0.07, 0.4, a, 0.18, 7, 0));
        for (int i = 0; i < 12; i++) { // as marcas do mostrador
            boolean big = i % 3 == 0;
            c.sheet("corte_luz", Mode.GLOW, big ? IVORY : VIOLET, life, 0.94f, 6, 1, 1, 3 + 0.4f * i, tick(i * Math.PI / 6, a * (big ? 0.70 : 0.80), a * 0.93, big ? 0.24 : 0.12, 0));
        }
        c.sheet("corte_peso", Mode.VOID, DEEP, life, 0.94f, 12, 2, 1, 6, tick(0.4, 0.2, a * 0.72, 0.42, 0.012)).sheet("corte_luz", Mode.GLOW, IVORY, life, 0.94f, 12, 1, 1, 6, tick(2.3, 0.2, a * 0.86, 0.20, 0.05));
        for (int i = 0; i < 2; i++) { Vec3 f = new Vec3(1, 0.3 - 0.7 * i, 0.2).normalize(); c.sheet("onda", Mode.GLOW, i == 0 ? IVORY : VIOLET, life, 0.92f, 60, 1, 18, 4 + 2 * i, spin(MID, f, Geo.side(f), a * (0.55 + 0.2 * i), 0.10, i == 0 ? 0.02 : -0.03)); }
        c.jet(Stage.motes(IVORY, VIOLET, 50).from(MID).ball(a * 0.8).speed(0, 0.06f).fall(0).over(20).life(30, 60).size(0.05f, 0.14f)).jet(Stage.chunks(at, 12).ring(a * 0.6).speed(0.2f, 0.9f).fall(-0.2f).drag(1.4f).life(50, 70)).light(IVORY, 4, 8, 16);
    }

    /** Um corte guardado: fica parado no lugar em que a arma passou; solto, atravessa. */
    private static void cut(Stage c, Vec3 d, int i, float wait, float life, boolean loose) {
        double r = i * 1.9 + 0.5;
        Vec3 s = Geo.side(d), w = s.scale(Math.cos(r)).add(0, Math.sin(r), 0).normalize();
        if (!loose) {
            c.sheet("corte_luz", Mode.GLOW, IVORY, life, 0.95f, 18, 2, 1, 0, Geo.blade(w.scale(-1.1), w, d, 2.2, 0.26, 2)).sheet("corte_peso", Mode.VOID, NIGHT, life, 0.95f, 18, 2, 1, 0, Geo.blade(w.scale(-1.2).add(d.scale(0.08)), w, d, 2.4, 0.5, 2))
                    .jet(Stage.shards(IVORY, VIOLET, 6).ball(0.7).speed(0, 0.1f).fall(0).life(20, 40).size(0.05f, 0.12f));
            return;
        }
        Vec3 n = d.scale(0.8);
        c.sheet("corte_luz", Mode.GLOW, WHITE, 9, 0.3f, 24, 2, 1, wait, Geo.blade(s.scale(-1.7).add(0, 0.7, 0), s.add(0, -0.8, 0).normalize(), d, 3.4, 0.5, 2.5f)).sheet("corte_luz", Mode.GLOW, VIOLET, 11, 0.3f, 24, 2, 1, wait + 1, Geo.blade(s.scale(1.7).add(0, 0.7, 0), s.scale(-1).add(0, -0.8, 0).normalize(), d, 3.4, 0.4, 2.5f))
                .sheet("dobra", Mode.WARP, WHITE, 10, 0.3f, 28, 2, 3, wait, Geo.gate(O, d, 0.2, 1.6, 0.7, 5)).jet(Stage.sparks(IVORY, VIOLET, 14).from(n).cone(d, 40, 0.3).delay(wait).speed(4, 9));
    }

    /** A bolha quebra: a casca corre para fora em pedaços e o mostrador se apaga do centro para a borda. */
    private static void shatter(Stage c, Vec3 at, double a) {
        c.sheet("dobra", Mode.WARP, WHITE, 12, 0.3f, 44, 5, 4, 0, Geo.dome(O, a * 0.95, a * 1.25, 8, 0.02, 1.5)).sheet("rachadura", Mode.GLOW, IVORY, 13, 0.35f, 40, 6, 5, 0, Geo.dome(O, a * 0.95, a * 1.1, 8, 0.02, 1.4))
                .sheet("onda", Mode.GLOW, VIOLET, 16, 0.3f, 60, 2, 10, 0, Geo.ring(0.09, 0.4, a * 1.05, 0.8, 8, 0.3)).jet(Stage.shards(IVORY, VIOLET, 44).from(MID).ball(a * 0.85).speed(1.5f, 4).fall(0.7f).size(0.1f, 0.28f).life(14, 26)).light(IVORY, 7, 10, 10);
    }

    // ------------------------------------------------------------------ 4. Inversão
    /** O chão solta placas que sobem com todo mundo; lá em cima um segundo chão se forma, vira, e devolve tudo de uma vez. */
    private static void invert(Stage c, Vec3 at, double a, float life) {
        double top = 4.6;
        c.sheet("onda", Mode.GLOW, VIOLET, GROUND, 0.92f, 60, 1, 14, 0, Geo.ring(0.07, 0.4, a, 0.16, 6, 0)).sheet("dobra", Mode.VOID, NIGHT, GROUND, 0.9f, 48, 3, 4, 0, Geo.ring(0.05, 0.2, a, a * 0.75, 7, 0));
        for (int i = 0; i < 4; i++) c.sheet("onda", Mode.GLOW, i % 2 == 0 ? IVORY : VIOLET, 15, 0.4f, 48, 1, 8, LIFT + 5 * i, rise(a * (0.95 - 0.12 * i), 0.2, top, 14)); // aros que sobem: a queda ao contrário
        for (int i = 0; i < 3; i++) c.sheet("dobra", i == 1 ? Mode.WARP : Mode.VEIL, i == 1 ? WHITE : VIOLET, GROUND - 4, 0.8f, 26, 4, 2, 1, Geo.tube(Y, a * (0.9 - 0.2 * i), a * (0.7 - 0.15 * i), top, 12, i % 2 == 0 ? 1.2 : -1.2));
        c.sheet("corte_peso", Mode.VOID, DEEP, GROUND - 6, 0.9f, 54, 4, 5, 6, disc(top, a, 10)).sheet("rachadura", Mode.GLOW, IVORY, GROUND - 8, 0.8f, 54, 3, 4, 9, disc(top - 0.06, a * 0.9, 9)); // o teto
        c.jet(Stage.chunks(at, 34).ring(a * 0.8).speed(0.6f, 1.6f).fall(-0.9f).drag(1.2f).over(10).life(18, 26)).jet(Stage.motes(IVORY, VIOLET, 34).ring(a * 0.7).fall(-0.6f).over(20).life(14, 22)).light(VIOLET, 5, 10, GROUND);
        // vira
        c.sheet("onda", Mode.GLOW, IVORY, 8, 0.3f, 48, 2, 6, TURN, disc(top, a, 3)).sheet("dobra", Mode.VOID, NIGHT, 10, 0.5f, 44, 5, 3, TURN, drop(a * 0.95, top, GROUND - TURN)).sheet("corte_luz", Mode.GLOW, IVORY, 9, 0.4f, 44, 3, 6, TURN, drop(a * 0.7, top, GROUND - TURN));
        // e o chão recebe
        c.sheet("rachadura", Mode.VOID, DEEP, life - GROUND + 14, 0.7f, 2, 2, 1, GROUND, Geo.ground(Y, new Vec3(0, 0, 1), a * 1.05, 2)).sheet("corte_luz", Mode.GLOW, IVORY, 10, 0.3f, 54, 2, 4, GROUND, Geo.ring(0.12, 0.3, a * 1.1, 0.9, 5, 0.2))
                .sheet("dobra", Mode.WARP, WHITE, 12, 0.35f, 44, 4, 4, GROUND, Geo.ring(0.3, 0.3, a * 1.2, 1.6, 6, 1.4));
        for (int i = 0; i < 8; i++) c.sheet("lasca", Mode.BODY, i % 3 == 0 ? NIGHT : STONE, 20, 0.55f, 12, 2, 1, GROUND + 0.4f * (i % 3), spike(i * 0.785, a * (i % 2 == 0 ? 0.55 : 0.85), 1.1 + 0.4 * (i % 3)));
        c.jet(Stage.chunks(at, 26).ring(a * 0.6).delay(GROUND).speed(2, 6).fall(1.6f)).jet(Stage.smoke(Soil.dust(at), STONE, 18).ring(a * 0.7).delay(GROUND + 1).speed(1, 3));
    }

    // ------------------------------------------------------------------ formas
    /** Aro num plano inclinado que gira sobre si. */
    private static Geo.Form spin(Vec3 c, Vec3 f, Vec3 s, double r, double width, double speed) {
        return (u, v, age, o) -> { double t = u * Math.PI * 2 + age * speed, q = (r - width * v) * Geo.ease((age + 1) / 8); put(o, c, f, Math.cos(t) * q, s, Math.sin(t) * q); };
    }

    /** Braço de espiral que escorre da borda para o centro e não para de girar. */
    private static Geo.Form inward(Vec3 c, Vec3 f, Vec3 s, double r, double in, double width, double phase) {
        return (u, v, age, o) -> { double q = in + (r - in) * u * Geo.ease((age + 1) / 9), t = phase + 3.4 * Math.sqrt(u) + age * 0.22, w = width * (v - 0.5) * (0.4 + u); put(o, c, f, Math.cos(t) * (q + w), s, Math.sin(t) * (q + w)); };
    }

    /** Rachadura que sai do meio, com dois joelhos. */
    private static Geo.Form radial(double t, double len, double width, boolean bent) {
        Vec3 d = new Vec3(Math.cos(t), 0, Math.sin(t)), s = Geo.side(d);
        return (u, v, age, o) -> { double q = len * u * Geo.ease(age / 8), k = (bent ? 0.3 : -0.3) * Math.sin(u * 7); put(o, Y, d, q, s, k + (v - 0.5) * width * (1 - 0.7 * u)); };
    }

    /** Risco deitado de {@code r0} a {@code r1}, que pode girar: marca ou ponteiro do mostrador. */
    private static Geo.Form tick(double t, double r0, double r1, double width, double speed) {
        return (u, v, age, o) -> { double w = t + age * speed; Vec3 d = new Vec3(Math.cos(w), 0, Math.sin(w)); put(o, new Vec3(0, 0.10, 0), d, r0 + (r1 - r0) * u * Geo.ease((age + 1) / 5), Geo.side(d), (v - 0.5) * width); };
    }

    /** Aro que sobe do chão até {@code h}. */
    private static Geo.Form rise(double r, double from, double h, float ticks) {
        return (u, v, age, o) -> { double t = u * Math.PI * 2, y = from + (h - from) * Geo.ease(age / ticks), q = r - 0.2 * v; o[0] = Math.cos(t) * q; o[1] = y; o[2] = Math.sin(t) * q; };
    }

    /** Disco deitado no alto, aberto no miolo, com a borda irregular. */
    private static Geo.Form disc(double h, double r, float ticks) {
        return (u, v, age, o) -> { double t = u * Math.PI * 2, q = r * Geo.ease((age + 1) / ticks) * (0.3 + 0.7 * v) * (1 + 0.05 * Math.sin(t * 7)); o[0] = Math.cos(t) * q; o[1] = h + 0.14 * Math.sin(t * 5 + age * 0.1); o[2] = Math.sin(t) * q; };
    }

    /** Cortina que despenca do teto. */
    private static Geo.Form drop(double r, double h, float ticks) {
        return (u, v, age, o) -> { double t = u * Math.PI * 2, g = Geo.clamp(age / ticks), foot = h * (1 - g * g), y = foot + (h - foot) * v * (1 - 0.8 * Geo.smooth((age - ticks) / 4)); o[0] = Math.cos(t) * r; o[1] = Math.max(0.05, y); o[2] = Math.sin(t) * r; };
    }

    /** Lasca de chão que se levanta inclinada para fora. */
    private static Geo.Form spike(double t, double r, double h) {
        Vec3 d = new Vec3(Math.cos(t), 0, Math.sin(t)), s = Geo.side(d);
        return (u, v, age, o) -> { double g = Geo.ease(age / 4), w = 0.45 * (1 - u) * (v - 0.5) * 2; o[0] = d.x * (r + 0.5 * u * g) + s.x * w; o[1] = h * u * g; o[2] = d.z * (r + 0.5 * u * g) + s.z * w; };
    }

    private static void put(double[] o, Vec3 c, Vec3 a, double x, Vec3 b, double y) {
        o[0] = c.x + a.x * x + b.x * y;
        o[1] = c.y + a.y * x + b.y * y;
        o[2] = c.z + a.z * x + b.z * y;
    }
}
