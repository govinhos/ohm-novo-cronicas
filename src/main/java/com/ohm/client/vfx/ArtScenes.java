package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import com.ohm.combat.Arms;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import static com.ohm.client.vfx.Blades.dark;

/**
 * As técnicas do G no estilo novo (0.10.14). Cada uma tem uma cena de preparo, que anda com o corpo e dura até o contato, e a cena do contato,
 * que fica no lugar do golpe; a Vigília tem ainda a resposta. Vêm de {@code Sample.flair} e se somam ao desenho que já dizia a área
 * ({@link WeaponScenes} e as malhas): só ele e as bordas claras daqui marcam alcance. A raridade soma camadas, como nos cortes.
 */
final class ArtScenes {
    private static final Vec3 O = Vec3.ZERO, Y = new Vec3(0, 0.07, 0), CHEST = new Vec3(0, 1.15, 0);
    private static final int WHITE = 0xFFFFFF, LIGHT = 0xFFF6E6, VIOLET = 0xB79AF0, NIGHT = 0x2C2050, WATER = 0x9FC4C8, FOAM = 0xEAF6F2, EMBER = 0xFF9A4A;

    private ArtScenes() {}

    /** quem, lugar xyz, frente xyz, fase (0 preparo, 1 contato, 2 resposta), ticks, alcance, Energia. */
    static void mark(Vfx.Mark m) {
        var level = Minecraft.getInstance().level;
        Entity e = level == null ? null : level.getEntity(m.n(0));
        Arms.Profile arm = null;
        for (Arms.Profile a : Arms.ALL) if (a.id().equals(m.arm())) arm = a;
        if (arm == null) return;
        int rank = switch (arm.rarity()) { case COMMON -> 0; case UNCOMMON -> 1; case RARE -> 2; default -> 3; }, phase = m.n(7);
        Vec3 d = Geo.flat(m.at(4)), s = Geo.side(d);
        float t = Math.max(3, m.v()[8]);
        double r = m.v()[9];
        boolean power = m.v()[10] > 0;
        Stage c = Stage.at(m.at(1)).id(m.id());
        if (e == Minecraft.getInstance().player) c.rule();
        if (phase == 0) {
            if (e != null) c.follow(e, O);
            gather(c, m, arm.art(), d, s, t, rank, power);
        } else switch (arm.art()) {
            case RESSONANCIA -> resonance(c, m, d, s, r, power);
            case ESTOCADA -> thrust(c, m, d, s, r);
            case MERGULHO -> dive(c, m, d, s, r);
            case REVERBERACAO -> toll(c, m, d, s, r, rank);
            case REFRACAO -> beam(c, m, d, s, r, power);
            case OUTRA_MARGEM -> shore(c, m, d, s, r, power);
            case LUZ_DE_GUARDA -> { if (phase == 1) vigil(c, m, d, s, t, e); else reply(c, m, d, s, r); }
            case COMPORTA -> gate(c, m, d, s, r);
            case ANEL_MUDO -> moon(c, m, d, s, r);
            case MOLDE_PARTIDO -> press(c, m, d, s, r, power);
            default -> c.sheet("corte_luz", Mode.GLOW, m.edge(), 8, 0.35f, 24, 2, 1, 0, Geo.arc(CHEST, d, s, 1.6, 0.4, 1.2, -1.2, 3, 0.2)).jet(Stage.sparks(m.edge(), m.core(), 10).from(CHEST.add(d)).cone(d, 35, 0.2));
        }
        if (power && phase > 0) { // com Energia, o ar em volta do golpe responde
            c.sheet("onda", Mode.GLOW, VIOLET, 14, 0.35f, 52, 1, 8, 1, Geo.ring(0.10, 0.5, 2.6, 0.18, 8, 0.2)).sheet("dobra", Mode.WARP, WHITE, 12, 0.4f, 40, 4, 3, 0, Geo.dome(CHEST, 0.4, 2.2, 7, -1, 1.5));
            c.jet(Stage.motes(LIGHT, VIOLET, 22).from(CHEST).ball(1.4).swirl(2).fall(-0.2f));
        }
        c.play();
    }

    // ------------------------------------------------------------------ preparo
    private static void gather(Stage c, Vfx.Mark m, Arms.Art art, Vec3 d, Vec3 s, float t, int rank, boolean power) {
        Vec3 back = CHEST.add(d.scale(-0.35)).add(s.scale(0.4));
        switch (art) {
            case REVERBERACAO -> { // o chão se solta e sobe junto com a cabeça
                int dust = Soil.dust(m.at(1));
                c.sheet("coroa", Mode.BODY, dust, t + 1, 0.8f, 40, 3, 4, 0, Geo.ring(0.05, 2.2, 0.9, 0.7, t, 0.5)).sheet("onda", Mode.GLOW, m.edge(), t, 0.8f, 44, 1, 6, 0, Geo.ring(0.08, 2.6, 0.4, 0.16, t, 0))
                        .sheet("pressao", Mode.VEIL, m.core(), t, 0.7f, 36, 4, 3, 1, Geo.tube(O, 1.5, 0.5, 3.0, t * 0.8f, 1.4)).jet(Stage.chunks(m.at(1), 16).ring(1.5).speed(0.2f, 0.8f).fall(-0.35f).over(t * 0.6f).life(t * 0.6f, t));
            }
            case COMPORTA -> c.sheet("agua", Mode.VEIL, WATER, t + 2, 0.8f, 40, 3, 4, 0, Geo.ring(0.07, 2.4, 0.7, 0.8, t, 0.35)).sheet("onda", Mode.GLOW, FOAM, t, 0.8f, 40, 1, 6, 1, Geo.ring(0.10, 2.6, 0.5, 0.14, t, 0.2))
                    .jet(Stage.motes(FOAM, WATER, 18).ring(1.6).swirl(2).over(t).fall(-0.15f));
            case ANEL_MUDO -> { for (int i = 0; i < 2; i++) c.sheet("lua_corpo", i == 0 ? Mode.GLOW : Mode.VEIL, i == 0 ? m.edge() : m.core(), t + 1, 0.8f, 40, 2, 1, i, Geo.helix(new Vec3(0, 0.3, 0), 2.3, 0.6, 1.3, 0.9, 0.24, t, i * Math.PI)); }
            case MOLDE_PARTIDO -> { for (int h = -1; h <= 1; h += 2) c.sheet("chama", Mode.GLOW, h < 0 ? m.core() : EMBER, t + 1, 0.8f, 26, 2, 2, 0, Geo.gate(CHEST.add(s.scale(0.95 * h)), s, 0.9, 0.16, 0.3, t)).jet(Stage.sparks(m.edge(), EMBER, 8).from(CHEST.add(s.scale(0.95 * h))).ball(0.3).over(t).speed(0.5f, 2)); }
            case REFRACAO -> { // a lente bebe a luz de longe: três aros que se fecham, um dentro do outro
                Vec3 lens = CHEST.add(d.scale(0.7)).add(0, 0.1, 0);
                for (int i = 0; i < 3; i++) c.sheet("onda", i == 1 ? Mode.VEIL : Mode.GLOW, i == 1 ? m.dust() : m.core(), t, 0.75f, 36, 1, 4, 0.8f * i, Geo.gate(lens.add(d.scale(0.35 * i)), d, 1.7 - 0.3 * i, 0.14, 0.14, t - 1));
                c.sheet("lua_corpo", Mode.GLOW, LIGHT, t + 1, 0.85f, 20, 6, 1, 1, Geo.dome(lens, 0.02, 0.24, t, -1.5, 1.5)).jet(Stage.motes(LIGHT, m.core(), 22).from(lens).ball(1.4).swirl(5).over(t).life(4, 8)).light(m.core(), 5, 6, (int) t);
            }
            case LUZ_DE_GUARDA -> c.sheet("corte_luz", Mode.GLOW, m.edge(), t + 2, 0.7f, 20, 2, 1, 0, Geo.blade(d.scale(0.6).add(0, 0.2, 0), Geo.UP, s, 2.2, 0.5, t)).jet(Stage.motes(m.edge(), m.core(), 10).from(CHEST.add(d.scale(0.6))).ball(0.6));
            case MERGULHO -> { for (int h = -1; h <= 1; h += 2) c.sheet("agua", Mode.VEIL, WATER, t + 4, 0.5f, 22, 2, 2, 0, Geo.lane(Y.add(s.scale(0.35 * h)).subtract(d.scale(0.4)), d, 1.6, 0.5, t + 2, 0)); }
            case OUTRA_MARGEM -> c.sheet("corte_luz", Mode.VOID, NIGHT, t + 1, 0.8f, 36, 2, 1, 0, Geo.arc(CHEST.subtract(d.scale(0.1)), d.scale(-1), s, 1.5, 0.4, 1.4, -1.4, t, 0.2)).sheet("corte_luz", Mode.GLOW, m.core(), t + 1, 0.8f, 36, 1, 1, 0, Geo.arc(CHEST.subtract(d.scale(0.1)), d.scale(-1), s, 1.54, 0.1, 1.4, -1.4, t, 0.2));
            default -> { // lâminas e lança: a luz corre para a arma recolhida
                c.sheet("corte_luz", Mode.GLOW, m.core(), t, 0.7f, 30, 1, 1, 0, Geo.helix(new Vec3(0, 0.5, 0), 1.4, 0.35, 0.9, 0.9, 0.14, t, 0)).sheet("onda", Mode.GLOW, m.edge(), t, 0.7f, 28, 1, 3, 0, Geo.gate(back, d, 1.0, 0.1, 0.12, t));
                c.jet(Stage.motes(m.edge(), m.dust(), 12).from(back).ball(0.9).swirl(3).over(t).life(4, 8));
            }
        }
        if (rank >= 3) c.sheet("dobra", Mode.WARP, WHITE, t, 0.7f, 36, 4, 3, 0, Geo.dome(CHEST, 2.0, 0.6, t, -1, 1.5)).light(m.edge(), 4, 5, (int) t);
        if (power) c.sheet("onda", Mode.GLOW, VIOLET, t, 0.8f, 44, 1, 8, 0, Geo.ring(0.12, 2.2, 0.6, 0.14, t, 0.2));
    }

    // ------------------------------------------------------------------ lâminas
    /** Espada: um corte que sobe e continua soando; os aros correm pela linha até onde ela alcança. */
    private static void resonance(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r, boolean power) {
        Vec3 rise = Geo.UP.add(s.scale(-0.55)).normalize(), q = CHEST.add(d.scale(0.3));
        c.sheet("lua_sombra", Mode.VOID, dark(m.dust()), 14, 0.45f, 40, 4, 1, 0, Geo.arc(q, d, rise, 2.1, 1.1, -1.2, 1.5, 3, 0.1));
        for (int h = -1; h <= 1; h += 2) c.sheet("lua_corpo", Mode.GLOW, h < 0 ? m.core() : m.edge(), 12, 0.4f, 40, 5, 1, 0, Geo.arc(q, d, rise, 2.05, 0.9, -1.2, 1.5, 3, 0.22 * h));
        for (int i = 0; i < 4; i++) c.sheet("onda", i % 2 == 0 ? Mode.GLOW : Mode.VEIL, i % 2 == 0 ? m.edge() : m.core(), 10, 0.35f, 32, 1, 5, 1 + 1.4f * i, Geo.gate(CHEST.add(d.scale(r * (i + 1) / 4)), d, 0.15, 1.05 - 0.12 * i, 0.12, 5));
        for (int h = -1; h <= 1; h++) c.sheet("corte_luz", Mode.GLOW, h == 0 ? LIGHT : m.core(), 16, 0.4f, 44, 1, 1, 0.5f, Geo.cord(CHEST.add(0, 0.18 * h, 0), CHEST.add(d.scale(r)).add(0, 0.18 * h, 0), 0.07, 2, 0.05, 0.10 + 0.05 * Math.abs(h))); // as cordas vibram
        c.jet(Stage.shards(m.edge(), m.core(), power ? 22 : 12).from(CHEST.add(d.scale(1.4))).cone(d.add(0, 0.8, 0).normalize(), 40, 0.4)).light(m.core(), 6, 5, 6);
    }

    /** Lança: um fio de vento que atravessa quatro aros; o pó recua para trás dos pés. */
    private static void thrust(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r) {
        Vec3 a = CHEST.add(d.scale(0.4));
        for (int i = 0; i < 3; i++) { double w = i * Math.PI / 3; c.sheet("corte_luz", i == 0 ? Mode.GLOW : Mode.VEIL, i == 0 ? LIGHT : m.core(), 10, 0.35f, 30, 2, 1, 0, Geo.blade(a, d, s.scale(Math.cos(w)).add(0, Math.sin(w), 0), r - 0.4, 0.55, 2)); }
        c.sheet("dobra", Mode.WARP, WHITE, 11, 0.4f, 30, 3, 2, 0, Geo.blade(a, d, Geo.UP, r - 0.3, 1.5, 2));
        for (int i = 0; i < 4; i++) c.sheet("onda", Mode.GLOW, i % 2 == 0 ? m.edge() : m.core(), 9, 0.35f, 30, 1, 4, 0.6f * i, Geo.gate(CHEST.add(d.scale(0.9 + (r - 0.9) * i / 3)), d, 0.1, 0.95 - 0.2 * i, 0.12, 4));
        for (int h = -1; h <= 1; h += 2) c.sheet("coroa", Mode.BODY, Soil.dust(m.at(1)), 13, 0.4f, 24, 3, 2, 0, Geo.wall(s.scale(0.35 * h), d, r * 0.75, 0.5, 4, 0.35 * h, h + 2));
        c.jet(Stage.sparks(m.edge(), m.core(), 16).from(CHEST.add(d.scale(r * 0.8))).cone(d, 16, 0.1)).jet(Stage.smoke(Soil.dust(m.at(1)), m.dust(), 6).cone(d.scale(-1), 30, 0.3)).light(m.edge(), 4, 4, 4);
    }

    /** Dentes: duas presas de água se cruzam por onde o corpo passou, e o vau se abre atrás. */
    private static void dive(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r) {
        Vec3 mid = new Vec3(0, 0.8, 0).subtract(d.scale(0.8));
        for (int h = -1; h <= 1; h += 2) {
            Vec3 w = s.scale(h).add(0, 0.65, 0).normalize();
            c.sheet("lua_sombra", Mode.VOID, dark(m.dust()), 13, 0.4f, 34, 3, 1, h < 0 ? 0 : 1.2f, Geo.arc(mid, d, w, 1.75, 0.8, -1.7, 1.7, 3, 0.1));
            c.sheet("lua_corpo", Mode.GLOW, h < 0 ? m.core() : VIOLET, 12, 0.4f, 34, 4, 1, h < 0 ? 0 : 1.2f, Geo.arc(mid, d, w, 1.7, 0.6, -1.7, 1.7, 3, 0.25 * h));
            c.sheet("agua", Mode.VEIL, WATER, 16, 0.4f, 28, 3, 3, 0, Geo.wall(d.scale(-r).add(s.scale(0.3 * h)), d, r + 0.4, 0.75, 4, 0.5 * h, h + 3));
        }
        c.sheet("agua", Mode.GLOW, FOAM, 14, 0.4f, 24, 2, 3, 0, Geo.lane(d.scale(-r).add(Y), d, r + 0.6, 0.7, 4, 0));
        c.jet(Stage.motes(FOAM, WATER, 26).from(mid).ball(1).speed(1, 4).fall(0.8f)).jet(Stage.shards(m.edge(), VIOLET, 12).from(mid).cone(d, 60, 0.3)).light(VIOLET, 4, 4, 4);
    }

    // ------------------------------------------------------------------ Farol
    /** O facho sai do vidro inteiro e se parte nas cores dele: três lâminas de luz torcidas em volta de um miolo branco. */
    private static void beam(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r, boolean power) {
        Vec3 a = CHEST.add(0, 0.1, 0).add(d.scale(0.6));
        double len = Math.max(0.6, r - 0.6);
        c.sheet("lua_corpo", Mode.GLOW, WHITE, 12, 0.35f, 30, 3, 1, 0, Geo.blade(a, d, Geo.UP, len, 0.62, 2)).sheet("lua_corpo", Mode.GLOW, LIGHT, 12, 0.35f, 30, 3, 1, 0, Geo.blade(a, d, s, len, 0.62, 2))
                .sheet("dobra", Mode.WARP, WHITE, 14, 0.4f, 30, 4, 3, 0, Geo.blade(a, d, Geo.UP, len, 2.2, 3));
        int[] glass = {0x9FD8E8, 0xF2D69A, 0xC9A8F0};
        for (int i = 0; i < 3; i++) c.sheet("corte_luz", Mode.GLOW, glass[i], 16, 0.4f, 46, 2, 1, 0.8f, twist(a, d, s, len, 0.42, 1.3, 0.2, 3, i * Math.PI * 2 / 3));
        for (int i = 0; i < 4; i++) c.sheet("onda", Mode.GLOW, i % 2 == 0 ? m.core() : glass[i % 3], 11, 0.35f, 36, 1, 5, 0.7f * i, Geo.gate(a.add(d.scale(len * i / 3)), d, 0.15, 0.7 + 0.18 * i, 0.12, 5));
        c.sheet("onda", Mode.GLOW, LIGHT, 10, 0.3f, 14, 1, 1, 2, Geo.blade(a.add(d.scale(len)).subtract(s.scale(1.1)), s, Geo.UP, 2.2, 0.22, 2)).sheet("onda", Mode.GLOW, LIGHT, 10, 0.3f, 14, 1, 1, 2, Geo.blade(a.add(d.scale(len)).subtract(0, 1.1, 0), Geo.UP, s, 2.2, 0.22, 2)); // a estrela na ponta
        c.jet(Stage.shards(LIGHT, glass[0], power ? 30 : 18).from(a.add(d.scale(len))).cone(d, 60, 0.2)).jet(Stage.motes(glass[1], glass[2], 26).from(a.add(d.scale(len * 0.5))).ball(len * 0.45).speed(0.1f, 0.6f).life(16, 30)).light(m.core(), 9, 8, 8);
    }

    // ------------------------------------------------------------------ Horizonte
    /** O lugar se parte numa linha: em cima, noite; embaixo, a outra margem. A borda clara é a do golpe, e a linha fica até a onda voltar. */
    private static void shore(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r, boolean power) {
        Vec3 h = new Vec3(0, 1.0, 0);
        c.sheet("lua_sombra", Mode.VOID, NIGHT, 20, 0.55f, 52, 5, 1, 0, Geo.arc(h.add(0, 0.05, 0), d, s, r - 0.1, 1.7, -1.2, 1.2, 3, 0.55))
                .sheet("lua_corpo", Mode.GLOW, m.core(), 16, 0.45f, 52, 5, 1, 0, Geo.arc(h, d, s, r - 0.1, 1.2, -1.2, 1.2, 3, -0.45))
                .sheet("corte_luz", Mode.GLOW, LIGHT, 20, 0.6f, 56, 1, 1, 0, Geo.arc(h, d, s, r, 0.14, -1.2, 1.2, 3, 0))
                .sheet("dobra", Mode.WARP, WHITE, 18, 0.5f, 48, 4, 4, 0, Geo.arc(h, d, s, r, 2.2, -1.25, 1.25, 4, 0.3));
        for (int i = 0; i < 5; i++) { // lascas do lugar, paradas na linha, até a onda passar por elas
            double w = -0.9 + 0.45 * i;
            Vec3 at = h.add(d.scale(Math.cos(w) * r * 0.86)).add(s.scale(Math.sin(w) * r * 0.86));
            c.sheet("lasca", i % 2 == 0 ? Mode.VOID : Mode.GLOW, i % 2 == 0 ? NIGHT : m.edge(), 18, 0.6f, 12, 2, 1, 1 + 0.4f * i, Geo.blade(at.subtract(0, 0.6, 0), Geo.UP.add(s.scale(0.25 * (i - 2))).normalize(), s, 1.3 - 0.15 * Math.abs(i - 2), 0.3, 4));
        }
        c.sheet("rachadura", Mode.VOID, NIGHT, 20, 0.6f, 40, 1, 4, 1, Geo.ring(0.05, 0.4, r, 0.5, 5, 0));
        c.jet(Stage.shards(m.edge(), NIGHT, 24).from(h.add(d.scale(r * 0.7))).ball(1.3).speed(0.2f, 0.9f).fall(-0.04f).life(16, 30)).jet(Stage.motes(LIGHT, m.core(), power ? 34 : 18).from(h).ball(r * 0.7)).light(m.core(), 7, 7, 10);
    }

    // ------------------------------------------------------------------ Vigília
    /** A vela fica acesa pelo tempo exato da guarda: uma chama em pé, e o painel de luz à frente de quem espera. */
    private static void vigil(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, float t, Entity e) {
        if (e != null) c.follow(e, O).id(com.ohm.combat.Gestures.GUARD_MARK - e.getId()); // o mesmo número do desenho da guarda: quando ela acaba, a vela apaga
        Vec3 f = d.scale(0.85);
        c.sheet("chama", Mode.GLOW, m.core(), t, 0.85f, 26, 4, 1, 0, Geo.blade(f.add(0, 0.1, 0), Geo.UP, s, 2.4, 0.6, 3)).sheet("corte_luz", Mode.GLOW, LIGHT, t, 0.85f, 26, 1, 1, 0, Geo.blade(f.add(0, 0.1, 0), Geo.UP, s, 2.5, 0.14, 2));
        for (int h = -1; h <= 1; h += 2) c.sheet("onda", Mode.VEIL, m.dust(), t, 0.85f, 26, 4, 1, 0, Geo.arc(new Vec3(0, 0.95, 0), d, Geo.UP.add(s.scale(0.9 * h)).normalize(), 1.35, 0.5, -1.1, 1.1, 4, 0.2 * h));
        c.sheet("onda", Mode.GLOW, m.edge(), t, 0.85f, 40, 1, 8, 0, Geo.ring(0.08, 0.3, 1.2, 0.1, 5, 0)).jet(Stage.motes(LIGHT, m.core(), 16).from(f.add(CHEST)).ball(0.5).over(t).fall(-0.5f)).light(m.core(), 6, 7, (int) t);
    }

    /** A resposta: o golpe que chegou volta como cinco lâminas de luz em leque, a do meio primeiro. */
    private static void reply(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r) {
        c.sheet("lua_sombra", Mode.VOID, dark(m.dust()), 13, 0.4f, 44, 4, 1, 0, Geo.arc(CHEST, d, s, r, 1.3, 0.8, -0.8, 3, 0.1)).sheet("lua_corpo", Mode.GLOW, m.core(), 12, 0.4f, 44, 4, 1, 0, Geo.arc(CHEST, d, s, r, 1.0, 0.8, -0.8, 3, 0.25)).sheet("corte_luz", Mode.GLOW, LIGHT, 13, 0.45f, 44, 1, 1, 0, Geo.arc(CHEST, d, s, r, 0.12, 0.8, -0.8, 3, 0));
        for (int i = -2; i <= 2; i++) {
            Vec3 g = d.scale(Math.cos(0.36 * i)).add(s.scale(Math.sin(0.36 * i)));
            c.sheet("corte_luz", Mode.GLOW, i == 0 ? LIGHT : m.edge(), 13, 0.35f, 22, 2, 1, 1 + Math.abs(i), Geo.blade(g.scale(r * 0.62), Geo.UP, Geo.side(g), 2.6 - 0.35 * Math.abs(i), 0.42, 3));
        }
        c.sheet("dobra", Mode.WARP, WHITE, 11, 0.4f, 36, 4, 3, 0, Geo.arc(CHEST, d, s, r, 1.6, 0.9, -0.9, 3, 0.2)).jet(Stage.sparks(LIGHT, m.core(), 26).from(CHEST.add(d)).cone(d, 45, 0.4)).light(m.core(), 9, 7, 7);
    }

    // ------------------------------------------------------------------ colossais
    /** Marreta: por cima do choque, sinos de pressão sobem um dentro do outro e a terra racha em raios até onde ele chega. */
    private static void toll(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r, int rank) {
        int dust = Soil.dust(m.at(1));
        for (int i = 0; i < 3; i++) c.sheet("pressao", i == 0 ? Mode.GLOW : Mode.VEIL, i == 0 ? m.edge() : m.core(), 14, 0.35f, 44, 4, 3, 1.6f * i, Geo.tube(O, r * (0.75 - 0.15 * i), 0.2 + 0.15 * i, 2.4 + 0.9 * i, 5, 0.6));
        for (int i = 0; i < 7; i++) {
            double w = i * Math.PI * 2 / 7 + 0.2;
            Vec3 g = d.scale(Math.cos(w)).add(s.scale(Math.sin(w)));
            c.sheet("rachadura", i % 2 == 0 ? Mode.VOID : Mode.GLOW, i % 2 == 0 ? 0x1C1512 : m.edge(), i % 2 == 0 ? 30 : 14, 0.6f, 14, 2, 1, 0.3f * i, Geo.lane(Y, g, r * 1.05, 0.55, 4, 0.004 * i));
            if (rank >= 3) c.sheet("lasca", Mode.BODY, i % 2 == 0 ? dust : dark(dust) + 0x202020, 18, 0.55f, 12, 2, 1, 0.5f, Geo.blade(g.scale(r * 0.62), Geo.UP.add(g.scale(0.55)).normalize(), Geo.side(g), 1.2 + 0.25 * (i % 3), 0.55, 3)); // placas que se erguem
        }
        c.sheet("dobra", Mode.WARP, WHITE, 14, 0.4f, 48, 3, 5, 0, Geo.ring(0.3, 0.4, r * 1.5, 1.2, 8, 0.8)).jet(Stage.chunks(m.at(1), 20).cone(Geo.UP, 38, r * 0.4).speed(4, 9)).jet(Stage.sparks(m.edge(), 0xFFD9A0, 22).cone(Geo.UP, 55, 0.4)).light(m.edge(), 10, 7, 7);
    }

    /** Costela: a comporta sobe do chão. Duas paredes de água correm pela faixa que fere, e a crista desaba para fora. */
    private static void gate(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r) {
        double wide = com.ohm.combat.Numbers.BAND_SIDE[Math.floorMod(m.way(), 3)];
        for (int h = -1; h <= 1; h += 2) {
            Vec3 a = s.scale(wide * h);
            c.sheet("agua", Mode.BODY, WATER, 22, 0.5f, 36, 6, 4, 0, Geo.wall(a, d, r, 2.3, 6, 0.6 * h, h + 2)).sheet("agua", Mode.GLOW, FOAM, 18, 0.45f, 36, 4, 5, 1, Geo.wall(a.scale(0.94), d, r, 2.0, 6, 0.8 * h, h + 5))
                    .sheet("corte_luz", Mode.GLOW, FOAM, 20, 0.5f, 34, 1, 1, 0, Geo.lane(a.add(Y), d, r, 0.14, 5, 0.02));
            c.jet(Stage.motes(FOAM, WATER, 26).from(a.add(d.scale(r * 0.5)).add(0, 0.8, 0)).ball(r * 0.4).speed(1, 4).fall(0.9f));
        }
        c.sheet("agua", Mode.VEIL, WATER, 20, 0.5f, 36, 4, 5, 0, Geo.lane(Y, d, r, wide * 2, 6, 0)).sheet("corte_peso", Mode.BODY, m.core(), 12, 0.35f, 30, 3, 1, 0, Geo.arc(new Vec3(0, 0.9, 0), d, Geo.UP, 2.3, 1.0, -0.9, 1.4, 3, 0.1)).sheet("corte_luz", Mode.GLOW, m.edge(), 11, 0.35f, 30, 1, 1, 0, Geo.arc(new Vec3(0, 0.9, 0), d, Geo.UP, 2.34, 0.16, -0.9, 1.4, 3, 0.1));
        c.sheet("dobra", Mode.WARP, WHITE, 14, 0.4f, 34, 4, 3, 0, Geo.wall(O, d, r, 1.8, 6, 0, 1)).jet(Stage.chunks(m.at(1), 14).from(d.scale(1.4)).cone(Geo.UP, 45, 0.8)).light(FOAM, 6, 7, 7);
    }

    /** Foice: a lua cheia nasce por cima do aro e se apaga de um lado ao outro, em silêncio. */
    private static void moon(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r) {
        Vec3 up = new Vec3(0, 3.0, 0), lean = Geo.UP.add(d.scale(-0.35)).normalize();
        c.sheet("lua_corpo", Mode.GLOW, m.edge(), 26, 0.45f, 40, 6, 1, 2, Geo.arc(up, lean, s, 1.15, 1.0, -Math.PI * 0.8, Math.PI * 0.8, 6, 0.1)).sheet("lua_sombra", Mode.VOID, dark(m.dust()), 28, 0.5f, 40, 5, 1, 4, Geo.arc(up.add(s.scale(0.35)).add(d.scale(-0.05)), lean, s, 0.95, 0.9, -Math.PI * 0.8, Math.PI * 0.8, 6, 0))
                .sheet("onda", Mode.GLOW, m.core(), 24, 0.4f, 48, 1, 6, 3, Geo.gate(up, d, 0.4, 1.7, 0.1, 9));
        for (int i = 0; i < 4; i++) c.sheet("corte_cobre", i % 2 == 0 ? Mode.GLOW : Mode.VEIL, i % 2 == 0 ? m.core() : m.edge(), 16, 0.4f, 52, 2, 1, 1.1f * i, Geo.helix(new Vec3(0, 0.15 + 0.1 * i, 0), r, r * 0.35, 2.3, 1.1, 0.3, 8, i * Math.PI / 2)); // o que o aro recolhe sobe até ela
        c.jet(Stage.motes(m.edge(), m.core(), 34).ring(r * 0.8).swirl(2.5f).fall(-0.7f).life(16, 28)).jet(Stage.sparks(m.edge(), m.core(), 18).ring(r * 0.9).speed(2, 5)).light(m.edge(), 7, 8, 14);
    }

    /** Punhos: as duas metades do molde batem uma na outra; o metal espirra pela emenda e a marca fica no ar, esfriando. */
    private static void press(Stage c, Vfx.Mark m, Vec3 d, Vec3 s, double r, boolean power) {
        Vec3 g = CHEST.add(d.scale(Math.min(1.5, r * 0.75)));
        for (int h = -1; h <= 1; h += 2) c.sheet("corte_peso", Mode.BODY, h < 0 ? m.dust() : m.core(), 11, 0.4f, 26, 4, 1, 0, clap(g, s, d, 1.5 * h, 0.12 * h, 0.95)).sheet("chama", Mode.GLOW, h < 0 ? m.core() : EMBER, 14, 0.4f, 26, 3, 2, 0, clap(g, s, d, 1.7 * h, 0.06 * h, 1.05));
        c.sheet("corte_luz", Mode.GLOW, LIGHT, 11, 0.3f, 22, 2, 1, 2, Geo.blade(g.subtract(0, 1.3, 0), Geo.UP, d, 2.6, 0.4, 2)).sheet("onda", Mode.GLOW, EMBER, 12, 0.3f, 36, 2, 4, 2, Geo.gate(g, s, 0.2, 1.5, 0.22, 5)).sheet("onda", Mode.WARP, WHITE, 12, 0.35f, 36, 3, 4, 2, Geo.gate(g, s, 0.2, 2.0, 0.8, 6));
        c.sheet("onda", Mode.GLOW, m.edge(), 24, 0.35f, 30, 1, 4, 3, Geo.gate(g, d, 0.3, 0.75, 0.14, 4));
        c.jet(Stage.sparks(LIGHT, EMBER, power ? 44 : 26).from(g).ball(0.2).delay(2).speed(5, 12).fall(1.2f)).jet(Stage.smoke(m.dust(), dark(m.dust()), 8).from(g).ball(0.4).delay(2)).light(EMBER, 9, 6, 8);
    }

    // ------------------------------------------------------------------ formas daqui
    /** Fita torcida em volta de uma linha reta: abre no meio e se fecha na ponta. */
    private static Geo.Form twist(Vec3 a, Vec3 d, Vec3 s, double len, double r, double turns, double width, float ticks, double phase) {
        Vec3 n = s.cross(d).normalize();
        return (u, v, age, o) -> {
            double g = Geo.ease(age / ticks), w = phase + u * turns * Math.PI * 2 + age * 0.25, q = r * Math.sin(Math.PI * (0.1 + 0.85 * u)) + (v - 0.5) * width, z = len * u * g;
            o[0] = a.x + d.x * z + (s.x * Math.cos(w) + n.x * Math.sin(w)) * q;
            o[1] = a.y + d.y * z + (s.y * Math.cos(w) + n.y * Math.sin(w)) * q;
            o[2] = a.z + d.z * z + (s.z * Math.cos(w) + n.z * Math.sin(w)) * q;
        };
    }

    /** Metade de um molde: casca meio redonda em pé que vem do lado {@code far} até {@code near} em dois ticks e fica. */
    private static Geo.Form clap(Vec3 c, Vec3 s, Vec3 d, double far, double near, double r) {
        return (u, v, age, o) -> {
            double g = Math.min(1, age / 2.0), side = far + (near - far) * g * g, t = u * Math.PI * 2, q = r * v, belly = 0.35 * Math.signum(far) * (1 - v * v);
            o[0] = c.x + s.x * (side + belly) + d.x * Math.cos(t) * q;
            o[1] = c.y + Math.sin(t) * q;
            o[2] = c.z + s.z * (side + belly) + d.z * Math.cos(t) * q;
        };
    }
}
