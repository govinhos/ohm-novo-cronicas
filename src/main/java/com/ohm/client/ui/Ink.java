package com.ohm.client.ui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.ohm.OhmMod;
import com.ohm.campaign.Quest;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** Formas redondas da interface (0.9.1): disco, aro, arco de tempo e seta. O jogo só desenha retângulos. */
public final class Ink {
    private Ink() {}

    private static BufferBuilder begin(VertexFormat.Mode mode) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        return Tesselator.getInstance().begin(mode, DefaultVertexFormat.POSITION_COLOR);
    }

    /** Disco cheio. A volta segue o sentido que a interface não descarta. */
    public static void disc(GuiGraphics g, float cx, float cy, float r, int color) {
        g.flush();
        Matrix4f m = g.pose().last().pose();
        BufferBuilder b = begin(VertexFormat.Mode.TRIANGLE_FAN);
        b.addVertex(m, cx, cy, 0).setColor(color);
        for (int i = 0; i <= 64; i++) {
            float a = i * Mth.TWO_PI / 64;
            b.addVertex(m, cx - Mth.sin(a) * r, cy - Mth.cos(a) * r, 0).setColor(color);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** Aro ou arco: {@code part} 1 = volta inteira; começa no alto e anda no sentido do relógio. */
    public static void ring(GuiGraphics g, float cx, float cy, float in, float out, float part, int color) {
        if (part <= 0) return;
        g.flush();
        Matrix4f m = g.pose().last().pose();
        BufferBuilder b = begin(VertexFormat.Mode.TRIANGLE_STRIP);
        int n = Math.max(2, Math.round(64 * Math.min(1, part)));
        for (int i = 0; i <= n; i++) {
            float a = Math.min(1, part) * Mth.TWO_PI * i / n, s = Mth.sin(a), c = Mth.cos(a);
            b.addVertex(m, cx + s * in, cy - c * in, 0).setColor(color);
            b.addVertex(m, cx + s * out, cy - c * out, 0).setColor(color);
        }
        RenderSystem.disableCull();
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableCull();
    }

    /** Seta em ponta de flecha; {@code deg} 0 aponta para cima, positivo gira para a direita. */
    public static void arrow(GuiGraphics g, float cx, float cy, float r, float deg, int color, int edge) {
        g.flush();
        for (int pass = 0; pass < 2; pass++) {
            float k = pass == 0 ? r + 1.4f : r, a = deg * Mth.DEG_TO_RAD, s = Mth.sin(a), c = Mth.cos(a);
            float[][] v = {{0, -k}, {-k * 0.72f, k * 0.8f}, {0, k * 0.38f}, {k * 0.72f, k * 0.8f}};
            Matrix4f m = g.pose().last().pose();
            BufferBuilder b = begin(VertexFormat.Mode.TRIANGLE_FAN);
            for (float[] p : new float[][] {v[2], v[3], v[0], v[1]}) b.addVertex(m, cx + p[0] * c - p[1] * s, cy + p[0] * s + p[1] * c, 0).setColor(pass == 0 ? edge : color);
            RenderSystem.disableCull();
            BufferUploader.drawWithShader(b.buildOrThrow());
            RenderSystem.enableCull();
        }
    }

    /** Círculo recortado de uma textura; (u, v) é o centro e (ru, rv) o raio, em frações dela. */
    public static void lens(GuiGraphics g, ResourceLocation tex, float cx, float cy, float r, float u, float v, float ru, float rv, float alpha) {
        g.flush();
        Matrix4f m = g.pose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, tex);
        RenderSystem.setShaderColor(1, 1, 1, alpha);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_TEX);
        b.addVertex(m, cx, cy, 0).setUv(u, v);
        for (int i = 0; i <= 64; i++) {
            float a = i * Mth.TWO_PI / 64, s = -Mth.sin(a), c = -Mth.cos(a);
            b.addVertex(m, cx + s * r, cy + c * r, 0).setUv(u + s * ru, v + c * rv);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    public static ResourceLocation mark(Quest.Mark m) { return OhmMod.id("textures/gui/sinal/" + m.id() + ".png"); }

    /** Sinal do mapa e dos NPCs, centrado em (cx, cy). */
    public static void icon(GuiGraphics g, Quest.Mark m, float cx, float cy, int size, float alpha) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.setColor(1, 1, 1, alpha);
        g.pose().pushPose();
        g.pose().translate(cx - size / 2f, cy - size / 2f, 0);
        g.blit(mark(m), 0, 0, size, size, 0f, 0f, 64, 64, 64, 64);
        g.pose().popPose();
        g.setColor(1, 1, 1, 1);
    }
}
