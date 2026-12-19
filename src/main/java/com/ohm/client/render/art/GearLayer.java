package com.ohm.client.render.art;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.ohm.OhmMod;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import java.util.EnumSet;
import java.util.function.Function;

/**
 * Peças tridimensionais sobre os personagens (0.6.0): chapéus, capuz, elmo, trança, cachecol, capa curta,
 * bolsa a tiracolo, avental e braçadeiras. Dão silhueta própria a Tess, Tessa, Hale e aos moradores
 * sem trocar o corpo (a pele e os traços continuam do sistema de criação). Atlas: carruagem.png.
 * Coordenadas do modelo humanoide do Minecraft (y para baixo), presas à cabeça, ao tronco e aos braços.
 */
public final class GearLayer<T extends LivingEntity> extends RenderLayer<T, PlayerModel<T>> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OhmMod.id("acessorios"), "main");

    public enum Piece { WIDE_HAT, CAP, HOOD, HELMET, BRAID, SCARF, CAPE, SATCHEL, APRON, BRACERS, PAULDRONS,
        /** 0.6.1, prancha caravana: Hale e Tess iguais no banco e no destroço. */
        TEAL_HOOD, TEAL_CLOAK, BEARD, CURLS, WINE_COAT }

    private final ModelPart head, body, armL, armR;
    private final java.util.Map<Piece, ModelPart[]> parts = new java.util.EnumMap<>(Piece.class);
    private final Function<T, EnumSet<Piece>> pick;

    public GearLayer(RenderLayerParent<T, PlayerModel<T>> parent, ModelPart root, Function<T, EnumSet<Piece>> pick) {
        super(parent);
        this.pick = pick;
        head = root.getChild("head");
        body = root.getChild("body");
        armL = root.getChild("arm_l");
        armR = root.getChild("arm_r");
        for (Piece p : Piece.values()) {
            String n = p.name().toLowerCase();
            parts.put(p, new ModelPart[] {child(head, n), child(body, n), child(armL, n), child(armR, n)});
        }
    }

    private static ModelPart child(ModelPart p, String n) {
        return p.hasChild(n) ? p.getChild(n) : null;
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        PartDefinition head = Mat.group(r, "head", 0, 0, 0, 0, 0, 0);
        PartDefinition body = Mat.group(r, "body", 0, 0, 0, 0, 0, 0);
        PartDefinition armL = Mat.group(r, "arm_l", 0, 0, 0, 0, 0, 0);
        PartDefinition armR = Mat.group(r, "arm_r", 0, 0, 0, 0, 0, 0);
        Mat m = new Mat("g");
        // Chapéu de aba larga (Hale, mercadores): aba levemente caída na frente, copa e fita âmbar.
        PartDefinition hat = Mat.group(head, "wide_hat", 0, 0, 0, 0, 0, 0);
        m.box(hat, Mat.HAT, -7, -8.7f, -7, 14, 0.8f, 14);
        m.box(hat, Mat.HAT, -4.4f, -12.2f, -4.4f, 8.8f, 3.6f, 8.8f);
        m.box(hat, Mat.SCARF, -4.5f, -9.6f, -4.5f, 9, 1, 9);
        m.rot(hat, Mat.HAT, 0, -8.3f, -7, 0.25f, 0, 0, -7, 0, -1.8f, 14, 0.8f, 1.8f);
        // Gorro de pano (moradores).
        PartDefinition cap = Mat.group(head, "cap", 0, 0, 0, 0, 0, 0);
        m.box(cap, Mat.BLANKET, -4.5f, -9.2f, -4.5f, 9, 2.6f, 9);
        m.rot(cap, Mat.BLANKET, 0, -7, -4.5f, 0.2f, 0, 0, -4, 0, -2.4f, 8, 0.6f, 2.4f);
        m.rot(cap, Mat.BLANKET, 0, -9.2f, 2, -0.5f, 0, 0.3f, -2, -2, 0, 4, 2.5f, 4);
        // Capuz (sacerdote, viajantes): topo, laterais, nuca e a dobra que cai nas costas.
        PartDefinition hood = Mat.group(head, "hood", 0, 0, 0, 0, 0, 0);
        m.box(hood, Mat.COAT, -4.7f, -8.9f, -4.4f, 9.4f, 1.1f, 9.2f);
        m.box(hood, Mat.COAT, -4.8f, -8.2f, -4.2f, 0.8f, 8, 9);
        m.box(hood, Mat.COAT, 4.0f, -8.2f, -4.2f, 0.8f, 8, 9);
        m.box(hood, Mat.COAT, -4.7f, -8.2f, 4.0f, 9.4f, 8.6f, 0.8f);
        m.box(hood, Mat.COAT, -4.9f, -9, -4.7f, 9.8f, 1.4f, 0.8f);
        // Elmo da guarda: calota de ferro, aba, protetor nasal e crista de latão.
        PartDefinition helm = Mat.group(head, "helmet", 0, 0, 0, 0, 0, 0);
        m.box(helm, Mat.IRON, -4.6f, -9.3f, -4.6f, 9.2f, 4.2f, 9.2f);
        m.box(helm, Mat.IRON, -5.2f, -5.4f, -5.2f, 10.4f, 0.8f, 10.4f);
        m.box(helm, Mat.IRON, -0.6f, -5.2f, -5.1f, 1.2f, 3.2f, 0.6f);
        m.box(helm, Mat.BRASS, -0.5f, -10.6f, -4, 1, 1.4f, 8);
        // Trança (Tessa): cabelo sobre a nuca e a trança caindo pelas costas.
        PartDefinition braid = Mat.group(head, "braid", 0, 0, 0, 0, 0, 0);
        m.box(braid, Mat.HAIR, -4.3f, -8.4f, 1.2f, 8.6f, 6, 3.2f);
        m.rot(braid, Mat.HAIR, 0, -2.5f, 4.2f, 0.25f, 0, 0, -1.1f, 0, -1.1f, 2.2f, 3, 2.2f);
        m.rot(braid, Mat.HAIR, 0, 0.4f, 4.9f, 0.15f, 0, 0, -1, 0, -1, 2, 3, 2);
        m.rot(braid, Mat.HAIR, 0, 3.2f, 5.3f, 0.1f, 0, 0, -0.9f, 0, -0.9f, 1.8f, 3, 1.8f);
        m.rot(braid, Mat.LEATHER, 0, 6.1f, 5.6f, 0.1f, 0, 0, -1, 0, -1, 2, 0.9f, 2);
        // Cachecol âmbar de Havenfall com a ponta solta.
        PartDefinition scarf = Mat.group(body, "scarf", 0, 0, 0, 0, 0, 0);
        m.box(scarf, Mat.SCARF, -4.5f, -0.4f, -2.6f, 9, 2.6f, 5.2f);
        m.rot(scarf, Mat.SCARF, 1.8f, 1.6f, -2.6f, -0.08f, 0, -0.1f, -1.1f, 0, -0.6f, 2.2f, 6, 0.6f);
        // Capa curta de viagem (azul-petróleo de Eldhollow) com fecho de cobre.
        PartDefinition cape = Mat.group(body, "cape", 0, 0, 0, 0, 0, 0);
        m.rot(cape, Mat.BLANKET, 0, 0, 2.1f, 0.08f, 0, 0, -4.8f, 0, 0, 9.6f, 13, 0.8f);
        m.box(cape, Mat.BLANKET, -4.9f, -0.5f, -2.4f, 9.8f, 1.6f, 4.8f);
        m.box(cape, Mat.BRASS, -0.8f, 0.2f, -2.7f, 1.6f, 1.4f, 0.4f);
        // Bolsa a tiracolo: alça em diagonal e bolsa no quadril.
        PartDefinition sat = Mat.group(body, "satchel", 0, 0, 0, 0, 0, 0);
        m.rot(sat, Mat.LEATHER, 0, 6, -2.3f, 0, 0, 0.75f, -0.8f, -7.5f, -0.3f, 1.6f, 15, 0.5f);
        m.rot(sat, Mat.LEATHER, 0, 6, 2.1f, 0, 0, 0.75f, -0.8f, -7.5f, -0.2f, 1.6f, 15, 0.5f);
        m.box(sat, Mat.LEATHER, 3.6f, 8.6f, -2.4f, 2.6f, 4.2f, 4.8f);
        m.box(sat, Mat.BRASS, 6.1f, 9.6f, -0.6f, 0.4f, 1.2f, 1.2f);
        // Avental de couro (ferreiro).
        PartDefinition ap = Mat.group(body, "apron", 0, 0, 0, 0, 0, 0);
        m.box(ap, Mat.LEATHER, -3.8f, 2.5f, -2.7f, 7.6f, 12, 0.6f);
        m.box(ap, Mat.LEATHER, -4.3f, 6.5f, -2.5f, 8.6f, 1, 5);
        // Braçadeiras de couro (Tessa, guardas).
        for (PartDefinition arm : new PartDefinition[] {armL, armR}) {
            PartDefinition br = Mat.group(arm, "bracers", 0, 0, 0, 0, 0, 0);
            m.box(br, Mat.LEATHER, arm == armL ? -1.3f : -2.7f, 5.5f, -2.3f, 4, 4.2f, 4.6f);
            m.box(br, Mat.BRASS_DARK, arm == armL ? -1.4f : -2.8f, 6.6f, -2.4f, 4.2f, 0.6f, 4.8f);
            PartDefinition pd = Mat.group(arm, "pauldrons", 0, 0, 0, 0, 0, 0);
            m.box(pd, Mat.IRON, arm == armL ? -1.6f : -3.4f, -2.6f, -2.6f, 5, 2.4f, 5.2f);
            m.box(pd, Mat.RED, arm == armL ? -1.5f : -3.3f, -0.4f, -2.5f, 4.8f, 1.6f, 5);
        }
        // ---- 0.6.1 (prancha caravana) ----
        // Capuz azul-petróleo do Hale, com a borda caída sobre a testa.
        PartDefinition th = Mat.group(head, "teal_hood", 0, 0, 0, 0, 0, 0);
        m.box(th, Mat.CLOAK_TEAL, -4.8f, -9.1f, -4.5f, 9.6f, 1.2f, 9.4f);
        m.box(th, Mat.CLOAK_TEAL, -4.9f, -8.3f, -4.3f, 0.9f, 8.4f, 9.2f);
        m.box(th, Mat.CLOAK_TEAL, 4.0f, -8.3f, -4.3f, 0.9f, 8.4f, 9.2f);
        m.box(th, Mat.CLOAK_TEAL, -4.8f, -8.3f, 4.0f, 9.6f, 9.4f, 0.9f);
        m.box(th, Mat.CLOAK_TEAL, -5.0f, -9.2f, -4.9f, 10, 1.6f, 0.9f);
        m.rot(th, Mat.CLOAK_TEAL, 0, 0.6f, 4.4f, 0.35f, 0, 0, -2.5f, 0, -0.5f, 5, 4, 1);   // ponta do capuz nas costas
        // Manto: ombros cobertos e queda até a dobra do joelho.
        PartDefinition tc = Mat.group(body, "teal_cloak", 0, 0, 0, 0, 0, 0);
        m.box(tc, Mat.CLOAK_TEAL, -5.0f, -0.6f, -2.8f, 10, 4.2f, 5.6f);
        m.rot(tc, Mat.CLOAK_TEAL, 0, 0, 2.3f, 0.06f, 0, 0, -5, 0, 0, 10, 17, 0.9f);
        m.box(tc, Mat.BRASS, -0.9f, 0.4f, -3.1f, 1.8f, 1.6f, 0.4f);
        // Barba cheia.
        PartDefinition bd = Mat.group(head, "beard", 0, 0, 0, 0, 0, 0);
        m.box(bd, Mat.BEARD, -4.1f, -3.2f, -4.5f, 8.2f, 3.6f, 1.2f);
        m.box(bd, Mat.BEARD, -3.2f, -0.2f, -4.4f, 6.4f, 1.8f, 2.2f);
        m.box(bd, Mat.BEARD, -4.2f, -5.2f, -4.4f, 1.2f, 2.4f, 4.4f);
        m.box(bd, Mat.BEARD, 3.0f, -5.2f, -4.4f, 1.2f, 2.4f, 4.4f);
        // Cabelo escuro cacheado: volume em cima e nos lados, cachos soltos na testa.
        PartDefinition cu = Mat.group(head, "curls", 0, 0, 0, 0, 0, 0);
        m.box(cu, Mat.CURLS, -4.6f, -9.4f, -4.6f, 9.2f, 2.2f, 9.2f);
        m.box(cu, Mat.CURLS, -4.7f, -7.6f, -1.5f, 1.2f, 4.2f, 6.2f);
        m.box(cu, Mat.CURLS, 3.5f, -7.6f, -1.5f, 1.2f, 4.2f, 6.2f);
        m.box(cu, Mat.CURLS, -4.5f, -7.6f, 3.6f, 9, 5.4f, 1.1f);
        m.box(cu, Mat.CURLS, -3.4f, -7.8f, -4.9f, 2.2f, 1.6f, 0.8f);
        m.box(cu, Mat.CURLS, 0.4f, -7.9f, -4.9f, 2.6f, 1.4f, 0.8f);
        // Casaco vinho com debrum dourado e cinto, abaixo do quadril; mangas.
        PartDefinition wc = Mat.group(body, "wine_coat", 0, 0, 0, 0, 0, 0);
        m.box(wc, Mat.WINE, -4.35f, -0.3f, -2.35f, 8.7f, 15.2f, 4.7f);
        m.box(wc, Mat.LEATHER, -4.5f, 7.6f, -2.5f, 9, 1.2f, 5);
        m.box(wc, Mat.BRASS, -0.8f, 7.4f, -2.75f, 1.6f, 1.6f, 0.4f);
        m.box(wc, Mat.BRASS, -0.4f, -0.2f, -2.6f, 0.8f, 7.4f, 0.3f);
        for (PartDefinition arm : new PartDefinition[] {armL, armR}) {
            PartDefinition sl = Mat.group(arm, "wine_coat", 0, 0, 0, 0, 0, 0);
            m.box(sl, Mat.WINE, arm == armL ? -1.3f : -3.3f, -2.3f, -2.3f, 4.6f, 9.6f, 4.6f);
            m.box(sl, Mat.BRASS, arm == armL ? -1.4f : -3.4f, 6.6f, -2.4f, 4.8f, 0.8f, 4.8f);
        }
        return LayerDefinition.create(mesh, 512, 512);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, T e, float limb, float limbAmt, float pt, float age, float yaw, float pitch) {
        if (e.isInvisible()) return;
        EnumSet<Piece> set = pick.apply(e);
        if (set.isEmpty()) return;
        PlayerModel<T> pm = getParentModel();
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(CarriageModel.TEX));
        ModelPart[] anchors = {pm.head, pm.body, pm.leftArm, pm.rightArm};
        for (Piece p : set) {
            ModelPart[] ps = parts.get(p);
            for (int i = 0; i < 4; i++) {
                if (ps[i] == null) continue;
                pose.pushPose();
                anchors[i].translateAndRotate(pose);
                if (p == Piece.CAPE || (p == Piece.TEAL_CLOAK && i == 1)) ps[i].xRot = 0.05f + Math.min(0.5f, limbAmt * 0.6f) + Mth.sin(age * 0.07f) * 0.02f;
                ps[i].render(pose, vc, light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        }
    }
}
