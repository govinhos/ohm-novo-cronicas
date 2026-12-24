package com.ohm.combat;

import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Act;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Power;
import com.ohm.combat.Powers.Shape;
import com.ohm.entity.Garca;
import com.ohm.entity.Javali;
import com.ohm.entity.Rastejante;
import com.ohm.yard.Lab;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Nhar fora da árvore (0.10.7, orientação 029): membros que o corpo não tinha, costelas que mudam de lado e o gesto que um morto
 * deixou no osso. Não levanta ninguém: do vestígio fica um movimento só, usado uma vez, e quem empresta o corpo paga em vida.
 */
final class NharNova implements Manifest.Kit {
    static final int ARMS = 15, RIBS = 16, RELIC = 17, CORTEGE = 18;
    private static final Power N = Power.NHAR;
    /** Vida que o Vestígio custa; abaixo do dobro disso o corpo recusa. */
    private static final float PRICE = 3;
    private static final int REACH = 12;

    /** O que cada morto ensina: 0 o molde básico, 1 a carga do Javali, 2 o salto do Rastejante, 3 a foiçada da Garça. */
    static final List<List<Beat>> MOVES = List.of(
            Powers.beats(N, RELIC, Arms.PUNHOS),
            List.of(new Beat(Shape.LINE, 9, 1.1, 8f, 24f, Act.PUSH, 7, true, 0)),
            List.of(new Beat(Shape.RING, 2.6, 0, 7f, 16f, Act.PIN, 9, true, 3.5)),
            List.of(new Beat(Shape.ARC, 4.2, 1.3, 4f, 9f, Act.NONE, 5, true, 0), new Beat(Shape.ARC, 4.2, 1.3, 4f, 12f, Act.BREAK, 11, true, 0)));

    private static int now(ServerPlayer sp) { return Manifest.now(sp); }
    private static int left(ServerPlayer sp, State s, int k) { return Math.max(1, s.until[k] - now(sp)); }

    /** Quem este jogador acabou de derrubar deixa um gesto no osso ({@link Manifest#died}). */
    static void learn(ServerPlayer sp, State s, LivingEntity e) {
        int what = e instanceof Javali ? 1 : e instanceof Rastejante ? 2 : e instanceof Garca ? 3 : 0;
        if (what == 0) return;
        s.relic = what;
        Manifest.draw(sp, s, RELIC, 20, e.position(), sp.position(), 0, 30, false);
        Manifest.sound(sp, e.position(), "nhar_fibra", 0.7f, 0.7f);
        Manifest.sync(sp);
    }

    @Override public String refuse(ServerPlayer sp, State s, int k) { return k == RELIC && !Lab.free(sp) && sp.getHealth() <= PRICE * 2 ? "ohm.dica.nhar.sem_vida" : null; }

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        int life = Powers.window(N, k);
        switch (k) {
            case ARMS -> { s.dueAt = -1; s.jointAt = now(sp) + 6; Manifest.draw(sp, s, k, 0, me, me, 0, life, true); }
            case RIBS -> { s.n[k] = side == 1 ? -1 : 1; Manifest.draw(sp, s, k, 0, me, me, s.n[k], life, true); }
            case RELIC -> {
                int what = s.relic;
                if (!Lab.free(sp)) { s.relic = 0; sp.setHealth(Math.max(1, sp.getHealth() - PRICE)); }
                Forms.run(sp, N, k, me, d, 1, MOVES.get(what));
                if (what == 1) Manifest.step(sp, d, 4);
                Manifest.draw(sp, s, k, what, me, me.add(d), 0, 32, false);
                if (what > 0) Manifest.sound(sp, "poder_nhar_18_" + what, 1.1f, 1f);
            }
            default -> { s.kept.clear(); Manifest.draw(sp, s, k, 0, me, me, 0, life, true); }
        }
    }

    @Override public boolean again(ServerPlayer sp, State s, int k, int side) {
        if (!s.open(k, now(sp))) return false;
        Vec3 me = sp.position();
        if (k == RIBS) { // a proteção muda de lado: pede leitura, não só tempo
            s.n[k] = side == 1 ? -1 : side == 2 ? 1 : -s.n[k];
            Manifest.draw(sp, s, k, 0, me, me, s.n[k], left(sp, s, k), true);
            Manifest.sound(sp, "nhar_encaixe", 0.9f, 1f);
        } else if (k == CORTEGE && s.kept.size() < 2) {
            Vec3 d = Forms.flat(Spells.dir(sp));
            s.kept.add(new Vec3[] {me, d});
            Manifest.draw(sp, s, k, 10 + s.kept.size(), me, me.add(d), 0, left(sp, s, k), false);
            Manifest.sound(sp, "nhar_muda", 1.1f, 0.8f);
        }
        return true;
    }

    // ------------------------------------------------------------------ o combate avisa
    @Override public void swung(ServerPlayer sp, State s) {
        if (!s.open(ARMS, now(sp))) return;
        if (s.dueAt < 0) Manifest.sound(sp, "nhar_tendao", 0.45f, 1f); // os tendões se armam; o osso só fala se acertar
        s.dueAt = now(sp) + 14;
    }

    @Override public void contact(ServerPlayer sp, State s, Vec3 at, LivingEntity e) {
        int n = now(sp);
        if (s.open(ARMS, n)) {
            s.dueAt = -1;
            if (e == null) Bow.slowFor(sp, 16);
            else if (n - s.gapAt >= 12) { // os dois braços de osso chegam depois do seu, um de cada lado
                s.gapAt = n;
                s.n[ARMS]++;
                AethrNova.from(sp, s, N, ARMS, e.position(), Forms.flat(Spells.dir(sp)), 1);
                Manifest.draw(sp, s, ARMS, 1, sp.position(), e.position(), s.n[ARMS] % 2 == 0 ? 1 : -1, 16, false);
                Manifest.sound(sp, e.position(), "poder_nhar_16_golpe", 0.9f, 1f + 0.08f * (s.n[ARMS] % 2));
                s.jointAt = n + 4;
                Manifest.react(sp, s);
                if (s.n[ARMS] >= 5) Manifest.close(sp, s, ARMS);
                Manifest.sync(sp);
            }
        }
        if (e == null || !s.open(CORTEGE, n) || s.kept.isEmpty() || n - s.beatAt < 14) return;
        s.beatAt = n;
        for (int i = 0; i < s.kept.size(); i++) { // cada casca repete o que você fez, de onde ela ficou
            Vec3 c = s.kept.get(i)[0];
            if (c.distanceTo(e.position()) > REACH) continue;
            Vec3 way = Forms.flat(e.position().subtract(c)), to = c.distanceTo(e.position()) < 3 ? e.position() : c.add(way.scale(2.4));
            AethrNova.from(sp, s, N, CORTEGE, to, way, 1);
            Manifest.draw(sp, s, CORTEGE, 20 + i, c, to, 0, 20, false);
        }
        Manifest.sound(sp, e.position(), "poder_nhar_19_casca", 1f, 0.9f);
    }

    @Override public void defended(ServerPlayer sp, State s, Strikes.Result r, LivingEntity foe) {
        if (r != Strikes.Result.PARRIED || !s.open(RIBS, now(sp))) return;
        Manifest.close(sp, s, RIBS); // o aparo perfeito fecha a caixa inteira no inimigo
        AethrNova.from(sp, s, N, RIBS, foe.position(), Forms.flat(foe.position().subtract(sp.position())), 1);
        Manifest.draw(sp, s, RIBS, 1, foe.position(), sp.position(), 0, 22, false);
        Manifest.sound(sp, foe.position(), "poder_nhar_17_fecha", 1.1f, 1f);
        Manifest.react(sp, s);
        Manifest.sync(sp);
    }

    /** De que lado do corpo o golpe veio: −1 esquerda, 1 direita. */
    private static int from(ServerPlayer sp, LivingEntity foe) { return Spells.right(Forms.flat(sp.getLookAngle())).dot(foe.position().subtract(sp.position())) < 0 ? -1 : 1; }

    @Override public float guard(ServerPlayer sp, State s, LivingEntity foe, boolean common) {
        if (!common || !s.open(RIBS, now(sp)) || from(sp, foe) != s.n[RIBS]) return 1;
        Manifest.draw(sp, s, RIBS, 2, sp.position(), foe.position(), s.n[RIBS], 14, false);
        Manifest.sound(sp, "nhar_apara", 1f, 1f); // absorver não soa como aparar (poder_nhar_17_fecha)
        Manifest.gain(sp, s, Manifest.SHIELD);
        return 0.5f;
    }

    /** O lado aberto das costelas, e o corpo que deixou a própria casca para trás. */
    @Override public float exposed(ServerPlayer sp, State s, LivingEntity foe) {
        int n = now(sp);
        return s.open(CORTEGE, n) && !s.kept.isEmpty() ? 1.25f : s.open(RIBS, n) && from(sp, foe) != s.n[RIBS] ? 1.2f : 1;
    }

    @Override public void tick(ServerPlayer sp, State s, int n) {
        if (s.open(ARMS, n) && s.dueAt >= 0 && n >= s.dueAt) { // errou: o peso dos braços cobra; com a marreta um deles ampara a volta do cabo
            s.dueAt = -1;
            Arms.Profile arm = Arms.of(sp.getMainHandItem());
            Bow.slowFor(sp, arm != null && arm.family() == com.ohm.progress.Family.MARTELO ? 7 : 14);
        }
        if (s.jointAt >= 0 && n >= s.jointAt) { s.jointAt = -1; Manifest.sound(sp, "nhar_encaixe", 0.5f, 1.25f); } // o segundo cotovelo encaixa depois do primeiro
    }

    @Override public int shape(State s, int n) { return s.open(ARMS, n) || s.open(CORTEGE, n) ? 6 : 0; }

    @Override public void shut(ServerPlayer sp, State s, int k) {
        if (k == ARMS) s.dueAt = -1;
        if (k != CORTEGE) return;
        for (Vec3[] c : s.kept) Manifest.draw(sp, s, CORTEGE, 30, c[0], c[0].add(c[1]), 0, 26, false); // as cascas caem
        s.kept.clear();
    }
}
