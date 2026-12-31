package com.ohm.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.ohm.OhmMod;
import com.ohm.client.cinema.Cinema;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Method;

/**
 * 0.6.7 (doc 014 §1): câmera sobre o ombro na exploração e no combate da campanha, dona única da posição da lente
 * em terceira pessoa (sem Shoulder Surfing instalado; com ele, o OHM não desloca nada).
 *
 * <ul>
 *   <li>Lente 0,45 bloco à direita do eixo da cabeça, 3,2 atrás, olhos + 0,15, tudo multiplicado pela escala do
 *       avatar. Só a posição muda: a orientação, o modelo, a mão da espada, a entidade e o alcance continuam iguais.</li>
 *   <li>"Trocar ombro" (Z por padrão, remapeável): um toque espelha o deslocamento em 0,22 s; segurar não repete;
 *       a escolha fica em config/ohm-controles.txt.</li>
 *   <li>Parede ou túnel: testa a lateral cheia, a metade e zero, e fica com a primeira que preserva o recuo; só então
 *       encurta o recuo. Encolher é imediato (a lente nunca entra no bloco); voltar é gradual. O lado preferido nunca
 *       troca sozinho.</li>
 *   <li>0.8.0 (doc 018 §1): a mira é fixa no centro ({@link Aim}); o alvo é que é recalculado a partir da lente final.</li>
 *   <li>0.8.0: a lente é posta DEPOIS de {@code Camera.setup}. O evento ComputeCameraAngles sai no começo desse método,
 *       e o próprio Minecraft reposiciona a câmera em seguida: tudo o que era aplicado ali se perdia (era essa a
 *       divergência de 1,9 a 2,6 blocos do registro, e não o Epic Fight). ComputeFov é o primeiro evento do quadro com a
 *       câmera pronta e ainda antes do recorte de visão.</li>
 *   <li>Suspensa em cenas, conversas, qualquer tela (editor, retrato, ficha, escolhas) e primeira pessoa; ao sair,
 *       a preferência volta sozinha, também quando a cena é pulada. Não depende de entrar ou sair do combate.</li>
 * </ul>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class ShoulderCam {
    public static final KeyMapping SWAP = new KeyMapping("ohm.tecla.ombro", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, "ohm.tecla.categoria");
    private static final double BACK = 3.2, LIFT = 0.15, RADIUS = 0.12;
    /**
     * 0.7.1 (doc 016 P0·2): o personagem fica a ~40% da largura (ombro direito) ou ~60% (esquerdo). A lateral é
     * calculada pelo FOV e pela proporção reais do quadro: com 0,45 fixo ele ficava a ~44%, quase no centro.
     */
    private static final double FRAME_X = 0.40;
    private static double fovDeg = 70;
    /** Estado registrado sob depuração só quando muda (perspectiva, bloqueio, lado, lateral pedida/efetiva). */
    private static String lastState = "";
    /**
     * 0.7.2 (doc 017): medidas do MESMO quadro, para achar quem desvia a lente sem culpar um mod por suposição:
     * pedida (sem colisão), depois da colisão, lida logo após aplicar e a final do desenho.
     */
    private static Vec3 asked, applied;
    private static int frame, placedFrame = -1, samples;
    private static final float SWAP_SECONDS = 0.22f;

    /** Lado animado: −1 esquerda … +1 direita. */
    private static float side = 1;
    private static boolean sideInit, heldLast, active;
    private static double curLat = -1, curBack = -1;
    private static long lastNanos;
    private static Method setPos, setTurn;
    private static boolean broken;
    private static Vec3 camPos;
    /** A câmera deste quadro já foi montada pelo jogo e ainda não recebeu a lente do OHM. */
    private static boolean pending;

    private ShoulderCam() {}

    /** O ombro do OHM está deslocando a lente agora? */
    public static boolean active() {
        return active;
    }

    private static boolean allowed(Minecraft mc) {
        if (broken || !Controls.shoulderOn() || com.ohm.compat.Compat.shoulderSurfing()) return false;
        if (mc.player == null || mc.level == null || !ClientState.inCampaign()) return false;
        if (mc.getCameraEntity() != mc.player || mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK) return false;
        return Cinema.scene() == Cinema.Scene.NONE && mc.screen == null && !com.ohm.client.hud.Subtitles.inConversation()
                && com.ohm.client.hud.Subtitles.lockTarget() < 0;
    }

    @SubscribeEvent
    public static void keys(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean pressed = false;
        while (SWAP.consumeClick()) pressed = true;
        // Um toque inverte; repetição do teclado com a tecla segurada não conta.
        // 0.7.0 (doc 015 §1): fora de diálogo, cena e telas, Z sempre mostra o resultado: em outra perspectiva volta
        // para a traseira e aplica o lado pedido. Em diálogo/cena o toque é ignorado (não fica guardado para depois).
        boolean gameplay = mc.player != null && ClientState.inCampaign() && mc.screen == null && !InputGate.locked()
                && Cinema.scene() == Cinema.Scene.NONE;
        if (pressed && !heldLast && gameplay) {
            Controls.flipShoulder();
            if (mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK) Cinema.userPerspective(CameraType.THIRD_PERSON_BACK);
        }
        heldLast = SWAP.isDown() || pressed;
    }

    private static double clip(Minecraft mc, Vec3 from, Vec3 to) {
        double len = from.distanceTo(to);
        if (len < 1e-4) return 0;
        double best = len;
        // Volume perto da lente: oito cantos de um cubo pequeno em volta do segmento (como o recuo vanilla).
        for (int i = 0; i < 8; i++) {
            double ox = ((i & 1) * 2 - 1) * RADIUS, oy = ((i >> 1 & 1) * 2 - 1) * RADIUS, oz = ((i >> 2 & 1) * 2 - 1) * RADIUS;
            Vec3 a = from.add(ox, oy, oz), b = to.add(ox, oy, oz);
            HitResult h = mc.level.clip(new ClipContext(a, b, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
            if (h.getType() != HitResult.Type.MISS) best = Math.min(best, h.getLocation().distanceTo(a) - RADIUS);
        }
        return Mth.clamp(best / len, 0, 1);
    }

    /** Começo da montagem da câmera: só marca o quadro (a posição é aplicada em {@link #fov}, com ela pronta). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void begin(ViewportEvent.ComputeCameraAngles event) {
        pending = event.getCamera() == Minecraft.getInstance().gameRenderer.getMainCamera();
    }

    /** Primeiro FOV do quadro: câmera montada, matriz e recorte ainda por fazer. Aqui a lente vale de verdade. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void fov(ViewportEvent.ComputeFov event) {
        if (!pending) return;
        pending = false;
        fovDeg = Mth.clamp(event.getFOV(), 30, 120);
        float partial = (float) event.getPartialTick();
        place(event.getCamera(), partial);
        Aim.compute(Minecraft.getInstance(), event.getCamera(), partial);
    }

    private static void place(Camera cam, float partial) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.nanoTime();
        float dt = lastNanos == 0 ? 0 : Math.min(0.1f, (now - lastNanos) / 1e9f);
        lastNanos = now;
        float target = Controls.rightShoulder() ? 1 : -1;
        if (!sideInit) { side = target; sideInit = true; }
        side = side < target ? Math.min(target, side + dt * 2 / SWAP_SECONDS) : Math.max(target, side - dt * 2 / SWAP_SECONDS);
        active = allowed(mc);
        if (!active) {
            curLat = curBack = -1;
            far = lift = chase = 0;
            boss = null;
            aloft = duo = coda = 0;
            heightAt = Double.NaN;
            debugState(mc, reason(mc), 0, 0);
            return;
        }
        double scale = Math.max(0.5, Math.min(2, mc.player.getScale()));
        Vec3 pivot = mc.player.getEyePosition(partial).add(0, LIFT * scale, 0);
        double wide = aloft(mc, partial, dt) + duel(mc, partial, dt);
        pivot = follow(mc, pivot, partial, dt);
        if (lift > 0.01) { Vec3 up = pivot.add(0, lift, 0); pivot = pivot.lerp(up, clip(mc, pivot, up)); }
        duo = Mth.clamp(duo + (Airborne.active() ? dt * 3 : -dt * 2.4f), 0, 1);
        float yaw = cam.getYRot(), pitch = cam.getXRot();
        Vec3 fwd = Vec3.directionFromRotation(pitch, yaw);
        Vec3 right = Vec3.directionFromRotation(0, yaw + 90);
        // Lado suavizado (smoothstep) para a passagem de 0,22 s não começar nem parar seco.
        float s = (side + 1) / 2;
        double eased = (s * s * (3 - 2 * s)) * 2 - 1;
        coda = Mth.clamp(coda + (codaOn(mc) && Cinema.comfort() >= 0.05f ? dt * 1.6f : -dt * 3.5f), 0, 1);
        double close = Math.max(smooth(coda), 0.8 * com.ohm.client.render.BreachMark.close(partial)); // 0.10.51: a ruptura e o embate aproximam a lente do mesmo jeito, por um instante
        if (close > 0) { Vec3 low = pivot.add(0, -0.45 * close, 0); pivot = pivot.lerp(low, clip(mc, pivot, low)); }
        double wantBack = (BACK + wide - 0.85 * close) * scale;
        double aspect = mc.getWindow().getHeight() == 0 ? 16 / 9.0 : mc.getWindow().getWidth() / (double) mc.getWindow().getHeight();
        double halfW = Math.tan(Math.toRadians(fovDeg) / 2) * aspect * wantBack; // meia largura do quadro na distância do jogador
        double lateral = Mth.clamp((0.5 - FRAME_X) * 2 * halfW, 0.45, 1.4);
        double wantLat = lateral * eased * (1 + 0.45 * smooth(duo) + 0.4 * close); // no ar a lente sai mais de lado: um corpo não cobre o outro
        // Reduz primeiro a lateral (cheia, metade, zero); só depois o recuo.
        double lat = 0, back = -1;
        for (double f : new double[] {1, 0.5, 0}) {
            double l = wantLat * f;
            Vec3 shoulder = pivot.add(right.scale(l));
            if (f > 0 && clip(mc, pivot, shoulder) < 1) continue;
            double b = clip(mc, shoulder, shoulder.subtract(fwd.scale(wantBack))) * wantBack;
            if (b > back) { lat = l; back = b; }
            if (b >= 0.85 * wantBack) break;
        }
        // Encolher é imediato; voltar é gradual (sem estalo nem oscilação de lado).
        boolean fresh = curBack < 0;
        double ret = dt * 3.0;
        if (fresh || Math.abs(lat) < Math.abs(curLat) || Math.signum(lat) != Math.signum(curLat)) curLat = lat;
        else curLat += Mth.clamp(lat - curLat, -ret, ret);
        curBack = fresh || back < curBack ? back : Math.min(back, curBack + dt * 4.0);
        Vec3 pos = pivot.add(right.scale(curLat)).subtract(fwd.scale(curBack));
        float[] turn = null;
        float sec = film(mc, partial), w = sec < 0 ? 0 : film(sec);
        if (w > 0.001f) {
            Vec3 lens = lens(mc, sec, partial, pivot, scale);
            Vec3 look = gaze(mc, sec, partial).subtract(lens);
            pos = pos.lerp(lens, w);
            float ty = (float) Math.toDegrees(Math.atan2(-look.x, look.z)), tp = (float) -Math.toDegrees(Math.atan2(look.y, look.horizontalDistance())), hit = sec - film.hit;
            if (hit > 0 && hit < 0.4f) tp += 1.4f * Mth.sin(Mth.PI * Mth.sqrt(hit / 0.4f)) * (1 - hit / 0.4f); // o chão responde uma vez, sem tremer
            turn = new float[] {Mth.rotLerp(w, yaw, ty), Mth.lerp(w, pitch, tp)};
        }
        else if (duo > 0.01f) { // os dois no quadro: olha para o meio do caminho entre eles, com a trava do Epic Fight ou sem ela
            var foe = com.ohm.client.render.Flinch.target();
            float k = smooth(duo) * (com.ohm.compat.EpicFightBridge.lockingOn() ? 0.65f : 0.4f) * (Cinema.comfort() < 0.05f ? 0.5f : 1);
            if (foe != null) {
                Vec3 look = foe.getPosition(partial).add(0, foe.getBbHeight() * 0.5, 0).lerp(mc.player.getPosition(partial).add(0, 1, 0), 0.4).subtract(pos);
                if (look.horizontalDistance() > 0.8) turn = new float[] {Mth.rotLerp(k, yaw, (float) Math.toDegrees(Math.atan2(-look.x, look.z))),
                        Mth.lerp(k, pitch, Mth.clamp((float) -Math.toDegrees(Math.atan2(look.y, look.horizontalDistance())), -60, 60))};
            }
        }
        else if (chase > 0.01f && boss != null && Cinema.comfort() >= 0.05f) { // o chefe rápido saiu do quadro num salto ou arrancada: a lente vai atrás dele até a metade; a mira segue do mouse
            Vec3 look = boss.getPosition(partial).add(0, tall(boss) * 0.45, 0).subtract(pos);
            float off = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-look.x, look.z)) - yaw);
            if (Math.abs(off) < 100 && look.horizontalDistance() > 1.5) turn = new float[] {yaw + Mth.clamp(off * 0.5f, -16, 16) * smooth(chase), pitch};
        }
        if (w <= 0.001f) { // o impulso do contato entra por último, e a parede ainda manda
            Vec3 kick = com.ohm.client.render.Impact.kick(fwd, right);
            if (kick.lengthSqr() > 1e-8) pos = pos.lerp(pos.add(kick), clip(mc, pos, pos.add(kick)));
        }
        try {
            if (setPos == null) {
                setPos = Camera.class.getDeclaredMethod("setPosition", Vec3.class);
                setPos.setAccessible(true);
            }
            if (turn != null) {
                if (setTurn == null) { setTurn = Camera.class.getDeclaredMethod("setRotation", float.class, float.class); setTurn.setAccessible(true); }
                setTurn.invoke(cam, turn[0], turn[1]);
            }
            setPos.invoke(cam, pos);
            applied = cam.getPosition();
            asked = pivot.add(right.scale(wantLat)).subtract(fwd.scale(wantBack));
            placedFrame = frame;
        } catch (Throwable t) {
            broken = true;
            active = false;
            OhmMod.LOGGER.warn("[OHM] câmera de ombro desligada: {}", t.toString());
            return;
        }
        camPos = pos;
        debugState(mc, "ativo", wantLat, curLat);
    }

    // ------------------------------------------------------------------ luta de chefe (0.10.30)
    /** O chefe perto, quanto a lente já recuou e subiu por causa dele, e quanto ela o acompanha num deslocamento rápido. */
    private static net.minecraft.world.entity.LivingEntity boss;
    private static double far, lift;
    private static float chase;
    private static final double SEEN = 30, MOST = 7.5;

    private static double tall(net.minecraft.world.entity.LivingEntity e) { return e instanceof com.ohm.entity.Colosso c ? Math.max(c.figure()[1], e.getBbHeight()) : e.getBbHeight(); }

    /** Escolhido uma vez por tick: o chefe em luta mais próximo. */
    @SubscribeEvent
    public static void scout(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        net.minecraft.world.entity.LivingEntity best = null;
        double near = SEEN * SEEN;
        if (mc.level != null && mc.player != null && active) for (var e : mc.level.entitiesForRendering())
            if (e instanceof com.ohm.combat.Cue.Source src && src.veiled() && src.targetable() && e instanceof net.minecraft.world.entity.LivingEntity le && le.isAlive() && e.distanceToSqr(mc.player) < near) { near = e.distanceToSqr(mc.player); best = le; }
        if (best != null || mc.level == null) boss = best;
        else if (boss != null && (!boss.isAlive() || boss.isRemoved() || boss.level() != mc.level || boss.distanceToSqr(mc.player) > SEEN * SEEN * 1.3)) boss = null;
    }

    /**
     * Recuo a mais numa luta de chefe: o bastante para o corpo inteiro caber na altura do quadro, contando com a distância que já existe entre os dois. Golpe em preparo
     * ou em curso abre mais um pouco. Vai devagar para não puxar o olho, e a parede continua mandando no recuo final.
     */
    private static double duel(Minecraft mc, float partial, float dt) {
        double want = 0, up = 0;
        boolean fast = false;
        if (boss != null) {
            double high = tall(boss), gap = Math.max(0, boss.getPosition(partial).subtract(mc.player.getPosition(partial)).horizontalDistance() - boss.getBbWidth() * 0.5);
            double need = high * 1.25 / (2 * Math.tan(Math.toRadians(fovDeg) / 2)); // de onde ele cabe inteiro
            var cue = ((com.ohm.combat.Cue.Source) boss).cue(com.ohm.combat.Lei.part(boss, partial));
            want = Mth.clamp(need - gap * 0.75 - BACK, 0, MOST) + 0.7 + (cue != null && cue.age() < cue.contact() + 4 ? 0.9 : 0);
            up = Mth.clamp((high - 2.5) * 0.14, 0, 1.3);
            double vx = boss.getX() - boss.xOld, vz = boss.getZ() - boss.zOld;
            fast = vx * vx + vz * vz > 0.36 * 0.36;
        }
        double k = 1 - Math.exp(-dt * (want > far ? 2.6 : 1.3));
        far += (want - far) * k;
        lift += (up - lift) * k;
        chase = Mth.clamp(chase + (fast ? dt * 4 : -dt * 1.6f), 0, 1);
        return far;
    }

    // ------------------------------------------------------------------ combate aéreo (0.10.15)
    /** Quanto a lente está aberta para o ar (0 a 1) e a altura que ela já alcançou. A mira continua de quem joga: só muda de onde se olha. */
    private static float aloft, duo;
    /** 0.10.20: o desfecho aproxima e baixa a lente, sem tirar a mira de ninguém: a direção do olhar continua do mouse. */
    private static float coda;
    private static boolean codaOn(Minecraft mc) {
        com.ohm.compat.EpicFightPose.Playing g = SampleInput.on() ? com.ohm.compat.EpicFightPose.playing(mc.player) : null;
        return g != null && g.to() < 1.5f && g.clip().endsWith(com.ohm.combat.Sample.MARK + "desfecho");
    }
    /** Quanto a lente está no desfecho, de 0 a 1. */
    public static float coda() { return active ? smooth(coda) : 0; }
    private static double heightAt = Double.NaN;

    /** Recuo a mais: abre o bastante para caber o alvo, fecha um pouco no pouso (com conforto em 0, não fecha). */
    private static double aloft(Minecraft mc, float partial, float dt) {
        com.ohm.compat.EpicFightPose.Playing g = SampleInput.on() ? com.ohm.compat.EpicFightPose.playing(mc.player) : null;
        String c = g == null ? "" : g.clip(), step = c.contains(com.ohm.combat.Sample.MARK) ? c.substring(c.lastIndexOf('_') + 1) : "";
        boolean up = switch (step) { case "lanca", "shunpo", "ar1", "ar2", "ar3", "ar4", "ar5", "giro", "final", "mergulho" -> true; default -> false; } || Airborne.active() || aloft > 0.05f && !mc.player.onGround();
        aloft = Mth.clamp(aloft + (up ? dt * 3.2f : -dt * 1.8f), 0, 1);
        if (aloft <= 0) return 0;
        var foe = com.ohm.client.render.Flinch.target();
        double gap = foe == null ? 0 : Math.min(5, foe.getPosition(partial).distanceTo(mc.player.getPosition(partial)));
        float t = step.equals("pouso") ? Mth.lerp(partial, g.from(), g.to()) : -1, near = t < 0 || Cinema.comfort() < 0.05f ? 0 : smooth(t / 0.10f) * (1 - smooth((t - 0.18f) / 0.35f));
        return smooth(aloft) * (1.3 + 0.35 * gap) - 0.9 * near;
    }

    /** No ar a lente segue a altura com um atraso curto e olha um pouco para o lado do alvo na vertical; nunca atravessa teto ou chão. */
    private static Vec3 follow(Minecraft mc, Vec3 pivot, float partial, float dt) {
        if (aloft <= 0 || Double.isNaN(heightAt)) { heightAt = pivot.y; return pivot; }
        heightAt = pivot.y + Mth.clamp((heightAt - pivot.y) * Math.exp(-dt * 7), -1.4, 1.4);
        var foe = com.ohm.client.render.Flinch.target();
        double lean = foe == null ? 0 : Mth.clamp((foe.getPosition(partial).y + foe.getBbHeight() * 0.5 - pivot.y) * 0.3, -0.7, 0.9);
        Vec3 to = pivot.add(0, (heightAt - pivot.y + lean) * smooth(aloft), 0);
        return pivot.lerp(to, clip(mc, pivot, to));
    }

    // ------------------------------------------------------------------ câmeras das supremas (0.10.11; 0.10.14 uma por gesto)
    /**
     * Uma suprema filmada: nome do gesto, segundo em que o efeito chega, quando a lente começa a passar do primeiro plano para o segundo
     * (e em quanto tempo) e quando ela devolve a mira. {@code face}: o primeiro plano olha o rosto de quem usa, não o céu.
     */
    private record Film(String clip, float hit, float cut, float pass, float out, boolean face) {}
    private static final Film[] FILMS = {new Film("amostra_firmamento", 2.2f, 1.5f, 0.5f, 2.3f, false), new Film("aethr4_firmamento", 2.2f, 1.5f, 0.5f, 2.3f, false),
            new Film("nhar4_primordial", 1.5f, 1.5f, 0.45f, 2.05f, true)};
    private static Film film;
    private static boolean filming;
    private static float filmYaw;

    /** Segundo do gesto da suprema de quem joga aqui, ou −1. Só quem a usa vê a cena; os outros não perdem a câmera. */
    private static float film(Minecraft mc, float partial) {
        com.ohm.compat.EpicFightPose.Playing g = SampleInput.mode() ? com.ohm.compat.EpicFightPose.playing(mc.player) : null;
        Film was = film;
        film = null;
        if (g != null) for (Film f : FILMS) if (f.clip.equals(g.clip())) film = f;
        if (film == null) { filming = false; return -1; }
        if (film != was) filming = false;
        if (!filming) { filming = true; filmYaw = mc.player.getYRot(); } // o mouse não gira a cena
        return Mth.lerp(partial, g.from(), g.to());
    }

    /** Quanto a cena manda na lente: entra depois que a mira já foi lida, sai antes de o corpo ficar livre. config/ohm-conforto.txt em 0 desliga. */
    private static float film(float t) { return smooth((t - 0.22f) / 0.4f) * (1 - smooth((t - film.out) / 0.25f)) * (Cinema.comfort() < 0.05f ? 0 : 1); }
    private static float smooth(float x) { x = Mth.clamp(x, 0, 1); return x * x * (3 - 2 * x); }
    /** Passagem do primeiro plano (baixo, olhando o céu abrir) para o segundo (alto e largo, vendo a queda). */
    private static float turn(float t) { return smooth((t - film.cut) / film.pass); }

    private static Vec3 lens(Minecraft mc, float t, float partial, Vec3 pivot, double scale) {
        Vec3 f = Vec3.directionFromRotation(0, filmYaw), r = Vec3.directionFromRotation(0, filmYaw + 90).scale(side < 0 ? -1 : 1);
        Vec3 low = film.face ? r.scale(1.5 - 0.5 * t).add(f.scale(3.6 - 0.5 * t)).add(0, -0.9 + 0.3 * t, 0) : r.scale(2.2).subtract(f.scale(3 + 0.35 * t)).add(0, -1.1, 0), high = r.scale(2.6).subtract(f.scale(5)).add(0, 1.7, 0);
        Vec3 to = low.lerp(high, turn(t)).scale(scale);
        return pivot.add(to.scale(clip(mc, pivot, pivot.add(to)) * 0.97));
    }

    private static Vec3 gaze(Minecraft mc, float t, float partial) {
        Vec3 at = mc.player.getPosition(partial), f = Vec3.directionFromRotation(0, filmYaw);
        if (film.face) return at.add(0, 1.5, 0).lerp(at.add(f.scale(5)).add(0, 1, 0), turn(t));
        return at.add(f.scale(5)).add(0, 5.5, 0).lerp(at.add(f.scale(7)).add(0, 1, 0), turn(t));
    }

    /** Confere a posição FINAL da lente: se algo ainda a mover depois de nós, o fato fica no log (até três vezes). */
    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;
        // Só compara se o OHM posicionou a lente neste mesmo quadro (antes comparava com o quadro anterior nas trocas).
        if (active && camPos != null && placedFrame == frame && samples < 3) {
            Vec3 real = event.getCamera().getPosition();
            if (real.distanceTo(camPos) > 0.05) {
                samples++;
                OhmMod.LOGGER.warn("[OHM] câmera de ombro, quadro {}: colisão encurtou {}; aplicada difere {}; final difere {} (EF TPS={}, alvo travado={}, visão={})",
                        frame, dist(asked, camPos), dist(applied, camPos), dist(real, camPos), com.ohm.compat.EpicFightBridge.tpsMode(),
                        com.ohm.compat.EpicFightBridge.lockingOn(), Minecraft.getInstance().options.getCameraType());
            }
        }
        frame++;
    }

    private static String dist(Vec3 a, Vec3 b) {
        return String.format("%.2f", a.distanceTo(b));
    }

    private static String reason(Minecraft mc) {
        if (broken) return "falha";
        if (!Controls.shoulderOn()) return "desligado";
        if (com.ohm.compat.Compat.shoulderSurfing()) return "shoulder_surfing";
        if (mc.player == null || !ClientState.inCampaign()) return "fora";
        if (mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK) return "perspectiva_" + mc.options.getCameraType();
        if (Cinema.scene() != Cinema.Scene.NONE) return "cena";
        if (mc.screen != null) return "tela";
        return "conversa";
    }

    private static void debugState(Minecraft mc, String why, double want, double eff) {
        if (!Boolean.getBoolean("ohm.debug")) return;
        String st = why + "|" + (Controls.rightShoulder() ? "dir" : "esq") + "|" + String.format("%.1f|%.1f", want, eff)
                + "|tps=" + com.ohm.compat.EpicFightBridge.tpsMode() + "|alvo=" + com.ohm.compat.EpicFightBridge.lockingOn();
        if (st.equals(lastState)) return;
        lastState = st;
        OhmMod.LOGGER.info("[OHM] ombro: {}", st);
    }
}
