package com.ohm.progress;

import net.minecraft.nbt.CompoundTag;

/**
 * Leitura e escrita da maestria de um personagem (0.9.0) sobre o anexo {@code ohm:maestria}. O mesmo código serve ao
 * servidor (que grava) e à ficha (que só lê a cópia recebida), então custo e requisito nunca divergem entre os dois.
 *
 * <pre>jornada int · familias int[] · nos long (bits de Node) · chaves {id:1b} · conjuntos {0:{nos,p,s},1:{...}}</pre>
 */
public final class Mastery {
    /** Marca da cópia de treino da Arena: pontos à vontade. Nunca aparece no progresso salvo. */
    public static final String FREE = "livre";
    public static final int MAX_LEVEL = 10, PER_LEVEL = 100, SETS = 2;
    private final CompoundTag t;

    public Mastery(CompoundTag tag) { t = tag; }

    public CompoundTag tag() { return t; }

    // ------------------------------------------------------------------ jornada
    public int journeyXp() { return t.getInt("jornada"); }
    public int level() { return Math.min(MAX_LEVEL, 1 + journeyXp() / PER_LEVEL); }

    // ------------------------------------------------------------------ família
    public int xp(Family f) {
        int[] a = t.getIntArray("familias");
        return f.ordinal() < a.length ? a[f.ordinal()] : 0;
    }
    public int grade(Family f) { return Family.grade(xp(f)); }

    // ------------------------------------------------------------------ nós
    public long nodes() { return t.getLong("nos"); }
    public boolean has(Node n) { return n.free() || (nodes() & n.bit()) != 0; }

    /** Cópia de treino, com pontos ilimitados? */
    public boolean unlimited() { return t.getBoolean(FREE); }

    public int total(Node.Tree tree) { return unlimited() ? 999 : Math.min(tree.capacity(), tree.family == null ? level() - 1 : grade(tree.family) - 1); }

    public int spent(Node.Tree tree) {
        int s = 0;
        for (Node n : Node.values()) if (n.tree == tree && !n.free() && (nodes() & n.bit()) != 0) s += n.cost();
        return s;
    }

    public int points(Node.Tree tree) { return total(tree) - spent(tree); }

    public boolean ready(Node n) {
        if (n.any()) return n.requires.stream().anyMatch(this::has);
        for (Node r : n.requires) if (!has(r)) return false;
        return true;
    }

    /** O outro ramo já foi aprendido: este entra no lugar dele, sem custar ponto. */
    public boolean swaps(Node n) { return !has(n) && n.rival() != null && has(n.rival()); }

    public boolean canLearn(Node n) { return swaps(n) || !has(n) && ready(n) && points(n.tree) >= n.cost(); }

    // ------------------------------------------------------------------ marcos (cada um vale uma vez)
    public boolean did(String key) { return t.getCompound("chaves").getBoolean(key); }

    // ------------------------------------------------------------------ escrita (servidor)
    boolean mark(String key) {
        if (did(key)) return false;
        CompoundTag c = t.getCompound("chaves");
        c.putBoolean(key, true);
        t.put("chaves", c);
        return true;
    }

    void addJourney(int xp) { t.putInt("jornada", journeyXp() + xp); }

    void addXp(Family f, int xp) {
        int[] a = java.util.Arrays.copyOf(t.getIntArray("familias"), Math.max(Family.values().length, t.getIntArray("familias").length));
        a[f.ordinal()] += xp;
        t.putIntArray("familias", a);
    }

    void nodes(long bits) { t.putLong("nos", bits); }

    /** Grava os nós da cópia de treino ({@link com.ohm.yard.Lab}); a árvore salva só muda por {@link Progress}. */
    public void put(long bits) { if (unlimited()) nodes(bits); }

    /** Os nós com este, com tudo o que ele pede e sem o que não convive com ele. */
    public long with(Node n) { return prune(grow(nodes(), n)); }

    private static long grow(long b, Node n) {
        if (n.rival() != null) b &= ~n.rival().bit();
        b |= n.free() ? 0 : n.bit();
        if (n.any()) {
            final long now = b;
            if (n.requires.stream().noneMatch(r -> r.free() || (now & r.bit()) != 0)) b = grow(b, n.requires.get(0));
        } else for (Node r : n.requires) if (!r.free() && (b & r.bit()) == 0) b = grow(b, r);
        return b;
    }

    /** Os nós sem este e sem os que ficaram sem requisito. */
    public long without(Node n) { return prune(nodes() & ~n.bit()); }

    /** Tira o que ficou sem requisito, até sobrar uma árvore coerente. */
    private static long prune(long bits) {
        Mastery m = new Mastery(copy(bits));
        for (boolean again = true; again; ) {
            again = false;
            for (Node o : Node.values()) if ((m.nodes() & o.bit()) != 0 && !m.ready(o)) { m.nodes(m.nodes() & ~o.bit()); again = true; }
        }
        return m.nodes();
    }

    private static CompoundTag copy(long bits) { CompoundTag c = new CompoundTag(); c.putLong("nos", bits); return c; }

    public CompoundTag set(int i) { return t.getCompound("conjuntos").getCompound(String.valueOf(i)); }

    void set(int i, CompoundTag s) {
        CompoundTag c = t.getCompound("conjuntos");
        c.put(String.valueOf(i), s);
        t.put("conjuntos", c);
    }

    /** Um conjunto de nós cabe nos pontos de agora e respeita os requisitos? (saves antigos, conjuntos guardados) */
    public boolean valid(long bits) {
        for (Node.Tree tree : Node.Tree.values()) {
            int s = 0;
            for (Node n : tree.nodes()) {
                if (n.free() || (bits & n.bit()) == 0) continue;
                s += n.cost();
                if (n.rival() != null && (bits & n.rival().bit()) != 0) return false;
                if (n.any()) { if (n.requires.stream().noneMatch(r -> (bits & r.bit()) != 0)) return false; continue; }
                for (Node r : n.requires) if (!r.free() && (bits & r.bit()) == 0) return false;
            }
            if (s > total(tree)) return false;
        }
        return true;
    }
}
