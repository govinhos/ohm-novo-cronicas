package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import com.ohm.entity.BossScene;
import net.minecraft.world.phys.Vec3;

/**
 * 0.10.26 (orientação 045): o que os quatro chefes deixam no mundo na segunda fase. Cada um tem a sua matéria: o Badalo, bronze e ar que treme; o Quebra-Rodas,
 * madeira, água e vapor; o Dorso, cobre que descarrega; o Devorador, terra e sílex. Nada aqui diz a área de um golpe: isso é de {@code client/render/Telegraph},
 * que não depende de partículas nem do Photon.
 *
 * <p>Valores: cena, lugar, direção, tamanho (metros ou força, conforme a cena).</p>
 */
final class BossScenes {
    private static final int BRONZE = 0xC08A4A, IVORY = 0xF5ECD8, HOT = 0xFFDCA0, SOOT = 0x2A1E16, WATER = 0xBFD9E2, DEEP = 0x5E8794, WOOD = 0x8A6A48, COPPER = 0xD98A56, PATINA = 0x7FBFA8, SPARK = 0xFFF0D0, FLINT = 0x3A3630, BONE = 0xE6DAC6, STEEL = 0xC9D3DC, INDIGO = 0x2E2A5C, BRASS = 0xD6A24E;

    private BossScenes() {}

    static void mark(Vfx.Mark m) {
        if (m.n(0) == BossScene.WALLS || m.n(0) == BossScene.SHADE) {
            Recipe.play(m.n(0) == BossScene.WALLS ? "chefe_muralha" : "chefe_sombra", m.at(1), m.at(4), m.v()[7], 48, m.id(), Soil.dust(m.at(1)), IVORY);
            return;
        }
        if (m.n(0) >= BossScene.ROBE) { EzranScenes.mark(m); return; }
        Vec3 at = m.at(1), d = m.at(4);
        double k = Math.max(0.2, m.v()[7]);
        int dust = Soil.dust(at);
        Stage c = Stage.at(at).id(m.id());
        switch (m.n(0)) {
            case BossScene.LOCK -> { // a ferragem estala e pula
                c.sheet("coroa", Mode.BODY, BRONZE, 9, 0.4f, 24, 2, 3, 0, Geo.gate(Vec3.ZERO, Geo.flat(d), 0.1, 1.1, 0.24, 4));
                c.sheet("fio_quente", Mode.GLOW, HOT, 6, 0.35f, 20, 1, 1, 0, Geo.blade(new Vec3(0, -0.7, 0), Geo.UP, Geo.side(d), 1.6, 0.12, 1.5f));
                c.jet(Stage.shards(HOT, BRONZE, 9).cone(Geo.UP, 46, 0.2)).jet(Stage.sparks(HOT, BRONZE, 14).cone(Geo.UP, 60, 0.2)).light(HOT, 5, 5, 4);
            }
            case BossScene.BELL_FREE -> { // a corrente corre, o sino cai entre as pernas
                for (int i = 0; i < 3; i++) c.sheet("onda", Mode.WARP, 0xFFFFFF, 14, 0.5f, 44, 2, 3, 9 + i * 3, Geo.dome(new Vec3(0, 2.4, 0), 1, 7 + 2 * i, 9, -0.4, 1.1));
                impact(c.rule(), m, dust, 4.6, 9);
                c.jet(Stage.sparks(HOT, BRONZE, 26).from(new Vec3(0, 9, 0)).cone(new Vec3(0, -1, 0), 40, 0.5).over(9)).light(HOT, 9, 10, 8);
            }
            case BossScene.PENDULUM -> { // o ar que o bronze empurra: duas esteiras rentes e o sulco no meio
                Vec3 f = Geo.flat(d), s = Geo.side(f);
                for (int h = -1; h <= 1; h += 2) c.sheet("pressao", Mode.VEIL, BRONZE, 13, 0.4f, 34, 3, 3, 0, Geo.wall(s.scale(1.5 * h), f, k, 1.7, 8, 0.5 * h, m.id()));
                c.sheet("onda", Mode.WARP, 0xFFFFFF, 11, 0.45f, 34, 3, 4, 0, Geo.wall(Vec3.ZERO, f, k, 3.4, 8, 0, m.id() + 3));
                c.sheet("cerda", Mode.VOID, SOOT, 34, 0.6f, 40, 2, 1, 1, Geo.lane(Vec3.ZERO, f, k, 0.8, 8, 0.05));
                for (int i = 1; i <= 4; i++) c.jet(Stage.smoke(dust, dust, 4).from(f.scale(k * i / 4.2)).cone(f.add(0, 0.6, 0).normalize(), 50, 0.6).delay(i * 2).speed(1, 3));
            }
            case BossScene.BELL_LAND -> {
                impact(c, m, dust, 2.6 * k, 0);
                c.sheet("fio_quente", Mode.GLOW, HOT, 7, 0.35f, 36, 1, 2, 0, Geo.ring(0.1, 0.8, 2.6 * k, 0.16, 4, 0)).jet(Stage.sparks(HOT, BRONZE, 16).cone(Geo.UP, 66, 0.8));
            }
            case BossScene.MOUTH -> { // a boca fecha: uma mordida de bronze e o hálito dela
                Vec3 f = Geo.flat(d);
                for (int h = -1; h <= 1; h += 2) c.sheet("lua_corpo", Mode.BODY, h < 0 ? BRONZE : HOT, 9, 0.4f, 30, 3, 1, 0, Geo.arc(Vec3.ZERO, f, Geo.UP.scale(h), 1.5 * k, 0.5, -1.2, 0.5, 3, 0.3));
                c.sheet("onda", Mode.WARP, 0xFFFFFF, 11, 0.45f, 32, 2, 3, 1, Geo.gate(f.scale(0.5), f, 0.3, 2.3 * k, 0.9, 6)).jet(Stage.sparks(HOT, BRONZE, 14).cone(f, 30, 0.4)).light(HOT, 6, 6, 4);
            }
            case BossScene.TOLL -> { // o som é ar: cúpula que treme e pó que salta em pé
                c.sheet("onda", Mode.WARP, 0xFFFFFF, 14, 0.5f, 44, 3, 4, 0, Geo.dome(new Vec3(0, 1.4, 0), 1, 9 * k, 10, -0.2, 1.1)).sheet("pressao", Mode.VEIL, BRONZE, 12, 0.35f, 40, 3, 3, 0, Geo.tube(Vec3.ZERO, 1.4, 5 * k, 2.6, 8, 0.4));
                c.jet(Stage.smoke(dust, dust, (float) (12 * k)).ring(3 * k).speed(1.2f, 2.8f)).light(BRONZE, 5, 9, 6);
            }
            case BossScene.WHEEL_OUT, BossScene.WHEEL_BACK -> { // sulco aberto na pedra, lascas e água para os lados
                Vec3 f = Geo.flat(d), s = Geo.side(f);
                boolean out = m.n(0) == BossScene.WHEEL_OUT;
                float run = out ? 10 : 14;
                if (out) c.sheet("rachadura", Mode.VOID, 0x1C1512, 60, 0.7f, 40, 2, 1, 0, Geo.lane(Vec3.ZERO, f, k, 0.9, run, 0.05));
                for (int h = -1; h <= 1; h += 2) c.sheet("agua", Mode.BODY, h < 0 ? WATER : DEEP, run + 7, 0.45f, 34, 3, 3, 0, Geo.wall(s.scale(0.7 * h), f, k, 0.9, run, 0.8 * h, m.id()));
                for (int i = 1; i <= 4; i++) c.jet(Stage.chunks(at, 3).from(f.scale(k * i / 4.4)).cone(Geo.UP, 46, 0.4).delay(run * i / 5).speed(2, 4.5f));
                c.jet(Stage.shards(WOOD, dust, 8).cone(f.scale(-1).add(0, 0.8, 0).normalize(), 40, 0.4));
            }
            case BossScene.STEAM -> { // a água apaga a roda quente
                c.sheet("onda", Mode.WARP, 0xFFFFFF, 26, 0.6f, 24, 4, 3, 0, Geo.tube(Vec3.ZERO, 0.6, 1.4, 4, 14, 0.5));
                c.jet(Stage.smoke(0xE4ECEC, 0x9FB0B4, 22).cone(Geo.UP, 30, 0.8).over(16).speed(1, 3).size(0.4f, 1)).jet(Stage.shards(WATER, DEEP, 10).cone(Geo.UP, 60, 0.6));
            }
            case BossScene.AXLE -> { // estocada: um furo reto no ar
                Vec3 f = Geo.flat(d), s = Geo.side(f);
                c.sheet("cerda", Mode.VOID, SOOT, 9, 0.4f, 24, 2, 1, 0, Geo.blade(Vec3.ZERO, f, s, 3.4 * k, 0.5, 2)).sheet("corte_luz", Mode.GLOW, SPARK, 7, 0.35f, 24, 1, 1, 0, Geo.blade(Vec3.ZERO, f, Geo.UP, 3.3 * k, 0.14, 2));
                c.sheet("onda", Mode.WARP, 0xFFFFFF, 9, 0.4f, 28, 2, 3, 0, Geo.gate(f.scale(1.4), f, 0.15, 1.3 * k, 0.6, 5)).jet(Stage.shards(WOOD, BONE, 7).cone(f, 16, 0.15));
            }
            case BossScene.DOCK -> { // encaixou torta: madeira que estoura em volta do braço
                Vec3 y = new Vec3(0, 2.4, 0);
                c.sheet("coroa", Mode.BODY, WOOD, 12, 0.4f, 30, 3, 5, 0, Geo.gate(y, Geo.flat(d), 0.3, 2.2 * k, 0.5, 5)).sheet("onda", Mode.WARP, 0xFFFFFF, 10, 0.45f, 32, 2, 3, 0, Geo.gate(y, Geo.flat(d), 0.4, 3 * k, 0.9, 6));
                c.jet(Stage.shards(WOOD, BONE, 18).from(y).cone(Geo.UP, 80, 0.5)).jet(Stage.shards(WATER, DEEP, 10).from(y).cone(Geo.UP, 60, 0.5)).light(SPARK, 6, 7, 5);
            }
            case BossScene.AXLE_FREE -> {
                impact(c, m, dust, 3.6, 8);
                c.jet(Stage.shards(WOOD, BONE, 26).from(new Vec3(0, 2.6, 0)).cone(Geo.UP, 75, 0.8)).jet(Stage.shards(WATER, DEEP, 16).from(new Vec3(0, 2, 0)).cone(Geo.UP, 55, 0.8));
            }
            case BossScene.SHED -> { // a couraça salta: uma casca de ar da cor do cobre se abre para os dois lados
                Vec3 f = Geo.flat(d), s = Geo.side(f);
                for (int h = -1; h <= 1; h += 2) c.sheet("lua_corpo", Mode.BODY, h < 0 ? COPPER : PATINA, 15, 0.45f, 34, 3, 1, 8, Geo.arc(new Vec3(0, 0.9, 0), s.scale(h), f, 2.7, 0.7, -1.1, 1.1, 6, 0.5));
                c.sheet("onda", Mode.WARP, 0xFFFFFF, 12, 0.5f, 40, 3, 3, 8, Geo.dome(new Vec3(0, 0.8, 0), 0.6, 4.2, 8, 0, 1.1));
                c.jet(Stage.shards(COPPER, PATINA, 24).from(new Vec3(0, 1.4, 0)).cone(Geo.UP, 72, 0.7).delay(8)).light(COPPER, 7, 7, 6);
            }
            case BossScene.PLATE -> { // crava: rachas curtas e um anel de poeira
                for (int i = 0; i < 5; i++) {
                    double a = i * Math.PI * 2 / 5 + Geo.rnd(m.id(), i);
                    c.sheet("rachadura", Mode.VOID, 0x1C1512, 70, 0.7f, 14, 2, 1, 10, Geo.lane(Vec3.ZERO, new Vec3(Math.cos(a), 0, Math.sin(a)), 1.1 * k + 0.5 * Geo.rnd(m.id(), i + 7), 0.35, 2, 0.05));
                }
                c.sheet("coroa", Mode.BODY, dust, 14, 0.45f, 32, 3, 4, 10, Geo.ring(0.04, 0.3, 1.3 * k, 0.4, 4, 0.5)).jet(Stage.chunks(at, 7).cone(Geo.UP, 50, 0.4).delay(10));
            }
            case BossScene.ARC -> { // a descarga corre de uma placa à outra, quebrada como a rocha a deixou passar
                Vec3 a = new Vec3(0, 1.3, 0), f = Geo.flat(d), b = a.add(f.scale(k)), s = Geo.side(f), was = a;
                for (int i = 1; i <= 6; i++) {
                    Vec3 p = i == 6 ? b : a.lerp(b, i / 6.0).add(s.scale(0.8 * (Geo.rnd(m.id(), i) - 0.5))).add(0, 0.9 * (Geo.rnd(m.id(), i + 11) - 0.5), 0), e = p.subtract(was);
                    c.sheet("cerda", Mode.VOID, SOOT, 9, 0.4f, 12, 2, 1, i * 0.3f, Geo.blade(was, e.normalize(), s, e.length() * 1.08, 0.34, 1));
                    c.sheet("fio_quente", Mode.GLOW, i % 2 == 0 ? SPARK : COPPER, 7, 0.4f, 12, 1, 1, i * 0.3f, Geo.blade(was, e.normalize(), Geo.UP, e.length() * 1.08, 0.13, 1));
                    was = p;
                }
                c.sheet("cerda", Mode.VOID, SOOT, 40, 0.6f, 30, 2, 1, 1, Geo.lane(Vec3.ZERO, f, k, 0.7, 3, 0.05)).jet(Stage.sparks(SPARK, COPPER, 12).from(a).cone(f, 24, 0.2)).jet(Stage.sparks(SPARK, COPPER, 12).from(b).cone(f.scale(-1), 24, 0.2)).light(SPARK, 8, 8, 4);
            }
            case BossScene.CHILL -> { // a água mata o brilho
                c.jet(Stage.smoke(0xDDE8E6, 0x8FA6A2, 12).cone(Geo.UP, 34, 0.5).over(8)).jet(Stage.shards(k < 0.8 ? COPPER : WATER, k < 0.8 ? PATINA : DEEP, 12).from(new Vec3(0, 1, 0)).cone(Geo.UP, 66, 0.4));
                c.sheet("onda", Mode.WARP, 0xFFFFFF, 12, 0.5f, 24, 3, 3, 0, Geo.tube(Vec3.ZERO, 0.4, 1.3, 2.4, 8, 0.4));
            }
            case BossScene.BRAKE -> { // as garras freiam: dois riscos e a poeira na frente
                Vec3 f = Geo.flat(d), s = Geo.side(f);
                for (int h = -1; h <= 1; h += 2) c.sheet("cerda", Mode.VOID, SOOT, 40, 0.6f, 20, 2, 1, 0, Geo.lane(s.scale(0.7 * h).subtract(f.scale(1.6)), f, 2.2 * k, 0.4, 2, 0.05));
                c.jet(Stage.chunks(at, 8).cone(f.add(0, 0.7, 0).normalize(), 34, 0.5)).jet(Stage.smoke(dust, dust, 8).cone(f.add(0, 0.4, 0).normalize(), 40, 0.5)).jet(Stage.sparks(SPARK, COPPER, 10).cone(f, 30, 0.5));
            }
            case BossScene.BROW -> { // testa contra o ar: uma placa chata que estala
                Vec3 f = Geo.flat(d);
                c.sheet("coroa", Mode.BODY, COPPER, 9, 0.4f, 28, 3, 3, 0, Geo.gate(Vec3.ZERO, f, 0.1, 1.5 * k, 0.4, 4)).sheet("onda", Mode.WARP, 0xFFFFFF, 9, 0.4f, 28, 2, 3, 0, Geo.gate(f.scale(0.3), f, 0.2, 1.9 * k, 0.7, 5)).jet(Stage.sparks(SPARK, COPPER, 12).cone(f, 34, 0.3)).light(COPPER, 4, 5, 3);
            }
            case BossScene.GROUND_MOUTH -> { // a terra morde e cospe
                c.sheet("coroa", Mode.BODY, dust, 14, 0.4f, 34, 4, 6, 0, Geo.ring(0.05, k, k * 0.25, 0.7, 4, 1.4)).sheet("rachadura", Mode.VOID, 0x140E0C, 44, 0.7f, 2, 2, 1, 0, Geo.ground(new Vec3(0, 0.05, 0), new Vec3(0, 0, 1), k * 1.1, 2));
                c.jet(Stage.chunks(at, 16).cone(Geo.UP, 30, k * 0.5).speed(3, 7)).jet(Stage.shards(BONE, FLINT, 9).cone(Geo.UP, 40, k * 0.5)).jet(Stage.smoke(dust, FLINT, 8).ring(k * 0.7));
            }
            case BossScene.SEAM -> { // o golpe fecha o corredor aberto pelas fendas
                Vec3 f = Geo.flat(d), s = Geo.side(f);
                c.sheet("lua_corpo", Mode.BODY, BONE, 9, 0.4f, 30, 3, 1, 0, Geo.arc(new Vec3(0, 1, 0), f.scale(-1), s, 2.4 * k, 0.6, -1.1, 1.1, 3, 0.4)).sheet("cerda", Mode.VOID, FLINT, 24, 0.5f, 30, 2, 1, 0, Geo.arc(new Vec3(0, 0.06, 0), f.scale(-1), s, 2.3 * k, 0.5, -1, 1, 3, 0));
                c.jet(Stage.shards(BONE, FLINT, 12).cone(f.scale(-1).add(0, 0.6, 0).normalize(), 40, 0.5)).jet(Stage.chunks(at, 10).cone(Geo.UP, 50, 0.8));
            }
            case BossScene.SECOND_MOUTH -> { // o rugido entra no chão: rachas que correm para longe dele
                for (int i = 0; i < 9; i++) {
                    double a = i * Math.PI * 2 / 9 + Geo.rnd(m.id(), i) * 0.5;
                    c.sheet("rachadura", Mode.VOID, 0x140E0C, 80, 0.7f, 26, 2, 1, i % 3, Geo.lane(Vec3.ZERO, new Vec3(Math.cos(a), 0, Math.sin(a)), (2 + 1.4 * Geo.rnd(m.id(), i + 5)) * k, 0.7, 9, 0.05));
                }
                impact(c, m, dust, 2 * k, 4);
                c.sheet("onda", Mode.WARP, 0xFFFFFF, 18, 0.5f, 44, 3, 4, 2, Geo.dome(new Vec3(0, 1.6, 0), 0.8, 4 * k, 13, 0, 1.1)).jet(Stage.shards(BONE, FLINT, 18).from(new Vec3(0, 2, 0)).cone(Geo.UP, 70, 0.8));
            }
            case BossScene.FALL -> { // corpo ou pedra que cai: racha em estrela, coroa de terra e o que ela arrancou
                impact(c, m, dust, k, 0);
                for (int i = 0; i < 5; i++) {
                    double a = i * Math.PI * 2 / 5 + Geo.rnd(m.id(), i) * 0.9;
                    c.sheet("rachadura", Mode.VOID, 0x140E0C, 60, 0.7f, 8, 2, 1, i % 2, Geo.lane(Vec3.ZERO, new Vec3(Math.cos(a), 0, Math.sin(a)), k * (0.9 + 0.7 * Geo.rnd(m.id(), i + 9)), 0.3 + 0.12 * k, 4, 0.05));
                }
                c.jet(Stage.shards(FLINT, BONE, (int) (4 + 4 * k)).cone(Geo.UP, 38, k * 0.4));
            }
            case BossScene.BURST -> { // a terra cede de dentro para fora: placas de chão em pé, viradas para longe do centro
                int n = 7;
                for (int i = 0; i < n; i++) {
                    double a = i * Math.PI * 2 / n + Geo.rnd(m.id(), i) * 0.6;
                    Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a));
                    c.sheet("lua_corpo", Mode.BODY, i % 2 == 0 ? dust : FLINT, 13, 0.45f, 26, 3, 2, i % 3, Geo.blade(out.scale(k * 0.45), out.add(0, 1.5 + Geo.rnd(m.id(), i + 3), 0).normalize(), Geo.side(out), k * 0.55, 0.5 + 0.08 * k, 1));
                    c.sheet("rachadura", Mode.VOID, 0x140E0C, 64, 0.7f, 20, 2, 1, 0, Geo.lane(out.scale(0.4), out, k * 0.95, 0.5, 6, 0.05));
                }
                c.sheet("coroa", Mode.BODY, dust, 16, 0.45f, 36, 4, 5, 0, Geo.ring(0.05, k * 0.3, k, 0.7, 4, 1.3));
                c.jet(Stage.chunks(at, (float) (8 + 3 * k)).ring(k * 0.5).speed(4, 9)).jet(Stage.smoke(dust, FLINT, (float) (5 + k)).ring(k * 0.6).speed(1.5f, 4));
            }
            case BossScene.VEIL -> { // o pano se solta e abre de uma vez, sem brilho
                Vec3 f = Geo.flat(d), s = Geo.side(f);
                for (int h = -1; h <= 1; h += 2) c.sheet("pressao", Mode.VEIL, INDIGO, 9, 0.5f, 24, 3, 3, 0, Geo.blade(s.scale(0.2 * h), Geo.UP, s.scale(h), 2.1, 0.8, 2));
                c.jet(Stage.smoke(dust, dust, 4).ring(0.5).speed(0.8f, 1.8f));
            }
            case BossScene.CUT -> { // o rastro fino do sabre, no plano do golpe (a inclinação vem na altura da direção)
                Vec3 f = Geo.flat(d), across = Geo.side(f).add(0, -d.y, 0).normalize();
                c.sheet("lua_corpo", Mode.BODY, STEEL, 6, 0.4f, 26, 2, 1, 0, Geo.arc(Vec3.ZERO, f, across, k, 0.34, 1.25, -1.25, 2, 0.12));
                c.sheet("corte_luz", Mode.GLOW, 0xE8EEF4, 4, 0.3f, 26, 1, 1, 0, Geo.arc(Vec3.ZERO, f, across, k + 0.02, 0.08, 1.25, -1.25, 2, 0.12));
            }
            case BossScene.STUCK -> { // a ponta entra na pedra e fica
                c.sheet("rachadura", Mode.VOID, 0x140E0C, 50, 0.7f, 10, 2, 1, 0, Geo.ground(new Vec3(0, 0.05, 0), new Vec3(0, 0, 1), 0.7, 2));
                c.jet(Stage.sparks(BRASS, STEEL, 9).cone(Geo.UP, 40, 0.1)).jet(Stage.chunks(at, 5).cone(Geo.UP, 40, 0.2).speed(1.5f, 3.5f));
            }
            case BossScene.SPLIT -> { // a frente bate em quem aparou e se abre em duas asas que passam ao lado; nada cobre o corpo
                Vec3 f = Geo.flat(d), s = Geo.side(f);
                for (int h = -1; h <= 1; h += 2) {
                    Vec3 wing = f.scale(0.75).add(s.scale(0.66 * h)).normalize();
                    c.sheet("lua_corpo", Mode.BODY, dust, 13, 0.4f, 24, 4, 1, 0, Geo.blade(s.scale(0.35 * h), wing, Geo.UP, 4.2 * k, 1.9 * k, 3));
                    c.sheet("corte_luz", Mode.GLOW, 0xBFE0F4, 8, 0.35f, 24, 2, 1, 0, Geo.blade(s.scale(0.3 * h).add(0, 0.9, 0), wing, Geo.UP, 3.4 * k, 0.5 * k, 3));
                    c.sheet("rachadura", Mode.VOID, 0x140E0C, 46, 0.7f, 20, 2, 1, 0, Geo.lane(s.scale(0.3 * h).add(0, 0.05, 0), wing, 3.4 * k, 0.5, 4, 0));
                    c.jet(Stage.chunks(at, 9).cone(wing.add(0, 0.5, 0).normalize(), 22, 0.4).speed(4, 9)).jet(Stage.smoke(dust, dust, 5).cone(wing, 20, 0.4).speed(2, 5));
                }
                c.sheet("onda", Mode.GLOW, 0xE2EDF4, 7, 0.35f, 30, 2, 2, 0, Geo.gate(new Vec3(0, 1.1, 0), f, 0.2, 1.7 * k, 0.4, 5)).sheet("dobra", Mode.WARP, 0xFFFFFF, 10, 0.4f, 30, 4, 3, 0, Geo.dome(new Vec3(0, 1, 0), 0.4, 2.4 * k, 6, -0.6, 1.4));
                c.jet(Stage.sparks(0xFFFFFF, 0x8FB8D6, 16).from(new Vec3(0, 1.1, 0)).cone(f.scale(-1).add(0, 0.7, 0).normalize(), 40, 0.2)).light(0xBFE0F4, 5, 6, 7);
            }
            case BossScene.RIFT -> { // o teto abre: um rasgo claro, fio de luz até o chão e o pó da pedra
                Vec3 up = new Vec3(0, k, 0), s = Geo.side(Geo.flat(d));
                c.rule();
                c.sheet("fio_quente", Mode.GLOW, IVORY, 48, 0.6f, 8, 1, 5, 0, Geo.lane(up.subtract(s.scale(8.5)), s, 17, 0.5, 12, 0));
                c.sheet("pressao", Mode.VEIL, IVORY, 46, 0.35f, 34, 3, 8, 4, Geo.tube(Vec3.ZERO, 3.4, 5.2, k, 6, 0.1));
                for (int i = 0; i < 3; i++) c.jet(Stage.smoke(SOOT, dust, 16).from(up.add(s.scale(5.0 * (i - 1)))).cone(new Vec3(0, -1, 0), 26, 1.6).speed(2, 5).delay(i * 6));
                c.jet(Stage.shards(FLINT, BONE, 18).from(up).cone(new Vec3(0, -1, 0), 50, 3)).light(IVORY, 9, 26, 8);
            }
            case BossScene.WORLD -> { // a borda do anel que troca a sala, na mesma velocidade dos blocos
                c.rule();
                c.sheet("coroa", Mode.BODY, SOOT, 34, 0.5f, 60, 3, 4, 0, Geo.sweep(0.06, 1.7, 1.6, 1.8));
                c.sheet("fio_quente", Mode.GLOW, IVORY, 34, 0.4f, 60, 1, 4, 0, Geo.sweep(0.1, 1.7, 0.3, 0.25));
            }
            default -> { return; }
        }
        c.play();
    }

    /** Peso no chão: racha, coroa baixa e pedaços do bloco pisado. {@code when}: ticks até bater. */
    private static void impact(Stage c, Vfx.Mark m, int dust, double r, int when) {
        c.sheet("rachadura", Mode.VOID, 0x1C1512, 60, 0.7f, 2, 2, 1, when, Geo.ground(new Vec3(0, 0.05, 0), new Vec3(0, 0, 1), r * 1.1, 2));
        c.sheet("coroa", Mode.BODY, dust, 16, 0.45f, 44, 4, 5, when, Geo.ring(0.04, 0.4, r, 0.7, 5, 0.9)).sheet("onda", Mode.WARP, 0xFFFFFF, 11, 0.45f, 40, 3, 4, when, Geo.dome(Vec3.ZERO, 0.5, r * 1.4, 7, 0.02, 0.8));
        c.jet(Stage.chunks(m.at(1), (float) (6 + 3 * r)).ring(r * 0.55).speed(2.5f, 6).delay(when)).jet(Stage.smoke(dust, dust, (float) (4 + 2 * r)).ring(r * 0.6).speed(1.2f, 3.2f).delay(when));
    }
}
