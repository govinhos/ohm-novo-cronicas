package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Power;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/**
 * Nhar, o corpo que se adapta (0.10.5). Tendão de Caça estica a próxima ação e cobra caro o erro; Memória da Pele guarda o último
 * impacto comum e responde se ele se repetir; Muda de Combate escolhe Predador no primeiro ataque ou Carapaça na primeira defesa, e
 * a escolha não volta atrás. Golpe azul e vermelho continuam pedindo aparo e esquiva.
 */
final class Nhar implements Manifest.Kit {
    static final int PREDATOR = 1, SHELL = 2;
    /** Muda de Combate (2) ou Forma Ancestral: o corpo está transformado. */
    static boolean shifted(State s, int n) { return s.open(2, n) || s.open(Powers.CROWN + 2, n); }
    private static int left(State s, int n) { return Math.max(1, Math.max(s.until[2], s.until[Powers.CROWN + 2]) - n); }
    private static final int GAP = 8;
    /** Cada habilidade mexe no passo com o próprio modificador: encerrar uma não solta a outra. */
    private static ResourceLocation pace(int k) { return OhmMod.id("nhar_passo_" + k); }

    @Override public int shape(State s, int n) { return shifted(s, n) && s.form == PREDATOR ? 6 : s.open(0, n) ? 5 : 0; }

    @Override public boolean again(ServerPlayer sp, State s, int k, int side) { return s.open(k, Manifest.now(sp)); }

    @Override public void marked(ServerPlayer sp, State s, int k, LivingEntity e) { if (k == 0) Pact.act(sp, Pact.CLAW, e); }

    @Override public String refuse(ServerPlayer sp, State s, int k) { return k == 2 && s.open(Powers.CROWN + 2, Manifest.now(sp)) ? "ohm.dica.nhar.ancestral" : k == 1 && s.memory == null ? "ohm.dica.nhar.sem_memoria" : null; }

    @Override public void start(ServerPlayer sp, State s, int k, int side) {
        int life = Powers.window(Power.NHAR, k);
        switch (k) {
            case 0 -> {
                Manifest.body(sp, Power.NHAR, 1, life, 0);
                if (Spells.wields(s.arm)) step(sp, 0, 0.25); // conjurando, o tendão solta o passo
                Manifest.sound(sp, "nhar_fibra", 0.9f, 1f);
            }
            case 1 -> {
                s.armed = s.memory; // a placa cresce para este golpe; outro que venha antes não a troca
                Manifest.body(sp, Power.NHAR, 2, life, s.left ? -1 : 1);
                step(sp, 1, -0.15);
                Manifest.sound(sp, "nhar_placa", 0.8f, 1.1f);
            }
            default -> {
                s.form = 0;
                Manifest.body(sp, Power.NHAR, 3, life, 0);
                Manifest.sound(sp, "nhar_muda", 1f, 1f);
            }
        }
    }

    static void step(ServerPlayer sp, int k, double by) {
        var a = sp.getAttribute(Attributes.MOVEMENT_SPEED);
        if (a == null) return;
        if (by == 0) a.removeModifier(pace(k));
        else a.addOrUpdateTransientModifier(new AttributeModifier(pace(k), by, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    static void become(ServerPlayer sp, State s, int form) {
        s.form = form;
        Manifest.body(sp, Power.NHAR, 3, left(s, Manifest.now(sp)), form);
        Manifest.sound(sp, form == PREDATOR ? "nhar_garra" : "nhar_placa", 1f, 0.8f);
        Manifest.sync(sp);
    }

    // ------------------------------------------------------------------ ataque
    @Override public void swung(ServerPlayer sp, State s) {
        int n = Manifest.now(sp);
        if (shifted(s, n) && s.form == 0) become(sp, s, PREDATOR);
        if (!s.open(0, n)) return;
        Manifest.close(sp, s, 0);
        s.claw = Forms.run(sp, Power.NHAR, 0, sp.position(), 1);
        s.checkAt = n + 14;
        Manifest.react(sp, s);
        Manifest.sync(sp);
    }

    @Override public void contact(ServerPlayer sp, State s, Vec3 at, LivingEntity e) {
        int n = Manifest.now(sp);
        if (s.open(0, n) && Powers.Grip.of(s.arm.family()).far()) { // arco e catalisador: a garra nasce onde o tiro chega
            Manifest.close(sp, s, 0);
            if (e == null) Bow.slowFor(sp, 14);
            else { Forms.run(sp, Power.NHAR, 0, at, 1); Manifest.react(sp, s); }
            Manifest.sync(sp);
        }
        if (e == null || !shifted(s, n)) return;
        if (s.form == 0) become(sp, s, PREDATOR);
        if (s.form != PREDATOR || n - s.bitten < GAP) return;
        s.bitten = n;
        Manifest.react(sp, s);
        Forms.run(sp, Power.NHAR, 2, e.position(), 1);
        Pact.act(sp, Pact.HUNTER, e);
        if (Powers.Grip.of(s.arm.family()).far()) return;
        Vec3 way = Forms.flat(e.position().subtract(sp.position())); // o passo curto de quem persegue
        double gap = Math.min(0.9, sp.distanceTo(e) - e.getBbWidth() / 2 - 1), far = gap < 0.25 ? 0 : Bow.room(sp, way, gap);
        if (far < 0.25) return;
        sp.setDeltaMovement(way.x * far * 0.4, sp.getDeltaMovement().y, way.z * far * 0.4);
        sp.hurtMarked = true;
    }

    // ------------------------------------------------------------------ defesa
    /** Tudo livre: a pele já conhece qualquer golpe. */
    static final String ANY = "*";
    /** Espécie e número do golpe em curso. Quem não diz qual golpe é não ensina nada à pele: nunca se anula por espécie. */
    static String kind(LivingEntity e) {
        int blow = e instanceof com.ohm.creature.Studied t ? t.showing() : 0;
        return blow == 0 ? null : BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()) + "#" + blow;
    }

    private static void remember(ServerPlayer sp, State s, LivingEntity foe) {
        String now = kind(foe);
        if (now == null || s.open(1, Manifest.now(sp))) return;
        boolean news = s.memory == null;
        s.memory = now;
        s.left = Spells.right(sp.getLookAngle()).dot(foe.position().subtract(sp.position())) < 0;
        if (news) Manifest.sync(sp);
    }

    @Override public void defended(ServerPlayer sp, State s, Strikes.Result r, LivingEntity foe) {
        boolean right = r == Strikes.Result.PARRIED || r == Strikes.Result.BLOCKED;
        if (right && Spells.common(sp)) remember(sp, s, foe);
        if (!right || !shifted(s, Manifest.now(sp))) return;
        if (s.form == 0) become(sp, s, SHELL);
        if (s.form != SHELL) return;
        Manifest.react(sp, s);
        Manifest.body(sp, Power.NHAR, 4, 14, 0); // as placas batem de volta
        if (foe instanceof Poised p) p.addPosture(r == Strikes.Result.PARRIED ? 14 : 7);
        Forms.run(sp, Power.NHAR, 1, foe.position(), 0.8);
        s.plateAt = Manifest.now(sp);
        Manifest.gain(sp, s, Manifest.SHIELD);
        Pact.act(sp, Pact.WALL, foe);
    }

    /** A repetição do impacto guardado encontra a placa pronta. */
    @Override public float guard(ServerPlayer sp, State s, LivingEntity foe, boolean common) {
        if (!common) return 1;
        if (!s.open(1, Manifest.now(sp)) || s.armed == null || !s.armed.equals(ANY) && !s.armed.equals(kind(foe))) { remember(sp, s, foe); return shifted(s, Manifest.now(sp)) && s.form == SHELL ? 0.75f : 1; }
        Manifest.close(sp, s, 1);
        s.memory = null; // uma vez só
        s.plateAt = Manifest.now(sp);
        Pact.act(sp, Pact.SKIN, foe);
        Manifest.react(sp, s);
        Manifest.body(sp, Power.NHAR, 4, 14, 0);
        Manifest.sound(sp, "nhar_placa", 1f, 0.75f);
        Forms.run(sp, Power.NHAR, 1, foe.position(), 1);
        Manifest.sync(sp);
        return 0.65f; // 028: a repetição perde 35%
    }

    // ------------------------------------------------------------------ andamento
    @Override public void tick(ServerPlayer sp, State s, int n) {
        if (Bow.active(sp) && s.open(0, n)) s.until[0] = Math.max(s.until[0], n + 4);
        if (s.checkAt < 0 || n < s.checkAt) return;
        s.checkAt = -1;
        if (s.claw != null && s.claw.hits == 0) Bow.slowFor(sp, 16); // errou: a fibra demora a recolher
        s.claw = null;
    }

    @Override public void shut(ServerPlayer sp, State s, int k) {
        Manifest.unbody(sp, k + 1);
        if (k < 2) step(sp, k, 0);
        else if (!s.open(Powers.CROWN + 2, Manifest.now(sp))) s.form = 0;
    }
}
