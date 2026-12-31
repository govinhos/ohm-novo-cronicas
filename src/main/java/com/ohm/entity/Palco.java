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

    /**
     * 0.10.41: por onde ele vem. Cada chefe chega do jeito dele, e a câmera e a sala mudam com isso: {@code FALL} rompe o teto (Badalo); {@code WAKE} nada sob o
     * chão e salta (Quebra-Rodas); {@code ROLL} vem enrolado, de parede em parede (Dorso); {@code WALK} sai andando da névoa (Iven); {@code GATHER} se junta no
     * ar e desce flutuando (Ezran); {@code CLAW} se puxa para fora pela borda (Devorador).
     */
    enum Entrance { FALL, WAKE, ROLL, WALK, GATHER, CLAW }
    default Entrance entrance() { return Entrance.FALL; }
    /** Durante a entrada, onde o corpo está em relação ao lugar em que a luta começa, no mundo; {@code null} se ainda não apareceu. */
    default net.minecraft.world.phys.Vec3 path(float pt) { double d = drop(pt); return d == GONE ? null : new net.minecraft.world.phys.Vec3(0, d, 0); }

    Marks marks();
    /** 0.10.46: tick em que o lugar se abre em volta de quem espera, e o do primeiro sinal do corpo. O lugar muda antes de ele aparecer. */
    default int opens() { return marks().slam(); }
    default int sign() { return marks().rift(); }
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

    /** 0.10.54: ticks do golpe pesado que ele está armando, ou 0: a matéria dele se junta em volta ({@code client/vfx/BossScenes}). */
    default int arming() { return 0; }

    /** Ticks da queda inteira, e o tick em que o corpo encontra o chão. */
    int fallTicks();
    int floored();

    /**
     * 0.10.41: como o corpo da pessoa cai neste golpe final. É o fim do nome do clipe {@code final_<queda>}, de {@code tools/anim/finais.py}: o contato dele
     * está em {@link #HIT}. Chefe novo ganha a própria queda.
     */
    default String fate() { return "esmagado"; }
    /** Começa o golpe final sobre esta pessoa. */
    void finish(ServerPlayer p);
}
