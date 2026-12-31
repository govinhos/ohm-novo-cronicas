package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.creature.Matter;
import com.ohm.creature.Rank;
import com.ohm.entity.Fera;
import com.ohm.registry.OhmSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 0.10.51 (orientação 069): as três brechas que um golpe próprio abre num inimigo, só na Arena com o estilo novo.
 *
 * <p><b>Ruptura.</b> Postura quebrada pede um golpe só: a carga cheia, uma vez por quebra. A carga já começa pela metade e a pessoa entra até o alvo.</p>
 * <p><b>Embate.</b> A carga cheia que acerta no fim de um preparo (menos o vermelho) encontra o golpe no ar: ele se perde e quem o fazia fica aberto.</p>
 * <p><b>Flanco.</b> Atravessar o vermelho no tempo certo deixa o próximo ataque entrar pelo lado: mais dano, e postura como a de um aparo comum.</p>
 *
 * <p>Nada aqui escolhe nem toca golpe: {@link Sample} continua mandando no corpo, e {@link #weigh} só diz quanto o contato vale. Arma nova não precisa de
 * linha; criatura nova entra se for {@link Poised} e {@link Rank.Bearer}.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Breach {
    /** Fases do aviso {@link WeaponFx#BREACH}. */
    public static final int RUPTURE = 0, MEET = 1, FLANK = 2;
    /** Até onde a ruptura busca o alvo, contado da pele dele. */
    private static final double NEAR = 5;
    /** Últimos ticks do preparo em que a carga encontra o golpe, e o descanso do mesmo inimigo entre dois embates. */
    private static final int BRINK = 12, AGAIN = 160;
    /** Quanto tempo o vermelho atravessado espera pela resposta. */
    static final int SIDE = 34;
    /** Quanto o chefe fica aberto depois do embate: menos que uma quebra (78), mais que um aparo (46). */
    private static final int REEL = 56;

    private record Slip(int at, int foe) {}
    private static final Map<UUID, Slip> slips = new HashMap<>();
    private static final Map<LivingEntity, Integer> torn = new WeakHashMap<>(), met = new WeakHashMap<>();
    private static final java.util.Set<String> told = new java.util.HashSet<>();

    private Breach() {}

    private static int now(LivingEntity e) { return e.level().getServer().getTickCount(); }

    /** Explica uma vez por sessão, quando a brecha existe. */
    private static void hint(ServerPlayer sp, String what) { if (told.add(sp.getUUID() + what)) Journey.say(sp, 1, "", "ohm.dica.brecha." + what); }

    // ------------------------------------------------------------------ ruptura
    /** A postura deste inimigo está quebrada e ainda não recebeu o golpe dela? */
    private static boolean gapes(LivingEntity e) {
        if (!e.isAlive() || !(e instanceof Poised p) || !p.broken()) return false;
        Integer at = torn.get(e);
        return at == null || now(e) - at > (e instanceof Fera f ? f.breakTicks() : 100);
    }

    /** O alvo quebrado que este jogador alcança e encara, ou null. */
    static LivingEntity gaping(ServerPlayer sp) {
        LivingEntity best = null;
        double least = Double.MAX_VALUE;
        for (LivingEntity e : sp.level().getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(NEAR + 4, 3, NEAR + 4), Breach::gapes)) {
            double d = e.position().subtract(sp.position()).horizontalDistance() - e.getBbWidth() / 2;
            if (d < NEAR && d < least && Strikes.meets(sp.position(), sp.getLookAngle(), e.position()) && sp.hasLineOfSight(e)) { best = e; least = d; }
        }
        return best;
    }

    /** A carga cheia sai: se há alguém quebrado à frente, o corpo entra até ele. */
    static void leap(ServerPlayer sp) { LivingEntity e = gaping(sp); if (e != null) Clash.lunge(sp, Arms.of(sp.getMainHandItem()), e); }

    /** Uma postura acaba de quebrar: quem está perto ouve e fica sabendo o que fazer. */
    public static void opened(LivingEntity e) {
        torn.remove(e);
        if (e.level() instanceof ServerLevel sl) for (ServerPlayer sp : sl.players()) if (sp.distanceToSqr(e) < 24 * 24 && Sample.owns(sp)) hint(sp, "ruptura");
    }

    // ------------------------------------------------------------------ flanco
    /** O vermelho deste atacante passou por quem o atravessou no tempo certo. */
    static void slipped(ServerPlayer sp, LivingEntity foe) {
        if (!Sample.owns(sp)) return;
        slips.put(sp.getUUID(), new Slip(now(sp), foe.getId()));
        hint(sp, "flanco");
    }

    /** Quem deixou o flanco aberto para este jogador, ou null. */
    static LivingEntity flank(ServerPlayer sp) {
        Slip s = slips.get(sp.getUUID());
        return s != null && now(sp) - s.at <= SIDE && sp.level().getEntity(s.foe) instanceof LivingEntity e && e.isAlive() ? e : null;
    }

    /** O golpe do flanco sai: o corpo cobre a distância que a esquiva abriu. */
    static void side(ServerPlayer sp) { LivingEntity e = flank(sp); if (e != null) Clash.lunge(sp, Arms.of(sp.getMainHandItem()), e); }

    // ------------------------------------------------------------------ embate
    /** Em quantos ticks sai o golpe que este inimigo prepara, ou −1 se não há um que a arma encontre. */
    private static float brink(LivingEntity e) {
        if (e instanceof Fera f) return f.brink();
        Cue c = e instanceof Cue.Source s ? s.cue(1) : null;
        return c == null || c.kind().fled() ? -1 : c.contact() - c.age();
    }

    /** O golpe que vinha se perde e o corpo dele volta com a força que trazia. */
    private static boolean meet(ServerPlayer sp, LivingEntity e) {
        float left = brink(e);
        if (left <= 0 || left > BRINK || now(e) - met.getOrDefault(e, -AGAIN) < AGAIN || !(e instanceof Rank.Bearer b) || !b.uproot()) return false;
        met.put(e, now(e));
        b.land(REEL);
        if (e instanceof Poised p) p.addPosture(Strikes.PARRY_BACK); // se encher, a quebra vem agora: o golpe dele já não existe
        Vigor.restore(sp, Strikes.PARRY_BACK);
        return true;
    }

    // ------------------------------------------------------------------ o contato
    /** Quanto este contato vale a mais. {@code full}: é a carga cheia. */
    static float weigh(ServerPlayer sp, LivingEntity e, String step, boolean full, float amount) {
        if (e instanceof Player || Rank.of(e) == Rank.NONE) return amount;
        if (full && step.equals("carregado")) {
            if (gapes(e)) {
                torn.put(e, now(e));
                show(sp, e, RUPTURE, "ruptura51", 1.6f);
                Lei.slow(e, 0.1, 9, Lei.INSTANT); // os dois param no golpe: ele, no mundo; quem bate, no próprio desenho
                Regain.whole(sp);
                return amount * 1.7f + e.getMaxHealth() * 0.03f;
            }
            if (meet(sp, e)) {
                show(sp, e, MEET, "embate51", 1.7f);
                Lei.slow(e, 0.1, 7, Lei.INSTANT);
                return amount * 1.25f;
            }
            return amount;
        }
        if (step.equals("esquiva") && flank(sp) == e) {
            slips.remove(sp.getUUID());
            show(sp, e, FLANK, "flanco51", 1.2f);
            if (e instanceof Poised p && !p.broken()) p.addPosture(Strikes.COMMON_BACK);
            return amount * 1.5f;
        }
        return amount;
    }

    private static void show(ServerPlayer sp, LivingEntity e, int phase, String sound, float loud) {
        Vec3 way = e.position().subtract(sp.position()).multiply(1, 0, 1);
        way = way.lengthSqr() < 1e-4 ? Vec3.directionFromRotation(0, sp.getYRot()) : way.normalize();
        Vec3 eye = sp.getEyePosition().add(0, -0.3, 0), mid = e.getBoundingBox().getCenter();
        Vec3 at = e.getBoundingBox().clip(eye, new Vec3(mid.x, net.minecraft.util.Mth.clamp(eye.y, e.getY() + 0.4, e.getY() + e.getBbHeight() * 0.85), mid.z)).orElse(mid);
        WeaponFx.send(sp.serverLevel(), at, WeaponFx.BREACH, Arms.of(sp.getMainHandItem()), 0, sp.getId(), e.getId(), at, way, phase, Matter.of(e).ordinal());
        sp.serverLevel().playSound(null, at.x, at.y, at.z, OhmSounds.extra(sound), SoundSource.PLAYERS, loud, 0.97f + sp.getRandom().nextFloat() * 0.06f);
    }

    // ------------------------------------------------------------------ fim
    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        slips.remove(event.getEntity().getUUID());
        told.removeIf(k -> k.startsWith(event.getEntity().getUUID().toString()));
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { slips.clear(); torn.clear(); met.clear(); told.clear(); }
}
