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
import com.ohm.client.yard.PathScreen;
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

    /** Árvore de habilidades (0.10.48). Se K já tem dono (a tela de técnicas do Epic Fight usa K), quem muda é esta: a tela sempre diz a tecla em uso. */
    public static final KeyMapping TREE = new KeyMapping("ohm.tecla.arvore", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "ohm.tecla.categoria");
    /** A árvore existe agora? Na Arena de testes, sempre; fora dela, com uma Manifestação. */
    public static boolean tree() { return inLab() || AethrKeys.on(); }
    public static net.minecraft.network.chat.Component treeKey() { return TREE.isUnbound() ? net.minecraft.network.chat.Component.literal("-") : TREE.getTranslatedKeyMessage(); }

    private static Mastery mastery = new Mastery(new CompoundTag());
    private static CompoundTag guild = new CompoundTag(), yard = new CompoundTag(), bestiary = new CompoundTag();
    /** Último ganho de experiência e quando chegou (a HUD soma os que chegam juntos). */
    private static CompoundTag gain;
    private static long gainAt;
    /** Materiais recebidos há pouco, do mais novo ao mais antigo (0.10.0). */
    public record Find(CompoundTag tag, long at) {}
    private static final java.util.LinkedList<Find> finds = new java.util.LinkedList<>();
    /** Tela pedida pelo servidor no meio de uma conversa: abre quando o controle volta. */
    private static boolean yardPending, pathPending;

    private ClientGuild() {}

    public static Mastery mastery() { return mastery; }
    public static CompoundTag guild() { return guild; }
    public static CompoundTag yard() { return yard; }
    public static CompoundTag bestiary() { return bestiary; }
    public static boolean inYard() { return !yard.isEmpty(); }
    public static int q1() { return guild.getInt(Guild.Q1); }
    public static int q2() { return guild.getInt(Guild.Q2); }
    public static boolean hasMount() { return guild.getBoolean(Guild.HALE); }
    public static CompoundTag gain() { return gain; }
    public static long gainAt() { return gainAt; }
    public static java.util.List<Find> finds() { return finds; }
    /** Leva ao pátio: o mapa e a HUD passam a seguir o lugar até a chegada (0.9.1). */
    public static void toYard() { ask("seguir:l" + com.ohm.campaign.Place.PATIO.ordinal(), 0); }
    public static boolean freshPage() { return Guide.fresh(ClientState.journey(), ClientState.tutorial(), guild); }
    public static boolean pageOpen(Guide.Page p) { return Guide.open(p, ClientState.journey(), ClientState.tutorial(), guild); }

    public static void ask(String action, int arg) { PacketDistributor.sendToServer(new Payloads.Action(action, arg)); }

    public static void receive(String kind, CompoundTag tag) {
        Minecraft mc = Minecraft.getInstance();
        switch (kind) {
            case "maestria" -> mastery = new Mastery(tag);
            case "guilda" -> guild = tag;
            case "bestiario" -> bestiary = tag;
            case "especies" -> com.ohm.creature.Creatures.receive(tag);
            case "atlas" -> com.ohm.client.map.Tracker.atlas(tag);
            case "ganho" -> {
                long now = System.currentTimeMillis();
                if (gain != null && now - gainAt < 1200 && gain.getString("de").equals(tag.getString("de"))) {
                    tag.putInt("xp", tag.getInt("xp") + gain.getInt("xp"));
                    tag.putInt("sobe", Math.max(tag.getInt("sobe"), gain.getInt("sobe")));
                }
                gain = tag;
                gainAt = now;
            }
            case "achado" -> { finds.addFirst(new Find(tag, System.currentTimeMillis())); while (finds.size() > 3) finds.removeLast(); }
            case "trofeu" -> com.ohm.client.render.TrophyView.receive(tag);
            case "patio" -> {
                int was = lab();
                yard = tag;
                if (was != lab() && mc.screen instanceof YardScreen y) y.refresh();
                if (tag.isEmpty() && (mc.screen instanceof YardScreen || mc.screen instanceof PathScreen || mc.screen instanceof ReportScreen)) mc.setScreen(null);
            }
            case "patio_abrir" -> yardPending = true;
            case "oficina" -> {
                com.ohm.client.yard.WorkshopScreen.receive(tag);
                if (tag.getBoolean("abrir") && !(mc.screen instanceof com.ohm.client.yard.WorkshopScreen)) mc.setScreen(new com.ohm.client.yard.WorkshopScreen(mc.screen));
            }
            case "feitico" -> com.ohm.client.render.SpellMarks.receive(tag);
            case "arma" -> com.ohm.client.render.WeaponMarks.receive(tag);
            case "poder" -> AethrKeys.receive(tag);
            case "controle" -> com.ohm.client.hud.Plates.control(tag.getInt("id"), tag.getInt("tipo"));
            case "hora" -> { var slowed = mc.level == null ? null : mc.level.getEntity(tag.getInt("id")); if (slowed != null) com.ohm.combat.Lei.heard(slowed, tag.getFloat("ritmo")); }
            case "esquiva" -> com.ohm.combat.Vigor.told = tag.getFloat("preco");
            case "ar_preso" -> Airborne.bar(tag.getBoolean("preso"), tag.getBoolean("espera"));
            case "caminho_abrir" -> pathPending = true;
            case "relatorio" -> mc.setScreen(new ReportScreen(tag));
            case "ficha" -> { if (mc.player != null && mc.screen == null) mc.setScreen(new FichaScreen(mc.player)); }
            default -> OhmMod.LOGGER.warn("[OHM] estado desconhecido: {}", kind);
        }
    }

    /** Interruptores da bancada da Arena ({@link com.ohm.yard.Lab}); 0 fora dela. */
    public static int lab() { return yard.getInt("bancada"); }
    public static boolean lab(int bit) { return (lab() & bit) != 0; }
    /** A Arena do criador está aberta, com a bancada valendo? */
    public static boolean inLab() { return yard.contains("bancada"); }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !ClientState.inCampaign()) {
            while (GUIDE.consumeClick() || MOUNT.consumeClick() || TREE.consumeClick()) { /* fora da campanha não fazem nada */ }
            return;
        }
        boolean free = !Cinema.active() && mc.screen == null && !InputGate.locked();
        while (GUIDE.consumeClick()) {
            if (!free || ClientState.journey().stage() < JourneyData.FREE) continue;
            mc.setScreen(inYard() ? yard.contains("caminho") ? new PathScreen() : new YardScreen() : new GuideScreen(null));
            free = false;
        }
        while (TREE.consumeClick()) if (free && tree()) { mc.setScreen(new com.ohm.client.yard.TrailScreen(null)); free = false; }
        while (MOUNT.consumeClick()) if (free && hasMount()) ask("montaria", 0);
        if (yardPending && free) {
            yardPending = false;
            mc.setScreen(new YardScreen());
        } else if (pathPending && free) {
            pathPending = false;
            mc.setScreen(new PathScreen());
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        mastery = new Mastery(new CompoundTag());
        guild = new CompoundTag();
        yard = new CompoundTag();
        bestiary = new CompoundTag();
        com.ohm.creature.Creatures.receive(new CompoundTag()); // os perfis do servidor ficam nele
        gain = null;
        finds.clear();
        yardPending = pathPending = false;
    }
}
