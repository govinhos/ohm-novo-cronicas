package com.ohm.progress;

import com.ohm.OhmMod;
import com.ohm.combat.Arms;
import com.ohm.combat.Strikes;
import com.ohm.combat.Support;
import com.ohm.combat.Vigor;
import com.ohm.entity.Devorador;
import com.ohm.net.Payloads;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * O que cada nó faz no combate (0.9.0). Vigor, técnica, apoio e defesa chamam aqui no instante em que a regra deles
 * acontece; nenhum nó tem laço próprio por tick. Os números usados nos textos da árvore saem destas constantes.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Arts {
    public static final int REPLY = 20, FINISH = 60, STEP = 20, KEEP = 120, MARK = 60;
    /** Distância (da borda do alvo) em que a lança rende: nem colado, nem fora do alcance. */
    public static final double IDEAL = 1.3, TIP = 2.0;
    /** Talho limpo: vigor a menos no terceiro corte e quanto ele fere. */
    public static final float TALHO_LESS = 6, TALHO_HURT = 1.35f;

    private static final class Open { int reply = -1, finish = -1, step = -1, keep = -1, last = -100000; }
    private static final Map<UUID, Open> open = new HashMap<>();
    /** Alvo marcado pela lança de apoio: jogador que marcou e até quando. */
    private static final Map<UUID, long[]> marked = new HashMap<>();

    private Arts() {}

    private static Open o(ServerPlayer sp) { return open.computeIfAbsent(sp.getUUID(), k -> new Open()); }
    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }
    private static Family hand(ServerPlayer sp) { Arms.Profile a = Arms.of(sp.getMainHandItem()); return a == null ? null : a.family(); }

    // ------------------------------------------------------------------ bifurcações (doc 024)
    /** Ramo aprendido nesta família: 0 nenhum, 1 o da esquerda, 2 o da direita. O "Experimentar" do pátio vale por cima. */
    public static int way(ServerPlayer sp, Family f) {
        Node.Tree t = Node.Tree.of(f);
        if (t == null || !t.forks) return 0;
        Node p = com.ohm.yard.Yard.preview(sp);
        if (p != null && p.tree == t && p.row == 1) return p.col == 0 ? 1 : 2;
        if (p != null && p.tree == t && p.row == 0) return 0; // experimentar o fundamento é jogar sem ramo
        for (Node n : t.nodes()) if (n.row == 1 && Progress.of(sp).has(n)) return n.col == 0 ? 1 : 2;
        return 0;
    }

    /**
     * Lado que se vê no golpe (0.10.4): o ramo da bifurcação ou, na espada e na lança, que não se excluem, o lado com mais nós
     * aprendidos (empate mostra o da esquerda). Só desenho: nenhuma regra lê isto.
     */
    public static int shape(ServerPlayer sp, Family f) {
        Node.Tree t = Node.Tree.of(f);
        if (t == null || t.forks) return way(sp, f);
        int left = 0, right = 0;
        for (Node n : t.nodes()) if (n.col != 1 && Progress.has(sp, n)) { if (n.col == 0) left++; else right++; }
        return left + right == 0 ? 0 : right > left ? 2 : 1;
    }

    /** O aperfeiçoamento da família vale agora? */
    public static boolean refined(ServerPlayer sp, Family f) {
        Node.Tree t = Node.Tree.of(f);
        if (t == null || !t.forks) return false;
        for (Node n : t.nodes()) if (n.any()) return Progress.has(sp, n);
        return false;
    }

    // ------------------------------------------------------------------ vigor
    /** Custo do corte {@code idx} (0 a 2) com a arma da mão. Chamado uma vez, no início confirmado do golpe. */
    public static float attackCost(ServerPlayer sp, int idx) {
        Family f = hand(sp);
        float c = Vigor.cost(Arms.of(sp.getMainHandItem()), idx, Progress.has(sp, Node.ESPADA_FIO));
        if (f == Family.ESPADA) {
            Open w = o(sp);
            if (w.reply >= now(sp)) return 0;                                                        // Réplica
            if (idx == 2 && w.finish >= now(sp) && Progress.has(sp, Node.ESPADA_TALHO)) return Math.max(0, c - TALHO_LESS); // Talho limpo
        }
        return c;
    }

    /** Último passo: uma vez por minuto, ficar sem vigor devolve 20. */
    public static void exhausted(ServerPlayer sp) {
        Open w = o(sp);
        if (now(sp) - w.last < 1200 || !Progress.has(sp, Node.FOLEGO_3)) return;
        w.last = now(sp);
        Vigor.restore(sp, 20);
        sp.serverLevel().sendParticles(ParticleTypes.CLOUD, sp.getX(), sp.getY() + 1, sp.getZ(), 8, 0.3, 0.3, 0.3, 0.02);
    }

    public static int regenAwait(ServerPlayer sp) { return Progress.has(sp, Node.FOLEGO_1) ? 10 : Vigor.REGEN_AWAIT; }
    public static int drinkTicks(ServerPlayer sp) { return Progress.has(sp, Node.FOLEGO_2) ? 12 : com.ohm.campaign.Rest.DRINK_TICKS; }
    public static int supportWindow(ServerPlayer sp) { return Progress.has(sp, Node.LEITURA_1) ? 30 : Support.WINDOW; }

    // ------------------------------------------------------------------ defesa
    /** Mão firme: o aparo azul perfeito adianta em 2 s a espera da troca de arma. */
    public static final int HASTE = 40;
    public static void azure(ServerPlayer sp) { if (Progress.has(sp, Node.LEITURA_3)) com.ohm.equip.Loadout.hasten(sp, HASTE); }

    public static void defended(ServerPlayer sp, Strikes.Result r) {
        Open w = o(sp);
        Family f = hand(sp);
        if (r == Strikes.Result.PERFECT_DODGE && Progress.has(sp, Node.LEITURA_2)) Vigor.restore(sp, 6);
        if (r == Strikes.Result.PARRIED) {
            if (f == Family.ESPADA) w.finish = now(sp) + FINISH;
            if (f == Family.LANCA && Progress.has(sp, Node.LANCA_PASSO)) w.step = now(sp) + STEP;
        }
        if (f == Family.ESPADA && (r == Strikes.Result.PARRIED || r == Strikes.Result.BLOCKED)) {
            if (Progress.has(sp, Node.ESPADA_REPLICA)) {
                w.reply = now(sp) + REPLY;
                PacketDistributor.sendToPlayer(sp, new Payloads.Cine("replica:" + REPLY)); // o cliente libera o clique mesmo sem saldo
            }
            if (r == Strikes.Result.BLOCKED && Progress.has(sp, Node.ESPADA_VOLTA)) Support.open(sp);  // Volta da guarda
        }
    }

    /** Passo atrás: aparou com a lança e trocou em seguida; o corpo recua e a troca é imediata. */
    public static boolean stepBack(ServerPlayer sp) {
        Open w = o(sp);
        if (w.step < now(sp)) return false;
        w.step = -1;
        Vec3 b = sp.getLookAngle().multiply(1, 0, 1).normalize().scale(-0.75);
        sp.setDeltaMovement(b.x, sp.onGround() ? 0.12 : sp.getDeltaMovement().y, b.z);
        sp.hurtMarked = true;
        return true;
    }

    // ------------------------------------------------------------------ apoio e técnica
    /** O golpe de apoio acertou: convergência das duas árvores. {@code with} é a arma do apoio. */
    public static void supported(ServerPlayer sp, Family with, LivingEntity foe) {
        if (Progress.has(sp, Node.ESPADA_RETORNO)) o(sp).keep = now(sp) + KEEP;
        if (with == Family.LANCA && Progress.has(sp, Node.LANCA_ROTA)) {
            marked.put(foe.getUUID(), new long[] {sp.getUUID().getMostSignificantBits(), foe.level().getGameTime() + MARK});
            sp.serverLevel().sendParticles(ParticleTypes.WAX_ON, foe.getX(), foe.getY() + foe.getBbHeight() * 0.6, foe.getZ(), 14, 0.5, 0.4, 0.5, 0.1);
        }
    }

    /** Cargas que sobram depois do Corte de Ressonância. */
    public static int keepCharges(ServerPlayer sp) {
        Open w = o(sp);
        boolean k = w.keep >= now(sp);
        w.keep = -1;
        return k ? 1 : 0;
    }

    // ------------------------------------------------------------------ golpe que acerta
    /** Distância do jogador à borda do corpo do alvo, no chão. */
    public static double gap(ServerPlayer sp, LivingEntity e) {
        return e.position().subtract(sp.position()).horizontalDistance() - e.getBbWidth() / 2;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void hit(LivingIncomingDamageEvent event) {
        if (event.isCanceled() || !(event.getSource().getEntity() instanceof ServerPlayer sp) || event.getSource().getDirectEntity() != sp
                || !com.ohm.combat.Field.allowed(sp) || com.ohm.combat.Bow.landing()) return;
        Family f = hand(sp);
        if (f == null) return;
        LivingEntity e = event.getEntity();
        boolean art = com.ohm.combat.Technique.striking(sp);
        Open w = o(sp);
        if (f == Family.ESPADA && !art) {
            if (w.reply >= now(sp)) { w.reply = -1; event.setAmount(event.getAmount() + 2f); }
            if (w.finish >= now(sp) && Vigor.combo(sp) == 2 && Progress.has(sp, Node.ESPADA_TALHO)) {
                w.finish = -1;
                event.setAmount(event.getAmount() * TALHO_HURT);
                if (e instanceof com.ohm.combat.Poised r) r.addPosture(10);
                sp.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK, e.getX(), e.getY() + e.getBbHeight() * 0.6, e.getZ(), 1, 0, 0, 0, 0);
            }
            long[] m = marked.get(e.getUUID());
            if (m != null) {
                marked.remove(e.getUUID());
                Vec3 face = Vec3.directionFromRotation(0, e.getYRot()), to = sp.position().subtract(e.position()).multiply(1, 0, 1).normalize();
                if (m[0] == sp.getUUID().getMostSignificantBits() && e.level().getGameTime() <= m[1] && face.dot(to) > 0.2) event.setAmount(event.getAmount() * 1.4f);
            }
        }
        if (f == Family.LANCA) {
            double g = gap(sp, e);
            if (!art && g >= IDEAL && Progress.has(sp, Node.LANCA_PONTA)) Vigor.restore(sp, 4);
            if (g >= TIP && Progress.has(sp, Node.LANCA_FUNDA)) {
                if (e instanceof com.ohm.combat.Poised r) r.addPosture(12);
                else if (e instanceof Devorador) event.setAmount(event.getAmount() * 1.15f);
            }
            // Contraponta: a ponta segura quem vem de frente. Só leves; a investida vermelha passa por cima.
            if (e instanceof com.ohm.combat.Poised r && Progress.has(sp, Node.LANCA_CONTRA)) r.interrupt();
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { open.remove(event.getEntity().getUUID()); }

    @SubscribeEvent
    public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) { open.clear(); marked.clear(); }
}
