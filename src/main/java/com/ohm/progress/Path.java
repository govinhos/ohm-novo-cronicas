package com.ohm.progress;

import com.ohm.OhmMod;
import com.ohm.combat.Arms;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Caminho de combate (024, 02-Caminhos): um jeito de lutar que se escolhe no suporte da praça e se troca quando quiser. Não é
 * classe fixa; o nome descreve a arma principal. O que a arma faz continua em {@link Arms.Profile}.
 *
 * <p>Caminho novo: uma linha em {@link #ALL} e os textos {@code ohm.caminho.<id>} em tools/textos_caminhos.py. A arma é citada
 * pelo id do item, então um caminho cuja arma ainda não existe neste jogo simplesmente não aparece.</p>
 *
 * @param item  arma que ensina o caminho
 * @param loan  arma que a Guilda empresta a quem não tem uma desta família
 */
public record Path(String id, Group group, Family family, String item, String loan) {
    public enum Group { CORPO, DISTANCIA, MAGIA; public String key() { return "ohm.caminho.grupo." + name().toLowerCase(java.util.Locale.ROOT); } }

    private Path(String id, Group group, Family family, String item) { this(id, group, family, item, item); }

    /** Só acrescente no fim: a posição viaja no pedido do cliente. No save vai o id. */
    public static final List<Path> ALL = List.of(
            new Path("duelista", Group.CORPO, Family.ESPADA, "espada_viagem", "espada_treino"),
            new Path("quebra_guarda", Group.CORPO, Family.MARTELO, "martelo_pratica"),
            new Path("errante", Group.CORPO, Family.ADAGA, "adagas_treino"),
            new Path("manoplas", Group.CORPO, Family.MANOPLA, "manoplas_treino"),
            new Path("montante", Group.CORPO, Family.MONTANTE, "montante_treino"),
            new Path("lamina_curva", Group.CORPO, Family.CURVA, "lamina_treino"),
            new Path("foice", Group.CORPO, Family.FOICE, "foice_treino"),
            new Path("patrulheiro", Group.DISTANCIA, Family.LANCA, "lanca_patrulha"),
            new Path("arqueiro", Group.DISTANCIA, Family.ARCO, "arco_mata"),
            new Path("arcanista", Group.MAGIA, Family.CAJADO, "cajado_vidro"),
            new Path("escriba", Group.MAGIA, Family.GRIMORIO, "grimorio_margens"),
            new Path("sacerdote", Group.MAGIA, Family.FOCO, "foco_lanterna"));

    public static Path of(String id) {
        for (Path p : ALL) if (p.id.equals(id)) return p;
        return null;
    }

    public static Path at(int i) { return i < 0 || i >= ALL.size() || !ALL.get(i).available() ? null : ALL.get(i); }

    /** Caminho que esta arma representa, ou null. */
    public static Path of(ItemStack s) {
        Arms.Profile a = Arms.of(s);
        if (a != null) for (Path p : ALL) if (p.family == a.family()) return p;
        return null;
    }

    public String key() { return "ohm.caminho." + id; }
    public int index() { return ALL.indexOf(this); }
    public ItemStack sample() { return stack(item); }
    public ItemStack lend() { return stack(loan); }
    public boolean available() { return Arms.of(sample()) != null; }

    private static ItemStack stack(String id) { return new ItemStack(BuiltInRegistries.ITEM.get(OhmMod.id(id))); }

    /** Lugar na bolsa de uma arma desta família que seja do próprio jogador, ou −1. A do caminho vem antes das outras. */
    public int own(Inventory inv) {
        int any = -1;
        for (int i = 0; i < inv.items.size(); i++) {
            ItemStack s = inv.items.get(i);
            Arms.Profile a = Arms.of(s);
            if (a == null || a.family() != family || com.ohm.equip.Kit.lent(s)) continue;
            if (s.is(sample().getItem())) return i;
            if (any < 0) any = i;
        }
        return any;
    }
}
