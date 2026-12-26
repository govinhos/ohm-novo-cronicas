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
        if (engine == null) engine = Class.forName("yesman.epicfight.client.ClientEngine");
        Method get = Calls.find(engine, "getInstance", c -> c.getParameterCount() == 0);
        Object inst = get != null ? get.invoke(null) : engine.getField("instance").get(null);
        return inst == null ? null : Calls.call(inst, "getPlayerPatch");
    }

    private static Class<?> engine;

    private static Method find(Object o, String... names) {
        for (String n : names) {
            Method m = Calls.find(o.getClass(), n, c -> c.getParameterCount() <= 1);
            if (m != null) return m;
        }
        return null;
    }

    private static void call(Object o, Method m) throws Exception {
        if (m.getParameterCount() == 0) m.invoke(o);
        else if (m.getParameterTypes()[0] == boolean.class) m.invoke(o, true); // sincroniza com o servidor
    }

    /** Modo de combate agora? null se o perfil não está pronto. */
    private static Boolean combat(Object p) throws Exception {
        Method is = find(p, "isEpicFightMode"); // 0.7.0: conferido no jar 21.17.3.1 (isBattleMode não existe)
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

    /** 0.7.0: modo que o jogador tinha fora da campanha (restaurado ao sair dela), ou null se ainda não lido. */
    private static Boolean external;
    private static int cooldown;
    private static boolean switchWarned;

    /**
     * Chamado uma vez por tick do cliente.
     *
     * 0.7.0 (doc 015 §1): na campanha, com o Epic Fight, o combate fica sempre ativo; não há seletor nem volta
     * automática para a exploração. Só editor, balão, conversa, escolha, cena, morte e telas seguram o modo neutro, e
     * ao soltar o combate volta. Uma troca feita por fora (tecla de modo, outro mod) é desfeita no tick seguinte.
     * Fora da campanha, o modo que o jogador tinha antes é devolvido uma vez.
     *
     * @param player  jogador local (null fora de um mundo ou fora da campanha)
     * @param locked  editor, balão, conversa, escolha ou cena seguram a entrada
     * @param holdingTravelSword  a espada da viagem está na mão principal (marca o aprendizado do tutorial)
     */
    public static void update(Object player, boolean locked, boolean holdingTravelSword) {
        if (!Compat.epicFight()) return;
        if (player != owner) {
            // Saiu da campanha com o mesmo jogador: devolve o modo de antes, uma vez.
            if (player == null && owner != null && external != null && retryIn == 0) {
                try { set(external); } catch (Throwable ignored) { }
            }
            owner = player;
            held = wasCombat = pendingRestore = swordAsked = swordTried = false;
            external = null;
        }
        if (retryIn > 0) { retryIn--; return; }
        if (player == null) return;
        try {
            Object p = patch();
            if (p == null) return; // perfil ainda carregando
            Boolean c = combat(p);
            if (c == null) return;
            if (external == null) external = c;
            boolean dead = player instanceof net.minecraft.world.entity.LivingEntity le && !le.isAlive();
            boolean want = !locked && !dead;
            if (cooldown > 0) cooldown--;
            if (c != want && cooldown == 0) {
                set(want);
                cooldown = 6; // a confirmação do servidor leva alguns ticks: sem pedido por tick
            }
            held = !want;
            // Aprendizado do tutorial: a primeira vez em combate com a espada da viagem.
            boolean learned = (com.ohm.client.ClientState.tutorial() & com.ohm.campaign.Tutorial.SWORD_MODE) != 0;
            if (want && holdingTravelSword && !learned && Boolean.TRUE.equals(c) && !swordAsked) {
                swordAsked = true;
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.ohm.net.Payloads.Action("sword_mode", 0));
            }
            failures = 0;
        } catch (Throwable t) {
            retryIn = 200;
            if (failures++ == 0) {
                OhmMod.LOGGER.warn("[OHM] ponte com Epic Fight falhou ({}); nova tentativa em 10 s", t.toString());
                com.ohm.client.hud.Subtitles.say(1, "", "ohm.dica.ef.falha");
            }
        }
    }

    /**
     * 0.7.0: a tecla de troca de modo do Epic Fight (mesmo remapeada) não faz nada na campanha. Os cliques são
     * descartados antes dos ticks dos mods; se o Epic Fight agir por outro caminho, o próximo {@link #update} desfaz.
     */
    public static void swallowSwitch(net.minecraft.client.KeyMapping k) {
        if (k == null) return;
        boolean any = false;
        while (k.consumeClick()) any = true;
        if (any && !switchWarned) {
            switchWarned = true;
            com.ohm.client.hud.Subtitles.say(1, "", "ohm.dica.ef.sempre");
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



    private static Object cameraApi;
    private static boolean cameraMissing;

    private static Object camera() throws Exception {
        if (cameraApi == null && !cameraMissing) {
            try {
                cameraApi = Class.forName("yesman.epicfight.api.client.camera.EpicFightCameraAPI").getMethod("getInstance").invoke(null);
            } catch (ClassNotFoundException | NoSuchMethodException e) {
                cameraMissing = true;
            }
        }
        return cameraApi;
    }

    private static boolean cameraFlag(String method) {
        if (!Compat.epicFight() || cameraMissing) return false;
        try {
            Object c = camera();
            return c != null && Boolean.TRUE.equals(Calls.call(c, method));
        } catch (Throwable t) {
            return false;
        }
    }

    /** 0.7.0: a trava de alvo do Epic Fight está ligada (EpicFightCameraAPI.isLockingOnTarget, conferido no jar). */
    public static boolean lockingOn() {
        return cameraFlag("isLockingOnTarget");
    }

    private static Method targetM;
    private static boolean targetMissing;

    /** 0.8.0: entidade travada no Epic Fight, ou null (sem trava, sem o mod ou sem o método nesta versão). */
    public static Object lockTarget() {
        if (targetMissing || !lockingOn()) return null;
        try {
            Object p = patch();
            if (p == null) return null;
            if (targetM == null) targetM = p.getClass().getMethod("getTarget");
            return targetM.invoke(p);
        } catch (NoSuchMethodException e) {
            targetMissing = true; // o indicador do próprio Epic Fight continua valendo
            OhmMod.LOGGER.warn("[OHM] Epic Fight sem getTarget no PlayerPatch: sem marca própria do alvo travado");
            return null;
        } catch (Throwable t) {
            return null;
        }
    }

    /** 0.7.0: a câmera em terceira pessoa própria do Epic Fight está ativa (isTPSMode)? */
    public static boolean tpsMode() {
        return cameraFlag("isTPSMode");
    }

    // ------------------------------------------------------------------ 0.10.3 (doc 025 §2): a trava é do Epic Fight, a escolha é do OHM
    private static Method focusM, sendM;

    /**
     * Fixa este alvo (ou libera, com null) na câmera do Epic Fight e avisa o servidor dele. A busca própria do mod pega
     * qualquer ser vivo, inclusive morador; por isso o alvo entra antes de {@code setLockOn}, que só procura quando não há um.
     * @return a trava ficou como pedido
     */
    public static boolean lock(net.minecraft.world.entity.LivingEntity target) {
        if (!Compat.epicFight()) return false;
        try {
            Object c = camera();
            if (c == null) return false;
            if (focusM == null) {
                sendM = c.getClass().getDeclaredMethod("sendTargeting", net.minecraft.world.entity.LivingEntity.class);
                sendM.setAccessible(true);
                focusM = c.getClass().getDeclaredMethod("setFocusingEntity", net.minecraft.world.entity.LivingEntity.class);
                focusM.setAccessible(true);
            }
            Method on = c.getClass().getMethod("setLockOn", boolean.class);
            if (target == null) on.invoke(c, false);
            focusM.invoke(c, target);
            sendM.invoke(c, target);
            if (target != null) on.invoke(c, true);
            return lockingOn() == (target != null);
        } catch (Throwable t) {
            if (!lockWarned) {
                lockWarned = true;
                OhmMod.LOGGER.warn("[OHM] trava de alvo do Epic Fight indisponível ({})", t.toString());
            }
            return false;
        }
    }

    private static boolean lockWarned;

    /**
     * 0.10.22: aponta o foco do Epic Fight sem travar câmera nem corpo. Com um foco, o avanço dos golpes dele para na distância da arma, e o servidor
     * sabe quem é o alvo; sem ele, o avanço é inteiro e atravessa o inimigo. Travado, quem manda é a trava.
     */
    public static boolean focus(net.minecraft.world.entity.LivingEntity target) {
        if (!Compat.epicFight() || target == null || lockWarned || lockingOn()) return false;
        try {
            Object c = camera();
            if (c == null) return false;
            if (Calls.call(c, "getFocusingEntity") == target) return true;
            if (focusM == null) {
                sendM = c.getClass().getDeclaredMethod("sendTargeting", net.minecraft.world.entity.LivingEntity.class);
                sendM.setAccessible(true);
                focusM = c.getClass().getDeclaredMethod("setFocusingEntity", net.minecraft.world.entity.LivingEntity.class);
                focusM.setAccessible(true);
            }
            focusM.invoke(c, target);
            sendM.invoke(c, target);
            return true;
        } catch (Throwable t) {
            lockWarned = true;
            OhmMod.LOGGER.warn("[OHM] foco do Epic Fight indisponível ({})", t.toString());
            return false;
        }
    }

    /** Alcance em que o Epic Fight mantém a trava (config dele); 20 sem leitura. */
    public static int lockRange() {
        try {
            Object c = camera();
            return c == null ? 20 : ((Number) Calls.call(c, "getFocusingEntityPickRange")).intValue();
        } catch (Throwable t) {
            return 20;
        }
    }
}
