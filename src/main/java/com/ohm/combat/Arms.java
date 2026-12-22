package com.ohm.combat;

import com.ohm.registry.OhmItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

/**
 * 0.8.0 (doc 018 §5): perfil de arma da campanha. Uma arma nova entra com uma linha aqui (item, técnica do G e golpe
 * de apoio do F); HUD, troca, técnica e apoio leem o perfil e não precisam conhecer a arma.
 */
public final class Arms {
    /**
     * @param family      família da maestria e da árvore de técnicas
     * @param charges      a técnica gasta as cargas de Ressonância (senão, só vigor e espera)
     * @param reach        alcance do golpe de apoio
     * @param cone         cosseno do meio-ângulo do golpe de apoio (1 = só em linha)
     * @param animations   animações do Epic Fight para o apoio, da preferida à reserva
     */
    public record Profile(String id, com.ohm.progress.Family family, Supplier<? extends Item> item, String techniqueKey, boolean charges,
                          double reach, double cone, float damage, double push, float posture, String... animations) {
        public boolean is(ItemStack s) { return s.is(item.get()); }
    }

    public static final Profile SWORD = new Profile("espada", com.ohm.progress.Family.ESPADA, OhmItems.ESPADA_VIAGEM, "ohm.arma.tecnica.ressonancia", true,
            3.4, 0.45, 5f, 0.35, 14f, "SWORD_AUTO3", "SWORD_AUTO2", "SWEEPING_EDGE");
    public static final Profile LANCE = new Profile("lanca", com.ohm.progress.Family.LANCA, OhmItems.LANCA_PATRULHA, "ohm.arma.tecnica.estocada", false,
            5.4, 0.9, 5.5f, 1.0, 16f, "SPEAR_DASH", "SPEAR_TWOHAND_AUTO1", "SPEAR_ONEHAND_AUTO", "SWORD_DASH");
    /** 0.9.0: espada de treino. Mesma família da espada de viagem (mesma árvore e maestria); o G dela é só corpo. */
    public static final Profile PRACTICE = new Profile("espada_treino", com.ohm.progress.Family.ESPADA, OhmItems.ESPADA_TREINO, "ohm.arma.tecnica.contragolpe", false,
            3.4, 0.45, 4f, 0.35, 12f, "SWORD_AUTO3", "SWORD_AUTO2", "SWEEPING_EDGE");
    private static final List<Profile> ALL = List.of(SWORD, LANCE, PRACTICE);

    private Arms() {}

    /** Perfil da arma, ou null se não é uma arma da campanha. */
    public static Profile of(ItemStack s) {
        if (s.isEmpty()) return null;
        for (Profile p : ALL) if (p.is(s)) return p;
        return null;
    }

    /**
     * Um gesto dirigido pelo OHM está em curso (técnica ou apoio). A animação do Epic Fight que o acompanha é só corpo:
     * não cobra vigor de corte comum nem fere por conta própria; o dano sai uma vez, de quem dirige o gesto.
     */
    public static boolean scripted(ServerPlayer sp) {
        return Technique.active(sp) || Thrust.active(sp) || Counter.active(sp) || Support.active(sp);
    }
}
