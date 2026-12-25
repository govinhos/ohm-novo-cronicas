package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.compat.EpicFightServer;
import com.ohm.yard.Lab;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Amostra da reforma do combate (0.10.11), só na Arena e só com a Espada de Viagem ({@link Lab#sample}). O jogador decide o golpe pelo que
 * acabou de fazer: na sequência, correndo, no ar, saindo da esquiva ou do aparo; e segurar o ataque depois de um corte carrega o seguinte.
 * O cliente manda só "desceu" e "subiu" ({@code client/SampleInput}). O dano, o vigor e o contato continuam nos lugares de sempre.
 *
 * <p>As técnicas de corpo inteiro tocam o gesto antes e soltam o efeito no quadro em que o corpo o faz ({@link #body} e {@link #later}).
 * Clipes e tempos: {@code tools/anim/amostra.py}.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Sample {
    private static final String CLIP = "espada_viagem_novo_", HOLD = CLIP + "carga", SLAM = CLIP + "queda";
    /** Um pedido espera o corpo ficar livre por tanto tempo; a sequência recomeça depois de {@link #GAP}, contado do começo do último corte. */
    private static final int BUFFER = 10, GAP = 28, PARRY = 20, DODGE = 24;
    /** Carga: o mínimo antes de soltar, quando ela está cheia e quando sai sozinha. */
    private static final int LEAST = 4, FULL = 18, MOST = 26;
    /** Queda do Firmamento: do efeito ao chão, igual à demora do golpe na tabela de {@link Powers}. */
    static final int SKY_FALL = 40;

    private record Later(int at, Arms.Profile arm, ResourceKey<Level> dim, Powers.Power power, Runnable run) {}

    private static final class State {
        boolean down, struck, bell;
        /** Número do último corte da sequência (0: a próxima abre). */
        int combo;
        int wantAt = -1, strikeAt = -100, chargeAt = -1, dodged = -1, parryAt = -1000;
        float worth = 1;
        final List<Later> later = new ArrayList<>();
    }

    private static final Map<UUID, State> states = new HashMap<>();

    private Sample() {}

    private static State st(ServerPlayer sp) { return states.computeIfAbsent(sp.getUUID(), k -> new State()); }
    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }

    /** A amostra manda no ataque deste jogador agora? */
    public static boolean owns(ServerPlayer sp) {
        return Lab.sample(sp) && Arms.of(sp.getMainHandItem()) == Arms.SWORD && com.ohm.compat.Compat.epicFight() && sp.isAlive() && Field.allowed(sp) && sp.getVehicle() == null;
    }

    /** O ataque desceu (1) ou subiu (0). */
    public static void key(ServerPlayer sp, int what) {
        State s = st(sp);
        s.down = what == 1;
        if (s.down && s.chargeAt < 0 && owns(sp)) { s.wantAt = now(sp); s.struck = false; }
    }

    /** Aparo confirmado: o próximo ataque é a estocada. */
    static void parried(ServerPlayer sp) { if (owns(sp)) st(sp).parryAt = now(sp); }

    // ------------------------------------------------------------------ andamento
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        State s = states.get(sp.getUUID());
        if (s == null) return;
        int n = now(sp);
        if (!owns(sp)) { s.later.clear(); s.wantAt = s.chargeAt = -1; s.down = s.struck = false; s.combo = 0; return; }
        run(sp, s, n);
        if (Arms.scripted(sp) || com.ohm.campaign.Talk.busy(sp)) { s.wantAt = s.chargeAt = -1; s.struck = false; return; }
        if (s.chargeAt >= 0) { charge(sp, s, n); return; }
        boolean free = n - s.strikeAt >= 5 && EpicFightServer.ready(sp);
        if (s.wantAt >= 0) {
            if (n - s.wantAt > BUFFER && Vigor.sinceDodge(sp) < 0) s.wantAt = -1;
            else if (free) { s.wantAt = -1; if (!Vigor.guarding(sp) || n - s.parryAt <= PARRY) strike(sp, s, n, pick(sp, s, n), 1); }
        } else if (s.struck && s.down && free && n - s.strikeAt <= GAP + 6 && sp.onGround() && !Vigor.guarding(sp)) { // o botão ficou apertado durante o corte: carrega o próximo
            s.struck = false;
            if (EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + HOLD)) { s.chargeAt = n; s.bell = false; Manifest.sound(sp, "madeira_tensa", 0.4f, 1.3f); }
        }
    }

    private static void charge(ServerPlayer sp, State s, int n) {
        int held = n - s.chargeAt;
        if (held > 5 && !String.valueOf(EpicFightServer.animation(sp)).contains(HOLD)) { s.chargeAt = -1; return; } // um golpe inimigo ou uma técnica desfez
        if (held >= FULL && !s.bell) {
            s.bell = true;
            sp.serverLevel().playSound(null, sp.getX(), sp.getY() + 1, sp.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9f, 1.5f);
        }
        if (held < MOST && (s.down || held < LEAST)) return;
        s.chargeAt = -1;
        strike(sp, s, n, "carregado", 1.4f + 0.5f * Math.min(1, held / (float) FULL));
    }

    /** Qual golpe o momento pede. */
    private static String pick(ServerPlayer sp, State s, int n) {
        int dodge = n - Vigor.sinceDodgeStart(sp);
        boolean fresh = n - s.strikeAt > GAP;
        if (!sp.onGround() && !sp.isInWater()) { s.combo = 0; return "ar"; }
        if (n - s.parryAt <= PARRY) { s.parryAt = -1000; s.combo = 1; return "aparo"; }
        if (n - dodge <= DODGE && dodge != s.dodged) { s.dodged = dodge; s.combo = 1; return "esquiva"; } // uma por esquiva
        if (sp.isSprinting() && fresh) { s.combo = 1; return "corrida"; }
        s.combo = fresh ? 1 : s.combo % 4 + 1;
        return String.valueOf(s.combo);
    }

    private static void strike(ServerPlayer sp, State s, int n, String step, float worth) {
        if (!EpicFightServer.playAnimation(sp, 0f, "ohm:biped/combat/" + CLIP + step)) return;
        s.strikeAt = n;
        s.struck = !step.equals("ar") && !step.equals("carregado");
        if (step.equals("carregado")) s.combo = 1;
        s.worth = switch (step) { case "4" -> 1.25f; case "aparo" -> 1.4f; case "ar", "corrida" -> 1.1f; default -> worth; };
    }

    /**
     * Quanto custa este golpe: posição na sequência (0 a 2), −1 se o clipe não é da amostra. A queda de Peso Suspenso já foi paga com
     * reserva ({@link #paid}).
     */
    static int position(String anim) {
        int i = anim.indexOf(CLIP);
        if (i < 0) return -1;
        String step = anim.substring(i + CLIP.length());
        return step.startsWith("2") ? 1 : step.startsWith("3") || step.startsWith("4") || step.startsWith("carregado") || step.startsWith("queda") ? 2 : 0;
    }
    static boolean paid(String anim) { return anim.contains(SLAM); }

    @SubscribeEvent
    public static void worth(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer sp) || event.getSource().getDirectEntity() != sp || Technique.striking(sp) || Forms.striking()) return;
        State s = states.get(sp.getUUID());
        if (s == null || s.worth == 1 || !owns(sp)) return;
        String anim = String.valueOf(EpicFightServer.animation(sp));
        if (position(anim) >= 0 && !paid(anim)) event.setAmount(event.getAmount() * s.worth);
    }

    // ------------------------------------------------------------------ técnicas de corpo inteiro
    /** Toca o gesto desta técnica, se ela tem um na amostra. Devolve em quantos ticks o corpo solta o efeito, ou −1: vale o gesto de sempre. */
    static int body(ServerPlayer sp, Powers.Power power, int k) {
        if (!owns(sp) || !sp.onGround() || Arms.scripted(sp)) return -1;
        String clip;
        int wait;
        switch (power) {
            case AETHR -> { if (k == 1) { clip = "peso"; wait = 8; } else if (k == AethrTrail.SKY) { clip = "firmamento"; wait = 4; } else return -1; }
            case ORUN -> { if (k != OrunNova.ICE) return -1; clip = "gelo"; wait = 7; }
            case NHAR -> { if (k != NharNova.ARMS) return -1; clip = "ossatura"; wait = 12; }
            default -> { return -1; }
        }
        if (!EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/amostra_" + clip)) return -1;
        State s = st(sp);
        s.wantAt = s.chargeAt = -1;
        s.struck = false;
        s.combo = 0;
        return wait;
    }

    /** Faz {@code run} daqui a {@code ticks}. Perde-se se o jogador morrer, trocar de arma, de poder ou de mundo. */
    static void later(ServerPlayer sp, int ticks, Runnable run) {
        Manifest.State m = Manifest.of(sp);
        if (m != null) st(sp).later.add(new Later(now(sp) + ticks, Arms.of(sp.getMainHandItem()), sp.level().dimension(), m.power, run));
    }

    /** Uma técnica já começou no corpo e ainda não saiu: a tecla repetida não vale. */
    static boolean waiting(ServerPlayer sp) { State s = states.get(sp.getUUID()); return s != null && !s.later.isEmpty(); }

    private static void run(ServerPlayer sp, State s, int n) {
        if (s.later.isEmpty()) return;
        List<Later> due = new ArrayList<>();
        s.later.removeIf(l -> n >= l.at && due.add(l));
        Manifest.State m = Manifest.of(sp);
        for (Later l : due) if (m != null && m.power == l.power && l.arm == Arms.of(sp.getMainHandItem()) && l.dim == sp.level().dimension()) l.run.run();
    }

    /** Peso Suspenso, segunda ordem: a massa volta pela lâmina e o corpo inteiro cai com ela. Bate no chão mesmo sem ninguém embaixo. */
    static void slam(ServerPlayer sp) {
        if (!owns(sp) || Arms.scripted(sp) || !EpicFightServer.playAnimation(sp, 0f, "ohm:biped/combat/" + SLAM)) return;
        State s = st(sp);
        s.wantAt = s.chargeAt = -1;
        s.struck = false;
        s.strikeAt = now(sp);
        later(sp, 5, () -> {
            if (sp.onGround()) return;
            sp.setDeltaMovement(sp.getDeltaMovement().x * 0.3, -1.2, sp.getDeltaMovement().z * 0.3);
            sp.hurtMarked = true;
            sp.fallDistance = 0;
        });
        later(sp, 8, () -> Aethr.slam(sp));
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { states.remove(event.getEntity().getUUID()); }
}
