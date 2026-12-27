package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.compat.EpicFightServer;
import com.ohm.entity.Survivor;
import com.ohm.registry.OhmSounds;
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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Estocada Longa (0.8.0, doc 018 §5), a técnica da lança: um passo, a haste inteira em linha reta e o inimigo empurrado.
 * Custa vigor e espera; não lê nem gasta as cargas da espada, que continuam guardadas enquanto a lança está na mão.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Thrust {
    public static final int WINDUP = 8, RECOVER = 9;
    /**
     * 0.10.1 (doc 024): o alcance é o da ponta que se vê, do olho ao ferro com o braço estendido (tools/anim/golpes.py). Até a
     * 0.10.0 eram 6,2 blocos, e a lança feria onde não chegava. Colado ao alvo, a haste passa do ponto e fere pouco.
     */
    public static final double REACH = 3.6, CLOSE = 1.3, HALF = 0.6;

    private static final Map<UUID, Long> pending = new HashMap<>(), lastUse = new HashMap<>();

    private Thrust() {}

    /** Esquece a recarga ({@link Fresh}). Verdadeiro se havia alguma guardada. */
    static boolean fresh(ServerPlayer sp) { return lastUse.remove(sp.getUUID()) != null; }

    static boolean active(ServerPlayer sp) { return pending.containsKey(sp.getUUID()); }
    static void rest(ServerPlayer sp) { pending.remove(sp.getUUID()); }

    static void use(ServerPlayer sp, Arms.Costs c) {
        long now = sp.level().getGameTime();
        if (com.ohm.campaign.Talk.busy(sp) || Arms.scripted(sp)) return;
        Long last = lastUse.get(sp.getUUID());
        if (last != null && now - last < c.cool() && now >= last) return;
        float v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < c.art()) { Journey.say(sp, 1, "", "ohm.dica.sem_vigor"); return; } // recusado: nada é gasto
        Vigor.spend(sp, c.art());
        lastUse.put(sp.getUUID(), now);
        pending.put(sp.getUUID(), now);
        WeaponFx.swing(sp, Arms.of(sp.getMainHandItem()), 1, 0);
        Sample.flair(sp, 0, WINDUP, REACH, false, sp.getLookAngle());
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, new com.ohm.net.Payloads.Cine("espera:" + c.cool())); // a HUD mostra o tempo até a próxima
        EpicFightServer.playAnimation(sp, 0.0f, "ohm:biped/skill/" + Sample.technique(sp, "lanca_patrulha_g"), "HEARTPIERCER", "SPEAR_DASH", "SWORD_DASH");
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.PLAYERS, 0.8f, 0.7f);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (pending.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp)) return;
        Long start = pending.get(sp.getUUID());
        if (start == null) return;
        long t = sp.level().getGameTime() - start;
        if (t < 0 || t > WINDUP + RECOVER || !sp.isAlive() || t <= WINDUP && (Arms.holding(sp, Arms.Art.ESTOCADA) == null || com.ohm.campaign.Talk.busy(sp))) {
            pending.remove(sp.getUUID());
            return;
        }
        Arms.Profile held = Arms.of(sp.getMainHandItem());
        if (held != null) Sample.ring(sp, held, (int) (WINDUP - t));
        if (t == WINDUP) strike(sp, sp.serverLevel());
    }

    private static void strike(ServerPlayer sp, ServerLevel lvl) {
        Vec3 eye = sp.getEyePosition(), look = sp.getLookAngle();
        Vec3 dir = new Vec3(look.x, Math.max(-0.4, Math.min(0.3, look.y)), look.z).normalize(), from = eye.add(0, -0.3, 0);
        double len = lvl.clip(new ClipContext(from, from.add(dir.scale(REACH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, sp)).getLocation().distanceTo(from);
        lvl.playSound(null, sp.blockPosition(), OhmSounds.swing("lanca_patrulha"), SoundSource.PLAYERS, 1f, 0.8f);
        WeaponFx.send(lvl, from, WeaponFx.THRUST, Arms.of(sp.getMainHandItem()), com.ohm.progress.Arts.shape(sp, com.ohm.progress.Family.LANCA), from, from.add(dir.scale(len)), REACH);
        Sample.flair(sp, 1, 0, len, false, dir);
        boolean tip = com.ohm.item.LancaPatrulha.tipped(sp.getMainHandItem());
        for (LivingEntity e : lvl.getEntitiesOfClass(LivingEntity.class, new AABB(from, from.add(dir.scale(len))).inflate(HALF + 1), e -> e != sp && e.isAlive() && !(e instanceof Survivor))) {
            Vec3 c = e.getBoundingBox().getCenter();
            double along = c.subtract(from).dot(dir), half = e.getBbWidth() / 2;
            if (along < 0 || along > len + half || c.subtract(from.add(dir.scale(along))).multiply(1, 0.5, 1).length() > HALF + half) continue;
            boolean close = along - half < CLOSE;
            lvl.playSound(null, e.blockPosition(), OhmSounds.impact("lanca_patrulha"), SoundSource.PLAYERS, 1f, 1f);
            if (Technique.art(sp, e, (tip ? 7.5f : 5.5f) * (close ? 0.5f : 1))) e.knockback(1.1, -dir.x, -dir.z);
            if (e instanceof Poised r) {
                r.addPosture(close ? 8 : 18);
                if (along - half * 0.5 >= REACH * 2 / 3) r.interrupt(); // 0.9.0: no terço final a ponta segura os leves
            }
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        pending.remove(event.getEntity().getUUID());
        lastUse.remove(event.getEntity().getUUID());
    }
}
