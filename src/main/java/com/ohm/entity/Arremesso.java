package com.ohm.entity;

import com.ohm.combat.Strikes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * O que um chefe atira (0.10.28 no Iven; de todos desde a 0.10.39). O comum aceita guarda; o azul pede aparo, e aparado volta para quem o atirou. A defesa é a de
 * todo golpe ({@link Strikes}). Projétil novo: uma subclasse com o tempo de vida, a velocidade da volta e o que fica onde ele quebra.
 */
public abstract class Arremesso extends Projectile {
    /** Quem atira e pode levar de volta o que atirou. */
    interface Alvo {
        void stung();
        /** Dano do que ele atirou, antes do acréscimo do azul. */
        float hurls(Arremesso what);
    }

    private static final EntityDataAccessor<Boolean> BLUE = SynchedEntityData.defineId(Arremesso.class, EntityDataSerializers.BOOLEAN);
    private final Set<UUID> met = new HashSet<>();
    private boolean returned;

    protected Arremesso(EntityType<? extends Arremesso> type, Level level) { super(type, level); setNoGravity(true); }

    protected void cast(Colosso from, Vec3 at, Vec3 speed, boolean blue) {
        setOwner(from);
        setPos(at);
        setDeltaMovement(speed);
        entityData.set(BLUE, blue);
        ProjectileUtil.rotateTowardsMovement(this, 1);
    }

    /** Ticks de voo, e blocos por tick na volta. */
    protected int life() { return 50; }
    protected double homeward() { return 1.5; }
    /** Quebrou aqui. {@code who} é nulo quando foi numa pedra. */
    protected void burst(ServerLevel sl, LivingEntity who) { sl.sendParticles(ParticleTypes.CRIT, getX(), getY(), getZ(), 5, 0.05, 0.05, 0.05, 0.15); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(BLUE, false); }
    /** Foi aparado e volta para quem o atirou. */
    public boolean returned() { return returned; }
    public boolean blue() { return entityData.get(BLUE); }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && (tickCount > life() || !(getOwner() instanceof Colosso c) || !c.isAlive())) { discard(); return; }
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (!level().isClientSide && hit.getType() != HitResult.Type.MISS) onHit(hit);
        if (isRemoved()) return;
        setPos(position().add(getDeltaMovement()));
        ProjectileUtil.rotateTowardsMovement(this, 1);
        if (level().isClientSide && blue()) level().addParticle(Strikes.BLUE, getX(), getY() + getBbHeight() / 2, getZ(), 0, 0, 0);
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        if (returned) return e == getOwner();
        return getOwner() instanceof Colosso c && e instanceof LivingEntity l && c.foe(l) && !met.contains(e.getUUID());
    }

    private void end(LivingEntity who) {
        if (level() instanceof ServerLevel sl) burst(sl, who);
        discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (!(getOwner() instanceof Colosso from) || !(from instanceof Alvo own)) return;
        if (hit.getEntity() == from) { own.stung(); end(from); return; }
        if (!(hit.getEntity() instanceof LivingEntity e)) return;
        met.add(e.getUUID());
        float damage = own.hurls(this) * (blue() ? 1.5f : 1);
        if (!(e instanceof ServerPlayer sp)) { e.hurt(damageSources().mobAttack(from), damage); end(e); return; }
        Strikes.Result r = Strikes.resolve(sp, from, blue(), false, 5, 5);
        Strikes.feedback(sp, r, from);
        switch (r) {
            case DODGED, PERFECT_DODGE -> { } // segue o caminho
            case PARRIED -> {
                if (!blue()) { end(e); return; }
                returned = true;
                tickCount = 0;
                setDeltaMovement(from.position().add(0, from.getBbHeight() * 0.6, 0).subtract(position()).normalize().scale(homeward()));
                hasImpulse = hurtMarked = true;
            }
            case BLOCKED -> end(e);
            default -> {
                sp.hurt(Strikes.piercing(from), damage * Strikes.penalty(sp, r, blue()));
                end(e);
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        end(null);
    }
}
