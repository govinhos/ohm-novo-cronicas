package com.ohm.combat;

import com.ohm.OhmMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Dois contatos distintos do jogador valem os dois (0.10.5). O jogo protege o alvo por meio segundo depois de cada golpe; antes, a
 * flecha e o feitiço zeravam essa proteção sempre, inclusive a que a própria criatura levanta numa transição. Agora só cede a que
 * nasceu de um golpe de jogador, reconhecida pela idade dela; qualquer outra continua valendo.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Contacts {
    private static final Map<LivingEntity, Integer> struck = new WeakHashMap<>();
    /** O que o jogo põe depois de um golpe, e a partir de quanto ele de fato protege. */
    private static final int GUARD = 20, OPEN = 10;

    private Contacts() {}

    /** Chamado logo antes de ferir com um projétil, um feitiço ou um golpe de poder que ainda não tocou este alvo. */
    static void fresh(LivingEntity e) {
        Integer at = struck.get(e);
        if (at == null || e.invulnerableTime <= OPEN) return;
        int left = GUARD - (e.level().getServer().getTickCount() - at);
        if (Math.abs(left - e.invulnerableTime) <= 1) e.invulnerableTime = OPEN;
    }

    @SubscribeEvent
    public static void hurt(LivingDamageEvent.Post event) {
        if (event.getSource().getEntity() instanceof ServerPlayer && event.getEntity().level().getServer() != null) struck.put(event.getEntity(), event.getEntity().level().getServer().getTickCount());
    }
}
