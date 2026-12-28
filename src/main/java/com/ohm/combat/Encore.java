package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.compat.EpicFightServer;
import com.ohm.registry.OhmSounds;
import com.ohm.yard.Lab;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 0.10.33 (orientação 052): o segundo tempo do G. Depois do contato da técnica abre-se uma janela curta; apertar o G de novo faz o que só aquela arma faz
 * com o que a técnica deixou: a corda que ficou no ar, o caminho do mergulho, a luz guardada, o selo ainda aberto. Não espera a recarga e custa cerca de
 * metade da técnica. Um aro se fecha em volta do corpo e estala: apertar logo depois do estalo é no compasso ({@link #GRACE}), sai mais forte e pela metade do preço.
 *
 * <p>Só na amostra da Arena ({@link Lab#sample}). Quem abre a janela é {@link Sample#flair} (corpo), {@link Spells} e {@link Bow}. Arma nova: uma linha em
 * {@link #KITS}, um ramo em {@link #act}, o gesto em tools/blender/gestos_g.py e a cena em client/vfx/EncoreScenes.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Encore {
    /**
     * @param hit    tick do contato: (ligação + contato no gerador) × 20
     * @param last   último tick em que o golpe ainda faz alguma coisa
     * @param free   tick em que o jogador volta a mandar no corpo
     * @param hold   ticks depois do contato da técnica antes de o corpo aceitar: a técnica termina o que estava fazendo
     * @param window ticks em que a janela fica aberta
     */
    private record Kit(int hit, int last, int free, int hold, int window) {}

    private static final Map<Arms.Art, Kit> KITS = new EnumMap<>(Map.ofEntries(
            Map.entry(Arms.Art.RESSONANCIA, new Kit(7, 10, 14, 2, 26)),
            Map.entry(Arms.Art.ESTOCADA, new Kit(8, 10, 16, 2, 26)),
            Map.entry(Arms.Art.MERGULHO, new Kit(3, 9, 13, 2, 26)),
            Map.entry(Arms.Art.REVERBERACAO, new Kit(12, 17, 22, 2, 28)),
            Map.entry(Arms.Art.REFRACAO, new Kit(7, 14, 18, 3, 26)),
            Map.entry(Arms.Art.OUTRA_MARGEM, new Kit(3, 16, 14, 2, 26)),
            Map.entry(Arms.Art.LUZ_DE_GUARDA, new Kit(6, 11, 13, 2, 20)),
            Map.entry(Arms.Art.COMPORTA, new Kit(9, 19, 20, 2, 26)),
            Map.entry(Arms.Art.ANEL_MUDO, new Kit(9, 9, 19, 6, 28)),
            Map.entry(Arms.Art.MOLDE_PARTIDO, new Kit(4, 4, 8, 2, 24)),
            Map.entry(Arms.Art.FENDA, new Kit(5, 5, 10, 2, 30)),
            Map.entry(Arms.Art.PRISMA, new Kit(5, 5, 10, 2, 26)),
            Map.entry(Arms.Art.ENTRELINHAS, new Kit(6, 6, 11, 2, 60)),
            Map.entry(Arms.Art.ABRIGO, new Kit(7, 7, 13, 5, 80))));
    /** A última martelada dos Punhos pesa mais e demora mais. */
    private static final Kit HAMMER = new Kit(9, 9, 17, 2, 0);

    /** O aro leva tantos ticks para se fechar, e o compasso vale por {@link #GRACE} depois disso. Entre as marteladas, metade. */
    private static final int LEAD = 8, GRACE = 5, LEAD_FIST = 5;
    private static final float BEAT_HURT = 1.25f, BEAT_POSTURE = 1.35f, PRACTICE = 0.8f;
    /** Vigor: parte do custo da técnica. A Espada de Viagem paga com cargas, então aqui tem preço próprio. */
    private static final float SHARE = 0.5f, SHARE_FIST = 0.25f, SWORD = 12;
    /** Catalisadores: Energia, ou vigor no Modelo B da Arena. */
    private static final int ENERGY = 8, BODY = 9;
    /** Vigília: ticks de guarda acesa até a luz ficar inteira. */
    private static final int LIT = 30;

    /** O que a técnica deixou. {@code from} e {@code dir}: onde e para onde ela saiu; {@code spot}: o lugar que interessa ao segundo tempo. */
    private static final class Window {
        final Arms.Profile arm;
        final int open, until, wait, lead, stage;
        final ResourceKey<Level> dim;
        final Vec3 from, dir, spot;
        final double reach;
        final int side, target;
        final boolean full;
        boolean asked, rang;

        Window(ServerPlayer sp, Arms.Profile arm, int wait, int window, int lead, int stage, Vec3 dir, Vec3 spot, double reach, int side, int target, boolean full) {
            this.arm = arm; this.wait = wait; this.lead = lead; this.stage = stage; this.dir = flat(dir); this.spot = spot; this.reach = reach; this.side = side; this.target = target; this.full = full;
            open = now(sp);
            until = open + window;
            dim = sp.level().dimension();
            from = sp.position();
        }
        boolean beat(int t) { return t >= open + lead && t <= open + lead + GRACE; }
    }

    private static final class Run {
        final Window w;
        final Kit kit;
        final int start;
        final boolean beat;
        final Vec3 from, dir;
        /** Quem a técnica acabou de ferir, e quem este segundo tempo já feriu. */
        final Set<Integer> marked, struck = new HashSet<>();
        final List<Vec3> spots = new ArrayList<>();
        double light;
        Vec3 at;

        Run(ServerPlayer sp, Window w, Kit kit, boolean beat, Set<Integer> marked) {
            this.w = w; this.kit = kit; this.beat = beat; this.marked = marked;
            start = now(sp);
            from = at = sp.position();
            dir = Vec3.directionFromRotation(0, sp.getYRot());
        }
        Vec3 right() { return new Vec3(-dir.z, 0, dir.x); }
        float hurt(double d) { return (float) (d * (beat ? BEAT_HURT : 1) * (w.arm.id().endsWith("treino") ? PRACTICE : 1)); }
        float bar(double p) { return (float) (p * (beat ? BEAT_POSTURE : 1) * (w.arm.id().endsWith("treino") ? PRACTICE : 1)); }
        boolean once(LivingEntity e) { return struck.add(e.getId()); }
    }

    private static final Map<UUID, Window> windows = new HashMap<>();
    private static final Map<UUID, Run> runs = new HashMap<>();
    /** Quem cada jogador feriu com uma técnica, e quando. */
    private static final Map<UUID, Map<Integer, Integer>> recent = new HashMap<>();
    /** Armas que já disseram o nome do segundo tempo a este jogador, nesta sessão. */
    private static final Set<String> told = new HashSet<>();

    private Encore() {}

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }

    static boolean active(ServerPlayer sp) { Run r = runs.get(sp.getUUID()); return r != null && now(sp) - r.start <= r.kit.free; }

    /** Contato e volta do corpo, em ticks (o Guia e o Atlas podem ler daqui); null se a arma não tem segundo tempo. */
    public static int[] times(Arms.Profile arm) { Kit k = KITS.get(arm.art()); return k == null ? null : new int[] {k.hit, k.free}; }
    /** Chave do nome do segundo tempo desta arma. */
    public static String key(Arms.Profile arm) { return "ohm.arma.virada." + arm.art().name().toLowerCase(java.util.Locale.ROOT); }

    // ------------------------------------------------------------------ a janela
    /** A técnica do corpo chegou ao contato ({@link Sample#flair}, fases 1 e 2). {@code ticks}: quanto a guarda da Vigília dura. */
    static void open(ServerPlayer sp, Arms.Profile arm, int phase, int ticks, double reach, Vec3 dir) {
        Kit k = KITS.get(arm.art());
        if (k == null || k.window == 0) return;
        Vec3 spot = switch (arm.art()) {
            case RESSONANCIA -> sp.getEyePosition().add(0, -0.3, 0);
            case REVERBERACAO -> sp.position().add(flat(dir).scale(1.6));
            default -> sp.position();
        };
        open(sp, new Window(sp, arm, k.hold, arm.art() == Arms.Art.LUZ_DE_GUARDA && phase == 1 ? Math.max(16, ticks) : k.window, LEAD, 0, dir, spot, reach, Gestures.flank(sp), -1, phase == 2));
    }

    /** Feitiço ou flecha: o lugar vem de quem os fez. {@code target}: o corpo em que a flecha entrou, ou −1. */
    static void open(ServerPlayer sp, Arms.Profile arm, Vec3 spot, double reach, int target) {
        if (!Lab.sample(sp)) return;
        Kit k = KITS.get(arm.art());
        open(sp, new Window(sp, arm, k.hold, k.window, LEAD, 0, sp.getLookAngle(), spot, reach, 1, target, false));
    }

    private static void open(ServerPlayer sp, Window w) {
        windows.put(sp.getUUID(), w);
        if (w.stage == 0 && told.add(sp.getUUID() + w.arm.id())) Journey.say(sp, 1, "", key(w.arm) + ".dica");
        scene(sp, w.arm, 0, sp.position(), w.dir, w.lead, w.reach, w.stage, w.spot);
    }

    /** Uma técnica feriu este alvo ({@link Technique#art}). */
    static void struck(ServerPlayer sp, LivingEntity e) { if (Lab.sample(sp)) recent.computeIfAbsent(sp.getUUID(), u -> new HashMap<>()).put(e.getId(), now(sp)); }

    /** Página de Outro Fim refaz a técnica inteira: a janela anterior não pode ficar com o pedido. */
    static void forget(ServerPlayer sp) { windows.remove(sp.getUUID()); }

    static void cancel(ServerPlayer sp) { windows.remove(sp.getUUID()); runs.remove(sp.getUUID()); recent.remove(sp.getUUID()); }

    // ------------------------------------------------------------------ o pedido
    /** G apertado. Verdadeiro se o pedido é do segundo tempo; falso: segue para a técnica de sempre. */
    static boolean take(ServerPlayer sp, Arms.Profile arm) {
        Window w = windows.get(sp.getUUID());
        if (w == null) return active(sp);
        if (w.arm != arm || !standing(sp, w) || now(sp) > w.until) { windows.remove(sp.getUUID()); return active(sp); }
        if (!sp.isAlive() || !Field.allowed(sp) || com.ohm.campaign.Talk.busy(sp) || Support.active(sp) || Counter.active(sp) || Bow.active(sp) || Javelin.active(sp)) return false;
        if (now(sp) < w.open + w.wait || active(sp) && now(sp) - runs.get(sp.getUUID()).start < runs.get(sp.getUUID()).kit.free - 2) { w.asked = true; return true; } // guarda o pedido até o corpo poder
        start(sp, w);
        return true;
    }

    /** O que a técnica deixou ainda existe? */
    private static boolean standing(ServerPlayer sp, Window w) {
        if (w.dim != sp.level().dimension() || !w.arm.is(sp.getMainHandItem()) || !Lab.sample(sp)) return false;
        return switch (w.arm.art()) {
            case ENTRELINHAS -> Spells.sealed(sp);
            case ABRIGO -> Spells.sheltering(sp);
            case FENDA -> sp.level().getEntity(w.target) instanceof LivingEntity e && e.isAlive() && e.distanceTo(sp) < 24;
            default -> true;
        };
    }

    private static void start(ServerPlayer sp, Window w) {
        int now = now(sp);
        boolean beat = w.beat(now), fist = w.arm.art() == Arms.Art.MOLDE_PARTIDO;
        if (Spells.wields(w.arm)) {
            if (!Spells.charge(sp, w.arm, beat ? ENERGY / 2 : ENERGY, beat ? BODY / 2 + 1 : BODY)) { windows.remove(sp.getUUID()); Spells.lack(sp, w.arm); return; }
        } else {
            float cost = (w.arm.art() == Arms.Art.RESSONANCIA ? SWORD : w.arm.costs().art() * (fist ? SHARE_FIST : SHARE)) * (beat ? 0.5f : 1), v = EpicFightServer.stamina100(sp);
            if (v >= 0 && v < cost && !Lab.vigor(sp)) { windows.remove(sp.getUUID()); Journey.say(sp, 1, "", "ohm.dica.sem_vigor"); return; }
            Vigor.spend(sp, cost);
        }
        double light = w.full ? 1 : Math.min(1, (now - w.open) / (double) LIT);
        Gestures.rest(sp); Technique.rest(sp); Thrust.rest(sp); Spells.rest(sp);
        windows.remove(sp.getUUID());
        Set<Integer> marked = new HashSet<>();
        var hits = recent.get(sp.getUUID());
        if (hits != null) { hits.values().removeIf(t -> t < w.open - 4); marked.addAll(hits.keySet()); }
        Run r = new Run(sp, w, w.stage == 2 ? HAMMER : KITS.get(w.arm.art()), beat, marked);
        r.light = light;
        runs.put(sp.getUUID(), r);
        EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + clip(w), "SWORD_AUTO3");
        scene(sp, r, 1, sp.position(), r.dir, r.kit.hit, w.reach, w.spot);
        if (beat) sound(sp, sp.position(), OhmSounds.extra("g32_compasso"), 0.9f, 1f + 0.12f * w.stage);
        SoundEvent s = voice(w.arm.art());
        if (s != null) sound(sp, sp.position(), s, 1f, w.arm.colossal() ? 0.92f : 1f);
    }

    private static String clip(Window w) {
        String base = switch (w.arm.id()) { case "sabre_veu" -> "horizonte_partido"; case "malho_treino" -> "decima_batida_colossal"; case "foice_alta_treino" -> "lua_cobre_colossal"; default -> w.arm.id(); };
        return base + "_nova_g" + (w.stage + 2);
    }

    /** O som do preparo já traz o contato no tempo do gesto. Cajado, Grimório e Lanterna falam com os sons que já eram deles, no contato. */
    private static SoundEvent voice(Arms.Art art) {
        return switch (art) {
            case RESSONANCIA -> OhmSounds.extra("g32_corda");
            case ESTOCADA -> OhmSounds.extra("g32_roda");
            case MERGULHO -> OhmSounds.extra("g32_corrente");
            case REVERBERACAO -> OhmSounds.extra("g32_arranca");
            case REFRACAO -> OhmSounds.extra("g32_lente");
            case OUTRA_MARGEM -> OhmSounds.extra("g32_margem");
            case LUZ_DE_GUARDA -> OhmSounds.extra("g32_vela");
            case COMPORTA -> OhmSounds.extra("g32_represa");
            case ANEL_MUDO -> OhmSounds.extra("g32_colheita");
            case MOLDE_PARTIDO -> OhmSounds.extra("g4_punho");
            case FENDA -> OhmSounds.extra("g32_rasgo");
            default -> null;
        };
    }

    // ------------------------------------------------------------------ andamento
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (windows.isEmpty() && runs.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp)) return;
        int now = now(sp);
        Run r = runs.get(sp.getUUID());
        if (r != null) {
            int t = now - r.start;
            boolean lost = !sp.isAlive() || sp.level().dimension() != r.w.dim || !r.w.arm.is(sp.getMainHandItem()) || com.ohm.campaign.Talk.busy(sp) || t < r.kit.hit && EpicFightServer.dodging(sp);
            if (lost || t > Math.max(r.kit.last, r.kit.free)) runs.remove(sp.getUUID());
            else if (t >= r.kit.hit && t <= r.kit.last) act(sp, sp.serverLevel(), r, t - r.kit.hit);
        }
        Window w = windows.get(sp.getUUID());
        if (w == null) return;
        if (now > w.until || !sp.isAlive() || !standing(sp, w)) { windows.remove(sp.getUUID()); return; }
        if (!w.rang && now >= w.open + w.lead) { w.rang = true; sp.playNotifySound(OhmSounds.extra("g32_tempo"), SoundSource.PLAYERS, 0.7f, 1f + 0.1f * w.stage); }
        if (w.asked && now >= w.open + w.wait && (r == null || now - r.start >= r.kit.free - 2)) start(sp, w);
    }

    private static void act(ServerPlayer sp, ServerLevel lvl, Run r, int k) {
        switch (r.w.arm.art()) {
            case RESSONANCIA -> { if (k == 0) call(sp, r); if (k == 3) answer(sp, lvl, r); }
            case ESTOCADA -> wheel(sp, lvl, r, k);
            case MERGULHO -> undertow(sp, lvl, r, k);
            case REVERBERACAO -> uproot(sp, lvl, r, k);
            case REFRACAO -> lamp(sp, lvl, r, k);
            case OUTRA_MARGEM -> cross(sp, lvl, r, k);
            case LUZ_DE_GUARDA -> candle(sp, lvl, r, k);
            case COMPORTA -> dam(sp, lvl, r, k);
            case ANEL_MUDO -> harvest(sp, r);
            case MOLDE_PARTIDO -> hammer(sp, r);
            case FENDA -> tear(sp, lvl, r);
            case PRISMA -> splinter(sp, lvl, r);
            case ENTRELINHAS -> pull(sp, lvl, r);
            case ABRIGO -> toll(sp, lvl, r);
            default -> { }
        }
    }

    // ------------------------------------------------------------------ Espada de Viagem · Nota de volta
    /** Um corte curto chama a nota; três ticks depois a linha do primeiro corte soa de novo, onde ela ficou. Vale recuar e trazer o inimigo para cima dela. */
    private static void call(ServerPlayer sp, Run r) {
        for (LivingEntity e : front(sp, r, 3.0, 1.0)) wound(sp, r, e, 5, 12, r.dir, 0.15);
        WeaponFx.send(sp.serverLevel(), sp.position(), WeaponFx.ARC, r.w.arm, 0, sp.position().add(0, 1, 0), r.dir, 3.0, 1.0, 0, 0);
        scene(sp, r, 2, sp.position(), r.dir, 0, 3.0, r.w.spot);
    }

    private static void answer(ServerPlayer sp, ServerLevel lvl, Run r) {
        Vec3 a = r.w.spot, b = a.add(r.w.dir.scale(r.w.reach));
        WeaponFx.send(lvl, a, WeaponFx.RAY, r.w.arm, 0, a, b, 1);
        scene(sp, r, 3, a, r.w.dir, 0, r.w.reach, b);
        sound(sp, a.lerp(b, 0.5), OhmSounds.RESONANCE_CUT.get(), 0.9f, 1.25f);
        for (LivingEntity e : Spells.along(sp, a, b, 0.8)) wound(sp, r, e, 4, 16, Vec3.ZERO, 0); // quem está nas duas leva as duas
    }

    // ------------------------------------------------------------------ Lança · Roda da haste
    /** Rente ao chão, da direita para a esquerda em três ticks: derruba o passo de quem cercou. */
    private static void wheel(ServerPlayer sp, ServerLevel lvl, Run r, int k) {
        double from = 1.75 - k * 1.17, to = from - 1.17;
        if (k == 0) {
            WeaponFx.send(lvl, sp.position(), WeaponFx.ARC, r.w.arm, 0, sp.position().add(0, 0.3, 0), r.dir, 3.2, 1.75, 0, 0);
            scene(sp, r, 2, sp.position(), r.dir, 0, 3.2, sp.position());
        }
        for (LivingEntity e : Spells.near(sp, sp.position(), 4.5)) {
            Vec3 to3 = flat(e.position().subtract(sp.position()));
            double gap = gap(sp.position(), e), ang = Math.atan2(to3.dot(r.right()), to3.dot(r.dir));
            if (gap > 3.2 || Math.abs(e.getY() - sp.getY()) > 1.6 || gap > 0.5 && (ang > from + 0.2 || ang < to - 0.2) || !sp.hasLineOfSight(e) || !r.once(e)) continue;
            wound(sp, r, e, 5, 14, r.right().scale(-1), 0.25);
            interrupt(e);
            if (!Spells.heavy(e)) Spells.bind(e, 0.5, 30);
        }
    }

    // ------------------------------------------------------------------ Dentes · Contracorrente
    /** O corpo volta pelo mesmo flanco. Quem já foi ferido na ida está virado para o lado errado e sente mais. */
    private static void undertow(ServerPlayer sp, ServerLevel lvl, Run r, int k) {
        if (k == 6) { WeaponFx.send(lvl, sp.position(), WeaponFx.CROSS, r.w.arm, 0, sp.position().add(0, 0.8, 0), sp.position().distanceToSqr(r.from) > 0.04 ? flat(sp.position().subtract(r.from)) : r.dir.scale(-1)); scene(sp, r, 2, sp.position(), flat(sp.position().subtract(r.from)), 0, 1.7, r.from); }
        for (LivingEntity e : Spells.near(sp, sp.position(), 3.2)) {
            if (gap(sp.position(), e) > 1.7 || Math.abs(e.getY() - sp.getY()) > 2 || !sp.hasLineOfSight(e) || !r.once(e)) continue;
            boolean caught = r.marked.contains(e.getId());
            wound(sp, r, e, caught ? 6.4 : 4, caught ? 16 : 10, Vec3.ZERO, 0);
            sound(sp, e.position(), OhmSounds.BLADES_CROSS.get(), 0.9f, caught ? 1.15f : 1f);
        }
    }

    // ------------------------------------------------------------------ Marreta · Arrancar o sino
    /** A cabeça sai do chão e a terra se abre em linha, um bloco por tick. Vai longe e é estreita: pede direção. */
    private static void uproot(ServerPlayer sp, ServerLevel lvl, Run r, int k) {
        if (k == 0) {
            r.at = ground(lvl, r.from.add(r.dir.scale(1.2)));
            WeaponFx.send(lvl, r.at, WeaponFx.BAND, r.w.arm, 0, r.at, r.dir, 5.0, 1.1, 14);
            scene(sp, r, 2, r.at, r.dir, 5, 5.0, r.at.add(r.dir.scale(5)));
        } else {
            Vec3 next = r.at.add(r.dir);
            if (Spells.wall(sp, r.at.add(0, 0.9, 0), next.add(0, 0.9, 0)).distanceToSqr(next.add(0, 0.9, 0)) > 0.01) { r.spots.add(next); return; } // a parede segura a fenda
            if (!r.spots.isEmpty()) return;
            r.at = ground(lvl, next);
        }
        for (LivingEntity e : Spells.near(sp, r.at, 3)) {
            if (gap(r.at, e) > 1.1 || Math.abs(e.getY() - r.at.y) > 1.6 || !r.once(e)) continue;
            if (wound(sp, r, e, 8, 24, r.dir, 0.1)) lift(e, 0.55);
            interrupt(e);
        }
    }

    // ------------------------------------------------------------------ Farol · Varredura
    /** O feixe gira da direita para a esquerda em sete ticks: alcança todos na frente, um de cada vez, e os deixa à vista. */
    private static void lamp(ServerPlayer sp, ServerLevel lvl, Run r, int k) {
        Vec3 a = sp.getEyePosition().add(0, -0.35, 0);
        double had = 0.96 - 1.92 * Math.max(0, k - 1) / 7, ang = 0.96 - 1.92 * k / 7;
        if (k == 0) scene(sp, r, 2, sp.position(), r.dir, 7, 4.2, a);
        Vec3 d = turn(r.dir, ang), b = Spells.wall(sp, a, a.add(d.scale(4.2)));
        if (k % 3 == 0) WeaponFx.send(lvl, a, WeaponFx.RAY, r.w.arm, 0, a, b, k == 3 ? 1 : 0);
        for (LivingEntity e : Spells.near(sp, sp.position(), 5.5)) {
            Vec3 to = flat(e.position().subtract(sp.position()));
            double g = gap(sp.position(), e), w = Math.atan2(to.dot(r.right()), to.dot(r.dir));
            if (g > 4.2 || Math.abs(e.getY() - sp.getY()) > 2.2 || w > had + 0.15 || w < ang - 0.15 || !sp.hasLineOfSight(e) || !r.once(e)) continue;
            wound(sp, r, e, 6, 14, d, 0.2);
            e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false));
        }
    }

    // ------------------------------------------------------------------ Horizonte · Trocar de margem
    /** Atravessa o inimigo e guarda a lâmina; o corte só se abre depois, atrás do jogador. */
    private static void cross(ServerPlayer sp, ServerLevel lvl, Run r, int k) {
        if (k <= 5) {
            Vec3 a = r.from.add(0, 0.9, 0), b = sp.position().add(0, 0.9, 0);
            for (LivingEntity e : Spells.along(sp, a, b.add(r.dir.scale(0.5)), 0.5)) if (r.once(e)) wound(sp, r, e, 4, 8, Vec3.ZERO, 0);
            if (k == 4) scene(sp, r, 2, r.from, r.dir, 8, Math.max(1.5, r.from.distanceTo(sp.position())), sp.position());
            return;
        }
        if (k != 13) return;
        int n = 0;
        for (int id : r.struck) {
            if (!(lvl.getEntity(id) instanceof LivingEntity e) || !e.isAlive()) continue;
            Vec3 c = e.getBoundingBox().getCenter();
            WeaponFx.send(lvl, c, WeaponFx.CROSS, r.w.arm, 0, c, r.dir);
            scene(sp, r, 3, c, r.dir, 0, 1.4, c);
            wound(sp, r, e, 5, 14, Vec3.ZERO, 0);
            if (n++ == 0) sound(sp, c, OhmSounds.extra("corte22_linha"), 1f, 1.1f);
        }
    }

    // ------------------------------------------------------------------ Vigília · Soltar a vela
    /** A guarda vira ataque: quanto mais tempo a luz esperou, mais larga e mais forte ela sai. Quem solta fica sem guarda. */
    private static void candle(ServerPlayer sp, ServerLevel lvl, Run r, int k) {
        double half = 0.8 + 0.7 * r.light;
        if (k == 0) {
            r.at = r.from.add(0, 1, 0);
            WeaponFx.send(lvl, r.at, WeaponFx.ARC, r.w.arm, 0, r.at, r.dir, 2.4 + r.light, 0.8, 0, 0);
            scene(sp, r, 2, r.from, r.dir, 6, 5.5, new Vec3(half, r.light, 0));
        }
        Vec3 next = Spells.wall(sp, r.at, r.at.add(r.dir.scale(1.1)));
        for (LivingEntity e : Spells.along(sp, r.at, next, half - 0.2)) if (r.once(e)) wound(sp, r, e, 5 + 5 * r.light, 12 + 16 * r.light, r.dir, 0.3);
        r.at = next;
    }

    // ------------------------------------------------------------------ Costela · Represa
    /** Empurra a frente inteira. Quem bate numa parede, ou é pesado demais para sair do lugar, recebe a água toda. */
    private static void dam(ServerPlayer sp, ServerLevel lvl, Run r, int k) {
        if (k == 0) {
            WeaponFx.send(lvl, r.from, WeaponFx.BAND, r.w.arm, 0, sp.position(), r.dir, 3.4, 1.6, 12);
            scene(sp, r, 2, sp.position(), r.dir, 0, 3.4, sp.position());
            for (LivingEntity e : Spells.near(sp, sp.position(), 5.5)) {
                Vec3 to = e.position().subtract(sp.position());
                double half = e.getBbWidth() / 2, along = to.dot(r.dir);
                if (along < -0.3 || along > 3.4 + half || Math.abs(to.dot(r.right())) > 1.6 + half || Math.abs(to.y) > 2 || !sp.hasLineOfSight(e)) continue;
                wound(sp, r, e, 5, 12, r.dir, 1.3);
                interrupt(e);
                if (Spells.heavy(e)) burst(sp, r, e); else r.marked.add(-1 - e.getId());
            }
            return;
        }
        for (int id : new ArrayList<>(r.marked)) if (id < 0 && lvl.getEntity(-1 - id) instanceof LivingEntity e && e.isAlive() && k > 1 && (e.horizontalCollision || stuck(e, r.dir))) { r.marked.remove(id); burst(sp, r, e); }
    }

    /** Uma parede logo atrás de quem foi empurrado: criatura não avisa a própria colisão quando quem a move é o impulso. */
    private static boolean stuck(LivingEntity e, Vec3 d) {
        Vec3 a = e.position().add(0, Math.min(1, e.getBbHeight() / 2), 0);
        return e.level().clip(new ClipContext(a, a.add(d.scale(e.getBbWidth() / 2 + 0.25)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e)).getType() != net.minecraft.world.phys.HitResult.Type.MISS;
    }

    private static void burst(ServerPlayer sp, Run r, LivingEntity e) {
        Vec3 c = e.getBoundingBox().getCenter();
        scene(sp, r, 3, c, r.dir, 0, Math.max(1.2, e.getBbWidth()), c);
        sound(sp, c, OhmSounds.extra("colosso_peso"), 1f, 1.1f);
        wound(sp, r, e, 5, 26, Vec3.ZERO, 0);
    }

    // ------------------------------------------------------------------ Lua · Colheita
    /** O aro juntou; a ponta desce no meio de quem veio. Cada inimigo recolhido, até três, pesa no golpe. */
    private static void harvest(ServerPlayer sp, Run r) {
        int n = Math.min(3, r.marked.size());
        scene(sp, r, 2, sp.position(), r.dir, n, 2.8, sp.position().add(r.dir.scale(1.8)));
        WeaponFx.send(sp.serverLevel(), sp.position(), WeaponFx.CONE, r.w.arm, 0, sp.position().add(0, 0.6, 0), r.dir, 2.8, 0.5);
        for (LivingEntity e : front(sp, r, 2.8, 0.6)) wound(sp, r, e, 5 + 2 * n, 12 + 6 * n, r.dir.scale(-1), 0.2);
    }

    // ------------------------------------------------------------------ Punhos · Três marteladas
    /** Cada soco abre a janela do próximo. Só a terceira pesa: parar no meio é perder o preço das duas. */
    private static void hammer(ServerPlayer sp, Run r) {
        boolean last = r.w.stage == 2;
        scene(sp, r, 2, sp.position(), r.dir, 0, 1.9, sp.position().add(r.dir.scale(1.4)));
        WeaponFx.send(sp.serverLevel(), sp.position(), WeaponFx.PRESS, r.w.arm, 0, sp.position().add(r.dir.scale(1.4)).add(0, last ? 0.5 : 1.1, 0), r.dir, last ? 1 : 0);
        for (LivingEntity e : front(sp, r, 1.9, 0.9)) {
            if (!wound(sp, r, e, last ? 8 : 3.5, last ? 28 : 10, r.dir, last ? 0.2 : 0.05) || !last) continue;
            lift(e, 0.45);
            interrupt(e);
        }
        if (last) { sound(sp, sp.position(), OhmSounds.extra("prensa"), 1f, 0.9f); return; }
        open(sp, new Window(sp, r.w.arm, 3, 18, LEAD_FIST, r.w.stage + 1, r.dir, sp.position(), 1.9, 1, -1, false));
    }

    // ------------------------------------------------------------------ Arco · Rasgo
    /** A flecha volta para a mão: abre de novo quem ela furou, puxa os leves e corta quem estiver no caminho. */
    private static void tear(ServerPlayer sp, ServerLevel lvl, Run r) {
        if (!(lvl.getEntity(r.w.target) instanceof LivingEntity e) || !e.isAlive()) return;
        Vec3 a = e.getBoundingBox().getCenter(), b = sp.getEyePosition().add(0, -0.4, 0), d = b.subtract(a);
        WeaponFx.send(lvl, a, WeaponFx.RAY, r.w.arm, 0, a, b, 1);
        scene(sp, r, 2, a, d.normalize(), 0, d.length(), b);
        sound(sp, a, OhmSounds.extra("arco_fenda"), 1f, 0.8f);
        r.once(e);
        wound(sp, r, e, 4, 22, d, 0.7);
        interrupt(e);
        for (LivingEntity o : Spells.along(sp, a, b, 0.4)) if (r.once(o)) wound(sp, r, o, 3, 8, d, 0.1);
    }

    // ------------------------------------------------------------------ Cajado · Estilhaço
    /** O fim do feixe se parte: um raio para cada um dos mais próximos dele, começando por quem ainda não foi tocado. */
    private static void splinter(ServerPlayer sp, ServerLevel lvl, Run r) {
        Vec3 a = r.w.spot;
        List<LivingEntity> l = new ArrayList<>(Spells.near(sp, a, 6));
        l.removeIf(e -> e.getBoundingBox().getCenter().distanceTo(a) > 6 + e.getBbWidth() / 2 || !Spells.clear(sp, a, e));
        l.sort(Comparator.comparing((LivingEntity e) -> r.marked.contains(e.getId())).thenComparingDouble(e -> e.distanceToSqr(a)));
        sound(sp, a, OhmSounds.spell(l.isEmpty() ? "prisma_dissipa" : "prisma_feixe"), 1f, 1.25f);
        scene(sp, r, 2, a, r.dir, 0, 1.2, a);
        int n = 0;
        for (LivingEntity e : l) {
            if (n >= (r.beat ? 5 : 3)) break;
            Vec3 b = e.getBoundingBox().getCenter(), d = b.subtract(a);
            SpellFx.send(lvl, a, SpellFx.BEAM, SpellFx.next(), a, b, b, 0);
            SpellFx.send(lvl, b, SpellFx.SHARD, SpellFx.next(), b, Math.min(1.8, 0.8 + 0.3 * e.getBbWidth()));
            if (n++ < 3) sound(sp, b, OhmSounds.spell("prisma_contato"), 0.9f, 1.1f + 0.08f * n);
            wound(sp, r, e, 5, 12, d, 0.2);
        }
    }

    // ------------------------------------------------------------------ Grimório · Puxar a margem
    /** O papel se enruga e traz para o meio do selo quem ainda estava fora. Quase não fere: quem fere é o selo, com mais gente dentro. */
    private static void pull(ServerPlayer sp, ServerLevel lvl, Run r) {
        Vec3 at = r.w.spot;
        double wide = r.w.reach + (r.beat ? 3.4 : 2.6);
        scene(sp, r, 2, at, r.dir, 0, wide, at);
        SpellFx.send(lvl, at, SpellFx.FADE, SpellFx.next(), at.add(0, 0.3, 0), 1);
        sound(sp, at, OhmSounds.spell("folha_solta"), 1.2f, 0.7f);
        for (LivingEntity e : Spells.near(sp, at, wide + 1)) {
            Vec3 to = at.subtract(e.position()).multiply(1, 0, 1);
            if (to.length() > wide + e.getBbWidth() / 2 || Math.abs(e.getY() - at.y) > 2.5) continue;
            double k = Math.min(1.1, 0.12 + to.length() * 0.30);
            wound(sp, r, e, 2, Spells.heavy(e) ? 18 : 8, to, k);
            interrupt(e);
        }
    }

    // ------------------------------------------------------------------ Lanterna · Última badalada
    /** Troca o resto da proteção por uma batida para fora. */
    private static void toll(ServerPlayer sp, ServerLevel lvl, Run r) {
        Vec3 at = r.w.spot;
        if (!Spells.sheltering(sp)) return; // o abrigo acabou no caminho da mão
        Spells.unshelter(sp);
        double wide = r.w.reach + 1.2;
        WeaponFx.send(lvl, at, WeaponFx.ECHO, r.w.arm, 0, at, wide);
        scene(sp, r, 2, at, r.dir, 0, wide, at);
        sound(sp, at, net.minecraft.sounds.SoundEvents.BELL_BLOCK, 1.4f, 0.55f);
        sound(sp, at, net.minecraft.sounds.SoundEvents.BELL_RESONATE, 0.9f, 0.9f);
        for (LivingEntity e : Spells.near(sp, at, wide + 1)) {
            if (gap(at, e) > wide || Math.abs(e.getY() - at.y) > 2.5) continue;
            wound(sp, r, e, 4, 18, e.position().subtract(at), 1.0);
            interrupt(e);
        }
        Vigor.restore(sp, 6);
    }

    // ------------------------------------------------------------------ comum
    private static boolean wound(ServerPlayer sp, Run r, LivingEntity e, double damage, double posture, Vec3 way, double push) {
        boolean in = Spells.wound(sp, e, r.hurt(damage), r.bar(posture), way, push);
        if (in && !Spells.wields(r.w.arm)) sound(sp, e.position(), OhmSounds.impact(r.w.arm.preset()), 0.9f, 1f);
        return in;
    }

    private static void interrupt(LivingEntity e) { if (e instanceof Poised p) p.interrupt(); }

    private static void lift(LivingEntity e, double up) {
        double k = up * (1 - e.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE));
        if (k < 0.1) return;
        Vec3 v = e.getDeltaMovement();
        e.setDeltaMovement(v.x, Math.max(v.y, k), v.z);
        e.hurtMarked = true;
    }

    /** Inimigos à frente, até {@code reach} do corpo e a {@code half} radianos do olhar; quem está colado conta sempre. */
    private static List<LivingEntity> front(ServerPlayer sp, Run r, double reach, double half) {
        List<LivingEntity> l = new ArrayList<>(Spells.near(sp, sp.position(), reach + 1.5));
        l.removeIf(e -> {
            Vec3 to = flat(e.position().subtract(sp.position()));
            double g = gap(sp.position(), e);
            return g > reach || Math.abs(e.getY() - sp.getY()) > 2.4 || g > 0.4 && Math.acos(Math.max(-1, Math.min(1, to.dot(r.dir)))) > half + 0.15 || !sp.hasLineOfSight(e);
        });
        return l;
    }

    private static double gap(Vec3 at, LivingEntity e) { return e.position().subtract(at).multiply(1, 0, 1).length() - e.getBbWidth() / 2; }
    private static Vec3 flat(Vec3 v) { Vec3 f = new Vec3(v.x, 0, v.z); return f.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : f.normalize(); }
    /** Gira para a direita do gesto quando {@code a} é positivo. */
    private static Vec3 turn(Vec3 d, double a) { return d.scale(Math.cos(a)).add(new Vec3(-d.z, 0, d.x).scale(Math.sin(a))); }

    private static Vec3 ground(ServerLevel lvl, Vec3 p) {
        return lvl.clip(new ClipContext(p.add(0, 1.2, 0), p.add(0, -2, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())).getLocation().add(0, 0.05, 0);
    }

    private static void sound(ServerPlayer sp, Vec3 at, SoundEvent s, float volume, float pitch) { sp.serverLevel().playSound(null, at.x, at.y, at.z, s, SoundSource.PLAYERS, volume, pitch); }

    private static void scene(ServerPlayer sp, Run r, int phase, Vec3 at, Vec3 dir, int ticks, double reach, Vec3 to) { scene(sp, r.w.arm, phase, at, dir, ticks, reach, r.w.stage + (r.beat ? 10 : 0), to); }
    /** Fases: 0 a janela abriu, 1 preparo, 2 contato, 3 segundo contato. {@code act}: soco dos Punhos (0 a 2), mais 10 se saiu no compasso. */
    private static void scene(ServerPlayer sp, Arms.Profile arm, int phase, Vec3 at, Vec3 dir, int ticks, double reach, int act, Vec3 to) {
        Object[] data = {sp.getId(), at, dir, phase, ticks, reach, act, to};
        if (phase == 0) WeaponFx.tell(sp, WeaponFx.ENCORE, arm, 0, data); // a hora de apertar só interessa a quem aperta
        else WeaponFx.send(sp.serverLevel(), at, WeaponFx.ENCORE, arm, 0, data);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        cancel(sp);
        told.removeIf(s -> s.startsWith(sp.getUUID().toString()));
    }
}
