package com.ohm.client.hud;

import com.ohm.client.ClientGuild;
import com.ohm.client.Controls;
import com.ohm.client.ui.Serif;
import com.ohm.mount.Bruma;
import com.ohm.progress.Node;
import com.ohm.yard.Yard;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Peças da Guilda na HUD (0.9.0): livro do guia, experiência ganha, fôlego da montaria, caminho do pátio e o quadro do
 * exercício. Tudo no canto direito, sob o objetivo; em luta, conversa e cena o livro e o caminho somem.
 */
final class LanternHud {
    private static final int GOLD = 0xD9B25F, INK = 0xF2E8D5, MUTED = 0xB4B8BE, FLAME = 0xFFB347, CORAL = 0xF08A78;
    private static final long GAIN_MS = 3200;

    private LanternHud() {}

    /** @param calm sem inimigo nem conversa; @param edge borda esquerda do quadro do objetivo; @param under y logo abaixo dele */
    static void render(GuiGraphics g, Font font, LocalPlayer p, int w, int h, boolean calm, int edge, int under, float pt) {
        if (ClientGuild.inYard()) yard(g, font, w);
        else if (calm) {
            book(g, font, p, edge, pt);
        }
        gain(g, font, w, ClientGuild.inYard() ? 122 : under + 6);
        finds(g, font, w, (ClientGuild.inYard() ? 122 : under + 6) + 24);
        if (p.getVehicle() instanceof Bruma b) breath(g, w, h, b);
    }

    private static int col(int rgb, float a) { return (int) (Mth.clamp(a, 0, 1) * 255) << 24 | rgb; }

    /** Livro em traço marfim, com a tecla embaixo. Ponto dourado: há página nova. */
    private static void book(GuiGraphics g, Font font, LocalPlayer p, int edge, float pt) {
        if (!Controls.guideIcon()) return;
        int x = edge - 24, y = 8, c = col(INK, 0.9f);
        g.fill(x - 3, y - 3, x + 19, y + 24, 0x70080606);
        g.fill(x, y + 1, x + 8, y + 2, c);
        g.fill(x + 9, y + 1, x + 17, y + 2, c);
        g.fill(x, y + 1, x + 1, y + 11, c);
        g.fill(x + 16, y + 1, x + 17, y + 11, c);
        g.fill(x, y + 10, x + 8, y + 11, c);
        g.fill(x + 9, y + 10, x + 17, y + 11, c);
        g.fill(x + 8, y + 2, x + 9, y + 12, c);
        g.fill(x + 3, y + 4, x + 6, y + 5, col(GOLD, 0.9f));
        g.fill(x + 3, y + 7, x + 6, y + 8, col(MUTED, 0.7f));
        g.fill(x + 11, y + 4, x + 14, y + 5, col(MUTED, 0.7f));
        g.fill(x + 11, y + 7, x + 14, y + 8, col(MUTED, 0.7f));
        String k = ClientGuild.GUIDE.isUnbound() ? "-" : ClientGuild.GUIDE.getTranslatedKeyMessage().getString();
        g.drawString(font, k, x + 9 - font.width(k) / 2, y + 14, col(MUTED, 1), false);
        if (ClientGuild.freshPage()) Serif.diamond(g, x + 17, y, 3, col(GOLD, 0.75f + 0.25f * Mth.sin((p.tickCount + pt) * 0.12f)));
        if (ClientGuild.guild().getInt("lidas") == 0) { // primeira vez: o nome ao lado do desenho
            Component n = Component.translatable("ohm.hud.guia");
            g.drawString(font, n, x - 8 - font.width(n), y + 3, col(INK, 1), true);
        }
    }

    private static void gain(GuiGraphics g, Font font, int w, int y) {
        CompoundTag t = ClientGuild.gain();
        long age = System.currentTimeMillis() - ClientGuild.gainAt();
        if (t == null || age > GAIN_MS) return;
        float a = Math.min(1, Math.min(age / 180f, (GAIN_MS - age) / 500f));
        if (a <= 0.05f) return;
        String de = t.getString("de");
        Component s = Component.translatable("ohm.hud.ganho", Component.translatable("ohm.familia." + de), t.getInt("xp"));
        g.drawString(font, s, w - 12 - font.width(s), y, col(INK, a), true);
        if (t.getInt("sobe") > 0) {
            Component up = Component.translatable(de.equals("jornada") ? "ohm.hud.nivel" : "ohm.hud.grau", de.equals("jornada") ? String.valueOf(t.getInt("sobe")) : com.ohm.client.ficha.TreeView.roman(t.getInt("sobe")));
            g.drawString(font, up, w - 12 - font.width(up), y + 11, col(GOLD, a), true);
        }
    }

    /** Material recebido (0.10.0): desenho, quantidade e, na primeira vez, uma receita por mais tempo. */
    private static void finds(GuiGraphics g, Font font, int w, int y) {
        long now = System.currentTimeMillis();
        for (var f : ClientGuild.finds()) {
            CompoundTag t = f.tag();
            boolean first = t.getBoolean("novo");
            long age = now - f.at(), life = first ? 7000 : GAIN_MS;
            float a = Math.min(1, Math.min(age / 180f, (life - age) / 500f));
            if (age > life || a <= 0.05f) continue;
            var id = net.minecraft.resources.ResourceLocation.parse(t.getString("item"));
            var st = new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id));
            Component name = Component.translatable("ohm.achado.linha", t.getInt("n"), st.getHoverName());
            var notes = new java.util.ArrayList<net.minecraft.util.FormattedCharSequence>();
            if (first) notes.addAll(font.split(Component.translatable("ohm.achado." + id.getPath()), 150));
            if (t.getBoolean("guardado")) notes.addAll(font.split(Component.translatable("ohm.achado.guardado"), 150));
            int wide = 22 + font.width(name), tall = Math.max(18, 13 + notes.size() * 10);
            for (var l : notes) wide = Math.max(wide, 22 + font.width(l));
            int x = w - 12 - wide;
            g.fill(x - 4, y - 2, w - 6, y + tall, (int) (a * 0x90) << 24 | 0x080606);
            g.renderItem(st, x, y);
            g.drawString(font, name, x + 21, y + 2, col(GOLD, a), false);
            for (int i = 0; i < notes.size(); i++) g.drawString(font, notes.get(i), x + 21, y + 13 + i * 10, col(INK, a), false);
            y += tall + 5;
        }
    }

    /** Fôlego do galope: uma linha fina acima do bloco das armas, só enquanto não está cheio. */
    private static void breath(GuiGraphics g, int w, int h, Bruma b) {
        float k = b.breath();
        if (k >= 0.995f) return;
        int x0 = w / 2 - 45, y = h - 46;
        g.fill(x0 - 1, y - 1, x0 + 91, y + 3, 0x90080606);
        g.fill(x0, y, x0 + Math.round(90 * k), y + 2, col(k < 0.35f ? CORAL : INK, 0.9f));
    }

    private static void yard(GuiGraphics g, Font font, int w) {
        CompoundTag t = ClientGuild.yard();
        Yard.Mode[] all = Yard.Mode.values();
        Yard.Mode m = all[Math.floorMod(t.getInt("modo"), all.length)];
        int clock = t.getInt("relogio"), bw = 156, x = w - bw - 8, y = 8;
        String[] contacts = m == Yard.Mode.ARENA && t.contains("contatos") ? t.getString("contatos").split(";") : new String[0];
        var steps = m == Yard.Mode.APOIO || t.contains("caminho") ? font.split(Subtitles.keyed(t.contains("caminho") ? "ohm.hud.patio.provar" : "ohm.patio.apoio.passo." + t.getInt("passo")), bw - 8) : java.util.List.<net.minecraft.util.FormattedCharSequence>of();
        boolean costs = (m == Yard.Mode.ARENA || m == Yard.Mode.DUMMY) && clock >= 0 && steps.isEmpty() && !t.getBoolean("livre"); // resumo da tentativa: dano, postura e custos
        int down = costs ? 12 : 0;
        int tall = Math.max(58 + down, Math.max(contacts.length > 0 ? 54 + down + contacts.length * 10 : 0, steps.isEmpty() ? 0 : 38 + steps.size() * 10));
        g.fill(x - 4, y - 3, w - 6, y + tall, 0x80080606);
        g.fill(w - 8, y - 3, w - 6, y + tall, col(GOLD, 1));
        Yard.Spec spec = m == Yard.Mode.ARENA ? Yard.Spec.unpack(t.getInt("pedido")) : null;
        g.drawString(font, Component.translatable(t.contains("caminho") ? "ohm.caminho." + t.getString("caminho") : spec == null ? "ohm.patio.modo." + m.id() : "ohm.arena.criatura." + spec.setup().creature().id()), x, y, col(GOLD, 1), false);
        Component line;
        if (t.getBoolean("livre")) line = Component.translatable("ohm.hud.patio.livre");
        else if (t.getBoolean("dorme")) line = Component.translatable("ohm.hud.patio.monolitos");
        else if (clock < 0) line = Component.translatable("ohm.hud.patio.prepare", (-clock + 19) / 20);
        else if (t.contains("espada")) line = Component.translatable(t.getBoolean("proprias") ? "ohm.hud.patio.golpes.proprias" : "ohm.hud.patio.golpes", t.getInt("espada"), t.getInt("lanca"));
        else if (m == Yard.Mode.POSTURE) line = Component.translatable("ohm.hud.patio.posturas", t.getInt("posturas"), Math.max(0, 60 - clock / 20));
        else if (m == Yard.Mode.SURVIVE) line = Component.translatable("ohm.hud.patio.ataques", Math.min(5, t.getInt("ataques")));
        else if (t.contains("chama")) line = Component.translatable("ohm.hud.patio.chama", Math.max(0, (Yard.LANTERN_TICKS - clock) / 20));
        else line = Component.translatable("ohm.hud.patio.dano", Math.round(t.getFloat("dano")), clock / 20);
        if (steps.isEmpty() || clock < 0) g.drawString(font, line, x, y + 12, col(INK, 1), false);
        else for (int i = 0; i < steps.size(); i++) g.drawString(font, steps.get(i), x, y + 12 + i * 10, col(INK, 1), false);
        if (costs) g.drawString(font, font.plainSubstrByWidth(Component.translatable("ohm.hud.patio.custos", Math.round(t.getFloat("postura")), Math.round(t.getFloat("vigor")), t.getInt("energia")).getString(), bw - 8), x, y + 24, col(MUTED, 1), false);
        if (contacts.length > 0) { // os cinco últimos contatos; o tempo só aparece quando foi medido
            g.drawString(font, Component.translatable("ohm.hud.patio.contatos"), x, y + 26 + down, col(GOLD, 0.9f), false);
            for (int i = 0; i < contacts.length; i++) {
                String[] c = contacts[i].split(":");
                Component name = Component.translatable("ohm.contato." + c[0]);
                if (c.length > 1) name = Component.translatable("ohm.contato.antes", name, String.format("%.2f", Integer.parseInt(c[1]) / 20f));
                g.drawString(font, name, x, y + 37 + down + i * 10, col(i == 0 ? INK : MUTED, 1), false);
            }
        }
        if (t.contains("chama")) {
            float k = t.getFloat("chama");
            g.fill(x, y + 24, x + bw - 8, y + 27, 0xC0101318);
            g.fill(x, y + 24, x + Math.round((bw - 8) * k), y + 27, col(k < 0.35f ? CORAL : FLAME, 1));
        }
        if (t.contains("no")) {
            Node n = Node.byId(t.getInt("no"));
            if (n != null) g.drawString(font, font.plainSubstrByWidth(Component.translatable("ohm.hud.patio.no", Component.translatable("ohm.no." + n.key)).getString(), bw - 8), x, y + 30 + down, col(MUTED, 1), false);
        }
        g.drawString(font, Component.translatable("ohm.hud.patio.tecla", ClientGuild.GUIDE.getTranslatedKeyMessage()), x, y + tall - 13, col(MUTED, 1), false);
    }
}
