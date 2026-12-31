package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.creature.Matter;
import com.ohm.creature.Rank;
import com.ohm.entity.Fera;
import com.ohm.registry.OhmSounds;
import com.ohm.yard.Lab;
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
 * <p>0.10.54 (orientação 071): a ruptura é um golpe próprio de cada arma ({@code <arma>_novo_ruptura}, tools/blender/gestos_ruptura.py). Os primeiros contatos
 * abrem, o último rompe, e cada arma deixa uma coisa diferente depois dele ({@link Trail}). A flecha cheia e o quarto golpe dos catalisadores rompem de longe
 * ({@link #afar}). Arma nova: o clipe, uma linha em {@link #trail}, uma em {@link #voice} e a cena em client/vfx/BreachScenes.</p>
 *
 * <p>Nada aqui escolhe nem toca golpe: {@link Sample} continua mandando no corpo, e {@link #weigh} só diz quanto o contato vale. Criatura
 * nova entra se for {@link Poised} e {@link Rank.Bearer}.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Breach {
    /** Fases do aviso {@link WeaponFx#BREACH}. */
    public static final int RUPTURE = 0, MEET = 1, FLANK = 2, BITE = 3, AFTER = 4;
    /** Até onde a ruptura busca o alvo, contado da pele dele. */
    private static final double NEAR = 5;
    /** Últimos ticks do preparo em que a carga encontra o golpe, e o descanso do mesmo inimigo entre dois embates. */
    private static final int BRINK = 12, AGAIN = 160;
    /** Quanto tempo o vermelho atravessado espera pela resposta. */
    static final int SIDE = 34;
    /** Quanto o chefe fica aberto depois do embate: menos que uma quebra (78), mais que um aparo (46). */
    private static final int REEL = 56;

    /**
     * O que a ruptura deixa. CRACK: o inimigo se levanta com parte da postura já cheia. BLEED: a ferida cobra aos poucos. MARK: os próximos golpes acham o
     * ponto. ECHO: uma segunda força sai depois. FLOW: a sequência segue do golpe que a fecha. POISE: a próxima carga já nasce quase cheia. VEIL: a linha que
     * se fecha é a de {@link Veil}.
     */
    private enum Trail { CRACK, BLEED, MARK, ECHO, FLOW, POISE, VEIL }
    private static Trail trail(String clip) {
        return switch (clip) {
            case "decima_batida_colossal", "costela_acude_colossal" -> Trail.CRACK;
            case "lua_cobre_colossal", "dentes_vau" -> Trail.BLEED;
            case "horizonte_partido", "punhos_fundidor" -> Trail.ECHO;
            case "espada_viagem" -> Trail.FLOW;
            case "fio_vigilia" -> Trail.POISE;
            case "sabre_veu" -> Trail.VEIL;
            default -> Trail.MARK; // Lança, Farol, arco e catalisadores
        };
    }
    /** O som próprio, pela arma. */
    private static String voice(String clip) {
        return "ruptura54_" + switch (clip) {
            case "decima_batida_colossal" -> "marreta"; case "lua_cobre_colossal" -> "foice"; case "costela_acude_colossal" -> "folha"; case "horizonte_partido" -> "linha";
            case "lanca_patrulha" -> "haste"; case "punhos_fundidor" -> "punho"; case "dentes_vau" -> "dente"; case "fio_vigilia" -> "vela";
            case "farol_submerso" -> "farol"; case "sabre_veu" -> "veu"; case "arco_mata" -> "arco"; case "espada_viagem" -> "via"; default -> "magia";
        };
    }
    /** Quanto o ponto marcado soma a cada golpe e por quanto tempo; quanto tempo a Vigília guarda a carga; parte da postura que fica trincada. */
    private static final float LIT = 1.15f, SCAR = 0.3f;
    private static final int LIT_FOR = 160, POISE_FOR = 200;

    private record Slip(int at, int foe) {}
    /** Algo que a ruptura ainda deve a este inimigo. {@code hurt} 0: a trinca, que espera ele se levantar. */
    private record After(UUID who, LivingEntity foe, int at, float hurt) {}
    private static final java.util.List<After> after = new java.util.ArrayList<>();
    private static final Map<UUID, Slip> claims = new HashMap<>();
    private static final Map<UUID, Integer> poised = new HashMap<>();
    private static final Map<LivingEntity, Integer> lit = new WeakHashMap<>();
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

    /** A carga cheia encontra uma quebra, e esta arma tem golpe para ela? A quebra fica prometida a quem soltou: se ela acabar no meio do gesto, o golpe ainda vale. */
    static boolean claim(ServerPlayer sp) {
        LivingEntity e = Links.tears(Sample.style(sp).clip()) ? gaping(sp) : null;
        if (e == null) return false;
        claims.put(sp.getUUID(), new Slip(now(sp), e.getId()));
        return true;
    }
    private static boolean claimed(ServerPlayer sp, LivingEntity e) {
        Slip s = claims.get(sp.getUUID());
        return s != null && s.foe == e.getId() && now(sp) - s.at <= 40 && e.isAlive() && torn.getOrDefault(e, -1) < s.at;
    }

    /** O último contato da ruptura em curso já pode ferir? */
    static boolean closing(ServerPlayer sp) { Sample.Style s = Sample.style(sp); return s != null && now(sp) - Sample.struckAt(sp) >= Links.last(s.clip()); }

    /** Ticks de carga que a Vigília guardou da última ruptura; usa uma vez. */
    static int poise(ServerPlayer sp) {
        Integer until = poised.remove(sp.getUUID());
        return until != null && now(sp) <= until && Sample.style(sp) != null && trail(Sample.style(sp).clip()) == Trail.POISE ? Sample.FULL - 4 : 0;
    }

    /** A carga cheia sai: se há alguém quebrado à frente, o corpo entra até ele. */
    static void leap(ServerPlayer sp) { LivingEntity e = gaping(sp); if (e != null) Clash.lunge(sp, Arms.of(sp.getMainHandItem()), e); }

    /** Uma postura acaba de quebrar: quem está perto ouve e fica sabendo o que fazer. */
    public static void opened(LivingEntity e) {
        torn.remove(e);
        if (e.level() instanceof ServerLevel sl) for (ServerPlayer sp : sl.players()) if (sp.distanceToSqr(e) < 24 * 24)
            if (Sample.owns(sp)) hint(sp, "ruptura"); else if (Lab.sample(sp) && far(Arms.of(sp.getMainHandItem()))) hint(sp, "longe");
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
        amount = found(e, amount);
        if (step.equals("ruptura")) {
            boolean due = gapes(e) || claimed(sp, e);
            if (!closing(sp)) { // estes só abrem
                if (due) show(sp, e, BITE, "fere54", 1);
                return amount * 0.25f;
            }
            if (!due) return amount;
            String clip = Sample.style(sp).clip();
            claims.remove(sp.getUUID());
            tear(sp, e, voice(clip));
            float torn = amount * 1.6f + e.getMaxHealth() * 0.03f;
            leave(sp, e, trail(clip), clip, torn);
            return torn;
        }
        if (full && step.equals("carregado")) {
            if (gapes(e)) {
                tear(sp, e, "ruptura51");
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

    /** A postura quebrada recebeu o golpe dela. */
    private static void tear(ServerPlayer sp, LivingEntity e, String sound) {
        torn.put(e, now(e));
        show(sp, e, RUPTURE, sound, 1.6f);
        Lei.slow(e, 0.1, 9, Lei.INSTANT); // os dois param no golpe: ele, no mundo; quem bate, no próprio desenho
        Regain.whole(sp);
    }

    private static float found(LivingEntity e, float amount) { return now(e) <= lit.getOrDefault(e, -1) ? amount * LIT : amount; }

    private static void leave(ServerPlayer sp, LivingEntity e, Trail t, String clip, float full) {
        int n = now(e);
        switch (t) {
            case CRACK -> {
                if (e instanceof Poised) after.add(new After(sp.getUUID(), e, n + 1, 0));
                if (clip.startsWith("decima")) for (LivingEntity o : sp.level().getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(4.5, 1.5, 4.5), o -> o != e && o != sp && Gestures.foe(o))) // o chão leva a pancada aos outros
                    if (o instanceof Poised p && !p.broken()) p.addPosture(18);
            }
            case BLEED -> { int all = clip.startsWith("dentes") ? 6 : 4; for (int i = 1; i <= all; i++) after.add(new After(sp.getUUID(), e, n + 8 + 14 * i, full * 0.30f / all)); }
            case ECHO -> after.add(new After(sp.getUUID(), e, n + (clip.startsWith("punhos") ? 9 : 16), full * 0.30f));
            case MARK -> lit.put(e, n + LIT_FOR);
            case POISE -> poised.put(sp.getUUID(), n + POISE_FOR);
            default -> { } // FLOW é de Sample, que manda na sequência; VEIL é de Veil
        }
    }

    // ------------------------------------------------------------------ de longe
    private static boolean far(Arms.Profile arm) { return arm != null && switch (arm.art()) { case FENDA, PRISMA, ENTRELINHAS, ABRIGO -> true; default -> false; }; }

    /** Dano de uma flecha cheia, ou do quarto golpe de um catalisador, que está para entrar neste corpo. */
    static float afar(ServerPlayer sp, LivingEntity e, float amount) {
        if (!Lab.sample(sp) || Manifest.waits(sp) || e instanceof Player || Rank.of(e) == Rank.NONE) return amount;
        amount = found(e, amount);
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (!far(arm) || !gapes(e)) return amount;
        tear(sp, e, voice(arm.id()));
        lit.put(e, now(e) + LIT_FOR);
        if (arm.art() != Arms.Art.FENDA) Energy.gain(sp, 12);
        return amount * 2.2f + e.getMaxHealth() * 0.03f;
    }

    /** O que as rupturas ainda devem. Some com a morte de um dos dois, com a distância e com a saída da Arena. */
    @SubscribeEvent
    public static void owed(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (after.isEmpty()) return;
        java.util.List<After> due = new java.util.ArrayList<>();
        int n = event.getServer().getTickCount();
        after.removeIf(a -> {
            if (!a.foe.isAlive() || a.foe.isRemoved() || n - a.at > 200) return true;
            if (n < a.at || a.hurt == 0 && ((Poised) a.foe).broken()) return false;
            return due.add(a);
        });
        for (After a : due) {
            ServerPlayer sp = event.getServer().getPlayerList().getPlayer(a.who);
            if (sp == null || !sp.isAlive() || sp.level() != a.foe.level() || !Field.allowed(sp) || !Lab.sample(sp) || !a.foe.isAlive()) continue;
            if (a.hurt == 0) { ((Poised) a.foe).addPosture(((Poised) a.foe).maxPosture() * SCAR); continue; }
            Contacts.fresh(a.foe);
            if (Technique.echo(sp, a.foe, a.hurt)) show(sp, a.foe, AFTER, "eco54", 0.7f);
        }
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
        claims.remove(event.getEntity().getUUID());
        poised.remove(event.getEntity().getUUID());
        told.removeIf(k -> k.startsWith(event.getEntity().getUUID().toString()));
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { slips.clear(); claims.clear(); poised.clear(); lit.clear(); after.clear(); torn.clear(); met.clear(); told.clear(); }
}
