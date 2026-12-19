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

    /** Ensina o Rolamento (uma vez por jogador; o próprio Epic Fight ignora repetições). */
    public static boolean teachRoll(ServerPlayer sp) {
        if (!Compat.epicFight()) return false;
        try {
            var src = sp.server.createCommandSourceStack().withSuppressedOutput().withPermission(4);
            sp.server.getCommands().performPrefixedCommand(src,
                    "epicfight skill add " + sp.getGameProfile().getName() + " dodge epicfight:roll");
            return true;
        } catch (Throwable t) {
            OhmMod.LOGGER.warn("[OHM] não foi possível ensinar o rolamento do Epic Fight: {}", t.toString());
            return false;
        }
    }
}
