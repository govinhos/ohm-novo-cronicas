package com.ohm.client.hud;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.ohm.OhmMod;
import com.ohm.client.ui.Serif;
import com.ohm.combat.Lesson;
import com.ohm.net.Payloads;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * 0.7.2 (doc 017): cartão de lição do azul e do vermelho. Pausa o encontro, explica com um desenho e duas frases e só
 * segue depois de o jogador confirmar e soltar a tecla. A forma (arcos que se fecham / rasgo em V) diz o mesmo que a
 * cor. Serve também para rever pela ficha, sem mexer no encontro.
 */
public final class LessonScreen extends Screen {
    private static final int BLUE = 0x93D6FF, RED = 0xFF9381, GOLD = 0xAC9668, INK = 0xF2E8D5, MUTED = 0xC4C2BC, AMBER = 0xFFC46B;
    /** Meio segundo antes de aceitar: o clique do combate não fecha o cartão sem querer. */
    private static final long GUARD_MS = 550;

    private final Lesson.Topic topic;
    private final Screen back;
    private final boolean review;
    private final long born = System.currentTimeMillis();
    private boolean confirmed;
    private int heldKey = -1, heldButton = -1;
    private int left, top, cardW, cardH, btnX, btnY, btnW, btnH;
    private List<FormattedCharSequence> body = List.of();
    private boolean compact;

    public LessonScreen(Lesson.Topic topic) {
        this(topic, false, null);
    }

    private LessonScreen(Lesson.Topic topic, boolean review, Screen back) {
        super(Component.translatable("ohm.licao." + topic.id() + ".titulo"));
        this.topic = topic;
        this.review = review;
        this.back = back;
    }

    /** Rever pela ficha: azul, vermelho, âmbar, e volta para a ficha. */
    public static LessonScreen review(Screen back) {
        return new LessonScreen(Lesson.Topic.AZUL, true, back);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return review;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(back);
    }

    @Override
    protected void init() {
        compact = width < 400 || height < 210;
        cardW = Math.min(compact ? 260 : 340, width - 24);
        String key = "ohm.licao." + topic.id() + (com.ohm.compat.Compat.epicFight() ? "" : ".sem");
        body = font.split(Serif.of(Subtitles.keyed(key), Serif.TEXT), textW());
        cardH = Math.max(compact ? 0 : 118, 44 + body.size() * 12 + (topic == Lesson.Topic.APOIO ? 48 : 34));
        left = width / 2 - cardW / 2;
        top = Math.max(6, height / 2 - cardH / 2);
        btnW = 96;
        btnH = 20;
        btnX = left + cardW - btnW - 14;
        btnY = top + cardH - btnH - 10;
    }

    private int textW() {
        return compact ? cardW - 28 : cardW - 28 - 112;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0x8C04070B); // o golpe parado continua visível atrás
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g, mx, my, pt);
        int accent = topic == Lesson.Topic.AZUL ? BLUE : topic == Lesson.Topic.VERMELHO ? RED : topic == Lesson.Topic.APOIO ? 0xE8C060 : AMBER;
        g.fill(left - 1, top - 1, left + cardW + 1, top + cardH + 1, 0xFF000000 | GOLD);
        g.fillGradient(left, top, left + cardW, top + cardH, 0xFA152633, 0xFA060D15);
        g.fill(left, top, left + cardW, top + 2, 0xFF000000 | accent);
        int tx = left + 14;
        if (!compact) {
            int ix = left + 14, iy = top + 14 + (cardH - 28 - 62) / 2;
            float beat = 0.82f + 0.18f * Mth.sin((System.currentTimeMillis() - born) / 260f);
            RenderSystem.enableBlend();
            g.setColor(1, 1, 1, beat);
            ResourceLocation icon = OhmMod.id("textures/gui/licao_" + topic.id() + ".png");
            g.blit(icon, ix, iy, 96, 62, 0f, 0f, 400, 256, 400, 256);
            g.setColor(1, 1, 1, 1);
            tx += 112;
        }
        Serif.spaced(g, font, Component.translatable("ohm.licao." + topic.id() + ".rotulo").getString().toUpperCase(),
                Serif.TEXT, tx, top + 10, 1f, 0xFF000000 | accent, true);
        g.drawString(font, Serif.of(title, Serif.TITLE), tx, top + 24, 0xFF000000 | INK, false);
        int y = top + 46;
        for (FormattedCharSequence s : body) {
            g.drawString(font, s, tx, y, 0xFF000000 | MUTED, false);
            y += 12;
        }
        if (topic == Lesson.Topic.APOIO) { // o custo e o tempo deste personagem, e a arma que vai entrar
            int ticks = com.ohm.client.ClientGuild.mastery().has(com.ohm.progress.Node.LEITURA_1) ? 30 : com.ohm.combat.Support.WINDOW;
            int slot = minecraft.player == null ? -1 : com.ohm.equip.Loadout.reserveSlot(minecraft.player.getInventory());
            var spare = slot < 0 ? net.minecraft.world.item.ItemStack.EMPTY : minecraft.player.getInventory().items.get(slot);
            Component cost = Component.translatable("ohm.licao.apoio.custo", Math.round(com.ohm.combat.Support.cost(spare)), String.format("%.1f", ticks / 20f));
            g.drawString(font, Serif.of(cost, Serif.TEXT), tx, y + 2, 0xFF000000 | GOLD, false);
            if (slot >= 0) {
                g.renderOutline(tx - 1, btnY, 20, 20, 0xFF000000 | GOLD);
                g.renderItem(minecraft.player.getInventory().items.get(slot), tx + 1, btnY + 2);
            }
        }
        boolean ready = System.currentTimeMillis() - born > GUARD_MS && !confirmed;
        boolean hover = mx >= btnX && mx < btnX + btnW && my >= btnY && my < btnY + btnH;
        g.fill(btnX, btnY, btnX + btnW, btnY + btnH, ready ? hover ? 0xFF2C4456 : 0xFF1C3040 : 0xFF141C24);
        g.renderOutline(btnX, btnY, btnW, btnH, 0xFF000000 | (ready ? GOLD : 0x4A4438));
        Component label = Serif.of(Component.translatable("ohm.licao.entendi"), Serif.MENU);
        g.drawString(font, label, btnX + btnW / 2 - font.width(label) / 2, btnY + 6, ready ? 0xFF000000 | INK : 0xFF7C828C, false);
    }

    private boolean confirm() {
        if (confirmed || System.currentTimeMillis() - born < GUARD_MS) return false;
        confirmed = true;
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_SPACE) {
            if (confirm()) heldKey = key;
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (mx >= btnX && mx < btnX + btnW && my >= btnY && my < btnY + btnH && confirm()) heldButton = button;
        return true;
    }

    /** Só devolve o jogo depois de a tecla (ou o botão) da confirmação ser solta. */
    @Override
    public void tick() {
        if (!confirmed) return;
        long win = minecraft.getWindow().getWindow();
        if (heldKey >= 0 && InputConstants.isKeyDown(win, heldKey)) return;
        if (heldButton >= 0 && GLFW.glfwGetMouseButton(win, heldButton) == GLFW.GLFW_PRESS) return;
        if (review) {
            int next = topic.ordinal() + 1;
            minecraft.setScreen(next < Lesson.Topic.values().length ? new LessonScreen(Lesson.Topic.values()[next], true, back) : back);
            return;
        }
        PacketDistributor.sendToServer(new Payloads.Action("licao_ok", 0));
        minecraft.setScreen(null);
    }

    @Override
    public Component getNarrationMessage() {
        return Component.empty().append(title).append(". ").append(Subtitles.keyed("ohm.licao." + topic.id()));
    }
}
