package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.campaign.Layout;
import com.ohm.compat.EpicFightServer;
import com.ohm.entity.Rastejante;
import com.ohm.entity.Survivor;
import com.ohm.equip.Loadout;
import com.ohm.net.Payloads;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 0.8.0 (doc 018 §5): golpe de apoio com a arma da reserva. Só existe dentro da abertura que um aparo ou uma esquiva
 * perfeita deixou (1,2 s); cada abertura vale um golpe e o próprio apoio não abre outra. A reserva vem à mão, golpeia
 * uma vez e a arma principal volta. O servidor abre, cobra, fere e devolve.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Support {
    public static final int WINDOW = 24;
    public static final float COST = 15;
    private static final int PLAY = 1, HIT = 6, BACK = 15;

    private record Move(int start, Arms.Profile arm, Loadout.Loan loan) {}

    private static final Map<UUID, Integer> openUntil = new HashMap<>();
    private static final Map<UUID, Move> moves = new HashMap<>();

    private Support() {}

    static boolean active(ServerPlayer sp) { return moves.containsKey(sp.getUUID()); }

    /** Aparo ou esquiva perfeita: abre a janela, se houver arma da campanha na mão e outra na reserva. */
    public static void open(ServerPlayer sp) {
        if (sp.level().dimension() != Layout.ELDHOLLOW || active(sp) || Arms.of(sp.getMainHandItem()) == null) return;
        int slot = Loadout.reserveSlot(sp.getInventory());
        if (slot < 0 || Arms.of(sp.getInventory().items.get(slot)) == null) return;
        openUntil.put(sp.getUUID(), sp.server.getTickCount() + com.ohm.progress.Arts.supportWindow(sp));
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine("apoio:" + com.ohm.progress.Arts.supportWindow(sp)));
    }

    /** Tecla F. Fora da janela não faz nada (e nunca troca a arma de mão). */
    public static void use(ServerPlayer sp) {
        Integer until = openUntil.get(sp.getUUID());
        if (until == null || sp.server.getTickCount() > until + 2 || !sp.isAlive() || Arms.scripted(sp) || com.ohm.campaign.Talk.busy(sp)) return;
        int slot = Loadout.reserveSlot(sp.getInventory());
        Arms.Profile arm = slot < 0 ? null : Arms.of(sp.getInventory().items.get(slot));
        if (arm == null) return;
        float v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < COST) { Journey.say(sp, 1, "", "ohm.dica.sem_vigor"); return; } // a abertura continua valendo
        openUntil.remove(sp.getUUID());
        Vigor.spend(sp, COST);
        moves.put(sp.getUUID(), new Move(sp.server.getTickCount(), arm, Loadout.lend(sp, slot)));
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine("apoio:0"));
        sp.level().playSound(null, sp.blockPosition(), net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.PLAYERS, 0.8f, 1.5f);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (moves.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp)) return;
        Move m = moves.get(sp.getUUID());
        if (m == null) return;
        int t = sp.server.getTickCount() - m.start;
        if (t >= BACK || !sp.isAlive() || com.ohm.campaign.Talk.busy(sp) || !m.arm.is(sp.getMainHandItem())) { end(sp); return; }
        if (t == PLAY) EpicFightServer.playAnimation(sp, 0.0f, m.arm.animations()); // um tick depois: o Epic Fight já leu a arma nova
        if (t == HIT) strike(sp, m.arm);
    }

    private static void end(ServerPlayer sp) {
        Move m = moves.remove(sp.getUUID());
        if (m != null) Loadout.giveBack(sp, m.loan);
    }

    private static void strike(ServerPlayer sp, Arms.Profile arm) {
        ServerLevel lvl = sp.serverLevel();
        Vec3 look = sp.getLookAngle().multiply(1, 0, 1).normalize(), eye = sp.getEyePosition();
        lvl.playSound(null, sp.blockPosition(), OhmSounds.CLAW_WHOOSH.get(), SoundSource.PLAYERS, 0.9f, 1.3f);
        for (LivingEntity e : lvl.getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(arm.reach() + 1), e -> e != sp && e.isAlive() && !(e instanceof Survivor))) {
            Vec3 to = e.position().subtract(sp.position()).multiply(1, 0, 1);
            double gap = to.length() - e.getBbWidth() / 2;
            if (gap > arm.reach() || Math.abs(e.getY() - sp.getY()) > 2.5) continue;
            if (gap > 0.6 && to.normalize().dot(look) < arm.cone()) continue;
            if (!sp.hasLineOfSight(e)) continue;
            Vec3 at = e.getBoundingBox().getCenter();
            lvl.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 10, 0.3, 0.3, 0.3, 0.2);
            if (Technique.art(sp, e, arm.damage())) {
                e.knockback(arm.push(), -look.x, -look.z);
                com.ohm.campaign.Guild.supported(sp);
                com.ohm.progress.Arts.supported(sp, arm.family(), e);
            }
            if (e instanceof Rastejante r) r.addPosture(arm.posture());
        }
    }

    /** Sair no meio do golpe devolve a arma antes de o inventário ser salvo. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) end(sp);
        openUntil.remove(event.getEntity().getUUID());
    }
}
