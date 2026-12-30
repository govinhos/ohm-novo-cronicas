package com.ohm.client.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.ohm.OhmMod;
import com.ohm.client.Graphics;
import com.ohm.client.cinema.Cinema;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * 0.10.47: a lente do Aethr. Uma passada na tela pronta, antes da mão e da interface, que curva o espaço, tira a cor do tempo parado e mostra o peso, com a
 * profundidade do mundo: o que está na frente não se dobra, e as marcas no chão seguem o terreno. O sombreador é do próprio OHM
 * ({@code shaders/core/lente}) e não depende do Photon. Sem nada aberto não custa nada; se algo falhar, ela se cala e ficam as malhas.
 *
 * <p>As medidas de cada lei são as da prévia ({@code tools/vfx/lente/roteiro.js}): mudou aqui, mude lá e olhe antes de compilar.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Lente {
    /** Espécies, na ordem do sombreador. {@link #FIM} é a singularidade desabando. */
    private static final int MASSA = 1, BOLHA = 2, FENDA = 3, ONDA = 4, PESO = 5, PASSAGEM = 6, FIM = 11;
    private static final int VAGAS = 4;
    private static final float ALTO = 2.0f;

    private record Lei(int id, int kind, Vec3 at, Vec3 to, float size, float extra, int born, float life) {}

    private static final List<Lei> open = new ArrayList<>();
    private static ShaderInstance shader;
    private static RenderTarget copy;
    private static boolean broken;
    private static int ticks;

    private Lente() {}

    /** A lente desenha: quem monta a cena pode deixar com ela o que ela faz melhor. */
    public static boolean on() { return shader != null && !broken && Graphics.vfx() > 0; }

    // ------------------------------------------------------------------ o que as cenas pedem
    private static void add(int id, int kind, Vec3 at, Vec3 to, double size, double extra, double wait, double life) {
        if (!on()) return;
        if (id < 0) open.removeIf(l -> l.id == id && l.kind == kind);
        while (open.size() > 12) open.remove(0);
        open.add(new Lei(id, kind, at, to, (float) size, (float) extra, ticks + (int) wait, (float) life));
    }
    public static void well(int id, Vec3 ground, double r, double life) { add(id, MASSA, ground, ground, r, 0, 0, life); }
    /** @param mass de 0 a 1, o que ela pesava ao desabar */
    public static void collapse(Vec3 ground, double r, double mass) { add(0, FIM, ground, ground, r, mass, 0, 3.4); wave(ground.add(0, 1.2, 0), r * 1.55, 2, 14, 0.8); }
    /** @param dial com o mostrador no chão */
    public static void bubble(int id, Vec3 c, double r, double life, boolean dial) { add(id, BOLHA, c, c, r, dial ? 1 : 0, 0, life); }
    public static void rift(int id, Vec3 a, Vec3 b, double wide, double shut, double life) { add(id, FENDA, a, b, wide, shut, 0, life); }
    public static void weight(int id, Vec3 c, double r, double life, boolean falls) { add(id, PESO, c, c, r, falls ? 1 : 0, 0, life); }
    public static void wave(Vec3 c, double r, double wait, double life, double force) { add(0, ONDA, c, c, r, force, wait, life); }
    /** Só para quem atravessa: o mundo corre para trás em volta deste ponto. */
    public static void pass(Vec3 toward) { add(0, PASSAGEM, toward, toward, 0, 0.42, 0, 8); }
    public static void end(int id) { if (id < 0) open.removeIf(l -> l.id == id); }

    // ------------------------------------------------------------------ medidas
    private static float ease(float x) { float u = 1 - Mth.clamp(x, 0, 1); return 1 - u * u * u; }
    private static float smooth(float x) { x = Mth.clamp(x, 0, 1); return x * x * (3 - 2 * x); }
    private static float pow(float x, double k) { return (float) Math.pow(Mth.clamp(x, 0, 1), k); }

    private static void put(int i, Lei l, float t, Vec3 cam) {
        Vec3 at = l.at.subtract(cam), to = l.to.subtract(cam);
        float x = (float) at.x, y = (float) at.y, z = (float) at.z, r = l.size;
        switch (l.kind) {
            case MASSA -> {
                float o = ease(t / 10) * smooth((l.life + 2 - t) / 3), m = Mth.clamp(t / 70, 0, 1), beat = t > 13 ? 0.10f * (float) Math.exp(-(t % 14) / 3) : 0;
                slot(i, x, y + ALTO, z, 1, (0.60f + 0.60f * m) * o * (1 - beat), r, o, t, 0.373f, 0.889f, 0.267f, ALTO);
            }
            case FIM -> slot(i, x, y + ALTO, z, 1, (0.60f + 0.60f * l.extra) * pow(1 - t / 3.4f, 1.5) * (1 + 0.5f * Mth.sin(t * 2)), r, 1, 70 + t * 14, 0.373f, 0.889f, 0.267f, ALTO);
            case BOLHA -> {
                boolean dial = l.extra > 0;
                float f = dial ? smooth(t / 6) * smooth((l.life - t) / 2) : smooth(t / 3) * (1 - smooth((t - l.life * 0.6f) / (l.life * 0.4f)));
                slot(i, x, y, z, 2, r * ease(t / 8), f, 0, t, 2.4f - 6.28f * (1 - ease(t / 16)) + t * 0.004f, 0.7f - 2.2f * (1 - ease(t / 18)) + t * 0.0006f, 0, dial ? 1 : 0);
            }
            case FENDA -> slot(i, x, y, z, 3, r * ease((t + 0.5f) / 2.5f) * (1 - 0.94f * smooth((t - l.extra + 3) / 3)) * smooth((l.life - t) / 4), 1, 0, t, (float) to.x, (float) to.y, (float) to.z, 0);
            case ONDA -> { float g = ease(t / l.life); slot(i, x, y, z, 4, Math.max(0.05f, r * g), l.extra * pow(1 - t / l.life, 1.4), 0.5f + 0.12f * r * g, t, 0, 0, 0, 0); }
            case PESO -> slot(i, x, y, z, 5, r * (l.extra > 0 ? 1 : ease(t / 7)), l.extra > 0 ? 1 - smooth((t - l.life + 3) / 3) : smooth(t / 5) * smooth((l.life - t) / 2), 0, t, l.extra, 0, 0, 0);
            default -> slot(i, 0, 0, 0, 6, 0, l.extra * pow(1 - t / l.life, 1.5), 0, 0, (float) to.x, (float) to.y, (float) to.z, 0);
        }
    }

    private static void slot(int i, float ax, float ay, float az, float aw, float bx, float by, float bz, float bw, float cx, float cy, float cz, float cw) {
        shader.safeGetUniform("A" + i).set(ax, ay, az, aw);
        shader.safeGetUniform("B" + i).set(bx, by, bz, bw);
        shader.safeGetUniform("C" + i).set(cx, cy, cz, cw);
    }

    // ------------------------------------------------------------------ a passada
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().isPaused()) return;
        ticks++;
        open.removeIf(l -> ticks - l.born > l.life);
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { open.clear(); }

    /** Antes da mão: ela não faz parte do lugar que se dobra. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void draw(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || open.isEmpty() || !on()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        RenderTarget main = mc.getMainRenderTarget();
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        try {
            capture(main);
            Vec3 cam = event.getCamera().getPosition(), me = mc.player.getPosition(pt).subtract(cam);
            float comfort = Mth.clamp(Cinema.comfort(), 0, 1);
            Matrix4f all = new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix());
            int n = 0;
            for (int i = open.size() - 1; i >= 0 && n < VAGAS; i--) { // as mais novas primeiro
                Lei l = open.get(i);
                float t = ticks - l.born + pt;
                if (t < 0 || t > l.life || l.at.distanceToSqr(cam) > 80 * 80) continue;
                put(n++, l, t, cam);
            }
            if (n == 0) { main.bindWrite(false); return; }
            while (n < VAGAS) slot(n++, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
            shader.safeGetUniform("Ida").set(all);
            shader.safeGetUniform("Volta").set(new Matrix4f(all).invert());
            shader.safeGetUniform("Eu").set((float) me.x, (float) me.y, (float) me.z, comfort);
            shader.safeGetUniform("Hora").set((ticks % 24000 + pt) / 20, (float) main.width, (float) main.height, Graphics.vfx() > 1 ? 64f : 44f);
            shader.setSampler("Cena", copy.getColorTextureId());
            shader.setSampler("Fundo", copy.getDepthTextureId());
            main.bindWrite(false);
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.setShader(() -> shader);
            BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
            b.addVertex(-1, -1, 0);
            b.addVertex(1, -1, 0);
            b.addVertex(1, 1, 0);
            b.addVertex(-1, 1, 0);
            BufferUploader.drawWithShader(b.buildOrThrow());
        } catch (Throwable t) {
            broken = true;
            open.clear();
            OhmMod.LOGGER.warn("[OHM] a lente do Aethr falhou e foi desligada; os efeitos seguem sem ela", t);
            main.bindWrite(false);
        } finally {
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.defaultBlendFunc();
        }
    }

    /** Guarda a tela e a profundidade: não se lê e escreve na mesma textura. */
    private static void capture(RenderTarget main) {
        if (copy == null || copy.width != main.width || copy.height != main.height || copy.isStencilEnabled() != main.isStencilEnabled()) {
            if (copy != null) copy.destroyBuffers();
            copy = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
            if (main.isStencilEnabled()) copy.enableStencil(); // a cópia da profundidade exige o mesmo formato
            copy.setFilterMode(9729); // linear: a imagem é esticada
        }
        GlStateManager._glBindFramebuffer(36008, main.frameBufferId);
        GlStateManager._glBindFramebuffer(36009, copy.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, copy.width, copy.height, 16384, 9728);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, copy.width, copy.height, 256, 9728);
        GlStateManager._glBindFramebuffer(36160, main.frameBufferId);
    }

    @EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    static final class Registro {
        @SubscribeEvent
        public static void shaders(RegisterShadersEvent event) {
            try {
                event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(OhmMod.MOD_ID, "lente"), DefaultVertexFormat.POSITION), s -> { shader = s; broken = false; });
            } catch (Exception e) {
                OhmMod.LOGGER.warn("[OHM] o sombreador da lente do Aethr não carregou; os efeitos seguem sem ela", e);
            }
        }
    }
}
