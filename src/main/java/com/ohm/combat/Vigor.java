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
 *   <li>Esquiva custa 16 (14,4 a 17,6 conforme a carga do traje, {@code equip/Suits}). O próprio Epic Fight desconta, com o preço dado aqui ({@link #dodgePrice}):
 *       um preço só para exigir e cobrar. Se o ouvinte faltar, {@link #tick} completa a diferença, como antes.</li>
 *   <li>Guarda comum custa 22 por impacto (aplicado por quem resolve o golpe, ex.: Devorador). Sem saldo, a guarda
 *       quebra: 0,6 s de vulnerabilidade, sem travar o jogador.</li>
 *   <li>Recuperação só 0,65 s depois do último gasto (espera do próprio Epic Fight); defendendo, pela metade.</li>
 * </ul>
 * O cliente nega o clique antes da animação quando o saldo não cobre o corte (CombatIntent); aqui o saldo nunca fica
 * negativo. O corte que mesmo assim sai sem saldo fere pela metade ({@link #TIRED}, 0.9.3): golpe que encosta sempre fere.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Vigor {
    /** Custo do corte {@code idx} pelo perfil da arma (sem perfil, o da espada); {@code light} = nó Fio curto. Cliente e servidor usam a mesma conta. */
    public static float cost(Arms.Profile arm, int idx, boolean light) {
        float c = (arm == null ? Arms.SWORD : arm).costs().chain().get(idx);
        return light && idx == 0 && arm != null && arm.family() == com.ohm.progress.Family.ESPADA ? c - 3 : c;
    }

    /** Aberto por {@code ticks}: a guarda não protege, sem perder vigor (erro da Luz de Guarda). */
    static void expose(ServerPlayer sp, int ticks) { st(sp).vulnerableUntil = Math.max(st(sp).vulnerableUntil, now(sp) + ticks); }

    /** O terceiro golpe da sequência está em curso ou acabou agora. */
    static boolean finished(ServerPlayer sp) {
        State s = st(sp);
        return s.combo == 2 && (EpicFightServer.isAttack(s.anim) || now(sp) - s.lastAttackEnd <= COMBO_GAP);
    }

    /** Posição (0 a 2) do último corte no encadeamento. */
    public static int combo(ServerPlayer sp) { return st(sp).combo; }

    public static final float DODGE = 16, GUARD = 22;
    /** Parte do dano que sobra num corte sem vigor pago. Até a 0.9.2 era zero, e a arma parecia ter parado de funcionar. */
    public static final float TIRED = 0.5f;
    public static final int REGEN_AWAIT = 13, BREAK_TICKS = 12, COMBO_GAP = 16;

    private static final class State {
        Object anim;
        int unpaidLog = -100, combo, lastAttackEnd = -100, guardStart = -100, touchAt = -100, dodgeStart = -100, pivoted = -100, vulnerableUntil = -100;
        boolean guarding, dodging, unpaid;
        /** Gesto dirigido em curso: a animação que o veste já apareceu; o golpe atual é um corte do próprio jogador. */
        boolean dressed, own;
        float last = -1, dodgeBefore = -1, price, sent = -1;
        int pricedAt = -100, stuck;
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

    /**
     * Preço da esquiva (escala 100) que o Epic Fight vai exigir e descontar agora (0.10.17). Ele pedia o dele, 4 de 15 (26,7%), e só depois o OHM
     * devolvia a sobra: quem tinha entre 18 e 26 não rolava, e a espera ficava nos 30 ticks dele. Perguntar não gasta vantagem nenhuma (0.10.18).
     */
    public static float dodgePrice(ServerPlayer sp) {
        if (!applies(sp)) return -1;
        if (com.ohm.yard.Lab.vigor(sp)) return 0;
        st(sp).pricedAt = now(sp);
        return quote(sp);
    }

    /** O preço final da próxima esquiva, no chão ou no ar, já com carga, Errante e Orun. Não muda nada em ninguém: pode ser perguntado à vontade. */
    static float quote(ServerPlayer sp) { return com.ohm.yard.Lab.vigor(sp) ? 0 : com.ohm.equip.Suits.dodgeCost(sp) * OrunTrail.stride(sp); }

    /** A esquiva foi aceita e começou: as vantagens de um uso acabam aqui, uma vez. */
    static void dodged(ServerPlayer sp) { com.ohm.equip.Suits.dodged(sp); OrunTrail.strode(sp); }

    /** Só no cliente: o preço que o servidor disse por último; −1 antes do primeiro recado. */
    public static float told = -1;
    /** O preço que o cliente usa para pedir a esquiva e para a marca na barra. */
    public static float dodge(net.minecraft.world.entity.player.Player p) { return told >= 0 ? told : com.ohm.equip.Suits.dodge(com.ohm.equip.Suits.worn(p)); }

    private static void tell(ServerPlayer sp, State s, int t) {
        float q = quote(sp);
        if (Math.abs(q - s.sent) < 0.01f && t % 40 != 0) return;
        s.sent = q;
        net.minecraft.nbt.CompoundTag c = new net.minecraft.nbt.CompoundTag();
        c.putFloat("preco", q);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, new com.ohm.net.Payloads.State("esquiva", c));
    }

    /** Desconta {@code cost} (escala 100) e segura a recuperação. Retorna false se não havia saldo (fica em 0). */
    public static boolean spend(ServerPlayer sp, float cost) {
        float v = EpicFightServer.stamina100(sp);
        if (v < 0) return true; // sem leitura: não pune
        if (com.ohm.yard.Lab.vigor(sp)) { fill(sp); return true; } // isento: nem confere nem desconta
        EpicFightServer.setStamina100(sp, v - cost, com.ohm.progress.Arts.regenAwait(sp));
        com.ohm.yard.Report.vigor(sp, Math.min(v, cost));
        st(sp).last = Math.max(0, v - cost);
        if (v < cost || v - cost < 1) com.ohm.progress.Arts.exhausted(sp);
        return v >= cost;
    }

    /** Vigor livre da Arena: sempre cheio. */
    public static void fill(ServerPlayer sp) {
        float v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < 100) { EpicFightServer.setStamina100(sp, 100, -1); st(sp).last = 100; }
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

    /** Até quando, contado do começo da esquiva, o próximo ataque sai como pivô (031). */
    private static final int PIVOT = 24;

    /**
     * Primeiro ataque logo depois da esquiva, com o martelo ou a foice: o corpo já saiu da linha e o golpe nasce do passo. Vale um
     * por esquiva. Quem chama cancela o golpe comum; o custo é o do primeiro da sequência, cobrado em {@link #tick} como qualquer outro.
     */
    public static boolean pivot(ServerPlayer sp) {
        if (!applies(sp) || Arms.scripted(sp)) return false;
        State s = st(sp);
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        String own = arm == null || !arm.great() || !sp.onGround() ? null : switch (arm.art()) { case REVERBERACAO -> "decima_batida_colossal"; case ANEL_MUDO -> "lua_cobre_colossal"; default -> null; };
        if (own == null || s.pivoted == s.dodgeStart || now(sp) - s.dodgeStart > PIVOT) return false;
        if (!EpicFightServer.playAnimation(sp, 0f, "ohm:biped/combat/" + own + "_pivo")) return false;
        s.pivoted = s.dodgeStart;
        s.lastAttackEnd = -100; // o pivô abre uma sequência nova
        return true;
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

    /** A tecla de guarda desceu de verdade no cliente (0.10.27). Não ergue nada: só diz que a próxima guarda é um toque novo. */
    public static void touch(ServerPlayer sp) { st(sp).touchAt = now(sp); }

    /** Ticks desde o início da esquiva em curso, ou −1 se não está esquivando. */
    public static int sinceDodge(ServerPlayer sp) {
        int air = Aerial.dodging(sp); // 0.10.15: a esquiva no ar vale pelos mesmos quadros
        if (air >= 0) return air;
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
        if (g && !s.guarding && !Clash.held(sp, s.touchAt)) s.guardStart = t; // 0.10.25: a guarda que o gesto do aparo interrompeu volta com o mesmo toque
        s.guarding = g;
        boolean d = EpicFightServer.dodging(sp);
        if (d && !s.dodging) {
            s.dodgeStart = t;
            s.dodgeBefore = s.last;
            s.price = quote(sp);
            dodged(sp);
        }
        // Esquiva sem preço combinado: no tick seguinte ao início, completa o que o Epic Fight não cobrou.
        if (d && t - s.dodgeStart == 1 && s.dodgeBefore >= 0 && v >= 0 && s.dodgeStart - s.pricedAt > 3) {
            float native_ = Math.max(0, s.dodgeBefore - v);
            float cost = s.price; // a cotação do começo, antes de as vantagens acabarem
            if (native_ < cost) spend(sp, cost - native_); else if (native_ > cost) restore(sp, native_ - cost);
            v = EpicFightServer.stamina100(sp);
        }
        s.dodging = d;
        Object anim = EpicFightServer.animation(sp);
        boolean scripted = Arms.scripted(sp);
        // Cada ação do Epic Fight reinicia a espera em 30 ticks. Acabada a ação vale a do OHM, parado ou andando em qualquer direção (0.10.17).
        if (v >= 0 && v < 100 && !d && !scripted && t >= s.vulnerableUntil && !EpicFightServer.isAttack(anim) && !Juggle.in(sp)) {
            int await = EpicFightServer.awaitAtMost(sp, com.ohm.progress.Arts.regenAwait(sp));
            // 0.10.18: com o atributo de recuperação dele um pouco abaixo de 1, o Epic Fight pede uma espera negativa e nunca repõe. Acabada a
            // espera e sem nada voltar por cinco ticks, o OHM repõe; no tick em que o dele voltar a andar, este para. Nunca os dois.
            s.stuck = await == 0 && !g && !sp.isSprinting() && v <= s.last + 1e-3f ? s.stuck + 1 : 0;
            if (s.stuck > 5) { restore(sp, 1.2f); v = EpicFightServer.stamina100(sp); }
        } else s.stuck = 0;
        tell(sp, s, t);
        if (!scripted) s.dressed = false;
        else if (!s.dressed) s.own = false; // o gesto acabou de começar: vale a regra dele
        if (scripted && !s.dressed && EpicFightServer.gesture(anim)) { s.dressed = true; s.own = false; } // 0.10.0: corpo próprio do G, que não é um ataque do Epic Fight
        if (anim != s.anim) {
            if (EpicFightServer.isAttack(anim) && scripted && !s.dressed) {
                s.dressed = true;
                s.unpaid = false; // gesto dirigido: o custo já foi cobrado por quem o começou
            } else if (EpicFightServer.isAttack(anim)) {
                s.own = true; // também na recuperação de um gesto: é corte novo, cobra e fere
                String n = String.valueOf(anim).toLowerCase();
                Arms.Profile arm = Arms.of(sp.getMainHandItem());
                int own = Sample.position(n), at = own >= 0 ? own : arm == null ? -1 : arm.costs().position(n); // 0.9.8: golpes sem número no nome
                int idx = at >= 0 ? at : n.contains("auto1") ? 0 : n.contains("auto2") ? 1 : n.contains("auto3") || n.contains("auto4") ? 2
                        : (t - s.lastAttackEnd <= COMBO_GAP ? Math.min(2, s.combo + 1) : 0);
                s.combo = idx;
                // Sem saldo nada é cobrado e o corte fere pela metade (0.9.3; antes não feria).
                float air = Juggle.price(sp, n), cost = Sample.paid(n) ? 0 : air >= 0 ? air : com.ohm.progress.Arts.attackCost(sp, idx); // 0.9.0: por família e pelos nós aprendidos
                if (Spells.wields(arm) && v >= 0 && s.last > v) { restore(sp, s.last - v); v = s.last; } // 0.10.3: magia não cansa o corpo, nem pelo Epic Fight
                float more = com.ohm.equip.Fittings.begin(sp, idx, n);
                if (cost > 0) cost += more; // a réplica continua de graça
                s.unpaid = v >= 0 && v < cost;
                if (!s.unpaid && cost > 0) spend(sp, cost);
                if (arm != null && arm.great() && arm.art() == Arms.Art.REVERBERACAO) sp.serverLevel().playSound(null, sp.getX(), sp.getY(), sp.getZ(), com.ohm.registry.OhmSounds.extra("madeira_tensa"), net.minecraft.sounds.SoundSource.PLAYERS, 0.5f, 1.1f);
                if (EpicFightServer.ours(anim)) WeaponFx.swing(sp, arm, 0, arm != null && arm.charges() ? Technique.charges(sp) : 0);
                Spells.swing(sp, anim, idx); // catalisador: o feitiço sai no contato deste golpe
                com.ohm.yard.Report.swing(sp);
                v = EpicFightServer.stamina100(sp);
            } else if (EpicFightServer.isAttack(s.anim)) {
                s.lastAttackEnd = t;
                s.unpaid = false;
            }
            s.anim = anim;
        }
        // Suspenso numa sequência, o vigor não volta: ele recomeça na saída (0.10.16).
        if (v >= 0 && s.last >= 0 && v > s.last && Juggle.in(sp)) { v = s.last; EpicFightServer.setStamina100(sp, v, com.ohm.progress.Arts.regenAwait(sp)); }
        // Defendendo, a recuperação vem pela metade.
        if (v >= 0 && s.last >= 0 && v > s.last && g) {
            v = s.last + (v - s.last) * 0.5f;
            EpicFightServer.setStamina100(sp, v, -1);
        }
        s.last = v;
    }

    /** Custo do próximo corte do encadeamento (o cliente usa a mesma conta para negar o clique antes). */
    public static float nextCost(int lastAttackEndAgo, int combo, Arms.Profile arm, boolean light) {
        return cost(arm, lastAttackEndAgo <= COMBO_GAP ? Math.min(2, combo + 1) : 0, light);
    }

    /** A animação do Epic Fight só veste um gesto do OHM: ela não é um golpe e não fere. */
    static boolean dressing(ServerPlayer sp) {
        State s = states.get(sp.getUUID());
        return Spells.mute(sp) || applies(sp) && Arms.scripted(sp) && (s == null || !s.own);
    }
    /** Quanto vale o corte em curso: inteiro, ou a parte de quem não tinha vigor para ele. */
    static float worth(ServerPlayer sp) {
        State s = states.get(sp.getUUID());
        return s != null && s.unpaid && applies(sp) ? TIRED : 1;
    }

    /** Golpe do jogador sem vigor pago: fere pela metade (a técnica não passa por aqui). */
    @SubscribeEvent
    public static void unpaidHit(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer sp) || event.getSource().getDirectEntity() != sp) return;
        if (com.ohm.combat.Technique.striking(sp)) return;
        if (Spells.mute(sp)) { event.setCanceled(true); return; }
        // 0.8.0: a animação do Epic Fight que veste a técnica ou o apoio não fere de novo (dano duplicado).
        State s = states.get(sp.getUUID());
        if (applies(sp) && Arms.scripted(sp) && (s == null || !s.own)) { event.setCanceled(true); return; }
        if (s != null && s.unpaid && applies(sp)) {
            event.setAmount(event.getAmount() * TIRED);
            if (now(sp) - s.unpaidLog > 100) {
                s.unpaidLog = now(sp);
                com.ohm.campaign.Journey.say(sp, 1, "", "ohm.dica.corte.cansado");
                Arms.Profile arm = Arms.of(sp.getMainHandItem());
                OhmMod.LOGGER.info("[OHM] corte {} sem vigor ({}): metade do dano", s.combo + 1, arm == null ? "sem perfil" : arm.id());
            }
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        states.remove(event.getEntity().getUUID());
    }
}
