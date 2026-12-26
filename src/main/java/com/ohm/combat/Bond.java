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
 */
final class Bond {
    /** Ticks, contados do efeito da habilidade, para o golpe acertar. */
    static final int WINDOW = 60;
    /** Fases do desenho em client/vfx/BondScenes: o golpe que leva a matéria, e a arma à espera dele. */
    private static final int STRUCK = Four.SCENE + 6, READY = Four.SCENE + 7;

    private record Tie(String voice, List<Beat> beats) {}

    private Bond() {}

    private static Beat beat(Shape s, double a, double damage, double posture, Act act, int delay) { return new Beat(s, a, 2, (float) damage, (float) posture, act, delay, false, 0); }

    private static Tie of(Power p, int k) {
        return switch (p) {
            case ORUN -> switch (k) {
                case OrunNova.FIRE -> new Tie("enlace23_fogo", List.of(beat(Shape.PILLAR, 1.4, 3, 4, Act.NONE, 3))); // a chama corre pelo corte um instante depois dele
                case OrunNova.WATER -> new Tie("enlace23_agua", List.of(beat(Shape.RING, 3.2, 1.5, 5, Act.PULL, 3))); // traz os outros para junto deste
                case OrunNova.EARTH -> new Tie("enlace23_terra", List.of(beat(Shape.PILLAR, 1.4, 2, 12, Act.NONE, 3))); // pesa na postura
                case OrunNova.WIND -> new Tie("enlace23_ar", List.of(beat(Shape.PILLAR, 1.4, 1.5, 3, Act.NONE, 2), beat(Shape.PILLAR, 1.4, 1.5, 3, Act.NONE, 5))); // dois cortes de vento
                default -> null;
            };
            case AETHR -> switch (k) {
                case AethrFour.RUPTURE -> new Tie("enlace23_aethr", List.of(beat(Shape.PILLAR, 1.4, 3.5, 6, Act.NONE, 6))); // o mesmo corte acontece de novo
                case AethrFour.WELL -> new Tie("enlace23_aethr", List.of(beat(Shape.RING, 3, 2, 5, Act.PULL, 4)));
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
        s.bondAt = Manifest.now(sp) + WINDOW;
        draw(sp, s, k, READY, mark(sp), sp.position(), Forms.flat(Spells.dir(sp)), WINDOW);
    }

    /** A arma feriu alguém. */
    static void hit(ServerPlayer sp, LivingEntity e) {
        State s = Manifest.of(sp);
        if (s == null || s.bond < 0) return;
        int k = s.bond;
        boolean late = Manifest.now(sp) > s.bondAt;
        Tie t = late || Juggle.in(sp) || !Four.on(sp, s) ? null : of(s.power, k);
        end(sp, s);
        if (t == null) return;
        Vec3 at = e.getBoundingBox().getCenter(), d = Forms.flat(Spells.dir(sp));
        Forms.Cast c = Forms.run(sp, s.power, k, e.position(), d, 1 / Powers.Grip.scale(Arms.of(sp.getMainHandItem())), t.beats);
        c.quiet = c.bare = true;
        draw(sp, s, k, STRUCK, SpellFx.next(), at, d, 20);
        Manifest.sound(sp, at, t.voice, 0.9f, 1f);
    }

    /** Usado, vencido ou desfeito: a arma volta a ser só ela. */
    static void end(ServerPlayer sp, State s) {
        if (s.bond < 0) return;
        s.bond = -1;
        WeaponFx.end(sp.serverLevel(), sp.position(), mark(sp));
    }

    private static void draw(ServerPlayer sp, State s, int k, int phase, int id, Vec3 at, Vec3 d, int ticks) {
        WeaponFx.mark(sp.serverLevel(), at, WeaponFx.TRAIL, Arms.of(sp.getMainHandItem()), k, id, s.power.ordinal(), k, phase, sp.getId(), at, at.add(d), 0, ticks);
    }
}
