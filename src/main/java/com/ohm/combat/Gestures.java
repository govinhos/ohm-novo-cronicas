package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.compat.EpicFightServer;
import com.ohm.entity.Devorador;
import com.ohm.entity.Survivor;
import com.ohm.net.Payloads;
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

    private static final Map<Arms.Art, Move> MOVES = Map.of(
            Arms.Art.MERGULHO, new Move("dentes_vau_g", 5, 11, 0x96CED6),
            Arms.Art.REVERBERACAO, new Move("decima_batida_g", 14, 24, 0xE2AA5C),
            Arms.Art.REFRACAO, new Move("farol_submerso_g", 9, 16, 0x7AE2DC),
            Arms.Art.OUTRA_MARGEM, new Move("horizonte_partido_g", 6, 20, 0xC496F0),
            Arms.Art.LUZ_DE_GUARDA, new Move("fio_vigilia_g", 3, 14, 0xFFE296),
            Arms.Art.COMPORTA, new Move("costela_acude_g", 10, 18, 0x78B0CE),
            Arms.Art.ANEL_MUDO, new Move("lua_cobre_g", 7, 20, 0xE88E60),
            Arms.Art.MOLDE_PARTIDO, new Move("punhos_fundidor_g", 8, 14, 0xFF8A46));

    /** Luz de guarda: até quando a lâmina apara, com e sem Energia, e o tick do contato da resposta. */
    private static final int GUARD = 13, LIGHT = 54, ANSWER = 5, ANSWER_END = 10;

    private static final class Run {
        final Arms.Profile arm;
        final Move move;
        final boolean power;
        final int start;
        final ResourceKey<Level> dim;
        /** Lugar e direção do começo: o corpo não vira durante o gesto, então o golpe também não. */
        final Vec3 from, dir;
        final Set<Integer> struck = new HashSet<>();
        int answer = -1;

        Run(ServerPlayer sp, Arms.Profile arm, Move move, boolean power) {
            this.arm = arm;
            this.move = move;
            this.power = power;
            start = now(sp);
            dim = sp.level().dimension();
            from = sp.position();
            Vec3 look = Vec3.directionFromRotation(0, sp.getYRot());
            dir = new Vec3(look.x, 0, look.z).normalize();
        }

        Vec3 right() { return new Vec3(-dir.z, 0, dir.x); }
        boolean guard() { return arm.art() == Arms.Art.LUZ_DE_GUARDA; }
        int last() { return answer >= 0 ? answer + ANSWER_END : guard() && power ? LIGHT : move.free; }
        /** O corpo ainda é do gesto (a luz com Energia dura mais que ele). */
        boolean holds(int t) { return answer >= 0 ? t <= answer + ANSWER_END : t <= move.free; }
    }

    private record Later(UUID owner, ResourceKey<Level> dim, int at, BiConsumer<ServerPlayer, ServerLevel> act) {}

    private static final Map<UUID, Run> runs = new HashMap<>();
    private static final Map<UUID, Integer> readyAt = new HashMap<>();
    private static final List<Later> waiting = new ArrayList<>();

    private Gestures() {}

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }

    static boolean active(ServerPlayer sp) {
        Run r = runs.get(sp.getUUID());
        return r != null && r.holds(now(sp) - r.start);
    }

    // ------------------------------------------------------------------ começo
    static void use(ServerPlayer sp, Arms.Profile arm, boolean channel) {
        Move m = MOVES.get(arm.art());
        if (m == null || com.ohm.campaign.Talk.busy(sp) || Arms.scripted(sp)) return;
        if (now(sp) < readyAt.getOrDefault(sp.getUUID(), 0)) return;
        float v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < arm.costs().art()) { Journey.say(sp, 1, "", "ohm.dica.sem_vigor"); return; } // recusado: nada é gasto
        channel &= arm.power() != null; // arma de treino: segurar é o mesmo que tocar
        boolean power = channel && Energy.spend(sp, Energy.CHANNEL);
        if (channel && !power) Journey.say(sp, 1, "", "ohm.dica.sem_energia.gesto"); // sai a técnica do corpo, avisada
        Vigor.spend(sp, arm.costs().art());
        readyAt.put(sp.getUUID(), now(sp) + arm.costs().cool());
        runs.put(sp.getUUID(), new Run(sp, arm, m, power));
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine("espera:" + arm.costs().cool()));
        EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + m.clip, "SWORD_AUTO3");
        sound(sp.serverLevel(), sp.position(), SoundEvents.ARMOR_EQUIP_IRON.value(), 0.8f, 0.9f);
        if (power) sound(sp.serverLevel(), sp.position(), OhmSounds.RESONANCE_CHARGE.get(), 0.9f, 0.8f);
    }

    /** Esta arma tem um gesto que se pode mostrar parado, sem ferir. */
    public static boolean shows(Arms.Profile arm) { return arm != null && MOVES.containsKey(arm.art()); }

    /** Só o corpo da técnica (tela de caminhos): nada é gasto, e a animação de técnica não fere por si. */
    public static void show(ServerPlayer sp, Arms.Profile arm) {
        if (shows(arm) && !Arms.scripted(sp)) EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + MOVES.get(arm.art()).clip);
    }

    /** Encerra o gesto e apaga o que ele deixou (fim do exercício, troca pela Arena, saída da sala). */
    public static void cancel(ServerPlayer sp) {
        runs.remove(sp.getUUID());
        waiting.removeIf(l -> l.owner.equals(sp.getUUID()));
    }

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
                if (t == hit + 4 && r.power) interval(sp, r, sp.position());
            }
            case REVERBERACAO -> { if (t == hit) slam(sp, lvl, r); }
            case REFRACAO -> { if (t == hit) refract(sp, lvl, r); }
            case OUTRA_MARGEM -> {
                if (t == hit) { shore(sp, lvl, r, 6f, 12, 3.6, true); announce(sp, r); }
                if (t == hit + 10) { r.struck.clear(); back(sp, lvl, r); }
            }
            case LUZ_DE_GUARDA -> guardTick(sp, lvl, r, t);
            case COMPORTA -> { if (t == hit) gate(sp, lvl, r); }
            case ANEL_MUDO -> { if (t >= hit && t <= hit + 5) ring(sp, lvl, r, t - hit); }
            case MOLDE_PARTIDO -> { if (t == hit) mould(sp, lvl, r); }
            default -> { }
        }
    }

    // ------------------------------------------------------------------ Dentes do Vau
    /** O corpo passa rente: fere uma vez quem estiver no caminho, e termina do outro lado. */
    private static void dive(ServerPlayer sp, ServerLevel lvl, Run r) {
        if (r.struck.isEmpty()) sound(lvl, sp.position(), OhmSounds.CLAW_WHOOSH.get(), 0.9f, 1.6f);
        Vec3 c = sp.position().add(0, 0.7, 0);
        put(lvl, r.move.dust(1f), c, 4, 0.25);
        for (LivingEntity e : near(sp, c, 1.7)) if (once(r, e)) wound(sp, r, e, 5f, 10, r.right(), 0.15);
    }

    /** Intervalo: a distância atravessada se fecha de uma vez, e tudo o que ainda está nela é ferido. */
    private static void interval(ServerPlayer sp, Run r, Vec3 end) {
        Vec3 a = r.from.add(0, 0.9, 0), b = end.add(0, 0.9, 0);
        for (int k = 0; k < 4; k++) later(sp, k * 3, (p, l) -> line(l, r.move.dust(0.8f), a, b, 0.4));
        later(sp, 12, (p, l) -> {
            line(l, r.move.dust(1.6f), a, b, 0.2);
            line(l, ParticleTypes.CRIT, a, b, 0.5);
            sound(l, b, OhmSounds.RESONANCE_CUT.get(), 1f, 1.3f);
            for (LivingEntity e : near(p, a.add(b).scale(0.5), a.distanceTo(b) / 2 + 1.5)) if (off(e, a, b) < 0.9 + e.getBbWidth() / 2) wound(p, r, e, 5f, 12, r.dir, 0);
        });
    }

    // ------------------------------------------------------------------ Décima Batida
    /** A queda fere em volta do ponto do martelo; o chão responde no mesmo lugar. Com Energia responde duas vezes, mais largo. */
    private static void slam(ServerPlayer sp, ServerLevel lvl, Run r) {
        Vec3 at = ground(lvl, sp.position().add(r.dir.scale(1.7)));
        quake(sp, lvl, r, at, 2.4, 9f, 30);
        for (int n = 1; n <= (r.power ? 2 : 1); n++) {
            double wide = r.power ? 2.4 + n * 0.9 : 2.4;
            int due = n * 16;
            for (int k = 10; k >= 2; k -= 2) later(sp, due - k, (p, l) -> circle(l, r.move.dust(0.9f), at, wide));
            later(sp, due, (p, l) -> quake(p, l, r, at, wide, r.power ? 5f : 4f, 16));
        }
    }

    private static void quake(ServerPlayer sp, ServerLevel lvl, Run r, Vec3 at, double wide, float damage, float posture) {
        sound(lvl, at, OhmSounds.GROUND_SLAM.get(), 1f, damage > 6 ? 0.9f : 1.25f);
        circle(lvl, r.move.dust(1.5f), at, wide);
        put(lvl, ParticleTypes.CLOUD, at.add(0, 0.1, 0), 12, wide / 3);
        for (LivingEntity e : near(sp, at, wide + 1)) {
            if (flat(e.position().subtract(at)).length() > wide + e.getBbWidth() / 2 || Math.abs(e.getY() - at.y) > 1.6) continue;
            wound(sp, r, e, damage, posture, flat(e.position().subtract(at)), 0.35);
        }
    }

    // ------------------------------------------------------------------ Farol Submerso
    /** A ponta de luz segue depois da de metal, em linha. Com Energia ela se abre em três e mostra quem foi tocado. */
    private static void refract(ServerPlayer sp, ServerLevel lvl, Run r) {
        sound(lvl, sp.position(), OhmSounds.CLAW_WHOOSH.get(), 1f, 1.4f);
        sound(lvl, sp.position(), SoundEvents.AMETHYST_BLOCK_RESONATE, 0.9f, 1.5f);
        ray(sp, lvl, r, r.dir, 7, 7f, 16);
        if (r.power) for (double a : new double[] {-0.32, 0.32}) ray(sp, lvl, r, turn(r.dir, a), 6, 4f, 10);
    }

    private static void ray(ServerPlayer sp, ServerLevel lvl, Run r, Vec3 flatDir, double reach, float damage, float posture) {
        double pitch = Math.max(-0.4, Math.min(0.3, sp.getLookAngle().y));
        Vec3 dir = flatDir.add(0, pitch, 0).normalize(), a = sp.getEyePosition().add(0, -0.35, 0);
        Vec3 b = lvl.clip(new ClipContext(a, a.add(dir.scale(reach)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, sp)).getLocation();
        line(lvl, r.move.dust(1.1f), a.add(dir.scale(1.2)), b, 0.03);
        put(lvl, ParticleTypes.END_ROD, b, 6, 0.1);
        for (LivingEntity e : near(sp, a.add(b).scale(0.5), a.distanceTo(b) / 2 + 1.5)) {
            if (off(e, a, b) > 0.55 + e.getBbWidth() / 2 || !once(r, e)) continue;
            wound(sp, r, e, damage, posture, r.dir, 0.5);
            if (e.distanceTo(sp) > reach * 0.6 && e instanceof Poised p) p.interrupt(); // no fim da haste a ponta segura os leves
            if (r.power) e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false));
        }
    }

    // ------------------------------------------------------------------ Horizonte Partido
    private static void shore(ServerPlayer sp, ServerLevel lvl, Run r, float damage, float posture, double reach, boolean leftToRight) {
        sound(lvl, sp.position(), OhmSounds.CLAW_WHOOSH.get(), 1f, leftToRight ? 1.5f : 1.2f);
        arc(lvl, r.move.dust(1.2f), sp.position().add(0, 1, 0), r.dir, reach - 0.6, 1.25);
        for (LivingEntity e : near(sp, sp.position(), reach + 1)) {
            Vec3 to = flat(e.position().subtract(sp.position()));
            double gap = to.length() - e.getBbWidth() / 2;
            if (gap > reach || Math.abs(e.getY() - sp.getY()) > 2.5 || gap > 0.6 && to.normalize().dot(r.dir) < 0.25 || !sp.hasLineOfSight(e) || !once(r, e)) continue;
            wound(sp, r, e, damage, posture, r.right().scale(leftToRight ? 1 : -1), 0.25);
        }
    }

    /** Entre a ida e a volta, o arco fica desenhado onde o corte vai passar outra vez. */
    private static void announce(ServerPlayer sp, Run r) {
        for (int k = 2; k <= 8; k += 3) later(sp, k, (p, l) -> {
            if (r.power) circle(l, r.move.dust(0.9f), r.from.add(0, 0.1, 0), 4);
            else arc(l, r.move.dust(0.7f), p.position().add(0, 1, 0), r.dir, 3, 1.25);
        });
    }

    /** O corte volta. Com Energia, volta ao ponto de partida: fecha um círculo em volta de onde o gesto começou. */
    private static void back(ServerPlayer sp, ServerLevel lvl, Run r) {
        if (!r.power) { shore(sp, lvl, r, 5f, 12, 3.6, false); return; }
        Vec3 at = r.from;
        sound(lvl, at, OhmSounds.RESONANCE_CUT.get(), 1f, 1.1f);
        circle(lvl, r.move.dust(1.5f), at.add(0, 0.9, 0), 4);
        circle(lvl, r.move.dust(1.2f), at.add(0, 0.9, 0), 2.4);
        for (LivingEntity e : near(sp, at, 5)) {
            if (flat(e.position().subtract(at)).length() > 4 + e.getBbWidth() / 2 || Math.abs(e.getY() - at.y) > 2.5) continue;
            wound(sp, r, e, 7f, 18, flat(at.subtract(e.position())), 0.2);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false));
        }
    }

    // ------------------------------------------------------------------ Fio da Vigília
    /**
     * Este golpe para na lâmina? Sem Energia, só o golpe comum de frente. Com Energia a luz fica acesa depois do gesto e
     * segura também o azul. O vermelho e o de área nunca param aqui. Chamado por {@link Strikes#resolve}.
     */
    static boolean guards(ServerPlayer sp, LivingEntity attacker, boolean blue) {
        Run r = runs.get(sp.getUUID());
        if (r == null || !r.guard() || r.answer >= 0 || blue && !r.power) return false;
        int t = now(sp) - r.start;
        if (t < r.move.hit || t > (r.power ? LIGHT : GUARD) || !r.arm.is(sp.getMainHandItem()) || !Strikes.facing(sp, attacker)) return false;
        if (!r.holds(t) && Arms.scripted(sp)) return false; // o corpo já está em outro gesto
        r.answer = t;
        EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/fio_vigilia_resposta", "SWORD_AUTO3");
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
        if (r.answer < 0) {
            if (t >= r.move.hit && t <= (r.power ? LIGHT : GUARD) && t % (r.power ? 3 : 2) == 0) { // a luz na frente do corpo dura exatamente o que a guarda dura
                Vec3 f = Vec3.directionFromRotation(0, sp.getYRot()), c = sp.position().add(f.scale(0.75));
                for (double h = 0.4; h <= 1.9; h += r.power ? 0.25 : 0.4) put(lvl, r.move.dust(r.power ? 1.1f : 0.8f), c.add(0, h, 0), 1, r.power ? 0.22 : 0.05);
            }
            return;
        }
        if (t != r.answer + ANSWER) return;
        Vec3 look = Vec3.directionFromRotation(0, sp.getYRot());
        double reach = r.power ? 4.8 : 3.4;
        sound(lvl, sp.position(), OhmSounds.CLAW_WHOOSH.get(), 1f, 1.3f);
        if (r.power) sound(lvl, sp.position(), OhmSounds.RESONANCE_CUT.get(), 0.9f, 1.4f);
        arc(lvl, r.move.dust(1.3f), sp.position().add(0, 1, 0), look, reach - 0.8, 0.8);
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
        band(lvl, r, a, ParticleTypes.SPLASH, 6);
        for (LivingEntity e : inBand(sp, r, a)) {
            wound(sp, r, e, 6f, 24, r.dir, 0);
            aside(e, r, a, 0.85);
        }
        if (r.power) for (int k = 5; k <= 60; k += 5) later(sp, k, (p, l) -> {
            band(l, r, a, ParticleTypes.SPLASH, 4);
            for (LivingEntity e : inBand(p, r, a)) {
                aside(e, r, a, 0.4);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 1, false, false));
                if (e instanceof Poised q) q.addPosture(3);
            }
        });
    }

    private static final double BAND = 5.5, SIDE = 1.7;

    private static List<LivingEntity> inBand(ServerPlayer sp, Run r, Vec3 a) {
        List<LivingEntity> l = near(sp, a.add(r.dir.scale(BAND / 2)), BAND);
        l.removeIf(e -> {
            Vec3 to = e.position().subtract(a);
            double along = to.dot(r.dir), across = Math.abs(to.dot(r.right())), half = e.getBbWidth() / 2;
            return along < -0.2 || along > BAND + half || across > SIDE + half || Math.abs(to.y) > 2;
        });
        return l;
    }

    private static void aside(LivingEntity e, Run r, Vec3 a, double power) {
        double side = e.position().subtract(a).dot(r.right()) >= 0 ? 1 : -1;
        shove(e, r.right().scale(side).add(r.dir.scale(0.3)), power);
    }

    /** As duas bordas em cor cheia dizem até onde a faixa vai; a água corre no meio. */
    private static void band(ServerLevel lvl, Run r, Vec3 a, ParticleOptions water, int per) {
        for (double s = 0.6; s <= BAND; s += 0.5) {
            Vec3 c = a.add(r.dir.scale(s)).add(0, 0.15, 0);
            put(lvl, r.move.dust(1.2f), c.add(r.right().scale(SIDE)), 1, 0.05);
            put(lvl, r.move.dust(1.2f), c.add(r.right().scale(-SIDE)), 1, 0.05);
            put(lvl, water, c, per, 0.6);
        }
    }

    // ------------------------------------------------------------------ Lua de Cobre
    /** Uma volta inteira afasta quem está perto. Com Energia o anel fica: dentro dele o golpe comum em preparo se cala. */
    private static void ring(ServerPlayer sp, ServerLevel lvl, Run r, int step) {
        Vec3 c = sp.position();
        double turnAt = step / 6.0 * Math.PI * 2;
        for (int i = 0; i < 6; i++) put(lvl, r.move.dust(1.2f), c.add(turn(r.dir, turnAt + i * 0.17).scale(2.8)).add(0, 0.9, 0), 1, 0.04);
        if (step == 0) sound(lvl, c, OhmSounds.CLAW_WHOOSH.get(), 1f, 0.9f);
        for (LivingEntity e : near(sp, c, 4.2)) {
            Vec3 to = flat(e.position().subtract(c));
            if (to.length() - e.getBbWidth() / 2 > 3.2 || Math.abs(e.getY() - c.y) > 2 || !once(r, e)) continue;
            wound(sp, r, e, 6f, 14, to, 0.9);
        }
        if (step != 5 || !r.power) return;
        sound(lvl, c, OhmSounds.PULSE_MUFFLED.get(), 1f, 0.7f);
        Set<Integer> hushed = new HashSet<>();
        for (int k = 0; k <= 60; k += 4) later(sp, k, (p, l) -> {
            circle(l, r.move.dust(1f), c.add(0, 0.12, 0), 3.6);
            for (LivingEntity e : near(p, c, 4.6)) {
                if (flat(e.position().subtract(c)).length() > 3.6 + e.getBbWidth() / 2) continue;
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 15, 1, false, false));
                if (e instanceof Poised q && q.winding() && hushed.add(e.getId())) { q.interrupt(); q.addPosture(8); } // uma vez por inimigo; o vermelho não para
            }
        });
    }

    // ------------------------------------------------------------------ Punhos do Fundidor
    /** As duas mãos juntas: pouca ferida, muita postura. Com Energia o golpe assenta como metal quente e parte logo depois. */
    private static void mould(ServerPlayer sp, ServerLevel lvl, Run r) {
        Vec3 at = sp.position().add(r.dir.scale(1.4)).add(0, 1.1, 0);
        sound(lvl, at, SoundEvents.ANVIL_LAND, 0.5f, 1.3f);
        put(lvl, ParticleTypes.LAVA, at, 4, 0.2);
        put(lvl, r.move.dust(1.3f), at, 14, 0.35);
        for (LivingEntity e : near(sp, sp.position(), 3.6)) {
            Vec3 to = flat(e.position().subtract(sp.position()));
            double gap = to.length() - e.getBbWidth() / 2;
            if (gap > 2.5 || Math.abs(e.getY() - sp.getY()) > 2 || gap > 0.5 && to.normalize().dot(r.dir) < 0.6 || !sp.hasLineOfSight(e)) continue;
            wound(sp, r, e, 5f, 40, r.dir, 0.3);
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
        if (Technique.art(sp, e, damage) && push > 0) shove(e, away, push);
        if (e instanceof Poised p) p.addPosture(posture);
        put(sp.serverLevel(), ParticleTypes.CRIT, e.getBoundingBox().getCenter(), 8, 0.3);
    }

    /** Empurrão que respeita a resistência da criatura: chefe não sai do lugar. */
    private static void shove(LivingEntity e, Vec3 way, double power) {
        double k = power * (1 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        if (k <= 0.01 || way.lengthSqr() < 1e-6) return;
        Vec3 v = way.normalize().scale(k);
        e.setDeltaMovement(v.x, Math.max(e.getDeltaMovement().y, e.onGround() ? 0.12 : 0), v.z);
        e.hurtMarked = true;
    }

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

    private static void circle(ServerLevel lvl, ParticleOptions p, Vec3 c, double r) {
        int n = (int) Math.round(r * 12);
        for (int i = 0; i < n; i++) { double a = Math.PI * 2 * i / n; put(lvl, p, c.add(Math.cos(a) * r, 0.05, Math.sin(a) * r), 1, 0.02); }
    }

    private static void arc(ServerLevel lvl, ParticleOptions p, Vec3 c, Vec3 dir, double r, double half) {
        for (double a = -half; a <= half; a += 0.1) put(lvl, p, c.add(turn(dir, a).scale(r)), 1, 0.03);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) cancel(sp);
        readyAt.remove(event.getEntity().getUUID());
    }
}
