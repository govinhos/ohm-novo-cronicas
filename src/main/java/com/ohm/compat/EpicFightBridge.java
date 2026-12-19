package com.ohm.compat;

import com.ohm.OhmMod;

import java.lang.reflect.Method;

/**
 * Ponte com o Epic Fight (D-002), só no cliente e só por reflexão. Durante cenas e conversas do OHM o jogador
 * vai para o modo comum do Epic Fight (clique não ataca, a câmera de combate não disputa com a do OHM);
 * ao terminar, volta ao modo de combate se estava nele. Nenhum dano, barra ou comando é duplicado: o OHM não
 * cria golpes nem barras do Epic Fight, só alterna o modo que o próprio jogador já usa.
 */
public final class EpicFightBridge {
    private static boolean failed, wasCombat, suspended;

    private EpicFightBridge() {}

    /** Objeto LocalPlayerPatch do jogador (ou null). */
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
                if (m.getName().equals(n)) return m;
            }
        }
        return null;
    }

    private static Object call(Object o, Method m) throws Exception {
        if (m.getParameterCount() == 0) return m.invoke(o);
        if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == boolean.class) return m.invoke(o, true);
        return null;
    }

    /**
     * 0.6.3 (doc 009): chamado a cada tick do cliente. Enquanto o editor, um balão, uma conversa ou uma cena
     * seguram a entrada, o Epic Fight fica no modo comum; quando soltam, volta ao modo anterior do jogador.
     */
    public static void hold(boolean locked) {
        if (locked) suspend();
        else if (suspended) resume();
    }

    /** Cena ou conversa começou: modo comum. */
    public static void suspend() {
        if (failed || suspended || !Compat.epicFight()) return;
        try {
            Object p = patch();
            if (p == null) return;
            Method is = find(p, "isEpicFightMode", "isBattleMode");
            wasCombat = is != null && Boolean.TRUE.equals(is.invoke(p));
            if (wasCombat) {
                Method toVanilla = find(p, "toVanillaMode", "toMiningMode");
                if (toVanilla != null) call(p, toVanilla);
            }
            suspended = true;
        } catch (Throwable t) {
            failed = true;
            OhmMod.LOGGER.warn("[OHM] ponte com Epic Fight indisponível ({}); seguindo sem ela", t.toString());
        }
    }

    /** Cena ou conversa terminou: devolve o modo de combate, se era o do jogador. */
    public static void resume() {
        if (failed || !suspended) return;
        suspended = false;
        if (!wasCombat) return;
        try {
            Object p = patch();
            if (p == null) return;
            Method toCombat = find(p, "toEpicFightMode", "toBattleMode");
            if (toCombat != null) call(p, toCombat);
        } catch (Throwable t) {
            failed = true;
            OhmMod.LOGGER.warn("[OHM] ponte com Epic Fight indisponível ({}); seguindo sem ela", t.toString());
        }
    }
}
