package com.ohm.client.render;

import com.ohm.OhmMod;
import com.ohm.client.render.bb.CouroMalha;
import com.ohm.registry.OhmArmor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * Corpo das armaduras (0.9.5). Cada peça tem malha própria com as partes comuns do corpo humano: o jogo copia a pose do
 * viajante para elas, e o Epic Fight encontra o formato que sabe converter.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ArmorModels {
    /** Na ordem de {@link OhmArmor#couro()}. */
    private static final String[] COURO = {"capuz", "gibao", "calca", "bota"};

    private ArmorModels() {}

    private static ModelLayerLocation layer(String piece) { return new ModelLayerLocation(OhmMod.id("couro_estrada"), piece); }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (String p : COURO) event.registerLayerDefinition(layer(p), () -> CouroMalha.create(p));
    }

    @SubscribeEvent
    public static void items(RegisterClientExtensionsEvent event) {
        for (int i = 0; i < COURO.length; i++) event.registerItem(new Worn(layer(COURO[i])), OhmArmor.couro().get(i).get());
    }

    private static final class Worn implements IClientItemExtensions {
        private final ModelLayerLocation layer;
        private HumanoidModel<LivingEntity> model;

        Worn(ModelLayerLocation layer) { this.layer = layer; }

        @Override
        public HumanoidModel<?> getHumanoidArmorModel(LivingEntity who, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
            if (model == null) model = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(layer));
            return model;
        }
    }
}
