package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ohm.OhmMod;
import com.ohm.client.render.bb.BadaloChefe;
import com.ohm.client.render.bb.BadaloMalha;
import com.ohm.client.render.bb.CabraMalha;
import com.ohm.client.render.bb.CervoMalha;
import com.ohm.client.render.bb.DorsoChefe;
import com.ohm.client.render.bb.DorsoMalha;
import com.ohm.client.render.bb.EzranChefe;
import com.ohm.client.render.bb.EzranMalha;
import com.ohm.client.render.bb.IvenChefe;
import com.ohm.client.render.bb.IvenMalha;
import com.ohm.client.render.bb.MulaMalha;
import com.ohm.client.render.bb.RodaChefe;
import com.ohm.client.render.bb.RodaMalha;
import com.ohm.entity.Colosso;
import com.ohm.entity.Manso;
import com.ohm.registry.OhmEntities;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Criaturas que usam só o que o Blockbench exporta: uma linha de camada e uma de desenho para cada. */
final class Bichos {
    private static final ModelLayerLocation DORSO = layer("dorso_cobre"), RODA = layer("quebra_rodas"), BADALO = layer("ultimo_badalo"), IVEN = layer("iven_duelista_veu"), EZRAN = layer("ezran_manto"),
            MULA = layer("mula_merrow"), CABRA = layer("cabra_haldrik"), CERVO = layer("cervo_campanario");

    private Bichos() {}

    private static ModelLayerLocation layer(String id) { return new ModelLayerLocation(OhmMod.id(id), "main"); }
    private static ResourceLocation skin(ModelLayerLocation l) { return OhmMod.id("textures/entity/" + l.getModel().getPath() + ".png"); }

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DORSO, DorsoMalha::create);
        event.registerLayerDefinition(RODA, RodaMalha::create);
        event.registerLayerDefinition(BADALO, BadaloMalha::create);
        event.registerLayerDefinition(IVEN, IvenMalha::create);
        event.registerLayerDefinition(EZRAN, EzranMalha::create);
        event.registerLayerDefinition(MULA, MulaMalha::create);
        event.registerLayerDefinition(CABRA, CabraMalha::create);
        event.registerLayerDefinition(CERVO, CervoMalha::create);
    }

    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(OhmEntities.DORSO.get(), c -> new Grande<>(c, DORSO, 1.9f, new ColossoModel.Moves(
                DorsoMalha.RESPIRA, DorsoMalha.ANDA, DorsoMalha.QUEBRADA, DorsoMalha.VIRADO, DorsoMalha.MORTE, 4f, new ColossoModel.Second(DorsoChefe.MUDA, DorsoChefe.MUDADO, null),
                DorsoMalha.SINO_DE_MINA, DorsoMalha.CINZEL, DorsoMalha.BOLA, DorsoMalha.RICOCHETE, DorsoChefe.FORQUILHA, DorsoChefe.DESCARGA, DorsoChefe.TESTADA,
                DorsoChefe.TOMBO, DorsoChefe.LASCAS, DorsoChefe.ESPINHOS, DorsoChefe.BROCA)));
        event.registerEntityRenderer(OhmEntities.RODA.get(), c -> new Grande<com.ohm.entity.QuebraRodas>(c, RODA, 4.4f, new ColossoModel.Moves(
                RodaChefe.RESPIRA, RodaChefe.ANDA, RodaChefe.QUEBRADA, RodaChefe.EXPOSTO, RodaChefe.MORTE, 2.3f, new ColossoModel.Second(RodaChefe.VIRADA, RodaChefe.PARTIDO, RodaChefe.ENCAIXE),
                RodaChefe.PINCA, RodaChefe.RODA_SOLTA, RodaChefe.VAZANTE, RodaChefe.REBOTE, RodaChefe.ARRANCADA, RodaChefe.CHEIA, RodaChefe.SULCO, RodaChefe.EIXO,
                RodaChefe.BOTE, RodaChefe.CASCALHO, RodaChefe.RODA_VIVA, RodaChefe.CEIFA)).glowing("quebra_rodas"));
        event.registerEntityRenderer(OhmEntities.BADALO.get(), c -> new Grande<>(c, BADALO, 4.6f, new ColossoModel.Moves(
                BadaloMalha.RESPIRA, BadaloMalha.ANDA, BadaloMalha.QUEBRADA, BadaloMalha.QUEBRADA, BadaloMalha.MORTE, 1.1f, new ColossoModel.Second(BadaloChefe.VIRADA, BadaloChefe.SOLTO, null),
                BadaloMalha.CONTRAPESO, BadaloMalha.CORDA_TENSA, BadaloMalha.DOBRE, BadaloChefe.PENDULO, BadaloMalha.BADALADA, BadaloChefe.BOCA, BadaloChefe.TOQUE_PARTIDO, BadaloChefe.RETORNO,
                BadaloChefe.PASSO, BadaloChefe.ESTILHACOS, BadaloChefe.SACUDIDA, BadaloChefe.REVOADA)));
        event.registerEntityRenderer(OhmEntities.IVEN.get(), c -> new Grande<>(c, IVEN, 0.5f, new ColossoModel.Moves(
                IvenChefe.VIGILIA, IvenChefe.ANDA, IvenChefe.QUEBRADA, IvenChefe.PRESO, IvenChefe.RENDICAO, 1.7f, new ColossoModel.Second(null, null, IvenChefe.DESARMADO),
                IvenChefe.RUBRICA, IvenChefe.REVES, IvenChefe.TERCEIRA, IvenChefe.GIRO, IvenChefe.COBRANCA, IvenChefe.FREIA, IvenChefe.VIRADA, IvenChefe.CRAVA, IvenChefe.RESVALA, IvenChefe.RASTEIRA,
                IvenChefe.VEU_LADO, IvenChefe.VEU_CIMA, IvenChefe.BILHETES, IvenChefe.GUARDA, IvenChefe.REBATE, IvenChefe.TRAVESSIA, IvenChefe.ESTOCADA, IvenChefe.GIRO, IvenChefe.TRAVESSIA)));
        event.registerEntityRenderer(OhmEntities.EZRAN.get(), c -> new Grande<com.ohm.entity.Ezran>(c, EZRAN, 0.7f, new ColossoModel.Moves(
                EzranChefe.VIGILIA, EzranChefe.ANDA, EzranChefe.QUEBRADA, EzranChefe.CAIDO, EzranChefe.MORTE, 2.2f, new ColossoModel.Second(EzranChefe.VIRADA, EzranChefe.JUNCAO, EzranChefe.QUEBRADA),
                EzranChefe.LINGUA, EzranChefe.BRASAS, EzranChefe.PUNHO_BRASA, EzranChefe.ESPINHAL, EzranChefe.LANCAS, EzranChefe.GEADA, EzranChefe.MONOLITO, EzranChefe.SISMO, EzranChefe.PUNHO_PEDRA, EzranChefe.RAIOS,
                EzranChefe.PASSO, EzranChefe.PALMA, EzranChefe.REPULSA, EzranChefe.VAPOR, EzranChefe.MAGMA, EzranChefe.NEVASCA, EzranChefe.ROCHEDOS, EzranChefe.ELEMENTAIS, EzranChefe.CONJUNCAO, EzranChefe.CONJUNCAO, EzranChefe.SISMO, EzranChefe.BRASAS, EzranChefe.NEVASCA))
                .robed(com.ohm.entity.Ezran::robe, com.ohm.entity.Ezran::wasRobe, com.ohm.entity.Ezran::dyed, i -> "ezran_" + com.ohm.entity.Ezran.robeName(i), com.ohm.entity.Ezran.ROBES));
        event.registerEntityRenderer(OhmEntities.MULA.get(), c -> new Calmo(c, MULA, MulaMalha.RESPIRA, MulaMalha.ANDA));
        event.registerEntityRenderer(OhmEntities.CABRA.get(), c -> new Calmo(c, CABRA, CabraMalha.RESPIRA, CabraMalha.ANDA));
        event.registerEntityRenderer(OhmEntities.CERVO.get(), c -> new Calmo(c, CERVO, CervoMalha.RESPIRA, CervoMalha.ANDA));
    }

    /** A queda é um movimento do próprio modelo, então o tombo padrão do jogo fica em zero. */
    private static final class Grande<T extends Colosso> extends MobRenderer<T, ColossoModel<T>> {
        private final ResourceLocation skin;
        Grande(EntityRendererProvider.Context c, ModelLayerLocation l, float shadow, ColossoModel.Moves m) {
            super(c, new ColossoModel<>(c.bakeLayer(l), m), shadow);
            skin = skin(l);
        }
        /** Olhos, goela e veios acesos ({@code <nome>_brilho.png}): fracos em repouso, sobem enquanto ele arma o golpe e pulsam com ele aberto. */
        Grande<T> glowing(String name) {
            addLayer(new EntityRenderers.Glow<>(this, com.ohm.OhmMod.id("textures/entity/" + name + "_brilho.png"), (e, pt) -> e.fallen() > 0 ? 0.5f * Math.max(0, 1 - (e.fallen() + pt) / (e.firm() ? 70f : 24f)) * (e.firm() && e.fallen() < Colosso.REEL ? 1 + 0.5f * net.minecraft.util.Mth.sin((e.fallen() + pt) * 1.3f) : 1)
                    : e.exposed() ? 0.75f + 0.2f * net.minecraft.util.Mth.sin((e.tickCount + pt) * 0.4f)
                    : 0.32f + 0.08f * net.minecraft.util.Mth.sin((e.tickCount + pt) * 0.12f) + (e.state() == com.ohm.entity.Fera.PREP ? 0.45f * Math.min(1, e.stateAge(pt) / (e.beat(e.attack()).prep() * 0.55f)) : e.state() == com.ohm.entity.Fera.ACTIVE ? 0.45f : 0)));
            return this;
        }
        private java.util.function.ToIntFunction<T> robe;
        private ResourceLocation[] robes;
        /** 0.10.39: o corpo troca de pintura inteira durante a luta. A nova aparece por baixo da antiga, que se apaga; o brilho é o da nova. */
        Grande<T> robed(java.util.function.ToIntFunction<T> now, java.util.function.ToIntFunction<T> was, java.util.function.BiFunction<T, Float, Float> dyed, java.util.function.IntFunction<String> name, int n) {
            robe = now;
            robes = new ResourceLocation[n];
            ResourceLocation[] glow = new ResourceLocation[n];
            for (int i = 0; i < n; i++) { robes[i] = OhmMod.id("textures/entity/" + name.apply(i) + ".png"); glow[i] = OhmMod.id("textures/entity/" + name.apply(i) + "_brilho.png"); }
            addLayer(new net.minecraft.client.renderer.entity.layers.RenderLayer<>(this) {
                @Override
                public void render(PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buf, int light, T e, float limb, float amt, float pt, float age, float yaw, float pitch) {
                    float k = dyed.apply(e, pt);
                    int over = net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;
                    if (k < 1) getParentModel().renderToBuffer(pose, buf.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucent(robes[was.applyAsInt(e)])), light, over, (int) ((1 - k) * 255) << 24 | 0xFFFFFF);
                    boolean busy = e.busy();
                    float g = e.fallen() > 0 ? Math.max(0, 0.6f - (e.fallen() + pt) / 90f) : (busy ? 0.95f : e.exposed() ? 0.3f : 0.6f) + 0.12f * net.minecraft.util.Mth.sin((e.tickCount + pt) * (busy ? 0.5f : 0.13f)) + (1 - k) * 0.4f;
                    int c = (int) (net.minecraft.util.Mth.clamp(g, 0, 1) * 255);
                    if (c > 3) getParentModel().renderToBuffer(pose, buf.getBuffer(net.minecraft.client.renderer.RenderType.eyes(glow[robe.applyAsInt(e)])), 0xF000F0, over, 0xFF000000 | c << 16 | c << 8 | c);
                    if (e instanceof com.ohm.entity.Ezran z) Sinais.draw(z, getParentModel(), k, pt, pose, buf, light); // 0.10.41: o elemento também muda o corpo
                }
            });
            return this;
        }
        @Override public ResourceLocation getTextureLocation(T e) { return robe == null ? skin : robes[robe.applyAsInt(e)]; }
        @Override
        public void render(T e, float yaw, float pt, PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buf, int light) {
            net.minecraft.world.phys.Vec3 way = e.path(pt); // 0.10.31: na entrada ele chega de cima ou de baixo; 0.10.41: também de lado e andando
            if (way == null) return;
            pose.pushPose();
            pose.translate(way.x, way.y, way.z);
            float turn = e.swerve(pt);
            if (turn != 0) pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-turn));
            int fall = e.deathTime;
            if (e.firm()) { e.hidden = fall; e.deathTime = 0; } // o jogo pinta de vermelho quem tem deathTime: numa cena longa, não
            try { super.render(e, yaw, pt, pose, buf, light); }
            finally { e.deathTime = fall; e.hidden = 0; }
            pose.popPose();
            if (e instanceof com.ohm.entity.Iven i && i.isAlive()) Fios.draw(i, model, skin, pt, pose, buf);
            PecasSoltas.draw(e, model, skin, pt, pose, buf);
        }
        /** Na segunda fase parte dele anda longe do corpo: sai da tela só quando os dois saem, então ele fica sempre. */
        @Override
        public boolean shouldRender(T e, net.minecraft.client.renderer.culling.Frustum view, double x, double y, double z) {
            if (e.state() == com.ohm.entity.Fera.ENTERING) return e.path(1) != null;
            return super.shouldRender(e, view, x, y, z) || (e.late() || e.peril() != 0) && e.shouldRender(x, y, z);
        }
        @Override protected void scale(T e, PoseStack pose, float pt) { pose.scale(e.size(), e.size(), e.size()); }
        @Override protected float getFlipDegrees(T e) { return 0; }
        @Override protected float getShadowRadius(T e) { double up = e.drop(1); return up < 0 || e.entering() && e.entrance() != com.ohm.entity.Palco.Entrance.FALL ? 0 : super.getShadowRadius(e) * (float) Math.max(0, 1 - up / 34); }
        @Override protected boolean shouldShowName(T e) { return false; }
    }

    private static final class Calmo extends MobRenderer<Manso, MansoModel> {
        private final ResourceLocation skin;
        Calmo(EntityRendererProvider.Context c, ModelLayerLocation l, AnimationDefinition breathe, AnimationDefinition walk) {
            super(c, new MansoModel(c.bakeLayer(l), breathe, walk), 0.7f);
            skin = skin(l);
        }
        @Override public ResourceLocation getTextureLocation(Manso e) { return skin; }
        @Override protected boolean shouldShowName(Manso e) { return false; }
    }
}
