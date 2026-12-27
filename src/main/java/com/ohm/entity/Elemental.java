package com.ohm.entity;

import com.ohm.combat.Cue;
import com.ohm.creature.Creatures;
import com.ohm.creature.Species;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Elemental de Ezran (0.10.39): um golpe só, comum, que a guarda segura. Quem o desfaz tira postura de quem o chamou; quem o ignora tem de lutar com dois. Só vive
 * enquanto o dono viver, e não procura ninguém por conta própria: vai em quem o dono caça.
 */
public class Elemental extends Fera {
    private static final int BLOW = 1;
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(Elemental.class, EntityDataSerializers.INT);
    private Ezran owner;
    private boolean fading;

    public Elemental(EntityType<? extends Elemental> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 34).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.KNOCKBACK_RESISTANCE, 0.3).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.STEP_HEIGHT, 1.1);
    }

    void of(Ezran owner, int kind) {
        this.owner = owner;
        prey = owner.prey;
        entityData.set(KIND, kind);
        setPersistenceRequired();
        guard(20); // nasce antes de atacar
    }

    /** Elemento, na ordem de {@link Ezran#FIRE}. */
    public int kind() { return entityData.get(KIND); }

    @Override public Species species() { return Creatures.of(Creatures.ELEMENTAL); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(KIND, 0); }
    @Override public Cue cue(float pt) { return null; }
    @Override public double[] jaw() { return new double[] {0.9, 0.6, 0.4}; }
    @Override public double[] back() { return new double[] {1.3, 0.6}; }

    /** O dono caiu ou acabou a luta: desfaz-se sem contar como vencido. */
    void fade() {
        fading = true;
        crumble();
        discard();
    }

    private void crumble() {
        if (level() instanceof ServerLevel sl) sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Ezran.stuff(kind()).defaultBlockState()), getX(), getY() + 0.8, getZ(), 40, 0.35, 0.4, 0.35, 0.15);
    }

    @Override
    protected void customServerAiStep() {
        if (owner == null || !owner.isAlive() || owner.isRemoved()) { fade(); return; }
        super.customServerAiStep();
    }

    @Override
    protected void idle() {
        if (owner.prey == null || !owner.prey.isAlive()) return;
        prey = owner.prey;
        enter(STALK, NONE);
    }

    @Override
    protected void stalk() {
        double d = distanceTo(prey);
        if (d < 2.4 && ready(BLOW) && hasLineOfSight(prey)) { start(BLOW); return; }
        if (d < 1.9) getNavigation().stop();
        else if (tickCount % 5 == 0) getNavigation().moveTo(prey, kind() == Ezran.STORM ? 1.35 : kind() == Ezran.EARTH ? 0.85 : 1.05);
    }

    @Override protected void start(int a) { super.start(a); playSound(sound(true), 1, 1.5f); }
    @Override protected void windup(int a, int left) { if (left > 4 && prey != null) face(prey.position()); }
    @Override protected void release(int a) { playSound(sound(false), 1.1f, 1.5f); }
    @Override protected void contact(int a) { if (!landed) hit(BLOW, 60, kind() == Ezran.EARTH ? 0.9 : 0.35, 0.9); }

    @Override
    protected boolean strike(LivingEntity e, int a, double push) {
        if (e instanceof Ezran) return false;
        float was = e.getHealth();
        boolean end = super.strike(e, a, push);
        if (e.getHealth() >= was || !e.isAlive()) return end;
        if (kind() == Ezran.FIRE) e.igniteForSeconds(2);
        if (kind() == Ezran.ICE) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
        return end;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof Ezran || source.getEntity() instanceof Elemental) return false;
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        boolean first = !level().isClientSide && !dead;
        super.die(source);
        if (!first || fading) return;
        crumble();
        if (owner != null && owner.isAlive()) owner.mourn(this);
    }

    private SoundEvent sound(boolean arms) { return OhmSounds.extra("ezran_" + Ezran.MATTER[kind()] + (arms ? "_arma" : "")); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return sound(true); }
    @Override protected SoundEvent getDeathSound() { return sound(false); }
    @Override protected void playStepSound(BlockPos pos, BlockState st) { }
    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
}
