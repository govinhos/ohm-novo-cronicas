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

    /**
     * Fator vertical com que o renderizador desenha o corpo (0.6.2, doc 008): a caixa de colisão do jogador é
     * sempre 1,8, mas raça, altura e infância mudam o modelo. O rosto é procurado pelo modelo transformado.
     */
    static float modelScale(LivingEntity e) {
        com.ohm.profile.OhmProfile p = null;
        float extra = 1f;
        if (e instanceof Survivor s) p = com.ohm.client.render.SurvivorRenderer.profile(s);
        else if (e instanceof com.ohm.entity.Morador m) {
            p = com.ohm.client.render.MoradorRenderer.profile(m);
            if (m.job() == com.ohm.entity.Morador.Job.CRIANCA) extra = 0.62f;
        } else if (e instanceof net.minecraft.world.entity.player.Player pl) {
            p = com.ohm.client.ClientState.profileOf(pl.getUUID());
        }
        float h = p == null ? 1f : com.ohm.profile.Catalog.heightScale(p);
        return 0.9375f * h * extra;
    }

    /** Desenha o rosto de e num quadro SIZE x SIZE com canto em (x, y). */
    public static void draw(GuiGraphics g, int x, int y, LivingEntity e, float alpha) {
        int frame = Subtitles.alpha(0xC5904B, alpha), back = Subtitles.alpha(0x1A1410, alpha * 0.9f);
        g.fill(x - 1, y - 1, x + SIZE + 1, y + SIZE + 1, frame);
        g.fill(x, y, x + SIZE, y + SIZE, back);
        if (e == null || alpha < 0.2f) return;
        float bodyRot = e.yBodyRot, yRot = e.getYRot(), xRot = e.getXRot(), headO = e.yHeadRotO, head = e.yHeadRot;
        float ms = modelScale(e);
        // Centro do rosto: a cabeça do modelo humanoide vai de 24 a 32 px (1,5–2,0 blocos) antes da escala do
        // renderizador; mira um pouco abaixo do meio (olhos), com cabelo e chapéu cabendo no quadro.
        float faceY = 1.72f * ms;
        // Escala do inventário em pixels de GUI por bloco: a cabeça (0,5 × ms) ocupa ~60 % do quadro.
        float scale = SIZE * 0.6f / (0.5f * ms);
        boolean ok = false;
        g.enableScissor(x, y, x + SIZE, y + SIZE);
        drawing = true;
        try {
            e.yBodyRot = 200;
            e.setYRot(200);
            e.setXRot(0);
            e.yHeadRot = e.getYRot();
            e.yHeadRotO = e.getYRot();
            Quaternionf rot = new Quaternionf().rotateZ((float) Math.PI);
            // renderEntityInInventory: translate(x,y) → scale(s,s,-s) → translate(vec) → rot. O vetor está em blocos,
            // já dentro da escala, e aponta para baixo na tela depois do giro: (0, faceY) põe o rosto no centro.
            InventoryScreen.renderEntityInInventory(g, x + SIZE / 2f, y + SIZE / 2f, scale,
                    new Vector3f(0, faceY, 0), rot, null, e);
            ok = true;
        } catch (RuntimeException ex) {
            com.ohm.OhmMod.LOGGER.debug("[OHM] retrato falhou: {}", ex.toString());
        } finally {
            drawing = false;
            g.disableScissor();
            e.yBodyRot = bodyRot;
            e.setYRot(yRot);
            e.setXRot(xRot);
            e.yHeadRotO = headO;
            e.yHeadRot = head;
        }
        if (!ok) {
            // Retrato alternativo identificável: inicial do nome sobre o fundo.
            String n = e.getName().getString();
            String c = n.isEmpty() ? "?" : n.substring(0, 1).toUpperCase();
            var f = Minecraft.getInstance().font;
            g.drawString(f, c, x + SIZE / 2 - f.width(c) / 2, y + SIZE / 2 - 4, Subtitles.alpha(0xE8D8B8, alpha), true);
        }
    }
}
