package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ohm.OhmMod;
import com.ohm.combat.Powers;
import com.ohm.combat.Sample;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 0.10.16: o corpo durante o Shunpo. Ele some entre a partida e a chegada, e o caminho fica marcado por três silhuetas nas poses que o próprio
 * clipe tinha ali ({@link Marionette}). As silhuetas são tinta: escuras, com a cor do poder, sem brilho e por meio segundo. Poeira, fenda, vento e
 * sombra são cenas ({@code client/vfx/ShunpoScene}).
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Shunpo {
    /** Ticks: o corpo some e volta; quanto dura cada silhueta. */
    private static final float GONE = 2, BACK = 5, LAST = 9;
    /** De cada silhueta: parte do caminho, segundo do clipe, tick em que aparece. */
    private static final float[][] GHOSTS = {{0, 0.05f, 1.6f}, {0.38f, 0.12f, 2.8f}, {0.74f, 0.22f, 4}};
    private static final int[] TINT = {0x3B352F, 0x5A49A0, 0x5C8F88, 0x1C0E24, 0x6A2436};

    private record Dash(int who, int way, String clip, Vec3 from, Vec3 to, float yaw, long at) {}
    private static final List<Dash> all = new ArrayList<>();

    private Shunpo() {}

    static void start(int who, int way, Vec3 from, Vec3 to, int target) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(who) instanceof Player p)) return;
        Sample.Style s = Sample.style(p);
        if (s == null) return;
        Entity e = mc.level.getEntity(target);
        Vec3 face = (e == null ? to : e.position()).subtract(from);
        float yaw = face.horizontalDistanceSqr() < 0.01 ? p.getYRot() : (float) Math.toDegrees(Math.atan2(-face.x, face.z));
        all.removeIf(d -> d.who == who);
        all.add(new Dash(who, Mth.clamp(way, 0, Powers.Power.values().length - 1), "skill/" + s.clip() + Sample.MARK + "shunpo", from, to, yaw, mc.level.getGameTime()));
    }

    private static float age(Dash d, float pt) { return Minecraft.getInstance().level.getGameTime() - d.at + pt; }

    /** Antes do Epic Fight, que desenha o corpo neste mesmo evento. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hide(RenderLivingEvent.Pre<?, ?> event) {
        if (all.isEmpty() || !(event.getEntity() instanceof Player p)) return;
        for (Dash d : all) if (d.who == p.getId()) { float t = age(d, event.getPartialTick()); if (t >= GONE && t < BACK) event.setCanceled(true); return; }
    }

    @SubscribeEvent
    public static void draw(RenderLevelStageEvent event) {
        if (all.isEmpty() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) { all.clear(); return; }
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        all.removeIf(d -> age(d, pt) > GHOSTS[2][2] + LAST || age(d, pt) < -2);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        for (Dash d : all) {
            Marionette.Clip clip = Marionette.clip(d.clip);
            if (clip == null) continue;
            float t = age(d, pt);
            for (float[] g : GHOSTS) {
                float k = (t - g[2]) / LAST;
                if (k < 0 || k >= 1) continue;
                Vec3 at = d.from.lerp(d.to, g[0]);
                if (at.distanceToSqr(cam) < 1.2) continue; // nunca dentro da lente
                pose.pushPose();
                pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
                pose.mulPose(Axis.YP.rotationDegrees(180 - d.yaw));
                int alpha = (int) (150 * (1 - k) * (1 - k));
                Marionette.shade(pose, buf, Marionette.stand(clip.at(g[1])), alpha << 24 | TINT[d.way]);
                pose.popPose();
            }
        }
        buf.endBatch();
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { all.clear(); }
}
