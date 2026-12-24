package com.ohm.entity;

import com.ohm.combat.Cue;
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
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * O Último Badalo (orientação 021): guardião do turno de Bellmoor, com treze blocos de altura. Dá para andar entre as
 * pernas dele. De pé, o bronze segura mais da metade do dano: a luta se vence pela postura (aparar a corda, girar a manivela
 * do campanário), que o faz ajoelhar. Ajoelhado, cada pancada gira a trava do pé; duas travas fechadas o calam.
 * A vida nunca o derruba sozinha: no fim dela ele ajoelha e espera pelas travas.
 *
 * <p>O dobre tem cadência: a onda larga poupa quem está sob o sino, e logo depois o badalo cai bem ali.</p>
 */
public class Badalo extends Colosso {
    public static final int WEIGHT = 1, ROPE = 2, TOLL = 3, SNAPPED = 4, DROP = 5;
    /** Pancadas que fecham uma trava, espera entre duas e tempo ajoelhado. */
    public static final int TURNS = 6;
    private static final int GAP = 8, KNEEL = 134;
    private static final float S = 2.2f;
    private static final Way[] WAYS = {null, new Way(3.5, 12, 75, 9, 1.5, 1).hollow(4.2).swept(1), new Way(0, 6, 60, 2, 0.8, 1), new Way(0, 15, 0, 6, 1.0, 1).hollow(5.2),
            new Way(4, 12, 1.1, 8, 1.4, 2), new Way(0, 4.4, 0, 6, 1.2, 1)};
    private static final EntityDataAccessor<Integer> LOCKS = SynchedEntityData.defineId(Badalo.class, EntityDataSerializers.INT);
    private int tolls, lastTurn;
    private boolean silenced;

    public Badalo(EntityType<? extends Badalo> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 220).add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.STEP_HEIGHT, 1.6);
    }

    @Override public Species species() { return Creatures.of(Creatures.BELL); }
    @Override protected Way way(int a) { return WAYS[a]; }
    @Override protected float turnRate() { return 5; }
    @Override public float size() { return S; }
    @Override protected float riposte(int a) { return 62; }
    @Override protected void beginning() { tolls = 0; }

    /** Fora, dentro; e, na segunda metade, fora e dentro outra vez, com a corda no fim. */
    @Override
    protected int follow(int a) {
        if (a == TOLL) { tolls++; return DROP; }
        if (a != DROP || tolls == 0 || !late()) return NONE;
        return tolls < 2 ? TOLL : SNAPPED;
    }

    // ------------------------------------------------------------------ travas
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(LOCKS, 0);
    }

    /** Voltas já dadas, de 0 a duas vezes {@link #TURNS}. */
    public int turnsDone() { return entityData.get(LOCKS); }
    private boolean spentLife() { return getHealth() <= 1; }
    @Override public int breakTicks() { return spentLife() ? 1 << 20 : KNEEL; }
    @Override protected boolean late() { return super.late() || turnsDone() >= TURNS; }

    @Override
    protected float taken(double front) {
        if (silenced) return 1;
        if (state() == BROKEN) return 1.2f;
        if (exposed()) return 1;
        playSound(SoundEvents.SHIELD_BLOCK, 1.2f, 0.5f);
        teach(0, "ohm.luta.badalo.bronze");
        return 0.45f;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || silenced || isDeadOrDying()) return super.hurt(source, amount);
        if (com.ohm.combat.Manifest.caught(this, source, amount)) return false; // 0.10.8: o golpe parou no ar
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) { silenced = true; return super.hurt(source, amount); }
        if (state() == BROKEN && source.getEntity() instanceof ServerPlayer && tickCount - lastTurn >= GAP) {
            lastTurn = tickCount;
            if (turn()) { // a segunda trava fechou
                silenced = true;
                invulnerableTime = 0;
                return super.hurt(source, getMaxHealth() * 4);
            }
        }
        boolean ok = super.hurt(source, amount);
        if (ok && spentLife() && state() != BROKEN) addPosture(maxPosture());
        return ok;
    }

    /** A vida para em 1 até as travas fecharem. */
    @Override
    public void setHealth(float h) { super.setHealth(silenced || level().isClientSide ? h : Math.max(1, h)); }

    /** Uma volta na trava. Verdadeiro quando não falta nenhuma. */
    private boolean turn() {
        int n = turnsDone() + 1;
        entityData.set(LOCKS, n);
        playSound(SoundEvents.CHAIN_PLACE, 2f, 0.6f + (n - 1) % TURNS * 0.12f);
        if (n % TURNS != 0) return false;
        playSound(SoundEvents.ANVIL_LAND, 2f, 0.7f);
        if (n >= TURNS * 2) return true;
        tell("ohm.luta.badalo.trava");
        if (!spentLife()) skipTo(KNEEL - 10); // levanta assim que a primeira fecha
        return false;
    }

    /** A manivela do campanário puxou a corda. */
    public void haul() {
        if (exposed() || !roused()) return;
        playSound(SoundEvents.CHAIN_BREAK, 2.5f, 0.7f);
        addPosture(64);
        interrupt();
    }

    @Override
    protected void enter(int state, int attack) {
        super.enter(state, attack);
        if (state == BROKEN) teach(1, "ohm.luta.badalo.ajoelha");
    }

    /** Ajoelhado, a trava da vez solta faísca. */
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (state() != BROKEN || tickCount % 5 != 0 || !(level() instanceof ServerLevel sl)) return;
        int side = turnsDone() < TURNS ? 1 : -1;
        Vec3 f = Cue.dir(getYRot()), at = position().add(f.scale(1.0)).add(-f.z * 1.85 * side, 0.9, f.x * 1.85 * side);
        sl.sendParticles(ParticleTypes.WAX_ON, at.x, at.y, at.z, 5, 0.25, 0.3, 0.25, 0.4);
    }

    @Override public double[] figure() { return new double[] {5.8 * S, 6.1 * S}; }
    @Override public double[] jaw() { return new double[] {1.3 * S, 2.0 * S, 1.1}; }
    @Override public double[] back() { return new double[] {5.0 * S, 1.5 * S}; }
    @Override protected ParticleOptions debris() { return ParticleTypes.ELECTRIC_SPARK; }
    @Override protected SoundEvent warning(int a) { return a == TOLL || a == DROP ? SoundEvents.BELL_RESONATE : SoundEvents.CHAIN_PLACE; }
    @Override protected SoundEvent impact(int a) { return a == TOLL || a == DROP ? SoundEvents.BELL_BLOCK : a == ROPE ? OhmSounds.CLAW_WHOOSH.get() : OhmSounds.PILLAR_HIT.get(); }
    @Override protected void turned() { playSound(SoundEvents.CHAIN_BREAK, 2.5f, 0.6f); }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.COPPER_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.BELL_BLOCK; }
    @Override protected void playStepSound(BlockPos pos, BlockState st) { playSound(SoundEvents.IRON_GOLEM_STEP, 1.2f, 0.6f); }
}
