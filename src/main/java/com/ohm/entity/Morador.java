package com.ohm.entity;

import com.ohm.campaign.Journey;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Morador de Havenfall: gente que dá vida à cidade (doc 28: rua comercial, praça, forja, templo).
 * A aparência vem de uma semente (mesmo sistema de pele e povos do viajante), então cada
 * morador é diferente sem guardar texturas. Ofícios: passante, guarda, mercador, ferreiro,
 * sacerdote, criança. Não luta e não morre; passantes andam só perto de casa.
 * PROPOSTA: nenhum destes moradores é personagem nomeado do cânone.
 */
public class Morador extends PathfinderMob {
    public enum Job { PASSANTE, GUARDA, MERCADOR, FERREIRO, SACERDOTE, CRIANCA }

    private static final EntityDataAccessor<Integer> SEED = SynchedEntityData.defineId(Morador.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> JOB = SynchedEntityData.defineId(Morador.class, EntityDataSerializers.BYTE);
    private int talkCooldown;
    /** 0.9.0: lugar e raio do dia (a rotina troca a restrição, este não muda). */
    private BlockPos day;
    private int dayRadius;

    public BlockPos dayHome() {
        if (day == null && hasRestriction()) { day = getRestrictCenter(); dayRadius = (int) getRestrictRadius(); }
        return day;
    }
    public int dayRadius() { return dayRadius; }

    public Morador(EntityType<? extends Morador> type, Level level) {
        super(type, level);
        setInvulnerable(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.22);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(SEED, 0);
        b.define(JOB, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8) {
            @Override
            public boolean canUse() {
                return job() == Job.PASSANTE || job() == Job.CRIANCA ? super.canUse() : false;
            }
        });
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6f, 0.4f));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Morador.class, 5f, 0.2f));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    public void setup(Job job, int seed, BlockPos home, int radius) {
        entityData.set(JOB, (byte) job.ordinal());
        entityData.set(SEED, seed);
        restrictTo(home, radius);
    }

    public Job job() {
        return Job.values()[Math.floorMod(entityData.get(JOB), Job.values().length)];
    }

    public int seed() {
        return entityData.get(SEED);
    }

    @Override
    public void tick() {
        super.tick();
        if (talkCooldown > 0) talkCooldown--;
        if (level() instanceof net.minecraft.server.level.ServerLevel sl && (tickCount + getId()) % 100 == 0) com.ohm.campaign.City.routine(this, sl);
        // Crianças correm um pouco mais rápido.
        if (!level().isClientSide && tickCount == 1 && job() == Job.CRIANCA) {
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.3);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (player instanceof ServerPlayer sp) talkFrom(sp);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** 0.7.1: abre a fala curta; usado pelo clique vanilla e pelo pedido de conversa com identificador. */
    public boolean talkFrom(ServerPlayer sp) {
        if (!com.ohm.campaign.Talk.begin(sp, this, null)) return false;
        String j = job().name().toLowerCase();
        int n = Math.floorMod(seed() + com.ohm.campaign.Talk.variant(sp, 3), 3);
        Journey.say(sp, 0, "ohm.morador." + j, "ohm.fala.morador." + j + "." + n);
        getLookControl().setLookAt(sp);
        getNavigation().stop();
        talkCooldown = 40;
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ohm_seed", seed());
        tag.putByte("ohm_job", entityData.get(JOB));
        if (dayHome() != null) {
            tag.putLong("ohm_dia", day.asLong());
            tag.putInt("ohm_dia_raio", dayRadius);
        }
        if (hasRestriction()) {
            tag.putLong("ohm_home", getRestrictCenter().asLong());
            tag.putInt("ohm_radius", (int) getRestrictRadius());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(SEED, tag.getInt("ohm_seed"));
        entityData.set(JOB, tag.getByte("ohm_job"));
        if (tag.contains("ohm_dia")) { day = BlockPos.of(tag.getLong("ohm_dia")); dayRadius = tag.getInt("ohm_dia_raio"); }
        if (tag.contains("ohm_home")) restrictTo(BlockPos.of(tag.getLong("ohm_home")), tag.getInt("ohm_radius"));
    }
}
