package com.ohm.equip;

import com.ohm.OhmMod;
import com.ohm.campaign.Rest;
import com.ohm.combat.Arms;
import com.ohm.combat.Cue;
import com.ohm.combat.Energy;
import com.ohm.combat.Field;
import com.ohm.combat.Strikes;
import com.ohm.combat.Vigor;
import com.ohm.progress.Family;
import com.ohm.registry.OhmArmor;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * O que um traje muda (0.10.0, orientação 024 §oficina). Duas coisas: a carga das peças vestidas, que decide o custo da esquiva
 * dentro de ±10%, e a vantagem de cada conjunto, com duas peças ou mais. Os quadros de esquiva e as janelas de azul e vermelho
 * não mudam com roupa nenhuma. O Couro da Estrada é a referência: carga média, custo de sempre.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Suits {
    /** Faixa de carga; {@code dodge} multiplica o custo da esquiva. */
    public enum Load {
        LEVE(0.9f), MEDIA(1f), PESADA(1.1f);
        public final float dodge;
        Load(float dodge) { this.dodge = dodge; }
        public String key() { return "ohm.carga." + name().toLowerCase(java.util.Locale.ROOT); }
    }

    public static final int LIGHT = 8, HEAVY = 12, SHOULDER = 2, PAIR = 2;
    /** Guarda comum: nenhum desconto somado passa daqui. */
    public static final float GUARD_FLOOR = 17;
    /** Sem golpe nem bloqueio por este tempo, a próxima guarda é a "primeira". */
    private static final int RESTED = 80, WET = 60, CHANNEL = 60, CHANNEL_WAIT = 200, TRAIL = 40, ECHO = 40;
    private static final ResourceLocation PACE = OhmMod.id("traje_passo"), LUNGS = OhmMod.id("traje_folego");

    private static final class State {
        int acted = -1000, heavyUntil = -1, wetUntil = -1, stepUntil = -1, stepReady = -1, trailUntil = -1, echoAt = -1000;
        LivingEntity trail;
    }
    private static final Map<UUID, State> states = new HashMap<>();

    private Suits() {}

    private static State st(ServerPlayer sp) { return states.computeIfAbsent(sp.getUUID(), k -> new State()); }
    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }

    // ------------------------------------------------------------------ carga (cliente e servidor)
    /** Conjunto a que a peça pertence, ou null. */
    public static OhmArmor.Suit of(ItemStack s) {
        if (!(s.getItem() instanceof ArmorItem)) return null;
        for (OhmArmor.Suit u : OhmArmor.SUITS) for (var p : u.pieces()) if (s.is(p.get())) return u;
        return null;
    }

    /** Peso de uma peça: cabeça 2, peito 4, pernas 3, pés 1, vezes o do conjunto. Conjunto novo sem linha aqui é médio. */
    public static float weight(ItemStack s) {
        OhmArmor.Suit u = of(s);
        if (u == null) return 0;
        float k = switch (u.id()) {
            case "cais", "arquivo", "manto_ezran" -> 0.6f;
            case "cacador_sulco" -> 0.7f;
            case "mergulhador_farol", "casca_ecos" -> 1.2f;
            case "sineiro_bellmoor" -> 1.3f;
            case "guarda" -> 1.5f;
            case "haldrik" -> 1.8f;
            default -> 1f;
        };
        int part = switch (((ArmorItem) s.getItem()).getEquipmentSlot()) { case HEAD -> 2; case CHEST -> 4; case LEGS -> 3; default -> 1; };
        return part * k + (Fittings.has(s, Fittings.Fit.OMBREIRA) ? SHOULDER : 0);
    }

    public static float weight(List<ItemStack> worn) {
        float w = 0;
        for (ItemStack s : worn) w += weight(s);
        return w;
    }

    /** Sem duas peças de algum traje não há carga leve: roupa nenhuma custa o mesmo que o Couro. */
    public static Load load(List<ItemStack> worn) {
        float w = weight(worn);
        int n = 0;
        for (ItemStack s : worn) if (of(s) != null) n++;
        return w > HEAVY ? Load.PESADA : w < LIGHT && n >= PAIR ? Load.LEVE : Load.MEDIA;
    }

    public static List<ItemStack> worn(LivingEntity e) {
        return List.of(e.getItemBySlot(EquipmentSlot.HEAD), e.getItemBySlot(EquipmentSlot.CHEST), e.getItemBySlot(EquipmentSlot.LEGS), e.getItemBySlot(EquipmentSlot.FEET));
    }

    /** Custo da esquiva com estas peças (sem vantagem passageira). */
    public static float dodge(List<ItemStack> worn) { return Vigor.DODGE * load(worn).dodge; }

    public static int pieces(List<ItemStack> worn, String suit) {
        int n = 0;
        for (ItemStack s : worn) { var u = of(s); if (u != null && u.id().equals(suit)) n++; }
        return n;
    }

    private static boolean perk(ServerPlayer sp, String suit) { return pieces(worn(sp), suit) >= PAIR; }

    // ------------------------------------------------------------------ perguntas do combate
    /** Vigor desta esquiva. A vantagem do Errante e a carga leve não somam: o piso é 10% abaixo do normal. */
    public static float dodgeCost(ServerPlayer sp) {
        return Math.max(Vigor.DODGE * 0.9f, dodge(worn(sp)) - (strides(sp) ? Vigor.DODGE * 0.1f : 0));
    }

    private static boolean strides(ServerPlayer sp) { return now(sp) <= st(sp).stepUntil && perk(sp, "errante_constelacao"); }

    /** A esquiva começou de verdade: só agora a vantagem de um uso se gasta (0.10.18). Perguntar o preço não a consome. */
    public static void dodged(ServerPlayer sp) {
        if (!strides(sp)) return;
        State s = st(sp);
        s.stepUntil = -1;
        s.stepReady = now(sp) + CHANNEL_WAIT;
    }

    private static boolean rested(ServerPlayer sp) { return now(sp) - st(sp).acted >= RESTED; }

    /** Vigor da guarda comum contra o golpe que está chegando. */
    public static float guardCost(ServerPlayer sp) {
        float c = Vigor.GUARD;
        if (perk(sp, "vigilia")) c -= 3;
        if (Fittings.has(sp.getItemBySlot(EquipmentSlot.CHEST), Fittings.Fit.OMBREIRA) && rested(sp)) c -= Vigor.GUARD * 0.1f;
        return Math.max(GUARD_FLOOR, c);
    }

    /** Quanto do empurrão de um golpe bloqueado chega ao jogador. Pergunte antes de {@link Strikes#feedback}. */
    public static double recoil(ServerPlayer sp) { return perk(sp, "guarda") && rested(sp) ? 0.4 : 1; }

    /** Quanto do empurrão de um golpe recebido chega: o traje de Haldrik firma quem prepara um golpe pesado. */
    public static double steady(LivingEntity e) {
        return e instanceof ServerPlayer sp && now(sp) <= st(sp).heavyUntil && perk(sp, "haldrik") ? 0.5 : 1;
    }

    /** Intervalo da recuperação de Energia fora de combate (múltiplo de 10). */
    public static int energyEvery(ServerPlayer sp) { return perk(sp, "arquivo") || perk(sp, "manto_ezran") ? 30 : Energy.REGEN_EVERY; }

    // ------------------------------------------------------------------ avisos do combate
    /** Um golpe comum começou. */
    static void acted(ServerPlayer sp, Arms.Profile arm) {
        State s = st(sp);
        s.acted = now(sp);
        if (arm != null && (arm.family() == Family.MARTELO || arm.family() == Family.MONTANTE)) s.heavyUntil = now(sp) + 20;
    }

    /** Energia gasta: abre a esquiva mais barata do Errante. {@code undone}: o gasto voltou, então não abre nada. */
    public static void channelled(ServerPlayer sp, boolean undone) {
        State s = st(sp);
        s.stepUntil = !undone && now(sp) >= s.stepReady ? now(sp) + CHANNEL : -1;
    }

    /** Defesa resolvida: quem defende participou do encontro, e o traje responde. */
    public static void defended(ServerPlayer sp, Strikes.Result r, LivingEntity foe) {
        boolean good = r == Strikes.Result.PARRIED || r == Strikes.Result.PERFECT_DODGE || r == Strikes.Result.BLOCKED;
        if (good && foe != null) Spoils.fought(foe, sp);
        State s = st(sp);
        if (r == Strikes.Result.BLOCKED || r == Strikes.Result.PARRIED) s.acted = now(sp);
        if (r == Strikes.Result.PARRIED) {
            if (perk(sp, "casca_ecos") && now(sp) - s.echoAt >= ECHO) { // a pancada defendida volta como fôlego
                s.echoAt = now(sp);
                Vigor.restore(sp, 5);
            }
            if (perk(sp, "sineiro_bellmoor")) { // a mesma janela de apoio, dita também por um sino curto
                sp.connection.send(new ClientboundSoundPacket(Holder.direct(SoundEvents.BELL_BLOCK), SoundSource.PLAYERS, sp.getX(), sp.getY(), sp.getZ(), 0.7f, 1.7f, 0));
                if (foe != null) sp.serverLevel().sendParticles(sp, ParticleTypes.ENCHANT, false, foe.getX(), foe.getY() + foe.getBbHeight() + 0.4, foe.getZ(), 18, 0.4, 0.2, 0.4, 0.3);
            }
        }
        if ((r == Strikes.Result.PERFECT_DODGE || r == Strikes.Result.DODGED) && foe instanceof Cue.Source && perk(sp, "cacador_sulco")) {
            s.trail = foe;
            s.trailUntil = now(sp) + TRAIL;
        }
    }

    // ------------------------------------------------------------------ vantagens de passo e fôlego
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 4 != 2) return;
        State s = st(sp);
        if (sp.isOnFire() && perk(sp, "manto_ezran")) sp.clearFire(); // 0.10.39: o fogo reconhece o manto
        if (s.trail != null) {
            if (now(sp) > s.trailUntil || !s.trail.isAlive() || s.trail.level() != sp.level()) s.trail = null;
            else sp.serverLevel().sendParticles(sp, ParticleTypes.LARGE_SMOKE, false, s.trail.getX(), s.trail.getY() + 0.2, s.trail.getZ(), 3, 0.2, 0.05, 0.2, 0.005);
        }
        if (sp.tickCount % 8 != 2) return;
        boolean on = Field.allowed(sp) && sp.isAlive();
        List<ItemStack> worn = worn(sp);
        boolean cais = on && pieces(worn, "cais") >= PAIR;
        if (cais && sp.isInWater() && !sp.isUnderWater() && sp.onGround()) s.wetUntil = now(sp) + WET;
        double pace = cais && !sp.isInWater() && now(sp) <= s.wetUntil ? 0.10
                : on && sp.isSprinting() && pieces(worn, "couro_estrada") >= PAIR && !Rest.inCombat(sp) ? 0.05 : 0;
        modify(sp, Attributes.MOVEMENT_SPEED, PACE, pace, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        modify(sp, Attributes.OXYGEN_BONUS, LUNGS, on && pieces(worn, "mergulhador_farol") >= PAIR ? 1 : 0, AttributeModifier.Operation.ADD_VALUE);
    }

    private static void modify(ServerPlayer sp, Holder<Attribute> what, ResourceLocation id, double v, AttributeModifier.Operation op) {
        var a = sp.getAttribute(what);
        if (a == null) return;
        var old = a.getModifier(id);
        if (v == 0) { if (old != null) a.removeModifier(id); }
        else if (old == null || old.amount() != v) a.addOrUpdateTransientModifier(new AttributeModifier(id, v, op));
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { states.remove(event.getEntity().getUUID()); }
}
