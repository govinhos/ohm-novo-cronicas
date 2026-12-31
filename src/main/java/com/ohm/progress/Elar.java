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
 * As trilhas de Elar (0.10.6, orientação 028): o que um personagem aprendeu da Manifestação dele e o que leva nas teclas 1 a 5. Desde a
 * 0.10.43 quem abre habilidade são os três {@link Caminho}s de cada poder. Tem
 * anexo e versão próprios e guarda nomes, não números; não toca os bits de {@link Mastery}.
 *
 * <p>Os pontos vêm só dos {@link Marco}s da campanha, uma vez por personagem. A Arena usa uma folha à parte ({@link #free}), com todos os
 * marcos e as habilidades de início já abertas; as escolhas dela ficam no save separadas das da campanha e nunca concedem marco.</p>
 */
public final class Elar {
    public static final int VERSION = 1;
    /** Teclas 1 a 5 (0.10.43): quatro técnicas e, na última, a suprema. Os saves de sete posições (0.10.7) são lidos por {@link #OLD}. */
    public static final int SLOTS = 5, CROWN_SLOT = 4;
    private static final int[] OLD = {0, 1, 2, 4, 3};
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
    /** Tudo livre da Arena: nada pede ponto enquanto durar. */
    private boolean open;

    private Elar(CompoundTag tag, boolean free) {
        this.tag = tag;
        this.free = free;
        if (!tag.contains("versao")) tag.putInt("versao", VERSION);
    }

    /** Folha da campanha. */
    public static Elar saved(ServerPlayer sp) { return new Elar(sp.getData(OhmAttachments.ELAR), false); }
    /** Folha da Arena: pontos de todos os marcos e as teclas de início já abertas. */
    public static Elar free(ServerPlayer sp) { return free(sp.getData(OhmAttachments.ELAR).getCompound("arena").copy()); }
    public static Elar free(CompoundTag was) {
        Elar e = new Elar(was, true);
        if (!was.contains("nos")) {
            Set<String> nodes = new HashSet<>();
            for (Power p : Power.values()) for (int n : Caminho.given(p)) nodes.add(Powers.id(p, Caminho.skill(p, n)));
            e.put("nos", nodes);
        }
        return e;
    }
    /** Guarda a folha da Arena no personagem, longe da folha da campanha. */
    public void keep(ServerPlayer sp) {
        if (!free) return;
        CompoundTag all = sp.getData(OhmAttachments.ELAR), mine = copy();
        mine.remove("emprestado");
        all.put("arena", mine);
        sp.setData(OhmAttachments.ELAR, all);
    }
    public Elar open(boolean yes) { open = free && yes; return this; }
    /** Demonstração do Atlas: vale até a folha de antes voltar. */
    public void lend(Power p, int k) { Set<String> l = names("emprestado"); l.add(Powers.id(p, k)); put("emprestado", l); }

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
    /** Vai para tecla? Resultado de outra habilidade, não; de Orun, só o combate de agora. */
    public static boolean usable(Power p, int k) { return Powers.exists(p, k) && !Powers.fruit(p, k) && (p != Power.ORUN || Powers.fresh(p, k)); }

    public boolean has(Power p, int k) {
        if (Caminho.passive(k)) return Caminho.has(p) && (open || names("nos").contains(Caminho.id(p, k)));
        if (!usable(p, k)) return false;
        if (open || free && !Caminho.has(p)) return true;
        String id = Powers.id(p, k);
        if (free && names("emprestado").contains(id)) return true;
        int n = Caminho.place(p, k);
        return n >= 0 && (Powers.tier(n) == 0 ? reached(Marco.Q06) : names("nos").contains(id));
    }

    /** O que ainda falta para abrir {@code k}: 0 nada, 1 o degrau de baixo, 2 pontos, 4 a Q08, 5 nenhum Caminho leva a ela. */
    public int lacks(Power p, int k) {
        int n = Caminho.place(p, k);
        if (n < 0) return 5;
        if (!Caminho.reached(p, n, x -> has(p, x))) return 1;
        if (Powers.tier(n) == 3 && !reached(Marco.Q08)) return 4;
        return spent(p) + Caminho.price(n) > points() ? 2 : 0;
    }

    /** Pontos postos nesta Manifestação. O Tudo livre não conta como gasto. */
    public int spent(Power p) { Set<String> own = names("nos"); int n = 0; for (int i = Powers.SIDE; i < Caminho.PLACES; i++) { int k = Caminho.skill(p, i); if (k >= 0 && own.contains(Caminho.id(p, k))) n += Caminho.price(i); } return n; }

    /** Abre uma habilidade com os pontos do personagem; se houver tecla vazia para ela, já a põe lá. */
    public boolean learn(Power p, int k) {
        if (open || p == Power.NENHUMA || has(p, k) && !names("emprestado").contains(Caminho.id(p, k)) || lacks(p, k) != 0) return false;
        Set<String> nodes = names("nos");
        nodes.add(Caminho.id(p, k));
        put("nos", nodes);
        if (Caminho.passive(k)) return true; // vale sozinha, sem tecla
        int[] now = slots(p);
        for (int i = 0; i < SLOTS; i++) if (now[i] == k) return true;
        for (int i = 0; i < SLOTS; i++) if (now[i] < 0 && equip(p, i, k)) break;
        return true;
    }

    /** Redistribuição gratuita: devolve os pontos e tira das teclas o que não vale mais. */
    public void respec(Power p) {
        Set<String> nodes = names("nos");
        nodes.removeIf(n -> n.startsWith(p.id() + "."));
        put("nos", nodes);
        for (int i = 0; i < SETUPS; i++) tag.remove(keys(p, i));
    }

    /** Habilidades e passivas abertas deste poder, para a tela. */
    public int[] learned(Power p) { return java.util.stream.Stream.concat(Powers.list(p).stream(), java.util.stream.IntStream.range(Caminho.PASSIVE, Caminho.PASSIVE + 6).boxed()).filter(k -> has(p, k)).mapToInt(Integer::intValue).toArray(); }

    // ------------------------------------------------------------------ teclas
    private static String keys(Power p, int setup) { return "teclas_" + p.id() + (setup == 0 ? "" : "_" + (setup + 1)); }
    /** Configuração em uso (0 a 2). */
    public int setup(Power p) { return Math.floorMod(tag.getInt("uso_" + p.id()), SETUPS); }
    public void setup(Power p, int i) { if (p != Power.NENHUMA && i >= 0 && i < SETUPS) tag.putInt("uso_" + p.id(), i); }

    /** O que cada tecla usa (−1 vazia): quatro técnicas e uma suprema. Sem escolha, as de início. */
    public int[] slots(Power p) {
        int[] out = Caminho.first(p);
        ListTag l = tag.getList(keys(p, setup(p)), Tag.TAG_STRING);
        boolean old = l.size() == 7;
        for (int i = 0; i < SLOTS; i++) {
            if (!l.isEmpty()) out[i] = Powers.byId(p, l.getString(old ? OLD[i] : i));
            int k = out[i];
            if (k >= 0 && !(has(p, k) && Powers.crown(p, k) == (i == CROWN_SLOT))) out[i] = -1;
        }
        return out;
    }

    /** Põe {@code k} na tecla (0 a 4). A técnica que já estava em outra tecla troca de lugar: não há repetição. */
    public boolean equip(Power p, int slot, int k) {
        if (p == Power.NENHUMA || slot < 0 || slot >= SLOTS || Caminho.passive(k) || !has(p, k) || Powers.crown(p, k) != (slot == CROWN_SLOT)) return false;
        int[] now = slots(p);
        for (int i = 0; i < SLOTS; i++) if (i != slot && now[i] == k) now[i] = now[slot];
        now[slot] = k;
        ListTag l = new ListTag();
        for (int v : now) l.add(StringTag.valueOf(v < 0 ? "" : Powers.id(p, v)));
        tag.put(keys(p, setup(p)), l);
        return true;
    }
}
