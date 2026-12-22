package com.ohm.client.map;

import com.mojang.blaze3d.systems.RenderSystem;
import com.ohm.campaign.Atlas;
import com.ohm.campaign.Layout;
import com.ohm.campaign.Place;
import com.ohm.campaign.Quest;
import com.ohm.campaign.Region;
import com.ohm.client.Controls;
import com.ohm.client.ui.Folio;
import com.ohm.client.ui.Ink;
import com.ohm.net.Payloads;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * Mapa ampliado (0.9.1): folha com o terreno à esquerda e, à direita, o que está escolhido. Arrastar move, a roda aproxima,
 * um clique escolhe um sinal e o botão direito põe uma marca. Só aparece o que o viajante já descobriu.
 */
public final class MapScreen extends Folio {
    /** Algo com posição no mapa. {@code follow} é o que o servidor recebe em "seguir:". */
    private record Spot(String follow, Vec3 at, Quest.Mark mark, Component name, Component note, String kind, Tracker.Pin pin) {}

    private static float zoom = 1.4f;
    private double cx, cz;
    private boolean centered, dragged;
    private int mx0, my0, mw, mh, sx, sw;
    private String picked = "";
    /** Marca em edição: id 0 é uma nova. */
    private boolean editing;
    private int editId, editX, editZ, editIcon;
    private String editName = "";
    private EditBox box;

    public MapScreen(Screen back) { super(Component.translatable("ohm.mapa.titulo"), back, 520, 320); }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    protected void init() {
        super.init();
        if (!centered && minecraft.player != null) { cx = minecraft.player.getX(); cz = minecraft.player.getZ(); centered = true; }
        sw = Math.min(140, w / 3);
        mx0 = left + 8;
        my0 = top + 32;
        mw = w - sw - 24;
        mh = h - 40 - 24;
        sx = mx0 + mw + 8;
        box = null;
        if (editing) edit();
        else info();
        foot(0, 4, "ohm.patio.fechar", this::onClose);
        foot(1, 4, "ohm.mapa.eu", () -> { cx = minecraft.player.getX(); cz = minecraft.player.getZ(); });
        foot(2, 4, "ohm.mapa.alcance." + Controls.mapRange(), () -> { Controls.nextRange(); rebuildWidgets(); });
        foot(3, 4, "ohm.mapa.disco." + Controls.minimap(), () -> { Controls.nextMinimap(); rebuildWidgets(); });
    }

    private void info() {
        Spot s = spot(picked);
        if (s == null) return;
        int y = my0 + mh - 20;
        if (s.pin != null) {
            plate(sx, y, sw / 2 - 2, 18, "ohm.mapa.editar", () -> begin(s.pin.id(), s.pin.x(), s.pin.z(), List.of(Atlas.PINS).indexOf(s.pin.mark()), s.pin.name()));
            plate(sx + sw / 2 + 2, y, sw - sw / 2 - 2, 18, "ohm.mapa.apagar", () -> { send(s.pin.id(), true, 0, 0, 0, ""); picked = ""; rebuildWidgets(); });
            y -= 21;
        }
        boolean on = Tracker.following().equals(s.follow) || Tracker.goal() != null && Tracker.goal().step() != null && Tracker.goal().step().quest().equals(s.follow);
        plate(sx, y, sw, 18, on ? "ohm.mapa.seguindo" : "ohm.mapa.seguir", () -> Tracker.follow(s.follow)).chosen(on);
    }

    private void edit() {
        box = new EditBox(font, sx, my0 + 26, sw, 16, Component.translatable("ohm.mapa.nome"));
        box.setMaxLength(Atlas.NAME);
        box.setValue(editName);
        box.setResponder(v -> editName = v);
        addRenderableWidget(box);
        setInitialFocus(box);
        int y = my0 + mh - 20;
        plate(sx, y, sw / 2 - 2, 18, "ohm.mapa.cancelar", () -> { editing = false; rebuildWidgets(); });
        plate(sx + sw / 2 + 2, y, sw - sw / 2 - 2, 18, "ohm.mapa.salvar", this::save);
    }

    private void save() {
        send(editId, false, editX, editZ, editIcon, editName);
        editing = false;
        picked = editId == 0 ? "" : "m" + editId;
        rebuildWidgets();
    }

    private void begin(int id, int x, int z, int icon, String name) {
        editing = true;
        editId = id;
        editX = x;
        editZ = z;
        editIcon = Math.max(0, icon);
        editName = name;
        rebuildWidgets();
    }

    private static void send(int id, boolean remove, int x, int z, int icon, String name) { PacketDistributor.sendToServer(new Payloads.MarkEdit(id, remove, x, z, icon, name)); }

    // ------------------------------------------------------------------ sinais
    private List<Spot> spots() {
        List<Spot> out = new ArrayList<>();
        for (Place p : Place.values()) if (Tracker.knows(p)) out.add(new Spot("l" + p.ordinal(), p.at(), p.mark, Component.translatable(p.key()), Component.translatable(p.key() + ".nota"),
                "ohm.mapa.tipo." + (!Tracker.visited(p) ? "contado" : p.kind == Place.Kind.CASA ? "casa" : "ponto"), null));
        for (Tracker.Pin m : Tracker.pins()) out.add(new Spot("m" + m.id(), new Vec3(m.x() + 0.5, Layout.GROUND, m.z() + 0.5), m.mark(), m.label(), Component.empty(), "ohm.mapa.tipo.marca", m));
        for (Quest.Step s : Tracker.steps()) {
            Vec3 at = Tracker.goal() != null && Tracker.goal().step() == s ? Tracker.goal().at() : s.at();
            out.add(new Spot(s.quest(), at, s.mark(), Component.translatable(s.title()), Component.translatable(s.action()), Quest.of(s.quest()).kind().key(), null));
        }
        return out;
    }

    private Spot spot(String id) {
        for (Spot s : spots()) if (s.follow.equals(id)) return s;
        return null;
    }

    private float px(double x) { return (float) (mx0 + mw / 2.0 + (x - cx) * zoom); }
    private float py(double z) { return (float) (my0 + mh / 2.0 + (z - cz) * zoom); }
    private boolean over(double x, double y) { return x >= mx0 && y >= my0 && x < mx0 + mw && y < my0 + mh; }

    private Spot at(double x, double y) {
        Spot best = null;
        double d = 9;
        for (Spot s : spots()) {
            double k = Math.hypot(px(s.at.x) - x, py(s.at.z) - y);
            if (k <= d) { d = k; best = s; }
        }
        return best;
    }

    // ------------------------------------------------------------------ desenho
    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        g.fill(mx0 - 1, my0 - 1, mx0 + mw + 1, my0 + mh + 1, 0xFF4A3C26);
        g.fill(mx0, my0, mx0 + mw, my0 + mh, 0xFF10151D);
        g.enableScissor(mx0, my0, mx0 + mw, my0 + mh);
        if (MapData.ready()) {
            RenderSystem.enableBlend();
            g.pose().pushPose();
            g.pose().translate(px(MapData.X0), py(MapData.Z0), 0);
            g.pose().scale(zoom, zoom, 1);
            g.blit(MapData.texture(), 0, 0, 0f, 0f, MapData.W, MapData.H, MapData.W, MapData.H);
            g.pose().popPose();
        }
        int[] c = Tracker.route.cells;
        for (int i = 0; i < c.length; i += Math.max(2, Math.round(5 / zoom))) {
            int x = Math.round(px(Route.x(c[i]))), y = Math.round(py(Route.z(c[i])));
            g.fill(x - 1, y - 1, x + 1, y + 1, 0xD8FFE3A0);
        }
        Spot hot = over(mx, my) ? at(mx, my) : null;
        for (Spot s : spots()) {
            float x = px(s.at.x), y = py(s.at.z);
            boolean big = s == hot || s.follow.equals(picked);
            if (big) Ink.ring(g, x, y, 9, 10.5f, 1, GOLD);
            Ink.icon(g, s.mark, x, y, big ? 18 : 15, 1);
        }
        if (minecraft.player != null) Ink.arrow(g, px(minecraft.player.getX()), py(minecraft.player.getZ()), 6, minecraft.player.getYRot() - 180, INK, 0xFF17120C);
        if (editing) Ink.icon(g, Atlas.PINS[editIcon], px(editX + 0.5), py(editZ + 0.5), 18, 1);
        if (hot != null) {
            int nw = font.width(hot.name), nx = Mth.clamp(Math.round(px(hot.at.x)) - nw / 2, mx0 + 3, mx0 + mw - nw - 3), ny = Math.max(my0 + 3, Math.round(py(hot.at.z)) - 22);
            g.fill(nx - 3, ny - 2, nx + nw + 3, ny + 10, 0xE00A0D12);
            g.drawString(font, hot.name, nx, ny, INK, false);
        }
        Component n = Component.translatable("ohm.mapa.norte");
        g.drawString(font, n, mx0 + mw - 12, my0 + 14, GOLD, true);
        Ink.arrow(g, mx0 + mw - 9, my0 + 8, 4, 0, GOLD, 0xFF17120C);
        g.disableScissor();
        side(g);
    }

    private void side(GuiGraphics g) {
        if (editing) {
            g.drawString(font, Component.translatable(editId == 0 ? "ohm.mapa.nova" : "ohm.mapa.editar"), sx, my0, GOLD, false);
            g.drawString(font, Component.translatable("ohm.mapa.nome"), sx, my0 + 14, MUTED, false);
            g.drawString(font, Component.translatable("ohm.mapa.sinal"), sx, my0 + 50, MUTED, false);
            for (int i = 0; i < Atlas.PINS.length; i++) {
                int x = sx + 11 + i % 5 * 24, y = my0 + 72 + i / 5 * 24;
                if (i == editIcon) g.renderOutline(x - 11, y - 11, 22, 22, GOLD);
                Ink.icon(g, Atlas.PINS[i], x, y, 16, 1);
            }
            return;
        }
        Spot s = spot(picked);
        int y = my0;
        if (s == null) {
            y = para(g, Component.translatable("ohm.mapa.ajuda"), sx, y, sw, MUTED) + 6;
            if (Tracker.goal() != null) {
                g.drawString(font, Component.translatable("ohm.mapa.seguindo"), sx, y, GOLD, false);
                y = para(g, Tracker.goal().action(), sx, y + 11, sw, INK) + 6;
            }
            g.drawString(font, Component.translatable("ohm.mapa.regioes"), sx, y, GOLD, false);
            y += 11;
            for (Region r : Region.values()) if (Tracker.visited(r)) y = para(g, Component.translatable(r.key()), sx, y, sw, INK) + 1;
            return;
        }
        Ink.icon(g, s.mark, sx + 9, y + 8, 18, 1);
        y = Math.max(y + 20, para(g, s.name, sx + 22, y + 4, sw - 22, INK) + 6);
        y = para(g, Component.translatable(s.kind), sx, y, sw, GOLD) + 3;
        y = para(g, s.note, sx, y, sw, MUTED) + 4;
        if (minecraft.player != null) g.drawString(font, Component.translatable("ohm.hud.metros", (int) Math.hypot(s.at.x - minecraft.player.getX(), s.at.z - minecraft.player.getZ())), sx, y, GOLD, false);
    }

    // ------------------------------------------------------------------ mouse e teclado
    @Override
    public boolean mouseClicked(double x, double y, int b) {
        if (super.mouseClicked(x, y, b)) return true;
        if (editing) {
            for (int i = 0; i < Atlas.PINS.length; i++) if (Math.abs(x - (sx + 11 + i % 5 * 24)) < 11 && Math.abs(y - (my0 + 72 + i / 5 * 24)) < 11) { editIcon = i; return true; }
            if (over(x, y)) { editX = Mth.floor(cx + (x - mx0 - mw / 2.0) / zoom); editZ = Mth.floor(cz + (y - my0 - mh / 2.0) / zoom); return true; }
            return false;
        }
        if (!over(x, y)) return false;
        dragged = false;
        if (b == 1) begin(0, Mth.floor(cx + (x - mx0 - mw / 2.0) / zoom), Mth.floor(cz + (y - my0 - mh / 2.0) / zoom), 0, "");
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int b, double dx, double dy) {
        if (b == 0 && !editing && over(x, y)) {
            dragged = true;
            cx = Mth.clamp(cx - dx / zoom, MapData.X0, MapData.X0 + MapData.W);
            cz = Mth.clamp(cz - dy / zoom, MapData.Z0, MapData.Z0 + MapData.H);
            return true;
        }
        return super.mouseDragged(x, y, b, dx, dy);
    }

    @Override
    public boolean mouseReleased(double x, double y, int b) {
        if (b == 0 && !editing && !dragged && over(x, y)) {
            Spot s = at(x, y);
            picked = s == null ? "" : s.follow;
            rebuildWidgets();
        }
        return super.mouseReleased(x, y, b);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (!over(x, y)) return super.mouseScrolled(x, y, dx, dy);
        double wx = cx + (x - mx0 - mw / 2.0) / zoom, wz = cz + (y - my0 - mh / 2.0) / zoom;
        zoom = Mth.clamp(zoom * (dy > 0 ? 1.2f : 1 / 1.2f), 0.5f, 5f);
        cx = wx - (x - mx0 - mw / 2.0) / zoom; // o ponto sob o cursor fica onde está
        cz = wz - (y - my0 - mh / 2.0) / zoom;
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (box != null && box.isFocused()) {
            if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER || key == org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER) { save(); return true; }
            return super.keyPressed(key, scan, mods);
        }
        if (Tracker.MAP.matches(key, scan)) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    private String shown = "";

    /** O servidor respondeu (marca criada, outro destino): os botões da direita acompanham. */
    @Override
    public void tick() {
        String now = Tracker.following() + "/" + Tracker.pins().size() + "/" + (Tracker.goal() == null ? "" : Tracker.goal().id());
        if (!now.equals(shown) && !editing) rebuildWidgets();
        shown = now;
    }
}
