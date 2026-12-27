package com.ohm.client.avatar;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ohm.client.ClientState;
import com.ohm.client.render.NharBody;
import com.ohm.profile.OhmProfile;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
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
        model = new com.ohm.client.render.Flask.Body(ctx.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)); // 0.10.36: fora do Epic Fight, o braço também leva o frasco à boca
        addLayer(new RaceFeatures.HeadTraits(this, feats));
        addLayer(new RaceFeatures.BodyTraits(this, feats));
        addLayer(new NharBody.Back(this)); // 0.10.8: o corpo de Nhar, uma camada por articulação
        addLayer(new NharBody.ArmRight(this));
        addLayer(new NharBody.ArmLeft(this));
        addLayer(new NharBody.ForeRight(this));
        addLayer(new NharBody.ForeLeft(this));
        addLayer(new com.ohm.client.render.Flask(this));
    }

    /**
     * Quem desenha o corpo? O Epic Fight faz tudo dentro de {@code RenderLivingEvent.Pre} e cancela o resto; o corpo do jogo
     * passa por {@link #scale} antes das camadas. Assim cada traço sai uma vez, na pose certa.
     */
    @Override
    public void render(AbstractClientPlayer player, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        com.ohm.compat.EpicFightLooks.attach(player);
        RaceFeatures.Traits.animated = true;
        try {
            super.render(player, yaw, partial, pose, buffers, light);
        } finally {
            RaceFeatures.Traits.animated = false;
        }
    }

    @Override
    protected void scale(AbstractClientPlayer player, PoseStack pose, float partial) {
        RaceFeatures.Traits.animated = false;
        super.scale(player, pose, partial);
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractClientPlayer player) {
        OhmProfile p = ClientState.profileOf(player.getUUID());
        return p != null ? SkinPainter.texture(p) : super.getTextureLocation(player);
    }
}
