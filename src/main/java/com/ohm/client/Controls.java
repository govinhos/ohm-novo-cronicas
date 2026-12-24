package com.ohm.client;

import com.ohm.OhmMod;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 0.6.7 (doc 014 §1): preferências locais de controle, em config/ohm-controles.txt (nunca no servidor nem no save).
 * <pre>
 * ombro=direito|esquerdo     lado preferido da câmera de ombro (a tecla "Trocar ombro" grava aqui).
 * camera_ombro=sim|nao       desliga a câmera de ombro do OHM (volta a terceira pessoa padrão).
 * minimapa=auto|sim|nao      o disco no alto da tela (auto: some se outro mapa estiver instalado).
 * minimapa_alcance=48|96|160 blocos do centro até a borda do disco.
 * </pre>
 * 0.7.0 (doc 015 §1): o seletor de combate saiu. Com o Epic Fight, a campanha fica sempre em combate.
 */
public final class Controls {
    private static boolean loaded, rightShoulder = true, shoulderOn = true, guideIcon = true, pageToggle;
    private static int minimap, range = 96;
    /** Coleta de Orun (0.10.8): já saiu do Y antigo, e a tecla repetida que a pessoa resolveu manter. */
    private static boolean gatherMoved;
    private static String gatherKept = "";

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
                if (l.startsWith("minimapa=")) minimap = l.substring(9).trim().startsWith("s") ? 1 : l.substring(9).trim().startsWith("n") ? 2 : 0;
                if (l.startsWith("minimapa_alcance=")) try { range = nearest(Integer.parseInt(l.substring(17).trim())); } catch (NumberFormatException ignored) { }
                if (l.startsWith("icone_guia=")) guideIcon = !l.substring(11).trim().startsWith("n");
                if (l.startsWith("coleta_revista=")) gatherMoved = l.substring(15).trim().startsWith("s");
                if (l.startsWith("coleta_mantida=")) gatherKept = l.substring(15).trim();
                if (l.startsWith("segunda_pagina=")) pageToggle = l.substring(15).trim().startsWith("a");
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
                    + "icone_guia=" + (guideIcon ? "sim" : "nao") + "\n"
                    + "# segunda_pagina: segurar | alternar (a tecla da segunda página de técnicas)\n"
                    + "segunda_pagina=" + (pageToggle ? "alternar" : "segurar") + "\n"
                    + "# coleta_revista: a tecla de colher já saiu do Y antigo · coleta_mantida: tecla repetida que você decidiu manter\n"
                    + "coleta_revista=" + (gatherMoved ? "sim" : "nao") + "\n"
                    + "coleta_mantida=" + gatherKept + "\n"
                    + "# minimapa: auto | sim | nao (auto: some se outro mapa estiver instalado)\n"
                    + "minimapa=" + (minimap == 1 ? "sim" : minimap == 2 ? "nao" : "auto") + "\n"
                    + "# minimapa_alcance: 48 | 96 | 160 blocos\n"
                    + "minimapa_alcance=" + range + "\n");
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

    /** A tecla da segunda página alterna em vez de valer só enquanto está apertada. */
    public static boolean pageToggle() { load(); return pageToggle; }
    public static void flipPage() { load(); pageToggle = !pageToggle; save(); }

    public static boolean gatherMoved() { load(); return gatherMoved; }
    public static void gatherSettled() { load(); gatherMoved = true; save(); }
    public static String gatherKept() { load(); return gatherKept; }
    public static void gatherKeep(String key) { load(); gatherMoved = true; gatherKept = key; save(); }

    public static boolean guideIcon() {
        load();
        return guideIcon;
    }

    public static void flipGuideIcon() {
        load();
        guideIcon = !guideIcon;
        save();
    }

    private static int nearest(int r) { return r < 72 ? 48 : r < 128 ? 96 : 160; }

    /** 0 automático, 1 sempre, 2 nunca. */
    public static int minimap() { load(); return minimap; }
    public static int mapRange() { load(); return range; }

    public static void nextMinimap() { load(); minimap = (minimap + 1) % 3; save(); }
    public static void nextRange() { load(); range = range == 48 ? 96 : range == 96 ? 160 : 48; save(); }

    public static boolean shoulderOn() {
        load();
        return shoulderOn;
    }
}
