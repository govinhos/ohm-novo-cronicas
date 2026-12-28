package com.ohm.combat;

import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Power;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * O resto da árvore de Aethr (0.10.6, orientação 028): Eixo muda por onde o ataque vem, Massa muda quanto o corpo pesa, Âncora muda
 * onde ele está. Nada aqui atravessa parede, devolve vida ou dá invulnerabilidade.
 */
final class AethrTrail implements Manifest.Kit {
    static final int FEINT = 3, LOW = 4, PLUME = 5, PLUMB = 6, BACKSTEP = 7, MARGIN = 8, FACET = 9, COUNTER = 10, WIRE = 11, PRISMS = 12, SKY = 13, STARS = 14;
    private static final Power A = Power.AETHR;
    private static final int RECENT = 60;

    private static int now(ServerPlayer sp) { return Manifest.now(sp); }
    private static boolean far(State s) { return Powers.Grip.of(s.arm).far(); }
    private static int left(ServerPlayer sp, State s, int k) { return Math.max(1, s.until[k] - now(sp)); }
    /** Onde a mira toca o chão, até {@code r}. */
    private static Vec3 aim(ServerPlayer sp, double r) { return Orun.aim(sp, r); }

    @Override public String refuse(ServerPlayer sp, State s, int k) {
        return switch (k) {
            case PLUME -> landing(sp) == null ? "ohm.dica.aethr.pouso" : null;
            case FACET -> face(sp) == null ? "ohm.dica.aethr.face" : null;
            case COUNTER -> now(sp) - s.parryAt > RECENT ? "ohm.dica.poder.aparo" : null;
            case BACKSTEP, MARGIN, STARS -> !sp.onGround() ? "ohm.dica.aethr.chao" : null;
            default -> null;
        };
    }

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        switch (k) {
            case FEINT -> { // larga o que preparava e deixa a silhueta no lugar
                Bow.cancel(sp);
                Spells.cancel(sp);
                Vec3 way = Spells.right(d).scale(side == 1 ? -1 : 1);
                s.at[k] = me;
                Manifest.step(sp, way, 2);
                Manifest.draw(sp, s, k, 0, me, me.add(way.scale(2)), 0, 24, false);
            }
            case LOW -> Manifest.draw(sp, s, k, 0, me, me, 0, Powers.window(A, k), true);
            case PLUME -> {
                Vec3 to = landing(sp), way = to.subtract(me);
                double far = way.horizontalDistance();
                Vec3 v = Forms.flat(way).scale(far * 0.19);
                sp.setDeltaMovement(v.x, 0.30, v.z);
                sp.hurtMarked = true;
                sp.fallDistance = 0;
                s.at[k] = me;
                Manifest.draw(sp, s, k, 0, me, to, 0, 20, false);
            }
            case PLUMB -> Manifest.draw(sp, s, k, 0, me, me, 1.4, Powers.window(A, k), true);
            case BACKSTEP -> { s.at[k] = me; Manifest.draw(sp, s, k, 0, me, me, 0, Powers.window(A, k), true); }
            case MARGIN -> { s.at[k] = me; Manifest.draw(sp, s, k, 0, me, me, 1.2, Powers.window(A, k), true); }
            case FACET -> {
                BlockHitResult f = face(sp);
                Vec3 n = Vec3.atLowerCornerOf(f.getDirection().getNormal());
                s.at[k] = f.getLocation().add(n.scale(0.05));
                s.to[k] = n;
                Manifest.draw(sp, s, k, 0, s.at[k], n, 0.9, Powers.window(A, k), true);
            }
            case COUNTER -> { s.parryAt = -1000; Manifest.draw(sp, s, k, 0, me, me, 0, Powers.window(A, k), true); }
            case WIRE -> {
                s.at[k] = aim(sp, 10);
                Manifest.draw(sp, s, k, 0, s.at[k], s.at[k], 0, Powers.window(A, k), true);
            }
            case PRISMS -> {
                s.at[k] = me.add(d.scale(2.6)).add(Spells.right(d).scale(side == 1 ? -1.4 : 1.4)).add(0, 1.3, 0);
                s.to[k] = aim(sp, 16);
                chamber(sp, s, 0);
            }
            case SKY -> {
                s.at[k] = aim(sp, 12);
                Forms.run(sp, A, k, s.at[k], 1 / Powers.Grip.scale(s.arm)); // a área é a mesma com qualquer arma
                // 0.10.11: o desenho durava 62 e caía 16 ticks depois do dano; ele cai a 6 do fim, no mesmo tick do golpe
                boolean film = Sample.films(sp) || Four.on(sp, s);
                Vec3 sky = s.at[k];
                Manifest.draw(sp, s, k, film ? 5 : 0, sky, sky, 4, Sample.SKY_FALL + 6, false);
                if (film) {
                    Manifest.sound(sp, sky.add(0, 6, 0), "aethr5_ceu", 1.2f, 1f);
                    Sample.later(sp, Sample.SKY_FALL, () -> { Manifest.draw(sp, s, k, 6, sky, sky, 4, 30, false); Manifest.sound(sp, sky, "aethr5_firmamento", 1.4f, 1f);
                        for (LivingEntity e : Spells.near(sp, sky, 4)) if (Spells.heavy(e) && e.position().subtract(sky).horizontalDistance() <= 4 + e.getBbWidth() / 2) Lei.fell(e, 46); }); // 0.10.47: o céu inteiro em cima dele: o chefe ajoelha
                }
            }
            default -> {
                s.at[k] = me;
                Manifest.draw(sp, s, k, 0, me, me, 0, Powers.window(A, k), true);
                int i = 0;
                for (ServerPlayer o : Manifest.group(sp, 7)) if (o.isCrouching() && i < 2) { // agachar é aceitar
                    stars.put(o.getUUID(), new Star(sp.getUUID(), o.position(), now(sp) + Powers.window(A, k), now(sp) + 15));
                    Manifest.draw(sp, s, k, 1 + i++, o.position(), o.position(), 0, Powers.window(A, k), false);
                }
            }
        }
    }

    @Override public boolean again(ServerPlayer sp, State s, int k, int side) {
        if (!s.open(k, now(sp))) return false;
        switch (k) {
            case MARGIN -> retreat(sp, s, sp);
            case WIRE -> stretch(sp, s);
            case PRISMS -> { s.to[k] = aim(sp, 16); chamber(sp, s, 1); } // muda o ponto marcado
            case STARS -> {
                if (s.n[k] > 0 || s.at[k] == null) return true;
                Vec3 from = sp.position();
                if (!leap(sp, s.at[k])) return true;
                s.n[k] = 1;
                Forms.run(sp, A, k, from, 1);
                Manifest.draw(sp, s, k, 3, from, sp.position(), 0, 22, false);
                Manifest.sound(sp, "poder_aethr_15_volta", 1f, 1f);
                Manifest.close(sp, s, k);
            }
            default -> { }
        }
        return true;
    }

    // ------------------------------------------------------------------ Eixo
    private static BlockHitResult face(ServerPlayer sp) {
        Vec3 eye = sp.getEyePosition();
        BlockHitResult h = sp.level().clip(new ClipContext(eye, eye.add(Spells.dir(sp).scale(12)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, sp));
        return h.getType() == HitResult.Type.MISS || h.getDirection() == Direction.DOWN || !sp.level().getBlockState(h.getBlockPos()).isCollisionShapeFullBlock(sp.level(), h.getBlockPos()) ? null : h;
    }

    private static void low(ServerPlayer sp, State s) {
        Manifest.close(sp, s, LOW);
        Vec3 d = Forms.flat(Spells.dir(sp)), me = sp.position();
        Forms.Cast c = Forms.run(sp, A, LOW, me, 1);
        c.low = true;
        Manifest.draw(sp, s, LOW, 1, me, me.add(d.scale(5)), 0, 16, false);
        Manifest.sync(sp);
    }

    /** O ataque encontrou a face marcada: sai dela rumo à mira, só com o alcance que sobrava. */
    private static void ricochet(ServerPlayer sp, State s, double gone) {
        Vec3 from = s.at[FACET], eye = sp.getEyePosition(), d = Spells.dir(sp), end = Spells.wall(sp, eye, eye.add(d.scale(18)));
        Vec3 way = end.subtract(from);
        if (way.dot(s.to[FACET]) < 0) way = way.subtract(s.to[FACET].scale(2 * way.dot(s.to[FACET]))); // para dentro da pedra não há saída: espelha
        Vec3 to = Spells.wall(sp, from, from.add(way.normalize().scale(Math.max(3, 16 - gone))));
        Manifest.close(sp, s, FACET);
        List<LivingEntity> on = Spells.along(sp, from, to, 0.6);
        Vec3 stop = on.isEmpty() ? to : on.get(0).getBoundingBox().getCenter();
        Manifest.draw(sp, s, FACET, 1, from, stop, 0, 16, false);
        if (!on.isEmpty()) { Forms.run(sp, A, FACET, on.get(0).position(), 1); Manifest.react(sp, s); }
        Manifest.sync(sp);
    }

    /** Câmara de Prismas: cada ataque entra num vértice e sai no ponto marcado. Três faces, três ataques. */
    private static void chamber(ServerPlayer sp, State s, int moved) { Manifest.draw(sp, s, PRISMS, s.n[PRISMS] + moved * 10, s.at[PRISMS], s.to[PRISMS], 0, left(sp, s, PRISMS), true); }
    private static void refract(ServerPlayer owner, State s, ServerPlayer by) {
        int n = now(owner);
        if (!s.open(PRISMS, n) || n - s.foldAt < 8) return;
        s.foldAt = n;
        s.n[PRISMS]++;
        Manifest.draw(owner, s, PRISMS, 20, s.at[PRISMS], s.to[PRISMS], 0, 16, false);
        Manifest.sound(owner, s.to[PRISMS], "poder_aethr_13_dobra", 1f, 0.9f + 0.1f * s.n[PRISMS]);
        Forms.run(by, A, PRISMS, s.to[PRISMS], 1);
        s.reactions++;
        if (s.n[PRISMS] >= 3) Manifest.close(owner, s, PRISMS); else chamber(owner, s, 0);
        Manifest.sync(owner);
    }

    // ------------------------------------------------------------------ Massa
    /** Pouso firme à frente, sobre terreno baixo ou lâmina d'água; nunca do outro lado de um abismo. */
    private static Vec3 landing(ServerPlayer sp) {
        Vec3 d = Forms.flat(Spells.dir(sp)), me = sp.position();
        for (double r = 3; r >= 1; r -= 0.5) {
            Vec3 top = me.add(d.scale(r)).add(0, 1.1, 0), low = Spells.wall(sp, top, top.add(0, -2.6, 0));
            if (low.y <= top.y - 2.59 || Spells.wall(sp, me.add(0, 1.2, 0), top.add(0, 0.2, 0)).distanceTo(top.add(0, 0.2, 0)) > 0.05) continue;
            if (sp.level().noCollision(sp, sp.getBoundingBox().move(low.subtract(me)).move(0, 0.05, 0))) return low;
        }
        return null;
    }

    // ------------------------------------------------------------------ Âncora
    /** Volta a um ponto por rota livre, com piso conferido de novo na chegada. */
    private static boolean leap(ServerPlayer sp, Vec3 to) {
        Vec3 from = sp.position();
        if (from.distanceTo(to) > 14 || Aethr.rupture(sp, from, to) != null || !Aethr.stands(sp, to)) { com.ohm.campaign.Journey.say(sp, 1, "", "ohm.dica.aethr.rompido"); return false; }
        Bow.cancel(sp);
        sp.teleportTo(to.x, to.y, to.z);
        sp.fallDistance = 0;
        return true;
    }

    private static void retreat(ServerPlayer owner, State s, ServerPlayer who) {
        Vec3 way = s.at[MARGIN].subtract(who.position());
        double gap = Math.min(2, way.horizontalDistance());
        if (gap < 0.4) return;
        Vec3 from = who.position();
        if (Manifest.step(who, way, gap) == 0) return;
        Manifest.draw(owner, s, MARGIN, 1, from, s.at[MARGIN], 0, 16, false);
        Manifest.sound(owner, from, "aethr_retorno", 0.8f, 1.3f);
        Manifest.close(owner, s, MARGIN);
        if (who != owner || !Spells.near(owner, from, 4).isEmpty()) Manifest.gain(owner, s, Manifest.SHIELD); // recuo de perigo de verdade
        Manifest.sync(owner);
    }

    /** Há uma margem aberta por outro jogador perto deste alvo? Gasta-a. */
    static Vec3 margin(ServerPlayer by, LivingEntity e) {
        for (ServerPlayer o : Manifest.group(by, 16)) {
            State s = Manifest.of(o);
            if (s == null || s.power != A || !s.open(MARGIN, now(o)) || s.at[MARGIN].distanceTo(e.position()) > 9) continue;
            Vec3 at = s.at[MARGIN];
            Manifest.close(o, s, MARGIN);
            Manifest.gain(o, s, Manifest.REACTION);
            Manifest.sync(o);
            return at;
        }
        return null;
    }

    private static void stretch(ServerPlayer sp, State s) {
        if (s.to[WIRE] != null) return;
        Vec3 b = aim(sp, 12), a = s.at[WIRE];
        if (a.distanceTo(b) < 1.5 || a.distanceTo(b) > 9 || cut(sp, a, b)) { com.ohm.campaign.Journey.say(sp, 1, "", "ohm.dica.aethr.fio"); return; }
        s.to[WIRE] = b;
        s.until[WIRE] = now(sp) + 100;
        Manifest.draw(sp, s, WIRE, 1, a, b, 0, 100, true);
        Manifest.sound(sp, a.lerp(b, 0.5), "aethr_ancora", 0.8f, 1.4f);
    }
    private static boolean cut(ServerPlayer sp, Vec3 a, Vec3 b) { Vec3 u = a.add(0, 0.45, 0), v = b.add(0, 0.45, 0); return Spells.wall(sp, u, v).distanceTo(v) > 0.1; }

    private record Star(java.util.UUID owner, Vec3 at, int until, int from) {}
    private static final java.util.Map<java.util.UUID, Star> stars = new java.util.HashMap<>();
    static void clean() { stars.clear(); }

    // ------------------------------------------------------------------ o combate avisa
    @Override public void swung(ServerPlayer sp, State s) {
        int n = now(sp);
        if (s.open(LOW, n)) low(sp, s);
        if (s.open(BACKSTEP, n)) { s.at[BACKSTEP] = sp.position(); s.n[BACKSTEP] = n; }
        if (s.open(FACET, n) && s.at[FACET].distanceTo(sp.getEyePosition()) < 3.4) ricochet(sp, s, s.at[FACET].distanceTo(sp.getEyePosition()));
        if (s.open(PRISMS, n)) refract(sp, s, sp);
    }

    @Override public void contact(ServerPlayer sp, State s, Vec3 at, LivingEntity e) {
        int n = now(sp);
        if (s.arm == null) return;
        if (far(s)) {
            if (s.open(LOW, n)) low(sp, s);
            if (s.open(FACET, n) && at.distanceTo(s.at[FACET]) < 1.8) ricochet(sp, s, at.distanceTo(sp.getEyePosition()));
            if (s.open(PRISMS, n)) refract(sp, s, sp);
        }
        if (e == null) return;
        if (s.open(BACKSTEP, n)) {
            Vec3 way = far(s) || s.at[BACKSTEP] == null ? sp.position().subtract(e.position()) : s.at[BACKSTEP].subtract(sp.position());
            if (way.horizontalDistance() < 0.6) way = sp.position().subtract(e.position());
            Vec3 from = sp.position();
            Manifest.close(sp, s, BACKSTEP);
            Manifest.step(sp, way, 2);
            Manifest.draw(sp, s, BACKSTEP, 1, from, from.add(Forms.flat(way).scale(2)), 0, 16, false);
            Forms.run(sp, A, BACKSTEP, e.position(), 1);
            Manifest.react(sp, s);
        }
        if (s.open(COUNTER, n)) {
            Manifest.close(sp, s, COUNTER);
            Manifest.draw(sp, s, COUNTER, 1, e.position(), sp.position(), 0, 18, false);
            Forms.run(sp, A, COUNTER, e.position(), 1);
            Manifest.react(sp, s);
        }
        Manifest.sync(sp);
    }

    /** Aliado que ataca ao lado do vértice adere à câmara. */
    @Override public void joined(ServerPlayer owner, State s, ServerPlayer ally, Vec3 at, LivingEntity e) {
        if (s.open(PRISMS, now(owner)) && s.at[PRISMS].distanceTo(ally.position().add(0, 1, 0)) < 3) refract(owner, s, ally);
    }

    @Override public float guard(ServerPlayer sp, State s, LivingEntity foe, boolean common) {
        if (!common || !s.open(PLUMB, now(sp))) return 1;
        Manifest.brace(sp, s, 0.85); // o golpe fere; o empurrão desce pelos pés
        if (s.n[PLUMB]++ == 0) {
            Forms.run(sp, A, PLUMB, sp.position(), 1);
            Manifest.draw(sp, s, PLUMB, 1, sp.position(), foe.position(), 2.8, 16, false);
            Manifest.gain(sp, s, Manifest.SHIELD);
        }
        return 1;
    }

    @Override public void tick(ServerPlayer sp, State s, int n) {
        if (s.open(PLUME, n) && n - (s.until[PLUME] - Powers.window(A, PLUME)) > 3 && (sp.onGround() || sp.isInWater())) { // pousou: ataca
            Manifest.close(sp, s, PLUME);
            Forms.run(sp, A, PLUME, sp.position().add(Forms.flat(Spells.dir(sp)).scale(1.6)), 1);
            Manifest.draw(sp, s, PLUME, 1, sp.position(), sp.position(), 0, 14, false);
            Manifest.sync(sp);
        }
        if (s.open(PLUME, n)) sp.fallDistance = 0;
        if (s.open(BACKSTEP, n) && s.n[BACKSTEP] > 0 && n - s.n[BACKSTEP] > 16) { Manifest.close(sp, s, BACKSTEP); Bow.slowFor(sp, 14); Manifest.sync(sp); } // errou: fica exposto
        if (s.open(MARGIN, n) && n % 4 == 0) for (ServerPlayer o : Manifest.group(sp, 9)) if (o.isCrouching() && s.open(MARGIN, n)) retreat(sp, s, o);
        if (s.open(WIRE, n) && s.to[WIRE] != null) wire(sp, s, n);
        if (s.open(SKY, n) && s.until[SKY] - n == 4) Manifest.sound(sp, s.at[SKY], "poder_aethr_14_queda", 1.4f, 1f);
        if (!stars.isEmpty() && n % 2 == 0) stars.entrySet().removeIf(x -> {
            Star t = x.getValue();
            if (!t.owner.equals(sp.getUUID())) return false;
            ServerPlayer o = sp.server.getPlayerList().getPlayer(x.getKey());
            if (o == null || n > t.until) return true;
            if (n < t.from || !o.isCrouching()) return false;
            leap(o, t.at);
            return true;
        });
    }

    private static void wire(ServerPlayer sp, State s, int n) {
        Vec3 a = s.at[WIRE], b = s.to[WIRE], ab = b.subtract(a);
        if (n % 10 == 0 && cut(sp, a, b)) { Manifest.close(sp, s, WIRE); Manifest.sync(sp); return; }
        double len = Math.max(0.01, ab.horizontalDistanceSqr());
        for (LivingEntity e : Spells.near(sp, a.lerp(b, 0.5), ab.length() / 2 + 1)) {
            Vec3 p = e.position().subtract(a);
            double k = Math.max(0, Math.min(1, (p.x * ab.x + p.z * ab.z) / len));
            Vec3 on = a.add(ab.scale(k));
            if (on.subtract(e.position()).horizontalDistance() > 0.3 + e.getBbWidth() / 2 || Math.abs(on.y - e.getY()) > 1.5) continue;
            Manifest.close(sp, s, WIRE);
            Forms.run(sp, A, WIRE, e.position(), 1);
            Manifest.draw(sp, s, WIRE, 2, a, b, k, 16, false);
            Manifest.react(sp, s);
            Manifest.sync(sp);
            return;
        }
    }

    @Override public void shut(ServerPlayer sp, State s, int k) { if (k == STARS) stars.values().removeIf(t -> t.owner.equals(sp.getUUID())); }
}
