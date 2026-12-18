package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ohm.client.avatar.RaceFeatures;
import com.ohm.client.avatar.SkinPainter;
import com.ohm.entity.Survivor;
import com.ohm.profile.Catalog;
import com.ohm.profile.OhmProfile;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/** Tessa (condutora) e Hale (mercador): mesmo sistema de pele e traços do viajante. */
public class SurvivorRenderer extends HumanoidMobRenderer<Survivor, PlayerModel<Survivor>> {
    //                                       apr raça alt comp pele olhos cab corC barba marc roupa det ori ant pred mot traço manto
    public static final OhmProfile TESSA = new OhmProfile("Tessa", List.of(1, 0, 3, 0, 4, 3, 4, 0, 0, 1, 0, 0, 0, 5, 3, 0, 0, 1), true);
    public static final OhmProfile TESS = new OhmProfile("Tess", List.of(0, 0, 2, 1, 2, 2, 3, 2, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0), true);
    public static final OhmProfile FERIDO = new OhmProfile("Ferido", List.of(1, 0, 1, 2, 1, 1, 2, 1, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0), true);
    public static final OhmProfile HALE = new OhmProfile("Hale", List.of(0, 2, 2, 2, 2, 1, 1, 6, 3, 0, 3, 2, 4, 3, 3, 1, 0, 0), true);

    public SurvivorRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        addLayer(RaceFeatures.layer(this, new RaceFeatures(ctx.bakeLayer(RaceFeatures.LAYER)), SurvivorRenderer::profile));
        addLayer(new com.ohm.client.render.art.GearLayer<>(this, ctx.bakeLayer(com.ohm.client.render.art.GearLayer.LAYER), SurvivorRenderer::gear));
    }

    /** Silhuetas (0.6.0): Tess viajante de capa e bolsa, Tessa de trança e braçadeiras, Hale de chapéu e cachecol. */
    public static java.util.EnumSet<com.ohm.client.render.art.GearLayer.Piece> gear(Survivor s) {
        return switch (s.role()) {
            case TESS -> java.util.EnumSet.of(com.ohm.client.render.art.GearLayer.Piece.CAPE, com.ohm.client.render.art.GearLayer.Piece.SATCHEL);
            case TESSA -> java.util.EnumSet.of(com.ohm.client.render.art.GearLayer.Piece.BRAID, com.ohm.client.render.art.GearLayer.Piece.BRACERS);
            case FERIDO -> java.util.EnumSet.of(com.ohm.client.render.art.GearLayer.Piece.CAP);
            default -> java.util.EnumSet.of(com.ohm.client.render.art.GearLayer.Piece.WIDE_HAT, com.ohm.client.render.art.GearLayer.Piece.SCARF);
        };
    }

    public static OhmProfile profile(Survivor s) {
        return switch (s.role()) {
            case TESSA -> TESSA;
            case TESS -> TESS;
            case FERIDO -> FERIDO;
            default -> HALE;
        };
    }

    @Override
    public ResourceLocation getTextureLocation(Survivor s) {
        return SkinPainter.texture(profile(s));
    }

    @Override
    public void render(Survivor s, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        model.riding = s.sitting();
        super.render(s, yaw, pt, pose, buf, light);
    }

    @Override
    protected void scale(Survivor s, PoseStack pose, float pt) {
        OhmProfile p = profile(s);
        float w = Catalog.widthScale(p), h = Catalog.heightScale(p);
        pose.scale(0.9375f * w, 0.9375f * h, 0.9375f * w);
    }
}
