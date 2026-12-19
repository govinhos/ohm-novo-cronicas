package com.ohm.client.fx;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * Som que acompanha um ponto do mundo enquanto toca (doc GPT 006, seção 4).
 *
 * <p>Usado pelo assobio da estrela: o núcleo está a mais de cem blocos, então o som é colocado a
 * {@code near} blocos da câmera NA DIREÇÃO do ponto — o jogador ouve de onde ele vem sem que a
 * distância real o apague. Para quando a condição {@code alive} cai (pular, morrer, sair da cena), e
 * {@link #stopAll()} corta todos de uma vez (reset/skip), para nenhum som contínuo sobrar.</p>
 */
public final class TrackedSound extends AbstractTickableSoundInstance {
    private static final List<TrackedSound> LIVE = new ArrayList<>();

    private final Supplier<Vec3> where;
    private final BooleanSupplier alive;
    private final double near;
    private final Supplier<Float> gain;

    private TrackedSound(SoundEvent ev, Supplier<Vec3> where, BooleanSupplier alive, double near, Supplier<Float> gain, float pitch) {
        super(ev, SoundSource.AMBIENT, RandomSource.create());
        this.where = where;
        this.alive = alive;
        this.near = near;
        this.gain = gain;
        this.pitch = pitch;
        this.attenuation = near > 0 ? SoundInstance.Attenuation.NONE : SoundInstance.Attenuation.LINEAR;
        this.looping = false;
        this.relative = false;
        move();
    }

    public static TrackedSound play(SoundEvent ev, Supplier<Vec3> where, BooleanSupplier alive, double near, Supplier<Float> gain, float pitch) {
        TrackedSound s = new TrackedSound(ev, where, alive, near, gain, pitch);
        LIVE.add(s);
        Minecraft.getInstance().getSoundManager().play(s);
        return s;
    }

    /** Corta todos os sons rastreados (pular a cena, morte, reset da luta). */
    public static void stopAll() {
        for (TrackedSound s : LIVE) s.stop();
        LIVE.clear();
    }

    private void move() {
        Vec3 p = where.get();
        if (p == null) return;
        if (near > 0) {
            Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            Vec3 d = p.subtract(cam);
            double len = d.length();
            p = len < 1e-3 ? cam : cam.add(d.scale(Math.min(near, len) / len));
        }
        this.x = p.x;
        this.y = p.y;
        this.z = p.z;
        Float g = gain.get();
        this.volume = g == null ? 1f : Math.max(0.001f, g);
    }

    @Override
    public void tick() {
        if (!alive.getAsBoolean() || where.get() == null) {
            stop();
            LIVE.remove(this);
            return;
        }
        move();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }
}
