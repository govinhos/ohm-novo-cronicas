package com.ohm.client.render.art;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Atlas de materiais (0.6.0). Cada material é um retângulo com padrão contínuo na textura;
 * um cubo aponta o texOffs para dentro dele e recebe o material inteiro, sem UV feito à mão.
 * As posições são as mesmas de tools/gen_art.py.
 *
 * Os modelos montados com este ajudante usam y PARA CIMA, em pixels (1/16 de bloco), com origem no chão.
 */
public final class Mat {
    // carruagem.png (512x512): carruagem, cavalos e condutor
    public static final int[] WOOD = {0, 0, 256, 100}, CANVAS = {256, 0, 256, 100},
            WOOD_DARK = {0, 100, 256, 100}, CANVAS_IN = {256, 100, 256, 100},
            WHEEL = {0, 200, 128, 64}, IRON = {128, 200, 64, 64}, BRASS = {192, 200, 64, 32}, GLASS = {192, 232, 64, 32},
            LEATHER = {256, 200, 64, 64}, ROPE = {320, 200, 64, 32}, RED = {320, 232, 64, 32},
            CRATE = {384, 200, 64, 64}, BARREL = {448, 200, 64, 64},
            SACK = {0, 264, 64, 64}, STRAW = {64, 264, 64, 64}, EMBLEM = {128, 264, 64, 64}, BLANKET = {192, 264, 64, 64},
            COAT = {256, 264, 64, 64}, SKIN = {320, 264, 64, 32}, HAIR = {320, 296, 64, 32},
            SCARF = {384, 264, 64, 64}, HAT = {448, 264, 64, 64},
            COAT_HORSE = {0, 328, 128, 100}, MANE = {128, 328, 64, 64}, HOOF = {192, 328, 64, 32}, FEATHER = {192, 360, 64, 32},
            HARNESS = {256, 328, 64, 64}, BRASS_DARK = {320, 328, 64, 32}, EYE = {320, 360, 32, 32}, MUZZLE = {352, 360, 32, 32},
            BLAZE = {384, 328, 64, 64}, BOOTS = {448, 328, 64, 64},
            CLOAK_TEAL = {128, 392, 64, 64}, WINE = {192, 392, 64, 64}, CURLS = {256, 392, 64, 32},
            CAPE_GREEN = {320, 392, 64, 64}, BEARD = {256, 424, 64, 32};

    // devorador_ecos.png (512x256)
    public static final int[] BASALT = {0, 0, 256, 128}, BASALT_PLATE = {256, 0, 256, 128},
            CLAY = {0, 128, 128, 64}, EARTH = {128, 128, 128, 64}, MEMBRANE = {256, 128, 128, 64},
            FLINT = {384, 128, 128, 64}, IVORY = {0, 192, 64, 32}, DISC = {64, 192, 64, 32},
            AMBER = {128, 192, 64, 32}, CRYSTAL = {192, 192, 64, 32}, INNER = {256, 192, 128, 64}, MOSS = {384, 192, 128, 64};

    private int count;
    private final String prefix;

    public Mat(String prefix) {
        this.prefix = prefix;
    }

    /** Cubo do material m, deslocado dentro do retângulo para variar o desenho entre peças. */
    public static CubeListBuilder cube(int[] m, int seed, float x, float y, float z, float w, float h, float d) {
        int bw = (int) Math.ceil(2 * (w + d)), bh = (int) Math.ceil(h + d);
        int su = Math.max(1, m[2] - bw), sv = Math.max(1, m[3] - bh);
        int h1 = (seed * 73 + 17) & 0x7fffffff, h2 = (seed * 151 + 5) & 0x7fffffff;
        return CubeListBuilder.create().texOffs(m[0] + h1 % su, m[1] + h2 % sv).addBox(x, y, z, w, h, d);
    }

    /** Peça sem rotação: caixa com canto em (x,y,z). */
    public PartDefinition box(PartDefinition p, int[] m, float x, float y, float z, float w, float h, float d) {
        int n = count++;
        return p.addOrReplaceChild(prefix + n, cube(m, n, x, y, z, w, h, d), PartPose.ZERO);
    }

    /** Peça girada em torno do pivô (px,py,pz); a caixa é relativa ao pivô. */
    public PartDefinition rot(PartDefinition p, int[] m, float px, float py, float pz, float rx, float ry, float rz,
                              float x, float y, float z, float w, float h, float d) {
        int n = count++;
        return p.addOrReplaceChild(prefix + n, cube(m, n, x, y, z, w, h, d), PartPose.offsetAndRotation(px, py, pz, rx, ry, rz));
    }

    /** Peça com nome (animada pelo modelo). */
    public static PartDefinition named(PartDefinition p, String name, int[] m, float px, float py, float pz, float rx, float ry, float rz,
                                       float x, float y, float z, float w, float h, float d) {
        return p.addOrReplaceChild(name, cube(m, name.hashCode(), x, y, z, w, h, d), PartPose.offsetAndRotation(px, py, pz, rx, ry, rz));
    }

    /** Grupo vazio (pivô) com nome. */
    public static PartDefinition group(PartDefinition p, String name, float px, float py, float pz, float rx, float ry, float rz) {
        return p.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offsetAndRotation(px, py, pz, rx, ry, rz));
    }
}
