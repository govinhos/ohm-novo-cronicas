package com.ohm.combat;

import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Power;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * O resto da árvore de Nhar (0.10.6, orientação 028): Tendão alcança e dá ritmo, Pele segura o contato comum, Muda troca a postura do
 * corpo inteiro. O corpo se adapta ao que acabou de acontecer: quase tudo pede um acerto ou uma defesa antes.
 */
final class NharTrail implements Manifest.Kit {
    static final int CLAW = 3, TAUT = 4, SHOULDER = 5, SHED = 6, DASH = 7, STONE = 8, PULSE = 9, REPLY = 10, SWAP = 11, HUNT = 12, BASTION = 13, ANCIENT = 14;
    private static final Power N = Power.NHAR;
    private static final int RECENT = 60;
    /** A fibra solta no pulso entre estes ticks do preparo. */
    static final int TAUT_FROM = 14, TAUT_TO = 28;

    private static int now(ServerPlayer sp) { return Manifest.now(sp); }
    private static int left(ServerPlayer sp, State s, int k) { return Math.max(1, s.until[k] - now(sp)); }
    private static boolean far(State s) { return Powers.Grip.of(s.arm.family()).far(); }

    @Override public String refuse(ServerPlayer sp, State s, int k) {
        int n = now(sp);
        return switch (k) {
            case CLAW -> n - s.hitAt > 40 || s.prey == null || !s.prey.isAlive() || s.prey.distanceTo(sp) > 6 ? "ohm.dica.nhar.sem_acerto" : null;
            case SHED -> n - Math.max(s.plateAt, s.rightAt) > RECENT ? "ohm.dica.nhar.sem_placa" : null;
            case REPLY -> n - Math.max(s.rightAt, s.parryAt) > RECENT ? "ohm.dica.nhar.sem_defesa" : null;
            case HUNT -> seen(sp) == null ? "ohm.dica.nhar.sem_presa" : null;
            default -> null;
        };
    }

    static LivingEntity seen(ServerPlayer sp) {
        Vec3 eye = sp.getEyePosition();
        List<LivingEntity> l = Spells.along(sp, eye, Spells.wall(sp, eye, eye.add(Spells.dir(sp).scale(16))), 0.8);
        if (!l.isEmpty() || !com.ohm.yard.Lab.free(sp)) return l.isEmpty() ? null : l.get(0);
        LivingEntity best = null; // Tudo livre: sem ninguém na mira, o mais próximo à vista
        for (LivingEntity e : Spells.near(sp, sp.position(), 16)) if (Spells.clear(sp, eye, e) && (best == null || e.distanceToSqr(sp) < best.distanceToSqr(sp))) best = e;
        return best;
    }

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        int n = now(sp), life = Powers.window(N, k);
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        switch (k) {
            case CLAW -> { // contorna o flanco escolhido, sem atravessar
                Vec3 to = Forms.flat(s.prey.position().subtract(me)), way = Spells.right(to).scale(side == 1 ? -1 : 1).add(to.scale(0.35));
                Manifest.step(sp, way, 1.5);
                Manifest.draw(sp, s, k, 0, me, me.add(Forms.flat(way).scale(1.5)), side == 1 ? -1 : 1, 20, false);
            }
            case SHOULDER -> { s.n[k] = side == 1 ? -1 : 1; Manifest.draw(sp, s, k, 0, me, me, s.n[k], life, true); }
            case SHED -> {
                s.plateAt = s.rightAt = -1000;
                sp.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                Manifest.step(sp, d.scale(-1), 1.6);
                Manifest.draw(sp, s, k, 0, me, me.subtract(d), 0, 40, false);
            }
            case DASH -> {
                s.n[k] = side == 1 ? -1 : 1;
                Manifest.step(sp, d, 3.5);
                Manifest.draw(sp, s, k, 0, me, me.add(d.scale(3.5)), 0, life, true);
            }
            case STONE -> { Nhar.step(sp, k, -0.35); Manifest.draw(sp, s, k, 0, me, me, 0, life, true); }
            case REPLY -> { s.rightAt = s.parryAt = -1000; Manifest.draw(sp, s, k, 0, me, me, 0, life, true); }
            case HUNT -> {
                s.quarry = seen(sp);
                Manifest.draw(sp, s, k, 0, s.quarry.position(), me, s.quarry.getId(), life, true);
            }
            case BASTION -> { Nhar.step(sp, k, -0.3); Manifest.draw(sp, s, k, 0, me, me.add(d), 0, life, true); }
            case ANCIENT -> {
                if (s.open(2, n)) Manifest.close(sp, s, 2); // toma o lugar da Muda
                s.answer = 0;
                Nhar.become(sp, s, side == 2 || side == 0 && n - s.rightAt < 40 ? Nhar.SHELL : Nhar.PREDATOR); // esquerda Predador, direita Carapaça
                Manifest.draw(sp, s, k, s.form, me, me, 0, life, true);
            }
            default -> Manifest.draw(sp, s, k, 0, me, me, 0, life, true);
        }
    }

    /** Uma ordem só: enquanto vale, a tecla não cobra de novo. */
    @Override public boolean again(ServerPlayer sp, State s, int k, int side) { return s.open(k, now(sp)); }

    // ------------------------------------------------------------------ ataque
    @Override public void swung(ServerPlayer sp, State s) {
        int n = now(sp);
        if (s.open(TAUT, n)) loose(sp, s, sp.position().add(Forms.flat(Spells.dir(sp)).scale(2)));
        if (s.open(DASH, n) && s.dashAt < 0) s.dashAt = n;
    }

    /** Fibra Tensa: só o tempo certo converte. Cedo ou tarde o golpe sai comum. */
    private static void loose(ServerPlayer sp, State s, Vec3 at) {
        int held = Powers.window(N, TAUT) - (s.until[TAUT] - now(sp));
        boolean good = held >= TAUT_FROM && held <= TAUT_TO;
        Manifest.close(sp, s, TAUT);
        Manifest.draw(sp, s, TAUT, good ? 2 : 1, sp.position(), at, 0, 16, false);
        if (good) { Forms.run(sp, N, TAUT, at, 1); Manifest.react(sp, s); }
        Manifest.sync(sp);
    }

    @Override public void contact(ServerPlayer sp, State s, Vec3 at, LivingEntity e) {
        int n = now(sp);
        if (s.arm == null) return;
        if (far(s) && s.open(TAUT, n)) loose(sp, s, at);
        if (e == null) return;
        Vec3 to = Forms.flat(e.position().subtract(sp.position()));
        if (s.open(DASH, n) && (e.distanceTo(sp) < 5 || far(s))) {
            Vec3 way = Spells.right(to).scale(s.n[DASH]);
            Manifest.close(sp, s, DASH);
            Manifest.step(sp, way, 1.6);
            Forms.run(sp, N, DASH, e.position(), 1);
            Manifest.draw(sp, s, DASH, 1, sp.position(), sp.position().add(way), 0, 16, false);
            Manifest.react(sp, s);
        }
        if (s.open(PULSE, n)) pulse(sp, s, e, n);
        if (s.open(REPLY, n)) {
            Manifest.close(sp, s, REPLY);
            Forms.run(sp, N, REPLY, e.position(), 1);
            Manifest.draw(sp, s, REPLY, 1, e.position(), sp.position(), 0, 20, false);
            Manifest.react(sp, s);
        }
        if (s.open(SWAP, n)) swap(sp, s, 1, e);
        if (s.open(HUNT, n) && e == s.quarry) hunt(sp, s, e, n);
        if (s.open(ANCIENT, n) && s.answer == 2) { // a resposta que a mudança preparou
            s.answer = 3;
            Forms.run(sp, N, ANCIENT, e.position(), 1);
            if (e instanceof Poised p) p.addPosture(24);
            Manifest.draw(sp, s, ANCIENT, 20, e.position(), sp.position(), 0, 22, false);
            Manifest.sound(sp, e.position(), "poder_nhar_15_resposta", 1.2f, 1f);
        }
        Manifest.sync(sp);
    }

    /** Dois acertos com o corpo andando entre eles abrem um terceiro gesto, que cobra vigor e não abre outra cadeia. */
    private static void pulse(ServerPlayer sp, State s, LivingEntity e, int n) {
        Vec3 was = s.at[PULSE];
        if (was != null && (was.distanceTo(sp.position()) < 0.7 || n - s.pulseAt < 6)) return;
        s.at[PULSE] = sp.position();
        s.pulseAt = n;
        if (++s.n[PULSE] < 2) { Manifest.draw(sp, s, PULSE, 1, sp.position(), sp.position(), 0, left(sp, s, PULSE), true); return; }
        Manifest.close(sp, s, PULSE);
        if (!Vigor.spend(sp, 10)) return;
        Forms.run(sp, N, PULSE, e.position(), 1);
        Manifest.draw(sp, s, PULSE, 2, e.position(), sp.position(), 0, 18, false);
        Manifest.react(sp, s);
    }

    /** Caçada: cada acerto na presa abre um passo para o lado em que o jogador anda. Sem linha de visão, não avança. */
    private static void hunt(ServerPlayer sp, State s, LivingEntity e, int n) {
        if (n - s.huntAt < 8 || !Spells.clear(sp, sp.getEyePosition(), e)) return;
        s.huntAt = n;
        s.n[HUNT]++;
        Vec3 to = Forms.flat(e.position().subtract(sp.position())), right = Spells.right(to), v = new Vec3(sp.getX() - s.was.x, 0, sp.getZ() - s.was.z);
        double lean = v.dot(right);
        if (Math.abs(lean) < 0.02) lean = s.n[HUNT] % 2 == 0 ? -1 : 1;
        Vec3 way = right.scale(Math.signum(lean)), from = sp.position();
        if (!far(s)) Manifest.step(sp, way.add(to.scale(0.4)), 2);
        Forms.run(sp, N, HUNT, e.position(), 1);
        if (s.n[HUNT] >= 3) {
            if (e instanceof Poised p) { p.addPosture(28); if (!Spells.heavy(e)) p.interrupt(); }
            Manifest.sound(sp, e.position(), "poder_nhar_13_fecho", 1.2f, 1f);
        } else Manifest.sound(sp, e.position(), "nhar_garra", 1f, 0.9f + 0.15f * s.n[HUNT]);
        Manifest.draw(sp, s, HUNT, 10 + s.n[HUNT], from, e.position(), Math.signum(lean), 20, false);
        s.reactions++;
        if (s.n[HUNT] >= 3) Manifest.close(sp, s, HUNT); else Manifest.draw(sp, s, HUNT, s.n[HUNT], e.position(), sp.position(), e.getId(), left(sp, s, HUNT), true);
    }

    /** Troca de Pele: guarda a primeira ação; a oposta, feita com precisão, volta mais depressa. {@code what}: 1 ataque, 2 guarda. */
    private static void swap(ServerPlayer sp, State s, int what, LivingEntity e) {
        if (s.n[SWAP] == 0) { s.n[SWAP] = what; Manifest.draw(sp, s, SWAP, what, sp.position(), sp.position(), 0, left(sp, s, SWAP), true); return; }
        if (s.n[SWAP] == what) return;
        Manifest.close(sp, s, SWAP);
        sp.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        Vigor.restore(sp, 8);
        Forms.run(sp, N, SWAP, e.position(), 1);
        Manifest.draw(sp, s, SWAP, 2 + what, sp.position(), e.position(), 0, 20, false);
        Manifest.react(sp, s);
    }

    // ------------------------------------------------------------------ defesa
    @Override public void defended(ServerPlayer sp, State s, Strikes.Result r, LivingEntity foe) {
        int n = now(sp);
        boolean right = r == Strikes.Result.PARRIED || r == Strikes.Result.BLOCKED;
        if (!right) return;
        if (s.open(SWAP, n)) swap(sp, s, 2, foe);
        if (s.open(BASTION, n) && s.n[BASTION] < 3 && Spells.common(sp) && Strikes.facing(sp, foe)) absorb(sp, s, foe);
        if (s.open(ANCIENT, n) && s.answer == 0 && r == Strikes.Result.PARRIED) { // só o aparo perfeito vira o corpo, e uma vez
            s.answer = 2;
            Nhar.become(sp, s, s.form == Nhar.PREDATOR ? Nhar.SHELL : Nhar.PREDATOR);
            Manifest.draw(sp, s, ANCIENT, s.form + 10, sp.position(), foe.position(), 0, left(sp, s, ANCIENT), true);
            Manifest.sound(sp, "poder_nhar_15_vira", 1.2f, 1f);
        }
    }

    private static void absorb(ServerPlayer sp, State s, LivingEntity foe) {
        s.n[BASTION]++;
        s.plateAt = now(sp);
        Manifest.brace(sp, s, 0.7);
        Forms.run(sp, N, BASTION, foe.position(), 1);
        Manifest.draw(sp, s, BASTION, 10 + s.n[BASTION], sp.position(), foe.position(), 0, 22, false);
        Manifest.sound(sp, "poder_nhar_14_racha", 1.1f, 1.1f - 0.1f * s.n[BASTION]);
        s.reactions++;
        if (s.n[BASTION] >= 3) Manifest.close(sp, s, BASTION); else Manifest.draw(sp, s, BASTION, s.n[BASTION], sp.position(), sp.position().add(Forms.flat(Spells.dir(sp))), 0, left(sp, s, BASTION), true);
        Manifest.sync(sp);
    }

    /** Quem está logo atrás das placas de alguém. */
    static float behind(ServerPlayer sp, LivingEntity foe, boolean common) {
        if (!common) return 1;
        for (ServerPlayer o : Manifest.group(sp, 3.5)) {
            State s = Manifest.of(o);
            if (s == null || s.power != N || !s.open(BASTION, now(o)) || s.n[BASTION] >= 3) continue;
            Vec3 d = Forms.flat(Spells.dir(o));
            if (sp.position().subtract(o.position()).dot(d) > -0.2 || foe.position().subtract(o.position()).dot(d) < 0) continue;
            absorb(o, s, foe);
            Manifest.gain(o, s, Manifest.SHIELD);
            return 0.6f;
        }
        return 1;
    }

    @Override public float guard(ServerPlayer sp, State s, LivingEntity foe, boolean common) {
        int n = now(sp);
        if (!common) return 1;
        if (s.open(SHOULDER, n) && Math.signum(Spells.right(Forms.flat(Spells.dir(sp))).dot(foe.position().subtract(sp.position()))) == s.n[SHOULDER]) {
            Manifest.brace(sp, s, 0.8);
            Manifest.draw(sp, s, SHOULDER, 1, sp.position(), foe.position(), s.n[SHOULDER], 16, false);
            Manifest.close(sp, s, SHOULDER);
            s.plateAt = n;
            Manifest.gain(sp, s, Manifest.SHIELD);
            Manifest.sound(sp, "nhar_placa", 0.9f, 1.3f);
            Manifest.sync(sp);
        }
        if (s.open(STONE, n)) { Manifest.brace(sp, s, 0.85); if (s.n[STONE]++ == 0) Manifest.gain(sp, s, Manifest.SHIELD); }
        if (s.open(BASTION, n) && s.n[BASTION] < 3 && Strikes.facing(sp, foe)) { absorb(sp, s, foe); return 0.55f; }
        return 1;
    }

    // ------------------------------------------------------------------ andamento
    @Override public void tick(ServerPlayer sp, State s, int n) {
        if (s.open(STONE, n) && Vigor.sinceDodge(sp) >= 0) { Manifest.close(sp, s, STONE); Manifest.sync(sp); } // rolar solta os pés
        if (s.open(TAUT, n) && Powers.window(N, TAUT) - (s.until[TAUT] - n) == TAUT_FROM) Manifest.sound(sp, "nhar_fibra", 0.5f, 1.6f); // o pulso: agora
        if (s.dashAt >= 0 && n - s.dashAt > 14) { s.dashAt = -1; if (s.open(DASH, n)) { Manifest.close(sp, s, DASH); Manifest.sync(sp); } }
        if (s.open(HUNT, n) && (s.quarry == null || !s.quarry.isAlive() || s.quarry.level() != sp.level())) { Manifest.close(sp, s, HUNT); Manifest.sync(sp); }
        s.was = sp.position();
    }

    @Override public void shut(ServerPlayer sp, State s, int k) {
        switch (k) {
            case STONE, BASTION -> Nhar.step(sp, k, 0);
            case DASH -> s.dashAt = -1;
            case HUNT -> s.quarry = null;
            case ANCIENT -> { s.form = 0; Manifest.unbody(sp, 3); }
            default -> { }
        }
    }

    @Override public int shape(State s, int n) { return s.open(HUNT, n) || s.open(ANCIENT, n) && s.form == Nhar.PREDATOR ? 6 : s.open(TAUT, n) || s.open(PULSE, n) ? 5 : 0; }
}
