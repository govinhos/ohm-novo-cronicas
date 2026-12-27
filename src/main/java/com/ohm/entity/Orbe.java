package com.ohm.entity;

import com.ohm.combat.Cue;
import com.ohm.registry.OhmEntities;
import com.ohm.registry.OhmSounds;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Lança de gelo ou rochedo de Ezran (0.10.39). O rochedo é grande, vem devagar e abre o chão onde cai. */
public class Orbe extends Arremesso {
    private static final EntityDataAccessor<Boolean> ROCK = SynchedEntityData.defineId(Orbe.class, EntityDataSerializers.BOOLEAN);

    public Orbe(EntityType<? extends Orbe> type, Level level) { super(type, level); }

    Orbe(ServerLevel level, Ezran from, Vec3 at, Vec3 speed, boolean blue, boolean rock) {
        this(OhmEntities.ORBE.get(), level);
        entityData.set(ROCK, rock);
        cast(from, at, speed, blue);
    }

    public boolean rock() { return entityData.get(ROCK); }
    @Override protected int life() { return 70; }
    @Override protected double homeward() { return rock() ? 1.2 : 1.7; }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(ROCK, false);
    }

    @Override
    protected void burst(ServerLevel sl, LivingEntity who) {
        if (!(getOwner() instanceof Ezran e)) return;
        playSound(OhmSounds.extra(rock() ? "ezran_terra" : "ezran_gelo"), rock() ? 2.4f : 1.4f, rock() ? 0.8f : 1.3f);
        e.shattered(this, who);
    }

    Vec3 way() { Vec3 v = getDeltaMovement(); return v.lengthSqr() < 1e-4 ? Cue.dir(getYRot()) : v.normalize(); }
}
