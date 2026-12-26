package com.ohm.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.ohm.OhmMod;
import com.ohm.client.ClientState;
import com.ohm.client.avatar.AvatarHooks;
import com.ohm.client.avatar.RaceFeatures;
import com.ohm.client.avatar.SkinPainter;
import com.ohm.profile.OhmProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.Reader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Um viajante de ensaio (0.10.9, doc 031 §III): o corpo, a pele, os traços do povo e a arma reais, movidos pelos mesmos arquivos de
 * animação que o combate toca, sem criatura no mundo, sem Epic Fight e sem servidor. Quem encena é {@link Rehearsal}.
 *
 * <p>Cada arquivo guarda a matriz de cada junta em relação à de cima (tools/anim/corpo.py). O espaço dele tem z para cima e y para a
 * frente; aqui a cadeia já sai com y para cima e a frente em −z, como no jogo.</p>
 */
final class Marionette {
    static final int LIGHT = 15728880;
    private static final String[] JOINTS = {"Root", "Thigh_R", "Leg_R", "Thigh_L", "Leg_L", "Torso", "Chest", "Head", "Shoulder_R", "Arm_R", "Hand_R", "Tool_R", "Shoulder_L", "Arm_L", "Hand_L", "Tool_L"};
    private static final int[] PARENT = {-1, 0, 1, 0, 3, 0, 5, 6, 6, 8, 9, 10, 6, 12, 13, 14};
    static final int CHEST = 6, HEAD = 7, TOOL_R = 11, TOOL_L = 15;
    private static final int TORSO = 5;

    // ------------------------------------------------------------------ movimento
    /** @param contact segundo em que o golpe começa a ferir, ou −1: o arquivo não diz */
    record Clip(float length, float contact, float[][] times, Matrix4f[][] keys) {
        /** Matrizes de cada junta em relação à de cima, no segundo {@code t}. */
        Matrix4f[] at(float t) {
            Matrix4f[] out = new Matrix4f[JOINTS.length];
            for (int j = 0; j < out.length; j++) {
                float[] ts = times[j];
                Matrix4f[] ks = keys[j];
                int i = 0;
                while (i < ts.length - 1 && ts[i + 1] < t) i++;
                if (i >= ts.length - 1 || t <= ts[0]) out[j] = new Matrix4f(t <= ts[0] ? ks[0] : ks[ts.length - 1]);
                else out[j] = ks[i].lerp(ks[i + 1], (t - ts[i]) / Math.max(1e-4f, ts[i + 1] - ts[i]), new Matrix4f());
            }
            return out;
        }
    }

    private static final Pattern PHASE = Pattern.compile("\\[\\((-?[\\d.]+)#F,(-?[\\d.]+)#F,(-?[\\d.]+)#F");
    /** Só os movimentos em estudo ficam na memória; {@link Rehearsal#forget} esvazia ao sair do Atlas. */
    private static final Map<String, Optional<Clip>> clips = new HashMap<>();

    static void forget() { clips.clear(); }

    /** @param name caminho em animmodels/animations/biped, sem extensão. Nulo: não existe movimento com esse nome. */
    static Clip clip(String name) { return clips.computeIfAbsent(name, Marionette::load).orElse(null); }

    private static Optional<Clip> load(String name) {
        var file = Minecraft.getInstance().getResourceManager().getResource(OhmMod.id("animmodels/animations/biped/" + name + ".json"));
        if (file.isEmpty()) return Optional.empty();
        try (Reader in = file.get().openAsReader()) {
            JsonObject o = JsonParser.parseReader(in).getAsJsonObject();
            Map<String, JsonObject> tracks = new HashMap<>();
            for (JsonElement e : o.getAsJsonArray("animation")) tracks.put(e.getAsJsonObject().get("name").getAsString(), e.getAsJsonObject());
            float[][] times = new float[JOINTS.length][];
            Matrix4f[][] keys = new Matrix4f[JOINTS.length][];
            float end = 0;
            for (int j = 0; j < JOINTS.length; j++) {
                JsonObject track = tracks.get(JOINTS[j]);
                if (track == null) throw new IllegalStateException("falta a junta " + JOINTS[j]);
                JsonArray ts = track.getAsJsonArray("time"), ms = track.getAsJsonArray("transform");
                times[j] = new float[ts.size()];
                keys[j] = new Matrix4f[ts.size()];
                for (int i = 0; i < ts.size(); i++) {
                    times[j][i] = ts.get(i).getAsFloat();
                    float[] m = new float[16];
                    for (int c = 0; c < 16; c++) m[c] = ms.get(i).getAsJsonArray().get(c).getAsFloat();
                    keys[j][i] = new Matrix4f().set(m).transpose(); // o arquivo escreve por linhas; a matriz do jogo, por colunas
                }
                end = Math.max(end, times[j][ts.size() - 1]);
            }
            Matcher phase = PHASE.matcher(o.getAsJsonObject("constructor").get("invocation_command").getAsString());
            return Optional.of(new Clip(end, phase.find() ? Float.parseFloat(phase.group(3)) : -1, times, keys));
        } catch (Exception e) {
            OhmMod.LOGGER.warn("[OHM] prévia sem o movimento {}: {}", name, e.toString());
            return Optional.empty();
        }
    }

    /** Passagem de um movimento a outro. */
    static Matrix4f[] blend(Matrix4f[] a, Matrix4f[] b, float t) {
        Matrix4f[] out = new Matrix4f[a.length];
        for (int j = 0; j < out.length; j++) out[j] = a[j].lerp(b[j], t, new Matrix4f());
        return out;
    }

    /** Da junta de cima para baixo: cada matriz passa a valer no chão da cena. */
    static Matrix4f[] stand(Matrix4f[] local) {
        Matrix4f[] out = new Matrix4f[local.length];
        for (int j = 0; j < out.length; j++) out[j] = (PARENT[j] < 0 ? new Matrix4f().rotationX((float) -Math.PI / 2) : new Matrix4f(out[PARENT[j]])).mul(local[j]);
        return out;
    }

    /** Ponto da arma: a lâmina sai da mão em −z. */
    static Vector3f blade(Matrix4f[] body, boolean left, double far) { return body[left ? TOOL_L : TOOL_R].transformPosition(new Vector3f(0, 0, (float) -far)); }

    // ------------------------------------------------------------------ corpo
    /** Um pedaço rígido por junta, com os recortes da pele do jogo: braço e perna se partem no cotovelo e no joelho. */
    private record Bone(int joint, boolean hangs, ModelPart part) {}
    private static List<Bone> bones;
    private static RaceFeatures traits;

    private static void piece(MeshDefinition mesh, String name, int u, int v, int u2, int v2, float x, float y, float z, float w, float h, float d) {
        var root = mesh.getRoot();
        root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d)
                .texOffs(u2, v2).addBox(x, y, z, w, h, d, new CubeDeformation(name.equals("cabeca") ? 0.5f : 0.25f)), PartPose.ZERO);
    }

    private static List<Bone> bones() {
        if (bones != null) return bones;
        MeshDefinition m = new MeshDefinition();
        piece(m, "cabeca", 0, 0, 32, 0, -4, -8, -4, 8, 8, 8);
        piece(m, "peito", 16, 16, 16, 32, -4, -6.4f, -2, 8, 7, 4);
        piece(m, "cintura", 16, 22, 16, 38, -4, -5, -2, 8, 6, 4);
        piece(m, "braco_d", 40, 16, 40, 32, -2, -2, -2, 4, 7, 4);
        piece(m, "ante_d", 40, 23, 40, 39, -2, 0, -2, 4, 5, 4);
        piece(m, "braco_e", 32, 48, 48, 48, -2, -2, -2, 4, 7, 4);
        piece(m, "ante_e", 32, 55, 48, 55, -2, 0, -2, 4, 5, 4);
        piece(m, "coxa_d", 0, 16, 0, 32, -2, 0, -2, 4, 6, 4);
        piece(m, "canela_d", 0, 22, 0, 38, -2, 0, -2, 4, 6, 4);
        piece(m, "coxa_e", 16, 48, 0, 48, -2, 0, -2, 4, 6, 4);
        piece(m, "canela_e", 16, 54, 0, 54, -2, 0, -2, 4, 6, 4);
        ModelPart r = LayerDefinition.create(m, 64, 64).bakeRoot();
        bones = List.of(new Bone(HEAD, false, r.getChild("cabeca")), new Bone(CHEST, false, r.getChild("peito")), new Bone(TORSO, false, r.getChild("cintura")),
                new Bone(9, true, r.getChild("braco_d")), new Bone(10, true, r.getChild("ante_d")), new Bone(13, true, r.getChild("braco_e")), new Bone(14, true, r.getChild("ante_e")),
                new Bone(1, true, r.getChild("coxa_d")), new Bone(2, true, r.getChild("canela_d")), new Bone(3, true, r.getChild("coxa_e")), new Bone(4, true, r.getChild("canela_e")));
        return bones;
    }

    /** Leva a pilha à junta. No tronco e na cabeça o eixo da junta aponta para cima; nos membros, para baixo. */
    static void at(PoseStack pose, Matrix4f joint, boolean hangs) {
        Matrix4f m = new Matrix4f(joint).rotate((float) Math.PI, 0, hangs ? 1 : 0, hangs ? 0 : 1);
        pose.last().pose().mul(m);
        pose.last().normal().mul(new Matrix3f(m));
    }

    /** Só a silhueta, numa cor chapada com transparência: o rastro do Shunpo. */
    static void shade(PoseStack pose, MultiBufferSource buf, Matrix4f[] body, int argb) {
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(FLAT));
        for (Bone b : bones()) {
            pose.pushPose();
            at(pose, body[b.joint], b.hangs);
            b.part.render(pose, vc, LIGHT, OverlayTexture.NO_OVERLAY, argb);
            pose.popPose();
        }
    }
    private static final ResourceLocation FLAT = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    /** O corpo do jogador deste computador, com a altura e os traços do povo. */
    static void draw(PoseStack pose, MultiBufferSource buf, Matrix4f[] body, ItemStack right, ItemStack left) {
        var mc = Minecraft.getInstance();
        if (mc.player == null) return;
        OhmProfile who = ClientState.profileOf(mc.player.getUUID());
        ResourceLocation skin = who != null ? SkinPainter.texture(who) : mc.player.getSkin().texture();
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(skin));
        for (Bone b : bones()) {
            pose.pushPose();
            at(pose, body[b.joint], b.hangs);
            b.part.render(pose, vc, LIGHT, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        if (who != null) {
            if (traits == null) traits = AvatarHooks.features();
            for (boolean head : new boolean[] {true, false}) {
                pose.pushPose();
                at(pose, body[head ? HEAD : CHEST], false);
                if (!head) pose.translate(0, -0.4, 0); // o tronco do jogo nasce no pescoço
                traits.attached(head, who, pose, buf, LIGHT, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        }
        hold(pose, buf, body[TOOL_R], right, false);
        hold(pose, buf, body[TOOL_L], left, true);
    }

    /** O mesmo encaixe do Epic Fight: 0,13 à frente da mão, com o cabo deitado. */
    private static void hold(PoseStack pose, MultiBufferSource buf, Matrix4f tool, ItemStack item, boolean left) {
        if (item.isEmpty()) return;
        Matrix4f m = new Matrix4f(tool).translate(0, 0, -0.13f).rotateX((float) -Math.PI / 2);
        pose.pushPose();
        pose.last().pose().mul(m);
        pose.last().normal().mul(new Matrix3f(m));
        var mc = Minecraft.getInstance();
        mc.getItemRenderer().renderStatic(mc.player, item, left ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, left, pose, buf, mc.level, LIGHT, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
