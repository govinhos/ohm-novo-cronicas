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
 * (anel); de perto, as garras abrem um leque. Enrolado, ele é uma bola de cobre que quase não se fere e bate de parede em
 * parede: no terceiro choque cai de costas, e a barriga fica à mostra. Quem o acerta por trás enquanto as placas sobem
 * interrompe o sino.
 */
public class Dorso extends Colosso {
    public static final int BELL = 1, CHISEL = 2, ROLL = 3, BOUNCE = 4;
    private static final float S = 1.35f;
    private static final int CRASHES = 3, DIZZY = 84;
    private static final Way[] WAYS = {null, new Way(0, 9, 0, 6, 0.9, 1), new Way(0, 5.6, 35, 8, 0.7, 1),
            new Way(4, 17, 1.3, 9, 1.2, 1).rush(0.8), new Way(0, 40, 1.3, 7, 1.2, 0).rush(0.8)};
    private int crashes, rung;

    public Dorso(EntityType<? extends Dorso> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 96).add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override public Species species() { return Creatures.of(Creatures.COPPER); }
    /** Elite pesada: sobe como qualquer elite, só que mais devagar e menos alto. */
    @Override public com.ohm.creature.Rank rank() { return com.ohm.creature.Rank.HEAVY; }
    @Override protected Way way(int a) { return WAYS[a]; }
    @Override public double[] figure() { return new double[] {4 * S, 1.6 * S}; }
    @Override public float size() { return S; }
    @Override protected int favourite() { return ROLL; }
    @Override public double[] jaw() { return new double[] {1.0 * S, 1.9 * S, 0.5}; }
    @Override public double[] back() { return new double[] {1.6 * S, 1.2 * S}; }

    @Override public boolean solid() { return !curled(); }
    private boolean curled() { return attack() >= ROLL && (state() == ACTIVE || state() == PREP && (attack() == BOUNCE || stateTime > 16)); }

    @Override
    protected float taken(double front) {
        if (exposed()) return span() > 0 ? 2f : 1.6f;
        if (curled()) {
            playSound(SoundEvents.SHIELD_BLOCK, 1.4f, 0.6f);
            teach(0, "ohm.luta.dorso.bola");
            return 0.15f;
        }
        if (state() == PREP && attack() == BELL && front < 0 && ++rung >= 2) { // duas pancadas nas costas com as placas de pé
            interrupt();
            addPosture(25);
        }
        return front > 0.3 ? 1 : 0.7f;
    }

    @Override
    protected void start(int attack) {
        super.start(attack);
        rung = 0;
        if (attack == ROLL) crashes = 0;
    }

    /** Bateu: devolve a bola contra o jogador, até o terceiro choque. */
    @Override
    protected void crash(int attack) {
        playSound(SoundEvents.ANVIL_LAND, 1.4f, 0.6f);
        playSound(OhmSounds.GROUND_SLAM.get(), 2f, 0.9f);
        if (++crashes >= CRASHES || prey == null) {
            teach(1, "ohm.luta.dorso.virado");
            open(DIZZY);
        } else start(BOUNCE);
    }
    @Override protected ParticleOptions debris() { return new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OXIDIZED_COPPER.defaultBlockState()); }
    @Override protected SoundEvent warning(int a) { return a == BELL ? OhmSounds.CRAWLER_RUMBLE.get() : a >= ROLL ? SoundEvents.COPPER_PLACE : OhmSounds.CRAWLER_SCRATCH.get(); }
    @Override protected SoundEvent impact(int a) { return a == BELL ? OhmSounds.GROUND_SLAM.get() : a >= ROLL ? SoundEvents.RAVAGER_ATTACK : OhmSounds.CLAW_WHOOSH.get(); }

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
