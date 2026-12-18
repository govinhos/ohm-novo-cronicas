package com.ohm.profile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.List;

/**
 * Perfil do viajante (D-041: identidade, povo, origem, antecedente, predisposição, motivação).
 * Valores são índices em {@link Catalog}; o servidor valida tudo com {@link #sanitized()}.
 */
public record OhmProfile(String name, List<Integer> v, boolean confirmed) {
    // Índices de v
    public static final int PRESENTATION = 0, RACE = 1, HEIGHT = 2, BUILD = 3, SKIN = 4, EYES = 5, HAIR = 6, HAIR_COLOR = 7,
            BEARD = 8, MARKS = 9, CLOTH = 10, ACCENT = 11, ORIGIN = 12, BACKGROUND = 13, PREDISPOSITION = 14, MOTIVATION = 15,
            FEATURE = 16, CLOAK = 17;
    public static final int SIZE = 18;

    public static final OhmProfile DEFAULT = new OhmProfile("Viajante",
            List.of(0, 0, 2, 1, 2, 0, 1, 1, 0, 0, 0, 0, 0, 0, 3, 0, 0, 1), false);

    public static final Codec<OhmProfile> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("name").forGetter(OhmProfile::name),
            Codec.INT.listOf().fieldOf("v").forGetter(OhmProfile::v),
            Codec.BOOL.fieldOf("confirmed").forGetter(OhmProfile::confirmed)
    ).apply(i, OhmProfile::new));

    public static final StreamCodec<ByteBuf, OhmProfile> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(32), OhmProfile::name,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(64)), OhmProfile::v,
            ByteBufCodecs.BOOL, OhmProfile::confirmed,
            OhmProfile::new);

    public int get(int idx) {
        return idx < v.size() ? v.get(idx) : DEFAULT.v.get(idx);
    }

    public OhmProfile with(int idx, int value) {
        List<Integer> n = new ArrayList<>(padded());
        n.set(idx, value);
        return new OhmProfile(name, List.copyOf(n), confirmed);
    }

    public OhmProfile withName(String n) {
        return new OhmProfile(n, v, confirmed);
    }

    public OhmProfile asConfirmed() {
        return new OhmProfile(name, v, true);
    }

    private List<Integer> padded() {
        List<Integer> n = new ArrayList<>(v);
        while (n.size() < SIZE) {
            n.add(DEFAULT.v.get(n.size()));
        }
        return n.subList(0, SIZE);
    }

    public Race race() {
        return Race.values()[Math.floorMod(get(RACE), Race.values().length)];
    }

    /** Recorta cada índice ao catálogo; nome sem códigos de formatação, até 16 caracteres. */
    public OhmProfile sanitized() {
        List<Integer> n = new ArrayList<>(padded());
        for (int i = 0; i < SIZE; i++) {
            int count = Catalog.optionCount(i, Race.values()[Math.floorMod(n.get(RACE), Race.values().length)]);
            n.set(i, Math.floorMod(n.get(i), Math.max(1, count)));
        }
        String clean = name == null ? "" : name.replaceAll("§.", "").replaceAll("[^\\p{L}\\p{N} '\\-]", "").trim();
        if (clean.length() > 16) {
            clean = clean.substring(0, 16);
        }
        if (clean.isEmpty()) {
            clean = "Viajante";
        }
        return new OhmProfile(clean, List.copyOf(n), confirmed);
    }

    public int hashKey() {
        return name.hashCode() * 31 + padded().hashCode();
    }
}
