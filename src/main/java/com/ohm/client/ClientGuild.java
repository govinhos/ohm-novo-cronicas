package com.ohm.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.ohm.OhmMod;
import com.ohm.campaign.Guide;
import com.ohm.campaign.Guild;
import com.ohm.campaign.JourneyData;
import com.ohm.client.cinema.Cinema;
import com.ohm.client.ficha.FichaScreen;
import com.ohm.client.hud.GuideScreen;
import com.ohm.client.yard.ReportScreen;
import com.ohm.client.yard.YardScreen;
import com.ohm.net.Payloads;
import com.ohm.progress.Mastery;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Espelho local da Guilda (0.9.0): maestria, capítulo, pátio e as duas teclas novas (guia e montaria). As telas só leem
 * daqui e só pedem por {@link #ask}; quem decide é o servidor.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class ClientGuild {
    public static final KeyMapping GUIDE = new KeyMapping("ohm.tecla.guia", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "ohm.tecla.categoria");
    public static final KeyMapping MOUNT = new KeyMapping("ohm.tecla.montaria", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M, "ohm.tecla.categoria");

    private static Mastery mastery = new Mastery(new CompoundTag());
    private static CompoundTag guild = new CompoundTag(), yard = new CompoundTag();
    /** Último ganho de experiência e quando chegou (a HUD soma os que chegam juntos). */
    private static CompoundTag gain;
    private static long gainAt;
    /** Tela pedida pelo servidor no meio de uma conversa: abre quando o controle volta. */
    private static boolean yardPending;
    /** O jogador pediu para ser levado ao pátio (marca com distância na HUD). */
    private static boolean marked;

    private ClientGuild() {}

    public static Mastery mastery() { return mastery; }
    public static CompoundTag guild() { return guild; }
    public static CompoundTag yard() { return yard; }
    public static boolean inYard() { return !yard.isEmpty(); }
    public static int q1() { return guild.getInt(Guild.Q1); }
    public static int q2() { return guild.getInt(Guild.Q2); }
    public static boolean hasMount() { return guild.getBoolean(Guild.HALE); }
    public static CompoundTag gain() { return gain; }
    public static long gainAt() { return gainAt; }
    public static boolean marked() { return marked; }
    public static void mark(boolean on) { marked = on; }
    public static boolean freshPage() { return Guide.fresh(ClientState.journey(), ClientState.tutorial(), guild); }
    public static boolean pageOpen(Guide.Page p) { return Guide.open(p, ClientState.journey(), ClientState.tutorial(), guild); }

    public static void ask(String action, int arg) { PacketDistributor.sendToServer(new Payloads.Action(action, arg)); }

    public static void receive(String kind, CompoundTag tag) {
        Minecraft mc = Minecraft.getInstance();
        switch (kind) {
            case "maestria" -> mastery = new Mastery(tag);
            case "guilda" -> guild = tag;
            case "ganho" -> {
                long now = System.currentTimeMillis();
                if (gain != null && now - gainAt < 1200 && gain.getString("de").equals(tag.getString("de"))) {
                    tag.putInt("xp", tag.getInt("xp") + gain.getInt("xp"));
                    tag.putInt("sobe", Math.max(tag.getInt("sobe"), gain.getInt("sobe")));
                }
                gain = tag;
                gainAt = now;
            }
            case "patio" -> {
                yard = tag;
                if (tag.isEmpty() && (mc.screen instanceof YardScreen || mc.screen instanceof ReportScreen)) mc.setScreen(null);
            }
            case "patio_abrir" -> yardPending = true;
            case "relatorio" -> mc.setScreen(new ReportScreen(tag));
            case "ficha" -> { if (mc.player != null && mc.screen == null) mc.setScreen(new FichaScreen(mc.player)); }
            default -> OhmMod.LOGGER.warn("[OHM] estado desconhecido: {}", kind);
        }
    }

    /** Objetivo do capítulo da Guilda, ou o do prólogo enquanto ele não começou. */
    public static String objective() {
        JourneyData j = ClientState.journey();
        if (!j.has(JourneyData.F_CITY_DONE)) return j.objectiveKey();
        return switch (q1()) {
            case 0 -> "ohm.obj.q01.volta";
            case 1 -> "";
            case 2 -> "ohm.obj.q01.serah";
            case 3 -> hasMount() ? "ohm.obj.q01.garrick" : "ohm.obj.q01.hale";
            default -> q2() == 0 ? "ohm.obj.q02.prova" : q2() == 1 ? "ohm.obj.q02.volta" : "ohm.obj.q02.fim";
        };
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !ClientState.inCampaign()) {
            while (GUIDE.consumeClick() || MOUNT.consumeClick()) { /* fora da campanha não fazem nada */ }
            return;
        }
        boolean free = !Cinema.active() && mc.screen == null && !InputGate.locked();
        while (GUIDE.consumeClick()) {
            if (!free || ClientState.journey().stage() < JourneyData.FREE) continue;
            mc.setScreen(inYard() ? new YardScreen() : new GuideScreen(null));
            free = false;
        }
        while (MOUNT.consumeClick()) if (free && hasMount()) ask("montaria", 0);
        if (yardPending && free) {
            yardPending = false;
            mc.setScreen(new YardScreen());
        }
        if (marked && mc.player.distanceToSqr(com.ohm.campaign.City.garrick()) < 64) marked = false;
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        mastery = new Mastery(new CompoundTag());
        guild = new CompoundTag();
        yard = new CompoundTag();
        gain = null;
        yardPending = marked = false;
    }
}
