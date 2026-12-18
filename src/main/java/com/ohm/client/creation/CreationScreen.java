package com.ohm.client.creation;

import com.ohm.client.ClientState;
import com.ohm.client.cinema.Cinema;
import com.ohm.client.hud.Subtitles;
import com.ohm.net.Payloads;
import com.ohm.profile.Catalog;
import com.ohm.profile.OhmProfile;
import com.ohm.profile.Race;
import com.ohm.registry.OhmSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Editor do viajante na carroça (D-041): seis etapas — identidade, povo, origem, antecedente,
 * predisposição, motivação. Painel à esquerda; o avatar sentado à direita, com a câmera
 * mudando de enquadramento conforme a opção. Aleatório, desfazer e confirmação explícita.
 * O servidor valida e grava; aqui só se pede.
 */
public class CreationScreen extends Screen {
    private static final String[] STEPS = {"povo", "aparencia", "origem", "antecedente", "predisposicao", "motivacao"};
    private static final int[][] ROWS = {
            {OhmProfile.RACE, OhmProfile.FEATURE},
            {OhmProfile.PRESENTATION, OhmProfile.HEIGHT, OhmProfile.BUILD, OhmProfile.SKIN, OhmProfile.EYES, OhmProfile.MARKS,
                    OhmProfile.HAIR, OhmProfile.HAIR_COLOR, OhmProfile.BEARD, OhmProfile.CLOTH, OhmProfile.ACCENT, OhmProfile.CLOAK},
            {OhmProfile.ORIGIN}, {OhmProfile.BACKGROUND}, {OhmProfile.PREDISPOSITION}, {OhmProfile.MOTIVATION}};
    /** Etapa do nome (a primeira de aparência pessoal) e primeira etapa de passado. */
    private static final int NAME_STEP = 1, LORE_STEP = 2;
    /** Enquadramento do retrato por etapa: 0 corpo, 1 rosto, 2 perfil, 3 trajes. */
    private static final int[] FRAMING = {2, 0, 0, 0, 0, 0};
    private static final String[] FIELD = new String[OhmProfile.SIZE];

    static {
        String[] n = {"apresentacao", "povo", "altura", "compleicao", "pele", "olhos", "cabelo", "cor_cabelo", "barba", "marcas",
                "roupa", "detalhe", "origem", "antecedente", "predisposicao", "motivacao", "traco", "manto"};
        System.arraycopy(n, 0, FIELD, 0, n.length);
    }

    private static final int GOLD = 0xFFC9A55A, INK = 0xFFE8DCC0, MUTED = 0xFF9A8F78, PANEL = 0xD8100C0A;

    private int step;
    private int hoverRow = -1, hoverArrow, selRow;
    private double scroll;
    private int listTop, listBottom, contentH, footerY, btnW, valueX;
    private boolean confirming;
    private EditBox nameBox;
    private final Deque<OhmProfile> undo = new ArrayDeque<>();
    private final RandomSource rnd = RandomSource.create();
    private int panelW;

    public CreationScreen() {
        super(Component.translatable("ohm.criacao.titulo"));
        if (ClientState.preview == null) {
            Minecraft mc = Minecraft.getInstance();
            OhmProfile saved = mc.player != null ? ClientState.profileOf(mc.player.getUUID()) : null;
            ClientState.preview = saved != null ? saved : OhmProfile.DEFAULT;
        }
    }

    private OhmProfile p() {
        return ClientState.preview;
    }

    private void set(OhmProfile n) {
        if (!n.equals(p())) {
            undo.push(p());
            if (undo.size() > 40) undo.removeLast();
            ClientState.preview = n.sanitized().equals(n) ? n : n.sanitized();
        }
    }

    @Override
    protected void init() {
        panelW = Mth.clamp(width * 2 / 5, Math.min(180, width - 40), 260);
        btnW = (panelW - 36 - 6) / 2;
        footerY = height - 44;
        nameBox = new EditBox(font, 18, 58, panelW - 36, 16, Component.translatable("ohm.criacao.nome"));
        nameBox.setMaxLength(16);
        nameBox.setValue(p().name());
        nameBox.setResponder(s -> ClientState.preview = p().withName(s));
        nameBox.setTextColor(0xF5E6C3);
        nameBox.visible = step == NAME_STEP;
        addRenderableWidget(nameBox);
        Cinema.framing = FRAMING[step];
        // O aviso de tutorial do Minecraft ("Anda com W, A, S e D") não cabe na campanha.
        Minecraft.getInstance().getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        // sem fundo: o interior da carroça é o cenário
    }

    private int rowsTop() {
        return step == NAME_STEP ? 84 : 52;
    }

    private static final int ROW_H = 18;

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        nameBox.visible = step == NAME_STEP && !confirming;
        // Painel lateral (pergaminho escuro com fio dourado).
        g.fill(0, 0, panelW, height, PANEL);
        g.fill(panelW, 0, panelW + 1, height, 0x907D6638);
        g.drawString(font, title, 18, 12, GOLD, false);
        // Etapas.
        int sx = 18;
        for (int i = 0; i < STEPS.length; i++) {
            int c = i == step ? GOLD : i < step ? 0xFF8C7A55 : 0xFF4E4638;
            g.fill(sx, 26, sx + (panelW - 36) / STEPS.length - 2, 28, c);
            sx += (panelW - 36) / STEPS.length;
        }
        Component stepName = Component.translatable("ohm.criacao.etapa." + STEPS[step]);
        g.drawString(font, Component.literal((step + 1) + "/" + STEPS.length + "  ").append(stepName), 18, 34, INK, false);
        if (step == NAME_STEP) g.drawString(font, Component.translatable("ohm.criacao.nome"), 18, 48, MUTED, false);

        hoverRow = -1;
        listTop = rowsTop();
        listBottom = footerY - 8;
        int[] rows = ROWS[step];
        // Conteúdo rolável: linhas de escolha e, nas etapas de passado/povo, a descrição.
        List<FormattedCharSequence> lines = List.of();
        if (step == 0 || step >= LORE_STEP) lines = font.split(Component.translatable(descKey(rows[0])), panelW - 36);
        contentH = rows.length * ROW_H + (lines.isEmpty() ? 0 : 12 + lines.size() * 10) + (step == 0 ? 16 : 0);
        double maxScroll = Math.max(0, contentH - (listBottom - listTop));
        scroll = Mth.clamp(scroll, 0, maxScroll);
        selRow = Mth.clamp(selRow, 0, rows.length - 1);
        g.enableScissor(0, listTop - 4, panelW, listBottom);
        // Coluna dos valores logo depois do rótulo mais largo desta etapa (valores longos não cortam).
        int labelW = 0;
        for (int idx : rows) labelW = Math.max(labelW, font.width(Component.translatable("ohm.criacao.campo." + FIELD[idx])));
        valueX = Mth.clamp(18 + labelW + 16, panelW / 3, panelW * 3 / 5);
        int y = listTop - (int) scroll;
        for (int r = 0; r < rows.length; r++) {
            int idx = rows[r];
            boolean vis = y + 13 > listTop - 4 && y - 3 < listBottom;
            boolean hov = vis && !confirming && my >= listTop - 4 && my < listBottom && mx >= 12 && mx < panelW - 12 && my >= y - 3 && my < y + 13;
            if (hov) {
                hoverRow = r;
                hoverArrow = mx < (valueX + panelW - 22) / 2 ? -1 : 1;
            }
            boolean on = hov || r == selRow;
            if (on) g.fill(12, y - 3, panelW - 12, y + 13, hov ? 0x30C9A55A : 0x1CC9A55A);
            if (r == selRow) g.fill(12, y - 3, 14, y + 13, GOLD);
            String label = Component.translatable("ohm.criacao.campo." + FIELD[idx]).getString();
            if (font.width(label) > valueX - 30) label = font.plainSubstrByWidth(label, valueX - 36) + "…";
            g.drawString(font, label, 18, y + 1, on ? INK : MUTED, false);
            int vx = valueX;
            g.drawString(font, "<", vx - 8, y + 1, hov && hoverArrow < 0 ? GOLD : 0xFF6E6450, false);
            g.drawString(font, ">", panelW - 22, y + 1, hov && hoverArrow > 0 ? GOLD : 0xFF6E6450, false);
            drawValue(g, idx, vx + 2, y + 1, panelW - 26 - vx);
            y += ROW_H;
        }
        if (!lines.isEmpty()) {
            y += 8;
            g.fill(18, y - 4, panelW - 18, y - 3, 0x607D6638);
            for (FormattedCharSequence s : lines) {
                g.drawString(font, s, 18, y, 0xFFCDBFA3, false);
                y += 10;
            }
        }
        if (step == 0) {
            y += 6;
            g.drawString(font, Component.translatable("ohm.criacao.escala",
                    Math.round(Catalog.heightScale(p()) * 100), Math.round(Catalog.widthScale(p()) * 100)), 18, y, MUTED, false);
        }
        g.disableScissor();
        if (y + (int) scroll + 14 < listBottom && !confirming) {
            Component hint = Component.translatable("ohm.criacao.dica_curta");
            g.drawString(font, hint, 18, listBottom - 10, 0xFF6E6450, false);
        }
        // Barra de rolagem, quando a lista não cabe.
        if (maxScroll > 0) {
            int track = listBottom - listTop;
            int thumb = Math.max(12, track * track / contentH);
            int ty = listTop + (int) ((track - thumb) * (scroll / maxScroll));
            g.fill(panelW - 6, listTop, panelW - 4, listBottom, 0x40FFFFFF);
            g.fill(panelW - 6, ty, panelW - 4, ty + thumb, GOLD);
        }
        // Rodapé fixo (nunca por cima da lista): voltar/avançar, aleatório/desfazer e a dica.
        g.fill(0, footerY - 6, panelW, height, PANEL);
        g.fill(12, footerY - 6, panelW - 12, footerY - 5, 0x607D6638);
        button(g, mx, my, 18, footerY, "ohm.criacao.voltar");
        button(g, mx, my, 18 + btnW + 6, footerY, step == STEPS.length - 1 ? "ohm.criacao.confirmar" : "ohm.criacao.avancar");
        button(g, mx, my, 18, footerY + 18, "ohm.criacao.aleatorio");
        button(g, mx, my, 18 + btnW + 6, footerY + 18, "ohm.criacao.desfazer");
        super.render(g, mx, my, pt);
        // Nome do viajante sob o avatar.
        Component nm = Component.literal(p().name()).withStyle(s -> s.withColor(0xF5E6C3));
        int cx = panelW + (width - panelW) / 2;
        g.drawString(font, nm, cx - font.width(nm) / 2, height - 22, 0xFFF5E6C3, true);
        Component povo = Component.translatable("ohm.povo." + p().race().id);
        g.drawString(font, povo, cx - font.width(povo) / 2, height - 12, 0xFFA89C84, false);
        if (confirming) confirmDialog(g, mx, my);
    }

    private String descKey(int idx) {
        return switch (idx) {
            case OhmProfile.RACE -> "ohm.povo." + p().race().id + ".desc";
            case OhmProfile.ORIGIN -> "ohm.origem." + Catalog.ORIGINS[p().get(idx)] + ".desc";
            case OhmProfile.BACKGROUND -> "ohm.antecedente." + Catalog.BACKGROUNDS[p().get(idx)] + ".desc";
            case OhmProfile.PREDISPOSITION -> "ohm.predisposicao." + Catalog.PREDISPOSITIONS[p().get(idx)] + ".desc";
            case OhmProfile.MOTIVATION -> "ohm.motivacao." + Catalog.MOTIVATIONS[p().get(idx)] + ".desc";
            default -> "";
        };
    }

    private void drawValue(GuiGraphics g, int idx, int x, int y, int w) {
        OhmProfile p = p();
        int v = p.get(idx);
        int swatch = switch (idx) {
            case OhmProfile.SKIN -> Catalog.skins(p.race())[Math.floorMod(v, Catalog.skins(p.race()).length)];
            case OhmProfile.EYES -> Catalog.EYES[v % Catalog.EYES.length];
            case OhmProfile.HAIR_COLOR -> Catalog.HAIR_COLORS[v % Catalog.HAIR_COLORS.length];
            case OhmProfile.CLOTH -> Catalog.CLOTH[v % Catalog.CLOTH.length];
            case OhmProfile.ACCENT -> Catalog.ACCENT[v % Catalog.ACCENT.length];
            default -> 0;
        };
        Component label;
        if (swatch != 0) {
            g.fill(x, y - 1, x + 22, y + 8, 0xFF000000);
            g.fill(x + 1, y, x + 21, y + 7, swatch | 0xFF000000);
            label = Component.literal((v + 1) + "/" + Catalog.optionCount(idx, p.race()));
            g.drawString(font, label, x + 26, y, INK, false);
            return;
        }
        label = Component.translatable(valueKey(idx, v, p.race()));
        String s = label.getString();
        if (font.width(s) > w) {
            // Nomes longos ("Manto de viagem") encolhem em vez de cortar.
            float k = Math.max(0.6f, w / (float) font.width(s));
            g.pose().pushPose();
            g.pose().translate(x, y + (1 - k) * 4, 0);
            g.pose().scale(k, k, 1);
            g.drawString(font, font.plainSubstrByWidth(s, (int) (w / k)), 0, 0, INK, false);
            g.pose().popPose();
        } else {
            g.drawString(font, s, x, y, INK, false);
        }
    }

    static String valueKey(int idx, int v, Race race) {
        return switch (idx) {
            case OhmProfile.RACE -> "ohm.povo." + Race.values()[v].id;
            case OhmProfile.HEIGHT -> "ohm.opt.altura." + v;
            case OhmProfile.BUILD -> "ohm.opt.compleicao." + v;
            case OhmProfile.HAIR -> "ohm.opt.cabelo." + Catalog.HAIR[v];
            case OhmProfile.BEARD -> "ohm.opt.barba." + Catalog.BEARD[v];
            case OhmProfile.MARKS -> "ohm.opt.marcas." + Catalog.MARKS[v];
            case OhmProfile.PRESENTATION -> "ohm.opt.apresentacao." + Catalog.PRESENTATION[v];
            case OhmProfile.CLOAK -> "ohm.opt.manto." + Catalog.CLOAK[v];
            case OhmProfile.ORIGIN -> "ohm.origem." + Catalog.ORIGINS[v];
            case OhmProfile.BACKGROUND -> "ohm.antecedente." + Catalog.BACKGROUNDS[v];
            case OhmProfile.PREDISPOSITION -> "ohm.predisposicao." + Catalog.PREDISPOSITIONS[v];
            case OhmProfile.MOTIVATION -> "ohm.motivacao." + Catalog.MOTIVATIONS[v];
            case OhmProfile.FEATURE -> "ohm.traco." + race.feature.name().toLowerCase() + "." + v;
            default -> "ohm.opt." + v;
        };
    }

    private void button(GuiGraphics g, int mx, int my, int x, int y, String key) {
        Component c = Component.translatable(key);
        int w = btnW;
        boolean hov = !confirming && mx >= x && mx < x + w && my >= y && my < y + 16;
        g.fill(x, y, x + w, y + 16, hov ? 0xC0352A1C : 0xA0201812);
        g.fill(x, y + 15, x + w, y + 16, hov ? GOLD : 0xFF5A4A30);
        g.drawString(font, c, x + (w - font.width(c)) / 2, y + 4, hov ? 0xFFFFF0C8 : INK, false);
    }

    private boolean inButton(double mx, double my, int x, int y) {
        return mx >= x && mx < x + btnW && my >= y && my < y + 16;
    }

    private void confirmDialog(GuiGraphics g, int mx, int my) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        g.fill(0, 0, width, height, 0x90000000);
        int w = 250, h = 96, x = (width - w) / 2, y = (height - h) / 2;
        g.fill(x, y, x + w, y + h, 0xF0140F0B);
        g.fill(x, y, x + w, y + 1, GOLD);
        g.fill(x, y + h - 1, x + w, y + h, GOLD);
        Component t = Component.translatable("ohm.criacao.confirmar.titulo", p().name());
        g.drawString(font, t, x + (w - font.width(t)) / 2, y + 10, GOLD, false);
        int ly = y + 26;
        for (FormattedCharSequence s : font.split(Component.translatable("ohm.criacao.confirmar.texto"), w - 24)) {
            g.drawString(font, s, x + 12, ly, INK, false);
            ly += 10;
        }
        boolean hy = mx >= x + 24 && mx < x + 114 && my >= y + h - 26 && my < y + h - 10;
        boolean hn = mx >= x + w - 114 && mx < x + w - 24 && my >= y + h - 26 && my < y + h - 10;
        g.fill(x + 24, y + h - 26, x + 114, y + h - 10, hy ? 0xFF4A3A22 : 0xFF2A2118);
        g.fill(x + w - 114, y + h - 26, x + w - 24, y + h - 10, hn ? 0xFF4A3A22 : 0xFF2A2118);
        Component yes = Component.translatable("ohm.criacao.confirmar.sim");
        Component no = Component.translatable("ohm.criacao.confirmar.nao");
        g.drawString(font, yes, x + 69 - font.width(yes) / 2, y + h - 22, 0xFFFFF0C8, false);
        g.drawString(font, no, x + w - 69 - font.width(no) / 2, y + h - 22, INK, false);
        g.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (confirming) {
            int w = 250, h = 96, x = (width - w) / 2, y = (height - h) / 2;
            if (my >= y + h - 26 && my < y + h - 10) {
                if (mx >= x + 24 && mx < x + 114) {
                    confirm();
                    return true;
                }
                if (mx >= x + w - 114 && mx < x + w - 24) {
                    confirming = false;
                    click();
                    return true;
                }
            }
            return true;
        }
        if (hoverRow >= 0) {
            selRow = hoverRow;
            change(hoverRow, button == 1 ? -hoverArrow : hoverArrow);
            return true;
        }
        int x2 = 18 + btnW + 6;
        if (inButton(mx, my, 18, footerY + 18)) {
            randomize();
            return true;
        }
        if (inButton(mx, my, x2, footerY + 18)) {
            undo();
            return true;
        }
        if (inButton(mx, my, 18, footerY)) {
            go(-1);
            return true;
        }
        if (inButton(mx, my, x2, footerY)) {
            go(1);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    private void change(int row, int dir) {
        int idx = ROWS[step][row];
        int n = Catalog.optionCount(idx, p().race());
        OhmProfile next = p().with(idx, Math.floorMod(p().get(idx) + dir, n));
        if (idx == OhmProfile.RACE) {
            next = next.with(OhmProfile.FEATURE, 0).with(OhmProfile.SKIN, 0);
        }
        set(next);
        frameFor(idx);
        tick(0.9f + 0.05f * dir);
    }

    private void undo() {
        if (!undo.isEmpty()) {
            ClientState.preview = undo.pop();
            nameBox.setValue(p().name());
            tick(0.8f);
        }
    }

    private void go(int d) {
        if (d > 0 && step == STEPS.length - 1) {
            confirming = true;
            click();
            return;
        }
        int ns = Mth.clamp(step + d, 0, STEPS.length - 1);
        if (ns != step) {
            step = ns;
            selRow = 0;
            scroll = 0;
            Cinema.framing = FRAMING[step];
            click();
        }
    }

    private void frameFor(int idx) {
        Cinema.framing = switch (idx) {
            case OhmProfile.EYES, OhmProfile.HAIR, OhmProfile.HAIR_COLOR, OhmProfile.BEARD, OhmProfile.MARKS, OhmProfile.SKIN -> 1;
            case OhmProfile.FEATURE, OhmProfile.RACE -> 2;
            case OhmProfile.ACCENT, OhmProfile.CLOTH, OhmProfile.CLOAK -> 0;
            default -> 0;
        };
    }

    private void randomize() {
        OhmProfile n = p();
        Race race = step < LORE_STEP ? Race.values()[rnd.nextInt(Race.values().length)] : p().race();
        n = n.with(OhmProfile.RACE, race.ordinal());
        for (int i = 0; i < OhmProfile.SIZE; i++) {
            if (i == OhmProfile.RACE) continue;
            boolean identity = i != OhmProfile.ORIGIN && i != OhmProfile.BACKGROUND && i != OhmProfile.PREDISPOSITION && i != OhmProfile.MOTIVATION;
            if (step < LORE_STEP ? identity : !identity) n = n.with(i, rnd.nextInt(Math.max(1, Catalog.optionCount(i, race))));
        }
        set(n);
        tick(1.2f);
    }

    private void confirm() {
        String name = nameBox.getValue().trim();
        OhmProfile out = p().withName(name.isEmpty() ? Component.translatable("ohm.criacao.nome_padrao").getString() : name).sanitized();
        ClientState.preview = out;
        PacketDistributor.sendToServer(new Payloads.SaveProfile(out));
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(OhmSounds.UI_CONFIRM.get(), 1f, 0.9f));
        confirming = false;
        Subtitles.clear();
        onClose();
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(null);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 256) { // Esc: pausa do jogo; a cena reabre o editor ao voltar
            if (confirming) {
                confirming = false;
                return true;
            }
            Minecraft.getInstance().setScreen(new PauseScreen(true));
            return true;
        }
        if (!confirming && !(nameBox.isFocused() && nameBox.visible)) {
            int rows = ROWS[step].length;
            switch (key) {
                case 265 -> { selRow = Math.floorMod(selRow - 1, rows); ensureVisible(); tick(1.1f); return true; } // ↑
                case 264 -> { selRow = Math.floorMod(selRow + 1, rows); ensureVisible(); tick(1.1f); return true; } // ↓
                case 263 -> { change(selRow, -1); return true; } // ←
                case 262 -> { change(selRow, 1); return true; } // →
                case 257, 335 -> { go(1); return true; } // Enter: avançar
                case 259 -> { go(-1); return true; } // Backspace: voltar
                default -> { }
            }
        } else if (confirming && (key == 257 || key == 335)) {
            confirm();
            return true;
        }
        if (nameBox.isFocused() && (key == 257 || key == 335 || key == 258)) {
            nameBox.setFocused(false);
            setFocused(null);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    private void ensureVisible() {
        int top = selRow * ROW_H, bottom = top + ROW_H;
        int view = listBottom - listTop;
        if (top < scroll) scroll = top;
        if (bottom > scroll + view) scroll = bottom - view;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        // A roda rola a lista; mudar o valor é com clique ou com as setas do teclado.
        if (mx < panelW) {
            scroll -= sy * ROW_H;
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    private void click() {
        tick(1f);
    }

    private void tick(float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(OhmSounds.UI_TICK.get(), Mth.clamp(pitch, 0.5f, 2f), 0.5f));
    }
}
