package com.ohm.client;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.campaign.JourneyData;
import com.ohm.campaign.Layout;
import com.ohm.client.cinema.Cinema;
import com.ohm.client.creation.CreationScreen;
import com.ohm.client.ficha.FichaScreen;
import com.ohm.client.menu.CampaignFlow;
import com.ohm.client.menu.OhmTitleScreen;
import com.ohm.entity.Rastejante;
import com.ohm.entity.Survivor;
import com.ohm.net.Payloads;
import com.ohm.profile.OhmProfile;
import com.ohm.registry.OhmItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Ensaio automático da fatia (só com -Dohm.autotest=true): percorre menu → abertura → criação
 * → viagem → despertar → combate → chefe → salvar/sair/continuar, tirando capturas e
 * registrando tempos e FPS no log com a marca [OHM-TESTE]. Inativo no jogo normal.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class AutoTest {
    private static final boolean ON = Boolean.getBoolean("ohm.autotest");
    private static int phase, wait, global, hits;
    private static final Set<String> shots = new HashSet<>();
    private static long phaseStart = System.currentTimeMillis();
    private static int fpsSum, fpsN;

    private AutoTest() {}

    private static void log(String s, Object... a) {
        OhmMod.LOGGER.info("[OHM-TESTE] " + s, a);
    }

    private static void shot(String name) {
        if (!shots.add(name)) return;
        Minecraft mc = Minecraft.getInstance();
        Screenshot.grab(mc.gameDirectory, "ohm-" + name + ".png", mc.getMainRenderTarget(), c -> { });
        log("captura {} (fps {})", name, mc.getFps());
    }

    private static void next(String why) {
        log("fase {} -> {} ({}) em {} ms", phase, phase + 1, why, System.currentTimeMillis() - phaseStart);
        phase++;
        wait = 0;
        phaseStart = System.currentTimeMillis();
    }

    private static void server(java.util.function.Consumer<ServerPlayer> job) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() == null || mc.player == null) return;
        var id = mc.player.getUUID();
        mc.getSingleplayerServer().execute(() -> {
            ServerPlayer sp = mc.getSingleplayerServer().getPlayerList().getPlayer(id);
            if (sp != null) job.accept(sp);
        });
    }

    private static void look(Minecraft mc, Vec3 at) {
        Vec3 d = at.subtract(mc.player.getEyePosition());
        mc.player.setYRot((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90f);
        mc.player.setXRot((float) -(Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG));
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (!ON) return;
        Minecraft mc = Minecraft.getInstance();
        wait++;
        global++;
        if (mc.level != null && global % 20 == 0) {
            fpsSum += mc.getFps();
            fpsN++;
            if (global % 200 == 0) log("fps médio {} (agora {}) fase {}", fpsSum / Math.max(1, fpsN), mc.getFps(), phase);
        }
        switch (phase) {
            case 0 -> {
                if (mc.screen instanceof OhmTitleScreen && wait > 80) {
                    shot("01-menu");
                    CampaignFlow.newGame(mc.screen);
                    next("novo jogo");
                }
            }
            case 1 -> {
                if (Cinema.scene() == Cinema.Scene.OPENING) {
                    float t = Cinema.time(0);
                    if (t > 90) shot("02-abertura-mata");
                    if (t > 220) shot("03-abertura-rodas");
                    if (t > 360) shot("04-titulo-ceu");
                    if (t > 480) shot("05-cortina");
                }
                if (Cinema.scene() == Cinema.Scene.CREATION && mc.screen instanceof CreationScreen) next("criação aberta");
            }
            case 2 -> {
                if (wait == 50) shot("06-criacao-corpo");
                if (wait == 60) {
                    ClientState.preview = new OhmProfile("Arin", List.of(0, 1, 3, 0, 1, 4, 2, 4, 0, 3, 1, 1, 5, 4, 0, 2, 1, 2), false);
                    Cinema.framing = 1;
                }
                if (wait == 140) shot("07-criacao-rosto-sylvari");
                if (wait == 150) {
                    ClientState.preview = ClientState.preview.with(OhmProfile.RACE, 5).with(OhmProfile.FEATURE, 0).with(OhmProfile.SKIN, 1);
                    Cinema.framing = 2;
                }
                if (wait == 230) shot("08-criacao-perfil-tauren");
                if (wait == 240) {
                    ClientState.preview = ClientState.preview.with(OhmProfile.RACE, 1).with(OhmProfile.SKIN, 2);
                    Cinema.framing = 0;
                }
                if (wait == 320) {
                    shot("09-criacao-final");
                    PacketDistributor.sendToServer(new Payloads.SaveProfile(ClientState.preview.sanitized()));
                    mc.setScreen(null);
                    next("perfil confirmado");
                }
            }
            case 3 -> {
                if (Cinema.scene() == Cinema.Scene.RIDE) {
                    float t = Cinema.time(0);
                    if (t > 60) shot("10-viagem-interior");
                    if (t > 270) shot("11-viagem-exterior");
                    if (t > 420) shot("12-noite-sem-estrelas");
                    if (t > 520) shot("13-sinal-agulha");
                    if (t > 570) shot("14-acidente");
                }
                if (ClientState.journey().stage() == JourneyData.FREE && Cinema.scene() == Cinema.Scene.NONE) next("despertar");
            }
            case 4 -> {
                if (wait == 100) shot("15-despertar");
                if (wait == 110) server(sp -> {
                    sp.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 600, 2, false, false));
                    sp.teleportTo(Layout.TESSA.x - 2.5, Layout.GROUND, Layout.TESSA.z - 1.5);
                    for (Survivor s : sp.serverLevel().getEntitiesOfClass(Survivor.class, sp.getBoundingBox().inflate(8))) {
                        if (s.role() == Survivor.Role.TESSA) Journey.talk(sp, s);
                    }
                });
                if (wait == 130) look(mc, Layout.TESSA.add(0, 1.2, 0));
                if (wait == 150) shot("16-tessa");
                if (wait == 170) server(sp -> sp.getInventory().add(new ItemStack(OhmItems.ESPADA_VIAGEM.get())));
                if (wait == 200) mc.setScreen(new FichaScreen(mc.player));
                if (wait == 230) shot("17-ficha");
                if (wait == 240) {
                    mc.setScreen(null);
                    server(sp -> sp.teleportTo(Layout.PASS_TRIGGER_X + 3, Layout.GROUND, Layout.roadZ(Layout.PASS_TRIGGER_X + 3)));
                }
                if (wait == 300) next("passagem");
            }
            case 5 -> fight(mc);
            case 6 -> {
                if (wait == 20) server(sp -> sp.teleportTo(Layout.CLEARING_X - 6, Layout.GROUND, Layout.roadZ(Layout.CLEARING_X - 6)));
                if (Cinema.scene() == Cinema.Scene.BOSS) {
                    float t = Cinema.time(0);
                    if (t > 60) shot("23-chefe-emerge");
                    if (t > 170) shot("24-chefe-ruge");
                    if (t > 250) shot("25-chefe-titulo");
                }
                if (ClientState.journey().stage() == JourneyData.END && Cinema.scene() == Cinema.Scene.NONE) next("fim da fatia");
                if (wait > 2400) next("tempo esgotado na clareira");
            }
            case 7 -> {
                if (wait == 40) shot("26-fim");
                if (wait == 60) {
                    log("salvar e sair: jornada={}", ClientState.journey());
                    mc.level.disconnect();
                    mc.disconnect(new OhmTitleScreen());
                    next("saiu");
                }
            }
            case 8 -> {
                if (mc.screen instanceof OhmTitleScreen && wait > 60) {
                    String last = CampaignFlow.lastCampaign();
                    log("campanha lembrada: {}", last);
                    shot("27-menu-continuar");
                    if (last != null) CampaignFlow.continueGame(mc.screen, last);
                    next("continuar");
                }
            }
            case 9 -> {
                if (mc.player != null && wait > 200) {
                    log("após continuar: jornada={} pos={} perfil={}", ClientState.journey(), mc.player.position(),
                            ClientState.profileOf(mc.player.getUUID()));
                    shot("28-continuado");
                    next("verificado");
                }
            }
            case 10 -> {
                if (wait > 40) {
                    log("FIM fps médio {}", fpsSum / Math.max(1, fpsN));
                    mc.stop();
                }
            }
            default -> { }
        }
    }

    private static void fight(Minecraft mc) {
        List<Rastejante> rs = mc.level.getEntitiesOfClass(Rastejante.class, mc.player.getBoundingBox().inflate(40));
        if (rs.isEmpty()) {
            if (wait > 60 && ClientState.journey().crawlerResolved()) next("rastejante resolvido (acertos " + hits + ")");
            if (wait > 600) next("rastejante não apareceu");
            return;
        }
        Rastejante r = rs.get(0);
        if (wait == 20) shot("18-rastejante-percebe");
        look(mc, r.position().add(0, 0.6, 0));
        if (r.state() == Rastejante.PREP) {
            shot("19-antecipacao-" + switch (r.attack()) { case 1 -> "mordida"; case 2 -> "investida"; default -> "fratura"; });
        }
        if (r.state() == Rastejante.STUNNED) shot("20-atordoado-membrana");
        if (r.state() == Rastejante.BROKEN) shot("21-postura-quebrada");
        double d = mc.player.distanceTo(r);
        if (d > 2.6) {
            // aproxima-se (teleporte curto: o ensaio verifica o combate, não a navegação)
            Vec3 dir = r.position().subtract(mc.player.position()).normalize();
            if (wait % 10 == 0) {
                Vec3 to = r.position().subtract(dir.scale(2.2));
                server(sp -> sp.teleportTo(to.x, Layout.GROUND, to.z));
            }
        } else if (wait > 40 && mc.player.getAttackStrengthScale(0) >= 0.95f && wait % 4 == 0) {
            mc.gameMode.attack(mc.player, r);
            mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            hits++;
        }
        if (ClientState.resonance() >= 3 && wait % 5 == 0) {
            PacketDistributor.sendToServer(new Payloads.Action("technique", 0));
            shot("22-corte-ressonancia");
        }
        if (wait > 2400) next("tempo esgotado no combate");
    }
}
