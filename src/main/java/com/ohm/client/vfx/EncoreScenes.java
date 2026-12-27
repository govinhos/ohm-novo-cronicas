package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import com.ohm.combat.Arms;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import static com.ohm.client.vfx.Blades.dark;

/**
 * O segundo tempo do G (0.10.32, combat/Encore). Quatro fases: 0 o aro que se fecha no corpo de quem pode apertar de novo, 1 o preparo que anda com o corpo,
 * 2 o contato e 3 o que chega depois dele (a corda que responde, o corte que se abre, a represa que arrebenta). Cada arma tem uma forma só dela, com um corpo
 * escuro ou de matéria e uma borda clara; a borda é o alcance. No compasso ({@link #beat}) a forma ganha uma segunda borda, não mais brilho.
 */
final class EncoreScenes {
    private static final Vec3 O = Vec3.ZERO, Y = new Vec3(0, 0.07, 0), CHEST = new Vec3(0, 1.1, 0);
    private static final int WHITE = 0xFFFFFF, LIGHT = 0xFFF6E6, NIGHT = 0x2C2050, WATER = 0x9FC4C8, FOAM = 0xEAF6F2, EMBER = 0xFF9A4A, PAPER = 0xF2E8D0, BRASS = 0xE6D3A0;

    private EncoreScenes() {}

    /** quem, lugar xyz, frente xyz, fase, ticks, alcance, ato, outro lugar xyz. */
    static void mark(Vfx.Mark m) {
        var level = Minecraft.getInstance().level;
        Entity e = level == null ? null : level.getEntity(m.n(0));
        Arms.Profile arm = null;
        for (Arms.Profile a : Arms.ALL) if (a.id().equals(m.arm())) arm = a;
        if (arm == null) return;
        int phase = m.n(7), act = m.n(10) % 10;
        boolean beat = m.n(10) >= 10;
        float t = Math.max(1, m.v()[8]);
        double r = m.v()[9];
        Vec3 d = Geo.flat(m.at(4)), s = Geo.side(d), to = m.at(11).subtract(m.at(1));
        Stage c = Stage.at(m.at(1)).id(m.id());
        if (e == Minecraft.getInstance().player) c.rule();
        switch (phase) {
            case 0 -> { if (e != null) c.follow(e, O); cue(c, m, t); }
            case 1 -> { if (e != null) c.follow(e, O); ready(c, m, arm.art(), d, s, t, beat); }
            default -> {
                boolean late = phase == 3;
                switch (arm.art()) {
                    case RESSONANCIA -> { if (late) chord(c, m, m.at(4).normalize(), s, r, beat); else call(c, m, d, s, r); }
                    case ESTOCADA -> wheel(c, m, d, s, r, beat);
                    case MERGULHO -> undertow(c, m, d, s, to, beat);
                    case REVERBERACAO -> uproot(c, m, d, s, r, t, beat);
                    case REFRACAO -> lamp(c, m, d, s, r, t, beat);
                    case OUTRA_MARGEM -> { if (late) opens(c, m, d, s, r, beat); else cross(c, m, d, s, r, t); }
                    case LUZ_DE_GUARDA -> candle(c, m, d, s, r, t, m.v()[11], m.v()[12]);
                    case COMPORTA -> { if (late) burst(c, m, d, s, r, beat); else dam(c, m, d, s, r); }
                    case ANEL_MUDO -> harvest(c, m, d, s, r, m.n(8), beat);
                    case MOLDE_PARTIDO -> hammer(c, m, d, s, act, beat);
                    case FENDA -> tear(c, m, to, beat);
                    case PRISMA -> splinter(c, m, beat);
                    case ENTRELINHAS -> pull(c, m, r, beat);
                    case ABRIGO -> toll(c, m, r, beat);
                    default -> { }
                }
            }
        }
        c.play();
    }

    // ------------------------------------------------------------------ a hora de apertar
    /** Um aro fino se fecha nos pés; quando encosta, outro se abre e segura: é agora. */
    private static void cue(Stage c, Vfx.Mark m, float t) {
        c.sheet("onda", Mode.GLOW, m.edge(), t, 0.9f, 44, 1, 1, 0, Geo.ring(0.08, 1.9, 0.55, 0.05, t * 1.4f, 0));
        c.sheet("corte_luz", Mode.GLOW, LIGHT, 5, 0.8f, 36, 1, 1, t, Geo.ring(0.09, 0.50, 0.72, 0.10, 3, 0));
    }

    private static void ready(Stage c, Vfx.Mark m, Arms.Art art, Vec3 d, Vec3 s, float t, boolean beat) {
        switch (art) {
            case REVERBERACAO, COMPORTA -> c.sheet("coroa", Mode.BODY, Soil.dust(m.at(1)), t + 1, 0.8f, 36, 3, 4, 0, Geo.ring(0.05, 1.8, 0.7, 0.5, t, 0.35)).jet(Stage.chunks(m.at(1), 10).ring(1.1).speed(0.3f, 1).fall(-0.3f).over(t * 0.6f).life(t * 0.5f, t));
            case ENTRELINHAS -> c.jet(Stage.shards(PAPER, 0xCDBE9A, 10).from(CHEST.add(d.scale(0.5))).ball(0.8).swirl(4).over(t).fall(0).life(4, 8));
            case ABRIGO -> c.sheet("onda", Mode.GLOW, BRASS, t, 0.8f, 30, 1, 4, 0, Geo.gate(new Vec3(0, 2.0, 0).add(d.scale(0.4)), Geo.UP, 0.9, 0.2, 0.08, t));
            case FENDA -> c.sheet("corte_luz", Mode.GLOW, m.edge(), t, 0.8f, 20, 1, 1, 0, Geo.gate(CHEST.add(d.scale(0.8)), d, 0.6, 0.12, 0.08, t));
            default -> c.sheet("corte_luz", Mode.VEIL, m.core(), t + 1, 0.7f, 28, 1, 1, 0, Geo.helix(new Vec3(0, 0.35, 0), 1.2, 0.4, 0.9, 0.8, 0.12, t, 0));
        }
        if (beat) c.sheet("onda", Mode.GLOW, LIGHT, 7, 0.4f, 44, 1, 1, 0, Geo.ring(0.10, 0.5, 1.7, 0.06, 5, 0));
    }

    // ------------------------------------------------------------------ lâminas
    /** Espada: um corte descendente que bate como um diapasão. */
    private static void call(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r) {
        Vec3 fall = Geo.UP.add(s.scale(0.25)).normalize();
        c.sheet("lua_sombra", Mode.VOID, dark(m.dust()), 11, 0.45f, 36, 4, 1, 0, Geo.arc(CHEST, d, fall, r * 0.8, 0.9, 1.5, -0.7, 2, 0.1)).sheet("corte_luz", Mode.GLOW, m.edge(), 9, 0.4f, 36, 1, 1, 0, Geo.arc(CHEST, d, fall, r * 0.82, 0.14, 1.5, -0.7, 2, 0));
        c.jet(Stage.sparks(m.edge(), m.core(), 8).from(d.scale(r * 0.7).add(0, 0.4, 0)).cone(d, 35, 0.1));
    }

    /** E a corda que o primeiro corte deixou no ar vibra inteira, de ponta a ponta, onde ficou. */
    private static void chord(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r, boolean beat) {
        Vec3 b = d.scale(r);
        c.sheet("lua_sombra", Mode.VOID, NIGHT, 14, 0.4f, 40, 3, 1, 0, Geo.blade(O, d, Geo.UP, r, 1.3, 2));
        for (int h = -1; h <= 1; h++) c.sheet("corte_luz", Mode.GLOW, h == 0 ? LIGHT : m.edge(), 16 - 3 * Math.abs(h), 0.4f, 56, 1, 1, 0.6f * Math.abs(h), Geo.cord(new Vec3(0, 0.16 * h, 0), b.add(0, 0.16 * h, 0), h == 0 ? 0.09 : 0.05, 1, 0, 0.30 - 0.08 * Math.abs(h)));
        for (int i = 1; i <= 3; i++) c.sheet("onda", Mode.VEIL, m.core(), 9, 0.3f, 28, 1, 4, i, Geo.gate(d.scale(r * i / 3.5), d, 0.2, beat ? 1.15 : 0.9, 0.08, 4));
        c.jet(Stage.shards(m.edge(), m.core(), beat ? 18 : 10).from(d.scale(r * 0.5)).ball(r * 0.35).speed(0.4f, 1.6f));
    }

    /** Dentes: a água que ele abriu na ida volta por dentro do mesmo sulco. */
    private static void undertow(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, Vec3 from, boolean beat) {
        double len = Math.max(1.2, from.length());
        Vec3 a = new Vec3(from.x, 0, from.z), mid = a.scale(0.5).add(0, 0.7, 0);
        c.sheet("agua", Mode.BODY, WATER, 16, 0.45f, 32, 4, 3, 0, Geo.lane(a.add(Y), d, len + 0.8, 1.3, 4, 0)).sheet("corte_luz", Mode.GLOW, FOAM, 13, 0.4f, 32, 1, 1, 0, Geo.lane(a.add(Y), d, len + 1.0, 0.18, 3, 0.03));
        for (int h = -1; h <= 1; h += 2) {
            c.sheet("agua", Mode.VEIL, WATER, 14, 0.4f, 26, 3, 3, 1, Geo.wall(a.add(s.scale(0.5 * h)), d, len + 0.4, 0.8, 4, 0.7 * h, h + 6));
            c.sheet("lua_corpo", Mode.GLOW, h < 0 ? m.core() : m.edge(), 10, 0.4f, 34, 3, 1, 0, Geo.arc(mid, d, s.scale(h).add(0, 0.2, 0).normalize(), 1.7, 0.45, -2.2, 0.9, 3, 0.15 * h));
        }
        c.jet(Stage.motes(FOAM, WATER, beat ? 24 : 14).from(mid).ball(0.9).speed(1, 4).fall(0.9f));
    }

    /** Horizonte: só um fio reto no caminho dele. O corte ainda não aconteceu. */
    private static void cross(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r, float t) {
        Vec3 a = new Vec3(0, 1.0, 0);
        c.sheet("corte_luz", Mode.GLOW, LIGHT, t + 3, 0.85f, 30, 1, 1, 0, Geo.blade(a, d, Geo.UP, r, 0.05, 2)).sheet("lua_sombra", Mode.VOID, NIGHT, t + 2, 0.6f, 30, 3, 1, 0, Geo.blade(a, d, s, r, 0.9, 2)).sheet("dobra", Mode.WARP, WHITE, t, 0.6f, 24, 3, 2, 0, Geo.blade(a, d, Geo.UP, r, 1.5, 2));
        c.jet(Stage.smoke(Soil.dust(m.at(1)), m.dust(), 5).cone(d.scale(-1), 25, 0.2));
    }

    /** E então ele se abre em cada um que foi atravessado: noite por dentro, uma linha clara por fora. */
    private static void opens(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r, boolean beat) {
        Vec3 up = Geo.UP.add(s.scale(0.7)).normalize(), other = Geo.UP.subtract(s.scale(0.7)).normalize();
        c.sheet("lua_sombra", Mode.VOID, NIGHT, 13, 0.45f, 26, 4, 1, 0, Geo.blade(up.scale(-r), up, d, r * 2, 0.9, 2)).sheet("corte_luz", Mode.GLOW, LIGHT, 11, 0.4f, 26, 1, 1, 0, Geo.blade(up.scale(-r * 1.1), up, d, r * 2.2, 0.16, 1.5f));
        if (beat) c.sheet("corte_luz", Mode.GLOW, m.core(), 11, 0.4f, 26, 1, 1, 1.5f, Geo.blade(other.scale(-r), other, d, r * 2, 0.14, 1.5f));
        c.jet(Stage.shards(m.edge(), NIGHT, 12).ball(0.3).speed(1.5f, 4));
    }

    /** Vigília: a vela inteira vira uma lua deitada que anda; o tamanho dela é a luz que esperou. */
    private static void candle(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r, float t, double half, double light) {
        Vec3 a = new Vec3(0, 1.0, 0);
        c.sheet("lua_sombra", Mode.VOID, dark(m.dust()), t + 6, 0.5f, 34, 4, 1, 0.5f, sail(a, d, s, half, 0.9, r, t)).sheet("lua_corpo", Mode.GLOW, m.core(), t + 5, 0.6f, 34, 4, 1, 0, sail(a, d, s, half, 0.55, r, t)).sheet("corte_luz", Mode.GLOW, LIGHT, t + 5, 0.6f, 34, 1, 1, 0, sail(a, d, s, half * 1.04, 0.13, r, t));
        if (light >= 0.95) for (int h = -1; h <= 1; h += 2) c.sheet("chama", Mode.GLOW, m.edge(), t + 4, 0.5f, 24, 3, 2, 1, Geo.wall(s.scale(half * 0.8 * h), d, r, 0.7, t, 0.2 * h, h + 4));
        c.jet(Stage.motes(LIGHT, m.core(), (float) (10 + 16 * light)).from(a.add(d.scale(r * 0.5))).ball(r * 0.4).fall(-0.3f)).light(m.core(), (int) (5 + 4 * light), 6, (int) t + 2);
    }

    /** Meia-lua em pé de lado, com a barriga para a frente, que avança {@code far} em {@code ticks}. */
    private static Geo.Form sail(Vec3 a, Vec3 d, Vec3 s, double half, double width, double far, float ticks) {
        return (u, v, age, o) -> {
            double w = (u - 0.5) * Math.PI * 0.95, z = 0.4 + far * Geo.clamp(age / ticks), thin = Math.cos(w), q = z + half * 0.55 * Math.cos(w) - (1 - v) * width * thin, x = Math.sin(w) * half;
            o[0] = a.x + d.x * q + s.x * x;
            o[1] = a.y + 0.25 * Math.sin(w) + (v - 0.5) * 0.12;
            o[2] = a.z + d.z * q + s.z * x;
        };
    }

    // ------------------------------------------------------------------ hastes
    /** Lança: a haste ceifa o chão; o pó levanta atrás dela, nunca à frente. */
    private static void wheel(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r, boolean beat) {
        int dust = Soil.dust(m.at(1));
        Vec3 low = new Vec3(0, 0.3, 0);
        c.sheet("corte_luz", Mode.GLOW, m.edge(), 10, 0.4f, 60, 1, 1, 0, Geo.arc(low, d, s, r, 0.16, 1.75, -1.75, 4, 0)).sheet("lua_corpo", Mode.VEIL, m.core(), 10, 0.35f, 60, 3, 1, 0, Geo.arc(low, d, s, r, 1.1, 1.75, -1.75, 4, 0.1))
                .sheet("coroa", Mode.BODY, dust, 15, 0.4f, 60, 3, 5, 1, Geo.arc(low.add(0, -0.15, 0), d, s, r * 0.95, 0.8, 1.75, -1.75, 5, 0.6));
        if (beat) c.sheet("corte_luz", Mode.GLOW, LIGHT, 9, 0.4f, 60, 1, 1, 2, Geo.arc(low.add(0, 0.3, 0), d, s, r * 0.8, 0.08, 1.75, -1.75, 4, 0));
        c.jet(Stage.smoke(dust, m.dust(), 8).ring(r * 0.7).speed(0.8f, 2)).jet(Stage.chunks(m.at(1), 8).ring(r * 0.8).speed(1.5f, 3.5f));
    }

    /** Farol: o facho varre como o de um farol de verdade, e o vidro deixa três cores atrasadas atrás dele. */
    private static void lamp(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r, float t, boolean beat) {
        Vec3 a = new Vec3(0, 1.25, 0);
        int[] glass = {0x9FD8E8, 0xF2D69A, 0xC9A8F0};
        c.sheet("lua_corpo", Mode.GLOW, LIGHT, t + 3, 0.7f, 26, 3, 1, 0, turning(a, d, s, r, 0.5, t, 0)).sheet("corte_luz", Mode.GLOW, WHITE, t + 3, 0.7f, 26, 1, 1, 0, turning(a, d, s, r, 0.14, t, 0));
        for (int i = 0; i < 3; i++) c.sheet("lua_corpo", Mode.VEIL, glass[i], t + 6, 0.5f, 26, 2, 1, 1.2f * (i + 1), turning(a, d, s, r * (0.96 - 0.05 * i), 0.7, t, 0));
        c.sheet("corte_luz", Mode.GLOW, m.edge(), t + 6, 0.5f, 50, 1, 1, 0, Geo.arc(new Vec3(0, 0.12, 0), d, s, r, 0.10, 0.96, -0.96, t * 1.6f, 0)); // no chão, a borda do que ele alcança
        if (beat) c.sheet("corte_luz", Mode.GLOW, LIGHT, t + 5, 0.5f, 50, 1, 1, 2, Geo.arc(new Vec3(0, 0.12, 0), d, s, r * 0.7, 0.06, 0.96, -0.96, t * 1.6f, 0));
        c.jet(Stage.motes(LIGHT, glass[1], 16).from(a.add(d.scale(r * 0.6))).ball(r * 0.5).over(t).speed(0.1f, 0.5f)).light(m.core(), 8, 7, (int) t + 2);
    }

    /** Facho que gira de +55° a −55° no plano deitado: em pé, para ser visto de qualquer lado. */
    private static Geo.Form turning(Vec3 a, Vec3 d, Vec3 s, double len, double width, float ticks, double late) {
        return (u, v, age, o) -> {
            double w = 0.96 - 1.92 * Geo.clamp((age - late) / ticks), z = 0.5 + (len - 0.5) * u, x = d.x * Math.cos(w) + s.x * Math.sin(w), y = d.z * Math.cos(w) + s.z * Math.sin(w), q = (v - 0.5) * width * (0.35 + 0.65 * u);
            o[0] = a.x + x * z;
            o[1] = a.y + q - 0.12 * u;
            o[2] = a.z + y * z;
        };
    }

    // ------------------------------------------------------------------ colossais
    /** Marreta: o piso se rasga em linha, placa por placa, e cada placa se ergue quando a fenda passa. */
    private static void uproot(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r, float t, boolean beat) {
        int dust = Soil.dust(m.at(1));
        c.sheet("rachadura", Mode.VOID, 0x1C1512, 34, 0.7f, 40, 3, 3, 0, Geo.lane(Y, d, r + 0.6, 1.2, t, 0)).sheet("corte_luz", Mode.GLOW, m.edge(), 16, 0.4f, 40, 1, 1, 0, Geo.lane(Y, d, r + 0.6, 0.2, t, 0.03));
        for (int i = 0; i <= (int) r; i++) for (int h = -1; h <= 1; h += 2) { // as placas dizem até onde vai e a largura que fere
            Vec3 at = d.scale(i + 0.3).add(s.scale(0.75 * h)), up = Geo.UP.add(s.scale(0.6 * h)).add(d.scale(0.25)).normalize();
            c.sheet("lasca", Mode.BODY, (i + h & 1) == 0 ? dust : dark(dust) + 0x202020, 20, 0.6f, 10, 2, 1, i, Geo.blade(at.subtract(0, 0.2, 0), up, d, 1.1 + 0.35 * Geo.rnd(m.id(), i * 2 + h), 0.8, 2));
        }
        for (int i = 0; i <= (int) r; i += 2) c.jet(Stage.chunks(m.at(1), 7).from(d.scale(i + 0.5)).cone(Geo.UP, 35, 0.6).delay(i).speed(3, 7)).jet(Stage.smoke(dust, m.dust(), 4).from(d.scale(i + 0.5)).ball(0.5).delay(i));
        if (beat) c.sheet("pressao", Mode.VEIL, m.core(), 12, 0.4f, 36, 3, 3, 0, Geo.tube(O, 0.6, 1.5, 2.2, 5, 0.5));
    }

    /** Costela: um muro de água da largura do corpo inteiro, empurrado de uma vez. */
    private static void dam(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r) {
        c.sheet("agua", Mode.BODY, WATER, 14, 0.5f, 30, 6, 3, 0, front(d, s, 1.6, 2.1, r, 5, 0)).sheet("agua", Mode.GLOW, FOAM, 12, 0.45f, 30, 3, 4, 0, front(d, s, 1.6, 0.35, r + 0.1, 5, 1.9)).sheet("dobra", Mode.WARP, WHITE, 10, 0.4f, 24, 4, 2, 0, front(d, s, 1.9, 2.4, r + 0.3, 5, 0));
        for (int h = -1; h <= 1; h += 2) c.sheet("corte_luz", Mode.GLOW, FOAM, 14, 0.5f, 26, 1, 1, 0, Geo.lane(s.scale(1.6 * h).add(Y), d, r, 0.12, 5, 0.02));
        c.jet(Stage.motes(FOAM, WATER, 24).from(d.scale(r * 0.7).add(0, 0.8, 0)).ball(1.3).speed(1, 4).fall(1)).jet(Stage.chunks(m.at(1), 8).from(d).cone(d.add(0, 0.6, 0).normalize(), 40, 1));
    }

    /** Parede atravessada no caminho, que avança {@code far}: a crista se dobra para a frente. */
    private static Geo.Form front(Vec3 d, Vec3 s, double half, double h, double far, float ticks, double base) {
        return (u, v, age, o) -> {
            double x = (u * 2 - 1) * half, z = 0.5 + (far - 0.5) * Geo.ease(age / ticks) - 0.25 * (u * 2 - 1) * (u * 2 - 1), sink = 1 - 0.7 * Geo.smooth((age - ticks) / 9.0), lean = 0.5 * v * v;
            o[0] = d.x * (z + lean) + s.x * x;
            o[1] = (base + h * v * (0.85 + 0.15 * Math.sin(u * 11 + age * 0.4))) * sink;
            o[2] = d.z * (z + lean) + s.z * x;
        };
    }

    /** A água não tem mais para onde ir: arrebenta para os lados e para cima, colada em quem parou. */
    private static void burst(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r, boolean beat) {
        Vec3 back = d.scale(0.4);
        c.sheet("agua", Mode.BODY, WATER, 14, 0.4f, 34, 4, 4, 0, Geo.gate(back, d, 0.3, r * 1.7, r * 1.1, 4)).sheet("onda", Mode.GLOW, FOAM, 10, 0.35f, 36, 1, 4, 0, Geo.gate(back, d, 0.3, r * 1.8, 0.14, 4));
        if (beat) c.sheet("onda", Mode.GLOW, m.edge(), 10, 0.35f, 36, 1, 4, 2, Geo.gate(back, d, 0.2, r * 1.3, 0.10, 4));
        c.jet(Stage.motes(FOAM, WATER, 26).ball(0.4).speed(3, 7).fall(1.4f));
    }

    /** Lua: a foice fecha de cima, e as luas pequenas de quem foi recolhido caem junto com ela. */
    private static void harvest(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r, int n, boolean beat) {
        Vec3 up = Geo.UP;
        c.sheet("lua_sombra", Mode.VOID, dark(m.dust()), 15, 0.45f, 46, 5, 1, 0, Geo.arc(CHEST.add(0, 0.2, 0), d, up, r * 0.95, 1.5, 2.3, -0.8, 3, 0.1)).sheet("lua_corpo", Mode.GLOW, m.core(), 12, 0.4f, 46, 4, 1, 0, Geo.arc(CHEST.add(0, 0.2, 0), d, up, r * 0.95, 0.8, 2.3, -0.8, 3, 0.2))
                .sheet("corte_luz", Mode.GLOW, LIGHT, 12, 0.4f, 46, 1, 1, 0, Geo.arc(CHEST.add(0, 0.2, 0), d, up, r, 0.13, 2.3, -0.8, 3, 0));
        for (int i = 0; i < n; i++) { double w = (i - (n - 1) / 2.0) * 0.8; c.sheet("corte_cobre", Mode.GLOW, m.edge(), 13, 0.4f, 26, 2, 1, 1 + i, Geo.blade(d.scale(r * 0.65).add(s.scale(w)).add(0, 2.2, 0), new Vec3(0, -1, 0), s, 2.1, 0.5, 3)); }
        c.sheet("rachadura", Mode.VOID, 0x1C1512, 24, 0.6f, 24, 2, 1, 2, Geo.lane(Y.add(d.scale(0.8)), d, r - 0.8, 0.6, 3, 0));
        if (beat) c.sheet("corte_luz", Mode.GLOW, m.edge(), 11, 0.4f, 46, 1, 1, 2, Geo.arc(CHEST.add(0, 0.2, 0), d, up, r * 0.75, 0.08, 2.3, -0.8, 3, 0));
        c.jet(Stage.sparks(m.edge(), m.core(), 10 + 6 * n).from(d.scale(r * 0.7).add(0, 0.2, 0)).cone(Geo.UP, 50, 0.3)).jet(Stage.chunks(m.at(1), 8).from(d.scale(r * 0.7)).cone(Geo.UP, 40, 0.3));
    }

    /** Punhos: a mesma marca, mais quente a cada batida; na terceira a bigorna aparece embaixo. */
    private static void hammer(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, int act, boolean beat) {
        Vec3 g = d.scale(1.35).add(0, act == 2 ? 0.7 : 1.15, 0), way = act == 2 ? new Vec3(0, -1, 0) : d;
        int hot = act == 0 ? 0xC85A3A : act == 1 ? EMBER : 0xFFE2B0;
        c.sheet("corte_peso", Mode.BODY, m.dust(), 9, 0.4f, 26, 3, 1, 0, Geo.gate(g, way, 0.1, 0.55 + 0.35 * act, 0.4, 3)).sheet("onda", Mode.GLOW, hot, 9 + 3 * act, 0.4f, 34, 1, 3, 0, Geo.gate(g, way, 0.15, 0.7 + 0.4 * act, 0.10 + 0.04 * act, 3));
        if (beat) c.sheet("onda", Mode.GLOW, LIGHT, 8, 0.35f, 34, 1, 3, 1.5f, Geo.gate(g, way, 0.1, 0.45 + 0.3 * act, 0.06, 3));
        if (act == 2) {
            c.sheet("rachadura", Mode.GLOW, EMBER, 20, 0.5f, 30, 2, 5, 0, Geo.ring(0.05, 0.3, 1.9, 0.9, 4, 0)).sheet("pressao", Mode.VEIL, hot, 11, 0.35f, 30, 3, 3, 0, Geo.tube(d.scale(1.35), 0.4, 1.2, 1.9, 4, 0.5));
            c.jet(Stage.chunks(m.at(1), 12).from(d.scale(1.35)).cone(Geo.UP, 45, 0.4)).light(EMBER, 8, 5, 6);
        }
        c.jet(Stage.sparks(hot, EMBER, 8 + 9 * act).from(g).cone(act == 2 ? Geo.UP : d, act == 2 ? 65 : 40, 0.15));
    }

    // ------------------------------------------------------------------ arco e instrumentos
    /** Arco: a flecha refaz o caminho até a mão e leva a fenda com ela. */
    private static void tear(Stage c, Vfx.Mark m, Vec3 to, boolean beat) {
        Vec3 d = to.normalize(), s = Geo.side(d);
        double len = to.length();
        c.sheet("rachadura", Mode.VOID, NIGHT, 14, 0.5f, 40, 2, 3, 0, Geo.blade(O, d, Geo.UP, len, 0.5, 4)).sheet("corte_luz", Mode.GLOW, LIGHT, 11, 0.4f, 40, 1, 1, 0, Geo.blade(O, d, s, len, 0.12, 4)).sheet("onda", Mode.GLOW, m.edge(), 10, 0.35f, 30, 1, 4, 0, Geo.gate(O, d, 0.15, 0.9, 0.12, 4));
        if (beat) c.sheet("onda", Mode.GLOW, LIGHT, 10, 0.35f, 30, 1, 4, 2, Geo.gate(O, d, 0.1, 0.6, 0.06, 4));
        c.jet(Stage.shards(m.edge(), m.dust(), 14).cone(d, 28, 0.2));
    }

    /** Cajado: o cristal no fim do feixe fica cheio de faces e quebra; os raios são do próprio feitiço. */
    private static void splinter(Stage c, Vfx.Mark m, boolean beat) {
        int[] glass = {0x9FD8E8, 0xF2D69A, 0xC9A8F0};
        for (int i = 0; i < 6; i++) { double w = i * Math.PI / 3; Vec3 g = new Vec3(Math.cos(w), 0.35 * (i % 2 == 0 ? 1 : -1), Math.sin(w)).normalize(); c.sheet("lasca", i % 2 == 0 ? Mode.GLOW : Mode.VEIL, glass[i % 3], 14, 0.5f, 12, 2, 1, 0, Geo.blade(g.scale(0.15), g, Geo.side(g), beat ? 1.3 : 1.0, 0.35, 3)); }
        c.sheet("onda", Mode.GLOW, LIGHT, 8, 0.3f, 32, 1, 4, 0, Geo.dome(O, 0.2, 0.9, 4, -1.5, 1.5)).jet(Stage.shards(LIGHT, glass[0], 20).ball(0.2).speed(3, 7)).light(glass[0], 6, 5, 6);
    }

    /** Grimório: linhas de texto no chão, puxadas para o meio como um pano por um ralo. */
    private static void pull(Stage c, Vfx.Mark m, double r, boolean beat) {
        for (int i = 0; i < 6; i++) c.sheet("corte_luz", i % 2 == 0 ? Mode.BODY : Mode.GLOW, i % 2 == 0 ? 0x4A3A56 : PAPER, 14, 0.5f, 34, 1, 1, 0.4f * i, Geo.helix(new Vec3(0, 0.10, 0), r, 0.4, 0.25, 0.45, 0.22, 9, i * Math.PI / 3));
        c.sheet("onda", Mode.GLOW, PAPER, 12, 0.5f, 52, 1, 1, 0, Geo.ring(0.08, r, 0.6, 0.12, 9, 0));
        if (beat) c.sheet("onda", Mode.GLOW, LIGHT, 12, 0.5f, 52, 1, 1, 2, Geo.ring(0.09, r * 0.8, 0.5, 0.06, 8, 0));
        c.jet(Stage.shards(PAPER, 0xCDBE9A, 22).ring(r * 0.8).speed(0.2f, 0.8f).swirl(3).fall(-0.05f));
    }

    /** Lanterna: a cúpula inteira sai do lugar e vai até a borda, com o bronze soando em aros. */
    private static void toll(Stage c, Vfx.Mark m, double r, boolean beat) {
        c.sheet("pressao", Mode.VEIL, BRASS, 15, 0.4f, 44, 5, 4, 0, Geo.dome(O, r * 0.6, r, 6, 0.05, 1.3)).sheet("onda", Mode.GLOW, BRASS, 14, 0.45f, 52, 1, 1, 0, Geo.ring(0.08, r * 0.5, r, 0.18, 6, 0.1)).sheet("dobra", Mode.WARP, WHITE, 12, 0.4f, 44, 3, 3, 0, Geo.ring(0.4, r * 0.4, r, 0.9, 6, 0.8));
        for (int i = 1; i <= 2; i++) c.sheet("onda", Mode.GLOW, i == 1 ? LIGHT : m.edge(), 12, 0.4f, 48, 1, 1, 2.5f * i, Geo.ring(0.7 * i, 0.4, r * (1 - 0.2 * i), 0.07, 7, 0));
        if (beat) c.sheet("corte_luz", Mode.GLOW, LIGHT, 13, 0.4f, 52, 1, 1, 3, Geo.ring(0.09, r * 0.5, r * 0.97, 0.07, 6, 0));
        c.jet(Stage.motes(BRASS, LIGHT, 22).ring(r * 0.7).speed(0.5f, 2).fall(-0.2f));
    }
}
