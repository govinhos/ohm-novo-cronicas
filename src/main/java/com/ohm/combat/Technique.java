package com.ohm.combat;

import com.ohm.campaign.Journey;
import com.ohm.campaign.JourneyData;
import com.ohm.entity.Rastejante;
import com.ohm.entity.Survivor;
import com.ohm.registry.OhmAttachments;
import com.ohm.registry.OhmItems;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Corte de Ressonância: três cargas acumuladas por golpes acertados com a espada de viagem;
 * ao liberar, uma lâmina de vibração atravessa 4,5 blocos à frente (bloqueada por terreno),
 * causa 6 de dano e 20 de postura em cada alvo. Validado inteiramente no servidor.
 */
public final class Technique {
    public static final int MAX_CHARGES = 3, COOLDOWN = 60;
    public static final double REACH = 4.5;
    private static final float DAMAGE = 6f, POSTURE = 20f;
    private static final Map<UUID, Long> lastUse = new HashMap<>();
    private static final DustParticleOptions AETHR = new DustParticleOptions(new Vector3f(0xA5 / 255f, 0x8A / 255f, 0xF0 / 255f), 1.4f);

    private Technique() {}

    public static int charges(ServerPlayer sp) {
        return sp.getData(OhmAttachments.RESONANCE);
    }

    public static void onHit(ServerPlayer sp, LivingEntity target) {
        if (target instanceof Survivor || !sp.getMainHandItem().is(OhmItems.ESPADA_VIAGEM.get())) return;
        int c = charges(sp);
        if (c < MAX_CHARGES) {
            sp.setData(OhmAttachments.RESONANCE, c + 1);
            sp.level().playSound(null, sp.blockPosition(), OhmSounds.RESONANCE_CHARGE.get(), SoundSource.PLAYERS, 0.7f, 0.9f + c * 0.18f);
            Journey.sync(sp);
            if (c + 1 == MAX_CHARGES && !Journey.data(sp).has(JourneyData.F_USED_TECHNIQUE)) {
                Journey.say(sp, 2, "", "ohm.dica.tecnica");
            }
        }
    }

    public static void onKill(ServerPlayer sp) {
        Journey.sync(sp);
    }

    public static void use(ServerPlayer sp) {
        if (!sp.isAlive() || !sp.getMainHandItem().is(OhmItems.ESPADA_VIAGEM.get())) return;
        long now = sp.level().getGameTime();
        Long last = lastUse.get(sp.getUUID());
        if (last != null && now - last < COOLDOWN) return;
        if (charges(sp) < MAX_CHARGES) {
            Journey.say(sp, 1, "", "ohm.dica.sem_carga");
            return;
        }
        lastUse.put(sp.getUUID(), now);
        sp.setData(OhmAttachments.RESONANCE, 0);
        ServerLevel lvl = sp.serverLevel();
        Vec3 eye = sp.getEyePosition();
        Vec3 look = sp.getLookAngle();
        Vec3 flat = new Vec3(look.x, Math.max(-0.35, Math.min(0.35, look.y)), look.z).normalize();
        Vec3 end = eye.add(flat.scale(REACH));
        var hit = lvl.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, sp));
        double len = hit.getLocation().distanceTo(eye);
        lvl.playSound(null, sp.blockPosition(), OhmSounds.RESONANCE_CUT.get(), SoundSource.PLAYERS, 1.2f, 1.0f);
        sp.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
        for (double s = 0.6; s <= len; s += 0.35) {
            Vec3 p = eye.add(flat.scale(s)).add(0, -0.35, 0);
            lvl.sendParticles(AETHR, p.x, p.y, p.z, 3, 0.25, 0.25, 0.25, 0);
        }
        Vec3 mid = eye.add(flat.scale(Math.min(len, 2.0)));
        lvl.sendParticles(ParticleTypes.SWEEP_ATTACK, mid.x, mid.y - 0.3, mid.z, 1, 0, 0, 0, 0);
        AABB sweep = new AABB(eye, eye.add(flat.scale(len))).inflate(1.1);
        for (LivingEntity e : lvl.getEntitiesOfClass(LivingEntity.class, sweep, e -> e != sp && e.isAlive() && !(e instanceof Survivor))) {
            Vec3 c = e.getBoundingBox().getCenter();
            double t = c.subtract(eye).dot(flat);
            if (t < 0 || t > len + e.getBbWidth() / 2) continue;
            double off = c.subtract(eye.add(flat.scale(t))).length();
            if (off > 1.1 + e.getBbWidth() / 2) continue;
            e.hurt(sp.damageSources().playerAttack(sp), DAMAGE);
            if (e instanceof Rastejante r) r.addPosture(POSTURE);
        }
        Journey.set(sp, Journey.data(sp).with(JourneyData.F_USED_TECHNIQUE));
    }
}
