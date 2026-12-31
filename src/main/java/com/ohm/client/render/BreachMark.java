package com.ohm.client.render;

import com.ohm.OhmMod;
import com.ohm.client.SampleInput;
import com.ohm.client.cinema.Cinema;
import com.ohm.combat.Breach;
import com.ohm.combat.Poised;
import com.ohm.entity.Fera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 0.10.51 (orientação 069): a postura quebrada que ainda espera a ruptura, desenhada no corpo dela: um losango fendido, de latão e marfim, que se fecha com o
 * tempo da quebra. Não usa a forma nem a cor de nenhum golpe. O que já recebeu o golpe perde a marca na hora.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class BreachMark {
    private static final List<LivingEntity> open = new ArrayList<>();
    /** Quem já foi rompido nesta quebra: sai daqui quando a postura volta. */
    private static final Map<Integer, LivingEntity> torn = new HashMap<>();
    /** Ticks que faltam para a lente voltar, e quantos ela leva. */
    private static int lens;
    private static final int HOLD = 14;

    private BreachMark() {}

    static boolean any() { return !open.isEmpty(); }

    /** Quanto a lente está perto do golpe (0 a 1). */
    public static float close(float pt) {
        if (lens <= 0 || Cinema.comfort() < 0.05f) return 0;
        float t = 1 - (lens - pt) / HOLD;
        return Mth.clamp(t < 0.18f ? t / 0.18f : 1 - (t - 0.45f) / 0.55f, 0, 1);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) return;
        if (lens > 0) lens--;
        open.clear();
        if (mc.level == null || mc.player == null || !SampleInput.on()) return;
        torn.values().removeIf(e -> e.isRemoved() || !(e instanceof Poised p) || !p.broken());
        for (var e : mc.level.entitiesForRendering())
            if (e instanceof LivingEntity l && e instanceof Poised p && l.isAlive() && p.broken() && !torn.containsKey(e.getId()) && e.distanceToSqr(mc.player) < 24 * 24) open.add(l);
    }

    /** {@code v}: os dados de {@code WeaponFx.BREACH}. */
    static void receive(float[] v) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        int phase = (int) v[8];
        if (mc.level.getEntity((int) v[1]) instanceof LivingEntity foe) {
            if (phase == Breach.RUPTURE) { torn.put(foe.getId(), foe); open.remove(foe); }
            Vec3 way = new Vec3(v[5], 0, v[7]);
            int mass = com.ohm.creature.Rank.of(foe).mass();
            boolean small = phase >= Breach.FLANK;
            float hard = phase == Breach.AFTER ? 1.0f : small ? 1.4f : 2.6f;
            Flinch.hit(foe.getId(), way, hard, mass);
            for (int i = 0; i < (small ? 1 : 3); i++) Joints.hit(foe.getId(), way, hard, mass, i == 1 ? 0 : 1, 0.6f);
        }
        if (mc.player == null || mc.player.getId() != (int) v[0] || phase >= Breach.FLANK) return;
        Vec3 at = new Vec3(v[2], v[3], v[4]);
        lens = HOLD;
        if (phase == Breach.MEET) Impact.clash(2, at, new Vec3(-v[5], 0, -v[7]), 1); // as duas forças param uma na outra, como no aparo que fecha
        ImpactFrames.start(2, at);
    }

    static void draw(Telegraph.Pen pen, float pt) {
        Minecraft mc = Minecraft.getInstance();
        for (LivingEntity e : open) {
            float left = e instanceof Fera f ? 1 - Mth.clamp(f.stateAge(pt) / Math.max(1, f.breakTicks()), 0, 1) : 1;
            Vec3 c = e.getPosition(pt).add(0, e.getBbHeight() * 0.55, 0), to = mc.gameRenderer.getMainCamera().getPosition().subtract(c).normalize();
            Vec3 right = to.cross(new Vec3(0, 1, 0)).normalize(), up = right.cross(to).normalize(), at = c.add(to.scale(e.getBbWidth() * 0.62));
            double r = Mth.clamp(e.getBbWidth() * 0.42, 0.34, 0.95) * (0.55 + 0.45 * left), gap = 0.10 + 0.02 * Math.sin((mc.player.tickCount + pt) * 0.35);
            for (int h = -1; h <= 1; h += 2) { // duas metades afastadas: a fenda no meio é o lugar do golpe
                Vec3 o = at.add(right.scale(h * gap)), top = o.add(up.scale(r * 1.25)), low = o.subtract(up.scale(r * 1.25)), out = o.add(right.scale(h * r * 0.8));
                pen.tube(top, out, 0.03, 0.075, 0x080B12, 0.75f, 0);
                pen.tube(low, out, 0.03, 0.075, 0x080B12, 0.75f, 0);
                pen.tube(top, out, 0.010, 0.042, 0xE6D3A0, 0.95f, 0.02);
                pen.tube(low, out, 0.010, 0.042, 0xE6D3A0, 0.95f, 0.02);
            }
            Vec3 fill = up.scale(r * 1.1 * left); // o fio do meio encurta com o tempo que resta
            pen.tube(at.subtract(fill), at.add(fill), 0.012, 0.030, 0xF8F0DE, 0.95f, 0.03);
        }
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { open.clear(); torn.clear(); lens = 0; }
}
