package com.ohm.client.render;

import com.ohm.OhmMod;
import com.ohm.entity.Garca;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Garça-foice (0.9.5). A queda é um movimento do próprio modelo, então o tombo padrão do jogo fica em zero. */
public final class GarcaRenderer extends MobRenderer<Garca, GarcaModel> {
    private static final ResourceLocation TEX = OhmMod.id("textures/entity/garca_foice.png");

    public GarcaRenderer(EntityRendererProvider.Context ctx) { super(ctx, new GarcaModel(ctx.bakeLayer(GarcaModel.LAYER)), 0.6f); }

    @Override public ResourceLocation getTextureLocation(Garca g) { return TEX; }
    @Override protected float getFlipDegrees(Garca g) { return 0; }
    @Override protected boolean shouldShowName(Garca g) { return false; }
}
