package com.ohm.client.ui;

import com.ohm.combat.Powers.Power;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Sinais das Manifestações em traço (0.10.5), os mesmos na HUD, na Arena e na ficha: um por habilidade e um para cada poder. A forma
 * diz qual é; a cor só acompanha.
 */
public final class PowerMark {
    private static final int[] TINT = {0xB4B8BE, 0xB79AF0, 0xE08A5E, 0xD8C8A4};

    private PowerMark() {}

    public static int tint(Power p) { return TINT[p.ordinal()]; }
    public static Component name(Power p) { return Component.translatable("ohm.poder." + p.id()); }
    public static Component skill(Power p, int k) { return Component.translatable("ohm.poder." + p.id() + "." + (k + 1)); }

    /** Linhas de um desenho de 11 × 11: '#' cheio, '+' a meia luz. */
    private static final String[][] ART = {
            // Aethr: caminho que dobra, pedra suspensa, fio até o losango
            {"..........#", "........##.", ".......#...", "......#....", ".....#.....", "....+#+....", "....###....", "####+#+....", "...........", "...........", "..........."},
            {"...........", "...#####...", "..#######..", "..#######..", "...#####...", "...........", "....+.+....", "....+.+....", "...........", ".#########.", "..........."},
            {"...........", "........#..", ".......###.", "......#####", "##.##..###.", "........#..", "...........", "+++++++++..", "...........", "...........", "..........."},
            // Orun: brasa, raiz, vapor
            {".....#.....", "....##.....", "....###....", "...####....", "...##.##...", "..##+.##...", "..##++.##..", "..##+++##..", "...##+##...", "....###....", "..........."},
            {"#.........#", ".#...#...#.", ".##..#..##.", "..##.#.##..", "...#####...", "....###....", ".....##....", "....##.....", "...##......", "..##.......", "+++++++++++"},
            {"..##...##..", ".#..#.#..#.", "....#....#.", "...#....#..", "..#....#...", "..#....#...", "...#....#..", "....#....#.", "...........", "###########", "..........."},
            // Nhar: garra, placa, muda
            {"#...#...#..", "##..##..##.", ".##..##..##", ".##..##..##", ".##..##..##", ".##..##..##", "##..##..##.", "#...#...#..", "...........", "+++++++++++", "..........."},
            {".#########.", ".#+++++++#.", ".#+#####+#.", ".#+#####+#.", ".#+#####+#.", ".#++###++#.", "..#++#++#..", "...#+++#...", "....#+#....", ".....#.....", "..........."},
            {"#.........#", "##..###..##", ".##.###.##.", "..#######..", "..##+#+##..", "..#######..", "...##+##...", "...#####...", "....###....", ".....#.....", "..........."},
    };

    /**
     * As 36 técnicas das trilhas (0.10.6), em traços numa grade de 11: "x0y0x1y1" é uma linha (a = 10), "oxyr" um círculo, ".xy" um ponto;
     * '~' na frente deixa o traço a meia luz.
     */
    private static final String[][] LINES = {
            {"o222 2429 ~o822 ~8489 4565", "~0aaa 0747 4755 5599 ~0535", "5a50 5012 5092 ~5525 ~5585 ~5828", "5054 o552 5759 ~1a9a 5937 5977", "2a18 1815 1532 3262 6283 .83 ~8a88 ~7a9a", "3070 70a5 a57a 7a3a 3a05 0530 .55 ~5058", "0a0a 5055 555a ~5095 5599 9969 9996", "o233 o871 ~2585 ~5055 0a4a 6aaa", "0a02 aaa2 0535 75a5 ~3575 4466 6644", "5019 5091 1999 5059 ~3558 ~7558", "2042 4220 6283 8362 ~1555 ~0a4a 4a68 68aa ~5557", "5055 1335 9375 2a55 8a55 .50 .13 .93 .2a .8a ~1393"},
            {"5a25 8a55 ~0414 1434 3454 .54 .a3 5a8a", "0a90 1ba0 ~1494 ~3676 a090", "5a54 5421 5481 ~2a5a ~5a8a o512", "2028 8088 2080 2858 5a28 5a88 ~5059", "5057 o572 ~1a9a ~2027 ~8087", "1a1a 7a72 6393 ~0525 ~1747 ~0343 7a9a", "0a9a 0818 ~3888 1816 3835 5854 7877 ~9896", "1a30 7a90 ~3846 ~5866 ~4244 ~6264", "o554 o552 5551 ~1a9a .55", "o553 5051 595a 0515 95a5 2131 8171 2939 8979", "1a13 5a50 9a93 1331 5031 5071 9371 ~0a9a", "0a28 2844 4473 7393 93a5 a586 ~0a9a ~6386 .a3"},
            {"0939 3995 1050 ~2060 5095 ~3a7a", "0990 1890 ~0a81 ~2990 4657", "1050 3070 0444 4474 2868 ~1a5a 74a4", "2029 2050 5057 ~7080 ~807a ~5a7a", "0a93 0890 ~0686 9390 9069 ~a393", "2025 8085 0a4a 6a9a 2528 8588 1535 7595", "0525 2542 4268 6883 83a3 ~0818 ~88a8", "1015 1545 9095 9565 ~4565 4a48 6a68 ~3a7a", "0040 ~6090 4048 6068 1a4a 6a9a 3757", "0054 a054 5458 1335 9375 ~2a5a ~5a8a .58", "1013 1318 1859 5998 9893 9390 1090 ~5059 ~1595", "0020 2044 a080 8064 4464 4a47 6a67 2447 8467 ~5a57"}
    };
    private static final byte[][][] GRID = new byte[LINES.length * 12][][];

    private static byte[][] grid(int p, int i) {
        int at = p * 12 + i;
        if (GRID[at] != null) return GRID[at];
        byte[][] out = new byte[11][11];
        for (String t : LINES[p][i].split(" ")) {
            byte v = 2;
            if (t.charAt(0) == '~') { v = 1; t = t.substring(1); }
            if (t.charAt(0) == '.') dot(out, n(t, 1), n(t, 2), v);
            else if (t.charAt(0) == 'o') for (int a = 0; a < 40; a++) dot(out, n(t, 1) + Math.cos(a * Math.PI / 20) * n(t, 3), n(t, 2) + Math.sin(a * Math.PI / 20) * n(t, 3), v);
            else { int x = n(t, 0), y = n(t, 1), u = n(t, 2), w = n(t, 3), len = Math.max(1, Math.max(Math.abs(u - x), Math.abs(w - y))); for (int j = 0; j <= len; j++) dot(out, x + (u - x) * j / (double) len, y + (w - y) * j / (double) len, v); }
        }
        return GRID[at] = out;
    }
    private static int n(String t, int i) { return Character.digit(t.charAt(i), 16); }
    private static void dot(byte[][] g, double x, double y, byte v) { int i = (int) Math.round(x), j = (int) Math.round(y); if (i >= 0 && j >= 0 && i < 11 && j < 11 && g[j][i] < v) g[j][i] = v; }

    /** Sinal da habilidade {@code k} (0 a 14), centrado. */
    public static void draw(GuiGraphics g, Power p, int k, int cx, int cy, int rgb, float alpha) {
        if (p == Power.NENHUMA) { // sem Manifestação: um traço
            g.fill(cx - 4, cy, cx + 5, cy + 1, (int) (alpha * 255) << 24 | rgb);
            return;
        }
        int full = (int) (alpha * 255) << 24 | rgb, half = (int) (alpha * 130) << 24 | rgb;
        if (k >= 3) {
            byte[][] m = grid(p.ordinal() - 1, k - 3);
            for (int y = 0; y < 11; y++) for (int x = 0; x < 11; ) {
                int from = x;
                byte c = m[y][x];
                while (x < 11 && m[y][x] == c) x++;
                if (c != 0) g.fill(cx - 5 + from, cy - 5 + y, cx - 5 + x, cy - 4 + y, c == 2 ? full : half);
            }
            return;
        }
        String[] art = ART[(p.ordinal() - 1) * 3 + k];
        for (int y = 0; y < art.length; y++) for (int x = 0; x < art[y].length(); ) {
            char c = art[y].charAt(x);
            int from = x;
            while (x < art[y].length() && art[y].charAt(x) == c) x++;
            if (c != '.') g.fill(cx - 5 + from, cy - 5 + y, cx - 5 + x, cy - 4 + y, c == '#' ? full : half);
        }
    }

    /** Emblema do poder: a primeira habilidade para Aethr e Orun, a muda para Nhar. */
    public static void emblem(GuiGraphics g, Power p, int cx, int cy, float alpha) { draw(g, p, p == Power.NHAR ? 2 : 0, cx, cy, tint(p), alpha); }
}
