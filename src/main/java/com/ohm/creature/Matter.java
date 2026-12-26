package com.ohm.creature;

import com.ohm.entity.Badalo;
import com.ohm.entity.Dorso;
import com.ohm.entity.QuebraRodas;
import com.ohm.entity.Rastejante;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/** 0.10.19 (orientação 038): do que é feito o que a arma encontrou. Muda o que salta do contato e a camada de som, nunca o dano. Espécie nova de corpo duro: uma linha aqui. */
public enum Matter {
    FLESH("toque20_carne"), STONE("toque9_pedra"), METAL("toque9_metal"), ARMOR("toque9_metal");

    /** Som que entra por cima do contato da arma. */
    public final String voice;
    Matter(String voice) { this.voice = voice; }

    public static Matter of(LivingEntity e) {
        if (e instanceof Rastejante || e instanceof QuebraRodas || e instanceof com.ohm.entity.Devorador) return STONE;
        if (e instanceof Dorso || e instanceof Badalo || e.getType() == EntityType.IRON_GOLEM) return METAL;
        return e.getArmorValue() >= 10 ? ARMOR : FLESH;
    }
    public static Matter at(int i) { return i > 0 && i < values().length ? values()[i] : FLESH; }
}
