package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.combat.Powers.Power;
import com.ohm.compat.EpicFightServer;
import com.ohm.net.Payloads;
import com.ohm.registry.OhmSounds;
import com.ohm.yard.Arena;
import com.ohm.yard.Lab;
import com.ohm.yard.Yard;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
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
 * Manifestação de treino (0.10.5, orientação 027): uma por jogador, só na Arena do Criador. Escolher aqui não toca a campanha; a
 * decisão permanente continua em Elar (Q06) e nada disto vai para o save.
 *
 * <p>Esta classe guarda o que as três têm em comum: a escolha, a reserva própria ({@link Powers#RESERVE}), as recargas, as janelas e
 * os avisos ao cliente. O que cada uma faz está no {@link Kit} dela, e os golpes por arma na tabela {@link Powers}.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Manifest {
    static final class State {
        Power power = Power.NENHUMA;
        /** Último tick em que cada janela vale; −1 fechada. */
        final int[] until = {-1, -1, -1};
        float reserve = Powers.RESERVE;
        int spentAt = -1000, sent = -1;
        /** Arma e dimensão de quando a habilidade começou: trocar encerra. */
        Arms.Profile arm;
        ResourceKey<Level> dim;
        // Aethr
        int heavy = -1, side = 1, curve, beamAt = -1000;
        Vec3 anchor, ahead, beam;
        // Orun
        int confirm = -1, friction = -1000, pulsed = -1000;
        double reach = 1;
        boolean wet;
        Vec3 front, frontDir;
        // Nhar
        String memory;
        boolean left;
        int form, bitten = -1000, checkAt = -1;
        Forms.Cast claw;
        // Resumo do encontro
        final int[] used = new int[3];
        int spent, reactions, refused;

        boolean open(int k, int now) { return until[k] >= now; }
        boolean any(int now) { return open(0, now) || open(1, now) || open(2, now) || heavy >= now || curve > 0; }
    }

    /** O que distingue uma Manifestação. {@code again} é a segunda ordem: verdadeiro se a tecla já fez o seu, sem novo custo. */
    interface Kit {
        boolean again(ServerPlayer sp, State s, int k, int side);
        /** Por que não dá para começar agora (chave do aviso), antes de cobrar; null se dá. */
        String refuse(ServerPlayer sp, State s, int k);
        void start(ServerPlayer sp, State s, int k, int side);
        default void tick(ServerPlayer sp, State s, int now) {}
        /** A janela {@code k} acabou, por qualquer motivo. */
        void shut(ServerPlayer sp, State s, int k);
        /** Começou um golpe básico corpo a corpo. */
        default void swung(ServerPlayer sp, State s) {}
        /** A arma, a flecha ou o feitiço tocou {@code e} (null: parede ou chão). */
        default void contact(ServerPlayer sp, State s, Vec3 at, LivingEntity e) {}
        /** Um golpe da habilidade {@code k} tocou {@code e}. */
        default void marked(ServerPlayer sp, State s, int k, LivingEntity e) {}
        default void defended(ServerPlayer sp, State s, Strikes.Result r, LivingEntity foe) {}
        /** Quanto do golpe passa (1: tudo). */
        default float guard(ServerPlayer sp, State s, LivingEntity foe, boolean common) { return 1; }
        /** O que a fita do golpe mostra (WeaponMarks). */
        int shape(State s, int now);
    }

    private static final Map<Power, Kit> KITS = Map.of(Power.AETHR, new Aethr(), Power.ORUN, new Orun(), Power.NHAR, new Nhar());
    private static final Map<UUID, State> states = new HashMap<>();
    /** Recargas por jogador, poder e habilidade: escolher outra Manifestação, ou nenhuma, não as apaga. */
    private static final Map<UUID, int[][]> cools = new HashMap<>();

    private Manifest() {}

    static int now(ServerPlayer sp) { return sp.server.getTickCount(); }
    /** Onde se pode experimentar: só o criador, só dentro da sala. */
    private static boolean here(ServerPlayer sp) { return Yard.in(sp) && Arena.creator(sp); }
    static State of(ServerPlayer sp) { return states.get(sp.getUUID()); }
    private static int[] ready(ServerPlayer sp, Power p) { return cools.computeIfAbsent(sp.getUUID(), k -> new int[Power.values().length][3])[p.ordinal()]; }

    // ------------------------------------------------------------------ escolha
    /** Escolher (ordinal de {@link Power}) ou limpar (0). As recargas e a reserva seguem como estavam. */
    public static void choose(ServerPlayer sp, int id) {
        Power p = Power.byId(id);
        if (p == Power.NENHUMA || !here(sp)) {
            if (p != Power.NENHUMA) Journey.say(sp, 1, "", "ohm.lab.so_arena");
            forget(sp);
            return;
        }
        State s = of(sp);
        if (s != null && s.power == p) { sync(sp); return; }
        if (s != null) drop(sp); else states.put(sp.getUUID(), s = new State());
        s.power = p;
        sync(sp);
    }

    /** O que a fita do golpe mostra: 0 nada; 1 eixo, 2 leve, 3 massa; 4 brasa; 5 garra, 6 predador. */
    static int shape(ServerPlayer sp) { State s = of(sp); return s == null ? 0 : KITS.get(s.power).shape(s, now(sp)); }

    /** Teclas 1 a 3. Bits 2 e 3: lado pedido pela tecla de movimento (1 esquerda, 2 direita). */
    public static void press(ServerPlayer sp, int arg) {
        State s = of(sp);
        int k = (arg & 3) - 1, side = arg >> 2 & 3, n = now(sp);
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (s == null || k < 0 || arm == null || !here(sp) || !sp.isAlive() || !Field.allowed(sp) || com.ohm.campaign.Talk.busy(sp) || Support.active(sp)) return;
        Kit kit = KITS.get(s.power);
        if (kit.again(sp, s, k, side)) { sync(sp); return; }
        if (n < ready(sp, s.power)[k]) return;
        int cost = Powers.cost(s.power, k);
        if (s.reserve < cost && !Lab.reserve(sp)) { s.refused++; com.ohm.yard.Report.refused(sp); Journey.say(sp, 1, "", "ohm.dica.poder.sem_reserva"); sync(sp); return; }
        String no = kit.refuse(sp, s, k);
        if (no != null) { Journey.say(sp, 1, "", no); return; }
        if (!Lab.reserve(sp)) s.reserve -= cost;
        s.spentAt = n;
        s.used[k]++;
        com.ohm.yard.Report.cast(sp);
        s.spent += cost;
        ready(sp, s.power)[k] = Lab.swift(sp) ? n + 6 : n + Powers.cool(s.power, k); // sem recarga ainda há o gesto
        s.arm = arm;
        s.dim = sp.level().dimension();
        if (Powers.window(s.power, k) > 0) s.until[k] = n + Powers.window(s.power, k);
        if (!Arms.scripted(sp) && !Bow.active(sp) && !Spells.active(sp)) EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/poder_" + s.power.id() + "_" + (k + 1));
        kit.start(sp, s, k, side);
        sync(sp);
    }

    // ------------------------------------------------------------------ o que o combate avisa
    static void swung(ServerPlayer sp) {
        State s = of(sp);
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (s == null || Bow.wields(arm) || Spells.wields(arm)) return; // estes agem no contato
        KITS.get(s.power).swung(sp, s);
    }

    /** Flecha e feitiço dizem onde chegaram; o corpo a corpo passa por {@link #hurt}. */
    static void touch(ServerPlayer sp, Vec3 at, LivingEntity e) {
        State s = of(sp);
        if (s != null && !Forms.striking()) KITS.get(s.power).contact(sp, s, at, e);
    }

    @SubscribeEvent
    public static void hurt(LivingDamageEvent.Post event) {
        if (states.isEmpty() || event.getNewDamage() <= 0 || Forms.striking() || !(event.getSource().getDirectEntity() instanceof ServerPlayer sp) || Bow.landing() || Technique.striking(sp)) return;
        touch(sp, event.getEntity().getBoundingBox().getCenter(), event.getEntity()); // o G já tem a própria forma
    }

    static void marked(ServerPlayer sp, Forms.Cast c, LivingEntity e) {
        State s = of(sp);
        if (s != null && s.power == c.power) KITS.get(s.power).marked(sp, s, c.k, e);
    }

    /** {@link Strikes#feedback}: a defesa já decidida. */
    static void defended(ServerPlayer sp, Strikes.Result r, LivingEntity foe) {
        State s = of(sp);
        if (s != null && foe != null) KITS.get(s.power).defended(sp, s, r, foe);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void guard(LivingDamageEvent.Pre event) {
        if (states.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp) || event.getNewDamage() <= 0) return;
        State s = of(sp);
        var src = event.getSource();
        if (s == null || !(src.getEntity() instanceof LivingEntity foe) || foe == sp) return;
        boolean common = !src.is(Strikes.AREA) && (!src.is(Strikes.PIERCING) || Spells.common(sp));
        event.setNewDamage(event.getNewDamage() * KITS.get(s.power).guard(sp, s, foe, common));
    }

    /** Verdadeiro uma vez se a massa do Aethr cai agora (a flecha sai mais pesada). */
    static boolean aethr(ServerPlayer sp) { State s = of(sp); return s != null && s.power == Power.AETHR; }

    /** Tendão de Caça na corda: a tensão sobe em dobro. */
    static boolean quick(ServerPlayer sp) { State s = of(sp); return s != null && s.power == Power.NHAR && s.open(0, now(sp)); }

    // ------------------------------------------------------------------ andamento
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (states.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp)) return;
        State s = of(sp);
        if (s == null) return;
        int n = now(sp);
        if (!here(sp)) { cools.remove(sp.getUUID()); forget(sp); return; }
        if (s.any(n) && (!sp.isAlive() || sp.level().dimension() != s.dim || !Support.active(sp) && Arms.of(sp.getMainHandItem()) != s.arm)) { drop(sp); return; }
        Kit kit = KITS.get(s.power);
        kit.tick(sp, s, n);
        for (int k = 0; k < 3; k++) if (s.until[k] == n - 1) { s.until[k] = -1; kit.shut(sp, s, k); sync(sp); }
        // A reserva volta sozinha, igual com qualquer arma; segurar um catalisador não a acelera.
        float was = s.reserve;
        if (Lab.reserve(sp)) s.reserve = Powers.RESERVE;
        else if (s.reserve < Powers.RESERVE && n - s.spentAt > Powers.QUIET && !s.any(n)) s.reserve = Math.min(Powers.RESERVE, s.reserve + Powers.BACK / 20f);
        if (was != s.reserve && (n % 10 == 0 || s.reserve >= Powers.RESERVE)) sync(sp);
        int look = Bow.bendable(sp) ? 1 : 0;
        if (look != s.sent) { s.sent = look; sync(sp); }
    }

    static void close(ServerPlayer sp, State s, int k) {
        s.until[k] = -1;
        KITS.get(s.power).shut(sp, s, k);
    }

    /** Encerra o que está ativo; a escolha e as recargas ficam (morte, troca de arma, fim do exercício). */
    public static void drop(ServerPlayer sp) {
        State s = of(sp);
        if (s == null) return;
        for (int k = 0; k < 3; k++) close(sp, s, k);
        s.heavy = s.confirm = s.checkAt = -1;
        s.curve = s.form = 0;
        s.beam = s.anchor = s.front = null;
        s.memory = null;
        s.claw = null;
        Forms.cancel(sp);
        Orun.clean();
        sync(sp);
    }

    /** Reinício pedido pelo jogador: recargas zeradas, reserva cheia, resumo limpo. */
    static void fresh(ServerPlayer sp) {
        cools.remove(sp.getUUID());
        State s = of(sp);
        if (s == null) return;
        drop(sp);
        s.reserve = Powers.RESERVE;
        s.spentAt = -1000;
        java.util.Arrays.fill(s.used, 0);
        s.spent = s.reactions = s.refused = 0;
        sync(sp);
    }

    private static void forget(ServerPlayer sp) {
        if (of(sp) == null) return;
        drop(sp);
        states.remove(sp.getUUID());
        sync(sp);
    }

    /** Resumo do encontro: poder, usos, reserva gasta, reações e recusas. */
    public static void report(ServerPlayer sp, CompoundTag t) {
        State s = of(sp);
        if (s == null) return;
        t.putInt("poder", s.power.ordinal());
        t.putInt("poder_usos", s.used[0] + s.used[1] + s.used[2]);
        t.putInt("poder_gasto", s.spent);
        t.putInt("poder_reacoes", s.reactions);
        t.putInt("poder_recusas", s.refused);
    }

    /** Recargas, janelas e reserva; o cliente conta dali. */
    static void sync(ServerPlayer sp) {
        State s = of(sp);
        CompoundTag t = new CompoundTag();
        t.putInt("poder", s == null ? 0 : s.power.ordinal());
        if (s != null) {
            int n = now(sp);
            int[] cool = new int[3], open = new int[3], ready = ready(sp, s.power);
            for (int k = 0; k < 3; k++) { cool[k] = Math.max(0, ready[k] - n); open[k] = Math.max(0, s.until[k] - n); }
            if (s.power == Power.AETHR && Bow.bendable(sp)) open[0] = Math.max(open[0], 20);
            t.putIntArray("cool", cool);
            t.putIntArray("open", open);
            t.putInt("heavy", Math.max(0, s.heavy - n));
            t.putFloat("reserva", s.reserve);
            t.putInt("forma", s.form);
            t.putBoolean("memoria", s.memory != null);
        }
        PacketDistributor.sendToPlayer(sp, new Payloads.State("poder", t));
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && of(sp) != null) drop(sp);
        states.remove(event.getEntity().getUUID());
        cools.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { states.clear(); cools.clear(); Orun.clean(); }

    static void sound(ServerPlayer sp, String name, float volume, float pitch) { sound(sp, sp.position().add(0, 1, 0), name, volume, pitch); }
    /** Som posicional de poder, somado ao da arma. Com um catalisador na mão sai mais baixo: o áudio dele continua na frente. */
    static void sound(ServerPlayer sp, Vec3 at, String name, float volume, float pitch) {
        sp.serverLevel().playSound(null, at.x, at.y, at.z, OhmSounds.extra(name), SoundSource.PLAYERS, Spells.wields(Arms.of(sp.getMainHandItem())) ? volume * 0.45f : volume, pitch);
    }

    /** Desenho preso ao corpo: um por parte, o novo troca o anterior. */
    static void body(ServerPlayer sp, Power p, int part, int ticks, double extra) {
        WeaponFx.mark(sp.serverLevel(), sp.position(), WeaponFx.BODY, Arms.of(sp.getMainHandItem()), 0, BODY - part * 5_000_000 - sp.getId(), sp.getId(), p.ordinal(), part, ticks, extra);
    }
    static void unbody(ServerPlayer sp, int part) { WeaponFx.end(sp.serverLevel(), sp.position(), BODY - part * 5_000_000 - sp.getId()); }
    private static final int BODY = -400_000_000;
}
