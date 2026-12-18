package com.ohm.registry;

import com.ohm.OhmMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Partículas de ambiente de Eldhollow (0.6.0): vagalume, névoa baixa e folha de cobre. */
public final class OhmParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, OhmMod.MOD_ID);
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FIREFLY = PARTICLES.register("vagalume", () -> new SimpleParticleType(false) { });
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> MIST = PARTICLES.register("nevoa", () -> new SimpleParticleType(true) { });
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LEAF = PARTICLES.register("folha_cobre", () -> new SimpleParticleType(false) { });

    private OhmParticles() {}

    public static void init(IEventBus bus) {
        PARTICLES.register(bus);
    }
}
