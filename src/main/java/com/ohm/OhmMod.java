package com.ohm;

import com.mojang.logging.LogUtils;
import com.ohm.net.OhmNet;
import com.ohm.registry.OhmAttachments;
import com.ohm.registry.OhmBlocks;
import com.ohm.registry.OhmEntities;
import com.ohm.registry.OhmItems;
import com.ohm.registry.OhmSounds;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/**
 * OHM — As Crônicas de Aevyr. Recomeço conduzido pelo Claude (16/12/2026).
 *
 * <p>Primeira fatia: menu preservado, Campanha → Novo jogo, prólogo da carroça com
 * criação de personagem, Noite sem Estrelas, acidente, primeiro combate (Rastejante de
 * Sílex) e entrada do Devorador de Ecos, na dimensão {@code ohm:eldhollow}.</p>
 */
@Mod(OhmMod.MOD_ID)
public final class OhmMod {
    public static final String MOD_ID = "ohm";
    public static final Logger LOGGER = LogUtils.getLogger();

    public OhmMod(IEventBus modBus, ModContainer container) {
        OhmBlocks.init(modBus);
        com.ohm.registry.OhmArmor.init(modBus); // 0.9.5: carrega as peças antes de o registro de itens fechar
        OhmItems.init(modBus);
        OhmEntities.init(modBus);
        OhmSounds.init(modBus);
        com.ohm.registry.OhmParticles.init(modBus);
        OhmAttachments.init(modBus);
        com.ohm.equip.Loadout.init(modBus);
        OhmNet.init(modBus);
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(() -> { com.ohm.compat.EpicFightServer.readyPrice(); com.ohm.compat.EpicFightServer.readyLoose(); })); // 0.10.17: preço da esquiva, nos dois lados
        LOGGER.info("OHM carregado — Capítulo Zero, recomeço Claude.");
        com.ohm.compat.Compat.logDetected();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
