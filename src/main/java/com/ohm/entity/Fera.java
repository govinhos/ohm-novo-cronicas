package com.ohm.entity;

import com.ohm.combat.Arms;
import com.ohm.combat.Cue;
import com.ohm.combat.Lesson;
import com.ohm.combat.Poised;
import com.ohm.combat.Strikes;
import com.ohm.creature.Blow;
import com.ohm.creature.Studied;
import com.ohm.registry.OhmSounds;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * O que toda criatura comum repete (0.9.5): relógio sincronizado, postura, pausa da lição, contato por {@link Strikes} e
 * abertura. A espécie só escolhe o golpe e diz como cada um acontece; tempos, dano e alcance vêm de {@link #species()}.
 * O Javali e o Rastejante são anteriores a esta classe e continuam com o próprio código.
 */
public abstract class Fera extends PathfinderMob implements Lesson.Attacker, Cue.Source, Poised, Studied, com.ohm.creature.Rank.Bearer {
    public static final int IDLE = 0, STALK = 1, PREP = 2, ACTIVE = 3, RECOVER = 4, STUNNED = 5, BROKEN = 6;
    /** 0.10.26: o chefe muda de fase. Dura {@link #TURN} ticks e não tem golpe. */
    public static final int TURNING = 7, TURN = 20;
    /** 0.10.31: a criatura entra em cena. Não tem golpe, não procura ninguém e só sai por conta própria ({@link #arriving}). */
    public static final int ENTERING = 8;
    /** 0.10.34: o golpe que encerra a luta ({@link Palco#finish}). */
    public static final int FINISHING = 9;
    public static final int NONE = 0, BREAK_TICKS = 34;

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Fera.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK = SynchedEntityData.defineId(Fera.class, EntityDataSerializers.INT);
    /** {número do estado, parado, idade}: cada lado conta com o próprio relógio. */
    private static final EntityDataAccessor<Integer> CLOCK = SynchedEntityData.defineId(Fera.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> POSTURE = SynchedEntityData.defineId(Fera.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> CRACK = SynchedEntityData.defineId(Fera.class, EntityDataSerializers.BOOLEAN);
    private static final int AGE = 1023, HELD = 1 << 10;

    /** Espera de cada golpe, pelo número dele. */
    protected final int[] cooldown = new int[32];
    protected int stateTime, only;
    protected boolean landed, passive;
    protected ServerPlayer prey;
    private int stateSeq, clockStart, sinceHit = 999;
    private boolean clockHeld;
    private float regen = 0.3f;

    protected Fera(EntityType<? extends Fera> type, Level level) {
        super(type, level);
        xpReward = 0;
        if (!level.isClientSide) species().shape(this);
    }

    // ------------------------------------------------------------------ o que a espécie decide
    /** Parada, sem ter visto ninguém. */
    protected abstract void idle();
    /** Já escolheu alguém: aproxima, espera ou chama {@link #start}. {@code prey} nunca é nulo aqui. */
    protected abstract void stalk();
    /** Um tick de preparo, antes da virada para o contato. */
    protected abstract void windup(int attack, int left);
    /** Primeiro tick do contato. */
    protected abstract void release(int attack);
    /** Um tick de contato. */
    protected abstract void contact(int attack);
    /** Recuperação terminada: o que ela faz em seguida. */
    protected void rested(int attack) {}
    /** Ticks parada depois de um aparo. */
    protected int parried(int attack) { return beat(attack).recover(); }
    /** Postura que um aparo tira dela. */
    protected float riposte(int attack) { return 40; }
    /** Ticks caída com a postura quebrada. */
    public int breakTicks() { return BREAK_TICKS; }
    /** 0.10.26: papel de chefe neste encontro; o golpe anunciado sempre termina. */
    public boolean firm() { return false; }
    /** Ticks da transformação, iguais nos dois lados, e um tick dela. */
    public int turnTicks() { return TURN; }
    protected void turning(int t) {}
    /** Um tick da entrada em cena; {@code stateTime} é a idade dela. */
    protected void arriving() { enter(IDLE, NONE); }
    /** Um tick do golpe final. */
    protected void finishing() { enter(STALK, NONE); }
    /** A transformação terminou. */
    protected void risen() { enter(STALK, NONE); }
    /** Quanto o dano muda pelo lado de onde vem e pela abertura. @param front 1 de frente, −1 pelas costas */
    protected float taken(double front) { return exposed() ? 1.6f : 1; }

    /** Dano que de fato entra, depois do lado e da abertura. */
    protected float bear(DamageSource source, float amount) { return amount; }

    /** @param only 0 luta normal, ou o número do golpe que se repete; @param passive não reage */
    public void asTrial(int only, boolean passive) {
        this.only = species().blow(only) == null ? 0 : only;
        this.passive = passive;
        setPersistenceRequired();
    }

    // ------------------------------------------------------------------ leitura
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(STATE, IDLE).define(ATTACK, NONE).define(CLOCK, 0).define(POSTURE, 0f).define(CRACK, false);
    }

    @Override public int state() { return entityData.get(STATE); }
    public int attack() { return entityData.get(ATTACK); }
    public Blow.Beat beat(int attack) { return species().beat(attack, 0); }
    @Override public float posture() { return entityData.get(POSTURE); }
    @Override public float maxPosture() { return species().posture(); }
    @Override public boolean exposed() { int s = state(); return s == STUNNED || s == BROKEN; }
    @Override public int showing() { return winding() ? attack() : NONE; }
    @Override public boolean opened() { return exposed(); }
    @Override public boolean committed() { int s = state(); return firm() && (s == PREP || s == ACTIVE || s == TURNING || s == ENTERING || s == FINISHING); }
    @Override public boolean cracked() { return entityData.get(CRACK); }
    @Override public com.ohm.creature.Rank rank() { return com.ohm.creature.Rank.COMMON; }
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

    /** Número que muda a cada preparo: é o que diferencia um aviso do seguinte. */
    protected int cueId() { return getId() * 4096 + (entityData.get(CLOCK) >> 11 & 4095); }

    private void clock(boolean hold) {
        clockHeld = hold;
        entityData.set(CLOCK, stateSeq << 11 | (hold ? HELD : 0) | Math.min(AGE, stateTime));
    }

    protected void enter(int state, int attack) {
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
        if (committed()) return;
        getNavigation().stop();
        if (state() != BROKEN) enter(RECOVER, NONE);
        clock(up);
    }

    /** 0.10.47: o peso tira do chefe o golpe que ele ainda preparava. O que já saiu, a virada, a entrada e o golpe final seguem. */
    @Override
    public boolean uproot() {
        int s = state();
        if (!firm()) { if (committed()) return false; aloft(true); return true; }
        if (s == ACTIVE || s >= BROKEN || !isAlive()) return false;
        getNavigation().stop();
        setDeltaMovement(Vec3.ZERO);
        if (s != RECOVER || attack() != NONE) enter(RECOVER, NONE);
        clock(true);
        return true;
    }

    /** 0.10.17: presa por um golpe sólido, ou solta para agir. */
    @Override
    public void stagger(boolean on) {
        if (exposed() || committed()) return;
        getNavigation().stop();
        if (on) enter(RECOVER, NONE);
        else if (state() == RECOVER && attack() == NONE) enter(STALK, NONE);
    }
    @Override public void guard(int ticks) { for (int i = 0; i < cooldown.length; i++) cooldown[i] = Math.max(cooldown[i], ticks); }

    /** Pula para outro ponto do estado atual, nos dois lados. */
    protected void skipTo(int ticks) {
        stateTime = ticks;
        clock(false);
    }

    @Override public int sinceWindup() { return state() == ACTIVE ? stateTime + beat(attack()).prep() : stateTime; }
    @Override public void restartWindup() { if (state() == PREP) start(attack()); }

    // ------------------------------------------------------------------ ciclo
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
        boolean sworn = committed();
        if (sworn) setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0); // o que vier de fora não desloca o golpe; o avanço dele se escreve logo abaixo
        else if (com.ohm.combat.Control.holds(this)) { getNavigation().stop(); return; } // 0.10.17: entre um golpe e outro da mesma cadeia
        stateTime++;
        sinceHit++;
        for (int i = 0; i < cooldown.length; i++) if (cooldown[i] > 0) cooldown[i]--;
        if (sinceHit > 60 && posture() > 0 && state() != BROKEN && !cracked()) entityData.set(POSTURE, Math.max(0, posture() - regen));
        if (prey != null && (!prey.isAlive() || prey.isSpectator() || prey.isCreative() || distanceTo(prey) > species().territory() + 6)) prey = null;
        int a = attack();
        switch (state()) {
            case IDLE -> { getNavigation().stop(); idle(); }
            case STALK -> {
                if (prey == null) { enter(IDLE, NONE); return; }
                setTarget(prey);
                getLookControl().setLookAt(prey, 30, 30);
                stalk();
            }
            case PREP -> {
                int prep = beat(a).prep();
                windup(a, prep - stateTime);
                if (state() == PREP && !Lesson.holds(this) && stateTime >= prep) { enter(ACTIVE, a); release(a); }
            }
            case ACTIVE -> {
                contact(a);
                if (state() == ACTIVE && stateTime >= beat(a).active()) enter(RECOVER, a);
            }
            case RECOVER, STUNNED -> {
                int wait = state() == STUNNED ? parried(a) : Math.max(12, beat(a).recover());
                if (stateTime >= wait) { enter(STALK, NONE); rested(a); }
            }
            case BROKEN -> { if (stateTime >= breakTicks()) { entityData.set(POSTURE, maxPosture() * rest()); enter(STALK, NONE); } }
            case TURNING -> { getNavigation().stop(); turning(stateTime); if (stateTime >= turnTicks()) risen(); }
            case ENTERING -> { getNavigation().stop(); arriving(); }
            case FINISHING -> { getNavigation().stop(); finishing(); }
            default -> enter(IDLE, NONE);
        }
    }

    /** Procura alguém dentro do território. Devolve verdadeiro no tick em que percebe. */
    protected boolean notice() {
        if (passive || stateTime < 20 || tickCount % 10 != 0) return false;
        Player p = level().getNearestPlayer(this, species().territory());
        if (!(p instanceof ServerPlayer sp) || sp.isCreative()) return false;
        prey = sp;
        enter(STALK, NONE);
        return true;
    }

    protected void start(int attack) {
        getNavigation().stop();
        cooldown[attack] = species().blow(attack).cool() + beat(attack).prep();
        enter(PREP, attack);
        if (prey != null) face(prey.position());
    }

    protected boolean ready(int attack) { return cooldown[attack] == 0 && (only == 0 || only == attack); }

    protected void face(Vec3 t) {
        float yaw = (float) (Mth.atan2(t.z - getZ(), t.x - getX()) * Mth.RAD_TO_DEG) - 90f;
        setYRot(yaw);
        yBodyRot = yHeadRot = yaw;
    }

    /** O corpo acompanha a direção do golpe mesmo parado; o controle padrão deixaria até 75 graus de atraso no cliente. */
    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override public void clientTick() { Fera.this.yBodyRot = Fera.this.getYRot(); }
        };
    }

    // ------------------------------------------------------------------ investida (Dorso e Quebra-Rodas)
    protected enum Run { ON, WALL, END }
    private double run, gone;
    private Vec3 from = Vec3.ZERO;

    /** Mede o trecho livre da investida, com a mesma conta da faixa vermelha. */
    protected void launch(double reach, double half) {
        run = Cue.lane(level(), this, position(), Cue.dir(getYRot()), reach, half, heights());
        gone = 0;
        from = position();
    }

    protected double gone() { return gone; }
    /** O mesmo, contando o tick que {@link #charge} ainda vai somar. */
    protected double walked() { return gone + position().subtract(from).multiply(1, 0, 1).length(); }

    /** Um tick de corrida em linha reta: segue, bateu em alguma coisa ou chegou ao fim. */
    protected Run charge(double reach, double speed) {
        gone += position().subtract(from).multiply(1, 0, 1).length();
        from = position();
        if (stateTime > 1 && (horizontalCollision || run < reach - 0.01 && gone >= run - getBbWidth() / 2 - 0.1)) {
            setDeltaMovement(Vec3.ZERO);
            return Run.WALL;
        }
        if (gone >= reach) {
            setDeltaMovement(getDeltaMovement().multiply(0.2, 1, 0.2));
            return Run.END;
        }
        Vec3 d = Cue.dir(getYRot());
        double v = Math.min(speed, Math.max(0.05, reach - gone)); // 0.10.41: o último tick anda só o que falta, então a corrida acaba onde a faixa acaba
        setDeltaMovement(d.x * v, getDeltaMovement().y, d.z * v);
        return Run.ON;
    }

    /** Faixa de uma investida: durante a corrida, só o que ainda falta percorrer. */
    protected Cue chargeCue(float pt, double reach, double half, int lock, double speed) {
        float prep = beat(attack()).prep(), age = stateAge(pt) + (state() == ACTIVE ? prep : 0);
        double done = Math.min(reach, Math.max(0, age - prep) * speed);
        return new Cue(cueId(), Cue.Kind.RED, age, prep, age >= prep - lock, getYRot(), getPosition(pt), reach - done + 0.8, half, prep + beat(attack()).active());
    }

    /** Sinal de um golpe azul: além do gesto de aparar, o alcance real no chão, com o avanço que ainda falta. */
    protected Cue blueCue(float pt, double half, double advance) {
        float prep = beat(attack()).prep(), age = stateAge(pt) + (state() == ACTIVE ? prep : 0);
        return new Cue(cueId(), Cue.Kind.BLUE, age, prep, com.ohm.combat.Lunge.locked(age, prep), getYRot(), getPosition(pt),
                getBbWidth() / 2 + species().reach(attack()) + com.ohm.combat.Lunge.rest(age, prep, advance), half, prep + 2);
    }

    /** Contato de um golpe à frente. Cada pessoa é resolvida uma vez, e nada se machuca atrás de uma parede. */
    protected void hit(int a, double cone, double push, double height) {
        double reach = species().reach(a);
        Vec3 fwd = Cue.dir(getYRot());
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(reach), e -> e != this && e.getType() != getType() && !(e instanceof Survivor))) {
            Vec3 to = e.position().subtract(position()).multiply(1, 0, 1);
            if (to.length() - getBbWidth() / 2 > reach || Math.toDegrees(Math.acos(Mth.clamp(to.normalize().dot(fwd), -1, 1))) > cone) continue;
            Vec3 from = position().add(0, height, 0);
            if (level().clip(new ClipContext(from, new Vec3(e.getX(), from.y, e.getZ()), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) continue;
            landed = true;
            if (strike(e, a, push)) return;
        }
    }

    /** O golpe alcançou alguém: defesa, dano e empurrão. Verdadeiro se foi aparado, e aí o contato termina. */
    protected boolean strike(LivingEntity e, int a, double push) {
        Blow.Sign sign = species().blow(a).sign();
        boolean blue = sign == Blow.Sign.BLUE;
        float damage = species().damage(a);
        if (!(e instanceof ServerPlayer sp)) {
            if (e.hurt(damageSources().mobAttack(this), damage)) shove(e, push);
            return false;
        }
        Strikes.Result r = Strikes.resolve(sp, this, blue, sign == Blow.Sign.RED || sign == Blow.Sign.SPOT, blue ? 4 + com.ohm.combat.Lunge.late(stateTime) : 4, 5);
        Strikes.feedback(sp, r, this);
        if (r == Strikes.Result.PARRIED) {
            addPosture(riposte(a));
            if (firm()) { answered(a); return false; } // o aparo protege quem o fez; o golpe segue para os outros e a abertura vem no fim dele
            if (state() != BROKEN) enter(STUNNED, a);
            return true;
        }
        if (r == Strikes.Result.DODGED || r == Strikes.Result.PERFECT_DODGE || r == Strikes.Result.BLOCKED) return false;
        // Quem errou a defesa não leva um segundo golpe inevitável.
        if (blue) for (int i = 1; i < cooldown.length; i++) cooldown[i] = Math.max(cooldown[i], firm() ? 24 : 45);
        if (sp.hurt(Strikes.piercing(this), damage * Strikes.penalty(sp, r, blue))) shove(sp, push);
        return false;
    }

    /** Um chefe foi aparado no meio do golpe. */
    protected void answered(int attack) {}

    protected void shove(LivingEntity e, double push) {
        Vec3 k = e.position().subtract(position()).multiply(1, 0, 1).normalize().scale(push * com.ohm.equip.Suits.steady(e));
        e.push(k.x, 0.25 * push, k.z);
        e.hurtMarked = true;
    }

    // ------------------------------------------------------------------ dano e postura
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isInvulnerableTo(source)) return super.hurt(source, amount);
        if (com.ohm.combat.Manifest.caught(this, source, amount)) return false; // 0.10.8: o golpe parou no ar
        float mult = 1, posture = 4;
        if (source.getEntity() instanceof ServerPlayer sp) {
            Vec3 to = sp.position().subtract(position()).multiply(1, 0, 1).normalize();
            mult = taken(Cue.dir(getYRot()).dot(to));
            Arms.Profile arm = Arms.of(sp.getMainHandItem());
            // 0.10.26: habilidade traz a própria postura; no chefe a da arma não entra outra vez por cima dela.
            if (firm() && com.ohm.combat.Technique.striking(sp)) posture = 1;
            else if (arm != null) posture = com.ohm.equip.Fittings.posture(sp, this, arm);
            if (!passive && prey == null && !committed()) { prey = sp; if (state() == IDLE) enter(STALK, NONE); }
        }
        sinceHit = 0;
        boolean ok = super.hurt(source, bear(source, amount * mult));
        if (ok && isAlive()) addPosture(firm() ? posture * 0.75f : posture); // 0.10.31: num chefe quem quebra a postura é o aparo; o corte ajuda
        return ok;
    }

    @Override
    public void addPosture(float amount) {
        if (state() == BROKEN || state() == TURNING || state() == ENTERING || state() == FINISHING || level().isClientSide) return;
        sinceHit = 0;
        float p = posture() + amount;
        entityData.set(POSTURE, Math.min(maxPosture(), p));
        if (p < maxPosture()) return;
        if (committed()) { // uma quebra só, guardada até o golpe acabar
            if (cracked()) return;
            entityData.set(CRACK, true);
            level().playSound(null, blockPosition(), OhmSounds.extra("chefe26_fissura"), SoundSource.HOSTILE, 1.8f, 1.0f);
            return;
        }
        collapse();
    }

    /** A fissura se paga na abertura que já veio: não vira uma segunda queda. */
    protected void mend() { entityData.set(CRACK, false); entityData.set(POSTURE, maxPosture() * rest()); }
    /** Quanto da postura já vem gasta depois de uma quebra. Chefe volta quase inteiro. */
    private float rest() { return firm() ? 0.15f : 0.4f; }

    protected void collapse() {
        entityData.set(CRACK, false);
        getNavigation().stop();
        setDeltaMovement(Vec3.ZERO);
        level().playSound(null, blockPosition(), OhmSounds.POSTURE_BREAK.get(), SoundSource.HOSTILE, 1.6f, 1.0f);
        getPersistentData().putBoolean(com.ohm.equip.Spoils.BROKE, true);
        enter(BROKEN, NONE);
        com.ohm.combat.Breach.opened(this);
    }

    /** 0.10.51: em quantos ticks sai o golpe em preparo, ou −1 se não há um que a arma encontre. O vermelho nunca se encontra. */
    public int brink() {
        if (state() != PREP || species().blow(attack()) == null || species().blow(attack()).sign() == Blow.Sign.RED) return -1;
        Cue c = cue(1);
        return c != null && c.kind().fled() ? -1 : beat(attack()).prep() - stateTime;
    }

    /** O golpe leve em preparo se perde; o vermelho não para. Sem golpe na recuperação, o corpo só volta à calma. */
    @Override
    public void interrupt() {
        if (level().isClientSide || !winding() || committed() || species().blow(attack()).sign() == Blow.Sign.RED) return;
        enter(RECOVER, NONE);
        playHurtSound(damageSources().generic());
    }

    @Override public void knockback(double s, double x, double z) { if (state() != ACTIVE) super.knockback(s, x, z); }
    @Override public boolean removeWhenFarAway(double d) { return false; }
}
