package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ohm.OhmMod;
import com.ohm.client.cinema.Cinema;
import com.ohm.client.hud.Subtitles;
import com.ohm.entity.Morador;
import com.ohm.entity.Survivor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * Balão de interação sobre o NPC mais próximo à frente do viajante: "Pressione [botão direito] para falar".
 * Some durante conversas e cenas; aparece suavemente perto (até 5 blocos) e só para quem dá para conversar.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class TalkHints {
    private static final double RANGE = 5.0;
    private static int lastTarget = -1;
    private static float fade;

    private TalkHints() {}

    private static boolean talkable(Entity e) {
        return e.isAlive() && (e instanceof Survivor || e instanceof Morador);
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.options.hideGui) return;
        var j = com.ohm.client.ClientState.journey();
        // Doc 008: o balão some no último clique de Tess (transição para o Devorador) e durante a chegada à cidade.
        boolean reserved = j.has(com.ohm.campaign.JourneyData.F_REUNION) && !j.has(com.ohm.campaign.JourneyData.F_BOSS_FIGHT)
                && !j.has(com.ohm.campaign.JourneyData.F_BOSS_DEFEATED)
                || j.has(com.ohm.campaign.JourneyData.F_HAVENFALL) && !j.has(com.ohm.campaign.JourneyData.F_CITY_DONE);
        boolean blocked = Cinema.active() || Subtitles.inConversation() || mc.screen != null || reserved || com.ohm.client.InputGate.locked();
        Vec3 eye = mc.player.getEyePosition();
        Vec3 look = mc.player.getLookAngle();
        Entity best = null;
        double bestScore = 0;
        Entity aimed = com.ohm.client.Aim.npcUnder();
        if (!blocked) {
            for (Entity e : mc.level.getEntities(mc.player, new AABB(eye, eye).inflate(RANGE), TalkHints::talkable)) {
                Vec3 to = e.getEyePosition().subtract(eye);
                double d = to.length();
                if (d > RANGE) continue;
                double facing = to.normalize().dot(look);
                if (facing < 0.55) continue;
                double score = facing * 2 - d / RANGE + (e == aimed ? 10 : 0);
                if (best == null || score > bestScore) {
                    best = e;
                    bestScore = score;
                }
            }
        }
        float dt = mc.getTimer().getRealtimeDeltaTicks();
        if (best != null && best.getId() == lastTarget) fade = Math.min(1, fade + 0.12f * dt);
        else if (best != null) { lastTarget = best.getId(); fade = 0; }
        else { fade = Math.max(0, fade - 0.2f * dt); }
        Entity target = best != null ? best : mc.level.getEntity(lastTarget);
        if (target == null || fade <= 0.02f) return;

        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        Vec3 p = target.getPosition(pt).add(0, target.getBbHeight() + 0.55 + 0.04 * Mth.sin((mc.player.tickCount + pt) * 0.12f), 0);
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
        pose.mulPose(event.getCamera().rotation());
        pose.scale(0.024f, -0.024f, 0.024f);
        Font font = mc.font;
        Component text = Component.translatable("ohm.dica.falar", mc.options.keyUse.getTranslatedKeyMessage());
        // 0.8.0: o convite só aparece quando o clique realmente abre a conversa; antes disso fica só a ponta do balão.
        boolean open = target == aimed;
        float x = -font.width(text) / 2f;
        int a = (int) (fade * 255);
        int bg = ((int) (fade * 0.62f * 255) << 24) | 0x0B0E14;
        Matrix4f m = pose.last().pose();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        if (open) font.drawInBatch(text, x, 0, (a << 24) | 0xF5E6C3, false, m, buf, Font.DisplayMode.SEE_THROUGH, bg, LightTexture.FULL_BRIGHT);
        // Ponta do balão: um pequeno triângulo abaixo do texto.
        font.drawInBatch(Component.literal("▾"), -font.width("▾") / 2f, 9, (a << 24) | 0xC5904B, false, m, buf, Font.DisplayMode.SEE_THROUGH, 0, LightTexture.FULL_BRIGHT);
        buf.endBatch();
        pose.popPose();
    }
}
