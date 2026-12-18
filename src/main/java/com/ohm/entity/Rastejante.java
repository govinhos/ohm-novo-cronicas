package com.ohm.entity;

import com.ohm.combat.Technique;
import com.ohm.registry.OhmItems;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Rastejante de Sílex (cânone 09): predador de fendas que percebe vibração, não luz.
 * Três golpes legíveis pelo corpo (Mordida, Investida, Fratura), postura com janela de
 * quebra e uma ripostada, carapaça frontal resistente e membrana exposta após colidir.
 */
public class Rastejante extends PathfinderMob {
    // estados
    public static final int IDLE = 0, STALK = 1, PREP = 2, ACTIVE = 3, RECOVER = 4, STUNNED = 5, BROKEN = 6, HOME = 7, FLEE = 8;
    // golpes
    public static final int NONE = 0, BITE = 1, CHARGE = 2, FRACTURE = 3;
    /** prep, ativo, recuperação, recarga (ticks) — doc 09 arredondado para 20 t/s. */
    private static final int[][] TIMING = {{0, 0, 0, 0}, {9, 3, 13, 40}, {17, 14, 24, 100}, {22, 4, 30, 140}};
    private static final float[] DAMAGE = {0, 5, 9, 7};
    public static final float MAX_POSTURE = 80;
    private static final int STUN_TICKS = 40, BREAK_TICKS = 30;

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Rastejante.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK = SynchedEntityData.defineId(Rastejante.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STATE_TICK = SynchedEntityData.defineId(Rastejante.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> POSTURE = SynchedEntityData.defineId(Rastejante.class, EntityDataSerializers.FLOAT);

    private final int[] cooldown = new int[4];
    private int stateTime, sinceHit = 999, chargeTravel;
    private boolean riposteUsed, calm, hitThisAttack;
    private Vec3 chargeDir = Vec3.ZERO;
    private BlockPos home;
    private LivingEntity prey;
    /** Bloqueador da curva (luta obrigatória), adormecido até a vez dele, e estilo de ataque (1 só mordida, 2 investida). */
    private boolean blocker, held;
    private int style;
    private Vec3 fleeTo;
    private int fleeTime;

    public boolean blocker() { return blocker; }
    public boolean held() { return held; }

    /** Prepara um dos dois da curva: vida curta, um golpe por vez (ver Q00). */
    public void asBlocker(int style, boolean held, float maxHealth) {
        this.blocker = true;
        this.style = style;
        this.held = held;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
        setHealth(maxHealth);
        setPersistenceRequired();
    }

    public void release() { held = false; }

    /** Cruza a estrada fugindo e some na rocha: ambiente, não conta como combate. */
    public void flee(Vec3 to) {
        fleeTo = to;
        fleeTime = 0;
        setInvulnerable(true);
        enter(FLEE, NONE);
    }

    public Rastejante(EntityType<? extends Rastejante> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 48)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(Attributes.FOLLOW_RANGE, 24)
                .add(Attributes.ARMOR, 2)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(STATE, IDLE).define(ATTACK, NONE).define(STATE_TICK, 0).define(POSTURE, 0f);
    }

    // ------------------------------------------------------------------ leitura (cliente/HUD)
    public int state() { return entityData.get(STATE); }
    public int attack() { return entityData.get(ATTACK); }
    public float posture() { return entityData.get(POSTURE); }
    /** Ticks desde o início do estado atual (usa tickCount do próprio lado). */
    public float stateAge(float partial) { return tickCount - entityData.get(STATE_TICK) + partial; }
    public static int prepTicks(int attack) { return TIMING[attack][0]; }
    public static int activeTicks(int attack) { return TIMING[attack][1]; }
    public static int recoverTicks(int attack) { return TIMING[attack][2]; }
    public boolean exposed() { int s = state(); return s == STUNNED || s == BROKEN; }

    private void enter(int state, int attack) {
        stateTime = 0;
        hitThisAttack = false;
        entityData.set(STATE, state);
        entityData.set(ATTACK, attack);
        entityData.set(STATE_TICK, tickCount);
    }

    public void setHome(BlockPos pos) { this.home = pos; }

    /** Desiste da caçada e volta à fenda (alternativa pacífica cumprida). */
    public void goHome() {
        calm = true;
        prey = null;
        setTarget(null);
        enter(HOME, NONE);
    }

    // ------------------------------------------------------------------ percepção por vibração
    private boolean senses(Player p) {
        if (p.isSpectator() || p.isCreative() || !p.isAlive()) return false;
        double d = distanceTo(p);
        if (held) return false;
        if (blocker) return d < 13;
        if (calm) return d < 2.5;
        boolean moving = p.getDeltaMovement().horizontalDistanceSqr() > 0.0009 || !p.onGround();
        if (p.isShiftKeyDown()) return d < 4.0;       // agachado: passos não ecoam
        if (p.isSprinting()) return d < 20;
        return moving ? d < 14 : d < 6;
    }

    private LivingEntity findPrey() {
        Player best = null;
        double bd = Double.MAX_VALUE;
        for (Player p : level().players()) {
            if (senses(p) && distanceToSqr(p) < bd) {
                bd = distanceToSqr(p);
                best = p;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------ IA
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        stateTime++;
        sinceHit++;
        for (int i = 0; i < cooldown.length; i++) if (cooldown[i] > 0) cooldown[i]--;
        if (sinceHit > 60 && posture() > 0 && state() != BROKEN) {
            entityData.set(POSTURE, Math.max(0, posture() - 0.3f)); // 6/s
        }
        if (prey != null && (!prey.isAlive() || distanceTo(prey) > 28 || (prey instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            prey = null;
        }
        switch (state()) {
            case IDLE -> idle();
            case STALK -> stalk();
            case PREP -> prep();
            case ACTIVE -> active();
            case RECOVER -> { if (stateTime >= TIMING[attack()][2]) enter(STALK, NONE); }
            case STUNNED -> { if (stateTime >= STUN_TICKS) enter(RECOVER, attack()); }
            case BROKEN -> { if (stateTime >= BREAK_TICKS) { entityData.set(POSTURE, MAX_POSTURE * 0.4f); enter(STALK, NONE); } }
            case HOME -> goingHome();
            case FLEE -> fleeing();
            default -> enter(IDLE, NONE);
        }
    }

    private void idle() {
        getNavigation().stop();
        if (tickCount % 10 == 0) {
            prey = findPrey();
            if (prey != null) {
                playSound(OhmSounds.CRAWLER_CLICK.get(), 1.2f, 0.8f);
                enter(STALK, NONE);
            }
        }
    }

    private void fleeing() {
        fleeTime++;
        if (fleeTo == null || fleeTime > 160 || distanceToSqr(fleeTo) < 6) {
            if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.4, getZ(), 12, 0.6, 0.3, 0.6, 0.02);
            discard();
            return;
        }
        if (fleeTime % 10 == 1) getNavigation().moveTo(fleeTo.x, fleeTo.y, fleeTo.z, 1.7);
        if (fleeTime % 14 == 0) playSound(OhmSounds.CRAWLER_STEP.get(), 0.9f, 1.4f);
    }

    private void goingHome() {
        if (home == null) { enter(IDLE, NONE); return; }
        if (distanceToSqr(Vec3.atCenterOf(home)) > 4) {
            if (tickCount % 20 == 0) getNavigation().moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 1.1);
        } else {
            getNavigation().stop();
            enter(IDLE, NONE);
        }
    }

    private void stalk() {
        if (prey == null) {
            if (tickCount % 10 == 0) prey = findPrey();
            if (prey == null) { enter(home != null && calm ? HOME : IDLE, NONE); return; }
        }
        // perde o rastro se o alvo ficar imóvel/agachado longe
        if (tickCount % 20 == 0 && prey instanceof Player p && !senses(p) && distanceTo(p) > 7) {
            prey = null;
            return;
        }
        setTarget(prey);
        getLookControl().setLookAt(prey, 30, 30);
        double d = distanceTo(prey);
        boolean sight = hasLineOfSight(prey);
        if (d < 2.6 && cooldown[BITE] == 0) { start(BITE); return; }
        if (style != 1 && d < 3.4 && cooldown[FRACTURE] == 0 && random.nextFloat() < 0.35f && style == 0) { start(FRACTURE); return; }
        if (style != 1 && d > 3.6 && d < 9.5 && sight && cooldown[CHARGE] == 0) { start(CHARGE); return; }
        if (tickCount % 5 == 0) getNavigation().moveTo(prey, d > 8 ? 1.25 : 1.0);
        if (tickCount % 40 == 0 && random.nextBoolean()) playSound(OhmSounds.CRAWLER_CLICK.get(), 0.8f, 0.9f + random.nextFloat() * 0.3f);
    }

    private void start(int attack) {
        getNavigation().stop();
        enter(PREP, attack);
        cooldown[attack] = TIMING[attack][3];
        if (prey != null) faceTowards(prey.position());
        switch (attack) {
            case BITE -> playSound(OhmSounds.CRAWLER_CLICK.get(), 1.4f, 1.4f);
            case CHARGE -> playSound(OhmSounds.CRAWLER_RUMBLE.get(), 1.6f, 1.0f);
            case FRACTURE -> playSound(OhmSounds.CRAWLER_CRACK.get(), 1.6f, 0.7f);
            default -> { }
        }
    }

    private void faceTowards(Vec3 t) {
        float yaw = (float) (Mth.atan2(t.z - getZ(), t.x - getX()) * Mth.RAD_TO_DEG) - 90f;
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
    }

    private void prep() {
        int a = attack();
        // durante a preparação acompanha o alvo, exceto no fim da Investida (direção travada)
        if (prey != null && !(a == CHARGE && stateTime > TIMING[a][0] - 5)) faceTowards(prey.position());
        if (a == FRACTURE && level() instanceof ServerLevel sl && stateTime % 4 == 0) {
            BlockState ground = level().getBlockState(blockPosition().below());
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground.isAir() ? Blocks.STONE.defaultBlockState() : ground),
                    getX(), getY() + 0.1, getZ(), 12, 1.4, 0.05, 1.4, 0.05);
        }
        if (stateTime >= TIMING[a][0]) {
            if (a == CHARGE) {
                float r = getYRot() * Mth.DEG_TO_RAD;
                chargeDir = new Vec3(-Mth.sin(r), 0, Mth.cos(r));
                chargeTravel = 0;
            }
            enter(ACTIVE, a);
        }
    }

    private void active() {
        int a = attack();
        switch (a) {
            case BITE -> {
                if (!hitThisAttack) hitInFront(2.0, 70, DAMAGE[BITE], 0.4);
            }
            case FRACTURE -> {
                if (stateTime == 1) {
                    playSound(OhmSounds.QUAKE.get(), 1.8f, 0.9f);
                    if (level() instanceof ServerLevel sl) {
                        BlockState ground = level().getBlockState(blockPosition().below());
                        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground.isAir() ? Blocks.STONE.defaultBlockState() : ground),
                                getX(), getY() + 0.2, getZ(), 60, 2.0, 0.2, 2.0, 0.15);
                    }
                    for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(3.0, 1.0, 3.0), e -> e != this && !(e instanceof Rastejante))) {
                        if (e.distanceTo(this) <= 3.6 && e.onGround()) {
                            strike(e, DAMAGE[FRACTURE], 0.7);
                        }
                    }
                }
            }
            case CHARGE -> {
                Vec3 v = chargeDir.scale(0.62);
                setDeltaMovement(v.x, getDeltaMovement().y, v.z);
                chargeTravel++;
                if (tickCount % 3 == 0) playSound(OhmSounds.CRAWLER_STEP.get(), 1.0f, 1.3f);
                if (!hitThisAttack) hitInFront(1.6, 80, DAMAGE[CHARGE], 1.1);
                if (horizontalCollision && chargeTravel > 2) {
                    // colisão com parede: atordoado, membrana dorsal exposta
                    setDeltaMovement(Vec3.ZERO);
                    playSound(OhmSounds.CRAWLER_STUN.get(), 1.8f, 1.0f);
                    if (level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 1.2, getZ(), 20, 0.6, 0.4, 0.6, 0.2);
                    }
                    enter(STUNNED, CHARGE);
                    return;
                }
            }
            default -> { }
        }
        if (stateTime >= TIMING[a][1]) {
            if (a == CHARGE) setDeltaMovement(getDeltaMovement().multiply(0.2, 1, 0.2));
            enter(RECOVER, a);
        }
    }

    private void hitInFront(double reach, double coneDeg, float dmg, double push) {
        Vec3 fwd = Vec3.directionFromRotation(0, getYRot());
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(reach), e -> e != this && !(e instanceof Rastejante) && !(e instanceof Survivor))) {
            Vec3 to = e.position().subtract(position());
            double dist = to.horizontalDistance() - getBbWidth() / 2;
            if (dist > reach) continue;
            Vec3 flat = new Vec3(to.x, 0, to.z).normalize();
            if (Math.toDegrees(Math.acos(Mth.clamp(flat.dot(fwd), -1, 1))) <= coneDeg) {
                strike(e, dmg, push);
                hitThisAttack = true;
            }
        }
    }

    private void strike(LivingEntity e, float dmg, double push) {
        if (e.hurt(damageSources().mobAttack(this), dmg)) {
            Vec3 k = e.position().subtract(position()).multiply(1, 0, 1).normalize().scale(push);
            e.push(k.x, 0.25 * push, k.z);
            e.hurtMarked = true;
        }
    }

    // ------------------------------------------------------------------ dano, postura e quebra
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isInvulnerableTo(source)) return super.hurt(source, amount);
        Entity attacker = source.getEntity();
        float mult = 1f;
        float posture = 4f;
        if (attacker instanceof LivingEntity le) {
            Vec3 fwd = Vec3.directionFromRotation(0, getYRot());
            Vec3 to = new Vec3(le.getX() - getX(), 0, le.getZ() - getZ()).normalize();
            boolean frontal = fwd.dot(to) > 0.45;
            if (state() == STUNNED) mult = 1.75f;                // membrana exposta
            else if (frontal && state() != BROKEN) mult = 0.60f; // carapaça frontal
            ItemStack held = le.getMainHandItem();
            if (held.is(OhmItems.ESPADA_VIAGEM.get())) posture = 8f;
            if (source.getDirectEntity() == le && le instanceof ServerPlayer sp && !calm) {
                prey = sp;
                if (state() == IDLE || state() == HOME) enter(STALK, NONE);
            }
        }
        if (state() == BROKEN && !riposteUsed) {
            mult = 2f; // ripostada única
            riposteUsed = true;
            level().playSound(null, blockPosition(), OhmSounds.RESONANCE_CUT.get(), SoundSource.HOSTILE, 1.0f, 0.6f);
        }
        sinceHit = 0;
        boolean ok = super.hurt(source, amount * mult);
        if (ok && isAlive()) addPosture(posture);
        return ok;
    }

    /** Dano à postura (golpes, Corte de Ressonância). Quebra abre janela de 1,5 s. */
    public void addPosture(float amount) {
        if (state() == BROKEN || level().isClientSide) return;
        sinceHit = 0;
        float p = posture() + amount;
        if (p >= MAX_POSTURE) {
            entityData.set(POSTURE, MAX_POSTURE);
            riposteUsed = false;
            getNavigation().stop();
            setDeltaMovement(Vec3.ZERO);
            level().playSound(null, blockPosition(), OhmSounds.POSTURE_BREAK.get(), SoundSource.HOSTILE, 1.6f, 1.0f);
            if (level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.ENCHANTED_HIT, getX(), getY() + 0.8, getZ(), 30, 0.8, 0.4, 0.8, 0.3);
            }
            enter(BROKEN, NONE);
        } else {
            entityData.set(POSTURE, p);
        }
    }

    @Override
    public void knockback(double strength, double x, double z) {
        if (state() == ACTIVE && attack() == CHARGE) return; // investida não é interrompida
        super.knockback(strength, x, z);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recent) {
        super.dropCustomDeathLoot(level, source, recent);
        spawnAtLocation(new ItemStack(OhmItems.FLINT_PLATE.get(), 1 + random.nextInt(3)));
        if (random.nextFloat() < 0.35f) spawnAtLocation(new ItemStack(OhmItems.SENSORY_CRYSTAL.get()));
        if (random.nextFloat() < 0.25f) spawnAtLocation(new ItemStack(OhmItems.VIBRATIONAL_MEMBRANE.get()));
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (source.getEntity() instanceof ServerPlayer sp) Technique.onKill(sp);
    }

    // ------------------------------------------------------------------ sons e física
    @Override protected SoundEvent getAmbientSound() { return state() == IDLE ? OhmSounds.CRAWLER_CLICK.get() : null; }
    @Override public int getAmbientSoundInterval() { return 160; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return OhmSounds.CRAWLER_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return OhmSounds.CRAWLER_DEATH.get(); }
    @Override protected void playStepSound(BlockPos pos, BlockState st) { playSound(OhmSounds.CRAWLER_STEP.get(), 0.35f, 1.0f); }
    @Override public boolean removeWhenFarAway(double d) { return false; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (home != null) tag.put("ohm_home", NbtUtils.writeBlockPos(home));
        tag.putBoolean("ohm_calm", calm);
        tag.putBoolean("ohm_blocker", blocker);
        tag.putBoolean("ohm_held", held);
        tag.putInt("ohm_style", style);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        home = NbtUtils.readBlockPos(tag, "ohm_home").orElse(null);
        calm = tag.getBoolean("ohm_calm");
        blocker = tag.getBoolean("ohm_blocker");
        held = tag.getBoolean("ohm_held");
        style = tag.getInt("ohm_style");
        if (state() == FLEE) discard(); // fuga ambiente não sobrevive a recarregar
    }
}
