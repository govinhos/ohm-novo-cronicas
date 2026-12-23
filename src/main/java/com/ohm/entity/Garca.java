package com.ohm.entity;

import com.ohm.combat.Cue;
import com.ohm.combat.Lesson;
import com.ohm.creature.Creatures;
import com.ohm.creature.Species;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Garça-foice (0.9.5, orientação 021): territorial, do Vau de Merrow. Recolhe o pescoço atrás da asa, segura e crava o bico
 * (azul); de perto varre com a asa (comum). A pergunta da luta: consigo esperar o bico descer? Aparado, ele fica preso no
 * chão. Só existe na Arena do Criador. Corpo e movimentos vêm de {@code arte/blockbench/garca_foice.bbmodel}.
 */
public class Garca extends Fera {
    public static final int BEAK = 1, WING = 2;
    /** Aparo: dezoito ticks com o bico preso (orientação 021). */
    private static final int STUCK = 18;
    private int away;

    public Garca(EntityType<? extends Garca> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 52).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.KNOCKBACK_RESISTANCE, 0.4).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override public Species species() { return Creatures.of(Creatures.HERON); }
    @Override protected int parried(int attack) { return STUCK; }

    /** Só o bico tem sinal; a guarda segura a asa. */
    @Override
    public Cue cue(float pt) {
        int s = state();
        if (attack() != BEAK || s != PREP && s != ACTIVE) return null;
        float prep = beat(BEAK).prep(), age = stateAge(pt) + (s == ACTIVE ? prep : 0);
        return new Cue(cueId(), Cue.Kind.BLUE, age, prep, false, getYRot(), getPosition(pt), 0, 0, prep + 2);
    }

    @Override public double[] jaw() { return new double[] {1.95, 0.75, 0.42}; }
    @Override public double[] back() { return new double[] {1.6, 0.8}; }

    // ------------------------------------------------------------------ IA
    @Override protected void idle() { if (notice()) playSound(SoundEvents.PHANTOM_AMBIENT, 1.2f, 0.7f); }

    @Override
    protected void stalk() {
        double d = distanceTo(prey);
        if (away > 0) { // depois do bico ela abre distância e volta
            away--;
            if (d < 4.2) {
                if (tickCount % 5 == 0) {
                    Vec3 to = position().add(position().subtract(prey.position()).multiply(1, 0, 1).normalize().scale(4));
                    getNavigation().moveTo(to.x, to.y, to.z, 1.15);
                }
                return;
            }
        }
        boolean sees = hasLineOfSight(prey);
        if (d < 1.9 && ready(WING) && sees) { start(WING); return; }
        if (d < 2.9 && ready(BEAK) && sees) { start(BEAK); return; }
        double near = only == WING || cooldown[BEAK] > 0 && cooldown[WING] == 0 ? 1.6 : 2.6;
        if (d <= near) getNavigation().stop();
        else if (tickCount % 5 == 0) getNavigation().moveTo(prey, d > 8 ? 1.3 : 0.95);
    }

    @Override
    protected void start(int attack) {
        super.start(attack);
        playSound(attack == BEAK ? SoundEvents.PHANTOM_AMBIENT : SoundEvents.PHANTOM_FLAP, 1.2f, attack == BEAK ? 1.3f : 0.7f);
    }

    @Override
    protected void windup(int attack, int left) {
        if (prey == null) return;
        if (left > 2) face(prey.position());
        if (attack != BEAK) return;
        if (left == 7 || left == 3) playSound(OhmSounds.CRAWLER_CLICK.get(), 1.5f, left == 7 ? 1.2f : 1.6f); // o mesmo clique duplo dos golpes azuis
        if (stateTime >= 2 && left > 4 && distanceTo(prey) < 10 && hasLineOfSight(prey)) Lesson.begin(prey, this, Lesson.Topic.AZUL);
    }

    @Override
    protected void release(int attack) {
        playSound(attack == BEAK ? SoundEvents.PHANTOM_BITE : SoundEvents.PHANTOM_FLAP, 1.4f, attack == BEAK ? 0.8f : 1.1f);
        if (attack == BEAK && prey != null && distanceTo(prey) > 1.8) { // um passo curto junto com o bico
            Vec3 f = Cue.dir(getYRot()).scale(0.3);
            setDeltaMovement(f.x, getDeltaMovement().y, f.z);
        }
    }

    @Override
    protected void contact(int attack) {
        if (landed) return;
        if (attack == BEAK) hit(BEAK, 45, 0.35, 1.1);
        else hit(WING, 100, 0.7, 1.1);
    }

    @Override protected void rested(int attack) { away = attack == BEAK ? 26 : 0; }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.PHANTOM_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PHANTOM_DEATH; }
    @Override protected void playStepSound(BlockPos pos, BlockState st) { playSound(SoundEvents.CHICKEN_STEP, 0.4f, 0.6f); }
}
