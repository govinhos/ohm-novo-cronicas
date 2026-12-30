package com.ohm.client.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.ohm.OhmMod;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * 0.10.52: as malhas de {@code vfx/malhas.json} em criatura e projétil, pelo desenho comum do jogo, sem Photon. Uma passada opaca, com a luz do lugar, e outra só com o
 * que arde. Quem usa manda a pose; a malha vai de 0 a 1 em y (na lança, a ponta é o zero).
 */
public final class Solid {
    /** Superfície: textura, tom, veio aceso (nulo se não arde) e a cor dele. */
    public record Skin(ResourceLocation tex, int rgb, ResourceLocation vein, int glow) {}
    private static ResourceLocation fx(String n) { return OhmMod.id("textures/fx/vfx_" + n + ".png"); }
    /** Na ordem dos elementos: rocha em brasa, gelo, pedra clara e rocha com tempestade. */
    public static final Skin[] OF = {new Skin(fx("pedra"), 0x6B5850, fx("brasa"), 0xFFB468), new Skin(fx("gelo"), 0xDCF1FF, fx("gelo_veia"), 0xA9D8FF),
            new Skin(fx("pedra"), 0xF2D3A0, fx("lava"), 0x6A5024), new Skin(fx("pedra"), 0xBDB2DC, fx("gelo_veia"), 0xBFA8FF)};
    public static final Skin BLUE = new Skin(fx("gelo"), 0x8FC4FF, fx("gelo_veia"), 0xFFFFFF), BLUE_ROCK = new Skin(fx("pedra"), 0x5C7FC4, fx("gelo_veia"), 0xFFFFFF);

    private Solid() {}

    /** @param which qual das variantes da família @param heat quanto o veio arde, de 0 a 1 */
    public static void draw(PoseStack pose, MultiBufferSource buf, String family, int which, Skin s, int light, float heat) {
        float[][] all;
        try { all = Recipe.mesh(family); } catch (RuntimeException e) { Recipe.broke("malha " + family, e); return; }
        float[] m = all[Math.floorMod(which, all.length)];
        put(pose.last(), buf.getBuffer(RenderType.entityCutoutNoCull(s.tex)), m, s.rgb, light, 1);
        if (s.vein != null && heat > 0.02f) put(pose.last(), buf.getBuffer(RenderType.eyes(s.vein)), m, s.glow, LightTexture.FULL_BRIGHT, heat);
    }

    /** O desenho do jogo pede quadriláteros: o último canto se repete. */
    private static void put(PoseStack.Pose p, VertexConsumer v, float[] m, int rgb, int light, float k) {
        for (int j = 0; j + 26 < m.length; j += 27) for (int c = 0; c < 4; c++) {
            int i = j + Math.min(c, 2) * 9;
            float q = k * (0.6f + 0.4f * m[i + 8]);
            v.addVertex(p, m[i], m[i + 1], m[i + 2]).setColor((int) ((rgb >> 16 & 255) * q), (int) ((rgb >> 8 & 255) * q), (int) ((rgb & 255) * q), 255)
                    .setUv(m[i + 3], m[i + 4]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, m[i + 5], m[i + 6], m[i + 7]);
        }
    }
}
