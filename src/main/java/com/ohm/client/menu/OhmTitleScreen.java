package com.ohm.client.menu;

import com.ohm.OhmMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Menu inicial do OHM no lugar do título do Minecraft: céu noturno, floresta em
 * silhueta, a luz de uma lanterna que atravessa a estrada, e o nome do jogo.
 * "Nova jornada" cria um mundo e começa o prólogo assim que ele abre.
 * "Menu clássico" abre o título original uma vez (para manutenção).
 */
public class OhmTitleScreen extends Screen {
    private static final int GOLD = 0xFFC9A55A, INK = 0xFFE8DCC0, MUTED = 0xFF8F846E;
    private static boolean classicOnce;
    /** Itens da campanha no topo da lista (Continuar e Novo jogo), sob o rótulo "Campanha". */
    private int campaignItems;

    private record Item(String key, Runnable action) {}

    private final List<Item> items = new ArrayList<>();
    private final long seed = 0xAE7A_0001L;
    private long opened;
    private int hovered = -1;

    public OhmTitleScreen() {
        super(Component.translatable("ohm.menu.titulo"));
    }

    @Override
    protected void init() {
        opened = opened == 0 ? System.currentTimeMillis() : opened;
        items.clear();
        Minecraft mc = Minecraft.getInstance();
        String last = CampaignFlow.lastCampaign();
        if (last != null) {
            items.add(new Item("ohm.menu.continuar", () -> CampaignFlow.continueGame(this, last)));
        }
        items.add(new Item("ohm.menu.novo_jogo", () -> CampaignFlow.newGame(this)));
        campaignItems = items.size();
        items.add(new Item("ohm.menu.mundos", () -> mc.setScreen(new SelectWorldScreen(this))));
        items.add(new Item("ohm.menu.multijogador", () -> mc.setScreen(new JoinMultiplayerScreen(this))));
        items.add(new Item("ohm.menu.opcoes", () -> mc.setScreen(new OptionsScreen(this, mc.options))));
        items.add(new Item("ohm.menu.mods", () -> mc.setScreen(new net.neoforged.neoforge.client.gui.ModListScreen(this))));
        items.add(new Item("ohm.menu.sair", mc::stop));
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    private static final ResourceLocation BG = ResourceLocation.fromNamespaceAndPath(OhmMod.MOD_ID, "textures/gui/menu_fundo.png");
    private static final ResourceLocation LOGO = ResourceLocation.fromNamespaceAndPath(OhmMod.MOD_ID, "textures/gui/logo_ohm.png");
    private static final int BG_W = 320, BG_H = 180;
    /** Lanternas do fundo (mesmas coordenadas de MENU_LANTERNS no gerador). */
    private static final int[][] LANTERNS = {{232, 70}, {112, 92}, {147, 92}};

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        float t = (System.currentTimeMillis() - opened) / 1000f;
        // Base estática em pixel art (prancha 01), cobrindo a tela sem distorcer.
        float k = Math.max(width / (float) BG_W, height / (float) BG_H);
        int dw = Math.round(BG_W * k), dh = Math.round(BG_H * k);
        int ox = (width - dw) / 2, oy = (height - dh) / 2;
        // Leve deriva lateral, como uma câmera parada respirando.
        int drift = Math.round(Mth.sin(t * 0.15f) * 3);
        g.blit(BG, ox + drift, oy, dw, dh, 0, 0, BG_W, BG_H, BG_W, BG_H);
        // Lanternas acesas em camada própria: halo âmbar que pulsa.
        for (int[] l : LANTERNS) {
            int lx = ox + drift + Math.round(l[0] * k), ly = oy + Math.round(l[1] * k);
            float pulse = 0.8f + 0.2f * Mth.sin(t * 2.3f + l[0]);
            for (int r = 6; r >= 1; r--) {
                int rad = Math.round(r * k * 1.4f);
                int al = (int) ((14 + (6 - r) * 7) * pulse);
                g.fill(lx - rad, ly - rad, lx + rad, ly + rad, (al << 24) | 0xFFBD56);
            }
            int c = Math.max(1, Math.round(k * 1.5f));
            g.fill(lx - c, ly - c, lx + c, ly + c, 0xFFFFE0A0);
        }
        // Estrelas que cintilam por cima.
        RandomSource r = RandomSource.create(seed);
        for (int i = 0; i < 40; i++) {
            int x = r.nextInt(Math.max(1, width)), y = r.nextInt(Math.max(1, height / 2));
            float tw = Mth.sin(t * (0.6f + r.nextFloat() * 1.4f) + i);
            if (tw > 0.6f) {
                g.fill(x, y, x + 1, y + 1, ((int) (200 * (tw - 0.6f) / 0.4f) << 24) | 0xF5E6C3);
            }
        }
        // Vinheta à esquerda para o texto.
        g.fillGradient(0, 0, width, height, 0x10000000, 0x50000000);
        for (int x = 0; x < width / 2; x += 2) {
            int al = (int) (150 * (1 - x / (width / 2f)));
            g.fill(x, 0, x + 2, height, (al << 24) | 0x050A14);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        float t = (System.currentTimeMillis() - opened) / 1000f;
        float in = Mth.clamp(t / 1.5f, 0f, 1f);
        int a = (int) (255 * in) << 24;
        // Marca própria e subtítulo.
        int lx = width / 12;
        int ty = height / 9;
        int scale = Math.max(1, Math.min(3, Math.round(width * 0.30f / 128)));
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.setColor(1f, 1f, 1f, in);
        g.blit(LOGO, lx, ty, 128 * scale, 48 * scale, 0, 0, 128, 48, 128, 48);
        g.setColor(1f, 1f, 1f, 1f);
        Component sub = Component.translatable("ohm.menu.subtitulo");
        int subX = lx + (128 * scale - font.width(sub)) / 2;
        int subY = ty + 48 * scale + 2;
        g.drawString(font, sub, subX, subY, a | 0xF5E6C3, true);
        g.fill(subX - 14, subY + 12, subX + font.width(sub) + 14, subY + 13, a | 0x7D6638);
        g.fill(lx + 64 * scale - 2, subY + 11, lx + 64 * scale + 2, subY + 14, a | 0xC5904B);
        // Opções.
        hovered = -1;
        int y = subY + 24;
        g.drawString(font, Component.translatable("ohm.menu.campanha"), lx + 2, y - 11, a | 0xC5904B, false);
        for (int i = 0; i < items.size(); i++) {
            Component label = Component.translatable(items.get(i).key());
            int w = font.width(label);
            boolean hov = mouseX >= lx && mouseX < lx + w + 16 && mouseY >= y - 2 && mouseY < y + 11;
            if (hov) {
                hovered = i;
                // Losango dourado e linha sob a opção (prancha 01).
                for (int d = 0; d < 3; d++) {
                    g.fill(lx + 2 - d, y + 3 - (2 - d), lx + 3 + d, y + 4 + (2 - d), GOLD);
                }
                g.fill(lx + 10, y + 10, lx + 14 + w, y + 11, 0x90C5904B);
            }
            boolean camp = i < campaignItems;
            g.drawString(font, label, lx + (hov ? 10 : 2), y, hov ? 0xFFFFF0C8 : (camp ? INK : 0xFFBFB39A), true);
            y += i == campaignItems - 1 ? 18 : 14;
        }
        Component classic = Component.translatable("ohm.menu.classico");
        g.drawString(font, classic, width - font.width(classic) - 6, height - 12, MUTED, false);
        Component ver = Component.translatable("ohm.menu.versao", net.neoforged.fml.ModList.get().getModContainerById(com.ohm.OhmMod.MOD_ID)
                .map(c -> c.getModInfo().getVersion().toString().replace("-claude", "")).orElse("?"));
        g.drawString(font, ver, 6, height - 12, 0xFF5F5848, false);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (hovered >= 0) {
            if (hovered >= campaignItems) { // a campanha toca a fivela no próprio fluxo
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 0.8f, 0.4f));
            }
            items.get(hovered).action().run();
            return true;
        }
        Component classic = Component.translatable("ohm.menu.classico");
        if (mx > width - font.width(classic) - 8 && my > height - 14) {
            classicOnce = true;
            Minecraft.getInstance().setScreen(new TitleScreen());
            return true;
        }
        return super.mouseClicked(mx, my, button);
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
