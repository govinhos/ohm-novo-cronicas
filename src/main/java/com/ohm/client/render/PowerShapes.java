package com.ohm.client.render;

import com.ohm.combat.Powers;
import com.ohm.combat.WeaponFx;
import com.ohm.compat.EpicFightPose;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Matéria das Manifestações (0.10.5, orientação 027; pranchas 02, 04, 05, 08, 09 e 10 do Artbook III). A forma e as medidas vêm da
 * tabela {@link Powers}, por mensagem do servidor; aqui cada poder tem corpo próprio, para se distinguir até sem partícula e sem
 * som: Aethr rasga e dobra o ar em marfim e violeta, Orun acende brasa, levanta raiz e solta vapor, Nhar estica fibra e fecha osso.
 *
 * <p>Tudo fica abaixo da linha dos olhos ou é fino. Azul, vermelho vivo e âmbar chapado continuam sendo dos golpes inimigos.</p>
 */
final class PowerShapes {
    static final Vec3 UP = new Vec3(0, 1, 0);
    static final int IVORY = 0xF8F0DE, VIOLET = 0xB79AF0, NIGHT = 0x2C2050, STONE = 0x9A8E80;
    static final int COAL = 0x5A2E22, EMBER = 0xC8573A, HOT = 0xFFE4C0, BARK = 0x5E4A32, LEAF = 0x8FAE6A, SAP = 0xD8E4A8, STEAM = 0xE6ECEC;
    static final int SINEW = 0x8E4A44, FIBER = 0xC98A78, BONE = 0xEDE1C8, HORN = 0x57483C;

    /** As que vêm depois de PLATE são da 0.10.7 e têm corpo em {@link NovaShapes}. */
    enum Matter { RIFT, FIRE, ROOT, VAPOR, CLAW, PLATE, WATER, EARTH, WIND, ICE, MUD, SLAG, THERMAL, SAND, INK }
    private static final Matter[] MEET = {Matter.FIRE, Matter.WATER, Matter.EARTH, Matter.WIND, Matter.VAPOR, Matter.ICE, Matter.MUD, Matter.SLAG, Matter.THERMAL, Matter.SAND};

    private PowerShapes() {}

    static Matter matter(int power, int k) {
        int b = Powers.branch(k);
        if (power == 1) return Matter.RIFT;
        if (power == 4) return k == 22 ? Matter.RIFT : k == 23 ? Matter.FIRE : k == 24 ? Matter.PLATE : Matter.INK;
        if (power == 2 && k >= 16) return k < 26 ? MEET[k - 16] : Matter.WATER;
        if (power == 3 && k >= Powers.TREE) return k == 16 || k == 18 || k == 21 || k == 22 ? Matter.PLATE : Matter.CLAW;
        if (power == 2) return k == 13 ? Matter.ROOT : k == 14 || k == 4 ? Matter.VAPOR : k == 9 || k == 12 ? Matter.FIRE : b == 0 ? Matter.FIRE : b == 1 ? Matter.ROOT : Matter.VAPOR;
        return b == 1 ? Matter.PLATE : Matter.CLAW;
    }

    /** Matéria deste aviso, para a cena do Photon; −1 se não é de Manifestação. */
    static int of(WeaponMarks.Fx f) {
        return switch (f.kind) {
            case WeaponFx.FORM -> matterOf(f).ordinal();
            case WeaponFx.TRAIL, WeaponFx.THREAD -> matter((int) f.v[0], f.way).ordinal();
            case WeaponFx.PACT -> 0;
            default -> -1;
        };
    }

    /** O Ciclo troca de estado a cada golpe: LIFT, PIN e BREAK. */
    private static Matter matterOf(WeaponMarks.Fx f) {
        if ((int) f.v[0] == 2 && f.way == 26) return switch ((int) f.v[10]) { case 4 -> Matter.VAPOR; case 3, 6 -> Matter.ICE; default -> Matter.WATER; };
        return matter((int) f.v[0], f.way);
    }

    static int life(WeaponMarks.Fx f) {
        return switch (f.kind) {
            case WeaponFx.FORM -> (int) f.v[11] + 6; // o desenho assenta depois do golpe
            case WeaponFx.BODY -> (int) f.v[3];
            case WeaponFx.TRAIL -> (int) f.v[11];
            case WeaponFx.PACT -> (int) f.v[7];
            case WeaponFx.THREAD, WeaponFx.FRONT -> (int) f.v[7];
            default -> (int) f.v[4];
        };
    }

    static void draw(Telegraph.Pen pen, WeaponMarks.Fx f, float age, float pt) {
        switch (f.kind) {
            case WeaponFx.FORM -> { form(pen, f, age); ArmSeals.form(pen, f, age); }
            case WeaponFx.TRAIL -> TrailShapes.draw(pen, f, age, pt);
            case WeaponFx.PACT -> TrailShapes.pact(pen, f, age);
            case WeaponFx.BODY -> body(pen, f, age, pt);
            case WeaponFx.THREAD -> thread(pen, f, age);
            case WeaponFx.FRONT -> front(pen, f, age);
            case WeaponFx.SOURCE -> source(pen, f, age);
            default -> { }
        }
    }

    // ------------------------------------------------------------------ golpes da tabela
    private static void form(Telegraph.Pen pen, WeaponMarks.Fx f, float age) {
        Powers.Shape[] all = Powers.Shape.values();
        Powers.Shape s = all[Mth.clamp((int) f.v[1], 0, all.length - 1)];
        Matter m = matterOf(f);
        Vec3 c = f.at(2).add(0, 0.05, 0), d = f.at(5), side = SpellMarks.side(d);
        double a = f.v[8], b = f.v[9];
        float life = f.v[11] + 6;
        if (m.ordinal() > Matter.PLATE.ordinal()) { NovaShapes.form(pen, m, s, c, d, a, b, age, life, (int) f.v[10], f.id); return; }
        switch (s) {
            case LINE -> line(pen, m, c, d, side, a, b, age, life, f);
            case ARC -> arc(pen, m, c, d, side, a, b, age, life, f);
            case RING -> ring(pen, m, c, a, age, life, f);
            case CROSS -> cross(pen, m, c, d, side, a, b, age, life, f);
            case PILLAR -> pillar(pen, m, c, a, b, age, life, f);
            case ZONE -> zone(pen, m, c, a, age, life, f);
            default -> { }
        }
    }

    private static void line(Telegraph.Pen pen, Matter m, Vec3 c, Vec3 d, Vec3 side, double len, double w, float age, float life, WeaponMarks.Fx f) {
        float o = SpellMarks.out(age, life), go = SpellMarks.in(age, 4);
        double far = len * go;
        switch (m) {
            case RIFT -> { // o ar se abre em duas bordas e fecha
                Vec3 a = c.add(0, 0.95, 0), b = a.add(d.scale(far));
                double open = w * Math.sin(Math.PI * Mth.clamp(age / life, 0.08f, 1)) * 0.75;
                lens(pen, a, d, UP, far, open, NIGHT, o * 0.75f, IVORY, o);
                lens(pen, a, d, side, far, open * 0.7, VIOLET, o * 0.35f, VIOLET, o * 0.8f);
                for (int i = 1; i <= 4; i++) if (go * 4 >= i) WeaponShapes.diamond(pen, a.add(d.scale(len * i / 4.4)).add(0, (i % 2 == 0 ? 1 : -1) * open * 0.9, 0), 0.13, age * 0.2 + i, o);
                WeaponShapes.diamond(pen, b, 0.2 * go, age * 0.3, o);
                pen.strip(c, c.add(d.scale(far)), side, 0.05, VIOLET, o * 0.7f, 0.01);
            }
            case FIRE -> {
                int n = (int) Math.ceil(len / 0.5);
                pen.strip(c, c.add(d.scale(far)), side, w * 0.35, COAL, o * 0.55f, 0.01);
                for (int i = 0; i < n; i++) {
                    double k = (i + 0.5) / n;
                    if (k > go) break;
                    flame(pen, c.add(d.scale(len * k)).add(side.scale((SpellMarks.rnd(f.id, i) - 0.5) * w * 1.2)), 0.55 + 0.35 * SpellMarks.rnd(f.id, i + 40), age - (float) k * 4, f.id + i, o);
                }
            }
            case ROOT -> {
                for (int r = -1; r <= 1; r++) root(pen, c.add(side.scale(r * w * 0.55)), c.add(d.scale(len)).add(side.scale(r * w * 0.35)), 0.55 - 0.12 * Math.abs(r), Mth.clamp((age - Math.abs(r)) / 7, 0, 1), f.id + r * 7, Math.min(1, o * 1.8f));
            }
            case VAPOR -> { for (int i = 0; i < 7; i++) puff(pen, c.add(d.scale(far * (i + 0.5) / 7)).add(side.scale((SpellMarks.rnd(f.id, i) - 0.5) * w)), 0.45 + 0.05 * age, age + i, f.id + i, o); pen.tube(c.add(0, 0.5, 0), c.add(d.scale(far)).add(0, 0.6, 0), 0.05, 0.02, 0xFFFFFF, o * 0.8f, 0); }
            case CLAW -> { // três garras puxadas por uma fibra
                Vec3 a = c.add(0, 0.95, 0), b = a.add(d.scale(far));
                fiber(pen, a, b, 0.10, age, o);
                for (int i = -1; i <= 1; i++) hook(pen, b.add(side.scale(i * w * 0.45)), d.add(side.scale(-i * 0.25)).normalize(), 0.75, BONE, o);
                for (int i = -1; i <= 1; i++) pen.strip(c.add(side.scale(i * w * 0.4)), c.add(d.scale(far)).add(side.scale(i * w * 0.4)), side, 0.03, HORN, o * 0.8f, 0.012);
            }
            case PLATE -> { int n = (int) Math.ceil(len / 0.7); for (int i = 0; i < n; i++) if (go * n >= i) plate(pen, c.add(d.scale((i + 0.5) * len / n)).add(0, 0.35 * Math.sin(Math.PI * Mth.clamp((age - i) / 8, 0, 1)), 0), d.scale(0.35).add(0, 0.3, 0), side.scale(w * 0.8), o); }
        }
    }

    private static void arc(Telegraph.Pen pen, Matter m, Vec3 c, Vec3 d, Vec3 side, double r, double half, float age, float life, WeaponMarks.Fx f) {
        float o = SpellMarks.out(age, life), go = SpellMarks.in(age, 5);
        Vec3 up = c.add(0, 0.85, 0);
        int n = half > 2 ? 30 : 18;
        switch (m) {
            case RIFT -> { // o corte passa e o rasgo atrasado o segue
                WeaponShapes.crescent(pen, up, d, side, r, half, 0.55, 0.08, NIGHT, o * 0.7f, 0, go, n);
                WeaponShapes.crescent(pen, up.add(0, 0.02, 0), d, side, r, half, 0.09, 0.02, IVORY, o, 0, go, n);
                WeaponShapes.crescent(pen, up.add(0, 0.18, 0), d, side, r * (0.72 + 0.02 * age), half, 0.22, 0.02, VIOLET, o * 0.65f, 0, SpellMarks.in(Math.max(0, age - 2), 6), n);
                for (int i = 0; i < 5; i++) { double a = -half + 2 * half * (i + 0.5) / 5; if (go * 5 > i) WeaponShapes.diamond(pen, up.add(turn(d, side, a).scale(r - 0.35 - 0.05 * age)), 0.14, age * 0.15 + i, o); }
            }
            case FIRE -> {
                WeaponShapes.crescent(pen, c, d, side, r, half, 0.5, 0.05, COAL, o * 0.5f, 0, go, n);
                WeaponShapes.crescent(pen, up, d, side, r, half, 0.16, 0.02, HOT, o * 0.9f, 0, go, n);
                WeaponShapes.crescent(pen, up.add(0, -0.05, 0), d, side, r - 0.12, half, 0.32, 0.03, EMBER, o * 0.55f, 0, go, n);
                int k = Math.max(5, (int) (r * half));
                for (int i = 0; i < k; i++) if (go * k > i) flame(pen, c.add(turn(d, side, -half + 2 * half * (i + 0.5) / k).scale(r - 0.3)), 0.7, age - i * 4f / k, f.id + i, o);
            }
            case ROOT -> { // a raiz nasce curva, um arco por fileira
                for (int row = 0; row < 3; row++) {
                    double q = r * (0.45 + 0.27 * row), was = -half;
                    for (int i = 1; i <= 6; i++) { double a = -half + 2 * half * i / 6; root(pen, c.add(turn(d, side, was).scale(q)), c.add(turn(d, side, a).scale(q)), 0.4 + 0.1 * row, Mth.clamp((age * 1.3f - i - row) / 4, 0, 1), f.id + row * 9 + i, Math.min(1, o * 1.8f)); was = a; }
                }
            }
            case VAPOR -> { WeaponShapes.crescent(pen, up.add(0, -0.35, 0), d, side, r * (0.5 + 0.5 * go), half, 0.35, 0.05, STEAM, o * 0.5f, 0, 1, n); for (int i = 0; i < 9; i++) puff(pen, c.add(turn(d, side, -half + 2 * half * (i + 0.5) / 9).scale(r * (0.4 + 0.6 * go))), 0.55, age + i, f.id + i, o); }
            case CLAW -> { // três sulcos lado a lado, afiados nas pontas
                for (int i = 0; i < 3; i++) {
                    WeaponShapes.crescent(pen, up.add(0, 0.28 * (i - 1), 0), d, side, r - 0.12 * i, half, 0.17, 0.0, BONE, o, 0, SpellMarks.in(Math.max(0, age - i), 4), n);
                    WeaponShapes.crescent(pen, up.add(0, 0.28 * (i - 1) - 0.03, 0), d, side, r - 0.17 - 0.12 * i, half, 0.22, 0.0, SINEW, o * 0.6f, 0, SpellMarks.in(Math.max(0, age - i), 4), n);
                }
            }
            case PLATE -> { int k = Math.max(4, (int) (half * 3)); for (int i = 0; i < k; i++) { Vec3 w = turn(d, side, -half + 2 * half * (i + 0.5) / k); plate(pen, c.add(w.scale(r * (0.45 + 0.5 * go))).add(0, 0.55, 0), UP.scale(0.5), SpellMarks.side(w).scale(0.42), o); } }
        }
    }

    private static void ring(Telegraph.Pen pen, Matter m, Vec3 c, double r, float age, float life, WeaponMarks.Fx f) {
        float o = SpellMarks.out(age, life), go = SpellMarks.in(age, 5);
        boolean in = (int) f.v[10] == Powers.Act.PULL.ordinal();
        double wave = in ? r * (1 - 0.8 * go) : r * (0.25 + 0.75 * go); // puxar fecha, o resto abre
        switch (m) {
            case RIFT -> { // o espaço quebra em seis lados
                hexagon(pen, c, r, 0.07, age * 0.01, IVORY, o);
                hexagon(pen, c.add(0, 0.02, 0), wave, 0.16, -age * 0.05, VIOLET, o * 0.75f);
                hexagon(pen, c.add(0, 0.7 * go, 0), wave * 0.85, 0.05, age * 0.05, IVORY, o * 0.7f);
                for (int i = 0; i < 6; i++) {
                    double t = i * Math.PI / 3 + 0.3 * SpellMarks.rnd(f.id, i);
                    Vec3 w = new Vec3(Math.cos(t), 0, Math.sin(t));
                    lens(pen, c.add(w.scale(r * 0.12)).add(0, 0.02, 0), w, SpellMarks.side(w), r * 0.85 * go, 0.10, NIGHT, o * 0.8f, VIOLET, o);
                    Vec3 p = c.add(w.scale(wave)).add(0, 0.25 + 0.9 * Math.sin(Math.PI * Mth.clamp(age / life, 0, 1)) * SpellMarks.rnd(f.id, i + 9), 0);
                    shard(pen, p, 0.18, t + age * 0.1, STONE, IVORY, o);
                }
            }
            case FIRE -> {
                SpellMarks.disc(pen, c, r * go, COAL, o * 0.35f);
                SpellMarks.ring(pen, c.add(0, 0.02, 0), wave, 0.08, 1, HOT, o * 0.9f);
                int n = (int) (r * 5);
                for (int i = 0; i < n; i++) { double t = i * 2.4; flame(pen, c.add(Math.cos(t) * wave, 0, Math.sin(t) * wave), 0.6 + 0.5 * SpellMarks.rnd(f.id, i), age, f.id + i, o); }
                for (int i = 0; i < 6; i++) WeaponShapes.chip(pen, c.add(0, 0.2, 0), 0.05, f.id + i, age, HOT, o);
            }
            case ROOT -> { for (int i = 0; i < 7; i++) { double t = i * Math.PI * 2 / 7 + SpellMarks.rnd(f.id, i) * 0.4; Vec3 w = new Vec3(Math.cos(t), 0, Math.sin(t)); root(pen, c.add(w.scale(0.3)), c.add(w.scale(r)).add(SpellMarks.side(w).scale(0.5)), 0.7, Mth.clamp((age - i * 0.4f) / 6, 0, 1), f.id + i, Math.min(1, o * 1.8f)); } SpellMarks.ring(pen, c, r, 0.04, go, LEAF, o * 0.7f); }
            case VAPOR -> { SpellMarks.ring(pen, c.add(0, 0.35, 0), wave, 0.12, 1, 0xFFFFFF, o * 0.7f); for (int i = 0; i < 12; i++) { double t = i * Math.PI / 6; puff(pen, c.add(Math.cos(t) * wave, 0, Math.sin(t) * wave), 0.5 + 0.03 * age, age + i, f.id + i, o); } }
            case CLAW, PLATE -> {
                SpellMarks.ring(pen, c, r, 0.04, 1, HORN, o * 0.8f);
                int n = 8;
                for (int i = 0; i < n; i++) {
                    double t = i * Math.PI * 2 / n;
                    Vec3 w = new Vec3(Math.cos(t), 0, Math.sin(t)), p = c.add(w.scale(wave));
                    if (m == Matter.CLAW) hook(pen, p.add(0, 0.05, 0), UP.add(w.scale(in ? -0.8 : 0.5)).normalize(), 0.9 * go, BONE, o);
                    else plate(pen, p.add(0, 0.45 * go, 0), UP.scale(0.45).add(w.scale(0.12)), SpellMarks.side(w).scale(r * 0.36), o);
                }
            }
        }
    }

    private static void cross(Telegraph.Pen pen, Matter m, Vec3 c, Vec3 d, Vec3 side, double len, double w, float age, float life, WeaponMarks.Fx f) {
        float o = SpellMarks.out(age, life);
        Vec3 mid = c.add(0, 1.05, 0);
        for (int s = -1; s <= 1; s += 2) {
            float mine = Math.max(0, age - (s > 0 ? 2 : 0)), go = SpellMarks.in(mine, 3); // o segundo corte vem logo atrás
            if (mine <= 0 && s > 0) continue;
            Vec3 way = side.scale(s).add(0, 0.62, 0).normalize(), a = mid.subtract(way.scale(len / 2));
            Vec3 across = d.cross(way).normalize();
            double open = 0.24 * Math.sin(Math.PI * Mth.clamp(mine / life, 0.1f, 1));
            switch (m) {
                case RIFT -> {
                    lens(pen, a, way, across, len * go, open, NIGHT, o * 0.8f, IVORY, o);
                    lens(pen, a.subtract(d.scale(0.25)), way, across, len * go, open * 0.7, VIOLET, o * 0.4f, VIOLET, o * 0.8f); // a cópia deslocada: dois caminhos do mesmo corte
                    WeaponShapes.diamond(pen, a.add(way.scale(len * go)), 0.18, mine * 0.3, o);
                }
                case FIRE -> { lens(pen, a, way, across, len * go, open, EMBER, o * 0.6f, HOT, o); for (int i = 0; i < 5; i++) if (go * 5 > i) flame(pen, a.add(way.scale(len * i / 5)), 0.45, mine, f.id + i * s, o); }
                case ROOT -> root(pen, a, a.add(way.scale(len)), 0.3, go, f.id + s, o);
                case VAPOR -> { lens(pen, a, way, across, len * go, open * 1.6, STEAM, o * 0.5f, 0xFFFFFF, o); for (int i = 0; i < 5; i++) puff(pen, a.add(way.scale(len * go * i / 5)).add(0, -0.5, 0), 0.42, mine + i, f.id + i * s, o); }
                case CLAW, PLATE -> { for (int i = -1; i <= 1; i++) lens(pen, a.add(across.scale(i * 0.26)), way, across, len * go, 0.07, m == Matter.CLAW ? SINEW : HORN, o, BONE, o); }
            }
        }
    }

    private static void pillar(Telegraph.Pen pen, Matter m, Vec3 c, double r, double tall, float age, float life, WeaponMarks.Fx f) {
        float o = SpellMarks.out(age, life), go = SpellMarks.in(age, 4);
        switch (m) {
            case RIFT -> { // a massa desce: uma laje de pedra e o clarão no chão
                double h = Math.max(0.12, tall * (1 - age / 3.2));
                for (int i = 0; i < 4; i++) { double t = i * Math.PI / 2 + 0.4; shard(pen, c.add(Math.cos(t) * r * 0.45, h + 0.22 * (i % 2), Math.sin(t) * r * 0.45), 0.42, t, STONE, IVORY, Math.min(1, o * 1.6f)); }
                for (int i = 0; i < 6; i++) { double t = i * Math.PI / 3; Vec3 p = c.add(Math.cos(t) * r * 0.7, 0, Math.sin(t) * r * 0.7); pen.tube(p.add(0, h + 0.6, 0), p.add(0, h + 0.6 + tall * 0.6, 0), 0.03, 0.004, i % 2 == 0 ? VIOLET : IVORY, o * 0.8f, 0); }
                if (age > 2) { hexagon(pen, c, r * (0.5 + 0.18 * (age - 2)), 0.10, 0, IVORY, o); for (int i = 0; i < 6; i++) { double t = i * Math.PI / 3 + 0.5; Vec3 w = new Vec3(Math.cos(t), 0, Math.sin(t)); lens(pen, c, w, SpellMarks.side(w), r * 1.1, 0.09, NIGHT, o * 0.8f, VIOLET, o * 0.8f); WeaponShapes.chip(pen, c.add(w.scale(r * 0.4)), 0.09, f.id + i, age - 2, STONE, o); } }
            }
            case FIRE -> { for (int i = 0; i < 9; i++) { double t = i * 2.4, q = r * 0.6 * SpellMarks.rnd(f.id, i); flame(pen, c.add(Math.cos(t) * q, 0, Math.sin(t) * q), tall * (0.35 + 0.35 * SpellMarks.rnd(f.id, i + 20)), age, f.id + i, o); } SpellMarks.ring(pen, c, r * go, 0.06, 1, HOT, o); }
            case ROOT -> { // sobem trançadas e fecham no alto
                for (int i = 0; i < 5; i++) {
                    Vec3 was = null;
                    for (int j = 0; j <= 7 * go; j++) { double h = j / 7.0, t = i * Math.PI * 0.4 + h * 3.2, q = r * (1 - 0.65 * h); Vec3 p = c.add(Math.cos(t) * q, h * Math.min(tall, 2.2), Math.sin(t) * q); if (was != null) { pen.tube(was, p, 0.085 * (1.15 - h), 0.075 * (1.05 - h), BARK, Math.min(1, o * 1.8f), 0); if (j % 2 == 0) leaf(pen, p, t, 0.16, o); } was = p; }
                }
            }
            case VAPOR -> { for (int i = 0; i < 8; i++) { double t = i * 2.4; puff(pen, c.add(Math.cos(t) * r * 0.4, (i / 8.0) * Math.min(1, tall / 3) * go, Math.sin(t) * r * 0.4), 0.55, age + i, f.id + i, o); } SpellMarks.ring(pen, c, r * go, 0.08, 1, 0xFFFFFF, o * 0.8f); }
            case CLAW -> { for (int i = 0; i < 6; i++) { double t = i * Math.PI / 3; Vec3 w = new Vec3(Math.cos(t), 0, Math.sin(t)); hook(pen, c.add(w.scale(r)), UP.scale(1.2).add(w.scale(-0.7)).normalize(), Math.min(1.8, tall * 0.6) * go, BONE, o); } SpellMarks.ring(pen, c, r, 0.05, 1, SINEW, o); }
            case PLATE -> { for (int i = 0; i < 6; i++) { double t = i * Math.PI / 3 + age * 0.03; Vec3 w = new Vec3(Math.cos(t), 0, Math.sin(t)); plate(pen, c.add(w.scale(r * (1.3 - 0.4 * go))).add(0, 0.75 * go, 0), UP.scale(0.7), SpellMarks.side(w).scale(0.4), o); } }
        }
    }

    private static void zone(Telegraph.Pen pen, Matter m, Vec3 c, double r, float age, float life, WeaponMarks.Fx f) {
        float o = SpellMarks.in(age, 4) * Mth.clamp((life - age) / 8, 0, 1), beat = 1 - (age % com.ohm.combat.Forms.PULSE) / com.ohm.combat.Forms.PULSE;
        switch (m) {
            case RIFT -> { // poço: lajes em espiral para o centro
                hexagon(pen, c, r, 0.06, age * 0.01, IVORY, o);
                hexagon(pen, c.add(0, 0.01, 0), r * (0.2 + 0.75 * beat), 0.10, -age * 0.03, VIOLET, o * 0.7f);
                SpellMarks.disc(pen, c.add(0, 0.005, 0), r * 0.32, NIGHT, o * 0.7f);
                for (int i = 0; i < 9; i++) { double k = 1 - ((age * 0.02 + i / 9.0) % 1), t = i * 2.1 + (1 - k) * 4; shard(pen, c.add(Math.cos(t) * r * k, 0.25 + 0.7 * (1 - k), Math.sin(t) * r * k), 0.13, t, STONE, IVORY, o * (float) Math.min(1, k * 3)); }
                WeaponShapes.diamond(pen, c.add(0, 1.0, 0), 0.24 + 0.06 * beat, age * 0.08, o);
            }
            case FIRE -> { SpellMarks.disc(pen, c, r, COAL, o * 0.30f); SpellMarks.ring(pen, c.add(0, 0.02, 0), r, 0.05, 1, EMBER, o); for (int i = 0; i < 12; i++) { double t = i * 2.4, q = r * Math.sqrt((i + 0.5) / 12); flame(pen, c.add(Math.cos(t) * q, 0, Math.sin(t) * q), 0.45 + 0.25 * beat, age % 12, f.id + i, o); } }
            case ROOT -> { for (int i = 0; i < 8; i++) { double t = i * Math.PI / 4, u = t + 1.3; root(pen, c.add(Math.cos(t) * r, 0, Math.sin(t) * r), c.add(Math.cos(u) * r * 0.25, 0, Math.sin(u) * r * 0.25), 0.4 + 0.12 * beat, SpellMarks.in(age, 7), f.id + i, o); } SpellMarks.ring(pen, c, r, 0.04, 1, LEAF, o); }
            case VAPOR -> { for (int i = 0; i < 14; i++) { double t = i * 2.4 + age * 0.02, q = r * Math.sqrt((i + 0.5) / 14); puff(pen, c.add(Math.cos(t) * q, 0, Math.sin(t) * q), 0.6, age + i * 3, f.id + i, o * 0.8f); } SpellMarks.ring(pen, c, r, 0.05, 1, STEAM, o * 0.8f); }
            case CLAW, PLATE -> { SpellMarks.ring(pen, c, r, 0.05, 1, HORN, o); for (int i = 0; i < 9; i++) { double t = i * Math.PI * 2 / 9; Vec3 w = new Vec3(Math.cos(t), 0, Math.sin(t)); if (m == Matter.CLAW) hook(pen, c.add(w.scale(r)), UP.add(w.scale(-0.9)).normalize(), 0.7 + 0.35 * beat, BONE, o); else plate(pen, c.add(w.scale(r)).add(0, 0.4, 0), UP.scale(0.4 + 0.08 * beat), SpellMarks.side(w).scale(r * 0.3), o); } }
        }
    }

    // ------------------------------------------------------------------ fios, frente e fontes
    private static void thread(Telegraph.Pen pen, WeaponMarks.Fx f, float age) {
        Vec3 a = f.at(1), b = f.at(4);
        float life = f.v[7], o = SpellMarks.out(age, life), go = SpellMarks.in(age, Math.min(8, life / 2));
        int p = (int) f.v[0];
        if (p == 1) { // o caminho dobra num vértice
            Vec3 d = b.subtract(a), k = a.lerp(b, 0.5).add(SpellMarks.side(d).scale(d.length() * 0.22 * (f.id % 2 == 0 ? 1 : -1)));
            SpellMarks.light(pen, a, k, 0.045, IVORY, o);
            SpellMarks.light(pen, k, b, 0.045, IVORY, o);
            WeaponShapes.diamond(pen, k, 0.22, age * 0.2, o);
            WeaponShapes.diamond(pen, b, 0.16, -age * 0.2, o);
            pen.quad(a, k, b, k, VIOLET, o * 0.18f);
        } else if (p == 2 && f.way == 1) root(pen, a, b, 0.35, go, f.id, Math.min(1, o * 1.8f));
        else if (p == 2) { // o calor atravessa o ar até a mão
            Vec3 d = b.subtract(a), s = SpellMarks.side(d);
            for (int i = 0; i < 9; i++) { double k = Mth.clamp(go * 1.3 - i * 0.035, 0, 1), t = k * 9 + i; Vec3 q = a.lerp(b, k).add(s.scale(Math.sin(t) * 0.14)).add(0, 0.35 * Math.sin(Math.PI * k) + Math.cos(t) * 0.1, 0); pen.tube(q, q.add(d.scale(-0.03)), 0.05, 0.01, i % 2 == 0 ? HOT : EMBER, o, 0); }
            pen.tube(a, a.lerp(b, go), 0.02, 0.035, EMBER, o * 0.5f, 0);
        } else if (p == 4) NovaShapes.stroke(pen, a, a.lerp(b, Math.max(0.05, go)), 0.07, o); // o Avesso risca o caminho
        else { fiber(pen, a, a.lerp(b, go), 0.09, age, o); hook(pen, a.lerp(b, go), b.subtract(a).normalize(), 0.4, BONE, o); }
    }

    private static void front(Telegraph.Pen pen, WeaponMarks.Fx f, float age) {
        Vec3 c = f.at(0).add(0, 0.05, 0), way = f.at(3), d = way.normalize(), s = SpellMarks.side(d);
        double w = f.v[6], deep = 7 * way.length(); // encurta onde a parede corta
        float o = SpellMarks.in(age, 8) * Mth.clamp((f.v[7] - age) / 12, 0, 1);
        for (int i = 0; i < 26; i++) { // volutas baixas: a altura fica sob os olhos
            double k = (SpellMarks.rnd(f.id, i) + age * 0.006) % 1, x = (SpellMarks.rnd(f.id, i + 60) - 0.5) * 2 * w;
            puff(pen, c.add(d.scale(deep * k)).add(s.scale(x)), 0.6 + 0.15 * Math.sin(age * 0.08 + i), age + i * 5, f.id + i, o * (float) (0.9 - 0.5 * k));
        }
        for (int x = -1; x <= 1; x += 2) pen.strip(c.add(s.scale(x * w)), c.add(s.scale(x * w)).add(d.scale(deep)), s, 0.04, STEAM, o * 0.6f, 0);
        pen.strip(c.add(s.scale(-w)), c.add(s.scale(w)), d, 0.07, 0xFFFFFF, o * 0.7f, 0.01);
    }

    /** Fonte que serve: um anel de losangos acesos em volta. O que não acende é cenário. */
    private static void source(Telegraph.Pen pen, WeaponMarks.Fx f, float age) {
        boolean heat = f.v[0] < 0.5f;
        Vec3 c = f.at(1);
        for (int i = 0; i < 4; i++) {
            double t = i * Math.PI / 2 + age * 0.05, bob = 0.06 * Math.sin(age * 0.2 + i);
            Vec3 p = c.add(Math.cos(t) * 0.75, 0.35 + bob, Math.sin(t) * 0.75);
            pen.tube(p, p.add(0, 0.2, 0), 0.05, 0.004, heat ? HOT : LEAF, 0.85f, 0);
            pen.tube(p, p.add(0, -0.12, 0), 0.05, 0.004, heat ? EMBER : SAP, 0.85f, 0);
        }
    }

    // ------------------------------------------------------------------ no corpo
    /** Partes: 0 brasa na arma, 1 fibras nos braços, 2 placas da memória (extra: lado), 3 muda (extra: forma), 4 resposta das placas. */
    private static void body(Telegraph.Pen pen, WeaponMarks.Fx f, float age, float pt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity((int) f.v[0]) instanceof Player p)) return;
        int part = (int) f.v[2], extra = Math.round(f.v[4]);
        boolean close = p == mc.player && mc.options.getCameraType().isFirstPerson();
        float o = SpellMarks.in(age, 4) * Mth.clamp((f.v[3] - age) / 6, 0, 1);
        float yaw = Mth.rotLerp(pt, p.yBodyRotO, p.yBodyRot);
        Vec3 at = p.getPosition(pt), d = Vec3.directionFromRotation(0, yaw), s = SpellMarks.side(d);
        switch (part) {
            case 0 -> { // da guarda à ponta
                Vec3[] b = EpicFightPose.blade(p, false, pt, f.look.root() * 0.6, f.look.tip());
                if (b == null) b = new Vec3[] {at.add(d.scale(0.5)).add(s.scale(0.35)).add(0, 1, 0), at.add(d.scale(0.9)).add(s.scale(0.35)).add(0, 1.5, 0)};
                double lit = SpellMarks.in(age, 16);
                pen.tube(b[0], b[0].lerp(b[1], lit), 0.06, 0.035, EMBER, o * 0.55f, 0.02);
                pen.tube(b[0], b[0].lerp(b[1], lit), 0.022, 0.012, HOT, o, 0.03);
                for (int i = 0; i < 6; i++) if (i / 6.0 < lit) flame(pen, b[0].lerp(b[1], (i + 0.5) / 6), 0.24, (age * 1.3f + i * 3) % 9, f.id + i, o * 0.9f);
            }
            case 1 -> { // de fora, as garras são peça (NharBody)
                if (close) for (int h = 0; h < 2; h++) {
                    boolean left = h == 1;
                    Vec3 shoulder = at.add(0, 1.35, 0).add(s.scale(left ? -0.32 : 0.32));
                    Vec3[] hand = EpicFightPose.blade(p, left, pt, 0, 0.42);
                    if (hand == null) hand = new Vec3[] {shoulder.add(d.scale(0.45)).add(0, -0.4, 0), shoulder.add(d.scale(0.8)).add(0, -0.4, 0)};
                    for (int i = -1; i <= 1; i++) hook(pen, hand[0].add(s.scale(i * 0.05)), hand[1].subtract(hand[0]).normalize().add(s.scale(i * 0.18)).normalize(), 0.34, BONE, o);
                }
            }
            case 2 -> { }
            case 3 -> {
                if (extra == 1) { // Predador em primeira pessoa: só as garras cabem na tela
                    if (close) for (int h = 0; h < 2; h++) {
                        Vec3[] hand = EpicFightPose.blade(p, h == 1, pt, 0, 0.5);
                        if (hand != null) for (int i = -1; i <= 1; i++) hook(pen, hand[0].add(s.scale(i * 0.06)), hand[1].subtract(hand[0]).normalize().add(s.scale(i * 0.22)).normalize(), 0.55, BONE, o);
                    }
                    else if (age < 14) for (int i = 0; i < 6; i++) { double t = i * 1.05 + age * 0.2; Vec3 a = at.add(Math.cos(t) * 0.7, 0.2 + 0.25 * i, Math.sin(t) * 0.7); fiber(pen, a, at.subtract(d.scale(0.2)).add(0, 1.5 - 0.15 * i, 0), 0.08, age * 2, SpellMarks.out(age, 14)); }
                } else if (extra == 2) { // Carapaça: o estalo de cada fileira que encosta
                    if (!close && age < 14) for (int i = 0; i < 3; i++) if (age > 2 + 2 * i) for (int j = 0; j < 3; j++) WeaponShapes.chip(pen, at.add(d.scale(j == 1 ? 0.35 : -0.35)).add(0, 0.8 + 0.25 * i, 0), 0.05, f.id + i * 3 + j, age - 2 - 2 * i, j == 1 ? BONE : HORN, SpellMarks.out(age - 2 - 2 * i, 9));
                } else for (int i = 0; i < 3; i++) { double t = age * 0.12 + i * 2.1; Vec3 a = at.add(Math.cos(t) * 0.45, 0.5 + 0.3 * i, Math.sin(t) * 0.45), b = at.add(Math.cos(t + 1.6) * 0.4, 0.75 + 0.3 * i, Math.sin(t + 1.6) * 0.4); fiber(pen, a, b, 0.05, age, o); }
            }
            default -> { // as placas saltam para fora e voltam
                float a = SpellMarks.out(age, f.v[3]);
                for (int i = 0; i < 6; i++) { double t = i * Math.PI / 3; Vec3 w = new Vec3(Math.cos(t), 0, Math.sin(t)); plate(pen, at.add(w.scale(0.6 + 0.09 * age)).add(0, 1, 0), UP.scale(0.34), SpellMarks.side(w).scale(0.26), a); }
            }
        }
    }

    // ------------------------------------------------------------------ peças
    static Vec3 turn(Vec3 d, Vec3 s, double a) { return d.scale(Math.cos(a)).add(s.scale(Math.sin(a))); }

    /** Fenda em forma de folha: escura por dentro, borda acesa. */
    static void lens(Telegraph.Pen pen, Vec3 a, Vec3 d, Vec3 u, double len, double w, int in, float ia, int edge, float ea) {
        Vec3 was = null, low = null;
        final int n = 10;
        for (int i = 0; i <= n; i++) {
            double k = i / (double) n, h = w * Math.sin(Math.PI * k);
            Vec3 m = a.add(d.scale(len * k)), t = m.add(u.scale(h)), b = m.subtract(u.scale(h));
            if (was != null) { pen.quad(was, t, b, low, in, ia); pen.tube(was, t, 0.018, 0.018, edge, ea, 0.01); pen.tube(low, b, 0.018, 0.018, edge, ea, 0.01); }
            was = t;
            low = b;
        }
    }

    static void hexagon(Telegraph.Pen pen, Vec3 c, double r, double w, double turn, int rgb, float alpha) {
        for (int i = 0; i < 6; i++) {
            double a = turn + i * Math.PI / 3, b = a + Math.PI / 3;
            Vec3 p = new Vec3(Math.cos(a), 0, Math.sin(a)), q = new Vec3(Math.cos(b), 0, Math.sin(b));
            pen.quad(c.add(p.scale(Math.max(0, r - w))), c.add(p.scale(r)), c.add(q.scale(r)), c.add(q.scale(Math.max(0, r - w))), rgb, alpha);
        }
    }

    /** Pedra facetada com uma aresta acesa. */
    static void shard(Telegraph.Pen pen, Vec3 p, double size, double turn, int rgb, int edge, float alpha) {
        Vec3 a = new Vec3(Math.cos(turn), 0.25, Math.sin(turn)).scale(size), b = new Vec3(-Math.sin(turn), -0.15, Math.cos(turn)).scale(size * 0.8), u = UP.scale(size * 0.7);
        pen.quad(p.add(u), p.add(a), p.subtract(u), p.subtract(a), rgb, alpha);
        pen.quad(p.add(u), p.add(b), p.subtract(u), p.subtract(b), SpellMarks.mix(rgb, 0x3A332C, 0.4f), alpha);
        pen.quad(p.add(a), p.add(b), p.subtract(a), p.subtract(b), SpellMarks.mix(rgb, edge, 0.35f), alpha);
        pen.tube(p.add(u), p.add(a), 0.015, 0.008, edge, alpha, 0.01);
    }

    /** Língua de brasa: escura no pé, clara no meio, some na ponta. */
    static void flame(Telegraph.Pen pen, Vec3 p, double h, float age, int id, float alpha) {
        if (age <= 0) return;
        double k = Math.min(1, age / 3), sway = Math.sin(age * 0.6 + id) * 0.12 * h;
        Vec3 m = p.add(sway * 0.5, h * 0.45 * k, 0), t = p.add(sway, h * k, sway * 0.6);
        pen.tube(p, m, h * 0.13, h * 0.17, EMBER, alpha * 0.6f, 0);
        pen.tube(m, t, h * 0.17, 0.004, EMBER, alpha * 0.5f, 0);
        pen.tube(p.add(0, h * 0.05, 0), p.lerp(t, 0.65), h * 0.07, 0.004, HOT, alpha * 0.9f, 0.02);
    }

    /** Raiz que sai do chão em arcos: cada segmento levanta o próximo. */
    static void root(Telegraph.Pen pen, Vec3 a, Vec3 b, double tall, double grow, int id, float alpha) {
        Vec3 d = b.subtract(a), s = SpellMarks.side(d), was = null;
        int n = Math.max(4, (int) Math.ceil(d.length() / 0.4));
        for (int i = 0; i <= n; i++) {
            double k = i / (double) n;
            if (k > grow) break;
            double h = tall * Math.abs(Math.sin(k * Math.PI * Math.max(1, n / 5))) * Mth.clamp((grow - k) * 5, 0.25, 1);
            Vec3 p = a.add(d.scale(k)).add(s.scale((SpellMarks.rnd(id, i) - 0.5) * 0.3)).add(0, h, 0);
            if (was != null) {
                double w = 0.09 * (1 - 0.6 * k);
                pen.tube(was, p, w + 0.012, w, BARK, alpha, 0);
                pen.tube(was.add(0, w * 0.6, 0), p.add(0, w * 0.6, 0), 0.018, 0.014, SAP, alpha * 0.8f, 0.02); // a seiva corre por cima
                if (i % 3 == 1) pen.tube(p, p.add(s.scale(i % 2 == 0 ? 0.16 : -0.16)).add(0, 0.2, 0), 0.03, 0.002, BARK, alpha, 0);
                if (i % 3 == 2) leaf(pen, p, i + id, 0.15, alpha);
            }
            was = p;
        }
    }

    static void leaf(Telegraph.Pen pen, Vec3 p, double turn, double size, float alpha) {
        Vec3 d = new Vec3(Math.cos(turn), 0.5, Math.sin(turn)).scale(size), s = SpellMarks.side(d).scale(size * 0.4);
        pen.quad(p, p.add(d.scale(0.5)).add(s), p.add(d), p.add(d.scale(0.5)).subtract(s), LEAF, alpha);
    }

    /** Voluta de vapor: três folhas moles que giram e abrem. */
    static void puff(Telegraph.Pen pen, Vec3 p, double size, float age, int id, float alpha) {
        double y = 0.14 + 0.2 * (0.5 + 0.5 * Math.sin(age * 0.09 + id)); // o vapor corre rente ao chão, largo e baixo
        Vec3 c = p.add(Math.sin(age * 0.07 + id) * 0.12, y, Math.cos(age * 0.06 + id) * 0.12);
        for (int i = 0; i < 3; i++) {
            double t = i * Math.PI / 3 + age * 0.03 + id;
            Vec3 a = new Vec3(Math.cos(t), 0, Math.sin(t)).scale(size * 1.2), u = UP.scale(size * 0.42);
            pen.quad(c.add(u), c.add(a), c.subtract(u), c.subtract(a), STEAM, alpha * 0.22f);
            pen.quad(c.add(u.scale(0.55)), c.add(a.scale(0.55)), c.subtract(u.scale(0.55)), c.subtract(a.scale(0.55)), 0xFFFFFF, alpha * 0.20f);
        }
    }

    /** Três fios torcidos que se retesam. */
    static void fiber(Telegraph.Pen pen, Vec3 a, Vec3 b, double r, float age, float alpha) {
        Vec3 d = b.subtract(a);
        if (d.lengthSqr() < 1e-4) return;
        Vec3 s = SpellMarks.side(d), u = s.cross(d.normalize());
        for (int f = 0; f < 3; f++) {
            Vec3 was = null;
            for (int i = 0; i <= 8; i++) {
                double k = i / 8.0, t = k * 7 + f * 2.1 + age * 0.1, q = r * Math.sin(Math.PI * k);
                Vec3 p = a.add(d.scale(k)).add(s.scale(Math.cos(t) * q)).add(u.scale(Math.sin(t) * q));
                if (was != null) pen.tube(was, p, 0.028, 0.028, f == 0 ? BONE : f == 1 ? FIBER : SINEW, alpha, 0);
                was = p;
            }
        }
    }

    /** Garra curva de osso. */
    static void hook(Telegraph.Pen pen, Vec3 p, Vec3 d, double len, int rgb, float alpha) {
        if (len < 0.02) return;
        Vec3 bend = Math.abs(d.y) > 0.8 ? new Vec3(d.x, 0, d.z).scale(0.6) : new Vec3(0, -0.35, 0), m = p.add(d.scale(len * 0.55)), t = p.add(d.scale(len)).add(bend.scale(len * 0.5));
        pen.tube(p, m, len * 0.10, len * 0.08, rgb, alpha, 0);
        pen.tube(m, t, len * 0.08, 0.003, rgb, alpha, 0);
        pen.tube(p, m, len * 0.035, len * 0.02, HORN, alpha * 0.7f, 0.015);
    }

    /** Placa: osso com borda escura e uma nervura. {@code u} e {@code s} são as meias medidas. */
    static void plate(Telegraph.Pen pen, Vec3 c, Vec3 u, Vec3 s, float alpha) {
        Vec3 out = u.cross(s), n = out.lengthSqr() < 1e-8 ? Vec3.ZERO : out.normalize().scale(0.03);
        pen.quad(c.add(u).add(s.scale(0.7)), c.subtract(u).add(s), c.subtract(u).subtract(s), c.add(u).subtract(s.scale(0.7)), HORN, alpha);
        Vec3 k = u.scale(0.82), w = s.scale(0.82);
        pen.quad(c.add(n).add(k).add(w.scale(0.7)), c.add(n).subtract(k).add(w), c.add(n).subtract(k).subtract(w), c.add(n).add(k).subtract(w.scale(0.7)), BONE, alpha);
        pen.quad(c.subtract(n).add(k).add(w.scale(0.7)), c.subtract(n).subtract(k).add(w), c.subtract(n).subtract(k).subtract(w), c.subtract(n).add(k).subtract(w.scale(0.7)), BONE, alpha);
        pen.tube(c.add(n).add(k), c.add(n).subtract(k), 0.012, 0.012, FIBER, alpha, 0.02);
    }
}
