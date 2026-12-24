package com.ohm.client.vfx;

import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.BlendMode;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaDriver;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaPresets;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaShaders;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaTexture;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaTextures;
import com.ohm.OhmMod;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/**
 * Matéria: um pincel de textures/fx (tools/gen_fx.py) e o modo como ele pega a luz. A cor vem de cada cena, então duas cenas com o mesmo
 * pincel dividem o material e o desenho. Poucos modos de propósito: cada combinação de módulos é um shader a mais para compilar.
 */
final class Mats {
    enum Mode {
        /** Energia: soma luz e passa de branco, então floresce. */
        GLOW,
        /** Luz fraca, para véus largos que não podem esconder o inimigo. */
        VEIL,
        /** Pó, pedra, água, osso: recebe a luz do lugar. */
        BODY,
        /** Escuro que não depende da luz: vão, tinta, sombra. */
        VOID,
        /** Não tem cor: empurra a imagem que está atrás. */
        WARP
    }

    private static final Map<String, KilaMaterial> made = new HashMap<>();
    private static final int LIMIT = 96;
    static final String SPARK = "@fagulha", SMOKE = "@fumaca", MOTE = "@brilho", BLOCK = "@bloco:";

    private Mats() {}

    /** Algum shader nosso já compilou nesta sessão. */
    static boolean compiled() { return KilaShaders.compiledCount() > 0; }

    static KilaMaterial of(String brush, Mode mode) {
        if (made.size() > LIMIT) made.clear(); // só os blocos variam sem fim
        return made.computeIfAbsent(brush + mode, k -> make(brush, mode));
    }

    /** Pincéis que dão a volta ou correm; os de corte acabam nas pontas. */
    private static float[] run(String brush) {
        return switch (brush) {
            case "onda" -> new float[] {0.10f, 0};
            case "pressao" -> new float[] {0.06f, 0};
            case "coroa" -> new float[] {0.02f, 0};
            case "agua" -> new float[] {0.12f, 0.22f};
            case "tendao" -> new float[] {0.45f, 0};
            case "fumo" -> new float[] {0.16f, 0};
            case "dobra" -> new float[] {0.05f, 0};
            case "gelo" -> new float[] {0, 0};
            default -> null;
        };
    }

    private static KilaMaterial make(String brush, Mode mode) {
        if (brush.equals(SMOKE)) {
            KilaMaterial m = KilaPresets.EXPLOSION_SMOKE.create();
            m.color = HDRColor.white();
            m.lit.setEnable(false);
            return m;
        }
        KilaMaterial m = new KilaMaterial();
        m.doubleSided = true;
        m.worldLight = mode == Mode.BODY;
        ResourceLocation tex;
        if (brush.equals(SPARK)) tex = fx("risco");
        else if (brush.equals(MOTE)) tex = KilaTextures.GLOW;
        else if (brush.startsWith(BLOCK)) { tex = ResourceLocation.parse(brush.substring(BLOCK.length())); m.main.texture.nearest = true; }
        else tex = fx(brush);
        m.main.texture.texture = tex;
        float[] run = run(brush);
        if (run != null) m.main.texture.scroll(run[0], run[1]);
        else if (!brush.startsWith(BLOCK)) m.main.texture.wrap(KilaTexture.Wrap.CLAMP, KilaTexture.Wrap.CLAMP);
        if (mode == Mode.WARP) {
            m.fog = false;
            m.screenDistortion.setEnable(true);
            m.screenDistortion.texture.noise(KilaTexture.Noise.GRADIENT, 6).scroll(0.1f, 0.5f);
            m.screenDistortion.strength.value = 0.035f;
            return m;
        }
        boolean light = mode == Mode.GLOW || mode == Mode.VEIL;
        m.blend = light ? BlendMode.Preset.ADDITIVE : BlendMode.Preset.ALPHA;
        m.color = new HDRColor(1, 1, 1, 1, mode == Mode.GLOW ? 1.9f : mode == Mode.VEIL ? 0.7f : 1);
        if (brush.startsWith("@")) return m;
        // some se rasgando pelo pincel, não por transparência chapada
        m.vertexColor = KilaMaterial.VertexColor.RGB_ONLY;
        m.dissolve.setEnable(true);
        m.dissolve.progress.value = 1;
        m.dissolve.progress.bind(KilaDriver.Source.VERTEX_A, -1);
        m.dissolve.softness = light ? 0.10f : 0.22f;
        m.dissolve.edgeWidth.value = mode == Mode.GLOW ? 0.05f : 0;
        m.dissolve.edgeColor = new HDRColor(1, 0.92f, 0.8f, 1, 2.2f);
        m.dissolve.edgeTint = true;
        return m;
    }

    private static ResourceLocation fx(String name) { return OhmMod.id("textures/fx/" + name + ".png"); }
}
