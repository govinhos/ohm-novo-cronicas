package com.ohm.combat;

/**
 * Inimigo comum com postura (0.9.1). Técnicas, apoio, árvore, pátio e HUD falam com esta porta; nenhum deles precisa
 * saber que espécie é. Os números de {@link #state()} são os do Rastejante: 2 preparo, 3 contato, 5 aberto, 6 quebrado.
 */
public interface Poised {
    int state();
    float posture();
    float maxPosture();
    void addPosture(float amount);
    /** Perde o golpe leve em preparo; o vermelho não para. */
    void interrupt();
    /** Parado e vulnerável, por postura quebrada ou por erro. */
    boolean exposed();
    /** Recuperação de postura por tick (Arena do Criador). */
    void postureRegen(float perTick);
    /** Já percebeu alguém: aparece na barra do alto. */
    boolean roused();

    /** 0.10.26: a postura encheu no meio de um golpe anunciado; a quebra espera o golpe terminar. */
    default boolean cracked() { return false; }

    default boolean winding() { int s = state(); return s == 2 || s == 3; }
    default boolean broken() { return state() == 6; }
}
