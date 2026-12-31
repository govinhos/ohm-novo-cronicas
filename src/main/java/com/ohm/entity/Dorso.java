package com.ohm.entity;

import com.ohm.combat.Cue;
import com.ohm.creature.Creatures;
import com.ohm.creature.Species;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

/**
 * Dorso de Cobre (orientação 021): elite das minas de Haldrik. As placas sobem da cauda à cabeça e a queda solta a onda
 * (anel); de perto, as garras abrem um leque. Enrolado, ele é uma bola de cobre que quase não se fere e bate de parede em
 * parede: no terceiro choque cai de costas, e a barriga fica à mostra. Quem o acerta por trás enquanto as placas sobem
 * interrompe o sino. Tudo isso é do exemplar comum, que continua igual.
 *
 * <p><b>A muda (045), só com o papel de chefe.</b> Aos 50% ele larga duas placas, que ficam de pé no chão sem barrar ninguém. A Forquilha
 * corre até uma delas e ricocheteia uma vez, num V desenhado inteiro; a Descarga acende a linha entre as duas; a cabeçada azul fecha
 * a Forquilha e mostra a testa. Água numa placa, ou ele mesmo contra ela, a apaga por um ciclo.</p>
 */
public class Dorso extends Colosso {
    public static final int BELL = 1, CHISEL = 2, ROLL = 3, BOUNCE = 4, FORK = 5, ARC = 6, BROW = 7, VAULT = 8, SLIVERS = 9, BRISTLE = 10, DRILL = 11;
    private static final float S = 1.35f;
    private static final int CRASHES = 3, DIZZY = 104, MOLT_DIZZY = 90, OPEN_BROW = 48, BRAKE = 5, COLD = 240;
    /** Placas no mundo: as duas vivas, a primeira apagada, a segunda apagada, as duas apagadas. */
    private static final int LIVE = 1, COLD_A = 2, COLD_B = 3, COLD_BOTH = 4;
    private static final double PACE = 0.85, LEG = 12;
    private static final Way[] WAYS = {null, new Way(0, 9, 0, 6, 0.9, 1), new Way(0, 5.6, 35, 8, 0.7, 1),
            new Way(4, 17, 1.3, 9, 1.2, 1).rush(0.8), new Way(0, 40, 1.3, 7, 1.2, 0).rush(0.8)};
    private static final Way[] MOLT = {null, new Way(0, 9, 0, 6, 0.9, 3), new Way(0, 5.6, 35, 8, 0.7, 1), new Way(4, 17, 1.3, 9, 1.2, 1).rush(0.8), new Way(0, 40, 1.3, 7, 1.2, 0).rush(0.8),
            new Way(0, 18, 1.4, 10, 1.4, 2), new Way(0, 18, 0.9, 20, 0.8, 2), new Way(0, 10, 55, 2, 0.9, 0),
            new Way(4, 20, 0, 4, 1.3, 1).leap(3.2), new Way(5, 40, 0, 5, 0.7, 2).hail(8), new Way(0, 5, 0, 3, 1.4, 0), new Way(3, 24, 0, 4, 1.2, 2).leap(0)};
    private static final EntityDataAccessor<Boolean> CHIEF = SynchedEntityData.defineId(Dorso.class, EntityDataSerializers.BOOLEAN);
    /** Forquilha: onde ele vira e onde termina. */
    private static final EntityDataAccessor<Vector3f> TURN_AT = SynchedEntityData.defineId(Dorso.class, EntityDataSerializers.VECTOR3), END_AT = SynchedEntityData.defineId(Dorso.class, EntityDataSerializers.VECTOR3);
    private int crashes, rung, leg, braked;

    public Dorso(EntityType<? extends Dorso> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 96).add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.STEP_HEIGHT, 1.0);
    }

    /** Papel de chefe (045): vida, fase e golpes próprios. O exemplar comum nunca passa por aqui. */
    public void asChief() { entityData.set(CHIEF, true); species().shape(this); }
    public boolean chief() { return entityData.get(CHIEF); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(CHIEF, false).define(TURN_AT, new Vector3f()).define(END_AT, new Vector3f());
    }

    @Override public Species species() { return Creatures.of(chief() ? Creatures.COPPER_CHIEF : Creatures.COPPER); }
    /** Elite pesada: sobe como qualquer elite, só que mais devagar e menos alto. */
    @Override public com.ohm.creature.Rank rank() { return chief() ? com.ohm.creature.Rank.BOSS : com.ohm.creature.Rank.HEAVY; }
    @Override protected Way way(int a) { return (chief() ? MOLT : WAYS)[a]; }
    @Override protected int follow(int a) { return a == FORK ? BROW : a == VAULT ? CHISEL : NONE; }
    /** Depois da muda: as lascas cobrem o tombo, a broca sai já de garra armada, o cinzel fecha na testa. */
    @Override protected int combo(int a) { return switch (a) { case SLIVERS -> VAULT; case DRILL -> CHISEL; case CHISEL -> BROW; case BRISTLE -> ROLL; default -> NONE; }; }
    // 0.10.30: bicho de couraça: anda em roda da pessoa, sempre de frente, e quem lhe toma o flanco o vê recuar e mostrar a carapaça.
    private static final Gait SHELL = new Gait(4.6, 7, 8, 0.22f, 0.36f, 0.05);
    @Override protected Gait gait() { return SHELL; }
    @Override protected String swift() { return "passo30_cobre"; }
    @Override protected boolean guardBack(Vec3 to, Vec3 side) {
        if (!hunt.dash(this, to.scale(-1), 5, 8, heights()) && !hunt.dash(this, side, 4, 7, heights())) return false;
        swish();
        return true;
    }
    // 0.10.34: cai do poço da mina enrolado, quica uma vez e se abre
    private static final Debut DEBUT = new Debut(22, false, "dorso34", null, null, null);
    private static final int HOP = 13;
    @Override protected Debut debut() { return DEBUT; }
    @Override public Entrance entrance() { return Entrance.ROLL; }
    /** Ticks em que a bola bate de um lado, e do outro. */
    private static final int LEFT = 128, RIGHT = 144;
    /** 0.10.41: vem enrolado, atravessa a sala, volta aos quiques e só se abre no lugar da luta. O último pulo dele continua depois do impacto. */
    @Override
    protected Vec3 route(float t) {
        double r = Math.min(room(0), 14), l = Math.min(room(1), 14);
        if (t < SIGN) return null;
        if (t < LEFT) return new Vec3(Mth.lerp((t - SIGN) / (LEFT - SIGN), r, -l), 0, 0);
        if (t < RIGHT) { double k = (t - LEFT) / (RIGHT - LEFT); return new Vec3(Mth.lerp(k, -l, r * 0.55), 2.2 * 4 * k * (1 - k), 0); }
        if (t < SLAM) { double k = (t - RIGHT) / (SLAM - RIGHT); return new Vec3(r * 0.55 * (1 - k), 4.2 * 4 * k * (1 - k), 0); }
        double k = Math.min(1, (t - SLAM) / HOP);
        return new Vec3(0, 1.8 * 4 * k * (1 - k), 0);
    }
    @Override
    public float swerve(float pt) {
        float t = stateAge(pt);
        if (state() != ENTERING || t >= SLAM) return 0;
        return t < LEFT ? -90 : t < RIGHT ? 90 : -90 * Mth.clamp((SLAM - t) / 8, 0, 1);
    }
    @Override
    protected void coming(ServerLevel sl, int t) {
        Vec3 r = route(t);
        if (r == null) return;
        Vec3 at = position().add(world(new Vec3(r.x, 0, r.z)));
        if (t % 2 == 0 && r.y < 0.6) splash(sl, at, 0.8, 9);
        if (t == SIGN) voice("dorso26_ricochete", 3f, 0.7f);
        if (t == LEFT || t == RIGHT) {
            voice("dorso26_ricochete", 3.4f, t == LEFT ? 0.9f : 1.05f);
            playSound(OhmSounds.GROUND_SLAM.get(), 2.2f, 0.9f);
            scene(BossScene.PLATE, at, Cue.dir(getYRot()), 2.2);
        }
    }
    /** 0.10.46: a mina perde o teto e vira pedreira. Lá em cima algo pesado bate de degrau em degrau, descendo. */
    @Override
    protected void hush(ServerLevel sl, int t) {
        if (t == 64) voice("dorso34_longe", 3f, 0.9f);
        if (t != 80 && t != 91 && t != 100) return;
        double r = Math.min(room(0), 14);
        Vec3 at = position().add(world(new Vec3(r, 0, (t - 91) * -0.5)));
        voice("dorso26_ricochete", 2.2f + (t - 80) * 0.05f, 0.55f + (t - 80) * 0.01f);
        splash(sl, at, 0.9, 24);
        scene(BossScene.PLATE, at, Cue.dir(getYRot()), 1.6);
    }
    @Override
    public float[] entry(float age) {
        if (age < RIGHT) return new float[] {ROLL, 1, Math.max(0, age - SIGN) / 24 % 1}; // três voltas a cada 24 ticks, como no golpe
        if (age >= SLAM && age < SLAM + HOP) return new float[] {VAULT, 1, 0.5f};
        if (age >= SLAM + HOP && age < SLAM + 24) return new float[] {VAULT, 2, (age - SLAM - HOP) / 11};
        return entry(age, VAULT, BELL);
    }
    @Override
    protected void arriving() {
        if (stateTime == SLAM + HOP) { voice("dorso26_tomba", 3f, 0.8f); playSound(OhmSounds.GROUND_SLAM.get(), 2.4f, 0.8f); if (level() instanceof ServerLevel sl) splash(sl, position(), getBbWidth() * 0.6, 40); }
        super.arriving();
    }
    @Override protected void called() { playSound(OhmSounds.GROUND_SLAM.get(), 2.6f, 0.6f); voice("dorso27_voz", 3f, 0.8f); if (level() instanceof ServerLevel sl) splash(sl, position(), getBbWidth(), 60); }
    @Override protected int verdict() { return BROW; }
    @Override public String fate() { return "cabeceado"; }
    @Override protected double grip() { return 1.2; }
    @Override protected int counter() { return chief() ? BRISTLE : NONE; }
    @Override protected int reward(int a) { return a == BROW ? OPEN_BROW : 0; }
    @Override public double[] figure() { return new double[] {4 * S, 1.6 * S}; }
    @Override public float size() { return S; }
    @Override protected int favourite() { return late() ? FORK : ROLL; }
    @Override public double[] jaw() { return new double[] {1.0 * S, 1.9 * S, 0.5}; }
    @Override public double[] back() { return new double[] {1.6 * S, 1.2 * S}; }

    @Override public boolean solid() { return !curled(); }
    /** Por baixo da terra: só o monte de pedra que anda se vê. */
    private boolean buried() { return attack() == DRILL && (state() == ACTIVE || state() == PREP && stateTime > 12); }
    private boolean curled() { return attack() == VAULT && state() == ACTIVE || (attack() == ROLL || attack() == BOUNCE) && (state() == ACTIVE || state() == PREP && (attack() == BOUNCE || stateTime > 16)); }

    @Override
    protected float taken(double front) {
        if (exposed()) return span() > 0 ? 2f : 1.6f;
        if (state() == RECOVER && attack() == BROW && Math.abs(front) < 0.75) return 1.5f; // quem esquivou da cabeçada tem o lado dele
        if (buried()) return 0.1f;
        if (curled()) {
            playSound(SoundEvents.SHIELD_BLOCK, 1.4f, 0.6f);
            teach(0, "ohm.luta.dorso.bola");
            return 0.15f;
        }
        if (!firm() && state() == PREP && attack() == BELL && front < 0 && ++rung >= 2) { // duas pancadas nas costas com as placas de pé
            interrupt();
            addPosture(25);
        }
        return firm() && !late() ? front > 0.3 ? 0.8f : 1.15f : front > 0.3 ? 1 : 0.7f; // antes da muda o chefe cede por trás; depois dela, não
    }

    @Override
    protected void start(int attack) {
        if (attack == FORK) { leg = braked = 0; Vec3 v = pivot(); if (v == null) v = turnAt(); entityData.set(TURN_AT, v.toVector3f()); bend(v); }
        super.start(attack);
        rung = 0;
        if (attack == ROLL) crashes = 0;
    }

    /** Bateu: devolve a bola contra o jogador, até o terceiro choque. */
    @Override
    protected void crash(int attack) {
        playSound(SoundEvents.ANVIL_LAND, 1.4f, 0.6f);
        playSound(OhmSounds.GROUND_SLAM.get(), 2f, 0.9f);
        if (firm() && level() instanceof ServerLevel sl && com.ohm.yard.Arena.shatter(sl, this, position().add(Cue.dir(getYRot()).scale(getBbWidth() / 2 + 0.6)), 0.6)) { // 0.10.34: o pilar de cobre cai e vale por dois choques
            crashes++;
            voice("mina34_pilar", 3f, 1);
            teach(5, "ohm.luta.dorso.pilar");
        }
        if (++crashes >= CRASHES || prey == null || pending()) {
            teach(1, "ohm.luta.dorso.virado");
            quarry();
            open(firm() ? MOLT_DIZZY : DIZZY);
        } else start(BOUNCE);
    }
    /** 0.10.54: a última batida solta a pedreira: a pedra corre em linha do paredão até a pessoa. Ele fica no chão, mas é preciso sair da linha para chegar nele. */
    private void quarry() {
        ServerPlayer p = prey;
        if (!calm(p)) return;
        double r = species().reach(SLIVERS) * 1.2, step = r * 2 + 0.6;
        Vec3 d = p.position().subtract(position()).multiply(1, 0, 1), way = d.length() < 0.5 ? Cue.dir(getYRot()).reverse() : d.normalize();
        int n = Mth.clamp((int) Math.ceil(d.length() / step), 2, late() ? 6 : 4);
        for (int i = 1; i <= n; i++) answer(SLIVERS, position().add(way.scale(i * step)), r, 26 + 7 * i);
        voice("mina34_pilar", 2.2f, 0.8f);
    }
    @Override protected void marked(int a, Vec3 at, double r, int fuse) { scene(BossScene.OMEN, at, new Vec3(fuse, BossScene.QUARRY, 0), r); }
    @Override protected void dropped(int a, Vec3 at, double r) { scene(BossScene.HIT, at, new Vec3(0, BossScene.QUARRY, 0), r); }
    @Override protected ParticleOptions debris() { return new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OXIDIZED_COPPER.defaultBlockState()); }
    @Override protected SoundEvent warning(int a) { return a == VAULT || a == SLIVERS || a == DRILL ? OhmSounds.extra("dorso27_voz") : a == BELL ? OhmSounds.CRAWLER_RUMBLE.get() : a == ARC ? OhmSounds.extra("dorso26_vibra") : a == BROW ? OhmSounds.CRAWLER_CRACK.get() : a >= ROLL ? SoundEvents.COPPER_PLACE : OhmSounds.CRAWLER_SCRATCH.get(); }
    @Override protected SoundEvent impact(int a) { return a == SLIVERS || a == BRISTLE ? OhmSounds.extra("dorso26_tomba") : a == BELL ? OhmSounds.GROUND_SLAM.get() : a == ARC ? OhmSounds.extra("dorso26_arco") : a == BROW ? OhmSounds.extra("dorso26_testa") : a >= ROLL ? SoundEvents.RAVAGER_ATTACK : OhmSounds.CLAW_WHOOSH.get(); }

    // ------------------------------------------------------------------ a muda
    @Override
    protected void turned() {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 f = Cue.dir(getYRot()), side = new Vec3(-f.z, 0, f.x);
        Vec3[] at = new Vec3[2];
        for (int i = 0; i < 2; i++) { // de um lado e do outro, sempre longe da parede: dá para passar por trás
            Vec3 d = side.scale(i == 0 ? 1 : -1);
            at[i] = position().add(d.scale(Mth.clamp(Cue.lane(sl, this, position(), d, 8, 0.8) - 2.2, 2.5, 5.5)));
            scene(BossScene.PLATE, at[i], d, 1.2);
        }
        cold[0] = cold[1] = 0;
        peril(LIVE, at[0], at[1]);
        voice("dorso26_muda", 3f, 1);
        scene(BossScene.SHED, position(), f, S);
        tell("ohm.luta.dorso.muda");
    }

    /** Placa no mundo: 0 e 1. Apagada, ela não vira ninguém nem conduz. */
    public Vec3 plate(int i) { return i == 0 ? perilA() : perilB(); }
    public boolean live(int i) { int k = peril(); return k == LIVE || k == (i == 0 ? COLD_B : COLD_A); }
    /** Quanto falta para cada placa voltar a acender: uma não espera pela outra. */
    private final int[] cold = new int[2];
    private void plates() { peril(cold[0] > 0 ? cold[1] > 0 ? COLD_BOTH : COLD_A : cold[1] > 0 ? COLD_B : LIVE, perilA(), perilB()); }

    private void chill(int i, boolean water) {
        cold[i] = COLD;
        plates();
        voice(water ? "dorso26_esfria" : "dorso26_tomba", 2.2f, 1);
        scene(BossScene.CHILL, plate(i), Cue.dir(getYRot()), water ? 1 : 0.6);
        teach(3, "ohm.luta.dorso.placa");
    }

    @Override
    protected void prowl(ServerLevel sl, int kind, int age) {
        boolean warm = false;
        for (int i = 0; i < 2; i++) if (cold[i] > 0 && (cold[i] > 1 || !winding()) && --cold[i] == 0) warm = true;
        if (warm) { plates(); voice("dorso26_vibra", 1.6f, 0.8f); }
        if (tickCount % 5 == 0) for (int i = 0; i < 2; i++) if (live(i) && wet(sl, plate(i), 2.5)) chill(i, true);
        if (state() == ACTIVE && (attack() == ROLL || attack() == BOUNCE)) for (int i = 0; i < 2; i++) if (live(i) && plate(i).subtract(position()).horizontalDistance() < getBbWidth() / 2 + 0.9) { chill(i, false); setDeltaMovement(Vec3.ZERO); crash(attack()); return; }
    }

    @Override protected boolean able(int a) { return a == FORK ? pivot() != null : a != ARC || peril() == LIVE; }

    /** A placa viva em que a carga vira: a mais longe que ainda tem o caminho livre. */
    private Vec3 pivot() {
        if (peril() == 0) return null;
        Vec3 best = null;
        for (int i = 0; i < 2; i++) {
            Vec3 to = plate(i).subtract(position()).multiply(1, 0, 1);
            double d = to.length();
            if (!live(i) || d < 3 || d > species().reach(FORK) || best != null && d < best.distanceTo(position())) continue;
            if (Cue.lane(level(), this, position(), to.normalize(), d, 1, heights()) >= d - 0.5) best = plate(i);
        }
        return best;
    }

    /** Segunda perna do V: na direção de quem ele quer pegar, nunca de volta por onde veio nem quase reta. O miolo do V fica livre. */
    private void bend(Vec3 v) {
        if (prey == null) return;
        Vec3 in = v.subtract(position()).multiply(1, 0, 1).normalize(), out = prey.position().subtract(v).multiply(1, 0, 1);
        if (out.lengthSqr() < 0.5) out = new Vec3(-in.z, 0, in.x);
        double turn = Mth.wrapDegrees(yaw(out) - yaw(in)), s = turn < 0 ? -1 : 1;
        Vec3 d = Cue.dir(Cue.netYaw((float) (yaw(in) + s * Mth.clamp(Math.abs(turn), 45, 140))));
        entityData.set(END_AT, v.add(d.scale(Math.max(2, Cue.lane(level(), this, v, d, LEG, 1, heights()) - getBbWidth() / 2))).toVector3f());
    }

    private Vec3 turnAt() { return new Vec3(entityData.get(TURN_AT)); }
    private Vec3 endAt() { return new Vec3(entityData.get(END_AT)); }
    /** Já virou na placa? Os dois lados respondem pelo mesmo giro. */
    private boolean second() { return state() == ACTIVE && Math.abs(Mth.wrapDegrees(getYRot() - yaw(endAt().subtract(turnAt())))) < 6; }

    @Override protected void face(Vec3 t) { super.face(attack() == FORK && state() != STALK ? turnAt() : t); }

    @Override
    protected void release(int attack) {
        super.release(attack);
        Vec3 f = Cue.dir(getYRot());
        if (attack == BROW) scene(BossScene.BROW, position().add(f.scale(getBbWidth() / 2 + 0.6)).add(0, 1.2, 0), f, 1.1);
        if (attack == ARC && peril() == LIVE) scene(BossScene.ARC, perilA(), perilB().subtract(perilA()), perilB().distanceTo(perilA()));
        if (attack != FORK) return;
        leg = 1;
        aim(turnAt().subtract(position()));
        launch(turnAt().subtract(position()).horizontalDistance(), 1);
    }

    @Override
    protected void contact(int attack) {
        if (attack == ARC && level() instanceof ServerLevel) {
            if (peril() != LIVE) return; // alguém a apagou a tempo
            Vec3 d = perilB().subtract(perilA()).multiply(1, 0, 1);
            sweep(ARC, perilA(), d.normalize(), 0, d.length(), way(ARC).half(), way(ARC).push(), met);
            return;
        }
        if (attack != FORK || !(level() instanceof ServerLevel sl)) { super.contact(attack); return; }
        Vec3 out = endAt().subtract(turnAt());
        if (braked > 0) { // a pata freia antes de ele girar
            setDeltaMovement(0, getDeltaMovement().y, 0);
            if (--braked > 0) return;
            leg = 2;
            met.clear();
            aim(out);
            launch(endAt().subtract(position()).horizontalDistance(), 1);
            voice("dorso26_ricochete", 2.6f, 1.1f);
        }
        ram(sl, FORK);
        Run r = charge(leg == 1 ? turnAt().subtract(position()).horizontalDistance() + walked() : endAt().subtract(position()).horizontalDistance() + walked(), PACE);
        if (r == Run.ON) return;
        setDeltaMovement(Vec3.ZERO);
        if (leg == 2) { enter(RECOVER, FORK); return; }
        braked = BRAKE;
        voice("dorso26_ricochete", 2.8f, 0.9f);
        scene(BossScene.BRAKE, position(), Cue.dir(getYRot()), 1.2);
    }

    @Override
    public Cue cue(float pt) {
        int a = attack();
        if (a != FORK && a != ARC || !winding()) return super.cue(pt);
        float prep = beat(a).prep(), age = stateAge(pt) + (state() == ACTIVE ? prep : 0);
        if (a == ARC) {
            if (peril() != LIVE) return null;
            Vec3 d = perilB().subtract(perilA());
            return new Cue(cueId(), Cue.Kind.AMBER_LINE, age, prep, true, yaw(d), perilA(), d.horizontalDistance(), way(ARC).half(), prep + beat(ARC).active());
        }
        Vec3 at = getPosition(pt), to = (second() ? endAt() : turnAt()).subtract(at);
        return new Cue(cueId(), Cue.Kind.RED, age, prep, age >= prep - lock(FORK), yaw(to), at, Math.max(0.5, to.horizontalDistance()), way(FORK).half(), prep + beat(FORK).active());
    }

    /** A segunda perna do V aparece junto da primeira. */
    @Override
    protected List<Cue> adrift(float pt) {
        if (attack() != FORK || !winding() || second()) return List.of();
        float prep = beat(FORK).prep(), age = stateAge(pt) + (state() == ACTIVE ? prep : 0);
        Vec3 d = endAt().subtract(turnAt());
        return List.of(new Cue(-cueId(), Cue.Kind.RED, age, prep, age >= prep - lock(FORK), yaw(d), turnAt(), d.horizontalDistance(), way(FORK).half(), prep + beat(FORK).active()));
    }

    /** Uma placa por vez, da cauda à cabeça: o ouvido acompanha o que o corpo mostra. */
    @Override
    protected void windup(int attack, int left) {
        if (attack == FORK && left > lock(FORK)) bend(turnAt());
        super.windup(attack, left);
        if (attack == ARC && state() == PREP && left % 6 == 2) voice("dorso26_vibra", 1.8f, 1.5f - left * 0.03f);
        if (attack == BELL && state() == PREP && stateTime % 3 == 0 && stateTime <= 24) playSound(SoundEvents.COPPER_HIT, 1.2f, 0.6f + stateTime * 0.03f);
    }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.COPPER_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }
    @Override protected void playStepSound(BlockPos pos, BlockState st) { playSound(SoundEvents.RAVAGER_STEP, 0.4f, 1.2f); }
}
