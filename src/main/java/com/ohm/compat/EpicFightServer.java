package com.ohm.compat;

import com.ohm.OhmMod;
import net.minecraft.server.level.ServerPlayer;

import java.lang.reflect.Method;

/**
 * Lado servidor do Epic Fight 21.17.3.1 (NeoForge 1.21.1), sem dependência de compilação.
 *
 * 0.6.5 (doc 011 §1): o espaço de esquiva é lido por {@code PlayerPatch.getSkill(SkillSlot)} com {@code SkillSlots.DODGE}
 * (a sobrecarga é escolhida pelo tipo do parâmetro; existem versões para Skill e int) e depois
 * {@code SkillContainer.getSkill()}. Nada de getSkillCapability. O estado distingue mod ausente, API indisponível,
 * perfil carregando, espaço vazio, Roll equipado e outra esquiva. Uma escolha existente nunca é trocada.
 */
public final class EpicFightServer {
    public enum Dodge { NO_MOD, NO_API, LOADING, EMPTY, ROLL, OTHER }

    private static boolean apiWarned;

    private EpicFightServer() {}

    private static Object playerPatch(ServerPlayer sp) throws Exception {
        Class<?> caps = Class.forName("yesman.epicfight.world.capabilities.EpicFightCapabilities");
        Class<?> pp = Class.forName("yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch");
        for (Method m : caps.getMethods()) {
            if (!m.getName().equals("getEntityPatch") || m.getParameterCount() != 2 || m.getParameterTypes()[1] != Class.class) continue;
            Object patch = m.invoke(null, sp, pp);
            if (patch instanceof java.util.Optional<?> o) patch = o.orElse(null);
            return patch;
        }
        throw new NoSuchMethodException("EpicFightCapabilities.getEntityPatch(Entity, Class)");
    }

    /** O container do espaço de esquiva (ou null se o perfil não existe ainda). */
    private static Object dodgeContainer(ServerPlayer sp) throws Exception {
        Object patch = playerPatch(sp);
        if (patch == null) return null;
        Class<?> slotType = Class.forName("yesman.epicfight.skill.SkillSlot");
        Object dodge = Class.forName("yesman.epicfight.skill.SkillSlots").getField("DODGE").get(null);
        for (Method m : patch.getClass().getMethods()) {
            if (m.getName().equals("getSkill") && m.getParameterCount() == 1 && m.getParameterTypes()[0].isAssignableFrom(slotType)
                    && m.getParameterTypes()[0] != Object.class) {
                return m.invoke(patch, dodge);
            }
        }
        throw new NoSuchMethodException("PlayerPatch.getSkill(SkillSlot)");
    }

    /** Estado real do espaço de esquiva. */
    public static Dodge dodge(ServerPlayer sp) {
        if (!Compat.epicFight()) return Dodge.NO_MOD;
        try {
            Object c = dodgeContainer(sp);
            if (c == null) return Dodge.LOADING;
            Object skill = c.getClass().getMethod("getSkill").invoke(c);
            if (skill == null) return Dodge.EMPTY;
            String id = String.valueOf(skill.getClass().getMethod("getRegistryName").invoke(skill));
            return id.equals("epicfight:roll") ? Dodge.ROLL : Dodge.OTHER;
        } catch (Throwable t) {
            if (!apiWarned) {
                apiWarned = true;
                OhmMod.LOGGER.warn("[OHM] Epic Fight presente, mas a leitura do espaço de esquiva falhou ({}). "
                        + "O tutorial ensina o passo lateral; confira a versão 21.17.3.1.", t.toString());
            }
            return Dodge.NO_API;
        }
    }

    /** Equipa o Roll só com o espaço vazio (uma chamada; a confirmação vem nos ticks seguintes por {@link #dodge}). */
    public static void equipRoll(ServerPlayer sp) {
        try {
            var src = sp.server.createCommandSourceStack().withSuppressedOutput().withPermission(4);
            sp.server.getCommands().performPrefixedCommand(src,
                    "epicfight skill add " + sp.getGameProfile().getName() + " dodge epicfight:roll");
        } catch (Throwable t) {
            OhmMod.LOGGER.warn("[OHM] comando de esquiva do Epic Fight falhou: {}", t.toString());
        }
    }

    /** A esquiva está em curso agora (animação de esquiva tocando no servidor)? Falha conta como "não". */
    public static boolean dodging(ServerPlayer sp) {
        if (!Compat.epicFight()) return false;
        try {
            Object patch = playerPatch(sp);
            if (patch == null) return false;
            Object animator = patch.getClass().getMethod("getAnimator").invoke(patch);
            Object player = null;
            for (Method m : animator.getClass().getMethods()) {
                if (m.getName().equals("getPlayerFor") && m.getParameterCount() == 1) { player = m.invoke(animator, (Object) null); break; }
            }
            if (player == null) return false;
            Object anim = player.getClass().getMethod("getAnimation").invoke(player);
            if (anim == null) return false;
            Object real = anim;
            try { real = anim.getClass().getMethod("get").invoke(anim); } catch (NoSuchMethodException ignored) { }
            return real != null && real.getClass().getSimpleName().contains("Dodge");
        } catch (Throwable t) {
            return false;
        }
    }
}
