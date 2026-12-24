package com.ohm.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.ohm.OhmMod;
import com.ohm.combat.Arms;
import com.ohm.combat.Powers;
import com.ohm.net.Payloads;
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
 * Teclas da Manifestação (0.10.4; as quatro desde a 0.10.6): 1 a 3 para as técnicas escolhidas na árvore e 4 para a suprema, remapeáveis. Só existem enquanto há habilidade para usar, com arma da campanha na mão e
 * sem tela, conversa ou cena; fora disso os números continuam sendo da barra de itens.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class AethrKeys {
    public static final KeyMapping[] KEYS = {key("ohm.tecla.manifesta1", GLFW.GLFW_KEY_1), key("ohm.tecla.manifesta2", GLFW.GLFW_KEY_2), key("ohm.tecla.manifesta3", GLFW.GLFW_KEY_3), key("ohm.tecla.manifesta4", GLFW.GLFW_KEY_4)};

    private static KeyMapping key(String id, int k) { return new KeyMapping(id, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, k, "ohm.tecla.categoria"); }

    private static Powers.Power power = Powers.Power.NENHUMA;
    private static float reserve;
    private static int form;
    private static boolean memory;
    private static int[] cool = new int[4], open = new int[4], slots = {0, 1, 2, -1};
    private static int surge, echo;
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
        slots = k.length == 4 ? k : new int[] {0, 1, 2, -1};
        surge = t.getInt("impeto");
        echo = t.getInt("eco");
        if (mc.screen instanceof com.ohm.client.yard.TrailScreen y) y.refresh();
        heavy = t.getInt("heavy");
        wait = t.getInt("espera");
        turning = t.getBoolean("curva");
    }

    private static int[] four(int[] v) { return v.length == 4 ? v : new int[4]; }

    public static boolean on() { return power != Powers.Power.NENHUMA; }
    public static Powers.Power power() { return power; }
    /** Reserva própria das habilidades (0 a {@link Powers#RESERVE}). */
    public static float reserve() { return reserve; }
    /** Habilidade em cada tecla (−1: vazia); a quarta é a suprema. */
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
        for (int i = 0; i < KEYS.length; i++) {
            boolean tap = false;
            while (KEYS[i].consumeClick()) tap = true;
            if (!live) continue;
            for (KeyMapping h : mc.options.keyHotbarSlots) if (h.getKey().equals(KEYS[i].getKey())) while (h.consumeClick()) { /* a barra não responde a esta tecla */ }
            if (!tap) continue;
            int side = mc.options.keyLeft.isDown() == mc.options.keyRight.isDown() ? 0 : mc.options.keyLeft.isDown() ? 1 : 2;
            SpellAim.now(mc);
            PacketDistributor.sendToServer(new Payloads.Action("aethr", i + 1 | side << 3));
        }
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { power = Powers.Power.NENHUMA; reserve = 0; form = 0; memory = false; cool = new int[4]; open = new int[4]; slots = new int[] {0, 1, 2, -1}; surge = echo = 0; heavy = wait = 0; turning = false; }
}
