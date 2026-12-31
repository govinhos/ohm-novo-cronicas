package com.ohm.client.ui;

import com.ohm.combat.Powers.Power;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Sinais das Manifestações em traço (0.10.5), os mesmos na HUD, na Arena e na ficha: um por habilidade e um para cada poder. A forma
 * diz qual é; a cor só acompanha.
 */
public final class PowerMark {
    private static final int[] TINT = {0xB4B8BE, 0xB79AF0, 0xE08A5E, 0xD8C8A4, 0x9FB8A6};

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
    /** As de 0.10.7 (k 15 em diante), no mesmo traço: Aethr, Orun, Nhar e Avesso. */
    private static final String[][] NOVA = {
            {"o554 5552 5574 ~1a9a .55", "0131 3134 3404 0401 6696 9699 9969 6966 ~3466", "5057 3557 7557 1a9a ~0424 ~84a4 .5a", "0a28 2847 4767 6788 88aa .24 .53 .84 ~2426 ~5355 ~8486", "7063 6347 4730 ~5a5a ~8276 ~2438 .18 .92 .27 .83", "o552 ~o554 0525 85a5 .55 .54 .56 .45 .65", "0aaa 0a55 aa55 0055 a055 00a0 .57 ~3777", "5a5a 2050 5080 5055 ~0aaa 2832 .28 .82 5a28 5a82"},
            {"o223 o883 ~4466 5a5a ~5075", "5031 3134 3416 1618 183a 3a7a 7a98 9896 9674 7450 ~5558", "0737 3745 4574 7492 92a4 ~0a2a ~4a6a ~8aaa .a6", "0a4a 6aaa 4a51 516a 1a35 8a75 ~5155", "0373 7382 8271 0696 96a5 a594 ~0959", "0555 5538 5532 55a5 ~72a5 ~78a5 .01 .09", "5050 505a 0752 ~0357 1218 9298 0535 75a5", "0a1a 1a28 2838 384a 4a5a 5a67 6777 778a 8aaa .24 .53 .84 ~0a9a", "0a0a 3031 3a30 3070 707a 7a3a ~3575 4043 4346 6066 6658", "5a50 5032 5072 1a14 9a94 1405 1425 9485 94a5", "0333 3352 5263 63a3 0888 .45 .65 .15 ~0686 .a5", "o554 5010 1030 .5a a0a5 a5a3 ~5555 0550 5a55"},
            {"5a55 5531 3110 5571 71a0 5523 2302 5583 83a2", "2028 2a22 1141 1444 1747 7a77 ~6060 6191 6494 6797 9197", "0a4a 4a66 6694 94a1 a171 7142 4216 160a .73 ~2666", "o222 1417 3437 o822 7477 9497 ~o512 4447 6467 0aaa", "1016 1639 4047 476a 7078 789a a0a5 ~0a4a", "5559 5520 5580 5502 55a2 5508 55a8 .20 .80 .02 .a2 .08 .a8", "5007 50a7 075a a75a ~5255 ~3858 ~7858 5552", "1319 1535 3539 5159 5373 7379 9395 9599 ~0aaa .12 .50 .92", "2024 80a4 2446 8466 4666 465a 665a ~5a5a .47 .67 0033 a077"},
            {"1090 9099 0a99 ~1393 2582 2285 3a0a", "0333 3363 5a55 1080 8088 ~2868 3575 ~2b7b", "2090 909a 9a5a 5a28 2820 ~4070 ~4373 0a5a 5a38", "1050 5050 1015 1555 5550 65a5 6a65 6aaa aaa5 .82 .28", "0523 2383 83a5 a587 8727 2705 o552 .55", "o555 3377 7733 ~5052 ~585a", "1191 9199 9919 1911 5113 ~5599 1157 5791", "0a0a 1050 5057 5710 a0a0 9a6a 6a63 639a ~1099", "1a1a 2a90 909a 9a2a 5043 4346 4656 5663 6350", "2a20 208a 8a2a 5055 3575 5558 ~2099"},
    };
    private static final byte[][][] GRID = new byte[4 * 24][][];

    private static byte[][] grid(int p, int i) {
        int at = p * 24 + i;
        if (GRID[at] != null) return GRID[at];
        byte[][] out = new byte[11][11];
        for (String t : (i < 12 ? LINES[p][i] : NOVA[p][Math.min(i - 12, NOVA[p].length - 1)]).split(" ")) {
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

    /** Sinal da habilidade {@code k}, centrado. */
    public static void draw(GuiGraphics g, Power p, int k, int cx, int cy, int rgb, float alpha) {
        if (p == Power.NENHUMA) { // sem Manifestação: um traço
            g.fill(cx - 4, cy, cx + 5, cy + 1, (int) (alpha * 255) << 24 | rgb);
            return;
        }
        int full = (int) (alpha * 255) << 24 | rgb, half = (int) (alpha * 130) << 24 | rgb;
        if (k >= 3) {
            byte[][] m = grid(p.ordinal() - 1, p == Power.AVESSO ? Math.max(12, k - 3) : k - 3); // o Avesso só tem as de 15 em diante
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

    /** Habilidades com ícone pintado ({@code tools/gen_poderes.py}, 0.10.44), por poder. As outras seguem no traço. */
    private static final java.util.List<java.util.Set<Integer>> PAINTED = java.util.List.of(java.util.Set.of(), java.util.Set.of(20, 21, 19, 22, 17, 2, 15, 0, 4, 10, 7, 16, 13, 14, 12),
            java.util.Set.of(16, 17, 18, 19, 26), java.util.Set.of(20, 19, 3, 22, 17, 21, 2, 7, 0, 15, 16, 9, 18, 23, 12), java.util.Set.of());

    /**
     * Ícone da habilidade, centrado, com {@code size} de lado: a cena pintada ou, sem ela, o traço ampliado na cor {@code rgb}.
     * @param light 1 aceso; menos, apagado (não pode usar agora, ou ainda fechada)
     */
    public static void icon(GuiGraphics g, Power p, int k, float cx, float cy, float size, int rgb, float light) {
        boolean art = PAINTED.get(p.ordinal()).contains(k) || com.ohm.progress.Caminho.passive(k); // as passivas são todas pintadas
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        if (art) {
            g.pose().scale(size / 64f, size / 64f, 1);
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
            g.setColor(light, light, light, 1);
            g.blit(com.ohm.OhmMod.id("textures/gui/poder/" + p.id() + "_" + k + ".png"), -32, -32, 64, 64, 0f, 0f, 64, 64, 64, 64);
            g.setColor(1, 1, 1, 1);
        } else {
            g.pose().scale(size / 13f, size / 13f, 1);
            g.pose().translate(-0.5f, -0.5f, 0);
            draw(g, p, k, 0, 0, rgb, light);
        }
        g.pose().popPose();
    }

    /** Emblema do poder: a primeira habilidade para Aethr e Orun, a muda para Nhar, a folha riscada para o Avesso. */
    public static void emblem(GuiGraphics g, Power p, int cx, int cy, float alpha) { draw(g, p, p == Power.NHAR ? 2 : p == Power.AVESSO ? 15 : 0, cx, cy, tint(p), alpha); }
}
