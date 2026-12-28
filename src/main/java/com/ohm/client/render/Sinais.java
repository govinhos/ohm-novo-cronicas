package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.ohm.entity.Ezran;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 0.10.41: o elemento no corpo de Ezran, e não só na cor do manto. Fogo carboniza a barra e solta brasas; gelo cresce nos ombros; terra gira em volta do tronco;
 * raio salta das mãos ao capuz; magma racha o peito e os braços em fendas acesas. As junções somam os sinais dos dois elementos, e o vapor, que desmancha
 * partes da silhueta, é de {@code ColossoModel.mantle}. Tudo é matéria do jogo presa às peças da malha: sem textura nova. Só desenho, nada aqui fere.
 */
final class Sinais {
    private static final String[] HEMS = {"frente", "tras", "d", "e", "fd", "fe", "td", "te"};
    private static final Block[] ROCK = {Blocks.COBBLED_DEEPSLATE, Blocks.PACKED_MUD, Blocks.TUFF, Blocks.MUD_BRICKS};
    private static final String[] TRUNK = {"raiz", "corpo", "tronco"}, RIGHT = {"raiz", "corpo", "tronco", "manto", "ombreira_d"}, LEFT = {"raiz", "corpo", "tronco", "manto", "ombreira_e"},
            HAND_R = {"raiz", "corpo", "tronco", "braco_d", "antebraco_d", "mao_d"}, HAND_L = {"raiz", "corpo", "tronco", "braco_e", "antebraco_e", "mao_e"}, HOOD = {"raiz", "corpo", "tronco", "cabeca"};
    /** Fendas de magma: peça, x, y e z em pixels, comprimento e inclinação em graus. */
    private static final float[][] CRACKS = {{0, -2.4f, -11, -3.75f, 5, 28}, {0, 1.6f, -8.5f, -3.75f, 4.4f, -34}, {0, -0.6f, -4.5f, -3.2f, 5, 12}, {0, 3.4f, -4, -3.2f, 3, -20}, {0, -1, -9, 3.3f, 6, 22}, {1, -2.2f, 5, -0.4f, 5, 8}, {2, 2.2f, 5, -0.4f, 5, -8}};

    /** Mantos das junções, na ordem de {@code Ezran.robe}. */
    private static final int MAGMA = 5, NEVASCA = 6, ROCHEDO = 7;

    private Sinais() {}

    /** Chamado como camada do corpo: a pilha está na origem do modelo, com o y para baixo. {@code grown}: de 0 a 1, quanto o manto novo já tomou. */
    static void draw(Ezran z, ColossoModel<?> model, float grown, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        if (z.gone(pt)) return;
        float k = grown * (z.fallen() > 0 ? Math.max(0, 1 - (z.fallen() + pt) / 40f) : z.exposed() ? 0.6f : 1);
        if (k < 0.05f) return;
        float age = z.tickCount + pt, busy = z.busy() ? 1 : 0;
        int r = z.robe();
        BlockRenderDispatcher b = Minecraft.getInstance().getBlockRenderer();
        boolean all = r == Ezran.ALL;
        float part = all ? 0.6f : 1; // com os quatro juntos, cada sinal se recolhe
        if (r == Ezran.FIRE || all) burnt(b, model, k * part, age, pose, buf, light);
        if (r == Ezran.ICE || r == NEVASCA || all) crystals(b, model, k * part * (1 + 0.25f * busy), pose, buf);
        if (r == Ezran.EARTH || r == ROCHEDO || all) orbit(b, model, k * part, age, busy, pose, buf, light);
        if (r == NEVASCA) snow(b, model, k, age, pose, buf);
        if (r == MAGMA) cracks(b, model, k, age, busy, pose, buf);
        if (r == Ezran.STORM || r == ROCHEDO || all) arcs(model, k * part, z.tickCount, busy, z.getId(), pose, buf);
    }

    /** Desce pelas peças até a última e deixa a pilha no eixo dela, em blocos. */
    private static void enter(ColossoModel<?> model, PoseStack pose, String... way) { for (String s : way) model.part(s).translateAndRotate(pose); }

    private static void put(BlockRenderDispatcher b, Block what, PoseStack pose, MultiBufferSource buf, int light, float x, float y, float z, float turn, float lean, float w, float h, float d) {
        pose.pushPose();
        pose.translate(x / 16, y / 16, z / 16);
        pose.mulPose(Axis.YP.rotationDegrees(turn));
        pose.mulPose(Axis.ZP.rotationDegrees(lean));
        Materias.cube(b, what, pose, buf, light, w / 16, h / 16, d / 16);
        pose.popPose();
    }

    /** Barra queimada: um dente de carvão torto em cada pano, com a beira em brasa; e brasas que sobem em volta. */
    private static void burnt(BlockRenderDispatcher b, ColossoModel<?> model, float k, float age, PoseStack pose, MultiBufferSource buf, int light) {
        for (int i = 0; i < HEMS.length; i++) {
            pose.pushPose();
            enter(model, pose, "raiz", "corpo", "saia_" + HEMS[i], "barra_" + HEMS[i]);
            ModelPart p = model.part("barra_" + HEMS[i]);
            boolean broad = i < 2, flank = i == 2 || i == 3;
            float reach = flank ? 3 : broad ? 3.4f : 1.6f, out = i == 0 ? -0.5f : i == 1 ? 0.5f : 0, side = i == 2 ? -0.5f : i == 3 ? 0.5f : 0;
            for (int n = -1; n <= 1; n++) {
                float across = n * reach, tooth = (1.6f + (i * 5 + n * 3 + 9) % 4 * 0.6f) * k, w = flank ? 1.3f : 2.4f, d = flank ? 2.4f : 1.3f;
                float x = flank ? side : across, z = flank ? across : out;
                if (p.visible) {
                    put(b, Blocks.COAL_BLOCK, pose, buf, light, x, 11.6f - tooth * 0.3f, z, 0, n * 9, w, tooth, d);
                    put(b, Blocks.MAGMA_BLOCK, pose, buf, LightTexture.FULL_BRIGHT, x, 11.4f - tooth * 0.85f, z, 0, n * 9, w * 0.9f, 0.45f * k, d * 1.04f);
                }
            }
            pose.popPose();
        }
        pose.pushPose();
        enter(model, pose, "raiz", "corpo");
        for (int i = 0; i < 9; i++) {
            float up = (age * 0.022f + i * 0.111f) % 1, a = i * 2.4f + age * 0.02f, r = 8 + 3 * Mth.sin(i * 1.9f + up * 5), s = 0.9f * k * (1 - up);
            put(b, Blocks.SHROOMLIGHT, pose, buf, LightTexture.FULL_BRIGHT, r * Mth.cos(a), 24 - 44 * up, r * Mth.sin(a), a * 57, 45, s, s, s);
        }
        pose.popPose();
    }

    /** Cristais em leque em cada ombro, o maior para fora. */
    private static void crystals(BlockRenderDispatcher b, ColossoModel<?> model, float k, PoseStack pose, MultiBufferSource buf) {
        for (int s = -1; s <= 1; s += 2) {
            pose.pushPose();
            enter(model, pose, s < 0 ? RIGHT : LEFT);
            for (int i = 0; i < 5; i++) {
                float h = (i == 1 ? 11 : 5 + (i * 7 % 4)) * k, lean = s * (8 + 13 * i);
                put(b, Blocks.PACKED_ICE, pose, buf, LightTexture.FULL_BRIGHT, s * (-1.5f + 1.3f * i), -2 - h * 0.36f, -3 + (i * 5 % 4) * 1.9f, i * 31, lean, 1.7f, h, 1.7f);
            }
            pose.popPose();
        }
    }

    /** Pedras de tamanhos diferentes em duas órbitas inclinadas; armando o golpe elas se fecham e correm. */
    private static void orbit(BlockRenderDispatcher b, ColossoModel<?> model, float k, float age, float busy, PoseStack pose, MultiBufferSource buf, int light) {
        pose.pushPose();
        enter(model, pose, TRUNK);
        for (int i = 0; i < 8; i++) {
            boolean low = i % 2 == 0;
            float a = i * Mth.TWO_PI / 8 + age * (low ? 0.045f : -0.032f), r = (low ? 16 : 13) - 2.5f * busy, s = (1.6f + (i * 5 % 4) * 0.7f) * k;
            float y = (low ? -3 : -11) + 2.6f * Mth.sin(a + i) + 0.8f * Mth.sin(age * 0.08f + i * 2);
            put(b, ROCK[i % 4], pose, buf, light, r * Mth.cos(a), y, r * Mth.sin(a), age * (2 + i % 3), 20 + age * 1.3f, s, s * 1.25f, s * 0.85f);
        }
        pose.popPose();
    }

    private static void snow(BlockRenderDispatcher b, ColossoModel<?> model, float k, float age, PoseStack pose, MultiBufferSource buf) {
        pose.pushPose();
        enter(model, pose, "raiz", "corpo");
        for (int i = 0; i < 12; i++) {
            float u = (age * 0.017f + i / 12f) % 1, a = i * 1.7f + age * 0.16f, r = 9 + 6 * u, s = 0.8f * k * Mth.sin(u * Mth.PI);
            put(b, Blocks.SNOW_BLOCK, pose, buf, LightTexture.FULL_BRIGHT, r * Mth.cos(a), 20 - 40 * u, r * Mth.sin(a), a * 57, 40, s, s, s);
        }
        pose.popPose();
    }

    /** Fendas acesas no peito, nas costas e nos braços, com a crosta escura em volta; pulsam, e abrem quando ele arma. */
    private static void cracks(BlockRenderDispatcher b, ColossoModel<?> model, float k, float age, float busy, PoseStack pose, MultiBufferSource buf) {
        for (int i = 0; i < CRACKS.length; i++) {
            float[] c = CRACKS[i];
            float open = (0.55f + 0.16f * Mth.sin(age * 0.12f + i * 1.4f) + 0.35f * busy) * k;
            pose.pushPose();
            if (c[0] == 0) enter(model, pose, TRUNK);
            else enter(model, pose, "raiz", "corpo", "tronco", c[0] == 1 ? "braco_d" : "braco_e");
            boolean arm = c[0] > 0;
            put(b, Blocks.BLACKSTONE, pose, buf, LightTexture.FULL_BLOCK, c[1], c[2], c[3], 0, c[5], arm ? 0.5f : 1.9f * k, c[4] * 1.12f * k, arm ? 1.9f : 0.5f);
            put(b, Blocks.SHROOMLIGHT, pose, buf, LightTexture.FULL_BRIGHT, c[1], c[2], c[3], 0, c[5], arm ? 0.7f : open, c[4] * k, arm ? open : 0.7f);
            pose.popPose();
        }
    }

    /** Descargas das mãos ao capuz. O caminho muda a cada dois ticks e nem sempre as duas existem. */
    private static void arcs(ColossoModel<?> model, float k, int tick, float busy, int id, PoseStack pose, MultiBufferSource buf) {
        Vector3f hood = spot(model, HOOD, 0, -7, -3), d = spot(model, HAND_R, 0, 3, 0), e = spot(model, HAND_L, 0, 3, 0);
        VertexConsumer vc = buf.getBuffer(RenderType.lightning());
        Matrix4f m = pose.last().pose();
        int beat = tick / 2;
        for (int s = 0; s < 2; s++) {
            if (busy == 0 && hash(beat, s, id) < 0.35f) continue;
            Vector3f a = s == 0 ? d : e, was = a;
            float side = s == 0 ? -1 : 1;
            for (int i = 1; i <= 7; i++) {
                float u = i / 7f, slack = 0.14f * Mth.sin(u * Mth.PI);
                Vector3f p = new Vector3f(a).lerp(hood, u).add(side * slack * 1.6f + slack * (hash(beat, i, s) - 0.5f) * 2, slack * (hash(beat, i, s + 5) - 0.5f) * 2, -slack + slack * (hash(beat, i, s + 9) - 0.5f) * 2);
                strip(vc, m, was, p, 0.035f * k, 0xB79CFF, 0.45f);
                strip(vc, m, was, p, 0.013f * k, 0xF3EDFF, 0.95f);
                was = p;
            }
        }
    }

    /** Lugar de um ponto da peça (em pixels dela) na origem do modelo, em blocos. */
    private static Vector3f spot(ColossoModel<?> model, String[] way, float x, float y, float z) {
        PoseStack p = new PoseStack();
        enter(model, p, way);
        return p.last().pose().transformPosition(new Vector3f(x / 16, y / 16, z / 16));
    }

    /** Duas faixas cruzadas: vista de qualquer lado tem espessura. */
    private static void strip(VertexConsumer vc, Matrix4f m, Vector3f a, Vector3f b, float w, int rgb, float alpha) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, bl = rgb & 255, al = (int) (alpha * 255);
        for (int i = 0; i < 2; i++) for (int face = -1; face <= 1; face += 2) {
            float x = i == 0 ? w * face : 0, z = i == 0 ? 0 : w * face, y = w * 0.6f * face;
            vc.addVertex(m, a.x - x, a.y - y, a.z - z).setColor(r, g, bl, al);
            vc.addVertex(m, a.x + x, a.y + y, a.z + z).setColor(r, g, bl, al);
            vc.addVertex(m, b.x + x, b.y + y, b.z + z).setColor(r, g, bl, al);
            vc.addVertex(m, b.x - x, b.y - y, b.z - z).setColor(r, g, bl, al);
        }
    }

    private static float hash(int a, int b, int c) {
        int h = a * 374761393 + b * 668265263 + c * 1274126177;
        h = (h ^ h >>> 13) * 1274126177;
        return ((h ^ h >>> 16) & 0xFFFF) / 65535f;
    }
}
