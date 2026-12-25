package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Power;
import com.ohm.progress.Family;
import com.ohm.yard.Yard;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Aethr, espaço e massa (0.10.4; refeito na 0.10.5). O primeiro toque prepara e cobra; o segundo age sem cobrar de novo. Desvio de
 * Eixo dobra o caminho do próximo ataque, Peso Suspenso tira a massa do corpo e a devolve no golpe, Ponto de Retorno reabre o lugar
 * marcado. O golpe que cada um solta depende da arma ({@link Powers}).
 */
final class Aethr implements Manifest.Kit {
    /** Quanto a massa devolvida espera pelo golpe. */
    static final int HEAVY = 80;
    private static final int CURVE = 5;
    private static final double FAR = 14;
    private static final int AXIS_MARK = -300_000_000, WEIGHT_MARK = -310_000_000, ANCHOR_MARK = -320_000_000;
    private static final ResourceLocation LIGHT = OhmMod.id("aethr_leve");

    private static int now(ServerPlayer sp) { return Manifest.now(sp); }

    @Override public int shape(State s, int n) { return s.heavy >= n ? 3 : s.open(1, n) ? 2 : s.open(0, n) || s.curve > 0 ? 1 : 0; }

    @Override public boolean again(ServerPlayer sp, State s, int k, int side) {
        int n = now(sp);
        if (k == 0) {
            if (Bow.bend(sp)) return true;
            if (!s.open(0, n)) return false;
            if (!Bow.knee(sp)) { s.side = side == 1 ? -1 : side == 2 ? 1 : -s.side; mark(sp, s, 0); }
            return true;
        }
        if (!s.open(k, n)) return false;
        if (k == 1) { weigh(sp, s); Sample.slam(sp); } else back(sp, s);
        return true;
    }

    @Override public String refuse(ServerPlayer sp, State s, int k) { return k == 2 && (!sp.onGround() || sp.isInWater()) ? "ohm.dica.aethr.chao" : null; }

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        switch (k) {
            case 0 -> { s.side = side == 1 ? -1 : 1; Manifest.sound(sp, "aethr_eixo", 0.6f, 1.3f); }
            case 1 -> {
                s.heavy = -1;
                part(sp, Attributes.MOVEMENT_SPEED, 0.2);
                part(sp, Attributes.GRAVITY, -0.4);
                Manifest.sound(sp, "aethr_peso", 0.5f, 1.6f);
                for (LivingEntity e : Spells.near(sp, sp.position(), 3.5)) if (!Spells.heavy(e)) { e.setDeltaMovement(e.getDeltaMovement().add(0, 0.34, 0)); e.hurtMarked = true; } // o chão em volta perde o peso junto
            }
            default -> { s.anchor = sp.position(); Manifest.sound(sp, "aethr_ancora", 0.9f, 1f); }
        }
        mark(sp, s, k);
    }

    private static void mark(ServerPlayer sp, State s, int k) {
        ServerLevel l = sp.serverLevel();
        int left = Math.max(1, s.until[k] - now(sp));
        switch (k) {
            case 0 -> WeaponFx.mark(l, sp.position(), WeaponFx.AXIS, s.arm, s.side, AXIS_MARK - sp.getId(), sp.getId(), 0, sp.position().add(0, 1.1, 0), left);
            case 1 -> WeaponFx.mark(l, sp.position(), WeaponFx.WEIGHT, s.arm, 0, WEIGHT_MARK - sp.getId(), sp.getId(), 0, left);
            default -> WeaponFx.mark(l, s.anchor, WeaponFx.ANCHOR, s.arm, 0, ANCHOR_MARK - sp.getId(), sp.getId(), s.anchor, left);
        }
    }

    // ------------------------------------------------------------------ 1 · Desvio de Eixo
    /** A flecha que sai agora leva o eixo? Gasta o preparo. */
    static boolean axis(ServerPlayer sp) {
        State s = Manifest.of(sp);
        if (s == null || s.power != Power.AETHR || !s.open(0, now(sp))) return false;
        Manifest.close(sp, s, 0);
        Manifest.sync(sp);
        return true;
    }

    /** O caminho dobrou em {@code at}: losango no vértice e o estalo de vidro. */
    static void bent(ServerPlayer sp, Vec3 at) {
        WeaponFx.send(sp.serverLevel(), at, WeaponFx.AXIS, Arms.of(sp.getMainHandItem()), 0, sp.getId(), 1, at, 14);
        Manifest.sound(sp, at, "aethr_eixo", 0.9f, 1f);
        Manifest.sync(sp);
    }

    /** Começou um golpe básico: o primeiro passo sai para o lado escolhido e volta à linha, e o golpe chega por outro caminho. */
    @Override public void swung(ServerPlayer sp, State s) {
        if (s.heavy >= now(sp)) { Arms.Profile arm = Arms.of(sp.getMainHandItem()); s.massAt = now(sp) + (arm != null && arm.great() ? 16 : 12); }
        if (!s.open(0, now(sp))) return;
        Manifest.close(sp, s, 0);
        s.curve = CURVE;
        s.ahead = Vec3.directionFromRotation(0, sp.getYRot());
        bent(sp, sp.position().add(0, 0.9, 0));
        Forms.run(sp, Power.AETHR, 0, sp.position(), 1);
        Manifest.react(sp, s);
    }

    private static void curve(ServerPlayer sp, State s) {
        double a = Math.toRadians(70.0 * s.curve / CURVE); // começa quase de lado e fecha na frente
        Vec3 way = s.ahead.scale(Math.cos(a)).add(Spells.right(s.ahead).scale(Math.sin(a) * s.side));
        s.curve--;
        double free = Bow.room(sp, way, 0.75);
        if (free < 0.25) { s.curve = 0; return; }
        sp.setDeltaMovement(way.x * 0.34, sp.getDeltaMovement().y, way.z * 0.34);
        sp.hurtMarked = true;
    }

    // ------------------------------------------------------------------ 2 · Peso Suspenso
    private static void weigh(ServerPlayer sp, State s) {
        s.until[1] = -1;
        lighten(sp);
        s.heavy = now(sp) + HEAVY;
        WeaponFx.mark(sp.serverLevel(), sp.position(), WeaponFx.WEIGHT, s.arm, 0, WEIGHT_MARK - sp.getId(), sp.getId(), 0, HEAVY); // as pedras esperam no alto; caem no contato
    }

    /** A massa cai agora? Gasta o que estava devolvido e mostra a queda. Verdadeiro se havia. */
    static boolean fall(ServerPlayer sp) {
        State s = Manifest.of(sp);
        if (s == null || s.heavy < now(sp)) return false;
        s.heavy = s.massAt = -1;
        WeaponFx.mark(sp.serverLevel(), sp.position(), WeaponFx.WEIGHT, s.arm, 0, WEIGHT_MARK - sp.getId(), sp.getId(), 1, 14);
        Manifest.sound(sp, "aethr_peso", 1f, 1f); // o grave que sumiu na leveza volta aqui
        Manifest.sync(sp);
        return true;
    }

    /** Amostra (0.10.11): a massa cai no chão à frente com o corpo inteiro, mesmo sem ninguém embaixo. Se já caiu em alguém, nada muda. */
    static void slam(ServerPlayer sp) {
        State s = Manifest.of(sp);
        if (s == null || s.power != Power.AETHR || !fall(sp)) return;
        Forms.run(sp, Power.AETHR, 1, Forms.ground(sp, sp.position().add(Forms.flat(Spells.dir(sp)).scale(1.4))), 1);
        Manifest.react(sp, s);
    }

    /** O golpe passou no vazio: a massa volta para o próprio corpo, que é puxado ao chão. Ninguém se fere e o preparo se perde. */
    private static void missed(ServerPlayer sp, State s, int n) {
        s.massAt = -1;
        if (s.heavy < n) return;
        s.heavy = -1;
        WeaponFx.end(sp.serverLevel(), sp.position(), WEIGHT_MARK - sp.getId());
        sp.setDeltaMovement(sp.getDeltaMovement().x * 0.2, Math.min(sp.getDeltaMovement().y, -0.9), sp.getDeltaMovement().z * 0.2);
        sp.hurtMarked = true;
        Bow.slowFor(sp, 14);
        Manifest.sound(sp, "aethr_peso", 0.6f, 0.7f);
        Manifest.sync(sp);
    }

    @Override public void marked(ServerPlayer sp, State s, int k, LivingEntity e) { if (k == 0) Pact.act(sp, Pact.AXIS, e); }

    /** A flecha que levou o eixo ou a massa chegou. */
    static void landed(ServerPlayer sp, Vec3 at, boolean axis, boolean heavy) {
        State s = Manifest.of(sp);
        if (s == null || s.power != Power.AETHR) return;
        if (axis) { Forms.run(sp, Power.AETHR, 0, at, 1); Manifest.react(sp, s); }
        if (heavy) { Forms.run(sp, Power.AETHR, 1, at, 1); for (LivingEntity e : Spells.near(sp, at, 1)) { Pact.act(sp, Pact.WEIGHT, e); break; } Manifest.react(sp, s); }
    }

    @Override public void contact(ServerPlayer sp, State s, Vec3 at, LivingEntity e) {
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (Bow.wields(arm) || arm == null) return; // a flecha avisa por conta própria (landed)
        if (Spells.wields(arm) && s.open(0, now(sp))) {
            Manifest.close(sp, s, 0);
            bent(sp, at);
            Forms.run(sp, Power.AETHR, 0, at, 1);
            Manifest.react(sp, s);
        }
        if (e == null || !fall(sp)) return; // a massa só cai em alguém
        if (arm.family() == Family.MARTELO || arm.family() == Family.MONTANTE) Bow.slowFor(sp, 14); // a volta do corpo paga a concentração
        Forms.run(sp, Power.AETHR, 1, e.position(), 1);
        Pact.act(sp, Pact.WEIGHT, e);
        Manifest.react(sp, s);
    }

    private static void part(ServerPlayer sp, net.minecraft.core.Holder<Attribute> at, double by) {
        var a = sp.getAttribute(at);
        if (a == null) return;
        if (by == 0) a.removeModifier(LIGHT);
        else a.addOrUpdateTransientModifier(new AttributeModifier(LIGHT, by, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    private static void lighten(ServerPlayer sp) { part(sp, Attributes.MOVEMENT_SPEED, 0); part(sp, Attributes.GRAVITY, 0); }

    // ------------------------------------------------------------------ 3 · Ponto de Retorno
    /** O último feixe do cajado, para o retorno reconduzir. */
    static void beam(ServerPlayer sp, Vec3 end) {
        State s = Manifest.of(sp);
        if (s != null) { s.beam = end; s.beamAt = now(sp); }
    }

    private static void back(ServerPlayer sp, State s) {
        Vec3 from = sp.position(), to = s.anchor;
        ServerLevel l = sp.serverLevel();
        Vec3 broken = from.distanceTo(to) > FAR ? from : rupture(sp, from, to);
        if (broken == null && !stands(sp, to)) broken = to;
        if (broken != null) { // a âncora continua até o fim do tempo: basta liberar a rota
            Journey.say(sp, 1, "", "ohm.dica.aethr.rompido");
            WeaponFx.send(l, broken, WeaponFx.AXIS, s.arm, 0, sp.getId(), 1, broken.add(0, 1, 0), 12);
            Manifest.sound(sp, broken, "aethr_eixo", 0.7f, 0.7f);
            return;
        }
        Manifest.close(sp, s, 2);
        Vec3 waist = new Vec3(0, 0.95, 0), a = from.add(waist), b = to.add(waist);
        Bow.cancel(sp);
        sp.teleportTo(to.x, to.y, to.z);
        sp.fallDistance = 0;
        WeaponFx.send(l, b, WeaponFx.RETURN, s.arm, 0, a, b);
        Manifest.sound(sp, "aethr_retorno", 1f, 1f);
        if (s.arm.art() == Arms.Art.PRISMA && s.beam != null && now(sp) - s.beamAt <= 200) Spells.again(sp, s.beam);
        if (!Powers.Grip.of(s.arm.family()).far()) {
            Vec3 way = b.subtract(a);
            for (LivingEntity e : Spells.along(sp, a, b, 0.5)) Spells.wound(sp, e, 5f, 12f, way, 0.1);
        }
        Forms.run(sp, Power.AETHR, 2, from, 1);
        Manifest.react(sp, s);
    }

    /**
     * Onde o fio se parte entre os dois pontos (parede ou vão), ou null se a rota está livre. O caminho aceita degrau e beirada
     * baixa, porque o corpo só passa; o lugar da chegada tem a própria regra ({@link #stands}).
     */
    static Vec3 rupture(ServerPlayer sp, Vec3 a, Vec3 b) {
        int n = Math.max(1, (int) Math.ceil(a.distanceTo(b) / 0.35));
        for (int i = 1; i < n; i++) {
            Vec3 p = a.lerp(b, i / (double) n), off = p.subtract(a);
            var box = sp.getBoundingBox().move(off).deflate(0.05);
            boolean free = sp.level().noCollision(sp, box) || sp.level().noCollision(sp, box.move(0, 0.6, 0)); // um degrau não parte o fio
            if (!free || Spells.wall(sp, p.add(0, 0.8, 0), p.add(0, -2.4, 0)).y <= p.y - 2.39) return p;
        }
        return null;
    }

    /** Na chegada: piso firme logo sob os pés, espaço para o corpo inteiro, dentro da sala e fora d'água. */
    static boolean stands(ServerPlayer sp, Vec3 to) {
        var box = sp.getBoundingBox().move(to.subtract(sp.position())).deflate(0.02);
        return Yard.within(sp, to, 0.3) && !burns(sp, to) && sp.level().noCollision(sp, box.move(0, 0.03, 0)) && !sp.level().containsAnyLiquid(box)
                && !sp.level().noCollision(sp, box.inflate(-0.1, 0, -0.1).move(0, -0.25, 0)); // desceu um palmo e encostou: há chão
    }

    /** Voltar para cima de fogo, magma, fogueira acesa, cacto ou espinho seria uma armadilha: a âncora espera. */
    private static boolean burns(ServerPlayer sp, Vec3 to) {
        for (double y : new double[] {0.1, -0.2}) {
            var b = sp.level().getBlockState(net.minecraft.core.BlockPos.containing(to.x, to.y + y, to.z));
            if (b.is(net.minecraft.tags.BlockTags.FIRE) || b.is(Blocks.MAGMA_BLOCK) || b.is(net.minecraft.tags.BlockTags.CAMPFIRES) && b.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)
                    || b.is(Blocks.CACTUS) || b.is(Blocks.SWEET_BERRY_BUSH) || b.is(Blocks.POWDER_SNOW)) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ andamento
    @Override public void tick(ServerPlayer sp, State s, int n) {
        if (s.curve > 0) curve(sp, s);
        if (Bow.active(sp) && s.open(0, n)) s.until[0] = Math.max(s.until[0], n + 4); // a corda puxada segura o preparo
        if (s.massAt >= 0 && n >= s.massAt) missed(sp, s, n);
        if (s.heavy == n - 1) { s.heavy = -1; WeaponFx.end(sp.serverLevel(), sp.position(), WEIGHT_MARK - sp.getId()); Manifest.sync(sp); }
    }

    @Override public void shut(ServerPlayer sp, State s, int k) {
        if (k == 1) lighten(sp);
        WeaponFx.end(sp.serverLevel(), sp.position(), (k == 0 ? AXIS_MARK : k == 1 ? WEIGHT_MARK : ANCHOR_MARK) - sp.getId());
    }
}
