package com.ohm.entity;

import com.ohm.campaign.Layout;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Devorador de Ecos — nesta fatia só a entrada cinematográfica: emerge da fenda junto à
 * Agulha, ruge, emite um pulso que empurra sem ferir e fica à espreita. A luta vem depois.
 */
public class Devorador extends PathfinderMob {
    public static final int EMERGE = 90, ROAR_AT = 120, PULSE_AT = 190;
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.INT);
    private double baseY = Double.NaN;

    public Devorador(EntityType<? extends Devorador> type, Level level) {
        super(type, level);
        setInvulnerable(true);
        noPhysics = true;
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 420)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ARMOR, 12);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(AGE, 0);
    }

    /** Ticks desde o início da emersão (sincronizado). */
    public int age() { return entityData.get(AGE); }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        int a = age() + 1;
        entityData.set(AGE, a);
        if (Double.isNaN(baseY)) baseY = getY();
        Player near = level().getNearestPlayer(this, 64);
        if (near != null) {
            double dx = near.getX() - getX(), dz = near.getZ() - getZ();
            float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
            setYRot(Mth.approachDegrees(getYRot(), yaw, 3f));
            yBodyRot = getYRot();
            yHeadRot = getYRot();
        }
        ServerLevel sl = (ServerLevel) level();
        if (a <= EMERGE) {
            // A subida da fenda é só visual (o renderizador afunda o modelo); a entidade já fica no
            // chão, para a posição não depender da sincronização com o cliente.
            if (a == 1 && getY() < Layout.GROUND) setPos(getX(), Layout.GROUND, getZ());
            if (a % 3 == 0) {
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()),
                        getX(), Layout.GROUND + 0.3, getZ(), 25, 1.8, 0.3, 1.8, 0.2);
            }
            if (a % 20 == 1) {
                level().playSound(null, blockPosition(), OhmSounds.QUAKE.get(), SoundSource.HOSTILE, 3.0f, 0.6f);
            }
        }
        // Fica de pé sobre a boca da fenda (que é um buraco): sem gravidade, ele não cai de volta nela.
        setNoGravity(true);
        setDeltaMovement(Vec3.ZERO);
        if (getY() < Layout.GROUND) setPos(getX(), Layout.GROUND, getZ());
        if (a == ROAR_AT) {
            level().playSound(null, blockPosition(), OhmSounds.DEVOURER_ROAR.get(), SoundSource.HOSTILE, 4.0f, 1.0f);
        }
        if (a == PULSE_AT) {
            level().playSound(null, blockPosition(), OhmSounds.DEVOURER_PULSE.get(), SoundSource.HOSTILE, 4.0f, 1.0f);
            sl.sendParticles(ParticleTypes.SONIC_BOOM, getX(), getY() + 2.4, getZ(), 1, 0, 0, 0, 0);
            for (Player p : level().players()) {
                double d = p.distanceTo(this);
                if (d < 16 && !p.isSpectator()) {
                    Vec3 k = p.position().subtract(position()).multiply(1, 0, 1).normalize().scale(1.4 * (1 - d / 16) + 0.3);
                    p.push(k.x, 0.35, k.z);
                    p.hurtMarked = true;
                }
            }
        }
        if (a > PULSE_AT && a % 90 == 0) {
            level().playSound(null, blockPosition(), OhmSounds.CRAWLER_RUMBLE.get(), SoundSource.HOSTILE, 2.0f, 0.5f);
        }
    }

    @Override public boolean hurt(DamageSource s, float amount) { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public boolean shouldShowName() { return false; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ohm_age", age());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(AGE, Math.max(tag.getInt("ohm_age"), EMERGE + 1));
        baseY = getY();
    }

    public BlockPos fissure() { return BlockPos.containing(Layout.BOSS_FISSURE); }
}
