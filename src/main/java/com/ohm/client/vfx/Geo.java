package com.ohm.client.vfx;

import net.minecraft.world.phys.Vec3;

/**
 * Formas em três dimensões, medidas em blocos a partir do lugar da cena. {@code u} corre pelo gesto (0 cauda, 1 cabeça ou a volta inteira),
 * {@code v} pela largura (1 é o fio), {@code age} em ticks. Toda medida que o servidor manda entra aqui sem enfeite: a borda desenhada é a
 * borda que fere.
 */
final class Geo {
    @FunctionalInterface
    interface Form { void at(double u, double v, float age, double[] out); }

    static final Vec3 UP = new Vec3(0, 1, 0);

    private Geo() {}

    static double clamp(double x) { return x < 0 ? 0 : x > 1 ? 1 : x; }
    /** Sai rápido e assenta. */
    static double ease(double x) { x = 1 - clamp(x); return 1 - x * x * x; }
    static double smooth(double x) { x = clamp(x); return x * x * (3 - 2 * x); }
    static Vec3 flat(Vec3 d) { Vec3 f = new Vec3(d.x, 0, d.z); return f.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : f.normalize(); }
    static Vec3 side(Vec3 d) { Vec3 s = d.cross(UP); return s.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : s.normalize(); }
    static double rnd(int seed, int i) { long h = (seed * 73856093L) ^ (i * 19349663L); h ^= h >>> 13; h *= 0x5bd1e995L; h ^= h >>> 15; return (h & 0xFFFF) / 65536.0; }
    private static void put(double[] o, Vec3 c, Vec3 a, double x, Vec3 b, double y, Vec3 n, double z) {
        o[0] = c.x + a.x * x + b.x * y + n.x * z;
        o[1] = c.y + a.y * x + b.y * y + n.y * z;
        o[2] = c.z + a.z * x + b.z * y + n.z * z;
    }

    /**
     * Meia-lua num plano qualquer: gira de {@code from} a {@code to} (radianos, 0 = {@code front}), abrindo em {@code ticks}. A largura afina
     * nas pontas e {@code bend} arqueia a lâmina para fora do plano.
     */
    static Form arc(Vec3 c, Vec3 front, Vec3 right, double r, double width, double from, double to, float ticks, double bend) {
        Vec3 n = front.cross(right).normalize();
        return (u, v, age, o) -> {
            double head = ease(age / ticks), t = from + (to - from) * head * u;
            double thin = Math.sin(Math.PI * clamp(0.06 + 0.88 * u)), q = r - width * (1 - v) * thin;
            put(o, c, front, Math.cos(t) * q, right, Math.sin(t) * q, n, bend * Math.sin(Math.PI * u) * (1 - v));
        };
    }

    /** Aro deitado que cresce de {@code r0} a {@code r1} em {@code ticks}; {@code lift} ergue a borda, como água empurrada. */
    static Form ring(double y, double r0, double r1, double width, float ticks, double lift) {
        return (u, v, age, o) -> {
            double g = ease(age / ticks), r = r0 + (r1 - r0) * g, w = Math.min(width, r), t = u * Math.PI * 2, q = r - w * (1 - v);
            o[0] = Math.cos(t) * q;
            o[1] = y + lift * v * v * Math.sin(Math.PI * clamp(0.15 + 0.85 * g));
            o[2] = Math.sin(t) * q;
        };
    }

    /** Aro deitado que corre sempre na mesma velocidade, em blocos por tick: a borda de uma sala que muda. */
    static Form sweep(double y, double speed, double width, double lift) {
        return (u, v, age, o) -> {
            double r = Math.max(0.2, age * speed), q = r - Math.min(width, r) * (1 - v), t = u * Math.PI * 2;
            o[0] = Math.cos(t) * q;
            o[1] = y + lift * v * v;
            o[2] = Math.sin(t) * q;
        };
    }

    /** Aro em pé, virado para {@code d}. */
    static Form gate(Vec3 c, Vec3 d, double r0, double r1, double width, float ticks) {
        Vec3 s = side(d), n = s.cross(d).normalize();
        return (u, v, age, o) -> { double r = r0 + (r1 - r0) * ease(age / ticks), q = r - Math.min(width, r) * (1 - v), t = u * Math.PI * 2; put(o, c, s, Math.cos(t) * q, n, Math.sin(t) * q, d, 0); };
    }

    /** Placa deitada, para marcas no chão. */
    static Form ground(Vec3 c, Vec3 d, double half, float ticks) {
        Vec3 s = side(d);
        return (u, v, age, o) -> { double r = half * ease((age + 1) / ticks); put(o, c, s, (u * 2 - 1) * r, d, (v * 2 - 1) * r, UP, 0); };
    }

    /** Sulco ou faixa no chão, de {@code a} na direção {@code d}: nasce atrás e corre para a frente. */
    static Form lane(Vec3 a, Vec3 d, double len, double width, float ticks, double y) {
        Vec3 s = side(d);
        return (u, v, age, o) -> { double g = ease(age / ticks); put(o, a, d, len * u * g, s, (v - 0.5) * width * (0.55 + 0.45 * Math.sin(Math.PI * clamp(u + 0.1))), UP, y); };
    }

    /** Parede que corre pelo caminho: base no chão, altura {@code h}, com crista rasgada. */
    static Form wall(Vec3 a, Vec3 d, double len, double h, float ticks, double off, int seed) {
        Vec3 s = side(d);
        return (u, v, age, o) -> {
            double g = ease(age / ticks), fall = 1 - 0.6 * smooth((age - ticks) / 14.0), top = h * (0.55 + 0.45 * Math.sin(u * 17 + seed)) * Math.sin(Math.PI * clamp(0.1 + 0.85 * u)) * fall;
            put(o, a, d, len * u * g, s, off * (0.3 + v) + 0.12 * Math.sin(u * 9 + seed + age * 0.2), UP, v * top);
        };
    }

    /** Lâmina reta em pé ou inclinada, que avança {@code len} blocos: miolo largo, pontas finas. */
    static Form blade(Vec3 a, Vec3 d, Vec3 across, double len, double width, float ticks) {
        return (u, v, age, o) -> { double g = ease(age / ticks); put(o, a, d, len * u * g, across, (v - 0.5) * width * Math.sin(Math.PI * clamp(0.04 + 0.92 * u)), UP, 0); };
    }

    /** Coluna aberta em cima e embaixo, torcida. */
    static Form tube(Vec3 c, double r0, double r1, double h, float ticks, double twist) {
        return (u, v, age, o) -> {
            double g = ease(age / ticks), r = r0 + (r1 - r0) * v, t = u * Math.PI * 2 + twist * v + age * 0.05 * Math.signum(twist);
            o[0] = c.x + Math.cos(t) * r;
            o[1] = c.y + h * v * g;
            o[2] = c.z + Math.sin(t) * r;
        };
    }

    /** Coluna que desce de {@code h} até o chão, abrindo de {@code r1} em cima para {@code r0} embaixo quando encosta. */
    static Form fall(double r0, double r1, double h, float ticks, double twist) {
        return (u, v, age, o) -> {
            double g = clamp(age / ticks), foot = h * (1 - g * g), top = h * (1 - 0.75 * smooth((age - ticks) / 5)), y = Math.max(foot, 0.04), r = r1 + (r0 - r1) * (1 - v) * g, t = u * Math.PI * 2 + twist * v;
            o[0] = Math.cos(t) * r;
            o[1] = y + Math.max(0, top - y) * v;
            o[2] = Math.sin(t) * r;
        };
    }

    /** Fita em espiral que sobe em volta do eixo. */
    static Form helix(Vec3 c, double r0, double r1, double h, double turns, double width, float ticks, double phase) {
        return (u, v, age, o) -> {
            double g = ease(age / ticks), k = u * g, r = r0 + (r1 - r0) * k, t = phase + k * turns * Math.PI * 2 + age * 0.06;
            o[0] = c.x + Math.cos(t) * r;
            o[1] = c.y + h * k + (v - 0.5) * width * Math.sin(Math.PI * clamp(0.08 + 0.9 * u));
            o[2] = c.z + Math.sin(t) * r;
        };
    }

    /** Casca de esfera, da linha do chão ao topo. {@code r1 < r0} fecha sobre o centro. */
    static Form dome(Vec3 c, double r0, double r1, float ticks, double low, double high) {
        return (u, v, age, o) -> {
            double r = r0 + (r1 - r0) * ease(age / ticks), t = u * Math.PI * 2, e = low + (high - low) * (1 - v);
            o[0] = c.x + Math.cos(t) * Math.cos(e) * r;
            o[1] = c.y + Math.sin(e) * r;
            o[2] = c.z + Math.sin(t) * Math.cos(e) * r;
        };
    }

    /** Corda entre dois pontos, com barriga e ondas que correm. */
    static Form cord(Vec3 a, Vec3 b, double width, float ticks, double sag, double wave) {
        Vec3 d = b.subtract(a), s = side(d);
        return (u, v, age, o) -> { double g = ease(age / ticks), k = u * g, x = Math.sin(Math.PI * k); put(o, a, d, k, s, wave * Math.sin(k * 11 - age * 0.5) * x + (v - 0.5) * width * 0.4, UP, sag * x + (v - 0.5) * width); };
    }
}
