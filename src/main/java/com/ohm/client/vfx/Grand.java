package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import net.minecraft.world.phys.Vec3;

/**
 * Formas grandes dos golpes de arma (0.10.37, orientação 056), da referência em vídeo do criador: um leque aberto, um setor de luz, uma linha de pé, um
 * círculo fino no chão, uma esfera de talhos em volta do alvo. Cada uma é uma silhueta só, escura por baixo e acesa apenas na borda; o branco fica no contato.
 * Um golpe usa no máximo uma destas, e só o que fecha ou o que pede leitura.
 *
 * <p>Arma nova: escolha uma forma daqui em {@link Ink} antes de escrever outra.</p>
 */
final class Grand {
    static final int WHITE = 0xFFFFFF;

    private Grand() {}

    /** Leque aberto na frente do corpo: o golpe que varre tudo. {@code lean}: quanto a linha do corte sobe para a direita. */
    static void fan(Stage s, Vec3 at, Vec3 d, double lean, double r, double half, int dark, int light, float life, float wait) {
        Vec3 side = Geo.side(d).add(0, lean, 0).normalize();
        s.sheet("lua_sombra", Mode.VOID, dark, life + 2, 0.4f, 36, 3, 1, wait, Geo.arc(at, d, side, r, r * 0.42, half, -half, 2.5f, 0.15));
        s.sheet("corte_luz", Mode.GLOW, light, life, 0.35f, 36, 1, 1, wait, Geo.arc(at, d, side, r * 1.02, 0.13, half, -half, 2.5f, 0));
    }

    /** Setor de luz: o facho que o farol varreu. Véu fraco por dentro, uma linha na borda, e nada além dela. */
    static void sector(Stage s, Vec3 at, Vec3 d, double lean, double r, double from, double to, int veil, int light, float life) {
        Vec3 side = Geo.side(d).add(0, lean, 0).normalize();
        s.sheet("pressao", Mode.VEIL, veil, life, 0.35f, 32, 3, 1, 0, Geo.arc(at, d, side, r, r * 0.8, from, to, 3, 0));
        s.sheet("corte_luz", Mode.GLOW, light, life + 2, 0.4f, 32, 1, 1, 0, Geo.arc(at, d, side, r * 1.01, 0.09, from, to, 3, 0));
    }

    /** Feixe reto, com o escuro em cruz por baixo e um aro onde ele acaba. */
    static void beam(Stage s, Vec3 at, Vec3 d, double len, double width, int dark, int light, float life, float wait) {
        Vec3 side = Geo.side(d);
        s.sheet("lua_sombra", Mode.VOID, dark, life + 2, 0.4f, 24, 3, 1, wait, Geo.blade(at, d, side, len, width, 1.5f)).sheet("lua_sombra", Mode.VOID, dark, life + 2, 0.4f, 24, 3, 1, wait, Geo.blade(at, d, side.cross(d).normalize(), len, width, 1.5f));
        s.sheet("corte_luz", Mode.GLOW, light, life, 0.35f, 24, 1, 1, wait, Geo.blade(at, d, side.cross(d).normalize(), len, width * 0.36, 1.5f));
        s.sheet("onda", Mode.GLOW, light, life, 0.3f, 30, 1, 3, wait + 1, Geo.gate(at.add(d.scale(len * 0.86)), d, 0.08, width * 1.1, 0.07, 3));
    }

    /** Linha de pé: fica um instante no lugar em que a lâmina desceu. */
    static void pillar(Stage s, Vec3 foot, Vec3 across, double high, double width, int dark, int light, float life, float wait) {
        s.sheet("lua_sombra", Mode.VOID, dark, life + 2, 0.45f, 18, 2, 1, wait, Geo.blade(foot, Geo.UP, across, high, width * 2.6, 2));
        s.sheet("corte_luz", Mode.GLOW, light, life, 0.45f, 18, 1, 1, wait, Geo.blade(foot, Geo.UP, across, high * 1.04, width, 2));
    }

    /** Círculo fino no chão, que se abre e some. */
    static void circle(Stage s, double r, int light, float life, float wait) {
        s.sheet("corte_luz", Mode.GLOW, light, life, 0.45f, 52, 1, 1, wait, Geo.ring(0.05, r * 0.25, r, 0.07, 4, 0));
    }

    /** Esfera de talhos: meias-luas finas em volta do alvo, uma por vez, cada uma num plano. É o fecho das armas raras. */
    static void sphere(Stage s, int seed, Vec3 d, double r, int n, int dark, int core, int edge) {
        for (int i = 0; i < n; i++) {
            double w = i * Math.PI / n + Geo.rnd(seed, i) * 0.4, up = (Geo.rnd(seed, i + 7) - 0.5) * 1.6;
            Vec3 a = new Vec3(Math.cos(w), up, Math.sin(w)).normalize(), b = Geo.side(a).scale((i & 1) == 0 ? 1 : -1);
            s.sheet("lua_sombra", Mode.VOID, dark, 9, 0.4f, 26, 2, 1, 0.8f * i, Geo.arc(Vec3.ZERO, a, b, r, r * 0.30, -1.5, 1.5, 2, 0));
            s.sheet("corte_luz", Mode.GLOW, (i & 1) == 0 ? edge : core, 7, 0.35f, 26, 1, 1, 0.8f * i, Geo.arc(Vec3.ZERO, a, b, r * 1.02, 0.08, -1.5, 1.5, 2, 0));
        }
        s.sheet("onda", Mode.GLOW, WHITE, 7, 0.25f, 40, 1, 3, 0.8f * n, Geo.gate(Vec3.ZERO, d, 0.2, r * 1.35, 0.09, 4));
    }

    /** Esquiva na hora certa: um aro claro que se abre onde o corpo estava e poucas lascas de luz em volta. A silhueta é de render/Shunpo. */
    static void slip(Stage s, Vec3 d) {
        s.sheet("corte_luz", Mode.GLOW, 0xF4F0FF, 11, 0.4f, 52, 1, 1, 0, Geo.ring(0.06, 0.3, 1.5, 0.08, 5, 0)).sheet("onda", Mode.GLOW, 0xCFC4F2, 9, 0.3f, 44, 1, 3, 0.5f, Geo.gate(new Vec3(0, 1.0, 0), d, 0.5, 1.25, 0.07, 4));
        for (int i = 0; i < 8; i++) {
            double w = i * Math.PI / 4;
            Vec3 o = new Vec3(Math.cos(w), 0, Math.sin(w));
            s.sheet("lasca", Mode.GLOW, 0xF4F0FF, 12, 0.4f, 6, 1, 1, 0.3f * (i & 1), (u, v, age, q) -> {
                double r = 0.55 + 0.85 * Geo.ease(age / 8), y = 0.55 + 0.75 * (i(w) & 1) + age * 0.03, x = (v - 0.5) * 0.09;
                q[0] = o.x * r - o.z * x;
                q[1] = y + (u - 0.5) * 0.30;
                q[2] = o.z * r + o.x * x;
            });
        }
    }
    private static int i(double w) { return (int) Math.round(w * 4 / Math.PI); }
}
