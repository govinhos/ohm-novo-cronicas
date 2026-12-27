package com.ohm.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.ohm.OhmMod;
import com.ohm.client.cinema.Cinema;
import com.ohm.client.hud.Subtitles;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

/**
 * Porteiro único dos comandos (0.6.2, doc 008 §1). Conversa, escolha, cinemática, o intervalo entre duas cenas
 * e a espera pela confirmação do servidor passam todos por aqui.
 *
 * <ul>
 *   <li>No quadro de entrada: corta corrida, avanço, salto pendente e repetição de uso; em solo zera a velocidade
 *       horizontal voluntária; no ar não mexe na queda (gravidade e pouso seguem, sem impulso novo).</li>
 *   <li>Toda tecla física já apertada nesse quadro (pela tecla configurada, também remapeada) fica "presa":
 *       só volta a valer depois de solta. Espaço segurado antes do corte não pula a cena nem avança fala.</li>
 *   <li>Ao devolver o controle, o mesmo vale de novo: quem segurava W durante a fala precisa soltar e apertar.</li>
 * </ul>
 * Não anula empurrão nem movimento dirigido pela cena (só a entrada do jogador é filtrada).
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class InputGate {
    private static final Set<KeyMapping> mustRelease = new HashSet<>();
    private static boolean wasLocked;
    private static int grace;

    private InputGate() {}

    private static KeyMapping[] keys(Minecraft mc) {
        return new KeyMapping[] {mc.options.keyUp, mc.options.keyDown, mc.options.keyLeft, mc.options.keyRight,
                mc.options.keyJump, mc.options.keySprint, mc.options.keyShift, mc.options.keyUse, mc.options.keyAttack,
                Subtitles.ADVANCE};
    }

    /** Comandos do jogador suspensos agora? */
    public static boolean locked() {
        Minecraft mc = Minecraft.getInstance();
        return Cinema.scene() != Cinema.Scene.NONE || Subtitles.lockTarget() >= 0 || Subtitles.inConversation()
                || mc.screen instanceof com.ohm.client.hud.ChoiceScreen || mc.screen instanceof com.ohm.client.hud.LessonScreen || grace > 0;
    }

    /**
     * 0.7.1 (doc 016 P0·1): trava que decide o modo do Epic Fight. Não inclui a espera de um pedido de conversa:
     * o modo só muda quando a conversa abre de fato, nunca pela mera espera.
     */
    public static boolean lockedForMode() {
        Minecraft mc = Minecraft.getInstance();
        // 0.10.41: no golpe final o corpo do jogador atua; fora do modo do Epic Fight nenhuma animação dele aparece e o boneco ficava em pé, parado
        return Cinema.scene() != Cinema.Scene.NONE && !com.ohm.client.cinema.BossStage.felling() || Subtitles.inConversation()
                || mc.screen instanceof com.ohm.client.hud.ChoiceScreen || grace > 0;
    }

    /** Uma cena terminou: segura a entrada alguns ticks (a próxima cena pode chegar do servidor logo depois). */
    public static void sceneEnded() {
        grace = Math.max(grace, 4);
    }

    /** A tecla ainda está presa desde o último corte? */
    public static boolean blocked(KeyMapping k) {
        return mustRelease.contains(k);
    }

    private static boolean physicallyDown(Minecraft mc, KeyMapping k) {
        if (mc.getWindow() == null || k.isUnbound()) return false;
        long win = mc.getWindow().getWindow();
        InputConstants.Key key = k.getKey();
        if (key.getType() == InputConstants.Type.KEYSYM) return InputConstants.isKeyDown(win, key.getValue());
        if (key.getType() == InputConstants.Type.MOUSE) return GLFW.glfwGetMouseButton(win, key.getValue()) == GLFW.GLFW_PRESS;
        return false;
    }

    private static void capture(Minecraft mc) {
        for (KeyMapping k : keys(mc)) {
            if (physicallyDown(mc, k)) mustRelease.add(k);
            k.setDown(false);
            while (k.consumeClick()) { /* descarta cliques acumulados */ }
        }
    }

    // 0.7.1: a segunda espera (20 ticks no clique do NPC) saiu; a única espera é a do pedido em Subtitles.

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void tick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            mustRelease.clear();
            wasLocked = false;
            grace = 0;
            return;
        }
        if (grace > 0 && Cinema.scene() == Cinema.Scene.NONE) grace--;
        boolean lock = locked();
        if (lock && !wasLocked) {
            capture(mc);
            mc.player.setSprinting(false);
        } else if (!lock && wasLocked) {
            capture(mc); // o controle volta: o que estava segurado precisa ser solto antes
        }
        wasLocked = lock;
        if (lock) {
            // Parada total (doc 010 §1): sem passo, corrida, pulo ou deslize de golpe/rolagem; no ar, a queda continua.
            var v = mc.player.getDeltaMovement();
            mc.player.setDeltaMovement(0, Math.min(v.y, 0), 0);
            mc.player.xxa = mc.player.zza = 0;
            mc.player.setJumping(false);
            mc.player.setSprinting(false);
        }
        // Solta as presas que já foram liberadas fisicamente; as outras continuam "não apertadas" neste tick
        // (a repetição de tecla do sistema reapertaria a KeyMapping a cada evento).
        mustRelease.removeIf(k -> !physicallyDown(mc, k));
        for (KeyMapping k : mustRelease) {
            k.setDown(false);
            while (k.consumeClick()) { }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void move(MovementInputUpdateEvent event) {
        var in = event.getInput();
        Minecraft mc = Minecraft.getInstance();
        if (locked()) {
            in.forwardImpulse = 0;
            in.leftImpulse = 0;
            in.up = in.down = in.left = in.right = in.jumping = in.shiftKeyDown = false;
            if (mc.player != null) mc.player.setSprinting(false);
            return;
        }
        if (mustRelease.isEmpty()) return;
        if (blocked(mc.options.keyUp) || blocked(mc.options.keyDown)) { in.forwardImpulse = 0; in.up = in.down = false; }
        if (blocked(mc.options.keyLeft) || blocked(mc.options.keyRight)) { in.leftImpulse = 0; in.left = in.right = false; }
        if (blocked(mc.options.keyJump)) in.jumping = false;
        if (blocked(mc.options.keySprint) && mc.player != null) mc.player.setSprinting(false);
    }
}
