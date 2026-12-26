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
    static final class Path {
        final int who, track;
        final boolean left;
        final List<Point> p = new ArrayList<>();
        Vec3 origin = Vec3.ZERO;
        float tail, until;
        /** O golpe começou com os pés no chão: só assim a arma pode levantar terra. */
        boolean low, over;
        /** Curva da lâmina: quanto a borda de fora corre à frente do cabo, em blocos (a Foice). */
        double hook;
        final Vec3[] mix = new Vec3[2];
        Path(int who, int track, boolean left) { this.who = who; this.track = track; this.left = left; }

        /** O instante que a cauda mostra; enquanto o contato segura o corpo, ela espera junto. */
        float clock(double late) { return (float) (Vfx.time - 1 - late - com.ohm.client.render.Impact.lag(who)); }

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

        /**
         * O corpo de energia que o corte deixa: uma casca de cada lado do plano da lâmina ({@code thick} com sinal), que se solta do fio e abre
         * {@code drift} blocos para fora enquanto envelhece. {@code late} atrasa a casca inteira em ticks e {@code lift} a ergue: é assim que um
         * golpe só vira duas pinceladas. Tudo além de {@code hi} é cauda: quem mostra o alcance é {@link #strip}.
         */
        Geo.Form shell(double lo, double hi, double thick, double drift, double late, double lift) {
            return (u, v, age, o) -> {
                if (p.size() < 2) { o[0] = o[1] = o[2] = 0; return; }
                float t = clock(late), last = p.getLast().at, first = p.getFirst().at, head = Math.max(first, Math.min(t, last)), back = Math.min(head, Math.max(first, t - tail));
                float me = (float) (back + (head - back) * u);
                when(Math.min(last, me + 0.35f));
                Vec3 ahead = mix[1];
                when(Math.max(first, me - 0.35f));
                Vec3 run = ahead.subtract(mix[1]);
                when(me);
                Vec3 arm = mix[1].subtract(mix[0]), n = arm.cross(run);
                n = n.lengthSqr() < 1e-8 ? Vec3.ZERO : n.normalize();
                double old = Geo.clamp((t - me) / tail), belly = Math.sin(Math.PI * Geo.clamp(0.05 + 0.92 * u)), q = lo + (hi - lo) * (1 - (1 - v) * belly) + drift * old / Math.max(0.3, arm.length()), z = thick * Math.sin(Math.PI * v) * belly * (0.6 + 0.8 * old);
                o[0] = mix[0].x + arm.x * q + n.x * z - origin.x;
                o[1] = mix[0].y + arm.y * q + n.y * z + lift * belly - origin.y;
                o[2] = mix[0].z + arm.z * q + n.z * z - origin.z;
            };
        }

        /** Onde a lâmina estava em {@code me} (fica em {@link #mix}) e o quanto corria: 0 quase parada, 1 a {@code ref} blocos por tick. */
        private double pace(float me, float first, float last, double ref, Vec3[] run) {
            float a = Math.max(first, me - 0.4f), b = Math.min(last, me + 0.4f);
            when(b);
            Vec3 ahead = mix[1];
            when(a);
            run[0] = ahead.subtract(mix[1]);
            when(me);
            return Geo.smooth(run[0].length() / Math.max(0.15, b - a) / ref);
        }

        /**
         * A pincelada (0.10.15): larga onde a ponta corre, fina onde ela arranca e onde freia. O fio fica preso em {@code hi}, que é o alcance; o
         * que engorda é o lado de dentro. {@code bow} dá volume, e a cauda ondula e segue um pouco o movimento antes de sumir.
         */
        Geo.Form brush(double lo, double hi, double ref, double bow, double drift, double late) {
            Vec3[] run = {Vec3.ZERO};
            return (u, v, age, o) -> {
                if (p.size() < 2) { o[0] = o[1] = o[2] = 0; return; }
                float t = clock(late), last = p.getLast().at, first = p.getFirst().at, head = Math.max(first, Math.min(t, last)), back = Math.min(head, Math.max(first, t - tail));
                float me = (float) (back + (head - back) * u);
                double fast = pace(me, first, last, ref, run);
                Vec3 arm = mix[1].subtract(mix[0]), n = arm.cross(run[0]), go = run[0].lengthSqr() < 1e-8 ? Vec3.ZERO : run[0].normalize();
                n = n.lengthSqr() < 1e-8 ? Vec3.ZERO : n.normalize();
                double old = Geo.clamp((t - me) / tail), body = Math.min(1, u * 2.2 + 0.05) * (1 - 0.35 * Geo.smooth((u - 0.85) / 0.15));
                double q = hi - (hi - lo) * (0.08 + 0.92 * fast) * body * (1 - 0.5 * old) * (1 - v) + drift * old / Math.max(0.3, arm.length());
                double z = bow * Math.sin(Math.PI * v) * fast * body + 0.20 * old * old * Math.sin(me * 1.9 + v * 2.6), on = 0.30 * old * fast + hook * fast * q * q;
                o[0] = mix[0].x + arm.x * q + n.x * z + go.x * on - origin.x;
                o[1] = mix[0].y + arm.y * q + n.y * z + go.y * on - origin.y;
                o[2] = mix[0].z + arm.z * q + n.z * z + go.z * on - origin.z;
            };
        }

        /** Risco fino no ponto {@code at} da arma, atravessado ao plano do corte: de lado a pincelada some, ele não. Só existe onde há velocidade. */
        Geo.Form vein(double at, double width, double ref, double late, double drift) {
            Vec3[] run = {Vec3.ZERO};
            return (u, v, age, o) -> {
                if (p.size() < 2) { o[0] = o[1] = o[2] = 0; return; }
                float t = clock(late), last = p.getLast().at, first = p.getFirst().at, head = Math.max(first, Math.min(t, last)), back = Math.min(head, Math.max(first, t - tail * 0.8f));
                float me = (float) (back + (head - back) * u);
                double fast = pace(me, first, last, ref, run);
                Vec3 arm = mix[1].subtract(mix[0]), n = arm.cross(run[0]), along = arm.lengthSqr() < 1e-8 ? Vec3.ZERO : arm.normalize();
                n = n.lengthSqr() < 1e-8 ? Vec3.ZERO : n.normalize();
                double old = Geo.clamp((t - me) / tail), w = (v - 0.5) * width * fast * fast * Math.min(1, u * 1.5 + 0.1), out = drift * old;
                Vec3 go = hook == 0 || run[0].lengthSqr() < 1e-8 ? Vec3.ZERO : run[0].normalize().scale(hook * fast * at * at);
                o[0] = mix[0].x + arm.x * at + (n.x + along.x) * 0.707 * w + along.x * out + go.x - origin.x;
                o[1] = mix[0].y + arm.y * at + (n.y + along.y) * 0.707 * w + along.y * out + go.y - origin.y;
                o[2] = mix[0].z + arm.z * at + (n.z + along.z) * 0.707 * w + along.z * out + go.z - origin.z;
            };
        }

        /** Saia que a ponta arrasta no chão: base no caminho dela, crista de altura {@code h}, abrindo {@code drift} para fora. */
        Geo.Form skirt(double h, double drift, double late) {
            return (u, v, age, o) -> {
                if (p.size() < 2) { o[0] = o[1] = o[2] = 0; return; }
                float t = clock(late), last = p.getLast().at, first = p.getFirst().at, head = Math.max(first, Math.min(t, last)), back = Math.min(head, Math.max(first, t - tail));
                float me = (float) (back + (head - back) * u);
                when(me);
                Vec3 out = Geo.flat(mix[1].subtract(origin));
                double old = Geo.clamp((t - me) / tail), low = Geo.clamp(1.6 - (mix[1].y - origin.y) * 0.8), rise = h * low * Math.sin(Math.PI * Geo.clamp(0.1 + 0.85 * u)) * Math.sin(Math.PI * Geo.clamp(0.2 + 0.8 * old));
                o[0] = mix[1].x + out.x * (drift * old + 0.35 * v * rise) - origin.x;
                o[1] = 0.05 + rise * v;
                o[2] = mix[1].z + out.z * (drift * old + 0.35 * v * rise) - origin.z;
            };
        }

        /** Faixa da arma entre duas frações dela. A cauda corre atrás da ponta e afina; depois do golpe, alcança a ponta e some. */
        Geo.Form strip(double lo, double hi, double lag) {
            return (u, v, age, o) -> {
                if (p.size() < 2) { o[0] = o[1] = o[2] = 0; return; }
                float t = clock(0), last = p.getLast().at, first = p.getFirst().at, head = Math.min(t, last), back = Math.min(head, Math.max(first, t - tail));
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
        p.low = who.onGround();
        boolean heavy = c.great() && (c.style().equals("COBRE") || c.style().equals("PEDRA"));
        boolean fresh = com.ohm.combat.Sample.own(c.clip());
        p.tail = fresh ? Ink.tail(c, art) : c.life() * (c.great() ? 0.95f : 0.8f) * (art ? 1.35f : aid ? 0.7f : 1);
        Path now = p;
        float life = c.shuts() + p.tail + (fresh ? 3 : heavy ? 5 : 2); // as cascas atrasadas também precisam terminar
        p.until = Vfx.time + life + 2;
        Stage s = Stage.at(p.origin).while_(() -> who.isAlive() && !who.isRemoved() && !now.over);
        if (who == Minecraft.getInstance().player) s.rule();
        if (fresh) { Ink.cut(s, p, c, life, art); power(s, p, c, life, 36); }
        else if (heavy && !aid) { if (c.style().equals("COBRE")) moon(s, p, c, life, art); else hammer(s, p, c, life, art); power(s, p, c, life, 44); }
        else dress(s, p, c, life, art, aid);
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
        power(s, p, c, life, n);
        if (art && s.has(2)) s.light(c.core(), 5, 6, 8);
    }

    /**
     * Foice colossal. Camadas de todo corte: sombra de cobre com a borda roída, duas cascas acesas que lhe dão espessura e o fio claro, que é
     * a única parte presa ao alcance. O gesto escolhe o resto: 1 solta a lua inteira pela diagonal, 2 cruza duas pinceladas em alturas
     * diferentes, 3 deita uma onda no chão enquanto o corpo sai.
     */
    private static void moon(Stage s, Path p, Vfx.Cut c, float life, boolean art) {
        int n = 48;
        String step = c.step();
        double out = art ? 1.5 : step.equals("1") ? 1.2 : 0.8, fat = art ? 0.42 : 0.30;
        s.sheet("lua_sombra", Mats.Mode.VOID, dark(c.dust()), life, 0.75f, n, 6, 1, 0, p.shell(-0.25, 1.12, 0, out * 0.6, 1, 0));
        for (int h = -1; h <= 1; h += 2) s.sheet("lua_corpo", Mats.Mode.GLOW, h < 0 ? c.core() : warm(c.core()), life, 0.65f, n, 6, 1, 0, p.shell(0.02, 1.06, fat * h, out, 0, 0));
        s.sheet("corte_luz", Mats.Mode.GLOW, 0xFFE9D2, life, 0.7f, n, 2, 1, 0, p.strip(0.82, 1.06, 0));
        s.sheet("dobra", Mats.Mode.WARP, 0xFFFFFF, life, 0.7f, n, 3, 2, 0, p.shell(0.1, 1.3, 0.3, out, 0.5, 0));
        switch (step) {
            case "2" -> { // o tronco inverteu: uma pincelada em cima e outra embaixo, a segunda chega depois
                s.sheet("lua_corpo", Mats.Mode.GLOW, c.edge(), life, 0.6f, n, 5, 1, 0, p.shell(0.30, 1.0, 0.18, 0.5, 1.5, 0.55));
                s.sheet("lua_corpo", Mats.Mode.GLOW, c.core(), life, 0.6f, n, 5, 1, 0, p.shell(0.25, 1.05, -0.18, 0.7, 2.6, -0.45));
            }
            case "3", "pivo", "corrida" -> { // a lâmina passa baixa: a poeira sobe em leque atrás dela
                s.sheet("coroa", Mats.Mode.GLOW, c.core(), life, 0.6f, n, 4, 2, 0, p.skirt(0.95, 1.3, 0.5));
                s.sheet("corte_peso", Mats.Mode.BODY, Soil.dust(p.origin), life, 0.7f, n, 4, 2, 0, p.skirt(0.7, 1.8, 1.4));
            }
            default -> { // a meia-lua inteira se solta e segue pela diagonal
                s.sheet("lua_corpo", Mats.Mode.VEIL, c.edge(), life, 0.55f, n, 5, 1, 0, p.shell(0.35, 1.02, 0.1, out + 1.1, 1.2, 0.1));
                s.sheet("corte_cobre", Mats.Mode.GLOW, c.edge(), life, 0.5f, n, 4, 1, 0, p.shell(0.45, 1.04, -0.1, out + 1.5, 2.2, 0));
            }
        }
        if (s.has(2)) { // cinema: ecos que se separam do corte, cada um mais fino
            for (int i = 1; i <= 2; i++) s.sheet("corte_cobre", Mats.Mode.GLOW, i == 1 ? c.edge() : c.core(), life, 0.5f, n, 3, 1, 0, p.shell(0.6 + 0.1 * i, 1.0, 0.25 * (i == 1 ? 1 : -1), out + 0.9 * i, 1.2 * i, 0.22 * (i == 1 ? 1 : -1)));
            s.light(c.core(), art ? 7 : 4, 6, 8);
        }
    }

    /**
     * Marreta colossal: nenhum fio. O que se vê é o ar que não coube na frente da cabeça: duas cascas grossas e rasgadas, o pó da face e, no
     * arranque rente ao chão, o sulco que a cabeça abre.
     */
    private static void hammer(Stage s, Path p, Vfx.Cut c, float life, boolean art) {
        int n = 44, dust = Soil.dust(p.origin);
        String step = c.step();
        double fat = art ? 0.75 : 0.52, out = art ? 0.9 : 0.6;
        for (int h = -1; h <= 1; h += 2) {
            s.sheet("pressao", Mats.Mode.BODY, h < 0 ? c.dust() : c.core(), life, 0.7f, n, 6, 1, 0, p.shell(0.20, 1.22, fat * h, out, 0, 0));
            s.sheet("pressao", Mats.Mode.VEIL, c.edge(), life, 0.5f, n, 5, 1, 0, p.shell(0.55, 1.30, fat * 1.25 * h, out + 0.3, 0.6, 0));
        }
        s.sheet("corte_peso", Mats.Mode.VOID, dark(c.dust()), life, 0.7f, n, 4, 1, 0, p.shell(0.45, 1.12, 0, 0.2, 0, 0));
        s.sheet("corte_luz", Mats.Mode.GLOW, c.edge(), life, 0.45f, n, 2, 1, 0, p.strip(0.80, 1.04, 0)); // a face quente: até aqui fere
        s.sheet("dobra", Mats.Mode.WARP, 0xFFFFFF, life, 0.7f, n, 5, 2, 0, p.shell(0.2, 1.5, fat, out + 0.4, 0, 0));
        if (!art && !step.equals("2") && !step.equals("ar")) { // rente ao chão: abre um sulco e joga a terra para fora
            s.sheet("coroa", Mats.Mode.BODY, dust, life, 0.7f, n, 4, 3, 0, p.skirt(0.9, 0.9, 0));
            s.sheet("corte_peso", Mats.Mode.BODY, dark(dust) + 0x202020, life, 0.75f, n, 3, 2, 0, p.skirt(0.5, 1.7, 1.2));
        }
        if (s.has(2)) {
            s.sheet("onda", Mats.Mode.GLOW, c.edge(), life, 0.4f, n, 2, 3, 0, p.shell(0.95, 1.35, fat * 1.4, out + 0.8, 1, 0));
            s.light(c.edge(), art ? 6 : 3, 5, 6);
        }
    }

    /** Cobre mais quente, para as duas cascas não terem o mesmo tom. */
    private static int warm(int rgb) { return Math.min(255, (rgb >> 16 & 255) + 40) << 16 | (rgb >> 8 & 255) * 4 / 5 << 8 | (rgb & 255) * 3 / 5; }

    /** O ramo da arma e a Manifestação ativa, por cima de qualquer corte. */
    private static void power(Stage s, Path p, Vfx.Cut c, float life, int n) {
        if (c.way() == 1) s.sheet("corte_luz", Mats.Mode.GLOW, c.edge(), life, 0.6f, n, 2, 1, 0, p.strip(1.10, 1.24, 0)); // ramo que vai além
        if (c.way() == 2) s.sheet("tendao", Mats.Mode.GLOW, c.edge(), life, 0.7f, n, 2, 2, 0, p.strip(0.30, 0.42, 0)); // ramo que segura
        switch (c.aethr()) {
            case 0 -> { }
            case 4 -> s.sheet("chama", Mats.Mode.GLOW, 0xC8573A, life, 0.5f, n, 3, 2, 0, p.shell(0.35, 1.15, 0.25, 0.9, 0.4, 0.25)).sheet("chama", Mats.Mode.GLOW, 0xFFB070, life, 0.4f, n, 3, 3, 0, p.shell(0.55, 1.1, -0.2, 0.5, 0, 0.1)); // Orun: a chama se solta do fio e sobe
            case 5, 6 -> { for (int i = 0; i < 3; i++) s.sheet("garra", Mats.Mode.VOID, i == 1 ? 0x8E4A44 : 0xEDE1C8, life, 0.65f, n, 2, 1, 0, p.shell(0.44 + 0.22 * i, 0.64 + 0.22 * i, 0.12 * (i - 1), 0.25 * i, 0.8 * i, 0.2 * (i - 1))); } // Nhar: três garras, uma atrás da outra
            default -> { // Aethr: o ar demora a voltar ao lugar
                s.sheet("pressao", Mats.Mode.VOID, 0x2C2050, life, 0.6f, n, 4, 2, 0, p.shell(0.25, 1.1, 0.2, 0.7, 2.2, 0)); // o rasgo chega atrasado
                s.sheet("dobra", Mats.Mode.GLOW, 0xB79AF0, life, 0.5f, n, 2, 3, 0, p.strip(0.75, 1.16, 0.1));
            }
        }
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
            s.sheet("fumo", Mats.Mode.VOID, 0x2A1B24, life, 0.98f, 26, 3, 2, 0, q.shell(0.05, 1.3, 0.22, 0.35, 0, 0)); // sombra grossa que fica no ar
            s.sheet("garra", Mats.Mode.GLOW, 0xEDE1C8, life, 0.98f, 26, 3, 1, 0, q.shell(0.62, 1.12, -0.1, 0.15, 0.4, 0)); // os dedos riscam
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
        if (p.track >= 0 && !p.p.isEmpty() && root.distanceToSqr(p.p.getLast().root) > 9) { p.over = true; p.p.clear(); p.until = 0; return; } // um salto no espaço não deixa fita
        p.p.add(new Point(root, tip, at));
        while (p.p.size() > 3 && p.p.get(2).at < Vfx.time - 1 - p.tail) p.p.removeFirst();
    }

    /** Para onde a ponta da arma corria há pouco, para o contato nascer na mesma direção. */
    static Vec3 heading(int who) {
        for (int i = paths.size() - 1; i >= 0; i--) {
            Path p = paths.get(i);
            int n = p.p.size();
            if (p.who == who && p.track >= 0 && n > 1) return p.p.get(n - 1).tip.subtract(p.p.get(Math.max(0, n - 4)).tip);
        }
        return Vec3.ZERO;
    }

    static void drop(int who) { for (Path p : paths) if (p.who == who && p.track >= 0) { p.over = true; p.until = 0; } }

    static void tick() { paths.removeIf(p -> Vfx.time > p.until); }
    static void clear() { paths.clear(); }
}
