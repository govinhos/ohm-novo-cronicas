package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.compat.EpicFightServer;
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
    private static final int PLAY = 1, BACK = 9;

    private record Move(int start, Arms.Profile arm, Loadout.Loan loan) {}
    /** Quem já desviou um golpe com o apoio em curso: vale um por apoio. */
    private static final java.util.Set<UUID> turned = new java.util.HashSet<>();

    private static final Map<UUID, Integer> openUntil = new HashMap<>();
    private static final Map<UUID, Move> moves = new HashMap<>();
    /** 0.10.30: quem abriu a janela de agora. O apoio vai para essa criatura, não para a última aparada. Vale a defesa mais recente. */
    private record Origin(UUID foe, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim) {}
    private static final Map<UUID, Origin> origins = new HashMap<>();

    /** A criatura desta abertura, se ainda está de pé, neste mundo e à vista. */
    private static LivingEntity origin(ServerPlayer sp) {
        Origin o = origins.get(sp.getUUID());
        return o != null && o.dim == sp.level().dimension() && sp.serverLevel().getEntity(o.foe) instanceof LivingEntity e && e.isAlive() && e.distanceTo(sp) < 24 && sp.hasLineOfSight(e) ? e : null;
    }

    private Support() {}

    public static boolean active(ServerPlayer sp) { return moves.containsKey(sp.getUUID()); }

    /** Vigor do apoio com esta arma da reserva; sem perfil, o da espada (a HUD pergunta antes de haver janela). */
    public static float cost(net.minecraft.world.item.ItemStack spare) {
        Arms.Profile p = Arms.of(spare);
        return (p == null ? Arms.SWORD : p).costs().aid();
    }

    /** Arma da campanha na mão e outra na reserva: sem as duas não há apoio (nem lição dele). */
    public static boolean ready(ServerPlayer sp) {
        int slot = Loadout.reserveSlot(sp.getInventory());
        return Arms.of(sp.getMainHandItem()) != null && slot >= 0 && Arms.of(sp.getInventory().items.get(slot)) != null;
    }

    public static void open(ServerPlayer sp) { open(sp, null); }

    /**
     * Aparo ou esquiva perfeita: abre a janela. Na primeira vez, com o inimigo já exposto, o encontro para e o cartão
     * explica (0.9.1); a janela inteira só começa quando o jogador confirma e solta a tecla ({@link #grant}).
     */
    public static void open(ServerPlayer sp, LivingEntity foe) {
        if (!Field.allowed(sp) || active(sp) || !ready(sp) || Avesso.barred(sp)) return; // 0.10.7: o Inventário de Ausências entregou o apoio
        if (foe == null) origins.remove(sp.getUUID()); // antes da lição: a janela que ela devolve continua sendo desta criatura
        else origins.put(sp.getUUID(), new Origin(foe.getUUID(), foe.level().dimension()));
        if (foe != null && foe.isAlive() && Lesson.begin(sp, foe, Lesson.Topic.APOIO)) return;
        grant(sp);
    }

    /** Janela aberta agora, sem golpe em curso. */
    public static boolean waiting(ServerPlayer sp) {
        Integer until = openUntil.get(sp.getUUID());
        return until != null && sp.server.getTickCount() <= until + 2;
    }

    /** Fecha a abertura (fim do exercício, conversa, reserva perdida). */
    public static void close(ServerPlayer sp) {
        if (openUntil.remove(sp.getUUID()) != null) PacketDistributor.sendToPlayer(sp, new Payloads.Cine("apoio:0"));
    }

    /** Encerra tudo agora: a abertura fecha e a arma da reserva volta ao lugar. */
    public static void cancel(ServerPlayer sp) {
        close(sp);
        end(sp);
        Spells.cancel(sp);
        Gestures.cancel(sp); // 0.10.0: e o que uma técnica deixou no chão some junto
        Bow.cancel(sp);
        Manifest.drop(sp);
    }

    static void grant(ServerPlayer sp) {
        if (!sp.isAlive() || active(sp) || !ready(sp)) return;
        com.ohm.yard.Yard.opened(sp);
        openUntil.put(sp.getUUID(), sp.server.getTickCount() + com.ohm.progress.Arts.supportWindow(sp));
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine("apoio:" + com.ohm.progress.Arts.supportWindow(sp)));
    }

    /** Tecla F. Fora da janela não faz nada (e nunca troca a arma de mão). */
    public static void use(ServerPlayer sp) {
        Integer until = openUntil.get(sp.getUUID());
        if (!Field.allowed(sp) || until == null || sp.server.getTickCount() > until + 2 || !sp.isAlive() || Arms.scripted(sp) || com.ohm.campaign.Talk.busy(sp)) return;
        int slot = Loadout.reserveSlot(sp.getInventory());
        Arms.Profile arm = slot < 0 ? null : Arms.of(sp.getInventory().items.get(slot));
        if (arm == null || Arms.of(sp.getMainHandItem()) == null) { close(sp); return; }
        float v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < arm.costs().aid()) { Journey.say(sp, 1, "", "ohm.dica.apoio.vigor"); return; } // a abertura continua valendo
        if (Spells.wields(arm) && !Spells.charge(sp, arm, Spells.AID, Spells.BODY_AID)) { Spells.lack(sp, arm); return; } // 0.10.3: apoio mágico gasta só Energia
        openUntil.remove(sp.getUUID());
        Clash.lunge(sp, arm, origin(sp));
        Clash.decided(sp);
        if (arm.costs().aid() > 0) Vigor.spend(sp, arm.costs().aid());
        moves.put(sp.getUUID(), new Move(sp.server.getTickCount(), arm, Loadout.lend(sp, slot)));
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine("apoio:0"));
        sp.level().playSound(null, sp.blockPosition(), net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.PLAYERS, 0.8f, 1.5f);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!openUntil.isEmpty() && event.getEntity() instanceof ServerPlayer o && openUntil.containsKey(o.getUUID())) {
            if (!waiting(o)) openUntil.remove(o.getUUID());
            else if (!active(o) && (!ready(o) || !o.isAlive() || com.ohm.campaign.Talk.busy(o))) close(o);
        }
        if (moves.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp)) return;
        Move m = moves.get(sp.getUUID());
        if (m == null) return;
        int t = sp.server.getTickCount() - m.start;
        if (t >= m.arm.aid().hit() + BACK || !sp.isAlive() || com.ohm.campaign.Talk.busy(sp) || !m.arm.is(sp.getMainHandItem())) { end(sp); return; }
        if (t == PLAY) {
            WeaponFx.swing(sp, m.arm, 2, 0);
            WeaponFx.send(sp.serverLevel(), sp.position(), WeaponFx.STEP, m.arm, 0, sp.getId(), Vec3.directionFromRotation(0, sp.getYRot()).scale(Bow.wields(m.arm) ? -1 : 1));
        }
        if (t == PLAY) EpicFightServer.playAnimation(sp, 0.0f, m.arm.aid().animations().toArray(String[]::new)); // um tick depois: o Epic Fight já leu a arma nova
        if (t == m.arm.aid().hit()) strike(sp, m.arm);
    }

    /** Apoio que desvia (Arms.Trick.DEFLECT): um golpe comum, de frente, até o contato. Chamado por {@link Strikes#resolve}. */
    static boolean deflects(ServerPlayer sp, LivingEntity attacker) {
        Move m = moves.get(sp.getUUID());
        if (m == null || m.arm.aid().trick() != Arms.Trick.DEFLECT || sp.server.getTickCount() - m.start > m.arm.aid().hit() || !Strikes.facing(sp, attacker)) return false;
        return turned.add(sp.getUUID());
    }

    private static void end(ServerPlayer sp) {
        turned.remove(sp.getUUID());
        origins.remove(sp.getUUID());
        Move m = moves.remove(sp.getUUID());
        if (m != null) Loadout.giveBack(sp, m.loan);
    }

    private static void strike(ServerPlayer sp, Arms.Profile arm) {
        if (Spells.wields(arm)) { Spells.support(sp, arm); return; }
        if (Bow.wields(arm)) { Bow.support(sp, arm); return; }
        ServerLevel lvl = sp.serverLevel();
        Arms.Aid aid = arm.aid();
        LivingEntity own = origin(sp);
        Vec3 look = sp.getLookAngle().multiply(1, 0, 1).normalize();
        lvl.playSound(null, sp.blockPosition(), OhmSounds.swing(arm.preset()), SoundSource.PLAYERS, 0.9f, 1.1f);
        for (LivingEntity e : lvl.getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(aid.reach() + 1), e -> e != sp && e.isAlive() && !(e instanceof Survivor))) {
            Vec3 to = e.position().subtract(sp.position()).multiply(1, 0, 1);
            double gap = to.length() - e.getBbWidth() / 2;
            if (gap > aid.reach() || Math.abs(e.getY() - sp.getY()) > 2.5) continue;
            if (gap > 0.6 && e != own && to.normalize().dot(look) < aid.cone()) continue; // quem abriu a janela é atingido mesmo fora do cone, dentro do alcance
            if (!sp.hasLineOfSight(e)) continue;
            Vec3 at = e.getBoundingBox().getCenter();
            lvl.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 10, 0.3, 0.3, 0.3, 0.2);
            lvl.playSound(null, e.blockPosition(), OhmSounds.impact(arm.preset()), SoundSource.PLAYERS, 0.9f, 1f);
            if (Technique.art(sp, e, aid.damage())) {
                e.knockback(aid.push(), -look.x, -look.z);
                com.ohm.campaign.Guild.supported(sp);
                com.ohm.yard.Yard.supported(sp);
                com.ohm.progress.Arts.supported(sp, arm.family(), e);
            }
            if (e instanceof Poised r) {
                if (aid.trick() == Arms.Trick.INTERRUPT) r.interrupt();
                r.addPosture(aid.posture());
            }
            if (aid.trick() == Arms.Trick.HOLD) e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 30, 2, false, false));
        }
    }

    /** Sair no meio do golpe devolve a arma antes de o inventário ser salvo. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) end(sp);
        openUntil.remove(event.getEntity().getUUID());
        origins.remove(event.getEntity().getUUID());
    }
}
