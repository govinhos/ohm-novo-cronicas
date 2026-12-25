package com.ohm.combat;

import com.ohm.campaign.Journey;
import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Act;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Power;
import com.ohm.combat.Powers.Shape;
import com.ohm.yard.Lab;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Encontro das Matérias (0.10.7, orientação 029): Orun carrega até duas matérias colhidas do mundo ({@link Matter}). Um toque usa só a
 * da frente; segurar e soltar junta as duas, e cada par vira outra coisa, com outra tarefa. O número da habilidade que sai é o do
 * fruto, então ficha, desenho e golpe são dele. O Ciclo das Águas, a suprema, é a mesma água em cinco estados.
 */
final class OrunNova implements Manifest.Kit {
    static final int MEET = 15, FIRE = 16, WATER = 17, EARTH = 18, WIND = 19, JET = 20, ICE = 21, MUD = 22, SLAG = 23, THERMAL = 24, SAND = 25, CYCLE = 26;
    private static final Power O = Power.ORUN;
    /** Ticks em que a placa de escória ainda queima; depois só cobre. */
    private static final int HOT = 45;
    /** Fase do desenho das cargas em volta do corpo. */
    private static final int ORBIT = 40;

    private static int now(ServerPlayer sp) { return Manifest.now(sp); }
    private static int left(ServerPlayer sp, State s, int k) { return Math.max(1, s.until[k] - now(sp)); }

    // ------------------------------------------------------------------ cargas
    /** Tecla de colher: 0 troca a da frente, 1 colhe o que a mira alcança. */
    static void gather(ServerPlayer sp, State s, int what) {
        int n = now(sp);
        if (what == 0) {
            if (s.held[1] < 0) return;
            int a = s.held[0];
            s.held[0] = s.held[1];
            s.held[1] = a;
            Manifest.sound(sp, "latao_encaixe", 0.35f, 1.8f);
        } else {
            int m = Matter.aimed(sp);
            Vec3 from = Matter.from(sp);
            // 0.10.8 (030): só fonte do mundo. Brasa e poça deixadas por uma técnica servem à luta, não voltam a ser carga.
            if (m < 0) { Journey.say(sp, 1, "", "ohm.dica.orun.nada_na_mira"); return; }
            if (s.held[1] >= 0 && s.swapAt < n) { s.swapAt = n + 60; Journey.say(sp, 1, "", "ohm.dica.orun.substituir"); return; } // cheias: só o segundo pedido troca a de trás
            s.swapAt = -1;
            s.held[1] = s.held[0];
            s.held[0] = m;
            Manifest.draw(sp, s, MEET, m, from, sp.position().add(0, 1, 0), 0, 24, false);
            Manifest.sound(sp, from, voice(FIRE + m), 0.7f, 1.35f);
        }
        orbit(sp, s);
        Manifest.sync(sp);
    }

    static void orbit(ServerPlayer sp, State s) {
        int a = OrunFour.on(sp, s) ? -1 : s.held[0], b = a < 0 ? -1 : s.held[1]; // no Orun simples nada gira em volta do corpo
        Manifest.draw(sp, s, MEET, ORBIT + (a + 1) * 5 + b + 1, sp.position(), sp.position(), 0, a < 0 ? 1 : 240, true);
    }

    /** Voz da matéria, para o golpe e para a colheita. */
    static String voice(int k) {
        return switch (k) { case WATER, CYCLE -> "orun_agua"; case EARTH, MUD, SLAG -> "orun_terra"; case WIND, THERMAL, SAND -> "orun_ar"; case JET -> "orun_vapor"; case ICE -> "orun_gelo"; default -> "orun_brasa"; };
    }

    // ------------------------------------------------------------------ teclas
    @Override public String refuse(ServerPlayer sp, State s, int k) {
        if (k != MEET) return null;
        if (s.held[0] < 0) return "ohm.dica.orun.sem_carga";
        return s.both && s.held[1] < 0 ? "ohm.dica.orun.uma_carga" : null;
    }

    @Override public boolean again(ServerPlayer sp, State s, int k, int side) {
        if (k != CYCLE || !s.open(k, now(sp))) return false;
        if (now(sp) - s.gapAt >= 12) turn(sp, s);
        return true;
    }

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        int n = now(sp);
        Vec3 me = sp.position(), d = Forms.flat(Spells.dir(sp));
        if (k == CYCLE) {
            s.at[k] = Forms.ground(sp, me.add(d.scale(Bow.room(sp, d, 3.5))));
            s.n[k] = -1;
            turn(sp, s);
            return;
        }
        boolean mix = s.both && s.held[1] >= 0 && s.held[0] != s.held[1]; // duas iguais são dois usos simples, não uma fusão
        if (s.both && !mix) Journey.say(sp, 1, "", "ohm.dica.orun.iguais");
        int f = Matter.fruit(s.held[0], mix ? s.held[1] : -1), life = Powers.window(O, f);
        if (Lab.free(sp)) { /* a escolha fica para o próximo uso */ } else if (mix) s.held[0] = s.held[1] = -1; else { s.held[0] = s.held[1]; s.held[1] = -1; }
        orbit(sp, s);
        if (s.until[f] >= n) Manifest.close(sp, s, f); // uma obra de cada por vez
        s.cast = f;
        s.used[f]++;
        s.n[f] = 0;
        if (life > 0) s.until[f] = n + life;
        Vec3 ahead = me.add(d.scale(Bow.room(sp, d, 4)));
        switch (f) {
            case FIRE -> { Forms.run(sp, O, f, me, 1); Orun.spot(sp, ahead.add(0, 0.2, 0), 0, 120); Manifest.draw(sp, s, f, 0, me, ahead, 0, 22, false); }
            case WATER -> { Orun.unspot(sp, 0); Forms.run(sp, O, f, me, 1); Orun.spot(sp, ahead, 1, 120); Manifest.draw(sp, s, f, 0, me, ahead, 1.4, 30, false); }
            case EARTH -> { Forms.run(sp, O, f, me, 1); s.at[f] = me; s.to[f] = d; Manifest.draw(sp, s, f, 0, me.add(d.scale(1.3)), me.add(d.scale(2.3)), 1.3, life, true); }
            case WIND -> {
                Vec3 way = side == 1 ? Spells.right(d).scale(-1) : side == 2 ? Spells.right(d) : d.scale(-1);
                Forms.run(sp, O, f, me, 1);
                double far = Manifest.step(sp, way, 3.5);
                Manifest.draw(sp, s, f, 0, me, me.add(way.scale(Math.max(1, far))), 0, 22, false);
            }
            case JET -> { Forms.run(sp, O, f, me, 1); Manifest.draw(sp, s, f, 0, me, ahead, 0, 26, false); }
            case ICE -> {
                s.at[f] = me.add(d.scale(0.8));
                s.to[f] = me.add(d.scale(0.8 + Bow.room(sp, d, 8)));
                Manifest.draw(sp, s, f, 0, s.at[f], s.to[f], 0.9, life, true);
            }
            case MUD -> { Vec3 to = Orun.aim(sp, 10); s.at[f] = to; Forms.run(sp, O, f, to, 1); Orun.spot(sp, to, 1, life); Manifest.draw(sp, s, f, 0, to, me, 3, life, true); }
            case SLAG -> { s.at[f] = me.add(d.scale(1.8)); s.to[f] = d; Forms.run(sp, O, f, me, 1); Orun.spot(sp, s.at[f].add(0, 0.2, 0), 0, HOT); Manifest.draw(sp, s, f, 0, s.at[f], s.at[f].add(d), 1.6, life, true); }
            case THERMAL -> {
                Forms.run(sp, O, f, me, 1);
                sp.setDeltaMovement(sp.getDeltaMovement().x, 0.74, sp.getDeltaMovement().z);
                sp.hurtMarked = true;
                sp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 46, 0, false, false));
                Manifest.draw(sp, s, f, 0, me, me, 2.8, 40, false);
            }
            default -> { Forms.run(sp, O, f, me, 1); Manifest.draw(sp, s, f, 0, me, me.add(d), 3.4, 24, false); }
        }
        if (f >= JET && f <= SAND) Manifest.sound(sp, "orun_fusao", 0.55f, 1f); // duas matérias diferentes: primeiro se ouvem elas se comendo
        Manifest.sound(sp, Manifest.voice(O, f), 1f, 1f);
    }

    // ------------------------------------------------------------------ Ciclo das Águas
    private static final int[] SPAN = {60, 50, 45, 50, 1};
    /** Próximo estado: poça, vapor, chuva, gelo, estilhaço. Sem toque, o estado passa sozinho quando o tempo dele acaba. */
    private static void turn(ServerPlayer sp, State s) {
        int n = now(sp), step = ++s.n[CYCLE];
        Vec3 c = s.at[CYCLE];
        s.gapAt = n;
        s.dueAt = n + SPAN[Math.min(step, 4)];
        s.until[CYCLE] = Math.max(s.until[CYCLE], s.dueAt + 4);
        Beat b = Powers.beats(O, CYCLE, s.arm).get(Math.min(step, 4));
        Forms.run(sp, O, CYCLE, c, Forms.flat(Spells.dir(sp)), 1 / Powers.Grip.scale(s.arm.family()), List.of(b));
        if (step == 0 || step == 2) Orun.spot(sp, c, 1, SPAN[step]);
        if (step > 0) Manifest.sound(sp, c, "poder_orun_27_" + step, 1.2f, 1f);
        if (step >= 4) { Manifest.draw(sp, s, CYCLE, 4, c, c, 5, 34, false); Manifest.close(sp, s, CYCLE); Manifest.sync(sp); return; }
        Manifest.draw(sp, s, CYCLE, step, c, sp.position(), b.a(), SPAN[step] + 6, true);
        Manifest.sync(sp);
    }

    // ------------------------------------------------------------------ o combate avisa
    @Override public void contact(ServerPlayer sp, State s, Vec3 at, LivingEntity e) {
        if (e == null) return;
        int n = now(sp);
        if (s.open(ICE, n) && track(s, e.position()) < 1.2 + e.getBbWidth() / 2) { // uma pancada na trilha a parte inteira
            Vec3 a = s.at[ICE], b = s.to[ICE];
            Manifest.close(sp, s, ICE);
            Forms.run(sp, O, ICE, e.position(), 1);
            Manifest.draw(sp, s, ICE, 1, a, b, 0.9, 26, false);
            Manifest.sound(sp, e.position(), "poder_orun_22_parte", 1.1f, 1f);
            var arm = com.ohm.combat.Arms.of(sp.getMainHandItem());
            if (arm != null && arm.family() == com.ohm.progress.Family.FOICE && !Spells.heavy(e)) Forms.pull(e, sp.position(), 0.7); // a foice traz de volta quem escorregava
            if (arm != null && arm.family() == com.ohm.progress.Family.MARTELO) for (LivingEntity o : Spells.near(sp, a.lerp(b, 0.5), a.distanceTo(b) / 2 + 1)) // a marreta parte a pista até as duas pontas: abala, sem ferir de novo
                if (o != e && o.distanceToSqr(e) > 9 && line(a, b, o.position()) < 1 + o.getBbWidth() / 2 && o instanceof Poised p) p.addPosture(8);
            Manifest.react(sp, s);
            Manifest.sync(sp);
        }
        if (s.open(SAND, n) && e instanceof Poised p) { // a casca lixada cede mais
            Manifest.close(sp, s, SAND);
            p.addPosture(14);
            Manifest.draw(sp, s, SAND, 1, e.position(), sp.position(), 1, 18, false);
            Manifest.react(sp, s);
            Manifest.sync(sp);
        }
    }

    /** Distância até a trilha de gelo, no chão. */
    private static double track(State s, Vec3 p) { return line(s.at[ICE], s.to[ICE], p); }
    private static double line(Vec3 a, Vec3 b, Vec3 p) {
        Vec3 ab = b.subtract(a), q = p.subtract(a);
        double k = Math.max(0, Math.min(1, (q.x * ab.x + q.z * ab.z) / Math.max(0.01, ab.horizontalDistanceSqr())));
        return Math.abs(q.y) > 2 ? 99 : a.add(ab.scale(k)).subtract(p).horizontalDistance();
    }

    @Override public void marked(ServerPlayer sp, State s, int k, LivingEntity e) {
        if (k == FIRE || k == SLAG || k == JET || k == THERMAL) Orun.mark(sp, e, 0, Orun.MARK);
        if (k == WATER || k == MUD || k == JET || k == CYCLE) Orun.mark(sp, e, 1, Orun.MARK);
        if (k == WATER) e.clearFire();
        if (k == FIRE) Pact.act(sp, Pact.EMBER, e);
        if (k == JET) Pact.act(sp, Pact.STEAM, e);
    }

    /** Cunha de terra e placa de escória: param o golpe comum que vem do outro lado delas. */
    @Override public float guard(ServerPlayer sp, State s, LivingEntity foe, boolean common) {
        if (!common) return 1;
        int n = now(sp);
        if (s.open(EARTH, n) && behind(sp, foe, s.at[EARTH].add(s.to[EARTH].scale(1.3)), s.to[EARTH], 2)) {
            Manifest.draw(sp, s, EARTH, 1, s.at[EARTH].add(s.to[EARTH].scale(1.3)), foe.position(), 1.3, 20, false);
            Manifest.close(sp, s, EARTH);
            held(sp, s);
            return 0.5f;
        }
        if (s.open(SLAG, n) && s.until[SLAG] - n < Powers.window(O, SLAG) - HOT && behind(sp, foe, s.at[SLAG], s.to[SLAG], 1.9)) {
            boolean last = ++s.n[SLAG] >= 2;
            Manifest.draw(sp, s, SLAG, last ? 3 : 2, s.at[SLAG], foe.position(), 1.6, last ? 22 : left(sp, s, SLAG), !last);
            if (last) Manifest.close(sp, s, SLAG);
            held(sp, s);
            return 0.45f;
        }
        return 1;
    }

    private static void held(ServerPlayer sp, State s) {
        Manifest.sound(sp, "poder_orun_7_racha", 0.9f, 0.7f);
        Manifest.gain(sp, s, Manifest.SHIELD);
        Manifest.sync(sp);
    }

    /** O jogador está atrás da peça e o inimigo do outro lado? */
    private static boolean behind(ServerPlayer sp, LivingEntity foe, Vec3 at, Vec3 d, double wide) {
        Vec3 me = sp.position().subtract(at), it = foe.position().subtract(at);
        double a = me.dot(d), b = it.dot(d);
        if (a > 0.4 || b <= 0 || a < -4) return false;
        Vec3 mid = me.lerp(it, -a / Math.max(0.01, b - a));
        return Math.abs(mid.dot(Spells.right(d))) < wide;
    }

    // ------------------------------------------------------------------ andamento
    @Override public void tick(ServerPlayer sp, State s, int n) {
        if (s.held[0] >= 0 && sp.tickCount % 220 == 0 && !OrunFour.on(sp, s)) orbit(sp, s);
        if (s.open(CYCLE, n) && s.dueAt <= n) turn(sp, s);
        if (n % 5 != 0) return;
        if (s.open(ICE, n)) {
            if (track(s, sp.position()) < 1.1) sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 12, 1, false, false));
            for (LivingEntity e : Spells.near(sp, s.at[ICE].lerp(s.to[ICE], 0.5), s.at[ICE].distanceTo(s.to[ICE]) / 2 + 1)) if (!Spells.heavy(e) && track(s, e.position()) < 1 + e.getBbWidth() / 2) Spells.bind(e, 0.45, 8); // quem pisa escorrega
        }
        if (s.open(SLAG, n)) {
            int age = Powers.window(O, SLAG) - (s.until[SLAG] - n);
            if (age < HOT) for (LivingEntity e : Spells.near(sp, s.at[SLAG], 2)) Orun.mark(sp, e, 0, 60);
            else if (age < HOT + 5) { Manifest.draw(sp, s, SLAG, 1, s.at[SLAG], s.at[SLAG].add(s.to[SLAG]), 1.6, left(sp, s, SLAG), true); Manifest.sound(sp, s.at[SLAG], "orun_vapor", 0.6f, 1.5f); }
        }
    }

    @Override public void shut(ServerPlayer sp, State s, int k) { if (k == MUD) Orun.unspot(sp, 1); }
}
