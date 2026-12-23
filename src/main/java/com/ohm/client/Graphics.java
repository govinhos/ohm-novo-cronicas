package com.ohm.client;

import com.ohm.OhmMod;

/**
 * Qualidade gráfica do OHM (0.6.0), pensada para máquinas modestas. Lida de config/ohm-graficos.txt:
 * <pre>
 * qualidade=baixa|media|alta     (padrão media)
 * particulas=0.0..1.0            (multiplica vagalumes, névoa, folhas, lascas; padrão conforme a qualidade)
 * decoracao=sim|nao              (vagalumes, névoa baixa e feixes de luz sob as copas)
 * distancia=16..96               (até onde os efeitos de ambiente aparecem, em blocos)
 * </pre>
 * No vídeo integrado, "media" vale como "baixa" (0.9.3); "alta" continua sendo escolha do jogador.
 * Nada aqui depende de shaders. Em "baixa", os modelos distantes também simplificam a animação.
 */
public final class Graphics {
    private static boolean loaded;
    private static int quality = 1;
    private static float particles = 0.7f;
    private static boolean decor = true;
    private static int distance = 48;

    private Graphics() {}

    private static Boolean integrated;

    /**
     * O jogo está desenhando no vídeo integrado da Intel? Em notebook com duas placas o Windows pode escolher essa sem
     * avisar; ela divide a memória com o resto do PC e o driver cai quando falta. Só na linha de execução do desenho.
     */
    public static boolean integrated() {
        if (integrated == null) {
            String card = String.valueOf(com.mojang.blaze3d.platform.GlUtil.getRenderer());
            integrated = card.contains("Intel") && !card.contains("Arc");
            OhmMod.LOGGER.info("[OHM] placa de vídeo em uso: {}{}", card, integrated ? " (integrada: efeitos do OHM reduzidos)" : "");
        }
        return integrated;
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        try {
            java.nio.file.Path f = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("ohm-graficos.txt");
            if (!java.nio.file.Files.exists(f)) {
                java.nio.file.Files.writeString(f, "# Qualidade gráfica do OHM (sem shaders).\n"
                        + "# qualidade: baixa | media | alta\n"
                        + "qualidade=media\n"
                        + "# particulas: 0.0 (nenhuma decorativa) a 1.0 (todas). Vazio = conforme a qualidade.\n"
                        + "particulas=\n"
                        + "# decoracao: sim | nao (vagalumes, névoa baixa, feixes de luz)\n"
                        + "decoracao=sim\n"
                        + "# distancia: até onde os efeitos de ambiente aparecem (16 a 96 blocos)\n"
                        + "distancia=48\n");
            }
            String p = "";
            for (String l : java.nio.file.Files.readAllLines(f)) {
                l = l.trim().toLowerCase();
                if (l.startsWith("qualidade=")) {
                    String q = l.substring(10).trim();
                    quality = q.startsWith("b") ? 0 : q.startsWith("a") ? 2 : 1;
                }
                if (l.startsWith("particulas=")) p = l.substring(11).trim();
                if (l.startsWith("decoracao=")) decor = !l.substring(10).trim().startsWith("n");
                if (l.startsWith("distancia=")) distance = Math.max(16, Math.min(96, Integer.parseInt(l.substring(10).trim())));
            }
            if (quality == 1 && integrated()) quality = 0;
            particles = p.isEmpty() ? new float[] {0.35f, 0.7f, 1f}[quality] : Math.max(0, Math.min(1, Float.parseFloat(p)));
            if (quality == 0) distance = Math.min(distance, 32);
        } catch (Exception e) {
            OhmMod.LOGGER.warn("[OHM] config gráfica ilegível: {}", e.toString());
        }
    }

    /** 0 baixa, 1 média, 2 alta. */
    public static int quality() {
        load();
        return quality;
    }

    /** Multiplicador das partículas decorativas (0..1). */
    public static float particleScale() {
        load();
        return particles;
    }

    public static boolean decor() {
        load();
        return decor && particles > 0;
    }

    public static int distance() {
        load();
        return distance;
    }
}
