package com.ohm.campaign;

/**
 * Regiões ligadas de Aevyr (0.9.0, doc 019 §Mundo). Som, montaria, guia e montagem perguntam aqui onde o jogador está;
 * nenhuma delas guarda coordenadas próprias.
 *
 * <p>A estrada para Merrow tem só a saída nesta versão. O desenho dela já está fixado em trechos com um ponto de decisão
 * cada: quando a Q03 vier, cada trecho nasce separado, com versão própria por mundo, à frente de quem cavalga, como
 * {@link Outland} já faz com o vale.</p>
 */
public enum Region {
    ELDHOLLOW, HAVENFALL, MERROW, PATIO;

    /** Comprimento planejado de cada trecho da estrada para Merrow (total de 1.050 blocos). */
    public static final int[] MERROW_SEGMENTS = {200, 220, 180, 240, 210};

    public static Region of(double x, double z) {
        if (x > 3000) return PATIO;
        if (Havenfall.contains(x, z)) return HAVENFALL;
        return ELDHOLLOW;
    }

    /** Nome no atlas ({@link Atlas}); o pátio não é um lugar do mapa. */
    public String id() { return "regiao." + name().toLowerCase(java.util.Locale.ROOT); }
    public String key() { return "ohm." + id(); }

    /** Fora dos muros a montaria trota e galopa; nas ruas de Havenfall ela só anda. */
    public boolean rideable() { return this == ELDHOLLOW || this == MERROW; }
}
