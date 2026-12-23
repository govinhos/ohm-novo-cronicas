package com.ohm.entity;

import com.ohm.creature.Creatures;
import com.ohm.creature.Species;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.state.BlockState;

/**
 * O Último Badalo (orientação 021): guardião do turno de Bellmoor. Contrapeso em faixa vermelha de dez blocos, corda azul e
 * dobre em anel de oito. Na segunda metade a corda partida abre uma faixa nova depois do toque. As travas e a manivela do
 * encontro da campanha ainda não existem: aqui ele cai por vida.
 */
public class Badalo extends Colosso {
    public static final int WEIGHT = 1, ROPE = 2, TOLL = 3, SNAPPED = 4;
    private static final Way[] WAYS = {null, new Way(2, 9.8, 1.1, 9, 1.4, 1), new Way(0, 3.3, 60, 2, 0.7, 1), new Way(0, 7.5, 0, 6, 1.0, 1), new Way(0, 9.8, 1.1, 9, 1.4, 2)};

    public Badalo(EntityType<? extends Badalo> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 198).add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override public Species species() { return Creatures.of(Creatures.BELL); }
    @Override protected Way way(int a) { return WAYS[a]; }
    @Override protected int follow(int a) { return a == TOLL ? SNAPPED : NONE; }
    @Override public double[] figure() { return new double[] {5.8, 6.1}; }
    @Override public double[] jaw() { return new double[] {1.9, 2.4, 0.65}; }
    @Override public double[] back() { return new double[] {5.4, 1.6}; }
    @Override protected ParticleOptions debris() { return ParticleTypes.ELECTRIC_SPARK; }
    @Override protected SoundEvent warning(int a) { return a == TOLL ? SoundEvents.BELL_RESONATE : SoundEvents.CHAIN_PLACE; }
    @Override protected SoundEvent impact(int a) { return a == TOLL ? SoundEvents.BELL_BLOCK : a == ROPE ? OhmSounds.CLAW_WHOOSH.get() : OhmSounds.PILLAR_HIT.get(); }
    @Override protected void turned() { playSound(SoundEvents.CHAIN_BREAK, 2.5f, 0.6f); }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.COPPER_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.BELL_BLOCK; }
    @Override protected void playStepSound(BlockPos pos, BlockState st) { playSound(SoundEvents.IRON_GOLEM_STEP, 1.2f, 0.6f); }
}
