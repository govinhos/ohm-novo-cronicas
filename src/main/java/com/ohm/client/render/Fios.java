package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.ohm.entity.Contratempo;
import com.ohm.entity.Iven;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * 0.10.32: o fio que ainda vai se fechar e a Quinta. À espera, o fio é um risco de prata; quando chega a vez dele, azula e duas pontas de luz correm até o meio: elas
 * se encontram no instante do aparo. A Quinta é o corpo do Iven em pano índigo, e clareia do mesmo jeito antes do corte.
 */
final class Fios {
    private static final int SILVER = 0xC9D3DC, BLUE = 0x5AA9FF;

    private Fios() {}

    static void draw(Iven e, ColossoModel<?> model, ResourceLocation skin, float pt, PoseStack pose, MultiBufferSource buf) {
        Contratempo c = e.later();
        Vec3 from = e.getPosition(pt);
        float tick = e.tickCount + pt;
        if (!c.fios().isEmpty()) {
            Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            VertexConsumer vc = buf.getBuffer(RenderType.lightning());
            Matrix4f m = pose.last().pose();
            for (Contratempo.Fio f : c.fios()) {
                float left = f.due() < 0 ? Contratempo.CLOSE : f.due() - c.now(tick), k = 1 - Mth.clamp(left / Contratempo.CLOSE, 0, 1);
                if (left < -1) continue;
                boolean live = f.due() >= 0;
                int rgb = live ? BLUE : SILVER;
                line(vc, m, f.a(), f.b(), from, cam, live ? 0.035 + 0.03 * k : 0.022, rgb, live ? 0.75f : 0.4f);
                Vec3 a0 = ground(f.a(), e), b0 = ground(f.b(), e);
                line(vc, m, a0, b0, from, cam, live ? 0.06 : 0.03, rgb, live ? 0.35f + 0.3f * k : 0.14f); // a sombra dele diz por onde passa no chão
                if (!live) continue;
                for (int s = 0; s < 2; s++) { // duas pontas que se encontram no meio quando fecha
                    Vec3 p = s == 0 ? f.a() : f.b(), q = f.a().lerp(f.b(), 0.5);
                    Vec3 head = p.lerp(q, k), tail = p.lerp(q, Math.max(0, k - 0.22));
                    line(vc, m, tail, head, from, cam, 0.09, 0xFFFFFF, 0.9f);
                }
            }
        }
        Contratempo.Quinta q = c.quinta();
        if (q == null) return;
        float[] b = c.beat(tick);
        float age = c.now(tick) - q.born(), up = Mth.clamp(age / 6, 0, 1), left = q.prep() - age, lit = left > 8 || left < -3 ? 0 : 1 - Math.max(0, left) / 8;
        model.ghost(q.attack(), (int) b[0], b[1]);
        pose.pushPose();
        pose.translate(q.at().x - from.x, q.at().y - from.y, q.at().z - from.z);
        pose.mulPose(Axis.YP.rotationDegrees(180 - q.yaw()));
        pose.scale(-1, -1, 1);
        pose.translate(0, -1.501, 0);
        int r = (int) Mth.lerp(lit, 70, 150), g = (int) Mth.lerp(lit, 78, 200), bl = (int) Mth.lerp(lit, 150, 255), a = (int) (200 * (0.35f + 0.65f * up));
        model.renderToBuffer(pose, buf.getBuffer(RenderType.entityTranslucent(skin)), LevelRenderer.getLightColor(e.level(), BlockPos.containing(q.at().add(0, 1, 0))), OverlayTexture.NO_OVERLAY, a << 24 | r << 16 | g << 8 | bl);
        pose.popPose();
    }

    private static Vec3 ground(Vec3 p, Iven e) { return new Vec3(p.x, Math.floor(p.y) + 0.03, p.z); }

    /** Faixa fina virada para a câmera. */
    private static void line(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, Vec3 from, Vec3 cam, double half, int rgb, float alpha) {
        Vec3 d = b.subtract(a);
        if (d.lengthSqr() < 1e-6) return;
        Vec3 s = d.cross(cam.subtract(a.lerp(b, 0.5)));
        if (s.lengthSqr() < 1e-8) return;
        s = s.normalize().scale(half);
        int c = Math.round(255 * alpha) << 24 | rgb;
        put(vc, m, a.subtract(from).add(s), c);
        put(vc, m, b.subtract(from).add(s), c);
        put(vc, m, b.subtract(from).subtract(s), c);
        put(vc, m, a.subtract(from).subtract(s), c);
        put(vc, m, a.subtract(from).subtract(s), c); // o avesso: a faixa aparece dos dois lados
        put(vc, m, b.subtract(from).subtract(s), c);
        put(vc, m, b.subtract(from).add(s), c);
        put(vc, m, a.subtract(from).add(s), c);
    }

    private static void put(VertexConsumer vc, Matrix4f m, Vec3 p, int argb) { vc.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setColor(argb); }
}
