package com.ohm.entity;

import com.ohm.creature.Creatures;
import com.ohm.creature.Species;
import com.ohm.registry.OhmSounds;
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
 * Quebra-Rodas (orientação 021): senhor do açude de Merrow. Pinça pequena azul, roda do moinho em faixa vermelha de nove
 * blocos e vazante em leque. Abaixo de metade da vida a correia arrebenta, e a pinça pequena rebate depois de outro golpe.
 */
public class QuebraRodas extends Colosso {
    public static final int CLAW = 1, WHEEL = 2, EBB = 3, REBOUND = 4;
    private static final Way[] WAYS = {null, new Way(0, 3.1, 50, 2, 0.6, 1), new Way(2, 8.8, 1.3, 9, 1.3, 1), new Way(0, 6.5, 40, 8, 1.0, 1), new Way(0, 3.3, 55, 2, 0.6, 2)};

    public QuebraRodas(EntityType<? extends QuebraRodas> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 168).add(Attributes.MOVEMENT_SPEED, 0.21)
                .add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override public Species species() { return Creatures.of(Creatures.WHEEL); }
    @Override protected Way way(int a) { return WAYS[a]; }
    @Override protected int follow(int a) { return a == CLAW || a == WHEEL ? REBOUND : NONE; }
    @Override public double[] figure() { return new double[] {5.4, 4.8}; }
    @Override public double[] jaw() { return new double[] {1.7, 2.3, 0.6}; }
    @Override public double[] back() { return new double[] {2.4, 1.7}; }
    @Override protected ParticleOptions debris() { return ParticleTypes.SPLASH; }
    @Override protected SoundEvent warning(int a) { return a == WHEEL || a == EBB ? OhmSounds.AXLE_CREAK.get() : OhmSounds.CRAWLER_CRACK.get(); }
    @Override protected SoundEvent impact(int a) { return a == WHEEL ? OhmSounds.WOOD_IMPACT.get() : a == EBB ? SoundEvents.PLAYER_SPLASH_HIGH_SPEED : OhmSounds.CLAW_WHOOSH.get(); }

    /** A correia arrebenta: som seco e água, antes do primeiro rebote. */
    @Override
    protected void turned() {
        playSound(OhmSounds.AXLE_SNAP.get(), 2.5f, 0.9f);
        if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 2.6, getZ(), 60, 1.6, 0.6, 1.6, 0.2);
    }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return OhmSounds.CRAWLER_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return OhmSounds.AXLE_SNAP.get(); }
    @Override protected void playStepSound(BlockPos pos, BlockState st) { playSound(OhmSounds.CRAWLER_STEP.get(), 0.8f, 0.6f); }
}
