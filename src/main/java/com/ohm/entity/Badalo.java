package com.ohm.entity;

import com.ohm.combat.Cue;
import com.ohm.creature.Blow;
import com.ohm.creature.Creatures;
import com.ohm.creature.Species;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * O Último Badalo (orientações 021 e 045): guardião do turno de Bellmoor, com treze blocos de altura. Dá para andar entre as
 * pernas dele. Quebrar a postura o ajoelha por 48 ticks, e aí o jogador escolhe: ferir o corpo ou acertar em cheio uma das duas
 * ferragens acesas, uma por queda. Nenhuma das duas o mata: cada uma desliga um perigo da segunda fase.
 *
 * <p><b>Fase I.</b> O dobre tem cadência: a onda larga poupa quem está sob o sino, e logo depois o badalo cai bem ali.
 * <b>Fase II, o sino sem freio</b> (55% da vida, ou as duas ferragens soltas): o sino cai do suporte e balança rente ao chão. O pêndulo
 * atravessa a nave e volta; a boca de bronze pede um aparo e mostra o interior; o toque partido manda dois aros.</p>
 */
public class Badalo extends Colosso {
    public static final int WEIGHT = 1, ROPE = 2, TOLL = 3, PENDULUM = 4, DROP = 5, MOUTH = 6, BROKEN_TOLL = 7, RETURN = 8, LEAP = 9, SHRAPNEL = 10, SHAKE = 11, WHIRL = 12;
    /** Ferragens: a esquerda segura o segundo aro, a direita a volta do pêndulo. */
    public static final int LEFT = 1, RIGHT = 2;
    private static final int KNEEL = 84, INSIDE = 50, FAR_INSIDE = 30;
    /** Ticks do sino até a ponta da faixa, e do segundo aro depois do primeiro. */
    private static final int CROSS = 8, WAVE = 12, SECOND = 18;
    private static final float S = 2.2f;
    private static final Way[] WAYS = {null, new Way(3.5, 12, 75, 9, 1.5, 3).hollow(4.2).swept(1), new Way(0, 6, 60, 2, 0.8, 1), new Way(0, 15, 0, 6, 1.0, 3).hollow(5.2),
            new Way(0, 15, 1.7, 10, 1.7, 2), new Way(0, 4.4, 0, 6, 1.2, 3), new Way(0, 6.5, 60, 2, 0.9, 2), new Way(0, 15, 0, 6, 1.0, 2).hollow(4.6), new Way(0, 40, 1.7, 99, 1.7, 0),
            new Way(5, 22, 0, 5, 1.6, 1).leap(3.4), new Way(6, 40, 0, 5, 0.9, 2).hail(7), new Way(0, 7, 0, 3, 1.5, 0), new Way(0, 11, 150, 6, 1.6, 2).hollow(3.6).swept(1)};
    private static final EntityDataAccessor<Integer> LOCKS = SynchedEntityData.defineId(Badalo.class, EntityDataSerializers.INT);
    // ------------------------------------------------------------------ entrada (0.10.31, orientação 050)
    /** Ticks da entrada. A curta, nas repetições da mesma sala, começa em {@link #SHORT}: sem falas, da fenda aberta para a queda. */
    public static final int RIFT = 44, FALL_AT = 74, SLAM = 92, NAME = 104, SHORT = 62;
    private static final int FIRST_LINE = 14, SECOND_LINE = 122, CALL = 144;
    private static final double HIGH = 34;
    /** 0 ainda não entrou, 1 a caminho do chão, 2 a sala já é dele. */
    private static final EntityDataAccessor<Integer> STAGE = SynchedEntityData.defineId(Badalo.class, EntityDataSerializers.INT);
    private int tolls;
    private boolean spentLock;
    private double free;

    public Badalo(EntityType<? extends Badalo> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 460).add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.STEP_HEIGHT, 1.6);
    }

    @Override public Species species() { return Creatures.of(Creatures.BELL); }
    @Override protected Way way(int a) { return WAYS[a]; }
    @Override protected float turnRate() { return twist > 0 ? 17 : late() ? 10 : 7.5f; }
    @Override protected int counter() { return SHAKE; }
    /** A boca conta três fendas no próprio gesto: ali o corpo não segura pose nenhuma. */
    @Override public boolean poised(int a) { return a != MOUTH && super.poised(a); }
    /** A volta não existe sozinha: quem a escolhe no treino recebe o pêndulo inteiro. */
    @Override public void asTrial(int only, boolean passive) { super.asTrial(only == RETURN ? PENDULUM : only, passive); }
    @Override public float size() { return S; }
    @Override protected float riposte(int a) { return 62; }
    @Override protected int reward(int a) { return a == MOUTH ? INSIDE : 0; }
    @Override protected int favourite() { return late() ? PENDULUM : NONE; }
    @Override protected void beginning() { super.beginning(); tolls = 0; }
    /** Fase II: o sino que gira puxa a corda, os estilhaços cobrem o salto, a corda solta vira outra volta. */
    @Override protected int combo(int a) { return switch (a) { case WHIRL, RETURN -> ROPE; case SHRAPNEL -> LEAP; case ROPE -> WHIRL; default -> NONE; }; }

    // ------------------------------------------------------------------ peso (0.10.30)
    /** Ele não desliza: dá um passo só, longo e lento, e o chão treme quando assenta. Quem lhe toma as costas faz o tronco girar, com o bronze rangendo. */
    private static final Gait HEAVY = new Gait(3.4, 5.5, 12, 0.16f, 0.26f, 0.4);
    private int twist;
    @Override protected Gait gait() { return HEAVY; }
    @Override protected void swish() { voice("passo30_bronze", 2.6f, 0.95f); }
    @Override
    protected void settled() {
        playSound(OhmSounds.GROUND_SLAM.get(), 2.4f, 0.55f);
        playSound(OhmSounds.QUAKE.get(), 1.4f, 0.8f);
        if (level() instanceof ServerLevel sl) splash(sl, position(), getBbWidth() * 0.6, 40);
    }
    @Override
    protected boolean guardBack(Vec3 to, Vec3 side) {
        twist = 16;
        voice("passo30_bronze", 2.2f, 1.2f);
        return false;
    }

    /** Fase I: a onda e o badalo logo atrás. Fase II: o pêndulo volta pela mesma faixa enquanto a ferragem direita o segura. */
    @Override
    protected int follow(int a) {
        if (a == TOLL && !late()) { tolls++; return DROP; }
        if (a == LEAP) return late() ? MOUTH : ROPE; // cai em cima e já puxa a corda
        return a == PENDULUM && !freed(RIGHT) ? RETURN : NONE;
    }

    // ------------------------------------------------------------------ ferragens
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(LOCKS, 0).define(STAGE, 0);
    }

    public boolean freed(int side) { return (entityData.get(LOCKS) & side) != 0; }
    /** O impacto da entrada já aconteceu: a sala e o céu seguem este valor. */
    public boolean landed() { return entityData.get(STAGE) == 2; }
    public boolean briefly() { return attack() != NONE; }
    /** Tick em que a câmera começa a voltar ao ombro, e o fim. */
    public int glide() { return briefly() ? 118 : 150; }
    public int end() { return glide() + 26; }
    @Override public int turnTicks() { return firm() ? 64 : super.turnTicks(); }

    /** Entra em cena em vez de esperar parado. {@code brief}: quem luta já viu a entrada inteira nesta sala. */
    public void arrive(boolean brief) {
        entityData.set(STAGE, 1);
        enter(ENTERING, brief ? SHAKE : NONE);
        if (brief) skipTo(SHORT);
        greeted = false;
    }
    private boolean greeted;
    /** Luta que já começa na segunda fase: sem entrada, com a sala dele desde o início. */
    public void staged() { entityData.set(STAGE, 2); }

    /** Pula para a volta da câmera; a queda e a troca da sala acontecem mesmo assim. */
    public void skipEntrance() {
        if (state() != ENTERING || stateTime >= glide()) return;
        if (!landed()) slam();
        skipTo(glide());
    }

    private void slam() {
        entityData.set(STAGE, 2);
        voice("badalo31_queda", 4f, 1);
        voice("badalo31_mundo", 3.4f, 1);
        scene(BossScene.FALL, position(), Cue.dir(getYRot()), 7);
        scene(BossScene.WORLD, position(), Cue.dir(getYRot()), 1);
        if (level() instanceof ServerLevel sl) splash(sl, position(), getBbWidth(), 90);
    }

    private void speak(String key) {
        for (net.minecraft.world.entity.player.Player p : level().players()) if (p instanceof ServerPlayer sp && distanceTo(sp) < 48) com.ohm.campaign.Journey.say(sp, 3, "ohm.npc.badalo", key);
        voice("badalo31_fala", 2.6f, 1);
    }

    @Override
    protected void arriving() {
        int t = stateTime;
        if (!greeted) {
            greeted = true;
            stage("entrada:" + getId());
            if (briefly()) tear();
        }
        if (!briefly()) {
            if (t == 6) voice("badalo31_longe", 3f, 1);
            if (t == FIRST_LINE) speak("ohm.fala.badalo.chega");
            if (t == RIFT) tear();
            if (t == SECOND_LINE) speak("ohm.fala.badalo.turno");
            if (t == CALL) { voice("badalo26_rachado", 3f, 0.8f); scene(BossScene.TOLL, position(), Cue.dir(getYRot()), 1); }
        }
        if (t >= SLAM && !landed()) slam();
        if (t == NAME) voice("badalo31_nome", 3f, 1);
        if (t < end()) return;
        enter(IDLE, NONE);
        stateTime = 20; // percebe quem está perto no próximo décimo de tick, sem esperar de novo
        guard(24);
    }

    private void tear() {
        voice("badalo31_fenda", 3.4f, 1);
        scene(BossScene.RIFT, position(), Cue.dir(getYRot()), 20);
    }

    /** O corpo cai de {@link #HIGH} blocos, cada vez mais depressa, e encosta em {@link #SLAM}. */
    @Override
    public double drop(float pt) {
        if (state() != ENTERING) return 0;
        float t = stateAge(pt);
        if (t < FALL_AT) return -1;
        double k = Math.min(1, (t - FALL_AT) / (SLAM - FALL_AT));
        return HIGH * (1 - k * k);
    }

    @Override
    public float[] entry(float age) {
        if (age < SLAM) return new float[] {LEAP, 1, 0.5f};
        if (age < SLAM + 20) return new float[] {LEAP, 2, (age - SLAM) / 20};
        if (briefly() || age < SLAM + 24) return null;
        return age < CALL ? new float[] {TOLL, 0, (age - SLAM - 24) / (CALL - SLAM - 24)} : age < CALL + 6 ? new float[] {TOLL, 1, (age - CALL) / 6} : new float[] {TOLL, 2, Math.min(1, (age - CALL - 6) / 24)};
    }

    /** Ferragem acesa agora: ele está de joelhos e ninguém soltou outra nesta queda. */
    public boolean lit(int side) { return state() == BROKEN && !freed(side) && (level().isClientSide ? (entityData.get(LOCKS) & 4) == 0 : !spentLock); }
    @Override public int breakTicks() { return KNEEL; }
    /** Sem a ferragem esquerda o segundo aro não existe, e o golpe acaba mais cedo. */
    @Override public Blow.Beat beat(int a) {
        Blow.Beat b = super.beat(a);
        if (a == MOUTH) b = new Blow.Beat(b.prep(), b.active(), species().beat(a, 0).recover()); // a volta aberta é de quem ficou longe
        return a == BROKEN_TOLL && freed(LEFT) ? new Blow.Beat(b.prep(), WAVE, b.recover()) : b;
    }

    /** Onde está a ferragem com ele ajoelhado, no mundo. */
    public Vec3 fitting(int side) {
        Vec3 f = Cue.dir(getYRot());
        int s = side == RIGHT ? 1 : -1;
        return position().add(f.scale(1.0)).add(-f.z * 1.85 * s, 0.9, f.x * 1.85 * s);
    }

    @Override
    protected float taken(double front) {
        if (state() == BROKEN) return 1.3f;
        if (exposed()) return span() > 0 ? 1.8f : 1.3f;
        if (!late()) { playSound(SoundEvents.SHIELD_BLOCK, 1.2f, 0.5f); teach(0, "ohm.luta.badalo.bronze"); }
        return late() ? 0.6f : 0.45f;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide) return super.hurt(source, amount);
        // Quem ficou longe da boca de bronze vê o interior na volta do sino.
        if (state() == RECOVER && attack() == MOUTH && stateTime <= FAR_INSIDE && source.getEntity() != null && distanceTo(source.getEntity()) > 6) amount *= 2.6f;
        int hit = struck(source);
        boolean ok = super.hurt(source, amount);
        if (ok && hit != 0 && isAlive()) release(source, hit);
        return ok;
    }

    /** O golpe pegou em cheio numa ferragem acesa? Arma, flecha e magia apontada contam; queimadura e área que só passa perto, não. */
    private int struck(DamageSource source) {
        if (!(source.getEntity() instanceof ServerPlayer sp) || source.getDirectEntity() == null) return 0;
        for (int side : new int[] {LEFT, RIGHT}) {
            if (!lit(side)) continue;
            Vec3 at = fitting(side);
            if (source.getDirectEntity() != sp) { // projétil: o caminho dele passa pela ferragem
                Vec3 p = source.getDirectEntity().position(), v = source.getDirectEntity().getDeltaMovement();
                if (AABB.ofSize(at, 2.4, 2.6, 2.4).clip(p.subtract(v), p.add(v.scale(1.5))).isPresent() || p.distanceTo(at) < 1.8) return side;
                continue;
            }
            Vec3 eye = sp.getEyePosition(), look = sp.getLookAngle();
            boolean art = com.ohm.combat.Technique.striking(sp), aimed = AABB.ofSize(at, art ? 1.8 : 2.4, 2.8, art ? 1.8 : 2.4).clip(eye, eye.add(look.scale(art ? 24 : 7))).isPresent();
            Vec3 to = at.subtract(sp.position()).multiply(1, 0, 1);
            if (aimed || !art && to.length() < 2.6 && look.multiply(1, 0, 1).normalize().dot(to.normalize()) > 0.6) return side;
        }
        return 0;
    }

    private void release(DamageSource by, int side) {
        spentLock = true;
        entityData.set(LOCKS, entityData.get(LOCKS) | side | 4);
        voice("badalo26_trava", 2.2f, side == LEFT ? 1f : 0.88f);
        scene(BossScene.LOCK, fitting(side), Cue.dir(getYRot()), 1);
        tell(side == LEFT ? "ohm.luta.badalo.esquerda" : "ohm.luta.badalo.direita");
        if (freed(LEFT) && freed(RIGHT)) turnNow(); // sem freio: a vida que ele tinha continua a mesma
    }

    /** A manivela do campanário puxou a corda: pesa na postura, nunca corta um golpe já anunciado. */
    public void haul() {
        if (exposed() || !roused() || state() == ENTERING || state() == TURNING) return;
        playSound(SoundEvents.CHAIN_BREAK, 2.5f, 0.7f);
        addPosture(64);
    }

    @Override
    protected void enter(int state, int attack) {
        super.enter(state, attack);
        if (state() != BROKEN || level().isClientSide) return;
        spentLock = false;
        entityData.set(LOCKS, entityData.get(LOCKS) & 3);
        teach(1, "ohm.luta.badalo.ajoelha");
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (twist > 0) twist--;
        if (state() != BROKEN || tickCount % 5 != 0 || !(level() instanceof ServerLevel sl)) return;
        for (int side : new int[] {LEFT, RIGHT}) if (lit(side)) {
            Vec3 at = fitting(side);
            sl.sendParticles(ParticleTypes.WAX_ON, at.x, at.y, at.z, 5, 0.25, 0.3, 0.25, 0.4);
        }
    }

    // ------------------------------------------------------------------ o sino solto
    private double span;
    private int spanAt = -1;

    /** Quantos blocos à frente dele o sino está agora, para o desenho: a mesma conta do dano em {@link #swing(ServerLevel, int)}. */
    public double swing(float pt) {
        int a = attack(), st = state();
        if (a == WHIRL) { // no giro a corrente estica para fora, e volta quando ele para
            double k = st == PREP ? Math.max(0, stateAge(pt) / beat(a).prep() * 2 - 1) * 0.6 : st == ACTIVE ? 1 : st == RECOVER ? Math.max(0, 1 - stateAge(pt) / 12) : 0;
            return k * (species().reach(WHIRL) - 2.4);
        }
        if (a != PENDULUM && a != RETURN || st != PREP && st != ACTIVE && st != RECOVER) return 0;
        float t = stateAge(pt);
        double k = a == PENDULUM ? st == PREP ? 0 : st == ACTIVE ? Math.min(1, t / CROSS) : freed(RIGHT) ? Math.max(0, 1 - t / beat(a).recover()) : 1
                : st == PREP ? 1 : st == ACTIVE ? Math.max(0, 1 - t / CROSS) : 0;
        if (k <= 0) return 0;
        if (spanAt != tickCount) {
            spanAt = tickCount;
            span = Cue.lane(level(), this, position(), Cue.dir(getYRot()), species().reach(PENDULUM), way(PENDULUM).half(), heights());
        }
        return k * span;
    }

    @Override
    protected void turned() {
        voice("badalo26_solta", 3.4f, 1);
        scene(BossScene.BELL_FREE, position(), Cue.dir(getYRot()), S);
        tell("ohm.luta.badalo.freio");
    }

    /** A volta sai de onde o sino parou: mesma faixa, mesmo giro. */
    @Override protected void face(Vec3 t) { if (attack() != RETURN || state() == STALK) super.face(t); }

    @Override
    protected void windup(int attack, int left) {
        super.windup(attack, left);
        if (state() != PREP) return;
        if (attack == PENDULUM && left == 14) voice("badalo26_corrente", 2.4f, 1);
        if (attack == RETURN && left == 15) voice("badalo26_corrente", 2.4f, 0.8f);
        if (attack == MOUTH) for (int i = 0; i < 3; i++) // o preparo estica o desenho; o som das fendas estica junto
            if (left == Math.round((18 - 6 * i) * beat(MOUTH).prep() / (float) species().beat(MOUTH, 0).prep())) voice("badalo26_fenda", 2.2f, i == 0 ? 0.84f : i == 1 ? 1 : 1.19f);
        if (attack == BROKEN_TOLL && left == 20) voice("badalo26_rachado", 1.2f, 1.3f);
    }

    @Override
    protected void contact(int attack) {
        if (!(level() instanceof ServerLevel sl)) return;
        switch (attack) {
            case PENDULUM, RETURN -> swing(sl, attack);
            case BROKEN_TOLL -> {
                if (stateTime <= WAVE) wave(sl, attack, stateTime, WAVE);
                if (stateTime == SECOND - 8) voice("onda30_chega", 2.2f, 1.25f); // a segunda se anuncia no meio da primeira: é outro toque de guarda
                if (stateTime == SECOND) { met.clear(); voice("badalo26_rachado", 3f, 0.84f); scene(BossScene.TOLL, position(), Cue.dir(getYRot()), 0.8); }
                if (stateTime > SECOND) wave(sl, attack, stateTime - SECOND, WAVE);
            }
            default -> super.contact(attack);
        }
    }

    /** O sino cruza a faixa rente ao chão, e só fere onde ele está. */
    private void swing(ServerLevel sl, int a) {
        double r = free; // a mesma conta do desenho: perto da parede o sino anda menos no mesmo tempo
        if (stateTime > CROSS) return;
        double lo = r * (stateTime - 1) / CROSS, hi = r * stateTime / CROSS;
        if (a == RETURN) { double k = lo; lo = r - hi; hi = r - k; }
        lane(sl, a, lo - 1, hi + 1);
        if (stateTime == CROSS && a == PENDULUM) {
            Vec3 at = position().add(Cue.dir(getYRot()).scale(free));
            voice("badalo26_chao", 2.8f, 1);
            scene(BossScene.BELL_LAND, at, Cue.dir(getYRot()), 1.4);
        }
    }

    @Override
    protected void release(int attack) {
        super.release(attack);
        Vec3 f = Cue.dir(getYRot());
        if (attack == PENDULUM && level() instanceof ServerLevel sl) free = laneFree(sl, attack);
        if (attack == SHAKE || attack == WHIRL) scene(BossScene.TOLL, position(), f, attack == WHIRL ? 1.1 : 0.6);
        if (attack == PENDULUM || attack == RETURN) scene(BossScene.PENDULUM, position().add(f.scale(attack == RETURN ? free : 0)), attack == RETURN ? f.reverse() : f, free > 0 ? free : species().reach(attack));
        else if (attack == BROKEN_TOLL || attack == TOLL) scene(BossScene.TOLL, position(), f, 1);
        else if (attack == MOUTH) scene(BossScene.MOUTH, position().add(f.scale(getBbWidth() / 2 + 1)).add(0, 2, 0), f, 1.4);
    }

    /** O segundo aro nasce com o primeiro: tracejado, dezoito ticks atrás. */
    @Override
    protected List<Cue> adrift(float pt) {
        if (attack() != BROKEN_TOLL || freed(LEFT) || state() != PREP && state() != ACTIVE) return List.of();
        Blow.Beat b = beat(BROKEN_TOLL);
        float age = stateAge(pt) + (state() == ACTIVE ? b.prep() : 0), contact = b.prep() + SECOND;
        return List.of(new Cue(-cueId(), Cue.Kind.AMBER_RING, age, contact, false, getYRot(), position().add(0, 1.6, 0), species().reach(BROKEN_TOLL), 0, contact + WAVE, way(BROKEN_TOLL).inner(), false));
    }

    @Override
    public Cue cue(float pt) {
        Cue c = super.cue(pt);
        if (c == null) return null;
        if (attack() == BROKEN_TOLL) return new Cue(c.id(), c.kind(), c.age(), c.contact(), true, c.yaw(), c.origin(), c.reach(), c.half(), c.contact() + WAVE, c.inner(), c.low());
        return c;
    }

    /** Boca de bronze: quantas das três fendas já acenderam. */
    @Override public int slits() { return attack() != MOUTH || state() != PREP ? 0 : Math.max(0, Math.min(3, (int) (stateAge(0) - beat(MOUTH).prep() + 24) / 6)); }

    @Override public double[] figure() { return new double[] {5.8 * S, 6.1 * S}; }
    @Override public double[] jaw() { return attack() == MOUTH ? new double[] {1.25 * S, 1.75 * S, 1.5} : new double[] {1.3 * S, 2.0 * S, 1.1}; }
    @Override public double[] back() { return new double[] {5.0 * S, 1.5 * S}; }
    @Override protected ParticleOptions debris() { return ParticleTypes.ELECTRIC_SPARK; }
    @Override protected SoundEvent warning(int a) { return switch (a) { case PENDULUM, RETURN, WHIRL -> OhmSounds.extra("badalo26_corrente"); case LEAP, SHRAPNEL -> OhmSounds.extra("badalo27_voz"); case MOUTH, TOLL, DROP, BROKEN_TOLL -> SoundEvents.BELL_RESONATE; default -> SoundEvents.CHAIN_PLACE; }; }
    @Override protected SoundEvent impact(int a) { return switch (a) { case PENDULUM, RETURN, WHIRL -> OhmSounds.extra("badalo26_pendulo"); case SHAKE -> SoundEvents.BELL_BLOCK; case MOUTH -> OhmSounds.extra("badalo26_boca"); case BROKEN_TOLL -> OhmSounds.extra("badalo26_rachado"); case TOLL, DROP -> SoundEvents.BELL_BLOCK; case ROPE -> OhmSounds.CLAW_WHOOSH.get(); default -> OhmSounds.PILLAR_HIT.get(); }; }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.COPPER_HIT; }
    @Override protected SoundEvent getDeathSound() { return OhmSounds.extra("badalo26_fim"); }
    @Override protected void playStepSound(BlockPos pos, BlockState st) { playSound(SoundEvents.IRON_GOLEM_STEP, 1.2f, 0.6f); }
}
