package com.ohm.combat;

import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Act;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Power;
import com.ohm.combat.Powers.Shape;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * O resto da árvore de Orun (0.10.6, orientação 028): Brasa guarda e espalha calor, Seiva cresce onde há água, Vapor é o encontro dos
 * dois. Toda técnica diz de onde tira a matéria, e o que deixa no chão serve de fonte para as outras e para o grupo.
 */
final class OrunTrail implements Manifest.Kit {
    static final int STRAY = 3, TEMPER = 4, GRAFT = 5, BARK = 6, DEW = 7, BREATH = 8, TRAIL = 9, PATH = 10, VALVE = 11, SUN = 12, GROVE = 13, TIDE = 14;
    private static final Power O = Power.ORUN;
    /** Parte da esquiva que o Caminho de Raízes perdoa. */
    private static final float SPRING = 0.8f;

    private static int now(ServerPlayer sp) { return Manifest.now(sp); }
    private static int left(ServerPlayer sp, State s, int k) { return Math.max(1, s.until[k] - now(sp)); }
    private static boolean damp(ServerPlayer sp, Vec3 at, double r) {
        if (Orun.spotted(sp, at, 1, r + 1) != null) return true;
        var c = net.minecraft.core.BlockPos.containing(at);
        int q = (int) Math.ceil(r);
        for (var p : net.minecraft.core.BlockPos.betweenClosed(c.offset(-q, -1, -q), c.offset(q, 1, q))) {
            var b = sp.level().getBlockState(p);
            if (b.getFluidState().is(net.minecraft.tags.FluidTags.WATER) || b.is(net.minecraft.world.level.block.Blocks.MUD)) return true;
        }
        return false;
    }

    @Override public String refuse(ServerPlayer sp, State s, int k) {
        int n = now(sp);
        return switch (k) {
            case STRAY -> n - s.hitAt > 80 || s.hitOn == null ? "ohm.dica.orun.sem_impacto" : null;
            case TEMPER -> Orun.lacking(sp, s, n);
            case DEW -> Orun.source(sp, 1, Orun.REACH) == null ? "ohm.dica.orun.falta_agua" : null;
            case BREATH -> !Orun.heat(sp, s, n) ? "ohm.dica.orun.falta_calor" : !damp(sp, sp.position(), 2) ? "ohm.dica.orun.piso_seco" : null;
            case TRAIL, SUN -> Orun.heat(sp, s, n) ? null : "ohm.dica.orun.falta_calor";
            case PATH -> damp(sp, sp.position(), 2) ? null : "ohm.dica.orun.piso_seco";
            case VALVE -> Orun.lacking(sp, s, n);
            case TIDE -> {
                String no = Orun.lacking(sp, s, n);
                if (no != null || s.confirm2 >= n) yield no;
                s.confirm2 = n + 60; // o caminho aparece antes de a carga sair
                Vec3 d = Forms.flat(Spells.dir(sp));
                Manifest.draw(sp, s, k, 9, sp.position(), sp.position().add(d.scale(10)), 2.6, 60, false);
                yield "ohm.dica.orun.mare";
            }
            default -> null;
        };
    }

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        int n = now(sp), life = Powers.window(O, k);
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        switch (k) {
            case STRAY -> {
                Vec3 to = Orun.aim(sp, 10);
                Manifest.draw(sp, s, k, 0, s.hitOn, to, 0, 100, false);
                Forms.run(sp, O, k, to, 1);
                Orun.spot(sp, to.add(0, 0.2, 0), 0, 100);
                s.hitOn = null; // cada impacto solta uma só
            }
            case TEMPER -> {
                if (s.open(0, n)) Manifest.close(sp, s, 0);
                s.friction = -1000;
                Vec3 from = Orun.source(sp, 1, Orun.REACH);
                Manifest.draw(sp, s, k, 0, from == null ? me : from, me, 0, life, true);
            }
            case GRAFT -> {
                Vec3 eye = sp.getEyePosition();
                List<LivingEntity> on = Spells.along(sp, eye, Spells.wall(sp, eye, eye.add(Spells.dir(sp).scale(12))), 0.4);
                s.seedOn = on.isEmpty() ? null : on.get(0);
                s.at[k] = s.seedOn == null ? Orun.aim(sp, 12) : s.seedOn.position();
                Manifest.draw(sp, s, k, 0, s.at[k], me, s.seedOn == null ? -1 : s.seedOn.getId(), life, true);
            }
            case BARK -> {
                ServerPlayer who = sp;
                Vec3 eye = sp.getEyePosition(), look = Spells.dir(sp);
                double best = 0.94;
                for (ServerPlayer o : Manifest.group(sp, 10)) {
                    double k2 = o.getEyePosition().subtract(eye).normalize().dot(look);
                    if (k2 > best) { best = k2; who = o; }
                }
                barks.put(who.getUUID(), new Bark(sp.getUUID(), n + life));
                s.n[k] = who.getId();
                Manifest.draw(sp, s, k, 0, who.position(), me, who.getId(), life, true);
            }
            case DEW -> {
                Vec3 from = Orun.source(sp, 1, Orun.REACH), to = Orun.aim(sp, 9);
                Orun.unspot(sp, 1); // um campo por vez
                Orun.spot(sp, to, 1, life);
                s.at[k] = to;
                Manifest.draw(sp, s, k, 0, to, from == null ? me : from, 2, life, true);
            }
            case BREATH -> {
                if (s.open(0, n)) Manifest.close(sp, s, 0); // o calor se gasta no sopro
                s.friction = -1000;
                Vec3 way = side == 1 ? Spells.right(d).scale(-1) : side == 2 ? Spells.right(d) : d.scale(-1);
                Manifest.step(sp, way, 3);
                Manifest.draw(sp, s, k, 0, me, me.add(way.scale(3)), 0, 24, false);
            }
            case TRAIL -> Manifest.draw(sp, s, k, 0, me, me, 0, life, true);
            case PATH -> { s.at[k] = me; s.to[k] = d; Manifest.draw(sp, s, k, 0, me, me.add(d.scale(6)), 1.1, life, true); }
            case VALVE -> Manifest.draw(sp, s, k, 0, me, me.add(d), 0, life, true);
            case SUN -> Manifest.draw(sp, s, k, 0, me, me, 0, life, true);
            case GROVE -> {
                Forms.run(sp, O, k, me, 1 / Powers.Grip.scale(s.arm));
                Manifest.draw(sp, s, k, 0, me, me.add(d), 2.6, life, false);
                s.at[k] = me;
                s.to[k] = d;
            }
            default -> {
                s.confirm2 = -1;
                Forms.run(sp, O, k, me, 1 / Powers.Grip.scale(s.arm));
                Manifest.draw(sp, s, k, 0, me, me.add(d.scale(10)), 2.6, 90, false);
                s.at[k] = me;
            }
        }
    }

    @Override public boolean again(ServerPlayer sp, State s, int k, int side) {
        if (!s.open(k, now(sp))) return false;
        if (k == VALVE) blow(sp, s);
        return true;
    }

    /** Solta o que comprimiu: um anel por segundo. */
    private static void blow(ServerPlayer sp, State s) {
        int held = Powers.window(O, VALVE) - (s.until[VALVE] - now(sp)), rings = Math.max(1, Math.min(3, 1 + held / 20));
        Manifest.close(sp, s, VALVE);
        Vec3 d = Forms.flat(Spells.dir(sp)), me = sp.position();
        Beat b = Powers.beats(O, VALVE, s.arm).get(0);
        float part = 0.4f + 0.2f * rings;
        Forms.run(sp, O, VALVE, me, d, 1, List.of(new Beat(b.shape(), b.a() * (0.6 + 0.4 * rings / 3), b.b(), b.damage() * part, b.posture() * part, b.act(), b.delay(), true, 0)));
        Manifest.draw(sp, s, VALVE, 10 + rings, me, me.add(d), b.a(), 20, false);
        Manifest.sound(sp, "poder_orun_12_solta", 0.7f + 0.2f * rings, 1.2f - 0.12f * rings);
        Manifest.sync(sp);
    }

    // ------------------------------------------------------------------ casca
    private record Bark(UUID owner, int until) {}
    private static final Map<UUID, Bark> barks = new HashMap<>();
    static void clean() { barks.clear(); strides.clear(); }

    /** A casca deste jogador segura o golpe? Uma vez só, e nunca azul, vermelho ou área. */
    static float barked(ServerPlayer sp, LivingEntity foe, boolean common) {
        Bark b = barks.get(sp.getUUID());
        if (b == null || !common) return 1;
        barks.remove(sp.getUUID());
        if (b.until < now(sp)) return 1;
        ServerPlayer from = sp.server.getPlayerList().getPlayer(b.owner);
        State s = from == null ? null : Manifest.of(from);
        if (s != null && s.power == O) {
            Manifest.draw(from, s, BARK, 1, sp.position(), foe.position(), sp.getId(), 18, false);
            Manifest.close(from, s, BARK);
            Manifest.gain(from, s, Manifest.SHIELD);
            Manifest.sync(from);
            Manifest.sound(from, sp.position(), "poder_orun_7_racha", 1f, 1f);
            Pact.bark(from, sp, foe);
        }
        return 0.75f;
    }

    // ------------------------------------------------------------------ caminho
    /** Quem já ganhou o passo leve deste caminho, e até quando pode usá-lo. */
    private static final Map<UUID, Integer> strides = new HashMap<>();
    /** Quanto a esquiva custa agora (1: tudo). Só consulta; quem gasta o benefício é {@link #strode}. */
    static float stride(ServerPlayer sp) {
        Integer until = strides.isEmpty() ? null : strides.get(sp.getUUID());
        return until == null || until < now(sp) ? 1 : SPRING;
    }
    /** A primeira esquiva confirmada leva o benefício. */
    static void strode(ServerPlayer sp) { if (stride(sp) < 1) strides.put(sp.getUUID(), -1); }

    // ------------------------------------------------------------------ o combate avisa
    @Override public void swung(ServerPlayer sp, State s) {
        if (s.open(TRAIL, now(sp)) && s.at[TRAIL] == null) lay(sp, s);
        if (s.open(SUN, now(sp))) Manifest.sound(sp, "orun_acende", 0.5f, 0.8f);
    }

    /** O calor desce da arma e fica numa faixa; ela ainda marca o primeiro que atravessar. */
    private static void lay(ServerPlayer sp, State s) {
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp)), up = me.add(0, 0.6, 0);
        double len = Math.max(1, Spells.wall(sp, up, up.add(d.scale(6))).distanceTo(up));
        s.at[TRAIL] = me.add(d);
        s.to[TRAIL] = me.add(d.scale(len));
        s.until[TRAIL] = now(sp) + 80;
        Forms.run(sp, O, TRAIL, me, 1);
        Manifest.draw(sp, s, TRAIL, 1, s.at[TRAIL], s.to[TRAIL], 0.6, 80, true);
        Orun.spot(sp, me.add(d.scale(len / 2)), 0, 80);
        Manifest.sync(sp);
    }

    @Override public void contact(ServerPlayer sp, State s, Vec3 at, LivingEntity e) {
        int n = now(sp);
        if (s.open(TRAIL, n) && s.at[TRAIL] == null && s.arm != null && Powers.Grip.of(s.arm).far()) lay(sp, s);
        if (e == null) return;
        if (s.open(SUN, n) && s.n[SUN] < 3 && n - s.sunAt >= 10) {
            s.sunAt = n;
            s.n[SUN]++;
            Orun.mark(sp, e, 0, Orun.MARK);
            Orun.spot(sp, e.position().add(0, 0.2, 0), 0, 160); // brasa para o grupo inteiro
            Forms.run(sp, O, SUN, e.position(), 1);
            Manifest.draw(sp, s, SUN, 10 + s.n[SUN], e.position(), sp.position(), 2.6, 160, false);
            Manifest.sound(sp, e.position(), "poder_orun_13_impacto", 1.1f, 1.05f - 0.08f * s.n[SUN]);
            s.reactions++;
            if (s.n[SUN] >= 3) Manifest.close(sp, s, SUN); else Manifest.draw(sp, s, SUN, s.n[SUN], sp.position(), sp.position(), 0, left(sp, s, SUN), true);
            Manifest.sync(sp);
        }
    }

    @Override public void marked(ServerPlayer sp, State s, int k, LivingEntity e) {
        int n = now(sp);
        if (k == STRAY || k == TRAIL || k == SUN) Orun.mark(sp, e, 0, Orun.MARK);
        if (k == GROVE || k == TIDE) Orun.mark(sp, e, 1, Orun.MARK);
        if (k == TIDE) Orun.mark(sp, e, 0, Orun.MARK);
        if (k == GRAFT) Pact.act(sp, Pact.ROOT, e);
    }

    @Override public void defended(ServerPlayer sp, State s, Strikes.Result r, LivingEntity foe) {
        if (!s.open(TEMPER, now(sp)) || r != Strikes.Result.PARRIED && r != Strikes.Result.BLOCKED || !Spells.common(sp)) return;
        Manifest.close(sp, s, TEMPER);
        Forms.run(sp, O, TEMPER, foe.position(), 1);
        Manifest.draw(sp, s, TEMPER, 1, foe.position(), sp.position(), 0, 18, false);
        Manifest.react(sp, s);
    }

    @Override public float guard(ServerPlayer sp, State s, LivingEntity foe, boolean common) {
        if (s.open(VALVE, now(sp))) { Manifest.close(sp, s, VALVE); com.ohm.campaign.Journey.say(sp, 1, "", "ohm.dica.orun.valvula"); Manifest.sync(sp); } // perdeu a concentração
        return 1;
    }

    @Override public void tick(ServerPlayer sp, State s, int n) {
        if (s.open(VALVE, n)) {
            if (s.until[VALVE] - n <= 1) blow(sp, s);
            else if (n % 20 == 0) Manifest.sound(sp, "orun_vapor", 0.35f, 1.5f);
        }
        if (n % 4 != 0) return;
        if (s.open(GRAFT, n)) seed(sp, s, n);
        if (s.open(DEW, n)) for (LivingEntity e : Spells.near(sp, s.at[DEW], 2)) Orun.mark(sp, e, 1, 40);
        if (s.open(TRAIL, n) && s.at[TRAIL] != null && s.until[TRAIL] - n < 68) cross(sp, s, n);
        if (s.open(PATH, n)) { walk(sp, s, sp); for (ServerPlayer o : Manifest.group(sp, 14)) walk(sp, s, o); }
        if (s.open(GROVE, n) && (s.until[GROVE] - n) / 4 == 9) Manifest.sound(sp, s.at[GROVE], "orun_raiz", 0.8f, 0.7f);
        if (!barks.isEmpty()) for (Iterator<Bark> it = barks.values().iterator(); it.hasNext(); ) if (it.next().until < n) it.remove();
    }

    /** A semente bebe a primeira água que encosta. */
    private static void seed(ServerPlayer sp, State s, int n) {
        LivingEntity on = s.seedOn;
        if (on != null && !on.isAlive()) { Manifest.close(sp, s, GRAFT); return; }
        Vec3 at = on == null ? s.at[GRAFT] : on.position();
        if (on != null && !Orun.has(sp, on, 1) || on == null && !damp(sp, at, 1) && Spells.near(sp, at, 1.6).stream().noneMatch(e -> Orun.has(sp, e, 1))) return;
        if (on == null && Spells.near(sp, at, 2.4).isEmpty()) return; // espera alguém pisar
        Manifest.close(sp, s, GRAFT);
        s.wet = true;
        Forms.run(sp, O, GRAFT, at, 1);
        Manifest.draw(sp, s, GRAFT, 1, at, sp.position(), -1, 24, false);
        Manifest.sound(sp, at, "orun_raiz", 0.9f, 1.3f);
        Manifest.react(sp, s);
        Manifest.sync(sp);
    }

    private static void cross(ServerPlayer sp, State s, int n) {
        Vec3 a = s.at[TRAIL], ab = s.to[TRAIL].subtract(a);
        double len = Math.max(0.01, ab.horizontalDistanceSqr());
        for (LivingEntity e : Spells.near(sp, a.lerp(s.to[TRAIL], 0.5), ab.length() / 2 + 1)) {
            Vec3 p = e.position().subtract(a);
            double k = Math.max(0, Math.min(1, (p.x * ab.x + p.z * ab.z) / len));
            if (a.add(ab.scale(k)).subtract(e.position()).horizontalDistance() > 0.7 + e.getBbWidth() / 2 || Math.abs(p.y) > 1.5) continue;
            Orun.mark(sp, e, 0, Orun.MARK);
            Manifest.close(sp, s, TRAIL);
            Forms.run(sp, O, TRAIL, e.position(), ab, 1, List.of(new Beat(Shape.PILLAR, 0.9, 2, 3f, 8f, Act.NONE, 1, false, 0)));
            Manifest.react(sp, s);
            Manifest.sync(sp);
            return;
        }
    }

    private static void walk(ServerPlayer owner, State s, ServerPlayer who) {
        Vec3 p = who.position().subtract(s.at[PATH]);
        double along = p.dot(s.to[PATH]);
        if (along < -0.5 || along > 6.5 || Math.abs(p.dot(Spells.right(s.to[PATH]))) > 1.3 || Math.abs(p.y) > 1.5) return;
        int bit = 1 << (who.getId() & 31);
        if ((s.n[PATH] & bit) != 0) return; // uma vez por caminho
        s.n[PATH] |= bit;
        strides.put(who.getUUID(), s.until[PATH]);
        Manifest.sound(owner, who.position(), "poder_orun_11", 0.4f, 1.5f);
        if (who != owner) Manifest.gain(owner, s, Manifest.SHIELD);
    }

    @Override public void shut(ServerPlayer sp, State s, int k) {
        if (k == GRAFT) s.seedOn = null;
        if (k == DEW) Orun.unspot(sp, 1);
        if (k == BARK) barks.values().removeIf(b -> b.owner.equals(sp.getUUID()));
        if (k == PATH) strides.values().removeIf(v -> v < now(sp));
    }
}
