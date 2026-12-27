package com.ohm.compat;

import com.ohm.OhmMod;
import com.ohm.client.avatar.RaceFeatures;
import com.ohm.client.render.NharBody;
import net.minecraft.world.entity.Entity;

import java.lang.reflect.Constructor;

/**
 * 0.10.3 (doc 025 §1): prende os traços do povo ao corpo animado do Epic Fight (21.17.3.1, conferido no jar).
 * {@code PatchedLivingEntityRenderer.renderLayer} só repete a camada cuja classe está registrada nele, e
 * {@code RenderOriginalModelLayer} a desenha na articulação pedida: vale em esquiva, golpe e queda, para qualquer jogador.
 */
public final class EpicFightLooks {
    /** O peito fica 0,4 abaixo do pescoço no esqueleto do Epic Fight; o tronco do jogo tem a origem no pescoço. */
    private static final float NECK = 0.4f;
    /** Desenhistas já atendidos (corpo largo e fino são dois). Recarregar recursos cria outros, que recebem as camadas de novo. */
    private static final java.util.Set<Object> done = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private static boolean broken;

    private EpicFightLooks() {}

    public static void attach(Entity player) {
        if (broken || !Compat.epicFight()) return;
        try {
            Object render = Class.forName("yesman.epicfight.client.events.engine.RenderEngine").getMethod("getInstance").invoke(null);
            var get = render == null ? null : Calls.find(render.getClass(), "getEntityRenderer", m -> m.getParameterCount() == 1 && m.getParameterTypes()[0] == Entity.class);
            Object patched = get == null ? null : get.invoke(render, player);
            if (patched == null || done.contains(patched)) return;
            Class<?> vec = Class.forName("yesman.epicfight.api.utils.math.Vec3f");
            Constructor<?> at = vec.getConstructor(float.class, float.class, float.class);
            Constructor<?> joint = Class.forName("yesman.epicfight.client.renderer.patched.layer.RenderOriginalModelLayer").getConstructor(String.class, vec, vec);
            var add = Calls.find(patched.getClass(), "addPatchedLayerAlways", m -> m.getParameterCount() == 2);
            if (add == null) throw new NoSuchMethodException("addPatchedLayerAlways");
            add.invoke(patched, RaceFeatures.HeadTraits.class, joint.newInstance("Head", at.newInstance(0f, 0f, 0f), at.newInstance(0f, 0f, 0f)));
            add.invoke(patched, RaceFeatures.BodyTraits.class, joint.newInstance("Chest", at.newInstance(0f, NECK, 0f), at.newInstance(0f, 0f, 0f)));
            add.invoke(patched, NharBody.Back.class, joint.newInstance("Chest", at.newInstance(0f, NECK, 0f), at.newInstance(0f, 0f, 0f)));
            // Ombro e cotovelo têm o eixo para baixo no esqueleto (biped.json): meia volta em x os põe como o braço do jogo.
            Object zero = at.newInstance(0f, 0f, 0f), flip = at.newInstance(180f, 0f, 0f);
            add.invoke(patched, NharBody.ArmRight.class, joint.newInstance("Arm_R", zero, flip));
            add.invoke(patched, NharBody.ArmLeft.class, joint.newInstance("Arm_L", zero, flip));
            add.invoke(patched, NharBody.ForeRight.class, joint.newInstance("Hand_R", zero, flip));
            add.invoke(patched, NharBody.ForeLeft.class, joint.newInstance("Hand_L", zero, flip));
            add.invoke(patched, com.ohm.client.render.Flask.class, joint.newInstance("Hand_L", zero, flip));
            done.add(patched);
            OhmMod.LOGGER.info("[OHM] traços dos povos presos ao corpo do Epic Fight");
        } catch (Throwable t) {
            broken = true;
            OhmMod.LOGGER.warn("[OHM] traços dos povos ficam sem o corpo de combate ({})", t.toString());
        }
    }
}
