package com.ohm.client.render;

import com.ohm.OhmMod;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * 0.10.17 (orientação 036): física parcial das juntas de quem apanha. O golpe empurra o tronco, preso por molas amortecidas; cabeça e membros são
 * outras molas, puxadas pela aceleração do tronco e do próprio corpo no mundo, e por isso chegam depois e passam do ponto. Tudo soma sobre a pose
 * animada deste quadro, que o modelo refaz sempre: nada se acumula. Posição, colisão e altura continuam do servidor.
 *
 * <p>Espécie nova: um método no fim do modelo que leia {@link #of} e diga o que cada junta faz com os números (graus já em radianos).</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Joints {
    /** Tronco: giro, para a frente ou para trás, para o lado, e compressão (1 cheia, negativa estica). Cabeça: idem, atrasada. Membros: pêndulo. */
    public static final int TWIST = 0, PITCH = 1, ROLL = 2, PRESS = 3, HEAD_PITCH = 4, HEAD_YAW = 5, LIMB_PITCH = 6, LIMB_ROLL = 7;
    private static final int N = 8;
    /** Frequência (radianos por tick) e amortecimento de cada mola; o limite em que a junta para. */
    private static final float[] FREQ = {0.50f, 0.50f, 0.46f, 0.62f, 0.36f, 0.36f, 0.42f, 0.42f}, DAMP = {0.34f, 0.36f, 0.36f, 0.55f, 0.26f, 0.26f, 0.22f, 0.22f},
            MOST = {0.62f, 0.46f, 0.38f, 1.15f, 0.60f, 0.60f, 0.75f, 0.75f};
    private static final float STEP = 0.25f, DEG = Mth.DEG_TO_RAD;
    private static final int CROWD = 24;
    /** Quanto dura a recuperação depois do chão (ticks), e quanto o corpo e a cabeça ficam baixos nela. O corpo se firma primeiro, a cabeça sobe por último. */
    private static final int SETTLE = 22;
    private static final float LOW = 0.55f, BOWED = 0.30f;

    private static final class Body {
        final float[] x = new float[N], v = new float[N], out = new float[N];
        final float mass;
        double at = -1, seen;
        int tick = -1, slam, struck = -100;
        Vec3 speed = Vec3.ZERO;
        float pushF, pushL, pushY;
        Body(float mass) { this.mass = mass; }
    }

    private static final Map<Integer, Body> all = new HashMap<>();

    private Joints() {}

    /** O modelo desta criatura tem juntas que respondem? Nela a inclinação do corpo inteiro ({@link Flinch}) é só um resto. */
    static boolean jointed(LivingEntity e) { return e instanceof com.ohm.entity.Garca || e instanceof com.ohm.entity.Javali || e instanceof com.ohm.entity.Rastejante || e instanceof com.ohm.entity.Dorso || e instanceof com.ohm.entity.QuebraRodas || e instanceof com.ohm.entity.Badalo || e instanceof com.ohm.entity.Iven || e instanceof com.ohm.entity.Ezran || e instanceof com.ohm.entity.Devorador; }

    /** Dano confirmado. @param manner 0 corte, 1 peso, 2 estocada; +4 lança, +8 queda @param high onde pegou: −1 nos pés, 1 na cabeça (0.10.20) */
    static void hit(int id, Vec3 way, float hard, int mass, int manner, float high) {
        var level = Minecraft.getInstance().level;
        if (level == null || !(level.getEntity(id) instanceof LivingEntity e) || !jointed(e) || !Float.isFinite(hard)) return;
        double now = level.getGameTime();
        all.entrySet().removeIf(b -> now - b.getValue().seen > 40 || level.getEntity(b.getKey()) == null);
        Body b = all.get(id);
        if (b == null) {
            if (all.size() >= CROWD) return;
            all.put(id, b = new Body(mass == 0 ? 1 : mass == 1 ? 0.68f : 0.35f));
            b.at = now;
        }
        b.seen = now;
        b.struck = e.tickCount;
        // Do mundo para o corpo dela: para a frente, para a esquerda dela, para cima.
        float yaw = e.yBodyRot * DEG;
        float f = (float) (-Mth.sin(yaw) * way.x + Mth.cos(yaw) * way.z), l = (float) (Mth.cos(yaw) * way.x + Mth.sin(yaw) * way.z), h = Mth.clamp(hard, 0, 1.2f) * b.mass;
        float face = f <= 0 ? 1 : -1; // golpeada pela frente ou pelas costas: a mesma direção torce para lados contrários
        if ((manner & 8) != 0) { // o chão: comprime uma vez e assenta, sem quicar
            b.slam = SETTLE;
            kick(b, PRESS, 1.25f * h);
            kick(b, HEAD_PITCH, 24 * DEG * h);
            kick(b, LIMB_PITCH, 34 * DEG * h);
            kick(b, ROLL, 7 * DEG * l * h);
            return;
        }
        if ((manner & 4) != 0) { // o lançamento: estica o corpo antes de ele subir, e o resto fica para baixo
            kick(b, PRESS, -0.75f * h);
            kick(b, PITCH, 9 * DEG * f * h);
            kick(b, HEAD_PITCH, 26 * DEG * h);
            kick(b, LIMB_PITCH, 30 * DEG * h);
            return;
        }
        // Em cima, a cabeça leva o tranco e o tronco dobra; embaixo, as pernas falham e o corpo desce de um lado.
        if (high > 0.2f) { kick(b, HEAD_YAW, -22 * DEG * l * face * h * high); kick(b, HEAD_PITCH, 16 * DEG * f * h * high); }
        else if (high < -0.2f) { kick(b, LIMB_ROLL, 24 * DEG * l * h * -high); kick(b, LIMB_PITCH, 18 * DEG * f * h * -high); }
        float low = Math.max(0, -high);
        switch (manner & 3) {
            case 1 -> { // peso: tronco e pernas cedem, cabeça e membros recuam depois
                kick(b, PRESS, (1.0f + 0.3f * low) * h);
                kick(b, PITCH, 17 * DEG * f * h);
                kick(b, ROLL, (11 + 6 * low) * DEG * l * h);
                kick(b, TWIST, -8 * DEG * l * face * h);
            }
            case 2 -> { // estocada: recuo estreito no eixo, quase sem giro; as patas de trás seguram
                kick(b, PITCH, 20 * DEG * f * h);
                kick(b, PRESS, 0.3f * h);
                kick(b, HEAD_PITCH, -12 * DEG * f * h);
            }
            default -> { // corte: torce com a lâmina, o ombro cede e o corpo volta pelo outro lado
                kick(b, TWIST, -27 * DEG * l * face * h);
                kick(b, ROLL, (13 + 6 * low) * DEG * l * h);
                kick(b, PITCH, 6 * DEG * f * h);
                kick(b, PRESS, 0.22f * h);
            }
        }
    }

    /** Velocidade que leva a mola perto de {@code peak}. O golpe seguinte redireciona o corpo em vez de somar sem fim. */
    private static void kick(Body b, int i, float peak) { b.v[i] = b.v[i] * 0.35f + peak * FREQ[i] * 1.45f; }

    /** Quanto cada junta se desvia neste quadro, ou null. O vetor é reaproveitado: leia e use na hora. */
    static float[] of(LivingEntity e, float pt) {
        if (all.isEmpty()) return null;
        Body b = all.get(e.getId());
        if (b == null) return null;
        double now = e.level().getGameTime() + (double) pt;
        if (b.tick != e.tickCount) motion(b, e);
        float dt = (float) Mth.clamp(now - b.at, 0, 4);
        if (dt > 0) {
            b.at = now;
            if (Impact.stopped() && e.tickCount - b.struck <= 2) dt = 0; // preso junto com a arma; cede quando ela solta
            for (float left = dt; left > 1e-4f; left -= STEP) step(b, Math.min(STEP, left));
        }
        b.seen = now;
        float loud = 0;
        for (int i = 0; i < N; i++) { b.out[i] = b.x[i]; loud = Math.max(loud, Math.abs(b.x[i]) + Math.abs(b.v[i]) * 2); }
        if (loud < 0.004f && b.slam <= 0 && !com.ohm.client.Airborne.active()) { all.remove(e.getId()); return null; }
        return b.out;
    }

    /** Uma vez por tick: o tranco do corpo no mundo, nos eixos dela. É ele que faz os membros sobrarem quando o voo muda de sentido. */
    private static void motion(Body b, LivingEntity e) {
        Vec3 speed = new Vec3(e.getX() - e.xo, e.getY() - e.yo, e.getZ() - e.zo), a = speed.subtract(b.speed);
        boolean first = b.tick < 0;
        b.tick = e.tickCount;
        b.speed = speed;
        if (b.slam > 0) b.slam--;
        if (first || a.lengthSqr() > 9) { b.pushF = b.pushL = b.pushY = 0; return; }
        float yaw = e.yBodyRot * DEG;
        b.pushF = Mth.clamp((float) (-Mth.sin(yaw) * a.x + Mth.cos(yaw) * a.z), -0.5f, 0.5f);
        b.pushL = Mth.clamp((float) (Mth.cos(yaw) * a.x + Mth.sin(yaw) * a.z), -0.5f, 0.5f);
        b.pushY = Mth.clamp((float) a.y, -0.6f, 0.6f);
    }

    private static void step(Body b, float dt) {
        float ap = 0, at = 0, ar = 0;
        for (int i = 0; i < N; i++) {
            float w = FREQ[i] * (0.8f + 0.2f * b.mass), z = b.slam > 0 && i == PRESS ? 1 : DAMP[i] + (1 - b.mass) * 0.18f; // pesado: mais lento e assenta antes
            float rest = b.slam <= 0 ? 0 : i == PRESS ? LOW * b.mass * Mth.clamp((b.slam - 8) / 6f, 0, 1) : i == HEAD_PITCH ? BOWED * b.mass * Mth.clamp(b.slam / 7f, 0, 1) : 0; // no chão, para onde as molas voltam é mais baixo
            float force = -w * w * (b.x[i] - rest) - 2 * z * w * b.v[i];
            switch (i) {
                case HEAD_PITCH -> force -= 0.85f * ap - 0.10f * b.pushF * b.mass + 0.07f * b.pushY * b.mass;
                case HEAD_YAW -> force -= 0.85f * at;
                case LIMB_PITCH -> force -= 0.70f * ap - 0.14f * b.pushF * b.mass - 0.16f * b.pushY * b.mass;
                case LIMB_ROLL -> force -= 0.70f * ar + 0.14f * b.pushL * b.mass;
                default -> { }
            }
            if (i == PITCH) ap = force;
            if (i == TWIST) at = force;
            if (i == ROLL) ar = force;
            b.v[i] = Mth.clamp(b.v[i] + force * dt, -MOST[i], MOST[i]);
            b.x[i] += b.v[i] * dt;
            if (Math.abs(b.x[i]) > MOST[i]) { b.x[i] = Math.signum(b.x[i]) * MOST[i]; b.v[i] *= -0.15f; } // fim de curso da junta
        }
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { all.clear(); }
}
