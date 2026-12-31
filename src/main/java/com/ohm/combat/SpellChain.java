package com.ohm.combat;

import com.ohm.compat.EpicFightServer;
import com.ohm.registry.OhmSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 0.10.33 e 0.10.35 (orientações 052 e 054): os golpes próprios do Cajado, do Grimório e da Lanterna no novo combate (só na Arena, com J). O clique chega direto
 * aqui, como nas outras armas ({@link #key}); a Energia e os sons continuam os de {@link Spells}. Segurar o ataque encadeia. O corpo fica livre logo depois do
 * contato, e a esquiva corta o gesto a qualquer momento ({@code EpicFightServer.loosen}).
 *
 * <ul>
 *   <li><b>Cajado:</b> faísca, leque de três, faísca que salta, raio que atravessa. Cada acerto prende um caco em quem o levou; o raio estilhaça todos.</li>
 *   <li><b>Grimório:</b> folha por um lado, folha pelo outro, duas margens que se cruzam na mira, folha que vai e volta à mão.</li>
 *   <li><b>Lanterna:</b> toque à frente, meia-volta larga, volta inteira, três dobres que andam para a frente.</li>
 *   <li><b>Momentos:</b> recuo (Trás apertado), saída da esquiva, corrida e salto, um de cada por instrumento.</li>
 * </ul>
 *
 * <p>Clipes: {@code tools/blender/gestos_magia.py}. O tick do contato está em {@link #BEATS}: (ligação 0,06 + contato) x 20.</p>
 */
final class SpellChain {
    private static final Map<Arms.Art, int[]> BEATS = Map.of(Arms.Art.PRISMA, new int[] {4, 5, 6, 9}, Arms.Art.ENTRELINHAS, new int[] {4, 5, 6, 8}, Arms.Art.ABRIGO, new int[] {4, 5, 6, 9});
    /** Os momentos têm o mesmo contato nos três instrumentos. */
    private static final Map<String, Integer> MOMENTS = Map.of("recuo", 5, "esquiva", 4, "corrida", 5, "ar", 4);
    /** Ticks sem atacar que fazem a sequência recomeçar, contados do começo do último golpe; quanto um toque espera o corpo; e o intervalo entre dois recuos. */
    private static final int GAP = 34, BUFFER = 10, BACK = 24, DODGE = 24;
    private static final double JUMP = 6, TURN = Math.toRadians(13), REACH = 13;
    /** Cacos presos em cada inimigo: quantos cabem, quanto duram, o que cada um vale quando o raio os estilhaça e a Energia que devolve. */
    private static final int SHARDS = 6, STAY = 160, REFUND = 2;
    private static final float SHATTER = 1.8f;
    /** Energia que volta com o quarto golpe certeiro, e com um aparo ou uma esquiva na hora. */
    private static final int CLOSE = 3, PERFECT = 10;
    /** Desenhos de client/vfx/SpellScenes. */
    private static final int BOLT = 0, BURST = 1, LANCE = 2, STUCK = 3, BREAK = 4, SNARE = 5, PAGES = 6, BELL = 7;

    private static final class Turn {
        final Arms.Profile arm;
        final String clip, step;
        /** Lugar na sequência; nos momentos, o do golpe que eles valem. */
        final int k, start, beat;
        boolean done;
        Turn(Arms.Profile arm, String step, int k, int start) {
            this.arm = arm; this.step = step; this.k = k; this.start = start; clip = arm.id() + "_novo_" + step;
            beat = MOMENTS.containsKey(step) ? MOMENTS.get(step) : BEATS.get(arm.art())[k - 1];
        }
    }
    private static final class Want { boolean down, back, front; int at = -1000, backAt = -1000, dodged = -1; }
    private record Later(int at, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim, Runnable run) {}
    private record Stuck(int count, int until) {}

    private static final Map<UUID, Turn> turns = new HashMap<>();
    private static final Map<UUID, Want> wants = new HashMap<>();
    private static final Map<UUID, List<Later>> later = new HashMap<>();
    private static final Map<UUID, Map<Integer, Stuck>> stuck = new HashMap<>();

    private SpellChain() {}

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }

    /** O ataque deste jogador é daqui agora? */
    static boolean owns(ServerPlayer sp) {
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        return arm != null && BEATS.containsKey(arm.art()) && com.ohm.yard.Lab.sample(sp) && com.ohm.compat.Compat.epicFight() && sp.isAlive() && Field.allowed(sp) && sp.getVehicle() == null;
    }

    /** O pedido do cliente, com os bits de {@link Sample#key}. Falso: a arma da mão não é um instrumento. */
    static boolean key(ServerPlayer sp, int what) {
        if (!owns(sp)) { wants.remove(sp.getUUID()); return false; }
        if ((what & (8 | 16)) != 0) return true;
        Want w = wants.computeIfAbsent(sp.getUUID(), k -> new Want());
        w.front = (what & 2) != 0;
        w.back = (what & 32) != 0;
        if ((what & 64) != 0) return true;
        w.down = (what & 1) != 0;
        if (w.down) w.at = now(sp);
        return true;
    }

    /** Começa o golpe que o momento pede, se o corpo já aceita. */
    private static void drive(ServerPlayer sp, int n) {
        Want w = wants.get(sp.getUUID());
        if (w == null || !w.down && n - w.at > BUFFER) return;
        if (!owns(sp)) { wants.remove(sp.getUUID()); return; }
        Turn was = turns.get(sp.getUUID());
        if (was != null && !was.done || Spells.active(sp) || Arms.scripted(sp) || com.ohm.campaign.Talk.busy(sp) || Vigor.guarding(sp) || EpicFightServer.dodging(sp) || !EpicFightServer.ready(sp)) return;
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (!Spells.pays(sp, arm)) { w.down = false; w.at = -1000; Spells.empty(sp); return; }
        boolean fresh = was == null || was.arm != arm || n - was.start > GAP;
        int dodge = n - Vigor.sinceDodgeStart(sp), k = fresh ? 1 : was.k % 4 + 1;
        String step;
        if (!sp.onGround() && !sp.isInWater()) { step = "ar"; k = 1; }
        else if (w.back && !w.front && n - w.backAt > BACK) { step = "recuo"; w.backAt = n; k = 1; }
        else if (n - dodge <= DODGE && dodge != w.dodged) { step = "esquiva"; w.dodged = dodge; k = 2; } // uma por esquiva, e a sequência segue do terceiro
        else if (sp.isSprinting() && fresh) { step = "corrida"; k = 1; }
        else step = String.valueOf(k);
        Turn t = new Turn(arm, step, k, n);
        if (!EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + t.clip)) return;
        w.at = -1000;
        turns.put(sp.getUUID(), t);
    }

    /** Fecha o que estava em curso; {@code all}: também o que já tinha saído e ainda ia bater. */
    static void forget(ServerPlayer sp, boolean all) {
        Turn t = turns.get(sp.getUUID());
        if (t != null) t.done = true;
        if (all) { turns.remove(sp.getUUID()); later.remove(sp.getUUID()); wants.remove(sp.getUUID()); stuck.remove(sp.getUUID()); }
    }

    /** Aparo ou esquiva na hora certa: a Energia volta, para quem luta sozinho não ter de fugir à espera dela. */
    static void guarded(ServerPlayer sp) { if (owns(sp)) Energy.gain(sp, PERFECT); }

    static void tick(ServerPlayer sp) {
        int n = now(sp);
        List<Later> due = later.get(sp.getUUID());
        if (due != null) {
            if (!sp.isAlive()) due.clear();
            for (Later l : new ArrayList<>(due)) if (n >= l.at) { due.remove(l); if (l.dim == sp.level().dimension()) l.run.run(); }
            if (due.isEmpty()) later.remove(sp.getUUID());
        }
        Turn t = turns.get(sp.getUUID());
        if (t != null && !t.done) {
            if (!sp.isAlive() || !t.arm.is(sp.getMainHandItem()) || EpicFightServer.dodging(sp) || n - t.start > 1 && !String.valueOf(EpicFightServer.animation(sp)).contains(t.clip)) t.done = true; // interrompido: nada sai e nada é cobrado
            else if (n - t.start >= t.beat) {
                t.done = true;
                if (Spells.pay(sp, t.arm)) switch (t.arm.art()) { case PRISMA -> staff(sp, t); case ENTRELINHAS -> book(sp, t); default -> bell(sp, t); }
            }
        }
        drive(sp, n);
    }

    /** Forma grande e simples do golpe: quem, lugar, frente, qual, medida, quantos, outro lugar. */
    private static void draw(ServerPlayer sp, Arms.Profile arm, int what, Vec3 at, Vec3 d, double size, int n, Vec3 to) {
        WeaponFx.send(sp.serverLevel(), at, WeaponFx.CHANT, arm, com.ohm.progress.Arts.way(sp, arm.family()), sp.getId(), at, d, what, size, n, to);
    }

    private static void after(ServerPlayer sp, int ticks, Runnable run) { later.computeIfAbsent(sp.getUUID(), k -> new ArrayList<>()).add(new Later(now(sp) + ticks, sp.level().dimension(), run)); }
    private static void sound(ServerPlayer sp, Vec3 at, SoundEvent s, float volume, float pitch) { sp.serverLevel().playSound(null, at.x, at.y, at.z, s, SoundSource.PLAYERS, volume, pitch); }
    private static Vec3 yaw(Vec3 d, double a) { double c = Math.cos(a), s = Math.sin(a); return new Vec3(d.x * c - d.z * s, d.y, d.x * s + d.z * c); }

    // ------------------------------------------------------------------ Cajado
    private static void staff(ServerPlayer sp, Turn t) {
        Vec3 d = Spells.dir(sp), eye = sp.getEyePosition();
        int bond = Bond.charge(sp);
        float post = t.arm.posture();
        boolean heavy = t.step.equals("4") || t.step.equals("corrida");
        sound(sp, eye, OhmSounds.spell("faisca"), heavy ? 1 : 0.9f, heavy ? 0.72f : 0.92f + t.k * 0.06f);
        List<LivingEntity> hit = new ArrayList<>();
        switch (t.step) {
            case "2" -> { for (int i = -1; i <= 1; i++) ray(sp, eye, yaw(d, i * TURN), 9, 0.6f, post * 0.5f, hit); }
            case "3" -> {
                Vec3 end = ray(sp, eye, d, REACH, 1, post, hit);
                LivingEntity from = hit.isEmpty() ? null : hit.get(0);
                after(sp, 2, () -> jump(sp, end, from, post));
            }
            case "4" -> { lance(sp, t, eye, d, REACH + 1, Spells.SPARK * 1.9f, post * 1.8f, 0.35, hit); }
            case "corrida" -> { lance(sp, t, eye, d, 7, Spells.SPARK * 1.5f, post * 1.6f, 0.6, hit); }
            case "recuo" -> snare(sp, t, eye, post);
            case "esquiva" -> { // três cacos seguidos: cada um sai para onde a mira está naquele instante
                ray(sp, eye, d, REACH, 0.6f, post * 0.6f, hit);
                for (int i = 1; i <= 2; i++) after(sp, 2 * i, () -> { if (t.arm.is(sp.getMainHandItem())) { sound(sp, sp.getEyePosition(), OhmSounds.spell("faisca"), 0.7f, 1.2f); ray(sp, sp.getEyePosition(), Spells.dir(sp), REACH, 0.6f, post * 0.6f, new ArrayList<>()); } });
            }
            case "ar" -> { // o vidro cai e se espalha onde bate
                Vec3 end = ray(sp, eye, d, REACH, 1, post, hit);
                draw(sp, t.arm, BURST, end, d, 1.8, 1, end);
                for (LivingEntity e : Spells.near(sp, end, 1.8)) if (!hit.contains(e) && Spells.clear(sp, end.add(0, 0.2, 0), e)) { strike(sp, e, end, e.getBoundingBox().getCenter(), Spells.SPARK * 0.8f, post, d, 0.2, 0.8, true); hit.add(e); }
            }
            default -> Aethr.beam(sp, ray(sp, eye, d, REACH, 1.05f, post, hit));
        }
        if (!hit.isEmpty() && t.step.equals("4")) Energy.gain(sp, CLOSE);
        close(sp, hit, eye.add(d.scale(3)), bond);
    }

    /** O raio cheio: a fila inteira, e em cada corpo os cacos presos estilhaçam. */
    private static void lance(ServerPlayer sp, Turn t, Vec3 eye, Vec3 d, double reach, float damage, float posture, double push, List<LivingEntity> hit) {
        Vec3 end = Spells.wall(sp, eye, eye.add(d.scale(reach)));
        SpellFx.send(sp.serverLevel(), eye, SpellFx.BEAM, SpellFx.next(), Spells.tip(sp, d), end, end, 0);
        draw(sp, t.arm, LANCE, Spells.tip(sp, d), d, t.k == 4 ? 1 : 0.7, 0, end);
        sound(sp, eye, OhmSounds.spell("prisma_feixe"), 0.6f, t.k == 4 ? 1.25f : 1.4f);
        for (LivingEntity e : Spells.along(sp, eye, end, 0.55)) { // cada corpo tira um pouco da luz
            float worth = Math.max(0.55f, 1 - 0.12f * hit.size());
            int held = t.k == 4 ? take(sp, e) : 0;
            strike(sp, e, eye, end, t.k == 4 ? Breach.afar(sp, e, damage * worth + held * SHATTER) : damage * worth, (posture + 2 * held) * worth, d, push, 1, false);
            if (held > 0) {
                Vec3 mid = e.getBoundingBox().getCenter();
                draw(sp, t.arm, BREAK, mid, d, 0.9 + 0.22 * held + e.getBbWidth() * 0.4, held, mid);
                sound(sp, mid, OhmSounds.spell("prisma_contato"), 1, 1.25f - 0.07f * held);
                Energy.gain(sp, Math.min(8, REFUND * held));
            }
            hit.add(e);
        }
        if (hit.isEmpty()) SpellFx.send(sp.serverLevel(), end, SpellFx.FADE, SpellFx.next(), end, 0);
        Aethr.beam(sp, end);
    }

    /** O recuo larga um cristal onde o corpo estava; ele quebra logo depois em quem veio atrás. */
    private static void snare(ServerPlayer sp, Turn t, Vec3 eye, float post) {
        Vec3 way = Vec3.directionFromRotation(0, sp.getYRot()), at = Spells.wall(sp, eye, eye.add(way.scale(1.4))).add(0, 0.7 - sp.getEyeHeight(), 0);
        draw(sp, t.arm, SNARE, at, way, 2.6, 9, at);
        sound(sp, at, OhmSounds.spell("prisma_fixa"), 1, 1.1f);
        after(sp, 9, () -> {
            draw(sp, t.arm, BURST, at, way, 2.6, 2, at);
            sound(sp, at, OhmSounds.spell("prisma_contato"), 1, 0.9f);
            for (LivingEntity e : Spells.near(sp, at, 2.6)) if (Spells.clear(sp, at, e)) { strike(sp, e, at, e.getBoundingBox().getCenter(), Spells.SPARK * 1.4f, post * 1.6f, way, 0.4, 1, true); stick(sp, e, 1); }
        });
    }

    /** Uma faísca reta até o primeiro corpo ou a primeira parede. Devolve onde ela acabou. */
    private static Vec3 ray(ServerPlayer sp, Vec3 eye, Vec3 d, double reach, float worth, float posture, List<LivingEntity> hit) {
        Vec3 end = Spells.wall(sp, eye, eye.add(d.scale(reach))), tip = Spells.tip(sp, d);
        List<LivingEntity> on = Spells.along(sp, eye, end, 0.55); // 0.10.35: quem desvia rápido não some da mira por um palmo
        LivingEntity e = on.isEmpty() ? null : on.get(0);
        if (e != null) end = Spells.touch(e, eye, eye.add(d.scale(Math.max(0.6, e.getBoundingBox().getCenter().subtract(eye).dot(d)))));
        SpellFx.send(sp.serverLevel(), end, SpellFx.SPARK, SpellFx.next(), tip, end, e == null ? 0 : 1);
        draw(sp, Arms.CAJADO, BOLT, tip, d, worth, e == null ? 0 : 1, end);
        if (e == null) SpellFx.send(sp.serverLevel(), end, SpellFx.FADE, SpellFx.next(), end, 0);
        else { strike(sp, e, eye, end, Spells.SPARK * worth, posture, d, 0.12, 0.7, true); if (!hit.contains(e)) hit.add(e); }
        return end;
    }

    /** O ricochete: de onde a faísca parou para o inimigo mais perto dali que ainda não a levou. Sem outro, volta ao mesmo, mais fraco: contra um chefe sozinho ele também vale. */
    private static void jump(ServerPlayer sp, Vec3 from, LivingEntity not, float posture) {
        LivingEntity e = Spells.near(sp, from, JUMP).stream().filter(x -> x != not && x.isAlive() && Spells.clear(sp, from, x)).min(java.util.Comparator.comparingDouble(x -> x.distanceToSqr(from))).orElse(null);
        boolean same = e == null && not != null && not.isAlive() && not.level() == sp.level() && not.distanceToSqr(from) < JUMP * JUMP;
        if (same) e = not;
        if (e == null) return;
        Vec3 a = same ? from.add(0, 1.4, 0) : from, to = e.getBoundingBox().getCenter(), d = to.subtract(a);
        if (d.lengthSqr() < 1e-4) return;
        SpellFx.send(sp.serverLevel(), to, SpellFx.SPARK, SpellFx.next(), a, to, 1);
        draw(sp, Arms.CAJADO, BOLT, a, d.normalize(), 0.7, 1, to);
        strike(sp, e, a, to, Spells.SPARK * (same ? 0.5f : 0.85f), posture * (same ? 0.5f : 1), d.normalize(), 0.12, 0.9, true);
    }

    /** Prende {@code n} cacos; o cliente os mostra girando em volta do corpo. */
    private static void stick(ServerPlayer sp, LivingEntity e, int n) {
        if (!e.isAlive()) return;
        Map<Integer, Stuck> on = stuck.computeIfAbsent(sp.getUUID(), k -> new HashMap<>());
        int t = now(sp);
        on.values().removeIf(x -> x.until < t);
        Stuck was = on.get(e.getId());
        int count = Math.min(SHARDS, (was == null ? 0 : was.count) + n);
        on.put(e.getId(), new Stuck(count, t + STAY));
        Vec3 at = e.getBoundingBox().getCenter();
        WeaponFx.mark(sp.serverLevel(), at, WeaponFx.CHANT, Arms.CAJADO, 0, mark(e), e.getId(), at, new Vec3(0, 0, 1), STUCK, 0.5 + e.getBbWidth() * 0.6, count, new Vec3(STAY, 0, 0));
    }

    /** Tira os cacos deste corpo e diz quantos eram. */
    private static int take(ServerPlayer sp, LivingEntity e) {
        Map<Integer, Stuck> on = stuck.get(sp.getUUID());
        Stuck was = on == null ? null : on.remove(e.getId());
        if (was == null || was.until < now(sp)) return 0;
        WeaponFx.end(sp.serverLevel(), e.position(), mark(e));
        return was.count;
    }
    private static int mark(LivingEntity e) { return -300_000_000 - e.getId(); }

    /** O contato do vidro, com o som e o estilhaço de sempre. */
    private static void strike(ServerPlayer sp, LivingEntity e, Vec3 a, Vec3 b, float damage, float posture, Vec3 d, double push, double size, boolean sticks) {
        Vec3 on = Spells.touch(e, a, b);
        if (!Manifest.waits(sp)) {
            sound(sp, on, OhmSounds.spell("faisca_contato"), 1, size >= 1 ? 0.8f : 1.05f);
            Spells.glass(sp.serverLevel(), e, on, size);
        }
        Spells.wound(sp, e, damage, posture, d, push);
        if (sticks) stick(sp, e, 1);
    }

    // ------------------------------------------------------------------ Grimório
    private static void book(ServerPlayer sp, Turn t) {
        Vec3 d = Spells.dir(sp), from = sp.getEyePosition().add(d.scale(0.5)).add(0, -0.25, 0), r = Spells.right(d);
        int bond = Bond.charge(sp);
        double reach = Spells.PAGE_REACH - 0.5;
        sound(sp, from, OhmSounds.spell("folha"), 0.9f, t.k == 4 ? 0.82f : 0.94f + t.k * 0.06f);
        draw(sp, t.arm, PAGES, from.add(d.scale(0.6)), d, t.k == 4 ? 1.5 : 1, t.step.equals("recuo") || t.k == 3 ? 3 : t.k % 2 == 0 ? 2 : 1, from);
        switch (t.step) {
            case "recuo" -> { for (int i = -1; i <= 1; i++) { Vec3 way = yaw(d, i * TURN * 1.6); leaf(sp, t, from, way, Spells.right(way).scale(0.3 * i), 6, 5, 0.7f, false, bond, null); } } // três folhas abertas contra quem veio atrás
            case "esquiva" -> { for (int i = -1; i <= 1; i += 2) leaf(sp, t, from, d, r.scale(2.4 * i), reach, 6, 0.7f, true, bond, null); } // as duas dão a volta e se fecham por trás
            case "corrida" -> leaf(sp, t, from, d, r.scale(0.2), 7, 4, 1.35f, true, bond, null);
            case "ar" -> { for (int i = -1; i <= 1; i += 2) leaf(sp, t, from, d, r.scale(0.9 * i), reach + 2, 5, 0.75f, false, bond, null); }
            case "3" -> { for (int i = -1; i <= 1; i += 2) leaf(sp, t, from, d, r.scale(1.5 * i), reach, 7, 0.65f, false, bond, null); } // saem abertas e se cruzam no fim: quem está longe leva as duas
            case "4" -> leaf(sp, t, from, d, r.scale(-1.2), reach, 8, 0.85f, true, bond, end -> after(sp, 1, () -> {
                Vec3 hand = sp.getEyePosition().add(0, -0.3, 0), back = hand.subtract(end);
                double len = back.length();
                if (len < 1 || len > 16) return;
                sound(sp, end, OhmSounds.spell("folha"), 0.8f, 1.2f);
                Vec3 way = back.scale(1 / len);
                leaf(sp, t, end, way, Spells.right(way).scale(-1.2), len - 0.4, 8, 0.85f, true, bond, null); // volta pelo outro lado
            }));
            default -> leaf(sp, t, from, d, r.scale(t.k == 1 ? 0.7 : -0.7), reach, 6, t.k == 1 ? 0.9f : 1, false, bond, null);
        }
    }

    /** Uma folha em voo. {@code through}: atravessa os corpos, um corte em cada. {@code end}: onde ela parou. */
    private static void leaf(ServerPlayer sp, Turn t, Vec3 from, Vec3 d, Vec3 side, double reach, int ticks, float worth, boolean through, int bond, java.util.function.Consumer<Vec3> end) {
        int id = SpellFx.next();
        Set<Integer> cut = new HashSet<>();
        SpellFx.send(sp.serverLevel(), from, SpellFx.PAGE, id, from, d, side, reach, ticks);
        Spells.add(new Spells.Mark(sp, ticks) {
            Vec3 at(double k) { return from.add(d.scale(reach * k)).add(side.scale(Math.sin(Math.PI * k))); }
            @Override boolean tick(ServerPlayer own, int age) {
                Vec3 a = at(age / (double) ticks), b = at((age + 1) / (double) ticks), c = Spells.wall(own, a, b);
                for (LivingEntity e : Spells.along(own, a, c, 0.45)) {
                    if (!cut.add(e.getId())) continue;
                    Vec3 on = Spells.touch(e, a, c);
                    if (!Manifest.waits(own)) {
                        SpellFx.send(level, on, SpellFx.CUT, SpellFx.next(), on, through ? 1.0 : 0.75);
                        sound(own, on, OhmSounds.spell("folha_corte"), 1, 0.9f + t.k * 0.05f);
                    }
                    boolean in = Spells.wound(own, e, t.k == 4 ? Breach.afar(own, e, Spells.PAGE * worth) : Spells.PAGE * worth, t.arm.posture() * worth, d, 0.12);
                    if (cut.size() == 1 && t.step.equals("4") && end != null) Energy.gain(own, CLOSE);
                    if (cut.size() == 1) { Manifest.touch(own, on, e); if (in) Bond.hit(own, e, bond); }
                    if (!through) { SpellFx.send(level, on, SpellFx.END, id); return false; }
                }
                boolean stop = c.distanceToSqr(b) > 1e-4;
                if (!stop && age < ticks - 1) return true;
                SpellFx.send(level, c, SpellFx.END, id);
                if (end != null) { end.accept(stop ? c.subtract(d.scale(0.3)) : c); return false; } // ela não se desfaz: já vai voltar
                SpellFx.send(level, c, SpellFx.FADE, SpellFx.next(), c, 1);
                if (cut.isEmpty()) { sound(own, c, OhmSounds.spell("folha_solta"), 0.6f, 1); Manifest.touch(own, c, null); }
                return false;
            }
        });
    }

    // ------------------------------------------------------------------ Lanterna
    private static void bell(ServerPlayer sp, Turn t) {
        Vec3 look = Spells.dir(sp), flat = new Vec3(look.x, 0, look.z), h = flat.lengthSqr() < 1e-4 ? Vec3.directionFromRotation(0, sp.getYRot()) : flat.normalize(), c = sp.position();
        int bond = Bond.charge(sp);
        Set<Integer> rang = new HashSet<>();
        draw(sp, t.arm, BELL, c.add(0, 1.1, 0), h, t.k == 4 ? 1.4 : 1, t.step.equals("3") || t.step.equals("ar") ? 1 : 0, c);
        switch (t.step) {
            case "recuo" -> toll(sp, t, c.add(h), h, 3.4, -1, 1, 1.25f, 0.9, bond, rang); // o corpo já está saindo: o dobre fica onde ele estava e afasta
            case "esquiva" -> toll(sp, t, c, h, 3.6, 0.3, 1.5f, 1.1f, 0.3, bond, rang);
            case "corrida" -> toll(sp, t, c.add(h.scale(1.2)), h, 4.8, 0.75, 1.35f, 1.2f, 0.7, bond, rang);
            case "ar" -> toll(sp, t, c, h, 3.6, -1, 1.2f, 1.0f, 0.35, bond, rang);
            case "2" -> toll(sp, t, c, h, 4.2, 0.1, 0.9f, 1.52f, 0.15, bond, rang);
            case "3" -> toll(sp, t, c, h, 3.4, -1, 0.9f, 1.3f, 0.4, bond, rang);
            case "4" -> { // cada dobre nasce onde o outro acabou; ninguém leva dois
                for (int i = 0; i < 3; i++) {
                    Vec3 at = c.add(h.scale(0.2 + 2.0 * i));
                    float ring = 1.15f - 0.14f * i;
                    Runnable run = () -> toll(sp, t, at, h, 2.5, 0.2, 1.5f, ring, 0.45, bond, rang);
                    if (i == 0) run.run(); else after(sp, 3 * i, run);
                }
            }
            default -> toll(sp, t, c, h, Spells.BELL_REACH, Spells.BELL_CONE, 1, 1.4f, 0.15, bond, rang);
        }
    }

    private static void toll(ServerPlayer sp, Turn t, Vec3 at, Vec3 h, double reach, double cone, float worth, float pitch, double push, int bond, Set<Integer> rang) {
        Vec3 c = at.add(0, 1.1, 0);
        int way = com.ohm.progress.Arts.way(sp, t.arm.family());
        for (int i = 0; i < (cone <= -1 ? 2 : 1); i++) WeaponFx.send(sp.serverLevel(), c, WeaponFx.CONE, t.arm, way, c, i == 0 ? h : h.scale(-1), reach, cone <= -1 ? Math.PI / 2 : Math.acos(cone)); // volta inteira: dois meios aros
        sound(sp, c, SoundEvents.BELL_BLOCK, 0.7f, pitch);
        for (LivingEntity e : Spells.near(sp, at, reach + 1)) {
            Vec3 to = new Vec3(e.getX() - at.x, 0, e.getZ() - at.z);
            double gap = to.length() - e.getBbWidth() / 2;
            if (gap > reach || Math.abs(e.getY() - at.y) > (t.step.equals("ar") ? 4 : 2.5) || cone > -1 && gap > 0.5 && to.normalize().dot(h) < cone || !sp.hasLineOfSight(e) || !rang.add(e.getId())) continue;
            boolean in = Spells.wound(sp, e, t.k == 4 ? Breach.afar(sp, e, Spells.BELL * worth) : Spells.BELL * worth, t.arm.posture() * worth, cone <= -1 && to.lengthSqr() > 1e-4 ? to.normalize() : h, push);
            if (rang.size() == 1 && t.step.equals("4")) Energy.gain(sp, CLOSE);
            if (rang.size() == 1) { Manifest.touch(sp, e.getBoundingBox().getCenter(), e); if (in) Bond.hit(sp, e, bond); }
        }
    }

    /** Um golpe vale um acerto para a Energia e para o laço da Manifestação, não importa quantos corpos tocou. */
    private static void close(ServerPlayer sp, List<LivingEntity> hit, Vec3 miss, int bond) {
        if (hit.isEmpty()) { Manifest.touch(sp, miss, null); return; }
        Manifest.touch(sp, hit.get(0).getBoundingBox().getCenter(), hit.get(0));
        Bond.hit(sp, hit.get(0), bond);
    }
}
