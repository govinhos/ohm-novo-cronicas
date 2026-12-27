package com.ohm.client.render;

import com.ohm.combat.WeaponFx;
import com.ohm.compat.EpicFightPose;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * 0.10.4 (doc 026): formas de contato, técnica, arco e Aethr, uma por {@link WeaponFx}. As medidas chegam do servidor e são as
 * que ele usou para ferir; aqui só muda a matéria. Tudo é fino, rente ao chão ou curto: nada cobre a visão nem pisca.
 */
final class WeaponShapes {
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final int IVORY = 0xF8F0DE, VIOLET = 0xB79AF0, BRASS = 0xE6D3A0, STONE = 0x9A8E80, DARK = 0x1C1610;

    private WeaponShapes() {}

    static int life(WeaponMarks.Fx f) {
        if (f.kind == WeaponFx.CLASH) return 8;
        if (f.kind >= WeaponFx.ART) return 0; // só existe no Photon; a malha já mostra a área pela forma de cada técnica
        if (f.kind > WeaponFx.FLY && f.kind != WeaponFx.REPLY) return PowerShapes.life(f);
        return switch (f.kind) {
            case WeaponFx.HIT -> f.look.great() ? 16 : 9;
            case WeaponFx.REPLY -> f.v[6] == 2 ? 18 : 10;
            case WeaponFx.CUT -> 13;
            case WeaponFx.SLAM -> (int) f.v[5] + 5;
            case WeaponFx.THRUST, WeaponFx.SHOT, WeaponFx.STEP -> 9;
            case WeaponFx.RAY, WeaponFx.PRESS, WeaponFx.CONE, WeaponFx.CROSS -> 11;
            case WeaponFx.ARC -> (int) (f.v[8] + f.v[9]) + 6;
            case WeaponFx.CIRCLE -> (int) f.v[4];
            case WeaponFx.GUARD -> (int) f.v[1];
            case WeaponFx.BAND -> (int) f.v[8];
            case WeaponFx.RING -> 18;
            case WeaponFx.DOME, WeaponFx.ANCHOR -> (int) f.v[4];
            case WeaponFx.RIVET -> f.v[1] > 0 ? (int) f.v[1] : 9;
            case WeaponFx.AXIS -> (int) f.v[5];
            case WeaponFx.WEIGHT -> (int) f.v[2];
            case WeaponFx.DRAW -> 4;
            case WeaponFx.FLY -> (int) f.v[7];
            default -> 12;
        };
    }

    static void draw(Telegraph.Pen pen, WeaponMarks.Fx f, float age, float pt) {
        WeaponLook l = f.look;
        switch (f.kind) {
            case WeaponFx.HIT -> { hit(pen, f, l, age); if (l.great()) mass(pen, f, l, age); }
            case WeaponFx.REPLY -> reply(pen, f, age);
            case WeaponFx.CLASH -> Clashes.draw(pen, f, age);
            case WeaponFx.CUT -> cut(pen, f, l, age);
            case WeaponFx.SLAM -> slam(pen, f, l, age);
            case WeaponFx.ECHO -> echo(pen, f, l, age);
            case WeaponFx.THRUST -> thrust(pen, f, l, age);
            case WeaponFx.RAY -> ray(pen, f, l, age);
            case WeaponFx.ARC -> shore(pen, f, l, age);
            case WeaponFx.CIRCLE -> circle(pen, f, l, age);
            case WeaponFx.GUARD -> guard(pen, f, l, age, pt);
            case WeaponFx.BAND -> band(pen, f, l, age);
            case WeaponFx.RING -> sweep(pen, f, l, age, pt);
            case WeaponFx.PRESS -> press(pen, f, l, age);
            case WeaponFx.CONE -> cone(pen, f, l, age);
            case WeaponFx.DOME -> dome(pen, f, l, age);
            case WeaponFx.BLOCK -> { float a = SpellMarks.out(age, 12); SpellMarks.ring(pen, f.at(0), 0.5 + age * 0.05, 0.03, 1, l.edge(), a); diamond(pen, f.at(0).add(0, 0.3, 0), 0.12, age * 0.2, a); }
            case WeaponFx.LINK -> link(pen, f, l, age);
            case WeaponFx.CROSS -> cross(pen, f, l, age);
            case WeaponFx.RIVET -> rivet(pen, f, l, age, pt);
            case WeaponFx.STEP -> step(pen, f, l, age, pt);
            case WeaponFx.AXIS -> axis(pen, f, age, pt);
            case WeaponFx.WEIGHT -> weight(pen, f, age, pt);
            case WeaponFx.ANCHOR -> anchor(pen, f, age, pt);
            case WeaponFx.RETURN -> { float a = SpellMarks.out(age, 12); SpellMarks.light(pen, f.at(0), f.at(3), 0.06, IVORY, a); for (int i = 1; i < 4; i++) diamond(pen, f.at(0).lerp(f.at(3), i / 4.0), 0.16, age * 0.2 + i, a * 0.8f); }
            case WeaponFx.DRAW -> bow(pen, f, l, age, pt);
            case WeaponFx.SHOT -> shot(pen, f, l, age);
            case WeaponFx.FLY -> arrow(pen, f, l, age);
            case WeaponFx.SPLIT -> split(pen, f, l, age);
            case WeaponFx.NODE -> { float a = SpellMarks.out(age, 12); for (int i = 0; i < 4; i++) { double r = Math.PI / 4 + i * Math.PI / 2; Vec3 d = new Vec3(Math.cos(r), 0.3, Math.sin(r)); pen.tube(f.at(0).add(d.scale(0.12 + age * 0.02)), f.at(0).add(d.scale(0.34 + age * 0.03)), 0.022, 0.004, IVORY, a, 0.04); } }
            default -> PowerShapes.draw(pen, f, age, pt);
        }
    }

    // ------------------------------------------------------------------ peças
    /** Losango de duas pontas: o sinal do Aethr e das peças que se fecham. */
    static void diamond(Telegraph.Pen pen, Vec3 c, double r, double turn, float alpha) {
        Vec3 s = new Vec3(Math.cos(turn), 0, Math.sin(turn)).scale(r * 0.62), w = new Vec3(-Math.sin(turn), 0, Math.cos(turn)).scale(r * 0.62), u = UP.scale(r);
        pen.quad(c.add(u), c.add(s), c.subtract(u), c.subtract(s), IVORY, alpha * 0.75f);
        pen.quad(c.add(u), c.add(w), c.subtract(u), c.subtract(w), VIOLET, alpha * 0.55f);
    }

    /** Anel num plano qualquer. */
    static void halo(Telegraph.Pen pen, Vec3 c, Vec3 s, Vec3 u, double r, double w, int rgb, float alpha, int n) { crescent(pen, c, s, u, r, Math.PI, w, w, rgb, alpha, 0, 1, n); }

    /** Lasca que salta, gira e cai. */
    static void chip(Telegraph.Pen pen, Vec3 c, double size, int id, float age, int rgb, float alpha) {
        double t = SpellMarks.rnd(id, 3) * Math.PI * 2, r = age * 0.35 + t;
        Vec3 p = c.add(Math.cos(t) * 0.035 * age, (0.05 + 0.04 * SpellMarks.rnd(id, 5)) * age - 0.012 * age * age, Math.sin(t) * 0.035 * age);
        Vec3 a = new Vec3(Math.cos(r), Math.sin(r * 1.3), Math.sin(r)).normalize().scale(size), b = SpellMarks.side(a).scale(size * 0.6);
        pen.quad(p.add(a), p.add(b), p.subtract(a), p.subtract(b), rgb, alpha);
    }

    /**
     * Arco no plano de {@code f} (meio) e {@code s} (lado): do raio para dentro. {@code w} no meio e {@code tip} nas pontas.
     * {@code p0} a {@code p1} é a parte desenhada, da ponta negativa à positiva.
     */
    static void crescent(Telegraph.Pen pen, Vec3 c, Vec3 f, Vec3 s, double r, double half, double w, double tip, int rgb, float alpha, double p0, double p1, int n) {
        if (alpha <= 0.01f) return;
        Vec3 out = null, in = null;
        for (int i = 0; i <= n; i++) {
            double p = p0 + (p1 - p0) * i / n, a = -half + 2 * half * p, k = w + (tip - w) * Math.abs(2 * p - 1);
            Vec3 d = f.scale(Math.cos(a)).add(s.scale(Math.sin(a))), o = c.add(d.scale(r)), q = c.add(d.scale(r - k));
            if (out != null) pen.quad(in, out, o, q, rgb, alpha);
            out = o;
            in = q;
        }
    }

    /** Traço que afina nas duas pontas. */
    static void slash(Telegraph.Pen pen, Vec3 c, Vec3 way, double len, double w, int rgb, float alpha) {
        pen.tube(c, c.add(way.scale(len)), w, 0.002, rgb, alpha, 0.05);
        pen.tube(c, c.subtract(way.scale(len)), w, 0.002, rgb, alpha, 0.05);
    }

    private static Vec3 body(Entity e, float pt, double up) { return e.getPosition(pt).add(0, up, 0); }
    private static Entity who(WeaponMarks.Fx f) { var l = Minecraft.getInstance().level; return l == null ? null : l.getEntity((int) f.v[0]); }

    // ------------------------------------------------------------------ contato
    /** Cada matéria toca de um jeito: a forma do impacto diz a arma mesmo sem som e com o mínimo de partículas. */
    private static void hit(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 c = f.at(0), d = f.at(3), s = SpellMarks.side(d), u = s.cross(d).normalize();
        float a = SpellMarks.out(age, 9) * (l.raw() ? 0.75f : 1);
        double n = 1 + 0.35 * f.v[6], g = 1 - Math.pow(1 - Math.min(1, age / 5), 2);
        Vec3 diag = s.add(u).normalize(), anti = s.subtract(u).normalize();
        switch (l.kind()) {
            case FIO -> { slash(pen, c, diag, (0.35 + 0.45 * g) * n, 0.05, l.edge(), a); slash(pen, c, anti, 0.22 * n, 0.02, l.core(), a); }
            case FIBRA -> { for (int i = 0; i < 6; i++) { double r = i * Math.PI / 3 + SpellMarks.rnd(f.id, i); Vec3 w = s.scale(Math.cos(r)).add(u.scale(Math.sin(r))); pen.tube(c.add(w.scale(0.1 + 0.25 * g)), c.add(w.scale(0.2 + 0.45 * g * n)), 0.022, 0.006, i % 2 == 0 ? l.edge() : l.core(), a, 0.04); } }
            case HASTE -> { halo(pen, c, s, u, (0.10 + 0.34 * g) * n, 0.03, l.edge(), a, 16); pen.tube(c.subtract(d.scale(0.5)), c.add(d.scale(0.35 * n)), 0.03, 0.004, l.core(), a, 0.05); }
            case PAR -> { slash(pen, c, diag, 0.34 * n, 0.03, l.edge(), a); slash(pen, c, anti, 0.34 * n, 0.03, l.dust(), a); }
            case PEDRA -> {
                halo(pen, c, s, u, (0.18 + 0.55 * g) * n, 0.09, l.dust(), a * 0.8f, 18);
                halo(pen, c, s, u, (0.10 + 0.30 * g) * n, 0.03, l.edge(), a, 14);
                for (int i = 0; i < 7; i++) chip(pen, c, 0.08 * n, f.id * 7 + i, age * 1.4f, i % 2 == 0 ? STONE : l.dust(), a);
            }
            case VIDRO -> { halo(pen, c, s, u, (0.12 + 0.3 * g) * n, 0.025, l.edge(), a, 6); SpellMarks.shards(pen, c, 0.7 * n, age, 9, f.id, 6); }
            case HORIZONTE -> { for (int k = -1; k <= 1; k += 2) pen.tube(c.add(s.scale(k * 0.10)), c.add(s.scale(k * (0.35 + 0.55 * g) * n)), 0.045, 0.003, k < 0 ? l.edge() : l.core(), a, 0.05); }
            case VIGIA -> { slash(pen, c, u, (0.40 + 0.3 * g) * n, 0.045, l.edge(), a); for (int k = -1; k <= 1; k += 2) slash(pen, c.add(s.scale(k * 0.16)), u, 0.18 * n, 0.018, l.dust(), a); }
            case LAJE -> { slash(pen, c, s, (0.4 + 0.5 * g) * n, 0.09, l.core(), a * 0.9f); for (int i = 0; i < 8; i++) chip(pen, c.add(d.scale(age * 0.04)), 0.07 * n, f.id * 5 + i, age * 1.3f, i % 3 == 0 ? l.edge() : l.dust(), a); }
            case COBRE -> { crescent(pen, c, s, u, (0.25 + 0.35 * g) * n, 1.5, 0.08, 0.005, l.edge(), a, 0, 1, 12); halo(pen, c.add(d.scale(-0.2)), s, u, 0.14, 0.025, l.core(), a, 12); }
            case REBITE -> plate(pen, c, s, u, (0.18 + 0.16 * g) * n, l, a, f.v[6] >= 1);
            case ARCO -> { slash(pen, c, d, 0.35, 0.025, l.edge(), a); for (int i = 0; i < 4; i++) chip(pen, c, 0.05, f.id * 3 + i, age, i % 2 == 0 ? l.core() : l.dust(), a); }
            default -> { }
        }
    }

    /** Colossal: a pressão sai pelas costas do alvo, atrasada, e o material pesado sobe pouco e cai depressa. */
    private static void mass(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 c = f.at(0), d = f.at(3), s = SpellMarks.side(d), u = s.cross(d).normalize();
        double n = 1 + 0.25 * f.v[6];
        for (int i = 0; i < 3; i++) { // três frentes de ar, cada uma mais larga e mais fraca
            float t = age - 1.5f * i;
            if (t < 0) continue;
            double go = 1 - Math.pow(1 - Math.min(1, t / 6), 3);
            crescent(pen, c.add(d.scale((0.2 + 1.5 * go) * n)), u, s, (0.35 + 0.75 * go) * n, 1.25, (0.16 - 0.04 * i) * n, 0.01, i == 0 ? l.edge() : i == 1 ? l.core() : l.dust(), SpellMarks.out(t, 12) * (1 - 0.22f * i), 0, 1, 18);
        }
        for (int i = 0; i < 9; i++) { // lascas largas com queda
            double r = SpellMarks.rnd(f.id, i) - 0.5, q = 0.4 + SpellMarks.rnd(f.id, i + 11);
            Vec3 p = c.add(d.scale(0.16 * age * q)).add(s.scale(r * 0.22 * age)).add(0, 0.13 * age * q - 0.017 * age * age, 0), w = s.scale(Math.cos(i + age * 0.35)).add(u.scale(Math.sin(i + age * 0.35))).scale(0.11 * n * (1 - age / 22));
            pen.quad(p.add(w), p.add(d.scale(0.07)), p.subtract(w), p.subtract(d.scale(0.07)), i % 3 == 0 ? STONE : i % 3 == 1 ? l.dust() : l.core(), SpellMarks.in(age, 1) * Mth.clamp((16 - age) / 6, 0, 1));
        }
        if (age < 5) pen.tube(c.subtract(d.scale(0.8 * n)), c.add(d.scale(0.9 * n)), 0.10 * n * (1 - age / 5), 0.01, l.edge(), 1 - age / 5, 0.05); // o eixo do peso
    }

    /** O corpo respondeu: cada resposta tem a sua forma, para não depender de cor. */
    private static void reply(Telegraph.Pen pen, WeaponMarks.Fx f, float age) {
        Vec3 c = f.at(0), d = f.at(3), s = SpellMarks.side(d), u = s.cross(d).normalize();
        if (u.y < 0) u = u.scale(-1);
        switch ((int) f.v[6]) {
            case 1 -> { // a casca segurou o dano e cedeu na postura: três riscos que escorregam de lado
                float a = SpellMarks.out(age, 10);
                for (int i = -1; i <= 1; i++) pen.tube(c.add(u.scale(0.16 * i)).add(s.scale(-0.25 + 0.05 * age)), c.add(u.scale(0.16 * i + 0.05)).add(s.scale(0.15 + 0.09 * age)), 0.03, 0.004, i == 0 ? IVORY : STONE, a, 0.04);
            }
            case 2 -> { // quebrou: a guarda se parte em duas metades que se afastam, e o contorno racha
                float a = SpellMarks.out(age, 18);
                double g = 1 - Math.pow(1 - Math.min(1, age / 7), 3);
                for (int h = -1; h <= 1; h += 2) crescent(pen, c.add(s.scale(h * (0.12 + 0.55 * g))).add(u.scale(-0.015 * age * age * 0.3)), s.scale(h), u, 0.62, 1.3, 0.13, 0.02, h < 0 ? IVORY : STONE, a, 0, 1, 16);
                for (int i = 0; i < 6; i++) { double t = i * Math.PI / 3 + 0.4 * SpellMarks.rnd(f.id, i); Vec3 w = s.scale(Math.cos(t)).add(u.scale(Math.sin(t))), m = c.add(w.scale(0.35 + 0.5 * g)); pen.tube(c.add(w.scale(0.1)), m, 0.05, 0.03, IVORY, a, 0.03); pen.tube(m, m.add(w.scale(0.4 * g)).add(s.scale(0.18 * (i % 2 == 0 ? 1 : -1))), 0.03, 0.003, STONE, a, 0.03); }
                for (int i = 0; i < 8; i++) chip(pen, c, 0.09, f.id * 3 + i, age, i % 2 == 0 ? IVORY : STONE, a);
            }
            default -> { // não entrou: anel fechado e parado, cortado por um traço
                float a = SpellMarks.out(age, 10);
                halo(pen, c, s, u, 0.3, 0.035, STONE, a, 8);
                pen.tube(c.add(s.scale(-0.3)), c.add(s.scale(0.3)), 0.03, 0.03, STONE, a, 0.04);
            }
        }
    }

    /** Placa quadrada com quatro rebites. */
    private static void plate(Telegraph.Pen pen, Vec3 c, Vec3 s, Vec3 u, double r, WeaponLook l, float a, boolean twice) {
        for (int i = 0; i < 4; i++) {
            Vec3 p = c.add(s.scale(i == 0 || i == 3 ? r : -r)).add(u.scale(i < 2 ? r : -r)), q = c.add(s.scale(i == 0 || i == 1 ? i == 0 ? -r : -r : r)).add(u.scale(i == 0 ? r : i == 3 ? r : -r));
            pen.tube(p, q, 0.03, 0.03, l.core(), a, 0.04);
            diamond(pen, p, 0.07, i, a);
        }
        if (twice) halo(pen, c, s, u, r * 1.9, 0.03, l.edge(), a, 16);
    }

    // ------------------------------------------------------------------ G de cada arma
    /** Corte Ressonante: o traço curto do corpo, a lâmina que corre o alcance e, depois da parada, o ar que se dobra. */
    private static void cut(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 eye = f.at(0).add(0, -0.35, 0), d = f.at(3), s = SpellMarks.side(d), u = s.cross(d).normalize();
        if (u.y < 0) u = u.scale(-1);
        boolean amp = f.v[7] > 0.5f;
        Vec3 ax = s.scale(-0.72).add(u.scale(0.70)).normalize(); // baixo à direita, alto à esquerda
        double len = f.v[6], k = Math.min(1, age / 3.5), half = f.way == 1 ? 0.75 : 1.05, r = f.way == 1 ? 1.0 : 1.35;
        float a = SpellMarks.out(age, 11);
        Vec3 c = eye.add(d.scale(Math.max(0, 1.2 + (len - 1.2) * k - r)));
        crescent(pen, c, d, ax, r, half, amp ? 0.34 : 0.22, 0.01, l.core(), a * 0.55f, 0, 1, 18);
        crescent(pen, c, d, ax, r + 0.02, half, 0.05, 0.005, l.edge(), a, 0, 1, 18);
        if (amp) crescent(pen, c.subtract(d.scale(0.5)), d, ax, r * 0.8, half, 0.10, 0.005, l.dust(), a * 0.7f, 0, 1, 14);
        if (age > 3) for (int i = 1; i <= (amp ? 3 : 2); i++) { // o ar dobra
            float b = SpellMarks.out(age - 3 - i, 7) * (age > 3 + i ? 1 : 0);
            crescent(pen, eye.add(d.scale(len * i / 4.0)), d, ax, r * (0.8 + 0.05 * age), half * 0.8, 0.02, 0.004, l.edge(), b * 0.6f, 0, 1, 12);
        }
        if (f.way == 1 && age > 3) slash(pen, eye.add(d.scale(len * 0.8)), s.add(u.scale(0.3)).normalize(), 0.7, 0.035, l.edge(), SpellMarks.out(age - 3, 7)); // fecho
        if (f.way == 2) { Vec3 g = f.at(0).add(0, -0.75, 0).subtract(s.scale(0.45)).add(d.scale(0.45)); pen.tube(g, g.add(0, 0.9, 0), 0.05 * a, 0.02 * a, l.edge(), a, 0.02); } // guarda acesa
    }

    /** Décima Batida: depressão e rachaduras no contato; o anel de pó anda para dentro e chega no instante do eco. */
    private static void slam(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 c = f.at(0);
        double r1 = f.v[3], r2 = f.v[4], due = f.v[5], g = Math.min(1, age / 3);
        float a = SpellMarks.out(age, (float) due + 4);
        SpellMarks.disc(pen, c, r1 * 0.55 * (1 - 0.4 * Math.min(1, age / due)), DARK, 0.34f * a);
        for (int i = 0; i < 9; i++) {
            double t = i * Math.PI * 2 / 9 + SpellMarks.rnd(f.id, i) * 0.5, e = r1 * g * (0.7 + 0.3 * SpellMarks.rnd(f.id, i + 20)), bend = t + (SpellMarks.rnd(f.id, i + 40) - 0.5) * 0.5;
            Vec3 m = c.add(Math.cos(t) * e * 0.55, 0.02, Math.sin(t) * e * 0.55), z = c.add(Math.cos(bend) * e, 0.02, Math.sin(bend) * e);
            pen.tube(c.add(0, 0.02, 0), m, 0.06, 0.04, l.dust(), a, 0);
            pen.tube(m, z, 0.04, 0.005, l.core(), a, 0);
        }
        SpellMarks.ring(pen, c, r1 * (0.4 + 0.6 * g), 0.07, 1, l.edge(), SpellMarks.out(age, 7));
        if (age < 8) for (int i = 0; i < 8; i++) chip(pen, c.add(0, 0.1, 0), 0.10, f.id * 9 + i, age * 1.3f, i % 2 == 0 ? STONE : l.dust(), SpellMarks.out(age, 8));
        if (age >= due) return;
        double k = age / due, w = 0.45 + (r2 - 0.45) * (1 - k);
        SpellMarks.ring(pen, c, r2, 0.02, 1, l.core(), 0.55f); // até onde o eco alcança
        if (f.way == 2) for (int i = 0; i < 10; i++) { double t = i * Math.PI / 5 + 0.3; diamond(pen, c.add(Math.cos(t) * w, 0.12 + 0.25 * Math.sin(Math.PI * k), Math.sin(t) * w), 0.10, age * 0.3 + i, 0.9f); }
        else { SpellMarks.ring(pen, c, w, f.way == 1 ? 0.20 : 0.10, 1, l.dust(), 0.45f + 0.35f * (float) k); SpellMarks.ring(pen, c, w, 0.03, 1, l.edge(), 0.9f); }
    }

    private static void echo(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 c = f.at(0);
        float a = SpellMarks.out(age, 12);
        double r = f.v[3];
        SpellMarks.ring(pen, c, r * Math.min(1, 0.3 + age / 5), 0.12, 1, l.core(), a * 0.8f);
        for (int i = 0; i < 12; i++) { // o som sai do chão em hastes curtas
            double t = i * Math.PI / 6, q = r * (0.35 + 0.5 * SpellMarks.rnd(f.id, i));
            Vec3 p = c.add(Math.cos(t) * q, 0, Math.sin(t) * q);
            pen.tube(p, p.add(0, (0.35 + 0.5 * SpellMarks.rnd(f.id, i + 9)) * Math.sin(Math.min(Math.PI, age * 0.35)), 0), 0.035, 0.006, l.edge(), a, 0);
        }
    }

    /** Estocada Longa: a linha do corpo e, só se a ponta chegou ao terço útil, o colar de pressão. */
    private static void thrust(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 a = f.at(0), b = f.at(3);
        double len = a.distanceTo(b), k = Math.min(1, age / 2.5);
        if (len < 0.1) return;
        Vec3 d = b.subtract(a).scale(1 / len), s = SpellMarks.side(d), u = s.cross(d).normalize();
        float o = SpellMarks.out(age, 9);
        pen.tube(a.add(d.scale(Math.min(len, 0.9))), a.add(d.scale(0.9 + Math.max(0, len - 0.9) * k)), 0.012, 0.05 * o + 0.01, l.core(), o, 0.02);
        pen.tube(a.add(d.scale(len * 0.6)), b, 0.004, 0.025, l.edge(), o, 0.04);
        if (len >= f.v[6] * 2 / 3) for (int i = 0; i <= (f.way == 1 ? 1 : 0); i++) halo(pen, b.subtract(d.scale(i * 0.35)), s, u, 0.12 + (0.05 - 0.015 * i) * age, 0.035, i == 0 ? l.edge() : l.core(), o, 18);
        if (f.way == 2) for (int i = 0; i < 3; i++) pen.tube(a.add(0, -1.1, 0).subtract(d.scale(0.4 + i * 0.35)).add(s.scale(0.25)), a.add(0, -1.1, 0).subtract(d.scale(0.4 + i * 0.35)).subtract(s.scale(0.25)), 0.02, 0.02, l.edge(), o * (1 - i * 0.25f), 0.02);
    }

    /** Refração: placas de vidro se alinham do metal até o limite da luz, e recolhem. */
    private static void ray(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 a = f.at(0), b = f.at(3);
        double len = a.distanceTo(b);
        if (len < 0.2) return;
        Vec3 d = b.subtract(a).scale(1 / len), s = SpellMarks.side(d), u = s.cross(d).normalize();
        boolean main = f.v[6] > 0.5f;
        double grow = Math.min(1, (age + 1) / 3), back = Mth.clamp((age - 4) / 6, 0, 1), end = len * grow * (1 - 0.6 * back);
        float o = SpellMarks.out(age, 11);
        double w = main ? 0.075 : 0.045;
        for (double t = Math.min(1.2, len * 0.4); t < end; t += 0.34) {
            Vec3 c = a.add(d.scale(t)), z = a.add(d.scale(Math.min(end, t + 0.30)));
            int i = (int) (t / 0.34);
            Vec3 p = (i % 2 == 0 ? s : u).scale(w * 1.7), q = (i % 2 == 0 ? u : s).scale(w * 0.6);
            pen.quad(c.add(p), z.add(q), z.subtract(q), c.subtract(p), i % 2 == 0 ? l.edge() : l.dust(), o * 0.7f);
        }
        pen.tube(a.add(d.scale(Math.min(end, 1.0))), a.add(d.scale(end)), w * 0.4, w * 0.3, l.edge(), o, 0.03);
        if (main) halo(pen, a.add(d.scale(end)), s, u, 0.13, 0.03, l.edge(), o, 6); // o limite exato
    }

    /** Outra Margem: o arco sai, espera fino no ar, e a onda volta pela mesma linha, em trechos. O começo fica marcado. */
    private static void shore(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 c = f.at(0), d = f.at(3), s = SpellMarks.side(d);
        double r = f.v[6], half = f.v[7], back = f.v[8], sweep = f.v[9];
        double go = Math.min(1, (age + 0.6) / 2.5);
        float o = SpellMarks.out(age, 9);
        crescent(pen, c, d, s, r - 0.2, half, 1.1, 0.05, l.dust(), o * 0.32f, 0, go, 24);
        crescent(pen, c, d, s, r, half, 0.14, 0.01, l.edge(), o, 0, go, 24);
        if (f.way == 1) crescent(pen, c, d, s, r + 0.12, half * 0.8, 0.03, 0.005, l.edge(), o, 0, go, 20); // segunda borda, distante
        if (back <= 0) return;
        if (age < back + sweep) { // espera
            for (int i = 0; i < 9; i += 1) crescent(pen, c, d, s, r - 0.2, half, 0.03, 0.03, l.core(), 0.6f * Math.min(1, age / 3), i / 9.0, (i + 0.55) / 9, 3);
            Vec3 p = c.add(d.scale(Math.cos(half) * (r - 0.2))).add(s.scale(Math.sin(half) * (r - 0.2))); // daqui a volta começa
            pen.tube(p.add(0, -0.4, 0), p.add(0, 0.4, 0), 0.03, 0.008, l.edge(), 0.9f, 0.02);
        }
        for (int i = 0; i < 8; i++) { // volta em trechos, do lado direito para o esquerdo
            float t = (float) (age - back - i * sweep / 8);
            if (t < 0) break;
            double p1 = 1 - i / 8.0, p0 = p1 - 0.10, in = f.way == 2 ? 0.5 : 0;
            crescent(pen, c, d, s, r - 0.1 - in * Math.min(1, t / 3), half, 1.4, 1.2, i % 2 == 0 ? l.core() : l.dust(), SpellMarks.out(t, 6) * 0.45f, p0, p1, 3);
            crescent(pen, c, d, s, r - in * Math.min(1, t / 3), half, 0.10, 0.08, l.edge(), SpellMarks.out(t, 6), p0, p1, 3);
        }
    }

    /** Lugar que ainda vale: anel fino e oito marcas que andam. */
    private static void circle(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        float o = SpellMarks.in(age, 4) * Mth.clamp((f.v[4] - age) / 6, 0, 1);
        SpellMarks.ring(pen, f.at(0), f.v[3], 0.04, 1, l.edge(), o * 0.85f);
        for (int i = 0; i < 8; i++) { double t = i * Math.PI / 4 + age * 0.03; Vec3 d = new Vec3(Math.cos(t), 0, Math.sin(t)); pen.strip(f.at(0).add(d.scale(f.v[3] - 0.5)), f.at(0).add(d.scale(f.v[3] - 0.1)), SpellMarks.side(d), 0.04, l.core(), o * 0.8f, 0.01); }
    }

    /** Luz de Guarda: a linha vertical existe exatamente enquanto a lâmina intercepta. */
    private static void guard(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age, float pt) {
        Entity e = who(f);
        if (e == null) return;
        Vec3 d = Vec3.directionFromRotation(0, e.getViewYRot(pt)), s = SpellMarks.side(d), c = body(e, pt, 1.15).add(d.scale(0.75));
        float o = SpellMarks.in(age, 1.5f) * (0.85f + 0.15f * Mth.sin(age * 0.4f));
        pen.tube(c.add(0, -0.95, 0), c.add(0, 0.95, 0), 0.035, 0.012, l.edge(), o, 0.02);
        for (int k = -1; k <= 1; k += 2) {
            pen.tube(c.add(s.scale(k * 0.42)).add(0, -0.7, 0), c.add(s.scale(k * 0.30)).add(0, 0.7, 0), 0.016, 0.006, l.dust(), o, 0.02);
            pen.quad(c.add(0, -0.8, 0), c.add(s.scale(k * 0.40)).add(0, -0.65, 0), c.add(s.scale(k * 0.29)).add(0, 0.65, 0), c.add(0, 0.8, 0), l.core(), o * 0.14f);
        }
    }

    /** Comporta: duas bordas correm para a frente e o meio fica livre. */
    private static void band(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 a = f.at(0).add(0, 0.06, 0), d = f.at(3), s = SpellMarks.side(d);
        double len = f.v[6] * Math.min(1, (age + 0.5) / 4), w = f.v[7];
        float o = Mth.clamp((f.v[8] - age) / 8, 0, 1);
        double wide = f.way == 1 ? 0.10 : 0.06;
        for (int k = -1; k <= 1; k += 2) {
            Vec3 p = a.add(s.scale(k * w)), q = p.add(d.scale(len));
            pen.strip(p, q, s, wide, l.edge(), o * 0.9f, 0.01);
            pen.strip(p.add(s.scale(k * 0.25)), q.add(s.scale(k * 0.25)), s, 0.16, l.dust(), o * 0.4f, 0);
            if (f.way == 2) pen.strip(p.add(s.scale(k * 0.55)), q.add(s.scale(k * 0.55)), s, 0.04, l.core(), o * 0.9f, 0.01);
            if (age < 9) for (int i = 0; i < 7; i++) chip(pen, p.add(d.scale(len * i / 7)).add(s.scale(k * 0.03 * age)), 0.09, f.id * 11 + i + k, age * 1.2f, i % 2 == 0 ? l.edge() : STONE, SpellMarks.out(age, 9));
        }
        for (int i = 0; i < 6; i++) { // a corrente no meio
            double t = (i / 6.0 + age * 0.05) % 1, x = (SpellMarks.rnd(f.id, i) - 0.5) * 1.5 * w;
            if (t * f.v[6] > len) continue;
            Vec3 p = a.add(d.scale(t * f.v[6])).add(s.scale(x));
            pen.strip(p, p.add(d.scale(0.45)), s, 0.03, IVORY, o * 0.6f * (float) Math.sin(Math.PI * t), 0.01);
        }
    }

    /** Anel Mudo: a borda risca a volta inteira e o anel livre ainda gira quando a foice para. O meio, fraco, vai tracejado. */
    private static void sweep(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age, float pt) {
        Entity e = who(f);
        if (e == null) return;
        Vec3 c = body(e, pt, 0.9), d = f.at(1), s = SpellMarks.side(d);
        double r = f.v[4], weak = f.v[5], go = Math.min(1, (age + 0.5) / 6), from = Math.max(0, go - 0.55);
        float o = age < 6 ? 1 : SpellMarks.out(age - 6, 8);
        crescent(pen, c, d.scale(-1), s.scale(-1), r, Math.PI, 0.9, 0.5, l.dust(), o * 0.30f, from, go, 26);
        crescent(pen, c, d.scale(-1), s.scale(-1), r, Math.PI, f.way == 1 ? 0.20 : 0.12, 0.06, l.edge(), o, from, go, 26);
        if (f.way == 2) crescent(pen, c.add(0, -0.75, 0), d.scale(-1), s.scale(-1), r * 0.75, Math.PI, 0.10, 0.03, l.core(), o, from, go, 22); // segunda curva, junto aos pés
        Vec3 g = c.add(0, -0.84, 0);
        if (weak > 0) for (int i = 0; i < 10; i++) crescent(pen, g, d, s, weak, Math.PI, 0.03, 0.03, l.dust(), o * 0.6f, i / 10.0, (i + 0.5) / 10, 2);
        if (age > 5) { double t = age * 0.7; halo(pen, c.add(d.scale(0.7)), d.scale(Math.cos(t)).add(s.scale(Math.sin(t))), UP, 0.22, 0.03, l.edge(), SpellMarks.out(age - 5, 13), 14); }
    }

    /** Molde Partido: duas placas vêm dos lados e se fecham; com a sequência completa, duas ondas saem do mesmo contato. */
    private static void press(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 c = f.at(0), d = f.at(3), s = SpellMarks.side(d);
        float o = SpellMarks.out(age, 11);
        double shut = 0.5 * (1 - Math.min(1, age / 2));
        if (f.way == 1) c = c.add(d.scale(Math.min(0.7, age * 0.18))); // a placa sai
        for (int k = -1; k <= 1; k += 2) plate(pen, c.add(s.scale(k * (0.12 + shut))), d, UP, 0.30, l, o, false);
        if (f.v[6] > 0.5f) for (int i = 0; i < 2; i++) { float t = age - 1 - i * 2; if (t > 0) halo(pen, c, s, UP, 0.3 + 0.13 * t, 0.05, i == 0 ? l.edge() : l.core(), SpellMarks.out(t, 8), 20); }
        if (f.way == 2) for (int i = 0; i < 3; i++) if (age > i * 2) diamond(pen, c.add(0, 0.45, 0).add(s.scale((i - 1) * 0.28)), 0.10, age * 0.1, SpellMarks.out(age - i * 2, 8)); // rebites, um depois do outro
    }

    // ------------------------------------------------------------------ Foco da Lanterna (só o desenho; o som é o de antes)
    /** Toque de sino: o cone sai em lâminas de latão, como uma veneziana que se abre. */
    private static void cone(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 c = f.at(0), d = f.at(3), s = SpellMarks.side(d);
        for (int i = 0; i < 5; i++) {
            float t = age - i * 0.8f;
            if (t < 0) break;
            double r = f.v[6] * (i + 1) / 5;
            float o = SpellMarks.out(t, 7);
            Vec3 at = c.add(0, (i % 2 == 0 ? 0.08 : -0.08), 0);
            crescent(pen, at, d, s, r, f.v[7], 0.42, 0.10, l.core(), o * 0.30f, 0, 1, 16);
            crescent(pen, at, d, s, r, f.v[7], 0.05, 0.02, l.edge(), o * 0.95f, 0, 1, 16);
            if (f.way == 1 && i == 4) for (int k = 0; k < 4; k++) crescent(pen, at, d, s, r + 0.15, f.v[7], 0.05, 0.05, l.edge(), o, k / 4.0, (k + 0.6) / 4, 4);
        }
    }

    /** Abrigo: quatro arcos de latão. Cada proteção gasta apaga um; o de uma só é uma cúpula. */
    private static void dome(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 c = f.at(0), x = new Vec3(1, 0, 0), z = new Vec3(0, 0, 1);
        double r = f.v[3], left = 1 - age / f.v[4], turn = age * 0.012;
        float o = SpellMarks.in(age, 5) * Mth.clamp((f.v[4] - age) / 8, 0, 1);
        boolean single = f.v[5] > 0.5f;
        Vec3 u = x.scale(Math.cos(turn)).add(z.scale(Math.sin(turn))), w = x.scale(-Math.sin(turn)).add(z.scale(Math.cos(turn)));
        for (int i = 0; i < 4; i++) {
            boolean lit = i >= f.used;
            crescent(pen, c, u, w, r, Math.PI, 0.10, 0.10, l.core(), o * (lit ? 0.9f : 0.18f), i / 4.0 + 0.02, i / 4.0 + 0.02 + 0.21 * Math.max(0.25, left), 10);
            if (lit) { double t = -Math.PI + (i + 0.5) * Math.PI / 2; diamond(pen, c.add(u.scale(Math.cos(t) * r)).add(w.scale(Math.sin(t) * r)).add(0, 0.25, 0), 0.10, age * 0.05, o); }
        }
        SpellMarks.ring(pen, c, 0.7, 0.03, left, l.edge(), o * 0.8f);
        if (single && f.used == 0) for (int i = 0; i < 3; i++) { double t = turn + i * Math.PI / 3; Vec3 h = x.scale(Math.cos(t)).add(z.scale(Math.sin(t))); crescent(pen, c, UP, h, 2.1, Math.PI / 2, 0.03, 0.03, l.edge(), o * 0.6f, 0, 1, 14); }
        else if (f.way == 1) for (int i = 0; i < 6; i++) { double t = turn + i * Math.PI / 3; Vec3 h = x.scale(Math.cos(t)).add(z.scale(Math.sin(t))); pen.strip(c.add(h.scale(r * 0.55)), c.add(h.scale(r * 0.92)), SpellMarks.side(h), 0.025, l.edge(), o * 0.6f, 0.01); } // setores
    }

    /** O foco ligado a quem foi protegido. */
    private static void link(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 a = f.at(0), b = f.at(3);
        float o = SpellMarks.out(age, 12);
        double len = a.distanceTo(b);
        Vec3 last = a;
        if (len > 0.4) for (int i = 1; i <= 12; i++) { double t = i / 12.0; Vec3 p = a.lerp(b, t).add(0, Math.sin(Math.PI * t) * 0.35, 0); if (t <= (age + 1) / 4) pen.tube(last, p, 0.02, 0.02, l.edge(), o, 0.02); last = p; }
        for (int i = 0; i < 2; i++) SpellMarks.ring(pen, b.add(0, -0.5 + i * 0.7, 0), 0.55, 0.03, Math.min(1, age / 4), l.core(), o);
    }

    // ------------------------------------------------------------------ F, saída e encaixe
    /** Mergulho: as duas incisões se cruzam na saída. */
    private static void cross(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 c = f.at(0), d = f.at(3), s = SpellMarks.side(d);
        float o = SpellMarks.out(age, 11);
        double g = Math.min(1, (age + 0.5) / 2.5), len = f.way == 1 ? 1.3 : f.way == 2 ? 0.7 : 1;
        for (int k = -1; k <= 1; k += 2) { Vec3 w = d.scale(0.75).add(s.scale(k * 0.62)).add(0, k * 0.12, 0).normalize(); slash(pen, c, w, len * g, 0.05, k < 0 ? l.edge() : l.dust(), o); }
        if (f.way == 1) for (int k = -1; k <= 1; k += 2) pen.tube(c.add(s.scale(k * 0.2)), c.add(d.scale(1.9 * g)).add(s.scale(k * 0.2)), 0.03, 0.004, l.core(), o, 0.02); // a trilha passa do flanco
        if (f.way == 2) halo(pen, c, d, s, 0.75, 0.03, l.edge(), o, 4); // X fechado
    }

    /** Rebite: quatro pontos em volta da arma enquanto está armado; ao gastar, saem de uma vez. */
    private static void rivet(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age, float pt) {
        if (!(who(f) instanceof Player p)) return;
        Vec3[] b = EpicFightPose.blade(p, false, pt, 0.12, 0.5);
        Vec3 c = b == null ? body(p, pt, 1.1) : b[0].lerp(b[1], 0.5);
        boolean armed = f.v[1] > 0;
        for (int i = 0; i < 4; i++) { double t = i * Math.PI / 2 + age * (armed ? 0.08 : 0.2), r = armed ? 0.17 : 0.17 + 0.10 * age; diamond(pen, c.add(Math.cos(t) * r, 0, Math.sin(t) * r), 0.055, t, armed ? 0.9f : SpellMarks.out(age, 9)); }
    }

    /** F: um rastro curto no chão, no sentido em que o corpo saiu; cada família risca do seu jeito. */
    private static void step(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age, float pt) {
        Entity e = who(f);
        if (e == null) return;
        Vec3 d = f.at(1), s = SpellMarks.side(d), c = e.getPosition(pt).add(0, 0.05, 0);
        float o = SpellMarks.out(age, 9);
        switch (l.kind()) {
            case HASTE, VIDRO, CRISTAL -> { for (int k = -1; k <= 1; k += 2) pen.strip(c.add(d.scale(1.6)), c.add(d.scale(0.4)).add(s.scale(k * 0.55)), s, 0.035, l.edge(), o, 0); } // cunha
            case PEDRA, LAJE -> { SpellMarks.ring(pen, c, 0.5 + 0.07 * age, 0.12, 1, l.dust(), o * 0.6f); for (int i = 0; i < 5; i++) chip(pen, c.add(d.scale(0.4)), 0.08, f.id * 3 + i, age, l.core(), o); } // o ombro levanta pó
            case COBRE -> crescent(pen, c.add(0, 0.5, 0), d, s, 1.5, 1.0, 0.10, 0.01, l.edge(), o, 0, Math.min(1, (age + 1) / 4), 14); // gancho
            case REBITE -> plate(pen, c.add(d.scale(0.7)).add(0, 1.1, 0), s, UP, 0.16 + 0.02 * age, l, o, false); // a palma abre
            case PAPEL -> { for (int i = 0; i < 3; i++) SpellMarks.sheet(pen, c.subtract(d.scale(0.3 * i)).add(s.scale((i - 1) * 0.35)).add(0, 0.7 + 0.05 * age, 0), s.scale(0.13), UP.scale(0.17), 0.04, o); } // escreve no recuo
            default -> { for (int i = 0; i < 3; i++) { Vec3 p = c.subtract(d.scale(0.25 + i * 0.4)); pen.strip(p.add(s.scale(0.3 - 0.07 * i)), p.subtract(s.scale(0.3 - 0.07 * i)), d, 0.03, i == 0 ? l.edge() : l.core(), o * (1 - 0.25f * i), 0); } }
        }
    }

    // ------------------------------------------------------------------ arco
    /** Tensão: a linha encurta e firma; com a Fenda, duas talas claras ladeiam a ponta. */
    private static void bow(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age, float pt) {
        Entity e = who(f);
        if (e == null) return;
        Vec3 d = e.getViewVector(pt), s = SpellMarks.side(d), c = e.getEyePosition(pt).add(0, -0.18, 0).add(s.scale(-0.24)).add(d.scale(0.95));
        float k = f.v[1], o = 1 - Mth.clamp((age - 2) / 2, 0, 1);
        pen.tube(c, c.add(d.scale(0.25 + 0.25 * k)), 0.006, 0.002, k >= 1 ? l.edge() : l.core(), o * (0.35f + 0.55f * k), 0.02);
        if (f.v[2] > 0.5f) for (int i = -1; i <= 1; i += 2) pen.tube(c.add(s.scale(i * 0.07)), c.add(d.scale(0.4)).add(s.scale(i * 0.03)), 0.016, 0.008, IVORY, o, 0.02);
        if (f.way == 1) pen.tube(c.add(0, -0.06, 0), c.add(d.scale(0.2)).add(0, -0.06, 0), 0.01, 0.002, l.dust(), o, 0.02); // Passo de caça: pena baixa
        if (f.way == 2) halo(pen, c.add(d.scale(0.35)), s, UP, 0.05, 0.012, l.edge(), o * k, 8); // Prego de freixo: a ponta calçada
    }

    /** A flecha: a mesma conta do servidor (anda, depois cai), quadro a quadro. Cravada, fica parada na direção em que chegou. */
    private static void arrow(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        boolean flies = f.v[10] > 0.5f;
        Vec3 v = f.at(3), c = f.at(0), d = v;
        if (flies) {
            c = c.add(v.scale(age)).add(0, -f.v[6] * age * (age - 1) / 2, 0);
            d = v.add(0, -f.v[6] * (age - 0.5), 0);
        }
        if (d.lengthSqr() < 1e-6) return;
        d = d.normalize();
        Vec3 s = SpellMarks.side(d), u = s.cross(d).normalize(), tail = c.subtract(d.scale(0.8)), nock = c.subtract(d.scale(0.72));
        float o = flies ? 1 : Mth.clamp((f.life - age) / 10, 0, 1);
        pen.tube(tail, c.subtract(d.scale(0.08)), 0.018, 0.018, 0xB99A66, o, 0);
        pen.tube(c.subtract(d.scale(0.12)), c, 0.035, 0.004, 0xC9CDD3, o, 0);
        int wings = f.way == 1 ? 4 : 2; // Passo de caça: mais duas penas dos lados
        for (int i = 0; i < wings; i++) {
            Vec3 w = i < 2 ? u.scale(i == 0 ? 0.07 : -0.07) : s.scale(i == 2 ? 0.09 : -0.09);
            pen.quad(nock, nock.add(w), nock.add(w).add(d.scale(0.12)), nock.add(d.scale(0.22)), i < 2 ? IVORY : l.dust(), o);
        }
        if (!flies) return;
        float k = f.v[8];
        pen.tube(tail, tail.subtract(d.scale(0.5 + 1.1 * k)), 0.012 + 0.012 * k, 0.001, l.edge(), 0.55f * o, 0.01);
        if (f.way == 2 && k >= 1) halo(pen, c.subtract(d.scale(0.05)), s, u, 0.09, 0.02, l.edge(), 0.7f * o, 10); // Prego de freixo: ponta calçada
        if (f.v[9] > 0.5f) for (int i = -1; i <= 1; i += 2) pen.tube(c.add(s.scale(i * 0.07)).subtract(d.scale(0.5)), c.add(s.scale(i * 0.025)).add(d.scale(0.05)), 0.02, 0.008, IVORY, o, 0.03);
    }

    /** Soltura: a corda vibra e o ar abre em volta da flecha. A força do traço é a da tensão. */
    private static void shot(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 c = f.at(0), d = f.at(3), s = SpellMarks.side(d), u = s.cross(d).normalize();
        float o = SpellMarks.out(age, 9), k = f.v[6];
        pen.tube(c, c.add(d.scale(0.8 + 1.4 * k)), 0.03, 0.003, l.edge(), o * 0.8f, 0.02);
        halo(pen, c.add(d.scale(0.3)), s, u, 0.08 + (0.02 + 0.03 * k) * age, 0.015, l.core(), o, 14);
        double w = 0.10 * Math.sin(age * 2.6) * o;
        pen.tube(c.subtract(d.scale(0.5)).add(u.scale(0.55)), c.subtract(d.scale(0.5)).add(s.scale(w)), 0.006, 0.006, IVORY, o, 0);
        pen.tube(c.subtract(d.scale(0.5)).add(s.scale(w)), c.subtract(d.scale(0.5)).subtract(u.scale(0.55)), 0.006, 0.006, IVORY, o, 0);
        if (f.v[7] > 0.5f) for (int i = -1; i <= 1; i += 2) pen.tube(c.add(s.scale(i * 0.08)), c.add(d.scale(1.2)).add(s.scale(i * 0.22)), 0.02, 0.004, IVORY, o, 0.02);
    }

    /** Fenda na Casca: duas talas claras abrem no ponto; se a carapaça estava fechada, elas escorregam para um lado. */
    private static void split(Telegraph.Pen pen, WeaponMarks.Fx f, WeaponLook l, float age) {
        Vec3 c = f.at(0), d = f.at(3), s = SpellMarks.side(d);
        float o = SpellMarks.out(age, 12);
        boolean open = f.v[6] > 0.5f;
        double g = Math.min(1, age / 4);
        for (int i = -1; i <= 1; i += 2) {
            Vec3 w = open ? s.scale(i * (0.05 + 0.32 * g)) : s.scale(0.10 * i + 0.5 * g);
            pen.tube(c.add(w).add(0, 0.55, 0), c.add(w.scale(0.4)), 0.02, 0.05, IVORY, o, 0.05);
            pen.tube(c.add(w.scale(0.4)), c.add(w).add(0, -0.55, 0), 0.05, 0.02, open ? l.edge() : l.dust(), o, 0.05);
        }
        for (int i = 0; i < 6; i++) chip(pen, c, 0.06, f.id * 5 + i, age, i % 2 == 0 ? l.core() : l.edge(), o);
    }

    // ------------------------------------------------------------------ Aethr
    /** Desvio de Eixo: o losango espera no corpo; quando o caminho muda, fica no vértice. */
    private static void axis(Telegraph.Pen pen, WeaponMarks.Fx f, float age, float pt) {
        boolean bend = f.v[1] > 0.5f;
        float o = bend ? SpellMarks.out(age, f.v[5]) : SpellMarks.in(age, 3) * Mth.clamp((f.v[5] - age) / 6, 0, 1);
        Entity e = who(f);
        Vec3 c = bend || e == null ? f.at(2) : body(e, pt, 1.15).add(SpellMarks.side(Vec3.directionFromRotation(0, e.getViewYRot(pt))).scale(0.62));
        diamond(pen, c, bend ? 0.26 : 0.16, age * 0.08, o);
        if (!bend) { double t = age * 0.12; pen.tube(c.add(Math.cos(t) * 0.2, 0, Math.sin(t) * 0.2), c.add(Math.cos(t) * 0.3, 0.12, Math.sin(t) * 0.3), 0.012, 0.003, IVORY, o, 0.01); }
        else for (int i = 0; i < 4; i++) { double t = i * Math.PI / 2 + 0.4; Vec3 d = new Vec3(Math.cos(t), 0.2 - 0.13 * i, Math.sin(t)); pen.tube(c.add(d.scale(0.2)), c.add(d.scale(0.35 + 0.05 * age)), 0.016, 0.003, i % 2 == 0 ? IVORY : VIOLET, o, 0.03); }
    }

    /** Peso Suspenso: seis pedras deixam o chão e voltam a ele quando a massa é devolvida. Não há peças soltas no mundo. */
    private static void weight(Telegraph.Pen pen, WeaponMarks.Fx f, float age, float pt) {
        Entity e = who(f);
        if (e == null || f.v[1] > 1.5f) return;
        boolean fall = f.v[1] > 0.5f;
        Vec3 c = e.getPosition(pt);
        for (int i = 0; i < 6; i++) {
            double t = i * Math.PI / 3 + age * (fall ? 0.02 : 0.05), r = 0.75 + 0.1 * (i % 2), h = fall ? Math.max(0.06, 0.9 - age * 0.28) : Math.min(0.9, age * 0.12) * (0.6 + 0.4 * SpellMarks.rnd(i, 7)) + 0.05 * Math.sin(age * 0.15 + i);
            Vec3 p = c.add(Math.cos(t) * r, h, Math.sin(t) * r), a = new Vec3(Math.cos(t + 1), 0.4, Math.sin(t + 1)).scale(0.09), b = SpellMarks.side(a).scale(0.08);
            float o = fall ? SpellMarks.out(Math.max(0, age - 4), 9) : SpellMarks.in(age, 4) * Mth.clamp((f.v[2] - age) / 6, 0, 1);
            pen.quad(p.add(a), p.add(b), p.subtract(a), p.subtract(b), STONE, o);
            pen.quad(p.add(0, 0.09, 0), p.add(b), p.add(0, -0.09, 0), p.subtract(b), 0x6E6358, o);
            if (!fall) pen.tube(p.add(0, -0.12, 0), p.add(0, -0.28, 0), 0.008, 0.002, VIOLET, o * 0.7f, 0);
        }
        if (fall) SpellMarks.ring(pen, c.add(0, 0.05, 0), 0.4 + 0.18 * age, 0.05, 1, BRASS, SpellMarks.out(age, 9));
    }

    /** Ponto de Retorno: o losango fica onde o corpo esteve, e um fio vai dele à cintura. */
    private static void anchor(Telegraph.Pen pen, WeaponMarks.Fx f, float age, float pt) {
        Vec3 c = f.at(1).add(0, 0.95, 0);
        float o = SpellMarks.in(age, 4) * Mth.clamp((f.v[4] - age) / 5, 0, 1);
        diamond(pen, c, 0.30, age * 0.05, o);
        SpellMarks.ring(pen, f.at(1).add(0, 0.05, 0), 0.42, 0.03, 1 - age / f.v[4], IVORY, o * 0.9f);
        Entity e = who(f);
        if (e != null) SpellMarks.dashes(pen, body(e, pt, 0.95), c, age, 0.55f * o);
    }
}
