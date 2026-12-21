package com.ohm.item;

import com.ohm.OhmMod;
import com.ohm.combat.Technique;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;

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

    /**
     * 0.6.6 (doc 013 §1): o Epic Fight usa a velocidade de ataque para tocar os cortes. −2,57 (1,43/s) deixava a
     * espada mais lenta que uma espada comum; −2,2 (1,8/s) acelera o golpe inteiro (pose, contato e recuperação
     * juntos) e o dano cai de 5 para 4,2 para o dano por segundo subir só ~9% (6×1,43 → 5,2×1,8).
     */
    public static ItemAttributeModifiers attributes() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 4.2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(OhmMod.id("espada_alcance"), -0.5, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();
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
