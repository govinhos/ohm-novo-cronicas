package com.ohm.combat;

import com.ohm.campaign.Journey;
import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Act;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Power;
import com.ohm.combat.Powers.Shape;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Avesso, a quarta via (0.10.7, orientação 029). Cada carta escreve uma exceção às regras da luta e cobra por ela; só uma vale por vez,
 * e abrir outra fecha a anterior. O preço está escrito na ficha: errar de verdade, repetir o mesmo golpe, deixar o escudo quebrar,
 * ficar sem apoio, plantar a testemunha antes, não sair da área. Nada aqui muda o inimigo por trás do pano.
 */
final class Avesso implements Manifest.Kit {
    static final int ERROR = 15, NAME = 16, PAGE = 17, ABSENCE = 18, WITNESS = 19, DUEL = 20, CLAUSE = 21, MARGIN = 22, EMBER = 23, BONE = 24;
    private static final Power V = Power.AVESSO;
    /** Segunda linha da Cláusula: um índice que nenhuma habilidade usa. */
    private static final int TWIN = 14;
    private static final double AREA = 4.5;
    /** Tempo que cada empréstimo tira da regra aberta. */
    private static final int LOAN = 40;

    private static int now(ServerPlayer sp) { return Manifest.now(sp); }
    private static int left(ServerPlayer sp, State s, int k) { return Math.max(1, s.until[k] - now(sp)); }
    /** A regra em vigor (15 a 20), ou −1. */
    private static int rule(ServerPlayer sp, State s) { for (int k = ERROR; k <= DUEL; k++) if (s.open(k, now(sp))) return k; return -1; }

    /** Inventário de Ausências em vigor: o apoio (F) está entregue. */
    static boolean barred(ServerPlayer sp) { State s = Manifest.of(sp); return s != null && s.power == V && s.open(ABSENCE, now(sp)); }

    // ------------------------------------------------------------------ teclas
    /** A Cláusula Impossível paga a próxima carta. */
    @Override public boolean free(ServerPlayer sp, State s, int k) { return k >= ERROR && k <= DUEL && s.open(CLAUSE, now(sp)); }

    @Override public String refuse(ServerPlayer sp, State s, int k) {
        if (k >= MARGIN) { int r = rule(sp, s); return r < 0 ? "ohm.dica.avesso.sem_regra" : left(sp, s, r) <= LOAN ? "ohm.dica.avesso.sem_tempo" : null; }
        if (k == DUEL) return NharTrail.seen(sp) == null ? "ohm.dica.avesso.sem_alvo" : null;
        return null;
    }

    @Override public boolean again(ServerPlayer sp, State s, int k, int side) {
        if (!s.open(k, now(sp))) return false;
        if (k == WITNESS) { // muda o lugar da testemunha, sem novo preço nem mais tempo
            s.at[k] = Orun.aim(sp, 10);
            card(sp, s, k, 0, s.at[k], sp.position(), 0);
        }
        return true;
    }

    private static void card(ServerPlayer sp, State s, int k, int phase, Vec3 at, Vec3 to, double a) { Manifest.draw(sp, s, k, phase, at, to, a, left(sp, s, k), true); }

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        int n = now(sp);
        if (k >= MARGIN) { borrow(sp, s, k, side); return; }
        if (k == CLAUSE) { card(sp, s, k, 0, me, me, 0); return; }
        boolean wild = s.open(CLAUSE, n);
        for (int q = ERROR; q <= CLAUSE; q++) if (q != k && s.open(q, n)) Manifest.close(sp, s, q); // uma regra por vez
        s.wild = wild;
        s.dueAt = -1;
        double w = wild ? 1 : 0;
        switch (k) {
            case ERROR, PAGE -> card(sp, s, k, 0, me, me, w);
            case NAME -> { s.memory = null; card(sp, s, k, 0, me, me, w); }
            case ABSENCE -> { s.n[k] = wild ? 1 : 0; Support.close(sp); card(sp, s, k, s.n[k], me, me, w); }
            case WITNESS -> { s.n[k] = wild ? 2 : 1; s.at[k] = Orun.aim(sp, 10); card(sp, s, k, 0, s.at[k], me, w); }
            default -> {
                s.quarry = NharTrail.seen(sp);
                s.at[k] = Forms.ground(sp, s.quarry.position().lerp(me, 0.4));
                card(sp, s, k, 0, s.at[k], me, AREA);
            }
        }
        if (wild) Manifest.sound(sp, "poder_avesso_22_vale", 1f, 1f);
    }

    /** Uma técnica de outra via, emprestada: só dentro de uma regra, e o tempo sai dela. */
    private static void borrow(ServerPlayer sp, State s, int k, int side) {
        int r = rule(sp, s);
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        s.until[r] -= LOAN;
        Manifest.draw(sp, s, r, 40, me, me, 0, 20, false); // a regra perde um pedaço à vista
        switch (k) {
            case MARGIN -> {
                Vec3 way = side == 1 ? Spells.right(d).scale(-1) : side == 2 ? Spells.right(d) : d;
                double far = Manifest.step(sp, way, 4);
                Manifest.draw(sp, s, k, 0, me, me.add(way.scale(Math.max(0.8, far))), 0, 20, false);
            }
            case EMBER -> { Forms.run(sp, V, k, me, 1); Manifest.draw(sp, s, k, 0, me, me.add(d), 0, 20, false); }
            default -> card(sp, s, k, 0, me, me, 0);
        }
    }

    // ------------------------------------------------------------------ O Erro Assinado
    /** O golpe se perdeu em {@code at}: ali fica a linha, atravessada no caminho dele. */
    private static void sign(ServerPlayer sp, State s, Vec3 at) {
        if (s.n[ERROR] > 0) return;
        s.n[ERROR] = 1;
        s.until[ERROR] = now(sp) + 60;
        Vec3 d = Forms.flat(Spells.dir(sp)), c = Forms.ground(sp, at.subtract(d.scale(0.4)));
        line(sp, s, ERROR, c, Spells.right(d));
        if (s.wild) line(sp, s, TWIN, c.subtract(d.scale(2.2)), Spells.right(d));
        else s.at[TWIN] = null;
        card(sp, s, ERROR, 1, s.at[ERROR], s.to[ERROR], 0);
        if (s.wild) Manifest.draw(sp, s, ERROR, 1, s.at[TWIN], s.to[TWIN], 1, 60, false);
        Manifest.sound(sp, c, "poder_avesso_16_assina", 1f, 1f);
        Manifest.sync(sp);
    }

    private static void line(ServerPlayer sp, State s, int i, Vec3 c, Vec3 side) {
        Vec3 up = c.add(0, 0.6, 0);
        s.at[i] = c.add(side.scale(-Math.max(0.6, Spells.wall(sp, up, up.add(side.scale(-2.6))).distanceTo(up))));
        s.to[i] = c.add(side.scale(Math.max(0.6, Spells.wall(sp, up, up.add(side.scale(2.6))).distanceTo(up))));
    }

    /** Quem está em cima da linha {@code i} agora, ou null. */
    private static LivingEntity crossing(ServerPlayer sp, State s, int i) {
        if (s.at[i] == null) return null;
        Vec3 a = s.at[i], ab = s.to[i].subtract(a);
        double len = Math.max(0.01, ab.horizontalDistanceSqr());
        for (LivingEntity e : Spells.near(sp, a.lerp(s.to[i], 0.5), ab.length() / 2 + 1)) {
            Vec3 p = e.position().subtract(a);
            double k = Math.max(0, Math.min(1, (p.x * ab.x + p.z * ab.z) / len));
            if (a.add(ab.scale(k)).subtract(e.position()).horizontalDistance() < 0.6 + e.getBbWidth() / 2 && Math.abs(p.y) < 1.8) return e;
        }
        return null;
    }

    // ------------------------------------------------------------------ o combate avisa
    @Override public void swung(ServerPlayer sp, State s) {
        int n = now(sp);
        if (s.open(ERROR, n) && s.n[ERROR] == 0) s.dueAt = n + 14; // corpo a corpo: o erro só se confirma quando o golpe acaba sem tocar ninguém
    }

    @Override public void contact(ServerPlayer sp, State s, Vec3 at, LivingEntity e) {
        int n = now(sp);
        if (s.open(ERROR, n) && s.n[ERROR] == 0) { s.dueAt = -1; if (e == null) sign(sp, s, at); }
        if (e == null) return;
        if (s.open(ABSENCE, n) && s.n[ABSENCE] > 0) { // o impulso guardado sai no golpe seguinte
            s.n[ABSENCE]--;
            AethrNova.from(sp, s, V, ABSENCE, e.position(), Forms.flat(e.position().subtract(sp.position())), 1);
            Manifest.draw(sp, s, ABSENCE, 10, e.position(), sp.position(), 0, 20, false);
            card(sp, s, ABSENCE, s.n[ABSENCE], sp.position(), sp.position(), s.wild ? 1 : 0);
            Manifest.sound(sp, e.position(), "poder_avesso_19_gasta", 1f, 1f);
            Manifest.react(sp, s);
            Manifest.sync(sp);
        }
        if (s.open(WITNESS, n) && n - s.beatAt > 6) {
            s.beatAt = n;
            Vec3 from = s.at[WITNESS], way = Forms.flat(e.position().subtract(from));
            double far = Math.min(14, from.distanceTo(e.position()) + 1.2);
            Beat b = Powers.beats(V, WITNESS, s.arm).get(0);
            Forms.run(sp, V, WITNESS, from, way, 1, List.of(new Beat(Shape.LINE, far, b.b(), b.damage(), b.posture(), b.act(), b.delay(), false, 0)));
            Manifest.draw(sp, s, WITNESS, 1, from, e.position(), 0, 22, false);
            Manifest.sound(sp, from, "poder_avesso_20_fala", 1f, 1f);
            Manifest.react(sp, s);
            if (--s.n[WITNESS] <= 0) Manifest.close(sp, s, WITNESS);
            Manifest.sync(sp);
        }
        if (s.open(DUEL, n) && e == s.quarry && e instanceof Poised p) p.addPosture(5); // dentro da área, a casca dele cede um pouco mais
    }

    @Override public void defended(ServerPlayer sp, State s, Strikes.Result r, LivingEntity foe) {
        int n = now(sp);
        if (r == Strikes.Result.PERFECT_DODGE && s.open(ABSENCE, n) && s.n[ABSENCE] < 2) {
            s.n[ABSENCE]++;
            card(sp, s, ABSENCE, s.n[ABSENCE], sp.position(), sp.position(), s.wild ? 1 : 0);
            Manifest.sound(sp, "poder_avesso_19_guarda", 0.9f, 1f);
            Manifest.sync(sp);
        }
        if (s.open(NAME, n)) name(sp, s, r, foe);
    }

    /** O mesmo golpe, da mesma espécie, duas vezes: a terceira tem nome, e o aparo dela abre o inimigo. Golpe diferente apaga a palavra. */
    private static void name(ServerPlayer sp, State s, Strikes.Result r, LivingEntity foe) {
        String now = Nhar.kind(foe);
        if (now == null) return;
        boolean same = now.equals(s.memory);
        int need = s.wild ? 1 : 2;
        if (same && s.n[NAME] >= need && r == Strikes.Result.PARRIED) {
            Manifest.close(sp, s, NAME);
            AethrNova.from(sp, s, V, NAME, foe.position(), Forms.flat(foe.position().subtract(sp.position())), 1);
            Manifest.draw(sp, s, NAME, 10, foe.position(), sp.position(), foe.getId(), 28, false);
            Manifest.sound(sp, foe.position(), "poder_avesso_17_nome", 1.2f, 1f);
            Manifest.react(sp, s);
            Manifest.sync(sp);
            return;
        }
        s.n[NAME] = same ? Math.min(need, s.n[NAME] + 1) : 1;
        s.memory = now;
        Manifest.draw(sp, s, NAME, Math.min(2, s.n[NAME] + (s.wild ? 1 : 0)), foe.position(), sp.position(), foe.getId(), left(sp, s, NAME), true);
        Manifest.sound(sp, "avesso_tinta", 0.7f, s.n[NAME] >= need ? 0.8f : 1.2f);
        Manifest.sync(sp);
    }

    @Override public float guard(ServerPlayer sp, State s, LivingEntity foe, boolean common) {
        int n = now(sp);
        if (!common) return 1;
        float part = 1;
        if (s.open(PAGE, n) && Forms.flat(foe.position().subtract(sp.position())).dot(Forms.flat(sp.getLookAngle())) > 0.2) {
            s.n[PAGE] = 1;
            Manifest.close(sp, s, PAGE); // rasgou: o que estava escrito sai
            Manifest.sync(sp);
            part = 0.4f;
        }
        if (s.open(BONE, n)) {
            Manifest.draw(sp, s, BONE, 1, foe.position(), sp.position(), 0, 18, false);
            Manifest.close(sp, s, BONE);
            part = Math.min(part, 0.6f);
        }
        if (part < 1) Manifest.gain(sp, s, Manifest.SHIELD);
        return part;
    }

    // ------------------------------------------------------------------ andamento
    @Override public void tick(ServerPlayer sp, State s, int n) {
        if (s.dueAt >= 0 && n >= s.dueAt) {
            s.dueAt = -1;
            if (s.open(ERROR, n)) { Vec3 d = Forms.flat(Spells.dir(sp)); sign(sp, s, sp.position().add(d.scale(Math.max(1, Bow.room(sp, d, 2.6))))); }
        }
        if (s.open(ERROR, n) && s.n[ERROR] > 0 && s.until[ERROR] - n < 54) for (int i : new int[] {ERROR, TWIN}) {
            LivingEntity e = crossing(sp, s, i);
            if (e == null) continue;
            Vec3 way = Spells.right(Forms.flat(s.to[i].subtract(s.at[i])));
            AethrNova.from(sp, s, V, ERROR, e.position(), way, 1);
            Manifest.draw(sp, s, ERROR, 2, s.at[i], s.to[i], 0, 24, false);
            Manifest.sound(sp, e.position(), "poder_avesso_16_cobra", 1.1f, 1f);
            Manifest.react(sp, s);
            s.at[i] = null;
            if (i == ERROR && s.at[TWIN] != null) { s.at[ERROR] = s.at[TWIN]; s.to[ERROR] = s.to[TWIN]; s.at[TWIN] = null; card(sp, s, ERROR, 1, s.at[ERROR], s.to[ERROR], 0); }
            if (s.at[ERROR] == null) Manifest.close(sp, s, ERROR);
            Manifest.sync(sp);
            return;
        }
        if (!s.open(DUEL, n)) return;
        LivingEntity e = s.quarry;
        if (e == null || !e.isAlive() || e.level() != sp.level()) { Manifest.close(sp, s, DUEL); Manifest.sync(sp); return; }
        Vec3 c = s.at[DUEL];
        if (!s.wild && sp.position().subtract(c).horizontalDistance() > AREA + 0.4) { // quem propôs saiu: acabou
            Journey.say(sp, 1, "", "ohm.dica.avesso.saiu");
            Manifest.close(sp, s, DUEL);
            Manifest.sync(sp);
        } else if (e.position().subtract(c).horizontalDistance() > AREA + e.getBbWidth() / 2 + 0.3) { // ele fugiu: a tinta vai atrás
            Manifest.draw(sp, s, DUEL, 1, c, e.position(), 0, 26, false);
            Forms.run(sp, V, DUEL, e.position(), 1);
            Forms.pull(e, c, 0.8);
            Manifest.sound(sp, e.position(), "poder_avesso_21_caca", 1.1f, 1f);
            Manifest.react(sp, s);
            Manifest.close(sp, s, DUEL);
            Manifest.sync(sp);
        }
    }

    @Override public void shut(ServerPlayer sp, State s, int k) {
        switch (k) {
            case PAGE -> { // só o escudo quebrado paga; com a Cláusula, o tempo esgotado também
                if (!sp.isAlive() || s.n[PAGE] == 0 && !s.wild || s.arm == null) return;
                Forms.run(sp, V, PAGE, sp.position(), 1);
                Manifest.draw(sp, s, PAGE, 1, sp.position(), sp.position().add(Forms.flat(Spells.dir(sp))), 0, 26, false);
                Manifest.sound(sp, "poder_avesso_18_rasga", 1.1f, 1f);
                Manifest.react(sp, s);
            }
            case NAME -> s.memory = null;
            case DUEL -> s.quarry = null;
            case ERROR -> { s.dueAt = -1; s.at[TWIN] = s.to[TWIN] = null; }
            default -> { }
        }
    }
}
