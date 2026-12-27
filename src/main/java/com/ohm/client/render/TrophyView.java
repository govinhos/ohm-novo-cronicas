package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ohm.OhmMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** A peça do chefe subindo do corpo dele (equip/Trophies). Só desenho: a entrega é do servidor. */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class TrophyView {
    /** Segundos: sobe, fica girando devagar e se recolhe. */
    private static final float RISE = 1.4f, STAY = 4.2f, GONE = 4.8f;
    private static ItemStack item = ItemStack.EMPTY;
    private static Vec3 at = Vec3.ZERO;
    private static long since;

    private TrophyView() {}

    public static void receive(CompoundTag t) {
        ResourceLocation id = ResourceLocation.tryParse(t.getString("item"));
        if (id == null) return;
        item = new ItemStack(BuiltInRegistries.ITEM.get(id));
        at = new Vec3(t.getDouble("x"), t.getDouble("y"), t.getDouble("z"));
        since = System.currentTimeMillis();
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { item = ItemStack.EMPTY; }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || item.isEmpty()) return;
        float s = (System.currentTimeMillis() - since) / 1000f;
        Minecraft mc = Minecraft.getInstance();
        if (s > GONE || mc.level == null) { item = ItemStack.EMPTY; return; }
        float up = 1 - (float) Math.pow(1 - Mth.clamp(s / RISE, 0, 1), 3), size = Math.min(Mth.clamp(s / 0.35f, 0, 1), 1 - Mth.clamp((s - STAY) / (GONE - STAY), 0, 1));
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(at.x - cam.x, at.y + 0.6 + 1.9 * up + 0.05 * Math.sin(s * 2.2) - cam.y, at.z - cam.z);
        pose.mulPose(Axis.YP.rotationDegrees(40 + s * 55));
        pose.scale(1.6f * size, 1.6f * size, 1.6f * size);
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        mc.getItemRenderer().renderStatic(item, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buf, mc.level, 0);
        buf.endBatch();
        pose.popPose();
    }
}
