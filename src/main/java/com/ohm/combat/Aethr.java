package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.compat.EpicFightServer;
import com.ohm.net.Payloads;
import com.ohm.progress.Family;
import com.ohm.registry.OhmSounds;
import com.ohm.yard.Arena;
import com.ohm.yard.Yard;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Aethr, a primeira Manifestação (0.10.4, orientação 026). Só na Arena do Criador: escolher aqui não toca a campanha, e a decisão
 * permanente continua em Elar (Q06). Nada disto vai para o save.
 *
 * <p>Cada habilidade tem dois tempos. O primeiro toque prepara e cobra a {@link Energy}; o segundo age, sem cobrar de novo. O que
 * cada uma faz depende da arma: {@link Bow} pergunta por {@link #axis} e {@link #fall}, o corpo a corpo passa por {@link #swung}.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Aethr {
    /** Energia, recarga e janela da segunda ordem de cada habilidade (Desvio de Eixo, Peso Suspenso, Ponto de Retorno). */
    public static final int[] COST = {10, 12, 22}, COOL = {100, 180, 440}, WINDOW = {80, 40, 100};
    /** Quanto a massa devolvida espera pelo golpe. */
    private static final int HEAVY = 60, CURVE = 5;
    private static final double FAR = 14;
    private static final int AXIS_MARK = -300_000_000, WEIGHT_MARK = -310_000_000, ANCHOR_MARK = -320_000_000;
    private static final ResourceLocation LIGHT = OhmMod.id("aethr_leve");

    private static final class State {
        final int[] ready = new int[3], until = {-1, -1, -1};
        int heavy = -1, side = 1, curve, beamAt = -1000, sent = -1;
        Vec3 anchor, ahead, beam;
        Arms.Profile arm;
        ResourceKey<Level> dim;
        boolean open(int k, int now) { return until[k] >= now; }
        boolean any(int now) { return open(0, now) || open(1, now) || open(2, now) || heavy >= now || curve > 0; }
    }

    private static final Map<UUID, State> states = new HashMap<>();

    private Aethr() {}

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }
    /** Onde se pode experimentar: só o criador, só dentro da sala. */
    private static boolean here(ServerPlayer sp) { return Yard.in(sp) && Arena.creator(sp); }
    private static boolean quiet(ServerPlayer sp) { return Spells.wields(Arms.of(sp.getMainHandItem())); } // catalisador: o áudio dele não muda

    /** Escolher (1) ou limpar (0) a Manifestação de teste. */
    public static void choose(ServerPlayer sp, int what) {
        if (what == 1 && here(sp)) {
            states.computeIfAbsent(sp.getUUID(), k -> new State());
            sync(sp);
            Journey.say(sp, 1, "", "ohm.dica.aethr.escolhida");
        } else forget(sp);
    }

    /** O que a fita do golpe mostra: 0 nada, 1 eixo, 2 leve, 3 massa devolvida. */
    static int shape(ServerPlayer sp) {
        State s = states.get(sp.getUUID());
        if (s == null) return 0;
        int n = now(sp);
        return s.heavy >= n ? 3 : s.open(1, n) ? 2 : s.open(0, n) || s.curve > 0 ? 1 : 0;
    }

    /** Teclas 1 a 3. Bits 2 e 3: lado pedido pela tecla de movimento (1 esquerda, 2 direita). */
    public static void press(ServerPlayer sp, int arg) {
        State s = states.get(sp.getUUID());
        int k = (arg & 3) - 1, side = arg >> 2 & 3, n = now(sp);
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (s == null || k < 0 || arm == null || !here(sp) || !sp.isAlive() || !Field.allowed(sp) || com.ohm.campaign.Talk.busy(sp) || Support.active(sp)) return;
        if (k == 0 && Bow.bend(sp)) { sync(sp); return; }
        if (k == 0 && s.open(0, n)) {
            if (!Bow.knee(sp)) { s.side = side == 1 ? -1 : side == 2 ? 1 : -s.side; mark(sp, s, 0); }
            sync(sp);
            return;
        }
        if (k == 1 && s.open(1, n)) { weigh(sp, s); return; }
        if (k == 2 && s.open(2, n)) { back(sp, s); return; }
        if (n < s.ready[k]) return;
        if (k == 2 && (!sp.onGround() || sp.isInWater())) { Journey.say(sp, 1, "", "ohm.dica.aethr.chao"); return; }
        if (!Energy.spend(sp, COST[k])) { Journey.say(sp, 1, "", "ohm.dica.feitico.sem_energia"); return; }
        s.ready[k] = n + COOL[k];
        s.until[k] = n + WINDOW[k];
        s.arm = arm;
        s.dim = sp.level().dimension();
        switch (k) {
            case 0 -> { s.side = side == 1 ? -1 : 1; sound(sp, "aethr_eixo", 0.5f, 1.35f); }
            case 1 -> {
                s.heavy = -1;
                part(sp, Attributes.MOVEMENT_SPEED, 0.2);
                part(sp, Attributes.GRAVITY, -0.4);
                sound(sp, "aethr_peso", 0.4f, 1.6f);
            }
            default -> { s.anchor = sp.position(); sound(sp, "aethr_ancora", 0.9f, 1f); }
        }
        mark(sp, s, k);
        sync(sp);
    }

    private static void mark(ServerPlayer sp, State s, int k) {
        ServerLevel l = sp.serverLevel();
        int left = Math.max(1, s.until[k] - now(sp));
        switch (k) {
            case 0 -> WeaponFx.mark(l, sp.position(), WeaponFx.AXIS, s.arm, s.side, AXIS_MARK - sp.getId(), sp.getId(), 0, sp.position().add(0, 1.1, 0), left);
            case 1 -> WeaponFx.mark(l, sp.position(), WeaponFx.WEIGHT, s.arm, 0, WEIGHT_MARK - sp.getId(), sp.getId(), 0, left);
            default -> WeaponFx.mark(l, s.anchor, WeaponFx.ANCHOR, s.arm, 0, ANCHOR_MARK - sp.getId(), sp.getId(), s.anchor, left);
        }
    }

    // ------------------------------------------------------------------ 1 · Desvio de Eixo
    /** A flecha que sai agora leva o eixo? Gasta o preparo. */
    static boolean axis(ServerPlayer sp) {
        State s = states.get(sp.getUUID());
        if (s == null || !s.open(0, now(sp))) return false;
        shut(sp, s, 0);
        sync(sp);
        return true;
    }

    /** O caminho dobrou em {@code at}: losango no vértice e o estalo de vidro. */
    static void bent(ServerPlayer sp, Vec3 at) {
        WeaponFx.send(sp.serverLevel(), at, WeaponFx.AXIS, Arms.of(sp.getMainHandItem()), 0, sp.getId(), 1, at, 14);
        if (!quiet(sp)) sp.serverLevel().playSound(null, at.x, at.y, at.z, OhmSounds.extra("aethr_eixo"), SoundSource.PLAYERS, 0.9f, 1f);
        sync(sp);
    }

    /** Começou um golpe básico: com o eixo preparado, o primeiro passo sai para o lado escolhido e volta à linha. */
    static void swung(ServerPlayer sp) {
        State s = states.get(sp.getUUID());
        if (s == null || !s.open(0, now(sp)) || Bow.wields(Arms.of(sp.getMainHandItem()))) return;
        shut(sp, s, 0);
        s.curve = CURVE;
        s.ahead = Vec3.directionFromRotation(0, sp.getYRot());
        bent(sp, sp.position().add(0, 0.9, 0));
    }

    private static void curve(ServerPlayer sp, State s) {
        double a = Math.toRadians(70.0 * s.curve / CURVE); // começa quase de lado e fecha na frente
        Vec3 way = s.ahead.scale(Math.cos(a)).add(Spells.right(s.ahead).scale(Math.sin(a) * s.side));
        s.curve--;
        double free = Bow.room(sp, way, 0.75);
        if (free < 0.25) { s.curve = 0; return; }
        sp.setDeltaMovement(way.x * 0.34, sp.getDeltaMovement().y, way.z * 0.34);
        sp.hurtMarked = true;
    }

    // ------------------------------------------------------------------ 2 · Peso Suspenso
    private static void weigh(ServerPlayer sp, State s) {
        s.until[1] = -1;
        lighten(sp);
        s.heavy = now(sp) + HEAVY;
        WeaponFx.mark(sp.serverLevel(), sp.position(), WeaponFx.WEIGHT, s.arm, 0, WEIGHT_MARK - sp.getId(), sp.getId(), 0, HEAVY); // as pedras esperam no alto; caem no contato
        sync(sp);
    }

    /** A massa cai agora? Gasta o que estava devolvido e mostra a queda. Verdadeiro se havia. */
    static boolean fall(ServerPlayer sp) {
        State s = states.get(sp.getUUID());
        if (s == null || s.heavy < now(sp)) return false;
        s.heavy = -1;
        WeaponFx.mark(sp.serverLevel(), sp.position(), WeaponFx.WEIGHT, s.arm, 0, WEIGHT_MARK - sp.getId(), sp.getId(), 1, 14);
        sound(sp, "aethr_peso", 1f, 1f);
        sync(sp);
        return true;
    }

    /** Alvos do mesmo contato: a queda é uma, e vale para todos os que o golpe pegou neste tick. */
    private static final Map<UUID, Integer> falling = new HashMap<>();

    @SubscribeEvent
    public static void hurt(LivingDamageEvent.Post event) {
        if (states.isEmpty() || event.getNewDamage() <= 0 || !(event.getSource().getDirectEntity() instanceof ServerPlayer sp) || Bow.landing()) return;
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (arm == null || Technique.striking(sp) && !Spells.wields(arm)) return; // o G já tem a própria forma
        boolean first = fall(sp);
        if (first) falling.put(sp.getUUID(), now(sp));
        if (falling.getOrDefault(sp.getUUID(), -1) != now(sp)) return;
        Family f = arm.family();
        boolean big = f == Family.MARTELO || f == Family.MONTANTE;
        if (first && big) Bow.slowFor(sp, 14); // a volta do corpo paga a concentração
        LivingEntity e = event.getEntity();
        if (e instanceof Poised p) p.addPosture(big ? 16 : f == Family.FOICE ? 10 : 7);
        if (f == Family.FOICE) e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 16, 2, false, false));
    }

    private static void part(ServerPlayer sp, net.minecraft.core.Holder<Attribute> at, double by) {
        var a = sp.getAttribute(at);
        if (a == null) return;
        if (by == 0) a.removeModifier(LIGHT);
        else a.addOrUpdateTransientModifier(new AttributeModifier(LIGHT, by, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    private static void lighten(ServerPlayer sp) { part(sp, Attributes.MOVEMENT_SPEED, 0); part(sp, Attributes.GRAVITY, 0); }

    // ------------------------------------------------------------------ 3 · Ponto de Retorno
    /** O último feixe do cajado, para o retorno reconduzir. */
    static void beam(ServerPlayer sp, Vec3 end) {
        State s = states.get(sp.getUUID());
        if (s != null) { s.beam = end; s.beamAt = now(sp); }
    }

    private static void back(ServerPlayer sp, State s) {
        Vec3 from = sp.position(), to = s.anchor;
        ServerLevel l = sp.serverLevel();
        Vec3 broken = from.distanceTo(to) > FAR ? from : rupture(sp, from, to);
        if (broken != null) { // a âncora continua: basta liberar a rota
            Journey.say(sp, 1, "", "ohm.dica.aethr.rompido");
            WeaponFx.send(l, broken, WeaponFx.AXIS, s.arm, 0, sp.getId(), 1, broken.add(0, 1, 0), 12);
            return;
        }
        shut(sp, s, 2);
        Vec3 waist = new Vec3(0, 0.95, 0), a = from.add(waist), b = to.add(waist);
        Bow.cancel(sp);
        sp.teleportTo(to.x, to.y, to.z);
        sp.fallDistance = 0;
        WeaponFx.send(l, b, WeaponFx.RETURN, s.arm, 0, a, b);
        sound(sp, "aethr_retorno", 1f, 1f);
        if (s.arm.art() == Arms.Art.PRISMA) {
            if (s.beam != null && now(sp) - s.beamAt <= 200) Spells.again(sp, s.beam);
        } else {
            Vec3 way = b.subtract(a);
            for (LivingEntity e : Spells.along(sp, a, b, 0.5)) Spells.wound(sp, e, 5f, 12f, way, 0.1);
        }
        sync(sp);
    }

    /** Onde o fio se parte entre os dois pontos (parede ou falta de chão), ou null se a rota está livre. */
    private static Vec3 rupture(ServerPlayer sp, Vec3 a, Vec3 b) {
        int n = Math.max(1, (int) Math.ceil(a.distanceTo(b) / 0.35));
        for (int i = 1; i <= n; i++) {
            Vec3 p = a.lerp(b, i / (double) n), off = p.subtract(a);
            var box = sp.getBoundingBox().move(off).deflate(0.05);
            boolean free = sp.level().noCollision(sp, box) || i < n && sp.level().noCollision(sp, box.move(0, 0.6, 0)); // um degrau não parte o fio
            if (!free || Spells.wall(sp, p.add(0, 0.8, 0), p.add(0, -2.4, 0)).y <= p.y - 2.39) return p;
        }
        return null;
    }

    // ------------------------------------------------------------------ andamento
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (states.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp)) return;
        State s = states.get(sp.getUUID());
        if (s == null) return;
        int n = now(sp);
        if (!here(sp)) { forget(sp); return; }
        if (s.any(n) && (!sp.isAlive() || sp.level().dimension() != s.dim || !Support.active(sp) && Arms.of(sp.getMainHandItem()) != s.arm)) { drop(sp); return; }
        if (s.curve > 0) curve(sp, s);
        if (Bow.active(sp) && s.open(0, n)) s.until[0] = Math.max(s.until[0], n + 4); // a corda puxada segura o preparo
        for (int k = 0; k < 3; k++) if (s.until[k] == n - 1) {
            s.until[k] = -1;
            if (k == 1) { lighten(sp); WeaponFx.end(sp.serverLevel(), sp.position(), WEIGHT_MARK - sp.getId()); }
            sync(sp);
        }
        if (s.heavy == n - 1) { s.heavy = -1; WeaponFx.end(sp.serverLevel(), sp.position(), WEIGHT_MARK - sp.getId()); sync(sp); }
        int look = (Bow.bendable(sp) ? 1 : 0);
        if (look != s.sent) { s.sent = look; sync(sp); }
    }

    private static void shut(ServerPlayer sp, State s, int k) {
        s.until[k] = -1;
        WeaponFx.end(sp.serverLevel(), sp.position(), (k == 0 ? AXIS_MARK : k == 1 ? WEIGHT_MARK : ANCHOR_MARK) - sp.getId());
    }

    /** Encerra o que está ativo; a escolha e as recargas ficam (morte, troca de arma, fim do exercício). */
    public static void drop(ServerPlayer sp) {
        State s = states.get(sp.getUUID());
        if (s == null) return;
        for (int k = 0; k < 3; k++) shut(sp, s, k);
        s.heavy = -1;
        s.curve = 0;
        s.beam = null;
        s.anchor = null;
        lighten(sp);
        sync(sp);
    }

    /** Sai da Arena, limpa a escolha ou o jogo: some tudo. */
    private static void forget(ServerPlayer sp) {
        if (!states.containsKey(sp.getUUID())) return;
        drop(sp);
        states.remove(sp.getUUID());
        falling.remove(sp.getUUID());
        sync(sp);
    }

    /** Recargas e janelas em ticks que faltam; o cliente conta dali. */
    private static void sync(ServerPlayer sp) {
        State s = states.get(sp.getUUID());
        CompoundTag t = new CompoundTag();
        t.putBoolean("on", s != null);
        if (s != null) {
            int n = now(sp);
            int[] cool = new int[3], open = new int[3];
            for (int k = 0; k < 3; k++) { cool[k] = Math.max(0, s.ready[k] - n); open[k] = Math.max(0, s.until[k] - n); }
            if (Bow.bendable(sp)) open[0] = Math.max(open[0], 20);
            t.putIntArray("cool", cool);
            t.putIntArray("open", open);
            t.putInt("heavy", Math.max(0, s.heavy - n));
        }
        PacketDistributor.sendToPlayer(sp, new Payloads.State("aethr", t));
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        lighten(sp);
        states.remove(sp.getUUID());
        falling.remove(sp.getUUID());
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { states.clear(); falling.clear(); }

    private static void sound(ServerPlayer sp, String name, float volume, float pitch) {
        if (quiet(sp)) return;
        SoundEvent s = OhmSounds.extra(name);
        sp.serverLevel().playSound(null, sp.getX(), sp.getY(), sp.getZ(), s, SoundSource.PLAYERS, volume, pitch);
    }
}
