package com.ohm.client.hud;

import com.ohm.OhmMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Falas e avisos na tela. Tipos: 0 = fala (quem fala + linha, em fila), 1 = aviso curto,
 * 2 = dica de controle (canto, com mais tempo). Textos sempre por chave de tradução.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Subtitles {
    private record Line(int kind, String speaker, String key, long[] start) {}

    private static final Deque<Line> dialogue = new ArrayDeque<>();
    private static Line notice, hint;

    private Subtitles() {}

    public static void say(int kind, String speaker, String key) {
        Line l = new Line(kind, speaker, key, new long[] {0});
        switch (kind) {
            case 0 -> {
                if (dialogue.size() < 40) dialogue.add(l);
            }
            case 1 -> { l.start[0] = now(); notice = l; }
            default -> { l.start[0] = now(); hint = l; }
        }
    }

    public static void clear() {
        Voices.cut();
        dialogue.clear();
        notice = null;
        hint = null;
    }

    private static long now() {
        return System.currentTimeMillis();
    }

    private static long duration(Line l) {
        int len = l.key.startsWith("@") ? 0 : Component.translatable(l.key).getString().length();
        return switch (l.kind) {
            case 0 -> 2200 + len * 55L;
            case 1 -> 3600;
            default -> 7000;
        };
    }

    /** Quem trata os marcadores da fila ("@fim", "@som:x"): recebe o texto depois do "@". */
    public static java.util.function.Consumer<String> markerHandler = k -> { };

    /** Fala já exibida alguma vez e ainda não terminou (inclui pausas). */
    /** O jogador avança a fala atual (a próxima entra já, sem acelerar a cena). */
    public static void advance() {
        Line d = dialogue.peek();
        if (d != null && !d.key.startsWith("@") && d.start[0] != 0 && now() - d.start[0] > 500) {
            dialogue.poll();
            Voices.cut();
        }
    }

    public static boolean speaking() {
        return !dialogue.isEmpty();
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void render(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui && !com.ohm.client.cinema.Cinema.active()) return;
        GuiGraphics g = event.getGuiGraphics();
        Font font = mc.font;
        int w = g.guiWidth(), h = g.guiHeight();
        long t = now();
        g.pose().pushPose();
        g.pose().translate(0, 0, 500);
        Line d = dialogue.peek();
        // Marcadores: "@pausa:N" (N ticks de silêncio) e "@x" (avisa quem escuta, sem mostrar nada).
        while (d != null && d.key.startsWith("@")) {
            if (d.start[0] == 0) d.start[0] = t;
            if (d.key.startsWith("@pausa:")) {
                long ms = Long.parseLong(d.key.substring(7)) * 50L;
                if (t - d.start[0] < ms) break;
                dialogue.poll();
            } else {
                dialogue.poll();
                markerHandler.accept(d.key.substring(1));
            }
            d = dialogue.peek();
        }
        if (d != null && d.key.startsWith("@")) d = null;
        if (d != null) {
            if (d.start[0] == 0) {
                d.start[0] = t;
                Voices.speak(d.speaker, Component.translatable(d.key).getString());
            }
            long age = t - d.start[0];
            if (age > duration(d)) {
                dialogue.poll();
            } else {
                float a = fade(age, duration(d));
                int y = h - (com.ohm.client.cinema.Cinema.active() ? 46 : 78);
                List<FormattedCharSequence> lines = font.split(Component.translatable(d.key), Math.min(320, w - 40));
                int boxW = 0;
                for (FormattedCharSequence s : lines) boxW = Math.max(boxW, font.width(s));
                int top = y - (lines.size() - 1) * 10 - (d.speaker.isEmpty() ? 0 : 11);
                g.fill(w / 2 - boxW / 2 - 8, top - 5, w / 2 + boxW / 2 + 8, y + 13, alpha(0x000000, a * 0.55f));
                if (!d.speaker.isEmpty()) {
                    Component sp = d.speaker.equals("%jogador") ? Component.literal(playerName())
                            : Component.translatable(d.speaker);
                    g.drawString(font, sp, w / 2 - font.width(sp) / 2, top, alpha(0xC5904B, a), false);
                    top += 11;
                }
                for (FormattedCharSequence s : lines) {
                    g.drawString(font, s, w / 2 - font.width(s) / 2, top, alpha(0xF5E6C3, a), false);
                    top += 10;
                }
            }
        }
        if (notice != null) {
            long age = t - notice.start[0];
            if (age > duration(notice)) notice = null;
            else {
                float a = fade(age, duration(notice));
                int y = h / 3;
                for (FormattedCharSequence c : font.split(Component.translatable(notice.key), Math.min(w - 40, 300))) {
                    g.drawString(font, c, w / 2 - font.width(c) / 2, y, alpha(0xE8DCC0, a), true);
                    y += 10;
                }
            }
        }
        if (hint != null) {
            long age = t - hint.start[0];
            if (age > duration(hint)) hint = null;
            else {
                float a = fade(age, duration(hint));
                List<FormattedCharSequence> lines = font.split(Component.translatable(hint.key), 190);
                int x = 10, y = h / 2 - 20;
                g.fill(x - 4, y - 5, x + 194, y + lines.size() * 10 + 3, alpha(0x0B0E14, a * 0.7f));
                g.fill(x - 4, y - 5, x - 2, y + lines.size() * 10 + 3, alpha(0xA58AF0, a));
                for (FormattedCharSequence s : lines) {
                    g.drawString(font, s, x + 2, y, alpha(0xE8DCC0, a), false);
                    y += 10;
                }
            }
        }
        g.pose().popPose();
    }

    private static String playerName() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return "Viajante";
        com.ohm.profile.OhmProfile p = com.ohm.client.ClientState.profileOf(mc.player.getUUID());
        return p == null || p.name().isBlank() ? mc.player.getName().getString() : p.name();
    }

    private static float fade(long age, long dur) {
        return Mth.clamp(Math.min(age / 250f, (dur - age) / 400f), 0f, 1f);
    }

    public static int alpha(int rgb, float a) {
        return ((int) (Mth.clamp(a, 0, 1) * 255) << 24) | (rgb & 0xFFFFFF);
    }

    /** Enter (fora de telas) ou clique durante as cenas avança a fala atual. */
    @SubscribeEvent
    public static void key(net.neoforged.neoforge.client.event.InputEvent.Key event) {
        if (event.getAction() == 1 && (event.getKey() == 257 || event.getKey() == 335) && Minecraft.getInstance().screen == null) advance();
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
        com.ohm.client.ClientState.reset();
    }
}
