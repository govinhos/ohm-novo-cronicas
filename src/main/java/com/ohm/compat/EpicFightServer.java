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
@net.neoforged.fml.common.EventBusSubscriber(modid = OhmMod.MOD_ID)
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
        return slotContainer(sp, "DODGE");
    }

    /** Container de um espaço de técnica pelo nome do campo em SkillSlots (DODGE, GUARD). */
    private static Object slotContainer(ServerPlayer sp, String field) throws Exception {
        Object patch = playerPatch(sp);
        if (patch == null) return null;
        Class<?> slotType = Class.forName("yesman.epicfight.skill.SkillSlot");
        Object dodge = Class.forName("yesman.epicfight.skill.SkillSlots").getField(field).get(null);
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

    // ------------------------------------------------------------------ guarda e aparo (0.6.5.1)
    /**
     * Espaço de guarda do Epic Fight (SkillSlots.GUARD). Guard = bloqueio segurando a tecla de usar (botão direito);
     * Parrying exige guarda e premia o bloqueio no tempo certo (aparo); Impact Guard reduz a punição do bloqueio
     * repetido. Os ids "epicfight:guard/parrying/impact_guard" seguem o padrão do Roll e não foram conferidos no jar.
     */
    public enum Guard { NO_MOD, NO_API, LOADING, EMPTY, GUARD, PARRY, OTHER }

    private static boolean guardWarned;

    public static Guard guard(ServerPlayer sp) {
        if (!Compat.epicFight()) return Guard.NO_MOD;
        try {
            Object c = slotContainer(sp, "GUARD");
            if (c == null) return Guard.LOADING;
            Object skill = c.getClass().getMethod("getSkill").invoke(c);
            if (skill == null) return Guard.EMPTY;
            String id = String.valueOf(skill.getClass().getMethod("getRegistryName").invoke(skill));
            return id.equals("epicfight:parrying") ? Guard.PARRY : id.equals("epicfight:guard") ? Guard.GUARD : Guard.OTHER;
        } catch (Throwable t) {
            if (!guardWarned) {
                guardWarned = true;
                OhmMod.LOGGER.warn("[OHM] leitura do espaço de guarda do Epic Fight falhou ({}).", t.toString());
            }
            return Guard.NO_API;
        }
    }

    /** Equipa o Aparo (Parrying) só com o espaço de guarda vazio; nunca troca escolha do jogador. */
    public static void equipParry(ServerPlayer sp) {
        try {
            var src = sp.server.createCommandSourceStack().withSuppressedOutput().withPermission(4);
            sp.server.getCommands().performPrefixedCommand(src,
                    "epicfight skill add " + sp.getGameProfile().getName() + " guard epicfight:parrying");
        } catch (Throwable t) {
            OhmMod.LOGGER.warn("[OHM] comando de guarda do Epic Fight falhou: {}", t.toString());
        }
    }

    /** A guarda está levantada agora (container ativo)? Melhor esforço: falha conta como "não". */
    public static boolean guarding(ServerPlayer sp) {
        if (!Compat.epicFight()) return false;
        try {
            Object c = slotContainer(sp, "GUARD");
            if (c == null) return false;
            return Boolean.TRUE.equals(c.getClass().getMethod("isActivated").invoke(c));
        } catch (Throwable t) {
            return false;
        }
    }

    private static Class<?> dodgeAnimType;
    private static boolean dodgeTypeLooked;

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
            if (real == null) return false;
            // 0.6.5.1 (doc 012): tipo que o jar expõe (DodgeAnimation) primeiro; o nome da classe fica só de reserva.
            if (!dodgeTypeLooked) {
                dodgeTypeLooked = true;
                try { dodgeAnimType = Class.forName("yesman.epicfight.api.animation.types.DodgeAnimation"); } catch (Throwable ignored) { }
            }
            if (dodgeAnimType != null) return dodgeAnimType.isInstance(real);
            return real.getClass().getSimpleName().contains("Dodge");
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * 0.6.7 (doc 014 §1): o jogador está no modo de combate do Epic Fight no servidor? null quando não dá para saber
     * (mod ausente, API diferente ou perfil carregando): nesse caso nada é bloqueado.
     */
    public static Boolean battleMode(ServerPlayer sp) {
        if (!Compat.epicFight()) return null;
        try {
            Object patch = playerPatch(sp);
            if (patch == null) return null;
            for (String n : new String[] {"isEpicFightMode", "isBattleMode"}) {
                try {
                    Method m = patch.getClass().getMethod(n);
                    return Boolean.TRUE.equals(m.invoke(patch));
                } catch (NoSuchMethodException ignored) { }
            }
        } catch (Throwable ignored) { }
        return null;
    }

    /**
     * 0.6.7: validação da origem no servidor. O ataque vanilla de um jogador (pacote de ataque → AttackEntityEvent)
     * contra uma criatura, na campanha e fora do modo de combate do Epic Fight, é cancelado: sem dano nem empurrão.
     * Os golpes do Epic Fight não passam por este evento (vêm das animações do mod), e nenhum outro dano é tocado.
     */
    @net.neoforged.bus.api.SubscribeEvent
    public static void vanillaAttack(net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || !(event.getTarget() instanceof net.minecraft.world.entity.LivingEntity)) return;
        if (sp.level().dimension() != com.ohm.campaign.Layout.ELDHOLLOW) return;
        if (Boolean.FALSE.equals(battleMode(sp))) event.setCanceled(true);
    }
}
