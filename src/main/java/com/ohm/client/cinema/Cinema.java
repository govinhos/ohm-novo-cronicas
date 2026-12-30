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
    public enum Scene { NONE, OPENING, CREATION, RIDE, BOSS, ARRIVAL, CITY, TALK, MORNING, STAGE }

    public static final int OPENING_LEN = 320, RIDE_LEN = 460, BOSS_LEN = 340, ARRIVAL_LEN = 300;
    /**
     * 0.7.2 (doc 017): uma linha do tempo só, contada da confirmação do personagem (EXT_START), sem nenhuma fala:
     * rodas na estrada → pássaros fogem → vista aérea → estrela → contato → silêncio → Agulha → onda → tombamento.
     * Câmera, som, chão, luz e onda leem estas constantes. O relógio nunca para com a estrela no ar.
     */
    private static final int EXT_START = 438;
    /** Os pássaros deixam a copa e a melodia some. */
    public static final int BIRDS = EXT_START + 50;
    /**
     * 0.8.0 (doc 018 §4): não há mais espera dentro da carroça. O jogador já viaja perto da clareira desde o editor
     * (o servidor muda o assento no fim da abertura, com a tela preta), então a mata em volta da Agulha chega e ganha
     * malha enquanto ele cria o personagem. Aqui começa só a conferência do quadro aéreo.
     */
    private static final int HOLD_AT = EXT_START + 66;
    /** Corte para a vista aérea (só com chão, floresta e clareira visíveis no cliente). */
    private static final int AERIAL = EXT_START + 78;
    /** 1,1 s de clareira vazia; descida de 1,8 s; meio segundo de silêncio (CONTACT); e a Agulha sobe. */
    public static final int FALL_START = AERIAL + 22, FALL_HIT = FALL_START + 46;
    /** A Agulha termina de subir; as inscrições acendem da base ao topo; o monumento inteiro fica ≥ 0,9 s no quadro. */
    private static final int RISE = 26, INSCRIBE_FROM = 12, INSCRIBE = 24;
    /** Volta para dentro da carroça: a onda corre pela mata até a estrada. */
    private static final int BACK_AT = FALL_HIT + 56;
    public static final int WAVE_HIT = BACK_AT + 26;
    /** Fronteira do interior da carroça: a cena só sai dele quando a última fala é confirmada (sem cronômetro). */
    public static final int INT_LEN = 100_000;
    /** Tick da abertura em que o risco frio passa entre as copas. */
    private static final int OPEN_HINT = 124; // 0.6.7: o risco cruza o céu dentro do plano geral lateral (4–8 s)
    private static final double WAGON_SPEED = 0.12;
    private static final ResourceLocation LOGO = OhmMod.id("textures/gui/logo_ohm.png");

    private static Scene scene = Scene.NONE;
    private static int ticks, prevTicks, step = 1;
    /** Relógio da cena em curso. */
    static int ticks() { return ticks; }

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

    // ---- 0.6.4 (doc 010 §3): a cabine é a carruagem real na estrada de Eldhollow
    private static double cabX = Layout.RIDE_START_X, cabXO = Layout.RIDE_START_X;

    /** Abertura (dentro da lona), editor e conversa: a câmera e os passageiros andam com a carruagem. */
    public static boolean inCabin() {
        return (scene == Scene.OPENING && openInside) || scene == Scene.CREATION || masked();
    }

    /** Posição da carruagem real durante a cabine (interpolada). */
    public static Vec3 cabin(float partial) {
        return Layout.road(Mth.lerp(partial, cabXO, cabX), Layout.GROUND);
    }

    /** Converte um ponto do modelo da carruagem (px; -z é a frente) para o mundo, com a mesma rotação de WorldFx. */
    public static Vec3 cabLocal(Vec3 w, double lx, double ly, double lz) {
        // 0.6.6 (doc 013 §3.3): os pontos são do desenho original (sem escala). Largura e comprimento crescem com a
        // carruagem; a altura sobe só o que o banco subiu, porque os olhos de quem senta não crescem.
        double S = com.ohm.client.render.art.CarriageModel.SCALE;
        lx *= S;
        lz *= S;
        ly += com.ohm.client.render.art.CarriageModel.BENCH_RISE;
        double th = Math.toRadians(180 - wagonYaw(w));
        double c = Math.cos(th), sn = Math.sin(th);
        return w.add((lx * c + lz * sn) / 16, ly / 16, (-lx * sn + lz * c) / 16);
    }

    /** Distância percorrida pelas rodas (px), para a animação das rodas e do balanço. */
    public static float travelPx(float partial) {
        if (scene == Scene.OPENING || scene == Scene.CREATION || scene == Scene.RIDE && rtick() < AERIAL) return (float) ((Mth.lerp(partial, cabXO, cabX) - Layout.RIDE_START_X) * 16) % 65536f;
        return time(partial) * 0.12f * 16;
    }

    private static void cabinTick() {
        cabXO = cabX;
        if (scene == Scene.OPENING) cabX = Layout.RIDE_START_X + WAGON_SPEED * ticks;
        else if (scene == Scene.CREATION) {
            // 0.8.0: a estrada do editor é o trecho antes da clareira; ao fim dele a carruagem recomeça o trecho
            // (de dentro, com a lona quase fechada, a mata continua passando sem parar).
            cabX += 0.03;
            if (cabX < Layout.stageX() || cabX > Layout.stageX() + 12) cabX = cabXO = Layout.stageX();
        } else if (scene == Scene.RIDE && rtick() < AERIAL) {
            if (cabX < Layout.stageX() - 1) cabX = cabXO = Layout.stageX();
            cabX += WAGON_SPEED;
        }
    }

    /** Tempo da abertura, ou -1 fora dela. */
    public static float openingTime(float partial) {
        return scene == Scene.OPENING ? ticks + partial : -1;
    }

    /** Onde fica a lente rente ao chão do primeiro plano da abertura. */
    public static Vec3 openingLens() {
        return Layout.road(Layout.RIDE_START_X + WAGON_SPEED * 72, Layout.GROUND).add(0.3, 0.3, 3.4);
    }

    /** Centro da onda do sinal: a base da Agulha, onde o núcleo toca o chão (doc 008 §2). */
    public static Vec3 waveCenter() {
        return needleBase();
    }

    /** Base da Agulha no chão (destino único de trajetória, cauda, clarão, som e onda). */
    public static Vec3 needleBase() {
        return new Vec3(Layout.NEEDLE.getX() + 0.5, Layout.GROUND + 0.6, Layout.NEEDLE.getZ() + 0.5);
    }

    /** O núcleo toca o chão alguns quadros antes do clarão (contato visível). */
    public static final int CONTACT = FALL_HIT - 10; // 0.7.0 (doc 015 §5): 0,5 s de contato no chão antes da ruptura

    /** Placas de pedra clara brotando da base depois do contato (0..1); só no traçado 7, antes de a Agulha existir. */
    public static float needleRise(float partial) {
        if (scene != Scene.RIDE || Layout.VERSION < 7) return -1;
        float t = rt(partial);
        if (t < FALL_HIT) return -1;
        return Mth.clamp((t - FALL_HIT) / RISE, 0, 1);
    }

    /** 0.8.0: altura (0..1) até onde as inscrições da Agulha já acenderam, da base ao topo; −1 antes disso. */
    public static float inscriptions(float partial) {
        if (scene != Scene.RIDE) return -1;
        float t = rt(partial) - FALL_HIT - INSCRIBE_FROM;
        return t < 0 ? -1 : Mth.clamp(t / INSCRIBE, 0, 1);
    }

    /** Linhas de luz abrindo no chão a partir da base (0..1), antes das placas. */
    public static float groundLines(float partial) {
        if (scene != Scene.RIDE) return 0;
        float t = rt(partial);
        if (t < CONTACT) return 0;
        return Mth.clamp((t - CONTACT - 3) / 12f, 0, 1) * Mth.clamp(1 - (t - FALL_HIT - 50) / 20f, 0, 1);
    }

    /** Brilho do risco na abertura: entra já em movimento atrás de um galho e cresce; nada pisca. */
    public static float hintGlow(float partial) {
        if (scene != Scene.OPENING) return 1;
        float u = ticks + partial;
        return Mth.clamp((u - (OPEN_HINT - 12)) / 18f, 0, 1) * Mth.clamp((OPEN_HINT + 34 - u) / 10f, 0, 1);
    }

    /** Planos em que o céu precisa de uma fresta limpa (o risco frio, a queda e a onda). */
    public static boolean clearSkyShot() {
        if (scene == Scene.OPENING) return ticks >= 70 && ticks <= 125;
        if (scene == Scene.RIDE) return ticks >= INT_LEN && rt(0) < WAVE_HIT + 42;
        return false;
    }

    /** Último traçado recebido do servidor; -1 = nenhum neste mundo. */
    private static int lastLayoutSync = -1;

    /** 0.6.5.1: ao sair do mundo, descarta o traçado recebido (o próximo mundo manda o seu). */
    public static void forgetLayout() {
        lastLayoutSync = -1;
        if (com.ohm.campaign.Layout.VERSION != com.ohm.campaign.Layout.LATEST) com.ohm.campaign.Layout.use(com.ohm.campaign.Layout.LATEST);
        com.ohm.client.render.WorldFx.layoutChanged();
    }

    public static Scene scene() {
        return scene;
    }

    public static float time(float partial) {
        return scene == Scene.RIDE ? rt(partial) : ticks + partial;
    }

    /** Relógio da viagem: o interior fica em 0..199 e o exterior segue a linha antiga (200..660). */
    private static float rt(float partial) {
        float raw = ticks + (held ? 0 : partial);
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
        // 0.6.5.1 (doc 012 P1): "layout:N" é sincronização do traçado, não cena. Aplica antes de qualquer
        // câmera ser calculada e nunca inicia cena. Só os traçados de 6 a Layout.LATEST existem; outro valor é recusado com aviso.
        if (name.startsWith("licao:")) { // 0.7.2: pausa de lição (azul/vermelho); não é cena
            Minecraft.getInstance().setScreen(new com.ohm.client.hud.LessonScreen(
                    com.ohm.combat.Lesson.Topic.valueOf(name.substring(6).toUpperCase(java.util.Locale.ROOT))));
            return;
        }
        if (BossStage.handles(name)) { // 0.10.31: o chefe como cena
            if ((scene == Scene.NONE || scene == Scene.STAGE) && mc.screen == null && BossStage.open(name)) start(Scene.STAGE);
            return;
        }
        if (name.startsWith("entra:")) { // 0.10.27: a resposta ao aparo cobre o recuo
            String[] p = name.split(":");
            com.ohm.client.render.Clashes.enter(Float.parseFloat(p[1]), Float.parseFloat(p[2]));
            return;
        }
        if (name.startsWith("espera:")) { // 0.8.0: tempo até a próxima estocada
            com.ohm.client.QuickSwap.waiting(Integer.parseInt(name.substring(7)));
            return;
        }
        if (name.startsWith("folego_nega:") || name.startsWith("folego_pula:")) { // 0.10.4: C recusado, ou a espera adiantada pela Mão firme
            com.ohm.client.QuickSwap.answered(name.startsWith("folego_nega:"), Integer.parseInt(name.substring(12)));
            return;
        }
        if (name.startsWith("rebite:")) {
            com.ohm.client.QuickSwap.riveted(Integer.parseInt(name.substring(7)));
            return;
        }
        if (name.startsWith("folego:")) { // 0.10.3: espera até a troca de arma encher o vigor de novo
            com.ohm.client.QuickSwap.renewing(Integer.parseInt(name.substring(7)));
            return;
        }
        if (name.startsWith("aparo:")) { // 0.10.41: a janela do próximo toque de guarda
            String[] p = name.split(":");
            com.ohm.client.ParryClient.told(Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]));
            return;
        }
        if (name.startsWith("apoio:")) { // 0.8.0: abertura do golpe de apoio (ticks), ou 0 quando já foi usada
            String[] p = name.split(":");
            com.ohm.client.QuickSwap.opening(Integer.parseInt(p[1]), p.length > 2 && p[2].equals("1") ? com.ohm.combat.Backup.Way.DODGE : com.ohm.combat.Backup.Way.PARRY);
            return;
        }
        if (name.startsWith("retoma:")) { // 0.10.51: a vida que ainda se retoma batendo, e há quantos ticks
            String[] p = name.split(":");
            com.ohm.client.hud.OhmHud.regain(Float.parseFloat(p[1]), Integer.parseInt(p[2]));
            return;
        }
        if (name.startsWith("replica:")) { // 0.9.0: o próximo corte sai mais barato (Réplica)
            if (mc.player != null) com.ohm.client.CombatIntent.replyUntil = mc.player.tickCount + Integer.parseInt(name.substring(8));
            return;
        }
        if (name.equals("frasco")) { // não é cena: a HUD chama atenção para o frasco uma vez
            com.ohm.client.hud.OhmHud.flaskAt = System.currentTimeMillis();
            return;
        }
        if (name.startsWith("layout:")) {
            int v;
            try {
                v = Integer.parseInt(name.substring(7).trim());
            } catch (NumberFormatException ex) {
                v = -1;
            }
            if (v >= 6 && v <= com.ohm.campaign.Layout.LATEST) {
                if (com.ohm.campaign.Layout.VERSION != v) {
                    com.ohm.campaign.Layout.use(v);
                    lastLayoutSync = v;
                    com.ohm.client.render.WorldFx.layoutChanged();
                }
                lastLayoutSync = v;
            } else {
                OhmMod.LOGGER.warn("[OHM] traçado inválido recebido: {}", name);
            }
            return;
        }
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
            case "manha" -> start(Scene.MORNING);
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
        }
        scene = s;
        ticks = s == Scene.RIDE ? INT_LEN : 0; // 0.7.2: a viagem não tem mais conversa; a confirmação é o instante zero
        age = 0;
        held = false;
        aerialV = 0;
        aerialOk = false;
        areaAsked = 0;
        holdTicks = 0;
        wheelCut = false;
        heldMove = 0;
        veilAt = veilOut = -1;
        regionSeen = false;
        if (s == Scene.CREATION) cabX = cabXO = Layout.stageX();
        if (s == Scene.RIDE && (cabX < Layout.stageX() - 1 || cabX > Layout.stageX() + 13)) cabX = cabXO = Layout.stageX();
        calmX = cabX;
        sentDone = false;
        skipHold = 0;
        shake = 0;
        fovKick = 0;
        crossAt = -1;
        openInside = false;
        ShotGuard.reset();
        cityTitleAt = -1;
        cityEndAt = -1;
        titlePending = false;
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

    /** 0.7.0: tick do jogador em que a tecla real de perspectiva foi apertada. */
    private static int perspectiveKeyAt = -100;

    @SubscribeEvent
    public static void perspectiveKey(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getAction() == org.lwjgl.glfw.GLFW.GLFW_PRESS && mc.player != null && mc.screen == null
                && mc.options.keyTogglePerspective.matches(event.getKey(), event.getScanCode())) perspectiveKeyAt = mc.player.tickCount;
    }

    /** 0.7.0: perspectiva escolhida pelo jogador por um comando do OHM (Trocar ombro volta para a traseira). */
    public static void userPerspective(CameraType t) {
        Minecraft mc = Minecraft.getInstance();
        chosenType = t;
        lastSeenType = t;
        if (scene == Scene.NONE) mc.options.setCameraType(t);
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
                // 0.7.0 (doc 015 §1): só a tecla real de perspectiva (F5 ou a remapeada) muda a preferência; troca
                // feita por outro mod (ou pelo Epic Fight) é desfeita.
                if (mc.player.tickCount - perspectiveKeyAt <= 3) chosenType = cur;
                else {
                    mc.options.setCameraType(chosenType);
                    cur = chosenType;
                }
            }
            lastSeenType = cur;
        }
    }

    public static void stop() {
        Minecraft mc = Minecraft.getInstance();
        com.ohm.client.fx.TrackedSound.stopAll(); // nenhum som contínuo sobra depois de pular/terminar
        if (scene != Scene.NONE) com.ohm.client.InputGate.sceneEnded();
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
        age++;
        // Havenfall: percurso comprimido (4x) e congelado durante a leitura; o céu e o título em ritmo normal.
        step = 1; // 0.6.2: a chegada tem relógio próprio de 14 s, sem falas que o congelem
        held = scene == Scene.RIDE && holding(mc);
        if (!held) ticks += step;
        shake *= 0.85f;
        fovKick *= 0.86f;
        cabinTick();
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
            case MORNING -> morningTick(mc);
            case STAGE -> stageTick(mc);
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

    /** O reflexo frio corre pela fivela de Tess quando a estrela aparece lá fora (0..1, ou -1). */
    public static float buckleGlint(float partial) {
        return coldLight(partial, 6);
    }

    /** O mesmo reflexo no rosto dela, um pouco antes. */
    public static float faceGlint(float partial) {
        return coldLight(partial, 0);
    }

    private static float coldLight(float partial, int late) {
        if (scene != Scene.RIDE) return -1;
        float u = (rt(partial) - HOLD_AT - 2 - late) / 14f;
        return u < 0 || u > 1 ? -1 : u;
    }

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
            // 0.6.6 (doc 013 §4): o fim leva o id da sessão; o servidor trata como o mesmo talk_end (um sinal só).
            PacketDistributor.sendToServer(new Payloads.Action("dialog_end", Subtitles.sessionId()));
            return;
        }
        if (m.equals("fivela") && mc.level != null && mc.player != null) {
            // Fivela de bronze na pedra: estalo metálico, seco e único.
            mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(), net.minecraft.sounds.SoundEvents.CHAIN_HIT,
                    net.minecraft.sounds.SoundSource.AMBIENT, 0.9f, 1.6f, false);
            return;
        }
        if (m.equals("batida_pes") && mc.level != null && mc.player != null) {
            // A resposta agora vem de baixo do viajante: mais grave, mais perto, a câmera sente.
            mc.level.playLocalSound(mc.player.getX(), mc.player.getY() - 0.5, mc.player.getZ(), OhmSounds.QUAKE.get(),
                    net.minecraft.sounds.SoundSource.AMBIENT, 0.9f, 0.4f, false);
            shake = Math.max(shake, 0.18f * comfort());
            return;
        }
        if ((m.equals("vidro") || m.equals("terceira")) && mc.level != null) {
            // Duas batidas no vidro da janela; a terceira vem de trás da parede do fundo.
            var h = com.ohm.campaign.City.hall();
            boolean wall = m.equals("terceira");
            mc.level.playLocalSound(h.cx() + (wall ? -2 : 5), h.base() + 2.5, wall ? h.z0() - 1.5 : h.z1(), wall ? net.minecraft.sounds.SoundEvents.WOOD_HIT : net.minecraft.sounds.SoundEvents.GLASS_HIT,
                    net.minecraft.sounds.SoundSource.AMBIENT, wall ? 1.6f : 1.2f, wall ? 0.55f : 0.9f, false);
            return;
        }
        if (m.equals("titulo")) {
            // 0.6.2: o título da cidade não depende mais da fila de falas (sai do relógio da câmera).
            return;
        }
        if ((m.equals("pedras") || m.equals("esforco")) && mc.level != null && mc.player != null) {
            // Pedras se mexem sob a estrada / o eixo range enquanto o viajante levanta.
            boolean lift = m.equals("esforco");
            mc.level.playLocalSound(mc.player.getX(), mc.player.getY() - (lift ? 0 : 1), mc.player.getZ(),
                    lift ? OhmSounds.AXLE_CREAK.get() : OhmSounds.GRAVEL_BURST.get(), net.minecraft.sounds.SoundSource.AMBIENT,
                    lift ? 0.9f : 0.45f, lift ? 0.8f : 1.2f, false);
            if (lift) mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(), OhmSounds.WOOD_IMPACT.get(),
                    net.minecraft.sounds.SoundSource.AMBIENT, 0.6f, 1.1f, false);
            return;
        }
    }

    /** Cascos alternados (esquerdo/direito, quatro tempos), rangido do eixo e lona de vez em quando. */
    private static void wagonBeat(Minecraft mc, int t, float vol) {
        if (mc.level == null) return;
        float j = mc.level.random.nextFloat() * 0.08f;
        switch (t % 28) {
            case 0, 14 -> ui(OhmSounds.HOOF_L.get(), 0.96f + j, vol);
            case 7, 21 -> ui(OhmSounds.HOOF_R.get(), 0.96f + j, vol * 0.9f);
            default -> { }
        }
        if (t % 97 == 40) ui(OhmSounds.AXLE_CREAK.get(), 0.9f + j * 2, vol * 0.7f);
        if (t % 151 == 77) ui(OhmSounds.CANVAS_FLAP.get(), 1f + j, vol * 0.5f);
    }

    /** Frente da onda do sinal, da Agulha até a carruagem, nos 3 s antes do contato. */
    private static Vec3 waveFront() {
        if (scene != Scene.RIDE) return null;
        float k = Mth.clamp((rt(0) - (WAVE_HIT - 60)) / 60f, 0, 1);
        return needleBase().lerp(extWagon(rt(0)), k);
    }

    /** A lente é o ouvido: música e vento tocam no lugar dela. */
    private static Vec3 ear() {
        return cam == null ? null : cam.position();
    }

    private static void rideTick(Minecraft mc) {
        int rt = rtick();
        boolean road = rt < AERIAL || rt >= BACK_AT;               // a carroça está em cena
        boolean hush = rt >= CONTACT && rt < FALL_HIT + 6;          // o mundo prende a respiração no contato
        if (road && rt < WAVE_HIT && age % 34 == 1) ui(OhmSounds.WAGON_WHEELS.get(), 1f, 0.4f);
        if (road && rt < WAVE_HIT) wagonBeat(mc, age, masked() ? 0.24f : 0.36f);
        if (held) {
            // Dentro da carroça, à espera do terreno: as cordas tensas continuam; nada da estrela começa.
            if (rt < AERIAL && age % 40 == 0) ui(OhmSounds.AXLE_CREAK.get(), 0.8f, 0.3f);
            if (rt > BACK_AT) shake = Math.max(shake, 0.3f * comfort());
        } else switch (rt) {
            case EXT_START + 1 -> {
                com.ohm.client.fx.TrackedSound.play(OhmSounds.ROAD_STRINGS.get(), Cinema::ear,
                        () -> scene == Scene.RIDE && rtick() < BIRDS, 2.0, () -> 0.8f, 1f);
                ui(OhmSounds.FOREST_NIGHT.get(), 1.1f, 0.35f);
            }
            case EXT_START + 12, EXT_START + 40 -> ui(OhmSounds.BIRD_CALL.get(), rt < EXT_START + 20 ? 1f : 1.15f, 0.5f);
            case BIRDS -> {
                ui(OhmSounds.BIRDS_FLEE.get(), 1f, 0.9f);
                mc.getSoundManager().stop(OhmSounds.FOREST_NIGHT.get().getLocation(), null);
            }
            case BIRDS + 8 -> com.ohm.client.fx.TrackedSound.play(OhmSounds.TENSE_STRINGS.get(), Cinema::ear,
                    () -> scene == Scene.RIDE && rtick() < CONTACT, 2.0, () -> Mth.clamp(0.45f + (rt(0) - BIRDS) / 120f, 0.45f, 1f), 1f);
            case HOLD_AT -> {
                ui(OhmSounds.CANVAS_FLAP.get(), 1.1f, 0.5f);
                ui(OhmSounds.STARS_FADE.get(), 1f, 0.6f);
            }
            case AERIAL -> ui(OhmSounds.HIGH_WIND.get(), 1f, 0.8f);
            case FALL_START -> // o assobio nasce com a estrela no quadro
                com.ohm.client.fx.TrackedSound.play(OhmSounds.STAR_WHISTLE.get(), () -> fallPos(0),
                    () -> scene == Scene.RIDE && rtick() < CONTACT, 9.0, () -> 0.35f + 0.65f * fallFray(0), 1.15f);
            case CONTACT -> {
                // 0.8.0: meio segundo sem som nenhum. Só a luz toca o chão e as fissuras começam a abrir.
                com.ohm.client.fx.TrackedSound.stopAll();
                mc.getSoundManager().stop(OhmSounds.HIGH_WIND.get().getLocation(), null);
                mc.getSoundManager().stop(OhmSounds.FOREST_NIGHT.get().getLocation(), null);
            }
            case FALL_HIT -> {
                // O chão responde: a construção Aethari acorda e começa a subir.
                ui(OhmSounds.QUAKE.get(), 0.5f, 1f);
                ui(OhmSounds.SIGNAL.get(), 1f, 0.5f);
                shake = 0.8f * comfort();
                fovKick = 0.4f * comfort();
                impactDust(mc);
            }
            case FALL_HIT + 4, FALL_HIT + 11, FALL_HIT + 18 -> // placas travando, cada vez mais alto
                ui(net.minecraft.sounds.SoundEvents.GRINDSTONE_USE, 0.5f + (rt - FALL_HIT) * 0.012f, 0.7f);
            case FALL_HIT + RISE -> { // trava no lugar
                ui(OhmSounds.WOOD_IMPACT.get(), 0.5f, 0.6f);
                ui(net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_RESONATE, 0.6f, 1f);
                shake = Math.max(shake, 0.35f * comfort());
            }
            case FALL_HIT + 8 -> ui(OhmSounds.THUNDER_FAR.get(), 1f, 1f);
            case BACK_AT -> com.ohm.client.fx.TrackedSound.play(OhmSounds.WAVE_RUMBLE.get(), Cinema::waveFront,
                    () -> scene == Scene.RIDE && rtick() < WAVE_HIT + 4, 10.0, () -> 1f, 1f);
            case WAVE_HIT -> {
                ui(OhmSounds.AXLE_SNAP.get(), 1f, 1f);
                ui(OhmSounds.WOOD_IMPACT.get(), 1f, 1f);
                ui(OhmSounds.CANVAS_FLAP.get(), 0.8f, 1f);
                ui(OhmSounds.QUAKE.get(), 0.6f, 0.8f);
                shake = 0.9f * comfort();
                fovKick = 0.8f * comfort();
            }
            case WAVE_HIT + 6 -> ui(OhmSounds.WOOD_IMPACT.get(), 0.8f, 0.7f);
            case WAVE_HIT + 32 -> ui(OhmSounds.TINNITUS.get(), 1f, 0.7f);
            default -> { }
        }
        // Inscrições: uma nota por andar aceso, subindo.
        if (!held && rt >= FALL_HIT + INSCRIBE_FROM && rt < FALL_HIT + INSCRIBE_FROM + INSCRIBE && (rt - FALL_HIT - INSCRIBE_FROM) % 5 == 0)
            ui(net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, 0.7f + (rt - FALL_HIT - INSCRIBE_FROM) * 0.03f, 0.8f);
        if (!held && rt > WAVE_HIT - 10 && rt < WAVE_HIT) shake = Math.max(shake, 0.35f * comfort());
        boolean skip = skipCheck(mc);
        if (skip) com.ohm.client.fx.TrackedSound.stopAll();
        if (!sentDone && (skip || rt >= WAVE_HIT + 62)) {
            sentDone = true;
            Subtitles.clear();
            PacketDistributor.sendToServer(new Payloads.Action(skip ? "skip" : "ride_done", 0));
        }
        if (rt > WAVE_HIT + 160) stop(); // segurança: nunca prender a câmera
    }

    /** Poeira e fumaça no ponto de contato, visíveis de longe (partículas forçadas, uma rajada só). */
    private static void impactDust(Minecraft mc) {
        if (mc.level == null) return;
        Vec3 n = needleBase();
        var r = mc.level.random;
        for (int i = 0; i < 48; i++) {
            double a = i * Mth.TWO_PI / 48, v = 0.10 + r.nextDouble() * 0.16;
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.CAMPFIRE_COSY_SMOKE, true,
                    n.x + Math.cos(a) * 2, n.y + 0.2, n.z + Math.sin(a) * 2, Math.cos(a) * v, 0.02 + r.nextDouble() * 0.05, Math.sin(a) * v);
        }
        for (int i = 0; i < 14; i++) {
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.EXPLOSION, true,
                    n.x + r.nextGaussian() * 3, n.y + 0.5, n.z + r.nextGaussian() * 3, 0, 0, 0);
        }
    }

    // ------------------------------------------------------------------ terreno garantido (0.7.2)
    /** Ticks de tela da cena, contados mesmo com o relógio da queda parado (balanço, cascos, animais). */
    private static int age, holdTicks, aerialV, areaAsked;
    private static boolean held, aerialOk, wheelCut;
    private static double calmX, heldMove;
    /** 0.8.0: véu curto de transição (idade da cena em que começou a fechar / a abrir), quando a malha se atrasa. */
    private static int veilAt = -1, veilOut = -1;
    private static boolean regionSeen;
    private static final int VEIL = 8;

    /** Opacidade do véu (0..1). */
    private static float veil(float partial) {
        if (scene != Scene.RIDE || veilAt < 0) return 0;
        float in = Mth.clamp((age + partial - veilAt) / VEIL, 0, 1);
        return veilOut < 0 ? in : in * Mth.clamp(1 - (age + partial - veilOut) / VEIL, 0, 1);
    }

    public static float idle(float partial) {
        return age + partial;
    }

    /**
     * 0.8.0: só na volta para a estrada (a ida não precisa mais disto). A lente verdadeira já está sobre o acidente,
     * para o jogo montar a malha daquele trecho, e a cabine é desenhada colada a
     * ela, fechada, no enquadramento de {@link #maskPose}. Quem assiste só vê o interior.
     */
    public static boolean masked() {
        if (scene != Scene.RIDE) return false;
        int t = rtick();
        return t >= BACK_AT && !wheelCut;
    }

    /** Lente e olhar do interior (no mundo da carroça) enquanto {@link #masked()}. */
    public static Vec3[] maskPose(float partial) {
        Vec3 w = wagonPos(partial);
        ShotGuard.Pose p = talkPose(w, true, 0);
        float bob = Mth.sin(idle(partial) * 0.35f) * 0.03f;
        double jolt = shake * 0.12, a = idle(partial);
        return new Vec3[] {p.cam().add(Mth.sin((float) a * 2.7f) * jolt, bob + Mth.sin((float) a * 3.9f) * jolt, 0),
                p.look()};
    }

    /**
     * O relógio espera? Antes da vista aérea, só se o quadro dela ainda não tem chão com malha: a viagem do lado de
     * fora continua andando; se a demora passar de um segundo, um véu curto fecha (com indicação e opção de pular), a
     * lente já vai para a clareira e a malha se completa atrás dele. Depois de 3 s de véu, serve também a lente baixa.
     * Antes do tombamento, até o trecho do acidente voltar (no máximo 3 s; sem ele, o tombamento é visto de dentro).
     */
    private static boolean holding(Minecraft mc) {
        int t = rtick();
        if (t >= EXT_START && areaAsked == 0) {
            areaAsked = 1;
            // Normalmente o jogador já está lá desde o editor; o pedido cobre quem confirmou antes de o assento mudar.
            if (mc.player.position().multiply(1, 0, 1).distanceTo(needleBase().multiply(1, 0, 1)) > 70)
                PacketDistributor.sendToServer(new Payloads.Action("ride_area", 1));
        }
        if (t >= BACK_AT && areaAsked == 1) {
            areaAsked = 2;
            holdTicks = 0;
            PacketDistributor.sendToServer(new Payloads.Action("ride_area", 2));
        }
        if (t >= HOLD_AT && t < AERIAL) {
            holdTicks++;
            boolean ready = aerialReady(mc);
            if (t < AERIAL - 1) return false;
            int late = holdTicks - (AERIAL - HOLD_AT);
            if (!ready && veilAt >= 0 && age - veilAt > 60 && aerialOk && aerialV < 8) {
                aerialV = 8; // lente baixa da mesma clareira: menos terreno no quadro
                ready = aerialReady(mc);
            }
            if (ready || late > 260) {
                shotLog(mc, "aerea", aerialPose(FALL_START, aerialV), ready ? "enquadrada, malha pronta" : "tempo esgotado sem malha completa", Math.max(0, late));
                if (veilAt >= 0) veilOut = age;
                return false;
            }
            if (veilAt < 0 && late > 20) {
                veilAt = age;
                OhmMod.LOGGER.info("[OHM] clareira atrasada: véu de transição (região {})", regionSeen ? "recebida, malha em montagem" : "ainda não recebida");
            }
            heldMove += WAGON_SPEED;
            return true;
        }
        if (t >= BACK_AT && !wheelCut) {
            holdTicks++;
            if (t < WAVE_HIT - 6) return false;
            if (t >= WAVE_HIT + 4) return false; // o tombamento já está sendo visto de dentro
            Vec3 w = extWagon(t);
            boolean near = mc.player.position().distanceTo(w) < 130 && mc.level.hasChunk(Mth.floor(w.x) >> 4, Mth.floor(w.z) >> 4);
            ShotGuard.Pose p = near ? tipPose(w, ShotGuard.variant(tipChoice(mc, w))) : null; // lado escolhido com o terreno real
            if (p != null && terrainReady(mc, p.cam(), p.look(), 40, true)) {
                wheelCut = true;
                shotLog(mc, "tombamento", p, "malha pronta", holdTicks);
                return false;
            }
            return t < WAVE_HIT - 4 && holdTicks < 84;
        }
        return false;
    }

    /** Registro por plano: motivo, altura sobre o chão, inclinação e estado da malha (doc 017). */
    private static void shotLog(Minecraft mc, String id, ShotGuard.Pose p, String why, int waited) {
        Vec3 d = p.look().subtract(p.cam());
        OhmMod.LOGGER.info("[OHM] plano {}: {} · lente {} · {} blocos acima do chão · inclinação {}° · espera {} ticks · alcance {} chunks", id, why,
                String.format("%.0f,%.0f,%.0f", p.cam().x, p.cam().y, p.cam().z), Math.round(p.cam().y - Layout.GROUND),
                Math.round(Math.toDegrees(Math.atan2(-d.y, d.horizontalDistance()))), waited, mc.options.getEffectiveRenderDistance());
    }

    /**
     * O chão que aparece no quadro já existe no cliente? Doze pontos do quadro são projetados no terreno; cada um
     * precisa do chunk recebido e, com {@code mesh}, da seção com malha pronta. Pontos fora do cenário ou além do
     * alcance não contam.
     */
    private static boolean terrainReady(Minecraft mc, Vec3 c, Vec3 look, double far, boolean mesh) {
        if (mc.level == null) return false;
        Vec3 f = look.subtract(c).normalize(), r = f.cross(new Vec3(0, 1, 0)).normalize(), u = r.cross(f);
        var win = mc.getWindow();
        double tan = Math.tan(Math.toRadians(EXT_FOV) / 2), asp = win.getHeight() == 0 ? 16 / 9.0 : win.getWidth() / (double) win.getHeight();
        far = Math.min(far, mc.options.getEffectiveRenderDistance() * 16 - 24);
        int seen = 0;
        for (double nx : new double[] {-0.8, -0.3, 0.3, 0.8}) {
            for (double ny : new double[] {-0.8, -0.25, 0.3}) {
                Vec3 d = f.add(r.scale(nx * tan * asp)).add(u.scale(ny * tan)).normalize();
                if (d.y > -0.05) continue;
                Vec3 g = c.add(d.scale((Layout.GROUND - c.y) / d.y));
                int x = Mth.floor(g.x), z = Mth.floor(g.z);
                if (x < Layout.MIN_X || x > Layout.MAX_X || z < Layout.MIN_Z || z > Layout.MAX_Z || g.distanceTo(c) > far) continue;
                if (!mc.level.hasChunk(x >> 4, z >> 4)) return false;
                if (mesh && !mc.levelRenderer.isSectionCompiled(new net.minecraft.core.BlockPos(x, Layout.terrain(x, z), z))) return false;
                seen++;
            }
        }
        return seen >= 3;
    }

    /** Escolhe a vista aérea com o terreno real já recebido (contato e estrela desobstruídos) e espera a malha dela. */
    private static boolean aerialReady(Minecraft mc) {
        if (mc.player.position().multiply(1, 0, 1).distanceTo(needleBase().multiply(1, 0, 1)) > 110) return false; // ainda longe da clareira
        ShotGuard.Pose p = aerialPose(FALL_START, aerialV);
        if (!terrainReady(mc, p.cam(), p.look(), 130, false)) return false;
        if (!regionSeen) {
            regionSeen = true;
            OhmMod.LOGGER.info("[OHM] clareira: região recebida no tick {} da viagem", rtick() - EXT_START);
        }
        if (!aerialOk) {
            for (int n = 0; n < AERIAL_VARIANTS && !aerialOk; n++) {
                String why = null;
                for (float q : new float[] {FALL_START, CONTACT - 10, CONTACT - 5, CONTACT}) {
                    why = ShotGuard.diagnose(mc, aerialPose(q, n), EXT_FOV);
                    if (why != null) break;
                }
                if (why == null) { aerialV = n; aerialOk = true; }
                else ShotGuard.logOnce("aerea v" + n, why);
            }
            if (!aerialOk) { // nenhuma sem obstáculo: a primeira ainda olha o chão da clareira de cima
                aerialV = 0;
                aerialOk = true;
            }
            p = aerialPose(FALL_START, aerialV);
        }
        return terrainReady(mc, p.cam(), p.look(), 130, true);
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

    /**
     * Chegada a Havenfall em 14 s (doc 008 §5), sem falas agendadas: campos e perímetro aceso (0–3 s),
     * sob a torre do portão com a patrulha (3–6 s), mercado, martelo da forja e estandarte da Guilda (6–10 s),
     * subida sobre os telhados, um grilo, depois o coro, céu e título (10–14 s). O título sai uma vez, do relógio.
     */
    public static final int CITY_LEN = 280, CITY_TITLE = 214;

    private static void cityTick(Minecraft mc) {
        if (cross(1)) ui(OhmSounds.MOTIF_WAGON.get(), 0.9f, 0.8f);
        if (cross(44)) {
            PacketDistributor.sendToServer(new Payloads.Action("city_gate", 0));
            ui(net.minecraft.sounds.SoundEvents.WOODEN_DOOR_OPEN, 0.5f, 1f);
            ui(net.minecraft.sounds.SoundEvents.CHAIN_PLACE, 0.6f, 0.8f);
            shake = 0.2f * comfort();
        }
        if (cross(78)) ui(net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.9f, 0.5f); // a patrulha se vira para a carroça
        if (cross(132) || cross(146) || cross(160)) ui(net.minecraft.sounds.SoundEvents.ANVIL_USE, 1.25f, 0.45f); // martelo da forja
        if (cross(176)) ui(net.minecraft.sounds.SoundEvents.WOOL_PLACE, 0.7f, 0.5f); // o estandarte bate no vento
        if (cross(200)) ui(OhmSounds.CRICKET.get(), 1.0f, 0.45f);  // um grilo volta primeiro...
        if (cross(214)) ui(OhmSounds.CRICKET.get(), 1.08f, 0.35f);
        if (cross(226)) ui(OhmSounds.FOREST_NIGHT.get(), 1.2f, 0.55f); // ...depois o coro
        if (cross(204)) ui(OhmSounds.STARS_FADE.get(), 0.7f, 0.9f);
        if (cross(CITY_TITLE)) { cityTitleAt = CITY_TITLE; cityEndAt = CITY_LEN; }
        boolean skip = ticks > 20 && skipCheck(mc);
        if (skip || ticks >= CITY_LEN) {
            if (ticks < 44) PacketDistributor.sendToServer(new Payloads.Action("city_gate", 0));
            PacketDistributor.sendToServer(new Payloads.Action("city_done", 0));
            Subtitles.clear();
            stop();
        }
    }

    /**
     * Manhã da Q01 (0.9.0, doc 019): quatro planos de gente começando o dia. O menino descalço (0–3,5 s), Tessa com a
     * palha (3,5–7 s), a égua que responde ao assobio (7–11 s) e a voz de Serah na porta azul (11–15 s).
     */
    public static final int MORNING_LEN = 300;

    private static void morningTick(Minecraft mc) {
        Vec3 stable = com.ohm.campaign.City.stable();
        if (cross(1)) ui(OhmSounds.MOTIF_WAGON.get(), 1.05f, 0.45f);
        if (cross(10) || cross(16) || cross(22) || cross(28)) ui(net.minecraft.sounds.SoundEvents.STONE_STEP, 1.4f, 0.5f); // meias na pedra
        if (cross(18)) Subtitles.say(3, "ohm.npc.velha", "ohm.fala.manha.velha");
        if (cross(46)) Subtitles.say(3, "ohm.npc.menino", "ohm.fala.manha.menino");
        if (cross(78)) ui(net.minecraft.sounds.SoundEvents.GRASS_BREAK, 1.2f, 0.5f);
        if (cross(92)) Subtitles.say(3, "ohm.npc.tessa", "ohm.fala.manha.tessa");
        if (cross(146)) ui(net.minecraft.sounds.SoundEvents.NOTE_BLOCK_FLUTE.value(), 1.6f, 0.6f);
        if (cross(156)) ui(net.minecraft.sounds.SoundEvents.NOTE_BLOCK_FLUTE.value(), 1.9f, 0.6f);
        if (cross(168)) mc.level.playLocalSound(stable.x, stable.y + 1, stable.z + 3, net.minecraft.sounds.SoundEvents.HORSE_AMBIENT, net.minecraft.sounds.SoundSource.NEUTRAL, 1f, 0.95f, false);
        if (cross(178)) Subtitles.say(3, "ohm.npc.hale", "ohm.fala.manha.hale");
        if (cross(236)) Subtitles.say(3, "ohm.npc.serah", "ohm.fala.manha.serah");
        if (ticks > 20 && skipCheck(mc) || ticks >= MORNING_LEN) {
            PacketDistributor.sendToServer(new Payloads.Action("manha_fim", 0));
            Subtitles.clear();
            stop();
        }
    }

    private static Vec3[] morning(Minecraft mc, float t) {
        Vec3 plaza = com.ohm.campaign.Havenfall.plaza();
        double g = Layout.GROUND;
        if (t < 70) { // rua principal, na altura do menino
            double k = ease(t / 70.0);
            Vec3 look = new Vec3(plaza.x - 20 + 18 * k, g + 0.9, com.ohm.campaign.Havenfall.cz() + 1 + (plaza.z - com.ohm.campaign.Havenfall.cz() - 4) * k);
            return new Vec3[] {unblocked(mc, look, new Vec3(plaza.x + 1, g + 1.5, plaza.z - 8), new Vec3(plaza.x - 4, g + 2.6, plaza.z - 2), new Vec3(plaza.x, g + 6, plaza.z)), look};
        }
        if (t < 140) { // Tessa, à luz da padaria
            Vec3 at = plaza.add(4, 0, -6);
            double k = (t - 70) / 70.0;
            Vec3 look = new Vec3(at.x, g + 1.45, at.z);
            return new Vec3[] {unblocked(mc, look, look.add(-3.0 + 0.5 * k, 0.2, 2.4), look.add(-3, 0.4, -2.4), look.add(-2, 2, 2)), look};
        }
        if (t < 220) { // estábulo: do Hale para a égua
            Vec3 s = com.ohm.campaign.City.stable();
            double k = ease((t - 140) / 60.0);
            Vec3 look = lerp(s.add(-2, 1.5, 0), com.ohm.campaign.City.stall().add(0, 1.5, 0), k);
            return new Vec3[] {unblocked(mc, look, s.add(2.4 - 0.8 * k, 1.7, -4.2), s.add(0, 2.4, -5), s.add(0, 4, -4)), look};
        }
        Vec3 d = com.ohm.campaign.City.door();
        double k = ease((t - 220) / 80.0);
        return new Vec3[] {new Vec3(d.x + 1.5 * (1 - k), d.y + 3.2 - 1.4 * k, d.z + 7 - 6 * k), new Vec3(d.x, d.y + 3.4 - 1.8 * k, d.z - 4)};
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
        if (ticks == 1) { bossSkipSent = false; bossLast = null; bossSlideFrom = null; }
        if (!bossSkipSent && ticks > 10 && skipCheck(mc)) {
            bossSkipSent = true;
            PacketDistributor.sendToServer(new Payloads.Action("boss_skip", 0));
        }
        float a = bossAge(mc, 0);
        // Controle devolvido antes de ele armar o golpe; segurança de 15 s se a entidade sumir.
        // 0.6.2: o controle só volta depois do deslize até o ombro (antes parava em 150, no meio do recuo).
        if (a >= com.ohm.entity.Devorador.INTRO_END || ticks >= 300) stop();
    }

    /** 0.10.31: entrada ou virada de um chefe. Na entrada o salto é pedido ao servidor, que leva o corpo ao chão; na virada só a câmera volta. */
    private static void stageTick(Minecraft mc) {
        shake = Math.max(shake, BossStage.jolt(mc, ticks) * comfort());
        boolean skip = skipCheck(mc);
        if (BossStage.entering()) {
            if (skip && !sentDone) { sentDone = true; PacketDistributor.sendToServer(new Payloads.Action("badalo_pula", 0)); }
        } else if (skipHold >= 8) { stop(); return; }
        if (BossStage.done(mc, ticks)) stop();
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
            case MORNING -> morning(mc, t);
            case TALK -> talkShot(mc, t);
            case STAGE -> BossStage.shot(mc, t, pt);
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
        shotFor = null;
        shotWant = null;
        hideSelf = false;
        if (scene == Scene.TALK) stop();
    }

    /**
     * Enquadramento por fala: ombro do viajante olhando o rosto de quem fala, três quartos do NPC, ou
     * contraplano quando o viajante fala. A câmera desliza até o ponto e fica parada durante a leitura;
     * nunca atravessa parede (recua até o primeiro bloco no caminho).
     */
    private static String shotFor;
    private static Vec3 shotWant, shotLook;
    /** Último recurso do enquadramento: esconde localmente o corpo do viajante que tapa o rosto do NPC. */
    private static boolean hideSelf;

    public static boolean hideSelfInTalk() {
        return scene == Scene.TALK && hideSelf;
    }

    /**
     * Câmera por falante (0.6.1, documento 006): três quartos à altura dos olhos de quem tem a palavra;
     * na fala do viajante, o contraplano. O plano só muda quando muda o falante. Se o corpo do jogador
     * tapar o rosto do NPC, troca de ombro, depois aproxima a lente e, por fim, esconde o corpo localmente.
     */
    private static Vec3[] talkShot(Minecraft mc, float t) {
        net.minecraft.world.entity.Entity npc = mc.level.getEntity(talkTarget);
        Vec3 me = mc.player.getEyePosition();
        if (npc == null) return new Vec3[] {talkCam == null ? me : talkCam, me.add(mc.player.getLookAngle())};
        Vec3 face = npc.getEyePosition();
        String sp = Subtitles.currentSpeaker();
        if (!sp.isEmpty()) talkSpeaker = sp;
        String line = Subtitles.currentLineKey();
        if (line.equals("ohm.fala.reenc2.4") || line.equals("ohm.fala.reenc2.5")) {
            // 0.7.2 (doc 017): a terra respondeu; a lente desce e mostra as botas dele, imóveis.
            Vec3 feet = npc.position().add(0, 0.12, 0), dir = me.subtract(face).multiply(1, 0, 1);
            dir = dir.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : dir.normalize();
            Vec3 want = feet.add(dir.scale(1.7)).add(-dir.z * 0.5, 0.42, dir.x * 0.5);
            if (ShotGuard.lineClear(mc, want, feet.add(0, 0.2, 0), null)) {
                shotFor = "botas";
                shotWant = want;
                shotLook = feet.add(0, 0.12, 0);
                hideSelf = true;
            }
        } else if (!talkSpeaker.equals(shotFor) || shotWant == null) {
            shotFor = talkSpeaker;
            Vec3 dir = new Vec3(face.x - me.x, 0, face.z - me.z);
            if (dir.lengthSqr() < 1e-4) dir = new Vec3(0, 0, 1);
            dir = dir.normalize();
            Vec3 right = new Vec3(-dir.z, 0, dir.x);
            hideSelf = false;
            if (talkSpeaker.equals("%jogador")) {
                // Contraplano: do lado do NPC, três quartos do rosto do viajante.
                shotLook = me.add(0, -0.04, 0);
                shotWant = pickClear(mc, shotLook, new Vec3[] {
                        me.add(dir.scale(1.7)).add(right.scale(-0.95)), me.add(dir.scale(1.7)).add(right.scale(0.95)),
                        me.add(dir.scale(1.1)).add(right.scale(-0.6))}, npc);
            } else {
                // Quem fala é o NPC: três quartos do rosto, entre os dois, pelo ombro que não tapa.
                shotLook = face.add(0, -0.06, 0);
                Vec3[] tries = {face.subtract(dir.scale(1.75)).add(right.scale(0.95)), face.subtract(dir.scale(1.75)).add(right.scale(-0.95)),
                        face.subtract(dir.scale(1.05)).add(right.scale(0.55))};
                shotWant = pickClear(mc, shotLook, tries, mc.player);
                if (blocked(mc.player, shotWant, shotLook)) hideSelf = true;
            }
            // Ferido no chão ou sentado: a câmera desce até a altura do rosto.
            if (face.y < me.y - 0.6 && !talkSpeaker.equals("%jogador")) shotWant = new Vec3(shotWant.x, face.y + 0.05, shotWant.z);
            net.minecraft.world.phys.BlockHitResult hit = mc.level.clip(new net.minecraft.world.level.ClipContext(shotLook, shotWant,
                    net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player));
            if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
                shotWant = hit.getLocation().add(shotLook.subtract(shotWant).normalize().scale(0.25));
            }
        }
        if (talkCam == null) talkCam = shotWant;
        if (talkLook == null) talkLook = shotLook;
        float k = t < 12 ? 0.12f : 0.2f;
        talkCam = talkCam.lerp(shotWant, k);
        talkLook = talkLook.lerp(shotLook, k);
        return new Vec3[] {talkCam, talkLook};
    }

    /** Primeira posição cuja linha até o alvo não atravessa o corpo de quem não fala. */
    private static Vec3 pickClear(Minecraft mc, Vec3 look, Vec3[] tries, net.minecraft.world.entity.Entity other) {
        for (Vec3 v : tries) if (!blocked(other, v, look)) return v;
        return tries[tries.length - 1];
    }

    private static boolean blocked(net.minecraft.world.entity.Entity e, Vec3 from, Vec3 to) {
        return e != null && e.getBoundingBox().inflate(0.05).clip(from, to).isPresent();
    }

    // ------------------------------------------------------------------ carroça exterior
    /** Posição da carroça desenhada no exterior (ou null quando não está em cena). */
    public static Vec3 wagonPos(float partial) {
        float t = scene == Scene.RIDE ? rt(partial) : ticks + partial;
        if (scene == Scene.OPENING || scene == Scene.CREATION) return cabin(partial);
        if (scene != Scene.RIDE) return null;
        if (t < AERIAL) return cabin(partial);
        // Na vista aérea a carroça está a mais de 200 blocos (o destroço fica em CRASH_X): não é desenhada ali.
        return t >= BACK_AT && t < WAVE_HIT + 22 ? extWagon(t) : null;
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
        return Mth.clamp((rt(partial) - BIRDS) / 10f, 0, 1); // orelhas e cabeças junto com os pássaros
    }

    /** Animais e rodas em movimento? */
    public static boolean wagonMoving(float partial) {
        return scene == Scene.OPENING || scene == Scene.CREATION || (scene == Scene.RIDE && rt(partial) < WAVE_HIT + 4);
    }

    // ------------------------------------------------------------------ eventos celestes
    /** Brilho das estrelas: 1 até a Noite sem Estrelas, 0 depois dela (nesta noite). */
    public static float starLevel(float partial) {
        if (scene == Scene.RIDE) return 1 - Mth.clamp((rt(partial) - BIRDS) / 34f, 0, 1); // apagam em grupos quando os pássaros fogem
        if (scene == Scene.OPENING || scene == Scene.CREATION) return 1;
        if (scene == Scene.CITY) return Mth.clamp((ticks + partial - 196) / 50f, 0, 1);
        if (starsBack()) return 1;
        return ClientState.journey().stage() >= JourneyData.FREE ? 0 : 1;
    }

    /** Intensidade do sinal na Agulha Aethari (feixe e anel). */
    public static float signal(float partial) {
        float t = scene == Scene.RIDE ? rt(partial) : ticks + partial;
        if (scene == Scene.RIDE) {
            if (t < FALL_HIT) return 0;
            return Mth.clamp((t - FALL_HIT) / 4f, 0, 1) * (t > WAVE_HIT + 22 ? Mth.clamp(1 - (t - WAVE_HIT - 22) / 60f, 0.25f, 1) : 1);
        }
        return ClientState.journey().stage() >= JourneyData.FREE ? 0.25f : 0;
    }

    /** Raio da onda do sinal (blocos a partir da Agulha) — o "ataque" que alcança a carroça. */
    public static float waveRadius(float partial) {
        float t = scene == Scene.RIDE ? rt(partial) : ticks + partial;
        if (scene != Scene.RIDE || t < FALL_HIT + 2 || t > WAVE_HIT + 22) return -1;
        Vec3 n = needleBase(), c = Layout.road(Layout.CRASH_X, n.y);
        double dist = Math.hypot(n.x - c.x, n.z - c.z);
        return (float) ((t - FALL_HIT - 2) * dist / (WAVE_HIT - FALL_HIT - 2));
    }

    /** Onde está o que cai do céu (ou null). Vem do alto, do lugar onde as estrelas sumiram, e acelera. */
    public static Vec3 fallPos(float partial) {
        if (scene == Scene.OPENING) {
            // A pista: um risco fino e incompleto entre as copas, por menos de um segundo.
            float u = ticks + partial;
            if (u < OPEN_HINT - 12 || u > OPEN_HINT + 34) return null;
            return lerp(fallOrigin(), needleBase(), 0.03 + 0.06 * (u - (OPEN_HINT - 12)) / 46.0);
        }
        float t = scene == Scene.RIDE ? rt(partial) : ticks + partial;
        if (scene != Scene.RIDE || t < FALL_START || t > FALL_HIT) return null;
        return fallAt(t);
    }

    /** Ponto da queda num instante fracionário da viagem (para a câmera interpolada). */
    private static Vec3 fallAt(float rtTime) {
        if (rtTime < FALL_START || rtTime > FALL_HIT) return null;
        // Mesma direção da abertura; só o trecho final (nunca a origem a 216 de altura): entra pelo canto de cima da
        // vista aérea e acelera até o chão. Cauda, luz e som leem este mesmo ponto.
        double k = Mth.clamp((rtTime - FALL_START) / (double) (CONTACT - FALL_START), 0, 1);
        return lerp(needleBase(), fallOrigin(), 0.30 * (1 - 0.3 * k - 0.7 * k * k));
    }

    /** Quanto o rastro já se desfez em filamentos (0 no alto, 1 sobre a Agulha). */
    public static float fallFray(float partial) {
        if (scene != Scene.RIDE) return 0;
        return Mth.clamp((rt(partial) - FALL_START) / (float) (CONTACT - FALL_START), 0, 1);
    }

    /** Direção da cauda (do ponto para trás, ao longo da trajetória reta): tangente constante. */
    public static Vec3 fallTailDir() {
        return fallOrigin().subtract(needleBase()).normalize();
    }

    /** Clarão da onda chegando à carruagem (1 no contato, decai em 6 ticks). */
    public static float waveFlash(float partial) {
        if (scene != Scene.RIDE) return 0;
        float t = rt(partial);
        if (t < WAVE_HIT || t > WAVE_HIT + 6) return 0;
        return 1 - (t - WAVE_HIT) / 6f;
    }

    /** Depois do impacto a cauda não some de uma vez: se desfaz em ~1,2 s (1 → 0). */
    public static float fallTail(float partial) {
        if (scene != Scene.RIDE) return 0;
        float t = rt(partial);
        if (t < FALL_HIT || t > FALL_HIT + 24) return 0;
        return 1 - (t - FALL_HIT) / 24f;
    }

    private static Vec3 fallOrigin() {
        return needleBase().add(-70, 216, 55);
    }

    /** Clarão do impacto na Agulha (0..1, decai). */
    public static float impact(float partial) {
        float t = scene == Scene.RIDE ? rt(partial) : ticks + partial;
        if (scene != Scene.RIDE || t < CONTACT || t > CONTACT + 34) return 0; // luz local no contato, antes da Agulha
        return (t - CONTACT) / 34f;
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

    /** 0.6.7: instante em que a lente começou a atravessar a lona (−1 esperando; −2 = corte pela fivela). */
    private static float crossAt = -1;
    private static boolean openInside;
    private static final double OPEN_FOV = 60;

    /**
     * 0.6.7 (doc 014 §2, pranchas estrada e caravana): novo roteiro da abertura, 16 s.
     * <ol>
     *   <li>0–4 s: câmera parada à margem do trecho aberto; cascos entram, a roda passa ao lado da lente.</li>
     *   <li>4–8 s: corte no movimento da roda para um geral lateral estável que acompanha a carruagem e sobe devagar
     *       ao céu; carruagem fechada na metade de baixo, o risco numa fresta larga entre as copas.</li>
     *   <li>8–12 s: corte para três quartos traseiro na velocidade da carruagem; aproxima sem cruzar arcos, lampiões ou
     *       rodas.</li>
     *   <li>12–16 s: a aba sobe; a lente só atravessa com o vão aberto e livre; senão, corte discreto pela fivela.
     *       Tess, olhos, mãos, banco e fivela.</li>
     * </ol>
     * Lados e variantes são validados uma vez por plano ({@link ShotGuard}) e mantidos até o fim do plano.
     */
    private static Vec3[] opening(float t) {
        Minecraft mc = Minecraft.getInstance();
        Vec3 w = Layout.road(Layout.RIDE_START_X + WAGON_SPEED * t, Layout.GROUND);
        float yaw = wagonYaw(w) * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));   // frente da carruagem
        Vec3 right = new Vec3(-fwd.z, 0, fwd.x);              // lado da lente (+x local)
        if (t < 80) {
            // 0–4 s: parada, rente ao chão; só o olhar acompanha um pouco a parelha chegando.
            Vec3 c = openingLens();
            Vec3 look = lerp(c.add(fwd.scale(-6)).add(right.scale(-2.5)).add(0, 0.5, 0), w.add(fwd.scale(2.4)).add(0, 0.6, 0), ease(t / 70.0));
            return new Vec3[] {c, look};
        }
        if (t < 160) {
            int ch = ShotGuard.choose(mc, "abertura_lateral", 4, new float[] {80, 112, 136, 158}, 64, a -> latPose(ShotGuard.time(a), a[0]));
            ShotGuard.Pose p = latPose(t, ShotGuard.variant(ch));
            return new Vec3[] {p.cam(), p.look()};
        }
        if (t < 240) {
            int ch = ShotGuard.choose(mc, "abertura_traseira", 2, new float[] {160, 200, 238}, OPEN_FOV, a -> rearPose(ShotGuard.time(a), a[0]));
            ShotGuard.Pose p = rearPose(t, ShotGuard.variant(ch));
            return new Vec3[] {p.cam(), p.look()};
        }
        Vec3 cw = cabin(t - (int) t);
        Vec3 eye = cabLocal(cw, 17, 41, 9), tessFace = cabLocal(cw, -19, 38, 12), buckle = cabLocal(cw, -17, 28, 12);
        Vec3 hands = cabLocal(cw, -17, 31, 8);
        Vec3 rear = rearPose(240, ShotGuard.variant(ShotGuard.choose(mc, "abertura_traseira", 2, new float[] {160, 200, 238}, OPEN_FOV,
                a -> rearPose(ShotGuard.time(a), a[0])))).cam();
        Vec3 rearNow = rear.add(w.subtract(Layout.road(Layout.RIDE_START_X + WAGON_SPEED * 240, Layout.GROUND)));
        Vec3 gap = cabLocal(cw, 0, 38, 50);
        if (crossAt == -1) {
            // Cruza só com a aba aberta e o vão livre (lanterna interna e lona fora do caminho); senão corta.
            boolean open = com.ohm.client.render.WorldFx.rearOpen() > 0.85f;
            boolean free = ShotGuard.lineClear(mc, rearNow, gap, null) && ShotGuard.lineClear(mc, gap, eye,
                    new net.minecraft.world.phys.AABB[] {new net.minecraft.world.phys.AABB(cabLocal(cw, -12, 43, -14), cabLocal(cw, -12, 43, -14)).inflate(0.35)});
            if (open && free) crossAt = t;
            else if (t >= 252) crossAt = -2;
        }
        boolean hasTess = com.ohm.client.render.WorldFx.cabinTess(mc) != null;
        Vec3 aisle = cabLocal(cw, 0, 36, -30);
        if (crossAt == -1) return new Vec3[] {rearNow, gap.add(fwd.scale(2))}; // espera a aba, parada atrás do vão
        Vec3 subject = hasTess ? tessFace : aisle;
        if (crossAt == -2) {
            // Corte discreto: abre na fivela (a mesma do fim do plano) e recua até o assento do jogador.
            openInside = true;
            double k = ease((t - 252) / 30.0);
            Vec3 close = cabLocal(cw, -6, 31, 14);
            return new Vec3[] {lerp(close, eye, k), hasTess ? lerp(buckle, lerp(tessFace, buckle, 0.4), k) : aisle};
        }
        double c = (t - crossAt) / 16.0;
        if (c < 1) {
            // Atravessa: atrás do vão → vão → assento; o olhar vai do corredor para Tess.
            double e = ease(c);
            Vec3 p = e < 0.5 ? lerp(rearNow, gap, e * 2) : lerp(gap, eye, (e - 0.5) * 2);
            if (e >= 0.5) openInside = true;
            return new Vec3[] {p, lerp(gap.add(fwd.scale(2)), subject, e)};
        }
        openInside = true;
        if (!hasTess) return new Vec3[] {eye, aisle};
        // Tess: olhos, mãos no colo, banco e fivela no quadro; o olhar desce para a fivela antes do editor.
        double down = ease((t - Math.max(crossAt + 16, 284)) / 24.0);
        Vec3 mid = lerp(tessFace, hands, 0.45);
        return new Vec3[] {eye, lerp(mid, buckle, t < 284 ? 0 : down)};
    }

    /** 4–8 s: lateral estável (variantes: direita/esquerda da estrada, perto/longe). */
    private static ShotGuard.Pose latPose(float t, int v) {
        Vec3 w = Layout.road(Layout.RIDE_START_X + WAGON_SPEED * t, Layout.GROUND);
        float yaw = wagonYaw(w) * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw)), right = new Vec3(-fwd.z, 0, fwd.x);
        double side = v % 2 == 0 ? 1 : -1, dist = v < 2 ? 9 : 13;
        Vec3 cam = w.add(right.scale(side * dist)).add(fwd.scale(1.5)).add(0, 2.2 + (v < 2 ? 0 : 1.2), 0);
        Vec3 body = w.add(0, 1.6, 0);
        // Reenquadra devagar para o céu: a carruagem desce para a metade de baixo, a fresta ocupa o alto.
        double k = ease((t - 92) / 40.0);
        Vec3 sky = body.add(0, 9, 0).add(fallOrigin().subtract(body).normalize().scale(4));
        Vec3 look = lerp(body, lerp(body, sky, 0.55), k);
        Vec3 s0 = lerp(fallOrigin(), needleBase(), 0.03 + 0.06 * Mth.clamp((t - (OPEN_HINT - 12)) / 46.0, 0, 1));
        Vec3[] subj = t >= OPEN_HINT - 12 && t <= OPEN_HINT + 34
                ? new Vec3[] {cabLocal(w, 0, 56, 0), cabLocal(w, 0, 10, -40), s0}
                : new Vec3[] {cabLocal(w, 0, 56, 0), cabLocal(w, 0, 10, -40)};
        return new ShotGuard.Pose(cam, look, subj, new net.minecraft.world.phys.AABB[] {ShotGuard.carriage(w)}, null);
    }

    /** 8–12 s: três quartos traseiro na velocidade da carruagem; aproxima até o vão sem cruzar nada. */
    private static ShotGuard.Pose rearPose(float t, int v) {
        Vec3 w = Layout.road(Layout.RIDE_START_X + WAGON_SPEED * t, Layout.GROUND);
        float yaw = wagonYaw(w) * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw)), right = new Vec3(-fwd.z, 0, fwd.x);
        double side = v == 0 ? 1 : -1;
        double a = ease((t - 196) / 44.0); // primeiro acompanha, depois aproxima
        Vec3 cam = w.subtract(fwd.scale(8.5 - 4.3 * a)).add(right.scale(side * (2.6 - 2.4 * a))).add(0, 2.3 - 0.2 * a, 0);
        Vec3 opening = cabLocal(w, 0, 36, 46);
        return new ShotGuard.Pose(cam, lerp(opening.add(fwd.scale(-1)), opening.add(fwd.scale(2)), a),
                new Vec3[] {opening, cabLocal(w, 0, 58, 40)}, null, null);
    }

    private static Vec3[] creation(Minecraft mc, float t) {
        // Personagem sentado no banco; câmera do lado do Hale, deixando a metade esquerda ao editor.
        // 0.6.4: o viajante real, sentado no banco direito da carruagem que anda (janelas = o mundo de verdade).
        Vec3 cw = cabin(t - (int) t);
        if (framingFrom != framing) {
            framingBlend = 0;
            framingFrom = framing;
        }
        framingBlend = Math.min(1, framingBlend + 0.02f);
        float breathe = Mth.sin(t * 0.03f) * 0.04f;
        Vec3[] shot = switch (framing) {
            case 1 -> new Vec3[] {cabLocal(cw, 2, 40, 0).add(0, breathe, 0), cabLocal(cw, 15, 39, 6)};      // rosto
            case 2 -> new Vec3[] {cabLocal(cw, 2, 38, 24).add(0, breathe, 0), cabLocal(cw, 14, 34, 6)};     // três quartos
            case 3 -> new Vec3[] {cabLocal(cw, 0, 26, 18).add(0, breathe, 0), cabLocal(cw, 12, 22, 6)};     // botas
            default -> new Vec3[] {cabLocal(cw, -12, 38, 30).add(0, breathe, 0), cabLocal(cw, 12, 30, 4)};  // corpo inteiro
        };
        double k = ease(framingBlend);
        Vec3 p = lerp(lastPos.distanceTo(shot[0]) > 6 ? shot[0] : lastPos, shot[0], k < 1 ? 0.25 : 1);
        return new Vec3[] {p, shot[1]};
    }

    private static final double TALK_FOV = 56;

    /**
     * 0.6.7 (doc 014 §2): conversa livre em dois planos estáveis no mesmo eixo (os dois do lado de trás da linha
     * entre os bancos), um por falante; o plano muda no marcador da fala seguinte (= fim da anterior). Rosto e gesto
     * acima do balão, lanterna interna fora dos dois campos mesmo balançando. Variantes validadas uma vez por sessão.
     */
    private static ShotGuard.Pose talkPose(Vec3 cw, boolean tessSpeaks, int v) {
        Vec3 tessFace = cabLocal(cw, -19, 38, 12), meFace = cabLocal(cw, 19, 38, 9);
        Vec3 face = tessSpeaks ? tessFace : meFace, hand = tessSpeaks ? cabLocal(cw, -15, 31, 6) : cabLocal(cw, 15, 31, 4);
        double sx = tessSpeaks ? 1 : -1; // sobre o ombro de quem escuta, atrás da linha (z+)
        double[][] spots = {{9, 41.5, 28}, {6, 40.5, 24}, {12, 42, 32}};
        double[] sp = spots[v];
        Vec3 cam = cabLocal(cw, sx * sp[0], sp[1], sp[2]);
        Vec3 look = lerp(face, hand, 0.3);
        Vec3[] lantern = {cabLocal(cw, -12, 43, -14), cabLocal(cw, -12, 36, -14)};
        return new ShotGuard.Pose(cam, look, new Vec3[] {face, hand}, null, lantern);
    }

    private static final double EXT_FOV = 62;

    /** 0.8.0 (doc 018 §4): rodas e pássaros → vista aérea → (dentro) → tombamento. Nenhuma fala. */
    private static Vec3[] ride(Minecraft mc, float raw) {
        float t = Math.min(raw - INT_LEN + EXT_START, held ? rtick() : Float.MAX_VALUE);
        if (t < AERIAL) {
            boolean behindVeil = veilAt >= 0 && age - veilAt >= VEIL;
            ShotGuard.Pose p = behindVeil ? aerialPose(FALL_START, aerialV) : calmPose(t, calmVariant(mc));
            return new Vec3[] {p.cam(), p.look()};
        }
        if (t < BACK_AT) {
            ShotGuard.Pose p = aerialPose(t, aerialV);
            // 0.8.0: enquanto a Agulha sobe, a lente recua e desce para o monumento inteiro caber no quadro (base, corpo
            // e coroa entre as tarjas) e fica nele até o corte.
            Vec3 n = needleBase(), dir = p.cam().subtract(n).multiply(1, 0, 1).normalize();
            double k = ease((t - FALL_HIT - 1) / 24.0), drift = Math.max(0, t - FALL_HIT - 25) * 0.03;
            return new Vec3[] {lerp(p.cam(), n.add(dir.scale(68 - drift)).add(0, 35, 0), k), lerp(p.look(), n.add(0, 21, 0), k)};
        }
        Vec3 w = extWagon(t);
        if (!wheelCut) {
            // Ainda dentro da carroça (cabine colada à lente): a lente real paira sobre o acidente para montar a malha.
            Vec3 c = extWagon(WAVE_HIT);
            return new Vec3[] {c.add(-14, 44, 10), c};
        }
        ShotGuard.Pose p = tipPose(w, ShotGuard.variant(tipChoice(mc, w)));
        return new Vec3[] {p.cam(), p.look()};
    }

    // ---- 0–4 s: a roda passa rente à lente e segue para a clareira; o cervo e os pássaros percebem antes
    private static int calmVariant(Minecraft mc) {
        return ShotGuard.variant(ShotGuard.choose(mc, "viagem", 8, new float[] {EXT_START + 2, EXT_START + 30, HOLD_AT}, EXT_FOV,
                a -> calmPose(ShotGuard.time(a), a[0])));
    }

    private static Vec3 calmWagon(float t) {
        return Layout.road(calmX + WAGON_SPEED * Math.max(0, t - EXT_START) + heldMove, Layout.GROUND);
    }

    /** Onde o cervo pasta (pés), do mesmo lado da lente: primeiro plano com escala, carroça ao fundo. */
    private static Vec3 deerSpot(int v) {
        double side = (v & 1) == 0 ? 1 : -1, off = (v & 2) == 0 ? 7.5 : 6;
        double x = calmX + 17;
        double z = Layout.roadZ(x) + side * off;
        return new Vec3(x, Layout.terrain(Mth.floor(x), Mth.floor(z)) + 1, z);
    }

    private static ShotGuard.Pose calmPose(float t, int v) {
        double side = (v & 1) == 0 ? 1 : -1, off = (v & 4) == 0 ? 4.8 : 5.8;
        Vec3 w = calmWagon(t), deer = deerSpot(v);
        double u = t - EXT_START, k = ease((u - 12) / 34.0);
        double x = calmX + 1.5;
        // Baixa, à beira da estrada: a roda cruza de perto e a lente a acompanha até a copa de onde os pássaros saem.
        // Olhando para a frente, o jogo também monta a malha da clareira, que fica no mesmo rumo.
        Vec3 c = new Vec3(x, Layout.GROUND + 0.9 + 0.9 * k, Layout.roadZ(x) + side * off);
        Vec3 wheel = cabLocal(w, side * 20, 12, 8), ahead = new Vec3(calmX + 34, Layout.GROUND + 5.5, Layout.roadZ(calmX + 34) + side * 3);
        Vec3 look = lerp(wheel, ahead, k);
        return new ShotGuard.Pose(c, look, k < 0.5 ? new Vec3[] {wheel} : new Vec3[] {deer.add(0, 1.2, 0)}, null, null);
    }

    /** Cervo da orla: {x, y, z, sobressalto 0..1 (cabeça), fuga em ticks ou −1, lado}; null fora da calmaria. */
    public static float[] deer(float partial) {
        if (scene != Scene.RIDE || rtick() >= AERIAL) return null;
        int v = calmVariant(Minecraft.getInstance());
        Vec3 d = deerSpot(v);
        float t = rt(partial);
        return new float[] {(float) d.x, (float) d.y, (float) d.z, Mth.clamp((t - EXT_START - 16) / 9f, 0, 1),
                t >= BIRDS + 2 ? t - BIRDS - 2 : -1, (v & 1) == 0 ? 1 : -1};
    }

    /** Copa de onde o bando sai: {x, y, z, ticks desde a revoada}; null antes dela ou fora do plano. */
    public static float[] flock(float partial) {
        if (scene != Scene.RIDE || rtick() >= AERIAL || rt(partial) < BIRDS) return null;
        int v = calmVariant(Minecraft.getInstance());
        double x = calmX + 27, z = Layout.roadZ(x) + ((v & 1) == 0 ? 1 : -1) * 9;
        return new float[] {(float) x, Layout.GROUND + 9, (float) z, rt(partial) - BIRDS};
    }

    // ---- vista aérea sobre a clareira
    private static final int AERIAL_VARIANTS = 14;

    /**
     * Lente 58 blocos acima do chão e a 52 da base da Agulha, inclinada ~40°: floresta, estrada e clareira ocupam o
     * quadro inteiro e a estrela entra pelo canto de cima. Oito direções (primeiro as que põem a queda na diagonal);
     * da 8 em diante, a oblíqua mais baixa (30 blocos) com o mesmo ponto de contato. Plano de reserva também mostra
     * chão, nunca céu vazio nem a roda.
     */
    private static ShotGuard.Pose aerialPose(float t, int v) {
        int[] dirs = {30, 52, 8, -14, 74, 200, 232, 180};
        boolean low = v >= 8;
        double a = Math.toRadians(dirs[low ? v - 8 : v]), dist = low ? 34 : 52, up = low ? 30 : 58, down = Math.toRadians(low ? 34 : 40);
        Vec3 n = needleBase(), dir = new Vec3(Math.cos(a), 0, Math.sin(a));
        Vec3 c = n.add(dir.scale(dist)).add(0, up, 0);
        Vec3 look = c.add(dir.scale(-Math.cos(down) * 40)).add(0, -Math.sin(down) * 40, 0);
        Vec3 star = t >= CONTACT - 12 ? fallAt(Math.min(t, CONTACT)) : null;
        return new ShotGuard.Pose(c, look, star == null ? new Vec3[] {n} : new Vec3[] {n, star}, null, null);
    }

    // ---- tombamento
    private static int tipChoice(Minecraft mc, Vec3 w) {
        return ShotGuard.choose(mc, "tombamento", 4, new float[] {WAVE_HIT - 4}, EXT_FOV, a -> tipPose(extWagon(WAVE_HIT), a[0]));
    }

    private static ShotGuard.Pose tipPose(Vec3 wn, int v) {
        float yaw = wagonYaw(wn) * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw)), right = new Vec3(-fwd.z, 0, fwd.x);
        // A caixa tomba para a direita da estrada: a lente baixa fica à esquerda, perto da roda que levanta.
        double near = v < 2 ? 6.0 : 4.6;
        Vec3 c = wn.add(right.scale(v % 2 == 0 ? -near : near + 1)).subtract(fwd.scale(2.6)).add(0, 1.3, 0);
        Vec3 m = wn.add(0, 1.3, 0);
        return new ShotGuard.Pose(c, m, new Vec3[] {m, wn.add(fwd.scale(1.6)).add(0, 0.7, 0)}, null, null);
    }

    /** Carruagem do exterior num instante da linha do tempo da queda. */
    private static Vec3 extWagon(float t) {
        return Layout.road(Math.min(Layout.CRASH_X, Layout.CRASH_X - WAGON_SPEED * ((WAVE_HIT - 3) - Math.min(t, WAVE_HIT - 3))), Layout.GROUND);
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
                if (Boolean.getBoolean("ohm.debug") && shotLog != o.hashCode()) { // 0.6.4: só em depuração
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
        double gx = com.ohm.campaign.Havenfall.gateX(), cz = com.ohm.campaign.Havenfall.cz(), g = Layout.GROUND;
        Vec3 plaza = com.ohm.campaign.Havenfall.plaza(), forge = com.ohm.campaign.Havenfall.forge(), banner = com.ohm.campaign.Havenfall.guildBanner();
        if (t < 60) {
            // Campos na altura da estrada; a câmera gira devagar até o perímetro aceso.
            double k = ease(t / 60.0);
            Vec3 p = new Vec3(gx - 20 + 4 * k, g + 1.2 + 0.8 * k, cz + 14 - 10 * k);
            Vec3 look = lerp(new Vec3(gx - 10, g + 0.5, cz + 26), new Vec3(gx, g + 6, cz - 2), k);
            return new Vec3[] {p, look};
        }
        if (t < 120) {
            // Sob a torre do portão: a patrulha junto à entrada.
            double k = ease((t - 60) / 60.0);
            return new Vec3[] {new Vec3(gx - 2 + 6 * k, g + 1.6, cz + 4.6 - 1.2 * k), new Vec3(gx + 10 + 6 * k, g + 2.4 - 0.6 * k, cz - 1.5)};
        }
        if (t < 200) {
            // Mercado (poço), forja à direita, estandarte da Guilda no alto.
            double k = (t - 120) / 80.0;
            double a = Math.toRadians(220 + 70 * ease(k));
            Vec3 p = new Vec3(plaza.x + Math.cos(a) * 12, g + 3.6 + k, plaza.z + Math.sin(a) * 12);
            Vec3 look = k < 0.45 ? lerp(forge, plaza.add(0, 2, 0), ease(k / 0.45)) : lerp(plaza.add(0, 2, 0), banner, ease((k - 0.45) / 0.55));
            return new Vec3[] {p, look};
        }
        // Sobe sobre os telhados e inclina para o céu: estrelas e título.
        double k = ease((t - 200) / 80.0);
        Vec3 p = new Vec3(plaza.x - 10 - 8 * k, g + 9 + 30 * k, plaza.z + 18 + 6 * k);
        Vec3 sky = p.add(40, 70, -60);
        return new Vec3[] {p, lerp(banner, sky, ease((t - 214) / 60.0))};
    }

    /** Chegada: a câmera sobe pela estrada até enquadrar a muralha e as torres com as lanternas. */
    private static Vec3[] arrival(float t) {
        double gx = com.ohm.campaign.Havenfall.gateX();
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
        if (d != null && a > com.ohm.entity.Devorador.ROAR_AT + 6) f = new Vec3(d.getX(), f.y, d.getZ()); // ele já avança: a câmera o segue
        Vec3 pp = mc.player.position();
        Vec3 dir = f.subtract(pp).multiply(1, 0, 1).normalize();
        Vec3 side = new Vec3(-dir.z, 0, dir.x);
        double g = Layout.GROUND;
        final int ROOTS = com.ohm.entity.Devorador.ROOTS_END, HOOKS = com.ohm.entity.Devorador.HOOKS_END,
                EMERGE = com.ohm.entity.Devorador.EMERGE, ROAR = com.ohm.entity.Devorador.ROAR_AT;
        Vec3[] shot;
        if (a < ROOTS) {
            // 0–2 s (doc 008 §3): a terra sobe junto à bota do viajante; a lente rente ao chão corre até a junta.
            double k = ease(a / (double) ROOTS);
            Vec3 boot = pp.add(dir.scale(0.7)).add(side.scale(0.35));
            Vec3 p = pp.add(side.scale(1.1)).add(dir.scale(-0.5 + 0.4 * k));
            shot = new Vec3[] {new Vec3(p.x, g + 0.3, p.z), lerp(new Vec3(boot.x, g + 0.05, boot.z), new Vec3(f.x, g + 0.4, f.z), 0.25 + 0.5 * k)};
        } else if (a < HOOKS) {
            // 2–4 s: travelling lateral enquanto os ganchos partem as lajes.
            double k = ease((a - ROOTS) / (double) (HOOKS - ROOTS));
            Vec3 p = f.add(dir.scale(-7.5)).add(side.scale(5.0 - 8.0 * k));
            shot = new Vec3[] {new Vec3(p.x, g + 0.9, p.z), new Vec3(f.x, g + 0.8, f.z)};
        } else if (a < EMERGE) {
            // 4–6 s: arco baixo recuando: seis patas, escala e os pilares de defesa no quadro.
            double k = ease((a - HOOKS) / (double) (EMERGE - HOOKS));
            double ang = -0.6 + 1.3 * k, r = 9 + 6 * k;
            Vec3 around = dir.scale(-Math.cos(ang)).add(side.scale(Math.sin(ang)));
            Vec3 p = f.add(around.scale(r));
            shot = new Vec3[] {new Vec3(p.x, g + 0.6 + 2.0 * k, p.z), new Vec3(f.x, g + 1.4 + 1.2 * k, f.z)};
        } else if (a < ROAR) {
            // 6–7 s: a garganta incha, depois o rugido. Contra-plongée.
            Vec3 look = f.add(0, 3.8, 0);
            Vec3 p = unblocked(mc, look,
                    f.add(dir.scale(-9)).add(side.scale(4)).add(0, 0.8, 0),
                    f.add(dir.scale(-8)).add(side.scale(-3)).add(0, 0.6, 0),
                    f.add(dir.scale(-7)).add(0, 0.8, 0),
                    f.add(dir.scale(-5)).add(0, 1.6, 0));
            shot = new Vec3[] {p, look};
        } else {
            // Último segundo: desliza da pose em que estava até o ombro, com ele já avançando.
            if (bossSlideFrom == null) bossSlideFrom = bossLast != null ? bossLast : new Vec3[] {f.add(dir.scale(-8)).add(0, 1.5, 0), f.add(0, 3, 0)};
            double k = ease(Mth.clamp((a - ROAR) / (double) (com.ohm.entity.Devorador.INTRO_END - ROAR), 0, 1));
            Vec3 behind = pp.add(dir.scale(-3.0)).add(side.scale(0.9)).add(0, 2.0, 0);
            shot = new Vec3[] {lerp(bossSlideFrom[0], behind, k), lerp(bossSlideFrom[1], f.add(0, 2.2, 0), k)};
        }
        if (a < ROAR) { bossLast = shot; bossSlideFrom = null; }
        return shot;
    }

    private static Vec3[] bossLast, bossSlideFrom;

    // ------------------------------------------------------------------ apresentação
    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        if (scene == Scene.NONE) return;
        float t = ticks + (float) event.getPartialTick();
        double f = switch (scene) {
            case CREATION -> framing == 1 ? 46 : framing == 3 ? 48 : 55;
            case OPENING -> t >= 80 && t < 160 ? 64 : 58; // 0.6.7: o geral lateral é o plano aberto
            case RIDE -> EXT_FOV;
            case CITY -> 58 + 6 * ease((t - 200) / 60.0);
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
        // 0.6.2: o corte de comandos é do InputGate; aqui só o olhar para o interlocutor.
        int partner = Subtitles.lockTarget();
        Minecraft mc = Minecraft.getInstance();
        if (partner >= 0 && mc.player != null && mc.level != null) {
            var e = mc.level.getEntity(partner);
            if (e != null) mc.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, e.getEyePosition());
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
        forgetLayout();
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
        boolean bars = scene != Scene.CREATION;
        if (bars) {
            int bh = scene == Scene.STAGE ? Math.round(h / 9f * BossStage.bars(mc, t, pt)) : h / 9;
            g.fill(0, 0, w, bh, 0xFF000000);
            g.fill(0, h - bh, w, h, 0xFF000000);
        }
        float black = 0;
        if (scene == Scene.OPENING) {
            black = Math.max(1 - t / 20f, Mth.clamp((t - 302) / 16f, 0, 1)); // 0.6.3: sem corte no meio; escurece sobre a fivela
        } else if (scene == Scene.CREATION) {
            black = Mth.clamp(1 - t / 30f, 0, 1);
        } else if (scene == Scene.RIDE) {
            black = Mth.clamp(1 - (t - EXT_START) / 14f, 0, 1);
            // Clarão do impacto na Agulha e do choque da onda na carroça.
            if (t >= CONTACT && t < CONTACT + 8) g.fill(0, 0, w, h, Subtitles.alpha(0xF5ECFF, (1 - (t - CONTACT) / 8f) * comfort() * 0.25f));
            if (t >= WAVE_HIT && t < WAVE_HIT + 6) g.fill(0, 0, w, h, Subtitles.alpha(0xF5ECFF, (1 - (t - WAVE_HIT) / 6f) * comfort() * 0.8f));
            if (t >= WAVE_HIT + 10) black = Mth.clamp((t - WAVE_HIT - 10) / 4f, 0, 1);
            if (t > BACK_AT && t < WAVE_HIT + 12) vignette(g, w, h, (t - BACK_AT) / 26f);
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
                float u = t - cityTitleAt, len = cityEndAt - cityTitleAt - 6;
                title(g, w, h, Mth.clamp(Math.min(u / 16f, (len - u) / 14f), 0, 1));
            }
            black = Math.max(Mth.clamp(1 - t / 20f, 0, 1), cityEndAt >= 0 ? Mth.clamp((t - cityEndAt + 14) / 14f, 0, 1) : 0);
        } else if (scene == Scene.MORNING) {
            black = Math.max(Mth.clamp(1 - t / 24f, 0, 1), Mth.clamp((t - MORNING_LEN + 12) / 12f, 0, 1));
        } else if (scene == Scene.BOSS) {
            float ba = bossAge(mc, pt);
            if (ba >= com.ohm.entity.Devorador.ROAR_AT && ba < com.ohm.entity.Devorador.ROAR_AT + 16) {
                // Só o nome, durante o rugido; some antes de ele avançar.
                float a = Mth.clamp(Math.min((ba - com.ohm.entity.Devorador.ROAR_AT) / 5f, (com.ohm.entity.Devorador.ROAR_AT + 16 - ba) / 5f), 0, 1);
                Component n = Component.translatable("ohm.chefe.devorador");
                g.pose().pushPose();
                g.pose().translate(w / 2f, h * 0.68f, 0);
                g.pose().scale(2.2f, 2.2f, 1);
                g.drawString(mc.font, n, -mc.font.width(n) / 2, 0, Subtitles.alpha(0xD8C9F5, a), true);
                g.pose().popPose();
                g.fill(w / 2 - 70, (int) (h * 0.68f) + 20, w / 2 + 70, (int) (h * 0.68f) + 21, Subtitles.alpha(0xA58AF0, a * 0.8f));
            }
            black = Mth.clamp(1 - t / 12f, 0, 1);
        } else if (scene == Scene.STAGE) {
            BossStage.overlay(g, w, h, t, pt);
            black = BossStage.black(t);
        }
        float veil = veil(pt);
        if (veil > 0) {
            // Transição curta: noite azulada, uma linha que respira e a dica de pular continuam na tela.
            g.fill(0, 0, w, h, Subtitles.alpha(0x070A12, veil));
            Component c = Component.translatable("ohm.cena.clareira");
            g.drawString(mc.font, c, w / 2 - mc.font.width(c) / 2, h / 2 - 10, Subtitles.alpha(0xC8BBA0, veil * 0.9f), false);
            int run = (int) ((age + pt) * 3) % 120;
            g.fill(w / 2 - 60, h / 2 + 6, w / 2 + 60, h / 2 + 7, Subtitles.alpha(0x39404E, veil));
            g.fill(w / 2 - 60 + Math.max(0, run - 26), h / 2 + 6, w / 2 - 60 + run, h / 2 + 7, Subtitles.alpha(0xC8A766, veil));
        }
        if (black > 0) g.fill(0, 0, w, h, Subtitles.alpha(0x000000, black));
        // Dica de pular (abertura e viagem).
        if ((scene == Scene.OPENING || scene == Scene.CITY || scene == Scene.MORNING || scene == Scene.BOSS || scene == Scene.STAGE && BossStage.entering() || (scene == Scene.RIDE && t > 30 && t < WAVE_HIT)) && black < 0.9f) {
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
