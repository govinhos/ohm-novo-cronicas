package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.entity.Devorador;
import com.ohm.entity.Rastejante;
import com.ohm.net.Payloads;
import com.ohm.registry.OhmAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 0.7.2 (doc 017): pausa de lição. No primeiro golpe azul, no primeiro vermelho e (0.8.0) no primeiro âmbar que podem alcançar o jogador, o
 * encontro para antes da janela de reação, o cartão explica e, só depois de confirmar, o atacante refaz o preparo do
 * começo. Uma vez por cor e por personagem (bits no anexo TUTORIAL, que sobrevive à morte e à reconexão).
 *
 * <p>Sozinho, a tela do cartão pausa o jogo inteiro. Em mundo compartilhado, para só o encontro deste jogador: os
 * atacantes perto dele ficam presos e nem ele nem eles recebem dano; o resto do mundo continua.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Lesson {
    public static final int BLUE_SEEN = 1 << 19, RED_SEEN = 1 << 20, AMBER_SEEN = 1 << 22;
    private static final int TIMEOUT = 20 * 180;
    private static final double AROUND = 24;

    /** Assunto do cartão: aparar, sair da linha, abrigar-se. */
    public enum Topic {
        AZUL(BLUE_SEEN), VERMELHO(RED_SEEN), AMBAR(AMBER_SEEN);
        public final int bit;
        Topic(int bit) { this.bit = bit; }
        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    /** Quem ataca com sinal sabe recomeçar o preparo e dizer há quantos ticks o anunciou. */
    public interface Attacker {
        void restartWindup();
        /** Ticks desde o começo do preparo do golpe atual (no servidor). */
        int sinceWindup();
    }

    private record Open(Topic topic, UUID attacker, int since) {}

    private static final Map<UUID, Open> open = new HashMap<>();

    private Lesson() {}

    public static boolean seen(ServerPlayer sp, Topic topic) {
        return (sp.getData(OhmAttachments.TUTORIAL.get()) & topic.bit) != 0;
    }

    /** Começa a lição se esta cor ainda não foi vista. Devolve true se o encontro parou. */
    public static boolean begin(ServerPlayer sp, LivingEntity attacker, Topic topic) {
        if (seen(sp, topic) || open.containsKey(sp.getUUID()) || !sp.isAlive() || sp.isSpectator() || sp.isCreative()) return false;
        open.put(sp.getUUID(), new Open(topic, attacker.getUUID(), sp.server.getTickCount()));
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine("licao:" + topic.id()));
        return true;
    }

    /** O jogador confirmou (e já soltou a tecla): grava a cor e o atacante recomeça com o sinal inteiro. */
    public static void confirm(ServerPlayer sp) {
        Open o = open.remove(sp.getUUID());
        if (o == null) return;
        sp.setData(OhmAttachments.TUTORIAL.get(), sp.getData(OhmAttachments.TUTORIAL.get()) | o.topic.bit);
        Journey.sync(sp);
        if (sp.serverLevel().getEntity(o.attacker) instanceof Attacker a) a.restartWindup();
    }

    /** Este atacante está parado por uma lição em aberto? */
    public static boolean holds(LivingEntity e) {
        if (open.isEmpty() || !(e.level() instanceof net.minecraft.server.level.ServerLevel lvl)) return false;
        for (var it = open.entrySet().iterator(); it.hasNext(); ) {
            var en = it.next();
            ServerPlayer sp = lvl.getServer().getPlayerList().getPlayer(en.getKey());
            // Sem resposta (tela perdida, morte): solta sem dar por aprendido; o próximo golpe ensina de novo.
            if (sp == null || !sp.isAlive() || lvl.getServer().getTickCount() - en.getValue().since > TIMEOUT) { it.remove(); continue; }
            if (en.getValue().attacker.equals(e.getUUID())) return true;
            if (sp.level() == lvl && (e instanceof Rastejante || e instanceof Devorador) && e.distanceTo(sp) < AROUND) return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void damage(LivingIncomingDamageEvent event) {
        if (open.isEmpty() || event.getEntity().level().isClientSide) return;
        if (event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (event.getEntity() instanceof ServerPlayer sp ? open.containsKey(sp.getUUID())
                : event.getEntity() instanceof Attacker && holds(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        open.remove(event.getEntity().getUUID()); // não confirmou: volta a ensinar na próxima vez
    }
}
