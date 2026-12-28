package com.ohm.entity;

import com.ohm.combat.Bow;
import com.ohm.combat.Cue;
import com.ohm.combat.Vigor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * O que um chefe percebe de quem o caça (0.10.27): para onde a pessoa anda, se ela luta de longe, se bate sem parar, se fica nas costas dele ou atrás da guarda.
 * Não escolhe golpe nem fere; responde perguntas de {@link Colosso} e {@link Devorador}, para os dois punirem do mesmo jeito qualquer arma ou poder.
 *
 * <p>0.10.30 (orientação 049): cada pessoa tem a própria conta, com janela que anda, e a resposta vai para quem a provocou. Nada disto lê tecla: só o que se vê
 * no mundo há algum tempo.</p>
 */
final class Cacada {
    /** De quantos blocos em diante, contados da borda do corpo, um golpe do jogador vale como tiro de longe. */
    static final double AFAR = 7.5;
    private static final int PATIENCE = 45;
    /** Janela da insistência, em ticks: um golpe mais velho do que isto já não conta. */
    private static final int WINDOW = 70;
    /** Ticks nas costas dele, e atrás da guarda sem largar, até ele responder. */
    private static final int BEHIND = 26, SHELL = 36;
    static final int FURY = 5;

    private static final class Foe {
        Vec3 last, pace = Vec3.ZERO;
        int far, back, shell;
        /** Ticks em que cada golpe entrou, os mais novos por cima dos mais velhos. */
        final int[] blows = new int[8], shots = new int[4];
        int blow, shot;
        Foe() { java.util.Arrays.fill(blows, -1000); java.util.Arrays.fill(shots, -1000); }
        int count(int[] of, int now) { int n = 0; for (int t : of) if (now - t <= WINDOW) n++; return n; }
    }

    private final Map<UUID, Foe> foes = new HashMap<>();
    private int now, wary;
    /** Avanço ou desvio em curso. */
    private int dash, whole;
    private Vec3 way = Vec3.ZERO, start = Vec3.ZERO;
    private double length;
    /** O passo em curso é um desvio de projétil: a espera longa só vale se ele levar o corpo mesmo. */
    private boolean shy;

    /** Um tick, com todos os que estão na luta. Quem saiu é esquecido. */
    void follow(LivingEntity self, Collection<ServerPlayer> all) {
        now++;
        if (wary > 0) wary--;
        if (all.isEmpty()) { foes.clear(); return; }
        foes.keySet().removeIf(id -> all.stream().noneMatch(p -> p.getUUID().equals(id)));
        Vec3 front = Cue.dir(self.getYRot());
        for (ServerPlayer p : all) {
            Foe f = foes.computeIfAbsent(p.getUUID(), k -> new Foe());
            Vec3 at = p.position(), to = at.subtract(self.position()).multiply(1, 0, 1);
            f.pace = f.last == null || at.distanceToSqr(f.last) > 16 ? Vec3.ZERO : f.pace.lerp(at.subtract(f.last).multiply(1, 0, 1), 0.35);
            f.last = at;
            double gap = to.length() - self.getBbWidth() / 2;
            f.far = gap > AFAR ? f.far + 1 : Math.max(0, f.far - 3);
            f.back = gap < 5 && to.normalize().dot(front) < -0.25 ? f.back + 1 : Math.max(0, f.back - 2);
            f.shell = gap < 6 && Vigor.guarding(p) ? f.shell + 1 : 0;
        }
    }

    private Foe of(ServerPlayer p) { return p == null ? null : foes.get(p.getUUID()); }

    /** Onde a pessoa estará daqui a alguns ticks, no máximo seis blocos adiante. */
    Vec3 ahead(ServerPlayer p, double ticks) {
        Foe f = of(p);
        Vec3 d = f == null ? Vec3.ZERO : f.pace.scale(ticks);
        return p.position().add(d.length() > 6 ? d.normalize().scale(6) : d);
    }

    /** @param bit o golpe feriu mesmo. O que ele recusou (guarda, corpo fechado, flecha cortada) conta como tiro de longe, nunca como insistência. */
    void struck(ServerPlayer p, double distance, boolean bit) {
        Foe f = foes.computeIfAbsent(p.getUUID(), k -> new Foe());
        if (distance > AFAR) f.shots[f.shot++ & 3] = now; else if (bit) f.blows[f.blow++ & 7] = now;
    }

    /** Alguém o fere de longe, ou fica longe tempo demais. */
    boolean hunted(ServerPlayer p) { Foe f = of(p); return f != null && (f.count(f.shots, now) >= 2 || f.far >= PATIENCE); }
    /** Alguém bate de perto sem parar. */
    boolean pressed(ServerPlayer p, int fury) { Foe f = of(p); return f != null && f.count(f.blows, now) >= fury; }
    /** Está nas costas dele há tempo. */
    boolean behind(ServerPlayer p) { Foe f = of(p); return f != null && f.back >= BEHIND; }
    /** Está atrás da guarda, sem largar, há tempo. */
    boolean shelled(ServerPlayer p) { Foe f = of(p); return f != null && f.shell >= SHELL; }

    /** Quem mais merece a resposta agora entre os que estão na luta: a pressão vale mais que a distância. Nulo se ninguém. */
    ServerPlayer culprit(Collection<ServerPlayer> all, int fury) {
        ServerPlayer best = null;
        int most = 0;
        for (ServerPlayer p : all) {
            Foe f = of(p);
            if (f == null) continue;
            int b = f.count(f.blows, now), s = f.count(f.shots, now), w = b >= fury ? 100 + b : s >= 2 ? 50 + s : f.far >= PATIENCE ? 1 : 0;
            if (w > most) { most = w; best = p; }
        }
        return best;
    }

    /** Respondeu a esta pessoa: a conta dela recomeça, a dos outros não. */
    void answered(ServerPlayer p) {
        Foe f = of(p);
        if (f == null) return;
        f.far = f.back = f.shell = 0;
        java.util.Arrays.fill(f.blows, -1000);
        java.util.Arrays.fill(f.shots, -1000);
    }

    // ------------------------------------------------------------------ passo rápido
    boolean dashing() { return dash > 0; }

    /**
     * Começa um passo rápido, se o corpo couber no caminho inteiro e houver chão nele. Sem espaço para o passo todo, tenta um mais curto.
     * 0.10.30: a distância exigida é uma só, o passo mais meio corpo. Antes a medida parava um bloco depois do passo e a exigência passava disso em
     * corpo largo, então o chefe grande nunca saía do lugar.
     */
    boolean dash(Mob self, Vec3 dir, double blocks, int ticks, double[] heights) {
        Vec3 d = dir.multiply(1, 0, 1);
        if (d.lengthSqr() < 1e-4) return false;
        d = d.normalize();
        for (double k = 1; k > 0.5; k -= 0.4) if (fits(self, d, blocks * k, heights)) {
            dash = Math.max(3, (int) Math.round(ticks * k));
            way = d;
            whole = dash;
            length = blocks * k;
            start = self.position();
            shy = false;
            self.getNavigation().stop();
            return true;
        }
        return false;
    }

    private static boolean fits(Mob self, Vec3 d, double blocks, double[] heights) {
        double half = self.getBbWidth() / 2, need = blocks + half;
        if (Cue.lane(self.level(), self, self.position(), d, need + 0.2, half - 0.1, heights) < need) return false;
        AABB box = self.getBoundingBox().deflate(0.25, 0, 0.25);
        for (double t = 1; t < blocks + 1; t += 1) // chão no caminho todo, não só no fim: a beirada do meio também derruba
            if (self.level().noCollision(self, box.move(d.scale(Math.min(t, blocks))).move(0, -1.2, 0))) return false;
        return self.level().noCollision(self, box.move(d.scale(blocks)).move(0, self.maxUpStep() + 0.05, 0));
    }

    /** Um tick do passo, na curva de {@link Passo}: a soma é a distância conferida, nem mais nem menos. */
    void step(Mob self) {
        dash--;
        double v = length * Passo.slice(whole - dash, whole);
        if (self.horizontalCollision || self.level().noCollision(self, self.getBoundingBox().move(way.scale(v)).move(0, -1.2, 0))) { dash = 0; self.setDeltaMovement(0, self.getDeltaMovement().y, 0); spend(self); return; }
        self.setDeltaMovement(way.x * v, self.getDeltaMovement().y, way.z * v);
        if (dash <= 0) spend(self);
    }

    /** O desvio acabou: saiu do lugar, só volta a desviar daqui a três a cinco segundos; barrado no começo, tenta de novo em meio segundo. */
    private void spend(Mob self) {
        if (!shy) return;
        shy = false;
        wary = self.position().subtract(start).horizontalDistance() >= length * 0.5 ? 60 + Mth.floor(self.getRandom().nextFloat() * 40) : 10;
    }

    /** Para que lado o passo vai, visto por quem olha para onde ele olha: 1 frente, 2 trás, 3 direita, 4 esquerda; 0 parado. */
    int lean(Mob self) {
        if (dash <= 0) return 0;
        Vec3 f = Cue.dir(self.getYRot());
        double a = way.dot(f), s = way.x * -f.z + way.z * f.x;
        return Math.abs(a) > Math.abs(s) ? a > 0 ? 1 : 2 : s > 0 ? 3 : 4;
    }

    // ------------------------------------------------------------------ projéteis
    /** Ticks de voo que ele prevê, e o mínimo para o corpo ainda sair. */
    private static final int SIGHT = 14, LEAST = 2;

    /**
     * Flecha ou magia que vai mesmo acertar o corpo: sai para o lado mais curto e, sem espaço nele, para o outro. 0.10.41: a espera longa só começa no fim do
     * desvio, se ele levou o corpo ({@link #spend}); sem saída ele volta a olhar em meio segundo. As flechas do Arco da Mata, que não são entidades, contam.
     */
    boolean evade(Mob self, double blocks, int ticks, double[] heights) {
        if (wary > 0) return false;
        AABB near = self.getBoundingBox().inflate(16, 8, 16);
        List<Bow.Flight> all = new ArrayList<>(Bow.flights(self.level(), near));
        for (Projectile q : self.level().getEntitiesOfClass(Projectile.class, near)) if (q.getOwner() instanceof ServerPlayer) all.add(flight(q));
        for (Bow.Flight q : all) {
            if (!strikes(self, q)) continue;
            Vec3 v = q.speed().multiply(1, 0, 1);
            if (v.lengthSqr() < 1e-4) continue;
            Vec3 aside = new Vec3(-v.z, 0, v.x).normalize();
            if (aside.dot(self.position().subtract(q.at())) < 0) aside = aside.reverse(); // o lado de quem já está mais longe da linha
            if (dash(self, aside, blocks, ticks, heights) || dash(self, aside.reverse(), blocks, ticks, heights)) {
                shy = true;
                return true;
            }
            wary = 10;
            return false;
        }
        return false;
    }

    /** O que cada família do jogo faz com a velocidade a cada tick, no ar e na água. */
    private static Bow.Flight flight(Projectile q) {
        boolean hurls = q instanceof AbstractHurtingProjectile;
        return new Bow.Flight(q.position(), q.getDeltaMovement(), q.getGravity(), hurls ? 0.95 : 0.99,
                q instanceof ThrownTrident ? 0.99 : q instanceof AbstractArrow ? 0.6 : 0.8, hurls ? ((AbstractHurtingProjectile) q).accelerationPower : 0);
    }

    /** O voo inteiro, com queda, arrasto e água, encontra o corpo, que também se move, antes de uma parede? */
    private static boolean strikes(Mob self, Bow.Flight q) {
        Vec3 p = q.at(), v = q.speed(), pace = new Vec3(self.getX() - self.xo, 0, self.getZ() - self.zo);
        if (v.lengthSqr() < 0.04) return false;
        if (pace.lengthSqr() > 4) pace = Vec3.ZERO; // teletransporte não é passo
        AABB body = self.getBoundingBox().inflate(0.3);
        for (int t = 1; t <= SIGHT; t++) {
            Vec3 next = p.add(v);
            var wall = self.level().clip(new ClipContext(p, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, self));
            Vec3 end = wall.getType() == HitResult.Type.MISS ? next : wall.getLocation();
            AABB then = body.move(pace.scale(Math.min(t, 6)));
            if (then.contains(p) || then.clip(p, end).isPresent()) return t >= LEAST;
            if (end != next) return false;
            p = next;
            boolean wet = self.level().getFluidState(net.minecraft.core.BlockPos.containing(p)).is(net.minecraft.tags.FluidTags.WATER);
            if (q.push() > 0) v = v.add(v.normalize().scale(q.push()));
            v = v.scale(wet ? q.wet() : q.dry()).add(0, -q.fall(), 0);
        }
        return false;
    }
}
