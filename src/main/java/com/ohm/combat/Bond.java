package com.ohm.combat;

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
 * Enlace (0.10.23, orientação 042): depois de uma habilidade, o primeiro golpe da arma que acertar leva a matéria dela, uma vez. Sem tecla nova e sem
 * custo: é o que faz habilidade e arma serem a mesma luta. A sequência da arma também continua de onde estava ({@link Sample#body}).
 *
 * <p>Ficam de fora as que já conversam com a arma (Garras, Ossatura e Intervalo repetem ou guardam os golpes) e as supremas. No combo aéreo as
 * habilidades estão presas, e o enlace também. Habilidade nova: uma linha em {@link #of}.</p>
 *
 * <p>0.10.24 (orientação 043): vale para o primeiro contato direto de qualquer arma: corpo a corpo, flecha, faísca do cajado, folha do grimório e sino. Quem
 * voa leva o número da carga com que saiu ({@link #charge}) e só gasta aquela: flecha antiga não rouba carga nova. O que é preso ao inimigo segue o inimigo
 * atingido, e só ele, mesmo empurrado; o que atrai fica no chão do contato.</p>
 */
final class Bond {
    /** Ticks, contados do efeito da habilidade, para o golpe acertar. */
    static final int WINDOW = 60;
    /** Contatos mais juntos que isto são do mesmo golpe. */
    private static final int SWING = 4;
    /** Fases do desenho em client/vfx/BondScenes: o golpe que leva a matéria, e a arma à espera dele. */
    private static final int STRUCK = Four.SCENE + 6, READY = Four.SCENE + 7;

    /** Até onde do contato o alvo pode ter ido parar para a matéria ainda alcançá-lo. */
    static final double LEASH = 9;

    /** @param rooted fica no chão do contato; falso: presa ao inimigo atingido */
    private record Tie(String voice, boolean rooted, List<Beat> beats) {
        Tie(String voice, List<Beat> beats) { this(voice, false, beats); }
    }
    private static int serial;

    private Bond() {}

    private static Beat beat(Shape s, double a, double damage, double posture, Act act, int delay) { return new Beat(s, a, 2, (float) damage, (float) posture, act, delay, false, 0); }

    private static Tie of(Power p, int k) {
        return switch (p) {
            case ORUN -> switch (k) {
                case OrunNova.FIRE -> new Tie("enlace23_fogo", List.of(beat(Shape.PILLAR, 1.4, 3, 4, Act.NONE, 3))); // a chama corre pelo corte um instante depois dele
                case OrunNova.WATER -> new Tie("enlace23_agua", true, List.of(beat(Shape.RING, 3.2, 1.5, 5, Act.PULL, 3))); // traz os outros para junto deste
                case OrunNova.EARTH -> new Tie("enlace23_terra", List.of(beat(Shape.PILLAR, 1.4, 2, 12, Act.NONE, 3))); // pesa na postura
                case OrunNova.WIND -> new Tie("enlace23_ar", List.of(beat(Shape.PILLAR, 1.4, 1.5, 3, Act.NONE, 2), beat(Shape.PILLAR, 1.4, 1.5, 3, Act.NONE, 5))); // dois cortes de vento
                default -> null;
            };
            case AETHR -> switch (k) {
                case AethrFour.RUPTURE -> new Tie("enlace23_aethr", List.of(beat(Shape.PILLAR, 1.4, 3.5, 6, Act.NONE, 6))); // o mesmo corte acontece de novo
                case AethrFour.WELL -> new Tie("enlace23_aethr", true, List.of(beat(Shape.RING, 3, 2, 5, Act.PULL, 4)));
                case AethrFour.INVERT -> new Tie("enlace23_aethr", List.of(beat(Shape.PILLAR, 1.4, 2, 12, Act.NONE, 5))); // o peso volta só para ele
                default -> null;
            };
            case NHAR -> switch (k) {
                case NharFour.SHELL -> new Tie("enlace23_nhar", List.of(beat(Shape.PILLAR, 1.4, 2, 10, Act.NONE, 3)));
                case NharFour.MARCH -> new Tie("enlace23_nhar", List.of(beat(Shape.PILLAR, 1.4, 2, 4, Act.PIN, 3))); // mãos o seguram no lugar
                default -> null;
            };
            default -> null;
        };
    }

    /** Um desenho por jogador: o novo substitui o anterior. Fora das faixas de {@link Manifest} e do rebite. */
    private static int mark(ServerPlayer sp) { return -1_300_000_000 - sp.getId(); }

    /** A habilidade acabou de soltar o efeito. */
    static void open(ServerPlayer sp, State s, int k) {
        if (!Four.on(sp, s)) return;
        end(sp, s);
        if (of(s.power, k) == null || Juggle.in(sp)) return;
        s.bond = k;
        s.bondId = ++serial;
        s.bondDim = sp.level().dimension();
        s.bondAt = Manifest.now(sp) + WINDOW;
        s.bondLeft = Passive.threads(sp, s);
        draw(sp, s, k, READY, mark(sp), sp.position(), Forms.flat(Spells.dir(sp)), WINDOW, sp.getId());
    }

    /** Corpo a corpo: a arma feriu agora, com a carga de agora. */
    static void hit(ServerPlayer sp, LivingEntity e) { hit(sp, e, charge(sp)); }

    /**
     * Um contato direto da arma feriu este alvo. Uma carga, um contato: quem pega vários no mesmo golpe gasta no primeiro. Tudo o que pode recusar vem antes
     * de gastar, e a carga some antes de qualquer batida ser marcada, então nada do que ela causa volta aqui.
     */
    static void hit(ServerPlayer sp, LivingEntity e, int charge) {
        State s = Manifest.of(sp);
        if (s == null || s.bond < 0 || charge == 0 || charge != s.bondId || charge(sp) != charge || Forms.striking() || Juggle.in(sp) || !Four.on(sp, s)) return;
        if (e instanceof net.minecraft.world.entity.player.Player || e.isAlliedTo(sp) || e.level() != sp.level()) return;
        int k = s.bond;
        Tie t = of(s.power, k);
        if (t == null || !t.rooted && !e.isAlive()) return; // este golpe já o derrubou: a matéria espera o próximo inimigo, não troca de alvo
        int n = Manifest.now(sp);
        if (n - s.bondHit < SWING) return; // o segundo contato que o Fio Contínuo dá é de outro golpe, não de outro inimigo neste
        s.bondHit = n;
        if (--s.bondLeft > 0) s.bondAt = n + WINDOW; else end(sp, s);
        burst(sp, s, k, e);
        if (s.bond == k && s.bondLeft > 0) draw(sp, s, k, READY, mark(sp), sp.position(), Forms.flat(Spells.dir(sp)), WINDOW, sp.getId());
    }

    /** A matéria de {@code k} bate neste inimigo agora, com ou sem carga na arma. As passivas da árvore também entram por aqui (0.10.54). */
    static void burst(ServerPlayer sp, State s, int k, LivingEntity e) {
        Tie t = of(s.power, k);
        if (t == null || !t.rooted && !e.isAlive() || e instanceof net.minecraft.world.entity.player.Player || e.isAlliedTo(sp) || e.level() != sp.level()) return;
        Vec3 mid = e.getBoundingBox().getCenter(), d = Forms.flat(Spells.dir(sp)), floor = Forms.ground(sp, e.position()), at = t.rooted ? floor.add(0, 0.85, 0) : mid;
        Forms.Cast c = Forms.run(sp, s.power, k, floor, d, 1 / Powers.Grip.scale(Arms.of(sp.getMainHandItem())), t.beats);
        c.quiet = c.bare = true;
        if (!t.rooted) c.bound = e;
        draw(sp, s, k, STRUCK, SpellFx.next(), at, d, 20, t.rooted ? -1 : e.getId());
        Manifest.sound(sp, at, t.voice, 0.9f, 1f);
    }

    /** O número da carga que a arma leva agora; 0 sem carga. O que voa guarda este número ao sair. */
    static int charge(ServerPlayer sp) {
        State s = Manifest.of(sp);
        return s == null || s.bond < 0 || Manifest.now(sp) > s.bondAt ? 0 : s.bondId;
    }

    /** Passou da hora, morreu ou mudou de dimensão. */
    static void tick(ServerPlayer sp, State s, int n) {
        if (s.bond >= 0 && (n > s.bondAt || !sp.isAlive() || sp.level().dimension() != s.bondDim)) end(sp, s);
    }

    /** Usado, vencido ou desfeito: a arma volta a ser só ela. */
    static void end(ServerPlayer sp, State s) {
        if (s.bond < 0) return;
        s.bond = -1;
        WeaponFx.end(sp.serverLevel(), sp.position(), mark(sp));
    }

    private static void draw(ServerPlayer sp, State s, int k, int phase, int id, Vec3 at, Vec3 d, int ticks, int who) {
        WeaponFx.mark(sp.serverLevel(), at, WeaponFx.TRAIL, Arms.of(sp.getMainHandItem()), k, id, s.power.ordinal(), k, phase, who, at, at.add(d), 0, ticks);
    }
}
