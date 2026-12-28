package com.ohm.client.vfx;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Nhar do novo combate (0.10.14): a matéria é osso, rasgo e sombra, e toda cena acompanha uma peça do Blockbench ({@code client/render/NharBody}).
 * Desde a 0.10.46 cada cena é receita ({@code vfx/cenas/nhar_*.json}); aqui só se escolhe qual, onde e com que tamanho. Áreas e ticks são os de
 * {@code combat/NharFour}.
 */
final class NharScenes {
    private static final int BONE = 0xF1E6CC;

    private NharScenes() {}

    static void play(int k, int phase, Vec3 at, Vec3 b, Vec3 d, double a, float life, int id, Entity e) {
        if (phase == 9) { cast(k == 22 ? "presagio_mortos" : "presagio", at, d, 1, life, id, k == 22 ? null : e); return; }
        switch (k) {
            case 19 -> { if (phase == 0) cast("garras", at, d, a, life, id, e); else cast("garra_eco", at, d, 1, life, id, null); }
            case 20 -> {
                if (phase == 0) cast("ossatura", at, d, a, life, id, null);
                else cast(a > 0 ? "ossatura_dir" : a < 0 ? "ossatura_esq" : "ossatura_quatro", at.add(b), d, 1, life, id, null);
            }
            case 21 -> {
                if (phase == 0) cast("carapaca", at, d, 1, life, id, e);
                else if (phase == 1) cast("carapaca_golpe", at, d, a, life, id, e);
                else cast("carapaca_estoura", at, d, a, life, id, null);
            }
            case 22 -> {
                cast("morto", at, d, Math.max(1, b.length()), a, id, null);
                if (phase == 2) cast("mortos_fim", at.add(b), d, 3.4, a, id + 1, null); // o do meio traz a batida dos cinco
            }
            default -> {
                switch (phase) {
                    case 8 -> cast("primordial_preparo", at, d, 1, life, id, null);
                    case 0 -> cast("primordial_rugido", at, d, a, life, id, null);
                    case 1, 2 -> cast(phase == 1 ? "fera_dir" : "fera_esq", at, d, 1, a, id, e);
                    case 3 -> cast("fera_esmaga", at.add(d.scale(2.6)), d, 3.4, a, id, null);
                    case 4 -> cast("fera_bote", at.add(d.scale(1.2)), d, 4.2, a, id, null);
                    case 5 -> cast("fera_sacrificio", at, d, a, life, id, null);
                    default -> cast("fera_volta", at, d, 1, life, id, e);
                }
            }
        }
    }

    private static void cast(String name, Vec3 at, Vec3 d, double k, double t, int id, Entity who) { Recipe.play("nhar_" + name, at, d, k, t, id, Soil.dust(at), BONE, who); }
}
