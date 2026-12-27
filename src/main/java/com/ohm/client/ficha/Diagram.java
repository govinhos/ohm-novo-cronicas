package com.ohm.client.ficha;

import com.mojang.math.Axis;
import com.ohm.client.ui.Ink;
import com.ohm.combat.Arms;
import com.ohm.combat.Bow;
import com.ohm.combat.Gestures;
import com.ohm.combat.Numbers;
import com.ohm.combat.Spells;
import com.ohm.combat.Thrust;
import com.ohm.combat.Vigor;
import com.ohm.progress.Arts;
import com.ohm.progress.Node;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * O golpe de um nó visto de cima (0.10.4, doc 026): viajante à esquerda, alvo à direita, sempre no mesmo lugar e na mesma escala dentro
 * da família. Contorno cheio é a zona que fere; tracejado, a de quem não tem o nó. Seta é deslocamento; a barra embaixo é o tempo:
 * preparo, contato e volta. As medidas são lidas do combate
 * ({@link Numbers}, {@link Gestures#times}, {@link Spells}, {@link Bow}, {@link Arts}): mudou lá, muda aqui.
 */
final class Diagram {
    private static final int INK = 0xFFF2E8D5, MUTED = 0xFFB4B8BE, DIM = 0xFF5A6270, GOLD = 0xFFD9B25F, CORAL = 0xFFF08A78, JADE = 0xFF6FD39A;

    /** Forma em blocos: a frente é +x. {@code main} acende no contato; as outras são a referência. */
    private record Shape(char kind, double a, double b, double c, double d, boolean main) {}
    private record Measure(String key, String value) {}
    /** @param span blocos à frente que a cena mostra  @param foe distância do alvo, 0 sem alvo */
    private record Scene(double span, double foe, int prep, int hit, int back, List<Shape> shapes, List<Measure> measures) {}

    private static final Map<String, Scene> SCENES = new java.util.HashMap<>();

    private static Shape ring(double x, double r, boolean main) { return new Shape('o', x, r, 0, 0, main); }
    private static Shape fan(double from, double to, double half, boolean main) { return new Shape('v', from, to, half, 0, main); }
    private static Shape box(double x0, double x1, double half, boolean main) { return new Shape('b', x0, x1, half, 0, main); }
    private static Shape go(double x0, double y0, double x1, double y1) { return new Shape('>', x0, y0, x1, y1, true); }
    private static Shape line(double x0, double y0, double x1, double y1, boolean main) { return new Shape('-', x0, y0, x1, y1, main); }
    private static Measure m(String key, String value) { return new Measure(key, value); }

    private static void put(String key, double span, double foe, int prep, int hit, int back, List<Shape> s, Measure... m) { SCENES.put(key, new Scene(span, foe, prep, hit, back, s, List.of(m))); }

    /** Número como se lê na tela: vírgula, uma casa, sem zero sobrando. */
    private static String n(double v) { return Math.abs(v - Math.rint(v)) < 0.005 ? String.valueOf(Math.round(v)) : String.format(java.util.Locale.ROOT, "%.1f", v).replace('.', ','); }
    private static String to(double a, double b) { return n(a) + " → " + n(b); }
    private static String sec(int ticks) { return n(ticks / 20.0) + " s"; }
    private static String part(double k) { return (k < 0 ? "−" : "+") + Math.round(Math.abs(k) * 100) + "%"; }
    private static List<Float> cuts(Arms.Profile a) { return List.of(Vigor.cost(a, 0, false), Vigor.cost(a, 1, false), Vigor.cost(a, 2, false)); }
    private static String chain(Arms.Profile a) { return cuts(a).stream().map(v -> n(v)).collect(java.util.stream.Collectors.joining(" · ")); }

    /** Cena de técnica do {@link Gestures}: contato e volta vêm dele; {@code active} é o tempo em que ela fere. */
    private static void tech(Arms.Profile arm, String key, double span, double foe, int active, int rest, List<Shape> s, Measure... m) {
        int[] t = Gestures.times(arm);
        put(key, span, foe, t[0], active, Math.max(3, t[1] + rest - t[0] - active), s, m);
    }

    static {
        Arms.Profile blade = Arms.SWORD, lance = Arms.LANCE;
        List<Float> cut = cuts(blade);
        put("espada.base", 4, 2.2, 5, 3, 7, List.of(fan(0.4, 2.8, 0.9, true)), m("vigor", chain(blade)));
        put("espada.fio", 4, 2.2, 5, 3, 7, List.of(fan(0.4, 2.8, 0.9, false), line(1.2, -1.1, 2.7, 0.7, true)), m("vigor1", to(cut.get(0), Vigor.cost(blade, 0, true))));
        put("espada.talho", 4, 2.2, 6, 3, 9, List.of(line(1.2, -1.1, 2.7, 0.7, false), line(1.2, 1.1, 2.7, -0.7, true), line(1.2, 1.3, 2.7, -0.5, true)), m("vigor3", to(cut.get(2), Math.max(0, cut.get(2) - Arts.TALHO_LESS))), m("dano", part(Arts.TALHO_HURT - 1)));
        put("espada.replica", 4, 2.2, 1, Arts.REPLY - 1, 4, List.of(fan(0.5, 0.75, 1.1, true), line(2.0, 0, 0.9, 0, false), line(1.0, 0, 2.7, 0, true)), m("janela", sec(Arts.REPLY)), m("vigor", "0"));
        put("espada.volta", 4, 2.2, 1, com.ohm.combat.Support.WINDOW, 4, List.of(fan(0.5, 0.75, 1.1, true), line(2.0, 0, 0.9, 0, false), go(0.2, 1.0, 1.9, 0.5)), m("janela", sec(com.ohm.combat.Support.WINDOW)));
        put("espada.contra", 4, 2.2, com.ohm.combat.Counter.WINDUP, 2, com.ohm.combat.Counter.RECOVER, List.of(fan(0.5, 2.4, 1.1, true), line(2.0, 0, 0.9, 0, false)), m("janela", sec(30)), m("vigor", String.valueOf((int) Arms.PRACTICE.costs().art())));
        put("espada.retorno", 4, 2.2, 7, 3, 10, List.of(box(0.4, 3.8, 0.35, true)), m("cargas", "0 → 1"));

        double far = Thrust.REACH, w = 0.25;
        put("lanca.base", 5, 3.2, 6, 3, 8, List.of(box(0.5, far, w, true)), m("vigor", chain(lance)));
        put("lanca.ponta", 5, 3.2, 6, 3, 8, List.of(box(0.5, 0.4 + Arts.IDEAL, w, false), box(0.4 + Arts.IDEAL, far, w, true)), m("ideal", n(Arts.IDEAL) + "+"), m("volta_vigor", "+4"));
        put("lanca.funda", 5, 3.2, 6, 3, 8, List.of(box(0.5, 0.4 + Arts.TIP, w, false), box(0.4 + Arts.TIP, far, w, true), ring(3.3, 0.22, true)), m("ideal", n(Arts.TIP) + "+"), m("postura", "+12"));
        put("lanca.contra", 5, 3.2, 6, 3, 8, List.of(box(0.5, far, w, true), line(4.6, 0.5, 3.4, 0.1, false), line(3.1, -0.4, 3.7, 0.4, true)), m("efeito", "interrompe"));
        put("lanca.passo", 5, 3.2, 1, Arts.STEP - 1, 4, List.of(box(0.5, far, w, false), go(0, 0, -0.9, 0)), m("janela", sec(Arts.STEP)), m("passo", "0,75"));
        put("lanca.rota", 5, 3.2, 6, 3, 40, List.of(box(0.5, far, w, false), ring(3.2, 0.8, true)), m("janela", sec(Arts.MARK)), m("dano", "+40%"));

        Arms.Profile teeth = Arms.DENTES;
        tech(teeth, "adaga.base", 5, 2.0, 4, 0, List.of(go(0, 0.3, 2.9, 0.9)), m("recarga", sec(teeth.costs().cool())));
        tech(teeth, "adaga.saida", 5, 2.0, 4, 0, List.of(line(0, 0.3, 2.9, 0.9, false), go(0, 0.3, 4.1, 1.2)), m("saida", "+1 passo"));
        tech(teeth, "adaga.colado", 5, 2.0, 4, 0, List.of(go(0, 0.3, 2.9, 0.9), ring(2.0, 0.9, false), line(1.6, -0.5, 2.4, 0.5, true), line(1.6, 0.5, 2.4, -0.5, true)), m("recarga", n(teeth.costs().cool() / 20.0) + " → 1,2 s"));
        tech(teeth, "adaga.folego", 5, 2.0, 4, 0, List.of(go(0, 0.3, 2.9, 0.9)), m("volta_vigor", "+4"));

        Arms.Profile bell = Arms.BATIDA_COLOSSAL;
        double[] head = Numbers.SLAM, echo = Numbers.ECHO_WIDE;
        tech(bell, "martelo.base", 6, 2.4, Numbers.ECHO, 0, List.of(ring(1.7, head[0], true)), m("raio", n(head[0])));
        tech(bell, "martelo.largo", 6, 2.4, Numbers.ECHO, 0, List.of(ring(1.7, head[1], false), ring(1.7, echo[1], true)), m("eco", to(echo[0], echo[1])), m("dano_eco", part(Numbers.ECHO_HURT[1] / Numbers.ECHO_HURT[0] - 1)));
        tech(bell, "martelo.cheio", 6, 2.4, 3, Numbers.SLAM_REST, List.of(ring(1.7, head[0], false), ring(1.7, head[2], true), ring(1.7, 0.5, true)), m("raio", to(head[0], head[2])), m("dano", part(Numbers.SLAM_HURT[2] / Numbers.SLAM_HURT[0] - 1)));
        tech(bell, "martelo.firme", 6, 2.4, Numbers.ECHO, 0, List.of(ring(1.7, head[0], true), line(2.1, -0.4, 2.7, 0.4, true)), m("efeito", "interrompe"));

        Arms.Profile slab = Arms.COSTELA_COLOSSAL;
        double[] b = Numbers.BAND, d = Numbers.BAND_SIDE;
        tech(slab, "montante.base", 8.4, 3, 3, 0, List.of(box(0, b[0], d[0], true)), m("faixa", n(b[0]) + " × " + n(d[0] * 2)));
        tech(slab, "montante.larga", 8.4, 3, 3, 0, List.of(box(0, b[0], d[0], false), box(0, b[1], d[1], true), go(3, 1, 3.2, 2.2), go(3, -1, 3.2, -2.2)), m("faixa", n(b[1]) + " × " + n(d[1] * 2)));
        tech(slab, "montante.funda", 8.4, 3, 3, 0, List.of(box(0, b[0], d[0], false), box(0, b[2], d[2], true)), m("faixa", n(b[2]) + " × " + n(d[2] * 2)));
        tech(slab, "montante.represa", 8.4, 3, 3, 0, List.of(box(0, b[0], d[0], true), ring(3, 0.7, true)), m("postura", "+8"));

        Arms.Profile tide = Arms.HORIZONTE;
        double[] arc = Numbers.SHORE;
        double open = Numbers.SHORE_HALF;
        int[] turn = Numbers.SHORE_BACK;
        tech(tide, "curva.base", 5.4, 2.8, turn[0], 0, List.of(fan(1.2, arc[0], open, true)), m("alcance", n(arc[0])));
        tech(tide, "curva.longe", 5.4, 2.8, turn[1], 0, List.of(fan(1.2, arc[0], open, false), fan(1.2, arc[1], open, true)), m("alcance", to(arc[0], arc[1])), m("dano_volta", part(Numbers.SHORE_HURT[1] / Numbers.SHORE_HURT[0] - 1)));
        tech(tide, "curva.cedo", 5.4, 2.8, turn[2], 0, List.of(fan(1.2, arc[2], open, true), fan(2.4, 2.45, open, true)), m("volta", n(turn[0] / 20.0) + " → " + sec(turn[2])));
        tech(tide, "curva.dobra", 5.4, 2.8, turn[0], 0, List.of(fan(1.2, arc[0], open, true), ring(2.8, 0.7, true)), m("postura", to(Numbers.SHORE_POSTURE[0], Numbers.SHORE_POSTURE[1])));

        Arms.Profile moon = Arms.LUA_COLOSSAL;
        double[] rim = Numbers.RING;
        double core = Numbers.RING_CORE;
        tech(moon, "foice.base", 5, 2.6, 6, 0, List.of(ring(0, rim[0], true), ring(0, core, false)), m("alcance", n(rim[0])));
        tech(moon, "foice.aberta", 5, 2.6, 6, 0, List.of(ring(0, rim[0], false), ring(0, rim[1], true), ring(0, core, false)), m("alcance", to(rim[0], rim[1])), m("dano", to(Numbers.RING_HURT[0], Numbers.RING_HURT[1])));
        tech(moon, "foice.fechada", 5, 2.6, 6, 0, List.of(ring(0, rim[0], false), ring(0, rim[2], true), ring(0, 0.8, true)), m("alcance", to(rim[0], rim[2])), m("dano_perto", to(Numbers.RING_NEAR[0], Numbers.RING_NEAR[2])));
        tech(moon, "foice.colheita", 5, 2.6, 6, 0, List.of(ring(0, rim[0], true), line(2.6, 0, 0.5, 0, true)), m("volta_vigor", "+2, até 6"));

        Arms.Profile fist = Arms.PUNHOS;
        double[] arm = Numbers.PRESS;
        float[] shut = Numbers.PRESS_SHUT, loose = Numbers.PRESS_LOOSE;
        tech(fist, "manopla.base", 4, 1.7, 2, 0, List.of(fan(0.3, arm[0], 0.9, true)), m("alcance", n(arm[0])));
        tech(fist, "manopla.passo", 4, 1.7, 2, 0, List.of(fan(0.3, arm[0], 0.9, false), fan(0.3, arm[1], 0.9, true)), m("alcance", to(arm[0], arm[1])), m("postura", to(shut[0], shut[1])));
        tech(fist, "manopla.peso", 4, 1.7, 2, 0, List.of(fan(0.3, arm[2], 0.9, true), ring(1.7, 0.6, true)), m("fecho", to(shut[0], shut[2])), m("fora", to(loose[0], loose[2])));
        tech(fist, "manopla.folego", 4, 1.7, 2, 0, List.of(fan(0.3, arm[0], 0.9, true)), m("volta_vigor", "+6"));

        double ray = Spells.PRISM_LENGTH, at = Spells.PRISM_AT, more = ray + Numbers.PRISM_LONGER, slope = 0.55; // o segundo trecho sai do vidro com a inclinação da cena
        double cx = Math.cos(slope), cy = -Math.sin(slope), one = ray - at, two = more - at;
        put("cajado.base", 19, 9, Spells.PRISM_AIM, 4, 5, List.of(line(0, 0, at, 0, true), line(at, 0, at + one * cx, one * cy, true)), m("raio_luz", n(ray)));
        put("cajado.trecho", 19, 9, Spells.PRISM_AIM, 4, 5, List.of(line(0, 0, at, 0, true), line(at, 0, at + one * cx, one * cy, false), line(at, 0, at + two * cx, two * cy, true)), m("raio_luz", to(ray, more)));
        put("cajado.fura", 19, 6, 4, 6, 5, List.of(line(0, 0, 6, 0, true), line(6.4, 0, Spells.SPARK_REACH, 0, true), ring(9.6, 0.6, false)), m("segundo", "50%"));
        put("cajado.passo", 19, 9, Spells.PRISM_AIM, 4, 5, List.of(line(0, 0, at, 0, true), line(at, 0, at + one * cx, one * cy, true), go(0, 0, 0, 3)), m("lento", part(Numbers.AIM_SLOW) + " → " + part(Numbers.AIM_SLOW_FINE)));

        double[] seal = Numbers.SEAL;
        int set = Spells.SEAL_ARM;
        put("grimorio.base", 9, 5, set, 20, 6, List.of(ring(5, seal[0], true)), m("raio", n(seal[0])), m("arma", sec(set)));
        put("grimorio.rapida", 9, 5, set / 2, 20, 6, List.of(ring(5, seal[1], true)), m("arma", n(set / 20.0) + " → " + sec(set / 2)));
        put("grimorio.margem", 9, 5, set, 20, 6, List.of(ring(5, seal[0], false), ring(5, seal[2], true)), m("raio", to(seal[0], seal[2])));
        put("grimorio.rodape", 9, 5, set, 32, 6, List.of(ring(5, seal[0], true)), m("dura", n(Spells.SEAL_LIFE / 20.0) + " → " + sec(Spells.SEAL_LIFE + Numbers.SEAL_LONGER)));

        double dome = Spells.SHELTER_RADIUS, wide = dome + Numbers.SHELTER_MORE[1];
        long keep = Math.round((1 - Spells.SHELTER_KEEP) * 100);
        int life = Spells.SHELTER_LIFE;
        put("foco.base", 6, 0, 10, 24, 5, List.of(ring(0, dome, true)), m("raio", n(dome)), m("protege", keep + "%"));
        put("foco.amplo", 6, 0, 10, 24, 5, List.of(ring(0, dome, false), ring(0, wide, true)), m("raio", to(dome, wide)));
        put("foco.um", 6, 0, 10, 24, 5, List.of(ring(0, dome, false), ring(1.4, 0.8, true)), m("protege", keep + "% → 50%"), m("vale", "1 golpe"));
        put("foco.longo", 6, 0, 10, 36, 5, List.of(ring(0, dome, true)), m("dura", n(life / 20.0) + " → " + sec(life + Numbers.SHELTER_LONGER)));

        double[] slow = Numbers.DRAW_SLOW, hit = Numbers.SHOT_POSTURE;
        int full = Bow.FULL, rest = 12;
        put("arco.base", 16, 12, full, 4, rest, List.of(line(0.6, 0, 12, 0, true)), m("vigor", n(Bow.LOW) + " a " + n(Bow.HIGH)), m("pleno", sec(full)));
        put("arco.passo", 16, 12, 6, 4, rest - 2, List.of(line(0.6, 0, 12, 0, true), go(0, 0.4, 0, 3), go(0, -0.4, 0, -3)), m("lento", part(slow[0]) + " → " + part(slow[1])), m("postura", part(hit[1] - 1)));
        put("arco.prego", 16, 12, full, 4, rest + Numbers.NAIL_REST, List.of(line(0.6, 0, 12, 0, true), ring(12, 1.2, true), line(-0.7, -0.8, -0.7, 0.8, true)), m("postura", part(hit[2] - 1)), m("recupera", "+" + sec(Numbers.NAIL_REST)));
        put("arco.pena", 16, 12, full, 4, rest, List.of(line(0.6, 0, 7, 0, true), line(7, 0, 12, -1.6, true), line(7, 0, 12, 1.6, true)), m("volta_vigor", "+2"));
    }

    private Diagram() {}

    static boolean has(Node n) { return SCENES.containsKey(n.key); }

    /** Desenha dentro da área; devolve nada além do desenho, para a ficha e a comparação usarem igual. */
    static void draw(GuiGraphics g, Node n, int x, int y, int w, int h) {
        Scene s = SCENES.get(n.key);
        if (s == null) return;
        g.fill(x, y, x + w, y + h, 0xC0101620);
        g.renderOutline(x, y, w, h, 0xFF2A3342);
        int total = s.prep + s.hit + s.back;
        double t = Util.getMillis() / 50.0 % (total + 14); // pausa curta entre uma repetição e outra
        boolean live = t >= s.prep && t < s.prep + s.hit;
        float cy = y + (h - 6) / 2f;
        double lead = s.shapes.stream().anyMatch(q -> q.kind == 'o' && q.a == 0) ? s.span * 0.5 : s.span * 0.14; // zona em volta do corpo: ele vai ao centro
        double k = w / (s.span + lead);
        for (Shape q : s.shapes) if (q.kind == 'o') k = Math.min(k, (h - 12) / 2.0 / q.b);
        float ox = (float) (x + lead * w / (s.span + lead));
        g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);
        for (Shape q : s.shapes) if (!q.main) shape(g, q, ox, cy, (float) k, DIM, true, 1);
        for (Shape q : s.shapes) if (q.main) shape(g, q, ox, cy, (float) k, live ? INK : GOLD, false, live ? 1.8f : 1);
        body(g, ox, cy, (float) k, INK);
        if (s.foe > 0) body(g, (float) (ox + s.foe * k), cy, (float) k, CORAL);
        g.disableScissor();
        // tempo: preparo apagado, contato aceso, volta média; o cursor corre com o golpe
        int bw = w - 8, bx = x + 4, by = y + h - 5, a = bx + bw * s.prep / total, b = bx + bw * (s.prep + s.hit) / total;
        g.fill(bx, by, a - 1, by + 2, DIM);
        g.fill(a, by, Math.max(a + 1, b - 1), by + 2, live ? INK : GOLD);
        g.fill(b, by, bx + bw, by + 2, 0xFF3A4252);
        if (t < total) g.fill(bx + (int) (bw * t / total), by - 1, bx + (int) (bw * t / total) + 1, by + 3, INK);
    }

    /** Até duas medidas, numa linha; quebra só se não couber. */
    static int measures(GuiGraphics g, Font font, Node n, int x, int y, int w) {
        Scene s = SCENES.get(n.key);
        if (s == null) return y;
        int at = x;
        for (Measure q : s.measures) {
            Component name = Component.translatable("ohm.medida." + q.key);
            String v = q.key.equals("efeito") ? Component.translatable("ohm.medida." + q.value).getString() : q.value;
            int need = font.width(name) + 4 + font.width(v);
            if (at > x && at + need > x + w) { at = x; y += 10; }
            g.drawString(font, name, at, y, MUTED, false);
            g.drawString(font, v, at + font.width(name) + 4, y, JADE, false);
            at += need + 12;
        }
        return y + 11;
    }

    /** Pessoa vista de cima: ombros e cabeça. */
    private static void body(GuiGraphics g, float x, float y, float k, int color) {
        float r = Mth.clamp(0.28f * k, 2, 5);
        segment(g, x, y - r * 1.5f, x, y + r * 1.5f, r, color & 0xFFFFFF | 0x90000000);
        Ink.disc(g, x, y, r * 0.75f, color);
    }

    private static void shape(GuiGraphics g, Shape q, float ox, float oy, float k, int color, boolean dashed, float wide) {
        List<float[]> p = new ArrayList<>();
        switch (q.kind) {
            case 'o' -> arc(p, ox + (float) q.a * k, oy, (float) q.b * k, -Math.PI, Math.PI);
            case 'v' -> {
                arc(p, ox, oy, (float) q.b * k, -q.c, q.c);
                arc(p, ox, oy, (float) q.a * k, q.c, -q.c);
                p.add(p.get(0));
            }
            case 'b' -> {
                float x0 = ox + (float) q.a * k, x1 = ox + (float) q.b * k, s = (float) q.c * k;
                p.add(new float[] {x0, oy - s}); p.add(new float[] {x1, oy - s}); p.add(new float[] {x1, oy + s}); p.add(new float[] {x0, oy + s}); p.add(new float[] {x0, oy - s});
            }
            default -> {
                p.add(new float[] {ox + (float) q.a * k, oy + (float) q.b * k});
                p.add(new float[] {ox + (float) q.c * k, oy + (float) q.d * k});
            }
        }
        for (int i = 1; i < p.size(); i++) stroke(g, p.get(i - 1), p.get(i), wide, color, dashed);
        if (q.kind != '>') return;
        float[] a = p.get(0), b = p.get(1);
        Ink.arrow(g, b[0], b[1], 3.5f, (float) Math.toDegrees(Math.atan2(b[1] - a[1], b[0] - a[0])) + 90, color, 0xFF11161E);
    }

    private static void arc(List<float[]> p, float cx, float cy, float r, double from, double to) {
        int n = Mth.clamp((int) (r * Math.abs(to - from) / 4), 6, 40);
        for (int i = 0; i <= n; i++) {
            double a = from + (to - from) * i / n;
            p.add(new float[] {cx + (float) Math.cos(a) * r, cy + (float) Math.sin(a) * r});
        }
    }

    private static void stroke(GuiGraphics g, float[] a, float[] b, float wide, int color, boolean dashed) {
        if (!dashed) { segment(g, a[0], a[1], b[0], b[1], wide, color); return; }
        float len = (float) Math.hypot(b[0] - a[0], b[1] - a[1]);
        int n = Math.max(1, Math.round(len / 5));
        for (int i = 0; i < n; i++) { // traço de três quintos de cada passo
            float s = i / (float) n, e = (i + 0.6f) / n;
            segment(g, Mth.lerp(s, a[0], b[0]), Mth.lerp(s, a[1], b[1]), Mth.lerp(e, a[0], b[0]), Mth.lerp(e, a[1], b[1]), wide, color);
        }
    }

    /** Traço reto em qualquer ângulo. */
    static void segment(GuiGraphics g, float x0, float y0, float x1, float y1, float wide, int color) {
        float len = (float) Math.hypot(x1 - x0, y1 - y0);
        if (len < 0.01f) return;
        g.pose().pushPose();
        g.pose().translate(x0, y0, 0);
        g.pose().mulPose(Axis.ZP.rotation((float) Math.atan2(y1 - y0, x1 - x0)));
        g.pose().scale(len, wide, 1);
        g.pose().translate(0, -0.5f, 0);
        g.fill(0, 0, 1, 1, color);
        g.pose().popPose();
    }
}
