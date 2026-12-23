package com.ohm.entity;

import com.ohm.creature.Creatures;
import com.ohm.creature.Species;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Dorso de Cobre (orientação 021): elite das minas de Haldrik. As placas sobem da cauda à cabeça e a queda solta a onda
 * (anel); de perto, as garras abrem um leque. O cobre das costas segura parte do dano, o focinho não.
 */
public class Dorso extends Colosso {
    public static final int BELL = 1, CHISEL = 2;
    private static final Way[] WAYS = {null, new Way(0, 7.5, 0, 6, 0.9, 1), new Way(0, 5, 35, 8, 0.7, 1)};

    public Dorso(EntityType<? extends Dorso> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 96).add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override public Species species() { return Creatures.of(Creatures.COPPER); }
    @Override protected Way way(int a) { return WAYS[a]; }
    @Override public double[] figure() { return new double[] {4, 1.6}; }
    @Override public double[] jaw() { return new double[] {1.0, 1.9, 0.5}; }
    @Override public double[] back() { return new double[] {1.6, 1.2}; }
    @Override protected float taken(double front) { return exposed() ? 1.6f : front > 0.3 ? 1 : 0.7f; }
    @Override protected ParticleOptions debris() { return new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OXIDIZED_COPPER.defaultBlockState()); }
    @Override protected SoundEvent warning(int a) { return a == BELL ? OhmSounds.CRAWLER_RUMBLE.get() : OhmSounds.CRAWLER_SCRATCH.get(); }
    @Override protected SoundEvent impact(int a) { return a == BELL ? OhmSounds.GROUND_SLAM.get() : OhmSounds.CLAW_WHOOSH.get(); }

    /** Uma placa por vez, da cauda à cabeça: o ouvido acompanha o que o corpo mostra. */
    @Override
    protected void windup(int attack, int left) {
        super.windup(attack, left);
        if (attack == BELL && state() == PREP && stateTime % 3 == 0 && stateTime <= 24) playSound(SoundEvents.COPPER_HIT, 1.2f, 0.6f + stateTime * 0.03f);
    }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.COPPER_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }
    @Override protected void playStepSound(BlockPos pos, BlockState st) { playSound(SoundEvents.RAVAGER_STEP, 0.4f, 1.2f); }
}
