package com.ohm.yard;

import com.ohm.OhmMod;
import com.ohm.campaign.Guild;
import com.ohm.campaign.Journey;
import com.ohm.campaign.JourneyData;
import com.ohm.campaign.Layout;
import com.ohm.campaign.WorldFlags;
import com.ohm.combat.Lesson;
import com.ohm.compat.EpicFightServer;
import com.ohm.net.Payloads;
import com.ohm.profile.OhmProfile;
import com.ohm.registry.OhmAttachments;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Set;

/**
 * Mundo da Arena (0.9.6): um save só para testar, aberto pelo menu principal, sem abertura nem criação de personagem. Não
 * tem estrada nem cidade; quem entra vai direto para a sala, e "sair" da sala volta para o meio dela. Nada daqui toca nos
 * mundos da campanha. A sala, os encontros e as medidas são os do {@link Arena} e do {@link Yard}.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class TestWorld {
    /** O que os encontros da Arena supõem de quem já passou pela campanha. */
    private static final int DONE = JourneyData.F_OPENING_SEEN | JourneyData.F_TALKED_TESSA | JourneyData.F_GOT_SWORD | JourneyData.F_CRAWLER_DEFEATED
            | JourneyData.F_BLOCK_DONE | JourneyData.F_BOSS_INTRO | JourneyData.F_BOSS_FIGHT | JourneyData.F_BOSS_DEFEATED | JourneyData.F_CORE_HEARD | JourneyData.F_USED_TECHNIQUE;
    private static final String TRIES = "ohm_arena_tecnicas";

    private TestWorld() {}

    public static boolean is(MinecraftServer s) { return WorldFlags.get(s).arena(); }

    /** Pedido do menu, no mundo recém-criado. Uma jornada já começada nunca vira arena. */
    public static void found(ServerPlayer sp) {
        if (is(sp.server) || !Arena.creator(sp) || Journey.data(sp).stage() != JourneyData.NONE) return;
        WorldFlags.get(sp.server).setArena();
        OhmMod.LOGGER.info("[OHM] mundo da Arena criado");
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount < 20 || sp.tickCount % 10 != 0 || !sp.isAlive() || !is(sp.server)) return;
        if (!Yard.lab(sp)) { // visita sem abertura nem criação: espera o convite (/ohm arena convidar)
            if (Journey.data(sp).stage() == JourneyData.NONE) prepare(sp);
            return;
        }
        if (Yard.in(sp)) { skills(sp); return; }
        // Fora do tick do jogador: a entrada troca de dimensão.
        sp.server.tell(new TickTask(sp.server.getTickCount(), () -> { if (sp.isAlive() && !sp.hasDisconnected() && !Yard.in(sp)) enter(sp); }));
    }

    private static void enter(ServerPlayer sp) {
        ServerLevel lvl = sp.server.getLevel(Layout.ELDHOLLOW);
        if (lvl == null) return;
        prepare(sp);
        sp.teleportTo(lvl, Yard.DOOR_X, Layout.GROUND, 0.5, Set.of(), -90, 0);
        String no = Arena.open(sp);
        if (no != null) OhmMod.LOGGER.warn("[OHM] a Arena não abriu: {}", no);
    }

    static void prepare(ServerPlayer sp) {
        sp.setGameMode(GameType.ADVENTURE);
        sp.server.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(true, sp.server);
        if (!sp.getData(OhmAttachments.PROFILE).confirmed()) {
            OhmProfile p = OhmProfile.DEFAULT.asConfirmed();
            sp.setData(OhmAttachments.PROFILE, p);
            PacketDistributor.sendToAllPlayers(new Payloads.ProfileSync(sp.getUUID(), p));
        }
        int seen = sp.getData(OhmAttachments.TUTORIAL); // cartões já lidos; a tela mostra de novo quando pedirem
        for (Lesson.Topic t : Lesson.Topic.values()) seen |= t.bit;
        sp.setData(OhmAttachments.TUTORIAL, seen);
        Guild.tag(sp).putInt(Guild.Q2, 2); // o Pátio inteiro aberto
        Guild.mark(sp, Guild.LEARNED);
        Guild.sync(sp);
        Journey.set(sp, new JourneyData(JourneyData.END, DONE, JourneyData.VERSION));
        com.ohm.creature.Bestiary.settle(sp);
        Arsenal.stock(sp);
        sp.getPersistentData().putInt(TRIES, 0);
    }

    /** Na campanha a estrada ensina e equipa rolamento e aparo; aqui os espaços vazios do Epic Fight são preenchidos. */
    private static void skills(ServerPlayer sp) {
        int n = sp.getPersistentData().getInt(TRIES);
        if (n >= 6 || sp.tickCount % 40 != 0) return;
        boolean roll = EpicFightServer.dodge(sp) == EpicFightServer.Dodge.EMPTY, guard = EpicFightServer.guard(sp) == EpicFightServer.Guard.EMPTY;
        if (roll) EpicFightServer.equipRoll(sp);
        if (guard) EpicFightServer.equipParry(sp);
        if (roll || guard) sp.getPersistentData().putInt(TRIES, n + 1);
    }
}
