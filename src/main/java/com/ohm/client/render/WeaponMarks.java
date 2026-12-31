package com.ohm.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.ohm.OhmMod;
import com.ohm.combat.Arms;
import com.ohm.client.vfx.Vfx;
import com.ohm.combat.WeaponFx;
import com.ohm.compat.EpicFightPose;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 0.10.4 (doc 026, Arsenal): fita dos golpes físicos e formas das técnicas, em malha. A fita sai da pose que o Epic Fight vai
 * desenhar ({@link EpicFightPose}), só dentro da janela de contato do golpe (assets/ohm/trilhas.json, escrito por
 * tools/anim/golpes.py): onde não há fita, a arma não fere. As formas ({@link WeaponShapes}) vêm do servidor.
 * Substitui o rastro do Epic Fight nos golpes do OHM; os dois juntos seriam dois desenhos do mesmo corte.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class WeaponMarks {
    /** Pontos por tick; longe, metade. */
    private static final int STEPS = 4, LIMIT = 120;
    private static final double NEAR = 20, FAR = 40;

    record Sample(Vec3 root, Vec3 tip, float at, float k, int win) {}
    record Window(float a, float b, boolean left) {}

    /** O que se sabe do golpe em curso de um jogador, e os pontos que a arma já percorreu. */
    static final class Track {
        String clip = "";
        float seen;
        int cut, act, way, extra, aethr, until, last;
        WeaponLook look;
        boolean plain, fresh;
        /** Cortes cuja fita já é do Photon, e em que geração ({@link Vfx#age}): enquanto ela valer, a malha antiga não os desenha. */
        final Map<Integer, Integer> glow = new HashMap<>();
        final java.util.Set<Integer> asked = new java.util.HashSet<>();
        final List<Sample> right = new ArrayList<>(), left = new ArrayList<>();
    }

    static final class Fx {
        final int kind, id, way, born;
        final WeaponLook look;
        final float[] v;
        int life, used;
        /** Geração em que uma cena do Photon tomou o lugar da malha; se tudo for desfeito, a malha volta. */
        int taken = -1;
        Fx(int kind, int id, WeaponLook look, int way, float[] v, int now) { this.kind = kind; this.id = id; this.look = look; this.way = way; this.v = v; born = now; }
        Vec3 at(int i) { return new Vec3(v[i], v[i + 1], v[i + 2]); }
    }

    private static final Map<Integer, Track> tracks = new HashMap<>();
    private static final List<Fx> list = new ArrayList<>();
    private static Map<String, List<Window>> windows;
    private static int now;

    private WeaponMarks() {}

    /** Quantos números cada tipo pede, na ordem de {@link WeaponFx}. */
    private static final int[] SIZE = {5, 11, 8, 7, 4, 7, 7, 10, 5, 2, 9, 6, 7, 8, 6, 4, 6, 6, 2, 4, 6, 3, 5, 6, 3, 8, 7, 3, 0, 11, 12, 5, 8, 8, 5, 12, 8, 7, 11, 7, 8, 9, 9, 11, 14, 8, 14, 13, 3, 7, 10};

    /** Mensagem "arma" do servidor. */
    public static void receive(CompoundTag t) {
        int kind = t.getInt("k"), id = t.getInt("i"), a = t.getInt("a");
        int[] raw = t.getIntArray("v");
        if (kind == WeaponFx.END) { list.removeIf(f -> f.id == id); Vfx.end(id); return; }
        if (kind < 0 || kind > WeaponFx.LAST || raw.length < SIZE[kind]) return;
        float[] v = new float[raw.length];
        for (int i = 0; i < v.length; i++) v[i] = Float.intBitsToFloat(raw[i]);
        if (kind == WeaponFx.REACT) { react(v); return; }
        if (kind == WeaponFx.POWER) { Impact.power((int) v[0], (int) v[1], (int) v[2], new Vec3(v[3], v[4], v[5]), new Vec3(v[6], v[7], v[8])); return; }
        if (kind == WeaponFx.SHUNPO) Shunpo.start((int) v[0], (int) v[1], new Vec3(v[2], v[3], v[4]), new Vec3(v[5], v[6], v[7]), (int) v[8]);
        if (kind == WeaponFx.JAVELIN) JavelinView.receive(v);
        Arms.Profile arm = a < 0 || a >= Arms.ALL.size() ? null : Arms.ALL.get(a);
        if (kind == WeaponFx.CLASH) Clashes.receive(v, arm);
        if (kind == WeaponFx.HIT) meet(v, arm);
        if (kind == WeaponFx.BREACH) BreachMark.receive(v);
        if (kind == WeaponFx.SWING) {
            Track k = tracks.computeIfAbsent((int) v[0], x -> new Track());
            k.act = (int) v[1];
            k.way = (int) v[2];
            k.extra = (int) v[3];
            k.aethr = (int) v[4];
            k.until = now + 40;
            return;
        }
        if (kind == WeaponFx.BLOCK) for (Fx f : list) if (f.id == id && f.kind == WeaponFx.DOME) { f.used++; break; }
        if (id < 0) list.removeIf(f -> f.id == id && f.kind == kind); // um por dono: o novo substitui
        if (list.size() >= LIMIT) list.remove(0);
        Fx f = new Fx(kind, id, WeaponLook.of(arm), t.getInt("w"), v, now);
        if (kind == WeaponFx.SIP) { f.life = Flask.life(f); list.add(f); return; } // não é golpe: nem peso, nem cena
        if (kind == WeaponFx.SLIP) { // não é golpe: a silhueta fica, e a cena é só o aro
            Shunpo.slip((int) v[0]);
            Vfx.mark(new Vfx.Mark(kind, id, "", f.look.kind().name(), false, f.look.core(), f.look.edge(), f.look.dust(), 0, -1, v));
            return;
        }
        f.life = WeaponShapes.life(f);
        if (kind == WeaponFx.TRAIL && v[0] == 3 && v[1] == 18 && v[2] >= 30) list.removeIf(o -> o.kind == kind && o.v[0] == 3 && o.v[1] == 18 && o.v[2] >= 10 && o.v[2] < 30 && o.at(4).distanceToSqr(f.at(4)) < 0.01); // a casca que cai deixa de esperar
        Weight.felt(f); // antes da cena: ela sabe se este contato já tem quadro de impacto
        if (Vfx.mark(new Vfx.Mark(kind, id, arm == null ? "" : arm.id(), f.look.kind().name(), f.look.great(), f.look.core(), f.look.edge(), f.look.dust(), f.way, PowerShapes.of(f), v))) f.taken = Vfx.age();
        if (f.life > 0) list.add(f);
    }

    /** Onde a parte que fere está, presa à mão: o fio de dentro da lua, a cabeça e a boca do martelo. Quem não está aqui usa a lâmina reta. */
    private static final Vec3[] MOON = {held(-0.24, 1.18), held(-0.59, 1.35), held(-0.98, 1.31), held(-1.29, 1.09), held(-1.46, 0.74)},
            HEAD = {held(-0.42, 1.37), held(-0.42, 1.62), held(-0.42, 1.12), held(0, 1.37), held(0.30, 1.37)};
    private static Vec3 held(double y, double far) { return new Vec3(0, y, -far); }

    /**
     * 0.10.19: o servidor diz quem acertou quem; o lugar do contato sai da arma desenhada. Procura, neste tick e no anterior, o ponto da lâmina mais perto do corpo
     * atingido e põe o contato ali, na superfície dele. Sem leitura da pose, ou com a arma longe, vale o ponto que veio do servidor.
     */
    private static void meet(float[] v, Arms.Profile arm) {
        var level = Minecraft.getInstance().level;
        if (level == null || !(level.getEntity((int) v[7]) instanceof AbstractClientPlayer p) || !(level.getEntity((int) v[8]) instanceof net.minecraft.world.entity.LivingEntity e)) return;
        Vec3 best = touch(p, arm, e);
        if (best == null) return;
        v[0] = (float) best.x; v[1] = (float) best.y; v[2] = (float) best.z;
        Vec3 run = run((int) v[7]);
        if (arm != Arms.BATIDA_COLOSSAL && arm != Arms.MALHO || run.lengthSqr() < 1e-3) return;
        Vec3 d = new Vec3(v[3], v[4], v[5]).add(run.normalize().scale(1.2)); // o peso empurra para onde a cabeça corria
        if (d.lengthSqr() < 0.05) return;
        d = d.normalize();
        v[3] = (float) d.x; v[4] = (float) d.y; v[5] = (float) d.z;
    }

    /** 0.10.20: o corpo cede para onde a arma o levou neste golpe, e não só para o lado que o nome dele promete. Lançar e derrubar continuam na vertical. */
    private static void react(float[] v) {
        Vec3 way = new Vec3(v[1], v[2], v[3]);
        float high = 0;
        var level = Minecraft.getInstance().level;
        if (level != null && ((int) v[6] & 12) == 0 && level.getEntity((int) v[7]) instanceof AbstractClientPlayer p && level.getEntity((int) v[0]) instanceof net.minecraft.world.entity.LivingEntity e) {
            Vec3 run = run(p.getId()), on = touch(p, Arms.of(p.getMainHandItem()), e);
            if (run.lengthSqr() > 0.01) way = way.scale(0.4).add(run.normalize().scale(0.6));
            Vec3 out = new Vec3(e.getX() - p.getX(), 0, e.getZ() - p.getZ());
            if (out.lengthSqr() > 1e-4) way = way.add(out.normalize().scale(0.25)); // e sempre um pouco para longe de quem bate
            way = way.lengthSqr() < 1e-4 ? new Vec3(v[1], v[2], v[3]) : way.normalize();
            if (on != null) high = Mth.clamp((float) ((on.y - e.getY()) / Math.max(0.3, e.getBbHeight())) * 2 - 1, -1, 1);
        }
        Flinch.hit((int) v[0], way, v[4], (int) v[5]);
        Joints.hit((int) v[0], way, v[4], (int) v[5], (int) v[6], high);
    }

    /** Que mãos batem agora: a janela aberta diz. No par, as duas podem estar no corte. */
    private static boolean[] hands(AbstractClientPlayer p) {
        EpicFightPose.Playing g = EpicFightPose.playing(p);
        boolean right = false, left = false;
        if (g != null) for (Window w : windows(g.clip())) if (g.to() >= w.a - 0.05f && g.from() <= w.b + 0.15f) { if (w.left) left = true; else right = true; }
        return right || left ? (right && left ? new boolean[] {false, true} : new boolean[] {left}) : new boolean[] {false};
    }

    /** Onde a arma encontra este corpo agora, no espaço, ou null se ela não passa por perto. */
    static Vec3 touch(AbstractClientPlayer p, Arms.Profile arm, net.minecraft.world.entity.LivingEntity e) {
        if (arm == null || arm.family() == com.ohm.progress.Family.ARCO) return null;
        WeaponLook l = WeaponLook.of(arm);
        double r = l.root(), t = l.tip();
        Vec3[] edge = arm == Arms.LUA_COLOSSAL || arm == Arms.FOICE_ALTA ? MOON : arm == Arms.BATIDA_COLOSSAL || arm == Arms.MALHO ? HEAD : new Vec3[] {held(0, t), held(0, r + (t - r) * 0.66), held(0, r + (t - r) * 0.33), held(0, r)};
        net.minecraft.world.phys.AABB box = e.getBoundingBox().inflate(0.04);
        Vec3 best = null;
        double near = 1.1 * 1.1;
        for (boolean hand : hands(p)) for (float pt : new float[] {1, 0.5f, 0}) {
            Vec3[] at = EpicFightPose.points(p, hand, pt, edge);
            if (at == null) return best;
            for (Vec3 q : at) {
                Vec3 on = new Vec3(Mth.clamp(q.x, box.minX, box.maxX), Mth.clamp(q.y, box.minY, box.maxY), Mth.clamp(q.z, box.minZ, box.maxZ));
                double d = on.distanceToSqr(q);
                if (d == 0) { // a arma já entrou: o contato fica na face por onde ela veio
                    Vec3 from = p.getEyePosition().add(0, -0.35, 0);
                    on = box.clip(from, q).orElse(q);
                }
                if (d < near - 1e-4) { near = d; best = on; }
            }
            if (best != null && near == 0) break;
        }
        return best;
    }

    /** Tensão da corda de quem está puxando agora (0 a 1). O preparo da Fenda sem corda puxada não conta. */
    public static float tension(int id) {
        for (Fx f : list) if (f.kind == WeaponFx.DRAW && (int) f.v[0] == id) return f.v[1];
        return 0;
    }

    /** Alguma coisa do servidor sobre este jogador ainda vale (a HUD lê a fase do Aethr por aqui). */
    static boolean has(int kind, int id) { for (Fx f : list) if (f.kind == kind && f.id == id) return true; return false; }

    private static final int CROWD = 36;
    /** Contato, corte e resposta: bonitos de perto, dispensáveis a mais de 18 blocos. Formas, regras e áreas dizem algo e ficam. */
    private static boolean fancy(Fx f) {
        return switch (f.kind) { case WeaponFx.HIT, WeaponFx.PRESS, WeaponFx.CROSS, WeaponFx.STEP, WeaponFx.NODE, WeaponFx.LINK, WeaponFx.THREAD, WeaponFx.REPLY -> true; default -> false; };
    }
    private static boolean near(Fx f, Vec3 cam) {
        int i = f.kind == WeaponFx.STEP || f.kind == WeaponFx.THREAD ? 1 : 0;
        return f.v.length < i + 3 || f.at(i).distanceToSqr(cam) < 18 * 18;
    }

    /** Tudo o que o servidor mandou e ainda vale, e há quantos ticks. */
    static List<Fx> alive() { return list; }
    static float age(Fx f, float pt) { return now - f.born + pt; }

    /** Que batida é esta: um número por golpe e por janela dele. */
    static int beat(int who, EpicFightPose.Playing g) {
        Track k = tracks.get(who);
        int w = 0, i = 0;
        for (Window win : windows(g.clip())) { if (g.to() >= win.a) w = i; i++; }
        return k == null ? g.clip().hashCode() : k.cut + w;
    }

    /** Segundos de golpe que já passaram do fim da última janela aberta. */
    static float late(EpicFightPose.Playing g) {
        float late = Float.MAX_VALUE;
        for (Window win : windows(g.clip())) if (g.to() >= win.a - 0.1f) late = Math.max(0, g.to() - win.b);
        return late;
    }

    /** Segundo do clipe em que a última janela de contato fecha; 0 sem janela. */
    public static float closes(String clip) { float b = 0; for (Window w : windows(clip)) b = Math.max(b, w.b); return b; }

    /** Para onde a ponta corria há pouco. */
    static Vec3 run(int who) {
        Track k = tracks.get(who);
        List<Sample> p = k == null ? List.of() : k.left.isEmpty() || !k.right.isEmpty() && k.right.getLast().at >= k.left.getLast().at ? k.right : k.left; // no par, a mão que bateu por último
        return p.size() < 2 ? Vec3.ZERO : p.getLast().tip.subtract(p.get(Math.max(0, p.size() - 4)).tip);
    }

    private static List<Window> windows(String clip) {
        if (windows == null) {
            windows = new HashMap<>();
            var r = Minecraft.getInstance().getResourceManager().getResource(OhmMod.id("trilhas.json"));
            if (r.isPresent()) try (var in = r.get().openAsReader()) {
                for (Map.Entry<String, JsonElement> e : JsonParser.parseReader(in).getAsJsonObject().entrySet()) {
                    List<Window> l = new ArrayList<>();
                    for (JsonElement w : e.getValue().getAsJsonArray()) {
                        JsonArray j = w.getAsJsonArray();
                        String hands = j.get(2).getAsString();
                        for (int i = 0; i < hands.length(); i++) l.add(new Window(j.get(0).getAsFloat(), j.get(1).getAsFloat(), hands.charAt(i) == 'L'));
                    }
                    windows.put(e.getKey(), l);
                }
            } catch (Exception e) { OhmMod.LOGGER.warn("[OHM] trilhas.json ilegível: {}", e.toString()); }
        }
        return windows.getOrDefault(clip, List.of());
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) { list.clear(); tracks.clear(); holding.clear(); JavelinView.clear(); return; }
        if (mc.isPaused()) return;
        now++;
        list.removeIf(f -> now - f.born > f.life);
        Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
        for (AbstractClientPlayer p : mc.level.players()) {
            double far = p.position().distanceTo(eye);
            Arms.Profile arm = Arms.of(p.getMainHandItem());
            if (arm == null && tracks.containsKey(p.getId())) Vfx.drop(p.getId());
            if (far > FAR || p.isSpectator() || !p.isAlive() || arm == null) { holding.remove(p.getId()); continue; }
            EpicFightPose.Playing g = EpicFightPose.playing(p);
            if (g != null) sample(p, arm, g, far);
            hold(p, arm, g, far);
        }
        tracks.values().removeIf(k -> {
            float edge = now - (k.look == null ? 0 : k.look.life() * 1.6f);
            k.right.removeIf(s -> s.at < edge);
            k.left.removeIf(s -> s.at < edge);
            return now > k.until && k.right.isEmpty() && k.left.isEmpty();
        });
    }

    /** Quem está segurando um golpe do estilo novo, e desde quando. */
    private static final Map<Integer, Integer> holding = new HashMap<>();

    /** A carga lê o corpo: começa com o clipe dela, enche no mesmo tempo do servidor e solta quando o corpo solta. */
    private static void hold(AbstractClientPlayer p, Arms.Profile arm, EpicFightPose.Playing g, double far) {
        int id = p.getId();
        Integer since = holding.get(id);
        boolean on = g != null && g.clip().endsWith(com.ohm.combat.Sample.HOLD);
        if (!on && since == null) return;
        WeaponLook l = WeaponLook.of(arm);
        String clip = g == null ? "" : g.clip();
        Vfx.Cut c = new Vfx.Cut(id, 0, false, clip, l.kind().name(), l.great(), l.core(), l.edge(), l.dust(), 0, 0, 0, 0, l.life());
        int rank = com.ohm.combat.Sample.rank(clip);
        boolean pair = arm != null && (arm.family() == com.ohm.progress.Family.ADAGA || arm.family() == com.ohm.progress.Family.MANOPLA);
        java.util.function.BooleanSupplier held = () -> holding.containsKey(id);
        if (on && since == null) { holding.put(id, now); if (far <= NEAR) Vfx.charge(0, p, pair, c, rank, com.ohm.combat.Sample.FULL, l.root(), l.tip(), held); }
        else if (on && now - since == com.ohm.combat.Sample.FULL) Vfx.charge(1, p, pair, c, rank, 1, l.root(), l.tip(), held);
        else if (!on) {
            holding.remove(id);
            if (clip.endsWith("_carregado") || clip.endsWith("_novo_ruptura")) Vfx.charge(2, p, pair, c, rank, Math.min(1, (now - since) / (float) com.ohm.combat.Sample.FULL), l.root(), l.tip(), () -> true);
        }
    }

    private static void sample(AbstractClientPlayer p, Arms.Profile arm, EpicFightPose.Playing g, double far) {
        List<Window> ws = windows(g.clip());
        if (ws.isEmpty()) return;
        Track k = tracks.computeIfAbsent(p.getId(), x -> new Track());
        if (!g.clip().equals(k.clip) || g.to() < k.seen) { k.cut += 8; k.fresh = true; if (k.asked.size() > 24) { k.asked.clear(); k.glow.clear(); } } // golpe novo: a fita dele não se liga à do anterior
        k.clip = g.clip();
        k.seen = g.to();
        k.last = now;
        WeaponLook look = WeaponLook.of(arm);
        if (k.look != null && !k.look.equals(look)) { Vfx.drop(p.getId()); k.right.clear(); k.left.clear(); } // trocou de arma: o rastro da outra acaba aqui
        k.look = look;
        k.plain = far > NEAR;
        if (now > k.until) { k.act = k.extra = k.aethr = k.way = 0; }
        if (g.to() - g.from() > 0.5f || g.to() == g.from()) return;
        if (k.fresh) { // o preparo do corpo: a cena dura até a primeira janela e some se o golpe for trocado ou cancelado
            k.fresh = false;
            int cut = k.cut;
            float first = Float.MAX_VALUE;
            for (Window win : ws) first = Math.min(first, win.a);
            Vfx.windup(cut(p, k, 0, false, 0), Math.max(0, (first - g.to()) / (g.to() - g.from())), () -> k.cut == cut && now - k.last <= 2);
        }
        for (int w = 0; w < ws.size(); w++) {
            Window win = ws.get(w);
            float step = g.to() - g.from(), wait = (win.a - g.to()) / step;
            if (wait <= 2 && g.to() < win.b && k.asked.add(k.cut + w) // a cena é pedida antes, para já estar no mundo quando a lâmina chegar
                    && Vfx.cut(cut(p, k, w, win.left, (win.b - g.to()) / step))) k.glow.put(k.cut + w, Vfx.age());
            if (g.to() < win.a || g.from() > win.b) continue;
            int n = k.plain ? STEPS / 2 : k.look.great() ? STEPS * 2 : STEPS; // rastro curto de arma comprida: mais pontos por tick
            for (int i = 1; i <= n; i++) {
                float pt = i / (float) n, e = Mth.lerp(pt, g.from(), g.to());
                if (e < win.a || e > win.b) continue;
                Vec3[] b = EpicFightPose.blade(p, win.left, pt, k.look.root(), k.look.tip());
                if (b == null) return;
                Vfx.sample(p.getId(), k.cut + w, win.left, b[0], b[1], Vfx.now() + pt - 1);
                (win.left ? k.left : k.right).add(new Sample(b[0], b[1], now + pt - 1, (e - win.a) / Math.max(0.01f, win.b - win.a), k.cut + w));
            }
        }
    }

    private static Vfx.Cut cut(AbstractClientPlayer p, Track k, int w, boolean left, float shuts) {
        return new Vfx.Cut(p.getId(), k.cut + w, left, k.clip, k.look.kind().name(), k.look.great(), k.look.core(), k.look.edge(), k.look.dust(), k.act, k.way, k.aethr, shuts, k.look.life());
    }

    /** O que diz lugar, prazo ou proteção: fica em todos os modos de comparação da Arena. */
    private static boolean rule(Fx f) {
        return switch (f.kind) {
            case WeaponFx.CIRCLE, WeaponFx.GUARD, WeaponFx.BAND, WeaponFx.DOME, WeaponFx.BLOCK, WeaponFx.ARC, WeaponFx.RAY, WeaponFx.ANCHOR, WeaponFx.DRAW, WeaponFx.FLY, WeaponFx.FRONT, WeaponFx.SOURCE -> true;
            default -> false;
        };
    }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { list.clear(); tracks.clear(); holding.clear(); windows = null; JavelinView.clear(); }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || list.isEmpty() && tracks.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        RenderType type = RenderType.debugQuads();
        Telegraph.Pen pen = new Telegraph.Pen(buf.getBuffer(type), pose.last().pose(), cam);
        float t = now + pt - 1;
        boolean old = Vfx.old(); // só na Arena, comparando: sem os enfeites antigos, o que faltar aparece como falta
        if (old) for (Track k : tracks.values()) if (k.look != null) {
            ribbon(pen, k, k.right, t, false);
            ribbon(pen, k, k.left, t, true);
        }
        boolean crowd = list.size() > CROWD; // muita gente lutando: primeiro caem os enfeites de longe; os sinais dos inimigos não passam por aqui
        for (Fx f : list) {
            float age = now - f.born + pt;
            if (f.taken == Vfx.age()) { if (old && f.kind == WeaponFx.FORM) ArmSeals.form(pen, f, age); } // o selo da arma soma-se à cena
            else if ((old || rule(f)) && (!crowd || !fancy(f) || near(f, cam))) WeaponShapes.draw(pen, f, age, pt);
        }
        buf.endBatch(type);
        NharBody.world(list, pose, buf, pt); // peças inteiras, por cima das fitas
        pose.popPose();
    }

    // ------------------------------------------------------------------ fita
    private static Vec3 on(Sample s, double f) { return s.root.lerp(s.tip, f); }

    /** Faixa entre duas frações da arma, de um ponto do caminho ao outro. */
    private static void strip(Telegraph.Pen pen, Sample a, Sample b, double lo, double hi, int rgb, float alpha) { pen.quad(on(a, lo), on(a, hi), on(b, hi), on(b, lo), rgb, alpha); }

    /**
     * O véu nasce na lâmina inteira e recolhe para o fio enquanto some. O que distingue as armas é o que fica no fio
     * ({@link WeaponLook.Kind}). G abre a fita e dura mais; F usa só a ponta e some antes. Ramo 1 ganha uma segunda borda por
     * fora (o golpe vai além); ramo 2, uma linha firme por dentro (o golpe segura).
     */
    private static void ribbon(Telegraph.Pen pen, Track k, List<Sample> path, float t, boolean left) {
        if (path.size() < 2) return;
        WeaponLook l = k.look;
        boolean art = k.act == 1 || k.act == 3, aid = k.act == 2, heavy = k.aethr == 3;
        float life = l.life() * (art ? 1.5f : aid ? 0.75f : heavy ? 1.35f : 1);
        for (int i = 1; i < path.size(); i++) {
            Sample a = path.get(i - 1), b = path.get(i);
            if (a.win != b.win || b.at - a.at > 1.2f || k.glow.getOrDefault(b.win, -1) == Vfx.age()) continue;
            float age = t - b.at;
            if (age < -0.25f || age > life) continue;
            float fade = SpellMarks.out(Math.max(0, age), life), old = Mth.clamp(age / life, 0, 1), dim = l.raw() ? 0.6f : 1;
            double lo = (aid ? 0.6 : 0.05) + 0.55 * old * (aid ? 0.5 : 1);
            strip(pen, a, b, lo, 0.96, l.dust(), fade * 0.20f * dim * (art ? 1.3f : 1));
            strip(pen, a, b, lo + (0.96 - lo) * 0.55, 0.96, l.core(), fade * 0.34f * dim);
            motif(pen, k, a, b, i, age, fade * dim, old, left);
            if (k.plain) continue;
            if (k.way == 1) strip(pen, a, b, 1.07, 1.10, l.edge(), fade * 0.55f * dim * a.k);
            if (k.way == 2) strip(pen, a, b, 0.34, 0.38, l.edge(), fade * 0.65f * dim);
            // Aethr: um vértice de marfim no meio do caminho
            if (k.aethr >= 4) power(pen, k.aethr, a, b, i, t, fade, old);
            else if (k.aethr > 0 && a.k < 0.5f && b.k >= 0.5f) WeaponShapes.diamond(pen, on(b, 0.9), 0.13 + 0.05 * old, t * 0.12, SpellMarks.out(Math.max(0, age), life));
        }
    }

    /** Orun aceso: brasa ao longo do fio. Nhar: três sulcos paralelos, mais fundos na forma de Predador. */
    private static void power(Telegraph.Pen pen, int what, Sample a, Sample b, int i, float t, float al, float old) {
        if (what == 4) {
            strip(pen, a, b, 0.55, 1.02, 0xC8573A, al * 0.45f);
            strip(pen, a, b, 0.90, 1.0, 0xFFE4C0, al * 0.9f);
            if (i % 3 == 0) pen.tube(b.tip, b.tip.add(0, 0.18 + 0.25 * old, 0), 0.05, 0.004, 0xC8573A, al, 0);
        } else for (int f = 0; f < 3; f++) { double r = 0.62 + 0.2 * f, w = what == 6 ? 0.075 : 0.04; strip(pen, a, b, r, r + w, 0xEDE1C8, al * 0.95f); strip(pen, a, b, r - w, r, 0x8E4A44, al * 0.6f); }
    }

    private static void motif(Telegraph.Pen pen, Track k, Sample a, Sample b, int i, float age, float al, float old, boolean left) {
        WeaponLook l = k.look;
        Vec3 way = b.tip.subtract(a.tip);
        switch (l.kind()) {
            case FIO -> { // o fio fino, e três trechos da inscrição que as cargas preenchem
                strip(pen, a, b, 0.955, 1.0, l.edge(), al);
                int part = Math.min(2, (int) (a.k * 3));
                strip(pen, a, b, 0.80, 0.845, part < k.extra ? l.edge() : l.dust(), al * (part < k.extra ? 0.95f : 0.35f));
            }
            case FIBRA -> { // fibras da madeira, cada uma com as próprias falhas
                for (int f = 0; f < 4; f++) if ((i + f * 3) % 5 != 0) strip(pen, a, b, 0.42 + f * 0.17, 0.445 + f * 0.17, f == 3 ? l.edge() : l.core(), al * 0.9f);
            }
            case HASTE -> { // a fita atrasa e se torce em volta da haste
                Vec3 d = way.lengthSqr() < 1e-8 ? b.tip.subtract(b.root).normalize() : way.normalize(), s = SpellMarks.side(d), u = s.cross(d);
                for (int f = 0; f < 2; f++) {
                    double p0 = a.k * 11 + f * Math.PI, p1 = b.k * 11 + f * Math.PI, r = 0.05 + 0.16 * old;
                    pen.tube(a.tip.add(s.scale(Math.cos(p0) * r)).add(u.scale(Math.sin(p0) * r)), b.tip.add(s.scale(Math.cos(p1) * r)).add(u.scale(Math.sin(p1) * r)), 0.022, 0.022, f == 0 ? l.edge() : l.core(), al, 0);
                }
                if (a.k < 0.72f && b.k >= 0.72f) WeaponShapes.halo(pen, b.tip, s, u, 0.10 + 0.24 * old, 0.025, l.edge(), al, 14); // colar: só no terço útil
            }
            case PAR -> strip(pen, a, b, 0.86, 1.0, left ? l.dust() : l.edge(), al); // cada mão a sua cor
            case PEDRA -> { // pó pesado, sem fio: três veios e o badalo atrasado
                for (int f = 0; f < 3; f++) strip(pen, a, b, 0.62 + f * 0.13, 0.68 + f * 0.13, f == 1 ? l.edge() : l.dust(), al * 0.6f);
                if (!k.plain && i % 5 == 0) WeaponShapes.chip(pen, on(b, 0.9), 0.05, i, age, l.dust(), al);
                if (a.k < 0.6f && b.k >= 0.6f) {
                    Vec3 c = on(b, 0.82).add(way.scale(-1.5 * Math.cos(age * 0.9))).add(0, -0.12, 0);
                    pen.tube(on(b, 0.82), c, 0.012, 0.012, l.edge(), al, 0);
                    WeaponShapes.diamond(pen, c, 0.07, age, al);
                }
            }
            case VIDRO -> { // facetas que se alinham: placas alternadas e uma aresta a cada três
                strip(pen, a, b, 0.55, 0.96, i % 2 == 0 ? l.edge() : l.dust(), al * (i % 2 == 0 ? 0.42f : 0.22f));
                strip(pen, a, b, 0.965, 1.0, l.edge(), al);
                if (i % 3 == 0) pen.tube(on(b, 0.5), b.tip, 0.008, 0.02, l.edge(), al * 0.8f, 0);
            }
            case HORIZONTE -> { // dois fios, e o começo do arco marcado
                strip(pen, a, b, 0.95, 1.0, l.edge(), al);
                strip(pen, a, b, 0.84, 0.86, l.core(), al * 0.8f);
                if (a.k < 0.14f && b.k >= 0.14f || i == 1) pen.tube(on(b, 0.45), on(b, 1.08), 0.01, 0.035, l.edge(), al, 0);
            }
            case VIGIA -> { // dois traços paralelos, limpos
                strip(pen, a, b, 0.96, 1.0, l.edge(), al);
                strip(pen, a, b, 0.70, 0.73, l.dust(), al * 0.9f);
                if (i % 4 == 0) strip(pen, a, b, 0.73, 0.96, l.core(), al * 0.35f);
            }
            case LAJE -> { // borda larga e lascas que caem
                strip(pen, a, b, 0.88, 1.0, l.core(), al * 0.8f);
                if (!k.plain && i % 3 == 0) for (int c = 0; c < 2; c++) WeaponShapes.chip(pen, on(b, 0.7 + 0.3 * SpellMarks.rnd(i, c)).add(way.scale(age * 0.25)), 0.06, i * 3 + c, age, c == 0 ? l.edge() : l.dust(), al);
            }
            case COBRE -> { // borda de cobre e o anel livre, que gira atrás do corte
                strip(pen, a, b, 0.90, 1.0, l.edge(), al * 0.95f);
                strip(pen, a, b, 0.78, 0.90, l.dust(), al * 0.5f);
                if (b.k >= 0.95f && a.k < 0.95f || b.k >= 0.45f && a.k < 0.45f) {
                    Vec3 d = way.lengthSqr() < 1e-8 ? new Vec3(1, 0, 0) : way.normalize(), s = SpellMarks.side(d);
                    double r = age * 0.8;
                    WeaponShapes.halo(pen, on(b, 0.55), d.scale(Math.cos(r)).add(s.scale(Math.sin(r))), new Vec3(0, 1, 0), 0.13, 0.022, l.edge(), al, 12);
                }
            }
            case REBITE -> { // o punho deixa pontos quentes, um a um
                pen.tube(a.tip, b.tip, 0.05 * (1 - old), 0.07 * (1 - old), l.core(), al * 0.8f, 0);
                if (i % 3 == 0) WeaponShapes.diamond(pen, b.tip.add(0, 0.08, 0), 0.05, i, al);
            }
            case CRISTAL -> { // o ar em facetas, sem lâmina: quem fere é o feitiço
                strip(pen, a, b, 0.94, 1.0, l.edge(), al * 0.8f);
                if (i % 2 == 0) pen.tube(on(b, 0.7), b.tip.add(way.scale(0.6)), 0.006, 0.02, l.dust(), al * 0.8f, 0);
            }
            case PAPEL -> strip(pen, a, b, 0.5 + 0.1 * (i % 2), 0.62 + 0.1 * (i % 2), l.dust(), al * 0.7f); // tinta que falha
            case LATAO -> { if (i % 2 == 0) strip(pen, a, b, 0.35, 1.0, l.edge(), al * 0.55f); } // veneziana
            case ARCO -> strip(pen, a, b, 0.9, 1.0, l.edge(), al * 0.6f);
        }
    }
}
