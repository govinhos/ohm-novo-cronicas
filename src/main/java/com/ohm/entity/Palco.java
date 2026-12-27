package com.ohm.entity;

import net.minecraft.server.level.ServerPlayer;

/**
 * 0.10.34 (orientação 053): o chefe como cena. Entrada, queda e o golpe que encerra a luta seguem um relógio só, o da própria criatura: a câmera
 * ({@code client/cinema/BossStage}) e a sala ({@code yard/SalaViva}) leem daqui. Vale para todo chefe, venha ou não de {@link Colosso}.
 */
public interface Palco {
    /** Ainda não apareceu: nada é desenhado. */
    double GONE = -1000;
    /** Golpe final: ele chega à pessoa em {@code STRIDE}, acerta em {@code HIT} e a cena acaba em {@code END}. */
    int STRIDE = 14, HIT = 42, END = 84;

    /** Ticks da entrada: o lugar se abre, o corpo vem, o impacto, o nome, a câmera começa a voltar ao ombro, e o fim. */
    record Marks(int rift, int fall, int slam, int name, int glide, int end) {}

    Marks marks();
    boolean entering();
    float entryAge(float pt);
    /** O impacto da entrada já aconteceu: a sala e o céu seguem este valor. */
    boolean landed();
    /** Altura do corpo em relação ao chão durante a entrada; {@link #GONE} se ele ainda não chegou. */
    double drop(float pt);
    /** Sobe do chão em vez de cair do teto. */
    boolean rises();
    /** Largura e altura do corpo inteiro, em blocos. */
    double[] figure();
    void skipEntrance();

    /** Em que ato a sala está: 0 antes do impacto, 1 a primeira fase, e assim por diante. */
    int act();
    /** Golpe em curso: a sala não tira abrigo de ninguém agora. */
    boolean busy();

    /** Ticks da queda inteira, e o tick em que o corpo encontra o chão. */
    int fallTicks();
    int floored();

    /** Começa o golpe final sobre esta pessoa. */
    void finish(ServerPlayer p);
}
