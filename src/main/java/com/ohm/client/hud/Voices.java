package com.ohm.client.hud;

import com.ohm.OhmMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Vozes curtas no estilo de RPG pixelado: um grupo de sílabas sem palavras quando a legenda entra,
 * uma vez por fala, cortado ao avançar ou pular. Timbres por personagem; o do viajante vem de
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
            case "ohm.npc.hale" -> "hale";
            case "ohm.npc.tess" -> "tess";
            case "ohm.npc.tessa" -> "tessa";
            case "ohm.npc.guarda" -> "grave";
            case "ohm.npc.patrulheiro", "ohm.npc.ferido" -> "media";
            case "%jogador" -> playerVoice;
            default -> speaker.isEmpty() ? null : "media";
        };
    }

    public static void speak(String speaker, String text) {
        load();
        String v = voiceOf(speaker);
        if (v == null || v.equals("muda") || volume <= 0) return;
        boolean q = text.trim().endsWith("?");
        String id = "voz_" + v + (q ? "_q" : "");
        SoundEvent ev = SoundEvent.createVariableRangeEvent(OhmMod.id(id));
        Minecraft mc = Minecraft.getInstance();
        cut();
        mc.getSoundManager().play(new SimpleSoundInstance(ev.getLocation(), SoundSource.VOICE, volume, 1f,
                net.minecraft.util.RandomSource.create(), false, 0, net.minecraft.client.resources.sounds.SoundInstance.Attenuation.NONE,
                0, 0, 0, true));
    }

    public static void cut() {
        Minecraft.getInstance().getSoundManager().stop(null, SoundSource.VOICE);
    }
}
