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
            return Boolean.TRUE.equals(patch.getClass().getMethod("isEpicFightMode").invoke(patch)); // conferido no jar 21.17.3.1
        } catch (Throwable ignored) { }
        return null;
    }

    private static boolean modeWarned;

    /**
     * 0.6.7: validação da origem no servidor. O ataque vanilla de um jogador (pacote de ataque → AttackEntityEvent)
     * contra uma criatura, na campanha e fora do modo de combate do Epic Fight, é cancelado: sem dano nem empurrão.
     * Os golpes do Epic Fight não passam por este evento (vêm das animações do mod), e nenhum outro dano é tocado.
     */
    @net.neoforged.bus.api.SubscribeEvent
    public static void vanillaAttack(net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || !(event.getTarget() instanceof net.minecraft.world.entity.LivingEntity)) return;
        if (sp.level().dimension() != com.ohm.campaign.Layout.ELDHOLLOW || !Compat.epicFight()) return; // sem o mod: combate próprio
        // 0.7.0 (doc 015 §1): só passa com o modo do Epic Fight confirmado; leitura falha também bloqueia (e avisa uma vez).
        Boolean mode = battleMode(sp);
        if (!Boolean.TRUE.equals(mode)) {
            event.setCanceled(true);
            if (mode == null && !modeWarned) {
                modeWarned = true;
                OhmMod.LOGGER.warn("[OHM] modo do Epic Fight ilegível no servidor: golpe vanilla bloqueado por segurança");
            }
        }
    }

    // ------------------------------------------------------------------ 0.7.0 (doc 015 §2): vigor e animação
    // Nomes conferidos no jar 21.17.3.1: PlayerPatch.getStamina/getMaxStamina/setStamina/setStaminaRegenAwaitTicks.

    private static Method getSt, getMax, setSt, setAwait;

    private static Object staminaPatch(ServerPlayer sp) throws Exception {
        Object p = playerPatch(sp);
        if (p != null && getSt == null) {
            Class<?> c = p.getClass();
            getSt = c.getMethod("getStamina");
            getMax = c.getMethod("getMaxStamina");
            setSt = c.getMethod("setStamina", float.class);
            setAwait = c.getMethod("setStaminaRegenAwaitTicks", int.class);
        }
        return p;
    }

    /** Vigor em escala 0..100, ou −1 sem leitura. */
    public static float stamina100(ServerPlayer sp) {
        if (!Compat.epicFight()) return -1;
        try {
            Object p = staminaPatch(sp);
            if (p == null) return -1;
            float max = ((Number) getMax.invoke(p)).floatValue();
            return max <= 0 ? -1 : ((Number) getSt.invoke(p)).floatValue() * 100f / max;
        } catch (Throwable t) {
            return -1;
        }
    }

    /** Ajusta o vigor para {@code v100} (escala 0..100) e, se {@code await} ≥ 0, a espera da recuperação. */
    public static void setStamina100(ServerPlayer sp, float v100, int await) {
        if (!Compat.epicFight()) return;
        try {
            Object p = staminaPatch(sp);
            if (p == null) return;
            float max = ((Number) getMax.invoke(p)).floatValue();
            setSt.invoke(p, Math.max(0, Math.min(max, v100 * max / 100f)));
            if (await >= 0) setAwait.invoke(p, await);
        } catch (Throwable ignored) { }
    }

    /** Animação do Epic Fight tocando agora no servidor (objeto real, sem o acessor), ou null. */
    public static Object animation(ServerPlayer sp) {
        if (!Compat.epicFight()) return null;
        try {
            Object patch = playerPatch(sp);
            if (patch == null) return null;
            Object animator = patch.getClass().getMethod("getAnimator").invoke(patch);
            Object player = null;
            for (Method m : animator.getClass().getMethods()) {
                if (m.getName().equals("getPlayerFor") && m.getParameterCount() == 1) { player = m.invoke(animator, (Object) null); break; }
            }
            if (player == null) return null;
            Object anim = player.getClass().getMethod("getAnimation").invoke(player);
            if (anim == null) return null;
            try { Object real = anim.getClass().getMethod("get").invoke(anim); if (real != null) return real; } catch (NoSuchMethodException ignored) { }
            return anim;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Class<?> attackAnimType;
    private static boolean attackTypeLooked;

    /** A animação é um golpe (AttackAnimation do Epic Fight)? */
    public static boolean isAttack(Object anim) {
        if (anim == null) return false;
        if (!attackTypeLooked) {
            attackTypeLooked = true;
            try { attackAnimType = Class.forName("yesman.epicfight.api.animation.types.AttackAnimation"); } catch (Throwable ignored) { }
        }
        if (dodgeAnimType != null && dodgeAnimType.isInstance(anim)) return false;
        return attackAnimType != null ? attackAnimType.isInstance(anim) : anim.getClass().getSimpleName().contains("Attack");
    }

    // ------------------------------------------------------------------ 0.9.0: alcance da lança
    private static final java.util.Set<Object> tuned = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private static boolean reachWarned;

    /**
     * O tipo de arma em JSON não tem chave para o alcance: o Epic Fight usa 0,2 e o avanço do golpe para perto demais,
     * onde a ponta já passou do alvo. A lança nativa dele usa 1,0. Aqui o mesmo valor é posto na capacidade da lança do
     * OHM, uma vez por capacidade. Se o campo mudar de nome, a lança só fica com o alcance de antes (avisado no log).
     */
    public static void tuneLance(net.minecraft.world.item.ItemStack lance) {
        if (reachWarned || !Compat.epicFight()) return;
        try {
            Object cap = null;
            for (Method m : Class.forName("yesman.epicfight.world.capabilities.EpicFightCapabilities").getMethods()) {
                if (m.getName().equals("getItemStackCapability") && m.getParameterCount() == 1) { cap = m.invoke(null, lance); break; }
            }
            if (cap == null || !tuned.add(cap)) return;
            for (Class<?> c = cap.getClass(); c != null; c = c.getSuperclass()) {
                for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                    if (!f.getName().equals("reach") || java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    if (f.getType() == float.class) f.setFloat(cap, 1f); else if (f.getType() == double.class) f.setDouble(cap, 1); else continue;
                    OhmMod.LOGGER.info("[OHM] alcance da lança no Epic Fight ajustado para 1,0");
                    return;
                }
            }
            throw new NoSuchFieldException("reach em " + cap.getClass().getName());
        } catch (Throwable t) {
            reachWarned = true;
            OhmMod.LOGGER.warn("[OHM] alcance da lança no Epic Fight não ajustado ({})", t.toString());
        }
    }

    @net.neoforged.bus.api.SubscribeEvent
    public static void holdLance(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        var held = event.getEntity().getMainHandItem();
        if (event.getEntity().tickCount % 10 == 0 && com.ohm.combat.Arms.LANCE.is(held)) tuneLance(held);
    }

    // ---- 0.7.1 (doc 016 P1·4): animação corporal do Epic Fight tocada pelo servidor (sincronizada com o cliente)
    private static Object[] animCache;
    private static boolean animBroken;
    private static final java.util.Set<String> animMissing = new java.util.HashSet<>();

    /**
     * Toca no jogador a primeira animação instalada da lista (campos estáticos de
     * {@code yesman.epicfight.gameasset.Animations}), por {@code playAnimationSynchronized}. Tudo por reflexão: se o
     * nome ou a assinatura não existirem nesta versão do EF, registra uma vez e devolve false (o golpe segue sem
     * animação corporal, avisado no log).
     */
    public static boolean playAnimation(ServerPlayer sp, float transition, String... names) {
        if (animBroken || !Compat.epicFight()) return false;
        try {
            Object patch = playerPatch(sp);
            Class<?> anims = Class.forName("yesman.epicfight.gameasset.Animations");
            Object anim = null;
            String used = null;
            for (String n : names) {
                try {
                    anim = anims.getField(n).get(null);
                    used = n;
                    if (anim != null) break;
                } catch (NoSuchFieldException ignored) { }
            }
            if (anim == null) { // só esta lista não existe nesta versão: os outros gestos continuam com corpo
                if (animMissing.add(names[0])) com.ohm.OhmMod.LOGGER.warn("[OHM] animações do Epic Fight não encontradas: {}", String.join("/", names));
                return false;
            }
            Method play = null;
            for (Class<?> c = patch.getClass(); c != null && play == null; c = c.getSuperclass()) {
                for (Method m : c.getDeclaredMethods()) {
                    Class<?>[] ps = m.getParameterTypes();
                    if (m.getName().equals("playAnimationSynchronized") && ps.length == 2 && ps[1] == float.class && ps[0].isInstance(anim)) {
                        play = m;
                        break;
                    }
                }
            }
            if (play == null) throw new NoSuchMethodException("playAnimationSynchronized(" + anim.getClass().getSimpleName() + ", float)");
            play.setAccessible(true);
            play.invoke(patch, anim, transition);
            if (animCache == null) {
                animCache = new Object[] {used};
                com.ohm.OhmMod.LOGGER.info("[OHM] animação corporal do Epic Fight ligada ({})", used);
            }
            return true;
        } catch (Throwable t) {
            animBroken = true;
            com.ohm.OhmMod.LOGGER.warn("[OHM] animação corporal do Epic Fight indisponível ({}); as técnicas seguem só com lâmina e partículas", t.toString());
            return false;
        }
    }
}
