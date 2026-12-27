package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.compat.EpicFightServer;
import com.ohm.creature.Matter;
import com.ohm.creature.Rank;
import com.ohm.entity.Devorador;
import com.ohm.entity.Dorso;
import com.ohm.entity.Garca;
import com.ohm.entity.Javali;
import com.ohm.entity.Rastejante;
import com.ohm.progress.Family;
import com.ohm.registry.OhmSounds;
import com.ohm.yard.Lab;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 0.10.25 (orientação 044): o choque do aparo azul perfeito, só na Arena com o estilo novo. {@link Strikes#feedback} já decidiu e pagou o aparo; daqui saem o
 * corpo que defende, o recuo dos dois, o som pela matéria e a única resposta ofensiva da abertura. Nada disto fere, gasta ou conta para o Enlace.
 *
 * <p>O recuo é curto, em poucos ticks e na horizontal: o do jogador é andado pelo cliente dele ({@code client/render/Clashes}), o da criatura por
 * {@link #world}. Os dois respeitam parede e beirada, e a distância final nunca passa do alcance da resposta desta arma. Criatura nova: uma linha em
 * {@link #recoil}.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Clash {
    /** Tempo em que outro aparo ainda é da mesma troca de golpes: o recuo e a pausa dos do meio são menores. */
    private static final int CHAIN = 34;
    /** Quanto dura a abertura para a resposta de quem não tem golpes próprios (arco, cajado, grimório, sino) e para a troca de arma. 0.10.27: é a mesma janela do golpe próprio, do Contragolpe e do apoio (F). */
    public static final int OPEN = 24;
    /** Quanto do recuo cai em cada tick: o corpo parte rápido e freia. */
    public static final double[] EASE = {0.30, 0.22, 0.16, 0.12, 0.09, 0.065, 0.045};
    private static final double MIDDLE = 0.42;
    /** 0.10.27: o recuo abre mais do que a arma alcança; a resposta cobre a diferença com uma entrada de no máximo isto. */
    private static final double LUNGE = 2.8;

    private static final class State { int at = -1000, count, side = -1, enterAt = -1, replyAt = -1, foe; boolean open; }
    private record Shove(LivingEntity foe, Vec3 way, int from) {}

    private static final Map<UUID, State> states = new HashMap<>();
    private static final List<Shove> shoves = new ArrayList<>();

    private Clash() {}

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }

    /** Recuo pleno em blocos: jogador e criatura. 0.10.27: maior dos dois lados, e o chefe também arrasta os pés. */
    private static double[] recoil(LivingEntity e) {
        Rank r = Rank.of(e);
        if (r == Rank.BOSS || e instanceof Devorador) return new double[] {2.70, 0.90};
        if (r == Rank.MINIBOSS) return new double[] {2.20, 1.20};
        if (e instanceof Garca) return new double[] {1.10, 2.30};
        if (e instanceof Javali) return new double[] {1.50, 1.90};
        if (e instanceof Dorso) return new double[] {1.70, 1.30};
        if (e instanceof Rastejante) return new double[] {0.90, 2.50};
        return new double[] {1.20, 1.90};
    }

    /** Até onde a resposta desta arma chega, contado da pele do inimigo: o recuo nunca abre mais do que isto. */
    private static double answer(Arms.Profile arm) {
        return switch (arm.family()) { case MANOPLA -> 1.9; case ADAGA -> 2.0; case ESPADA, CURVA -> 2.6; case MARTELO, MONTANTE, FOICE -> 3.0; case LANCA -> 3.6; default -> 4.2; };
    }

    /** Os gestos de aparo desta arma (tools/blender/gestos_aparo.py). */
    private static String clip(Arms.Profile arm) {
        Sample.Style s = Sample.style(arm);
        return s != null ? s.clip() : switch (arm.family()) { case ARCO -> "arco_mata"; case CAJADO -> "cajado_vidro"; case GRIMORIO -> "grimorio_margens"; case FOCO -> "foco_lanterna"; default -> null; };
    }

    /** Verdadeiro se o choque novo toma o lugar do som e das partículas antigas. */
    static boolean meet(ServerPlayer p, LivingEntity foe) { return meet(p, foe, null); }

    /** @param from 0.10.30: de onde vem a onda aparada. O choque nasce diante da pessoa, ela cede um passo e quem fez a onda, longe, não sai do lugar. */
    static boolean meet(ServerPlayer p, LivingEntity foe, Vec3 from_) {
        Arms.Profile arm = Arms.of(p.getMainHandItem());
        if (arm == null || !Lab.sample(p) || !Field.allowed(p) || p.getVehicle() != null) return false;
        int n = now(p);
        State s = states.computeIfAbsent(p.getUUID(), k -> new State());
        boolean same = n - s.at <= CHAIN && s.foe == foe.getId();
        s.count = same ? s.count + 1 : 1;
        Vec3 way = p.position().subtract(from_ == null ? foe.position() : from_).multiply(1, 0, 1);
        way = way.lengthSqr() < 1e-4 ? Vec3.directionFromRotation(0, p.getYRot()).scale(-1) : way.normalize();
        // O lado do primeiro vem de onde o golpe chega; os seguintes trocam de lado, e por isso dois aparos nunca repetem a pose.
        Vec3 look = Vec3.directionFromRotation(0, p.getYRot()), right = new Vec3(-look.z, 0, look.x);
        double from = right.dot(way.scale(-1));
        s.side = same ? -s.side : Math.abs(from) > 0.08 ? from > 0 ? 1 : -1 : foe.getId() % 2 == 0 ? 1 : -1;
        s.at = n;
        s.foe = foe.getId();
        s.open = true;

        int told = foe instanceof Rastejante r ? r.dueling() : -1; // o duelo diz se este é um golpe do meio ou o que fecha
        double[] far = from_ == null ? recoil(foe) : new double[] {0.7, 0};
        boolean big = far[0] >= 0.5;
        int weight = told >= 0 ? told : s.count > 1 ? 0 : big ? 2 : 1;
        double part = weight == 0 ? MIDDLE : 1;
        double mine = far[0] * part * (arm.great() ? 0.8 : arm.family() == Family.MANOPLA ? 0.6 : 1), theirs = far[1] * part;
        double gap = Math.max(0, p.position().subtract(foe.position()).horizontalDistance() - foe.getBbWidth() / 2), room = Math.max(0, answer(arm) + LUNGE - gap);
        if (from_ == null && mine + theirs > room) { double k = room / (mine + theirs); mine *= k; theirs *= k; }
        Vec3 back = way;
        if (arm.family() == Family.ADAGA) { // sai pela diagonal, para o flanco
            Vec3 across = new Vec3(-way.z, 0, way.x).scale(s.side);
            back = way.scale(0.72).add(across.scale(0.69)).normalize();
            mine = Math.min(2.0, Math.max(mine, Math.min(0.55, room + 0.3)));
        }
        mine = clear(p, back, mine); // o servidor decide onde o recuo acaba; o cliente só o anda
        if (theirs > 0.04 && foe.onGround()) { shoves.removeIf(v -> v.foe == foe); shoves.add(new Shove(foe, way.scale(-theirs), n)); }

        String clip = clip(arm);
        if (clip != null && p.onGround() && !Support.active(p)) EpicFightServer.playAnimation(p, 0f, "ohm:biped/skill/" + clip + "_novo_desvia_" + (s.side > 0 ? "d" : "e"));
        Vec3 eye = p.getEyePosition().add(0, -0.35, 0), on = foe.getBoundingBox().clip(foe.getBoundingBox().getCenter(), eye).orElse(foe.getBoundingBox().getCenter());
        Vec3 at = from_ != null ? eye.add(way.scale(-0.75)) : eye.lerp(on, Mth.clamp(0.75 / Math.max(0.75, eye.distanceTo(on)), 0.35, 0.6)); // entre os dois, mais perto da arma que defendeu
        Matter made = Matter.of(foe);
        WeaponFx.send(p.serverLevel(), at, WeaponFx.CLASH, arm, 0, p.getId(), foe.getId(), at, way, back.x * mine, back.z * mine, weight, s.side, s.count, made.ordinal());
        voice(p.serverLevel(), at, arm, made, weight, s.count, foe.position());
        return true;
    }

    /** Estalo da defesa, a matéria de quem bateu, o grave dos fortes e a bota que risca o chão. Uma vez para todos os que estão perto. */
    private static void voice(ServerLevel lvl, Vec3 at, Arms.Profile arm, Matter made, int weight, int count, Vec3 foe) {
        String own = switch (arm.family()) { case MARTELO, MONTANTE, FOICE -> "aparo25_peso"; case LANCA -> "aparo25_haste"; case MANOPLA -> "aparo25_punho"; case CAJADO, FOCO -> "aparo25_arcano"; case GRIMORIO -> "aparo25_papel"; case ARCO -> "aparo25_arco"; default -> "aparo25_aco"; };
        float vary = 0.96f + lvl.random.nextFloat() * 0.08f, climb = 1 + 0.03f * Math.min(4, count - 1);
        lvl.playSound(null, at.x, at.y, at.z, OhmSounds.extra(own), SoundSource.PLAYERS, weight == 0 ? 0.8f : 1, vary * climb * (arm.family() == Family.ADAGA ? 1.18f : 1));
        if (made.voice != null) lvl.playSound(null, at.x, at.y, at.z, OhmSounds.extra(made.voice), SoundSource.PLAYERS, 0.4f, 0.9f * vary);
        if (weight > 0) lvl.playSound(null, at.x, at.y, at.z, OhmSounds.extra("aparo25_grave"), SoundSource.PLAYERS, weight == 2 ? 1 : 0.6f, weight == 2 ? 0.88f : 1.05f);
        lvl.playSound(null, foe.x, foe.y, foe.z, OhmSounds.extra("aparo25_bota"), SoundSource.PLAYERS, weight == 0 ? 0.35f : 0.6f, vary);
    }

    /** Até onde o corpo pode ir nesta direção sem parede, sem perder o chão: o caminho é conferido aqui, a cada quarto de bloco. */
    private static double clear(LivingEntity e, Vec3 way, double far) {
        double at = 0;
        while (at < far) {
            double next = Math.min(far, at + 0.25);
            var box = e.getBoundingBox().move(way.x * next, 0, way.z * next).deflate(0.02);
            if (!e.level().noCollision(e, box.move(0, 0.55, 0)) || e.level().noCollision(e, box.move(0, -1.1, 0))) return at;
            at = next;
        }
        return far;
    }

    // ------------------------------------------------------------------ a resposta
    /** Quem abriu esta abertura, se ainda está de pé. */
    static LivingEntity foe(ServerPlayer sp) {
        State s = states.get(sp.getUUID());
        return s != null && now(sp) - s.at <= OPEN + 12 && sp.level().getEntity(s.foe) instanceof LivingEntity e && e.isAlive() ? e : null;
    }

    /** A resposta entra: cobre o recuo até a arma alcançar quem foi aparado. */
    static void lunge(ServerPlayer sp, Arms.Profile arm) { lunge(sp, arm, foe(sp)); }

    /** 0.10.30: a entrada vai para quem abriu esta janela, dito por quem chama. */
    static void lunge(ServerPlayer sp, Arms.Profile arm, LivingEntity e) {
        if (e == null || arm == null || !sp.onGround()) return;
        Vec3 to = e.position().subtract(sp.position()).multiply(1, 0, 1);
        double gap = to.length() - e.getBbWidth() / 2, want = Math.min(LUNGE, gap - answer(arm) * 0.6);
        if (want < 0.3 || gap > LUNGE + answer(arm) || Math.abs(e.getY() - sp.getY()) > 2) return; // 0.10.30: de longe a entrada não alcançaria; quem aparou uma onda ali não sai do lugar
        Vec3 way = to.normalize();
        want = clear(sp, way, want);
        if (want > 0.1) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, new com.ohm.net.Payloads.Cine("entra:" + (float) (way.x * want) + ":" + (float) (way.z * want)));
    }

    /** Há uma abertura deste aparo ainda sem resposta? */
    static boolean open(ServerPlayer sp) { State s = states.get(sp.getUUID()); return s != null && s.open && now(sp) - s.at <= OPEN && Lab.sample(sp); }

    /** Uma decisão ofensiva por abertura: quem escolheu uma fecha as outras. O que falhou não chega aqui. */
    static void decided(ServerPlayer sp) {
        if (!Lab.sample(sp)) return;
        State s = states.get(sp.getUUID());
        if (s != null) s.open = false;
        Sample.answered(sp);
        Support.close(sp);
        Counter.answered(sp);
    }

    /** A abertura que esta arma gasta agora, se houver. Para quem conjura ou atira. */
    static boolean take(ServerPlayer sp) {
        if (!open(sp)) return false;
        decided(sp);
        return true;
    }

    /** A troca de arma pode ser a resposta? Quem pergunta já conferiu espera, papel e lugar. */
    public static boolean swaps(ServerPlayer sp, Arms.Profile to) { return to != null && open(sp) && sp.onGround() && !Arms.scripted(sp) && !Support.active(sp); }

    /** A arma nova já está na mão: um tick para o Epic Fight a ler e ela entra golpeando. */
    public static void swapped(ServerPlayer sp) {
        decided(sp);
        State s = states.get(sp.getUUID());
        if (s != null) s.enterAt = now(sp) + 2;
    }

    /**
     * O gesto do aparo derruba a guarda por um instante; se a tecla seguiu apertada, ela volta sozinha e não é um toque novo.
     * 0.10.27: quem soltou e apertou de novo é ouvido ({@code pressed}: tick do último toque de verdade, dito pelo cliente).
     */
    static boolean held(ServerPlayer sp, int pressed) { State s = states.get(sp.getUUID()); return s != null && now(sp) - s.at <= 6 && pressed <= s.at; }

    // ------------------------------------------------------------------ andamento
    @SubscribeEvent
    public static void world(ServerTickEvent.Post event) {
        int n = event.getServer().getTickCount();
        // 0.10.26: chefe no meio de um golpe anunciado só recua quando ele termina
        shoves.replaceAll(v -> v.foe instanceof com.ohm.creature.Rank.Bearer b && b.committed() ? new Shove(v.foe, v.way, n) : v);
        shoves.removeIf(v -> !shove(v, n - v.from));
        if (states.isEmpty()) return;
        for (var it = states.entrySet().iterator(); it.hasNext(); ) {
            var en = it.next();
            State s = en.getValue();
            ServerPlayer sp = event.getServer().getPlayerList().getPlayer(en.getKey());
            if (sp == null || !sp.isAlive() || !Lab.sample(sp) || n - s.at > 200) { it.remove(); continue; }
            if (s.replyAt >= 0 && n >= s.replyAt) { // o instrumento chegou à altura do peito: o feitiço sai
                s.replyAt = -1;
                Arms.Profile arm = Arms.of(sp.getMainHandItem());
                if (Spells.wields(arm) && Field.allowed(sp)) Spells.reply(sp, arm);
            }
            if (s.enterAt < 0 || n < s.enterAt) continue;
            s.enterAt = -1;
            Arms.Profile arm = Arms.of(sp.getMainHandItem());
            if (arm == null || !Field.allowed(sp) || Arms.scripted(sp) || com.ohm.campaign.Talk.busy(sp) || !sp.onGround()) continue;
            if (Sample.owns(sp)) Sample.deal(sp, "aparo");
            else if (Bow.wields(arm)) Bow.answer(sp);
            else if (Spells.wields(arm) && Spells.answer(sp, arm)) s.replyAt = n + 4;
        }
    }

    /** Um tick do recuo da criatura. Falso quando acaba: tempo, parede, beirada, voo ou morte. */
    private static boolean shove(Shove v, int t) {
        LivingEntity e = v.foe;
        if (t < 1) return true;
        if (t > EASE.length || !e.isAlive() || e.isRemoved() || !e.onGround() || e.isPassenger()) return false;
        Vec3 step = v.way.scale(EASE[t - 1]);
        if (e.level().noCollision(e, e.getBoundingBox().move(step.x, -1.1, step.z))) return false; // sem chão adiante
        double was = e.getX(), wasZ = e.getZ();
        e.move(MoverType.SELF, new Vec3(step.x, 0, step.z));
        return Math.abs(e.getX() - was) + Math.abs(e.getZ() - wasZ) > 1e-4;
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { states.remove(event.getEntity().getUUID()); }
    @SubscribeEvent
    public static void moved(PlayerEvent.PlayerChangedDimensionEvent event) { states.remove(event.getEntity().getUUID()); }
    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { states.clear(); shoves.clear(); }
}
