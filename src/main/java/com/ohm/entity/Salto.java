package com.ohm.entity;

import com.ohm.combat.Cue;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** O corpo de um chefe que salta ou cava até um ponto (0.10.27): onde ele cabe, e o passo de cada tick. Dano, sinal e som são de quem salta. */
final class Salto {
    /** Quando ele vem por baixo, a terra cede estes ticks antes. */
    static final int EMERGE = 13;

    private Salto() {}

    /** Ponto de queda na direção pedida, até onde o corpo passa inteiro. */
    static Vec3 land(Mob self, Vec3 goal, double most, double[] heights) {
        Vec3 to = goal.subtract(self.position()).multiply(1, 0, 1);
        double d = Math.min(to.length(), most);
        if (d < 0.5) return self.position();
        Vec3 dir = to.normalize();
        double half = self.getBbWidth() / 2, free = Cue.lane(self.level(), self, self.position(), dir, d + half, half - 0.2, heights) - half;
        return self.position().add(dir.scale(Math.max(0, Math.min(d, free))));
    }

    /** @param lift altura do arco; 0 anda por baixo da terra @param t tick do voo, de 1 a {@code n} @return verdadeiro no tick da queda */
    static boolean step(Mob self, Vec3 land, double lift, int t, int n) {
        Vec3 to = land.subtract(self.position());
        int left = Math.max(1, n - t + 1);
        double dy = lift <= 0 ? self.getDeltaMovement().y : arc(lift, t / (double) n) - arc(lift, (t - 1) / (double) n);
        self.setDeltaMovement(to.x / left, t >= n ? Math.min(-0.4, dy) : dy, to.z / left);
        return t >= n;
    }

    private static double arc(double h, double u) { return 4 * h * u * (1 - u); }
}
