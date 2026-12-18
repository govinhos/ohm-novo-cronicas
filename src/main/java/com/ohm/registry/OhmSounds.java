package com.ohm.registry;

import com.ohm.OhmMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Sons autorais (sintetizados em tools/gen_sounds.py). */
public final class OhmSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, OhmMod.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> WAGON_WHEELS = reg("wagon_wheels");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOOVES = reg("hooves");
    public static final DeferredHolder<SoundEvent, SoundEvent> WAGON_CREAK = reg("wagon_creak");
    public static final DeferredHolder<SoundEvent, SoundEvent> FOREST_NIGHT = reg("forest_night");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOTIF_WAGON = reg("motif_wagon");
    public static final DeferredHolder<SoundEvent, SoundEvent> STARS_FADE = reg("stars_fade");
    public static final DeferredHolder<SoundEvent, SoundEvent> SIGNAL = reg("signal");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRASH = reg("crash");
    public static final DeferredHolder<SoundEvent, SoundEvent> TINNITUS = reg("tinnitus");
    public static final DeferredHolder<SoundEvent, SoundEvent> UI_TICK = reg("ui_tick");
    public static final DeferredHolder<SoundEvent, SoundEvent> UI_CONFIRM = reg("ui_confirm");
    public static final DeferredHolder<SoundEvent, SoundEvent> SWORD_SWING = reg("sword_swing");
    public static final DeferredHolder<SoundEvent, SoundEvent> SWORD_HIT = reg("sword_hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> RESONANCE_CHARGE = reg("resonance_charge");
    public static final DeferredHolder<SoundEvent, SoundEvent> RESONANCE_CUT = reg("resonance_cut");
    public static final DeferredHolder<SoundEvent, SoundEvent> POSTURE_BREAK = reg("posture_break");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_CLICK = reg("crawler_click");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_RUMBLE = reg("crawler_rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_CRACK = reg("crawler_crack");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_STEP = reg("crawler_step");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_HURT = reg("crawler_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_DEATH = reg("crawler_death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_STUN = reg("crawler_stun");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEVOURER_ROAR = reg("devourer_roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEVOURER_PULSE = reg("devourer_pulse");
    public static final DeferredHolder<SoundEvent, SoundEvent> QUAKE = reg("quake");

    /** Vozes sem palavras (gen_sounds.py): uma frase = um grupo de 2 a 4 sílabas. "_q" sobe no fim (pergunta). */
    public static final String[] VOICES = {"hale", "tess", "tessa", "grave", "media", "aguda"};

    static {
        for (String v : VOICES) {
            reg("voz_" + v);
            reg("voz_" + v + "_q");
        }
    }

    private static DeferredHolder<SoundEvent, SoundEvent> reg(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(OhmMod.id(name)));
    }

    private OhmSounds() {}

    public static void init(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
