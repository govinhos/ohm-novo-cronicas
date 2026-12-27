package com.ohm.entity;

import com.ohm.combat.Cue;
import com.ohm.registry.OhmSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * 0.10.32 (orientação 051): o que a segunda fase do {@link Iven} deixa para depois. O <b>fio</b> é um corte que ficou no ar e se fecha mais tarde; a <b>Quinta</b> é o
 * véu dele repetindo, de outro lugar, a última sequência. Os dois se aparam no instante do contato, e nenhum deles cai junto com um golpe da mão dele.
 *
 * <p>Um retrato só vai ao cliente a cada mudança, com o relógio daqui; os dois lados contam o mesmo tempo.</p>
 */
public final class Contratempo {
    /** Ticks do aviso de um fio, espaço entre dois fechamentos, espera antes do último do fôlego e o máximo de fios no ar. */
    public static final int CLOSE = 14, GAP = 9, LAST_GAP = 24;
    private static final int MOST = 7;
    /** Meia largura que fere em volta da linha. */
    private static final double HALF = 0.75;
    /** Quinta: subida do pano, folga a mais no preparo de cada golpe, contato, volta, alcance e meia abertura. */
    public static final int RISE = 12;
    private static final int SLOW = 5, HIT = 3, BACK = 7;
    private static final double REACH = 2.9, CONE = 65;

    /** @param due tick em que fecha, ou −1 se ainda espera a vez */
    public record Fio(Vec3 a, Vec3 b, int from, int due, boolean last) {}
    /** @param born tick em que este golpe começou a armar; @param prep ticks até o contato */
    public record Quinta(Vec3 at, float yaw, int attack, int born, int prep) {}

    private final Iven own;
    private final List<Fio> fios = new ArrayList<>();
    private Quinta quinta;
    private int clock, zero, shut = -99;
    private boolean fresh;
    private final List<Integer> steps = new ArrayList<>();
    private ServerPlayer mark;

    Contratempo(Iven own) { this.own = own; }

    // ------------------------------------------------------------------ servidor
    void lay(Vec3 a, Vec3 b, int wait, boolean last) {
        if (fios.size() >= MOST) return;
        fios.add(new Fio(a, b, clock + wait, -1, last));
        fresh = true;
    }

    void clear() {
        if (!fios.isEmpty() || quinta != null) fresh = true;
        fios.clear();
        steps.clear();
        quinta = null;
    }

    boolean closing() { for (Fio f : fios) if (f.due >= 0) return true; return false; }
    boolean finale() { for (Fio f : fios) if (f.last) return true; return false; }
    boolean any() { return !fios.isEmpty(); }
    boolean out() { return quinta != null; }

    /** O véu se levanta atrás de {@code p} e repete {@code moves}. */
    void call(ServerPlayer p, List<Integer> moves) {
        if (out() || moves.isEmpty()) return;
        mark = p;
        steps.addAll(moves);
        step(RISE);
    }

    private void step(int more) {
        if (steps.isEmpty() || mark == null || !mark.isAlive() || mark.isSpectator()) { fold(); return; }
        int a = steps.remove(0);
        Vec3 to = mark.position(), off = quinta == null ? to.subtract(own.position()).multiply(1, 0, 1) : quinta.at.subtract(to).multiply(1, 0, 1);
        off = off.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : off.normalize();
        if (a == Iven.SPIN) off = off.scale(-1);
        Vec3 at = to.add(off.scale(2));
        // sem lugar atrás da pessoa, ele aparece ao lado
        if (!own.level().noCollision(AABB.ofSize(at.add(0, 1.1, 0), 0.6, 1.9, 0.6))) at = to.add(-off.z * 2, 0, off.x * 2);
        Vec3 d = to.subtract(at);
        quinta = new Quinta(at, (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90, a, clock, own.beat(a).prep() + SLOW + more);
        sound("iven_pano", at, 1.6f, 1.15f);
        fresh = true;
    }

    private void fold() {
        if (quinta != null) sound("iven_pano", quinta.at, 1.4f, 0.8f);
        quinta = null;
        steps.clear();
        fresh = true;
    }

    /** Um tick. {@code calm}: nenhum golpe da mão dele cai nos próximos ticks, então um fio pode começar a se fechar. */
    void tick(ServerLevel lvl, boolean calm) {
        clock++;
        if (quinta != null) {
            int age = clock - quinta.born, left = quinta.prep - age;
            if (left == 8) lvl.playSound(null, quinta.at.x, quinta.at.y, quinta.at.z, OhmSounds.CRAWLER_CLICK.get(), SoundSource.HOSTILE, 1.8f, 1.35f);
            if (left == 0 && cut(lvl)) { fold(); return; }
            if (left <= -HIT - BACK) step(0);
        }
        for (int i = 0; i < fios.size(); i++) {
            Fio f = fios.get(i);
            if (f.due < 0) {
                if (!calm || quinta != null || clock < f.from || clock - shut < (f.last ? LAST_GAP : GAP)) break; // um de cada vez, na ordem em que foram feitos
                fios.set(i, new Fio(f.a, f.b, clock, clock + CLOSE, f.last));
                shut = clock;
                fresh = true;
                break;
            }
            if (f.due - clock == 8) lvl.playSound(null, f.a.x, f.a.y, f.a.z, OhmSounds.CRAWLER_CLICK.get(), SoundSource.HOSTILE, 1.4f, 1.7f);
            if (clock < f.due) continue;
            fios.remove(i--);
            fresh = true;
            close(lvl, f);
        }
    }

    private void close(ServerLevel lvl, Fio f) {
        sound("iven_corte", f.a.lerp(f.b, 0.5), 1.8f, 1.25f);
        Vec3 d = f.b.subtract(f.a).multiply(1, 0, 1);
        double len = d.length();
        d = d.normalize();
        boolean met = false;
        for (LivingEntity e : lvl.getEntitiesOfClass(LivingEntity.class, new AABB(f.a, f.b).inflate(1.5, 1.6, 1.5), own::prey)) {
            Vec3 at = e.position().subtract(f.a);
            double along = at.dot(d);
            if (along < -0.2 || along > len + 0.2 || Math.abs(at.x * -d.z + at.z * d.x) > HALF + e.getBbWidth() / 2) continue;
            met |= own.thread(e, f.last);
        }
        if (f.last && met) own.answered();
    }

    /** O contato da Quinta. Verdadeiro se alguém a aparou: o pano se desfaz ali. */
    private boolean cut(ServerLevel lvl) {
        Vec3 way = Cue.dir(quinta.yaw);
        sound("iven_corte", quinta.at, 1.7f, 0.9f);
        com.ohm.combat.WeaponFx.boss(lvl, BossScene.CUT, quinta.at.add(0, 1.15, 0), way.add(0, quinta.attack == Iven.BACKHAND ? -0.5 : 0.6, 0), REACH);
        boolean met = false;
        for (LivingEntity e : lvl.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(quinta.at.add(0, 1, 0), REACH * 2 + 1, 3, REACH * 2 + 1), own::prey)) {
            Vec3 to = e.position().subtract(quinta.at).multiply(1, 0, 1);
            if (to.length() > REACH + e.getBbWidth() / 2 || to.lengthSqr() > 0.2 && to.normalize().dot(way) < Math.cos(Math.toRadians(CONE))) continue;
            met |= own.fifth(e, quinta.at);
        }
        return met;
    }

    private void sound(String name, Vec3 at, float volume, float pitch) { own.level().playSound(null, at.x, at.y, at.z, OhmSounds.extra(name), SoundSource.HOSTILE, volume, pitch); }

    // ------------------------------------------------------------------ retrato
    CompoundTag news() {
        if (!fresh) return null;
        fresh = false;
        CompoundTag t = new CompoundTag();
        t.putInt("t", clock);
        ListTag l = new ListTag();
        for (Fio f : fios) {
            CompoundTag q = new CompoundTag();
            put(q, "a", f.a);
            put(q, "b", f.b);
            q.putInt("f", f.from);
            q.putInt("d", f.due);
            q.putBoolean("u", f.last);
            l.add(q);
        }
        t.put("l", l);
        if (quinta != null) {
            CompoundTag q = new CompoundTag();
            put(q, "a", quinta.at);
            q.putFloat("y", quinta.yaw);
            q.putInt("k", quinta.attack);
            q.putInt("b", quinta.born);
            q.putInt("p", quinta.prep);
            t.put("q", q);
        }
        return t;
    }

    void read(CompoundTag t, int now) {
        fios.clear();
        zero = now - t.getInt("t");
        for (Tag g : t.getList("l", Tag.TAG_COMPOUND)) {
            CompoundTag q = (CompoundTag) g;
            fios.add(new Fio(get(q, "a"), get(q, "b"), q.getInt("f"), q.getInt("d"), q.getBoolean("u")));
        }
        CompoundTag q = t.getCompound("q");
        quinta = q.isEmpty() ? null : new Quinta(get(q, "a"), q.getFloat("y"), q.getInt("k"), q.getInt("b"), q.getInt("p"));
    }

    private static void put(CompoundTag q, String k, Vec3 v) { q.putDouble(k + "x", v.x); q.putDouble(k + "y", v.y); q.putDouble(k + "z", v.z); }
    private static Vec3 get(CompoundTag q, String k) { return new Vec3(q.getDouble(k + "x"), q.getDouble(k + "y"), q.getDouble(k + "z")); }

    // ------------------------------------------------------------------ cliente
    public List<Fio> fios() { return fios; }
    public Quinta quinta() { return quinta; }
    /** Relógio do servidor, visto daqui. */
    public float now(float tick) { return tick - zero; }
    /** Trecho do golpe da Quinta: {0 preparo, 1 contato ou 2 volta, parte}. */
    public float[] beat(float tick) {
        float age = now(tick) - quinta.born;
        return age < quinta.prep ? new float[] {0, Math.max(0, age / quinta.prep)} : age < quinta.prep + HIT ? new float[] {1, (age - quinta.prep) / HIT} : new float[] {2, Math.min(1, (age - quinta.prep - HIT) / 14f)};
    }
}
