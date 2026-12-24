package com.ohm.client.render;

import com.ohm.compat.EpicFightPose;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import static com.ohm.client.render.PowerShapes.*;

/**
 * As 36 técnicas das Trilhas de Elar (0.10.6, orientação 028; pranchas 02 a 10 do Artbook III), cada uma com preparo, ação, contato e
 * sobra próprios. O servidor manda a fase; aqui ela vira geometria. O golpe em si é da tabela ({@link PowerShapes}) com a
 * assinatura da arma ({@link ArmSeals}). O que acompanha o corpo do próprio jogador em primeira pessoa fica na altura dos pés ou da arma.
 */
final class TrailShapes {
    private TrailShapes() {}

    /** Um desenho em curso, já com as contas que todos usam. */
    static final class Fx {
        final Telegraph.Pen pen;
        final Vec3 at, to, d, s, me, mine, side;
        final int phase, id;
        final float age, life, hold, out, pt;
        final double a, far;
        final Player who;
        final boolean close;
        final WeaponLook look;

        Fx(Telegraph.Pen pen, WeaponMarks.Fx f, float age, float pt) {
            this.pen = pen;
            this.age = age;
            this.pt = pt;
            look = f.look;
            id = f.id;
            phase = (int) f.v[2];
            at = f.at(4);
            to = f.at(7);
            a = f.v[10];
            life = f.v[11];
            Vec3 w = to.subtract(at);
            far = w.length();
            d = far < 0.01 ? new Vec3(0, 0, 1) : w.scale(1 / far);
            s = SpellMarks.side(d);
            hold = SpellMarks.in(age, 4) * Mth.clamp((life - age) / 6, 0, 1); // o que fica
            out = SpellMarks.out(age, life); // o que estoura e some
            Minecraft mc = Minecraft.getInstance();
            who = mc.level != null && mc.level.getEntity((int) f.v[3]) instanceof Player p ? p : null;
            close = who != null && who == mc.player && mc.options.getCameraType().isFirstPerson();
            me = who == null ? at : who.getPosition(pt);
            mine = Vec3.directionFromRotation(0, who == null ? 0 : Mth.rotLerp(pt, who.yBodyRotO, who.yBodyRot));
            side = SpellMarks.side(mine);
        }

        float go(float ticks) { return SpellMarks.in(age, ticks); }
        float go(float from, float ticks) { return SpellMarks.in(Math.max(0, age - from), ticks); }
        double r(int i) { return SpellMarks.rnd(id, i); }
        /** Pé da criatura ou do jogador com este número, ou o ponto dado. */
        Vec3 body(double entity, Vec3 or) {
            var l = Minecraft.getInstance().level;
            Entity e = l == null || entity < 0 ? null : l.getEntity((int) entity);
            return e == null ? or : e.getPosition(pt);
        }
        double tall(double entity, double or) {
            var l = Minecraft.getInstance().level;
            Entity e = l == null || entity < 0 ? null : l.getEntity((int) entity);
            return e == null ? or : e.getBbHeight();
        }
        Vec3[] blade(boolean left) {
            Vec3[] b = who == null ? null : EpicFightPose.blade(who, left, pt, look.root() * 0.6, look.tip());
            return b != null ? b : new Vec3[] {me.add(mine.scale(0.5)).add(side.scale(left ? -0.35 : 0.35)).add(0, 1, 0), me.add(mine.scale(0.95)).add(side.scale(left ? -0.35 : 0.35)).add(0, 1.45, 0)};
        }
    }

    private static Vec3 ring(Vec3 c, double r, double t, double y) { return c.add(Math.cos(t) * r, y, Math.sin(t) * r); }
    private static Vec3 dir(double t) { return new Vec3(Math.cos(t), 0, Math.sin(t)); }

    static void draw(Telegraph.Pen pen, WeaponMarks.Fx f, float age, float pt) {
        Fx x = new Fx(pen, f, age, pt);
        int k = (int) f.v[1];
        if (k >= com.ohm.combat.Powers.TREE) { NovaShapes.draw(x, (int) f.v[0], k); return; } // 0.10.7
        switch ((int) f.v[0]) {
            case 1 -> {
                switch (k) {
                    case 3 -> feint(x); case 4 -> low(x); case 5 -> plume(x); case 6 -> plumb(x); case 7 -> bow(x); case 8 -> margin(x);
                    case 9 -> facet(x); case 10 -> counter(x); case 11 -> wire(x); case 12 -> prisms(x); case 13 -> sky(x); case 14 -> stars(x);
                    default -> { }
                }
            }
            case 2 -> {
                switch (k) {
                    case 3 -> stray(x); case 4 -> temper(x); case 5 -> graft(x); case 6 -> bark(x); case 7 -> dew(x); case 8 -> breath(x);
                    case 9 -> trail(x); case 10 -> path(x); case 11 -> valve(x); case 12 -> sun(x); case 13 -> grove(x); case 14 -> tide(x);
                    default -> { }
                }
            }
            default -> {
                switch (k) {
                    case 3 -> claw(x); case 4 -> taut(x); case 5 -> shoulder(x); case 6 -> shed(x); case 7 -> dash(x); case 8 -> stone(x);
                    case 9 -> pulse(x); case 10 -> reply(x); case 11 -> swap(x); case 12 -> hunt(x); case 13 -> bastion(x); case 14 -> ancient(x);
                    default -> { }
                }
            }
        }
    }

    // ================================================================== Aethr: o ar tem dobra, peso e memória
    /** Silhueta deixada no espaço: tronco, cabeça e a arma, em fatias que se desencontram. */
    private static void ghost(Fx x, Vec3 p, Vec3 lean, int fill, int edge, float o) {
        for (int i = 0; i < 7; i++) {
            double y = 0.12 + i * 0.25, w = i == 6 ? 0.15 : i > 3 ? 0.30 : 0.19;
            Vec3 c = p.add(0, y, 0).add(lean.scale((i % 2 == 0 ? 1 : -1) * 0.02 * x.age)), u = lean.scale(w);
            x.pen.quad(c.add(u).add(0, 0.11, 0), c.add(u).add(0, -0.11, 0), c.subtract(u).add(0, -0.11, 0), c.subtract(u).add(0, 0.11, 0), fill, o * 0.45f);
            x.pen.tube(c.add(u).add(0, 0.11, 0), c.add(u).add(0, -0.11, 0), 0.018, 0.018, edge, o, 0);
            x.pen.tube(c.subtract(u).add(0, 0.11, 0), c.subtract(u).add(0, -0.11, 0), 0.018, 0.018, edge, o, 0);
        }
    }

    private static void feint(Fx x) { // a silhueta fica, o corpo escorrega por uma dobra
        ghost(x, x.at, x.s, NIGHT, IVORY, x.out);
        ghost(x, x.at.add(x.d.scale(x.far * x.go(5) * 0.5)), x.s, VIOLET, VIOLET, x.out * 0.5f);
        lens(x.pen, x.at.add(0, 0.9, 0), x.d, UP, x.far * x.go(4), 0.5 * Math.sin(Math.PI * Mth.clamp(x.age / 14, 0, 1)), NIGHT, x.out * 0.6f, IVORY, x.out);
        for (int i = 0; i < 5; i++) WeaponShapes.diamond(x.pen, x.at.add(x.d.scale(x.far * i / 4)).add(0, 0.3 + 0.35 * (i % 3), 0), 0.12, x.age * 0.3 + i, x.out);
    }

    private static void low(Fx x) { // o eixo desce à canela
        if (x.phase == 0) {
            for (int h = -1; h <= 1; h += 2) WeaponShapes.crescent(x.pen, x.me.add(0, 0.22, 0), x.mine.scale(h), x.side, 0.95 - 0.1 * Math.sin(x.age * 0.3), 0.9, 0.12, 0.01, h > 0 ? IVORY : VIOLET, x.hold * 0.9f, 0, 1, 16);
            Vec3[] b = x.blade(false);
            Vec3 k = x.me.add(x.mine.scale(0.9)).add(0, 0.22, 0);
            SpellMarks.light(x.pen, b[1], k, 0.03, VIOLET, x.hold * 0.7f); // a ponta já dobrou para baixo
            WeaponShapes.diamond(x.pen, k, 0.14, x.age * 0.2, x.hold);
            return;
        }
        Vec3 c = x.at.add(0, 0.25, 0);
        float g = x.go(6);
        for (int i = 0; i < 3; i++) WeaponShapes.crescent(x.pen, c.add(0, 0.02 * i, 0), x.d, x.s, x.far * Math.max(0.15, g - 0.14 * i), 0.62, 0.32 - 0.08 * i, 0.01, i == 0 ? IVORY : i == 1 ? NIGHT : VIOLET, x.out * (i == 1 ? 0.7f : 0.95f), 0, 1, 22);
        for (int i = -3; i <= 3; i++) { Vec3 w = x.d.scale(Math.cos(i * 0.19)).add(x.s.scale(Math.sin(i * 0.19))); lens(x.pen, x.at.add(0, 0.03, 0), w, SpellMarks.side(w), x.far * g, 0.05, NIGHT, x.out, VIOLET, x.out * 0.8f); }
    }

    /** Pena de luz: duas lâminas finas com haste. */
    private static void feather(Fx x, Vec3 p, double turn, double size, float o) {
        Vec3 w = new Vec3(Math.cos(turn), 0.35 * Math.sin(turn * 1.7), Math.sin(turn)).scale(size), u = new Vec3(0, size * 0.28, 0);
        x.pen.quad(p, p.add(w.scale(0.5)).add(u), p.add(w), p.add(w.scale(0.4)), IVORY, o * 0.85f);
        x.pen.quad(p, p.add(w.scale(0.5)).subtract(u), p.add(w), p.add(w.scale(0.4)), VIOLET, o * 0.6f);
        x.pen.tube(p.subtract(w.scale(0.25)), p.add(w), 0.012, 0.004, IVORY, o, 0.01);
    }

    private static void plume(Fx x) { // o corpo pesa como pena
        if (x.phase == 0) {
            Vec3 was = x.at;
            for (int i = 1; i <= 12; i++) { double k = i / 12.0; Vec3 p = x.at.lerp(x.to, k).add(0, 1.3 * Math.sin(Math.PI * k), 0); if (x.go(8) >= k) { x.pen.tube(was, p, 0.03, 0.03, i % 2 == 0 ? VIOLET : IVORY, x.out, 0); if (i % 2 == 0) feather(x, p.add(0, -0.03 * x.age, 0), i + x.age * 0.12, 0.42, x.out); } was = p; }
            hexagon(x.pen, x.to.add(0, 0.05, 0), 0.9, 0.05, x.age * 0.05, IVORY, x.hold);
            for (int h = -1; h <= 1; h += 2) for (int i = 0; i < 4; i++) if (!x.close) feather(x, x.me.add(x.side.scale(h * 0.3)).add(0, 1.25, 0), Math.atan2(x.side.z * h, x.side.x * h) + 0.3 * (i - 1.5), 1.0 - 0.14 * i, x.out); // asas por um instante
            return;
        }
        hexagon(x.pen, x.at.add(0, 0.05, 0), 0.5 + 2.2 * x.go(6), 0.16, 0, IVORY, x.out);
        for (int i = 0; i < 12; i++) { double t = i * Math.PI / 6; feather(x, ring(x.at, 0.6 + 0.16 * x.age, t, 0.15 + (0.12 + 0.06 * x.r(i)) * x.age - 0.007 * x.age * x.age), t + x.age * 0.2, 0.4, x.out); }
    }

    private static void plumb(Fx x) { // fio de prumo: a força entra pela cabeça e sai pelos pés
        if (x.phase == 0) {
            hexagon(x.pen, x.me.add(0, 0.04, 0), 0.75 + 0.05 * Math.sin(x.age * 0.25), 0.07, 0, IVORY, x.hold);
            hexagon(x.pen, x.me.add(0, 0.05, 0), 1.15 - 0.4 * ((x.age * 0.06) % 1), 0.04, 0, VIOLET, x.hold * 0.8f);
            for (int i = 0; i < 6; i++) { Vec3 p = ring(x.me, 0.75, i * Math.PI / 3, 0); x.pen.tube(p, p.add(0, 0.34, 0), 0.03, 0.004, i % 2 == 0 ? IVORY : VIOLET, x.hold, 0); }
            if (!x.close) { Vec3 t = x.me.add(0, 2.9, 0), w = x.me.add(0, 2.25 + 0.05 * Math.sin(x.age * 0.2), 0); x.pen.tube(t, w, 0.012, 0.012, IVORY, x.hold, 0); shard(x.pen, w, 0.2, x.age * 0.05, STONE, IVORY, x.hold); }
            return;
        }
        double h = Math.max(0, 2.2 * (1 - x.age / 5));
        for (int i = 0; i < 8; i++) { double t = i * Math.PI / 4; Vec3 p = ring(x.at, 0.6, t, h); x.pen.tube(p.add(0, 0.9, 0), p, 0.004, 0.05, i % 2 == 0 ? IVORY : VIOLET, x.out, 0); }
        if (x.age > 3) for (int i = 0; i < 9; i++) { Vec3 w = dir(i * Math.PI * 2 / 9 + 0.2 * x.r(i)); lens(x.pen, x.at.add(0, 0.04, 0), w, SpellMarks.side(w), x.a * x.go(3, 4), 0.12, NIGHT, x.out, IVORY, x.out); shard(x.pen, x.at.add(w.scale(x.a * 0.6)).add(0, 0.7 * Math.sin(Math.PI * x.go(3, 10)), 0), 0.17, i, STONE, VIOLET, x.out); }
    }

    private static void bow(Fx x) { // o golpe leva o corpo de volta por um arco
        if (x.phase == 0) {
            Vec3 b = x.me.subtract(x.mine.scale(1.7)).add(0, 0.1, 0), was = x.me.add(0, 0.95, 0).subtract(x.mine.scale(0.25));
            for (int i = 1; i <= 10; i++) { double k = i / 10.0; Vec3 p = x.me.add(0, 0.95, 0).subtract(x.mine.scale(0.25)).lerp(b, k).add(x.side.scale(Math.sin(Math.PI * k) * 0.7)); x.pen.tube(was, p, 0.022, 0.022, i % 2 == 0 ? IVORY : VIOLET, x.hold, 0); was = p; }
            hexagon(x.pen, b, 0.42, 0.05, x.age * 0.06, IVORY, x.hold);
            WeaponShapes.diamond(x.pen, b.add(0, 0.35, 0), 0.16, x.age * 0.2, x.hold);
            return;
        }
        Vec3 was = x.at.add(0, 0.9, 0);
        for (int i = 1; i <= 12; i++) { double k = i / 12.0; if (k > x.go(5)) break; Vec3 p = x.at.lerp(x.to, k).add(x.s.scale(Math.sin(Math.PI * k) * 0.8)).add(0, 0.9, 0); x.pen.quad(was.add(0, 0.6, 0), p.add(0, 0.6, 0), p.add(0, -0.6, 0), was.add(0, -0.6, 0), i % 2 == 0 ? NIGHT : VIOLET, x.out * 0.45f); SpellMarks.light(x.pen, was.add(0, 0.6, 0), p.add(0, 0.6, 0), 0.03, IVORY, x.out); SpellMarks.light(x.pen, was.add(0, -0.6, 0), p.add(0, -0.6, 0), 0.03, IVORY, x.out); was = p; }
        ghost(x, x.at, x.s, NIGHT, VIOLET, x.out * 0.7f);
    }

    private static void margin(Fx x) { // um pedaço de chão que já é seu
        if (x.phase == 0) {
            Vec3 c = x.at.add(0, 0.04, 0);
            hexagon(x.pen, c, x.a, 0.07, 0, IVORY, x.hold);
            hexagon(x.pen, c, x.a * 0.72, 0.03, x.age * 0.02, VIOLET, x.hold);
            for (int i = 0; i < 6; i++) { Vec3 p = ring(c, x.a, i * Math.PI / 3, 0), q = ring(c, x.a, (i + 1) * Math.PI / 3, 0); double h = 0.55 + 0.1 * Math.sin(x.age * 0.15 + i); x.pen.tube(p, p.add(0, h, 0), 0.03, 0.01, IVORY, x.hold, 0); x.pen.quad(p, p.add(0, h, 0), q.add(0, h, 0), q, i % 2 == 0 ? VIOLET : NIGHT, x.hold * 0.18f); }
            if (x.me.distanceTo(x.at) > 0.8) SpellMarks.dashes(x.pen, c.add(0, 0.1, 0), x.me.add(0, 0.1, 0), x.age, x.hold * 0.8f);
            return;
        }
        lens(x.pen, x.at.add(0, 0.9, 0), x.d, UP, x.far * x.go(4), 0.7, NIGHT, x.out * 0.6f, IVORY, x.out);
        ghost(x, x.at, x.s, VIOLET, IVORY, x.out * 0.6f);
        hexagon(x.pen, x.to.add(0, 0.05, 0), 0.4 + 1.3 * x.go(6), 0.12, x.age * 0.08, IVORY, x.out);
    }

    private static void facet(Fx x) { // a parede vira espelho; o golpe entra e sai em outro rumo
        if (x.phase == 0) {
            Vec3 n = x.to, u = Math.abs(n.y) > 0.5 ? new Vec3(1, 0, 0) : UP, w = n.cross(u).normalize();
            for (int q = 0; q < 2; q++) { Vec3 was = null; for (int i = 0; i <= 6; i++) { double t = i * Math.PI / 3 + (q == 0 ? 0 : x.age * 0.03), r = x.a * (q == 0 ? 1 : 0.62); Vec3 p = x.at.add(w.scale(Math.cos(t) * r)).add(u.scale(Math.sin(t) * r)); if (was != null) { x.pen.tube(was, p, 0.035, 0.035, q == 0 ? IVORY : VIOLET, x.hold, 0.02); if (q == 0) x.pen.quad(x.at, was, p, p, i % 2 == 0 ? NIGHT : VIOLET, x.hold * 0.35f); } was = p; } }
            WeaponShapes.diamond(x.pen, x.at.add(n.scale(0.3 + 0.06 * Math.sin(x.age * 0.2))), 0.2, x.age * 0.1, x.hold);
            return;
        }
        Vec3 tip = x.at.add(x.d.scale(x.far * x.go(3)));
        SpellMarks.light(x.pen, x.at, tip, 0.09, IVORY, x.out);
        lens(x.pen, x.at, x.d, UP, x.far * x.go(3), 0.32, NIGHT, x.out * 0.6f, VIOLET, x.out);
        for (int i = 0; i < 8; i++) { double t = i * Math.PI / 4; Vec3 w = x.s.scale(Math.cos(t)).add(0, Math.sin(t), 0); shard(x.pen, x.at.add(w.scale(0.2 + 0.12 * x.age)).add(x.d.scale(0.05 * x.age)), 0.16, t + x.age * 0.2, 0xDCCBFF, IVORY, x.out); }
        WeaponShapes.halo(x.pen, tip, x.s, UP, 0.25 + 0.09 * x.age, 0.05, IVORY, x.out, 6);
    }

    private static void counter(Fx x) { // duas massas trocam de lugar
        if (x.phase == 0) {
            double t = x.age * 0.12;
            Vec3 a = ring(x.me, 0.95, t, 1.0 + 0.15 * Math.sin(t * 2)), b = ring(x.me, 0.95, t + Math.PI, 0.8);
            shard(x.pen, a, 0.32, t, STONE, IVORY, x.hold);
            shard(x.pen, b, 0.16, -t, 0xDCCBFF, VIOLET, x.hold);
            WeaponShapes.halo(x.pen, x.me.add(0, 0.9, 0), new Vec3(1, 0.1, 0).normalize(), new Vec3(0, 0, 1), 0.95, 0.025, VIOLET, x.hold * 0.8f, 24);
            return;
        }
        Vec3 up = new Vec3(0, 0.9, 0), a = x.at.add(up), b = x.to.add(up);
        for (int h = -1; h <= 1; h += 2) { Vec3 was = null; for (int i = 0; i <= 10; i++) { double k = i / 10.0; Vec3 p = a.lerp(b, k).add(x.s.scale(h * 0.6 * Math.sin(Math.PI * k))); if (was != null) x.pen.tube(was, p, 0.04, 0.04, h > 0 ? IVORY : VIOLET, x.out, 0); was = p; } double k = h > 0 ? x.go(6) : 1 - x.go(6); shard(x.pen, a.lerp(b, k).add(x.s.scale(h * 0.6 * Math.sin(Math.PI * k))), h > 0 ? 0.36 : 0.2, x.age * 0.3, STONE, IVORY, x.out); }
        if (x.age > 5) hexagon(x.pen, x.at.add(0, 0.05, 0), 0.4 + 0.2 * (x.age - 5), 0.14, 0, IVORY, x.out);
    }

    private static void wire(Fx x) { // corte guardado no ar, preso entre dois pontos
        Vec3 up = new Vec3(0, 0.45, 0), a = x.at.add(up), b = x.to.add(up);
        if (x.phase == 0) {
            x.pen.tube(x.at, x.at.add(0, 0.9, 0), 0.04, 0.01, IVORY, x.hold, 0);
            WeaponShapes.diamond(x.pen, x.at.add(0, 1.0, 0), 0.18, x.age * 0.15, x.hold);
            hexagon(x.pen, x.at.add(0, 0.04, 0), 0.4, 0.05, x.age * 0.05, VIOLET, x.hold);
            SpellMarks.dashes(x.pen, a, x.me.add(0, 0.45, 0), x.age, x.hold * 0.5f);
            return;
        }
        if (x.phase == 1) {
            for (Vec3 p : new Vec3[] {x.at, x.to}) { x.pen.tube(p, p.add(0, 0.95, 0), 0.05, 0.015, IVORY, x.hold, 0); WeaponShapes.diamond(x.pen, p.add(0, 1.02, 0), 0.15, x.age * 0.12, x.hold); }
            Vec3 was = a;
            for (int i = 1; i <= 16; i++) { double k = i / 16.0; Vec3 p = a.lerp(b, k).add(0, 0.05 * Math.sin(k * 9 + x.age * 1.4) * Math.sin(Math.PI * k), 0); x.pen.tube(was, p, 0.028, 0.028, IVORY, x.hold, 0.01); x.pen.tube(was.add(0, 0.07, 0), p.add(0, 0.07, 0), 0.012, 0.012, VIOLET, x.hold, 0); was = p; }
            x.pen.strip(x.at, x.to, x.s, 0.05, NIGHT, x.hold * 0.5f, 0.02);
            return;
        }
        Vec3 c = a.lerp(b, x.a); // rompe onde pisaram e as pontas chicoteiam
        for (int h = -1; h <= 1; h += 2) { Vec3 end = h < 0 ? a : b, was = end; for (int i = 1; i <= 8; i++) { double k = i / 8.0 * (1 - 0.5 * x.go(8)); Vec3 p = end.lerp(c, k).add(0, Math.sin(k * 6 + x.age * 1.2) * 0.35 * k, 0).add(x.s.scale(Math.cos(k * 7 + x.age) * 0.3 * k)); x.pen.tube(was, p, 0.035, 0.03, h < 0 ? IVORY : VIOLET, x.out, 0); was = p; } }
        lens(x.pen, c.add(0, -0.4, 0), UP, x.d, 2.0 * x.go(3), 0.35, NIGHT, x.out, IVORY, x.out);
    }

    /** Câmara de Prismas: três faces de pé e a saída marcada longe dali. */
    private static void prisms(Fx x) {
        if (x.phase == 20) {
            SpellMarks.light(x.pen, x.at, x.at.add(x.d.scale(x.far * x.go(3))), 0.08, IVORY, x.out);
            for (int i = 0; i < 3; i++) { double t = i * Math.PI * 2 / 3 + x.age * 0.1; Vec3 o = x.s.scale(Math.cos(t) * 0.22).add(0, Math.sin(t) * 0.22, 0); SpellMarks.light(x.pen, x.at.add(o), x.to.add(o.scale(3)).add(0, 0.8, 0), 0.03, i == 0 ? IVORY : VIOLET, x.out); }
            for (int i = 0; i < 9; i++) shard(x.pen, ring(x.to, 0.3 + 0.14 * x.age, i * 0.7, 0.4 + 0.9 * x.r(i)), 0.17, i + x.age * 0.2, 0xDCCBFF, IVORY, x.out);
            WeaponShapes.halo(x.pen, x.to.add(0, 1, 0), x.s, UP, 0.4 + 0.12 * x.age, 0.07, IVORY, x.out, 6);
            return;
        }
        int used = x.phase % 10;
        double spin = x.age * 0.035, r = 0.75;
        for (int i = 0; i < 3; i++) {
            float o = i < 3 - used ? x.hold : x.hold * 0.18f; // a face gasta apaga
            Vec3 p = ring(x.at, r, spin + i * Math.PI * 2 / 3, 0), q = ring(x.at, r, spin + (i + 1) * Math.PI * 2 / 3, 0);
            x.pen.quad(p.add(0, 0.95, 0), q.add(0, 0.95, 0), q.add(0, -0.95, 0), p.add(0, -0.95, 0), i == 0 ? VIOLET : i == 1 ? NIGHT : 0x8C78D8, o * 0.42f);
            x.pen.tube(p.add(0, 0.95, 0), p.add(0, -0.95, 0), 0.035, 0.035, IVORY, o, 0.01);
            for (int h = -1; h <= 1; h += 2) { x.pen.tube(p.add(0, 0.95 * h, 0), q.add(0, 0.95 * h, 0), 0.03, 0.03, IVORY, o, 0.01); x.pen.tube(p.add(0, 0.95 * h, 0), x.at.add(0, 1.45 * h, 0), 0.025, 0.01, VIOLET, o, 0); }
            for (int j = 1; j < 4; j++) x.pen.tube(p.lerp(q, 0.12).add(0, 0.95 - 0.47 * j, 0), p.lerp(q, 0.88).add(0, 1.1 - 0.47 * j, 0), 0.01, 0.01, IVORY, o * 0.6f, 0.01);
        }
        SpellMarks.crystal(x.pen, x.at, 0.34, x.age * 0.08, x.hold, 1);
        hexagon(x.pen, x.to.add(0, 0.05, 0), 0.8, 0.08, -x.age * 0.04, IVORY, x.hold);
        hexagon(x.pen, x.to.add(0, 0.06, 0), 0.5 - 0.3 * ((x.age * 0.04) % 1), 0.05, x.age * 0.04, VIOLET, x.hold);
        SpellMarks.crystal(x.pen, x.to.add(0, 0.8, 0), 0.22, -x.age * 0.1, x.hold, 1);
        SpellMarks.dashes(x.pen, x.at, x.to.add(0, 0.8, 0), x.age, x.hold * 0.45f);
    }

    /** Firmamento Quebrado: o chão se parte, sobe em espiral, vira céu e desaba de uma vez. */
    private static void sky(Fx x) {
        final float drop = x.life - 6; // o servidor fere aqui
        float up = SpellMarks.in(x.age, 34), fall = SpellMarks.in(Math.max(0, x.age - drop + 3), 3), o = SpellMarks.in(x.age, 4) * Mth.clamp((x.life - x.age) / 4, 0, 1);
        Vec3 c = x.at.add(0, 0.05, 0);
        hexagon(x.pen, c, x.a, 0.10, 0, IVORY, o);
        hexagon(x.pen, c, x.a * (1 - 0.8 * ((x.age * 0.035) % 1)), 0.07, x.age * 0.01, VIOLET, o * 0.7f);
        SpellMarks.disc(x.pen, c, x.a * 0.96, NIGHT, o * 0.34f * up);
        Vec3 first = null, was = null;
        for (int i = 0; i < 20; i++) {
            double q = x.a * (0.25 + 0.7 * x.r(i)), t = i * 2.4 + up * 1.6, h = (2.6 + 2.2 * x.r(i + 30)) * up * up * (1 - fall * fall);
            Vec3 p = ring(c, q, t, h + 0.1);
            shard(x.pen, p, 0.24 + 0.3 * x.r(i + 60), t + x.age * 0.05, STONE, i % 3 == 0 ? VIOLET : IVORY, o);
            if (up < 1) x.pen.tube(p.add(0, -0.25, 0), p.add(0, -0.25 - 0.7 * (1 - up), 0), 0.03, 0.002, VIOLET, o * 0.6f, 0);
            else if (fall > 0) x.pen.tube(p, p.add(0, 1.6, 0), 0.05, 0.002, IVORY, o, 0);
            if (i % 4 == 0 && up > 0.6f && fall == 0) { if (was != null) SpellMarks.light(x.pen, was, p, 0.02, IVORY, o * 0.8f); else first = p; was = p; } // as pedras maiores se ligam: um céu de verdade
        }
        if (first != null && was != null) SpellMarks.light(x.pen, was, first, 0.02, IVORY, o * 0.8f);
        for (int i = 0; i < 6; i++) { Vec3 w = dir(i * Math.PI / 3 + 0.4); lens(x.pen, c.add(w.scale(0.3)), w, SpellMarks.side(w), x.a * 0.9 * Math.max(0.4f * up, fall), 0.10 + 0.14 * fall, NIGHT, o, fall > 0 ? IVORY : VIOLET, o); }
        if (fall >= 1) for (int i = 0; i < 2; i++) hexagon(x.pen, c.add(0, 0.05 + 0.3 * i, 0), x.a * (0.6 + 0.12 * (x.age - drop)) - i * 0.5, 0.22, 0, IVORY, o);
    }

    private static void star(Fx x, Vec3 c, double r, float o) {
        for (int i = 0; i < 4; i++) { Vec3 w = dir(i * Math.PI / 2 + Math.PI / 4), v = SpellMarks.side(w); x.pen.quad(c.add(w.scale(r)), c.add(v.scale(r * 0.16)), c.subtract(w.scale(r * 0.1)), c.subtract(v.scale(r * 0.16)), i % 2 == 0 ? IVORY : VIOLET, o * 0.8f); }
        for (int i = 0; i < 8; i++) { Vec3 w = dir(i * Math.PI / 4); x.pen.tube(c.add(w.scale(r * 0.25)), c.add(w.scale(r * (i % 2 == 0 ? 0.6 : 0.8))), 0.02, 0.003, IVORY, o, 0.01); }
    }

    private static void stars(Fx x) { // o lugar de antes continua aceso, ligado por linhas de constelação
        if (x.phase == 3) {
            Vec3[] p = new Vec3[7];
            for (int i = 0; i < 7; i++) p[i] = x.at.lerp(x.to, i / 6.0).add(x.s.scale((i % 6 == 0 ? 0 : i % 2 == 0 ? 0.55 : -0.55))).add(0, 0.9 + 0.35 * (i % 3), 0);
            for (int i = 0; i < 7; i++) { if (x.go(7) * 6 < i) break; WeaponShapes.diamond(x.pen, p[i], 0.24, x.age * 0.2 + i, x.out); if (i > 0) SpellMarks.light(x.pen, p[i - 1], p[i], 0.05, i % 2 == 0 ? IVORY : VIOLET, x.out); }
            ghost(x, x.at, x.s, NIGHT, IVORY, x.out);
            for (Vec3 c : new Vec3[] {x.at, x.to}) { star(x, c.add(0, 0.06, 0), 0.8 + 0.18 * x.age, x.out); hexagon(x.pen, c.add(0, 0.05, 0), 0.5 + 0.2 * x.age, 0.09, 0, VIOLET, x.out); }
            return;
        }
        Vec3 c = x.at.add(0, 0.05, 0);
        star(x, c, 1.25 + 0.08 * Math.sin(x.age * 0.15), x.hold);
        SpellMarks.ring(x.pen, c, 1.3, 0.04, 1, VIOLET, x.hold);
        SpellMarks.ring(x.pen, c.add(0, 0.01, 0), 1.5, 0.07, Mth.clamp((x.life - x.age) / x.life, 0, 1), IVORY, x.hold); // quanto ainda dura
        Vec3 was = c.add(0, 1.6, 0);
        x.pen.tube(c, was, 0.03, 0.004, IVORY, x.hold, 0);
        for (int i = 0; i < 5; i++) { Vec3 p = ring(c, 0.7 + 0.35 * x.r(i), i * 1.9 + x.age * 0.02, 0.8 + 1.3 * x.r(i + 9)); WeaponShapes.diamond(x.pen, p, 0.09 + 0.05 * x.r(i + 3), x.age * 0.1, x.hold); SpellMarks.light(x.pen, was, p, 0.012, VIOLET, x.hold * 0.8f); was = p; }
        if (x.phase == 0 && x.me.distanceTo(x.at) > 1.5) SpellMarks.dashes(x.pen, c.add(0, 1, 0), x.me.add(0, 0.9, 0), x.age, x.hold * 0.6f);
    }

    // ================================================================== Orun: tudo vem de algum lugar e fica em outro
    private static void coals(Fx x, Vec3 c, double r, float o) { // brasa deitada: respira, não brilha chapado
        SpellMarks.disc(x.pen, c.add(0, 0.02, 0), r, COAL, o * 0.5f);
        for (int i = 0; i < 6; i++) { Vec3 p = ring(c, r * 0.75 * x.r(i), i * 2.4, 0.06); shard(x.pen, p, 0.11, i, COAL, i % 2 == 0 ? HOT : EMBER, o); flame(x.pen, p, 0.32 + 0.12 * Math.sin(x.age * 0.3 + i), (x.age + i * 3) % 14 + 1, x.id + i, o * 0.9f); }
    }
    private static void drop(Fx x, Vec3 p, double size, float o) { x.pen.tube(p, p.add(0, size, 0), size * 0.45, 0.002, 0xF2FAF6, o, 0.01); x.pen.tube(p, p.add(0, -size * 0.4, 0), size * 0.45, size * 0.1, SAP, o * 0.8f, 0); }

    private static void stray(Fx x) { // a fagulha quica três vezes e se deita
        double k = x.go(12);
        Vec3 was = x.at;
        for (int i = 1; i <= 24; i++) {
            double q = i / 24.0;
            Vec3 p = x.at.lerp(x.to, q).add(0, Math.abs(Math.sin(q * Math.PI * 3)) * 0.9 * (1 - 0.6 * q), 0);
            if (q <= k) x.pen.tube(was, p, 0.045 * q, 0.05 * q, q > k - 0.15 ? HOT : EMBER, Mth.clamp((22 - x.age) / 10, 0, 1), 0);
            if (q <= k && q > k - 0.05 && k < 1) { WeaponShapes.halo(x.pen, p, x.s, UP, 0.12, 0.12, HOT, 1, 8); for (int j = 0; j < 5; j++) x.pen.tube(p, p.add(dir(j * 1.3 + x.age).scale(0.3)).add(0, 0.2, 0), 0.03, 0.002, EMBER, 0.9f, 0); }
            was = p;
        }
        if (k >= 1) { coals(x, x.to, 0.5, x.hold); if (x.age < 20) SpellMarks.ring(x.pen, x.to.add(0, 0.05, 0), 0.3 + 0.12 * (x.age - 12), 0.06, 1, HOT, Mth.clamp((20 - x.age) / 8, 0, 1)); }
    }

    private static void temper(Fx x) { // aço quente mergulhado em água: camadas que se alternam na arma
        if (x.phase == 0) {
            Vec3[] b = x.blade(false);
            for (int i = 0; i < 8; i++) { double k = i / 8.0; Vec3 p = b[0].lerp(b[1], k), q = b[0].lerp(b[1], k + 0.125); boolean hot = ((int) (i + x.age * 0.15)) % 2 == 0; x.pen.tube(p, q, 0.06, 0.06, hot ? EMBER : STEAM, x.hold * (hot ? 0.85f : 0.55f), 0.02); if (hot) x.pen.tube(p, q, 0.02, 0.02, HOT, x.hold, 0.03); else puff(x.pen, p.add(0, -0.3, 0), 0.16, x.age + i, x.id + i, x.hold); }
            if (x.age < 16) for (int i = 0; i < 6; i++) drop(x, x.at.lerp(b[0], Mth.clamp(x.age / 12 - i * 0.05, 0, 1)).add(0, 0.5 * Math.sin(x.age * 0.3 + i), 0), 0.13, 1);
            return;
        }
        SpellMarks.ring(x.pen, x.at.add(0, 0.6, 0), 0.4 + 0.22 * x.age, 0.14, 1, 0xFFFFFF, x.out);
        for (int i = 0; i < 9; i++) { double t = i * 0.7; Vec3 w = dir(t); plate(x.pen, x.at.add(w.scale(0.35 + 0.09 * x.age)).add(0, 0.6 + 0.8 * x.r(i), 0), UP.scale(0.13), SpellMarks.side(w).scale(0.13), x.out * 0.7f); x.pen.tube(x.at.add(0, 0.9, 0), x.at.add(w.scale(1.1 * x.go(4))).add(0, 0.4 + x.r(i), 0), 0.05, 0.003, i % 2 == 0 ? HOT : STEAM, x.out, 0); puff(x.pen, x.at.add(w.scale(0.13 * x.age)), 0.5, x.age + i, x.id + i, x.out); }
    }

    private static void graft(Fx x) { // semente que espera água
        Vec3 c = x.body(x.a, x.at);
        double y = x.a < 0 ? 0.25 : x.tall(x.a, 1.6) * 0.6;
        if (x.phase == 0) {
            float beat = (float) Math.pow(Math.max(0, Math.sin(x.age * 0.16)), 4);
            Vec3 p = c.add(0, y, 0);
            for (int i = 0; i < 5; i++) { double t = i * Math.PI * 2 / 5 + x.age * 0.01; Vec3 w = dir(t).scale(0.16 + 0.05 * beat); x.pen.quad(p.add(0, 0.28, 0), p.add(w).add(0, 0.05, 0), p.add(0, -0.18, 0), p.add(w.scale(0.4)), i % 2 == 0 ? BARK : LEAF, x.hold); }
            x.pen.tube(p.add(0, 0.28, 0), p.add(0.05, 0.5 + 0.08 * beat, 0), 0.03, 0.004, SAP, x.hold, 0);
            for (int i = 0; i < 6; i++) { Vec3 q = ring(c, 0.45 + 0.1 * beat, i * Math.PI / 3, 0.03); x.pen.tube(new Vec3(c.x, q.y, c.z), q, 0.035, 0.004, BARK, x.hold, 0); }
            SpellMarks.ring(x.pen, c.add(0, 0.04, 0), 0.5 + 0.6 * ((x.age * 0.03) % 1), 0.03, 1, LEAF, x.hold * (1 - (x.age * 0.03f) % 1));
            if (x.age < 10) x.pen.tube(x.me.add(0, 1.1, 0), x.me.add(0, 1.1, 0).lerp(p, x.go(6)), 0.01, 0.035, SAP, 1 - x.age / 10, 0);
            return;
        }
        for (int i = 0; i < 9; i++) { Vec3 w = dir(i * 0.7); root(x.pen, x.at, x.at.add(w.scale(1.9)), 0.75, x.go(5), x.id + i, Math.min(1, x.out * 1.8f)); }
        for (int i = 0; i < 8; i++) { double t = i * Math.PI / 4; Vec3 p = x.at.add(0, 1.0 * x.go(5), 0), w = dir(t), v = SpellMarks.side(w).scale(0.24), e = p.add(w.scale(0.9 * x.go(3, 5))).add(0, 0.35, 0); x.pen.quad(p, p.lerp(e, 0.5).add(v), e, p.lerp(e, 0.5).subtract(v), i % 2 == 0 ? SAP : LEAF, x.out); } // a flor abre
    }

    private static void bark(Fx x) { // tábuas de casca abraçam o corpo
        Vec3 c = x.body(x.a, x.at);
        if (x.phase == 0) {
            boolean own = x.close && x.who != null && (int) x.a == x.who.getId();
            for (int i = 0; i < 9; i++) {
                double t = i * Math.PI * 2 / 9 + x.age * 0.008;
                float g = SpellMarks.in(Math.max(0, x.age - i * 0.7f), 5);
                Vec3 w = dir(t), p = c.add(w.scale(0.62 + 0.5 * (1 - g))).add(0, own ? 0.35 : 0.55 + 0.5 * (i % 3) * 0.8, 0), v = SpellMarks.side(w).scale(0.19), u = UP.scale(own ? 0.2 : 0.34);
                x.pen.quad(p.add(u).add(v.scale(0.7)), p.subtract(u).add(v), p.subtract(u).subtract(v), p.add(u).subtract(v.scale(0.7)), i % 2 == 0 ? BARK : 0x7A6244, x.hold * g);
                for (int j = -1; j <= 1; j++) x.pen.tube(p.add(u).add(v.scale(0.4 * j)).add(w.scale(0.02)), p.subtract(u).add(v.scale(0.5 * j)).add(w.scale(0.02)), 0.012, 0.012, j == 0 ? SAP : 0x3E3022, x.hold * g, 0.01);
                if (i % 2 == 0) leaf(x.pen, p.add(u), t, 0.2, x.hold * g);
            }
            for (int i = 0; i < 4; i++) root(x.pen, c.add(dir(i * 1.57 + 0.5).scale(1.1)), c.add(dir(i * 1.57).scale(0.45)), 0.18, x.go(8), x.id + i, x.hold);
            return;
        }
        for (int i = 0; i < 12; i++) { double t = i * 0.52; Vec3 w = dir(t).add(x.d.scale(0.5)).normalize(), p = x.at.add(w.scale(0.6 + (0.1 + 0.06 * x.r(i)) * x.age)).add(0, 0.5 + 1.2 * x.r(i + 5) + 0.05 * x.age - 0.008 * x.age * x.age, 0); shard(x.pen, p, 0.2, t + x.age * 0.3, BARK, SAP, x.out); leaf(x.pen, p, t + x.age * 0.4, 0.16, x.out); }
        x.pen.quad(x.at.add(x.d.scale(0.7)).add(x.s.scale(0.6)).add(0, 1.7, 0), x.at.add(x.d.scale(0.7)).add(x.s.scale(0.6)).add(0, 0.3, 0), x.at.add(x.d.scale(0.7)).subtract(x.s.scale(0.6)).add(0, 0.3, 0), x.at.add(x.d.scale(0.7)).subtract(x.s.scale(0.6)).add(0, 1.7, 0), BARK, x.out * 0.6f);
    }

    private static void dew(Fx x) { // orvalho sobe do chão e fica suspenso
        Vec3 c = x.at.add(0, 0.05, 0);
        SpellMarks.disc(x.pen, c, x.a, SAP, x.hold * 0.16f);
        for (int i = 0; i < 3; i++) { double q = (x.age * 0.02 + i / 3.0) % 1; SpellMarks.ring(x.pen, c.add(0, 0.01, 0), x.a * q, 0.03, 1, 0xF2FAF6, x.hold * (float) (1 - q)); }
        SpellMarks.ring(x.pen, c, x.a, 0.05, 1, LEAF, x.hold);
        for (int i = 0; i < 18; i++) { double t = i * 2.4, q = x.a * Math.sqrt((i + 0.5) / 18), h = (x.age * 0.012 * (0.6 + x.r(i)) + x.r(i + 20)) % 1; drop(x, ring(c, q, t, 0.1 + 1.1 * h), 0.09 + 0.05 * x.r(i + 40), x.hold * (float) Math.sin(Math.PI * h)); if (i % 3 == 0) { Vec3 g = ring(c, q, t, 0); x.pen.tube(g, g.add(0.03, 0.25, 0.03), 0.025, 0.002, LEAF, x.hold, 0); } }
        if (x.age < 18) for (int i = 0; i < 10; i++) { double k = Mth.clamp(x.age / 13 - i * 0.03, 0, 1); drop(x, x.to.lerp(x.at, k).add(0, 1.6 * Math.sin(Math.PI * k), 0), 0.14, 1); }
    }

    private static void breath(Fx x) { // o vapor empurra o corpo e apaga o lugar de onde saiu
        for (int i = 0; i < 12; i++) puff(x.pen, x.at.add(x.d.scale(x.far * x.go(5) * i / 12)).add(x.s.scale(0.5 * (x.r(i) - 0.5))).add(0, 0.7 * (i % 3) * 0.6, 0), 0.75 - 0.03 * i + 0.02 * x.age, x.age + i, x.id + i, x.out * 1.6f);
        for (int h = -1; h <= 1; h++) x.pen.tube(x.at.add(x.s.scale(0.3 * h)).add(0, 0.9 + 0.2 * h, 0), x.at.add(x.d.scale(x.far * x.go(4))).add(x.s.scale(0.1 * h)).add(0, 0.9 + 0.2 * h, 0), 0.05, 0.01, 0xFFFFFF, x.out, 0);
        for (int i = 0; i < 7; i++) { Vec3 w = x.d.scale(-1).add(dir(i * 0.9).scale(0.7)).normalize(); x.pen.tube(x.at.add(0, 0.5, 0), x.at.add(0, 0.5, 0).add(w.scale(1.3 * x.go(4))), 0.07, 0.004, i % 2 == 0 ? HOT : STEAM, x.out, 0); }
        SpellMarks.ring(x.pen, x.at.add(0, 0.05, 0), 0.4 + 0.14 * x.age, 0.1, 1, STEAM, x.out);
    }

    private static void trail(Fx x) { // calor que pinga da arma e fica no chão
        if (x.phase == 0) {
            Vec3[] b = x.blade(false);
            x.pen.tube(b[0], b[1], 0.07, 0.05, EMBER, x.hold * 0.6f, 0.02);
            x.pen.tube(b[0], b[1], 0.02, 0.02, HOT, x.hold, 0.03);
            for (int i = 0; i < 6; i++) { double k = (x.age * 0.06 + i / 6.0) % 1; Vec3 p = b[0].lerp(b[1], 0.3 + 0.7 * x.r(i)); p = new Vec3(p.x, p.y - k * k * 1.3, p.z); x.pen.tube(p, p.add(0, 0.14, 0), 0.035, 0.002, k < 0.5 ? HOT : EMBER, x.hold * (float) (1 - k), 0); }
            return;
        }
        double go = x.go(6);
        x.pen.strip(x.at, x.at.add(x.d.scale(x.far * go)), x.s, x.a, COAL, x.hold * 0.6f, 0.03);
        x.pen.strip(x.at, x.at.add(x.d.scale(x.far * go)), x.s, x.a * 0.25, EMBER, x.hold * 0.8f, 0.04);
        int n = (int) Math.ceil(x.far / 0.45);
        for (int i = 0; i < n * go; i++) { Vec3 p = x.at.add(x.d.scale(x.far * (i + 0.5) / n)).add(x.s.scale((x.r(i) - 0.5) * x.a * 1.6)); flame(x.pen, p, 0.4 + 0.25 * Math.sin(x.age * 0.25 + i), (x.age + i * 2) % 16 + 1, x.id + i, x.hold); if (i % 3 == 0) shard(x.pen, p.add(0, 0.05, 0), 0.12, i, COAL, HOT, x.hold); }
    }

    private static void path(Fx x) { // duas raízes abrem passagem e a folhagem se inclina para onde se vai
        float g = x.go(10);
        for (int h = -1; h <= 1; h += 2) root(x.pen, x.at.add(x.s.scale(h * x.a)), x.to.add(x.s.scale(h * x.a)), 0.34, g, x.id + h * 5, x.hold);
        x.pen.strip(x.at, x.at.add(x.d.scale(x.far * g)), x.s, x.a * 0.8, LEAF, x.hold * 0.16f, 0.02);
        for (int i = 0; i < 9; i++) { double k = (i + 0.5) / 9; if (k > g) break; Vec3 c = x.at.add(x.d.scale(x.far * k)).add(0, 0.05, 0), tip = c.add(x.d.scale(0.4)); float on = (float) Math.pow(Math.max(0, Math.sin(x.age * 0.15 - i * 0.7)), 2); for (int h = -1; h <= 1; h += 2) x.pen.tube(c.add(x.s.scale(h * 0.4)), tip, 0.035, 0.02, SAP, x.hold * (0.35f + 0.65f * on), 0); leaf(x.pen, c.add(x.s.scale(i % 2 == 0 ? x.a : -x.a)).add(0, 0.2, 0), Math.atan2(x.d.z, x.d.x) + 0.3 * Math.sin(x.age * 0.1 + i), 0.3, x.hold); }
    }

    private static void valve(Fx x) { // pressão que cresce em três medidas
        if (x.phase >= 10) {
            int rings = x.phase - 10;
            for (int i = 0; i < rings; i++) {
                float a = Math.max(0, x.age - i * 2);
                double far = x.a * SpellMarks.in(a, 6);
                float o = SpellMarks.out(a, x.life - i * 2);
                WeaponShapes.halo(x.pen, x.at.add(x.d.scale(far)).add(0, 1, 0), x.s, UP, 0.35 + far * 0.32, 0.12, i % 2 == 0 ? 0xFFFFFF : HOT, o, 22);
                for (int j = 0; j < 8; j++) { double t = j * Math.PI / 4; puff(x.pen, x.at.add(x.d.scale(far)).add(x.s.scale(Math.cos(t) * (0.3 + far * 0.3))).add(0, 0.65 + Math.sin(t) * (0.3 + far * 0.3), 0), 0.5, x.age + j, x.id + j, o); }
            }
            SpellMarks.light(x.pen, x.at.add(0, 1, 0), x.at.add(x.d.scale(x.a * x.go(4))).add(0, 1, 0), 0.06, HOT, x.out);
            return;
        }
        int full = Math.min(3, 1 + (int) (x.age / 20));
        Vec3 c = x.me.add(x.mine.scale(0.6)).add(0, x.close ? 0.7 : 1.1, 0);
        double tight = 1 - (x.age % 20) / 20;
        for (int i = 0; i < 3; i++) { WeaponShapes.halo(x.pen, c, x.side, UP, 0.26 + 0.13 * i, i < full ? 0.05 : 0.015, i < full ? HOT : STEAM, x.hold * (i < full ? 1 : 0.5f), 18); }
        WeaponShapes.halo(x.pen, c, x.side, UP, 0.2 + 0.75 * tight, 0.03, 0xFFFFFF, x.hold * (float) (1 - tight), 18);
        for (int i = 0; i < 4 + full * 2; i++) { double t = i * 2.4 + x.age * 0.05 * full; puff(x.pen, x.me.add(dir(t).scale(0.5 + 0.35 * tight)).add(0, 0.2 + 0.2 * (i % 3), 0), 0.26, x.age + i, x.id + i, x.hold); }
    }

    /** Sol de Oficina: um disco de forja acima do ombro; cada acerto arranca dele uma brasa que cai no alvo. */
    private static void sun(Fx x) {
        if (x.phase >= 10) {
            Vec3 from = x.to.add(0, 2.6, 0);
            if (x.age < 8) { Vec3 p = from.lerp(x.at.add(0, 0.3, 0), x.go(4)); SpellMarks.light(x.pen, from, p, 0.10, EMBER, 1 - x.age / 8); WeaponShapes.halo(x.pen, p, x.s, UP, 0.3, 0.3, HOT, 1 - x.age / 8, 12); }
            float burst = SpellMarks.out(Math.max(0, x.age - 3), 18);
            if (x.age > 3 && x.age < 21) { for (int i = 0; i < 10; i++) { Vec3 w = dir(i * 0.63); x.pen.tube(x.at.add(0, 0.4, 0), x.at.add(w.scale(x.a * 0.8 * x.go(3, 5))).add(0, 0.5 + 0.9 * (i % 2), 0), 0.12, 0.004, i % 2 == 0 ? HOT : EMBER, burst, 0); flame(x.pen, x.at.add(w.scale(1.1)), 1.3, x.age - 3, x.id + i, burst); } SpellMarks.ring(x.pen, x.at.add(0, 0.06, 0), x.a * x.go(3, 6), 0.18, 1, HOT, burst); }
            if (x.age > 6) coals(x, x.at, 0.7, x.hold);
            return;
        }
        float rise = x.phase == 0 ? x.go(12) : 1;
        Vec3 c = x.me.add(x.side.scale(-0.55)).subtract(x.mine.scale(x.close ? -1.6 : 0.35)).add(0, 1.2 + (x.close ? 1.7 : 1.25) * rise, 0);
        double r = 0.42 - 0.07 * x.phase;
        Vec3 u = x.side, v = UP;
        WeaponShapes.halo(x.pen, c, u, v, r * 1.05, r * 1.05, EMBER, x.hold * 0.8f, 24);
        WeaponShapes.halo(x.pen, c.add(x.mine.scale(0.02)), u, v, r * 0.72, r * 0.72, HOT, x.hold, 20);
        WeaponShapes.halo(x.pen, c, v, x.mine, r * 0.9, 0.05, EMBER, x.hold, 20);
        for (int i = 0; i < 12; i++) { double t = i * Math.PI / 6 + x.age * 0.03; Vec3 w = u.scale(Math.cos(t)).add(v.scale(Math.sin(t))); double k = i % 2 == 0 ? 0.32 : 0.18; x.pen.tube(c.add(w.scale(r * 1.15)), c.add(w.scale(r * 1.15 + k + 0.05 * Math.sin(x.age * 0.3 + i))), 0.06, 0.004, i % 2 == 0 ? HOT : EMBER, x.hold, 0); }
        for (int i = 0; i < 3; i++) { double t = i * Math.PI * 2 / 3 - x.age * 0.05; Vec3 p = c.add(u.scale(Math.cos(t) * r * 1.9)).add(v.scale(Math.sin(t) * r * 1.9)); if (i < 3 - x.phase) { shard(x.pen, p, 0.15, t, COAL, HOT, x.hold); flame(x.pen, p, 0.25, x.age % 10 + 1, x.id + i, x.hold); } } // as brasas que faltam
        if (rise < 1) for (int i = 0; i < 8; i++) { double t = i * Math.PI / 4 + x.age * 0.3; Vec3 p = ring(x.me, 1.4 * (1 - rise), t, 0.1 + 1.6 * rise); x.pen.tube(p, p.add(0, 0.35, 0), 0.05, 0.003, i % 2 == 0 ? HOT : EMBER, x.hold, 0); }
    }

    /** Bosque de Vapor: sete troncos rompem o piso, fecham copa e respiram névoa. */
    private static void grove(Fx x) {
        float o = SpellMarks.in(x.age, 3) * Mth.clamp((x.life - x.age) / 14, 0, 1);
        final int n = 7;
        for (int i = 0; i < n; i++) {
            double t = i * Math.PI * 2 / n + 0.4 * (x.r(i) - 0.5), tall = 2.5 + 0.8 * x.r(i + 9);
            float g = SpellMarks.in(Math.max(0, x.age - i * 1.2f), 9);
            Vec3 b = ring(x.at, x.a, t, 0), was = b;
            for (int j = 1; j <= 6; j++) {
                double k = j / 6.0;
                if (k > g) break;
                Vec3 p = ring(x.at, x.a * (1 - 0.32 * k * k), t + 0.22 * Math.sin(k * 3 + i), tall * k).add(dir(t + 1.6).scale(0.05 * Math.sin(x.age * 0.06 + i) * k));
                double w = 0.17 * (1.1 - 0.75 * k);
                x.pen.tube(was, p, w + 0.03, w, BARK, o, 0);
                x.pen.tube(was.add(dir(t).scale(-w)), p.add(dir(t).scale(-w)), 0.022, 0.018, SAP, o * 0.9f, 0.02);
                if (j > 3) for (int q = 0; q < 3; q++) { double z = q * 2.1 + i + j; Vec3 e = p.add(dir(z).scale(0.5)).add(0, 0.22, 0); x.pen.tube(p, e, 0.035, 0.006, BARK, o, 0); leaf(x.pen, e, z, 0.34, o); leaf(x.pen, p.lerp(e, 0.6), z + 1, 0.28, o); }
                was = p;
            }
            for (int q = 0; q < 2; q++) root(x.pen, b, b.add(dir(t + (q == 0 ? 0.9 : -0.9)).scale(0.9)), 0.2, g, x.id + i * 3 + q, o);
        }
        for (int i = 0; i < 14; i++) { double q = x.a * Math.sqrt((i + 0.5) / 14); puff(x.pen, ring(x.at, q, i * 2.4 + x.age * 0.012, 0), 0.62, x.age + i * 4, x.id + i, o * SpellMarks.in(Math.max(0, x.age - 12), 10)); }
        SpellMarks.ring(x.pen, x.at.add(0, 0.05, 0), x.a, 0.05, x.go(8), LEAF, o);
        for (int i = 0; i < 6; i++) { double k = (x.age * 0.02 + i / 6.0) % 1; leaf(x.pen, ring(x.at, x.a * 0.8 * x.r(i + 50), i * 1.9 + x.age * 0.03, 2.6 * (1 - k)), x.age * 0.15 + i, 0.18, o * (float) Math.sin(Math.PI * k)); }
    }

    /** Maré de Merrow: a crista leva fogo nas costas e deixa o mangue no rastro. */
    private static void tide(Fx x) {
        Vec3 c = x.at.add(0, 0.05, 0);
        if (x.phase == 9) { // caminho mostrado antes de confirmar
            for (int h = -1; h <= 1; h += 2) SpellMarks.dashes(x.pen, c.add(x.s.scale(h * x.a)), c.add(x.s.scale(h * x.a)).add(x.d.scale(x.far)), x.age, x.hold);
            for (int i = 0; i < 5; i++) { Vec3 p = c.add(x.d.scale(x.far * ((i + (x.age * 0.04) % 1) / 5))); for (int h = -1; h <= 1; h += 2) x.pen.tube(p.add(x.s.scale(h * 0.6)), p.add(x.d.scale(0.5)), 0.05, 0.03, i % 2 == 0 ? STEAM : SAP, x.hold * 0.8f, 0); }
            return;
        }
        float run = SpellMarks.in(x.age, 22), o = Mth.clamp((x.life - x.age) / 40, 0, 1), crest = Mth.clamp((28 - x.age) / 6, 0, 1);
        double at = x.far * run;
        if (crest > 0) for (int layer = 0; layer < 4; layer++) { // a crista se enrola para a frente
            Vec3 was = null, low = null;
            for (int i = 0; i <= 14; i++) {
                double q = -1 + i / 7.0, h = (1.35 - 0.28 * layer) * (1 - 0.35 * q * q) * (0.85 + 0.15 * Math.sin(i * 1.3 + x.age * 0.5)) * Math.min(1, run * 4);
                Vec3 b = c.add(x.d.scale(at - 0.35 * layer - 0.5 * q * q)).add(x.s.scale(q * x.a)), t = b.add(0, h, 0).add(x.d.scale(0.45 * h));
                if (was != null) { x.pen.quad(low, was, t, b, layer == 0 ? 0xF2FAF6 : layer == 1 ? STEAM : layer == 2 ? SAP : EMBER, crest * (layer == 0 ? 0.42f : 0.38f)); x.pen.tube(was, t, 0.05, 0.05, layer == 3 ? HOT : 0xFFFFFF, crest, 0); }
                if (layer == 3 && i % 2 == 0) flame(x.pen, t, 0.7, x.age % 9 + 1, x.id + i, crest);
                if (layer == 0 && i % 2 == 1) drop(x, t.add(x.d.scale(0.3)).add(0, 0.25 * x.r(i + (int) x.age), 0), 0.16, crest);
                was = t;
                low = b;
            }
        }
        x.pen.strip(c, c.add(x.d.scale(at)), x.s, x.a, SAP, o * 0.18f, 0.01);
        for (int i = 0; i < 16; i++) { double k = (i + 0.5) / 16; if (k > run) break; Vec3 p = c.add(x.d.scale(x.far * k)).add(x.s.scale((x.r(i) - 0.5) * 2 * x.a)); if (i % 4 == 0) root(x.pen, p, p.add(x.d.scale(1.3)).add(x.s.scale(x.r(i + 5) - 0.5)), 0.5, SpellMarks.in(Math.max(0, x.age - (float) k * 22), 8), x.id + i, o); else if (i % 4 == 1) flame(x.pen, p, 0.4, (x.age + i) % 12 + 1, x.id + i, o); else puff(x.pen, p, 0.5, x.age + i, x.id + i, o * 0.8f); }
    }

    // ================================================================== Nhar: o corpo é a arma
    private static void claw(Fx x) { // apoio de lado, quatro dedos no chão
        for (int i = -1; i <= 2; i++) { Vec3 o = x.s.scale(0.16 * i); x.pen.strip(x.at.add(o), x.at.add(o).add(x.d.scale(x.far * x.go(3))), x.s, 0.035, HORN, x.out, 0.03); hook(x.pen, x.at.add(o).add(x.d.scale(x.far * x.go(3))).add(0, 0.12, 0), x.d.add(0, 0.2, 0).normalize(), 0.4, BONE, x.out); }
        fiber(x.pen, x.at.add(0, 0.9, 0), x.at.add(x.d.scale(x.far * x.go(4))).add(0, 0.7, 0), 0.16, x.age, x.out);
        for (int i = 0; i < 3; i++) WeaponShapes.crescent(x.pen, x.to.add(0, 0.75 + 0.22 * i, 0), x.s.scale(-x.a), x.d, 0.9 - 0.08 * i, 1.0, 0.1, 0, i == 1 ? SINEW : BONE, x.out, 0, x.go(i, 4), 14);
        for (int i = 0; i < 4; i++) WeaponShapes.chip(x.pen, x.at.add(0, 0.1, 0), 0.07, x.id + i, x.age, HORN, x.out);
    }

    /** Fibra Tensa: o feixe do braço afina e clareia; quando aperta de verdade o anel fecha. */
    private static void taut(Fx x) {
        if (x.phase == 0) {
            boolean now = x.age >= 14 && x.age <= 28;
            double r = now ? 0.045 : x.age < 14 ? 0.18 - 0.0095 * x.age : 0.05 + 0.01 * (x.age - 28);
            Vec3[] b = x.blade(false);
            Vec3 sh = x.me.add(0, 1.35, 0).add(x.side.scale(0.32));
            if (!x.close) fiber(x.pen, sh, b[0], r + 0.03, x.age * 2, x.hold);
            fiber(x.pen, b[0], b[1], r, x.age * 2, x.hold);
            WeaponShapes.halo(x.pen, b[0], x.side, UP, now ? 0.16 + 0.02 * Math.sin(x.age) : x.age < 14 ? 0.16 + 0.05 * (14 - x.age) : 0.16, now ? 0.06 : 0.02, now ? 0xFFFFFF : BONE, x.hold * (now ? 1 : 0.6f), 16);
            if (now) for (int i = 0; i < 4; i++) { Vec3 w = x.side.scale(Math.cos(i * 1.57 + x.age * 0.2)).add(0, Math.sin(i * 1.57 + x.age * 0.2), 0); x.pen.tube(b[1], b[1].add(w.scale(0.28)), 0.03, 0.003, BONE, x.hold, 0); }
            return;
        }
        Vec3 a = x.at.add(0, 1, 0), b = x.to.y > x.at.y + 0.6 ? x.to : x.to.add(0, 1, 0);
        if (x.phase == 1) { for (int i = 0; i < 3; i++) { Vec3 e = a.add(x.d.scale(0.9)).add(x.s.scale(0.3 * (i - 1))); fiber(x.pen, a, e.add(0, -0.05 * x.age, 0), 0.2, x.age, x.out * 0.7f); } return; } // frouxa, sem estalo
        for (int i = 0; i < 5; i++) { Vec3 o = x.s.scale(0.16 * (i - 2)); x.pen.tube(a.add(o), b.add(o.scale(1.8)), 0.05, 0.02, i % 2 == 0 ? BONE : SINEW, x.out, 0); }
        for (int i = 0; i < 10; i++) { double t = i * 0.63; Vec3 w = x.s.scale(Math.cos(t)).add(0, Math.sin(t), 0); x.pen.tube(b.add(w.scale(0.2)), b.add(w.scale(0.5 + 0.14 * x.age)), 0.05, 0.003, i % 2 == 0 ? BONE : FIBER, x.out, 0); }
        WeaponShapes.halo(x.pen, b, x.s, UP, 0.3 + 0.13 * x.age, 0.07, 0xFFFFFF, x.out, 22);
    }

    private static void scales(Fx x, Vec3 c, Vec3 w, Vec3 along, float o, double open) { // telhado de escamas, fileiras alternadas
        for (int row = 0; row < 4; row++) for (int i = 0; i < 3; i++) {
            Vec3 p = c.add(along.scale((i - 1 + (row % 2) * 0.5) * 0.24)).add(0, -0.19 * row, 0).add(w.scale(0.05 * row + open));
            Vec3 v = along.scale(0.13), u = UP.scale(0.13).add(w.scale(-0.06));
            x.pen.quad(p.add(u).add(v), p.add(v.scale(0.8)), p.subtract(u.scale(1.3)), p.subtract(v.scale(0.8)), row % 2 == 0 ? HORN : SINEW, o);
            x.pen.quad(p.add(u.scale(0.8)), p.add(v.scale(0.6)).add(w.scale(0.02)), p.subtract(u.scale(1.0)).add(w.scale(0.02)), p.subtract(v.scale(0.6)).add(w.scale(0.02)), BONE, o);
        }
    }

    private static void shoulder(Fx x) {
        Vec3 w = x.side.scale(x.a);
        if (x.phase == 0) {
            scales(x, x.me.add(w.scale(x.close ? 0.75 : 0.45)).add(0, x.close ? 1.05 : 1.5, 0), w, x.mine, x.hold * SpellMarks.in(x.age, 8), 0.02 + 0.02 * Math.sin(x.age * 0.15));
            WeaponShapes.crescent(x.pen, x.me.add(0, 0.05, 0), w, x.mine, 0.95, 0.8, 0.06, 0.01, BONE, x.hold, 0, 1, 14); // o lado que está protegido
            return;
        }
        Vec3 c = x.at.add(x.d.scale(0.7)).add(0, 1.3, 0);
        for (int i = 0; i < 12; i++) { double t = i * 0.52; Vec3 o = x.s.scale(Math.cos(t)).add(0, Math.sin(t), 0), p = c.add(o.scale(0.25 + 0.08 * x.age)).add(x.d.scale(0.05 * x.age)); plate(x.pen, p, o.scale(0.14), x.d.cross(o).scale(0.1), x.out); }
        WeaponShapes.halo(x.pen, c, x.s, UP, 0.3 + 0.1 * x.age, 0.06, BONE, x.out, 18);
    }

    private static void shed(Fx x) { // a pele velha fica de pé, vazia, e desmancha
        float o = Mth.clamp((x.life - x.age) / 24, 0, 1);
        for (int i = 0; i < 8; i++) { double t = i * Math.PI / 4; Vec3 w = dir(t), top = x.at.add(w.scale(0.18 + 0.01 * x.age)).add(0, 1.75 - 0.022 * x.age, 0), mid = x.at.add(w.scale(0.38 + 0.018 * x.age)).add(0, 1.1 - 0.012 * x.age, 0), low = x.at.add(w.scale(0.24 + 0.012 * x.age)); Vec3 v = SpellMarks.side(w).scale(0.13); x.pen.quad(top.add(v.scale(0.6)), mid.add(v), mid.subtract(v), top.subtract(v.scale(0.6)), i % 2 == 0 ? FIBER : BONE, o * 0.55f); x.pen.quad(mid.add(v), low.add(v.scale(0.7)), low.subtract(v.scale(0.7)), mid.subtract(v), i % 2 == 0 ? SINEW : FIBER, o * 0.5f); x.pen.tube(top, mid, 0.015, 0.015, BONE, o, 0); }
        for (int i = 0; i < 6; i++) plate(x.pen, x.at.add(dir(i * 1.05).scale(0.4 + 0.05 * x.age)).add(0, Math.max(0.05, 0.4 + 0.2 * i - 0.012 * x.age * x.age), 0), UP.scale(0.12).add(dir(i).scale(0.02 * x.age)), dir(i * 1.05 + 1.57).scale(0.12), o);
        if (x.age < 12) fiber(x.pen, x.at.add(0, 1, 0), x.me.add(0, 1, 0), 0.12, x.age * 2, 1 - x.age / 12); // o último fio se rompe
    }

    private static void dash(Fx x) {
        if (x.phase == 0) {
            float o = x.age < 16 ? SpellMarks.out(x.age, 16) : 0;
            if (o > 0) { for (int i = 0; i < 7; i++) { double q = (x.r(i) - 0.5) * 1.1; Vec3 p = x.at.add(x.s.scale(q)).add(0, 0.25 + 1.2 * x.r(i + 8), 0); x.pen.tube(p, p.add(x.d.scale(x.far * x.go(4))), 0.05, 0.004, i % 2 == 0 ? BONE : SINEW, o, 0); } for (int i = 0; i < 5; i++) { Vec3 p = x.at.add(x.d.scale(x.far * i / 5)).add(x.s.scale(i % 2 == 0 ? 0.3 : -0.3)); for (int j = -1; j <= 1; j++) hook(x.pen, p.add(x.s.scale(0.1 * j)).add(0, 0.04, 0), x.d.add(x.s.scale(0.3 * j)).normalize(), 0.32, HORN, o); } }
            for (int j = -1; j <= 1; j++) hook(x.pen, x.me.add(x.side.scale(0.35 + 0.1 * j)).add(x.mine.scale(0.55)).add(0, 0.5, 0), x.mine.add(0, 0.35, 0).normalize(), 0.4, BONE, x.hold); // pronto para morder
            return;
        }
        for (int i = 0; i < 4; i++) WeaponShapes.crescent(x.pen, x.at.add(0, 0.6 + 0.2 * i, 0), x.d, x.s, 1.9 - 0.12 * i, 1.5, 0.16, 0, i % 2 == 0 ? BONE : SINEW, x.out, 0, x.go(i * 0.7f, 4), 20);
        fiber(x.pen, x.at.add(0, 0.8, 0), x.to.add(0, 0.8, 0), 0.2, x.age * 2, x.out);
    }

    private static void stone(Fx x) { // botas de osso cravadas no chão
        float g = SpellMarks.in(x.age, 6);
        for (int h = -1; h <= 1; h += 2) { Vec3 f = x.me.add(x.side.scale(0.24 * h)); for (int i = 0; i < 4; i++) { Vec3 w = dir(i * Math.PI / 2 + 0.4); plate(x.pen, f.add(w.scale(0.24)).add(0, 0.12 + 0.3 * g, 0), UP.scale(0.32 * g).add(w.scale(0.05)), SpellMarks.side(w).scale(0.15), x.hold); hook(x.pen, f.add(w.scale(0.3)).add(0, 0.1, 0), w.add(0, -0.4, 0).normalize(), 0.5 * g, HORN, x.hold); } }
        SpellMarks.ring(x.pen, x.me.add(0, 0.04, 0), 0.95, 0.09, 1, HORN, x.hold);
        for (int i = 0; i < 7; i++) { Vec3 w = dir(i * 0.9); x.pen.tube(x.me.add(w.scale(0.6)).add(0, 0.05, 0), x.me.add(w.scale(0.6 + 0.7 * g)).add(SpellMarks.side(w).scale(0.15)).add(0, 0.05, 0), 0.05, 0.008, i % 2 == 0 ? BONE : HORN, x.hold, 0); }
    }

    private static void heart(Fx x, Vec3 c, double r, float o) { // um músculo que bate
        double b = 1 + 0.25 * Math.pow(Math.max(0, Math.sin(x.age * (0.25 + 0.15 * x.phase))), 6);
        for (int i = 0; i < 5; i++) { double t = i * Math.PI * 2 / 5; Vec3 w = x.side.scale(Math.cos(t)).add(0, Math.sin(t), 0).scale(r * b), v = x.side.scale(Math.cos(t + 1.25)).add(0, Math.sin(t + 1.25), 0).scale(r * b); x.pen.quad(c, c.add(w), c.add(w.add(v).scale(0.62)), c.add(v), i % 2 == 0 ? SINEW : FIBER, o * 0.85f); x.pen.tube(c, c.add(w), 0.02, 0.01, BONE, o, 0.01); }
    }

    private static void pulse(Fx x) {
        if (x.phase < 2) {
            Vec3 c = x.me.add(x.mine.scale(0.5)).add(0, x.close ? 0.75 : 1.2, 0);
            heart(x, c, 0.16 + 0.06 * x.phase, x.hold);
            double q = (x.age * (0.05 + 0.03 * x.phase)) % 1;
            for (int i = 0; i <= x.phase; i++) SpellMarks.ring(x.pen, x.me.add(0, 0.05, 0), 0.4 + 0.9 * ((q + 0.3 * i) % 1), 0.06, 1, i == 0 ? BONE : SINEW, x.hold * (float) (1 - (q + 0.3 * i) % 1));
            return;
        }
        Vec3 c = x.at.add(0, 1, 0);
        heart(x, c, 0.3 + 0.03 * x.age, x.out);
        for (int i = 0; i < 3; i++) { float a = Math.max(0, x.age - i * 2.5f); if (a > 0) WeaponShapes.halo(x.pen, c, x.s, UP, 0.3 + 0.2 * a, 0.10, i == 1 ? SINEW : BONE, SpellMarks.out(a, 12), 24); }
        for (int i = 0; i < 6; i++) { double t = i * Math.PI / 3; Vec3 w = x.s.scale(Math.cos(t)).add(0, Math.sin(t), 0); fiber(x.pen, c, c.add(w.scale(1.4 * x.go(5))), 0.09, x.age, x.out); }
    }

    private static void reply(Fx x) {
        if (x.phase == 0) { // antebraço encolhido, placas abertas
            for (int h = 0; h < 2; h++) { Vec3[] b = x.blade(h == 1); for (int i = 0; i < 3; i++) plate(x.pen, b[0].lerp(b[1], 0.15 * i).add(x.side.scale((h == 0 ? 1 : -1) * (0.12 + 0.03 * i))), UP.scale(0.13), x.mine.scale(0.12), x.hold); fiber(x.pen, x.me.add(0, 1.2, 0), b[0], 0.13 + 0.02 * Math.sin(x.age * 0.4), x.age, x.close ? 0 : x.hold); }
            WeaponShapes.crescent(x.pen, x.me.add(0, 0.05, 0), x.mine, x.side, 1.1, 0.9, 0.08, 0, BONE, x.hold, 0, 1, 16);
            return;
        }
        Vec3 c = x.at.add(0, 1, 0);
        double shut = 1.3 * (1 - x.go(4));
        for (int h = -1; h <= 1; h += 2) for (int i = 0; i < 4; i++) hook(x.pen, c.add(x.s.scale(h * (0.35 + shut))).add(0, 0.45 - 0.3 * i, 0), x.s.scale(-h).add(x.d.scale(0.2)).normalize(), 0.75, BONE, x.out); // a mandíbula fecha
        if (x.age > 3) { WeaponShapes.halo(x.pen, c, x.s, UP, 0.2 + 0.15 * (x.age - 3), 0.09, 0xFFFFFF, x.out, 20); for (int i = 0; i < 8; i++) WeaponShapes.chip(x.pen, c, 0.09, x.id + i, x.age - 3, i % 2 == 0 ? BONE : SINEW, x.out); }
    }

    private static void swap(Fx x) { // metade garra, metade placa; só completa quem alterna
        if (x.phase < 3) {
            double t = x.age * 0.1;
            for (int h = 0; h < 2; h++) {
                boolean lit = x.phase == h + 1;
                Vec3 w = dir(t + h * Math.PI), p = x.me.add(w.scale(0.85)).add(0, x.close ? 0.6 : 1.0, 0);
                float o = x.hold * (lit ? 1 : 0.5f);
                if (h == 0) for (int i = -1; i <= 1; i++) hook(x.pen, p.add(0, 0.13 * i, 0), SpellMarks.side(w).add(0, 0.2, 0).normalize(), lit ? 0.6 : 0.4, BONE, o);
                else for (int i = 0; i < 3; i++) plate(x.pen, p.add(0, 0.2 * (i - 1), 0), UP.scale(0.1), SpellMarks.side(w).scale(lit ? 0.3 : 0.2), o);
                WeaponShapes.crescent(x.pen, x.me.add(0, 0.05, 0), w, SpellMarks.side(w), 0.9, 1.4, lit ? 0.10 : 0.04, 0.01, h == 0 ? SINEW : HORN, o, 0, 1, 18);
            }
            return;
        }
        for (int i = 0; i < 10; i++) { double t = i * Math.PI / 5 + x.age * 0.15; Vec3 w = dir(t), p = x.at.add(w.scale(0.5 + 0.12 * x.age)).add(0, 0.4 + 0.12 * i, 0); if ((i % 2 == 0) == (x.phase == 3)) hook(x.pen, p, SpellMarks.side(w), 0.6, BONE, x.out); else plate(x.pen, p, UP.scale(0.2), SpellMarks.side(w).scale(0.18), x.out); }
        fiber(x.pen, x.at.add(0, 1, 0), x.to.add(0, 1, 0), 0.24, x.age * 2, x.out);
        SpellMarks.ring(x.pen, x.at.add(0, 0.05, 0), 0.5 + 0.18 * x.age, 0.12, 1, BONE, x.out);
    }

    /** Caçada Primordial: a presa carrega três riscos; cada bote fecha um, e o último é a mandíbula inteira. */
    private static void hunt(Fx x) {
        if (x.phase >= 10) {
            int n = x.phase - 10;
            Vec3 c = x.to.add(0, 1, 0), way = x.s.scale(x.a >= 0 ? 1 : -1);
            for (int i = 0; i < 3; i++) { Vec3 was = null; for (int j = 0; j <= 10; j++) { double k = j / 10.0; if (k > x.go(4)) break; Vec3 p = x.at.add(0, 0.8 + 0.2 * i, 0).lerp(c.add(0, 0.2 * (i - 1), 0), k).add(way.scale(Math.sin(Math.PI * k) * (0.9 - 0.15 * i))); if (was != null) x.pen.tube(was, p, 0.06 * k, 0.07 * k, i == 1 ? SINEW : BONE, x.out, 0); was = p; } }
            for (int i = 0; i < 3; i++) WeaponShapes.crescent(x.pen, c.add(0, 0.28 * (1 - i), 0), x.d, way, 1.4, 1.2, 0.2, 0, i == 1 ? SINEW : BONE, x.out, 0, x.go(i, 4), 18);
            if (n >= 3) { // fecho: crânio de caçador, em cima e embaixo
                double open = 1.5 * (1 - x.go(5));
                for (int h = -1; h <= 1; h += 2) { WeaponShapes.crescent(x.pen, c.add(0, h * (0.55 + open), 0), x.d, x.s, 1.35, 1.7, 0.18, 0.05, HORN, x.out, 0, 1, 20); for (int i = -4; i <= 4; i++) { double t = i * 0.36; Vec3 p = c.add(x.d.scale(Math.cos(t) * 1.25)).add(x.s.scale(Math.sin(t) * 1.25)).add(0, h * (0.55 + open), 0); hook(x.pen, p, new Vec3(0, -h, 0), i % 2 == 0 ? 0.85 : 0.55, BONE, x.out); } }
                if (x.age > 5) for (int i = 0; i < 2; i++) SpellMarks.ring(x.pen, x.to.add(0, 0.06, 0), 0.8 + 0.25 * (x.age - 5) + 0.4 * i, 0.14, 1, i == 0 ? BONE : SINEW, x.out);
            }
            return;
        }
        Vec3 e = x.body(x.a, x.at);
        double top = x.tall(x.a, 1.8) + 0.55;
        Vec3 c = e.add(0, top, 0);
        for (int i = -1; i <= 1; i++) { boolean done = i + 1 < x.phase; Vec3 p = c.add(x.side.scale(0.2 * i)); x.pen.tube(p.add(0, 0.32, 0).add(x.side.scale(0.09)), p, 0.05, 0.075, done ? BONE : HORN, x.hold, 0.02); x.pen.tube(p, p.add(0, -0.3, 0).subtract(x.side.scale(0.09)), 0.075, 0.003, done ? BONE : SINEW, x.hold, 0.02); }
        double q = 1.5 - 0.6 * ((x.age * 0.05) % 1);
        for (int i = 0; i < 4; i++) { Vec3 w = dir(i * Math.PI / 2 + x.age * 0.03); hook(x.pen, e.add(w.scale(q)).add(0, 0.06, 0), w.scale(-1), 0.5, BONE, x.hold * 0.9f); }
        for (int i = 0; i < 3; i++) { double k = (x.age * 0.03 + i / 3.0) % 1; Vec3 p = x.me.lerp(e, k).add(0, 0.05, 0), w = SpellMarks.side(e.subtract(x.me)); for (int j = -1; j <= 1; j++) x.pen.tube(p.add(w.scale(0.1 * j)), p.add(w.scale(0.14 * j)).add(e.subtract(x.me).normalize().scale(0.25)), 0.03, 0.003, SINEW, x.hold * (float) Math.sin(Math.PI * k), 0); } // o rastro
        if (!x.close) for (int i = 0; i < 4; i++) hook(x.pen, x.me.subtract(x.mine.scale(0.25)).add(0, 1.45 - 0.22 * i, 0), x.mine.scale(-1).add(0, 0.8, 0).normalize(), 0.5 - 0.06 * i, HORN, x.hold);
    }

    /** Bastião Vivo: três costelas de placa em arco, à frente de todos. */
    private static void bastion(Fx x) {
        if (x.phase >= 10) {
            Vec3 c = x.at.add(x.d.scale(1.15)).add(0, 1, 0);
            for (int i = 0; i < 16; i++) { double t = i * 0.39; Vec3 o = x.s.scale(Math.cos(t)).add(0, Math.sin(t), 0), p = c.add(o.scale(0.3 + 0.1 * x.age * (0.6 + x.r(i)))).add(x.d.scale(0.07 * x.age)).add(0, -0.006 * x.age * x.age, 0); plate(x.pen, p, o.scale(0.2), x.d.cross(o).scale(0.16), x.out); }
            for (int i = 0; i < 6; i++) { double t = i * Math.PI / 3; Vec3 o = x.s.scale(Math.cos(t)).add(0, Math.sin(t), 0); x.pen.tube(c, c.add(o.scale(1.2 * x.go(3))).add(x.s.scale(0.2 * x.r(i))), 0.05, 0.004, i % 2 == 0 ? HORN : 0xFFFFFF, x.out, 0); }
            WeaponShapes.halo(x.pen, c, x.s, UP, 0.5 + 0.16 * x.age, 0.09, BONE, x.out, 24);
            return;
        }
        int left = 3 - x.phase;
        float g = x.phase == 0 ? SpellMarks.in(x.age, 8) : 1;
        double tall = x.close ? 0.5 : 0.95; // em primeira pessoa a muralha não tapa a mira
        for (int i = 0; i < 7; i++) {
            double t = (i - 3) * 0.36;
            Vec3 w = x.mine.scale(Math.cos(t)).add(x.side.scale(Math.sin(t))), v = SpellMarks.side(w);
            for (int row = 0; row < left; row++) {
                Vec3 p = x.me.add(w.scale(1.2 + 0.13 * row)).add(0, (0.35 + 0.62 * row) * tall / 0.95 * g, 0);
                plate(x.pen, p, UP.scale(0.34 * tall / 0.95 * g).add(w.scale(-0.06)), v.scale(0.24), x.hold);
                if (row == left - 1) hook(x.pen, p.add(0, 0.3 * tall * g, 0), UP.add(w.scale(0.4)).normalize(), 0.45 * g * tall, HORN, x.hold);
            }
            x.pen.tube(x.me.add(w.scale(1.2)).add(0, 0.03, 0), x.me.add(w.scale(1.65)).add(0, 0.03, 0), 0.07, 0.005, HORN, x.hold, 0);
        }
        WeaponShapes.crescent(x.pen, x.me.add(0, 0.05, 0), x.mine.scale(-1), x.side, 3.2, 0.9, 0.06, 0.01, BONE, x.hold * 0.7f, 0, 1, 22); // onde o aliado fica protegido
    }

    /** Forma Ancestral: o bicho que o povo já foi aparece em volta do corpo, em osso e fibra. 1 Predador, 2 Carapaça; +10 na virada; 20 a resposta. */
    private static void ancient(Fx x) {
        if (x.phase == 20) {
            Vec3 c = x.at.add(0, 1, 0);
            for (int h = -1; h <= 1; h += 2) for (int i = 0; i < 5; i++) hook(x.pen, c.add(x.s.scale(h * (0.4 + 1.3 * (1 - x.go(4))))).add(0, 0.7 - 0.32 * i, 0), x.s.scale(-h), 0.95, BONE, x.out);
            for (int i = 0; i < 12; i++) { double t = i * 0.52; Vec3 o = x.s.scale(Math.cos(t)).add(0, Math.sin(t), 0); plate(x.pen, c.add(o.scale(0.5 + 0.13 * x.age)), o.scale(0.22), x.d.cross(o).scale(0.18), x.out); }
            for (int i = 0; i < 2; i++) SpellMarks.ring(x.pen, x.at.add(0, 0.06, 0), 0.6 + 0.24 * x.age - 0.5 * i, 0.16, 1, i == 0 ? BONE : SINEW, x.out);
            return;
        }
        boolean beast = x.phase % 10 == 1;
        float g = SpellMarks.in(x.age, x.phase > 10 ? 5 : 12), flash = SpellMarks.out(x.age, 20);
        if (flash > 0) for (int i = 0; i < 8; i++) { double t = i * Math.PI / 4; Vec3 a = ring(x.me, 1.6 * (1 - g) + 0.5, t + g * 2, 0.1), b = ring(x.me, 0.4, t + 1.4 + g * 2, 1.7); fiber(x.pen, a, b, 0.14, x.age * 2, flash); }
        SpellMarks.ring(x.pen, x.me.add(0, 0.05, 0), beast ? 1.0 : 1.25, 0.08, 1, beast ? SINEW : HORN, x.hold);
        if (beast) {
            if (!x.close) {
                Vec3 was = null;
                for (int i = 0; i < 9; i++) { // coluna que passa da cabeça e termina em cauda
                    double k = i / 8.0;
                    Vec3 p = x.me.subtract(x.mine.scale(0.25 + 1.5 * k * k)).add(x.side.scale(0.14 * Math.sin(x.age * 0.12 + i) * k)).add(0, 1.95 - 1.55 * k, 0);
                    if (was != null) x.pen.tube(was, p, 0.11 * (1.1 - k), 0.10 * (1.0 - 0.9 * k), BONE, x.hold * g, 0);
                    hook(x.pen, p, x.mine.scale(-0.5).add(0, 1, 0).normalize(), (0.55 - 0.045 * i) * g, HORN, x.hold);
                    was = p;
                }
                for (int h = -1; h <= 1; h += 2) { Vec3 e = x.me.add(0, 1.95, 0).add(x.side.scale(0.14 * h)); hook(x.pen, e, x.mine.add(0, 0.25, 0).add(x.side.scale(0.15 * h)).normalize(), 0.65 * g, BONE, x.hold); hook(x.pen, e.add(0, -0.15, 0), x.side.scale(h).add(x.mine.scale(-0.6)).add(0, 0.6, 0).normalize(), 0.6 * g, HORN, x.hold); }
            }
            for (int h = 0; h < 2; h++) { Vec3[] b = x.blade(h == 1); Vec3 w = b[1].subtract(b[0]).normalize(); for (int i = -1; i <= 1; i++) hook(x.pen, b[0].add(x.side.scale(0.09 * i)), w.add(x.side.scale(0.25 * i)).normalize(), 0.85 * g, BONE, x.hold); }
        } else {
            int rows = x.close ? 1 : 4;
            for (int row = 0; row < rows; row++) for (int i = 0; i < 7; i++) { double t = i * Math.PI * 2 / 7 + row * 0.45 + x.age * 0.006, r = 0.95 - 0.13 * row; Vec3 w = dir(t); plate(x.pen, x.me.add(w.scale(r + 0.6 * (1 - g))).add(0, 0.35 + 0.48 * row, 0), UP.scale(0.29).add(w.scale(-0.08)), SpellMarks.side(w).scale(0.33 - 0.03 * row), x.hold); }
            if (!x.close) for (int h = -1; h <= 1; h += 2) { hook(x.pen, x.me.add(x.side.scale(0.35 * h)).add(0, 1.9, 0), x.side.scale(h).add(0, 0.5, 0).normalize(), 1.0 * g, HORN, x.hold); hook(x.pen, x.me.add(x.side.scale(0.55 * h)).add(0, 1.6, 0), x.side.scale(h).add(x.mine.scale(0.8)).add(0, 0.2, 0).normalize(), 0.8 * g, HORN, x.hold); }
        }
    }

    // ================================================================== duplas e trio
    /** v: qual, onde (3), rumo (3), ticks. As matérias dos dois aparecem trançadas. */
    static void pact(Telegraph.Pen pen, WeaponMarks.Fx f, float age) {
        int kind = (int) f.v[0];
        Vec3 c = f.at(1), d = f.at(4), s = SpellMarks.side(d), mid = c.add(0, 1, 0);
        float life = f.v[7], o = SpellMarks.out(age, life), go = SpellMarks.in(age, 7);
        int[][] tint = {{IVORY, VIOLET}, {VIOLET, STEAM}, {IVORY, BONE}, {EMBER, LEAF}, {BARK, BONE}, {SINEW, HORN}, {IVORY, EMBER}};
        int a = tint[kind][0], b = tint[kind][1];
        for (int h = 0; h < 2; h++) { // laço comum: duas cores girando uma na outra
            Vec3 was = null;
            for (int i = 0; i <= 28; i++) { double t = i / 28.0 * Math.PI * 2, r = (1.2 + 0.05 * age) + 0.18 * Math.sin(t * 6 + h * Math.PI + age * 0.3); Vec3 p = c.add(Math.cos(t) * r, 0.12 + 0.08 * Math.cos(t * 6 + h * Math.PI + age * 0.3), Math.sin(t) * r); if (was != null && i <= 28 * go) pen.tube(was, p, 0.05, 0.05, h == 0 ? a : b, o, 0); was = p; }
        }
        switch (kind) {
            case 0 -> { // prisma cruzado
                for (int h = -1; h <= 1; h += 2) { SpellMarks.crystal(pen, mid.add(s.scale(h * 0.9)), 0.4, age * 0.12 * h, o, 1); SpellMarks.light(pen, mid.add(s.scale(h * 0.9)), mid.add(d.scale(5 * go)), 0.05, h < 0 ? IVORY : VIOLET, o); }
                lens(pen, mid, d, UP, 8 * go, 0.4, NIGHT, o * 0.7f, IVORY, o);
            }
            case 1 -> { // estufa suspensa: cúpula de vapor com pedras no teto
                for (int i = 0; i < 6; i++) { double t = i * Math.PI / 3; Vec3 w = new Vec3(Math.cos(t), 0, Math.sin(t)); WeaponShapes.crescent(pen, c, w, UP, 2.4 * go, 1.5, 0.05, 0.03, i % 2 == 0 ? VIOLET : 0xFFFFFF, o, 0.5, 1, 12); shard(pen, c.add(w.scale(1.4)).add(0, 1.7 + 0.2 * Math.sin(age * 0.2 + i), 0), 0.25, t, STONE, IVORY, o); }
                for (int i = 0; i < 14; i++) puff(pen, c.add(Math.cos(i * 2.4) * 1.7 * go, 0.14 * i * go, Math.sin(i * 2.4) * 1.7 * go), 0.6, age + i, f.id + i, o);
            }
            case 2 -> { // caçada de retorno: o rastro de garras volta pela margem
                for (int i = 0; i < 4; i++) { Vec3 p = c.subtract(d.scale(0.8 * i * go)); hexagon(pen, p.add(0, 0.05, 0), 0.6 - 0.08 * i, 0.06, age * 0.05, IVORY, o); for (int j = -1; j <= 1; j++) hook(pen, p.add(s.scale(0.2 * j)).add(0, 0.1, 0), d.scale(-1).add(0, 0.4, 0).normalize(), 0.55, BONE, o); }
                fiber(pen, mid, mid.subtract(d.scale(3 * go)), 0.2, age, o);
            }
            case 3 -> { // horta de cinzas: raízes queimadas que brotam
                for (int i = 0; i < 9; i++) { Vec3 p = c.add(s.scale((i - 4) * 0.75 * go)); root(pen, p, p.add(d.scale(1.4)), 0.6, go, f.id + i, Math.min(1, o * 1.6f)); flame(pen, p, 0.9, age, f.id + i, o); leaf(pen, p.add(0, 0.6 + 0.03 * age, 0), i + age * 0.1, 0.3, o); }
            }
            case 4 -> { // casca de enxerto
                for (int i = 0; i < 8; i++) { double t = i * Math.PI / 4; Vec3 w = new Vec3(Math.cos(t), 0, Math.sin(t)); root(pen, c.add(w.scale(1.7)), c.add(w.scale(0.3)), 0.8, go, f.id + i, Math.min(1, o * 1.6f)); if (i % 2 == 0) plate(pen, c.add(w.scale(0.9)).add(0, 0.9 * go, 0), UP.scale(0.3), SpellMarks.side(w).scale(0.24), o); }
            }
            case 5 -> { // troca de guarda: garra atravessa a muralha que se abre
                for (int h = -1; h <= 1; h += 2) for (int i = 0; i < 3; i++) plate(pen, c.add(s.scale(h * (0.4 + 0.9 * go))).add(0, 0.4 + 0.55 * i, 0), UP.scale(0.28), s.scale(0.26), o);
                for (int i = 0; i < 3; i++) WeaponShapes.crescent(pen, mid.add(0, 0.3 * (i - 1), 0), d, s, 2.2, 1.0, 0.2, 0, i == 1 ? SINEW : BONE, o, 0, SpellMarks.in(Math.max(0, age - 2 - i), 4), 18);
            }
            default -> { // o trio: os três elementos fecham um nó em volta do alvo
                for (int i = 0; i < 6; i++) { double t = i * Math.PI / 3 + age * 0.02; Vec3 w = new Vec3(Math.cos(t), 0, Math.sin(t)), p = c.add(w.scale(1.9)); if (i % 3 == 0) { shard(pen, p.add(0, 2.4 * go, 0), 0.45, t, STONE, IVORY, o); lens(pen, c.add(0, 0.05, 0), w, SpellMarks.side(w), 2.6 * go, 0.16, NIGHT, o, VIOLET, o); } else if (i % 3 == 1) { root(pen, p, c.add(0, 1.8 * go, 0), 0.7, go, f.id + i, Math.min(1, o * 1.6f)); flame(pen, p, 1.5, age, f.id + i, o); puff(pen, p, 0.9, age, f.id + i, o); } else for (int j = 0; j < 3; j++) hook(pen, p.add(SpellMarks.side(w).scale(0.3 * (j - 1))), w.scale(-0.8).add(0, 1, 0).normalize(), 1.6 * go, BONE, o); }
                for (int i = 0; i < 3; i++) SpellMarks.ring(pen, c.add(0, 0.06 + 0.5 * i, 0), 2.6 * go - 0.3 * i, 0.10, 1, i == 0 ? IVORY : i == 1 ? HOT : BONE, o);
                for (int i = 0; i < 3; i++) { double t = i * Math.PI * 2 / 3 - age * 0.08; WeaponShapes.halo(pen, c.add(0, 2.5, 0).add(Math.cos(t) * 0.5, 0, Math.sin(t) * 0.5), s, UP, 0.35, 0.06, i == 0 ? VIOLET : i == 1 ? EMBER : BONE, o, 16); }
            }
        }
    }
}
