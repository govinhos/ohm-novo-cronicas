package com.ohm.campaign;

import com.ohm.OhmMod;
import com.ohm.entity.Rastejante;
import com.ohm.registry.OhmAttachments;
import com.ohm.registry.OhmEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Tutorial jogável da estrada de Eldhollow (0.6.4, doc 010 §4). Aprende-se andando do destroço até a clareira:
 * cada etapa é um balão curto, um de cada vez, sem roubar câmera nem controle, com as teclas reais do jogador
 * ({pocao}, {ataque}, {esquiva}, {modo} são trocadas no cliente). O progresso é individual (anexo TUTORIAL) e
 * as dicas podem ser revistas com a ação "tutorial" (ficha). Os Sílex jovens não contam no bloqueio, emergem
 * uma vez e só existem enquanto a etapa deles está aberta. Nos traçados antigos (6 e 7) só as dicas valem.
 *
 * Distâncias de caminho (traçado 8): 0–35 espada e modo; 35–75 animal, fuga e jovem fraco (ataque);
 * 75–104 jovem que risca o chão (rolamento e vigor); 104–125 jovem que morde (guarda e aparo, 0.6.5.1) e poção
 * com a ferida da luta; 125–160 fogueira; 160–200 bloqueio (contra-ataque);
 * 200–240 última fogueira, Tess (as dicas de combate somem antes do reencontro).
 */
public final class Tutorial {
    public static final int EQUIP = 1, ANIMAL = 1 << 1, ATTACK = 1 << 2, ATTACK_DONE = 1 << 3, ROLL = 1 << 4,
            ROLL_DONE = 1 << 5, POTION = 1 << 6, COUNTER = 1 << 7, ROLL_TAUGHT = 1 << 8,
            ROLL_FIXED = 1 << 9, SWORD_MODE = 1 << 10,
            // 0.6.5.1: guarda/aparo do Epic Fight em combate próprio; poção ensinada depois dele, com dano real.
            GUARD = 1 << 11, GUARD_DONE = 1 << 12, POTION_FIGHT = 1 << 13;
    /** Bits 16–18: qual lição de esquiva foi dada (para "Rever tutorial" repetir a mesma). */
    private static final int KIND_SHIFT = 16, KIND_MASK = 7 << KIND_SHIFT;
    private static final java.util.Map<java.util.UUID, java.util.UUID> youngOf = new java.util.HashMap<>();
    /** Sessão (não salvo): quando o último balão saiu e se o comando de esquiva já foi enviado nesta conexão. */
    private static final java.util.Map<java.util.UUID, Integer> lastHint = new java.util.HashMap<>(), rollAsked = new java.util.HashMap<>();
    private static final int HINT_GAP = 140; // um balão de cada vez: o anterior sai da tela antes

    private Tutorial() {}

    public static int bits(ServerPlayer sp) { return sp.getData(OhmAttachments.TUTORIAL.get()); }
    private static boolean has(ServerPlayer sp, int b) { return (bits(sp) & b) != 0; }
    private static void mark(ServerPlayer sp, int b) { sp.setData(OhmAttachments.TUTORIAL.get(), bits(sp) | b); }

    /** Um balão de tutorial por vez, nunca por cima de conversa. */
    private static boolean free(ServerPlayer sp) {
        // 0.6.6 (doc 013 §2): o intervalo fixo não segura mais o progresso; a dica nova substitui a anterior no
        // cliente. Só a conversa espera (nada de balão por cima de diálogo).
        return !Talk.busy(sp);
    }

    /** Revisão ("Rever tutorial"): aí sim um balão por vez, com tempo de leitura. */
    private static boolean replayFree(ServerPlayer sp) {
        Integer at = lastHint.get(sp.getUUID());
        return !Talk.busy(sp) && (at == null || sp.server.getTickCount() - at > HINT_GAP);
    }

    private static void hint(ServerPlayer sp, String key) {
        lastHint.put(sp.getUUID(), sp.server.getTickCount());
        Journey.say(sp, 2, "", key);
    }

    /** Conexão nova ou troca de mundo: o que é da sessão anterior some (o salvo no personagem fica). */
    public static void forget(ServerPlayer sp) {
        lastHint.remove(sp.getUUID());
        rollAsked.remove(sp.getUUID());
        guardAsked.remove(sp.getUUID());
        praised.removeIf(k -> k.startsWith(sp.getUUID().toString()));
        missing.remove(sp.getUUID());
        youngOf.remove(sp.getUUID());
    }

    /**
     * Rolamento real (doc 011 §1): vazio → equipa Roll uma vez e espera a confirmação; Roll ou outra esquiva →
     * ensina com a tecla atual; sem mod/API → passo lateral. Devolve null enquanto espera o perfil ou a sincronização.
     */
    private static String rollLesson(ServerPlayer sp) {
        var st = com.ohm.compat.EpicFightServer.dodge(sp);
        switch (st) {
            case ROLL, OTHER -> { mark(sp, ROLL_TAUGHT); Journey.sync(sp); return remember(sp, st); }
            case NO_MOD, NO_API -> { return remember(sp, st); }
            case LOADING -> { return null; }
            default -> { // EMPTY
                Integer asked = rollAsked.get(sp.getUUID());
                if (asked == null) { rollAsked.put(sp.getUUID(), sp.server.getTickCount()); com.ohm.compat.EpicFightServer.equipRoll(sp); return null; }
                return sp.server.getTickCount() - asked > 60 ? remember(sp, st) : null;
            }
        }
    }

    /**
     * 0.6.5.1 (doc 012 P1): cada estado do Epic Fight tem a sua lição. Roll = rolar; outra esquiva = "sua esquiva"
     * com a tecla real, sem prometer rolamento; espaço vazio = como equipar + passo lateral; API ilegível = aviso
     * honesto + passo lateral; sem o mod = passo lateral.
     */
    static String lessonKey(com.ohm.compat.EpicFightServer.Dodge st) {
        return switch (st) {
            case ROLL -> "ohm.tut.rolar";
            case OTHER -> "ohm.tut.esquiva.outra";
            case EMPTY -> "ohm.tut.esquiva.vazia";
            case NO_API -> "ohm.tut.esquiva.api";
            default -> "ohm.tut.lateral";
        };
    }

    private static String remember(ServerPlayer sp, com.ohm.compat.EpicFightServer.Dodge st) {
        sp.setData(OhmAttachments.TUTORIAL.get(), (bits(sp) & ~KIND_MASK) | ((st.ordinal() + 1) << KIND_SHIFT));
        return lessonKey(st);
    }

    /** Guarda: vazio → equipa o Aparo uma vez e espera; guarda/aparo/outra → ensina; sem API → recuar. */
    private static String guardLesson(ServerPlayer sp) {
        var g = com.ohm.compat.EpicFightServer.guard(sp);
        switch (g) {
            case PARRY -> { return "ohm.tut.aparo"; }
            case GUARD, OTHER -> { return "ohm.tut.guarda"; }
            case NO_MOD -> { return "ohm.tut.guarda.sem"; }
            case NO_API -> { return "ohm.tut.guarda.api"; }
            case LOADING -> { return null; }
            default -> { // EMPTY
                Integer asked = guardAsked.get(sp.getUUID());
                if (asked == null) { guardAsked.put(sp.getUUID(), sp.server.getTickCount()); com.ohm.compat.EpicFightServer.equipParry(sp); return null; }
                return sp.server.getTickCount() - asked > 60 ? "ohm.tut.guarda.vazia" : null;
            }
        }
    }

    private static final java.util.Map<java.util.UUID, Integer> guardAsked = new java.util.HashMap<>();
    /** Sessão: elogios já dados ("jogador:etapa"), um por ação confirmada. */
    private static final java.util.Set<String> praised = new java.util.HashSet<>();

    /** Chamado a cada 5 ticks pelo Journey, com a etapa livre e a espada já pega ou não. */
    public static void tick(ServerLevel lvl, ServerPlayer sp, JourneyData d, double x) {
        double p = Layout.pathLen(x);
        boolean v8 = Layout.VERSION >= 8;
        if (replayTick(sp) || !free(sp)) return;
        if (d.has(JourneyData.F_GOT_SWORD) && !has(sp, EQUIP) && p < 60) {
            mark(sp, EQUIP);
            hint(sp, com.ohm.compat.Compat.epicFight() ? "ohm.tut.equipar" : "ohm.tut.equipar.sem");
            return;
        }
        if (v8 && d.has(JourneyData.F_TALKED_TESSA) && !has(sp, ANIMAL) && p > 36) {
            mark(sp, ANIMAL);
            crossingAnimal(lvl, x);
            return;
        }
        // 0.6.6 (doc 013 §2): cada lição de luta tem um jovem salvo no jogador (id + etapa). Só a morte confirmada
        // fecha a etapa; sumiço, trecho descarregado, afastamento e reconexão trazem de volta só o pendente.
        if (pendingFight(lvl, sp, x)) return;
        if (v8 && d.has(JourneyData.F_FLEE) && !has(sp, ATTACK) && p > 62) {
            mark(sp, ATTACK);
            spawnYoung(lvl, sp, x + 9, ATTACK_DONE, true);
            hint(sp, "ohm.tut.ataque"); // entra junto com a criatura saindo do chão
            return;
        }
        if (v8 && has(sp, ATTACK_DONE) && !has(sp, ROLL) && p > 80) {
            String lesson = rollLesson(sp); // o Roll é equipado e confirmado antes do treino
            if (lesson == null) return;
            mark(sp, ROLL);
            spawnYoung(lvl, sp, x + 11, ROLL_DONE, true);
            hint(sp, lesson); // antes da primeira investida: o jovem segura o ataque enquanto se lê
            return;
        }
        // Terceiro combate, guarda e aparo: um jovem que só morde, com o bote marcado. Sem teto de posição:
        // quem passou correndo recebe a lição onde estiver (doc 013: não perder o treino depois de 160).
        if (v8 && has(sp, ROLL_DONE) && !has(sp, GUARD) && p > 100) {
            String lesson = guardLesson(sp);
            if (lesson == null) return;
            mark(sp, GUARD);
            spawnYoung(lvl, sp, x + 10, GUARD_DONE, true);
            hint(sp, lesson);
            return;
        }
        // Mundos antigos: o rolamento é ensinado antes do bloqueio, mesmo sem o jovem.
        if (!v8 && !has(sp, ROLL) && d.has(JourneyData.F_FLEE)) {
            String lesson = rollLesson(sp);
            if (lesson == null) return;
            mark(sp, ROLL);
            hint(sp, lesson);
            return;
        }
        // Saves que passaram por Tessa na 0.6.3/0.6.4 e receberam a dica errada: refaz a lição uma vez, sem monstro.
        if (has(sp, ROLL) && !has(sp, ROLL_TAUGHT) && !has(sp, ROLL_FIXED) && com.ohm.compat.Compat.epicFight()) {
            String lesson = rollLesson(sp);
            if (lesson == null) return;
            mark(sp, ROLL_FIXED);
            if (has(sp, ROLL_TAUGHT)) hint(sp, lesson);
            return;
        }
        if (!has(sp, POTION) && Rest.potions(sp) > 0 && sp.getHealth() < sp.getMaxHealth() * 0.6f) {
            mark(sp, POTION);
            hint(sp, "ohm.tut.pocao");
        }
    }

    /** Bloqueio começou: a lição do contra-ataque, uma vez. */
    public static void blockade(ServerPlayer sp) {
        if (has(sp, COUNTER)) return;
        mark(sp, COUNTER);
        hint(sp, "ohm.tut.contra");
    }

    /** Rever as dicas (a ficha pede): limpa os balões já vistos, sem recriar inimigos. */
    public static void replay(ServerPlayer sp) {
        // Rever não recria monstros nem etapas: só os balões voltam, em sequência, com as teclas atuais.
        int b = bits(sp);
        sp.setData(OhmAttachments.TUTORIAL.get(), b & ~(EQUIP | POTION | COUNTER));
        java.util.List<String> keys = new java.util.ArrayList<>(java.util.List.of("ohm.tut.equipar", "ohm.tut.ataque"));
        // 0.6.5.1: a esquiva é lida de novo agora (sem equipar nada); se ainda carrega, vale a última lição dada.
        var st = com.ohm.compat.EpicFightServer.dodge(sp);
        int kind = (b & KIND_MASK) >> KIND_SHIFT;
        if (st == com.ohm.compat.EpicFightServer.Dodge.LOADING && kind > 0)
            st = com.ohm.compat.EpicFightServer.Dodge.values()[kind - 1];
        keys.add(lessonKey(st));
        if (st == com.ohm.compat.EpicFightServer.Dodge.ROLL || st == com.ohm.compat.EpicFightServer.Dodge.OTHER) keys.add("ohm.tut.vigor");
        var g = com.ohm.compat.EpicFightServer.guard(sp);
        keys.add(switch (g) {
            case PARRY -> "ohm.tut.aparo";
            case GUARD, OTHER -> "ohm.tut.guarda";
            case EMPTY -> "ohm.tut.guarda.vazia";
            case NO_API -> "ohm.tut.guarda.api";
            default -> "ohm.tut.guarda.sem";
        });
        keys.add("ohm.tut.pocao");
        keys.add("ohm.tut.contra");
        Journey.say(sp, 2, "", "ohm.tut.rever");
        pendingReplay.put(sp.getUUID(), new java.util.ArrayDeque<>(keys));
        lastHint.put(sp.getUUID(), sp.server.getTickCount());
    }

    private static final java.util.Map<java.util.UUID, java.util.ArrayDeque<String>> pendingReplay = new java.util.HashMap<>();

    /** Balões da revisão, um por vez (chamado pelo tick do Journey). */
    private static boolean replayTick(ServerPlayer sp) {
        var q = pendingReplay.get(sp.getUUID());
        if (q == null) return false;
        if (!replayFree(sp)) return true;
        String k = q.poll();
        if (k == null) { pendingReplay.remove(sp.getUUID()); return false; }
        hint(sp, k);
        return true;
    }

    /** O cliente confirmou que entrou no modo de combate com a espada da viagem (aprendizado do personagem). */
    public static void swordMode(ServerPlayer sp) {
        if (has(sp, SWORD_MODE)) return;
        mark(sp, SWORD_MODE);
        Journey.sync(sp);
    }

    private static void crossingAnimal(ServerLevel lvl, double x) {
        var fox = EntityType.FOX.create(lvl);
        if (fox == null) return;
        Vec3 r = Layout.road(x + 12, Layout.GROUND);
        fox.moveTo(r.x, r.y, r.z - 7, 0, 0);
        fox.setPersistenceRequired();
        lvl.addFreshEntity(fox);
        fox.getNavigation().moveTo(r.x + 2, r.y, r.z + 14, 1.6);
    }

    // ------------------------------------------------------------------ jovens das lições (0.6.6)
    private static final String TAG_YOUNG = "ohm_tut_young", TAG_LESSON = "ohm_tut_lesson",
            TAG_OWNER = "ohm_tut_owner", TAG_DONE = "ohm_tut_done";
    private static final java.util.Map<java.util.UUID, Integer> missing = new java.util.HashMap<>();

    /** Estilo e vida de cada lição: valores do treino, separados da espécie (skill ohm-combate). */
    private static int styleOf(int done) { return done == ROLL_DONE ? 2 : 1; }
    private static float hpOf(int done) { return done == ATTACK_DONE ? 10f : done == ROLL_DONE ? 14f : 16f; }

    private static int pendingBit(ServerPlayer sp) {
        if (has(sp, ATTACK) && !has(sp, ATTACK_DONE)) return ATTACK_DONE;
        if (has(sp, ROLL) && !has(sp, ROLL_DONE)) return ROLL_DONE;
        if (has(sp, GUARD) && !has(sp, GUARD_DONE)) return GUARD_DONE;
        return 0;
    }

    /**
     * true enquanto uma luta da lição está aberta (nada mais avança). Saves de antes da 0.6.6 não têm o jovem
     * salvo: a etapa aberta deles é dada por concluída uma vez, sem criar monstro novo.
     */
    private static boolean pendingFight(ServerLevel lvl, ServerPlayer sp, double x) {
        int bit = pendingBit(sp);
        if (bit == 0) return false;
        var tag = sp.getPersistentData();
        if (!tag.hasUUID(TAG_YOUNG) || tag.getInt(TAG_LESSON) != bit) {
            mark(sp, bit);
            return false;
        }
        var e = lvl.getEntity(tag.getUUID(TAG_YOUNG));
        if (e != null) { missing.remove(sp.getUUID()); return true; } // vivo, ou morrendo: a morte fecha a etapa
        // Fora do mundo carregado: espera 2 s (o trecho pode estar carregando) e traz de volta só este, perto do
        // jogador. O antigo, se reaparecer depois com o trecho, é recusado na entrada (id diferente).
        int m = missing.merge(sp.getUUID(), 5, Integer::sum);
        if (m < 40 || !sp.onGround()) return true;
        missing.remove(sp.getUUID());
        spawnYoung(lvl, sp, x + 9, bit, false);
        OhmMod.LOGGER.info("[OHM] tutorial: jovem da lição {} trazido de volta (não morreu)", bit);
        return true;
    }

    private static void spawnYoung(ServerLevel lvl, ServerPlayer sp, double atX, int done, boolean first) {
        Rastejante r = OhmEntities.RASTEJANTE.get().create(lvl);
        if (r == null) return;
        int style = styleOf(done);
        Vec3 at = Layout.road(atX, Layout.GROUND).add(0, 0, style == 2 ? 2.5 : -2.5);
        r.moveTo(at.x, at.y, at.z, 90, 0);
        r.getPersistentData().putUUID(TAG_OWNER, sp.getUUID());
        r.getPersistentData().putInt(TAG_DONE, done);
        sp.getPersistentData().putUUID(TAG_YOUNG, r.getUUID()); // antes de entrar: o filtro reconhece este
        sp.getPersistentData().putInt(TAG_LESSON, done);
        lvl.addFreshEntity(r);
        r.asYoung(style, hpOf(done));
        r.holdAttacks(first ? 60 : 30); // tempo de ler a dica antes do primeiro bote
        youngOf.put(sp.getUUID(), r.getUUID());
        OhmMod.LOGGER.info("[OHM] tutorial: Sílex jovem (estilo {})", style);
    }

    /** Morte confirmada do jovem da lição: fecha a etapa e dá a dica seguinte (ferida → poção). */
    public static void youngDied(Rastejante r) {
        var t = r.getPersistentData();
        if (!t.hasUUID(TAG_OWNER) || !(r.level() instanceof ServerLevel lvl)) return;
        ServerPlayer sp = lvl.getServer().getPlayerList().getPlayer(t.getUUID(TAG_OWNER));
        if (sp == null) return;
        var pt = sp.getPersistentData();
        if (!pt.hasUUID(TAG_YOUNG) || !pt.getUUID(TAG_YOUNG).equals(r.getUUID())) return;
        int done = t.getInt(TAG_DONE);
        pt.remove(TAG_YOUNG);
        pt.remove(TAG_LESSON);
        youngOf.remove(sp.getUUID());
        mark(sp, done);
        if (done == ROLL_DONE && has(sp, ROLL_TAUGHT)) hint(sp, "ohm.tut.vigor");
        if (done == GUARD_DONE && !has(sp, POTION) && Rest.potions(sp) > 0 && sp.getHealth() < sp.getMaxHealth()) {
            mark(sp, POTION | POTION_FIGHT);
            hint(sp, "ohm.tut.pocao.luta"); // depois da luta, só com ferida e dose
        }
    }

    /** Filtro de entrada: um jovem de lição que não é o atual do dono (cópia antiga recarregada) não volta. */
    public static boolean staleYoung(Rastejante r, ServerLevel lvl) {
        var t = r.getPersistentData();
        if (!t.hasUUID(TAG_OWNER)) return false;
        ServerPlayer sp = lvl.getServer().getPlayerList().getPlayer(t.getUUID(TAG_OWNER));
        if (sp == null) return false;
        var pt = sp.getPersistentData();
        return !pt.hasUUID(TAG_YOUNG) || !pt.getUUID(TAG_YOUNG).equals(r.getUUID());
    }

    /**
     * Ação observada no instante do contato (doc 013: confirmar antes de elogiar). A guarda levantada prova só o
     * bloqueio, não o aparo; a esquiva só conta se estava em curso quando o golpe chegou.
     */
    public static void contact(ServerPlayer sp, Rastejante r, boolean dodging, boolean guarding) {
        var t = r.getPersistentData();
        if (!t.hasUUID(TAG_OWNER) || !t.getUUID(TAG_OWNER).equals(sp.getUUID())) return;
        int done = t.getInt(TAG_DONE);
        String key = sp.getUUID() + ":" + done;
        if (done == ROLL_DONE && dodging && praised.add(key)) hint(sp, "ohm.tut.esquiva.ok");
        else if (done == GUARD_DONE && guarding && praised.add(key)) hint(sp, "ohm.tut.guarda.ok");
    }
}
