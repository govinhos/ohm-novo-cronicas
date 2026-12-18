package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ohm.OhmMod;
import com.ohm.entity.Devorador;
import com.ohm.entity.Rastejante;
import com.ohm.registry.OhmEntities;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;


/** Registro dos modelos e renderizadores das criaturas e pessoas do prólogo. */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class EntityRenderers {
    private EntityRenderers() {}

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(RastejanteModel.LAYER, RastejanteModel::create);
        event.registerLayerDefinition(DevoradorModel.LAYER, DevoradorModel::create);
        event.registerLayerDefinition(com.ohm.client.render.art.GearLayer.LAYER, com.ohm.client.render.art.GearLayer::create);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(OhmEntities.RASTEJANTE.get(), Crawler::new);
        event.registerEntityRenderer(OhmEntities.DEVORADOR.get(), Devourer::new);
        event.registerEntityRenderer(OhmEntities.SURVIVOR.get(), SurvivorRenderer::new);
        event.registerEntityRenderer(OhmEntities.MORADOR.get(), MoradorRenderer::new);
        event.registerEntityRenderer(OhmEntities.SEAT.get(), NoopRenderer::new);
    }

    /** Camada emissiva: cristais e sensores acendem conforme o estado. */
    static final class Glow<T extends Mob, M extends EntityModel<T>> extends RenderLayer<T, M> {
        private final RenderType type;
        private final java.util.function.BiFunction<T, Float, Float> level;

        Glow(RenderLayerParent<T, M> parent, ResourceLocation tex, java.util.function.BiFunction<T, Float, Float> level) {
            super(parent);
            this.type = RenderType.eyes(tex);
            this.level = level;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buf, int light, T e, float limb, float amt, float pt, float age, float yaw, float pitch) {
            float k = Mth.clamp(level.apply(e, pt), 0, 1);
            if (k <= 0.01f) return;
            int c = (int) (k * 255);
            getParentModel().renderToBuffer(pose, buf.getBuffer(type), 0xF000F0, OverlayTexture.NO_OVERLAY, 0xFF000000 | (c << 16) | (c << 8) | c);
        }
    }

    public static final class Crawler extends MobRenderer<Rastejante, RastejanteModel> {
        private static final ResourceLocation TEX = OhmMod.id("textures/entity/rastejante_silex.png");
        private static final ResourceLocation GLOW = OhmMod.id("textures/entity/rastejante_silex_brilho.png");

        public Crawler(EntityRendererProvider.Context ctx) {
            super(ctx, new RastejanteModel(ctx.bakeLayer(RastejanteModel.LAYER)), 1.1f);
            addLayer(new Glow<>(this, GLOW, (e, pt) -> {
                float base = 0.25f + 0.1f * Mth.sin((e.tickCount + pt) * 0.15f);
                if (e.state() == Rastejante.PREP && e.attack() == Rastejante.CHARGE) {
                    return base + e.stateAge(pt) / Rastejante.prepTicks(Rastejante.CHARGE);
                }
                if (e.state() == Rastejante.ACTIVE) return 1f;
                if (e.exposed()) return 0.7f + 0.3f * Mth.sin((e.tickCount + pt) * 0.8f);
                if (e.state() == Rastejante.PREP) return base + 0.4f;
                return base;
            }));
        }

        @Override
        public ResourceLocation getTextureLocation(Rastejante e) {
            return TEX;
        }
    }

    public static final class Devourer extends MobRenderer<Devorador, DevoradorModel> {
        private static final ResourceLocation TEX = OhmMod.id("textures/entity/devorador_ecos.png");
        private static final ResourceLocation GLOW = OhmMod.id("textures/entity/devorador_ecos_brilho.png");

        public Devourer(EntityRendererProvider.Context ctx) {
            super(ctx, new DevoradorModel(ctx.bakeLayer(DevoradorModel.LAYER)), 3.3f);
            addLayer(new Glow<>(this, GLOW, (e, pt) -> 0.12f + 0.06f * Mth.sin((e.tickCount + pt) * 0.2f)
                    + (Math.abs(e.age() - Devorador.ROAR_AT - 6) < 18 && e.state() == Devorador.INTRO ? 0.45f : 0)
                    + (e.exposed() ? 0.7f + 0.15f * Mth.sin((e.tickCount + pt) * 0.25f) : 0)
                    + (e.state() == Devorador.WINDUP && e.attack() == Devorador.PULSE ? 0.5f * Math.min(1, e.stateTick() / 20f) : 0)));
        }

        /**
         * Altura abaixo do chão durante a emergência (blocos), no relógio compartilhado da entidade:
         * escondido no silêncio, tórax sob as lajes enquanto as garras rompem, puxões até a borda,
         * raspão da barriga com um último afundar e a altura recuperada.
         */
        public static float sink(Devorador e, float pt) {
            if (e.state() != Devorador.INTRO) return 0;
            float a = e.age() + pt;
            if (a < 14) return 7f;
            if (a < 42) return Mth.lerp(Mth.clamp((a - 14) / 10f, 0, 1), 7f, 4.2f);
            if (a < 76) {
                float k = (a - 42) / 34f;
                return Mth.lerp(k * k * (3 - 2 * k), 4.2f, 1.3f) + 0.15f * Mth.sin(a * 0.55f) * (1 - k);
            }
            if (a < Devorador.EMERGE) {
                float k = (a - 76) / (Devorador.EMERGE - 76f);
                return 1.3f * (1 - k) + 0.3f * Mth.sin(k * Mth.PI);
            }
            return 0;
        }

        @Override
        public void render(Devorador e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            pose.pushPose();
            pose.translate(0, -sink(e, pt), 0);
            super.render(e, yaw, pt, pose, buf, light);
            pose.popPose();
            debris(e);
        }

        private static int lastDebris = -1;

        /** Na subida, lascas e terra escorrem da carapaça (cliente; uma vez por tick). */
        private static void debris(Devorador e) {
            if (e.state() != Devorador.INTRO || e.tickCount == lastDebris) return;
            lastDebris = e.tickCount;
            int a = e.age();
            if (a < 44 || a > 118) return;
            var lvl = e.level();
            var rock = new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.FALLING_DUST,
                    com.ohm.registry.OhmBlocks.FISSURE_ROCK.get().defaultBlockState());
            var dirt = new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,
                    net.minecraft.world.level.block.Blocks.ROOTED_DIRT.defaultBlockState());
            int n = a > 76 && a < 102 ? 6 : 3;
            for (int i = 0; i < n * com.ohm.client.Graphics.particleScale(); i++) {
                double x = e.getX() + (lvl.random.nextDouble() - 0.5) * 4.5, z = e.getZ() + (lvl.random.nextDouble() - 0.5) * 4.5;
                double y = e.getY() + 1.5 + lvl.random.nextDouble() * 2.5 - sink(e, 0);
                lvl.addParticle(i % 2 == 0 ? rock : dirt, x, y, z, 0, -0.05, 0);
            }
        }

        /** A morte é animada no modelo (patas cedem, tórax desaba): sem o tombo de lado padrão. */
        @Override
        protected float getFlipDegrees(Devorador e) {
            return 0;
        }

        @Override
        protected void scale(Devorador e, PoseStack pose, float pt) {
            pose.scale(1.5f, 1.5f, 1.5f); // presença de chefe; a caixa de colisão segue a do registro
        }

        @Override
        public ResourceLocation getTextureLocation(Devorador e) {
            return TEX;
        }

        @Override
        public boolean shouldRender(Devorador e, net.minecraft.client.renderer.culling.Frustum f, double x, double y, double z) {
            return true;
        }
    }
}
