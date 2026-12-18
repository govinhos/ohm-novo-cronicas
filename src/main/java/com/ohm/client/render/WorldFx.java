package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.ohm.OhmMod;
import com.ohm.campaign.Layout;
import com.ohm.client.ClientState;
import com.ohm.client.cinema.Cinema;
import com.ohm.client.render.art.CarriageModel;
import com.ohm.client.render.art.CoachmanModel;
import com.ohm.client.render.art.DraftHorseModel;
import com.ohm.registry.OhmBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * Desenho de cena sem entidades: a carroça fechada e os animais de tração nos planos externos
 * (feita dos próprios blocos autorais), e o sinal da Agulha Aethari (feixe, anel e a onda que
 * atravessa a mata até a carroça).
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class WorldFx {
    public static final ModelLayerLocation DRAFT = new ModelLayerLocation(OhmMod.id("animal_tracao"), "main");
    private static final ResourceLocation DRAFT_TEX = OhmMod.id("textures/entity/animal_tracao.png");
    private static ModelPart draft;

    private WorldFx() {}

    @EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class Mod {
        private Mod() {}

        @SubscribeEvent
        public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(DRAFT, WorldFx::draftLayer);
            event.registerLayerDefinition(CarriageModel.LAYER, CarriageModel::create);
            event.registerLayerDefinition(DraftHorseModel.LAYER, DraftHorseModel::create);
            event.registerLayerDefinition(CoachmanModel.LAYER, CoachmanModel::create);
        }
    }

    /** Animal de tração: corpanzil baixo, pescoço grosso, crina escura (silhueta própria). */
    public static LayerDefinition draftLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -5, -11, 10, 10, 22), PartPose.offset(0, 7, 0));
        PartDefinition neck = r.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 32).addBox(-3, -10, -3, 6, 12, 7), PartPose.offsetAndRotation(0, 4, -10, 0.55f, 0, 0));
        neck.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(26, 32).addBox(-1, -11, 3, 2, 12, 2), PartPose.ZERO);
        neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(36, 32).addBox(-3, -4, -9, 6, 6, 10), PartPose.offsetAndRotation(0, -9, 0, 0.45f, 0, 0));
        r.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(56, 0).addBox(-1, 0, 0, 2, 10, 2), PartPose.offsetAndRotation(0, 3, 11, 0.4f, 0, 0));
        float[][] legs = {{-3.5f, -8}, {3.5f, -8}, {-3.5f, 8}, {3.5f, 8}};
        for (int i = 0; i < 4; i++) {
            r.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(64, 0).addBox(-1.5f, 0, -1.5f, 3, 12, 3), PartPose.offset(legs[i][0], 12, legs[i][1]));
        }
        return LayerDefinition.create(mesh, 96, 64);
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level.dimension() != Layout.ELDHOLLOW) return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            Vec3 w = Cinema.wagonPos(pt);
            if (w != null) {
                pose.pushPose();
                pose.translate(w.x - cam.x, w.y - cam.y, w.z - cam.z);
                wagon(mc, pose, buf, w, pt);
                pose.popPose();
                buf.endBatch();
            }
        }
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            fall(mc, pose, buf, cam, pt);
            chestBeacon(mc, pose, buf, cam, pt);
            float s = Cinema.signal(pt);
            float wave = Cinema.waveRadius(pt);
            if (s > 0 || wave > 0) {
                pose.pushPose();
                Vec3 top = new Vec3(Layout.NEEDLE.getX() + 0.5, Layout.NEEDLE.getY() + 46, Layout.NEEDLE.getZ() + 0.5);
                pose.translate(top.x - cam.x, top.y - cam.y, top.z - cam.z);
                signal(pose, buf, s, wave, Cinema.time(pt) + mc.level.getGameTime() * 0f + mc.player.tickCount + pt);
                pose.popPose();
                endNoFog(buf);
            }
        }
    }

    // ------------------------------------------------------------------ carruagem (0.6.0)
    private static CarriageModel carriage;
    private static DraftHorseModel horse;
    private static CoachmanModel coachman;
    private static float lastTravel;
    /** Parelha: centro de cada cavalo no espaço da carruagem (px). */
    private static final float HORSE_X = 11, HORSE_Z = -88;

    /**
     * Carruagem da Companhia com condutor e parelha (modelos próprios em client/render/art), rédeas
     * das mãos de Hale ao freio de cada cavalo e tirantes até o balancim. As lanternas iluminam por conta própria.
     */
    private static void wagon(Minecraft mc, PoseStack pose, MultiBufferSource buf, Vec3 w, float pt) {
        if (carriage == null) {
            carriage = new CarriageModel(mc.getEntityModels().bakeLayer(CarriageModel.LAYER));
            horse = new DraftHorseModel(mc.getEntityModels().bakeLayer(DraftHorseModel.LAYER));
            coachman = new CoachmanModel(mc.getEntityModels().bakeLayer(CoachmanModel.LAYER));
        }
        float t = Cinema.time(pt);
        boolean moving = Cinema.wagonMoving(pt);
        float panic = Cinema.panic(pt);
        float alarm = Math.max(panic, Cinema.alarm(pt));
        if (moving) lastTravel = t * 0.12f * 16;
        float travel = lastTravel;
        int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(w).above());
        light = Math.max(light & 0xFFFF, 0x50) | (light & 0xFFFF0000);
        pose.mulPose(Axis.YP.rotationDegrees(-Cinema.wagonYaw(w) + 180));
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(CarriageModel.TEX));
        // Parelha primeiro: não tomba com a caixa, só empina.
        Vec3[] bits = new Vec3[4];
        Vec3[] terrets = new Vec3[2];
        for (int i = 0; i < 2; i++) {
            float hx = i == 0 ? -HORSE_X : HORSE_X;
            pose.pushPose();
            pose.translate(hx / 16f, 0, HORSE_Z / 16f);
            if (panic > 0) {
                pose.translate(0, 0, 0.6f);
                pose.mulPose(Axis.XP.rotationDegrees(panic * (i == 0 ? 34 : 26)));
                pose.translate(0, 0, -0.6f);
            }
            horse.animate(t + i * 9, travel / 28f + i * 0.37f, moving ? 1 : 0, Math.min(1, alarm * (i == 0 ? 1 : 0.85f)));
            horse.render(pose, vc, light);
            pose.popPose();
            Vec3 o = new Vec3(hx, 0, HORSE_Z);
            bits[i * 2] = horse.bit(-1).add(o);
            bits[i * 2 + 1] = horse.bit(1).add(o);
            terrets[i] = horse.terret().add(o);
        }
        // Caixa: tomba para o lado direito da estrada no acidente.
        if (panic > 0) {
            pose.translate(0, 0, -1.2f * panic);
            pose.mulPose(Axis.ZP.rotationDegrees(-panic * panic * 62));
            pose.mulPose(Axis.YP.rotationDegrees(panic * 18));
        }
        carriage.animate(travel, t, moving, panic);
        carriage.render(pose, vc, light);
        // Hale no banco, sobre a caixa que balança.
        pose.pushPose();
        carriage.body().translateAndRotate(pose);
        Vec3 seat = CarriageModel.DRIVER_SEAT;
        pose.translate(seat.x / 16, seat.y / 16, seat.z / 16);
        coachman.animate(t, carriage.body().y, alarm);
        coachman.render(pose, vc, light);
        pose.popPose();
        float bodyY = carriage.body().y;
        Vec3 handL = coachman.hand(-1).add(seat).add(0, bodyY, 0), handR = coachman.hand(1).add(seat).add(0, bodyY, 0);
        // Rédeas (com folga) e tirantes; somem quando a caixa tomba.
        if (panic < 0.3f) {
            PoseStack.Pose ps = pose.last();
            for (int i = 0; i < 2; i++) {
                rein(ps, vc, handL, terrets[i].add(-2, 0, 0), bits[i * 2], light);
                rein(ps, vc, handR, terrets[i].add(2, 0, 0), bits[i * 2 + 1], light);
                float hx = i == 0 ? -HORSE_X : HORSE_X;
                for (int s = -1; s <= 1; s += 2) {
                    Vec3 a = new Vec3(hx + s * DraftHorseModel.TRACE.x, DraftHorseModel.TRACE.y, HORSE_Z + DraftHorseModel.TRACE.z);
                    Vec3 b = new Vec3(hx * 1.3 + s * 2.5, 14, -66);
                    ribbon(ps, vc, a, b, 1.0f, 0.4f, light);
                }
            }
        }
        // Halo quente das lanternas (o vidro já sai aceso).
        VertexConsumer gv = buf.getBuffer(RenderType.lightning());
        for (int k = 0; k < 2; k++) {
            Vec3 f = carriage.flame(k);
            pose.pushPose();
            pose.translate(f.x, f.y, f.z);
            glowCube(pose, gv, 0.32f, 1.0f, 0.7f, 0.32f, 0.10f);
            glowCube(pose, gv, 0.75f, 1.0f, 0.62f, 0.25f, 0.045f);
            pose.popPose();
        }
    }

    /** Rédea da mão ao passador e dali ao freio, com caimento. */
    private static void rein(PoseStack.Pose ps, VertexConsumer vc, Vec3 hand, Vec3 terret, Vec3 bit, int light) {
        ribbon(ps, vc, hand, terret, 0.55f, 2.2f, light);
        ribbon(ps, vc, terret, bit, 0.55f, 0.6f, light);
    }

    /**
     * Correia de couro entre dois pontos (px, espaço da carruagem): seis trechos com caimento parabólico,
     * desenhada como duas fitas cruzadas para ter volume de qualquer ângulo.
     */
    private static void ribbon(PoseStack.Pose ps, VertexConsumer vc, Vec3 a, Vec3 b, float width, float sag, int light) {
        int n = 6;
        float u0 = 258 / 512f, u1 = 262 / 512f, v0 = 330 / 512f, v1 = 390 / 512f;
        Vec3 prev = a;
        for (int i = 1; i <= n; i++) {
            double k = i / (double) n;
            Vec3 p = a.lerp(b, k).add(0, -sag * 4 * k * (1 - k), 0);
            Vec3 d = p.subtract(prev);
            Vec3 side = d.cross(new Vec3(0, 1, 0));
            if (side.lengthSqr() < 1e-6) side = new Vec3(1, 0, 0);
            side = side.normalize().scale(width / 2);
            Vec3 up = d.cross(side).normalize().scale(width / 2);
            for (Vec3 o : new Vec3[] {side, up}) {
                quad(ps, vc, prev.subtract(o), prev.add(o), p.add(o), p.subtract(o), u0, v0 + (v1 - v0) * (i - 1) / n, u1, v0 + (v1 - v0) * i / n, light);
            }
            prev = p;
        }
    }

    private static void quad(PoseStack.Pose ps, VertexConsumer vc, Vec3 a, Vec3 b, Vec3 c, Vec3 d,
                             float u0, float v0, float u1, float v1, int light) {
        vert(ps, vc, a, u0, v0, light);
        vert(ps, vc, b, u1, v0, light);
        vert(ps, vc, c, u1, v1, light);
        vert(ps, vc, d, u0, v1, light);
    }

    private static void vert(PoseStack.Pose ps, VertexConsumer vc, Vec3 p, float u, float v, int light) {
        vc.addVertex(ps, (float) p.x / 16f, (float) p.y / 16f, (float) p.z / 16f).setColor(255, 255, 255, 255).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(ps, 0, 1, 0);
    }

    /** Cubo da roda dianteira do lado +x local (o lado da câmera na abertura), em coordenadas do mundo. */
    public static Vec3 wheelHub(Vec3 w) {
        double yaw = Math.toRadians(-Cinema.wagonYaw(w) + 180);
        double lx = (CarriageModel.WHEEL_X + 3.6) / 16.0, lz = -CarriageModel.AXLE_Z / 16.0;
        double x = lx * Math.cos(yaw) + lz * Math.sin(yaw), z = -lx * Math.sin(yaw) + lz * Math.cos(yaw);
        return w.add(x, CarriageModel.R_FRONT / 16.0, z);
    }

    private static void block(BlockRenderDispatcher br, PoseStack pose, MultiBufferSource buf, BlockState st,
                              float x, float y, float z, float sx, float sy, float sz, int light) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.scale(sx, sy, sz);
        br.renderSingleBlock(st, pose, buf, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /** Desenha o lote "lightning" sem neblina: o que está no céu precisa aparecer de longe. */
    private static void endNoFog(MultiBufferSource.BufferSource buf) {
        float fs = com.mojang.blaze3d.systems.RenderSystem.getShaderFogStart(), fe = com.mojang.blaze3d.systems.RenderSystem.getShaderFogEnd();
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(1e6f);
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(2e6f);
        buf.endBatch(RenderType.lightning());
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(fs);
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(fe);
    }

    // ------------------------------------------------------------------ queda do céu
    /** O que cai do céu sobre a Agulha: núcleo branco, halo violeta e rastro; clarão no impacto. */
    private static void fall(Minecraft mc, PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, float pt) {
        Vec3 f = Cinema.fallPos(pt);
        float imp = Cinema.impact(pt);
        if (f == null && imp <= 0) return;
        VertexConsumer vc = buf.getBuffer(RenderType.lightning());
        if (f != null) {
            Vec3 prev = Cinema.fallPos(pt - 1.5f);
            Vec3 dir = prev == null ? new Vec3(0, 1, 0) : prev.subtract(f).normalize();
            // Não é um objeto: é um risco frio que se desfia em filamentos à medida que desce.
            float scale = (float) Mth.clamp(f.distanceTo(cam) / 60.0, 1.0, 5.0);
            float faint = Cinema.scene() == Cinema.Scene.OPENING ? 0.45f : 1f;
            float fray = Cinema.fallFray(pt);
            float len = 70 * scale;
            strip(pose, vc, cam, f, f.add(dir.scale(len)), 0.35f * scale, 0.95f, 0.97f, 1f, 0.9f * faint);
            strip(pose, vc, cam, f, f.add(dir.scale(len * 0.7)), 1.3f * scale, 0.7f, 0.62f, 1f, 0.28f * faint);
            Vec3 side = dir.cross(new Vec3(0, 1, 0)).normalize();
            if (side.lengthSqr() < 1e-4) side = new Vec3(1, 0, 0);
            Vec3 up2 = dir.cross(side).normalize();
            for (int i = 0; i < 5; i++) {
                double a = i * 1.2566;
                Vec3 off = side.scale(Math.cos(a)).add(up2.scale(Math.sin(a))).scale((2 + 10 * fray) * scale);
                strip(pose, vc, cam, f, f.add(dir.scale(len * (0.35 + 0.1 * i))).add(off), 0.18f * scale,
                        0.75f, 0.7f, 1f, (0.25f + 0.4f * fray) * faint);
            }
            pose.pushPose();
            pose.translate(f.x - cam.x, f.y - cam.y, f.z - cam.z);
            glowCube(pose, vc, 0.5f * scale, 1f, 0.98f, 1f, 0.6f * faint);
            pose.popPose();
        }
        if (imp > 0) {
            Vec3 top = new Vec3(Layout.NEEDLE.getX() + 0.5, Layout.NEEDLE.getY() + 46, Layout.NEEDLE.getZ() + 0.5);
            pose.pushPose();
            pose.translate(top.x - cam.x, top.y - cam.y, top.z - cam.z);
            float fade = (1 - imp) * (1 - imp);
            glowCube(pose, vc, 2.5f + 3 * imp, 1f, 1f, 1f, 0.85f * fade);
            Matrix4f mt = pose.last().pose();
            ring(mt, vc, 5 + 80 * imp, 2.5f, 0.85f, 0.78f, 1f, 0.7f * fade);
            ring(mt, vc, 3 + 50 * imp, 1.2f, 1f, 1f, 1f, 0.6f * fade);
            pose.translate(0, -20, 0);
            ring(pose.last().pose(), vc, 4 + 60 * imp, 6f, 0.7f, 0.6f, 1f, 0.35f * fade);
            pose.popPose();
        }
        endNoFog(buf);
    }

    /** Faixa voltada para a câmera entre dois pontos (rastro fino, sem volume). */
    private static void strip(PoseStack pose, VertexConsumer vc, Vec3 cam, Vec3 a, Vec3 b, float w, float r, float g, float bl, float al) {
        Vec3 d = b.subtract(a);
        Vec3 toCam = cam.subtract(a);
        Vec3 n = d.cross(toCam).normalize().scale(w / 2);
        if (!Double.isFinite(n.x)) return;
        Matrix4f m = pose.last().pose();
        Vec3 a1 = a.add(n).subtract(cam), a2 = a.subtract(n).subtract(cam), b1 = b.add(n).subtract(cam), b2 = b.subtract(n).subtract(cam);
        vc.addVertex(m, (float) a1.x, (float) a1.y, (float) a1.z).setColor(r, g, bl, al);
        vc.addVertex(m, (float) a2.x, (float) a2.y, (float) a2.z).setColor(r, g, bl, al);
        vc.addVertex(m, (float) b2.x, (float) b2.y, (float) b2.z).setColor(r, g, bl, 0f);
        vc.addVertex(m, (float) b1.x, (float) b1.y, (float) b1.z).setColor(r, g, bl, 0f);
        // verso (sem culling garantido)
        vc.addVertex(m, (float) b1.x, (float) b1.y, (float) b1.z).setColor(r, g, bl, 0f);
        vc.addVertex(m, (float) b2.x, (float) b2.y, (float) b2.z).setColor(r, g, bl, 0f);
        vc.addVertex(m, (float) a2.x, (float) a2.y, (float) a2.z).setColor(r, g, bl, al);
        vc.addVertex(m, (float) a1.x, (float) a1.y, (float) a1.z).setColor(r, g, bl, al);
    }

    /** Luz dourada sobre o baú da caravana até o viajante pegar a espada (não dá para perder o baú). */
    private static void chestBeacon(Minecraft mc, PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, float pt) {
        var j = ClientState.journey();
        if (Cinema.active() || j.stage() != com.ohm.campaign.JourneyData.FREE || j.has(com.ohm.campaign.JourneyData.F_GOT_SWORD)) return;
        Vec3 c = Vec3.atBottomCenterOf(Layout.CHEST);
        if (c.distanceToSqr(cam) > 60 * 60) return;
        float t = mc.player.tickCount + pt;
        float pulse = 0.75f + 0.25f * Mth.sin(t * 0.12f);
        VertexConsumer vc = buf.getBuffer(RenderType.lightning());
        pose.pushPose();
        pose.translate(c.x - cam.x, c.y - cam.y + 0.9, c.z - cam.z);
        Matrix4f m = pose.last().pose();
        column(m, vc, 0.18f, 7f, 1f, 0.86f, 0.5f, 0.55f * pulse);
        column(m, vc, 0.55f, 5f, 0.95f, 0.75f, 0.35f, 0.18f * pulse);
        ring(m, vc, 1.1f + 0.25f * Mth.sin(t * 0.2f), 0.15f, 1f, 0.85f, 0.5f, 0.5f * pulse);
        pose.popPose();
        buf.endBatch(RenderType.lightning());
    }

    // ------------------------------------------------------------------ sinal da Agulha
    private static void signal(PoseStack pose, MultiBufferSource buf, float s, float wave, float t) {
        VertexConsumer vc = buf.getBuffer(RenderType.lightning());
        Matrix4f m = pose.last().pose();
        if (s > 0) {
            // Feixe vertical (Aethr), estreito no núcleo e com halo.
            float flick = 0.85f + 0.15f * Mth.sin(t * 0.9f);
            column(m, vc, 0.9f, 260, 0.9f, 0.84f, 1.0f, 0.9f * s * flick);
            column(m, vc, 3.2f, 260, 0.65f, 0.54f, 0.94f, 0.3f * s * flick);
            column(m, vc, 9f, 200, 0.55f, 0.42f, 0.90f, 0.1f * s);
            // Anel horizontal que pulsa no ápice.
            float rr = 6 + (t % 40) * 0.6f;
            ring(m, vc, rr, 0.2f, 0.75f, 0.62f, 1f, 0.5f * s * (1 - (t % 40) / 40f));
        }
        if (wave > 0) {
            // A onda que corre pela mata até a carroça (o "ataque" do sinal).
            pose.pushPose();
            pose.translate(0, -44, 0);
            Matrix4f mw = pose.last().pose();
            ring(mw, vc, wave, 9, 0.8f, 0.7f, 1f, 0.35f);
            ring(mw, vc, wave * 0.93f, 6, 0.6f, 0.5f, 0.95f, 0.18f);
            pose.popPose();
        }
    }

    private static void column(Matrix4f m, VertexConsumer vc, float r, float h, float cr, float cg, float cb, float a) {
        for (int i = 0; i < 4; i++) {
            float a0 = i * Mth.HALF_PI, a1 = (i + 1) * Mth.HALF_PI;
            float x0 = Mth.cos(a0) * r, z0 = Mth.sin(a0) * r, x1 = Mth.cos(a1) * r, z1 = Mth.sin(a1) * r;
            vc.addVertex(m, x0, 0, z0).setColor(cr, cg, cb, a);
            vc.addVertex(m, x1, 0, z1).setColor(cr, cg, cb, a);
            vc.addVertex(m, x1, h, z1).setColor(cr, cg, cb, 0);
            vc.addVertex(m, x0, h, z0).setColor(cr, cg, cb, 0);
        }
    }

    private static void ring(Matrix4f m, VertexConsumer vc, float r, float h, float cr, float cg, float cb, float a) {
        int seg = 48;
        for (int i = 0; i < seg; i++) {
            float a0 = i * Mth.TWO_PI / seg, a1 = (i + 1) * Mth.TWO_PI / seg;
            float x0 = Mth.cos(a0) * r, z0 = Mth.sin(a0) * r, x1 = Mth.cos(a1) * r, z1 = Mth.sin(a1) * r;
            vc.addVertex(m, x0, -h / 2, z0).setColor(cr, cg, cb, a);
            vc.addVertex(m, x1, -h / 2, z1).setColor(cr, cg, cb, a);
            vc.addVertex(m, x1, h / 2, z1).setColor(cr, cg, cb, 0);
            vc.addVertex(m, x0, h / 2, z0).setColor(cr, cg, cb, 0);
            vc.addVertex(m, x0, h / 2, z0).setColor(cr, cg, cb, 0);
            vc.addVertex(m, x1, h / 2, z1).setColor(cr, cg, cb, 0);
            vc.addVertex(m, x1, -h / 2, z1).setColor(cr, cg, cb, a);
            vc.addVertex(m, x0, -h / 2, z0).setColor(cr, cg, cb, a);
        }
    }

    private static void glowCube(PoseStack pose, VertexConsumer vc, float r, float cr, float cg, float cb, float a) {
        Matrix4f m = pose.last().pose();
        float[][] f = {
                {-r, -r, -r, r, -r, -r, r, r, -r, -r, r, -r}, {-r, -r, r, -r, r, r, r, r, r, r, -r, r},
                {-r, -r, -r, -r, r, -r, -r, r, r, -r, -r, r}, {r, -r, -r, r, -r, r, r, r, r, r, r, -r},
                {-r, r, -r, r, r, -r, r, r, r, -r, r, r}, {-r, -r, -r, -r, -r, r, r, -r, r, r, -r, -r}};
        for (float[] q : f) {
            for (int i = 0; i < 4; i++) vc.addVertex(m, q[i * 3], q[i * 3 + 1], q[i * 3 + 2]).setColor(cr, cg, cb, a);
        }
    }

    /** Usado pelo HUD: a Agulha ainda pulsa fraca depois do acidente (marco visível na mata). */
    public static boolean needleVisible() {
        return ClientState.journey().stage() > 0;
    }
}
