package com.ohm.compat;

import com.ohm.OhmMod;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Method;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 0.10.4: onde a arma está agora, lido da pose que o Epic Fight vai desenhar (a mesma conta do rastro dele). Só no cliente.
 * O efeito nasce da mão e do tempo da animação; assim ele não erra o lugar nem o instante do golpe. Por reflexão: se algo
 * faltar, avisa uma vez e o combate segue sem as fitas.
 */
public final class EpicFightPose {
    private static final Pattern CLIP = Pattern.compile("ohm:\\S*biped/(?:combat|skill)/([a-z0-9_]+)");
    private static boolean broken;
    private static Class<?> caps, patchType, jointType, matrixType, poseType;
    private static Method transform;

    /** O golpe do OHM tocando agora: nome do arquivo e segundos no começo e no fim deste tick. */
    public record Playing(String clip, float from, float to) {}

    private EpicFightPose() {}

    private static Object patch(Player p) throws Exception {
        if (caps == null) {
            patchType = Class.forName("yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch");
            jointType = Class.forName("yesman.epicfight.api.animation.Joint");
            matrixType = Class.forName("yesman.epicfight.api.utils.math.OpenMatrix4f");
            poseType = Class.forName("yesman.epicfight.api.animation.Pose");
            transform = matrixType.getMethod("transform", matrixType, Vec3.class);
            caps = Class.forName("yesman.epicfight.world.capabilities.EpicFightCapabilities");
        }
        Method m = Calls.find(caps, "getEntityPatch", c -> c.getParameterCount() == 2 && c.getParameterTypes()[1] == Class.class);
        Object o = m.invoke(null, p, patchType);
        return o instanceof java.util.Optional<?> q ? q.orElse(null) : o;
    }

    /** Golpe do OHM em curso, ou null (outra animação, ligação entre poses, sem Epic Fight). */
    public static Playing playing(Player p) {
        if (broken || !Compat.epicFight()) return null;
        try {
            Object patch = patch(p);
            if (patch == null) return null;
            Object animator = Calls.call(patch, "getAnimator");
            Object player = Calls.find(animator.getClass(), "getPlayerFor", c -> c.getParameterCount() == 1).invoke(animator, (Object) null);
            Object anim = player == null ? null : Calls.call(player, "getAnimation");
            if (anim != null && Calls.plain(anim, "get") != null) { Object real = Calls.call(anim, "get"); if (real != null) anim = real; }
            if (anim == null || anim.getClass().getSimpleName().contains("Link")) return null;
            Matcher m = CLIP.matcher(String.valueOf(anim));
            if (!m.find()) return null;
            float to = ((Number) Calls.call(player, "getElapsedTime")).floatValue(), from = ((Number) Calls.call(player, "getPrevElapsedTime")).floatValue();
            return new Playing(m.group(1), Math.min(from, to), to);
        } catch (Throwable t) { return fail(t); }
    }

    private static Object shown;
    private static Method setTime;
    private static float realFrom, realTo;

    /** Só para o desenho deste quadro: o corpo aparece no segundo {@code at} do golpe. {@link #restore} devolve o tempo do jogo logo depois. */
    public static void show(Player p, float at) {
        if (broken || shown != null || !Compat.epicFight()) return;
        try {
            Playing g = playing(p);
            if (g == null) return;
            Object animator = Calls.call(patch(p), "getAnimator");
            Object player = Calls.find(animator.getClass(), "getPlayerFor", c -> c.getParameterCount() == 1).invoke(animator, (Object) null);
            if (setTime == null) setTime = player.getClass().getMethod("setElapsedTime", float.class, float.class);
            realFrom = ((Number) Calls.call(player, "getPrevElapsedTime")).floatValue();
            realTo = ((Number) Calls.call(player, "getElapsedTime")).floatValue();
            setTime.invoke(player, at, at);
            shown = player;
        } catch (Throwable t) { shown = null; }
    }

    /** Devolve o tempo que o jogo tinha antes de {@link #show}. */
    public static void restore() {
        if (shown == null) return;
        try { setTime.invoke(shown, realFrom, realTo); } catch (Throwable ignored) { }
        shown = null;
    }

    /**
     * Pontos da arma no mundo, na fração {@code pt} deste tick. {@code along}: distâncias da mão para a ponta, em blocos.
     * Devolve null se não houver leitura.
     */
    public static Vec3[] blade(Player p, boolean left, float pt, double... along) {
        Vec3[] at = new Vec3[along.length];
        for (int i = 0; i < at.length; i++) at[i] = new Vec3(0, 0, -along[i]);
        return points(p, left, pt, at);
    }

    /** O mesmo, para qualquer ponto preso à mão: a haste corre em −z e o fio olha para −y, em blocos. */
    public static Vec3[] points(Player p, boolean left, float pt, Vec3... held) {
        if (broken || !Compat.epicFight()) return null;
        try {
            Object patch = patch(p);
            if (patch == null) return null;
            Object animator = Calls.call(patch, "getAnimator"), arm = Calls.call(patch, "getArmature");
            Object pose = Calls.find(animator.getClass(), "getPose", c -> c.getParameterCount() == 1).invoke(animator, pt);
            Object joint = Calls.find(arm.getClass(), "searchJointByName", c -> c.getParameterCount() == 1).invoke(arm, left ? "Tool_L" : "Tool_R");
            if (joint == null) return null;
            Object hand = Calls.find(arm.getClass(), "getBoundTransformFor", c -> c.getParameterCount() == 2 && c.getParameterTypes()[0] == poseType && c.getParameterTypes()[1] == jointType).invoke(arm, pose, joint);
            Object body = Calls.find(patch.getClass(), "getModelMatrix", c -> c.getParameterCount() == 1).invoke(patch, pt);
            Object m = Calls.find(matrixType, "mulFront", c -> c.getParameterCount() == 1).invoke(hand, body);
            Vec3 at = p.getPosition(pt);
            Vec3[] out = new Vec3[held.length];
            for (int i = 0; i < held.length; i++) {
                Vec3 v = (Vec3) transform.invoke(null, m, held[i]);
                out[i] = new Vec3(at.x - v.x, at.y + v.y, at.z - v.z); // o modelo do Epic Fight olha para o outro lado
            }
            return out;
        } catch (Throwable t) { fail(t); return null; }
    }

    /** 0.10.19: vira só o corpo desenhado do golpe para {@code yaw}, sem mexer na lente. O Epic Fight o devolve quando o golpe acaba. {@code tell}: o servidor vira a caixa de contato junto. */
    public static void face(Player p, float yaw, boolean tell) {
        if (broken || !Compat.epicFight()) return;
        try {
            Object patch = patch(p);
            if (patch != null) Calls.find(patch.getClass(), "setModelYRot", c -> c.getParameterCount() == 2).invoke(patch, yaw, tell);
        } catch (Throwable ignored) { }
    }

    private static Playing fail(Throwable t) {
        broken = true;
        OhmMod.LOGGER.warn("[OHM] pose do Epic Fight ilegível ({}): golpes sem as fitas próprias", t.toString());
        return null;
    }
}
