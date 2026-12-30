package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import com.ohm.combat.WeaponFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.function.BooleanSupplier;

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
            case WeaponFx.HIT -> Ink.mine(m) ? Ink.hit(m) : hit(m); // 0.10.15: no estilo novo, uma pincelada na direção do corte
            case WeaponFx.SLAM -> slam(m);
            case WeaponFx.ECHO -> echo(m);
            case WeaponFx.RING -> ring(m);
            case WeaponFx.REPLY -> { reply(m); yield false; }
            case WeaponFx.ART -> { ArtScenes.mark(m); yield false; }
            case WeaponFx.LAND -> land(m);
            case WeaponFx.SHUNPO -> ShunpoScene.play(m);
            case WeaponFx.CLASH -> ClashScenes.mark(m);
            case WeaponFx.JAVELIN -> { JavelinScenes.mark(m); yield false; }
            case WeaponFx.ENCORE -> { EncoreScenes.mark(m); yield false; }
            case WeaponFx.CHANT -> { SpellScenes.mark(m); yield false; }
            case WeaponFx.SLIP -> { Stage c = Stage.at(m.at(1)).id(m.id()); Grand.slip(c, Geo.flat(m.at(4))); c.play(); yield false; }
            case WeaponFx.BREACH -> { BreachScenes.mark(m); yield false; }
            case WeaponFx.BOSS -> { BossScenes.mark(m); yield false; }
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
            case "COBRE" -> { // ruptura: uma fenda acesa atravessa o corpo e duas meias-luas se cruzam do outro lado dele
                Vec3 back = d.scale(0.45 * big), slit = s.add(u.scale((m.id() & 1) == 0 ? 0.8 : -0.8)).normalize();
                c.sheet("corte_luz", Mode.GLOW, 0xFFE9D2, 7, 0.35f, 20, 2, 1, 0, slit(slit, d, 1.5 * big * hard, 0.34 * big));
                c.sheet("lua_sombra", Mode.VOID, dark(m.dust()), 11, 0.45f, 20, 2, 1, 0, slit(slit, d, 1.8 * big * hard, 0.75 * big));
                for (int h = -1; h <= 1; h += 2) {
                    Vec3 r = s.scale(h).add(u.scale(0.55)).normalize();
                    c.sheet("lua_corpo", Mode.GLOW, h < 0 ? m.core() : m.edge(), 10, 0.4f, 24, 4, 1, h < 0 ? 0 : 1.5f, Geo.arc(back, d, r, 1.45 * big * hard, 0.7 * big, -1.5, 1.5, 3, 0.25));
                }
                c.jet(Stage.shards(m.edge(), m.core(), 7).cone(d, 26, 0.1)).jet(Stage.sparks(m.edge(), m.core(), (float) (10 * hard)).cone(d, 34, 0.1)).light(m.core(), 5, 4, 4);
            }
            case "PEDRA" -> { // o ar não tem para onde ir: sai em sino pelas costas do alvo, com o pó por dentro
                c.sheet("onda", Mode.WARP, 0xFFFFFF, 9, 0.45f, 28, 2, 3, 0, Geo.gate(Vec3.ZERO, d, 0.2, 1.9 * big * hard, 0.9 * big, 5));
                c.sheet("pressao", Mode.VEIL, m.edge(), 8, 0.4f, 28, 4, 3, 0, bell(d, 0.25, 1.35 * big * hard, 1.5 * big, 4));
                c.sheet("pressao", Mode.BODY, m.dust(), 12, 0.45f, 28, 4, 2, 1, bell(d, 0.15, 0.95 * big * hard, 1.1 * big, 6));
                c.sheet("coroa", Mode.GLOW, m.edge(), 6, 0.3f, 28, 2, 3, 0, Geo.gate(Vec3.ZERO, d, 0.2, 1.0 * big * hard, 0.5 * big, 3));
                c.jet(Stage.smoke(m.dust(), m.core(), (float) (6 * big)).cone(d, 50, 0.2).speed(1.5f, 4)).jet(Stage.shards(m.core(), m.dust(), 7).cone(d, 45, 0.2)).light(m.edge(), 5, 4, 3);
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
        if (m.v().length > 10) Ink.body(c, m, d, s.add(0, (m.id() & 1) == 0 ? 0.5 : -0.5, 0).normalize(), m.v()[6] >= 1);
        return c.play() && m.great() && !m.style().equals("LAJE");
    }

    /** Fenda que abre e fecha no lugar do contato, comprida em {@code along}. */
    static Geo.Form slit(Vec3 along, Vec3 d, double len, double width) {
        Vec3 up = along.cross(d).normalize();
        return (u, v, age, o) -> {
            double g = Geo.ease(age / 2.5), x = (u - 0.5) * 2 * len * g, y = (v - 0.5) * width * Math.sin(Math.PI * u) * (1 - 0.7 * Geo.smooth((age - 2) / 6)), z = 0.3 * (1 - (2 * u - 1) * (2 * u - 1));
            o[0] = along.x * x + up.x * y + d.x * z;
            o[1] = along.y * x + up.y * y + d.y * z;
            o[2] = along.z * x + up.z * y + d.z * z;
        };
    }

    /** Sino de ar que sai pelas costas do alvo: boca larga em {@code v} = 1. */
    static Geo.Form bell(Vec3 d, double r0, double r1, double len, float ticks) {
        Vec3 s = Geo.side(d), n = s.cross(d).normalize();
        return (u, v, age, o) -> {
            double g = Geo.ease(age / ticks), r = (r0 + (r1 - r0) * v * v) * (0.4 + 0.6 * g), t = u * Math.PI * 2, z = len * v * g;
            o[0] = s.x * Math.cos(t) * r + n.x * Math.sin(t) * r + d.x * z;
            o[1] = s.y * Math.cos(t) * r + n.y * Math.sin(t) * r + d.y * z;
            o[2] = s.z * Math.cos(t) * r + n.z * Math.sin(t) * r + d.z * z;
        };
    }

    // ------------------------------------------------------------------ preparo
    /**
     * O corpo recolhe antes de soltar; dura o preparo e some se o golpe for cancelado. Marreta: o chão se solta em volta dos pés e o ar se
     * fecha sobre a cabeça da arma. Foice: três fios de cobre são recolhidos pela lâmina.
     */
    static void windup(Vfx.Cut c, float left, BooleanSupplier held) {
        var level = Minecraft.getInstance().level;
        Entity who = level == null ? null : level.getEntity(c.who());
        float wait = c.style().equals("COBRE") ? Math.max(6, left) : left; // o giro da foice já nasce ferindo: o cobre é recolhido durante a primeira volta
        boolean g = c.step().equals("g"), fall = c.step().equals("2");
        if (who == null || !c.great() || wait < 4 || !g && !(fall && c.style().equals("PEDRA"))) return;
        Vec3 at = who.position();
        Stage s = Stage.at(at).follow(who, Vec3.ZERO).while_(held);
        if (c.style().equals("PEDRA")) {
            int dust = Soil.dust(at);
            double wide = g ? 1.9 : 1.2;
            s.sheet("coroa", Mode.BODY, dust, wait, 0.8f, 36, 3, 4, 0, (u, v, age, o) -> { double k = Geo.smooth(age / wait), t = u * Math.PI * 2, r = wide * (1.15 - 0.35 * k) - 0.15 * v; o[0] = Math.cos(t) * r; o[1] = 0.04 + v * (0.15 + (g ? 0.75 : 0.35) * k); o[2] = Math.sin(t) * r; });
            s.sheet("pressao", Mode.WARP, 0xFFFFFF, wait, 0.8f, 36, 4, 3, 0, Geo.dome(new Vec3(0, 1, 0), wide * 1.7, 0.7, wait, -0.6, 1.4));
            if (g) s.sheet("pressao", Mode.VEIL, c.edge(), wait, 0.85f, 36, 3, 3, wait * 0.25f, Geo.dome(new Vec3(0, 1.2, 0), wide * 1.5, 0.5, wait * 0.75f, -0.4, 1.3));
            s.jet(Stage.chunks(at, g ? 18 : 8).ring(wide * 0.75).speed(0.1f, 0.5f).fall(-0.10f).over(wait * 0.6f).life(wait * 0.6f, wait * 0.95f));
        } else if (c.style().equals("COBRE")) {
            for (int i = 0; i < 3; i++) s.sheet("lua_corpo", i == 1 ? Mode.GLOW : Mode.VEIL, i == 1 ? c.edge() : c.core(), wait + 2, 0.8f, 40, 2, 1, i * 0.6f, Geo.helix(new Vec3(0, 0.25 + 0.3 * i, 0), 2.7, 0.5, 0.9, 0.8, 0.22, wait, i * Math.PI * 2 / 3));
        } else return;
        s.play();
    }

    /** O arco isolado da Arena: as mesmas camadas do primeiro golpe da foice, paradas diante de quem olha. Não fere nem soa. */
    static void sample(LocalPlayer p) {
        Vec3 d = Geo.flat(p.getLookAngle()), s = Geo.side(d), f = s.add(Geo.UP).normalize(), r = Geo.UP.subtract(s).normalize();
        Stage c = Stage.at(p.position().add(d.scale(3.4)).add(0, 1.2, 0)).rule();
        int core = 0xC98560, edge = 0xF4C8A0, dust = 0x6E3E2C;
        c.sheet("lua_sombra", Mode.VOID, dark(dust), 70, 0.8f, 48, 4, 1, 0, Geo.arc(d.scale(0.1), f, r, 1.95, 1.3, -1.7, 1.7, 7, 0));
        for (int h = -1; h <= 1; h += 2) c.sheet("lua_corpo", Mode.GLOW, h < 0 ? core : edge, 70, 0.8f, 48, 5, 1, 0, Geo.arc(Vec3.ZERO, f, r, 1.8, 1.0, -1.7, 1.7, 7, 0.45 * h));
        c.sheet("corte_luz", Mode.GLOW, 0xFFE9D2, 70, 0.8f, 48, 2, 1, 0, Geo.arc(d.scale(-0.05), f, r, 1.82, 0.22, -1.7, 1.7, 7, 0));
        c.sheet("dobra", Mode.WARP, 0xFFFFFF, 70, 0.8f, 40, 3, 2, 0, Geo.arc(d.scale(0.2), f, r, 2.1, 1.2, -1.7, 1.7, 7, 0));
        c.jet(Stage.motes(edge, core, 16).ball(1.4)).light(core, 6, 6, 40);
        c.play();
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
        c.sheet("pressao", Mode.WARP, 0xFFFFFF, 10, 0.5f, 44, 4, 4, 0, Geo.dome(Vec3.ZERO, 0.4, r * 1.25, 6, 0.02, 1.2)); // o ar comprimido sai em cúpula
        c.sheet("pressao", Mode.VEIL, m.edge(), 8, 0.35f, 44, 4, 3, 0, Geo.dome(Vec3.ZERO, 0.3, r * 1.0, 5, 0.02, 0.9));
        // a coroa: baixa e rasgada, com a face quente por dentro e a terra por fora. Acaba onde o golpe acaba
        c.sheet("coroa", Mode.GLOW, m.edge(), 8, 0.35f, 44, 3, 4, 0, Geo.ring(0.05, 0.3, r * 0.85, 0.6 * big, 4, 0.8 * big));
        c.sheet("coroa", Mode.BODY, dust, 16, 0.5f, 48, 4, 5, 0, Geo.ring(0.04, 0.3, r, 0.8 * big, 5, 1.15 * big));
        c.sheet("coroa", Mode.BODY, dark(dust) + 0x202020, 19, 0.45f, 44, 3, 3, 1.5f, Geo.ring(0.04, 0.4, r * 0.72, 0.7 * big, 6, 0.75 * big));
        c.jet(Stage.chunks(at, (float) (18 * big)).ring(r * 0.65).speed(3, 6.5f)).jet(Stage.chunks(at, (float) (10 * big)).cone(Geo.UP, 26, r * 0.4).speed(4, 8.5f));
        c.jet(Stage.smoke(dust, dark(dust) + 0x303030, (float) (14 * big)).ring(r * 0.55).speed(1, 3).size(0.35f, 0.8f));
        if (Soil.hard(at)) c.jet(Stage.sparks(m.edge(), 0xFFD9A0, 12).cone(Geo.UP, 62, 0.3));
        if (m.way() == 2) c.sheet("onda", Mode.GLOW, m.core(), 12, 0.3f, 40, 2, 4, 3, Geo.ring(0.12, 0.2, r * 0.8, 0.3, 6, 0));
        c.light(m.edge(), 9, (float) r + 3, 5);
        return c.play();
    }

    /**
     * Fim da queda (0.10.15). A Marreta racha o chão e levanta uma coroa baixa de terra; a Foice abre um sulco em meia-lua à frente dos pés.
     * Tudo é desenho e some em poucos segundos: nenhum bloco muda. chão, frente, força.
     */
    private static boolean land(Vfx.Mark m) {
        Vec3 at = m.at(0), d = Geo.flat(m.at(3)), s = Geo.side(d), y = new Vec3(0, 0.05, 0);
        boolean joint = m.v()[6] > 1; // 0.10.16: caiu com o alvo
        double k = joint ? m.v()[6] - 1 : m.v()[6], r = (1.5 + 1.3 * k) * (joint ? 1.3 : 1);
        int dust = Soil.dust(at);
        Stage c = Stage.at(at).id(m.id());
        if (m.style().equals("COBRE")) {
            c.sheet("cerda", Mode.VOID, Ink.ink(dust), 34, 0.55f, 44, 3, 1, 0, Geo.arc(y, d, s, r, 0.5, -1.7, 1.7, 3, 0)); // o sulco fica
            c.sheet("fio_quente", Mode.GLOW, m.edge(), 8, 0.35f, 44, 1, 1, 0, Geo.arc(y.add(0, 0.03, 0), d, s, r, 0.16, -1.7, 1.7, 3, 0));
            c.sheet("coroa", Mode.BODY, dust, 12, 0.4f, 44, 3, 3, 1, Geo.arc(new Vec3(0, 0.22, 0), d, s, r * 1.08, 0.5, -1.6, 1.6, 4, 0.25));
            c.jet(Stage.chunks(at, (float) (5 + 5 * k)).cone(d.add(0, 0.7, 0).normalize(), 48, r * 0.5).speed(2, 4.5f));
        } else {
            c.sheet("rachadura", Mode.VOID, 0x1C1512, 60, 0.7f, 2, 2, 1, 0, Geo.ground(y, d, r * 1.1, 2));
            c.sheet("fio_quente", Mode.GLOW, m.edge(), 5, 0.3f, 40, 1, 2, 0, Geo.ring(0.08, 0.2, r * 0.8, 0.2, 3, 0));
            c.sheet("coroa", Mode.BODY, dust, 15, 0.45f, 44, 4, 5, 0, Geo.ring(0.04, 0.3, r, 0.55 + 0.35 * k, 4, 0.45 + 0.4 * k)); // baixa: não tapa quem luta
            c.sheet("onda", Mode.WARP, 0xFFFFFF, 9, 0.45f, 40, 3, 4, 0, Geo.dome(Vec3.ZERO, 0.4, r * 1.5, 6, 0.02, 0.7));
            c.jet(Stage.chunks(at, (float) (8 + 10 * k)).ring(r * 0.55).speed(2.5f, 5.5f)).jet(Stage.smoke(dust, dark(dust) + 0x303030, (float) (6 + 6 * k)).ring(r * 0.6).speed(1.5f, 3.5f));
            if (Soil.hard(at)) c.jet(Stage.sparks(m.edge(), 0xFFD9A0, 8).cone(Geo.UP, 65, 0.3));
        }
        if (joint) crush(c, m, at, d, s, r, dust);
        c.light(m.edge(), (float) (3 + 3 * k), (float) r + 2, 4);
        return c.play();
    }

    /** A queda com o alvo: o chão se parte a partir dele, as lajes se erguem na borda e a pressão corre rente ao piso. O meio fica livre. */
    private static void crush(Stage c, Vfx.Mark m, Vec3 at, Vec3 d, Vec3 s, double r, int dust) {
        boolean moon = m.style().equals("COBRE");
        c.sheet("onda", Mode.WARP, 0xFFFFFF, 11, 0.45f, 44, 2, 5, 1, Geo.ring(0.12, 0.5, r * 2.1, 0.9, 7, 0.35));
        c.sheet("coroa", Mode.BODY, dust, 20, 0.4f, 48, 3, 7, 1, Geo.ring(0.04, r * 0.7, r * 1.7, 0.55, 6, 0.55));
        if (moon) for (int h = -1; h <= 1; h += 2) // a lâmina saiu pelos dois lados do alvo
            c.sheet("cerda", Mode.VOID, 0x241C18, 44, 0.6f, 30, 2, 1, 1, Geo.lane(new Vec3(0, 0.06, 0), s.scale(h).add(d.scale(0.5)).normalize(), r * 1.5, 0.42, 3, 0));
        else for (int i = 0; i < 7; i++) { // lajes: placas curtas que o baque levanta em volta
            double t = i * Math.PI * 2 / 7 + Geo.rnd(m.id(), i) * 0.6, q = r * (0.85 + 0.35 * Geo.rnd(m.id(), i + 9));
            Vec3 o = new Vec3(Math.cos(t), 0, Math.sin(t));
            c.sheet("rachadura", Mode.VOID, 0x1C1512, 50, 0.65f, 14, 2, 1, 0.5f, Geo.lane(new Vec3(0, 0.055, 0), o, q * 1.25, 0.5, 2.5f, 0));
            c.jet(Stage.chunks(at, 2).from(o.scale(q * 0.8)).cone(o.scale(0.5).add(0, 1, 0).normalize(), 18, 0.12).size(0.16f, 0.34f).speed(3, 5.5f));
        }
        c.sheet("fio_quente", Mode.GLOW, m.edge(), 5, 0.3f, 24, 1, 1, 0, Geo.blade(new Vec3(0, 0.1, 0), Geo.UP, s, moon ? 2.6 : 3.4, 0.16, 1.5f)); // um único risco em pé: a hora exata do impacto
        c.jet(Stage.chunks(at, moon ? 10 : 16).ring(r * 0.7).speed(3, 6.5f));
    }

    /** O segundo baque sai do mesmo ponto: hastes de pressão, sem repetir a coroa. */
    private static boolean echo(Vfx.Mark m) {
        Vec3 at = m.at(0);
        double r = m.v()[3];
        int dust = Soil.dust(at);
        Stage c = Stage.at(at).id(m.id()).rule();
        c.sheet("onda", Mode.GLOW, m.edge(), 11, 0.3f, 44, 2, 6, 0, Geo.ring(0.08, 0.3, r, 0.5, 6, 0.25));
        c.sheet("pressao", Mode.VEIL, m.edge(), 11, 0.4f, 40, 5, 3, 0, Geo.tube(Vec3.ZERO, 0.45, r * 0.55, 3.2, 4, 0.8)); // o que o chão devolve sobe
        c.sheet("coroa", Mode.GLOW, m.core(), 9, 0.35f, 40, 3, 5, 0, Geo.ring(0.05, 0.2, r * 0.45, 0.5, 4, 1.3));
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
        double r = m.v()[4], weak = m.v()[5], w = m.great() ? 1.35 : 0.85, tilt = Math.toRadians(m.great() ? 30 : 18);
        Stage c = Stage.at(e.position()).id(m.id()).rule();
        // dois arcos sobem pelos lados, um de cada vez, e se cruzam logo atrás do alvo; o terceiro é a volta deitada, que fecha a borda
        for (int i = 0; i < 2; i++) {
            int h = i == 0 ? 1 : -1;
            float when = i * 2.5f;
            Vec3 q = s.scale(h * Math.cos(tilt)).add(0, -Math.sin(tilt), 0); // o lado por onde ele vem é o alto
            c.sheet("lua_sombra", Mode.VOID, dark(m.dust()), 15, 0.45f, 48, 4, 1, when + 0.5f, crescent(mid, d, q, r * 1.03, w * 1.3, 0));
            for (int k = -1; k <= 1; k += 2) c.sheet("lua_corpo", Mode.GLOW, k * h > 0 ? m.core() : m.edge(), 13, 0.45f, 48, 5, 1, when, crescent(mid, d, q, r, w, 0.35 * k));
            c.sheet("corte_luz", Mode.GLOW, 0xFFE9D2, 12, 0.45f, 48, 2, 1, when, crescent(mid, d, q, r * 1.01, 0.2, 0));
        }
        c.sheet("lua_sombra", Mode.VOID, dark(m.dust()), 13, 0.5f, 56, 3, 1, 5, Geo.arc(mid, d.scale(-1), s, r * 0.99, w * 0.9, 0, Math.PI * 2, 4, 0));
        c.sheet("lua_corpo", Mode.GLOW, m.core(), 12, 0.45f, 56, 4, 1, 5, Geo.arc(mid, d.scale(-1), s, r, w * 0.7, 0, Math.PI * 2, 4, 0.15));
        c.sheet("corte_luz", Mode.GLOW, 0xFFF1DC, 14, 0.5f, 56, 1, 3, 0, Geo.arc(mid, d, s, r, 0.16, -Math.PI, Math.PI, 3.5f, 0)); // a borda exata, desde o primeiro instante
        c.sheet("dobra", Mode.WARP, 0xFFFFFF, 11, 0.5f, 48, 3, 4, 1, Geo.ring(0.95, 0.4, r, r * 0.55, 7, 0)); // o centro sai junto com ela
        c.sheet("coroa", Mode.BODY, Soil.dust(e.position()), 15, 0.4f, 52, 3, 5, 4, Geo.ring(0.05, 0.6, r, 0.8, 7, 0.55)); // o pó também vai para a borda: o centro fica limpo
        if (weak > 0) c.sheet("onda", Mode.VEIL, m.dust(), 12, 0.6f, 36, 1, 8, 0, Geo.ring(0.05, weak, weak, 0.09, 1, 0));
        if (m.way() == 2) c.sheet("corte_cobre", Mode.GLOW, m.core(), 12, 0.4f, 48, 3, 2, 2, Geo.arc(new Vec3(0, 0.25, 0), d, s, r * 0.75, 0.5, Math.PI, -Math.PI, 5, 0));
        c.jet(Stage.smoke(Soil.dust(e.position()), m.dust(), 12).ring(r * 0.6).speed(2, 4.5f).size(0.2f, 0.45f)).jet(Stage.sparks(m.edge(), m.core(), 18).ring(r * 0.85).speed(3, 7).from(mid)).jet(Stage.motes(m.edge(), m.core(), 14).ring(r * 0.9).from(mid).speed(0.5f, 1.5f));
        c.light(m.core(), 7, (float) r + 2, 6);
        return c.play();
    }

    /** Arco que vem de trás pelo lado alto e termina um pouco depois da frente; o miolo se gasta de dentro para fora. */
    private static Geo.Form crescent(Vec3 c, Vec3 front, Vec3 right, double r, double width, double fat) {
        Vec3 n = front.cross(right).normalize();
        return (u, v, age, o) -> {
            double t = -Math.PI * 0.92 + (Math.PI * 0.92 + 0.42) * Geo.ease(age / 5) * u, belly = Math.sin(Math.PI * Geo.clamp(0.06 + 0.9 * u));
            double q = r - width * (1 - v) * belly * (1 - 0.75 * Geo.smooth((age - 4) / 8)), z = fat * Math.sin(Math.PI * v) * belly, x = Math.cos(t) * q, y = Math.sin(t) * q;
            o[0] = c.x + front.x * x + right.x * y + n.x * z;
            o[1] = c.y + front.y * x + right.y * y + n.y * z;
            o[2] = c.z + front.z * x + right.z * y + n.z * z;
        };
    }
}
