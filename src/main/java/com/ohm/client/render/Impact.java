package com.ohm.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ohm.OhmMod;
import com.ohm.client.SampleInput;
import com.ohm.client.cinema.Cinema;
import com.ohm.combat.Sample;
import com.ohm.compat.EpicFightPose;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * 0.10.18 (orientação 037): o instante do contato, em tempo real e só para quem bateu. Um acerto confirmado para o desenho do golpe
 * (hitstop), empurra a lente uma vez (impulso) e mostra um quadro de impacto no ponto em que a arma encontrou o alvo. Os três saem da mesma
 * linha de {@link #feel}, uma vez por golpe, por mais inimigos que ele pegue.
 *
 * <p>Nada aqui atrasa o servidor, a entrada, a janela do Epic Fight ou o dano: o tempo mostrado é trocado só entre o começo e o fim do desenho de
 * cada quadro e devolvido antes do tick. Errar não chega aqui.</p>
 *
 * <p>Arma nova: uma linha em {@link #FAMILIES}; quem tem gestos próprios no Blender ganha um caso em {@link #feel}.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Impact {
    /** Para onde a lente cede: de lado com a lâmina, na diagonal dela, para trás, para trás e para baixo. */
    private enum Way { NONE, SIDE, SLANT, BACK, SINK }
    /** @param stop ms parado @param push blocos da lente @param back ms da volta da lente @param frame ms do quadro de impacto @param heavy golpe que fecha */
    private record Feel(float stop, float push, Way way, float back, float frame, boolean heavy) {}

    private static final Feel PASS = new Feel(35, 0, Way.NONE, 0, 0, false);
    /**
     * 0.10.22: o impacto das armas que ainda não têm gestos próprios, uma linha por família: golpe comum, golpe firme (3, aparo, corrida, esquiva, salto) e
     * golpe que fecha. A leve quase não para; a haste recua a lente porque fura; o punho para mais do que o tamanho dele sugere, porque é o corpo que bate.
     */
    private record Kin(int plate, Feel light, Feel firm, Feel close) {}
    private static final java.util.Map<String, Kin> FAMILIES = java.util.Map.of(
            "espada_viagem", new Kin(4, new Feel(30, 0.012f, Way.SIDE, 95, 22, false), new Feel(36, 0.018f, Way.SLANT, 110, 26, false), new Feel(46, 0.030f, Way.SLANT, 135, 32, true)),
            "sabre_veu", new Kin(17, new Feel(24, 0.013f, Way.SIDE, 90, 22, false), new Feel(30, 0.022f, Way.BACK, 105, 26, false), new Feel(42, 0.034f, Way.SLANT, 135, 34, true)),
            "fio_vigilia", new Kin(7, new Feel(34, 0.016f, Way.SLANT, 115, 26, false), new Feel(42, 0.024f, Way.SLANT, 130, 30, false), new Feel(54, 0.040f, Way.SINK, 160, 38, true)),
            "farol_submerso", new Kin(8, new Feel(38, 0.022f, Way.BACK, 125, 28, false), new Feel(46, 0.030f, Way.BACK, 145, 32, false), new Feel(58, 0.046f, Way.SINK, 175, 40, true)));
    private static Kin kin(String clip) { int i = Math.max(clip.indexOf(Sample.MARK), clip.indexOf("_nova_")); return i < 0 ? null : FAMILIES.get(clip.substring(0, i)); }

    /** Subida da lente e o tempo que o desenho leva para alcançar o jogo depois de solto. */
    private static final float RISE = 22, CATCH = 95;

    private static Feel feel, lens;
    /** O que o quadro em cena mostra. Separado da parada, porque o de um poder pode aparecer enquanto a arma ainda está presa ao corpo. */
    private static Feel shown;
    private static ClientLevel level;
    private static String clip = "";
    private static int beat = Integer.MIN_VALUE, blow = Integer.MIN_VALUE;
    private static boolean own, holding;
    /** Quadro de impacto da arma: 0 Foice, 1 Marreta, 2 Espada Grande, 3 Horizonte Partido, 5 Lança, 6 Dentes, 9 Punhos; 4, 7 e 8, {@link #FAMILIES}; de 10 em diante, as matérias de {@link #power}. */
    private static int plate;
    private static long at, shownAt, lensAt;
    private static float held = -1, lag;
    private static Vec3 spot = Vec3.ZERO, run = Vec3.ZERO, from = Vec3.ZERO, now = Vec3.ZERO;
    private static int seed;

    private Impact() {}

    // ------------------------------------------------------------------ números de cada golpe
    private static Feel feel(String clip, String step) {
        if (step.equals("ruptura")) step = "carregado"; // 0.10.54: cada contato dela pesa como a carga cheia
        if (clip.contains("_nova_")) { // 0.10.33: a técnica pesa como um golpe firme; o segundo tempo, como o que fecha. As duas primeiras marteladas dos Punhos são leves
            boolean fists = clip.startsWith("punhos");
            step = switch (step) { case "g" -> "3"; case "g2", "g3" -> fists ? "1" : "4"; case "g4" -> "arremate"; default -> step; };
        }
        if (clip.startsWith("decima_batida_colossal")) return switch (step) {
            case "5", "arremate", "carregado", "pouso" -> new Feel(90, 0.075f, Way.SINK, 200, 44, true);
            case "4", "final", "mergulho" -> new Feel(75, 0.058f, Way.SINK, 190, 40, true);
            case "3", "lanca" -> new Feel(68, 0.050f, Way.BACK, 170, 36, false);
            default -> new Feel(60, 0.042f, Way.BACK, 150, 32, false);
        };
        if (clip.startsWith("lua_cobre_colossal")) return switch (step) {
            case "4", "arremate", "carregado", "final", "pouso" -> new Feel(45, 0.036f, Way.SLANT, 130, 34, true);
            case "3", "ar4", "ar5", "lanca", "mergulho" -> new Feel(34, 0.024f, Way.SLANT, 115, 28, false);
            default -> new Feel(29, 0.017f, Way.SIDE, 100, 23, false);
        };
        if (clip.startsWith("costela_acude_colossal")) return switch (step) { // 0.10.21: entre as duas; a chapa empurra, por isso a lente demora mais a voltar
            case "arremate", "carregado", "pouso" -> new Feel(70, 0.058f, Way.SINK, 210, 40, true);
            case "3" -> new Feel(66, 0.062f, Way.BACK, 200, 36, true); // a ombrada
            case "4", "final", "mergulho", "ar3" -> new Feel(56, 0.044f, Way.SLANT, 180, 34, true);
            case "lanca", "ar2" -> new Feel(50, 0.038f, Way.BACK, 165, 30, false);
            default -> new Feel(44, 0.030f, Way.SLANT, 145, 28, false);
        };
        if (clip.startsWith("horizonte_partido")) return switch (step) { // 0.10.22: a lâmina não para, atravessa; a lente vai de lado com ela
            case "5", "arremate", "carregado", "final", "ar4" -> new Feel(28, 0.040f, Way.SIDE, 150, 38, true);
            case "3", "4", "lanca", "mergulho", "pouso", "corrida" -> new Feel(24, 0.028f, Way.SIDE, 125, 32, false);
            default -> new Feel(20, 0.020f, Way.SIDE, 105, 27, false);
        };
        if (clip.startsWith("lanca_patrulha")) return switch (step) { // 0.10.24: entra e sai; a lente recua um instante no eixo da haste, como quem empurra
            case "carregado", "final", "mergulho", "pouso" -> new Feel(50, 0.040f, Way.BACK, 140, 34, true);
            case "arremesso" -> new Feel(8, 0.030f, Way.BACK, 170, 34, true); // ela já saiu da mão: a lente sente, o corpo quase não
            case "4" -> new Feel(44, 0.034f, Way.SIDE, 140, 30, true); // a varrida
            case "3", "ar3", "lanca", "aparo", "corrida", "baixo" -> new Feel(39, 0.026f, Way.BACK, 105, 27, false);
            default -> new Feel(30, 0.015f, Way.BACK, 80, 22, false);
        };
        if (clip.startsWith("punhos_fundidor")) return switch (step) { // para mais do que o tamanho sugere, porque é o corpo que bate; os rápidos quase não param, para a sequência não engasgar
            case "arremate", "carregado", "final", "pouso", "mergulho" -> new Feel(62, 0.054f, Way.BACK, 135, 32, true);
            case "4", "ar4", "lanca" -> new Feel(50, 0.040f, Way.SLANT, 115, 28, true);
            case "3", "ar3", "baixo", "corrida", "aparo" -> new Feel(40, 0.030f, Way.SIDE, 90, 24, false);
            default -> new Feel(27, 0.016f, Way.SIDE, 65, 18, false);
        };
        if (clip.startsWith("dentes_vau")) return switch (step) { // 0.10.33: quase não para, porque ela já está saindo; só a tesoura e a queda seguram
            case "4", "carregado", "final", "ar5", "pouso", "mergulho" -> new Feel(34, 0.024f, Way.SLANT, 105, 26, true);
            case "3", "lanca", "aparo", "corrida", "esquiva", "ar3", "baixo" -> new Feel(21, 0.012f, Way.SIDE, 78, 20, false);
            default -> new Feel(15, 0.007f, Way.SIDE, 62, 16, false);
        };
        Kin k = kin(clip);
        if (k != null) return switch (step) {
            case "4", "5", "arremate", "carregado", "queda", "final", "mergulho", "pouso" -> k.close;
            case "3", "aparo", "corrida", "esquiva", "ar", "lanca", "baixo", "ar3", "ar4" -> k.firm;
            default -> k.light;
        };
        return PASS;
    }

    /** Quantos ticks o rastro deste golpe dura: Foice 1,6 a 2,6, Espada Grande 2,2 a 2,8, Marreta 2,5 a 3,4, Lança e Punhos 1,4 a 2,2, as de {@link #FAMILIES} 1,7 a 2,6. Zero: a arma guarda o tempo antigo. */
    public static float tail(String clip, String step) {
        Feel f = feel(clip, step);
        if (f == PASS) return 0;
        Kin k = kin(clip);
        if (k != null) return (k.plate == 4 ? 1.7f : 2.0f) * (f.heavy ? 1.3f : 1); // 0.10.37: Espada, Vigília e Farol têm rastro próprio em vfx/Ink
        if (clip.startsWith("horizonte")) return f.heavy ? 2.4f : 1.8f;
        if (clip.startsWith("costela")) return f.heavy ? 2.8f : 2.2f;
        if (clip.startsWith("lanca")) return f.heavy ? 2.2f : 1.6f;
        if (clip.startsWith("punhos")) return f.heavy ? 2.0f : 1.4f;
        if (clip.startsWith("dentes")) return f.heavy ? 2.0f : 1.3f;
        return clip.startsWith("decima") ? f.heavy ? f.stop >= 90 ? 3.4f : 3.0f : 2.5f : f.heavy ? 2.6f : f.push > 0.02f ? 1.9f : 1.6f;
    }

    // ------------------------------------------------------------------ o acerto
    /** O servidor confirmou um contato de quem joga aqui. Devolve verdadeiro se este golpe tem impacto próprio (a câmera antiga não soma). */
    static boolean felt(WeaponMarks.Fx f) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !SampleInput.on() || f.at(0).distanceToSqr(mc.player.position()) > 36) return false;
        EpicFightPose.Playing g = EpicFightPose.playing(mc.player);
        if (g == null || !Sample.own(g.clip())) return false;
        Feel to = feel(g.clip(), g.clip().substring(g.clip().lastIndexOf('_') + 1));
        int b = WeaponMarks.beat(mc.player.getId(), g);
        if ((int) f.v[7] != mc.player.getId()) return false; // só quem bateu sente
        if ((int) f.v[9] == blow && b == beat && g.clip().equals(clip) && System.nanoTime() - at < 1_200_000_000L) return to != PASS; // outro alvo do mesmo golpe
        float late = WeaponMarks.late(g);
        beat = b;
        blow = (int) f.v[9];
        if (late > 0.10f) return to != PASS; // a confirmação chegou com o corpo já em outra pose: parar agora seria um tropeço
        begin(mc, g.clip(), weigh(to, f), late > 0.03f ? 0.5f : 1, true);
        plate = g.clip().startsWith("decima") ? 1 : g.clip().startsWith("costela") ? 2 : g.clip().startsWith("horizonte") ? 3 : g.clip().startsWith("lanca") ? 5 : g.clip().startsWith("punhos") ? 9 : g.clip().startsWith("dentes") ? 6 : kin(g.clip()) != null ? kin(g.clip()).plate : 0;
        spot = f.at(0);
        Vec3 d = f.at(3);
        run = WeaponMarks.run(mc.player.getId());
        run = run.subtract(d.scale(run.dot(d) * 0.7));
        run = run.lengthSqr() < 1e-5 ? new Vec3(-d.z, 0.2, d.x).normalize() : run.normalize();
        seed++;
        shown = feel;
        shownAt = to.frame > 0 ? 0 : -1;
        return to != PASS;
    }

    /** 0.10.20: o corpo duro segura a arma um pouco mais, e o golpe que derruba fica à vista. Só a parada muda, e nunca passa de 120 ms. */
    private static Feel weigh(Feel f, WeaponMarks.Fx x) {
        float k = switch (com.ohm.creature.Matter.at((int) x.v[10])) { case METAL, ARMOR -> 1.15f; case STONE -> 1.08f; case FLESH -> 1; };
        if (x.v.length > 11 && x.v[11] > 0) k *= f.heavy ? 1.35f : 1.2f;
        return k == 1 ? f : new Feel(Math.min(120, f.stop * k), f.push, f.way, f.back, f.frame, f.heavy);
    }

    // ------------------------------------------------------------------ o acerto de um poder (0.10.23)
    /**
     * Cada matéria toca o corpo de um jeito: o Aethr trava, porque o espaço para; o fogo empurra a lente para trás; a água quase não para e leva de lado;
     * a terra pesa mais que tudo; o ar não segura nada; em Nhar o rasgo puxa na diagonal. Leve, firme e o que fecha.
     */
    private static final Feel[][] MATTERS = {
            {new Feel(18, 0, Way.NONE, 0, 20, false), new Feel(44, 0.018f, Way.BACK, 120, 30, false), new Feel(95, 0.058f, Way.SINK, 220, 46, true)},
            {new Feel(20, 0.014f, Way.BACK, 100, 22, false), new Feel(34, 0.034f, Way.BACK, 130, 28, false), new Feel(60, 0.052f, Way.BACK, 170, 38, true)},
            {new Feel(14, 0.014f, Way.SIDE, 140, 22, false), new Feel(20, 0.024f, Way.SIDE, 160, 28, false), new Feel(36, 0.040f, Way.SIDE, 190, 36, true)},
            {new Feel(34, 0.026f, Way.SINK, 130, 26, false), new Feel(62, 0.048f, Way.SINK, 170, 34, false), new Feel(100, 0.070f, Way.SINK, 210, 46, true)},
            {new Feel(0, 0.012f, Way.SLANT, 95, 20, false), new Feel(14, 0.022f, Way.SLANT, 110, 24, false), new Feel(28, 0.036f, Way.SLANT, 140, 32, true)},
            {new Feel(20, 0.010f, Way.SLANT, 80, 20, false), new Feel(30, 0.024f, Way.SLANT, 100, 26, false), new Feel(58, 0.050f, Way.SLANT, 160, 38, true)}};

    /**
     * O servidor confirmou que um poder deste jogador feriu. O corpo só para se ainda está no gesto da habilidade; o que chega depois (o colapso, o chão da
     * Inversão, os mortos, o enlace) empurra a lente e mostra o quadro no lugar do contato, sem prender quem já está fazendo outra coisa.
     */
    static void power(int who, int matter, int weight, Vec3 point, Vec3 dir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || who != mc.player.getId() || !SampleInput.on() || point.distanceToSqr(mc.player.position()) > 196 || matter < 0 || matter >= MATTERS.length) return;
        EpicFightPose.Playing g = EpicFightPose.playing(mc.player);
        boolean body = g != null && (g.clip().contains("orun4_") || g.clip().contains("aethr4_") || g.clip().contains("nhar4_"));
        if (!body && weight == 0) return; // batida leve de uma zona, longe do gesto: o som basta
        Feel to = MATTERS[matter][Mth.clamp(weight, 0, 2)];
        boolean busy = holding && own && feel != null && g != null && g.clip().equals(clip) && !body;
        if (busy) { // a arma ainda está presa no corpo de alguém: ela continua mandando na pose
            if (to.push > now.length()) { from = now; lens = to; lensAt = System.nanoTime(); }
        } else {
            begin(mc, body ? g.clip() : "", to, 1, true);
            holding = body && to.stop > 0;
        }
        plate = 10 + matter;
        spot = point;
        Vec3 side = dir.cross(new Vec3(0, 1, 0));
        run = switch (matter) { case 2 -> side.add(0, 0.15, 0); case 3 -> dir.add(0, 0.9, 0); case 5 -> side.add(0, seed % 2 == 0 ? 0.8 : -0.8, 0); case 4 -> side.add(0, 0.6, 0); default -> dir.add(side.scale(0.4)).add(0, 0.25, 0); };
        run = run.lengthSqr() < 1e-5 ? new Vec3(1, 0, 0) : run.normalize();
        seed++;
        shown = to;
        shownAt = 0;
    }

    // ------------------------------------------------------------------ o choque do aparo (0.10.25)
    /** Do meio de uma série, cheio, e o que fecha: o corpo trava, a lente recua uma vez e volta devagar. */
    private static final Feel[] CLASH = {new Feel(60, 0.030f, Way.BACK, 130, 34, false), new Feel(115, 0.075f, Way.BACK, 240, 60, false), new Feel(170, 0.130f, Way.SINK, 340, 84, true)};

    /** Quem joga aqui aparou no instante exato. O controle não espera: só o desenho para, e só o dele. */
    static void clash(int weight, Vec3 point, Vec3 dir, int side) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !SampleInput.on()) return;
        EpicFightPose.Playing g = EpicFightPose.playing(mc.player);
        Feel to = CLASH[Mth.clamp(weight, 0, 2)];
        begin(mc, g != null && g.clip().contains("_novo_desvia") ? g.clip() : "", to, 1, true);
        plate = 16;
        spot = point;
        Vec3 across = new Vec3(-dir.z, 0, dir.x);
        run = across.scale(side).add(0, 0.45, 0).normalize();
        seed++;
        shown = to;
        shownAt = 0;
    }

    /** O aparo: as duas forças param uma na outra. Duas cunhas escuras que se encostam, a linha clara entre elas e a sobra que escapa só pelas pontas. */
    private static void lock(Telegraph.Pen pen, Vec3 o, Vec3 u, Vec3 v, Vec3 n, float k, boolean calm) {
        RandomSource r = RandomSource.create(seed * 7919L);
        double big = shown.heavy ? 1.45 : shown.stop < 60 ? 0.75 : 1.1, len = 0.85 * big, open = 0.03 + 0.10 * k;
        float al = calm ? 0.45f : 0.92f - 0.3f * k;
        Vec3 behind = o.subtract(n.scale(0.05)), front = o.add(n.scale(0.03));
        for (int h = -1; h <= 1; h += 2) {
            Vec3 in = behind.add(v.scale(h * open)), peak = behind.add(v.scale(h * (open + 0.38 * big * (1 - 0.35 * k)))).add(u.scale(h * 0.12 * big));
            pen.quad(in.subtract(u.scale(len)), in.add(u.scale(len)), peak.add(u.scale(0.16 * big)), peak.subtract(u.scale(0.16 * big)), 0x141A24, al * 0.8f);
        }
        if (calm) return;
        spindle(pen, front, u, v, len * (1 + 0.25 * k), 0.045 * big * (1 - 0.5 * k), 0xF4F8FF, al);
        spindle(pen, front.add(n.scale(0.01)), v, u, 0.24 * big * (1 - k), 0.05 * big, 0xF4F8FF, al);
        for (int i = 0; i < (shown.heavy ? 10 : 6); i++) {
            double a = (i % 2 == 0 ? 0 : Math.PI) + (r.nextDouble() - 0.5) * 0.7, r0 = len * (0.55 + 0.35 * r.nextDouble()) + 0.3 * k;
            shard(pen, front, u, v, a, r0, r0 + (0.18 + 0.4 * r.nextDouble()) * big, 0.022, i % 3 == 0 ? 0xFFE7C0 : 0x9CC2F2, al);
        }
    }

    /** Parada curta de quem não tem impacto próprio (as colossais fora do estilo novo). */
    static void brief() {
        Minecraft mc = Minecraft.getInstance();
        EpicFightPose.Playing g = mc.player == null ? null : EpicFightPose.playing(mc.player);
        if (g != null) { begin(mc, g.clip(), new Feel(45, 0, Way.NONE, 0, 0, false), 1, false); shownAt = -1; }
    }

    private static void begin(Minecraft mc, String what, Feel to, float part, boolean style) {
        feel = part < 1 ? new Feel(to.stop * part, to.push * part, to.way, to.back, to.frame, to.heavy) : to;
        clip = what;
        own = style;
        level = mc.level;
        at = System.nanoTime();
        if (feel.push > 0 && feel.push >= now.length()) { from = now; lens = feel; lensAt = at; } // o recuo forte toma o lugar do fraco; nunca se somam
        held = -1;
        holding = true;
    }

    private static float ms() { return (System.nanoTime() - at) / 1e6f; }

    private static void clear() { feel = lens = shown = null; holding = false; held = -1; lag = 0; shownAt = -1; from = now = Vec3.ZERO; beat = blow = Integer.MIN_VALUE; clip = ""; }

    private static boolean stale(Minecraft mc) {
        return mc.player == null || mc.level != level || !mc.player.isAlive() || mc.isPaused() || own && !SampleInput.on() || Cinema.scene() != Cinema.Scene.NONE || com.ohm.client.hud.Subtitles.inConversation();
    }

    // ------------------------------------------------------------------ hitstop
    /** Quem apanhou agora também espera: a mola dele só parte quando a arma solta. */
    static boolean stopped() { return holding && feel != null && ms() < feel.stop; }

    /** Quantos ticks o corpo desenhado está atrás do jogo; o rastro usa isto para nunca passar à frente da arma. */
    public static float lag(int who) { var me = Minecraft.getInstance().player; return lag > 0 && me != null && me.getId() == who ? lag : 0; }

    @SubscribeEvent
    public static void before(RenderFrameEvent.Pre event) {
        if (feel == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (stale(mc)) { clear(); return; }
        float t = ms();
        if (!holding) { if (t > 300) feel = lens = null; return; }
        EpicFightPose.Playing g = EpicFightPose.playing(mc.player);
        float step = g == null ? 0 : g.to() - g.from();
        if (g == null || !g.clip().equals(clip) || step <= 0 || step > 0.2f) { holding = false; lag = 0; return; } // trocou de golpe: nada a segurar
        float real = Mth.lerp(event.getPartialTick().getGameTimeDeltaPartialTick(false), g.from(), g.to());
        if (held < 0) held = real;
        float k = Mth.clamp((t - feel.stop) / CATCH, 0, 1), view = held + (real - held) * k * k * (3 - 2 * k);
        if (k >= 1 || view > real) { holding = false; lag = 0; return; }
        lag = (real - view) / step;
        EpicFightPose.show(mc.player, view);
    }

    @SubscribeEvent
    public static void after(RenderFrameEvent.Post event) { EpicFightPose.restore(); }

    /** Garantia: o jogo nunca anda com o tempo do desenho. */
    @SubscribeEvent
    public static void tick(ClientTickEvent.Pre event) { EpicFightPose.restore(); }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { EpicFightPose.restore(); clear(); }

    // ------------------------------------------------------------------ impulso da lente
    /** Desvio da lente neste quadro, no mundo; {@code ShoulderCam} soma no fim e ainda passa pela colisão. Um só recuo amortecido, sem tremor. */
    public static Vec3 kick(Vec3 fwd, Vec3 right) {
        if (lens == null) return now = Vec3.ZERO;
        float t = (System.nanoTime() - lensAt) / 1e6f, comfort = Cinema.comfort();
        if (comfort < 0.05f || t > RISE + lens.back) return now = Vec3.ZERO;
        Vec3 up = right.cross(fwd).normalize(), d = switch (lens.way) {
            case SIDE -> right.scale(run.dot(right) < 0 ? -1 : 1);
            case SLANT -> { Vec3 q = right.scale(run.dot(right)).add(up.scale(run.dot(up))); yield q.lengthSqr() < 1e-3 ? right : q.normalize(); }
            case BACK -> fwd.scale(-1);
            case SINK -> fwd.scale(-0.7).subtract(up.scale(0.7));
            case NONE -> Vec3.ZERO;
        };
        double in = Mth.smoothstep(Math.min(1, t / RISE)), out = t <= RISE ? 1 : 1 - (t - RISE) / lens.back;
        return now = from.scale(1 - in).add(d.scale(lens.push * comfort * in * out * out));
    }

    // ------------------------------------------------------------------ quadro de impacto
    /** Este acerto está mostrando o próprio quadro: a cena do Photon deixa o clarão com ele e cuida só do que sobra depois. */
    public static boolean framed() { return feel != null && feel.frame > 0 && shownAt >= 0 && ms() < 60 && Cinema.comfort() >= 0.4f; }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || shown == null || shownAt < 0) return;
        long t = System.nanoTime();
        if (shownAt == 0) shownAt = t; // conta do primeiro quadro desenhado, então ele aparece mesmo a poucos quadros por segundo
        float k = (t - shownAt) / 1e6f / shown.frame;
        if (k >= 1) { shownAt = -1; return; }
        Vec3 cam = event.getCamera().getPosition(), n = cam.subtract(spot);
        double far = n.length();
        if (far < 0.8) return;
        n = n.scale(1 / far);
        Vec3 o = spot.add(n.scale(Math.min(0.45, far * 0.2))), u = run.subtract(n.scale(run.dot(n)));
        u = u.lengthSqr() < 1e-4 ? n.cross(new Vec3(0, 1, 0)).normalize() : u.normalize();
        Vec3 v = n.cross(u);
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        MultiBufferSource.BufferSource buf = Minecraft.getInstance().renderBuffers().bufferSource();
        Telegraph.Pen pen = new Telegraph.Pen(buf.getBuffer(RenderType.debugQuads()), pose.last().pose(), cam);
        boolean calm = Cinema.comfort() < 0.4f;
        switch (plate) { case 1 -> crush(pen, o, u, v, n, k, calm); case 2 -> shut(pen, o, u, v, n, k, calm); case 3 -> split(pen, o, u, v, n, k, calm); case 4, 6, 7, 8, 17 -> kindred(pen, o, u, v, n, k, calm); case 5 -> pierce(pen, o, u, v, n, k, calm); case 9 -> forge(pen, o, u, v, n, k, calm); case 10, 11, 12, 13, 14, 15 -> matter(pen, o, u, v, n, k, calm); case 16 -> lock(pen, o, u, v, n, k, calm); default -> incise(pen, o, u, v, n, k, calm); }
        buf.endBatch(RenderType.debugQuads());
        pose.popPose();
    }

    private static Vec3 on(Vec3 o, Vec3 u, Vec3 v, double a, double r) { return o.add(u.scale(Math.cos(a) * r)).add(v.scale(Math.sin(a) * r)); }

    /** Farpa: losango comprido que nasce em {@code r0} e acaba em ponta em {@code r1}. */
    private static void shard(Telegraph.Pen pen, Vec3 o, Vec3 u, Vec3 v, double a, double r0, double r1, double w, int rgb, float al) {
        Vec3 c = on(Vec3.ZERO, u, v, a + Math.PI / 2, w), m = on(o, u, v, a, r0 + (r1 - r0) * 0.3);
        pen.quad(on(o, u, v, a, r0), m.add(c), on(o, u, v, a, r1), m.subtract(c), rgb, al);
    }

    /** Marreta: a mancha escura atrás, um núcleo pequeno de cobre e marfim, farpas curtas e o ar fechando em anel para dentro. */
    private static void crush(Telegraph.Pen pen, Vec3 o, Vec3 u, Vec3 v, Vec3 n, float k, boolean calm) {
        RandomSource r = RandomSource.create(seed * 7919L);
        double big = shown.heavy ? 1.35 : 1;
        int spikes = shown.heavy ? 11 : 8;
        float al = calm ? 0.45f : 0.9f - 0.3f * k;
        for (int i = 0; i < spikes; i++) {
            double a = (i + 0.7 * r.nextDouble()) * Math.PI * 2 / spikes, len = big * (0.55 + 0.55 * r.nextDouble()) * (0.85 + 0.3 * k), w = big * (0.07 + 0.05 * r.nextDouble());
            shard(pen, o.subtract(n.scale(0.06)), u, v, a, 0.05, len, w * 1.7, 0x24160F, al * 0.85f);
            if (!calm) shard(pen, o, u, v, a, 0.10, len * 0.72, w * 0.7, i % 3 == 0 ? 0xFFF0D6 : 0xD9803F, al);
        }
        if (!calm) for (int i = 0; i < 4; i++) shard(pen, o.add(n.scale(0.03)), u, v, i * Math.PI / 2 + 0.4, -0.10 * big, 0.26 * big, 0.10 * big, 0xFFF3DF, al);
        double ring = big * (1.25 - 0.4 * k);
        for (int i = 0; i < 7; i++) { // compressão: arcos soltos que correm para o centro
            double a = i * Math.PI * 2 / 7 + r.nextDouble() * 0.5, b = a + 0.34 + 0.2 * r.nextDouble();
            pen.quad(on(o, u, v, a, ring), on(o, u, v, a, ring + 0.05), on(o, u, v, b, ring + 0.02), on(o, u, v, b, ring - 0.02), 0x8A5532, al * 0.6f);
        }
    }

    /** Foice: uma incisão na tangente da lâmina, de borda escura, e as faíscas que saem só pelo lado para onde ela foi. */
    private static void incise(Telegraph.Pen pen, Vec3 o, Vec3 u, Vec3 v, Vec3 n, float k, boolean calm) {
        RandomSource r = RandomSource.create(seed * 7919L);
        double len = shown.heavy ? 1.75 : 1.25, w = (shown.heavy ? 0.10 : 0.07) * (1 - 0.5 * k), slide = 0.35 * k;
        float al = calm ? 0.45f : 0.95f - 0.25f * k;
        Vec3 c = o.add(u.scale(slide));
        spindle(pen, c.subtract(n.scale(0.05)), u, v, len * 1.06, w * 2.8, 0x1E1412, al * 0.85f);
        if (calm) return;
        spindle(pen, c.add(v.scale(w * 1.5)), u, v, len * 0.8, w * 0.7, 0xC98560, al);
        spindle(pen, c.add(n.scale(0.03)), u, v, len, w, 0xF4F1EA, al);
        for (int i = 0; i < (shown.heavy ? 7 : 4); i++) {
            double a = (r.nextDouble() - 0.5) * 0.9, r0 = 0.4 + 0.5 * r.nextDouble();
            shard(pen, c, u, v, a, r0, r0 + 0.35 + 0.5 * r.nextDouble(), 0.022, i % 2 == 0 ? 0xFFE2C4 : 0xD98A5A, al);
        }
    }

    /** Espada Grande: duas folhas escuras se fecham sobre a linha do golpe, uma fresta clara entre elas, e as lascas saltam só pelas duas bordas. */
    private static void shut(Telegraph.Pen pen, Vec3 o, Vec3 u, Vec3 v, Vec3 n, float k, boolean calm) {
        RandomSource r = RandomSource.create(seed * 7919L);
        double len = shown.heavy ? 1.45 : 1.1, gap = (shown.heavy ? 0.26 : 0.18) * (1 - k) + 0.03, fat = shown.heavy ? 0.34 : 0.24;
        float al = calm ? 0.45f : 0.9f - 0.3f * k;
        for (int h = -1; h <= 1; h += 2) {
            Vec3 in = o.add(v.scale(h * gap)), out = o.add(v.scale(h * (gap + fat)));
            double lean = h * 0.18 * len; // as pontas não se alinham: a chapa entra torta
            pen.quad(in.add(u.scale(-len + lean)), in.add(u.scale(len + lean)), out.add(u.scale(len * 0.72 + lean)), out.add(u.scale(-len * 0.78 + lean)), 0x2A241B, al * 0.8f);
            if (!calm) pen.quad(in.add(u.scale(-len * 0.8 + lean)), in.add(u.scale(len * 0.86 + lean)), in.add(v.scale(h * 0.035)).add(u.scale(len * 0.7 + lean)), in.add(v.scale(h * 0.035)).add(u.scale(-len * 0.66 + lean)), 0xD9CDB0, al);
        }
        if (calm) return;
        spindle(pen, o.add(n.scale(0.03)), u, v, len * 1.05, gap * 0.55, 0xFBF5E6, al);
        for (int i = 0; i < (shown.heavy ? 10 : 6); i++) {
            double side = i % 2 == 0 ? 1 : -1, a = side * Math.PI / 2 + (r.nextDouble() - 0.5) * 1.1, r0 = gap + fat * (0.7 + 0.5 * r.nextDouble());
            shard(pen, o.add(u.scale((r.nextDouble() - 0.5) * len * 1.3)), u, v, a, r0, r0 + (0.22 + 0.34 * r.nextDouble()) * (0.8 + 0.5 * k), 0.035, i % 3 == 0 ? 0xF2EAD6 : 0x9A8C6E, al);
        }
    }

    /** Horizonte Partido: a linha do corte partida ao meio, cada metade num nível, e o degrau entre as duas é o que se vê. */
    private static void split(Telegraph.Pen pen, Vec3 o, Vec3 u, Vec3 v, Vec3 n, float k, boolean calm) {
        double len = shown.heavy ? 1.9 : 1.35, step = (shown.heavy ? 0.24 : 0.15) * (0.35 + 0.65 * k), w = (shown.heavy ? 0.062 : 0.045) * (1 - 0.4 * k);
        float al = calm ? 0.45f : 0.95f - 0.25f * k;
        for (int h = -1; h <= 1; h += 2) {
            Vec3 in = o.add(v.scale(h * step)).add(u.scale(h * 0.05)), out = in.add(u.scale(h * len)), wide = v.scale(w), dark = v.scale(w * 3.2);
            pen.quad(in.subtract(n.scale(0.05)).subtract(dark), in.subtract(n.scale(0.05)).add(dark), out.add(u.scale(h * 0.12)), out.add(u.scale(h * 0.12)), 0x1E1638, al * 0.85f);
            if (calm) continue;
            pen.quad(in.subtract(wide), in.add(wide), out, out, 0xF6F0FF, al);
            pen.quad(in.add(v.scale(h * w * 2.2)), in.add(v.scale(h * w * 3.0)), out.subtract(u.scale(h * len * 0.35)), out.subtract(u.scale(h * len * 0.35)), 0xC496F0, al);
        }
        if (!calm) pen.quad(o.subtract(v.scale(step)).add(u.scale(0.012)), o.subtract(v.scale(step)).subtract(u.scale(0.012)), o.add(v.scale(step)).subtract(u.scale(0.012)), o.add(v.scale(step)).add(u.scale(0.012)), 0xC496F0, al * 0.7f); // o degrau
    }

    /** O quadro das outras famílias, menor que o das quatro armas próprias: cada uma mostra como toca o corpo, nunca a mesma estrela. */
    private static void kindred(Telegraph.Pen pen, Vec3 o, Vec3 u, Vec3 v, Vec3 n, float k, boolean calm) {
        double big = shown.heavy ? 1.35 : 1;
        float al = calm ? 0.45f : 0.9f - 0.3f * k;
        Vec3 behind = o.subtract(n.scale(0.05)), front = o.add(n.scale(0.03));
        switch (plate) {
            case 4 -> { // Espada: um talho curto e um estilhaço de aço que escapa por um lado só
                spindle(pen, behind, u, v, 0.86 * big, 0.13 * big, 0x1F1B22, al * 0.85f);
                if (calm) return;
                spindle(pen, front, u, v, 0.80 * big, 0.045 * big * (1 - 0.4 * k), 0xF3F0E8, al);
                shard(pen, front, u, v, 0.55, 0.12, (0.55 + 0.25 * k) * big, 0.03, 0xCEB2F0, al);
            }
            case 6 -> { // Dentes: duas presas curtas, lado a lado, que se fecham
                double wide = 0.13 * (1 - 0.6 * k) * big;
                for (int h = -1; h <= 1; h += 2) {
                    Vec3 lean = u.add(v.scale(-h * 0.28)).normalize(), across = v.add(u.scale(h * 0.28)).normalize();
                    spindle(pen, behind.add(v.scale(h * wide)), lean, across, 0.50 * big, 0.075, 0x1D2422, al * 0.8f);
                    if (!calm) spindle(pen, front.add(v.scale(h * wide)), lean, across, 0.46 * big, 0.026, 0xF0ECD8, al);
                }
            }
            case 7 -> { // Fio da Vigília: o talho e a chama de pé que ele acende
                spindle(pen, behind, u, v, 1.05 * big, 0.15 * big, 0x2A1E10, al * 0.85f);
                if (calm) return;
                spindle(pen, front, u, v, 0.98 * big, 0.042 * big, 0xFFF4DA, al);
                Vec3 up = new Vec3(0, 1, 0), side = n.cross(up).lengthSqr() < 1e-4 ? v : n.cross(up).normalize();
                for (int i = shown.heavy ? -1 : 0; i <= (shown.heavy ? 1 : 0); i++) spindle(pen, front.add(side.scale(0.24 * i)).add(up.scale(0.10)), up, side, (i == 0 ? 0.52 : 0.34) * big * (0.7 + 0.3 * k), 0.035, 0xFFC860, al);
            }
            case 17 -> { // Sabre do Véu: duas dobras de pano fechadas, e o corte só aparece na fresta entre elas
                double gap = (0.05 + 0.16 * k) * big;
                for (int h = -1; h <= 1; h += 2) spindle(pen, behind.add(v.scale(h * gap)), u.add(v.scale(h * 0.10)).normalize(), v, 0.92 * big, 0.12 * big * (1 - 0.4 * k), 0x201C38, al * 0.85f);
                if (!calm) spindle(pen, front, u, v, 1.02 * big * (0.6 + 0.4 * k), 0.030 * big, 0xF4F1E6, al);
            }
            default -> { // Farol: a mesma linha vista três vezes através do vidro, e as cores se separam
                spindle(pen, behind, u, v, 1.0 * big, 0.17 * big, 0x12242A, al * 0.8f);
                if (calm) return;
                double off = (0.03 + 0.10 * k) * big;
                spindle(pen, front.add(v.scale(off)), u, v, 0.86 * big, 0.034, 0x9FD8E8, al);
                spindle(pen, front, u, v, 0.94 * big, 0.030, 0xFFFFFF, al);
                spindle(pen, front.subtract(v.scale(off)), u, v, 0.86 * big, 0.034, 0xF2D69A, al);
            }
        }
    }

    /** Lança (0.10.24): o furo é pequeno e escuro, e o que abre está atrás dele. Três farpas compridas saem do outro lado e um risco claro marca o eixo da haste. */
    private static void pierce(Telegraph.Pen pen, Vec3 o, Vec3 u, Vec3 v, Vec3 n, float k, boolean calm) {
        double big = shown.heavy ? 1.4 : 1;
        float al = calm ? 0.45f : 0.95f - 0.3f * k;
        Vec3 behind = o.subtract(n.scale(0.06)), front = o.add(n.scale(0.03));
        for (int i = -1; i <= 1; i++) { // as farpas seguem a ponta: um leque estreito, nunca uma estrela
            double a = i * (0.20 + 0.16 * k), far = (i == 0 ? 1.15 : 0.82) * big * (0.7 + 0.3 * k);
            shard(pen, behind, u, v, a, 0.10, far, 0.085 * big, 0x231F18, al * 0.85f);
            if (!calm) shard(pen, front, u, v, a, 0.16, far * 0.82, 0.026 * big, i == 0 ? 0xFFFBEA : 0xD8CBA4, al);
        }
        hoop(pen, behind, u, v, (0.10 + 0.07 * k) * big, 0.10 * big, 10, 0x1A1712, al);
        if (calm) return;
        hoop(pen, front, u, v, (0.15 + 0.12 * k) * big, 0.022, 12, 0xF2E8CC, al);
        spindle(pen, front.subtract(u.scale(0.55 * big)), u, v, 0.42 * big, 0.016, 0xF2E8CC, al * 0.8f); // de onde a haste veio
    }

    /** Punhos (0.10.24): o anel cheio dos nós dos dedos, achatado contra o corpo, e quatro brasas que saltam para onde o soco foi. O que fecha abre um segundo anel. */
    private static void forge(Telegraph.Pen pen, Vec3 o, Vec3 u, Vec3 v, Vec3 n, float k, boolean calm) {
        double big = shown.heavy ? 1.45 : 1;
        float al = calm ? 0.45f : 0.95f - 0.35f * k;
        Vec3 behind = o.subtract(n.scale(0.06)), front = o.add(n.scale(0.03)), thin = u.scale(0.62); // achatado no rumo do golpe
        hoop(pen, behind, thin, v, (0.24 + 0.24 * k) * big, 0.16 * big * (1 - 0.6 * k), 9, 0x2A140C, al * 0.9f);
        if (calm) return;
        hoop(pen, front, thin, v, (0.20 + 0.28 * k) * big, 0.034 * big, 9, 0xFF9A4A, al);
        if (shown.heavy) hoop(pen, front, thin, v, (0.42 + 0.46 * k) * big, 0.020, 14, 0xD2622A, al * 0.7f);
        for (int i = 0; i < 4; i++) {
            Vec3 knot = front.add(v.scale((i - 1.5) * 0.11 * big));
            spindle(pen, knot, u, v, 0.055 * big, 0.030 * big, 0xFFF0D2, al);
            shard(pen, knot, u, v, (i - 1.5) * 0.22, 0.14 + 0.30 * k, (0.34 + 0.42 * k) * big, 0.020, i % 2 == 0 ? 0xFFC27A : 0xFF8A3C, al);
        }
    }

    /** O quadro de um poder: uma forma por matéria, sempre com o escuro por trás. Nenhuma é estrela, porque nenhuma bate como o metal. */
    private static void matter(Telegraph.Pen pen, Vec3 o, Vec3 u, Vec3 v, Vec3 n, float k, boolean calm) {
        RandomSource r = RandomSource.create(seed * 7919L);
        double big = shown.heavy ? 1.5 : 1;
        float al = calm ? 0.45f : 0.92f - 0.28f * k;
        Vec3 behind = o.subtract(n.scale(0.05)), front = o.add(n.scale(0.03)), up = new Vec3(0, 1, 0), wide = n.cross(up).lengthSqr() < 1e-4 ? v : n.cross(up).normalize();
        switch (plate) {
            case 10 -> { // Aethr: um círculo exato e a linha que o corta; as duas metades já não se encontram
                double slip = 0.26 * big * (0.4 + 0.6 * k), rad = 0.62 * big;
                for (int h = 0; h < 2; h++) {
                    Vec3 off = u.scale(h == 0 ? slip : -slip);
                    band(pen, behind.add(off), u, v, rad, 0.15 * big, h * Math.PI, (h + 1) * Math.PI, 10, 0x120C22, al * 0.85f);
                    if (!calm) band(pen, front.add(off), u, v, rad, 0.032, h * Math.PI, (h + 1) * Math.PI, 14, 0xF8F0DE, al);
                }
                pen.quad(behind.subtract(u.scale(1.25 * big)), behind.add(v.scale(0.06)), behind.add(u.scale(1.25 * big)), behind.subtract(v.scale(0.06)), 0x120C22, al);
                if (!calm) pen.quad(front.subtract(u.scale(1.15 * big)), front.add(v.scale(0.016)), front.add(u.scale(1.15 * big)), front.subtract(v.scale(0.016)), 0xB79AF0, al);
            }
            case 11 -> { // Fogo: uma língua só, que se curva para onde o corpo ia
                double tall = 0.95 * big * (0.75 + 0.35 * k);
                Vec3 lean = up.add(u.scale(0.45)).normalize(), across = n.cross(lean).normalize(), root = up.scale(0.25 * big);
                spindle(pen, behind.add(root), lean, across, tall, 0.30 * big, 0x2A120A, al * 0.85f);
                if (calm) return;
                spindle(pen, o.add(root), lean, across, tall * 0.84, 0.17 * big, 0xC8573A, al);
                spindle(pen, front.add(root.scale(0.4)), lean, across, tall * 0.5, 0.07 * big, 0xFFE4C0, al);
                for (int i = 0; i < 3; i++) shard(pen, front.add(lean.scale(tall * (0.2 + 0.25 * i))), lean, across, (r.nextDouble() - 0.5) * 1.2, 0.1, 0.4 * big, 0.03, 0xFFB070, al);
            }
            case 12 -> { // Água: duas cristas abertas para o mesmo lado, a de fora já se desfazendo
                for (int i = 0; i < 2; i++) {
                    double rad = big * (0.52 + 0.34 * i + 0.16 * k), half = 1.15 - 0.25 * i;
                    Vec3 off = u.scale(-0.3 * big);
                    band(pen, behind.add(off), u, v, rad, (0.24 - 0.08 * i) * big, -half, half, 12, 0x17312E, al * 0.8f);
                    if (!calm) band(pen, front.add(off), u, v, rad + 0.05, (0.10 - 0.05 * i) * big, -half * 0.9, half * 0.9, 12, i == 0 ? 0xF1F7F2 : 0x6FA79A, al);
                }
                if (!calm) for (int i = 0; i < 4; i++) { double a = (r.nextDouble() - 0.5) * 1.6; shard(pen, front, u, v, a, 0.75 * big, (0.85 + 0.25 * k) * big, 0.03, 0xBFE0D6, al); }
            }
            case 13 -> { // Terra: blocos de quina viva empurrados para cima, cada um num ângulo
                int many = shown.heavy ? 6 : 4;
                for (int i = 0; i < many; i++) {
                    double x = (i - (many - 1) / 2.0) * 0.30 * big, tall = big * (0.45 + 0.35 * r.nextDouble()) * (0.8 + 0.3 * k), w = (0.12 + 0.05 * r.nextDouble()) * big, skew = x * 0.55;
                    Vec3 foot = wide.scale(x).add(up.scale(-0.35 * big)), top = foot.add(up.scale(tall)).add(wide.scale(skew));
                    pen.quad(behind.add(foot).subtract(wide.scale(w * 1.4)), behind.add(foot).add(wide.scale(w * 1.4)), behind.add(top).add(wide.scale(w * 1.1)).add(up.scale(0.05)), behind.add(top).subtract(wide.scale(w * 1.1)).add(up.scale(0.09)), 0x201A14, al * 0.9f);
                    if (!calm) pen.quad(front.add(foot).subtract(wide.scale(w)), front.add(foot).add(wide.scale(w * 0.2)), front.add(top).add(wide.scale(w * 0.1)), front.add(top).subtract(wide.scale(w * 0.8)), i % 2 == 0 ? 0xC9B48C : 0x8C7650, al);
                }
            }
            case 14 -> { // Ar: três ganchos finos que se perseguem, sem centro
                for (int i = 0; i < 3; i++) {
                    double a = i * Math.PI * 2 / 3 + 1.1 * k, rad = big * (0.40 + 0.14 * i);
                    band(pen, behind, u, v, rad, 0.10 * big, a, a + 1.5, 9, 0x26302E, al * 0.6f);
                    if (!calm) band(pen, front, u, v, rad + 0.02, 0.035 * big, a + 0.1, a + 1.45, 9, 0xE6F0E8, al);
                }
            }
            default -> { // Nhar: três rasgos tortos, com o fundo preto à mostra e osso numa beira só
                for (int i = -1; i <= 1; i++) {
                    Vec3 last = null, dark = null;
                    double len = big * (0.95 - 0.18 * Math.abs(i));
                    for (int j = 0; j <= 5; j++) {
                        double x = j / 2.5 - 1, fat = (1 - x * x) * 0.085 * big * (0.8 + 0.5 * k) + 0.004;
                        Vec3 p = u.scale(x * len).add(v.scale(i * 0.27 * big + (j == 0 || j == 5 ? 0 : (r.nextDouble() - 0.5) * 0.13 * big))), a = p.add(v.scale(fat)), b = p.subtract(v.scale(fat));
                        if (last != null) {
                            pen.quad(behind.add(last), behind.add(a), behind.add(b), behind.add(dark), 0x120A0E, al);
                            if (!calm) pen.quad(front.add(last), front.add(a), front.add(a).add(v.scale(0.03 * big)), front.add(last).add(v.scale(0.03 * big)), i == 0 ? 0xD8674E : 0xEDE1C8, al);
                        }
                        last = a;
                        dark = b;
                    }
                }
            }
        }
    }

    /** Pedaço de aro que afina nas duas pontas. */
    private static void band(Telegraph.Pen pen, Vec3 o, Vec3 u, Vec3 v, double r, double w, double from, double to, int cuts, int rgb, float al) {
        for (int i = 0; i < cuts; i++) {
            double x = i / (double) cuts, y = (i + 1) / (double) cuts, a = from + (to - from) * x, b = from + (to - from) * y, wa = w * Math.min(1, 4 * x * (1 - x) + 0.08), wb = w * Math.min(1, 4 * y * (1 - y) + 0.08);
            pen.quad(on(o, u, v, a, r - wa / 2), on(o, u, v, a, r + wa / 2), on(o, u, v, b, r + wb / 2), on(o, u, v, b, r - wb / 2), rgb, al);
        }
    }

    private static void hoop(Telegraph.Pen pen, Vec3 o, Vec3 u, Vec3 v, double r, double w, int cuts, int rgb, float al) {
        for (int i = 0; i < cuts; i++) {
            double a = i * Math.PI * 2 / cuts, b = (i + 1) * Math.PI * 2 / cuts;
            pen.quad(on(o, u, v, a, r), on(o, u, v, a, r + w), on(o, u, v, b, r + w), on(o, u, v, b, r), rgb, al);
        }
    }

    /** Fuso levemente curvo, como a lâmina que o abriu. */
    private static void spindle(Telegraph.Pen pen, Vec3 o, Vec3 u, Vec3 v, double len, double w, int rgb, float al) {
        int cuts = 8;
        Vec3 pa = null, pb = null;
        for (int i = 0; i <= cuts; i++) {
            double x = i * 2.0 / cuts - 1, fat = w * (1 - x * x), bow = 0.16 * len * (1 - x * x) - 0.10 * len;
            Vec3 m = o.add(u.scale(x * len)).add(v.scale(bow)), a = m.add(v.scale(fat)), b = m.subtract(v.scale(fat));
            if (pa != null) pen.quad(pa, a, b, pb, rgb, al);
            pa = a;
            pb = b;
        }
    }
}
