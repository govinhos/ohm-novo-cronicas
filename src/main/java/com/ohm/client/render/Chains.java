package com.ohm.client.render;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

/**
 * 0.10.26: a corrente que liga o corpo do Badalo ao sino solto. Quem sabe as pontas é o modelo, depois da pose; quem desenha é {@link Telegraph}, no mesmo quadro.
 */
final class Chains {
    private static final int IRON = 0x4A4038, EDGE = 0x1A1512, LIGHT = 0x9A7B4E;
    private record Link(Vec3 a, Vec3 b, long at) {}
    private static final Map<Integer, Link> held = new HashMap<>();

    private Chains() {}

    static void hold(int id, Vec3 a, Vec3 b) { held.put(id, new Link(a, b, System.nanoTime())); }
    static void drop(int id) { held.remove(id); }
    static void clear() { held.clear(); }
    static boolean any() { return !held.isEmpty(); }

    static void draw(Telegraph.Pen pen) {
        long now = System.nanoTime();
        held.values().removeIf(l -> now - l.at > 250_000_000L); // ele saiu da tela ou morreu
        for (Link l : held.values()) {
            double len = l.a.distanceTo(l.b), sag = Math.max(0, 1.2 - len * 0.05);
            int n = Mth.clamp((int) (len / 0.55), 4, 40);
            Vec3 prev = l.a;
            for (int i = 1; i <= n; i++) { // elos que alternam a largura: lê-se corrente, não corda
                double u = i / (double) n;
                Vec3 p = l.a.lerp(l.b, u).add(0, -sag * Math.sin(u * Math.PI), 0);
                double w = i % 2 == 0 ? 0.17 : 0.09;
                pen.tube(prev, p, w * 1.35, w * 1.35, EDGE, 0.95f, -0.01);
                pen.tube(prev, p, w, w, i % 2 == 0 ? IRON : LIGHT, 1, 0.01);
                prev = p;
            }
        }
    }
}
