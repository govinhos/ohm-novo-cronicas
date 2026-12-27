package com.ohm.entity;

import com.ohm.combat.Technique;
import com.ohm.registry.OhmItems;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
import com.ohm.registry.OhmBlocks;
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
public class Rastejante extends PathfinderMob implements com.ohm.combat.Lesson.Attacker, com.ohm.combat.Cue.Source, com.ohm.combat.Poised, com.ohm.creature.Studied, com.ohm.creature.Rank.Bearer {
    // estados
    public static final int IDLE = 0, STALK = 1, PREP = 2, ACTIVE = 3, RECOVER = 4, STUNNED = 5, BROKEN = 6, HOME = 7, FLEE = 8, EMERGE = 9;
    /** Doc 006: 2–3 s saindo de baixo da estrada (sulco, seixos, cristais, barriga arrastando). */
    public static final int EMERGE_TICKS = 50;
    // golpes
    public static final int NONE = 0, BITE = 1, CHARGE = 2, FRACTURE = 3;
    /**
     * 0.9.2: tempos, dano, alcance, vida e postura vêm do perfil ({@link com.ohm.creature.Creatures}). Os dois da curva e os
     * jovens usam o perfil do prólogo (doc 006): mesmos golpes, aviso mais longo, dano menor e uma pausa extra quando erram.
     */
    @Override
    public com.ohm.creature.Species species() {
        return com.ohm.creature.Creatures.of(prologue() ? com.ohm.creature.Creatures.SILEX_PROLOGUE : com.ohm.creature.Creatures.SILEX);
    }
    private static final int MISS_PAUSE = 14;
    private static final int STUN_TICKS = 40, BREAK_TICKS = 30;

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Rastejante.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK = SynchedEntityData.defineId(Rastejante.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STATE_TICK = SynchedEntityData.defineId(Rastejante.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> POSTURE = SynchedEntityData.defineId(Rastejante.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> PROLOGUE = SynchedEntityData.defineId(Rastejante.class, EntityDataSerializers.BOOLEAN);

    /** 0.8.0: sinal do golpe em curso (0 nenhum, 1 azul, 2 vermelho, 3 âmbar), decidido uma vez no começo do preparo. */
    private static final EntityDataAccessor<Integer> SIGN = SynchedEntityData.defineId(Rastejante.class, EntityDataSerializers.INT);
    /** Trava da investida: a direção não muda nos últimos 0,4 s. */
    private static final int CHARGE_LOCK = 8;
    private static final double CHARGE_SPEED = 0.62;

    /** 0.10.25: preparo ditado pelo duelo de aparos, em ticks; zero usa o da espécie. Vai ao cliente porque o sinal e o corpo o leem. */
    private static final EntityDataAccessor<Integer> PACE = SynchedEntityData.defineId(Rastejante.class, EntityDataSerializers.INT);

    private final int[] cooldown = new int[4];
    private int stateTime, sinceHit = 999, chargeTravel;
    private boolean riposteUsed, calm, hitThisAttack;
    private Vec3 chargeDir = Vec3.ZERO;
    private BlockPos home;
    private LivingEntity prey;
    /** Bloqueador da curva (luta obrigatória), adormecido até a vez dele, e estilo de ataque (1 só mordida, 2 investida). */
    private boolean blocker, held, missed, young;
    private int style;
    private Vec3 fleeTo;
    private int fleeTime;

    public boolean blocker() { return blocker; }
    public boolean held() { return held; }

    /**
     * Prepara um dos dois da curva (0.6.3): nunca existe "em espera". {@code emerge} toca a saída do chão uma vez;
     * restaurar um que não morreu entra já fora do chão.
     */
    public void asBlocker(int style, float maxHealth, boolean emerge) {
        this.blocker = true;
        this.style = style;
        this.held = false;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
        setHealth(maxHealth);
        setPersistenceRequired();
        entityData.set(PROLOGUE, true);
        setInvisible(false);
        if (emerge) beginEmerge();
        else setInvulnerable(false);
    }

    /**
     * 0.6.4 (doc 010 §4): Sílex jovem do tutorial da estrada. Fica fora do bloqueio (não é blocker), emerge uma vez,
     * tem menos vida e o ritmo lento do prólogo. style 1 = só mordida (lição de ataque), 2 = investida que risca o chão
     * (lição de rolamento).
     */
    public void asYoung(int style, float maxHealth) {
        this.young = true;
        this.style = style;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
        setHealth(maxHealth);
        setPersistenceRequired();
        entityData.set(PROLOGUE, true);
        beginEmerge();
    }

    public boolean young() { return young; }
    public int style() { return style; }

    /** 0.9.0: Sílex do pátio de treinamento. style 1 = só mordida azul, 2 = só investida vermelha, 4 = só a fratura âmbar, 0 = todos os golpes. */
    public void asTrial(int style) {
        this.style = style;
        this.trial = true;
        setPersistenceRequired();
        beginEmerge();
    }
    private boolean trial, passive;

    // ------------------------------------------------------------------ duelo de aparos (0.10.25, orientação 044)
    /**
     * Cada golpe do roteiro: qual, preparo, descanso até o próximo e peso do choque (0 do meio, 1 cheio, 2 o que fecha). Primeiro dois azuis, pausa, dois
     * rápidos e um pesado; depois azul seguido de vermelho. Cada azul pede um toque novo: nenhum preparo cabe na janela do anterior.
     */
    private static final int[][][] DUEL = {
            {{BITE, 20, 7, 1}, {BITE, 16, 26, 1}, {BITE, 14, 4, 0}, {BITE, 12, 9, 0}, {BITE, 26, 40, 2}},
            {{BITE, 18, 6, 1}, {CHARGE, 0, 46, 1}}};
    private boolean duel, settled;
    private int round, blow, rest = 20;

    /** Sílex que ensina a trocar golpes: roteiro fixo, com o corpo, o sinal e a janela de sempre. */
    public void asDuel() {
        asTrial(1);
        duel = true;
    }

    /** Peso do golpe em curso no duelo, ou −1 fora dele. */
    public int dueling() { return duel && blow < DUEL[round].length ? DUEL[round][blow][3] : -1; }

    private void duelNext() {
        int[] b = DUEL[round][blow];
        entityData.set(PACE, b[1]);
        settled = false;
        rest = b[2];
        start(b[0]);
    }

    /** O golpe acabou. {@code answered}: aparado, ou evitado no vermelho; errar devolve ao começo do roteiro. */
    private void duelled(boolean answered) {
        if (settled) return; // um golpe conta uma vez, por mais gente que ele pegue
        settled = true;
        if (!answered) { blow = 0; rest = 34; return; }
        if (++blow < DUEL[round].length) return;
        blow = 0;
        round = 1 - round;
    }

    /** Aparo dentro do duelo: os do meio pouco mexem na postura; o que fecha a quebra e abre o corpo inteiro. */
    private void duelParried() {
        boolean ends = dueling() == 2;
        duelled(true);
        if (ends) addPosture(maxPosture());
        else {
            entityData.set(POSTURE, Math.min(maxPosture() * 0.8f, posture() + 7));
            sinceHit = 0;
        }
        if (state() != BROKEN) enter(RECOVER, BITE);
    }

    private float regen = 0.3f;

    /** 0.9.1 (Arena do Criador): já de pé, não percebe ninguém e não responde. */
    public void asTarget() {
        trial = passive = true;
        setPersistenceRequired();
    }

    @Override public float maxPosture() { return species().posture(); }
    @Override public int showing() { int s = state(); return s == PREP || s == ACTIVE ? attack() : NONE; }
    @Override public boolean opened() { return exposed(); }
    /** Fugindo ou saindo do chão ele faz parte da cena, não da luta. */
    @Override public com.ohm.creature.Rank rank() { int s = state(); return s == FLEE || s == EMERGE ? com.ohm.creature.Rank.NONE : com.ohm.creature.Rank.COMMON; }
    /** Saindo do chão ou fugindo, nada o fere: a trava não serve. */
    @Override public boolean targetable() { int s = state(); return !held && s != EMERGE && s != FLEE; }
    @Override public boolean present() { return !held && !isInvisible() && state() != EMERGE; }
    @Override public void postureRegen(float perTick) { regen = perTick; }
    @Override public boolean roused() { int s = state(); return s != IDLE && s != HOME && s != FLEE; }

    /** 0.6.6 (doc 013 §2): segura os botes por alguns ticks (tempo de ler a dica antes do primeiro dano). */
    public void holdAttacks(int ticks) {
        for (int i = 0; i < cooldown.length; i++) cooldown[i] = Math.max(cooldown[i], ticks);
    }

    public void release() {
        if (!held) return;
        held = false;
        setInvisible(false);
        beginEmerge();
    }

    private void beginEmerge() {
        setInvulnerable(true); // inofensivo e intocável até sair por inteiro
        getNavigation().stop();
        enter(EMERGE, NONE);
        playSound(OhmSounds.CRAWLER_SCRATCH.get(), 1.4f, 1.0f);
    }

    /** Sai de baixo da estrada: sulco → seixos pulando → cristais rompendo → barriga arrastando. */
    private void emerging() {
        getNavigation().stop();
        setDeltaMovement(0, getDeltaMovement().y, 0);
        if (level() instanceof ServerLevel sl) {
            BlockState road = level().getBlockState(blockPosition().below());
            BlockState part = road.isAir() ? Blocks.GRAVEL.defaultBlockState() : road;
            Vec3 fwd = Vec3.directionFromRotation(0, getYRot());
            if (stateTime < 22 && stateTime % 2 == 0) {
                // o sulco avança pela estrada na direção em que ele vai sair
                double k = stateTime / 22.0;
                Vec3 c = position().add(fwd.scale(-3 + 3 * k));
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, part), c.x, getY() + 0.05, c.z, 3, 0.15, 0, 0.15, 0.02);
            }
            if (stateTime >= 14 && stateTime < 36 && stateTime % 3 == 0) {
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRAVEL.defaultBlockState()),
                        getX(), getY() + 0.1, getZ(), 6, 0.6, 0.05, 0.6, 0.18); // seixos pulam
            }
            if (stateTime == 18) playSound(OhmSounds.GRAVEL_BURST.get(), 1.3f, 1.0f);
            if (stateTime == 26) {
                playSound(OhmSounds.CRYSTAL_TINKLE.get(), 1.2f, 1.0f);
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, OhmBlocks.SILEX_VEIN.get().defaultBlockState()),
                        getX(), getY() + 0.4, getZ(), 14, 0.5, 0.3, 0.5, 0.1); // cristais rompem
            }
            if (stateTime >= 34 && stateTime % 4 == 0) {
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, part), getX(), getY() + 0.05, getZ(), 4, 0.7, 0, 0.7, 0.02);
                if (stateTime % 8 == 0) playSound(OhmSounds.CRAWLER_STEP.get(), 0.8f, 0.8f); // barriga arrasta
            }
        }
        // Cada apoio das patas lasca a borda e soa (lados alternados; o ritmo varia por indivíduo).
        if (level() instanceof ServerLevel sl2) {
            int rate = 5 + getId() % 3;
            if (stateTime > 4 && stateTime < EMERGE_TICKS - 4 && stateTime % rate == 0) {
                int s2 = emergeSide() * ((stateTime / rate) % 2 == 0 ? 1 : -1);
                float yr = getYRot() * Mth.DEG_TO_RAD;
                Vec3 right = new Vec3(Mth.cos(yr), 0, Mth.sin(yr)).scale(0.9 * s2);
                Vec3 fwd = Vec3.directionFromRotation(0, getYRot()).scale(stateTime < 25 ? 0.8 : -0.4);
                Vec3 c = position().add(right).add(fwd);
                sl2.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COBBLESTONE.defaultBlockState()), c.x, getY() + 0.1, c.z, 4, 0.12, 0.05, 0.12, 0.08);
                playSound(OhmSounds.CRAWLER_STEP.get(), 0.6f, 1.05f + 0.1f * (stateTime % 3));
            }
        }
        if (stateTime >= EMERGE_TICKS) {
            if (fleeAfter != null) {
                Vec3 to = fleeAfter;
                fleeAfter = null;
                flee(to);
                return;
            }
            setInvulnerable(false);
            enter(IDLE, NONE);
        }
    }

    private Vec3 fleeAfter;

    /** Doc 008 §3: o que foge também sai de baixo da estrada (EMERGE → FLEE), já virado para onde vai correr. */
    public void emergeAndFlee(Vec3 to) {
        fleeAfter = to;
        Vec3 d = to.subtract(position());
        setYRot((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90f);
        yBodyRot = yHeadRot = getYRot();
        entityData.set(PROLOGUE, true);
        beginEmerge();
    }

    /** Lado que tateia na saída (o outro agarra a borda); alterna entre indivíduos. */
    public int emergeSide() {
        return (getId() & 1) == 0 ? 1 : -1;
    }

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
        if (!level.isClientSide) species().shape(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 48) // o perfil decide no nascimento (Species.shape)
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
        b.define(STATE, IDLE).define(ATTACK, NONE).define(STATE_TICK, 0).define(POSTURE, 0f).define(PROLOGUE, false).define(SIGN, 0).define(PACE, 0);
    }

    // ------------------------------------------------------------------ leitura (cliente/HUD)
    public int state() { return entityData.get(STATE); }
    public int attack() { return entityData.get(ATTACK); }
    public float posture() { return entityData.get(POSTURE); }
    /**
     * Ticks desde o início do estado atual. 0.8.0: o servidor manda {número do estado, parado, idade}; cada lado conta
     * com o próprio relógio a partir da chegada. Antes o cliente subtraía o tickCount do servidor do dele, e um Sílex
     * recarregado (relógios diferentes) mostrava o golpe fora do tempo.
     */
    public float stateAge(float partial) {
        if (!level().isClientSide) return stateTime + partial;
        int p = entityData.get(STATE_TICK);
        return (p & HELD) != 0 ? p & AGE : tickCount - clockStart + partial;
    }

    private static final int AGE = 1023, HELD = 1 << 10;
    private int clockStart, stateSeq;
    private boolean clockHeld;

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (STATE_TICK.equals(key) && level().isClientSide) clockStart = tickCount - (entityData.get(STATE_TICK) & AGE);
    }

    private void clock(boolean hold) {
        clockHeld = hold;
        entityData.set(STATE_TICK, stateSeq << 11 | (hold ? HELD : 0) | Math.min(AGE, stateTime));
    }

    @Override
    public int sinceWindup() {
        return state() == ACTIVE ? stateTime + prepOf(attack()) : stateTime;
    }

    @Override
    public com.ohm.combat.Cue cue(float pt) {
        int sign = entityData.get(SIGN), a = attack(), s = state();
        if (sign == 0 || s != PREP && !(s == ACTIVE && sign == 2)) return null;
        float prep = prepOf(a), age = stateAge(pt) + (s == ACTIVE ? prep : 0);
        int id = getId() * 4096 + (entityData.get(STATE_TICK) >> 11 & 4095);
        return switch (sign) {
            case 1 -> new com.ohm.combat.Cue(id, com.ohm.combat.Cue.Kind.BLUE, age, prep, com.ohm.combat.Lunge.locked(age, prep), getYRot(), getPosition(pt),
                    getBbWidth() / 2 + species().reach(BITE) + com.ohm.combat.Lunge.rest(age, prep, advance()), BITE_HALF, prep + 2);
            case 2 -> {
                double done = s == ACTIVE ? Math.min(activeOf(a), age - prep) * CHARGE_SPEED : 0; // a faixa encurta enquanto ele corre
                yield new com.ohm.combat.Cue(id, com.ohm.combat.Cue.Kind.RED, age, prep, age >= prep - CHARGE_LOCK, getYRot(),
                        getPosition(pt), activeOf(a) * CHARGE_SPEED + species().reach(CHARGE) - done, 1.0, prep + activeOf(a));
            }
            default -> new com.ohm.combat.Cue(id, com.ohm.combat.Cue.Kind.AMBER_RING, age, prep, true, getYRot(), position().add(0, 1.2, 0), species().reach(FRACTURE), 0, prep + 1);
        };
    }

    private static final double BITE_HALF = 70;
    /** Avanço da mordida azul, em blocos; o jovem do prólogo dá um passo mais curto. */
    private double advance() { return prologue() ? 1.2 : 2.2; }

    @Override public double[] jaw() { return new double[] {0.62, 1.25, 0.42}; }
    @Override public double[] back() { return new double[] {1.15, 1.0}; }
    public boolean exposed() { int s = state(); return s == STUNNED || s == BROKEN; }
    public boolean prologue() { return entityData.get(PROLOGUE); }
    private float dmg(int attack) { return species().damage(attack) * (crowd ? BAND_DAMAGE : 1); }
    public int prepOf(int attack) { int own = entityData.get(PACE); return own > 0 ? own : species().beat(attack, 0).prep(); }
    public int activeOf(int attack) { return species().beat(attack, 0).active(); }
    public int recoverOf(int attack) { return duel && attack != NONE ? rest : species().beat(attack, 0).recover() + (missed ? MISS_PAUSE : 0); }
    /** Quanto ainda está sob a estrada (0 inteiro fora, 1 todo enterrado), para o renderizador. */
    public float buried(float pt) {
        if (isInvisible()) return 1;
        if (state() != EMERGE) return 0;
        float k = Mth.clamp(stateAge(pt) / EMERGE_TICKS, 0, 1);
        return 1 - k * k * (3 - 2 * k);
    }

    private void enter(int state, int attack) {
        stateTime = 0;
        hitThisAttack = false;
        entityData.set(STATE, state);
        entityData.set(ATTACK, attack);
        stateSeq = stateSeq + 1 & 0xFFFFF;
        if (state != PREP && state != ACTIVE) entityData.set(SIGN, 0);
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
    @Override public void guard(int ticks) { holdAttacks(ticks); }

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
        if (held || passive) return false;
        if (trial) return d < 40;
        if (p instanceof ServerPlayer lp && com.ohm.progress.Progress.has(lp, com.ohm.progress.Node.EXPEDICAO_3)) d /= 0.8; // Pisada leve
        if (p instanceof ServerPlayer lp && com.ohm.equip.Workshop.muffled(lp)) d /= 0.8; // sola abafada
        if (blocker) return d < 13;
        if (young) return d < 10;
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
        if (com.ohm.combat.Lesson.holds(this)) { // lição aberta: o corpo congela no quadro em que estava
            getNavigation().stop();
            setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
            clock(true);
            return;
        }
        if (clockHeld) clock(false); // a lição soltou sem resposta: o relógio volta a andar de onde parou
        if (com.ohm.combat.Control.holds(this)) { getNavigation().stop(); return; } // 0.10.17: entre um golpe e outro da mesma cadeia
        stateTime++;
        sinceHit++;
        for (int i = 0; i < cooldown.length; i++) if (cooldown[i] > 0) cooldown[i]--;
        if (sinceHit > 60 && posture() > 0 && state() != BROKEN) {
            entityData.set(POSTURE, Math.max(0, posture() - regen)); // 6/s
        }
        if (prey != null && (!prey.isAlive() || distanceTo(prey) > species().territory() || (prey instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            prey = null;
        }
        switch (state()) {
            case IDLE -> idle();
            case STALK -> stalk();
            case PREP -> prep();
            case ACTIVE -> active();
            case RECOVER -> { if (stateTime >= recoverOf(attack())) { missed = false; enter(STALK, NONE); } }
            case STUNNED -> { if (stateTime >= STUN_TICKS) enter(RECOVER, attack()); }
            case BROKEN -> { if (stateTime >= BREAK_TICKS) { entityData.set(POSTURE, maxPosture() * 0.4f); enter(STALK, NONE); } }
            case HOME -> goingHome();
            case FLEE -> fleeing();
            case EMERGE -> emerging();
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

    private int burrow;

    private void fleeing() {
        fleeTime++;
        // 0.6.6 (doc 013 §2): o fugitivo não some num estalo; se enfia numa fresta do chão, à vista, e só então sai.
        if (burrow > 0 || fleeTo == null || fleeTime > 160 || distanceToSqr(fleeTo) < 6) {
            if (burrow == 0) { getNavigation().stop(); playSound(OhmSounds.CRAWLER_CRACK.get(), 1.0f, 1.3f); }
            burrow++;
            noPhysics = true;
            setDeltaMovement(0, 0, 0);
            setPos(getX(), getY() - 0.09, getZ());
            if (level() instanceof ServerLevel sl && burrow % 2 == 0) {
                BlockState g = level().getBlockState(BlockPos.containing(getX(), getY() - 0.2, getZ()).below());
                if (!g.isAir()) sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, g), getX(), Math.floor(getY()) + 1.05, getZ(), 6, 0.4, 0.05, 0.4, 0.05);
            }
            if (burrow > 16) discard();
            return;
        }
        if (fleeTime % 10 == 1) getNavigation().moveTo(fleeTo.x, fleeTo.y, fleeTo.z, 1.7);
        if (fleeTime % 14 == 0) playSound(OhmSounds.CRAWLER_STEP.get(), 0.9f, 1.4f);
    }

    private BlockPos lured;
    private int lureLeft;

    /** Isca sonora: quem ainda não notou ninguém vai até o ponto e fica lá enquanto ela bate. */
    public void lure(BlockPos at, int ticks) {
        if (held || passive || calm || young || blocker || trial || prologue() || state() != IDLE && !(state() == HOME && lured != null)) return;
        lured = at;
        lureLeft = ticks;
        if (state() == IDLE) enter(HOME, NONE);
    }

    private void goingHome() {
        if (lured != null) {
            if (--lureLeft <= 0) { lured = null; getNavigation().stop(); enter(IDLE, NONE); return; }
            if (distanceToSqr(Vec3.atCenterOf(lured)) <= 6) { getNavigation().stop(); getLookControl().setLookAt(Vec3.atCenterOf(lured)); }
            else if (tickCount % 10 == 0) getNavigation().moveTo(lured.getX() + 0.5, lured.getY(), lured.getZ() + 0.5, 1.1);
            return;
        }
        if (home == null) { enter(IDLE, NONE); return; }
        if (distanceToSqr(Vec3.atCenterOf(home)) > 4) {
            if (tickCount % 20 == 0) getNavigation().moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 1.1);
        } else {
            getNavigation().stop();
            enter(IDLE, NONE);
        }
    }

    // ------------------------------------------------------------------ bando (0.10.17)
    private static final int BAND = 3, PREPARING = 2, STAGGER = 8;
    private static final double BAND_RANGE = 12;
    /** Parte do dano que sobra quando três ou mais disputam a mesma pessoa. Não cresce com o tamanho do bando. */
    private static final float BAND_DAMAGE = 0.85f;
    /** Decidido no começo de cada golpe, para o aviso e o contato falarem do mesmo ataque. */
    private boolean crowd;

    /** Só o encontro livre: o duelo do prólogo, a lição, a curva e a Arena montada pelo criador ficam como estão. */
    private boolean roams() { return !young && !blocker && !trial && !passive && !prologue(); }

    /** Os que disputam a mesma pessoa perto dela, este inclusive. */
    private java.util.List<Rastejante> band() {
        if (prey == null || !roams()) return java.util.List.of();
        return level().getEntitiesOfClass(Rastejante.class, prey.getBoundingBox().inflate(BAND_RANGE), r -> r.isAlive() && r.prey == prey && r.roams() && r.distanceTo(prey) <= BAND_RANGE);
    }

    /** A vez de atacar vem do que cada um está fazendo agora: quem morre, é interrompido ou perde o alvo a libera sozinho. */
    private boolean turn(int attack) {
        java.util.List<Rastejante> band = band();
        crowd = band.size() >= BAND;
        if (!crowd) return true;
        boolean special = blue(attack) || attack == CHARGE;
        int busy = 0, mine = prepOf(attack);
        for (Rastejante r : band) {
            if (r == this || r.state() != PREP && r.state() != ACTIVE) continue;
            if (++busy >= PREPARING) return false;
            if (r.state() != PREP) continue;
            int sign = r.entityData.get(SIGN);
            if (special && (sign == 1 || sign == 2) || Math.abs(mine - (r.prepOf(r.attack()) - r.stateTime)) < STAGGER) return false;
        }
        return true;
    }

    /** Fora da vez: ronda a uma distância de ameaça, cada um no seu lado, sem fechar o cerco nem subir uns nos outros. */
    private void circle() {
        getLookControl().setLookAt(prey, 30, 30);
        if (tickCount % 8 != getId() % 8) return;
        Vec3 from = position().subtract(prey.position()).multiply(1, 0, 1);
        from = from.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : from.normalize();
        Vec3 look = prey.getLookAngle().multiply(1, 0, 1).normalize();
        double way = (getId() & 1) == 0 ? 0.6 : -0.6;
        if (from.dot(look) < -0.45) way = from.cross(look).y > 0 ? 0.7 : -0.7; // as costas da pessoa ficam livres: ele volta para a frente
        Vec3 to = prey.position().add(from.yRot((float) way).scale(5 + getId() % 3 * 0.7));
        for (Rastejante r : band()) if (r != this && r.distanceToSqr(this) < 4) to = to.add(position().subtract(r.position()).multiply(1, 0, 1).normalize().scale(1.4));
        getNavigation().moveTo(to.x, to.y, to.z, 1.05);
        if (random.nextInt(6) == 0) playSound(OhmSounds.CRAWLER_CLICK.get(), 0.9f, 0.75f + random.nextFloat() * 0.3f);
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
        if (duel) { // chega perto e segue o roteiro; no meio da série não persegue, dá o passo do próprio golpe
            if (sight && (d < 3.2 || blow > 0 && d < 5.5)) duelNext();
            else {
                if (blow > 0) blow = 0;
                if (tickCount % 5 == 0) getNavigation().moveTo(prey, d > 8 ? 1.25 : 1.0);
            }
            return;
        }
        if ((young || trial) && style == 2) { // lição da investida: não morde, abre distância e risca o chão
            if (d < 3.8 && ++crowded < 50) {
                Vec3 away = position().add(position().subtract(prey.position()).multiply(1, 0, 1).normalize().scale(5));
                if (tickCount % 5 == 0) getNavigation().moveTo(away.x, away.y, away.z, 1.3);
                return;
            }
            if (d < 9.5 && sight && cooldown[CHARGE] == 0) { crowded = 0; start(CHARGE); return; }
        }
        if (style == 4) { // só a fratura (Arena do Criador)
            if (d < 3.4 && cooldown[FRACTURE] == 0) { start(FRACTURE); return; }
        } else if (d < 2.6 && cooldown[BITE] == 0 && !((young || trial) && style == 2)) { if (turn(BITE)) start(BITE); else circle(); return; }
        if (style != 1 && d < 3.4 && cooldown[FRACTURE] == 0 && random.nextFloat() < 0.35f && style == 0 && turn(FRACTURE)) { start(FRACTURE); return; }
        if ((style == 0 || style == 2) && d > 3.6 && d < 9.5 && sight && cooldown[CHARGE] == 0) { if (turn(CHARGE)) start(CHARGE); else circle(); return; }
        if (tickCount % 5 == 0) getNavigation().moveTo(prey, d > 8 ? 1.25 : 1.0);
        if (tickCount % 40 == 0 && random.nextBoolean()) playSound(OhmSounds.CRAWLER_CLICK.get(), 0.8f, 0.9f + random.nextFloat() * 0.3f);
    }

    private void start(int attack) {
        getNavigation().stop();
        enter(PREP, attack);
        cooldown[attack] = species().blow(attack).cool();
        entityData.set(SIGN, blue(attack) ? 1 : attack == CHARGE ? 2 : attack == FRACTURE ? 3 : 0);
        if (prey != null) faceTowards(prey.position());
        switch (attack) {
            case BITE -> playSound(OhmSounds.CRAWLER_WARN.get(), 1.4f, 1.0f); // estalo de mandíbula: aviso da mordida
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
        int left = prepOf(a) - stateTime, sign = entityData.get(SIGN);
        // Acompanha o alvo até a trava; depois dela a direção é a que a faixa mostra.
        boolean locked = a == CHARGE && left < CHARGE_LOCK || sign == 1 && com.ohm.combat.Lunge.step(this, prey, left, advance(), getBbWidth() / 2 + 0.9);
        if (prey != null && !locked) faceTowards(prey.position());
        if (a == CHARGE && left == CHARGE_LOCK) {
            float yaw = com.ohm.combat.Cue.netYaw(getYRot()); // o mesmo giro que o cliente recebe
            setYRot(yaw);
            yBodyRot = yHeadRot = yaw;
            playSound(OhmSounds.CRAWLER_RUMBLE.get(), 1.8f, 0.55f); // ronco grave: travou
        }
        if (sign == 1 && (left == 7 || left == 3)) // clique duplo: abre, fecha
            playSound(OhmSounds.CRAWLER_CLICK.get(), 1.5f, left == 7 ? 1.5f : 1.9f);
        // 0.8.0: a primeira explicação de cada cor segue o relógio do golpe, não as partículas nem um tick exato.
        if (sign != 0 && stateTime >= 2 && left > 4 && prey instanceof ServerPlayer sp && distanceTo(sp) < 10 && hasLineOfSight(sp)
                && com.ohm.combat.Lesson.begin(sp, this, sign == 1 ? com.ohm.combat.Lesson.Topic.AZUL
                : sign == 2 ? com.ohm.combat.Lesson.Topic.VERMELHO : com.ohm.combat.Lesson.Topic.AMBAR)) return;
        if (a == FRACTURE && level() instanceof ServerLevel sl && stateTime % 4 == 0) {
            BlockState ground = level().getBlockState(blockPosition().below());
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground.isAir() ? Blocks.STONE.defaultBlockState() : ground),
                    getX(), getY() + 0.1, getZ(), 12, 1.4, 0.05, 1.4, 0.05);
        }
        if (stateTime >= prepOf(a)) {
            if (a == CHARGE) {
                float r = getYRot() * Mth.DEG_TO_RAD;
                chargeDir = new Vec3(-Mth.sin(r), 0, Mth.cos(r));
                chargeTravel = 0;
                chargeFrom = position();
                dodgedCharge = false;
            }
            enter(ACTIVE, a);
        }
    }

    private void active() {
        int a = attack();
        switch (a) {
            case BITE -> {
                if (!hitThisAttack) hitInFront(species().reach(BITE), BITE_HALF, dmg(BITE), 0.4);
            }
            case FRACTURE -> {
                if (stateTime == 1) {
                    playSound(OhmSounds.QUAKE.get(), 1.8f, 0.9f);
                    if (level() instanceof ServerLevel sl) {
                        BlockState ground = level().getBlockState(blockPosition().below());
                        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground.isAir() ? Blocks.STONE.defaultBlockState() : ground),
                                getX(), getY() + 0.2, getZ(), 60, 2.0, 0.2, 2.0, 0.15);
                    }
                    for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(species().reach(FRACTURE), 1.0, species().reach(FRACTURE)), e -> e != this && !(e instanceof Rastejante))) {
                        if (e.distanceTo(this) > species().reach(FRACTURE) || !e.onGround() || e instanceof Survivor) continue;
                        // 0.8.0: golpe de área (âmbar): a guarda não segura, a esquiva no contato evita.
                        if (e instanceof ServerPlayer sp) {
                            var r = com.ohm.combat.Strikes.swell(sp, this, position());
                            com.ohm.combat.Strikes.feedback(sp, r, this, position());
                            if (r == com.ohm.combat.Strikes.Result.PARRIED) addPosture(20);
                            if (com.ohm.combat.Strikes.spared(r)) continue;
                            if (sp.hurt(com.ohm.combat.Strikes.area(this), dmg(FRACTURE))) {
                                Vec3 k = sp.position().subtract(position()).multiply(1, 0, 1).normalize().scale(0.7 * com.ohm.equip.Suits.steady(sp));
                                sp.push(k.x, 0.18, k.z);
                                sp.hurtMarked = true;
                            }
                        } else strike(e, dmg(FRACTURE), 0.7);
                    }
                }
            }
            case CHARGE -> {
                Vec3 v = chargeDir.scale(CHARGE_SPEED);
                setDeltaMovement(v.x, getDeltaMovement().y, v.z);
                chargeTravel++;
                if (tickCount % 3 == 0) playSound(OhmSounds.CRAWLER_STEP.get(), 1.0f, 1.3f);
                if (!hitThisAttack && hitInFront(species().reach(CHARGE), 80, dmg(CHARGE), 1.1)) playSound(OhmSounds.CRAWLER_CHARGE_HIT.get(), 1.4f, 1.0f);
                if (horizontalCollision && chargeTravel > 2) {
                    // colisão com parede: atordoado, membrana dorsal exposta
                    setDeltaMovement(Vec3.ZERO);
                    playSound(OhmSounds.CRAWLER_STUN.get(), 1.8f, 1.0f);
                    if (level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 1.2, getZ(), 20, 0.6, 0.4, 0.6, 0.2);
                    }
                    if (duel) duelled(true);
                    enter(STUNNED, CHARGE);
                    return;
                }
            }
            default -> { }
        }
        if (stateTime >= activeOf(a)) {
            if (a == CHARGE) setDeltaMovement(getDeltaMovement().multiply(0.2, 1, 0.2));
            boolean miss = !hitThisAttack && a != FRACTURE;
            if (a == CHARGE && prologue() && sidestepped()) {
                // 0.7.2 (doc 017): saiu da linha ou rolou no instante; ele crava as placas na rocha e expõe o flanco.
                playSound(OhmSounds.CRAWLER_STUN.get(), 1.8f, 1.0f);
                if (level() instanceof ServerLevel sl) sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, OhmBlocks.FISSURE_ROCK.get().defaultBlockState()),
                        getX(), getY() + 0.3, getZ(), 26, 0.7, 0.3, 0.7, 0.15);
                if (prey instanceof ServerPlayer sp) com.ohm.campaign.Tutorial.demonstrated(sp, this, 2);
                enter(STUNNED, CHARGE);
                return;
            }
            if (duel && miss) duelled(a == CHARGE); // sair da frente do azul não é aparar: a série recomeça
            if (a == BITE && miss && prey instanceof ServerPlayer sp && distanceTo(sp) < 6) com.ohm.campaign.Tutorial.biteAvoided(sp, this);
            enter(RECOVER, a);
            missed = miss && prologue(); // errou: fica aberto um pouco mais (janela de contra-ataque)
        }
    }

    private boolean hitInFront(double reach, double coneDeg, float dmg, double push) {
        boolean any = false;
        Vec3 fwd = Vec3.directionFromRotation(0, getYRot());
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(reach), e -> e != this && !(e instanceof Rastejante) && !(e instanceof Survivor))) {
            Vec3 to = e.position().subtract(position());
            double dist = to.horizontalDistance() - getBbWidth() / 2;
            if (dist > reach || blue(attack()) && !hasLineOfSight(e)) continue;
            Vec3 flat = new Vec3(to.x, 0, to.z).normalize();
            if (Math.toDegrees(Math.acos(Mth.clamp(flat.dot(fwd), -1, 1))) <= coneDeg) {
                hitThisAttack = true;
                any = true;
                if (e instanceof net.minecraft.server.level.ServerPlayer sp) {
                    // 0.7.0 (doc 015 §2): a mordida é azul (aparável), a investida é vermelha (só esquiva). Sílex ensinam antes do chefe.
                    var r = com.ohm.combat.Strikes.resolve(sp, this, blue(attack()), attack() == CHARGE,
                            (young ? com.ohm.campaign.Tutorial.parryWindow(sp, this) : 4) + (blue(attack()) ? com.ohm.combat.Lunge.late(stateTime) : 0), 5);
                    com.ohm.combat.Strikes.feedback(sp, r, this);
                    switch (r) {
                        case PARRIED -> {
                            if (duel) { duelParried(); return true; }
                            if (young) com.ohm.campaign.Tutorial.demonstrated(sp, this, 1);
                            addPosture(young ? maxPosture() : 40); // no jovem o aparo parte a placa frontal de uma vez
                            if (state() != BROKEN) { enter(RECOVER, BITE); missed = true; }
                            return true;
                        }
                        case DODGED, PERFECT_DODGE -> {
                            if (duel) duelled(attack() == CHARGE);
                            if (attack() == CHARGE) dodgedCharge = true;
                            else com.ohm.campaign.Tutorial.biteAvoided(sp, this);
                            continue;
                        }
                        case BLOCKED -> { continue; }
                        default -> { }
                    }
                    if (young) com.ohm.campaign.Tutorial.missed(sp, this, r);
                    if (duel) duelled(false);
                    float mul = com.ohm.combat.Strikes.penalty(sp, r, blue(attack()));
                    // Vigor zerado: o próximo golpe demora, para não haver um segundo acerto inevitável.
                    if (blue(attack())) holdAttacks(50);
                    strikePlayer(sp, dmg * mul, push, true); // 0.7.1: resolvido aqui; a guarda do EF não defende duas vezes
                    continue;
                }
                strike(e, dmg, push);
            }
        }
        return any;
    }

    /** 0.7.0: dano no jogador já resolvido por Strikes; {@code pierce} impede a guarda de absorver de novo. */
    private void strikePlayer(net.minecraft.server.level.ServerPlayer p, float dmg, double push, boolean pierce) {
        if (p.hurt(pierce ? com.ohm.combat.Strikes.piercing(this) : damageSources().mobAttack(this), dmg)) {
            Vec3 k = p.position().subtract(position()).multiply(1, 0, 1).normalize().scale(push * com.ohm.equip.Suits.steady(p));
            p.push(k.x, 0.25 * push, k.z);
            p.hurtMarked = true;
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
        if (com.ohm.combat.Manifest.caught(this, source, amount)) return false; // 0.10.8: o golpe parou no ar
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
            var arm = com.ohm.combat.Arms.of(held);
            if (arm != null) posture = le instanceof ServerPlayer by ? com.ohm.equip.Fittings.posture(by, this, arm) : arm.posture();
            if (source.getDirectEntity() == le && le instanceof ServerPlayer sp && !calm && !passive) {
                prey = sp;
                lured = null;
                if (state() == IDLE || state() == HOME) enter(STALK, NONE);
            }
        }
        if (state() == BROKEN && !riposteUsed) {
            mult = 2f; // ripostada única
            riposteUsed = true;
            level().playSound(null, blockPosition(), OhmSounds.RESONANCE_CUT.get(), SoundSource.HOSTILE, 1.0f, 0.6f);
        }
        sinceHit = 0;
        if (young && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (attacker instanceof ServerPlayer sp) com.ohm.campaign.Tutorial.struck(sp, this, exposed() || state() == RECOVER);
            // 0.7.2 (doc 017): até a mecânica ser demonstrada, a carapaça desvia o golpe final (à vista, nunca em silêncio).
            if (com.ohm.campaign.Tutorial.shielded(this) && amount * mult > getHealth() - 1) {
                deflect(attacker);
                if (getHealth() <= 1.01f) return false;
                amount = (getHealth() - 1) / mult;
            }
        }
        boolean ok = super.hurt(source, amount * mult);
        if (ok && isAlive()) addPosture(posture);
        return ok;
    }

    private void deflect(Entity by) {
        playSound(net.minecraft.sounds.SoundEvents.SHIELD_BLOCK, 1.0f, 1.5f);
        if (level() instanceof ServerLevel sl) {
            Vec3 f = by == null ? Vec3.directionFromRotation(0, getYRot()) : by.position().subtract(position()).multiply(1, 0, 1).normalize();
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, OhmBlocks.SILEX_VEIN.get().defaultBlockState()),
                    getX() + f.x * 0.9, getY() + 0.7, getZ() + f.z * 0.9, 16, 0.3, 0.3, 0.3, 0.1);
            sl.sendParticles(ParticleTypes.CRIT, getX() + f.x * 0.9, getY() + 0.8, getZ() + f.z * 0.9, 8, 0.2, 0.2, 0.2, 0.3);
        }
        if (by instanceof ServerPlayer sp) com.ohm.campaign.Tutorial.deflected(sp, this);
    }

    /** Mordida com sinal azul; a do primeiro jovem (lição do corte) é comum e aceita guarda. */
    private boolean blue(int attack) {
        return attack == BITE && !(young && style == 3);
    }

    /** A investida passou por alguém que saiu da linha dela (rolando no instante ou andando para o lado). */
    private boolean sidestepped() {
        if (dodgedCharge) return true;
        if (hitThisAttack || prey == null || chargeFrom == null) return false;
        Vec3 to = prey.position().subtract(chargeFrom).multiply(1, 0, 1);
        double along = to.dot(chargeDir), side = to.subtract(chargeDir.scale(along)).length();
        return along > 0 && along < 11 && side > 1.0 && side < 7;
    }

    @Override
    public void restartWindup() {
        if (state() != PREP) return;
        start(attack());
    }

    private Vec3 chargeFrom;
    private boolean dodgedCharge;
    private int crowded;

    /** 0.9.0: o golpe leve em preparo se perde (contragolpe, ponta da lança). A investida vermelha não para. */
    public void interrupt() {
        if (state() != PREP && state() != ACTIVE || attack() == CHARGE || level().isClientSide) return;
        int a = attack();
        enter(RECOVER, a);
        missed = true;
        playSound(OhmSounds.CRAWLER_STUN.get(), 1.0f, 1.3f);
    }

    /** Dano à postura (golpes, Corte de Ressonância). Quebra abre janela de 1,5 s. */
    public void addPosture(float amount) {
        if (state() == BROKEN || level().isClientSide) return;
        sinceHit = 0;
        float p = posture() + amount;
        if (p >= maxPosture()) {
            entityData.set(POSTURE, maxPosture());
            riposteUsed = false;
            getNavigation().stop();
            setDeltaMovement(Vec3.ZERO);
            level().playSound(null, blockPosition(), OhmSounds.POSTURE_BREAK.get(), SoundSource.HOSTILE, 1.6f, 1.0f);
            if (level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.ENCHANTED_HIT, getX(), getY() + 0.8, getZ(), 30, 0.8, 0.4, 0.8, 0.3);
            }
            enter(BROKEN, NONE);
            blow = 0;
        } else {
            entityData.set(POSTURE, p);
        }
    }

    @Override
    public boolean isPickable() {
        return !isInvisible() && super.isPickable();
    }

    @Override
    public boolean isPushable() {
        return !isInvisible() && super.isPushable();
    }

    @Override
    public void knockback(double strength, double x, double z) {
        if (state() == ACTIVE && attack() == CHARGE) return; // investida não é interrompida
        super.knockback(strength, x, z);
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
        tag.putBoolean("ohm_young", young);
        tag.putBoolean("ohm_prologue", prologue());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        home = NbtUtils.readBlockPos(tag, "ohm_home").orElse(null);
        calm = tag.getBoolean("ohm_calm");
        blocker = tag.getBoolean("ohm_blocker");
        held = tag.getBoolean("ohm_held");
        style = tag.getInt("ohm_style");
        young = tag.getBoolean("ohm_young");
        entityData.set(PROLOGUE, tag.getBoolean("ohm_prologue") || blocker || young);
        setInvisible(held);
        if (blocker) setInvulnerable(held); // recarregado no meio da saída: termina já fora
        if (state() == FLEE) discard(); // fuga ambiente não sobrevive a recarregar
    }
}
