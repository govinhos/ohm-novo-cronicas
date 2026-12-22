package com.ohm.mount;

import com.ohm.campaign.Region;
import com.ohm.progress.Node;
import com.ohm.progress.Progress;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Bruma, a égua baia (0.9.0, doc 019 §Montaria). O corpo no mundo é passageiro: o vínculo mora em {@link Mounts}, no
 * personagem, então sumir, cair ou trocar de região nunca perde nem duplica a montaria.
 *
 * <p>Ela não morre. Quando o perigo fica grave, recua, derruba o cavaleiro em pé e foge; volta depois.</p>
 */
public class Bruma extends AbstractHorse {
    private static final EntityDataAccessor<Float> BREATH = SynchedEntityData.defineId(Bruma.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> SADDLE = SynchedEntityData.defineId(Bruma.class, EntityDataSerializers.INT);
    /** 0 parada, 1 vindo ao chamado, 2 indo embora, 3 fugindo. */
    private static final EntityDataAccessor<Integer> MOOD = SynchedEntityData.defineId(Bruma.class, EntityDataSerializers.INT);
    public static final int STILL = 0, COMING = 1, LEAVING = 2, FLEEING = 3, MOUNT_TICKS = 8;
    /** Passo, trote e galope em blocos por tick (o galope exige fôlego e terreno já carregado à frente). */
    private static final float TROT = 0.20f, GALLOP = 0.36f, CITY = 0.13f;

    private int moodTime, rideAge = MOUNT_TICKS;
    private boolean ridden, winded;

    public Bruma(EntityType<? extends Bruma> type, Level level) {
        super(type, level);
        setTamed(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractHorse.createBaseHorseAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.225)
                .add(Attributes.JUMP_STRENGTH, 0.62).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(BREATH, 1f);
        b.define(SADDLE, 0);
        b.define(MOOD, STILL);
    }

    @Override protected void registerGoals() { goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8f)); }
    @Override protected void randomizeAttributes(net.minecraft.util.RandomSource r) { }
    @Override public boolean isSaddled() { return true; }
    @Override public boolean isSaddleable() { return false; }
    @Override public boolean isFood(net.minecraft.world.item.ItemStack s) { return false; }
    @Override public boolean canEatGrass() { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public boolean canSprint() { return true; }
    /** Montado, a tecla do inventário pede o baú do cavalo; aqui ela abre a ficha, como a pé. */
    @Override public void openCustomInventoryScreen(Player p) {
        if (p instanceof ServerPlayer sp) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, new com.ohm.net.Payloads.State("ficha", new net.minecraft.nbt.CompoundTag()));
    }
    @Override protected void dropEquipment() { }
    @Override protected boolean shouldDropLoot() { return false; }
    @Override public boolean causeFallDamage(float d, float m, DamageSource s) { return false; }

    public float breath() { return entityData.get(BREATH); }
    public int saddle() { return entityData.get(SADDLE); }
    public void saddle(int s) { entityData.set(SADDLE, Mth.clamp(s, 0, 2)); }
    public int mood() { return entityData.get(MOOD); }

    void mood(int m) {
        entityData.set(MOOD, m);
        moodTime = 0;
        getNavigation().stop();
    }

    // ------------------------------------------------------------------ cavalgar
    @Override
    public InteractionResult mobInteract(Player p, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (p instanceof ServerPlayer sp && !isVehicle() && mood() < LEAVING) {
            if (!sp.getUUID().equals(getOwnerUUID())) { if (getOwnerUUID() != null) Mounts.tell(sp, "outra"); }
            else if (Mounts.refusal(sp) == null) { mood(STILL); doPlayerRide(sp); }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    private boolean gallops(Player p) {
        return p.isSprinting() && p.zza > 0 && !winded && Region.of(getX(), getZ()).rideable() && groundAhead(p);
    }

    /** O galope espera o chão existir: com o terreno ainda chegando, ela segue no trote. */
    private boolean groundAhead(Player p) {
        Vec3 f = Vec3.directionFromRotation(0, p.getYRot());
        return level().hasChunk(Mth.floor(getX() + f.x * 40) >> 4, Mth.floor(getZ() + f.z * 40) >> 4);
    }

    @Override
    protected float getRiddenSpeed(Player p) {
        if (!Region.of(getX(), getZ()).rideable()) return CITY;
        return gallops(p) ? GALLOP : TROT;
    }

    @Override
    protected void tickRidden(Player p, Vec3 in) {
        super.tickRidden(p, in);
        // Fôlego nos dois lados: quem controla é o cliente, e o valor do servidor corrige o dele.
        float b = breath();
        boolean run = gallops(p) && (!level().isClientSide || getDeltaMovement().horizontalDistanceSqr() > 0.01); // no servidor a velocidade de quem é guiado pelo cliente é sempre zero
        float use = 1f / 240; // 12 s de galope
        if (p instanceof ServerPlayer sp && Progress.has(sp, Node.EXPEDICAO_1)) use *= 0.8f;
        b = Mth.clamp(b + (run ? -use : 1f / 160), 0, 1);
        if (b <= 0) winded = true;
        if (b > 0.35f) winded = false;
        if (!level().isClientSide) entityData.set(BREATH, b);
    }

    /** Subir leva 8 ticks: o cavaleiro sai do estribo esquerdo e passa a perna, em vez de surgir na sela. */
    @Override
    protected void positionRider(Entity e, MoveFunction f) {
        super.positionRider(e, f);
        if (rideAge >= MOUNT_TICKS) return;
        float k = 1 - rideAge / (float) MOUNT_TICKS;
        k *= k;
        double a = Math.toRadians(yBodyRot);
        f.accept(e, e.getX() + Math.cos(a) * 0.95 * k, e.getY() - 1.05 * k, e.getZ() + Math.sin(a) * 0.95 * k);
    }

    // ------------------------------------------------------------------ vida
    @Override
    public void tick() {
        super.tick();
        if (isVehicle() && !ridden) rideAge = 0;
        ridden = isVehicle();
        if (rideAge < MOUNT_TICKS) rideAge++;
        if (level().isClientSide) return;
        if (!isVehicle()) entityData.set(BREATH, Math.min(1, breath() + 1f / 100));
        moodTime++;
        ServerPlayer o = getOwnerUUID() == null || level().getServer() == null ? null : level().getServer().getPlayerList().getPlayer(getOwnerUUID());
        if (getOwnerUUID() == null) return; // figurante de cena
        if (o == null || o.level() != level()) { discard(); return; }
        switch (mood()) {
            case COMING -> {
                if (distanceTo(o) < 4.2 || moodTime > 200) { mood(STILL); getLookControl().setLookAt(o); }
                else if (moodTime % 8 == 1) getNavigation().moveTo(o, 1.75);
                else if (moodTime > 80 && getNavigation().isDone()) mood(STILL); // cerca, água: espera onde deu para chegar
            }
            case LEAVING, FLEEING -> {
                if (moodTime == 1) {
                    Vec3 away = position().subtract(o.position()).multiply(1, 0, 1).normalize().scale(18).add(position());
                    getNavigation().moveTo(away.x, getY(), away.z, mood() == FLEEING ? 2.1 : 1.6);
                }
                if (moodTime > (mood() == FLEEING ? 50 : 60) || distanceTo(o) > 22) discard();
            }
            default -> { if (!isVehicle() && distanceTo(o) > 48) discard(); } // ficou para trás: o chamado a traz de novo
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide || mood() == FLEEING || getOwnerUUID() == null || src.getEntity() instanceof Player) return false;
        if (getHealth() - amount > 12) return super.hurt(src, amount);
        flee();
        return false;
    }

    /** Perigo grave: empina, desmonta com segurança e some da luta. */
    void flee() {
        playSound(SoundEvents.HORSE_ANGRY, 1f, 1f);
        ejectPassengers();
        mood(FLEEING);
        setHealth(getMaxHealth());
        if (level().getServer().getPlayerList().getPlayer(getOwnerUUID()) instanceof ServerPlayer sp) Mounts.fled(sp);
    }
}
