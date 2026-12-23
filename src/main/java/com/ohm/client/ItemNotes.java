package com.ohm.client;

import com.ohm.OhmMod;
import com.ohm.equip.Fittings;
import com.ohm.equip.Kind;
import com.ohm.equip.Suits;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Categoria do item logo abaixo do nome e, nas peças da história, o que as prende ao viajante (0.9.2). */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class ItemNotes {
    private ItemNotes() {}

    /** Carga e vantagem do traje, com a esquiva que resultaria de vestir esta peça agora (0.10.0). */
    private static void suit(ItemTooltipEvent event) {
        ItemStack s = event.getItemStack();
        var suit = Suits.of(s);
        if (suit == null) return;
        var tip = event.getToolTip();
        if (event.getEntity() != null) {
            var worn = new java.util.ArrayList<>(Suits.worn(event.getEntity()));
            float now = Suits.dodge(worn);
            int slot = 3 - ((net.minecraft.world.item.ArmorItem) s.getItem()).getEquipmentSlot().getIndex(); // da cabeça aos pés
            worn.set(slot, s);
            float then = Suits.dodge(worn);
            tip.add(Component.translatable("ohm.traje.carga", one(Suits.weight(s)), one(Suits.weight(worn)), Component.translatable(Suits.load(worn).key())).withColor(0xB4B8BE));
            tip.add(Component.translatable("ohm.traje.esquiva", one(then), one(now)).withColor(then > now ? 0xF08A78 : then < now ? 0x8FD6B4 : 0xB4B8BE));
        }
        tip.add(Component.translatable("ohm.traje.dupla", Component.translatable("ohm.traje." + suit.id())).withColor(0xD9B25F));
    }

    private static String one(float v) { return v == Math.round(v) ? String.valueOf(Math.round(v)) : String.format(java.util.Locale.ROOT, "%.1f", v).replace('.', ','); }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        Kind k = Kind.of(event.getItemStack());
        if (k == null || event.getToolTip().isEmpty()) return;
        event.getToolTip().add(1, Component.translatable(k.key()).withColor(0xC8A766));
        // 0.10.0: uma linha do que a peça é, para quem tem texto.
        String note = "ohm.item." + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem()).getPath();
        if (net.minecraft.client.resources.language.I18n.exists(note)) event.getToolTip().add(2, Component.translatable(note).withColor(0xB4B8BE));
        suit(event);
        Fittings.Fit fit = Fittings.of(event.getItemStack());
        if (fit != null) {
            event.getToolTip().add(Component.translatable("ohm.oficina.encaixe", Component.translatable(fit.key())).withColor(0xD9B25F));
            event.getToolTip().add(Component.translatable(fit.key() + ".efeito").withColor(0xB4B8BE));
        }
        if (Kind.kept(event.getItemStack())) event.getToolTip().add(Component.translatable("ohm.reliquia.protegida").withColor(0x9C93A8));
    }
}
