package com.ohm.equip;

import com.ohm.OhmMod;
import com.ohm.entity.Rastejante;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Iscas sonoras batendo agora (024): chamam por 5 s os Rastejantes que ainda não notaram ninguém. Uma por grupo; chefe,
 * criatura de lição e bloqueador da estrada não atendem ({@link Rastejante#lure}).
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Lure {
    public static final int TICKS = 100;
    private static final double GROUP = 48, HEARD = 18;

    private record Beat(ServerLevel level, Vec3 at, int until) {}
    private static final List<Beat> beats = new ArrayList<>();

    private Lure() {}

    /** Falso se outra isca do grupo ainda está batendo por perto. */
    public static boolean drop(ServerPlayer sp, Vec3 at) {
        for (Beat b : beats) if (b.level == sp.serverLevel() && b.at.distanceToSqr(at) < GROUP * GROUP) return false;
        beats.add(new Beat(sp.serverLevel(), at, sp.server.getTickCount() + TICKS));
        return true;
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        if (beats.isEmpty()) return;
        int now = event.getServer().getTickCount();
        beats.removeIf(b -> now >= b.until);
        for (Beat b : beats) {
            if ((b.until - now) % 12 != 0) continue;
            b.level.playSound(null, b.at.x, b.at.y, b.at.z, OhmSounds.CRAWLER_STEP.get(), SoundSource.NEUTRAL, 1.4f, 0.8f);
            b.level.sendParticles(ParticleTypes.NOTE, b.at.x, b.at.y + 0.3, b.at.z, 1, 0.2, 0.1, 0.2, 0);
            for (Rastejante r : b.level.getEntitiesOfClass(Rastejante.class, new AABB(b.at, b.at).inflate(HEARD))) r.lure(BlockPos.containing(b.at), b.until - now);
        }
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) { beats.clear(); }
}
