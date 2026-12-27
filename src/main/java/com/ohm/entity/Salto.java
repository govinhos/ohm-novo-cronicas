package com.ohm.entity;

import com.ohm.combat.Cue;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** O corpo de um chefe que salta ou cava até um ponto (0.10.27): onde ele cabe, e o passo de cada tick. Dano, sinal e som são de quem salta. */
final class Salto {
    /** Quando ele vem por baixo, a terra cede estes ticks antes, e o lugar não muda mais: dá para sair correndo ({@link Fuga}). */
    static final int EMERGE = 26;

    private Salto() {}

    /** Ponto de queda na direção pedida, até onde o corpo passa inteiro. */
    static Vec3 land(Mob self, Vec3 goal, double most, double[] heights) {
        Vec3 to = goal.subtract(self.position()).multiply(1, 0, 1);
        double d = Math.min(to.length(), most);
        if (d < 0.5) return self.position();
        Vec3 dir = to.normalize();
        double half = self.getBbWidth() / 2, free = Cue.lane(self.level(), self, self.position(), dir, d + half, half - 0.2, heights) - half;
        Vec3 at = self.position().add(dir.scale(Math.max(0, Math.min(d, free))));
        // 0.10.28: quem salta de cima de uma mureta cai no chão, não na altura dela.
        for (int i = 0; i < 6 && self.onGround() && self.level().noCollision(self, self.getBoundingBox().move(at.subtract(self.position())).move(0, -0.5, 0)); i++) at = at.add(0, -0.5, 0);
        return at;
    }

    /** @param lift altura do arco; 0 anda por baixo da terra @param t tick do voo, de 1 a {@code n} @return verdadeiro no tick da queda */
    static boolean step(Mob self, Vec3 land, double lift, int t, int n) {
        Vec3 to = land.subtract(self.position());
        int left = Math.max(1, n - t + 1);
        double dy = lift <= 0 ? self.getDeltaMovement().y : arc(lift, t / (double) n) - arc(lift, (t - 1) / (double) n) - level(self.getY() - land.y - arc(lift, (t - 1) / (double) n), left);
        self.setDeltaMovement(to.x / left, t >= n ? Math.min(-0.4, dy) : dy, to.z / left);
        return t >= n;
    }

    /** Diferença de altura entre a saída e a queda, vencida aos poucos; meio bloco ou menos é só o passo do jogo. */
    private static double level(double off, int left) { return Math.abs(off) <= 0.5 && left > 1 ? 0 : off / left; }

    private static double arc(double h, double u) { return 4 * h * u * (1 - u); }
}
