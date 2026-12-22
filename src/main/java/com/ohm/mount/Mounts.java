package com.ohm.mount;

import com.ohm.OhmMod;
import com.ohm.campaign.Guild;
import com.ohm.campaign.Journey;
import com.ohm.campaign.JourneyData;
import com.ohm.campaign.Layout;
import com.ohm.campaign.Region;
import com.ohm.campaign.Rest;
import com.ohm.campaign.Talk;
import com.ohm.entity.Seat;
import com.ohm.progress.Node;
import com.ohm.progress.Progress;
import com.ohm.registry.OhmEntities;
import com.ohm.yard.Yard;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Vínculo com a montaria (0.9.0, doc 019 §Montaria). Registro no personagem ({@code guilda.montaria}): espécie, nome,
 * sela e hora de volta. No mundo há no máximo um corpo por jogador, criado no chamado e nunca salvo.
 *
 * <p>Montarias futuras entram como outra {@code especie} neste registro, com corpo e atributos próprios; chamar,
 * recusar, recolher e fugir continuam aqui.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Mounts {
    private static final String KEY = "montaria";
    public static final int AWAY = 20 * 20;
    private static final Map<UUID, Bruma> out = new HashMap<>();
    private static final Map<UUID, Integer> lastCall = new HashMap<>();

    private Mounts() {}

    private static CompoundTag bond(ServerPlayer sp) { return Guild.tag(sp).getCompound(KEY); }
    private static void bond(ServerPlayer sp, CompoundTag t) { Guild.tag(sp).put(KEY, t); }

    public static void grant(ServerPlayer sp) {
        CompoundTag t = bond(sp);
        if (t.contains("especie")) return;
        t.putString("especie", "bruma");
        t.putInt("sela", 0);
        bond(sp, t);
    }

    public static void saddle(ServerPlayer sp, int s) {
        CompoundTag t = bond(sp);
        t.putInt("sela", s);
        bond(sp, t);
        Bruma b = body(sp);
        if (b != null) b.saddle(s);
        Guild.sync(sp);
    }

    /** Égua sem dono, só para a cena da manhã. */
    public static Entity show(ServerLevel lvl) { return OhmEntities.BRUMA.get().create(lvl); }

    private static Bruma body(ServerPlayer sp) {
        Bruma b = out.get(sp.getUUID());
        if (b != null && b.isRemoved()) { out.remove(sp.getUUID()); return null; }
        return b;
    }

    static void tell(ServerPlayer sp, String why) { Journey.say(sp, 1, "", "ohm.bruma." + why); }

    /** Por que ela não vem agora (ou null). Vale também para montar. */
    static String refusal(ServerPlayer sp) {
        JourneyData d = Journey.data(sp);
        ServerLevel lvl = sp.serverLevel();
        if (Yard.in(sp) || sp.getVehicle() instanceof Seat) return "patio";
        if (Talk.busy(sp)) return "conversa";
        if (d.has(JourneyData.F_BOSS_INTRO) && !d.has(JourneyData.F_BOSS_DEFEATED) && sp.position().distanceTo(Layout.BOSS_FISSURE) < 60) return "arena";
        if (Rest.inCombat(sp)) return "luta";
        if (sp.isInWater() || !roof(lvl, sp)) return "teto";
        return null;
    }

    private static boolean roof(ServerLevel lvl, ServerPlayer sp) {
        // Copa de árvore não é teto; casa, ponte coberta e gruta são.
        return lvl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sp.getBlockX(), sp.getBlockZ()) <= sp.getBlockY() + 2;
    }

    /** Tecla M: chama, ou manda embora se ela já está aqui. */
    public static void call(ServerPlayer sp) {
        if (sp.level().dimension() != Layout.ELDHOLLOW || !sp.isAlive() || !bond(sp).contains("especie")) return;
        Integer last = lastCall.put(sp.getUUID(), sp.tickCount);
        if (last != null && sp.tickCount - last >= 0 && sp.tickCount - last < 12) return;
        Bruma b = body(sp);
        if (b != null && b.mood() < Bruma.LEAVING && (b.distanceTo(sp) < 20 || sp.getVehicle() == b)) { sendOff(sp, b); return; }
        String no = refusal(sp);
        if (no != null) { tell(sp, no); return; }
        long back = bond(sp).getLong("volta") - sp.serverLevel().getGameTime();
        if (back > 0 && back <= AWAY && !com.ohm.campaign.City.nearStable(sp)) { tell(sp, "assustada"); return; }
        whistle(sp);
        if (b != null) b.discard();
        Vec3 at = trail(sp);
        if (at == null) { tell(sp, "espaco"); return; }
        Bruma n = OhmEntities.BRUMA.get().create(sp.serverLevel());
        if (n == null) return;
        float yaw = (float) Math.toDegrees(Math.atan2(sp.getZ() - at.z, sp.getX() - at.x)) - 90;
        n.moveTo(at.x, at.y, at.z, yaw, 0);
        n.setYBodyRot(yaw);
        n.setOwnerUUID(sp.getUUID());
        n.saddle(bond(sp).getInt("sela"));
        n.setCustomName(net.minecraft.network.chat.Component.translatable("ohm.montaria.bruma"));
        n.mood(Bruma.COMING);
        sp.serverLevel().addFreshEntity(n);
        out.put(sp.getUUID(), n);
    }

    private static void whistle(ServerPlayer sp) {
        for (float p : new float[] {1.6f, 1.9f})
            sp.level().playSound(null, sp.blockPosition(), SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.PLAYERS, 0.8f, p);
    }

    private static void sendOff(ServerPlayer sp, Bruma b) {
        if (sp.getVehicle() == b) sp.stopRiding();
        b.mood(Bruma.LEAVING);
    }

    /** De onde ela vem: a trilha mais próxima primeiro, depois em volta, fora da frente dos olhos. Nunca em cima do jogador. */
    private static Vec3 trail(ServerPlayer sp) {
        ServerLevel lvl = sp.serverLevel();
        double back = Math.toRadians(sp.getYRot() + 270); // atrás
        for (int i = 0; i < 26; i++) {
            Vec3 c;
            if (i < 6 && Region.of(sp.getX(), sp.getZ()) == Region.ELDHOLLOW) {
                double x = sp.getX() + (i % 2 == 0 ? -1 : 1) * (12 + i);
                c = new Vec3(x, 0, Layout.roadZ(x));
                if (Math.hypot(c.x - sp.getX(), c.z - sp.getZ()) > 30) continue;
            } else {
                double a = back + (i % 2 == 0 ? 1 : -1) * i * 0.24, r = 18 - i * 0.45;
                c = new Vec3(sp.getX() + Math.cos(a) * r, 0, sp.getZ() + Math.sin(a) * r);
            }
            BlockPos p = BlockPos.containing(c.x, sp.getY(), c.z);
            if (!lvl.isPositionEntityTicking(p)) continue;
            int y = lvl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ());
            if (Math.abs(y - sp.getY()) > 3 || !lvl.getFluidState(new BlockPos(p.getX(), y - 1, p.getZ())).isEmpty()) continue;
            Vec3 at = new Vec3(p.getX() + 0.5, y, p.getZ() + 0.5);
            if (lvl.noCollision(OhmEntities.BRUMA.get().getDimensions().makeBoundingBox(at))) return at;
        }
        return null;
    }

    static void fled(ServerPlayer sp) {
        CompoundTag t = bond(sp);
        t.putLong("volta", sp.level().getGameTime() + (Progress.has(sp, Node.EXPEDICAO_2) ? 240 : AWAY));
        bond(sp, t);
        tell(sp, "fugiu");
    }

    /** Recolhe sem cena (entrada no pátio, morte, saída). */
    public static void stow(ServerPlayer sp) {
        Bruma b = body(sp);
        if (b == null) return;
        if (sp.getVehicle() == b) sp.stopRiding();
        b.discard();
        out.remove(sp.getUUID());
    }

    // ------------------------------------------------------------------ limites
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 5 != 0 || !(sp.getVehicle() instanceof Bruma b)) return;
        String no = refusal(sp);
        if (no == null || no.equals("luta")) return; // luta a cavalo não existe, mas dá para fugir dela
        tell(sp, no);
        sendOff(sp, b);
    }

    /** Sem combate montado: o golpe a cavalo não sai. */
    @SubscribeEvent
    public static void attack(AttackEntityEvent event) {
        if (event.getEntity().getVehicle() instanceof Bruma) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void mount(EntityMountEvent event) {
        if (event.isMounting() && event.getEntityBeingMounted() instanceof Bruma b && event.getEntityMounting() instanceof ServerPlayer sp
                && !sp.getUUID().equals(b.getOwnerUUID())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) stow(sp);
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) stow(sp);
    }

    /** Antes de o jogador ser gravado: a montaria nunca vai junto no arquivo dele. */
    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) { stow(sp); lastCall.remove(sp.getUUID()); }
    }
}
