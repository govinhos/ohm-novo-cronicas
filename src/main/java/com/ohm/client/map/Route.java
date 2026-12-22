package com.ohm.client.map;

import com.ohm.campaign.Layout;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.PriorityQueue;

/**
 * Caminho a pé até o objetivo (0.9.1), sobre o terreno já conhecido: dá a volta em paredes, muros, cercas e na água e entra
 * pela porta ou pela porteira. Prefere a rua. O que ainda não foi visto custa mais, mas não impede; quando aquele trecho
 * carrega, o caminho se corrige.
 */
final class Route {
    private static final int LIMIT = 24000;
    private static final float[] cost = new float[MapData.W * MapData.H];
    private static final int[] from = new int[MapData.W * MapData.H];

    /** Pontos do caminho (células), do jogador ao destino. Vazio: sem caminho conhecido. */
    int[] cells = {};
    private Vec3 to;
    private int made = -1000, rev;

    private record Open(int cell, float f) {}

    /** Refaz só quando precisa: destino novo, jogador fora do caminho ou terreno mais conhecido (no máximo a cada 2 s). */
    void update(Vec3 me, Vec3 goal, int now) {
        if (goal == null) { cells = new int[0]; to = null; return; }
        boolean moved = to == null || to.distanceToSqr(goal) > 1;
        if (!moved && now - made < 40) return;
        if (!moved && cells.length > 0 && rev == MapData.revision && near(me) < 5) return;
        to = goal;
        made = now;
        rev = MapData.revision;
        find(me, goal);
    }

    private double near(Vec3 me) {
        double best = 1e9;
        for (int c : cells) best = Math.min(best, Math.hypot(x(c) - me.x, z(c) - me.z));
        return best;
    }

    static double x(int c) { return MapData.X0 + c % MapData.W + 0.5; }
    static double z(int c) { return MapData.Z0 + c / MapData.W + 0.5; }

    /** Célula de partida ou chegada: a própria ou a vizinha aberta mais próxima (baú, balcão, montado sobre a cerca). */
    private static int snap(Vec3 p, int r) {
        int bx = Mth.floor(p.x), bz = Mth.floor(p.z), best = -1;
        double d = 1e9;
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            int c = MapData.cell(bx + dx, bz + dz);
            if (c < 0 || MapData.walk(c) == MapData.CLOSED) continue;
            double k = dx * dx + dz * dz;
            if (MapData.walk(c) != MapData.UNKNOWN) k += 4 * Math.max(0, Math.abs(MapData.walk(c) + Layout.GROUND - p.y) - 1.2);
            if (k < d) { d = k; best = c; }
        }
        return best;
    }

    private void find(Vec3 me, Vec3 goal) {
        int a = snap(me, 2), b = snap(goal, 2);
        cells = new int[0];
        if (a < 0 || b < 0) return;
        Arrays.fill(cost, Float.MAX_VALUE);
        PriorityQueue<Open> open = new PriorityQueue<>((p, q) -> Float.compare(p.f, q.f));
        cost[a] = 0;
        from[a] = a;
        open.add(new Open(a, 0));
        int bx = b % MapData.W, bz = b / MapData.W, seen = 0;
        while (!open.isEmpty() && seen++ < LIMIT) {
            Open o = open.poll();
            int c = o.cell, cx = c % MapData.W, cz = c / MapData.W;
            if (c == b) { trace(a, b); return; }
            if (o.f > cost[c] + guess(cx, cz, bx, bz) + 0.01f) continue; // entrada velha
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                int nx = cx + dx, nz = cz + dz;
                if (nx < 0 || nz < 0 || nx >= MapData.W || nz >= MapData.H) continue;
                int n = nz * MapData.W + nx;
                if (!step(c, n)) continue;
                if (dx != 0 && dz != 0 && !(step(c, cz * MapData.W + nx) && step(c, nz * MapData.W + cx))) continue; // não corta quina
                float k = (dx != 0 && dz != 0 ? 1.41f : 1f) * (MapData.walk(n) == MapData.UNKNOWN ? 2.2f : MapData.road(n) ? 0.8f : 1.1f);
                float g = cost[c] + k;
                if (g >= cost[n] - 1e-4f) continue;
                cost[n] = g;
                from[n] = c;
                open.add(new Open(n, g + guess(nx, nz, bx, bz)));
            }
        }
    }

    private static float guess(int x, int z, int bx, int bz) { return (float) Math.hypot(x - bx, z - bz); }

    private static boolean step(int a, int b) {
        byte p = MapData.walk(a), q = MapData.walk(b);
        if (q == MapData.CLOSED) return false;
        if (p == MapData.UNKNOWN || q == MapData.UNKNOWN || p == MapData.CLOSED) return true;
        return q - p <= 1 && p - q <= 3;
    }

    private void trace(int a, int b) {
        int n = 1;
        for (int c = b; c != a; c = from[c]) n++;
        int[] out = new int[n];
        for (int c = b, i = n - 1; ; c = from[c], i--) { out[i] = c; if (c == a) break; }
        cells = out;
    }

    /** Ponto para onde a seta aponta: adiante no caminho; sem caminho, o próprio destino. */
    Vec3 ahead(Vec3 me, double dist) {
        if (cells.length == 0 || to == null) return to;
        int best = 0;
        double d = 1e9;
        for (int i = 0; i < cells.length; i++) {
            double k = Math.hypot(x(cells[i]) - me.x, z(cells[i]) - me.z);
            if (k < d) { d = k; best = i; }
        }
        double run = 0;
        for (int i = best + 1; i < cells.length; i++) {
            run += Math.hypot(x(cells[i]) - x(cells[i - 1]), z(cells[i]) - z(cells[i - 1]));
            if (run >= dist) return new Vec3(x(cells[i]), to.y, z(cells[i]));
        }
        return to;
    }

    /** Distância a pé que falta; sem caminho, a reta. */
    double left(Vec3 me) {
        if (to == null) return 0;
        double line = Math.hypot(to.x - me.x, to.z - me.z);
        if (cells.length == 0) return line;
        int best = 0;
        double d = 1e9, run = 0;
        for (int i = 0; i < cells.length; i++) {
            double k = Math.hypot(x(cells[i]) - me.x, z(cells[i]) - me.z);
            if (k < d) { d = k; best = i; }
        }
        for (int i = best + 1; i < cells.length; i++) run += Math.hypot(x(cells[i]) - x(cells[i - 1]), z(cells[i]) - z(cells[i - 1]));
        return Math.max(line, run);
    }
}
