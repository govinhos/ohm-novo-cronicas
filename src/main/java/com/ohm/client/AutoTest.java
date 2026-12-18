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
                    if (t > 330) shot("04-banco-condutor");
                    if (t > 480) shot("05-cortina");
                }
                if (Cinema.scene() == Cinema.Scene.CREATION && mc.screen instanceof CreationScreen) next("criação aberta");
            }
            case 2 -> {
                // Primeiro percorre as nove etapas com a escala de interface grande (caso do 1080p
                // com escala 4), usando só o teclado, como um jogador faria.
                if (wait == 10) {
                    mc.options.guiScale().set(3);
                    mc.resizeDisplay();
                }
                if (wait >= 30 && wait < 30 + 6 * 14 && mc.screen instanceof CreationScreen cs) {
                    int k = (wait - 30) / 14, w = (wait - 30) % 14;
                    if (k == 1 && w == 4) { for (int r = 0; r < 11; r++) cs.keyPressed(264, 0, 0); } // desce até as roupas
                    if (w == 10) shot("06-criacao-etapa-" + (k + 1));
                                        if (w == 13 && k < 5) cs.keyPressed(257, 0, 0); // Enter: avança
                }
                if (wait == 30 + 6 * 14) {
                    mc.options.guiScale().set(0);
                    mc.resizeDisplay();
                }
                if (wait < 170) break;
                int wait = AutoTest.wait - 170;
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
                    int raw = Cinema.rawTicks();
                    if (raw < Cinema.INT_LEN) {
                        for (int q = 1; q <= 9; q++) if (raw > 100 + q * 100) shot("10-interior-" + q);
                        if (raw > 100 && seen.add("int-log")) log("interior: conversa começou");
                        if (raw > 150 && seen.add("f5")) {
                            // F5 durante a cena: não pode mudar o enquadramento nem ficar pendente.
                            net.minecraft.client.KeyMapping.click(mc.options.keyTogglePerspective.getKey());
                            net.minecraft.client.KeyMapping.click(mc.options.keyTogglePerspective.getKey());
                        }
                        if (raw > 170 && seen.add("f5-log")) log("F5 apertado 2x na cena: câmera={}", mc.options.getCameraType());
                    } else if (seen.add("ext-log")) log("exterior depois da conversa, tick bruto {}", raw);
                    if (t > 270) shot("11-viagem-exterior");
                    if (t > 420) shot("12-noite-sem-estrelas");
                    if (t > 470) shot("13a-queda-ceu");
                    if (t > 494) shot("13b-queda-agulha");
                    if (t > 506) shot("13c-impacto");
                    if (t > 520) shot("13d-onda-nasce");
                    if (t > 540) shot("13e-animais");
                    if (t > 566) shot("14a-onda-chega");
                    if (t > 581) shot("14b-choque");
                }
                if (ClientState.journey().stage() == JourneyData.FREE && Cinema.scene() == Cinema.Scene.NONE) next("despertar");
            }
            case 4 -> {
                if (wait == 99) log("despertar: câmera={} (esperado terceira pessoa)", mc.options.getCameraType());
                if (wait == 100) shot("15-despertar");
                if (wait == 102) look(mc, net.minecraft.world.phys.Vec3.atCenterOf(Layout.CHEST));
                if (wait == 106) shot("15b-bau-a-vista");
                if (wait == 110) server(sp -> {
                    sp.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 600, 2, false, false));
                    log("hunger no despertar: {}", sp.getFoodData().getFoodLevel());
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
                    server(sp -> sp.teleportTo(134, Layout.GROUND, Layout.roadZ(134)));
                }
                if (wait == 300) next("passagem");
            }
            case 5 -> {
                if (wait == 20) shot("17b-pistas");
                if (wait == 30) server(sp -> sp.teleportTo(150, Layout.GROUND, Layout.roadZ(150)));
                if (wait == 60) look(mc, Layout.road(155, Layout.GROUND).add(0, 1, -9));
                if (wait == 70) shot("18a-fuga");
                if (wait == 100) server(sp -> sp.teleportTo(160, Layout.GROUND, Layout.roadZ(160)));
                if (wait > 130) fight(mc);
            }
            case 6 -> {
                if (wait == 20) server(sp -> sp.teleportTo(Layout.CLEARING_X + 2, Layout.GROUND, Layout.roadZ(Layout.CLEARING_X + 2)));
                if (wait == 140) { look(mc, Layout.TESS_CLEARING.add(0, 1.2, 0)); shot("22a-reencontro-tess"); }
                if (wait == 500) shot("22b-reencontro-batida");
                if (Cinema.scene() == Cinema.Scene.BOSS && seen.add("boss-log")) {
                    log("Devorador entra; fala pendente={}; Devorador presente={}", com.ohm.client.hud.Subtitles.speaking(),
                            !mc.level.getEntitiesOfClass(com.ohm.entity.Devorador.class, mc.player.getBoundingBox().inflate(80)).isEmpty());
                }
                if (Cinema.scene() == Cinema.Scene.BOSS) {
                    float t = Cinema.time(0);
                    if (t > 60) shot("23-chefe-emerge");
                    if (t > 170) shot("24-chefe-ruge");
                    if (t > 262) shot("25-chefe-titulo");
                }
                if (ClientState.journey().has(JourneyData.F_BOSS_FIGHT) && Cinema.scene() == Cinema.Scene.NONE) next("luta começa");
                if (wait > 5000) next("tempo esgotado na clareira");
            }
            case 7 -> bossFight(mc);
            case 8 -> {
                if (wait == 20) server(sp -> sp.teleportTo(Layout.HAVENFALL_X - 18, Layout.GROUND, Layout.roadZ(Layout.HAVENFALL_X - 18)));
                if (wait == 60) shot("31-estrada-havenfall");
                if (wait == 80) server(sp -> sp.teleportTo(Layout.HAVENFALL_X - 6, Layout.GROUND, Layout.roadZ(Layout.HAVENFALL_X - 6)));
                if (Cinema.scene() == Cinema.Scene.CITY) {
                    float t = Cinema.time(0);
                    if (t > 130) shot("32-portao-sem-titulo");
                    if (t > 270) shot("33-rua");
                    if (t > 400) shot("34-telhados");
                    if (t > 500) shot("35-praca");
                    if (t > 630) shot("36-forja");
                    if (t > 740) shot("37-guilda");
                    if (t > 850) shot("38-templo");
                    if (t > 960) shot("39-ceu");
                    if (Cinema.titleShowing()) shot("40-titulo-estrelas");
                }
                if (ClientState.journey().stage() == JourneyData.END && Cinema.scene() == Cinema.Scene.NONE && wait > 100) next("chegada a Havenfall");
                if (wait > 5000) next("tempo esgotado na chegada");
            }
            case 9 -> {
                if (wait == 3) log("pós-cena: pos={} yaw={} câmera={} fome={}", mc.player.position(), mc.player.getYRot(), mc.options.getCameraType(), mc.player.getFoodData().getFoodLevel());
                if (wait == 4) shot("40b-controle-devolvido");
                if (wait == 10) server(sp -> sp.teleportTo(com.ohm.campaign.HavenfallBuilder.PLAZA_X - 14.5, Layout.GROUND,
                        com.ohm.campaign.HavenfallBuilder.cz() + 0.5));
                if (wait == 30) look(mc, new net.minecraft.world.phys.Vec3(com.ohm.campaign.HavenfallBuilder.PLAZA_X, Layout.GROUND + 3,
                        com.ohm.campaign.HavenfallBuilder.cz() - 4));
                if (wait == 80) shot("41-cidade-jogador");
                if (wait == 90) server(sp -> sp.hurt(sp.damageSources().generic(), 9f));
                if (wait == 94) shot("42-hud-dano");
                if (wait == 100) mc.setScreen(new FichaScreen(mc.player));
                if (wait == 130) shot("43-ficha-cidade");
                if (wait == 140) mc.setScreen(null);
                if (wait == 160) {
                    log("salvar e sair: jornada={}", ClientState.journey());
                    mc.level.disconnect();
                    mc.disconnect(new OhmTitleScreen());
                    next("saiu");
                }
            }
            case 10 -> {
                if (mc.screen instanceof OhmTitleScreen && wait > 60) {
                    String last = CampaignFlow.lastCampaign();
                    log("campanha lembrada: {}", last);
                    shot("27-menu-continuar");
                    if (last != null) CampaignFlow.continueGame(mc.screen, last);
                    next("continuar");
                }
            }
            case 11 -> {
                if (mc.player != null && wait > 200) {
                    log("após continuar: jornada={} pos={} perfil={}", ClientState.journey(), mc.player.position(),
                            ClientState.profileOf(mc.player.getUUID()));
                    shot("28-continuado");
                    next("verificado");
                }
            }
            case 12 -> {
                if (wait > 40) {
                    log("FIM fps médio {}", fpsSum / Math.max(1, fpsN));
                    mc.stop();
                }
            }
            default -> { }
        }
    }

    private static int organHits, bossHits;
    private static final java.util.Set<String> seen = new java.util.HashSet<>();

    /** Luta de verdade contra o Devorador; depois de 60 s, encurta (o ensaio mede o padrão, não a paciência). */
    private static void bossFight(Minecraft mc) {
        List<com.ohm.entity.Devorador> ds = mc.level.getEntitiesOfClass(com.ohm.entity.Devorador.class, mc.player.getBoundingBox().inflate(48));
        if (ClientState.journey().has(JourneyData.F_BOSS_DEFEATED)) {
            shot("30-devorador-vencido");
            if (wait > 0 && seen.add("venceu")) log("Devorador vencido: acertos {}, no órgão {}, vida do jogador {}", bossHits, organHits, mc.player.getHealth());
            if (Cinema.scene() == Cinema.Scene.NONE && mc.player.getInventory().countItem(OhmItems.NUCLEO_ECO.get()) > 0 && seen.add("nucleo")) {
                log("núcleo de eco no inventário");
            }
            if (seen.contains("nucleo")) next("devorador vencido");
            return;
        }
        if (ds.isEmpty()) {
            if (wait > 400) next("devorador sumiu");
            return;
        }
        com.ohm.entity.Devorador dv = ds.get(0);
        if (wait == 5) server(sp -> sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 300, 1, false, false)));
        String tag = switch (dv.state()) {
            case com.ohm.entity.Devorador.WINDUP -> "anuncio-" + switch (dv.attack()) { case 1 -> "garra"; case 2 -> "investida"; default -> "pulso"; };
            case com.ohm.entity.Devorador.STUNNED -> "atordoado";
            default -> dv.exposed() ? "orgao-exposto" : null;
        };
        if (tag != null && seen.add(tag)) {
            log("devorador: {} (vida {} / cura {})", tag, Math.round(dv.getHealth()), dv.healBlocked() ? "bloqueada" : "ativa");
        }
        if (tag != null && dv.stateTick() > 12) shot("29-devorador-" + tag);
        look(mc, dv.position().add(0, 2.2, 0));
        double d = mc.player.distanceTo(dv);
        boolean danger = dv.state() == com.ohm.entity.Devorador.WINDUP && dv.attack() == com.ohm.entity.Devorador.PULSE;
        if (wait > 300 && wait < 560 && !seen.contains("anuncio-investida")) {
            // Fica a 13 blocos para provocar a investida (e ver se ela termina numa pedra).
            if (wait % 20 == 0 && Math.abs(d - 13) > 2) {
                Vec3 dir = mc.player.position().subtract(dv.position()).multiply(1, 0, 1).normalize();
                Vec3 to = dv.position().add(dir.scale(13));
                server(sp -> sp.teleportTo(to.x, Layout.GROUND, to.z));
            }
            return;
        }
        if (d > 4.2 && !danger && wait % 10 == 0) {
            Vec3 dir = dv.position().subtract(mc.player.position()).multiply(1, 0, 1).normalize();
            Vec3 to = dv.position().subtract(dir.scale(3.4));
            server(sp -> sp.teleportTo(to.x, Layout.GROUND, to.z));
        }
        if (d < 5.5 && mc.player.getAttackStrengthScale(0) >= 0.95f && wait % 4 == 0) {
            if (dv.exposed()) organHits++;
            mc.gameMode.attack(mc.player, dv);
            mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            bossHits++;
        }
        if (ClientState.resonance() >= 3 && wait % 5 == 0) PacketDistributor.sendToServer(new Payloads.Action("technique", 0));
        if (wait == 1200) {
            log("60 s de luta: acertos {}, no órgão {}, vida do Devorador {}", bossHits, organHits, Math.round(dv.getHealth()));
            server(sp -> {
                for (var e : sp.serverLevel().getEntitiesOfClass(com.ohm.entity.Devorador.class, sp.getBoundingBox().inflate(48))) e.setHealth(4);
            });
        }
        if (wait > 3000) next("tempo esgotado contra o devorador");
    }

    private static void fight(Minecraft mc) {
        List<Rastejante> rs = mc.level.getEntitiesOfClass(Rastejante.class, mc.player.getBoundingBox().inflate(40), r -> r.isAlive() && r.state() != Rastejante.FLEE && r.position().x > 155);
        if (rs.isEmpty()) {
            if (wait > 200 && ClientState.journey().crawlerResolved()) next("bloqueio resolvido (acertos " + hits + ")");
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
        if (wait > 4000) next("tempo esgotado no combate");
    }
}
