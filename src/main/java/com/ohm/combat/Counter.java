package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.compat.EpicFightServer;
import com.ohm.entity.Devorador;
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
 * gasta cargas. Logo depois de um aparo, ou contra quem já começou o golpe, o pomo abre a guarda do alvo (0.10.1).
 * Desde a 0.10.8 é também uma maestria de espada: com ela, qualquer espada responde assim a um aparo ({@link #answers}).
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Counter {
    public static final int WINDUP = 5, RECOVER = 9;
    public static final float DAMAGE = 5, OPENED = 1.6f;
    private static final double REACH = 2.4;
    /** Ticks depois de um aparo em que o G ainda é resposta a ele. */
    private static final int AFTER_PARRY = Clash.OPEN;
    private static final Map<UUID, Long> parries = new HashMap<>();

    private static final Map<UUID, Long> pending = new HashMap<>(), lastUse = new HashMap<>();

    private Counter() {}

    /** Esquece a recarga ({@link Fresh}). Verdadeiro se havia alguma guardada. */
    static boolean fresh(ServerPlayer sp) { return lastUse.remove(sp.getUUID()) != null; }

    /** Espada na mão, maestria ligada e um aparo há instantes: um toque no G vira Contragolpe. Segurar continua sendo a forma da arma. */
    static boolean answers(ServerPlayer sp, Arms.Profile arm) {
        Long at = parries.get(sp.getUUID());
        long now = sp.level().getGameTime();
        return at != null && now >= at && now - at <= AFTER_PARRY && arm.family() == com.ohm.progress.Family.ESPADA && arm.art() != Arms.Art.CONTRAGOLPE && com.ohm.progress.Progress.has(sp, com.ohm.progress.Node.ESPADA_CONTRA);
    }

    /** Esta abertura já teve resposta (0.10.25). */
    static void answered(ServerPlayer sp) { parries.remove(sp.getUUID()); }

    static void parried(ServerPlayer sp) { parries.put(sp.getUUID(), sp.level().getGameTime()); }

    static boolean active(ServerPlayer sp) { return pending.containsKey(sp.getUUID()); }

    static void use(ServerPlayer sp, Arms.Costs c) {
        long now = sp.level().getGameTime();
        if (com.ohm.campaign.Talk.busy(sp) || Arms.scripted(sp)) return;
        Long last = lastUse.get(sp.getUUID());
        if (last != null && now >= last && now - last < c.cool()) return;
        float v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < c.art()) { Journey.say(sp, 1, "", "ohm.dica.sem_vigor"); return; }
        Vigor.spend(sp, c.art());
        lastUse.put(sp.getUUID(), now);
        pending.put(sp.getUUID(), now);
        Long parry = parries.get(sp.getUUID());
        if (parry != null && now - parry <= AFTER_PARRY) Clash.lunge(sp, Arms.of(sp.getMainHandItem()));
        WeaponFx.swing(sp, Arms.of(sp.getMainHandItem()), 1, 0);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, new com.ohm.net.Payloads.Cine("espera:" + c.cool()));
        EpicFightServer.playAnimation(sp, 0.0f, "ohm:biped/skill/" + (Arms.of(sp.getMainHandItem()) == Arms.PRACTICE ? Sample.technique(sp, "espada_treino_g") : "espada_treino_g"), "SWORD_AUTO3", "SWEEPING_EDGE", "SWORD_DASH");
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.8f, 1.3f);
    }

    private static boolean sword(ServerPlayer sp) { Arms.Profile a = Arms.of(sp.getMainHandItem()); return a != null && a.family() == com.ohm.progress.Family.ESPADA; }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (pending.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp)) return;
        Long start = pending.get(sp.getUUID());
        if (start == null) return;
        long t = sp.level().getGameTime() - start;
        if (t < 0 || t > WINDUP + RECOVER || !sp.isAlive() || t <= WINDUP && !sword(sp)) {
            pending.remove(sp.getUUID());
            return;
        }
        if (t != WINDUP) return;
        Vec3 look = sp.getLookAngle().multiply(1, 0, 1).normalize();
        sp.level().playSound(null, sp.blockPosition(), OhmSounds.swing("espada_treino"), SoundSource.PLAYERS, 0.9f, 0.9f);
        Long parry = parries.remove(sp.getUUID());
        boolean answer = parry != null && start >= parry && start - parry <= AFTER_PARRY;
        if (answer) Clash.decided(sp);
        for (LivingEntity e : sp.level().getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(REACH + 1), e -> e != sp && e.isAlive() && !(e instanceof Survivor))) {
            Vec3 to = e.position().subtract(sp.position()).multiply(1, 0, 1);
            double gap = to.length() - e.getBbWidth() / 2;
            if (gap > REACH || Math.abs(e.getY() - sp.getY()) > 2.5 || gap > 0.6 && to.normalize().dot(look) < 0.4 || !sp.hasLineOfSight(e)) continue;
            boolean caught = answer || e instanceof Poised r && r.winding()
                    || e instanceof Devorador d && (d.state() == Devorador.WINDUP || d.exposed());
            Technique.art(sp, e, caught ? DAMAGE * OPENED : DAMAGE);
            if (e instanceof Poised r) { r.addPosture(caught ? 26 : 14); if (caught) r.interrupt(); }
            sp.level().playSound(null, e.blockPosition(), OhmSounds.impact("espada_treino"), SoundSource.PLAYERS, 1f, caught ? 0.8f : 1.1f);
            Vec3 c = e.getBoundingBox().getCenter();
            sp.serverLevel().sendParticles(caught ? ParticleTypes.ENCHANTED_HIT : ParticleTypes.CRIT, c.x, c.y, c.z, 12, 0.3, 0.3, 0.3, 0.2);
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        pending.remove(event.getEntity().getUUID());
        parries.remove(event.getEntity().getUUID());
        lastUse.remove(event.getEntity().getUUID());
    }
}
