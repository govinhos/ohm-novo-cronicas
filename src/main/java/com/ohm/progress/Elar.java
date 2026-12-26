package com.ohm.progress;

import com.ohm.combat.Powers;
import com.ohm.combat.Powers.Power;
import com.ohm.registry.OhmAttachments;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.Set;

/**
 * As trilhas de Elar (0.10.6, orientação 028): o que um personagem aprendeu da Manifestação dele e o que leva nas teclas 1 a 4. Tem
 * anexo e versão próprios e guarda nomes, não números; não toca os bits de {@link Mastery}.
 *
 * <p>Os pontos vêm só dos {@link Marco}s da campanha, uma vez por personagem. A Arena usa uma folha livre ({@link #free}), que abre
 * tudo, não vai para o save e nunca concede marco.</p>
 */
public final class Elar {
    public static final int VERSION = 1;
    /** Teclas (0.10.7): 0 a 2 na primeira página, 3 a suprema, 4 a 6 na segunda. A ordem está nos saves: as quatro primeiras são as de antes. */
    public static final int SLOTS = 7, CROWN_SLOT = 3;
    /** Configurações guardadas por Manifestação. */
    public static final int SETUPS = 3;

    /** Pedido "habilidade na tecla", versão 2: versão 28 · habilidade 8 · poder 4 · tecla 0. O formato antigo tinha dois bits de poder. */
    public static int pack(Power p, int slot, int k) { return 2 << 28 | k << 8 | p.ordinal() << 4 | slot; }
    public static boolean valid(int arg) { return arg >>> 28 == 2; }

    /** O que dá ponto. Q06 a Q10 e as quatro provas de domínio ainda não existem como missão: quem paga é {@link com.ohm.campaign.Chapter#complete}. */
    public enum Marco {
        Q06(2), Q07(1), Q08(1), Q09(1), Q10(1), PASSAGEM(1), FAMILIAS(1), RESPOSTA(1), REACAO(1);
        final int points;
        Marco(int points) { this.points = points; }
        String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    private final CompoundTag tag;
    private final boolean free;

    private Elar(CompoundTag tag, boolean free) {
        this.tag = tag;
        this.free = free;
        if (!tag.contains("versao")) tag.putInt("versao", VERSION);
    }

    /** Folha da campanha. */
    public static Elar saved(ServerPlayer sp) { return new Elar(sp.getData(OhmAttachments.ELAR), false); }
    /** Folha da Arena: tudo aberto, só em memória. */
    public static Elar free() { return free(new CompoundTag()); }
    public static Elar free(CompoundTag was) { return new Elar(was, true); }
    /** Cópia para devolver depois de uma demonstração. */
    public CompoundTag copy() { return tag.copy(); }

    private Set<String> names(String key) {
        Set<String> out = new HashSet<>();
        for (Tag t : tag.getList(key, Tag.TAG_STRING)) out.add(t.getAsString());
        return out;
    }

    private void put(String key, Set<String> names) {
        ListTag l = new ListTag();
        names.stream().sorted().forEach(n -> l.add(StringTag.valueOf(n)));
        tag.put(key, l);
    }

    // ------------------------------------------------------------------ campanha
    /** Marco cumprido na campanha. Falso se já contava. */
    public static boolean grant(ServerPlayer sp, Marco m) {
        Elar e = saved(sp);
        Set<String> got = e.names("marcos");
        if (!got.add(m.id())) return false;
        e.put("marcos", got);
        sp.setData(OhmAttachments.ELAR, e.tag);
        return true;
    }

    private boolean reached(Marco m) { return free || names("marcos").contains(m.id()); }
    public int points() { int n = 0; for (Marco m : Marco.values()) if (reached(m)) n += m.points; return n; }

    // ------------------------------------------------------------------ nós
    public boolean has(Power p, int k) { return p != Power.NENHUMA && (free || Powers.tier(k) == 0 && reached(Marco.Q06) || names("nos").contains(Powers.id(p, k))); }

    /** O que ainda falta para aprender {@code k}: 0 nada, 1 fundamento, 2 uma lateral do ramo, 3 o domínio, 4 a Q08. */
    public int lacks(Power p, int k) {
        int b = Powers.branch(k);
        return switch (Powers.tier(k)) {
            case 0 -> 0;
            case 1 -> has(p, b) ? 0 : 1;
            case 2 -> has(p, Powers.SIDE + 2 * b) || has(p, Powers.SIDE + 2 * b + 1) ? 0 : 2;
            case 3 -> !has(p, Powers.MASTER + b) ? 3 : reached(Marco.Q08) ? 0 : 4;
            default -> 5; // fora da árvore: o caminho até elas na campanha ainda não existe
        };
    }

    public int spent(Power p) { int n = 0; for (int k = Powers.SIDE; k < Powers.TREE; k++) if (!free && has(p, k)) n += Powers.price(k); return n; }

    /** Aprende um nó com os pontos do personagem. */
    public boolean learn(Power p, int k) {
        if (free || p == Power.NENHUMA || has(p, k) || lacks(p, k) != 0 || spent(p) + Powers.price(k) > points()) return false;
        Set<String> nodes = names("nos");
        nodes.add(Powers.id(p, k));
        put("nos", nodes);
        return true;
    }

    /** Redistribuição gratuita: devolve os pontos e tira das teclas o que não vale mais. */
    public void respec(Power p) {
        Set<String> nodes = names("nos");
        nodes.removeIf(n -> n.startsWith(p.id() + "."));
        put("nos", nodes);
        for (int i = 0; i < SETUPS; i++) tag.remove(keys(p, i));
    }

    // ------------------------------------------------------------------ teclas
    private static String keys(Power p, int setup) { return "teclas_" + p.id() + (setup == 0 ? "" : "_" + (setup + 1)); }
    /** Configuração em uso (0 a 2). */
    public int setup(Power p) { return Math.floorMod(tag.getInt("uso_" + p.id()), SETUPS); }
    public void setup(Power p, int i) { if (p != Power.NENHUMA && i >= 0 && i < SETUPS) tag.putInt("uso_" + p.id(), i); }

    /** O que cada tecla usa (−1 vazia): seis técnicas e uma suprema. Sem escolha, os três fundamentos e a primeira suprema. */
    public int[] slots(Power p) {
        int[] out = start(p);
        ListTag l = tag.getList(keys(p, setup(p)), Tag.TAG_STRING);
        for (int i = 0; i < SLOTS && i < l.size(); i++) {
            int k = Powers.byId(p, l.getString(i));
            out[i] = k >= 0 && has(p, k) && !Powers.fruit(p, k) && !Powers.fresh(p, k) && Powers.crown(p, k) == (i == CROWN_SLOT) ? k : -1;
        }
        return out;
    }

    private int[] start(Power p) {
        int[] out = {-1, -1, -1, -1, -1, -1, -1};
        int i = 0;
        for (int k : Powers.list(p)) {
            if (Powers.fruit(p, k) || Powers.fresh(p, k) || !has(p, k)) continue;
            if (Powers.crown(p, k)) { if (out[CROWN_SLOT] < 0) out[CROWN_SLOT] = k; }
            else if (i < SLOTS - 1 && (free || Powers.tier(k) == 0)) { out[i < CROWN_SLOT ? i : i + 1] = k; i++; }
        }
        return out;
    }

    /** Põe {@code k} na tecla (0 a 6). A técnica que já estava em outra tecla troca de lugar: não há repetição. */
    public boolean equip(Power p, int slot, int k) {
        if (p == Power.NENHUMA || slot < 0 || slot >= SLOTS || !Powers.exists(p, k) || Powers.fruit(p, k) || Powers.fresh(p, k) || !has(p, k) || Powers.crown(p, k) != (slot == CROWN_SLOT)) return false;
        int[] now = slots(p);
        for (int i = 0; i < SLOTS; i++) if (i != slot && now[i] == k) now[i] = now[slot];
        now[slot] = k;
        ListTag l = new ListTag();
        for (int v : now) l.add(StringTag.valueOf(v < 0 ? "" : Powers.id(p, v)));
        tag.put(keys(p, setup(p)), l);
        return true;
    }

    /** Pontos que uma escolha pediria na campanha, com os pré-requisitos mais baratos. */
    public static int price(int[] slots) {
        boolean[] need = new boolean[Powers.TREE];
        for (int k : slots) if (k >= 0 && k < Powers.TREE) need[k] = true;
        for (int k = Powers.TREE - 1; k >= Powers.MASTER; k--) if (need[k]) {
            int b = Powers.branch(k), side = Powers.SIDE + 2 * b;
            if (Powers.tier(k) == 3) need[Powers.MASTER + b] = true;
            else if (!need[side] && !need[side + 1]) need[side] = true;
        }
        int n = 0;
        for (int k = 0; k < Powers.TREE; k++) if (need[k]) n += Powers.price(k);
        return n;
    }
}
