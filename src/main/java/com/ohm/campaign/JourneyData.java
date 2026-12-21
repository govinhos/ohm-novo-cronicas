package com.ohm.campaign;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Progresso pessoal no Capítulo Zero. Estágios grossos + marcos idempotentes (bits).
 * Persistido no jogador; o servidor é a única fonte de verdade.
 */
public record JourneyData(int stage, int flags, int version) {
    public static final int VERSION = 1;

    // Estágios
    public static final int NONE = 0, CREATION = 1, RIDE = 2, FREE = 3, END = 4;

    // Marcos
    public static final int F_OPENING_SEEN = 1, F_TALKED_TESSA = 1 << 1, F_GOT_SWORD = 1 << 2, F_CRAWLER_AWAKE = 1 << 3,
            F_CRAWLER_DEFEATED = 1 << 4, F_CRAWLER_EVADED = 1 << 5, F_CLEARING = 1 << 6, F_HALE = 1 << 7,
            F_BOSS_INTRO = 1 << 8, F_USED_TECHNIQUE = 1 << 9, F_SKIPPED_RIDE = 1 << 10, F_HINT_SNEAK = 1 << 11,
            F_BOSS_FIGHT = 1 << 12, F_BOSS_DEFEATED = 1 << 13, F_HAVENFALL = 1 << 14, F_GATE_WARNED = 1 << 15,
            // 0.4.0: caminho com pistas, fuga, bloqueio da curva, reencontro e resgate opcional
            F_PATH_CLUES = 1 << 16, F_FLEE = 1 << 17, F_BLOCK = 1 << 18, F_BLOCK_DONE = 1 << 19, F_REUNION = 1 << 20,
            F_RESCUED = 1 << 21, F_CITY_DONE = 1 << 22, F_WRECK_MARKED = 1 << 23,
            // 0.5.3: a fala do Núcleo foi lida até o fim
            F_CORE_HEARD = 1 << 24,
            // 0.6.2 (doc 008 §4): ferido deixado para trás, chamada de Tessa, perguntas opcionais, grilos de volta
            F_INJURED_LEFT = 1 << 25, F_TESSA_CALLED = 1 << 26, F_ASKED_TESSA = 1 << 27, F_ASKED_TESS = 1 << 28,
            F_TESS_CRICKETS = 1 << 29,
            F_TESS_WAVED = 1 << 30; // 0.6.4: Tess acenou e chamou da última curva (uma vez)

    public static final JourneyData EMPTY = new JourneyData(NONE, 0, VERSION);

    public static final Codec<JourneyData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("stage").forGetter(JourneyData::stage),
            Codec.INT.fieldOf("flags").forGetter(JourneyData::flags),
            Codec.INT.optionalFieldOf("version", VERSION).forGetter(JourneyData::version)
    ).apply(i, JourneyData::new));

    public static final StreamCodec<ByteBuf, JourneyData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, JourneyData::stage,
            ByteBufCodecs.VAR_INT, JourneyData::flags,
            ByteBufCodecs.VAR_INT, JourneyData::version,
            JourneyData::new);

    public boolean has(int f) {
        return (flags & f) != 0;
    }

    public JourneyData with(int f) {
        return new JourneyData(stage, flags | f, version);
    }

    public JourneyData without(int f) {
        return new JourneyData(stage, flags & ~f, version);
    }

    public JourneyData stage(int s) {
        return new JourneyData(s, flags, version);
    }

    public boolean crawlerResolved() {
        return has(F_BLOCK_DONE) || has(F_CRAWLER_DEFEATED) || has(F_CRAWLER_EVADED);
    }

    /** Chave de texto do objetivo atual (derivado do estado, nunca guardado). */
    public String objectiveKey() {
        if (stage < FREE) {
            return "";
        }
        if (stage == END) {
            return "ohm.obj.fim";
        }
        if (!has(F_TALKED_TESSA)) {
            return "ohm.obj.tessa";
        }
        if (!has(F_GOT_SWORD)) {
            return "ohm.obj.bau";
        }
        if (!crawlerResolved()) {
            return has(F_BLOCK) ? "ohm.obj.rastejante" : has(F_PATH_CLUES) ? "ohm.obj.pistas" : "ohm.obj.luz";
        }
        if (!has(F_CLEARING)) {
            return "ohm.obj.clareira";
        }
        if (!has(F_BOSS_INTRO)) {
            return has(F_REUNION) ? "" : "ohm.obj.tess";
        }
        if (!has(F_BOSS_DEFEATED)) {
            return "ohm.obj.devorador";
        }
        return "ohm.obj.havenfall";
    }
}
