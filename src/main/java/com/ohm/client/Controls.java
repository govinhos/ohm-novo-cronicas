package com.ohm.client;

import com.ohm.OhmMod;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 0.6.7 (doc 014 §1): preferências locais de controle, em config/ohm-controles.txt (nunca no servidor nem no save).
 * <pre>
 * combate=prontidao|manual   prontidão: atacar com arma entra no combate do Epic Fight e volta ao repouso sozinho;
 *                            manual: o fluxo antigo, pela tecla de troca de modo do Epic Fight.
 * ombro=direito|esquerdo     lado preferido da câmera de ombro (a tecla "Trocar ombro" grava aqui).
 * camera_ombro=sim|nao       desliga a câmera de ombro do OHM (volta a terceira pessoa padrão).
 * </pre>
 * As duas variantes de combate bloqueiam o golpe vanilla durante a exploração; a escolha é reversível a qualquer hora.
 */
public final class Controls {
    private static boolean loaded, readiness = true, rightShoulder = true, shoulderOn = true;

    private Controls() {}

    private static Path file() {
        return net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("ohm-controles.txt");
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        try {
            Path f = file();
            if (!Files.exists(f)) { save(); return; }
            for (String l : Files.readAllLines(f)) {
                l = l.trim().toLowerCase();
                if (l.startsWith("combate=")) readiness = !l.substring(8).trim().startsWith("m");
                if (l.startsWith("ombro=")) rightShoulder = !l.substring(6).trim().startsWith("e");
                if (l.startsWith("camera_ombro=")) shoulderOn = !l.substring(13).trim().startsWith("n");
            }
        } catch (Exception e) {
            OhmMod.LOGGER.warn("[OHM] config de controles ilegível: {}", e.toString());
        }
    }

    private static void save() {
        try {
            Files.writeString(file(), "# Controles do OHM (preferência local).\n"
                    + "# combate: prontidao (atacar com arma entra no combate e volta ao repouso sozinho) | manual (tecla de modo do Epic Fight)\n"
                    + "combate=" + (readiness ? "prontidao" : "manual") + "\n"
                    + "# ombro: direito | esquerdo (a tecla Trocar ombro grava aqui)\n"
                    + "ombro=" + (rightShoulder ? "direito" : "esquerdo") + "\n"
                    + "# camera_ombro: sim | nao\n"
                    + "camera_ombro=" + (shoulderOn ? "sim" : "nao") + "\n");
        } catch (Exception e) {
            OhmMod.LOGGER.warn("[OHM] não foi possível gravar config/ohm-controles.txt: {}", e.toString());
        }
    }

    /** Variante de prontidão ativa? Só vale com o Epic Fight instalado. */
    public static boolean readiness() {
        load();
        return readiness && com.ohm.compat.Compat.epicFight();
    }

    public static void setReadiness(boolean on) {
        load();
        readiness = on;
        save();
    }

    public static boolean rightShoulder() {
        load();
        return rightShoulder;
    }

    public static void flipShoulder() {
        load();
        rightShoulder = !rightShoulder;
        save();
    }

    public static boolean shoulderOn() {
        load();
        return shoulderOn;
    }
}
