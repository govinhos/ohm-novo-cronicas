package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.creature.Rank;
import com.ohm.net.Payloads;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 0.10.17 (orientação 036): quanto tempo a criatura atingida fica sem agir, e quando ela rompe o combo. A conta é da vítima, nunca do jogador:
 * dois jogadores, troca de arma e pausas curtas somam no mesmo orçamento. Cada golpe a segura até a próxima ligação da arma ({@link Links}).
 * No ar quem limita é {@link Juggle}; os acertos de lá entram na conta, o tempo não.
 *
 * <p>Criatura nova: implemente {@code Rank.Bearer.stagger} e {@code guard}, e pare a inteligência enquanto {@link #holds} for verdadeiro.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Control {
    /** Orçamento contínuo no chão: ticks (a primeira cadeia inteira da arma, do primeiro ao último contato, e uma folga) e golpes confirmados, o que vier antes. */
    private static final int SHORTEST = 60, SLACK = 6, BLOWS = 8, NEAR = BLOWS - 2;
    /** Ticks de resistência depois de romper, e de liberdade que renovam a conta. */
    private static final int RESIST = 20, FREE = 15, GRACE = 14;

    private static final class State {
        final Map<UUID, Integer> last = new HashMap<>();
        int until, spent, blows, limit, free, resist = -1, stepAt = -1;
        boolean held, warned, aired;
        Vec3 step = Vec3.ZERO;
    }

    private static final Map<LivingEntity, State> all = new WeakHashMap<>();

    private Control() {}

    /** Esta criatura não pode começar nem concluir nada agora. */
    public static boolean holds(LivingEntity e) {
        if (all.isEmpty()) return false;
        State s = all.get(e);
        return s != null && s.held;
    }

    /** Acabou de romper: fere-se normalmente, mas não é presa nem lançada. */
    static boolean resists(LivingEntity e) {
        State s = all.get(e);
        return s != null && e.level().getServer() != null && e.level().getServer().getTickCount() < s.resist;
    }

    /** Um golpe do estilo novo feriu {@code e}. Bloqueio, veneno, partículas e áreas de poder não chegam aqui. */
    static void hit(ServerPlayer sp, LivingEntity e, String arm, String step) {
        Rank rank = Rank.of(e);
        if (!(e instanceof Rank.Bearer b) || rank == Rank.NONE || rank == Rank.BOSS || !e.isAlive() || Lesson.holds(e)) return;
        if (rank == Rank.MINIBOSS && !b.yields()) return; // só cede com a postura pela metade, ou aberto; nunca num golpe anunciado
        int n = sp.server.getTickCount(), command = Sample.struckAt(sp);
        State s = all.computeIfAbsent(e, k -> new State());
        Integer was = s.last.put(sp.getUUID(), command);
        if (was != null && was == command) return; // outro contato do mesmo golpe
        if (Juggle.held(e)) { // no ar conta e avisa, mas nunca passa do aviso: a quebra só acontece no chão, depois de vista
            if (s.blows < NEAR) s.blows++;
            s.free = 0;
            s.aired = true;
            if (s.blows >= NEAR && !s.warned) { s.warned = true; sign(e, 1); }
            return;
        }
        if (n < s.resist || !b.solid()) return;
        if (s.limit == 0) s.limit = Math.max(SHORTEST, Links.chain(arm) + SLACK); // vale o ciclo inteiro: trocar de arma não o aumenta
        boolean open = e instanceof Poised q && q.exposed();
        s.blows++; // 0.10.19: o golpe de agora já conta; o oitavo é o que rompe, e não o nono
        if (s.blows >= BLOWS || s.spent >= s.limit) {
            if (!open) burst(sp, e, b, s, n); // com a postura quebrada, a abertura prevista termina primeiro
            return;
        }
        s.free = 0;
        s.until = Math.max(s.until, n + Links.hold(arm + Sample.MARK + step));
        if (!s.held && !open) { s.held = true; b.stagger(true); }
        if (!s.warned && (s.blows >= NEAR || s.spent >= s.limit * 0.75f) || s.aired && s.blows >= NEAR) { s.warned = true; sign(e, 1); } // quem volta do ar perto do limite avisa outra vez
        s.aired = false;
    }

    /** Combo Breaker: ela se firma, dá um passo para longe e resiste a novo controle. Continua levando dano, e o próximo golpe dela tem o aviso de sempre. */
    private static void burst(ServerPlayer sp, LivingEntity e, Rank.Bearer b, State s, int n) {
        if (s.held) { s.held = false; b.stagger(false); }
        b.guard(GRACE);
        s.resist = n + RESIST;
        s.blows = s.spent = s.limit = s.free = 0; // a conta que levou à quebra acaba nela; a proteção é só o relógio
        s.warned = s.aired = false;
        s.step = away(e, sp.position());
        s.stepAt = n + 1; // depois do recuo comum do jogo
        sign(e, 2);
        Manifest.sound(sp, e.position().add(0, e.getBbHeight() * 0.5, 0), "ar7_rompe", 1, switch (Rank.of(e).mass()) { case 0 -> 1.12f; default -> 0.86f; });
    }

    /** O lado livre mais oposto a quem bate. Sem espaço nenhum, ela se firma onde está. */
    private static Vec3 away(LivingEntity e, Vec3 from) {
        Vec3 d = e.position().subtract(from).multiply(1, 0, 1);
        d = d.lengthSqr() < 1e-4 ? Vec3.directionFromRotation(0, e.getYRot()).scale(-1) : d.normalize();
        AABB box = e.getBoundingBox().deflate(0.05).move(0, 0.1, 0);
        for (int turn : new int[] {0, 45, -45, 90, -90, 125, -125}) {
            Vec3 w = d.yRot(turn * Mth.DEG_TO_RAD);
            boolean clear = true;
            for (double r = 0.8; r <= 2.4 && clear; r += 0.8) clear = e.level().noCollision(e, box.move(w.scale(r))) && !e.level().noCollision(e, box.move(w.x * r, -1.4, w.z * r));
            if (clear) return w;
        }
        return Vec3.ZERO;
    }

    /** 1: perto do limite. 2: rompeu. Quem desenha é a placa do inimigo. */
    private static void sign(LivingEntity e, int kind) {
        CompoundTag t = new CompoundTag();
        t.putInt("id", e.getId());
        t.putInt("tipo", kind);
        PacketDistributor.sendToPlayersTrackingEntity(e, new Payloads.State("controle", t));
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        if (all.isEmpty()) return;
        int n = event.getServer().getTickCount();
        all.entrySet().removeIf(x -> {
            LivingEntity e = x.getKey();
            State s = x.getValue();
            if (e.isRemoved() || !e.isAlive()) return true;
            Rank.Bearer b = (Rank.Bearer) e;
            if (Juggle.held(e)) { s.held = false; s.free = 0; return false; } // o ar já a tirou da própria inteligência
            if (s.stepAt == n) {
                double k = Rank.of(e).mass() == 0 ? 0.62 : 0.46;
                if (s.step.lengthSqr() > 0) { e.setDeltaMovement(s.step.x * k, 0.16, s.step.z * k); e.hurtMarked = true; }
            }
            if (s.held) {
                s.spent++;
                s.free = 0;
                if (n >= s.until || e instanceof Poised q && q.exposed()) { s.held = false; b.stagger(false); }
                return false;
            }
            if (n < s.resist) return false;
            if (e instanceof Poised q && q.exposed()) { s.free = 0; return false; }
            return ++s.free >= FREE; // livre de verdade: a conta recomeça
        });
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { all.clear(); }
}
