package com.ohm.combat;

import com.ohm.progress.Family;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * As três Manifestações e o que cada habilidade faz com cada arma (0.10.5, orientação 027). É a fonte única: {@link Forms} fere com
 * estes números, o cliente desenha as mesmas medidas e a ficha da Arena ({@code PowerSketch}) mostra o mesmo desenho.
 *
 * <p>Para uma arma nova basta dizer a {@link Grip} dela em {@link Grip#of}. Para mudar um golpe, mude só a linha dele na tabela.</p>
 */
public final class Powers {
    /** Só acrescente no fim: o ordinal viaja no pedido. AVESSO (0.10.7) é a quarta via, secreta na campanha. */
    public enum Power {
        NENHUMA, AETHR, ORUN, NHAR, AVESSO;
        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
        public static Power byId(int i) { return i > 0 && i < values().length ? values()[i] : NENHUMA; }
        /** Em silhueta na campanha até as missões dela. */
        public boolean secret() { return this == AVESSO; }
        /** A arma que melhor apresenta este poder. */
        public Arms.Profile show() { return this == ORUN ? Arms.LUA_COLOSSAL : this == NHAR ? Arms.PUNHOS : Arms.ARCO; }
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
        /** Mão vazia ou item fora do arsenal: a Manifestação age com as medidas comuns, sem fingir uma arma. */
        static Grip of(Arms.Profile arm) { return arm == null ? ESPADA : of(arm.family()); }
        static double scale(Arms.Profile arm) { return arm == null ? 1 : scale(arm.family()); }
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
    public static final int RESERVE = 60, BACK = 6, QUIET = 20;
    /**
     * Cada poder tem quinze habilidades em três ramos (0.10.6, orientação 028). O número {@code k} é estável: 0 a 2 fundamentos, 3 a 8
     * laterais (duas por ramo), 9 a 11 domínios, 12 a 14 supremas. O save usa o nome ({@link #id}), nunca o número.
     */
    public static final int TREE = 15, SIDE = 3, MASTER = 9, CROWN = 12;
    private static final String[][] IDS = {{},
            {"desvio", "peso", "retorno", "finta", "rasante", "pluma", "prumo", "volta", "margem", "angulo", "contrapeso", "corte", "prismas", "firmamento", "constelacao"},
            {"brasa", "seiva", "vapor", "fagulha", "tempera", "enxerto", "casca", "orvalho", "respiro", "rastro", "caminho", "valvula", "sol", "bosque", "mare"},
            {"tendao", "memoria", "muda", "garra", "fibra", "escama", "breve", "feral", "pedra", "segundo", "resposta", "troca", "cacada", "bastiao", "ancestral"}, {}};
    /** Para que serve cada uma, no filtro do Atlas: D dano, C controle, G defesa, M movimento, A apoio. */
    private static final String[] ROLES = {"", "DCMMDMGMMDDCDCM", "DCCDGCGAMDACDCD", "DGDMDGMMGDDMDGD", ""};

    /**
     * O que veio depois da árvore (0.10.7, orientação 029): números a partir de {@link #TREE}, na ordem da lista. Só acrescente no fim.
     * @param crown  suprema: divide a tecla 4 com as outras
     * @param parent habilidade de que esta é resultado (aparece no Atlas, mas não vai para tecla nenhuma), ou −1
     */
    private record Extra(Power power, String id, char role, int cost, int cool, int window, boolean crown, int parent) {}
    /** No lugar do pai: só existe no novo combate da Arena, com tecla fixa. */
    private static final int FRESH = -2;
    private static final List<Extra> EXTRAS = List.of(
            // Aethr: tempo, espaço e gravidade
            new Extra(Power.AETHR, "guardado", 'C', 12, 10, 60, false, -1), new Extra(Power.AETHR, "dobra", 'D', 16, 14, 120, false, -1),
            new Extra(Power.AETHR, "queda", 'C', 16, 14, 100, false, -1), new Extra(Power.AETHR, "horizonte", 'C', 0, 60, 110, true, -1),
            // Orun: o Encontro e o que sai dele, uma matéria só ou duas juntas (Matter)
            new Extra(Power.ORUN, "encontro", 'D', 14, 5, 0, false, -1),
            new Extra(Power.ORUN, "fogo", 'D', 10, 4, 34, false, FRESH), new Extra(Power.ORUN, "agua", 'C', 10, 4, 34, false, FRESH),
            new Extra(Power.ORUN, "terra", 'G', 10, 5, 60, false, FRESH), new Extra(Power.ORUN, "ar", 'M', 8, 4, 34, false, FRESH),
            new Extra(Power.ORUN, "jato", 'D', 14, 5, 0, false, 15), new Extra(Power.ORUN, "gelo", 'M', 14, 5, 120, false, 15),
            new Extra(Power.ORUN, "barro", 'C', 14, 5, 80, false, 15), new Extra(Power.ORUN, "escoria", 'G', 14, 5, 140, false, 15),
            new Extra(Power.ORUN, "termica", 'M', 14, 5, 40, false, 15), new Extra(Power.ORUN, "abrasao", 'D', 14, 5, 100, false, 15),
            new Extra(Power.ORUN, "ciclo", 'C', 0, 40, 0, true, FRESH),
            // Nhar: membros, costelas e o que os mortos deixam
            new Extra(Power.NHAR, "bracos", 'D', 18, 16, 120, false, -1), new Extra(Power.NHAR, "costelas", 'G', 15, 13, 120, false, -1),
            new Extra(Power.NHAR, "vestigio", 'D', 16, 12, 0, false, -1), new Extra(Power.NHAR, "cortejo", 'D', 0, 60, 160, true, -1),
            // Avesso: uma regra por vez
            new Extra(Power.AVESSO, "erro", 'D', 14, 10, 120, false, -1), new Extra(Power.AVESSO, "nome", 'G', 14, 14, 240, false, -1),
            new Extra(Power.AVESSO, "pagina", 'G', 16, 14, 140, false, -1), new Extra(Power.AVESSO, "ausencias", 'M', 16, 16, 200, false, -1),
            new Extra(Power.AVESSO, "testemunha", 'D', 16, 14, 160, false, -1), new Extra(Power.AVESSO, "duelo", 'C', 18, 18, 160, false, -1),
            new Extra(Power.AVESSO, "clausula", 'A', 0, 110, 200, true, -1),
            new Extra(Power.AVESSO, "emprestimo_margem", 'M', 6, 8, 0, false, -1), new Extra(Power.AVESSO, "emprestimo_brasa", 'D', 6, 8, 0, false, -1),
            new Extra(Power.AVESSO, "emprestimo_osso", 'G', 6, 8, 60, false, -1),
            // 0.10.14: o novo combate de Aethr e de Nhar, uma tecla para cada uma (Four). A suprema de Aethr é a Queda do Firmamento, da árvore
            new Extra(Power.AETHR, "ruptura", 'M', 10, 6, 44, false, FRESH), new Extra(Power.AETHR, "singularidade", 'C', 12, 9, 100, false, FRESH),
            new Extra(Power.AETHR, "intervalo", 'C', 12, 11, 100, false, FRESH), new Extra(Power.AETHR, "inversao", 'D', 12, 9, 52, false, FRESH),
            new Extra(Power.NHAR, "abismo", 'D', 10, 6, 100, false, FRESH), new Extra(Power.NHAR, "profana", 'D', 13, 11, 160, false, FRESH),
            new Extra(Power.NHAR, "viva", 'G', 11, 10, 120, false, FRESH), new Extra(Power.NHAR, "procissao", 'D', 12, 9, 52, false, FRESH),
            new Extra(Power.NHAR, "primordial", 'D', 0, 50, 260, true, FRESH)
    );
    private static final Extra[][] MORE = new Extra[Power.values().length][];
    static { for (Power p : Power.values()) MORE[p.ordinal()] = EXTRAS.stream().filter(e -> e.power == p).toArray(Extra[]::new); }
    /** Tamanho de qualquer vetor por habilidade. */
    public static final int N = TREE + 16;

    private static Extra extra(Power p, int k) { int i = k - TREE; Extra[] m = MORE[p.ordinal()]; return i >= 0 && i < m.length ? m[i] : null; }
    /** Os números que existem neste poder, em ordem. */
    public static List<Integer> list(Power p) {
        List<Integer> out = new java.util.ArrayList<>();
        for (int k = 0; k < IDS[p.ordinal()].length; k++) out.add(k);
        for (int i = 0; i < MORE[p.ordinal()].length; i++) out.add(TREE + i);
        return out;
    }
    public static boolean exists(Power p, int k) { return p != Power.NENHUMA && k >= 0 && (k < TREE ? k < IDS[p.ordinal()].length : extra(p, k) != null); }
    public static boolean crown(Power p, int k) { Extra e = extra(p, k); return e != null ? e.crown : k >= CROWN && k < TREE; }
    /** Resultado de outra habilidade: não se equipa. */
    public static boolean fruit(Power p, int k) { Extra e = extra(p, k); return e != null && e.parent >= 0; }
    /** Do novo combate ({@code Four}): tem tecla própria e também não se equipa. */
    public static boolean fresh(Power p, int k) { Extra e = extra(p, k); return e != null && e.parent == FRESH; }
    public static int parent(Power p, int k) { Extra e = extra(p, k); return e != null && e.parent >= 0 ? e.parent : k; }
    public static char role(Power p, int k) { Extra e = extra(p, k); return e != null ? e.role : ROLES[p.ordinal()].charAt(k); }

    /** Coluna da árvore (0 a 2). */
    public static int branch(int k) { return k < SIDE ? k : k < MASTER ? (k - SIDE) / 2 : k % 3; }
    /** 0 fundamento, 1 lateral, 2 domínio, 3 suprema, 4 fora da árvore. */
    public static int tier(int k) { return k < SIDE ? 0 : k < MASTER ? 1 : k < CROWN ? 2 : k < TREE ? 3 : 4; }
    /** Pontos que o nó custa. */
    public static int price(int k) { return Math.min(2, tier(k)); }
    /** Nome no save e nos marcos. */
    public static String id(Power p, int k) { Extra e = extra(p, k); return p.id() + "." + (e != null ? e.id : IDS[p.ordinal()][k]); }
    public static int byId(Power p, String id) { for (int k : list(p)) if (id(p, k).equals(id)) return k; return -1; }

    /** Custo na reserva (as supremas pagam com Ímpeto), recarga em segundos e janela em ticks, por poder e habilidade. */
    private static final int[][] COST = {{},
            {10, 12, 22, 8, 12, 8, 12, 10, 14, 16, 16, 18, 0, 0, 0}, {8, 12, 20, 9, 12, 8, 14, 8, 12, 16, 16, 17, 0, 0, 0}, {9, 12, 22, 8, 11, 9, 12, 10, 12, 15, 16, 17, 0, 0, 0}},
            COOL = {{},
            {5, 9, 22, 6, 8, 7, 9, 8, 12, 12, 13, 15, 60, 60, 45}, {6, 11, 24, 7, 10, 7, 13, 6, 10, 14, 14, 16, 60, 60, 60}, {6, 12, 24, 6, 8, 7, 11, 8, 10, 13, 14, 15, 60, 60, 60}},
            WINDOW = {{},
            {80, 40, 100, 30, 100, 30, 40, 80, 80, 120, 60, 160, 140, 44, 120}, {120, 0, 120, 0, 120, 120, 80, 100, 0, 100, 120, 60, 160, 140, 100}, {100, 120, 140, 0, 40, 60, 0, 40, 60, 120, 80, 100, 140, 140, 180}};

    public static int cost(Power p, int k) { Extra e = extra(p, k); return e != null ? e.cost : COST[p.ordinal()][k]; }
    public static int cool(Power p, int k) { Extra e = extra(p, k); return (e != null ? e.cool : COOL[p.ordinal()][k]) * 20; }
    public static int window(Power p, int k) { Extra e = extra(p, k); return e != null ? e.window : WINDOW[p.ordinal()][k]; }

    private static final double PI = Math.PI;
    private static final Map<Power, List<Map<Grip, List<Beat>>>> TABLE = new EnumMap<>(Power.class);

    private static void put(Power p, int k, Grip g, Beat... beats) {
        TABLE.computeIfAbsent(p, x -> List.of(new EnumMap<>(Grip.class), new EnumMap<>(Grip.class), new EnumMap<>(Grip.class))).get(k).put(g, List.of(beats));
    }

    private static List<Beat> table(Power p, int k, Grip g) { var t = TABLE.get(p); return t == null ? List.of() : t.get(k).getOrDefault(g, List.of()); }

    /** Armas que dividem o jeito de outra, mas respondem ao fundamento com desenho próprio: nome da arma + poder + ramo. */
    private static final Map<String, List<Beat>> OWN = new java.util.HashMap<>();
    private static void own(Arms.Profile arm, Power p, int k, Beat... beats) { OWN.put(arm.id() + p.ordinal() + k, List.of(beats)); }

    /** Golpe de uma técnica da árvore: tamanho e força; a arma dá o gesto ({@link #gesture}). */
    private record Tech(double size, float damage, float posture, Act act, int delay, boolean self) {}
    private static final Map<Integer, Tech> TECHS = new java.util.HashMap<>();
    private static final Map<Integer, List<Beat>> FIXED = new java.util.HashMap<>();
    private static void tech(Power p, int k, double size, double damage, double posture, Act act, int delay, boolean self) { TECHS.put(p.ordinal() * N + k, new Tech(size, (float) damage, (float) posture, act, delay, self)); }
    private static void fixed(Power p, int k, Beat... beats) { FIXED.put(p.ordinal() * N + k, List.of(beats)); }

    /** O caminho natural de cada arma até o alvo. */
    private static Beat gesture(Grip g, Tech t) {
        boolean me = t.self;
        return switch (g) {
            case ESPADA -> new Beat(Shape.CROSS, 3 * t.size, 1.2, t.damage, t.posture, t.act, t.delay, me, me ? 1.8 : 0);
            case LANCA -> new Beat(Shape.LINE, 5.5 * t.size, 0.6, t.damage, t.posture, t.act, t.delay, true, 0);
            case FOICE -> new Beat(Shape.ARC, 3.8 * t.size, 1.9, t.damage, t.posture, t.act, t.delay, true, 0);
            case MARTELO -> new Beat(Shape.RING, 2.6 * t.size, 0, t.damage, t.posture, t.act, t.delay + 2, me, me ? 2 : 0);
            case MANOPLA -> new Beat(Shape.PILLAR, 1.3 * t.size, 2, t.damage, t.posture, t.act, t.delay, me, me ? 1.5 : 0);
            case ARCO -> me ? new Beat(Shape.LINE, 8 * t.size, 0.55, t.damage, t.posture, t.act, t.delay, true, 0) : new Beat(Shape.RING, 1.7 * t.size, 0, t.damage, t.posture, t.act, t.delay, false, 0);
            case CAJADO -> me ? new Beat(Shape.LINE, 7 * t.size, 0.5, t.damage, t.posture, t.act, t.delay, true, 0) : new Beat(Shape.CHAIN, 5 * t.size, 2, t.damage * 0.7f, t.posture * 0.7f, t.act, t.delay, false, 0);
            case GRIMORIO -> new Beat(Shape.RING, 2.2 * t.size, 0, t.damage, t.posture, t.act, t.delay, me, me ? 2.4 : 0);
        };
    }

    /** O que a habilidade golpeia com esta arma. Vazio: ela age no corpo, no terreno ou na defesa, sem ferir por si. */
    public static List<Beat> beats(Power p, int k, Arms.Profile arm) {
        if (p == Power.NENHUMA || arm == null) return List.of();
        Grip g = Grip.of(arm);
        List<Beat> out;
        if (k < SIDE) {
            out = OWN.get(root(arm) + p.ordinal() + k);
            if (out == null) out = table(p, k, g);
        } else if (FIXED.containsKey(p.ordinal() * N + k)) return FIXED.get(p.ordinal() * N + k); // regra própria: supremas e trajetos
        else {
            Tech t = TECHS.get(p.ordinal() * N + k);
            out = t == null ? List.of() : List.of(gesture(g, t));
        }
        return arm.colossal() ? out.stream().map(b -> new Beat(b.shape, b.a * 1.12, b.b, b.damage, b.posture, b.act, b.delay + 3, b.self, b.ahead)).toList() : out; // maior e mais tarde
    }

    /** Arma de origem: a de treino e a colossal seguem o gesto dela. A espada de treino é uma arma à parte. */
    public static String root(Arms.Profile arm) {
        if (arm == Arms.PRACTICE) return arm.id();
        if (arm == Arms.SABRE) return Arms.HORIZONTE.id(); // mesma família: os poderes saem pela mesma curva
        return arm.guide();
    }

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

    private static Beat line(double len, double wide, double dmg, double post, Act act, int delay) { return new Beat(Shape.LINE, len, wide, (float) dmg, (float) post, act, delay, true, 0); }
    private static Beat ring(double r, double dmg, double post, Act act, int delay, boolean self, double ahead) { return new Beat(Shape.RING, r, 0, (float) dmg, (float) post, act, delay, self, ahead); }
    private static Beat arc(double r, double half, double dmg, double post, Act act, int delay) { return new Beat(Shape.ARC, r, half, (float) dmg, (float) post, act, delay, true, 0); }
    private static Beat cross(double len, double dmg, double post, Act act, int delay, boolean self, double ahead) { return new Beat(Shape.CROSS, len, 1.2, (float) dmg, (float) post, act, delay, self, ahead); }
    private static Beat pillar(double r, double tall, double dmg, double post, Act act, int delay) { return new Beat(Shape.PILLAR, r, tall, (float) dmg, (float) post, act, delay, false, 0); }

    static { // gestos próprios (Trilhas.md, tabelas por arma)
        Power a = Power.AETHR, o = Power.ORUN, n = Power.NHAR;
        // Espada de treino: pomo, contragolpe curto e distância de treino
        own(Arms.PRACTICE, a, 0, line(2.4, 0.7, 2, 8, Act.BREAK, 3), cross(2.8, 3, 6, Act.NONE, 8, true, 1.6));
        own(Arms.PRACTICE, a, 1, pillar(1, 2, 5, 16, Act.NONE, 2));
        own(Arms.PRACTICE, a, 2, line(4, 0.6, 5, 10, Act.PUSH, 3));
        own(Arms.PRACTICE, o, 0, arc(2.6, 0.9, 4, 8, Act.NONE, 2));
        own(Arms.PRACTICE, o, 1, ring(2, 3, 12, Act.PIN, 4, true, 1.6));
        own(Arms.PRACTICE, o, 2, arc(3.4, 1.2, 3, 12, Act.PUSH, 1));
        own(Arms.PRACTICE, n, 0, line(4, 0.6, 4, 9, Act.NONE, 3));
        own(Arms.PRACTICE, n, 1, arc(2.8, 0.9, 4, 14, Act.PUSH, 2));
        own(Arms.PRACTICE, n, 2, pillar(1.1, 2, 3, 6, Act.NONE, 2));
        // Dentes do Vau: duas lâminas, dois tempos
        own(Arms.DENTES, a, 0, cross(2.4, 2.5, 5, Act.NONE, 3, true, 1.3), cross(2.4, 2.5, 5, Act.NONE, 7, true, 2.4));
        own(Arms.DENTES, a, 1, pillar(1, 2, 3, 6, Act.PIN, 1), pillar(1, 3, 3, 8, Act.BREAK, 5));
        own(Arms.DENTES, a, 2, line(5, 0.45, 6, 9, Act.NONE, 2));
        own(Arms.DENTES, o, 0, pillar(1, 2, 2, 3, Act.NONE, 1), arc(2.6, 1.4, 3.5, 6, Act.NONE, 5));
        own(Arms.DENTES, o, 1, ring(1.8, 3, 9, Act.PIN, 3, true, 1));
        own(Arms.DENTES, o, 2, cross(2.4, 2.5, 5, Act.NONE, 1, false, 0), ring(2, 2.5, 5, Act.NONE, 6, true, 0));
        own(Arms.DENTES, n, 0, line(4.5, 0.4, 2.5, 5, Act.NONE, 2), line(5.5, 0.4, 3, 6, Act.HOOK, 6));
        own(Arms.DENTES, n, 1, arc(2.4, Math.PI, 4, 12, Act.NONE, 2));
        own(Arms.DENTES, n, 2, cross(1.9, 1.4, 3, Act.NONE, 1, false, 0), cross(1.9, 1.4, 3, Act.NONE, 4, false, 0));
        // Fio da Vigília: guarda que responde
        own(Arms.VIGILIA, a, 0, arc(3.4, 0.8, 5, 12, Act.NONE, 4));
        own(Arms.VIGILIA, a, 1, arc(3, 1.1, 5, 18, Act.BREAK, 1));
        own(Arms.VIGILIA, a, 2, line(6, 0.55, 6, 14, Act.NONE, 4));
        own(Arms.VIGILIA, o, 0, arc(3.2, 1.0, 5, 10, Act.NONE, 2));
        own(Arms.VIGILIA, o, 1, ring(2.4, 3, 14, Act.PIN, 4, true, 0));
        own(Arms.VIGILIA, o, 2, line(4.5, 1.6, 4, 10, Act.PUSH, 1));
        own(Arms.VIGILIA, n, 0, line(5.5, 0.7, 5, 12, Act.NONE, 4));
        own(Arms.VIGILIA, n, 1, arc(3.4, 1.2, 5, 18, Act.BREAK, 2));
        own(Arms.VIGILIA, n, 2, arc(2.8, 1, 3, 8, Act.NONE, 2));
        // Costela do Açude: comporta que abre para os lados
        own(Arms.COSTELA, a, 0, new Beat(Shape.LINE, 5.5, 1.3, 6f, 14f, Act.NONE, 8, true, 0));
        own(Arms.COSTELA, a, 1, new Beat(Shape.LINE, 4.5, 0.9, 7f, 22f, Act.BREAK, 1, true, 0));
        own(Arms.COSTELA, a, 2, new Beat(Shape.LINE, 7, 1.1, 6f, 14f, Act.PUSH, 3, true, 0));
        own(Arms.COSTELA, o, 0, new Beat(Shape.LINE, 5, 1, 6f, 10f, Act.NONE, 4, true, 0));
        own(Arms.COSTELA, o, 1, new Beat(Shape.ARC, 5, 1.5, 4f, 14f, Act.PIN, 5, true, 0));
        own(Arms.COSTELA, o, 2, ring(2, 3, 8, Act.PUSH, 1, false, 0), new Beat(Shape.ARC, 4.6, 1.3, 4f, 10f, Act.PUSH, 6, true, 0));
        own(Arms.COSTELA, n, 0, new Beat(Shape.LINE, 6, 1.1, 6f, 14f, Act.NONE, 9, true, 0));
        own(Arms.COSTELA, n, 1, new Beat(Shape.ARC, 3.8, 1.1, 5f, 24f, Act.PUSH, 2, true, 0));
        own(Arms.COSTELA, n, 2, new Beat(Shape.LINE, 3.6, 1, 3.5f, 9f, Act.NONE, 3, true, 0));
        // Horizonte Partido: ida e volta, uma marca só
        own(Arms.HORIZONTE, a, 0, new Beat(Shape.LINE, 5.5, 0.6, 3f, 5f, Act.NONE, 3, true, 0), new Beat(Shape.LINE, 5.5, 0.6, 3f, 6f, Act.PULL, 12, true, 0));
        own(Arms.HORIZONTE, a, 1, arc(4, 0.9, 6, 16, Act.PULL, 7));
        own(Arms.HORIZONTE, a, 2, arc(4, 1.6, 6, 11, Act.NONE, 4));
        own(Arms.HORIZONTE, o, 0, arc(4.4, 1, 5, 8, Act.NONE, 2));
        own(Arms.HORIZONTE, o, 1, new Beat(Shape.ARC, 5, 0.8, 4f, 12f, Act.PIN, 4, true, 0));
        own(Arms.HORIZONTE, o, 2, new Beat(Shape.LINE, 5, 0.8, 5f, 9f, Act.PULL, 7, true, 0));
        own(Arms.HORIZONTE, n, 0, new Beat(Shape.LINE, 6.5, 0.5, 5f, 9f, Act.NONE, 4, true, 0));
        own(Arms.HORIZONTE, n, 1, arc(3.4, 2.2, 4, 13, Act.NONE, 2));
        own(Arms.HORIZONTE, n, 2, cross(2.4, 3, 6, Act.NONE, 6, false, 0));
        // Farol Submerso: o ponto onde o feixe acaba
        own(Arms.FAROL, a, 0, line(5, 0.5, 2.5, 5, Act.NONE, 4), pillar(1.3, 3, 3, 8, Act.NONE, 8));
        own(Arms.FAROL, a, 1, pillar(1.1, 4, 6, 15, Act.BREAK, 2));
        own(Arms.FAROL, a, 2, line(9, 0.45, 6, 11, Act.NONE, 3));
        own(Arms.FAROL, o, 0, pillar(1.6, 3, 5, 9, Act.NONE, 4));
        own(Arms.FAROL, o, 1, new Beat(Shape.RING, 2.2, 0, 4f, 13f, Act.PIN, 5, true, 5));
        own(Arms.FAROL, o, 2, line(7, 0.4, 5, 10, Act.BREAK, 1));
        own(Arms.FAROL, n, 0, line(8, 0.5, 5, 9, Act.NONE, 5));
        own(Arms.FAROL, n, 1, line(4.5, 0.8, 4, 14, Act.PUSH, 2));
        own(Arms.FAROL, n, 2, pillar(1.1, 2, 2.5, 6, Act.NONE, 3));
        // Foco da Lanterna: protege o lado de trás
        own(Arms.SINO, a, 0, ring(1.8, 2.5, 6, Act.PUSH, 2, false, 0));
        own(Arms.SINO, a, 1, ring(2.4, 3, 12, Act.PIN, 1, false, 0));
        own(Arms.SINO, a, 2, ring(2.8, 3, 10, Act.PUSH, 2, true, 0));
        own(Arms.SINO, o, 0, new Beat(Shape.ZONE, 1.8, 40, 1.2f, 2f, Act.NONE, 1, false, 0));
        own(Arms.SINO, o, 1, ring(3, 2, 10, Act.PIN, 4, true, 0));
        own(Arms.SINO, o, 2, arc(4, 1.2, 3, 10, Act.PUSH, 1));
        own(Arms.SINO, n, 0, arc(5, 0.6, 3, 9, Act.PUSH, 2));
        own(Arms.SINO, n, 1, ring(2.6, 2, 14, Act.PUSH, 1, true, 0));
        own(Arms.SINO, n, 2, arc(3, 1.2, 2, 7, Act.PUSH, 2));

        fixed(a, 4, line(5, 0.55, 6, 12, Act.BREAK, 3));                 // Linha Rasante: o mesmo risco com qualquer arma
        fixed(a, 6, ring(2.8, 2, 14, Act.PUSH, 2, true, 0));             // Prumo, quando segura um golpe
        fixed(a, 11, pillar(1.1, 2, 5, 22, Act.PIN, 1));                 // Linha de Corte, onde o fio foi cruzado
        fixed(o, 3, ring(1.4, 3, 4, Act.NONE, 8, false, 0));             // Fagulha Errante, ao pousar
        fixed(o, 9, line(6, 0.8, 4, 8, Act.NONE, 2));                    // Rastro de Forja, ao ser riscado
        fixed(o, 11, arc(5.5, 0.55, 7, 20, Act.BREAK, 1));               // Válvula com os três anéis
        tech(a, 5, 1, 5, 12, Act.NONE, 1, true);        // Passo de Pluma, no pouso
        tech(a, 7, 0.9, 4, 8, Act.NONE, 1, false);      // Passo de Volta
        tech(a, 9, 0.9, 5, 9, Act.NONE, 2, false);      // Ângulo Cego, na segunda mira
        tech(a, 10, 1.1, 6, 28, Act.BREAK, 1, false);   // Contrapeso
        tech(o, 4, 1, 3, 14, Act.PUSH, 1, false);       // Têmpera, contra quem bateu
        tech(o, 5, 0.8, 3, 10, Act.PIN, 4, false);      // Enxerto
        tech(n, 4, 1.05, 5, 22, Act.BREAK, 1, false);   // Fibra Tensa solta no pulso
        tech(n, 7, 0.9, 4, 7, Act.NONE, 1, false);      // Passo Feral
        tech(n, 9, 1.1, 6, 12, Act.NONE, 3, false);     // Segundo Pulso
        tech(n, 10, 1, 4, 24, Act.BREAK, 1, false);     // Pele de Retorno
        tech(n, 11, 1, 4, 14, Act.NONE, 1, false);      // Troca de Pele

        fixed(a, 12, pillar(1.6, 3, 5, 9, Act.NONE, 3));                                                    // por ataque desviado
        fixed(a, 13, ring(4, 10, 36, Act.PIN, 40, false, 0));
        fixed(a, 14, cross(3.6, 7, 14, Act.NONE, 2, false, 0));                                            // corte que cada volta deixa
        fixed(o, 12, ring(2.6, 7, 14, Act.NONE, 2, false, 0));                                              // por impacto
        fixed(o, 13, ring(2.6, 5, 26, Act.PUSH, 12, true, 3), ring(2.6, 5, 26, Act.PUSH, 58, true, 6), ring(2.6, 5, 26, Act.PUSH, 104, true, 9));
        fixed(o, 14, new Beat(Shape.LINE, 10, 2.6, 9f, 10f, Act.PUSH, 14, true, 0), new Beat(Shape.LINE, 10, 2.6, 3f, 32f, Act.PULL, 58, true, 0));
        fixed(n, 12, cross(2.8, 6, 10, Act.NONE, 2, false, 0));                                            // por acerto na presa
        fixed(n, 13, arc(3.2, 1.0, 3, 16, Act.PUSH, 2));                                                   // por contato absorvido
        fixed(n, 14, cross(3.2, 5, 10, Act.NONE, 2, false, 0));
    }

    // 0.10.7 (orientação 029)
    static {
        Power a = Power.AETHR, o = Power.ORUN, n = Power.NHAR, v = Power.AVESSO;
        tech(a, 15, 1, 5, 14, Act.NONE, 1, false);      // Segundo Guardado, ao soltar
        tech(a, 16, 1, 5, 12, Act.NONE, 1, false);      // Dobra de Margem, na outra face
        fixed(a, 17, ring(3, 6, 22, Act.BREAK, 3, false, 0));                                               // Centro de Queda, para baixo
        tech(a, 18, 1.2, 6, 16, Act.BREAK, 1, false);   // Horizonte Suspenso, cada ação solta

        tech(o, 16, 1.1, 6, 10, Act.NONE, 3, true);     // fogo
        tech(o, 17, 1.2, 3, 12, Act.PUSH, 3, true);     // água
        tech(o, 18, 0.9, 5, 20, Act.BREAK, 4, true);    // terra
        tech(o, 19, 1.1, 2.5, 8, Act.PUSH, 2, true);    // ar
        tech(o, 20, 1.2, 6, 20, Act.BREAK, 6, true);    // vapor: um jato sob pressão
        fixed(o, 21, ring(2.4, 7, 18, Act.BREAK, 1, false, 0));                                             // gelo, quando estilhaça
        fixed(o, 22, new Beat(Shape.ZONE, 3, 60, 0.8f, 3f, Act.PIN, 3, false, 0));                          // barro
        fixed(o, 23, ring(1.6, 4, 10, Act.NONE, 4, true, 1.8));                                             // escória, ao cair quente
        fixed(o, 24, ring(2.8, 4, 12, Act.LIFT, 2, true, 0));                                               // térmica
        fixed(o, 25, arc(3.4, 1.3, 1.5, 5, Act.NONE, 3), arc(3.4, 1.3, 1.5, 5, Act.NONE, 8), arc(3.8, 1.5, 2, 12, Act.BREAK, 14));
        // Ciclo das Águas: um golpe por estado, na ordem em que a tecla os chama
        fixed(o, 26, new Beat(Shape.ZONE, 3.6, 30, 0.8f, 2f, Act.NONE, 2, false, 0), ring(3.8, 4, 12, Act.LIFT, 3, false, 0), ring(4.6, 3, 8, Act.PULL, 3, false, 0),
                ring(4.6, 2, 14, Act.PIN, 4, false, 0), ring(5, 10, 34, Act.BREAK, 4, false, 0));

        tech(n, 15, 0.85, 3, 7, Act.NONE, 3, false);    // Braços da Ossatura
        tech(n, 16, 1, 6, 24, Act.BREAK, 1, false);     // Costelas Alternadas, no aparo perfeito
        fixed(n, 17, cross(3.2, 6, 16, Act.BREAK, 6, true, 2));                                             // molde básico; os outros estão em NharNova
        tech(n, 18, 1.05, 4, 10, Act.NONE, 4, false);   // Cortejo sem Nome, cada casca

        tech(v, 15, 1.1, 6, 14, Act.PIN, 1, false);     // O Erro Assinado
        tech(v, 16, 1.2, 9, 34, Act.BREAK, 2, false);   // Terceiro Nome
        tech(v, 17, 1.15, 7, 18, Act.PUSH, 2, true);    // Página de Outro Fim
        tech(v, 18, 1, 6, 16, Act.NONE, 1, false);      // Inventário de Ausências
        fixed(v, 19, line(6, 0.7, 6, 14, Act.NONE, 3));                                                     // Segunda Testemunha
        fixed(v, 20, new Beat(Shape.PILLAR, 1.4, 3, 7f, 22f, Act.PIN, 4, false, 0));                        // Duelo Inconcluso, em quem foge
        tech(v, 23, 0.9, 4, 8, Act.NONE, 3, true);      // Empréstimo: brasa
    }

    /** Os mesmos golpes nascidos no lugar do contato, e não no corpo: o que se guarda, dobra ou repete sai de outro ponto. */
    static List<Beat> away(List<Beat> in) { return in.stream().map(b -> new Beat(b.shape, b.a, b.b, b.damage, b.posture, b.act, b.delay, false, 0)).toList(); }

    private Powers() {}
}
