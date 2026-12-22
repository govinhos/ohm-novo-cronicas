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

    /** 0.9.0: Serah, registradora da Guilda (cabelo preso, casaco azul-petróleo); Garrick, mestre de armas grisalho. */
    public static final OhmProfile SERAH = new OhmProfile("Serah", List.of(1, 0, 2, 0, 3, 1, 5, 0, 0, 0, 1, 1, 0, 2, 2, 1, 0, 0), true);
    public static final OhmProfile GARRICK = new OhmProfile("Garrick", List.of(0, 0, 2, 2, 2, 4, 1, 6, 3, 2, 2, 1, 0, 4, 2, 0, 1, 0), true);

    public SurvivorRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false) {
            @Override
            public void setupAnim(Survivor s, float limb, float amt, float age, float yaw, float pitch) {
                super.setupAnim(s, limb, amt, age, yaw, pitch);
                gesture(this, s, age);
            }
        }, 0.5f);
        addLayer(RaceFeatures.layer(this, new RaceFeatures(ctx.bakeLayer(RaceFeatures.LAYER)), SurvivorRenderer::profile));
        addLayer(new com.ohm.client.render.art.GearLayer<>(this, ctx.bakeLayer(com.ohm.client.render.art.GearLayer.LAYER), SurvivorRenderer::gear));
    }

    /** Silhuetas (0.6.1): Tess de casaco vinho e cachos, Tessa de trança e braçadeiras, Hale de capuz azul-petróleo e barba. */
    public static java.util.EnumSet<com.ohm.client.render.art.GearLayer.Piece> gear(Survivor s) {
        return switch (s.role()) {
            case TESS -> java.util.EnumSet.of(com.ohm.client.render.art.GearLayer.Piece.WINE_COAT, com.ohm.client.render.art.GearLayer.Piece.CURLS,
                    com.ohm.client.render.art.GearLayer.Piece.SATCHEL);
            case TESSA -> java.util.EnumSet.of(com.ohm.client.render.art.GearLayer.Piece.BRAID, com.ohm.client.render.art.GearLayer.Piece.BRACERS);
            case FERIDO -> java.util.EnumSet.of(com.ohm.client.render.art.GearLayer.Piece.CAP);
            case SERAH -> java.util.EnumSet.of(com.ohm.client.render.art.GearLayer.Piece.TEAL_CLOAK, com.ohm.client.render.art.GearLayer.Piece.SATCHEL);
            case GARRICK -> java.util.EnumSet.of(com.ohm.client.render.art.GearLayer.Piece.APRON, com.ohm.client.render.art.GearLayer.Piece.BRACERS,
                    com.ohm.client.render.art.GearLayer.Piece.BEARD);
            // Hale: capuz e manto azul-petróleo, barba, luvas (prancha caravana) — o mesmo do banco da carruagem.
            default -> java.util.EnumSet.of(com.ohm.client.render.art.GearLayer.Piece.TEAL_HOOD, com.ohm.client.render.art.GearLayer.Piece.TEAL_CLOAK,
                    com.ohm.client.render.art.GearLayer.Piece.BEARD);
        };
    }

    public static OhmProfile profile(Survivor s) {
        return switch (s.role()) {
            case TESSA -> TESSA;
            case TESS -> TESS;
            case FERIDO -> FERIDO;
            case SERAH -> SERAH;
            case GARRICK -> GARRICK;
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
        // Interior da carroça (doc 006): a luz quente das lanternas alcança os rostos, mesmo no canto.
        if (inWagonInterior()) light = Math.max(light & 0xFFFF, 0xD0) | (light & 0xFFFF0000);
        // 0.7.0 (doc 015 §5, 0–2 s): o reflexo frio da estrela atravessa o rosto de Tess (pulso de luz que sobe e cai).
        float fg = s.role() == Survivor.Role.TESS ? com.ohm.client.cinema.Cinema.faceGlint(pt) : -1;
        if (fg >= 0) {
            int bl = Math.round(0xD0 + (0xF0 - 0xD0) * net.minecraft.util.Mth.sin(fg * net.minecraft.util.Mth.PI));
            light = Math.max(light & 0xFFFF, bl) | 0x00F00000;
        }
        super.render(s, yaw, pt, pose, buf, light);
        if (s.role() == Survivor.Role.TESS) glint(s, pt, pose, buf);
    }

    /** Doc 008 §2: um reflexo frio corre pela fivela de Tess quando o risco passa lá fora. */
    private static void glint(Survivor s, float pt, PoseStack pose, MultiBufferSource buf) {
        float g = com.ohm.client.cinema.Cinema.buckleGlint(pt);
        if (g < 0 || !inWagonInterior()) return;
        float yaw = net.minecraft.util.Mth.rotLerp(pt, s.yBodyRotO, s.yBodyRot) * net.minecraft.util.Mth.DEG_TO_RAD;
        float fx = -net.minecraft.util.Mth.sin(yaw), fz = net.minecraft.util.Mth.cos(yaw), rx = -fz, rz = fx;
        float h = 0.9375f * Catalog.heightScale(TESS);
        float off = (g - 0.5f) * 0.16f, cy = 0.80f * h, cf = 0.215f;
        float a = net.minecraft.util.Mth.sin(g * net.minecraft.util.Mth.PI) * 0.95f;
        com.mojang.blaze3d.vertex.VertexConsumer vc = buf.getBuffer(net.minecraft.client.renderer.RenderType.lightning());
        org.joml.Matrix4f m = pose.last().pose();
        float cx = fx * cf + rx * off, cz = fz * cf + rz * off, w = 0.018f, t = 0.05f;
        float[][] q = {{cx - rx * w - rx * 0.02f, cy - t, cz - rz * w - rz * 0.02f}, {cx + rx * w - rx * 0.02f, cy - t, cz + rz * w - rz * 0.02f},
                {cx + rx * w + rx * 0.02f, cy + t, cz + rz * w + rz * 0.02f}, {cx - rx * w + rx * 0.02f, cy + t, cz - rz * w + rz * 0.02f}};
        for (int i = 0; i < 4; i++) vc.addVertex(m, q[i][0], q[i][1], q[i][2]).setColor(0.95f, 0.97f, 1f, a);
        for (int i = 3; i >= 0; i--) vc.addVertex(m, q[i][0], q[i][1], q[i][2]).setColor(0.95f, 0.97f, 1f, a);
    }

    static boolean inWagonInterior() {
        return com.ohm.client.cinema.Cinema.masked();
    }

    /** 0.7.2: na viagem ninguém fala; Tess segura a bolsa e ergue o rosto quando a luz atravessa a lona. */
    static void gesture(PlayerModel<Survivor> m, Survivor s, float age) {
        if (!inWagonInterior() || s.role() != Survivor.Role.TESS) return;
        float g = com.ohm.client.cinema.Cinema.faceGlint(0);
        if (g < 0) return;
        m.head.xRot -= 0.25f * net.minecraft.util.Mth.sin(g * net.minecraft.util.Mth.PI);
        m.hat.copyFrom(m.head);
    }

    @Override
    protected void scale(Survivor s, PoseStack pose, float pt) {
        OhmProfile p = profile(s);
        float w = Catalog.widthScale(p), h = Catalog.heightScale(p);
        pose.scale(0.9375f * w, 0.9375f * h, 0.9375f * w);
    }
}
