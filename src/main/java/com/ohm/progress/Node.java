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
    EXPEDICAO_1(Tree.VIAJANTE, "expedicao.1", 2, 0), EXPEDICAO_2(Tree.VIAJANTE, "expedicao.2", 2, 1, EXPEDICAO_1), EXPEDICAO_3(Tree.VIAJANTE, "expedicao.3", 2, 2, EXPEDICAO_2);

    public enum Tree {
        ESPADA(Family.ESPADA), LANCA(Family.LANCA), VIAJANTE(null);
        public final Family family;
        Tree(Family f) { family = f; }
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

    public long bit() { return 1L << ordinal(); }

    /** O fundamental de cada família é de todos: não custa ponto nem se desaprende. */
    public boolean free() { return tree != Tree.VIAJANTE && row == 0; }

    public int cost() { return free() ? 0 : 1; }

    public static Node byId(int i) { return i >= 0 && i < values().length ? values()[i] : null; }
}
