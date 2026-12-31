package com.ohm.entity;

import com.ohm.combat.Cue;
import com.ohm.creature.Blow;
import com.ohm.creature.Creatures;
import com.ohm.creature.Species;
import com.ohm.registry.OhmSounds;
import com.ohm.yard.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Quebra-Rodas (orientações 021 e 024): senhor do açude de Merrow, com quase dez blocos até o alto da roda. A casca segura
 * quase todo dano. A luta se vence fazendo-o errar: ele corre de lado e bate no que houver no caminho. Contra uma comporta
 * a água o vira e o eixo fica à mostra; contra pedra comum a abertura é curta. A roda solta vai e volta pela mesma faixa,
 * e na segunda metade a cheia cobre o chão, menos as pedras altas.
 *
 * <p><b>O eixo partido (045), aos 50%.</b> A roda se solta do braço e corre por um sulco marcado; vinte e quatro ticks depois ela volta
 * pelo mesmo sulco, enquanto o corpo estoca com o eixo nu. Aparar o eixo o alinha com a roda, e molhá-la a freia: nos dois casos ela
 * encaixa torta e o prende. Sem isso ele a recolhe e mostra o flanco por pouco tempo. Roda no mundo, nenhum outro golpe começa.</p>
 */
public class QuebraRodas extends Colosso {
    public static final int CLAW = 1, WHEEL = 2, EBB = 3, REBOUND = 4, RAM = 5, FLOOD = 6, GROOVE = 7, AXLE = 8, POUNCE = 9, GRAVEL = 10, WHIP = 11, SCYTHE = 12;
    private static final float S = 2f;
    /** Abertura em ticks: comporta e pedra. */
    private static final int DRENCHED = 144, DAZED = 76, DOCKED = 48, FLANK = 32;
    /** A roda no sulco: ida, espera na ponta, volta seca e volta molhada, em ticks. */
    private static final int GO = 10, WAIT = 34, HOME = 14, SLOW = 24;
    /** Perigo solto: roda no sulco, e roda molhada (o relógio recomeça na ponta). */
    private static final int DRY = 1, WET = 2;
    /** Percurso da roda solta, em ticks do contato: chega ao fim, espera girando e volta. */
    private static final int OUT = 10, TURN = 14, BACK = 25;
    private static final Way[] WAYS = {null, new Way(0, 5.2, 50, 2, 0.8, 1), new Way(5, 15, 1.4, 9, 1.3, 3), new Way(0, 10, 50, 8, 1.1, 1), new Way(0, 6.2, 55, 2, 0.8, 0),
            new Way(0, 22, 2.3, 10, 1.7, 1).rush(0.72), new Way(0, 18, 0, 6, 0.9, 2).flood(), new Way(3, 15, 1.5, 10, 1.4, 2), new Way(0, 9, 46, 2, 0.9, 0),
            new Way(5, 21, 0, 4, 1.4, 2).leap(2.6), new Way(6, 40, 0, 5, 0.8, 2).hail(6), new Way(0, 6, 0, 3, 1.4, 0), new Way(0, 8.5, 140, 6, 1.5, 2).swept(-1)};
    private double free;
    private final Set<UUID> rolled = new HashSet<>();
    private boolean aligned;

    public QuebraRodas(EntityType<? extends QuebraRodas> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 400).add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override public Species species() { return Creatures.of(Creatures.WHEEL); }
    @Override protected Way way(int a) { return WAYS[a]; }
    @Override protected int follow(int a) { return a == CLAW && late() ? REBOUND : a == GROOVE ? AXLE : a == POUNCE ? CLAW : NONE; }
    @Override protected int combo(int a) { return switch (a) { case SCYTHE -> CLAW; case GRAVEL -> POUNCE; case EBB -> SCYTHE; case WHIP -> EBB; default -> NONE; }; }
    // 0.10.30: caranguejo: passo comprido e sempre de lado, às vezes dois seguidos, com as pinças viradas para a pessoa.
    private static final Gait CRAB = new Gait(6.2, 7, 8, 0.3f, 0.42f, 0);
    private boolean again;
    @Override protected Gait gait() { return CRAB; }
    @Override protected String swift() { return "passo30_casca"; }
    @Override
    protected void settled() {
        again = !again && prey != null && random.nextFloat() < 0.4f;
        if (!again) return;
        Vec3 to = prey.position().subtract(position()).multiply(1, 0, 1).normalize();
        if (hunt.dash(this, new Vec3(-to.z, 0, to.x).scale(random.nextBoolean() ? 1 : -1), 4.5, 7, heights())) swish();
    }
    @Override
    protected boolean guardBack(Vec3 to, Vec3 side) {
        if (!hunt.dash(this, side, CRAB.side(), 8, heights()) && !hunt.dash(this, side.reverse(), CRAB.side(), 8, heights())) return false;
        swish();
        return true;
    }
    // 0.10.34: sobe da água do açude, com a roda girando
    private static final Debut DEBUT = new Debut(10.5, true, "roda34", null, null, null);
    @Override protected Debut debut() { return DEBUT; }
    @Override public Entrance entrance() { return Entrance.WAKE; }
    /** Tick em que ele rompe o chão. */
    private static final int BREACH = 144;
    /** 0.10.41: nada em volta por baixo do chão, cada vez mais perto; depois salta inteiro para fora e cai de peso. */
    @Override
    protected Vec3 route(float t) {
        double high = DEBUT.high();
        if (t < SIGN) return null;
        if (t < BREACH) {
            double u = (t - SIGN) / (double) (BREACH - SIGN), a = Math.PI * (0.5 + 2.6 * u), r = Math.min(7, Math.min(room(0), room(1))) * (1 - u * u);
            return new Vec3(r * Math.cos(a), -high, r * Math.sin(a) * 0.8);
        }
        double k = Math.min(1, (t - BREACH) / (double) (SLAM - BREACH));
        if (k < 0.35) return new Vec3(0, -high * (1 - k / 0.35), 0);
        double u = (k - 0.35) / 0.65;
        return new Vec3(0, 4.6 * 4 * u * (1 - u), 0);
    }
    @Override
    protected void coming(ServerLevel sl, int t) {
        Vec3 r = route(t);
        if (r == null) return;
        Vec3 at = position().add(world(new Vec3(r.x, 0, r.z)));
        if (t < BREACH) {
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, at.x, getY() + 0.2, at.z, 14, 0.9, 0.1, 0.9, 0.2);
            if (t % 2 == 0) splash(sl, at, 0.8, 8);
            if ((t - SIGN) % 9 == 0) sl.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_SPLASH, getSoundSource(), 2.2f, 0.5f + 0.01f * (t - SIGN));
            return;
        }
        if (t == BREACH + 4) {
            scene(com.ohm.entity.BossScene.BURST, position(), Cue.dir(getYRot()), 5.5);
            playSound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3.4f, 0.5f);
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, getX(), getY() + 1, getZ(), 160, 2.4, 1.4, 2.4, 0.6);
        }
    }
    /** 0.10.46: o açude seco se abre, e a água volta antes dele: poças que brotam da lama, cada vez mais perto do meio. */
    @Override
    protected void hush(ServerLevel sl, int t) {
        if (t == 66 || t == 92) voice("roda34_longe", 3f, t == 66 ? 0.85f : 1.05f);
        if (t < RIFT + 12 || t % 3 != 0) return;
        double u = (t - RIFT) / (double) (SIGN - RIFT), a = t * 2.4, r = 15 - 9 * u;
        Vec3 at = position().add(Math.cos(a) * r, 0.2, Math.sin(a) * r);
        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, at.x, at.y, at.z, 26, 1.1, 0.05, 1.1, 0.15);
        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.BUBBLE_POP, at.x, at.y, at.z, 8, 0.9, 0.05, 0.9, 0.02);
        if (t % 9 == 0) sl.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_SPLASH, getSoundSource(), 1.2f, 0.7f);
    }
    @Override public float[] entry(float age) { return entry(age, POUNCE, EBB); }
    @Override protected void called() { playSound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3f, 0.6f); voice("roda27_voz", 3f, 0.8f); if (level() instanceof ServerLevel sl) splash(sl, position(), getBbWidth(), 120); }
    @Override protected int verdict() { return CLAW; }
    @Override public String fate() { return "rasgado"; }
    @Override protected double grip() { return 2.4; }
    @Override protected void ceased() { super.ceased(); still(); rolled.clear(); }
    @Override protected int counter() { return WHIP; }
    @Override protected int favourite() { return late() ? GROOVE : RAM; }
    @Override protected int reward(int a) { return a == AXLE && peril() != 0 ? DOCKED + 8 : 0; }
    @Override protected float turnRate() { return 9; }
    @Override public float size() { return S; }
    @Override public double[] figure() { return new double[] {5.4 * S, 4.8 * S}; }
    @Override public double[] jaw() { return new double[] {1.7 * S, 2.3 * S, 1.0}; }
    @Override public double[] back() { return new double[] {2.4 * S, 1.7 * S}; }
    @Override protected ParticleOptions debris() { return ParticleTypes.SPLASH; }
    @Override protected SoundEvent warning(int a) { return a == POUNCE || a == GRAVEL ? OhmSounds.extra("roda27_voz") : a == RAM ? SoundEvents.RAVAGER_ROAR : a == GROOVE ? OhmSounds.extra("roda26_solta") : a == AXLE ? OhmSounds.extra("roda26_eixo") : a == WHEEL || a == EBB || a == FLOOD ? OhmSounds.AXLE_CREAK.get() : OhmSounds.CRAWLER_CRACK.get(); }
    @Override protected SoundEvent impact(int a) { return a == SCYTHE ? OhmSounds.WOOD_IMPACT.get() : a == GROOVE ? OhmSounds.extra("roda26_sulco") : a == AXLE ? OhmSounds.extra("roda26_estoca") : a == WHEEL ? OhmSounds.WOOD_IMPACT.get() : a == EBB || a == FLOOD ? SoundEvents.PLAYER_SPLASH_HIGH_SPEED : OhmSounds.CLAW_WHOOSH.get(); }

    @Override
    protected float taken(double front) {
        if (exposed()) return span() >= DRENCHED ? 1.9f : span() >= DOCKED && span() < DAZED ? 1.8f : 1.5f;
        playSound(SoundEvents.SHIELD_BLOCK, 1.2f, 0.5f);
        teach(0, "ohm.luta.roda.casca");
        return 0.35f;
    }

    /** Bateu na comporta: a água o vira. Em pedra comum ele só fica tonto, e a luta segue possível em qualquer sala. */
    @Override
    protected void crash(int attack) {
        boolean gate = level() instanceof ServerLevel sl && Arena.sluice(sl, this);
        playSound(OhmSounds.WOOD_IMPACT.get(), 2.6f, 0.6f);
        playSound(OhmSounds.GROUND_SLAM.get(), 2.6f, 0.7f);
        if (gate) {
            playSound(OhmSounds.AXLE_SNAP.get(), 2.5f, 0.7f);
            tell("ohm.luta.roda.comporta");
        } else teach(1, "ohm.luta.roda.pedra");
        open(gate ? DRENCHED : DAZED);
    }

    // ------------------------------------------------------------------ o lugar responde (0.10.54)
    /** As marcas de agora são água que sobe, e não cascalho que cai. */
    private boolean gushing;

    /** O peso do salto dele empurra a água do açude para cima: ela rompe em roda, longe do corpo, e uma vez onde a pessoa está. */
    @Override
    protected void enter(int state, int attack) {
        boolean fell = !level().isClientSide && state == RECOVER && attack == POUNCE && state() == ACTIVE;
        super.enter(state, attack);
        ServerPlayer p = prey;
        if (!fell || !calm(p)) return;
        gushing = true;
        double r = species().reach(GRAVEL) * 1.1, wide = species().reach(POUNCE) + r + 1.6;
        int n = late() ? 5 : 3;
        float turn = random.nextFloat() * 360;
        answer(GRAVEL, p.position(), r, 34);
        for (int i = 0; i < n; i++) {
            Vec3 at = position().add(Cue.dir(turn + i * 360f / n).scale(wide));
            if (at.distanceTo(p.position()) > r * 2 + 1.4) answer(GRAVEL, at, r, 40 + 4 * i); // entre uma e outra sempre se passa
        }
        voice("roda27_voz", 1.6f, 1.3f);
    }
    @Override protected void marked(int a, Vec3 at, double r, int fuse) { scene(BossScene.OMEN, at, new Vec3(fuse, gushing ? BossScene.POOL : BossScene.GRIT, 0), r); }
    @Override
    protected void dropped(int a, Vec3 at, double r) {
        scene(BossScene.HIT, at, new Vec3(0, gushing ? BossScene.POOL : BossScene.GRIT, 0), r);
        if (gushing) playSound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.6f, 0.7f);
    }

    // ------------------------------------------------------------------ o eixo partido
    /** Onde a roda está no mundo, ou nulo com ela no braço. A mesma conta vale para o desenho e para o dano. */
    public Vec3 loose(float pt) {
        int k = peril();
        return k == 0 ? null : perilA().lerp(perilB(), run(k, perilAge(pt)));
    }

    private static double run(int kind, double t) {
        if (kind == DRY && t < GO) return Math.max(0, t / GO);
        double back = kind == DRY ? t - GO - WAIT : t - WAIT;
        return back <= 0 ? 1 : Math.max(0, 1 - back / (kind == DRY ? HOME : SLOW));
    }

    @Override protected boolean waits() { return peril() != 0; }

    /** O sulco só sai com três blocos livres ao lado; o eixo, só contra quem não está no caminho da volta. */
    @Override
    protected boolean able(int a) {
        if (a == GROOVE) {
            if (peril() != 0 || !(level() instanceof ServerLevel sl)) return false;
            Vec3 d = prey.position().subtract(position()).multiply(1, 0, 1).normalize(), side = new Vec3(-d.z, 0, d.x);
            if (Cue.lane(sl, this, position(), d, 8, way(GROOVE).half()) < 6) return false;
            for (int s = -1; s <= 1; s += 2) if (Cue.lane(sl, this, position().add(side.scale(s * 3.4)), d, 7, 1.5) >= 6) return true;
            return false;
        }
        if (a == SCYTHE || a == WHEEL) return peril() == 0;
        if (a != AXLE || only == AXLE) return true;
        if (peril() == 0) return false;
        Vec3 d = perilB().subtract(perilA()).normalize(), to = prey.position().subtract(perilA());
        return Math.abs(to.x * -d.z + to.z * d.x) > way(GROOVE).half() + 1.2;
    }

    @Override
    protected void release(int attack) {
        super.release(attack);
        Vec3 f = Cue.dir(getYRot());
        if (attack == GRAVEL) gushing = false;
        if (attack == AXLE) { aligned = false; scene(BossScene.AXLE, position().add(f.scale(getBbWidth() / 2 + 1)).add(0, 1.6, 0), f, 1.3); }
        if (attack != GROOVE || !(level() instanceof ServerLevel sl)) return;
        rolled.clear();
        aligned = false;
        Vec3 from = position();
        peril(DRY, from, from.add(f.scale(Math.max(4, laneFree(sl, GROOVE) - 1))));
        scene(BossScene.WHEEL_OUT, from, f, perilB().distanceTo(from));
    }

    @Override protected void answered(int attack) { super.answered(attack); if (attack == AXLE) aligned = true; }

    @Override
    protected void prowl(ServerLevel sl, int kind, int age) {
        Vec3 a = perilA(), b = perilB(), d = b.subtract(a).normalize();
        double len = b.distanceTo(a), now = run(kind, age) * len, was = run(kind, age - 1) * len;
        int back = kind == DRY ? GO + WAIT : WAIT, end = back + (kind == DRY ? HOME : SLOW);
        if (kind == DRY && age == GO) {
            playSound(OhmSounds.WOOD_IMPACT.get(), 2.2f, 0.6f);
            boolean soaked = false;
            for (double t = 1; t <= len && !soaked; t += 2) soaked = wet(sl, a.add(d.scale(t)), 2);
            if (soaked) {
                sweep(GROOVE, a, d, was - 0.8, now + 0.8, way(GROOVE).half(), way(GROOVE).push(), rolled); // o último trecho da ida também pega, molhada ou não
                peril(WET, a, b);
                voice("roda26_vapor", 2.6f, 1);
                scene(BossScene.STEAM, b, d.reverse(), len);
                teach(3, "ohm.luta.roda.molhada");
                return;
            }
        }
        if (age == back) { rolled.clear(); voice("roda26_volta", 2.6f, kind == DRY ? 1 : 0.8f); scene(BossScene.WHEEL_BACK, b, d.reverse(), len); }
        if (now != was) {
            sweep(GROOVE, a, d, Math.min(now, was) - 0.8, Math.max(now, was) + 0.8, way(GROOVE).half(), way(GROOVE).push(), rolled);
            splash(sl, a.add(d.scale(now)), 0.5, 8);
        }
        if (age < end) return;
        still();
        boolean dock = aligned || kind == WET;
        aligned = false;
        voice(dock ? "roda26_encaixe" : "roda26_recolhe", 2.8f, 1);
        scene(dock ? BossScene.DOCK : BossScene.WHEEL_BACK, a, d, 1.5);
        if (dock) teach(4, "ohm.luta.roda.encaixe");
        if (exposed()) { if (dock && state() == STUNNED && span() > 0) skipTo(Math.max(0, span() - DOCKED)); return; }
        if (!committed()) open(dock ? DOCKED : FLANK);
    }

    /** A volta fica desenhada desde que a roda para: o caminho é o mesmo da ida. */
    @Override
    protected List<Cue> adrift(float pt) {
        int k = peril();
        if (k == 0) return List.of();
        float age = perilAge(pt) - (k == DRY ? GO : 0);
        if (age < 0) return List.of();
        Vec3 at = loose(pt), home = perilA();
        return List.of(new Cue(perilId(), Cue.Kind.RED, age, WAIT, age > WAIT - 12, yaw(home.subtract(perilB())), at, Math.max(0.6, at.distanceTo(home)), way(GROOVE).half(), WAIT + (k == DRY ? HOME : SLOW)));
    }

    /** A roda anda pela faixa e volta: fere na ida e outra vez na volta. */
    @Override
    protected void contact(int attack) {
        if (attack == GROOVE) return; // quem fere é a roda, no próprio relógio
        if (attack != WHEEL || !(level() instanceof ServerLevel sl)) { super.contact(attack); return; }
        if (stateTime == 1) free = laneFree(sl, attack);
        if (stateTime == TURN) met.clear();
        double now = along(stateTime), was = along(stateTime - 1);
        if (stateTime <= BACK) lane(sl, attack, Math.min(now, was) - 0.9, Math.max(now, was) + 0.9);
        if (stateTime % 3 == 0) playSound(OhmSounds.WOOD_IMPACT.get(), 1.4f, 0.7f);
    }

    private double along(int t) {
        double r = species().reach(WHEEL);
        return Math.min(free, t <= OUT ? r * t / OUT : t <= TURN ? r : r * Math.max(0, BACK - t) / (BACK - TURN));
    }

    /** O eixo parte: som seco e água, e a roda passa a correr sozinha. */
    @Override
    protected void turned() {
        tell("ohm.luta.roda.eixo");
        voice("roda26_parte", 3.2f, 1);
        scene(BossScene.AXLE_FREE, position(), Cue.dir(getYRot()), S);
        playSound(OhmSounds.AXLE_SNAP.get(), 2.5f, 0.9f);
        if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 2.6, getZ(), 60, 1.6, 0.6, 1.6, 0.2);
    }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return OhmSounds.CRAWLER_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return OhmSounds.AXLE_SNAP.get(); }
    @Override protected void playStepSound(BlockPos pos, BlockState st) { playSound(OhmSounds.CRAWLER_STEP.get(), 0.8f, 0.6f); }
}
