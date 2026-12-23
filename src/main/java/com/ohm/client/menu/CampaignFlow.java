package com.ohm.client.menu;

import com.ohm.OhmMod;
import com.ohm.client.cinema.Cinema;
import com.ohm.client.ClientGuild;
import com.ohm.client.ClientState;
import com.ohm.net.Payloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Campanha → Novo jogo / Continuar, sem telas do Minecraft no caminho (direção 14).
 *
 * <p>Novo jogo cria um save próprio ("ohm-campanha", "ohm-campanha-2", ...; nunca sobrescreve)
 * com as opções padrão, sem a tela de criação de mundo. Do clique até o primeiro quadro da
 * abertura um véu opaco cobre carregamento, terreno e HUD, com o som das rodas; o controle
 * fica travado. O véu sai só com prontidão real: a passagem de câmera assumiu a tela (ela
 * mesma segura o preto até os chunks, a carroça e o avatar existirem). Se nada acontecer em
 * {@link #TIMEOUT} ticks, aparece "Tentar novamente" ou "Voltar ao menu". Mundos clássicos e
 * servidores não passam por aqui.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class CampaignFlow {
    public enum Mode { NONE, NEW, CONTINUE, ARENA }

    static final String PREFIX = "ohm-campanha";
    /** 0.9.6: save único da Arena de testes. Nunca é lembrado como campanha. */
    private static final String ARENA = "ohm-arena";
    private static final int TIMEOUT = 600;
    private static final int CONTINUE_SETTLE = 30, CONTINUE_WAIT_PROLOGUE = 80;

    private static Mode mode = Mode.NONE;
    private static int ticksInWorld = -1;
    private static boolean sent;
    /** Ticks já dentro da sala da Arena. */
    private static int inRoom;
    private static long veilStart;
    private static long lastWheel;

    private CampaignFlow() {}

    public static boolean veiled() {
        return mode != Mode.NONE;
    }

    /** Último save de campanha criado neste computador (ou null). */
    public static String lastCampaign() {
        try {
            Path f = file();
            if (Files.exists(f)) {
                String id = Files.readString(f).trim();
                if (!id.isEmpty() && Minecraft.getInstance().getLevelSource().levelExists(id)) {
                    return id;
                }
            }
        } catch (Exception ignored) {
            // sem campanha conhecida
        }
        return null;
    }

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("ohm-campanha.txt");
    }

    public static void newGame(Screen parent) {
        Minecraft mc = Minecraft.getInstance();
        String id = PREFIX;
        for (int n = 2; mc.getLevelSource().levelExists(id); n++) {
            id = PREFIX + "-" + n;
        }
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), id);
        } catch (Exception e) {
            OhmMod.LOGGER.warn("Não foi possível lembrar a campanha {}", id, e);
        }
        String name = Component.translatable("ohm.campanha.nome_mundo").getString()
                + (id.equals(PREFIX) ? "" : " " + id.substring(PREFIX.length() + 1));
        LevelSettings settings = new LevelSettings(name, GameType.SURVIVAL, false, Difficulty.NORMAL, false,
                new GameRules(), WorldDataConfiguration.DEFAULT);
        begin(Mode.NEW);
        mc.createWorldOpenFlows().createFreshLevel(id, settings, WorldOptions.defaultWithRandomSeed(),
                registries -> WorldPresets.createNormalWorldDimensions(registries), parent);
    }

    public static void continueGame(Screen parent, String id) {
        begin(Mode.CONTINUE);
        Minecraft.getInstance().createWorldOpenFlows().openWorld(id, () -> {
            end();
            Minecraft.getInstance().setScreen(parent);
        });
    }

    /** A opção da Arena só existe para quem desenvolve: basta haver um arquivo config/ohm-dev.txt neste computador. */
    static boolean dev() {
        return Files.exists(file().resolveSibling("ohm-dev.txt"));
    }

    /** Arena de testes: direto para a sala, sem abertura. O mundo é criado na primeira vez e reaproveitado depois. */
    static void arena(Screen parent) {
        Minecraft mc = Minecraft.getInstance();
        begin(Mode.ARENA);
        if (mc.getLevelSource().levelExists(ARENA)) {
            mc.createWorldOpenFlows().openWorld(ARENA, () -> {
                end();
                mc.setScreen(parent);
            });
            return;
        }
        LevelSettings settings = new LevelSettings(Component.translatable("ohm.menu.arena").getString(), GameType.SURVIVAL, false, Difficulty.NORMAL, true,
                new GameRules(), WorldDataConfiguration.DEFAULT);
        // Mundo plano: ninguém pisa nele, e assim ele nasce depressa.
        mc.createWorldOpenFlows().createFreshLevel(ARENA, settings, WorldOptions.defaultWithRandomSeed(),
                registries -> registries.registryOrThrow(net.minecraft.core.registries.Registries.WORLD_PRESET)
                        .getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), parent);
    }

    /** Fecha o mundo e volta ao menu do OHM. */
    public static void toMenu() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) mc.level.disconnect();
        mc.disconnect(new net.minecraft.client.gui.screens.GenericMessageScreen(Component.translatable("menu.savingLevel")));
        mc.setScreen(new OhmTitleScreen());
    }

    private static String request() { return mode == Mode.ARENA ? "arena_mundo" : "start"; }

    private static void begin(Mode m) {
        mode = m;
        ticksInWorld = -1;
        inRoom = 0;
        sent = false;
        veilStart = System.currentTimeMillis();
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0f, 0.9f));
    }

    static void end() {
        if (mode != Mode.NONE) OhmMod.LOGGER.info("[OHM] véu encerrado (modo {}, {} ticks no mundo)", mode, ticksInWorld);
        mode = Mode.NONE;
        ticksInWorld = -1;
        sent = false;
    }

    /** Tentar novamente: pede ao servidor a viagem de novo (ele só aceita se ela não abriu). */
    static void retry() {
        if (mode != Mode.ARENA) mode = Mode.NEW;
        ticksInWorld = 0;
        sent = true;
        PacketDistributor.sendToServer(new Payloads.Action(request(), 0));
    }

    // ------------------------------------------------------------------ prontidão
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (mode == Mode.NONE) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.getConnection() == null) {
            return;
        }
        if (mc.screen instanceof JourneyFailScreen) {
            if (Cinema.active() || mode == Mode.ARENA && ClientGuild.inYard()) {
                mc.setScreen(null); // a resposta chegou atrasada: segue a abertura
            }
            return;
        }
        ticksInWorld++;
        if ((mode == Mode.NEW || mode == Mode.ARENA) && !sent && mc.hasSingleplayerServer()) {
            // Sem espera fixa: o pedido sai no primeiro tick com conexão; o servidor monta a cena.
            sent = true;
            OhmMod.LOGGER.info("[OHM] pedindo início da jornada");
            PacketDistributor.sendToServer(new Payloads.Action(request(), 0));
        }
        if (Cinema.active()) {
            // A jornada começou: só falta o terreno em volta da câmera carregar. Isso nunca é
            // "falha"; em máquinas lentas pode levar mais, mas a passagem espera por ele.
            if (Cinema.ready() || ticksInWorld > TIMEOUT * 3) {
                end(); // a passagem assume a tela (preto até o primeiro quadro pronto)
            }
            return;
        }
        if (mode == Mode.ARENA && ClientGuild.inYard() && ClientState.inCampaign()) {
            if (mc.level.hasChunk(mc.player.getBlockX() >> 4, mc.player.getBlockZ() >> 4) && ++inRoom >= 10) {
                end();
                com.ohm.client.yard.YardScreen.openArsenal();
            }
            return;
        }
        if (mode == Mode.CONTINUE) {
            boolean chunk = mc.level.hasChunk(mc.player.getBlockX() >> 4, mc.player.getBlockZ() >> 4);
            boolean hasProfile = ClientState.journey().stage() > 0;
            int wait = hasProfile ? CONTINUE_SETTLE : CONTINUE_WAIT_PROLOGUE;
            if (chunk && ticksInWorld >= wait) {
                end();
            }
            return;
        }
        if (ticksInWorld > TIMEOUT) {
            mc.setScreen(new JourneyFailScreen());
        }
    }

    /**
     * A dimensão de Eldhollow vem de datapack, e o jogo marca o mundo como "experimental".
     * O aviso genérico de backup não faz sentido para o save da campanha: ao Continuar,
     * seguimos direto (sem backup automático, sem apagar cache).
     */
    @SubscribeEvent
    public static void skipExperimentalWarning(ScreenEvent.Opening event) {
        if (mode != Mode.CONTINUE && mode != Mode.ARENA || !(event.getNewScreen() instanceof net.minecraft.client.gui.screens.BackupConfirmScreen sc)) {
            return;
        }
        try {
            var f = net.minecraft.client.gui.screens.BackupConfirmScreen.class.getDeclaredField("onProceed");
            f.setAccessible(true);
            var listener = (net.minecraft.client.gui.screens.BackupConfirmScreen.Listener) f.get(sc);
            event.setCanceled(true);
            Minecraft.getInstance().tell(() -> listener.proceed(false, false));
            OhmMod.LOGGER.info("[OHM] aviso de mundo experimental dispensado para a campanha");
        } catch (ReflectiveOperationException | RuntimeException e) {
            OhmMod.LOGGER.warn("[OHM] não consegui dispensar o aviso experimental: {}", e.toString());
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        // A criação do mundo limpa a sessão anterior antes de entrar: isso não encerra o véu.
        if (ticksInWorld >= 0) {
            end();
        }
    }

    // ------------------------------------------------------------------ véu
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void overScreens(ScreenEvent.Render.Post event) {
        if (mode == Mode.NONE) {
            return;
        }
        Screen sc = event.getScreen();
        if (sc instanceof OhmTitleScreen) {
            // Só desiste se o menu voltou de fato (criação cancelada/falhou), não no quadro
            // em que o próprio menu ainda aparece enquanto o mundo começa a ser criado.
            Minecraft mc = Minecraft.getInstance();
            if (System.currentTimeMillis() - veilStart > 2500 && mc.getSingleplayerServer() == null && mc.level == null) {
                end();
            } // voltou ao menu (criação cancelada ou falhou): nada de véu sobre ele
            return;
        }
        // Só cobre as telas de carga; avisos e erros do jogo continuam legíveis.
        if (sc instanceof net.minecraft.client.gui.screens.LevelLoadingScreen
                || sc instanceof net.minecraft.client.gui.screens.ReceivingLevelScreen
                || sc instanceof net.minecraft.client.gui.screens.GenericMessageScreen
                || sc instanceof net.minecraft.client.gui.screens.ProgressScreen) {
            veil(event.getGuiGraphics());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void overWorld(RenderGuiEvent.Post event) {
        if (mode != Mode.NONE) {
            veil(event.getGuiGraphics());
        }
    }

    @SubscribeEvent
    public static void hideHud(RenderGuiLayerEvent.Pre event) {
        if (mode != Mode.NONE) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void lockMove(MovementInputUpdateEvent event) {
        if (mode != Mode.NONE) {
            var in = event.getInput();
            in.forwardImpulse = 0;
            in.leftImpulse = 0;
            in.up = in.down = in.left = in.right = in.jumping = in.shiftKeyDown = false;
        }
    }

    @SubscribeEvent
    public static void lockUse(InputEvent.InteractionKeyMappingTriggered event) {
        if (mode != Mode.NONE) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    private static void veil(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        int w = g.guiWidth(), h = g.guiHeight();
        g.pose().pushPose();
        g.pose().translate(0, 0, 1000);
        g.fill(0, 0, w, h, 0xFF000000);
        float t = (System.currentTimeMillis() - veilStart) / 1000f;
        // Lanterna distante que balança, e o nome do capítulo bem discreto.
        float sway = Mth.sin(t * 2.2f) * 6;
        int cx = w / 2 + (int) sway, cy = h / 2 - 6;
        float pulse = 0.6f + 0.4f * Mth.sin(t * 3.1f);
        for (int r = 5; r >= 1; r--) {
            int al = (int) ((10 + (5 - r) * 8) * pulse);
            g.fill(cx - r * 2, cy - r * 2, cx + r * 2, cy + r * 2, (al << 24) | 0xFFBD56);
        }
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFE0A0);
        Component sub = Component.translatable(mode == Mode.ARENA ? "ohm.menu.arena" : "ohm.prologo.capitulo.sub");
        int a = (int) (110 * Mth.clamp(t / 1.5f, 0f, 1f));
        if (a > 8) {
            g.drawString(mc.font, sub, (w - mc.font.width(sub)) / 2, cy + 18, (a << 24) | 0xF5E6C3, false);
        }
        g.pose().popPose();
        if (mode == Mode.ARENA) return; // ninguém viaja para a Arena
        // Rodas e cascos ao longe desde o clique.
        long now = System.currentTimeMillis();
        if (now - lastWheel > 640) {
            lastWheel = now;
            mc.getSoundManager().play(SimpleSoundInstance.forUI(
                    (now / 640) % 3 == 0 ? com.ohm.registry.OhmSounds.HOOVES.get() : com.ohm.registry.OhmSounds.WAGON_WHEELS.get(), 0.55f + (float) Math.random() * 0.1f, 0.18f));
        }
    }

    /** Falha da prontidão: nunca prender o jogador no preto. */
    public static final class JourneyFailScreen extends Screen {
        JourneyFailScreen() {
            super(Component.translatable("ohm.campanha.falha"));
        }

        @Override
        protected void init() {
            int w = 160;
            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                    Component.translatable("ohm.campanha.tentar"), b -> {
                        retry();
                        onClose();
                    }).bounds(width / 2 - w / 2, height / 2 + 6, w, 20).build());
            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                    Component.translatable("ohm.campanha.voltar"), b -> {
                        end();
                        Minecraft mc = Minecraft.getInstance();
                        if (mc.level != null) {
                            mc.level.disconnect();
                        }
                        mc.disconnect();
                        mc.setScreen(new OhmTitleScreen());
                    }).bounds(width / 2 - w / 2, height / 2 + 30, w, 20).build());
        }

        @Override
        public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
            g.fill(0, 0, width, height, 0xFF000000);
        }

        @Override
        public void render(GuiGraphics g, int mx, int my, float pt) {
            super.render(g, mx, my, pt);
            g.drawCenteredString(font, title, width / 2, height / 2 - 24, 0xFFF5E6C3);
            g.drawCenteredString(font, Component.translatable("ohm.campanha.falha.sub"), width / 2, height / 2 - 12, 0xFFA89C84);
        }

        @Override
        public boolean shouldCloseOnEsc() {
            return false;
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
