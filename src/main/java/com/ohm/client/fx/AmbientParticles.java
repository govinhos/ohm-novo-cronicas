package com.ohm.client.fx;

import com.ohm.OhmMod;
import com.ohm.registry.OhmParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/**
 * Partículas de ambiente de Eldhollow (0.6.0). Discretas por regra de arte: pouca luz, pouca saturação.
 * <ul>
 *   <li>Vagalume: ponto âmbar-esverdeado que vagueia devagar e pulsa (luz própria).</li>
 *   <li>Névoa baixa: véu largo e quase transparente que desliza rente ao chão entre as árvores.</li>
 *   <li>Folha de cobre: cai balançando e girando, empurrada pela brisa.</li>
 * </ul>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class AmbientParticles {
    private AmbientParticles() {}

    @SubscribeEvent
    public static void providers(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(OhmParticles.FIREFLY.get(), s -> (ParticleProvider<SimpleParticleType>) (o, l, x, y, z, dx, dy, dz) -> new Firefly(l, x, y, z, s));
        event.registerSpriteSet(OhmParticles.MIST.get(), s -> (ParticleProvider<SimpleParticleType>) (o, l, x, y, z, dx, dy, dz) -> new Mist(l, x, y, z, dx, dz, s));
        event.registerSpriteSet(OhmParticles.LEAF.get(), s -> (ParticleProvider<SimpleParticleType>) (o, l, x, y, z, dx, dy, dz) -> new Leaf(l, x, y, z, dx, dz, s));
    }

    static final class Firefly extends TextureSheetParticle {
        private final float phase;

        Firefly(ClientLevel l, double x, double y, double z, SpriteSet s) {
            super(l, x, y, z);
            pickSprite(s);
            lifetime = 140 + random.nextInt(120);
            quadSize = 0.045f + random.nextFloat() * 0.03f;
            phase = random.nextFloat() * 6.28f;
            gravity = 0;
            hasPhysics = false;
            rCol = 0.92f;
            gCol = 0.86f;
            bCol = 0.45f;
            xd = (random.nextDouble() - 0.5) * 0.01;
            zd = (random.nextDouble() - 0.5) * 0.01;
        }

        @Override
        public void tick() {
            super.tick();
            xd += (random.nextDouble() - 0.5) * 0.004;
            yd += (random.nextDouble() - 0.5) * 0.003;
            zd += (random.nextDouble() - 0.5) * 0.004;
            xd *= 0.96;
            yd *= 0.94;
            zd *= 0.96;
            float k = age / (float) lifetime;
            float pulse = 0.5f + 0.5f * Mth.sin(age * 0.12f + phase);
            alpha = Mth.clamp(Math.min(k * 8, (1 - k) * 5), 0, 1) * (0.25f + 0.75f * pulse * pulse);
        }

        @Override
        protected int getLightColor(float pt) {
            return LightTexture.FULL_BRIGHT;
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    static final class Mist extends TextureSheetParticle {
        private final float peak;

        Mist(ClientLevel l, double x, double y, double z, double dx, double dz, SpriteSet s) {
            super(l, x, y, z);
            pickSprite(s);
            lifetime = 220 + random.nextInt(140);
            quadSize = 1.6f + random.nextFloat() * 1.4f;
            peak = 0.08f + random.nextFloat() * 0.07f;
            gravity = 0;
            hasPhysics = false;
            xd = dx;
            zd = dz;
            yd = 0.0006;
            rCol = 0.72f;
            gCol = 0.80f;
            bCol = 0.84f;
            roll = oRoll = random.nextFloat() * 6.28f;
            alpha = 0;
        }

        @Override
        public void tick() {
            super.tick();
            float k = age / (float) lifetime;
            alpha = peak * Mth.clamp(Math.min(k * 5, (1 - k) * 4), 0, 1);
            oRoll = roll;
            roll += 0.002f;
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    static final class Leaf extends TextureSheetParticle {
        private final float sway, spin;

        Leaf(ClientLevel l, double x, double y, double z, double dx, double dz, SpriteSet s) {
            super(l, x, y, z);
            pickSprite(s);
            lifetime = 180 + random.nextInt(100);
            quadSize = 0.07f + random.nextFloat() * 0.05f;
            gravity = 0.006f;
            hasPhysics = true;
            xd = dx;
            zd = dz;
            sway = random.nextFloat() * 6.28f;
            spin = (random.nextFloat() - 0.5f) * 0.2f;
            float t = random.nextFloat();
            rCol = 1f;
            gCol = 0.85f + 0.15f * t;
            bCol = 0.8f + 0.2f * t;
        }

        @Override
        public void tick() {
            super.tick();
            if (onGround) {
                xd = zd = 0;
                oRoll = roll;
                alpha = Mth.clamp((lifetime - age) / 30f, 0, 1);
                return;
            }
            yd = Math.max(yd, -0.045);
            xd += Mth.sin(age * 0.11f + sway) * 0.0025;
            zd += Mth.cos(age * 0.09f + sway) * 0.0025;
            oRoll = roll;
            roll += spin + Mth.sin(age * 0.2f + sway) * 0.05f;
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
        }
    }
}
