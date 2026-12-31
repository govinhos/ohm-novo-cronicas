package com.ohm.combat;

import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Act;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Power;
import com.ohm.combat.Powers.Shape;
import com.ohm.progress.Caminho;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 0.10.54 (orientação 072): as passivas da árvore, duas por Caminho. Cada uma responde a algo que a pessoa fez bem (aparar, esquivar, abrir a postura,
 * alternar elementos) com um efeito que se vê, nunca com uma porcentagem.
 *
 * <p>O golpe de quase todas é o do Enlace ({@link Bond#burst}, {@link Bond#open}): a matéria da via, com desenho e som que já existem. Passiva nova: um nome em
 * {@link Caminho}, um ícone, os textos e uma linha no aviso certo daqui. Só {@link Manifest} chama esta classe, então nenhum golpe de arma ou de chefe a conhece.</p>
 */
final class Passive {
    /** Caminho 0, 1 e 2; {@code HIGH} é a que fica depois do domínio. */
    private static final int A = 0, B = 1, C = 2, HIGH = 3;
    /** Respiros: entre respostas ao aparo, entre pesos que caem e entre mordidas. */
    private static final int PARRY_GAP = 16, WEIGHT_GAP = 40, BITE_GAP = 10;
    /** Até onde o autor do golpe defendido ainda é alcançado. */
    private static final double REACH = 9;
    private static final int HIDE = 120, HOME = 120, MIX = 100;
    private static final double YARD = 3.5;

    static final class Own {
        int parryAt = -1000, weighAt = -1000, biteAt = -1000, torn = -1, tornAt = -1000;
        /** Acertos seguidos sem ser ferido. */
        int streak, streakAt = -1000;
        /** Até quando a placa do Couro Vivo espera. */
        int hide = -1000;
        /** Último elemento de Orun e o lugar dele. */
        int last = -1, homeAt = -1000;
        Vec3 home;
    }

    /** O último elemento que tocou cada inimigo e quando. */
    private static final Map<LivingEntity, int[]> soaked = new WeakHashMap<>();

    private Passive() {}

    private static boolean has(ServerPlayer sp, State s, int which) { return Caminho.has(s.power) && Four.on(sp, s) && Manifest.sheet(sp).has(s.power, Caminho.PASSIVE + which); }
    private static boolean open(LivingEntity e) { return e instanceof Poised p && p.broken(); }
    private static int home(ServerPlayer sp) { return -1_350_000_000 - sp.getId(); }

    /** A matéria vai para a arma, se ela ainda não leva outra. */
    private static void lend(ServerPlayer sp, State s, int k) { if (Bond.charge(sp) == 0) Bond.open(sp, s, k); }

    /** Fio Contínuo: em quantos golpes a matéria da arma vale. */
    static int threads(ServerPlayer sp, State s) { return s.power == Power.AETHR && has(sp, s, C + HIGH) ? 2 : 1; }

    static void defended(ServerPlayer sp, State s, Strikes.Result r, LivingEntity foe) {
        int n = Manifest.now(sp);
        if (r == Strikes.Result.PARRIED) {
            if (n - s.own.parryAt < PARRY_GAP) return; // um golpe de vários cortes responde uma vez
            s.own.parryAt = n;
            boolean near = foe.isAlive() && foe.distanceTo(sp) - foe.getBbWidth() / 2 < REACH;
            switch (s.power) {
                case AETHR -> {
                    if (near && has(sp, s, A)) Bond.burst(sp, s, AethrFour.WELL, foe); // Maré Própria
                    if (has(sp, s, B + HIGH)) { Manifest.hasten(sp, s, -1, 40); Manifest.sync(sp); } // Hora Devolvida
                }
                case ORUN -> { if (near && has(sp, s, C)) Bond.burst(sp, s, OrunNova.EARTH, foe); } // Chão Firme
                case NHAR -> {
                    if (near && has(sp, s, A)) Bond.burst(sp, s, NharFour.MARCH, foe); // Mãos da Cova
                    if (has(sp, s, B)) { s.own.hide = n + HIDE; Manifest.body(sp, Power.NHAR, 2, HIDE, 1); } // Couro Vivo
                }
                default -> { }
            }
        } else if (r == Strikes.Result.PERFECT_DODGE) switch (s.power) {
            case AETHR -> {
                if (has(sp, s, B)) Lei.slow(foe, 0.35, 24, Lei.INSTANT); // Instante Roubado
                if (has(sp, s, C)) lend(sp, s, AethrFour.RUPTURE); // Segundo Corte
            }
            case ORUN -> { if (has(sp, s, A)) lend(sp, s, OrunNova.FIRE); } // Brasa nos Pés
            case NHAR -> { if (has(sp, s, C)) Vigor.restore(sp, 20); } // Fôlego de Caça
            default -> { }
        }
    }

    /** A arma, a flecha ou o feitiço feriu {@code e}. */
    static void contact(ServerPlayer sp, State s, LivingEntity e) {
        int n = Manifest.now(sp);
        Own o = s.own;
        boolean gapes = open(e);
        if (s.power == Power.AETHR) {
            if ((gapes || Lei.held(e)) && n - o.weighAt >= WEIGHT_GAP && has(sp, s, A + HIGH)) { o.weighAt = n; Bond.burst(sp, s, AethrFour.INVERT, e); } // Peso em Dobro
            return;
        }
        if (s.power != Power.NHAR) return;
        if (gapes) {
            boolean first = o.torn != e.getId() || n - o.tornAt > 120;
            o.torn = e.getId();
            o.tornAt = n;
            if (first) fell(sp, s);
            if (n - o.biteAt >= BITE_GAP && sp.getHealth() < sp.getMaxHealth() && has(sp, s, B + HIGH)) { // Fome
                o.biteAt = n;
                sp.heal(1);
                Manifest.sound(sp, "retoma51", 0.5f, 0.85f);
            }
        }
        if (n - o.streakAt >= 4 && has(sp, s, C + HIGH)) { // Três sem Resposta: vários inimigos no mesmo golpe contam uma vez
            o.streakAt = n;
            if (++o.streak >= 3) { o.streak = 0; Bond.burst(sp, s, NharFour.SHELL, e); }
        }
    }

    /** Quem Cai Serve: alguém caiu, ou a postura de alguém se abriu e a arma chegou nele. */
    static void fell(ServerPlayer sp, State s) {
        if (!has(sp, s, A + HIGH)) return;
        Manifest.soon(sp, NharFour.MARCH, 0);
        lend(sp, s, NharFour.MARCH);
        Manifest.sync(sp);
    }

    /** Um elemento de Orun feriu {@code e}: dois que se encontram nele viram um terceiro. */
    static void marked(ServerPlayer sp, State s, int k, LivingEntity e) {
        if (s.power != Power.ORUN || k < OrunNova.FIRE || k > OrunNova.WIND) return;
        int n = Manifest.now(sp);
        int[] was = soaked.put(e, new int[] {k, n});
        if (was == null || was[0] == k || n - was[1] > MIX) return;
        boolean steam = was[0] == OrunNova.FIRE && k == OrunNova.WATER || was[0] == OrunNova.WATER && k == OrunNova.FIRE, sand = was[0] == OrunNova.EARTH && k == OrunNova.WIND;
        if (!(steam && has(sp, s, B) || sand && has(sp, s, B + HIGH))) return;
        soaked.remove(e); // a mistura gasta os dois
        Vec3 at = Forms.ground(sp, e.position()), d = Forms.flat(Spells.dir(sp));
        double scale = 1 / Powers.Grip.scale(s.arm);
        if (steam) e.clearFire();
        Sample.later(sp, 1, () -> {
            if (Manifest.of(sp) != s || s.power != Power.ORUN) return;
            Forms.Cast c = steam ? Forms.run(sp, Power.ORUN, OrunNova.WATER, at, d, scale, List.of(new Beat(Shape.RING, 3.2, 0, 5, 14, Act.PUSH, 1, false, 0))) // Vapor
                    : Forms.run(sp, Power.ORUN, OrunNova.WIND, at, d, scale, List.of(new Beat(Shape.ZONE, 2.8, 30, 1.5f, 3, Act.PIN, 1, false, 0))); // Areia
            c.quiet = c.bare = true;
            Manifest.draw(sp, s, steam ? OrunNova.WATER : OrunNova.WIND, steam ? OrunFour.SCENE + 1 : OrunFour.SCENE, at, at.add(d), steam ? 3.2 : 2.8, steam ? 26 : 34, false);
            Manifest.sound(sp, at, steam ? "orun30_rebenta" : "orun_terra", 1f, 1.15f);
        });
    }

    /** Uma habilidade acabou de sair. */
    static void cast(ServerPlayer sp, State s, int k) {
        if (s.power != Power.ORUN || k < OrunNova.FIRE || k > OrunNova.WIND) return;
        if (s.own.last >= 0 && s.own.last != k && has(sp, s, A + HIGH)) Manifest.hasten(sp, s, k, 30); // Nunca o Mesmo
        s.own.last = k;
        if (!has(sp, s, C + HIGH)) return; // Terreno Seu
        s.own.home = sp.position();
        s.own.homeAt = Manifest.now(sp) + HOME;
        WeaponFx.mark(sp.serverLevel(), s.own.home, WeaponFx.TRAIL, Arms.of(sp.getMainHandItem()), k, home(sp), s.power.ordinal(), k, OrunFour.SCENE + 7, -1, s.own.home, s.own.home.add(1, 0, 0), 0, HOME);
    }

    /** Quanto deste golpe passa. Ser ferido zera a conta do Três sem Resposta. */
    static float guard(ServerPlayer sp, State s, boolean common) {
        s.own.streak = 0;
        if (s.power != Power.NHAR || !common || Manifest.now(sp) > s.own.hide) return 1;
        s.own.hide = -1000;
        Manifest.unbody(sp, 2);
        Manifest.body(sp, Power.NHAR, 4, 14, 0);
        Manifest.sound(sp, "nhar_placa", 1f, 1f);
        return 0.5f;
    }

    static void tick(ServerPlayer sp, State s, int n) {
        Own o = s.own;
        if (o.home == null) return;
        if (n > o.homeAt || s.power != Power.ORUN) { o.home = null; return; }
        if (s.reserve >= Powers.RESERVE || sp.position().distanceToSqr(o.home) > YARD * YARD) return;
        s.reserve = Math.min(Powers.RESERVE, s.reserve + 0.25f);
        if (n % 5 == 0) Manifest.sync(sp);
    }

    static void clear(ServerPlayer sp, State s) {
        Own o = s.own;
        if (o.hide >= Manifest.now(sp)) Manifest.unbody(sp, 2);
        if (o.home != null) WeaponFx.end(sp.serverLevel(), o.home, home(sp));
        o.hide = -1000;
        o.streak = 0;
        o.last = -1;
        o.home = null;
    }
}
