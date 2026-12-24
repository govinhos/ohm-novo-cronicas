package com.ohm.combat;

import com.ohm.campaign.Journey;
import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Act;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Power;
import com.ohm.combat.Powers.Shape;
import com.ohm.yard.Lab;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Avesso, a quarta via (0.10.7, orientação 029). Cada carta escreve uma exceção às regras da luta e cobra por ela; só uma vale por vez,
 * e abrir outra fecha a anterior. O preço está escrito na ficha: errar de verdade, repetir o mesmo golpe, deixar o escudo quebrar,
 * ficar sem apoio, plantar a testemunha antes, não sair da área. Nada aqui muda o inimigo por trás do pano.
 *
 * <p>0.10.8 (030): cada carta tem gatilho, exceção e preço. A Cláusula Impossível perdoa só o preço da próxima ({@link #waived});
 * gatilho, custo em reserva, distância e defesa do alvo continuam, e nada sai em dobro.</p>
 */
final class Avesso implements Manifest.Kit {
    static final int ERROR = 15, NAME = 16, PAGE = 17, ABSENCE = 18, WITNESS = 19, DUEL = 20, CLAUSE = 21, MARGIN = 22, EMBER = 23, BONE = 24;
    private static final Power V = Power.AVESSO;
    private static final double AREA = 4.5;
    /** Tempo que cada empréstimo tira da regra aberta. */
    private static final int LOAN = 40;
    /** Janela de perseguição do Duelo e tempo que a página rasgada espera o corpo ficar livre. */
    private static final int CHASE = 60, TEAR = 14;

    private static int now(ServerPlayer sp) { return Manifest.now(sp); }
    private static int left(ServerPlayer sp, State s, int k) { return Math.max(1, s.until[k] - now(sp)); }
    /** A regra em vigor (15 a 20), ou −1. */
    private static int rule(ServerPlayer sp, State s) { for (int k = ERROR; k <= DUEL; k++) if (s.open(k, now(sp))) return k; return -1; }

    /** O preço desta regra está dispensado: pela Cláusula ou pelo Tudo livre da Arena. */
    private static boolean waived(ServerPlayer sp, State s) { return s.wild || Lab.free(sp); }

    /** Inventário de Ausências em vigor: a arma reserva está entregue, e com ela o apoio (F) e a troca (C). */
    static boolean barred(ServerPlayer sp) { State s = Manifest.of(sp); return s != null && s.power == V && s.open(ABSENCE, now(sp)) && !waived(sp, s); }

    // ------------------------------------------------------------------ teclas
    @Override public String refuse(ServerPlayer sp, State s, int k) {
        if (k >= MARGIN) { int r = rule(sp, s); return Lab.free(sp) ? null : r < 0 ? "ohm.dica.avesso.sem_regra" : left(sp, s, r) <= LOAN ? "ohm.dica.avesso.sem_tempo" : null; }
        if (k == DUEL) return NharTrail.seen(sp) == null ? "ohm.dica.avesso.sem_alvo" : null;
        if (k == PAGE) return s.open(CLAUSE, now(sp)) && Arms.of(sp.getMainHandItem()) != null ? null : Technique.lacks(sp);
        return null;
    }

    @Override public boolean again(ServerPlayer sp, State s, int k, int side) {
        if (!s.open(k, now(sp))) return false;
        if (k == WITNESS && s.n[k] < 2) { // muda o lugar da testemunha, sem novo preço nem mais tempo
            s.at[k] = Orun.aim(sp, 10);
            card(sp, s, k, 0, s.at[k], sp.position(), s.wild ? 1 : 0);
        }
        return true;
    }

    private static void card(ServerPlayer sp, State s, int k, int phase, Vec3 at, Vec3 to, double a) { Manifest.draw(sp, s, k, phase, at, to, a, left(sp, s, k), true); }

    /** A regra cumpriu o que prometia. */
    private static void kept(ServerPlayer sp, State s, Vec3 at) {
        s.done = true;
        Manifest.sound(sp, at, "avesso_cumpre", 0.9f, 1f);
        Manifest.react(sp, s);
    }

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        Vec3 me = sp.position();
        int n = now(sp);
        if (k >= MARGIN) { borrow(sp, s, k, side); return; }
        if (k == CLAUSE) { card(sp, s, k, 0, me, me, 0); return; }
        boolean wild = s.open(CLAUSE, n);
        s.done = true; // a que sai agora foi trocada, não expirou
        for (int q = ERROR; q <= CLAUSE; q++) if (q != k && s.open(q, n)) Manifest.close(sp, s, q); // uma regra por vez
        s.done = false;
        s.wild = wild;
        s.dueAt = s.sealAt = -1;
        s.quarry = null;
        double w = wild ? 1 : 0; // o cartão sai com o preço riscado
        switch (k) {
            case ERROR -> card(sp, s, k, 0, me, me, w);
            case PAGE -> {
                if (!waived(sp, s)) Technique.prepay(sp); // a técnica é paga aqui; se a folha expirar, a conjuração se perde
                card(sp, s, k, 0, me, me, w);
            }
            case NAME -> { s.memory = null; card(sp, s, k, 0, me, me, w); }
            case ABSENCE -> { if (!waived(sp, s)) Support.close(sp); card(sp, s, k, 0, me, me, w); }
            case WITNESS -> {
                s.n[k] = 1;
                s.seer = asked(sp);
                s.at[k] = Orun.aim(sp, 10);
                card(sp, s, k, 0, s.at[k], me, w);
                if (s.seer != null) { Journey.say(sp, 1, "", "ohm.dica.avesso.pede"); Journey.say(s.seer, 1, "", "ohm.dica.avesso.aceite"); }
            }
            default -> {
                s.quarry = NharTrail.seen(sp);
                s.at[k] = Forms.ground(sp, s.quarry.position().lerp(me, 0.4));
                card(sp, s, k, 0, s.at[k], me, AREA);
            }
        }
        if (wild) Manifest.sound(sp, "poder_avesso_22_vale", 1f, 1f);
    }

    /** O aliado na mira, a quem a testemunha é pedida. Ele aceita agachando; sem isso, vale o olho plantado no chão. */
    private static ServerPlayer asked(ServerPlayer sp) {
        Vec3 eye = sp.getEyePosition(), d = Spells.dir(sp);
        for (ServerPlayer o : Manifest.group(sp, 10)) if (o.getBoundingBox().getCenter().subtract(eye).normalize().dot(d) > 0.96 && sp.hasLineOfSight(o)) return o;
        return null;
    }

    /** Uma técnica de outra via, emprestada: só dentro de uma regra, e o tempo sai dela. */
    private static void borrow(ServerPlayer sp, State s, int k, int side) {
        int r = rule(sp, s);
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        if (r >= 0 && !Lab.free(sp)) {
            s.until[r] -= LOAN;
            Manifest.draw(sp, s, r, 40, me, me, 0, 20, false); // a regra perde um pedaço à vista
        }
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
        line(sp, s, c, Spells.right(d));
        card(sp, s, ERROR, 1, s.at[ERROR], s.to[ERROR], 0);
        Manifest.sound(sp, c, "poder_avesso_16_assina", 1f, 1f);
        Manifest.sync(sp);
    }

    private static void line(ServerPlayer sp, State s, Vec3 c, Vec3 side) {
        Vec3 up = c.add(0, 0.6, 0);
        s.at[ERROR] = c.add(side.scale(-Math.max(0.6, Spells.wall(sp, up, up.add(side.scale(-2.6))).distanceTo(up))));
        s.to[ERROR] = c.add(side.scale(Math.max(0.6, Spells.wall(sp, up, up.add(side.scale(2.6))).distanceTo(up))));
    }

    /** Quem está em cima da linha agora, ou null. */
    private static LivingEntity crossing(ServerPlayer sp, State s) {
        Vec3 a = s.at[ERROR], ab = s.to[ERROR].subtract(a);
        double len = Math.max(0.01, ab.horizontalDistanceSqr());
        for (LivingEntity e : Spells.near(sp, a.lerp(s.to[ERROR], 0.5), ab.length() / 2 + 1)) {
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
        if (s.open(ERROR, n) && s.n[ERROR] == 0) {
            s.dueAt = -1;
            if (e == null) sign(sp, s, at);
            else if (waived(sp, s)) sign(sp, s, at.add(Forms.flat(at.subtract(sp.position())).scale(2))); // preço dispensado: acertar também assina, atrás do alvo
        }
        if (e == null) return;
        if (s.open(NAME, n) && s.quarry != null && s.quarry != e) { broken(sp, s); return; } // foi atrás de outro: a palavra se desfaz
        if (s.open(ABSENCE, n) && s.n[ABSENCE] > 0) { // o impulso guardado sai no golpe seguinte
            s.n[ABSENCE] = 0;
            AethrNova.from(sp, s, V, ABSENCE, e.position(), Forms.flat(e.position().subtract(sp.position())), 1);
            Manifest.draw(sp, s, ABSENCE, 10, e.position(), sp.position(), 0, 20, false);
            card(sp, s, ABSENCE, 0, sp.position(), sp.position(), s.wild ? 1 : 0);
            Manifest.sound(sp, e.position(), "poder_avesso_19_gasta", 1f, 1f);
            kept(sp, s, e.position());
            Manifest.sync(sp);
        }
        if (s.open(WITNESS, n) && n - s.beatAt > 6) {
            Vec3 from = s.n[WITNESS] == 2 && s.seer != null ? s.seer.position() : s.at[WITNESS];
            if (waived(sp, s)) { // preço dispensado: ela aparece sozinha do outro lado do alvo
                Vec3 back = Forms.flat(e.position().subtract(sp.position())), mid = e.position().add(0, 1, 0);
                from = Forms.ground(sp, Spells.wall(sp, mid, mid.add(back.scale(3.5))).subtract(back.scale(0.3)));
            }
            if (!Spells.clear(sp, from.add(0, 1.3, 0), e)) return; // sem linha livre ela não viu, e continua esperando
            s.beatAt = n;
            Vec3 way = Forms.flat(e.position().subtract(from));
            double far = Math.min(14, from.distanceTo(e.position()) + 1.2);
            Beat b = Powers.beats(V, WITNESS, s.arm).get(0);
            Forms.run(sp, V, WITNESS, from, way, 1, List.of(new Beat(Shape.LINE, far, b.b(), b.damage(), b.posture(), b.act(), b.delay(), false, 0)));
            Manifest.draw(sp, s, WITNESS, 1, from, e.position(), 0, 22, false);
            Manifest.sound(sp, from, "poder_avesso_20_fala", 1f, 1f);
            kept(sp, s, from);
            Manifest.close(sp, s, WITNESS);
            Manifest.sync(sp);
        }
        if (s.open(DUEL, n) && s.n[DUEL] == 1 && e == s.quarry) { // alcançou quem fugiu: a janela vira abertura
            Forms.run(sp, V, DUEL, e.position(), 1);
            Manifest.draw(sp, s, DUEL, 2, e.position(), sp.position(), 0, 26, false);
            Manifest.sound(sp, e.position(), "poder_avesso_21_caca", 1.1f, 1f);
            kept(sp, s, e.position());
            Manifest.close(sp, s, DUEL);
            Manifest.sync(sp);
        }
    }

    @Override public void defended(ServerPlayer sp, State s, Strikes.Result r, LivingEntity foe) {
        int n = now(sp);
        if (r == Strikes.Result.PERFECT_DODGE && s.open(ABSENCE, n) && s.n[ABSENCE] == 0) {
            s.n[ABSENCE] = 1;
            card(sp, s, ABSENCE, 1, sp.position(), sp.position(), s.wild ? 1 : 0);
            Manifest.sound(sp, "poder_avesso_19_guarda", 0.9f, 1f);
            Manifest.sync(sp);
        }
        if (s.open(NAME, n)) name(sp, s, r, foe);
    }

    /** O mesmo inimigo com o mesmo golpe, duas vezes: a terceira tem nome, e o aparo dela o abre. Outro golpe apaga a palavra; outro inimigo a encerra. */
    private static void name(ServerPlayer sp, State s, Strikes.Result r, LivingEntity foe) {
        String blow = Nhar.kind(foe);
        if (blow == null) return;
        if (s.quarry != null && s.quarry != foe) { broken(sp, s); return; }
        boolean same = blow.equals(s.memory);
        int need = waived(sp, s) ? 0 : 2; // o preço é deixar repetir; perdoado, o primeiro aparo já vale
        if (r == Strikes.Result.PARRIED && (need == 0 || same && s.n[NAME] >= need)) {
            s.done = true;
            Manifest.close(sp, s, NAME);
            AethrNova.from(sp, s, V, NAME, foe.position(), Forms.flat(foe.position().subtract(sp.position())), 1);
            Manifest.draw(sp, s, NAME, 10, foe.position(), sp.position(), foe.getId(), 28, false);
            Manifest.sound(sp, foe.position(), "poder_avesso_17_nome", 1.2f, 1f);
            kept(sp, s, foe.position());
            Manifest.sync(sp);
            return;
        }
        s.quarry = foe;
        s.n[NAME] = same ? Math.min(2, s.n[NAME] + 1) : 1;
        s.memory = blow;
        Manifest.draw(sp, s, NAME, s.n[NAME], foe.position(), sp.position(), foe.getId(), left(sp, s, NAME), true);
        Manifest.sound(sp, "avesso_tinta", 0.7f, s.n[NAME] >= 2 ? 0.8f : 1.2f);
        Manifest.sync(sp);
    }

    /** O alvo mudou: a palavra se desfaz em cima de quem a tinha. */
    private static void broken(ServerPlayer sp, State s) {
        LivingEntity was = s.quarry;
        Manifest.draw(sp, s, NAME, 11, was.position(), sp.position(), was.getId(), 20, false);
        Journey.say(sp, 1, "", "ohm.dica.avesso.outro_alvo");
        Manifest.close(sp, s, NAME);
        Manifest.sync(sp);
    }

    @Override public float guard(ServerPlayer sp, State s, LivingEntity foe, boolean common) {
        int n = now(sp);
        if (!common) return 1;
        float part = 1;
        if (s.open(PAGE, n) && Forms.flat(foe.position().subtract(sp.position())).dot(Forms.flat(sp.getLookAngle())) > 0.2) {
            s.done = true;
            Manifest.close(sp, s, PAGE); // rasgou: a técnica selada sai assim que o corpo puder
            s.sealAt = n + TEAR;
            Forms.run(sp, V, PAGE, sp.position(), 1);
            Manifest.draw(sp, s, PAGE, 1, sp.position(), sp.position().add(Forms.flat(Spells.dir(sp))), 0, 26, false);
            Manifest.sound(sp, "poder_avesso_18_rasga", 1.1f, 1f);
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
        if (s.sealAt >= 0) { // a página já rasgou: a técnica paga sai uma vez, com a arma que a escreveu
            if (n > s.sealAt || Arms.of(sp.getMainHandItem()) != s.arm) s.sealAt = -1;
            else if (Technique.redeem(sp)) { s.sealAt = -1; kept(sp, s, sp.position()); }
        }
        LivingEntity over = s.open(ERROR, n) && s.n[ERROR] > 0 && s.until[ERROR] - n < 54 ? crossing(sp, s) : null;
        if (over != null) {
            Vec3 way = Spells.right(Forms.flat(s.to[ERROR].subtract(s.at[ERROR])));
            AethrNova.from(sp, s, V, ERROR, over.position(), way, 1);
            Manifest.draw(sp, s, ERROR, 2, s.at[ERROR], s.to[ERROR], 0, 24, false);
            Manifest.sound(sp, over.position(), "poder_avesso_16_cobra", 1.1f, 1f);
            kept(sp, s, over.position());
            Manifest.close(sp, s, ERROR);
            Manifest.sync(sp);
            return;
        }
        if (s.open(WITNESS, n) && s.seer != null) {
            boolean gone = !s.seer.isAlive() || s.seer.level() != sp.level() || s.seer.distanceTo(sp) > 16;
            if (gone) { s.seer = null; s.n[WITNESS] = 1; card(sp, s, WITNESS, 0, s.at[WITNESS], sp.position(), s.wild ? 1 : 0); }
            else if (s.n[WITNESS] == 1 && s.seer.isCrouching()) { s.n[WITNESS] = 2; Journey.say(sp, 1, "", "ohm.dica.avesso.aceitou"); Manifest.sound(sp, s.seer.position(), "avesso_tinta", 0.8f, 1.3f); }
            if (s.seer != null && s.n[WITNESS] == 2 && n % 5 == 0) card(sp, s, WITNESS, 0, s.at[WITNESS] = s.seer.position(), sp.position(), s.wild ? 1 : 0);
        }
        if (!s.open(DUEL, n)) return;
        LivingEntity e = s.quarry;
        if (e == null || !e.isAlive() || e.level() != sp.level()) { Manifest.close(sp, s, DUEL); Manifest.sync(sp); return; }
        Vec3 c = s.at[DUEL];
        if (s.n[DUEL] == 1) return; // perseguição aberta: o próximo acerto nele é que vale
        if (!waived(sp, s) && sp.position().subtract(c).horizontalDistance() > AREA + 0.4) { // quem propôs saiu: acabou
            Journey.say(sp, 1, "", "ohm.dica.avesso.saiu");
            Manifest.close(sp, s, DUEL);
            Manifest.sync(sp);
        } else if (e.position().subtract(c).horizontalDistance() > AREA + e.getBbWidth() / 2 + 0.3) { // ele saiu primeiro: você ganha o passo, ninguém é puxado
            s.n[DUEL] = 1;
            s.until[DUEL] = n + CHASE;
            sp.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, CHASE, 1, false, false));
            card(sp, s, DUEL, 1, c, e.position(), e.getId());
            Journey.say(sp, 1, "", "ohm.dica.avesso.persiga");
            Manifest.sound(sp, "avesso_tinta", 1f, 0.8f);
            Manifest.sync(sp);
        }
    }

    @Override public void shut(ServerPlayer sp, State s, int k) {
        if (k <= DUEL && !s.done && !s.quit && sp.isAlive()) { // o tempo acabou, ou a condição se perdeu
            Manifest.sound(sp, "avesso_expira", 0.7f, 1f);
            Manifest.draw(sp, s, k, 41, sp.position(), sp.position(), 0, 22, false);
            if (k == PAGE && !waived(sp, s)) Journey.say(sp, 1, "", "ohm.dica.avesso.perdida");
        }
        switch (k) {
            case NAME -> { s.memory = null; s.quarry = null; }
            case DUEL -> s.quarry = null;
            case WITNESS -> s.seer = null;
            case ERROR -> s.dueAt = -1;
            default -> { }
        }
    }
}
