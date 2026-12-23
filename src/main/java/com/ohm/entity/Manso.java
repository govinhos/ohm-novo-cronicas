package com.ohm.entity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Animais das estradas (orientação 019): a mula leva a carga e acompanha quem a chama; a cabra e o cervo aceitam cavaleiro.
 * Não lutam e não morrem por golpe, só fogem. Por enquanto existem na Arena do Criador; vínculo e chamado continuam sendo
 * de {@link com.ohm.mount.Mounts}, que só conhece a Bruma.
 */
public class Manso extends PathfinderMob {
    /** @see #MULA carga · CABRA sobe degrau de um bloco e meio · CERVO é o mais rápido */
    public enum Kind {
        MULA(46, 0.2, 1.1, 0, 2.5), CABRA(34, 0.23, 1.6, 0.2f, 2.3), CERVO(30, 0.26, 1.1, 0.3f, 3.9);
        final double health, speed, step;
        /** Velocidade montado, na escala do atributo de um cavalo (0,1 a 0,34); zero é animal que não leva ninguém. */
        final float ride;
        public final double tall;
        Kind(double health, double speed, double step, float ride, double tall) { this.health = health; this.speed = speed; this.step = step; this.ride = ride; this.tall = tall; }

        public AttributeSupplier.Builder attributes() {
            return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.MOVEMENT_SPEED, speed).add(Attributes.STEP_HEIGHT, step);
        }
    }

    public final Kind kind;
    private ServerPlayer guide;

    public Manso(EntityType<? extends Manso> type, Level level, Kind kind) {
        super(type, level);
        this.kind = kind;
        xpReward = 0;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new PanicGoal(this, 1.7));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    /** Fica onde está, para ser visto de perto. */
    public void still() { goalSelector.removeAllGoals(g -> true); }

    // ------------------------------------------------------------------ gente
    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || isVehicle() || p.isPassenger()) return InteractionResult.PASS;
        if (p instanceof ServerPlayer sp) {
            if (kind.ride > 0) {
                getNavigation().stop();
                sp.setYRot(getYRot());
                sp.startRiding(this);
            } else {
                guide = guide == sp ? null : sp;
                playSound(SoundEvents.MULE_AMBIENT, 1f, guide == null ? 0.8f : 1.1f);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (guide == null) return;
        if (!guide.isAlive() || guide.level() != level()) { guide = null; return; }
        double d = distanceTo(guide);
        if (d < 3) getNavigation().stop();
        else if (tickCount % 8 == 0) getNavigation().moveTo(guide, d > 8 ? 1.6 : 1.15);
    }

    @Override public LivingEntity getControllingPassenger() { return kind != null && kind.ride > 0 && getFirstPassenger() instanceof Player p ? p : super.getControllingPassenger(); }

    @Override
    protected void tickRidden(Player p, Vec3 in) {
        super.tickRidden(p, in);
        setRot(p.getYRot(), p.getXRot() * 0.5f);
        yRotO = yBodyRot = yHeadRot = getYRot();
    }

    @Override protected Vec3 getRiddenInput(Player p, Vec3 in) { return new Vec3(p.xxa * 0.4f, 0, p.zza <= 0 ? p.zza * 0.3f : p.zza); }
    @Override public boolean canSprint() { return kind != null && kind.ride > 0; }
    @Override protected float getRiddenSpeed(Player p) { return p.isSprinting() ? kind.ride * 1.5f : kind.ride; }

    // ------------------------------------------------------------------ vida
    @Override
    public boolean hurt(DamageSource s, float amount) {
        if (s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(s, amount);
        boolean ok = super.hurt(s, Math.min(amount, Math.max(0, getHealth() - 1)));
        if (ok && !level().isClientSide) guide = null; // apanhou de alguém: não segue mais
        return ok;
    }

    @Override public boolean causeFallDamage(float d, float m, DamageSource s) { return false; }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public AABB getBoundingBoxForCulling() { return kind == null ? getBoundingBox() : AABB.ofSize(position().add(0, kind.tall / 2, 0), 3.4, kind.tall + 0.6, 3.4); }
    @Override protected SoundEvent getAmbientSound() { return kind == null ? null : switch (kind) { case MULA -> SoundEvents.MULE_AMBIENT; case CABRA -> SoundEvents.GOAT_AMBIENT; case CERVO -> SoundEvents.AMETHYST_BLOCK_CHIME; }; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return switch (kind) { case MULA -> SoundEvents.MULE_HURT; case CABRA -> SoundEvents.GOAT_HURT; case CERVO -> SoundEvents.LLAMA_HURT; }; }
}
