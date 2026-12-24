package com.ohm.client.avatar;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.ohm.OhmMod;
import com.ohm.profile.Catalog;
import com.ohm.profile.OhmProfile;
import com.ohm.profile.Race;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * Traços tridimensionais dos povos (doc 26, PROPOSTA visual): orelhas, sobrancelha durnai,
 * presas, chifres e focinho, orelhas e cauda animais, placas abissais, guelras e barbatanas,
 * cristais minerais e ramos. Cada traço tem três variações; cores derivam do perfil.
 */
public final class RaceFeatures {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OhmMod.id("tracos"), "main");
    public static final ResourceLocation TEXTURE = OhmMod.id("textures/entity/tracos.png");

    /** Nome de cada peça: FEATURE_variante_cor_n; "h" = cabeça, "b" = tronco. */
    private record Piece(String name, boolean head, Race.Feature feature, int variant, String color) {}

    private static final List<Piece> PIECES = new ArrayList<>();
    private final ModelPart head, body;

    public RaceFeatures(ModelPart root) {
        head = root.getChild("head");
        body = root.getChild("body");
    }

    private static int n;

    private static void add(PartDefinition parent, boolean isHead, Race.Feature f, int v, String color, CubeListBuilder cubes, PartPose pose) {
        String name = f.name() + "_" + v + "_" + color + "_" + (n++);
        parent.addOrReplaceChild(name, cubes, pose);
        PIECES.add(new Piece(name, isHead, f, v, color));
    }

    private static CubeListBuilder box(float x, float y, float z, float w, float h, float d) {
        return CubeListBuilder.create().texOffs(0, 0).addBox(x, y, z, w, h, d);
    }

    public static LayerDefinition create() {
        PIECES.clear();
        n = 0;
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition h = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition b = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        for (int v = 0; v < 3; v++) {
            float s = 1 + v * 0.35f;
            // Sylvari: orelhas longas e pontudas, inclinadas para trás.
            add(h, true, Race.Feature.LONG_EARS, v, "skin", box(-2.5f * s, -1, -0.5f, 2.5f * s, 2, 1), PartPose.offsetAndRotation(-4, -4.5f, 0.5f, 0, -0.35f, 0.55f));
            add(h, true, Race.Feature.LONG_EARS, v, "skin", box(0, -1, -0.5f, 2.5f * s, 2, 1), PartPose.offsetAndRotation(4, -4.5f, 0.5f, 0, 0.35f, -0.55f));
            // Miri: orelhas redondas.
            add(h, true, Race.Feature.ROUND_EARS, v, "skin", box(-1, -1.5f * s, -1.5f * s, 1, 3 * s, 3 * s), PartPose.offset(-4, -5, 0));
            add(h, true, Race.Feature.ROUND_EARS, v, "skin", box(0, -1.5f * s, -1.5f * s, 1, 3 * s, 3 * s), PartPose.offset(4, -5, 0));
            // Durnai: arco de sobrancelha pesado.
            add(h, true, Race.Feature.DURNAI_BROW, v, "skindark", box(-4.2f, -0.6f, -0.8f, 8.4f, 1.2f, 1.2f), PartPose.offset(0, -5, -4));
            // Kharun: presas.
            add(h, true, Race.Feature.TUSKS, v, "ivory", box(-0.5f, -1.2f * s, -0.5f, 1, 1.2f * s + 0.5f, 1), PartPose.offset(-2.5f, -1.2f, -4.3f));
            add(h, true, Race.Feature.TUSKS, v, "ivory", box(-0.5f, -1.2f * s, -0.5f, 1, 1.2f * s + 0.5f, 1), PartPose.offset(2.5f, -1.2f, -4.3f));
            // Tauren: focinho e chifres (curvos, retos, curtos).
            add(h, true, Race.Feature.HORNS_SNOUT, v, "skin", box(-2, -1.5f, -1.5f, 4, 3, 2), PartPose.offset(0, -2.5f, -4));
            float hl = v == 2 ? 2.5f : 4.5f;
            float rz = v == 1 ? 0.15f : 0.5f;
            add(h, true, Race.Feature.HORNS_SNOUT, v, "ivory", box(-hl, -0.75f, -0.75f, hl, 1.5f, 1.5f), PartPose.offsetAndRotation(-3.6f, -7, -0.5f, 0, 0, rz));
            add(h, true, Race.Feature.HORNS_SNOUT, v, "ivory", box(0, -0.75f, -0.75f, hl, 1.5f, 1.5f), PartPose.offsetAndRotation(3.6f, -7, -0.5f, 0, 0, -rz));
            if (v != 2) {
                add(h, true, Race.Feature.HORNS_SNOUT, v, "ivory", box(-0.5f, -2.5f, -0.5f, 1, 2.5f, 1), PartPose.offsetAndRotation(-3.6f - hl * 0.85f, -7 - hl * rz * 0.9f, -0.5f, 0, 0, -0.25f));
                add(h, true, Race.Feature.HORNS_SNOUT, v, "ivory", box(-0.5f, -2.5f, -0.5f, 1, 2.5f, 1), PartPose.offsetAndRotation(3.6f + hl * 0.85f, -7 - hl * rz * 0.9f, -0.5f, 0, 0, 0.25f));
            }
            // Veyri: orelhas animais e cauda.
            float eh = v == 1 ? 1.6f : 2.6f;
            add(h, true, Race.Feature.ANIMAL_EARS_TAIL, v, "hair", box(-1, -eh, -0.5f, 2.2f, eh, 1), PartPose.offsetAndRotation(-2.6f, -8, 0, 0, 0, -0.2f));
            add(h, true, Race.Feature.ANIMAL_EARS_TAIL, v, "hair", box(-1.2f, -eh, -0.5f, 2.2f, eh, 1), PartPose.offsetAndRotation(2.6f, -8, 0, 0, 0, 0.2f));
            add(b, false, Race.Feature.ANIMAL_EARS_TAIL, v, "hair", box(-0.75f, -0.75f, 0, 1.5f, 1.5f, 4 + v * 2.5f), PartPose.offsetAndRotation(0, 10.5f, 2, -0.75f, 0, 0));
            // Nharis: placas abissais (crista e ombreiras naturais).
            add(h, true, Race.Feature.ABYSSAL_PLATES, v, "plate", box(-0.6f, -1.5f - v * 0.5f, -3.5f, 1.2f, 1.5f + v * 0.5f, 7), PartPose.offset(0, -8, 0));
            add(b, false, Race.Feature.ABYSSAL_PLATES, v, "plate", box(-2, -1, -2.6f, 3, 1.5f, 5.2f), PartPose.offsetAndRotation(-4.5f, 0.6f, 0, 0, 0, 0.35f));
            add(b, false, Race.Feature.ABYSSAL_PLATES, v, "plate", box(-1, -1, -2.6f, 3, 1.5f, 5.2f), PartPose.offsetAndRotation(4.5f, 0.6f, 0, 0, 0, -0.35f));
            // Thalarii: barbatanas auriculares, crista e guelras.
            add(h, true, Race.Feature.GILLS_FINS, v, "fin", box(-0.4f, -1.5f, -1, 0.8f, 3 + v, 3), PartPose.offsetAndRotation(-4.3f, -5, 0.5f, 0, -0.5f, 0));
            add(h, true, Race.Feature.GILLS_FINS, v, "fin", box(-0.4f, -1.5f, -1, 0.8f, 3 + v, 3), PartPose.offsetAndRotation(4.3f, -5, 0.5f, 0, 0.5f, 0));
            if (v > 0) add(h, true, Race.Feature.GILLS_FINS, v, "fin", box(-0.4f, -2, -3, 0.8f, 2, 6), PartPose.offset(0, -8, 0.5f));
            add(h, true, Race.Feature.GILLS_FINS, v, "skindark", box(-0.2f, -1.5f, -0.5f, 0.4f, 2, 1.5f), PartPose.offset(-4.1f, -1.5f, 0));
            add(h, true, Race.Feature.GILLS_FINS, v, "skindark", box(-0.2f, -1.5f, -0.5f, 0.4f, 2, 1.5f), PartPose.offset(4.1f, -1.5f, 0));
            // Kethrai: cristais minerais nos ombros e na fronte.
            add(b, false, Race.Feature.MINERAL, v, "crystal", box(-0.8f, -2 - v, -0.8f, 1.6f, 2 + v, 1.6f), PartPose.offsetAndRotation(-3.5f, 0.2f, 0.5f, 0.2f, 0, 0.45f));
            add(b, false, Race.Feature.MINERAL, v, "crystal", box(-0.8f, -2 - v, -0.8f, 1.6f, 2 + v, 1.6f), PartPose.offsetAndRotation(3.5f, 0.2f, 0.5f, 0.2f, 0, -0.45f));
            add(h, true, Race.Feature.MINERAL, v, "crystal", box(-0.5f, -1.8f, -0.5f, 1, 1.8f, 1), PartPose.offsetAndRotation(-1.5f, -8, -2.5f, -0.3f, 0, -0.2f));
            if (v != 1) add(h, true, Race.Feature.MINERAL, v, "crystal", box(-0.5f, -2.4f, -0.5f, 1, 2.4f, 1), PartPose.offsetAndRotation(1.5f, -8, -1.5f, -0.2f, 0, 0.25f));
            // Rhyven: ramos que brotam da cabeça (com folhas na ponta).
            float bl = 3 + v * 1.5f;
            add(h, true, Race.Feature.BRANCHES, v, "bark", box(-0.5f, -bl, -0.5f, 1, bl, 1), PartPose.offsetAndRotation(-2.5f, -8, 0, -0.2f, 0, -0.45f));
            add(h, true, Race.Feature.BRANCHES, v, "bark", box(-0.5f, -bl, -0.5f, 1, bl, 1), PartPose.offsetAndRotation(2.5f, -8, 0, -0.2f, 0, 0.45f));
            add(h, true, Race.Feature.BRANCHES, v, "bark", box(-0.4f, -2, -0.4f, 0.8f, 2, 0.8f), PartPose.offsetAndRotation(-2.5f - bl * 0.42f, -8 - bl * 0.85f, 0, 0, 0, 0.6f));
            add(h, true, Race.Feature.BRANCHES, v, "bark", box(-0.4f, -2, -0.4f, 0.8f, 2, 0.8f), PartPose.offsetAndRotation(2.5f + bl * 0.42f, -8 - bl * 0.85f, 0, 0, 0, -0.6f));
            add(h, true, Race.Feature.BRANCHES, v, "leaf", box(-1, -1, -1, 2, 1.5f, 2), PartPose.offset(-2.5f - bl * 0.45f, -8 - bl * 0.95f, 0));
            if (v == 2) add(h, true, Race.Feature.BRANCHES, v, "leaf", box(-1, -1, -1, 2, 1.5f, 2), PartPose.offset(2.5f + bl * 0.45f, -8 - bl * 0.95f, 0));
        }
        return LayerDefinition.create(mesh, 16, 16);
    }

    public static int color(String kind, OhmProfile p) {
        int[] skins = Catalog.skins(p.race());
        int skin = skins[Math.floorMod(p.get(OhmProfile.SKIN), skins.length)];
        return switch (kind) {
            case "skin" -> skin;
            case "skindark" -> SkinPainter.shade(skin, 0.78f);
            case "ivory" -> 0xFFE6DCC4;
            case "hair" -> Catalog.HAIR_COLORS[p.get(OhmProfile.HAIR_COLOR) % Catalog.HAIR_COLORS.length];
            case "plate" -> SkinPainter.mix(SkinPainter.shade(skin, 0.42f), 0xFF3B2A52, 0.4f);
            case "fin" -> SkinPainter.mix(skin, 0xFF4F8A92, 0.35f);
            case "crystal" -> p.get(OhmProfile.FEATURE) == 1 ? 0xFFB8C8D8 : 0xFFA58AF0;
            case "bark" -> 0xFF5E4630;
            case "leaf" -> 0xFF6F9A52;
            default -> 0xFFFFFFFF;
        };
    }

    /** Desenha os traços do povo copiando a pose da cabeça e do tronco do modelo humanoide. */
    public void render(HumanoidModel<?> model, OhmProfile p, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        head.copyFrom(model.head);
        body.copyFrom(model.body);
        pieces(p, pose, buffers, light, overlay, true, true);
    }

    /** 0.10.3: a pilha já está na articulação do corpo animado, com o pescoço na origem; a pose do modelo do jogo não vale. */
    private void attached(boolean ofHead, OhmProfile p, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ModelPart parent = ofHead ? head : body;
        parent.setPos(0, 0, 0);
        parent.setRotation(0, 0, 0);
        parent.xScale = parent.yScale = parent.zScale = 1;
        pieces(p, pose, buffers, light, overlay, ofHead, !ofHead);
    }

    private void pieces(OhmProfile p, PoseStack pose, MultiBufferSource buffers, int light, int overlay, boolean ofHead, boolean ofBody) {
        Race.Feature f = p.race().feature;
        if (f == Race.Feature.NONE) return;
        int v = Math.floorMod(p.get(OhmProfile.FEATURE), Catalog.featureCount(p.race()));
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        for (Piece pc : PIECES) {
            if (pc.feature != f || pc.variant != v || !(pc.head ? ofHead : ofBody)) continue;
            ModelPart parent = pc.head ? head : body;
            ModelPart part = parent.getChild(pc.name);
            pose.pushPose();
            parent.translateAndRotate(pose);
            part.render(pose, vc, light, overlay, color(pc.color, p));
            pose.popPose();
        }
    }

    /** O corpo sendo desenhado agora é o do Epic Fight: a pilha da camada já está na articulação. */
    public static boolean animated() { return Traits.animated; }

    /**
     * Traços do jogador, uma camada por articulação (0.10.3). O Epic Fight troca o corpo pelo dele e só repete as camadas de
     * classe que conhece: a anterior era anônima, passava por RenderLayer genérica e sumia em combate. Estas têm nome e são
     * presas à cabeça e ao peito em {@link com.ohm.compat.EpicFightLooks}. No corpo do jogo desenham como sempre.
     */
    public abstract static class Traits extends net.minecraft.client.renderer.entity.layers.RenderLayer<net.minecraft.client.player.AbstractClientPlayer, net.minecraft.client.model.PlayerModel<net.minecraft.client.player.AbstractClientPlayer>> {
        /** O corpo animado está sendo desenhado agora (o do jogo não chegou a ser). */
        static boolean animated;
        private final RaceFeatures feats;
        private final boolean head;

        Traits(net.minecraft.client.renderer.entity.player.PlayerRenderer parent, RaceFeatures feats, boolean head) {
            super(parent);
            this.feats = feats;
            this.head = head;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buf, int light, net.minecraft.client.player.AbstractClientPlayer e, float limb, float limbAmt, float pt, float age, float yaw, float pitch) {
            OhmProfile p = com.ohm.client.ClientState.profileOf(e.getUUID());
            if (p == null || e.isInvisible()) return;
            int overlay = LivingEntityRenderer.getOverlayCoords(e, 0);
            if (animated) { feats.attached(head, p, pose, buf, light, overlay); return; }
            feats.head.copyFrom(getParentModel().head);
            feats.body.copyFrom(getParentModel().body);
            feats.pieces(p, pose, buf, light, overlay, head, !head);
        }
    }

    public static final class HeadTraits extends Traits {
        HeadTraits(net.minecraft.client.renderer.entity.player.PlayerRenderer parent, RaceFeatures feats) { super(parent, feats, true); }
    }

    public static final class BodyTraits extends Traits {
        BodyTraits(net.minecraft.client.renderer.entity.player.PlayerRenderer parent, RaceFeatures feats) { super(parent, feats, false); }
    }

    /** Camada para renderizadores humanoides sem o corpo do Epic Fight (sobreviventes e moradores). */
    public static <E extends net.minecraft.world.entity.LivingEntity, M extends HumanoidModel<E>> net.minecraft.client.renderer.entity.layers.RenderLayer<E, M> layer(
            LivingEntityRenderer<E, M> parent, RaceFeatures feats, java.util.function.Function<E, OhmProfile> profile) {
        return new net.minecraft.client.renderer.entity.layers.RenderLayer<>(parent) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buf, int light, E e, float limb, float limbAmt, float pt, float age, float yaw, float pitch) {
                OhmProfile p = profile.apply(e);
                if (p != null && !e.isInvisible()) {
                    feats.render(getParentModel(), p, pose, buf, light, LivingEntityRenderer.getOverlayCoords(e, 0));
                }
            }
        };
    }
}
