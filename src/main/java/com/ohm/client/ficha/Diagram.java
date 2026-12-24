package com.ohm.client.ficha;

import com.mojang.math.Axis;
import com.ohm.client.ui.Ink;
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
 * preparo, contato e volta. As medidas repetem os números do combate ({@code Gestures}, {@code Spells}, {@code Bow}): mudou lá, mude aqui.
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

    static {
        put("espada.base", 4, 2.2, 5, 3, 7, List.of(fan(0.4, 2.8, 0.9, true)), m("vigor", "9 · 11 · 14"));
        put("espada.fio", 4, 2.2, 5, 3, 7, List.of(fan(0.4, 2.8, 0.9, false), line(1.2, -1.1, 2.7, 0.7, true)), m("vigor1", "9 → 6"));
        put("espada.talho", 4, 2.2, 6, 3, 9, List.of(line(1.2, -1.1, 2.7, 0.7, false), line(1.2, 1.1, 2.7, -0.7, true), line(1.2, 1.3, 2.7, -0.5, true)), m("vigor3", "14 → 8"), m("dano", "+35%"));
        put("espada.replica", 4, 2.2, 1, 19, 4, List.of(fan(0.5, 0.75, 1.1, true), line(2.0, 0, 0.9, 0, false), line(1.0, 0, 2.7, 0, true)), m("janela", "1 s"), m("vigor", "0"));
        put("espada.volta", 4, 2.2, 1, 24, 4, List.of(fan(0.5, 0.75, 1.1, true), line(2.0, 0, 0.9, 0, false), go(0.2, 1.0, 1.9, 0.5)), m("janela", "1,2 s"));
        put("espada.retorno", 4, 2.2, 7, 3, 10, List.of(box(0.4, 3.8, 0.35, true)), m("cargas", "0 → 1"));

        put("lanca.base", 5, 3.2, 6, 3, 8, List.of(box(0.5, 3.8, 0.25, true)), m("vigor", "11 · 9 · 16"));
        put("lanca.ponta", 5, 3.2, 6, 3, 8, List.of(box(0.5, 1.7, 0.25, false), box(1.7, 3.8, 0.25, true)), m("ideal", "1,3+"), m("volta_vigor", "+4"));
        put("lanca.funda", 5, 3.2, 6, 3, 8, List.of(box(0.5, 2.4, 0.25, false), box(2.4, 3.8, 0.25, true), ring(3.3, 0.22, true)), m("ideal", "2+"), m("postura", "+12"));
        put("lanca.contra", 5, 3.2, 6, 3, 8, List.of(box(0.5, 3.8, 0.25, true), line(4.6, 0.5, 3.4, 0.1, false), line(3.1, -0.4, 3.7, 0.4, true)), m("efeito", "interrompe"));
        put("lanca.passo", 5, 3.2, 1, 19, 4, List.of(box(0.5, 3.8, 0.25, false), go(0, 0, -0.9, 0)), m("janela", "1 s"), m("passo", "0,75"));
        put("lanca.rota", 5, 3.2, 6, 3, 40, List.of(box(0.5, 3.8, 0.25, false), ring(3.2, 0.8, true)), m("janela", "3 s"), m("dano", "+40%"));

        put("adaga.base", 5, 2.0, 4, 4, 6, List.of(go(0, 0.3, 2.9, 0.9)), m("recarga", "2 s"));
        put("adaga.saida", 5, 2.0, 4, 4, 6, List.of(line(0, 0.3, 2.9, 0.9, false), go(0, 0.3, 4.1, 1.2)), m("saida", "+1 passo"));
        put("adaga.colado", 5, 2.0, 4, 4, 6, List.of(go(0, 0.3, 2.9, 0.9), ring(2.0, 0.9, false), line(1.6, -0.5, 2.4, 0.5, true), line(1.6, 0.5, 2.4, -0.5, true)), m("recarga", "2 → 1,2 s"));
        put("adaga.folego", 5, 2.0, 4, 4, 6, List.of(go(0, 0.3, 2.9, 0.9)), m("volta_vigor", "+4"));

        put("martelo.base", 6, 2.4, 12, 10, 13, List.of(ring(1.7, 2.4, true)), m("raio", "2,4"));
        put("martelo.largo", 6, 2.4, 12, 10, 13, List.of(ring(1.7, 2.4, false), ring(1.7, 3.4, true)), m("eco", "2,4 → 3,4"), m("dano_eco", "−25%"));
        put("martelo.cheio", 6, 2.4, 12, 3, 28, List.of(ring(1.7, 2.4, false), ring(1.7, 1.6, true), ring(1.7, 0.5, true)), m("raio", "2,4 → 1,6"), m("dano", "+25%"));
        put("martelo.firme", 6, 2.4, 12, 10, 13, List.of(ring(1.7, 2.4, true), line(2.1, -0.4, 2.7, 0.4, true)), m("efeito", "interrompe"));

        put("montante.base", 8.4, 3, 10, 3, 8, List.of(box(0, 5.5, 1.7, true)), m("faixa", "5,5 × 3,4"));
        put("montante.larga", 8.4, 3, 10, 3, 8, List.of(box(0, 5.5, 1.7, false), box(0, 4.6, 2.4, true), go(3, 1, 3.2, 2.2), go(3, -1, 3.2, -2.2)), m("faixa", "4,6 × 4,8"));
        put("montante.funda", 8.4, 3, 10, 3, 8, List.of(box(0, 5.5, 1.7, false), box(0, 7.5, 1.3, true)), m("faixa", "7,5 × 2,6"));
        put("montante.represa", 8.4, 3, 10, 3, 8, List.of(box(0, 5.5, 1.7, true), ring(3, 0.7, true)), m("postura", "+8"));

        put("curva.base", 5.4, 2.8, 6, 9, 5, List.of(fan(1.2, 3.6, 1.25, true)), m("alcance", "3,6"));
        put("curva.longe", 5.4, 2.8, 6, 9, 5, List.of(fan(1.2, 3.6, 1.25, false), fan(1.2, 4.4, 1.25, true)), m("alcance", "3,6 → 4,4"), m("dano_volta", "−20%"));
        put("curva.cedo", 5.4, 2.8, 6, 6, 5, List.of(fan(1.2, 3.6, 1.25, true), fan(2.4, 2.45, 1.25, true)), m("volta", "0,4 → 0,25 s"));
        put("curva.dobra", 5.4, 2.8, 6, 9, 5, List.of(fan(1.2, 3.6, 1.25, true), ring(2.8, 0.7, true)), m("postura", "12 → 22"));

        put("foice.base", 5, 2.6, 7, 6, 7, List.of(ring(0, 3.2, true), ring(0, 1.7, false)), m("alcance", "3,2"));
        put("foice.aberta", 5, 2.6, 7, 6, 7, List.of(ring(0, 3.2, false), ring(0, 4, true), ring(0, 1.7, false)), m("alcance", "3,2 → 4"), m("dano", "7 → 5,5"));
        put("foice.fechada", 5, 2.6, 7, 6, 7, List.of(ring(0, 3.2, false), ring(0, 2.6, true), ring(0, 0.8, true)), m("alcance", "3,2 → 2,6"), m("dano_perto", "3 → 7"));
        put("foice.colheita", 5, 2.6, 7, 6, 7, List.of(ring(0, 3.2, true), line(2.6, 0, 0.5, 0, true)), m("volta_vigor", "+2, até 6"));

        put("manopla.base", 4, 1.7, 8, 2, 4, List.of(fan(0.3, 1.9, 0.9, true)), m("alcance", "1,9"));
        put("manopla.passo", 4, 1.7, 8, 2, 4, List.of(fan(0.3, 1.9, 0.9, false), fan(0.3, 2.6, 0.9, true)), m("alcance", "1,9 → 2,6"), m("postura", "45 → 36"));
        put("manopla.peso", 4, 1.7, 8, 2, 4, List.of(fan(0.3, 1.9, 0.9, true), ring(1.7, 0.6, true)), m("fecho", "45 → 58"), m("fora", "20 → 12"));
        put("manopla.folego", 4, 1.7, 8, 2, 4, List.of(fan(0.3, 1.9, 0.9, true)), m("volta_vigor", "+6"));

        put("cajado.base", 19, 9, 12, 4, 5, List.of(line(0, 0, 6, 0, true), line(6, 0, 12.5, -4.2, true)), m("raio_luz", "14"));
        put("cajado.trecho", 19, 9, 12, 4, 5, List.of(line(0, 0, 6, 0, true), line(6, 0, 12.5, -4.2, false), line(6, 0, 15.9, -6.4, true)), m("raio_luz", "14 → 18"));
        put("cajado.fura", 19, 6, 4, 6, 5, List.of(line(0, 0, 6, 0, true), line(6.4, 0, 10, 0, true), ring(9.6, 0.6, false)), m("segundo", "50%"));
        put("cajado.passo", 19, 9, 12, 4, 5, List.of(line(0, 0, 6, 0, true), line(6, 0, 12.5, -4.2, true), go(0, 0, 0, 3)), m("lento", "−55% → −25%"));

        put("grimorio.base", 9, 5, 8, 20, 6, List.of(ring(5, 2, true)), m("raio", "2"), m("arma", "0,4 s"));
        put("grimorio.rapida", 9, 5, 4, 20, 6, List.of(ring(5, 2, true)), m("arma", "0,4 → 0,2 s"));
        put("grimorio.margem", 9, 5, 8, 20, 6, List.of(ring(5, 2, false), ring(5, 2.8, true)), m("raio", "2 → 2,8"));
        put("grimorio.rodape", 9, 5, 8, 32, 6, List.of(ring(5, 2, true)), m("dura", "5 → 8 s"));

        put("foco.base", 6, 0, 10, 24, 5, List.of(ring(0, 3, true)), m("raio", "3"), m("protege", "30%"));
        put("foco.amplo", 6, 0, 10, 24, 5, List.of(ring(0, 3, false), ring(0, 4.2, true)), m("raio", "3 → 4,2"));
        put("foco.um", 6, 0, 10, 24, 5, List.of(ring(0, 3, false), ring(1.4, 0.8, true)), m("protege", "30% → 50%"), m("vale", "1 golpe"));
        put("foco.longo", 6, 0, 10, 36, 5, List.of(ring(0, 3, true)), m("dura", "4 → 6 s"));

        put("arco.base", 16, 12, 14, 4, 12, List.of(line(0.6, 0, 12, 0, true)), m("vigor", "7 a 13"), m("pleno", "0,7 s"));
        put("arco.passo", 16, 12, 6, 4, 10, List.of(line(0.6, 0, 12, 0, true), go(0, 0.4, 0, 3), go(0, -0.4, 0, -3)), m("lento", "−45% → −30%"), m("postura", "−30%"));
        put("arco.prego", 16, 12, 14, 4, 22, List.of(line(0.6, 0, 12, 0, true), ring(12, 1.2, true), line(-0.7, -0.8, -0.7, 0.8, true)), m("postura", "+70%"), m("recupera", "+0,5 s"));
        put("arco.pena", 16, 12, 14, 4, 12, List.of(line(0.6, 0, 7, 0, true), line(7, 0, 12, -1.6, true), line(7, 0, 12, 1.6, true)), m("volta_vigor", "+2"));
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
