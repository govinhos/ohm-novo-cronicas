package com.ohm.equip;

import com.ohm.OhmMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Categoria de um item (0.9.2, doc 022 §3). Quem diz é a etiqueta {@code data/ohm/tags/item/tipo/<categoria>.json}: item novo,
 * nosso ou de outro mod, entra numa categoria sem tocar em Java. Ser protegido é outra etiqueta ({@code ohm:protegido}) e não
 * depende da categoria nem da raridade.
 */
public enum Kind {
    ARMA, ARMADURA, ACESSORIO, MATERIAL, CONSUMIVEL, RELIQUIA, MISSAO;

    public static final TagKey<Item> KEPT = TagKey.create(Registries.ITEM, OhmMod.id("protegido"));

    public final String id = name().toLowerCase(java.util.Locale.ROOT);
    public final TagKey<Item> tag = TagKey.create(Registries.ITEM, OhmMod.id("tipo/" + id));

    public String key() { return "ohm.tipo." + id; }

    /** Categoria do item, ou null para o que não é da campanha. */
    public static Kind of(ItemStack s) {
        if (s.isEmpty()) return null;
        for (Kind k : values()) if (s.is(k.tag)) return k;
        return null;
    }

    /** Peça presa à história de quem a carrega: não se consome, não se vende, não se descarta e não se perde. Vale também para a que leva um encaixe único. */
    public static boolean kept(ItemStack s) { return !s.isEmpty() && (s.is(KEPT) || Fittings.keeps(s)); }
}
