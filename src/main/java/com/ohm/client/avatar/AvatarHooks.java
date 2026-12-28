package com.ohm.client.avatar;

import com.ohm.OhmMod;
import com.ohm.client.ClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/** Liga o renderizador do viajante: troca o desenho do jogador quando há perfil OHM. */
public final class AvatarHooks {
    private static OhmPlayerRenderer renderer;
    private static boolean inside;

    private AvatarHooks() {}

    public static RaceFeatures features() {
        return new RaceFeatures(Minecraft.getInstance().getEntityModels().bakeLayer(RaceFeatures.LAYER));
    }

    @EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        private ModBus() {}

        @SubscribeEvent
        public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(RaceFeatures.LAYER, RaceFeatures::create);
        }

        @SubscribeEvent
        public static void addLayers(EntityRenderersEvent.AddLayers event) {
            var ctx = event.getContext();
            renderer = new OhmPlayerRenderer(ctx, new RaceFeatures(ctx.bakeLayer(RaceFeatures.LAYER)));
        }
    }

    @EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
    public static final class GameBus {
        private GameBus() {}

        @SubscribeEvent
        public static void player(RenderPlayerEvent.Pre event) {
            if (!com.ohm.client.hud.Portrait.drawing && com.ohm.client.cinema.Cinema.hideSelfInTalk()
                    && event.getEntity() == net.minecraft.client.Minecraft.getInstance().player) {
                event.setCanceled(true); // o corpo do viajante tapava o rosto de quem fala
                return;
            }
            if (inside || renderer == null || !(event.getEntity() instanceof AbstractClientPlayer pl)) return;
            var profile = ClientState.profileOf(pl.getUUID());
            if (profile == null) return;
            event.setCanceled(true);
            inside = true;
            // 0.9.1: povo e altura escalam a pilha a partir dos pés, por fora do modelo. Vale para o corpo do jogo e para o
            // do Epic Fight, que troca o modelo no meio do desenho. A caixa de colisão continua a mesma para todos.
            float w = com.ohm.profile.Catalog.widthScale(profile), h = com.ohm.profile.Catalog.heightScale(profile), grown = com.ohm.client.render.NharBody.grown(pl, event.getPartialTick()); // Forma Primordial
            w *= grown;
            h *= grown;
            event.getPoseStack().pushPose();
            event.getPoseStack().scale(w, h, w);
            // 0.10.46: o Epic Fight lê o item da mão dentro deste desenho. Mão vazia só aqui; o inventário volta antes de qualquer outra leitura.
            var bag = pl.getInventory();
            boolean bare = pl == Minecraft.getInstance().player && com.ohm.client.cinema.BossStage.disarmed();
            var held = bare ? bag.items.get(bag.selected) : null;
            var other = bare ? bag.offhand.get(0) : null;
            if (bare) { bag.items.set(bag.selected, net.minecraft.world.item.ItemStack.EMPTY); bag.offhand.set(0, net.minecraft.world.item.ItemStack.EMPTY); }
            try {
                float yaw = Mth.lerp(event.getPartialTick(), pl.yRotO, pl.getYRot());
                renderer.render(pl, yaw, event.getPartialTick(), event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight());
            } finally {
                if (bare) { bag.items.set(bag.selected, held); bag.offhand.set(0, other); }
                event.getPoseStack().popPose();
                inside = false;
            }
        }

        @SubscribeEvent
        public static void arm(RenderArmEvent event) {
            if (inside || renderer == null || ClientState.profileOf(event.getPlayer().getUUID()) == null) return;
            event.setCanceled(true);
            inside = true;
            try {
                if (event.getArm() == HumanoidArm.RIGHT) {
                    renderer.renderRightHand(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), event.getPlayer());
                } else {
                    renderer.renderLeftHand(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), event.getPlayer());
                }
            } finally {
                inside = false;
            }
        }
    }
}
