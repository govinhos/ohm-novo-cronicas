package com.ohm.client;

import com.ohm.OhmMod;
import com.ohm.client.render.WeaponMarks;
import com.ohm.combat.Sample;
import com.ohm.compat.EpicFightBridge;
import com.ohm.compat.EpicFightPose;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 0.10.22: foco leve, sem B nem Tab. O inimigo mais perto da mira vira o alvo do golpe: o corpo gira para ele do preparo ao contato e o avanço para
 * na distância da arma. A lente nunca é tocada; olhar para outro inimigo troca o foco no golpe seguinte, e olhar para longe o desfaz. A trava de B continua à parte e
 * passa na frente. Só no novo combate e com os pés no chão; no ar quem aponta é {@link Airborne}.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Focus {
    /** Alcance entre os corpos e meia abertura, em graus na horizontal, para entrar no foco; quem já está nele tem folga nos dois. */
    private static final double FAR = 6, CONE = 36, KEEP = 1.3;
    /** O que ficou mais alto que isto acima dos pés está no ar, à espera do salto: o chão o ignora. */
    private static final double HIGH = 2.4;
    /** Graus por tick que o corpo gira durante o golpe. */
    private static final float TURN = 32;

    private static LivingEntity on;
    private static float told = Float.NaN;
    /** Golpe em curso: do começo ao fim do contato o alvo é um só (0.10.23). */
    private static String during = "";
    /** O alvo deste golpe se perdeu (caiu, subiu ou sumiu atrás de algo): o corpo fica livre até o golpe acabar (0.10.24). */
    private static boolean lost;

    private Focus() {}

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!(event.getEntity() instanceof LocalPlayer p) || p != mc.player) return;
        if (!SampleInput.on() || Airborne.active() || !p.onGround() || !p.isAlive() || p.isPassenger() || EpicFightBridge.lockingOn()) { on = null; told = Float.NaN; during = ""; return; }
        EpicFightPose.Playing g = EpicFightPose.playing(p);
        boolean blow = g != null && Sample.own(g.clip()) && g.to() <= WeaponMarks.closes(g.clip());
        if (!blow || !g.clip().equals(during)) { on = pick(p); lost = false; } // olhar para outro no meio do golpe só vale para o próximo
        else if (lost || !keeps(p, on)) { on = null; lost = true; } // sem alvo no meio do golpe, ninguém vira para outro: a ajuda solta e a mira manda
        during = blow ? g.clip() : "";
        if (on == null) { told = Float.NaN; return; }
        if (blow || Math.abs(Mth.wrapDegrees(yaw(p, on) - p.getYRot())) < 14) EpicFightBridge.focus(on); // mais longe da mira o Epic Fight o soltaria a cada tick: só durante o golpe
        if (!blow) { told = Float.NaN; return; }
        float to = yaw(p, on), from = Float.isNaN(told) ? p.getYRot() : told, now = from + Mth.clamp(Mth.wrapDegrees(to - from), -TURN, TURN);
        boolean moved = Float.isNaN(told) || Math.abs(Mth.wrapDegrees(now - told)) > 1;
        if (moved) told = now;
        EpicFightPose.face(p, told, moved);
    }

    /** Para onde o corpo dele aponta de verdade: durante um golpe com foco, o alvo, e não a mira. O que se desenha preso ao golpe parte daqui (0.10.23). */
    public static Vec3 facing(Entity e) {
        if (e != Minecraft.getInstance().player || Float.isNaN(told)) return new Vec3(e.getLookAngle().x, 0, e.getLookAngle().z);
        double a = Math.toRadians(told);
        return new Vec3(-Math.sin(a), 0, Math.cos(a));
    }

    /** O alvo deste golpe ainda serve? Quem saiu de perto, morreu ou subiu libera a escolha. */
    private static boolean keeps(LocalPlayer p, LivingEntity e) {
        if (e == null || !e.isAlive() || e.level() != p.level() || !LockOn.hostile(e) || !reachable(p, e)) return false;
        return Math.sqrt(sq(e.getX() - p.getX()) + sq(e.getZ() - p.getZ())) - (e.getBbWidth() + p.getBbWidth()) / 2 <= FAR * KEEP;
    }

    /** A mesma régua para escolher e para manter: nem no alto, nem abaixo da beirada, nem atrás de um obstáculo. */
    private static boolean reachable(LocalPlayer p, LivingEntity e) {
        return e.getY() - p.getY() <= HIGH && p.getY() - e.getBoundingBox().maxY <= 1 && p.hasLineOfSight(e);
    }

    /** Graus na horizontal pesam como distância: dez graus valem um bloco e meio. O alvo de agora ganha um bloco, para dois inimigos juntos não o disputarem. */
    private static LivingEntity pick(LocalPlayer p) {
        LivingEntity best = null;
        double least = Double.MAX_VALUE;
        for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(FAR * KEEP + 1), LockOn::hostile)) {
            double give = e == on ? KEEP : 1, gap = Math.sqrt(sq(e.getX() - p.getX()) + sq(e.getZ() - p.getZ())) - (e.getBbWidth() + p.getBbWidth()) / 2;
            double off = Math.abs(Mth.wrapDegrees(yaw(p, e) - p.getYRot()));
            if (gap > FAR * give || off > (gap < 0.6 ? 70 : CONE) * give || !reachable(p, e)) continue;
            double score = off * 0.15 + gap - (e == on ? 1 : 0);
            if (score < least) { least = score; best = e; }
        }
        return best;
    }

    private static double sq(double a) { return a * a; }
    private static float yaw(LocalPlayer p, Entity e) {
        Vec3 d = e.position().subtract(p.position());
        return (float) Math.toDegrees(Math.atan2(-d.x, d.z));
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { on = null; told = Float.NaN; during = ""; }
}
