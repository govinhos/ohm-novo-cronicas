package com.ohm.client;

import com.ohm.campaign.JourneyData;
import com.ohm.campaign.Layout;
import com.ohm.profile.OhmProfile;
import net.minecraft.client.Minecraft;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Espelho no cliente do que o servidor decidiu (perfis confirmados, jornada, ressonância). */
public final class ClientState {
    private static final Map<UUID, OhmProfile> profiles = new HashMap<>();
    private static JourneyData journey = JourneyData.EMPTY;
    private static int resonance;
    /** Perfil em edição na carroça (só o jogador local o vê até confirmar). */
    public static OhmProfile preview;

    private ClientState() {}

    public static void profile(UUID id, OhmProfile p) {
        profiles.put(id, p);
    }

    public static OhmProfile profileOf(UUID id) {
        Minecraft mc = Minecraft.getInstance();
        if (preview != null && mc.player != null && mc.player.getUUID().equals(id)) {
            return preview;
        }
        return profiles.get(id);
    }

    private static int potions = 3, tutorial;

    private static int energy = 60;

    /** 0.7.0: Energia (mana) 0..60. */
    public static int energy() {
        return energy;
    }

    public static void journey(JourneyData d, int res, int pots, int tut, int en) {
        energy = en;
        journey = d;
        resonance = res;
        potions = pots;
        tutorial = tut;
    }

    /** Etapas do tutorial do personagem (campaign/Tutorial), guardadas no servidor. */
    public static int tutorial() {
        return tutorial;
    }

    public static int potions() {
        return potions;
    }

    public static JourneyData journey() {
        return journey;
    }

    public static int resonance() {
        return resonance;
    }

    /** Está na campanha (dimensão de Eldhollow)? */
    public static boolean inCampaign() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.level.dimension() == Layout.ELDHOLLOW;
    }

    public static void reset() {
        profiles.clear();
        journey = JourneyData.EMPTY;
        resonance = 0;
        preview = null;
    }
}
