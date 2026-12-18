package com.ohm.client.avatar;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ohm.client.ClientState;
import com.ohm.profile.Catalog;
import com.ohm.profile.OhmProfile;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * O viajante desenhado a partir do perfil: pele pintada, traços do povo e escala visual
 * (altura e compleição; a caixa de colisão não muda — PROPOSTA de equidade no combate).
 */
public class OhmPlayerRenderer extends PlayerRenderer {
    public OhmPlayerRenderer(EntityRendererProvider.Context ctx, RaceFeatures feats) {
        super(ctx, false);
        addLayer(RaceFeatures.layer(this, feats, pl -> ClientState.profileOf(pl.getUUID())));
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractClientPlayer player) {
        OhmProfile p = ClientState.profileOf(player.getUUID());
        return p != null ? SkinPainter.texture(p) : super.getTextureLocation(player);
    }

    @Override
    protected void scale(AbstractClientPlayer player, PoseStack pose, float partial) {
        super.scale(player, pose, partial);
        OhmProfile p = ClientState.profileOf(player.getUUID());
        if (p != null) {
            float w = Catalog.widthScale(p), h = Catalog.heightScale(p);
            pose.scale(w, h, w);
        }
    }
}
