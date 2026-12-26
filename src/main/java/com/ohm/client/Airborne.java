package com.ohm.client;

import com.ohm.OhmMod;
import com.ohm.client.cinema.Cinema;
import com.ohm.combat.Sample;
import com.ohm.compat.EpicFightBridge;
import com.ohm.compat.EpicFightPose;
import com.ohm.net.Payloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 0.10.16: o corpo de quem joga aqui durante a sequência no ar. O servidor ({@code combat/Juggle}) diz o lugar a cada tick; esta classe só anda
 * até ele, uma vez por tick, para o jogo interpolar entre os quadros. O alvo é posto no mesmo passo, e por isso os dois sobem e caem juntos.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Airborne {
    private static Payloads.Air now;
    private static int silent, toldAt = -100, taught;
    /** Habilidades presas; e, à parte (0.10.22), um alvo que lancei espera no alto. */
    private static boolean bar, waits;

    private Airborne() {}

    public static boolean active() { return now != null; }
    /** Nenhuma habilidade sai agora (0.10.17): o servidor diz quando a sequência começa e quando os pés tocam o chão. */
    public static boolean barred() { return bar || now != null; }
    /** Um alvo lançado por mim ainda espera por mim? */
    static boolean waiting() { return waits && now == null; }
    static void bar(boolean on, boolean wait) {
        Minecraft mc = Minecraft.getInstance();
        if (wait && !waits && now == null && mc.player != null && mc.player.onGround() && taught < 4) { // o alvo subiu e quem lançou ficou: diz como ir atrás, só nas primeiras vezes
            taught++;
            mc.gui.setOverlayMessage(net.minecraft.network.chat.Component.translatable("ohm.dica.ar.pule"), false);
        }
        bar = on;
        waits = wait;
    }
    /** Uma tecla de habilidade foi apertada no ar: não vai pedido nenhum, só a explicação. */
    static void refused() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.tickCount - toldAt < 40 && mc.player.tickCount >= toldAt) return;
        toldAt = mc.player.tickCount;
        mc.gui.setOverlayMessage(net.minecraft.network.chat.Component.translatable("ohm.dica.ar.habilidade"), false);
    }
    /** 1 indo até o alvo, 2 suspenso, 3 caindo com ele; 0 fora da sequência. */
    public static int phase() { return now == null ? 0 : now.phase(); }
    public static int impulse() { return now == null ? 0 : now.impulse(); }
    public static int left() { return now == null ? 0 : now.left(); }
    /** Impulso que um golpe da arma de agora consome: a mesma conta do servidor. */
    public static int price() {
        return com.ohm.combat.Juggle.price(Minecraft.getInstance().player == null ? null : Sample.style(Minecraft.getInstance().player));
    }
    /** Há um alvo no alto e quem o lançou já pulou, ou está pulando: o ataque pede só o vigor do Shunpo. No chão, o golpe é comum e custa o de sempre. */
    public static boolean hunting() {
        Minecraft mc = Minecraft.getInstance();
        return waiting() && mc.player != null && (!mc.player.onGround() || mc.options.keyJump.isDown());
    }

    public static LivingEntity target() {
        Minecraft mc = Minecraft.getInstance();
        return now != null && mc.level != null && mc.level.getEntity(now.target()) instanceof LivingEntity e ? e : null;
    }

    public static void receive(Payloads.Air a) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return;
        silent = 0;
        if (a.target() < 0) {
            if (now != null) p.setDeltaMovement(0, -a.pull(), 0);
            now = null;
            return;
        }
        now = a;
        LivingEntity e = target();
        if (e != null) e.lerpTo(a.at().x(), a.at().y(), a.at().z(), e.getYRot(), e.getXRot(), 1); // sem isto o alvo cairia três ticks atrás do corpo
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!(event.getEntity() instanceof LocalPlayer p) || p != mc.player) return;
        if (now == null) { if (SampleInput.on() && !p.onGround()) free(p); return; }
        if (++silent > 12 || !p.isAlive()) { now = null; return; }
        Vec3 go = new Vec3(now.slot().x(), now.slot().y(), now.slot().z()).subtract(p.position()).scale(now.pull());
        if (go.lengthSqr() > 9) go = go.normalize().scale(3);
        p.setDeltaMovement(Vec3.ZERO);
        p.fallDistance = 0;
        if (go.lengthSqr() > 1e-6) p.move(MoverType.SELF, go);
        p.setDeltaMovement(Vec3.ZERO);
        face(p);
    }

    private static float yaw(LocalPlayer p, LivingEntity e) { return (float) Math.toDegrees(Math.atan2(p.getX() - e.getX(), e.getZ() - p.getZ())); }
    /** O golpe no ar que está no corpo agora? O pouso já é do chão. */
    private static boolean striking(LocalPlayer p) {
        EpicFightPose.Playing g = EpicFightPose.playing(p);
        if (g == null || !Sample.own(g.clip())) return false;
        String step = g.clip().substring(g.clip().lastIndexOf('_') + 1);
        return step.startsWith("ar") && step.length() <= 3 || step.equals("final") || step.equals("mergulho");
    }

    /** Golpe do salto livre: o corpo procura o inimigo que também está no ar à frente dele. Sem ninguém no alto, vale o olhar. */
    private static void free(LocalPlayer p) {
        if (!striking(p)) return;
        LivingEntity best = null;
        double near = 4.5 * 4.5;
        for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(4.5), x -> x != p && x.isAlive() && !x.onGround() && LockOn.hostile(x))) {
            double d = e.distanceToSqr(p);
            if (d < near && Math.abs(Mth.wrapDegrees(yaw(p, e) - p.getYRot())) < 80) { near = d; best = e; }
        }
        if (best != null) EpicFightPose.face(p, yaw(p, best), true);
    }

    /**
     * 0.10.19, trava de mira: durante um golpe o corpo aponta exato para o alvo, porque o Epic Fight prende a direção no começo do golpe e o jogador
     * continua girando em volta dele. A lente acompanha depressa, sem saltar; entre golpes, devagar, e o mouse continua valendo. Com a trava do Epic
     * Fight neste alvo, a lente é dela.
     */
    private static void face(LocalPlayer p) {
        LivingEntity e = target();
        if (e == null) return;
        double x = e.getX() - p.getX(), z = e.getZ() - p.getZ();
        if (x * x + z * z < 0.3) return;
        boolean hits = now.phase() >= 2 && striking(p), calm = Cinema.comfort() < 0.05f;
        if (hits) EpicFightPose.face(p, yaw(p, e), false); // o servidor já faz a mesma conta
        if (EpicFightBridge.lockingOn() && EpicFightBridge.lockTarget() == e) return;
        float most = hits ? calm ? 10 : 26 : calm ? 6 : 16, way = Mth.wrapDegrees(yaw(p, e) - p.getYRot());
        if (Math.abs(way) > (hits ? 2 : 6)) p.setYRot(p.getYRot() + Mth.clamp(way * (hits ? 0.5f : 0.36f), -most, most));
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { now = null; taught = 0; bar = waits = false; toldAt = -100; com.ohm.combat.Vigor.told = -1; }
}
