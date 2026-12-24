package com.ohm.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.ohm.OhmMod;
import com.ohm.client.cinema.Cinema;
import com.ohm.client.hud.Subtitles;
import com.ohm.combat.Cue;
import com.ohm.combat.Poised;
import com.ohm.compat.Compat;
import com.ohm.compat.EpicFightBridge;
import com.ohm.entity.Manso;
import com.ohm.entity.Morador;
import com.ohm.entity.Survivor;
import com.ohm.mount.Bruma;
import com.ohm.yard.Boneco;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 0.10.3 (doc 025 §2). B fixa o hostil sob a mira, ou o mais perto dela, e libera no segundo toque. Tab passa ao próximo
 * hostil visível, da esquerda para a direita, e Shift+Tab volta. A trava em si (câmera, corpo e alvo dos golpes) é a do
 * Epic Fight; as setas dele continuam valendo, e se pararem em quem não é inimigo a trava volta a um hostil.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class LockOn {
    public static final KeyMapping TARGET = new KeyMapping("ohm.tecla.alvo", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, "ohm.tecla.categoria");
    public static final KeyMapping NEXT = new KeyMapping("ohm.tecla.alvo_proximo", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_TAB, "ohm.tecla.categoria");
    /** Hostil a esta distância, à vista, basta para o Tab ser do combate. */
    private static final double NEAR = 16;
    /** Tab deste toque é do combate: a lista de jogadores não abre até a tecla subir. */
    private static boolean tab, tabHeld, targetHeld;

    private LockOn() {}

    /** Quem pode ser fixado: inimigos e os bonecos de treino. Morador, companheiro, manso e montaria nunca. */
    public static boolean hostile(Entity e) {
        if (!(e instanceof Mob m) || !m.isAlive() || m.isDeadOrDying() || m.isInvisible() || m.isInvulnerable() || e instanceof Cue.Source s && !s.targetable() || e instanceof Survivor || e instanceof Morador || e instanceof Manso || e instanceof Bruma
                || e instanceof TamableAnimal t && t.isTame()) return false;
        return e instanceof Enemy || e instanceof Poised || e instanceof Cue.Source || e instanceof Boneco || m.isAggressive();
    }

    private record Seen(LivingEntity who, double angle, double off, double far) {}

    /** Hostis à vista, sem parede no meio, da esquerda para a direita da tela. */
    private static List<Seen> seen(Minecraft mc, double range, double cone) {
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition(), eye = mc.player.getEyePosition(), look = new Vec3(mc.gameRenderer.getMainCamera().getLookVector());
        List<Seen> l = new ArrayList<>();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!hostile(e) || e.distanceToSqr(mc.player) > range * range || !mc.player.hasLineOfSight(e)) continue;
            Vec3 to = e.getBoundingBox().getCenter().subtract(cam).normalize();
            double off = Math.toDegrees(Math.acos(Mth.clamp(to.dot(look), -1, 1)));
            if (off > cone) continue;
            double yaw = Mth.wrapDegrees(Math.toDegrees(Math.atan2(-to.x, to.z)) - Math.toDegrees(Math.atan2(-look.x, look.z)));
            l.add(new Seen((LivingEntity) e, yaw, off, e.distanceTo(mc.player)));
        }
        l.sort(Comparator.comparingDouble(Seen::angle));
        return l;
    }

    /** Perto da mira vale mais que perto do corpo: dez graus pesam como três blocos. */
    private static LivingEntity best(List<Seen> l) {
        return l.stream().min(Comparator.comparingDouble(s -> s.off * 0.3 + s.far)).map(Seen::who).orElse(null);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean target = false, next = false;
        while (TARGET.consumeClick()) target = true;
        while (NEXT.consumeClick()) next = true;
        boolean down = NEXT.isDown();
        if (!down && !next) tabHeld = tab = false;
        boolean again = targetHeld; // o teclado repete o clique enquanto a tecla está apertada
        targetHeld = target || TARGET.isDown();
        if (mc.player == null || mc.level == null || !Compat.epicFight()) return;
        boolean play = mc.screen == null && !Cinema.active() && !InputGate.locked() && EpicFightBridge.isCombat();
        boolean on = EpicFightBridge.lockingOn();
        LivingEntity cur = on && EpicFightBridge.lockTarget() instanceof LivingEntity e ? e : null;
        if (on && cur != null && cur.isAlive() && !hostile(cur)) { // seta do Epic Fight parou num aliado
            EpicFightBridge.lock(best(seen(mc, EpicFightBridge.lockRange(), 50)));
            return;
        }
        if (!play) return;
        if (target && !again) {
            if (on) EpicFightBridge.lock(null);
            else {
                LivingEntity to = best(seen(mc, EpicFightBridge.lockRange(), 55));
                if (to == null) Subtitles.say(1, "", "ohm.dica.alvo.nenhum"); else EpicFightBridge.lock(to);
            }
            return;
        }
        if (!next || tabHeld) return;
        tabHeld = true;
        List<Seen> l = seen(mc, on ? EpicFightBridge.lockRange() : NEAR, 60);
        tab = on || !l.isEmpty();
        if (l.isEmpty()) return;
        int at = -1;
        for (int i = 0; i < l.size(); i++) if (l.get(i).who == cur) at = i;
        LivingEntity to = cur == null ? best(l) : l.get(Math.floorMod(at < 0 ? 0 : at + (Screen.hasShiftDown() ? -1 : 1), l.size())).who;
        if (to != cur) EpicFightBridge.lock(to);
    }

    /** Fora de combate o Tab continua sendo a lista de jogadores do jogo. */
    @SubscribeEvent
    public static void list(RenderGuiLayerEvent.Pre event) {
        if (tab && event.getName().equals(VanillaGuiLayers.TAB_LIST)) event.setCanceled(true);
    }
}
