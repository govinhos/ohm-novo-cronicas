package com.ohm.compat;

import com.ohm.OhmMod;
import net.neoforged.fml.ModList;

/**
 * Integração opcional com mods de terceiros. Nenhum deles é obrigatório nem vai dentro do jar do OHM:
 * o OHM detecta o mod instalado e conversa com ele por reflexão, sem depender da API em tempo de compilação.
 * Se a API mudar, a ponte falha em silêncio (um aviso no log) e o OHM segue com o comportamento próprio.
 *
 * <ul>
 *   <li>Epic Fight ({@code epicfight}): {@link EpicFightBridge} põe o jogador em modo comum durante cenas e
 *       conversas (o clique não vira golpe) e devolve o modo de combate ao terminar.</li>
 *   <li>Shoulder Surfing Reloaded ({@code shouldersurfing}): terceira pessoa de ombro fora das cenas. Durante cenas
 *       e conversas a câmera é do OHM (primeira pessoa numa entidade de câmera), então o Shoulder Surfing fica
 *       naturalmente suspenso e volta com a terceira pessoa.</li>
 *   <li>GeckoLib e Reins &amp; Roads: ainda não integrados (ver docs/COMO-ABRIR.md).</li>
 * </ul>
 */
public final class Compat {
    private Compat() {}

    public static boolean epicFight() {
        return loaded("epicfight");
    }

    public static boolean shoulderSurfing() {
        return loaded("shouldersurfing");
    }

    public static boolean geckolib() {
        return loaded("geckolib");
    }

    private static boolean loaded(String id) {
        try {
            return ModList.get() != null && ModList.get().isLoaded(id);
        } catch (Throwable t) {
            return false;
        }
    }

    public static void logDetected() {
        OhmMod.LOGGER.info("[OHM] integrações: Epic Fight={}, Shoulder Surfing={}, GeckoLib={}", epicFight(), shoulderSurfing(), geckolib());
    }
}
