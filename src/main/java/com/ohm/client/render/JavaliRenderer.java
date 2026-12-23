package com.ohm.client.render;

import com.ohm.OhmMod;
import com.ohm.entity.Javali;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Javali do Sulco (0.9.1, malha nova na 0.9.7). A queda é um movimento do próprio modelo, então o tombo padrão fica em zero. */
public final class JavaliRenderer extends MobRenderer<Javali, JavaliModel> {
    private static final ResourceLocation TEX = OhmMod.id("textures/entity/javali_sulco.png");

    public JavaliRenderer(EntityRendererProvider.Context ctx) { super(ctx, new JavaliModel(ctx.bakeLayer(JavaliModel.LAYER)), 0.95f); }

    @Override public ResourceLocation getTextureLocation(Javali j) { return TEX; }
    @Override protected float getFlipDegrees(Javali j) { return 0; }
    @Override protected boolean shouldShowName(Javali j) { return false; }
}
