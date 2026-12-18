package com.ohm.campaign;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Estado compartilhado do mundo (não de um jogador): o encontro do Devorador foi concluído pelo grupo.
 * Quem participou (tem a entrada do chefe registrada) e estava longe recebe a vitória e o Núcleo uma vez ao voltar.
 */
public final class WorldFlags extends SavedData {
    private boolean bossDefeated;

    private static final SavedData.Factory<WorldFlags> FACTORY = new SavedData.Factory<>(WorldFlags::new, WorldFlags::load, null);

    public static WorldFlags get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, "ohm_campanha");
    }

    private static WorldFlags load(CompoundTag tag, HolderLookup.Provider lookup) {
        WorldFlags f = new WorldFlags();
        f.bossDefeated = tag.getBoolean("devorador_vencido");
        return f;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
        tag.putBoolean("devorador_vencido", bossDefeated);
        return tag;
    }

    public boolean bossDefeated() {
        return bossDefeated;
    }

    public void setBossDefeated() {
        if (!bossDefeated) {
            bossDefeated = true;
            setDirty();
        }
    }
}
