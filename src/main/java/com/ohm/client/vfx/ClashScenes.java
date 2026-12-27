package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import com.ohm.creature.Matter;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * 0.10.25: o que o aparo azul deixa no mundo, na ordem em que o corpo o sente. Estalo no ponto do encontro; o ar que se abre no plano entre os dois; a matéria do
 * inimigo que salta para os lados, nunca para o rosto de quem defendeu; e as botas que riscam o chão. Cada família defende de um jeito, e a forma no contato diz qual.
 */
final class ClashScenes {
    private static final int COLD = 0x9CC2F2, WHITE = 0xF2F7FF;

    private ClashScenes() {}

    static boolean mark(Vfx.Mark m) {
        float[] v = m.v();
        Vec3 at = m.at(2), way = m.at(5), side = new Vec3(-way.z, 0, way.x).scale(v[11]), line = side.add(0, 0.5, 0).normalize();
        int weight = m.n(10);
        double big = weight == 0 ? 0.62 : weight == 2 ? 1.35 : 1;
        Matter made = Matter.at(m.n(13));
        int hot = switch (made) { case METAL, ARMOR -> 0xFFD9A0; case STONE -> 0xE9E2D2; case FLESH -> 0xF0DCC8; }, dust = switch (made) { case METAL, ARMOR -> 0xC98A4E; case STONE -> 0x8E877B; case FLESH -> 0x8A6A58; };
        Stage c = Stage.at(at).id(m.id());
        // 0 a 40 ms: o estalo, uma linha onde as duas forças param
        c.sheet("cerda", Mode.VOID, 0x141A24, 9, 0.35f, 20, 2, 1, 0, Geo.blade(line.scale(-0.75 * big), line, way, 1.5 * big, 0.34 * big, 1.5f));
        c.sheet("fio_quente", Mode.GLOW, WHITE, 6, 0.4f, 20, 1, 1, 0, Geo.blade(line.scale(-0.7 * big), line, way, 1.4 * big, 0.10 * big, 1.5f));
        family(c, m, way, side, line, big);
        // 40 a 200 ms: o ar cede, a matéria do inimigo salta pelas pontas da linha
        if (weight > 0) c.sheet("onda", Mode.WARP, 0xFFFFFF, 9, 0.4f, 30, 2, 3, 1, Geo.gate(Vec3.ZERO, way, 0.15, 1.35 * big, 0.55 * big, 5));
        for (int h = -1; h <= 1; h += 2) {
            Vec3 out = line.scale(h).add(way.scale(-0.35)).normalize();
            c.jet((made == Matter.STONE ? Stage.shards(hot, dust, (float) (5 * big)) : Stage.sparks(hot, dust, (float) (8 * big))).cone(out, 24, 0.08).delay(1));
        }
        if (weight == 2) c.sheet("rachadura", Mode.VOID, Ink.ink(dust), 14, 0.45f, 26, 2, 3, 1, Geo.gate(way.scale(-0.12), way, 0.2, 1.05, 0.4, 4));
        c.light(COLD, weight == 0 ? 2.5f : 4, 4, 3).play();
        boots(m, m.n(0), way, big, weight);
        if (m.n(1) != m.n(0)) boots(m, m.n(1), way.scale(-1), big, weight);
        return true;
    }

    /** A defesa de cada família, por cima do estalo. */
    private static void family(Stage c, Vfx.Mark m, Vec3 way, Vec3 side, Vec3 line, double big) {
        int edge = m.edge(), core = m.core();
        switch (m.style()) {
            case "PEDRA", "LAJE" -> c.sheet("pressao", Mode.VEIL, m.dust(), 9, 0.4f, 28, 3, 2, 1, Geo.gate(way.scale(-0.1), way, 0.25, 0.95 * big, 0.6 * big, 4)); // o peso segura: uma chapa de ar entre os dois
            case "COBRE" -> c.sheet("lua_corpo", Mode.BODY, edge, 9, 0.4f, 22, 3, 1, 0, Geo.arc(Vec3.ZERO, way.scale(-1), line, 0.95 * big, 0.26 * big, -1.2, 1.2, 3, 0.2)); // a curva engancha e desvia
            case "REBITE" -> { for (int i = -1; i <= 1; i += 2) c.sheet("coroa", Mode.BODY, edge, 7, 0.4f, 20, 2, 2, i < 0 ? 0 : 1, Geo.gate(side.scale(0.18 * i), way, 0.06, 0.48 * big, 0.14 * big, 3)); } // dois punhos, dois anéis
            case "CRISTAL" -> { // superfície de vidro que se acende onde foi tocada
                c.sheet("onda", Mode.WARP, 0xFFFFFF, 10, 0.5f, 6, 3, 1, 0, Geo.gate(Vec3.ZERO, way, 0.05, 0.9 * big, 0.85 * big, 3));
                c.sheet("coroa", Mode.GLOW, edge, 10, 0.45f, 6, 2, 1, 0, Geo.gate(Vec3.ZERO, way, 0.25, 0.95 * big, 0.10, 3));
            }
            case "PAPEL" -> { // as folhas se fecham umas sobre as outras e se soltam
                for (int i = -1; i <= 1; i++) c.sheet("cerda", Mode.BODY, core, 11, 0.5f, 10, 3, 1, i + 1, Geo.blade(side.scale(0.24 * i).add(0, -0.4 * big, 0), Geo.UP.add(side.scale(0.16 * i)).normalize(), side, 0.85 * big, 0.26 * big, 2));
                c.jet(Stage.shards(core, m.dust(), 6).cone(way, 60, 0.3).fall(0.25f).spin(220).speed(0.8f, 2.4f).life(16, 28));
            }
            case "LATAO" -> { for (int i = 0; i < 3; i++) c.sheet("coroa", Mode.GLOW, edge, 9, 0.4f, 28, 1, 2, i, Geo.gate(way.scale(-0.08 * i), way, 0.1, (0.55 + 0.3 * i) * big, 0.05, 4)); } // o sino repete o toque
            case "ARCO" -> c.sheet("fio_quente", Mode.BODY, core, 8, 0.4f, 22, 1, 1, 0, Geo.arc(Vec3.ZERO, way.scale(-1), Geo.UP, 0.8 * big, 0.06, -1.1, 1.1, 2, 0.15)); // a madeira verga
            default -> { for (int i = -1; i <= 1; i += 2) c.sheet("corte_luz", Mode.GLOW, i < 0 ? edge : core, 6, 0.35f, 18, 2, 1, 0.5f, Geo.blade(Vec3.ZERO, line.scale(i).add(way.scale(0.35)).normalize(), way, 0.95 * big, 0.12 * big, 2)); } // lâmina contra lâmina: o fio escapa pelas duas pontas
        }
    }

    /** O chão responde ao recuo: pó e pedaços do bloco pisado, para o lado de onde os pés vieram. */
    private static void boots(Vfx.Mark m, int who, Vec3 to, double big, int weight) {
        var level = Minecraft.getInstance().level;
        Entity e = level == null ? null : level.getEntity(who);
        if (e == null || !e.onGround()) return;
        int dust = Soil.dust(e.position());
        Vec3 off = to.scale(-1).add(0, 0.45, 0).normalize();
        Stage s = Stage.at(e.position()).follow(e, new Vec3(0, 0.04, 0));
        s.jet(Stage.smoke(dust, dust, (float) (5 * big)).cone(off, 30, 0.22).over(6).speed(0.6f, 1.8f).size(0.14f, 0.30f));
        if (weight > 0) s.jet(Stage.chunks(e.position(), (float) (4 * big)).cone(off, 34, 0.2).over(4).speed(1.2f, 2.8f));
        s.play();
    }
}
