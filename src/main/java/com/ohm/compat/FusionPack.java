package com.ohm.compat;

import com.ohm.OhmMod;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/**
 * Pacote opcional "OHM + Fusion" (0.6.1, doc GPT 006): inscrição da Agulha contínua entre duas pedras.
 *
 * <p>Só é oferecido quando o mod Fusion está carregado (o modelo usa o carregador {@code fusion:model},
 * que sem o mod quebraria o bloco). Fica DESLIGADO por padrão: o jogador liga em Opções → Pacotes de
 * recursos. O prólogo continua igual sem ele. Gerado por tools/gen_fusion_pack.py.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class FusionPack {
    private FusionPack() {}

    @SubscribeEvent
    public static void packs(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES || !Compat.fusion()) return;
        event.addPackFinders(OhmMod.id("resourcepacks/ohm_fusion"), PackType.CLIENT_RESOURCES,
                Component.literal("OHM + Fusion (inscrições da Agulha)"), PackSource.BUILT_IN, false, Pack.Position.TOP);
        OhmMod.LOGGER.info("[OHM] Fusion: pacote opcional 'ohm_fusion' disponível (ligue em Pacotes de recursos)");
    }
}
