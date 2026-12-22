package com.ohm.entity;

import com.ohm.campaign.Journey;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Sobrevivente da caravana (NPC). Fala contextual conforme o progresso do jogador,
 * decidida no servidor ({@link Journey#talk}). Não luta, não morre, não anda.
 * Nomes e falas são PROPOSTA: o cânone não nomeia os passageiros.
 */
public class Survivor extends PathfinderMob {
    public enum Role {
        TESSA("tessa"), HALE("hale"), HALE_RIDE("hale"), TESS("tess"), FERIDO("ferido"), SERAH("serah"), GARRICK("garrick");

        public final String id;

        Role(String id) {
            this.id = id;
        }
    }

    private static final EntityDataAccessor<Byte> ROLE = SynchedEntityData.defineId(Survivor.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> SITTING = SynchedEntityData.defineId(Survivor.class, EntityDataSerializers.BOOLEAN);
    /** Figurante de cena (0.9.1): o cliente não põe sinal de missão nele. */
    private static final EntityDataAccessor<Boolean> BRIEF = SynchedEntityData.defineId(Survivor.class, EntityDataSerializers.BOOLEAN);

    public Survivor(EntityType<? extends Survivor> type, Level level) {
        super(type, level);
        setInvulnerable(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(ROLE, (byte) 0);
        b.define(SITTING, false);
        b.define(BRIEF, false);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8f, 1f));
    }

    public void setup(Role role, boolean sitting) {
        entityData.set(ROLE, (byte) role.ordinal());
        entityData.set(SITTING, sitting);
        setNoGravity(sitting);
    }

    public Role role() {
        return Role.values()[Math.floorMod(entityData.get(ROLE), Role.values().length)];
    }

    public void brief(boolean on) { entityData.set(BRIEF, on); }
    public boolean brief() { return entityData.get(BRIEF); }

    public boolean sitting() {
        return entityData.get(SITTING);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer sp) {
            Journey.talk(sp, this);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(net.minecraft.world.entity.Entity e) {
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("ohm_role", entityData.get(ROLE));
        tag.putBoolean("ohm_sitting", sitting());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(ROLE, tag.getByte("ohm_role"));
        entityData.set(SITTING, tag.getBoolean("ohm_sitting"));
    }
}
