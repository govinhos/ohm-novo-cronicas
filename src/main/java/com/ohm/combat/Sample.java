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
 * Novo estilo de golpe (0.10.11; 0.10.12 em cinco armas, {@link Style}), só na Arena ({@link Lab#sample}). O jogador decide o golpe pelo que
 * acabou de fazer: na sequência, correndo, no ar, saindo da esquiva ou do aparo; e segurar o ataque depois de um corte carrega o seguinte.
 * O cliente manda só "desceu" e "subiu" ({@code client/SampleInput}). O dano, o vigor e o contato continuam nos lugares de sempre.
 *
 * <p>As técnicas de corpo inteiro tocam o gesto antes e soltam o efeito no quadro em que o corpo o faz ({@link #body} e {@link #later}).
 * Clipes e tempos: {@code tools/anim/amostra.py} (Espada de Viagem) e {@code tools/anim/estilo.py} (as outras).</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Sample {
    /** O que todo clipe do estilo tem no nome; a carga termina em {@link #HOLD}. */
    public static final String MARK = "_novo_", HOLD = MARK + "carga";
    /** O que toda técnica do G no estilo tem no nome (tools/anim/tecnicas.py). */
    private static final String ART = "_nova_";
    private static final String SLAM = MARK + "queda";

    /**
     * Uma arma no estilo: o começo do nome dos clipes, o posto da raridade (1 incomum, 2 rara, 3 épica), quantos golpes tem a sequência e se
     * as técnicas de corpo inteiro servem a ela (feitas para lâmina numa mão). Rara para cima ganha o arremate depois da carga cheia; épica
     * ganha também o quinto golpe. Arma nova: uma linha aqui e os clipes; entrada, vigor, câmera e efeitos leem daqui.
     */
    public record Style(Arms.Profile arm, String clip, int rank, int steps, boolean body) {
        public boolean finale() { return rank >= 2; }
    }

    private static Style style(Arms.Profile arm, String clip, boolean body) {
        int rank = switch (arm.rarity()) { case COMMON -> 0; case UNCOMMON -> 1; case RARE -> 2; default -> 3; };
        return new Style(arm, clip, rank, rank >= 3 ? 5 : 4, body);
    }

    private static final List<Style> STYLES = List.of(style(Arms.SWORD, "espada_viagem", true), style(Arms.LANCE, "lanca_patrulha", false),
            style(Arms.DENTES, "dentes_vau", false), style(Arms.VIGILIA, "fio_vigilia", true), style(Arms.HORIZONTE, "horizonte_partido", true),
            // 0.10.14: o Farol, os Punhos e as grandes (tools/anim/estilo_peso.py); as de treino usam os mesmos gestos, sem os efeitos da raridade
            style(Arms.FAROL, "farol_submerso", false), style(Arms.PUNHOS, "punhos_fundidor", false), style(Arms.BATIDA_COLOSSAL, "decima_batida_colossal", false),
            style(Arms.COSTELA_COLOSSAL, "costela_acude_colossal", false), style(Arms.LUA_COLOSSAL, "lua_cobre_colossal", false),
            style(Arms.PRACTICE, "espada_viagem", true), style(Arms.ADAGAS, "dentes_vau", false), style(Arms.LAMINA, "horizonte_partido", true),
            style(Arms.MANOPLAS, "punhos_fundidor", false), style(Arms.MALHO, "decima_batida_colossal", false), style(Arms.FOICE_ALTA, "lua_cobre_colossal", false),
            style(Arms.SABRE, "sabre_veu", true)); // 0.10.38

    /** O estilo do que está nas mãos, ou null. O par precisa das duas: com outra coisa na esquerda, valem os golpes de sempre. */
    public static Style style(net.minecraft.world.entity.player.Player p) {
        Arms.Profile arm = Arms.of(p.getMainHandItem());
        if (arm != null && (arm.family() == com.ohm.progress.Family.ADAGA || arm.family() == com.ohm.progress.Family.MANOPLA) && Arms.of(p.getOffhandItem()) != arm
                && !(arm == Arms.DENTES && p.getOffhandItem().is(com.ohm.registry.OhmItems.DENTES_VAU_COPIA.get())) && !(arm == Arms.PUNHOS && p.getOffhandItem().is(com.ohm.registry.OhmItems.PUNHOS_FUNDIDOR_COPIA.get()))) return null;
        for (Style s : STYLES) if (s.arm == arm) return s;
        return null;
    }

    /** O estilo desta arma, sem olhar para as mãos. */
    static Style style(Arms.Profile arm) { for (Style s : STYLES) if (s.arm == arm) return s; return null; }

    /** Posto da raridade de quem é dono deste clipe; 0 se ele não é do estilo. */
    public static int rank(String clip) {
        if (own(clip)) for (Style s : STYLES) if (clip.startsWith(s.clip)) return s.rank;
        return 0;
    }
    /** O clipe é do estilo novo, golpe ou técnica? */
    public static boolean own(String clip) { return clip.contains(MARK) || clip.contains(ART); }

    // ------------------------------------------------------------------ G
    /** A técnica do G desta pessoa sai no estilo novo? */
    static boolean arts(ServerPlayer sp) { return Lab.sample(sp) && style(sp) != null; }

    /** O nome do corpo da técnica: o de sempre, ou o novo. Contato, custo e dano são os mesmos. */
    static String technique(ServerPlayer sp, String clip) {
        int i = clip.lastIndexOf('_');
        return arts(sp) ? clip.substring(0, i) + ART + clip.substring(i + 1) : clip;
    }

    /** Cena da técnica nova: 0 preparo, 1 contato, 2 resposta. {@code ticks}: quanto o preparo, ou a guarda, dura. */
    static void flair(ServerPlayer sp, int phase, int ticks, double reach, boolean power, net.minecraft.world.phys.Vec3 dir) {
        if (!arts(sp)) return;
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        WeaponFx.send(sp.serverLevel(), sp.position(), WeaponFx.ART, arm, com.ohm.progress.Arts.way(sp, arm.family()), sp.getId(), sp.position(), dir, phase, ticks, reach, power ? 1 : 0);
        if (phase > 0) Encore.open(sp, arm, phase, ticks, reach, dir);
    }

    /** O som da técnica nova, chamado a cada tick do preparo: cada arquivo tem o golpe um pouco depois do começo, e por isso sai antes do contato. */
    static void ring(ServerPlayer sp, Arms.Profile arm, int left) {
        String name = switch (arm.art()) { case REVERBERACAO, COMPORTA -> "g4_peso"; case ANEL_MUDO -> "g4_cobre"; case REFRACAO -> "g4_farol"; case MOLDE_PARTIDO -> "g4_punho"; case ESTOCADA -> "g4_haste"; default -> "g4_lamina"; };
        int lead = switch (name) { case "g4_farol" -> 6; case "g4_peso", "g4_cobre" -> 4; case "g4_punho" -> 2; default -> 3; };
        if (left == lead && arts(sp)) sp.serverLevel().playSound(null, sp.getX(), sp.getY() + 1, sp.getZ(), com.ohm.registry.OhmSounds.extra(name), SoundSource.PLAYERS, 1, arm.colossal() ? 0.9f : 1);
    }

    /** Um pedido espera o corpo ficar livre por tanto tempo; a sequência recomeça depois de {@link #GAP}, contado do começo do último corte. */
    private static final int BUFFER = 10, CHASE = 30, AIRTIME = 60, GAP = 28, PARRY = Clash.OPEN, DODGE = 24, FINALE = 34;
    /** Depois de um aparo, o ataque ainda apertado há tantos ticks pede a resposta pesada; ela sai com parte da carga já feita. */
    private static final int HEAVY = 5, READY = 8;
    /** Carga: o mínimo antes de soltar, quando ela está cheia e quando sai sozinha. */
    public static final int LEAST = 4, FULL = 18, MOST = 26;
    /** Queda do Firmamento: do efeito ao chão, igual à demora do golpe na tabela de {@link Powers}. */
    static final int SKY_FALL = 40;

    private record Later(int at, Arms.Profile arm, ResourceKey<Level> dim, Powers.Power power, Runnable run, Runnable lost) {}

    private static final class State {
        boolean down, front, rear, struck, bell, off, rising;
        /** Número do último corte da sequência (0: a próxima abre). */
        int combo;
        /** Quando o pulo foi pedido, e quando o combate o deu por quem jogava. */
        int leapAt = -1000, hopAt = -1000;
        /** Até quando a sequência espera por quem acabou de usar uma habilidade (0.10.23). */
        int chain = -1000;
        int wantAt = -1, askedAt = -1000, strikeAt = -100, chargeAt = -1, holdAt = -1, dodged = -1, parryAt = -1000, fullAt = -1000;
        float worth = 1, power;
        /** Onde estava no tick passado e quanto andou desde então, no chão. */
        net.minecraft.world.phys.Vec3 was;
        double pace;
        final List<Later> later = new ArrayList<>();
    }

    private static final Map<UUID, State> states = new HashMap<>();

    private Sample() {}

    private static State st(ServerPlayer sp) { return states.computeIfAbsent(sp.getUUID(), k -> new State()); }
    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }

    /** A amostra manda no ataque deste jogador agora? */
    public static boolean owns(ServerPlayer sp) {
        return Lab.sample(sp) && style(sp) != null && com.ohm.compat.Compat.epicFight() && sp.isAlive() && Field.allowed(sp) && sp.getVehicle() == null;
    }

    /** As técnicas de corpo inteiro valem com o que está na mão? */
    static boolean films(ServerPlayer sp) { return owns(sp) && style(sp).body; }

    /** O ataque desceu (bit 1) ou subiu, com Frente (bit 2), Pular (bit 4) e Trás (bit 32) apertados ou não. Bit 8: só o pulo, sem ataque. Bit 64: só Frente e Trás mudaram, com o botão ainda apertado. Bit 16: esquiva no ar, para um dos oito lados. */
    public static void key(ServerPlayer sp, int what) {
        if (SpellChain.key(sp, what)) return; // 0.10.35: cajado, grimório e lanterna
        if ((what & 16) != 0) { Aerial.dodge(sp, what & 7); return; }
        State s = st(sp);
        if ((what & 12) != 0) s.leapAt = now(sp);
        if ((what & 8) != 0) return;
        s.front = (what & 2) != 0;
        s.rear = (what & 32) != 0;
        if ((what & 64) != 0) return;
        s.down = (what & 1) != 0;
        if (s.down && Javelin.open(sp)) Javelin.call(sp); // a lança está longe: o ataque a chama
        if (s.down && s.chargeAt < 0 && (owns(sp) || NharFour.primal(sp))) { s.wantAt = now(sp); s.struck = false; }
    }

    /** O pulo foi pedido por quem joga, neste salto ou agora há pouco? */
    static boolean leapt(ServerPlayer sp) { return now(sp) - st(sp).leapAt <= AIRTIME; }

    /** Aparo confirmado: o próximo ataque é a estocada. */
    static void parried(ServerPlayer sp) { if (owns(sp)) st(sp).parryAt = now(sp); }
    /** Esta abertura já teve resposta. */
    static void answered(ServerPlayer sp) { State s = states.get(sp.getUUID()); if (s != null) s.parryAt = -1000; }

    // ------------------------------------------------------------------ andamento
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        State s = states.get(sp.getUUID());
        if (s == null) return;
        int n = now(sp);
        if (NharFour.primal(sp)) { Aerial.stop(sp); primal(sp, s, n); return; }
        if (!owns(sp)) { if (Lab.sample(sp) && sp.isAlive()) run(sp, s, n); else drop(s, l -> true); s.wantAt = s.chargeAt = -1; s.parryAt = -1000; s.down = s.struck = false; s.combo = 0; Aerial.stop(sp); return; }
        run(sp, s, n);
        Aerial.tick(sp);
        if (Arms.scripted(sp) || com.ohm.campaign.Talk.busy(sp)) { s.wantAt = s.chargeAt = -1; s.struck = false; return; }
        s.pace = s.was == null ? 0 : sp.position().subtract(s.was).horizontalDistance();
        s.was = sp.position();
        boolean off = !sp.onGround();
        if (s.off && !off && s.wantAt < 0) s.leapAt = -1000; // pousou sem atacar: aquele pulo acabou
        s.off = off;
        Coda.tick(sp, s.wantAt >= 0 || s.down || s.chargeAt >= 0, n);
        if (s.chargeAt >= 0) { charge(sp, s, n); return; }
        boolean free = n - s.strikeAt >= 5 && EpicFightServer.ready(sp);
        if (s.wantAt >= 0) {
            String entry = n - s.leapAt <= CHASE ? Juggle.entry(sp) : null;
            boolean rises = entry != null && entry.isEmpty(); // pulo e ataque pedidos, com o alvo no alto: os dois esperam o corpo ficar livre
            if (!rises && s.rising && entry != null && !off) { // a entrada se fechou durante a recuperação (0.10.24): nada de salto nem golpe no vazio, só o motivo; o pulo de quem joga continua dele
                Juggle.why(sp, entry);
                s.wantAt = s.leapAt = -1000;
            }
            s.rising = rises;
            if (s.wantAt < 0) { s.wantAt = -1; s.rising = false; }
            else if (n - s.wantAt > (rises ? CHASE : BUFFER) && Vigor.sinceDodge(sp) < 0) s.wantAt = -1;
            else if (free && rises && !off) { // o golpe anterior segurou o pulo: ele sai agora, e o ataque leva ao alvo assim que os pés deixarem o chão
                if (n - s.hopAt > 8) {
                    s.hopAt = n;
                    sp.setDeltaMovement(sp.getDeltaMovement().x, 0.42, sp.getDeltaMovement().z);
                    sp.hurtMarked = true;
                } else if (n - s.hopAt == 8) s.wantAt = -1; // teto baixo: não houve salto
            } else if (free && s.down && !off && s.wantAt >= s.parryAt && s.wantAt - s.parryAt <= PARRY) { // 0.10.25: a resposta ao aparo espera um instante para saber se é toque ou peso
                if (n - s.wantAt >= HEAVY) {
                    s.wantAt = -1;
                    if (hold(sp, s, n, READY)) Clash.decided(sp);
                }
            } else if (free && s.down && !off && !Vigor.guarding(sp) && Breach.gaping(sp) != null) { // 0.10.51: postura quebrada diante de quem segura o ataque: a carga da ruptura já nasce pela metade
                if (n - s.wantAt >= HEAVY) { s.wantAt = -1; hold(sp, s, n, READY); }
            } else if (free) { s.askedAt = s.wantAt; s.wantAt = -1; if (!Vigor.guarding(sp) || n - s.parryAt <= PARRY + HEAVY) { String step = pick(sp, s, n); if (step != null) strike(sp, s, n, step, 1); } }
            if (s.wantAt < 0) s.rising = false;
        } else if (s.down && free && !sp.onGround() && n - s.strikeAt <= 40 && Aerial.holds(sp)) strike(sp, s, n, Aerial.fall(sp), 1); // mantido durante o golpe no ar: cai com a arma
        else if (s.struck && s.down && free && n - s.strikeAt <= GAP + 6 && sp.onGround() && !Vigor.guarding(sp)) { // o botão ficou apertado durante o corte: carrega o próximo
            s.struck = false;
            hold(sp, s, n, 0);
        }
    }

    /** Começa a carga. {@code ready}: ticks dela que já contam como feitos. */
    private static boolean hold(ServerPlayer sp, State s, int n, int ready) {
        if (!EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + style(sp).clip + HOLD)) return false;
        s.holdAt = n;
        s.chargeAt = n - Math.max(ready, Breach.poise(sp));
        s.bell = false;
        Manifest.sound(sp, "madeira_tensa", 0.4f, 1.3f);
        return true;
    }

    /** Forma Primordial: a arma fica quieta e o ataque é do corpo. Segurar o botão encadeia. */
    private static void primal(ServerPlayer sp, State s, int n) {
        run(sp, s, n);
        s.chargeAt = -1;
        s.struck = false;
        s.combo = 0;
        if (Arms.scripted(sp) || com.ohm.campaign.Talk.busy(sp)) { s.wantAt = -1; return; }
        if (s.wantAt >= 0 && n - s.wantAt > BUFFER) s.wantAt = -1;
        if ((s.down || s.wantAt >= 0) && !Vigor.guarding(sp) && NharFour.strike(sp)) s.wantAt = -1;
    }

    private static void charge(ServerPlayer sp, State s, int n) {
        int held = n - s.chargeAt;
        if (n - s.holdAt > 5 && !String.valueOf(EpicFightServer.animation(sp)).contains(HOLD)) { s.chargeAt = -1; return; } // um golpe inimigo ou uma técnica desfez
        if (held >= FULL && !s.bell) {
            s.bell = true;
            int rank = style(sp).rank;
            sp.serverLevel().playSound(null, sp.getX(), sp.getY() + 1, sp.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9f, 1.5f);
            Javelin.hint(sp);
            if (rank >= 2) sp.serverLevel().playSound(null, sp.getX(), sp.getY() + 1, sp.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.8f, rank >= 3 ? 0.7f : 1);
        }
        if (held < MOST && (s.down || held < LEAST)) return;
        s.chargeAt = -1;
        float full = Math.min(1, held / (float) FULL);
        s.power = full;
        if (held >= FULL && sp.onGround() && Breach.claim(sp)) { strike(sp, s, n, "ruptura", 1.9f); return; } // 0.10.54: antes do golpe que sobe, porque quem corre até a quebra vem com Frente apertado
        boolean rise = s.front && sp.onGround() && Aerial.has(style(sp)); // Frente ao soltar: o golpe sobe e leva o alvo
        if (s.rear && !s.front && Javelin.throwing(sp, full)) { rest(s); return; } // Trás ao soltar, com uma lança: ela sai da mão (0.10.24)
        strike(sp, s, n, rise ? "lanca" : "carregado", rise ? 1 + 0.25f * full : 1.4f + 0.5f * full);
        if (rise) return;
        if (held < FULL || s.strikeAt != n) return;
        s.fullAt = n;
        sp.serverLevel().playSound(null, sp.getX(), sp.getY() + 1, sp.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.8f, 0.55f);
    }

    /** Qual golpe o momento pede; null se nenhum sai agora. */
    private static String pick(ServerPlayer sp, State s, int n) {
        int dodge = n - Vigor.sinceDodgeStart(sp);
        boolean fresh = n - s.strikeAt > GAP && n > s.chain;
        if (!sp.onGround() && !sp.isInWater()) { s.combo = 0; return Aerial.air(sp); }
        String after = Aerial.ground(sp);
        if (after != null) { s.combo = 1; return after.isEmpty() ? null : after; }
        if (n - s.fullAt <= FINALE && style(sp).finale()) { s.fullAt = -1000; s.combo = 0; return "arremate"; } // rara para cima: a carga cheia pede mais um
        if (s.askedAt - s.parryAt <= PARRY) { s.combo = 1; return "aparo"; } // conta do toque, não do instante em que o corpo ficou livre
        if (n - dodge <= (Breach.flank(sp) != null ? Breach.SIDE : DODGE) && dodge != s.dodged) { s.dodged = dodge; s.combo = 1; return "esquiva"; } // uma por esquiva
        if (sp.isSprinting() && fresh) { s.combo = 1; return "corrida"; }
        s.combo = fresh ? 1 : s.combo % style(sp).steps + 1;
        return String.valueOf(s.combo);
    }

    private static void strike(ServerPlayer sp, State s, int n, String step, float worth) {
        if (!EpicFightServer.playAnimation(sp, bridge(s, n, step), "ohm:biped/combat/" + style(sp).clip + MARK + step)) return;
        s.strikeAt = n;
        s.chain = -1000;
        if (step.equals("esquiva")) Breach.side(sp);
        else if (step.equals("ruptura") || step.equals("carregado") && s.power >= 0.99f) Breach.leap(sp);
        if (step.equals("aparo")) { Clash.lunge(sp, Arms.of(sp.getMainHandItem())); Clash.decided(sp); } // só depois que o golpe saiu mesmo
        if (style(sp).clip.equals("horizonte_partido") && !step.equals("final") && !step.equals("mergulho") && !step.equals("pouso")) Manifest.sound(sp, step.equals("5") || step.equals("ar4") ? "corte22_espera" : "corte22_linha", 0.7f, 1);
        if (!step.equals("final") && !step.equals("mergulho") && !step.equals("pouso")) switch (style(sp).clip) { // 0.10.24: a passagem própria da Lança e dos Punhos
            case "lanca_patrulha" -> Manifest.sound(sp, "haste24_ar", 0.55f, step.equals("ruptura") || step.equals("carregado") ? 0.86f : 1);
            case "dentes_vau" -> Manifest.sound(sp, "dente33_ar", 0.5f, step.equals("ruptura") || step.equals("carregado") || step.equals("4") ? 0.9f : 1);
            case "espada_viagem" -> Manifest.sound(sp, "via37_ar", 0.5f, step.equals("ruptura") || step.equals("carregado") || step.equals("4") ? 0.88f : 1);
            case "fio_vigilia" -> Manifest.sound(sp, "vela37_ar", 0.6f, step.equals("ruptura") || step.equals("carregado") || step.equals("arremate") ? 0.86f : 1);
            case "sabre_veu" -> Manifest.sound(sp, "veu38_ar", 0.55f, step.equals("ruptura") || step.equals("carregado") || step.equals("4") ? 0.88f : 1);
            case "farol_submerso" -> Manifest.sound(sp, "farol37_ar", 0.55f, step.equals("ruptura") || step.equals("carregado") || step.equals("4") ? 0.86f : 1);
            case "punhos_fundidor" -> Manifest.sound(sp, "punho24_ar", 0.6f, step.equals("ruptura") || step.equals("carregado") || step.equals("arremate") ? 0.84f : 1);
            default -> { }
        }
        if (style(sp).arm == Arms.SABRE) Veil.struck(sp, step);
        Aerial.began(sp, step);
        s.struck = !step.equals("ruptura") && !step.equals("carregado") && !step.equals("arremate") && !flies(step);
        if (step.equals("carregado") || step.equals("lanca") || step.equals("ruptura")) s.combo = 1;
        if (step.equals("ruptura") && style(sp).clip.equals("espada_viagem")) { s.combo = 3; s.chain = n + 60; } // a frase continua: o próximo toque já é o quarto golpe
        s.worth = switch (step) { case "4" -> style(sp).arm == Arms.COSTELA_COLOSSAL ? 0.8f : 1.25f; case "5" -> style(sp).arm == Arms.SABRE ? 0.55f : 1.35f; // o Sabre fere três vezes no quinto
            case "aparo" -> style(sp).clip.equals("punhos_fundidor") ? 0.95f : 1.4f; case "arremate" -> two(sp) ? 0.9f : 1.6f; case "corrida" -> 1.1f; case "ar" -> 0.75f; // 0.10.22: o Epic Fight já soma metade ao golpe de salto; a Espada Grande fere duas vezes no quarto
           
            case "ar1", "ar2", "ar3", "ar4", "ar5", "final", "mergulho", "pouso" -> aloft(sp, step); // no ar o Epic Fight já soma metade; a Foice fere duas vezes no alto
            default -> worth; };
    }

    /**
     * 0.10.20: segundos a mais de ligação, conforme a pose de onde o corpo vem. O golpe seguinte nasce da pose do anterior e não espera nada; quem corria,
     * esquivava ou já voltava à guarda ganha um tick para dobrar o corpo em vez de saltar para o preparo. O contato anda junto: é o mesmo clipe.
     */
    private static float bridge(State s, int n, String step) {
        if (flies(step) || step.equals("carregado") || step.equals("ruptura") || step.equals("arremate") || step.equals("aparo")) return 0;
        int since = n - s.strikeAt;
        return step.equals("esquiva") ? 0.04f : since > GAP ? s.pace > 0.08 ? 0.06f : 0.03f : since > 18 ? 0.03f : 0;
    }

    /** Quanto vale cada golpe do ar. Suspenso, a Foice reparte o dano por cinco acertos, a Espada Grande por três e a Marreta por dois. */
    private static float aloft(ServerPlayer sp, String step) {
        boolean scythe = style(sp).arm.art() == Arms.Art.ANEL_MUDO, slab = style(sp).arm == Arms.COSTELA_COLOSSAL, edge = style(sp).clip.equals("horizonte_partido");
        if (!Juggle.in(sp)) return step.equals("pouso") ? 1.1f : 0.8f;
        if (edge) return switch (step) { case "ar1", "ar2" -> 0.6f; case "ar3" -> 0.65f; case "ar4" -> 0.85f; case "final" -> 0.8f; default -> 1; };
        switch (style(sp).clip) { // 0.10.24: três estocadas firmes; quatro socos que crescem
            case "lanca_patrulha" -> { return switch (step) { case "ar1", "ar2" -> 0.85f; case "ar3" -> 1; case "final" -> 0.8f; default -> 1; }; }
            case "dentes_vau" -> { return switch (step) { case "ar1", "ar2", "ar3", "ar4" -> 0.5f; case "ar5" -> 0.75f; case "final" -> 0.8f; default -> 1; }; }
            case "espada_viagem" -> { return switch (step) { case "ar1", "ar2" -> 0.6f; case "ar3" -> 0.65f; case "ar4" -> 0.85f; case "final" -> 0.8f; default -> 1; }; }
            case "fio_vigilia" -> { return switch (step) { case "ar1", "ar2" -> 0.8f; case "ar3" -> 1.1f; case "final" -> 0.8f; default -> 1; }; }
            case "sabre_veu" -> { return switch (step) { case "ar1", "ar3" -> 0.6f; case "ar2" -> 0.7f; case "ar4" -> 0.85f; case "final" -> 0.8f; default -> 1; }; }
            case "farol_submerso" -> { return switch (step) { case "ar1", "ar2" -> 0.6f; case "ar3" -> 0.65f; case "ar4" -> 0.85f; case "final" -> 0.8f; default -> 1; }; }
            case "punhos_fundidor" -> { return switch (step) { case "ar1" -> 0.55f; case "ar2" -> 0.6f; case "ar3" -> 0.7f; case "ar4" -> 0.85f; case "final" -> 0.8f; default -> 1; }; }
            default -> { }
        }
        if (slab) return switch (step) { case "ar1" -> 0.7f; case "ar2" -> 0.75f; case "ar3" -> 0.9f; case "final" -> 0.6f; default -> 1; };
        return switch (step) { case "ar1" -> scythe ? 0.55f : 1; case "ar2" -> scythe ? 0.35f : 1.2f; case "ar3" -> 0.5f; case "ar4" -> 0.6f; case "ar5" -> 0.35f; case "final" -> scythe ? 0.5f : 0.7f; default -> 1; };
    }

    private static boolean flies(String step) { return step.length() == 3 && step.startsWith("ar") || step.equals("final") || step.equals("ar") || step.equals("lanca") || step.equals("mergulho") || step.equals("pouso"); }

    // ------------------------------------------------------------------ o que Aerial pergunta
    /** Golpe que o próprio combate decide: o pouso, ou a queda depois da troca de arma. */
    static void deal(ServerPlayer sp, String step) { State s = st(sp); s.combo = 0; s.wantAt = -1; strike(sp, s, now(sp), step, 1); }
    /** O golpe do estilo em curso, ou vazio. */
    static String step(ServerPlayer sp) { String a = String.valueOf(EpicFightServer.animation(sp)); int i = a.lastIndexOf(MARK); return i < 0 ? "" : tail(a.substring(i + MARK.length())); }
    private static String tail(String s) { int i = 0; while (i < s.length() && Character.isLetterOrDigit(s.charAt(i))) i++; return s.substring(0, i); }
    /** Carga com que o golpe que lança saiu, de 0 a 1: sobe mais. */
    static float power(ServerPlayer sp) { return st(sp).power; }
    /** O botão do ataque está apertado? */
    static boolean pressing(ServerPlayer sp) { return st(sp).down; }
    static int struckAt(ServerPlayer sp) { return st(sp).strikeAt; }
    static boolean spent(ServerPlayer sp, int ticks) { return now(sp) - st(sp).strikeAt >= ticks; }
    static void settle(ServerPlayer sp) { State s = st(sp); rest(s); s.fullAt = -1000; }

    /** O som do contato, pela matéria de quem bate; null fora do estilo, vazio se outra coisa já soa. Um por batida. */
    static String touch(ServerPlayer sp) {
        Style s = owns(sp) ? style(sp) : null;
        String at = s == null ? "" : step(sp);
        if (at.isEmpty()) return null;
        if (at.equals("pouso")) return ""; // o chão já fala por este golpe
        if (at.equals("ruptura") && Breach.closing(sp)) at = "arremate";
        String end = switch (at) { case "5", "arremate", "carregado", "final" -> "_fim"; case "4" -> s.clip.startsWith("lua") || s.clip.startsWith("punhos") ? "_fim" : ""; default -> ""; };
        return switch (s.clip) { case "decima_batida_colossal" -> "toque8_peso" + end; case "lua_cobre_colossal" -> "toque8_foice" + end; case "costela_acude_colossal" -> "toque21_folha" + (at.equals("4") ? "_fim" : end); case "horizonte_partido" -> "toque22_corte" + end; case "lanca_patrulha" -> "toque24_haste" + end; case "farol_submerso" -> "toque37_farol" + end; case "sabre_veu" -> "toque38_veu" + end; case "espada_viagem" -> "toque37_via" + end; case "fio_vigilia" -> "toque37_vela" + (at.equals("ar3") ? "_fim" : end); case "punhos_fundidor" -> "toque24_punho" + end; case "dentes_vau" -> "toque33_dente" + (at.equals("4") || at.equals("ar5") ? "_fim" : end); default -> "toque5_lamina"; };
    }

    /** O arremate épico fere duas vezes: cada corte vale menos. */
    private static boolean two(ServerPlayer sp) { return style(sp).rank >= 3; }

    /**
     * Quanto custa este golpe: posição na sequência (0 a 2), −1 se o clipe não é da amostra. A queda de Peso Suspenso já foi paga com
     * reserva ({@link #paid}).
     */
    static int position(String anim) {
        int i = anim.indexOf(MARK);
        if (i < 0) return -1;
        String step = anim.substring(i + MARK.length());
        return step.startsWith("2") || step.matches("ar[1-5].*") ? 1 : step.startsWith("lanca") || step.startsWith("mergulho") || step.startsWith("final") ? 2 : step.startsWith("3") || step.startsWith("4") || step.startsWith("5") || step.startsWith("arremate") || step.startsWith("carregado") || step.startsWith("ruptura") || step.startsWith("queda") ? 2 : 0;
    }
    static boolean paid(String anim) { return anim.contains(SLAM) || anim.contains(MARK + "pouso"); } // o pouso é o fim da queda, já paga

    @SubscribeEvent
    public static void worth(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer sp) || event.getSource().getDirectEntity() != sp || Technique.striking(sp) || Forms.striking()) return;
        State s = states.get(sp.getUUID());
        if (s == null || !owns(sp)) return;
        String anim = String.valueOf(EpicFightServer.animation(sp));
        if (position(anim) < 0 || anim.contains(SLAM)) return;
        String step = step(sp);
        event.setAmount(Breach.weigh(sp, event.getEntity(), step, s.power >= 0.99f, event.getAmount() * s.worth * Aerial.worth(sp, event.getEntity(), step)));
    }

    // ------------------------------------------------------------------ técnicas de corpo inteiro
    /** Toca o gesto desta técnica, se ela tem um na amostra. Devolve em quantos ticks o corpo solta o efeito, ou −1: vale o gesto de sempre. */
    static int body(ServerPlayer sp, Powers.Power power, int k, int side) {
        if (Four.on(sp, Manifest.of(sp)) && Four.clip(power, k, side) != null) { // as antigas seguem para o gesto delas, abaixo · 0.10.13: estes gestos servem a qualquer arma, porque quem faz é a mão livre
            String own = Four.clip(power, k, side);
            if (own == null || !sp.onGround() || !sp.isAlive() || sp.getVehicle() != null || Arms.scripted(sp) && !Javelin.open(sp) || Bow.active(sp) || Spells.active(sp) || !EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + own)) return -1;
            State mine = st(sp);
            int kept = now(sp) - mine.strikeAt <= GAP + 12 && !Powers.crown(power, k) ? mine.combo : 0; // a habilidade entra no meio da sequência e não a apaga
            rest(mine);
            mine.combo = kept;
            mine.chain = kept > 0 ? now(sp) + Four.wait(power, k) + Bond.WINDOW : -1000;
            return Four.wait(power, k);
        }
        if (!films(sp) || !sp.onGround() || Arms.scripted(sp)) return -1;
        String clip;
        int wait;
        switch (power) {
            case AETHR -> { if (k == 1) { clip = "peso"; wait = 8; } else if (k == AethrTrail.SKY) { clip = "firmamento"; wait = 4; } else return -1; }
            case NHAR -> { if (k != NharNova.ARMS) return -1; clip = "ossatura"; wait = 12; }
            default -> { return -1; }
        }
        if (!EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/amostra_" + clip)) return -1;
        rest(st(sp));
        return wait;
    }

    /** O corpo foi para uma técnica: pedido, carga e sequência recomeçam. */
    private static void rest(State s) {
        s.wantAt = s.chargeAt = -1;
        s.leapAt = -1000;
        s.struck = false;
        s.combo = 0;
    }

    /** Faz {@code run} daqui a {@code ticks}. Perde-se se o jogador morrer, trocar de arma, de poder ou de mundo. */
    static void later(ServerPlayer sp, int ticks, Runnable run) {
        Manifest.State m = Manifest.of(sp);
        if (m != null) st(sp).later.add(new Later(now(sp) + ticks, Arms.of(sp.getMainHandItem()), sp.level().dimension(), m.power, run, null));
    }

    /** O mesmo para uma conjuração paga que ainda não saiu (0.10.18). Se ela se perder antes disso, por qualquer motivo, corre {@code lost}, uma vez. */
    static void cast(ServerPlayer sp, int ticks, Runnable run, Runnable lost) {
        Manifest.State m = Manifest.of(sp);
        if (m == null) lost.run();
        else st(sp).later.add(new Later(now(sp) + ticks, Arms.of(sp.getMainHandItem()), sp.level().dimension(), m.power, run, lost));
    }

    private static void drop(State s, java.util.function.Predicate<Later> which) {
        if (s.later.isEmpty()) return;
        List<Later> out = new ArrayList<>();
        s.later.removeIf(l -> which.test(l) && out.add(l));
        for (Later l : out) if (l.lost != null) l.lost.run();
    }

    /** Desfaz a conjuração que o corpo ia soltar. Sons e efeitos de uma que já saiu seguem o caminho deles. */
    static void hush(ServerPlayer sp) { State s = states.get(sp.getUUID()); if (s != null) drop(s, l -> l.lost != null); }

    /** Uma conjuração já começou no corpo e ainda não saiu: a tecla repetida não vale. */
    static boolean waiting(ServerPlayer sp) {
        State s = states.get(sp.getUUID());
        if (s != null) for (Later l : s.later) if (l.lost != null) return true;
        return false;
    }

    private static void run(ServerPlayer sp, State s, int n) {
        if (s.later.isEmpty()) return;
        List<Later> due = new ArrayList<>();
        s.later.removeIf(l -> n >= l.at && due.add(l));
        Manifest.State m = Manifest.of(sp);
        for (Later l : due) if (m != null && m.power == l.power && l.arm == Arms.of(sp.getMainHandItem()) && l.dim == sp.level().dimension()) l.run.run(); else if (l.lost != null) l.lost.run();
    }

    /** Peso Suspenso, segunda ordem: a massa volta pela lâmina e o corpo inteiro cai com ela. Bate no chão mesmo sem ninguém embaixo. */
    static void slam(ServerPlayer sp) {
        if (!films(sp) || Arms.scripted(sp) || !EpicFightServer.playAnimation(sp, 0f, "ohm:biped/combat/espada_viagem" + SLAM)) return;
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
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { if (event.getEntity() instanceof ServerPlayer sp) Coda.drop(sp); State s = states.remove(event.getEntity().getUUID()); if (s != null) drop(s, l -> true); }
}
