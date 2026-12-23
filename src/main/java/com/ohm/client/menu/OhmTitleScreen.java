package com.ohm.client.menu;

import com.ohm.OhmMod;
import com.ohm.client.cinema.Cinema;
import com.ohm.client.ui.Serif;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Menu inicial do OHM (0.7.2, doc 017): a pintura "A estrada de Eldhollow" cobre a tela sem distorcer, a marca e as
 * opções ficam sobre o tronco escuro à esquerda. As opções são botões nativos: foco persistente, setas, Tab, Enter,
 * clique esquerdo e narração. O foco é um losango e duas linhas finas, dentro de uma linha de largura fixa.
 * "Menu clássico" abre o título original uma vez (para manutenção).
 */
public class OhmTitleScreen extends Screen {
    private static final int GOLD = 0xE9C687, IVORY = 0xF4EBD6, TEXT = 0xE2E1DA, FOCUS = 0xFFE6B9, MUTED = 0xC1C8CE;
    private static final ResourceLocation BG = OhmMod.id("textures/gui/menu_eldhollow.png");
    private static final int BG_W = 1672, BG_H = 941;
    /** Centro de interesse da pintura (carroça e portão) quando a tela corta as laterais. */
    private static final float FOCUS_X = 0.63f, FOCUS_X_TALL = 0.78f;
    private static boolean classicOnce;

    private final List<Row> rows = new ArrayList<>();
    private long opened, lastRun;
    private int focusRow = -1;
    private int left, markBase, subBase, ruleY;
    private float markScale;
    private boolean compact;

    public OhmTitleScreen() {
        super(Component.translatable("ohm.menu.titulo"));
    }

    @Override
    protected void init() {
        opened = opened == 0 ? System.currentTimeMillis() : opened;
        rows.clear();
        Minecraft mc = minecraft;
        String last = CampaignFlow.lastCampaign();
        List<Object[]> items = new ArrayList<>();
        if (last != null) items.add(new Object[] {"ohm.menu.continuar", (Runnable) () -> CampaignFlow.continueGame(this, last), true});
        items.add(new Object[] {"ohm.menu.novo_jogo", (Runnable) () -> CampaignFlow.newGame(this), true});
        String lastGame = "ohm.menu.novo_jogo";
        if (CampaignFlow.dev()) items.add(new Object[] {lastGame = "ohm.menu.arena", (Runnable) () -> CampaignFlow.arena(this), true});
        items.add(new Object[] {"ohm.menu.mundos", (Runnable) () -> mc.setScreen(new SelectWorldScreen(this)), false});
        items.add(new Object[] {"ohm.menu.multijogador", (Runnable) () -> mc.setScreen(new JoinMultiplayerScreen(this)), false});
        items.add(new Object[] {"ohm.menu.opcoes", (Runnable) () -> mc.setScreen(new OptionsScreen(this, mc.options)), false});
        items.add(new Object[] {"ohm.menu.mods", (Runnable) () -> mc.setScreen(new net.neoforged.neoforge.client.gui.ModListScreen(this)), false});
        items.add(new Object[] {"ohm.menu.sair", (Runnable) mc::stop, false});

        // Primeiro encolhem os ornamentos e a marca; as ações nunca saem da tela nem invadem o rodapé.
        int n = items.size(), footer = 18;
        int rowH = Mth.clamp(Math.round(height * 0.062f), 15, 26);
        markScale = Mth.clamp(Math.min(width * 0.27f / 118f, height * 0.17f / 36f), 0.45f, 2.2f);
        int gap = Mth.clamp(height / 26, 4, 18), split = Mth.clamp(height / 60, 2, 8);
        compact = false;
        int free = height - footer - 8;
        if (head(rowH, gap) + n * rowH + split > free) {
            compact = true;
            gap = 5;
            split = 2;
            markScale = Math.min(markScale, 0.6f);
            rowH = Math.max(11, Math.min(rowH, (free - head(rowH, gap) - split) / n));
        }
        int total = head(rowH, gap) + n * rowH + split;
        int top = Math.max(4, (height - footer - total) / 2);
        left = Math.round(width * 0.08f);
        markBase = top + Math.round(36 * markScale);
        subBase = markBase + 14;
        ruleY = subBase + 8;
        int rowW = Mth.clamp(Math.round(width * 0.27f), 120, Math.max(120, Math.min(300, width - left - 8)));
        int y = top + head(rowH, gap);
        for (int i = 0; i < n; i++) {
            Object[] it = items.get(i);
            Row r = new Row(left, y, rowW, rowH, Component.translatable((String) it[0]), (Runnable) it[1], (Boolean) it[2]);
            rows.add(addRenderableWidget(r));
            y += rowH + (it[0].equals(lastGame) ? split : 0);
        }
        Component classic = Component.translatable("ohm.menu.classico");
        int cw = font.width(Serif.of(classic, Serif.TEXT)) + 8;
        addRenderableWidget(new Foot(width - cw - 6, height - footer + 1, cw, 14, classic));
        if (focusRow < 0 || focusRow >= rows.size()) focusRow = 0; // Continuar se houver campanha; senão, Novo jogo
    }

    private int head(int rowH, int gap) {
        return Math.round(36 * markScale) + 14 + (compact ? 2 : 14) + gap;
    }

    @Override
    protected void setInitialFocus() {
        if (focusRow >= 0 && focusRow < rows.size()) setFocused(rows.get(focusRow));
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    /** Uma ativação por vez: nada responde enquanto um mundo carrega nem no eco de um clique duplo. */
    private boolean refuse() {
        long now = System.currentTimeMillis();
        if (CampaignFlow.veiled() || now - lastRun < 400) return true;
        lastRun = now;
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        // Cobre a tela preservando a proporção; o corte lateral respeita a carroça e o portão.
        boolean tall = height > width;
        float k = Math.max(width / (float) BG_W, height / (float) BG_H);
        int dw = Mth.ceil(BG_W * k), dh = Mth.ceil(BG_H * k);
        int ox = Math.round((width - dw) * (tall ? FOCUS_X_TALL : FOCUS_X)), oy = (height - dh) / 2;
        g.blit(BG, ox, oy, dw, dh, 0, 0, BG_W, BG_H, BG_W, BG_H);
        Serif.fade(g, 0, 0, Math.round(width * (tall ? 0.8f : 0.6f)), height, 0x04090F, tall ? 0.79f : 0.60f, false);
        g.fillGradient(0, Math.round(height * 0.80f), width, height, 0x00040B12, 0xEA040B12);
        if (tall) g.fillGradient(0, 0, width, height, 0x00040B12, 0xB0040B12);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        // Marca: marfim, serifada, com a sombra larga do estudo; subtítulo em ouro envelhecido.
        g.pose().pushPose();
        g.pose().translate(left, markBase - 7 * markScale, 0);
        g.pose().scale(markScale, markScale, 1);
        Serif.spaced(g, font, "OHM", Serif.MARK, 1.2f, 1.6f, 5, 0xB0030608, true);
        float mw = Serif.spaced(g, font, "OHM", Serif.MARK, 0, 0, 5, 0xFF000000 | IVORY, true) * markScale;
        g.pose().popPose();
        String sub = Component.translatable("ohm.menu.subtitulo").getString().toUpperCase(java.util.Locale.ROOT);
        float sw = Serif.spaced(g, font, sub, Serif.TEXT, 0, 0, 1.4f, 0, false);
        float cx = left + Math.max(mw, sw) / 2f;
        Serif.spaced(g, font, sub, Serif.TEXT, cx - sw / 2, subBase - 7, 1.4f, 0xFF000000 | GOLD, true);
        if (!compact) {
            int half = Math.round(Math.max(mw, sw) / 2f);
            Serif.fade(g, Math.round(cx) - half, ruleY, Math.round(cx) + half, ruleY + 1, 0xB79860, 0.9f, true);
            Serif.diamond(g, Math.round(cx), ruleY, 2, 0xFF000000 | GOLD);
        }
        Component ver = Component.translatable("ohm.menu.versao", net.neoforged.fml.ModList.get().getModContainerById(OhmMod.MOD_ID)
                .map(c -> c.getModInfo().getVersion().toString().replace("-claude", "")).orElse("?"));
        g.drawString(font, Serif.of(ver, Serif.TEXT), left, height - 13, 0xB0000000 | MUTED, false);
        // 0.9.3: no vídeo integrado o jogo já caiu por falta de memória; o aviso diz como trocar de placa.
        if (com.ohm.client.Graphics.integrated()) {
            int nw = Math.min(230, width - left - 16), ny = 8;
            for (var line : font.split(Serif.of(Component.translatable("ohm.menu.video_integrado"), Serif.TEXT), nw)) {
                g.drawString(font, line, width - nw - 8, ny, 0xFF000000 | GOLD, true);
                ny += 11;
            }
        }
        // Entrada curta do preto; com movimento reduzido a tela já nasce pronta.
        float t = (System.currentTimeMillis() - opened) / 700f;
        if (t < 1 && Cinema.comfort() > 0.5f) g.fill(0, 0, width, height, ((int) (255 * (1 - t)) << 24) | 0x04090F);
    }

    @Override
    public void mouseMoved(double mx, double my) {
        for (Row r : rows) if (r.isMouseOver(mx, my) && getFocused() != r) setFocused(r); // um destaque só na tela
        super.mouseMoved(mx, my);
    }

    /** Opção do menu: largura fixa; o foco acrescenta losango, duas linhas e um lavado de ouro. */
    private final class Row extends AbstractButton {
        private final Runnable action;
        private final boolean campaign;

        Row(int x, int y, int w, int h, Component label, Runnable action, boolean campaign) {
            super(x, y, w, h, label);
            this.action = action;
            this.campaign = campaign;
        }

        @Override
        public void setFocused(boolean f) {
            super.setFocused(f);
            if (f) focusRow = rows.indexOf(this);
        }

        @Override
        public void onPress() {
            if (!refuse()) action.run();
        }

        @Override
        public void playDownSound(SoundManager sounds) {
            if (!campaign) sounds.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 0.8f, 0.4f)); // a campanha toca a fivela
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
            boolean f = isFocused();
            boolean off = CampaignFlow.veiled();
            int cy = getY() + height / 2;
            if (f && !off) {
                Serif.fade(g, getX(), getY(), getX() + width, getY() + height, 0xBD8E44, 0.28f, false);
                Serif.fade(g, getX(), getY(), getX() + width, getY() + 1, 0xCEB37B, 0.95f, false);
                Serif.fade(g, getX(), getY() + height - 1, getX() + width, getY() + height, 0xCEB37B, 0.95f, false);
                Serif.diamond(g, getX() + 9, cy, 2, 0xFF000000 | GOLD);
            }
            float s = Mth.clamp(height / 19f, 0.75f, 1.25f);
            g.pose().pushPose();
            g.pose().translate(getX() + 20, cy + 4.2f * s, 0); // linha de base
            g.pose().scale(s, s, 1);
            Component c = Serif.of(getMessage(), Serif.MENU);
            g.drawString(font, c, 1, -6, 0x90030608, false);
            g.drawString(font, c, 0, -7, (off ? 0x70000000 : 0xFF000000) | (f ? FOCUS : TEXT), false);
            g.pose().popPose();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }

    /** "Menu clássico" no rodapé, separado das ações da campanha. */
    private final class Foot extends AbstractButton {
        Foot(int x, int y, int w, int h, Component label) {
            super(x, y, w, h, label);
        }

        @Override
        public void onPress() {
            if (refuse()) return;
            classicOnce = true;
            minecraft.setScreen(new TitleScreen());
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
            boolean f = isHoveredOrFocused();
            g.drawString(font, Serif.of(getMessage(), Serif.TEXT), getX() + 4, getY() + 4, 0xFF000000 | (f ? GOLD : MUTED), false);
            if (f) g.fill(getX() + 4, getY() + 13, getX() + width - 4, getY() + 14, 0xFF000000 | GOLD);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }

    @EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
    public static final class Hooks {
        private Hooks() {}

        @SubscribeEvent
        public static void replaceTitle(ScreenEvent.Opening event) {
            if (event.getNewScreen() instanceof TitleScreen && !(event.getNewScreen() instanceof OhmTitleScreen)) {
                if (classicOnce) {
                    classicOnce = false;
                    return;
                }
                event.setNewScreen(new OhmTitleScreen());
            }
        }
    }
}
