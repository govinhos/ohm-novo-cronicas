package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.net.Payloads;
import com.ohm.registry.OhmAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 0.7.2 (doc 017): pausa de lição. No primeiro golpe azul, no primeiro vermelho e (0.8.0) no primeiro âmbar que podem alcançar o jogador, o
 * encontro para antes da janela de reação, o cartão explica e, só depois de confirmar, o atacante refaz o preparo do
 * começo. Uma vez por cor e por personagem (bits no anexo TUTORIAL, que sobrevive à morte e à reconexão).
 *
 * <p>Sozinho, a tela do cartão pausa o jogo inteiro. Em mundo compartilhado, para só o encontro de quem lê: o atacante
 * e os outros que estão atrás dele ficam presos; quem luta ao lado contra outra criatura não é interrompido.</p>
 *
 * <p>0.9.0: referência permanente (aprovada pelo criador na 0.8.0). Uma espécie nova entra implementando
 * {@link Attacker} e {@link Cue.Source}; nada aqui conhece criatura nenhuma. O Pátio da Lanterna usa a mesma pausa e
 * pode pedir que as cores já vistas sejam mostradas de novo ({@link #replay}).</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Lesson {
    public static final int BLUE_SEEN = 1 << 19, RED_SEEN = 1 << 20, AMBER_SEEN = 1 << 22, SUPPORT_SEEN = 1 << 23;
    private static final int TIMEOUT = 20 * 180;
    /** Em grupo, quem já terminou não espera mais que isto; quem ainda lê continua protegido. */
    private static final int GROUP_HOLD = 20 * 30;
    private static final double AROUND = 24;

    /** Assunto do cartão: aparar, sair da linha, abrigar-se e (0.9.1) responder com a reserva. Só acrescente no fim. */
    public enum Topic {
        AZUL(BLUE_SEEN), VERMELHO(RED_SEEN), AMBAR(AMBER_SEEN), APOIO(SUPPORT_SEEN);
        public final int bit;
        Topic(int bit) { this.bit = bit; }
        public static Topic of(Cue.Kind kind) { return kind == Cue.Kind.BLUE ? AZUL : kind == Cue.Kind.RED || kind == Cue.Kind.RED_SPOT ? VERMELHO : AMBAR; }
        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    /** Quem ataca com sinal sabe recomeçar o preparo e dizer há quantos ticks o anunciou. */
    public interface Attacker {
        void restartWindup();
        /** Ticks desde o começo do preparo do golpe atual (no servidor). */
        int sinceWindup();
        /** Este jogador participa do encontro? Quem luta com o grupo todo (chefes) responde por conta própria. */
        default boolean engages(ServerPlayer sp) {
            return this instanceof Mob m && m.getTarget() == sp;
        }
    }

    private record Open(Topic topic, UUID attacker, int since, boolean shared) {}

    private static final Map<UUID, Open> open = new HashMap<>();
    /** Cores que o Pátio pediu para mostrar outra vez (bits de {@link Topic}); não mexe no que o personagem aprendeu. */
    private static final Map<UUID, Integer> again = new HashMap<>();

    private Lesson() {}

    public static boolean seen(ServerPlayer sp, Topic topic) {
        return (sp.getData(OhmAttachments.TUTORIAL.get()) & topic.bit) != 0 && (again.getOrDefault(sp.getUUID(), 0) & topic.bit) == 0;
    }

    /** Pátio: mostra de novo cada cor no próximo golpe dela ({@code false} cancela o que faltava). */
    public static void replay(ServerPlayer sp, boolean on) { replay(sp, on ? BLUE_SEEN | RED_SEEN | AMBER_SEEN : 0); }

    /** Só estes assuntos (a lição do apoio pede o dela). */
    public static void replay(ServerPlayer sp, int bits) {
        if (bits != 0) again.put(sp.getUUID(), bits);
        else again.remove(sp.getUUID());
    }

    /**
     * Começa a lição se esta cor ainda não foi vista. Devolve true se o encontro parou. Os outros participantes que
     * também não a viram leem na mesma parada, e o golpe só recomeça depois da última resposta.
     */
    public static boolean begin(ServerPlayer sp, LivingEntity attacker, Topic topic) {
        if (!canRead(sp, topic)) return false;
        List<ServerPlayer> readers = new ArrayList<>(List.of(sp));
        boolean shared = false;
        if (attacker instanceof Attacker a && topic != Topic.APOIO) for (ServerPlayer o : sp.serverLevel().players()) {
            if (o == sp || o.distanceTo(attacker) > AROUND || !a.engages(o)) continue;
            shared = true;
            if (canRead(o, topic)) readers.add(o);
        }
        // O apoio é a resposta de quem defendeu: os companheiros não leem, mas o encontro deles também espera pouco.
        if (topic == Topic.APOIO) for (ServerPlayer o : sp.serverLevel().players()) shared |= o != sp && o.distanceTo(attacker) <= AROUND;
        for (ServerPlayer r : readers) {
            open.put(r.getUUID(), new Open(topic, attacker.getUUID(), sp.server.getTickCount(), shared));
            PacketDistributor.sendToPlayer(r, new Payloads.Cine("licao:" + topic.id()));
        }
        return true;
    }

    private static boolean canRead(ServerPlayer sp, Topic topic) {
        return !seen(sp, topic) && !open.containsKey(sp.getUUID()) && sp.isAlive() && !sp.isSpectator() && !sp.isCreative();
    }

    /** O jogador confirmou (e já soltou a tecla): grava a cor; na última resposta o atacante recomeça com o sinal inteiro. */
    public static void confirm(ServerPlayer sp) {
        Open o = open.remove(sp.getUUID());
        if (o == null) return;
        again.computeIfPresent(sp.getUUID(), (k, v) -> v & ~o.topic.bit);
        sp.setData(OhmAttachments.TUTORIAL.get(), sp.getData(OhmAttachments.TUTORIAL.get()) | o.topic.bit);
        Journey.sync(sp);
        if (o.topic == Topic.APOIO) { // o inimigo continua exposto como estava; a janela começa inteira agora
            if (!expired(sp.server.getTickCount(), o)) Support.grant(sp);
            return;
        }
        for (Open other : open.values()) if (other.attacker.equals(o.attacker)) return;
        if (!expired(sp.server.getTickCount(), o) && sp.serverLevel().getEntity(o.attacker) instanceof Attacker a) a.restartWindup();
    }

    /** Passou do tempo que o encontro espera: o golpe já voltou a andar e não deve recomeçar. */
    private static boolean expired(int now, Open o) {
        return now - o.since > (o.shared ? GROUP_HOLD : TIMEOUT);
    }

    /** Este atacante está parado por uma lição em aberto? */
    public static boolean holds(LivingEntity e) {
        if (open.isEmpty() || !(e.level() instanceof net.minecraft.server.level.ServerLevel lvl)) return false;
        for (var it = open.entrySet().iterator(); it.hasNext(); ) {
            var en = it.next();
            ServerPlayer sp = lvl.getServer().getPlayerList().getPlayer(en.getKey());
            // Sem resposta (tela perdida, morte): solta sem dar por aprendido; o próximo golpe ensina de novo.
            if (sp == null || !sp.isAlive() || lvl.getServer().getTickCount() - en.getValue().since > TIMEOUT) { it.remove(); continue; }
            if (expired(lvl.getServer().getTickCount(), en.getValue())) continue;
            if (en.getValue().attacker.equals(e.getUUID())) return true;
            if (sp.level() == lvl && e instanceof Attacker a && e.distanceTo(sp) < AROUND && a.engages(sp)) return true;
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
        again.remove(event.getEntity().getUUID());
        open.remove(event.getEntity().getUUID()); // não confirmou: volta a ensinar na próxima vez
    }
}
