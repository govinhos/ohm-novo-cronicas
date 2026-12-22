package com.ohm.combat;

import com.ohm.campaign.Layout;
import com.ohm.yard.Yard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/**
 * Onde as regras de combate do OHM valem (0.9.1). Um lugar só responde, para o golpe de apoio, o vigor, as técnicas e o
 * Pátio não discordarem. Mundos comuns continuam de fora: neles o OHM não toca no combate de ninguém.
 */
public enum Field {
    NONE, CAMPAIGN, TRAINING;

    public static Field of(ServerPlayer sp) {
        if (!in(sp.level())) return NONE;
        return Yard.in(sp) ? TRAINING : CAMPAIGN;
    }

    public static boolean allowed(ServerPlayer sp) { return in(sp.level()); }

    private static boolean in(Level level) { return level.dimension() == Layout.ELDHOLLOW; }
}
