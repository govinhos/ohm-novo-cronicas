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

    /** Grassier Grass (grama em lâminas com vento ambiente, só cliente). */
    public static boolean grassierGrass() {
        return loaded("grassiergrass") || loaded("grassier_grass");
    }

    /** Better Clouds (nuvens volumétricas, só cliente). */
    public static boolean betterClouds() {
        return loaded("betterclouds") || loaded("better_clouds");
    }

    public static boolean geckolib() {
        return loaded("geckolib");
    }

    // 0.6.0 — mods de imersão que funcionam sozinhos sobre os blocos e entidades do OHM; o OHM só
    // evita duplicar o que eles já fazem e registra no log o que achou.
    /** Falling Leaves: folhas caindo de qualquer LeavesBlock (inclui as copas de cobre do OHM). */
    public static boolean fallingLeaves() {
        return loaded("fallingleaves");
    }

    public static boolean subtleEffects() {
        return loaded("subtle_effects");
    }

    public static boolean dynamicLights() {
        return loaded("lambdynlights") || loaded("ryoamiclights") || loaded("sodiumdynamiclights");
    }

    public static boolean particleRain() {
        return loaded("particlerain");
    }

    public static boolean soundPhysics() {
        return loaded("sound_physics_remastered");
    }

    public static boolean fusion() {
        return loaded("fusion");
    }

    private static String clouds, grass;

    /**
     * Preferências em config/ohm-ceu.txt: {@code nuvens=auto|mod|nenhuma} e {@code grama=auto|ohm|mod}.
     * auto: com o mod instalado ele cuida do ambiente e o OHM só dos planos da história.
     */
    private static void prefs() {
        if (clouds != null) return;
        clouds = "auto";
        grass = "auto";
        try {
            java.nio.file.Path f = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("ohm-ceu.txt");
            if (!java.nio.file.Files.exists(f)) {
                java.nio.file.Files.writeString(f, "# Céu e vegetação de Eldhollow com mods opcionais.\n"
                        + "# nuvens: auto (Better Clouds, se instalado, fora dos planos da história) | mod (sempre o mod) | nenhuma\n"
                        + "nuvens=auto\n"
                        + "# grama: auto (Grassier Grass no ambiente, OHM na onda) | ohm (sempre a do OHM nas cenas) | mod (só o mod)\n"
                        + "grama=auto\n");
            } else {
                for (String l : java.nio.file.Files.readAllLines(f)) {
                    l = l.trim().toLowerCase();
                    if (l.startsWith("nuvens=")) clouds = l.substring(7).trim();
                    if (l.startsWith("grama=")) grass = l.substring(6).trim();
                }
            }
        } catch (Exception e) {
            OhmMod.LOGGER.warn("[OHM] config do céu ilegível: {}", e.toString());
        }
    }

    public static String cloudPref() {
        prefs();
        return clouds;
    }

    public static String grassPref() {
        prefs();
        return grass;
    }

    private static boolean loaded(String id) {
        try {
            return ModList.get() != null && ModList.get().isLoaded(id);
        } catch (Throwable t) {
            return false;
        }
    }

    public static void logDetected() {
        OhmMod.LOGGER.info("[OHM] integrações: Epic Fight={}, Shoulder Surfing={}, GeckoLib={}, Grassier Grass={}, Better Clouds={}",
                epicFight(), shoulderSurfing(), geckolib(), grassierGrass(), betterClouds());
        OhmMod.LOGGER.info("[OHM] imersão: Falling Leaves={}, Subtle Effects={}, luz dinâmica={}, Particle Rain={}, Sound Physics={}, Fusion={}",
                fallingLeaves(), subtleEffects(), dynamicLights(), particleRain(), soundPhysics(), fusion());
    }
}
