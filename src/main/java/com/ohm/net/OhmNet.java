package com.ohm.net;

import com.ohm.campaign.Journey;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class OhmNet {
    private OhmNet() {}

    public static void init(IEventBus bus) {
        bus.addListener(OhmNet::register);
    }

    private static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("11"); // 11 = 0.10.16: a sequência no ar; 9 = 0.9.1: atlas, arena e lição do apoio (cliente e servidor precisam da mesma versão)
        r.playToServer(Payloads.TalkReq.TYPE, Payloads.TalkReq.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) Journey.talkRequest(sp, p.req(), p.entity());
        }));
        r.playToClient(Payloads.TalkAns.TYPE, Payloads.TalkAns.CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> com.ohm.client.hud.Subtitles.talkAnswer(p.req(), p.ok())));
        r.playToServer(Payloads.Action.TYPE, Payloads.Action.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) {
                Journey.onAction(sp, p.action(), p.arg());
            }
        }));
        r.playToServer(Payloads.MarkEdit.TYPE, Payloads.MarkEdit.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) com.ohm.campaign.Atlas.mark(sp, p);
        }));
        r.playToServer(Payloads.SaveProfile.TYPE, Payloads.SaveProfile.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) {
                Journey.onSaveProfile(sp, p.profile());
            }
        }));
        r.playToClient(Payloads.ProfileSync.TYPE, Payloads.ProfileSync.CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> com.ohm.client.ClientState.profile(p.player(), p.profile())));
        r.playToClient(Payloads.Journey.TYPE, Payloads.Journey.CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> com.ohm.client.ClientState.journey(p.data(), p.resonance(), p.potions(), p.tutorial(), p.energy())));
        r.playToClient(Payloads.State.TYPE, Payloads.State.CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> com.ohm.client.ClientGuild.receive(p.kind(), p.tag())));
        r.playToClient(Payloads.Air.TYPE, Payloads.Air.CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> com.ohm.client.Airborne.receive(p)));
        r.playToClient(Payloads.Cine.TYPE, Payloads.Cine.CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> com.ohm.client.cinema.Cinema.play(p.name())));
        r.playToClient(Payloads.Say.TYPE, Payloads.Say.CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> com.ohm.client.hud.Subtitles.say(p.kind(), p.speaker(), p.line())));
        r.playToClient(Payloads.Choice.TYPE, Payloads.Choice.CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> com.ohm.client.hud.Subtitles.menu(p.session(), p.choice(), p.keys())));
        r.playToClient(Payloads.Talk.TYPE, Payloads.Talk.CODEC,
                (p, ctx) -> ctx.enqueueWork(() -> com.ohm.client.hud.Subtitles.talk(p.session(), p.entity())));
    }
}
