package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.compat.EpicFightServer;
import com.ohm.entity.Devorador;
import com.ohm.entity.Rastejante;
import com.ohm.entity.Survivor;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Contragolpe (0.9.0), a técnica da espada de treino: ferro sem inscrição, então o G é só corpo. Custa vigor, não lê nem
 * gasta cargas, e fere mais quando o alvo já começou o golpe dele.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Counter {
    public static final int COOLDOWN = 50, WINDUP = 5, RECOVER = 9;
    public static final float COST = 14, DAMAGE = 5, OPENED = 1.6f;
    private static final double REACH = 2.8;

    private static final Map<UUID, Long> pending = new HashMap<>(), lastUse = new HashMap<>();

    private Counter() {}

    static boolean active(ServerPlayer sp) { return pending.containsKey(sp.getUUID()); }

    static void use(ServerPlayer sp) {
        long now = sp.level().getGameTime();
        if (com.ohm.campaign.Talk.busy(sp) || Arms.scripted(sp)) return;
        Long last = lastUse.get(sp.getUUID());
        if (last != null && now >= last && now - last < COOLDOWN) return;
        float v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < COST) { Journey.say(sp, 1, "", "ohm.dica.sem_vigor"); return; }
        Vigor.spend(sp, COST);
        lastUse.put(sp.getUUID(), now);
        pending.put(sp.getUUID(), now);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, new com.ohm.net.Payloads.Cine("espera:" + COOLDOWN));
        EpicFightServer.playAnimation(sp, 0.0f, "SWORD_AUTO3", "SWEEPING_EDGE", "SWORD_DASH");
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.8f, 1.3f);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (pending.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp)) return;
        Long start = pending.get(sp.getUUID());
        if (start == null) return;
        long t = sp.level().getGameTime() - start;
        if (t < 0 || t > WINDUP + RECOVER || !sp.isAlive() || t <= WINDUP && !Arms.PRACTICE.is(sp.getMainHandItem())) {
            pending.remove(sp.getUUID());
            return;
        }
        if (t != WINDUP) return;
        Vec3 look = sp.getLookAngle().multiply(1, 0, 1).normalize();
        sp.level().playSound(null, sp.blockPosition(), OhmSounds.CLAW_WHOOSH.get(), SoundSource.PLAYERS, 0.9f, 1.2f);
        for (LivingEntity e : sp.level().getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(REACH + 1), e -> e != sp && e.isAlive() && !(e instanceof Survivor))) {
            Vec3 to = e.position().subtract(sp.position()).multiply(1, 0, 1);
            double gap = to.length() - e.getBbWidth() / 2;
            if (gap > REACH || Math.abs(e.getY() - sp.getY()) > 2.5 || gap > 0.6 && to.normalize().dot(look) < 0.4 || !sp.hasLineOfSight(e)) continue;
            boolean caught = e instanceof Rastejante r && (r.state() == Rastejante.PREP || r.state() == Rastejante.ACTIVE)
                    || e instanceof Devorador d && (d.state() == Devorador.WINDUP || d.exposed());
            Technique.art(sp, e, caught ? DAMAGE * OPENED : DAMAGE);
            if (e instanceof Rastejante r) { r.addPosture(caught ? 26 : 14); if (caught) r.interrupt(); }
            Vec3 c = e.getBoundingBox().getCenter();
            sp.serverLevel().sendParticles(caught ? ParticleTypes.ENCHANTED_HIT : ParticleTypes.CRIT, c.x, c.y, c.z, 12, 0.3, 0.3, 0.3, 0.2);
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        pending.remove(event.getEntity().getUUID());
        lastUse.remove(event.getEntity().getUUID());
    }
}
