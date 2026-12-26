package com.ohm.entity;

import com.ohm.combat.Arms;
import com.ohm.combat.Cue;
import com.ohm.combat.Lesson;
import com.ohm.combat.Poised;
import com.ohm.combat.Strikes;
import com.ohm.registry.OhmSounds;
import com.ohm.yard.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Javali do Sulco (0.9.1, orientação 021). Raspa a terra duas vezes, baixa a cabeça, trava a direção e corre até nove
 * blocos. A pergunta da luta: consigo desviá-lo contra a porteira? Por enquanto só existe na Arena do Criador.
 *
 * <p>Usa os sistemas da 0.8.0 sem exceção: {@link Cue} (faixa vermelha), {@link Lesson} (pausa da primeira vez),
 * {@link Strikes} (resposta) e {@link Vigor}. O corpo é baixo, então a faixa é medida na altura dele.</p>
 */
public class Javali extends PathfinderMob implements Lesson.Attacker, Cue.Source, Poised, com.ohm.creature.Studied, com.ohm.creature.Rank.Bearer {
    public static final int IDLE = 0, STALK = 1, PREP = 2, ACTIVE = 3, RECOVER = 4, STUNNED = 5, BROKEN = 6;
    public static final int NONE = 0, BUTT = 1, PLOUGH = 2;
    public static final int[] PREP_T = {0, 16, 26}, OPENING = {0, 16, 24};
    /** Arado: raspa 0–7, raspa 8–15, baixa a cabeça 16–17, trava no 18, parte no 26. */
    public static final int LOCK_AT = 18;
    public static final double RANGE = 9;
    private static final double SPEED = 0.62, HALF = 0.85;
    public static final int BUTT_ACTIVE = 4, BREAK_TICKS = 34;
    private static final int RUN_MAX = (int) Math.ceil(RANGE / SPEED) + 2;
    public static final int[] COOL = {0, 34, 70};
    public static final float[] DAMAGE = {0, 5, 10};
    public static final float HEALTH = 72;
    /** Alturas da faixa: acima do degrau que ele sobe e no alto do dorso. */
    private static final double[] HEIGHTS = {1.1, 1.4};
    public static final float MAX_POSTURE = 90;

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Javali.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK = SynchedEntityData.defineId(Javali.class, EntityDataSerializers.INT);
    /** {número do estado, parado, idade}: cada lado conta com o próprio relógio, como no Rastejante. */
    private static final EntityDataAccessor<Integer> CLOCK = SynchedEntityData.defineId(Javali.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> POSTURE = SynchedEntityData.defineId(Javali.class, EntityDataSerializers.FLOAT);
    private static final int AGE = 1023, HELD = 1 << 10;

    private final int[] cooldown = new int[3];
    private int stateTime, stateSeq, clockStart, sinceHit = 999, only, row, away;
    private boolean clockHeld, landed, passive;
    private float regen = 0.3f;
    private double run, gone;
    private Vec3 dir = Vec3.ZERO, last = Vec3.ZERO;
    private ServerPlayer prey;

    public Javali(EntityType<? extends Javali> type, Level level) {
        super(type, level);
        xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.ARMOR, 2).add(Attributes.STEP_HEIGHT, 1.0);
    }

    /** @param only 0 luta normal, {@link #BUTT} ou {@link #PLOUGH} para repetir um golpe; @param passive não reage */
    public void asTrial(int only, boolean passive) {
        this.only = only > PLOUGH ? 0 : only;
        this.passive = passive;
        setPersistenceRequired();
        cooldown[PLOUGH] = 30;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(STATE, IDLE).define(ATTACK, NONE).define(CLOCK, 0).define(POSTURE, 0f);
    }

    // ------------------------------------------------------------------ leitura
    @Override public int state() { return entityData.get(STATE); }
    public int attack() { return entityData.get(ATTACK); }
    @Override public float posture() { return entityData.get(POSTURE); }
    @Override public float maxPosture() { return MAX_POSTURE; }
    @Override public boolean exposed() { int s = state(); return s == STUNNED || s == BROKEN; }
    @Override public com.ohm.creature.Species species() { return com.ohm.creature.Creatures.of(com.ohm.creature.Creatures.BOAR); }
    @Override public int showing() { int s = state(); return s == PREP || s == ACTIVE ? attack() : NONE; }
    @Override public boolean opened() { return exposed(); }
    @Override public com.ohm.creature.Rank rank() { return com.ohm.creature.Rank.ELITE; }
    @Override public boolean roused() { return state() != IDLE; }
    @Override public void postureRegen(float perTick) { regen = perTick; }

    public float stateAge(float pt) {
        if (!level().isClientSide) return stateTime + pt;
        int p = entityData.get(CLOCK);
        return (p & HELD) != 0 ? p & AGE : tickCount - clockStart + pt;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (CLOCK.equals(key) && level().isClientSide) clockStart = tickCount - (entityData.get(CLOCK) & AGE);
    }

    private void clock(boolean hold) {
        clockHeld = hold;
        entityData.set(CLOCK, stateSeq << 11 | (hold ? HELD : 0) | Math.min(AGE, stateTime));
    }

    private void enter(int state, int attack) {
        stateTime = 0;
        landed = false;
        entityData.set(STATE, state);
        entityData.set(ATTACK, attack);
        stateSeq = stateSeq + 1 & 0xFFFFF;
        clock(false);
    }

    /** 0.10.16: no ar o golpe em preparo se perde e o relógio para; a postura quebrada continua quebrada. */
    @Override
    public void aloft(boolean up) {
        getNavigation().stop();
        if (state() != BROKEN) enter(RECOVER, NONE);
        clock(up);
    }

    /** 0.10.17: presa por um golpe sólido, ou solta para agir. */
    @Override
    public void stagger(boolean on) {
        if (exposed()) return;
        getNavigation().stop();
        if (on) enter(RECOVER, NONE);
        else if (state() == RECOVER && attack() == NONE) enter(STALK, NONE);
    }
    @Override public void guard(int ticks) { for (int i = 0; i < cooldown.length; i++) cooldown[i] = Math.max(cooldown[i], ticks); }

    @Override
    public int sinceWindup() { return state() == ACTIVE ? stateTime + PREP_T[attack()] : stateTime; }

    /** Só o Arado tem sinal: a Cabeçada é comum, e a guarda a segura. */
    @Override
    public Cue cue(float pt) {
        int s = state();
        if (attack() != PLOUGH || s != PREP && s != ACTIVE) return null;
        float prep = PREP_T[PLOUGH], age = stateAge(pt) + (s == ACTIVE ? prep : 0);
        double done = s == ACTIVE ? Math.min(RANGE, (age - prep) * SPEED) : 0;
        int id = getId() * 4096 + (entityData.get(CLOCK) >> 11 & 4095);
        return new Cue(id, Cue.Kind.RED, age, prep, age >= LOCK_AT, getYRot(), getPosition(pt), RANGE - done + 0.8, HALF, prep + RUN_MAX);
    }

    @Override public double[] jaw() { return new double[] {0.8, 1.3, 0.4}; }
    @Override public double[] back() { return new double[] {1.55, 1.0}; }
    @Override public double[] heights() { return HEIGHTS; }

    // ------------------------------------------------------------------ IA
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (Lesson.holds(this)) {
            getNavigation().stop();
            setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
            clock(true);
            return;
        }
        if (clockHeld) clock(false);
        if (com.ohm.combat.Control.holds(this)) { getNavigation().stop(); return; } // 0.10.17: entre um golpe e outro da mesma cadeia
        stateTime++;
        sinceHit++;
        for (int i = 0; i < cooldown.length; i++) if (cooldown[i] > 0) cooldown[i]--;
        if (sinceHit > 60 && posture() > 0 && state() != BROKEN) entityData.set(POSTURE, Math.max(0, posture() - regen));
        if (prey != null && (!prey.isAlive() || prey.isSpectator() || prey.isCreative() || distanceTo(prey) > 34)) prey = null;
        switch (state()) {
            case IDLE -> idle();
            case STALK -> stalk();
            case PREP -> prep();
            case ACTIVE -> active();
            case RECOVER, STUNNED -> { if (stateTime >= OPENING[Math.max(BUTT, attack())]) rested(); }
            case BROKEN -> { if (stateTime >= BREAK_TICKS) { entityData.set(POSTURE, MAX_POSTURE * 0.4f); enter(STALK, NONE); } }
            default -> enter(IDLE, NONE);
        }
    }

    /** Depois da cabeçada ele se afasta para ter corrida; depois do arado, volta andando. */
    private void rested() {
        away = attack() == BUTT ? 34 : 0;
        enter(STALK, NONE);
    }

    private void idle() {
        getNavigation().stop();
        if (passive || stateTime < 20 || tickCount % 10 != 0) return;
        Player p = level().getNearestPlayer(this, 32);
        if (!(p instanceof ServerPlayer sp) || sp.isCreative()) return;
        prey = sp;
        playSound(SoundEvents.HOGLIN_ANGRY, 1.2f, 0.9f);
        enter(STALK, NONE);
    }

    private void stalk() {
        if (prey == null) { enter(IDLE, NONE); return; }
        setTarget(prey);
        getLookControl().setLookAt(prey, 30, 30);
        double d = distanceTo(prey);
        if (away > 0) {
            away--;
            if (d < 6.5) {
                if (tickCount % 5 == 0) {
                    Vec3 to = position().add(position().subtract(prey.position()).multiply(1, 0, 1).normalize().scale(5));
                    getNavigation().moveTo(to.x, to.y, to.z, 1.35);
                }
                return;
            }
        }
        boolean plough = only != BUTT && cooldown[PLOUGH] == 0 && row < 2 || only == PLOUGH && cooldown[PLOUGH] == 0;
        if (plough && d > 3.6 && d < RANGE + 0.5) {
            Vec3 to = prey.position().subtract(position()).multiply(1, 0, 1).normalize();
            if (Cue.lane(level(), this, position(), to, 3, HALF, HEIGHTS) >= 2.9) { row++; start(PLOUGH); return; } // cabe uma corrida
        }
        if (only == PLOUGH && d < 4) { away = 30; return; }
        if (only != PLOUGH && d < 2.5 && cooldown[BUTT] == 0 && hasLineOfSight(prey)) { row = 0; start(BUTT); return; }
        if (tickCount % 5 == 0) getNavigation().moveTo(prey, d > 9 ? 1.3 : 1.0);
        if (tickCount % 60 == 0) playSound(SoundEvents.HOGLIN_AMBIENT, 0.8f, 0.9f);
    }

    private void start(int attack) {
        getNavigation().stop();
        cooldown[attack] = COOL[attack] + PREP_T[attack];
        enter(PREP, attack);
        if (prey != null) face(prey.position());
        if (attack == BUTT) playSound(SoundEvents.HOGLIN_ANGRY, 1.1f, 1.35f);
    }

    private void face(Vec3 t) { turn((float) (Mth.atan2(t.z - getZ(), t.x - getX()) * Mth.RAD_TO_DEG) - 90f); }

    private void turn(float yaw) {
        setYRot(yaw);
        yBodyRot = yHeadRot = yaw;
    }

    private void prep() {
        int a = attack(), left = PREP_T[a] - stateTime;
        if (a == PLOUGH) {
            if (stateTime < LOCK_AT && prey != null) face(prey.position());
            if (stateTime == 2 || stateTime == 10) playSound(OhmSounds.CRAWLER_SCRATCH.get(), 1.3f, stateTime == 2 ? 0.75f : 0.85f);
            // Duas raspadas, uma de cada dianteira (movimento "prepara"): o barro sai da pata enquanto ela puxa para trás.
            if (stateTime >= 4 && stateTime <= 6) dust(0.45 - (stateTime - 4) * 0.2, 0.31, 5);
            if (stateTime >= 12 && stateTime <= 14) dust(0.45 - (stateTime - 12) * 0.2, -0.31, 5);
            if (stateTime == LOCK_AT) {
                turn(Cue.netYaw(getYRot()));
                playSound(SoundEvents.HOGLIN_ANGRY, 1.6f, 0.6f); // ronco grave: travou
            }
            if (stateTime >= 2 && left > 4 && prey != null && distanceTo(prey) < 11 && Lesson.begin(prey, this, Lesson.Topic.VERMELHO)) return;
        } else if (stateTime < PREP_T[a] - 4 && prey != null) face(prey.position());
        if (stateTime < PREP_T[a]) return;
        dir = Cue.dir(getYRot());
        if (a == PLOUGH) {
            run = Cue.lane(level(), this, position(), dir, RANGE, HALF, HEIGHTS);
            gone = 0;
            last = position();
            playSound(SoundEvents.HOGLIN_ATTACK, 1.5f, 0.8f);
        }
        enter(ACTIVE, a);
    }

    private void active() {
        if (attack() == BUTT) {
            if (!landed) hit(BUTT, 1.3, 55);
            if (stateTime >= BUTT_ACTIVE) enter(RECOVER, BUTT);
            return;
        }
        gone += position().subtract(last).multiply(1, 0, 1).length();
        last = position();
        if (!landed) hit(PLOUGH, 0.9, 65);
        if (tickCount % 3 == 0) { playSound(SoundEvents.HOGLIN_STEP, 1.0f, 0.8f); dust(-0.5, (stateTime / 3 & 1) == 0 ? 0.31 : -0.31, 4); }
        // O primeiro obstáculo encerra a corrida: a porteira do pátio parte, o resto segura.
        if (stateTime > 1 && (horizontalCollision || gone >= run - getBbWidth() / 2 - 0.1 && run < RANGE - 0.01)) {
            setDeltaMovement(Vec3.ZERO);
            boolean gate = level() instanceof ServerLevel sl && Arena.breakGate(sl, this, dir);
            playSound(gate ? SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR : OhmSounds.CRAWLER_STUN.get(), 1.4f, 0.9f);
            enter(STUNNED, PLOUGH);
            return;
        }
        if (gone >= RANGE || stateTime >= RUN_MAX) {
            setDeltaMovement(getDeltaMovement().multiply(0.2, 1, 0.2));
            enter(RECOVER, PLOUGH);
            return;
        }
        setDeltaMovement(dir.x * SPEED, getDeltaMovement().y, dir.z * SPEED);
    }

    private void hit(int a, double reach, double cone) {
        Vec3 fwd = Cue.dir(getYRot());
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(reach), e -> e != this && !(e instanceof Javali) && !(e instanceof Survivor))) {
            Vec3 to = e.position().subtract(position()).multiply(1, 0, 1);
            if (to.length() - getBbWidth() / 2 > reach || Math.toDegrees(Math.acos(Mth.clamp(to.normalize().dot(fwd), -1, 1))) > cone) continue;
            // Nada se machuca atrás de madeira ou pedra: a linha é medida na altura do corpo dele.
            Vec3 from = position().add(0, HEIGHTS[0], 0);
            if (level().clip(new ClipContext(from, new Vec3(e.getX(), from.y, e.getZ()), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) continue;
            landed = true;
            double push = a == PLOUGH ? 1.2 : 0.6;
            if (e instanceof ServerPlayer sp) {
                Strikes.Result r = Strikes.resolve(sp, this, false, a == PLOUGH, 4, 5);
                Strikes.feedback(sp, r, this);
                if (r == Strikes.Result.DODGED || r == Strikes.Result.PERFECT_DODGE || r == Strikes.Result.BLOCKED) continue;
                if (sp.hurt(Strikes.piercing(this), DAMAGE[a] * Strikes.penalty(sp, r, false))) shove(sp, push);
            } else if (e.hurt(damageSources().mobAttack(this), DAMAGE[a])) shove(e, push);
        }
    }

    private void shove(LivingEntity e, double push) {
        Vec3 k = e.position().subtract(position()).multiply(1, 0, 1).normalize().scale(push * com.ohm.equip.Suits.steady(e));
        e.push(k.x, 0.25 * push, k.z);
        e.hurtMarked = true;
    }

    /** Barro jogado para trás por uma pata. @param ahead blocos à frente do meio do corpo; @param right blocos para a direita dele */
    private void dust(double ahead, double right, int n) {
        if (!(level() instanceof ServerLevel sl)) return;
        BlockState g = level().getBlockState(blockPosition().below());
        BlockParticleOption mud = new BlockParticleOption(ParticleTypes.BLOCK, g.isAir() ? Blocks.ROOTED_DIRT.defaultBlockState() : g);
        Vec3 f = Cue.dir(getYRot());
        double x = getX() + f.x * ahead - f.z * right, z = getZ() + f.z * ahead + f.x * right;
        for (int i = 0; i < n; i++) // contagem 0: os três valores seguintes são a direção
            sl.sendParticles(mud, x, getY() + 0.1, z, 0, -f.x + (random.nextDouble() - 0.5) * 0.5, 0.5, -f.z + (random.nextDouble() - 0.5) * 0.5, 0.25);
    }

    @Override
    public void restartWindup() { if (state() == PREP) start(attack()); }

    // ------------------------------------------------------------------ dano e postura
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isInvulnerableTo(source)) return super.hurt(source, amount);
        if (com.ohm.combat.Manifest.caught(this, source, amount)) return false; // 0.10.8: o golpe parou no ar
        float mult = 1, posture = 4;
        if (source.getEntity() instanceof ServerPlayer sp) {
            Vec3 to = sp.position().subtract(position()).multiply(1, 0, 1).normalize();
            double front = Cue.dir(getYRot()).dot(to);
            if (exposed()) mult = front < 0.5 ? 1.6f : 1.25f; // aberto: o flanco rende mais
            else if (front > 0.6) mult = 0.75f;               // testa dura
            Arms.Profile arm = Arms.of(sp.getMainHandItem());
            if (arm != null) posture = com.ohm.equip.Fittings.posture(sp, this, arm);
            if (!passive && prey == null) { prey = sp; if (state() == IDLE) enter(STALK, NONE); }
        }
        sinceHit = 0;
        boolean ok = super.hurt(source, amount * mult);
        if (ok && isAlive()) addPosture(posture);
        return ok;
    }

    @Override
    public void addPosture(float amount) {
        if (state() == BROKEN || level().isClientSide) return;
        sinceHit = 0;
        float p = posture() + amount;
        entityData.set(POSTURE, Math.min(MAX_POSTURE, p));
        if (p < MAX_POSTURE) return;
        getNavigation().stop();
        setDeltaMovement(Vec3.ZERO);
        level().playSound(null, blockPosition(), OhmSounds.POSTURE_BREAK.get(), SoundSource.HOSTILE, 1.6f, 0.9f);
        enter(BROKEN, NONE);
    }

    @Override
    public void interrupt() {
        if (level().isClientSide || !winding() || attack() == PLOUGH) return;
        enter(RECOVER, attack());
        playSound(SoundEvents.HOGLIN_HURT, 1.0f, 1.2f);
    }

    @Override public void knockback(double s, double x, double z) { if (state() != ACTIVE) super.knockback(s, x, z); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.HOGLIN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.HOGLIN_DEATH; }
    @Override protected void playStepSound(BlockPos pos, BlockState st) { playSound(SoundEvents.HOGLIN_STEP, 0.3f, 1.0f); }
    @Override public boolean removeWhenFarAway(double d) { return false; }
}
