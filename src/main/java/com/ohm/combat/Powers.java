package com.ohm.combat;

import com.ohm.progress.Family;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * As três Manifestações e o que cada habilidade faz com cada arma (0.10.5, orientação 027). É a fonte única: {@link Forms} fere com
 * estes números, o cliente desenha as mesmas medidas e a ficha da Arena ({@code PowerScreen}) mostra o mesmo desenho.
 *
 * <p>Para uma arma nova basta dizer a {@link Grip} dela em {@link Grip#of}. Para mudar um golpe, mude só a linha dele na tabela.</p>
 */
public final class Powers {
    /** Só acrescente no fim: o ordinal viaja no pedido. */
    public enum Power {
        NENHUMA, AETHR, ORUN, NHAR;
        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
        public static Power byId(int i) { return i > 0 && i < values().length ? values()[i] : NENHUMA; }
        /** A arma que melhor apresenta este poder. */
        public Arms.Profile show() { return this == ORUN ? Arms.LUA : this == NHAR ? Arms.PUNHOS : Arms.ARCO; }
    }

    /** Jeito de usar a arma. Famílias parecidas dividem o gesto; {@link #scale} acerta o tamanho. */
    public enum Grip {
        ESPADA, LANCA, FOICE, MARTELO, MANOPLA, ARCO, CAJADO, GRIMORIO;
        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
        public static Grip of(Family f) {
            return switch (f) {
                case LANCA -> LANCA;
                case FOICE -> FOICE;
                case MARTELO -> MARTELO;
                case MANOPLA -> MANOPLA;
                case ARCO -> ARCO;
                case CAJADO -> CAJADO;
                case GRIMORIO, FOCO -> GRIMORIO;
                default -> ESPADA;
            };
        }
        public static double scale(Family f) { return f == Family.MONTANTE ? 1.25 : f == Family.ADAGA ? 0.85 : 1; }
        /** O efeito nasce onde a mira aponta, e não no corpo. */
        public boolean far() { return this == ARCO || this == CAJADO || this == GRIMORIO; }
    }

    /**
     * LINE: comprimento, meia largura. ARC: raio, meio ângulo. RING: raio. CROSS: comprimento de cada corte, meia largura. PILLAR: raio,
     * altura do desenho. CHAIN: alcance do salto, quantos alvos. ZONE: raio, ticks (fere a cada {@link Forms#PULSE}).
     */
    public enum Shape { LINE, ARC, RING, CROSS, PILLAR, CHAIN, ZONE }

    /** O que o golpe faz além de ferir. Chefes recebem postura no lugar de prisão, empurrão e puxão. */
    public enum Act { NONE, PULL, PUSH, PIN, LIFT, HOOK, BREAK }

    /**
     * Um golpe da habilidade.
     * @param delay ticks até ferir
     * @param self  nasce no corpo (senão, no contato ou na mira)
     * @param ahead blocos à frente desse lugar
     */
    public record Beat(Shape shape, double a, double b, float damage, float posture, Act act, int delay, boolean self, double ahead) {}

    /** Reserva própria das habilidades, volta por segundo e silêncio antes de voltar (Recursos.md). */
    public static final int RESERVE = 60, BACK = 4, QUIET = 40;
    /** Custo, recarga e janela, por poder (na ordem de {@link Power}) e habilidade. */
    private static final int[][] COST = {{0, 0, 0}, {10, 12, 22}, {8, 12, 20}, {9, 12, 22}},
            COOL = {{0, 0, 0}, {100, 180, 440}, {120, 220, 480}, {120, 240, 480}},
            WINDOW = {{0, 0, 0}, {80, 40, 100}, {120, 0, 120}, {100, 120, 140}};

    public static int cost(Power p, int k) { return COST[p.ordinal()][k]; }
    public static int cool(Power p, int k) { return COOL[p.ordinal()][k]; }
    public static int window(Power p, int k) { return WINDOW[p.ordinal()][k]; }

    private static final double PI = Math.PI;
    private static final Map<Power, List<Map<Grip, List<Beat>>>> TABLE = new EnumMap<>(Power.class);

    private static void put(Power p, int k, Grip g, Beat... beats) {
        TABLE.computeIfAbsent(p, x -> List.of(new EnumMap<>(Grip.class), new EnumMap<>(Grip.class), new EnumMap<>(Grip.class))).get(k).put(g, List.of(beats));
    }

    public static List<Beat> beats(Power p, int k, Grip g) { var t = TABLE.get(p); return t == null ? List.of() : t.get(k).getOrDefault(g, List.of()); }

    static {
        // AETHR 1
        put(Power.AETHR, 0, Grip.ESPADA, new Beat(Shape.CROSS, 3.2, 1.3, 5f, 10f, Act.NONE, 5, true, 1.9));
        put(Power.AETHR, 0, Grip.LANCA, new Beat(Shape.LINE, 7, 0.6, 5f, 12f, Act.NONE, 5, true, 0));
        put(Power.AETHR, 0, Grip.FOICE, new Beat(Shape.ARC, 4.2, PI, 4.5f, 8f, Act.PULL, 6, true, 0));
        put(Power.AETHR, 0, Grip.MARTELO, new Beat(Shape.RING, 2.4, 0, 6f, 16f, Act.NONE, 12, true, 3.2));
        put(Power.AETHR, 0, Grip.MANOPLA, new Beat(Shape.LINE, 3.5, 0.8, 2f, 5f, Act.NONE, 3, true, 0), new Beat(Shape.LINE, 3.5, 0.8, 2f, 5f, Act.NONE, 6, true, 0), new Beat(Shape.LINE, 3.5, 0.8, 2f, 6f, Act.PUSH, 10, true, 0));
        put(Power.AETHR, 0, Grip.ARCO, new Beat(Shape.CHAIN, 6, 2, 4f, 6f, Act.NONE, 2, false, 0));
        put(Power.AETHR, 0, Grip.CAJADO, new Beat(Shape.CHAIN, 7, 3, 3f, 6f, Act.NONE, 2, false, 0));
        put(Power.AETHR, 0, Grip.GRIMORIO, new Beat(Shape.RING, 2, 0, 3f, 6f, Act.NONE, 2, false, 0), new Beat(Shape.RING, 2, 0, 3f, 8f, Act.PULL, 11, false, 0));
        // AETHR 2
        put(Power.AETHR, 1, Grip.ESPADA, new Beat(Shape.PILLAR, 1.2, 3, 6f, 14f, Act.BREAK, 1, false, 0));
        put(Power.AETHR, 1, Grip.LANCA, new Beat(Shape.PILLAR, 0.9, 4, 5f, 12f, Act.PIN, 1, false, 0));
        put(Power.AETHR, 1, Grip.FOICE, new Beat(Shape.RING, 4.5, 0, 2f, 6f, Act.PULL, 1, false, 0), new Beat(Shape.PILLAR, 1.5, 3, 5f, 10f, Act.BREAK, 9, false, 0));
        put(Power.AETHR, 1, Grip.MARTELO, new Beat(Shape.RING, 4, 0, 7f, 22f, Act.PUSH, 1, false, 0));
        put(Power.AETHR, 1, Grip.MANOPLA, new Beat(Shape.PILLAR, 1, 2, 2f, 4f, Act.LIFT, 1, false, 0), new Beat(Shape.PILLAR, 1.6, 4, 5f, 16f, Act.BREAK, 12, false, 0));
        put(Power.AETHR, 1, Grip.ARCO, new Beat(Shape.ZONE, 3, 30, 1f, 2f, Act.PULL, 1, false, 0), new Beat(Shape.RING, 3, 0, 5f, 12f, Act.NONE, 32, false, 0));
        put(Power.AETHR, 1, Grip.CAJADO, new Beat(Shape.PILLAR, 1.6, 3, 2.5f, 6f, Act.NONE, 1, false, 0), new Beat(Shape.PILLAR, 1.6, 3, 2.5f, 6f, Act.NONE, 8, false, 0), new Beat(Shape.PILLAR, 1.6, 4, 3f, 8f, Act.BREAK, 15, false, 0));
        put(Power.AETHR, 1, Grip.GRIMORIO, new Beat(Shape.ZONE, 3, 60, 1.5f, 3f, Act.PIN, 1, false, 0));
        // AETHR 3
        put(Power.AETHR, 2, Grip.ESPADA, new Beat(Shape.CROSS, 3.2, 1.3, 6f, 12f, Act.NONE, 3, false, 0));
        put(Power.AETHR, 2, Grip.LANCA, new Beat(Shape.LINE, 8, 0.7, 6f, 12f, Act.NONE, 3, true, 0));
        put(Power.AETHR, 2, Grip.FOICE, new Beat(Shape.ARC, 4, PI, 5f, 10f, Act.PULL, 3, true, 0));
        put(Power.AETHR, 2, Grip.MARTELO, new Beat(Shape.RING, 3.2, 0, 5f, 16f, Act.PUSH, 1, false, 0), new Beat(Shape.RING, 3.2, 0, 5f, 16f, Act.PUSH, 6, true, 0));
        put(Power.AETHR, 2, Grip.MANOPLA, new Beat(Shape.PILLAR, 1.6, 2, 2f, 5f, Act.NONE, 2, false, 0), new Beat(Shape.PILLAR, 1.6, 2, 2f, 5f, Act.NONE, 6, false, 0), new Beat(Shape.PILLAR, 1.6, 2, 3f, 8f, Act.BREAK, 11, false, 0));
        put(Power.AETHR, 2, Grip.ARCO, new Beat(Shape.CHAIN, 14, 3, 5f, 8f, Act.NONE, 4, true, 0));
        put(Power.AETHR, 2, Grip.CAJADO, new Beat(Shape.RING, 2.6, 0, 3f, 8f, Act.PUSH, 2, true, 0));
        put(Power.AETHR, 2, Grip.GRIMORIO, new Beat(Shape.ZONE, 2.6, 30, 1f, 2f, Act.PIN, 1, false, 0), new Beat(Shape.RING, 2.8, 0, 6f, 14f, Act.NONE, 34, false, 0));
        // ORUN 1
        put(Power.ORUN, 0, Grip.ESPADA, new Beat(Shape.LINE, 4, 0.8, 5f, 8f, Act.NONE, 2, false, 0));
        put(Power.ORUN, 0, Grip.LANCA, new Beat(Shape.LINE, 6, 0.6, 5f, 8f, Act.NONE, 2, false, 0));
        put(Power.ORUN, 0, Grip.FOICE, new Beat(Shape.ARC, 3.4, 1.6, 4.5f, 8f, Act.NONE, 2, false, -1));
        put(Power.ORUN, 0, Grip.MARTELO, new Beat(Shape.RING, 3, 0, 6f, 14f, Act.NONE, 5, false, 0));
        put(Power.ORUN, 0, Grip.MANOPLA, new Beat(Shape.PILLAR, 1.3, 2, 3.5f, 6f, Act.NONE, 4, false, 0), new Beat(Shape.PILLAR, 1.3, 3, 4.5f, 10f, Act.BREAK, 11, false, 0));
        put(Power.ORUN, 0, Grip.ARCO, new Beat(Shape.RING, 2.4, 0, 5f, 8f, Act.NONE, 1, false, 0));
        put(Power.ORUN, 0, Grip.CAJADO, new Beat(Shape.CHAIN, 5, 2, 4f, 6f, Act.NONE, 6, false, 0));
        put(Power.ORUN, 0, Grip.GRIMORIO, new Beat(Shape.ZONE, 2.2, 60, 1.2f, 2f, Act.NONE, 1, false, 0));
        // ORUN 2
        put(Power.ORUN, 1, Grip.ESPADA, new Beat(Shape.LINE, 5, 1, 4f, 12f, Act.PIN, 4, true, 0));
        put(Power.ORUN, 1, Grip.LANCA, new Beat(Shape.LINE, 8, 0.7, 4f, 12f, Act.PIN, 4, true, 0));
        put(Power.ORUN, 1, Grip.FOICE, new Beat(Shape.ARC, 5.5, 1.2, 4f, 12f, Act.PIN, 5, true, 0));
        put(Power.ORUN, 1, Grip.MARTELO, new Beat(Shape.RING, 4, 0, 4f, 18f, Act.PIN, 5, true, 0));
        put(Power.ORUN, 1, Grip.MANOPLA, new Beat(Shape.LINE, 6, 0.8, 3f, 12f, Act.HOOK, 4, true, 0));
        put(Power.ORUN, 1, Grip.ARCO, new Beat(Shape.RING, 2.6, 0, 4f, 12f, Act.PIN, 5, false, 0));
        put(Power.ORUN, 1, Grip.CAJADO, new Beat(Shape.PILLAR, 1.4, 3, 4f, 12f, Act.PIN, 4, false, 0), new Beat(Shape.CHAIN, 5, 2, 2f, 8f, Act.PIN, 9, false, 0));
        put(Power.ORUN, 1, Grip.GRIMORIO, new Beat(Shape.ZONE, 3, 50, 0.8f, 3f, Act.PIN, 2, false, 0));
        // ORUN 3
        put(Power.ORUN, 2, Grip.ESPADA, new Beat(Shape.CROSS, 3, 1.2, 5f, 10f, Act.NONE, 1, false, 0));
        put(Power.ORUN, 2, Grip.LANCA, new Beat(Shape.LINE, 5, 0.7, 5f, 10f, Act.NONE, 1, false, 0));
        put(Power.ORUN, 2, Grip.FOICE, new Beat(Shape.ARC, 3.6, PI, 4.5f, 8f, Act.PULL, 1, false, 0));
        put(Power.ORUN, 2, Grip.MARTELO, new Beat(Shape.RING, 3.6, 0, 5f, 16f, Act.PUSH, 1, false, 0));
        put(Power.ORUN, 2, Grip.MANOPLA, new Beat(Shape.PILLAR, 1.5, 3, 5f, 10f, Act.LIFT, 1, false, 0));
        put(Power.ORUN, 2, Grip.ARCO, new Beat(Shape.LINE, 8, 1, 5f, 8f, Act.NONE, 1, false, -1));
        put(Power.ORUN, 2, Grip.CAJADO, new Beat(Shape.RING, 2.6, 0, 4.5f, 8f, Act.NONE, 1, false, 0));
        put(Power.ORUN, 2, Grip.GRIMORIO, new Beat(Shape.ZONE, 2.4, 30, 1.5f, 3f, Act.NONE, 1, false, 0));
        // NHAR 1
        put(Power.NHAR, 0, Grip.ESPADA, new Beat(Shape.LINE, 5, 0.8, 5f, 10f, Act.HOOK, 5, true, 0));
        put(Power.NHAR, 0, Grip.LANCA, new Beat(Shape.LINE, 7, 0.6, 5f, 10f, Act.HOOK, 5, true, 0));
        put(Power.NHAR, 0, Grip.FOICE, new Beat(Shape.ARC, 5, 1.1, 4f, 8f, Act.HOOK, 6, true, 0));
        put(Power.NHAR, 0, Grip.MARTELO, new Beat(Shape.RING, 2.4, 0, 6f, 18f, Act.NONE, 11, true, 4));
        put(Power.NHAR, 0, Grip.MANOPLA, new Beat(Shape.LINE, 5.5, 0.7, 5f, 14f, Act.HOOK, 4, true, 0));
        put(Power.NHAR, 0, Grip.ARCO, new Beat(Shape.PILLAR, 1.1, 2, 4f, 10f, Act.BREAK, 1, false, 0));
        put(Power.NHAR, 0, Grip.CAJADO, new Beat(Shape.CROSS, 2.6, 1.1, 5f, 8f, Act.NONE, 2, false, 0));
        put(Power.NHAR, 0, Grip.GRIMORIO, new Beat(Shape.CROSS, 2.4, 1.2, 3f, 8f, Act.PIN, 2, false, 0));
        // NHAR 2
        put(Power.NHAR, 1, Grip.ESPADA, new Beat(Shape.CROSS, 3, 1.2, 5f, 14f, Act.NONE, 2, false, 0));
        put(Power.NHAR, 1, Grip.LANCA, new Beat(Shape.LINE, 5, 0.7, 5f, 14f, Act.PUSH, 2, true, 0));
        put(Power.NHAR, 1, Grip.FOICE, new Beat(Shape.ARC, 3.6, PI, 4f, 12f, Act.PULL, 2, true, 0));
        put(Power.NHAR, 1, Grip.MARTELO, new Beat(Shape.RING, 3, 0, 5f, 24f, Act.PUSH, 2, true, 0));
        put(Power.NHAR, 1, Grip.MANOPLA, new Beat(Shape.PILLAR, 1.2, 2, 4f, 24f, Act.BREAK, 2, false, 0));
        put(Power.NHAR, 1, Grip.ARCO, new Beat(Shape.RING, 2.6, 0, 3f, 10f, Act.PUSH, 1, true, 0));
        put(Power.NHAR, 1, Grip.CAJADO, new Beat(Shape.RING, 2.8, 0, 3f, 12f, Act.PUSH, 1, true, 0));
        put(Power.NHAR, 1, Grip.GRIMORIO, new Beat(Shape.ZONE, 2.6, 40, 1f, 4f, Act.PIN, 1, true, 0));
        // NHAR 3
        put(Power.NHAR, 2, Grip.ESPADA, new Beat(Shape.CROSS, 2.4, 1, 3f, 6f, Act.NONE, 2, false, 0));
        put(Power.NHAR, 2, Grip.LANCA, new Beat(Shape.LINE, 3, 0.6, 2.5f, 6f, Act.NONE, 2, false, 0));
        put(Power.NHAR, 2, Grip.FOICE, new Beat(Shape.ARC, 2.8, PI, 2.5f, 5f, Act.NONE, 2, false, 0));
        put(Power.NHAR, 2, Grip.MARTELO, new Beat(Shape.RING, 2.4, 0, 3f, 10f, Act.NONE, 3, false, 0));
        put(Power.NHAR, 2, Grip.MANOPLA, new Beat(Shape.CROSS, 2, 0.9, 1.5f, 4f, Act.NONE, 2, false, 0), new Beat(Shape.CROSS, 2, 0.9, 1.5f, 4f, Act.NONE, 5, false, 0));
        put(Power.NHAR, 2, Grip.ARCO, new Beat(Shape.CHAIN, 5, 1, 3f, 6f, Act.NONE, 2, false, 0));
        put(Power.NHAR, 2, Grip.CAJADO, new Beat(Shape.CROSS, 2.4, 1, 2.5f, 5f, Act.NONE, 2, false, 0));
        put(Power.NHAR, 2, Grip.GRIMORIO, new Beat(Shape.PILLAR, 1.2, 2, 2.5f, 5f, Act.NONE, 2, false, 0));
    }

    private Powers() {}
}
