package com.ohm.client.yard;

import com.ohm.client.ClientGuild;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Plate;
import com.ohm.equip.Fittings;
import com.ohm.equip.Kit;
import com.ohm.equip.Suits;
import com.ohm.equip.Workshop;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Oficina (0.10.0): receitas à esquerda; custo, efeito e o que se perde à direita. Montar e desfazer pedem um segundo clique. A
 * tela só mostra e pede; quem confere e cobra é {@link Workshop}.
 */
public final class WorkshopScreen extends Folio {
    private static CompoundTag state = new CompoundTag();
    /** Id escolhido e pedido à espera do segundo clique (vazio: nenhum). */
    private static String pick = Fittings.Fit.SERRILHA.id;
    private String sure = "";

    public WorkshopScreen(Screen back) { super(Component.translatable("ohm.oficina.titulo"), back, 440, 250); }

    public static void receive(CompoundTag t) { state = t; }
    @Override public boolean isPauseScreen() { return false; }

    private static boolean trial() { return state.getBoolean("teste"); }
    private static Fittings.Fit fit() { for (Fittings.Fit f : Fittings.Fit.values()) if (f.id.equals(pick)) return f; return null; }
    private static Workshop.Craft craft() { for (Workshop.Craft c : Workshop.CRAFTS) if (c.id().equals(pick)) return c; return null; }
    private static List<Fittings.Part> cost() { return pick.equals(Workshop.CONVERT) ? List.of() : fit() != null ? fit().cost : craft() != null ? craft().cost() : Workshop.REDO_COST; }

    private int have(Fittings.Part p) {
        return minecraft.player.getInventory().countItem(p.item().get()) + state.getCompound("deposito").getInt(BuiltInRegistries.ITEM.getKey(p.item().get()).toString());
    }

    @Override
    protected void init() {
        super.init();
        if (trial() && fit() == null) pick = Fittings.Fit.SERRILHA.id; // na Arena só há encaixes
        if (pick.equals(Workshop.CONVERT) && com.ohm.equip.Retired.offer(minecraft.player.getMainHandItem()) == null) pick = Fittings.Fit.SERRILHA.id; // já convertida, ou outra arma na mão
        int lw = 138, y = top + 32;
        for (Fittings.Fit f : Fittings.Fit.values()) { entry(f.id, f.key(), y, lw); y += 18; }
        if (!trial()) {
            for (Workshop.Craft c : Workshop.CRAFTS) { entry(c.id(), c.key(), y, lw); y += 18; }
            entry(Workshop.REDO, "ohm.oficina.recuperar_sola", y, lw);
            if (com.ohm.equip.Retired.offer(minecraft.player.getMainHandItem()) != null) entry(Workshop.CONVERT, "ohm.oficina.converter", y + 18, lw);
        }
        boolean suit = fit() == Fittings.Fit.OMBREIRA;
        foot(0, 4, sure.equals(pick) ? "ohm.oficina.confirmar" : "ohm.oficina.montar", () -> twice(pick, 0));
        foot(1, 4, sure.equals("tirar") ? "ohm.oficina.confirmar" : "ohm.oficina.desfazer", () -> twice("tirar", suit ? 1 : 0));
        foot(2, 4, "ohm.oficina.retirar", () -> ClientGuild.ask("oficina:retirar", 0));
        foot(3, 4, "ohm.oficina.fechar", this::onClose);
    }

    private void entry(String id, String key, int y, int lw) {
        Plate b = plate(left + 8, y, lw, 16, key, () -> { pick = id; sure = ""; rebuildWidgets(); });
        b.left().chosen(id.equals(pick));
    }

    private void twice(String what, int arg) {
        if (sure.equals(what)) { ClientGuild.ask("oficina:" + what, arg); sure = ""; } else sure = what;
        rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        if (trial()) g.drawString(font, Component.translatable("ohm.oficina.teste"), left + 156, top + 12, MUTED, false);
        int x = left + 156, tw = w - 168, y = top + 34;
        Fittings.Fit f = fit();
        if (f != null) {
            ItemStack s = Workshop.target(minecraft.player, f == Fittings.Fit.OMBREIRA);
            if (!s.isEmpty()) g.renderItem(s, x, y);
            y = para(g, s.isEmpty() ? Component.translatable("ohm.oficina.vazio") : s.getHoverName(), x + 20, y + 4, tw - 20, INK) + 8;
            Fittings.Fit now = Fittings.of(s);
            if (Kit.lent(s)) y = para(g, Component.translatable("ohm.oficina.emprestada"), x, y, tw, CORAL) + 4;
            else if (!f.fits(s)) y = para(g, Component.translatable("ohm.oficina.nao_serve"), x, y, tw, CORAL) + 4;
            if (now != null) {
                y = para(g, Component.translatable("ohm.oficina.encaixe", Component.translatable(now.key())), x, y, tw, GOLD);
                y = para(g, Component.translatable(now.key() + ".efeito"), x, y, tw, MUTED);
                y = para(g, Component.translatable(now.unique() != null ? "ohm.oficina.perde.unica" : "ohm.oficina.perde"), x, y, tw, sure.equals("tirar") ? CORAL : DIM) + 4;
            }
            y = para(g, Component.translatable(f.key() + ".efeito"), x, y, tw, INK) + 6;
            if (f == Fittings.Fit.OMBREIRA && now == null && Suits.of(s) != null) {
                var worn = new java.util.ArrayList<>(Suits.worn(minecraft.player));
                float before = Suits.dodge(worn), after = shoulder(worn);
                y = para(g, Component.translatable("ohm.traje.esquiva", String.format("%.1f", after), String.format("%.1f", before)), x, y, tw, after > before ? CORAL : MUTED) + 6;
            }
        } else y = para(g, Component.translatable("ohm.oficina.nota." + pick), x, y, tw, INK) + 6;
        var bigger = pick.equals(Workshop.CONVERT) ? com.ohm.equip.Retired.offer(minecraft.player.getMainHandItem()) : null;
        if (pick.equals(Workshop.CONVERT)) {
            if (bigger != null) { g.renderItem(new ItemStack(bigger.item().get()), x, y); g.drawString(font, new ItemStack(bigger.item().get()).getHoverName(), x + 20, y + 4, JADE, false); }
            return;
        }
        g.drawString(font, Component.translatable("ohm.oficina.custo"), x, y, GOLD, false);
        y += 12;
        for (Fittings.Part p : cost()) {
            int n = have(p);
            ItemStack s = new ItemStack(p.item().get());
            g.renderItem(s, x, y - 2);
            g.drawString(font, Component.translatable("ohm.oficina.parte", s.getHoverName(), trial() ? p.n() : n, p.n()), x + 20, y + 3, trial() || n >= p.n() ? JADE : CORAL, false);
            y += 18;
        }
        if (f == Fittings.Fit.BRONZE) para(g, Component.translatable("ohm.oficina.prova"), x, y, tw, MUTED);
    }

    /** Esquiva com a ombreira somada: a carga é medida numa cópia do peitoral. */
    private static float shoulder(List<ItemStack> worn) {
        ItemStack chest = worn.get(1).copy();
        chest.set(com.ohm.equip.Loadout.FITTING.get(), Fittings.Fit.OMBREIRA.id);
        worn.set(1, chest);
        return Suits.dodge(worn);
    }
}
