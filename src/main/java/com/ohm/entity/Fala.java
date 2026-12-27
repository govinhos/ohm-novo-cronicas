package com.ohm.entity;

import com.ohm.campaign.Journey;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;

/** O chefe que fala no meio da luta (0.10.36 no Iven; de quem mais falar desde a 0.10.39). Textos em {@code ohm.fala.<quem>.<assunto>.<n>}; a voz é de {@code client/hud/Voices}. */
final class Fala {
    /** Silêncio depois de uma fala, em ticks, e o mínimo entre uma e outra quando a deixa não pode se perder. */
    private static final int HUSH = 150, BREATHER = 50;
    private final Colosso of;
    private final String who;
    private final Map<String, Integer> told = new HashMap<>();
    private int hush;

    Fala(Colosso of, String who) { this.of = of; this.who = who; }

    boolean quiet() { return of.tickCount >= hush; }
    void hold(int ticks) { hush = ticks == 0 ? 0 : of.tickCount + ticks; }

    /** Uma fala sobre o que acabou de acontecer, se ele não falou há pouco. Nunca a mesma duas vezes seguidas no assunto. */
    void say(String about, int n, float chance) { if (of.isAlive() && quiet() && of.getRandom().nextFloat() <= chance) utter(about, n); }

    /** Fala que marca um momento: só espera a anterior acabar. */
    void must(String about, int n) { if (of.isAlive() && of.tickCount >= hush - HUSH + BREATHER) utter(about, n); }

    private void utter(String about, int n) {
        int was = told.getOrDefault(about, -1), k = was < 0 || n < 2 ? of.getRandom().nextInt(n) : (was + 1 + of.getRandom().nextInt(n - 1)) % n;
        told.put(about, k);
        hold(HUSH);
        speak("ohm.fala." + who + "." + about + "." + (k + 1));
    }

    void speak(String key) { for (ServerPlayer p : of.fighters()) Journey.say(p, 3, "ohm.npc." + who, key); }
}
