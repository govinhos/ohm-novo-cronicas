package com.ohm.combat;

import com.ohm.net.Payloads;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Zera as recargas das técnicas (0.10.5): só o reinício explícito da Arena e o treino sem recargas chegam aqui. */
public final class Fresh {
    private Fresh() {}

    public static void techniques(ServerPlayer sp) {
        boolean any = Gestures.fresh(sp) | Spells.fresh(sp) | Bow.fresh(sp) | Counter.fresh(sp) | Thrust.fresh(sp) | Technique.fresh(sp);
        if (any) PacketDistributor.sendToPlayer(sp, new Payloads.Cine("espera:0"));
    }

    /** Recomeço pedido pelo jogador: técnicas e Manifestação. */
    public static void all(ServerPlayer sp) {
        techniques(sp);
        Manifest.fresh(sp);
    }
}
