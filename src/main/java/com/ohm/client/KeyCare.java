package com.ohm.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.ohm.OhmMod;
import com.ohm.client.hud.Subtitles;
import com.ohm.combat.Powers;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Tecla de colher sem briga (0.10.8, orientação 030 §1). O padrão antigo era Y, que o Epic Fight usa para a roda de emotes. Aqui só a
 * tecla do OHM muda: quem ainda tem Y passa para a primeira livre entre as próximas da mão esquerda, uma única vez. Quem escolheu
 * outra tecla e ela bate com a de outro comando decide na {@link KeyScreen}. Nada além da associação do OHM é tocado.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class KeyCare {
    private static final int OLD = GLFW.GLFW_KEY_Y;
    private static final int[] NEAR = {GLFW.GLFW_KEY_U, GLFW.GLFW_KEY_I, GLFW.GLFW_KEY_O, GLFW.GLFW_KEY_J, GLFW.GLFW_KEY_K, GLFW.GLFW_KEY_L, GLFW.GLFW_KEY_N, GLFW.GLFW_KEY_P};
    private static boolean looked, moved, asked;

    private KeyCare() {}

    /** Comandos de qualquer mod, ou do jogo, que respondem à mesma tecla. */
    public static List<KeyMapping> rivals(InputConstants.Key key) {
        if (key.equals(InputConstants.UNKNOWN)) return List.of();
        return java.util.Arrays.stream(Minecraft.getInstance().options.keyMappings).filter(k -> k != AethrKeys.GATHER && k.getKey().equals(key)).toList();
    }

    /** A primeira tecla que ninguém usa, ou null. */
    public static InputConstants.Key free() {
        for (int k : NEAR) { InputConstants.Key key = InputConstants.Type.KEYSYM.getOrCreate(k); if (rivals(key).isEmpty()) return key; }
        return null;
    }

    public static void set(InputConstants.Key key) {
        AethrKeys.GATHER.setKey(key);
        KeyMapping.resetMapping();
        Minecraft.getInstance().options.save();
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        KeyMapping g = AethrKeys.GATHER;
        if (!looked) { // no primeiro tick todos os mods já registraram as teclas e as opções já foram lidas
            looked = true;
            boolean standard = g.isDefault() || g.getKey().equals(InputConstants.Type.KEYSYM.getOrCreate(OLD));
            if (standard && !Controls.gatherMoved() && !rivals(g.getKey()).isEmpty()) {
                InputConstants.Key to = free();
                if (to != null) {
                    OhmMod.LOGGER.info("[OHM] tecla de colher: {} já é de {}; passou para {}", g.getKey().getName(), rivals(g.getKey()).get(0).getName(), to.getName());
                    set(to);
                    moved = true;
                    Controls.gatherSettled();
                }
            }
        }
        if (AethrKeys.power() != Powers.Power.ORUN || AethrKeys.four() || mc.screen != null || !AethrKeys.live()) return;
        if (moved) { moved = false; mc.player.displayClientMessage(Subtitles.keyed("ohm.tecla.colher.mudou"), false); }
        if (asked) return;
        asked = true;
        if (g.isUnbound() || !rivals(g.getKey()).isEmpty() && !g.getKey().getName().equals(Controls.gatherKept())) mc.setScreen(new KeyScreen());
    }
}
