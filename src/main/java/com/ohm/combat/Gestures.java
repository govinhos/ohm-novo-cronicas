package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.compat.EpicFightServer;
import com.ohm.entity.Devorador;
import com.ohm.entity.Survivor;
import com.ohm.net.Payloads;
import com.ohm.progress.Arts;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/**
 * 0.10.0: a técnica (G) de cada arma aprovada. Tocar o G é o gesto do corpo e custa vigor. Segurar gasta também
 * {@link Energy#CHANNEL} de Energia e a inscrição da arma dá outra forma ao mesmo gesto: a do intervalo, do eco, da água...
 * É poder da arma, não a manifestação pessoal do viajante, que só chega em Elar (Q06).
 *
 * <p>O corpo é uma animação própria (tools/anim/golpes.py, assets/ohm/animmodels/animations/biped/skill) que não fere por si.
 * Quem fere é esta classe, no tick do contato da animação ({@link Move}). Técnica nova: um valor em {@link Arms.Art}, um
 * {@link Move} aqui, um ramo em {@link #act} e o gesto no gerador.</p>
 *
 * <p>O que fica no chão depois do gesto (eco, faixa, anel) passa por {@link #later}: some quando o jogador morre, sai da
 * sala ou do mundo, e sempre se anuncia no lugar exato em que vai pegar.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Gestures {
    /**
     * @param clip corpo do gesto
     * @param hit  tick do contato: (ligação + contato no gerador) × 20
     * @param free tick em que o jogador volta a mandar no corpo
     */
    private record Move(String clip, int hit, int free, int color) {
        DustParticleOptions dust(float size) { return new DustParticleOptions(new Vector3f((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f), size); }
    }

    /** Marfim, âmbar terroso e violeta: azul, vermelho e âmbar vivo são dos sinais do inimigo ({@code Telegraph}). */
    private static final Map<Arms.Art, Move> MOVES = Map.of(
            Arms.Art.MERGULHO, new Move("dentes_vau_g", 4, 14, 0xE8E0C8),
            Arms.Art.REVERBERACAO, new Move("decima_batida_g", 12, 25, 0xB89A78),
            Arms.Art.REFRACAO, new Move("farol_submerso_g", 7, 17, 0xF0E6BE),
            Arms.Art.OUTRA_MARGEM, new Move("horizonte_partido_g", 6, 16, 0xC496F0),
            Arms.Art.LUZ_DE_GUARDA, new Move("fio_vigilia_g", 3, 16, 0xFFF0CC),
            Arms.Art.COMPORTA, new Move("costela_acude_g", 10, 18, 0xDCD0B2),
            Arms.Art.ANEL_MUDO, new Move("lua_cobre_g", 7, 20, 0xC08468),
            Arms.Art.MOLDE_PARTIDO, new Move("punhos_fundidor_g", 8, 14, 0xD8A070));

    /** Colossais: o gesto da original com outro tempo (tools/anim/colossais.py). */
    private static final Map<String, Move> COLOSSI = Map.of(
            "decima_batida_colossal", new Move("decima_batida_colossal_g", 14, 22, 0xB89A78),
            "costela_acude_colossal", new Move("costela_acude_colossal_g", 12, 22, 0xDCD0B2),
            "lua_cobre_colossal", new Move("lua_cobre_colossal_g", 8, 17, 0xC08468),
            "malho_treino", new Move("decima_batida_colossal_g", 14, 22, 0xB89A78),
            "foice_alta_treino", new Move("lua_cobre_colossal_g", 8, 17, 0xC08468));

    /** Contato e volta do corpo da técnica, em ticks: a barra de tempo do diagrama lê daqui. */
    public static int[] times(Arms.Profile arm) { Move m = move(arm); return new int[] {m.hit, m.free}; }
    /** Esta arma tem o contato da técnica decidido aqui? */
    public static boolean timed(Arms.Profile arm) { return move(arm) != null; }

    private static Move move(Arms.Profile arm) { Move m = COLOSSI.get(arm.id()); return m != null ? m : MOVES.get(arm.art()); }

    /** Luz de guarda: último tick em que a lâmina apara, com e sem Energia, e o tick do contato da resposta. */
    private static final int GUARD = 6, LIGHT = 54, ANSWER = 5, ANSWER_END = 10;
    /** Eco da batida e volta da onda, contados do contato. */
    private static final int ECHO = Numbers.ECHO, SWEEP = 4;

    private static final class Run {
        final Arms.Profile arm;
        final Move move;
        final boolean power;
        final int start;
        final ResourceKey<Level> dim;
        /** Lugar e direção do começo: o corpo não vira durante o gesto, então o golpe também não. */
        final Vec3 from, dir;
        final Set<Integer> struck = new HashSet<>();
        /** Mergulho: 1 pela direita, −1 pela esquerda. Molde Partido: veio logo depois do terceiro golpe. */
        int side = 1;
        boolean chained;
        /** Direção travada no disparo (Refração) e o lugar do primeiro arco (Outra Margem). */
        Vec3 aim, at;
        int answer = -1;
        /** Ramo da maestria da família (0, 1 ou 2) e o aperfeiçoamento dela: progress/Node, linhas da bifurcação. */
        final int way;
        final boolean fine;

        Run(ServerPlayer sp, Arms.Profile arm, Move move, boolean power) {
            this.arm = arm;
            this.move = move;
            this.power = power;
            way = Arts.way(sp, arm.family());
            fine = Arts.refined(sp, arm.family());
            start = now(sp);
            dim = sp.level().dimension();
            from = sp.position();
            Vec3 look = Vec3.directionFromRotation(0, sp.getYRot());
            dir = new Vec3(look.x, 0, look.z).normalize();
        }

        Vec3 right() { return new Vec3(-dir.z, 0, dir.x); }
        boolean guard() { return arm.art() == Arms.Art.LUZ_DE_GUARDA; }
        /** Impacto concentrado cobra na volta do corpo. */
        int free() { return move.free + (arm.art() == Arms.Art.REVERBERACAO && way == 2 ? Numbers.SLAM_REST : 0); }
        int last() { return answer >= 0 ? answer + ANSWER_END : guard() && power ? LIGHT : free(); }
        double shore() { return Numbers.SHORE[way]; }
        int back() { return Numbers.SHORE_BACK[way]; }
        double band() { return Numbers.BAND[way]; }
        double side() { return Numbers.BAND_SIDE[way]; }
        double sweep() { return Numbers.RING[way] + (arm.colossal() ? 0.5 : 0); }
        /** O corpo ainda é do gesto (a luz com Energia dura mais que ele). */
        boolean holds(int t) { return answer >= 0 ? t <= answer + ANSWER_END : t <= free(); }
    }

    private record Later(UUID owner, ResourceKey<Level> dim, int at, BiConsumer<ServerPlayer, ServerLevel> act) {}

    private static final Map<UUID, Run> runs = new HashMap<>();
    private static final Map<UUID, Integer> readyAt = new HashMap<>();
    private static final List<Later> waiting = new ArrayList<>();

    private Gestures() {}

    /** Esquece a recarga ({@link Fresh}). Verdadeiro se havia alguma guardada. */
    static boolean fresh(ServerPlayer sp) { return readyAt.remove(sp.getUUID()) != null; }

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }

    static boolean active(ServerPlayer sp) {
        Run r = runs.get(sp.getUUID());
        return r != null && r.holds(now(sp) - r.start);
    }

    // ------------------------------------------------------------------ começo
    static void use(ServerPlayer sp, Arms.Profile arm, boolean channel, int side) {
        Move m = move(arm);
        if (m == null || com.ohm.campaign.Talk.busy(sp) || Arms.scripted(sp)) return;
        if (now(sp) < readyAt.getOrDefault(sp.getUUID(), 0)) return;
        float v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < arm.costs().art()) { Journey.say(sp, 1, "", "ohm.dica.sem_vigor"); return; } // recusado: nada é gasto
        channel &= arm.power() != null; // arma de treino: segurar é o mesmo que tocar
        boolean power = channel && Energy.spend(sp, Energy.CHANNEL);
        if (channel && !power) Journey.say(sp, 1, "", "ohm.dica.sem_energia.gesto"); // sai a técnica do corpo, avisada
        boolean chained = Vigor.finished(sp); // antes de a animação do G encerrar o terceiro golpe
        Vigor.spend(sp, arm.costs().art());
        readyAt.put(sp.getUUID(), now(sp) + arm.costs().cool());
        Run r = new Run(sp, arm, m, power);
        r.side = side < 0 ? -1 : 1;
        r.chained = chained;
        runs.put(sp.getUUID(), r);
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine("espera:" + arm.costs().cool()));
        EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + Sample.technique(sp, m.clip) + (r.side < 0 && arm.art() == Arms.Art.MERGULHO ? "_esq" : ""), "SWORD_AUTO3");
        sound(sp.serverLevel(), sp.position(), SoundEvents.ARMOR_EQUIP_IRON.value(), 0.8f, 0.9f);
        WeaponFx.swing(sp, arm, power ? 3 : 1, r.side);
        Sample.flair(sp, 0, m.hit, reach(sp, r), power, r.dir);
        if (arm.art() == Arms.Art.COMPORTA && sp.onGround()) sound(sp.serverLevel(), sp.position(), OhmSounds.extra("laje_arrasto"), 0.8f, 1f); // no ar não há piso para arrastar
        if (power) sound(sp.serverLevel(), sp.position(), OhmSounds.RESONANCE_CHARGE.get(), 0.9f, 0.8f);
    }

    /** Esta arma tem um gesto que se pode mostrar parado, sem ferir. */
    public static boolean shows(Arms.Profile arm) { return arm != null; }

    /** Movimento da técnica, em assets/ohm/animmodels/animations/biped/skill. */
    public static String clip(Arms.Profile arm) {
        Move m = move(arm);
        if (m != null) return m.clip;
        return switch (arm.art()) { case RESSONANCIA -> "espada_viagem_g"; case ESTOCADA -> "lanca_patrulha_g"; case CONTRAGOLPE -> "espada_treino_g"; default -> arm.id() + "_g"; };
    }

    /** Só o corpo da técnica (tela de caminhos): nada é gasto, e a animação de técnica não fere por si. */
    public static void show(ServerPlayer sp, Arms.Profile arm) {
        if (shows(arm) && !Arms.scripted(sp)) EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + (Arms.of(sp.getMainHandItem()) == arm ? Sample.technique(sp, clip(arm)) : clip(arm)));
    }

    /** Lado do mergulho em curso (1 direita, −1 esquerda). */
    static int flank(ServerPlayer sp) { Run r = runs.get(sp.getUUID()); return r == null ? 1 : r.side; }

    /** O corpo passa ao segundo tempo ({@link Encore}): o gesto acaba e a guarda se apaga, mas o eco e a faixa no chão continuam. */
    static void rest(ServerPlayer sp) { if (runs.remove(sp.getUUID()) != null) WeaponFx.end(sp.serverLevel(), sp.position(), GUARD_MARK - sp.getId()); }

    /** Encerra o gesto e apaga o que ele deixou (fim do exercício, troca pela Arena, saída da sala). */
    public static void cancel(ServerPlayer sp) {
        Encore.cancel(sp);
        runs.remove(sp.getUUID());
        waiting.removeIf(l -> l.owner.equals(sp.getUUID()));
        WeaponFx.end(sp.serverLevel(), sp.position(), GUARD_MARK - sp.getId());
    }

    /** Um desenho de guarda por pessoa: o número dele sai daqui para baixo. */
    public static final int GUARD_MARK = -100_000_000;

    /** A forma desta técnica no cliente, com o ramo dela. */
    private static int show(ServerLevel lvl, Vec3 at, int kind, Run r, Object... data) { return WeaponFx.send(lvl, at, kind, r.arm, r.way, data); }

    private static void later(ServerPlayer sp, int ticks, BiConsumer<ServerPlayer, ServerLevel> act) {
        waiting.add(new Later(sp.getUUID(), sp.level().dimension(), now(sp) + ticks, act));
    }

    // ------------------------------------------------------------------ andamento
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (runs.isEmpty() && waiting.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp)) return;
        int now = now(sp);
        Run r = runs.get(sp.getUUID());
        if (r != null) {
            int t = now - r.start;
            if (t > r.last() || !sp.isAlive() || sp.level().dimension() != r.dim || !r.arm.is(sp.getMainHandItem()) || com.ohm.campaign.Talk.busy(sp)) runs.remove(sp.getUUID());
            else {
                if (r.power && t < r.move.hit) charge(sp, r, t);
                act(sp, sp.serverLevel(), r, t);
                flair(sp, r, t);
            }
        }
        if (waiting.isEmpty()) return;
        List<Later> due = new ArrayList<>(); // fora da lista antes de agir: um eco pode marcar o próximo
        for (Iterator<Later> it = waiting.iterator(); it.hasNext(); ) {
            Later l = it.next();
            if (!l.owner.equals(sp.getUUID())) continue;
            if (!sp.isAlive() || sp.level().dimension() != l.dim) it.remove();
            else if (l.at <= now) { it.remove(); due.add(l); }
        }
        for (Later l : due) l.act.accept(sp, sp.serverLevel());
    }

    /** Som e cena do estilo novo ({@link Sample#flair}): no contato, e na Vigília também na resposta. */
    private static void flair(ServerPlayer sp, Run r, int t) {
        if (r.answer >= 0) {
            Sample.ring(sp, r.arm, r.answer + ANSWER - t);
            if (t == r.answer + ANSWER) Sample.flair(sp, 2, 0, reach(sp, r), r.power, Vec3.directionFromRotation(0, sp.getYRot()));
            return;
        }
        if (!r.guard()) Sample.ring(sp, r.arm, r.move.hit - t);
        if (t == r.move.hit + (r.arm.art() == Arms.Art.MERGULHO ? 3 : 0)) Sample.flair(sp, 1, r.guard() ? (r.power ? LIGHT : GUARD) - r.move.hit : 0, reach(sp, r), r.power, r.dir); // o mergulho se mostra na saída, onde as lâminas se cruzam
    }

    /** Até onde a técnica fere, para a cena nova não prometer mais. */
    private static double reach(ServerPlayer sp, Run r) {
        return switch (r.arm.art()) {
            case REVERBERACAO -> Numbers.SLAM[r.way];
            case REFRACAO -> { Vec3 a = eyes(sp); yield a.distanceTo(stop(sp, sp.serverLevel(), a, a.add((r.aim == null ? r.dir : r.aim).scale(TIP + EXTRA)))); }
            case OUTRA_MARGEM -> r.shore() - 0.2;
            case LUZ_DE_GUARDA -> r.power ? 4.8 : 3.4;
            case COMPORTA -> r.band();
            case ANEL_MUDO -> r.sweep();
            case MOLDE_PARTIDO -> Numbers.PRESS[r.way];
            default -> 1.9;
        };
    }

    /** Preparo com Energia: a luz da arma sobe pela mão, para a forma ser lida antes do contato. */
    private static void charge(ServerPlayer sp, Run r, int t) {
        Vec3 hand = sp.position().add(0, 1.1, 0).add(r.right().scale(0.4)).add(r.dir.scale(0.3));
        double up = 1.2 * t / r.move.hit;
        for (int i = 0; i < 3; i++) put(sp.serverLevel(), r.move.dust(0.9f), hand.add(0, up * i / 3, 0), 1, 0.06);
    }

    private static void act(ServerPlayer sp, ServerLevel lvl, Run r, int t) {
        int hit = r.move.hit;
        switch (r.arm.art()) {
            case MERGULHO -> {
                if (t >= hit && t <= hit + 3) dive(sp, lvl, r);
                if (t == hit + 3) show(lvl, sp.position(), WeaponFx.CROSS, r, sp.position().add(0, 0.8, 0), r.dir);
                if (t == hit + 4 && r.power) interval(sp, r, sp.position());
                if (t == r.move.free && r.way > 0) leave(sp, r);
            }
            case REVERBERACAO -> {
                if (r.arm.great() && t == 1) sound(lvl, sp.position(), OhmSounds.extra("madeira_tensa"), 0.8f, 1f); // a mão fecha no cabo e a madeira range
                if (r.arm.great() && t == hit - 4) sound(lvl, sp.position(), OhmSounds.extra("marreta_queda"), 0.9f, 1f);
                if (t == hit) slam(sp, lvl, r);
            }
            case REFRACAO -> refract(sp, lvl, r, t - hit);
            case OUTRA_MARGEM -> {
                if (t == hit) { r.at = sp.position(); shore(sp, lvl, r); }
            }
            case LUZ_DE_GUARDA -> guardTick(sp, lvl, r, t);
            case COMPORTA -> { if (t == hit) gate(sp, lvl, r); }
            case ANEL_MUDO -> { if (t == 2 && r.arm.great()) sound(lvl, sp.position(), OhmSounds.extra("foice_cabo"), 0.7f, 1f); if (t >= hit && t <= hit + 5) ring(sp, lvl, r, t - hit); }
            case MOLDE_PARTIDO -> { if (t == hit) mould(sp, lvl, r); }
            default -> { }
        }
    }

    // ------------------------------------------------------------------ Dentes do Vau
    /** O corpo passa baixo pelo flanco escolhido e as lâminas se cruzam na saída: fere uma vez quem estiver ao lado do caminho. */
    private static void dive(ServerPlayer sp, ServerLevel lvl, Run r) {
        if (r.struck.isEmpty()) sound(lvl, sp.position(), OhmSounds.swing(r.arm.preset()), 0.9f, 0.8f);
        Vec3 c = sp.position().add(0, 0.7, 0);
        for (LivingEntity e : near(sp, c, 1.7)) if (sp.hasLineOfSight(e) && once(r, e)) {
            wound(sp, r, e, 5f, 10, r.right().scale(-r.side), 0.15);
            sound(lvl, e.position(), OhmSounds.BLADES_CROSS.get(), 1f, 1f); // o metal cruzado só soa no acerto
            if (r.fine && r.struck.size() == 1) { Vigor.restore(sp, 4); WeaponFx.node(sp, e.getBoundingBox().getCenter()); }
        }
    }

    /** Fim do mergulho: o ramo da saída leva o corpo adiante; o de perto adianta o próximo G se quem foi ferido continua ao lado. */
    private static void leave(ServerPlayer sp, Run r) {
        if (r.way == 1) {
            if (!sp.onGround()) return;
            sp.setDeltaMovement(r.dir.x * 0.7, 0.05, r.dir.z * 0.7);
            sp.hurtMarked = true;
            return;
        }
        for (LivingEntity e : near(sp, sp.position(), 3)) if (r.struck.contains(e.getId())) {
            int left = Math.max(1, r.start + 24 - now(sp));
            readyAt.put(sp.getUUID(), now(sp) + left);
            PacketDistributor.sendToPlayer(sp, new Payloads.Cine("espera:" + left));
            return;
        }
    }

    /** Intervalo: a distância atravessada se fecha de uma vez, e tudo o que ainda está nela é ferido. */
    private static void interval(ServerPlayer sp, Run r, Vec3 end) {
        Vec3 a = r.from.add(0, 0.9, 0), b = end.add(0, 0.9, 0);
        for (int k = 0; k < 4; k++) later(sp, k * 3, (p, l) -> line(l, r.move.dust(0.6f), a, b, 0.3));
        later(sp, 12, (p, l) -> {
            show(l, b, WeaponFx.RAY, r, a, b, 1);
            sound(l, b, OhmSounds.RESONANCE_CUT.get(), 1f, 1.3f);
            for (LivingEntity e : near(p, a.add(b).scale(0.5), a.distanceTo(b) / 2 + 1.5)) if (off(e, a, b) < 0.9 + e.getBbWidth() / 2) wound(p, r, e, 5f, 12, r.dir, 0);
        });
    }

    // ------------------------------------------------------------------ Décima Batida
    /**
     * A cabeça do martelo fere no chão, e {@link #ECHO} ticks depois um anel de pó se fecha no mesmo solo: 65% e 35% do dano.
     * O eco não segue ninguém. Com Energia, um segundo eco vem mais largo.
     */
    private static void slam(ServerPlayer sp, ServerLevel lvl, Run r) {
        Vec3 from = sp.position().add(0, 0.6, 0), at = ground(lvl, stop(sp, lvl, from, from.add(r.dir.scale(r.arm.colossal() ? 2.2 : 1.7)))); // onde a cabeça caiu, nunca além da parede
        double base = Numbers.ECHO_WIDE[r.way], head = Numbers.SLAM[r.way];
        quake(sp, lvl, r, at, head, Numbers.SLAM_HURT[r.way], r.way == 2 ? 35 : 28, false);
        show(lvl, at, WeaponFx.SLAM, r, at, head, base, ECHO, sp.getId());
        if (r.way == 2) Vigor.expose(sp, r.free() - r.move.hit);
        for (int n = 1; n <= (r.power ? 2 : 1); n++) {
            double wide = n == 1 ? base : base + 1;
            int due = n * ECHO;
            if (n > 1) later(sp, due - ECHO, (p, l) -> show(l, at, WeaponFx.SLAM, r, at, 0.6, wide, ECHO, sp.getId())); // o anel anda para dentro: diz onde e quando
            later(sp, due, (p, l) -> quake(p, l, r, at, wide, Numbers.ECHO_HURT[r.way], r.way == 1 ? 10 : 14, true));
        }
    }

    private static void quake(ServerPlayer sp, ServerLevel lvl, Run r, Vec3 at, double wide, float damage, float posture, boolean echo) {
        if (echo) { // a pedra veio antes; agora responde o bronze
            show(lvl, at, WeaponFx.ECHO, r, at, wide);
        } else sound(lvl, at, r.arm.great() ? OhmSounds.extra("marreta_chao") : OhmSounds.GROUND_SLAM.get(), 1f, r.arm.great() ? 1f : 0.8f);
        int met = 0;
        put(lvl, ParticleTypes.CLOUD, at.add(0, 0.1, 0), echo ? 6 : 12, echo ? 0.3 : wide / 3);
        for (LivingEntity e : near(sp, at, wide + 1)) {
            if (flat(e.position().subtract(at)).length() > wide + e.getBbWidth() / 2 || Math.abs(e.getY() - at.y) > 1.6) continue;
            wound(sp, r, e, damage, posture, flat(e.position().subtract(at)), echo ? 0 : 0.35);
            met++;
            if (echo && r.fine && e instanceof Poised p) { p.interrupt(); WeaponFx.node(sp, e.getBoundingBox().getCenter()); }
        }
        if (echo) sound(lvl, at, met > 0 || !r.arm.great() ? OhmSounds.HAMMER_ECHO.get() : OhmSounds.extra("eco_chao"), 1.1f, 1f); // sem ninguém no anel, só a terra responde
    }

    // ------------------------------------------------------------------ Farol Submerso
    /** Ponta da haste, contada do olho no braço estendido, e o quanto a luz passa dela. */
    private static final double TIP = 2.7, EXTRA = 1.5;

    /**
     * A fita estica e uma ponta translúcida cresce em linha por 1,5 bloco além do metal, em três ticks. A direção trava no
     * disparo e a luz para no primeiro obstáculo. Depois recolhe pela haste. Com Energia ela se abre em três e marca quem tocou.
     */
    private static void refract(ServerPlayer sp, ServerLevel lvl, Run r, int step) {
        if (step < 0) return;
        if (step == 0) {
            double pitch = Math.max(-0.4, Math.min(0.3, sp.getLookAngle().y));
            r.aim = r.dir.add(0, pitch, 0).normalize();
            sound(lvl, sp.position(), OhmSounds.swing(r.arm.preset()), 1f, 0.9f);
            sound(lvl, sp.position(), OhmSounds.LENS_BEAM.get(), 0.9f, r.power ? 0.85f : 1f);
        }
        Vec3 side = new Vec3(0, r.aim.y, 0);
        if (step <= 2) {
            double reach = TIP + EXTRA * (step + 1) / 3;
            ray(sp, lvl, r, r.aim, reach, 8f, 16);
            if (step == 0) { // a luz desenhada vai até onde a ponta chega, ou até a parede
                Vec3 a = eyes(sp);
                show(lvl, a, WeaponFx.RAY, r, a, stop(sp, lvl, a, a.add(r.aim.scale(TIP + EXTRA))), 1);
                if (r.power) for (double w : new double[] {-0.32, 0.32}) show(lvl, a, WeaponFx.RAY, r, a, stop(sp, lvl, a, a.add(turn(flat(r.aim), w).add(side).normalize().scale(TIP + EXTRA))), 0);
            }
            if (r.power) for (double a : new double[] {-0.32, 0.32}) ray(sp, lvl, r, turn(flat(r.aim), a).add(side).normalize(), reach, 4f, 10);
        }
    }

    private static Vec3 eyes(ServerPlayer sp) { return sp.getEyePosition().add(0, -0.35, 0); }
    private static Vec3 stop(ServerPlayer sp, ServerLevel lvl, Vec3 a, Vec3 b) {
        return lvl.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, sp)).getLocation();
    }

    private static void ray(ServerPlayer sp, ServerLevel lvl, Run r, Vec3 dir, double reach, float damage, float posture) {
        Vec3 a = eyes(sp), b = stop(sp, lvl, a, a.add(dir.scale(reach)));
        double len = a.distanceTo(b);
        for (LivingEntity e : near(sp, a.add(b).scale(0.5), len / 2 + 1.5)) {
            if (off(e, a, b) > 0.5 + e.getBbWidth() / 2 || !once(r, e)) continue;
            boolean tip = e.getBoundingBox().getCenter().distanceTo(a) - e.getBbWidth() / 2 > TIP - 0.6;
            wound(sp, r, e, damage, posture, r.dir, 0.4);
            if (tip && e instanceof Poised p) p.interrupt(); // só a ponta segura os leves
            if (r.power) e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false));
        }
    }

    // ------------------------------------------------------------------ Horizonte Partido
    private static final double HALF = Numbers.SHORE_HALF;

    /**
     * O arco sai com o corpo avançando. {@link Numbers#SHORE_BACK} ticks depois só a lâmina de luz volta, pelo mesmo arco, no lugar em que
     * ele foi desenhado: não segue o jogador nem o alvo. Com Energia ela volta ao ponto de partida ({@link #back}).
     */
    private static void shore(ServerPlayer sp, ServerLevel lvl, Run r) {
        Vec3 at = r.at.add(0, 1, 0);
        sound(lvl, at, OhmSounds.swing(r.arm.preset()), 1f, 0.9f);
        show(lvl, at, WeaponFx.ARC, r, at, r.dir, r.shore() - 0.2, HALF, r.power ? 0 : r.back(), SWEEP);
        for (LivingEntity e : near(sp, r.at, r.shore() + 1)) if (inArc(e, r, -HALF - 0.15, HALF + 0.15) && sp.hasLineOfSight(e) && once(r, e)) wound(sp, r, e, 6f, 12, r.right(), 0.2);
        if (r.power) {
            show(lvl, r.from, WeaponFx.CIRCLE, r, r.from.add(0, 0.08, 0), r.shore() + 0.4, r.back() + 3);
            later(sp, r.back() + 2, (p, l) -> back(p, l, r));
            return;
        }
        later(sp, r.back(), (p, l) -> sound(l, at, OhmSounds.WAVE_BACK.get(), 1f, 1f));
        Set<Integer> hit = new HashSet<>();
        for (int k = 0; k < SWEEP; k++) {
            double b = HALF - k * 2 * HALF / SWEEP, a = b - 2 * HALF / SWEEP;
            later(sp, r.back() + k, (p, l) -> {
                for (LivingEntity e : near(p, r.at, r.shore() + 1)) if (inArc(e, r, a - 0.12, b + 0.12) && !hit.contains(e.getId()) && seen(l, at, e)) {
                    hit.add(e.getId());
                    wound(p, r, e, Numbers.SHORE_HURT[r.way], Numbers.SHORE_POSTURE[r.fine && r.struck.contains(e.getId()) ? 1 : 0], r.right().scale(-1), 0.2);
                }
            });
        }
    }

    /** Dentro do setor do arco parado, entre dois ângulos contados da direção do gesto (positivo = direita). */
    private static boolean inArc(LivingEntity e, Run r, double a, double b) {
        Vec3 to = flat(e.position().subtract(r.at));
        double gap = to.length() - e.getBbWidth() / 2;
        if (gap > r.shore() || Math.abs(e.getY() - r.at.y) > 2.5) return false;
        double w = Math.atan2(to.dot(r.right()), to.dot(r.dir)), half = Math.atan2(e.getBbWidth() / 2, Math.max(0.3, to.length()));
        return w + half >= a && w - half <= b;
    }

    /** Nenhum bloco entre o ponto e o meio da criatura. */
    private static boolean seen(ServerLevel lvl, Vec3 from, LivingEntity e) {
        return lvl.clip(new ClipContext(from, e.getBoundingBox().getCenter(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e)).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }

    /** Ponto de retorno: a onda fecha um círculo em volta de onde o gesto começou. */
    private static void back(ServerPlayer sp, ServerLevel lvl, Run r) {
        Vec3 at = r.from;
        sound(lvl, at, OhmSounds.WAVE_BACK.get(), 1.1f, 0.8f);
        show(lvl, at, WeaponFx.ARC, r, at.add(0, 0.9, 0), r.dir, r.shore() + 0.4, Math.PI, 0, 0);
        show(lvl, at, WeaponFx.ECHO, r, at.add(0, 0.06, 0), 2.4);
        for (LivingEntity e : near(sp, at, r.shore() + 1.4)) {
            if (flat(e.position().subtract(at)).length() > r.shore() + 0.4 + e.getBbWidth() / 2 || Math.abs(e.getY() - at.y) > 2.5) continue;
            wound(sp, r, e, 7f, r.fine && r.struck.contains(e.getId()) ? 28 : 18, flat(at.subtract(e.position())), 0.2);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false));
        }
    }

    // ------------------------------------------------------------------ Fio da Vigília
    /**
     * Este golpe para na lâmina? Só um golpe comum, de frente, em quatro ticks. Com Energia a luz fica acesa depois do gesto
     * e espera mais. O azul continua pedindo o aparo do jogador (doc 024); o vermelho e o de área nunca param aqui. Chamado por {@link Strikes#resolve}.
     */
    static boolean guards(ServerPlayer sp, LivingEntity attacker, boolean blue) {
        Run r = runs.get(sp.getUUID());
        if (r == null || !r.guard() || r.answer >= 0 || blue) return false;
        int t = now(sp) - r.start;
        if (t < r.move.hit || t > (r.power ? LIGHT : GUARD) || !r.arm.is(sp.getMainHandItem()) || !Strikes.facing(sp, attacker)) return false;
        if (!r.holds(t) && Arms.scripted(sp)) return false; // o corpo já está em outro gesto
        r.answer = t;
        WeaponFx.end(sp.serverLevel(), sp.position(), GUARD_MARK - sp.getId());
        EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + Sample.technique(sp, "fio_vigilia_resposta"), "SWORD_AUTO3");
        return true;
    }

    /** Criatura que não passa por {@link Strikes} (de fora do OHM) também encontra a lâmina. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void foreign(LivingIncomingDamageEvent event) {
        if (runs.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp) || !(event.getSource().getDirectEntity() instanceof LivingEntity foe)) return;
        if (event.getSource().is(Strikes.PIERCING) || event.getSource().is(Strikes.AREA) || !guards(sp, foe, false)) return;
        event.setCanceled(true);
        Strikes.feedback(sp, Strikes.Result.PARRIED, foe);
    }

    private static void guardTick(ServerPlayer sp, ServerLevel lvl, Run r, int t) {
        if (r.answer < 0 && !r.power && t == GUARD + 1) Vigor.expose(sp, r.move.free - GUARD); // errou: o flanco fica aberto e a guarda não segura
        if (r.answer < 0) {
            if (t == r.move.hit) sound(lvl, sp.position(), OhmSounds.extra("latao_encaixe"), 0.8f, 1f);
            if (t == r.move.hit) WeaponFx.mark(lvl, sp.position(), WeaponFx.GUARD, r.arm, r.way, GUARD_MARK - sp.getId(), sp.getId(), (r.power ? LIGHT : GUARD) - r.move.hit); // dura exatamente o que a guarda dura
            return;
        }
        if (t != r.answer + ANSWER) return;
        Vec3 look = Vec3.directionFromRotation(0, sp.getYRot());
        double reach = r.power ? 4.8 : 3.4;
        sound(lvl, sp.position(), OhmSounds.swing(r.arm.preset()), 1f, 1.1f);
        if (r.power) sound(lvl, sp.position(), OhmSounds.RESONANCE_CUT.get(), 0.9f, 1.4f);
        show(lvl, sp.position(), WeaponFx.ARC, r, sp.position().add(0, 1, 0), look, reach, 0.8, 0, 0);
        for (LivingEntity e : near(sp, sp.position(), reach + 1)) {
            Vec3 to = flat(e.position().subtract(sp.position()));
            double gap = to.length() - e.getBbWidth() / 2;
            if (gap > reach || Math.abs(e.getY() - sp.getY()) > 2.5 || gap > 0.6 && to.normalize().dot(look) < 0.5 || !sp.hasLineOfSight(e)) continue;
            wound(sp, r, e, r.power ? 9f : 7f, r.power ? 30 : 22, look, 0.4);
        }
    }

    // ------------------------------------------------------------------ Costela do Açude
    /** Abre uma faixa à frente e joga cada inimigo para a borda mais perto dele. Com Energia a água continua correndo nela. */
    private static void gate(ServerPlayer sp, ServerLevel lvl, Run r) {
        Vec3 a = sp.position();
        sound(lvl, a, OhmSounds.WAVE_RUMBLE.get(), 1f, 1.2f);
        sound(lvl, a, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0.9f, 0.8f);
        show(lvl, a, WeaponFx.BAND, r, a, r.dir, r.band(), r.side(), r.power ? 62 : 16);
        for (double s = 0.8; s <= r.band(); s += 0.9) put(lvl, ParticleTypes.SPLASH, a.add(r.dir.scale(s)).add(0, 0.15, 0), 3, 0.5);
        for (LivingEntity e : inBand(sp, r, a)) {
            boolean heavy = e instanceof Devorador || e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 0.8;
            wound(sp, r, e, 6f, (heavy ? 36 : 20) + (r.fine ? 8 : 0), r.dir, 0); // quem não sai do lugar paga em postura
            aside(e, r, a, 0.85);
        }
        if (r.power) for (int k = 5; k <= 60; k += 5) later(sp, k, (p, l) -> {
            for (LivingEntity e : inBand(p, r, a)) {
                aside(e, r, a, 0.4);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 1, false, false));
                if (e instanceof Poised q) q.addPosture(3);
            }
        });
    }

    private static List<LivingEntity> inBand(ServerPlayer sp, Run r, Vec3 a) {
        List<LivingEntity> l = near(sp, a.add(r.dir.scale(r.band() / 2)), r.band());
        l.removeIf(e -> {
            Vec3 to = e.position().subtract(a);
            double along = to.dot(r.dir), across = Math.abs(to.dot(r.right())), half = e.getBbWidth() / 2;
            return along < -0.2 || along > r.band() + half || across > r.side() + half || Math.abs(to.y) > 2;
        });
        return l;
    }

    private static void aside(LivingEntity e, Run r, Vec3 a, double power) {
        double side = e.position().subtract(a).dot(r.right()) >= 0 ? 1 : -1;
        shove(e, r.right().scale(side).add(r.dir.scale(0.3)), power);
    }

    // ------------------------------------------------------------------ Lua de Cobre
    /** A foice gira pela borda do grupo e recolhe os leves; o centro é fraco e a volta acaba com a ponta baixa. Com Energia o anel fica: dentro dele o golpe comum em preparo se cala. */
    private static void ring(ServerPlayer sp, ServerLevel lvl, Run r, int step) {
        Vec3 c = sp.position();
        if (step == 0) show(lvl, c, WeaponFx.RING, r, sp.getId(), r.dir, r.sweep(), r.way == 2 ? 0 : Numbers.RING_CORE);
        if (step == 0) sound(lvl, c, OhmSounds.swing(r.arm.preset()), 1f, 0.85f);
        for (LivingEntity e : near(sp, c, r.sweep() + 1)) {
            Vec3 to = flat(e.position().subtract(c));
            if (to.length() - e.getBbWidth() / 2 > r.sweep() || Math.abs(e.getY() - c.y) > 2 || !sp.hasLineOfSight(e) || !once(r, e)) continue;
            boolean edge = r.way == 2 || to.length() > Numbers.RING_CORE; // quem está colado ao cabo mal sente
            wound(sp, r, e, (edge ? Numbers.RING_HURT : Numbers.RING_NEAR)[r.way], edge ? 18 : 6, to.scale(-1), edge ? 0.25 + 0.16 * to.length() : 0); // a resistência do chefe anula o puxão
            if (edge && r.arm.great() && r.struck.size() == 1) sound(lvl, e.position(), OhmSounds.extra("foice_prende"), 1f, 0.9f); // um toque só, por mais inimigos que o aro pegue
            if (r.fine && r.struck.size() <= 3) { Vigor.restore(sp, 2); WeaponFx.node(sp, e.getBoundingBox().getCenter()); }
        }
        if (step == 5) sound(lvl, c, OhmSounds.extra("anel_cobre"), 0.7f, 1f); // a foice parou, o anel ainda não
        if (step != 5 || !r.power) return;
        sound(lvl, c, OhmSounds.PULSE_MUFFLED.get(), 1f, 0.7f);
        show(lvl, c, WeaponFx.CIRCLE, r, c.add(0, 0.08, 0), 3.6, 62);
        Set<Integer> hushed = new HashSet<>();
        for (int k = 0; k <= 60; k += 4) later(sp, k, (p, l) -> {
            for (LivingEntity e : near(p, c, 4.6)) {
                if (flat(e.position().subtract(c)).length() > 3.6 + e.getBbWidth() / 2) continue;
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 15, 1, false, false));
                if (e instanceof Poised q && q.winding() && hushed.add(e.getId())) { q.interrupt(); q.addPosture(8); } // uma vez por inimigo; o vermelho não para
            }
        });
    }

    // ------------------------------------------------------------------ Punhos do Fundidor
    /**
     * Os punhos vêm de lados opostos num choque só: pouca ferida, uma cobrança, alcance mínimo. A postura cheia só sai logo
     * depois do terceiro golpe da sequência. Com Energia o golpe assenta como metal quente e parte logo depois.
     */
    private static void mould(ServerPlayer sp, ServerLevel lvl, Run r) {
        Vec3 at = sp.position().add(r.dir.scale(1.4)).add(0, 1.1, 0);
        sound(lvl, at, OhmSounds.swing(r.arm.preset()), 1f, 0.7f);
        show(lvl, at, WeaponFx.PRESS, r, at, r.dir, r.chained ? 1 : 0);
        if (r.chained) sound(lvl, at, OhmSounds.extra("prensa"), 1f, 1f);
        for (LivingEntity e : near(sp, sp.position(), 4.4)) {
            Vec3 to = flat(e.position().subtract(sp.position()));
            double gap = to.length() - e.getBbWidth() / 2;
            if (gap > Numbers.PRESS[r.way] || Math.abs(e.getY() - sp.getY()) > 2 || gap > 0.5 && to.normalize().dot(r.dir) < 0.6 || !sp.hasLineOfSight(e)) continue;
            wound(sp, r, e, 5f, (r.chained ? Numbers.PRESS_SHUT : Numbers.PRESS_LOOSE)[r.way], r.dir, 0.3);
            if (once(r, e) && r.fine && r.chained && r.struck.size() == 1) { Vigor.restore(sp, 6); WeaponFx.node(sp, at); }
            if (!r.power) continue;
            for (int k = 3; k <= 12; k += 3) later(sp, k, (p, l) -> { if (e.isAlive()) put(l, r.move.dust(1f), e.getBoundingBox().getCenter(), 5, 0.3); });
            later(sp, 15, (p, l) -> {
                if (!e.isAlive() || e.level() != l) return;
                Vec3 c = e.getBoundingBox().getCenter();
                sound(l, c, OhmSounds.POSTURE_BREAK.get(), 0.9f, 1.2f);
                put(l, ParticleTypes.LAVA, c, 8, 0.3);
                wound(p, r, e, 5f, 28, r.dir, 0);
                if (e instanceof Devorador d) d.breakPosture(16);
            });
        }
    }

    // ------------------------------------------------------------------ comum às oito
    private static boolean once(Run r, LivingEntity e) { return r.struck.add(e.getId()); }

    private static void wound(ServerPlayer sp, Run r, LivingEntity e, float damage, float posture, Vec3 away, double push) {
        Contacts.fresh(e); // o gesto já fere uma vez por contato: a folga do jogo engoliria o eco
        if (Technique.art(sp, e, damage) && push > 0) shove(e, away, push);
        sound(sp.serverLevel(), e.position(), OhmSounds.impact(r.arm.preset()), 0.9f, 1f);
        if (e instanceof Poised p) p.addPosture(posture);
    }

    /** Empurrão que respeita a resistência da criatura: chefe não sai do lugar. */
    private static void shove(LivingEntity e, Vec3 way, double power) {
        double k = power * (1 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        if (k <= 0.01 || way.lengthSqr() < 1e-6) return;
        Vec3 v = way.normalize().scale(k);
        e.setDeltaMovement(v.x, Math.max(e.getDeltaMovement().y, e.onGround() ? 0.12 : 0), v.z);
        e.hurtMarked = true;
    }

    static boolean foe(LivingEntity e) { return FOE.test(e); }
    private static final Predicate<LivingEntity> FOE = e -> e.isAlive() && !(e instanceof Survivor) && !(e instanceof com.ohm.entity.Manso);

    private static List<LivingEntity> near(ServerPlayer sp, Vec3 c, double r) {
        return new ArrayList<>(sp.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r, 3, r), e -> e != sp && e != sp.getVehicle() && FOE.test(e)));
    }

    private static Vec3 flat(Vec3 v) { return new Vec3(v.x, 0, v.z); }
    private static Vec3 turn(Vec3 d, double a) { return new Vec3(d.x * Math.cos(a) - d.z * Math.sin(a), 0, d.x * Math.sin(a) + d.z * Math.cos(a)); }

    /** Distância do meio da criatura ao segmento. */
    private static double off(LivingEntity e, Vec3 a, Vec3 b) {
        Vec3 c = e.getBoundingBox().getCenter(), ab = b.subtract(a);
        double t = ab.lengthSqr() < 1e-6 ? 0 : Math.max(0, Math.min(1, c.subtract(a).dot(ab) / ab.lengthSqr()));
        return c.subtract(a.add(ab.scale(t))).multiply(1, 0.5, 1).length();
    }

    /** O chão logo abaixo do ponto (o martelo pode ter passado da beira). */
    private static Vec3 ground(ServerLevel lvl, Vec3 p) {
        var hit = lvl.clip(new ClipContext(p.add(0, 1, 0), p.add(0, -2, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
        return hit.getLocation().add(0, 0.05, 0);
    }

    private static void sound(ServerLevel lvl, Vec3 at, SoundEvent s, float volume, float pitch) {
        lvl.playSound(null, at.x, at.y, at.z, s, SoundSource.PLAYERS, volume, pitch);
    }

    private static void put(ServerLevel lvl, ParticleOptions p, Vec3 at, int n, double spread) { lvl.sendParticles(p, at.x, at.y, at.z, n, spread, spread, spread, 0); }

    private static void line(ServerLevel lvl, ParticleOptions p, Vec3 a, Vec3 b, double spread) {
        int n = (int) Math.ceil(a.distanceTo(b) / 0.3);
        for (int i = 0; i <= n; i++) put(lvl, p, a.lerp(b, n == 0 ? 0 : i / (double) n), 1, spread);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) cancel(sp);
        readyAt.remove(event.getEntity().getUUID());
    }
}
