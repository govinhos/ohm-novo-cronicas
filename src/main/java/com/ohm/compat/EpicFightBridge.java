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
    private static boolean failed, held, wasCombat, pendingRestore, swordTaught;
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
        if (failed || !Compat.epicFight()) return;
        if (player != owner) { // outro mundo ou outro jogador: nada herdado
            owner = player;
            held = wasCombat = pendingRestore = false;
        }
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
            // Primeira vez com a espada da viagem na mão, fora de cena: entra em combate uma vez.
            // Se o jogador sair do modo depois, o OHM respeita (não volta a forçar).
            if (!locked && holdingTravelSword && !swordTaught) {
                Object p = patch();
                if (p != null) {
                    swordTaught = true;
                    if (Boolean.FALSE.equals(combat(p))) set(true);
                }
            }
        } catch (Throwable t) {
            failed = true;
            OhmMod.LOGGER.warn("[OHM] ponte com Epic Fight indisponível ({}); seguindo sem ela", t.toString());
        }
    }

    /** O jogador local está no modo de combate do Epic Fight agora? */
    public static boolean isCombat() {
        if (failed || !Compat.epicFight()) return false;
        try {
            Object p = patch();
            return p != null && Boolean.TRUE.equals(combat(p));
        } catch (Throwable t) {
            return false;
        }
    }

    /** Já ensinou o combate com a espada (o servidor guarda o dado; o cliente só evita repetir na sessão). */
    public static void markSwordTaught(boolean v) {
        swordTaught = v;
    }
}
