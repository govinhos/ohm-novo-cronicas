package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Nhar do novo combate (0.10.14): a matéria é osso, tendão e sombra, e toda cena acompanha uma peça do Blockbench
 * ({@code client/render/NharBody}). Garras rasgam em leque, a ossatura irrompe do chão, a carapaça racha e estoura, os mortos arrastam um
 * sulco e a Forma Primordial fecha o mundo em volta de quem muda. Áreas e ticks são os de {@code combat/NharFour}.
 */
final class NharScenes {
    private static final int BONE = 0xEDE1C8, SINEW = 0x8E4A44, SHADE = 0x2A1B24, PIT = 0x120A0E, EMBER = 0xD8674E, HORN = 0x4A3D34, WHITE = 0xFFFFFF;
    private static final Vec3 Y = new Vec3(0, 0.07, 0), MID = new Vec3(0, 1.1, 0), O = Vec3.ZERO;

    private NharScenes() {}

    static void play(Stage c, int k, int phase, Vec3 at, Vec3 b, Vec3 d, double a, float life, Entity e) {
        c.rule();
        if (phase == 9) omen(c, d, k, life, e);
        else switch (k) {
            case 19 -> { if (phase == 0) claws(c, at, d, a, e); else rake(c, O, d, 1.0, 0, false); }
            case 20 -> { if (phase == 0) erupt(c, at, d, a); else arms(c, at.add(b), b, d, (int) a); }
            case 21 -> { if (phase == 0) shell(c, at, e); else if (phase == 1) taken(c, b, d, (int) a, e); else burst(c, at, a); }
            case 22 -> march(c, at, b, d, (float) a, phase);
            default -> primal(c, at, d, a, phase, life, e);
        }
        c.play();
    }

    /** Preparo: a sombra sobe pelas pernas e os tendões se juntam no peito. */
    private static void omen(Stage c, Vec3 d, int k, float life, Entity e) {
        if (e != null) c.follow(e, O);
        c.sheet("fumo", Mode.VOID, SHADE, life + 4, 0.6f, 32, 3, 2, 0, Geo.helix(Y, 1.4, 0.4, 1.7, 1.5, 0.6, life, 0)).sheet("tendao", Mode.GLOW, SINEW, life + 2, 0.6f, 30, 2, 2, 0, Geo.helix(Y, 1.1, 0.35, 1.5, 1.8, 0.2, life, 2.4));
        if (k == 22) c.sheet("rachadura", Mode.VOID, PIT, life + 8, 0.7f, 22, 2, 2, 0, Geo.lane(Y.subtract(Geo.side(d).scale(3)).add(d), Geo.side(d), 6, 0.8, life, 0)); // o chão abre onde eles vão nascer
        else c.sheet("rachadura", Mode.VOID, PIT, life + 8, 0.7f, 2, 2, 1, 0, Geo.ground(Y, d, 1.5, life));
        c.jet(Stage.motes(EMBER, SINEW, 12).ring(1.2).fall(-0.3f).swirl(3).over(life).life(6, 10));
    }

    // ------------------------------------------------------------------ 1. Garras do Abismo
    /** Três rasgos: um, o outro, e os dois juntos em X. Cada um abre o ar em cinco riscos com o fundo escuro. */
    private static void claws(Stage c, Vec3 at, Vec3 d, double a, Entity e) {
        if (e != null) c.follow(e, O);
        rake(c, MID, d, 1, 1, false);
        rake(c, MID, d, -1, 7, false);
        rake(c, MID, d, 1, 14, true);
        rake(c, MID, d, -1, 14, true);
        c.sheet("dobra", Mode.WARP, WHITE, 10, 0.3f, 32, 3, 3, 14, Geo.gate(MID.add(d.scale(1.6)), d, 0.3, 2.4, 0.9, 5)).sheet("rachadura", Mode.VOID, PIT, 24, 0.6f, 2, 2, 1, 14, Geo.ground(Y.add(d.scale(1.8)), d, 2.0, 2));
        c.jet(Stage.shards(BONE, HORN, 16).from(MID.add(d.scale(1.6))).cone(d, 40, 0.4).delay(14).speed(4, 9)).jet(Stage.sparks(EMBER, BONE, 20).from(MID.add(d.scale(1.4))).cone(d, 46, 0.4).delay(14).speed(5, 11)).light(EMBER, 5, 8, 10);
    }

    /** Uma mão que rasga: cinco riscos paralelos em arco, do ombro ao joelho do lado oposto. */
    private static void rake(Stage c, Vec3 m, Vec3 d, double side, float t, boolean hard) {
        Vec3 s = Geo.side(d).scale(side).add(0, 0.75, 0).normalize();
        double r = hard ? 3.7 : 3.0;
        if (m == O) { r = 1.6; m = d.scale(-0.9); }
        c.sheet("garra", Mode.VOID, PIT, hard ? 15 : 12, 0.45f, 34, 4, 1, t, Geo.arc(m, d, s, r + 0.1, r * 0.62, 1.35, -1.25, 3, 0.1));
        for (int i = 0; i < 5; i++) c.sheet("garra", i % 2 == 0 ? Mode.GLOW : Mode.BODY, i == 2 ? EMBER : i % 2 == 0 ? BONE : SINEW, hard ? 12 : 9, 0.35f, 30, 1, 1, t + 0.25f * i, Geo.arc(m.add(0, 0.05 * i, 0), d, s, r * (1 - 0.13 * i), 0.24, 1.3 - 0.06 * i, -1.2, 3, 0.1 + 0.05 * i));
    }

    // ------------------------------------------------------------------ 2. Ossatura Profana
    /** Ossos rompem o chão em volta e se inclinam para fora; as costas soltam uma flor de sombra. */
    private static void erupt(Stage c, Vec3 at, Vec3 d, double a) {
        for (int i = 0; i < 11; i++) { double t = i * 0.571; c.sheet("lasca", Mode.BODY, i % 3 == 0 ? HORN : BONE, 22 + i % 4, 0.7f, 14, 2, 1, 0.3f * (i % 4), tusk(t, a * (i % 2 == 0 ? 0.85 : 0.6), 1.3 + 0.5 * (i % 3), 0.34)); }
        c.sheet("onda", Mode.GLOW, BONE, 12, 0.3f, 50, 2, 6, 0, Geo.ring(0.10, 0.4, a, 0.5, 6, 0.4)).sheet("fumo", Mode.VOID, SHADE, 22, 0.5f, 46, 3, 5, 0, Geo.ring(0.06, 0.3, a * 1.05, 1.4, 8, 0.9)).sheet("rachadura", Mode.VOID, PIT, 34, 0.7f, 2, 2, 1, 0, Geo.ground(Y, d, a, 3));
        Vec3 back = d.scale(-0.35).add(0, 1.4, 0), s = Geo.side(d);
        for (int i = 0; i < 6; i++) { double t = i * Math.PI / 3 + 0.5; Vec3 w = s.scale(Math.cos(t)).add(0, Math.sin(t), 0).normalize(); c.sheet("tendao", i % 2 == 0 ? Mode.VOID : Mode.GLOW, i % 2 == 0 ? SHADE : SINEW, 14, 0.4f, 20, 2, 1, 0.5f * i, Geo.blade(back, w, d, 2.4, 0.6, 5)); }
        c.jet(Stage.chunks(at, 22).ring(a * 0.6).speed(3, 7)).jet(Stage.shards(BONE, HORN, 20).from(back).ball(0.3).speed(3, 7)).light(EMBER, 5, 8, 12);
    }

    /** Os braços de osso repetem o golpe no alvo; no terceiro, os quatro descem de uma vez. */
    private static void arms(Stage c, Vec3 foe, Vec3 b, Vec3 d, int side) {
        Vec3 m = b.add(0, 1.0, 0).subtract(d.scale(1.0)), s = Geo.side(d);
        if (side != 0) {
            for (int h = 0; h < 2; h++) { // o de cima desce, o de baixo sobe
                Vec3 w = s.scale(side).add(0, h == 0 ? 0.8 : -0.5, 0).normalize();
                for (int i = 0; i < 3; i++) c.sheet("garra", i == 1 ? Mode.GLOW : Mode.BODY, i == 1 ? BONE : i == 0 ? SINEW : HORN, 10, 0.35f, 26, 1, 1, 3 + 2 * h + 0.3f * i, Geo.arc(m, d, w, 1.9 - 0.28 * i, 0.26, 1.2, -1.1, 3, 0.2));
                c.sheet("fumo", Mode.VOID, SHADE, 12, 0.4f, 26, 3, 1, 3 + 2 * h, Geo.arc(m, d, w, 2.0, 0.9, 1.2, -1.1, 3, 0.2));
            }
            c.jet(Stage.shards(BONE, SINEW, 8).from(b.add(0, 1, 0)).ball(0.3).delay(4).speed(2, 5));
            return;
        }
        for (int q = 0; q < 4; q++) { // quatro garras fecham no mesmo ponto
            Vec3 w = s.scale(q % 2 == 0 ? 1 : -1).add(0, q < 2 ? 1.3 : 0.35, 0).normalize();
            c.sheet("garra", Mode.GLOW, q < 2 ? BONE : EMBER, 11, 0.35f, 28, 2, 1, 4 + 0.3f * q, Geo.arc(m, d, w, 2.6, 0.7, 1.5, -0.4, 3, 0.1)).sheet("fumo", Mode.VOID, SHADE, 14, 0.4f, 28, 3, 1, 4 + 0.3f * q, Geo.arc(m, d, w, 2.7, 1.3, 1.5, -0.4, 3, 0.1));
        }
        c.sheet("rachadura", Mode.VOID, PIT, 34, 0.7f, 2, 2, 1, 5, Geo.ground(b.add(0, 0.07, 0), d, 2.8, 2)).sheet("onda", Mode.GLOW, BONE, 11, 0.3f, 44, 2, 5, 5, shift(b, Geo.ring(0.12, 0.3, 2.8, 0.6, 5, 0.3))).sheet("dobra", Mode.WARP, WHITE, 11, 0.3f, 40, 3, 4, 5, shift(b, Geo.ring(0.3, 0.3, 3.0, 1.2, 5, 0.8)));
        for (int i = 0; i < 6; i++) c.sheet("lasca", Mode.BODY, i % 2 == 0 ? BONE : HORN, 18, 0.6f, 12, 2, 1, 5, shift(b, tusk(i * 1.047, 1.9, 1.2, 0.3)));
        c.jet(Stage.chunks(foe, 22).from(b).ring(1.2).delay(5).speed(3, 7)).light(EMBER, 6, 8, 10);
    }

    // ------------------------------------------------------------------ 3. Carapaça Viva
    /** As placas batem uma na outra e fecham: três cascas curtas que se encaixam no corpo. */
    private static void shell(Stage c, Vec3 at, Entity e) {
        if (e != null) c.follow(e, O);
        for (int i = 0; i < 3; i++) c.sheet(i == 1 ? "lasca" : "rachadura", i == 1 ? Mode.BODY : Mode.GLOW, i == 1 ? HORN : i == 0 ? BONE : EMBER, 13, 0.35f, 34, 4, 5, 2.5f * i, Geo.dome(new Vec3(0, 0.9, 0), 2.4 - 0.3 * i, 1.05, 4, -0.7 + 0.2 * i, 1.3));
        c.sheet("onda", Mode.GLOW, BONE, 12, 0.3f, 40, 1, 6, 7, Geo.ring(0.10, 0.5, 1.8, 0.3, 5, 0.2)).jet(Stage.shards(BONE, HORN, 18).from(MID).ball(1.6).speed(0.5f, 2)).jet(Stage.smoke(Soil.dust(at), SHADE, 10).ring(0.9).delay(7).speed(0.6f, 1.6f)).light(EMBER, 4, 6, 10);
    }

    /** Golpe engolido: o clarão corre pela placa do lado certo e a brasa por dentro sobe um tom. */
    private static void taken(Stage c, Vec3 b, Vec3 d, int n, Entity e) {
        if (e != null) c.follow(e, O);
        Vec3 g = MID.add(d.scale(0.75));
        for (int i = 0; i < Math.min(4, n); i++) c.sheet("rachadura", Mode.GLOW, i % 2 == 0 ? EMBER : BONE, 10, 0.35f, 30, 2, 4, 0.8f * i, Geo.gate(g, d, 0.15, 0.7 + 0.28 * i, 0.4, 4));
        c.sheet("dobra", Mode.WARP, WHITE, 9, 0.3f, 28, 2, 3, 0, Geo.gate(g, d, 0.2, 1.5, 0.6, 4)).jet(Stage.sparks(BONE, EMBER, 12 + 4 * n).from(g).cone(d, 60, 0.3).speed(4, 9));
    }

    /** O que ela guardou sai: a casca voa em pedaços, espinhas atravessam em estrela e o chão afunda até a borda da área. */
    private static void burst(Stage c, Vec3 at, double a) {
        c.sheet("dobra", Mode.WARP, WHITE, 13, 0.3f, 44, 5, 4, 0, Geo.dome(MID, 0.5, a * 1.1, 6, -0.4, 1.5)).sheet("rachadura", Mode.GLOW, EMBER, 14, 0.35f, 44, 5, 5, 0, Geo.dome(MID, 0.6, a * 0.85, 6, -0.5, 1.4)).sheet("onda", Mode.GLOW, BONE, 13, 0.3f, 56, 2, 8, 0, Geo.ring(0.12, 0.4, a, 0.7, 5, 0.3)).sheet("rachadura", Mode.VOID, PIT, 36, 0.7f, 2, 2, 1, 0, Geo.ground(Y, new Vec3(0, 0, 1), a, 3));
        for (int i = 0; i < 14; i++) { double t = i * 0.449, h = 0.35 * ((i * 7) % 5 - 1); Vec3 w = new Vec3(Math.cos(t), h * 0.5, Math.sin(t)).normalize(); c.sheet("lasca", Mode.BODY, i % 3 == 0 ? EMBER : i % 3 == 1 ? BONE : HORN, 14, 0.4f, 16, 2, 1, 0.2f * (i % 3), Geo.blade(MID.add(w.scale(0.5)), w, Geo.UP, a * 0.85, 0.42, 3)); }
        c.jet(Stage.shards(BONE, HORN, 40).from(MID).ball(0.6).speed(6, 13).size(0.10f, 0.26f)).jet(Stage.chunks(at, 24).ring(a * 0.5).speed(3, 7)).jet(Stage.smoke(Soil.dust(at), SHADE, 16).ring(a * 0.6).speed(1, 3)).light(EMBER, 8, 11, 12);
    }

    // ------------------------------------------------------------------ 4. Procissão dos Mortos
    /** Cada morto: a cova que o solta, o sulco que ele arrasta e a sombra que fica para trás; os do meio e das pontas batem no fim. */
    private static void march(Stage c, Vec3 at, Vec3 b, Vec3 d, float hit, int i) {
        double far = Math.max(1, b.length());
        Vec3 s = Geo.side(d);
        c.sheet("rachadura", Mode.VOID, PIT, 30, 0.6f, 2, 2, 1, 0, Geo.ground(Y, d, 1.1, 4)).sheet("fumo", Mode.VOID, SHADE, 18, 0.5f, 26, 4, 2, 0, Geo.tube(Y, 0.7, 0.35, 2.2, 8, 1.4)).sheet("tendao", Mode.GLOW, EMBER, 14, 0.4f, 24, 1, 2, 1, Geo.helix(Y, 0.8, 0.3, 1.9, 1.6, 0.16, 9, i));
        c.sheet("rachadura", Mode.VOID, PIT, 40, 0.6f, 24, 2, 3, 12, Geo.lane(Y, d, far, 0.7, 22, 0.01)).sheet("fumo", Mode.VEIL, SHADE, 34, 0.5f, 26, 4, 2, 13, Geo.wall(Y, d, far, 1.5, 22, 0.25 * (i - 2), i * 3));
        if (i % 2 == 0) c.sheet("tendao", Mode.GLOW, SINEW, 30, 0.5f, 28, 1, 4, 13, Geo.cord(new Vec3(0, 0.9, 0), b.add(0, 0.9, 0), 0.14, 22, 0.2, 0.18));
        c.jet(Stage.chunks(at, 8).ball(0.4).speed(2, 4)).jet(Stage.motes(EMBER, BONE, 8).from(b.scale(0.5).add(0, 0.8, 0)).ball(far * 0.4).delay(14).over(16).fall(-0.2f));
        for (int h = -1; h <= 1; h += 2) c.sheet("garra", h < 0 ? Mode.BODY : Mode.GLOW, h < 0 ? SINEW : BONE, 11, 0.35f, 24, 2, 1, hit, Geo.arc(b.add(0, 1.1, 0).subtract(d.scale(0.4)), d, s.scale(h).add(0, 0.6, 0).normalize(), 1.7, 0.6, 1.2, -1.1, 3, 0.1));
        if (i != 2) return;
        c.sheet("onda", Mode.GLOW, BONE, 13, 0.3f, 50, 2, 6, hit, shift(b, Geo.ring(0.10, 0.4, 3.4, 0.6, 6, 0.3))).sheet("fumo", Mode.VOID, SHADE, 24, 0.5f, 46, 4, 4, hit, shift(b, Geo.ring(0.08, 0.4, 3.4, 1.8, 8, 1.6))).sheet("dobra", Mode.WARP, WHITE, 12, 0.3f, 40, 4, 4, hit, shift(b, Geo.dome(O, 0.4, 3.6, 6, 0.05, 1.2)));
        for (int q = 0; q < 7; q++) c.sheet("lasca", Mode.BODY, q % 2 == 0 ? BONE : HORN, 20, 0.6f, 12, 2, 1, hit, shift(b, tusk(q * 0.897, 2.4, 1.2 + 0.4 * (q % 3), 0.32)));
        c.jet(Stage.shards(BONE, HORN, 26).from(b.add(0, 0.8, 0)).ball(1).delay(hit).speed(4, 9)).light(EMBER, 6, 9, 12);
    }

    // ------------------------------------------------------------------ suprema: Forma Primordial
    private static void primal(Stage c, Vec3 at, Vec3 d, double a, int phase, float life, Entity e) {
        Vec3 s = Geo.side(d);
        switch (phase) {
            case 8 -> { // o corpo se abre: a sombra converge, ossos sobem em roda e o chão respira para dentro
                for (int i = 0; i < 4; i++) c.sheet("fumo", Mode.VOID, i % 2 == 0 ? SHADE : PIT, 26, 0.7f, 40, 3, 3, 0, Geo.helix(Y, 4.4 - 0.5 * i, 0.5, 2.6 + 0.3 * i, 1.2, 0.9, 24, i * Math.PI / 2));
                for (int i = 0; i < 3; i++) c.sheet("onda", Mode.GLOW, i == 1 ? EMBER : SINEW, 10, 0.4f, 48, 1, 7, 2 + 7 * i, Geo.ring(0.09, 5.2 - 0.6 * i, 0.7, 0.3, 9, 0.2));
                for (int i = 0; i < 10; i++) c.sheet("lasca", Mode.BODY, i % 2 == 0 ? BONE : HORN, 26 - 0.6f * i, 0.85f, 14, 2, 1, 2 + 1.6f * i, tusk(i * 0.628, 3.0, 1.6 + 0.5 * (i % 3), 0.42));
                c.sheet("tendao", Mode.GLOW, EMBER, 22, 0.6f, 30, 2, 3, 3, Geo.tube(Y, 1.4, 0.5, 2.8, 20, 2.4)).sheet("rachadura", Mode.VOID, PIT, 60, 0.85f, 2, 2, 1, 0, Geo.ground(Y, d, 4.6, 20));
                c.jet(Stage.motes(EMBER, BONE, 40).ring(3.4).swirl(3).over(20).fall(-0.3f).life(10, 16)).jet(Stage.chunks(at, 18).ring(2.6).over(18).speed(0.5f, 1.6f).fall(-0.5f)).light(EMBER, 5, 10, 24);
            }
            case 0 -> { // o rugido: ondas à frente do rosto e a casca de sombra que estoura
                Vec3 m = new Vec3(0, 2.2, 0).add(d.scale(0.6));
                for (int i = 0; i < 4; i++) c.sheet(i % 2 == 0 ? "onda" : "dobra", i % 2 == 0 ? Mode.GLOW : Mode.WARP, i % 2 == 0 ? BONE : WHITE, 13, 0.35f, 40, 2, 5, 2 * i, Geo.gate(m.add(d.scale(0.8 * i)), d, 0.4, 1.8 + 0.7 * i, 0.5, 7));
                c.sheet("fumo", Mode.VOID, SHADE, 26, 0.5f, 52, 4, 5, 0, Geo.ring(0.08, 0.5, a, 2.2, 8, 2.2)).sheet("corte_luz", Mode.GLOW, EMBER, 14, 0.3f, 54, 2, 6, 0, Geo.ring(0.14, 0.5, a, 0.8, 6, 0.4)).sheet("rachadura", Mode.VOID, PIT, 50, 0.8f, 2, 2, 1, 0, Geo.ground(Y, d, a * 1.05, 3)).sheet("dobra", Mode.WARP, WHITE, 14, 0.4f, 44, 5, 4, 0, Geo.dome(MID, 0.6, a * 1.15, 7, -0.5, 1.5));
                c.jet(Stage.shards(BONE, HORN, 44).from(MID).ball(0.8).speed(6, 14).size(0.1f, 0.26f)).jet(Stage.chunks(at, 30).ring(2).speed(3, 8)).light(EMBER, 9, 13, 16);
            }
            case 1, 2 -> { // garra larga, rente ao chão de um lado, alta do outro
                if (e != null) c.follow(e, O);
                double side = phase == 1 ? 1 : -1;
                float t = (float) a;
                Vec3 w = s.scale(side).add(0, 0.35, 0).normalize(), m = new Vec3(0, 1.3, 0);
                c.sheet("garra", Mode.VOID, PIT, 14, 0.45f, 36, 4, 1, t - 1, Geo.arc(m, d, w, 4.4, 2.4, 1.5, -1.4, 3, 0.1));
                for (int i = 0; i < 3; i++) c.sheet("garra", i == 1 ? Mode.GLOW : Mode.BODY, i == 1 ? EMBER : i == 0 ? BONE : SINEW, 11, 0.35f, 34, 2, 1, t - 1 + 0.3f * i, Geo.arc(m.add(0, 0.12 * i, 0), d, w, 4.4 - 0.55 * i, 0.42, 1.45, -1.35, 3, 0.15 * i));
                c.sheet("rachadura", Mode.VOID, PIT, 22, 0.5f, 26, 2, 2, t, Geo.arc(Y, d, s.scale(side), 3.6, 0.9, 1.1, -1.1, 3, 0)).jet(Stage.sparks(EMBER, BONE, 18).from(m.add(d.scale(2.4))).cone(s.scale(-side), 34, 0.8).delay(t).speed(5, 11));
            }
            case 3 -> slam(c, at, d, d.scale(2.6), 3.4, (float) a, false);
            case 4 -> { c.sheet("fumo", Mode.VOID, SHADE, 16, 0.4f, 28, 3, 2, 4, Geo.blade(MID.subtract(d.scale(1.5)), d, Geo.UP, 4.2, 1.8, 6)); slam(c, at, d, d.scale(1.2), 4.2, (float) a, true); }
            default -> { // o corpo devolve o que pegou: as peças viram pó de osso que sobe
                if (e != null) c.follow(e, O);
                c.sheet("fumo", Mode.VOID, SHADE, 24, 0.4f, 32, 4, 2, 0, Geo.tube(Y, 0.9, 1.6, 3.2, 12, 1.6)).sheet("onda", Mode.GLOW, BONE, 14, 0.3f, 44, 1, 6, 0, Geo.ring(0.1, 0.4, a, 0.4, 8, 0.2)).jet(Stage.shards(BONE, HORN, 34).from(MID).ball(1).speed(1, 3).fall(-0.1f).life(18, 30)).jet(Stage.motes(EMBER, BONE, 24).from(MID).ball(1).fall(-0.4f).life(16, 30));
            }
        }
    }

    /** Os quatro braços no chão; no bote, com as cinco marcas de garra saindo do ponto. */
    private static void slam(Stage c, Vec3 at, Vec3 d, Vec3 p, double r, float t, boolean leap) {
        Vec3 s = Geo.side(d);
        c.sheet("rachadura", Mode.VOID, PIT, 40, 0.75f, 2, 2, 1, t, Geo.ground(p.add(Y), d, r * 1.05, 2)).sheet("onda", Mode.GLOW, BONE, 12, 0.3f, 52, 2, 6, t, shift(p, Geo.ring(0.12, 0.3, r, 0.7, 5, 0.3))).sheet("fumo", Mode.VOID, SHADE, 22, 0.5f, 46, 4, 4, t, shift(p, Geo.ring(0.08, 0.3, r, 1.6, 7, 1.7))).sheet("dobra", Mode.WARP, WHITE, 12, 0.35f, 42, 4, 4, t, shift(p, Geo.dome(O, 0.4, r * 1.15, 6, 0.05, 1.3)));
        for (int i = 0; i < 9; i++) c.sheet("lasca", Mode.BODY, i % 3 == 0 ? EMBER : i % 2 == 0 ? BONE : HORN, 20, 0.6f, 12, 2, 1, t + 0.2f * (i % 3), shift(p, tusk(i * 0.698, r * (i % 2 == 0 ? 0.8 : 0.5), 1.3 + 0.4 * (i % 3), 0.36)));
        if (leap) for (int i = -2; i <= 2; i++) c.sheet("garra", Mode.GLOW, i == 0 ? EMBER : BONE, 14, 0.4f, 24, 1, 1, t, Geo.lane(p.add(s.scale(0.55 * i)).subtract(d.scale(r * 0.8)).add(Y), d.add(s.scale(0.12 * i)).normalize(), r * 1.7, 0.36, 3, 0.05));
        for (int h = -1; h <= 1; h += 2) c.sheet("garra", Mode.GLOW, h < 0 ? BONE : EMBER, 11, 0.35f, 28, 2, 1, t - 2, Geo.arc(p.scale(0.35).add(0, 1.4, 0), d, s.scale(0.5 * h).add(0, 1, 0).normalize(), 3.0, 0.9, 1.6, -0.5, 3, 0.2 * h));
        c.jet(Stage.chunks(at, leap ? 34 : 24).from(p).ring(r * 0.5).delay(t).speed(3, 8)).jet(Stage.smoke(Soil.dust(at), SHADE, 14).from(p).ring(r * 0.6).delay(t).speed(1, 3)).light(EMBER, 7, 10, 12);
    }

    // ------------------------------------------------------------------ formas
    /** A mesma forma em outro ponto. */
    private static Geo.Form shift(Vec3 p, Geo.Form f) { return (u, v, age, o) -> { f.at(u, v, age, o); o[0] += p.x; o[1] += p.y; o[2] += p.z; }; }

    /** Presa curva que rompe o chão inclinada para fora e depois recolhe. */
    private static Geo.Form tusk(double t, double r, double h, double width) {
        Vec3 d = new Vec3(Math.cos(t), 0, Math.sin(t)), s = Geo.side(d);
        return (u, v, age, o) -> {
            double g = Geo.ease(age / 4) * (1 - 0.8 * Geo.smooth((age - 15) / 8)), w = width * (1 - u * 0.92) * (v - 0.5) * 2, q = r + (0.9 * u * u - 0.2 * u) * h * 0.6;
            o[0] = d.x * q + s.x * w;
            o[1] = h * u * g;
            o[2] = d.z * q + s.z * w;
        };
    }
}
