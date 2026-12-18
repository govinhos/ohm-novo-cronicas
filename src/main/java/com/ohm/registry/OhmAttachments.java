package com.ohm.registry;

import com.mojang.serialization.Codec;
import com.ohm.OhmMod;
import com.ohm.campaign.JourneyData;
import com.ohm.profile.OhmProfile;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Dados persistentes no jogador (playerdata do mundo), identificados pelo UUID. */
public final class OhmAttachments {
    public static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, OhmMod.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<OhmProfile>> PROFILE = TYPES.register("profile",
            () -> AttachmentType.builder(() -> OhmProfile.DEFAULT).serialize(OhmProfile.CODEC).copyOnDeath().build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<JourneyData>> JOURNEY = TYPES.register("journey",
            () -> AttachmentType.builder(() -> JourneyData.EMPTY).serialize(JourneyData.CODEC).copyOnDeath().build());
    /** Carga da inscrição da espada (0..3), presa ao portador. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> RESONANCE = TYPES.register("resonance",
            () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).copyOnDeath().build());

    private OhmAttachments() {}

    public static void init(IEventBus bus) {
        TYPES.register(bus);
    }
}
