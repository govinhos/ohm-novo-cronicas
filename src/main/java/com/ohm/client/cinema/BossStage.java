package com.ohm.client.cinema;

import com.ohm.OhmMod;
import com.ohm.client.ClientGuild;
import com.ohm.client.hud.Subtitles;
import com.ohm.client.ui.Serif;
import com.ohm.entity.Badalo;
import com.ohm.entity.Fera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.Locale;

/**
 * 0.10.31 (orientação 050): o chefe como cena. Duas formas: a entrada, com planos que seguem o relógio do próprio chefe, e a virada de fase, um plano só que
 * sai de onde a câmera estava e volta para lá. O relógio, as barras e o salto são de {@link Cinema}; aqui ficam os planos, o nome e o céu da sala.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class BossStage {
    private static final int LOST = 40, OUT = 10;
    private static boolean entry;
    private static int id = -1, length;
    private static Vec3 homeAt = Vec3.ZERO, homeLook = Vec3.ZERO;
    private static boolean hit;

    private BossStage() {}

    // ------------------------------------------------------------------ começo e fim
    /** "entrada:id" ou "virada:id:ticks". Falso se não há o que mostrar. */
    static boolean open(String cue) {
        Minecraft mc = Minecraft.getInstance();
        String[] p = cue.split(":");
        entry = p[0].equals("entrada");
        id = Integer.parseInt(p[1]);
        length = entry ? 0 : Math.max(24, Integer.parseInt(p[2]) - 6); // devolve o controle antes de o chefe voltar a agir
        hit = false;
        var c = mc.gameRenderer.getMainCamera();
        homeAt = c.getPosition();
        homeLook = homeAt.add(new Vec3(c.getLookVector()).scale(8));
        return entry || boss(mc) != null;
    }

    private static Entity boss(Minecraft mc) { return mc.level == null ? null : mc.level.getEntity(id); }
    static boolean entering() { return entry; }

    /** Verdadeiro quando a cena acabou. */
    static boolean done(Minecraft mc, int ticks) {
        Entity e = boss(mc);
        if (!entry) return e == null || !e.isAlive() || ticks >= length;
        if (e == null) return ticks > LOST;
        return !(e instanceof Badalo b) || !b.isAlive() || ticks > 260 || ticks > 5 && b.state() != Fera.ENTERING;
    }

    /** Força do tremor deste tick: só o impacto da queda. */
    static float jolt(Minecraft mc) {
        if (!entry || hit || !(boss(mc) instanceof Badalo b) || !b.landed()) return 0;
        hit = true;
        return b.stateAge(0) < Badalo.SLAM + 8 ? 1.6f : 0;
    }

    // ------------------------------------------------------------------ planos
    static Vec3[] shot(Minecraft mc, float t, float pt) {
        LocalPlayer p = mc.player;
        Entity e = boss(mc);
        if (e == null) return new Vec3[] {homeAt, homeLook};
        Vec3 b = e.getPosition(pt), me = p.getPosition(pt), dir = flat(b.subtract(me)), side = new Vec3(-dir.z, 0, dir.x);
        return entry && e instanceof Badalo k ? arrival(mc, k, b, me, dir, side, k.stateAge(pt), p, pt) : turn(mc, e, b, dir, side, t);
    }

    private static Vec3[] arrival(Minecraft mc, Badalo k, Vec3 b, Vec3 me, Vec3 dir, Vec3 side, float a, LocalPlayer p, float pt) {
        int back = k.glide();
        if (a < Badalo.RIFT) { // o viajante pequeno, de baixo, com a sala ainda inteira na frente dele
            double u = a / Badalo.RIFT;
            return new Vec3[] {me.subtract(dir.scale(3.4 - 0.5 * u)).add(side.scale(1.3)).add(0, 0.8, 0), b.add(0, 5 + 11 * smooth(u), 0)};
        }
        if (a < Badalo.FALL_AT) { // sob o teto que se abre
            double u = (a - Badalo.RIFT) / (Badalo.FALL_AT - Badalo.RIFT);
            return clear(mc, b, b.subtract(dir.scale(10 - u)).add(side.scale(4)).add(0, 1.6, 0), b.add(0, 18.5, 0));
        }
        if (a < Badalo.NAME) { // de longe e de lado: o corpo inteiro atravessa o quadro e bate
            double up = Math.max(0, k.drop(pt));
            return clear(mc, b, b.subtract(dir.scale(13)).add(side.scale(9)).add(0, 2.6, 0), b.add(0, 6 + Math.min(16, up * 0.75), 0));
        }
        double u = Mth.clamp((a - Badalo.NAME) / (back - Badalo.NAME), 0, 1), turn = Math.toRadians(35 - 60 * u), r = 15 - 1.5 * u;
        Vec3[] orbit = clear(mc, b, b.subtract(dir.scale(Math.cos(turn) * r)).add(side.scale(Math.sin(turn) * r)).add(0, 2 + 4.5 * smooth(u), 0), b.add(0, 7.4, 0));
        if (a <= back) return orbit;
        Vec3 look = p.getViewVector(pt), eye = p.getEyePosition(pt); // volta para o ombro, com o olhar que o jogador já tinha
        Vec3 rest = eye.subtract(look.scale(3.4)).add(new Vec3(-look.z, 0, look.x).scale(0.8)).add(0, 0.3, 0);
        double q = smooth((a - back) / (k.end() - back - 2.0));
        return new Vec3[] {orbit[0].lerp(rest, q), orbit[1].lerp(eye.add(look.scale(10)), q)};
    }

    /** Da câmera da luta para um três quartos baixo do chefe, uma aproximação lenta, e de volta. */
    private static Vec3[] turn(Minecraft mc, Entity e, Vec3 b, Vec3 dir, Vec3 side, float t) {
        double tall = Math.max(2, e.getBbHeight()), far = Math.max(4.5, tall * 1.15 + e.getBbWidth() * 0.5), u = Mth.clamp(t / length, 0, 1);
        Vec3 core = b.add(0, tall * 0.62, 0);
        Vec3[] s = clear(mc, b.add(0, Math.max(0, tall * 0.5 - 6), 0), b.subtract(dir.scale(far * (1 - 0.14 * u))).add(side.scale(far * (0.5 - 0.3 * u))).add(0, tall * 0.22 + 0.4, 0), core);
        double q = Math.min(smooth(t / 9), smooth((length - t) / OUT));
        return new Vec3[] {homeAt.lerp(s[0], q), homeLook.lerp(s[1], q)};
    }

    /** Pilar ou parede no meio: a lente encosta do lado de cá, nunca atravessa. */
    private static Vec3[] clear(Minecraft mc, Vec3 foot, Vec3 at, Vec3 look) {
        Vec3 from = foot.add(0, 6, 0);
        var h = mc.level.clip(new ClipContext(from, at, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        if (h.getType() != HitResult.Type.MISS && h.getLocation().distanceToSqr(from) > 9) at = h.getLocation().add(from.subtract(h.getLocation()).normalize().scale(0.7));
        return new Vec3[] {at, look};
    }

    private static Vec3 flat(Vec3 v) { Vec3 f = new Vec3(v.x, 0, v.z); return f.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : f.normalize(); }
    private static double smooth(double k) { k = Mth.clamp(k, 0, 1); return k * k * (3 - 2 * k); }

    // ------------------------------------------------------------------ tela
    /** Altura das barras, de 0 a 1: entram e saem deslizando. */
    static float bars(Minecraft mc, float t, float pt) {
        if (!entry) return (float) Math.min(smooth(t / 8), smooth((length - t) / 8));
        if (!(boss(mc) instanceof Badalo k)) return 1;
        float a = k.stateAge(pt);
        return a <= k.glide() ? 1 : (float) smooth((k.end() - 2 - a) / 14);
    }

    static float black(float t) { return entry ? Mth.clamp(1 - t / 10f, 0, 1) : 0; }

    static void overlay(GuiGraphics g, int w, int h, float t, float pt) {
        Minecraft mc = Minecraft.getInstance();
        Entity e = boss(mc);
        if (e == null) return;
        String kind = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
        if (entry) {
            if (!(e instanceof Badalo k)) return;
            float a = k.stateAge(pt), from = Badalo.NAME, to = k.glide() + 6;
            if (a < from || a > to) return;
            float s = Mth.clamp(Math.min((a - from) / 7, (to - a) / 9), 0, 1);
            title(g, mc.font, e.getDisplayName().getString(), Component.translatable("ohm.chefe.badalo.sub").getString(), w, h * 0.66f, s, (a - from) * 0.035f, 0xF5ECD8, 0xC9A55A, 3);
            return;
        }
        float s = Mth.clamp(Math.min((t - 9) / 6, (length - 5 - t) / 7), 0, 1);
        if (s <= 0) return;
        boolean last = e instanceof com.ohm.entity.Devorador d && d.stage() == 2;
        title(g, mc.font, Component.translatable("ohm.chefe." + kind + (last ? ".fase3" : ".fase2")).getString(), Component.translatable(last ? "ohm.chefe.fase3" : "ohm.chefe.fase2").getString(), w, h * 0.7f, s, t * 0.02f, 0xF5ECD8, 0x7FC7A6, 2.1f);
    }

    /** Nome em caixa alta, com as letras se afastando devagar; embaixo, um losango entre dois traços e a linha menor. */
    private static void title(GuiGraphics g, Font font, String big, String small, int w, float y, float a, float drift, int rgb, int gilt, float size) {
        String s = big.toUpperCase(Locale.ROOT);
        float gap = 2 + drift, len = Serif.spaced(g, font, s, Serif.TITLE, 0, 0, gap, 0, false), k = Math.min(size, w * 0.8f / Math.max(1, len));
        Serif.fade(g, w / 2 - Math.round(w * 0.42f), Math.round(y - 8), w / 2 + Math.round(w * 0.42f), Math.round(y + 9 * k + 26), 0x000000, 0.45f * a, true);
        g.pose().pushPose();
        g.pose().translate(w / 2f - len * k / 2, y, 0);
        g.pose().scale(k, k, 1);
        Serif.spaced(g, font, s, Serif.TITLE, 0, 0, gap, Subtitles.alpha(rgb, a), true);
        g.pose().popPose();
        int line = Math.round(y + 9 * k + 6), half = Math.round(Math.min(120, w * 0.2f) * a);
        g.fill(w / 2 - half, line, w / 2 - 6, line + 1, Subtitles.alpha(gilt, a * 0.8f));
        g.fill(w / 2 + 7, line, w / 2 + half, line + 1, Subtitles.alpha(gilt, a * 0.8f));
        Serif.diamond(g, w / 2, line, 2, Subtitles.alpha(gilt, a));
        Component c = Serif.of(small, Serif.TEXT);
        g.drawString(font, c, w / 2 - font.width(c) / 2, line + 7, Subtitles.alpha(0xCFC4AE, a), false);
    }

    // ------------------------------------------------------------------ o céu da sala
    private static float dark, green, darkWas, greenWas;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        darkWas = dark;
        greenWas = green;
        float d = 0, v = 0;
        if (mc.level != null && mc.player != null && ClientGuild.inYard()) {
            if (mc.isPaused()) return;
            for (Entity e : mc.level.entitiesForRendering()) if (e instanceof Badalo b && b.landed()) { d = 1; if (b.late()) v = 1; }
            else if (e instanceof com.ohm.entity.Iven i && i.isAlive() && i.late()) d = 1;
        }
        dark += Mth.clamp(d - dark, -0.05f, 0.06f);
        green += Mth.clamp(v - green, -0.05f, 0.04f);
    }

    /** Céu da luta: carvão com a borda clara; na segunda fase, o horizonte esverdeia como cobre velho. */
    public static Vec3 sky(Vec3 was, boolean low) {
        if (dark <= 0.001f && darkWas <= 0.001f) return was;
        Vec3 one = low ? new Vec3(0.17, 0.16, 0.15) : new Vec3(0.012, 0.012, 0.016), two = low ? new Vec3(0.10, 0.28, 0.22) : new Vec3(0.02, 0.07, 0.06);
        return was.lerp(one.lerp(two, green), dark);
    }

    /** 0 fora da sala mudada; 1 com o chão escuro em volta: a névoa esconde onde a sala acaba. */
    public static float haze() { return dark; }
}
