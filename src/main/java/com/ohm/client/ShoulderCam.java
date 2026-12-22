package com.ohm.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.ohm.OhmMod;
import com.ohm.client.cinema.Cinema;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Method;

/**
 * 0.6.7 (doc 014 §1): câmera sobre o ombro na exploração e no combate da campanha, dona única da posição da lente
 * em terceira pessoa (sem Shoulder Surfing instalado; com ele, o OHM não desloca nada).
 *
 * <ul>
 *   <li>Lente 0,45 bloco à direita do eixo da cabeça, 3,2 atrás, olhos + 0,15, tudo multiplicado pela escala do
 *       avatar. Só a posição muda: a orientação, o modelo, a mão da espada, a entidade e o alcance continuam iguais.</li>
 *   <li>"Trocar ombro" (Z por padrão, remapeável): um toque espelha o deslocamento em 0,22 s; segurar não repete;
 *       a escolha fica em config/ohm-controles.txt.</li>
 *   <li>Parede ou túnel: testa a lateral cheia, a metade e zero, e fica com a primeira que preserva o recuo; só então
 *       encurta o recuo. Encolher é imediato (a lente nunca entra no bloco); voltar é gradual. O lado preferido nunca
 *       troca sozinho.</li>
 *   <li>Mira: com a lente fora do eixo, a mira desenhada passa a ser a projeção do ponto que o personagem alcança de
 *       fato ({@code mc.hitResult}), inclusive atrás de esquinas.</li>
 *   <li>Suspensa em cenas, conversas, qualquer tela (editor, retrato, ficha, escolhas) e primeira pessoa; ao sair,
 *       a preferência volta sozinha, também quando a cena é pulada. Não depende de entrar ou sair do combate.</li>
 * </ul>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class ShoulderCam {
    public static final KeyMapping SWAP = new KeyMapping("ohm.tecla.ombro", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, "ohm.tecla.categoria");
    private static final double BACK = 3.2, LIFT = 0.15, RADIUS = 0.12;
    /**
     * 0.7.1 (doc 016 P0·2): o personagem fica a ~40% da largura (ombro direito) ou ~60% (esquerdo). A lateral é
     * calculada pelo FOV e pela proporção reais do quadro: com 0,45 fixo ele ficava a ~44%, quase no centro.
     */
    private static final double FRAME_X = 0.40;
    private static double fovDeg = 70;
    /** Estado registrado sob depuração só quando muda (perspectiva, bloqueio, lado, lateral pedida/efetiva). */
    private static String lastState = "";
    /**
     * 0.7.2 (doc 017): medidas do MESMO quadro, para achar quem desvia a lente sem culpar um mod por suposição:
     * pedida (sem colisão), depois da colisão, lida logo após aplicar e a final do desenho.
     */
    private static Vec3 asked, applied;
    private static int frame, placedFrame = -1, samples;
    private static final float SWAP_SECONDS = 0.22f;

    /** Lado animado: −1 esquerda … +1 direita. */
    private static float side = 1;
    private static boolean sideInit, heldLast, active;
    private static double curLat = -1, curBack = -1;
    private static long lastNanos;
    private static Method setPos;
    private static boolean broken;
    // Última lente desenhada, para projetar a mira.
    private static Vec3 camPos;
    private static Vector3f look = new Vector3f(), left = new Vector3f(), up = new Vector3f();
    private static float projX = 1, projY = 1;

    private ShoulderCam() {}

    /** O ombro do OHM está deslocando a lente agora? */
    public static boolean active() {
        return active;
    }

    private static boolean allowed(Minecraft mc) {
        if (broken || !Controls.shoulderOn() || com.ohm.compat.Compat.shoulderSurfing()) return false;
        if (mc.player == null || mc.level == null || !ClientState.inCampaign()) return false;
        if (mc.getCameraEntity() != mc.player || mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK) return false;
        return Cinema.scene() == Cinema.Scene.NONE && mc.screen == null && !com.ohm.client.hud.Subtitles.inConversation()
                && com.ohm.client.hud.Subtitles.lockTarget() < 0;
    }

    @SubscribeEvent
    public static void keys(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean pressed = false;
        while (SWAP.consumeClick()) pressed = true;
        // Um toque inverte; repetição do teclado com a tecla segurada não conta.
        // 0.7.0 (doc 015 §1): fora de diálogo, cena e telas, Z sempre mostra o resultado: em outra perspectiva volta
        // para a traseira e aplica o lado pedido. Em diálogo/cena o toque é ignorado (não fica guardado para depois).
        boolean gameplay = mc.player != null && ClientState.inCampaign() && mc.screen == null && !InputGate.locked()
                && Cinema.scene() == Cinema.Scene.NONE;
        if (pressed && !heldLast && gameplay) {
            Controls.flipShoulder();
            if (mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK) Cinema.userPerspective(CameraType.THIRD_PERSON_BACK);
        }
        heldLast = SWAP.isDown() || pressed;
    }

    private static double clip(Minecraft mc, Vec3 from, Vec3 to) {
        double len = from.distanceTo(to);
        if (len < 1e-4) return 0;
        double best = len;
        // Volume perto da lente: oito cantos de um cubo pequeno em volta do segmento (como o recuo vanilla).
        for (int i = 0; i < 8; i++) {
            double ox = ((i & 1) * 2 - 1) * RADIUS, oy = ((i >> 1 & 1) * 2 - 1) * RADIUS, oz = ((i >> 2 & 1) * 2 - 1) * RADIUS;
            Vec3 a = from.add(ox, oy, oz), b = to.add(ox, oy, oz);
            HitResult h = mc.level.clip(new ClipContext(a, b, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
            if (h.getType() != HitResult.Type.MISS) best = Math.min(best, h.getLocation().distanceTo(a) - RADIUS);
        }
        return Mth.clamp(best / len, 0, 1);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void place(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.nanoTime();
        float dt = lastNanos == 0 ? 0 : Math.min(0.1f, (now - lastNanos) / 1e9f);
        lastNanos = now;
        float target = Controls.rightShoulder() ? 1 : -1;
        if (!sideInit) { side = target; sideInit = true; }
        side = side < target ? Math.min(target, side + dt * 2 / SWAP_SECONDS) : Math.max(target, side - dt * 2 / SWAP_SECONDS);
        active = allowed(mc);
        if (!active) {
            curLat = curBack = -1;
            debugState(mc, reason(mc), 0, 0);
            return;
        }
        Camera cam = event.getCamera();
        float partial = (float) event.getPartialTick();
        double scale = Math.max(0.5, Math.min(2, mc.player.getScale()));
        Vec3 pivot = mc.player.getEyePosition(partial).add(0, LIFT * scale, 0);
        float yaw = event.getYaw(), pitch = event.getPitch();
        Vec3 fwd = Vec3.directionFromRotation(pitch, yaw);
        Vec3 right = Vec3.directionFromRotation(0, yaw + 90);
        // Lado suavizado (smoothstep) para a passagem de 0,22 s não começar nem parar seco.
        float s = (side + 1) / 2;
        double eased = (s * s * (3 - 2 * s)) * 2 - 1;
        double wantBack = BACK * scale;
        double aspect = mc.getWindow().getHeight() == 0 ? 16 / 9.0 : mc.getWindow().getWidth() / (double) mc.getWindow().getHeight();
        double halfW = Math.tan(Math.toRadians(fovDeg) / 2) * aspect * wantBack; // meia largura do quadro na distância do jogador
        double lateral = Mth.clamp((0.5 - FRAME_X) * 2 * halfW, 0.45, 1.4);
        double wantLat = lateral * eased;
        // Reduz primeiro a lateral (cheia, metade, zero); só depois o recuo.
        double lat = 0, back = -1;
        for (double f : new double[] {1, 0.5, 0}) {
            double l = wantLat * f;
            Vec3 shoulder = pivot.add(right.scale(l));
            if (f > 0 && clip(mc, pivot, shoulder) < 1) continue;
            double b = clip(mc, shoulder, shoulder.subtract(fwd.scale(wantBack))) * wantBack;
            if (b > back) { lat = l; back = b; }
            if (b >= 0.85 * wantBack) break;
        }
        // Encolher é imediato; voltar é gradual (sem estalo nem oscilação de lado).
        boolean fresh = curBack < 0;
        double ret = dt * 3.0;
        if (fresh || Math.abs(lat) < Math.abs(curLat) || Math.signum(lat) != Math.signum(curLat)) curLat = lat;
        else curLat += Mth.clamp(lat - curLat, -ret, ret);
        curBack = fresh || back < curBack ? back : Math.min(back, curBack + dt * 4.0);
        Vec3 pos = pivot.add(right.scale(curLat)).subtract(fwd.scale(curBack));
        try {
            if (setPos == null) {
                setPos = Camera.class.getDeclaredMethod("setPosition", Vec3.class);
                setPos.setAccessible(true);
            }
            setPos.invoke(cam, pos);
            applied = cam.getPosition();
            asked = pivot.add(right.scale(wantLat)).subtract(fwd.scale(wantBack));
            placedFrame = frame;
        } catch (Throwable t) {
            broken = true;
            active = false;
            OhmMod.LOGGER.warn("[OHM] câmera de ombro desligada: {}", t.toString());
            return;
        }
        camPos = pos;
        debugState(mc, "ativo", wantLat, curLat);
        Vec3 l = right.scale(-1), u = fwd.cross(right).scale(-1);
        look.set((float) fwd.x, (float) fwd.y, (float) fwd.z);
        left.set((float) l.x, (float) l.y, (float) l.z);
        up.set((float) u.x, (float) u.y, (float) u.z);
    }

    /** FOV efetivo do quadro (com efeitos e o próprio Epic Fight), usado no cálculo da lateral. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void fov(ViewportEvent.ComputeFov event) {
        if (event.usedConfiguredFov()) fovDeg = Mth.clamp(event.getFOV(), 30, 120);
    }

    /**
     * Guarda a projeção do quadro para projetar a mira e confere a posição FINAL da lente: se outro mod (Epic Fight)
     * moveu a câmera depois de nós, o fato fica no log uma vez, com o deslocamento encontrado.
     */
    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;
        var p = event.getProjectionMatrix();
        projX = p.m00();
        projY = p.m11();
        // Só compara se o OHM posicionou a lente neste mesmo quadro (antes comparava com o quadro anterior nas trocas).
        if (active && camPos != null && placedFrame == frame && samples < 3) {
            Vec3 real = event.getCamera().getPosition();
            if (real.distanceTo(camPos) > 0.05) {
                samples++;
                OhmMod.LOGGER.warn("[OHM] câmera de ombro, quadro {}: colisão encurtou {}; aplicada difere {}; final difere {} (EF TPS={}, alvo travado={}, visão={})",
                        frame, dist(asked, camPos), dist(applied, camPos), dist(real, camPos), com.ohm.compat.EpicFightBridge.tpsMode(),
                        com.ohm.compat.EpicFightBridge.lockingOn(), Minecraft.getInstance().options.getCameraType());
            }
        }
        frame++;
    }

    private static String dist(Vec3 a, Vec3 b) {
        return String.format("%.2f", a.distanceTo(b));
    }

    private static String reason(Minecraft mc) {
        if (broken) return "falha";
        if (!Controls.shoulderOn()) return "desligado";
        if (com.ohm.compat.Compat.shoulderSurfing()) return "shoulder_surfing";
        if (mc.player == null || !ClientState.inCampaign()) return "fora";
        if (mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK) return "perspectiva_" + mc.options.getCameraType();
        if (Cinema.scene() != Cinema.Scene.NONE) return "cena";
        if (mc.screen != null) return "tela";
        return "conversa";
    }

    private static void debugState(Minecraft mc, String why, double want, double eff) {
        if (!Boolean.getBoolean("ohm.debug")) return;
        String st = why + "|" + (Controls.rightShoulder() ? "dir" : "esq") + "|" + String.format("%.1f|%.1f", want, eff)
                + "|tps=" + com.ohm.compat.EpicFightBridge.tpsMode() + "|alvo=" + com.ohm.compat.EpicFightBridge.lockingOn();
        if (st.equals(lastState)) return;
        lastState = st;
        OhmMod.LOGGER.info("[OHM] ombro: {}", st);
    }

    /** Mira na projeção do ponto que o personagem alcança (a lente está fora do eixo da cabeça). */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void crosshair(RenderGuiLayerEvent.Pre event) {
        if (!active || camPos == null || !event.getName().equals(VanillaGuiLayers.CROSSHAIR)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        Vec3 aim = mc.hitResult != null && mc.hitResult.getType() != HitResult.Type.MISS ? mc.hitResult.getLocation()
                : mc.player.getEyePosition().add(mc.player.getViewVector(1).scale(24));
        Vec3 d = aim.subtract(camPos);
        double z = d.x * look.x + d.y * look.y + d.z * look.z;
        if (z < 0.05) return; // atrás da lente: mantém a mira padrão
        double x = -(d.x * left.x + d.y * left.y + d.z * left.z), y = d.x * up.x + d.y * up.y + d.z * up.z;
        int w = event.getGuiGraphics().guiWidth(), h = event.getGuiGraphics().guiHeight();
        int sx = Math.round((float) (w / 2.0 + (x / z) * projX * w / 2.0));
        int sy = Math.round((float) (h / 2.0 - (y / z) * projY * h / 2.0));
        if (sx < 0 || sy < 0 || sx > w || sy > h) return;
        event.setCanceled(true);
        RenderSystem.blendFuncSeparate(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR,
                com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
                com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ONE, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ZERO);
        RenderSystem.enableBlend();
        event.getGuiGraphics().blitSprite(ResourceLocation.withDefaultNamespace("hud/crosshair"), sx - 7, sy - 7, 15, 15);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }
}
