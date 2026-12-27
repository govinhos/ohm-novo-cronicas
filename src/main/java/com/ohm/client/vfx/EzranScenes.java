package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import com.ohm.entity.BossScene;
import net.minecraft.world.phys.Vec3;

/**
 * 0.10.39 (orientação 058): os golpes de Ezran. Uma forma grande por golpe, com a silhueta e a cor da matéria dela; o fogo é laranja e ferrugem, longe do vermelho
 * que diz "não apara". Junção é sempre a soma visível das duas matérias, nunca uma cor nova. A área continua a ser só de {@code client/render/Telegraph}.
 *
 * <p>Valores, como em {@link BossScenes}: cena, lugar, direção (a altura dela pode levar o número do elemento) e tamanho.</p>
 */
final class EzranScenes {
    /** @param edge gume claro @param body corpo da forma @param deep sombra @param brush pincel do corpo @param matter o que se solta, em {@link PowerScenes#burst} */
    private record Matter(int edge, int body, int deep, String brush, int matter) {}
    private static final Matter FIRE = new Matter(0xFFE2A8, 0xE07A2C, 0x2A140A, "chama", 1), ICE = new Matter(0xF2FCFF, 0x8FC6E8, 0x16283A, "gelo", 9),
            EARTH = new Matter(0xF0DCA6, 0x94744A, 0x20180E, "lasca", 7), STORM = new Matter(0xF6EEFF, 0xA68CF0, 0x1C1436, "estalo", 8),
            STEAM = new Matter(0xFFFFFF, 0xDCE8EA, 0x6E7C80, "onda", 3);
    private static final Matter[] OF = {FIRE, ICE, EARTH, STORM, STEAM};
    /** As matérias de cada manto, na ordem de {@code Ezran}. */
    private static final Matter[][] ROBE = {{FIRE}, {ICE}, {EARTH}, {STORM}, {FIRE, ICE, STEAM}, {EARTH, FIRE}, {ICE, STORM}, {STORM, EARTH}, {FIRE, ICE, EARTH, STORM}};
    private static final int CRACK = 0x140E0C, WHITE = 0xFFFFFF;

    private EzranScenes() {}

    private static Matter of(double y) { return OF[(int) Math.clamp(Math.round(y), 0, OF.length - 1)]; }
    private static Vec3 turned(double a) { return new Vec3(Math.cos(a), 0, Math.sin(a)); }
    private static void loose(Stage c, Matter m, Vec3 at, float n, Vec3 d, double angle, double r) { PowerScenes.burst(c, m.matter, at, n, d, angle, r); }

    static void mark(Vfx.Mark m) {
        Vec3 at = m.at(1), d = m.at(4), f = Geo.flat(d), s = Geo.side(f);
        double k = Math.max(0.2, m.v()[7]);
        int dust = Soil.dust(at), id = m.id();
        Stage c = Stage.at(at).id(id);
        switch (m.n(0)) {
            case BossScene.ROBE -> { // a cor sobe da barra ao capuz: uma fita de cada matéria se enrola nele
                Matter[] r = ROBE[(int) Math.clamp(Math.round(k) - 1, 0, ROBE.length - 1)];
                for (int i = 0; i < r.length; i++) {
                    double turn = i * Math.PI * 2 / r.length;
                    c.sheet(r[i].brush, Mode.GLOW, r[i].body, 22, 0.5f, 60, 3, 3, i * 2, Geo.helix(Vec3.ZERO, 1.5, 0.7, 3.8, 1.6, 0.8, 14, turn));
                    c.sheet("corte_luz", Mode.GLOW, r[i].edge, 20, 0.4f, 60, 1, 2, i * 2, Geo.helix(Vec3.ZERO, 1.52, 0.72, 3.8, 1.6, 0.16, 14, turn));
                    loose(c, r[i], at, 9, Geo.UP, 60, 0.8);
                }
                c.sheet("coroa", Mode.GLOW, r[0].body, 14, 0.4f, 44, 2, 5, 0, Geo.ring(0.06, 0.5, 3.4, 0.5, 9, 0.3)).light(r[r.length - 1].body, 8, 9, 14);
            }
            case BossScene.TONGUE -> { // o braço puxa uma língua de fogo da esquerda para a direita
                Vec3 y = new Vec3(0, 1.1, 0);
                for (int i = 0; i < 3; i++) c.sheet("chama", Mode.GLOW, i == 0 ? 0xA8501E : i == 1 ? FIRE.body : FIRE.edge, 18 - 2 * i, 0.45f, 52, 4, 4, i, Geo.arc(y.add(0, 0.1 * i, 0), f, s, k * (0.96 - 0.12 * i), k * (0.42 - 0.12 * i), -1.1, 1.1, 11, 0.18));
                c.sheet("dobra", Mode.WARP, WHITE, 18, 0.5f, 40, 3, 3, 0, Geo.arc(y, f, s, k, k * 0.5, -1.1, 1.1, 11, 0.2)).sheet("cerda_larga", Mode.VOID, FIRE.deep, 44, 0.6f, 40, 2, 2, 2, Geo.arc(new Vec3(0, 0.06, 0), f, s, k * 0.95, k * 0.35, -1.1, 1.1, 11, 0));
                loose(c, FIRE, at, 26, f, 58, 1);
            }
            case BossScene.EMBER -> falling(c, (int) Math.round(d.y), k, id);
            case BossScene.EMBER_FIST -> {
                for (int i = 0; i < 2; i++) c.sheet("chama", Mode.GLOW, i == 0 ? FIRE.body : FIRE.edge, 12, 0.4f, 34, 3, 3, i, Geo.gate(f.scale(1.2 + 0.6 * i), f, 0.2, k * (0.8 - 0.25 * i), 0.8, 6));
                c.sheet("corte_luz", Mode.GLOW, FIRE.edge, 7, 0.35f, 24, 1, 1, 0, Geo.blade(Vec3.ZERO, f, Geo.UP, k * 1.5, 0.5, 2)).sheet("onda", Mode.WARP, WHITE, 10, 0.45f, 32, 2, 3, 0, Geo.gate(f.scale(1.4), f, 0.3, k * 1.1, 0.9, 6));
                loose(c, FIRE, at, 18, f, 34, 0.3);
            }
            case BossScene.SPIKES -> { // o gelo sobe em fila, uma lança depois da outra
                if (k < 1) { loose(c, ICE, at, 9, d.scale(-1), 60, 0.2); c.sheet("coroa", Mode.GLOW, ICE.edge, 7, 0.35f, 20, 1, 3, 0, Geo.gate(Vec3.ZERO, d, 0.1, 0.9, 0.2, 4)); break; }
                int n = (int) Math.clamp(Math.round(k / 1.5), 2, 11);
                for (int i = 0; i < n; i++) {
                    double g = Geo.rnd(id, i);
                    Vec3 foot = f.scale((i + 0.8) * k / n).add(s.scale((g - 0.5) * 1.3)), up = new Vec3((g - 0.5) * 0.5, 1, 0).add(f.scale(0.35)).normalize();
                    double tall = 1.9 + 1.7 * Geo.rnd(id, i + 20);
                    c.sheet("gelo", Mode.BODY, i % 2 == 0 ? ICE.body : ICE.edge, 40 - i, 0.7f, 10, 3, 1, i * 0.7f, Geo.blade(foot, up, s, tall, 0.9, 3)).sheet("gelo", Mode.BODY, ICE.body, 40 - i, 0.7f, 10, 3, 1, i * 0.7f, Geo.blade(foot, up, f, tall * 0.9, 0.8, 3));
                }
                c.sheet("rachadura", Mode.VOID, ICE.deep, 60, 0.7f, 40, 2, 2, 0, Geo.lane(Vec3.ZERO, f, k, 1.3, 7, 0.05)).sheet("fio_quente", Mode.GLOW, ICE.edge, 14, 0.4f, 40, 1, 2, 0, Geo.lane(Vec3.ZERO, f, k, 0.3, 7, 0.08));
                for (int i = 1; i <= 3; i++) c.jet(Stage.shards(ICE.edge, ICE.body, 9).from(f.scale(k * i / 3.4)).cone(Geo.UP, 40, 0.5).delay(i * 2));
                c.light(ICE.body, 6, 9, 10);
            }
            case BossScene.FROST -> { // um sopro que se abre rente ao chão e fica branco
                c.sheet("cerda_larga", Mode.VEIL, ICE.edge, 20, 0.5f, 40, 4, 4, 0, Geo.arc(new Vec3(0, 0.5, 0), f, s, k, k * 0.95, -0.8, 0.8, 4, 0.05)).sheet("gelo", Mode.GLOW, ICE.body, 14, 0.4f, 44, 4, 4, 1, Geo.arc(new Vec3(0, 0.9, 0), f, s, k * 0.96, k * 0.55, -0.8, 0.8, 5, 0.12));
                c.sheet("onda", Mode.WARP, WHITE, 12, 0.45f, 32, 3, 3, 0, Geo.arc(new Vec3(0, 1, 0), f, s, k, k * 0.5, -0.8, 0.8, 5, 0.2));
                for (int i = -1; i <= 1; i++) c.jet(Stage.smoke(0xF0F8FC, ICE.body, 7).cone(f.add(s.scale(i * 0.55)).normalize(), 18, 0.6).speed(4, 9));
                c.jet(Stage.shards(ICE.edge, ICE.body, 18).cone(f, 42, 0.8).speed(4, 10)).light(ICE.body, 6, 8, 8);
            }
            case BossScene.MONOLITH -> {
                heavy(c, m, dust, k, EARTH);
                for (int i = 0; i < 6; i++) { Vec3 out = turned(i * Math.PI / 3 + Geo.rnd(id, i)); c.sheet("lua_corpo", Mode.BODY, i % 2 == 0 ? dust : EARTH.body, 14, 0.45f, 26, 3, 2, i % 2, Geo.blade(out.scale(k * 0.5), out.add(0, 1.3, 0).normalize(), Geo.side(out), k * 0.6, 0.9, 2)); }
            }
            case BossScene.QUAKE -> { // a pedra anda em anel: duas cristas de placas e o risco que as antecede
                c.rule();
                c.sheet("coroa", Mode.BODY, dust, 26, 0.55f, 64, 4, 9, 0, Geo.ring(0.04, 1, k, 1.4, 14, 1.5)).sheet("coroa", Mode.BODY, EARTH.body, 26, 0.5f, 64, 3, 7, 1, Geo.ring(0.04, 0.6, k * 0.94, 1.1, 14, 0.9));
                c.sheet("fio_quente", Mode.GLOW, EARTH.edge, 18, 0.4f, 64, 1, 4, 0, Geo.ring(0.1, 1, k, 0.22, 14, 0.1));
                for (int i = 0; i < 7; i++) c.sheet("rachadura", Mode.VOID, CRACK, 70, 0.7f, 26, 2, 1, i % 3, Geo.lane(Vec3.ZERO, turned(i * Math.PI * 2 / 7 + Geo.rnd(id, i) * 0.7), k * (0.45 + 0.4 * Geo.rnd(id, i + 9)), 0.7, 12, 0.05));
                for (int i = 1; i <= 4; i++) c.jet(Stage.chunks(at, 16).ring(k * i / 4.4).speed(3, 6).delay(i * 3.2f));
            }
            case BossScene.STONE_FIST -> {
                Vec3 hit = f.scale(2.2);
                c.sheet("lua_corpo", Mode.BODY, EARTH.body, 12, 0.45f, 30, 4, 2, 0, Geo.arc(new Vec3(0, 1.9, 0), f, Geo.UP, 2.6, 1.2, 1.4, -0.7, 4, 0.1)).sheet("corte_peso", Mode.GLOW, EARTH.edge, 8, 0.35f, 30, 1, 1, 0, Geo.arc(new Vec3(0, 1.9, 0), f, Geo.UP, 2.7, 0.3, 1.4, -0.7, 4, 0.1));
                c.sheet("rachadura", Mode.VOID, CRACK, 60, 0.7f, 8, 2, 1, 3, Geo.ground(hit.add(0, 0.05, 0), new Vec3(0, 0, 1), k * 0.9, 3));
                c.jet(Stage.chunks(at, 22).from(hit).cone(Geo.UP, 50, 0.7).delay(3)).jet(Stage.smoke(dust, dust, 7).from(hit).ring(0.9).delay(3));
            }
            case BossScene.BOLT -> { // a coluna do raio: um traço quebrado, inteiro no primeiro instante
                bolt(c, id, Vec3.ZERO, 15, 0.42);
                c.sheet("estalo", Mode.GLOW, STORM.body, 9, 0.35f, 36, 2, 4, 0, Geo.ring(0.08, 0.2, k * 1.1, 0.5, 4, 0.2)).sheet("rachadura", Mode.VOID, STORM.deep, 50, 0.7f, 8, 2, 1, 0, Geo.ground(new Vec3(0, 0.05, 0), new Vec3(0, 0, 1), k, 2));
                loose(c, STORM, at, 12, Geo.UP, 66, 0.3);
                c.light(STORM.edge, 11, 11, 5);
            }
            case BossScene.WIND_STEP -> {
                for (int h = -1; h <= 1; h += 2) c.sheet("pressao", Mode.VEIL, STORM.body, 14, 0.4f, 40, 3, 3, 0, Geo.wall(s.scale(0.9 * h), f, k, 2.6, 8, 0.5 * h, id));
                c.sheet("onda", Mode.WARP, WHITE, 13, 0.45f, 36, 3, 4, 0, Geo.wall(Vec3.ZERO, f, k, 3, 8, 0, id + 3)).sheet("corte_luz", Mode.GLOW, STORM.edge, 11, 0.35f, 40, 1, 1, 0, Geo.lane(new Vec3(0, 1.4, 0), f, k, 0.24, 7, 0));
                c.jet(Stage.sparks(STORM.edge, STORM.body, 22).cone(f, 14, 0.8)).jet(Stage.smoke(dust, dust, 7).cone(f.scale(-1).add(0, 0.5, 0).normalize(), 40, 0.6));
            }
            case BossScene.PALM -> {
                Matter q = of(d.y);
                for (int i = 0; i < 3; i++) c.sheet(i == 0 ? "onda" : q.brush, i == 0 ? Mode.WARP : Mode.GLOW, i == 0 ? WHITE : i == 1 ? q.body : q.edge, 12 - i, 0.4f, 36, 2, 3, i, Geo.gate(f.scale(0.8 + 0.7 * i), f, 0.15, k * (1.05 - 0.28 * i), 0.7, 5));
                loose(c, q, at, 18, f, 30, 0.3);
                c.light(q.body, 7, 7, 6);
            }
            case BossScene.REPULSE -> { // tudo o que estava perto é empurrado: cúpula, coroa e as matérias do manto
                Matter[] r = ROBE[(int) Math.clamp(Math.round(d.y), 0, ROBE.length - 1)];
                c.sheet("onda", Mode.WARP, WHITE, 13, 0.5f, 44, 3, 4, 0, Geo.dome(new Vec3(0, 1, 0), 0.6, k * 1.15, 6, -0.3, 1.2));
                for (int i = 0; i < r.length; i++) { c.sheet(r[i].brush, Mode.GLOW, r[i].body, 13, 0.4f, 48, 3, 5, i, Geo.ring(0.1 + 0.5 * i, 0.6, k, 1, 6, 0.9)); loose(c, r[i], at, 12, null, 0, 1.2); }
                c.sheet("corte_luz", Mode.GLOW, r[0].edge, 9, 0.35f, 48, 1, 2, 0, Geo.ring(0.12, 0.6, k, 0.2, 6, 0)).light(r[0].body, 8, 8, 6);
            }
            case BossScene.STEAM_CLOAK -> { // o corpo se desfaz: brasa por dentro, geada por fora, vapor em volta
                c.sheet("onda", Mode.WARP, WHITE, 18, 0.55f, 28, 4, 3, 0, Geo.tube(Vec3.ZERO, 0.8, 1.8 * k, 3.8, 10, 0.7)).sheet("chama", Mode.GLOW, FIRE.body, 10, 0.4f, 28, 3, 3, 0, Geo.tube(Vec3.ZERO, 0.7, 0.2, 3.2, 8, 1.2)).sheet("gelo", Mode.VEIL, ICE.edge, 14, 0.45f, 30, 3, 3, 0, Geo.tube(Vec3.ZERO, 0.9, 1.5 * k, 3.4, 9, -0.9));
                c.jet(Stage.smoke(0xF2F6F6, 0xA8B6BA, 26).from(new Vec3(0, 1.2, 0)).ring(0.9).over(7).speed(1, 3).size(0.5f, 1.1f));
            }
            case BossScene.MAGMA -> { // a terra abre e o fogo sobe por ela
                c.sheet("rachadura", Mode.VOID, 0x1C0E0A, 90, 0.75f, 44, 2, 2, 0, Geo.lane(Vec3.ZERO, f, k, 2.4, 8, 0.05)).sheet("fio_quente", Mode.GLOW, 0xF09038, 70, 0.6f, 44, 1, 2, 1, Geo.lane(Vec3.ZERO, f, k, 0.9, 8, 0.09));
                for (int h = -1; h <= 1; h += 2) c.sheet("lua_corpo", Mode.BODY, h < 0 ? dust : EARTH.body, 22, 0.5f, 40, 4, 6, 0, Geo.wall(s.scale(0.8 * h), f, k, 1.3, 8, 0.9 * h, id + h));
                c.sheet("chama", Mode.GLOW, FIRE.body, 20, 0.45f, 40, 4, 5, 2, Geo.wall(Vec3.ZERO, f, k, 2.7, 8, 0, id + 5)).sheet("chama", Mode.GLOW, FIRE.edge, 14, 0.4f, 40, 3, 5, 3, Geo.wall(Vec3.ZERO, f, k, 1.5, 8, 0, id + 9));
                for (int i = 1; i <= 3; i++) c.jet(Stage.chunks(at, 7).from(f.scale(k * i / 3.5)).cone(Geo.UP, 42, 0.5).delay(i * 2)).jet(Stage.sparks(FIRE.edge, FIRE.body, 9).from(f.scale(k * i / 3.5)).cone(Geo.UP, 40, 0.5).delay(i * 2));
                c.light(FIRE.body, 8, 11, 14);
            }
            case BossScene.BLIZZARD -> { // uma lança de gelo com raio dentro
                bolt(c, id, Vec3.ZERO, 9, 0.22);
                for (int i = 0; i < 5; i++) { Vec3 out = turned(i * Math.PI * 2 / 5 + Geo.rnd(id, i)); c.sheet("gelo", Mode.BODY, i % 2 == 0 ? ICE.edge : ICE.body, 24, 0.6f, 10, 3, 1, 0, Geo.blade(out.scale(0.3), out.add(0, 1.4, 0).normalize(), Geo.side(out), k * 0.95, 0.6, 2)); }
                c.sheet("coroa", Mode.GLOW, ICE.body, 10, 0.4f, 36, 2, 4, 0, Geo.ring(0.06, 0.3, k * 1.1, 0.5, 5, 0.4));
                loose(c, ICE, at, 9, null, 0, k * 0.4);
            }
            case BossScene.BOULDER -> {
                boolean ember = d.y < -0.9;
                heavy(c, m, dust, k, ember ? FIRE : EARTH);
                if (ember) c.sheet("chama", Mode.GLOW, FIRE.body, 16, 0.45f, 36, 4, 5, 0, Geo.tube(Vec3.ZERO, 0.4, k, 2.4, 6, 0.4)).light(FIRE.body, 7, 8, 8);
                else { c.sheet("estalo", Mode.GLOW, STORM.body, 10, 0.4f, 36, 2, 4, 0, Geo.dome(Vec3.ZERO, 0.4, k, 5, 0, 1.2)); loose(c, STORM, at, 10, Geo.UP, 70, 0.6); }
            }
            case BossScene.SUMMON -> {
                Matter q = of(d.y);
                c.sheet(q.brush, Mode.GLOW, q.body, 24, 0.5f, 44, 3, 3, 0, Geo.helix(Vec3.ZERO, 2.2, 0.2, 2, 1.8, 0.6, 16, 0)).sheet("coroa", Mode.BODY, q.deep, 22, 0.5f, 40, 2, 5, 0, Geo.ring(0.05, 2, 0.3, 0.4, 14, 0));
                loose(c, q, at, 16, Geo.UP, 60, 0.9);
                c.light(q.body, 7, 7, 14);
            }
            case BossScene.SAFE -> { // o quadrante que fica inteiro: um véu calmo no chão, da cor da coluna dele
                Matter q = of(d.y);
                c.rule();
                c.sheet("cerda_larga", Mode.VEIL, q.body, 48, 0.8f, 44, 5, 3, 0, Geo.arc(new Vec3(0, 0.09, 0), f, s, k, k * 0.98, -0.78, 0.78, 8, 0));
                for (int h = -1; h <= 1; h += 2) c.sheet("fio_quente", Mode.GLOW, q.edge, 48, 0.8f, 40, 1, 1, 0, Geo.lane(Vec3.ZERO, f.add(s.scale(h)).normalize(), k, 0.3, 8, 0.12));
                c.jet(Stage.motes(q.edge, q.body, 30).from(f.scale(k * 0.55)).ring(k * 0.3).over(40).fall(-0.12f));
            }
            case BossScene.PILLAR -> {
                Matter q = of(d.y);
                c.rule();
                c.sheet(q.brush, Mode.GLOW, q.body, 46, 0.7f, 36, 4, 3, 0, Geo.tube(Vec3.ZERO, 2.3, 1.7, k + 5, 9, 0.8)).sheet("corte_luz", Mode.GLOW, q.edge, 46, 0.7f, 60, 1, 2, 0, Geo.helix(Vec3.ZERO, 2.5, 2, k + 5, 2, 0.3, 12, 0)).light(q.edge, 11, 14, 44);
            }
            case BossScene.UNION -> union(c, d, f, s, k, at, id);
            case BossScene.WINGS -> { // o vento que o levanta
                c.sheet("onda", Mode.WARP, WHITE, 18, 0.5f, 36, 3, 4, 0, Geo.tube(Vec3.ZERO, 2.2 * k, 0.9, 4.5, 12, 1.2)).sheet("coroa", Mode.BODY, dust, 16, 0.45f, 44, 3, 5, 0, Geo.ring(0.05, 0.5, 4 * k, 0.8, 8, 0.7));
                for (int i = 0; i < 4; i++) c.sheet("corte_luz", Mode.GLOW, OF[i].body, 22, 0.45f, 50, 1, 2, i, Geo.helix(Vec3.ZERO, 1.9 * k, 0.9, 4.4, 1.2, 0.26, 14, i * Math.PI / 2));
                c.jet(Stage.smoke(dust, dust, 12).ring(1.4).speed(2, 5));
            }
            default -> { return; }
        }
        c.play();
    }

    /** O que desce do alto enquanto a marca do chão conta: brasa, monólito, faísca que chama o raio, ou lança da nevasca. */
    private static void falling(Stage c, int what, double r, int id) {
        Matter q = OF[what == 0 ? 0 : what == 1 ? 2 : what == 2 ? 3 : 1];
        double lean = what == 0 ? 5 : what == 3 ? 3 : 0, from = 17, len = what == 1 ? 4.2 : what == 0 ? 3.4 : 2.6, wide = what == 1 ? 2.3 : what == 0 ? 1.4 : 0.6;
        Vec3 off = turned(Geo.rnd(id, 1) * Math.PI * 2).scale(lean);
        if (what == 2) { // o raio não cai: junta-se em cima e risca o ar até o chão
            c.sheet("estalo", Mode.GLOW, q.body, 26, 0.7f, 30, 2, 3, 0, (u, v, age, o) -> { double t = u * Math.PI * 2 + age * 0.3, w = 1.5 - 0.045 * age + (v - 0.5) * 0.4; o[0] = Math.cos(t) * w; o[1] = 9; o[2] = Math.sin(t) * w; });
            c.sheet("corte_luz", Mode.GLOW, q.edge, 26, 0.8f, 16, 1, 1, 0, (u, v, age, o) -> { o[0] = (v - 0.5) * 0.07; o[1] = 9 * (1 - u * Geo.smooth(age / 24.0)); o[2] = 0; });
            return;
        }
        for (int i = 0; i < 2; i++) {
            int turn = i;
            Geo.Form body = (u, v, age, o) -> {
                double t = Geo.clamp(age / 25.0), g = 1 - t * t, y = from * g + len * u, w = (v - 0.5) * wide * Math.sin(Math.PI * Geo.clamp(0.1 + 0.8 * (1 - u) + 0.05)), back = g + len * u / from;
                o[0] = off.x * back + (turn == 0 ? w : 0);
                o[1] = y;
                o[2] = off.z * back + (turn == 0 ? 0 : w);
            };
            c.sheet(what == 1 ? "lua_corpo" : q.brush, what == 1 ? Mode.BODY : Mode.GLOW, i == 0 ? q.body : q.edge, 25, 0.9f, 14, 4, what == 0 ? 3 : 1, 0, body);
        }
    }

    private static void bolt(Stage c, int id, Vec3 at, double tall, double wide) {
        for (int i = 0; i < 2; i++) {
            int seed = id + i * 31;
            double w = i == 0 ? wide * 2.4 : wide;
            c.sheet(i == 0 ? "estalo" : "corte_luz", Mode.GLOW, i == 0 ? STORM.body : STORM.edge, i == 0 ? 9 : 6, 0.4f, 22, 1, i == 0 ? 3 : 1, 0, (u, v, age, o) -> {
                double z = u * 7;
                int n = (int) z;
                double q = z - n, x0 = n == 0 ? 0 : Geo.rnd(id, n) - 0.5, x1 = Geo.rnd(id, n + 1) - 0.5, y0 = n == 0 ? 0 : Geo.rnd(id, n + 40) - 0.5, y1 = Geo.rnd(id, n + 41) - 0.5;
                o[0] = at.x + (x0 + (x1 - x0) * q) * 1.6 + (v - 0.5) * w;
                o[1] = at.y + u * tall;
                o[2] = at.z + (y0 + (y1 - y0) * q) * 1.6 + (v - 0.5) * w * 0.5 + 0.02 * Math.sin(seed + age);
            });
        }
    }

    /** Peso que bate no chão: estrela rachada, coroa de terra e um gume da matéria. */
    private static void heavy(Stage c, Vfx.Mark m, int dust, double r, Matter q) {
        for (int i = 0; i < 5; i++) c.sheet("rachadura", Mode.VOID, CRACK, 60, 0.7f, 8, 2, 1, i % 2, Geo.lane(Vec3.ZERO, turned(i * Math.PI * 2 / 5 + Geo.rnd(m.id(), i) * 0.9), r * (0.9 + 0.7 * Geo.rnd(m.id(), i + 9)), 0.3 + 0.12 * r, 4, 0.05));
        c.sheet("coroa", Mode.BODY, dust, 16, 0.45f, 40, 4, 5, 0, Geo.ring(0.04, 0.4, r * 1.1, 0.8, 5, 1)).sheet("coroa", Mode.GLOW, q.body, 9, 0.35f, 40, 2, 5, 0, Geo.ring(0.08, 0.3, r, 0.3, 4, 0.3)).sheet("onda", Mode.WARP, WHITE, 11, 0.45f, 36, 3, 4, 0, Geo.dome(Vec3.ZERO, 0.5, r * 1.4, 7, 0.02, 0.9));
        c.jet(Stage.chunks(m.at(1), (float) (6 + 4 * r)).ring(r * 0.5).speed(3, 7)).jet(Stage.smoke(dust, dust, (float) (4 + 2 * r)).ring(r * 0.6).speed(1.2f, 3.4f));
    }

    /** Com direção, a matéria toma um quadrante inteiro. Sem direção, as quatro se abrem em cruz em volta dele. */
    private static void union(Stage c, Vec3 d, Vec3 f, Vec3 s, double k, Vec3 at, int id) {
        c.rule();
        if (d.horizontalDistanceSqr() < 0.01) {
            for (int i = 0; i < 4; i++) {
                Vec3 out = turned(Math.toRadians(135 + 90 * i));
                c.sheet(OF[i].brush, Mode.GLOW, OF[i].body, 24, 0.5f, 44, 4, 4, i, Geo.wall(new Vec3(0, 0.1, 0), out, 9 * k, 3.4 * k, 9, 0.4, id + i)).sheet("corte_luz", Mode.GLOW, OF[i].edge, 28, 0.5f, 60, 1, 2, i, Geo.helix(Vec3.ZERO, 3 * k, 0.6, 5, 1.5, 0.3, 16, i * Math.PI / 2));
                loose(c, OF[i], at, 10, out, 30, 0.6);
            }
            c.sheet("onda", Mode.WARP, WHITE, 18, 0.5f, 48, 3, 4, 0, Geo.dome(new Vec3(0, 1.4, 0), 0.6, 9 * k, 12, -0.3, 1.2)).light(STORM.edge, 10, 14, 16);
            return;
        }
        Matter q = of(d.y);
        for (int i = 0; i < 3; i++) c.sheet(q.brush, i == 2 ? Mode.GLOW : Mode.BODY, i == 0 ? q.deep : i == 1 ? q.body : q.edge, 22 - 3 * i, 0.45f, 56, 4, 6, i, Geo.arc(new Vec3(0, 0.5 + 0.7 * i, 0), f, s, k * (1 - 0.08 * i), k * (0.95 - 0.25 * i), -0.78, 0.78, 6, 0.1 + 0.1 * i));
        for (int i = 0; i < 5; i++) {
            Vec3 foot = f.yRot((float) ((Geo.rnd(id, i) - 0.5) * 1.3)).scale(k * (0.25 + 0.15 * i));
            c.sheet(q.brush, Mode.GLOW, i % 2 == 0 ? q.body : q.edge, 20, 0.5f, 16, 4, 2, i, Geo.blade(foot, Geo.UP, i % 2 == 0 ? s : f, 4.5 + 2 * Geo.rnd(id, i + 5), 2.2, 4));
        }
        loose(c, q, at.add(f.scale(k * 0.5)), 26, f, 40, 3);
        c.jet(Stage.chunks(at.add(f.scale(k * 0.5)), 26).from(f.scale(k * 0.5)).ring(k * 0.35).speed(4, 9)).light(q.body, 11, 16, 9);
    }
}
