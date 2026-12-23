package com.ohm.entity;

import com.ohm.combat.Cue;
import com.ohm.combat.Lesson;
import com.ohm.combat.Strikes;
import com.ohm.creature.Blow;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
    /** Ticks que a onda leva até a borda, como no Devorador. */
    private static final int WAVE = 10, REST = 24;
    /** Altura de onde a onda parte. */
    private static final double SOURCE = 1.6;

    /**
     * @param near  distância mínima para começar, do centro dela ao jogador
     * @param far   distância máxima
     * @param half  meia abertura em graus (azul, comum e leque) ou meia largura em blocos (faixa)
     * @param lock  ticks antes do contato em que a direção trava
     * @param push  empurrão
     * @param phase fase em que o golpe aparece (1 ou 2)
     */
    protected record Way(double near, double far, double half, int lock, double push, int phase) {}

    private final Set<UUID> met = new HashSet<>();
    private int last, row, signs, pause;
    private boolean turned;

    protected Colosso(EntityType<? extends Colosso> type, Level level) { super(type, level); }

    // ------------------------------------------------------------------ o que a espécie decide
    protected abstract Way way(int attack);
    /** Lascas, água ou faíscas que marcam o golpe no chão. */
    protected abstract ParticleOptions debris();
    protected abstract SoundEvent warning(int attack);
    protected abstract SoundEvent impact(int attack);
    /** Golpe emendado depois deste, só na segunda fase. */
    protected int follow(int attack) { return NONE; }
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

    private boolean late() { return !species().turns().isEmpty() && getHealth() <= turnAt(1); }
    private Blow.Sign sign(int attack) { return species().blow(attack).sign(); }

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
        return switch (sign(a)) {
            case COMMON -> null;
            case BLUE -> new Cue(cueId(), Cue.Kind.BLUE, age, prep, false, getYRot(), getPosition(pt), 0, 0, prep + 2);
            case RED -> new Cue(cueId(), Cue.Kind.RED, age, prep, locked, getYRot(), getPosition(pt), reach, w.half, prep + b.active());
            case RING -> new Cue(cueId(), Cue.Kind.AMBER_RING, age, prep, true, getYRot(), position().add(0, SOURCE, 0), reach, 0, prep + WAVE);
            case FAN -> new Cue(cueId(), Cue.Kind.AMBER_FAN, age, prep, locked, getYRot(), mouth(), reach, w.half, prep + b.active());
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
        if (pause > 0) pause--;
        else if (hasLineOfSight(prey)) {
            List<Integer> fit = new ArrayList<>();
            for (int a = 1; a <= species().blows().size(); a++) if (fits(a, d) && !(a == last && row >= 2 && only == 0)) fit.add(a);
            if (!fit.isEmpty()) { start(fit.get(random.nextInt(fit.size()))); return; }
        }
        if (only != 0 && d < way(only).near) { // golpe repetido que pede distância: abre espaço
            if (tickCount % 5 == 0) {
                Vec3 to = position().add(position().subtract(prey.position()).multiply(1, 0, 1).normalize().scale(5));
                getNavigation().moveTo(to.x, to.y, to.z, 1.2);
            }
            return;
        }
        double stop = getBbWidth() / 2 + 1;
        if (d <= stop) getNavigation().stop();
        else if (tickCount % 5 == 0) getNavigation().moveTo(prey, d > 9 ? 1.3 : 1.0);
    }

    private boolean fits(int a, double d) {
        Way w = way(a);
        return ready(a) && d >= w.near && d <= w.far && (only == a || w.phase == 1 || late());
    }

    @Override
    protected void start(int attack) {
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
        if (prey != null && left > w.lock) face(prey.position());
        if (left == w.lock) { // o servidor e o desenho passam a ler a mesma direção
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
    }

    // ------------------------------------------------------------------ contato
    @Override
    protected void contact(int attack) {
        if (!(level() instanceof ServerLevel sl)) return;
        switch (sign(attack)) {
            case COMMON, BLUE -> { if (!landed) hit(attack, way(attack).half, way(attack).push, SOURCE); }
            case RED -> { if (stateTime == 1) lane(sl, attack); }
            case FAN -> { if (stateTime == 1) fan(sl, attack); }
            case RING -> ring(sl, attack);
        }
    }

    /** Faixa reta até a primeira parede: é a mesma que o chão mostrou. */
    private void lane(ServerLevel sl, int a) {
        Way w = way(a);
        Vec3 dir = Cue.dir(getYRot()), side = new Vec3(-dir.z, 0, dir.x);
        double free = Cue.lane(sl, this, position(), dir, species().reach(a), w.half, heights());
        for (double t = getBbWidth() / 2; t < free; t += 0.8) splash(sl, position().add(dir.scale(t)), w.half * 0.5, 7);
        for (LivingEntity e : targets(species().reach(a))) {
            Vec3 to = e.position().subtract(position());
            double along = to.dot(dir);
            if (along < 0 || along > free + 0.3 || Math.abs(to.dot(side)) > w.half + e.getBbWidth() / 2) continue;
            strike(e, a, w.push);
        }
    }

    /** Leque: vale o menor alcance entre os dois raios vizinhos, então atrás da pedra é seguro. */
    private void fan(ServerLevel sl, int a) {
        Way w = way(a);
        Vec3 from = mouth();
        double[] rays = new double[Cue.FAN_RAYS];
        for (int i = 0; i < rays.length; i++) {
            double g = Cue.fanAngle(getYRot(), w.half, i);
            rays[i] = Cue.fanRay(sl, this, from, g, species().reach(a));
            for (double t = 1; t < rays[i]; t += 1.2) splash(sl, from.add(Math.cos(g) * t, 0, Math.sin(g) * t), 0.3, 4);
        }
        for (LivingEntity e : targets(species().reach(a) + getBbWidth())) {
            Vec3 to = e.position().subtract(from).multiply(1, 0, 1);
            double d = to.length(), g = Mth.wrapDegrees(Math.toDegrees(Math.atan2(to.z, to.x)) - 90 - getYRot());
            if (d > 0.8 && Math.abs(g) > w.half + 2) continue;
            double k = Mth.clamp((g / w.half + 1) / 2, 0, 1) * (rays.length - 1);
            int i = Math.min(rays.length - 2, (int) k);
            if (d <= Math.max(0.8, Math.min(rays[i], rays[i + 1]) + 0.3)) area(e, a, w.push);
        }
    }

    /** A onda anda: cada um é decidido uma vez, quando ela chega nele. Pedra no caminho protege. */
    private void ring(ServerLevel sl, int a) {
        double max = species().reach(a), r1 = max * Math.min(1, stateTime / (double) WAVE), r0 = max * (stateTime - 1) / WAVE;
        for (int i = 0; i < 20; i++) {
            double g = (i + (stateTime & 1) * 0.5) * Mth.TWO_PI / 20;
            splash(sl, position().add(Math.cos(g) * r1, 0, Math.sin(g) * r1), 0.15, 2);
        }
        Vec3 eye = position().add(0, SOURCE, 0);
        for (LivingEntity e : targets(max)) {
            double d = Math.hypot(e.getX() - getX(), e.getZ() - getZ());
            if (d > r1 || met.contains(e.getUUID())) continue;
            met.add(e.getUUID());
            if (d < r0 - 1.2) continue; // entrou por dentro da onda que já passou
            if (sl.clip(new ClipContext(eye, e.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.BLOCK) {
                if (e instanceof ServerPlayer sp) sp.playNotifySound(OhmSounds.PULSE_MUFFLED.get(), SoundSource.HOSTILE, 1.0f, 1.0f);
                continue;
            }
            area(e, a, way(a).push);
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
        if (only == 0 && next != NONE && prey != null && late() && fits(next, distanceTo(prey)) && hasLineOfSight(prey)) { start(next); return; }
        signs = sign(attack) == Blow.Sign.COMMON ? 0 : signs + 1;
        if (signs < 2) return;
        signs = 0;
        pause = REST;
    }

    @Override public void knockback(double s, double x, double z) { }

    @Override
    public AABB getBoundingBoxForCulling() {
        double[] f = figure();
        return AABB.ofSize(position().add(0, f[1] / 2, 0), f[0] + 2, f[1] + 1, f[0] + 2);
    }
}
