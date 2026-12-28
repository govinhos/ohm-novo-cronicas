package com.ohm.client.vfx;

import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.BlendMode;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaDriver;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaPresets;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaShaders;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaTexture;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaTextures;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaFresnel;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMatcap;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaShading;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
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

    /** Os recursos foram relidos: as matérias em arquivo podem ter mudado. */
    static void forget() { made.clear(); }
    static boolean warps(String name) { return spec(name).has("torcao"); }
    private static JsonObject spec(String name) { JsonObject o = Recipe.file("materias").getAsJsonObject(name); if (o == null) throw new IllegalArgumentException("matéria desconhecida: " + name); return o; }

    /**
     * Matéria escrita em {@code assets/ohm/vfx/materias.json}: pedra com relevo, gelo que reflete, lava que corre. Uma só por nome, dividida por todas as
     * cenas; a cor vem da camada. A luz cai só na cor de base, então ganho, reflexo e contorno acendem no escuro.
     */
    static KilaMaterial matter(String name) { return made.computeIfAbsent("=" + name, n -> matter(spec(name))); }

    private static float f(JsonArray a, int i) { return a.get(i).getAsFloat(); }

    private static KilaMaterial matter(JsonObject o) {
        KilaMaterial m = new KilaMaterial();
        m.doubleSided = true;
        if (o.has("torcao")) {
            m.main.texture.texture = fx("onda");
            m.main.texture.scroll(0.1f, 0);
            m.fog = false;
            m.screenDistortion.setEnable(true);
            m.screenDistortion.texture.noise(KilaTexture.Noise.GRADIENT, 6).scroll(0.1f, 0.5f);
            m.screenDistortion.strength.value = o.get("torcao").getAsFloat();
            return m;
        }
        boolean light = o.has("soma"), solid = o.has("escreve");
        m.blend = light ? BlendMode.Preset.ADDITIVE : BlendMode.Preset.ALPHA;
        m.worldLight = o.has("mundo");
        m.main.texture.texture = fx("vfx_" + o.get("tex").getAsString());
        m.color = new HDRColor(1, 1, 1, o.has("alfa") ? o.get("alfa").getAsFloat() : 1, o.has("ganho") ? o.get("ganho").getAsFloat() : 1);
        if (o.has("prende")) m.main.texture.wrap(KilaTexture.Wrap.REPEAT, KilaTexture.Wrap.CLAMP);
        if (o.has("corre")) { JsonArray a = o.getAsJsonArray("corre"); m.main.texture.scroll(-f(a, 0), -f(a, 1)); } // positivo anda para a frente e para cima
        if (solid) { m.depthWrite = true; m.alphaClip = 0.12f; }
        if (o.has("normal")) {
            m.shading.setEnable(true);
            m.shading.bump = KilaShading.Bump.NORMAL_MAP;
            m.shading.normalMap.texture = fx("vfx_" + o.get("normal").getAsString());
            m.shading.bumpStrength = o.get("relevo").getAsFloat();
            m.shading.ambient = o.get("fundo").getAsFloat();
        }
        if (o.has("reflexo")) {
            JsonArray a = o.getAsJsonArray("reflexo");
            m.matcap.setEnable(true);
            m.matcap.texture.texture = fx("vfx_" + a.get(0).getAsString());
            m.matcap.blend = KilaMatcap.Blend.ADD;
            m.matcap.strength = f(a, 1);
        }
        if (o.has("borda") || o.has("apaga")) {
            boolean rim = o.has("borda");
            JsonArray a = o.getAsJsonArray(rim ? "borda" : "apaga");
            m.fresnel.setEnable(true);
            m.fresnel.mode = rim ? KilaFresnel.Mode.RIM : KilaFresnel.Mode.FADE_EDGES;
            m.fresnel.power = f(a, 0);
            m.fresnel.scale = f(a, 1);
            m.fresnel.strength.value = 1;
            if (rim) { int c = Integer.parseInt(a.get(2).getAsString().substring(1), 16); m.fresnel.color = new HDRColor((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, 1, f(a, 3)); }
        }
        if (o.has("torce")) {
            JsonArray a = o.getAsJsonArray("torce");
            m.distortion.setEnable(true);
            m.distortion.texture.noise(KilaTexture.Noise.GRADIENT, f(a, 0)).scroll(0, -f(a, 2) * 0.5f);
            m.distortion.strength.value = f(a, 1);
            m.distortion.main = true;
        }
        m.vertexColor = KilaMaterial.VertexColor.RGB_ONLY;
        m.dissolve.setEnable(true);
        m.dissolve.progress.value = 1;
        m.dissolve.progress.bind(KilaDriver.Source.VERTEX_A, -1);
        m.dissolve.softness = 0.2f;
        m.dissolve.edgeWidth.value = 0;
        return m;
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
