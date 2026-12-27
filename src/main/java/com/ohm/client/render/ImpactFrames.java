package com.ohm.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.ohm.OhmMod;
import com.ohm.client.cinema.Cinema;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * 0.10.27: os quadros de impacto do aparo, na tela inteira e por baixo da interface. Como no desenho animado, o instante vira duas ou três imagens fixas: o mundo em
 * tinta com o raio branco no ponto do encontro; o mundo em contraste duro com o raio preto; e as linhas que se abrem e somem. Sem textura, sem sombreador próprio
 * e sem clarão: o quadro claro nunca passa da luz que a cena já tinha, só aumenta o contraste.
 *
 * <p>{@link Cinema#comfort} abaixo de 0,4 deixa só as linhas da borda. Dois aparos em menos de {@link #REST} ms mostram os quadros cheios uma vez só.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class ImpactFrames {
    /** ms de cada quadro: tinta, contraste, linhas. Do meio de uma série, cheio, o que fecha. */
    private static final float[][] TIME = {{0, 0, 90}, {46, 40, 120}, {62, 58, 190}};
    private static final long REST = 420;
    private static final int ADD = 0x8006, TAKE = 0x800B;

    private static long at = -1, full = Long.MIN_VALUE / 2;
    private static int weight, seed;
    private static Vec3 spot = Vec3.ZERO;
    /** Ponto do encontro na tela, de 0 a 1; o meio quando ele está atrás da lente. */
    private static float px = 0.5f, py = 0.5f;

    private ImpactFrames() {}

    static void start(int w, Vec3 where) {
        long now = System.nanoTime() / 1_000_000;
        weight = Mth.clamp(w, 0, 2);
        if (weight > 0) { if (now - full < REST) weight = 0; else full = now; }
        spot = where;
        at = 0;
        seed++;
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { at = -1; }

    @SubscribeEvent
    public static void where(RenderLevelStageEvent event) {
        if (at < 0 || event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Vec3 d = spot.subtract(event.getCamera().getPosition());
        Vector4f p = new Vector4f((float) d.x, (float) d.y, (float) d.z, 1).mul(event.getModelViewMatrix()).mul(event.getProjectionMatrix());
        if (p.w <= 0.05f) { px = py = 0.5f; return; }
        px = Mth.clamp(0.5f + 0.5f * p.x / p.w, 0.1f, 0.9f);
        py = Mth.clamp(0.5f - 0.5f * p.y / p.w, 0.1f, 0.9f);
    }

    @SubscribeEvent
    public static void draw(RenderGuiEvent.Pre event) {
        if (at < 0) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || Cinema.active()) { at = -1; return; }
        long now = System.nanoTime();
        if (at == 0) at = now; // conta do primeiro quadro desenhado: a poucos quadros por segundo ele ainda aparece
        float t = (now - at) / 1e6f, comfort = Cinema.comfort();
        float[] f = TIME[weight];
        boolean calm = comfort < 0.4f;
        if (calm) t += f[0] + f[1];
        if (t >= f[0] + f[1] + f[2] || comfort < 0.05f) { at = -1; return; }
        var g = event.getGuiGraphics();
        g.flush();
        Matrix4f m = g.pose().last().pose();
        float w = g.guiWidth(), h = g.guiHeight(), x = px * w, y = py * h, far = (float) Math.hypot(w, h);
        RenderSystem.enableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        if (t < f[0]) {
            contrast(m, w, h, 0xE0, 0x30);
            mix(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.ZERO);
            fill(m, w, h, 0xFF3A4152); // tinta azulada: sobram as silhuetas
            RenderSystem.defaultBlendFunc();
            rays(m, x, y, far, 26, 0.05f * h, 0.17f, 0xE8F2FF, 0.9f, 0);
            star(m, x, y, h * (weight == 2 ? 0.34f : 0.24f), 0xF6FAFF, 1);
        } else if (t < f[0] + f[1]) {
            contrast(m, w, h, 0xF0, 0x46);
            RenderSystem.defaultBlendFunc();
            rays(m, x, y, far, 30, 0.13f * h, 0.15f, 0x080A10, 0.92f, 1);
            star(m, x, y, h * (weight == 2 ? 0.27f : 0.19f), 0x080A10, 1);
            star(m, x, y, h * 0.09f, 0xF6FAFF, 1);
        } else {
            float k = (t - f[0] - f[1]) / f[2], a = (1 - k) * (1 - k) * (calm ? 0.35f : weight == 0 ? 0.5f : 0.8f);
            RenderSystem.defaultBlendFunc();
            rays(m, x, y, far, weight == 0 ? 14 : 24, h * (0.42f + 0.35f * k), 0.09f * (1 - 0.6f * k), 0xDCE9FF, a, 2);
        }
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
    }

    /** Contraste sem sombreador: a cena vezes duas vezes {@code gain}, menos {@code floor}. O que era meio-tom vira sombra. */
    private static void contrast(Matrix4f m, float w, float h, int gain, int floor) {
        mix(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.SRC_COLOR);
        fill(m, w, h, 0xFF000000 | gain << 16 | gain << 8 | gain);
        RenderSystem.blendEquation(TAKE);
        mix(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        fill(m, w, h, 0xFF000000 | floor << 16 | floor << 8 | floor);
        RenderSystem.blendEquation(ADD);
    }

    /** O canal alfa da tela fica como estava. */
    private static void mix(GlStateManager.SourceFactor s, GlStateManager.DestFactor d) { RenderSystem.blendFuncSeparate(s, d, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE); }

    private static void fill(Matrix4f m, float w, float h, int argb) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        tri(b, m, 0, 0, 0, h, w, h, argb);
        tri(b, m, 0, 0, w, h, w, 0, argb);
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** Cunhas que nascem fora do centro e passam da borda: larguras e começos desiguais, sempre os mesmos dentro de um quadro. */
    private static void rays(Matrix4f m, float x, float y, float far, int n, float from, float wide, int rgb, float alpha, int frame) {
        RandomSource r = RandomSource.create(seed * 31L + frame);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        int col = Math.round(Mth.clamp(alpha, 0, 1) * 255) << 24 | rgb;
        for (int i = 0; i < n; i++) {
            float a = (i + r.nextFloat() * 0.8f) * Mth.TWO_PI / n, s = from * (0.7f + 1.5f * r.nextFloat()), half = wide * (0.12f + 0.5f * r.nextFloat() * r.nextFloat());
            tri(b, m, x + Mth.cos(a) * s, y + Mth.sin(a) * s, x + Mth.cos(a - half) * far, y + Mth.sin(a - half) * far, x + Mth.cos(a + half) * far, y + Mth.sin(a + half) * far, col);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** O estalo: uma ponta comprida atravessada e pontas curtas em volta. */
    private static void star(Matrix4f m, float x, float y, float size, int rgb, float alpha) {
        RandomSource r = RandomSource.create(seed * 17L);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        int col = Math.round(alpha * 255) << 24 | rgb;
        float tilt = (seed % 2 == 0 ? 0.5f : -0.5f) + (r.nextFloat() - 0.5f) * 0.4f;
        for (int i = 0; i < 12; i++) {
            float a = tilt + i * Mth.TWO_PI / 12, len = size * (i % 6 == 0 ? 1.5f : i % 3 == 0 ? 0.8f : 0.3f + 0.35f * r.nextFloat()), w = size * 0.075f;
            float cx = Mth.cos(a), cy = Mth.sin(a);
            tri(b, m, x + cx * len, y + cy * len, x - cy * w - cx * w, y + cx * w - cy * w, x + cy * w - cx * w, y - cx * w - cy * w, col);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    private static void tri(BufferBuilder b, Matrix4f m, float x0, float y0, float x1, float y1, float x2, float y2, int argb) {
        b.addVertex(m, x0, y0, 0).setColor(argb);
        b.addVertex(m, x1, y1, 0).setColor(argb);
        b.addVertex(m, x2, y2, 0).setColor(argb);
    }
}
