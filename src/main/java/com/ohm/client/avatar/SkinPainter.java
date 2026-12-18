package com.ohm.client.avatar;

import com.mojang.blaze3d.platform.NativeImage;
import com.ohm.OhmMod;
import com.ohm.profile.Catalog;
import com.ohm.profile.OhmProfile;
import com.ohm.profile.Race;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

import java.util.HashMap;
import java.util.Map;

/**
 * Pinta a pele 64×64 (layout de jogador) a partir do perfil: tom, rosto, cabelo, barba, marcas,
 * roupa com detalhe, calças, botas e manto/capuz na segunda camada. Texturas por povo.
 * Gera uma vez por combinação e guarda em cache.
 */
public final class SkinPainter {
    private static final Map<Integer, ResourceLocation> cache = new HashMap<>();

    private SkinPainter() {}

    public static ResourceLocation texture(OhmProfile p) {
        int key = p.hashKey() * 7 + p.get(OhmProfile.RACE);
        ResourceLocation rl = cache.get(key);
        if (rl == null) {
            NativeImage img = paint(p);
            rl = OhmMod.id("avatar/" + Integer.toHexString(key));
            Minecraft.getInstance().getTextureManager().register(rl, new DynamicTexture(img));
            cache.put(key, rl);
            if (cache.size() > 96) cache.clear(); // limite simples; texturas antigas são substituídas no próximo uso
        }
        return rl;
    }

    // ------------------------------------------------------------------ cor
    static int abgr(int argb) {
        int a = argb >>> 24, r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
        return (a << 24) | (b << 16) | (g << 8) | r;
    }

    public static int shade(int argb, float k) {
        int r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
        r = Math.min(255, Math.max(0, Math.round(r * k)));
        g = Math.min(255, Math.max(0, Math.round(g * k)));
        b = Math.min(255, Math.max(0, Math.round(b * k)));
        return (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = Math.round(((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = Math.round((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    private static final class Canvas {
        final NativeImage img = new NativeImage(64, 64, true);
        final RandomSource rnd;

        Canvas(long seed) {
            rnd = RandomSource.create(seed);
            img.fillRect(0, 0, 64, 64, 0);
        }

        void px(int x, int y, int argb) {
            if (x >= 0 && y >= 0 && x < 64 && y < 64) img.setPixelRGBA(x, y, abgr(argb));
        }

        void noisy(int x, int y, int argb, float amt) {
            px(x, y, shade(argb, 1 + (rnd.nextFloat() - 0.5f) * amt));
        }

        void rect(int x0, int y0, int w, int h, int argb, float noise) {
            for (int x = x0; x < x0 + w; x++) for (int y = y0; y < y0 + h; y++) noisy(x, y, argb, noise);
        }

        /** Todas as faces de um cubóide do atlas (u,v) com tamanho (w,h,d). */
        void box(int u, int v, int w, int h, int d, int argb, float noise) {
            rect(u + d, v, w, d, shade(argb, 1.08f), noise);          // topo
            rect(u + d + w, v, w, d, shade(argb, 0.8f), noise);       // base
            rect(u, v + d, d, h, shade(argb, 0.92f), noise);          // direita
            rect(u + d, v + d, w, h, argb, noise);                    // frente
            rect(u + d + w, v + d, d, h, shade(argb, 0.92f), noise);  // esquerda
            rect(u + d + w + d, v + d, w, h, shade(argb, 0.86f), noise); // costas
        }

        /** Faixa horizontal em todas as faces laterais (linhas de rows a partir do topo da lateral). */
        void band(int u, int v, int w, int h, int d, int row0, int rows, int argb, float noise) {
            int y0 = v + d + row0;
            rect(u, y0, d + w + d + w, Math.min(rows, h - row0), argb, noise);
        }
    }

    // ------------------------------------------------------------------ pintura
    public static NativeImage paint(OhmProfile p) {
        Race race = p.race();
        Canvas c = new Canvas(p.hashKey());
        int[] skins = Catalog.skins(race);
        int skin = skins[Math.floorMod(p.get(OhmProfile.SKIN), skins.length)];
        int hair = Catalog.HAIR_COLORS[p.get(OhmProfile.HAIR_COLOR) % Catalog.HAIR_COLORS.length];
        int eye = Catalog.EYES[p.get(OhmProfile.EYES) % Catalog.EYES.length];
        int cloth = Catalog.CLOTH[p.get(OhmProfile.CLOTH) % Catalog.CLOTH.length];
        int accent = Catalog.ACCENT[p.get(OhmProfile.ACCENT) % Catalog.ACCENT.length];
        int pants = mix(shade(cloth, 0.55f), 0xFF3A3128, 0.5f);
        int boots = 0xFF2B211A;
        int presentation = p.get(OhmProfile.PRESENTATION);

        // Pele base: cabeça, braços, pernas, tronco.
        c.box(0, 0, 8, 8, 8, skin, 0.06f);
        c.box(16, 16, 8, 12, 4, skin, 0.06f);
        c.box(40, 16, 4, 12, 4, skin, 0.06f);
        c.box(32, 48, 4, 12, 4, skin, 0.06f);
        c.box(0, 16, 4, 12, 4, skin, 0.06f);
        c.box(16, 48, 4, 12, 4, skin, 0.06f);
        raceTexture(c, race, skin, p.get(OhmProfile.FEATURE));

        // Rosto (frente da cabeça em 8..15 × 8..15).
        int fx = 8, fy = 8;
        int white = 0xFFEDE6DA;
        int brow = shade(hair, 0.9f);
        boolean darkEyes = race == Race.NHARIS;
        c.px(fx + 1, fy + 4, darkEyes ? 0xFF1A1420 : white);
        c.px(fx + 2, fy + 4, eye);
        c.px(fx + 5, fy + 4, eye);
        c.px(fx + 6, fy + 4, darkEyes ? 0xFF1A1420 : white);
        if (race == Race.NHARIS) {
            c.px(fx + 2, fy + 4, 0xFFA58AF0);
            c.px(fx + 5, fy + 4, 0xFFA58AF0);
        }
        c.px(fx + 1, fy + 3, brow);
        c.px(fx + 2, fy + 3, brow);
        c.px(fx + 5, fy + 3, brow);
        c.px(fx + 6, fy + 3, brow);
        c.px(fx + 3, fy + 5, shade(skin, 0.86f));
        c.px(fx + 4, fy + 5, shade(skin, 0.86f));
        int mouth = presentation == 1 ? mix(shade(skin, 0.75f), 0xFF9C4A4A, 0.45f) : shade(skin, 0.7f);
        c.px(fx + 3, fy + 6, mouth);
        c.px(fx + 4, fy + 6, mouth);
        if (presentation == 1) {
            c.px(fx + 1, fy + 4, shade(white, 0.85f));
            c.px(fx + 6, fy + 4, shade(white, 0.85f));
        }

        hair(c, Catalog.HAIR[p.get(OhmProfile.HAIR) % Catalog.HAIR.length], hair, race);
        beard(c, Catalog.BEARD[p.get(OhmProfile.BEARD) % Catalog.BEARD.length], hair, skin);
        marks(c, Catalog.MARKS[p.get(OhmProfile.MARKS) % Catalog.MARKS.length], skin);

        // Roupa: túnica de viagem com gola e cinto no detalhe.
        c.box(16, 16, 8, 12, 4, cloth, 0.12f);
        c.band(16, 16, 8, 12, 4, 0, 1, accent, 0.1f);     // gola
        c.band(16, 16, 8, 12, 4, 7, 1, shade(accent, 0.8f), 0.1f); // cinto
        c.px(20 + 3, 20 + 7, accent);
        c.px(20 + 4, 20 + 7, shade(accent, 1.2f));
        for (int y = 21; y < 27; y++) c.px(23 + (y % 2), y, shade(cloth, 0.78f)); // costura frontal
        // Mangas até os punhos; mãos de pele.
        c.box(40, 16, 4, 12, 4, cloth, 0.12f);
        c.box(32, 48, 4, 12, 4, cloth, 0.12f);
        c.band(40, 16, 4, 12, 4, 8, 1, accent, 0.1f);
        c.band(32, 48, 4, 12, 4, 8, 1, accent, 0.1f);
        c.band(40, 16, 4, 12, 4, 9, 3, skin, 0.06f);
        c.band(32, 48, 4, 12, 4, 9, 3, skin, 0.06f);
        // Calças e botas.
        c.box(0, 16, 4, 12, 4, pants, 0.12f);
        c.box(16, 48, 4, 12, 4, pants, 0.12f);
        c.band(0, 16, 4, 12, 4, 8, 4, boots, 0.1f);
        c.band(16, 48, 4, 12, 4, 8, 4, boots, 0.1f);
        c.band(0, 16, 4, 12, 4, 8, 1, shade(boots, 1.4f), 0.1f);
        c.band(16, 48, 4, 12, 4, 8, 1, shade(boots, 1.4f), 0.1f);
        c.rect(8, 16, 4, 4, boots, 0.1f);
        c.rect(24, 48, 4, 4, boots, 0.1f);

        // Segunda camada: manto ou capuz (D-041 identidade visual; PROPOSTA).
        int cloak = p.get(OhmProfile.CLOAK) % Catalog.CLOAK.length;
        if (cloak > 0) {
            int cc = mix(shade(cloth, 0.6f), 0xFF2A2520, 0.45f);
            // costas do tronco (jaqueta) e ombros
            c.rect(32, 36, 8, 12, cc, 0.14f);
            c.rect(20, 32, 8, 4, cc, 0.14f);
            c.rect(16, 36, 4, 12, cc, 0.14f);
            c.rect(28, 36, 4, 12, cc, 0.14f);
            c.rect(20, 36, 1, 10, cc, 0.14f);
            c.rect(27, 36, 1, 10, cc, 0.14f);
            c.px(21, 36, accent);
            c.px(26, 36, accent);
            if (cloak == 2) { // capuz: chapéu sem frente
                c.rect(40, 0, 8, 8, cc, 0.14f);
                c.rect(32, 8, 8, 8, cc, 0.14f);
                c.rect(48, 8, 8, 8, cc, 0.14f);
                c.rect(56, 8, 8, 8, cc, 0.14f);
                c.rect(40, 8, 8, 1, cc, 0.14f);
                c.rect(40, 8, 1, 3, cc, 0.14f);
                c.rect(47, 8, 1, 3, cc, 0.14f);
            }
        }
        return c.img;
    }

    private static void raceTexture(Canvas c, Race race, int skin, int variant) {
        switch (race) {
            case KETHRAI -> { // veios minerais claros
                int vein = mix(skin, 0xFFE8E2F0, 0.55f);
                for (int i = 0; i < 26; i++) {
                    int x = c.rnd.nextInt(64), y = c.rnd.nextInt(64);
                    if (c.img.getPixelRGBA(x, y) != 0) c.px(x, y, vein);
                }
            }
            case RHYVEN -> { // casca: linhas verticais
                for (int x = 0; x < 64; x += 3) for (int y = 0; y < 64; y++) {
                    if (c.img.getPixelRGBA(x, y) != 0 && c.rnd.nextFloat() < 0.6f) c.px(x, y, shade(skin, 0.78f));
                }
            }
            case THALARII -> { // escamas nas laterais
                for (int x = 0; x < 64; x++) for (int y = 16; y < 64; y++) {
                    if (c.img.getPixelRGBA(x, y) != 0 && (x + y) % 3 == 0) c.px(x, y, shade(skin, 1.1f));
                }
            }
            case NHARIS -> { // placas abissais com fissuras violeta
                for (int x = 0; x < 64; x++) for (int y = 16; y < 64; y++) {
                    if (c.img.getPixelRGBA(x, y) != 0 && (y % 4 == 0)) c.px(x, y, mix(shade(skin, 0.6f), 0xFF7E4FA0, 0.35f));
                }
            }
            case VEYRI -> { // pelagem rajada
                for (int x = 0; x < 64; x++) for (int y = 0; y < 64; y++) {
                    if (c.img.getPixelRGBA(x, y) != 0 && c.rnd.nextFloat() < 0.18f) c.px(x, y, shade(skin, 0.82f));
                }
            }
            case TAUREN -> {
                c.rect(11, 13, 2, 2, shade(skin, 0.6f), 0.05f); // narinas sob o focinho
            }
            default -> { }
        }
    }

    private static void hair(Canvas c, String style, int hair, Race race) {
        if (race == Race.KETHRAI || race == Race.RHYVEN) {
            if ("raspado".equals(style)) return; // povos sem cabelo: o traço cumpre o papel
        }
        switch (style) {
            case "raspado" -> c.rect(8, 0, 8, 8, mix(hair, 0xFF000000, 0.1f), 0.25f);
            default -> {
                int len = switch (style) {
                    case "curto" -> 2;
                    case "coque", "rabo" -> 2;
                    default -> 3;
                };
                c.rect(8, 0, 8, 8, hair, 0.2f);                     // topo
                c.rect(8, 8, 8, 1, hair, 0.2f);                     // franja
                c.rect(0, 8, 8, len + 1, hair, 0.2f);               // lado direito
                c.rect(16, 8, 8, len + 1, hair, 0.2f);              // lado esquerdo
                c.rect(24, 8, 8, "longo".equals(style) || "trancas".equals(style) ? 8 : len + 3, hair, 0.2f); // nuca
                c.rect(0, 11, 2, 3, hair, 0.2f);
                c.rect(22, 11, 2, 3, hair, 0.2f);
                if ("longo".equals(style) || "trancas".equals(style)) {
                    c.rect(32, 8, 8, 8, 0, 0); // limpa o chapéu
                    c.rect(56, 9, 8, 7, hair, 0.22f);  // cabelo solto sobre a nuca (camada externa)
                    c.rect(32, 10, 8, 6, hair, 0.22f);
                    c.rect(48, 10, 8, 6, hair, 0.22f);
                    // continua pelas costas do tronco (jaqueta)
                    c.rect(32, 36, 8, "longo".equals(style) ? 5 : 8, hair, 0.22f);
                    if ("trancas".equals(style)) {
                        for (int y = 36; y < 44; y += 2) {
                            c.px(34, y, shade(hair, 0.7f));
                            c.px(37, y, shade(hair, 0.7f));
                        }
                    }
                }
                if ("rabo".equals(style)) {
                    c.rect(59, 9, 2, 7, hair, 0.2f);
                    c.rect(34, 36, 2, 4, hair, 0.2f);
                }
                if ("coque".equals(style)) {
                    c.rect(43, 1, 2, 2, shade(hair, 1.15f), 0.15f);
                    c.rect(59, 8, 2, 3, shade(hair, 1.1f), 0.15f);
                }
            }
        }
    }

    private static void beard(Canvas c, String style, int hair, int skin) {
        int b = shade(hair, 0.95f);
        switch (style) {
            case "curta" -> {
                c.rect(9, 14, 6, 2, b, 0.25f);
                c.rect(8, 13, 1, 3, b, 0.25f);
                c.rect(15, 13, 1, 3, b, 0.25f);
            }
            case "cheia", "trancada" -> {
                c.rect(8, 13, 8, 3, b, 0.25f);
                c.rect(9, 12, 2, 1, b, 0.25f);
                c.rect(13, 12, 2, 1, b, 0.25f);
                c.px(11, 14, shade(skin, 0.7f));
                c.px(12, 14, shade(skin, 0.7f));
                c.rect(0, 13, 8, 3, b, 0.25f);
                c.rect(16, 13, 8, 3, b, 0.25f);
                c.rect(40, 14, 8, 2, b, 0.25f); // volume na camada externa
                if ("trancada".equals(style)) {
                    c.rect(43, 15, 2, 1, shade(b, 0.7f), 0.1f);
                    c.rect(20, 32, 8, 0, b, 0);
                    c.px(23, 36, b);
                    c.px(24, 36, b);
                    c.px(23, 37, shade(b, 0.75f));
                }
            }
            default -> { }
        }
    }

    private static void marks(Canvas c, String style, int skin) {
        switch (style) {
            case "cicatriz" -> {
                c.px(13, 10, shade(skin, 1.25f));
                c.px(14, 11, shade(skin, 1.25f));
                c.px(14, 12, shade(skin, 0.75f));
                c.px(13, 13, shade(skin, 1.2f));
            }
            case "sardas" -> {
                int f = shade(skin, 0.78f);
                c.px(9, 13, f); c.px(10, 12, f); c.px(13, 12, f); c.px(14, 13, f); c.px(11, 13, f);
            }
            case "pintura" -> { // traço de Aethr sob os olhos (sem efeito de energia)
                c.px(9, 13, 0xFFA58AF0); c.px(10, 13, 0xFFA58AF0);
                c.px(13, 13, 0xFFA58AF0); c.px(14, 13, 0xFFA58AF0);
                c.px(11, 9, 0xFFA58AF0); c.px(12, 9, 0xFFA58AF0);
            }
            default -> { }
        }
    }
}
