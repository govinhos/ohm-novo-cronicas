package com.ohm.combat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 0.8.0 (doc 018 §2): retrato de um golpe anunciado. Sai do estado sincronizado do atacante, e é a mesma linha do tempo
 * para o modelo, o sinal no mundo, o som, a pausa da lição e o contato. Um inimigo novo entra no sistema implementando
 * {@link Source}; o desenho ({@code client/render/Telegraph}) não conhece criatura nenhuma.
 *
 * @param id      muda a cada preparo (recomeçar depois da lição é um preparo novo)
 * @param age     ticks desde o começo do preparo; passa de {@code contact} nos sinais que continuam depois dele
 * @param contact tick em que o golpe pega
 * @param locked  a direção não muda mais
 * @param yaw     direção em graus
 * @param reach   alcance real a partir de {@code origin}, antes de cortar nos obstáculos
 * @param half    meia largura do golpe (faixa) ou meia abertura em graus (leque)
 * @param until   tick em que o sinal some
 * @param inner   raio seguro no meio do anel ou do leque: o golpe só começa depois dele (0: pega desde o centro)
 * @param low     a onda corre rente ao chão: quem está um bloco acima não é alcançado, e o desenho não sobe na pedra
 */
public record Cue(int id, Kind kind, float age, float contact, boolean locked, float yaw, Vec3 origin, double reach, double half, float until, double inner, boolean low) {
    /** Altura acima do pé do atacante em que a onda rente ao chão já não pega. */
    public static final double DRY = 0.9;
    /** 0.10.41: folga de um leque de borda exata. Num {@link Kind#AMBER_FAN}, {@code low} quer dizer isso: vai até o fim, sem pedra que abrigue nem grau de sobra. */
    public static final double EXACT = 0.3;

    public Cue(int id, Kind kind, float age, float contact, boolean locked, float yaw, Vec3 origin, double reach, double half, float until) {
        this(id, kind, age, contact, locked, yaw, origin, reach, half, until, 0, false);
    }

    /** Aparar, sair da linha, abrigar-se do anel, sair do leque. */
    public enum Kind { BLUE, RED, AMBER_RING, AMBER_FAN,
        /** 0.10.26: círculo no chão num lugar fixo; {@code reach} é o raio. A guarda não segura. */
        RED_SPOT,
        /** 0.10.26: linha acesa entre dois pontos; {@code half} é a meia largura. */
        AMBER_LINE,
        /** 0.10.30: queda ou pancada num lugar fixo que se apara no instante do contato. O {@link #RED_SPOT} fica para o que só se evita. */
        AMBER_SPOT;
        public boolean spot() { return this == RED_SPOT || this == AMBER_SPOT; }
        /** Vermelho: nenhum toque de guarda resolve. */
        public boolean fled() { return this == RED || this == RED_SPOT; }
    }

    /**
     * 0.10.30: em quantos ticks este golpe alcança quem está em {@code p}, ou infinito se não alcança. É a conta que o anel aos pés do jogador mostra: a
     * mesma frente de onda, o mesmo raio e a mesma pedra no caminho ({@code free}: até onde a onda corre na direção dele).
     */
    public float arrival(Vec3 p, double floor, double free) {
        double d = Math.sqrt((p.x - origin.x) * (p.x - origin.x) + (p.z - origin.z) * (p.z - origin.z));
        float left = contact - age;
        double off = Math.toRadians(net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(Math.atan2(p.z - origin.z, p.x - origin.x)) - 90 - yaw));
        boolean hits = switch (kind) {
            case AMBER_RING -> d >= inner - 0.3 && d <= Math.min(reach, free) + 0.4 && (!low || p.y <= floor + DRY);
            case AMBER_FAN -> low ? d <= reach + EXACT && Math.abs(Math.toDegrees(off)) <= half : d >= inner - 0.3 && d <= Math.min(reach, free) + 0.4 && Math.abs(Math.toDegrees(off)) <= half + 3;
            case RED_SPOT, AMBER_SPOT -> d <= reach + 0.4;
            case BLUE -> d <= Math.max(reach, 3) + 0.6;
            case RED, AMBER_LINE -> Math.cos(off) * d > -0.5 && Math.cos(off) * d <= Math.min(reach, free) + 0.5 && Math.abs(Math.sin(off) * d) <= half + 0.5;
        };
        if (!hits) return Float.POSITIVE_INFINITY;
        return kind == Kind.AMBER_RING ? left + (float) (Math.max(0, d - inner) / Math.max(0.1, reach - inner)) * (until - contact) : left;
    }

    /** Quem anuncia golpes. Nulo quando não há nada a mostrar. */
    public interface Source {
        /** 0.10.27: chefe. O sinal no chão só aparece nos últimos ticks, discreto; quem avisa é o corpo. */
        default boolean veiled() { return false; }
        /** 0.10.50: aviso cheio. A área inteira se pinta no chão desde o começo do preparo, enche até a borda no contato e estoura; vale por cima de {@link #veiled}. */
        default boolean vivid() { return false; }

        Cue cue(float partial);
        /** Altura do sinal azul (mandíbula ou garra), avanço em relação ao centro e raio dos arcos. */
        double[] jaw();
        /** 0.10.26: fendas já acesas de um golpe azul que se conta de fora para dentro (0 a 3). */
        default int slits() { return 0; }
        /** Altura do dorso e largura do V vermelho. */
        double[] back();
        /** Alturas em que a faixa procura obstáculo; um corpo baixo mede mais perto do chão. */
        default double[] heights() { return HEIGHTS; }
        /**
         * 0.10.26: perigos que o golpe já deixou no mundo e que correm num relógio próprio (roda que volta, boca no chão, segundo aro). O número
         * de cada um não se repete enquanto ele existir. Anel com {@code locked} falso é o aro que vem depois: sai tracejado.
         */
        default java.util.List<Cue> extra(float partial) { return java.util.List.of(); }
        /** Falso enquanto nenhum golpe pode atingi-la (surgindo, em transição, fugindo). Postura protegida não conta. */
        default boolean targetable() { return true; }
    }

    public static Vec3 dir(float yaw) {
        return Vec3.directionFromRotation(0, yaw);
    }

    /** Direção que o servidor e o cliente leem igual (a rede manda o giro em 256 passos). */
    public static float netYaw(float yaw) {
        return Math.round(yaw * 256f / 360f) * 360f / 256f;
    }

    /** Quanto de um corpo de meia largura {@code half} passa livre em linha reta. O servidor valida e o cliente corta a faixa com a mesma conta. */
    public static double lane(Level lvl, Entity self, Vec3 from, Vec3 dir, double max, double half) {
        return lane(lvl, self, from, dir, max, half, HEIGHTS);
    }

    private static final double[] HEIGHTS = {1.1, 2.1};

    public static double lane(Level lvl, Entity self, Vec3 from, Vec3 dir, double max, double half, double[] heights) {
        double best = max;
        Vec3 side = new Vec3(-dir.z, 0, dir.x);
        for (double s : new double[] {0, -half, half}) {
            for (double y : heights) {
                Vec3 a = from.add(side.scale(s)).add(0, y, 0);
                HitResult hr = lvl.clip(new ClipContext(a, a.add(dir.scale(max)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, self));
                if (hr.getType() != HitResult.Type.MISS) best = Math.min(best, hr.getLocation().distanceTo(a));
            }
        }
        return best;
    }

    /** Até onde o anel chega neste ângulo antes de uma pedra (mesma conta do dano: do emissor à altura do rosto). */
    public static double ring(Level lvl, Entity self, Vec3 eye, double angle, double max, double groundY) {
        Vec3 to = new Vec3(eye.x + Math.cos(angle) * max, groundY + 1.6, eye.z + Math.sin(angle) * max);
        HitResult hr = lvl.clip(new ClipContext(eye, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, self));
        return hr.getType() == HitResult.Type.MISS ? max : Math.hypot(hr.getLocation().x - eye.x, hr.getLocation().z - eye.z);
    }

    /** Raios do leque: comprimento livre de cada um (a pedra corta a fissura). */
    public static final int FAN_RAYS = 7;

    public static double fanAngle(float yaw, double half, int i) {
        return Math.toRadians(yaw + 90 + (i / (FAN_RAYS - 1.0) * 2 - 1) * half);
    }

    public static double fanRay(Level lvl, Entity self, Vec3 origin, double angle, double max) {
        Vec3 a = origin.add(0, 0.5, 0), b = a.add(Math.cos(angle) * max, 0, Math.sin(angle) * max);
        HitResult hr = lvl.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, self));
        return hr.getType() == HitResult.Type.MISS ? max : hr.getLocation().distanceTo(a);
    }
}
