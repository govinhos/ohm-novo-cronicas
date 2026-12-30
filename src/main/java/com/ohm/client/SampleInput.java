package com.ohm.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.ohm.OhmMod;
import com.ohm.combat.Arms;
import com.ohm.net.Payloads;
import com.ohm.yard.Lab;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Ataque da amostra (0.10.11): como no arco ({@link BowInput}), os cliques são gastos aqui, antes do Minecraft e do Epic Fight, e o servidor
 * recebe só "desceu" e "subiu". Quem escolhe o golpe é {@code combat/Sample}. A tecla troca a amostra pela versão atual sem parar a luta.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class SampleInput {
    public static final KeyMapping COMPARE = new KeyMapping("ohm.tecla.amostra", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, "ohm.tecla.categoria");
    private static boolean down, spent, jumped, shield;
    /** Frente (2) e Trás (32) como o servidor os conhece. */
    private static int told;

    private SampleInput() {}

    /** O estilo novo vale para quem joga aqui, com a arma que está na mão? */
    public static boolean on() {
        Minecraft mc = Minecraft.getInstance();
        return mode() && (com.ohm.combat.Sample.style(mc.player) != null || AethrKeys.primal());
    }

    /** 0.10.35: o mesmo para cajado, grimório e lanterna (combat/SpellChain): o clique vai direto ao servidor. */
    public static boolean casts() { return mode() && com.ohm.combat.Spells.wields(com.ohm.combat.Arms.of(Minecraft.getInstance().player.getMainHandItem())); }

    /** O novo combate está ligado, com qualquer arma? */
    public static boolean mode() {
        return Minecraft.getInstance().player != null && ClientGuild.inLab() && ClientGuild.lab(Lab.SAMPLE) && ClientState.inCampaign() && com.ohm.compat.Compat.epicFight();
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void tick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        boolean swap = drain(COMPARE);
        if (mc.player == null) { down = spent = shield = false; return; }
        if (ClientState.inCampaign() && com.ohm.compat.Compat.epicFight()) { // 0.10.27: com qualquer arma, o toque de guarda de verdade é dito ao servidor; 0.10.30: na campanha também
            KeyMapping g = com.ohm.client.hud.Subtitles.efMapping("guard");
            boolean up = g != null ? g.isDown() : mc.options.keyUse.isDown();
            if (up != shield) PacketDistributor.sendToServer(new Payloads.Action("guarda", up ? 1 : 0)); // 0.10.50: soltar também conta, para a guarda que atravessa a esquiva
            shield = up;
        }
        boolean free = mc.screen == null && !com.ohm.client.cinema.Cinema.active() && !InputGate.locked() && !mc.isPaused();
        if (swap && free && ClientGuild.inLab()) ClientGuild.ask("bancada", Lab.SAMPLE);
        if (!on() && !casts()) {
            if (down) { down = false; send(0); }
            spent = false;
            return;
        }
        KeyMapping hit = mc.options.keyAttack, ef = com.ohm.client.hud.Subtitles.efMapping("attack"), innate = com.ohm.client.hud.Subtitles.efMapping("innate"), dodge = com.ohm.client.hud.Subtitles.efMapping("dodge");
        boolean tap = drain(hit) | drain(ef), held = hit.isDown() || ef != null && ef.isDown();
        drain(innate); // no Epic Fight, segurar o mesmo botão chama a técnica dele
        if (free && on() && dodge != null && (!mc.player.onGround() || Airborne.active()) && !mc.player.isInWater() && !mc.player.isPassenger() && !AethrKeys.primal()) { // 0.10.15: no ar a esquiva é do servidor, e pede direção
            var o = mc.options;
            int f = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0), r = (o.keyRight.isDown() ? 1 : 0) - (o.keyLeft.isDown() ? 1 : 0);
            if (drain(dodge) && (f != 0 || r != 0)) { send(16 + (Math.round((float) Math.toDegrees(Math.atan2(r, f)) / 45f) & 7)); return; }
        }
        boolean jump = free && mc.options.keyJump.isDown();
        if (jump && !jumped) send(8); // o pulo apertado durante a recuperação também conta (0.10.22)
        jumped = jump;
        if (!held) spent = false;
        if (down && (!held || !free)) { down = false; spent = held; send(0); return; }
        if (down && told != way()) PacketDistributor.sendToServer(new Payloads.Action("amostra", 64 | (told = way()))); // quem segura a carga pode mudar de ideia
        if (!free || spent || down || !(held || tap)) return;
        if (dodge != null && dodge.isDown() || mc.player.isPassenger()) return; // a esquiva pedida passa na frente; o ataque sai quando ela for solta
        float v = com.ohm.compat.EpicFightBridge.stamina();
        float need = Airborne.active() ? 0 : Airborne.hunting() ? com.ohm.combat.Juggle.SHUNPO : 0; // no ar quem paga é o Impulso; no chão, sem vigor o corte sai igual (0.10.30)
        if (!AethrKeys.primal() && v >= 0 && v * 100 < need) { CombatIntent.deniedAt = mc.player.tickCount; spent = held; return; }
        send(1);
        if (held) down = true; else send(0);
    }

    private static boolean drain(KeyMapping k) {
        boolean any = false;
        while (k != null && k.consumeClick()) any = true;
        return any;
    }

    private static void send(int what) {
        boolean blow = what < 8;
        if (blow) what |= told = way();
        if (blow && (what & 1) != 0 && Minecraft.getInstance().options.keyJump.isDown()) what |= 4; // Pular: com um alvo no alto, o ataque é para ir até ele
        PacketDistributor.sendToServer(new Payloads.Action("amostra", what));
    }

    /** Frente ao soltar a carga escolhe o golpe que lança; Trás, com uma lança, o arremesso. */
    private static int way() { var o = Minecraft.getInstance().options; return (o.keyUp.isDown() ? 2 : 0) | (o.keyDown.isDown() ? 32 : 0); }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { down = spent = shield = false; }
}
