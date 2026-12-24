package com.ohm.client.render;

import com.ohm.OhmMod;
import com.ohm.combat.WeaponFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

/**
 * Peso Suspenso (0.10.9, doc 031 §II): enquanto a massa está fora do corpo, a arma dele corta o ar sem graves, mais fina e mais baixa. O
 * grave volta no choque, com o som da própria queda. Só a passagem no ar muda; impacto, aviso e voz de inimigo passam intactos.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Hush {
    private Hush() {}

    @SubscribeEvent
    public static void play(PlaySoundEvent event) {
        SoundInstance s = event.getOriginalSound();
        var level = Minecraft.getInstance().level;
        if (level == null || !s.getLocation().getNamespace().equals(OhmMod.MOD_ID) || !swing(s.getLocation().getPath())) return;
        for (WeaponMarks.Fx f : WeaponMarks.alive()) {
            if (f.kind != WeaponFx.WEIGHT || (int) f.v[1] != 0) continue;
            Entity who = level.getEntity((int) f.v[0]);
            if (who == null || who.distanceToSqr(s.getX(), s.getY(), s.getZ()) > 9) continue;
            event.setSound(new SimpleSoundInstance(s.getLocation(), s.getSource(), 0.55f, 1.45f, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.LINEAR, s.getX(), s.getY(), s.getZ(), false));
            return;
        }
    }

    /** As passagens de arma chamam-se golpe_ e o nome da arma; as respostas do golpe têm nome próprio. */
    private static boolean swing(String path) { return path.startsWith("golpe_") && !path.equals("golpe_imune") && !path.equals("golpe_cede") && !path.equals("golpe_quebra") || path.equals("marreta_queda") || path.equals("foice_cabo"); }
}
