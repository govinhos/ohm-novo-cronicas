package com.ohm.registry;

import com.mojang.serialization.Codec;
import com.ohm.OhmMod;
import com.ohm.campaign.JourneyData;
import com.ohm.profile.OhmProfile;
import net.minecraft.nbt.CompoundTag;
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

    /** Estojo de poções (0..3), doc 009. Sobrevive à morte sem duplicar (a recarga só vem do repouso). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> POTIONS = TYPES.register("potions",
            () -> AttachmentType.builder(() -> 3).serialize(Codec.INT).copyOnDeath().build());
    /** 0.7.0 (doc 015 §3): Energia (mana) pessoal 0..60; saves antigos começam cheios. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> ENERGY = TYPES.register("energy",
            () -> AttachmentType.builder(() -> 60).serialize(Codec.INT).copyOnDeath().build());
    /** 0.6.4: etapas do tutorial da estrada já mostradas (bits de campaign/Tutorial), por jogador. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> TUTORIAL = TYPES.register("tutorial",
            () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).copyOnDeath().build());
    /** 0.6.4: recompensas de missão já entregues (bits de campaign/Rewards), por jogador. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> REWARDS = TYPES.register("rewards",
            () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).copyOnDeath().build());
    /** 0.8.0: o que este jogador já viu e pegou na Trilha do Mirante (bits de campaign/Mirante). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MIRANTE = TYPES.register("mirante",
            () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).copyOnDeath().build());
    /** 0.9.0: maestria, nível e nós (progress/Mastery). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CompoundTag>> MASTERY = tag("maestria");
    /** 0.9.0: capítulo da Guilda, montaria, páginas do guia e vínculo da inscrição (campaign/Guild, mount/Mounts). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CompoundTag>> GUILD = tag("guilda");
    /** 0.9.0: o que o jogador tinha ao entrar no pátio. Vazio fora dele; se o jogo cair lá dentro, a entrada devolve tudo. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CompoundTag>> YARD = tag("patio_volta");
    /** 0.9.1: lugares descobertos, marcas pessoais e o que o jogador segue no mapa (campaign/Atlas). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CompoundTag>> ATLAS = tag("atlas");
    /** 0.9.2: criaturas que este personagem observou (creature/Bestiary). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CompoundTag>> BESTIARY = tag("bestiario");
    /** 0.9.2: peças protegidas à espera de espaço na bolsa (equip/Relics). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CompoundTag>> RELICS = tag("reliquias");

    /** 0.10.0: depósito de materiais, o que já foi recebido e a receita marcada (equip/Spoils, equip/Workshop). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CompoundTag>> WORKSHOP = tag("oficina");
    /** 0.10.6: Manifestação, técnicas aprendidas, teclas e marcos (progress/Elar). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CompoundTag>> ELAR = tag("elar");

    private static DeferredHolder<AttachmentType<?>, AttachmentType<CompoundTag>> tag(String id) {
        return TYPES.register(id, () -> AttachmentType.builder(() -> new CompoundTag()).serialize(CompoundTag.CODEC).copyOnDeath().build());
    }

    /** Retorno escolhido pelo jogador: posição (BlockPos.asLong) e tipo (0 nenhum, 1 fogueira, 2 cama). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> ANCHOR = TYPES.register("anchor",
            () -> AttachmentType.builder(() -> Long.MIN_VALUE).serialize(Codec.LONG).copyOnDeath().build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> ANCHOR_KIND = TYPES.register("anchor_kind",
            () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).copyOnDeath().build());
    /** Último marco seguro da jornada (reserva quando o retorno escolhido sumiu). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> LAST_SAFE = TYPES.register("last_safe",
            () -> AttachmentType.builder(() -> Long.MIN_VALUE).serialize(Codec.LONG).copyOnDeath().build());

    private OhmAttachments() {}

    public static void init(IEventBus bus) {
        TYPES.register(bus);
    }
}
