package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ohm.OhmMod;
import com.ohm.client.avatar.RaceFeatures;
import com.ohm.combat.WeaponFx;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * O frasco na mão esquerda de quem bebe (0.10.36, orientação 055). O corpo é o clipe {@code pocao_bebe} (tools/anim/pocao.py) e o tempo
 * vem do aviso do servidor ({@link WeaponFx#sip}): mudou um, confira o outro. A camada fica presa ao antebraço do Epic Fight
 * ({@link com.ohm.compat.EpicFightLooks}); no corpo do jogo, {@link Body} ergue o braço com os mesmos momentos.
 */
public final class Flask extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation SKIN = OhmMod.id("textures/entity/frasco.png");
    /** Segundos do clipe de 16 ticks em que o gargalo muda de rumo, e o rumo dele no antebraço (saída de pocao.py --medir). */
    private static final float[] TIMES = {0.13f, 0.24f, 0.34f, 0.46f, 0.74f, 0.90f, 1.06f};
    private static final Vector3f[] AXES = {new Vector3f(-0.11f, -0.21f, -0.97f), new Vector3f(0.78f, 0.59f, -0.20f), new Vector3f(0.04f, -0.65f, -0.76f), new Vector3f(-0.04f, -0.75f, -0.66f),
            new Vector3f(-0.04f, -0.75f, -0.66f), new Vector3f(0.74f, 0.58f, -0.36f), new Vector3f(-0.11f, -0.21f, -0.97f)};
    /** Quando aparece, a rolha sai, a dose começa e acaba, e o frasco volta ao cinto. */
    private static final float SHOWN = 0.09f, POP = 0.24f, FIRST = 0.40f, LAST = 0.76f, STOWED = 1.08f;
    /** Ligação do clipe com a pose anterior, em segundos; onde os dedos seguram, em blocos a partir do cotovelo e do ombro. */
    private static final float LINK = 0.06f, FINGERS = 0.37f, ARM = 0.64f;
    private static final int DROP = 5;
    private static ModelPart all;

    public Flask(PlayerRenderer parent) { super(parent); }

    static int life(WeaponMarks.Fx f) { return f.v[2] > 0 ? DROP : Math.round(f.v[1] / 16 * STOWED * 20 + 3); }

    private static WeaponMarks.Fx of(Entity e) {
        for (WeaponMarks.Fx f : WeaponMarks.alive()) if (f.kind == WeaponFx.SIP && (int) f.v[0] == e.getId()) return f;
        return null;
    }

    /** Segundo do clipe inteiro, para o gole de 16 ticks e para o curto. */
    private static float clock(WeaponMarks.Fx f, float pt) { return (WeaponMarks.age(f, pt) / 20 - LINK) * 16 / Math.max(1, f.v[1]); }

    private static float ease(float a, float b, float x) { float k = Mth.clamp((x - a) / (b - a), 0, 1); return k * k * (3 - 2 * k); }

    private static ModelPart model() {
        if (all != null) return all;
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("dose", CubeListBuilder.create().texOffs(16, 0).addBox(-1.5f, -1.5f, -1.5f, 3, 3, 3, new CubeDeformation(0.2f)), PartPose.offset(0, 1.5f, 0));
        root.addOrReplaceChild("aro", CubeListBuilder.create().texOffs(16, 8).addBox(-1.5f, -2.1f, -1.5f, 3, 1, 3, new CubeDeformation(-0.12f)), PartPose.ZERO);
        root.addOrReplaceChild("rolha", CubeListBuilder.create().texOffs(8, 12).addBox(-1, -1, -1, 2, 2, 2, new CubeDeformation(-0.22f)), PartPose.offset(0, -4.6f, 0));
        root.addOrReplaceChild("vidro", CubeListBuilder.create().texOffs(0, 0).addBox(-2, -0.5f, -2, 4, 4, 4, new CubeDeformation(0.05f))
                .texOffs(0, 8).addBox(-1.5f, -1.5f, -1.5f, 3, 1, 3).texOffs(0, 12).addBox(-1, -4.2f, -1, 2, 3, 2, new CubeDeformation(-0.15f)), PartPose.ZERO);
        return all = LayerDefinition.create(mesh, 32, 32).bakeRoot();
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, AbstractClientPlayer e, float limb, float amount, float pt, float age, float yaw, float pitch) {
        if (e.isInvisible() || WeaponMarks.alive().isEmpty()) return;
        WeaponMarks.Fx f = of(e);
        if (f == null) return;
        boolean dropped = f.v[2] > 0;
        float s = dropped ? 0.90f : clock(f, pt);
        if (s < SHOWN || s > STOWED) return;
        float size = dropped ? 1 - ease(DROP - 2, DROP, WeaponMarks.age(f, pt)) : Math.min(ease(SHOWN, SHOWN + 0.05f, s), 1 - ease(STOWED - 0.05f, STOWED, s));
        if (size < 0.05f) return;
        int i = 0;
        while (i < TIMES.length - 2 && s > TIMES[i + 1]) i++;
        Vector3f way = new Vector3f(AXES[i]).lerp(AXES[i + 1], ease(TIMES[i], TIMES[i + 1], s)).normalize();
        pose.pushPose();
        if (RaceFeatures.animated()) pose.translate(0, FINGERS, 0);
        else { getParentModel().leftArm.translateAndRotate(pose); pose.translate(1 / 16f, ARM, 0); }
        pose.mulPose(new Quaternionf().rotationTo(0, -1, 0, way.x, way.y, way.z));
        pose.scale(size, size, size);
        int overlay = LivingEntityRenderer.getOverlayCoords(e, 0);
        ModelPart m = model(), dose = m.getChild("dose"), cork = m.getChild("rolha");
        // A dose desce do bojo para o gargalo quando o frasco vira, e acaba com o último gole
        float left = dropped ? 1 : 1 - ease(FIRST, LAST, s), over = dropped ? 0 : ease(0.30f, 0.42f, s);
        dose.visible = left > 0.04f;
        dose.yScale = Math.max(0.04f, left);
        dose.y = Mth.lerp(over, 1.5f + 1.5f * (1 - left), 1.5f - 1.5f * (1 - left));
        float out = dropped ? 0 : ease(POP, POP + 0.10f, s);
        cork.visible = out < 1;
        cork.y = -4.6f - 5 * out;
        cork.x = 2.2f * out;
        cork.zRot = 2.4f * out;
        var solid = buf.getBuffer(RenderType.entityCutoutNoCull(SKIN));
        dose.render(pose, solid, light, overlay);
        m.getChild("aro").render(pose, solid, light, overlay);
        cork.render(pose, solid, light, overlay);
        m.getChild("vidro").render(pose, buf.getBuffer(RenderType.entityTranslucent(SKIN)), light, overlay);
        pose.popPose();
    }

    /** O corpo do jogo, quando não é o Epic Fight que desenha: o braço esquerdo leva o frasco à boca e a cabeça vai atrás. */
    public static final class Body extends PlayerModel<AbstractClientPlayer> {
        public Body(ModelPart root) { super(root, false); }

        @Override
        public void setupAnim(AbstractClientPlayer e, float limb, float amount, float age, float yaw, float pitch) {
            super.setupAnim(e, limb, amount, age, yaw, pitch);
            WeaponMarks.Fx f = WeaponMarks.alive().isEmpty() ? null : of(e);
            if (f == null || f.v[2] > 0) return;
            float s = clock(f, age - e.tickCount), up = ease(0.14f, 0.36f, s) * (1 - ease(0.78f, 1.02f, s)), back = ease(0.32f, 0.46f, s) * (1 - ease(0.74f, 0.88f, s));
            leftArm.xRot = Mth.lerp(up, leftArm.xRot, -1.95f);
            leftArm.yRot = Mth.lerp(up, leftArm.yRot, 0.45f);
            leftArm.zRot = Mth.lerp(up, leftArm.zRot, 0);
            head.xRot = Mth.lerp(back, head.xRot, -0.38f);
            hat.copyFrom(head);
            leftSleeve.copyFrom(leftArm);
        }
    }
}
