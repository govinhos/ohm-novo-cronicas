package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import com.ohm.combat.Sample;
import com.ohm.compat.EpicFightPose;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.function.BooleanSupplier;

/**
 * O golpe segurado (0.10.12): a arma puxa a luz do lugar para dentro do fio, a carga cheia pulsa e o corte solta tudo no chão. A cena é a
 * mesma para todas as armas do estilo; as cores vêm da arma e o posto da raridade acrescenta camadas (1 incomum, 2 rara, 3 épica). Nada
 * aqui fere nem marca alcance. 0.10.46: nada mais envolve o corpo (saíram cúpula, espirais, tubo e lâminas em leque, que viravam uma aura
 * branca); a carga se lê no fio da arma e na terra que responde.
 */
final class Charges {
    private Charges() {}

    /** A arma como ela está neste quadro, em relação aos pés de quem a segura. */
    private static final class Edge {
        final Player who;
        final boolean left;
        final double lo, hi;
        float at = -1;
        Vec3 root = Vec3.ZERO, tip = new Vec3(0, 1, 0);
        Edge(Player who, boolean left, double lo, double hi) { this.who = who; this.left = left; this.lo = lo; this.hi = hi; }
        void read() {
            if (at == Vfx.time) return;
            at = Vfx.time;
            float pt = Mth.clamp(Vfx.time - Vfx.now(), 0, 1);
            Vec3[] b = EpicFightPose.blade(who, left, pt, lo, hi);
            if (b == null) return;
            Vec3 feet = who.getPosition(pt);
            root = b[0].subtract(feet);
            tip = b[1].subtract(feet);
        }

        /** Luz ao longo da arma, engrossando com a carga. {@code turn} escolhe o plano: duas cruzadas dão volume. */
        Geo.Form glow(boolean turn, double thin, double wide, float full, double past) {
            return (u, v, age, o) -> {
                read();
                Vec3 arm = tip.subtract(root), s = Geo.side(arm);
                if (turn) s = s.cross(arm).normalize();
                double k = Geo.smooth(age / full), w = (thin + (wide - thin) * k) * (1 + 0.14 * Math.sin(age * 1.4)) * Math.sin(Math.PI * Geo.clamp(0.10 + 0.86 * u)), q = u * (1 + past * k);
                put(o, root.x + arm.x * q + s.x * (v - 0.5) * w, root.y + arm.y * q + s.y * (v - 0.5) * w, root.z + arm.z * q + s.z * (v - 0.5) * w);
            };
        }

        /** Um fio de luz que sai do chão em volta e é bebido pela ponta; recomeça a cada {@code turn} ticks, cada vez mais depressa. */
        Geo.Form drink(int i, int of, float turn, double radius) {
            double a = i * Math.PI * 2 / of, h = 0.1 + 1.5 * Geo.rnd(of, i), off = Geo.rnd(i, of) * turn;
            return (u, v, age, o) -> {
                read();
                double p = ((age * (1 + age * 0.012) + off) % turn) / turn, t = Geo.clamp(p * 1.35 - 0.35 * (1 - u)), g = t * t, turnBy = a + 1.5 * g, r = radius * (1 - g);
                Vec3 end = root.lerp(tip, 0.55 + 0.45 * Geo.rnd(i, 7));
                double w = 0.055 * Math.sin(Math.PI * Geo.clamp(0.05 + 0.9 * u)) * (v - 0.5) * 2;
                put(o, end.x * g + Math.cos(turnBy) * r, h * (1 - g) + end.y * g + w, end.z * g + Math.sin(turnBy) * r);
            };
        }

        /** Clarão de quatro pontas na ponta da arma. */
        Geo.Form star(boolean up, double len, float ticks) {
            return (u, v, age, o) -> {
                read();
                double k = Math.sin(Math.PI * Geo.clamp(0.12 + 0.88 * age / ticks)), x = (u - 0.5) * 2 * len * k, w = (v - 0.5) * 0.16 * k * Math.sin(Math.PI * u);
                Vec3 s = Geo.side(Geo.flat(who.getLookAngle()));
                double a = up ? w : x, b = up ? x : w;
                put(o, tip.x + s.x * a, tip.y + b, tip.z + s.z * a);
            };
        }
    }

    private static void put(double[] o, double x, double y, double z) { o[0] = x; o[1] = y; o[2] = z; }

    /** Aro no chão que fecha sobre os pés e recomeça. */
    private static Geo.Form closing(double wide, float turn, double y) {
        return (u, v, age, o) -> {
            double p = (age % turn) / turn, r = wide * (1 - 0.72 * Geo.ease(p)), w = 0.34 * Math.sin(Math.PI * p), t = u * Math.PI * 2, q = r + w * (v - 0.5);
            put(o, Math.cos(t) * q, y + 0.10 * v * Math.sin(Math.PI * p), Math.sin(t) * q);
        };
    }

    static void play(int phase, Player who, boolean pair, Vfx.Cut c, int rank, float full, double lo, double hi, BooleanSupplier held) {
        Edge r = new Edge(who, false, lo, hi), l = pair ? new Edge(who, true, lo, hi) : null;
        switch (phase) {
            case 0 -> gather(who, r, l, c, rank, full, held);
            case 1 -> pulse(who, r, l, c, rank, held);
            default -> loose(who, c, rank, full);
        }
    }

    private static void gather(Player who, Edge r, Edge l, Vfx.Cut c, int rank, float full, BooleanSupplier held) {
        float life = Sample.MOST + 5;
        Vec3 at = who.position();
        int dust = Soil.dust(at);
        Stage s = Stage.at(at).follow(who, Vec3.ZERO).while_(held);
        if (who.isLocalPlayer()) s.rule();
        for (Edge e : l == null ? new Edge[] {r} : new Edge[] {r, l}) {
            s.sheet("cerda", Mode.VOID, Ink.ink(c.dust()), life, 0.95f, 14, 3, 1, 0, e.glow(false, 0.08, 0.34 + 0.06 * rank, full, 0.06)); // a tinta se junta na arma; o brilho é só o miolo
            s.sheet("fio_quente", Mode.GLOW, c.edge(), life, 0.95f, 14, 2, 1, 0, e.glow(false, 0.02, 0.07 + 0.02 * rank, full, 0.02));
            int n = l == null ? 2 + rank : 1 + rank;
            for (int i = 0; i < n; i++) s.sheet("corte_luz", Mode.GLOW, c.edge(), life, 0.95f, 12, 1, 1, 0, e.drink(i, n, 13, 1.7 + 0.25 * rank));
        }
        s.sheet("coroa", Mode.BODY, dust, life, 0.95f, 32, 2, 5, 0, closing(1.8 + 0.3 * rank, 11, 0.04)); // a poeira do lugar, puxada para os pés
        s.jet(Stage.chunks(at, 6 + 5 * rank).ring(1.1).speed(0.1f, 0.4f).fall(-0.09f).over(full).life(8, 16));
        s.jet(Stage.smoke(dust, Blades.dark(dust) + 0x202020, 4 + 2 * rank).ring(1.6).speed(-1.6f, -0.6f).over(full).life(10, 16));
        s.play();
    }

    /** Cheia: a ponta acende, o chão bate uma vez. */
    private static void pulse(Player who, Edge r, Edge l, Vfx.Cut c, int rank, BooleanSupplier held) {
        Vec3 at = who.position();
        int dust = Soil.dust(at);
        r.read();
        Stage s = Stage.at(at).follow(who, Vec3.ZERO).while_(held);
        if (who.isLocalPlayer()) s.rule();
        for (Edge e : l == null ? new Edge[] {r} : new Edge[] {r, l}) for (int i = 0; i < 2; i++) s.sheet("corte_luz", Mode.GLOW, c.edge(), 7, 0.5f, 12, 2, 1, 0, e.star(i == 1, 0.35 + 0.15 * rank, 7));
        s.sheet("coroa", Mode.BODY, dust, 11, 0.4f, 36, 3, 4, 0, Geo.ring(0.04, 0.4, 1.5 + 0.35 * rank, 0.4, 7, 0.25 + 0.08 * rank));
        s.jet(Stage.sparks(c.edge(), c.core(), 6 + 5 * rank).from(r.tip).ball(0.1)).jet(Stage.chunks(at, 4 + 3 * rank).ring(1).speed(1.5f, 3.5f));
        s.light(c.edge(), 4 + 2 * rank, 5 + rank, 6);
        s.play();
    }

    /** O corte saiu: o que estava preso volta para o chão atrás e se abre à frente. {@code full}: quanto da carga havia. */
    private static void loose(Player who, Vfx.Cut c, int rank, float full) {
        Vec3 at = who.position(), d = Geo.flat(who.getLookAngle()), chest = new Vec3(0, 1.05, 0);
        boolean all = full >= 1;
        Stage s = Stage.at(at);
        if (who.isLocalPlayer()) s.rule();
        int dust = Soil.dust(at);
        s.sheet("coroa", Mode.BODY, dust, 14, 0.4f, 36, 3, 4, 0, Geo.ring(0.04, 0.4, 1.3 + 1.2 * full, 0.5, 9, 0.45));
        s.jet(Stage.smoke(dust, Blades.dark(dust) + 0x303030, 5 + 5 * full).cone(d.scale(-1), 32, 0.3).speed(1.5f, 4)).jet(Stage.sparks(c.edge(), c.core(), 6 + 5 * rank * full).from(chest.add(d.scale(0.8))).cone(d, 40, 0.2));
        if (all) {
            s.sheet("rachadura", Mode.VOID, Blades.dark(dust), 26, 0.6f, 14, 2, 2, 1, Geo.lane(new Vec3(0, 0.05, 0), d, 2.2 + 0.5 * rank, 1.1, 3, 0));
            s.jet(Stage.chunks(at, 8 + 6 * rank).from(d.scale(1.2)).cone(d.add(0, 0.9, 0).normalize(), 40, 0.6).speed(3, 7)).light(c.edge(), 5 + 2 * rank, 6 + rank, 6);
        }
        s.play();
    }
}
