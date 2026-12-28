package com.ohm.client.vfx;

import net.minecraft.world.phys.Vec3;

/**
 * Orun simples (0.10.13): uma cena por elemento e a dos quatro juntos. Desde a 0.10.46 cada cena é receita ({@code vfx/cenas/orun_*.json}), na
 * mesma matéria dos efeitos de Ezran. Aqui só se escolhe qual, com que tamanho e com que cor de chão. As áreas são as de {@code combat/OrunFour}.
 */
final class OrunScenes {
    private static final int LIGHT = 0xFFF4E0;

    private OrunScenes() {}

    static void play(int k, int phase, Vec3 at, Vec3 b, Vec3 d, double a, float life, int id) {
        double far = Math.max(0.5, b.length());
        boolean again = phase == 1; // o segundo tempo: a obra que ficou se solta
        String name = switch (k) {
            case 16 -> again ? "fogo_irrompe" : "fogo";
            case 17 -> again ? "agua_rebenta" : "agua";
            case 18 -> again ? "terra_lanca" : "terra";
            case 19 -> again ? "vento_fura" : "vento";
            default -> "quatro";
        };
        double size = switch (name) { case "agua_rebenta", "terra", "vento", "quatro" -> a; default -> far; };
        Recipe.play("orun_" + name, at, d, size, life, id, Soil.dust(at), LIGHT);
    }
}
