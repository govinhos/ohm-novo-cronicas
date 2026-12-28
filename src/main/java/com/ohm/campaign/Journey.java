package com.ohm.campaign;

import com.ohm.OhmMod;
import com.ohm.combat.Technique;
import com.ohm.entity.Devorador;
import com.ohm.entity.Rastejante;
import com.ohm.entity.Seat;
import com.ohm.entity.Morador;
import com.ohm.entity.Survivor;
import com.ohm.net.Payloads;
import com.ohm.profile.OhmProfile;
import com.ohm.registry.OhmAttachments;
import com.ohm.registry.OhmEntities;
import com.ohm.registry.OhmItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Autoridade do servidor sobre o Capítulo Zero: estágios, marcos idempotentes, gatilhos
 * por posição, falas contextuais e checkpoints. O cliente só pede; aqui se decide.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Journey {
    private static final Map<UUID, Integer> bossTimer = new HashMap<>();
    /** Ticks até a fala de Tess depois da vitória (negativo = o Núcleo caiu no chão). */
    private static final Map<UUID, Integer> epilogue = new HashMap<>();
    private static final Map<UUID, Integer> reunionIdle = new HashMap<>(), reunionTry = new HashMap<>();
    /** Reencontro em curso nesta conexão (a conversa abriu e ainda não chegou à última fala). */
    private static final java.util.Set<UUID> reunionOpen = new java.util.HashSet<>();
    private Journey() {}

    static {
        // Falas do confronto, disparadas pelo próprio Devorador.
        Devorador.onPhase2 = dv -> near(dv, sp -> say(sp, 3, "ohm.npc.tess", "ohm.fala.boss.fase2"));
        Devorador.onFirstOrganHit = dv -> near(dv, sp -> say(sp, 1, "", "ohm.dica.boss.orgao"));
        Devorador.onHealing = dv -> near(dv, sp -> say(sp, 3, "ohm.npc.tess", "ohm.fala.boss.cura"));
        Devorador.onFirstPulse = dv -> near(dv, sp -> say(sp, 3, "ohm.npc.tess", "ohm.fala.boss.cobertura"));
        Devorador.onGuardOpen = dv -> near(dv, sp -> say(sp, 1, "", "ohm.dica.boss.guarda"));
    }

    private static void near(Entity e, java.util.function.Consumer<ServerPlayer> f) {
        if (com.ohm.yard.Yard.owns(e)) return; // a lembrança do pátio não chama as falas da campanha
        if (e.level() instanceof ServerLevel lvl) {
            for (ServerPlayer sp : lvl.getPlayers(p -> p.distanceTo(e) < 64)) f.accept(sp);
        }
    }

    public static JourneyData data(ServerPlayer sp) {
        return sp.getData(OhmAttachments.JOURNEY);
    }

    public static void set(ServerPlayer sp, JourneyData d) {
        sp.setData(OhmAttachments.JOURNEY, d);
        sync(sp);
    }

    public static void sync(ServerPlayer sp) {
        PacketDistributor.sendToPlayer(sp, new Payloads.Journey(data(sp), sp.getData(OhmAttachments.RESONANCE), sp.getData(OhmAttachments.POTIONS), sp.getData(OhmAttachments.TUTORIAL), sp.getData(OhmAttachments.ENERGY)));
    }

    public static void say(ServerPlayer sp, int kind, String speaker, String line) {
        PacketDistributor.sendToPlayer(sp, new Payloads.Say(kind, speaker, line));
    }

    private static ServerLevel eldhollow(ServerPlayer sp) {
        return sp.server.getLevel(Layout.ELDHOLLOW);
    }

    // ------------------------------------------------------------------ ações do cliente
    public static void onAction(ServerPlayer sp, String action, int arg) {
        if (action.equals("mira")) { com.ohm.combat.Spells.aim(sp, arg); return; } // vem a cada mudança da mira: fora do log
        if (com.ohm.combat.Juggle.refuses(sp, action, arg)) return; // 0.10.17: nenhuma habilidade durante a sequência no ar; nada foi cobrado
        JourneyData d = data(sp);
        OhmMod.LOGGER.info("[OHM] ação {} no estágio {}", action, d.stage());
        if (action.startsWith("choice:")) {
            // Escolha de diálogo (0.6.2): validada no servidor contra a sessão aberta.
            String[] parts = action.split(":");
            if (parts.length == 3) {
                try {
                    Talk.choice(sp, Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), arg);
                } catch (NumberFormatException ignored) { }
            }
            return;
        }
        if (action.startsWith("oficina:")) { com.ohm.equip.Workshop.request(sp, action.substring(8), arg); return; }
        if (action.startsWith("seguir:")) { Atlas.follow(sp, action.substring(7)); return; }
        switch (action) {
            case "start" -> {
                if (d.stage() == JourneyData.NONE) {
                    begin(sp);
                } else if (d.stage() == JourneyData.CREATION) {
                    seatStage(sp);
                    PacketDistributor.sendToPlayer(sp, new Payloads.Cine("creation"));
                }
            }
            case "opening_done" -> {
                set(sp, d.with(JourneyData.F_OPENING_SEEN));
                if (d.stage() == JourneyData.CREATION) seatStage(sp); // tela preta entre a abertura e o editor
            }
            case "ride_done" -> {
                if (d.stage() == JourneyData.RIDE) {
                    wake(sp, false);
                }
            }
            case "ride_area" -> {
                // 0.7.2 (doc 017): a queda acontece a mais de 200 blocos da estrada; sem o jogador lá, o cliente nunca
                // recebe aquele terreno (era a tela cinza). Ele viaja sentado e fora do quadro, só durante a cena.
                if (d.stage() == JourneyData.RIDE && sp.getVehicle() instanceof Seat) {
                    if (arg == 1) seatStage(sp);
                    else if (arg == 2) seatAt(sp, Layout.road(Layout.CRASH_X, Layout.GROUND).add(0, 86, 0));
                }
            }
            case "skip" -> {
                if (d.stage() == JourneyData.RIDE) {
                    wake(sp, true);
                }
            }
            case "technique" -> Technique.use(sp, (arg & 1) != 0, (arg & 2) != 0 ? -1 : (arg & 4) != 0 ? 1 : 0); // bit 1: canalizado (G segurado 0,35 s); bits 2 e 4: flanco esquerdo ou direito
            case "magia" -> com.ohm.combat.Spells.key(sp, arg == 1); // doc 024: a tecla da técnica desceu (1) ou subiu (0)
            case "guarda" -> { if (arg != 0) com.ohm.combat.Vigor.touch(sp); com.ohm.combat.Vigor.held(sp, arg != 0); } // 0.10.27: toque de guarda de verdade
            case "arco" -> com.ohm.combat.Bow.key(sp, arg); // 0.10.4: 1 desceu, 0 subiu, 2 a guarda desfez
            case "amostra" -> com.ohm.combat.Sample.key(sp, arg); // 0.10.11: ataque da Espada de Viagem nova, só na Arena
            case "aethr" -> com.ohm.combat.Manifest.press(sp, arg);
            case "manifestacao" -> com.ohm.combat.Manifest.choose(sp, arg);
            case "manifestacao_inicial" -> com.ohm.combat.Manifest.begin(sp, arg);
            case "elar_tecla" -> com.ohm.combat.Manifest.equip(sp, arg);
            case "elar_aprender" -> com.ohm.combat.Manifest.learn(sp, arg);
            case "elar_refazer" -> com.ohm.combat.Manifest.respec(sp, arg);
            case "elar_config" -> com.ohm.combat.Manifest.setup(sp, arg);
            case "elar_conjunto" -> com.ohm.combat.Manifest.preset(sp, arg);
            case "elar_eco" -> com.ohm.combat.Pact.choose(sp, arg);
            case "poder_provar" -> com.ohm.yard.Yard.tryPower(sp, arg);
            case "atlas" -> com.ohm.yard.Vitrine.show(sp, arg);
            case "atlas_voltar" -> com.ohm.yard.Vitrine.back(sp);
            case "bancada" -> com.ohm.yard.Lab.ask(sp, arg);
            case "tudo_livre" -> com.ohm.yard.Vitrine.free(sp);
            case "livre_escolha" -> com.ohm.combat.Manifest.pickFree(sp, arg);
            case "drink" -> Rest.drink(sp);
            case "tutorial" -> Tutorial.replay(sp);
            case "licao_ok" -> com.ohm.combat.Lesson.confirm(sp);
            case "arma" -> com.ohm.equip.Loadout.equip(sp, arg);
            case "troca" -> com.ohm.equip.Loadout.requestSwap(sp);
            case "apoio" -> com.ohm.combat.Support.use(sp);
            case "manha_fim" -> Guild.morningDone(sp);
            case "guia_lida" -> Guild.read(sp, arg);
            case "aprender" -> com.ohm.progress.Progress.learn(sp, arg);
            case "refazer" -> com.ohm.progress.Progress.respec(sp, arg);
            case "conjunto_salvar" -> com.ohm.progress.Progress.saveSet(sp, arg);
            case "conjunto_usar" -> com.ohm.progress.Progress.useSet(sp, arg);
            case "experimentar" -> com.ohm.yard.Yard.tryNode(sp, arg);
            case "arena_mundo" -> com.ohm.yard.TestWorld.found(sp);
            case "oficina_abrir" -> com.ohm.equip.Workshop.open(sp);
            case "arsenal" -> com.ohm.yard.Arsenal.take(sp, arg);
            case "patio" -> com.ohm.yard.Yard.request(sp, arg);
            case "patio_repetir" -> com.ohm.yard.Yard.restart(sp);
            case "patio_seguir" -> com.ohm.yard.Yard.proceed(sp);
            case "patio_limpar" -> { if (com.ohm.yard.Yard.in(sp)) com.ohm.yard.Yard.empty(sp); }
            case "patio_sair" -> com.ohm.yard.Yard.leave(sp);
            case "caminho_levar" -> Stand.take(sp, arg);
            case "caminho_provar" -> Stand.trial(sp, arg);
            case "caminho_ver" -> Stand.demo(sp, arg);
            case "caminho_depois" -> Stand.later(sp);
            case "caminho_alvo" -> com.ohm.yard.Yard.pathFoe(sp, arg == 1);
            case "montaria" -> com.ohm.mount.Mounts.call(sp);
            case "recuperar" -> com.ohm.equip.Loadout.recover(sp);
            case "sword_mode" -> Tutorial.swordMode(sp);
            case "talk_end" -> Talk.end(sp, arg);
            case "talk_cancel" -> Talk.cancel(sp, arg);
            case "badalo_pula" -> com.ohm.yard.Arena.skip(sp);
            case "boss_skip" -> {
                if (sp.level() instanceof ServerLevel lvl) {
                    for (Devorador dv : lvl.getEntitiesOfClass(Devorador.class, new AABB(BlockPos.containing(Layout.BOSS_FISSURE)).inflate(64))) dv.skipIntro();
                }
                Integer bt = bossTimer.get(sp.getUUID());
                if (bt != null && bt < 0) bossTimer.put(sp.getUUID(), -Devorador.INTRO_END + 10);
            }
            case "dialog_end" -> {
                // 0.6.6 (doc 013 §4): "@dialogo_fim" e talk_end são o mesmo sinal, validado pelo id da sessão.
                // O fim real (F_REUNION, Tess para a cobertura, chefe) mora no onEnd da sessão: um disparo só.
                Talk.end(sp, arg);
            }
            case "city_done" -> {
                // Fim da cena de Havenfall: controle devolvido dentro dos portões, voltado para a rua da Guilda.
                ServerLevel lvl = eldhollow(sp);
                if (lvl != null && d.has(JourneyData.F_HAVENFALL) && !d.has(JourneyData.F_CITY_DONE)) {
                    Vec3 in = Havenfall.inside();
                    sp.teleportTo(lvl, in.x, in.y, in.z, Set.of(), -90, 0);
                    set(sp, d.with(JourneyData.F_CITY_DONE));
                    Rest.chapterReturn(sp, BlockPos.containing(Havenfall.inside()), -90);
                    sp.getPersistentData().putInt(CITY_TALK, 1); // a conversa curta só começa com o controle devolvido
                }
            }
            case "city_gate" -> {
                // O portão de Havenfall se abre durante a cena de chegada (só depois da vitória).
                ServerLevel lvl = eldhollow(sp);
                if (lvl != null && d.has(JourneyData.F_BOSS_DEFEATED) && !Havenfall.gateOpen(lvl)) {
                    Havenfall.openGate(lvl);
                    lvl.playSound(null, Layout.HAVENFALL_X + 1, Layout.GROUND + 2, Havenfall.cz(),
                            net.minecraft.sounds.SoundEvents.WOODEN_DOOR_OPEN, net.minecraft.sounds.SoundSource.BLOCKS, 2f, 0.5f);
                    arrivalVariant(lvl, d);
                }
            }
            default -> OhmMod.LOGGER.debug("[OHM] ação ignorada: {}", action);
        }
    }

    public static void onSaveProfile(ServerPlayer sp, OhmProfile p) {
        if (com.ohm.yard.Yard.in(sp)) { com.ohm.yard.Yard.body(sp, p); return; } // corpo de teste da Arena
        JourneyData d = data(sp);
        if (d.stage() != JourneyData.CREATION) {
            return; // confirmação única: repetir não altera perfil nem concede nada
        }
        OhmProfile clean = p.sanitized().asConfirmed();
        sp.setData(OhmAttachments.PROFILE, clean);
        PacketDistributor.sendToAllPlayers(new Payloads.ProfileSync(sp.getUUID(), clean));
        set(sp, d.stage(JourneyData.RIDE));
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine("ride"));
        // Adianta do disco o terreno da clareira e o do acidente (ingressos que expiram sozinhos em 15 s).
        ServerLevel lvl = eldhollow(sp);
        if (lvl != null) {
            BlockPos crash = BlockPos.containing(Layout.road(Layout.CRASH_X, Layout.GROUND));
            for (BlockPos at : new BlockPos[] {Layout.NEEDLE, crash})
                lvl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(at), 6, at);
        }
        OhmMod.LOGGER.info("[OHM] Perfil confirmado: {} ({})", clean.name(), clean.race().id);
    }

    // ------------------------------------------------------------------ etapas
    private static void begin(ServerPlayer sp) {
        ServerLevel lvl = eldhollow(sp);
        if (lvl == null) {
            OhmMod.LOGGER.error("[OHM] Dimensão ohm:eldhollow ausente — o datapack do mod não carregou.");
            return;
        }
        long ms = SceneBuilder.ensure(lvl);
        syncLayout(sp, lvl);
        campaignRules(sp);
        set(sp, data(sp).stage(JourneyData.CREATION));
        sp.setGameMode(GameType.ADVENTURE);
        if (data(sp).has(JourneyData.F_OPENING_SEEN)) seatStage(sp); else seat(sp);
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine(data(sp).has(JourneyData.F_OPENING_SEEN) ? "creation" : "opening"));
        OhmMod.LOGGER.info("[OHM] Jornada iniciada para {} (cenário {} ms)", sp.getGameProfile().getName(), ms);
    }

    /** Avisa o cliente do traçado do mundo (6 antigo, 7 novo): câmeras e efeitos usam a mesma geometria. */
    static void syncLayout(ServerPlayer sp, ServerLevel lvl) {
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine("layout:" + SceneBuilder.layout(lvl)));
    }

    /** Na campanha, cair não custa a espada nem a bolsa: volta-se ao último ponto seguro. */
    private static void campaignRules(ServerPlayer sp) {
        sp.server.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY).set(true, sp.server);
    }

    /** Senta o jogador no banco da carroça (interior). */
    private static void seat(ServerPlayer sp) {
        seatAt(sp, Layout.SEAT_PLAYER);
    }

    /**
     * 0.8.0 (doc 018 §4): assento alto entre o trecho do editor e a clareira. Dali o cliente recebe os dois terrenos
     * enquanto o personagem é criado, e a queda da estrela não precisa mais esperar por eles.
     */
    private static void seatStage(ServerPlayer sp) {
        seatAt(sp, Layout.road(Layout.NEEDLE.getX() - 42, Layout.GROUND).add(0, 146, 0));
    }

    /** Assento invisível da viagem num ponto da dimensão (leva junto o carregamento do terreno em volta). */
    private static void seatAt(ServerPlayer sp, Vec3 s) {
        ServerLevel lvl = eldhollow(sp);
        lvl.getChunk(net.minecraft.util.Mth.floor(s.x) >> 4, net.minecraft.util.Mth.floor(s.z) >> 4);
        Entity before = sp.getVehicle();
        if (sp.level() != lvl) {
            sp.teleportTo(lvl, s.x, s.y, s.z, Set.of(), 0, 0);
        } else {
            sp.stopRiding();
            sp.teleportTo(s.x, s.y, s.z);
        }
        if (before instanceof Seat) before.discard();
        for (Seat old : lvl.getEntitiesOfClass(Seat.class, new AABB(BlockPos.containing(s)).inflate(2))) {
            old.discard();
        }
        Seat seat = new Seat(OhmEntities.SEAT.get(), lvl);
        seat.moveTo(s.x, s.y, s.z, 0, 0);
        lvl.addFreshEntity(seat);
        sp.startRiding(seat, true);
        sp.setYRot(0);
        sp.setYHeadRot(0);
    }

    /** Fim da viagem (cena completa ou pulada): controle em local seguro após o acidente. */
    private static void wake(ServerPlayer sp, boolean skipped) {
        ServerLevel lvl = eldhollow(sp);
        Entity v = sp.getVehicle();
        sp.stopRiding();
        if (v instanceof Seat) {
            v.discard();
        }
        SceneBuilder.wreck(lvl); // só agora a carroça tombada existe no mundo
        Vec3 w = Layout.WAKE;
        sp.teleportTo(lvl, w.x, w.y, w.z, Set.of(), -70, 10);
        Rest.milestone(sp, BlockPos.containing(w), -70);
        JourneyData d = data(sp).stage(JourneyData.FREE);
        if (skipped) {
            d = d.with(JourneyData.F_SKIPPED_RIDE);
        }
        set(sp, d);
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine("wake"));
    }

    // ------------------------------------------------------------------ conversa
    /**
     * 0.7.1 (doc 016 P0·1): pedido de conversa vindo de um clique (um por clique, pela mão principal). O servidor
     * valida alvo, distância, visibilidade, etapa e sessão e SEMPRE responde: a recusa solta o jogador na hora e uma
     * resposta antiga nunca fecha uma sessão posterior (o cliente compara o identificador).
     */
    public static void talkRequest(ServerPlayer sp, int req, int entityId) {
        net.minecraft.world.entity.Entity e = sp.serverLevel().getEntity(entityId);
        String why = null;
        boolean ok = false;
        if (!sp.isAlive()) why = "jogador morto";
        else if (e == null || !e.isAlive()) why = "alvo ausente";
        else if (e.distanceTo(sp) > Talk.OPEN_REACH) why = "longe";
        else if (!sp.hasLineOfSight(e)) why = "sem visão";
        else if (Talk.busy(sp)) why = "sessão aberta";
        else if (e instanceof Survivor s) ok = talk(sp, s);
        else if (e instanceof com.ohm.entity.Morador m) ok = m.talkFrom(sp);
        else why = "não conversa";
        if (!ok && why == null) why = "etapa";
        if (!ok && Boolean.getBoolean("ohm.debug")) OhmMod.LOGGER.info("[OHM] conversa recusada (pedido {}): {}", req, why);
        PacketDistributor.sendToPlayer(sp, new Payloads.TalkAns(req, ok));
    }

    public static boolean talk(ServerPlayer sp, Survivor who) {
        JourneyData d = data(sp);
        if (who.distanceTo(sp) > Talk.OPEN_REACH) return false;
        // Entre "Agora bateu primeiro" e a devolução do controle na luta, ninguém abre outra conversa.
        if (transition(d)) return false;
        // Chegada a Havenfall: até o fim da cena, nenhuma conversa, voz ou balão (doc 008 §5).
        if (d.has(JourneyData.F_HAVENFALL) && !d.has(JourneyData.F_CITY_DONE)) return false;
        Boolean guild = Guild.talk(sp, who); // 0.9.0: o elenco da cidade responde pelo capítulo da Guilda
        if (guild != null) return guild;
        // Uma conversa por vez: cliques repetidos ou em outro NPC durante a sessão são descartados.
        Runnable onEnd = null;
        Runnable ask = null; // escolha aberta depois das falas (perguntas opcionais, decisão, sair)
        String sp1 = "ohm.npc." + who.role().id;
        java.util.List<String[]> lines = new java.util.ArrayList<>();
        switch (who.role()) {
            case TESSA -> {
                if (!d.has(JourneyData.F_TALKED_TESSA)) {
                    // 0.7.2 (doc 017): a primeira voz da campanha é alguém tentando saber se o viajante está bem.
                    lines.add(new String[] {sp1, "ohm.fala.tessa.grilos"});
                    lines.add(new String[] {"", "@pedras"});
                    lines.add(new String[] {sp1, "ohm.fala.tessa.1"});
                    lines.add(new String[] {"%jogador", "ohm.fala.tessa.1b"});
                    lines.add(new String[] {sp1, "ohm.fala.tessa.2"});
                    onEnd = () -> {
                        set(sp, data(sp).with(JourneyData.F_TALKED_TESSA));
                        say(sp, 1, "", "ohm.dica.pocao.estojo"); // o frasco com três doses
                        PacketDistributor.sendToPlayer(sp, new Payloads.Cine("frasco")); // brilha uma vez na HUD
                    };
                } else if (!d.has(JourneyData.F_GOT_SWORD)) {
                    lines.add(new String[] {sp1, "ohm.fala.tessa.bau"});
                } else if (!d.crawlerResolved()) {
                    lines.add(new String[] {sp1, d.has(JourneyData.F_BLOCK) ? "ohm.fala.tessa.estalos" : "ohm.fala.tessa.luz"});
                } else {
                    lines.add(new String[] {sp1, Talk.variant(sp, 2) == 0 ? "ohm.fala.tessa.venceu" : "ohm.fala.tessa.venceu.2"});
                }
                // Pergunta opcional sobre o acidente (separada da saída).
                if (d.has(JourneyData.F_TALKED_TESSA) && !d.has(JourneyData.F_ASKED_TESSA)) {
                    ask = () -> Talk.ask(sp, 2, opt -> {
                        if (opt != 0) return;
                        say(sp, 0, "%jogador", "ohm.pergunta.tessa.acidente");
                        say(sp, 0, sp1, "ohm.fala.tessa.acidente.1");
                        say(sp, 0, sp1, "ohm.fala.tessa.acidente.2");
                        Talk.onEnd(sp, () -> set(sp, data(sp).with(JourneyData.F_ASKED_TESSA)));
                    }, "ohm.pergunta.tessa.acidente", "ohm.escolha.sair");
                }
            }
            case HALE, HALE_RIDE -> {
                if (d.has(JourneyData.F_BOSS_DEFEATED)) lines.add(new String[] {sp1, "ohm.fala.hale.havenfall"});
                else lines.add(new String[] {sp1, new String[] {"ohm.fala.hale.longe", "ohm.fala.hale.longe.2", "ohm.fala.hale.longe.3"}[Talk.variant(sp, 3)]});
            }
            case FERIDO -> {
                if (!d.has(JourneyData.F_RESCUED)) {
                    // Doc 008 §4: nada de resgate automático. Três saídas; um socorro posterior sempre prevalece.
                    lines.add(new String[] {sp1, d.has(JourneyData.F_INJURED_LEFT) ? "ohm.fala.ferido.volta" : "ohm.fala.ferido.pe"});
                    ask = () -> Talk.ask(sp, 1, opt -> injuredChoice(sp, sp1, opt),
                            "ohm.fala.ferido.op.levantar", "ohm.fala.ferido.op.marcar", "ohm.fala.ferido.op.partir");
                } else {
                    lines.add(new String[] {sp1, Talk.variant(sp, 2) == 0 ? "ohm.fala.ferido.2" : "ohm.fala.ferido.3"});
                }
            }
            case TESS -> {
                if (d.has(JourneyData.F_CITY_DONE) && !d.has(JourneyData.F_TESS_CRICKETS)) {
                    lines.add(new String[] {sp1, "ohm.fala.tess.grilos"});
                    onEnd = () -> set(sp, data(sp).with(JourneyData.F_TESS_CRICKETS));
                } else if (d.has(JourneyData.F_BOSS_DEFEATED)) lines.add(new String[] {sp1, "ohm.fala.tess.havenfall"});
                else if (d.has(JourneyData.F_BOSS_INTRO)) lines.add(new String[] {sp1, "ohm.fala.boss.pedras"});
                else lines.add(new String[] {sp1, Talk.variant(sp, 2) == 0 ? "ohm.fala.tess.espera" : "ohm.fala.tess.espera.2"});
                // Pergunta opcional sobre Merrow (o mistério do poço fica para a Q03).
                if (!d.has(JourneyData.F_ASKED_TESS) && !d.has(JourneyData.F_BOSS_INTRO) || d.has(JourneyData.F_CITY_DONE) && !d.has(JourneyData.F_ASKED_TESS)) {
                    ask = () -> Talk.ask(sp, 3, opt -> {
                        if (opt != 0) return;
                        say(sp, 0, "%jogador", "ohm.pergunta.tess.merrow");
                        say(sp, 0, sp1, "ohm.fala.tess.merrow.1");
                        say(sp, 0, sp1, "ohm.fala.tess.merrow.2");
                        Talk.onEnd(sp, () -> set(sp, data(sp).with(JourneyData.F_ASKED_TESS)));
                    }, "ohm.pergunta.tess.merrow", "ohm.escolha.sair");
                }
            }
            default -> {
            }
        }
        if (lines.isEmpty() || !Talk.begin(sp, who, onEnd)) return false;
        for (String[] l : lines) say(sp, 0, l[0], l[1]);
        if (ask != null) ask.run();
        return true;
    }

    /**
     * Ferido sob o eixo (doc 008 §4). 0 levantar (esforço, pé solto, resgate gravado), 1 marcar a carroça e chamar
     * a patrulha (pano visível), 2 seguir (ele ainda pode ser socorrido antes da partida). Gravado uma vez, no fim
     * da conversa; cancelar ou recarregar não decide nada.
     */
    private static void injuredChoice(ServerPlayer sp, String sp1, int opt) {
        switch (opt) {
            case 0 -> {
                say(sp, 0, "%jogador", "ohm.fala.ferido.op.levantar");
                // 0.7.2 (doc 017): a mão sob o eixo, a contagem, a madeira sobe; só então ele responde.
                say(sp, 0, "", "@pausa:8");
                say(sp, 0, "%jogador", "ohm.fala.ferido.1b");
                say(sp, 0, "", "@esforco");
                say(sp, 0, "", "@pausa:22");
                say(sp, 0, sp1, "ohm.fala.ferido.solto");
                Talk.onEnd(sp, () -> {
                    JourneyData n = data(sp);
                    if (n.has(JourneyData.F_RESCUED)) return;
                    set(sp, n.with(JourneyData.F_RESCUED).without(JourneyData.F_INJURED_LEFT));
                    say(sp, 1, "", "ohm.dica.resgate");
                });
            }
            case 1 -> {
                say(sp, 0, "%jogador", "ohm.fala.ferido.op.marcar");
                // O pano já está na roda quando ele comenta (a escolha confirmada é a decisão).
                JourneyData n = data(sp);
                if (!n.has(JourneyData.F_WRECK_MARKED)) set(sp, n.with(JourneyData.F_WRECK_MARKED).without(JourneyData.F_INJURED_LEFT));
                tieCloth((ServerLevel) sp.level());
                sp.level().playSound(null, sp.blockPosition(), net.minecraft.sounds.SoundEvents.WOOL_PLACE, net.minecraft.sounds.SoundSource.PLAYERS, 0.8f, 1f);
                say(sp, 0, "", "@pausa:16");
                say(sp, 0, sp1, "ohm.fala.ferido.marca");
                Talk.onEnd(sp, () -> say(sp, 1, "", "ohm.dica.roda.marcada"));
            }
            default -> {
                say(sp, 0, "%jogador", "ohm.fala.ferido.op.partir");
                say(sp, 0, sp1, "ohm.fala.ferido.vai");
                Talk.onEnd(sp, () -> {
                    JourneyData n = data(sp);
                    if (!n.has(JourneyData.F_RESCUED)) set(sp, n.with(JourneyData.F_INJURED_LEFT));
                });
            }
        }
    }

    /**
     * O que a patrulha mostra sob a torre do portão (doc 008 §4–5): o ferido chega apoiado (resgate), a patrulha
     * sai pela estrada (carroça marcada) ou a maca vazia espera junto ao portão (seguiu sem ele).
     */
    private static void arrivalVariant(ServerLevel lvl, JourneyData d) {
        int gx = Havenfall.gateX(), cz = Havenfall.cz(), g = Layout.GROUND;
        if (d.has(JourneyData.F_RESCUED)) {
            for (Survivor sv : lvl.getEntitiesOfClass(Survivor.class, new AABB(BlockPos.containing(Layout.INJURED)).inflate(40))) {
                if (sv.role() != Survivor.Role.FERIDO) continue;
                sv.setup(Survivor.Role.FERIDO, false);
                sv.moveTo(gx + 5.5, g, cz + 3.5, 120, 0);
            }
            Morador guard = OhmEntities.MORADOR.get().create(lvl);
            if (guard != null) {
                guard.setup(Morador.Job.GUARDA, 77, new BlockPos(gx + 5, g, cz + 2), 0);
                guard.moveTo(gx + 5.5, g, cz + 2.4, 120, 0);
                lvl.addFreshEntity(guard);
            }
        } else if (d.has(JourneyData.F_WRECK_MARKED)) {
            for (int i = 0; i < 2; i++) {
                Morador guard = OhmEntities.MORADOR.get().create(lvl);
                if (guard == null) continue;
                guard.setup(Morador.Job.GUARDA, 90 + i, BlockPos.containing(Layout.road(gx - 46, g)), 3);
                guard.moveTo(gx - 3.5, g, cz + (i == 0 ? -1.5 : 1.5), 90, 0);
                lvl.addFreshEntity(guard);
            }
        } else {
            for (int k = 0; k < 2; k++) {
                BlockPos p = new BlockPos(gx + 6, g, cz + 5 + k);
                lvl.setBlock(p, net.minecraft.world.level.block.Blocks.SPRUCE_SLAB.defaultBlockState(), 3);
                lvl.setBlock(p.above(), net.minecraft.world.level.block.Blocks.WHITE_CARPET.defaultBlockState(), 3);
            }
        }
    }

    /** Pano vermelho amarrado num mastro junto à roda do destroço (visível da estrada). Idempotente. */
    static void tieCloth(ServerLevel lvl) {
        BlockPos p = BlockPos.containing(Layout.INJURED.x + 2, Layout.GROUND, Layout.INJURED.z - 2);
        if (lvl.getBlockState(p.above(2)).is(net.minecraft.world.level.block.Blocks.RED_WOOL)) return;
        for (int y = 0; y < 3; y++) lvl.setBlock(p.above(y), net.minecraft.world.level.block.Blocks.SPRUCE_FENCE.defaultBlockState(), 3);
        lvl.setBlock(p.above(2).east(), net.minecraft.world.level.block.Blocks.RED_WOOL.defaultBlockState(), 3);
        lvl.setBlock(p.above(1).east(), net.minecraft.world.level.block.Blocks.RED_CARPET.defaultBlockState(), 3);
    }

    /** Reencontro concluído ou em curso, chefe ainda sem luta: a transição está reservada. */
    public static boolean transition(JourneyData d) {
        return d.has(JourneyData.F_REUNION) && !d.has(JourneyData.F_BOSS_FIGHT) && !d.has(JourneyData.F_BOSS_DEFEATED);
    }

    /** Amarrar um pano na roda do destroço (botão direito numa roda perto do ferido): a segunda saída do resgate. */
    @SubscribeEvent
    public static void markWheel(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
        if (!sp.level().getBlockState(event.getPos()).is(com.ohm.registry.OhmBlocks.WAGON_WHEEL.get())) return;
        if (event.getPos().getCenter().distanceTo(Layout.INJURED) > 14) return;
        JourneyData d = data(sp);
        if (d.stage() < JourneyData.FREE || d.has(JourneyData.F_WRECK_MARKED)) return;
        event.setCanceled(true);
        set(sp, d.with(JourneyData.F_WRECK_MARKED).without(JourneyData.F_INJURED_LEFT));
        tieCloth((ServerLevel) sp.level());
        sp.level().playSound(null, event.getPos(), net.minecraft.sounds.SoundEvents.WOOL_PLACE, net.minecraft.sounds.SoundSource.PLAYERS, 0.8f, 1f);
        say(sp, 1, "", "ohm.dica.roda.marcada");
    }

    /** Qualquer viajante precisa alcançar a espada: o baú a devolve a quem ainda não a tem. */
    @SubscribeEvent
    public static void chest(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || !event.getPos().equals(Layout.CHEST)) return;
        JourneyData d = data(sp);
        if (d.stage() < JourneyData.FREE) return;
        // O baú entrega uma espada por viajante e não abre a tela (a espada de dentro não duplica).
        event.setCanceled(true);
        if (d.has(JourneyData.F_GOT_SWORD)) {
            say(sp, 1, "", "ohm.dica.bau.vazio");
            return;
        }
        net.minecraft.world.item.ItemStack sword = new net.minecraft.world.item.ItemStack(OhmItems.ESPADA_VIAGEM.get());
        if (!sp.getInventory().contains(sword)) {
            if (!RpgLoot.give(sp, sword)) return; // 0.6.4: mochila cheia cai marcada aos pés; sem entrega, não marca
        }
        sp.level().playSound(null, Layout.CHEST, net.minecraft.sounds.SoundEvents.CHEST_OPEN, net.minecraft.sounds.SoundSource.BLOCKS, 0.6f, 1f);
        set(sp, d.with(JourneyData.F_GOT_SWORD));
        say(sp, 1, "", "ohm.dica.espada");
    }

    // ------------------------------------------------------------------ gatilhos
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.level().dimension() != Layout.ELDHOLLOW) {
            return;
        }
        // Sem fome obrigatória na campanha: comer é hospitalidade, não gestão. Só vale neste mundo.
        // 0.6.2 (doc 008 §3): a comida fica em 17 e sem saturação, abaixo do limiar da regeneração natural (18),
        // para que encher a fome não cure durante a luta. A cura vem só fora de combate: 1 PV a cada 3 s depois
        // de 8 s sem levar dano e sem luta de chefe em curso. Corrida continua liberada (> 6).
        if (sp.tickCount % 10 == 0) {
            var food = sp.getFoodData();
            if (food.getFoodLevel() != 17) food.setFoodLevel(17);
            if (food.getSaturationLevel() > 0f) food.setSaturation(0f);
            // 0.6.3 (doc 009): combate real = Sílex hostil ou Devorador por perto, luta de chefe, ou dano há menos de 8 s
            // (relógio do servidor, limpo no renascimento).
            if (sp.tickCount % 60 == 0 && sp.isAlive() && sp.getHealth() < sp.getMaxHealth() && !Rest.inCombat(sp)) sp.heal(1);
        }
        if (sp.tickCount % 5 != 0) {
            return;
        }
        // Doc 023 P0: as salas do Pátio ficam em X alto na mesma dimensão. Lá dentro a história espera: os gatilhos por
        // posição (e os retornos que eles gravam) valem para a estrada, e um item entregue sumiria com a cópia da saída.
        if (com.ohm.yard.Yard.in(sp)) return;
        JourneyData d = data(sp);
        deliverRewards(sp);
        cityTalk(sp, d);
        if (d.stage() != JourneyData.FREE) {
            return;
        }
        ServerLevel lvl = (ServerLevel) sp.level();
        double x = sp.getX();
        if (!d.has(JourneyData.F_GOT_SWORD) && sp.getInventory().contains(new net.minecraft.world.item.ItemStack(OhmItems.ESPADA_VIAGEM.get()))) {
            d = d.with(JourneyData.F_GOT_SWORD);
            set(sp, d);
            say(sp, 1, "", "ohm.dica.espada");
        }
        Mirante.tick(sp);
        com.ohm.equip.Loadout.offerRecovery(sp);
        Tutorial.tick(lvl, sp, d, x); // 0.6.4: espada, ataque, rolamento, poção (um balão por vez)
        // 0. Primeiro contato: sem falar com Tessa, ela chama (e as pistas do caminho esperam).
        if (!d.has(JourneyData.F_TALKED_TESSA)) {
            // Chamada contextual uma vez, ao se afastar dela pela estrada (não a cada 6 s).
            if (!d.has(JourneyData.F_TESSA_CALLED) && x > 126 && !Talk.busy(sp)) {
                d = d.with(JourneyData.F_TESSA_CALLED);
                set(sp, d);
                say(sp, 3, "ohm.npc.tessa", "ohm.fala.tessa.chama");
            }
        }
        // 1. Pistas no caminho: pedrinhas pulam contra a ladeira, algo se move sob as raízes.
        if (d.has(JourneyData.F_TALKED_TESSA) && !d.has(JourneyData.F_PATH_CLUES) && Layout.pathLen(x) > Layout.cluePath()) {
            d = d.with(JourneyData.F_PATH_CLUES);
            set(sp, d);
            say(sp, 2, "", "ohm.dica.pistas");
            Rest.milestone(sp, BlockPos.containing(Layout.road(130, Layout.GROUND)), -90);
        }
        if (d.has(JourneyData.F_PATH_CLUES) && !d.has(JourneyData.F_BLOCK) && x > 128 && x < Layout.BLOCK_X + 10 && sp.tickCount % 10 == 0) {
            for (int k = 0; k < 3; k++) {
                double px = x + 7 + lvl.random.nextInt(14);
                Vec3 r = Layout.road(px, Layout.GROUND);
                double side = (lvl.random.nextBoolean() ? 1 : -1) * (2 + lvl.random.nextInt(5));
                lvl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,
                        net.minecraft.world.level.block.Blocks.GRAVEL.defaultBlockState()), px, r.y + 0.25, r.z + side, 5, 0.3, 0.05, 0.3, 0.09);
            }
            if (sp.tickCount % 60 == 0) {
                lvl.playSound(null, x + 14, Layout.GROUND, Layout.roadZ(x + 14), com.ohm.registry.OhmSounds.CRAWLER_CLICK.get(),
                        net.minecraft.sounds.SoundSource.HOSTILE, 0.5f, 0.7f);
            }
        }
        // 2. Um Rastejante cruza a estrada fugindo — a primeira surpresa: eles fogem de algo.
        if (d.has(JourneyData.F_PATH_CLUES) && !d.has(JourneyData.F_FLEE) && Layout.pathLen(x) > Layout.fleePath()) {
            d = d.with(JourneyData.F_FLEE);
            set(sp, d);
            spawnFleer(lvl, x);
            say(sp, 3, "ohm.npc.tessa", "ohm.fala.tessa.fuga");
        }
        // 3. Dois ficam encurralados na curva: luta obrigatória e curta, um de cada vez.
        if (d.has(JourneyData.F_FLEE) && !d.has(JourneyData.F_BLOCK) && x > Layout.BLOCK_X && Tutorial.roadLearned(sp)) {
            d = d.with(JourneyData.F_BLOCK);
            set(sp, d);
            Blockade.start(lvl);
            OhmMod.LOGGER.info("[OHM] bloqueio da curva: primeiro Rastejante");
            say(sp, 3, "ohm.npc.tessa", "ohm.fala.tessa.bloqueio");
            say(sp, 2, "", "ohm.dica.um_de_cada");
            Tutorial.blockade(sp);
            Rest.milestone(sp, BlockPos.containing(Layout.road(Layout.BLOCK_RESPAWN_X, Layout.GROUND)), -90);
        }
        if (d.has(JourneyData.F_BLOCK) && !d.has(JourneyData.F_BLOCK_DONE)) {
            Blockade.tick(lvl, sp);
            // 0.6.6 (doc 013 §1–2): sem empurrão. O antigo setDeltaMovement(−0,8; 0,25; 0) disparava no meio da
            // esquiva e devolvia o viajante ao início. A curva agora é fechada por troncos visíveis (Blockade.barrier),
            // que somem no último abate; a vitória vale em qualquer ponto depois da entrada da passagem.
            if (Blockade.done(lvl) && x > Layout.PASS_TRIGGER_X - 10) {
                d = d.with(JourneyData.F_BLOCK_DONE).with(JourneyData.F_CRAWLER_DEFEATED);
                set(sp, d);
                Blockade.barrier(lvl, false);
                say(sp, 1, "", "ohm.dica.venceu");
                OhmMod.LOGGER.info("[OHM] bloqueio resolvido");
            } else if (x > Layout.PASS_EXIT_X && sp.tickCount % 80 == 0) {
                say(sp, 1, "", "ohm.dica.bloqueio"); // só lembra o objetivo; ninguém é jogado para trás
            }
        }
        // 4. Tess aparece de joelhos na clareira.
        if (d.crawlerResolved() && !d.has(JourneyData.F_CLEARING) && x > Layout.CLEARING_X - 24) {
            d = d.with(JourneyData.F_CLEARING);
            set(sp, d);
            spawnTess(lvl);
            Rest.milestone(sp, BlockPos.containing(Layout.road(Layout.CLEARING_X - 12, Layout.GROUND)), -90);
        }
        // 4b. Da última curva, Tess acena e chama uma vez. 0.6.6 (doc 013 §4): distância e visão pela posição real dela.
        if (d.has(JourneyData.F_CLEARING) && !d.has(JourneyData.F_REUNION) && !d.has(JourneyData.F_TESS_WAVED) && !Talk.busy(sp)) {
            Survivor t = lvl.getEntitiesOfClass(Survivor.class, sp.getBoundingBox().inflate(32), e -> e.role() == Survivor.Role.TESS)
                    .stream().findFirst().orElse(null);
            if (t != null && t.distanceToSqr(sp) < 30 * 30 && t.hasLineOfSight(sp)) {
                set(sp, d = d.with(JourneyData.F_TESS_WAVED));
                t.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                t.getLookControl().setLookAt(sp);
                say(sp, 3, "ohm.npc.tess", "ohm.fala.tess.aqui");
            }
        }
        // 5. Reencontro (0.6.6, doc 013 §4): abre perto dela (7 blocos), em duas partes separadas pela escolha.
        // A parte já confirmada fica salva no jogador: retomar nunca repete a abertura depois da escolha.
        Survivor tessHere = d.has(JourneyData.F_CLEARING) && !d.has(JourneyData.F_REUNION) ? tessNear(lvl, sp) : null;
        Integer lastTry = reunionTry.get(sp.getUUID());
        if (tessHere != null && sp.distanceToSqr(tessHere) < 7 * 7 && !Talk.busy(sp)
                && (lastTry == null || sp.server.getTickCount() - lastTry > 200)) {
            reunionTry.put(sp.getUUID(), sp.server.getTickCount());
            reunion(sp, tessHere);
        }
        if (x > Layout.HAVENFALL_X - 7) {
            if (d.has(JourneyData.F_BOSS_DEFEATED) && !d.has(JourneyData.F_HAVENFALL) && !d.has(JourneyData.F_CORE_HEARD)) {
                if (!Talk.busy(sp)) coreTalk(sp, tessNear(lvl, sp)); // retomada no portão, sem duplicar o item
            } else if (d.has(JourneyData.F_BOSS_DEFEATED) && !d.has(JourneyData.F_HAVENFALL) && !Talk.busy(sp)) {
                set(sp, d.with(JourneyData.F_HAVENFALL).stage(JourneyData.END));
                PacketDistributor.sendToPlayer(sp, new Payloads.Cine("city"));
                return;
            }
            if (!d.has(JourneyData.F_BOSS_DEFEATED) && d.has(JourneyData.F_CLEARING) && !d.has(JourneyData.F_GATE_WARNED)) {
                set(sp, d.with(JourneyData.F_GATE_WARNED));
                say(sp, 3, "ohm.npc.tess", "ohm.fala.portao.fechado");
            }
        }
        // A tampa de lajes da clareira existe antes de o viajante vê-la (mundos antigos incluídos).
        if (!d.has(JourneyData.F_BOSS_INTRO) && sp.tickCount % 40 == 0) Devorador.coverPit(lvl);
        // Reencontro já concluído mas sem chefe agendado (reconexão): o chefe entra uma vez, sem repetir a conversa.
        if (d.has(JourneyData.F_REUNION) && !d.has(JourneyData.F_BOSS_INTRO) && !bossTimer.containsKey(sp.getUUID()) && !Talk.busy(sp)) {
            int idle = reunionIdle.merge(sp.getUUID(), 5, Integer::sum);
            if (idle >= 60) {
                reunionIdle.remove(sp.getUUID());
                bossTimer.put(sp.getUUID(), 20);
            }
        } else {
            reunionIdle.remove(sp.getUUID());
        }
        // Vitória do grupo para quem participou e estava longe (ou desconectado) quando o chefe caiu.
        if (d.has(JourneyData.F_BOSS_INTRO) && !d.has(JourneyData.F_BOSS_DEFEATED) && WorldFlags.get(sp.server).bossDefeated()) {
            grantVictory(sp);
            d = data(sp);
        }
        // Fala de Tess sobre o Núcleo: pendente até ser lida até o fim. Só abre com Tess ao alcance real;
        // se ela estiver longe, espera (no portão vira lembrança, sem interlocutor).
        Integer ep = epilogue.get(sp.getUUID());
        if (ep != null && ep > 0) epilogue.put(sp.getUUID(), ep - 5);
        else if (d.has(JourneyData.F_BOSS_DEFEATED) && !d.has(JourneyData.F_CORE_HEARD) && !Talk.busy(sp)) {
            Survivor tess = tessNear(lvl, sp);
            if (tess != null) coreTalk(sp, tess);
        }
        Integer t = bossTimer.get(sp.getUUID());
        if (t != null) {
            t -= 5;
            if (t <= 0 && !d.has(JourneyData.F_BOSS_INTRO)) {
                set(sp, d.with(JourneyData.F_BOSS_INTRO));
                spawnDevourer(lvl);
                PacketDistributor.sendToPlayer(sp, new Payloads.Cine("boss"));
                bossTimer.put(sp.getUUID(), -1);
            } else if (t <= -Devorador.INTRO_END + 10) { // controle devolvido ao fim da apresentação
                bossTimer.remove(sp.getUUID());
                set(sp, data(sp).with(JourneyData.F_BOSS_FIGHT));
                say(sp, 3, "ohm.npc.tess", "ohm.fala.boss.pedras");
                say(sp, 2, "", "ohm.dica.boss");
            } else {
                bossTimer.put(sp.getUUID(), t);
            }
        }
    }

    private static final String REUNION_STEP = "ohm_reunion_step", CITY_TALK = "ohm_cidade_conversa";

    /**
     * 0.7.2 (doc 017): depois da apresentação de Havenfall, já com o controle, uma conversa curta em falas soltas (não
     * prende ninguém). Uma vez por jogador; a patrulha só confirma o que aconteceu com o ferido.
     */
    private static void cityTalk(ServerPlayer sp, JourneyData d) {
        int t = sp.getPersistentData().getInt(CITY_TALK);
        if (t <= 0 || Talk.busy(sp)) return;
        t += 5;
        switch (t) {
            case 61 -> say(sp, 3, "ohm.npc.tess", "ohm.fala.cidade.escuta");
            case 116 -> say(sp, 3, "%jogador", "ohm.fala.cidade.oque");
            case 171 -> say(sp, 3, "ohm.npc.tess", "ohm.fala.cidade.grilos");
            case 301 -> {
                if (d.has(JourneyData.F_RESCUED)) say(sp, 3, "ohm.npc.guarda", "ohm.fala.cidade.patrulha.resgate");
                else if (d.has(JourneyData.F_WRECK_MARKED)) say(sp, 3, "ohm.npc.guarda", "ohm.fala.cidade.patrulha.marca");
                t = -1;
            }
            default -> { }
        }
        sp.getPersistentData().putInt(CITY_TALK, t);
    }

    /**
     * Reencontro com Tess (0.6.6, doc 013 §4). Parte 1: chamado, reencontro e a escolha de uma pergunta. Parte 2:
     * a fivela bate na pedra, o fundo responde, a pancada sob os pés e a ordem de correr. O fim (mesmo sinal de
     * talk_end e "@dialogo_fim") grava F_REUNION, manda Tess para trás da pedra e só então agenda o chefe.
     */
    private static void reunion(ServerPlayer sp, Survivor tess) {
        int step = sp.getPersistentData().getInt(REUNION_STEP);
        if (!Talk.begin(sp, tess, () -> reunionDone(sp))) return;
        OhmMod.LOGGER.info("[OHM] reencontro com Tess começou (parte {})", step == 0 ? 1 : 2);
        reunionOpen.add(sp.getUUID());
        tess.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
        if (step >= 1) { reunionPart2(sp, tess); return; }
        say(sp, 0, "ohm.npc.tess", "ohm.fala.reenc2.1");
        say(sp, 0, "%jogador", "ohm.fala.reenc2.2");
        say(sp, 0, "ohm.npc.tess", "ohm.fala.reenc2.3");
        // Ela aponta a terra aberta até a pedra que surgiu na clareira.
        tess.getLookControl().setLookAt(Layout.NEEDLE.getX() + 0.5, Layout.NEEDLE.getY() + 2, Layout.NEEDLE.getZ() + 0.5);
        tess.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        Talk.ask(sp, 20, opt -> {
            sp.getPersistentData().putInt(REUNION_STEP, 1); // a pergunta foi confirmada: não volta à abertura
            say(sp, 0, "%jogador", opt == 0 ? "ohm.reenc2.pergunta.luz" : "ohm.reenc2.pergunta.bichos");
            say(sp, 0, "ohm.npc.tess", opt == 0 ? "ohm.fala.reenc2.luz" : "ohm.fala.reenc2.bichos");
            reunionPart2(sp, tess);
        }, "ohm.reenc2.pergunta.luz", "ohm.reenc2.pergunta.bichos");
    }

    private static void reunionPart2(ServerPlayer sp, Survivor tess) {
        // A fivela de bronze bate uma vez na pedra; uma pancada mais funda responde.
        say(sp, 0, "", "@pausa:10");
        say(sp, 0, "", "@fivela");
        say(sp, 0, "", "@pausa:16");
        say(sp, 0, "", "@batida");
        say(sp, 0, "", "@pausa:20");
        say(sp, 0, "%jogador", "ohm.fala.reenc2.4");
        say(sp, 0, "ohm.npc.tess", "ohm.fala.reenc2.5");
        say(sp, 0, "", "@pausa:12");
        say(sp, 0, "", "@batida_pes"); // outra pancada, agora sob os pés do viajante
        say(sp, 0, "", "@pausa:14");
        say(sp, 0, "ohm.npc.tess", "ohm.fala.reenc2.6");
        say(sp, 0, "", "@dialogo_fim");
    }

    private static void reunionDone(ServerPlayer sp) {
        reunionOpen.remove(sp.getUUID());
        sp.getPersistentData().remove(REUNION_STEP);
        JourneyData d = data(sp);
        if (d.has(JourneyData.F_REUNION)) return;
        set(sp, d = d.with(JourneyData.F_REUNION));
        if (sp.level() instanceof ServerLevel sl) {
            Survivor t = sl.getEntitiesOfClass(Survivor.class, sp.getBoundingBox().inflate(32), e -> e.role() == Survivor.Role.TESS)
                    .stream().findFirst().orElse(null);
            if (t != null) {
                // Cobertura: atrás da pedra, do lado oposto à fenda do chefe.
                Vec3 n = Vec3.atBottomCenterOf(Layout.NEEDLE), away = n.subtract(Layout.BOSS_FISSURE).multiply(1, 0, 1).normalize();
                Vec3 cover = n.add(away.scale(3.5));
                t.getNavigation().moveTo(cover.x, Layout.GROUND, cover.z, 1.5);
            }
        }
        // O primeiro gancho só depois de Tess correr: ~2,5 s.
        if (d.stage() == JourneyData.FREE && !d.has(JourneyData.F_BOSS_INTRO) && !bossTimer.containsKey(sp.getUUID())) {
            bossTimer.put(sp.getUUID(), 50);
        }
    }

    /** Tess ao alcance da conversa (o mesmo alcance em reencontro, retomada e fala do Núcleo). */
    private static Survivor tessNear(ServerLevel lvl, ServerPlayer sp) {
        return lvl.getEntitiesOfClass(Survivor.class, sp.getBoundingBox().inflate(Talk.OPEN_REACH),
                        e -> e.role() == Survivor.Role.TESS && e.isAlive() && e.distanceTo(sp) <= Talk.OPEN_REACH)
                .stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(sp))).orElse(null);
    }

    /** Conversa do Núcleo (com Tess, ou como lembrança quando tess == null). Grava F_CORE_HEARD só ao concluir. */
    private static void coreTalk(ServerPlayer sp, Survivor tess) {
        boolean kept = com.ohm.equip.Relics.has(sp, OhmItems.NUCLEO_ECO.get());
        if (!Talk.begin(sp, tess, () -> set(sp, data(sp).with(JourneyData.F_CORE_HEARD)))) return;
        say(sp, 0, "ohm.npc.tess", "ohm.fala.boss.fim.1");
        say(sp, 0, "ohm.npc.tess", "ohm.fala.boss.fim.2");
        say(sp, 0, "ohm.npc.tess", kept ? "ohm.fala.nucleo.guardar" : "ohm.fala.nucleo.chao");
    }

    /** Vitória e entrega individual do Núcleo: uma vez por jogador, presente ou não. */
    private static void grantVictory(ServerPlayer sp) {
        JourneyData d = data(sp);
        if (d.has(JourneyData.F_BOSS_DEFEATED)) return;
        set(sp, d.with(JourneyData.F_BOSS_DEFEATED).with(JourneyData.F_BOSS_FIGHT));
        // 0.6.5 (doc 011 §3): vitória e entrega separadas. O Núcleo fica pendente até chegar de fato.
        sp.setData(OhmAttachments.REWARDS, sp.getData(OhmAttachments.REWARDS) | CORE_PENDING);
        deliverRewards(sp);
        sp.heal(sp.getMaxHealth());
        Rest.milestone(sp, BlockPos.containing(Layout.road(Layout.CLEARING_X + 30, Layout.GROUND)), -90);
        say(sp, 1, "", "ohm.dica.boss.vencido");
        com.ohm.creature.Bestiary.settle(sp); // quem recebeu a vitória sem ver a queda também a tem no livro
        epilogue.put(sp.getUUID(), 60); // silêncio antes de Tess falar
    }

    static final int CORE_PENDING = 1, CORE_DONE = 2;

    /**
     * Entrega pendente do Núcleo, uma por jogador: bolsa ou, cheia, a guarda de peças protegidas (0.9.2; antes caía
     * aos pés). Entregue quer dizer que a peça já é dele, numa ou na outra; reconectar ou revisitar não duplica. Saves anteriores à 0.6.5 que já venceram
     * não recebem de novo (a ausência do item não prova que ele nunca foi entregue).
     */
    static void deliverRewards(ServerPlayer sp) {
        int r = sp.getData(OhmAttachments.REWARDS);
        if (r == 0 && data(sp).has(JourneyData.F_BOSS_DEFEATED)) { sp.setData(OhmAttachments.REWARDS, CORE_DONE); return; }
        if ((r & CORE_PENDING) == 0 || (r & CORE_DONE) != 0) return;
        if (!com.ohm.equip.Relics.has(sp, OhmItems.NUCLEO_ECO.get())) com.ohm.equip.Relics.give(sp, new net.minecraft.world.item.ItemStack(OhmItems.NUCLEO_ECO.get()));
        sp.setData(OhmAttachments.REWARDS, r | CORE_DONE);
    }

    private static void spawnTess(ServerLevel lvl) {
        for (Survivor s : lvl.getEntitiesOfClass(Survivor.class, new AABB(BlockPos.containing(Layout.TESS_CLEARING)).inflate(30))) {
            if (s.role() == Survivor.Role.TESS) return;
        }
        Survivor tess = OhmEntities.SURVIVOR.get().create(lvl);
        if (tess != null) {
            tess.setup(Survivor.Role.TESS, false); // 0.6.6: de pé na borda da estrada, não ajoelhada
            Vec3 at = tessSpot(lvl);
            tess.moveTo(at.x, at.y, at.z, 90, 0); // virada para −x: a curva de onde o viajante vem
            lvl.addFreshEntity(tess);
            tessRock(lvl, at);
        }
    }

    /**
     * 0.6.6 (doc 013 §4): Tess de pé na borda da estrada, na saída da última curva. Candidatos dos dois lados da
     * pista entre a curva e a clareira; cada um é olhado de quatro pontos da aproximação e vence o que mais pontos
     * enxergam (chão firme, cabeça livre). Nada é demolido. Sem candidato livre, procura um ponto transitável perto
     * da estrada; só em último caso a posição antiga da clareira.
     */
    private static Vec3 tessSpot(ServerLevel lvl) {
        double[] views = {Layout.CLEARING_X - 40, Layout.CLEARING_X - 30, Layout.CLEARING_X - 22, Layout.CLEARING_X - 14};
        Vec3 best = null;
        int bestSeen = 0;
        for (double cx = Layout.CLEARING_X - 6; cx <= Layout.CLEARING_X + 4; cx += 2) {
            for (double side : new double[] {3.2, -3.2, 4.5, -4.5}) {
                BlockPos feet = BlockPos.containing(cx, Layout.GROUND, Layout.roadZ(cx) + side);
                for (int dy = 2; dy >= -2; dy--) {
                    BlockPos f = feet.above(dy);
                    if (!lvl.getBlockState(f.below()).isSolid() || !lvl.getBlockState(f).isAir() || !lvl.getBlockState(f.above()).isAir()) continue;
                    Vec3 head = new Vec3(f.getX() + 0.5, f.getY() + 1.4, f.getZ() + 0.5);
                    int seen = 0;
                    for (double vx : views) {
                        Vec3 eye = Layout.road(vx, Layout.GROUND + 1.6);
                        var hit = lvl.clip(new net.minecraft.world.level.ClipContext(eye, head, net.minecraft.world.level.ClipContext.Block.VISUAL,
                                net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
                        if (hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS) seen++;
                    }
                    if (seen > bestSeen) { bestSeen = seen; best = new Vec3(head.x, f.getY(), head.z); }
                    break;
                }
            }
        }
        if (best != null) return best;
        // Ninguém enxerga: um ponto transitável qualquer na pista perto da curva (nunca a base obstruída).
        for (double cx = Layout.CLEARING_X - 8; cx <= Layout.CLEARING_X + 6; cx += 1) {
            BlockPos f = BlockPos.containing(Layout.road(cx, Layout.GROUND));
            if (lvl.getBlockState(f.below()).isSolid() && lvl.getBlockState(f).isAir() && lvl.getBlockState(f.above()).isAir())
                return new Vec3(f.getX() + 0.5, f.getY(), f.getZ() + 0.5);
        }
        return Layout.TESS_CLEARING;
    }

    /** A rocha baixa onde Tess apoia a mão: só em ar, do lado de fora da pista. */
    private static void tessRock(ServerLevel lvl, Vec3 at) {
        double side = Math.signum(at.z - Layout.roadZ(at.x));
        BlockPos r = BlockPos.containing(at.x + 0.8, at.y, at.z + side * 0.9);
        if (lvl.getBlockState(r).isAir() && lvl.getBlockState(r.below()).isSolid())
            lvl.setBlock(r, com.ohm.registry.OhmBlocks.AEVYR_SLATE_MOSSY.get().defaultBlockState(), 3);
    }

    private static void spawnFleer(ServerLevel lvl, double px) {
        Rastejante r = OhmEntities.RASTEJANTE.get().create(lvl);
        if (r != null) {
            // Traçado 8: a fenda do bloqueio fica longe; o fujão sai da mata logo à frente do viajante.
            Vec3 from = Layout.VERSION >= 8 ? Layout.road(px + 16, Layout.GROUND).add(0, 0, 9)
                    : new Vec3(Layout.FISSURE.x, Layout.GROUND, Layout.FISSURE.z);
            r.moveTo(from.x, from.y, from.z, 0, 0);
            r.setPersistenceRequired();
            lvl.addFreshEntity(r);
            r.emergeAndFlee(Layout.road(from.x + 3, Layout.GROUND).add(0, 0, -11));
        }
    }

    private static void spawnDevourer(ServerLevel lvl) {
        if (!lvl.getEntitiesOfClass(Devorador.class, new AABB(BlockPos.containing(Layout.BOSS_FISSURE)).inflate(40)).isEmpty()) {
            return;
        }
        Devorador dv = OhmEntities.DEVORADOR.get().create(lvl);
        if (dv != null) {
            dv.moveTo(Layout.BOSS_FISSURE.x, Layout.GROUND - 6, Layout.BOSS_FISSURE.z, 200, 0);
            dv.setPersistenceRequired();
            lvl.addFreshEntity(dv);
        }
    }

    @SubscribeEvent
    public static void bossDeath(LivingDeathEvent event) {
        if (com.ohm.yard.Yard.owns(event.getEntity())) return;
        if (!(event.getEntity() instanceof Devorador dv) || !(dv.level() instanceof ServerLevel lvl)) {
            return;
        }
        WorldFlags.get(lvl.getServer()).setBossDefeated();
        for (ServerPlayer sp : lvl.getPlayers(p -> p.distanceTo(dv) < 64 || data(p).has(JourneyData.F_BOSS_INTRO))) {
            grantVictory(sp);
        }
        // O último eco falha: um pulso que não se completa, grave e fraco.
        lvl.playSound(null, dv.blockPosition(), com.ohm.registry.OhmSounds.DEVOURER_PULSE.get(), net.minecraft.sounds.SoundSource.HOSTILE, 1.6f, 0.42f);
    }

    // ------------------------------------------------------------------ conexão
    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        Tutorial.forget(sp); // o que era da conexão anterior não vale mais
        for (ServerPlayer other : sp.server.getPlayerList().getPlayers()) {
            OhmProfile op = other.getData(OhmAttachments.PROFILE);
            if (op.confirmed()) {
                PacketDistributor.sendToPlayer(sp, new Payloads.ProfileSync(other.getUUID(), op));
            }
        }
        OhmProfile mine = sp.getData(OhmAttachments.PROFILE);
        if (mine.confirmed()) {
            PacketDistributor.sendToAllPlayers(new Payloads.ProfileSync(sp.getUUID(), mine));
        }
        JourneyData d = data(sp);
        if (d.stage() >= JourneyData.CREATION && !com.ohm.yard.TestWorld.is(sp.server)) { // o mundo da Arena não tem estrada nem cidade
            ServerLevel lvl = eldhollow(sp);
            if (lvl != null) {
                SceneBuilder.ensure(lvl); // acrescenta o que versões novas trouxerem ao cenário e fixa o traçado
                syncLayout(sp, lvl);
                if (d.stage() >= JourneyData.FREE && d.has(JourneyData.F_HAVENFALL)) Havenfall.openGate(lvl);
            }
            if (d.stage() >= JourneyData.FREE) campaignRules(sp);
        }
        // Reconexão depois do reencontro e antes do chefe: F_REUNION fica (a conversa não se repete); o tick agenda o
        // chefe uma vez. Reconexão no meio da conversa: a parte confirmada (ohm_reunion_step) decide de onde retomar.
        // Save da 0.1.0: a fatia acabava na entrada do Devorador; agora a luta continua dali.
        if (d.stage() == JourneyData.END && !d.has(JourneyData.F_BOSS_DEFEATED)) {
            d = d.stage(JourneyData.FREE).with(JourneyData.F_BOSS_FIGHT);
            sp.setData(OhmAttachments.JOURNEY, d);
        }
        sync(sp);
        // Reconexão: nunca repetir a cena inteira nem a confirmação.
        if (d.stage() == JourneyData.CREATION) {
            seatStage(sp);
            PacketDistributor.sendToPlayer(sp, new Payloads.Cine("creation"));
        } else if (d.stage() == JourneyData.RIDE) {
            wake(sp, true);
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            bossTimer.remove(sp.getUUID());
            if (sp.getVehicle() instanceof Seat s) {
                sp.stopRiding();
                s.discard();
            }
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && data(sp).stage() >= JourneyData.FREE) {
            sync(sp);
            JourneyData d = data(sp);
            if (d.has(JourneyData.F_BOSS_INTRO) && !d.has(JourneyData.F_BOSS_DEFEATED) && sp.level() instanceof ServerLevel lvl) {
                for (Devorador dv : lvl.getEntitiesOfClass(Devorador.class, new AABB(BlockPos.containing(Layout.BOSS_FISSURE)).inflate(64))) {
                    dv.resetFight();
                }
                say(sp, 1, "", "ohm.dica.boss.recomeco");
            } else {
                say(sp, 1, "", "ohm.dica.checkpoint");
            }
        }
    }
}
