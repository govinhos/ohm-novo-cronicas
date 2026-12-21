package com.ohm.compat;

import com.ohm.OhmMod;
import net.minecraft.server.level.ServerPlayer;

/**
 * Lado servidor do Epic Fight (doc 009), sem dependência de compilação: o OHM só usa o comando do próprio
 * Epic Fight para pôr o Rolamento no espaço de esquiva antes da primeira luta. Estamina, invulnerabilidade,
 * tecla e animação continuam sendo do Epic Fight (nada duplicado). Se o comando mudar de forma numa versão
 * futura, a falha fica no log e o jogo segue sem rolamento ensinado.
 */
public final class EpicFightServer {
    private EpicFightServer() {}

    /**
     * O espaço "dodge" do Epic Fight tem habilidade? Leitura por reflexão (EpicFightCapabilities → patch →
     * SkillCapability → container do slot DODGE → getSkill). Qualquer falha conta como "não".
     */
    public static boolean hasDodge(ServerPlayer sp) {
        try {
            Class<?> caps = Class.forName("yesman.epicfight.world.capabilities.EpicFightCapabilities");
            Object patch = null;
            for (java.lang.reflect.Method m : caps.getMethods()) {
                if (m.getName().equals("getEntityPatch") && m.getParameterCount() == 2) {
                    patch = m.invoke(null, sp, Class.forName("yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch"));
                    break;
                }
            }
            if (patch instanceof java.util.Optional<?> o) patch = o.orElse(null);
            if (patch == null) return false;
            Object cap = patch.getClass().getMethod("getSkillCapability").invoke(patch);
            Class<?> slots = Class.forName("yesman.epicfight.skill.SkillSlots");
            Object dodge = slots.getField("DODGE").get(null);
            Object container = null;
            for (java.lang.reflect.Method m : cap.getClass().getMethods()) {
                if (m.getName().equals("getSkillContainerFor") && m.getParameterCount() == 1 && m.getParameterTypes()[0].isInstance(dodge)) {
                    container = m.invoke(cap, dodge);
                    break;
                }
            }
            if (container == null) return false;
            return container.getClass().getMethod("getSkill").invoke(container) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Ensina o Rolamento (uma vez por jogador; o próprio Epic Fight ignora repetições). */
    public static boolean teachRoll(ServerPlayer sp) {
        if (!Compat.epicFight()) return false;
        try {
            var src = sp.server.createCommandSourceStack().withSuppressedOutput().withPermission(4);
            if (hasDodge(sp)) return true; // já tem esquiva equipada (save antigo ou escolha do jogador)
            sp.server.getCommands().performPrefixedCommand(src,
                    "epicfight skill add " + sp.getGameProfile().getName() + " dodge epicfight:roll");
            // 0.6.4 (doc 010 §1): só confirma se o espaço de esquiva tem mesmo uma habilidade.
            boolean ok = hasDodge(sp);
            if (!ok) OhmMod.LOGGER.warn("[OHM] o Epic Fight não equipou o rolamento; a dica ensina o passo lateral");
            return ok;
        } catch (Throwable t) {
            OhmMod.LOGGER.warn("[OHM] não foi possível ensinar o rolamento do Epic Fight: {}", t.toString());
            return false;
        }
    }
}
