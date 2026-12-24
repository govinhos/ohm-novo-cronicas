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

    private static int hold;
    private static float owed;

    /** Contato forte de colossal (031): a pose de quem bateu fica parada um tick (50 ms) e recupera o atraso nos dois seguintes. Só o desenho espera. */
    public static void hold() { if (hold == 0) hold = 3; }

    /** Uma vez por tick do cliente, depois de o Epic Fight andar. */
    public static void settle(Player p) {
        if (hold == 0 || broken || !Compat.epicFight()) return;
        try {
            Playing g = playing(p);
            float step = g == null ? 0 : g.to() - g.from();
            if (g == null || hold == 3 && (step <= 0 || step > 0.2f)) { hold = 0; return; }
            Object animator = Calls.call(patch(p), "getAnimator");
            Object player = Calls.find(animator.getClass(), "getPlayerFor", c -> c.getParameterCount() == 1).invoke(animator, (Object) null);
            Method set = player.getClass().getMethod("setElapsedTime", float.class, float.class);
            if (hold == 3) { owed = step / 2; set.invoke(player, g.from(), g.from()); }
            else set.invoke(player, g.from(), g.to() + owed);
            hold--;
        } catch (Throwable t) { hold = 0; }
    }

    /**
     * Pontos da arma no mundo, na fração {@code pt} deste tick. {@code along}: distâncias da mão para a ponta, em blocos.
     * Devolve null se não houver leitura.
     */
    public static Vec3[] blade(Player p, boolean left, float pt, double... along) {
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
            Vec3[] out = new Vec3[along.length];
            for (int i = 0; i < along.length; i++) {
                Vec3 v = (Vec3) transform.invoke(null, m, new Vec3(0, 0, -along[i]));
                out[i] = new Vec3(at.x - v.x, at.y + v.y, at.z - v.z); // o modelo do Epic Fight olha para o outro lado
            }
            return out;
        } catch (Throwable t) { fail(t); return null; }
    }

    private static Playing fail(Throwable t) {
        broken = true;
        OhmMod.LOGGER.warn("[OHM] pose do Epic Fight ilegível ({}): golpes sem as fitas próprias", t.toString());
        return null;
    }
}
