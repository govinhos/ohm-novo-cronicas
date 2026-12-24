package com.ohm.client.vfx;

import com.lowdragmc.photon.client.fx.FXRuntime;
import com.ohm.OhmMod;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;

/**
 * Por que nada aparecia na 0.10.9. O Photon guarda o lugar de um emissor na própria transformação e deixa a caixa e a posição da classe
 * {@code Particle} na origem do mundo; para o jogo ele responde {@code getRenderBoundingBox} infinito. O Subtle Effects (ligado de fábrica)
 * decide se desenha uma partícula por aquela caixa e por aquela posição: longe da origem, todo emissor do Photon era pulado sem aviso.
 * O próprio Subtle Effects tem uma marca para partículas que não podem ser cortadas; é ela que usamos, por reflexão, só nas nossas.
 */
final class Culling {
    private static final String MOD = "subtle_effects";
    private static Method spare;
    private static Boolean found;

    private Culling() {}

    static void spare(FXRuntime r) {
        for (var o : r.getAllSceneObjects()) if (o instanceof Particle p) {
            p.setBoundingBox(AABB.INFINITE); // quem corta pela caixa comum passa a ver a cena
            if (found == null) find();
            if (spare != null) try { spare.invoke(p); } catch (ReflectiveOperationException e) { spare = null; found = false; OhmMod.LOGGER.warn("[OHM] Subtle Effects não aceitou a marca: {}", e.toString()); }
        }
    }

    private static void find() {
        found = true;
        if (!ModList.get().isLoaded(MOD)) return;
        try {
            spare = Class.forName("einstein.subtle_effects.util.ParticleAccessor").getMethod("subtleEffects$ignoresCulling");
            OhmMod.LOGGER.info("[OHM] Subtle Effects presente: as cenas do Photon ficam fora do corte de partículas dele");
        } catch (ReflectiveOperationException e) {
            found = false;
            OhmMod.LOGGER.warn("[OHM] o corte de partículas do Subtle Effects mudou ({}): se os efeitos sumirem, desligue 'Enable Particle Culling' nele", e.toString());
        }
    }

    /** O corte existe e não aceitou a marca. */
    static boolean refused() { return found == Boolean.FALSE; }
    static String state() { return !ModList.get().isLoaded(MOD) ? "sem Subtle Effects" : refused() ? "Subtle Effects sem a marca" : "Subtle Effects com a marca"; }
}
