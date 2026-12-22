package com.ohm.client.sky;

import com.ohm.campaign.City;
import com.ohm.campaign.Havenfall;
import com.ohm.campaign.Region;
import com.ohm.client.ClientGuild;
import com.ohm.registry.OhmSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * Som ambiente por região (0.9.0). A mata tem a noite dela; a cidade tem vozes de fundo na praça e a forja, que se
 * reconhece de longe pelo martelo, nas horas em que se trabalha. Nada toca dentro do pátio, onde o ouvido precisa do golpe.
 */
public final class Ambience {
    private Ambience() {}

    public static void tick(Minecraft mc, int t) {
        Region r = Region.of(mc.player.getX(), mc.player.getZ());
        if (r == Region.PATIO) return;
        int phase = City.phase(ClientGuild.guild().contains("origem") ? ClientGuild.guild().getLong("origem") : -1, mc.level.getGameTime());
        boolean city = r == Region.HAVENFALL, work = city && phase != City.NIGHT;
        if (t % 240 == 1) mc.getSoundManager().play(SimpleSoundInstance.forUI(OhmSounds.FOREST_NIGHT.get(), 1f, city ? work ? 0.06f : 0.18f : 0.35f));
        if (!work) return;
        Vec3 plaza = Havenfall.plaza(), forge = Havenfall.forge();
        if (t % 160 == 5) mc.level.playLocalSound(plaza.x, plaza.y + 2, plaza.z, OhmSounds.CITY_MURMUR.get(), SoundSource.AMBIENT, phase == City.NOON ? 1.7f : 1.1f, 1f, false);
        // O golpe seco de bigorna (ANVIL_PLACE) é o som do aparo: a forja usa outro, para nunca confundir quem luta.
        if (t % 190 == 40 && mc.player.distanceToSqr(forge) < 48 * 48)
            mc.level.playLocalSound(forge.x, forge.y, forge.z, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.6f, 1.15f, false);
    }
}
