package com.ohm.client.cinema;

import com.ohm.OhmMod;
import com.ohm.campaign.JourneyData;
import com.ohm.campaign.Layout;
import com.ohm.client.ClientState;
import com.ohm.client.creation.CreationScreen;
import com.ohm.client.hud.Subtitles;
import com.ohm.net.Payloads;
import com.ohm.registry.OhmSounds;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Direção das cenas do prólogo, toda em código e no relógio do cliente. O servidor diz qual
 * cena tocar; aqui só se move a câmera, o som e a luz. Cenas: abertura (exterior da carroça e
 * título no céu), criação (interior, câmera guiada pelo editor), viagem (diálogo, Noite sem
 * Estrelas, sinal da Agulha, acidente), despertar (só sobreposição) e chefe.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Cinema {
    public enum Scene { NONE, OPENING, CREATION, RIDE, BOSS, ARRIVAL, CITY }

    public static final int OPENING_LEN = 560, RIDE_LEN = 660, BOSS_LEN = 330, ARRIVAL_LEN = 300, CITY_LEN = 1120;
    /** Queda do céu: começa, toca a Agulha; a onda sai dela e alcança a carroça. */
    public static final int FALL_START = 452, FALL_HIT = 500, WAVE_HIT = 578;
    private static final double WAGON_SPEED = 0.12;
    private static final ResourceLocation LOGO = OhmMod.id("textures/gui/logo_ohm.png");

    private static Scene scene = Scene.NONE;
    private static int ticks;
    private static Marker cam;
    private static CameraType savedType;
    private static boolean sentDone;
    private static int skipHold;
    private static long wakeStart = -1;
    /** Enquadramento pedido pelo editor (0 corpo, 1 rosto, 2 perfil, 3 detalhe das mãos/roupa). */
    public static int framing;
    private static float framingBlend = 0, framingFrom = 0;
    private static Vec3 lastPos = Vec3.ZERO;
    private static float shake, fovKick;

    private Cinema() {}

    public static boolean active() {
        return scene != Scene.NONE;
    }

    /** O mundo em volta da câmera já chegou (sem tela de carregamento)? */
    public static boolean ready() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return false;
        if (mc.screen instanceof net.minecraft.client.gui.screens.ReceivingLevelScreen
                || mc.screen instanceof net.minecraft.client.gui.screens.LevelLoadingScreen) return false;
        if (readyLatched) return true;
        Vec3 at = cam != null ? cam.position() : mc.player.position();
        boolean chunks = mc.level.hasChunk(net.minecraft.util.Mth.floor(at.x) >> 4, net.minecraft.util.Mth.floor(at.z) >> 4)
                && mc.level.hasChunk(net.minecraft.util.Mth.floor(mc.player.getX()) >> 4, net.minecraft.util.Mth.floor(mc.player.getZ()) >> 4);
        if (!chunks) {
            chunksSince = 0;
            return false;
        }
        long now = System.currentTimeMillis();
        if (chunksSince == 0) chunksSince = now;
        // Espera também a malha do terreno ficar pronta, para a abertura não nascer com buracos;
        // em máquinas lentas, segue depois de alguns segundos de qualquer jeito.
        var disp = mc.levelRenderer.getSectionRenderDispatcher();
        boolean meshed = disp == null || (disp.isQueueEmpty() && disp.getToBatchCount() == 0);
        if ((meshed && now - chunksSince > 500) || now - chunksSince > 8000) {
            readyLatched = true;
            OhmMod.LOGGER.info("[OHM] terreno pronto para a câmera ({} ms após os chunks; malha {})", now - chunksSince, meshed ? "completa" : "parcial");
        }
        return readyLatched;
    }

    private static long chunksSince;
    private static int shotLog;
    private static boolean readyLatched;

    @SubscribeEvent
    public static void nameTags(net.neoforged.neoforge.client.event.RenderNameTagEvent event) {
        if (scene != Scene.NONE && event.getEntity() instanceof net.minecraft.world.entity.player.Player) {
            event.setCanRender(net.neoforged.neoforge.common.util.TriState.FALSE);
        }
    }

    public static Scene scene() {
        return scene;
    }

    public static float time(float partial) {
        return ticks + partial;
    }

    // ------------------------------------------------------------------ entrada do servidor
    public static void play(String name) {
        Minecraft mc = Minecraft.getInstance();
        switch (name) {
            case "opening" -> start(Scene.OPENING);
            case "creation" -> start(Scene.CREATION);
            case "ride" -> {
                if (mc.screen instanceof CreationScreen) mc.setScreen(null);
                start(Scene.RIDE);
            }
            case "wake" -> {
                stop();
                if (mc.screen instanceof CreationScreen) mc.setScreen(null);
                ClientState.preview = null;
                wakeStart = System.currentTimeMillis();
                ui(OhmSounds.TINNITUS.get(), 1f, 0.8f);
                Subtitles.say(1, "", "ohm.dica.acordar");
            }
            case "boss" -> start(Scene.BOSS);
            case "arrival" -> start(Scene.ARRIVAL);
            case "city" -> start(Scene.CITY);
            default -> OhmMod.LOGGER.warn("[OHM] cena desconhecida: {}", name);
        }
    }

    private static void start(Scene s) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (cam == null || cam.level() != mc.level) {
            cam = new Marker(EntityType.MARKER, mc.level);
            cam.setPos(mc.player.getEyePosition());
        }
        if (scene == Scene.NONE) savedType = mc.options.getCameraType();
        scene = s;
        ticks = 0;
        sentDone = false;
        skipHold = 0;
        shake = 0;
        fovKick = 0;
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        mc.setCameraEntity(cam);
        if (s == Scene.CREATION) {
            framing = 0;
            framingBlend = 1;
            if (!(mc.screen instanceof CreationScreen)) mc.setScreen(new CreationScreen());
        }
    }

    public static void stop() {
        Minecraft mc = Minecraft.getInstance();
        scene = Scene.NONE;
        if (mc.player != null) mc.setCameraEntity(mc.player);
        if (savedType != null) {
            mc.options.setCameraType(savedType);
            savedType = null;
        }
    }

    private static void ui(SoundEvent s, float pitch, float vol) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s, pitch, vol));
    }

    // ------------------------------------------------------------------ relógio
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (scene == Scene.NONE || mc.player == null || mc.isPaused()) return;
        if (mc.getCameraEntity() != cam) mc.setCameraEntity(cam);
        if (!ready()) return; // segura o primeiro quadro até o terreno chegar
        ticks++;
        shake *= 0.85f;
        fovKick *= 0.86f;
        switch (scene) {
            case OPENING -> openingTick(mc);
            case CREATION -> {
                if (mc.screen == null) mc.setScreen(new CreationScreen());
                if (ticks % 34 == 0) ui(OhmSounds.WAGON_WHEELS.get(), 0.9f + mc.level.random.nextFloat() * 0.1f, 0.25f);
                if (ticks % 90 == 7) ui(OhmSounds.WAGON_CREAK.get(), 0.9f + mc.level.random.nextFloat() * 0.2f, 0.22f);
            }
            case RIDE -> rideTick(mc);
            case BOSS -> bossTick(mc);
            case CITY -> cityTick(mc);
            case ARRIVAL -> {
                if (ticks == 1) ui(OhmSounds.MOTIF_WAGON.get(), 1f, 0.7f);
                if (ticks == 150) Subtitles.say(0, "ohm.npc.hale", "ohm.fala.hale.fim");
                if (ticks == 260) Subtitles.say(2, "", "ohm.dica.fim");
                if (ticks >= ARRIVAL_LEN) stop();
            }
            default -> { }
        }
    }

    private static void openingTick(Minecraft mc) {
        if (ticks == 1) ui(OhmSounds.MOTIF_WAGON.get(), 1f, 0.7f);
        if (ticks % 30 == 0) ui(OhmSounds.HOOVES.get(), 0.95f + mc.level.random.nextFloat() * 0.1f, 0.5f);
        if (ticks % 34 == 3) ui(OhmSounds.WAGON_WHEELS.get(), 1f, 0.45f);
        if (ticks % 200 == 20) ui(OhmSounds.FOREST_NIGHT.get(), 1f, 0.6f);
        if (skipCheck(mc) || ticks >= OPENING_LEN) {
            PacketDistributor.sendToServer(new Payloads.Action("opening_done", 0));
            start(Scene.CREATION);
        }
    }

    private static void rideTick(Minecraft mc) {
        if (ticks < 560 && ticks % 34 == 0) ui(OhmSounds.WAGON_WHEELS.get(), 1f, ticks < 220 ? 0.3f : 0.5f);
        if (ticks < 540 && ticks % 30 == 12 && (ticks < 330 || ticks > 450)) ui(OhmSounds.HOOVES.get(), 1f, ticks < 220 ? 0.2f : 0.45f);
        switch (ticks) {
            case 10 -> Subtitles.say(0, "ohm.npc.hale", "ohm.fala.viagem.1");
            case 12 -> Subtitles.say(0, "ohm.npc.tessa", "ohm.fala.viagem.2");
            case 14 -> Subtitles.say(0, "ohm.npc.hale", "ohm.fala.viagem.3");
            case 336 -> ui(OhmSounds.STARS_FADE.get(), 1f, 1f);
            case FALL_START -> ui(OhmSounds.STARS_FADE.get(), 1.6f, 0.9f);
            case FALL_START + 20 -> ui(OhmSounds.SIGNAL.get(), 0.6f, 0.7f);
            case FALL_HIT -> {
                ui(OhmSounds.CRASH.get(), 0.6f, 1f);
                ui(OhmSounds.QUAKE.get(), 0.7f, 1f);
                ui(OhmSounds.SIGNAL.get(), 1f, 1f);
                shake = 1.5f;
                fovKick = 1f;
            }
            case 530 -> { ui(OhmSounds.QUAKE.get(), 0.8f, 1f); shake = 0.6f; }
            case WAVE_HIT -> { ui(OhmSounds.CRASH.get(), 1f, 1f); ui(OhmSounds.QUAKE.get(), 0.6f, 1f); shake = 2.2f; fovKick = 1.3f; }
            case 610 -> ui(OhmSounds.TINNITUS.get(), 1f, 0.7f);
            default -> { }
        }
        if (ticks > FALL_START + 10 && ticks < FALL_HIT) shake = Math.max(shake, 0.1f + (ticks - FALL_START) / 160f);
        if (ticks > 520 && ticks < WAVE_HIT) shake = Math.max(shake, 0.3f + (ticks - 520) / 50f);
        boolean skip = ticks > 30 && skipCheck(mc);
        if (!sentDone && (skip || ticks >= RIDE_LEN - 20)) {
            sentDone = true;
            Subtitles.clear();
            PacketDistributor.sendToServer(new Payloads.Action(skip ? "skip" : "ride_done", 0));
        }
        if (ticks > RIDE_LEN + 100) stop(); // segurança: nunca prender a câmera
    }

    private static void cityTick(Minecraft mc) {
        if (ticks == 1) ui(OhmSounds.MOTIF_WAGON.get(), 0.9f, 0.8f);
        if (ticks == 40) {
            PacketDistributor.sendToServer(new Payloads.Action("city_gate", 0));
            ui(net.minecraft.sounds.SoundEvents.WOODEN_DOOR_OPEN, 0.5f, 1f);
            ui(net.minecraft.sounds.SoundEvents.CHAIN_PLACE, 0.6f, 0.8f);
            shake = 0.25f;
        }
        if (ticks == 200) Subtitles.say(0, "ohm.npc.hale", "ohm.fala.hale.fim");
        if (ticks == 480) Subtitles.say(0, "ohm.npc.tessa", "ohm.fala.cidade.tessa");
        if (ticks == 800 || ticks == 830 || ticks == 860) ui(net.minecraft.sounds.SoundEvents.BELL_BLOCK, 0.8f, 0.7f);
        if (ticks == 880) ui(OhmSounds.STARS_FADE.get(), 0.7f, 0.9f);
        if (ticks == 930) Subtitles.say(0, "ohm.npc.hale", "ohm.fala.cidade.estrelas");
        boolean skip = ticks > 30 && skipCheck(mc);
        if (skip || ticks >= CITY_LEN) {
            if (ticks < 60) PacketDistributor.sendToServer(new Payloads.Action("city_gate", 0));
            Subtitles.clear();
            stop();
        }
    }

    private static void bossTick(Minecraft mc) {
        if (ticks == 200) Subtitles.say(0, "ohm.npc.hale", "ohm.fala.hale.devorador");
        if (ticks >= BOSS_LEN) stop();
    }

    /** Segurar Espaço por 1 s pula (a cena atual vai direto ao ponto seguro seguinte). */
    private static boolean skipCheck(Minecraft mc) {
        if (mc.screen == null && mc.options.keyJump.isDown()) skipHold++;
        else skipHold = Math.max(0, skipHold - 2);
        return skipHold >= 20;
    }

    // ------------------------------------------------------------------ câmera por quadro
    @SubscribeEvent
    public static void frame(RenderFrameEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (scene == Scene.NONE || cam == null || mc.player == null) return;
        float pt = mc.isPaused() ? 0 : event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float t = ticks + pt;
        Vec3[] pl = switch (scene) {
            case OPENING -> opening(t);
            case CREATION -> creation(mc, t);
            case RIDE -> ride(mc, t);
            case BOSS -> boss(mc, t);
            case ARRIVAL -> arrival(t);
            case CITY -> city(t);
            default -> new Vec3[] {mc.player.getEyePosition(), mc.player.getEyePosition().add(mc.player.getLookAngle())};
        };
        Vec3 p = pl[0];
        if (shake > 0.01f) {
            double s = shake * 0.12;
            p = p.add(Mth.sin(t * 2.7f) * s, Mth.sin(t * 3.9f + 1) * s, Mth.cos(t * 3.1f) * s);
        }
        Vec3 d = pl[1].subtract(p);
        float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90f;
        float pitch = (float) -(Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG);
        place(p, yaw, pitch);
    }

    private static void place(Vec3 p, float yaw, float pitch) {
        cam.setPos(p.x, p.y, p.z);
        cam.xo = cam.xOld = p.x;
        cam.yo = cam.yOld = p.y;
        cam.zo = cam.zOld = p.z;
        float prev = cam.getYRot();
        float y = prev + Mth.wrapDegrees(yaw - prev);
        cam.setYRot(y);
        cam.yRotO = y;
        cam.setXRot(pitch);
        cam.xRotO = pitch;
        lastPos = p;
    }

    // ------------------------------------------------------------------ carroça exterior
    /** Posição da carroça desenhada no exterior (ou null quando não está em cena). */
    public static Vec3 wagonPos(float partial) {
        float t = ticks + partial;
        if (scene == Scene.OPENING) {
            return Layout.road(Layout.RIDE_START_X + WAGON_SPEED * t, Layout.GROUND);
        }
        if (scene == Scene.RIDE && t >= 200 && t < 600) {
            double x = Math.min(Layout.CRASH_X, Layout.CRASH_X - WAGON_SPEED * (575 - Math.min(t, 575)));
            return Layout.road(x, Layout.GROUND);
        }
        return null;
    }

    public static float wagonYaw(Vec3 pos) {
        double dz = Layout.roadZ(pos.x + 0.5) - Layout.roadZ(pos.x - 0.5);
        return (float) (Mth.atan2(dz, 1.0) * Mth.RAD_TO_DEG) - 90f;
    }

    /** Pânico dos animais e inclinação da carroça no acidente (0..1). */
    public static float panic(float partial) {
        if (scene != Scene.RIDE) return 0;
        return Mth.clamp((ticks + partial - 530) / (WAVE_HIT - 530f), 0, 1);
    }

    /** Animais e rodas em movimento? */
    public static boolean wagonMoving(float partial) {
        return scene == Scene.OPENING || (scene == Scene.RIDE && ticks + partial < WAVE_HIT + 4);
    }

    // ------------------------------------------------------------------ eventos celestes
    /** Brilho das estrelas: 1 até a Noite sem Estrelas, 0 depois dela (nesta noite). */
    public static float starLevel(float partial) {
        if (scene == Scene.RIDE) return 1 - Mth.clamp((ticks + partial - 340) / 90f, 0, 1);
        if (scene == Scene.OPENING || scene == Scene.CREATION) return 1;
        if (scene == Scene.CITY) return Mth.clamp((ticks + partial - 860) / 140f, 0, 1);
        if (starsBack()) return 1;
        return ClientState.journey().stage() >= JourneyData.FREE ? 0 : 1;
    }

    /** Intensidade do sinal na Agulha Aethari (feixe e anel). */
    public static float signal(float partial) {
        float t = ticks + partial;
        if (scene == Scene.RIDE) {
            if (t < FALL_HIT) return 0;
            return Mth.clamp((t - FALL_HIT) / 4f, 0, 1) * (t > 600 ? Mth.clamp(1 - (t - 600) / 60f, 0.25f, 1) : 1);
        }
        return ClientState.journey().stage() >= JourneyData.FREE ? 0.25f : 0;
    }

    /** Raio da onda do sinal (blocos a partir da Agulha) — o "ataque" que alcança a carroça. */
    public static float waveRadius(float partial) {
        float t = ticks + partial;
        if (scene != Scene.RIDE || t < FALL_HIT + 2 || t > 600) return -1;
        Vec3 n = needleTop(), c = Layout.road(Layout.CRASH_X, n.y);
        double dist = Math.hypot(n.x - c.x, n.z - c.z);
        return (float) ((t - FALL_HIT - 2) * dist / (WAVE_HIT - FALL_HIT - 2));
    }

    /** Onde está o que cai do céu (ou null). Vem do alto, do lugar onde as estrelas sumiram, e acelera. */
    public static Vec3 fallPos(float partial) {
        float t = ticks + partial;
        if (scene != Scene.RIDE || t < FALL_START || t > FALL_HIT) return null;
        double k = (t - FALL_START) / (double) (FALL_HIT - FALL_START);
        return lerp(fallOrigin(), needleTop(), k * k);
    }

    private static Vec3 fallOrigin() {
        return needleTop().add(-70, 170, 55);
    }

    /** Clarão do impacto na Agulha (0..1, decai). */
    public static float impact(float partial) {
        float t = ticks + partial;
        if (scene != Scene.RIDE || t < FALL_HIT || t > FALL_HIT + 30) return 0;
        return (t - FALL_HIT) / 30f;
    }

    /** As estrelas voltam no fim da chegada a Havenfall. */
    private static boolean starsBack() {
        return ClientState.journey().has(JourneyData.F_HAVENFALL);
    }

    // ------------------------------------------------------------------ planos
    private static Vec3 needleTop() {
        return new Vec3(Layout.NEEDLE.getX() + 0.5, Layout.NEEDLE.getY() + 46, Layout.NEEDLE.getZ() + 0.5);
    }

    private static Vec3 lerp(Vec3 a, Vec3 b, double k) {
        return a.lerp(b, Mth.clamp(k, 0, 1));
    }

    private static double ease(double k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }

    private static Vec3[] opening(float t) {
        Vec3 w = Layout.road(Layout.RIDE_START_X + WAGON_SPEED * t, Layout.GROUND);
        if (t < 160) {
            // Plano geral alto entre troncos gigantes: a carroça pequena sob a mata.
            double k = ease(t / 160.0);
            Vec3 p = new Vec3(-38 - 6 * k, 80 - 8 * k, Layout.roadZ(-40) + 17 - 3 * k);
            return new Vec3[] {p, w.add(0, 1.2, 0)};
        }
        if (t < 270) {
            // Junto às rodas, acompanhando.
            double k = (t - 160) / 110.0;
            Vec3 p = w.add(1.2 - 2.4 * k, 0.7, 3.4);
            return new Vec3[] {p, w.add(2.2, 1.0, 0)};
        }
        if (t < 420) {
            // Plano do céu, reservado ao título; estrelas ainda inteiras.
            double k = ease((t - 270) / 150.0);
            Vec3 p = Layout.road(-14 + 6 * k, Layout.GROUND).add(0, 44 + 6 * k, 4);
            Vec3 look = p.add(10, 1.5 + 4.5 * k, -2);
            return new Vec3[] {p, look};
        }
        // Aproxima-se por trás e atravessa a cortina (corte oculto no escuro).
        double k = ease((t - 420) / 110.0);
        float yaw = wagonYaw(w) * Mth.DEG_TO_RAD;
        Vec3 back = new Vec3(Mth.sin(yaw), 0, -Mth.cos(yaw));
        Vec3 p = w.add(back.scale(10 - 7.5 * k)).add(0, 2.6 - 0.9 * k, 0);
        return new Vec3[] {p, w.add(0, 1.6, 0)};
    }

    private static Vec3[] creation(Minecraft mc, float t) {
        // Personagem sentado no banco; câmera do lado do Hale, deixando a metade esquerda ao editor.
        Vec3 seat = Layout.SEAT_PLAYER;
        if (framingFrom != framing) {
            framingBlend = 0;
            framingFrom = framing;
        }
        framingBlend = Math.min(1, framingBlend + 0.02f);
        float breathe = Mth.sin(t * 0.03f) * 0.04f;
        Vec3 body = seat.add(0, 0.9, 0);
        Vec3[] shot = switch (framing) {
            case 1 -> new Vec3[] {seat.add(-0.75, 1.55 + breathe, 1.95), seat.add(-0.55, 1.4, 0)};
            case 2 -> new Vec3[] {seat.add(1.55, 1.55 + breathe, 1.6), seat.add(-0.2, 1.25, 0)};
            case 3 -> new Vec3[] {seat.add(-0.6, 1.1 + breathe, 1.4), seat.add(-0.45, 0.85, 0)};
            default -> new Vec3[] {seat.add(-1.05, 1.45 + breathe, 2.95), body.add(-0.95, 0.1, 0)};
        };
        double k = ease(framingBlend);
        Vec3 p = lerp(lastPos.distanceTo(shot[0]) > 6 ? shot[0] : lastPos, shot[0], k < 1 ? 0.12 : 1);
        return new Vec3[] {p, shot[1]};
    }

    private static Vec3[] ride(Minecraft mc, float t) {
        Vec3 seat = Layout.SEAT_PLAYER;
        if (t < 200) {
            // Interior: dois planos entre o viajante e Hale.
            float bob = Mth.sin(t * 0.35f) * 0.03f;
            if (t < 110) return new Vec3[] {seat.add(-1.2, 1.6 + bob, 1.9), Layout.SEAT_HALE.add(0, 1.3, 0)};
            return new Vec3[] {Layout.SEAT_HALE.add(-1.0, 1.6 + bob, -1.3), seat.add(0, 1.3, 0)};
        }
        Vec3 w = wagonPos(0);
        if (w == null) w = Layout.road(Layout.CRASH_X, Layout.GROUND);
        Vec3 wn = Layout.road(Math.min(Layout.CRASH_X, Layout.CRASH_X - WAGON_SPEED * (575 - Math.min(t, 575))), Layout.GROUND);
        if (t < 330) {
            double k = (t - 200) / 130.0;
            return new Vec3[] {wn.add(-6 + 4 * k, 3.5, -9), wn.add(1, 1.2, 0)};
        }
        if (t < 450) {
            // Noite sem Estrelas: olhar para o alto enquanto as estrelas se apagam.
            double k = ease((t - 330) / 120.0);
            Vec3 p = wn.add(-6, 40 + 5 * k, 3);
            // Começa com a borda da copa embaixo do quadro e sobe para o céu vazio.
            return new Vec3[] {p, p.add(10, -2.5 + 7.5 * k, -1)};
        }
        if (t < FALL_START) {
            // Na direção da Agulha, ainda apagada, sobre a copa.
            Vec3 top = needleTop();
            double k = ease((t - 450) / (FALL_START - 450.0));
            Vec3 p = wn.add(-5, 34, 6);
            return new Vec3[] {p, lerp(top.add(0, -10, 0), top.add(0, 10, 0), k)};
        }
        if (t < 482) {
            // Algo cai do céu: câmera baixa na estrada, olhando para o alto e seguindo a queda.
            Vec3 f = fallPos(0);
            if (f == null) f = needleTop();
            Vec3 p = wn.add(-3.5, 2.2, 4.5);
            return new Vec3[] {p, f};
        }
        if (t < FALL_HIT + 8) {
            // Plano aberto: o rastro desce sobre a Agulha; empurra devagar até o impacto.
            Vec3 top = needleTop();
            double k = ease((t - 482) / (FALL_HIT + 8 - 482.0));
            Vec3 p = top.add(-62 + 10 * k, -18 + 4 * k, 34 - 6 * k);
            Vec3 f = fallPos(0);
            return new Vec3[] {p, f != null ? lerp(f, top, 0.35) : top.add(0, -6, 0)};
        }
        if (t < 530) {
            // O clarão: a Agulha acende e a onda nasce na base, vista de longe e do alto.
            Vec3 top = needleTop();
            double k = ease((t - FALL_HIT - 8) / 22.0);
            Vec3 p = top.add(-48 - 10 * k, -6 + 6 * k, -30 - 4 * k);
            return new Vec3[] {p, top.add(0, -30, 0)};
        }
        if (t < 552) {
            // Os animais sentem antes: perto das cabeças, câmera tremendo.
            double k = ease((t - 530) / 22.0);
            return new Vec3[] {wn.add(5.5 - k, 1.4, 3.2), wn.add(3.2, 1.3 + 0.2 * k, 0)};
        }
        if (t < WAVE_HIT - 6) {
            // A onda vem pela mata na direção da carroça: câmera atrás, carroça em primeiro plano.
            double k = ease((t - 552) / (WAVE_HIT - 6 - 552.0));
            return new Vec3[] {wn.add(-8 + 2 * k, 2.6 - 0.6 * k, 3.5), wn.add(10, 1.6, -1)};
        }
        // Impacto: plano lateral baixo e próximo, quase parado.
        double k = ease((t - (WAVE_HIT - 6)) / 16.0);
        return new Vec3[] {wn.add(-1 + 1.5 * k, 1.0, 6.5), wn.add(0, 1.2 + 0.5 * k, 0)};
    }

    /** Primeira posição de câmera com linha de visão livre até o alvo (troncos e copas atrapalham). */
    private static Vec3 unblocked(Minecraft mc, Vec3 target, Vec3... options) {
        for (Vec3 o : options) {
            // Da câmera para o alvo; um bloqueio colado ao alvo (pedra da fenda, o próprio chão) não conta.
            var hit = mc.level.clip(new net.minecraft.world.level.ClipContext(o, target,
                    net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE,
                    net.minecraft.world.phys.shapes.CollisionContext.empty()));
            boolean clear = hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS || hit.getLocation().distanceTo(target) < 2.5;
            if (clear) {
                // Gente no caminho (Hale, Tessa, o próprio viajante) também tapa o plano.
                var box = new net.minecraft.world.phys.AABB(o, target).inflate(1.0);
                for (var e : mc.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, box)) {
                    if (e instanceof com.ohm.entity.Devorador) continue;
                    if (e.getBoundingBox().inflate(0.3).clip(o, target).isPresent() || e.getBoundingBox().inflate(0.3).contains(o)) {
                        clear = false;
                        break;
                    }
                }
            }
            if (clear) {
                if (shotLog != o.hashCode()) {
                    shotLog = o.hashCode();
                    OhmMod.LOGGER.info("[OHM] plano livre escolhido em {}", o);
                }
                return o;
            }
        }
        return options[options.length - 1];
    }

    /**
     * Havenfall: o portão se abre, a câmera entra pela rua comercial, sobe sobre os telhados,
     * contorna a fonte da praça, passa pela forja, pela Guilda e pelo Templo, e termina subindo
     * para o céu, onde as estrelas voltam.
     */
    private static Vec3[] city(float t) {
        double gx = Layout.HAVENFALL_X, cz = com.ohm.campaign.HavenfallBuilder.cz(), g = Layout.GROUND;
        double px = com.ohm.campaign.HavenfallBuilder.PLAZA_X + 0.5, tx = com.ohm.campaign.HavenfallBuilder.TEMPLE_X;
        if (t < 150) {
            double k = ease(t / 150.0);
            return new Vec3[] {new Vec3(gx - 17 + 7 * k, g + 1.8 + 0.6 * k, cz + 0.5), new Vec3(gx + 6, g + 3.2, cz + 0.5)};
        }
        if (t < 300) {
            double k = ease((t - 150) / 150.0);
            return new Vec3[] {new Vec3(gx - 8 + 34 * k, g + 2.6 + 1.6 * k, cz + 0.5 - 1.2 * k), new Vec3(gx + 30 + 20 * k, g + 3, cz + 0.5)};
        }
        if (t < 420) {
            double k = ease((t - 300) / 120.0);
            return new Vec3[] {new Vec3(268 + 14 * k, g + 20 + 3 * k, cz - 15 + 2 * k), new Vec3(288 + 4 * k, g + 1, cz + 2)};
        }
        if (t < 560) {
            double k = (t - 420) / 140.0;
            double a = Math.toRadians(200 + 110 * ease(k));
            return new Vec3[] {new Vec3(px + Math.cos(a) * 13, g + 5.5 - k, cz + 0.5 + Math.sin(a) * 13), new Vec3(px, g + 2.5, cz + 0.5)};
        }
        if (t < 660) {
            double k = ease((t - 560) / 100.0);
            return new Vec3[] {new Vec3(px - 5 + 3 * k, g + 3.2, cz + 9.5 + 2 * k), new Vec3(px, g + 1.8, cz + 20)};
        }
        if (t < 770) {
            double k = ease((t - 660) / 110.0);
            return new Vec3[] {new Vec3(px + 5 - 3 * k, g + 8.5, cz + 7 - k), new Vec3(px, g + 8 + 2 * k, cz - 14)};
        }
        if (t < 880) {
            double k = ease((t - 770) / 110.0);
            return new Vec3[] {new Vec3(tx - 30 + 10 * k, g + 3 + 2 * k, cz + 3.5 - 2 * k), new Vec3(tx + 4, g + 8 + 3 * k, cz + 0.5)};
        }
        // Sobe sobre a cidade e inclina para o céu: as estrelas voltam.
        double k = ease((t - 880) / 200.0);
        Vec3 p = new Vec3(px - 6 - 14 * k, g + 22 + 34 * k, cz + 30 + 10 * k);
        Vec3 city = new Vec3(px + 4, g, cz);
        Vec3 sky = p.add(40, 70, -60);
        return new Vec3[] {p, lerp(city, sky, ease((t - 900) / 140.0))};
    }

    /** Chegada: a câmera sobe pela estrada até enquadrar a muralha e as torres com as lanternas. */
    private static Vec3[] arrival(float t) {
        double gx = Layout.HAVENFALL_X;
        double k = ease(Math.min(1, t / 220.0));
        Vec3 p = Layout.road(gx - 26 + 10 * k, Layout.GROUND).add(0, 2.0 + 5 * k, 0);
        Vec3 look = Layout.road(gx, Layout.GROUND).add(0, 5 + 2 * k, 0);
        return new Vec3[] {p, look};
    }

    private static Vec3[] boss(Minecraft mc, float t) {
        // Enquadra o Devorador onde ele está de fato (ele avança da fenda na direção do viajante).
        Vec3 f = Layout.BOSS_FISSURE;
        var dv = mc.level.getEntitiesOfClass(com.ohm.entity.Devorador.class,
                new net.minecraft.world.phys.AABB(BlockPos.containing(f)).inflate(48));
        if (!dv.isEmpty()) {
            Vec3 e = dv.get(0).position();
            f = new Vec3(e.x, f.y, e.z);
        }
        Vec3 pp = mc.player.position();
        Vec3 dir = f.subtract(pp).multiply(1, 0, 1).normalize();
        Vec3 side = new Vec3(-dir.z, 0, dir.x);
        if (t < 120) {
            double k = ease(t / 120.0);
            Vec3 p = f.add(dir.scale(-16 + 3 * k)).add(side.scale(4)).add(0, 3.0, 0);
            return new Vec3[] {p, f.add(0, 1.5 + 3 * k, 0)};
        }
        if (t < 230) {
            // Contra-plongée: o Devorador ergue-se e ruge.
            Vec3 look = f.add(0, 3.8, 0);
            Vec3 p = unblocked(mc, look,
                    f.add(dir.scale(-10)).add(side.scale(5)).add(0, 1.0, 0),
                    f.add(dir.scale(-9)).add(side.scale(-3)).add(0, 0.6, 0),
                    f.add(dir.scale(-9)).add(side.scale(3)).add(0, 0.6, 0),
                    f.add(dir.scale(-7)).add(0, 0.8, 0),
                    f.add(dir.scale(-6)).add(side.scale(-2)).add(0, 1.2, 0),
                    f.add(dir.scale(-6)).add(side.scale(2)).add(0, 1.2, 0),
                    f.add(dir.scale(-5)).add(0, 1.6, 0));
            return new Vec3[] {p, look};
        }
        double k = ease((t - 230) / 100.0);
        Vec3 behind = pp.add(dir.scale(-3.2)).add(side.scale(0.9)).add(0, 2.1, 0);
        return new Vec3[] {lerp(behind.add(dir.scale(-2)), behind, k), f.add(0, 2.5, 0)};
    }

    // ------------------------------------------------------------------ apresentação
    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        if (scene == Scene.NONE) return;
        float t = ticks + (float) event.getPartialTick();
        double f = switch (scene) {
            case CREATION -> framing == 1 ? 46 : framing == 3 ? 48 : 55;
            case OPENING -> t >= 270 && t < 420 ? 62 : 58;
            case RIDE -> t < 200 ? 56 : t >= FALL_START && t < 482 ? 50 : 60;
            case CITY -> t >= 880 ? 64 : 58;
            default -> 60;
        };
        event.setFOV(f + fovKick * 14);
    }

    /** Tremor também gira a câmera (impactos da queda e da onda). */
    @SubscribeEvent
    public static void roll(ViewportEvent.ComputeCameraAngles event) {
        if (scene == Scene.NONE || shake < 0.05f) return;
        float t = ticks + (float) event.getPartialTick();
        event.setRoll(event.getRoll() + shake * 5f * Mth.sin(t * 1.9f) + shake * 2f * Mth.sin(t * 4.3f));
    }

    @SubscribeEvent
    public static void hideLayers(RenderGuiLayerEvent.Pre event) {
        if (scene != Scene.NONE) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void hand(RenderHandEvent event) {
        if (scene != Scene.NONE) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void lockMove(MovementInputUpdateEvent event) {
        if (scene != Scene.NONE) {
            var in = event.getInput();
            in.forwardImpulse = 0;
            in.leftImpulse = 0;
            in.up = in.down = in.left = in.right = in.jumping = in.shiftKeyDown = false;
        }
    }

    @SubscribeEvent
    public static void lockUse(InputEvent.InteractionKeyMappingTriggered event) {
        if (scene != Scene.NONE) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        scene = Scene.NONE;
        cam = null;
        wakeStart = -1;
        readyLatched = false;
        chunksSince = 0;
        savedType = null;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void overlay(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics g = event.getGuiGraphics();
        int w = g.guiWidth(), h = g.guiHeight();
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float t = ticks + pt;
        if (wakeStart >= 0) {
            float s = (System.currentTimeMillis() - wakeStart) / 1000f;
            if (s > 6) wakeStart = -1;
            else {
                float black = Mth.clamp(1 - s / 2.5f, 0, 1);
                g.fill(0, 0, w, h, Subtitles.alpha(0x000000, black));
                vignette(g, w, h, Mth.clamp(1 - (s - 1) / 5f, 0, 1));
            }
        }
        if (scene == Scene.NONE) return;
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        boolean bars = scene != Scene.CREATION && !(scene == Scene.RIDE && t < 200);
        if (bars) {
            int bh = h / 9;
            g.fill(0, 0, w, bh, 0xFF000000);
            g.fill(0, h - bh, w, h, 0xFF000000);
        }
        float black = 0;
        if (scene == Scene.OPENING) {
            black = Math.max(1 - t / 40f, Mth.clamp((t - 500) / 40f, 0, 1));
            if (t >= 290 && t < 410) {
                float a = Mth.clamp(Math.min((t - 290) / 30f, (410 - t) / 30f), 0, 1);
                title(g, w, h, a);
            }
        } else if (scene == Scene.CREATION) {
            black = Mth.clamp(1 - t / 30f, 0, 1);
        } else if (scene == Scene.RIDE) {
            if (t > 195 && t < 205) black = 1 - Math.abs(t - 200) / 5f;
            // Clarão do impacto na Agulha e do choque da onda na carroça.
            if (t >= FALL_HIT && t < FALL_HIT + 10) g.fill(0, 0, w, h, Subtitles.alpha(0xF5ECFF, 1 - (t - FALL_HIT) / 10f));
            if (t >= WAVE_HIT && t < WAVE_HIT + 6) g.fill(0, 0, w, h, Subtitles.alpha(0xF5ECFF, 1 - (t - WAVE_HIT) / 6f));
            if (t >= WAVE_HIT + 10) black = Mth.clamp((t - WAVE_HIT - 10) / 4f, 0, 1);
            if (t > 520 && t < WAVE_HIT + 12) vignette(g, w, h, (t - 520) / (WAVE_HIT - 520f));
        } else if (scene == Scene.ARRIVAL) {
            if (t >= 60 && t < 280) {
                float a = Mth.clamp(Math.min((t - 60) / 25f, (280 - t) / 25f), 0, 1);
                Component n = Component.translatable("ohm.chegada.titulo");
                Component sub = Component.translatable("ohm.chegada.sub");
                g.pose().pushPose();
                g.pose().translate(w / 2f, h * 0.3f, 0);
                g.pose().scale(2.6f, 2.6f, 1);
                g.drawString(mc.font, n, -mc.font.width(n) / 2, 0, Subtitles.alpha(0xF5E6C3, a), true);
                g.pose().popPose();
                g.fill(w / 2 - 70, (int) (h * 0.3f) + 28, w / 2 + 70, (int) (h * 0.3f) + 29, Subtitles.alpha(0xC9A55A, a * 0.8f));
                g.drawString(mc.font, sub, w / 2 - mc.font.width(sub) / 2, (int) (h * 0.3f) + 33, Subtitles.alpha(0xA89C84, a), true);
            }
            black = Math.max(Mth.clamp(1 - t / 15f, 0, 1), Mth.clamp((t - ARRIVAL_LEN + 15) / 15f, 0, 1));
        } else if (scene == Scene.CITY) {
            // Título logo que o portão se abre, e de novo sobre as estrelas no fim.
            if (t >= 70 && t < 230) title(g, w, h, Mth.clamp(Math.min((t - 70) / 30f, (230 - t) / 30f), 0, 1));
            if (t >= 300 && t < 420) {
                float a = Mth.clamp(Math.min((t - 300) / 20f, (420 - t) / 20f), 0, 1);
                Component n = Component.translatable("ohm.chegada.titulo");
                Component sub = Component.translatable("ohm.chegada.sub");
                g.pose().pushPose();
                g.pose().translate(w / 2f, h * 0.74f, 0);
                g.pose().scale(2.2f, 2.2f, 1);
                g.drawString(mc.font, n, -mc.font.width(n) / 2, 0, Subtitles.alpha(0xF5E6C3, a), true);
                g.pose().popPose();
                g.drawString(mc.font, sub, w / 2 - mc.font.width(sub) / 2, (int) (h * 0.74f) + 24, Subtitles.alpha(0xA89C84, a), true);
            }
            if (t >= 990 && t < CITY_LEN - 10) title(g, w, h, Mth.clamp(Math.min((t - 990) / 40f, (CITY_LEN - 10 - t) / 30f), 0, 1));
            black = Math.max(Mth.clamp(1 - t / 20f, 0, 1), Mth.clamp((t - CITY_LEN + 14) / 14f, 0, 1));
        } else if (scene == Scene.BOSS) {
            if (t >= 190 && t < 310) {
                float a = Mth.clamp(Math.min((t - 190) / 20f, (310 - t) / 25f), 0, 1);
                Component n = Component.translatable("ohm.chefe.devorador");
                Component sub = Component.translatable("ohm.chefe.devorador.sub");
                g.pose().pushPose();
                g.pose().translate(w / 2f, h * 0.68f, 0);
                g.pose().scale(2.2f, 2.2f, 1);
                g.drawString(mc.font, n, -mc.font.width(n) / 2, 0, Subtitles.alpha(0xD8C9F5, a), true);
                g.pose().popPose();
                g.drawString(mc.font, sub, w / 2 - mc.font.width(sub) / 2, (int) (h * 0.68f) + 24, Subtitles.alpha(0xA89C84, a), true);
                g.fill(w / 2 - 70, (int) (h * 0.68f) + 20, w / 2 + 70, (int) (h * 0.68f) + 21, Subtitles.alpha(0xA58AF0, a * 0.8f));
            }
            black = Math.max(Mth.clamp(1 - t / 12f, 0, 1), Mth.clamp((t - BOSS_LEN + 12) / 12f, 0, 1) * 0.0f);
        }
        if (black > 0) g.fill(0, 0, w, h, Subtitles.alpha(0x000000, black));
        // Dica de pular (abertura e viagem).
        if ((scene == Scene.OPENING || scene == Scene.CITY || (scene == Scene.RIDE && t > 30 && t < WAVE_HIT)) && black < 0.9f) {
            Component c = Component.translatable("ohm.cena.pular");
            int a = skipHold > 0 ? 220 : 110;
            g.drawString(mc.font, c, w - mc.font.width(c) - 10, h - 10 - (bars ? h / 9 - 4 : 6), (a << 24) | 0xC8BBA0, false);
            if (skipHold > 0) {
                int bw = mc.font.width(c);
                g.fill(w - bw - 10, h - (bars ? h / 9 - 4 : 6) + 1, w - bw - 10 + bw * skipHold / 20, h - (bars ? h / 9 - 4 : 6) + 2, 0xFFC5904B);
            }
        }
        g.pose().popPose();
    }

    private static void title(GuiGraphics g, int w, int h, float a) {
        Minecraft mc = Minecraft.getInstance();
        int scale = Math.max(1, Math.min(3, Math.round(w * 0.34f / 128)));
        int lw = 128 * scale, lh = 48 * scale;
        int x = (w - lw) / 2, y = h / 2 - lh + 6;
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.setColor(1, 1, 1, a);
        g.blit(LOGO, x, y, lw, lh, 0, 0, 128, 48, 128, 48);
        g.setColor(1, 1, 1, 1);
        Component sub = Component.translatable("ohm.menu.subtitulo");
        g.drawString(mc.font, sub, (w - mc.font.width(sub)) / 2, y + lh + 4, Subtitles.alpha(0xF5E6C3, a), true);
    }

    private static void vignette(GuiGraphics g, int w, int h, float a) {
        if (a <= 0) return;
        int steps = 10;
        for (int i = 0; i < steps; i++) {
            int inset = i * Math.min(w, h) / 28;
            int al = (int) (a * 18);
            g.fill(0, inset, inset + 1, h - inset, al << 24);
            g.fill(w - inset - 1, inset, w, h - inset, al << 24);
            g.fill(0, 0, w, inset, al << 24);
            g.fill(0, h - inset, w, h, al << 24);
        }
    }

    /** Usado pelo renderizador do jogador: em cena, o avatar local deve aparecer. */
    public static boolean showsLocalPlayer() {
        return scene != Scene.NONE;
    }

    public static Entity camera() {
        return cam;
    }
}
