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

    /** Sinal da habilidade {@code k} (0 a 2), centrado. */
    public static void draw(GuiGraphics g, Power p, int k, int cx, int cy, int rgb, float alpha) {
        if (p == Power.NENHUMA) { // sem Manifestação: um traço
            g.fill(cx - 4, cy, cx + 5, cy + 1, (int) (alpha * 255) << 24 | rgb);
            return;
        }
        String[] art = ART[(p.ordinal() - 1) * 3 + k];
        int full = (int) (alpha * 255) << 24 | rgb, half = (int) (alpha * 130) << 24 | rgb;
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
