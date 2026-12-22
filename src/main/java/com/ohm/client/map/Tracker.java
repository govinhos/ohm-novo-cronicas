package com.ohm.client.map;

import com.ohm.OhmMod;
import com.ohm.campaign.Atlas;
import com.ohm.campaign.Layout;
import com.ohm.campaign.Place;
import com.ohm.campaign.Quest;
import com.ohm.client.ClientGuild;
import com.ohm.client.ClientState;
import com.ohm.client.Controls;
import com.ohm.client.InputGate;
import com.ohm.client.cinema.Cinema;
import com.ohm.entity.Survivor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * O que o viajante está seguindo (0.9.1). Mapa, HUD, sinais e diário perguntam aqui; a resposta vem de {@link Quest} com o
 * estado que o servidor mandou, então os quatro sempre concordam.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Tracker {
    public static final KeyMapping MAP = new KeyMapping("ohm.tecla.mapa", com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, "ohm.tecla.categoria");
    /** Tempo do "feito" na HUD antes do próximo passo entrar. */
    static final long DONE_MS = 2200;

    /** Destino atual: título em dourado, ação curta, lugar e sinal. {@code quest} é null para marcas e lugares. */
    public record Goal(String id, Component title, Component action, Vec3 at, Quest.Mark mark, Quest.Step step) {}

    /** Marca pessoal, já lida do anexo. */
    public record Pin(int id, int x, int z, Quest.Mark mark, String name) {
        public Component label() { return name.isEmpty() ? Component.translatable("ohm.mapa.marca") : Component.literal(name); }
    }

    private static CompoundTag atlas = new CompoundTag();
    private static List<Quest.Step> steps = List.of();
    private static List<Pin> pins = List.of();
    private static Goal goal, done;
    private static long doneAt, goalAt;
    private static Boolean otherMap;
    static final Route route = new Route();

    private Tracker() {}

    public static void atlas(CompoundTag t) {
        atlas = t;
        List<Pin> out = new ArrayList<>();
        ListTag l = t.getList("marcas", Tag.TAG_COMPOUND);
        String dim = Layout.ELDHOLLOW.location().toString();
        for (int i = 0; i < l.size(); i++) {
            CompoundTag m = l.getCompound(i);
            if (m.getString("dim").equals(dim)) out.add(new Pin(m.getInt("id"), m.getInt("x"), m.getInt("z"), Atlas.PINS[Mth.clamp(m.getInt("sinal"), 0, Atlas.PINS.length - 1)], m.getString("nome")));
        }
        pins = out;
    }

    public static String following() { return atlas.getString("seguir"); }
    public static List<Quest.Step> steps() { return steps; }
    public static List<Pin> pins() { return pins; }
    public static Goal goal() { return goal; }
    static Goal done() { return System.currentTimeMillis() - doneAt < DONE_MS ? done : null; }
    static float doneAge() { return (System.currentTimeMillis() - doneAt) / (float) DONE_MS; }
    static float goalAge() { return Math.min(1, (System.currentTimeMillis() - goalAt) / 350f); }
    public static boolean knows(Place p) { return Atlas.known(atlas, p) > 0 && p.at() != null; }
    public static boolean visited(Place p) { return Atlas.known(atlas, p) == Atlas.VISITED; }
    public static boolean visited(com.ohm.campaign.Region r) { return Atlas.known(atlas, Layout.ELDHOLLOW, r.id()) == Atlas.VISITED; }

    /** Seguir uma missão, lugar ou marca; pedir de novo o que já é seguido volta à missão principal. */
    public static void follow(String what) { ClientGuild.ask("seguir:" + (what.equals(following()) && !what.isEmpty() ? "" : what), 0); }

    /** Outro mapa instalado: o nosso disco sai de cena para não haver dois, mas o objetivo e a bússola ficam. */
    public static boolean otherMap() {
        if (otherMap == null) otherMap = ModList.get().isLoaded("journeymap") || ModList.get().isLoaded("xaerominimap") || ModList.get().isLoaded("xaerominimapfair") || ModList.get().isLoaded("voxelmap");
        return otherMap;
    }

    static boolean disc() { return Controls.minimap() == 1 || Controls.minimap() == 0 && !otherMap(); }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) return;
        boolean here = ClientState.inCampaign() && ClientState.journey().stage() >= com.ohm.campaign.JourneyData.FREE;
        while (MAP.consumeClick()) if (here && mc.screen == null && !Cinema.active() && !InputGate.locked() && !ClientGuild.inYard()) mc.setScreen(new MapScreen(null));
        if (!here) return;
        if (!Cinema.active() && !atlas.getString("mundo").isEmpty()) MapData.tick(mc, atlas.getString("mundo"));
        if (p.tickCount % 5 != 0) return;
        List<Quest.Step> now = Quest.active(ClientState.journey(), ClientGuild.guild());
        Goal next = resolve(mc, now);
        boolean changed = goal == null ? next != null : next == null || !next.id.equals(goal.id);
        if (changed) {
            // "Feito" só quando o passo saiu da lista; trocar o que se segue não conclui nada.
            if (goal != null && goal.step != null && now.stream().noneMatch(s -> s.id().equals(goal.id)) && !steps.isEmpty()) { done = goal; doneAt = System.currentTimeMillis(); }
            goalAt = System.currentTimeMillis() + (done() != null ? DONE_MS : 0);
        }
        steps = now;
        goal = next;
        if (!Cinema.active() && !ClientGuild.inYard()) route.update(p.position(), next == null ? null : next.at, p.tickCount);
    }

    private static Goal resolve(Minecraft mc, List<Quest.Step> now) {
        String f = following();
        if (f.length() > 1 && (f.charAt(0) == 'm' || f.charAt(0) == 'l')) {
            int n = f.charAt(1) >= '0' && f.charAt(1) <= '9' ? Integer.parseInt(f.substring(1)) : -1;
            if (f.charAt(0) == 'm') {
                for (Pin m : pins) if (m.id == n) return new Goal(f, Component.translatable("ohm.mapa.seguindo"), m.label(), new Vec3(m.x + 0.5, Layout.GROUND, m.z + 0.5), m.mark, null);
            } else if (n >= 0 && n < Place.values().length && knows(Place.values()[n])) {
                Place pl = Place.values()[n];
                return new Goal(f, Component.translatable("ohm.mapa.seguindo"), Component.translatable(pl.key()), pl.at(), pl.mark, null);
            }
        }
        Quest.Step s = Quest.tracked(now, f);
        if (s == null) return null;
        Vec3 at = s.at();
        // O NPC de verdade, quando já está à vista do jogo: Tess muda de lugar durante o prólogo.
        if (s.who() != null && mc.player.distanceToSqr(at) < 64 * 64) for (Entity e : mc.level.entitiesForRendering())
            if (e instanceof Survivor v && v.role() == s.who() && !v.brief() && !v.isInvisible() && v.distanceToSqr(at) < 48 * 48) { at = v.position(); break; }
        return new Goal(s.id(), Component.translatable(s.title()), Component.translatable(s.action()), at, s.mark(), s);
    }

    /** Ângulo do destino em relação ao olhar: 0 à frente, positivo à direita. Segue o caminho, não a linha reta. */
    static float bearing(LocalPlayer p, float pt) {
        if (goal == null) return 0;
        Vec3 me = p.getPosition(pt), to = route.ahead(me, 9);
        if (to == null) to = goal.at;
        return Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(to.z - me.z, to.x - me.x)) - 90 - p.getViewYRot(pt));
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        MapData.close();
        atlas = new CompoundTag();
        steps = List.of();
        pins = List.of();
        goal = done = null;
        route.update(Vec3.ZERO, null, 0);
    }
}
