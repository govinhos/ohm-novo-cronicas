package com.ohm.client;

import com.ohm.combat.Arms;
import com.ohm.combat.Strikes;
import com.ohm.combat.Vigor;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/**
 * 0.10.41: a janela do aparo como o servidor a contará no próximo toque. Ele manda a insistência depois de cada toque e de cada
 * aparo, e o tempo em que a guarda não responde (quebrada, ou com a reserva na mão). O anel aos pés e a lição leem só daqui.
 */
public final class ParryClient {
    private static int spam = -1, touchedAt = -1000, closedAt = -1000, closed;

    private ParryClient() {}

    private static int now() { Minecraft mc = Minecraft.getInstance(); return mc.player == null ? 0 : mc.player.tickCount; }

    /** Aviso do servidor: insistência de agora (−1 depois de um aparo) e ticks em que a guarda fica fechada, e há quanto tempo foi o último toque. */
    public static void told(int s, int shut, int since) {
        spam = s;
        touchedAt = now() - since;
        closedAt = now();
        closed = shut;
    }

    public static void forget() { spam = -1; touchedAt = closedAt = -1000; closed = 0; }

    /** Ticks antes do contato em que um toque dado agora apara; 0 enquanto nenhum toque vale. */
    public static int window() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || now() >= closedAt && now() - closedAt < closed) return 0;
        if (com.ohm.compat.Compat.epicFight() && Arms.of(mc.player.getMainHandItem()) == null || com.ohm.client.render.JavelinView.away(mc.player.getId())) return 0;
        boolean near = now() >= touchedAt && now() - touchedAt <= Vigor.SPAM;
        return Strikes.window(Strikes.PARRY, near ? Math.min(3, spam + 1) : 0);
    }

    /** De costas nenhum toque apara; colada no corpo, de qualquer lado. A mesma conta de {@link Strikes}. */
    public static boolean faces(Vec3 from) {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && Strikes.meets(mc.player.position(), mc.player.getLookAngle(), from);
    }
}
