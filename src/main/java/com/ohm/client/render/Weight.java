package com.ohm.client.render;

import com.ohm.OhmMod;
import com.ohm.client.cinema.Cinema;
import com.ohm.combat.Arms;
import com.ohm.combat.Powers;
import com.ohm.combat.WeaponFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * O peso que a câmera de quem luta sente (0.10.8): um só mergulho curto quando a colossal acerta, e a respiração da lente na entrada
 * de uma suprema. Nunca treme, nunca clareia a tela, nunca tira o controle, e obedece a config/ohm-conforto.txt. Ninguém mais
 * sente: só o dono do golpe.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Weight {
    private static final float DIP = 7, LENS = 26;
    private static long hitAt = -100, crownAt = -100, seen = -100, loosed = -100;
    private static float force, charge, charged;
    private static int crown, last;

    private Weight() {}

    private static long now() { var l = Minecraft.getInstance().level; return l == null ? 0 : l.getGameTime(); }

    /** Chegou um desenho do servidor. Só interessa o que é deste jogador. */
    static void felt(WeaponMarks.Fx f) {
        LocalPlayer me = Minecraft.getInstance().player;
        if (me == null) return;
        if (f.kind == WeaponFx.HIT || f.kind == WeaponFx.SLAM) {
            if ((int) f.v[f.kind == WeaponFx.HIT ? 7 : 6] != me.getId()) return; // 0.10.19: o golpe de quem luta ao lado não para nem empurra a minha lente
            if (now() - hitAt < 3) return;
            Arms.Profile arm = Arms.of(me.getMainHandItem());
            if (com.ohm.client.SampleInput.on() && f.at(0).distanceToSqr(me.position()) <= 36) { // 0.10.11: todo corte da amostra para um instante; só os pesados mergulham
                com.ohm.compat.EpicFightPose.Playing g = com.ohm.compat.EpicFightPose.playing(me);
                if (g == null || !com.ohm.combat.Sample.own(g.clip())) return;
                String step = g.clip().substring(g.clip().lastIndexOf('_') + 1);
                if (f.kind == WeaponFx.HIT && Impact.felt(f)) return; // quem tem linha em Impact: parada, lente e quadro próprios
                if (f.kind == WeaponFx.SLAM && Impact.tail(g.clip(), step) > 0 && switch (step) { case "pouso", "mergulho", "final" -> true; default -> false; }) return; // o pouso já aproxima a lente
                hitAt = now();
                force = switch (step) { case "4", "5", "carregado", "ruptura", "arremate", "queda", "lanca", "mergulho", "final", "pouso", "g", "esq", "resposta" -> 1; case "3", "aparo", "ar4", "ar5" -> 0.5f; default -> 0.2f; };
                return;
            }
            if (arm == null || !arm.great() || !f.look.great() || f.at(0).distanceToSqr(me.position()) > 36 || now() - hitAt < 5) return;
            hitAt = now();
            force = f.kind == WeaponFx.SLAM ? 1f : 0.6f + 0.2f * f.v[6];
            if (f.kind == WeaponFx.HIT && arm.art() != Arms.Art.ANEL_MUDO) Impact.brief(); // a foice passa, não para
        } else if (f.kind == WeaponFx.TRAIL && (int) f.v[3] == me.getId()) {
            Powers.Power[] all = Powers.Power.values();
            int p = (int) f.v[0];
            if (p <= 0 || p >= all.length || !Powers.crown(all[p], (int) f.v[1])) return;
            int key = p * 100 + (int) f.v[1];
            boolean going = key == last && now() - seen < 100; // a mesma suprema em curso, redesenhada: só a entrada respira
            last = key;
            seen = now();
            if (going) return;
            crownAt = now();
            crown = p;
        }
    }

    @SubscribeEvent
    public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.isPaused()) return;
        charged = charge;
        com.ohm.compat.EpicFightPose.Playing g = com.ohm.client.SampleInput.on() ? com.ohm.compat.EpicFightPose.playing(mc.player) : null;
        if (charge > 0.9f && g != null && (g.clip().endsWith("_carregado") || g.clip().endsWith("_ruptura"))) loosed = now(); // a carga cheia saiu: a lente abre com o corte
        charge = g != null && g.clip().endsWith(com.ohm.combat.Sample.HOLD) ? Math.min(1, charge + 0.055f) : Math.max(0, charge - 0.34f); // fecha com a carga, abre de uma vez no golpe
    }

    private static float since(long t, double pt) { return (float) (now() - t + pt); }

    @SubscribeEvent
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        float a = since(hitAt, event.getPartialTick()), c = since(crownAt, event.getPartialTick());
        if (a >= 0 && a < DIP) event.setPitch(event.getPitch() + Cinema.comfort() * force * 0.74f * Mth.sin(Mth.PI * Mth.sqrt(a / DIP)) * (1 - a / DIP));
        if (crown == 3 && c >= 0 && c < LENS) event.setRoll(event.getRoll() + Cinema.comfort() * 1.6f * Mth.sin(Mth.PI * c / LENS) * (1 - c / LENS)); // Nhar: o corpo muda de lado antes de firmar
    }

    /** Aethr puxa a lente para dentro e solta; Orun a abre com o calor; Nhar pesa; o Avesso prende o ar e segura. */
    @SubscribeEvent
    public static void lens(ViewportEvent.ComputeFov event) {
        float c = since(crownAt, event.getPartialTick()), hold = Mth.lerp((float) event.getPartialTick(), charged, charge);
        if (hold > 0 && event.usedConfiguredFov()) event.setFOV(event.getFOV() - 6 * hold * hold * Cinema.comfort());
        float end = com.ohm.client.ShoulderCam.coda();
        if (end > 0 && event.usedConfiguredFov()) event.setFOV(event.getFOV() - 5 * end * Cinema.comfort());
        float out = since(loosed, event.getPartialTick());
        if (out >= 0 && out < 10 && event.usedConfiguredFov()) event.setFOV(event.getFOV() + 7 * Mth.sin(Mth.PI * Mth.sqrt(out / 10)) * Cinema.comfort());
        if (!event.usedConfiguredFov() || c < 0 || c >= LENS) return;
        float k = c / LENS, go = switch (crown) {
            case 1 -> k < 0.45f ? -5.5f * Mth.sin(Mth.HALF_PI * k / 0.45f) : 3f * Mth.sin(Mth.PI * (k - 0.45f) / 0.55f) - 5.5f * (1 - Math.min(1, (k - 0.45f) / 0.12f));
            case 2 -> 5f * Mth.sin(Mth.PI * Mth.sqrt(k));
            case 3 -> -3.5f * Mth.sin(Mth.PI * k * k);
            default -> -4f * Math.min(1, k / 0.15f) * Math.min(1, (1 - k) / 0.25f);
        };
        event.setFOV(event.getFOV() + go * Cinema.comfort());
    }
}
