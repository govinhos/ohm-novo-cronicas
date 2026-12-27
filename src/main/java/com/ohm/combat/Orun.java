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

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Orun, calor e seiva (0.10.5). Nada nasce do nada: a Brasa Emprestada recolhe o calor de uma fonte à vista (ou do atrito de um golpe
 * recente, ou do próprio corpo, com confirmação), a Seiva Urgente bebe a água próxima e a Frente de Vapor cruza as duas marcas. A
 * água não se gasta e o mapa não pega fogo.
 */
public final class Orun implements Manifest.Kit {
    static final int REACH = 9;
    static final int MARK = 120;
    private static final int FRICTION = 80, CONFIRM = 50, GAP = 9;
    private static final float VITAL = 4;
    private static final double DEEP = 7, WIDE = 3;

    /** Calor (0) e umidade (1) que cada autor pôs em cada criatura: até que tick. */
    private static final Map<LivingEntity, Map<java.util.UUID, int[]>> marks = new WeakHashMap<>();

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

    /** 0.10.26: há água de alguma técnica de Orun neste lugar? Vale para os chefes que ela esfria ou freia. */
    public static boolean wet(net.minecraft.world.level.Level lvl, Vec3 at, double r) {
        int n = lvl.getServer() == null ? 0 : lvl.getServer().getTickCount();
        for (Spot p : spots) if (p.what == 1 && p.until >= n && p.dim == lvl.dimension() && p.at.distanceTo(at) <= r) return true;
        return false;
    }

    static void clean(ServerPlayer sp) {
        if (sp == null) { marks.clear(); spots.clear(); return; }
        spots.removeIf(p -> p.owner.equals(sp.getUUID()));
        for (Map<java.util.UUID, int[]> m : marks.values()) m.remove(sp.getUUID()); // só o que é dele
    }

    /** Marca {@code e} com calor (0) ou água (1) deste jogador, por {@code ticks}. */
    static void mark(ServerPlayer sp, LivingEntity e, int what, int ticks) {
        int[] m = marks.computeIfAbsent(e, k -> new java.util.HashMap<>()).computeIfAbsent(sp.getUUID(), k -> new int[2]);
        m[what] = Math.max(m[what], Manifest.now(sp) + ticks);
    }
    /** Marca do jogador ou de alguém do grupo, ou o próprio lugar: quem pisa no canal ou no barro está molhado, quem queima está quente. */
    static boolean has(ServerPlayer sp, LivingEntity e, int what) {
        if (what == 0 ? e.isOnFire() : e.isInWaterOrRain() || e.getBlockStateOn().is(Blocks.MUD)) return true;
        Map<java.util.UUID, int[]> m = marks.get(e);
        if (m == null) return false;
        int n = Manifest.now(sp);
        for (var x : m.entrySet()) if (x.getValue()[what] >= n && ours(sp, x.getKey())) return true;
        return false;
    }
    private static boolean ours(ServerPlayer sp, java.util.UUID who) { return who.equals(sp.getUUID()) || Manifest.together(sp, sp.server.getPlayerList().getPlayer(who)); }
    /** A reação gasta as marcas de quem participou, e só elas. */
    private static void spend(ServerPlayer sp, LivingEntity e) { Map<java.util.UUID, int[]> m = marks.get(e); if (m != null) m.keySet().removeIf(u -> ours(sp, u)); }

    @Override public int shape(State s, int n) { return s.open(0, n) ? 4 : 0; }

    // ------------------------------------------------------------------ fontes
    /** Fonte de verdade, e não enfeite: o que o jogo trata como fogo aceso, lava ou água. Lanterna e vela não servem. */
    static boolean hot(BlockState b) {
        return b.is(BlockTags.FIRE) || b.getFluidState().is(FluidTags.LAVA) || b.is(Blocks.MAGMA_BLOCK)
                || (b.is(BlockTags.CAMPFIRES) || b.is(Blocks.FURNACE) || b.is(Blocks.BLAST_FURNACE) || b.is(Blocks.SMOKER)) && b.getValue(BlockStateProperties.LIT);
    }

    /** A fonte mais próxima que o jogador alcança com os olhos: parede fechada, porta e piso no caminho a escondem. */
    static Vec3 source(ServerPlayer sp, int what, int r) {
        Vec3 left = spotted(sp, sp.position(), what, r);
        if (left != null) return left;
        BlockPos at = sp.blockPosition();
        java.util.PriorityQueue<BlockPos> near = new java.util.PriorityQueue<>(java.util.Comparator.comparingDouble(p -> p.distSqr(at)));
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-r, -3, -r), at.offset(r, 4, r))) {
            if (p.distSqr(at) > r * r) continue;
            BlockState b = sp.level().getBlockState(p);
            if (!b.isAir() && (what == 0 ? hot(b) : b.getFluidState().is(FluidTags.WATER) && !sp.level().getFluidState(p.above()).is(FluidTags.WATER))) near.add(p.immutable());
        }
        for (int i = 0; i < 24 && !near.isEmpty(); i++) {
            BlockPos p = near.poll();
            if (reached(sp, p, what)) return Vec3.atCenterOf(p).add(0, 0.4, 0);
        }
        return null;
    }

    private static boolean reached(ServerPlayer sp, BlockPos p, int what) {
        Vec3 to = Vec3.atCenterOf(p).add(0, what == 1 ? 0.75 : 0.2, 0); // da água vale a lâmina, vista de cima
        var h = sp.level().clip(new net.minecraft.world.level.ClipContext(sp.getEyePosition(), to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, sp));
        return h.getType() == net.minecraft.world.phys.HitResult.Type.MISS || h.getBlockPos().equals(p);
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
        for (LivingEntity e : Spells.near(sp, sp.position(), REACH)) if (has(sp, e, what)) return true;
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
                Vec3 to = Powers.Grip.of(s.arm).far() ? aim(sp, s.wet ? 20 : 10) : sp.position();
                if (from != null) WeaponFx.send(sp.serverLevel(), to, WeaponFx.THREAD, s.arm, 1, Power.ORUN.ordinal(), from.add(0, -0.3, 0), to.add(0, 0.1, 0), 26);
                Forms.run(sp, Power.ORUN, 1, to, scale);
                Manifest.sound(sp, "orun_raiz", 0.8f, s.wet ? 1f : 1.25f);
            }
            default -> {
                s.frontDir = Forms.flat(Spells.dir(sp));
                s.front = sp.position().add(s.frontDir.scale(2));
                WeaponFx.mark(sp.serverLevel(), s.front, WeaponFx.FRONT, s.arm, 0, FRONT - sp.getId(), s.front, s.frontDir.scale(reach(sp, s.front, s.frontDir) / DEEP), WIDE, Powers.window(Power.ORUN, 2));
                Manifest.sound(sp, s.front, "orun_vapor", 1f, 0.85f);
            }
        }
    }
    private static final int FRONT = -330_000_000;
    /** Até onde a faixa anda antes de bater numa parede: é só até ali que ela aparece (o contato confere a mesma linha). */
    private static double reach(ServerPlayer sp, Vec3 from, Vec3 dir) {
        Vec3 a = from.add(0, 1, 0);
        var h = sp.level().clip(new net.minecraft.world.level.ClipContext(a, a.add(dir.scale(DEEP)), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, sp));
        return Math.max(0.5, h.getLocation().distanceTo(a));
    }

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
            if (e != null) mark(sp, e, 0, MARK);
            Forms.run(sp, Power.ORUN, 0, at, 1);
            Manifest.react(sp, s);
            Manifest.sync(sp);
        } else if (e != null && s.open(2, n) && inside(sp, s, e)) mark(sp, e, 0, 20); // dentro da frente, o golpe é o calor
        if (e != null && s.open(2, n) && inside(sp, s, e)) react(sp, s, e, n);
    }

    @Override public void marked(ServerPlayer sp, State s, int k, LivingEntity e) {
        int n = Manifest.now(sp);
        if (k == 0) mark(sp, e, 0, MARK);
        if (k == 1 && s.wet) mark(sp, e, 1, MARK);
        if (k == 0) Pact.act(sp, Pact.EMBER, e);
        if (k == 1) Pact.act(sp, Pact.ROOT, e);
        if (k == 2) Pact.act(sp, Pact.STEAM, e);
    }

    /** As duas marcas juntas viram um pulso, e se gastam. */
    private static void react(ServerPlayer sp, State s, LivingEntity e, int n) {
        if (n - s.pulsed < GAP || !has(sp, e, 0) || !has(sp, e, 1)) return;
        s.pulsed = n;
        spend(sp, e);
        Manifest.react(sp, s);
        Forms.run(sp, Power.ORUN, 2, e.position().add(0, 0.2, 0), 1);
    }

    /** Dentro da faixa e do mesmo lado das paredes que a frente. */
    private static boolean inside(ServerPlayer sp, State s, LivingEntity e) {
        if (s.front == null) return false;
        Vec3 to = e.position().subtract(s.front);
        double r = e.getBbWidth() / 2, along = to.dot(s.frontDir);
        return along > -1 - r && along < DEEP + r && Math.abs(to.dot(Spells.right(s.frontDir))) < WIDE + r && Math.abs(to.y) < 3 && Spells.clear(sp, s.front.add(0, 1, 0), e);
    }

    @Override public void defended(ServerPlayer sp, State s, Strikes.Result r, LivingEntity foe) {
        if (r == Strikes.Result.PARRIED || r == Strikes.Result.BLOCKED) s.friction = Manifest.now(sp); // aço contra casca também aquece
    }

    /** O Foco da Lanterna protege quem fica atrás da frente. */
    @Override public float guard(ServerPlayer sp, State s, LivingEntity foe, boolean common) {
        if (!common || s.front == null || s.arm == null || !s.open(2, Manifest.now(sp)) || s.arm.family() != Family.FOCO) return 1;
        Vec3 a = foe.position().subtract(s.front), b = sp.position().subtract(s.front);
        double from = a.dot(s.frontDir), here = b.dot(s.frontDir);
        if (here > 1 || from <= Math.max(0, here) || from > DEEP + 3) return 1; // o golpe precisa vir de lá para cá, atravessando a faixa
        Vec3 side = Spells.right(s.frontDir), mid = b.lerp(a, (Math.max(0, here) - here) / (from - here));
        return Math.abs(mid.dot(side)) < WIDE && Math.abs(mid.y) < 3 ? 0.7f : 1;
    }

    @Override public void tick(ServerPlayer sp, State s, int n) {
        if (sp.tickCount % 20 == 0) for (int what = 0; what < 2; what++) { // o que serve de fonte acende; o resto é cenário
            Vec3 p = source(sp, what, REACH);
            if (p != null) WeaponFx.mark(sp.serverLevel(), p, WeaponFx.SOURCE, s.arm, 0, SOURCE - what * 5_000_000 - sp.getId(), what, p, 24);
        }
        if (!s.open(2, n) || s.front == null || n % 10 != 0) return;
        for (LivingEntity e : Spells.near(sp, s.front.add(s.frontDir.scale(DEEP / 2)), DEEP)) if (inside(sp, s, e)) {
            mark(sp, e, 1, 40);
            react(sp, s, e, n);
        }
        if (n % 40 == 0) marks.values().removeIf(m -> { m.values().removeIf(v -> v[0] < n && v[1] < n); return m.isEmpty(); });
    }
    private static final int SOURCE = -340_000_000;

    @Override public void shut(ServerPlayer sp, State s, int k) {
        if (k == 0) Manifest.unbody(sp, 0);
        if (k == 2) { WeaponFx.end(sp.serverLevel(), sp.position(), FRONT - sp.getId()); s.front = null; }
    }
}
