package com.ohm.client.cinema;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * 0.6.7 (doc 014 §2): validação de planos da direção de câmera, compartilhada pela abertura, pela conversa da
 * carruagem e pelo exterior da queda. Substitui o antigo clearShot (uma linha só, últimos 3 blocos ignorados,
 * lado esquerdo sem validar, mistura por quadro).
 *
 * <ul>
 *   <li>Volume da lente: um cubo pequeno em volta da câmera não pode estar dentro de bloco.</li>
 *   <li>Cada ponto do sujeito (centro e extremos) precisa cair no quadro com 8% de margem, fora da faixa de legenda
 *       (22% de baixo), considerando a proporção real da janela e o campo de visão do plano.</li>
 *   <li>Linha da lente até cada ponto: blocos visuais (copas e galhos contam) e geometria móvel que o raycast de
 *       blocos não vê (caixa da carruagem, lanternas), passada como caixas.</li>
 *   <li>Pontos proibidos (lanterna que balança) ficam fora do quadro, com folga.</li>
 *   <li>Um plano é validado em vários instantes do trajeto (início, meio, fim e curvas) para cada variante (lado);
 *       a primeira que passa em todos fica escolhida até o fim do plano. O resultado é guardado e reaproveitado:
 *       nada é recalculado por quadro.</li>
 * </ul>
 */
public final class ShotGuard {
    /** Uma pose de câmera para um instante: posição, alvo do olhar, pontos que precisam aparecer, caixas móveis. */
    public record Pose(Vec3 cam, Vec3 look, Vec3[] subjects, AABB[] movers, Vec3[] keepOut) {}

    private static final Map<String, Integer> chosen = new HashMap<>();

    /** Instantes de {@code from} a {@code to} a cada {@code step} ticks (o fim sempre incluído): validação do intervalo inteiro. */
    public static float[] span(float from, float to, float step) {
        int n = Math.max(2, (int) Math.ceil((to - from) / step) + 1);
        float[] r = new float[n];
        for (int i = 0; i < n; i++) r[i] = Math.min(to, from + i * step);
        return r;
    }
    public static final double MARGIN = 0.08, SUBTITLE_BAND = 0.22;

    private ShotGuard() {}

    private static final java.util.Set<String> logged = new java.util.HashSet<>();

    /** Nova cena: as escolhas anteriores deixam de valer. */
    public static void reset() {
        chosen.clear();
        logged.clear();
    }

    /** 0.7.0 (doc 015 §5): motivo da contingência registrado uma vez por plano. */
    public static void logOnce(String shot, String reason) {
        if (logged.add(shot)) com.ohm.OhmMod.LOGGER.info("[OHM] plano {}: contingência ({})", shot, reason);
    }

    private static double aspect() {
        var win = Minecraft.getInstance().getWindow();
        return win == null || win.getHeight() == 0 ? 16 / 9.0 : win.getWidth() / (double) win.getHeight();
    }

    /** Coordenadas normalizadas (−1..1) do ponto no quadro, ou null se estiver atrás da lente. */
    public static double[] project(Vec3 cam, Vec3 look, Vec3 p, double fovDeg) {
        Vec3 f = look.subtract(cam).normalize();
        Vec3 r = f.cross(new Vec3(0, 1, 0));
        if (r.lengthSqr() < 1e-6) r = new Vec3(1, 0, 0);
        r = r.normalize();
        Vec3 u = r.cross(f);
        Vec3 d = p.subtract(cam);
        double z = d.dot(f);
        if (z < 0.1) return null;
        double t = Math.tan(Math.toRadians(fovDeg) / 2);
        return new double[] {d.dot(r) / z / (t * aspect()), d.dot(u) / z / t};
    }

    public static boolean inFrame(Vec3 cam, Vec3 look, Vec3 p, double fov, double margin, double bottom) {
        double[] n = project(cam, look, p, fov);
        if (n == null) return false;
        return Math.abs(n[0]) <= 1 - 2 * margin && n[1] <= 1 - 2 * margin && n[1] >= -1 + 2 * bottom;
    }

    /** Linha livre de blocos (a 0,6 do alvo um bloco ainda conta como "o próprio chão do alvo") e das caixas. */
    public static boolean lineClear(Minecraft mc, Vec3 from, Vec3 to, AABB[] movers) {
        if (mc.level == null) return true;
        HitResult h = mc.level.clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
        if (h.getType() != HitResult.Type.MISS && h.getLocation().distanceTo(to) > 0.6) return false;
        if (movers != null) for (AABB b : movers) {
            if (b == null || b.contains(to)) continue; // o alvo está na própria peça (lona da carruagem)
            if (b.contains(from) || b.clip(from, to).isPresent()) return false;
        }
        return true;
    }

    public static boolean lensClear(Minecraft mc, Vec3 cam) {
        if (mc.level == null) return true;
        AABB lens = new AABB(cam, cam).inflate(0.15);
        return !mc.level.getBlockCollisions(null, lens).iterator().hasNext();
    }

    /**
     * 0.7.1 (doc 016 P1·5): por que a pose falha, separado por tipo e sujeito: "lente", "quadro:N", "obstáculo:N@x,y,z",
     * "proibido". Null = válida. Usado só para o registro da contingência (uma vez por plano).
     */
    public static String diagnose(Minecraft mc, Pose p, double fov) {
        if (p == null) return "composição";
        if (!lensClear(mc, p.cam())) return "lente";
        for (int i = 0; i < p.subjects().length; i++) {
            Vec3 s = p.subjects()[i];
            if (!inFrame(p.cam(), p.look(), s, fov, MARGIN, SUBTITLE_BAND)) return "quadro:" + i;
            if (!lineClear(mc, p.cam(), s, p.movers())) {
                HitResult h = mc.level.clip(new ClipContext(p.cam(), s, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
                Vec3 at = h.getLocation();
                return "obstáculo:" + i + (h.getType() == HitResult.Type.MISS ? "@peça" : String.format("@%.0f,%.0f,%.0f", at.x, at.y, at.z));
            }
        }
        if (p.keepOut() != null) for (Vec3 k : p.keepOut()) {
            if (inFrame(p.cam(), p.look(), k, fov + 6, -0.04, -0.04)) return "proibido";
        }
        return null;
    }

    public static boolean valid(Minecraft mc, Pose p, double fov) {
        if (!lensClear(mc, p.cam())) return false;
        for (Vec3 s : p.subjects()) {
            if (!inFrame(p.cam(), p.look(), s, fov, MARGIN, SUBTITLE_BAND)) return false;
            if (!lineClear(mc, p.cam(), s, p.movers())) return false;
        }
        if (p.keepOut() != null) for (Vec3 k : p.keepOut()) {
            if (inFrame(p.cam(), p.look(), k, fov + 6, -0.04, -0.04)) return false; // folga para o balanço
        }
        return true;
    }

    /**
     * Escolhe uma vez a variante do plano {@code id}: a primeira cujas poses em todos os instantes {@code times}
     * passam na validação. 0.7.0 (doc 015 §5): sem nenhuma válida o resultado é negativo e quem chama NÃO usa a
     * variante reprovada: vai para um plano seguro também validado ({@link #allFailed}). Não muda até {@link #reset}.
     */
    public static int choose(Minecraft mc, String id, int variants, float[] times, double fov, Function<int[], Pose> pose) {
        Integer c = chosen.get(id);
        if (c != null) return c;
        int best = 0, bestScore = -1;
        for (int v = 0; v < variants; v++) {
            int score = 0;
            for (float t : times) {
                Pose p = pose.apply(new int[] {v, Float.floatToIntBits(t)});
                if (p != null && valid(mc, p, fov)) score++;
            }
            if (score == times.length) { best = v; bestScore = score; break; }
            if (score > bestScore) { best = v; bestScore = score; }
        }
        chosen.put(id, bestScore == times.length ? best : -1 - best);
        if (bestScore != times.length && logged.add("diag:" + id)) {
            // Registro da falha: para cada variante, o primeiro instante reprovado e o motivo (lente, quadro, obstáculo).
            StringBuilder sb = new StringBuilder();
            for (int v = 0; v < variants; v++) {
                for (float t : times) {
                    String why = diagnose(mc, pose.apply(new int[] {v, Float.floatToIntBits(t)}), fov);
                    if (why != null) { sb.append(" v").append(v).append("@").append((int) t).append("=").append(why); break; }
                }
            }
            com.ohm.OhmMod.LOGGER.info("[OHM] plano {} reprovado:{}", id, sb);
        }
        if (Boolean.getBoolean("ohm.debug")) com.ohm.OhmMod.LOGGER.info("[OHM] plano {}: variante {} ({}/{} instantes livres)", id, best, bestScore, times.length);
        return chosen.get(id);
    }

    /** O valor guardado por {@link #choose} indica que nenhuma variante passou em todos os instantes? */
    public static boolean allFailed(int choice) {
        return choice < 0;
    }

    /** Índice da variante, mesmo quando todas falharam (a melhor delas). */
    public static int variant(int choice) {
        return choice < 0 ? -1 - choice : choice;
    }

    /** Caixa alinhada aos eixos que cobre a carruagem real (com rodas, lona e lanternas), girada com a estrada. */
    public static AABB carriage(Vec3 w) {
        double minX = 1e9, minY = 1e9, minZ = 1e9, maxX = -1e9, maxY = -1e9, maxZ = -1e9;
        for (int i = 0; i < 8; i++) {
            Vec3 c = Cinema.cabLocal(w, (i & 1) == 0 ? -30 : 30, (i & 2) == 0 ? -20 : 60, (i & 4) == 0 ? -50 : 46);
            minX = Math.min(minX, c.x); minY = Math.min(minY, c.y); minZ = Math.min(minZ, c.z);
            maxX = Math.max(maxX, c.x); maxY = Math.max(maxY, c.y); maxZ = Math.max(maxZ, c.z);
        }
        return new AABB(minX, Math.max(minY, w.y), minZ, maxX, maxY, maxZ);
    }

    public static float time(int[] arg) {
        return Float.intBitsToFloat(arg[1]);
    }

    static double clamp01(double k) {
        return Mth.clamp(k, 0, 1);
    }
}
