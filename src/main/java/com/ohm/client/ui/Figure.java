package com.ohm.client.ui;

import com.ohm.creature.Creatures;
import com.ohm.entity.Colosso;
import com.ohm.entity.Devorador;
import com.ohm.entity.Manso;
import com.ohm.registry.OhmEntities;
import com.ohm.yard.Arena;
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

    /** Criatura da Arena: os animais mansos não têm perfil de golpes, então vêm pelo tipo. */
    public static LivingEntity of(Arena.Creature c) {
        var type = switch (c) { case MULA -> OhmEntities.MULA.get(); case CABRA -> OhmEntities.CABRA.get(); case CERVO -> OhmEntities.CERVO.get(); default -> null; };
        if (type == null) return of(c.species() == null ? null : c.species().id());
        var level = Minecraft.getInstance().level;
        return level == null ? null : front(type.create(level));
    }

    /** @param profile id em {@link Creatures}; nulo é o boneco de treino */
    public static LivingEntity of(String profile) {
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        LivingEntity e = profile == null ? OhmEntities.BONECO.get().create(level) : switch (profile) {
            case Creatures.SILEX, Creatures.SILEX_PROLOGUE -> OhmEntities.RASTEJANTE.get().create(level);
            case Creatures.BOAR -> OhmEntities.JAVALI.get().create(level);
            case Creatures.HERON -> OhmEntities.GARCA.get().create(level);
            case Creatures.COPPER -> OhmEntities.DORSO.get().create(level);
            case Creatures.COPPER_CHIEF -> { var d = OhmEntities.DORSO.get().create(level); if (d != null) d.asChief(); yield d; }
            case Creatures.WHEEL -> OhmEntities.RODA.get().create(level);
            case Creatures.BELL -> OhmEntities.BADALO.get().create(level);
            case Creatures.EZRAN -> OhmEntities.EZRAN.get().create(level);
            case Creatures.IVEN -> OhmEntities.IVEN.get().create(level);
            case Creatures.DEVOURER, Creatures.DEVOURER_YARD -> OhmEntities.DEVORADOR.get().create(level);
            default -> null;
        };
        if (e instanceof Devorador d) d.asMemory(BlockPos.ZERO, 0, 0, 1); // de pé, sem a cena de entrada
        return front(e);
    }

    private static LivingEntity front(LivingEntity e) {
        if (e != null) { e.setYRot(0); e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = 0; }
        return e;
    }

    /** Blocos que cabem no quadro do viajante: o povo mais alto com chifres. Escala fixa, para os corpos se compararem. */
    private static final float TALLEST = 2.5f;

    /** O viajante como está vestido, de frente com {@code turn} = 0 (graus). O giro é do quadro; a pose do corpo volta como estava. */
    public static void traveller(GuiGraphics g, LivingEntity e, int x, int y, int w, int h, float turn, int rule) {
        g.fill(x, y, x + w, y + h, 0x90080A10);
        g.renderOutline(x, y, w, h, rule);
        if (e == null || h <= 24) return;
        float body = e.yBodyRot, bodyO = e.yBodyRotO, head = e.yHeadRot, headO = e.yHeadRotO, yaw = e.getYRot(), yawO = e.yRotO, pitch = e.getXRot(), pitchO = e.xRotO;
        e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = e.yRotO = 180;
        e.setYRot(180);
        e.setXRot(0);
        e.xRotO = 0;
        g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);
        try {
            InventoryScreen.renderEntityInInventory(g, x + w / 2f, y + h - 8, Math.min((h - 14) / TALLEST, w / 1.5f), new Vector3f(),
                    new Quaternionf().rotationXYZ(0, (float) Math.toRadians(turn), (float) Math.PI), null, e);
        } finally {
            g.disableScissor();
            e.yBodyRot = body;
            e.yBodyRotO = bodyO;
            e.yHeadRot = head;
            e.yHeadRotO = headO;
            e.setYRot(yaw);
            e.yRotO = yawO;
            e.setXRot(pitch);
            e.xRotO = pitchO;
        }
    }

    public static void draw(GuiGraphics g, LivingEntity e, int x, int y, int w, int h, int rule) {
        g.fill(x, y, x + w, y + h, 0x90080A10);
        g.renderOutline(x, y, w, h, rule);
        if (e == null || h <= 24) return;
        float tall = e.getBbHeight(), wide = e.getBbWidth() * 1.5f;
        if (e instanceof Colosso c) { tall = (float) c.figure()[1]; wide = (float) c.figure()[0]; } // a caixa de colisão é só o tronco
        else if (e instanceof Manso m) { tall = (float) m.kind.tall; wide = 2.2f; }
        float size = Math.min((h - 10) / tall, (w - 12) / wide);
        g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);
        InventoryScreen.renderEntityInInventory(g, x + w / 2f, y + h - 6, size, new Vector3f(), new Quaternionf().rotationXYZ(0.2f, (float) Math.toRadians(35), (float) Math.PI), null, e);
        g.disableScissor();
    }
}
