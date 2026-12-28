package com.ohm.entity;

import com.ohm.campaign.Rest;
import com.ohm.combat.Cue;
import com.ohm.creature.Creatures;
import com.ohm.creature.Species;
import com.ohm.registry.OhmSounds;
import com.ohm.yard.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Iven, o Duelista do Véu (0.10.28; segunda fase na 0.10.32). Corpo de gente num {@link Colosso}: escolha, defesa e passo rápido são de lá. O que é dele: golpes que começam na mesma
 * pose e acabam de jeitos diferentes, emendados sem voltar à guarda; a corrida na mureta; o pano deixado de pé, com as marcas apontadas para onde ele foi; a guarda
 * que devolve; e as respostas a quem atira, insiste ou bebe. Toda resposta nasce de algo que se vê no mundo, nunca da tecla de alguém.
 */
public class Iven extends Colosso implements Arremesso.Alvo {
    public static final int SLASH = 1, BACKHAND = 2, LATE_CUT = 3, SPIN = 4, TOLL_RUN = 5, BRAKE = 6, TURN_CUT = 7, PLUNGE = 8, GLANCE = 9, SWEEP = 10,
            VEIL_SIDE = 11, VEIL_ABOVE = 12, NOTES = 13, WARD = 14, REBUFF = 15, CROSSING = 16, THRUST = 17, CAGE = 18, BREATH = 19;
    /** Parte da vida em que ele tenta as cinco travessias, uma vez só. */
    private static final float LAST = 0.18f;
    /** Travessias a mais depois da primeira, na segunda fase, e quantas são as do fôlego. */
    private static final int RUNS = 2, FIVE = 5;
    /** Aberturas, em ticks: aparo final, batida na pedra, guarda vencida pelas costas, sabre preso no vazio e em alguém. */
    private static final int PARRIED = 46, DAZED = 42, FLANKED = 46, STUCK = 74, STUCK_HIT = 60;
    /** Golpes de frente que a guarda recebe antes de devolver. */
    private static final int PATIENCE = 4;
    /** Flechas cortadas em seguida; a próxima passa. */
    private static final int CUTS = 2, CUT_REST = 60;
    private static final int VEIL = 1;
    private static final byte FLICK = 110;
    /** Quando a quinta tira sai, em ticks do contato. */
    private static final int FIFTH = 21;
    private static final double SIP = 8;

    private static final Way[] WAYS = {null,
            new Way(0, 5.5, 60, 2, 0.35, 1), new Way(0, 7, 60, 2, 0.35, 0), new Way(0, 7, 45, 2, 0.8, 0), new Way(0, 8, 65, 2, 0.5, 0),
            new Way(4, 11, 0.9, 6, 0.7, 1).rush(1.0), new Way(4, 11, 0.9, 6, 0.5, 1).rush(1.15), new Way(0, 7, 65, 2, 0.6, 0),
            new Way(3.5, 14, 0, 2, 0.7, 1).leap(2.2), new Way(3.5, 14, 0, 2, 0.5, 1).leap(2.2), new Way(0, 6, 115, 4, 0.6, 0).swept(1),
            new Way(2, 9, 60, 2, 0.6, 1), new Way(2, 10, 0, 3, 0.8, 1).leap(4.2),
            new Way(4.5, 18, 0, 4, 0.3, 1), new Way(0, 5, 0, 4, 0, 1), new Way(0, 4, 70, 2, 1.2, 0),
            new Way(11, 30, 0.9, 7, 0.8, 1).rush(1.25), new Way(0, 9.5, 0.7, 5, 0.7, 0).rush(1.2),
            new Way(1.5, 9, 0, 2, 0.3, 2), new Way(0, 40, 0.9, 6, 0.6, 0).rush(1.35)};

    /** 0.10.36: quando ele pode falar de novo, a última fala de cada assunto e o que só se diz uma vez por luta. */
    private int aloof;
    private final Fala fala = new Fala(this, "iven");
    private final java.util.Set<String> once = new java.util.HashSet<>();
    private boolean fell;
    private int turnSide = 1, held, cuts, cutAt = -999, clangAt = -999;
    private boolean bit;
    private double bearing, radius;
    private Vec3 ledge, along = Vec3.ZERO;
    private static final net.minecraft.network.syncher.EntityDataAccessor<net.minecraft.nbt.CompoundTag> LATER = net.minecraft.network.syncher.SynchedEntityData.defineId(Iven.class, net.minecraft.network.syncher.EntityDataSerializers.COMPOUND_TAG);
    /** Fios e véu da segunda fase. */
    private final Contratempo later = new Contratempo(this);
    /** Cortes da última sequência, para a Quinta repetir; travessias que faltam; espera até o véu poder sair de novo. */
    private final java.util.List<Integer> played = new java.util.ArrayList<>();
    private int runs, quintaRest;
    private boolean gasped, five;
    /** Cliente: tick em que a lâmina bateu fora de um golpe. */
    private int flickAt = -999;

    public Iven(EntityType<? extends Iven> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 360).add(Attributes.MOVEMENT_SPEED, 0.36)
                .add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override public Species species() { return Creatures.of(Creatures.IVEN); }
    @Override protected Way way(int a) { return WAYS[a]; }
    @Override protected double ease() { return 1; } // homem com sabre, não colosso: os tempos são os da ficha
    // 0.10.34: desce da noite com o sabre à frente e o crava na ponte
    private static final Debut DEBUT = new Debut(26, false, "iven34", "iven", "chega", "fica");
    @Override protected Debut debut() { return DEBUT; }
    @Override protected String utterance() { return "iven_pano"; }
    @Override public Entrance entrance() { return Entrance.WALK; }
    /** Tick em que ele chega ao lugar da luta. */
    private static final int THERE = 154;
    /** 0.10.41: não cai nem rompe nada. Sai andando da névoa, sem pressa, para diante da pessoa e saúda com a lâmina. */
    @Override
    protected Vec3 route(float t) {
        if (t < SIGN) return null;
        return new Vec3(0, 0, -Mth.clamp(room(2), 3, 11) * (1 - Math.min(1, (t - SIGN) / (THERE - SIGN))));
    }
    /** Blocos já andados na entrada, para as pernas, e quanto anda por tick. */
    public float strolled(float pt) { Vec3 r = route(stateAge(pt)); return r == null ? 0 : (float) (Mth.clamp(room(2), 3, 11) + r.z); }
    public float stroll(float pt) { float t = stateAge(pt); return t < SIGN || t >= THERE ? 0 : (float) Mth.clamp(room(2), 3, 11) / (THERE - SIGN); }
    @Override
    protected void coming(ServerLevel sl, int t) {
        Vec3 r = route(t);
        if (r == null) return;
        Vec3 at = position().add(world(r));
        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, at.x, getY() + 0.3, at.z, t < THERE ? 5 : 2, 1.2, 0.25, 1.2, 0.01);
        if (t < THERE - 14) sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, at.x, getY() + 1.4, at.z, 5, 1.1, 0.8, 1.1, 0.01);
        if (t < THERE && (t - SIGN) % 11 == 0) sl.playSound(null, at.x, at.y, at.z, net.minecraft.sounds.SoundEvents.DEEPSLATE_TILES_STEP, getSoundSource(), 1.6f, 0.8f);
    }
    /** 0.10.46: a rua some, a ponte fica sozinha sobre o rio, e a névoa atravessa de lado a lado. A lâmina se ouve antes de alguém aparecer. */
    @Override
    protected void hush(ServerLevel sl, int t) {
        if (t == 58 || t == 100) voice("iven_tinido", 1.8f, t == 58 ? 0.55f : 0.7f);
        if (t < RIFT || t % 2 != 0) return;
        Vec3 back = Cue.dir(getYRot()).scale(-Mth.clamp(room(2), 3, 11)), at = position().add(back);
        sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, at.x, getY() + 0.4, at.z, 6, 2.2, 0.3, 5, 0.02);
    }
    @Override
    protected void touches() {
        voice("iven_pano", 3f, 0.8f);
        voice("iven_tinido", 2.2f, 0.7f);
        scene(BossScene.VEIL, position(), Cue.dir(getYRot()), 1);
    }
    @Override public float[] entry(float age) { return age < SLAM + 24 ? null : entry(age, PLUNGE, WARD); }
    @Override protected void called() { voice("iven_tinido", 2.6f, 1); }
    @Override protected int verdict() { return THRUST; }
    @Override public String fate() { return "trespassado"; }
    @Override protected double grip() { return 1.5; }
    @Override protected void ceased() {
        super.ceased();
        later.clear();
        net.minecraft.nbt.CompoundTag t = later.news();
        if (t != null) entityData.set(LATER, t);
        still();
        runs = 0;
        five = false;
        played.clear();
    }
    @Override protected int counter() { return REBUFF; }
    private static final Gait DUEL = new Gait(3.4, 5, 6, 0.34f, 0.5f, 0.25);
    @Override protected Gait gait() { return DUEL; }
    @Override protected int fury() { return PATIENCE; }
    @Override protected int reward(int a) { return a == BACKHAND || a == LATE_CUT || a == SPIN || a == TURN_CUT || a == VEIL_SIDE || a == REBUFF ? late() ? PARRIED + 8 : PARRIED : 0; }
    @Override protected float riposte(int a) { return a == SLASH ? 28 : 40; }
    @Override public boolean posed() { return true; }
    @Override public boolean brief() { return true; }
    @Override public double[] figure() { return new double[] {1.5, 2.2}; }
    @Override public double[] jaw() { return new double[] {1.35, 0.6, 0.42}; }
    @Override public double[] back() { return new double[] {1.9, 0.6}; }
    @Override public boolean isPushable() { return false; }
    @Override protected void pushEntities() { } // a investida atravessa as pessoas; quem as fere é a faixa
    @Override protected ParticleOptions debris() { return new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE_BRICKS.defaultBlockState()); }
    @Override protected SoundEvent warning(int a) { return OhmSounds.extra(a == VEIL_SIDE || a == VEIL_ABOVE ? "iven_pano" : a == PLUNGE || a == GLANCE || a == NOTES ? "iven_passo" : "iven_aco"); }
    @Override protected SoundEvent impact(int a) { return OhmSounds.extra(a == WARD ? "iven_aco" : a == NOTES ? "iven_bilhete" : "iven_corte"); }
    @Override protected String thud() { return "iven_crava"; }
    @Override protected String hop() { return "iven_passo"; }
    @Override protected String swift() { return "iven_passo"; }

    // ------------------------------------------------------------------ escolha
    @Override
    protected void stalk() {
        // O gole que ele vê: a pessoa parada com o frasco na boca.
        if (only == 0 && !waits() && !pending() && prey != null && ready(THRUST) && distanceTo(prey) < SIP && Rest.drinking(prey) && hasLineOfSight(prey)) { start(THRUST); say("gole", 3, 1); return; }
        if (only == 0 && late() && !gasped && !waits() && !pending() && !later.any() && prey != null && getHealth() < getMaxHealth() * LAST) { // cinco num fôlego
            gasped = five = true;
            runs = FIVE;
            tell("ohm.luta.iven.folego");
            must("folego", 1);
            start(BREATH);
            return;
        }
        super.stalk();
    }

    /** Ele espera de guarda enquanto um fio se fecha ou o véu ataca: nunca duas respostas ao mesmo tempo. */
    @Override protected boolean waits() { return later.closing() || later.out() || five && later.any(); }
    @Override protected boolean able(int a) { return a == BREATH || !waits(); }

    /** Na segunda fase a travessia vem três vezes; a última termina com ele aberto. */
    @Override
    protected int follow(int a) {
        if (only != 0 || !late()) return NONE;
        if (a == CROSSING && runs == 0) { runs = RUNS; return BREATH; }
        return a == BREATH && runs > 0 ? BREATH : NONE;
    }

    @Override
    public com.ohm.creature.Blow.Beat beat(int a) {
        com.ohm.creature.Blow.Beat b = super.beat(a);
        return a == BREATH ? new com.ohm.creature.Blow.Beat(Math.max(12, b.prep() - 3), b.active(), 12) : b;
    }

    @Override
    protected void start(int attack) {
        if (attack == BREATH && runs > 0) runs--;
        super.start(attack);
        if (state() != PREP || attack() != attack) return;
        if (attack == CAGE) say("gaiola", 2, 0.7f);
        else if (attack == CROSSING) say("passo", 2, 0.35f);
        held = 0;
        bit = false;
        turnSide = random.nextBoolean() ? 1 : -1;
        ledge = null;
        if (prey == null) return;
        Vec3 off = position().subtract(prey.position());
        bearing = Math.atan2(off.z, off.x);
        radius = Math.max(1.2, off.horizontalDistance());
        if ((attack == PLUNGE || attack == GLANCE) && level() instanceof ServerLevel sl) {
            ledge = Arena.ledge(sl, this);
            double dx = prey.getX() - getX();
            along = new Vec3(Math.abs(dx) < 2 ? turnSide : Math.signum(dx), 0, 0);
        }
        if (attack == VEIL_SIDE || attack == VEIL_ABOVE) {
            peril(VEIL, position(), position().add(Cue.dir(getYRot())));
            scene(BossScene.VEIL, position(), Cue.dir(getYRot()), 1);
        }
    }

    /** O golpe acabou de ferir: o que sai dele sem voltar à guarda. */
    private int next(int a) {
        float r = random.nextFloat();
        return switch (a) {
            case SLASH -> BACKHAND;
            case BACKHAND -> r < (late() ? 0.12f : 0.24f) ? NONE : r < 0.6f ? LATE_CUT : SPIN;
            case BRAKE -> TURN_CUT;
            case GLANCE -> SWEEP;
            // 0.10.32: na segunda fase a sequência volta ao começo ou se alonga um golpe
            case TURN_CUT -> late() && r < 0.5f ? LATE_CUT : NONE;
            case SPIN -> late() && r < 0.4f ? BACKHAND : NONE;
            case VEIL_SIDE -> late() && r < 0.5f ? BACKHAND : NONE;
            case CAGE -> r < 0.5f ? SLASH : NONE;
            case WARD -> THRUST;
            default -> NONE;
        };
    }

    /** Emenda direto do contato. Cada elo tem o próprio aviso, e o que estiver pendente vem antes dele ({@link Colosso#start}). */
    private boolean flow(int a) {
        int n = played.size() > 5 ? NONE : next(a);
        if (n == NONE || prey == null || !prey.isAlive() || distanceTo(prey) > way(n).far() + 1.5) return false;
        start(n);
        return true;
    }

    // ------------------------------------------------------------------ preparo
    @Override
    protected void windup(int a, int left) {
        super.windup(a, left);
        if (state() != PREP || attack() != a || com.ohm.combat.Lesson.holds(this) || prey == null) return;
        int prep = beat(a).prep();
        switch (a) {
            case SPIN -> round(Math.max(5, prep * 8 / 18), 0, Math.PI * turnSide, 2.4);
            case VEIL_SIDE -> round(Math.max(6, prep * 11 / 24), 2, Math.toRadians(105) * turnSide, 3);
            case PLUNGE, GLANCE -> climb(prep);
            case CAGE -> cage(prep);
            default -> { }
        }
    }

    /** Dá a volta em quem ele caça, por fora, em {@code n} ticks. O corpo anda mesmo: há passo, poeira e respingo no caminho. */
    private void round(int n, int wait, double turn, double end) {
        if (stateTime <= wait || stateTime > n) return;
        double u = (stateTime - wait) / (double) (n - wait), g = bearing + turn * u * u * (3 - 2 * u), r = Mth.lerp(u, radius, end);
        Vec3 go = prey.position().add(Math.cos(g) * r, 0, Math.sin(g) * r).subtract(position()).multiply(1, 0, 1);
        if (go.length() > 1.3) go = go.normalize().scale(1.3);
        setDeltaMovement(go.x, getDeltaMovement().y, go.z);
        trace();
    }

    /** A gaiola: uma volta inteira correndo, com cinco fios cruzados onde a pessoa está. Fecham na ordem em que foram postos. */
    private void cage(int prep) {
        round(prep - 2, 0, Math.PI * 2 * turnSide, 3.4);
        int each = Math.max(2, (prep - 2) / 5), n = stateTime / each;
        if (stateTime % each != 0 || n < 1 || n > 5) return;
        double g = bearing + Math.PI * 2 * turnSide * n / 5;
        Vec3 out = new Vec3(Math.cos(g), 0, Math.sin(g)), along = new Vec3(-out.z, 0, out.x);
        Vec3 mid = prey.position().add(out.scale(0.4)).add(0, 0.7 + 0.18 * n, 0);
        string(mid, along, 3.1, 0.25 * (n % 2 == 0 ? 1 : -1), 10, false);
    }

    private void string(Vec3 mid, Vec3 along, double half, double tilt, int wait, boolean last) {
        voice("iven_aco", 0.9f, 1.5f);
        if (late() && !last && !five && fala.quiet() && once.add("fio")) must("fio", 1);
        later.lay(mid.subtract(along.scale(half)).add(0, -tilt, 0), mid.add(along.scale(half)).add(0, tilt, 0), wait, last);
    }

    /** O que um corte da segunda fase deixa no ar, onde a pessoa estava. */
    private void trail(int a) {
        if (!late() || prey == null || only != 0) return;
        Vec3 f = Cue.dir(getYRot());
        if (a == BREATH || a == CROSSING) { string(position().add(f.scale(6)).add(0, 1.1, 0), f, 6, 0, five ? 0 : 12, five && runs == 0); return; }
        boolean cut = a == SLASH || a == BACKHAND || a == LATE_CUT || a == SPIN || a == TURN_CUT || a == VEIL_SIDE || a == REBUFF;
        if (!cut) return;
        played.add(a == TURN_CUT || a == VEIL_SIDE || a == REBUFF ? SLASH : a);
        if (random.nextFloat() > 0.6f) return;
        Vec3 at = distanceTo(prey) < 4 ? prey.position() : position().add(f.scale(1.8));
        string(at.add(0, 1.1, 0), new Vec3(-f.z, 0, f.x), 2.4, a == BACKHAND ? -0.45 : 0.45, 4 + random.nextInt(16), false);
    }

    /** Sobe na mureta de um pulo, corre nela e agacha na ponta. Sem mureta por perto ele arma o salto de onde está. */
    private void climb(int prep) {
        if (ledge == null) return;
        int hop = Math.max(5, prep * 8 / 28), run = prep * 22 / 28;
        if (stateTime <= hop) { Salto.step(this, ledge, 1.8, stateTime, hop); return; }
        if (stateTime > run) return;
        boolean room = level().getBlockState(BlockPos.containing(getX() + along.x * 0.9, getY() - 0.5, getZ())).isSolid() && !horizontalCollision;
        if (!room) return;
        setDeltaMovement(along.x * 0.5, getDeltaMovement().y, 0);
        float y = yaw(along);
        setYRot(y);
        yBodyRot = yHeadRot = y;
        trace();
    }

    private void trace() {
        if (!(level() instanceof ServerLevel sl)) return;
        boolean wet = wet(sl, position(), 1);
        if (wet) sl.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 0.1, getZ(), 10, 0.25, 0.05, 0.25, 0.15);
        else if (stateTime % 2 == 0) splash(sl, position(), 0.2, 4);
        if (stateTime % 3 == 0) playSound(wet ? SoundEvents.PLAYER_SPLASH : SoundEvents.STONE_STEP, 0.9f, 1.1f);
    }

    // ------------------------------------------------------------------ contato
    @Override
    protected void release(int a) {
        super.release(a);
        trail(a);
        double tilt = switch (a) { case SLASH -> 0.7; case BACKHAND -> -0.5; case LATE_CUT -> 1.5; case SPIN, VEIL_SIDE -> 0.1; case TURN_CUT -> -1; case REBUFF -> 0.4; default -> 9; };
        if (tilt < 9) scene(BossScene.CUT, position().add(0, 1.15, 0), Cue.dir(getYRot()).add(0, tilt, 0), species().reach(a));
    }

    @Override
    protected void contact(int a) {
        if (a == NOTES) deal();
        else if (a == WARD) ward();
        else if (a == CAGE) { if (stateTime == 1) voice("iven_tinido", 1.6f, 1.2f); }
        else super.contact(a);
        if (state() != ACTIVE || attack() != a || stateTime < beat(a).active()) return;
        if (a == PLUNGE) {
            scene(BossScene.STUCK, landing(), Cue.dir(getYRot()), 1);
            open(bit ? STUCK_HIT : STUCK);
        } else flow(a);
    }

    @Override
    protected void spent(int a) {
        if (a == BRAKE && flow(a)) return;
        if (a == BREATH && runs == 0 && !five) { open(DAZED); return; } // a terceira travessia o deixa sem fôlego
        super.spent(a);
    }

    /** Pedra no caminho: a investida para nela e ele fica tonto. */
    @Override
    protected void crash(int a) {
        voice("iven_tinido", 1.6f, 0.7f);
        open(DAZED);
    }

    @Override
    protected boolean strike(LivingEntity e, int a, double push) {
        float was = e.getHealth();
        boolean end = super.strike(e, a, push);
        boolean hurt = e.getHealth() < was;
        bit |= hurt;
        if (hurt && e.isAlive()) { if (e.getHealth() < e.getMaxHealth() * 0.25f) say("fraco", 2, 0.7f); else say("acerta", 4, 0.3f); }
        return end;
    }

    /** Quatro tiras abertas em leque; a quinta, azul, vai reta e só depois. */
    private void deal() {
        if (prey == null || !(level() instanceof ServerLevel sl)) return;
        if (stateTime < FIFTH) face(prey.position());
        if (stateTime == 2) for (int i = 0; i < 4; i++) note(sl, -24 + 16 * i, 0.85, false);
        if (stateTime == FIFTH) note(sl, 0, 1.15, true);
        if (stateTime == FIFTH - 8) playSound(OhmSounds.CRAWLER_CLICK.get(), 1.8f, 1.5f); // o mesmo clique dos golpes azuis
    }

    private void note(ServerLevel sl, double off, double speed, boolean blue) {
        Vec3 from = position().add(0, 1.35, 0).add(Cue.dir(getYRot()).scale(0.7)), to = prey.position().add(0, prey.getBbHeight() * 0.6, 0).subtract(from).normalize();
        sl.addFreshEntity(new Bilhete(sl, this, from, to.yRot((float) Math.toRadians(off)).scale(speed), blue));
        voice("iven_bilhete", 1.4f, blue ? 1.3f : 0.95f + random.nextFloat() * 0.1f);
    }

    /** A quinta voltou para ele. */
    @Override public float hurls(Arremesso what) { return species().damage(NOTES); }
    @Override
    public void stung() {
        voice("iven_tinido", 2, 0.8f);
        addPosture(50);
        if (isAlive() && !exposed() && state() != TURNING) open(DAZED);
    }

    /** Lâmina em pé: acompanha devagar, então dar a volta vence. */
    private void ward() {
        if (prey == null) return;
        float want = yaw(prey.position().subtract(position())), y = Mth.approachDegrees(getYRot(), want, 5);
        setYRot(y);
        yBodyRot = yHeadRot = y;
    }

    // ------------------------------------------------------------------ o que chega nele
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || !isAlive() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !(source.getEntity() instanceof ServerPlayer p)) return super.hurt(source, amount);
        boolean shot = source.getDirectEntity() instanceof Projectile;
        boolean front = Cue.dir(getYRot()).dot(p.position().subtract(position()).multiply(1, 0, 1).normalize()) > 0.3;
        if (state() == ACTIVE && attack() == WARD) {
            if (!front) {
                boolean ok = super.hurt(source, amount);
                if (ok && isAlive() && state() == ACTIVE) { open(FLANKED); say("costas", 2, 0.8f); }
                return ok;
            }
            if (tickCount - clangAt < 5) return false; // golpe de vários contatos conta uma vez
            clang(p);
            if (!shot && ++held >= PATIENCE) { start(REBUFF); say("guarda", 2, 0.6f); }
            return false;
        }
        if (tickCount - cutAt > CUT_REST) cuts = 0;
        if (shot && front && !passive && cuts < CUTS && (state() == STALK || state() == IDLE)) { // de guarda ele corta; armando, golpeando ou voltando, a flecha entra
            cuts++;
            cutAt = tickCount;
            clang(p);
            if (state() == IDLE && !p.isCreative()) { prey = p; enter(STALK, NONE); }
            hunt.struck(p, distanceTo(p), false);
            say("flecha", 2, 0.5f);
            return false;
        }
        return super.hurt(source, amount);
    }

    private void clang(ServerPlayer p) {
        clangAt = tickCount;
        voice("iven_tinido", 1.8f, 0.95f + random.nextFloat() * 0.12f);
        level().broadcastEntityEvent(this, FLICK);
        Vec3 at = position().add(0, 1.3, 0).add(p.position().subtract(position()).multiply(1, 0, 1).normalize().scale(0.7));
        if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 8, 0.1, 0.15, 0.1, 0.25);
    }

    @Override public void handleEntityEvent(byte id) { if (id == FLICK) flickAt = tickCount; else super.handleEntityEvent(id); }

    /** Ticks desde que a lâmina aparou algo, ou negativo se já passou. */
    public float flick(float pt) { float t = tickCount - flickAt + pt; return t < 8 ? t : -1; }

    // ------------------------------------------------------------------ segunda fase (0.10.32, orientação 051)
    /** Ele baixa o joelho como quem se rende, e se levanta. */
    @Override public int turnTicks() { return firm() ? 78 : super.turnTicks(); }
    @Override
    protected void turned() {
        runs = 0;
        played.clear();
        later.clear();
        still();
    }
    @Override
    protected void turning(int t) {
        if (t == 6) voice("iven_crava", 1.8f, 0.8f);
        if (t == 14) { speak("ohm.fala.iven.divida"); fala.hold(100); }
        if (t == 46) { voice("iven_pano", 2.4f, 0.7f); scene(BossScene.VEIL, position(), Cue.dir(getYRot()), 1.4); }
        if (t == 58) { voice("iven_tinido", 2.6f, 0.8f); scene(BossScene.WORLD, position(), Cue.dir(getYRot()), 1); }
    }
    // ------------------------------------------------------------------ falas da luta (0.10.36, orientação 055)
    /** Uma fala sobre o que acabou de acontecer, se ele não falou há pouco. */
    private void say(String about, int n, float chance) { if (only == 0) fala.say(about, n, chance); }
    /** Fala que marca um momento: só espera a anterior acabar. */
    private void must(String about, int n) { if (only == 0) fala.must(about, n); }

    /** O que ele nota sem que um golpe conte: a guarda partida, a distância e a própria vida. */
    private void heed() {
        boolean down = state() == BROKEN;
        if (down && !fell) say("quebra", 3, 0.8f);
        fell = down;
        if (state() == IDLE) { once.clear(); aloof = 0; return; }
        if (getHealth() < getMaxHealth() * 0.3f && late() && !down && state() != TURNING && !five && fala.quiet() && once.add("baixo")) must("baixo", 2);
        aloof = state() == STALK && prey != null && distanceTo(prey) > 13 ? aloof + 1 : Math.max(0, aloof - 2);
        if (aloof > 70) { aloof = 0; say("longe", 3, 0.8f); }
    }

    @Override protected void answered(int attack) { super.answered(attack); say("aparo", 4, 0.35f); }
    @Override public void finish(ServerPlayer p) {
        super.finish(p);
        fala.hold(0);
        say("fim", 2, 1);
        aloof = 0;
    }

    private void speak(String key) { fala.speak(key); }

    @Override public void die(DamageSource source) {
        if (!level().isClientSide) { later.clear(); speak("ohm.fala.iven.paga"); tell("ohm.luta.iven.rende"); }
        super.die(source);
    }

    public Contratempo later() { return later; }
    boolean prey(LivingEntity e) { return foe(e); }
    /** Um fio se fechou em alguém. Verdadeiro se foi aparado. */
    boolean thread(LivingEntity e, boolean last) { return area(e, last ? CROSSING : SLASH, 0.25, null, 0.7f) == com.ohm.combat.Strikes.Result.PARRIED; }
    /** O corte da Quinta. */
    boolean fifth(LivingEntity e, Vec3 from) { return area(e, SLASH, 0.3, from, 0.7f) == com.ohm.combat.Strikes.Result.PARRIED; }
    /** O quinto fio do fôlego foi respondido: a postura dele se parte. */
    void answered() {
        tell("ohm.luta.iven.quinto");
        addPosture(maxPosture());
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(LATER, new net.minecraft.nbt.CompoundTag());
    }

    @Override
    public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (LATER.equals(key) && level().isClientSide) later.read(entityData.get(LATER), tickCount);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel sl) || com.ohm.combat.Lesson.holds(this)) return;
        heed();
        if (quintaRest > 0) quintaRest--;
        if (exposed() || state() == IDLE) { later.clear(); runs = 0; five = false; played.clear(); } // de guarda aberta, nada do que ele deixou se fecha
        else {
            int s = state();
            boolean calm = runs == 0 && s != ACTIVE && s != TURNING && (s != PREP || beat(attack()).prep() - stateTime > Contratempo.CLOSE + 8);
            later.tick(sl, calm);
            if (five && runs == 0 && s != PREP && s != ACTIVE && !later.any()) five = false;
        }
        net.minecraft.nbt.CompoundTag t = later.news();
        if (t != null) entityData.set(LATER, t);
    }

    /** A sequência acabou: às vezes o véu a repete do outro lado. Em grupo, contra outra pessoa. */
    private void echo() {
        List<Integer> moves = List.copyOf(played.size() > 3 ? played.subList(0, 3) : played);
        played.clear();
        if (!late() || only != 0 || five || quintaRest > 0 || moves.isEmpty() || prey == null || peril() != 0 || random.nextFloat() > 0.6f) return;
        ServerPlayer on = prey;
        for (ServerPlayer p : fighters()) if (p != prey) on = p;
        quintaRest = 170;
        later.call(on, moves);
        say("quinta", 2, 0.6f);
    }

    // ------------------------------------------------------------------ véu e passo
    @Override
    protected void prowl(ServerLevel sl, int kind, int age) {
        if (age > 90 || attack() != VEIL_SIDE && attack() != VEIL_ABOVE || state() == RECOVER && stateTime > 8 || exposed()) still();
    }

    /** Depois de um golpe ele não fica: recua ou sai de lado, se couber. */
    @Override
    protected void rested(int a) {
        echo();
        super.rested(a);
        if (state() != STALK || prey == null || only != 0 || distanceTo(prey) > 4 || random.nextFloat() > 0.45f) return;
        Vec3 off = position().subtract(prey.position()).multiply(1, 0, 1).normalize();
        if (hunt.dash(this, off.add(new Vec3(-off.z, 0, off.x).scale(turnSide * 0.9)), 3.4, 6, heights())) voice(swift(), 1.4f, 1.1f);
    }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return OhmSounds.extra("iven_pano"); }
    @Override protected SoundEvent getDeathSound() { return OhmSounds.extra("iven_crava"); }
    @Override protected void playStepSound(BlockPos pos, BlockState st) { playSound(SoundEvents.STONE_STEP, 0.5f, 1.05f); }
}
