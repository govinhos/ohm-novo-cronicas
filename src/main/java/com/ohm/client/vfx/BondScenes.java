package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * O enlace (0.10.23, combat/Bond): a habilidade ficou na arma e sai no primeiro golpe que acertar. São cenas pequenas de propósito, porque nascem em cima do
 * contato da arma: um fundo escuro, uma forma da matéria e, no máximo, um jato. A espera é um fio só em volta de quem a carrega.
 */
final class BondScenes {
    private static final Vec3 O = Vec3.ZERO, FOOT = new Vec3(0, -0.85, 0);
    private static final int IVORY = 0xF8F0DE, VIOLET = 0xB79AF0, NIGHT = 0x120C22, BONE = 0xEDE1C8, SINEW = 0x8E4A44, PIT = 0x120A0E;

    private BondScenes() {}

    static void play(Stage c, int power, int k, boolean waits, Vec3 d, float life, Entity e) {
        if (waits) ready(c, power, k, life, e); else { // presa ao inimigo, a cena vai com ele; sem inimigo, fica no chão do contato
            if (e != null) c.follow(e, new Vec3(0, e.getBbHeight() * 0.5, 0));
            struck(c, power, k, Geo.flat(d), e == null ? FOOT : new Vec3(0, -e.getBbHeight() * 0.5, 0));
        }
        c.play();
    }

    private static int tint(int power, int k) {
        return switch (power) { case 1 -> IVORY; case 3 -> 0xD8674E; default -> switch (k) { case 16 -> 0xFFB070; case 17 -> 0x6FA79A; case 18 -> 0xC9B48C; default -> 0xE6F0E8; }; };
    }

    /** A matéria ainda está com ele: um fio que dá uma volta na cintura e se apaga quando o golpe o leva, ou quando passa da hora. */
    private static void ready(Stage c, int power, int k, float life, Entity e) {
        if (e != null) c.follow(e, O);
        c.sheet("fio_quente", Mode.GLOW, tint(power, k), life, 0.75f, 30, 1, 1, 0, (u, v, age, o) -> {
            double t = u * Math.PI * 1.5 + age * 0.16, r = 0.62, w = 0.045 * Math.sin(Math.PI * Geo.clamp(u));
            o[0] = Math.cos(t) * r;
            o[1] = 0.95 + 0.10 * Math.sin(t * 2 + age * 0.05) + (v - 0.5) * w * 2;
            o[2] = Math.sin(t) * r;
        });
    }

    private static void struck(Stage c, int power, int k, Vec3 d, Vec3 foot) {
        Vec3 s = Geo.side(d), slant = s.add(0, 0.6, 0).normalize(), back = d.scale(-0.9);
        switch (power * 100 + k) {
            case 216 -> { // fogo: a chama corre pela linha do corte
                c.sheet("cerda", Mode.VOID, 0x2A120A, 13, 0.4f, 28, 3, 1, 1, Geo.arc(back, d, slant, 1.55, 0.6, -1.2, 1.2, 4, 0.1)).sheet("chama", Mode.GLOW, 0xC8573A, 12, 0.35f, 28, 3, 3, 2, Geo.arc(back, d, slant, 1.6, 0.42, -1.2, 1.2, 4, 0.1));
                c.jet(Stage.sparks(0xFFB070, 0xC8573A, 9).cone(d, 40, 0.2).delay(2));
            }
            case 217 -> { // água: cordas vêm dos lados e se fecham nele
                for (int h = -1; h <= 1; h += 2) c.sheet("agua", Mode.BODY, h < 0 ? 0x2E5A54 : 0x6FA79A, 14, 0.5f, 24, 3, 2, 1, Geo.cord(s.scale(2.6 * h).add(foot), d.scale(-0.15), 0.34, 4, 0.35, 0.18));
                c.sheet("onda", Mode.BODY, 0x6FA79A, 16, 0.5f, 40, 1, 2, 0, Geo.ring(-0.80, 3.0, 0.4, 0.14, 7, 0)); // o aro no chão fecha no centro: é para lá que ela puxa
                c.jet(Stage.motes(0xBFE0D6, 0x6FA79A, 8).ball(0.3).delay(4).speed(1, 3).fall(0.8f));
            }
            case 218 -> { // terra: o chão racha embaixo dele e as lascas sobem
                c.sheet("rachadura", Mode.VOID, 0x201A14, 24, 0.6f, 2, 2, 1, 1, Geo.ground(foot, d, 1.3, 3));
                for (int i = 0; i < 3; i++) { double off = (i - 1) * 0.6; c.sheet("lasca", Mode.BODY, i == 1 ? 0xC9B48C : 0x8C7650, 16, 0.6f, 12, 2, 1, 2 + 0.5f * i, Geo.blade(foot.add(s.scale(off)), Geo.UP.add(s.scale(off * 0.5)).normalize(), d.add(s.scale(0.6)).normalize(), 1.1 - 0.25 * Math.abs(i - 1), 0.30, 3)); }
            }
            case 219 -> { // ar: dois cortes que se cruzam, um depois do outro
                for (int i = 0; i < 2; i++) {
                    Vec3 w = s.scale(i == 0 ? 1 : -1).add(0, 0.7, 0).normalize();
                    c.sheet("cerda", Mode.VOID, 0x26302E, 9, 0.35f, 26, 2, 1, 1 + 3 * i, Geo.arc(back, d, w, 1.5, 0.30, -1.3, 1.3, 2, 0.05)).sheet("fio_quente", Mode.GLOW, 0xE6F0E8, 8, 0.35f, 26, 1, 1, 1 + 3 * i, Geo.arc(back, d, w, 1.55, 0.09, -1.3, 1.3, 2, 0.05));
                }
            }
            case 119 -> c.sheet("costura", Mode.VOID, NIGHT, 12, 0.45f, 28, 3, 1, 5, Geo.arc(back, d, slant, 1.55, 0.36, -1.25, 1.25, 2, 0)).sheet("fio_quente", Mode.GLOW, IVORY, 10, 0.4f, 28, 1, 1, 5.5f, Geo.arc(back, d, slant, 1.6, 0.07, -1.25, 1.25, 2, 0)); // o mesmo corte, outra vez
            case 120 -> c.sheet("lua_sombra", Mode.VOID, NIGHT, 10, 0.5f, 34, 3, 1, 0, Geo.gate(O, d, 1.8, 0.2, 0.45, 5)).sheet("fio_quente", Mode.GLOW, VIOLET, 9, 0.5f, 34, 1, 1, 0.5f, Geo.gate(O, d, 1.9, 0.15, 0.08, 5)).sheet("fio_quente", Mode.BODY, VIOLET, 14, 0.5f, 40, 1, 1, 0, Geo.ring(-0.80, 2.8, 0.35, 0.10, 6, 0)); // um centro pequeno que puxa, e o aro que o mostra no chão
            case 122 -> { // o peso volta: pedaços do teto só para ele
                for (int i = 0; i < 3; i++) { double off = (i - 1) * 0.45; c.sheet("abobada", i == 1 ? Mode.BODY : Mode.VOID, i == 1 ? 0x9A8E80 : 0x2C2050, 14, 0.6f, 2, 2, 1, 0.6f * i, AethrScenes.plate(t -> s.scale(off).add(0, 2.3 - 3.0 * Math.pow(Geo.clamp(t / 5), 2), 0), 0.42, 31 + i, 0.05)); }
                c.sheet("fio_quente", Mode.GLOW, VIOLET, 8, 0.4f, 34, 1, 1, 5, Geo.ring(-0.8, 0.2, 1.4, 0.10, 4, 0));
            }
            case 321 -> { // a carapaça ainda morde: três riscos escuros com osso na beira
                for (int i = -1; i <= 1; i++) c.sheet("garra", i == 0 ? Mode.BODY : Mode.VOID, i == 0 ? BONE : PIT, 12, 0.4f, 26, 2, 1, 1 + 0.4f * (i + 1), Geo.arc(back.add(0, 0.22 * i, 0), d, slant, 1.5, i == 0 ? 0.13 : 0.24, 1.2, -1.2, 3, 0.08));
            }
            default -> { // mãos saem do chão e o seguram
                for (int i = 0; i < 3; i++) c.sheet("tendao", i == 1 ? Mode.GLOW : Mode.VOID, i == 1 ? SINEW : PIT, 24, 0.6f, 28, 2, 2, 1 + 0.6f * i, Geo.helix(foot, 0.95, 0.5, 1.4, 0.9, i == 1 ? 0.12 : 0.24, 5, i * 2.1));
                c.sheet("rachadura", Mode.VOID, PIT, 24, 0.6f, 2, 2, 1, 0, Geo.ground(foot, d, 1.1, 2));
            }
        }
    }
}
