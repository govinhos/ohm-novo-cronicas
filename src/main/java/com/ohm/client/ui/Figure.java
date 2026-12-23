package com.ohm.client.ui;

import com.ohm.creature.Creatures;
import com.ohm.entity.Devorador;
import com.ohm.registry.OhmEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Corpo de uma criatura dentro de um quadro (0.9.2): o mesmo modelo do mundo, parado. Usado pela Arena e pelo Bestiário. */
public final class Figure {
    private Figure() {}

    /** @param profile id em {@link Creatures}; nulo é o boneco de treino */
    public static LivingEntity of(String profile) {
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        LivingEntity e = profile == null ? OhmEntities.BONECO.get().create(level) : switch (profile) {
            case Creatures.SILEX, Creatures.SILEX_PROLOGUE -> OhmEntities.RASTEJANTE.get().create(level);
            case Creatures.BOAR -> OhmEntities.JAVALI.get().create(level);
            case Creatures.HERON -> OhmEntities.GARCA.get().create(level);
            case Creatures.DEVOURER, Creatures.DEVOURER_YARD -> OhmEntities.DEVORADOR.get().create(level);
            default -> null;
        };
        if (e instanceof Devorador d) d.asMemory(BlockPos.ZERO, 0, 0, 1); // de pé, sem a cena de entrada
        if (e != null) { e.setYRot(0); e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = 0; }
        return e;
    }

    public static void draw(GuiGraphics g, LivingEntity e, int x, int y, int w, int h, int rule) {
        g.fill(x, y, x + w, y + h, 0x90080A10);
        g.renderOutline(x, y, w, h, rule);
        if (e == null || h <= 24) return;
        float size = Math.min((h - 10) / e.getBbHeight(), (w - 12) / (e.getBbWidth() * 1.5f));
        g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);
        InventoryScreen.renderEntityInInventory(g, x + w / 2f, y + h - 6, size, new Vector3f(), new Quaternionf().rotationXYZ(0.2f, (float) Math.toRadians(35), (float) Math.PI), null, e);
        g.disableScissor();
    }
}
