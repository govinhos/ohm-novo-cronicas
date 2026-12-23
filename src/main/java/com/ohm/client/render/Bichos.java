package com.ohm.client.render;

import com.ohm.OhmMod;
import com.ohm.client.render.bb.BadaloMalha;
import com.ohm.client.render.bb.CabraMalha;
import com.ohm.client.render.bb.CervoMalha;
import com.ohm.client.render.bb.DorsoMalha;
import com.ohm.client.render.bb.MulaMalha;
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
    private static final ModelLayerLocation DORSO = layer("dorso_cobre"), RODA = layer("quebra_rodas"), BADALO = layer("ultimo_badalo"),
            MULA = layer("mula_merrow"), CABRA = layer("cabra_haldrik"), CERVO = layer("cervo_campanario");

    private Bichos() {}

    private static ModelLayerLocation layer(String id) { return new ModelLayerLocation(OhmMod.id(id), "main"); }
    private static ResourceLocation skin(ModelLayerLocation l) { return OhmMod.id("textures/entity/" + l.getModel().getPath() + ".png"); }

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DORSO, DorsoMalha::create);
        event.registerLayerDefinition(RODA, RodaMalha::create);
        event.registerLayerDefinition(BADALO, BadaloMalha::create);
        event.registerLayerDefinition(MULA, MulaMalha::create);
        event.registerLayerDefinition(CABRA, CabraMalha::create);
        event.registerLayerDefinition(CERVO, CervoMalha::create);
    }

    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(OhmEntities.DORSO.get(), c -> new Grande<>(c, DORSO, 1.4f, new ColossoModel.Moves(
                DorsoMalha.RESPIRA, DorsoMalha.ANDA, DorsoMalha.QUEBRADA, DorsoMalha.MORTE, 2.2f, DorsoMalha.SINO_DE_MINA, DorsoMalha.CINZEL)));
        event.registerEntityRenderer(OhmEntities.RODA.get(), c -> new Grande<>(c, RODA, 2.2f, new ColossoModel.Moves(
                RodaMalha.RESPIRA, RodaMalha.ANDA, RodaMalha.QUEBRADA, RodaMalha.MORTE, 2f, RodaMalha.PINCA, RodaMalha.RODA_SOLTA, RodaMalha.VAZANTE, RodaMalha.REBOTE)));
        event.registerEntityRenderer(OhmEntities.BADALO.get(), c -> new Grande<>(c, BADALO, 2.2f, new ColossoModel.Moves(
                BadaloMalha.RESPIRA, BadaloMalha.ANDA, BadaloMalha.QUEBRADA, BadaloMalha.MORTE, 1.8f, BadaloMalha.CONTRAPESO, BadaloMalha.CORDA_TENSA, BadaloMalha.DOBRE, BadaloMalha.CORDA_PARTIDA)));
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
        @Override public ResourceLocation getTextureLocation(T e) { return skin; }
        @Override protected float getFlipDegrees(T e) { return 0; }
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
