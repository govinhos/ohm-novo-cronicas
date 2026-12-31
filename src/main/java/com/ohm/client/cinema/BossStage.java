package com.ohm.client.cinema;

import com.ohm.OhmMod;
import com.ohm.client.ClientGuild;
import com.ohm.client.hud.Subtitles;
import com.ohm.client.ui.Serif;
import com.ohm.entity.Palco;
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
 * O chefe como cena (0.10.31, orientação 050; todos os chefes desde a 0.10.34, orientação 053). Quatro formas: a entrada, que segue o relógio do próprio
 * chefe; a virada de fase, um plano que sai de onde a câmera estava e volta para lá; a queda dele; e o golpe que encerra a luta. O relógio, as barras e o salto
 * são de {@link Cinema}; aqui ficam os planos, o nome e o céu da sala. Os planos foram medidos no Último Badalo e encolhem com o corpo ({@link #scale}).
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class BossStage {
    private static final int LOST = 40, OUT = 10;
    private enum Cue { ENTRADA, VIRADA, QUEDA, GOLPE }
    private static Cue cue = Cue.VIRADA;
    private static int id = -1, length;
    private static Vec3 homeAt = Vec3.ZERO, homeLook = Vec3.ZERO;
    private static boolean hit, opened;
    /** Golpe final: o lado escolhido uma vez por cena (−1 é a esquerda da pessoa, longe da arma) e a distância que cabe nele. */
    private static double flank, reach;

    private BossStage() {}

    // ------------------------------------------------------------------ começo e fim
    static boolean handles(String name) { for (Cue c : Cue.values()) if (name.startsWith(c.name().toLowerCase(Locale.ROOT) + ":")) return true; return false; }

    /** "entrada:id", ou "virada", "queda" e "golpe" com ":id:ticks". Falso se não há o que mostrar. */
    static boolean open(String name) {
        Minecraft mc = Minecraft.getInstance();
        String[] p = name.split(":");
        cue = Cue.valueOf(p[0].toUpperCase(Locale.ROOT));
        id = Integer.parseInt(p[1]);
        length = cue == Cue.ENTRADA ? 0 : Math.max(24, Integer.parseInt(p[2]) - (cue == Cue.VIRADA ? 6 : cue == Cue.QUEDA ? 2 : 0)); // na virada, devolve o controle antes de o chefe voltar a agir
        hit = opened = false;
        flank = 0;
        var c = mc.gameRenderer.getMainCamera();
        homeAt = c.getPosition();
        homeLook = homeAt.add(new Vec3(c.getLookVector()).scale(8));
        Entity e = boss(mc);
        if (cue == Cue.GOLPE && e != null && mc.player != null) { // o corpo encara quem o derruba: o clipe da queda conta as direções daí
            Vec3 to = e.position().subtract(mc.player.position());
            float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
            mc.player.setYRot(yaw);
            mc.player.setXRot(0);
            mc.player.yRotO = mc.player.yHeadRot = mc.player.yHeadRotO = mc.player.yBodyRot = mc.player.yBodyRotO = yaw;
        }
        return cue == Cue.ENTRADA || e != null;
    }

    private static Entity boss(Minecraft mc) { return mc.level == null ? null : mc.level.getEntity(id); }
    static boolean entering() { return cue == Cue.ENTRADA; }
    /** O golpe final está em cena. */
    public static boolean felling() { return cue == Cue.GOLPE && Cinema.scene() == Cinema.Scene.STAGE; }

    /** 0.10.46: do contato em diante a pessoa não segura mais nada: a mão solta girava a arma para a frente da lente. Só o desenho muda. */
    public static boolean disarmed() { return felling() && Cinema.ticks() >= Palco.HIT - 1; }

    /** Verdadeiro quando a cena acabou. */
    static boolean done(Minecraft mc, int ticks) {
        Entity e = boss(mc);
        if (cue == Cue.QUEDA) return e == null || ticks >= length;
        if (cue != Cue.ENTRADA) return e == null || !e.isAlive() || ticks >= length;
        if (e == null) return ticks > LOST;
        return !(e instanceof Palco b) || !e.isAlive() || ticks > 360 || ticks > 5 && !b.entering();
    }

    /** Força do tremor deste tick: o impacto da entrada, o do corpo que tomba e o do golpe final. */
    static float jolt(Minecraft mc, int ticks) {
        if (cue == Cue.VIRADA || hit || !(boss(mc) instanceof Palco b)) return 0;
        if (cue == Cue.ENTRADA && !opened && b.sign() > b.opens() && b.entryAge(0) >= b.opens()) { opened = true; if (b.entryAge(0) < b.sign()) return 0.9f; } // as paredes cedem
        if (cue == Cue.ENTRADA ? !b.landed() : ticks < (cue == Cue.QUEDA ? b.floored() : Palco.HIT)) return 0;
        hit = true;
        float k = 0.6f + 0.4f * (float) scale(b);
        return cue == Cue.ENTRADA && (b.entryAge(0) >= b.marks().slam() + 8 || b.entrance() == Palco.Entrance.WALK || b.entrance() == Palco.Entrance.GATHER) ? 0 : (cue == Cue.QUEDA ? 1.3f : 1.6f) * k;
    }

    /** 1 no Badalo; os outros chegam mais perto da lente na proporção do corpo. */
    private static double scale(Palco k) { double[] f = k.figure(); return Mth.clamp(Math.max(f[1], f[0] * 1.1) / 13.4, 0.26, 1); }

    // ------------------------------------------------------------------ planos
    static Vec3[] shot(Minecraft mc, float t, float pt) {
        LocalPlayer p = mc.player;
        Entity e = boss(mc);
        if (e == null) return cue == Cue.QUEDA ? rest(p, pt) : new Vec3[] {homeAt, homeLook};
        Vec3 b = e.getPosition(pt), me = p.getPosition(pt), dir = flat(b.subtract(me)), side = new Vec3(-dir.z, 0, dir.x);
        if (!(e instanceof Palco k)) return turn(mc, e, b, dir, side, t);
        return switch (cue) {
            case ENTRADA -> arrival(mc, k, b, me, dir, side, k.entryAge(pt), p, pt);
            case VIRADA -> turn(mc, e, b, dir, side, t);
            case QUEDA -> fall(mc, k, b, dir, side, t, p, pt);
            case GOLPE -> blow(mc, k, b, me, dir, side, t);
        };
    }

    private static Vec3[] arrival(Minecraft mc, Palco k, Vec3 b, Vec3 me, Vec3 dir, Vec3 side, float a, LocalPlayer p, float pt) {
        Palco.Marks m = k.marks();
        double s = scale(k);
        boolean up = k.rises();
        Vec3[] own = a < k.sign() ? null : coming(mc, k, b, me, dir, side, a, pt);
        if (own != null) return own;
        if (a < k.sign() && k.entrance() == Palco.Entrance.GATHER) { // 0.10.50: de trás da pessoa, com os monólitos em volta, a lente sobe com os fios até o nó no ar
            double u = smooth(a / k.sign()), turn = Math.toRadians(24 - 64 * u), r = Mth.lerp(u, me.distanceTo(b) + 4.5, 12);
            return new Vec3[] {b.subtract(dir.scale(Math.cos(turn) * r)).add(side.scale(Math.sin(turn) * r)).add(0, 2.4 - 1.3 * u, 0), b.add(0, 2.2 + 4.4 * u, 0)};
        }
        double first = Math.min(k.opens(), k.sign());
        if (a < first) { // o viajante pequeno, de baixo, com a sala ainda inteira na frente dele
            double u = a / first;
            return new Vec3[] {me.subtract(dir.scale(3.4 - 0.5 * u)).add(side.scale(1.3)).add(0, up ? 2 : 0.8, 0), b.add(0, up ? 2.4 - 2 * smooth(u) : 5 + 11 * smooth(u), 0)};
        }
        if (a < k.sign()) { // 0.10.46: as paredes caem para fora e a lente sobe atrás dele até caber o horizonte; ninguém apareceu ainda
            double u = smooth((a - first) / (k.sign() - first)), turn = Math.toRadians(14 - 34 * u), r = 3.6 + 8.5 * u;
            return clear(mc, me, me.subtract(dir.scale(Math.cos(turn) * r)).add(side.scale(Math.sin(turn) * r)).add(0, 1.4 + 5.6 * u, 0), b.add(dir.scale(8 * u)).add(0, 3.2 - 1.2 * u, 0), 0.26);
        }
        if (a < m.fall()) { // sob o teto que se abre, ou rente ao chão que incha
            double u = (a - k.sign()) / (m.fall() - k.sign());
            return up ? clear(mc, b, b.subtract(dir.scale(3 + 7 * s - u)).add(side.scale(3 * s + 1)).add(0, 1.1, 0), b.add(0, 0.6 + 2 * s * u, 0), s)
                    : clear(mc, b, b.subtract(dir.scale(10 - u)).add(side.scale(4)).add(0, 1.6, 0), b.add(0, 18.5, 0), 1);
        }
        if (a < m.name()) { // de longe e de lado: o corpo inteiro atravessa o quadro e bate
            double d = k.drop(pt), y = d == Palco.GONE ? up ? -3 * s : 16 * s : d < 0 ? Math.max(-4 * s, d * 0.4) : Math.min(16 * s, d * 0.75);
            return clear(mc, b, b.subtract(dir.scale(13 * s + 1.2 * (1 - s))).add(side.scale(9 * s)).add(0, 2.6 * s + 0.3 * (1 - s), 0), b.add(0, 6 * s + y, 0), s);
        }
        double u = Mth.clamp((a - m.name()) / (m.glide() - m.name()), 0, 1), from = 35, to = -25, near = 1, low = 2, high = 6.5; // o nome: cada chefe com a volta dele
        switch (k.entrance()) {
            case WAKE -> { from = -70; to = -20; low = 0.6; high = 3; near = 1.05; } // rente à água
            case ROLL -> { from = 60; to = 10; low = 1; high = 2.5; near = 0.95; }
            case WALK -> { from = 14; to = -6; low = 5; high = 6; near = 1.15 - 0.3 * u; } // quase de frente, chegando perto do rosto
            case GATHER -> { from = -30; to = 25; low = 11; high = 3.5; } // de cima para baixo
            case CLAW -> { from = 20; to = -45; low = 1; high = 4; }
            default -> { }
        }
        double turn = Math.toRadians(from + (to - from) * u), r = ((15 - 1.5 * u) * s + 1.2 * (1 - s)) * near;
        Vec3[] orbit = clear(mc, b, b.subtract(dir.scale(Math.cos(turn) * r)).add(side.scale(Math.sin(turn) * r)).add(0, (low + (high - low) * smooth(u)) * s, 0), b.add(0, 7.4 * s, 0), s);
        if (k.entrance() == Palco.Entrance.GATHER && a < m.name() + OPEN + 24) orbit = blend(crater(b, dir, side, a, m), orbit, smooth((a - m.name() - OPEN) / 24));
        return a <= m.glide() ? orbit : blend(orbit, rest(p, pt), smooth((a - m.glide()) / (m.end() - m.glide() - 2.0)));
    }

    /** 0.10.45: ticks do nome com a arena aberta no quadro, antes de voltar para perto dele. */
    private static final int OPEN = 26;
    /** A lente sobe e recua até passar da borda da sala: embaixo a arena que ele tomou, em volta o mar que nasceu com ela. Não encosta em paredes, porque passa por cima. */
    private static Vec3[] crater(Vec3 b, Vec3 dir, Vec3 side, float a, Palco.Marks m) {
        double u = smooth((a - m.slam() - 4) / (m.name() + OPEN - m.slam() - 4)), turn = Math.toRadians(30 - 55 * u), r = 6.5 + 16.5 * u;
        return new Vec3[] {b.subtract(dir.scale(Math.cos(turn) * r)).add(side.scale(Math.sin(turn) * r)).add(0, 2 + 9.5 * u * u, 0), b.add(dir.scale(5 * u)).add(0, 2.4 - 1.4 * u, 0)};
    }

    /** 0.10.41: do primeiro sinal até o nome, o plano segue o jeito de cada um chegar. Nulo usa o plano de quem cai do teto ou se puxa do chão. */
    private static Vec3[] coming(Minecraft mc, Palco k, Vec3 b, Vec3 me, Vec3 dir, Vec3 side, float a, float pt) {
        Palco.Marks m = k.marks();
        if (a >= m.name()) return null;
        double s = scale(k), tall = 13.4 * s;
        Vec3 way = k.path(pt), at = way == null ? b : b.add(way);
        double u = Mth.clamp((a - k.sign()) / (double) (m.slam() - k.sign()), 0, 1);
        return switch (k.entrance()) {
            case WAKE -> { // a lente quase na água, virando com a esteira; no salto ela fica embaixo dele
                Vec3 look = way == null || way.y < -1 ? new Vec3(at.x, b.y + 0.4, at.z) : at.add(0, tall * 0.45, 0);
                double calm = smooth((a - m.fall()) / 14);
                yield clear(mc, b, b.subtract(dir.scale(9 * s + 3 + 2 * s * calm)).add(side.scale(2.5 - 5 * u)).add(0, 0.8 + 0.8 * calm, 0), b.add(0, 1, 0).lerp(look, 0.75 + 0.25 * calm), s);
            }
            case ROLL -> // parada no lugar da pessoa, a lente gira de um lado ao outro atrás da bola
                clear(mc, b, b.subtract(dir.scale(11 * s + 2)).add(0, 1.3, 0), b.lerp(at, 0.85).add(0, tall * 0.35, 0), s);
            case WALK -> { // de frente e baixo, recuando no passo dele; o rosto cresce no quadro
                Vec3 head = at.add(0, tall * 0.78, 0);
                yield clear(mc, at, at.subtract(dir.scale(5.2 - 2 * smooth(u))).add(side.scale(1.4 - 1.1 * u)).add(0, 0.7 + 0.9 * u, 0), head, s);
            }
            case GATHER -> { // de baixo, girando devagar com as quatro matérias; depois desce junto com ele
                double turn = Math.toRadians(-40 + 70 * u), r = 12 - 5.5 * u, up = way == null ? 6.6 + 2 * smooth(u * 2) : way.y + tall * 0.5;
                Vec3[] low = clear(mc, b, b.subtract(dir.scale(Math.cos(turn) * r)).add(side.scale(Math.sin(turn) * r)).add(0, way == null ? 0.9 : 0.9 + way.y * 0.35, 0), b.add(0, up, 0), s);
                yield a < m.slam() + 4 ? low : blend(low, crater(b, dir, side, a, m), smooth((a - m.slam() - 4) / 12.0));
            }
            default -> null;
        };
    }

    /** O ombro do jogador, com o olhar que ele já tinha. */
    private static Vec3[] rest(LocalPlayer p, float pt) {
        Vec3 look = p.getViewVector(pt), eye = p.getEyePosition(pt);
        return new Vec3[] {eye.subtract(look.scale(3.4)).add(new Vec3(-look.z, 0, look.x).scale(0.8)).add(0, 0.3, 0), eye.add(look.scale(10))};
    }

    private static Vec3[] blend(Vec3[] a, Vec3[] b, double q) { return new Vec3[] {a[0].lerp(b[0], q), a[1].lerp(b[1], q)}; }

    /** Rente a ele enquanto resiste; a lente recua, o corpo tomba inteiro no quadro, e o plano fica até o silêncio. */
    private static Vec3[] fall(Minecraft mc, Palco k, Vec3 b, Vec3 dir, Vec3 side, float t, LocalPlayer p, float pt) {
        double s = scale(k), tall = 13.4 * s, reel = Math.max(1, k.floored() - 34), u = Mth.clamp((t - reel) / (length - reel), 0, 1), near = 9 * s + 1.6 - 1.2 * s * Math.min(1, t / reel);
        Vec3[] close = clear(mc, b, b.subtract(dir.scale(near)).add(side.scale(near * 0.35)).add(0, 1.1 * s + 0.3, 0), b.add(0, tall * 0.6, 0), s);
        double turn = Math.toRadians(20 + 45 * u), r = 15 * s + 2;
        Vec3[] wide = clear(mc, b, b.subtract(dir.scale(Math.cos(turn) * r)).add(side.scale(Math.sin(turn) * r)).add(0, (3 + 3.5 * u) * s + 0.6, 0), b.add(0, tall * (0.5 - 0.3 * smooth(u * 2)), 0), s);
        Vec3[] v = blend(new Vec3[] {homeAt, homeLook}, blend(close, wide, smooth((t - reel) / 16)), smooth(t / 8));
        return blend(v, rest(p, pt), smooth((t - length + 14) / 13));
    }

    /**
     * Baixo e de lado, os dois no quadro, enquanto ele arma e acerta; depois, por trás de quem caiu, com o chefe de pé ao fundo. 0.10.46: o plano de cima
     * ficava dentro do corpo dos grandes. A lente nunca passa entre os dois nem por cima da pessoa, e o lado é medido uma vez só, antes do primeiro quadro.
     */
    private static Vec3[] blow(Minecraft mc, Palco k, Vec3 b, Vec3 me, Vec3 dir, Vec3 side, float t) {
        double s = scale(k), tall = 13.4 * s;
        if (flank == 0) choose(mc, me, dir, side, 3.4 + 8 * s);
        side = side.scale(flank);
        if (t < Palco.HIT + 10) {
            double u = Mth.clamp(t / Palco.HIT, 0, 1), turn = Math.toRadians(25 + 45 * smooth(u)), r = (3.4 + 8 * s) * reach;
            double thrown = smooth((t - Palco.HIT) / 6); // depois do contato a lente vai com quem voa
            Vec3 look = me.add(0, 1, 0).lerp(b.add(0, tall * 0.55, 0), 0.5 - 0.35 * thrown);
            Vec3[] v = clear(mc, me, me.subtract(dir.scale(Math.cos(turn) * r)).add(side.scale(Math.sin(turn) * r)).add(0, 1.6 + 0.8 * s, 0), look, 0.26);
            return blend(new Vec3[] {homeAt, homeLook}, v, smooth(t / 9));
        }
        double u = (t - Palco.HIT - 10) / (Palco.END - Palco.HIT - 10);
        double back = (4 + 3 * s) * reach + 0.8 * u;
        return clear(mc, me, me.subtract(dir.scale(back)).add(side.scale(back * 0.55)).add(0, 1.9 + 1.2 * s + 0.6 * u, 0), me.add(0, 0.5, 0).lerp(b.add(0, tall * 0.42, 0), 0.22 + 0.1 * u), 0.26);
    }

    /** Mede os dois lados com os mesmos planos que vão à tela e fica com o da mão vazia, a menos que haja parede nele. */
    private static void choose(Minecraft mc, Vec3 me, Vec3 dir, Vec3 side, double r) {
        double left = room(mc, me, dir, side.scale(-1), r), right = room(mc, me, dir, side, r);
        flank = left > 0.8 || left >= right - 0.12 ? -1 : 1;
        reach = Mth.clamp(flank < 0 ? left : right, 0.45, 1);
    }
    private static double room(Minecraft mc, Vec3 me, Vec3 dir, Vec3 side, double r) {
        Vec3 from = me.add(0, 1.56, 0);
        double k = 1;
        for (int turn = 25; turn <= 70; turn += 15) {
            Vec3 to = me.subtract(dir.scale(Math.cos(Math.toRadians(turn)) * r)).add(side.scale(Math.sin(Math.toRadians(turn)) * r)).add(0, 2, 0);
            var h = mc.level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
            if (h.getType() != HitResult.Type.MISS) k = Math.min(k, (h.getLocation().distanceTo(from) - 0.6) / r);
        }
        return k;
    }

    /** Da câmera da luta para um três quartos baixo do chefe, uma aproximação lenta, e de volta. */
    private static Vec3[] turn(Minecraft mc, Entity e, Vec3 b, Vec3 dir, Vec3 side, float t) {
        double tall = Math.max(2, e.getBbHeight()), far = Math.max(4.5, tall * 1.15 + e.getBbWidth() * 0.5), u = Mth.clamp(t / length, 0, 1);
        Vec3 core = b.add(0, tall * 0.62, 0);
        Vec3[] s = clear(mc, b.add(0, Math.max(0, tall * 0.5 - 6), 0), b.subtract(dir.scale(far * (1 - 0.14 * u))).add(side.scale(far * (0.5 - 0.3 * u))).add(0, tall * 0.22 + 0.4, 0), core, 1);
        double q = Math.min(smooth(t / 9), smooth((length - t) / OUT));
        return new Vec3[] {homeAt.lerp(s[0], q), homeLook.lerp(s[1], q)};
    }

    /** Pilar ou parede no meio: a lente encosta do lado de cá, nunca atravessa. */
    private static Vec3[] clear(Minecraft mc, Vec3 foot, Vec3 at, Vec3 look, double s) {
        Vec3 from = foot.add(0, Math.max(1.4, 6 * s), 0);
        var h = mc.level.clip(new ClipContext(from, at, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        if (h.getType() != HitResult.Type.MISS && h.getLocation().distanceToSqr(from) > 9 * s * s) at = h.getLocation().add(from.subtract(h.getLocation()).normalize().scale(0.7 * Math.max(0.4, s)));
        return new Vec3[] {at, look};
    }

    private static Vec3 flat(Vec3 v) { Vec3 f = new Vec3(v.x, 0, v.z); return f.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : f.normalize(); }
    private static double smooth(double k) { k = Mth.clamp(k, 0, 1); return k * k * (3 - 2 * k); }

    // ------------------------------------------------------------------ tela
    /** Altura das barras, de 0 a 1: entram e saem deslizando. */
    static float bars(Minecraft mc, float t, float pt) {
        if (cue == Cue.GOLPE) return (float) smooth(t / 8);
        if (cue != Cue.ENTRADA) return (float) Math.min(smooth(t / 8), smooth((length - t) / 8));
        if (!(boss(mc) instanceof Palco k)) return 1;
        float a = k.entryAge(pt);
        return a <= k.marks().glide() ? 1 : (float) smooth((k.marks().end() - 2 - a) / 14);
    }

    static float black(float t) { return cue == Cue.ENTRADA ? Mth.clamp(1 - t / 10f, 0, 1) : cue == Cue.GOLPE ? Mth.clamp((t - length + 12) / 11, 0, 1) : 0; }

    static void overlay(GuiGraphics g, int w, int h, float t, float pt) {
        Minecraft mc = Minecraft.getInstance();
        Entity e = boss(mc);
        if (e == null) return;
        String key = "ohm.chefe." + BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
        if (cue == Cue.VIRADA) {
            float s = Mth.clamp(Math.min((t - 9) / 6, (length - 5 - t) / 7), 0, 1);
            if (s <= 0) return;
            boolean last = e instanceof com.ohm.entity.Devorador d && d.stage() == 2;
            title(g, mc.font, Component.translatable(key + (last ? ".fase3" : ".fase2")).getString(), Component.translatable(last ? "ohm.chefe.fase3" : "ohm.chefe.fase2").getString(), w, h * 0.7f, s, t * 0.02f, 0xF5ECD8, 0x7FC7A6, 2.1f);
            return;
        }
        if (!(e instanceof Palco k)) return;
        String name = e.getDisplayName().getString();
        switch (cue) {
            case ENTRADA -> {
                float a = k.entryAge(pt), from = k.marks().name(), s = shown(a, from, k.marks().glide() + 6);
                if (s > 0) title(g, mc.font, name, Component.translatable(key + ".sub").getString(), w, h * 0.66f, s, (a - from) * 0.035f, 0xF5ECD8, 0xC9A55A, 3);
            }
            case QUEDA -> {
                float from = k.floored() + 5, s = shown(t, from, length - 5);
                if (s > 0) title(g, mc.font, name, Component.translatable(key + ".queda").getString(), w, h * 0.66f, s, (t - from) * 0.04f, 0xF5ECD8, 0xC9A55A, 2.4f);
            }
            default -> {
                float from = Palco.HIT + 12, s = shown(t, from, length + 6);
                if (s > 0) title(g, mc.font, Component.translatable("ohm.chefe.golpe").getString(), Component.translatable(key + ".golpe").getString(), w, h * 0.66f, s, (t - from) * 0.03f, 0xE9D6C8, 0xB0483A, 2.4f);
            }
        }
    }

    private static float shown(float a, float from, float to) { return Mth.clamp(Math.min((a - from) / 7, (to - a) / 9), 0, 1); }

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
    /** Horizonte e alto do céu na segunda fase de cada chefe; a primeira é o mesmo carvão para todos. */
    private record Tint(Vec3 low, Vec3 high) {}
    private static final Tint COPPER = new Tint(new Vec3(0.10, 0.28, 0.22), new Vec3(0.02, 0.07, 0.06)), WATER = new Tint(new Vec3(0.06, 0.20, 0.30), new Vec3(0.01, 0.045, 0.08)),
            FORGE = new Tint(new Vec3(0.34, 0.17, 0.07), new Vec3(0.07, 0.035, 0.02)), VEIL = new Tint(new Vec3(0.21, 0.23, 0.30), new Vec3(0.03, 0.035, 0.06)), FLESH = new Tint(new Vec3(0.30, 0.06, 0.09), new Vec3(0.06, 0.01, 0.025));
    /** 0.10.39: um céu por manto de Ezran, na ordem deles. */
    private static final Tint[] ROBES = {dusk(0.36, 0.17, 0.05), dusk(0.10, 0.24, 0.36), dusk(0.26, 0.20, 0.10), dusk(0.21, 0.14, 0.38), dusk(0.30, 0.31, 0.32), dusk(0.38, 0.13, 0.04), dusk(0.22, 0.26, 0.42), dusk(0.27, 0.19, 0.30), dusk(0.26, 0.24, 0.30)};
    private static Tint dusk(double r, double g, double b) { return new Tint(new Vec3(r, g, b), new Vec3(r * 0.2, g * 0.2, b * 0.2)); }
    private static Tint tint = COPPER;
    private static float dark, late, darkWas;
    /** 0.10.50: o presságio. Cada monólito aceso escurece o céu um pouco, antes de haver chefe; apaga-se sozinho se ninguém o renova. */
    private static float omen;
    private static int omenLeft;
    public static void omen(int lit) { omen = Mth.clamp(lit, 0, 4) * 0.19f; omenLeft = 60; }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        darkWas = dark;
        float d = 0, v = 0;
        if (mc.level != null && mc.player != null && ClientGuild.inYard()) {
            if (mc.isPaused()) return;
            for (Entity e : mc.level.entitiesForRendering()) if (e instanceof Palco k && (k.landed() || k.entering() && k.entryAge(0) >= k.opens())) {
                d = 1;
                v = k.act() >= 2 || e instanceof com.ohm.entity.Ezran ? 1 : 0.5f; // 0.10.46: ao ar livre o horizonte já tem meia cor do lugar; a arena do Ezran nasce com a cor inteira do manto
                com.ohm.client.vfx.BossScenes.charge(e);
                if (e instanceof com.ohm.entity.Ezran z) com.ohm.client.vfx.EzranScenes.ambient(z);
                tint = switch (e) {
                    case com.ohm.entity.QuebraRodas q -> WATER;
                    case com.ohm.entity.Dorso q -> FORGE;
                    case com.ohm.entity.Iven q -> VEIL;
                    case com.ohm.entity.Devorador q -> FLESH;
                    case com.ohm.entity.Ezran q -> ROBES[q.robe()]; // o horizonte veste a mesma cor dele
                    default -> COPPER;
                };
            } else if (e instanceof com.ohm.entity.Orbe o) com.ohm.client.vfx.EzranScenes.flight(o);
            else if (e instanceof com.ohm.entity.Iven i && i.isAlive() && i.late()) d = 1;
        }
        if (omenLeft > 0) omenLeft--; else omen = 0;
        if (omen > d) { d = omen; tint = ROBES[8]; v = Math.max(v, 0.6f); }
        dark += Mth.clamp(d - dark, -0.05f, 0.06f);
        late += Mth.clamp(v - late, -0.05f, 0.04f);
    }

    /** Céu da luta: carvão com a borda clara; na segunda fase, o horizonte toma a cor de cada chefe. */
    public static Vec3 sky(Vec3 was, boolean low) {
        if (dark <= 0.001f && darkWas <= 0.001f) return was;
        return was.lerp((low ? new Vec3(0.17, 0.16, 0.15) : new Vec3(0.012, 0.012, 0.016)).lerp(low ? tint.low : tint.high, late), dark);
    }

    /** 0 fora da sala mudada; 1 com o chão escuro em volta: a névoa esconde onde a sala acaba. */
    public static float haze() { return dark; }
}
