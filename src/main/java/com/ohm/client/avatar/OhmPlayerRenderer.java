package com.ohm.client.avatar;

import com.ohm.client.ClientState;
import com.ohm.profile.OhmProfile;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * O viajante desenhado a partir do perfil: pele pintada e traços do povo. Altura e compleição entram em
 * {@link AvatarHooks}, antes do desenho: o Epic Fight usa o próprio modelo e nunca chama {@code scale} daqui (0.9.1).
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
}
