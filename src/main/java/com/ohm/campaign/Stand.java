package com.ohm.campaign;

import com.ohm.OhmMod;
import com.ohm.combat.Gestures;
import com.ohm.entity.Survivor;
import com.ohm.equip.Kit;
import com.ohm.net.Payloads;
import com.ohm.progress.Path;
import com.ohm.registry.OhmEntities;
import com.ohm.yard.Yard;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * A primeira escolha em Havenfall (024, 02-Caminhos): suporte de armas na saída da praça, onde o viajante vê, experimenta e
 * leva um {@link Path}. A mesma tela abre na fogueira e no portão. Nada aqui bloqueia a campanha: adiar vale como resposta,
 * e trocar depois é livre.
 *
 * <pre>caminho: id do último levado ("" = nenhum) · caminho_adiado: preferiu decidir depois</pre>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Stand {
    public static final String PATH = "caminho", LATER = "caminho_adiado";
    private static final String MET = "caminho_fala", GATE = "caminho_portao";
    /** Voltas de 10 ticks que a manhã seguinte espera por quem ainda não foi ao suporte: dois minutos. */
    private static final int PATIENCE = 240;
    private static final int REACH = 8;

    private static final Map<UUID, Integer> waited = new HashMap<>();
    private static final Map<UUID, Survivor> hosts = new HashMap<>();
    private static final Set<UUID> hinted = new HashSet<>();

    private Stand() {}

    public static boolean chosen(CompoundTag guild) { return !guild.getString(PATH).isEmpty(); }
    /** A escolha existe para quem terminou o prólogo. */
    public static boolean unlocked(ServerPlayer sp) { return Journey.data(sp).has(JourneyData.F_CITY_DONE); }

    private static boolean near(ServerPlayer sp) { return sp.level().dimension() == Layout.ELDHOLLOW && sp.distanceToSqr(City.rack()) < REACH * REACH; }
    private static boolean gate(ServerPlayer sp) { return sp.level().dimension() == Layout.ELDHOLLOW && sp.distanceToSqr(Place.PORTAO.at()) < 14 * 14; }

    // ------------------------------------------------------------------ espera em Havenfall (chamado por Guild.tick)
    /** @return a manhã seguinte ainda espera pela escolha */
    static boolean tick(ServerPlayer sp, ServerLevel lvl) {
        CompoundTag t = Guild.tag(sp);
        boolean first = Guild.q1(sp) == 0, open = !chosen(t) && !t.getBoolean(LATER);
        Atlas.tell(sp, Place.SUPORTE);
        if (near(sp)) { if (hinted.add(sp.getUUID())) Journey.say(sp, 1, "", "ohm.dica.suporte"); }
        else if (sp.distanceToSqr(City.rack()) > 24 * 24) hinted.remove(sp.getUUID());
        if (open && !t.getBoolean(GATE) && gate(sp) && sp.getX() < Havenfall.gateX() + 7 && !Rest.inCombat(sp) && offer(sp)) return true;
        if (!first || !open) { dismiss(sp); return false; }
        City.ensure(lvl);
        host(sp, lvl);
        int n = near(sp) ? 0 : waited.getOrDefault(sp.getUUID(), 0) + 1;
        waited.put(sp.getUUID(), n);
        if (n < PATIENCE) return true;
        dismiss(sp); // não foi ao suporte: a história segue, e a escolha continua no mapa
        return false;
    }

    /** Garrick recebe no suporte até a manhã seguinte. Só para este momento: não é salvo com o mundo. */
    private static void host(ServerPlayer sp, ServerLevel lvl) {
        Survivor now = hosts.get(sp.getUUID());
        Vec3 at = City.rack().add(2.6, 0, 0.4);
        if (now != null && now.isAlive() || sp.distanceToSqr(at) > 70 * 70 || !lvl.isPositionEntityTicking(BlockPos.containing(at))) return;
        Survivor s = OhmEntities.SURVIVOR.get().create(lvl);
        if (s == null) return;
        s.setup(Survivor.Role.GARRICK, false);
        s.moveTo(at.x, at.y, at.z, 180, 0);
        s.setYBodyRot(180);
        s.setYHeadRot(180);
        Guild.markBrief(s);
        lvl.addFreshEntity(s);
        hosts.put(sp.getUUID(), s);
    }

    private static void dismiss(ServerPlayer sp) {
        Survivor s = hosts.remove(sp.getUUID());
        if (s != null) s.discard();
    }

    /** No portão, uma vez: quem vai direto para a estrada pode escolher ali mesmo ou deixar para depois. */
    private static boolean offer(ServerPlayer sp) {
        if (!Talk.begin(sp, null, null)) return false;
        Guild.tag(sp).putBoolean(GATE, true);
        Journey.say(sp, 0, "ohm.npc.guarda", "ohm.fala.guarda.caminho");
        Talk.ask(sp, 17, opt -> {
            if (opt == 0) Talk.onEnd(sp, () -> show(sp));
            else later(sp);
        }, "ohm.caminho.op.ver", "ohm.caminho.op.depois");
        return true;
    }

    // ------------------------------------------------------------------ abrir
    /** Clique no Garrick do suporte. */
    static boolean talk(ServerPlayer sp, Survivor who) {
        if (hosts.get(sp.getUUID()) != who && !(Guild.isBrief(who) && near(sp))) return false;
        return greet(sp, who);
    }

    private static boolean greet(ServerPlayer sp, Survivor who) {
        if (!Talk.begin(sp, who, () -> { Guild.tag(sp).putBoolean(MET, true); show(sp); })) return false;
        String g = "ohm.npc.garrick";
        if (Guild.tag(sp).getBoolean(MET)) Journey.say(sp, 0, g, "ohm.fala.garrick.suporte.volta");
        else for (int i = 1; i <= 3; i++) Journey.say(sp, 0, g, "ohm.fala.garrick.suporte." + i);
        return true;
    }

    /** Abre a tela. Quem confere o lugar é cada pedido feito nela. */
    static void show(ServerPlayer sp) { PacketDistributor.sendToPlayer(sp, new Payloads.State("caminho_abrir", new CompoundTag())); }

    @SubscribeEvent
    public static void click(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || event.getHand() != InteractionHand.MAIN_HAND || sp.level().dimension() != Layout.ELDHOLLOW) return;
        if (!City.rackBlock(event.getPos()) || !unlocked(sp) || Yard.in(sp)) return;
        event.setCanceled(true);
        if (Talk.busy(sp) || Guild.q1(sp) == 1) return;
        Survivor host = hosts.get(sp.getUUID());
        if (Guild.tag(sp).getBoolean(MET) || host == null || !host.isAlive() || !greet(sp, host)) show(sp);
    }

    // ------------------------------------------------------------------ pedidos da tela
    private static boolean allowed(ServerPlayer sp) {
        if (!unlocked(sp) || !sp.isAlive() || Talk.busy(sp)) return false;
        if (!near(sp) && !gate(sp) && !Rest.nearFire(sp)) { Journey.say(sp, 1, "", "ohm.caminho.longe"); return false; }
        if (Rest.inCombat(sp)) { Journey.say(sp, 1, "", "ohm.caminho.agora_nao"); return false; }
        return true;
    }

    /** Levar: vale de dentro do treino também, que devolve o viajante ao lugar de onde ele entrou. */
    public static void take(ServerPlayer sp, int index) {
        Path p = Path.at(index);
        if (p == null) return;
        if (Yard.trying(sp)) Yard.leave(sp);
        if (!allowed(sp)) return;
        String no = Kit.choose(sp, p);
        if (no != null) { Journey.say(sp, 1, "", no); return; }
        CompoundTag t = Guild.tag(sp);
        boolean first = !chosen(t);
        t.putString(PATH, p.id());
        t.remove(LATER);
        Guild.sync(sp);
        dismiss(sp);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.8f, 1f);
        Journey.say(sp, 1, "", "ohm.dica.caminho.levou");
        if (first) Journey.say(sp, 1, "", "ohm.dica.caminho.troca");
    }

    public static void trial(ServerPlayer sp, int index) {
        Path p = Path.at(index);
        if (p != null && (Yard.trying(sp) || allowed(sp))) Yard.tryPath(sp, p, false);
    }

    /** Mostra no próprio corpo o gesto da técnica. Não fere, não gasta e não move ninguém. */
    public static void demo(ServerPlayer sp, int index) {
        Path p = Path.at(index);
        if (p != null && !Yard.in(sp) && allowed(sp) && sp.onGround()) Gestures.show(sp, com.ohm.combat.Arms.of(p.sample()));
    }

    public static void later(ServerPlayer sp) {
        if (!unlocked(sp) || chosen(Guild.tag(sp)) || Guild.tag(sp).getBoolean(LATER)) return;
        Guild.tag(sp).putBoolean(LATER, true);
        Guild.sync(sp);
        Journey.say(sp, 1, "", "ohm.dica.caminho.depois");
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        dismiss(sp);
        waited.remove(sp.getUUID());
        hinted.remove(sp.getUUID());
    }
}
