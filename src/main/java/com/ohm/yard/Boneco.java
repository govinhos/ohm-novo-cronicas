package com.ohm.yard;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Boneco do pátio (0.9.0): recebe o mesmo dano que um inimigo com a armadura escolhida, e nunca cai. */
public class Boneco extends PathfinderMob implements com.ohm.creature.Rank.Bearer {
    /** 0 pano, 1 couro, 2 ferro. */
    private static final EntityDataAccessor<Integer> PLATE = SynchedEntityData.defineId(Boneco.class, EntityDataSerializers.INT);
    public static final int[] ARMOR = {0, 10, 20};

    public Boneco(EntityType<? extends Boneco> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 200).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.ARMOR, 0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(PLATE, 0);
    }

    public int plate() { return entityData.get(PLATE); }

    public void plate(int p) {
        int k = Math.floorMod(p, ARMOR.length);
        entityData.set(PLATE, k);
        getAttribute(Attributes.ARMOR).setBaseValue(ARMOR[k]);
    }

    @Override protected void registerGoals() { }
    @Override public boolean isPushable() { return false; }
    @Override public void knockback(double s, double x, double z) { }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return plate() == 2 ? SoundEvents.ARMOR_EQUIP_IRON.value() : SoundEvents.WOOL_HIT; }

    /** O do trilho não sai dele; o parado serve para treinar o combate aéreo. */
    @Override public com.ohm.creature.Rank rank() { return rail > 0 ? com.ohm.creature.Rank.NONE : com.ohm.creature.Rank.COMMON; }

    private double rail;
    private Vec3 home;

    /** Alvo móvel (0.10.4): vai e volta por {@code half} blocos para cada lado, de través para quem entra na sala. */
    void slide(double half) { rail = half; home = position(); }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && rail > 0) { // seno: freia nas pontas, sem salto; não empurra ninguém
            double z = home.z + rail * Math.sin(tickCount * 0.045);
            moveTo(home.x, getY(), z, getYRot(), 0);
        }
        if (!level().isClientSide && tickCount % 20 == 0) setHealth(getMaxHealth());
    }

    @Override
    public void die(DamageSource s) {
        setHealth(getMaxHealth());
    }

}
