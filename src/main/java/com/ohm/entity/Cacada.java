package com.ohm.entity;

import com.ohm.combat.Cue;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * O que um chefe percebe de quem o caça (0.10.27): para onde a pessoa anda, se ela luta de longe e se está batendo sem parar. Não escolhe golpe nem fere; responde
 * perguntas de {@link Colosso} e {@link Devorador}, para os dois punirem do mesmo jeito qualquer arma ou poder.
 */
final class Cacada {
    /** De quantos blocos em diante, contados da borda do corpo, um golpe do jogador vale como tiro de longe. */
    static final double AFAR = 7.5;
    private static final int PATIENCE = 45, WINDOW = 70;
    static final int FURY = 5;

    private UUID who;
    private Vec3 last, pace = Vec3.ZERO;
    private int far, shots, blows, calm = 999, wary;
    /** Avanço ou desvio em curso. */
    private int dash;
    private Vec3 way = Vec3.ZERO;
    private double speed;

    void follow(LivingEntity self, ServerPlayer p) {
        if (++calm > WINDOW) shots = blows = 0;
        if (wary > 0) wary--;
        if (p == null) { who = null; far = 0; return; }
        Vec3 at = p.position();
        if (!p.getUUID().equals(who) || last == null || at.distanceToSqr(last) > 16) { who = p.getUUID(); pace = Vec3.ZERO; }
        else pace = pace.lerp(at.subtract(last).multiply(1, 0, 1), 0.35);
        last = at;
        far = self.distanceTo(p) - self.getBbWidth() / 2 > AFAR ? far + 1 : Math.max(0, far - 3);
    }

    /** Onde a pessoa estará daqui a alguns ticks, no máximo seis blocos adiante. */
    Vec3 ahead(ServerPlayer p, double ticks) {
        Vec3 d = p.getUUID().equals(who) ? pace.scale(ticks) : Vec3.ZERO;
        return p.position().add(d.length() > 6 ? d.normalize().scale(6) : d);
    }

    void struck(double distance) {
        calm = 0;
        if (distance > AFAR) shots++; else blows++;
    }

    /** Alguém o fere de longe, ou fica longe tempo demais. */
    boolean hunted() { return shots >= 2 || far >= PATIENCE; }
    /** Alguém bate de perto sem parar. */
    boolean pressed() { return pressed(FURY); }
    boolean pressed(int fury) { return blows >= fury; }
    void answered() { far = shots = blows = 0; }

    // ------------------------------------------------------------------ passo rápido
    boolean dashing() { return dash > 0; }

    /** Começa um passo rápido, se o corpo couber no caminho inteiro. */
    boolean dash(Mob self, Vec3 dir, double blocks, int ticks, double[] heights) {
        Vec3 d = dir.multiply(1, 0, 1);
        if (d.lengthSqr() < 1e-4) return false;
        d = d.normalize();
        if (Cue.lane(self.level(), self, self.position(), d, blocks + 1, self.getBbWidth() / 2 - 0.1, heights) < blocks + self.getBbWidth() / 2 - 0.4) return false;
        Vec3 end = self.position().add(d.scale(blocks));
        if (self.level().noCollision(self, self.getBoundingBox().move(end.subtract(self.position())).move(0, -1.2, 0).deflate(0.3, 0, 0.3))) return false; // sem chão do outro lado
        dash = ticks;
        way = d;
        speed = blocks / ticks;
        self.getNavigation().stop();
        return true;
    }

    /** Um tick do passo. Perde força no fim, então o corpo assenta em vez de parar seco. */
    void step(Mob self) {
        dash--;
        double v = speed * (dash < 2 ? 0.6 : 1.15);
        self.setDeltaMovement(way.x * v, self.getDeltaMovement().y, way.z * v);
        if (self.horizontalCollision) dash = 0;
    }

    /** Flecha ou magia a caminho: para que lado sair, ou nulo. Só percebe uma a cada poucos segundos. */
    Vec3 incoming(Mob self) {
        if (wary > 0) return null;
        Vec3 c = self.position().add(0, self.getBbHeight() / 2, 0);
        for (Projectile q : self.level().getEntitiesOfClass(Projectile.class, self.getBoundingBox().inflate(9))) {
            if (!(q.getOwner() instanceof ServerPlayer)) continue;
            Vec3 v = q.getDeltaMovement().multiply(1, 0, 1), to = c.subtract(q.position()).multiply(1, 0, 1);
            if (v.lengthSqr() < 0.05 || v.normalize().dot(to.normalize()) < 0.85) continue;
            wary = 60 + Mth.floor(self.getRandom().nextFloat() * 40);
            double s = self.getRandom().nextBoolean() ? 1 : -1;
            return new Vec3(-v.z * s, 0, v.x * s).normalize();
        }
        return null;
    }
}
