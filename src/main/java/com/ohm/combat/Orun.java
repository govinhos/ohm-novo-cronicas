package com.ohm.combat;

import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Power;
import com.ohm.progress.Family;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Orun, calor e seiva (0.10.5). Nada nasce do nada: a Brasa Emprestada recolhe o calor de uma fonte à vista (ou do atrito de um golpe
 * recente, ou do próprio corpo, com confirmação), a Seiva Urgente bebe a água próxima e a Frente de Vapor cruza as duas marcas. A
 * água não se gasta e o mapa não pega fogo.
 */
final class Orun implements Manifest.Kit {
    static final int REACH = 9;
    static final int MARK = 120;
    private static final int FRICTION = 80, CONFIRM = 50, GAP = 9;
    private static final float VITAL = 4;
    private static final double DEEP = 7, WIDE = 3;

    /** Calor (0) e umidade (1) em cada criatura: até que tick. */
    private static final Map<LivingEntity, int[]> marks = new WeakHashMap<>();

    /** Fontes que as técnicas deixam no chão: calor (0) ou água (1), de quem, onde, até quando. Valem para o grupo. */
    record Spot(java.util.UUID owner, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim, Vec3 at, int what, int until) {}
    private static final java.util.List<Spot> spots = new java.util.ArrayList<>();
    static void spot(ServerPlayer sp, Vec3 at, int what, int ticks) { if (spots.size() < 40) spots.add(new Spot(sp.getUUID(), sp.level().dimension(), at, what, Manifest.now(sp) + ticks)); }
    static void unspot(ServerPlayer sp, int what) { spots.removeIf(p -> p.what == what && p.owner.equals(sp.getUUID())); }
    static Vec3 spotted(ServerPlayer sp, Vec3 from, int what, double r) {
        int n = Manifest.now(sp);
        spots.removeIf(p -> p.until < n);
        for (Spot p : spots) if (p.what == what && p.dim == sp.level().dimension() && p.at.distanceTo(from) <= r) return p.at;
        return null;
    }

    static void clean(ServerPlayer sp) {
        if (sp == null) { marks.clear(); spots.clear(); return; }
        spots.removeIf(p -> p.owner.equals(sp.getUUID()));
        for (LivingEntity e : Spells.near(sp, sp.position(), 32)) marks.remove(e);
    }

    static int[] on(LivingEntity e) { return marks.computeIfAbsent(e, k -> new int[2]); }
    /** Marca de poder, ou o próprio lugar: quem pisa no canal ou no barro está molhado, quem queima está quente. */
    static boolean has(LivingEntity e, int what, int now) {
        int[] m = marks.get(e);
        return m != null && m[what] >= now || (what == 0 ? e.isOnFire() : e.isInWaterOrRain() || e.getBlockStateOn().is(Blocks.MUD));
    }

    @Override public int shape(State s, int n) { return s.open(0, n) ? 4 : 0; }

    // ------------------------------------------------------------------ fontes
    /** Fonte de verdade, e não enfeite: o que o jogo trata como fogo aceso, lava ou água. Lanterna e vela não servem. */
    private static boolean hot(BlockState b) {
        return b.is(BlockTags.FIRE) || b.getFluidState().is(FluidTags.LAVA) || b.is(Blocks.MAGMA_BLOCK)
                || (b.is(BlockTags.CAMPFIRES) || b.is(Blocks.FURNACE) || b.is(Blocks.BLAST_FURNACE) || b.is(Blocks.SMOKER)) && b.getValue(BlockStateProperties.LIT);
    }

    static Vec3 source(ServerPlayer sp, int what, int r) {
        Vec3 left = spotted(sp, sp.position(), what, r);
        if (left != null) return left;
        BlockPos at = sp.blockPosition();
        Vec3 best = null;
        double far = r * r + 1;
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-r, -3, -r), at.offset(r, 4, r))) {
            double d = p.distSqr(at);
            if (d >= far) continue;
            BlockState b = sp.level().getBlockState(p);
            if (b.isAir() || !(what == 0 ? hot(b) : b.getFluidState().is(FluidTags.WATER))) continue;
            far = d;
            best = Vec3.atCenterOf(p).add(0, 0.4, 0);
        }
        return best;
    }

    // ------------------------------------------------------------------ teclas
    @Override public boolean again(ServerPlayer sp, State s, int k, int side) { return s.open(k, Manifest.now(sp)); } // uma ordem só: de novo não cobra

    @Override public String refuse(ServerPlayer sp, State s, int k) {
        int n = Manifest.now(sp);
        if (k == 0) {
            if (source(sp, 0, REACH) != null || n - s.friction <= FRICTION || s.confirm >= n) return s.confirm >= n && sp.getHealth() <= VITAL + 2 ? "ohm.dica.orun.sem_vida" : null;
            s.confirm = n + CONFIRM; // sem fonte: o corpo paga, e só no segundo toque
            return "ohm.dica.orun.vital";
        }
        if (k == 1) return null; // sem água, a semente do cinto brota com menos alcance
        return lacking(sp, s, n);
    }

    static String lacking(ServerPlayer sp, State s, int n) {
        boolean heat = heat(sp, s, n), wet = water(sp, n);
        return heat && wet ? null : heat ? "ohm.dica.orun.falta_agua" : wet ? "ohm.dica.orun.falta_calor" : "ohm.dica.orun.falta_tudo";
    }

    /** Há calor de onde tirar: arma acesa, atrito recente, fonte, brasa no chão ou alvo quente. */
    static boolean heat(ServerPlayer sp, State s, int n) { return s.open(0, n) || n - s.friction <= FRICTION || source(sp, 0, REACH) != null || near(sp, 0, n); }
    static boolean water(ServerPlayer sp, int n) { return source(sp, 1, REACH) != null || near(sp, 1, n); }

    private static boolean near(ServerPlayer sp, int what, int n) {
        for (LivingEntity e : Spells.near(sp, sp.position(), REACH)) if (has(e, what, n)) return true;
        return false;
    }

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        int n = Manifest.now(sp);
        Vec3 chest = sp.position().add(0, 1.1, 0);
        switch (k) {
            case 0 -> {
                Vec3 from = source(sp, 0, REACH);
                if (from == null && n - s.friction > FRICTION) { // calor vital: visível, e nunca mata
                    sp.setHealth(Math.max(2, sp.getHealth() - VITAL));
                    sp.serverLevel().sendParticles(ParticleTypes.DAMAGE_INDICATOR, chest.x, chest.y, chest.z, 6, 0.2, 0.3, 0.2, 0.1);
                    from = chest;
                }
                s.confirm = -1;
                if (from != null) WeaponFx.send(sp.serverLevel(), chest, WeaponFx.THREAD, s.arm, 0, Power.ORUN.ordinal(), from, chest, 22);
                Manifest.body(sp, Power.ORUN, 0, Powers.window(Power.ORUN, 0), 0);
                Manifest.sound(sp, "orun_acende", 0.9f, 1f);
            }
            case 1 -> {
                Vec3 from = source(sp, 1, REACH);
                s.wet = from != null;
                double scale = s.wet ? 1 : 0.65;
                Vec3 to = Powers.Grip.of(s.arm.family()).far() ? aim(sp, s.wet ? 20 : 10) : sp.position();
                if (from != null) WeaponFx.send(sp.serverLevel(), to, WeaponFx.THREAD, s.arm, 1, Power.ORUN.ordinal(), from.add(0, -0.3, 0), to.add(0, 0.1, 0), 26);
                Forms.run(sp, Power.ORUN, 1, to, scale);
                Manifest.sound(sp, "orun_raiz", 0.8f, s.wet ? 1f : 1.25f);
            }
            default -> {
                s.frontDir = Forms.flat(Spells.dir(sp));
                s.front = sp.position().add(s.frontDir.scale(2));
                WeaponFx.mark(sp.serverLevel(), s.front, WeaponFx.FRONT, s.arm, 0, FRONT - sp.getId(), s.front, s.frontDir, WIDE, Powers.window(Power.ORUN, 2));
                Manifest.sound(sp, s.front, "orun_vapor", 1f, 0.85f);
            }
        }
    }
    private static final int FRONT = -330_000_000;

    /** O chão sob a mira. */
    static Vec3 aim(ServerPlayer sp, double far) {
        Vec3 eye = sp.getEyePosition(), d = Spells.dir(sp), end = Spells.wall(sp, eye, eye.add(d.scale(far)));
        var seen = Spells.along(sp, eye, end, 0.4);
        return seen.isEmpty() ? Forms.ground(sp, end.subtract(d.scale(0.2))) : seen.get(0).position();
    }

    // ------------------------------------------------------------------ marcas e reações
    @Override public void contact(ServerPlayer sp, State s, Vec3 at, LivingEntity e) {
        int n = Manifest.now(sp);
        if (e != null) s.friction = n;
        if (s.open(0, n)) {
            Manifest.close(sp, s, 0);
            if (e != null) on(e)[0] = n + MARK;
            Forms.run(sp, Power.ORUN, 0, at, 1);
            Manifest.react(sp, s);
            Manifest.sync(sp);
        } else if (e != null && s.open(2, n) && inside(s, e)) on(e)[0] = Math.max(on(e)[0], n + 20); // dentro da frente, o golpe é o calor
        if (e != null && s.open(2, n)) react(sp, s, e, n);
    }

    @Override public void marked(ServerPlayer sp, State s, int k, LivingEntity e) {
        int n = Manifest.now(sp);
        if (k == 0) on(e)[0] = n + MARK;
        if (k == 1 && s.wet) on(e)[1] = n + MARK;
        if (k == 0) Pact.act(sp, Pact.EMBER, e);
        if (k == 1) Pact.act(sp, Pact.ROOT, e);
        if (k == 2) Pact.act(sp, Pact.STEAM, e);
    }

    /** As duas marcas juntas viram um pulso, e se gastam. */
    private static void react(ServerPlayer sp, State s, LivingEntity e, int n) {
        if (n - s.pulsed < GAP || !has(e, 0, n) || !has(e, 1, n)) return;
        s.pulsed = n;
        marks.remove(e);
        Manifest.react(sp, s);
        Forms.run(sp, Power.ORUN, 2, e.position().add(0, 0.2, 0), 1);
    }

    private static boolean inside(State s, LivingEntity e) {
        if (s.front == null) return false;
        Vec3 to = e.position().subtract(s.front);
        double r = e.getBbWidth() / 2, along = to.dot(s.frontDir);
        return along > -1 - r && along < DEEP + r && Math.abs(to.dot(Spells.right(s.frontDir))) < WIDE + r && Math.abs(to.y) < 3;
    }

    @Override public void defended(ServerPlayer sp, State s, Strikes.Result r, LivingEntity foe) {
        if (r == Strikes.Result.PARRIED || r == Strikes.Result.BLOCKED) s.friction = Manifest.now(sp); // aço contra casca também aquece
    }

    /** O Foco da Lanterna protege quem fica atrás da frente. */
    @Override public float guard(ServerPlayer sp, State s, LivingEntity foe, boolean common) {
        if (!common || s.front == null || !s.open(2, Manifest.now(sp)) || s.arm.family() != Family.FOCO) return 1;
        return sp.position().subtract(s.front).dot(s.frontDir) < 1 ? 0.7f : 1;
    }

    @Override public void tick(ServerPlayer sp, State s, int n) {
        if (sp.tickCount % 20 == 0) for (int what = 0; what < 2; what++) { // o que serve de fonte acende; o resto é cenário
            Vec3 p = source(sp, what, REACH);
            if (p != null) WeaponFx.mark(sp.serverLevel(), p, WeaponFx.SOURCE, s.arm, 0, SOURCE - what * 5_000_000 - sp.getId(), what, p, 24);
        }
        if (!s.open(2, n) || s.front == null || n % 10 != 0) return;
        for (LivingEntity e : Spells.near(sp, s.front.add(s.frontDir.scale(DEEP / 2)), DEEP)) if (inside(s, e)) {
            on(e)[1] = Math.max(on(e)[1], n + 40);
            react(sp, s, e, n);
        }
        for (Iterator<Map.Entry<LivingEntity, int[]>> it = marks.entrySet().iterator(); it.hasNext(); ) { int[] m = it.next().getValue(); if (m[0] < n && m[1] < n) it.remove(); }
    }
    private static final int SOURCE = -340_000_000;

    @Override public void shut(ServerPlayer sp, State s, int k) {
        if (k == 0) Manifest.unbody(sp, 0);
        if (k == 2) { WeaponFx.end(sp.serverLevel(), sp.position(), FRONT - sp.getId()); s.front = null; }
    }
}
