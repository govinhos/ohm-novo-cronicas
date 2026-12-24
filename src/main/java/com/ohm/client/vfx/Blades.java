package com.ohm.client.vfx;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A fita da lâmina. O caminho vem dos pontos que a arma ocupou na pose do Epic Fight ({@code WeaponMarks.sample}), só na janela em que o
 * golpe fere; aqui ele vira uma curva lisa e várias folhas com texturas próprias. A cena nasce um pouco antes da janela porque o Photon só
 * mostra no tick seguinte o que recebeu agora. Os braços de Nhar usam a mesma fita, sem janela ({@link #limb}).
 */
final class Blades {
    private record Point(Vec3 root, Vec3 tip, float at) {}

    /** O caminho de uma lâmina num golpe. */
    private static final class Path {
        final int who, track;
        final boolean left;
        final List<Point> p = new ArrayList<>();
        Vec3 origin = Vec3.ZERO;
        float tail, until;
        final Vec3[] mix = new Vec3[2];
        Path(int who, int track, boolean left) { this.who = who; this.track = track; this.left = left; }

        /** Onde a arma estava neste instante: curva que passa por todos os pontos, para o arco não ter quinas. */
        void when(float t) {
            int n = p.size(), i = 0;
            while (i < n - 2 && p.get(i + 1).at < t) i++;
            Point a = p.get(Math.max(0, i - 1)), b = p.get(i), c = p.get(Math.min(n - 1, i + 1)), d = p.get(Math.min(n - 1, i + 2));
            float k = c.at - b.at < 1e-4f ? 0 : Math.min(1, Math.max(0, (t - b.at) / (c.at - b.at)));
            mix[0] = curve(a.root, b.root, c.root, d.root, k);
            mix[1] = curve(a.tip, b.tip, c.tip, d.tip, k);
        }
        private static Vec3 curve(Vec3 a, Vec3 b, Vec3 c, Vec3 d, double t) {
            double t2 = t * t, t3 = t2 * t, w0 = -0.5 * t3 + t2 - 0.5 * t, w1 = 1.5 * t3 - 2.5 * t2 + 1, w2 = -1.5 * t3 + 2 * t2 + 0.5 * t, w3 = 0.5 * t3 - 0.5 * t2;
            return new Vec3(a.x * w0 + b.x * w1 + c.x * w2 + d.x * w3, a.y * w0 + b.y * w1 + c.y * w2 + d.y * w3, a.z * w0 + b.z * w1 + c.z * w2 + d.z * w3);
        }

        /** Faixa da arma entre duas frações dela. A cauda corre atrás da ponta e afina; depois do golpe, alcança a ponta e some. */
        Geo.Form strip(double lo, double hi, double lag) {
            return (u, v, age, o) -> {
                if (p.size() < 2) { o[0] = o[1] = o[2] = 0; return; }
                float t = Vfx.time - 1, last = p.getLast().at, first = p.getFirst().at, head = Math.min(t, last), back = Math.min(head, Math.max(first, t - tail));
                when((float) (back + (head - back) * u));
                double thin = Geo.smooth(Math.min(1, u * 1.7 + 0.08)), low = hi - (hi - lo) * thin, q = low + (hi - low) * v;
                o[0] = mix[0].x + (mix[1].x - mix[0].x) * q - origin.x;
                o[1] = mix[0].y + (mix[1].y - mix[0].y) * q - origin.y - lag * (1 - u) * (1 - v);
                o[2] = mix[0].z + (mix[1].z - mix[0].z) * q - origin.z;
            };
        }
    }

    private static final List<Path> paths = new ArrayList<>();

    private Blades() {}

    // ------------------------------------------------------------------ golpes
    static boolean open(Vfx.Cut c) {
        var level = Minecraft.getInstance().level;
        var who = level == null ? null : level.getEntity(c.who());
        if (who == null) return false;
        Path p = path(c.who(), c.track(), c.left());
        if (p != null) return true;
        p = new Path(c.who(), c.track(), c.left());
        boolean art = c.act() == 1 || c.act() == 3, aid = c.act() == 2;
        p.origin = who.position();
        p.tail = c.life() * (c.great() ? 0.95f : 0.8f) * (art ? 1.35f : aid ? 0.7f : 1);
        float life = c.shuts() + p.tail + 2;
        p.until = Vfx.time + life + 2;
        Stage s = Stage.at(p.origin);
        if (who == Minecraft.getInstance().player) s.rule();
        dress(s, p, c, life, art, aid);
        if (!s.play()) return false;
        paths.add(p);
        return true;
    }

    private static void dress(Stage s, Path p, Vfx.Cut c, float life, boolean art, boolean aid) {
        int n = c.great() ? 44 : 30;
        double lo = aid ? 0.55 : 0.02;
        switch (c.style()) {
            case "COBRE" -> { // a meia-lua: sombra de cobre, corpo que rasga e o fio claro que vai à frente
                s.sheet("corte_cobre", Mats.Mode.VOID, dark(c.dust()), life, 0.7f, n, 4, 1, 0, p.strip(lo - 0.05, 1.02, 0.10));
                s.sheet("corte_cobre", Mats.Mode.GLOW, c.core(), life, 0.7f, n, 4, 1, 0, p.strip(lo + 0.15, 1.06, 0));
                s.sheet("corte_luz", Mats.Mode.GLOW, c.edge(), life, 0.7f, n, 2, 1, 0, p.strip(0.80, 1.08, 0));
                if (c.great()) s.sheet("dobra", Mats.Mode.WARP, 0xFFFFFF, life, 0.7f, n, 2, 2, 0, p.strip(0.1, 1.15, 0.2));
            }
            case "PEDRA" -> { // sem fio: o ar empurrado, o pó que fica para trás e a face quente
                s.sheet("corte_peso", Mats.Mode.BODY, c.dust(), life, 0.7f, n, 4, 1, 0, p.strip(0.30, 1.06, 0.35));
                s.sheet("onda", Mats.Mode.VEIL, c.core(), life, 0.6f, n, 3, 2, 0, p.strip(0.45, 1.12, 0.15));
                s.sheet("corte_luz", Mats.Mode.GLOW, c.edge(), life, 0.55f, n, 2, 1, 0, p.strip(0.86, 1.0, 0));
                if (c.great()) s.sheet("dobra", Mats.Mode.WARP, 0xFFFFFF, life, 0.7f, n, 3, 2, 0, p.strip(0.3, 1.25, 0));
            }
            case "LAJE" -> {
                s.sheet("corte_peso", Mats.Mode.BODY, c.core(), life, 0.7f, n, 4, 1, 0, p.strip(lo + 0.1, 1.03, 0.15));
                s.sheet("corte_luz", Mats.Mode.GLOW, c.edge(), life, 0.7f, n, 2, 1, 0, p.strip(0.82, 1.05, 0));
            }
            case "VIDRO", "CRISTAL" -> {
                s.sheet("gelo", Mats.Mode.VEIL, c.core(), life, 0.6f, n, 4, 2, 0, p.strip(lo + 0.2, 1.02, 0));
                s.sheet("corte_luz", Mats.Mode.GLOW, c.edge(), life, 0.7f, n, 2, 1, 0, p.strip(0.78, 1.04, 0));
            }
            case "PAPEL" -> s.sheet("tinta", Mats.Mode.VOID, 0x2C2050, life, 0.6f, n, 3, 1, 0, p.strip(0.2, 1.05, 0));
            case "FIBRA" -> s.sheet("corte_luz", Mats.Mode.BODY, c.core(), life, 0.7f, n, 3, 1, 0, p.strip(0.35, 1.0, 0));
            case "REBITE" -> {
                s.sheet("chama", Mats.Mode.GLOW, c.core(), life, 0.5f, n, 3, 1, 0, p.strip(-0.5, 1.15, 0.1));
                s.sheet("corte_luz", Mats.Mode.GLOW, c.edge(), life, 0.6f, n, 2, 1, 0, p.strip(0.5, 1.1, 0));
            }
            default -> { // lâminas: véu largo da cor da arma e o fio
                s.sheet("corte_luz", Mats.Mode.VEIL, c.dust(), life, 0.7f, n, 4, 1, 0, p.strip(lo, 1.03, 0));
                s.sheet("corte_luz", Mats.Mode.GLOW, c.core(), life, 0.7f, n, 3, 1, 0, p.strip(lo + 0.35, 1.03, 0));
                if (!aid) s.sheet("corte_luz", Mats.Mode.GLOW, c.edge(), life, 0.7f, n, 2, 1, 0, p.strip(0.90, 1.03, 0));
            }
        }
        if (c.way() == 1) s.sheet("corte_luz", Mats.Mode.GLOW, c.edge(), life, 0.6f, n, 2, 1, 0, p.strip(1.10, 1.24, 0)); // ramo que vai além
        if (c.way() == 2) s.sheet("tendao", Mats.Mode.GLOW, c.edge(), life, 0.7f, n, 2, 2, 0, p.strip(0.30, 0.42, 0)); // ramo que segura
        switch (c.aethr()) {
            case 0 -> { }
            case 4 -> s.sheet("chama", Mats.Mode.GLOW, 0xC8573A, life, 0.5f, n, 3, 2, 0, p.strip(0.4, 1.2, -0.25)); // Orun: a chama sobe do fio
            case 5, 6 -> { for (int i = 0; i < 3; i++) s.sheet("garra", Mats.Mode.VOID, i == 1 ? 0x8E4A44 : 0xEDE1C8, life, 0.65f, n, 2, 1, 0, p.strip(0.52 + 0.2 * i, 0.68 + 0.2 * i, 0)); } // Nhar: três sulcos
            default -> { // Aethr: o ar demora a voltar ao lugar
                s.sheet("dobra", Mats.Mode.VOID, 0x2C2050, life, 0.6f, n, 3, 2, 0, p.strip(0.25, 1.1, 0.2));
                s.sheet("dobra", Mats.Mode.GLOW, 0xB79AF0, life, 0.5f, n, 2, 3, 0, p.strip(0.75, 1.16, 0.1));
            }
        }
        if (art && s.has(2)) s.light(c.core(), 5, 6, 8);
    }

    static int dark(int rgb) { return (rgb >> 1) & 0x7F7F7F; }

    // ------------------------------------------------------------------ membros
    /** Energia que acompanha um membro a mais, enquanto ele for desenhado. {@code part}: 0 direito, 1 esquerdo. */
    static void limb(int who, int part, Vec3 root, Vec3 tip) {
        int track = -1 - part;
        Path p = path(who, track, false);
        if (p == null) {
            var level = Minecraft.getInstance().level;
            var e = level == null ? null : level.getEntity(who);
            if (e == null) return;
            Path q = new Path(who, track, false);
            q.origin = e.position();
            q.tail = 9;
            q.until = Vfx.time + 6;
            float life = 400;
            Stage s = Stage.at(q.origin).while_(() -> Vfx.time < q.until && paths.contains(q));
            s.sheet("fumo", Mats.Mode.VOID, 0x2A1B24, life, 0.98f, 26, 3, 2, 0, q.strip(0.1, 1.25, -0.25)); // sombra que fica no ar
            s.sheet("tendao", Mats.Mode.GLOW, 0xC98A78, life, 0.98f, 26, 2, 2, 0, q.strip(0.55, 0.95, 0));
            if (!s.play()) return;
            paths.add(q);
            p = q;
        }
        p.until = Vfx.time + 4;
        add(p, root, tip, Vfx.time - 1);
    }

    // ------------------------------------------------------------------ caminho
    private static Path path(int who, int track, boolean left) { for (Path p : paths) if (p.who == who && p.track == track && p.left == left) return p; return null; }

    static void sample(int who, int track, boolean left, Vec3 root, Vec3 tip, float at) { Path p = path(who, track, left); if (p != null) add(p, root, tip, at); }

    private static void add(Path p, Vec3 root, Vec3 tip, float at) {
        if (!p.p.isEmpty() && at - p.p.getLast().at < 0.05f) return;
        p.p.add(new Point(root, tip, at));
        while (p.p.size() > 3 && p.p.get(2).at < Vfx.time - 1 - p.tail) p.p.removeFirst();
    }

    static void tick() { paths.removeIf(p -> Vfx.time > p.until); }
    static void clear() { paths.clear(); }
}
