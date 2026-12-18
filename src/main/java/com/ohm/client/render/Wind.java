package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.ohm.OhmMod;
import com.ohm.campaign.Layout;
import com.ohm.client.cinema.Cinema;
import com.ohm.compat.Compat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/**
 * O vento da abertura, dirigido pelo relógio do {@link Cinema} (direção 004):
 * <ol>
 *   <li>Abertura: uma folha de cobre cruza o sulco no sentido da brisa (+x, o sentido da viagem); a grama das
 *       margens se inclina para o mesmo lado.</li>
 *   <li>Depois de "O poço estava seco": silêncio, o vento cessa (a grama fica quase parada).</li>
 *   <li>A onda da Agulha alcança primeiro a vegetação (cada tufo vira quando a frente da onda passa por ele) e só
 *       depois a roda; a mesma folha volta empurrada contra a direção inicial.</li>
 * </ol>
 * A grama própria só aparece nos planos dirigidos e perto da câmera. Com o Grassier Grass instalado, a grama
 * ambiente fica com o mod e o OHM desenha só o que a história precisa: a virada da onda.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Wind {
    private static final Map<Long, Integer> ground = new HashMap<>();

    private Wind() {}

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level.dimension() != Layout.ELDHOLLOW) return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float open = Cinema.openingTime(pt), ride = Cinema.rideTime(pt);
        if (open < 0 && ride < 0) return;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buf.getBuffer(RenderType.debugQuads());
        Matrix4f m = pose.last().pose();
        float wave = Cinema.waveRadius(pt);
        boolean waveOn = ride >= 0 && wave > 0;
        float t = open >= 0 ? open : ride;
        // Brisa: firme na abertura; quase nada depois da última fala (o silêncio antes da queda).
        float breeze = open >= 0 ? 1f : 0.12f;
        String gp = Compat.grassPref();
        boolean modGrass = Compat.grassierGrass() && !gp.equals("ohm");
        if (!modGrass || (waveOn && !gp.equals("mod"))) blades(mc, m, vc, cam, t, breeze, waveOn ? wave : -1);
        leaf(m, vc, cam, open, ride);
        buf.endBatch(RenderType.debugQuads());
    }

    /** Altura do chão sob o dossel (cache por coluna). */
    private static int groundY(Minecraft mc, int x, int z) {
        long k = BlockPos.asLong(x, 0, z);
        Integer y = ground.get(k);
        if (y == null) {
            y = Layout.GROUND - 1;
            for (int yy = Layout.GROUND + 4; yy >= Layout.GROUND - 4; yy--) {
                BlockPos p = new BlockPos(x, yy, z);
                if (mc.level.getBlockState(p).isSolidRender(mc.level, p)) { y = yy; break; }
            }
            if (ground.size() > 20000) ground.clear();
            ground.put(k, y);
        }
        return y;
    }

    private static void blades(Minecraft mc, Matrix4f m, VertexConsumer vc, Vec3 cam, float t, float breeze, float wave) {
        Vec3 c = Cinema.waveCenter();
        int cx = Mth.floor(cam.x);
        for (int x = cx - 18; x <= cx + 18; x++) {
            double rz = Layout.roadZ(x);
            for (int side = -1; side <= 1; side += 2) {
                for (int j = 0; j < 4; j++) {
                    int h = (x * 73856093) ^ (j * 19349663) ^ (side * 83492791);
                    float jx = ((h & 0xFF) / 255f), jz = (((h >> 8) & 0xFF) / 255f);
                    double bx = x + jx, bz = rz + side * (2.6 + jz * 3.2);
                    if ((bx - cam.x) * (bx - cam.x) + (bz - cam.z) * (bz - cam.z) > 18 * 18) continue;
                    int gy = groundY(mc, Mth.floor(bx), Mth.floor(bz));
                    double by = gy + 1;
                    float height = 0.35f + ((h >> 16) & 0xFF) / 255f * 0.35f;
                    // Direção e força: brisa no sentido da viagem; a onda empurra para longe da Agulha.
                    double dx = breeze * (0.35 + 0.12 * Mth.sin(t * 0.21f + (float) bx * 0.7f)), dz = 0;
                    if (wave > 0) {
                        double ex = bx - c.x, ez = bz - c.z, dist = Math.sqrt(ex * ex + ez * ez);
                        if (dist < wave) {
                            float hit = Mth.clamp((float) (wave - dist) / 6f, 0, 1);
                            double len = Math.max(dist, 1e-3);
                            dx = dx * (1 - hit) + ex / len * 0.9 * hit;
                            dz = ez / len * 0.9 * hit;
                        }
                    }
                    float g = 0.10f + ((h >> 24) & 0x3F) / 63f * 0.06f;
                    blade(m, vc, cam, bx, by, bz, dx * height, dz * height, height, g);
                }
            }
        }
    }

    private static void blade(Matrix4f m, VertexConsumer vc, Vec3 cam, double x, double y, double z, double tipX, double tipZ, float h, float g) {
        float w = 0.035f;
        float x0 = (float) (x - cam.x), y0 = (float) (y - cam.y), z0 = (float) (z - cam.z);
        float x1 = x0 + (float) tipX, y1 = y0 + h, z1 = z0 + (float) tipZ;
        float r = g * 0.7f, gg = g * 1.5f, b = g * 0.6f;
        vc.addVertex(m, x0 - w, y0, z0).setColor(r * 0.6f, gg * 0.6f, b * 0.6f, 1f);
        vc.addVertex(m, x0 + w, y0, z0).setColor(r * 0.6f, gg * 0.6f, b * 0.6f, 1f);
        vc.addVertex(m, x1 + 0.005f, y1, z1).setColor(r, gg, b, 1f);
        vc.addVertex(m, x1 - 0.005f, y1, z1).setColor(r, gg, b, 1f);
        vc.addVertex(m, x0, y0, z0 - w).setColor(r * 0.6f, gg * 0.6f, b * 0.6f, 1f);
        vc.addVertex(m, x0, y0, z0 + w).setColor(r * 0.6f, gg * 0.6f, b * 0.6f, 1f);
        vc.addVertex(m, x1, y1, z1 + 0.005f).setColor(r, gg, b, 1f);
        vc.addVertex(m, x1, y1, z1 - 0.005f).setColor(r, gg, b, 1f);
    }

    /**
     * A folha de cobre: na abertura cruza o sulco com a brisa e se prende na ferragem da roda; viaja com a carroça
     * e só se solta quando a frente da onda chega (no mesmo instante em que a roda levanta), voando para trás.
     */
    private static void leaf(Matrix4f m, VertexConsumer vc, Vec3 cam, float open, float ride) {
        Vec3 p;
        float spin;
        float pt = 0;
        if (open >= 8 && open < 40) {
            float k = (open - 8) / 32f;
            Vec3 lens = Cinema.openingLens();
            Vec3 wheel = wheelHub(open);
            Vec3 start = lens.add(-2.4, -0.18, -1.1);
            p = start.lerp(wheel, k * k).add(0, 0.08 * Mth.sin(open * 0.5f) * (1 - k), 0);
            spin = open * 0.35f;
        } else if (open >= 40) {
            p = wheelHub(open);
            spin = 0.6f;
        } else if (ride >= 0 && ride < Cinema.WAVE_HIT - 1) {
            Vec3 w = Cinema.wagonPos(pt);
            if (w == null) return;
            p = WorldFx.wheelHub(w); // presa na ferragem da roda dianteira
            spin = 0.6f;
        } else if (ride >= Cinema.WAVE_HIT - 1 && ride < Cinema.WAVE_HIT + 30) {
            float k = (ride - (Cinema.WAVE_HIT - 1)) / 31f;
            Vec3 w = Layout.road(Layout.CRASH_X, Layout.GROUND);
            Vec3 h = WorldFx.wheelHub(w);
            p = h.add(-9 * k, 2.2 * k - 1.2 * k * k, 0.6 * k);
            spin = -ride * 0.9f;
        } else {
            return;
        }
        float s = 0.09f;
        float ca = Mth.cos(spin), sa = Mth.sin(spin);
        float x = (float) (p.x - cam.x), y = (float) (p.y - cam.y), z = (float) (p.z - cam.z);
        float[][] q = {{0, s * 1.6f}, {s, 0}, {0, -s * 1.3f}, {-s, 0}};
        float r = 0.55f, g = 0.27f, b = 0.10f;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < 4; i++) {
                int idx = pass == 0 ? i : 3 - i;
                float u = q[idx][0], v = q[idx][1];
                vc.addVertex(m, x + u * ca, y + v * 0.6f + u * sa * 0.4f, z + u * sa + v * 0.5f).setColor(r, g, b, 1f);
            }
        }
    }

    /** Cubo da roda dianteira (lado da câmera) na abertura. */
    private static Vec3 wheelHub(float open) {
        Vec3 w = Cinema.wagonPos(open - (int) open);
        if (w == null) return Cinema.openingLens();
        return WorldFx.wheelHub(w);
    }
}
