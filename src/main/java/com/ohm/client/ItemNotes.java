package com.ohm.client;

import com.ohm.OhmMod;
import com.ohm.equip.Kind;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Categoria do item logo abaixo do nome e, nas peças da história, o que as prende ao viajante (0.9.2). */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class ItemNotes {
    private ItemNotes() {}

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        Kind k = Kind.of(event.getItemStack());
        if (k == null || event.getToolTip().isEmpty()) return;
        event.getToolTip().add(1, Component.translatable(k.key()).withColor(0xC8A766));
        if (Kind.kept(event.getItemStack())) event.getToolTip().add(Component.translatable("ohm.reliquia.protegida").withColor(0x9C93A8));
    }
}
