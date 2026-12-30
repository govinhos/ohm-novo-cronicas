package com.ohm.entity;

import com.ohm.combat.Cue;
import com.ohm.combat.Lesson;
import com.ohm.creature.Creatures;
import com.ohm.creature.Species;
import com.ohm.registry.OhmEntities;
import com.ohm.registry.OhmSounds;
import com.ohm.yard.Arena;
import com.ohm.yard.Santuario;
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
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Ezran, o Manto de Orun (0.10.39). A cor do manto diz de que matéria vêm os próximos golpes: cada elemento tem um de longe, um que toma o chão e um azul de perto.
 * Na primeira fase ele percorre fogo, gelo, terra e raio, sempre nessa ordem. Na segunda veste dois de uma vez: usa os golpes dos dois e o que nasce da junção.
 * 0.10.45: ao trocar de elemento ele sobe, a arena inteira troca com ele e ela mesma ataca: ora pancadas de que se desvia, ora rajadas que se defendem.
 * 0.10.50: nasce da energia dos monólitos; golpes de ritmo (compasso, tabuleiro e roda) e avisos cheios no chão.
 * 0.10.52: bebe dos monólitos antes de trocar de elemento e antes da conjunção; depois da primeira conjunção troca de manto a cada poucos golpes; e a queda devolve a
 * energia aos quatro, e o campo, ao lugar.
 * Escolha, defesa e passo rápido são do {@link Colosso}; o que fica quebrado na sala é de {@link Santuario}.
 */
public class Ezran extends Colosso implements Arremesso.Alvo {
    public static final int TONGUE = 1, EMBERS = 2, EMBER_FIST = 3, SPIKES = 4, LANCES = 5, FROST = 6, MONOLITH = 7, QUAKE = 8, STONE_FIST = 9, BOLTS = 10,
            WIND_STEP = 11, PALM = 12, REPULSE = 13, STEAM = 14, MAGMA = 15, BLIZZARD = 16, BOULDERS = 17, SUMMON = 18, UNION = 19, DOMAIN = 20, BEATS = 21, BOARD = 22, WHEEL = 23;
    /** Mantos: os quatro elementos, as quatro junções e todos de uma vez. */
    public static final int FIRE = 0, ICE = 1, EARTH = 2, STORM = 3, ROBES = 9, ALL = 8;
    /** O par de cada junção, a partir do manto 4: vapor, magma, nevasca e rochedo. */
    private static final int[][] PAIR = {{FIRE, ICE}, {EARTH, FIRE}, {ICE, STORM}, {STORM, EARTH}};
    /** De que manto é cada golpe. Os que servem a todos ficam com {@link #ALL}. */
    private static final int[] HOME = {ALL, FIRE, FIRE, FIRE, ICE, ICE, ICE, EARTH, EARTH, EARTH, STORM, STORM, STORM, ALL, 4, 5, 6, 7, ALL, ALL, ALL, ALL, ALL, ALL};
    static final String[] MATTER = {"fogo", "gelo", "terra", "raio"};
    private static final String[] ROBE_NAMES = {"fogo", "gelo", "terra", "raio", "vapor", "magma", "nevasca", "rochedo", "todos"};
    /** Golpes com o mesmo manto antes de trocar. 0.10.45: eram 4; cada elemento dura perto do dobro. */
    private static final int SPELL = 7, FRAY = 4;
    /** 0.10.52: a primeira conjunção já passou. Daí até o fim o manto não para quieto. */
    private boolean frayed;
    /** Aberturas, em ticks: aparo final, pouso da nevasca, projétil devolvido, fim da conjunção. */
    private static final int PARRIED = 46, WINDED = 60, STUNG = 70, SPENT = 100;
    /** Altura do voo e ticks até chegar lá. */
    private static final double SKY = 4.2;
    private static final int RISE = 26;
    /** Parte da vida em que a conjunção sai pela primeira vez, e o descanso até outra. */
    private static final float VERGE = 0.34f;
    private static final int UNION_REST = 760;
    /** Cada volta da conjunção, e quando ela bate dentro da volta. */
    public static final int ROUND = 54, STRIKE = 46, ROUNDS = 3;
    /** Some e volta: ticks do preparo do vapor. */
    public static final int FADE = 8, BACK = 13;

    private static final Way[] WAYS = {null,
            new Way(0, 8.5, 62, 6, 0.6, 1).swept(1), new Way(4, 22, 0, 2, 0.4, 1).hail(6), new Way(0, 6.5, 60, 2, 0.8, 1),
            new Way(3, 16, 1.4, 10, 0.6, 1), new Way(5, 22, 0, 2, 0.3, 1), new Way(0, 9, 45, 8, 0.5, 1),
            new Way(3, 22, 0, 2, 0.8, 1).hail(3), new Way(0, 15, 0, 4, 0.6, 1).flood(), new Way(0, 7, 60, 2, 1.1, 1),
            new Way(3, 22, 0, 2, 0.3, 1).hail(8), new Way(4, 13, 1.1, 8, 0.6, 1).rush(1.2), new Way(0, 6.5, 60, 2, 0.9, 1),
            new Way(0, 5, 0, 2, 1.4, 0), new Way(3, 18, 60, 2, 0.7, 2), new Way(3, 16, 1.3, 12, 0.6, 2),
            new Way(0, 24, 0, 2, 0.4, 2).hail(12), new Way(0, 24, 0, 2, 0.9, 2), new Way(0, 24, 0, 2, 0, 2), new Way(0, 40, 0, 2, 0.8, 0), new Way(0, 40, 0, 2, 0.5, 0),
            new Way(0, 14, 0, 4, 0.7, 1), new Way(0, 24, 0, 2, 0.5, 1), new Way(0, 14, 0, 4, 0.8, 1)};

    private static final EntityDataAccessor<Integer> ROBE = SynchedEntityData.defineId(Ezran.class, EntityDataSerializers.INT);
    /** Chão da luta, para quem está no ar e para os sinais da conjunção. */
    private static final EntityDataAccessor<org.joml.Vector3f> BASE = SynchedEntityData.defineId(Ezran.class, EntityDataSerializers.VECTOR3);
    /** Conjunção: volta × 4 + quadrante inteiro + 1; 0 enquanto nada foi sorteado. */
    private static final EntityDataAccessor<Integer> SAFE = SynchedEntityData.defineId(Ezran.class, EntityDataSerializers.INT);
    /** 0.10.45: meio da arena que ele tomou; altura 0 enquanto ela não é dele. O cliente põe aqui o que acontece em volta. */
    private static final EntityDataAccessor<org.joml.Vector3f> HEARTH = SynchedEntityData.defineId(Ezran.class, EntityDataSerializers.VECTOR3);
    private final Fala fala = new Fala(this, "ezran");
    private final List<Elemental> called = new ArrayList<>();
    private int spent, next, before = -1, unionRest, aloof, land = FIRE, restless;
    private boolean fell;
    private Vec3 perch;
    /** Cliente: manto anterior e quando ele mudou. */
    private int wasRobe, robeAt = -999, seen;

    public Ezran(EntityType<? extends Ezran> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 1050).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 44).add(Attributes.STEP_HEIGHT, 1.1);
    }

    // ------------------------------------------------------------------ o que ele é
    @Override public Species species() { return Creatures.of(Creatures.EZRAN); }
    @Override protected Way way(int a) { return WAYS[a]; }
    @Override protected double ease() { return 1; }
    private static final Debut DEBUT = new Debut(26, false, "ezran39", "ezran", "chega", "fica");
    @Override protected Debut debut() { return DEBUT; }
    @Override protected String utterance() { return "ezran_manto"; }
    @Override public Entrance entrance() { return Entrance.GATHER; }
    /** Tick em que as quatro matérias viram corpo, a altura em que isso acontece e o raio em que elas começam. */
    private static final int FORMS = 108;
    /** 0.10.50: quem entrou já acordou os monólitos ({@code Santuario.approach}). A energia deles sobe em fios, fecha um nó no ar, ele nasce ali, pousa, e o campo vira uma caldeira. */
    private static final Pace PACE = new Pace(12, 66, FORMS, 146, 178, 216, 234, 262, 84, 188, 28);
    @Override protected Pace pace() { return PACE; }
    @Override public int opens() { return PACE.slam(); } // a arena dele só muda quando ele pousa
    @Override public int sign() { return PACE.rift(); }
    /** Altura do nó em que a energia se junta, e a de onde ela sai dos monólitos. */
    private static final double NODE = 8.6, MOUTH = 7.2;
    /** Os quatro já ardem: cada um solta o primeiro fio, um depois do outro, e o nó começa a girar. */
    @Override
    protected void hush(ServerLevel sl, int t) {
        int i = (t - 8) / 12;
        if (t >= 8 && (t - 8) % 12 == 0 && i < 4) stream(i);
        if (t == 34) core();
    }
    private void stream(int q) {
        Santuario s = room();
        if (s == null) return;
        Vec3 from = s.pillar(q), to = position().subtract(from).multiply(1, 0, 1);
        scene(BossScene.STREAM, from.add(0, MOUTH, 0), to.normalize().add(0, q, 0), to.length());
        voice("ezran_" + MATTER[q] + "_arma", 2.4f, 0.65f + 0.05f * q);
    }
    private void core() { scene(BossScene.CORE, position().add(0, NODE, 0), Vec3.ZERO, 1); voice("ezran_uniao", 2.6f, 0.6f); }
    /** Ele toca o chão: dali a sala inteira se desfaz em rocha e magma, e em volta sobe um mar de lava. */
    @Override
    protected void after(int t) {
        if (t == pace().slam() + 14) voice("ezran_fogo", 4f, 0.55f);
        if (t == pace().slam() + 30) voice("badalo31_mundo", 3f, 0.7f);
    }
    private static final double ALOFT = 7;
    /** 0.10.41: ele aparece no nó que os quatro elementos fecharam no ar e desce devagar, sem bater no chão. */
    @Override
    protected Vec3 route(float t) {
        if (t < FORMS) return null;
        double k = Math.min(1, (t - FORMS) / (pace().slam() - FORMS));
        return new Vec3(0, ALOFT * (1 - k * k * (3 - 2 * k)), 0);
    }
    @Override
    protected void coming(ServerLevel sl, int t) {
        if (t >= FORMS) {
            if (t == FORMS) { scene(BossScene.CORE, position().add(0, NODE, 0), Vec3.ZERO, 2); scene(BossScene.UNION, position().add(0, ALOFT, 0), Vec3.ZERO, 0.4); voice("ezran_uniao", 3f, 1.1f); }
            sl.sendParticles(ParticleTypes.END_ROD, getX(), getY() + route(t).y + 0.4, getZ(), 2, 0.5, 0.2, 0.5, 0.01);
            return;
        }
        int left = FORMS - t; // os quatro fios correm juntos, cada vez mais perto um do outro
        if (left > 12 && left % 16 == 10) for (int q = 0; q < 4; q++) stream(q);
        if (left == 22) core();
    }
    @Override
    protected void touches() {
        voice("ezran_manto", 3f, 0.8f);
        voice("ezran_pancada", 4f, 0.6f);
        take(FIRE);
    }
    @Override public float[] entry(float age) { return entry(age, UNION, REPULSE); }
    @Override protected void called() { voice("ezran_uniao", 2.6f, 1); scene(BossScene.UNION, position(), Vec3.ZERO, 0.5); }
    @Override protected int verdict() { return PALM; }
    @Override public String fate() { return "erguido"; }
    @Override protected double grip() { return 1.5; }
    @Override protected int counter() { return REPULSE; }
    private static final Gait DRIFT = new Gait(4.2, 5, 7, 0.36f, 0.55f, -0.3);
    @Override protected Gait gait() { return DRIFT; }
    @Override protected int fury() { return 4; }
    @Override protected int reward(int a) { return species().blow(a).sign() == com.ohm.creature.Blow.Sign.BLUE ? late() ? PARRIED + 8 : PARRIED : 0; }
    @Override public boolean posed() { return true; }
    @Override public boolean vivid() { return true; }
    @Override public boolean brief() { return true; }
    @Override public double[] figure() { return new double[] {1.8, 3.5}; }
    @Override public double[] jaw() { return new double[] {2.1, 0.7, 0.5}; }
    @Override public double[] back() { return new double[] {3, 0.8}; }
    @Override public boolean isPushable() { return false; }
    @Override protected void pushEntities() { }
    @Override protected String thud() { return "ezran_pancada"; }
    @Override protected String hop() { return "ezran_voo"; }
    @Override protected String swift() { return "ezran_passo"; }
    @Override protected ParticleOptions debris() { return new BlockParticleOption(ParticleTypes.BLOCK, stuff(robe()).defaultBlockState()); }
    @Override protected SoundEvent warning(int a) { return OhmSounds.extra(a == SUMMON ? "ezran_invoca" : a == UNION || a == DOMAIN ? "ezran_uniao" : a == REPULSE ? "ezran_manto" : "ezran_" + MATTER[root(a)] + "_arma"); }
    @Override protected SoundEvent impact(int a) { return OhmSounds.extra(a == SUMMON || a == UNION || a == DOMAIN ? "ezran_invoca" : a == STEAM ? "ezran_vapor" : "ezran_" + MATTER[root(a)]); }

    public static net.minecraft.world.level.block.Block stuff(int robe) {
        return switch (robe) { case FIRE, 5 -> Blocks.MAGMA_BLOCK; case ICE, 6 -> Blocks.PACKED_ICE; case EARTH, 7 -> Blocks.MUD_BRICKS; case 4 -> Blocks.SNOW_BLOCK; default -> Blocks.AMETHYST_BLOCK; };
    }
    /** Elemento de um golpe; numa junção, o primeiro do par. */
    private int root(int a) { int h = HOME[a]; return h < 4 ? h : h < ALL ? PAIR[h - 4][0] : robe() < 4 ? robe() : STORM; }

    public int robe() { return entityData.get(ROBE); }
    /** O manto {@code robe} traz este elemento? */
    public static boolean holds(int robe, int element) { return robe == element || robe == ALL || robe > 3 && robe < ALL && (PAIR[robe - 4][0] == element || PAIR[robe - 4][1] == element); }
    /** O manto de vapor: fogo com gelo. */
    public static final int MIST = 4;
    /** Cliente: onde o vapor desmancha o corpo fica uma nuvem. */
    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide || robe() != MIST || !isAlive() || gone(0) || entering()) return;
        for (int i = 0; i < 2; i++) {
            double a = random.nextDouble() * Math.PI * 2, r = 0.35 + random.nextDouble() * 0.45;
            level().addParticle(ParticleTypes.CLOUD, getX() + r * Math.cos(a), getY() + 0.15 + random.nextDouble() * (i == 0 ? 0.9 : 2.4), getZ() + r * Math.sin(a), 0.02 * Math.cos(a), 0.02, 0.02 * Math.sin(a));
        }
    }
    public static String robeName(int r) { return ROBE_NAMES[r]; }
    /** Cliente: o manto que está saindo, e quanto o novo já tomou o corpo, de 0 a 1. */
    public int wasRobe() { return wasRobe; }
    public float dyed(float pt) { return Mth.clamp((tickCount - robeAt + pt) / 12, 0, 1); }
    /** O meio da arena que ele tomou, ou nulo. */
    public Vec3 hearth() { org.joml.Vector3f h = entityData.get(HEARTH); return h.y() == 0 ? null : new Vec3(h); }
    /** Virou vapor: nada do corpo é desenhado. */
    public boolean gone(float pt) { float t = stateAge(pt); return state() == PREP && attack() == STEAM && t >= FADE && t < BACK; }
    /** Está sustentado no ar por um golpe. */
    public boolean aloft() { return flies(attack()) && (state() == PREP || state() == ACTIVE); }
    private static boolean flies(int a) { return a == BLIZZARD || a == BOULDERS || a == UNION || a == DOMAIN; }

    // ------------------------------------------------------------------ manto
    private void dress(int robe) {
        if (robe() == robe) return;
        entityData.set(ROBE, robe);
        scene(BossScene.ROBE, position(), Vec3.ZERO, Math.max(1, robe + 1));
        voice("ezran_manto", 2.2f, 0.8f + robe * 0.05f);
    }

    /** A arena veste este manto, a partir dele. */
    private void take(int robe) {
        land = robe;
        Santuario s = room();
        if (s == null) return;
        s.wear(robe, at());
        entityData.set(HEARTH, s.middle().toVector3f());
        scene(BossScene.ARENA, at(), Cue.dir(getYRot()), robe + 1);
    }

    /** Troca de elemento: ele sobe no meio da sala, o manto vira no preparo e a arena vira no golpe. Quem luta vê antes o que vem. */
    private void change() {
        spent = 0;
        next = robe() >= ALL || late() ? pair() : (robe() + 1) % 4;
        start(DOMAIN);
        voice("ezran_" + (next < 4 ? MATTER[next] : MATTER[PAIR[next - 4][1]]) + "_arma", 2f, 0.7f);
        if (next < 4) fala.say(MATTER[next], 2, 0.55f);
        else fala.say("une", 3, 0.5f);
    }

    /** Uma junção sorteada, nunca a de agora nem a anterior. */
    private int pair() {
        int now = robe(), k;
        do k = 4 + random.nextInt(4); while (k == now || k == before);
        before = now;
        return k;
    }

    /** A cor do manto decide: só sai o que é dela. */
    @Override
    protected boolean able(int a) {
        if (only != 0) return true;
        if (a == SUMMON) return called.isEmpty() && late();
        int r = robe(), h = HOME[a];
        if (h == ALL) return true;
        return r == h || h < 4 && holds(r, h);
    }

    @Override
    protected void stalk() {
        if (only == 0 && late() && !pending() && unionRest == 0 && getHealth() < getMaxHealth() * VERGE && prey != null) {
            unionRest = UNION_REST;
            tell("ohm.luta.ezran.uniao");
            fala.must("uniao", 1);
            start(UNION);
            return;
        }
        if (only == 0 && spent >= (frayed ? FRAY : SPELL) && !pending() && prey != null) { change(); return; }
        super.stalk();
        // Feiticeiro mantém distância: chega até onde os golpes alcançam e fica de frente, pairando.
        if (state() == STALK && prey != null && only == 0 && !hunt.dashing() && distanceTo(prey) < 6) { getNavigation().stop(); face(prey.position()); }
    }

    @Override
    protected void start(int attack) {
        super.start(attack);
        if (state() != PREP || attack() != attack) return;
        if (only != 0 && HOME[attack] != ALL) dress(HOME[attack]);
        if (attack != REPULSE) spent++;
        perch = null;
        if (attack == DOMAIN) {
            if (only != 0) next = (robe() + 1) % 4;
            dress(next);
        }
        if (attack == UNION) dress(ALL);
        if (attack == UNION || attack == DOMAIN) {
            Santuario s = room();
            perch = s == null ? position() : s.middle();
        }
        if (flies(attack)) {
            Vec3 at = perch == null ? position() : perch;
            entityData.set(BASE, new Vec3(at.x, ground(), at.z).toVector3f());
        }
        if (attack == SUMMON) say("invoca", 1, 0.8f);
    }

    private Santuario room() { return Arena.sanctum(this); }

    // ------------------------------------------------------------------ voo
    /** Altura do piso em que se luta: a da sala, ou a de onde ele saiu do chão. */
    private double ground() { Santuario s = room(); return s != null ? s.middle().y : isNoGravity() ? floor() : getY(); }
    @Override protected double floor() { Santuario s = room(); return s != null ? s.middle().y : isNoGravity() ? entityData.get(BASE).y() : getY(); }

    /** Sobe até {@link #SKY} e, na conjunção, vai junto até o meio da sala. */
    private void soar(int left) {
        setNoGravity(true);
        if (stateTime == 1) { voice("ezran_voo", 2.6f, 0.8f); scene(BossScene.WINGS, position(), Vec3.ZERO, 1); }
        double up = entityData.get(BASE).y() + SKY - getY(), n = Math.max(1, RISE - stateTime);
        Vec3 go = new Vec3(0, Mth.clamp(up / n, -0.4, 0.45), 0);
        if (perch != null) { Vec3 to = perch.subtract(position()).multiply(1, 0, 1).scale(1 / n); go = go.add(to.length() > 1.2 ? to.normalize().scale(1.2) : to); }
        setDeltaMovement(go);
    }

    private void hover() { setDeltaMovement(0, (entityData.get(BASE).y() + SKY + 0.25 * Mth.sin(stateTime * 0.09f) - getY()) * 0.2, 0); }

    // ------------------------------------------------------------------ preparo
    @Override
    protected void windup(int a, int left) {
        super.windup(a, left);
        if (state() != PREP || attack() != a || Lesson.holds(this)) return;
        if (flies(a)) soar(left);
        if (a == DOMAIN || a == UNION) drink(a);
        if (a != STEAM || prey == null) return;
        if (stateTime == FADE) { voice("ezran_vapor", 2.4f, 0.8f); scene(BossScene.STEAM_CLOAK, position(), Vec3.ZERO, 1); }
        if (stateTime == BACK) {
            Vec3 to = behind();
            if (to != null) teleportTo(to.x, to.y, to.z);
            face(prey.position());
            voice("ezran_vapor", 1.8f, 1.3f);
            scene(BossScene.STEAM_CLOAK, position(), Vec3.ZERO, 0.7);
        }
    }

    /** 0.10.52: a energia sai do monólito e entra no aro dele: quem olha em volta sabe que elemento vem antes de o manto mudar. */
    private void drink(int a) {
        if (stateTime % 6 != 2) return;
        int i = stateTime / 6;
        if (a == UNION) { if (i < 4) stream(i); return; }
        if (next < 4 ? i == 0 || i == 2 : i < 2) stream(next < 4 ? next : PAIR[Math.min(next, 7) - 4][i]);
    }

    /** Onde o vapor se junta: atrás da pessoa; se não couber, de um lado dela. */
    private Vec3 behind() {
        Vec3 look = Cue.dir(prey.getYRot());
        for (int deg : new int[] {180, 140, -140, 90, -90}) {
            Vec3 at = prey.position().add(look.yRot((float) Math.toRadians(deg)).scale(3.4));
            for (int up = 0; up < 2; up++) {
                Vec3 p = new Vec3(at.x, prey.getY() + up, at.z);
                BlockPos under = BlockPos.containing(p.x, p.y - 0.6, p.z);
                if (level().noCollision(this, getDimensions(getPose()).makeBoundingBox(p)) && !level().getBlockState(under).isAir() && !level().getBlockState(under).is(Blocks.BARRIER)) return p;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ contato
    @Override
    protected void release(int a) {
        super.release(a);
        Vec3 f = Cue.dir(getYRot());
        double r = species().reach(a);
        Santuario s = room();
        switch (a) {
            case TONGUE -> scene(BossScene.TONGUE, position(), f, r);
            case EMBER_FIST -> scene(BossScene.EMBER_FIST, position().add(0, 1.3, 0), f, r);
            case FROST -> {
                scene(BossScene.FROST, position(), f, r);
                if (s != null) s.coat(at(), f, r, r * 0.5, Blocks.SNOW_BLOCK, 170);
            }
            case QUAKE -> { scene(BossScene.QUAKE, at(), f, r); if (s != null) s.crater(at(), 2.4, EARTH); }
            case STONE_FIST -> { scene(BossScene.STONE_FIST, position(), f, r); if (s != null) s.crater(at().add(f.scale(2.4)), 1.8, EARTH); }
            case WIND_STEP -> scene(BossScene.WIND_STEP, position(), f, r);
            case PALM, STEAM -> scene(BossScene.PALM, position().add(0, 1.4, 0), new Vec3(f.x, a == STEAM ? 4 : STORM, f.z), r);
            case WHEEL -> { scene(BossScene.WHEEL, at(), Cue.dir(bladeYaw(0, 0)).add(0, robe() + (spin() < 0 ? 10 : 0) + (blades() > 3 ? 20 : 0), 0), r); spun.clear(); teach(9, "ohm.luta.ezran.roda"); }
            case BEATS -> teach(7, "ohm.luta.ezran.compasso");
            case BOARD -> teach(8, "ohm.luta.ezran.tabuleiro");
            case REPULSE -> scene(BossScene.REPULSE, position(), new Vec3(0, robe(), 0), r);
            case SUMMON -> summon();
            case UNION -> take(ALL);
            case DOMAIN -> {
                take(next);
                gusts.clear();
                if (next < 4) teach(next, "ohm.luta.ezran." + MATTER[next]); else teach(4, "ohm.luta.ezran.junta");
            }
            default -> { }
        }
    }

    /** O pé dele, na altura do piso. */
    private Vec3 at() { return new Vec3(getX(), floor(), getZ()); }

    @Override
    protected void contact(int a) {
        if (flies(a)) hover();
        switch (a) {
            case LANCES -> lances();
            case BOULDERS -> boulders();
            case UNION -> union();
            case DOMAIN -> domain();
            case BEATS -> beats();
            case BOARD -> board();
            case WHEEL -> wheel();
            case SPIKES, MAGMA -> burstLanes(a);
            case SUMMON -> { }
            default -> super.contact(a);
        }
        if (state() != ACTIVE || attack() != a || stateTime < beat(a).active()) return;
        if (a == BLIZZARD) open(WINDED); // a nevasca o esvazia: ele desce e ajoelha
        if (a == QUAKE && room() != null) room().crumble(); // o sismo derruba os monólitos que serviram de abrigo
    }

    /** Faixas que irrompem do chão: uma de gelo, ou três de magma em leque. O que sobra delas fica na sala por um tempo. */
    private void burstLanes(int a) {
        if (stateTime != 1 || !(level() instanceof ServerLevel sl)) return;
        for (int i = 0; i < (a == MAGMA ? 3 : 1); i++) {
            Vec3 d = Cue.dir(laneYaw(a, i));
            double far = laneLong(d, a);
            sweep(a, position(), d, 0, far, way(a).half(), way(a).push(), met);
            scene(a == MAGMA ? BossScene.MAGMA : BossScene.SPIKES, at(), d, far);
            Santuario s = room();
            if (s == null) continue;
            if (a == MAGMA) s.coat(at(), d, far, way(a).half() * 0.7, Blocks.MAGMA_BLOCK, 110);
            else s.spikes(at(), d, far, 90);
            if (far < species().reach(a) - 0.5) s.bite(at().add(d.scale(far)), 2.4);
        }
    }
    private float laneYaw(int a, int i) { return getYRot() + (a == MAGMA ? new int[] {0, 30, -30}[i] : 0); }
    private double laneLong(Vec3 d, int a) { return Cue.lane(level(), this, position(), d, species().reach(a), way(a).half(), heights()); }

    /** Duas lanças comuns e, depois de uma espera, a azul: aparada, ela volta. */
    private void lances() {
        if (prey == null || !(level() instanceof ServerLevel sl)) return;
        if (stateTime < 24) face(prey.position());
        if (stateTime == 2 || stateTime == 9 || late() && (stateTime == 6 || stateTime == 13)) hurl(sl, stateTime == 2 || stateTime == 13 ? 0.7 : stateTime == 6 ? 0 : -0.7, 1.05, false, false); // na segunda fase, quatro em sequência
        if (stateTime == 16) playSound(OhmSounds.CRAWLER_CLICK.get(), 1.8f, 1.5f);
        if (stateTime == 24) hurl(sl, 0, 1.2, true, false);
    }

    /** Três rochedos: o do meio atrasa, o último é azul. */
    private void boulders() {
        if (prey == null || !(level() instanceof ServerLevel sl)) return;
        face(prey.position());
        if (stateTime == 4) hurl(sl, 1.2, 0.72, false, true);
        if (stateTime == 18) hurl(sl, -1.2, 0.72, false, true);
        if (stateTime == 28) playSound(OhmSounds.CRAWLER_CLICK.get(), 1.8f, 1.5f);
        if (stateTime == 36) hurl(sl, 0, 0.85, true, true);
    }

    private void hurl(ServerLevel sl, double side, double speed, boolean blue, boolean rock) {
        Vec3 f = Cue.dir(getYRot()), from = position().add(0, rock ? 1.4 : 2.1, 0).add(f.scale(1.2)).add(new Vec3(-f.z, 0, f.x).scale(side));
        Vec3 aim = (rock ? hunt.ahead(prey, 8) : prey.position()).add(0, prey.getBbHeight() * (rock ? 0.35 : 0.6), 0);
        sl.addFreshEntity(new Orbe(sl, this, from, aim.subtract(from).normalize().scale(speed), blue, rock));
        voice(rock ? "ezran_terra_arma" : "ezran_gelo_arma", 1.8f, blue ? 1.3f : 1);
    }

    @Override public float hurls(Arremesso what) { return species().damage(what instanceof Orbe o && o.rock() ? BOULDERS : LANCES); }

    /** Um projétil dele quebrou: a lança em lascas, o rochedo abrindo o chão. */
    void shattered(Orbe o, LivingEntity who) {
        Vec3 at = o.position();
        if (!o.rock()) { scene(BossScene.SPIKES, at, o.way(), 0.6); return; }
        Vec3 on = new Vec3(at.x, floor(), at.z);
        scene(BossScene.BOULDER, who == null ? on : at, o.way(), 2.2);
        Santuario s = room();
        if (s == null) return;
        s.crater(on, 2.2, EARTH);
        s.wound(on, 2.5);
        s.bite(at, 1.8);
    }

    /** O azul voltou para ele. */
    @Override
    public void stung() {
        voice("ezran_volta", 2.4f, 1);
        addPosture(60);
        say("volta", 2, 0.8f);
        if (isAlive() && !exposed() && state() != TURNING && state() != FINISHING) open(STUNG);
    }

    private void summon() {
        if (!(level() instanceof ServerLevel sl)) return;
        called.removeIf(e -> !e.isAlive());
        int r = robe();
        int[] two = r >= 4 && r < ALL ? PAIR[r - 4] : new int[] {random.nextInt(4), random.nextInt(4)};
        Vec3 f = Cue.dir(getYRot()), side = new Vec3(-f.z, 0, f.x);
        for (int i = 0; i < 2; i++) {
            Vec3 p = at().add(f.scale(1.5)).add(side.scale(i == 0 ? 3 : -3)).add(0, 0.6, 0);
            if (!level().noCollision(OhmEntities.ELEMENTAL.get().getDimensions().makeBoundingBox(p))) p = position().add(0, 0.6, 0);
            Elemental e = OhmEntities.ELEMENTAL.get().create(sl);
            if (e == null) return;
            e.of(this, two[i]);
            e.moveTo(p.x, p.y, p.z, getYRot(), 0);
            sl.addFreshEntity(e);
            called.add(e);
            scene(BossScene.SUMMON, p, new Vec3(0, two[i], 0), 1);
        }
    }

    /** Um elemental foi desfeito por alguém: o que o prendia a ele se parte. */
    void mourn(Elemental e) {
        called.remove(e);
        addPosture(60);
    }

    // ------------------------------------------------------------------ golpes de ritmo (0.10.50): saem em qualquer manto, com a matéria dele
    /** Compasso: raio que separa perto de longe, ticks entre uma batida e a seguinte, e quantas são. */
    private static final double SPLIT = 5.5;
    private static final int TEMPO = 26, TIMES = 3;
    @Override protected int fervor() { return frayed ? 2 : 1; }

    /** Perto, longe, perto: quem ficou perto da borda só dá dois passos de cada vez. Coluna e monólito abrigam. */
    private void beats() {
        if ((stateTime - 1) % TEMPO != 0 || (stateTime - 1) / TEMPO >= TIMES) return;
        boolean far = (stateTime - 1) / TEMPO % 2 == 1;
        double r = species().reach(BEATS);
        Vec3 c = at(), eye = c.add(0, 1.6, 0);
        scene(BossScene.BEAT, c, new Vec3(far ? 2 : 1, robe(), 0), far ? r : SPLIT);
        voice("ezran_" + MATTER[root(BEATS)], 2.8f, far ? 0.7f : 0.95f);
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, net.minecraft.world.phys.AABB.ofSize(c, r * 2 + 2, 6, r * 2 + 2), this::foe)) {
            double d = Math.hypot(e.getX() - c.x, e.getZ() - c.z);
            if (far ? d < SPLIT || d > r + 0.3 : d > SPLIT) continue;
            if (level().clip(new net.minecraft.world.level.ClipContext(eye, e.getEyePosition(), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this)).getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) continue;
            area(e, BEATS, way(BEATS).push(), c, 0.3f);
        }
        if (!far && room() != null) room().crater(c, 2.2, root(BEATS));
    }

    /** Tabuleiro: as casas de uma cor irrompem, depois as da outra, depois as primeiras. A casa que acabou de estourar é a segura. */
    private Vec3 corner = Vec3.ZERO;
    private void board() {
        if (stateTime % 18 != 1 || stateTime > 40 || prey == null) return;
        if (stateTime == 1) corner = prey.position();
        erupting = matter(stateTime / 18);
        boolean odd = stateTime / 18 % 2 == 1;
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if ((x + z & 1) == (odd ? 1 : 0)) erupt(corner.add(x * CELL, 0, z * CELL), species().reach(BOARD), 26);
        voice("ezran_" + MATTER[erupting] + "_arma", 2.4f, odd ? 1 : 0.8f);
    }
    private static final double CELL = 5;

    /** Roda: paredes presas a ele que giram pela sala. Corra com elas ou atravesse rolando. */
    private static final float TURNING = 1.7f;
    private final java.util.Map<java.util.UUID, Integer> spun = new java.util.HashMap<>();
    private int blades() { return late() ? 4 : 3; }
    private int spin() { return (cueId() & 1) == 0 ? 1 : -1; }
    private float bladeYaw(int i, float t) { return getYRot() + 360f / blades() * (i + 0.5f) + spin() * TURNING * t; }
    private void wheel() {
        setDeltaMovement(0, getDeltaMovement().y, 0);
        if (stateTime % 14 == 1) voice("ezran_" + MATTER[root(WHEEL)], 1.8f, 0.7f);
        Vec3 c = at();
        double r = species().reach(WHEEL);
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, net.minecraft.world.phys.AABB.ofSize(c, r * 2, 5, r * 2), this::foe)) {
            Vec3 to = e.position().subtract(c).multiply(1, 0, 1);
            if (to.length() > r || to.length() < 1.2 || stateTime - spun.getOrDefault(e.getUUID(), -99) < 20) continue;
            for (int i = 0; i < blades(); i++) {
                Vec3 d = Cue.dir(bladeYaw(i, stateTime));
                if (to.dot(d) <= 0 || Math.abs(to.x * -d.z + to.z * d.x) > BLADE + e.getBbWidth() / 2) continue;
                spun.put(e.getUUID(), stateTime);
                area(e, WHEEL, way(WHEEL).push(), e.position().subtract(new Vec3(-d.z, 0, d.x).scale(-spin() * 2)), 0.3f);
                break;
            }
        }
    }
    private static final double BLADE = 0.6;

    /** Esquiva perfeita de uma área também pesa na postura dele: escapar no último instante é atacar. */
    @Override
    protected com.ohm.combat.Strikes.Result area(LivingEntity e, int a, double push, Vec3 from, float weight) {
        com.ohm.combat.Strikes.Result r = super.area(e, a, push, from, weight);
        if (r == com.ohm.combat.Strikes.Result.PERFECT_DODGE) addPosture(9);
        return r;
    }

    // ------------------------------------------------------------------ conjunção
    /** Volta da conjunção, a partir de 0, no tick {@code t} do contato; depois da última devolve {@link #ROUNDS}. */
    private static int round(float t) { return Mth.clamp((int) ((t - 1) / ROUND), 0, ROUNDS); }
    /** Quadrante de cada elemento em volta do meio da sala, na ordem dos elementos. */
    private static float quarter(int i) { return 45 + 90 * i; }
    private static int quarter(double dx, double dz) { return dz > 0 ? dx < 0 ? 0 : 3 : dx < 0 ? 1 : 2; }
    /** O quadrante que fica inteiro nesta volta, ou −1 enquanto ela não foi sorteada. 0.10.41: dano, sinal no chão e anel aos pés leem este número, nunca a cor do manto. */
    private int safe(int round) { int v = entityData.get(SAFE) - 1; return v >= 0 && v / 4 == round ? v % 4 : -1; }
    private Vec3 heart() { return new Vec3(entityData.get(BASE)); }

    /** Três voltas: o manto toma a cor de um elemento e só o quadrante da coluna dele fica inteiro. */
    private void union() {
        int t = (stateTime - 1) % ROUND + 1, r = round(stateTime);
        if (r >= ROUNDS) { entityData.set(SAFE, 0); if (stateTime >= beat(UNION).active()) { fala.say("cede", 1, 1); spent = SPELL; frayed = true; open(SPENT); } return; }
        if (t == 1) {
            int k;
            do k = random.nextInt(4); while (k == robe());
            dress(k);
            entityData.set(SAFE, r * 4 + k + 1);
            scene(BossScene.SAFE, heart(), Cue.dir(quarter(k)).add(0, k, 0), species().reach(UNION));
            Santuario s = room();
            if (s != null) { s.glow(k); scene(BossScene.PILLAR, s.pillar(k), new Vec3(0, k, 0), 7); } // só o monólito que abriga fica aceso
            voice("ezran_" + MATTER[k] + "_arma", 3f, 0.6f);
            teach(5, "ohm.luta.ezran.quadrante");
        }
        if (t == STRIKE - 12) voice("ezran_uniao", 2.6f, 1.2f);
        if (t != STRIKE) return;
        met.clear();
        Vec3 c = heart();
        int kept = safe(r);
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, net.minecraft.world.phys.AABB.ofSize(c, 60, 16, 60), this::foe)) {
            double dx = e.getX() - c.x, dz = e.getZ() - c.z;
            if (Math.hypot(dx, dz) <= species().reach(UNION) + Cue.EXACT && quarter(dx, dz) != kept) area(e, UNION, way(UNION).push(), c, 0.3f);
        }
        voice("ezran_pancada", 4f, 0.6f);
        Santuario s = room();
        for (int q = 0; q < 4; q++) if (q != kept) {
            Vec3 d = Cue.dir(quarter(q));
            scene(BossScene.UNION, c, d.add(0, q, 0), species().reach(UNION));
            if (s == null) continue;
            s.crater(c.add(d.scale(5 + random.nextInt(8))).add(random.nextInt(5) - 2, 0, random.nextInt(5) - 2), 2.6, q);
            s.wound(s.pillar(q), 1);
        }
    }

    // ------------------------------------------------------------------ a arena ataca (0.10.45)
    /** Rajada: ticks entre o aviso e a primeira frente, blocos por tick, e meia largura do que ela atravessa. */
    private static final int WARNING = 34;
    private static final double BLAST = 1.7, SPAN = 21;
    /** Uma frente que cruza a sala: rumo, tick em que parte e quem ela já tocou. */
    private record Gust(Vec3 way, int born, int matter, java.util.Set<java.util.UUID> met) {}
    private final List<Gust> gusts = new ArrayList<>();

    /** O elemento da vez: numa junção os dois se alternam; com os quatro, sorteia. */
    private int matter(int i) { int r = land; return r < 4 ? r : r < ALL ? PAIR[r - 4][i & 1] : random.nextInt(4); }

    /** Desviar, defender, desviar: o chão se abre onde a pessoa está, três rajadas cruzam a sala, e o chão volta. Depois ele desce sem fôlego. */
    private void domain() {
        int t = stateTime;
        if (t >= 22 && t <= 74) erupts(matter(0), t - 22);
        if (t == 72) {
            Vec3 a = side(random.nextInt(4)), b = late() ? new Vec3(-a.z, 0, a.x) : a; // na segunda fase a rajada do meio vem de outro lado: é preciso virar a guarda
            int gap = late() ? 16 : 10;
            for (int i = 0; i < 3; i++) gusts.add(new Gust(i == 1 ? b : a, t + WARNING + gap * i, matter(i), new java.util.HashSet<>()));
            for (Gust g : gusts) if (g.way != a || g.born == t + WARNING) scene(BossScene.GUST_WARN, middle(), g.way.add(0, g.matter, 0), SPAN);
            voice("ezran_voo", 3.6f, 0.6f);
            teach(6, "ohm.luta.ezran.rajada");
        }
        for (Gust g : gusts) blow(g, t);
        if (t >= 128 && t <= 160) erupts(matter(1), t - 128);
        if (t >= beat(DOMAIN).active()) { gusts.clear(); open(WINDED); }
    }
    private static Vec3 side(int i) { return new Vec3(i == 0 ? 1 : i == 1 ? -1 : 0, 0, i == 2 ? 1 : i == 3 ? -1 : 0); }
    private Vec3 middle() { Santuario s = room(); return s == null ? heart() : s.middle(); }

    /** O chão se abre do jeito de cada elemento: fileiras de fogo, anel de gelo que se fecha, pedras em três, raios que perseguem. */
    private void erupts(int matter, int t) {
        List<ServerPlayer> l = fighters();
        if (l.isEmpty()) return;
        erupting = matter; // antes das marcas: elas levam o elemento no sinal
        for (int n = 0; n < l.size() && n < 3; n++) {
            Vec3 p = l.get(n).position();
            double r = species().reach(DOMAIN);
            switch (matter) {
                case FIRE -> { // a pessoa está sempre no centro de uma: sai para o vão ao lado, e a fileira seguinte vem cruzada
                    if (t % 20 != 0) continue;
                    Vec3 d = turned(getId() + t * 0.0785 + n);
                    for (int i = -2; i <= 2; i++) erupt(p.add(d.scale(i * 6.2)), r, 24);
                }
                case ICE -> { // o anel primeiro, o meio logo depois: sair por um vão assim que ele estoura
                    if (t % 34 == 0) for (int i = 0; i < 7; i++) erupt(p.add(turned(i * Math.PI * 2 / 7 + t).scale(6)), r * 0.9, 24);
                    if (t % 34 == 10) erupt(p, r * 1.5, 26);
                }
                case EARTH -> {
                    if (t % 26 != 0) continue;
                    Vec3 d = turned(random.nextDouble() * Math.PI * 2);
                    erupt(hunt.ahead(l.get(n), 10), r * 1.45, 26);
                    erupt(p.add(d.scale(6.4)), r * 1.45, 30);
                }
                default -> { if (t % 6 == 0) erupt(t % 12 == 0 ? p : hunt.ahead(l.get(n), 12), r * 0.8, 22); }
            }
        }
        if (t % 20 == 0) voice("ezran_" + MATTER[matter] + "_arma", 2.4f, 0.8f);
    }
    private int erupting;
    private static Vec3 turned(double a) { return new Vec3(Math.cos(a), 0, Math.sin(a)); }
    /** Uma pancada da arena, só onde há chão de luta. */
    private void erupt(Vec3 at, double r, int fuse) {
        Vec3 c = middle();
        if (Math.abs(at.x - c.x) < SPAN - 1 && Math.abs(at.z - c.z) < SPAN - 1) mark(DOMAIN, at, r, fuse);
    }

    /** Leva uma frente adiante. Quem está de guarda erguida para ela a segura; coluna ou monólito no caminho também abriga. */
    private void blow(Gust g, int t) {
        double hi = -SPAN + (t - g.born) * BLAST, lo = hi - BLAST;
        if (t == g.born) {
            scene(BossScene.GUST, middle(), g.way.add(0, g.matter, 0), SPAN);
            voice("ezran_" + MATTER[g.matter], 3.4f, 0.6f);
        }
        if (t < g.born || lo > SPAN) return;
        Vec3 c = middle();
        for (ServerPlayer p : fighters()) {
            double along = p.position().subtract(c).dot(g.way);
            if (along < lo - 0.4 || along > hi || !g.met.add(p.getUUID())) continue;
            Vec3 eye = p.getEyePosition(), back = eye.subtract(g.way.scale(7));
            if (level().clip(new net.minecraft.world.level.ClipContext(eye, back, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getType() != net.minecraft.world.phys.HitResult.Type.MISS
                    && along > 8 - SPAN) continue; // perto da parede de onde ela vem, a parede não abriga
            Vec3 from = p.position().subtract(g.way.scale(4));
            com.ohm.combat.Strikes.Result r = com.ohm.combat.Strikes.gale(p, this, from);
            com.ohm.combat.Strikes.feedback(p, r, this, from);
            if (r == com.ohm.combat.Strikes.Result.PARRIED) addPosture(12);
            if (com.ohm.combat.Strikes.spared(r)) continue;
            if (p.hurt(com.ohm.combat.Strikes.area(this), species().damage(DOMAIN) * 1.3f)) { p.push(g.way.x * 0.9, 0.25, g.way.z * 0.9); p.hurtMarked = true; }
        }
    }

    /** Entre um golpe e outro a arena não descansa: de tempos em tempos o chão se abre sob quem parou. */
    private void restless() {
        if (only != 0 || prey == null || !landed() || room() == null || state() != STALK && state() != ACTIVE && state() != PREP || aloft() || ++restless < (frayed ? 70 : late() ? 90 : 130)) return;
        restless = 0;
        erupting = matter(random.nextInt(2));
        Vec3 p = prey.position(), d = turned(random.nextDouble() * Math.PI * 2);
        for (int i = -1; i <= 1; i++) erupt(p.add(d.scale(i * 5)), species().reach(DOMAIN) * 0.85, 30);
    }

    @Override
    protected List<Cue> adrift(float pt) {
        int a = attack(), s = state();
        if (a == MAGMA && (s == PREP || s == ACTIVE)) {
            float prep = beat(a).prep(), age = stateAge(pt) + (s == ACTIVE ? prep : 0);
            List<Cue> l = new ArrayList<>(2);
            for (int i = 1; i < 3; i++) l.add(new Cue(mine(i), Cue.Kind.RED, age, prep, age >= prep - lock(a), laneYaw(a, i), getPosition(pt), species().reach(a), way(a).half(), prep + beat(a).active()));
            return l;
        }
        if (a == BEATS && (s == PREP || s == ACTIVE)) {
            float prep = beat(a).prep(), age = stateAge(pt) + (s == ACTIVE ? prep : 0);
            List<Cue> l = new ArrayList<>(2);
            for (int i = 0; i < TIMES; i++) {
                float t = age - TEMPO * i, hit = prep + 1;
                if (t < 2 || t > hit + 4) continue; // a batida seguinte aparece com a anterior ainda no chão: dá para ler as duas
                l.add(i % 2 == 0 ? new Cue(mine(16 + i), Cue.Kind.AMBER_SPOT, t, hit, true, 0, position(), SPLIT, 0, hit + 4)
                        : new Cue(mine(16 + i), Cue.Kind.AMBER_RING, t, hit, true, 0, position().add(0, 1.6, 0), species().reach(BEATS), 0, hit + 4, SPLIT, false));
            }
            return l;
        }
        if (a == WHEEL && (s == PREP || s == ACTIVE)) {
            float prep = beat(a).prep(), t = stateAge(pt), age = t + (s == ACTIVE ? prep : 0);
            List<Cue> l = new ArrayList<>(4);
            for (int i = 0; i < blades(); i++) l.add(new Cue(mine(20 + i), Cue.Kind.AMBER_LINE, age, prep, true, bladeYaw(i, s == ACTIVE ? t : 0), getPosition(pt), species().reach(a), BLADE, prep + beat(a).active()));
            return l;
        }
        if (a != UNION || s != ACTIVE) return List.of();
        float age = stateAge(pt);
        int r = round(age), k = safe(r);
        if (r >= ROUNDS || k < 0) return List.of();
        List<Cue> l = new ArrayList<>(3);
        float t = age - r * ROUND;
        for (int q = 0; q < 4; q++) if (q != k && t <= STRIKE + 4) l.add(new Cue(mine(4 + r * 4 + q), Cue.Kind.AMBER_FAN, t, STRIKE, true, quarter(q), heart(), species().reach(UNION), 45, STRIKE + 4, 0, true));
        return l;
    }
    /** Número de um sinal solto dele: não repete o das pancadas marcadas ({@link Saraiva}). */
    private int mine(int i) { return -(getId() * 2 * 4096 + ((cueId() & 127) << 5 | i)) - 1; }

    // ------------------------------------------------------------------ pancadas marcadas
    @Override
    protected void marked(int a, Vec3 at, double r, int fuse) {
        int what = a == MONOLITH ? 1 : a == BOLTS ? 2 : a == BLIZZARD ? 3 : a == DOMAIN ? 4 + erupting : 0;
        scene(BossScene.EMBER, at, new Vec3(fuse, what, 0), r); // o que vem do alto, já caindo; o desenho encosta no chão neste pavio
    }

    @Override
    protected void dropped(int a, Vec3 at, double r) {
        Santuario s = room();
        Vec3 f = Cue.dir(getYRot());
        switch (a) {
            case MONOLITH -> {
                scene(BossScene.MONOLITH, at, f, r);
                if (s != null) { s.crater(at, r * 0.75, EARTH); s.wound(at, r); s.monolith(at, 260); }
            }
            case BOLTS -> { scene(BossScene.BOLT, at, f, r); if (s != null && random.nextInt(3) == 0) s.crater(at, 1.1, STORM); }
            case BLIZZARD -> { scene(BossScene.BLIZZARD, at, f, r); if (s != null) s.coat(at, r * 0.9, Blocks.SNOW_BLOCK, 140); }
            case EMBERS -> { scene(BossScene.BOULDER, at, new Vec3(0, -1, 0), r); if (s != null) { s.crater(at, r * 0.7, FIRE); s.wound(at, r); } }
            case DOMAIN -> geyser(at, r);
            default -> super.dropped(a, at, r);
        }
        if (a != DOMAIN) voice(a == BOLTS ? "ezran_raio" : a == BLIZZARD ? "ezran_gelo" : a == EMBERS ? "ezran_fogo" : "ezran_terra", 1.5f, 0.9f + random.nextFloat() * 0.25f);
    }

    /** A arena irrompe, com a matéria da última marca. Não fere as colunas: elas abrigam da rajada. */
    private void geyser(Vec3 at, double r) {
        int m = erupting;
        scene(BossScene.GEYSER, at, new Vec3(0, m, 0), r);
        voice("ezran_" + MATTER[m], 1.6f, 0.8f + random.nextFloat() * 0.25f);
        Santuario s = room();
        if (s == null) return;
        switch (m) {
            case FIRE -> s.coat(at, r * 0.8, Blocks.MAGMA_BLOCK, 60);
            case ICE -> s.coat(at, r, Blocks.SNOW_BLOCK, 120);
            case EARTH -> { if (random.nextInt(3) == 0) s.monolith(at, 200); else s.crater(at, r * 0.7, EARTH); }
            default -> { if (random.nextInt(3) == 0) s.crater(at, 1.1, STORM); }
        }
    }

    /** Parede no caminho do passo do vento: ela racha e ele perde o chão. */
    @Override
    protected void crash(int a) {
        Santuario s = room();
        if (s != null) { Vec3 p = position().add(Cue.dir(getYRot()).scale(1)); s.bite(p, 2.4); s.wound(p, 1.5); }
        voice("ezran_terra", 2.2f, 0.7f);
        open(PARRIED);
    }

    // ------------------------------------------------------------------ segunda fase
    @Override public int turnTicks() { return firm() ? 78 : super.turnTicks(); }
    @Override
    protected void turned() {
        spent = 0;
        unionRest = 200;
        dress(ALL);
    }
    @Override
    protected void turning(int t) {
        if (t == 4) { fala.hold(0); fala.speak("ohm.fala.ezran.inteiro"); fala.hold(120); }
        if (t == 10) scene(BossScene.WINGS, position(), Vec3.ZERO, 1.4);
        if (t == SHIFT + 4) { voice("ezran_uniao", 3.4f, 0.8f); scene(BossScene.UNION, position(), Vec3.ZERO, 1); }
        if (t == 48 && room() != null) { room().ruin(); voice("ezran_pancada", 4f, 0.7f); }
    }
    @Override
    protected void risen() {
        super.risen();
        unionRest = 200;
        spent = 0;
        next = pair();
        dress(next);
        take(next);
        tell("ohm.luta.ezran.mescla");
    }

    // ------------------------------------------------------------------ o relógio dele
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (Lesson.holds(this)) return;
        if (isNoGravity() && !aloft()) setNoGravity(false);
        if (unionRest > 0) unionRest--;
        if (state() != ACTIVE) gusts.clear();
        if (landed() && hearth() == null) take(robe()); // luta que já começa na segunda fase, sem entrada
        restless();
        called.removeIf(e -> !e.isAlive());
        heed();
    }

    private void heed() {
        boolean down = state() == BROKEN;
        if (down && !fell) {
            say("quebra", 2, 0.9f);
            if (landed() && land != next && robe() == next) take(next); // caiu no meio da troca: a arena não fica com a cor antiga
        }
        fell = down;
        if (state() == IDLE) { aloof = 0; if (robe() != FIRE && !late() && only == 0) { dress(FIRE); if (land != FIRE) take(FIRE); spent = 0; } return; }
        aloof = state() == STALK && prey != null && distanceTo(prey) > 14 ? aloof + 1 : Math.max(0, aloof - 2);
        if (aloof > 80) { aloof = 0; say("longe", 2, 0.8f); }
    }

    private void say(String about, int n, float chance) { if (only == 0) fala.say(about, n, chance); }

    @Override
    protected boolean strike(LivingEntity e, int a, double push) {
        float was = e.getHealth();
        boolean end = super.strike(e, a, push);
        if (e.getHealth() < was && e.isAlive()) {
            if (HOME[a] == FIRE || a == MAGMA) e.igniteForSeconds(2);
            say("acerta", 3, 0.25f);
        }
        return end;
    }

    @Override protected void answered(int attack) { super.answered(attack); say("aparo", 3, 0.4f); }
    @Override public void finish(ServerPlayer p) {
        super.finish(p);
        fala.hold(0);
        say("fim", 2, 1);
    }

    /** Nada do que ele chamou o fere, e nada dele fere o que chamou. */
    @Override protected boolean foe(LivingEntity e) { return !(e instanceof Elemental) && super.foe(e); }
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof Elemental || source.getEntity() == this) return false;
        if (gone(0)) return false;
        return super.hurt(source, amount);
    }

    @Override
    protected void ceased() {
        super.ceased();
        gusts.clear();
        setNoGravity(false);
        for (Elemental e : called) e.fade();
        called.clear();
    }

    @Override public void die(DamageSource source) {
        if (!level().isClientSide && !dead) { fala.hold(0); fala.speak("ohm.fala.ezran.paga"); tell("ohm.luta.ezran.desfaz"); }
        super.die(source);
    }

    /**
     * 0.10.52: a queda desfaz o que a entrada fez. O corpo cede; a energia larga o manto e volta a cada monólito, na ordem em que ele os vestiu; então o campo
     * volta, em anel, a partir dele, e os quatro dormem outra vez.
     */
    private static final int LEAVES = 76, EVERY = 11, FIELD_BACK = 134;
    @Override public int fallTicks() { return 176; }
    @Override
    protected void falling(int t) {
        super.falling(t);
        Santuario s = room();
        if (s == null) return;
        if (t == 2) s.glow(-1);
        int i = t - LEAVES;
        if (i >= 0 && i % EVERY == 0 && i / EVERY < 4) {
            int q = i / EVERY;
            Vec3 to = s.pillar(q).subtract(position()).multiply(1, 0, 1);
            scene(BossScene.RETURN, at(), to.normalize().add(0, q, 0), to.length());
            voice("ezran_" + MATTER[q] + "_arma", 2.4f, 0.8f - 0.06f * q);
        }
        i -= 24; // a energia chega
        if (i >= 0 && i % EVERY == 0 && i / EVERY < 4) { s.kindle(i / EVERY); voice("ezran_uniao", 1.4f, 0.9f - 0.1f * i / EVERY); }
        if (t == FIELD_BACK) { s.rest(at()); voice("ezran_voo", 3f, 0.6f); }
    }

    // ------------------------------------------------------------------ o que o cliente desenha em volta dele
    /** 0.10.52: ticks do golpe que ele está armando, ou 0; e o elemento dele. Troca de arena, conjunção e vapor têm cena própria. */
    public int arming() { int a = attack(); return state() == PREP && a != NONE && !flies(a) && a != STEAM && a != SUMMON ? beat(a).prep() : 0; }
    public int armingId() { return cueId(); }
    public int armed() { return root(attack()); }

    // ------------------------------------------------------------------ rede
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(ROBE, FIRE).define(SAFE, 0).define(BASE, new org.joml.Vector3f()).define(HEARTH, new org.joml.Vector3f());
    }
    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!ROBE.equals(key) || !level().isClientSide || robe() == seen) return;
        wasRobe = seen;
        seen = robe();
        robeAt = tickCount;
    }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return OhmSounds.extra("ezran_ferido"); }
    @Override protected SoundEvent getDeathSound() { return OhmSounds.extra("ezran_vapor"); }
    @Override protected void playStepSound(BlockPos pos, BlockState st) { } // ele paira
}
