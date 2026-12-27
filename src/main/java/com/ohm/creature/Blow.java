package com.ohm.creature;

import java.util.List;

/**
 * Um golpe de uma espécie (0.9.2, orientação 022). Só números: o gesto, o sinal e a resolução continuam no código da
 * criatura, em {@link com.ohm.combat.Cue}, {@link com.ohm.combat.Lesson} e {@link com.ohm.combat.Strikes}.
 *
 * @param id     nome estável; é por ele que um arquivo de dados encontra o golpe
 * @param sign   sinal que o jogador vê
 * @param reach  alcance do contato em blocos (nas investidas, a frente do corpo; o percurso é da criatura)
 * @param damage dano antes da resposta do jogador
 * @param cool   ticks até poder repetir o golpe (0 quando a criatura decide pelo próprio ciclo)
 * @param beats  tempos por fase; fase sem tempos próprios usa os últimos
 */
public record Blow(String id, Sign sign, double reach, float damage, int cool, List<Beat> beats) {
    /** A cor responde "o que eu faço"; {@link #COMMON} não tem sinal e aceita guarda. */
    public enum Sign { COMMON, BLUE, RED, RING, FAN,
        /** 0.10.27: círculos no chão, de um salto ou de uma saraivada. A guarda não segura. */
        SPOT;
        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    /** Preparo, contato e recuperação em ticks. O contato acompanha a animação e não muda por arquivo. */
    public record Beat(int prep, int active, int recover) {}

    static Blow of(String id, Sign sign, double reach, float damage, int cool, int... beats) {
        Beat[] b = new Beat[beats.length / 3];
        for (int i = 0; i < b.length; i++) b[i] = new Beat(beats[i * 3], beats[i * 3 + 1], beats[i * 3 + 2]);
        return new Blow(id, sign, reach, damage, cool, List.of(b));
    }

    /** O mesmo golpe com outro peso (0.10.27). */
    Blow harder(float times) { return new Blow(id, sign, reach, damage * times, cool, beats); }

    public Beat beat(int phase) { return beats.get(Math.max(0, Math.min(phase, beats.size() - 1))); }
}
