package com.ohm.entity;

import com.ohm.creature.Creatures;
import com.ohm.creature.Species;
import com.ohm.registry.OhmSounds;
import com.ohm.yard.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Quebra-Rodas (orientações 021 e 024): senhor do açude de Merrow, com quase dez blocos até o alto da roda. A casca segura
 * quase todo dano. A luta se vence fazendo-o errar: ele corre de lado e bate no que houver no caminho. Contra uma comporta
 * a água o vira e o eixo fica à mostra; contra pedra comum a abertura é curta. A roda solta vai e volta pela mesma faixa,
 * e na segunda metade a cheia cobre o chão, menos as pedras altas.
 */
public class QuebraRodas extends Colosso {
    public static final int CLAW = 1, WHEEL = 2, EBB = 3, REBOUND = 4, RAM = 5, FLOOD = 6;
    private static final float S = 2f;
    /** Abertura em ticks: comporta e pedra. */
    private static final int DRENCHED = 124, DAZED = 48;
    /** Percurso da roda solta, em ticks do contato: chega ao fim, espera girando e volta. */
    private static final int OUT = 10, TURN = 14, BACK = 25;
    private static final Way[] WAYS = {null, new Way(0, 5.2, 50, 2, 0.8, 1), new Way(5, 15, 1.4, 9, 1.3, 1), new Way(0, 10, 50, 8, 1.1, 1), new Way(0, 6.2, 55, 2, 0.8, 0),
            new Way(0, 22, 2.3, 10, 1.7, 1).rush(0.72), new Way(0, 18, 0, 6, 0.9, 2).flood()};
    private double free;

    public QuebraRodas(EntityType<? extends QuebraRodas> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 168).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override public Species species() { return Creatures.of(Creatures.WHEEL); }
    @Override protected Way way(int a) { return WAYS[a]; }
    @Override protected int follow(int a) { return a == CLAW && late() ? REBOUND : NONE; }
    @Override protected int favourite() { return RAM; }
    @Override protected float turnRate() { return 6; }
    @Override public float size() { return S; }
    @Override public double[] figure() { return new double[] {5.4 * S, 4.8 * S}; }
    @Override public double[] jaw() { return new double[] {1.7 * S, 2.3 * S, 1.0}; }
    @Override public double[] back() { return new double[] {2.4 * S, 1.7 * S}; }
    @Override protected ParticleOptions debris() { return ParticleTypes.SPLASH; }
    @Override protected SoundEvent warning(int a) { return a == RAM ? SoundEvents.RAVAGER_ROAR : a == WHEEL || a == EBB || a == FLOOD ? OhmSounds.AXLE_CREAK.get() : OhmSounds.CRAWLER_CRACK.get(); }
    @Override protected SoundEvent impact(int a) { return a == WHEEL ? OhmSounds.WOOD_IMPACT.get() : a == EBB || a == FLOOD ? SoundEvents.PLAYER_SPLASH_HIGH_SPEED : OhmSounds.CLAW_WHOOSH.get(); }

    @Override
    protected float taken(double front) {
        if (exposed()) return span() >= DRENCHED ? 1.9f : 1.5f;
        playSound(SoundEvents.SHIELD_BLOCK, 1.2f, 0.5f);
        teach(0, "ohm.luta.roda.casca");
        return 0.35f;
    }

    /** Bateu na comporta: a água o vira. Em pedra comum ele só fica tonto, e a luta segue possível em qualquer sala. */
    @Override
    protected void crash(int attack) {
        boolean gate = level() instanceof ServerLevel sl && Arena.sluice(sl, this);
        playSound(OhmSounds.WOOD_IMPACT.get(), 2.6f, 0.6f);
        playSound(OhmSounds.GROUND_SLAM.get(), 2.6f, 0.7f);
        if (gate) {
            playSound(OhmSounds.AXLE_SNAP.get(), 2.5f, 0.7f);
            tell("ohm.luta.roda.comporta");
        } else teach(1, "ohm.luta.roda.pedra");
        open(gate ? DRENCHED : DAZED);
    }

    /** A roda anda pela faixa e volta: fere na ida e outra vez na volta. */
    @Override
    protected void contact(int attack) {
        if (attack != WHEEL || !(level() instanceof ServerLevel sl)) { super.contact(attack); return; }
        if (stateTime == 1) free = laneFree(sl, attack);
        if (stateTime == TURN) met.clear();
        double now = along(stateTime), was = along(stateTime - 1);
        if (stateTime <= BACK) lane(sl, attack, Math.min(now, was) - 0.9, Math.max(now, was) + 0.9);
        if (stateTime % 3 == 0) playSound(OhmSounds.WOOD_IMPACT.get(), 1.4f, 0.7f);
    }

    private double along(int t) {
        double r = species().reach(WHEEL);
        return Math.min(free, t <= OUT ? r * t / OUT : t <= TURN ? r : r * Math.max(0, BACK - t) / (BACK - TURN));
    }

    /** A correia arrebenta: som seco e água, antes do primeiro rebote. */
    @Override
    protected void turned() {
        tell("ohm.luta.roda.cheia");
        playSound(OhmSounds.AXLE_SNAP.get(), 2.5f, 0.9f);
        if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 2.6, getZ(), 60, 1.6, 0.6, 1.6, 0.2);
    }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return OhmSounds.CRAWLER_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return OhmSounds.AXLE_SNAP.get(); }
    @Override protected void playStepSound(BlockPos pos, BlockState st) { playSound(OhmSounds.CRAWLER_STEP.get(), 0.8f, 0.6f); }
}
