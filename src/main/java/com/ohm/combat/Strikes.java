package com.ohm.combat;

import com.ohm.OhmMod;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * 0.7.0 (doc 015 §2): leitura única dos golpes inimigos. Azul = aparável (novo toque de guarda pouco antes do
 * contato); vermelho = atravessa guarda e aparo (só esquiva ou saída lateral). Guarda, dano e empurrão são
 * resolvidos uma vez por golpe e por jogador, pelo chamador, com o instante real do contato no servidor.
 */
public final class Strikes {
    public static final ResourceKey<DamageType> PIERCING = ResourceKey.create(Registries.DAMAGE_TYPE, OhmMod.id("golpe_rompe"));
    public static final DustParticleOptions BLUE = new DustParticleOptions(new Vector3f(0.35f, 0.65f, 1f), 1.3f);
    public static final DustParticleOptions RED = new DustParticleOptions(new Vector3f(0.95f, 0.18f, 0.12f), 1.4f);
    /** 0.8.0: golpe de área (âmbar). A guarda não segura; a esquiva continua podendo evitá-lo. */
    public static final ResourceKey<DamageType> AREA = ResourceKey.create(Registries.DAMAGE_TYPE, OhmMod.id("golpe_area"));

    /** Quadros de invencibilidade do rolamento contados pelo OHM (0,4 s); o resto da animação é vulnerável. */
    public static final int IFRAMES = 8;

    /** 0.7.2 (doc 017): contra o vermelho só valem os 4 ticks centrais do rolamento. */
    private static final int RED_FROM = 2, RED_TO = 5, MISTIME = 20;

    /** MISTIMED = vermelho recebido com a defesa errada (guarda, ou esquiva fora do tempo): dano aumentado. */
    public enum Result { DODGED, PERFECT_DODGE, PARRIED, BLOCKED, BROKEN, HELD, MISTIMED, HIT }

    private Strikes() {}

    /**
     * Dano que a guarda (escudo ou guarda do Epic Fight) não absorve: o resultado já foi decidido aqui.
     * 0.7.1: conferido no jar do EF 21.17.3.1, GuardSkill/ParryingSkill recusam a tag {@code epicfight:unblockable}
     * (não olham {@code bypasses_shield}); o tipo {@code ohm:golpe_rompe} está nas duas tags.
     */
    public static DamageSource piercing(LivingEntity attacker) {
        return new DamageSource(attacker.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(PIERCING), attacker);
    }

    public static DamageSource area(LivingEntity attacker) {
        return new DamageSource(attacker.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(AREA), attacker);
    }

    /** Contato de um golpe de área: só a esquiva em curso (quadros válidos) evita; guarda erguida não conta. */
    public static boolean rolledThrough(ServerPlayer p) {
        int d = Vigor.sinceDodge(p);
        return d >= 0 && d <= IFRAMES;
    }

    /** O jogador está de frente para o atacante (cone de ~70°)? */
    public static boolean facing(ServerPlayer p, LivingEntity attacker) {
        Vec3 to = attacker.position().subtract(p.position()).multiply(1, 0, 1);
        if (to.lengthSqr() < 1e-4) return true;
        return p.getLookAngle().multiply(1, 0, 1).normalize().dot(to.normalize()) > 0.35;
    }

    /**
     * Decide o que acontece no contato.
     * @param blue        golpe aparável (sinal azul)
     * @param red         golpe que atravessa a guarda (sinal vermelho)
     * @param window      ticks antes do contato em que um novo toque de guarda apara
     * @param perfectDodge ticks desde o início da esquiva que ainda contam como esquiva perfeita
     */
    public static Result resolve(ServerPlayer p, LivingEntity attacker, boolean blue, boolean red, int window, int perfectDodge) {
        contacts.remove(p.getUUID()); // cada contato começa limpo: o resultado de um golpe nunca paga pelo outro
        Spells.resolved(p, !blue && !red); // o Abrigo só cobre a pancada comum
        if (!red && Gestures.guards(p, attacker, blue)) return Result.PARRIED; // 0.10.0: Luz de guarda
        if (!red && !blue && Support.deflects(p, attacker)) return Result.DODGED; // 0.10.1: o toque desvia, sem abrir outro apoio
        // 0.7.1 (doc 016 P1·4): só os quadros válidos do rolamento evitam o golpe (IFRAMES a partir do início);
        // os primeiros ticks dão o bônus de precisão. Fora da janela o contato real é resolvido (guarda ou acerto).
        int dodge = Vigor.sinceDodge(p);
        if (red) {
            if (dodge >= RED_FROM && dodge <= RED_TO) return Result.PERFECT_DODGE;
            // 0.8.0: o erro é deste golpe. Um rolamento de antes do aviso (outro inimigo, outro encontro) não conta.
            int warned = attacker instanceof Lesson.Attacker a ? Math.min(MISTIME, a.sinceWindup()) : MISTIME;
            boolean tried = dodge >= 0 && dodge <= warned || Vigor.sinceDodgeStart(p) <= warned || Vigor.guarding(p) || p.isBlocking();
            return tried ? Result.MISTIMED : Result.HIT;
        }
        if (dodge >= 0 && dodge <= IFRAMES) return dodge <= perfectDodge ? Result.PERFECT_DODGE : Result.DODGED;
        boolean ef = com.ohm.compat.Compat.epicFight();
        boolean guard = (ef ? Vigor.guarding(p) : p.isBlocking()) && facing(p, attacker) && !Vigor.vulnerable(p) && !Javelin.open(p); // 0.10.27: a lança que voou não apara nada
        if (!guard) return Result.HIT;
        // Sem o Epic Fight o toque é o do escudo (que o jogo só considera erguido 5 ticks depois do clique).
        int press = ef ? Vigor.sinceGuardPress(p) : p.getTicksUsingItem() - 5;
        if (blue) {
            if (press > window) return Result.HELD;
            contacts.put(p.getUUID(), new int[] {attacker.getId(), p.server.getTickCount(), press});
            return Result.PARRIED;
        }
        if (Vigor.spend(p, com.ohm.equip.Suits.guardCost(p))) return Result.BLOCKED;
        Vigor.breakGuard(p); // sem saldo: a guarda quebra (0,6 s vulnerável, sem travar o jogador)
        return Result.BROKEN;
    }

    /**
     * 0.7.2 (doc 017, tabela de respostas): cobra o que o erro custa e devolve o multiplicador de dano, uma vez por
     * golpe. Azul que acerta sem aparo válido zera o vigor; vermelho com defesa errada fere 25% mais.
     */
    public static float penalty(ServerPlayer p, Result r, boolean blue) {
        return switch (r) {
            case HELD -> { Vigor.breakGuard(p); yield 0.6f; }
            case BROKEN -> 0.6f;
            case MISTIMED -> 1.25f;
            case HIT -> { if (blue) Vigor.drain(p); yield 1f; }
            default -> 0f;
        };
    }

    /** 0.10.3 (doc 025 §3): aparo perfeito de um golpe azul devolve isto (escala 100), uma vez por contato, no lugar dos valores de cada criatura. */
    public static final float PARRY_BACK = 25;
    /** Aparo azul resolvido e ainda não pago: {atacante, tick, ticks desde o toque de guarda}. */
    private static final java.util.Map<java.util.UUID, int[]> contacts = new java.util.HashMap<>();
    /** Tick do toque de guarda que já pagou: dois golpes no mesmo toque são um aparo só. */
    private static final java.util.Map<java.util.UUID, Integer> paid = new java.util.HashMap<>();

    /** Este resultado é um aparo azul perfeito que ainda não pagou? Consome o contato. Guarda comum e Luz de guarda nunca são. */
    private static boolean azure(ServerPlayer p, Result r, LivingEntity attacker) {
        int[] c = contacts.remove(p.getUUID());
        if (r != Result.PARRIED || c == null || attacker == null || c[0] != attacker.getId() || c[1] != p.server.getTickCount()) return false;
        Integer press = c[1] - c[2];
        return !press.equals(paid.put(p.getUUID(), press));
    }

    /** Efeitos de cada resultado no lugar do contato (som e partículas; a recompensa é de quem chama). */
    public static void feedback(ServerPlayer p, Result r, LivingEntity attacker) {
        boolean azure = azure(p, r, attacker);
        if (azure) { // 0.10.4: tudo o que é do aparo azul sai daqui, uma vez
            Vigor.restore(p, PARRY_BACK);
            com.ohm.progress.Arts.azure(p);
            com.ohm.equip.Fittings.azure(p);
        }
        com.ohm.progress.Progress.defended(p, attacker, r);
        com.ohm.progress.Arts.defended(p, r);
        com.ohm.yard.Report.defended(p, r);
        com.ohm.equip.Suits.defended(p, r, attacker); // 0.10.0: participação no encontro e resposta do traje e do encaixe
        Manifest.defended(p, r, attacker);
        if (r == Result.PARRIED) { Counter.parried(p); Sample.parried(p); }
        boolean clash = azure && Clash.meet(p, attacker); // 0.10.25: corpo, recuo e som do choque, uma vez, pelo mesmo resultado
        if (r == Result.PARRIED || r == Result.PERFECT_DODGE) Support.open(p, attacker); // 0.8.0: a defesa certa abre o golpe de apoio
        ServerLevel sl = p.serverLevel();
        Vec3 at = p.getEyePosition().add(p.getLookAngle().scale(0.8));
        switch (r) {
            case PARRIED -> {
                if (clash) return;
                sl.playSound(null, p.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.6f, 1.9f);
                sl.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.2f, 1.4f);
                sl.sendParticles(BLUE, at.x, at.y, at.z, 24, 0.35, 0.35, 0.35, 0.1);
                sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, at.x, at.y, at.z, 12, 0.3, 0.3, 0.3, 0.3);
            }
            case PERFECT_DODGE -> {
                sl.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1f, 1.6f);
                sl.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 10, 0.4, 0.5, 0.4, 0.02);
            }
            case BLOCKED -> sl.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1f, 0.8f);
            case BROKEN, HELD -> {
                sl.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 1f, 0.7f);
                sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, at.x, at.y, at.z, 16, 0.3, 0.3, 0.3, 0.2);
            }
            case MISTIMED -> sl.sendParticles(RED, at.x, at.y, at.z, 14, 0.3, 0.3, 0.3, 0.1);
            default -> { }
        }
    }
}
