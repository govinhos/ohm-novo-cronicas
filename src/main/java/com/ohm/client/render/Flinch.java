package com.ohm.client.render;

import com.mojang.math.Axis;
import com.ohm.OhmMod;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/**
 * 0.10.15: o corpo atingido cede para onde o golpe corria e volta. Só o desenho inclina; empurrão e altura são do servidor ({@code combat/Aerial}).
 * Onde o modelo tem juntas próprias ({@link Joints}, 0.10.17) sobra só uma parte dele.
 * No chão gira pelos pés, no ar pelo meio do corpo. Leve, couraçado e chefe cedem quantias diferentes.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Flinch {
    private static final float LIFE = 12;
    private static final float[] MOST = {17, 8, 3.5f};

    private record Blow(Vector3f axis, float angle, float lift, long at) {}

    private static final Map<Integer, Blow> blows = new HashMap<>();

    private static int last = -1;
    private static long lastAt;

    private Flinch() {}

    /** Quem apanhou por último, há menos de dois segundos e perto de quem joga; a câmera do ar o mantém no quadro. */
    public static LivingEntity target() {
        LivingEntity held = com.ohm.client.Airborne.target();
        if (held != null) return held;
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || last < 0 || mc.level.getGameTime() - lastAt > 40) return null;
        return mc.level.getEntity(last) instanceof LivingEntity e && e.isAlive() && e.distanceToSqr(mc.player) < 100 ? e : null;
    }

    static void hit(int id, Vec3 way, float hard, int kind) {
        var level = Minecraft.getInstance().level;
        if (level == null || !Float.isFinite(hard)) return;
        long now = level.getGameTime();
        blows.values().removeIf(b -> now - b.at > LIFE);
        last = id;
        lastAt = now;
        Vec3 flat = new Vec3(way.x, 0, way.z), axis = flat.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0).cross(flat).normalize();
        float side = (float) Math.min(1, flat.length() + 0.35);
        blows.put(id, new Blow(axis.toVector3f(), MOST[Math.max(0, Math.min(2, kind))] * hard * side, (float) way.y, now));
    }

    /** O giro deste quadro, ou null. */
    private static Quaternionf turn(LivingEntity e, float partial) {
        Blow b = blows.get(e.getId());
        if (b == null) return null;
        float t = e.level().getGameTime() - b.at + partial;
        if (t < 0 || t > LIFE) return null;
        float in = Math.min(1, t / 1.5f), k = in * (float) (Math.exp(-t / 4.0) * Math.cos(t * 0.5)) * (1 - t / LIFE);
        return Axis.of(b.axis).rotationDegrees(b.angle * (Joints.jointed(e) ? 0.4f : 1) * (e.onGround() ? 1 : 1.7f) * k * (b.lift < -0.5f ? 1.3f : 1));
    }

    private static double pivot(LivingEntity e) { return e.onGround() ? 0 : e.getBbHeight() * 0.5; }

    @SubscribeEvent
    public static void before(RenderLivingEvent.Pre<?, ?> event) { lean(event, false); }

    /** Desfaz o giro: sombra e fogo são desenhados depois, na mesma pilha. */
    @SubscribeEvent
    public static void after(RenderLivingEvent.Post<?, ?> event) { lean(event, true); }

    private static void lean(RenderLivingEvent<?, ?> event, boolean back) {
        if (blows.isEmpty()) return;
        LivingEntity e = event.getEntity();
        Quaternionf q = turn(e, event.getPartialTick());
        if (q == null) return;
        double y = pivot(e);
        event.getPoseStack().translate(0, y, 0);
        event.getPoseStack().mulPose(back ? q.conjugate() : q);
        event.getPoseStack().translate(0, -y, 0);
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { blows.clear(); last = -1; }
}
