package com.ohm.entity;

import com.ohm.campaign.Layout;
import com.ohm.registry.OhmBlocks;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Devorador de Ecos (doc 03/20/25): entrada cinematográfica e depois o confronto.
 *
 * <p>Estrutura de chefe do doc 20: apresentação (emerge, ruge, pulso que só empurra),
 * aprendizagem do padrão (garra, investida e pulso, todos anunciados), complicação legível
 * (metade da vida: pulsos mais frequentes e investidas mais curtas de anunciar) e resolução
 * coerente. Regra do doc 03: <b>órgão exposto interrompe a cura</b> — o Devorador se fecha
 * sozinho enquanto ecoa; acertar o órgão sob o pescoço (exposto depois do pulso ou quando a
 * investida termina numa pedra) dobra o dano e corta a regeneração por um tempo.
 * As pedras da Agulha são cobertura contra o pulso.
 */
public class Devorador extends PathfinderMob implements com.ohm.combat.Lesson.Attacker, com.ohm.combat.Cue.Source, com.ohm.creature.Studied, com.ohm.creature.Rank.Bearer, Palco {
    // Entrada (sincronizada com a cena do cliente, BOSS_LEN 330).
    /** Relógio da emergência (ticks): garras 14–42, puxada 42–76, raspão 76–102, rugido 102–132, avanço 132–160. */
    // Doc GPT 006: 0–2 s raízes, 2–4 s ganchos, 4–6 s torção e subida, 6–8 s assenta, garganta infla, um rugido.
    public static final int ROOTS_END = 40, HOOK_A = 44, HOOK_B = 58, HOOKS_END = 80, EMERGE = 120, ROAR_AT = 141, INTRO_END = 160;
    // Estados
    public static final int INTRO = 0, WAIT = 1, CHASE = 2, WINDUP = 3, ACTIVE = 4, RECOVER = 5, STUNNED = 6;
    /** 0.10.34: o golpe que encerra a luta ({@link Palco#finish}). */
    public static final int FINISHING = 7;
    // Ataques
    public static final int NONE = 0, CLAW = 1, CHARGE = 2, PULSE = 3, ECHO = 4, HOOK = 5, MOUTH = 6, SEAM = 7,
            /** 0.10.27: salto, cuspe de sílex, chicote da cauda, mergulho e coro (só no Desespero). */
            LEAP = 8, SPIT = 9, LASH = 10, DIVE = 11, CHOIR = 12; // 0.10.26: MOUTH, a boca no chão; SEAM, a costura de sílex · ECHO: eco atrasado (fase 2); HOOK: gancho de eco azul (0.7.0)
    /** 0.8.0: a onda do pulso leva este tempo do peito até o limite do alcance; fere uma vez, ao passar por cada um. */
    private static final int PULSE_TRAVEL = 10;
    /**
     * 0.9.2: tempos, alcance, dano, vida e fases vêm do perfil. O da campanha é travado no código; a lembrança do Pátio tem
     * o seu ({@code devorador_treino}), que um arquivo pode ajustar sem tocar no chefe de Q00.
     */
    @Override
    public com.ohm.creature.Species species() {
        return com.ohm.creature.Creatures.of(entityData.get(MEMORY) ? com.ohm.creature.Creatures.DEVOURER_YARD : com.ohm.creature.Creatures.DEVOURER);
    }
    @Override public int showing() { int s = state(); return s == WINDUP || s == ACTIVE ? attack() : NONE; }
    @Override public boolean opened() { return exposed(); }
    @Override public boolean targetable() { return state() != INTRO && state() != WAIT; }
    @Override public boolean present() { return state() != INTRO; }
    private float pressureAt() { return getMaxHealth() * species().turns().get(0); }
    private float despairAt() { return getMaxHealth() * species().turns().get(1); }
    /** Vida em que a fase escolhida no pátio termina. */
    public float turnAt(int phase) { return phase <= 1 ? pressureAt() : despairAt(); }
    /** Eco atrasado: o impacto se repete 1,6 s depois do golpe, só na área marcada. */
    private static final int ECHO_REPEAT = 32;
    /** Investida: trajetória travada 0,7 s antes da arrancada. */
    private static final int CHARGE_LOCK = Fuga.ticks(1.9), ECHO_LOCK = 16, LEAP_LOCK = 12; // 0.10.29: a direção trava com tempo de sair correndo
    private static final float MAX_HP = 230; // 0.10.27: era 150; o criador achou os chefes fáceis demais
    public static final int STUN = 92; // o modelo lê: a recuperação cabe no fim dele
    private static final int EXPOSE_AFTER_PULSE = 90, EXPOSE_AFTER_PULSE_P2 = 80, HEAL_BLOCK = 240;
    /** Investida curta: anda no máximo isto (ticks a 0,75–0,85 bloco/tick ≈ 7–8 blocos). */
    private static final int SHORT_CHARGE = 9;
    private static final double ECHO_HALF = 33, ECHO_FROM = 2.8;

    /** Papel deste encontro (0.10.16): chefe, ou miniboss numa caverna. Vai para o cliente, que escolhe a barra por ele. */
    private static final EntityDataAccessor<Boolean> LESSER = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.BOOLEAN);
    @Override public com.ohm.creature.Rank rank() { return entityData.get(LESSER) ? com.ohm.creature.Rank.MINIBOSS : com.ohm.creature.Rank.BOSS; }
    /** 0.10.18: sem escala de postura, a medida dele é a abertura. Golpe anunciado, em curso ou atordoamento seguem o relógio de sempre. */
    @Override public boolean yields() { return exposed() && state() != WINDUP && state() != ACTIVE && state() != STUNNED; }
    @Override public void stagger(boolean on) { getNavigation().stop(); if (on && state() == RECOVER) setState(CHASE, NONE); }
    @Override public void guard(int ticks) { cooldown = Math.max(cooldown, ticks); }
    @Override public void aloft(boolean up) { if (committed()) return; getNavigation().stop(); if (up && state() != INTRO && state() != WAIT) setState(CHASE, NONE); else cooldown = Math.max(cooldown, 16); }
    /** 0.10.47: o peso do Aethr (combat/Lei) tira dele o golpe que ainda preparava, e a queda o deixa aberto. */
    @Override public boolean uproot() {
        if (state() == INTRO || state() == WAIT || state() == ACTIVE || state() == FINISHING || turning() || buried()) return false;
        getNavigation().stop();
        setState(CHASE, NONE);
        return true;
    }
    @Override public void land(int ticks) { if (turning() || state() == FINISHING) return; cooldown = Math.max(cooldown, ticks + 8); breakPosture(ticks); }
    /** 0.10.26 (045): do aviso ao último contato ele termina o golpe. De miniboss, só os golpes com sinal. */
    @Override public boolean committed() { int s = state(); return (s == WINDUP || s == ACTIVE) && (rank() == com.ohm.creature.Rank.BOSS || attack() != CLAW) || s == FINISHING || turning(); }
    /** Transformação da segunda boca: {@link #SHIFT} ticks, a única virada que segura a vida. */
    private boolean turning() { return rage > 0 || p2Age >= 0 && p2Age < shiftTicks(); }
    /** 0.10.31: na Arena e no Pátio a virada dura o rugido inteiro, e o Desespero ganha o mesmo rugido. O encontro do prólogo continua como era. */
    private int shiftTicks() { return wild() ? 40 : SHIFT; }
    public boolean wild() { return entityData.get(MEMORY); }
    private int rage;
    private void show(ServerLevel sl, int ticks) { cine(sl, "virada:" + getId() + ":" + ticks); }
    /** Na Arena vê quem está na sala, também quem ainda não entrou na luta. */
    private void cine(ServerLevel sl, String cue) { for (ServerPlayer q : wild() ? sl.players() : fighters(sl)) if (q.distanceToSqr(this) < 50 * 50) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(q, new com.ohm.net.Payloads.Cine(cue)); }

    // ------------------------------------------------------------------ cenas da Arena (0.10.34, orientação 053)
    /** Fim da emersão na Arena: a mesma do prólogo, e a câmera ainda volta ao ombro. */
    private static final int WILD_END = 206, BRIEF = 44;
    /** 0.10.46: ticks antes da emersão em que só a clareira se abre e a terra dá sinal: a idade começa negativa, e todo o resto conta como antes. */
    private static final int LEAD = 66, OPENS = 44;
    private static final EntityDataAccessor<Boolean> STAGED = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.BOOLEAN);
    private Vec3 stand = Vec3.ZERO;
    /** Sala dele e luta inteira: emerge em vez de já estar de pé. {@code brief}: quem luta já viu a emersão nesta sala. */
    public void arrive(boolean brief) {
        entityData.set(STAGED, true);
        entityData.set(AGE, brief ? BRIEF : -LEAD);
        setState(INTRO, NONE);
        setInvulnerable(true);
        shown = false;
    }
    private boolean shown;
    public void staged() { entityData.set(STAGED, true); }
    @Override public Marks marks() { return new Marks(OPENS, HOOKS_END + LEAD, EMERGE + LEAD, 140 + LEAD, 178 + LEAD, WILD_END + LEAD); }
    @Override public int opens() { return OPENS; }
    @Override public int sign() { return HOOK_A + LEAD; }
    @Override public boolean entering() { return state() == INTRO; }
    @Override public float entryAge(float pt) { return age() + LEAD + pt; }
    @Override public boolean landed() { return entityData.get(STAGED) && (state() != INTRO || age() >= EMERGE); }
    /** Quem o esconde sob o chão é o próprio desenho, com a conta que os ganchos seguem. */
    @Override public double drop(float pt) { return 0; }
    @Override public boolean rises() { return true; }
    @Override public double[] figure() { return new double[] {7.2, 5.4}; }
    @Override public void skipEntrance() { if (wild() && state() == INTRO && age() + LEAD < marks().glide()) entityData.set(AGE, marks().glide() - LEAD); }
    @Override public int act() { return landed() ? 1 + stage() : 0; }
    @Override public boolean busy() { return state() == WINDUP || state() == ACTIVE; }
    @Override public int fallTicks() { return wild() ? 108 : FALL; }
    /** Ticks em que ele ainda resiste antes de as patas cederem, na Arena. */
    private static final int REEL = 20;
    @Override public int floored() { return REEL + 34; }
    /** Só no desenho: ver {@link Colosso#hidden}. */
    public int hidden;
    /** Tick do movimento de queda; 0 com ele vivo. */
    public float fallen(float pt) { int d = Math.max(deathTime, hidden); return d == 0 ? 0 : !wild() ? d + pt : Math.max(1, d - REEL + pt); }

    /** A sala vira a clareira de Eldhollow, antes de qualquer parte dele aparecer. */
    private void unfold(ServerLevel sl) {
        sound(OhmSounds.extra("badalo31_mundo"), 3.4f, 0.9f);
        com.ohm.combat.WeaponFx.boss(sl, BossScene.WORLD, position(), com.ohm.combat.Cue.dir(getYRot()), 1);
        com.ohm.combat.WeaponFx.boss(sl, BossScene.WALLS, position(), com.ohm.combat.Cue.dir(getYRot()), 18);
    }

    /** A emersão do prólogo sem mexer no chão: aqui quem muda a sala é {@code yard/SalaViva}. */
    private void emerge(ServerLevel sl, int a) {
        getNavigation().stop();
        setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
        if (!shown) {
            shown = true;
            cine(sl, "entrada:" + getId());
            if (a > OPENS - LEAD) unfold(sl);
        }
        if (a == OPENS - LEAD) unfold(sl);
        if (a == 8 - LEAD || a == 74 - LEAD) sound(OhmSounds.QUAKE.get(), 1.2f, a < OPENS - LEAD ? 0.35f : 0.5f);
        if (a == 26 - LEAD || a == 84 - LEAD || a == 95 - LEAD) sound(OhmSounds.ROOT_SNAP.get(), 2.2f, 0.7f);
        BlockParticleOption soil = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState());
        if (a == 3) sound(OhmSounds.QUAKE.get(), 1.6f, 0.4f);
        if (a == 16 || a == 26 || a == 36) sound(OhmSounds.ROOT_SNAP.get(), 2.6f, 0.9f + (a - 16) / 80f);
        if (a == HOOK_A || a == HOOK_B) sound(OhmSounds.CLAW_WHOOSH.get(), 2.4f, 0.7f);
        if (a == HOOK_A + 4 || a == HOOK_B + 4) {
            sound(OhmSounds.PILLAR_HIT.get(), 2.4f, 0.7f);
            Vec3 side = com.ohm.combat.Cue.dir(getYRot() + (a < HOOK_B ? 70 : -70)).scale(2.6);
            sl.sendParticles(soil, getX() + side.x, getY() + 0.3, getZ() + side.z, 40, 0.7, 0.2, 0.7, 0.2);
        }
        if (a > 14 && a < EMERGE && a % 4 == 0) sl.sendParticles(soil, getX(), getY() + 0.2, getZ(), a < HOOKS_END ? 10 : 24, 1.8, 0.2, 1.8, 0.12);
        if (a >= HOOKS_END && a < EMERGE && a % 9 == 0) sound(OhmSounds.SLAB_FALL.get(), 2.5f, 0.8f + sl.random.nextFloat() * 0.2f);
        if (a == ROAR_AT - 25) sound(OhmSounds.ROAR_FULL.get(), 4.0f, 1.0f);
        if (a == EMERGE) {
            sound(OhmSounds.DEVOURER_STEP.get(), 3.5f, 0.65f);
            com.ohm.combat.WeaponFx.boss(sl, BossScene.BURST, position(), com.ohm.combat.Cue.dir(getYRot()), 4.2);
        }
        Player near = level().getNearestPlayer(this, 64);
        if (near != null) face(near.position(), a >= EMERGE ? 6f : 2f);
    }

    @Override public String fate() { return "arrastado"; }
    @Override public Entrance entrance() { return Entrance.CLAW; }

    @Override
    public void finish(ServerPlayer p) {
        getNavigation().stop();
        setDeltaMovement(Vec3.ZERO);
        hail.clear();
        if (level() instanceof ServerLevel sl) hailing(sl);
        entityData.set(MOUTH_AGE, -1);
        setState(FINISHING, HOOK);
        target = p.getUUID();
        Vec3 to = p.position().subtract(position()).multiply(1, 0, 1);
        to = to.lengthSqr() < 0.04 ? com.ohm.combat.Cue.dir(getYRot()) : to.normalize();
        stand = p.position().subtract(to.scale(getBbWidth() / 2 + 1.8));
        face(p.position(), 180);
    }

    private void finishing(ServerLevel sl, int t) {
        getNavigation().stop();
        Player p = target == null ? null : sl.getPlayerByUUID(target);
        if (t <= STRIDE) move(net.minecraft.world.entity.MoverType.SELF, stand.subtract(position()).multiply(1, 0, 1).scale(1.0 / (STRIDE - t + 1)));
        if (p != null && t < HIT) face(p.position(), 30);
        if (t == STRIDE) sound(OhmSounds.extra("devora27_voz"), 3f, 0.8f);
        if (t == HIT) {
            Vec3 at = p == null ? position().add(com.ohm.combat.Cue.dir(getYRot()).scale(3)) : p.position();
            sound(OhmSounds.CLAW_WHOOSH.get(), 3f, 0.6f);
            sound(OhmSounds.extra("chefe34_golpe"), 3.4f, 0.9f);
            com.ohm.combat.WeaponFx.boss(sl, BossScene.FALL, at, com.ohm.combat.Cue.dir(getYRot()), 2.6);
        }
        if (t > END + 40) setState(CHASE, NONE);
    }
    /** Quem monta o encontro diz o papel; sem isso, ele é o chefe do prólogo. */
    public void asMiniboss() { entityData.set(LESSER, true); }

    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STATE_TICK = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> EXPOSED = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HEAL_BLOCKED = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.INT);
    /** Fase 2 sincronizada: muda uma vez (a placa cai e fica no chão mesmo se ele se curar) até o reinício da luta. */
    private static final EntityDataAccessor<Boolean> PHASE2 = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.BOOLEAN);
    /** 0.7.1 (doc 016): etapa da luta. 0 Reconhecimento, 1 Pressão (< 65%), 2 Desespero (< 30%). */
    private static final EntityDataAccessor<Integer> STAGE = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.INT);
    /** 0.9.2: lembrança do Pátio (perfil próprio); os dois lados precisam saber, porque contam os mesmos ticks. */
    private static final EntityDataAccessor<Boolean> MEMORY = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.BOOLEAN);
    /** Sequência em curso (garra → gancho atrasado; no desespero até três golpes), seguida de abertura. */
    private final java.util.ArrayDeque<Integer> chain = new java.util.ArrayDeque<>();
    private boolean chained;
    /** 0.7.2: pausa mínima antes do próximo golpe depois de zerar o vigor de alguém. */
    private int mercy;
    private int chainGap;
    /** Investida de arraste (curta): um gancho raspa o chão e a garupa baixa; a longa ergue os dois ganchos. */
    private static final EntityDataAccessor<Boolean> DRAG = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.BOOLEAN);

    // 0.10.26 (045): a segunda boca
    private static final int SHIFT = 20, BITE = 24, BITE_END = 32, SEAM_LOCK = 6, RIP = 14, BELLY = 48;
    /** Meia largura do corredor, onde as fendas começam e quanto avançam. */
    private static final double SIDE = 2.4, SEAM_FROM = 1.8, SEAM_LONG = 8, SEAM_HALF = 16, SPLIT = 0.4;
    /** Boca no chão: lugar fixo e relógio próprio (−1: nenhuma). */
    private static final EntityDataAccessor<org.joml.Vector3f> MOUTH_AT = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> MOUTH_AGE = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.INT);
    // 0.10.27: o que ele faz com quem fica longe, com quem insiste e com quem decorou o tempo dele
    private static final EntityDataAccessor<Integer> TEMPO = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<org.joml.Vector3f> LAND = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<CompoundTag> HAIL = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.COMPOUND_TAG);
    private static final int[] TEMPI = {0, 0, 3, 6}; // 0.10.29: só para mais
    private static final int LASH_TRAVEL = 7;
    private static final double VAULT = 3.6;
    private final Saraiva hail = new Saraiva();
    private final Cacada hunt = new Cacada();
    private int hailOf = SPIT, lashRest;
    /** Último lugar que ele atingiu: é ali que o solo repete, nunca onde o viajante vai estar. */
    private Vec3 lastHit;
    private boolean due, turned, forced, blind, bitten, mouthShown, seamShown;
    private float excess;
    /** Abertura ganha no meio de um golpe: começa quando ele acaba. */
    private int owed;
    private UUID focus;

    private Vec3 chargeDir = Vec3.ZERO;
    private final Set<UUID> hitThisAttack = new HashSet<>();
    private int cooldown = 30, attacksDone, chargeTravel, lastAtk = NONE, retreat, retreatTries, chargesP2;
    private boolean shortCharge;
    private boolean phase2, pitSealed;
    private UUID target;
    /** Avisos para a jornada (falas de Hale/Tessa), consumidos pelo servidor. */
    public static Consumer<Devorador> onPhase2 = d -> { }, onFirstOrganHit = d -> { }, onHealing = d -> { },
            onFirstPulse = d -> { }, onGuardOpen = d -> { };
    private boolean organHitOnce, coverShown, guardHintShown;
    private int healingTicks;
    /** Cura total limitada: quem erra pode se recuperar, mas a luta nunca se arrasta (iniciante com espada simples). */
    private float healedTotal;

    public Devorador(EntityType<? extends Devorador> type, Level level) {
        super(type, level);
        if (!level.isClientSide) setInvulnerable(true); // a rede não leva esta marca: no cliente ela ficava ligada para sempre, e a barra e a mira o ignoravam
        noPhysics = true;
        setNoGravity(true);
        xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HP)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(AGE, 0);
        b.define(STATE, INTRO);
        b.define(ATTACK, NONE);
        b.define(STATE_TICK, 0);
        b.define(EXPOSED, 0);
        b.define(HEAL_BLOCKED, 0);
        b.define(PHASE2, false);
        b.define(STAGE, 0);
        b.define(DRAG, false);
        b.define(MEMORY, false);
        b.define(STAGED, false);
        b.define(LESSER, false);
        b.define(MOUTH_AT, new org.joml.Vector3f());
        b.define(MOUTH_AGE, -1);
        b.define(TEMPO, 0);
        b.define(LAND, new org.joml.Vector3f());
        b.define(HAIL, new CompoundTag());
    }

    /** Ticks desde o início da emersão (sincronizado). */
    public int age() { return entityData.get(AGE); }
    public int state() { return entityData.get(STATE); }
    public int attack() { return entityData.get(ATTACK); }
    public int stateTick() { return entityData.get(STATE_TICK); }
    public boolean exposed() { return entityData.get(EXPOSED) > 0; }

    /** 0.7.0 (doc 015 §3): Corte canalizado abre o órgão por alguns ticks (quebra de postura ampliada). */
    public void breakPosture(int ticks) {
        if (committed()) { owed = Math.max(owed, ticks); return; }
        entityData.set(EXPOSED, Math.max(entityData.get(EXPOSED), ticks));
    }
    public boolean healBlocked() { return entityData.get(HEAL_BLOCKED) > 0; }
    public boolean fighting() { return state() >= CHASE; }
    public boolean phase2() { return entityData.get(PHASE2); }
    public int stage() { return entityData.get(STAGE); }
    @Override public int arming() { if (state() != WINDUP || !wild()) return 0; int t = prepOf(attack(), stage() > 0); return t >= 22 ? t : 0; }
    public boolean drag() { return entityData.get(DRAG); }
    /** Comprimento de cada raio do leque na batida: a repetição usa exatamente o mesmo traçado. */
    private double[] echoRays = new double[0];
    private Vec3 echoFrom = Vec3.ZERO;
    private float echoYaw;

    @Override
    public int sinceWindup() {
        return state() == ACTIVE ? stateTick() + timing(attack()).prep() : stateTick();
    }

    private static double chargeSpeed(boolean p2) { return p2 ? 0.85 : 0.75; }

    /** Gancho azul: avanço em blocos e meia abertura em graus. */
    private static final double HOOK_ADVANCE = 2.5, HOOK_HALF = 69;

    /** Alcance real da investida: percurso mais a frente do corpo. */
    private double chargeReach(boolean p2, boolean brief) {
        return (brief ? SHORT_CHARGE : activeOf(CHARGE, false)) * chargeSpeed(p2) + 2.2;
    }

    @Override
    public com.ohm.combat.Cue cue(float pt) {
        int st = state(), atk = attack();
        if (st != WINDUP && st != ACTIVE) return null;
        boolean p2 = phase2();
        float prep = prepOf(atk, p2), age = stateTick() + pt - 1 + (st == ACTIVE ? prep : 0);
        int id = getId() * 16 + atk;
        return switch (atk) {
            case HOOK -> st == ACTIVE && age > prep + 4 ? null : new com.ohm.combat.Cue(id, com.ohm.combat.Cue.Kind.BLUE, age, prep + 2, com.ohm.combat.Lunge.locked(age, prep + 2), getYRot(), getPosition(pt),
                    species().reach(HOOK) + com.ohm.combat.Lunge.rest(age, prep + 2, HOOK_ADVANCE), HOOK_HALF, prep + 4);
            case CHARGE -> {
                double done = st == ACTIVE ? (age - prep) * chargeSpeed(p2) : 0;
                yield new com.ohm.combat.Cue(id, com.ohm.combat.Cue.Kind.RED, age, prep, age >= prep - CHARGE_LOCK, getYRot(), getPosition(pt),
                        Math.max(2.4, chargeReach(p2, drag()) - done), 1.9, prep + activeOf(CHARGE, p2));
            }
            case PULSE -> new com.ohm.combat.Cue(id, com.ohm.combat.Cue.Kind.AMBER_RING, age, prep, true, getYRot(), position().add(0, 2.6, 0), pulseRadius(), 0, prep + PULSE_TRAVEL);
            case ECHO -> {
                Vec3 f = com.ohm.combat.Cue.dir(getYRot());
                yield new com.ohm.combat.Cue(id, com.ohm.combat.Cue.Kind.AMBER_FAN, age, prep, age >= prep - ECHO_LOCK, getYRot(),
                        position().add(f.scale(ECHO_FROM)), species().reach(ECHO), ECHO_HALF, prep + ECHO_REPEAT);
            }
            case MOUTH -> mouthCue(id, pt);
            case LASH -> new com.ohm.combat.Cue(id, com.ohm.combat.Cue.Kind.AMBER_RING, age, prep, true, getYRot(), position().add(0, 2.6, 0), species().reach(LASH), 0, prep + LASH_TRAVEL);
            case LEAP, DIVE -> {
                int n = activeOf(atk, p2), show = atk == DIVE ? Salto.EMERGE : n + LEAP_LOCK; // desde que o lugar para de seguir a pessoa
                float a = age - prep - (n - show);
                yield a < 0 ? null : new com.ohm.combat.Cue(id, com.ohm.combat.Cue.Kind.AMBER_SPOT, a, show, true, getYRot(), new Vec3(entityData.get(LAND)), species().reach(atk), 0, show + 4);
            }
            case SEAM -> new com.ohm.combat.Cue(id, com.ohm.combat.Cue.Kind.BLUE, age, prep + 2, age >= SEAM_LOCK, getYRot(), getPosition(pt), species().reach(SEAM), SEAM_HALF, prep + 4);
            default -> null;
        };
    }

    private com.ohm.combat.Cue mouthCue(int id, float pt) {
        int a = entityData.get(MOUTH_AGE);
        return a < 0 ? null : new com.ohm.combat.Cue(id, com.ohm.combat.Cue.Kind.RED_SPOT, a + pt, BITE, true, getYRot(), new Vec3(entityData.get(MOUTH_AT)), species().reach(MOUTH), 0, BITE + 5, 0, true);
    }

    /** O que corre fora do golpe do corpo: a boca atrasada da revanche e as duas fendas da costura. */
    @Override
    public java.util.List<com.ohm.combat.Cue> extra(float pt) {
        java.util.List<com.ohm.combat.Cue> l = new java.util.ArrayList<>(3);
        int st = state(), atk = attack();
        if (entityData.get(MOUTH_AGE) >= 0 && (atk != MOUTH || st != WINDUP && st != ACTIVE)) l.add(mouthCue(-getId() * 16 - 1, pt));
        if (atk == SEAM && st == WINDUP && stateTick() >= SEAM_LOCK) for (int s = -1; s <= 1; s += 2)
            l.add(new com.ohm.combat.Cue(-getId() * 16 - (s < 0 ? 2 : 3), com.ohm.combat.Cue.Kind.AMBER_LINE, stateTick() + pt - 1 - SEAM_LOCK, RIP - SEAM_LOCK, true, getYRot(), seam(s), SEAM_LONG, SPLIT, RIP - SEAM_LOCK + 14));
        if (hail.any()) hail.cues(l, -getId() * 2 - 1, tickCount + pt);
        return l;
    }

    /** Começo da fenda de um lado do corredor. */
    private Vec3 seam(int side) {
        Vec3 f = com.ohm.combat.Cue.dir(getYRot());
        return position().add(f.scale(SEAM_FROM)).add(-f.z * SIDE * side, 0, f.x * SIDE * side);
    }

    @Override public double[] jaw() { return attack() == SEAM ? new double[] {1.3, 7.2, 0.95} : new double[] {1.7, 2.9, 0.75}; }
    @Override public double[] back() { return new double[] {4.0, 2.0}; }

    /** O eco já foi apresentado (doc 009: a primeira oportunidade válida da fase 2 é dele). */
    private boolean echoShown, dragShown;
    /** Ticks desde a entrada na fase 2 (segundo rugido mais grave: o ritmo muda). */
    private int p2Age = -1, p2Moves;
    private static final boolean DEBUG = Boolean.getBoolean("ohm.debug");

    /** Uma linha por golpe iniciado ou interrompido, só com -Dohm.debug=true (doc 010 §6). */
    private void dbg(String what, int atk, double d) {
        if (DEBUG) com.ohm.OhmMod.LOGGER.info("[OHM] Devorador {} golpe={} fase={} dist={}", what, atk, phase2 ? 2 : 1, String.format("%.1f", d));
    }
    /** Garra errou e ficou presa no chão (flanco exposto). */
    private boolean clawStuck;

    /** Duração do aviso e do golpe ativo (ticks), para o modelo cronometrar a pose pelo mesmo relógio (0.6.5). */
    public int prepOf(int atk, boolean p2) { return species().beat(atk, p2 ? 1 : 0).prep() + shift(atk); }
    /** Quanto este preparo foge do tempo decorado; só vale para o golpe em curso. */
    private int shift(int atk) { int s = state(); return atk == attack() && (s == WINDUP || s == ACTIVE) ? entityData.get(TEMPO) : 0; }
    /** Ensinando, na campanha, o sinal continua inteiro; depois disso só o corpo dele avisa. */
    @Override public boolean veiled() { return entityData.get(MEMORY) || stage() > 0; }
    /** Debaixo da terra: só o monte que anda se vê. */
    public boolean buried() { return attack() == DIVE && (state() == ACTIVE || state() == WINDUP && stateTick() > 13); }
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (HAIL.equals(key) && level().isClientSide) hail.read(entityData.get(HAIL), tickCount);
    }
    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
    public int activeOf(int atk, boolean p2) { return species().beat(atk, p2 ? 1 : 0).active(); }
    public double pulseRadius() { return species().reach(PULSE); }

    private com.ohm.creature.Blow.Beat timing(int atk) {
        var b = species().beat(atk, phase2 ? 1 : 0);
        int t = shift(atk);
        return t == 0 ? b : new com.ohm.creature.Blow.Beat(b.prep() + t, b.active(), b.recover());
    }

    /**
     * 0.10.29: quanto este preparo dura além da ficha. Ensinando, só o que falta para dar tempo de fugir; depois, um terço mais lento. Pulso, boca e costura
     * contam o tempo no próprio gesto e ficam como estão.
     */
    private int slack(int atk) {
        int own = species().beat(atk, phase2 ? 1 : 0).prep();
        if (!poised(atk)) return 0;
        int need = switch (atk) { case CHARGE -> CHARGE_LOCK + 5; case ECHO -> ECHO_LOCK + 5; case LEAP -> LEAP_LOCK + 5; case LASH -> 19; default -> 0; };
        boolean taught = repeat == NONE && attacksDone > 4;
        return Math.max(taught ? (int) Math.round(own * (!wild() ? 1.3 : stage() == 0 ? 1.15 : 1)) : own, need) - own + (taught ? TEMPI[random.nextInt(TEMPI.length)] : 0);
    }

    /** O modelo chega cedo à pose armada e a segura até o golpe sair. */
    public boolean poised(int atk) { return atk != PULSE && atk != MOUTH && atk != SEAM; }

    private void setState(int s, int atk) {
        if (s != WINDUP && s != ACTIVE) {
            entityData.set(DRAG, false);
            if (owed > 0) { entityData.set(EXPOSED, Math.max(entityData.get(EXPOSED), owed)); owed = 0; }
        }
        if (s == WINDUP) entityData.set(TEMPO, slack(atk));
        entityData.set(STATE, s);
        entityData.set(ATTACK, atk);
        entityData.set(STATE_TICK, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        ServerLevel sl = (ServerLevel) level();
        int a = age() + 1;
        entityData.set(AGE, a);
        if (a <= (wild() ? WILD_END : INTRO_END) && state() == INTRO) {
            if (wild()) emerge(sl, a);
            else intro(sl, a);
            return;
        }
        if (state() == INTRO) {
            setState(WAIT, NONE);
            setInvulnerable(false);
        }
        if (com.ohm.combat.Lesson.holds(this)) { // lição aberta: o golpe espera no quadro em que estava
            getNavigation().stop();
            setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
            hail.clear();
            hailing(sl);
            return;
        }
        entityData.set(STATE_TICK, stateTick() + 1);
        if (!turning()) entityData.set(EXPOSED, Math.max(0, entityData.get(EXPOSED) - 1)); // a abertura espera a transformação
        entityData.set(HEAL_BLOCKED, Math.max(0, entityData.get(HEAL_BLOCKED) - 1));
        if (!pitSealed) sealPit(sl);
        if (committed()) setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0); // nada de fora desloca o golpe; o avanço dele se escreve adiante
        mouthTick(sl);
        hailing(sl);
        if (lashRest > 0) lashRest--;
        if (state() == FINISHING) { finishing(sl, stateTick()); return; }
        if (!committed() && com.ohm.combat.Control.holds(this) || com.ohm.combat.Juggle.held(this) || com.ohm.combat.Lei.held(this)) { getNavigation().stop(); return; } // a inteligência dele mora aqui, fora do alcance de setNoAi
        fight(sl);
        // Passos pesados enquanto anda (seis patas: um baque a cada tripé).
        if (!getNavigation().isDone() && tickCount % 13 == 0 && state() != ACTIVE) sound(OhmSounds.DEVOURER_STEP.get(), 2.2f, 0.9f + random.nextFloat() * 0.15f);
    }

    @Override
    public void die(DamageSource src) {
        boolean first = !level().isClientSide && !isRemoved() && !dead;
        if (first) sound(OhmSounds.DEATH_ECHO.get(), 4.0f, 1.0f); // o último eco falha
        super.die(src);
        if (!first || !dead || !wild() || !(level() instanceof ServerLevel sl)) return;
        hail.clear();
        hailing(sl);
        entityData.set(MOUTH_AGE, -1);
        entityData.set(STATE, CHASE);
        sound(OhmSounds.extra("chefe34_quebra"), 4f, 0.9f);
        if (rank() == com.ohm.creature.Rank.BOSS && com.ohm.yard.Yard.stages(this)) cine(sl, "queda:" + getId() + ":" + fallTicks());
    }

    /** Quanto dura a queda (ticks): os vinte do jogo não cabiam nela. O encontro já acabou em {@link #die}. */
    public static final int FALL = 58;

    @Override
    protected void tickDeath() {
        deathTime++;
        if (wild() && level() instanceof ServerLevel sl) {
            if (deathTime == REEL) sound(OhmSounds.DEVOURER_ROAR.get(), 3.6f, 0.5f);
            if (deathTime == floored()) {
                sound(OhmSounds.extra("chefe34_tomba"), 4f, 1f);
                com.ohm.combat.WeaponFx.boss(sl, BossScene.FALL, position(), com.ohm.combat.Cue.dir(getYRot()), 3.6);
            }
            if (deathTime == floored() + 16) sound(OhmSounds.extra("chefe34_silencio"), 3f, 1f);
        }
        if (deathTime < fallTicks() || level().isClientSide || isRemoved()) return;
        level().broadcastEntityEvent(this, (byte) 60);
        remove(RemovalReason.KILLED);
    }

    // ------------------------------------------------------------------ entrada
    /** Células da tampa de lajes sobre a fenda (dx, dz). */
    private static final java.util.List<int[]> CELLS = new java.util.ArrayList<>();
    private static final int[][] CLAW_A = {{-2, -1}, {-1, -1}, {-2, 0}}, CLAW_B = {{2, 1}, {1, 1}, {2, 0}};

    static {
        for (int dx = -4; dx <= 4; dx++) for (int dz = -2; dz <= 2; dz++) if (Math.abs(dx) + Math.abs(dz) <= 5) CELLS.add(new int[] {dx, dz});
    }

    /** Cobre a fenda com lajes intactas, se ainda estiver aberta (só antes da entrada do Devorador). */
    public static void coverPit(ServerLevel sl) {
        BlockPos f = BlockPos.containing(Layout.BOSS_FISSURE);
        if (!sl.isLoaded(f) || !sl.getBlockState(f.below()).isAir()) return;
        if (!sl.getEntitiesOfClass(Devorador.class, new net.minecraft.world.phys.AABB(f).inflate(40)).isEmpty()) return;
        for (int[] c : CELLS) {
            BlockPos p = f.offset(c[0], -1, c[1]);
            if (sl.getBlockState(p).isAir()) sl.setBlock(p, OhmBlocks.ARENA_SLAB.get().defaultBlockState(), 2);
        }
    }

    private void slab(ServerLevel sl, int dx, int dz, int stage) {
        BlockPos p = fissure().offset(dx, -1, dz);
        var st = sl.getBlockState(p);
        if (stage == 0) {
            if (st.isAir()) sl.setBlock(p, OhmBlocks.ARENA_SLAB.get().defaultBlockState(), 2);
        } else if (stage == 1) {
            if (st.is(OhmBlocks.ARENA_SLAB.get())) sl.setBlock(p, OhmBlocks.ARENA_SLAB_CRACKED.get().defaultBlockState(), 2);
        } else if (st.is(OhmBlocks.ARENA_SLAB.get()) || st.is(OhmBlocks.ARENA_SLAB_CRACKED.get())) {
            sl.levelEvent(2001, p, net.minecraft.world.level.block.Block.getId(st)); // poeira e som de quebra, uma vez
            sl.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }
    }

    private void intro(ServerLevel sl, int a) {
        if (a == 1) {
            if (getY() < Layout.GROUND) setPos(getX(), Layout.GROUND, getZ());
            setNoGravity(true);
            noPhysics = true;
            for (int[] c : CELLS) slab(sl, c[0], c[1], 0); // a clareira está inteira antes de ele chegar
        }
        // 0–0,7 s: silêncio, seixos caem junto às botas de Tess.
        if (a < 14 && a % 3 == 0) {
            for (Survivor tess : sl.getEntitiesOfClass(Survivor.class, getBoundingBox().inflate(30), t -> t.role() == Survivor.Role.TESS)) {
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRAVEL.defaultBlockState()),
                        tess.getX(), tess.getY() + 0.1, tess.getZ(), 3, 0.4, 0.05, 0.4, 0.02);
            }
        }
        if (a == 3) sound(OhmSounds.QUAKE.get(), 0.6f, 0.35f);
        // 0–2 s: a fenda levanta raízes ao longo da junta central (só racha; ainda não abre).
        if (a >= 14 && a < ROOTS_END) {
            if (a % 4 == 0) {
                double off = (a - 14) / 26.0 * 8 - 4;
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()),
                        fissure().getX() + 0.5 + off, Layout.GROUND + 0.2, fissure().getZ() + 0.5, 8, 0.4, 0.15, 0.6, 0.12);
            }
            if (a == 16 || a == 26 || a == 36) sound(OhmSounds.ROOT_SNAP.get(), 2.0f, 0.9f + (a - 16) / 80f);
            if (a == 20) for (int[] c : CELLS) if (Math.abs(c[0]) + Math.abs(c[1]) <= 1) slab(sl, c[0], c[1], 1);
            if (a == 32) for (int[] c : CELLS) if (Math.abs(c[1]) == 0) slab(sl, c[0], c[1], 1);
        }
        // 2–4 s: dois ganchos perfuram lados opostos e TRAVAM no ponto de contato (o modelo segura a pose).
        if (a == HOOK_A) { for (int[] c : CLAW_A) slab(sl, c[0], c[1], 1); sound(OhmSounds.CLAW_WHOOSH.get(), 2.0f, 0.7f); }
        if (a == HOOK_A + 4) { for (int[] c : CLAW_A) slab(sl, c[0], c[1], 2); sound(OhmSounds.PILLAR_HIT.get(), 2.0f, 0.7f); }
        if (a == HOOK_B) { for (int[] c : CLAW_B) slab(sl, c[0], c[1], 1); sound(OhmSounds.CLAW_WHOOSH.get(), 2.0f, 0.65f); }
        if (a == HOOK_B + 4) { for (int[] c : CLAW_B) slab(sl, c[0], c[1], 2); sound(OhmSounds.PILLAR_HIT.get(), 2.0f, 0.65f); }
        // 4–6 s: o corpo torce, os outros quatro membros empurram as lajes e o dorso rompe a estrada.
        if (a >= HOOKS_END && a < EMERGE) {
            float r = (a - HOOKS_END) / (float) (EMERGE - HOOKS_END - 4) * 5.5f;
            for (int[] c : CELLS) {
                int m = Math.abs(c[0]) + Math.abs(c[1]);
                if (m <= r + 1) slab(sl, c[0], c[1], 1);
                if (m <= r - 0.5f) slab(sl, c[0], c[1], 2);
            }
            if (a % 9 == 0) sound(OhmSounds.SLAB_FALL.get(), 2.5f, 0.8f + sl.random.nextFloat() * 0.2f);
            if (a == 96 || a == 108) sound(OhmSounds.DEVOURER_STEP.get(), 3.0f, 0.8f);
            if (a % 6 == 0) {
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()),
                        getX(), Layout.GROUND + 1.0, getZ(), 6, 1.6, 0.5, 1.6, 0.05);
            }
        }
        if (a == EMERGE - 4) for (int[] c : CELLS) slab(sl, c[0], c[1], 2);
        // O rugido inteiro (inspiração 1,25 s → ataque → cauda de eco): começa antes para o pico cair em ROAR_AT.
        if (a == ROAR_AT - 25) sound(OhmSounds.ROAR_FULL.get(), 4.0f, 1.0f);
        // 6 s: a massa assenta (um passo pesado), depois a garganta infla.
        if (a == EMERGE) { sealPit(sl); sound(OhmSounds.DEVOURER_STEP.get(), 3.5f, 0.65f); }
        Player near = level().getNearestPlayer(this, 64);
        if (near != null && a >= EMERGE) face(near.position(), a >= 150 ? 6f : 2f);
        if (near != null && a == ROAR_AT + 4) getNavigation().moveTo(near, 0.55); // já avança durante o deslize da câmera
        if (a == INTRO_END - 2) getNavigation().stop();
    }

    /** Salto da apresentação: o estado final aplicado uma única vez (arena rompida, fenda selada). */
    public void skipIntro() {
        if (state() != INTRO || age() >= INTRO_END || !(level() instanceof ServerLevel sl)) return;
        for (int[] c : CELLS) slab(sl, c[0], c[1], 2);
        sealPit(sl);
        entityData.set(AGE, INTRO_END);
    }

    /** A fenda se fecha debaixo dele: chão de rocha rachada para a luta (e para ele não cair). */
    private void sealPit(ServerLevel sl) {
        pitSealed = true;
        noPhysics = false;
        setNoGravity(false);
        BlockPos f = fissure();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > 5) continue;
                for (int dy = -6; dy <= -1; dy++) {
                    BlockPos p = f.offset(dx, dy, dz);
                    if (sl.getBlockState(p).isAir()) {
                        sl.setBlock(p, dy == -1 ? OhmBlocks.FISSURE_ROCK.get().defaultBlockState() : Blocks.DEEPSLATE.defaultBlockState(), 2);
                    }
                }
            }
        }
        if (getY() < Layout.GROUND) setPos(getX(), Layout.GROUND, getZ());
    }

    // ------------------------------------------------------------------ luta
    /** O chefe luta com o grupo inteiro: todos os que estão na arena participam da mesma parada. */
    @Override
    public boolean engages(ServerPlayer sp) {
        return sp.isAlive() && !sp.isSpectator() && !sp.isCreative() && distanceToSqr(sp) < 40 * 40;
    }

    private ServerPlayer targetPlayer() {
        ServerPlayer best = null;
        double bd = 40 * 40;
        for (ServerPlayer p : ((ServerLevel) level()).players()) {
            if (!p.isAlive() || p.isSpectator() || p.isCreative()) continue;
            double d = p.distanceToSqr(this);
            if (d < 40 * 40 && p.getUUID().equals(focus)) return p; // a vez de quem ele escolheu entre dois avisos
            if (d < bd) {
                bd = d;
                best = p;
            }
        }
        return best;
    }

    private void fight(ServerLevel sl) {
        ServerPlayer p = targetPlayer();
        int st = state(), t = stateTick();
        blind = false;
        if (p != null && (st == WINDUP || st == ACTIVE) && !p.getUUID().equals(target)) { // o alvo do golpe não muda no meio dele
            if (sl.getPlayerByUUID(target == null ? p.getUUID() : target) instanceof ServerPlayer q && q.isAlive() && !q.isSpectator() && !q.isCreative() && q.distanceToSqr(this) < 40 * 40) p = q;
            else blind = true;
        }
        if (p == null) {
            entityData.set(MOUTH_AGE, -1);
            joined.clear();
            hail.clear();
            hunt.follow(this, java.util.List.of());
            if (st != WAIT) setState(WAIT, NONE);
            goHomeAndRest();
            return;
        }
        if (!blind) target = p.getUUID();
        hunt.follow(this, fighters(sl));
        // 0.7.1 (doc 016): Pressão a partir de ~65% de vida, Desespero abaixo de 30%. O limiar só vale entre golpes:
        // um golpe já anunciado nunca é interrompido ao cruzá-lo.
        boolean between = st != WINDUP && st != ACTIVE;
        boolean nowPhase2 = between && due || phase2;
        if (between && stage() < 2 && getHealth() < despairAt() && phase2) {
            entityData.set(STAGE, 2);
            chain.clear();
            sound(OhmSounds.DEVOURER_ROAR.get(), 4.5f, 0.55f);  // rugido rachado
            sound(OhmSounds.DEVOURER_ROAR.get(), 3.0f, 1.25f);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()), getX(), getY() + 3, getZ(), 60, 1.2, 0.8, 1.2, 0.2);
            dbg("desespero", NONE, distanceTo(p));
            if (wild()) {
                rage = 40;
                hail.clear();
                if (st == RECOVER) setState(CHASE, NONE);
                com.ohm.combat.WeaponFx.boss(sl, BossScene.SECOND_MOUTH, position(), com.ohm.combat.Cue.dir(getYRot()), 2.4);
                show(sl, 40);
            }
        }
        if (rage > 0) {
            rage--;
            cooldown = Math.max(cooldown, 8);
            getNavigation().stop();
            return;
        }
        if (stage() == 2 && tickCount % 6 == 0) {
            // Carapaça rachada: lascas caem e o brilho do órgão escapa pelas fendas.
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()), getX(), getY() + 3.2, getZ(), 2, 0.9, 0.3, 0.9, 0);
            sl.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.78f, 0.53f, 0.62f), 1.2f), getX(), getY() + 2.6, getZ(), 3, 0.5, 0.4, 0.5, 0);
        }
        if (nowPhase2 && !phase2) {
            entityData.set(STAGE, Math.max(1, stage()));
            phase2 = true;
            entityData.set(PHASE2, true);
            if (anchor == null) dropPlate();
            onPhase2.accept(this);
            chain.clear();
            chained = false;
            getNavigation().stop();
            if (st == RECOVER) setState(CHASE, NONE);
            com.ohm.combat.WeaponFx.boss(sl, BossScene.SECOND_MOUTH, position(), com.ohm.combat.Cue.dir(getYRot()), 2.4);
            sound(OhmSounds.extra("devora26_boca"), 3.4f, 0.8f);
            if (wild()) { hail.clear(); show(sl, 40); }
            p2Age = 0; // 0.6.5: os discos abrem primeiro (0,5 s); o rugido vem depois, em dois tempos
        }
        if (p2Age >= 0 && p2Age < 40) {
            p2Age++;
            if (p2Age == 10) sound(OhmSounds.DEVOURER_ROAR.get(), 4.0f, 0.85f);
            if (p2Age == 26) sound(OhmSounds.DEVOURER_ROAR.get(), 3.2f, 0.62f); // segundo rugido, grave
            if (p2Age == shiftTicks() && !turned) { // o que passou do limiar entra agora, no começo da segunda fase
                turned = true;
                due = false;
                if (excess > 0) super.setHealth(Math.max(1, getHealth() - excess));
                excess = 0;
                cooldown = Math.max(cooldown, 14);
            }
            if (p2Age <= shiftTicks()) { getNavigation().stop(); return; }
        }
        regenerate(sl);
        switch (st) {
            case WAIT -> {
                if (distanceTo(p) < species().territory()) {
                    join(p);
                    setState(CHASE, NONE);
                    cooldown = 32; // >= 1,5 s de controle antes do primeiro golpe
                } else {
                    goHomeAndRest();
                }
            }
            case CHASE -> {
                face(p.position(), 6f);
                double d = distanceTo(p);
                join(p);
                if (hunting(sl, p, d)) return;
                if (unstick(p, d > 3.5 || !getNavigation().isDone())) return; // contornando: não arma golpe no meio
                if (retreat > 0) retreat--; // recuando para ganhar espaço da investida: não reaproxima
                else if (d > 3.5) getNavigation().moveTo(p, attacksDone < 4 ? 1.0 : stage() == 2 ? 1.45 : phase2 ? 1.3 : 1.2); // perseguição mais agressiva
                else getNavigation().stop();
                // Enquanto a abertura é ensinada (primeiro ciclo) ou há conversa obrigatória, não arma outro golpe.
                boolean teaching = exposed() && attacksDone <= 3;
                if (teaching || com.ohm.campaign.Talk.busy(p)) cooldown = Math.max(cooldown, 6);
                if (--cooldown <= 0) {
                    int atk = choose(p, d);
                    if (atk != NONE) {
                        begin(sl, atk);
                    }
                }
            }
            case WINDUP -> {
                int atk = attack();
                int lockAt = timing(atk).prep() - CHARGE_LOCK;
                int echoAt = timing(atk).prep() - ECHO_LOCK;
                // 0.10.3: o contato do gancho é o segundo tick ativo, então o bote começa dois ticks antes do fim do preparo.
                boolean lunging = atk == HOOK && com.ohm.combat.Lunge.step(this, blind ? null : p, timing(HOOK).prep() + 2 - t, HOOK_ADVANCE, 3.2);
                if (atk == SEAM) seamWindup(sl, t);
                if (blind || atk == MOUTH || atk >= LEAP && timing(atk).prep() - t <= (atk == LEAP ? LEAP_LOCK : 4)) { if (atk == LEAP && timing(atk).prep() - t == LEAP_LOCK) aimLeap(p, LEAP); } // a boca já tem lugar; sem alvo, ele não gira para outro
                else if (atk == CHARGE ? t < lockAt : atk == ECHO ? t < echoAt : atk == SEAM ? t < SEAM_LOCK : !lunging) face(p.position(), atk == CHARGE ? 10f : atk == HOOK ? 9f : 6f);
                if (atk == CHARGE && t == lockAt || atk == ECHO && t == echoAt) {
                    // 0.8.0: a faixa, o corpo e o golpe usam o mesmo giro; depois daqui ele não vira mais.
                    setYRot(com.ohm.combat.Cue.netYaw(getYRot()));
                    yBodyRot = yHeadRot = getYRot();
                    if (atk == CHARGE) {
                        chargeDir = com.ohm.combat.Cue.dir(getYRot());
                        sound(OhmSounds.CRAWLER_RUMBLE.get(), 3.5f, 0.4f);
                    } else sound(OhmSounds.ROOT_SNAP.get(), 2.4f, 0.55f);
                }
                if (atk == CHARGE && t >= lockAt && t % 4 == 0 && chargeDir != null) {
                    // Dois sulcos riscam o chão na trajetória real.
                    Vec3 side = new Vec3(-chargeDir.z, 0, chargeDir.x).scale(1.3);
                    for (int i = 2; i <= (shortCharge ? 7 : 14); i += 2) { // o risco mostra o alcance real
                        Vec3 c = position().add(chargeDir.scale(i));
                        for (Vec3 o : new Vec3[] {side, side.reverse()}) {
                            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()),
                                    c.x + o.x, Layout.GROUND + 0.05, c.z + o.z, 1, 0.1, 0, 0.1, 0);
                        }
                    }
                }
                if (atk == ECHO && t % 3 == 0) {
                    // A pata dianteira sobe; poeira cai do gancho.
                    Vec3 f = position().add(getLookAngle().multiply(1, 0, 1).normalize().scale(2.6));
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), f.x, getY() + 2.5, f.z, 3, 0.3, 0.2, 0.3, 0);
                }
                int left = timing(atk).prep() - t;
                // 0.8.0: os sinais são desenhados pelo cliente a partir deste mesmo relógio (Cue/Telegraph). Aqui ficam o som,
                // a poeira e a explicação da primeira vez de cada cor.
                if ((atk == HOOK || atk == SEAM) && (left == 8 || left == 4)) sound(OhmSounds.CRAWLER_CLICK.get(), 2.4f, left == 8 ? 1.1f : 1.45f); // clique duplo
                if (atk == CHARGE && t == 6) sound(OhmSounds.DEVOURER_STEP.get(), 3.0f, 0.5f); // patas se ancoram
                if (t >= 3 && left > 8 && atk != CLAW && atk < LEAP) {
                    var topic = blue(atk) ? com.ohm.combat.Lesson.Topic.AZUL : atk == CHARGE || atk == MOUTH ? com.ohm.combat.Lesson.Topic.VERMELHO : com.ohm.combat.Lesson.Topic.AMBAR;
                    if (distanceTo(p) < (atk == CHARGE ? 22 : 14) && com.ohm.combat.Lesson.begin(p, this, topic)) return;
                }
                if (atk == CHARGE && shortCharge && t % 3 == 1) {
                    // Arraste: um gancho raspa o chão enquanto a garupa baixa.
                    sound(OhmSounds.CRAWLER_SCRATCH.get(), 1.6f, 0.55f);
                }
                if (atk == PULSE && t == 1 && !coverShown) {
                    coverShown = true;
                    onFirstPulse.accept(this); // Tess aponta as pedras com glifo
                }
                if (atk == PULSE && t % 2 == 0) {
                    // A poeira é puxada para dentro da garganta antes da onda.
                    for (int i = 0; i < 4; i++) {
                        double a = random.nextDouble() * Math.PI * 2, r = 4 + random.nextDouble() * 5;
                        double px = getX() + Math.cos(a) * r, pz = getZ() + Math.sin(a) * r;
                        sl.sendParticles(ParticleTypes.POOF, px, Layout.GROUND + 0.3, pz, 0, (getX() - px) * 0.08, 0.06, (getZ() - pz) * 0.08, 1);
                    }
                }
                if (atk == PULSE && t % 4 == 0) {
                    // O órgão incha: aviso do pulso (o anel no chão é do Telegraph, com o mesmo teste de cobertura do dano).
                    if (t == 4 || t == 28) sound(OhmSounds.DEVOURER_INHALE.get(), 2.5f, 1.0f); // duas inspirações
                }
                if (atk == CHARGE && t % 3 == 0) {
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PODZOL.defaultBlockState()),
                            getX(), getY() + 0.1, getZ(), 6, 1.2, 0.1, 1.2, 0.1);
                }
                if (t >= timing(atk).prep()) {
                    if (atk == CHARGE) {
                        if (chargeDir == null) chargeDir = getLookAngle().multiply(1, 0, 1).normalize();
                        chargeTravel = 0;
                        sound(OhmSounds.DEVOURER_ROAR.get(), 2.5f, 1.4f);
                    }
                    setState(ACTIVE, atk);
                    dbg("executou", atk, distanceTo(p));
                    // Só conta como apresentado depois da execução visível.
                    if (atk == CHARGE && phase2 && shortCharge) dragShown = true;
                    if (atk == ECHO) echoShown = true;
                    if (atk == MOUTH) mouthShown = true;
                    if (atk == SEAM) seamShown = true;
                    if (atk == PULSE) pulse(sl);
                    if (atk >= LEAP) loose(sl, p, atk);
                    if (atk == ECHO) echoSlam(sl);
                }
            }
            case ACTIVE -> active(sl, p, t);
            case RECOVER -> {
                getNavigation().stop();
                // Quem insiste durante a volta leva a cauda. Aberto ou com a garra presa ele não responde: essa janela é do jogador.
                if (repeat == NONE && attacksDone > 4 && t > 6 && !exposed() && !clawStuck && chain.isEmpty() && lashRest == 0 && presser(sl) != null) { retort(sl); break; }
                // 0.7.1: próximo golpe da sequência depois de um intervalo curto (o gancho vem atrasado, com o aviso
                // azul inteiro). Garra presa ou aparo cancelam a sequência.
                if (!chain.isEmpty() && !clawStuck && t >= chainGap) {
                    int next = chain.poll();
                    hitThisAttack.clear();
                    dodgedThisAttack.clear();
                    entityData.set(DRAG, false);
                    lastAtk = next;
                    attacksDone++;
                    setState(WINDUP, next);
                    windupCue(sl, next);
                    dbg("sequência", next, distanceTo(p));
                    break;
                }
                if (t >= timing(attack()).recover() + (clawStuck ? 18 : 0)) {
                    clawStuck = false;
                    setState(CHASE, NONE);
                    refocus(sl, p);
                    cooldown = Math.max(mercy, attacksDone < 4 ? 22 : wild() ? stage() == 2 ? 2 : phase2 ? 4 : 8 : stage() == 2 ? 4 : phase2 ? 7 : 13);
                    int least = mercy;
                    mercy = 0;
                    if (chained) {
                        // Fim da sequência: abertura justa para contra-atacar o órgão.
                        chained = false;
                        entityData.set(EXPOSED, Math.max(entityData.get(EXPOSED), stage() == 2 ? 48 : 40));
                        cooldown = Math.max(cooldown, wild() ? 24 : 34);
                        if (phase2 && distanceTo(p) < 7) retreat = 18; // recua para abrir espaço da investida
                    }
                    if (anchor != null && pace != 1) cooldown = pace == 0 ? cooldown + 24 : Math.max(least, cooldown / 2);
                }
            }
            case STUNNED -> {
                getNavigation().stop();
                setDeltaMovement(getDeltaMovement().multiply(0, 1, 0));
                if (t % 10 == 0) sl.sendParticles(ParticleTypes.CRIT, getX(), getY() + 3.2, getZ(), 6, 0.6, 0.2, 0.6, 0.05);
                if (t >= STUN) {
                    setState(CHASE, NONE);
                    cooldown = 16;
                }
            }
            default -> { }
        }
    }

    /**
     * 0.6.0: a placa do meio do dorso se desprende de verdade: vira um bloco em queda livre que tomba ao lado
     * do corpo e fica no chão da arena (o modelo esconde a placa no mesmo instante).
     */
    private void dropPlate() {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 side = new Vec3(-Mth.sin(getYRot() * Mth.DEG_TO_RAD + Mth.HALF_PI), 0, Mth.cos(getYRot() * Mth.DEG_TO_RAD + Mth.HALF_PI));
        BlockPos at = BlockPos.containing(position().add(side.scale(2.5)).add(0, 4.5, 0));
        for (int i = 0; i < 4 && !sl.getBlockState(at).isAir(); i++) at = at.above();
        if (!sl.getBlockState(at).isAir()) return;
        net.minecraft.world.level.block.state.BlockState st = com.ohm.registry.OhmBlocks.DEVOURER_PLATE.get().defaultBlockState()
                .setValue(com.ohm.registry.OhmBlocks.Facing.FACING, getDirection());
        net.minecraft.world.entity.item.FallingBlockEntity fb = net.minecraft.world.entity.item.FallingBlockEntity.fall(sl, at, st);
        fb.setDeltaMovement(side.x * 0.25, 0.15, side.z * 0.25);
        fb.dropItem = false;
        sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK,
                com.ohm.registry.OhmBlocks.FISSURE_ROCK.get().defaultBlockState()), at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 30, 0.8, 0.4, 0.8, 0.1);
    }

    /** O corpo inteiro passa em linha reta por esta distância na direção do alvo? */
    private boolean fits(Vec3 to, double dist) {
        Vec3 dir = to.subtract(position()).multiply(1, 0, 1);
        return dir.lengthSqr() > 0.01 && com.ohm.combat.Cue.lane(level(), this, position(), dir.normalize(), dist, getBbWidth() / 2 - 0.1) >= dist - 0.3;
    }

    // ------------------------------------------------------------------ obstáculo (0.8.0, doc 018 §3)
    private Vec3 lastSpot = Vec3.ZERO, detour;
    private int stuckFor, backing, detourLeft, detourTurn;

    /**
     * Quer andar e não sai do lugar há um segundo: recua devagar, vira e vai a um ponto livre onde o corpo inteiro cabe;
     * chegando lá, a perseguição normal volta a mandar. Sem teletransporte e sem quebrar as coberturas.
     * @return true enquanto o desvio manda no movimento
     */
    private boolean unstick(ServerPlayer p, boolean wantsMove) {
        if (backing > 0) {
            backing--;
            Vec3 b = com.ohm.combat.Cue.dir(getYRot()).scale(-0.17);
            getNavigation().stop();
            setDeltaMovement(b.x, getDeltaMovement().y, b.z);
            if (backing == 0) {
                detour = freeSpot(p);
                detourLeft = detour == null ? 0 : 50;
                if (detour != null) getNavigation().moveTo(detour.x, detour.y, detour.z, 1.1);
            }
            return true;
        }
        if (detourLeft > 0) {
            detourLeft--;
            face(detour, 8f);
            if (tickCount % 10 == 0) getNavigation().moveTo(detour.x, detour.y, detour.z, 1.1);
            if (distanceToSqr(detour.x, getY(), detour.z) < 3) detourLeft = 0;
            return detourLeft > 0;
        }
        if (tickCount % 5 == 0) {
            stuckFor = wantsMove && position().distanceToSqr(lastSpot) < 0.04 ? stuckFor + 5 : 0;
            lastSpot = position();
        }
        if (stuckFor < 20) return false;
        stuckFor = 0;
        backing = 12;
        sound(OhmSounds.DEVOURER_STEP.get(), 2.2f, 0.8f);
        dbg("preso: recua e contorna", NONE, distanceTo(p));
        return true;
    }

    /** Ponto da arena com piso, corpo livre até lá e linha para o alvo; alterna o lado a cada tentativa. */
    private Vec3 freeSpot(ServerPlayer p) {
        Vec3 best = null;
        double score = -1e9;
        int turn = detourTurn++ % 2 == 0 ? 1 : -1;
        for (int i = 0; i < 12; i++) {
            double a = Math.toRadians(getYRot() + 90 + 180 + turn * i * 30);
            for (double r : new double[] {4.5, 7}) {
                Vec3 q = position().add(Math.cos(a) * r, 0, Math.sin(a) * r);
                double ax = anchor != null ? anchor.getX() + 0.5 : Layout.CLEARING_CENTER_X, az = anchor != null ? anchor.getZ() + 0.5 : Layout.roadZ(Layout.CLEARING_CENTER_X);
                if (Math.hypot(q.x - ax, q.z - az) > (anchor != null ? 14 : 20)) continue;
                if (!fits(q, r) || !level().noCollision(this, getBoundingBox().move(q.subtract(position())).inflate(0.1, -0.1, 0.1))) continue;
                Vec3 to = p.position().subtract(q).multiply(1, 0, 1);
                double open = to.lengthSqr() < 0.01 ? 0 : com.ohm.combat.Cue.lane(level(), this, q, to.normalize(), Math.min(10, to.length()), getBbWidth() / 2 - 0.1);
                double s = open - i * 0.2;
                if (s > score) { score = s; best = q; }
            }
        }
        return best;
    }

    /** DEVORADOR-002: primeiro ciclo previsível (garra → investida → pulso); depois nunca repete o mesmo golpe seguido. */
    private int choose(ServerPlayer p, double d) {
        if (repeat != NONE) return again(p, d);
        boolean los = hasLineOfSight(p);
        boolean canClaw = d < 5.0, canCharge = (phase2 ? d > 4.5 : d > 7) && d < 22 && los && fits(p.position(), Math.min(d, 6)), canPulse = d < pulseRadius() + 2;
        int pick = NONE;
        if (attacksDone < 4) {
            // Ensina na ordem; se falta distância para o golpe da vez, reposiciona em vez de trocar de golpe.
            // 0.7.0: garra, gancho azul, pulso e investida vermelha (azul e vermelho nunca seguidos no ensino).
            int want = new int[] {CLAW, HOOK, PULSE, CHARGE}[attacksDone];
            if ((want == CLAW || want == HOOK) && canClaw || want == CHARGE && canCharge || want == PULSE && canPulse) pick = want;
            else if (want == CHARGE && retreatTries >= 2 && d > 3 && los) {
                // 0.6.0: sem espaço depois de duas tentativas, a investida curta ainda é ensinada
                // (antes ela era pulada e o tutorial seguia sem ela).
                pick = CHARGE;
                retreatTries = 0;
                shortCharge = true; // sem espaço: a variante curta precisa mesmo parar cedo
            } else if (want == CHARGE && retreatTries >= 2 && retreat <= 0) {
                // Jogador colado: vai para a faixa livre do centro e tenta de novo de lá.
                BlockPos f = fissure();
                getNavigation().moveTo(f.getX() + 0.5, getY(), f.getZ() + 0.5, 1.0);
                retreat = 30;
                cooldown = 12;
                return NONE;
            } else {
                if (want == CHARGE && d <= 7) {
                    // Recua até ter espaço (mais de 7 blocos); se uma parede impedir, tenta pelo lado.
                    Vec3 away = position().subtract(p.position()).multiply(1, 0, 1).normalize();
                    if (retreatTries++ % 2 == 1) away = new Vec3(-away.z, 0, away.x);
                    getNavigation().moveTo(getX() + away.x * 7, getY(), getZ() + away.z * 7, 1.0);
                    retreat = 20;
                }
                cooldown = 10;
                return NONE;
            }
        }
        if (pick == NONE && phase2 && (!dragShown || !echoShown) && p2Moves >= 3) {
            // Três reposicionamentos sem espaço: um golpe seguro agora; o plano volta na próxima chance.
            p2Moves = 0;
            if (canClaw && lastAtk != CLAW) pick = CLAW;
            else if (canPulse && lastAtk != PULSE) pick = PULSE;
        }
        if (pick == NONE && phase2 && (!dragShown || !echoShown)) {
            // 0.6.4 (doc 010 §6): na fase 2, arraste e eco nas primeiras oportunidades seguras. Sem espaço, reposiciona
            // (nunca fica invulnerável para forçar a sequência).
            if (!dragShown) {
                if (d > 3 && d <= 11 && los) { pick = CHARGE; shortCharge = true; }
                else {
                    Vec3 to = d > 11 ? p.position() : position().add(position().subtract(p.position()).multiply(1, 0, 1).normalize().scale(4));
                    getNavigation().moveTo(to.x, getY(), to.z, 1.0);
                    cooldown = 10;
                    p2Moves++;
                    return NONE;
                }
            } else if (d < 9) pick = ECHO;
            else {
                getNavigation().moveTo(p.getX(), getY(), p.getZ(), 1.0);
                cooldown = 10;
                p2Moves++;
                return NONE;
            }
        }
        if (pick == NONE) pick = improvise(d, los, canClaw, canCharge, canPulse);
        if (pick == NONE) {
            cooldown = 10; // fora de alcance ou evitando repetir: reposiciona
            return NONE;
        }
        if (pick == CHARGE && attacksDone >= 4) shortCharge = phase2 && d <= 11; // fase 2: arraste curto de perto, longa de longe
        else if (pick == CHARGE && retreatTries != 0) shortCharge = false;
        // 0.7.1 (doc 016): Pressão alterna a garra com o gancho atrasado; Desespero encadeia até três golpes.
        // Só depois do ensino (cada golpe já foi visto sozinho) e só de perto; cada elo tem aviso completo.
        if (attacksDone >= 4 && pick == CLAW && chain.isEmpty()) {
            if (stage() == 2) {
                chain.add(HOOK);
                if (random.nextBoolean()) chain.add(CLAW);
                chainGap = anchor != null ? 14 : 6; // na revanche a boca atrasada morde antes: o gancho dá espaço a ela
            } else if (stage() == 1 && random.nextInt(3) != 0) {
                chain.add(HOOK);
                chainGap = 12; // gancho atrasado: varia o intervalo sem apagar o aviso
            }
            chained = !chain.isEmpty();
        } else if (attacksDone >= 4 && stage() > 0 && chain.isEmpty() && random.nextFloat() < (stage() == 2 ? 0.6f : 0.35f)) {
            // 0.10.30: na Pressão e no Desespero o salto e o mergulho já caem com a garra armada, e o cuspe cobre o salto.
            int next = switch (pick) { case LEAP -> CLAW; case DIVE -> HOOK; case SPIT -> LEAP; default -> NONE; };
            if (next != NONE) { chain.add(next); if (stage() == 2 && next == LEAP) chain.add(HOOK); chainGap = 8; chained = true; }
        }
        dbg("escolheu", pick, d);
        attacksDone++;
        lastAtk = pick;
        return pick;
    }

    /** Depois do ensino ele sorteia: cada golpe com um peso, nunca o mesmo duas vezes seguidas. */
    private int improvise(double d, boolean los, boolean canClaw, boolean canCharge, boolean canPulse) {
        int[] w = new int[CHOIR + 1];
        if (canClaw) { w[CLAW] = 3; w[HOOK] = 3; }
        if (canCharge) w[CHARGE] = d > 8 ? 4 : 2;
        if (canPulse) w[PULSE] = 2;
        if (los && d > 4.5 && d < 20) w[LEAP] = 3;
        if (phase2) {
            if (d > 5 && d < 26) w[SPIT] = 3;
            if (d < 9) w[ECHO] = 3;
            if (d < 14 && entityData.get(MOUTH_AGE) < 0) w[MOUTH] = mouthShown ? 2 : 5;
            if (d < 8.5 && los) w[SEAM] = seamShown ? 3 : 6;
            if (d > 3 && d < 24) w[DIVE] = 3;
        }
        if (stage() == 2 && d < 26) w[CHOIR] = 4;
        w[NONE] = 0;
        w[Math.max(0, lastAtk)] = 0;
        int sum = 0;
        for (int v : w) sum += v;
        if (sum == 0) return NONE;
        int k = random.nextInt(sum);
        for (int a = 1; a < w.length; a++) if ((k -= w[a]) < 0) return a;
        return NONE;
    }

    private void begin(ServerLevel sl, int atk) {
        getNavigation().stop();
        hitThisAttack.clear();
        dodgedThisAttack.clear();
        setState(WINDUP, atk);
        entityData.set(DRAG, atk == CHARGE && shortCharge);
        windupCue(sl, atk);
    }

    private java.util.List<ServerPlayer> fighters(ServerLevel sl) {
        java.util.List<ServerPlayer> l = new java.util.ArrayList<>();
        for (ServerPlayer q : sl.players()) if (engages(q) && joined.contains(q.getUUID())) l.add(q);
        return l;
    }
    /** Quem insiste de perto, ao alcance da cauda. */
    private ServerPlayer presser(ServerLevel sl) {
        ServerPlayer q = hunt.culprit(fighters(sl), Cacada.FURY);
        return q != null && hunt.pressed(q, Cacada.FURY) && distanceTo(q) < species().reach(LASH) ? q : null;
    }

    private void retort(ServerLevel sl) {
        ServerPlayer by = presser(sl);
        if (by != null) { hunt.answered(by); focus = by.getUUID(); }
        lashRest = 90;
        attacksDone++;
        lastAtk = LASH;
        begin(sl, LASH);
    }

    /** Resposta a quem fica longe, a quem não para de bater e a quem atira. Só depois do ensino e nunca com a garganta aberta. */
    private boolean hunting(ServerLevel sl, ServerPlayer p, double d) {
        if (repeat != NONE || attacksDone < 4 || exposed() || com.ohm.campaign.Talk.busy(p)) return false;
        if (hunt.dashing()) { getNavigation().stop(); hunt.step(this); return true; }
        if (lashRest == 0 && presser(sl) != null) { retort(sl); return true; }
        if (hunt.evade(this, 5, 6, heights())) { swish(sl); return true; }
        Vec3 to = p.position().subtract(position()).multiply(1, 0, 1).normalize(), side = new Vec3(-to.z, 0, to.x).scale(random.nextBoolean() ? 1 : -1);
        // 0.10.30: nas costas dele, o corpo sai de lado num impulso e a garra já volta recolhida para a frente de quem estava lá.
        if (hunt.behind(p)) { hunt.answered(p); if (hunt.dash(this, side.add(to.scale(-0.5)), 5.4, 7, heights())) { swish(sl); cooldown = Math.min(cooldown, 8); return true; } }
        // Guarda erguida sem largar: o gancho azul ou o pulso, que ela não resolve.
        if (hunt.shelled(p) && cooldown <= 6 && d < 6) {
            hunt.answered(p);
            int atk = lastAtk == HOOK ? PULSE : HOOK;
            attacksDone++;
            lastAtk = atk;
            begin(sl, atk);
            return true;
        }
        ServerPlayer far = hunt.culprit(fighters(sl), 99);
        if (far != null && far != p && hunt.hunted(far) && hasLineOfSight(far)) { focus = far.getUUID(); return false; } // no tick seguinte ele já é o alvo
        if (hunt.hunted(p) && hasLineOfSight(p)) {
            int[] l = phase2 ? new int[] {LEAP, SPIT, DIVE, CHARGE} : new int[] {LEAP, CHARGE}; // o cuspe fica para a segunda fase
            int atk = l[random.nextInt(l.length)];
            if (atk == CHARGE && (d < 7 || !fits(p.position(), Math.min(d, 6)))) atk = LEAP;
            hunt.answered(p);
            shortCharge = false;
            attacksDone++;
            lastAtk = atk;
            begin(sl, atk);
            return true;
        }
        if (tickCount % (wild() ? 10 : 14) != 0 || retreat > 0 || random.nextFloat() > (phase2 ? 0.42f : 0.26f)) return false;
        Vec3 cut = hunt.ahead(p, 14).subtract(position()).multiply(1, 0, 1);
        cut = cut.lengthSqr() < 0.1 ? to : cut.normalize();
        for (int k = 1; k >= -1; k -= 2) if (hunt.dash(this, d > 9 ? cut.add(side.scale(0.4 * k)) : to.scale(0.2).add(side.scale(k)), d > 9 ? 6.6 : 5, 7, heights())) { swish(sl); return true; }
        return false;
    }

    private void swish(ServerLevel sl) {
        sound(OhmSounds.extra("chefe27_passo"), 2.2f, 0.85f);
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), getX(), getY() + 0.1, getZ(), 24, 1.4, 0.1, 1.4, 0.12);
    }

    // ------------------------------------------------------------------ salto, mergulho, cuspe e coro (0.10.27)
    /** O corpo soltou o golpe. */
    private void loose(ServerLevel sl, ServerPlayer p, int atk) {
        bitten = false;
        switch (atk) {
            case LEAP -> { sound(OhmSounds.extra("chefe27_salto"), 3f, 0.8f); swish(sl); }
            case DIVE -> { aimLeap(p, DIVE); sound(OhmSounds.extra("devora27_cava"), 3f, 1f); }
            case SPIT, CHOIR -> hailOf = atk;
            case LASH -> { sound(OhmSounds.CLAW_WHOOSH.get(), 3f, 0.55f); com.ohm.combat.WeaponFx.boss(sl, BossScene.BURST, position(), com.ohm.combat.Cue.dir(getYRot()), species().reach(LASH)); }
            default -> { }
        }
    }

    private void aimLeap(ServerPlayer p, int atk) {
        Vec3 at = Salto.land(this, blind ? position().add(com.ohm.combat.Cue.dir(getYRot()).scale(5)) : p.position(), atk == LEAP ? 20 : 24, heights());
        entityData.set(LAND, at.toVector3f());
        face(at, 180);
    }

    private void flight(ServerLevel sl, ServerPlayer p, int atk, int t) {
        int n = timing(atk).active();
        if (atk == DIVE) {
            if (n - t > Salto.EMERGE && t % 3 == 0) aimLeap(p, DIVE); // por baixo ele ainda segue; quando a terra cede, o lugar é aquele
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), getX(), getY() + 0.15, getZ(), 14, 0.9, 0.15, 0.9, 0.12);
            if (t % 5 == 0) sound(OhmSounds.QUAKE.get(), 1.8f, 1.1f);
        }
        Vec3 at = new Vec3(entityData.get(LAND));
        if (!Salto.step(this, at, atk == LEAP ? VAULT : 0, t, n)) return;
        lastHit = at;
        sound(OhmSounds.extra("chefe27_queda"), 3.6f, 0.65f);
        com.ohm.combat.WeaponFx.boss(sl, atk == LEAP ? BossScene.FALL : BossScene.BURST, at, com.ohm.combat.Cue.dir(getYRot()), species().reach(atk));
        crush(sl, at, atk);
        if (wild() && com.ohm.yard.Arena.shatter(sl, this, at, 1.2)) sound(OhmSounds.SLAB_FALL.get(), 3f, 0.7f); // 0.10.34: cair sobre um abrigo o desfaz
    }

    /** Lascas de sílex cuspidas para o alto: ora onde a pessoa está, ora pouco à frente, ora ao lado. */
    private void spit(ServerPlayer p, int k) {
        Vec3 at = switch (k % 3) {
            case 0 -> hunt.ahead(p, Saraiva.FUSE * 0.5);
            case 1 -> p.position();
            default -> p.position().add(random.nextDouble() * 7 - 3.5, 0, random.nextDouble() * 7 - 3.5);
        };
        hail.mark(new Vec3(at.x, getY(), at.z), species().reach(SPIT), Saraiva.FUSE);
        if (level() instanceof ServerLevel sl) com.ohm.combat.WeaponFx.boss(sl, BossScene.OMEN, new Vec3(at.x, getY(), at.z), new Vec3(Saraiva.FUSE, BossScene.FLINTS, 0), species().reach(SPIT)); // 0.10.54: o sílex se vê no ar
        sound(OhmSounds.extra("devora27_cuspe"), 2.6f, 0.9f + random.nextFloat() * 0.2f);
    }

    /** Coro: seis bocas em roda, uma depois da outra, e a última no meio. A saída existe entre as que ainda não fecharam. */
    private void choir(ServerPlayer p) {
        Vec3 c = p.position();
        double turn = random.nextDouble() * Mth.TWO_PI;
        for (int i = 0; i < 6; i++) {
            double a = turn + i * Mth.TWO_PI / 6;
            hail.mark(new Vec3(c.x + Math.cos(a) * 4, getY(), c.z + Math.sin(a) * 4), species().reach(CHOIR), Saraiva.FUSE + 3 * i);
        }
        hail.mark(new Vec3(c.x, getY(), c.z), species().reach(CHOIR), Saraiva.FUSE + 24);
        sound(OhmSounds.DEVOURER_ROAR.get(), 3.5f, 0.7f);
    }

    private void hailing(ServerLevel sl) {
        for (Saraiva.Drop d : hail.tick()) {
            sl.playSound(null, d.at().x, d.at().y, d.at().z, hailOf == CHOIR ? OhmSounds.extra("devora26_boca") : OhmSounds.extra("chefe27_queda"), SoundSource.HOSTILE, 2.2f, 1f + random.nextFloat() * 0.2f);
            com.ohm.combat.WeaponFx.boss(sl, hailOf == CHOIR ? BossScene.GROUND_MOUTH : BossScene.HIT, d.at(), hailOf == CHOIR ? com.ohm.combat.Cue.dir(getYRot()) : new Vec3(0, BossScene.FLINTS, 0), d.r());
            crush(sl, d.at(), hailOf);
        }
        CompoundTag t = hail.news();
        if (t != null) entityData.set(HAIL, t);
    }

    private void windupCue(ServerLevel sl, int atk) {
        switch (atk) {
            case CLAW -> {
                sound(OhmSounds.CRAWLER_CLICK.get(), 2.0f, 0.5f);
                sound(OhmSounds.CRAWLER_SCRATCH.get(), 1.8f, 0.6f); // o gancho abre e raspa o cascalho
            }
            case ECHO -> {
                sound(OhmSounds.ROOT_SNAP.get(), 2.2f, 0.7f);       // aviso próprio do eco: raízes estalando sob a pata
                sound(OhmSounds.DEVOURER_STEP.get(), 2.5f, 0.6f);
            }
            case CHARGE -> sound(OhmSounds.CRAWLER_RUMBLE.get(), 3.0f, 0.6f);
            case HOOK -> {
                sound(OhmSounds.CRAWLER_CLICK.get(), 2.0f, 0.7f);
                sound(net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, 2.0f, 1.2f);
            }
            case PULSE -> sound(OhmSounds.SIGNAL.get(), 2.5f, 0.55f);
            case MOUTH -> {
                ServerPlayer p = targetPlayer();
                openMouth(lastHit != null && distanceToSqr(lastHit) < 15 * 15 ? lastHit : p != null ? p.position() : position().add(com.ohm.combat.Cue.dir(getYRot()).scale(4)));
            }
            case SEAM -> sound(OhmSounds.extra("devora26_costura"), 2.6f, 1f);
            case LEAP, DIVE -> sound(OhmSounds.extra("devora27_voz"), 3f, atk == LEAP ? 1.1f : 0.8f);
            case SPIT -> sound(OhmSounds.extra("devora27_engasgo"), 2.8f, 1f);
            case LASH -> sound(OhmSounds.extra("devora27_cauda"), 2.4f, 1.2f);
            case CHOIR -> sound(OhmSounds.extra("devora27_coro"), 3.6f, 1f);
            default -> { }
        }
    }

    private void active(ServerLevel sl, ServerPlayer p, int t) {
        int atk = attack();
        var tm = timing(atk);
        switch (atk) {
            case CLAW -> {
                if (t == 4 && hitThisAttack.isEmpty()) {
                    // Errou: a garra crava no chão e fica presa por um instante, expondo o flanco (doc 009).
                    sound(OhmSounds.GROUND_SLAM.get(), 2.5f, 1.0f);
                    clawStuck = true;
                    entityData.set(EXPOSED, 40);
                    Vec3 f = position().add(getLookAngle().multiply(1, 0, 1).normalize().scale(3));
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), f.x, Layout.GROUND + 0.2, f.z, 14, 0.4, 0.1, 0.4, 0.1);
                }
                if (t == 2) {
                    sound(OhmSounds.CLAW_WHOOSH.get(), 2.0f, 0.8f);
                    lastHit = position().add(com.ohm.combat.Cue.dir(getYRot()).scale(3.2));
                    for (ServerPlayer sp : sl.players()) {
                        Vec3 to = sp.position().subtract(position()).multiply(1, 0, 1);
                        double dist = to.length();
                        if (dist < species().reach(atk) && dist > 0.01 && to.normalize().dot(getLookAngle().multiply(1, 0, 1).normalize()) > 0.35) {
                            lastHit = sp.position();
                            resolveHit(sp, CLAW, species().damage(CLAW), 0.9, 0.3);
                        }
                    }
                    // Só na revanche da Arena, no desespero: o solo repete a garra enquanto o corpo segue. A mordida cai longe do gancho.
                    if (anchor != null && stage() == 2 && mouthShown && entityData.get(MOUTH_AGE) < 0) openMouth(lastHit);
                }
            }
            case HOOK -> {
                com.ohm.combat.Lunge.step(this, p, Math.max(0, 2 - t), HOOK_ADVANCE, 3.2);
                if (t == 2) sound(OhmSounds.CLAW_WHOOSH.get(), 2.0f, 1.1f);
                if (t >= 2 && t <= 4) {
                    for (ServerPlayer sp : sl.players()) {
                        Vec3 to = sp.position().subtract(position()).multiply(1, 0, 1);
                        double dist = to.length();
                        if (dist < species().reach(atk) && dist > 0.01 && to.normalize().dot(com.ohm.combat.Cue.dir(getYRot())) > 0.35
                                && !covered(sl, position().add(0, 1.4, 0), sp.position().add(0, 1.2, 0))) {
                            resolveHit(sp, HOOK, species().damage(HOOK), 1.0, 0.3);
                        }
                    }
                }
            }
            case CHARGE -> {
                chargeTravel++;
                double sp = chargeSpeed(phase2);
                setDeltaMovement(chargeDir.x * sp, getDeltaMovement().y, chargeDir.z * sp);
                setYRot((float) (Mth.atan2(chargeDir.z, chargeDir.x) * Mth.RAD_TO_DEG) - 90f);
                yBodyRot = yHeadRot = getYRot();
                if (t % 2 == 0) {
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PODZOL.defaultBlockState()),
                            getX(), getY() + 0.1, getZ(), 10, 1.4, 0.1, 1.4, 0.15);
                }
                if (t % 5 == 0) sound(OhmSounds.QUAKE.get(), 1.5f, 1.2f);
                for (ServerPlayer pl : sl.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(species().reach(CHARGE)))) {
                    resolveHit(pl, CHARGE, species().damage(CHARGE), 1.6, 0.5);
                }
                if (horizontalCollision && chargeTravel > 3) {
                    // Bateu numa pedra: atordoado, órgão exposto.
                    sound(OhmSounds.CRAWLER_STUN.get(), 3.0f, 0.5f);
                    sound(OhmSounds.PILLAR_HIT.get(), 3.0f, 0.8f);
                    sl.sendParticles(ParticleTypes.EXPLOSION, getX() + chargeDir.x * 2, getY() + 1.5, getZ() + chargeDir.z * 2, 2, 0.5, 0.5, 0.5, 0);
                    setDeltaMovement(Vec3.ZERO);
                    entityData.set(EXPOSED, STUN);
                    lastHit = position().add(chargeDir.scale(2));
                    setState(STUNNED, CHARGE);
                    return;
                }
                if (t >= (shortCharge ? Math.min(SHORT_CHARGE, tm.active()) : tm.active())) {
                    setDeltaMovement(Vec3.ZERO);
                    shortCharge = false;
                    setState(RECOVER, CHARGE);
                }
                return;
            }
            case MOUTH -> { } // quem morde é o chão, em mouthTick
            case SEAM -> {
                if (t == 2) {
                    sound(OhmSounds.extra("devora26_garra"), 2.8f, 1f);
                    com.ohm.combat.WeaponFx.boss(sl, BossScene.SEAM, position().add(com.ohm.combat.Cue.dir(getYRot()).scale(7.2)), com.ohm.combat.Cue.dir(getYRot()).reverse(), 1.4);
                }
                if (t >= 2 && t <= 4) for (ServerPlayer sp : sl.players()) {
                    Vec3 to = sp.position().subtract(position()).multiply(1, 0, 1);
                    double dist = to.length();
                    if (dist < species().reach(SEAM) + 0.3 && dist > 0.01 && Math.toDegrees(Math.acos(Mth.clamp(to.normalize().dot(com.ohm.combat.Cue.dir(getYRot())), -1, 1))) <= SEAM_HALF + 2
                            && !covered(sl, position().add(0, 1.4, 0), sp.position().add(0, 1.2, 0))) resolveHit(sp, SEAM, species().damage(SEAM), 0.8, 0.35);
                }
            }
            case PULSE -> waveTick(sl, t, PULSE, PULSE_TRAVEL);
            case LASH -> waveTick(sl, t, LASH, LASH_TRAVEL);
            case LEAP, DIVE -> flight(sl, p, atk, t);
            case SPIT -> { if (t % 6 == 1 && t < 30) spit(p, t / 6); }
            case CHOIR -> { if (t == 1) choir(p); }
            case ECHO -> echoTick(sl, t);
            default -> { }
        }
        if (t >= tm.active()) {
            setState(RECOVER, atk);
            if (atk == PULSE) entityData.set(EXPOSED, phase2 ? EXPOSE_AFTER_PULSE_P2 : EXPOSE_AFTER_PULSE);
            if (atk == SEAM && hitThisAttack.isEmpty() || atk == MOUTH && !bitten) entityData.set(EXPOSED, Math.max(entityData.get(EXPOSED), BELLY)); // resposta certa: o ventre abre
            int open = switch (atk) { case SPIT -> 34; case CHOIR -> 56; case LEAP -> bitten || !chain.isEmpty() ? 0 : 32; case DIVE -> bitten || !chain.isEmpty() ? 0 : 44; default -> 0; };
            if (open > 0) entityData.set(EXPOSED, Math.max(entityData.get(EXPOSED), open)); // a garganta fica à mostra depois do esforço, ou quando ele erra
            if (atk == ECHO) entityData.set(EXPOSED, 50); // depois da repetição, a garganta fica ao alcance
        }
    }

    /**
     * Eco atrasado (doc 008 §3): a pata bate e abre fissuras em leque, cortadas pelas pedras; 1,6 s depois o impacto se
     * repete no mesmo traçado. A primeira batida só marca o chão: quem fere é a repetição, uma vez. Sai ileso quem
     * deixou o leque, quem rola no instante e quem está no ar. A guarda erguida não segura (0.8.0, doc 018 §3).
     */
    private void echoSlam(ServerLevel sl) {
        echoYaw = com.ohm.combat.Cue.netYaw(getYRot());
        echoFrom = position().add(com.ohm.combat.Cue.dir(echoYaw).scale(ECHO_FROM));
        echoRays = new double[com.ohm.combat.Cue.FAN_RAYS];
        for (int i = 0; i < echoRays.length; i++)
            echoRays[i] = com.ohm.combat.Cue.fanRay(sl, this, echoFrom, com.ohm.combat.Cue.fanAngle(echoYaw, ECHO_HALF, i), species().reach(ECHO));
        lastHit = echoFrom;
        sound(OhmSounds.GROUND_SLAM.get(), 3.0f, 0.9f);
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), echoFrom.x, Layout.GROUND + 0.2, echoFrom.z, 24, 0.6, 0.1, 0.6, 0.15);
    }

    /** O ponto está no leque marcado? Entre dois raios vale o menor alcance: atrás da pedra é seguro. */
    private boolean inEcho(Vec3 p) {
        if (echoRays.length == 0) return false;
        Vec3 to = p.subtract(echoFrom).multiply(1, 0, 1);
        double d = to.length(), a = Mth.wrapDegrees(Math.toDegrees(Math.atan2(to.z, to.x)) - 90 - echoYaw);
        if (d < 0.8) return true;
        if (Math.abs(a) > ECHO_HALF + 2) return false;
        double k = Mth.clamp((a / ECHO_HALF + 1) / 2, 0, 1) * (echoRays.length - 1);
        int i = Math.min(echoRays.length - 2, (int) k);
        return d <= Math.min(echoRays[i], echoRays[i + 1]) + 0.3;
    }

    private void echoTick(ServerLevel sl, int t) {
        if (t == 15) sound(OhmSounds.QUAKE.get(), 1.5f, 1.6f);
        if (t != ECHO_REPEAT) return;
        // O segundo baque vem de baixo: grave, abafado, depois a terra.
        sound(OhmSounds.QUAKE.get(), 3.0f, 0.55f);
        sound(OhmSounds.GROUND_SLAM.get(), 2.4f, 0.6f);
        for (int i = 0; i < echoRays.length; i++) {
            double a = com.ohm.combat.Cue.fanAngle(echoYaw, ECHO_HALF, i);
            for (double r = 1.2; r < echoRays[i]; r += 1.6)
                sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()),
                        echoFrom.x + Math.cos(a) * r, Layout.GROUND + 0.2, echoFrom.z + Math.sin(a) * r, 5, 0.3, 0.25, 0.3, 0.12);
        }
        for (ServerPlayer pl : sl.players()) {
            if (pl.isSpectator() || !pl.onGround() || !inEcho(pl.position())) continue;
            if (!swollen(pl, echoFrom, 26)) area(pl, species().damage(ECHO), 0.4, 0.25);
        }
        echoRays = new double[0];
    }

    private static boolean blue(int atk) { return atk == HOOK || atk == SEAM; }

    // ------------------------------------------------------------------ a segunda boca (0.10.26, orientação 045)
    private void openMouth(Vec3 at) {
        entityData.set(MOUTH_AT, new Vec3(at.x, getY(), at.z).toVector3f());
        entityData.set(MOUTH_AGE, 0);
        bitten = false;
        level().playSound(null, at.x, at.y, at.z, OhmSounds.extra("devora26_cascalho"), SoundSource.HOSTILE, 2.4f, 1);
    }

    /** O cascalho corre para o centro e a boca fecha ali, uma vez. Fora do círculo não há golpe; a guarda não segura. */
    private void mouthTick(ServerLevel sl) {
        int a = entityData.get(MOUTH_AGE);
        if (a < 0) return;
        entityData.set(MOUTH_AGE, ++a > BITE_END ? -1 : a);
        if (a != BITE) return;
        Vec3 at = new Vec3(entityData.get(MOUTH_AT));
        sl.playSound(null, at.x, at.y, at.z, OhmSounds.extra("devora26_boca"), SoundSource.HOSTILE, 2.8f, 1);
        com.ohm.combat.WeaponFx.boss(sl, BossScene.GROUND_MOUTH, at, com.ohm.combat.Cue.dir(getYRot()), species().reach(MOUTH));
        crush(sl, at, MOUTH);
    }

    /** Quem está num círculo do chão é pego uma vez; a guarda não segura. */
    private void crush(ServerLevel sl, Vec3 at, int atk) {
        for (ServerPlayer p : sl.players()) {
            if (p.isSpectator() || p.isCreative() || !p.isAlive() || Math.abs(p.getY() - at.y) > 1.8 || Math.hypot(p.getX() - at.x, p.getZ() - at.z) > species().reach(atk) + 0.2) continue;
            boolean red = atk == MOUTH, rain = atk == SPIT || atk == CHOIR; // 0.10.30: a boca no chão segura quem fica; o resto se apara
            Vec3 from = rain ? null : at;
            var r = red ? com.ohm.combat.Strikes.resolve(p, this, false, true, 0, 6) : com.ohm.combat.Strikes.swell(p, this, from);
            com.ohm.combat.Strikes.feedback(p, r, this, red ? null : rain ? p.position().add(com.ohm.combat.Cue.dir(p.getYRot())) : at);
            if (r == com.ohm.combat.Strikes.Result.PARRIED) owed = Math.max(owed, rain ? 0 : 24);
            if (com.ohm.combat.Strikes.spared(r)) continue;
            bitten = true;
            if (p.hurt(com.ohm.combat.Strikes.piercing(this), species().damage(atk) * com.ohm.combat.Strikes.penalty(p, r, false))) {
                Vec3 k = atk == LEAP || atk == DIVE ? p.position().subtract(at).multiply(1, 0, 1).normalize().scale(1.2) : Vec3.ZERO; // o corpo inteiro arremessa; pedra e boca só erguem
                double hold = com.ohm.equip.Suits.steady(p);
                p.push(k.x * hold, 0.55 * hold, k.z * hold);
                p.hurtMarked = true;
            }
        }
    }

    private final Set<UUID> ripped = new HashSet<>();

    /** As duas fendas correm primeiro e param; o meio fica livre até a garra. Depois do rasgo elas não ferem mais: dá para sair de lado. */
    private void seamWindup(ServerLevel sl, int t) {
        if (t == SEAM_LOCK) {
            setYRot(com.ohm.combat.Cue.netYaw(getYRot()));
            yBodyRot = yHeadRot = getYRot();
            sound(OhmSounds.extra("devora26_costura"), 2.2f, 1.2f);
        }
        if (t != RIP) return;
        ripped.clear();
        sound(OhmSounds.ROOT_SNAP.get(), 2.6f, 0.8f);
        Vec3 f = com.ohm.combat.Cue.dir(getYRot());
        for (ServerPlayer p : sl.players()) for (int s = -1; s <= 1; s += 2) {
            Vec3 to = p.position().subtract(seam(s));
            double along = to.dot(f);
            if (!p.isSpectator() && p.onGround() && along > 0 && along < SEAM_LONG && Math.abs(to.x * -f.z + to.z * f.x) < SPLIT + 0.3 && ripped.add(p.getUUID())) {
                if (swollen(p, null, 0)) continue;
                // Registro próprio: a fenda não gasta a vez da garra azul que vem pelo meio.
                if (p.hurt(com.ohm.combat.Strikes.area(this), species().damage(SEAM) * 0.6f)) { p.push(0, 0.25, 0); p.hurtMarked = true; }
            }
        }
    }

    /** A vida espera no limiar da Pressão até a segunda boca existir; até 10% do que passou entra depois. */
    @Override
    public void setHealth(float h) {
        if (level().isClientSide || turned || forced || !fighting() || getHealth() <= 0 || h > pressureAt()) { super.setHealth(h); return; }
        excess = Math.min(getMaxHealth() * 0.10f, excess + Math.max(0, pressureAt() - h));
        super.setHealth(pressureAt());
        due = true;
    }

    /** Já passou da fase dada (1 ou 2). */
    public boolean past(int phase) { return phase <= 1 ? phase2 : stage() == 2; }

    /** Quem entrou nesta luta: foi escolhido por ele ou o feriu. Quem só assiste não conta. */
    private final Set<UUID> joined = new HashSet<>();

    /** A vida cresce com quem entra, na proporção que já tinha; ninguém a encolhe ao sair. */
    private void join(ServerPlayer p) {
        if (!engages(p) || !joined.add(p.getUUID())) return;
        var hp = getAttribute(Attributes.MAX_HEALTH);
        double full = species().health() * (1 + 0.6 * (joined.size() - 1));
        if (hp == null || full <= hp.getBaseValue() + 0.5 && joined.size() > 1 || Math.abs(full - hp.getBaseValue()) < 0.5) return;
        float part = getHealth() / getMaxHealth();
        hp.setBaseValue(full);
        super.setHealth((float) (full * part));
    }

    /** Em grupo, o próximo golpe procura outra pessoa. */
    private void refocus(ServerLevel sl, ServerPlayer p) {
        java.util.List<ServerPlayer> l = fighters(sl);
        focus = l.size() < 2 ? null : l.get((l.indexOf(p) + 1) % l.size()).getUUID();
    }

    private void pulse(ServerLevel sl) {
        sound(OhmSounds.DEVOURER_PULSE.get(), 4.0f, 1.0f);
        sl.sendParticles(ParticleTypes.SONIC_BOOM, getX(), getY() + 2.4, getZ(), 1, 0, 0, 0, 0);
    }

    /**
     * 0.8.0 (doc 018 §3): a onda anda. Cada viajante é decidido uma única vez, no tick em que o anel chega nele: pedra no
     * caminho protege, esquiva naquele instante evita, guarda erguida não. Além de dez blocos nada acontece.
     */
    private void waveTick(ServerLevel sl, int t, int atk, int travel) {
        double most = species().reach(atk), r1 = most * Math.min(1, t / (double) travel), r0 = most * (t - 1) / travel;
        Vec3 eye = position().add(0, 2.6, 0);
        for (ServerPlayer p : sl.players()) {
            double d = Math.hypot(p.getX() - getX(), p.getZ() - getZ());
            if (d > r1 || d > most || p.isSpectator() || Math.abs(p.getY() - getY()) > 6 || hitThisAttack.contains(p.getUUID()) || dodgedThisAttack.contains(p.getUUID())) continue;
            if (d < r0 - 1.2) { dodgedThisAttack.add(p.getUUID()); continue; } // entrou por dentro da onda que já passou
            if (covered(sl, eye, p.getEyePosition())) {
                // Atrás da pedra: só o grave chega, e a poeira bate na rocha.
                dodgedThisAttack.add(p.getUUID());
                p.playNotifySound(OhmSounds.PULSE_MUFFLED.get(), SoundSource.HOSTILE, 1.0f, 1.0f);
                continue;
            }
            if (swollen(p, position(), 26)) { dodgedThisAttack.add(p.getUUID()); continue; }
            area(p, species().damage(atk) * (float) (1 - 0.4 * d / most), 1.3 * (1 - d / most) + 0.4, 0.45);
        }
    }

    /** 0.10.30: a onda chegou a esta pessoa. Verdadeiro se ela a esquivou ou aparou; o aparo abre a garganta por {@code open} ticks no fim do golpe, e a onda segue para os outros. */
    private boolean swollen(ServerPlayer p, Vec3 from, int open) {
        var r = com.ohm.combat.Strikes.swell(p, this, from);
        com.ohm.combat.Strikes.feedback(p, r, this, from == null ? p.position().add(com.ohm.combat.Cue.dir(p.getYRot())) : from);
        if (r == com.ohm.combat.Strikes.Result.PARRIED) owed = Math.max(owed, open);
        return com.ohm.combat.Strikes.spared(r);
    }

    /** Dano de área: ignora a guarda erguida (inclusive a do Epic Fight), fere uma vez por golpe. */
    private void area(ServerPlayer p, float dmg, double push, double up) {
        hurtOnce(p, com.ohm.combat.Strikes.area(this), dmg, push, up);
    }

    /** Uma pedra entre o órgão e o ponto absorve a onda (dano, partícula e som usam este teste). */
    private boolean covered(ServerLevel sl, Vec3 from, Vec3 to) {
        HitResult hr = sl.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        return hr.getType() == HitResult.Type.BLOCK;
    }

    private boolean firstHookParryWindow = true;

    /** Depois da lição o golpe recomeça do início do preparo, com o sinal inteiro. */
    @Override
    public void restartWindup() {
        if (state() != WINDUP || !(level() instanceof ServerLevel sl)) return;
        int atk = attack();
        boolean drag = entityData.get(DRAG);
        chargeDir = null;
        hitThisAttack.clear();
        dodgedThisAttack.clear();
        setState(WINDUP, atk);
        entityData.set(DRAG, drag);
        windupCue(sl, atk);
    }

    /**
     * 0.7.0 (doc 015 §2): uma resolução por golpe e por jogador. Garra: a guarda custa vigor (sem saldo quebra) e o aparo abre;
     * esquiva deixa a garra presa. Gancho azul: novo toque de guarda até {@code Strikes.PARRY} ticks antes do contato
     * apara e abre o órgão; guarda mantida leva parte do dano e perde vigor. Investida
     * vermelha: ignora guarda e aparo; esquiva no contato evita, esquiva perfeita abre uma janela curta.
     */
    private void resolveHit(ServerPlayer p, int atk, float dmg, double push, double up) {
        if (hitThisAttack.contains(p.getUUID()) || dodgedThisAttack.contains(p.getUUID())) return;
        double back = 0.4 * com.ohm.equip.Suits.recoil(p); // antes da defesa: depois dela a guarda já não é a primeira
        var r = com.ohm.combat.Strikes.resolve(p, this, blue(atk), atk == CHARGE,
                firstHookParryWindow && !com.ohm.campaign.Tutorial.parryLearned(p) ? 8 : 4 + (blue(atk) ? com.ohm.combat.Lunge.late(stateTick() - 1) : 0), 6); // 0.7.2: a folga só vale para quem não aprendeu com os Sílex
        com.ohm.combat.Strikes.feedback(p, r, this);
        switch (r) {
            case DODGED -> dodgedThisAttack.add(p.getUUID());
            case PERFECT_DODGE -> {
                dodgedThisAttack.add(p.getUUID());
                if (atk == CHARGE) owed = Math.max(owed, 20);
            }
            case PARRIED -> {
                hitThisAttack.add(p.getUUID());
                firstHookParryWindow = false;
                chain.clear(); // o aparo quebra a sequência: a abertura é do jogador
                chained = false;
                owed = Math.max(owed, atk == SEAM ? BELLY : stage() >= 1 ? 46 : 40); // o golpe segue para os outros; o recuo e a abertura vêm no fim dele
            }
            case BLOCKED -> {
                hitThisAttack.add(p.getUUID());
                Vec3 k = p.position().subtract(position()).multiply(1, 0, 1);
                k = k.lengthSqr() < 1e-4 ? getLookAngle() : k.normalize();
                p.push(k.x * push * back, 0.05, k.z * push * back);
                p.hurtMarked = true;
            }
            // Golpe já resolvido aqui: a guarda do EF não defende de novo (dano que atravessa escudo).
            default -> {
                float mul = com.ohm.combat.Strikes.penalty(p, r, blue(atk));
                if (blue(atk)) { chain.clear(); mercy = 34; } // vigor zerado: sem segundo golpe inevitável
                hurtOnce(p, com.ohm.combat.Strikes.piercing(this), dmg * mul, push, up);
            }
        }
    }

    private final Set<UUID> dodgedThisAttack = new HashSet<>();

    private void hurtOnce(ServerPlayer p, DamageSource src, float dmg, double push, double up) {
        if (!hitThisAttack.add(p.getUUID())) return;
        if (p.hurt(src, dmg)) {
            Vec3 k = p.position().subtract(position()).multiply(1, 0, 1);
            k = k.lengthSqr() < 1e-4 ? getLookAngle() : k.normalize();
            double hold = com.ohm.equip.Suits.steady(p);
            p.push(k.x * push * hold, up, k.z * push * hold);
            p.hurtMarked = true;
        }
    }

    /** "Ecoa": fecha as feridas sozinho, a menos que o órgão tenha sido atingido há pouco. */
    private void regenerate(ServerLevel sl) {
        if (healBlocked() || getHealth() >= getMaxHealth() || !fighting() || healedTotal >= 55f) {
            healingTicks = 0;
            return;
        }
        healingTicks++;
        if (tickCount % 15 == 0) {
            heal(1.5f);
            healedTotal += 1.5f;
            sl.sendParticles(new DustParticleOptions(new Vector3f(0.66f, 0.55f, 0.94f), 1.2f),
                    getX(), getY() + 2.6, getZ(), 6, 1.0, 0.6, 1.0, 0.01);
        }
        if (healingTicks == 200) onHealing.accept(this);
    }

    private void goHomeAndRest() {
        BlockPos f = fissure();
        if (distanceToSqr(f.getX() + 0.5, getY(), f.getZ() + 0.5) > 9) getNavigation().moveTo(f.getX() + 0.5, f.getY(), f.getZ() + 0.5, 0.9);
        if (tickCount % 10 == 0 && getHealth() < getMaxHealth()) heal(4);
    }

    /** Volta a luta ao começo (o viajante caiu e voltou ao último ponto seguro). */
    public void resetFight() {
        super.setHealth(getMaxHealth());
        BlockPos f = fissure();
        getNavigation().stop();
        setDeltaMovement(Vec3.ZERO);
        teleportTo(f.getX() + 0.5, Layout.GROUND, f.getZ() + 0.5);
        if (state() != INTRO) setState(WAIT, NONE);
        entityData.set(EXPOSED, 0);
        entityData.set(HEAL_BLOCKED, 0);
        phase2 = false;
        entityData.set(PHASE2, false);
        entityData.set(STAGE, 0);
        entityData.set(MOUTH_AGE, -1);
        due = turned = mouthShown = seamShown = false;
        joined.clear();
        hail.clear();
        excess = 0;
        owed = 0;
        lastHit = null;
        focus = null;
        chain.clear();
        chained = false;
        retreat = 0;
        retreatTries = 0;
        healedTotal = 0;
        attacksDone = 0;
        dragShown = echoShown = false; // nova tentativa: a fase 2 volta a apresentar arraste e eco
        p2Moves = 0;
        p2Age = -1;
        rage = 0;
        lastAtk = NONE;
        cooldown = 32;
        shortCharge = false;
        chargesP2 = 0;
        stuckFor = backing = detourLeft = 0;
        echoRays = new double[0];
        if (level() instanceof ServerLevel sl) clearPlates(sl);
    }

    /** A placa caída é só sinal da fase 2: some quando a tentativa recomeça (nada acumula no mundo). */
    public static void clearPlates(ServerLevel sl) {
        BlockPos f = BlockPos.containing(Layout.BOSS_FISSURE);
        if (!sl.isLoaded(f)) return;
        for (BlockPos q : BlockPos.betweenClosed(f.offset(-22, -3, -22), f.offset(22, 8, 22))) {
            if (sl.getBlockState(q).is(OhmBlocks.DEVOURER_PLATE.get())) sl.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        }
    }

    private void face(Vec3 pos, float max) {
        double dx = pos.x - getX(), dz = pos.z - getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
        setYRot(Mth.approachDegrees(getYRot(), yaw, max));
        yBodyRot = getYRot();
        yHeadRot = getYRot();
    }

    private void ring(ServerLevel sl, double r, int n, net.minecraft.core.particles.ParticleOptions part) {
        for (int i = 0; i < n; i++) {
            double ang = i * Mth.TWO_PI / n;
            sl.sendParticles(part, getX() + Math.cos(ang) * r, getY() + 0.2, getZ() + Math.sin(ang) * r, 1, 0, 0.05, 0, 0);
        }
    }

    private void sound(SoundEvent s, float vol, float pitch) {
        level().playSound(null, blockPosition(), s, SoundSource.HOSTILE, vol, pitch);
    }

    // ------------------------------------------------------------------ dano
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide) return false;
        if (state() == INTRO || state() == WAIT || state() == FINISHING || isInvulnerableTo(source)) return false;
        if (wild() && turning() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (com.ohm.combat.Manifest.caught(this, source, amount)) return false; // 0.10.8: o golpe parou no ar
        // Garganta: área frontal generosa sob o pescoço (atacante dentro de ~80° da frente dele).
        boolean frontal = true;
        net.minecraft.world.entity.Entity src = source.getEntity();
        if (src != null) {
            Vec3 to = src.position().subtract(position()).multiply(1, 0, 1);
            Vec3 fwd = Vec3.directionFromRotation(0, getYRot());
            frontal = to.lengthSqr() < 1e-4 || to.normalize().dot(fwd) > 0.17;
        }
        boolean organ = exposed() && frontal;
        if (exposed() && !frontal && !guardHintShown) {
            guardHintShown = true;
            onGuardOpen.accept(this);
        }
        float mult = organ ? 1.9f : exposed() ? 0.9f : 0.4f;
        forced = source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (!forced) {
            if (buried()) mult = 0.1f;
            if (src instanceof ServerPlayer sp) {
                double d = distanceTo(sp) - getBbWidth() / 2;
                join(sp);
                hunt.struck(sp, d, !exposed());
                if (d > Cacada.AFAR && !organ) mult *= 0.6f; // de longe, a carapaça fechada segura quase tudo
            }
            amount = Math.min(amount, getMaxHealth() * (organ ? 0.16f : 0.09f) / mult); // nenhum golpe sozinho decide a luta
        }
        boolean ok;
        try { ok = super.hurt(source, amount * mult); } finally { forced = false; }
        if (ok && organ) {
            entityData.set(HEAL_BLOCKED, HEAL_BLOCK);
            ServerLevel sl = (ServerLevel) level();
            sl.sendParticles(new DustParticleOptions(new Vector3f(0.78f, 0.53f, 0.62f), 2.0f), getX(), getY() + 2.2, getZ(), 20, 0.8, 0.5, 0.8, 0.05);
            sound(OhmSounds.CRAWLER_HURT.get(), 3.0f, 0.5f);
            if (!organHitOnce) {
                organHitOnce = true;
                onFirstOrganHit.accept(this);
            }
        } else if (ok) {
            sound(OhmSounds.CRAWLER_CRACK.get(), 2.0f, 0.6f);
        }
        return ok;
    }

    @Override
    public void knockback(double strength, double x, double z) {
        // Massa de chefe: não é empurrado.
    }

    @Override public boolean isPushable() { return false; }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public boolean shouldShowName() { return false; }
    @Override protected void playHurtSound(DamageSource s) { }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ohm_age", age());
        tag.putBoolean("ohm_sealed", pitSealed);
        tag.putBoolean("ohm_phase2", phase2);
        tag.putInt("ohm_attacks", attacksDone);
        tag.putBoolean("ohm_miniboss", entityData.get(LESSER));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(AGE, Math.max(tag.getInt("ohm_age"), INTRO_END + 1));
        pitSealed = tag.getBoolean("ohm_sealed");
        // Progresso de fase mantido ao recarregar: sem nova placa nem novo rugido de transição.
        phase2 = tag.getBoolean("ohm_phase2") || getHealth() < pressureAt();
        turned = phase2;
        entityData.set(PHASE2, phase2);
        entityData.set(STAGE, getHealth() < despairAt() ? 2 : phase2 ? 1 : 0);
        attacksDone = tag.getInt("ohm_attacks");
        entityData.set(LESSER, tag.getBoolean("ohm_miniboss"));
        setState(WAIT, NONE);
        setInvulnerable(false);
        noPhysics = false;
        setNoGravity(false);
    }

    public BlockPos fissure() { return anchor != null ? anchor : BlockPos.containing(Layout.BOSS_FISSURE); }

    // ------------------------------------------------------------------ memória do pátio (0.9.0)
    /** Centro da sala do pátio (null na campanha). A luta é a mesma; só muda onde ela acontece. */
    private BlockPos anchor;
    private int repeat, pace = 1;

    /**
     * Lembrança do Devorador para o Pátio da Lanterna: sem entrada, já em pé.
     * @param stage  0 Reconhecimento, 1 Pressão, 2 Desespero (começa logo abaixo do limiar de vida)
     * @param repeat golpe a repetir (0 = luta normal)
     * @param pace   0 calmo, 1 o da campanha, 2 apertado: só o intervalo entre golpes; aviso e dano não mudam
     */
    public void asMemory(BlockPos at, int stage, int repeat, int pace) {
        anchor = at;
        entityData.set(MEMORY, true);
        species().shape(this);
        this.repeat = repeat;
        this.pace = pace;
        attacksDone = 4; // o ensino em ordem é da campanha: aqui ele já entra lutando
        entityData.set(AGE, INTRO_END + 1);
        pitSealed = true;
        setState(WAIT, NONE);
        setInvulnerable(false);
        noPhysics = false;
        setNoGravity(false);
        if (stage > 0) {
            phase2 = turned = true;
            entityData.set(PHASE2, true);
            entityData.set(STAGE, stage);
            setHealth(turnAt(stage) - 1);
        }
        if ((repeat == ECHO || repeat == MOUTH || repeat == SEAM) && !phase2) { phase2 = turned = true; entityData.set(PHASE2, true); entityData.set(STAGE, 1); } // o eco só existe na Pressão
    }

    /** Golpe escolhido no pátio: a mesma distância e a mesma linha de sempre; sem elas, reposiciona. */
    private int again(ServerPlayer p, double d) {
        boolean los = hasLineOfSight(p);
        boolean ok = switch (repeat) {
            case CLAW, HOOK -> d < 5;
            case CHARGE -> d > 5 && d < 22 && los && fits(p.position(), Math.min(d, 6));
            case PULSE -> d < pulseRadius() + 2;
            case LASH -> d < 5;
            case LEAP, SPIT, DIVE, CHOIR -> d < 24;
            default -> d < 9;
        };
        if (!ok) {
            if (repeat == CHARGE && d <= 7) {
                BlockPos f = fissure();
                Vec3 away = new Vec3(f.getX() - p.getX(), 0, f.getZ() - p.getZ());
                away = away.lengthSqr() < 1 ? getLookAngle().multiply(-1, 0, -1) : away;
                away = away.normalize().scale(9);
                getNavigation().moveTo(p.getX() + away.x, getY(), p.getZ() + away.z, 1.0);
                retreat = 24;
            }
            cooldown = 10;
            return NONE;
        }
        shortCharge = false;
        attacksDone++;
        lastAtk = repeat;
        return repeat;
    }

    public UUID targetId() { return target; }
}
