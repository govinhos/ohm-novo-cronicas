package com.ohm.client;

import com.ohm.OhmMod;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 0.6.7 (doc 014 §1): preferências locais de controle, em config/ohm-controles.txt (nunca no servidor nem no save).
 * <pre>
 * ombro=direito|esquerdo     lado preferido da câmera de ombro (a tecla "Trocar ombro" grava aqui).
 * camera_ombro=sim|nao       desliga a câmera de ombro do OHM (volta a terceira pessoa padrão).
 * </pre>
 * 0.7.0 (doc 015 §1): o seletor de combate saiu. Com o Epic Fight, a campanha fica sempre em combate.
 */
public final class Controls {
    private static boolean loaded, rightShoulder = true, shoulderOn = true, guideIcon = true;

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
                if (l.startsWith("ombro=")) rightShoulder = !l.substring(6).trim().startsWith("e");
                if (l.startsWith("camera_ombro=")) shoulderOn = !l.substring(13).trim().startsWith("n");
                if (l.startsWith("icone_guia=")) guideIcon = !l.substring(11).trim().startsWith("n");
            }
        } catch (Exception e) {
            OhmMod.LOGGER.warn("[OHM] config de controles ilegível: {}", e.toString());
        }
    }

    private static void save() {
        try {
            Files.writeString(file(), "# Controles do OHM (preferência local).\n"
                    + "# ombro: direito | esquerdo (a tecla Trocar ombro grava aqui)\n"
                    + "ombro=" + (rightShoulder ? "direito" : "esquerdo") + "\n"
                    + "# camera_ombro: sim | nao\n"
                    + "camera_ombro=" + (shoulderOn ? "sim" : "nao") + "\n"
                    + "# icone_guia: sim | nao (o livro ao lado do objetivo; a tecla do guia continua valendo)\n"
                    + "icone_guia=" + (guideIcon ? "sim" : "nao") + "\n");
        } catch (Exception e) {
            OhmMod.LOGGER.warn("[OHM] não foi possível gravar config/ohm-controles.txt: {}", e.toString());
        }
    }

    /** 0.7.0: combate sempre ativo na campanha (Epic Fight presente). */
    public static boolean combatLocked() {
        return com.ohm.compat.Compat.epicFight();
    }

    public static void setRight(boolean right) {
        load();
        rightShoulder = right;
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

    public static boolean guideIcon() {
        load();
        return guideIcon;
    }

    public static void flipGuideIcon() {
        load();
        guideIcon = !guideIcon;
        save();
    }

    public static boolean shoulderOn() {
        load();
        return shoulderOn;
    }
}
