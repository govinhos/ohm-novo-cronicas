package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.creature.Rank;
import com.ohm.net.Payloads;
import com.ohm.registry.OhmSounds;
import com.ohm.yard.Lab;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 0.10.51 (orientação 069): a vida que passou pela guarda ainda se retoma. Quem defendia e mesmo assim se feriu tem um tempo curto para bater de volta e
 * recuperar parte dela; levar um golpe de peito aberto a perde. Só na Arena com o estilo novo.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Regain {
    /** Parte do dano que se pode retomar, ticks em que ela espera inteira e ticks em que se esvai. O cliente faz a mesma conta. */
    private static final float PART = 0.7f;
    public static final int WAIT = 70, FADE = 60;
    /** Cada acerto devolve esta parte do que havia no começo; o respiro impede que um golpe de vários cortes valha por vários. */
    private static final float BITE = 0.34f;
    private static final int REST = 4;

    private static final class State { float pool, whole; int at, guarded = -1, bit = -100; }
    private static final Map<UUID, State> states = new HashMap<>();

    private Regain() {}

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }

    /** O que ainda resta, passados {@code age} ticks. */
    public static float left(float pool, float age) { return age <= WAIT ? pool : Math.max(0, pool * (1 - (age - WAIT) / FADE)); }

    /** O contato deste tick encontrou a guarda erguida, e parte dele vai passar. */
    static void guarded(ServerPlayer sp) { if (Lab.sample(sp)) states.computeIfAbsent(sp.getUUID(), k -> new State()).guarded = now(sp); }

    @SubscribeEvent
    public static void hurt(LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0) return;
        if (event.getEntity() instanceof ServerPlayer sp) {
            State s = states.get(sp.getUUID());
            if (s == null || event.getSource().getEntity() == null) return; // queda, fogo e fome não mexem no que se pode retomar
            if (s.guarded == now(sp)) {
                s.pool = Math.min(left(s.pool, now(sp) - s.at) + event.getNewDamage() * PART, sp.getMaxHealth() - sp.getHealth());
                s.whole = s.pool;
                s.at = now(sp);
                tell(sp, s);
            } else if (s.pool > 0) drop(sp, s);
            return;
        }
        if (event.getSource().getEntity() instanceof ServerPlayer sp && event.getSource().getDirectEntity() == sp && !(event.getEntity() instanceof Player) && Rank.of(event.getEntity()) != Rank.NONE) take(sp, BITE);
    }

    /** A ruptura devolve tudo de uma vez. */
    static void whole(ServerPlayer sp) { take(sp, 1); }

    private static void take(ServerPlayer sp, float part) {
        State s = states.get(sp.getUUID());
        if (s == null || s.pool <= 0 || !sp.isAlive() || part < 1 && now(sp) - s.bit < REST) return;
        float rest = left(s.pool, now(sp) - s.at), back = Math.min(rest, s.whole * part);
        if (back <= 0.05f) { if (rest <= 0.05f) drop(sp, s); return; }
        s.bit = now(sp);
        sp.heal(back);
        s.pool = rest - back;
        if (s.pool <= 0.05f || sp.getHealth() >= sp.getMaxHealth()) s.pool = 0;
        else if (now(sp) - s.at > WAIT) s.at = now(sp) - WAIT; // o que sobrou continua a se esvair daqui, e não recomeça inteiro
        tell(sp, s);
        sp.playNotifySound(OhmSounds.extra("retoma51"), SoundSource.PLAYERS, 0.5f, 0.95f + 0.1f * sp.getRandom().nextFloat());
    }

    private static void drop(ServerPlayer sp, State s) { s.pool = s.whole = 0; tell(sp, s); }

    private static void tell(ServerPlayer sp, State s) { PacketDistributor.sendToPlayer(sp, new Payloads.Cine("retoma:" + s.pool + ":" + Math.min(WAIT, now(sp) - s.at))); }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { states.remove(event.getEntity().getUUID()); }
    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) { if (event.getEntity() instanceof ServerPlayer sp) { State s = states.remove(sp.getUUID()); if (s != null) drop(sp, s); } }
    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { states.clear(); }
}
