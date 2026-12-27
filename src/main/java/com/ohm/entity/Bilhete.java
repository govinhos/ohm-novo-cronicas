package com.ohm.entity;

import com.ohm.registry.OhmEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Tira de latão que o Iven atira (0.10.28). */
public class Bilhete extends Arremesso {
    public Bilhete(EntityType<? extends Bilhete> type, Level level) { super(type, level); }

    Bilhete(ServerLevel level, Iven from, Vec3 at, Vec3 speed, boolean blue) {
        this(OhmEntities.BILHETE.get(), level);
        cast(from, at, speed, blue);
    }
}
