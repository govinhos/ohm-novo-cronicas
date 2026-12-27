package com.ohm.client.sky;

import com.ohm.campaign.City;
import com.ohm.campaign.Havenfall;
import com.ohm.client.ClientGuild;
import com.ohm.client.ClientState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Luz de Havenfall (0.9.0): quatro momentos contados do início da Q01, com a mesma conta da rotina dos moradores
 * ({@link City#phase}). Vale só perto da cidade e se apaga na estrada: Eldhollow continua na noite dela. É cor de céu e
 * de luz, sem mexer na hora do mundo nem em bloco nenhum.
 */
public final class CityLight {
    /** Meio e virada de cada momento, a cada 3.000 ticks: claridade e calor (amanhecer, dia, tarde, noite). */
    private static final float[] BRIGHT = {0.30f, 0.62f, 0.90f, 1.00f, 0.80f, 0.42f, 0.12f, 0.04f}, WARM = {0.75f, 0.85f, 0.35f, 0.15f, 0.55f, 1.00f, 0.45f, 0.20f};
    private static float day, warm;

    private CityLight() {}

    /** Uma vez por quadro, no desenho do céu. */
    public static void update(ClientLevel level, Vec3 eye, float partial) {
        if (!ClientGuild.guild().contains("origem") || !ClientState.inCampaign() || ClientGuild.inYard()) { day = 0; return; }
        long origin = ClientGuild.guild().getLong("origem");
        if (origin < 0) { day = 0; return; }
        double x0 = Havenfall.gateX(), x1 = Havenfall.farX();
        double out = Math.max(0, Math.max(x0 - eye.x, eye.x - x1)) + Math.max(0, Math.abs(eye.z - Havenfall.cz()) - 60);
        float near = Mth.clamp(1 - (float) out / 90f, 0, 1);
        near = near * near * (3 - 2 * near);
        float t = (Math.floorMod(level.getGameTime() - origin, City.PHASE_TICKS * 4L) + partial) / (City.PHASE_TICKS / 2f);
        int i = (int) t & 7, j = i + 1 & 7;
        float k = t - (int) t;
        day = Mth.lerp(k, BRIGHT[i], BRIGHT[j]) * near;
        warm = Mth.lerp(k, WARM[i], WARM[j]);
    }

    public static float day() { return day; }
    public static float stars() { return Mth.clamp(1 - day * 1.6f, 0, 1); }

    private static Vec3 mix(float r, float g, float b, float dr, float dg, float db) {
        return new Vec3(Mth.lerp(day, r, dr), Mth.lerp(day, g, dg), Mth.lerp(day, b, db));
    }

    public static Vec3 horizon(float r, float g, float b) { return com.ohm.client.cinema.BossStage.sky(mix(r, g, b, Mth.lerp(warm, 0.66f, 0.93f), Mth.lerp(warm, 0.74f, 0.62f), Mth.lerp(warm, 0.82f, 0.44f)), true); }
    public static Vec3 zenith(float r, float g, float b) { return com.ohm.client.cinema.BossStage.sky(mix(r, g, b, Mth.lerp(warm, 0.30f, 0.33f), Mth.lerp(warm, 0.46f, 0.38f), Mth.lerp(warm, 0.70f, 0.56f)), false); }

    /** Soma luz do céu proporcional à claridade do lugar (0 a 15): dentro de casa quem manda continua sendo a lanterna. */
    public static void lightmap(int sky, Vector3f c) {
        if (day <= 0.01f || sky <= 0) return;
        float s = sky / 15f, k = day * s * s * 0.72f;
        c.set(Math.min(1, c.x + k * (1 - c.x) * Mth.lerp(warm, 0.96f, 1.0f)), Math.min(1, c.y + k * (1 - c.y) * Mth.lerp(warm, 0.97f, 0.86f)), Math.min(1, c.z + k * (1 - c.z) * Mth.lerp(warm, 1.0f, 0.68f)));
    }
}
