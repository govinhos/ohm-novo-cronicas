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

        /**
         * O corpo de energia que o corte deixa: uma casca de cada lado do plano da lâmina ({@code thick} com sinal), que se solta do fio e abre
         * {@code drift} blocos para fora enquanto envelhece. {@code late} atrasa a casca inteira em ticks e {@code lift} a ergue: é assim que um
         * golpe só vira duas pinceladas. Tudo além de {@code hi} é cauda: quem mostra o alcance é {@link #strip}.
         */
        Geo.Form shell(double lo, double hi, double thick, double drift, double late, double lift) {
            return (u, v, age, o) -> {
                if (p.size() < 2) { o[0] = o[1] = o[2] = 0; return; }
                float t = (float) (Vfx.time - 1 - late), last = p.getLast().at, first = p.getFirst().at, head = Math.max(first, Math.min(t, last)), back = Math.min(head, Math.max(first, t - tail));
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

        /** Saia que a ponta arrasta no chão: base no caminho dela, crista de altura {@code h}, abrindo {@code drift} para fora. */
        Geo.Form skirt(double h, double drift, double late) {
            return (u, v, age, o) -> {
                if (p.size() < 2) { o[0] = o[1] = o[2] = 0; return; }
                float t = (float) (Vfx.time - 1 - late), last = p.getLast().at, first = p.getFirst().at, head = Math.max(first, Math.min(t, last)), back = Math.min(head, Math.max(first, t - tail));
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
        boolean heavy = c.great() && (c.style().equals("COBRE") || c.style().equals("PEDRA"));
        boolean fresh = com.ohm.combat.Sample.own(c.clip());
        float life = c.shuts() + p.tail + (heavy || fresh ? 5 + 1.5f * com.ohm.combat.Sample.rank(c.clip()) : 2); // as cascas atrasadas também precisam terminar
        p.until = Vfx.time + life + 2;
        Stage s = Stage.at(p.origin).while_(() -> who.isAlive() && !who.isRemoved());
        if (who == Minecraft.getInstance().player) s.rule();
        if (heavy && !aid) { if (c.style().equals("COBRE")) moon(s, p, c, life, art); else hammer(s, p, c, life, art); if (fresh) weight(s, p, c, life, art); power(s, p, c, life, 44); }
        else if (fresh) { steel(s, p, c, life); power(s, p, c, life, 36); }
        else dress(s, p, c, life, art, aid);
        if (!s.play()) return false;
        paths.add(p);
        return true;
    }

    /**
     * O corte do estilo novo (0.10.11): um corpo de luz com espessura, o fio claro preso ao alcance e, nos golpes de peso, o ar e o chão. A
     * raridade soma camadas (0.10.12): a rara solta ecos em todo corte e fere o ar; a épica repete o corte atrasado, acende o chão e solta
     * lascas. Cada matéria tem ainda a própria assinatura. Só o fio ({@link Path#strip} até 1,04) diz o alcance.
     */
    private static void steel(Stage s, Path p, Vfx.Cut c, float life) {
        String step = c.step();
        int rank = com.ohm.combat.Sample.rank(c.clip());
        boolean last = step.equals("5") || step.equals("arremate") || c.act() == 1 || c.act() == 3, big = last || step.equals("4") || step.equals("carregado") || step.equals("queda"), wide = last || rank >= 2 || step.equals("3") || step.equals("ar") || step.equals("carregado");
        boolean point = c.style().equals("HASTE") || c.style().equals("VIDRO") ? !step.equals("4") : step.equals("aparo") && !c.style().equals("HORIZONTE");
        int n = 36;
        double out = point ? 0.1 : big ? 1.0 : wide ? 0.7 : 0.45, fat = big ? 0.22 : 0.12;
        s.sheet("lua_sombra", Mats.Mode.VOID, dark(c.dust()), life, 0.6f, n, 4, 1, 0, p.shell(0.05, 1.06, 0, out * 0.5, 1, 0));
        s.sheet("corte_luz", Mats.Mode.VEIL, c.dust(), life, 0.7f, n, 4, 1, 0, p.strip(0.02, 1.04, 0));
        for (int h = -1; h <= 1; h += 2) s.sheet("lua_corpo", Mats.Mode.GLOW, h < 0 ? c.core() : c.edge(), life, 0.6f, n, 5, 1, 0, p.shell(0.35, 1.04, fat * h, out, 0, 0));
        s.sheet("corte_luz", Mats.Mode.GLOW, 0xFFF6E6, life, 0.7f, n, 2, 1, 0, p.strip(0.88, 1.04, 0));
        if (big || wide) {
            s.sheet("dobra", Mats.Mode.WARP, 0xFFFFFF, life, 0.7f, n, 3, 2, 0, p.shell(0.1, 1.25, fat, out, 0.4, 0));
            s.sheet("lua_corpo", Mats.Mode.VEIL, c.edge(), life, 0.5f, n, 4, 1, 0, p.shell(0.6, 1.02, 0.05, out + 0.7, 1.4, 0.08)); // a que se solta
        }
        if (big && !step.equals("carregado") || step.equals("corrida") || rank >= 3 && step.equals("carregado")) s.sheet("coroa", Mats.Mode.BODY, Soil.dust(p.origin), life, 0.65f, n, 4, 2, 0, p.skirt(0.6, 0.9, 0.3));
        if (big || rank >= 2) s.light(c.edge(), 3 + rank + (last ? 3 : 0), 4 + rank, 5 + rank);
        var me = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(c.who());
        Vec3 d = me == null ? new Vec3(0, 0, 1) : Geo.flat(me.getLookAngle()), chest = new Vec3(0, 1.15, 0);
        if (point && !c.left()) for (int i = 0; i < 1 + rank; i++) // a estocada fura o ar: aros que ela atravessa, um depois do outro
            s.sheet("onda", i == 0 ? Mats.Mode.WARP : Mats.Mode.GLOW, i == 0 ? 0xFFFFFF : i == 1 ? c.edge() : c.core(), 8, 0.4f, 26, 2, 2, 1 + i, Geo.gate(chest.add(d.scale(1.1 + 0.6 * i)), d, 0.1, (big ? 1.0 : 0.65) - 0.12 * i, i == 0 ? 0.5 : 0.14, 4));
        if (rank >= 2) {
            s.sheet("lua_corpo", Mats.Mode.GLOW, c.edge(), life, 0.45f, n, 3, 1, 0, p.shell(0.72, 1.0, -0.08, out + 0.4, 1.6, 0.2)); // o eco: o mesmo corte, mais fino e mais tarde
            s.jet(Stage.motes(c.edge(), c.core(), 6 + 5 * rank).from(chest.add(d.scale(1.2))).ball(0.8));
        }
        if (rank >= 3) {
            s.sheet("lua_corpo", Mats.Mode.VEIL, c.core(), life, 0.45f, n, 4, 1, 0, p.shell(0.5, 1.02, 0.14, out + 0.9, 2.8, -0.2));
            s.sheet("lua_sombra", Mats.Mode.VOID, dark(c.dust()), life, 0.5f, n, 3, 1, 0, p.shell(0.8, 1.04, 0, out + 0.2, 3.6, 0));
            s.jet(Stage.shards(c.edge(), c.core(), big ? 14 : 7).from(chest.add(d.scale(1.4))).cone(d, 55, 0.5));
        }
        switch (c.style()) {
            case "VIGIA" -> { if (big) for (int i = -1; i <= 1; i++) s.sheet("corte_luz", Mats.Mode.GLOW, i == 0 ? c.edge() : c.core(), 11, 0.4f, 16, 2, 1, 1 + Math.abs(i), Geo.blade(d.scale(1.6).add(Geo.side(d).scale(0.7 * i)), Geo.UP, Geo.side(d), i == 0 ? 2.6 : 1.8, 0.22, 5)); } // a vela: três luzes de pé
            case "HORIZONTE" -> { if (big) { // a linha fica no ar depois que a lâmina passou
                s.sheet("corte_luz", Mats.Mode.VOID, 0x2C2050, 15, 0.5f, 40, 2, 1, 2, Geo.arc(chest, d, Geo.side(d), 1.75, 0.34, -1.5, 1.5, 4, 0));
                s.sheet("corte_luz", Mats.Mode.GLOW, c.edge(), 13, 0.5f, 40, 1, 1, 3, Geo.arc(chest, d, Geo.side(d), 1.78, 0.09, -1.5, 1.5, 4, 0));
            } }
            case "VIDRO" -> { // o Farol: a luz atravessa o vidro e deixa as cores dele separadas no corte
                s.sheet("corte_luz", Mats.Mode.GLOW, 0x9FD8E8, life, 0.5f, n, 2, 1, 0, p.shell(0.62, 0.78, 0.10, out + 0.35, 1, 0.12));
                s.sheet("corte_luz", Mats.Mode.GLOW, 0xF2D69A, life, 0.5f, n, 2, 1, 0, p.shell(0.44, 0.60, -0.10, out + 0.6, 2, -0.12));
                if (big) s.jet(Stage.motes(0xFFFFFF, 0xC9A8F0, 18).from(chest.add(d.scale(1.6))).ball(1).speed(0.1f, 0.5f));
            }
            case "REBITE" -> { // os Punhos: o metal ainda está quente, e o soco pesado espirra
                s.sheet("chama", Mats.Mode.GLOW, c.core(), life, 0.5f, n, 4, 2, 0, p.shell(-0.6, 1.2, 0.2, out + 0.3, 0.6, 0.1));
                if (big || step.equals("3")) s.sheet("onda", Mats.Mode.GLOW, 0xFF9A4A, 11, 0.35f, 28, 2, 3, 1, Geo.gate(chest.add(d.scale(1.0)), d, 0.15, big ? 1.1 : 0.7, 0.2, 5)).jet(Stage.sparks(0xFFE2B8, 0xFF9A4A, big ? 24 : 12).from(chest.add(d.scale(0.9))).cone(d, 40, 0.2));
            }
            case "LAJE" -> { // a Costela: a lâmina larga arrasta água de comporta
                s.sheet("agua", Mats.Mode.VEIL, 0x9FC4C8, life, 0.6f, n, 5, 2, 0, p.shell(0.3, 1.0, 0.16, out + 0.5, 1, 0));
                if (big) s.sheet("agua", Mats.Mode.BODY, 0xEAF6F2, life, 0.55f, n, 4, 3, 0, p.skirt(0.8, 1.1, 0.6)).jet(Stage.motes(0xEAF6F2, 0x9FC4C8, 24).from(chest.add(d.scale(1.4))).ball(1.1).speed(1, 3).fall(0.8f));
            }
            case "PAR" -> s.sheet("corte_luz", Mats.Mode.GLOW, c.left() ? c.dust() : c.core(), life, 0.5f, n, 2, 1, 0, p.shell(0.5, 0.75, 0.05, out + 0.25, 0.8, c.left() ? -0.12 : 0.12)); // cada mão deixa um segundo risco
            default -> { }
        }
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

    /** Marreta e foice no estilo novo (0.10.14): o golpe de peso, o que sai da esquiva e o que fecha ganham o que a raridade delas deve. */
    private static void weight(Stage s, Path p, Vfx.Cut c, float life, boolean art) {
        int n = 40, rank = com.ohm.combat.Sample.rank(c.clip());
        String step = c.step();
        boolean last = art || step.equals("5") || step.equals("arremate"), big = last || step.equals("4") || step.equals("carregado");
        if (rank < 2) return;
        s.sheet("lua_corpo", Mats.Mode.GLOW, c.edge(), life, 0.45f, n, 3, 1, 0, p.shell(0.72, 1.0, -0.1, 0.9, 1.6, 0.2)).light(c.edge(), 3 + rank + (last ? 3 : 0), 4 + rank, 5 + rank);
        if (big) s.sheet("coroa", Mats.Mode.BODY, Soil.dust(p.origin), life, 0.65f, n, 4, 3, 0, p.skirt(0.6, 1.4, 0.6)).sheet("lua_corpo", Mats.Mode.VEIL, c.core(), life, 0.5f, n, 4, 1, 0, p.shell(0.5, 1.02, 0.2, 1.5, 2.6, -0.2)).jet(Stage.chunks(p.origin, last ? 16 : 9).ring(1.6).speed(2, 5));
        if (rank >= 3) s.sheet("lua_sombra", Mats.Mode.VOID, dark(c.dust()), life, 0.5f, n, 3, 1, 0, p.shell(0.8, 1.04, 0, 0.7, 3.6, 0)).jet(Stage.shards(c.edge(), c.core(), big ? 16 : 8).from(new Vec3(0, 1.1, 0)).ball(1.3));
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
        p.p.add(new Point(root, tip, at));
        while (p.p.size() > 3 && p.p.get(2).at < Vfx.time - 1 - p.tail) p.p.removeFirst();
    }

    static void tick() { paths.removeIf(p -> Vfx.time > p.until); }
    static void clear() { paths.clear(); }
}
