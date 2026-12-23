package com.ohm.campaign;

import com.ohm.OhmMod;
import com.ohm.registry.OhmAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 0.8.0 (doc 018 §6): o vale de Eldhollow fecha com relevo, não com parede. A escarpa do norte, o rio do sul e os morros
 * das pontas nascem em fatias pequenas ao longo dos primeiros minutos do mundo, começando pela clareira (é o que a cena da
 * queda enquadra). O progresso fica salvo. A devolução ao último piso firme só existe além do relevo ou dentro do rio.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Outland {
    private static final int EVERY = 2;
    private static final Map<UUID, Vec3> firm = new HashMap<>();
    private static final Map<UUID, Integer> lost = new HashMap<>();

    private Outland() {}

    @SubscribeEvent
    public static void build(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel lvl) || lvl.dimension() != Layout.ELDHOLLOW || lvl.getGameTime() % EVERY != 0) return;
        SceneBuilder.State st = SceneBuilder.state(lvl);
        if (st.outer < 0 || st.version == 0 || lvl.players().isEmpty()) return;
        int slices = (Layout.outerMaxX() - Layout.OUTER_MIN_X) / 2, pass = slices * 2, n = st.outer;
        if (n >= pass * 2) {
            st.outer = -1;
            st.setDirty();
            OhmMod.LOGGER.info("[OHM] Relevo em volta de Eldhollow pronto ({} fatias)", n);
            return;
        }
        int i = n % pass;
        SceneBuilder.outland(lvl, Layout.OUTER_MIN_X + slice(i / 2, slices) * 2, i % 2 == 0 ? -1 : 1, n >= pass);
        st.outer = n + 1;
        st.setDirty();
    }

    /** Ordem das fatias: da clareira para fora, alternando os lados; cada fatia aparece uma única vez. */
    private static int slice(int k, int count) {
        int c = (int) (Layout.CLEARING_CENTER_X - Layout.OUTER_MIN_X) / 2, right = count - 1 - c, near = Math.min(c, right);
        if (k <= near * 2) return c + ((k & 1) == 1 ? (k + 1) / 2 : -(k / 2));
        int rest = k - near * 2;
        return c < right ? c + near + rest : c - near - rest;
    }

    /** Última segurança: quem cai no rio ou passa do relevo volta ao último piso firme, sem dano nem perda. */
    @SubscribeEvent
    public static void guard(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 5 != 0 || Layout.VERSION < 9) return;
        if (sp.level().dimension() != Layout.ELDHOLLOW || sp.isSpectator() || sp.isCreative() || !sp.isAlive()) return;
        if (sp.getData(OhmAttachments.JOURNEY).stage() < JourneyData.FREE) return;
        // 0.9.6 (doc 023 P0): as salas do Pátio ficam na mesma dimensão, além do relevo. Lá quem cuida do limite é o Yard;
        // o chão firme do mundo de fora fica guardado para a saída.
        if (com.ohm.yard.Yard.in(sp)) { lost.remove(sp.getUUID()); return; }
        double x = sp.getX(), z = sp.getZ(), s = z - Layout.gorgeZ(x);
        boolean river = s > 0 && s < 15 && sp.getY() < Layout.GROUND - 5;
        boolean out = Math.abs(z) > Layout.OUTER_Z - 3 || x < Layout.OUTER_MIN_X + 3 || x > Layout.outerMaxX() - 3;
        UUID id = sp.getUUID();
        if (!river && !out) {
            lost.remove(id);
            if (sp.onGround() && s < -1 && sp.getY() >= Layout.GROUND - 1 && sp.level().getBlockState(sp.getOnPos()).isSolid()) firm.put(id, sp.position());
            return;
        }
        if (lost.merge(id, 1, Integer::sum) < (river ? 6 : 1)) return; // um instante para entender a queda
        lost.remove(id);
        Vec3 to = firm.get(id);
        if (to == null) {
            long ls = sp.getData(OhmAttachments.LAST_SAFE);
            to = ls == Long.MIN_VALUE ? Layout.WAKE : Vec3.atBottomCenterOf(BlockPos.of(ls));
        }
        sp.stopRiding();
        sp.fallDistance = 0;
        sp.teleportTo((ServerLevel) sp.level(), to.x, to.y, to.z, java.util.Set.of(), sp.getYRot(), 0);
        Journey.say(sp, 1, "", "ohm.dica.margem");
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        firm.remove(event.getEntity().getUUID());
        lost.remove(event.getEntity().getUUID());
    }
}
