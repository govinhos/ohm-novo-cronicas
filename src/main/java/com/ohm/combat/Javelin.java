package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.compat.EpicFightServer;
import com.ohm.creature.Rank;
import com.ohm.progress.Arts;
import com.ohm.progress.Family;
import com.ohm.yard.Lab;
import com.ohm.yard.Report;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Arremesso da lança (0.10.24, pedido do criador), só na Arena e só para {@link Family#LANCA}. Carregar o golpe e soltar com Trás apertado: a mão se abre no
 * quadro do gesto, a lança voa, atravessa o primeiro inimigo e o leva com ela. Se houver parede atrás dele, ele fica preso nela. Depois a lança volta à mão,
 * sozinha ou quando quem joga ataca.
 *
 * <p>O item nunca sai do inventário: enquanto a lança está longe, o cliente só esconde a da mão ({@code client/render/JavelinView}). Voo, contato, empurrão e
 * prazos são daqui; o desenho repete a mesma conta com os mesmos números.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Javelin {
    /** Fases que viajam em {@link WeaponFx#JAVELIN}. A 3 só faz a cena da parede atrás do alvo. */
    public static final int FLY = 0, PREY = 1, WALL = 2, PIN = 3, BACK = 4, GONE = 5;
    /** Fase interna: o corpo ainda está armando o arremesso. */
    private static final int WIND = -1;
    /** Tick do gesto em que a mão se abre (0,36 s do clipe e a ligação); o som começa um pouco antes, porque o pico dele também é o da mão. */
    private static final int RELEASE = 8, VOICE = 6;
    /** Quanto voa, quanto fica cravada (em alguém, em nada) e quanto se espera para poder chamá-la. */
    private static final int LIFE = 20, STAY = 26, IDLE = 12, CALL = 8;
    private static final float COST = 14, MORE = 4;
    private static final double SIGHT = 32, SPEED = 1.9, GRAVITY = 0.035;
    /** Como o empurrão se reparte pelos ticks: sai forte e freia. A soma é 1. */
    private static final double[] DRAG = {0.24, 0.21, 0.18, 0.14, 0.11, 0.07, 0.05};

    private static final class Spear {
        final Arms.Profile arm;
        final ServerLevel level;
        final int way;
        final float charge;
        int phase = WIND, at, stay, back, carry = -1, bond;
        double push;
        boolean called, caught;
        Vec3 pos = Vec3.ZERO, speed = Vec3.ZERO;
        LivingEntity prey;
        Spear(ServerPlayer sp, float charge, int n) { arm = Arms.of(sp.getMainHandItem()); level = sp.serverLevel(); way = Arts.way(sp, Family.LANCA); this.charge = charge; at = n; }
    }

    private static final Map<UUID, Spear> all = new HashMap<>();
    private static final Set<UUID> told = new HashSet<>();

    private Javelin() {}

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }

    static boolean wields(ServerPlayer sp) { Arms.Profile p = Arms.of(sp.getMainHandItem()); return p != null && p.family() == Family.LANCA; }
    /** A lança está sendo armada ou longe da mão: nenhum golpe dela sai. */
    static boolean active(ServerPlayer sp) { return all.containsKey(sp.getUUID()); }
    /** Longe, com o corpo livre: uma habilidade da mão vazia pode sair. */
    static boolean open(ServerPlayer sp) { Spear s = all.get(sp.getUUID()); return s != null && s.phase != WIND; }

    /** Uma vez por partida, na primeira carga cheia: diz que dá para arremessar. */
    static void hint(ServerPlayer sp) { if (wields(sp) && told.add(sp.getUUID())) Journey.say(sp, 1, "", "ohm.dica.lanca.arremesso"); }

    /** Começa o arremesso com a carga de agora (0 a 1). Falso: nada saiu e a estocada carregada vale. */
    static boolean throwing(ServerPlayer sp, float charge) {
        Sample.Style style = Sample.style(sp);
        if (style == null || !wields(sp) || !sp.onGround() || Arms.scripted(sp)) return false;
        float cost = COST + MORE * charge, v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < cost || !EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + style.clip() + Sample.MARK + "arremesso")) return false;
        Vigor.spend(sp, cost);
        Report.swing(sp);
        told.add(sp.getUUID());
        all.put(sp.getUUID(), new Spear(sp, charge, now(sp)));
        return true;
    }

    /** O ataque foi pedido com a lança longe: ela volta já. */
    static void call(ServerPlayer sp) { Spear s = all.get(sp.getUUID()); if (s != null && s.phase != WIND) s.called = true; }

    // ------------------------------------------------------------------ andamento
    @SubscribeEvent
    public static void world(ServerTickEvent.Post event) {
        if (all.isEmpty()) return;
        for (UUID id : new ArrayList<>(all.keySet())) {
            Spear s = all.get(id);
            ServerPlayer sp = event.getServer().getPlayerList().getPlayer(id);
            if (sp == null || !sp.isAlive() || sp.level() != s.level || Arms.of(sp.getMainHandItem()) != s.arm || !Lab.sample(sp)) { all.remove(id); if (s.phase != WIND) tell(s, sp, GONE, s.pos, Vec3.ZERO, 0, -1, 0); continue; }
            if (!step(sp, s, event.getServer().getTickCount())) all.remove(id);
        }
    }

    /** Falso: acabou, a lança está na mão. */
    private static boolean step(ServerPlayer sp, Spear s, int n) {
        int t = n - s.at;
        switch (s.phase) {
            case WIND -> {
                if (t > 1 && !String.valueOf(EpicFightServer.animation(sp)).contains(Sample.MARK + "arremesso")) return false; // um golpe inimigo ou a esquiva desfez: ela não saiu da mão
                if (t == VOICE) Manifest.sound(sp, "lanca24_solta", 0.9f, 1.06f - 0.12f * s.charge);
                if (t >= RELEASE) release(sp, s, n);
            }
            case FLY -> fly(sp, s, n, t);
            case PREY, WALL -> {
                if (s.prey != null && !s.prey.isRemoved()) { s.pos = s.prey.getBoundingBox().getCenter(); drag(sp, s); }
                if (t >= s.stay || s.called && t >= CALL && s.carry < 0) back(sp, s, n);
            }
            default -> {
                if (t == s.back - 2) catching(sp, s);
                if (t >= s.back) { Manifest.sound(sp, "lanca24_mao", 0.7f, 1); tell(s, sp, GONE, sp.position(), Vec3.ZERO, 0, -1, 0); return false; }
            }
        }
        return true;
    }

    private static void release(ServerPlayer sp, Spear s, int n) {
        Vec3 d = Spells.dir(sp), eye = sp.getEyePosition(), want = eye.add(d.scale(1.3)).add(Spells.right(d).scale(0.28)).add(0, 0.02, 0), from = Spells.wall(sp, eye, want);
        if (from.distanceToSqr(want) > 1e-6) from = eye.lerp(from, 0.7); // de cara para uma parede: sai de antes dela
        s.bond = Bond.charge(sp);
        s.pos = from;
        s.speed = Bow.cast(from, Bow.sight(sp, d, SIGHT), SPEED + 0.8 * s.charge, GRAVITY);
        List<LivingEntity> close = Spells.along(sp, eye, from, 0.2); // colado no alvo: a ponta já nasceria do outro lado dele
        s.phase = FLY;
        s.at = n;
        tell(s, sp, FLY, from, s.speed, GRAVITY, -1, LIFE);
        if (!close.isEmpty()) strike(sp, s, close.getFirst(), Spells.touch(close.getFirst(), eye, from), n);
    }

    private static void fly(ServerPlayer sp, Spear s, int n, int t) {
        Vec3 next = s.pos.add(s.speed), end = Spells.wall(sp, s.pos, next);
        List<LivingEntity> hit = Spells.along(sp, s.pos, end, 0.18);
        if (!hit.isEmpty()) { strike(sp, s, hit.getFirst(), Spells.touch(hit.getFirst(), s.pos, end), n); return; }
        if (end.distanceToSqr(next) > 1e-6) { // parede ou chão
            s.pos = end;
            s.phase = WALL;
            s.at = n;
            s.stay = IDLE;
            tell(s, sp, WALL, end, s.speed.normalize(), 0, -1, IDLE);
            Manifest.sound(sp, end, "lanca24_parede", 0.6f, 1.25f);
            Manifest.touch(sp, end, null);
            return;
        }
        s.pos = next;
        s.speed = s.speed.add(0, -GRAVITY, 0);
        if (t >= LIFE) back(sp, s, n); // não achou nada: volta do meio do ar
    }

    private static void strike(ServerPlayer sp, Spear s, LivingEntity e, Vec3 on, int n) {
        Vec3 way = s.speed.normalize();
        s.pos = on;
        float damage = (float) (sp.getAttributeValue(Attributes.ATTACK_DAMAGE) * (1 + 0.6 * s.charge)), posture = 10 + 8 * s.charge;
        if (Manifest.caught(sp, e, damage, posture, way, 0)) { back(sp, s, n); return; } // Aethr a parou antes de ferir
        Contacts.fresh(e);
        if (!Bow.lands(sp, e, damage)) { // resvalou: criatura protegida, ou em cena
            s.level.playSound(null, on.x, on.y, on.z, SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.8f, 1.3f);
            back(sp, s, n);
            return;
        }
        Rank rank = Rank.of(e);
        WeaponFx.send(s.level, on, WeaponFx.HIT, s.arm, s.way, on, way, 1, sp.getId(), e.getId(), sp.tickCount, com.ohm.creature.Matter.of(e).ordinal(), e.isDeadOrDying() ? 1 : 0);
        WeaponFx.send(s.level, e.position(), WeaponFx.REACT, s.arm, 0, e.getId(), way, 1.1, rank.mass(), 2, -1);
        Manifest.sound(sp, on, "lanca24_crava", 1, 1.05f - 0.1f * s.charge);
        if (e instanceof Poised p) { p.addPosture(posture); if (!Control.resists(e)) p.interrupt(); }
        Manifest.touch(sp, on, e);
        Bond.hit(sp, e, s.bond);
        s.phase = PREY;
        s.at = n;
        s.prey = e;
        s.stay = e.isAlive() ? STAY : IDLE;
        s.push = pushed(e) ? (3.5 + 3 * s.charge) * (1 - Math.min(1, e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE))) : 0;
        s.carry = s.push > 0.1 ? 0 : -1;
        s.speed = way;
        tell(s, sp, PREY, on, way, 0, e.getId(), s.stay);
        if (s.carry < 0 && e.isAlive() && pushed(e)) Spells.bind(e, 1, 10);
    }

    /** Quem a lança pode levar com ela: ninguém pesado demais, protegido, em lição ou suspenso por uma sequência no ar. */
    private static boolean pushed(LivingEntity e) {
        Rank rank = Rank.of(e);
        return e.isAlive() && !Spells.heavy(e) && rank != Rank.BOSS && rank != Rank.MINIBOSS && !Control.resists(e) && !Juggle.held(e) && !Lesson.holds(e);
    }

    /** O alvo corre com a lança por sete ticks. O que houver de sólido atrás dele o prende; sem isso, ele para sozinho, desequilibrado. */
    private static void drag(ServerPlayer sp, Spear s) {
        if (s.carry < 0) return;
        LivingEntity e = s.prey;
        if (!pushed(e)) { s.carry = -1; return; }
        Vec3 d = new Vec3(s.speed.x, 0, s.speed.z);
        if (s.carry >= DRAG.length || d.lengthSqr() < 0.04) { s.carry = -1; Spells.bind(e, 1, 14); return; }
        d = d.normalize();
        double far = s.push * DRAG[s.carry++];
        Vec3 mid = e.getBoundingBox().getCenter(), reach = mid.add(d.scale(e.getBbWidth() / 2 + far + 0.1)), end = Spells.wall(sp, mid, reach);
        boolean stop = end.distanceToSqr(reach) > 1e-6;
        if (stop) far = Math.max(0, end.distanceTo(mid) - e.getBbWidth() / 2 - 0.02);
        e.setDeltaMovement(d.x * far, s.carry == 1 && e.onGround() ? 0.14 : Math.min(0, e.getDeltaMovement().y), d.z * far);
        e.hurtMarked = true;
        if (!stop) return;
        s.carry = -1;
        Spells.bind(e, 1, 28);
        if (e instanceof Poised p) p.addPosture(10);
        s.stay = Math.max(s.stay, sp.server.getTickCount() - s.at + 20);
        WeaponFx.send(s.level, e.position(), WeaponFx.REACT, s.arm, 0, e.getId(), d.scale(-1), 1, Rank.of(e).mass(), 1, -1); // o corpo bate e devolve o tranco
        tell(s, sp, PIN, end, d, 0, e.getId(), s.stay);
        Manifest.sound(sp, end, "lanca24_parede", 1, 0.92f);
    }

    private static void back(ServerPlayer sp, Spear s, int n) {
        double far = sp.position().add(0, 1.2, 0).distanceTo(s.pos);
        s.back = (int) Math.max(6, Math.min(14, 4 + far / 1.8));
        s.phase = BACK;
        s.at = n;
        s.prey = null;
        tell(s, sp, BACK, s.pos, s.speed.lengthSqr() < 1e-6 ? Vec3.directionFromRotation(0, sp.getYRot()) : s.speed.normalize(), 0, -1, s.back);
        Manifest.sound(sp, "lanca24_volta", 0.6f, 14f / (s.back + 4));
    }

    /** A mão sobe para recebê-la, se o corpo estiver livre; ocupado com outra coisa, a lança só volta. */
    private static void catching(ServerPlayer sp, Spear s) {
        if (s.caught || !sp.onGround() || Vigor.guarding(sp) || EpicFightServer.dodging(sp) || !EpicFightServer.ready(sp)) return;
        s.caught = true;
        Sample.Style style = Sample.style(sp);
        if (style != null) EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + style.clip() + Sample.MARK + "retoma");
    }

    /** Vai a quem está perto de quem arremessou, e não da lança: ela é dele até voltar. */
    private static void tell(Spear s, ServerPlayer sp, int phase, Vec3 at, Vec3 way, double fall, int target, int ticks) {
        if (sp == null) return; // saiu do mundo: o cliente apaga sozinho o que é dele
        WeaponFx.send(s.level, sp.level() == s.level ? sp.position() : at, WeaponFx.JAVELIN, s.arm, s.way, phase, sp.getId(), at, way, fall, target, ticks);
    }

    // ------------------------------------------------------------------ fim
    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { all.remove(event.getEntity().getUUID()); told.remove(event.getEntity().getUUID()); }
    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { all.clear(); told.clear(); }
}
