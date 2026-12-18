package com.ohm.campaign;

import com.ohm.OhmMod;
import com.ohm.net.Payloads;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Uma conversa ativa por jogador, decidida no servidor. Enquanto a sessão está aberta, novos cliques no
 * mesmo NPC ou em outro são descartados (não entram na fila). O cliente confirma o fim uma vez
 * ({@code talk_end} com o id da sessão); só então os marcos de história da conversa são gravados.
 * Morte, desconexão, troca de mundo ou perda do interlocutor encerram a sessão sem gravar nada.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Talk {
    private record Session(int id, int npc, Runnable onEnd) {}

    private static final Map<UUID, Session> open = new HashMap<>();
    /** Quantas vezes cada jogador já conversou: varia as respostas repetidas. */
    private static final Map<UUID, Integer> count = new HashMap<>();
    private static int next = 1;
    /** Alcance único da conversa: além disso, a sessão é cancelada (servidor) e o cliente fecha um pouco antes. */
    public static final int REACH = 24;

    private Talk() {}

    public static boolean busy(ServerPlayer sp) {
        return open.containsKey(sp.getUUID());
    }

    /** Abre a conversa ou devolve false se já existe uma (a tentativa é descartada). */
    public static boolean begin(ServerPlayer sp, Entity npc, Runnable onEnd) {
        if (busy(sp)) return false;
        Session s = new Session(next++, npc.getId(), onEnd);
        open.put(sp.getUUID(), s);
        count.merge(sp.getUUID(), 1, Integer::sum);
        PacketDistributor.sendToPlayer(sp, new Payloads.Talk(s.id, s.npc));
        return true;
    }

    /** Variação estável para falas repetidas (0..n-1), diferente da última vez. */
    public static int variant(ServerPlayer sp, int n) {
        return Math.floorMod(count.getOrDefault(sp.getUUID(), 0), n);
    }

    /** O cliente confirmou a última fala da sessão {@code id}. Pacotes atrasados ou repetidos são ignorados. */
    public static void end(ServerPlayer sp, int id) {
        Session s = open.get(sp.getUUID());
        if (s == null || s.id != id) return;
        open.remove(sp.getUUID());
        if (s.onEnd != null) s.onEnd.run();
    }

    /** O cliente cancelou a sessão {@code id} (alvo perdido, cena pulada): encerra sem gravar marcos. */
    public static void cancel(ServerPlayer sp, int id) {
        Session s = open.get(sp.getUUID());
        if (s != null && s.id == id) open.remove(sp.getUUID());
    }

    /** Encerra sem gravar marcos (perda do alvo, morte, troca de mundo). */
    public static void abort(ServerPlayer sp) {
        Session s = open.remove(sp.getUUID());
        if (s != null) PacketDistributor.sendToPlayer(sp, new Payloads.Talk(s.id, -1));
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 10 != 0) return;
        Session s = open.get(sp.getUUID());
        if (s == null) return;
        Entity e = sp.level().getEntity(s.npc);
        if (e == null || !e.isAlive() || e.distanceTo(sp) > REACH) abort(sp);
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) abort(sp);
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) abort(sp);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        open.remove(event.getEntity().getUUID());
    }
}
