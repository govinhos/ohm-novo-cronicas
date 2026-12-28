package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.ohm.OhmMod;
import com.ohm.client.avatar.RaceFeatures;
import com.ohm.client.render.bb.GarcaMalha;
import com.ohm.client.render.bb.JavaliMalha;
import com.ohm.client.render.bb.NharMalha;
import com.ohm.client.render.bb.PrimordialMalha;
import com.ohm.combat.WeaponFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Vector3f;

import java.util.List;

/**
 * O corpo de Nhar em peça (0.10.8, orientação 030): braços, costelas, formas e cascas vêm do Blockbench
 * ({@code arte/blockbench/nhar_formas.bbmodel}), forma e movimento. Aqui só se escolhe qual peça, em qual articulação e qual
 * movimento. As peças são camadas do jogador presas ao corpo animado do Epic Fight ({@link com.ohm.compat.EpicFightLooks}): seguem
 * esquiva, golpe, armadura e a altura do povo. O que o servidor diz continua sendo a única fonte de tempo ({@link WeaponMarks}).
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class NharBody {
    private static final ModelLayerLocation LAYER = new ModelLayerLocation(OhmMod.id("nhar_formas"), "main"), GREAT = new ModelLayerLocation(OhmMod.id("nhar_primordial"), "main");
    private static final ResourceLocation SKIN = tex("nhar_formas"), GREAT_SKIN = tex("nhar_primordial"), BOAR = tex("ossada_javali_sulco"), CRAWLER = tex("ossada_rastejante_silex"), HERON = tex("ossada_garca_foice");
    private static final int NHAR = 3, ANCIENT = 14, ARMS = 15, RIBS = 16, RELIC = 17, CORTEGE = 18;
    /** 0.10.14: as teclas de combat/NharFour. As fases do desenho dele começam em 10. */
    private static final int BONES = 20, SHELL = 21, MARCH = 22, PRIMAL = 23, SCENE = 10;
    /** Do ombro ao cotovelo no corpo do jogo, que não dobra o braço (o do Epic Fight tem articulação própria). */
    private static final float ELBOW = 0.3f;
    private static Rig nhar, great, boar, crawler, heron;

    private NharBody() {}

    private static ResourceLocation tex(String name) { return OhmMod.id("textures/entity/" + name + ".png"); }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) { event.registerLayerDefinition(LAYER, NharMalha::create); event.registerLayerDefinition(GREAT, PrimordialMalha::create); }

    /** Malha do Blockbench com os seus movimentos, sem criatura por trás. */
    private static final class Rig extends HierarchicalModel<Entity> {
        private final ModelPart root;
        private final Vector3f cache = new Vector3f();
        Rig(ModelLayerLocation at) { root = Minecraft.getInstance().getEntityModels().bakeLayer(at); }
        @Override public ModelPart root() { return root; }
        @Override public void setupAnim(Entity e, float limb, float amount, float age, float yaw, float pitch) {}
        /** Volta a peça ao repouso; os movimentos se somam depois. */
        ModelPart rest(String piece) {
            ModelPart p = piece == null ? root : root.getChild(piece);
            p.getAllParts().forEach(ModelPart::resetPose);
            return p;
        }
        Rig play(AnimationDefinition d, float ticks) { return play(d, ticks, 1); }
        Rig play(AnimationDefinition d, float ticks, float weight) {
            if (ticks >= 0 && weight > 0) KeyframeAnimations.animate(this, d, (long) (ticks * 50), weight, cache);
            return this;
        }
    }

    private static Rig nhar() { return nhar == null ? nhar = new Rig(LAYER) : nhar; }
    private static Rig great() { return great == null ? great = new Rig(GREAT) : great; }

    // ------------------------------------------------------------------ o que este corpo veste agora
    private static final class Look {
        WeaponMarks.Fx arms, right, left, ribs, struck, beast, shell, claws, plates, ancient, cortege, bones, all, viva, primal, omen, blow;
        int hits;
        float pt;
        Entity who;

        static Look of(Entity e, float pt) {
            Look l = null;
            for (WeaponMarks.Fx f : WeaponMarks.alive()) {
                boolean trail = f.kind == WeaponFx.TRAIL && (int) f.v[0] == NHAR && (int) f.v[3] == e.getId();
                if (!trail && !(f.kind == WeaponFx.BODY && (int) f.v[1] == NHAR && (int) f.v[0] == e.getId())) continue;
                if (l == null) { l = new Look(); l.pt = pt; l.who = e; }
                if (trail) l.trail(f, (int) f.v[1], (int) f.v[2]);
                else switch ((int) f.v[2]) {
                    case 1 -> l.claws = f;
                    case 2 -> l.plates = f;
                    case 3 -> { int form = Math.round(f.v[4]); if (form == 1) l.beast = f; else if (form == 2) l.shell = f; }
                    default -> { }
                }
            }
            return l;
        }

        private void trail(WeaponMarks.Fx f, int k, int phase) {
            switch (k) {
                case ARMS -> { if (phase == 0) arms = f; else if (f.v[10] > 0) right = f; else left = f; }
                case RIBS -> { if (phase == 0) ribs = f; else if (phase == 2) struck = f; }
                case CORTEGE -> { if (phase == 0) cortege = f; }
                case ANCIENT -> { if (phase < 20) ancient = f; }
                case BONES -> { if (phase == SCENE) bones = f; else if (phase == SCENE + 1) { if (f.v[10] > 0) right = f; else if (f.v[10] < 0) left = f; else all = f; } }
                case SHELL -> { if (phase == SCENE) viva = f; else if (phase == SCENE + 1 && f.v[10] > hits) { hits = (int) f.v[10]; struck = f; } }
                case PRIMAL -> { if (phase == SCENE) primal = f; else if (phase == SCENE + 8) omen = f; else if (phase > SCENE && phase <= SCENE + 4) blow = f; }
                default -> { }
            }
        }
        float age(WeaponMarks.Fx f) { return f == null ? -1 : WeaponMarks.age(f, pt); }
        boolean beastly() { return beast != null || ancient != null && (int) ancient.v[2] % 10 == 1; }
        boolean shelled() { return shell != null || ancient != null && (int) ancient.v[2] % 10 == 2; }
        WeaponMarks.Fx form() { return beast != null ? beast : shell != null ? shell : ancient; }
    }

    /** Recolhe nos últimos ticks, para a peça nunca sumir de um quadro para o outro. */
    private static float end(WeaponMarks.Fx f, float age) { return Mth.clamp((f.life - age) / 6, 0, 1); }

    private static void show(ModelPart piece, float size, PoseStack pose, VertexConsumer vc, int light, int overlay) {
        if (size <= 0.02f) return;
        pose.pushPose();
        pose.scale(size, size, size);
        piece.render(pose, vc, light, overlay);
        pose.popPose();
    }

    private static void back(Look l, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(SKIN));
        Rig r = nhar();
        if (l.arms != null) {
            float a = l.age(l.arms);
            ModelPart p = r.rest("membros");
            r.play(NharMalha.MEMBROS_NASCE, a).play(NharMalha.MEMBROS_RESPIRA, a, SpellMarks.in(Math.max(0, a - 8), 8)).play(NharMalha.MEMBROS_GOLPE_D, l.age(l.right)).play(NharMalha.MEMBROS_GOLPE_E, l.age(l.left));
            float size = end(l.arms, a);
            show(p, size, pose, vc, light, overlay);
            if (a > 6 && size > 0.9f) { claw(l, p, "mb_", 0, "d", pose); claw(l, p, "mb_", 1, "e", pose); }
        }
        if (l.ribs != null) {
            float a = l.age(l.ribs);
            boolean right = l.ribs.v[10] >= 0;
            ModelPart p = r.rest("costelas");
            r.play(right ? NharMalha.COSTELAS_D : NharMalha.COSTELAS_E, a).play(right ? NharMalha.COSTELAS_APARA_D : NharMalha.COSTELAS_APARA_E, l.age(l.struck));
            show(p, end(l.ribs, a), pose, vc, light, overlay);
        }
        WeaponMarks.Fx form = l.form();
        if (form != null) {
            float a = l.age(form);
            boolean beast = l.beastly();
            ModelPart p = r.rest(beast ? "predador" : "carapaca");
            if (beast) r.play(NharMalha.PREDADOR_NASCE, a).play(NharMalha.PREDADOR_RESPIRA, a, SpellMarks.in(Math.max(0, a - 10), 8));
            else r.play(NharMalha.CARAPACA_NASCE, a).play(NharMalha.CARAPACA_RESPIRA, a, SpellMarks.in(Math.max(0, a - 10), 8));
            show(p, end(form, a), pose, vc, light, overlay);
        }
        if (l.ancient != null) {
            float a = l.age(l.ancient);
            ModelPart p = r.rest((int) l.ancient.v[2] % 10 == 1 ? "fera" : "casco");
            r.play(NharMalha.ANCESTRAL_NASCE, a).play(NharMalha.ANCESTRAL_RESPIRA, a, SpellMarks.in(Math.max(0, a - 14), 8));
            show(p, end(l.ancient, a), pose, vc, light, overlay);
        }
        if (l.cortege != null) {
            float a = l.age(l.cortege);
            ModelPart p = r.rest("cortejo");
            r.play(NharMalha.CORTEJO_NASCE, a).play(NharMalha.CORTEJO_RESPIRA, a, SpellMarks.in(Math.max(0, a - 18), 10));
            show(p, end(l.cortege, a), pose, vc, light, overlay);
        }
        if (l.primal == null && l.omen == null && l.bones == null && l.viva == null) return;
        r = great(); // peças de arte/blockbench/nhar_primordial.bbmodel, com textura própria
        VertexConsumer big = buf.getBuffer(RenderType.entityCutoutNoCull(GREAT_SKIN));
        if (l.primal != null || l.omen != null) { // a transformação começa no preparo e segue na forma sem emenda
            float a = l.primal == null ? l.age(l.omen) : l.age(l.primal) + WAKE, b = l.age(l.blow);
            ModelPart p = r.rest("primordial");
            r.play(PrimordialMalha.PRIMORDIAL_NASCE, a).play(PrimordialMalha.PRIMORDIAL_RESPIRA, a, SpellMarks.in(Math.max(0, a - 26), 8));
            if (l.blow != null) r.play(switch ((int) l.blow.v[2] - SCENE) { case 1 -> PrimordialMalha.PRIMORDIAL_GARRA_D; case 2 -> PrimordialMalha.PRIMORDIAL_GARRA_E; case 3 -> PrimordialMalha.PRIMORDIAL_ESMAGA; default -> PrimordialMalha.PRIMORDIAL_BOTE; }, b);
            show(p, swell(a) * (l.primal == null ? 1 : end(l.primal, l.age(l.primal))), pose, big, light, overlay);
            if (a > WAKE) { claw(l, p, "pb_", 0, "d", pose); claw(l, p, "pb_", 1, "e", pose); }
        }
        if (l.bones != null) {
            float a = l.age(l.bones), size = end(l.bones, a);
            ModelPart p = r.rest("profana");
            r.play(PrimordialMalha.PROFANA_NASCE, a).play(PrimordialMalha.PROFANA_RESPIRA, a, SpellMarks.in(Math.max(0, a - 12), 8)).play(PrimordialMalha.PROFANA_GOLPE_D, l.age(l.right)).play(PrimordialMalha.PROFANA_GOLPE_E, l.age(l.left)).play(PrimordialMalha.PROFANA_GOLPE_TODOS, l.age(l.all));
            show(p, size, pose, big, light, overlay);
            if (a > 8 && size > 0.9f) for (int i = 0; i < 4; i++) claw(l, p, i < 2 ? "sp_" : "if_", i, i % 2 == 0 ? "d" : "e", pose);
        }
        if (l.viva != null) { // uma espinha a mais por golpe engolido: dá para ler quanto ela guardou
            float a = l.age(l.viva);
            ModelPart p = r.rest("viva");
            r.play(PrimordialMalha.VIVA_NASCE, a).play(PrimordialMalha.VIVA_BATE, l.age(l.struck));
            for (int i = 1; i <= 4; i++) {
                p.getChild("vv_" + i + "_d").visible = p.getChild("vv_" + i + "_e").visible = i <= l.hits;
                if (i == l.hits) r.play(SPINES[i - 1], l.age(l.struck));
            }
            show(p, end(l.viva, a), pose, big, light, overlay);
        }
    }
    private static final AnimationDefinition[] SPINES = {PrimordialMalha.VIVA_SOBE_1, PrimordialMalha.VIVA_SOBE_2, PrimordialMalha.VIVA_SOBE_3, PrimordialMalha.VIVA_SOBE_4};
    /** Ticks do preparo da Forma Primordial (combat/Four.wait). */
    private static final int WAKE = 30;

    /** 0.10.46: quanto da Forma já saiu do corpo, de 0 a 1: três espasmos, cada um a deixa maior, um instante quieto, e ela se abre no rugido passando um pouco do tamanho. */
    private static float swell(float a) {
        float g = 0.30f * SpellMarks.in(Math.max(0, a - 6), 4) + 0.24f * SpellMarks.in(Math.max(0, a - 13), 4) + 0.20f * SpellMarks.in(Math.max(0, a - 20), 4) + 0.26f * SpellMarks.in(Math.max(0, a - WAKE + 2), 4);
        for (int at : new int[] {10, 17, 24, WAKE + 2}) g += (at > WAKE ? 0.10f : 0.05f) * Mth.sin(Mth.PI * Mth.clamp((a - at + 3) / 8, 0, 1)); // passa e volta: carne, não máquina
        return g;
    }

    /** Quanto o corpo cresce na Forma Primordial: 1 fora dela. Só o desenho; a caixa de colisão é a mesma. */
    public static float grown(Entity e, float pt) {
        float g = 0;
        for (WeaponMarks.Fx f : WeaponMarks.alive()) {
            if (f.kind != WeaponFx.TRAIL || (int) f.v[0] != NHAR || (int) f.v[1] != PRIMAL || (int) f.v[3] != e.getId()) continue;
            float a = WeaponMarks.age(f, pt);
            if ((int) f.v[2] == SCENE) return 1 + 0.18f * swell(a + WAKE) * Mth.clamp((f.life - a) / 6, 0, 1);
            if ((int) f.v[2] == SCENE + 8) g = swell(a);
        }
        return 1 + 0.18f * g;
    }

    /** Os braços da ossatura fora do mundo, para a prévia do Atlas: nada de criatura, só idades em ticks (negativa: ainda não). */
    static void rehearse(PoseStack pose, MultiBufferSource buf, float age, float right, float left, float size, int light, int overlay) {
        Rig r = nhar();
        ModelPart p = r.rest("membros");
        r.play(NharMalha.MEMBROS_NASCE, age).play(NharMalha.MEMBROS_RESPIRA, age, SpellMarks.in(Math.max(0, age - 8), 8)).play(NharMalha.MEMBROS_GOLPE_D, right).play(NharMalha.MEMBROS_GOLPE_E, left);
        show(p, size, pose, buf.getBuffer(RenderType.entityCutoutNoCull(SKIN)), light, overlay);
    }

    /** Diz aos efeitos onde está a garra agora, para a energia seguir o membro de verdade. Desenho de inventário ou de sombra não conta. */
    private static void claw(Look l, ModelPart piece, String kind, int part, String side, PoseStack pose) {
        if (!com.ohm.client.vfx.Vfx.on() || l.who == null) return;
        ModelPart arm = piece.getChild(kind + "ombro_" + side), fore = arm.getChild(kind + "ante_" + side), hand = fore.getChild(kind + "garra_" + side);
        pose.pushPose();
        piece.translateAndRotate(pose);
        arm.translateAndRotate(pose);
        fore.translateAndRotate(pose);
        Vector3f a = pose.last().pose().transformPosition(new Vector3f()), b;
        hand.translateAndRotate(pose);
        b = pose.last().pose().transformPosition(kind.equals("mb_") ? new Vector3f(0, 0.14f, -0.34f) : new Vector3f(0, 0.28f, -0.32f));
        pose.popPose();
        var cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vec3 elbow = cam.add(a.x, a.y, a.z), tip = cam.add(b.x, b.y, b.z);
        if (tip.distanceToSqr(l.who.getPosition(l.pt).add(0, 1, 0)) < 25) com.ohm.client.vfx.Vfx.limb(l.who.getId(), part, elbow, tip);
    }

    /** @param fore antebraço (do cotovelo à garra); falso: do ombro ao cotovelo */
    private static void limb(Look l, boolean left, boolean fore, PoseStack pose, VertexConsumer vc, int light, int overlay) {
        WeaponMarks.Fx great = l.primal != null ? l.primal : l.omen, f = great != null ? great : l.form();
        boolean claw = great != null || l.beastly(), side = l.plates != null && (l.plates.v[4] < 0) == left;
        if (f == null) { f = l.claws != null ? l.claws : side ? l.plates : null; claw = l.claws != null; }
        if (f == null) return;
        float a = l.age(f), size = end(f, a);
        if (great != null) { // do peito para as mãos: o braço muda no segundo espasmo, a garra só no terceiro
            a += l.primal != null ? WAKE : 0;
            size = l.primal != null ? size : 1;
            a -= fore ? 20 : 12;
            if (a < 0) return;
        }
        Rig r = nhar();
        ModelPart p = r.rest((claw ? "pr_" : "ca_") + (fore ? "ante" : "braco"));
        r.play(claw ? NharMalha.GARRA_NASCE : NharMalha.CARAPACA_NASCE, a);
        pose.pushPose();
        if (left) pose.scale(-1, 1, 1); // o projeto tem só o lado direito
        show(p, size, pose, vc, light, overlay);
        pose.popPose();
    }

    // ------------------------------------------------------------------ camadas do jogador, uma por articulação
    /** O Epic Fight só repete a camada cuja classe conhece: cada articulação tem a sua, com nome. */
    public abstract static class Joint extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
        Joint(PlayerRenderer parent) { super(parent); }
        abstract void draw(Look l, PlayerModel<AbstractClientPlayer> body, PoseStack pose, MultiBufferSource buf, int light, int overlay);
        @Override
        public void render(PoseStack pose, MultiBufferSource buf, int light, AbstractClientPlayer e, float limb, float amount, float pt, float age, float yaw, float pitch) {
            if (WeaponMarks.alive().isEmpty() || e.isInvisible()) return;
            Look l = Look.of(e, pt);
            if (l == null) return;
            pose.pushPose();
            draw(l, RaceFeatures.animated() ? null : getParentModel(), pose, buf, light, LivingEntityRenderer.getOverlayCoords(e, 0));
            pose.popPose();
        }
    }

    public static final class Back extends Joint {
        public Back(PlayerRenderer parent) { super(parent); }
        @Override void draw(Look l, PlayerModel<AbstractClientPlayer> body, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
            if (body != null) body.body.translateAndRotate(pose);
            back(l, pose, buf, light, overlay);
        }
    }

    private abstract static class Limb extends Joint {
        private final boolean left, fore;
        Limb(PlayerRenderer parent, boolean left, boolean fore) { super(parent); this.left = left; this.fore = fore; }
        @Override void draw(Look l, PlayerModel<AbstractClientPlayer> body, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
            if (body != null) { // sem o corpo animado, o eixo do ombro fica a um pixel do meio do braço
                (left ? body.leftArm : body.rightArm).translateAndRotate(pose);
                pose.translate(left ? 1 / 16f : -1 / 16f, fore ? ELBOW : 0, 0);
            }
            limb(l, left, fore, pose, buf.getBuffer(RenderType.entityCutoutNoCull(SKIN)), light, overlay);
        }
    }
    public static final class ArmRight extends Limb { public ArmRight(PlayerRenderer p) { super(p, false, false); } }
    public static final class ArmLeft extends Limb { public ArmLeft(PlayerRenderer p) { super(p, true, false); } }
    public static final class ForeRight extends Limb { public ForeRight(PlayerRenderer p) { super(p, false, true); } }
    public static final class ForeLeft extends Limb { public ForeLeft(PlayerRenderer p) { super(p, true, true); } }

    // ------------------------------------------------------------------ no mundo: cascas, ossadas e a caixa que fecha
    /** A pilha já está no mundo. Chamado depois da malha dos efeitos, com o lote dela fechado. */
    static void world(List<WeaponMarks.Fx> all, PoseStack pose, MultiBufferSource.BufferSource buf, float pt) {
        for (WeaponMarks.Fx f : all) {
            if (f.kind != WeaponFx.TRAIL || (int) f.v[0] != NHAR) continue;
            int k = (int) f.v[1], phase = (int) f.v[2];
            float a = WeaponMarks.age(f, pt);
            Vec3 at = f.at(4), d = f.at(7).subtract(at).multiply(1, 0, 1);
            if (d.lengthSqr() < 1e-6) d = new Vec3(0, 0, 1);
            d = d.normalize();
            if (k == MARCH && phase >= SCENE && phase < SCENE + 9) march(f, phase - SCENE, a, at, d, pose, buf);
            else if (k == CORTEGE && phase >= 10) husk(all, f, phase, a, at, d, pose, buf);
            else if (k == RELIC && phase < 10) relic(f, phase, a, at, d, pose, buf);
            else if (k == RIBS && phase == 1) {
                Rig r = nhar();
                ModelPart p = r.rest("costelas");
                r.play(NharMalha.COSTELAS_FECHA, a);
                stand(p, SKIN, at.add(0, 1.5, 0), d, 1.25f, 0, pose, buf);
            }
        }
        buf.endBatch();
    }

    private static void husk(List<WeaponMarks.Fx> all, WeaponMarks.Fx f, int phase, float a, Vec3 at, Vec3 d, PoseStack pose, MultiBufferSource buf) {
        Rig r = nhar();
        if (phase < 20) for (WeaponMarks.Fx o : all) // enquanto bate ou cai, é a outra que aparece
            if (o != f && o.kind == f.kind && (int) o.v[0] == NHAR && (int) o.v[1] == CORTEGE && (int) o.v[2] >= 20 && o.at(4).distanceToSqr(at) < 0.01) return;
        ModelPart p = r.rest("casca");
        float size = 1, go = 0;
        if (phase >= 30) r.play(NharMalha.CASCA_CAI, a);
        else if (phase >= 20) {
            r.play(NharMalha.CASCA_GOLPE, a);
            go = (float) (Math.min(1.4, f.at(7).subtract(at).horizontalDistance() * 0.5) * Mth.sin(Mth.PI * Mth.clamp(a / f.life, 0, 1)));
        } else { r.play(NharMalha.CASCA_NASCE, a).play(NharMalha.CASCA_ESPERA, a, SpellMarks.in(Math.max(0, a - 10), 6)); size = end(f, a); }
        stand(p, SKIN, at.add(d.scale(go)).add(0, 1.5, 0), d, size, 0, pose, buf);
    }

    /** Procissão dos Mortos: a casca se levanta, anda até o fim do caminho no passo de combat/NharFour (13 a 33), bate e desmonta. */
    private static void march(WeaponMarks.Fx f, int i, float a, Vec3 at, Vec3 d, PoseStack pose, MultiBufferSource buf) {
        Rig r = nhar();
        ModelPart p = r.rest("casca");
        double far = f.at(7).subtract(at).horizontalDistance();
        float go = Mth.clamp((a - 13) / 20, 0, 1), hit = f.v[10] - 5, walk = SpellMarks.in(Math.max(0, a - 12), 4) * (1 - SpellMarks.in(Math.max(0, a - hit), 3));
        if (a < 14) r.play(NharMalha.CASCA_NASCE, a);
        else if (a >= hit + 12) r.play(NharMalha.CASCA_CAI, (a - hit - 12) * 1.8f);
        else if (a >= hit) r.play(NharMalha.CASCA_GOLPE, a - hit);
        if (walk > 0) { // passo pesado e arrastado, cada morto no seu tempo
            float w = a * 0.62f + i * 1.9f, s = Mth.sin(w) * walk;
            ModelPart body = p.getChild("cx_tronco");
            p.getChild("cx_perna_d").xRot += 0.75f * s;
            p.getChild("cx_perna_e").xRot -= 0.75f * s;
            body.xRot += 0.28f * walk;
            body.zRot += 0.10f * Mth.cos(w) * walk;
            body.getChild("cx_braco_d").xRot -= (1.25f + 0.2f * s) * walk;
            body.getChild("cx_braco_e").xRot -= (0.95f - 0.3f * s) * walk;
            body.getChild("cx_cabeca").zRot += 0.18f * Mth.sin(w * 0.5f) * walk;
        }
        stand(p, SKIN, at.add(d.scale(far * go)).add(0, 1.5 + 0.06 * Math.abs(Mth.sin(a * 0.62f + i)) * walk, 0), d, i == 2 ? 1.12f : 0.96f, 0, pose, buf);
    }

    /** O gesto de um morto: a ossada sobe do chão, faz o movimento uma vez e desmonta. 0 básico, 1 Javali, 2 Rastejante, 3 Garça. */
    private static void relic(WeaponMarks.Fx f, int what, float a, Vec3 at, Vec3 d, PoseStack pose, MultiBufferSource buf) {
        float rise = SpellMarks.in(a, 5), run = SpellMarks.in(Math.max(0, a - 4), 9), gone = Mth.clamp((f.life - a) / 10, 0, 1);
        double sink = -1.1 * (1 - rise) - 0.9 * (1 - gone);
        switch (what) {
            case 1 -> {
                if (boar == null) boar = new Rig(JavaliModel.LAYER);
                ModelPart p = boar.rest(null);
                boar.play(JavaliMalha.CORRE, a, 1 - SpellMarks.in(Math.max(0, a - 13), 4));
                if (a > 12) boar.play(JavaliMalha.CABECADA_GOLPE, a - 12);
                stand(p, BOAR, at.add(d.scale(0.9 + 7.5 * run)).add(0, 1.5 + sink, 0), d, 0.6f + 0.4f * gone, 0, pose, buf);
            }
            case 2 -> {
                if (crawler == null) crawler = new Rig(RastejanteModel.LAYER);
                ModelPart p = crawler.rest(null);
                float leap = SpellMarks.in(a, 9), air = Mth.sin(Mth.PI * leap);
                p.getChild("body").xRot = -0.55f * Mth.cos(Mth.PI * leap) * air;
                for (int i = 0; i < 6; i++) { // no ar as patas recolhem; ao cair, abrem até o chão
                    int s = i < 3 ? 1 : -1;
                    float open = a > 9 ? SpellMarks.out(a - 9, 12) : 0;
                    p.getChild("leg" + i).zRot += s * (-0.75f * air - 0.25f * open);
                    p.getChild("leg" + i).yRot += s * (1 - i % 3) * (0.35f + 0.3f * open);
                    p.getChild("leg" + i).getChild("shin").zRot += s * (0.9f * air - 0.35f * open);
                }
                stand(p, CRAWLER, at.add(d.scale(0.6 + 2.9 * leap)).add(0, 1.5 + 1.9 * air + (a > 9 ? sink : 0), 0), d, 0.6f + 0.4f * gone, 0, pose, buf);
            }
            case 3 -> {
                if (heron == null) heron = new Rig(GarcaModel.LAYER);
                ModelPart p = heron.rest(null);
                float w = GarcaMalha.ASA_GOLPE.lengthInSeconds() * 20;
                if (a < 5) heron.play(GarcaMalha.ASA_ARMA, a / 5 * GarcaMalha.ASA_ARMA.lengthInSeconds() * 20);
                else if (a < 11) heron.play(GarcaMalha.ASA_GOLPE, Math.min(1, (a - 5) / 5) * w);
                else if (a < 17) heron.play(GarcaMalha.BICO_GOLPE, Math.min(1, (a - 11) / 5) * GarcaMalha.BICO_GOLPE.lengthInSeconds() * 20);
                else heron.play(GarcaMalha.MORTE, a - 17);
                stand(p, HERON, at.add(d.scale(0.4)).add(0, 1.5 + sink, 0), d, 0.6f + 0.4f * gone, 0, pose, buf);
            }
            default -> {
                Rig r = nhar();
                ModelPart p = r.rest("casca");
                if (a < 4) r.play(NharMalha.CASCA_NASCE, a * 3.5f); else r.play(NharMalha.CASCA_GOLPE, a - 4);
                if (a > 20) r.play(NharMalha.CASCA_CAI, (a - 20) * 1.7f);
                stand(p, SKIN, at.add(d.scale(0.9 + 0.8 * run)).add(0, 1.5, 0), d, 1, 0, pose, buf);
            }
        }
    }

    /** Peça de pé no mundo: {@code at} é o pescoço do modelo do jogo, 1,5 acima dos pés. */
    private static void stand(ModelPart p, ResourceLocation skin, Vec3 at, Vec3 d, float size, float roll, PoseStack pose, MultiBufferSource buf) {
        var level = Minecraft.getInstance().level;
        if (level == null || size <= 0.02f) return;
        pose.pushPose();
        pose.translate(at.x, at.y - 1.5 * (1 - size), at.z);
        pose.mulPose(Axis.YP.rotationDegrees(180 - (float) Math.toDegrees(Math.atan2(-d.x, d.z))));
        if (roll != 0) pose.mulPose(Axis.ZP.rotationDegrees(roll));
        pose.scale(-size, -size, size);
        p.render(pose, buf.getBuffer(RenderType.entityCutoutNoCull(skin)), LevelRenderer.getLightColor(level, BlockPos.containing(at)), OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
