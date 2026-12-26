package com.ohm.entity;

import com.ohm.campaign.Journey;
import com.ohm.combat.Cue;
import com.ohm.combat.Lesson;
import com.ohm.combat.Lunge;
import com.ohm.combat.Strikes;
import com.ohm.creature.Blow;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Criatura grande (elite ou chefe). A espécie declara a distância e a forma de cada golpe em {@link Way}; escolha, sinal e
 * contato saem daqui pela cor: azul à frente, vermelho em faixa, âmbar em anel que anda ou em leque. O dano usa a mesma
 * medida do desenho ({@link Cue#lane}, {@link Cue#ring}, {@link Cue#fanRay}). Regras da orientação 021: nunca três vezes o
 * mesmo golpe, e uma pausa depois de dois com sinal.
 */
public abstract class Colosso extends Fera {
    private static final int REST = 24;
    /** Altura de onde a onda parte. */
    private static final double SOURCE = 1.6;

    /**
     * @param near  distância mínima para começar, do centro dela ao jogador
     * @param far   distância máxima
     * @param half  meia abertura em graus (azul, comum e leque) ou meia largura em blocos (faixa)
     * @param lock  ticks antes do contato em que a direção trava
     * @param push  empurrão
     * @param phase fase em que o golpe aparece (1 ou 2); 0 é golpe que só vem emendado em outro
     * @param inner raio seguro no meio do anel ou do leque
     * @param speed blocos por tick quando o golpe é o corpo inteiro correndo pela faixa (0: parado)
     * @param low   onda rente ao chão: um bloco acima é seguro
     * @param sweep leque varrido durante o contato: 1 da esquerda para a direita dela, −1 ao contrário, 0 de uma vez
     */
    protected record Way(double near, double far, double half, int lock, double push, int phase, double inner, double speed, boolean low, int sweep) {
        Way(double near, double far, double half, int lock, double push, int phase) { this(near, far, half, lock, push, phase, 0, 0, false, 0); }
        Way hollow(double r) { return new Way(near, far, half, lock, push, phase, r, speed, low, sweep); }
        Way rush(double v) { return new Way(near, far, half, lock, push, phase, inner, v, low, sweep); }
        Way flood() { return new Way(near, far, half, lock, push, phase, inner, speed, true, sweep); }
        Way swept(int side) { return new Way(near, far, half, lock, push, phase, inner, speed, low, side); }
    }

    /** Duração da abertura própria da espécie (comporta, tontura); 0 quando a parada vem de um aparo. */
    private static final EntityDataAccessor<Integer> SPAN = SynchedEntityData.defineId(Colosso.class, EntityDataSerializers.INT);

    /** Quem já foi resolvido neste contato. */
    protected final Set<UUID> met = new HashSet<>();
    private int last, row, signs, pause, skirt, side = 1, foot = 1, taught;
    private double trod;
    private Vec3 was = Vec3.ZERO;
    private boolean turned;

    protected Colosso(EntityType<? extends Colosso> type, Level level) { super(type, level); }

    // ------------------------------------------------------------------ o que a espécie decide
    protected abstract Way way(int attack);
    /** Avanço dos golpes azuis, em blocos. */
    private static final double ADVANCE = 2.5;
    /** Lascas, água ou faíscas que marcam o golpe no chão. */
    protected abstract ParticleOptions debris();
    protected abstract SoundEvent warning(int attack);
    protected abstract SoundEvent impact(int attack);
    /** Golpe emendado depois deste; quem depende da segunda fase confere {@link #late()}. */
    protected int follow(int attack) { return NONE; }
    /** Golpe que mostra a estratégia da luta: quando cabe, é escolhido na maioria das vezes. */
    protected int favourite() { return NONE; }
    /** Graus por tick. Corpo que vira devagar também não desvia de caminho como um animal: anda reto até o alvo. */
    protected float turnRate() { return 180; }
    private boolean heavy() { return turnRate() < 180; }
    /** Quantas vezes o modelo do Blockbench é aumentado; as medidas de {@link #figure()} já contam com isso. */
    public float size() { return 1; }
    /** A investida bateu em pedra, madeira ou comporta. */
    protected void crash(int attack) { enter(RECOVER, attack); }
    /** A investida acabou sem bater em nada. */
    protected void spent(int attack) { enter(RECOVER, attack); }
    /** A segunda fase começou. */
    protected void turned() {}
    /** Largura e altura do corpo inteiro, em blocos: a caixa de colisão é só o tronco. */
    public abstract double[] figure();

    public void asTrial(int only, boolean passive, int phase) {
        asTrial(only, passive);
        List<Float> t = species().turns();
        if (phase > 1 && phase - 2 < t.size()) setHealth(getMaxHealth() * t.get(phase - 2));
        for (int i = 1; i < cooldown.length; i++) cooldown[i] = 20;
    }

    /** Vida em que a fase dada termina (1 é a primeira). */
    public float turnAt(int phase) {
        List<Float> t = species().turns();
        return phase < 1 || phase > t.size() ? 0 : getMaxHealth() * t.get(phase - 1);
    }

    protected boolean late() { return !species().turns().isEmpty() && getHealth() <= turnAt(1); }
    private Blow.Sign sign(int attack) { return species().blow(attack).sign(); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(SPAN, 0);
    }

    /** Abertura própria da espécie, com pose própria no modelo. */
    protected void open(int ticks) {
        entityData.set(SPAN, ticks);
        enter(STUNNED, attack());
    }

    /** Ticks da abertura em curso; 0 se ela veio de um aparo. */
    public int span() { return entityData.get(SPAN); }
    @Override protected int parried(int attack) { return span() > 0 ? span() : super.parried(attack); }
    /** Correndo pela faixa: o modelo soma a andadura ao golpe. */
    public boolean rushing() { return state() == ACTIVE && attack() != NONE && way(attack()).speed > 0; }

    /** Aviso curto a quem está na luta. */
    protected void tell(String key) {
        for (Player p : level().players()) if (p instanceof ServerPlayer sp && distanceTo(sp) < species().territory()) Journey.say(sp, 1, "", key);
    }

    /** Primeira vez que esta criatura precisa explicar uma regra: cada bit fala uma vez. */
    protected void teach(int bit, String key) {
        if ((taught & 1 << bit) != 0) return;
        taught |= 1 << bit;
        tell(key);
    }

    // ------------------------------------------------------------------ sinal
    @Override
    public Cue cue(float pt) {
        int s = state(), a = attack();
        if (a == NONE || s != PREP && s != ACTIVE || species().blow(a) == null) return null;
        Blow.Beat b = beat(a);
        float prep = b.prep(), age = stateAge(pt) + (s == ACTIVE ? prep : 0);
        Way w = way(a);
        boolean locked = age >= prep - w.lock;
        double reach = species().reach(a);
        if (w.speed > 0) return chargeCue(pt, reach, w.half, w.lock, w.speed);
        return switch (sign(a)) {
            case COMMON -> null;
            case BLUE -> blueCue(pt, w.half, ADVANCE);
            case RED -> new Cue(cueId(), Cue.Kind.RED, age, prep, locked, getYRot(), getPosition(pt), reach, w.half, prep + b.active());
            case RING -> new Cue(cueId(), Cue.Kind.AMBER_RING, age, prep, true, getYRot(), position().add(0, SOURCE, 0), reach, 0, prep + b.active(), w.inner, w.low);
            case FAN -> new Cue(cueId(), Cue.Kind.AMBER_FAN, age, prep, locked, getYRot(), mouth(), reach, w.half, prep + b.active(), w.inner, false);
        };
    }

    /** Vértice do leque: a frente do tronco. */
    private Vec3 mouth() { return position().add(Cue.dir(getYRot()).scale(getBbWidth() * 0.3)); }

    // ------------------------------------------------------------------ escolha
    @Override protected void idle() { if (notice()) playSound(warning(1), 1.6f, 0.7f); }

    @Override
    protected void stalk() {
        if (!turned && late()) {
            turned = true;
            turned();
        }
        double d = distanceTo(prey);
        if (heavy() && skirt == 0 && d > 1.5) face(prey.position());
        if (pause > 0) pause--;
        else if (hasLineOfSight(prey)) {
            List<Integer> fit = new ArrayList<>();
            for (int a = 1; a <= species().blows().size(); a++) if (fits(a, d) && !(a == last && row >= 2 && only == 0)) fit.add(a);
            if (!fit.isEmpty()) {
                beginning();
                start(fit.contains(favourite()) && random.nextFloat() < 0.65f ? favourite() : fit.get(random.nextInt(fit.size())));
                return;
            }
        }
        if (only != 0 && d < way(only).near) { // golpe repetido que pede distância: abre espaço
            if (heavy()) { // de frente para o alvo, em ré
                Vec3 to = position().subtract(Cue.dir(getYRot()).scale(0.12));
                setDeltaMovement(to.x - getX(), getDeltaMovement().y, to.z - getZ());
            } else if (tickCount % 5 == 0) {
                Vec3 to = position().add(position().subtract(prey.position()).multiply(1, 0, 1).normalize().scale(5));
                getNavigation().moveTo(to.x, to.y, to.z, 1.2);
            }
            return;
        }
        double stop = getBbWidth() / 2 + 1;
        if (d <= stop) getNavigation().stop();
        else if (heavy()) walk(prey.position(), d > 12 ? 1.25 : 1.0);
        else if (tickCount % 5 == 0) getNavigation().moveTo(prey, d > 9 ? 1.3 : 1.0);
    }

    /** Um golpe novo foi escolhido (não emendado). */
    protected void beginning() {}

    /** Passo de colosso: reto até o alvo; se encostar em pedra, contorna por um lado e depois pelo outro. */
    private void walk(Vec3 to, double pace) {
        if (skirt > 0) skirt--;
        else if (horizontalCollision) { skirt = 24; side = -side; }
        if (skirt > 0) turn(bearing(to) + side * 60);
        Vec3 p = position().add(Cue.dir(getYRot()).scale(3));
        getMoveControl().setWantedPosition(p.x, getY(), p.z, pace);
    }

    private float bearing(Vec3 t) { return (float) (Mth.atan2(t.z - getZ(), t.x - getX()) * Mth.RAD_TO_DEG) - 90f; }

    private void turn(float yaw) {
        float y = heavy() ? Mth.approachDegrees(getYRot(), yaw, turnRate()) : yaw;
        setYRot(y);
        yBodyRot = yHeadRot = y;
    }

    @Override protected void face(Vec3 t) { turn(bearing(t)); }

    private boolean fits(int a, double d) {
        Way w = way(a);
        if (!ready(a) || d < w.near || d > w.far || only != a && (w.phase == 0 || w.phase == 2 && !late())) return false;
        // Corpo pesado só ataca o que está à frente; chegar pelo lado compra tempo.
        return !heavy() || sign(a) == Blow.Sign.RING || Math.abs(Mth.wrapDegrees(bearing(prey.position()) - getYRot())) < 45;
    }

    @Override
    protected void start(int attack) {
        entityData.set(SPAN, 0);
        super.start(attack);
        met.clear();
        playSound(warning(attack), 1.8f, 0.8f);
    }

    /** Quem luta com o grupo todo para o encontro inteiro na lição. */
    @Override public boolean engages(ServerPlayer sp) { return roused() && distanceTo(sp) < species().territory(); }

    @Override
    protected void windup(int attack, int left) {
        Way w = way(attack);
        Blow.Sign s = sign(attack);
        boolean blue = s == Blow.Sign.BLUE;
        if (blue ? !Lunge.step(this, prey, left, ADVANCE, getBbWidth() / 2 + 1.2) && prey != null : prey != null && left > w.lock) face(prey.position());
        if (!blue && left == w.lock) { // o servidor e o desenho passam a ler a mesma direção
            float yaw = Cue.netYaw(getYRot());
            setYRot(yaw);
            yBodyRot = yHeadRot = yaw;
            if (s == Blow.Sign.RED || s == Blow.Sign.FAN) playSound(OhmSounds.CRAWLER_WARN.get(), 1.4f, 0.7f);
        }
        if (s == Blow.Sign.BLUE && (left == 7 || left == 3)) playSound(OhmSounds.CRAWLER_CLICK.get(), 1.8f, left == 7 ? 1.1f : 1.5f); // o clique duplo dos golpes azuis
        if (s == Blow.Sign.COMMON || prey == null || stateTime < 2 || left <= 4 || distanceTo(prey) > species().reach(attack) + getBbWidth() / 2 + 3 || !hasLineOfSight(prey)) return;
        Lesson.begin(prey, this, s == Blow.Sign.BLUE ? Lesson.Topic.AZUL : s == Blow.Sign.RED ? Lesson.Topic.VERMELHO : Lesson.Topic.AMBAR);
    }

    @Override
    protected void release(int attack) {
        met.clear();
        playSound(impact(attack), 2.4f, 0.8f);
        Way w = way(attack);
        if (w.speed > 0) launch(species().reach(attack), w.half);
    }

    // ------------------------------------------------------------------ contato
    @Override
    protected void contact(int attack) {
        if (!(level() instanceof ServerLevel sl)) return;
        if (way(attack).speed > 0) { rush(sl, attack); return; }
        switch (sign(attack)) {
            case COMMON, BLUE -> { if (!landed) hit(attack, way(attack).half, way(attack).push, SOURCE); }
            case RED -> { if (stateTime == 1) lane(sl, attack, 0, laneFree(sl, attack)); }
            case FAN -> { if (stateTime == 1 || way(attack).sweep != 0) fan(sl, attack); }
            case RING -> ring(sl, attack);
        }
    }

    /** O corpo é o golpe: quem está na frente dele, dentro da faixa, é pego uma vez. */
    private void rush(ServerLevel sl, int a) {
        Way w = way(a);
        Vec3 dir = Cue.dir(getYRot()), across = new Vec3(-dir.z, 0, dir.x);
        double body = getBbWidth() / 2;
        for (LivingEntity e : targets(1.5)) {
            Vec3 to = e.position().subtract(position());
            double along = to.dot(dir);
            if (along < -body * 0.5 || along > body + 0.9 || Math.abs(to.dot(across)) > w.half + e.getBbWidth() / 2 || !met.add(e.getUUID())) continue;
            strike(e, a, w.push);
            if (state() != ACTIVE) return;
        }
        for (int s = -1; s <= 1; s += 2) splash(sl, position().add(across.scale(s * w.half * 0.8)), 0.4, 6);
        if (stateTime % 4 == 0) playSound(OhmSounds.GROUND_SLAM.get(), 1.2f, 1.3f);
        switch (charge(species().reach(a), w.speed)) {
            case WALL -> crash(a);
            case END -> spent(a);
            default -> { }
        }
    }

    /** Até onde a faixa está livre: a mesma conta que o chão mostrou. */
    protected double laneFree(ServerLevel sl, int a) { return Cue.lane(sl, this, position(), Cue.dir(getYRot()), species().reach(a), way(a).half, heights()); }

    /** Fere quem está entre duas distâncias da faixa. Cada pessoa é resolvida uma vez até {@link #met} ser limpo. */
    protected void lane(ServerLevel sl, int a, double from, double to) {
        Way w = way(a);
        Vec3 dir = Cue.dir(getYRot()), across = new Vec3(-dir.z, 0, dir.x);
        for (double t = Math.max(getBbWidth() / 2, from); t < to; t += 0.8) splash(sl, position().add(dir.scale(t)), w.half * 0.5, 7);
        for (LivingEntity e : targets(species().reach(a))) {
            Vec3 at = e.position().subtract(position());
            double along = at.dot(dir);
            if (along < from || along > to + 0.3 || Math.abs(at.dot(across)) > w.half + e.getBbWidth() / 2 || !met.add(e.getUUID())) continue;
            strike(e, a, w.push);
        }
    }

    /** Leque: vale o menor alcance entre os dois raios vizinhos, então atrás da pedra é seguro. */
    private void fan(ServerLevel sl, int a) {
        Way w = way(a);
        Vec3 from = mouth();
        double[] rays = new double[Cue.FAN_RAYS];
        // Leque varrido: neste tick só a fatia por onde o peso passa.
        double n = beat(a).active(), lo = w.sweep == 0 ? -1 : (stateTime - 1) / n * 2 - 1, hi = w.sweep == 0 ? 1 : stateTime / n * 2 - 1;
        for (int i = 0; i < rays.length; i++) {
            double g = Cue.fanAngle(getYRot(), w.half, i);
            rays[i] = Cue.fanRay(sl, this, from, g, species().reach(a));
            double at = (i / (rays.length - 1.0) * 2 - 1) * (w.sweep < 0 ? -1 : 1);
            if (at < lo - 0.01 || at > hi + 0.01) continue;
            for (double t = Math.max(1, w.inner); t < rays[i]; t += 1.2) splash(sl, from.add(Math.cos(g) * t, 0, Math.sin(g) * t), 0.3, 4);
        }
        for (LivingEntity e : targets(species().reach(a) + getBbWidth())) {
            Vec3 to = e.position().subtract(from).multiply(1, 0, 1);
            double d = to.length(), g = Mth.wrapDegrees(Math.toDegrees(Math.atan2(to.z, to.x)) - 90 - getYRot());
            if (d < w.inner || d > 0.8 && Math.abs(g) > w.half + 2) continue;
            double at = Mth.clamp(g / w.half, -1, 1) * (w.sweep < 0 ? -1 : 1);
            if (at < lo - 0.02 || at > hi + 0.02 || met.contains(e.getUUID())) continue;
            double k = Mth.clamp((g / w.half + 1) / 2, 0, 1) * (rays.length - 1);
            int i = Math.min(rays.length - 2, (int) k);
            if (d <= Math.max(0.8, Math.min(rays[i], rays[i + 1]) + 0.3)) { met.add(e.getUUID()); area(e, a, w.push); }
        }
    }

    /** A onda anda: cada um é decidido uma vez, quando ela chega nele. Pedra no caminho protege. */
    private void ring(ServerLevel sl, int a) {
        Way w = way(a);
        double max = species().reach(a), n = beat(a).active(), r1 = w.inner + (max - w.inner) * Math.min(1, stateTime / n), r0 = w.inner + (max - w.inner) * (stateTime - 1) / n;
        int dots = max > 12 ? 36 : 20;
        for (int i = 0; i < dots; i++) {
            double g = (i + (stateTime & 1) * 0.5) * Mth.TWO_PI / dots;
            splash(sl, position().add(Math.cos(g) * r1, 0, Math.sin(g) * r1), 0.15, 2);
        }
        Vec3 eye = position().add(0, SOURCE, 0);
        for (LivingEntity e : targets(max)) {
            double d = Math.hypot(e.getX() - getX(), e.getZ() - getZ());
            if (d > r1 || d < w.inner && stateTime > 1 || met.contains(e.getUUID())) continue;
            met.add(e.getUUID());
            if (d < w.inner || w.low && e.getY() >= getY() + Cue.DRY) continue; // no abrigo do meio, ou em pé numa pedra seca
            if (d < r0 - 1.2) continue; // entrou por dentro da onda que já passou
            if (sl.clip(new ClipContext(eye, e.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.BLOCK) {
                if (e instanceof ServerPlayer sp) sp.playNotifySound(OhmSounds.PULSE_MUFFLED.get(), SoundSource.HOSTILE, 1.0f, 1.0f);
                continue;
            }
            area(e, a, w.push);
        }
    }

    private List<LivingEntity> targets(double reach) {
        return level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(reach, 1, reach), e -> e != this && e.isAlive() && !e.isSpectator() && e.getType() != getType() && !(e instanceof Survivor));
    }

    /** Golpe de área: a guarda não segura, a esquiva no instante certo evita. */
    private void area(LivingEntity e, int a, double push) {
        if (e instanceof ServerPlayer sp && Strikes.rolledThrough(sp)) return;
        if (e.hurt(e instanceof ServerPlayer ? Strikes.area(this) : damageSources().mobAttack(this), species().damage(a))) shove(e, push);
    }

    protected void splash(ServerLevel sl, Vec3 p, double wide, int n) { sl.sendParticles(debris(), p.x, getY() + 0.15, p.z, n, wide, 0.15, wide, 0.12); }

    // ------------------------------------------------------------------ depois do golpe
    @Override
    protected void rested(int attack) {
        if (attack == NONE) return;
        row = attack == last ? row + 1 : 1;
        last = attack;
        int next = follow(attack);
        if (only == 0 && next != NONE && prey != null && chained(next)) { start(next); return; }
        signs = sign(attack) == Blow.Sign.COMMON ? 0 : signs + 1;
        if (signs < 2) return;
        signs = 0;
        pause = REST;
    }

    /** Um golpe emendado não espera o próprio intervalo. O anel vem de qualquer distância, para a cadência não falhar. */
    private boolean chained(int a) {
        double d = distanceTo(prey);
        return sign(a) == Blow.Sign.RING || d >= way(a).near && d <= way(a).far && hasLineOfSight(prey);
    }

    @Override public com.ohm.creature.Rank rank() { return com.ohm.creature.Rank.BOSS; }
    @Override public void knockback(double s, double x, double z) { }
    @Override public boolean isPushable() { return !heavy() && super.isPushable(); }
    /** Dá para passar por baixo e entre as pernas de um colosso sem ser empurrado. */
    @Override protected void pushEntities() { if (!heavy()) super.pushEntities(); }

    /** Cada passada pesa: som e poeira a cada trecho andado, nunca a cada bloco. */
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!heavy() || !(level() instanceof ServerLevel sl) || !onGround()) return;
        trod += Math.min(1, position().subtract(was).horizontalDistance());
        was = position();
        if (trod < figure()[0] * 0.3) return;
        trod = 0;
        foot = -foot;
        Vec3 f = Cue.dir(getYRot());
        splash(sl, position().add(-f.z * foot * getBbWidth() * 0.45, 0, f.x * foot * getBbWidth() * 0.45), 0.7, 14);
        playSound(tread(), 2.2f, 0.55f + random.nextFloat() * 0.08f);
    }

    /** Som da passada de um colosso. */
    protected SoundEvent tread() { return OhmSounds.GROUND_SLAM.get(); }

    /** O corpo leva mais tempo para cair do que um animal: o modelo usa a mesma duração. */
    public static final int FALL = 46;

    @Override
    protected void tickDeath() {
        if (++deathTime < FALL || level().isClientSide || isRemoved()) return;
        level().broadcastEntityEvent(this, (byte) 60);
        remove(RemovalReason.KILLED);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        double[] f = figure();
        return AABB.ofSize(position().add(0, f[1] / 2, 0), f[0] + 2, f[1] + 1, f[0] + 2);
    }
}
