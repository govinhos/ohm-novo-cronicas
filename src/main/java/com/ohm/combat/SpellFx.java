package com.ohm.combat;

import com.ohm.net.Payloads;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 0.10.3 (doc 025 §5): o servidor diz o que a magia fez e onde; o desenho em malha é do cliente
 * ({@code client/render/SpellMarks}), e por isso a opção de partículas do jogo não o apaga. Um aviso por acontecimento:
 * o contato só sai quando o dano foi decidido, nunca antes.
 */
public final class SpellFx {
    /** Dados de cada tipo, na ordem em que viajam. */
    public static final int
            SPARK = 0,   // ponta xyz, fim xyz, acertou
            PAGE = 1,    // saída xyz, direção xyz, desvio xyz, alcance, ticks
            PRISM = 2,   // cristal xyz, ponta xyz, fim xyz (prévia; repetida enquanto mira)
            BEAM = 3,    // ponta xyz, cristal xyz, fim xyz, dobrou, acertou
            PLACE = 4,   // chão xyz, raio (prévia do selo)
            SEAL = 5,    // chão xyz, raio, ticks até armar, ticks de vida
            FOLD = 6,    // chão xyz, raio, frente xz, ticks até fechar
            LINE = 7,    // a xyz, b xyz, ticks de vida
            CUT = 8,     // lugar xyz, tamanho (contato da folha)
            SHARD = 9,   // lugar xyz, tamanho (contato do vidro)
            FADE = 10,   // lugar xyz, 0 vidro ou 1 papel (não acertou, ou foi desfeito)
            END = 11;    // apaga o desenho com este número

    /** Alcance do aviso, em blocos. */
    private static final double RANGE = 56;
    private static int seq;

    private SpellFx() {}

    static int next() { return ++seq; }

    /** Quem mira tem um número só: a prévia nova substitui a anterior. */
    static int preview(net.minecraft.world.entity.Entity who) { return -1 - who.getId(); }

    /** Vec3 e números viram a lista de inteiros que viaja. */
    static int[] bits(Object... data) {
        int n = 0;
        for (Object o : data) n += o instanceof Vec3 ? 3 : 1;
        int[] v = new int[n];
        int i = 0;
        for (Object o : data) {
            if (o instanceof Vec3 p) {
                v[i++] = Float.floatToRawIntBits((float) p.x);
                v[i++] = Float.floatToRawIntBits((float) p.y);
                v[i++] = Float.floatToRawIntBits((float) p.z);
            } else v[i++] = Float.floatToRawIntBits(((Number) o).floatValue());
        }
        return v;
    }

    static void send(ServerLevel lvl, Vec3 at, int kind, int id, Object... data) {
        CompoundTag t = new CompoundTag();
        t.putInt("k", kind);
        t.putInt("i", id);
        t.putIntArray("v", bits(data));
        PacketDistributor.sendToPlayersNear(lvl, null, at.x, at.y, at.z, RANGE, new Payloads.State("feitico", t));
    }
}
