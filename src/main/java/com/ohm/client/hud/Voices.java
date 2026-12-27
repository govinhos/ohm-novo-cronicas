package com.ohm.client.hud;

import com.ohm.OhmMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Vozes no estilo de RPG pixelado: grupos curtos de sílabas encadeados enquanto o texto se revela,
 * com pausas na pontuação, cortados ao completar, avançar ou pular. Timbres por personagem; o do viajante vem de
 * config/ohm-voz.txt (grave, media, aguda ou muda) e o volume (0 a 1) da segunda linha.
 */
public final class Voices {
    private static String playerVoice;
    private static float volume = -1;

    private Voices() {}

    private static void load() {
        if (volume >= 0) return;
        playerVoice = "media";
        volume = 1f;
        try {
            Path f = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("ohm-voz.txt");
            if (!Files.exists(f)) {
                Files.writeString(f, "# Voz do viajante: grave, media, aguda ou muda\nmedia\n# Volume das vozes (0 desliga, legendas continuam)\n1.0\n");
            } else {
                List<String> ls = Files.readAllLines(f).stream().map(String::trim).filter(l -> !l.isEmpty() && !l.startsWith("#")).toList();
                if (!ls.isEmpty()) playerVoice = ls.get(0).toLowerCase();
                if (ls.size() > 1) volume = Mth.clamp(Float.parseFloat(ls.get(1)), 0f, 1f);
            }
        } catch (Exception e) {
            OhmMod.LOGGER.warn("[OHM] config de voz ilegível: {}", e.toString());
        }
    }

    private static String voiceOf(String speaker) {
        return switch (speaker) {
            case "ohm.npc.badalo" -> null; // 0.10.31: a voz dele é o bronze, e sai do corpo (badalo31_fala)
            case "ohm.npc.hale" -> "hale";
            case "ohm.npc.tess" -> "tess";
            case "ohm.npc.tessa" -> "tessa";
            case "ohm.npc.guarda", "ohm.npc.garrick" -> "grave";
            case "ohm.npc.iven" -> "iven"; // 0.10.36: voz própria, baixa e seca
            case "ohm.npc.ezran" -> "grave"; // 0.10.39
            case "ohm.npc.serah", "ohm.npc.patrulheira" -> "tessa";
            case "ohm.npc.velha", "ohm.npc.menino" -> "aguda";
            case "ohm.npc.patrulheiro", "ohm.npc.ferido" -> "media";
            case "%jogador" -> playerVoice;
            default -> speaker.isEmpty() ? null : "media";
        };
    }

    private static int lastSample = -1;

    /** A voz de quem fala existe? (null, muda ou volume 0 = silêncio, legendas seguem). */
    public static boolean voiced(String speaker) {
        load();
        String v = voiceOf(speaker);
        return v != null && !v.equals("muda") && volume > 0;
    }

    /**
     * Um grupo curto de sílabas (cerca de 0,25 s). A legenda chama a cada grupo enquanto revela o texto;
     * nunca repete a amostra anterior. {@code rise} usa a entonação de pergunta; {@code pitch} varia o ritmo.
     */
    public static void group(String speaker, boolean rise, float pitch) {
        if (!voiced(speaker)) return;
        String v = voiceOf(speaker);
        int k = Math.floorMod(lastSample + 1 + RNG.nextInt(3), 4);
        lastSample = k;
        String id = "voz_" + v + (rise ? "_q" : "") + "_" + k;
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(OhmMod.id(id), SoundSource.VOICE, volume, pitch,
                net.minecraft.util.RandomSource.create(), false, 0, net.minecraft.client.resources.sounds.SoundInstance.Attenuation.NONE,
                0, 0, 0, true));
    }

    private static final java.util.Random RNG = new java.util.Random();

    /** Compatibilidade: uma fala inteira de uma vez (avisos fora da conversa). */
    public static void speak(String speaker, String text) {
        cut();
        group(speaker, text.trim().endsWith("?"), 1f);
    }

    public static void cut() {
        Minecraft.getInstance().getSoundManager().stop(null, SoundSource.VOICE);
    }
}
