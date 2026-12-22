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
    // 0.6.1 (doc GPT 006, seção 4)
    public static final DeferredHolder<SoundEvent, SoundEvent> STAR_WHISTLE = reg("star_whistle");
    public static final DeferredHolder<SoundEvent, SoundEvent> THUNDER_FAR = reg("thunder_far");
    public static final DeferredHolder<SoundEvent, SoundEvent> WAVE_RUMBLE = reg("wave_rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> AXLE_SNAP = reg("axle_snap");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOOD_IMPACT = reg("wood_impact");
    public static final DeferredHolder<SoundEvent, SoundEvent> CANVAS_FLAP = reg("canvas_flap");
    public static final DeferredHolder<SoundEvent, SoundEvent> AXLE_CREAK = reg("axle_creak");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOOF_L = reg("hoof_l");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOOF_R = reg("hoof_r");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_SCRATCH = reg("crawler_scratch");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRYSTAL_TINKLE = reg("crystal_tinkle");
    public static final DeferredHolder<SoundEvent, SoundEvent> GRAVEL_BURST = reg("gravel_burst");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_WARN = reg("crawler_warn");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAWLER_CHARGE_HIT = reg("crawler_charge_hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEVOURER_STEP = reg("devourer_step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ROOT_SNAP = reg("root_snap");
    public static final DeferredHolder<SoundEvent, SoundEvent> SLAB_FALL = reg("slab_fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEVOURER_INHALE = reg("devourer_inhale");
    public static final DeferredHolder<SoundEvent, SoundEvent> CLAW_WHOOSH = reg("claw_whoosh");
    public static final DeferredHolder<SoundEvent, SoundEvent> GROUND_SLAM = reg("ground_slam");
    public static final DeferredHolder<SoundEvent, SoundEvent> PILLAR_HIT = reg("pillar_hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> PULSE_MUFFLED = reg("pulse_muffled");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEATH_ECHO = reg("death_echo");
    public static final DeferredHolder<SoundEvent, SoundEvent> ROAR_FULL = reg("roar_full");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRICKET = reg("cricket");
    // 0.7.2 (doc 017): a viagem sem falas
    public static final DeferredHolder<SoundEvent, SoundEvent> ROAD_STRINGS = reg("road_strings");
    public static final DeferredHolder<SoundEvent, SoundEvent> TENSE_STRINGS = reg("tense_strings");
    public static final DeferredHolder<SoundEvent, SoundEvent> BIRD_CALL = reg("bird_call");
    public static final DeferredHolder<SoundEvent, SoundEvent> BIRDS_FLEE = reg("birds_flee");
    public static final DeferredHolder<SoundEvent, SoundEvent> HIGH_WIND = reg("high_wind");
    /** 0.9.0: vozes distantes da praça de Havenfall. */
    public static final DeferredHolder<SoundEvent, SoundEvent> CITY_MURMUR = reg("city_murmur");

    /** 0.9.1: a oportunidade do golpe de apoio. */
    public static final DeferredHolder<SoundEvent, SoundEvent> SUPPORT_READY = reg("support_ready");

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
