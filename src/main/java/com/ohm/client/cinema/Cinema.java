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
    public enum Scene { NONE, OPENING, CREATION, RIDE, BOSS, ARRIVAL, CITY, TALK }

    public static final int OPENING_LEN = 240, RIDE_LEN = 460, BOSS_LEN = 340, ARRIVAL_LEN = 300, CITY_LEN = 1110;
    /** Queda do céu: começa, toca a Agulha; a onda sai dela e alcança a carroça. */
    public static final int FALL_START = 452, FALL_HIT = 500, WAVE_HIT = 578;
    /** Fronteira do interior da carroça: a cena só sai dele quando a última fala é confirmada (sem cronômetro). */
    public static final int INT_LEN = 100_000;
    /** Tick da abertura em que o risco frio passa entre as copas. */
    private static final int OPEN_HINT = 96;
    /** Onde a parte externa da viagem começa depois da conversa: o céu já perdendo as estrelas. */
    private static final int EXT_START = 438; // 1 s de saída pela lona + 7 s até o choque = 8 s da última confirmação
    private static final double WAGON_SPEED = 0.12;
    private static final ResourceLocation LOGO = OhmMod.id("textures/gui/logo_ohm.png");

    private static Scene scene = Scene.NONE;
    private static int ticks, prevTicks, step = 1;

    /** O relógio da cena passou por {@code n} neste tick (vale com passos maiores que 1). */
    private static boolean cross(int n) {
        return prevTicks < n && ticks >= n;
    }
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

    /** Tempo da parte externa da viagem (o relógio da queda), ou -1 fora dela. */
    public static float rideTime(float partial) {
        return scene == Scene.RIDE && ticks >= INT_LEN ? rt(partial) : -1;
    }

    /** Tempo da abertura, ou -1 fora dela. */
    public static float openingTime(float partial) {
        return scene == Scene.OPENING ? ticks + partial : -1;
    }

    /** Onde fica a lente rente ao chão do primeiro plano da abertura. */
    public static Vec3 openingLens() {
        return Layout.road(Layout.RIDE_START_X + WAGON_SPEED * 72, Layout.GROUND).add(0.3, 0.3, 3.4);
    }

    /** Centro da onda do sinal (topo da Agulha). */
    public static Vec3 waveCenter() {
        return needleTop();
    }

    /** Planos em que o céu precisa de uma fresta limpa (o risco frio, a queda e a onda). */
    public static boolean clearSkyShot() {
        if (scene == Scene.OPENING) return ticks >= 70 && ticks <= 125;
        if (scene == Scene.RIDE) return ticks >= INT_LEN && rt(0) < 620;
        return false;
    }

    public static Scene scene() {
        return scene;
    }

    public static float time(float partial) {
        return scene == Scene.RIDE ? rt(partial) : ticks + partial;
    }

    /** Relógio da viagem: o interior fica em 0..199 e o exterior segue a linha antiga (200..660). */
    private static float rt(float partial) {
        float raw = ticks + partial;
        return raw < INT_LEN ? Math.min(raw, 199.9f) : raw - INT_LEN + EXT_START;
    }

    public static int rawTicks() {
        return ticks;
    }

    public static boolean titleShowing() {
        return scene == Scene.CITY && cityTitleAt >= 0 && ticks - cityTitleAt > 30 && ticks < cityEndAt - 10;
    }

    private static int rtick() {
        return ticks < INT_LEN ? -1 : ticks - INT_LEN + EXT_START;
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
        if (scene == Scene.NONE) {
            savedType = userType(mc);
            com.ohm.compat.EpicFightBridge.suspend(); // o clique não vira golpe durante cenas e conversas
        }
        scene = s;
        ticks = 0;
        sentDone = false;
        skipHold = 0;
        shake = 0;
        fovKick = 0;
        intShot = 0;
        tailAt = -1;
        cityTitleAt = -1;
        cityEndAt = -1;
        titlePending = false;
        crickets = true;
        queued = false;
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        // O aviso de tutorial do Minecraft ("Move with W, A, S and D") não aparece na campanha.
        mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
        mc.setCameraEntity(cam);
        if (s == Scene.CREATION) {
            framing = 0;
            framingBlend = 1;
            if (!(mc.screen instanceof CreationScreen)) mc.setScreen(new CreationScreen());
        }
    }

    /** Perspectiva que o jogador escolheu fora das cenas (padrão da campanha: terceira pessoa). */
    private static CameraType chosenType = CameraType.THIRD_PERSON_BACK, lastSeenType;
    private static boolean campaignCamSet;

    private static CameraType userType(Minecraft mc) {
        return chosenType;
    }

    /** Durante cenas: F5 (ou a tecla remapeada) não faz nada e não deixa troca pendente. */
    @SubscribeEvent
    public static void lockPerspective(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options == null) return;
        if (scene != Scene.NONE) {
            while (mc.options.keyTogglePerspective.consumeClick()) { /* descarta */ }
            if (mc.options.getCameraType() != CameraType.FIRST_PERSON)
                mc.options.setCameraType(CameraType.FIRST_PERSON);
        } else if (mc.player != null && ClientState.inCampaign()) {
            CameraType cur = mc.options.getCameraType();
            if (!campaignCamSet) {
                // Ao entrar (ou continuar) a campanha: terceira pessoa, ou o que o jogador escolheu antes.
                campaignCamSet = true;
                mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
                mc.options.setCameraType(chosenType);
                cur = chosenType;
            } else if (lastSeenType != null && cur != lastSeenType) {
                chosenType = cur; // o jogador apertou F5 (ou a tecla remapeada) fora das cenas
            }
            lastSeenType = cur;
        }
    }

    public static void stop() {
        Minecraft mc = Minecraft.getInstance();
        if (scene != Scene.NONE) com.ohm.compat.EpicFightBridge.resume();
        scene = Scene.NONE;
        if (mc.player != null) mc.setCameraEntity(mc.player);
        if (savedType != null) {
            mc.options.setCameraType(savedType);
            lastSeenType = savedType;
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
        prevTicks = ticks;
        // Havenfall: percurso comprimido (4x) e congelado durante a leitura; o céu e o título em ritmo normal.
        step = scene != Scene.CITY ? 1 : Subtitles.speaking() ? 0 : ticks < 880 ? 6 : cityTitleAt >= 0 ? 1 : 2;
        ticks += step;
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
                if (ticks == 150) Subtitles.say(3, "ohm.npc.hale", "ohm.fala.hale.fim");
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

    // ---- interior da viagem: conversa com Tess, no ritmo da leitura
    private static int intShot, tailAt = -1;
    private static boolean crickets = true, queued;
    private static int cityTitleAt = -1, cityEndAt = -1;
    private static boolean titlePending;

    static {
        Subtitles.markerHandler = Cinema::marker;
    }

    private static void marker(String m) {
        Minecraft mc = Minecraft.getInstance();
        // Marcadores de qualquer fila de falas (reencontro, cidade).
        if (m.equals("batida")) {
            ui(OhmSounds.QUAKE.get(), 0.5f, 0.5f);
            if (scene != Scene.NONE) shake = Math.max(shake, 0.12f * comfort());
            if (scene == Scene.NONE && mc.level != null && mc.player != null) {
                mc.level.playLocalSound(mc.player.getX(), mc.player.getY() - 1, mc.player.getZ(), OhmSounds.QUAKE.get(),
                        net.minecraft.sounds.SoundSource.AMBIENT, 0.5f, 0.55f, false);
            }
            return;
        }
        if (m.equals("dialogo_fim")) {
            PacketDistributor.sendToServer(new Payloads.Action("dialog_end", 0));
            return;
        }
        if (m.equals("titulo")) {
            if (scene == Scene.CITY && cityTitleAt < 0) titlePending = true; // só quando o céu estiver enquadrado
            return;
        }
        if (scene != Scene.RIDE) return;
        if (m.startsWith("plano:")) intShot = Integer.parseInt(m.substring(6));
        else if (m.equals("pedra")) { ui(OhmSounds.WAGON_CREAK.get(), 0.6f, 0.7f); shake = Math.max(shake, 0.25f); }
        else if (m.equals("batida")) { ui(OhmSounds.QUAKE.get(), 0.5f, 0.45f); shake = Math.max(shake, 0.12f); }
        else if (m.equals("grilos")) crickets = false;
        else if (m.equals("fim") && tailAt < 0) tailAt = ticks;
    }

    private static final String[][] CONVERSA = {
        {"@plano:0"}, {"ohm.npc.tess", "ohm.fala.int.1"},
        {"@plano:3"}, {"%jogador", "ohm.fala.int.2"},
        {"@plano:2"}, {"ohm.npc.tess", "ohm.fala.int.3"},
        {"@plano:3"}, {"%jogador", "ohm.fala.int.4"},
        {"@plano:0"}, {"ohm.npc.tess", "ohm.fala.int.5"},
        {"@batida"}, {"@grilos"}, {"@fim"},
    };

    private static void rideTick(Minecraft mc) {
        int rt = rtick();
        if (rt < 0) {
            if (ticks % 34 == 0) ui(OhmSounds.WAGON_WHEELS.get(), 1f, 0.3f);
            if (ticks % 200 == 20 && crickets) ui(OhmSounds.FOREST_NIGHT.get(), 1f, 0.35f);
            if (ticks % 70 == 12) ui(OhmSounds.HOOVES.get(), 1f, 0.18f);
            // Respira antes da primeira fala.
            if (ticks == 30 && !queued) {
                queued = true;
                for (String[] l : CONVERSA) {
                    if (l.length == 1) Subtitles.say(0, "", l[0]);
                    else Subtitles.say(0, l[0], l[1]);
                }
            }
            // A última confirmação é a deixa: batida, grilos calam e, 1,5 s depois, a câmera sai da carroça.
            if (tailAt >= 0 && ticks >= tailAt + 20) { ticks = INT_LEN; Subtitles.clear(); }
            boolean skipI = ticks > 30 && skipCheck(mc);
            if (skipI && !sentDone) {
                sentDone = true;
                Subtitles.clear();
                PacketDistributor.sendToServer(new Payloads.Action("skip", 0));
            }
            return;
        }
        if (rt < 560 && ticks % 34 == 0) ui(OhmSounds.WAGON_WHEELS.get(), 1f, rt < 220 ? 0.3f : 0.5f);
        if (rt < 540 && ticks % 30 == 12 && (rt < 330 || rt > 450)) ui(OhmSounds.HOOVES.get(), 1f, rt < 220 ? 0.2f : 0.45f);
        switch (rt) {
            case EXT_START + 2 -> ui(OhmSounds.STARS_FADE.get(), 1f, 1f);
            case FALL_START -> ui(OhmSounds.STARS_FADE.get(), 1.6f, 0.9f);
            case FALL_START + 20 -> ui(OhmSounds.SIGNAL.get(), 0.6f, 0.7f);
            case FALL_HIT -> {
                ui(OhmSounds.CRASH.get(), 0.6f, 1f);
                ui(OhmSounds.QUAKE.get(), 0.7f, 1f);
                ui(OhmSounds.SIGNAL.get(), 1f, 1f);
                shake = 1.5f * comfort();
                fovKick = 1f * comfort();
            }
            case 530 -> { ui(OhmSounds.QUAKE.get(), 0.8f, 1f); shake = 0.6f * comfort(); }
            case WAVE_HIT -> { ui(OhmSounds.CRASH.get(), 1f, 1f); ui(OhmSounds.QUAKE.get(), 0.6f, 1f); shake = 2.2f * comfort(); fovKick = 1.3f * comfort(); }
            case 610 -> ui(OhmSounds.TINNITUS.get(), 1f, 0.7f);
            default -> { }
        }
        if (rt > FALL_START + 10 && rt < FALL_HIT) shake = Math.max(shake, (0.1f + (rt - FALL_START) / 160f) * comfort());
        if (rt > 520 && rt < WAVE_HIT) shake = Math.max(shake, (0.3f + (rt - 520) / 50f) * comfort());
        boolean skip = skipCheck(mc);
        if (!sentDone && (skip || rt >= 640)) {
            sentDone = true;
            Subtitles.clear();
            PacketDistributor.sendToServer(new Payloads.Action(skip ? "skip" : "ride_done", 0));
        }
        if (rt > RIDE_LEN + 300) stop(); // segurança: nunca prender a câmera
    }

    /** Fator de conforto (menos tremor e clarão): lê config/ohm-conforto.txt, 0.0 a 1.0. */
    private static float comfortValue = -1;

    public static float comfort() {
        if (comfortValue < 0) {
            comfortValue = 1f;
            try {
                java.nio.file.Path f = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("ohm-conforto.txt");
                if (!java.nio.file.Files.exists(f)) {
                    java.nio.file.Files.writeString(f, "# Conforto visual: 1.0 = normal, 0.4 = menos tremor e clarão, 0 = sem tremor.\n1.0\n");
                } else {
                    for (String l : java.nio.file.Files.readAllLines(f)) {
                        l = l.trim();
                        if (!l.isEmpty() && !l.startsWith("#")) { comfortValue = Mth.clamp(Float.parseFloat(l), 0f, 1f); break; }
                    }
                }
            } catch (Exception e) {
                OhmMod.LOGGER.warn("[OHM] config de conforto ilegível: {}", e.toString());
            }
        }
        return comfortValue;
    }

    private static void cityTick(Minecraft mc) {
        if (cross(1)) ui(OhmSounds.MOTIF_WAGON.get(), 0.9f, 0.8f);
        if (cross(40)) {
            PacketDistributor.sendToServer(new Payloads.Action("city_gate", 0));
            ui(net.minecraft.sounds.SoundEvents.WOODEN_DOOR_OPEN, 0.5f, 1f);
            ui(net.minecraft.sounds.SoundEvents.CHAIN_PLACE, 0.6f, 0.8f);
            shake = 0.25f * comfort();
        }
        boolean rescued = ClientState.journey().has(JourneyData.F_RESCUED);
        if (cross(190)) Subtitles.say(0, "ohm.npc.guarda", "ohm.fala.cidade.guarda");
        boolean marked = ClientState.journey().has(JourneyData.F_WRECK_MARKED);
        if (cross(400)) Subtitles.say(0, "ohm.npc.patrulheiro", rescued ? "ohm.fala.cidade.patrulha.resgate"
                : marked ? "ohm.fala.cidade.patrulha.marca" : "ohm.fala.cidade.patrulha");
        if (cross(540)) ui(net.minecraft.sounds.SoundEvents.ANVIL_USE, 1.3f, 0.6f);          // último martelo da forja
        if (cross(660)) ui(net.minecraft.sounds.SoundEvents.CHAIN_PLACE, 0.8f, 0.9f);        // corrente do poço...
        if (cross(668)) ui(net.minecraft.sounds.SoundEvents.BUCKET_FILL, 0.8f, 1f);          // ...o balde toca a água
        if (cross(700)) ui(net.minecraft.sounds.SoundEvents.BUCKET_FILL, 0.6f, 0.35f);       // ...e só depois o poço devolve o som (eco normal)
        if (titlePending && ticks >= 1000) { titlePending = false; cityTitleAt = ticks; cityEndAt = ticks + 110; }
        if (cross(800) || cross(830) || cross(860)) ui(net.minecraft.sounds.SoundEvents.BELL_BLOCK, 0.8f, 0.7f);
        if (cross(880)) {
            ui(OhmSounds.STARS_FADE.get(), 0.7f, 0.9f);
            // Tess percebe o silêncio; só depois da última fala o título aparece.
            Subtitles.say(0, "ohm.npc.tess", "ohm.fala.cidade.escuta");
            Subtitles.say(0, "%jogador", "ohm.fala.cidade.oque");
            Subtitles.say(0, "ohm.npc.tess", "ohm.fala.cidade.grilos");
            Subtitles.say(0, "", "@pausa:30");
            Subtitles.say(0, "", "@titulo");
        }
        if (ticks > 900 && cityTitleAt >= 0 && (ticks - cityTitleAt) % 60 == 5 && ticks - cityTitleAt < 150) ui(OhmSounds.FOREST_NIGHT.get(), 1.2f, 0.4f);
        boolean skip = ticks > 30 && skipCheck(mc);
        if (skip || (cityEndAt >= 0 && ticks >= cityEndAt && !Subtitles.speaking())) {
            if (ticks < 40) PacketDistributor.sendToServer(new Payloads.Action("city_gate", 0));
            PacketDistributor.sendToServer(new Payloads.Action("city_done", 0));
            Subtitles.clear();
            stop();
        }
    }

    /** O Devorador em cena (ou null). */
    private static com.ohm.entity.Devorador devourer(Minecraft mc) {
        var dv = mc.level.getEntitiesOfClass(com.ohm.entity.Devorador.class,
                new net.minecraft.world.phys.AABB(BlockPos.containing(Layout.BOSS_FISSURE)).inflate(48));
        return dv.isEmpty() ? null : dv.get(0);
    }

    /**
     * Relógio compartilhado da apresentação: a idade do Devorador (a mesma do servidor, da arena e do som).
     * Antes de a entidade chegar ao cliente, segura em 0.
     */
    private static float bossAge(Minecraft mc, float pt) {
        var d = devourer(mc);
        if (d == null) return 0;
        if (d.state() != com.ohm.entity.Devorador.INTRO) return com.ohm.entity.Devorador.INTRO_END;
        return d.age() + pt;
    }

    private static boolean bossSkipSent;

    private static void bossTick(Minecraft mc) {
        // Som e quebra vêm do servidor no mesmo relógio; aqui só a câmera e o salto deliberado.
        if (ticks == 1) bossSkipSent = false;
        if (!bossSkipSent && ticks > 10 && skipCheck(mc)) {
            bossSkipSent = true;
            PacketDistributor.sendToServer(new Payloads.Action("boss_skip", 0));
        }
        float a = bossAge(mc, 0);
        // Controle devolvido antes de ele armar o golpe; segurança de 15 s se a entidade sumir.
        if (a >= com.ohm.entity.Devorador.INTRO_END - 10 || ticks >= 300) stop();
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
        float t = ticks + pt * step;
        Vec3[] pl = switch (scene) {
            case OPENING -> opening(t);
            case CREATION -> creation(mc, t);
            case RIDE -> ride(mc, t);
            case BOSS -> boss(mc, t);
            case ARRIVAL -> arrival(t);
            case CITY -> city(t);
            case TALK -> talkShot(mc, t);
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

    // ------------------------------------------------------------------ conversa com NPC
    private static int talkTarget = -1;
    private static Vec3 talkCam, talkLook;
    private static String talkSpeaker = "";

    /** O servidor abriu uma conversa: câmera própria, se nenhuma cena estiver tocando. */
    public static void talkStarted(int entity) {
        Minecraft mc = Minecraft.getInstance();
        talkTarget = entity;
        if (scene != Scene.NONE || mc.player == null) return;
        Vec3 from = mc.gameRenderer.getMainCamera().getPosition();
        start(Scene.TALK);
        talkCam = from;
        talkLook = null;
        cam.setPos(from);
    }

    public static void talkEnded() {
        talkTarget = -1;
        if (scene == Scene.TALK) stop();
    }

    /**
     * Enquadramento por fala: ombro do viajante olhando o rosto de quem fala, três quartos do NPC, ou
     * contraplano quando o viajante fala. A câmera desliza até o ponto e fica parada durante a leitura;
     * nunca atravessa parede (recua até o primeiro bloco no caminho).
     */
    private static Vec3[] talkShot(Minecraft mc, float t) {
        net.minecraft.world.entity.Entity npc = mc.level.getEntity(talkTarget);
        Vec3 me = mc.player.getEyePosition();
        if (npc == null) return new Vec3[] {talkCam == null ? me : talkCam, me.add(mc.player.getLookAngle())};
        Vec3 face = npc.getEyePosition();
        Vec3 dir = new Vec3(face.x - me.x, 0, face.z - me.z);
        if (dir.lengthSqr() < 1e-4) dir = new Vec3(0, 0, 1);
        dir = dir.normalize();
        Vec3 right = new Vec3(-dir.z, 0, dir.x);
        String sp = Subtitles.currentSpeaker();
        if (!sp.isEmpty()) talkSpeaker = sp;
        int line = Subtitles.lineIndex();
        Vec3 want, look;
        if (talkSpeaker.equals("%jogador")) {
            // Contraplano: por cima do ombro do NPC, olhando o viajante.
            want = face.add(dir.scale(0.9)).add(right.scale(-0.75)).add(0, 0.12, 0);
            look = me.add(0, -0.05, 0);
        } else if (line % 2 == 0) {
            // Ombro do viajante (direito), rosto do NPC no terço.
            want = me.subtract(dir.scale(1.25)).add(right.scale(0.62)).add(0, 0.18, 0);
            look = face.add(right.scale(-0.25)).add(0, -0.05, 0);
        } else {
            // Três quartos do NPC, com o cenário atrás dele.
            want = face.subtract(dir.scale(1.9)).add(right.scale(1.5)).add(0, 0.05, 0);
            look = face.add(0, -0.12, 0);
        }
        // Ferido no chão ou sentado: a câmera desce até a altura do rosto.
        if (face.y < me.y - 0.6) want = new Vec3(want.x, Math.max(face.y + 0.25, want.y - (me.y - face.y) * 0.6), want.z);
        net.minecraft.world.phys.BlockHitResult hit = mc.level.clip(new net.minecraft.world.level.ClipContext(look, want,
                net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
            want = hit.getLocation().add(look.subtract(want).normalize().scale(0.25));
        }
        if (talkCam == null) talkCam = want;
        if (talkLook == null) talkLook = look;
        float k = Mth.clamp((t < 12 ? 0.10f : 0.16f), 0, 1);
        talkCam = talkCam.lerp(want, k);
        talkLook = talkLook.lerp(look, k);
        return new Vec3[] {talkCam, talkLook};
    }

    // ------------------------------------------------------------------ carroça exterior
    /** Posição da carroça desenhada no exterior (ou null quando não está em cena). */
    public static Vec3 wagonPos(float partial) {
        float t = scene == Scene.RIDE ? rt(partial) : ticks + partial;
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
        // A carroça só levanta quando a frente da onda chega à roda: ~0,65 s de giro.
        return Mth.clamp((rt(partial) - (WAVE_HIT - 1)) / 13f, 0, 1);
    }

    /** Os animais percebem antes: cabeças erguidas e passo nervoso (sem tombar nada). */
    public static float alarm(float partial) {
        if (scene != Scene.RIDE) return 0;
        return Mth.clamp((rt(partial) - 520) / 40f, 0, 1);
    }

    /** Animais e rodas em movimento? */
    public static boolean wagonMoving(float partial) {
        return scene == Scene.OPENING || (scene == Scene.RIDE && rt(partial) < WAVE_HIT + 4);
    }

    // ------------------------------------------------------------------ eventos celestes
    /** Brilho das estrelas: 1 até a Noite sem Estrelas, 0 depois dela (nesta noite). */
    public static float starLevel(float partial) {
        if (scene == Scene.RIDE) return 1 - Mth.clamp((rt(partial) - EXT_START - 4) / 40f, 0, 1); // apagam em grupos logo depois da saída
        if (scene == Scene.OPENING || scene == Scene.CREATION) return 1;
        if (scene == Scene.CITY) return Mth.clamp((ticks + partial - 860) / 140f, 0, 1);
        if (starsBack()) return 1;
        return ClientState.journey().stage() >= JourneyData.FREE ? 0 : 1;
    }

    /** Intensidade do sinal na Agulha Aethari (feixe e anel). */
    public static float signal(float partial) {
        float t = scene == Scene.RIDE ? rt(partial) : ticks + partial;
        if (scene == Scene.RIDE) {
            if (t < FALL_HIT) return 0;
            return Mth.clamp((t - FALL_HIT) / 4f, 0, 1) * (t > 600 ? Mth.clamp(1 - (t - 600) / 60f, 0.25f, 1) : 1);
        }
        return ClientState.journey().stage() >= JourneyData.FREE ? 0.25f : 0;
    }

    /** Raio da onda do sinal (blocos a partir da Agulha) — o "ataque" que alcança a carroça. */
    public static float waveRadius(float partial) {
        float t = scene == Scene.RIDE ? rt(partial) : ticks + partial;
        if (scene != Scene.RIDE || t < FALL_HIT + 2 || t > 600) return -1;
        Vec3 n = needleTop(), c = Layout.road(Layout.CRASH_X, n.y);
        double dist = Math.hypot(n.x - c.x, n.z - c.z);
        return (float) ((t - FALL_HIT - 2) * dist / (WAVE_HIT - FALL_HIT - 2));
    }

    /** Onde está o que cai do céu (ou null). Vem do alto, do lugar onde as estrelas sumiram, e acelera. */
    public static Vec3 fallPos(float partial) {
        if (scene == Scene.OPENING) {
            // A pista: um risco fino e incompleto entre as copas, por menos de um segundo.
            float u = ticks + partial;
            if (u < OPEN_HINT || u > OPEN_HINT + 16) return null;
            return lerp(fallOrigin(), needleTop(), 0.04 + 0.05 * (u - OPEN_HINT) / 16.0);
        }
        float t = scene == Scene.RIDE ? rt(partial) : ticks + partial;
        if (scene != Scene.RIDE || t < FALL_START || t > FALL_HIT) return null;
        double k = (t - FALL_START) / (double) (FALL_HIT - FALL_START);
        return lerp(fallOrigin(), needleTop(), k * k);
    }

    /** Quanto o rastro já se desfez em filamentos (0 no alto, 1 sobre a Agulha). */
    public static float fallFray(float partial) {
        if (scene != Scene.RIDE) return 0;
        return Mth.clamp((rt(partial) - FALL_START) / (float) (FALL_HIT - FALL_START), 0, 1);
    }

    private static Vec3 fallOrigin() {
        return needleTop().add(-70, 170, 55);
    }

    /** Clarão do impacto na Agulha (0..1, decai). */
    public static float impact(float partial) {
        float t = scene == Scene.RIDE ? rt(partial) : ticks + partial;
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
        // 12 s (prompt 0.6.0): 0–3 s rente ao chão, a folha cruza o quadro e os cascos se aproximam;
        // 3–6 s a roda passa junto da lente, a folha prende na ferragem, a câmera acompanha a roda e sobe
        // até a fresta onde o risco cruza o céu; 6–9 s lateral com parelha, condutor, rédeas e lanternas;
        // 9–12 s a câmera chega à abertura da lona e entra (escurece para a criação).
        Vec3 w = Layout.road(Layout.RIDE_START_X + WAGON_SPEED * t, Layout.GROUND);
        Vec3 c = Layout.road(Layout.RIDE_START_X + WAGON_SPEED * 72, Layout.GROUND).add(0.3, 0.3, 3.4);
        float yaw = wagonYaw(w) * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));   // frente da carruagem
        Vec3 back = fwd.scale(-1);
        Vec3 right = new Vec3(-fwd.z, 0, fwd.x);              // lado da lente (+x local)
        if (t < 60) {
            return new Vec3[] {c.add(0, 0.03 * Mth.sin(t * 0.08f), 0), w.add(fwd.scale(2.4)).add(0, 0.6, 0)};
        }
        if (t < 120) {
            Vec3 hub = com.ohm.client.render.WorldFx.wheelHub(w);
            // Primeiro a lente acompanha a roda, colada ao aro; depois sobe pela lateral até a fresta.
            double f = ease((t - 60) / 22.0);
            Vec3 follow = hub.add(right.scale(1.5)).add(back.scale(0.6)).add(0, 0.15, 0);
            Vec3 p0 = lerp(c, follow, f);
            double k = ease((t - 80) / 40.0);
            Vec3 p = p0.add(0, 7.2 * k, 0).add(right.scale(0.8 * k));
            Vec3 sky = p.add(fallOrigin().subtract(p).normalize().scale(60));
            return new Vec3[] {p, lerp(hub.add(0, 0.1, 0), sky, k)};
        }
        if (t < 180) {
            double k = (t - 120) / 60.0;
            // Lateral longa: da parelha até o banco do condutor, à altura das lanternas.
            Vec3 look = w.add(fwd.scale(3.2 - 1.6 * k)).add(0, 1.7, 0);
            return new Vec3[] {w.add(right.scale(7.2 - 1.2 * k)).add(fwd.scale(2.8 - 2.6 * k)).add(0, 1.9 + 0.3 * k, 0), look};
        }
        double k = ease(Math.min(1, (t - 180) / 54.0));
        // Atrás da carruagem, alinhada à abertura da lona; atravessa as abas e entra no escuro morno.
        Vec3 p = w.add(back.scale(6.5 - 7.4 * k)).add(0, 2.0 - 0.15 * k, 0);
        return new Vec3[] {p, w.add(fwd.scale(2)).add(0, 1.85, 0)};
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
        if (ticks < INT_LEN) {
            // Interior: planos alternados entre o viajante e Tess, trocados pelas falas.
            float bob = Mth.sin(t * 0.35f) * 0.03f;
            Vec3 tess = Layout.SEAT_HALE;
            if (tailAt >= 0) {
                // Fim da conversa: a câmera recua pela abertura da lona e sobe para o céu.
                double k = ease(Math.min(1, (t - tailAt) / 20.0));
                Vec3 p = new Vec3(seat.x - 0.9 - 2.3 * k, seat.y + 1.5 + 0.4 * k, seat.z + 2.0);
                return new Vec3[] {p, p.add(3, 0.1 + 3.6 * k, -0.8 + 0.8 * k)};
            }
            return switch (intShot) {
                case 1 -> new Vec3[] {tess.add(-1.0, 1.6 + bob, -1.3), seat.add(0, 1.3, 0)};
                case 2 -> new Vec3[] {seat.add(-0.9, 1.5 + bob, 1.1), tess.add(0, 1.3, 0)};
                case 3 -> new Vec3[] {tess.add(-0.9, 1.5 + bob, -1.1), seat.add(0, 1.3, 0)};
                default -> new Vec3[] {seat.add(-1.2, 1.6 + bob, 1.9), tess.add(0, 1.3, 0)};
            };
        }
        t = t - INT_LEN + EXT_START;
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
        float pt = t - ticks;
        float a = bossAge(mc, pt);
        Vec3 f = Layout.BOSS_FISSURE;
        var d = devourer(mc);
        if (d != null && a > 110) f = new Vec3(d.getX(), f.y, d.getZ()); // ele já avança: a câmera o segue
        Vec3 pp = mc.player.position();
        Vec3 dir = f.subtract(pp).multiply(1, 0, 1).normalize();
        Vec3 side = new Vec3(-dir.z, 0, dir.x);
        double g = Layout.GROUND;
        if (a < 14) {
            // Silêncio: rente ao chão, seixos tremendo junto às botas.
            Vec3 p = pp.add(side.scale(1.4)).add(dir.scale(-0.6));
            return new Vec3[] {new Vec3(p.x, g + 0.35, p.z), new Vec3(f.x, g + 0.2, f.z)};
        }
        if (a < 42) {
            // Câmera baixa: as garras rompem a laje.
            Vec3 p = f.add(dir.scale(-7.5)).add(side.scale(2.8));
            return new Vec3[] {new Vec3(p.x, g + 0.55, p.z), new Vec3(f.x, g + 0.6 + (a > 28 ? 0.3 : 0), f.z)};
        }
        if (a < 76) {
            // Sobe acompanhando o ombro enquanto ele se puxa para fora.
            double k = ease((a - 42) / 34.0);
            Vec3 p = f.add(dir.scale(-7.5 - 2 * k)).add(side.scale(2.8 + 1.2 * k));
            return new Vec3[] {new Vec3(p.x, g + 0.55 + 2.1 * k, p.z), new Vec3(f.x, g + 0.6 + 2.6 * k, f.z)};
        }
        if (a < 102) {
            Vec3 p = f.add(dir.scale(-9.5)).add(side.scale(4)).add(0, 0, 0);
            return new Vec3[] {new Vec3(p.x, g + 2.65, p.z), new Vec3(f.x, g + 3.0, f.z)};
        }
        if (a < 132) {
            // Contra-plongée: a garganta infla e ele ruge.
            Vec3 look = f.add(0, 3.8, 0);
            Vec3 p = unblocked(mc, look,
                    f.add(dir.scale(-9)).add(side.scale(4)).add(0, 0.8, 0),
                    f.add(dir.scale(-8)).add(side.scale(-3)).add(0, 0.6, 0),
                    f.add(dir.scale(-7)).add(0, 0.8, 0),
                    f.add(dir.scale(-5)).add(0, 1.6, 0));
            return new Vec3[] {p, look};
        }
        // Recua para trás do ombro do viajante: o controle volta já enquadrado.
        double k = ease(Mth.clamp((a - 132) / 18.0, 0, 1));
        Vec3 behind = pp.add(dir.scale(-3.2)).add(side.scale(0.9)).add(0, 2.1, 0);
        return new Vec3[] {lerp(f.add(dir.scale(-8)).add(side.scale(3)).add(0, 1.5, 0), behind, k), f.add(0, 2.5 - 0.6 * k, 0)};
    }

    // ------------------------------------------------------------------ apresentação
    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        if (scene == Scene.NONE) return;
        float t = ticks + (float) event.getPartialTick();
        double f = switch (scene) {
            case CREATION -> framing == 1 ? 46 : framing == 3 ? 48 : 55;
            case OPENING -> t >= 60 && t < 120 ? 64 : 58;
            case RIDE -> ticks < INT_LEN ? 56 : (t - INT_LEN + EXT_START) >= FALL_START && (t - INT_LEN + EXT_START) < 482 ? 50 : 60;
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
        int partner = Subtitles.partner();
        if (scene != Scene.NONE || partner >= 0) {
            Minecraft mc = Minecraft.getInstance();
            if (partner >= 0 && mc.player != null && mc.level != null) {
                // Em conversa: parado, virado para o NPC, sem deslizar.
                var e = mc.level.getEntity(partner);
                if (e != null) mc.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, e.getEyePosition());
                mc.player.setDeltaMovement(0, Math.min(0, mc.player.getDeltaMovement().y), 0);
                mc.player.setSprinting(false);
            }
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
            if (scene != Scene.CREATION) Subtitles.click();
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        talkTarget = -1;
        scene = Scene.NONE;
        cam = null;
        wakeStart = -1;
        readyLatched = false;
        chunksSince = 0;
        savedType = null;
        chosenType = CameraType.THIRD_PERSON_BACK;
        lastSeenType = null;
        campaignCamSet = false;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void overlay(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics g = event.getGuiGraphics();
        int w = g.guiWidth(), h = g.guiHeight();
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float t = scene == Scene.RIDE ? rt(pt) : ticks + pt;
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
            black = Math.max(1 - t / 20f, Mth.clamp((t - 222) / 16f, 0, 1));
        } else if (scene == Scene.CREATION) {
            black = Mth.clamp(1 - t / 30f, 0, 1);
        } else if (scene == Scene.RIDE) {
            if (ticks < INT_LEN) {
                black = Mth.clamp(1 - (ticks + pt) / 40f, 0, 1);
                if (tailAt >= 0) black = Math.max(black, Mth.clamp((ticks + pt - tailAt - 12) / 8f, 0, 1));
            } else black = Mth.clamp(1 - (ticks - INT_LEN + pt) / 14f, 0, 1);
            // Clarão do impacto na Agulha e do choque da onda na carroça.
            if (t >= FALL_HIT && t < FALL_HIT + 10) g.fill(0, 0, w, h, Subtitles.alpha(0xF5ECFF, (1 - (t - FALL_HIT) / 10f) * comfort() * 0.8f));
            if (t >= WAVE_HIT && t < WAVE_HIT + 6) g.fill(0, 0, w, h, Subtitles.alpha(0xF5ECFF, (1 - (t - WAVE_HIT) / 6f) * comfort() * 0.8f));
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
            if (cityTitleAt >= 0) {
                float u = t - cityTitleAt, len = cityEndAt - cityTitleAt - 20;
                title(g, w, h, Mth.clamp(Math.min(u / 40f, (len - u) / 30f), 0, 1));
            }
            black = Math.max(Mth.clamp(1 - t / 20f, 0, 1), cityEndAt >= 0 ? Mth.clamp((t - cityEndAt + 14) / 14f, 0, 1) : 0);
        } else if (scene == Scene.BOSS) {
            float ba = bossAge(mc, pt);
            if (ba >= com.ohm.entity.Devorador.ROAR_AT && ba < 134) {
                // Só o nome, durante o rugido; some antes de ele avançar.
                float a = Mth.clamp(Math.min((ba - com.ohm.entity.Devorador.ROAR_AT) / 8f, (134 - ba) / 8f), 0, 1);
                Component n = Component.translatable("ohm.chefe.devorador");
                g.pose().pushPose();
                g.pose().translate(w / 2f, h * 0.68f, 0);
                g.pose().scale(2.2f, 2.2f, 1);
                g.drawString(mc.font, n, -mc.font.width(n) / 2, 0, Subtitles.alpha(0xD8C9F5, a), true);
                g.pose().popPose();
                g.fill(w / 2 - 70, (int) (h * 0.68f) + 20, w / 2 + 70, (int) (h * 0.68f) + 21, Subtitles.alpha(0xA58AF0, a * 0.8f));
            }
            black = Mth.clamp(1 - t / 12f, 0, 1);
        }
        if (black > 0) g.fill(0, 0, w, h, Subtitles.alpha(0x000000, black));
        // Dica de pular (abertura e viagem).
        if ((scene == Scene.OPENING || scene == Scene.CITY || scene == Scene.BOSS || (scene == Scene.RIDE && t > 30 && t < WAVE_HIT)) && black < 0.9f) {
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
