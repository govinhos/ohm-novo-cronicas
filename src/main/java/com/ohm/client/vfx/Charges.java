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
 * aqui fere nem marca alcance.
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

        /** Lâminas de luz que se abrem em leque atrás da arma, uma depois da outra. */
        Geo.Form ghost(int i, double degrees, float born) {
            return (u, v, age, o) -> {
                read();
                double k = Geo.ease((age - born) / 6), a = Math.toRadians(degrees) * k + 0.02 * Math.sin(age * 0.5 + i), c = Math.cos(a), s = Math.sin(a);
                Vec3 arm = tip.subtract(root);
                double q = 0.15 + 0.85 * u, w = (v - 0.5) * 0.26 * k * Math.sin(Math.PI * Geo.clamp(0.06 + 0.9 * u)), up = 0.10 * Math.abs(degrees) / 20 * k;
                double x = root.x + arm.x * q, y = root.y + arm.y * q + w + up * u, z = root.z + arm.z * q;
                put(o, x * c - z * s, y, x * s + z * c);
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
        Stage s = Stage.at(at).follow(who, Vec3.ZERO).while_(held);
        if (who.isLocalPlayer()) s.rule();
        for (Edge e : l == null ? new Edge[] {r} : new Edge[] {r, l}) {
            for (int i = 0; i < 2; i++) s.sheet("fio_quente", Mode.GLOW, c.edge(), life, 0.95f, 14, 2, 1, 0, e.glow(i == 1, 0.03, 0.12 + 0.03 * rank, full, 0.02));
            s.sheet("cerda", Mode.VOID, Ink.ink(c.dust()), life, 0.95f, 14, 3, 1, 0, e.glow(false, 0.10, 0.50 + 0.12 * rank, full, 0.10)); // 0.10.15: a tinta se junta na arma; o brilho é só o miolo
            int n = l == null ? 3 + 3 * rank : 2 + 2 * rank;
            for (int i = 0; i < n; i++) s.sheet("corte_luz", Mode.GLOW, i % 2 == 0 ? c.core() : c.edge(), life, 0.95f, 12, 1, 1, 0, e.drink(i, n, 11, 1.7 + 0.25 * rank));
        }
        s.sheet("onda", Mode.VEIL, c.core(), life, 0.95f, 36, 2, 4, 0, closing(2.1 + 0.3 * rank, 9, 0.05));
        s.jet(Stage.chunks(at, 5 + 4 * rank).ring(1.1).speed(0.1f, 0.4f).fall(-0.09f).over(full * 0.8f).life(8, 15));
        s.jet(Stage.motes(c.edge(), c.core(), 8 + 8 * rank).ring(1.3).speed(0.1f, 0.5f).fall(-0.12f).over(full).life(10, 18));
        if (rank >= 2) {
            for (int i = 0; i < 2; i++) s.sheet("corte_luz", i == 0 ? Mode.GLOW : Mode.VEIL, i == 0 ? c.edge() : c.core(), life, 0.95f, 40, 2, 1, 3, Geo.helix(new Vec3(0, 0.1, 0), 1.25, 0.55, 1.9, 1.4, 0.16, full, i * Math.PI));
            s.sheet("pressao", Mode.WARP, 0xFFFFFF, life, 0.9f, 32, 4, 3, 0, Geo.dome(new Vec3(0, 1, 0), 2.4, 1.0, full, -0.6, 1.4));
        }
        if (rank >= 3) {
            for (int i = 0; i < 6; i++) { // três de cada lado; nascem de duas em duas até a carga encher
                int step = i / 2 + 1;
                float born = 3 + 4 * (step - 1);
                s.sheet("corte_luz", step == 1 ? Mode.GLOW : Mode.VEIL, step == 2 ? c.core() : c.edge(), life - born, 0.95f, 14, 2, 1, born, r.ghost(i, (i % 2 == 0 ? 1 : -1) * 20 * step, 0));
            }
            s.sheet("dobra", Mode.GLOW, c.core(), life, 0.95f, 44, 2, 6, 2, (u, v, age, o) -> { double t = u * Math.PI * 2 + age * 0.07, q = (1.35 + 0.22 * v) * Geo.ease(age / 10); put(o, Math.cos(t) * q, 0.06, Math.sin(t) * q); });
        }
        s.play();
    }

    private static void pulse(Player who, Edge r, Edge l, Vfx.Cut c, int rank, BooleanSupplier held) {
        Vec3 at = who.position();
        r.read();
        Stage s = Stage.at(at).follow(who, Vec3.ZERO).while_(held);
        if (who.isLocalPlayer()) s.rule();
        for (int i = 0; i < Math.min(2, rank); i++) s.sheet("onda", Mode.GLOW, i == 0 ? c.edge() : c.core(), 9, 0.4f, 40, 2, 3, i * 2.5f, Geo.ring(0.08 + 0.5 * i, 0.3, 1.9 + 0.35 * rank, 0.35, 7, 0.25));
        for (Edge e : l == null ? new Edge[] {r} : new Edge[] {r, l}) for (int i = 0; i < 2; i++) s.sheet("corte_luz", Mode.GLOW, 0xFFF6E6, 8, 0.6f, 12, 2, 1, 0, e.star(i == 1, 0.45 + 0.2 * rank, 8));
        s.jet(Stage.shards(c.edge(), c.core(), 5 + 5 * rank).from(r.tip).ball(0.15)).jet(Stage.sparks(c.edge(), c.core(), 6 + 5 * rank).from(r.tip).ball(0.1));
        if (rank >= 3) s.sheet("pressao", Mode.VEIL, c.edge(), 9, 0.4f, 30, 5, 3, 0, Geo.tube(Vec3.ZERO, 0.9, 0.5, 3.2, 5, 1.2));
        s.light(c.edge(), 4 + 2 * rank, 5 + rank, 7);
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
        s.sheet("onda", Mode.GLOW, c.edge(), 8, 0.35f, 36, 2, 3, 0, Geo.ring(0.10, 0.4, 1.6 + 1.0 * full, 0.3, 6, 0.1));
        s.jet(Stage.smoke(dust, Blades.dark(dust) + 0x303030, 5 + 5 * full).cone(d.scale(-1), 32, 0.3).speed(1.5f, 4)).jet(Stage.sparks(c.edge(), c.core(), 8 + 6 * rank * full).from(chest).cone(d, 40, 0.2));
        if (all) {
            s.sheet("onda", Mode.WARP, 0xFFFFFF, 9, 0.45f, 30, 2, 3, 1, Geo.gate(chest.add(d.scale(0.7)), d, 0.2, 1.8 + 0.2 * rank, 0.8, 5));
            s.jet(Stage.chunks(at, 6 + 4 * rank).cone(Geo.UP, 45, 0.6)).light(c.edge(), 5 + 2 * rank, 6 + rank, 8);
            if (rank >= 2) for (int i = 0; i < rank; i++) s.sheet("corte_luz", i == 0 ? Mode.GLOW : Mode.VEIL, i == 1 ? c.core() : c.edge(), 9, 0.4f, 30, 2, 1, 1 + 1.5f * i, Geo.gate(chest.add(d.scale(0.6 + 0.7 * i)), d, 0.15, 1.1 - 0.15 * i, 0.16, 5));
            if (rank >= 3) for (int h = -1; h <= 1; h += 2) s.sheet("lua_corpo", h < 0 ? Mode.GLOW : Mode.VOID, h < 0 ? c.core() : Blades.dark(c.dust()), 12, 0.4f, 36, 4, 1, h < 0 ? 0 : 1, Geo.helix(new Vec3(0, 0.1, 0), 0.7, 1.9, 2.4, 0.9, 0.5, 9, h < 0 ? 0 : Math.PI));
        }
        s.play();
    }
}
