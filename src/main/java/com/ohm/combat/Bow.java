package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.compat.EpicFightServer;
import com.ohm.entity.Devorador;
import com.ohm.net.Payloads;
import com.ohm.progress.Arts;
import com.ohm.progress.Family;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Arco da Mata (0.10.4, orientação 026). O cliente só diz que o ataque desceu, subiu ou foi cancelado e para onde a mira aponta
 * ({@link Spells#aim}); a tensão, o vigor, a flecha e o que ela toca são do servidor.
 *
 * <p><b>Uma trajetória só.</b> O ponto sob a mira é achado a partir dos olhos; a flecha parte do arco, cai com a gravidade, passa
 * por esse ponto e para no primeiro obstáculo. O desenho do cliente repete a mesma conta com os mesmos números. Não há flecha do
 * Minecraft: nada a recolher, nada a gastar da bolsa.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Bow {
    /** Ticks até a tensão plena, tensão mínima de um toque, validade da Fenda e limite de quem segura sem soltar. */
    public static final int FULL = 14, QUICK = 4, CRACK_FOR = 80, HOLD = 100;
    /** Vigor do tiro mais curto e do pleno. O da Fenda está no perfil (Costs.art) e entra no lugar destes. */
    public static final float LOW = 7, HIGH = 13;
    /** Valores de partida: dano, postura e blocos por tick, do tiro curto ao pleno. */
    private static final double[] DAMAGE = {4, 8.5}, POSTURE = {5, 14}, SPEED = {1.7, 3.0};
    private static final double SIGHT = 40, GRAVITY = 0.05, HEAVY = 0.16;
    private static final int LIFE = 50, STUCK = 40;
    /** Números fixos dos desenhos de cada pessoa: o novo substitui o anterior. */
    private static final int DRAW_MARK = -200_000_000, KNEE_MARK = -210_000_000;
    private static final net.minecraft.resources.ResourceLocation SLOW = OhmMod.id("arco_tensao");

    /** Alturas dos clipes da mira, em graus para cima (tools/anim/arco.py, FAIXAS): arco, antebraços e corda inclinam com o tiro. */
    private static final int[] BANDS = {-60, -40, -20, 0, 20, 40, 60};

    /** Faixa da mira de agora; fica na que está enquanto o desvio não passar bem do meio do caminho, para não tremer na divisa. */
    private static int band(ServerPlayer sp, int was) {
        float up = -sp.getXRot();
        if (was >= 0 && Math.abs(up - BANDS[was]) < 14) return was;
        int best = 0;
        for (int i = 1; i < BANDS.length; i++) if (Math.abs(up - BANDS[i]) < Math.abs(up - BANDS[best])) best = i;
        return best;
    }

    private static void body(ServerPlayer sp, String clip, int band) { EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/arco_mata_" + clip + "_" + band); }

    private static final class Draw {
        int start;
        /** Faixa do corpo e o tick da última troca. */
        int band, turned;
        final ResourceKey<Level> dim;
        final int way;
        boolean loose;
        /** Desvio de Eixo pedido durante a tensão: a direção do primeiro trecho. */
        Vec3 knee, last;
        int still;
        Draw(ServerPlayer sp) { start = now(sp); dim = sp.level().dimension(); way = Arts.way(sp, Family.ARCO); last = sp.position(); band = band(sp, -1); }
    }

    private static final class Arrow {
        final UUID owner;
        final ServerLevel level;
        final int way;
        /** Quando saiu. Suspensa, ela não envelhece: ao soltar, o nascimento anda junto. */
        int born, heldAt = -1;
        final double tension, damage, posture, gravity;
        /** Segundo Guardado: só uma vez por flecha, e a pancada sai mais pesada. */
        boolean kept;
        final boolean crack, aid, fine, axis;
        /** A carga do enlace com que saiu ({@link Bond#charge}); 0 sem carga. */
        final int bond;
        /** Peso Suspenso: a massa viaja com ela e cai onde ela parar. */
        boolean mass;
        /** Tiro rente da corrida ({@link Quiver}): prende o passo de quem recebe. */
        boolean snare;
        /** Flecha do lado, no leque do F: fere, mas o apoio conta uma vez só. */
        boolean extra;
        int id, turnAt = -1;
        boolean bent;
        Vec3 at, speed, to;
        Arrow(ServerPlayer sp, double tension, double damage, double posture, double gravity, boolean crack, boolean aid, boolean axis) {
            owner = sp.getUUID(); level = sp.serverLevel(); born = now(sp); id = SpellFx.next(); way = Arts.way(sp, Family.ARCO);
            this.tension = tension; this.damage = damage; this.posture = posture; this.gravity = gravity; this.crack = crack; this.aid = aid; this.axis = axis;
            fine = Arts.refined(sp, Family.ARCO);
            bond = aid ? 0 : Bond.charge(sp);
        }
    }

    private static final Map<UUID, Draw> draws = new HashMap<>();
    private static final List<Arrow> arrows = new ArrayList<>();
    /** Algo em voo, para quem prevê o caminho: lugar, velocidade por tick, queda, o que sobra da velocidade no ar e na água, e o empurrão próprio. */
    public record Flight(Vec3 at, Vec3 speed, double fall, double dry, double wet, double push) {}
    /** 0.10.41: as flechas soltas por aqui não são entidades; os chefes perguntam por elas ({@code entity/Cacada}). */
    public static List<Flight> flights(net.minecraft.world.level.Level lvl, net.minecraft.world.phys.AABB near) {
        List<Flight> l = new ArrayList<>();
        for (Arrow a : arrows) if (a.level == lvl && a.heldAt < 0 && near.contains(a.at)) l.add(new Flight(a.at, a.speed, a.gravity, 1, 1, 0));
        return l;
    }
    private static final Map<UUID, Integer> readyAt = new HashMap<>(), crackAt = new HashMap<>(), crackUntil = new HashMap<>();
    /** Uma flecha está ferindo agora: o golpe não é da arma que estiver na mão. */
    private static boolean landing;

    private Bow() {}

    /** Esquece a recarga ({@link Fresh}). Verdadeiro se havia alguma guardada. */
    static boolean fresh(ServerPlayer sp) { return crackAt.remove(sp.getUUID()) != null; }

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }
    public static boolean wields(Arms.Profile p) { return p != null && p.art() == Arms.Art.FENDA; }
    static boolean active(ServerPlayer sp) { return draws.containsKey(sp.getUUID()); }
    public static boolean landing() { return landing; }
    /** Fere com o que voa, e não com a arma que estiver na mão: a flecha daqui e a lança arremessada ({@link Javelin}). Verdadeiro se entrou. */
    static boolean lands(ServerPlayer sp, LivingEntity e, float damage) {
        landing = true;
        try { return Technique.art(sp, e, damage); } finally { landing = false; }
    }
    static boolean cracked(ServerPlayer sp) { return crackUntil.getOrDefault(sp.getUUID(), -1) >= now(sp); }
    private static double mix(double[] v, double k) { return v[0] + (v[1] - v[0]) * k; }

    /** Tensão de agora, limitada pelo vigor que há para pagá-la. */
    private static double tension(ServerPlayer sp, Draw d) {
        double k = Math.min(1, Math.max(QUICK, (now(sp) - d.start) * (Manifest.quick(sp) ? 2 : 1)) / (double) FULL);
        float v = EpicFightServer.stamina100(sp);
        return v < 0 || cracked(sp) ? k : Math.max(0, Math.min(k, (v - LOW) / (HIGH - LOW)));
    }

    // ------------------------------------------------------------------ pedidos
    /** Tecla de ataque com o arco na mão: 1 desceu, 0 subiu, 2 a guarda desfez. */
    public static void key(ServerPlayer sp, int what) {
        Draw d = draws.get(sp.getUUID());
        if (what == 0) { if (d != null) d.loose = true; return; }
        if (what == 2) { if (d != null) relax(sp); return; }
        if (d == null && wields(Arms.of(sp.getMainHandItem())) && sp.isAlive() && Clash.open(sp) && !Arms.scripted(sp) && answer(sp)) return; // 0.10.25: resposta ao aparo
        if (d != null || !wields(Arms.of(sp.getMainHandItem())) || !sp.isAlive() || !Field.allowed(sp) || com.ohm.campaign.Talk.busy(sp) || Arms.scripted(sp)) return;
        if (Quiver.key(sp)) return; // 0.10.37: leque na esquiva, tiro rente na corrida, rajada no salto
        if (now(sp) < readyAt.getOrDefault(sp.getUUID(), 0) || Vigor.guarding(sp) || EpicFightServer.dodging(sp)) return;
        float v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < (cracked(sp) ? Arms.ARCO.costs().art() : LOW)) { Journey.say(sp, 1, "", "ohm.dica.sem_vigor"); return; }
        d = new Draw(sp);
        d.start -= Quiver.head(sp);
        draws.put(sp.getUUID(), d);
        slow(sp, d.way == 1 ? -0.05 : -0.2);
        body(sp, "tensao", d.band);
        sound(sp.serverLevel(), sp.position(), OhmSounds.extra("arco_tensao"), 0.8f, 1f);
    }

    /** G: a próxima flecha leva a Fenda. O vigor só sai no disparo. */
    static void prepare(ServerPlayer sp) {
        if (!Field.allowed(sp) || com.ohm.campaign.Talk.busy(sp) || Support.active(sp) || cracked(sp) || now(sp) < crackAt.getOrDefault(sp.getUUID(), 0)) return;
        float v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < Arms.ARCO.costs().art()) { Journey.say(sp, 1, "", "ohm.dica.sem_vigor"); return; }
        crackUntil.put(sp.getUUID(), now(sp) + CRACK_FOR);
        sound(sp.serverLevel(), sp.position(), OhmSounds.extra("latao_encaixe"), 0.6f, 1.3f);
    }

    /** Desvio de Eixo durante a tensão: prende o primeiro trecho; a mira livre passa a ser a do segundo. */
    static boolean knee(ServerPlayer sp) {
        Draw d = draws.get(sp.getUUID());
        if (d == null) return false;
        d.knee = d.knee == null ? Spells.dir(sp) : null; // de novo: solta o vértice
        return true;
    }

    // ------------------------------------------------------------------ tensão
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        Quiver.tick(sp);
        if (draws.isEmpty() && crackUntil.isEmpty()) return;
        Draw d = draws.get(sp.getUUID());
        boolean crack = cracked(sp), held = wields(Arms.of(sp.getMainHandItem()));
        if (!crack || !held && !Support.active(sp)) crackUntil.remove(sp.getUUID());
        if (d == null) {
            if (crack && held && now(sp) % 2 == 0) draw(sp, 0, true, 0);
            return;
        }
        int t = now(sp) - d.start;
        if (!held || !sp.isAlive() || sp.level().dimension() != d.dim || com.ohm.campaign.Talk.busy(sp) || Vigor.guarding(sp) || EpicFightServer.dodging(sp) || sp.hurtTime >= 9 || t > HOLD) { relax(sp); return; }
        d.still = sp.position().distanceToSqr(d.last) < 1e-4 ? d.still + 1 : 0;
        d.last = sp.position();
        double k = tension(sp, d);
        if (t == FULL && k >= 1) sound(sp.serverLevel(), sp.position(), OhmSounds.extra("arco_tensao"), 0.45f, 1.7f); // a pena vibra
        if (t == 8) slow(sp, Numbers.DRAW_SLOW[d.way]);
        if (t >= 6 && t - d.turned >= 3) { // a mira subiu ou desceu: o corpo troca de altura com a corda já puxada
            int b = band(sp, d.band);
            if (b != d.band) { d.band = b; d.turned = t; body(sp, "mira", b); }
        }
        if (t % 2 == 0) draw(sp, k, crack, d.way);
        if (d.knee != null && t % 3 == 0) preview(sp, d);
        if (d.loose && t <= QUICK + 1 && !crack && d.knee == null && Quiver.limb(sp)) { // alguém colado e um toque rápido: a madeira bate
            draws.remove(sp.getUUID());
            slow(sp, 0);
            clean(sp);
            readyAt.put(sp.getUUID(), now(sp) + 9);
            return;
        }
        if (d.loose && t >= QUICK) fire(sp, d, k, crack);
    }

    private static void draw(ServerPlayer sp, double k, boolean crack, int way) { WeaponFx.mark(sp.serverLevel(), sp.position(), WeaponFx.DRAW, Arms.ARCO, way, DRAW_MARK - sp.getId(), sp.getId(), k, crack ? 1 : 0); }

    /** Solta a corda sem disparo nem cobrança. */
    private static void relax(ServerPlayer sp) {
        if (draws.remove(sp.getUUID()) == null) return;
        slow(sp, 0);
        clean(sp);
        if (sp.isAlive() && wields(Arms.of(sp.getMainHandItem())) && !EpicFightServer.dodging(sp)) EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/arco_mata_relaxa");
        readyAt.put(sp.getUUID(), now(sp) + 4);
    }

    private static void clean(ServerPlayer sp) {
        for (int i = 0; i < 2; i++) WeaponFx.end(sp.serverLevel(), sp.position(), KNEE_MARK - i * 5_000_000 - sp.getId());
        WeaponFx.end(sp.serverLevel(), sp.position(), DRAW_MARK - sp.getId());
    }

    private static void slow(ServerPlayer sp, double part) {
        var a = sp.getAttribute(Attributes.MOVEMENT_SPEED);
        if (a == null) return;
        if (part == 0) a.removeModifier(SLOW);
        else a.addOrUpdateTransientModifier(new AttributeModifier(SLOW, part, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    private static void fire(ServerPlayer sp, Draw d, double k, boolean crack) {
        draws.remove(sp.getUUID());
        slow(sp, 0);
        clean(sp);
        float cost = crack ? Arms.ARCO.costs().art() : (float) (LOW + (HIGH - LOW) * k), v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < cost - 0.01f) { // o vigor sumiu durante a tensão (golpe recebido): nada sai, nada é cobrado
            Journey.say(sp, 1, "", "ohm.dica.sem_vigor");
            EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/arco_mata_relaxa");
            return;
        }
        Vigor.spend(sp, cost);
        com.ohm.yard.Report.swing(sp);
        if (crack) {
            crackUntil.remove(sp.getUUID());
            crackAt.put(sp.getUUID(), now(sp) + Arms.ARCO.costs().cool());
            PacketDistributor.sendToPlayer(sp, new Payloads.Cine("espera:" + Arms.ARCO.costs().cool()));
        }
        boolean firm = d.way == 2 && k >= 1 && sp.onGround() && d.still >= 3; // Prego de freixo: tensão plena e pés firmes
        double posture = mix(POSTURE, k) * (d.way == 2 && !firm ? 1 : Numbers.SHOT_POSTURE[d.way]);
        boolean timed = !firm && k >= 1 && Quiver.timed(sp, now(sp) - d.start - FULL); // a corda acabou de encher
        if (timed) posture *= 1.35;
        readyAt.put(sp.getUUID(), now(sp) + (timed ? 6 : (int) Math.round(7 + 5 * k)) + (firm ? Numbers.NAIL_REST : 0));
        if (firm) slowFor(sp, 14);
        body(sp, "solta", band(sp, d.band));
        launch(sp, k, mix(DAMAGE, k), posture, crack, false, d.knee);
    }

    /** Resposta ao aparo (0.10.25): o arco já está de lado, a corda corre meia medida e a flecha curta sai na abertura. Falso sem vigor: a abertura fica. */
    static boolean answer(ServerPlayer sp) {
        float v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < LOW || Avesso.barred(sp)) return false;
        // 0.10.27: a abertura dispensa a tensão, não as outras regras do disparo
        if (!sp.isAlive() || !Field.allowed(sp) || com.ohm.campaign.Talk.busy(sp) || Arms.scripted(sp) || Support.active(sp) || active(sp) || EpicFightServer.dodging(sp) || Juggle.in(sp) || now(sp) < readyAt.getOrDefault(sp.getUUID(), 0)) return false;
        Clash.decided(sp);
        Vigor.spend(sp, LOW);
        com.ohm.yard.Report.swing(sp);
        readyAt.put(sp.getUUID(), now(sp) + 9);
        body(sp, "solta", band(sp, 0));
        launch(sp, 0.55, mix(DAMAGE, 0.75), mix(POSTURE, 1), false, false, null);
        return true;
    }

    /** Recuperação paga com o corpo: passo curto por alguns ticks. */
    static void slowFor(ServerPlayer sp, int ticks) { sp.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, ticks, 2, false, false)); }

    // ------------------------------------------------------------------ flecha
    /** Lugar da flecha na corda: à esquerda do rosto, no braço estendido; nunca dentro de uma parede. */
    private static Vec3 nock(ServerPlayer sp, Vec3 d) {
        Vec3 eye = sp.getEyePosition(), want = eye.add(d.scale(0.75)).add(Spells.right(d).scale(-0.24)).add(0, -0.12, 0), at = Spells.wall(sp, eye, want);
        return at.distanceToSqr(want) < 1e-6 ? want : eye.lerp(at, 0.7);
    }

    /** O que está sob a mira, visto dos olhos: a primeira criatura ou o primeiro bloco. */
    static Vec3 sight(ServerPlayer sp, Vec3 d, double far) {
        Vec3 eye = sp.getEyePosition(), end = Spells.wall(sp, eye, eye.add(d.scale(far)));
        List<LivingEntity> seen = Spells.along(sp, eye, end, 0.15);
        return seen.isEmpty() ? end : Spells.touch(seen.get(0), eye, end);
    }

    /** Velocidade que leva de {@code a} a {@code b}, caindo {@code g} por tick, com {@code speed} blocos por tick no caminho reto. */
    static Vec3 cast(Vec3 a, Vec3 b, double speed, double g) {
        double n = Math.max(1, a.distanceTo(b) / speed);
        return b.subtract(a).scale(1 / n).add(0, g * (n - 1) / 2, 0);
    }

    private static Vec3 vertex(ServerPlayer sp, Vec3 knee) {
        Vec3 eye = sp.getEyePosition(), end = Spells.wall(sp, eye, eye.add(knee.scale(5)));
        return end.subtract(knee.scale(Math.min(0.5, end.distanceTo(eye) / 2)));
    }

    /** Mostra os dois trechos enquanto a corda está puxada: o que se vê é o que sai. */
    private static void preview(ServerPlayer sp, Draw d) {
        Vec3 dir = Spells.dir(sp), s = nock(sp, d.knee), v = vertex(sp, d.knee), way = limit(v.subtract(s).normalize(), sight(sp, dir, SIGHT).subtract(v).normalize());
        Vec3 end = Spells.wall(sp, v, v.add(way.scale(8)));
        WeaponFx.mark(sp.serverLevel(), v, WeaponFx.LINK, Arms.ARCO, 0, KNEE_MARK - sp.getId(), s, v);
        WeaponFx.mark(sp.serverLevel(), v, WeaponFx.LINK, Arms.ARCO, 0, KNEE_MARK - 5_000_000 - sp.getId(), v, end);
    }

    /** {@code b} a no máximo 45 graus de {@code a}. As duas têm tamanho 1. */
    static Vec3 limit(Vec3 a, Vec3 b) {
        double c = a.dot(b), max = Math.PI / 4;
        if (c >= Math.cos(max)) return b;
        Vec3 side = b.subtract(a.scale(c));
        side = side.lengthSqr() < 1e-6 ? Spells.right(a) : side.normalize();
        return a.scale(Math.cos(max)).add(side.scale(Math.sin(max)));
    }

    /** Flecha dos momentos de {@link Quiver}: sai para {@code d}, sem tensão nem Fenda. */
    static void loose(ServerPlayer sp, Vec3 d, double k, double damage, double posture, boolean snare) { launch(sp, d, k, damage, posture, false, false, null).snare = snare; }

    private static void launch(ServerPlayer sp, double k, double damage, double posture, boolean crack, boolean aid, Vec3 knee) { launch(sp, Spells.dir(sp), k, damage, posture, crack, aid, knee); }

    private static Arrow launch(ServerPlayer sp, Vec3 d, double k, double damage, double posture, boolean crack, boolean aid, Vec3 knee) {
        boolean heavy = !aid && Aethr.fall(sp), axis = !aid && Aethr.axis(sp);
        Vec3 from = nock(sp, knee != null && axis ? knee : d);
        double speed = mix(SPEED, k) * (heavy ? 0.6 : 1), g = heavy ? HEAVY : GRAVITY;
        Vec3 to = sight(sp, d, heavy ? 14 : SIGHT);
        Arrow a = new Arrow(sp, k, damage, posture * (heavy ? 1.5 : 1), g, crack, aid, axis);
        a.at = from;
        a.mass = heavy;
        if (knee != null && axis) { // o vértice já estava escolhido: a dobra sai sozinha
            Vec3 v = vertex(sp, knee);
            a.turnAt = Math.max(1, (int) Math.ceil(from.distanceTo(v) / speed));
            a.speed = v.subtract(from).scale(1.0 / a.turnAt).add(0, g * (a.turnAt - 1) / 2, 0);
            a.to = to;
        } else a.speed = cast(from, to, speed, g);
        arrows.add(a);
        ServerLevel lvl = sp.serverLevel();
        WeaponFx.send(lvl, from, WeaponFx.SHOT, Arms.ARCO, a.way, from, a.speed.normalize(), k, crack ? 1 : 0);
        fly(a);
        sound(lvl, from, OhmSounds.swing(Arms.ARCO.preset()), 0.9f, (float) (1.25 - 0.3 * k));
        return a;
    }

    private static void fly(Arrow a) { WeaponFx.mark(a.level, a.at, WeaponFx.FLY, Arms.ARCO, a.way, a.id, a.at, a.speed, a.gravity, LIFE - (a.level.getServer().getTickCount() - a.born), a.tension, a.crack ? 1 : 0, 1); }
    private static void rest(Arrow a, Vec3 at) {
        WeaponFx.end(a.level, at, a.id);
        WeaponFx.mark(a.level, at, WeaponFx.FLY, Arms.ARCO, a.way, SpellFx.next(), at, a.speed, 0, STUCK, a.tension, 0, 0);
    }

    /** Segunda ordem do Desvio de Eixo: a flecha que ainda voa muda de direção uma vez. */
    static boolean bend(ServerPlayer sp) {
        for (int i = arrows.size() - 1; i >= 0; i--) {
            Arrow a = arrows.get(i);
            if (!free(a, sp)) continue;
            turn(sp, a, sight(sp, Spells.dir(sp), SIGHT));
            return true;
        }
        return false;
    }

    /** Segundo Guardado: para no ar a última flecha que ainda voa. Devolve o lugar dela, ou null. */
    static Vec3 hold(ServerPlayer sp) {
        for (int i = arrows.size() - 1; i >= 0; i--) {
            Arrow a = arrows.get(i);
            if (!a.owner.equals(sp.getUUID()) || a.aid || a.kept || now(sp) - a.born < 3) continue;
            a.kept = true;
            a.heldAt = now(sp);
            WeaponFx.end(a.level, a.at, a.id);
            a.id = SpellFx.next();
            WeaponFx.mark(a.level, a.at, WeaponFx.FLY, Arms.ARCO, a.way, a.id, a.at, a.speed, 0, 44, a.tension, a.crack ? 1 : 0, 0);
            return a.at;
        }
        return null;
    }

    /** Solta o que estava suspenso, no mesmo rumo. */
    static void release(ServerPlayer sp) {
        for (Arrow a : arrows) if (a.heldAt >= 0 && a.owner.equals(sp.getUUID())) {
            a.born += now(sp) - a.heldAt;
            a.heldAt = -1;
            WeaponFx.end(a.level, a.at, a.id);
            a.id = SpellFx.next();
            fly(a);
        }
    }

    static boolean bendable(ServerPlayer sp) {
        for (Arrow a : arrows) if (free(a, sp)) return true;
        return false;
    }
    /** Esta flecha ainda aceita uma dobra dada na hora? */
    private static boolean free(Arrow a, ServerPlayer sp) { return a.owner.equals(sp.getUUID()) && a.axis && !a.bent && a.heldAt < 0 && a.turnAt < 0 && now(sp) - a.born >= 1; }
    /** Há uma que vai dobrar sozinha, no vértice escolhido com a corda puxada. */
    static boolean turning(ServerPlayer sp) {
        for (Arrow a : arrows) if (a.owner.equals(sp.getUUID()) && a.axis && !a.bent && a.turnAt >= 0) return true;
        return false;
    }

    /** Dobra no lugar em que a flecha está: mesma velocidade, mesmo tempo de voo restante. */
    private static void turn(ServerPlayer sp, Arrow a, Vec3 to) {
        a.bent = true;
        a.turnAt = -1;
        Vec3 was = a.speed.normalize(), want = to.subtract(a.at);
        a.speed = limit(was, want.lengthSqr() < 0.01 ? was : want.normalize()).scale(a.speed.length());
        WeaponFx.end(a.level, a.at, a.id);
        a.id = SpellFx.next();
        fly(a);
        Aethr.bent(sp, a.at);
    }

    @SubscribeEvent
    public static void world(ServerTickEvent.Post event) {
        if (arrows.isEmpty()) return;
        MinecraftServer server = event.getServer();
        for (Arrow a : new ArrayList<>(arrows)) {
            ServerPlayer sp = server.getPlayerList().getPlayer(a.owner);
            int age = server.getTickCount() - a.born;
            if (sp == null || !sp.isAlive() || sp.level() != a.level || age >= LIFE && a.heldAt < 0) { arrows.remove(a); WeaponFx.end(a.level, a.at, a.id); continue; }
            if (a.heldAt >= 0) { if (server.getTickCount() - a.heldAt > 60) release(sp); continue; }
            if (a.turnAt >= 0 && age >= a.turnAt) turn(sp, a, a.to);
            if (!step(sp, a)) arrows.remove(a);
        }
    }

    /** Um tick de voo. Falso: tocou alguma coisa. */
    private static boolean step(ServerPlayer sp, Arrow a) {
        Vec3 next = a.at.add(a.speed), end = Spells.wall(sp, a.at, next);
        List<LivingEntity> hit = Spells.along(sp, a.at, end, 0.12);
        if (!hit.isEmpty()) { strike(sp, a, hit.get(0), Spells.touch(hit.get(0), a.at, end)); return false; }
        if (end.distanceToSqr(next) > 1e-6) {
            rest(a, end);
            if (!a.aid) { Aethr.landed(sp, end, a.axis && a.bent, a.mass); Manifest.touch(sp, end, null); }
            var block = a.level.getBlockState(net.minecraft.core.BlockPos.containing(end.add(a.speed.normalize().scale(0.05))));
            if (!block.isAir()) a.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, block), end.x, end.y, end.z, 5, 0.05, 0.05, 0.05, 0.02);
            sound(a.level, end, OhmSounds.impact(Arms.ARCO.preset()), 0.5f, 0.8f);
            return false;
        }
        a.at = next;
        a.speed = a.speed.add(0, -a.gravity, 0);
        return true;
    }

    /** Chefe com a carapaça fechada: a Fenda não entra. Criatura comum não tem carapaça que a pare. */
    private static boolean closed(LivingEntity e) {
        if (e instanceof Devorador d) return !d.exposed();
        return Spells.heavy(e) && e instanceof Poised p && !p.exposed();
    }

    private static void strike(ServerPlayer sp, Arrow a, LivingEntity e, Vec3 on) {
        ServerLevel lvl = a.level;
        Vec3 way = a.speed.normalize();
        WeaponFx.end(lvl, on, a.id);
        boolean shut = a.crack && closed(e);
        if (a.crack) {
            WeaponFx.send(lvl, on, WeaponFx.SPLIT, Arms.ARCO, a.way, on, way, shut ? 0 : 1);
            sound(lvl, on, shut ? net.minecraft.sounds.SoundEvents.SHIELD_BLOCK : OhmSounds.extra("arco_fenda"), 0.9f, shut ? 1.4f : 1f);
        }
        if (shut) { // desvia à vista: a flecha resvala e cai
            Vec3 off = way.scale(-0.25).add(Spells.right(way).scale(0.35)).add(0, 0.2, 0);
            WeaponFx.mark(lvl, on, WeaponFx.FLY, Arms.ARCO, a.way, SpellFx.next(), on, off, 0.08, 10, a.tension, 0, 1);
            Journey.say(sp, 1, "", "ohm.dica.arco.fechada");
            return;
        }
        float bar = (float) (a.posture * (a.kept ? 1.4 : 1) + (a.crack ? 18 : 0));
        if (!a.aid && Manifest.caught(sp, e, (float) a.damage, bar, way, 0)) return; // 0.10.8: Aethr a parou antes de ferir
        boolean in, opened = e instanceof Devorador || e instanceof Poised q && (q.exposed() || q.winding());
        Contacts.fresh(e); // duas flechas curtas seguidas valem as duas; a proteção da própria criatura (carapaça, aparição, troca de fase) fica
        in = lands(sp, e, a.tension >= 1 && !a.aid ? Breach.afar(sp, e, (float) a.damage) : (float) a.damage); // 0.10.54: a flecha cheia rompe quem está quebrado
        if (in) WeaponFx.send(lvl, on, WeaponFx.HIT, Arms.ARCO, a.way, on, way, a.tension >= 1 ? 1 : 0, sp.getId(), e.getId(), sp.tickCount, com.ohm.creature.Matter.of(e).ordinal());
        sound(lvl, on, OhmSounds.impact(Arms.ARCO.preset()), 0.9f, (float) (1.1 - 0.2 * a.tension));
        if (e instanceof Poised p) {
            if (a.crack) p.interrupt();
            p.addPosture(bar);
        } else if (a.crack && e instanceof Devorador d) d.breakPosture(24); // exposto: a abertura dura um pouco mais
        if (in && a.snare && !Spells.heavy(e)) e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 36, 2, false, false));
        if (in && opened && a.crack && a.fine) { // Pena de retorno: só na abertura, uma vez por Fenda
            Vigor.restore(sp, 2);
            WeaponFx.node(sp, on);
            sound(sp.serverLevel(), sp.position(), OhmSounds.extra("arco_tensao"), 0.4f, 1.9f);
        }
        if (in && a.crack && e.isAlive() && Arms.ARCO.is(sp.getMainHandItem())) Encore.open(sp, Arms.ARCO, on, 1, e.getId());
        if (in && !a.aid) { Aethr.landed(sp, on, a.axis && a.bent, a.mass); Manifest.touch(sp, on, e); Bond.hit(sp, e, a.bond); }
        if (in && a.aid && !a.extra) {
            com.ohm.campaign.Guild.supported(sp);
            com.ohm.yard.Yard.supported(sp);
            Arts.supported(sp, Family.ARCO, e);
        }
    }

    // ------------------------------------------------------------------ F · Disparo de recuo
    /**
     * Chamado por {@link Support} no contato. 0.10.41: no aparo, uma flecha cheia no centro do corpo de quem bateu, sem sair do lugar;
     * na esquiva, três em leque e um passo para trás que respeita parede e beirada.
     */
    static void support(ServerPlayer sp, Arms.Profile arm, Backup.Way way, LivingEntity own) {
        if (way == Backup.Way.PARRY) {
            Vec3 d = own == null ? Spells.dir(sp) : own.getBoundingBox().getCenter().add(0, own.getBbHeight() * 0.15, 0).subtract(sp.getEyePosition()).normalize();
            launch(sp, d, 0.85, arm.aid().damage() * 1.4, arm.aid().posture() * 2.4, false, true, null);
            return;
        }
        for (int i = -1; i <= 1; i++) launch(sp, Spells.dir(sp).yRot((float) Math.toRadians(i * 11)), 0.35, arm.aid().damage() * (i == 0 ? 1 : 0.6), arm.aid().posture() * (i == 0 ? 1 : 0.5), false, true, null).extra = i != 0;
        Vec3 back = Vec3.directionFromRotation(0, sp.getYRot()).scale(-1);
        double far = room(sp, back, 1.8);
        if (far < 0.3) return;
        sp.setDeltaMovement(back.x * far * 0.36, sp.onGround() ? 0.1 : sp.getDeltaMovement().y, back.z * far * 0.36);
        sp.hurtMarked = true;
        Vec3 dust = sp.position().add(back.scale(0.4));
        sp.serverLevel().sendParticles(ParticleTypes.CLOUD, dust.x, dust.y + 0.05, dust.z, 5, 0.2, 0.02, 0.2, 0.01);
    }

    /** Quanto se pode andar nesta direção sem bater nem sair do chão, até {@code max}. */
    static double room(ServerPlayer sp, Vec3 way, double max) {
        double free = 0;
        for (double s = 0.25; s <= max + 1e-6; s += 0.25) {
            Vec3 off = way.scale(s), foot = sp.position().add(off);
            if (!sp.level().noCollision(sp, sp.getBoundingBox().move(off).move(0, 0.05, 0))) break;
            if (Spells.wall(sp, foot.add(0, 0.3, 0), foot.add(0, -1.3, 0)).y <= foot.y - 1.29) break;
            free = s;
        }
        return free;
    }

    // ------------------------------------------------------------------ fim
    /** Encerra tudo deste jogador: corda, preparo e flechas em voo. */
    public static void cancel(ServerPlayer sp) {
        relax(sp);
        crackUntil.remove(sp.getUUID());
        for (Arrow a : new ArrayList<>(arrows)) if (a.owner.equals(sp.getUUID())) { arrows.remove(a); WeaponFx.end(a.level, a.at, a.id); }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) cancel(sp);
        UUID id = event.getEntity().getUUID();
        readyAt.remove(id);
        crackAt.remove(id);
        Quiver.forget(id);
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { draws.clear(); arrows.clear(); readyAt.clear(); crackAt.clear(); crackUntil.clear(); Quiver.clear(); }

    private static void sound(ServerLevel lvl, Vec3 at, SoundEvent s, float volume, float pitch) { lvl.playSound(null, at.x, at.y, at.z, s, SoundSource.PLAYERS, volume, pitch); }
}
