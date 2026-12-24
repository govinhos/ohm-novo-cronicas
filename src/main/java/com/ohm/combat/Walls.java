package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Arma colossal e parede (0.10.4). A caixa do golpe é longa e o Epic Fight não pergunta o que há no meio: aqui o corte comum para na
 * primeira parede entre o corpo e o alvo, solta lascas dela e não fere quem está do outro lado.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Walls {
    private Walls() {}

    // Antes de custo, maestria e relatório: um golpe que parou na parede não aconteceu para eles.
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hit(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayer sp) || Technique.striking(sp)) return;
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (arm == null || !arm.colossal()) return;
        LivingEntity e = event.getEntity();
        if (sp.hasLineOfSight(e) || clear(sp, e.position().add(0, 0.3, 0)) || clear(sp, e.getBoundingBox().getCenter())) return;
        event.setCanceled(true);
        chip(sp, arm, e.getBoundingBox().getCenter());
    }

    private static boolean clear(ServerPlayer sp, Vec3 to) { return cast(sp, to).getType() == HitResult.Type.MISS; }

    private static BlockHitResult cast(ServerPlayer sp, Vec3 to) {
        return sp.level().clip(new ClipContext(sp.position().add(0, 1.1, 0), to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, sp));
    }

    private static void chip(ServerPlayer sp, Arms.Profile arm, Vec3 to) {
        BlockHitResult h = cast(sp, to);
        if (h.getType() == HitResult.Type.MISS) return;
        ServerLevel lvl = sp.serverLevel();
        BlockState b = lvl.getBlockState(h.getBlockPos());
        Vec3 p = h.getLocation();
        lvl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, b), p.x, p.y, p.z, 10, 0.15, 0.25, 0.15, 0.08);
        lvl.playSound(null, p.x, p.y, p.z, OhmSounds.impact(arm.preset()), net.minecraft.sounds.SoundSource.PLAYERS, 0.7f, 0.7f);
    }
}
