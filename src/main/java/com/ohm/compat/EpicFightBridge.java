package com.ohm.compat;

import com.ohm.OhmMod;

import java.lang.reflect.Method;

/**
 * Ponte com o Epic Fight, só no cliente e só por reflexão (o JAR 21.17.3.1 expõe getPlayerPatch,
 * isEpicFightMode, toVanillaMode(boolean) e toEpicFightMode(boolean)).
 *
 * 0.6.4 (doc 010 §1): dono único. Só {@link #update} decide, uma vez por tick, a partir de um único sinal
 * "a entrada está presa" (editor, balão, conversa, escolha ou cena). A intenção do jogador é lida no primeiro
 * bloqueio e preservada até o último terminar, por mais cenas que se emendem. Se o perfil do jogador ainda não
 * existir, a restauração fica pendente. Troca de jogador ou de mundo limpa tudo. Nada é reforçado a cada tick:
 * o OHM só age nas bordas (prender, soltar, primeira espada).
 */
public final class EpicFightBridge {
    private static boolean held, wasCombat, pendingRestore, swordAsked, swordTried;
    /** 0.6.5: falha temporária não desliga a ponte para sempre; tenta de novo depois de alguns segundos. */
    private static int retryIn, failures;
    private static boolean failed() { return retryIn > 0; }
    private static Object owner; // jogador local do estado atual

    private EpicFightBridge() {}

    private static Object patch() throws Exception {
        Class<?> engine = Class.forName("yesman.epicfight.client.ClientEngine");
        Object inst;
        try {
            inst = engine.getMethod("getInstance").invoke(null);
        } catch (NoSuchMethodException e) {
            inst = engine.getField("instance").get(null);
        }
        if (inst == null) return null;
        return engine.getMethod("getPlayerPatch").invoke(inst);
    }

    private static Method find(Object o, String... names) {
        for (String n : names) {
            for (Method m : o.getClass().getMethods()) {
                if (m.getName().equals(n) && m.getParameterCount() <= 1) return m;
            }
        }
        return null;
    }

    private static void call(Object o, Method m) throws Exception {
        if (m.getParameterCount() == 0) m.invoke(o);
        else if (m.getParameterTypes()[0] == boolean.class) m.invoke(o, true); // sincroniza com o servidor
    }

    /** Modo de combate agora? null se o perfil não está pronto. */
    private static Boolean combat(Object p) throws Exception {
        Method is = find(p, "isEpicFightMode", "isBattleMode");
        return is == null ? null : Boolean.TRUE.equals(is.invoke(p));
    }

    private static boolean set(boolean toCombat) throws Exception {
        Object p = patch();
        if (p == null) return false;
        Method m = toCombat ? find(p, "toEpicFightMode", "toBattleMode") : find(p, "toVanillaMode", "toMiningMode");
        if (m == null) return false;
        call(p, m);
        return true;
    }

    /**
     * Chamado uma vez por tick do cliente.
     * @param player  jogador local (null fora de um mundo)
     * @param locked  editor, balão, conversa, escolha ou cena seguram a entrada
     * @param holdingTravelSword  a espada da viagem está na mão principal
     */
    public static void update(Object player, boolean locked, boolean holdingTravelSword) {
        if (!Compat.epicFight()) return;
        if (player != owner) { // outro mundo, outro jogador ou renascimento: nada herdado da sessão anterior
            owner = player;
            held = wasCombat = pendingRestore = swordAsked = swordTried = false;
        }
        if (retryIn > 0) { retryIn--; return; }
        if (player == null) return;
        try {
            if (locked && !held) {
                Object p = patch();
                Boolean c = p == null ? null : combat(p);
                wasCombat = Boolean.TRUE.equals(c) || pendingRestore;
                pendingRestore = false;
                if (Boolean.TRUE.equals(c)) set(false);
                held = true;
            } else if (!locked && held) {
                held = false;
                if (wasCombat && !set(true)) pendingRestore = true; // perfil ainda não pronto: tenta depois
                wasCombat = false;
            } else if (!locked && pendingRestore) {
                if (set(true)) pendingRestore = false;
            }
            // Primeira vez com a espada da viagem na mão, fora de cena: entra em combate uma vez por personagem
            // (o aprendizado fica no servidor, bit SWORD_MODE). Só é marcado depois de o modo confirmar.
            // Se o jogador sair do modo depois, o OHM respeita (não volta a forçar).
            boolean learned = (com.ohm.client.ClientState.tutorial() & com.ohm.campaign.Tutorial.SWORD_MODE) != 0;
            // 0.6.7: na prontidão o primeiro ataque com arma já entra em combate (CombatIntent); nada é forçado aqui.
            if (!locked && holdingTravelSword && !learned && !com.ohm.client.Controls.readiness()) {
                Object p = patch();
                if (p != null) {
                    Boolean c = combat(p);
                    if (Boolean.TRUE.equals(c)) {
                        if (!swordAsked) {
                            swordAsked = true;
                            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.ohm.net.Payloads.Action("sword_mode", 0));
                        }
                    } else if (Boolean.FALSE.equals(c) && !swordTried) {
                        swordTried = true; // uma tentativa por sessão; a confirmação vem no próximo tick
                        set(true);
                    }
                }
            }
            failures = 0;
        } catch (Throwable t) {
            retryIn = 200;
            if (failures++ == 0) OhmMod.LOGGER.warn("[OHM] ponte com Epic Fight falhou ({}); nova tentativa em 10 s", t.toString());
        }
    }

    private static Method staminaM, maxStaminaM;
    private static boolean staminaMissing;

    /**
     * 0.6.6 (doc 013 §5): vigor real do Epic Fight (getStamina/getMaxStamina do PlayerPatch do cliente), ou −1 se o
     * mod ou o método não existir. Nunca inventa valor: sem leitura, a HUD não desenha a barra de vigor.
     */
    public static float stamina() {
        if (staminaMissing || failed() || !Compat.epicFight()) return -1;
        try {
            Object p = patch();
            if (p == null) return -1;
            if (staminaM == null) {
                staminaM = p.getClass().getMethod("getStamina");
                maxStaminaM = p.getClass().getMethod("getMaxStamina");
            }
            float cur = ((Number) staminaM.invoke(p)).floatValue(), max = ((Number) maxStaminaM.invoke(p)).floatValue();
            return max <= 0 ? -1 : Math.max(0, Math.min(1, cur / max));
        } catch (NoSuchMethodException e) {
            staminaMissing = true;
            OhmMod.LOGGER.warn("[OHM] Epic Fight sem getStamina/getMaxStamina no PlayerPatch: HUD sem barra de vigor");
            return -1;
        } catch (Throwable t) {
            return -1;
        }
    }

    /** 0.6.7 (doc 014 §1): prontidão pede o modo de combate (uma vez; a confirmação vem pelo {@link #isCombat}). */
    public static boolean enterCombat() {
        if (failed() || !Compat.epicFight() || held) return false;
        try {
            return set(true);
        } catch (Throwable t) {
            return false;
        }
    }

    /** 0.6.7: volta ao repouso (exploração). Nunca durante um bloqueio de entrada: lá quem decide é {@link #update}. */
    public static boolean leaveCombat() {
        if (failed() || !Compat.epicFight() || held) return false;
        try {
            return set(false);
        } catch (Throwable t) {
            return false;
        }
    }

    /** O jogador local está no modo de combate do Epic Fight agora? */
    public static boolean isCombat() {
        if (failed() || !Compat.epicFight()) return false;
        try {
            Object p = patch();
            return p != null && Boolean.TRUE.equals(combat(p));
        } catch (Throwable t) {
            return false;
        }
    }


}
