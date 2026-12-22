package com.ohm.client.render;

import com.ohm.compat.EpicFightBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** 0.8.0 (doc 018 §1): marca do alvo travado, presa a ele no mundo. A mira do centro da tela não muda por causa dela. */
final class LockMark {
    private LockMark() {}

    static Entity target() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !com.ohm.client.ClientState.inCampaign() || mc.options.hideGui) return null;
        return EpicFightBridge.lockTarget() instanceof LivingEntity e && e.isAlive() && e != mc.player ? e : null;
    }

    /** Quatro cunhas em volta do peito, viradas para a lente. */
    static void draw(Telegraph.Pen pen, Entity e, float pt, float time) {
        Vec3 c = e.getPosition(pt).add(0, e.getBbHeight() * 0.62, 0);
        double r = Mth.clamp(e.getBbWidth() * 0.62, 0.45, 1.5) + 0.03 * Math.sin(time * 0.15);
        Vec3 to = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(c).normalize();
        Vec3 right = to.cross(new Vec3(0, 1, 0)).normalize(), up = right.cross(to).normalize(), at = c.add(to.scale(e.getBbWidth() * 0.6));
        for (int i = 0; i < 4; i++) {
            double a = Math.PI / 4 + i * Math.PI / 2;
            Vec3 d = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
            pen.tube(at.add(d.scale(r)), at.add(d.scale(r * 1.35)), 0.02, 0.075, 0x080B12, 0.7f, 0);
            pen.tube(at.add(d.scale(r)), at.add(d.scale(r * 1.32)), 0.008, 0.045, 0xF5ECD8, 0.95f, 0.02);
        }
    }
}
