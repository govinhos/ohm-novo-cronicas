package com.ohm.client.hud;

import com.ohm.entity.Survivor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Retrato do falante no balão de fala (0.6.1, documento 006): o próprio modelo 3D do personagem,
 * enquadrado no rosto, com pele, cabelo e acessórios — inclusive os escolhidos pelo jogador no editor.
 */
public final class Portrait {
    public static final int SIZE = 36;
    /** Verdadeiro enquanto o retrato está sendo desenhado (o corpo do jogador não deve sumir aqui). */
    public static boolean drawing;

    private Portrait() {}

    /** Quem está falando: o jogador, o interlocutor da conversa, ou o sobrevivente cujo papel dá nome à fala. */
    public static LivingEntity speaker(String key, int partner) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || key == null || key.isEmpty()) return null;
        if (key.equals("%jogador")) return mc.player;
        String role = key.substring(key.lastIndexOf('.') + 1);
        LivingEntity best = null;
        double bd = 30 * 30;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof Survivor s && s.role().id.equals(role)) {
                double d = s.distanceToSqr(mc.player);
                if (d < bd) {
                    bd = d;
                    best = s;
                }
            }
        }
        if (best == null && partner >= 0 && mc.level.getEntity(partner) instanceof LivingEntity le) best = le;
        return best;
    }

    /** Desenha o rosto de e num quadro SIZE x SIZE com canto em (x, y). */
    public static void draw(GuiGraphics g, int x, int y, LivingEntity e, float alpha) {
        int frame = Subtitles.alpha(0xC5904B, alpha), back = Subtitles.alpha(0x1A1410, alpha * 0.9f);
        g.fill(x - 1, y - 1, x + SIZE + 1, y + SIZE + 1, frame);
        g.fill(x, y, x + SIZE, y + SIZE, back);
        if (e == null || alpha < 0.2f) return;
        float bodyRot = e.yBodyRot, yRot = e.getYRot(), xRot = e.getXRot(), headO = e.yHeadRotO, head = e.yHeadRot;
        e.yBodyRot = 200;
        e.setYRot(200);
        e.setXRot(0);
        e.yHeadRot = e.getYRot();
        e.yHeadRotO = e.getYRot();
        float scale = 58f / Math.max(1.0f, e.getBbHeight());
        g.enableScissor(x, y, x + SIZE, y + SIZE);
        Quaternionf rot = new Quaternionf().rotateZ((float) Math.PI);
        drawing = true;
        try {
            InventoryScreen.renderEntityInInventory(g, x + SIZE / 2f, y + SIZE / 2f + 4, scale,
                    new Vector3f(0, e.getEyeHeight() + 0.02f, 0), rot, null, e);
        } finally {
            drawing = false;
        }
        g.disableScissor();
        e.yBodyRot = bodyRot;
        e.setYRot(yRot);
        e.setXRot(xRot);
        e.yHeadRotO = headO;
        e.yHeadRot = head;
    }
}
