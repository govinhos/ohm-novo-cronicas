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
 * 0.10.33 (orientação 052): a sequência própria do Cajado, do Grimório e da Lanterna no novo combate (só na Arena, com J). O clique, a Energia e os sons
 * continuam os de {@link Spells}; mudam o corpo e o que cada um dos quatro golpes faz. Corrida e salto seguem com o golpe antigo.
 *
 * <ul>
 *   <li><b>Cajado:</b> faísca, leque de três, faísca que salta para outro inimigo, raio que atravessa a fila.</li>
 *   <li><b>Grimório:</b> folha por um lado, folha pelo outro, duas margens que se cruzam na mira, folha que vai e volta à mão.</li>
 *   <li><b>Lanterna:</b> toque à frente, meia-volta larga, volta inteira, três dobres que andam para a frente.</li>
 * </ul>
 *
 * <p>Clipes: {@code tools/blender/gestos_magia.py}. O tick do contato está em {@link #BEATS}: (ligação 0,06 + contato) x 20.</p>
 */
final class SpellChain {
    private static final Map<Arms.Art, int[]> BEATS = Map.of(Arms.Art.PRISMA, new int[] {4, 5, 6, 9}, Arms.Art.ENTRELINHAS, new int[] {4, 5, 6, 8}, Arms.Art.ABRIGO, new int[] {4, 5, 6, 9});
    /** Ticks sem atacar que fazem a sequência recomeçar, contados do começo do último golpe. */
    private static final int GAP = 34;
    private static final double JUMP = 6, TURN = Math.toRadians(13);

    private static final class Turn {
        final Arms.Profile arm;
        final String clip;
        final int k, start;
        boolean done;
        Turn(Arms.Profile arm, int k, int start) { this.arm = arm; this.k = k; this.start = start; clip = arm.id() + "_novo_" + k; }
    }
    private record Later(int at, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim, Runnable run) {}

    private static final Map<UUID, Turn> turns = new HashMap<>();
    private static final Map<UUID, List<Later>> later = new HashMap<>();

    private SpellChain() {}

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }

    /** O Epic Fight começou um golpe da cadeia antiga ({@code name}): o corpo passa ao golpe próprio. Falso: vale o de sempre. */
    static boolean begin(ServerPlayer sp, Arms.Profile arm, String name) {
        if (!com.ohm.yard.Lab.sample(sp) || !BEATS.containsKey(arm.art()) || !Character.isDigit(name.charAt(name.length() - 1))) return false;
        Turn was = turns.get(sp.getUUID());
        int n = now(sp), k = was == null || was.arm != arm || n - was.start > GAP ? 1 : was.k % 4 + 1;
        Turn t = new Turn(arm, k, n);
        if (!EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + t.clip)) return false;
        turns.put(sp.getUUID(), t);
        return true;
    }

    /** Fecha o que estava em curso; {@code all}: também o que já tinha saído e ainda ia bater. */
    static void forget(ServerPlayer sp, boolean all) {
        Turn t = turns.get(sp.getUUID());
        if (t != null) t.done = true;
        if (all) { turns.remove(sp.getUUID()); later.remove(sp.getUUID()); }
    }

    static void tick(ServerPlayer sp) {
        int n = now(sp);
        List<Later> due = later.get(sp.getUUID());
        if (due != null) {
            if (!sp.isAlive()) due.clear();
            for (Later l : new ArrayList<>(due)) if (n >= l.at) { due.remove(l); if (l.dim == sp.level().dimension()) l.run.run(); }
            if (due.isEmpty()) later.remove(sp.getUUID());
        }
        Turn t = turns.get(sp.getUUID());
        if (t == null || t.done) return;
        if (!sp.isAlive() || !t.arm.is(sp.getMainHandItem()) || n - t.start > 1 && !String.valueOf(EpicFightServer.animation(sp)).contains(t.clip)) { t.done = true; return; } // interrompido: nada sai e nada é cobrado
        if (n - t.start < BEATS.get(t.arm.art())[t.k - 1]) return;
        t.done = true;
        if (!Spells.pay(sp, t.arm)) return;
        switch (t.arm.art()) { case PRISMA -> staff(sp, t); case ENTRELINHAS -> book(sp, t); default -> bell(sp, t); }
    }

    private static void after(ServerPlayer sp, int ticks, Runnable run) { later.computeIfAbsent(sp.getUUID(), k -> new ArrayList<>()).add(new Later(now(sp) + ticks, sp.level().dimension(), run)); }
    private static void sound(ServerPlayer sp, Vec3 at, SoundEvent s, float volume, float pitch) { sp.serverLevel().playSound(null, at.x, at.y, at.z, s, SoundSource.PLAYERS, volume, pitch); }
    private static Vec3 yaw(Vec3 d, double a) { double c = Math.cos(a), s = Math.sin(a); return new Vec3(d.x * c - d.z * s, d.y, d.x * s + d.z * c); }

    // ------------------------------------------------------------------ Cajado
    private static void staff(ServerPlayer sp, Turn t) {
        Vec3 d = Spells.dir(sp), eye = sp.getEyePosition();
        int bond = Bond.charge(sp);
        float post = t.arm.posture();
        sound(sp, eye, OhmSounds.spell("faisca"), t.k == 4 ? 1 : 0.9f, t.k == 4 ? 0.72f : 0.92f + t.k * 0.06f);
        List<LivingEntity> hit = new ArrayList<>();
        switch (t.k) {
            case 2 -> { for (int i = -1; i <= 1; i++) ray(sp, eye, yaw(d, i * TURN), 8, 0.5f, post * 0.5f, false, hit); }
            case 3 -> {
                Vec3 end = ray(sp, eye, d, Spells.SPARK_REACH, 0.85f, post, false, hit);
                LivingEntity from = hit.isEmpty() ? null : hit.get(0);
                after(sp, 2, () -> jump(sp, end, from, post));
            }
            case 4 -> {
                Vec3 end = Spells.wall(sp, eye, eye.add(d.scale(12)));
                SpellFx.send(sp.serverLevel(), eye, SpellFx.BEAM, SpellFx.next(), Spells.tip(sp, d), end, end, 0);
                sound(sp, eye, OhmSounds.spell("prisma_feixe"), 0.6f, 1.25f);
                for (LivingEntity e : Spells.along(sp, eye, end, 0.45)) { // a fila inteira; cada corpo tira um pouco da luz
                    strike(sp, e, eye, end, Spells.SPARK * Math.max(0.8f, 1.6f - 0.2f * hit.size()), post * 1.8f, d, 0.35, 1);
                    hit.add(e);
                }
                if (hit.isEmpty()) SpellFx.send(sp.serverLevel(), end, SpellFx.FADE, SpellFx.next(), end, 0);
                Aethr.beam(sp, end);
            }
            default -> Aethr.beam(sp, ray(sp, eye, d, Spells.SPARK_REACH, 0.9f, post, false, hit));
        }
        close(sp, hit, eye.add(d.scale(3)), bond);
    }

    /** Uma faísca reta até o primeiro corpo ou a primeira parede. Devolve onde ela acabou. */
    private static Vec3 ray(ServerPlayer sp, Vec3 eye, Vec3 d, double reach, float worth, float posture, boolean quiet, List<LivingEntity> hit) {
        Vec3 end = Spells.wall(sp, eye, eye.add(d.scale(reach)));
        List<LivingEntity> on = Spells.along(sp, eye, end, 0.3);
        LivingEntity e = on.isEmpty() ? null : on.get(0);
        if (e != null) end = eye.add(d.scale(Math.max(0.6, e.getBoundingBox().getCenter().subtract(eye).dot(d))));
        SpellFx.send(sp.serverLevel(), end, SpellFx.SPARK, SpellFx.next(), Spells.tip(sp, d), end, e == null ? 0 : 1);
        if (e == null) SpellFx.send(sp.serverLevel(), end, SpellFx.FADE, SpellFx.next(), end, 0);
        else { strike(sp, e, eye, end, Spells.SPARK * worth, posture, d, 0.12, 0.7); if (!hit.contains(e)) hit.add(e); }
        return end;
    }

    /** O ricochete: de onde a faísca parou para o inimigo mais perto dali que ainda não a levou. */
    private static void jump(ServerPlayer sp, Vec3 from, LivingEntity not, float posture) {
        LivingEntity e = Spells.near(sp, from, JUMP).stream().filter(x -> x != not && x.isAlive() && Spells.clear(sp, from, x)).min(java.util.Comparator.comparingDouble(x -> x.distanceToSqr(from))).orElse(null);
        if (e == null) return;
        Vec3 to = e.getBoundingBox().getCenter(), d = to.subtract(from);
        if (d.lengthSqr() < 1e-4) return;
        SpellFx.send(sp.serverLevel(), to, SpellFx.SPARK, SpellFx.next(), from, to, 1);
        strike(sp, e, from, to, Spells.SPARK * 0.85f, posture, d.normalize(), 0.12, 0.9);
    }

    /** O contato do vidro, com o som e o estilhaço de sempre. */
    private static void strike(ServerPlayer sp, LivingEntity e, Vec3 a, Vec3 b, float damage, float posture, Vec3 d, double push, double size) {
        Vec3 on = Spells.touch(e, a, b);
        if (!Manifest.waits(sp)) {
            sound(sp, on, OhmSounds.spell("faisca_contato"), 1, size >= 1 ? 0.8f : 1.05f);
            Spells.glass(sp.serverLevel(), e, on, size);
        }
        Spells.wound(sp, e, damage, posture, d, push);
    }

    // ------------------------------------------------------------------ Grimório
    private static void book(ServerPlayer sp, Turn t) {
        Vec3 d = Spells.dir(sp), from = sp.getEyePosition().add(d.scale(0.5)).add(0, -0.25, 0), r = Spells.right(d);
        int bond = Bond.charge(sp);
        double reach = Spells.PAGE_REACH - 0.5;
        sound(sp, from, OhmSounds.spell("folha"), 0.9f, t.k == 4 ? 0.82f : 0.94f + t.k * 0.06f);
        switch (t.k) {
            case 3 -> { for (int i = -1; i <= 1; i += 2) leaf(sp, t, from, d, r.scale(1.5 * i), reach, 7, 0.65f, false, bond, null); } // saem abertas e se cruzam no fim: quem está longe leva as duas
            case 4 -> leaf(sp, t, from, d, r.scale(-1.2), reach, 8, 0.85f, true, bond, end -> after(sp, 1, () -> {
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
                    boolean in = Spells.wound(own, e, Spells.PAGE * worth, t.arm.posture() * worth, d, 0.12);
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
        switch (t.k) {
            case 2 -> toll(sp, t, c, h, 4.2, 0.1, 0.9f, 1.52f, 0.15, bond, rang);
            case 3 -> toll(sp, t, c, h, 3.4, -1, 0.9f, 1.3f, 0.4, bond, rang);
            case 4 -> { // cada dobre nasce onde o outro acabou; ninguém leva dois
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
            if (gap > reach || Math.abs(e.getY() - at.y) > 2.5 || cone > -1 && gap > 0.5 && to.normalize().dot(h) < cone || !sp.hasLineOfSight(e) || !rang.add(e.getId())) continue;
            boolean in = Spells.wound(sp, e, Spells.BELL * worth, t.arm.posture() * worth, cone <= -1 && to.lengthSqr() > 1e-4 ? to.normalize() : h, push);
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
