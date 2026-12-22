package com.ohm.campaign;

import com.ohm.OhmMod;
import com.ohm.net.Payloads;
import com.ohm.registry.OhmAttachments;
import com.ohm.yard.Yard;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Atlas do viajante (0.9.1): lugares descobertos, marcas pessoais e o que ele escolheu seguir. É de cada jogador e de cada
 * mundo (anexo {@code ohm:atlas}); as marcas guardam também a dimensão. O desenho do terreno fica só no cliente.
 *
 * <pre>seguir: "" missão principal · "-" nada · "q02" uma missão · "m7" uma marca · "l1" um lugar</pre>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Atlas {
    public static final int MAX_MARKS = 32, NAME = 24;
    /** Sinais que uma marca pessoal pode ter. */
    public static final Quest.Mark[] PINS = {Quest.Mark.PIN, Quest.Mark.STAR, Quest.Mark.SKULL, Quest.Mark.CHEST, Quest.Mark.CAMP, Quest.Mark.FLAG};

    private Atlas() {}

    public static CompoundTag tag(ServerPlayer sp) { return sp.getData(OhmAttachments.ATLAS); }

    public static void sync(ServerPlayer sp) {
        CompoundTag t = tag(sp).copy();
        if (sp.server.getLevel(Layout.ELDHOLLOW) instanceof ServerLevel lvl) t.putString("mundo", City.of(lvl).world());
        PacketDistributor.sendToPlayer(sp, new Payloads.State("atlas", t));
    }

    /** Alguém contou ao viajante onde ficam estes lugares (ou ele chegou lá). Devolve true se algum era novo. */
    public static boolean discover(ServerPlayer sp, Place... places) {
        int old = tag(sp).getInt("lugares"), now = old;
        for (Place p : places) now |= 1 << p.ordinal();
        if (now == old) return false;
        tag(sp).putInt("lugares", now);
        sync(sp);
        return true;
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 20 != 7 || sp.level().dimension() != Layout.ELDHOLLOW) return;
        JourneyData d = Journey.data(sp);
        if (d.stage() < JourneyData.FREE || Yard.in(sp)) return;
        // Quem já estava registrado antes da 0.9.1 recebe os lugares que Serah passa a marcar.
        if (Guild.q1(sp) >= 3) discover(sp, Place.GUILDA, Place.ESTABULO, Place.PATIO);
        int known = tag(sp).getInt("lugares");
        String follow = tag(sp).getString("seguir");
        for (Place p : Place.values()) {
            Vec3 at = p.at();
            if (at == null) continue;
            double dx = sp.getX() - at.x, dz = sp.getZ() - at.z, r = dx * dx + dz * dz;
            if (r > p.reach * p.reach) continue;
            if ((known & 1 << p.ordinal()) == 0 && discover(sp, p)) Journey.say(sp, 1, "", p.key() + ".novo");
            if (follow.equals("l" + p.ordinal()) && r < 64) follow(sp, ""); // chegou: volta para a missão
        }
    }

    /** O que seguir. Texto do cliente: só passa o que existe. */
    public static void follow(ServerPlayer sp, String what) {
        boolean ok = switch (what) { case "", "-", Quest.Q00, Quest.Q01, Quest.Q02, Quest.BRUMA -> true; default -> false; };
        if (!ok && what.length() > 1) try {
            int n = Integer.parseInt(what.substring(1));
            ok = what.charAt(0) == 'm' ? index(marks(sp), n) >= 0
                    : what.charAt(0) == 'l' && n >= 0 && n < Place.values().length && (tag(sp).getInt("lugares") & 1 << n) != 0;
        } catch (NumberFormatException ignored) { }
        if (!ok) return;
        tag(sp).putString("seguir", what);
        sync(sp);
    }

    private static ListTag marks(ServerPlayer sp) { return tag(sp).getList("marcas", Tag.TAG_COMPOUND); }

    private static int index(ListTag l, int id) {
        for (int i = 0; i < l.size(); i++) if (l.getCompound(i).getInt("id") == id) return i;
        return -1;
    }

    /** Criar (id 0), editar ou apagar uma marca. Posição limitada ao mundo da campanha, nome curto e filtrado. */
    public static void mark(ServerPlayer sp, Payloads.MarkEdit m) {
        if (Journey.data(sp).stage() < JourneyData.FREE || sp.level().dimension() != Layout.ELDHOLLOW || Yard.in(sp)) return;
        ListTag l = marks(sp);
        int i = index(l, m.id());
        if (m.remove()) {
            if (i < 0) return;
            l.remove(i);
            if (tag(sp).getString("seguir").equals("m" + m.id())) tag(sp).putString("seguir", "");
        } else {
            if (m.x() < Layout.OUTER_MIN_X - 16 || m.x() > Layout.outerMaxX() + 1100 || Math.abs(m.z()) > 1100) return;
            String name = StringUtil.filterText(m.name()).strip();
            if (name.length() > NAME) name = name.substring(0, NAME);
            CompoundTag t;
            if (i >= 0) t = l.getCompound(i);
            else {
                if (l.size() >= MAX_MARKS) { Journey.say(sp, 1, "", "ohm.mapa.cheio"); return; }
                int next = tag(sp).getInt("proxima") + 1;
                tag(sp).putInt("proxima", next);
                t = new CompoundTag();
                t.putInt("id", next);
                t.putString("dim", sp.level().dimension().location().toString());
                l.add(t);
            }
            t.putInt("x", m.x());
            t.putInt("z", m.z());
            t.putInt("sinal", Mth.clamp(m.icon(), 0, PINS.length - 1));
            t.putString("nome", name);
        }
        tag(sp).put("marcas", l);
        sync(sp);
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) { if (event.getEntity() instanceof ServerPlayer sp) sync(sp); }
    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) { if (event.getEntity() instanceof ServerPlayer sp) sync(sp); }
}
