package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ohm.OhmMod;
import com.ohm.combat.Arms;
import com.ohm.combat.Javelin;
import com.ohm.compat.EpicFightPose;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.Map;

/**
 * 0.10.24: a lança fora da mão, com o próprio modelo do item: voa, fica cravada no corpo ou na parede e volta girando. As fases e os números vêm de
 * {@link Javelin}; aqui só se repete a conta. Presa em alguém, ela anda e vira com ele e treme como madeira que acabou de entrar.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class JavelinView {
    /** Quanto a ponta entra no corpo e na parede, em blocos. */
    private static final double SUNK = 0.42, STUCK = 0.28;
    /** Altura do meio da empunhadura no modelo. */
    private static final double GRIP = 6;
    private static final Vec3 UP = new Vec3(0, 1, 0);

    private static final class Spear {
        int phase, born, ticks, target;
        Vec3 at, way, hand;
        /** Onde ela apareceu por último: se o corpo some, é ali que fica até a volta. */
        Vec3 last;
        double fall;
        float yaw;
        ItemStack stack = ItemStack.EMPTY;
        /** Medidas do modelo: onde a ponta está e o tamanho com que a mão a segura. */
        double tip = 28;
        float size = 1.2f;
    }

    private static final Map<Integer, Spear> all = new HashMap<>();
    private static int now;

    private JavelinView() {}

    /** A lança deste jogador está fora da mão? */
    public static boolean away(int who) { return !all.isEmpty() && all.containsKey(who); }
    /** E ainda voa para a frente, neste arremesso? O rastro pergunta. */
    public static boolean flying(int who) { Spear s = all.get(who); return s != null && s.phase == Javelin.FLY; }

    static void clear() { all.clear(); }

    static void receive(float[] v) {
        int phase = (int) v[0], who = (int) v[1];
        if (phase == Javelin.GONE) { all.remove(who); return; }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !(level.getEntity(who) instanceof Player p)) return;
        Spear s = all.get(who);
        if (s == null) {
            all.put(who, s = new Spear());
            s.stack = p.getMainHandItem().copy();
            Arms.Profile arm = Arms.of(s.stack);
            if (arm == Arms.FAROL) { s.tip = 31.6; s.size = 1; }
            else if (s.stack.getOrDefault(com.ohm.equip.Loadout.TIP.get(), false)) s.tip = 32;
        }
        Vec3 at = new Vec3(v[2], v[3], v[4]);
        if (phase == Javelin.PIN) { s.ticks = Math.max(s.ticks, (int) v[10]); return; } // continua no corpo: só a cena da parede é nova
        s.phase = phase;
        s.born = now;
        s.at = at;
        s.way = new Vec3(v[5], v[6], v[7]);
        s.fall = v[8];
        s.target = (int) v[9];
        s.ticks = (int) v[10];
        if (phase == Javelin.FLY) { Vec3[] h = EpicFightPose.blade(p, false, 1, 1.3); s.hand = h == null || h[0].distanceToSqr(at) > 6 ? at : h[0]; }
        if (phase == Javelin.PREY && level.getEntity(s.target) instanceof LivingEntity e) { s.at = at.subtract(e.position()); s.yaw = e.yBodyRot; }
        else s.target = -1;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) return;
        now++;
        if (!all.isEmpty()) all.entrySet().removeIf(x -> mc.level == null || mc.level.getEntity(x.getKey()) == null || now - x.getValue().born > x.getValue().ticks + 30); // o fim se perdeu no caminho: ela não some da mão para sempre
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || all.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        PoseStack pose = event.getPoseStack();
        for (Map.Entry<Integer, Spear> x : all.entrySet()) if (mc.level.getEntity(x.getKey()) instanceof Player p) draw(mc, pose, buf, cam, p, x.getValue(), now - x.getValue().born + pt, pt);
        buf.endBatch();
    }

    private static void draw(Minecraft mc, PoseStack pose, MultiBufferSource buf, Vec3 cam, Player p, Spear s, float t, float pt) {
        Vec3 at, d;
        double hold = s.tip; // a altura do modelo que fica em {@code at}
        switch (s.phase) {
            case Javelin.FLY -> {
                float k = Math.min(t, s.ticks);
                at = s.at.add(s.way.scale(k)).add(0, -s.fall * k * (k - 1) / 2, 0);
                d = s.way.add(0, -s.fall * k, 0).normalize();
                if (k < 4) at = at.add(s.hand.subtract(s.at).scale(1 - Mth.smoothstep(k / 4))); // os primeiros quadros saem de onde a mão estava
            }
            case Javelin.PREY -> {
                d = s.way;
                if (mc.level.getEntity(s.target) instanceof LivingEntity e) {
                    float turn = -(Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot) - s.yaw) * Mth.DEG_TO_RAD;
                    at = s.last = s.at.yRot(turn).add(e.getPosition(pt));
                    d = d.yRot(turn);
                } else if (s.last == null) return;
                else at = s.last;
                at = at.add(d.scale(SUNK));
                d = quiver(d, t, 0.13);
            }
            case Javelin.WALL -> { at = s.at.add(s.way.scale(STUCK)); d = quiver(s.way, t, 0.18); }
            default -> { // de volta: arranca, sobe um pouco e gira duas vezes até o cabo bater na mão
                float k = Mth.clamp(t / Math.max(1, s.ticks), 0, 1), run = k * k * (3 - 2 * k) * 0.6f + k * 0.4f;
                Vec3[] h = EpicFightPose.blade(p, false, pt, 0, 1);
                Vec3 hand = h == null ? p.getPosition(pt).add(0, 1.4, 0) : h[0], axis = h == null ? UP : h[1].subtract(h[0]).normalize();
                Vec3 from = s.at.subtract(s.way.scale(1.1)), go = hand.subtract(from);
                at = from.lerp(hand, run).add(0, Math.sin(Math.PI * k) * (0.35 + 0.06 * go.length()), 0);
                Vec3 flat = new Vec3(go.x, 0, go.z);
                flat = flat.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : flat.normalize();
                double a = Math.atan2(s.way.y, s.way.x * flat.x + s.way.z * flat.z) + run * Math.PI * 4; // de ponta a ponta, no plano da volta
                d = flat.scale(Math.cos(a)).add(0, Math.sin(a), 0);
                float near = Mth.clamp((k - 0.78f) / 0.22f, 0, 1);
                d = d.scale(1 - near).add(axis.scale(near));
                d = d.lengthSqr() < 1e-4 ? axis : d.normalize();
                hold = GRIP;
            }
        }
        pose.pushPose();
        pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
        pose.mulPose(new Quaternionf().rotationTo(0, 1, 0, (float) d.x, (float) d.y, (float) d.z));
        if (s.phase == Javelin.FLY) pose.mulPose(new Quaternionf().rotationY(t * 0.9f)); // gira no próprio eixo
        pose.scale(s.size, s.size, s.size);
        pose.translate(0, -(hold - 8) / 16, 0);
        int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(at.subtract(d.scale(0.8))));
        mc.getItemRenderer().renderStatic(s.stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buf, mc.level, 0); // sem portador: a figura escondida é só a da mão
        pose.popPose();
    }

    /** A haste vibra em volta de onde a ponta está presa e assenta em meio segundo. */
    private static Vec3 quiver(Vec3 d, float t, double most) {
        double a = most * Math.exp(-0.24 * t) * Math.sin(t * 2.3);
        Vec3 up = Math.abs(d.y) > 0.95 ? new Vec3(1, 0, 0) : UP.subtract(d.scale(d.y)).normalize();
        return d.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
    }
}
