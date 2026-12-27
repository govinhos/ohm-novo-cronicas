package com.ohm.client.hud;

import com.ohm.campaign.JourneyData;
import com.ohm.campaign.Layout;
import com.ohm.campaign.Tutorial;
import com.ohm.client.ClientState;
import com.ohm.client.ui.Serif;
import com.ohm.combat.Cue;
import com.ohm.entity.Rastejante;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.List;

/**
 * Lição da estrada na tela, só enquanto ela está aberta. O quadro à esquerda guarda o que falta fazer (não some como o
 * balão), a tecla sob a mira acompanha o golpe do Sílex e diz quando agir, e a resposta ao último golpe aparece logo
 * abaixo dela. Só lê: etapas nos bits de {@link Tutorial} e tempo no {@link Cue} da criatura, o mesmo do sinal no mundo.
 */
final class LessonHud {
    private static final int GOLD = 0xE8C060, INK = 0xF2E8D5, MUTED = 0xA8A49C, GREEN = 0x7FD6A0, BLUE = 0x93D6FF, RED = 0xFF9381;
    private static final int CARD_W = 182;
    private static final long DONE_MS = 2600, SAID_MS = 4200;
    /** Ticks antes do contato em que a tecla do aparo acende: o reflexo de quem reage à luz cai dentro da janela. */
    private static final int PARRY_LIT = 7;

    /** As três passagens, na ordem da estrada. */
    private enum Step {
        CORTE(Tutorial.ATTACK, Tutorial.CUT_DEMO, Tutorial.ATTACK_DONE),
        ESQUIVA(Tutorial.ROLL, Tutorial.ROLL_DEMO, Tutorial.ROLL_DONE),
        DEFESA(Tutorial.GUARD, Tutorial.PARRY_DEMO, Tutorial.GUARD_DONE);
        final int open, demo, done;
        Step(int open, int demo, int done) { this.open = open; this.demo = demo; this.done = done; }
        String key() { return "ohm.quadro." + name().toLowerCase(java.util.Locale.ROOT); }
    }

    private static Step shown;
    private static long doneAt, saidAt;
    private static String said;

    private LessonHud() {}

    /** Resposta ao que o jogador acabou de fazer (erro, acerto ou o que falta): fica aqui, não no balão. */
    static boolean takes(String key) {
        if (!key.startsWith("ohm.tut.erro.") && !key.startsWith("ohm.tut.falta.") && !praise(key)) return false;
        said = key;
        saidAt = System.currentTimeMillis();
        return true;
    }

    private static boolean praise(String key) {
        return key.startsWith("ohm.tut.") && key.endsWith(".ok");
    }

    static void render(GuiGraphics g, Font font, LocalPlayer p, int w, int h, float pt) {
        int bits = ClientState.tutorial();
        JourneyData j = ClientState.journey();
        boolean road = Layout.VERSION >= 8 && !j.has(JourneyData.F_BLOCK);
        Step now = null;
        if (road) for (Step s : Step.values()) if ((bits & s.open) != 0 && (bits & s.done) == 0) { now = s; break; }
        long t = System.currentTimeMillis();
        if (now != null) {
            shown = now;
            doneAt = 0;
        } else if (shown != null && (bits & shown.done) != 0) { // acabou de vencer: os dois passos marcados por um instante
            if (doneAt == 0) doneAt = t;
            if (t - doneAt > DONE_MS) shown = null;
        } else shown = null; // outro personagem ou mundo

        if (shown != null) lesson(g, font, shown, bits, h);
        else if (road && (bits & Tutorial.POTION_FIGHT) != 0 && (bits & Tutorial.POTION_DONE) == 0
                && ClientState.potions() > 0 && p.getHealth() < p.getMaxHealth())
            card(g, font, h, null, "ohm.quadro.pocao", new String[] {"ohm.quadro.pocao.1"}, new int[] {INK}, 0);
        else if (j.has(JourneyData.F_BLOCK) && !j.has(JourneyData.F_BLOCK_DONE))
            card(g, font, h, null, "ohm.quadro.curva", new String[] {guardKey(bits, "ohm.quadro.curva.azul"), rollKey(bits, "ohm.quadro.curva.vermelho")},
                    new int[] {BLUE, RED}, 0);

        if (now != null && (bits & now.demo) == 0) prompt(g, font, p, now, bits, w, h, pt);
        answer(g, font, w, h, t);
    }

    /** Variante do texto para quem não tem guarda, ou não tem esquiva, no Epic Fight. */
    private static String guardKey(int bits, String key) { return (bits & Tutorial.STEP_BACK) != 0 ? key + ".sem" : key; }
    private static String rollKey(int bits, String key) { return hasDodge(bits) ? key : key + ".sem"; }
    private static boolean hasDodge(int bits) { int kind = bits >> 16 & 7; return kind == 5 || kind == 6; } // 5 = ROLL, 6 = OTHER

    // ------------------------------------------------------------------ quadro
    private static void lesson(GuiGraphics g, Font font, Step s, int bits, int h) {
        String first = s.key() + ".1";
        if (s == Step.ESQUIVA) first = rollKey(bits, first);
        if (s == Step.DEFESA) first = guardKey(bits, first);
        int done = (bits & s.done) != 0 ? 2 : (bits & s.demo) != 0 ? 1 : 0;
        card(g, font, h, Component.translatable("ohm.quadro.licao", s.ordinal() + 1, Step.values().length), s.key(),
                new String[] {first, "ohm.quadro.vencer"}, new int[] {INK, INK}, done);
    }

    /** Fica logo acima do balão de dica, crescendo para cima. {@code done}: quantos passos já foram cumpridos. */
    private static void card(GuiGraphics g, Font font, int h, Component over, String title, String[] steps, int[] ink, int done) {
        List<List<FormattedCharSequence>> text = new java.util.ArrayList<>();
        int tall = 18;
        for (String s : steps) {
            List<FormattedCharSequence> lines = font.split(Subtitles.keyed(s), CARD_W - 24);
            text.add(lines);
            tall += lines.size() * 10 + 3;
        }
        int x = 6, y = Math.max(6, h / 2 - 32 - tall);
        g.fill(x, y, x + CARD_W, y + tall, 0xB00B0E14);
        g.fill(x, y, x + 2, y + tall, 0xFF000000 | GOLD);
        g.drawString(font, Component.translatable(title), x + 8, y + 5, 0xFF000000 | GOLD, false);
        if (over != null) g.drawString(font, over, x + CARD_W - 6 - font.width(over), y + 5, 0xFF000000 | MUTED, false);
        int ty = y + 17;
        for (int i = 0; i < text.size(); i++) {
            boolean ok = i < done, current = i == done || over == null;
            if (ok) tick(g, x + 8, ty + 1);
            else Serif.diamond(g, x + 11, ty + 4, 2, 0xFF000000 | (current ? GOLD : 0x5A5448));
            int color = 0xFF000000 | (ok ? GREEN : current ? ink[i] : MUTED);
            for (FormattedCharSequence line : text.get(i)) {
                g.drawString(font, line, x + 19, ty, color, false);
                ty += 10;
            }
            ty += 3;
        }
    }

    private static void tick(GuiGraphics g, int x, int y) {
        int c = 0xFF000000 | GREEN;
        for (int i = 0; i < 3; i++) g.fill(x + i, y + 3 + i, x + i + 1, y + 5 + i, c);
        for (int i = 0; i < 4; i++) g.fill(x + 3 + i, y + 4 - i, x + 4 + i, y + 6 - i, c);
    }

    // ------------------------------------------------------------------ tecla na hora certa
    private static Rastejante near;
    private static int nearAt = -1;

    /** O Sílex da lição mais próximo; uma busca por tick, não por quadro. */
    private static Rastejante pupil(LocalPlayer p) {
        if (nearAt != p.tickCount) {
            nearAt = p.tickCount;
            near = null;
            for (Rastejante c : p.level().getEntitiesOfClass(Rastejante.class, p.getBoundingBox().inflate(12)))
                if (c.isAlive() && c.prologue() && c.state() != Rastejante.FLEE && (near == null || c.distanceToSqr(p) < near.distanceToSqr(p))) near = c;
        }
        return near;
    }

    private static void prompt(GuiGraphics g, Font font, LocalPlayer p, Step s, int bits, int w, int h, float pt) {
        Rastejante r = pupil(p);
        if (r == null) return;
        int state = r.state();
        Cue cue = r.cue(pt);
        boolean lit;
        float close = -1; // 0 a 1: quanto falta para o contato, nos colchetes que se fecham
        String key;
        String label;
        switch (s) {
            case CORTE -> {
                lit = r.exposed() || state == Rastejante.RECOVER;
                if (!lit && state != Rastejante.PREP && state != Rastejante.ACTIVE) return;
                key = "{ataque}";
                label = lit ? "ohm.quadro.agora" : "ohm.quadro.espere";
            }
            case ESQUIVA -> {
                if (cue == null || cue.kind() != Cue.Kind.RED && cue.kind() != Cue.Kind.RED_SPOT) return;
                lit = cue.locked(); // a direção travou: sair agora sempre tira o jogador da faixa
                key = hasDodge(bits) ? "{esquiva}" : null;
                label = lit ? "ohm.quadro.lado" : "ohm.quadro.espere";
            }
            default -> {
                if (cue == null || cue.kind() != Cue.Kind.BLUE) return;
                boolean back = (bits & Tutorial.STEP_BACK) != 0;
                lit = cue.contact() - cue.age() <= PARRY_LIT;
                close = Mth.clamp(cue.age() / cue.contact(), 0, 1);
                key = back ? null : "{guarda}";
                label = !lit ? "ohm.quadro.espere" : back ? "ohm.quadro.recue" : "ohm.quadro.agora";
            }
        }
        int cx = w / 2, y = h / 2 + 26, half = 0;
        if (key != null) {
            String name = Subtitles.fill(key).replace("[", "").replace("]", "");
            int kw = OhmHud.keyCapW(font, name);
            half = kw / 2;
            if (lit) g.fill(cx - half - 2, y - 2, cx - half + kw + 2, y + 14, 0xFF000000 | GOLD);
            OhmHud.keyCap(g, font, name, cx - half, y);
        }
        if (close >= 0) {
            int off = half + 4 + Math.round(30 * (1 - close)), c = 0xFF000000 | (lit ? GOLD : BLUE);
            for (int side = -1; side <= 1; side += 2) {
                int bx = cx + side * off;
                g.fill(bx, y - 1, bx + 1, y + 13, c);
                g.fill(Math.min(bx, bx - side * 3), y - 1, Math.max(bx, bx - side * 3) + 1, y, c);
                g.fill(Math.min(bx, bx - side * 3), y + 12, Math.max(bx, bx - side * 3) + 1, y + 13, c);
            }
        }
        Component l = Component.translatable(label);
        g.drawString(font, l, cx - font.width(l) / 2, y + 18, 0xFF000000 | (lit ? GOLD : MUTED), true);
    }

    private static void answer(GuiGraphics g, Font font, int w, int h, long t) {
        if (said == null) return;
        long age = t - saidAt;
        if (age > SAID_MS) { said = null; return; }
        float a = Mth.clamp(Math.min(age / 150f, (SAID_MS - age) / 400f), 0, 1);
        if (a < 0.05f) return;
        int y = h / 2 + 57;
        for (FormattedCharSequence line : font.split(Subtitles.keyed(said), Math.min(w - 40, 230))) {
            g.drawString(font, line, w / 2 - font.width(line) / 2, y, Subtitles.alpha(praise(said) ? GREEN : INK, a), true);
            y += 10;
        }
    }
}
