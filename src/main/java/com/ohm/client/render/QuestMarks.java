package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.ohm.OhmMod;
import com.ohm.campaign.JourneyData;
import com.ohm.campaign.Place;
import com.ohm.campaign.Quest;
import com.ohm.client.ClientGuild;
import com.ohm.client.ClientState;
import com.ohm.client.InputGate;
import com.ohm.client.cinema.Cinema;
import com.ohm.client.hud.Subtitles;
import com.ohm.client.map.Tracker;
import com.ohm.client.ui.Ink;
import com.ohm.entity.Morador;
import com.ohm.entity.Survivor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * Sinal sobre a cabeça de quem importa agora (0.9.1). Flutua na altura real do modelo, respeita paredes (longe ou fora da
 * vista quem guia é o mapa) e ignora figurantes de cena. A missão vem de {@link Quest}; sem missão, mostra o ofício.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class QuestMarks {
    private static final double RANGE = 48;

    private QuestMarks() {}

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.options.hideGui || !ClientState.inCampaign() || ClientGuild.inYard()) return;
        JourneyData j = ClientState.journey();
        if (j.stage() < JourneyData.FREE || Cinema.active() || Subtitles.inConversation() || InputGate.locked()) return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false), time = mc.player.tickCount + pt;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof Survivor) && !(e instanceof Morador) || e.isInvisible()) continue;
            double d = e.distanceTo(mc.player);
            if (d > RANGE) continue;
            Quest.Mark m = markOf(e, j);
            if (m == null || !m.quest() && d > 20) continue;
            // De perto o convite de conversa usa esse espaço: o sinal sobe e fica menor.
            float near = (float) Mth.clamp((5.5 - d) / 1.5, 0, 1), size = (m.quest() ? 0.62f : 0.42f) * (float) Mth.clamp(d / 14, 1, 2.2) * (1 - 0.25f * near);
            float fade = (float) Mth.clamp((RANGE - d) / 6, 0, 1) * (m.quest() ? 1 : (float) Mth.clamp((20 - d) / 4, 0, 1) * 0.85f);
            Vec3 p = e.getPosition(pt).add(0, e.getBbHeight() + 0.42 + size / 2 + 0.38 * near + (m.quest() ? 0.05 * Mth.sin(time * 0.09f) : 0), 0);
            pose.pushPose();
            pose.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
            pose.mulPose(event.getCamera().rotation());
            quad(buf.getBuffer(RenderType.text(Ink.mark(m))), pose.last().pose(), size / 2, (int) (fade * 255) << 24 | 0xFFFFFF);
            pose.popPose();
        }
        buf.endBatch();
    }

    private static void quad(VertexConsumer v, Matrix4f m, float r, int color) {
        v.addVertex(m, -r, r, 0).setColor(color).setUv(0, 0).setLight(LightTexture.FULL_BRIGHT);
        v.addVertex(m, -r, -r, 0).setColor(color).setUv(0, 1).setLight(LightTexture.FULL_BRIGHT);
        v.addVertex(m, r, -r, 0).setColor(color).setUv(1, 1).setLight(LightTexture.FULL_BRIGHT);
        v.addVertex(m, r, r, 0).setColor(color).setUv(1, 0).setLight(LightTexture.FULL_BRIGHT);
    }

    private static Quest.Mark markOf(Entity e, JourneyData j) {
        if (e instanceof Survivor s) {
            if (s.brief()) return null;
            Quest.Mark q = Quest.over(Tracker.steps(), s.role());
            if (q != null) return q;
            return j.has(JourneyData.F_CITY_DONE) ? Quest.service(s.role(), ClientGuild.guild()) : null;
        }
        if (!j.has(JourneyData.F_CITY_DONE) || !(e instanceof Morador m)) return null;
        if (m.job() == Morador.Job.FERREIRO) return Quest.Mark.SMITH;
        Vec3 shop = m.job() == Morador.Job.MERCADOR ? Place.BOTICA.at() : null;
        return shop != null && m.distanceToSqr(shop) < 36 ? Quest.Mark.APOTHECARY : null;
    }
}
