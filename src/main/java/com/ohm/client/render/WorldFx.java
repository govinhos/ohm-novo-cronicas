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
import net.minecraft.client.renderer.LightTexture;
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
            event.registerLayerDefinition(DraftHorseModel.RIDING, DraftHorseModel::createRiding);
            event.registerLayerDefinition(CoachmanModel.LAYER, CoachmanModel::create);
            event.registerLayerDefinition(com.ohm.client.render.art.DeerModel.LAYER, com.ohm.client.render.art.DeerModel::create);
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
                try {
                    if (Cinema.masked()) cabinMask(pose, buf, event.getCamera(), w, pt);
                    else pose.translate(w.x - cam.x, w.y - cam.y, w.z - cam.z);
                    wagon(mc, pose, buf, w, pt);
                } finally {
                    pose.popPose(); // 0.6.5.1: a pilha volta ao lugar mesmo se algo falhar
                }
                buf.endBatch();
            }
            wildlife(mc, pose, buf, cam, pt);
        }
        if (Cinema.masked()) return; // de dentro da carroça nada do céu aparece
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            fall(mc, pose, buf, cam, pt);
            needleRise(mc, pose, buf, cam, pt);
            chestBeacon(mc, pose, buf, cam, pt);
            float s = Cinema.signal(pt);
            float wave = Cinema.waveRadius(pt);
            if (s > 0 || wave > 0) {
                pose.pushPose();
                Vec3 top = Cinema.waveCenter(); // 0.6.2: tudo nasce na base, onde o núcleo tocou o chão
                pose.translate(top.x - cam.x, top.y - cam.y, top.z - cam.z);
                signal(pose, buf, s, wave, Cinema.time(pt) + mc.level.getGameTime() * 0f + mc.player.tickCount + pt);
                pose.popPose();
                endNoFog(buf);
            }
        }
    }


    /**
     * 0.7.2: a cabine colada à lente. A câmera do jogo já está na pose do próximo plano (o jogo monta a malha daquele
     * trecho); aqui a cena é girada para que, na tela, a lente pareça estar no banco da carroça. Uma caixa escura em
     * volta cobre as frestas da lona.
     */
    private static void cabinMask(PoseStack pose, MultiBufferSource.BufferSource buf, net.minecraft.client.Camera camera, Vec3 w, float pt) {
        Vec3[] m = Cinema.maskPose(pt);
        Vec3 d = m[1].subtract(m[0]);
        float yaw = (float) Math.toRadians(Math.toDegrees(Mth.atan2(d.z, d.x)) - 90);
        float pitch = (float) -Mth.atan2(d.y, d.horizontalDistance());
        org.joml.Quaternionf inside = new org.joml.Quaternionf().rotationYXZ((float) Math.PI - yaw, -pitch, 0);
        pose.mulPose(new org.joml.Quaternionf(camera.rotation()).mul(inside.conjugate()));
        VertexConsumer vc = buf.getBuffer(RenderType.debugQuads());
        Matrix4f mt = pose.last().pose();
        float r = 13;
        float[][] f = {
                {-r, -r, -r, r, -r, -r, r, r, -r, -r, r, -r}, {-r, -r, r, -r, r, r, r, r, r, r, -r, r},
                {-r, -r, -r, -r, r, -r, -r, r, r, -r, -r, r}, {r, -r, -r, r, -r, r, r, r, r, r, r, -r},
                {-r, r, -r, r, r, -r, r, r, r, -r, r, r}, {-r, -r, -r, -r, -r, r, r, -r, r, r, -r, -r}};
        for (float[] q : f) for (int i = 0; i < 4; i++) vc.addVertex(mt, q[i * 3], q[i * 3 + 1], q[i * 3 + 2]).setColor(0.022f, 0.026f, 0.045f, 1f);
        buf.endBatch(RenderType.debugQuads());
        pose.translate(w.x - m[0].x, w.y - m[0].y, w.z - m[0].z);
    }

    private static com.ohm.client.render.art.DeerModel deer;

    /** Animais da calmaria (0.7.2): o cervo da orla e o bando que deixa a copa. Desenho de cena, sem entidades. */
    private static void wildlife(Minecraft mc, PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, float pt) {
        float[] d = Cinema.deer(pt);
        if (d == null) return;
        if (deer == null) deer = new com.ohm.client.render.art.DeerModel(mc.getEntityModels().bakeLayer(com.ohm.client.render.art.DeerModel.LAYER));
        float run = d[4], away = run < 0 ? 0 : run * 0.42f, hop = run < 0 ? 0 : Math.abs(Mth.sin(run * 0.42f)) * 0.7f;
        int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(d[0], d[1] + 1, d[2]));
        light = Math.max(light & 0xFFFF, 0x40) | (light & 0xFFFF0000);
        for (int i = 0; i < 2; i++) { // o macho na frente, a corça um pouco atrás
            pose.pushPose();
            pose.translate(d[0] - cam.x + i * 2.6 + away * 0.35, d[1] - cam.y + hop * (1 - 0.2 * i), d[2] - cam.z + d[5] * (i * 1.9 + away));
            // Pasta de perfil para a estrada; na fuga vira para dentro da mata.
            float side = d[5] > 0 ? 180 : 0, prof = i == 0 ? 78 : 112, turn = run < 0 ? 0 : Math.min(1, run / 5f);
            pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(turn, prof, side)));
            float s = i == 0 ? 1f : 0.86f;
            pose.scale(s, s, s);
            deer.animate(Cinema.idle(pt) + i * 13, i == 0 ? d[3] : Mth.clamp(d[3] * 1.4f - 0.4f, 0, 1), run, i == 0);
            deer.render(pose, buf.getBuffer(RenderType.entityCutoutNoCull(CarriageModel.TEX)), light);
            pose.popPose();
        }
        float[] b = Cinema.flock(pt);
        if (b != null) {
            VertexConsumer vc = buf.getBuffer(RenderType.debugQuads());
            Matrix4f m = pose.last().pose();
            for (int i = 0; i < 22; i++) {
                float seed = i * 2.399f, u = b[3] - (i % 6) * 0.9f;
                if (u < 0) continue;
                float out = 0.6f + 0.30f * u, x = (float) (b[0] - cam.x) + Mth.cos(seed) * (1.5f + (i % 4)) + (0.55f + 0.05f * (i % 5)) * out * 1.4f,
                        y = (float) (b[1] - cam.y) + (i % 5) * 0.5f + 0.38f * u + 0.10f * Mth.sin(u * 0.5f + seed),
                        z = (float) (b[2] - cam.z) + Mth.sin(seed) * (1.5f + (i % 3)) + 0.25f * out * Mth.sin(seed * 1.7f);
                float flap = Mth.sin(u * 1.9f + seed) * 0.22f, sp = 0.34f;
                for (int sd = -1; sd <= 1; sd += 2) { // duas asas que batem em torno do corpo
                    vc.addVertex(m, x - 0.14f, y, z).setColor(0.05f, 0.06f, 0.09f, 1f);
                    vc.addVertex(m, x + 0.16f, y, z).setColor(0.05f, 0.06f, 0.09f, 1f);
                    vc.addVertex(m, x + 0.04f, y + flap, z + sd * sp).setColor(0.09f, 0.10f, 0.14f, 1f);
                    vc.addVertex(m, x - 0.08f, y + flap, z + sd * sp).setColor(0.09f, 0.10f, 0.14f, 1f);
                }
            }
        }
        buf.endBatch();
    }

    private static void layer(PoseStack.Pose ps, VertexConsumer vc, double x0, double x1, double y0, double y1, double z,
                              double scroll, double spacing, double width, int r, int g, int b, int seed) {
        double span = x1 - x0;
        int n = (int) Math.ceil(span / spacing) + 2;
        double base = scroll % spacing;
        long k0 = (long) Math.floor(scroll / spacing);
        for (int i = -1; i < n; i++) {
            long id = k0 + i;
            double jitter = ((id * 7919L + seed) % 97) / 97.0;
            double cx = x1 - (i * spacing - base) - jitter * spacing * 0.5;   // corre para -x
            double w = width * (0.7 + 0.6 * ((id * 31L + seed) % 13) / 13.0);
            double a = Math.max(x0, cx - w / 2), c = Math.min(x1, cx + w / 2);
            if (c <= a) continue;
            rect(ps, vc, a, y0, c, y1, z, r, g, b, 255);
            // copa: um bloco mais largo no alto do tronco da camada de trás
            if (width < 0.1) {
                double ca = Math.max(x0, cx - w * 3), cc = Math.min(x1, cx + w * 3);
                if (cc > ca) rect(ps, vc, ca, y1 - 0.18, cc, y1, z, r, g, b, 255);
            }
        }
    }

    private static void rect(PoseStack.Pose ps, VertexConsumer vc, double a, double y0, double c, double y1, double z, int r, int g, int b, int al) {
        // os dois sentidos: a janela é vista de qualquer banco
        vc.addVertex(ps, (float) a, (float) y0, (float) z).setColor(r, g, b, al);
        vc.addVertex(ps, (float) c, (float) y0, (float) z).setColor(r, g, b, al);
        vc.addVertex(ps, (float) c, (float) y1, (float) z).setColor(r, g, b, al);
        vc.addVertex(ps, (float) a, (float) y1, (float) z).setColor(r, g, b, al);
        vc.addVertex(ps, (float) a, (float) y1, (float) z).setColor(r, g, b, al);
        vc.addVertex(ps, (float) c, (float) y1, (float) z).setColor(r, g, b, al);
        vc.addVertex(ps, (float) c, (float) y0, (float) z).setColor(r, g, b, al);
        vc.addVertex(ps, (float) a, (float) y0, (float) z).setColor(r, g, b, al);
    }

    // ------------------------------------------------------------------ carruagem (0.6.0)
    private static CarriageModel carriage;
    private static DraftHorseModel horse;
    private static CoachmanModel coachman;
    private static float laggedJolt;
    private static float lastTravel;
    /** Parelha: centro de cada cavalo no espaço da carruagem (px). */
    // 0.6.6: a parelha não cresce com a carruagem; recua com o balancim (−66 px × escala) para os tirantes fecharem.
    private static final float HORSE_X = 11, HORSE_Z = -88 - 66 * (CarriageModel.SCALE - 1);
    private static float sideOpen, rearOpen;

    /** 0.6.7: quanto a aba traseira já subiu (0 fechada, 1 enrolada): a abertura só cruza o vão aberto. */
    public static float rearOpen() {
        return rearOpen;
    }

    /**
     * Carruagem da Companhia com condutor e parelha (modelos próprios em client/render/art), rédeas
     * das mãos de Hale ao freio de cada cavalo e tirantes até o balancim. As lanternas iluminam por conta própria.
     */
    /** 0.6.5 (doc 011 §3): referência estável ao NPC Tess sentado; busca só quando a referência se perde (1x/s). */
    private static int tessId = -1;
    private static long tessScanAt;
    private static com.ohm.entity.Survivor standIn;

    /** O NPC Tess real (no cenário de bastidores enquanto a viagem dura), ou null. */
    public static com.ohm.entity.Survivor cabinTess(Minecraft mc) {
        if (mc.level == null) return null;
        if (tessId >= 0 && mc.level.getEntity(tessId) instanceof com.ohm.entity.Survivor sv && sv.isAlive() && sv.sitting()) return sv;
        long now = mc.level.getGameTime();
        if (now - tessScanAt < 20 && now >= tessScanAt) return standIn(mc);
        tessScanAt = now;
        tessId = -1;
        for (net.minecraft.world.entity.Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof com.ohm.entity.Survivor sv && sv.role() == com.ohm.entity.Survivor.Role.TESS && sv.sitting()) {
                tessId = sv.getId();
                return sv;
            }
        }
        // 0.7.2: com o jogador levado para perto da clareira, o NPC sai do alcance; a cena usa uma cópia só do cliente
        // (mesmo papel, mesma aparência), que nunca entra no mundo.
        return standIn(mc);
    }

    private static com.ohm.entity.Survivor standIn(Minecraft mc) {
        if (Cinema.scene() != Cinema.Scene.RIDE && Cinema.scene() != Cinema.Scene.CREATION) return null;
        if (standIn == null || standIn.level() != mc.level) {
            standIn = com.ohm.registry.OhmEntities.SURVIVOR.get().create(mc.level);
            if (standIn != null) standIn.setup(com.ohm.entity.Survivor.Role.TESS, true);
        }
        return standIn;
    }

    /** Desenha uma entidade viva real neste ponto da pose, de frente para +z, sem sombra nem rótulo. */
    private static void seated(Minecraft mc, net.minecraft.world.entity.LivingEntity e, PoseStack pose, MultiBufferSource buf, int light, float pt) {
        float b = e.yBodyRot, bo = e.yBodyRotO, h = e.yHeadRot, ho = e.yHeadRotO, y = e.getYRot(), yo = e.yRotO, x = e.getXRot(), xo = e.xRotO;
        e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = 0;
        e.setYRot(0);
        e.yRotO = 0;
        e.setXRot(0);
        e.xRotO = 0;
        var d = mc.getEntityRenderDispatcher();
        d.setRenderShadow(false);
        // 0.6.5.1 (doc 012 P0): sem catch genérico; o finally devolve sombra e rotações mesmo se falhar.
        // Atenção: este render usa o MESMO buffer source e pode trocar o lote ativo; quem desenhar depois
        // precisa pedir o VertexConsumer de novo (ver wagon()).
        try {
            d.render(e, 0, 0, 0, 0, pt, pose, buf, light);
        } finally {
            d.setRenderShadow(true);
            e.yBodyRot = b; e.yBodyRotO = bo; e.yHeadRot = h; e.yHeadRotO = ho;
            e.setYRot(y); e.yRotO = yo; e.setXRot(x); e.xRotO = xo;
        }
    }

    private static void wagon(Minecraft mc, PoseStack pose, MultiBufferSource buf, Vec3 w, float pt) {
        if (carriage == null) {
            carriage = new CarriageModel(mc.getEntityModels().bakeLayer(CarriageModel.LAYER));
            horse = new DraftHorseModel(mc.getEntityModels().bakeLayer(DraftHorseModel.LAYER));
            coachman = new CoachmanModel(mc.getEntityModels().bakeLayer(CoachmanModel.LAYER));
        }
        float t = Cinema.scene() == Cinema.Scene.RIDE ? Cinema.idle(pt) : Cinema.time(pt); // 0.7.2: o balanço não para com o relógio
        boolean moving = Cinema.wagonMoving(pt);
        float panic = Cinema.panic(pt);
        float alarm = Math.max(panic, Cinema.alarm(pt));
        if (moving) lastTravel = Cinema.travelPx(pt);
        float travel = lastTravel;
        int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(w).above());
        light = Math.max(light & 0xFFFF, 0x50) | (light & 0xFFFF0000);
        // Clarão da Agulha e da onda percorrendo a lona.
        float flash = Math.max(Cinema.impact(pt) > 0 ? 1 - Cinema.impact(pt) * 2.5f : 0, Cinema.waveFlash(pt));
        if (flash > 0.25f) light = LightTexture.FULL_BRIGHT;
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
        // 0.6.6 (doc 013 §3.3): caixa, rodas e lona em escala; quem viaja nela fica no tamanho real.
        final float S = CarriageModel.SCALE;
        pose.pushPose();
        pose.scale(S, S, S);
        carriage.animate(travel, t, moving, panic);
        // Aba traseira: sobe quando a câmera chega à traseira e fica enrolada com ela dentro; as laterais abrem
        // por dentro (floresta real pelas aberturas) e fecham quando a câmera volta para fora.
        Vec3 camPos = mc.gameRenderer.getMainCamera().getPosition();
        double toRear = camPos.distanceTo(Cinema.cabLocal(w, 0, 30, 44));
        float rearWant = Cinema.masked() ? 0 : Cinema.inCabin() ? 1 : Mth.clamp((float) (5.5 - toRear) / 3.5f, 0, 1);
        rearOpen += (rearWant - rearOpen) * 0.12f;
        sideOpen += ((Cinema.inCabin() && !Cinema.masked() ? 1 : 0) - sideOpen) * 0.05f;
        carriage.setCurtains(rearOpen, sideOpen, t);
        carriage.render(pose, vc, light);
        // Hale no banco, sobre a caixa que balança (no tamanho dele).
        pose.pushPose();
        carriage.body().translateAndRotate(pose);
        Vec3 seat = CarriageModel.DRIVER_SEAT;
        pose.translate(seat.x / 16, seat.y / 16, seat.z / 16);
        pose.scale(1 / S, 1 / S, 1 / S);
        coachman.animate(t, carriage.body().y, alarm);
        coachman.render(pose, vc, light);
        pose.popPose();
        // Passageiros (doc 006): Tess no banco esquerdo, gesticulando; o viajante de frente para ela.
        // O quadril segue a mola; ombros e bolsa respondem com atraso (média que corre atrás do solavanco).
        float jolt = carriage.body().y;
        laggedJolt += (jolt - laggedJolt) * 0.18f;
        int faceLight = Math.max(light & 0xFFFF, 0xD0) | (light & 0xFFFF0000);   // a lanterna de dentro alcança os rostos
        if (flash > 0.25f) faceLight = LightTexture.FULL_BRIGHT;
        // 0.6.4 (doc 010 §3): sem bonecos substitutos. Tess é o NPC real (mesmo modelo, roupa e faixa da estrada),
        // sentado no banco esquerdo; o viajante é o próprio jogador, com a aparência do editor, só depois da escolha.
        com.ohm.entity.Survivor tessNpc = cabinTess(mc);
        boolean showTraveller = Cinema.scene() != Cinema.Scene.OPENING;
        for (int k = 0; k < 2; k++) {
            net.minecraft.world.entity.LivingEntity who = k == 0 ? tessNpc : (showTraveller ? mc.player : null);
            if (who == null) continue;
            pose.pushPose();
            try {
                carriage.body().translateAndRotate(pose);
                // Tampo do banco na escala da carruagem; corpo no tamanho real, pés apoiados (9,6 px de perna).
                pose.translate((k == 0 ? -19 : 19) / 16f, CarriageModel.BENCH_TOP / 16f, (k == 0 ? 12 : 9) / 16f);
                pose.scale(1 / S, 1 / S, 1 / S);
                pose.translate(0, -9.6f / 16f, 0);
                pose.mulPose(Axis.YP.rotationDegrees(k == 0 ? 90 : -90)); // um de frente para o outro
                seated(mc, who, pose, buf, faceLight, pt);
            } finally {
                pose.popPose();
            }
        }
        // 0.6.5.1 (doc 012 P0, crash "Not building!"): os passageiros passam pelo EntityRenderDispatcher no mesmo
        // buffer source, que encerra o lote antigo ao trocar de RenderType. O `vc` de antes deles está morto:
        // rédeas e tirantes pedem um consumidor novo do mesmo tipo.
        vc = null;
        float bodyY = carriage.body().y;
        pose.popPose(); // fim da escala: rédeas, tirantes e halos em px reais
        Vec3 seatS = seat.scale(S);
        Vec3 handL = coachman.hand(-1).add(seatS).add(0, bodyY * S, 0), handR = coachman.hand(1).add(seatS).add(0, bodyY * S, 0);
        // Rédeas (com folga) e tirantes; somem quando a caixa tomba.
        if (panic < 0.3f) {
            PoseStack.Pose ps = pose.last();
            VertexConsumer reinVc = buf.getBuffer(RenderType.entityCutoutNoCull(CarriageModel.TEX));
            for (int i = 0; i < 2; i++) {
                rein(ps, reinVc, handL, terrets[i].add(-2, 0, 0), bits[i * 2], light);
                rein(ps, reinVc, handR, terrets[i].add(2, 0, 0), bits[i * 2 + 1], light);
                float hx = i == 0 ? -HORSE_X : HORSE_X;
                for (int s = -1; s <= 1; s += 2) {
                    Vec3 a = new Vec3(hx + s * DraftHorseModel.TRACE.x, DraftHorseModel.TRACE.y, HORSE_Z + DraftHorseModel.TRACE.z);
                    Vec3 b = new Vec3((hx * 1.3 + s * 2.5) * S, 14 * S, -66 * S);
                    ribbon(ps, reinVc, a, b, 1.0f, 0.4f, light);
                }
            }
        }
        // Halo quente das lanternas (o vidro já sai aceso).
        VertexConsumer gv = buf.getBuffer(RenderType.lightning());
        for (int k = 0; k < 2; k++) {
            Vec3 f = carriage.flame(k).scale(S);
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
        double S = CarriageModel.SCALE; // 0.6.6: a roda cresceu com a carruagem
        double lx = (CarriageModel.WHEEL_X + 3.6) * S / 16.0, lz = -CarriageModel.AXLE_Z * S / 16.0;
        double x = lx * Math.cos(yaw) + lz * Math.sin(yaw), z = -lx * Math.sin(yaw) + lz * Math.cos(yaw);
        return w.add(x, CarriageModel.R_FRONT * S / 16.0, z);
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
        float tail = Cinema.fallTail(pt);
        if (f == null && imp <= 0 && tail <= 0) return;
        VertexConsumer vc = buf.getBuffer(RenderType.lightning());
        Vec3 dir = Cinema.fallTailDir();   // tangente da trajetória desde o primeiro quadro
        if (f == null && tail > 0) {
            // Depois do impacto a cauda se desfaz aos poucos, presa à Agulha (sem reaparecer em outro lugar).
            Vec3 top = Cinema.waveCenter();
            float scale = (float) Mth.clamp(top.distanceTo(cam) / 60.0, 1.0, 5.0);
            strip(pose, vc, cam, top, top.add(dir.scale(70 * scale * (0.4f + 0.6f * tail))), 0.3f * scale * tail, 0.95f, 0.97f, 1f, 0.7f * tail * tail);
            strip(pose, vc, cam, top, top.add(dir.scale(45 * scale * tail)), 1.2f * scale, 0.7f, 0.62f, 1f, 0.22f * tail);
        }
        if (f != null) {
            // Não é um objeto: é um risco frio que se desfia em filamentos à medida que desce.
            float scale = (float) Mth.clamp(f.distanceTo(cam) / 60.0, 1.0, 5.0);
            float faint = Cinema.scene() == Cinema.Scene.OPENING ? 0.45f * Cinema.hintGlow(pt) : 1f;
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
            if (Cinema.scene() == Cinema.Scene.RIDE) groundLight(pose, buf, cam, f);
            vc = buf.getBuffer(RenderType.lightning());
            if (Cinema.scene() == Cinema.Scene.RIDE) burning(pose, vc, cam, f, dir, side, up2, scale, len, fray, Cinema.time(pt));
        }
        if (imp > 0) {
            Vec3 top = Cinema.waveCenter();
            pose.pushPose();
            pose.translate(top.x - cam.x, top.y - cam.y, top.z - cam.z);
            float fade = (1 - imp) * (1 - imp);
            glowCube(pose, vc, 2.5f + 3 * imp, 1f, 1f, 1f, 0.85f * fade);
            Matrix4f mt = pose.last().pose();
            ring(mt, vc, 5 + 80 * imp, 2.5f, 0.85f, 0.78f, 1f, 0.7f * fade);
            ring(mt, vc, 3 + 50 * imp, 1.2f, 1f, 1f, 1f, 0.6f * fade);
            ring(mt, vc, 4 + 60 * imp, 6f, 0.7f, 0.6f, 1f, 0.35f * fade);
            pose.popPose();
        }
        endNoFog(buf);
    }

    /**
     * 0.6.5 (pedido do criador): na queda, o atrito com o ar incendeia o núcleo. Camadas quentes que tremulam atrás
     * da cabeça, línguas de fogo que se torcem, faíscas que se soltam, esfriam e somem; a cabeça cresce conforme
     * desce, para parecer que vem na nossa direção. Tudo procedural pelo relógio da cena (nada de partículas do
     * jogo: a essa distância elas não apareceriam).
     */
    private static void burning(PoseStack pose, VertexConsumer vc, Vec3 cam, Vec3 f, Vec3 dir, Vec3 side, Vec3 up2,
                                float scale, float len, float fray, float time) {
        float grow = 1 + 1.4f * fray;                       // aproxima-se
        float flick = 0.85f + 0.15f * Mth.sin(time * 2.3f) * Mth.sin(time * 0.71f + 1.7f);
        // Envoltório de plasma: laranja largo, amarelo mais curto, núcleo branco.
        strip(pose, vc, cam, f, f.add(dir.scale(len * 0.62)), 2.4f * scale * grow, 1f, 0.42f, 0.12f, 0.32f * flick);
        strip(pose, vc, cam, f, f.add(dir.scale(len * 0.38)), 1.3f * scale * grow, 1f, 0.72f, 0.3f, 0.5f * flick);
        strip(pose, vc, cam, f, f.add(dir.scale(len * 0.18)), 0.6f * scale * grow, 1f, 0.95f, 0.8f, 0.8f);
        // Línguas de fogo: torcem e pulsam em tempos diferentes (orgânico, nunca em sincronia).
        for (int i = 0; i < 7; i++) {
            double a = i * 0.8976 + time * (0.18 + 0.03 * i);
            double r = (0.9 + 0.5 * Mth.sin(time * (0.9f + 0.13f * i) + i)) * scale * grow;
            Vec3 off = side.scale(Math.cos(a) * r).add(up2.scale(Math.sin(a) * r));
            double l = len * (0.22 + 0.14 * (0.5 + 0.5 * Mth.sin(time * (0.6f + 0.07f * i) + i * 2.1f)));
            Vec3 mid = f.add(dir.scale(l * 0.5)).add(off);
            float warm = 0.25f + 0.35f * (i % 3) / 2f;
            strip(pose, vc, cam, f, mid, 0.55f * scale * grow, 1f, warm, 0.08f, 0.3f * flick);
            strip(pose, vc, cam, mid, mid.add(dir.scale(l * 0.5)).add(off.scale(0.6)), 0.3f * scale * grow, 1f, warm * 0.8f, 0.05f, 0.18f);
        }
        // Faíscas: cada uma nasce na cabeça, é deixada para trás, abre para fora, esfria (amarelo → vermelho) e some.
        for (int i = 0; i < 34; i++) {
            float seed = i * 12.9898f;
            float age = (time * (0.045f + 0.012f * ((i * 7) % 5)) + (Mth.sin(seed) * 0.5f + 0.5f)) % 1f;
            double a = seed * 3.1;
            Vec3 out = side.scale(Math.cos(a)).add(up2.scale(Math.sin(a)));
            Vec3 at = f.add(dir.scale(len * 0.55 * age)).add(out.scale((1.5 + 9 * age) * scale)).add(0, -3 * age * age * scale, 0);
            float sz = 0.22f * scale * (1 - age * 0.6f);
            pose.pushPose();
            pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
            glowCube(pose, vc, sz, 1f, 0.9f - 0.6f * age, 0.45f - 0.4f * age, 0.9f * (1 - age));
            pose.popPose();
        }
        // Cabeça incandescente e halo quente.
        pose.pushPose();
        pose.translate(f.x - cam.x, f.y - cam.y, f.z - cam.z);
        glowCube(pose, vc, 1.4f * scale * grow, 1f, 0.55f, 0.18f, 0.28f * flick);
        glowCube(pose, vc, 0.8f * scale * grow, 1f, 0.85f, 0.55f, 0.6f);
        pose.popPose();
    }

    /**
     * 0.8.0 (doc 018 §4): o que a estrela faz com o chão enquanto cai. Um lago de luz violeta cresce sob ela e, em
     * volta, a sombra da mata avança para o centro: as duas chegam ao ponto de contato junto com o núcleo.
     */
    private static void groundLight(PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, Vec3 f) {
        Vec3 n = Cinema.waveCenter();
        double high = Math.max(0, f.y - n.y);
        float near = (float) Mth.clamp(1 - high / 65, 0, 1);
        // Projeção do núcleo no chão, seguindo a trajetória: a luz corre pela copa até a clareira.
        Vec3 under = new Vec3(Mth.lerp(near, n.x + (f.x - n.x) * 0.6, n.x), n.y - 0.35, Mth.lerp(near, n.z + (f.z - n.z) * 0.6, n.z));
        pose.pushPose();
        pose.translate(under.x - cam.x, under.y - cam.y, under.z - cam.z);
        Matrix4f m = pose.last().pose();
        VertexConsumer dark = buf.getBuffer(RenderType.debugQuads());
        float inner = 30 - 24 * near, outer = 40 - 12 * near;
        disc(m, dark, inner, outer, 0.01f, 0.01f, 0.03f, 0f, 0.5f * near);
        disc(m, dark, outer, outer + 10, 0.01f, 0.01f, 0.03f, 0.5f * near, 0f);
        buf.endBatch(RenderType.debugQuads());
        VertexConsumer vc = buf.getBuffer(RenderType.lightning());
        disc(m, vc, 0, 5 + 9 * near, 0.92f, 0.88f, 1f, 0.55f * near, 0.18f * near);
        disc(m, vc, 5 + 9 * near, 26 + 8 * near, 0.6f, 0.46f, 0.95f, 0.18f * near, 0f);
        pose.popPose();
        endNoFog(buf);
        // Troncos e copas da orla acendem do lado da estrela: véus verticais baixos, só onde há mata.
        vc = buf.getBuffer(RenderType.lightning());
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12, r = 29 + 3 * Math.sin(i * 2.9);
            Vec3 at = new Vec3(n.x + Math.cos(a) * r, n.y, n.z + Math.sin(a) * r);
            float lit = near * (0.10f + 0.10f * (float) Math.max(0, -Math.cos(a - Math.atan2(f.z - n.z, f.x - n.x))));
            strip(pose, vc, cam, at, at.add(0, 17 + 5 * Math.sin(i * 1.7), 0), 7, 0.7f, 0.6f, 1f, lit);
        }
        endNoFog(buf);
    }

    /** Coroa plana no chão entre dois raios, com opacidade de dentro para fora. */
    private static void disc(Matrix4f m, VertexConsumer vc, float r0, float r1, float cr, float cg, float cb, float a0, float a1) {
        int seg = 40;
        for (int i = 0; i < seg; i++) {
            float t0 = i * Mth.TWO_PI / seg, t1 = (i + 1) * Mth.TWO_PI / seg;
            float c0 = Mth.cos(t0), s0 = Mth.sin(t0), c1 = Mth.cos(t1), s1 = Mth.sin(t1);
            vc.addVertex(m, c0 * r0, 0, s0 * r0).setColor(cr, cg, cb, a0);
            vc.addVertex(m, c1 * r0, 0, s1 * r0).setColor(cr, cg, cb, a0);
            vc.addVertex(m, c1 * r1, 0, s1 * r1).setColor(cr, cg, cb, a1);
            vc.addVertex(m, c0 * r1, 0, s0 * r1).setColor(cr, cg, cb, a1);
        }
    }

    // ------------------------------------------------------------------ a Agulha brota (0.6.2)
    private static java.util.List<Object[]> needleShape;

    /** 0.6.5.1: o traçado mudou (outro mundo ou sincronia do servidor): caches de geometria e entidade caem. */
    public static void layoutChanged() {
        needleShape = null;
        tessId = -1;
        lastTravel = 0;
    }

    /**
     * Doc 008 §2: no contato, linhas de luz abrem no chão; depois placas de pedra clara sobem da base e se
     * encaixam, revelando as inscrições. Só visual, no traçado 7 e enquanto a Agulha ainda não existe no mundo
     * (o servidor a ativa uma vez, quando a carroça tomba). Mesma forma do SceneBuilder.
     */
    private static void needleRise(Minecraft mc, PoseStack pose, MultiBufferSource.BufferSource buf, Vec3 cam, float pt) {
        float lines = Cinema.groundLines(pt), rise = Cinema.needleRise(pt);
        if (lines <= 0 && rise < 0) return;
        Vec3 b = Cinema.waveCenter();
        if (lines > 0) {
            VertexConsumer vc = buf.getBuffer(RenderType.lightning());
            // 0.8.0: fissuras quebradas, não raios: cada uma dobra três vezes e abre um ramo.
            for (int i = 0; i < 9; i++) {
                double a = i * 0.698 + 0.3 * Math.sin(i * 2.3);
                double seg = (2.6 + 3.2 * ((i * 37) % 5) / 4.0);
                Vec3 at = b.add(Math.cos(a) * 1.2, -0.45, Math.sin(a) * 1.2);
                for (int k = 0; k < 4; k++) {
                    float open = Mth.clamp(lines * 4 - k, 0, 1);
                    if (open <= 0) break;
                    a += 0.42 * Math.sin(i * 5.1 + k * 2.7);
                    Vec3 to = at.add(Math.cos(a) * seg * open, 0, Math.sin(a) * seg * open);
                    float w0 = 0.55f - 0.11f * k;
                    strip(pose, vc, cam, at, to.lerp(at, -0.4), w0, 0.86f, 0.82f, 1f, 0.95f * lines);
                    strip(pose, vc, cam, at, to.lerp(at, -0.4), w0 * 3.4f, 0.55f, 0.42f, 0.95f, 0.28f * lines);
                    if (k == 1) strip(pose, vc, cam, at, at.add(Math.cos(a + 0.9) * seg * 0.8 * open, 0, Math.sin(a + 0.9) * seg * 0.8 * open), 0.22f, 0.8f, 0.74f, 1f, 0.7f * lines);
                    at = to;
                }
            }
            endNoFog(buf);
        }
        if (rise < 0 || mc.level.getBlockState(Layout.NEEDLE.above(8)).isSolid()) return;
        if (needleShape == null) {
            java.util.List<Object[]> l = new java.util.ArrayList<>();
            com.ohm.campaign.SceneBuilder.needleShape((p, st) -> l.add(new Object[] {p, st}), new java.util.Random(com.ohm.campaign.SceneBuilder.NEEDLE_SEED));
            // Só a casca: o miolo do fuste nunca aparece e não precisa ser desenhado a cada quadro.
            java.util.Set<BlockPos> all = new java.util.HashSet<>();
            for (Object[] o : l) all.add((BlockPos) o[0]);
            l.removeIf(o -> java.util.Arrays.stream(net.minecraft.core.Direction.values()).allMatch(d -> all.contains(((BlockPos) o[0]).relative(d))));
            needleShape = l;
        }
        BlockRenderDispatcher br = mc.getBlockRenderer();
        BlockState stone = com.ohm.registry.OhmBlocks.AETHARI_STONE.get().defaultBlockState();
        BlockPos c = Layout.NEEDLE;
        for (Object[] o : needleShape) {
            BlockPos p = (BlockPos) o[0];
            BlockState st = (BlockState) o[1];
            int dy = p.getY() - c.getY();
            double r = Math.hypot(p.getX() - c.getX(), p.getZ() - c.getZ());
            float delay = (float) (r * 0.03 + dy * 0.011);
            float k = Mth.clamp((rise - delay) / 0.3f, 0, 1);
            if (k <= 0) continue;
            float e = k * k * (3 - 2 * k);
            double off = -(1 - e) * (2.5 + dy * 0.6);
            // As inscrições só aparecem quando a placa trava no lugar.
            BlockState show = k < 1 && !st.is(stone.getBlock()) ? stone : st;
            pose.pushPose();
            pose.translate(p.getX() - cam.x, p.getY() + off - cam.y, p.getZ() - cam.z);
            br.renderSingleBlock(show, pose, buf, 0xF000F0, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        buf.endBatch();
        // 0.8.0: as inscrições acendem da base ao topo depois que a placa trava (a frente de luz tem um clarão curto).
        float ink = Cinema.inscriptions(pt);
        if (ink < 0) return;
        VertexConsumer gv = buf.getBuffer(RenderType.lightning());
        BlockState carved = com.ohm.registry.OhmBlocks.AETHARI_CARVED.get().defaultBlockState();
        float front = ink * 50;
        for (Object[] o : needleShape) {
            BlockState st = (BlockState) o[1];
            boolean core = st.is(com.ohm.registry.OhmBlocks.AETHARI_CORE.get());
            if (!core && !st.is(carved.getBlock())) continue;
            BlockPos p = (BlockPos) o[0];
            float past = front - (p.getY() - c.getY());
            if (past < 0) continue;
            float flare = Math.max(0, 1 - past / 5f);
            pose.pushPose();
            pose.translate(p.getX() + 0.5 - cam.x, p.getY() + 0.5 - cam.y, p.getZ() + 0.5 - cam.z);
            glowCube(pose, gv, 0.52f, 0.72f, 0.6f, 1f, 0.22f + 0.5f * flare);
            if (core || flare > 0) glowCube(pose, gv, core ? 1.6f : 0.7f + 0.3f * flare, 0.82f, 0.74f, 1f, core ? 0.35f : 0.25f * flare);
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
