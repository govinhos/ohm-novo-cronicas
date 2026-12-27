package com.ohm.entity;

import com.ohm.combat.Cue;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Pancadas marcadas no chão, cada uma com o próprio pavio (0.10.27). O chefe marca durante o golpe e segue lutando; elas caem sozinhas. O servidor manda a lista
 * inteira a cada marca nova, com o relógio dele, e os dois lados contam o mesmo tempo. Usada pelos {@link Colosso} e pelo {@link Devorador}.
 */
final class Saraiva {
    /** Ticks entre a marca e a pancada: dá para sair andando de quem está atento, nunca de quem está parado atirando. */
    static final int FUSE = 26;

    /** @param blow golpe que a marcou: só o servidor usa */
    record Drop(int id, Vec3 at, double r, int born, int due, int blow) {}

    private final List<Drop> live = new ArrayList<>();
    private int clock, seq;
    private boolean fresh;
    /** Cliente: tick da criatura em que o relógio do servidor era zero. */
    private int zero;

    void mark(Vec3 at, double r, int fuse) { mark(at, r, fuse, 0); }
    void mark(Vec3 at, double r, int fuse, int blow) {
        live.add(new Drop(seq = seq + 1 & 4095, at, r, clock, clock + fuse, blow));
        fresh = true;
    }

    void clear() { if (!live.isEmpty()) { live.clear(); fresh = true; } }
    boolean any() { return !live.isEmpty(); }

    /** Um tick no servidor: devolve o que cai agora. */
    List<Drop> tick() {
        clock++;
        if (live.isEmpty()) return List.of();
        List<Drop> now = new ArrayList<>();
        for (Drop d : live) if (clock >= d.due) now.add(d);
        live.removeAll(now); // o cliente some com elas sozinho, pelo prazo
        return now;
    }

    /** O retrato a enviar, ou nulo se nada mudou. */
    CompoundTag news() {
        if (!fresh) return null;
        fresh = false;
        CompoundTag t = new CompoundTag();
        t.putInt("t", clock);
        ListTag l = new ListTag();
        for (Drop d : live) {
            CompoundTag q = new CompoundTag();
            q.putInt("i", d.id);
            q.putDouble("x", d.at.x);
            q.putDouble("y", d.at.y);
            q.putDouble("z", d.at.z);
            q.putFloat("r", (float) d.r);
            q.putInt("b", d.born);
            q.putInt("d", d.due);
            l.add(q);
        }
        t.put("l", l);
        return t;
    }

    void read(CompoundTag t, int now) {
        live.clear();
        zero = now - t.getInt("t");
        for (Tag g : t.getList("l", Tag.TAG_COMPOUND)) {
            CompoundTag q = (CompoundTag) g;
            live.add(new Drop(q.getInt("i"), new Vec3(q.getDouble("x"), q.getDouble("y"), q.getDouble("z")), q.getFloat("r"), q.getInt("b"), q.getInt("d"), 0));
        }
    }

    void cues(List<Cue> to, int owner, float now) {
        for (Drop d : live) {
            float age = now - zero - d.born, contact = d.due - d.born;
            if (age >= 0 && age <= contact + 4) to.add(new Cue(-(owner * 4096 + d.id) - 1, Cue.Kind.AMBER_SPOT, age, contact, true, 0, d.at, d.r, 0, contact + 4));
        }
    }
}
