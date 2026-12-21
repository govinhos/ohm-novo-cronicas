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
    private static final class Session {
        final int id, npc;
        Runnable onEnd;
        /** Escolhas abertas nesta sessão (id → quem trata). Cada uma vale uma vez. */
        final Map<Integer, java.util.function.IntConsumer> choices = new HashMap<>();
        final Map<Integer, Integer> optionCount = new HashMap<>();
        /** 0.6.4 (doc 010 §1): ponto estável dos pés durante toda a sessão (null até tocar o chão). */
        net.minecraft.world.phys.Vec3 feet;

        Session(int id, int npc, Runnable onEnd) {
            this.id = id;
            this.npc = npc;
            this.onEnd = onEnd;
        }
    }

    private static final Map<UUID, Session> open = new HashMap<>();
    /** Quantas vezes cada jogador já conversou: varia as respostas repetidas. */
    private static final Map<UUID, Integer> count = new HashMap<>();
    private static int next = 1;
    /** Alcance único da conversa: além disso, a sessão é cancelada (servidor) e o cliente fecha um pouco antes. */
    public static final int REACH = 24;
    /** Abrir uma conversa exige o interlocutor a no máximo esta distância real; o cliente cancela acima de 22. */
    public static final double OPEN_REACH = 20;
    /** Sessão sem interlocutor no mundo (lembrança, voz distante): sem câmera e sem cancelamento por distância. */
    public static final int VOICE_OVER = -2;

    private Talk() {}

    public static boolean busy(ServerPlayer sp) {
        return open.containsKey(sp.getUUID());
    }

    /** Abre a conversa ou devolve false se já existe uma (a tentativa é descartada). */
    public static boolean begin(ServerPlayer sp, Entity npc, Runnable onEnd) {
        if (busy(sp)) return false;
        Session s = new Session(next++, npc == null ? VOICE_OVER : npc.getId(), onEnd);
        if (npc != null) {
            // Para no lugar (sem deslizar do passo ou do pulo) e vira para quem fala.
            sp.setDeltaMovement(0, Math.min(0, sp.getDeltaMovement().y), 0);
            sp.setSprinting(false);
            sp.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, npc.getEyePosition());
            sp.hurtMarked = true;
        }
        if (npc != null && sp.onGround()) s.feet = sp.position();
        open.put(sp.getUUID(), s);
        count.merge(sp.getUUID(), 1, Integer::sum);
        PacketDistributor.sendToPlayer(sp, new Payloads.Talk(s.id, s.npc));
        return true;
    }

    /**
     * Abre uma escolha na conversa atual (0.6.2, doc 008 §4). O cliente mostra as opções depois das falas já
     * enfileiradas; a opção volta como {@code choice:<sessão>:<escolha>} e é validada aqui contra a sessão aberta.
     * Nada é decidido por cancelamento ou recarga: sem resposta válida, a consequência não acontece.
     */
    public static void ask(ServerPlayer sp, int choiceId, java.util.function.IntConsumer onPick, String... optionKeys) {
        Session s = open.get(sp.getUUID());
        if (s == null) return;
        Payloads.Choice pkt = new Payloads.Choice(s.id, choiceId, java.util.List.of(optionKeys));
        if (!pkt.fits()) {
            // Nunca envia um pacote que não cabe no codec (desconectaria). Desfaz a sessão e registra só tipo e tamanho.
            int longest = 0;
            for (String k : optionKeys) longest = Math.max(longest, k == null ? 0 : k.length());
            OhmMod.LOGGER.error("[OHM] escolha {} recusada: {} opções, maior chave {} caracteres", choiceId, optionKeys.length, longest);
            abort(sp);
            return;
        }
        s.choices.put(choiceId, onPick);
        s.optionCount.put(choiceId, optionKeys.length);
        PacketDistributor.sendToPlayer(sp, pkt);
    }

    /** Troca o que acontece ao fim da sessão (a escolha pode mudar a consequência gravada no talk_end). */
    public static void onEnd(ServerPlayer sp, Runnable r) {
        Session s = open.get(sp.getUUID());
        if (s != null) s.onEnd = r;
    }

    /** Resposta do cliente; pacotes de outra sessão, repetidos ou fora do intervalo são ignorados. */
    public static void choice(ServerPlayer sp, int sessionId, int choiceId, int option) {
        Session s = open.get(sp.getUUID());
        if (s == null || s.id != sessionId) return;
        // Valida tudo antes de consumir: pacote fora da faixa não fecha a escolha nem decide nada.
        Integer n = s.optionCount.get(choiceId);
        java.util.function.IntConsumer c = s.choices.get(choiceId);
        if (c == null || n == null || option < 0 || option >= n) return;
        s.choices.remove(choiceId);
        s.optionCount.remove(choiceId);
        c.accept(option);
    }

    /** Variação estável para falas repetidas (0..n-1), diferente da última vez. */
    public static int variant(ServerPlayer sp, int n) {
        return Math.floorMod(count.getOrDefault(sp.getUUID(), 0), n);
    }

    /** O cliente confirmou a última fala da sessão {@code id}. Pacotes atrasados ou repetidos são ignorados. */
    public static void end(ServerPlayer sp, int id) {
        Session s = open.get(sp.getUUID());
        if (s == null || s.id != id) return;
        if (!s.choices.isEmpty()) return; // escolha ainda aberta: o fim só vale depois dela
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
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        Session s = open.get(sp.getUUID());
        if (s == null) return;
        if (s.npc != VOICE_OVER) hold(sp, s);
        if (sp.tickCount % 10 != 0) return;
        if (s.npc == VOICE_OVER) return;
        Entity e = sp.level().getEntity(s.npc);
        if (e == null || !e.isAlive() || e.distanceTo(sp) > REACH) abort(sp);
    }

    /**
     * Pés parados no servidor enquanto a sessão dura: sem avanço horizontal (no ar, a queda continua e o pouso é
     * seguro); no chão, o ponto estável é mantido. Só este jogador; a física dos outros não muda.
     */
    private static void hold(ServerPlayer sp, Session s) {
        // 0.6.6 (doc 013 §1): esquiva em curso não é corrigida nem devolvida; a âncora renasce onde ela terminar.
        if (com.ohm.compat.EpicFightServer.dodging(sp)) { s.feet = null; return; }
        var v = sp.getDeltaMovement();
        if (v.x != 0 || v.z != 0) {
            sp.setDeltaMovement(0, Math.min(v.y, 0), 0);
            sp.hurtMarked = true;
        }
        if (sp.isSprinting()) sp.setSprinting(false);
        if (!sp.onGround()) return;
        if (s.feet == null) { s.feet = sp.position(); return; }
        double dx = sp.getX() - s.feet.x, dz = sp.getZ() - s.feet.z;
        if (dx * dx + dz * dz > 0.04 && Math.abs(sp.getY() - s.feet.y) < 1.5) {
            sp.connection.teleport(s.feet.x, sp.getY(), s.feet.z, sp.getYRot(), sp.getXRot());
        }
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
