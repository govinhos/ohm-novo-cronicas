package com.ohm.creature;

/** Criatura que o Bestiário reconhece: diz qual é a espécie, o golpe em curso e se está aberta. */
public interface Studied {
    Species species();
    /** Golpe anunciado ou em curso (0 nenhum). */
    int showing();
    boolean opened();
    /** Pode ser observada agora? Falso durante uma entrada em cena ou enquanto está escondida. */
    default boolean present() { return true; }
}
