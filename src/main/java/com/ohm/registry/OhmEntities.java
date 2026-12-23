package com.ohm.registry;

import com.ohm.OhmMod;
import com.ohm.entity.Devorador;
import com.ohm.entity.Rastejante;
import com.ohm.entity.Seat;
import com.ohm.entity.Survivor;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class OhmEntities {
    public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, OhmMod.MOD_ID);

    /** Doc 09: 2,6 × 1,1 blocos. */
    public static final DeferredHolder<EntityType<?>, EntityType<Rastejante>> RASTEJANTE = TYPES.register("rastejante_silex",
            () -> EntityType.Builder.of(Rastejante::new, MobCategory.MONSTER).sized(1.9f, 1.1f).clientTrackingRange(10)
                    .build("rastejante_silex"));
    public static final DeferredHolder<EntityType<?>, EntityType<Devorador>> DEVORADOR = TYPES.register("devorador_ecos",
            () -> EntityType.Builder.of(Devorador::new, MobCategory.MONSTER).sized(3.2f, 3.6f).clientTrackingRange(12)
                    .fireImmune().build("devorador_ecos"));
    public static final DeferredHolder<EntityType<?>, EntityType<Survivor>> SURVIVOR = TYPES.register("sobrevivente",
            () -> EntityType.Builder.of(Survivor::new, MobCategory.MISC).sized(0.6f, 1.8f).clientTrackingRange(10)
                    .build("sobrevivente"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.ohm.entity.Morador>> MORADOR = TYPES.register("morador",
            () -> EntityType.Builder.of(com.ohm.entity.Morador::new, MobCategory.MISC).sized(0.6f, 1.8f).clientTrackingRange(10)
                    .build("morador"));
    public static final DeferredHolder<EntityType<?>, EntityType<Seat>> SEAT = TYPES.register("assento",
            () -> EntityType.Builder.<Seat>of(Seat::new, MobCategory.MISC).sized(0.4f, 0.3f).clientTrackingRange(8)
                    .noSummon().build("assento"));

    /** 0.9.0: corpo da montaria chamada; nunca é salvo (o vínculo mora no personagem). */
    public static final DeferredHolder<EntityType<?>, EntityType<com.ohm.mount.Bruma>> BRUMA = TYPES.register("bruma",
            () -> EntityType.Builder.of(com.ohm.mount.Bruma::new, MobCategory.MISC).sized(1.35f, 1.7f).passengerAttachments(1.5f).clientTrackingRange(10)
                    .noSave().noSummon().build("bruma"));
    /** 0.9.0: boneco de armadura ajustável do Pátio da Lanterna. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.ohm.yard.Boneco>> BONECO = TYPES.register("boneco",
            () -> EntityType.Builder.of(com.ohm.yard.Boneco::new, MobCategory.MISC).sized(0.8f, 1.9f).clientTrackingRange(8)
                    .noSave().noSummon().build("boneco"));

    /** 0.9.1: Javali do Sulco. Só a Arena do Criador o cria; não existe no mundo nem é salvo. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.ohm.entity.Javali>> JAVALI = TYPES.register("javali_sulco",
            () -> EntityType.Builder.of(com.ohm.entity.Javali::new, MobCategory.MONSTER).sized(1.55f, 1.45f).clientTrackingRange(10)
                    .noSave().noSummon().build("javali_sulco"));

    /** 0.9.5: Garça-foice. Como o Javali, só a Arena do Criador a cria. */
    public static final DeferredHolder<EntityType<?>, EntityType<com.ohm.entity.Garca>> GARCA = TYPES.register("garca_foice",
            () -> EntityType.Builder.of(com.ohm.entity.Garca::new, MobCategory.MONSTER).sized(1.15f, 2.35f).clientTrackingRange(10)
                    .noSave().noSummon().build("garca_foice"));

    private OhmEntities() {}

    public static void init(IEventBus bus) {
        TYPES.register(bus);
        bus.addListener(OhmEntities::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(RASTEJANTE.get(), Rastejante.createAttributes().build());
        event.put(DEVORADOR.get(), Devorador.createAttributes().build());
        event.put(SURVIVOR.get(), Survivor.createAttributes().build());
        event.put(JAVALI.get(), com.ohm.entity.Javali.createAttributes().build());
        event.put(GARCA.get(), com.ohm.entity.Garca.createAttributes().build());
        event.put(BRUMA.get(), com.ohm.mount.Bruma.createAttributes().build());
        event.put(BONECO.get(), com.ohm.yard.Boneco.createAttributes().build());
        event.put(MORADOR.get(), com.ohm.entity.Morador.createAttributes().build());
    }
}
