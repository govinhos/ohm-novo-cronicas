package com.ohm.progress;

/**
 * Família de arma (0.9.0, doc 019): o conhecimento é da família, não do objeto. A espada de viagem e a de treino são
 * a mesma família e dividem maestria e árvore. Os nós de cada uma ficam em {@link Node}
 * e o perfil da arma em combat/Arms. A ordem é gravada no save: só acrescentar no fim.
 */
public enum Family {
    ESPADA("espada"), LANCA("lanca"),
    /** 0.10 (doc 024): cada jeito de lutar tem a própria maestria; trocar de caminho não apaga a do anterior. */
    ADAGA("adaga"), MARTELO("martelo"), MONTANTE("montante"), CURVA("curva"), FOICE("foice"), MANOPLA("manopla"),
    ARCO("arco"), CAJADO("cajado"), GRIMORIO("grimorio"), FOCO("foco");

    /** XP acumulado que abre cada grau (I a V). */
    public static final int[] GRADES = {0, 40, 120, 240, 400};
    public final String id;

    Family(String id) { this.id = id; }

    public static int grade(int xp) {
        int g = 1;
        while (g < GRADES.length && xp >= GRADES[g]) g++;
        return g;
    }
}
