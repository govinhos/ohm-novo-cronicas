package com.ohm.campaign;

import com.ohm.OhmMod;
import com.ohm.combat.Arms;
import com.ohm.entity.Morador;
import com.ohm.entity.Survivor;
import com.ohm.mount.Mounts;
import com.ohm.net.Payloads;
import com.ohm.progress.Family;
import com.ohm.progress.Mastery;
import com.ohm.progress.Progress;
import com.ohm.registry.OhmAttachments;
import com.ohm.registry.OhmEntities;

import com.ohm.yard.Yard;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Capítulo da Guilda (0.9.0, doc 019): Q01 "Os nomes da estrada" e Q02 "Sem apagar a chama".
 *
 * <p>O estado é de cada personagem e mora no anexo {@code ohm:guilda}; a cidade ({@link City}) é de todos. Toda etapa é
 * gravada no fim da conversa, então reconectar no meio repete só a fala interrompida, nunca a recompensa.</p>
 *
 * <pre>q1 0 nada · 1 manhã em cena · 2 falar com Serah · 3 registrado · 4 concluída
 * q2 0 nada · 1 prova vencida · 2 concluída       hale: a égua já foi entregue</pre>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Guild {
    public static final String Q1 = "q1", Q2 = "q2", HALE = "hale";
    /** Lição do golpe de apoio: 1 apresentada, 2 dispensada, 4 feita (0.9.1). */
    public static final String SUPPORT = "licao_apoio";
    public static final int SHOWN = 1, SKIPPED = 2, LEARNED = 4;
    private static final String BRIEF = "ohm_breve", WAIT = "ohm_manha";

    /** Figurantes de uma cena, por jogador: saem quando ela acaba, e nunca são salvos. */
    private static final Map<UUID, List<Entity>> extras = new HashMap<>();

    private Guild() {}

    public static CompoundTag tag(ServerPlayer sp) { return sp.getData(OhmAttachments.GUILD); }
    public static int q1(ServerPlayer sp) { return tag(sp).getInt(Q1); }
    public static int q2(ServerPlayer sp) { return tag(sp).getInt(Q2); }

    /** Cópia para o cliente, com o relógio da cidade junto (a luz da manhã sai dele). */
    public static void sync(ServerPlayer sp) {
        CompoundTag t = tag(sp).copy();
        if (sp.server.getLevel(Layout.ELDHOLLOW) instanceof ServerLevel lvl && q1(sp) > 0) t.putLong("origem", City.of(lvl).origin());
        t.putBoolean("criador", com.ohm.yard.Arena.creator(sp));
        if (com.ohm.yard.TestWorld.is(sp.server)) t.putBoolean("arena", true);
        PacketDistributor.sendToPlayer(sp, new Payloads.State("guilda", t));
    }

    private static void step(ServerPlayer sp, String key, int v) {
        tag(sp).putInt(key, v);
        sync(sp);
    }

    // ------------------------------------------------------------------ começo da manhã
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 10 != 3 || sp.level().dimension() != Layout.ELDHOLLOW) return;
        JourneyData d = Journey.data(sp);
        if (!d.has(JourneyData.F_CITY_DONE) || Yard.in(sp) || !Havenfall.contains(sp.getX(), sp.getZ())) return;
        ServerLevel lvl = sp.serverLevel();
        if (q1(sp) != 1 && !Talk.busy(sp) && extras.containsKey(sp.getUUID())) dismiss(sp.getUUID()); // conversa interrompida: o figurante não fica
        boolean arriving = sp.getPersistentData().getInt("ohm_cidade_conversa") > 0;
        if (!arriving && q1(sp) != 1 && !Talk.busy(sp) && sp.isAlive() && Stand.tick(sp, lvl)) return; // 0.10.0: primeiro a escolha do jeito de lutar
        if (q1(sp) == 0) {
            // Depois da apresentação da cidade e da conversa curta; vale também para quem terminou o prólogo na 0.8.0.
            if (arriving || Talk.busy(sp) || !sp.isAlive()) return;
            int t = sp.getPersistentData().getInt(WAIT) + 1;
            sp.getPersistentData().putInt(WAIT, t);
            if (t < 16) return;
            City.ensure(lvl);
            step(sp, Q1, 1);
            morning(sp, lvl);
            return;
        }
        if (sp.tickCount % 100 == 3) { City.ensure(lvl); City.cast(lvl, sp); }
        // Seguir a terceira batida: do outro lado da parede não há nada. Uma vez.
        if (q1(sp) >= 3 && !tag(sp).getBoolean("eco") && !Talk.busy(sp)) {
            City.Hall h = City.hall();
            if (Math.abs(sp.getX() - h.cx()) < 5 && sp.getZ() < h.z0() && sp.getZ() > h.z0() - 5) {
                tag(sp).putBoolean("eco", true);
                Journey.say(sp, 3, "%jogador", "ohm.fala.q01.parede");
            }
        }
    }

    private static void morning(ServerPlayer sp, ServerLevel lvl) {
        Vec3 plaza = Havenfall.plaza();
        Morador child = OhmEntities.MORADOR.get().create(lvl);
        if (child != null) {
            child.setup(Morador.Job.CRIANCA, 41, BlockPos.containing(plaza), 30);
            brief(sp, lvl, child, new Vec3(plaza.x - 24, Layout.GROUND, Havenfall.cz() + 1), -90);
            child.getNavigation().moveTo(plaza.x + 6, Layout.GROUND, plaza.z - 4, 1.7);
        }
        actor(sp, lvl, Survivor.Role.TESSA, plaza.add(4, 0, -6), 60);
        actor(sp, lvl, Survivor.Role.HALE, City.stable().add(-2, 0, 0), 180);
        Entity mare = Mounts.show(lvl);
        if (mare != null) brief(sp, lvl, mare, City.stall(), 180);
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine("manha"));
    }

    private static void actor(ServerPlayer sp, ServerLevel lvl, Survivor.Role role, Vec3 at, float yaw) {
        Survivor s = OhmEntities.SURVIVOR.get().create(lvl);
        if (s == null) return;
        s.setup(role, false);
        if (role == Survivor.Role.GARRICK) { // uma caneca em cada mão: não foi ele quem bateu
            s.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FLOWER_POT));
            s.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.FLOWER_POT));
        }
        brief(sp, lvl, s, at, yaw);
    }

    private static void brief(ServerPlayer sp, ServerLevel lvl, Entity e, Vec3 at, float yaw) {
        e.moveTo(at.x, at.y, at.z, yaw, 0);
        e.setYBodyRot(yaw);
        e.setYHeadRot(yaw);
        markBrief(e);
        lvl.addFreshEntity(e);
        extras.computeIfAbsent(sp.getUUID(), k -> new ArrayList<>()).add(e);
    }

    /** Figurante de um momento: sem sinal sobre a cabeça e fora do save. */
    static void markBrief(Entity e) {
        e.getPersistentData().putBoolean(BRIEF, true);
        if (e instanceof Survivor s) s.brief(true);
    }

    static boolean isBrief(Entity e) { return e.getPersistentData().getBoolean(BRIEF); }

    private static void dismiss(UUID id) {
        List<Entity> l = extras.remove(id);
        if (l != null) l.forEach(Entity::discard);
    }

    /** Fim da cena (completa ou pulada): o controle volta diante da porta azul. */
    public static void morningDone(ServerPlayer sp) {
        if (q1(sp) != 1) return;
        dismiss(sp.getUUID());
        ServerLevel lvl = sp.server.getLevel(Layout.ELDHOLLOW);
        if (lvl == null) return;
        Vec3 at = City.door();
        sp.teleportTo(lvl, at.x, at.y, at.z, Set.of(), 180, 0);
        Rest.chapterReturn(sp, BlockPos.containing(at), 180);
        step(sp, Q1, 2);
        City.cast(lvl, sp);
        Journey.say(sp, 1, "", "ohm.dica.guia"); // o livro ao lado do objetivo
    }

    // ------------------------------------------------------------------ conversas (chamado por Journey.talk)
    /** Quem é da cidade responde aqui a partir da manhã seguinte. Devolve null se a conversa não é deste capítulo. */
    static Boolean talk(ServerPlayer sp, Survivor who) {
        if (who.role() == Survivor.Role.GARRICK && isBrief(who) && q1(sp) == 0) return Stand.talk(sp, who);
        if (q1(sp) < 2) return who.role() == Survivor.Role.SERAH || who.role() == Survivor.Role.GARRICK ? Boolean.FALSE : null;
        if (isBrief(who)) return false;
        return switch (who.role()) {
            case SERAH -> q1(sp) == 2 ? register(sp, who) : serah(sp, who);
            case GARRICK -> garrick(sp, who);
            case HALE -> who.getPersistentData().getBoolean(City.CAST) ? hale(sp, who) : null;
            case TESSA -> who.getPersistentData().getBoolean(City.CAST) ? lines(sp, who, null, "ohm.fala.tessa.guilda." + (1 + Talk.variant(sp, 2))) : null;
            case FERIDO -> who.getPersistentData().getBoolean(City.CAST) ? lines(sp, who, null, "ohm.fala.ferido.guilda." + (1 + Talk.variant(sp, 2))) : null;
            default -> null;
        };
    }

    /** Fala simples: linhas começadas por "%" são do jogador, por "@" marcadores. */
    private static boolean lines(ServerPlayer sp, Survivor who, Runnable end, String... keys) {
        if (!Talk.begin(sp, who, end)) return false;
        say(sp, "ohm.npc." + who.role().id, keys);
        return true;
    }

    private static void say(ServerPlayer sp, String speaker, String... keys) {
        for (String k : keys) {
            if (k.startsWith("@")) Journey.say(sp, 0, "", k);
            else if (k.startsWith("%")) Journey.say(sp, 0, "%jogador", k.substring(1));
            else Journey.say(sp, 0, speaker, k);
        }
    }

    /** Q01: o registro. A decisão sobre o passageiro preso muda quem responde e o que fica na sala. */
    private static boolean register(ServerPlayer sp, Survivor serah) {
        JourneyData d = Journey.data(sp);
        String s = "ohm.npc.serah";
        if (!Talk.begin(sp, serah, () -> registered(sp))) return false;
        say(sp, s, "ohm.fala.serah.caravana", "%ohm.fala.serah.caravana.j", "ohm.fala.serah.tremores");
        if (d.has(JourneyData.F_RESCUED)) {
            say(sp, "ohm.npc.ferido", "ohm.fala.q01.resgate.1");
            say(sp, s, "ohm.fala.q01.resgate.2");
            knocks(sp);
        } else if (d.has(JourneyData.F_WRECK_MARKED)) {
            say(sp, "ohm.npc.patrulheira", "ohm.fala.q01.marca.1");
            say(sp, s, "ohm.fala.q01.marca.2");
            knocks(sp);
        } else {
            say(sp, s, "ohm.fala.q01.mapa.1", "ohm.fala.q01.mapa.2");
            Talk.ask(sp, 11, opt -> {
                say(sp, s, opt == 0 ? "ohm.fala.q01.mapa.curva" : "ohm.fala.q01.mapa.roda");
                say(sp, "ohm.npc.guarda", "ohm.fala.q01.mapa.maca");
                knocks(sp);
            }, "ohm.fala.q01.op.curva", "ohm.fala.q01.op.roda");
        }
        return true;
    }

    private static void knocks(ServerPlayer sp) {
        ServerLevel lvl = sp.serverLevel();
        actor(sp, lvl, Survivor.Role.GARRICK, new Vec3(City.hall().cx() + 0.5, City.hall().base() + 1, City.hall().z1() - 0.5), 180);
        say(sp, "ohm.npc.serah", "@vidro", "@pausa:14", "@vidro", "@pausa:26", "@terceira", "@pausa:20",
                "ohm.fala.serah.martelo", "@pausa:16", "ohm.fala.serah.canecas",
                "ohm.fala.serah.patrulha", "%ohm.fala.serah.patrulha.j", "ohm.fala.serah.hale", "ohm.fala.serah.garrick");
    }

    private static void registered(ServerPlayer sp) {
        dismiss(sp.getUUID());
        if (q1(sp) != 2) return;
        City.consequence(sp.serverLevel(), Journey.data(sp));
        step(sp, Q1, 3);
        Atlas.tell(sp, Place.GUILDA, Place.ESTABULO, Place.PATIO); // ela disse onde ficam: o mapa mostra
        Progress.milestone(sp, "registro", 20);
        City.cast(sp.serverLevel(), sp);
    }

    private static boolean serah(ServerPlayer sp, Survivor who) {
        JourneyData d = Journey.data(sp);
        String about = d.has(JourneyData.F_RESCUED) ? "resgate" : d.has(JourneyData.F_WRECK_MARKED) ? "marca" : "maca";
        if (q1(sp) == 3) return lines(sp, who, null, tag(sp).getBoolean(HALE) ? "ohm.fala.serah.espera.garrick" : "ohm.fala.serah.espera");
        if (!lines(sp, who, null, Talk.variant(sp, 2) == 0 ? "ohm.fala.serah.depois." + about : "ohm.fala.serah.estrada")) return false;
        Talk.ask(sp, 12, opt -> {
            if (opt == 0) say(sp, "ohm.npc.serah", "%ohm.pergunta.serah.batida", "ohm.fala.serah.batida");
            else if (opt == 1) say(sp, "ohm.npc.serah", "%ohm.pergunta.serah.merrow", "ohm.fala.serah.merrow");
        }, "ohm.pergunta.serah.batida", "ohm.pergunta.serah.merrow", "ohm.escolha.sair");
        return true;
    }

    private static boolean hale(ServerPlayer sp, Survivor who) {
        if (q1(sp) < 3) return lines(sp, who, null, "ohm.fala.hale.registro");
        if (!tag(sp).getBoolean(HALE)) {
            return lines(sp, who, () -> {
                if (tag(sp).getBoolean(HALE)) return;
                tag(sp).putBoolean(HALE, true);
                Mounts.grant(sp);
                sync(sp);
                Progress.milestone(sp, "bruma", 10);
                Journey.say(sp, 1, "", "ohm.dica.bruma");
            }, "ohm.fala.hale.egua.1", "%ohm.fala.hale.egua.j", "ohm.fala.hale.egua.2", "ohm.fala.hale.egua.3", "ohm.fala.hale.egua.4",
                    q1(sp) == 3 ? "ohm.fala.hale.garrick" : "ohm.fala.hale.estrada");
        }
        if (!lines(sp, who, null, "ohm.fala.hale.estabulo." + (1 + Talk.variant(sp, 2)))) return false;
        Talk.ask(sp, 13, opt -> { if (opt < 3) { Mounts.saddle(sp, opt); say(sp, "ohm.npc.hale", "ohm.fala.hale.manta"); } },
                "ohm.sela.0", "ohm.sela.1", "ohm.sela.2", "ohm.escolha.sair");
        return true;
    }

    private static final String LEATHER = "couro";

    /** Couro da Estrada (0.9.5): uma vez por personagem, junto com o fim da prova. */
    private static void leather(ServerPlayer sp) {
        if (tag(sp).getBoolean(LEATHER)) return;
        tag(sp).putBoolean(LEATHER, true);
        com.ohm.registry.OhmArmor.give(sp, com.ohm.registry.OhmArmor.COURO);
        Journey.say(sp, 1, "", "ohm.dica.couro");
    }

    private static boolean garrick(ServerPlayer sp, Survivor who) {
        String g = "ohm.npc.garrick";
        if (q1(sp) < 3) return lines(sp, who, null, "ohm.fala.garrick.registro");
        if (q1(sp) == 3) {
            // Uma conversa só: ele comenta o que viu nas mãos do viajante, explica o pátio e já oferece a lição e a prova.
            if (!lines(sp, who, () -> met(sp), "ohm.fala.garrick.1", "%ohm.fala.garrick.1j", "ohm.fala.garrick." + read(sp), "ohm.fala.garrick.2", "ohm.fala.garrick.3", "ohm.fala.garrick.4")) return false;
            offer(sp, 0);
            return true;
        }
        if (q2(sp) == 0) {
            if (!lines(sp, who, null, learned(sp) ? "ohm.fala.garrick.prova" : "ohm.fala.garrick.4")) return false;
            offer(sp, 0);
            return true;
        }
        if (q2(sp) == 1) {
            return lines(sp, who, () -> {
                if (q2(sp) != 1) return;
                step(sp, Q2, 2);
                Progress.trial(sp, favourite(sp));
                Progress.milestone(sp, "q02", 50);
                Journey.say(sp, 1, "", "ohm.dica.arvores");
                leather(sp);
            }, "ohm.fala.garrick.fim.1", "%ohm.fala.garrick.fim.j", "ohm.fala.garrick.fim.2", "ohm.fala.garrick.fim.3", "ohm.fala.garrick.couro");
        }
        if (!tag(sp).getBoolean(LEATHER)) return lines(sp, who, () -> leather(sp), "ohm.fala.garrick.couro"); // prova vencida antes da 0.9.5
        Runnable panel = () -> PacketDistributor.sendToPlayer(sp, new Payloads.State("patio_abrir", new CompoundTag()));
        if (tag(sp).getInt(SUPPORT) == 0) { // campanha começada antes da 0.9.1: a lição é oferecida uma vez
            if (!lines(sp, who, null, "ohm.fala.garrick.apoio.oferta")) return false;
            Talk.ask(sp, 16, opt -> {
                if (opt == 0) lesson(sp);
                else { mark(sp, SKIPPED); if (opt == 1) Talk.onEnd(sp, panel); }
            }, "ohm.fala.garrick.op.aprender", "ohm.fala.garrick.op.patio", "ohm.fala.garrick.op.depois");
            return true;
        }
        return lines(sp, who, panel, "ohm.fala.garrick.patio." + (1 + Talk.variant(sp, 3)));
    }

    /** Primeira conversa com Garrick terminada: a Q01 fecha uma vez, seja qual for a opção escolhida. */
    private static void met(ServerPlayer sp) {
        if (q1(sp) != 3) return;
        step(sp, Q1, 4);
        Progress.milestone(sp, "q01", 50);
    }

    /** Aprender, começar a prova, entender o pátio ou voltar depois, sem precisar clicar nele de novo. */
    private static void offer(ServerPlayer sp, int times) {
        String g = "ohm.npc.garrick";
        Talk.ask(sp, 14, opt -> {
            switch (opt) {
                case 0 -> lesson(sp);
                case 1 -> {
                    // O que vence, o que perde e quanto dura, antes de confirmar.
                    boolean brief = basics(sp);
                    say(sp, g, brief ? "ohm.fala.garrick.prova.curta" : Stand.chosen(tag(sp)) ? "ohm.fala.garrick.prova.propria" : "ohm.fala.garrick.prova.longa", "ohm.fala.garrick.prova.2", "ohm.fala.garrick.prova.3");
                    Talk.ask(sp, 15, go -> {
                        if (go == 0) {
                            say(sp, g, "ohm.fala.garrick.prova.vai");
                            Talk.onEnd(sp, () -> { met(sp); Yard.enter(sp, brief ? Yard.Mode.TRIAL_SHORT : Yard.Mode.TRIAL); });
                        } else say(sp, g, "ohm.fala.garrick.prova.depois");
                    }, "ohm.fala.garrick.op.confirmar", "ohm.fala.garrick.op.ainda");
                }
                case 2 -> {
                    say(sp, g, "ohm.fala.garrick.lugar.1", "ohm.fala.garrick.lugar.2");
                    if (times < 3) offer(sp, times + 1);
                }
                default -> say(sp, g, "ohm.fala.garrick.prova.depois");
            }
        }, "ohm.fala.garrick.op.aprender", "ohm.fala.garrick.op.prova", "ohm.fala.garrick.op.lugar", "ohm.fala.garrick.op.depois");
    }

    /** Lição do golpe de apoio: ele explica, o pátio demonstra. Sem reserva, a arma sai do suporte emprestada. */
    private static void lesson(ServerPlayer sp) {
        String g = "ohm.npc.garrick";
        say(sp, g, "ohm.fala.garrick.apoio.1", "ohm.fala.garrick.apoio.2", com.ohm.combat.Support.ready(sp) ? "ohm.fala.garrick.apoio.vai" : "ohm.fala.garrick.apoio.empresta");
        Talk.onEnd(sp, () -> { met(sp); mark(sp, SHOWN); Yard.enter(sp, Yard.Mode.APOIO); });
    }

    public static boolean learned(ServerPlayer sp) { return (tag(sp).getInt(SUPPORT) & LEARNED) != 0; }

    /** Guarda separadamente que a lição foi apresentada, dispensada ou feita. */
    public static void mark(ServerPlayer sp, int bit) {
        int v = tag(sp).getInt(SUPPORT);
        if ((v & bit) == bit) return;
        tag(sp).putInt(SUPPORT, v | bit);
        sync(sp);
    }

    /** O que o viajante demonstrou na estrada (anexo do tutorial): guarda, esquiva ou corte. */
    private static String read(ServerPlayer sp) {
        int t = sp.getData(OhmAttachments.TUTORIAL);
        return (t & Tutorial.PARRY_DEMO) != 0 ? "leu.aparo" : (t & Tutorial.ROLL_DEMO) != 0 ? "leu.esquiva" : "leu.corte";
    }

    public static boolean basics(ServerPlayer sp) {
        int all = Tutorial.CUT_DEMO | Tutorial.ROLL_DEMO | Tutorial.PARRY_DEMO;
        return (sp.getData(OhmAttachments.TUTORIAL) & all) == all;
    }

    private static Family favourite(ServerPlayer sp) {
        Mastery m = Progress.saved(sp);
        Arms.Profile hand = Arms.of(sp.getMainHandItem());
        Family best = hand == null ? Family.ESPADA : hand.family(); // empate: a que está na mão
        for (Family f : Family.values()) if (m.xp(f) > m.xp(best)) best = f;
        return best;
    }

    /** A chama ficou acesa os trinta segundos. O resultado só vira recompensa na conversa com o Garrick. */
    public static void trialDone(ServerPlayer sp) {
        if (q1(sp) == 4 && q2(sp) == 0) step(sp, Q2, 1);
    }

    /** Primeiro golpe de apoio acertado: a página de maestria do guia se abre. */
    public static void supported(ServerPlayer sp) {
        if (tag(sp).getBoolean("apoio")) return;
        tag(sp).putBoolean("apoio", true);
        sync(sp);
    }

    /** Página lida no guia (o ponto dourado some). */
    public static void read(ServerPlayer sp, int page) {
        if (page < 0 || page >= Guide.Page.values().length) return;
        int seen = tag(sp).getInt("lidas");
        if ((seen & 1 << page) != 0) return;
        tag(sp).putInt("lidas", seen | 1 << page);
        sync(sp);
    }

    // ------------------------------------------------------------------ conexão
    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        if (q1(sp) == 1) morningDone(sp); // caiu no meio da cena: ela não se repete
        sync(sp);
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) { dismiss(sp.getUUID()); sync(sp); Progress.sync(sp); }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { dismiss(event.getEntity().getUUID()); }

    /** Um figurante salvo por queda do servidor não volta com o mundo. */
    @SubscribeEvent
    public static void stale(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && !event.getLevel().isClientSide() && isBrief(event.getEntity())) event.setCanceled(true);
    }
}
