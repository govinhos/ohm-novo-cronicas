package com.ohm.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Espada de treino da Guilda (0.9.0): mesmo peso e alcance da espada de viagem, sem inscrição e sem fio. */
public class EspadaTreino extends Item {
    public EspadaTreino(Properties p) { super(p); }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) { return true; }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) { stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND); }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("ohm.item.espada_treino.desc").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("ohm.item.espada_treino.tecnica").withStyle(ChatFormatting.GRAY));
    }
}
