package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ohm.entity.Colosso;
import com.ohm.entity.Dorso;
import com.ohm.entity.Fera;
import com.ohm.entity.Iven;
import com.ohm.entity.QuebraRodas;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * 0.10.26: a parte do corpo que o chefe deixou no mundo, com a própria malha dele. A roda do Quebra-Rodas gira pelo que andou no sulco; as duas placas do
 * Dorso ficam de pé, viradas uma para a outra. O lugar é o que o servidor usa para ferir.
 */
final class PecasSoltas {
    /** Raio da roda no modelo, em pixels. */
    private static final float WHEEL = 21;

    private PecasSoltas() {}

    static <T extends Colosso> void draw(T e, ColossoModel<T> model, ResourceLocation skin, float pt, PoseStack pose, MultiBufferSource buf) {
        if (e.peril() == 0) return;
        Vec3 a = e.perilA(), b = e.perilB(), from = e.getPosition(pt), d = b.subtract(a);
        double len = d.horizontalDistance();
        if (len < 0.01) return;
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z)), s = e.size() / 16f;
        if (e instanceof QuebraRodas r) {
            Vec3 at = r.loose(pt);
            if (at == null) return;
            double gone = at.subtract(a).horizontalDistance();
            boolean wet = r.peril() == 2;
            ModelPart p = clean(model.part("roda_solta"));
            float roll = (float) (gone / (WHEEL * s));
            pose.pushPose();
            pose.translate(at.x - from.x, at.y - from.y + WHEEL * s, at.z - from.z);
            pose.mulPose(Axis.YP.rotationDegrees(90 - yaw)); // o plano da roda é o do sulco
            pose.scale(-e.size(), -e.size(), e.size());
            boolean still = gone > len - 0.05;
            pose.mulPose(Axis.ZP.rotation(roll + (still ? 0.03f * Mth.sin(e.perilAge(pt) * 1.9f) : 0)));
            pose.mulPose(Axis.XP.rotation(still ? 0.05f * Mth.sin(e.perilAge(pt) * 0.8f) : 0));
            p.render(pose, buf.getBuffer(RenderType.entityCutoutNoCull(skin)), light(e, at), OverlayTexture.NO_OVERLAY, wet ? 0xFF7E8C98 : 0xFFFFFFFF); // molhada, escurece
            pose.popPose();
        } else if (e instanceof Iven) { // o véu de pé, do tamanho dele, com as cinco marcas viradas para onde ele foi
            Vec3 to = from.subtract(a);
            float turn = to.horizontalDistanceSqr() < 0.3 ? yaw : (float) Math.toDegrees(Math.atan2(-to.x, to.z)), t = e.perilAge(pt), up = Math.min(1, t / 3);
            float lean = (float) Mth.clamp(to.y * 12, 0, 40); // ele está no alto: o pano olha para cima
            ModelPart p = clean(model.part("veu_raiz")), mid = model.part("veu_meio"), tip = model.part("veu_ponta");
            for (int i = -1; i <= 1; i += 2) {
                mid.setRotation(0, 0.10f * Mth.sin(t * 0.35f + i), -0.05f * i);
                tip.setRotation(0, 0.16f * Mth.sin(t * 0.35f - 1 + i), -0.10f * i);
                pose.pushPose();
                pose.translate(a.x - from.x, a.y - from.y, a.z - from.z);
                pose.mulPose(Axis.YP.rotationDegrees(180 - turn));
                pose.mulPose(Axis.XP.rotationDegrees(-lean * 0.5f));
                pose.translate(i * 0.2, 0, 0);
                pose.scale(-1.7f, -1.6f * up, 1.7f);
                pose.mulPose(Axis.ZP.rotationDegrees(90 + 5 * i));
                p.render(pose, buf.getBuffer(RenderType.entityCutoutNoCull(skin)), light(e, a), OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
                pose.popPose();
            }
            p.visible = false;
        } else if (e instanceof Dorso o) for (int i = 0; i < 2; i++) {
            if (!shed(o, pt)) return;
            Vec3 at = thrown(o, i, pt);
            boolean live = o.live(i);
            ModelPart p = clean(model.part(i == 0 ? "placa_2" : "placa_4"));
            float shiver = live ? 0.02f * Mth.sin((e.tickCount + pt) * 2.3f + i) : 0;
            pose.pushPose();
            pose.translate(at.x - from.x, at.y - from.y, at.z - from.z);
            pose.mulPose(Axis.YP.rotationDegrees((i == 0 ? 180 : 0) - yaw));
            pose.scale(-e.size() * 1.5f, -e.size() * 1.5f, e.size() * 1.5f);
            pose.mulPose(Axis.XP.rotation(live ? shiver : 0.42f)); // apagada, tomba para trás
            pose.translate(0, -5 / 16f, 3 / 16f);
            p.render(pose, buf.getBuffer(RenderType.entityCutoutNoCull(skin)), light(e, at), OverlayTexture.NO_OVERLAY, live ? 0xFFFFFFFF : 0xFF6F8A86);
            pose.popPose();
        }
    }

    /** Na muda as placas só deixam o corpo quando a couraça salta. */
    static boolean shed(Dorso d, float pt) { return d.peril() != 0 && (d.state() != Fera.TURNING || d.stateAge(pt) >= 8); }

    private static Vec3 thrown(Dorso d, int i, float pt) {
        double k = d.state() == Fera.TURNING ? Mth.clamp((d.stateAge(pt) - 8) / 4, 0, 1) : 1;
        return k >= 1 ? d.plate(i) : d.getPosition(pt).add(0, 1.2, 0).lerp(d.plate(i), k).add(0, 1.6 * Math.sin(k * Math.PI), 0);
    }

    /** A peça sem a pose do corpo: aqui só vale o lugar dela no mundo. */
    private static ModelPart clean(ModelPart p) {
        p.visible = true;
        p.setPos(0, 0, 0);
        p.setRotation(0, 0, 0);
        return p;
    }

    private static int light(Colosso e, Vec3 at) { return LevelRenderer.getLightColor(e.level(), BlockPos.containing(at.x, at.y + 1, at.z)); }
}
