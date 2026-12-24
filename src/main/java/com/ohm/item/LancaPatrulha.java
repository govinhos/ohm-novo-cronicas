package com.ohm.item;

import com.ohm.combat.Arms;
import com.ohm.equip.Loadout;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Lança da Patrulha (0.8.0, doc 018 §5): alcança mais, empurra, e é mais lenta que a espada. Emprestada na fogueira
 * como lança de treino (ponta de madeira); a ponta achada no Mirante, encaixada na mesma fogueira, completa a arma.
 */
public class LancaPatrulha extends Item {
    public LancaPatrulha(Properties p) {
        super(p);
    }

    /** Dano com a ponta de ferro; o resto do perfil da lança não muda. */
    private static final double TIPPED = 4.6;

    public static boolean tipped(ItemStack s) {
        return s.getOrDefault(Loadout.TIP.get(), false);
    }

    /** Encaixa a ponta de ferro (a mesma lança: durabilidade e papel ficam). */
    public static void fitTip(ItemStack s) {
        s.set(Loadout.TIP.get(), true);
        s.set(DataComponents.ATTRIBUTE_MODIFIERS, Arms.LANCE.stats().damage(TIPPED).modifiers());
    }

    /** Arena (0.10.8): troca entre a ponta de ferro e a de treino na mesma lança. */
    public static void flipTip(ItemStack s) {
        if (!tipped(s)) { fitTip(s); return; }
        s.remove(Loadout.TIP.get());
        s.set(DataComponents.ATTRIBUTE_MODIFIERS, Arms.LANCE.stats().modifiers());
    }

    @Override
    public Component getName(ItemStack s) {
        return Component.translatable(tipped(s) ? "item.ohm.lanca_patrulha" : "item.ohm.lanca_patrulha.treino");
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.knockback(0.45, attacker.getX() - target.getX(), attacker.getZ() - target.getZ()); // mantém o inimigo na ponta
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(tipped(stack) ? "ohm.item.lanca_patrulha.desc" : "ohm.item.lanca_treino.desc").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("ohm.item.lanca_patrulha.tecnica").withColor(0xC8A766));
    }
}
