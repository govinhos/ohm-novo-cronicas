package com.ohm.client.render;

import com.ohm.OhmMod;
import com.ohm.client.render.bb.ArquivoMalha;
import com.ohm.client.render.bb.CacadorMalha;
import com.ohm.client.render.bb.CaisMalha;
import com.ohm.client.render.bb.CascaMalha;
import com.ohm.client.render.bb.CouroMalha;
import com.ohm.client.render.bb.ErranteMalha;
import com.ohm.client.render.bb.GuardaMalha;
import com.ohm.client.render.bb.HaldrikMalha;
import com.ohm.client.render.bb.MergulhadorMalha;
import com.ohm.client.render.bb.SineiroMalha;
import com.ohm.client.render.bb.VigiliaMalha;
import com.ohm.registry.OhmArmor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import java.util.Map;
import java.util.function.Function;

/**
 * Corpo das armaduras (0.9.5). Cada peça tem malha própria com as partes comuns do corpo humano: o jogo copia a pose do
 * viajante para elas, e o Epic Fight encontra o formato que sabe converter. Conjunto novo: uma linha em {@link #MESH}.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ArmorModels {
    /** Na ordem das peças de {@link OhmArmor.Suit}: cabeça, peito, pernas, botas. */
    private static final String[] PIECES = {"capuz", "gibao", "calca", "bota"};
    private static final Map<String, Function<String, LayerDefinition>> MESH = Map.ofEntries(mesh("couro_estrada", CouroMalha::create), mesh("cais", CaisMalha::create),
            mesh("guarda", GuardaMalha::create), mesh("haldrik", HaldrikMalha::create), mesh("arquivo", ArquivoMalha::create), mesh("vigilia", VigiliaMalha::create),
            mesh("cacador_sulco", CacadorMalha::create), mesh("sineiro_bellmoor", SineiroMalha::create), mesh("mergulhador_farol", MergulhadorMalha::create),
            mesh("errante_constelacao", ErranteMalha::create), mesh("manto_ezran", com.ohm.client.render.bb.MantoMalha::create), mesh("casca_ecos", CascaMalha::create));

    private ArmorModels() {}

    private static Map.Entry<String, Function<String, LayerDefinition>> mesh(String suit, Function<String, LayerDefinition> create) { return Map.entry(suit, create); }

    private static ModelLayerLocation layer(String suit, String piece) { return new ModelLayerLocation(OhmMod.id(suit), piece); }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        MESH.forEach((suit, mesh) -> { for (String p : PIECES) event.registerLayerDefinition(layer(suit, p), () -> mesh.apply(p)); });
    }

    @SubscribeEvent
    public static void items(RegisterClientExtensionsEvent event) {
        for (OhmArmor.Suit s : OhmArmor.SUITS)
            for (int i = 0; i < PIECES.length; i++) event.registerItem(new Worn(layer(s.id(), PIECES[i])), s.pieces().get(i).get());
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
