package com.ohm.item;

import com.ohm.combat.Technique;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Espada leve de viagem (cânone 26/27): dano 6, alcance 2,5, ciclo ~0,7 s, postura 8.
 * PROPOSTA: a lâmina da caravana traz uma inscrição rúnica (D-071) que acumula ressonância
 * com golpes acertados e libera o Corte de Ressonância antes do despertar do protagonista.
 */
public class EspadaViagem extends Item {
    public EspadaViagem(Properties p) {
        super(p);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof ServerPlayer sp) {
            Technique.onHit(sp, target);
        }
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public int getEnchantmentValue() {
        return 12;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("ohm.item.espada_viagem.desc").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("ohm.item.espada_viagem.tecnica").withColor(0xA58AF0));
    }
}
