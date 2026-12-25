package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import net.minecraft.world.phys.Vec3;

/**
 * Orun simples (0.10.13): uma cena por elemento e a dos quatro juntos. Cada um tem forma, ritmo e som próprios, não só cor: o fogo corre
 * pelo chão, a água vai e volta, a terra sobe em placas, o ar gira. As áreas são as de {@code combat/OrunFour}.
 */
final class OrunScenes {
    // números de PowerScenes: fogo, água, terra e vento, para as partículas
    private static final int FIRE = 1, WATER = 6, EARTH = 7, WIND = 8;
    private static final Vec3 Y = new Vec3(0, 0.08, 0), MID = new Vec3(0, 1.1, 0);

    private OrunScenes() {}

    static void play(Stage c, int k, Vec3 at, Vec3 b, Vec3 d, double a, float life, int id) {
        double far = Math.max(0.5, b.length());
        c.rule();
        switch (k) {
            case 16 -> fire(c, at, d, far, a, life, id);
            case 17 -> water(c, at, b, d, far, a, life);
            case 18 -> earth(c, at, d, a, life);
            case 19 -> wind(c, at, b, a, life);
            default -> all(c, at, d, a, id);
        }
        c.play();
    }

    /** O corpo atravessa e o caminho pega fogo atrás dele; no fim a chama abre em leque. */
    private static void fire(Stage c, Vec3 at, Vec3 d, double far, double a, float life, int id) {
        PowerScenes.fire(c, Y, d, far, life, id);
        Vec3 end = d.scale(far);
        c.sheet("rachadura", Mode.GLOW, 0xC8573A, life + 8, 0.5f, 20, 2, 3, 1, Geo.lane(Y, d, far, a * 1.6, 5, 0));
        for (int i = 0; i < 3; i++) c.sheet("chama", Mode.GLOW, i == 1 ? 0xFFE4C0 : 0xC8573A, 11, 0.4f, 28, 3, 3, 1 + 1.6f * i, Geo.gate(MID.add(d.scale(far * (0.25 + 0.3 * i))), d, 0.2, 1.1 + 0.2 * i, 0.5, 5)); // aros que ele rompe
        for (int h = -1; h <= 1; h += 2) c.sheet("chama", Mode.GLOW, h < 0 ? 0xC8573A : 0xFFB070, 14, 0.45f, 30, 3, 3, 4, Geo.arc(end.subtract(d.scale(1.2)).add(0, 1, 0), d, Geo.side(d).add(0, 0.5 * h, 0).normalize(), 2.2, 1.0, -1.3, 1.3, 5, 0.3 * h));
        PowerScenes.burst(c, FIRE, at, 26, d, 22, 0.5);
        c.jet(Stage.motes(0xFFB070, 0xC8573A, 26).from(end.scale(0.6)).ball(1.2).fall(-0.12f).over(12));
    }

    /** A onda vai baixa e transparente; o que volta é a água de verdade, em cordas que puxam até os pés. */
    private static void water(Stage c, Vec3 at, Vec3 b, Vec3 d, double far, double a, float life) {
        Vec3 s = Geo.side(d);
        c.sheet("agua", Mode.VEIL, 0xBFE0D6, 10, 0.5f, 24, 4, 2, 0, PowerScenes.crest(d, s, far, a, 0.7, 5));
        for (int i = -2; i <= 2; i++) { // cada corda sai da ponta e recolhe
            double off = i * a * 0.42;
            Vec3 from = d.scale(far * (1 - 0.06 * Math.abs(i))).add(s.scale(off));
            c.sheet("agua", i % 2 == 0 ? Mode.BODY : Mode.VEIL, i % 2 == 0 ? 0x6FA79A : 0xF1F7F2, 14, 0.6f, 26, 3, 2, 3 + 0.5f * Math.abs(i), (u, v, age, o) -> {
                double back = Geo.smooth((age - 2) / 8), head = 1 - back, t = head + (1 - head) * u * (1 - 0.35 * back), w = (0.34 - 0.10 * back) * Math.sin(Math.PI * Geo.clamp(0.08 + 0.88 * u)), y = 0.15 + 0.9 * Math.sin(Math.PI * t) * (0.6 + 0.4 * back), q = 0.16 * Math.sin(u * 9 - age * 0.9);
                o[0] = from.x * t + s.x * (q + (v - 0.5) * w * 0.5);
                o[1] = y + (v - 0.5) * w;
                o[2] = from.z * t + s.z * (q + (v - 0.5) * w * 0.5);
            });
        }
        for (int i = 0; i < 3; i++) c.sheet("agua", i == 2 ? Mode.VEIL : Mode.BODY, i == 0 ? 0x2E5A54 : i == 1 ? 0x6FA79A : 0xF1F7F2, 14, 0.4f, 40, 4, 4, 12 + i, Geo.ring(0.05, 0.4, 2.8 - 0.3 * i, 0.9, 6, 1.0 - 0.25 * i)); // e se fecha em coroa em volta de quem chamou
        c.jet(Stage.motes(0xBFE0D6, 0x6FA79A, 24).ring(1.4).delay(12).speed(1.5f, 4).fall(0.9f)).light(0x6FA79A, 4, 7, 14);
        PowerScenes.burst(c, WATER, at, 18, d, 26, 0.6);
    }

    /** Cinco placas saem do chão uma depois da outra, do meio para fora, e ficam de pé enquanto a proteção durar. */
    private static void earth(Stage c, Vec3 at, Vec3 d, double a, float life) {
        Vec3 s = Geo.side(d);
        int dust = Soil.dust(at);
        for (int i = -2; i <= 2; i++) {
            double lean = 0.12 * i, high = 2.3 - 0.35 * Math.abs(i), half = 0.42;
            Vec3 foot = s.scale(i * a * 0.44).add(d.scale(-0.16 * i * i));
            float born = 1.2f * Math.abs(i);
            for (int face = 0; face < 2; face++) {
                double deep = face == 0 ? 0.16 : -0.16;
                c.sheet("corte_peso", Mode.BODY, face == 0 ? dust : Blades.dark(dust) + 0x202020, life - born, 0.93f, 6, 5, 1, born, (u, v, age, o) -> {
                    double g = Geo.ease(age / 4), over = 1 + 0.10 * Math.sin(Math.PI * Geo.clamp(age / 7)), x = (u - 0.5) * 2 * half * (1 - 0.55 * v) + lean * v, h = high * v * g * over, z = deep * (1 - v) + 0.35 * v;
                    o[0] = foot.x + s.x * x + d.x * z;
                    o[1] = h;
                    o[2] = foot.z + s.z * x + d.z * z;
                });
            }
        }
        c.sheet("rachadura", Mode.VOID, 0x2A211A, life, 0.85f, 2, 2, 1, 0, Geo.ground(Y.add(d.scale(0.8)), d, 2.6, 4)).sheet("rachadura", Mode.GLOW, 0xE0B070, 16, 0.4f, 2, 2, 1, 1, Geo.ground(new Vec3(0, 0.10, 0).add(d.scale(0.8)), d, 2.4, 4));
        c.sheet("coroa", Mode.BODY, dust, 16, 0.4f, 40, 3, 4, 0, Geo.ring(0.05, 0.4, 3.0, 0.8, 7, 0.9));
        c.jet(Stage.chunks(at, 26).ring(1.2).speed(3, 7)).jet(Stage.smoke(dust, 0x8F7C58, 14).ring(1.4).speed(1.5f, 4)).light(0xE0B070, 4, 6, 8);
        PowerScenes.burst(c, EARTH, at, 14, null, 40, 1.0);
    }

    /** Um redemoinho fica no lugar de quem saiu e atira para cima o que estava perto; uma faixa mostra para onde ele foi. */
    private static void wind(Stage c, Vec3 at, Vec3 b, double a, float life) {
        for (int i = 0; i < 4; i++) c.sheet("onda", i % 2 == 0 ? Mode.GLOW : Mode.VEIL, i % 2 == 0 ? 0xFFFFFF : 0xE4EEDD, 18, 0.5f, 44, 2, 2, i * 0.8f, Geo.helix(Y, a * (0.95 - 0.12 * i), 0.5 + 0.2 * i, 3.4, 1.6, 0.34 - 0.05 * i, 9, i * 1.57));
        c.sheet("onda", Mode.VEIL, 0xE4EEDD, 16, 0.4f, 40, 5, 3, 1, Geo.tube(Vec3.ZERO, 0.8, a * 0.7, 3.2, 6, 2.2)).sheet("dobra", Mode.WARP, 0xFFFFFF, 14, 0.4f, 40, 5, 3, 0, Geo.tube(Vec3.ZERO, 1.0, a * 0.8, 3.4, 5, 1.4));
        c.sheet("onda", Mode.GLOW, 0xFFFFFF, 10, 0.35f, 44, 2, 4, 0, Geo.ring(0.08, 0.5, a, 0.35, 6, 0.15));
        for (int h = -1; h <= 1; h += 2) c.sheet("corte_luz", Mode.GLOW, 0xF4FBF2, 11, 0.35f, 26, 2, 1, 0, Geo.cord(new Vec3(0, 1 + 0.45 * h, 0), b.add(0, 1 + 0.3 * h, 0), 0.22, 4, 0.1, 0.25 * h));
        c.jet(Stage.smoke(Soil.dust(at), 0xE4EEDD, 14).ring(a * 0.6).speed(1, 3).fall(-0.3f)).jet(Stage.chunks(at, 10).ring(a * 0.5).speed(0.3f, 1).fall(-0.35f).life(12, 20));
        PowerScenes.burst(c, WIND, at, 16, Geo.UP, 30, 0.8);
    }

    /** Os quatro no mesmo círculo: a água recolhe (4), o ar ergue (16), o fogo sobe pelo meio (28), a terra fecha tudo (42). */
    private static void all(Stage c, Vec3 at, Vec3 d, double a, int id) {
        int dust = Soil.dust(at), end = 42;
        c.sheet("onda", Mode.VEIL, 0xF8F0DE, end + 4, 0.95f, 52, 1, 8, 0, Geo.ring(0.06, a * 0.6, a, 0.12, 8, 0)); // a área, do começo ao fim
        int[] tone = {0x6FA79A, 0xFFFFFF, 0xC8573A, 0xD8B078};
        for (int i = 0; i < 4; i++) { // quatro luzes que giram na borda e caem no centro, cada uma na sua hora
            double turn = i * Math.PI / 2;
            float fall = new float[] {4, 16, 28, 42}[i];
            c.sheet("corte_luz", Mode.GLOW, tone[i], fall + 4, 0.9f, 30, 2, 1, 0, (u, v, age, o) -> {
                double in = Geo.smooth((age - fall + 5) / 5), t = turn + age * 0.14 - 0.8 * (1 - u), r = a * 0.95 * (1 - in) + 0.1, w = 0.30 * Math.sin(Math.PI * Geo.clamp(0.05 + 0.92 * u));
                o[0] = Math.cos(t) * r;
                o[1] = 1.2 + 1.4 * in * Math.sin(Math.PI * in) + (v - 0.5) * w;
                o[2] = Math.sin(t) * r;
            });
        }
        for (int i = 0; i < 2; i++) c.sheet("agua", i == 0 ? Mode.BODY : Mode.VEIL, i == 0 ? 0x6FA79A : 0xF1F7F2, 14, 0.5f, 48, 4, 4, i, Geo.ring(0.05, a, 0.8, 1.3 - 0.3 * i, 12, 1.4 - 0.3 * i));
        for (int i = 0; i < 4; i++) c.sheet("onda", i % 2 == 0 ? Mode.GLOW : Mode.VEIL, 0xF4FBF2, 26, 0.6f, 48, 2, 3, 13 + i, Geo.helix(Y, a * (0.9 - 0.15 * i), 0.8, 6, 1.8, 0.42, 12, i * 1.57));
        c.sheet("dobra", Mode.WARP, 0xFFFFFF, 26, 0.6f, 40, 5, 3, 14, Geo.tube(Vec3.ZERO, 1.6, a * 0.8, 6, 10, 1.6));
        for (int i = 0; i < 3; i++) c.sheet("chama", Mode.GLOW, i == 0 ? 0xA8401E : i == 1 ? 0xC8573A : 0xFFE4C0, 18 - i * 2, 0.6f, 36, 6, 4, 26 + i, Geo.tube(Vec3.ZERO, a * (0.62 - 0.14 * i), a * (0.40 - 0.08 * i), 7 - i, 6, 1.4 + 0.5 * i));
        for (int i = 0; i < 8; i++) { // a terra: oito placas que se inclinam para dentro e se encontram
            double t = i * Math.PI / 4, cx = Math.cos(t), cz = Math.sin(t);
            c.sheet("corte_peso", Mode.BODY, i % 2 == 0 ? dust : Blades.dark(dust) + 0x303030, 30, 0.7f, 6, 5, 1, end - 6, (u, v, age, o) -> {
                double g = Geo.ease(age / 5), shut = Geo.smooth((age - 3) / 3), r = a * 0.92 - a * 0.62 * v * shut, w = (u - 0.5) * a * 0.72 * (1 - 0.55 * v);
                o[0] = cx * r - cz * w;
                o[1] = 3.2 * v * g * (1 - 0.25 * shut);
                o[2] = cz * r + cx * w;
            });
        }
        c.sheet("rachadura", Mode.VOID, 0x1E1612, 34, 0.7f, 2, 2, 1, end - 1, Geo.ground(Y, d, a * 1.1, 3)).sheet("rachadura", Mode.GLOW, 0xFFB070, 22, 0.45f, 2, 2, 1, end, Geo.ground(new Vec3(0, 0.10, 0), d, a, 3));
        for (int i = 0; i < 4; i++) c.sheet("onda", Mode.GLOW, tone[i], 13, 0.4f, 48, 2, 5, end + 1.2f * i, Geo.ring(0.08 + 0.05 * i, 0.4, a * (0.75 + 0.12 * i), 0.5, 7, 0.4)); // as quatro cores saem juntas
        c.sheet("dobra", Mode.WARP, 0xFFFFFF, 12, 0.4f, 40, 5, 3, end, Geo.dome(Vec3.ZERO, 0.6, a * 1.2, 6, 0.02, 1.45));
        c.jet(Stage.motes(0xBFE0D6, 0x6FA79A, 26).ring(a * 0.8).speed(-3, -1.5f).drag(0).over(10)).jet(Stage.chunks(at, 16).ring(a * 0.6).delay(14).speed(0.3f, 1).fall(-0.35f).life(18, 28));
        c.jet(Stage.sparks(0xFFE4C0, 0xC8573A, 34).delay(28).cone(Geo.UP, 28, 1.2)).jet(Stage.chunks(at, 34).ring(a * 0.5).delay(end).speed(3, 8)).jet(Stage.smoke(dust, 0x8F7C58, 24).ring(a * 0.7).delay(end).speed(2.5f, 6));
        c.light(0xFFB070, 5, (float) a + 7, end + 6);
    }
}
