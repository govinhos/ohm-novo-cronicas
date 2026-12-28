package com.ohm.client.hud;

import com.ohm.OhmMod;
import com.ohm.client.cinema.Cinema;
import com.ohm.net.Payloads;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Falas e avisos na tela. Tipos: 0 = fala de conversa (fila, texto revelado aos poucos, nunca expira:
 * o jogador completa e avança), 1 = aviso curto (combate, some sozinho, não rouba câmera nem clique),
 * 2 = dica de controle (canto). Textos sempre por chave de tradução.
 *
 * <p>Controle da leitura: Enter, clique ou a tecla "Avançar fala" (configurável). Uma pressão completa a
 * linha em revelação; com a linha completa, uma pressão avança uma fala. Depois da última, a conversa fecha
 * e o servidor é avisado ({@code talk_end}). O clique que abriu e o que fechou são consumidos até o botão
 * ser solto, para não atacar nem abrir outro NPC.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Subtitles {
    private static final class Line {
        final int kind;
        final String speaker, key;
        long start;
        String text;
        int[] times;      // ms em que cada caractere aparece
        boolean complete;
        long nextVoice;
        int voiceAt;      // caractere em que a próxima voz pode entrar

        Line(int kind, String speaker, String key) {
            this.kind = kind;
            this.speaker = speaker;
            this.key = key;
        }
    }

    public static final KeyMapping ADVANCE = new KeyMapping("ohm.tecla.avancar", com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_ENTER, "ohm.tecla.categoria");

    private static final Deque<Line> dialogue = new ArrayDeque<>();
    private static Line notice, hint, bark;
    /** Conversa aberta pelo servidor (0 = nenhuma) e o interlocutor (id de entidade). */
    private static int session, partner = -1;

    /** Sessão de conversa aberta no cliente (0 = nenhuma). */
    public static int sessionId() { return session; }
    /** Tentativa válida de conversa já enviada ao servidor: o boneco para no mesmo quadro (0.6.1). */
    private static int pending = -1;
    private static long pendingAt;
    /** 0.7.1 (doc 016 P0·1): identificador do pedido em curso; resposta de outro pedido é ignorada. */
    private static int reqSeq, pendingReq;
    /** O botão que abriu o pedido ainda está seguro: a guarda do Epic Fight não pode disparar até ele ser solto. */
    private static boolean guardHold;
    /** Depois da conversa, as teclas de andar ainda seguradas precisam ser soltas e pressionadas de novo. */
    private static boolean holdRelease;
    private static net.minecraft.client.multiplayer.ClientLevel lockLevel;
    private static boolean waitRelease;
    private static long sessionAt;

    private Subtitles() {}

    /**
     * 0.6.4 (doc 010): dicas citam as teclas mapeadas de verdade. {pocao}, {ataque}, {esquiva}, {modo} e {usar}
     * viram o nome da tecla atual; sem Epic Fight, {esquiva} e {modo} dizem como habilitar.
     */
    public static Component keyed(String key) {
        return Component.literal(fill(Component.translatable(key).getString()));
    }

    /** Troca as marcas de tecla de um texto pronto. */
    static String fill(String s) {
        if (s.indexOf('{') < 0) return s;
        net.minecraft.client.Options o = net.minecraft.client.Minecraft.getInstance().options;
        s = s.replace("{pocao}", name(com.ohm.client.OhmClient.DRINK))
             .replace("{troca}", name(com.ohm.client.QuickSwap.SWAP))
             .replace("{ataque}", name(o.keyAttack))
             .replace("{usar}", name(o.keyUse))
             .replace("{guarda}", efMapping("guard") != null ? name(efMapping("guard")) : name(o.keyUse))
             .replace("{apoio}", name(com.ohm.client.QuickSwap.SUPPORT))
             .replace("{ombro}", name(com.ohm.client.ShoulderCam.SWAP))
             .replace("{guia}", name(com.ohm.client.ClientGuild.GUIDE))
             .replace("{mapa}", name(com.ohm.client.map.Tracker.MAP))
             .replace("{amostra}", name(com.ohm.client.SampleInput.COMPARE))
             .replace("{montaria}", name(com.ohm.client.ClientGuild.MOUNT))
             .replace("{ficha}", name(o.keyInventory))
             .replace("{correr}", name(o.keySprint))
             .replace("{descer}", name(o.keyShift))
             .replace("{pular}", name(o.keyJump))
             .replace("{alvo}", com.ohm.compat.Compat.epicFight() ? name(com.ohm.client.LockOn.TARGET) : net.minecraft.network.chat.Component.translatable("ohm.tecla.sem_alvo").getString())
             .replace("{esquerda}", name(net.minecraft.client.Minecraft.getInstance().options.keyLeft))
             .replace("{direita}", name(net.minecraft.client.Minecraft.getInstance().options.keyRight))
             .replace("{tecnica}", name(com.ohm.client.OhmClient.TECHNIQUE))
             .replace("{esquiva}", efKey("dodge", "ohm.tecla.sem_esquiva"))
             .replace("{manifesta1}", name(com.ohm.client.AethrKeys.KEYS[0]))
             .replace("{manifesta2}", name(com.ohm.client.AethrKeys.KEYS[1]))
             .replace("{manifesta3}", name(com.ohm.client.AethrKeys.KEYS[2]))
             .replace("{manifesta4}", name(com.ohm.client.AethrKeys.KEYS[3]))
             .replace("{manifesta5}", name(com.ohm.client.AethrKeys.KEYS[4]))
             .replace("{colher}", name(com.ohm.client.AethrKeys.GATHER))
             .replace("{modo}", efKey("switch", "ohm.tecla.sem_modo"));
        return s;
    }

    private static String name(net.minecraft.client.KeyMapping k) {
        return "[" + k.getTranslatedKeyMessage().getString() + "]";
    }

    /**
     * Tecla do Epic Fight pelo identificador exato (0.6.5, doc 011 §1: nada de busca parcial por "switch").
     * Os nomes da 21.17.3.1 são conferidos em ordem; se nenhum existir, a dica cita o padrão do mod.
     */
    public static net.minecraft.client.KeyMapping efMapping(String part) {
        // 0.7.0: ids conferidos no jar do Epic Fight 21.17.3.1 (EpicFightKeyMappings).
        String[] ids = switch (part) {
            case "dodge" -> new String[] {"key.epicfight.dodge"};
            case "guard" -> new String[] {"key.epicfight.guard"};
            case "innate" -> new String[] {"key.epicfight.weapon_innate_skill"};
            case "attack" -> new String[] {"key.epicfight.attack"};
            case "lock_on" -> new String[] {"key.epicfight.lock_on"};
            default -> new String[] {"key.epicfight.switch_mode", "key.epicfight.toggle_mode", "key.epicfight.mode"};
        };
        for (String id : ids) {
            for (net.minecraft.client.KeyMapping k : net.minecraft.client.Minecraft.getInstance().options.keyMappings) {
                if (k.getName().equals(id)) return k;
            }
        }
        return null;
    }

    private static String efKey(String part, String fallback) {
        net.minecraft.client.KeyMapping k = efMapping(part);
        if (k != null) return name(k);
        if (com.ohm.compat.Compat.epicFight()) return part.equals("dodge") ? "[Alt esquerdo]" : part.equals("lock_on") ? "[X]" : "[R]"; // padrão do mod
        return Component.translatable(fallback).getString();
    }

    public static void say(int kind, String speaker, String key) {
        if (key.equals("ohm.tut.equipar") && com.ohm.compat.EpicFightBridge.isCombat()) return; // já em combate: pula
        // 0.6.7 (doc 014 §1): na prontidão não existe troca manual; a dica ensina o ataque com a arma.
        if (key.equals("ohm.tut.equipar") && com.ohm.client.Controls.combatLocked()) key = "ohm.tut.equipar.prontidao";
        if (kind == 2 && LessonHud.takes(key)) return; // resposta ao golpe: aparece no centro, onde o jogador está olhando
        Line l = new Line(kind, speaker, key);
        switch (kind) {
            case 0 -> {
                if (dialogue.size() < 40) dialogue.add(l);
                awaitAt = 0; // a resposta da escolha chegou
            }
            case 1 -> { l.start = now(); notice = l; }
            case 3 -> { Voices.cut(); begin(l, now()); bark = l; } // 0.10.36: a fala de combate também soa inteira, sílaba a sílaba
            default -> { l.start = now(); hint = l; }
        }
    }

    /** O servidor abriu (id > 0) ou encerrou (entity = -1) uma conversa com um NPC. */
    public static void talk(int id, int entity) {
        if (entity == -1) {
            if (id == session || id == 0) {
                session = 0;
                partner = -1;
                dialogue.clear();
                Voices.cut();
                waitRelease = true;
                holdRelease = true;
                pending = -1;
                Cinema.talkEnded();
            }
            return;
        }
        session = id;
        partner = entity;
        pending = -1;
        sessionAt = now();
        shownLines = 0;
        waitRelease = true;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            // O boneco para: sem impulso de corrida ou pulo, e virado para o NPC.
            mc.player.setDeltaMovement(0, Math.min(0, mc.player.getDeltaMovement().y), 0);
            mc.player.setSprinting(false);
            mc.options.keyUp.setDown(false);
            mc.options.keyDown.setDown(false);
            mc.options.keyLeft.setDown(false);
            mc.options.keyRight.setDown(false);
            mc.options.keyJump.setDown(false);
            net.minecraft.world.entity.Entity e = mc.level == null ? null : mc.level.getEntity(entity);
            if (e != null) mc.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, e.getEyePosition());
        }
        if (entity >= 0) Cinema.talkStarted(entity);
    }

    public static int partner() {
        return session != 0 ? partner : -1;
    }

    /** Alvo que prende o movimento: a conversa aberta ou o pedido ainda sem resposta (até 1 s, espera única). */
    public static int lockTarget() {
        if (session != 0) return partner;
        if (pending >= 0 && now() - pendingAt < 1000) return pending;
        pending = -1;
        return -1;
    }

    /** Teclas de andar seguradas desde antes do fim da conversa ainda não valem. */
    public static boolean holdRelease() {
        if (!holdRelease) return false;
        Minecraft mc = Minecraft.getInstance();
        long win = mc.getWindow().getWindow();
        for (net.minecraft.client.KeyMapping k : new net.minecraft.client.KeyMapping[] {mc.options.keyUp, mc.options.keyDown,
                mc.options.keyLeft, mc.options.keyRight, mc.options.keyJump, mc.options.keySprint}) {
            com.mojang.blaze3d.platform.InputConstants.Key key = k.getKey();
            boolean held = key.getType() == com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM
                    ? com.mojang.blaze3d.platform.InputConstants.isKeyDown(win, key.getValue())
                    : key.getType() == com.mojang.blaze3d.platform.InputConstants.Type.MOUSE
                    && GLFW.glfwGetMouseButton(win, key.getValue()) == GLFW.GLFW_PRESS;
            if (held) return true;
        }
        holdRelease = false;
        return false;
    }

    /**
     * Pode ser um interlocutor? Sobrevivente ou morador sob a mira, vivo, perto, visível e com o balão de conversa
     * (0.7.1: fora disso o botão direito continua sendo a guarda).
     */
    private static int talkableUnderCrosshair(Minecraft mc) {
        var who = com.ohm.client.Aim.npcUnder(); // 0.8.0: o mesmo alvo do balão e do contorno
        if (who != null && mc.player != null && who.distanceTo(mc.player) < 6 && mc.player.hasLineOfSight(who)) return who.getId();
        return -1;
    }

    /** Pode pedir conversa agora (sem cena, menu, conversa ou pedido em curso)? */
    private static boolean canAsk(Minecraft mc) {
        return mc.player != null && mc.screen == null && !Cinema.active() && session == 0 && dialogue.isEmpty() && !waitRelease
                && lockTarget() < 0 && com.ohm.client.ClientState.inCampaign();
    }

    /** Um clique = um pedido: prende o boneco, segura a guarda até soltar o botão e manda só o nosso pacote. */
    private static void ask(Minecraft mc, int target) {
        pending = target;
        pendingReq = ++reqSeq;
        pendingAt = now();
        lockLevel = mc.level;
        waitRelease = true;
        guardHold = true;
        if (mc.player.onGround()) mc.player.setDeltaMovement(0, mc.player.getDeltaMovement().y, 0);
        mc.player.setSprinting(false);
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.ohm.net.Payloads.TalkReq(pendingReq, target));
    }

    /** Resposta do servidor: recusa solta o movimento na hora (o botão ainda precisa ser solto para a guarda voltar). */
    public static void talkAnswer(int req, boolean ok) {
        if (req != pendingReq) return; // resposta de um pedido antigo
        if (!ok) pending = -1;
        if (Boolean.getBoolean("ohm.debug")) com.ohm.OhmMod.LOGGER.info("[OHM] conversa: pedido {} {}", req, ok ? "aceito" : "recusado");
    }

    /**
     * 0.7.1: o botão direito chega aqui antes de virar guarda do Epic Fight ou uso vanilla. Com interlocutor elegível
     * sob a mira, o clique inteiro é do NPC (o evento é cancelado, nada de guarda nem chamada vanilla duplicada).
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void mouse(InputEvent.MouseButton.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getAction() != GLFW.GLFW_PRESS || mc.player == null || !com.ohm.client.ClientState.inCampaign()) return;
        com.mojang.blaze3d.platform.InputConstants.Key use = mc.options.keyUse.getKey();
        if (use.getType() != com.mojang.blaze3d.platform.InputConstants.Type.MOUSE || use.getValue() != event.getButton()) return;
        if (lockTarget() >= 0 && session == 0) { // pedido já a caminho: repetição não vira guarda
            event.setCanceled(true);
            return;
        }
        if (!canAsk(mc)) return;
        int t = talkableUnderCrosshair(mc);
        if (t < 0) return; // sem NPC elegível: o botão segue para a guarda
        event.setCanceled(true);
        ask(mc, t);
    }

    /** Guarda presa enquanto o botão do pedido não for solto (vale também para tecla de teclado no uso). */
    private static void holdGuard(Minecraft mc) {
        if (!guardHold) return;
        com.mojang.blaze3d.platform.InputConstants.Key use = mc.options.keyUse.getKey();
        long win = mc.getWindow().getWindow();
        boolean down = use.getType() == com.mojang.blaze3d.platform.InputConstants.Type.MOUSE
                ? GLFW.glfwGetMouseButton(win, use.getValue()) == GLFW.GLFW_PRESS
                : use.getType() == com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM && com.mojang.blaze3d.platform.InputConstants.isKeyDown(win, use.getValue());
        if (!down) {
            guardHold = false;
            return;
        }
        net.minecraft.client.KeyMapping g = efMapping("guard");
        if (g != null) {
            g.setDown(false);
            while (g.consumeClick()) { /* descarta */ }
        }
        mc.options.keyUse.setDown(false);
        while (mc.options.keyUse.consumeClick()) { /* descarta */ }
    }

    /** Há conversa (de NPC ou de cena) esperando o jogador. */
    public static boolean inConversation() {
        return session != 0 || !dialogue.isEmpty();
    }

    public static void clear() {
        Voices.cut();
        dialogue.clear();
        notice = null;
        hint = null;
        bark = null;
        if (session != 0) closeSession(false);
    }

    private static void closeSession() {
        closeSession(true);
    }

    /** Conclusão (o jogador leu até o fim: grava marcos) ou cancelamento (alvo perdido, cena pulada: não grava). */
    private static void closeSession(boolean completed) {
        int id = session;
        session = 0;
        partner = -1;
        waitRelease = true;
        if (Minecraft.getInstance().getConnection() != null)
            PacketDistributor.sendToServer(new Payloads.Action(completed ? "talk_end" : "talk_cancel", id));
        Cinema.talkEnded();
    }

    private static long now() {
        return System.currentTimeMillis();
    }

    private static long duration(Line l) {
        return l.kind == 1 ? 3200 : 7000;
    }

    /** Quem trata os marcadores da fila ("@fim", "@som:x"): recebe o texto depois do "@". */
    public static java.util.function.Consumer<String> markerHandler = k -> { };

    /** Pressão do jogador: completa a linha em revelação ou avança uma fala. */
    public static void advance() {
        Line d = dialogue.peek();
        if (d == null || d.key.startsWith("@") || d.start == 0 || now() - d.start < 120) return;
        Voices.cut();
        if (!d.complete) {
            d.complete = true;
            return;
        }
        dialogue.poll();
        shownLines++;
        if (session != 0 && !hasSpeech()) closeSession();
    }

    private static boolean hasSpeech() {
        for (Line l : dialogue) if (!l.key.startsWith("@") || l.key.startsWith("@escolha:")) return true;
        return false;
    }

    /** Quando o jogador escolheu e a resposta do servidor ainda não chegou (a sessão não fecha nesse intervalo). */
    private static long awaitAt;

    /** O jogador escolheu a opção {@code option}: some da fila e vai para o servidor validar. */
    /** Menu de escolha vindo do servidor (pacote próprio): entra na fila depois das falas já recebidas. */
    public static void menu(int sessionId, int choiceId, java.util.List<String> keys) {
        if (sessionId != session || keys.isEmpty()) return; // sessão antiga ou cancelada: ignora
        say(0, "", "@escolha:" + choiceId + "|" + String.join("|", keys));
    }

    public static void choose(int choiceId, int option) {
        Line d = dialogue.peek();
        if (d == null || !d.key.startsWith("@escolha:" + choiceId + "|")) return;
        dialogue.poll();
        if (session == 0) {
            // Conversa de cena (carruagem): sem consequência gravada, o roteiro local segue pela opção.
            localChoice.accept(choiceId, option);
            return;
        }
        awaitAt = now();
        waitRelease = true;
        PacketDistributor.sendToServer(new Payloads.Action("choice:" + session + ":" + choiceId, option));
    }

    /** Quem trata escolhas de conversas de cena (sem sessão no servidor). */
    public static java.util.function.BiConsumer<Integer, Integer> localChoice = (a, b) -> { };

    /** Esc na escolha: encerra a conversa sem decidir (nenhuma consequência é gravada). */
    public static void cancelChoice() {
        if (session == 0) {
            // Em cena não há como sair sem resposta: reabre a escolha (nada é decidido pelo jogador).
            return;
        }
        dialogue.clear();
        Voices.cut();
        if (session != 0) closeSession(false);
    }

    private static int shownLines;

    /** Chave da fala atual ("" se não há fala). */
    public static String currentLineKey() {
        Line d = dialogue.peek();
        return d == null ? "" : d.key;
    }

    /** Quem fala agora ("" entre falas). */
    public static String currentSpeaker() {
        Line d = dialogue.peek();
        return d == null || d.key.startsWith("@") ? "" : d.speaker;
    }

    /** Quantas falas já passaram nesta conversa (alterna o enquadramento). */
    public static int lineIndex() {
        return shownLines;
    }

    public static boolean speaking() {
        return !dialogue.isEmpty();
    }

    // ------------------------------------------------------------------ revelação
    private static void begin(Line d, long t) {
        d.start = t;
        d.text = keyed(d.key).getString(); // 0.9.1: a fala também cita as teclas do perfil
        d.times = new int[d.text.length()];
        int ms = 0;
        for (int i = 0; i < d.text.length(); i++) {
            d.times[i] = ms;
            char c = d.text.charAt(i);
            ms += switch (c) {
                case '.', '!', '?', '…' -> 260;
                case ',', ';', ':', '—' -> 150;
                case ' ' -> 34;
                default -> 26;
            };
        }
        d.nextVoice = t;
        d.voiceAt = 0;
    }

    private static int revealed(Line d, long t) {
        if (d.complete) return d.text.length();
        long age = t - d.start;
        int n = 0;
        while (n < d.times.length && d.times[n] <= age) n++;
        if (n >= d.text.length()) {
            d.complete = true;
            Voices.cut();
        }
        return n;
    }

    /** Encadeia grupos de sílabas no ritmo das palavras; cala nas pausas de pontuação. */
    private static void voice(Line d, int shown, long t) {
        if (d.complete || t < d.nextVoice || shown < d.voiceAt || shown >= d.text.length()) return;
        char prev = shown > 0 ? d.text.charAt(shown - 1) : ' ';
        if (".!?…,;:".indexOf(prev) >= 0) return; // respira na pontuação
        String rest = d.text.substring(shown);
        int wordEnd = rest.indexOf(' ');
        boolean last = d.text.trim().endsWith("?") && (wordEnd < 0 || shown > d.text.length() * 0.7);
        float pitch = 0.94f + ((shown * 7 + d.key.length()) % 13) / 100f;
        Voices.group(d.speaker, last, pitch);
        d.nextVoice = t + 230 + (shown * 37 % 70);
        d.voiceAt = shown + 2;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void render(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui && !Cinema.active()) return;
        GuiGraphics g = event.getGuiGraphics();
        Font font = mc.font;
        int w = g.guiWidth(), h = g.guiHeight();
        long t = now();
        g.pose().pushPose();
        g.pose().translate(0, 0, 500);
        Line d = dialogue.peek();
        // Marcadores: "@pausa:N" (N ticks de silêncio) e "@x" (avisa quem escuta, sem mostrar nada).
        while (d != null && d.key.startsWith("@")) {
            if (d.start == 0) d.start = t;
            if (d.key.startsWith("@escolha:")) {
                // Escolha: fica no topo da fila até o jogador decidir (ChoiceScreen).
                Minecraft mc0 = Minecraft.getInstance();
                if (!(mc0.screen instanceof ChoiceScreen) && mc0.screen == null) {
                    String[] parts = d.key.substring(9).split("\\|");
                    try {
                        String[] opts = java.util.Arrays.copyOfRange(parts, 1, parts.length);
                        mc0.setScreen(new ChoiceScreen(Integer.parseInt(parts[0]), opts));
                    } catch (RuntimeException ex) {
                        dialogue.poll();
                    }
                }
                break;
            }
            if (d.key.startsWith("@pausa:")) {
                long ms = Long.parseLong(d.key.substring(7)) * 50L;
                if (t - d.start < ms) break;
                dialogue.poll();
            } else {
                dialogue.poll();
                markerHandler.accept(d.key.substring(1));
            }
            d = dialogue.peek();
        }
        if (d != null && d.key.startsWith("@")) d = null;
        if (d == null && session != 0 && dialogue.isEmpty() && t - sessionAt > 600 && (awaitAt == 0 || t - awaitAt > 2500)) closeSession();
        if (d != null) {
            if (d.start == 0) begin(d, t);
            int shown = revealed(d, t);
            voice(d, shown, t);
            float a = Mth.clamp((t - d.start) / 200f, 0f, 1f);
            int y = h - (Cinema.active() ? 46 : 78);
            int wrap = Math.min(320, w - 40);
            List<FormattedCharSequence> full = font.split(Component.literal(d.text), wrap);
            List<FormattedCharSequence> lines = font.split(Component.literal(d.text.substring(0, shown)), wrap);
            int boxW = 0;
            for (FormattedCharSequence s : full) boxW = Math.max(boxW, font.width(s));
            int top = y - (full.size() - 1) * 10 - (d.speaker.isEmpty() ? 0 : 11);
            // Retrato do falante à esquerda do nome e do texto (troca junto com o nome e a voz).
            net.minecraft.world.entity.LivingEntity who = d.speaker.isEmpty() ? null : Portrait.speaker(d.speaker, partner);
            int pw = who != null ? Portrait.SIZE + 8 : 0;
            int boxTop = Math.min(top - 5, y + 13 - Portrait.SIZE - 6);
            if (pw == 0) boxTop = top - 5;
            int bx0 = w / 2 - (boxW + pw) / 2 - 8, bx1 = w / 2 + (boxW + pw) / 2 + 8;
            g.fill(bx0, boxTop, bx1, y + 13, alpha(0x000000, a * 0.55f));
            if (who != null) Portrait.draw(g, bx0 + 6, boxTop + 3, who, a);
            int left = w / 2 - (boxW + pw) / 2 + pw;
            if (!d.speaker.isEmpty()) {
                Component sp = d.speaker.equals("%jogador") ? Component.literal(playerName())
                        : Component.translatable(d.speaker);
                g.drawString(font, sp, pw > 0 ? left : w / 2 - font.width(sp) / 2, top, alpha(0xC5904B, a), false);
                top += 11;
            }
            for (FormattedCharSequence s : lines) {
                g.drawString(font, s, left, top, alpha(0xF5E6C3, a), false);
                top += 10;
            }
            if (d.complete) {
                // Indicador discreto de avanço: um triângulo que respira no canto da caixa.
                float pulse = 0.45f + 0.35f * Mth.sin((t % 1200) / 1200f * Mth.TWO_PI);
                int ix = w / 2 + (boxW + pw) / 2 + 2, iy = y + 7 + (int) (pulse * 2);
                g.fill(ix - 3, iy, ix + 2, iy + 1, alpha(0xC5904B, pulse));
                g.fill(ix - 2, iy + 1, ix + 1, iy + 2, alpha(0xC5904B, pulse));
                g.fill(ix - 1, iy + 2, ix, iy + 3, alpha(0xC5904B, pulse));
            }
        }
        if (notice != null) {
            long age = t - notice.start;
            if (age > duration(notice)) notice = null;
            else {
                float a = fade(age, duration(notice));
                int y = h / 3;
                for (FormattedCharSequence c : font.split(keyed(notice.key), Math.min(w - 40, 300))) {
                    g.drawString(font, c, w / 2 - font.width(c) / 2, y, alpha(0xE8DCC0, a), true);
                    y += 10;
                }
            }
        }
        if (bark != null) {
            // Fala curta de combate: some sozinha, não pede clique nem câmera.
            long dur = 2400 + Component.translatable(bark.key).getString().length() * 45L;
            long age = t - bark.start;
            if (age > dur || d != null) bark = d != null ? null : bark;
            if (bark != null && age <= dur) {
                float a = fade(age, dur);
                int y = h / 4;
                Component sp = bark.speaker.equals("%jogador") ? Component.literal(playerName()) : Component.translatable(bark.speaker);
                Component line = Component.translatable(bark.key);
                g.drawString(font, sp, w / 2 - font.width(sp) / 2, y, alpha(0xC5904B, a), true);
                int yy = y + 11;
                for (FormattedCharSequence c : font.split(line, Math.min(w - 40, 300))) {
                    g.drawString(font, c, w / 2 - font.width(c) / 2, yy, alpha(0xF5E6C3, a), true);
                    yy += 10;
                }
            } else bark = null;
        }
        if (hint != null && d == null) {
            long age = t - hint.start;
            if (age > duration(hint)) hint = null;
            else {
                float a = fade(age, duration(hint));
                List<FormattedCharSequence> lines = font.split(keyed(hint.key), 190);
                int x = 10, y = h / 2 - 20;
                g.fill(x - 4, y - 5, x + 194, y + lines.size() * 10 + 3, alpha(0x0B0E14, a * 0.7f));
                g.fill(x - 4, y - 5, x - 2, y + lines.size() * 10 + 3, alpha(0xA58AF0, a));
                for (FormattedCharSequence s : lines) {
                    g.drawString(font, s, x + 2, y, alpha(0xE8DCC0, a), false);
                    y += 10;
                }
            }
        } else if (hint != null) {
            hint.start = t - 300; // a dica espera a conversa terminar
        }
        g.pose().popPose();
    }

    private static String playerName() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return "Viajante";
        com.ohm.profile.OhmProfile p = com.ohm.client.ClientState.profileOf(mc.player.getUUID());
        return p == null || p.name().isBlank() ? mc.player.getName().getString() : p.name();
    }

    private static float fade(long age, long dur) {
        return Mth.clamp(Math.min(age / 250f, (dur - age) / 400f), 0f, 1f);
    }

    public static int alpha(int rgb, float a) {
        return ((int) (Mth.clamp(a, 0, 1) * 255) << 24) | (rgb & 0xFFFFFF);
    }

    // ------------------------------------------------------------------ entrada
    /** Tecla "Avançar fala" (Enter por padrão, configurável em Controles). */
    @SubscribeEvent
    public static void keys(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (waitRelease && mc.getWindow() != null) {
            long win = mc.getWindow().getWindow();
            if (GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) != GLFW.GLFW_PRESS
                    && GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) != GLFW.GLFW_PRESS) waitRelease = false;
        }
        while (ADVANCE.consumeClick()) {
            if (mc.screen == null) advance();
        }
        if (bark != null && !bark.complete && dialogue.isEmpty() && !mc.isPaused()) voice(bark, revealed(bark, now()), now());
        holdGuard(mc);
        // 0.7.1: pedido sem conversa perde o alvo (sumiu ou longe): solta na hora.
        if (pending >= 0 && session == 0 && mc.level != null && mc.player != null) {
            net.minecraft.world.entity.Entity pe = mc.level.getEntity(pending);
            if (pe == null || !pe.isAlive() || pe.distanceTo(mc.player) > 7) pending = -1;
        }
        // Morte ou troca de mundo: solta o bloqueio pendente e encerra a conversa.
        if ((pending >= 0 || session != 0) && (mc.player == null || !mc.player.isAlive() || (lockLevel != null && mc.level != lockLevel && session == 0))) {
            pending = -1;
            if (session != 0) {
                dialogue.clear();
                closeSession(false);
                Voices.cut();
            }
        }
        // Perda do interlocutor (sumiu, outro mundo, longe demais): encerra sem duplicar nada.
        if (session != 0 && partner >= 0 && mc.level != null && mc.player != null) {
            net.minecraft.world.entity.Entity e = mc.level.getEntity(partner);
            if (e == null || !e.isAlive() || e.distanceTo(mc.player) > com.ohm.campaign.Talk.REACH - 2 || !mc.player.isAlive()) {
                dialogue.clear();
                closeSession(false);
                Voices.cut();
            }
        }
    }

    /** Clique durante uma cena: avança uma vez por pressão (segurar não repete). */
    public static void click() {
        if (!waitRelease) {
            advance();
            waitRelease = true;
        }
    }

    /** Durante a conversa (ou até soltar o botão que a abriu/fechou) o clique não ataca nem abre outro NPC. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void clicks(InputEvent.InteractionKeyMappingTriggered event) {
        if (Cinema.active()) return; // as cenas tratam o clique (Cinema.lockUse)
        Minecraft mc = Minecraft.getInstance();
        if (session == 0 && dialogue.isEmpty() && !waitRelease) {
            if (lockTarget() >= 0) {
                // Já há um pedido a caminho do servidor: ignora repetições, ataques e outros alvos.
                event.setCanceled(true);
                event.setSwingHand(false);
                return;
            }
            int t = event.isUseItem() ? talkableUnderCrosshair(mc) : -1;
            if (t >= 0) {
                // 0.7.1: só o nosso pedido vai ao servidor (a chamada vanilla é cancelada, sem duplicar).
                event.setCanceled(true);
                event.setSwingHand(false);
                ask(mc, t);
            }
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        if (!waitRelease && !event.isPickBlock()) {
            advance();
            waitRelease = true;
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        Voices.cut();
        dialogue.clear();
        notice = null;
        hint = null;
        bark = null;
        session = 0;
        partner = -1;
        com.ohm.client.ClientState.reset();
    }
}
