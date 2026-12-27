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
        event.registerLayerDefinition(DevoradorModel.LAYER, com.ohm.client.render.bb.DevoradorMalha::create);
        event.registerLayerDefinition(com.ohm.client.render.art.GearLayer.LAYER, com.ohm.client.render.art.GearLayer::create);
        event.registerLayerDefinition(BonecoRenderer.LAYER, BonecoRenderer::create);
        event.registerLayerDefinition(JavaliModel.LAYER, com.ohm.client.render.bb.JavaliMalha::create);
        event.registerLayerDefinition(GarcaModel.LAYER, com.ohm.client.render.bb.GarcaMalha::create);
        Bichos.layers(event);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(OhmEntities.RASTEJANTE.get(), Crawler::new);
        event.registerEntityRenderer(OhmEntities.DEVORADOR.get(), Devourer::new);
        event.registerEntityRenderer(OhmEntities.SURVIVOR.get(), SurvivorRenderer::new);
        event.registerEntityRenderer(OhmEntities.MORADOR.get(), MoradorRenderer::new);
        event.registerEntityRenderer(OhmEntities.SEAT.get(), NoopRenderer::new);
        event.registerEntityRenderer(OhmEntities.BRUMA.get(), BrumaRenderer::new);
        event.registerEntityRenderer(OhmEntities.BONECO.get(), BonecoRenderer::new);
        event.registerEntityRenderer(OhmEntities.BILHETE.get(), BilheteRenderer::new);
        event.registerEntityRenderer(OhmEntities.ORBE.get(), Materias.Atirado::new);
        event.registerEntityRenderer(OhmEntities.ELEMENTAL.get(), Materias.Vivo::new);
        event.registerEntityRenderer(OhmEntities.JAVALI.get(), JavaliRenderer::new);
        event.registerEntityRenderer(OhmEntities.GARCA.get(), GarcaRenderer::new);
        Bichos.renderers(event);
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
                    return base + e.stateAge(pt) / e.prepOf(Rastejante.CHARGE);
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

        /** Saída de baixo da estrada (doc 006): sobe do chão inclinado, a barriga por último. */
        @Override
        public void render(Rastejante e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            float b = e.buried(pt);
            if (b >= 0.999f) return;
            pose.pushPose();
            pose.translate(0, -1.3f * b, 0);
            super.render(e, yaw, pt, pose, buf, light);
            pose.popPose();
        }
    }

    public static final class Devourer extends MobRenderer<Devorador, DevoradorModel> {
        private static final ResourceLocation TEX = OhmMod.id("textures/entity/devorador_ecos.png");
        private static final ResourceLocation GLOW = OhmMod.id("textures/entity/devorador_ecos_brilho.png");

        public Devourer(EntityRendererProvider.Context ctx) {
            super(ctx, new DevoradorModel(ctx.bakeLayer(DevoradorModel.LAYER)), 3.3f);
            addLayer(new Glow<>(this, GLOW, (e, pt) -> e.fallen(pt) > 0 ? 0.6f * (1 - e.fallen(pt) / 26f) : 0.12f + 0.06f * Mth.sin((e.tickCount + pt) * 0.2f)
                    + (Math.abs(e.age() - Devorador.ROAR_AT - 4) < 14 && e.state() == Devorador.INTRO ? 0.45f : 0)
                    + (e.exposed() ? 0.7f + 0.15f * Mth.sin((e.tickCount + pt) * 0.25f) : 0)
                    + (e.state() == Devorador.WINDUP && (e.attack() == Devorador.PULSE || e.attack() == Devorador.CHOIR) ? 0.5f * Math.min(1, e.stateTick() / 20f) : 0)));
        }

        /**
         * Altura abaixo do chão durante a emergência (blocos), no relógio compartilhado da entidade:
         * escondido no silêncio, tórax sob as lajes enquanto as garras rompem, puxões até a borda,
         * raspão da barriga com um último afundar e a altura recuperada.
         */
        public static float sink(Devorador e, float pt) {
            if (e.state() != Devorador.INTRO) return 0;
            float a = e.age() + pt;
            // Os ganchos do movimento EMERSAO ficam presos na borda por esta mesma conta (`borda`, em tools/blender/chefes.py): mudou aqui, mude lá.
            if (a < Devorador.ROOTS_END) return 7f; // escondido; as raízes sobem sozinhas
            if (a < Devorador.HOOK_A) return Mth.lerp((a - Devorador.ROOTS_END) / (float) (Devorador.HOOK_A - Devorador.ROOTS_END), 7f, 5.6f);
            if (a < Devorador.HOOKS_END) return Mth.lerp((a - Devorador.HOOK_A) / (float) (Devorador.HOOKS_END - Devorador.HOOK_A), 5.6f, 4.2f);
            if (a >= Devorador.EMERGE) return 0;
            float k = (a - Devorador.HOOKS_END) / (float) (Devorador.EMERGE - Devorador.HOOKS_END);
            return 4.2f * (1 - k * k * (3 - 2 * k));
        }

        @Override
        public void render(Devorador e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
            pose.pushPose();
            pose.translate(0, -sink(e, pt), 0);
            int fall = e.deathTime;
            if (e.wild()) { e.hidden = fall; e.deathTime = 0; } // na Arena a queda é cena: sem a tinta vermelha do jogo
            try { super.render(e, yaw, pt, pose, buf, light); }
            finally { e.deathTime = fall; e.hidden = 0; }
            pose.popPose();
            debris(e);
        }

        private static int lastDebris = -1;

        /** Na subida, lascas e terra escorrem da carapaça (cliente; uma vez por tick). */
        private static void debris(Devorador e) {
            if (e.state() != Devorador.INTRO || e.tickCount == lastDebris) return;
            lastDebris = e.tickCount;
            int a = e.age();
            if (a < Devorador.HOOK_A || a > Devorador.EMERGE) return;
            if (com.ohm.client.Graphics.quality() <= 0) return; // qualidade baixa: sem lascas pequenas
            var lvl = e.level();
            var rock = new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.FALLING_DUST,
                    com.ohm.registry.OhmBlocks.FISSURE_ROCK.get().defaultBlockState());
            var dirt = new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,
                    net.minecraft.world.level.block.Blocks.ROOTED_DIRT.defaultBlockState());
            int n = a > Devorador.HOOKS_END ? 6 : 3;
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
