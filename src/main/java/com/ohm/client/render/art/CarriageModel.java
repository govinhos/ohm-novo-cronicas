package com.ohm.client.render.art;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.ohm.OhmMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * A carruagem da Companhia de Havenfall (0.6.0), feita para o OHM: caixa de tábuas gastas sobre longarinas,
 * molas de feixe sobre os eixos, rodas de doze raios com cubo e aro de ferro (traseiras maiores),
 * lona em arco com dobras, costuras e aberturas laterais enroladas, cinco arcos de madeira, bancos,
 * bagagens e mantimentos, banco do condutor, lanternas pendulares e o emblema da Companhia.
 *
 * Coordenadas em pixels, y para cima, origem no chão sob o centro; a frente fica em -z.
 */
public final class CarriageModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OhmMod.id("carruagem"), "main");
    public static final ResourceLocation TEX = OhmMod.id("textures/entity/carruagem.png");

    /** Raios das rodas (px) e posição dos cubos. */
    public static final float R_FRONT = 8, R_REAR = 10, WHEEL_X = 27, AXLE_Z = 24;
    /** Assento do condutor, mãos e ganchos das lanternas (px, no espaço da caixa). */
    public static final Vec3 DRIVER_SEAT = new Vec3(-7, 30, -47);
    // 0.6.6 (doc 013 §3.4): a lanterna de dentro saiu do eixo dos rostos; presa acima do ombro esquerdo, à frente.
    public static final Vec3 LANTERN_L = new Vec3(-23, 41, -45), LANTERN_R = new Vec3(23, 41, -45), LANTERN_IN = new Vec3(-12, 43, -14);
    /**
     * 0.6.6 (doc 013 §3.3): a carruagem inteira (caixa, rodas, arcos, bancos, lona) cresce junto, 25 %: largura,
     * pé-direito e vão entre bancos. Os ocupantes (Hale, Tess, o viajante) e a parelha NÃO crescem: WorldFx desfaz
     * a escala para eles e Cinema.cabLocal converte os pontos de câmera com o mesmo fator.
     */
    public static final float SCALE = 1.25f;
    /** Quanto o tampo do banco subiu com a escala (px reais): os olhos de quem senta sobem o mesmo tanto. */
    public static final float BENCH_TOP = 23.4f, BENCH_RISE = BENCH_TOP * (SCALE - 1);

    private final ModelPart root, body, lanternL, lanternR, lanternIn, flapL, flapR, curtainL, curtainR, rear;
    private final ModelPart[] wheels = new ModelPart[4];

    public CarriageModel(ModelPart root) {
        this.root = root;
        body = root.getChild("body");
        lanternL = body.getChild("lantern_l");
        lanternR = body.getChild("lantern_r");
        lanternIn = body.getChild("lantern_in");
        flapL = body.getChild("flap_l");
        flapR = body.getChild("flap_r");
        curtainL = body.getChild("curtain_l");
        curtainR = body.getChild("curtain_r");
        rear = body.getChild("rear_curtain");
        for (int i = 0; i < 4; i++) wheels[i] = root.getChild("wheel" + i);
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        Mat m = new Mat("c");

        // ---------------------------------------------------------------- trem de rodagem (não balança)
        for (int i = 0; i < 2; i++) {
            float z = i == 0 ? -AXLE_Z : AXLE_Z, rr = i == 0 ? R_FRONT : R_REAR;
            for (int k = 0; k < 4; k++) m.box(r, Mat.IRON, -WHEEL_X - 1 + k * 14, rr - 1, z - 1, 14, 2, 2);   // eixo (em trechos de 14 px)
            m.box(r, Mat.WOOD_DARK, -WHEEL_X + 4, rr + 0.5f, z - 2, WHEEL_X * 2 - 8, 2.5f, 4);       // travessa do eixo
            for (int s = -1; s <= 1; s += 2) {
                // Mola de feixe: três lâminas, a de baixo mais curta, abraçadas por grampos.
                float x = s * 14 - 1.5f;
                m.box(r, Mat.IRON, x, rr + 3, z - 7, 3, 0.8f, 14);
                m.box(r, Mat.IRON, x, rr + 3.8f, z - 5.5f, 3, 0.8f, 11);
                m.box(r, Mat.IRON, x, rr + 4.6f, z - 3.5f, 3, 0.8f, 7);
                m.box(r, Mat.BRASS_DARK, x - 0.3f, rr + 2.6f, z - 1, 3.6f, 3, 2);
            }
        }
        // Lança (timão) até a parelha, com balancim e tirantes de ferro.
        m.rot(r, Mat.WOOD_DARK, 0, R_FRONT, -AXLE_Z, -0.06f, 0, 0, -1.25f, -1.25f, -78, 2.5f, 2.5f, 78);
        m.box(r, Mat.WOOD_DARK, -16, 13, -66, 32, 2, 2.5f);                                            // balancim
        m.box(r, Mat.IRON, -17, 12.8f, -66.2f, 2, 2.4f, 2.9f);
        m.box(r, Mat.IRON, 15, 12.8f, -66.2f, 2, 2.4f, 2.9f);
        m.rot(r, Mat.IRON, -3, 9, -30, 0, 0.35f, 0, -0.4f, -0.4f, -36, 0.8f, 0.8f, 36);
        m.rot(r, Mat.IRON, 3, 9, -30, 0, -0.35f, 0, -0.4f, -0.4f, -36, 0.8f, 0.8f, 36);

        // Rodas: doze raios, cubo com tampa de ferro, cambotas de madeira e aro de ferro rebitado.
        float[][] wp = {{-WHEEL_X, -AXLE_Z, R_FRONT}, {WHEEL_X, -AXLE_Z, R_FRONT}, {-WHEEL_X, AXLE_Z, R_REAR}, {WHEEL_X, AXLE_Z, R_REAR}};
        for (int i = 0; i < 4; i++) {
            float rr = wp[i][2];
            PartDefinition w = Mat.group(r, "wheel" + i, wp[i][0], rr, wp[i][1], 0, 0, 0);
            Mat wm = new Mat("w" + i + "_");
            wm.box(w, Mat.WOOD_DARK, -2.5f, -2.5f, -2.5f, 5, 5, 5);
            wm.box(w, Mat.IRON, -3.2f, -1.6f, -1.6f, 6.4f, 3.2f, 3.2f);
            wm.box(w, Mat.BRASS_DARK, wp[i][0] > 0 ? 3.2f : -3.8f, -1, -1, 0.6f, 2, 2);
            for (int s = 0; s < 12; s++) {
                float a = s * Mth.TWO_PI / 12;
                wm.rot(w, Mat.WHEEL, 0, 0, 0, a, 0, 0, -0.7f, 2, -0.7f, 1.4f, rr - 3.4f, 1.4f);
            }
            int seg = 16;
            float len = 2 * rr * (float) Math.tan(Math.PI / seg) + 0.35f;
            for (int s = 0; s < seg; s++) {
                float a = (s + 0.5f) * Mth.TWO_PI / seg;
                wm.rot(w, Mat.WHEEL, 0, 0, 0, a, 0, 0, -1.2f, rr - 2.2f, -len / 2, 2.4f, 1.8f, len);
                wm.rot(w, Mat.IRON, 0, 0, 0, a, 0, 0, -1.35f, rr - 0.6f, -len / 2, 2.7f, 0.75f, len);
            }
        }

        // ---------------------------------------------------------------- caixa (balança nas molas)
        PartDefinition b = Mat.group(r, "body", 0, 0, 0, 0, 0, 0);
        // Longarinas e assoalho de tábuas.
        m.box(b, Mat.WOOD_DARK, -16, 13, -44, 4, 3, 88);
        m.box(b, Mat.WOOD_DARK, 12, 13, -44, 4, 3, 88);
        for (int i = 0; i < 8; i++) m.box(b, Mat.WOOD, -24 + i * 6, 16, -41, 6, 1.6f, 82);
        // Paredes: duas tábuas por lado, frisos, estacas nos arcos com cantoneiras de ferro e parafusos.
        for (int s = -1; s <= 1; s += 2) {
            float x = s < 0 ? -24.5f : 23;
            m.box(b, Mat.WOOD, x, 17.6f, -41, 1.5f, 3.6f, 82);
            m.box(b, Mat.WOOD, x, 21.2f, -41, 1.5f, 3.6f, 82);
            m.box(b, Mat.WOOD_DARK, s < 0 ? -25.3f : 24.2f, 16, -42, 1.1f, 1.6f, 84);   // friso de baixo
            m.box(b, Mat.WOOD_DARK, s < 0 ? -25.1f : 24, 24.6f, -42, 1.1f, 1.2f, 84);   // corrimão
            for (int k = 0; k < 5; k++) {
                float z = -40 + k * 20;
                m.box(b, Mat.WOOD_DARK, s < 0 ? -26 : 24.4f, 14, z - 1, 1.6f, 12, 2);
                m.box(b, Mat.IRON, s < 0 ? -26.3f : 24.9f, 15, z - 1.4f, 1.4f, 2, 2.8f);
                m.box(b, Mat.BRASS_DARK, s < 0 ? -26.5f : 25.9f, 20.6f, z - 0.4f, 0.6f, 0.8f, 0.8f);
            }
            // Placa pintada da Companhia na lateral.
            m.box(b, Mat.EMBLEM, s < 0 ? -25.6f : 25.0f, 17.8f, -9, 0.6f, 6.4f, 18);
        }
        // Frente e traseira da caixa (a traseira tem tampa baixa com corrente).
        for (int k = 0; k < 2; k++) m.box(b, Mat.WOOD, -23, 17.6f + k * 3.6f, -42.5f, 46, 3.6f, 1.5f);
        m.box(b, Mat.WOOD, -23, 17.6f, 41, 46, 3.6f, 1.5f);
        m.box(b, Mat.IRON, -22, 21, 42.2f, 1, 0.8f, 0.8f);
        m.box(b, Mat.IRON, 21, 21, 42.2f, 1, 0.8f, 0.8f);
        m.rot(b, Mat.IRON, -21.5f, 21.4f, 42.6f, 0, 0, -0.5f, 0, -0.3f, -0.3f, 7, 0.6f, 0.6f);
        m.rot(b, Mat.IRON, 21.5f, 21.4f, 42.6f, 0, 0, -2.64f, 0, -0.3f, -0.3f, 7, 0.6f, 0.6f);

        // Interior: bancos laterais, cobertor de Eldhollow, caixas, barril, sacos, palha e um baú pequeno.
        for (int s = -1; s <= 1; s += 2) {
            float x = s < 0 ? -22.5f : 15.5f;
            m.box(b, Mat.WOOD, x, 22, -10, 7, 1.4f, 44);
            m.box(b, Mat.WOOD_DARK, x + 1, 17.6f, -9, 1.2f, 4.4f, 1.2f);
            m.box(b, Mat.WOOD_DARK, x + 1, 17.6f, 32, 1.2f, 4.4f, 1.2f);
        }
        m.box(b, Mat.BLANKET, -22.6f, 23.4f, 4, 7.2f, 0.6f, 14);
        m.rot(b, Mat.BLANKET, -15.4f, 23.4f, 4, 0, 0, -1.4f, 0, -5, 0, 0.6f, 5, 14);
        m.box(b, Mat.CRATE, -20, 17.6f, -40, 12, 10, 12);
        m.box(b, Mat.CRATE, -18, 27.6f, -39, 9, 8, 9);
        m.box(b, Mat.CRATE, 7, 17.6f, -40, 11, 9, 11);
        m.box(b, Mat.BARREL, -6, 17.6f, -39.5f, 9, 13, 9);
        m.box(b, Mat.BRASS_DARK, -6.3f, 21, -39.8f, 9.6f, 1, 9.6f);
        m.box(b, Mat.BRASS_DARK, -6.3f, 27, -39.8f, 9.6f, 1, 9.6f);
        m.rot(b, Mat.SACK, 15, 17.6f, -27, 0, 0.3f, 0.15f, -4, 0, -3.5f, 8, 7, 7);
        m.rot(b, Mat.SACK, 10, 17.6f, -25, 0, -0.2f, -0.1f, -3.5f, 0, -3, 7, 6, 6);
        m.box(b, Mat.ROPE, 13.2f, 24.2f, -30, 3, 1, 3);
        for (int k = 0; k < 4; k++) m.box(b, Mat.STRAW, -23 + k * 11.5f, 17.6f, 20 + (k % 2) * 1.5f, 11.5f, 1.2f, 18);
        m.box(b, Mat.WOOD_DARK, 9, 17.6f, 26, 11, 7, 8);                 // baú do viajante
        m.box(b, Mat.BRASS, 13.5f, 21.5f, 25.6f, 2, 2, 0.6f);
        m.box(b, Mat.LEATHER, 8.6f, 24.2f, 25.6f, 11.8f, 0.8f, 8.8f);

        // Arcos de madeira (cinco) e lona em arco: dez painéis por arco, dobras alternadas.
        int n = 10;
        float rad = 24, cy = 24.5f;
        for (int k = 0; k < 5; k++) {
            float z = -40 + k * 20;
            for (int i = 0; i < n; i++) {
                float th = (i + 0.5f) * Mth.PI / n;
                float px = rad * Mth.cos(th) * 0.98f, py = cy + rad * Mth.sin(th);
                m.rot(b, Mat.WOOD_DARK, px, py, z, 0, 0, th - Mth.HALF_PI, -4.2f, -1.6f, -0.9f, 8.4f, 1.6f, 1.8f);
            }
        }
        float panel = 2 * rad * Mth.sin(Mth.PI / (2 * n)) + 0.6f;
        for (int i = 0; i < n; i++) {
            float th = (i + 0.5f) * Mth.PI / n;
            float px = (rad + 0.4f) * Mth.cos(th), py = cy + (rad + 0.4f) * Mth.sin(th);
            float bulge = (i % 2 == 0) ? 0.35f : 0f;          // dobras: um painel um pouco para fora, outro para dentro
            boolean side = i <= 1 || i >= n - 2;            // painéis de baixo: aberturas laterais no meio
            if (side) {
                m.rot(b, Mat.CANVAS, px, py, 0, 0, 0, th - Mth.HALF_PI, -panel / 2, bulge, -43, panel, 0.7f, 30);
                m.rot(b, Mat.CANVAS, px, py, 0, 0, 0, th - Mth.HALF_PI, -panel / 2, bulge, 13, panel, 0.7f, 30);
            } else {
                m.rot(b, Mat.CANVAS, px, py, 0, 0, 0, th - Mth.HALF_PI, -panel / 2, bulge, -43, panel, 0.7f, 86);
            }
        }
        // Lona enrolada sobre as aberturas laterais, presa por cordas.
        for (int s = -1; s <= 1; s += 2) {
            float th = s < 0 ? Mth.PI - 0.62f : 0.62f;
            float px = (rad + 1.6f) * Mth.cos(th), py = cy + (rad + 1.6f) * Mth.sin(th);
            m.rot(b, Mat.CANVAS, px, py, 0, 0, 0, th - Mth.HALF_PI, -1.8f, -1.8f, -13, 3.6f, 3.6f, 26);
            m.rot(b, Mat.CANVAS, px, py, 0, 0, 0, th - Mth.HALF_PI + 0.78f, -1.6f, -1.6f, -12.5f, 3.2f, 3.2f, 25);
            for (int k = -1; k <= 1; k += 2) m.rot(b, Mat.ROPE, px, py, k * 8, 0, 0, th - Mth.HALF_PI, -2.2f, -2.2f, -0.5f, 4.4f, 4.4f, 1);
        }
        // Emblema costurado na lona dos dois lados.
        for (int s = -1; s <= 1; s += 2) {
            float th = s < 0 ? Mth.PI - 1.05f : 1.05f;
            float px = (rad + 1.2f) * Mth.cos(th), py = cy + (rad + 1.2f) * Mth.sin(th);
            m.rot(b, Mat.EMBLEM, px, py, 0, 0, 0, th - Mth.HALF_PI, -6.5f, 0, -8, 13, 0.4f, 16);
        }
        // Frente fechada: lona franzida em faixas, com a boca amarrada.
        for (float y = cy; y < cy + rad; y += 2.4f) {
            float half = Mth.sqrt(Math.max(0, rad * rad - (y - cy) * (y - cy)));
            m.box(b, Mat.CANVAS_IN, -half, y, -43.2f + ((int) y % 2) * 0.3f, half * 2, 2.6f, 0.8f);
        }
        m.box(b, Mat.ROPE, -2, cy + 4, -44.2f, 4, 4, 1);
        // Traseira aberta: abas amarradas aos lados (animadas) e franzido no alto.
        for (float y = cy + rad * 0.72f; y < cy + rad; y += 2.4f) {
            float half = Mth.sqrt(Math.max(0, rad * rad - (y - cy) * (y - cy)));
            m.box(b, Mat.CANVAS, -half, y, 42.4f, half * 2, 2.6f, 0.8f);
        }
        PartDefinition fl = Mat.group(b, "flap_l", -21, cy + 14, 42.8f, 0, 0, 0);
        new Mat("fl").rot(fl, Mat.CANVAS, 0, 0, 0, 0, 0, 0.12f, -2, -18, -0.4f, 7, 18, 0.7f);
        PartDefinition fr = Mat.group(b, "flap_r", 21, cy + 14, 42.8f, 0, 0, 0);
        new Mat("fr").rot(fr, Mat.CANVAS, 0, 0, 0, 0, 0, -0.12f, -5, -18, -0.4f, 7, 18, 0.7f);
        // 0.6.6 (doc 013 §3.1–3.2): por fora a carroça passa fechada. Cortinas nas aberturas laterais e uma aba
        // inteira na traseira, presas pelo alto: enrolam para cima (escala vertical) quando a câmera chega.
        for (int s = -1; s <= 1; s += 2) {
            PartDefinition cg = Mat.group(b, s < 0 ? "curtain_l" : "curtain_r", s * 22.6f, 38.6f, 0, 0, 0, 0);
            Mat cm = new Mat(s < 0 ? "cl" : "cr");
            cm.box(cg, Mat.CANVAS, -0.35f, -14.2f, -13.6f, 0.7f, 14.2f, 27.2f);
            cm.box(cg, Mat.ROPE, -0.6f, -1.2f, -13.8f, 1.2f, 1.2f, 27.6f);   // varão de corda no alto
        }
        float rearTop = cy + rad * 0.72f;
        PartDefinition rg = Mat.group(b, "rear_curtain", 0, rearTop, 43.0f, 0, 0, 0);
        Mat rm = new Mat("rc");
        for (float y = 21.4f; y < rearTop; y += 2.4f) {
            float yy = Math.max(y, cy);
            float half = y < cy ? 23 : Mth.sqrt(Math.max(0, rad * rad - (yy - cy) * (yy - cy)));
            float hgt = Math.min(2.6f, rearTop - y);
            rm.box(rg, Mat.CANVAS, -half, y - rearTop, -0.4f + ((int) y % 2) * 0.25f, half * 2, hgt, 0.8f);
        }
        rm.box(rg, Mat.ROPE, -2, 21.4f - rearTop + 1, 0.3f, 4, 2, 1);          // laço amarrado embaixo

        // Banco do condutor: caixa sob o assento, encosto, apoio de pés inclinado e alça de freio.
        m.box(b, Mat.WOOD_DARK, -22, 16, -54, 44, 2, 12);
        m.box(b, Mat.WOOD, -21, 18, -52, 42, 10, 9);
        m.box(b, Mat.WOOD, -21, 28, -53, 42, 2, 11);
        m.box(b, Mat.LEATHER, -18, 30, -52, 22, 1.2f, 9);           // almofada
        m.box(b, Mat.WOOD, -21, 30, -43.6f, 42, 6, 1.4f);           // encosto
        m.rot(b, Mat.WOOD, 0, 18.5f, -54, -0.35f, 0, 0, -20, -1, -9, 40, 1.4f, 9);
        m.box(b, Mat.WOOD_DARK, -21, 13, -62, 2, 6, 2);
        m.box(b, Mat.WOOD_DARK, 19, 13, -62, 2, 6, 2);
        m.rot(b, Mat.IRON, 18, 20, -48, 0.45f, 0, 0, -0.6f, 0, -0.6f, 1.2f, 14, 1.2f);   // alavanca do freio
        m.box(b, Mat.LEATHER, 17.6f, 32.4f, -54.6f, 2, 2, 2);
        m.box(b, Mat.SACK, 6, 30, -51, 8, 5, 6);                     // embornal ao lado do condutor
        m.box(b, Mat.ROPE, 5.6f, 33, -50.6f, 8.8f, 1, 6.8f);

        // Postes das lanternas e lanternas pendulares (frente, dois lados) + lanterna interna.
        for (int s = -1; s <= 1; s += 2) {
            m.box(b, Mat.WOOD_DARK, s * 22 - 1, 28, -46, 2, 15, 2);
            m.box(b, Mat.IRON, s < 0 ? -24 : 21, 42, -45.5f, 3, 1, 1);
            Vec3 hook = s < 0 ? LANTERN_L : LANTERN_R;
            lantern(Mat.group(b, s < 0 ? "lantern_l" : "lantern_r", (float) hook.x, (float) hook.y, (float) hook.z, 0, 0, 0), s < 0 ? "ll" : "lr");
        }
        lantern(Mat.group(b, "lantern_in", (float) LANTERN_IN.x, (float) LANTERN_IN.y, (float) LANTERN_IN.z, 0, 0, 0), "li");
        return LayerDefinition.create(mesh, 512, 512);
    }

    /** Lanterna de latão: argola, corrente, chapéu, vidros âmbar em quatro faces e base. */
    private static void lantern(PartDefinition g, String p) {
        Mat m = new Mat(p);
        m.box(g, Mat.IRON, -0.4f, -3, -0.4f, 0.8f, 3, 0.8f);
        m.box(g, Mat.BRASS, -2.5f, -4.6f, -2.5f, 5, 1.6f, 5);
        m.box(g, Mat.BRASS, -1.2f, -3.4f, -1.2f, 2.4f, 0.6f, 2.4f);
        m.box(g, Mat.GLASS, -2, -9.6f, -2, 4, 5, 4);
        for (int i = 0; i < 4; i++) {
            float x = (i % 2 == 0) ? -2.3f : 1.7f, z = (i < 2) ? -2.3f : 1.7f;
            m.box(g, Mat.BRASS_DARK, x, -9.8f, z, 0.6f, 5.4f, 0.6f);
        }
        m.box(g, Mat.BRASS, -2.6f, -11, -2.6f, 5.2f, 1.4f, 5.2f);
    }

    public ModelPart body() {
        return body;
    }

    /**
     * Pose do quadro: rodas giram pela distância rodada (px), a caixa balança nas molas com os buracos
     * da estrada, as lanternas pendulam com atraso e as abas da traseira tremulam.
     */
    public void animate(float travelPx, float t, boolean moving, float panic) {
        root.getAllParts().forEach(ModelPart::resetPose);
        for (int i = 0; i < 4; i++) wheels[i].xRot = -travelPx / (i < 2 ? R_FRONT : R_REAR);
        float road = moving ? bump(travelPx) : 0;
        body.y += road * 0.9f + (moving ? Mth.sin(t * 0.9f) * 0.25f : 0);
        body.zRot += moving ? bump(travelPx * 0.7f + 40) * 0.012f : 0;
        body.xRot += moving ? bump(travelPx * 0.5f + 90) * 0.006f : 0;
        float sw = moving ? Mth.sin(t * 0.21f) * 0.16f + road * 0.1f : Mth.sin(t * 0.05f) * 0.03f;
        sw += panic * Mth.sin(t * 1.7f) * 0.5f;
        lanternL.xRot = sw;
        lanternL.zRot = -body.zRot * 6 + Mth.sin(t * 0.17f + 1) * 0.06f;
        lanternR.xRot = sw * 0.92f;
        lanternR.zRot = -body.zRot * 6 + Mth.sin(t * 0.19f + 2) * 0.06f;
        lanternIn.xRot = sw * 0.6f;
        lanternIn.zRot = -body.zRot * 4;
        flapL.zRot = Mth.sin(t * 0.13f) * 0.05f + (moving ? 0.06f : 0);
        flapR.zRot = -Mth.sin(t * 0.11f + 1) * 0.05f - (moving ? 0.06f : 0);
        flapL.xRot = flapR.xRot = moving ? 0.12f + Mth.sin(t * 0.3f) * 0.04f : 0.02f;
        // Lanterna de dentro: balanço limitado (luz macia, sem varrer a lente).
        lanternIn.xRot *= 0.5f;
        lanternIn.zRot *= 0.5f;
        setCurtains(0, 0, t);
    }

    /**
     * 0.6.6: aberturas da lona. rearOpen 0 = aba da traseira fechada, 1 = enrolada no alto; sideOpen o mesmo para as
     * cortinas laterais (abertas por dentro, mostram a floresta real). Chamar depois de {@link #animate}.
     */
    public void setCurtains(float rearOpen, float sideOpen, float t) {
        float r = Mth.clamp(rearOpen, 0, 1), sd = Mth.clamp(sideOpen, 0, 1);
        rear.yScale = 1 - 0.92f * r;
        rear.visible = r < 0.99f;
        rear.xRot = (1 - r) * Mth.sin(t * 0.21f) * 0.015f; // a aba fechada respira com o vento da estrada
        for (ModelPart c : new ModelPart[] {curtainL, curtainR}) {
            c.yScale = 1 - 0.9f * sd;
            c.visible = sd < 0.99f;
        }
    }

    /** Buracos e pedras da estrada: soma de ondas curtas, com solavanco ocasional. */
    public static float bump(float d) {
        float s = Mth.sin(d * 0.09f) * 0.35f + Mth.sin(d * 0.23f + 1.3f) * 0.25f;
        float rock = Mth.sin(d * 0.031f);
        return s + (rock > 0.96f ? (rock - 0.96f) * 25 : 0);
    }

    /** Desenha a carruagem; as lanternas saem com luz própria. */
    public void render(PoseStack pose, VertexConsumer vc, int light) {
        lanternL.visible = lanternR.visible = lanternIn.visible = false;
        root.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
        lanternL.visible = lanternR.visible = lanternIn.visible = true;
        pose.pushPose();
        body.translateAndRotate(pose);
        for (ModelPart l : new ModelPart[] {lanternL, lanternR, lanternIn}) {
            l.render(pose, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
        pose.popPose();
    }

    /** Onde está a chama de cada lanterna (blocos, espaço da carruagem já com balanço). */
    public Vec3 flame(int which) {
        ModelPart l = which == 0 ? lanternL : which == 1 ? lanternR : lanternIn;
        float a = l.xRot, c = l.zRot;
        float dy = -7.2f;
        double x = l.x - dy * Mth.sin(c), y = l.y + dy * Mth.cos(a) * Mth.cos(c), z = l.z + dy * Mth.sin(a);
        return new Vec3(x / 16.0, (y + body.y) / 16.0, z / 16.0);
    }
}
