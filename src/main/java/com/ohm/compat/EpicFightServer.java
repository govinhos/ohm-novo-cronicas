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

    private static Class<?> capsType, patchType, slotType, slotsType;

    private EpicFightServer() {}

    private static Object playerPatch(ServerPlayer sp) throws Exception {
        if (capsType == null) {
            patchType = Class.forName("yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch");
            capsType = Class.forName("yesman.epicfight.world.capabilities.EpicFightCapabilities");
        }
        Method m = Calls.find(capsType, "getEntityPatch", c -> c.getParameterCount() == 2 && c.getParameterTypes()[1] == Class.class);
        if (m == null) throw new NoSuchMethodException("EpicFightCapabilities.getEntityPatch(Entity, Class)");
        Object patch = m.invoke(null, sp, patchType);
        return patch instanceof java.util.Optional<?> o ? o.orElse(null) : patch;
    }

    /** O container do espaço de esquiva (ou null se o perfil não existe ainda). */
    private static Object dodgeContainer(ServerPlayer sp) throws Exception {
        return slotContainer(sp, "DODGE");
    }

    /** Container de um espaço de técnica pelo nome do campo em SkillSlots (DODGE, GUARD). */
    private static Object slotContainer(ServerPlayer sp, String field) throws Exception {
        Object patch = playerPatch(sp);
        if (patch == null) return null;
        if (slotsType == null) {
            slotType = Class.forName("yesman.epicfight.skill.SkillSlot");
            slotsType = Class.forName("yesman.epicfight.skill.SkillSlots");
        }
        Method m = Calls.find(patch.getClass(), "getSkill", c -> c.getParameterCount() == 1
                && c.getParameterTypes()[0].isAssignableFrom(slotType) && c.getParameterTypes()[0] != Object.class);
        if (m != null) return m.invoke(patch, slotsType.getField(field).get(null));
        throw new NoSuchMethodException("PlayerPatch.getSkill(SkillSlot)");
    }

    /** Estado real do espaço de esquiva. */
    public static Dodge dodge(ServerPlayer sp) {
        if (!Compat.epicFight()) return Dodge.NO_MOD;
        try {
            Object c = dodgeContainer(sp);
            if (c == null) return Dodge.LOADING;
            Object skill = Calls.call(c, "getSkill");
            if (skill == null) return Dodge.EMPTY;
            String id = String.valueOf(Calls.call(skill, "getRegistryName"));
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
            Object skill = Calls.call(c, "getSkill");
            if (skill == null) return Guard.EMPTY;
            String id = String.valueOf(Calls.call(skill, "getRegistryName"));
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
            return Boolean.TRUE.equals(Calls.call(c, "isActivated"));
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
            Object real = animation(sp);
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
            return Boolean.TRUE.equals(Calls.call(patch, "isEpicFightMode")); // conferido no jar 21.17.3.1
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
        if (!com.ohm.combat.Field.allowed(sp) || !Compat.epicFight()) return; // sem o mod: combate próprio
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

    private static Method getAwait;
    /** Encurta a espera da recuperação para {@code most} ticks; nunca a alonga nem a recomeça. */
    /** Devolve a espera que sobrou, ou −1 sem leitura. */
    public static int awaitAtMost(ServerPlayer sp, int most) {
        if (!Compat.epicFight()) return -1;
        try {
            Object p = staminaPatch(sp);
            if (p == null) return -1;
            if (getAwait == null) getAwait = p.getClass().getMethod("getStaminaRegenAwaitTicks");
            int now = ((Number) getAwait.invoke(p)).intValue();
            if (now > most) setAwait.invoke(p, most);
            return Math.min(now, most);
        } catch (Throwable t) {
            if (!awaitLost) { awaitLost = true; com.ohm.OhmMod.LOGGER.warn("[OHM] espera do vigor fora de alcance: {}", t.toString()); }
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

    /** O alvo que o Epic Fight tem para este jogador (trava ou mira), ou null. */
    public static net.minecraft.world.entity.LivingEntity target(ServerPlayer sp) {
        if (!Compat.epicFight()) return null;
        try {
            Object patch = playerPatch(sp);
            return patch != null && Calls.call(patch, "getTarget") instanceof net.minecraft.world.entity.LivingEntity e ? e : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * 0.10.19: vira o corpo do golpe, e a caixa de contato com ele. O Epic Fight prende a direção quando o golpe começa; quem gira em volta do alvo no
     * ar terminaria o corte olhando para onde o alvo estava. Fora do golpe ele próprio devolve o corpo ao olhar.
     * @param tell avisa também quem está olhando
     */
    public static void face(ServerPlayer sp, float yaw, boolean tell) {
        if (!Compat.epicFight()) return;
        try {
            Object patch = playerPatch(sp);
            if (patch != null) Calls.find(patch.getClass(), "setModelYRot", c -> c.getParameterCount() == 2).invoke(patch, yaw, tell);
        } catch (Throwable ignored) { }
    }

    /** O golpe em curso já tocou esta criatura: o Epic Fight não a fere outra vez na mesma passagem. */
    @SuppressWarnings("unchecked")
    public static void tried(ServerPlayer sp, net.minecraft.world.entity.Entity e) {
        if (!Compat.epicFight()) return;
        try {
            Object patch = playerPatch(sp);
            if (patch != null && Calls.call(patch, "getCurrentlyAttackTriedEntities") instanceof java.util.List<?> l && !l.contains(e)) ((java.util.List<Object>) l).add(e);
        } catch (Throwable ignored) { }
    }

    /** Animação do Epic Fight tocando agora no servidor (objeto real, sem o acessor), ou null. */
    public static Object animation(ServerPlayer sp) {
        if (!Compat.epicFight()) return null;
        try {
            Object patch = playerPatch(sp);
            if (patch == null) return null;
            Object animator = Calls.call(patch, "getAnimator");
            Method playing = Calls.find(animator.getClass(), "getPlayerFor", c -> c.getParameterCount() == 1);
            Object player = playing == null ? null : playing.invoke(animator, (Object) null);
            if (player == null) return null;
            Object anim = Calls.call(player, "getAnimation");
            if (anim == null) return null;
            if (Calls.plain(anim, "get") != null) { Object real = Calls.call(anim, "get"); if (real != null) return real; }
            return anim;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Segundos já tocados da animação de agora, no tempo dela (a velocidade de ataque já conta), ou −1 sem leitura. */
    public static float elapsed(ServerPlayer sp) {
        if (!Compat.epicFight()) return -1;
        try {
            Object animator = Calls.call(playerPatch(sp), "getAnimator");
            Object player = Calls.find(animator.getClass(), "getPlayerFor", c -> c.getParameterCount() == 1).invoke(animator, (Object) null);
            return ((Number) Calls.call(player, "getElapsedTime")).floatValue();
        } catch (Throwable t) {
            return -1;
        }
    }

    /** O mesmo, só do golpe em si: −1 também na ligação, enquanto o corpo ainda sai da pose anterior (0.10.20). */
    public static float within(ServerPlayer sp) {
        Object a = animation(sp);
        return a == null || a.getClass().getSimpleName().contains("Link") ? -1 : elapsed(sp);
    }

    /** O corpo já aceita outro golpe (a recuperação do último abriu)? Sem leitura, sim: quem pergunta tem o próprio intervalo mínimo. */
    public static boolean ready(ServerPlayer sp) {
        if (!Compat.epicFight()) return false;
        try {
            Object patch = playerPatch(sp);
            return patch != null && Boolean.TRUE.equals(Calls.call(Calls.call(patch, "getEntityState"), "canBasicAttack"));
        } catch (Throwable t) {
            return true;
        }
    }

    private static Class<?> attackAnimType;
    private static boolean attackTypeLooked;

    /** Corpo de uma técnica do OHM (assets/ohm/animmodels/animations/biped/skill): não fere nem cobra por conta própria. */
    public static boolean gesture(Object anim) {
        if (anim == null) return false;
        String n = String.valueOf(anim);
        return n.contains("ohm:") && n.contains("biped/skill/");
    }

    /** Golpe do OHM (assets/ohm/animmodels), com fita própria no cliente. */
    public static boolean ours(Object anim) { return anim != null && String.valueOf(anim).contains("ohm:"); }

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

    // ---- 0.10.9 (doc 031): o ataque que segue a esquiva vira pivô, antes de o Epic Fight escolher o golpe comum
    private static boolean pivotReady;

    @net.neoforged.bus.api.SubscribeEvent
    public static void readyPivot(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if (pivotReady || !Compat.epicFight()) return;
        pivotReady = true;
        try {
            listen("COMBO_ATTACK", "ohm:pivo", EpicFightServer::pivot);
        } catch (Throwable t) { com.ohm.OhmMod.LOGGER.warn("[OHM] pivô depois da esquiva indisponível ({}); sai o golpe comum", t.toString()); }
    }

    /** Um ouvinte de evento do jogador no Epic Fight, por reflexão. */
    public static void listen(String event, String id, java.util.function.Consumer<Object> run) throws ReflectiveOperationException {
        Object hook = Class.forName("yesman.epicfight.api.event.EpicFightEventHooks$Player").getField(event).get(null);
        Class<?> type = Class.forName("yesman.epicfight.api.event.subscription.DefaultEventSubscription");
        Object ear = java.lang.reflect.Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, (self, m, args) -> switch (m.getName()) {
            case "hashCode" -> System.identityHashCode(self);
            case "equals" -> self == args[0];
            case "toString" -> id;
            default -> { if (args != null && args.length == 1) run.accept(args[0]); yield null; }
        });
        hook.getClass().getMethod("registerEvent", type, String.class).invoke(hook, ear, id);
    }

    // ---- 0.10.17 (doc 036): um preço só para a esquiva, o mesmo no cliente que pede e no servidor que cobra
    private static boolean priceReady, priceLost, awaitLost;
    /** Chamado na carga do mod, nos dois lados. */
    public static void readyPrice() {
        if (priceReady || !Compat.epicFight()) return;
        priceReady = true;
        try { listen("CONSUME_SKILL", "ohm:esquiva", EpicFightServer::price); }
        catch (Throwable t) { com.ohm.OhmMod.LOGGER.warn("[OHM] preço da esquiva não combinado com o Epic Fight ({}); o servidor completa depois", t.toString()); }
    }

    private static void price(Object event) {
        try {
            if (!event.getClass().getMethod("getSkill").invoke(event).getClass().getName().startsWith("yesman.epicfight.skill.dodge.")) return;
            if (!"STAMINA".equals(String.valueOf(event.getClass().getMethod("getResourceType").invoke(event)))) return;
            Object patch = event.getClass().getMethod("getEntityPatch").invoke(event);
            if (!(patch.getClass().getMethod("getOriginal").invoke(patch) instanceof net.minecraft.world.entity.player.Player p)) return;
            float cost = p instanceof ServerPlayer sp ? com.ohm.combat.Vigor.dodgePrice(sp) : com.ohm.combat.Vigor.dodge(p);
            if (cost < 0) return;
            float max = ((Number) patch.getClass().getMethod("getMaxStamina").invoke(patch)).floatValue();
            event.getClass().getMethod("setAmount", float.class).invoke(event, cost * max / 100f);
        } catch (ReflectiveOperationException e) { if (!priceLost) { priceLost = true; com.ohm.OhmMod.LOGGER.warn("[OHM] preço da esquiva: {}", e.toString()); } }
    }

    // ---- 0.10.35 (orientação 054): a esquiva corta a recuperação do golpe
    private static boolean looseReady, looseLost;
    /** O novo combate está ligado para quem joga neste computador? O cliente preenche; sem ele, falso. */
    public static java.util.function.BooleanSupplier fresh = () -> false;

    /** Chamado na carga do mod, nos dois lados: quem pede (cliente) e quem confirma (servidor) têm de dar a mesma resposta. */
    public static void readyLoose() {
        if (looseReady || !Compat.epicFight()) return;
        looseReady = true;
        try { listen("CAST_SKILL", "ohm:solta", EpicFightServer::loosen); }
        catch (Throwable t) { com.ohm.OhmMod.LOGGER.warn("[OHM] esquiva que corta a recuperação indisponível ({}); vale a espera do Epic Fight", t.toString()); }
    }

    /**
     * Magia: a esquiva sai a qualquer momento do gesto. Golpe de arma: só depois do contato, na recuperação (nível 3 do Epic Fight). No ar, atordoado ou
     * numa técnica do G de arma, continua a regra de sempre.
     */
    private static void loosen(Object event) {
        try {
            Class<?> type = event.getClass();
            if (Boolean.TRUE.equals(type.getMethod("isStateExecutable").invoke(event))) return;
            Object skill = Calls.call(type.getMethod("getSkillContainer").invoke(event), "getSkill");
            if (skill == null) return;
            boolean guard = skill.getClass().getName().startsWith("yesman.epicfight.skill.guard.");
            if (!guard && !skill.getClass().getName().startsWith("yesman.epicfight.skill.dodge.")) return;
            Object patch = type.getMethod("getPlayerPatch").invoke(event);
            if (!(patch.getClass().getMethod("getOriginal").invoke(patch) instanceof net.minecraft.world.entity.player.Player p) || !p.onGround() || p.isPassenger()) return;
            if (!(p instanceof ServerPlayer sp ? com.ohm.yard.Lab.sample(sp) : fresh.getAsBoolean())) return;
            Object animator = Calls.call(patch, "getAnimator"), player = Calls.find(animator.getClass(), "getPlayerFor", c -> c.getParameterCount() == 1).invoke(animator, (Object) null);
            Object real = Calls.call(Calls.call(player, "getRealAnimation"), "get");
            if (guard) { // 0.10.50: a guarda sobe durante a esquiva; só a postura entra por cima, o rolamento segue até o fim
                if (Class.forName("yesman.epicfight.api.animation.types.DodgeAnimation").isInstance(real)) type.getMethod("setStateExecutable", boolean.class).invoke(event, true);
                return;
            }
            String name = String.valueOf(real);
            boolean magic = name.contains("biped/skill/cajado_vidro_") || name.contains("biped/skill/grimorio_margens_") || name.contains("biped/skill/foco_lanterna_") || name.contains("biped/skill/arco_mata_novo_leque") || name.contains("biped/skill/arco_mata_novo_rente");
            if (!magic && !(name.contains("ohm:biped/combat/") && ((Number) Calls.call(Calls.call(patch, "getEntityState"), "getLevel")).intValue() == 3)) return;
            type.getMethod("setStateExecutable", boolean.class).invoke(event, true);
        } catch (Throwable t) { if (!looseLost) { looseLost = true; com.ohm.OhmMod.LOGGER.warn("[OHM] esquiva na recuperação: {}", t.toString()); } }
    }

    private static void pivot(Object event) {
        try {
            Object patch = event.getClass().getMethod("getPlayerPatch").invoke(event);
            if (patch.getClass().getMethod("getOriginal").invoke(patch) instanceof ServerPlayer sp && (com.ohm.combat.Sample.owns(sp) || com.ohm.combat.Vigor.pivot(sp))) event.getClass().getMethod("cancel").invoke(event);
        } catch (ReflectiveOperationException e) { com.ohm.OhmMod.LOGGER.debug("[OHM] pivô: {}", e.toString()); }
    }

    // ---- 0.7.1 (doc 016 P1·4): animação corporal do Epic Fight tocada pelo servidor (sincronizada com o cliente)
    private static Object[] animCache;
    private static boolean animBroken;
    private static final java.util.Set<String> animMissing = new java.util.HashSet<>();

    /**
     * Toca no jogador a primeira animação instalada da lista (campos estáticos de
     * {@code yesman.epicfight.gameasset.Animations}), por {@code playAnimationSynchronized}. Tudo por reflexão: se o
     * nome ou a assinatura não existirem nesta versão do EF, registra uma vez e devolve false (o golpe segue sem
     * animação corporal, avisado no log). 0.10.0: nome com ":" é uma animação própria (assets/ohm/animmodels), pelo id.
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
                    anim = n.indexOf(':') < 0 ? anims.getField(n).get(null)
                            : Class.forName("yesman.epicfight.api.animation.AnimationManager").getMethod("byKey", String.class).invoke(null, n);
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
