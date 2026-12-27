package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.campaign.Rest;
import com.ohm.registry.OhmAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 0.7.0 (doc 015 §3; cânone GPT/01-CANONE/BASE.md): Energia é a reserva pessoal do viajante (mana).
 * Não se confunde com o vigor (fôlego do corpo, Epic Fight) nem com as cargas de inscrição (Corte de Ressonância).
 * Reserva 60; volta inteira no descanso (fogueira/âncora/renascer) e devagar fora de combate (1 a cada 2 s).
 * Saves antigos recebem a reserva cheia pelo padrão do anexo.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Energy {
    public static final int MAX = 60, CHANNEL = 20, REGEN_EVERY = 40;

    private Energy() {}

    public static int get(ServerPlayer sp) {
        return sp.getData(OhmAttachments.ENERGY);
    }

    /** 0.10.3 (doc 025 §5): com um catalisador na mão, 5 por segundo depois de 1 s sem lançar. Não soma com a regra comum. */
    private static final int QUIET = 20, FLOW = 5;
    private static final java.util.Map<java.util.UUID, Integer> cast = new java.util.HashMap<>();

    /** Gasta numa forma ou no G: conta como canalizar para o traje. */
    public static boolean spend(ServerPlayer sp, int n) {
        if (!pay(sp, n)) return false;
        if (n > 0) com.ohm.equip.Suits.channelled(sp, false);
        return true;
    }

    /** Gasta num ataque básico ou no apoio. Falso, sem cobrar, quando falta. */
    public static boolean pay(ServerPlayer sp, int n) {
        if (com.ohm.yard.Lab.mana(sp)) { cast.put(sp.getUUID(), sp.server.getTickCount()); return true; } // isento: antes do saldo e do débito
        int e = get(sp);
        if (e < n) return false;
        sp.setData(OhmAttachments.ENERGY, e - n);
        if (n > 0) cast.put(sp.getUUID(), sp.server.getTickCount());
        com.ohm.yard.Report.energy(sp, n);
        Journey.sync(sp);
        return true;
    }

    /** Devolve {@code n}, sem passar da reserva. */
    public static void gain(ServerPlayer sp, int n) {
        int e = get(sp), to = Math.min(MAX, e + n);
        if (to == e) return;
        sp.setData(OhmAttachments.ENERGY, to);
        Journey.sync(sp);
    }

    public static void fill(ServerPlayer sp) {
        if (get(sp) != MAX) {
            sp.setData(OhmAttachments.ENERGY, MAX);
            Journey.sync(sp);
        }
    }

    @SubscribeEvent
    public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) { cast.remove(event.getEntity().getUUID()); }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 10 != 0 || !sp.isAlive()) return;
        int e = get(sp);
        // 0.10.0: ao experimentar um caminho ou um nó, a reserva volta em segundos, para repetir a forma com Energia (o saldo real volta na saída).
        if (e < MAX && com.ohm.yard.Yard.in(sp) && (com.ohm.yard.Yard.trying(sp) || com.ohm.yard.Yard.preview(sp) != null)) {
            sp.setData(OhmAttachments.ENERGY, Math.min(MAX, e + 2));
            Journey.sync(sp);
            return;
        }
        if (Spells.wields(Arms.of(sp.getMainHandItem()))) {
            boolean brisk = com.ohm.yard.Lab.sample(sp); // 0.10.35: no novo combate a reserva volta depois de meio segundo, oito por segundo
            int quiet = sp.server.getTickCount() - cast.getOrDefault(sp.getUUID(), -QUIET);
            if (e >= MAX || quiet >= 0 && quiet < (brisk ? QUIET / 2 : QUIET) || Spells.active(sp)) return;
            sp.setData(OhmAttachments.ENERGY, Math.min(MAX, e + (brisk ? 4 : sp.tickCount % 20 == 0 ? FLOW / 2 + 1 : FLOW / 2))); // 3 e 2: cinco por segundo
            Journey.sync(sp);
            return;
        }
        if (sp.tickCount % com.ohm.equip.Suits.energyEvery(sp) != 0) return;
        if (e >= MAX || Rest.inCombat(sp)) return;
        sp.setData(OhmAttachments.ENERGY, e + 1);
        Journey.sync(sp);
    }
}
