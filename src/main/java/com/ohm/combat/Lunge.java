package com.ohm.combat;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * 0.10.3 (doc 025 §4): o bote de todo golpe azul. A criatura acompanha o alvo durante o preparo, trava a direção no aviso
 * final e avança em linha reta até ficar ao alcance, para no alvo ou na parede e fere no fim do preparo, no mesmo tick de
 * sempre. Quem só anda de lado ou segura a guarda é alcançado; quem sai do alcance desenhado no chão, não.
 */
public final class Lunge {
    /** Ticks antes do contato em que a direção trava e o corpo parte. Cabe na janela do aparo. */
    public static final int LOCK = 4;

    private Lunge() {}

    /** Quanto o corpo ainda pode avançar neste instante do golpe: o servidor anda isto, o chão mostra isto. */
    public static double rest(float age, float contact, double max) { return max * Mth.clamp((contact - age) / LOCK, 0, 1); }

    /** A direção já não muda. */
    public static boolean locked(float age, float contact) { return age >= contact - LOCK; }

    /**
     * Um tick do bote, no servidor.
     * @param left ticks até o contato
     * @param max  avanço máximo em blocos
     * @param near distância entre centros em que ela já parou
     * @return a direção está travada: quem chama não gira mais o corpo
     */
    public static boolean step(Mob m, LivingEntity prey, int left, double max, double near) {
        if (left > LOCK) return false;
        if (left == LOCK) {
            float yaw = Cue.netYaw(m.getYRot()); // o mesmo giro que o cliente recebe
            m.setYRot(yaw);
            m.yBodyRot = m.yHeadRot = yaw;
        }
        m.getNavigation().stop();
        double go = 0;
        if (left > 0 && prey != null) {
            Vec3 dir = Cue.dir(m.getYRot()), to = prey.position().subtract(m.position());
            double gap = to.dot(dir) - near, body = m.getBbWidth() / 2;
            go = Mth.clamp(gap, 0, max / LOCK);
            if (go > 0) go = Mth.clamp(Cue.lane(m.level(), m, m.position(), dir, go + body + 0.1, body * 0.6) - body - 0.1, 0, go);
            m.setDeltaMovement(dir.x * go, m.getDeltaMovement().y, dir.z * go);
            // 0.10.4: o pé de apoio empurra o chão a cada passo do bote; parada na parede ou no alvo, não há poeira.
            if (go > 0.05 && m.onGround() && m.level() instanceof net.minecraft.server.level.ServerLevel sl) {
                var ground = m.getBlockStateOn();
                Vec3 foot = m.position().add(dir.scale(-body)).add(new Vec3(-dir.z, 0, dir.x).scale((left % 2 == 0 ? 0.6 : -0.6) * body));
                if (!ground.isAir()) sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, ground),
                        foot.x, m.getY() + 0.1, foot.z, 8, 0.15, 0.05, 0.15, 0.1);
                if (left == LOCK) m.playSound(ground.getSoundType(m.level(), m.blockPosition().below(), m).getStepSound(), 1.2f, 0.6f);
            }
        } else m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
        return true;
    }

    /** Contato que chega depois do primeiro tick ativo: a janela do aparo anda junto com ele. */
    public static int late(int activeTick) { return Math.max(0, activeTick - 1); }
}
