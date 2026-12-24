package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import com.ohm.combat.WeaponFx;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import static com.ohm.client.vfx.Blades.dark;

/**
 * O que cada arma deixa no mundo. Foice: aro inteiro, borda acesa e centro que esvazia. Marreta: ar comprimido, sulco, coroa de pedaços do
 * chão pisado e o anel que volta avisando o eco. O raio desenhado é o raio que fere. As outras armas ganham faíscas e matéria por cima do
 * desenho que já tinham.
 */
final class WeaponScenes {
    private WeaponScenes() {}

    /** Verdadeiro quando a cena toma o lugar da malha antiga. */
    static boolean mark(Vfx.Mark m) {
        return switch (m.kind()) {
            case WeaponFx.HIT -> hit(m);
            case WeaponFx.SLAM -> slam(m);
            case WeaponFx.ECHO -> echo(m);
            case WeaponFx.RING -> ring(m);
            case WeaponFx.REPLY -> { reply(m); yield false; }
            case WeaponFx.CONE, WeaponFx.PRESS -> { push(m); yield false; }
            default -> false;
        };
    }

    // ------------------------------------------------------------------ contato
    private static boolean hit(Vfx.Mark m) {
        Vec3 at = m.at(0), d = m.at(3), s = Geo.side(d), u = s.cross(d).normalize();
        double big = m.great() ? 1.5 : 1, hard = 0.8 + 0.25 * m.v()[6];
        Stage c = Stage.at(at).id(m.id());
        switch (m.style()) {
            case "COBRE" -> { // duas curvas se cruzam atrás do alvo; a lâmina saiu do outro lado
                Vec3 back = d.scale(0.35 * big);
                for (int h = -1; h <= 1; h += 2) {
                    Vec3 r = s.scale(h).add(u.scale(0.55)).normalize();
                    c.sheet("corte_cobre", Mode.GLOW, h < 0 ? m.core() : m.edge(), 9, 0.35f, 20, 3, 1, h < 0 ? 0 : 1.5f, Geo.arc(back, d, r, 1.25 * big * hard, 0.55 * big, -1.5, 1.5, 3, 0.15));
                    c.sheet("corte_cobre", Mode.VOID, dark(m.dust()), 11, 0.4f, 20, 3, 1, h < 0 ? 0 : 1.5f, Geo.arc(back.scale(1.3), d, r, 1.25 * big * hard, 0.75 * big, -1.4, 1.4, 4, 0.15));
                }
                c.jet(Stage.shards(m.edge(), m.core(), 4).cone(d, 22, 0.1)).jet(Stage.sparks(m.edge(), m.core(), (float) (10 * hard)).cone(d, 34, 0.1)).light(m.core(), 4, 4, 4);
            }
            case "PEDRA" -> { // o ar não tem para onde ir: anel de pressão, pó e nenhum brilho de fio
                c.sheet("onda", Mode.WARP, 0xFFFFFF, 8, 0.4f, 24, 2, 3, 0, Geo.gate(Vec3.ZERO, d, 0.2, 1.5 * big * hard, 0.7 * big, 5));
                c.sheet("onda", Mode.VEIL, m.edge(), 7, 0.3f, 24, 2, 3, 0, Geo.gate(Vec3.ZERO, d, 0.15, 1.2 * big * hard, 0.4 * big, 4));
                c.sheet("corte_peso", Mode.BODY, m.dust(), 9, 0.4f, 20, 3, 1, 0, Geo.gate(d.scale(0.3), d, 0.3, 0.95 * big, 0.45 * big, 5));
                c.jet(Stage.smoke(m.dust(), m.core(), (float) (6 * big)).cone(d, 50, 0.2).speed(1.5f, 4)).jet(Stage.shards(m.core(), m.dust(), 5).cone(d, 45, 0.2)).light(m.edge(), 4, 4, 3);
            }
            case "LAJE" -> {
                c.sheet("corte_peso", Mode.BODY, m.core(), 9, 0.4f, 20, 3, 1, 0, Geo.arc(d.scale(-0.4), d, u, 1.3 * big, 0.7 * big, -1.2, 1.2, 3, 0));
                c.sheet("corte_luz", Mode.GLOW, m.edge(), 7, 0.35f, 20, 2, 1, 0, Geo.arc(d.scale(-0.4), d, u, 1.35 * big, 0.25, -1.2, 1.2, 3, 0));
                c.jet(Stage.shards(m.edge(), m.core(), 7).cone(d, 40, 0.15)).jet(Stage.sparks(m.edge(), m.core(), 6).cone(d, 30, 0.1));
            }
            case "REBITE" -> c.sheet("chama", Mode.GLOW, m.core(), 8, 0.3f, 18, 2, 3, 0, Geo.gate(Vec3.ZERO, d, 0.1, 0.75 * hard, 0.35, 4)).jet(Stage.sparks(m.edge(), m.core(), 14).cone(d, 45, 0.05)).light(m.core(), 3, 3, 3);
            case "VIDRO", "CRISTAL" -> c.jet(Stage.shards(m.edge(), m.core(), 9).cone(d, 50, 0.1)).jet(Stage.motes(m.edge(), m.dust(), 6).ball(0.3));
            case "FIBRA", "ARCO" -> c.jet(Stage.shards(m.core(), m.dust(), 4).cone(d, 45, 0.1));
            default -> c.sheet("corte_luz", Mode.GLOW, m.core(), 7, 0.3f, 16, 2, 1, 0, Geo.arc(d.scale(-0.3), d, s.add(u.scale((m.id() & 1) == 0 ? 0.7 : -0.7)).normalize(), 0.95 * hard, 0.35, -1.3, 1.3, 2.5f, 0)).jet(Stage.sparks(m.edge(), m.core(), (float) (9 * hard)).cone(d, 32, 0.08));
        }
        return c.play() && m.great() && !m.style().equals("LAJE");
    }

    /** A resposta do corpo: cedeu na postura, quebrou, ou nada aconteceu. */
    private static void reply(Vfx.Mark m) {
        Vec3 d = m.at(3);
        int what = m.n(6);
        Stage c = Stage.at(m.at(0)).id(m.id());
        if (what == 2) c.sheet("onda", Mode.GLOW, 0xF8F0DE, 10, 0.3f, 26, 2, 3, 0, Geo.gate(Vec3.ZERO, d, 0.2, 1.7, 0.35, 5)).jet(Stage.shards(0xF8F0DE, 0x9A8E80, 12).ball(0.3)).light(0xF8F0DE, 5, 5, 4);
        else if (what == 3) c.sheet("onda", Mode.BODY, 0x9A8E80, 6, 0.3f, 18, 2, 2, 0, Geo.gate(Vec3.ZERO, d, 0.35, 0.6, 0.12, 3));
        else c.jet(Stage.shards(0xE8DCC4, 0x9A8E80, 4).cone(d.scale(-1), 40, 0.1));
        c.play();
    }

    // ------------------------------------------------------------------ marreta
    /** chão, raio do choque, raio do eco, ticks até o eco. Raio menor que um bloco: o golpe já aconteceu e só o aviso continua. */
    private static boolean slam(Vfx.Mark m) {
        Vec3 at = m.at(0), y = new Vec3(0, 0.06, 0), north = new Vec3(0, 0, 1);
        float[] v = m.v();
        double r = v[3], wide = v[4];
        float due = Math.max(4, v[5]);
        int dust = Soil.dust(at);
        Stage c = Stage.at(at).id(m.id()).rule();
        // o anel que volta: chega ao centro no instante do eco
        c.sheet("onda", Mode.GLOW, m.edge(), due + 2, 0.9f, 44, 2, 6, 0, (u, w, age, o) -> { double q = wide + (0.35 - wide) * Math.min(1, age / due), k = q - 0.22 * (1 - w), t = u * Math.PI * 2; o[0] = Math.cos(t) * k; o[1] = 0.07; o[2] = Math.sin(t) * k; });
        c.sheet("onda", Mode.VEIL, m.core(), due + 2, 0.85f, 44, 1, 8, 0, Geo.ring(0.05, wide, wide, 0.10, 1, 0));
        if (r < 1) return c.play();
        double big = m.great() ? 1 : 0.7;
        c.sheet("rachadura", Mode.VOID, 0x1C1512, due + 14, 0.75f, 2, 2, 1, 0, Geo.ground(y, north, r * 1.15, 2));
        c.sheet("rachadura", Mode.GLOW, m.edge(), 9, 0.25f, 2, 2, 1, 0, Geo.ground(y.add(0, 0.02, 0), north, r * 1.05, 2));
        c.sheet("onda", Mode.WARP, 0xFFFFFF, 9, 0.45f, 40, 3, 4, 0, Geo.dome(Vec3.ZERO, 0.4, r * 1.15, 6, 0.02, 1.2)); // o ar comprimido sai em cúpula
        c.sheet("onda", Mode.VEIL, m.edge(), 6, 0.25f, 40, 3, 4, 0, Geo.dome(Vec3.ZERO, 0.3, r * 0.95, 5, 0.02, 0.9));
        c.sheet("corte_peso", Mode.BODY, dust, 13, 0.4f, 40, 3, 5, 0, Geo.ring(0.05, 0.3, r, 0.9 * big, 5, 0.75 * big)); // parede baixa de pó: acaba onde o golpe acaba
        c.jet(Stage.chunks(at, (float) (16 * big)).ring(r * 0.35).speed(2.5f, 5)).jet(Stage.chunks(at, (float) (10 * big)).cone(Geo.UP, 26, r * 0.4).speed(4, 8.5f));
        c.jet(Stage.smoke(dust, dark(dust) + 0x303030, (float) (14 * big)).ring(r * 0.55).speed(1, 3).size(0.35f, 0.8f));
        if (Soil.hard(at)) c.jet(Stage.sparks(m.edge(), 0xFFD9A0, 12).cone(Geo.UP, 62, 0.3));
        if (m.way() == 2) c.sheet("onda", Mode.GLOW, m.core(), 12, 0.3f, 40, 2, 4, 3, Geo.ring(0.12, 0.2, r * 0.8, 0.3, 6, 0));
        c.light(m.edge(), 9, (float) r + 3, 5);
        return c.play();
    }

    /** O segundo baque sai do mesmo ponto: hastes de pressão, sem repetir a coroa. */
    private static boolean echo(Vfx.Mark m) {
        Vec3 at = m.at(0);
        double r = m.v()[3];
        int dust = Soil.dust(at);
        Stage c = Stage.at(at).id(m.id()).rule();
        c.sheet("onda", Mode.GLOW, m.edge(), 11, 0.3f, 44, 2, 6, 0, Geo.ring(0.08, 0.3, r, 0.5, 6, 0.25));
        c.sheet("onda", Mode.VEIL, m.core(), 9, 0.3f, 36, 3, 5, 0, Geo.tube(Vec3.ZERO, 0.35, r * 0.5, 2.4, 4, 0.8));
        c.sheet("onda", Mode.WARP, 0xFFFFFF, 9, 0.4f, 36, 3, 4, 0, Geo.dome(Vec3.ZERO, r, 0.5, 7, 0.02, 1.3)); // desta vez a pressão volta para o centro
        c.sheet("corte_peso", Mode.BODY, dust, 14, 0.4f, 40, 3, 6, 1, Geo.ring(0.05, r * 0.4, r, 0.6, 6, 0.45));
        c.jet(Stage.chunks(at, 10).ring(r * 0.6).speed(1.5f, 3.5f)).jet(Stage.smoke(dust, dust, 8).ring(r * 0.7)).light(m.edge(), 6, (float) r + 2, 4);
        return c.play();
    }

    private static void push(Vfx.Mark m) { // cone e pressão das outras armas: só o ar
        Vec3 d = m.at(3);
        Stage.at(m.at(0)).id(m.id()).sheet("onda", Mode.WARP, 0xFFFFFF, 8, 0.4f, 24, 2, 3, 0, Geo.gate(new Vec3(0, 0.9, 0), d, 0.3, 1.6, 0.6, 6)).jet(Stage.smoke(m.dust(), m.core(), 5).cone(d, 35, 0.3).speed(2, 4)).play();
    }

    // ------------------------------------------------------------------ foice
    /** quem, frente, raio, raio fraco. A borda é forte; o meio esvazia porque ali o golpe pega de leve. */
    private static boolean ring(Vfx.Mark m) {
        var level = Minecraft.getInstance().level;
        Entity e = level == null ? null : level.getEntity(m.n(0));
        if (e == null) return false;
        Vec3 d = Geo.flat(m.at(1)), s = Geo.side(d), mid = new Vec3(0, 0.95, 0);
        double r = m.v()[4], weak = m.v()[5], w = m.great() ? 1.25 : 0.85;
        Stage c = Stage.at(e.position()).id(m.id()).rule();
        // três lâminas de energia na mesma volta, cada uma num plano e num tempo
        for (int i = 0; i < 3; i++) {
            Vec3 f = d.add(0, 0.16 * (i - 1), 0).normalize(), q = s.add(0, i == 1 ? 0 : 0.10 * (i - 1), 0).normalize();
            double from = -Math.PI * 0.95 + i * 0.35;
            if (i == 1) c.sheet("corte_cobre", Mode.VOID, dark(m.dust()), 14, 0.45f, 56, 4, 2, 0, Geo.arc(mid, f, q, r * 0.99, w * 1.25, from, from + Math.PI * 2, 4, 0.1));
            c.sheet("corte_cobre", Mode.GLOW, i == 1 ? m.edge() : m.core(), 11 + i, 0.4f, 56, 4, 2, i * 0.8f, Geo.arc(mid, f, q, r * (i == 1 ? 1 : 0.93), w * (i == 1 ? 1 : 0.6), from, from + Math.PI * 2, 4, 0.12 * (i - 1)));
        }
        c.sheet("corte_luz", Mode.GLOW, 0xFFF1DC, 10, 0.45f, 56, 1, 3, 0, Geo.arc(mid, d, s, r, 0.16, -Math.PI, Math.PI, 3.5f, 0)); // a borda exata
        c.sheet("dobra", Mode.WARP, 0xFFFFFF, 11, 0.5f, 48, 3, 4, 1, Geo.ring(0.95, 0.4, r, r * 0.55, 7, 0)); // o centro sai junto com ela
        c.sheet("onda", Mode.VEIL, m.core(), 12, 0.3f, 48, 2, 6, 2, Geo.ring(0.06, 0.5, r, 0.7, 6, 0.15));
        if (weak > 0) c.sheet("onda", Mode.VEIL, m.dust(), 12, 0.6f, 36, 1, 8, 0, Geo.ring(0.05, weak, weak, 0.09, 1, 0));
        if (m.way() == 2) c.sheet("corte_cobre", Mode.GLOW, m.core(), 12, 0.4f, 48, 3, 2, 2, Geo.arc(new Vec3(0, 0.25, 0), d, s, r * 0.75, 0.5, Math.PI, -Math.PI, 5, 0));
        c.jet(Stage.smoke(Soil.dust(e.position()), m.dust(), 12).ring(r * 0.6).speed(2, 4.5f).size(0.2f, 0.45f)).jet(Stage.sparks(m.edge(), m.core(), 18).ring(r * 0.85).speed(3, 7).from(mid)).jet(Stage.motes(m.edge(), m.core(), 14).ring(r * 0.9).from(mid).speed(0.5f, 1.5f));
        c.light(m.core(), 7, (float) r + 2, 6);
        return c.play();
    }
}
