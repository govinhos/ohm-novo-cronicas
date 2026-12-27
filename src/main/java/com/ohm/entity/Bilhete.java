package com.ohm.entity;

import com.ohm.combat.Strikes;
import com.ohm.registry.OhmEntities;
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

/** Tira de latão que o Iven atira (0.10.28). A comum aceita guarda; a azul pede aparo, e aparada volta para ele. A defesa é a de todo golpe ({@link Strikes}). */
public class Bilhete extends Projectile {
    private static final EntityDataAccessor<Boolean> BLUE = SynchedEntityData.defineId(Bilhete.class, EntityDataSerializers.BOOLEAN);
    private static final int LIFE = 50;
    private final Set<UUID> met = new HashSet<>();
    private boolean returned;

    public Bilhete(EntityType<? extends Bilhete> type, Level level) { super(type, level); setNoGravity(true); }

    Bilhete(ServerLevel level, Iven from, Vec3 at, Vec3 speed, boolean blue) {
        this(OhmEntities.BILHETE.get(), level);
        setOwner(from);
        setPos(at);
        setDeltaMovement(speed);
        entityData.set(BLUE, blue);
        ProjectileUtil.rotateTowardsMovement(this, 1);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(BLUE, false); }
    public boolean blue() { return entityData.get(BLUE); }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && (tickCount > LIFE || !(getOwner() instanceof Iven i) || !i.isAlive())) { discard(); return; }
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (!level().isClientSide && hit.getType() != HitResult.Type.MISS) onHit(hit);
        if (isRemoved()) return;
        setPos(position().add(getDeltaMovement()));
        ProjectileUtil.rotateTowardsMovement(this, 1);
        if (level().isClientSide && blue()) level().addParticle(Strikes.BLUE, getX(), getY(), getZ(), 0, 0, 0);
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        if (returned) return e == getOwner();
        return e != getOwner() && e instanceof LivingEntity l && l.isAlive() && !e.isSpectator() && !met.contains(e.getUUID());
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (!(getOwner() instanceof Iven iven)) return;
        if (hit.getEntity() == iven) { iven.stung(); discard(); return; }
        if (!(hit.getEntity() instanceof LivingEntity e)) return;
        met.add(e.getUUID());
        float damage = iven.species().damage(Iven.NOTES) * (blue() ? 1.5f : 1);
        if (!(e instanceof ServerPlayer sp)) { e.hurt(damageSources().mobAttack(iven), damage); discard(); return; }
        Strikes.Result r = Strikes.resolve(sp, iven, blue(), false, 5, 5);
        Strikes.feedback(sp, r, iven);
        switch (r) {
            case DODGED, PERFECT_DODGE -> { } // segue o caminho
            case PARRIED -> {
                if (!blue()) { discard(); return; }
                returned = true;
                tickCount = 0;
                setDeltaMovement(iven.position().add(0, 1.2, 0).subtract(position()).normalize().scale(1.5));
                hasImpulse = hurtMarked = true;
            }
            case BLOCKED -> discard();
            default -> {
                sp.hurt(Strikes.piercing(iven), damage * Strikes.penalty(sp, r, blue()));
                discard();
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.CRIT, getX(), getY(), getZ(), 5, 0.05, 0.05, 0.05, 0.15);
        discard();
    }
}
