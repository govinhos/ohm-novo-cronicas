package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.compat.EpicFightServer;
import com.ohm.entity.Rastejante;
import com.ohm.entity.Survivor;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Estocada Longa (0.8.0, doc 018 §5), a técnica da lança: um passo, a haste inteira em linha reta e o inimigo empurrado.
 * Custa vigor e espera; não lê nem gasta as cargas da espada, que continuam guardadas enquanto a lança está na mão.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Thrust {
    public static final int COOLDOWN = 70, WINDUP = 7, RECOVER = 12;
    public static final float COST = 20;
    private static final double REACH = 6.2, HALF = 0.8;
    private static final DustParticleOptions STEEL = new DustParticleOptions(new Vector3f(0.86f, 0.82f, 0.70f), 0.9f);

    private static final Map<UUID, Long> pending = new HashMap<>(), lastUse = new HashMap<>();

    private Thrust() {}

    static boolean active(ServerPlayer sp) { return pending.containsKey(sp.getUUID()); }

    static void use(ServerPlayer sp) {
        long now = sp.level().getGameTime();
        if (com.ohm.campaign.Talk.busy(sp) || Arms.scripted(sp)) return;
        Long last = lastUse.get(sp.getUUID());
        if (last != null && now - last < COOLDOWN && now >= last) return;
        float v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < COST) { Journey.say(sp, 1, "", "ohm.dica.sem_vigor"); return; } // recusado: nada é gasto
        Vigor.spend(sp, COST);
        lastUse.put(sp.getUUID(), now);
        pending.put(sp.getUUID(), now);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, new com.ohm.net.Payloads.Cine("espera:" + COOLDOWN)); // a HUD mostra o tempo até a próxima
        EpicFightServer.playAnimation(sp, 0.05f, "HEARTPIERCER", "SPEAR_DASH", "SWORD_DASH");
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.PLAYERS, 0.8f, 0.7f);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (pending.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp)) return;
        Long start = pending.get(sp.getUUID());
        if (start == null) return;
        long t = sp.level().getGameTime() - start;
        if (t < 0 || t > WINDUP + RECOVER || !sp.isAlive() || t <= WINDUP && (!Arms.LANCE.is(sp.getMainHandItem()) || com.ohm.campaign.Talk.busy(sp))) {
            pending.remove(sp.getUUID());
            return;
        }
        Vec3 flat = sp.getLookAngle().multiply(1, 0, 1).normalize();
        if (t == WINDUP - 2 && sp.onGround()) { sp.push(flat.x * 0.5, 0, flat.z * 0.5); sp.hurtMarked = true; }
        if (t == WINDUP) strike(sp, sp.serverLevel());
    }

    private static void strike(ServerPlayer sp, ServerLevel lvl) {
        Vec3 eye = sp.getEyePosition(), look = sp.getLookAngle();
        Vec3 dir = new Vec3(look.x, Math.max(-0.4, Math.min(0.3, look.y)), look.z).normalize(), from = eye.add(0, -0.3, 0);
        double len = lvl.clip(new ClipContext(from, from.add(dir.scale(REACH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, sp)).getLocation().distanceTo(from);
        lvl.playSound(null, sp.blockPosition(), OhmSounds.CLAW_WHOOSH.get(), SoundSource.PLAYERS, 1f, 1.5f);
        for (double s = 1; s <= len; s += 0.3) {
            Vec3 p = from.add(dir.scale(s));
            lvl.sendParticles(STEEL, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0);
        }
        boolean tip = com.ohm.item.LancaPatrulha.tipped(sp.getMainHandItem());
        for (LivingEntity e : lvl.getEntitiesOfClass(LivingEntity.class, new AABB(from, from.add(dir.scale(len))).inflate(HALF + 1), e -> e != sp && e.isAlive() && !(e instanceof Survivor))) {
            Vec3 c = e.getBoundingBox().getCenter();
            double along = c.subtract(from).dot(dir), half = e.getBbWidth() / 2;
            if (along < 0 || along > len + half || c.subtract(from.add(dir.scale(along))).multiply(1, 0.5, 1).length() > HALF + half) continue;
            if (Technique.art(sp, e, tip ? 7.5f : 5.5f)) e.knockback(1.1, -dir.x, -dir.z);
            if (e instanceof Rastejante r) {
                r.addPosture(18);
                if (along >= REACH * 2 / 3) r.interrupt(); // 0.9.0: no terço final a ponta segura os leves
            }
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        pending.remove(event.getEntity().getUUID());
        lastUse.remove(event.getEntity().getUUID());
    }
}
