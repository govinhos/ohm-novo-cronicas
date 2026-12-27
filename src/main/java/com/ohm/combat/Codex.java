package com.ohm.combat;

import com.ohm.combat.Powers.Power;
import com.ohm.progress.Family;
import com.ohm.progress.Node;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Codex de Habilidades (0.10.7, doc 029 §1): a lista única de tudo o que se pode fazer em luta. Nada é escrito aqui à mão: técnicas e
 * apoios saem de {@link Arms#PLAYABLE}, maestrias e passivas de {@link Node}, poderes de {@link Powers} e reações de {@link Pact}.
 * Habilidade nova em qualquer uma dessas tabelas aparece sozinha na tela, na busca e no "Experimentar".
 */
public final class Codex {
    public enum Kind { TECNICA, FORMA, APOIO, MAESTRIA, PASSIVA, PODER, FUSAO, SUPREMA, GRUPO; public String id() { return name().toLowerCase(java.util.Locale.ROOT); } }
    /** Para que serve, no filtro. */
    public enum Role { DANO, CONTROLE, DEFESA, MOVIMENTO, APOIO; public String id() { return name().toLowerCase(java.util.Locale.ROOT); } }

    /**
     * @param key  textos: {@code key} é o nome e {@code key + ".faz"} (ou o campo do guia da arma) o que faz
     * @param k    número da habilidade em {@link Powers}, ou da reação em {@link Pact}
     * @param arm  arma de quem é a técnica ou o apoio (null: qualquer uma)
     */
    public record Entry(String id, Kind kind, Role role, String key, Power power, int k, Arms.Profile arm, Node node) {
        public Family family() { return arm != null ? arm.family() : node != null ? node.tree.family : null; }
        public boolean skill() { return power != Power.NENHUMA && kind != Kind.GRUPO; }
        /** Fica em silhueta na campanha até ser descoberta. */
        public boolean secret() { return power.secret(); }
    }

    /** Quem age, com qual habilidade, e o parceiro de treino que completa cada reação (na ordem de {@link Pact}). */
    private static final Object[][] PAIRS = {{Power.AETHR, 0, 1}, {Power.ORUN, 2, 1}, {Power.NHAR, 2, 1}, {Power.ORUN, 0, 2}, {Power.NHAR, 1, 2}, {Power.NHAR, 0, 3}, {Power.ORUN, 2, 4}};
    private static final String[] PAIR_ROLES = {"D", "C", "M", "C", "G", "G", "D"};

    private static List<Entry> all;

    private Codex() {}

    /** A mesma ordem no cliente e no servidor: o pedido leva só o índice. */
    public static List<Entry> all() {
        if (all != null) return all;
        List<Entry> l = new ArrayList<>();
        for (Arms.Profile a : Arms.PLAYABLE) {
            if (a.training()) continue; // a de treino repete a técnica da original
            String k = "ohm.guia.armas." + a.guide();
            Role r = role(a.art());
            l.add(new Entry("tecnica." + a.id(), Kind.TECNICA, r, a.art().key(), Power.NENHUMA, 0, a, null));
            if (a.power() != null) l.add(new Entry("forma." + a.id(), Kind.FORMA, r, a.power(), Power.NENHUMA, 1, a, null));
            l.add(new Entry("apoio." + a.id(), Kind.APOIO, a.aid().trick() == Arms.Trick.DEFLECT ? Role.DEFESA : a.aid().trick() == Arms.Trick.NONE ? Role.DANO : Role.CONTROLE, k + ".apoio", Power.NENHUMA, 2, a, null));
        }
        for (Node n : Node.values()) l.add(new Entry("no." + n.key, n.tree.family == null ? Kind.PASSIVA : Kind.MAESTRIA, n.tree.family == null ? Role.APOIO : needsFoe(n) ? Role.DEFESA : Role.DANO, "ohm.no." + n.key, Power.NENHUMA, 0, null, n));
        for (Power p : Power.values()) for (int k : Powers.list(p)) if (p != Power.ORUN || com.ohm.combat.Four.slot(p, k) >= 0) // 0.10.30: de Orun, só o que tem tecla
            l.add(new Entry("poder." + Powers.id(p, k), Powers.crown(p, k) ? Kind.SUPREMA : p != Power.ORUN && Powers.fruit(p, k) ? Kind.FUSAO : Kind.PODER, letter(Powers.role(p, k)), "ohm.poder." + p.id() + "." + (k + 1), p, k, null, null));
        for (int i = 0; i < PAIRS.length; i++) l.add(new Entry("grupo." + i, Kind.GRUPO, letter(PAIR_ROLES[i].charAt(0)), "ohm.pacto." + i, (Power) PAIRS[i][0], i, null, null));
        return all = List.copyOf(l);
    }

    public static Entry at(int i) { return i >= 0 && i < all().size() ? all().get(i) : null; }
    public static int index(Power p, int k) { for (int i = 0; i < all().size(); i++) { Entry e = all().get(i); if (e.skill() && e.power == p && e.k == k) return i; } return 0; }

    /** Habilidade que abre a reação de grupo, e o parceiro de treino dela. */
    public static int opener(int pair) { return (int) PAIRS[pair][1]; }
    public static int partner(int pair) { return (int) PAIRS[pair][2]; }
    /** Reações de grupo em que esta habilidade entra. */
    public static List<Integer> pairs(Power p, int k) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < PAIRS.length; i++) if (PAIRS[i][0] == p && opener(i) == k) out.add(i);
        return out;
    }

    /** Depende de defender: experimenta-se contra quem ataca. */
    public static boolean needsFoe(Node n) { return n == Node.ESPADA_REPLICA || n == Node.ESPADA_CONTRA || n == Node.ESPADA_VOLTA || n == Node.ESPADA_RETORNO || n == Node.LANCA_CONTRA || n == Node.LANCA_ROTA || n == Node.LANCA_PASSO || n.tree == Node.Tree.FOCO; }
    public static boolean needsFoe(Entry e) {
        if (e.node != null) return needsFoe(e.node);
        if (e.kind == Kind.GRUPO) return e.power == Power.NHAR && opener(e.k) != 2;
        return e.role == Role.DEFESA;
    }

    private static Role role(Arms.Art a) {
        return switch (a) {
            case LUZ_DE_GUARDA, ABRIGO, CONTRAGOLPE -> Role.DEFESA;
            case MERGULHO, OUTRA_MARGEM -> Role.MOVIMENTO;
            case ANEL_MUDO, ENTRELINHAS, COMPORTA -> Role.CONTROLE;
            default -> Role.DANO;
        };
    }
    private static Role letter(char c) { return switch (c) { case 'C' -> Role.CONTROLE; case 'G' -> Role.DEFESA; case 'M' -> Role.MOVIMENTO; case 'A' -> Role.APOIO; default -> Role.DANO; }; }

    /** Arma que mostra bem esta habilidade, quando a pessoa não escolheu uma. */
    public static Arms.Profile show(Entry e) {
        if (e.arm != null) return e.arm;
        if (e.node != null) { for (Arms.Profile a : Arms.PLAYABLE) if (!a.training() && a.family() == e.node.tree.family) return a; return Arms.SWORD; }
        return e.power.show();
    }

    public static ItemStack stack(Arms.Profile a) { return new ItemStack(a.item().get()); }
}
