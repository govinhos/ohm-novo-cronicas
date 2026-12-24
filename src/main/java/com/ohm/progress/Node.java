package com.ohm.progress;

import java.util.List;

/**
 * Nós das árvores (0.9.0). Cada nó muda uma ação do combate, e o efeito mora em {@link Arts}, lido pelo mesmo combate
 * da campanha e do pátio. A posição na lista é gravada no save (bit): só acrescentar no fim, nunca reordenar.
 *
 * <p>{@code col}/{@code row} desenham o losango: fundamental no alto, duas bases, dois avanços, convergência embaixo.</p>
 */
public enum Node {
    ESPADA_BASE(Tree.ESPADA, "espada.base", 1, 0),
    ESPADA_FIO(Tree.ESPADA, "espada.fio", 0, 1, ESPADA_BASE),
    ESPADA_REPLICA(Tree.ESPADA, "espada.replica", 2, 1, ESPADA_BASE),
    ESPADA_TALHO(Tree.ESPADA, "espada.talho", 0, 2, ESPADA_FIO),
    ESPADA_VOLTA(Tree.ESPADA, "espada.volta", 2, 2, ESPADA_REPLICA),
    ESPADA_RETORNO(Tree.ESPADA, "espada.retorno", 1, 3, ESPADA_FIO, ESPADA_REPLICA),

    LANCA_BASE(Tree.LANCA, "lanca.base", 1, 0),
    LANCA_PONTA(Tree.LANCA, "lanca.ponta", 0, 1, LANCA_BASE),
    LANCA_CONTRA(Tree.LANCA, "lanca.contra", 2, 1, LANCA_BASE),
    LANCA_FUNDA(Tree.LANCA, "lanca.funda", 0, 2, LANCA_PONTA),
    LANCA_PASSO(Tree.LANCA, "lanca.passo", 2, 2, LANCA_CONTRA),
    LANCA_ROTA(Tree.LANCA, "lanca.rota", 1, 3, LANCA_PONTA, LANCA_CONTRA),

    // Três trilhas do viajante, pagas com pontos de nível (uma coluna por trilha).
    FOLEGO_1(Tree.VIAJANTE, "folego.1", 0, 0), FOLEGO_2(Tree.VIAJANTE, "folego.2", 0, 1, FOLEGO_1), FOLEGO_3(Tree.VIAJANTE, "folego.3", 0, 2, FOLEGO_2),
    LEITURA_1(Tree.VIAJANTE, "leitura.1", 1, 0), LEITURA_2(Tree.VIAJANTE, "leitura.2", 1, 1, LEITURA_1), LEITURA_3(Tree.VIAJANTE, "leitura.3", 1, 2, LEITURA_2),
    EXPEDICAO_1(Tree.VIAJANTE, "expedicao.1", 2, 0), EXPEDICAO_2(Tree.VIAJANTE, "expedicao.2", 2, 1, EXPEDICAO_1), EXPEDICAO_3(Tree.VIAJANTE, "expedicao.3", 2, 2, EXPEDICAO_2),

    // 0.10 (doc 024): uma bifurcação por família. Aprende-se um ramo (A ou B), que se troca na fogueira; o último nó serve aos dois.
    ADAGA_BASE(Tree.ADAGA, "adaga.base", 1, 0), ADAGA_A(Tree.ADAGA, "adaga.saida", 0, 1, ADAGA_BASE), ADAGA_B(Tree.ADAGA, "adaga.colado", 2, 1, ADAGA_BASE), ADAGA_FIM(Tree.ADAGA, "adaga.folego", 1, 2, ADAGA_A, ADAGA_B),
    MARTELO_BASE(Tree.MARTELO, "martelo.base", 1, 0), MARTELO_A(Tree.MARTELO, "martelo.largo", 0, 1, MARTELO_BASE), MARTELO_B(Tree.MARTELO, "martelo.cheio", 2, 1, MARTELO_BASE), MARTELO_FIM(Tree.MARTELO, "martelo.firme", 1, 2, MARTELO_A, MARTELO_B),
    MONTANTE_BASE(Tree.MONTANTE, "montante.base", 1, 0), MONTANTE_A(Tree.MONTANTE, "montante.larga", 0, 1, MONTANTE_BASE), MONTANTE_B(Tree.MONTANTE, "montante.funda", 2, 1, MONTANTE_BASE), MONTANTE_FIM(Tree.MONTANTE, "montante.represa", 1, 2, MONTANTE_A, MONTANTE_B),
    CURVA_BASE(Tree.CURVA, "curva.base", 1, 0), CURVA_A(Tree.CURVA, "curva.longe", 0, 1, CURVA_BASE), CURVA_B(Tree.CURVA, "curva.cedo", 2, 1, CURVA_BASE), CURVA_FIM(Tree.CURVA, "curva.dobra", 1, 2, CURVA_A, CURVA_B),
    FOICE_BASE(Tree.FOICE, "foice.base", 1, 0), FOICE_A(Tree.FOICE, "foice.aberta", 0, 1, FOICE_BASE), FOICE_B(Tree.FOICE, "foice.fechada", 2, 1, FOICE_BASE), FOICE_FIM(Tree.FOICE, "foice.colheita", 1, 2, FOICE_A, FOICE_B),
    MANOPLA_BASE(Tree.MANOPLA, "manopla.base", 1, 0), MANOPLA_A(Tree.MANOPLA, "manopla.passo", 0, 1, MANOPLA_BASE), MANOPLA_B(Tree.MANOPLA, "manopla.peso", 2, 1, MANOPLA_BASE), MANOPLA_FIM(Tree.MANOPLA, "manopla.folego", 1, 2, MANOPLA_A, MANOPLA_B),
    CAJADO_BASE(Tree.CAJADO, "cajado.base", 1, 0), CAJADO_A(Tree.CAJADO, "cajado.trecho", 0, 1, CAJADO_BASE), CAJADO_B(Tree.CAJADO, "cajado.fura", 2, 1, CAJADO_BASE), CAJADO_FIM(Tree.CAJADO, "cajado.passo", 1, 2, CAJADO_A, CAJADO_B),
    GRIMORIO_BASE(Tree.GRIMORIO, "grimorio.base", 1, 0), GRIMORIO_A(Tree.GRIMORIO, "grimorio.rapida", 0, 1, GRIMORIO_BASE), GRIMORIO_B(Tree.GRIMORIO, "grimorio.margem", 2, 1, GRIMORIO_BASE), GRIMORIO_FIM(Tree.GRIMORIO, "grimorio.rodape", 1, 2, GRIMORIO_A, GRIMORIO_B),
    FOCO_BASE(Tree.FOCO, "foco.base", 1, 0), FOCO_A(Tree.FOCO, "foco.amplo", 0, 1, FOCO_BASE), FOCO_B(Tree.FOCO, "foco.um", 2, 1, FOCO_BASE), FOCO_FIM(Tree.FOCO, "foco.longo", 1, 2, FOCO_A, FOCO_B),
    // 0.10.4: posições 57 a 60. Restam três no long; antes da próxima família, passe o save para nomes.
    ARCO_BASE(Tree.ARCO, "arco.base", 1, 0), ARCO_A(Tree.ARCO, "arco.passo", 0, 1, ARCO_BASE), ARCO_B(Tree.ARCO, "arco.prego", 2, 1, ARCO_BASE), ARCO_FIM(Tree.ARCO, "arco.pena", 1, 2, ARCO_A, ARCO_B),
    // 0.10.8: posição 61, a técnica da antiga espada de treino. Restam duas.
    ESPADA_CONTRA(Tree.ESPADA, "espada.contra", 1, 1, ESPADA_BASE);

    public enum Tree {
        ESPADA(Family.ESPADA), LANCA(Family.LANCA), VIAJANTE(null),
        ADAGA(Family.ADAGA, true), MARTELO(Family.MARTELO, true), MONTANTE(Family.MONTANTE, true), CURVA(Family.CURVA, true), FOICE(Family.FOICE, true), MANOPLA(Family.MANOPLA, true), CAJADO(Family.CAJADO, true), GRIMORIO(Family.GRIMORIO, true), FOCO(Family.FOCO, true), ARCO(Family.ARCO, true);
        public final Family family;
        /** Os dois nós da segunda linha se excluem, e o seguinte pede qualquer um deles. */
        public final boolean forks;
        Tree(Family f) { this(f, false); }
        Tree(Family f, boolean forks) { family = f; this.forks = forks; }
        /** Quanto custa a árvore inteira: além disso, ponto não serve para nada. */
        public int capacity() { return forks ? 2 : nodes().stream().mapToInt(Node::cost).sum(); }
        public List<Node> nodes() { return java.util.Arrays.stream(Node.values()).filter(n -> n.tree == this).toList(); }
        /** Árvore da família, ou null se ela ainda não tem nós. */
        public static Tree of(Family f) {
            for (Tree t : values()) if (t.family == f && f != null) return t;
            return null;
        }
    }

    public final Tree tree;
    public final String key;
    public final int col, row;
    public final List<Node> requires;

    Node(Tree tree, String key, int col, int row, Node... requires) {
        this.tree = tree;
        this.key = key;
        this.col = col;
        this.row = row;
        this.requires = List.of(requires);
    }

    /** O outro ramo da bifurcação, ou null. */
    public Node rival() {
        if (tree.forks && row == 1) for (Node n : values()) if (n.tree == tree && n.row == 1 && n != this) return n;
        return null;
    }

    /** Basta um dos requisitos (o aperfeiçoamento, depois da bifurcação). */
    public boolean any() { return tree.forks && requires.size() > 1; }

    public long bit() { return 1L << ordinal(); }

    /** O fundamental de cada família é de todos: não custa ponto nem se desaprende. */
    public boolean free() { return tree != Tree.VIAJANTE && row == 0; }

    public int cost() { return free() ? 0 : 1; }

    public static Node byId(int i) { return i >= 0 && i < values().length ? values()[i] : null; }
}
