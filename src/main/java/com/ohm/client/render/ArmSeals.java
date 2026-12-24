package com.ohm.client.render;

import com.ohm.combat.Powers;
import com.ohm.client.render.PowerShapes.Matter;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Assinatura de cada arma nas Manifestações (0.10.6). A habilidade diz a matéria; a arma diz o desenho que explode no contato: o sino da
 * Décima Batida, a lua da foice, as facetas do Farol. Cada desenho devolve seus pontos vivos, e é neles que o poder se prende, então
 * o mesmo poder nunca parece igual em duas armas. Dura menos de um segundo e fica na altura do golpe, longe dos sinais do inimigo.
 */
final class ArmSeals {
    private static final Vec3 UP = PowerShapes.UP;
    private static final double NEAR = 26 * 26;

    private ArmSeals() {}

    /** O golpe da tabela {@link Powers} já desenhado ganha a assinatura por cima. */
    static void form(Telegraph.Pen pen, WeaponMarks.Fx f, float age) {
        if (f.look == null) return;
        float life = Math.min(f.v[11] + 6, 16);
        if (age >= life) return;
        Powers.Shape[] all = Powers.Shape.values();
        Powers.Shape s = all[Mth.clamp((int) f.v[1], 0, all.length - 1)];
        Vec3 c = f.at(2), d = f.at(5);
        double reach = switch (s) { case LINE -> f.v[8] * 0.55; case ARC -> f.v[8] * 0.6; default -> 0; };
        double size = Mth.clamp(s == Powers.Shape.LINE || s == Powers.Shape.CROSS ? 0.9 + f.v[8] * 0.07 : 0.7 + f.v[8] * 0.22, 0.9, 1.7);
        int tier = Powers.tier(f.way);
        size *= tier == 3 ? 1.35 : tier == 2 ? 1.15 : 1;
        if (f.look.life() > 10) size *= 1.3; // colossal
        draw(pen, f.look, PowerShapes.matter((int) f.v[0], f.way), c.add(d.scale(reach)).add(0, 1.05, 0), d, size, age, life, f.id);
    }

    static void draw(Telegraph.Pen pen, WeaponLook l, Matter m, Vec3 c, Vec3 d, double size, float age, float life, int id) {
        float o = SpellMarks.out(age, life), go = SpellMarks.in(age, 4);
        int hot = switch (m) { case RIFT -> PowerShapes.IVORY; case FIRE -> PowerShapes.HOT; case ROOT -> PowerShapes.SAP; case VAPOR, ICE -> 0xFFFFFF; case WATER -> NovaShapes.FOAM; case EARTH, MUD -> NovaShapes.CLAY; case WIND -> NovaShapes.GUST; case SLAG, THERMAL -> PowerShapes.HOT; case SAND -> NovaShapes.GRIT; case INK -> NovaShapes.PAPER; default -> PowerShapes.BONE; };
        int deep = switch (m) { case RIFT -> PowerShapes.VIOLET; case FIRE -> PowerShapes.EMBER; case ROOT -> PowerShapes.LEAF; case VAPOR -> PowerShapes.STEAM; case CLAW -> PowerShapes.SINEW; case WATER -> NovaShapes.SEA; case EARTH -> NovaShapes.SOIL; case MUD -> NovaShapes.MIRE; case WIND -> 0xB9CDB0; case ICE -> NovaShapes.ICE; case SLAG -> PowerShapes.COAL; case THERMAL -> PowerShapes.EMBER; case SAND -> NovaShapes.DUST; case INK -> NovaShapes.INK; default -> PowerShapes.HORN; };
        hot = SpellMarks.mix(hot, l.edge(), 0.35f);
        deep = SpellMarks.mix(deep, l.core(), 0.30f);
        Vec3 s = SpellMarks.side(d);
        Vec3[] live = shape(pen, l, hot, deep, c, d, s, size, age, go, o, id);
        if (m == Matter.RIFT) shape(pen, l, deep, PowerShapes.NIGHT, c.add(s.scale(0.22 + 0.05 * age)).subtract(d.scale(0.3)), d, s, size * 0.94, Math.max(0, age - 2), SpellMarks.in(Math.max(0, age - 2), 4), o * 0.45f, id); // o espaço guarda uma segunda cópia
        if (l.raw()) for (int i = 0; i < 4; i++) WeaponShapes.chip(pen, c, 0.07, id + i, age, l.dust(), o); // treino: lasca de madeira e corda
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.distanceToSqr(c) > NEAR) return;
        cling(pen, m, live, c, age, o, id);
    }

    /** O poder se prende nos pontos vivos do desenho. */
    private static void cling(Telegraph.Pen pen, Matter m, Vec3[] live, Vec3 c, float age, float o, int id) {
        for (int i = 0; i < live.length; i++) {
            Vec3 p = live[i], w = p.subtract(c);
            w = w.lengthSqr() < 1e-4 ? UP : w.normalize();
            switch (m) {
                case RIFT -> { PowerShapes.shard(pen, p.add(w.scale(0.04 * age)), 0.13, i + age * 0.12, PowerShapes.STONE, PowerShapes.VIOLET, o); WeaponShapes.diamond(pen, p, 0.10, age * 0.25 + i, o); }
                case FIRE -> PowerShapes.flame(pen, p.add(0, -0.1, 0), 0.55, age + 1 - i * 0.3f, id + i, o);
                case ROOT -> { PowerShapes.root(pen, new Vec3(p.x, c.y - 1.05, p.z), p, 0.12, SpellMarks.in(age, 5), id + i, Math.min(1, o * 1.6f)); PowerShapes.leaf(pen, p, i + age * 0.1, 0.24, o); }
                case VAPOR -> PowerShapes.puff(pen, p.add(0, -0.35, 0), 0.34 + 0.03 * age, age + i, id + i, o);
                case CLAW -> PowerShapes.hook(pen, p, w.add(0, 0.25, 0).normalize(), 0.42, PowerShapes.BONE, o);
                case PLATE -> PowerShapes.plate(pen, p.add(w.scale(0.03 * age)), UP.scale(0.2), SpellMarks.side(new Vec3(w.x, 0, w.z)).scale(0.17), o);
                default -> NovaShapes.cling(pen, m, p, w, age, id + i, o);
            }
        }
    }

    /** Gota de duas pontas nas cores do poder. */
    private static void gem(Telegraph.Pen pen, Vec3 c, double r, double turn, int hot, int deep, float alpha) {
        Vec3 a = new Vec3(Math.cos(turn), 0, Math.sin(turn)).scale(r * 0.62), b = new Vec3(-Math.sin(turn), 0, Math.cos(turn)).scale(r * 0.62), u = UP.scale(r);
        pen.quad(c.add(u), c.add(a), c.subtract(u), c.subtract(a), hot, alpha * 0.85f);
        pen.quad(c.add(u), c.add(b), c.subtract(u), c.subtract(b), deep, alpha * 0.7f);
    }

    private static Vec3 round(Vec3 c, Vec3 s, double r, double a) { return c.add(s.scale(Math.cos(a) * r)).add(0, Math.sin(a) * r, 0); }

    /** O desenho próprio da arma, de pé no plano do golpe. Devolve de 3 a 6 pontos vivos. */
    private static Vec3[] shape(Telegraph.Pen pen, WeaponLook l, int hot, int deep, Vec3 c, Vec3 d, Vec3 s, double r, float age, float go, float o, int id) {
        switch (l.kind()) {
            case FIO -> { // Lâmina Inscrita: um talho só, e as três inscrições acendem ao longo dele
                Vec3 w = s.add(0, 0.55, 0).normalize(), a = c.subtract(w.scale(r * 1.25));
                WeaponShapes.slash(pen, c, w, r * 1.25 * go, 0.07, hot, o);
                Vec3[] v = new Vec3[3];
                Vec3 n = d.cross(w).normalize();
                for (int i = 0; i < 3; i++) {
                    v[i] = a.add(w.scale(r * (0.65 + 0.6 * i)));
                    if (go * 3 < i) continue;
                    pen.tube(v[i].subtract(n.scale(0.34)), v[i].add(n.scale(0.34)), 0.02, 0.05, hot, o, 0.02);
                    pen.tube(v[i].add(n.scale(0.34)), v[i].add(n.scale(0.20)).add(w.scale(0.2)), 0.05, 0.008, deep, o, 0.02);
                    pen.tube(v[i].subtract(n.scale(0.34)), v[i].subtract(n.scale(0.16)).subtract(w.scale(0.2)), 0.02, 0.008, deep, o, 0.02);
                }
                return v;
            }
            case FIBRA -> { // madeira: feixe de lascas que abre
                Vec3[] v = new Vec3[5];
                for (int i = 0; i < 5; i++) { Vec3 w = s.scale(Math.cos(0.35 + i * 0.6)).add(0, Math.sin(0.35 + i * 0.6), 0); v[i] = c.add(w.scale(r * go)); pen.tube(c.add(w.scale(0.2)), v[i], 0.06, 0.006, i % 2 == 0 ? hot : deep, o, 0); }
                return v;
            }
            case HASTE -> { // lança: a haste atravessa, a fita gira em volta e três colares marcam o caminho
                Vec3 a = c.subtract(d.scale(r * 1.1)), b = c.add(d.scale(r * 1.5 * go));
                SpellMarks.light(pen, a, b, 0.05, hot, o);
                PowerShapes.lens(pen, b.subtract(d.scale(0.2)), d, UP, 0.8, 0.13, hot, o, hot, o);
                Vec3 was = null;
                for (int i = 0; i <= 18; i++) { double k = i / 18.0, t = k * 12 + age * 0.4, q = 0.16 + 0.2 * k; Vec3 p = a.lerp(b, k).add(s.scale(Math.cos(t) * q)).add(0, Math.sin(t) * q, 0); if (was != null) pen.tube(was, p, 0.03, 0.03, deep, o, 0); was = p; }
                Vec3[] v = new Vec3[3];
                for (int i = 0; i < 3; i++) { v[i] = a.lerp(b, 0.4 + 0.3 * i); WeaponShapes.halo(pen, v[i], s, UP, r * (0.28 + 0.12 * i) * (0.6 + 0.08 * age), 0.03, hot, o, 16); }
                return v;
            }
            case PAR -> { // Dentes do Vau: duas presas espelhadas que se cruzam
                for (int h = -1; h <= 1; h += 2) {
                    Vec3 k = c.add(s.scale(h * r * 0.5));
                    WeaponShapes.crescent(pen, k, UP, s.scale(-h), r * 0.95, 1.25, 0.2, 0.01, h < 0 ? hot : deep, o, 0, h < 0 ? go : SpellMarks.in(Math.max(0, age - 2), 4), 16);
                }
                return new Vec3[] {c.add(s.scale(-r * 0.75)).add(0, r * 0.7, 0), c.add(s.scale(r * 0.75)).add(0, r * 0.7, 0), c.add(s.scale(-r * 0.75)).add(0, -r * 0.45, 0), c.add(s.scale(r * 0.75)).add(0, -r * 0.45, 0)};
            }
            case PEDRA -> { // Décima Batida: o sino inteiro aparece, o badalo bate e o som corre em anéis
                Vec3 top = c.add(0, r * 0.95, 0);
                double[] w = {0.18, 0.38, 0.46, 0.56, 0.82};
                for (int h = -1; h <= 1; h += 2) for (int i = 0; i < 4; i++) pen.tube(top.add(s.scale(h * w[i] * r)).add(0, -0.42 * r * i, 0), top.add(s.scale(h * w[i + 1] * r)).add(0, -0.42 * r * (i + 1), 0), 0.05, 0.06, hot, o, 0);
                WeaponShapes.halo(pen, top.add(0, -1.68 * r, 0), s, d, 0.82 * r, 0.10, deep, o, 20);
                WeaponShapes.halo(pen, top.add(0, 0.12 * r, 0), s, UP, 0.14 * r, 0.05, hot, o, 10);
                Vec3 clap = top.add(s.scale(Math.sin(age * 0.8) * 0.5 * r)).add(0, -1.55 * r, 0);
                pen.tube(top, clap, 0.02, 0.04, deep, o, 0);
                gem(pen, clap, 0.2 * r, 0, hot, deep, o);
                for (int i = 0; i < 3; i++) if (age > i * 2) WeaponShapes.halo(pen, c, s, UP, r * (0.9 + 0.13 * (age - i * 2)), 0.035, hot, o * (0.9f - 0.25f * i), 24);
                return new Vec3[] {top, top.add(s.scale(-0.8 * r)).add(0, -1.68 * r, 0), top.add(s.scale(0.8 * r)).add(0, -1.68 * r, 0), clap};
            }
            case VIDRO -> { // Farol Submerso: a luz entra por um ponto e sai em leque de facetas
                Vec3[] v = new Vec3[5];
                Vec3 eye = c.subtract(d.scale(0.5 * r));
                for (int i = 0; i < 5; i++) {
                    double a = -0.75 + 0.375 * i, b = a + 0.30;
                    Vec3 p = eye.add(d.scale(Math.cos(a) * r * 1.6 * go)).add(s.scale(Math.sin(a) * r * 1.6 * go)), q = eye.add(d.scale(Math.cos(b) * r * 1.6 * go)).add(s.scale(Math.sin(b) * r * 1.6 * go));
                    pen.quad(eye, p.add(0, 0.3 * r, 0), q.add(0, 0.12 * r, 0), eye.add(0, -0.05, 0), i % 2 == 0 ? hot : deep, o * 0.42f);
                    pen.tube(p.add(0, 0.3 * r, 0), q.add(0, 0.12 * r, 0), 0.03, 0.03, hot, o, 0);
                    pen.tube(eye, p.add(0, 0.3 * r, 0), 0.02, 0.03, hot, o, 0);
                    v[i] = p.add(0, 0.3 * r, 0);
                }
                SpellMarks.crystal(pen, eye, 0.3 * r, age * 0.1, o, 1);
                return v;
            }
            case HORIZONTE -> { // Horizonte Partido: uma linha corta tudo e as duas metades do ar escorregam
                double slip = 0.06 * age;
                Vec3 a = c.subtract(s.scale(r * 1.7 * go)), b = c.add(s.scale(r * 1.7 * go));
                SpellMarks.light(pen, a, b, 0.05, hot, o);
                for (int h = -1; h <= 1; h += 2) {
                    Vec3 k = c.add(s.scale(h * slip)).add(0, h * (0.05 + slip * 0.4), 0);
                    WeaponShapes.crescent(pen, k, UP.scale(h), s, r * 1.05, 1.45, 0.05, 0.01, h > 0 ? hot : deep, o, 0, go, 20);
                    for (int i = 1; i < 4; i++) pen.tube(k.subtract(s.scale(r * (1 - 0.2 * i))).add(0, h * 0.2 * i, 0), k.add(s.scale(r * (1 - 0.2 * i))).add(0, h * 0.2 * i, 0), 0.012, 0.012, deep, o * 0.7f, 0);
                }
                return new Vec3[] {a, b, c.add(s.scale(slip)).add(0, r, 0), c.subtract(s.scale(slip)).add(0, -r * 0.8, 0)};
            }
            case VIGIA -> { // Fio da Vigília: dois traços que nunca se tocam e o olho da guarda entre eles
                Vec3 up = UP.scale(0.34 * r);
                for (int h = -1; h <= 1; h += 2) WeaponShapes.slash(pen, c.add(up.scale(h)), s, r * 1.3 * go, 0.05, h < 0 ? deep : hot, o);
                Vec3 was = null, low = null;
                for (int i = 0; i <= 12; i++) { double t = -1 + i / 6.0; Vec3 p = c.add(s.scale(t * r * 0.7)).add(0, 0.3 * r * (1 - t * t), 0), q = c.add(s.scale(t * r * 0.7)).add(0, -0.3 * r * (1 - t * t), 0); if (was != null) { pen.tube(was, p, 0.025, 0.025, hot, o, 0); pen.tube(low, q, 0.025, 0.025, hot, o, 0); } was = p; low = q; }
                WeaponShapes.halo(pen, c, s, UP, 0.2 * r, 0.06, hot, o, 14);
                gem(pen, c, 0.13 * r, age * 0.1, hot, deep, o);
                return new Vec3[] {c.add(s.scale(r * 1.2)).add(up), c.subtract(s.scale(r * 1.2)).subtract(up), c.add(s.scale(r * 0.7)), c.subtract(s.scale(r * 0.7))};
            }
            case LAJE -> { // Costela do Açude: lajes da barragem sobem lado a lado e a água escorre da borda
                Vec3[] v = new Vec3[5];
                for (int i = 0; i < 5; i++) {
                    float g = SpellMarks.in(Math.max(0, age - Math.abs(i - 2)), 3);
                    double tall = r * (1.15 - 0.18 * Math.abs(i - 2)) * g;
                    Vec3 b = c.add(s.scale((i - 2) * 0.46 * r)).add(0, -1.0, 0), e = b.add(0, tall + 0.3, 0), w = s.scale(0.2 * r);
                    pen.quad(b.add(w), e.add(w.scale(0.85)), e.subtract(w.scale(0.85)), b.subtract(w), deep, o * 0.85f);
                    pen.tube(e.add(w.scale(0.85)), e.subtract(w.scale(0.85)), 0.05, 0.05, hot, o, 0.02);
                    pen.tube(e.subtract(w.scale(0.3)), e.subtract(w.scale(0.3)).add(d.scale(0.3)).add(0, -tall * 0.8, 0), 0.035, 0.006, hot, o * 0.7f, 0.02);
                    v[i] = e;
                }
                return v;
            }
            case COBRE -> { // Lua de Cobre: a lua cheia nasce atrás do corte e o anel solto a circunda
                WeaponShapes.crescent(pen, c, UP.add(s).normalize(), UP.subtract(s).normalize(), r, 2.2 * go, 0.42 * r, 0.02, deep, o * 0.85f, 0, 1, 26);
                WeaponShapes.crescent(pen, c.add(d.scale(-0.02)), UP.add(s).normalize(), UP.subtract(s).normalize(), r * 1.03, 2.2 * go, 0.07, 0.02, hot, o, 0, 1, 26);
                double t = age * 0.35;
                Vec3 u = s.scale(Math.cos(t)).add(d.scale(Math.sin(t)));
                WeaponShapes.halo(pen, c, u, UP.scale(0.35).add(d.scale(0.5)), r * 1.25, 0.04, hot, o, 26);
                return new Vec3[] {round(c, s, r, 2.6), round(c, s, r, 0.9), round(c, s, r, -0.9), c.add(u.scale(r * 1.25))};
            }
            case REBITE -> { // Punhos do Fundidor: a prensa desce em quadrados e deixa quatro rebites quentes
                Vec3[] v = new Vec3[4];
                for (int q = 0; q < 3; q++) {
                    double w = r * (0.35 + 0.3 * q) * (0.7 + 0.05 * age);
                    Vec3 k = c.add(d.scale(0.35 * (2 - q) - 0.1 * age * 0.3)), was = null;
                    for (int i = 0; i <= 4; i++) { double a = Math.PI / 4 + i * Math.PI / 2; Vec3 p = round(k, s, w * 1.3, a); if (was != null) pen.tube(was, p, 0.05 - 0.01 * q, 0.05 - 0.01 * q, q == 1 ? deep : hot, o, 0); was = p; if (q == 2 && i < 4) v[i] = p; }
                }
                for (Vec3 p : v) { WeaponShapes.halo(pen, p, s, UP, 0.13, 0.13, hot, o, 8); pen.tube(p, p.add(p.subtract(c).normalize().scale(0.35)), 0.04, 0.004, hot, o, 0); }
                return v;
            }
            case CRISTAL -> { // Cajado de Vidro: três prismas trocam feixes
                Vec3[] v = new Vec3[3];
                for (int i = 0; i < 3; i++) v[i] = round(c, s, r * go, Math.PI / 2 + i * Math.PI * 2 / 3 + age * 0.05);
                for (int i = 0; i < 3; i++) { SpellMarks.crystal(pen, v[i], 0.26 * r, age * 0.1 + i, o, 1); SpellMarks.light(pen, v[i], v[(i + 1) % 3], 0.035, i == 0 ? hot : deep, o); }
                pen.quad(v[0], v[1], v[2], v[2], deep, o * 0.22f);
                return v;
            }
            case PAPEL -> { // Grimório: as folhas saem em espiral, com a linha de tinta ainda correndo
                Vec3[] v = new Vec3[5];
                Vec3 was = null;
                for (int i = 0; i < 5; i++) {
                    double a = i * 1.25 + age * 0.16, q = r * (0.35 + 0.16 * i) * go;
                    Vec3 p = c.add(s.scale(Math.cos(a) * q)).add(d.scale(Math.sin(a) * q)).add(0, -0.4 + 0.24 * i, 0), w = s.scale(-Math.sin(a)).add(d.scale(Math.cos(a)));
                    SpellMarks.sheet(pen, p, w.scale(0.26 * r), UP.scale(0.34 * r), 0.08, o);
                    for (int j = -1; j <= 1; j++) pen.tube(p.subtract(w.scale(0.18 * r)).add(0, 0.13 * j * r, 0), p.add(w.scale((0.18 - 0.06 * (j + 1)) * r)).add(0, 0.13 * j * r, 0), 0.012, 0.012, deep, o, 0.03);
                    if (was != null) pen.tube(was, p, 0.02, 0.02, hot, o * 0.8f, 0);
                    v[i] = was = p;
                }
                return v;
            }
            case LATAO -> { // Foco da Lanterna: a gaiola de latão se fecha e a luz escapa pelas venezianas
                for (int i = 0; i < 6; i++) { double a = i * Math.PI / 3 + age * 0.04; Vec3 w = s.scale(Math.cos(a)).add(d.scale(Math.sin(a))).scale(r * 0.55); pen.tube(c.add(w).add(0, -0.7 * r, 0), c.add(w).add(0, 0.55 * r, 0), 0.03, 0.03, deep, o, 0); pen.tube(c.add(w).add(0, 0.55 * r, 0), c.add(0, 1.0 * r, 0), 0.03, 0.02, deep, o, 0); }
                Vec3[] v = new Vec3[4];
                for (int i = 0; i < 4; i++) { double y = (-0.5 + 0.3 * i) * r; WeaponShapes.halo(pen, c.add(0, y, 0), s, d, r * (0.55 + 0.6 * go + 0.03 * age), 0.05, hot, o * 0.8f, 18); v[i] = c.add(s.scale((i % 2 == 0 ? 1 : -1) * r * 0.9)).add(0, y, 0); }
                gem(pen, c, 0.28 * r, age * 0.1, hot, deep, o);
                return v;
            }
            default -> { // Arco da Mata: o arco se ergue no ar e solta uma revoada de cinco
                Vec3 k = c.subtract(d.scale(0.7 * r));
                WeaponShapes.crescent(pen, k, d, UP, r * 1.05, 1.2, 0.07, 0.02, deep, o, 0, 1, 18);
                Vec3 top = k.add(d.scale(Math.cos(1.2) * r)).add(0, Math.sin(1.2) * r, 0), low = k.add(d.scale(Math.cos(1.2) * r)).add(0, -Math.sin(1.2) * r, 0), nock = k.add(d.scale(-0.2 * r * (1 - go)));
                pen.tube(top, nock, 0.012, 0.012, hot, o, 0);
                pen.tube(low, nock, 0.012, 0.012, hot, o, 0);
                Vec3[] v = new Vec3[5];
                for (int i = 0; i < 5; i++) {
                    Vec3 w = d.add(s.scale((i - 2) * 0.22)).add(0, 0.10 * (2 - Math.abs(i - 2)), 0).normalize(), h = k.add(w.scale(r * (0.7 + 0.32 * age * 0.6)));
                    pen.tube(h.subtract(w.scale(0.7 * r)), h, 0.008, 0.03, hot, o, 0);
                    pen.tube(h, h.add(w.scale(0.22)), 0.08, 0.002, hot, o, 0);
                    v[i] = h.subtract(w.scale(0.6 * r));
                }
                return v;
            }
        }
    }
}
