package com.ohm.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.ohm.OhmMod;
import com.ohm.combat.Arms;
import com.ohm.combat.Powers;
import com.ohm.net.Payloads;
import com.ohm.progress.Elar;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Teclas da Manifestação (0.10.4): 1 a 3 para as técnicas, 4 para a suprema e, desde a 0.10.7, uma segunda página de 1 a 3 com a tecla
 * {@link #PAGE} apertada (ou alternada, em config/ohm-controles.txt). Todas remapeáveis. Só existem enquanto há habilidade para usar, com arma da campanha na mão e
 * sem tela, conversa ou cena; fora disso os números continuam sendo da barra de itens.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class AethrKeys {
    public static final KeyMapping[] KEYS = {key("ohm.tecla.manifesta1", GLFW.GLFW_KEY_1), key("ohm.tecla.manifesta2", GLFW.GLFW_KEY_2), key("ohm.tecla.manifesta3", GLFW.GLFW_KEY_3), key("ohm.tecla.manifesta4", GLFW.GLFW_KEY_4)};

    public static final KeyMapping PAGE = key("ohm.tecla.pagina", GLFW.GLFW_KEY_X);
    private static boolean flipped;

    private static KeyMapping key(String id, int k) { return new KeyMapping(id, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, k, "ohm.tecla.categoria"); }

    private static Powers.Power power = Powers.Power.NENHUMA;
    private static float reserve;
    private static int form;
    private static boolean memory;
    private static int[] cool = new int[Elar.SLOTS], open = new int[Elar.SLOTS], slots = none();
    private static int surge, echo, setup;
    private static int heavy, at, wait;
    private static boolean turning;

    private AethrKeys() {}

    /** Mensagem "poder" do servidor: só ela diz qual Manifestação vale. */
    public static void receive(CompoundTag t) {
        Minecraft mc = Minecraft.getInstance();
        Powers.Power was = power;
        power = Powers.Power.byId(t.getInt("poder"));
        reserve = t.getFloat("reserva");
        form = t.getInt("forma");
        memory = t.getBoolean("memoria");
        if (was != power && mc.screen instanceof com.ohm.client.yard.YardScreen y) y.refresh();
        at = mc.player == null ? 0 : mc.player.tickCount;
        cool = four(t.getIntArray("cool"));
        open = four(t.getIntArray("open"));
        int[] k = t.getIntArray("teclas");
        slots = k.length == Elar.SLOTS ? k : none();
        setup = t.getInt("config");
        surge = t.getInt("impeto");
        echo = t.getInt("eco");
        heavy = t.getInt("heavy");
        wait = t.getInt("espera");
        turning = t.getBoolean("curva");
        if (mc.screen instanceof com.ohm.client.yard.TrailScreen y) y.refresh();
        if (mc.screen instanceof com.ohm.client.yard.AtlasScreen y) y.refresh();
    }

    private static int[] four(int[] v) { return v.length == Elar.SLOTS ? v : new int[Elar.SLOTS]; }
    private static int[] none() { int[] a = new int[Elar.SLOTS]; java.util.Arrays.fill(a, -1); return a; }

    /** Segunda página à vista agora. */
    public static boolean page() { return Controls.pageToggle() ? flipped : PAGE.isDown(); }
    /** Posição ({@link Elar#slots}) que a tecla {@code i} (0 a 3) usa nesta página. */
    public static int place(int i, boolean second) { return i == Elar.CROWN_SLOT || !second ? i : Elar.CROWN_SLOT + 1 + i; }
    /** Nome da combinação de uma posição: "1", "4" ou "X + 1". */
    public static net.minecraft.network.chat.Component label(int slot) {
        return slot <= Elar.CROWN_SLOT ? KEYS[slot].getTranslatedKeyMessage() : PAGE.getTranslatedKeyMessage().copy().append(" + ").append(KEYS[slot - Elar.CROWN_SLOT - 1].getTranslatedKeyMessage());
    }
    /** Configuração em uso (0 a 2). */
    public static int setup() { return setup; }

    public static boolean on() { return power != Powers.Power.NENHUMA; }
    public static Powers.Power power() { return power; }
    /** Reserva própria das habilidades (0 a {@link Powers#RESERVE}). */
    public static float reserve() { return reserve; }
    /** Habilidade em cada posição (−1: vazia), na ordem de {@link Elar#slots}. */
    public static int slot(int i) { return slots[i]; }
    public static int[] slots() { return slots.clone(); }
    /** Ímpeto, 0 a 100. */
    public static int surge() { return surge; }
    /** Parceiro de treino: 0 nenhum, 1 a 3 o poder dele, 4 o trio. */
    public static int echo() { return echo; }
    /** Nhar: 0 sem forma, 1 Predador, 2 Carapaça. */
    public static int form() { return form; }
    /** Nhar: há um impacto guardado para a Memória da Pele. */
    public static boolean memory() { return memory; }
    private static float since(float pt) { Minecraft mc = Minecraft.getInstance(); return mc.player == null ? 0 : mc.player.tickCount + pt - at; }
    /** Ticks de recarga e da janela da segunda ordem que ainda faltam. */
    public static float cool(int k, float pt) { return Math.max(0, cool[k] - since(pt)); }
    public static float open(int k, float pt) { return Math.max(0, open[k] - since(pt)); }
    /** Ticks até a reserva voltar a encher. */
    public static float wait(float pt) { return Math.max(0, wait - since(pt)); }
    /** Uma flecha no ar vai dobrar sozinha no vértice escolhido. */
    public static boolean turning() { return turning; }
    public static float heavy(float pt) { return Math.max(0, heavy - since(pt)); }

    /** As teclas são da Manifestação agora? */
    public static boolean live() {
        Minecraft mc = Minecraft.getInstance();
        return on() && mc.player != null && mc.screen == null && ClientState.inCampaign() && !com.ohm.client.cinema.Cinema.active() && !InputGate.locked() && Arms.of(mc.player.getMainHandItem()) != null;
    }

    // Antes de o jogo ler a barra de itens: o mesmo número não troca de arma e usa a habilidade.
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void tick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        boolean live = live();
        while (PAGE.consumeClick()) if (live && Controls.pageToggle()) flipped = !flipped;
        for (int i = 0; i < KEYS.length; i++) {
            boolean tap = false;
            while (KEYS[i].consumeClick()) tap = true;
            if (!live) continue;
            for (KeyMapping h : mc.options.keyHotbarSlots) if (h.getKey().equals(KEYS[i].getKey())) while (h.consumeClick()) { /* a barra não responde a esta tecla */ }
            if (!tap) continue;
            int side = mc.options.keyLeft.isDown() == mc.options.keyRight.isDown() ? 0 : mc.options.keyLeft.isDown() ? 1 : 2;
            SpellAim.now(mc);
            PacketDistributor.sendToServer(new Payloads.Action("aethr", place(i, page()) + 1 | side << 3));
        }
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { power = Powers.Power.NENHUMA; reserve = 0; form = 0; memory = false; cool = new int[Elar.SLOTS]; open = new int[Elar.SLOTS]; slots = none(); flipped = false; surge = echo = 0; heavy = wait = 0; turning = false; }
}
