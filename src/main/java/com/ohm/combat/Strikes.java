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
 * 0.7.0 (doc 015 §2): leitura única dos golpes inimigos. Guarda, dano e empurrão são resolvidos uma vez por golpe e por jogador, pelo chamador, com o
 * instante real do contato no servidor.
 *
 * <p>0.10.30 (orientação 049), regra de todo golpe: <b>comum</b> aceita guarda e aparo; <b>azul</b> pede o aparo; <b>vermelho</b> atravessa os dois e só a
 * esquiva ou a saída resolve. Onda, pisão, queda e pancada no chão são aparáveis no instante em que alcançam a pessoa ({@link #swell}); guarda segurada não
 * as apara, mas desde a 0.10.45 tira parte do dano ({@link #brace}). O aparo é um toque novo até {@link #PARRY} ticks antes do contato, com a mesma janela para tudo.</p>
 *
 * <p>0.10.50, defender enquanto esquiva: um toque novo de guarda dado durante o rolamento apara, e o aparo vale mais que a esquiva; a tecla presa protege o
 * resto do rolamento, depois dos quadros livres ({@link Vigor#guarding}). O vermelho continua a pedir só a esquiva.</p>
 */
@net.neoforged.fml.common.EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Strikes {
    public static final ResourceKey<DamageType> PIERCING = ResourceKey.create(Registries.DAMAGE_TYPE, OhmMod.id("golpe_rompe"));
    public static final DustParticleOptions BLUE = new DustParticleOptions(new Vector3f(0.35f, 0.65f, 1f), 1.3f);
    public static final DustParticleOptions RED = new DustParticleOptions(new Vector3f(0.95f, 0.18f, 0.12f), 1.4f);
    /** 0.8.0: golpe de área. A guarda não segura; a esquiva e, desde a 0.10.30, o aparo no instante certo evitam. */
    public static final ResourceKey<DamageType> AREA = ResourceKey.create(Registries.DAMAGE_TYPE, OhmMod.id("golpe_area"));

    /** Ticks antes do contato em que um toque novo de guarda apara, em qualquer golpe que não seja vermelho (0.10.31; a 0.10.30 dava 7 e a 0.10.29, 4). */
    public static final int PARRY = 5;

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
    public static boolean facing(ServerPlayer p, LivingEntity attacker) { return facing(p, attacker.position()); }

    /** De frente para onde o golpe vem; o que cai em cima da pessoa vale de qualquer lado. */
    private static boolean facing(ServerPlayer p, Vec3 from) {
        return ahead(p.position(), p.getLookAngle(), from);
    }

    private static boolean ahead(Vec3 at, Vec3 look, Vec3 from) {
        Vec3 to = from.subtract(at).multiply(1, 0, 1);
        return to.lengthSqr() < 1e-4 || look.multiply(1, 0, 1).normalize().dot(to.normalize()) > 0.35;
    }

    /** 0.10.41: um toque de quem está em {@code at} alcança o golpe que vem de {@code from}? O servidor decide e o cliente avisa com esta conta. */
    public static boolean meets(Vec3 at, Vec3 look, Vec3 from) { return at.subtract(from).horizontalDistance() <= 1.6 || ahead(at, look, from); }

    /** Janela do aparo com a insistência descontada. Nunca menos de dois ticks. */
    public static int window(int base, int spam) { return Math.max(2, base - 2 * Math.max(0, spam)); }

    /**
     * Ticks entre o toque que apara este contato e agora, ou −1 se nenhum apara. O toque vale mesmo que a guarda do Epic Fight ainda não tenha subido, já
     * tenha descido ou falte vigor: aparar é o instante, não a pose.
     */
    private static int tap(ServerPlayer p, Vec3 from, int window) {
        boolean ef = com.ohm.compat.Compat.epicFight();
        if (Vigor.vulnerable(p) || Javelin.open(p) || Support.active(p) || (ef ? Arms.of(p.getMainHandItem()) == null && !Vigor.guarding(p) : !p.isBlocking())) return -1; // 0.10.27: a lança que voou não apara nada
        if (from != null && !meets(p.position(), p.getLookAngle(), from)) return -1;
        int press = ef ? Vigor.sinceTap(p) : p.getTicksUsingItem() - 5; // sem o Epic Fight o toque é o do escudo, que o jogo só ergue 5 ticks depois do clique
        return press >= 0 && press <= window(window, Vigor.spam(p)) ? press : -1;
    }

    private static Result met(ServerPlayer p, LivingEntity attacker, int press, float back) {
        contacts.put(p.getUUID(), new int[] {attacker.getId(), p.server.getTickCount(), press, (int) back});
        Vigor.parried(p);
        return Result.PARRIED;
    }

    /**
     * 0.10.30: a onda, a pisada, a queda ou a terra que se abre chegou a esta pessoa. Esquiva, depois aparo; segurar a guarda não adianta. Quem chama
     * decide uma vez por pulso e por pessoa e mostra o resultado com {@link #feedback(ServerPlayer, Result, LivingEntity, Vec3)}.
     * @param from de onde vem a força; nulo se cai em cima dela
     */
    public static Result swell(ServerPlayer p, LivingEntity attacker, Vec3 from) {
        contacts.remove(p.getUUID());
        Spells.resolved(p, false);
        int dodge = Vigor.sinceDodge(p), press = tap(p, from, PARRY);
        if (press >= 0 && press <= dodge) return met(p, attacker, press, SWELL_BACK); // aparou no meio da esquiva
        if (dodge >= 0 && dodge <= IFRAMES) return dodge <= 5 ? Result.PERFECT_DODGE : Result.DODGED;
        if (press >= 0) return met(p, attacker, press, SWELL_BACK);
        brace(p, attacker, from, HALF);
        if (shut(p, from) && p.server.getTickCount() - hinted.getOrDefault(p.getUUID(), -1000) > 400) { // quem segura a guarda descobre por quê não adiantou
            hinted.put(p.getUUID(), p.server.getTickCount());
            com.ohm.campaign.Journey.say(p, 1, "", "ohm.dica.onda.segurou");
        }
        return Result.HIT;
    }
    private static final java.util.Map<java.util.UUID, Integer> hinted = new java.util.HashMap<>();

    /**
     * 0.10.45: rajada que se defende. Quem está de guarda erguida e de frente a segura inteira, pagando vigor; aparo e esquiva também valem. Sem vigor a guarda
     * quebra e a pessoa leva a parte de quem estava defendendo. Quem chama decide uma vez por rajada e por pessoa.
     */
    public static Result gale(ServerPlayer p, LivingEntity attacker, Vec3 from) {
        contacts.remove(p.getUUID());
        Spells.resolved(p, true);
        int dodge = Vigor.sinceDodge(p), press = tap(p, from, PARRY);
        if (press >= 0 && press <= dodge) return met(p, attacker, press, COMMON_BACK); // aparou no meio da esquiva
        if (dodge >= 0 && dodge <= IFRAMES) return dodge <= 5 ? Result.PERFECT_DODGE : Result.DODGED;
        if (press >= 0) return met(p, attacker, press, COMMON_BACK);
        if (!shut(p, from)) return Result.HIT;
        if (Vigor.spend(p, com.ohm.equip.Suits.guardCost(p) * 0.6f)) return Result.BLOCKED;
        Vigor.breakGuard(p);
        note(p, attacker, HALF);
        return Result.BROKEN;
    }

    // ------------------------------------------------------------------ guarda segurada (0.10.45, pedido do criador)
    /** Parte do dano que ainda passa pela guarda segurada: de onda, queda e azul, e de golpe vermelho. Nunca o golpe inteiro. */
    public static final float HALF = 0.5f, THROUGH = 0.7f;
    /** Contato que a guarda amorteceu: {atacante, tick, parte em milésimos}. O dano deste mesmo tick lê daqui, uma vez. */
    private static final java.util.Map<java.util.UUID, int[]> braced = new java.util.HashMap<>();

    /** A guarda está erguida e virada para {@code from} (nulo: vale de qualquer lado). */
    private static boolean shut(ServerPlayer p, Vec3 from) {
        return (com.ohm.compat.Compat.epicFight() ? Vigor.guarding(p) : p.isBlocking()) && !Vigor.vulnerable(p) && !Javelin.open(p) && (from == null || meets(p.position(), p.getLookAngle(), from));
    }

    private static void note(ServerPlayer p, LivingEntity attacker, float part) {
        braced.put(p.getUUID(), new int[] {attacker.getId(), p.server.getTickCount(), Math.round(part * 1000)});
        Regain.guarded(p); // 0.10.51: o que passar daqui ainda se retoma
    }

    /** Guarda errada para este golpe, mas erguida: custa vigor e o golpe chega menor. */
    private static void brace(ServerPlayer p, LivingEntity attacker, Vec3 from, float part) {
        if (!shut(p, from)) return;
        if (!Vigor.spend(p, com.ohm.equip.Suits.guardCost(p))) Vigor.breakGuard(p);
        note(p, attacker, part);
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1f, 0.6f);
    }

    /** Este golpe pertence ao chão ou ao ar em volta: o aparo dele não interrompe quem o fez. */
    public static boolean spared(Result r) { return r == Result.DODGED || r == Result.PERFECT_DODGE || r == Result.PARRIED || r == Result.BLOCKED; }

    /**
     * Decide o que acontece no contato.
     * @param blue        golpe aparável (sinal azul)
     * @param red         golpe que atravessa a guarda (sinal vermelho)
     * @param window      4, mais o atraso do contato em golpes que avançam: soma-se à janela comum ({@link #PARRY})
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
            if (dodge >= RED_FROM && dodge <= RED_TO) { Breach.slipped(p, attacker); return Result.PERFECT_DODGE; }
            // 0.8.0: o erro é deste golpe. Um rolamento de antes do aviso (outro inimigo, outro encontro) não conta.
            int warned = attacker instanceof Lesson.Attacker a ? Math.min(MISTIME, a.sinceWindup()) : MISTIME;
            boolean tried = dodge >= 0 && dodge <= warned || Vigor.sinceDodgeStart(p) <= warned || Vigor.guarding(p) || p.isBlocking();
            if (shut(p, attacker.position())) brace(p, attacker, attacker.position(), THROUGH / MISSED);
            return tried ? Result.MISTIMED : Result.HIT;
        }
        int press = tap(p, attacker.position(), PARRY + Math.max(0, window - 4));
        if (press >= 0 && press <= dodge) return met(p, attacker, press, blue ? PARRY_BACK : COMMON_BACK); // 0.10.50: o toque dado durante a esquiva apara
        if (dodge >= 0 && dodge <= IFRAMES) return dodge <= perfectDodge ? Result.PERFECT_DODGE : Result.DODGED;
        if (press >= 0) return met(p, attacker, press, blue ? PARRY_BACK : COMMON_BACK);
        boolean guard = (com.ohm.compat.Compat.epicFight() ? Vigor.guarding(p) : p.isBlocking()) && facing(p, attacker) && !Vigor.vulnerable(p) && !Javelin.open(p);
        if (!guard) return Result.HIT;
        if (blue) return Result.HELD;
        if (Vigor.spend(p, com.ohm.equip.Suits.guardCost(p))) return Result.BLOCKED;
        Vigor.breakGuard(p); // sem saldo: a guarda quebra (0,6 s vulnerável, sem travar o jogador)
        return Result.BROKEN;
    }

    /**
     * 0.7.2 (doc 017, tabela de respostas): cobra o que o erro custa e devolve o multiplicador de dano, uma vez por
     * golpe. 0.10.30: azul na guarda segurada custa uma pancada e meia de vigor e fere 40% menos (só quebra a guarda sem saldo); de peito aberto fere
     * inteiro e tira pouco vigor, em vez de zerá-lo. Vermelho com a esquiva errada fere 10% mais; 0.10.45: com a guarda erguida, 30% menos ({@link #THROUGH}).
     */
    public static float penalty(ServerPlayer p, Result r, boolean blue) {
        if (r == Result.HELD || r == Result.BROKEN) Regain.guarded(p);
        return switch (r) {
            case HELD -> { if (!Vigor.spend(p, com.ohm.equip.Suits.guardCost(p) * 1.5f)) Vigor.breakGuard(p); yield HALF; }
            case BROKEN -> braced.containsKey(p.getUUID()) ? 1 : 0.6f; // a rajada já deixou a parte dela anotada
            case MISTIMED -> MISSED;
            case HIT -> { if (blue) Vigor.spend(p, 10); yield 1f; }
            default -> 0f;
        };
    }

    private static final float MISSED = 1.1f;

    /** 0.10.3 (doc 025 §3): aparo perfeito de um golpe azul devolve isto (escala 100), uma vez por contato, no lugar dos valores de cada criatura. */
    public static final float PARRY_BACK = 30;
    /** 0.10.30: o que devolve o aparo de um golpe comum e o de uma onda, queda ou pancada no chão. */
    public static final float COMMON_BACK = 18, SWELL_BACK = 26;
    /** Aparo resolvido e ainda não pago: {atacante, tick, ticks desde o toque de guarda, vigor que devolve}. */
    private static final java.util.Map<java.util.UUID, int[]> contacts = new java.util.HashMap<>();
    /** Tick do toque de guarda que já pagou: dois golpes no mesmo toque são um aparo só. */
    private static final java.util.Map<java.util.UUID, Integer> paid = new java.util.HashMap<>();

    /** Vigor que este aparo paga, ou 0 se não é um aparo perfeito ou o mesmo toque já pagou. Consome o contato. Guarda comum e Luz de guarda nunca pagam. */
    private static int azure(ServerPlayer p, Result r, LivingEntity attacker) {
        int[] c = contacts.remove(p.getUUID());
        if (r != Result.PARRIED || c == null || attacker == null || c[0] != attacker.getId() || c[1] != p.server.getTickCount()) return 0;
        Integer press = c[1] - c[2];
        return press.equals(paid.put(p.getUUID(), press)) ? 0 : c[3];
    }

    /** Efeitos de cada resultado no lugar do contato (som e partículas; a recompensa é de quem chama). */
    public static void feedback(ServerPlayer p, Result r, LivingEntity attacker) { feedback(p, r, attacker, null); }

    /** @param from de onde vem a força de uma área, para o choque nascer diante da pessoa e não no corpo do chefe, longe; nulo num golpe comum */
    public static void feedback(ServerPlayer p, Result r, LivingEntity attacker, Vec3 from) {
        int back = azure(p, r, attacker);
        boolean azure = back > 0;
        if (azure) { // 0.10.4: tudo o que é do aparo perfeito sai daqui, uma vez
            Vigor.restore(p, back);
            com.ohm.progress.Arts.azure(p);
            com.ohm.equip.Fittings.azure(p);
        }
        com.ohm.progress.Progress.defended(p, attacker, r);
        com.ohm.progress.Arts.defended(p, r);
        com.ohm.yard.Report.defended(p, r);
        com.ohm.equip.Suits.defended(p, r, attacker); // 0.10.0: participação no encontro e resposta do traje e do encaixe
        Manifest.defended(p, r, attacker);
        if (r == Result.PARRIED) { Counter.parried(p); Sample.parried(p); }
        if (azure && from != null) split(p, from);
        boolean clash = azure && Clash.meet(p, attacker, from); // 0.10.25: corpo, recuo e som do choque, uma vez, pelo mesmo resultado
        if (r == Result.PARRIED || r == Result.PERFECT_DODGE) { SpellChain.guarded(p); Support.open(p, attacker, Backup.Way.of(r)); } // 0.8.0: a defesa certa abre o golpe de apoio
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
                if (com.ohm.yard.Lab.sample(p)) WeaponFx.send(sl, p.position(), WeaponFx.SLIP, null, 0, p.getId(), p.position(), Vec3.directionFromRotation(0, p.getYRot()));
                else sl.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 10, 0.4, 0.5, 0.4, 0.02);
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

    /** A frente da onda se parte só diante de quem a aparou: ela segue inteira para os outros. */
    private static void split(ServerPlayer p, Vec3 from) {
        Vec3 way = p.position().subtract(from).multiply(1, 0, 1);
        way = way.lengthSqr() < 0.05 ? Vec3.directionFromRotation(0, p.getYRot()).scale(-1) : way.normalize();
        WeaponFx.boss(p.serverLevel(), com.ohm.entity.BossScene.SPLIT, p.position().add(way.scale(-0.9)), way, 1);
        p.serverLevel().playSound(null, p.blockPosition(), com.ohm.registry.OhmSounds.extra("aparo30_onda"), SoundSource.PLAYERS, 1.5f, 0.97f + p.getRandom().nextFloat() * 0.06f);
    }

    // ------------------------------------------------------------------ trégua (0.10.30)
    /** Depois de um golpe do OHM, o que vier por cima nos ticks seguintes fere esta parte: errar uma defesa custa um golpe, não a sequência inteira. */
    private static final int MERCY = 22;
    private static final float SECOND = 0.5f;
    /** Nenhum golpe sozinho tira mais do que esta parte da vida cheia. */
    private static final float MOST = 0.38f;
    private static final java.util.Map<java.util.UUID, Integer> wounded = new java.util.HashMap<>();

    @net.neoforged.bus.api.SubscribeEvent
    public static void mercy(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !event.getSource().is(PIERCING) && !event.getSource().is(AREA) || event.getSource().getEntity() instanceof ServerPlayer) return;
        float dmg = event.getAmount();
        int[] b = braced.remove(p.getUUID());
        if (b != null && b[1] == p.server.getTickCount() && event.getSource().getEntity() != null && b[0] == event.getSource().getEntity().getId()) dmg *= b[2] / 1000f; // 0.10.45
        dmg = Math.min(dmg, p.getMaxHealth() * MOST);
        if (p.server.getTickCount() - wounded.getOrDefault(p.getUUID(), -1000) <= MERCY) dmg *= SECOND;
        event.setAmount(dmg);
    }

    @net.neoforged.bus.api.SubscribeEvent
    public static void wound(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getNewDamage() > 0 && (event.getSource().is(PIERCING) || event.getSource().is(AREA)) && !(event.getSource().getEntity() instanceof ServerPlayer)
                && p.server.getTickCount() - wounded.getOrDefault(p.getUUID(), -1000) > MERCY) wounded.put(p.getUUID(), p.server.getTickCount());
    }

    @net.neoforged.bus.api.SubscribeEvent
    public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        java.util.UUID id = event.getEntity().getUUID();
        contacts.remove(id); paid.remove(id); hinted.remove(id); wounded.remove(id); braced.remove(id);
    }
}
