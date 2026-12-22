package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.compat.EpicFightServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 0.7.0 (doc 015 §2): um saldo só de vigor, o do Epic Fight, decidido no servidor. Escala de referência 0..100.
 *
 * <ul>
 *   <li>Cortes leves custam 9, 11 e 14 (primeiro, segundo e terceiro do encadeamento), cobrados uma vez no início
 *       confirmado da animação de golpe, acerte ou erre, com qualquer número de alvos.</li>
 *   <li>Esquiva custa 18 no total: o que o Epic Fight já descontou no mesmo início conta (sem cobrança dupla).</li>
 *   <li>Guarda comum custa 22 por impacto (aplicado por quem resolve o golpe, ex.: Devorador). Sem saldo, a guarda
 *       quebra: 0,6 s de vulnerabilidade, sem travar o jogador.</li>
 *   <li>Recuperação só 0,65 s depois do último gasto (espera do próprio Epic Fight); defendendo, pela metade.</li>
 * </ul>
 * O cliente nega o clique antes da animação quando o saldo não cobre o corte (CombatIntent); aqui o saldo nunca fica
 * negativo.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Vigor {
    public static final float[] ATTACK_COST = {9, 11, 14};
    /** 0.9.0 (doc 019): a lança paga mais no terceiro golpe, que é a estocada com o corpo todo. */
    private static final float[] LANCE_COST = {11, 9, 16};

    /** Custo do corte {@code idx} por família; {@code light} = nó Fio curto. Cliente e servidor usam a mesma conta. */
    public static float cost(com.ohm.progress.Family f, int idx, boolean light) {
        if (f == com.ohm.progress.Family.LANCA) return LANCE_COST[idx];
        return ATTACK_COST[idx] - (light && idx == 0 && f == com.ohm.progress.Family.ESPADA ? 3 : 0);
    }

    /** Posição (0 a 2) do último corte no encadeamento. */
    public static int combo(ServerPlayer sp) { return st(sp).combo; }

    public static final float DODGE = 18, GUARD = 22;
    public static final int REGEN_AWAIT = 13, BREAK_TICKS = 12, COMBO_GAP = 16;

    private static final class State {
        Object anim;
        int unpaidLog = -100, combo, lastAttackEnd = -100, guardStart = -100, dodgeStart = -100, vulnerableUntil = -100;
        boolean guarding, dodging, unpaid;
        float last = -1, dodgeBefore = -1;
    }

    private static final Map<UUID, State> states = new HashMap<>();

    private Vigor() {}

    private static State st(ServerPlayer sp) {
        return states.computeIfAbsent(sp.getUUID(), k -> new State());
    }

    private static int now(ServerPlayer sp) {
        return sp.server.getTickCount();
    }

    private static boolean applies(ServerPlayer sp) {
        return Field.allowed(sp) && com.ohm.compat.Compat.epicFight() && sp.isAlive();
    }

    /** Desconta {@code cost} (escala 100) e segura a recuperação. Retorna false se não havia saldo (fica em 0). */
    public static boolean spend(ServerPlayer sp, float cost) {
        float v = EpicFightServer.stamina100(sp);
        if (v < 0) return true; // sem leitura: não pune
        EpicFightServer.setStamina100(sp, v - cost, com.ohm.progress.Arts.regenAwait(sp));
        com.ohm.yard.Report.vigor(sp, Math.min(v, cost));
        st(sp).last = Math.max(0, v - cost);
        if (v < cost || v - cost < 1) com.ohm.progress.Arts.exhausted(sp);
        return v >= cost;
    }

    public static void restore(ServerPlayer sp, float amount) {
        float v = EpicFightServer.stamina100(sp);
        if (v >= 0) {
            EpicFightServer.setStamina100(sp, v + amount, -1);
            st(sp).last = Math.min(100, v + amount);
        }
    }

    /** Repõe um saldo guardado (escala 100), sem passar do limite de agora. Saldo negativo quer dizer "não havia leitura". */
    public static void recall(ServerPlayer sp, float saved) {
        if (saved < 0 || EpicFightServer.stamina100(sp) < 0) return;
        float v = Math.min(100, saved);
        EpicFightServer.setStamina100(sp, v, -1);
        State s = st(sp);
        s.last = v;
        s.vulnerableUntil = -100;
    }

    /** Guarda quebrada: saldo zerado e 0,6 s em que a guarda não protege. */
    public static void breakGuard(ServerPlayer sp) {
        EpicFightServer.setStamina100(sp, 0, REGEN_AWAIT + BREAK_TICKS);
        State s = st(sp);
        s.last = 0;
        s.vulnerableUntil = now(sp) + BREAK_TICKS;
    }

    /** Zera o vigor sem quebrar guarda (golpe azul recebido de peito aberto). */
    public static void drain(ServerPlayer sp) {
        EpicFightServer.setStamina100(sp, 0, REGEN_AWAIT);
        st(sp).last = 0;
    }

    /** Ticks desde o último início de esquiva, em curso ou já terminada. */
    public static int sinceDodgeStart(ServerPlayer sp) {
        return now(sp) - st(sp).dodgeStart;
    }

    public static boolean vulnerable(ServerPlayer sp) {
        return now(sp) < st(sp).vulnerableUntil;
    }

    /** Ticks desde o último início de guarda (novo toque), ou grande se não está defendendo. */
    public static int sinceGuardPress(ServerPlayer sp) {
        State s = st(sp);
        return s.guarding ? now(sp) - s.guardStart : Integer.MAX_VALUE;
    }

    /** Ticks desde o início da esquiva em curso, ou −1 se não está esquivando. */
    public static int sinceDodge(ServerPlayer sp) {
        State s = st(sp);
        return s.dodging ? now(sp) - s.dodgeStart : -1;
    }

    public static boolean guarding(ServerPlayer sp) {
        return st(sp).guarding;
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || !applies(sp)) return;
        State s = st(sp);
        int t = now(sp);
        float v = EpicFightServer.stamina100(sp);
        boolean g = EpicFightServer.guarding(sp);
        if (g && !s.guarding) s.guardStart = t;
        s.guarding = g;
        boolean d = EpicFightServer.dodging(sp);
        if (d && !s.dodging) {
            s.dodgeStart = t;
            s.dodgeBefore = s.last;
        }
        // Esquiva: no tick seguinte ao início, completa o que o Epic Fight não cobrou até 18.
        if (d && t - s.dodgeStart == 1 && s.dodgeBefore >= 0 && v >= 0) {
            float native_ = Math.max(0, s.dodgeBefore - v);
            if (native_ < DODGE) { spend(sp, DODGE - native_); v = EpicFightServer.stamina100(sp); }
        }
        s.dodging = d;
        Object anim = EpicFightServer.animation(sp);
        if (anim != s.anim) {
            if (EpicFightServer.isAttack(anim) && Arms.scripted(sp)) {
                s.unpaid = false; // gesto dirigido: o custo já foi cobrado por quem o começou
            } else if (EpicFightServer.isAttack(anim)) {
                String n = String.valueOf(anim).toLowerCase();
                int idx = n.contains("auto1") ? 0 : n.contains("auto2") ? 1 : n.contains("auto3") || n.contains("auto4") ? 2
                        : (t - s.lastAttackEnd <= COMBO_GAP ? Math.min(2, s.combo + 1) : 0);
                s.combo = idx;
                // 0.7.1 (doc 016 P1·4): sem saldo o corte não vale: nada é cobrado e o golpe não causa dano.
                float cost = com.ohm.progress.Arts.attackCost(sp, idx); // 0.9.0: por família e pelos nós aprendidos
                s.unpaid = v >= 0 && v < cost;
                if (!s.unpaid && cost > 0) spend(sp, cost);
                com.ohm.yard.Report.swing(sp);
                v = EpicFightServer.stamina100(sp);
            } else if (EpicFightServer.isAttack(s.anim)) {
                s.lastAttackEnd = t;
                s.unpaid = false;
            }
            s.anim = anim;
        }
        // Defendendo, a recuperação vem pela metade.
        if (v >= 0 && s.last >= 0 && v > s.last && g) {
            v = s.last + (v - s.last) * 0.5f;
            EpicFightServer.setStamina100(sp, v, -1);
        }
        s.last = v;
    }

    /** Custo do próximo corte do encadeamento (o cliente usa a mesma conta para negar o clique antes). */
    public static float nextCost(int lastAttackEndAgo, int combo, com.ohm.progress.Family f, boolean light) {
        return cost(f, lastAttackEndAgo <= COMBO_GAP ? Math.min(2, combo + 1) : 0, light);
    }

    /** Golpe do jogador sem vigor pago: o dano é anulado no servidor (a técnica não passa por aqui). */
    @SubscribeEvent
    public static void unpaidHit(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer sp) || event.getSource().getDirectEntity() != sp) return;
        if (com.ohm.combat.Technique.striking(sp)) return;
        // 0.8.0: a animação do Epic Fight que veste a técnica ou o apoio não fere de novo (dano duplicado).
        if (applies(sp) && Arms.scripted(sp)) { event.setCanceled(true); return; }
        State s = states.get(sp.getUUID());
        if (s != null && s.unpaid && applies(sp)) {
            event.setCanceled(true);
            if (now(sp) - s.unpaidLog > 40) { // 0.9.0: separa no log "não encostou" de "encostou sem vigor"
                s.unpaidLog = now(sp);
                OhmMod.LOGGER.info("[OHM] golpe encostou e não feriu: faltou vigor para o corte {}", s.combo + 1);
            }
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        states.remove(event.getEntity().getUUID());
    }
}
