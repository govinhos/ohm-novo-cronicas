package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.combat.Powers.Power;
import com.ohm.compat.EpicFightServer;
import com.ohm.net.Payloads;
import com.ohm.progress.Elar;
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
 *
 * <p>0.10.6 (orientação 028): os fundamentos continuam em {@link Aethr}, {@link Orun} e {@link Nhar}; o resto da árvore está em
 * {@code AethrTrail}, {@code OrunTrail} e {@code NharTrail}. As teclas usam o que {@link Elar} guarda, e a quarta gasta Ímpeto.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Manifest {
    static final class State {
        Power power = Power.NENHUMA;
        /** Último tick em que cada janela vale; −1 fechada. */
        final int[] until = new int[Powers.N];
        { java.util.Arrays.fill(until, -1); }
        /** Lugares e contagem de cada técnica em curso. */
        final Vec3[] at = new Vec3[Powers.N], to = new Vec3[Powers.N];
        final int[] n = new int[Powers.N];
        /** O que o corpo fez há pouco: último acerto, aparo, defesa certa, placa gasta e a última vez em luta. */
        int hitAt = -1000, parryAt = -1000, rightAt = -1000, plateAt = -1000, foughtAt = -1000;
        Vec3 hitOn;
        LivingEntity prey;
        /** Firmeza contra o empurrão deste tick. */
        double brace;
        int braceAt = -1000;
        /** Enlace (0.10.23): a habilidade cuja matéria o próximo golpe da arma leva, ou −1, e até quando. */
        int bond = -1, bondAt = -1000, bondId, bondLeft, bondHit = -1000;
        /** O que as passivas da árvore guardam (0.10.54). */
        final Passive.Own own = new Passive.Own();
        ResourceKey<Level> bondDim;
        /** Ímpeto (0 a 100): quando cada categoria pagou, e o que entrou nos últimos cinco segundos. */
        float surge;
        int want, wantAt = -1000, fedAt = -1000;
        /** Orun: último Ímpeto pago por uma habilidade que feriu e último instante da estocada de vento. */
        int litAt = -1000, lungeAt = -1000;
        final int[] paidAt = {-1000, -1000, -1000};
        final java.util.ArrayDeque<int[]> paid = new java.util.ArrayDeque<>();
        int eventAt = -1000, eventPaid;
        float reserve = Powers.RESERVE;
        int spentAt = -1000, sent = -1;
        /** Arma e dimensão de quando a habilidade começou: trocar encerra. */
        Arms.Profile arm;
        ResourceKey<Level> dim;
        // Aethr
        /** Tick em que o golpe com a massa em cima acaba sem ter acertado; tick em que a segunda articulação dos braços de osso responde. */
        int massAt = -1, jointAt = -1;
        int heavy = -1, side = 1, curve, foldAt = -1000, beamAt = -1000;
        Vec3 anchor, ahead, beam;
        // Orun
        int confirm = -1, confirm2 = -1, friction = -1000, pulsed = -1000, sunAt = -1000;
        LivingEntity seedOn;
        double reach = 1;
        boolean wet;
        Vec3 front, frontDir;
        // Nhar
        /** Nhar: o golpe comum guardado (espécie e número dele) e o que a placa armada espera. */
        String memory, armed;
        boolean left;
        int form, bitten = -1000, checkAt = -1, dashAt = -1, pulseAt = -1000, huntAt = -1000;
        /** Forma Ancestral: 0 à espera do aparo, 2 mudou e tem resposta, 3 respondeu. */
        int answer;
        LivingEntity quarry;
        Vec3 was = Vec3.ZERO;
        Forms.Cast claw;
        /** Habilidade que de fato saiu desta tecla: a do Encontro é o fruto. */
        int cast;
        /** Relógios das habilidades novas: o que vence, o intervalo entre contatos e entre repetições. */
        int dueAt = -1, gapAt = -1000, beatAt = -1000;
        /** Forma Primordial (NharFour): golpe da vez, tick em que ele pode sair e tick em que a postura volta. */
        int blow, freeAt = -1000, poseAt = -1;
        /** 0.10.46: até quando a caça pode esticar a Forma, desde quando a tecla a sacrifica, e se ela acaba assim. */
        int wildEnd, wildAt = -1000;
        boolean offer;
        /** Lugares e rumos guardados: ações do Horizonte, cascas do Cortejo. */
        final java.util.List<Vec3[]> kept = new java.util.ArrayList<>();
        /** Gesto do último derrubado (NharNova) e a carta aberta pela Cláusula (Avesso). */
        int relic;
        boolean wild;
        /** Golpes parados no ar (AethrNova): os do Horizonte, o do Segundo Guardado e o gesto que ainda recebe alvos. */
        final java.util.List<AethrNova.Pause> paused = new java.util.ArrayList<>();
        AethrNova.Pause still, latest;
        int tookAt = -1000;
        /** Encerrando por troca de arma, morte ou saída: o que estava guardado se perde, não sai. */
        boolean quit;
        /** Avesso: até quando a página rasgada tenta soltar a técnica selada, e o aliado que cedeu os olhos. */
        int sealAt = -1;
        ServerPlayer seer;
        /** A regra em vigor já deu o que prometia: fechar não é expirar. */
        boolean done;
        // Resumo do encontro
        final int[] used = new int[Powers.N];
        int spent, reactions, refused;

        boolean open(int k, int now) { return until[k] >= now; }
        boolean any(int now) { for (int u : until) if (u >= now) return true; return heavy >= now || curve > 0; }
    }

    /** O que distingue uma Manifestação. {@code again} é a segunda ordem: verdadeiro se a tecla já fez o seu, sem novo custo. */
    interface Kit {
        boolean again(ServerPlayer sp, State s, int k, int side);
        /** Por que não dá para começar agora (chave do aviso), antes de cobrar; null se dá. */
        String refuse(ServerPlayer sp, State s, int k);
        void start(ServerPlayer sp, State s, int k, int side);
        /** Esta sai sem custo agora. */
        default boolean free(ServerPlayer sp, State s, int k) { return false; }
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
        /** Quanto a mais um golpe comum ou não passa, quando a forma deixa um lado aberto (1: nada). */
        default float exposed(ServerPlayer sp, State s, LivingEntity foe) { return 1; }
        /** Outro jogador do grupo tocou alguém: a suprema de quem a abriu pode deixá-lo participar. */
        default void joined(ServerPlayer owner, State s, ServerPlayer ally, Vec3 at, LivingEntity e) {}
        /** O que a fita do golpe mostra (WeaponMarks). */
        default int shape(State s, int now) { return 0; }
    }

    /** As partes de cada poder, na ordem em que o combate as avisa: fundamentos, trilhas e o que veio na 0.10.7. O Avesso é uma parte só. */
    private static final Map<Power, java.util.List<Kit>> KITS = Map.of(Power.AETHR, java.util.List.of(new Aethr(), new AethrTrail(), new AethrNova(), new AethrFour()),
            Power.ORUN, java.util.List.of(new Orun(), new OrunTrail(), new OrunNova()), Power.NHAR, java.util.List.of(new Nhar(), new NharTrail(), new NharNova(), new NharFour()),
            Power.AVESSO, java.util.List.of(new Avesso()));
    private static final Map<UUID, State> states = new HashMap<>();
    /** Recargas por jogador, poder e habilidade: escolher outra Manifestação, ou nenhuma, não as apaga. */
    private static final Map<UUID, int[][]> cools = new HashMap<>();

    /** O que cada jogador escolheu na Arena para as teclas, e o eco de treino. Dura enquanto o mundo está aberto; nunca vai para o save. */
    private static final Map<UUID, Elar> sheets = new HashMap<>();

    private static java.util.List<Kit> kits(Power p) { return KITS.getOrDefault(p, java.util.List.of()); }
    private static Kit kit(Power p, int k) { return kits(p).get(p == Power.AVESSO || k < Powers.SIDE ? 0 : k < Powers.TREE ? 1 : Powers.fresh(p, k) && p != Power.ORUN ? 3 : 2); }
    static Elar sheet(ServerPlayer sp) { return Yard.in(sp) ? sheets.computeIfAbsent(sp.getUUID(), x -> Elar.free(sp)).open(Lab.free(sp)) : Elar.saved(sp); }

    /** As cinco teclas de agora. Com o combate antigo ligado na comparação da Arena, as técnicas do novo dão lugar aos fundamentos. */
    private static int[] keys(ServerPlayer sp, State s) {
        int[] out = sheet(sp).slots(s.power);
        if (s.power == Power.ORUN || Four.on(sp, s)) return out;
        for (int i = 0; i < out.length; i++) if (out[i] >= 0 && Powers.fresh(s.power, out[i])) {
            int k = i == Elar.CROWN_SLOT ? Powers.CROWN : i < Powers.SIDE ? i : -1;
            for (int v : out) if (v == k) k = -1;
            out[i] = k;
        }
        return out;
    }

    /** Escolha própria da Arena: fica no personagem, menos durante uma demonstração ou no Tudo livre. */
    private static void keep(ServerPlayer sp) { if (Yard.in(sp) && !Lab.free(sp) && !com.ohm.yard.Vitrine.showing(sp)) sheet(sp).keep(sp); }

    /** Abre uma habilidade no Caminho dela, com o trajeto que faltar ({@code poder << 8 | habilidade}): tudo ou nada. */
    public static void learn(ServerPlayer sp, int arg) {
        Power p = Power.byId(arg >> 8 & 15);
        if (!here(sp)) { Journey.say(sp, 1, "", "ohm.lab.so_arena"); return; }
        if (p == Power.NENHUMA || locked(sp)) return;
        Elar e = sheet(sp);
        int place = com.ohm.progress.Caminho.place(p, arg & 0xFF);
        var route = place < 0 || Lab.free(sp) ? java.util.List.<Integer>of() : com.ohm.progress.Caminho.route(p, place, k -> e.has(p, k));
        if (!route.isEmpty() && com.ohm.progress.Caminho.price(route) <= e.points() - e.spent(p)) {
            boolean some = false;
            for (int n : route) some |= e.learn(p, com.ohm.progress.Caminho.skill(p, n));
            if (some) { com.ohm.yard.Vitrine.settle(sp); keep(sp); }
        } else Journey.say(sp, 1, "", Lab.free(sp) ? "ohm.caminho.livre" : "ohm.caminho.falta");
        sync(sp);
    }

    /** Devolve os pontos desta Manifestação. Sem custo. */
    public static void respec(ServerPlayer sp, int id) {
        Power p = Power.byId(id);
        if (!here(sp)) { Journey.say(sp, 1, "", "ohm.lab.so_arena"); return; }
        if (p == Power.NENHUMA || locked(sp)) return;
        sheet(sp).respec(p);
        com.ohm.yard.Vitrine.settle(sp);
        keep(sp);
        sync(sp);
    }

    /** Pedido da árvore e do Atlas ({@link Elar#pack}). Formato de outra versão é recusado inteiro, nunca lido pela metade. */
    public static void equip(ServerPlayer sp, int arg) {
        if (!Elar.valid(arg)) return;
        Power p = Power.byId(arg >> 4 & 15);
        if (!here(sp)) { Journey.say(sp, 1, "", "ohm.lab.so_arena"); return; }
        if (locked(sp)) return;
        if (sheet(sp).equip(p, arg & 15, arg >> 8 & 0xFF)) { com.ohm.yard.Vitrine.settle(sp); keep(sp); }
        else Journey.say(sp, 1, "", "ohm.caminho.fechada");
        sync(sp);
    }

    /** Troca a configuração em uso ({@code poder << 4 | qual}). As recargas são da habilidade, não da tecla: trocar não as zera. */
    public static void setup(ServerPlayer sp, int arg) {
        if (!here(sp)) { Journey.say(sp, 1, "", "ohm.lab.so_arena"); return; }
        if (locked(sp)) return;
        sheet(sp).setup(Power.byId(arg >> 4 & 15), arg & 15);
        keep(sp);
        sync(sp);
    }

    /** As teclas de início de cada poder, com o que já estiver aberto. */
    public static void preset(ServerPlayer sp, int id) {
        Power p = Power.byId(id);
        if (p == Power.NENHUMA || !here(sp) || locked(sp)) return;
        int[] set = com.ohm.progress.Caminho.first(p);
        for (int i = 0; i < set.length; i++) sheet(sp).equip(p, i, set[i]);
        keep(sp);
        sync(sp);
    }

    private Manifest() {}

    static int now(ServerPlayer sp) { return sp.server.getTickCount(); }
    /** Onde se pode experimentar: só o criador, só dentro da sala. */
    private static boolean here(ServerPlayer sp) { return Yard.in(sp) && Yard.lab(sp); }
    /** O estado só vale com uma Manifestação escolhida; em Nenhuma ele continua guardado, com reserva, Ímpeto e resumo. */
    static State of(ServerPlayer sp) { State s = states.get(sp.getUUID()); return s == null || s.power == Power.NENHUMA ? null : s; }
    private static int[] ready(ServerPlayer sp, Power p) { return cools.computeIfAbsent(sp.getUUID(), k -> new int[Power.values().length][Powers.N])[p.ordinal()]; }

    // ------------------------------------------------------------------ escolha
    /** Na simulação em curso poder, teclas e armas ficam presos: avisa e recusa. */
    private static boolean locked(ServerPlayer sp) {
        if (!Lab.locked(sp)) return false;
        Journey.say(sp, 1, "", "ohm.lab.congelada");
        sync(sp);
        return true;
    }

    /** Pedido da tela: escolher (ordinal de {@link Power}) ou limpar (0). */
    public static void choose(ServerPlayer sp, int id) { if (!locked(sp)) take(sp, id); }

    /** A escolha feita antes de entrar vale quando a sala abre; se o pedido foi recusado, nada acontece. */
    public static void begin(ServerPlayer sp, int id) { if (here(sp)) take(sp, id); }

    /** Troca o poder. Recargas, reserva, Ímpeto e resumo seguem como estavam: só o reinício da tentativa os renova. */
    public static void take(ServerPlayer sp, int id) {
        Power p = Power.byId(id);
        if (!here(sp)) {
            if (p != Power.NENHUMA) Journey.say(sp, 1, "", "ohm.lab.so_arena");
            forget(sp);
            return;
        }
        drop(sp);
        states.computeIfAbsent(sp.getUUID(), x -> new State()).power = p;
        sync(sp);
    }

    // ------------------------------------------------------------------ demonstração do Atlas (0.10.7)
    /** O que a demonstração muda e precisa voltar: poder, teclas e parceiro de treino. */
    public record Kept(Power power, CompoundTag sheet, int echo, float reserve, float surge, int relic, int[][] cools) {}
    public static Kept kept(ServerPlayer sp) {
        State s = states.get(sp.getUUID());
        int n = now(sp);
        int[][] c = cools.containsKey(sp.getUUID()) ? java.util.Arrays.stream(cools.get(sp.getUUID())).map(a -> java.util.Arrays.stream(a).map(v -> Math.max(0, v - n)).toArray()).toArray(int[][]::new) : null; // o que falta, não a hora
        return s == null ? new Kept(Power.NENHUMA, sheet(sp).copy(), Pact.echo(sp), Powers.RESERVE, 0, 0, c) : new Kept(s.power, sheet(sp).copy(), Pact.echo(sp), s.reserve, s.surge, s.relic, c);
    }

    /** Devolve as teclas de antes. Fora da sala só a folha importa: o poder já caiu com a saída. */
    public static void back(ServerPlayer sp, Kept k) {
        sheets.put(sp.getUUID(), Elar.free(k.sheet));
        Pact.quietly(sp, k.echo);
        if (!here(sp)) return;
        take(sp, k.power.ordinal());
        State s = states.get(sp.getUUID());
        int n = now(sp);
        if (k.cools == null) cools.remove(sp.getUUID());
        else cools.put(sp.getUUID(), java.util.Arrays.stream(k.cools).map(a -> java.util.Arrays.stream(a).map(v -> v == 0 ? 0 : v + n).toArray()).toArray(int[][]::new));
        s.reserve = k.reserve;
        s.surge = k.surge;
        s.relic = k.relic;
        sync(sp);
    }

    // ------------------------------------------------------------------ Tudo livre (0.10.8)
    /** Acabou de ligar: nada em recarga, tudo cheio e uma escolha de partida para matéria e vestígio. */
    public static void loosen(ServerPlayer sp) {
        cools.remove(sp.getUUID());
        State s = states.computeIfAbsent(sp.getUUID(), x -> new State());
        s.reserve = Powers.RESERVE;
        s.surge = SURGE;
        if (s.relic == 0) s.relic = 1;
        sync(sp);
    }

    /** Escolha de vestígio (64 + qual). O servidor só aceita no Tudo livre. */
    public static void pickFree(ServerPlayer sp, int arg) {
        State s = of(sp);
        if (s == null || !Lab.free(sp) || arg < 0) return;
        if (arg >= 64) { if (arg - 64 < NharNova.MOVES.size()) s.relic = arg - 64; }
        sync(sp);
    }

    /** O insumo ou a deixa que esta técnica pediria antes. Lugar, linha de visão, chão firme e alvo ainda precisam existir. */
    private static void provide(ServerPlayer sp, State s, int k, int n) {
        s.confirm = -1;
        s.confirm2 = n + 2; // um comando, uma ativação
        s.parryAt = s.rightAt = s.plateAt = n;
        LivingEntity near = null;
        for (LivingEntity e : Spells.near(sp, sp.position(), 16)) if (Spells.clear(sp, sp.getEyePosition(), e) && (near == null || e.distanceToSqr(sp) < near.distanceToSqr(sp))) near = e;
        switch (s.power) {
            case ORUN -> {
                s.hitAt = n;
            }
            case NHAR -> {
                if (s.memory == null) s.memory = Nhar.ANY;
                if (near != null && (s.prey == null || !s.prey.isAlive() || s.prey.distanceTo(sp) > 6)) s.prey = near;
                s.hitAt = n;
            }
            default -> { }
        }
    }

    /** Deixa {@code k} pronta para usar e devolve a tecla (0 a 4). Suprema vem com o Ímpeto cheio. */
    public static int show(ServerPlayer sp, Power p, int k, int echo) {
        take(sp, p.ordinal());
        State s = of(sp);
        if (s == null) return -1;
        if (p != Power.ORUN && Powers.fresh(p, k)) Lab.anew(sp);
        if (p == Power.ORUN && Four.slot(p, k) < 0) k = OrunNova.FIRE; // técnica que já não existe: mostra a primeira de agora
        if (Powers.fruit(p, k)) k = Powers.parent(p, k);
        Elar e = sheet(sp);
        int slot = java.util.Arrays.stream(e.slots(p)).boxed().toList().indexOf(k);
        if (slot < 0) e.lend(p, k); // a demonstração mostra até o que ainda está fechado
        if (slot < 0) e.equip(p, slot = Powers.crown(p, k) ? Elar.CROWN_SLOT : p == Power.AVESSO && k >= Avesso.MARGIN ? 3 : 0, k); // o empréstimo precisa de uma regra ao lado
        ready(sp, p)[k] = 0;
        s.reserve = Powers.RESERVE;
        if (Powers.crown(p, k)) s.surge = SURGE;
        Pact.quietly(sp, echo);
        sync(sp);
        return slot;
    }

    /** O que a fita do golpe mostra: 0 nada; 1 eixo, 2 leve, 3 massa; 4 brasa; 5 garra, 6 predador. */
    static int shape(ServerPlayer sp) {
        State s = of(sp);
        if (s == null) return 0;
        int own = 0;
        for (Kit k : kits(s.power).reversed()) if ((own = k.shape(s, now(sp))) != 0) break;
        return own;
    }

    /** Tecla pedida ({@code posição + 1}, até 5): quatro técnicas e a suprema. Bits 3 e 4: lado pedido pela tecla de movimento (1 esquerda, 2 direita). */
    public static void press(ServerPlayer sp, int arg) {
        State s = of(sp);
        int slot = (arg & 7) - 1, side = arg >> 3 & 3, n = now(sp);
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (s == null || slot < 0 || slot >= Elar.SLOTS || arm == null || !here(sp) || !sp.isAlive() || !Field.allowed(sp) || com.ohm.campaign.Talk.busy(sp) || Support.active(sp)) return;
        if (Sample.waiting(sp)) { want(s, arg, n); return; }
        boolean four = Four.on(sp, s); // 0.10.13 e 0.10.14: quatro teclas e a suprema
        int k = keys(sp, s)[slot];
        if (k < 0) { Journey.say(sp, 1, "", "ohm.dica.poder.vazia"); return; }
        Kit kit = four && s.power == Power.ORUN ? OrunFour.KIT : kit(s.power, k);
        s.cast = k;
        if (kit.again(sp, s, k, side)) { sync(sp); return; }
        if (n < ready(sp, s.power)[k]) { if (ready(sp, s.power)[k] - n <= WANT) want(s, arg, n); return; }
        s.want = 0;
        boolean crown = Powers.crown(s.power, k), freed = kit.free(sp, s, k) || (crown ? Lab.surge(sp) : Lab.reserve(sp));
        int cost = Powers.cost(s.power, k);
        if (!freed && (crown ? s.surge < SURGE : s.reserve < cost)) { s.refused++; com.ohm.yard.Report.refused(sp); Journey.say(sp, 1, "", crown ? "ohm.dica.poder.sem_impeto" : "ohm.dica.poder.sem_reserva"); sync(sp); return; }
        if (Lab.free(sp)) provide(sp, s, k, n);
        String no = kit.refuse(sp, s, k);
        if (no != null) { if (!no.isEmpty()) Journey.say(sp, 1, "", no); return; }
        if (!freed) { if (crown) s.surge = 0; else s.reserve -= cost; }
        s.spentAt = n;
        s.used[k]++;
        com.ohm.yard.Report.cast(sp);
        if (!freed && !crown) s.spent += cost; // o que saiu de verdade, não o preço da etiqueta
        ready(sp, s.power)[k] = Lab.swift(sp) ? n + (crown ? 30 : 6) : n + Powers.cool(s.power, k); // sem recarga ainda há o gesto
        s.arm = arm;
        s.dim = sp.level().dimension();
        s.n[k] = 0;
        int body = Sample.body(sp, s.power, k, side);
        if (body >= 0) { // 0.10.11: o corpo faz primeiro, o efeito sai no quadro do gesto
            if (s.power != Power.ORUN && Powers.fresh(s.power, k)) Four.omen(sp, s, k, body);
            Power power = s.power;
            int paid = freed ? 0 : crown ? SURGE : cost, until = ready(sp, power)[k];
            Runnable back = () -> refund(sp, s, power, k, crown, paid, until);
            Sample.cast(sp, body, () -> {
                s.cast = k;
                if (kit.refuse(sp, s, k) == null) { begin(sp, s, kit, k, side); sync(sp); } else back.run();
            }, back);
            sync(sp);
            return;
        }
        begin(sp, s, kit, k, side);
        if (!Arms.scripted(sp) && !Bow.active(sp) && !Spells.active(sp)) EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/poder_" + s.power.id() + "_" + (Four.plain(s.power, s.cast) + 1));
        sync(sp);
    }

    /** Tecla apertada um instante cedo demais: ela espera {@link #WANT} ticks em vez de se perder. */
    private static final int WANT = 9;
    private static void want(State s, int arg, int n) { s.want = arg; s.wantAt = n; }
    private static void wanted(ServerPlayer sp, State s, int n) {
        if (s.want == 0) return;
        if (n - s.wantAt > WANT) { s.want = 0; return; }
        if (n == s.wantAt || Sample.waiting(sp)) return;
        int arg = s.want, at = s.wantAt;
        s.want = 0;
        press(sp, arg);
        if (s.want != 0) s.wantAt = at; // ainda em recarga: continua contando do toque, não daqui
    }

    /** O jogador entrou na sequência no ar com um gesto por soltar (0.10.17): ele se perde, e o que custou volta. */
    static void hush(ServerPlayer sp) {
        State s = of(sp);
        if (s != null) Sample.hush(sp);
    }

    /** Devolve o que esta conjuração, e só ela, tirou: o débito efetivo e a recarga, se nenhuma mais nova a trocou. Quem chama garante uma vez só. */
    private static void refund(ServerPlayer sp, State s, Power power, int k, boolean crown, int paid, int until) {
        if (crown) s.surge = Math.min(SURGE, s.surge + paid); else s.reserve = Math.min(Powers.RESERVE, s.reserve + paid);
        if (ready(sp, power)[k] == until) ready(sp, power)[k] = 0;
        if (!sp.hasDisconnected()) sync(sp);
    }

    /** O efeito começa agora: janela, voz e o que a via faz. */
    private static void begin(ServerPlayer sp, State s, Kit kit, int k, int side) {
        if (Powers.window(s.power, k) > 0) s.until[k] = now(sp) + Powers.window(s.power, k);
        if (k >= Powers.SIDE) sound(sp, voice(s.power, k), Powers.crown(s.power, k) ? 1.2f : 0.9f, 1f);
        if (k >= Powers.SIDE) sound(sp, "manifesta30_solta", Powers.crown(s.power, k) ? 1.1f : 0.7f, 1f); // o peso comum às três vias, por baixo da voz de cada uma
        kit.start(sp, s, k, side);
        Bond.open(sp, s, k);
        Passive.cast(sp, s, k);
    }

    /** A Arena trocou entre o novo combate e o antigo: as teclas e as cargas de Orun mudam com ele. */
    public static void restyle(ServerPlayer sp) {
        State s = of(sp);
        if (s == null) return;
        Bond.end(sp, s);
        if (s.power != Power.ORUN) drop(sp); // nada do modo anterior continua sem tecla que o encerre
        sync(sp);
    }

    static String voice(Power p, int k) { return "poder_" + p.id() + "_" + (k + 1); }

    // ------------------------------------------------------------------ Ímpeto
    public static final int SURGE = 100;
    /** Categorias: resposta perfeita, reação de poder, proteção ou controle útil. */
    static final int PERFECT = 0, REACTION = 1, SHIELD = 2;
    private static final int[] PAYS = {20, 14, 14};
    private static final int GAP = 30, SPAN = 100, CAP = 45, CALM = 400;
    /** 0.10.30: o golpe comum que acerta também acende um pouco do Ímpeto e devolve reserva: lutar é o que recarrega, não esperar. */
    private static final float FED = 2.5f, FEED = 3;
    private static final int FED_GAP = 6;

    /** Paga uma vez por acontecimento (o maior valor), com intervalo por categoria e teto por janela. */
    static void gain(ServerPlayer sp, State s, int cat) {
        int n = now(sp), left = CAP;
        s.foughtAt = n;
        if (Forms.crowning() || n - s.paidAt[cat] < GAP) return;
        s.paid.removeIf(p -> n - p[0] > SPAN);
        for (int[] p : s.paid) left -= p[1];
        int add = Math.min(left, PAYS[cat] - (s.eventAt == n ? s.eventPaid : 0));
        if (add <= 0 || s.surge >= SURGE) return;
        s.paidAt[cat] = n;
        s.eventPaid = (s.eventAt == n ? s.eventPaid : 0) + add;
        s.eventAt = n;
        s.paid.add(new int[] {n, add});
        s.surge = Math.min(SURGE, s.surge + add);
        if (s.surge >= SURGE) sound(sp, "impeto", 0.8f, 1f);
        sync(sp);
    }

    private static void feed(ServerPlayer sp, State s, int n) {
        if (n - s.fedAt < FED_GAP) return;
        s.fedAt = n;
        s.reserve = Math.min(Powers.RESERVE, s.reserve + FEED);
        light(sp, s, FED);
        sync(sp);
    }
    /** A recarga desta habilidade acaba em {@code ticks}, se ainda faltava mais. */
    static void soon(ServerPlayer sp, int k, int ticks) { State s = of(sp); if (s != null) { int[] r = ready(sp, s.power); r[k] = Math.min(r[k], now(sp) + ticks); } }
    /** Adianta em {@code ticks} as recargas que correm, menos a de {@code skip} e a das supremas. */
    static void hasten(ServerPlayer sp, State s, int skip, int ticks) {
        int[] r = ready(sp, s.power);
        int n = now(sp);
        for (int k : Powers.list(s.power)) if (k != skip && !Powers.crown(s.power, k) && r[k] > n) r[k] = Math.max(n, r[k] - ticks);
    }
    /** Ímpeto fora das categorias, sem passar do cheio. */
    static void light(ServerPlayer sp, State s, float add) {
        if (s.surge >= SURGE) return;
        s.surge = Math.min(SURGE, s.surge + add);
        if (s.surge >= SURGE) sound(sp, "impeto", 0.8f, 1f);
    }

    /** Uma habilidade alcançou o que prometia. */
    static void react(ServerPlayer sp, State s) {
        if (Forms.owes(sp)) return; // o golpe desta habilidade ainda vai sair: paga quando ele ferir alguém
        landed(sp, s);
    }
    /** O primeiro golpe confirmado de uma habilidade que esperava por ele. */
    static void paid(ServerPlayer sp, Forms.Cast c) { State s = of(sp); if (s != null && s.power == c.power) landed(sp, s); }
    static void landed(ServerPlayer sp, State s) { s.reactions++; gain(sp, s, REACTION); }

    // ------------------------------------------------------------------ ajudas das trilhas
    /** Desenho de uma técnica. Com {@code keep} há um por jogador e habilidade, e ele acaba com a janela. */
    static void draw(ServerPlayer sp, State s, int k, int phase, Vec3 at, Vec3 to, double a, int ticks, boolean keep) {
        WeaponFx.mark(sp.serverLevel(), at, WeaponFx.TRAIL, s.arm == null ? Arms.of(sp.getMainHandItem()) : s.arm, k, keep ? mark(sp, s.power, k) : SpellFx.next(), s.power.ordinal(), k, phase, sp.getId(), at, to, a, ticks);
    }
    private static int mark(ServerPlayer sp, Power p, int k) { return -600_000_000 - ((p.ordinal() - 1) * Powers.N + k) * 5_000_000 - sp.getId(); }

    /** Passo do corpo, sem atravessar parede nem sair do chão. Devolve quanto havia de espaço. */
    static double step(ServerPlayer sp, Vec3 way, double max) {
        Vec3 d = Forms.flat(way);
        double far = Bow.room(sp, d, max);
        if (far < 0.25) return 0;
        sp.setDeltaMovement(d.x * far * 0.42, sp.onGround() ? 0.08 : sp.getDeltaMovement().y, d.z * far * 0.42);
        sp.hurtMarked = true;
        return far;
    }

    /** Segura parte do empurrão que este contato traz (a criatura o aplica logo depois do dano). */
    static void brace(ServerPlayer sp, State s, double part) { s.brace = Math.max(s.braceAt == now(sp) ? s.brace : 0, part); s.braceAt = now(sp); }

    /** Quem pode agir junto: vivo, perto e no mesmo mundo. A sala do Pátio é de um jogador só, então nela não há grupo, apenas o eco. */
    static java.util.List<ServerPlayer> group(ServerPlayer sp, double r) {
        java.util.List<ServerPlayer> out = new java.util.ArrayList<>();
        if (Yard.in(sp)) return out;
        for (ServerPlayer o : sp.serverLevel().players()) if (o != sp && o.isAlive() && !o.isSpectator() && o.distanceTo(sp) <= r && !Yard.in(o) && allied(sp, o)) out.add(o);
        return out;
    }
    static boolean together(ServerPlayer a, ServerPlayer b) { return a == b || b != null && group(a, 32).contains(b); }

    // ------------------------------------------------------------------ luta em comum (0.10.8, orientação 030)
    /** Com quem cada um está lutando e desde quando: é o que separa um encontro do outro no mesmo mundo. */
    private record Fight(LivingEntity foe, int at) {}
    private static final Map<UUID, Fight> fights = new HashMap<>();
    private static final int FRESH = 200;
    private static final double SCENE = 24;
    private static void fighting(ServerPlayer sp, LivingEntity foe) { if (!(foe instanceof ServerPlayer)) fights.put(sp.getUUID(), new Fight(foe, now(sp))); }

    /** Do mesmo time (ou ambos sem time) e na mesma luta há até 10 s. Estar perto não basta para ser do grupo. */
    private static boolean allied(ServerPlayer a, ServerPlayer b) {
        if ((a.getTeam() != null || b.getTeam() != null) && !a.isAlliedTo(b)) return false;
        Fight x = fights.get(a.getUUID()), y = fights.get(b.getUUID());
        int n = now(a);
        return x != null && y != null && n - x.at <= FRESH && n - y.at <= FRESH && a.getLastHurtByMob() != b && b.getLastHurtByMob() != a
                && x.foe.level() == y.foe.level() && (x.foe == y.foe || x.foe.distanceTo(y.foe) <= SCENE);
    }

    // ------------------------------------------------------------------ golpe suspenso (0.10.8)
    /** O próximo golpe comum vai ficar no ar em vez de ferir: sem som nem marca de contato. */
    static boolean waits(ServerPlayer sp) { State s = of(sp); return s != null && s.power == Power.AETHR && !Forms.striking() && AethrNova.waits(sp, s); }

    /** Flecha e feitiço, um instante antes de ferir. Verdadeiro: o golpe ficou suspenso e ninguém deve somar dano nem postura. */
    static boolean caught(ServerPlayer sp, LivingEntity e, float damage, float posture, Vec3 way, double push) {
        if (states.isEmpty() || Forms.striking()) return false;
        State s = of(sp);
        return s != null && s.power == Power.AETHR && AethrNova.take(sp, s, e, damage, posture, way, push);
    }

    /** Corpo a corpo, na primeira linha do hurt de cada criatura do OHM: antes da casca, da ripostada e da postura dela. */
    public static boolean caught(LivingEntity e, net.minecraft.world.damagesource.DamageSource src, float amount) {
        if (states.isEmpty() || !(src.getDirectEntity() instanceof ServerPlayer sp) || !here(sp) || Technique.striking(sp) || Bow.landing() || Vigor.dressing(sp)) return false;
        return caught(sp, e, amount, 0, Vec3.ZERO, 0); // a postura vem do próprio hurt, na devolução
    }

    /** O mesmo para criaturas que não são do OHM. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void incoming(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (states.isEmpty() || event.isCanceled() || event.getEntity() instanceof ServerPlayer || event.getEntity() instanceof Poised || event.getEntity() instanceof com.ohm.entity.Devorador) return;
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayer sp) || !here(sp) || Technique.striking(sp) || Bow.landing()) return;
        if (caught(sp, event.getEntity(), event.getAmount(), 0, Vec3.ZERO, 0)) event.setCanceled(true);
    }

    // ------------------------------------------------------------------ o que o combate avisa
    static void swung(ServerPlayer sp) {
        State s = of(sp);
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (s == null || Bow.wields(arm) || Spells.wields(arm)) return; // estes agem no contato
        for (Kit k : kits(s.power)) k.swung(sp, s);
    }

    /** Flecha e feitiço dizem onde chegaram; o corpo a corpo passa por {@link #hurt}. */
    static void touch(ServerPlayer sp, Vec3 at, LivingEntity e) {
        if (Forms.striking() || states.isEmpty()) return;
        State s = of(sp);
        if (e != null && s != null && s.tookAt == now(sp)) return; // suspenso: ainda não tocou ninguém
        if (e != null) fighting(sp, e);
        for (ServerPlayer o : group(sp, 16)) { State os = of(o); if (os != null) for (Kit k : kits(os.power)) k.joined(o, os, sp, at, e); }
        if (s == null) return;
        if (e != null) s.foughtAt = now(sp);
        for (Kit k : kits(s.power)) k.contact(sp, s, at, e);
        if (e != null) { s.hitAt = now(sp); s.hitOn = at; s.prey = e; Passive.contact(sp, s, e); feed(sp, s, now(sp)); }
    }

    @SubscribeEvent
    public static void hurt(LivingDamageEvent.Post event) {
        if (states.isEmpty() || event.getNewDamage() <= 0 || Forms.striking() || !(event.getSource().getDirectEntity() instanceof ServerPlayer sp) || Bow.landing() || Technique.striking(sp)) return;
        touch(sp, event.getEntity().getBoundingBox().getCenter(), event.getEntity()); // o G já tem a própria forma
        Bond.hit(sp, event.getEntity());
    }

    static void marked(ServerPlayer sp, Forms.Cast c, LivingEntity e) {
        State s = of(sp);
        if (s == null || s.power != c.power) return;
        for (Kit k : kits(s.power)) k.marked(sp, s, c.k, e);
        Passive.marked(sp, s, c.k, e);
    }

    /** Nhar aprende com quem derruba (NharNova). */
    @SubscribeEvent
    public static void died(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        if (states.isEmpty() || !(event.getSource().getEntity() instanceof ServerPlayer sp)) return;
        State s = of(sp);
        if (s != null && s.power == Power.NHAR) { NharNova.learn(sp, s, event.getEntity()); if (!(event.getEntity() instanceof ServerPlayer)) Passive.fell(sp, s); }
    }

    /** {@link Strikes#feedback}: a defesa já decidida. */
    static void defended(ServerPlayer sp, Strikes.Result r, LivingEntity foe) {
        State s = of(sp);
        if (foe != null && !states.isEmpty()) fighting(sp, foe);
        if (s == null || foe == null) return;
        int n = now(sp);
        s.foughtAt = n;
        boolean right = r == Strikes.Result.PARRIED || r == Strikes.Result.BLOCKED;
        for (Kit k : kits(s.power)) k.defended(sp, s, r, foe);
        if (right) s.rightAt = n;
        if (r == Strikes.Result.PARRIED) s.parryAt = n;
        if (r == Strikes.Result.PARRIED || r == Strikes.Result.PERFECT_DODGE) gain(sp, s, PERFECT);
        Passive.defended(sp, s, r, foe);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void guard(LivingDamageEvent.Pre event) {
        if (states.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp) || event.getNewDamage() <= 0) return;
        var src = event.getSource();
        if (!(src.getEntity() instanceof LivingEntity foe) || foe == sp) return;
        State s = of(sp);
        boolean common = !src.is(Strikes.AREA) && (!src.is(Strikes.PIERCING) || Spells.common(sp));
        // Várias proteções no mesmo golpe: vale a maior, sem somar.
        float part = Math.min(OrunTrail.barked(sp, foe, common), NharTrail.behind(sp, foe, common));
        if (s != null) {
            s.foughtAt = now(sp);
            for (Kit k : kits(s.power)) part = Math.min(part, k.guard(sp, s, foe, common));
            part = Math.min(part, Passive.guard(sp, s, common));
            if (part >= 1) for (Kit k : kits(s.power)) part = Math.max(part, k.exposed(sp, s, foe)); // o lado aberto só cobra se nada protegeu
        }
        if (part != 1) event.setNewDamage(event.getNewDamage() * part);
    }

    /** Verdadeiro uma vez se a massa do Aethr cai agora (a flecha sai mais pesada). */
    static boolean aethr(ServerPlayer sp) { State s = of(sp); return s != null && s.power == Power.AETHR; }

    /** Inventário de Ausências: a arma reserva está entregue, com o apoio e o fôlego que a troca daria. Avisa. */
    public static boolean barred(ServerPlayer sp) {
        if (!Avesso.barred(sp)) return false;
        Journey.say(sp, 1, "", "ohm.dica.avesso.entregue");
        return true;
    }

    /** Tendão de Caça na corda: a tensão sobe em dobro. */
    static boolean quick(ServerPlayer sp) { State s = of(sp); return s != null && s.power == Power.NHAR && s.open(0, now(sp)); }

    // ------------------------------------------------------------------ andamento
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (states.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp)) return;
        State s = states.get(sp.getUUID());
        if (s == null) return;
        int n = now(sp);
        if (!here(sp)) { cools.remove(sp.getUUID()); forget(sp); return; }
        breathe(sp, s, n);
        wanted(sp, s, n);
        Bond.tick(sp, s, n);
        if (s.power == Power.NENHUMA) return;
        if (s.any(n) && (!sp.isAlive() || sp.level().dimension() != s.dim || !Support.active(sp) && Arms.of(sp.getMainHandItem()) != s.arm)) { drop(sp); return; }
        for (Kit k : kits(s.power)) k.tick(sp, s, n);
        Passive.tick(sp, s, n);
        if (s.braceAt == n && sp.hurtMarked) { Vec3 v = sp.getDeltaMovement(); sp.setDeltaMovement(v.x * (1 - s.brace), v.y * (1 - s.brace * 0.6), v.z * (1 - s.brace)); s.braceAt = -1000; }
        for (int k : Powers.list(s.power)) if (s.until[k] == n - 1) { close(sp, s, k); sync(sp); }
        int look = Bow.bendable(sp) ? 1 : Bow.turning(sp) ? 2 : 0;
        if (look != s.sent) { s.sent = look; sync(sp); }
    }

    /** O que anda sozinho, com ou sem poder escolhido: o Ímpeto esfria fora da luta e a reserva volta 2 s depois do último gasto. */
    private static void breathe(ServerPlayer sp, State s, int n) {
        if (n - s.foughtAt > CALM && s.surge > 0) { s.surge = Math.max(0, s.surge - 0.25f); if (n % 10 == 0 || s.surge == 0) sync(sp); }
        // Igual com qualquer arma, e também com uma janela aberta: segurar um catalisador não a acelera.
        float was = s.reserve;
        if (Lab.reserve(sp)) s.reserve = Powers.RESERVE;
        else if (s.reserve < Powers.RESERVE && n - s.spentAt > Powers.QUIET) s.reserve = Math.min(Powers.RESERVE, s.reserve + Powers.BACK / 20f);
        if (was != s.reserve && (n % 10 == 0 || s.reserve >= Powers.RESERVE)) sync(sp);
    }

    static void close(ServerPlayer sp, State s, int k) {
        s.until[k] = -1;
        kit(s.power, k).shut(sp, s, k);
        if (k < Powers.SIDE) return;
        WeaponFx.end(sp.serverLevel(), sp.position(), mark(sp, s.power, k));
        s.at[k] = s.to[k] = null;
        s.n[k] = 0;
    }

    /** Encerra o que está ativo; a escolha e as recargas ficam (morte, troca de arma, fim do exercício). */
    public static void drop(ServerPlayer sp) {
        State s = of(sp);
        if (s == null) return;
        s.quit = true;
        for (int k : Powers.list(s.power)) if (k < Powers.SIDE || s.until[k] >= 0) close(sp, s, k);
        s.quit = false;
        Bond.end(sp, s);
        Passive.clear(sp, s);
        s.paused.clear();
        s.still = s.latest = null;
        s.sealAt = -1;
        s.seer = null;
        s.heavy = s.confirm = s.confirm2 = s.checkAt = s.dueAt = s.massAt = s.jointAt = -1;
        s.kept.clear();
        s.wild = false;
        s.curve = s.form = 0;
        s.beam = s.anchor = s.front = null;
        s.memory = s.armed = null;
        s.claw = null;
        s.prey = null;
        Forms.cancel(sp);
        if (!sp.isAlive()) s.surge = 0;
        Pact.forget(sp);
        Orun.clean(sp);
        sync(sp);
    }

    /** Reinício pedido pelo jogador: recargas zeradas, reserva cheia, resumo limpo. */
    static void fresh(ServerPlayer sp) {
        cools.remove(sp.getUUID());
        State s = states.get(sp.getUUID());
        if (s == null) return;
        drop(sp);
        s.reserve = Powers.RESERVE;
        s.spentAt = -1000;
        java.util.Arrays.fill(s.used, 0);
        s.spent = s.reactions = s.refused = 0;
        s.surge = 0; // cada tentativa começa do zero
        if (!Lab.free(sp)) s.relic = 0; else s.surge = SURGE;
        s.paid.clear();
        sync(sp);
    }

    private static void forget(ServerPlayer sp) {
        if (!states.containsKey(sp.getUUID())) return;
        drop(sp);
        states.remove(sp.getUUID());
        sync(sp);
    }

    /** Resumo do encontro: poder, usos, reserva gasta, reações e recusas. */
    public static void report(ServerPlayer sp, CompoundTag t) {
        State s = of(sp);
        if (s == null) return;
        t.putInt("poder", s.power.ordinal());
        t.putInt("poder_usos", java.util.Arrays.stream(s.used).sum());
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
            int[] slots = keys(sp, s), cool = new int[Elar.SLOTS], open = new int[Elar.SLOTS], ready = ready(sp, s.power);
            for (int i = 0; i < Elar.SLOTS; i++) {
                int k = slots[i];
                if (k < 0) continue;
                cool[i] = Math.max(0, ready[k] - n);
                open[i] = Math.max(0, s.until[k] - n);
                if (k == 0 && s.power == Power.AETHR && Bow.bendable(sp)) open[i] = Math.max(open[i], 20);
            }
            t.putIntArray("teclas", slots);
            t.putInt("config", sheet(sp).setup(s.power));
            t.putIntArray("abertas", sheet(sp).learned(s.power));
            t.putInt("pontos", sheet(sp).points() - sheet(sp).spent(s.power));
            t.putFloat("impeto", Lab.surge(sp) ? SURGE : s.surge);
            t.putInt("eco", Pact.echo(sp));
            t.putIntArray("cool", cool);
            t.putIntArray("open", open);
            t.putInt("heavy", Math.max(0, s.heavy - n));
            t.putFloat("reserva", s.reserve);
            t.putInt("espera", s.reserve >= Powers.RESERVE ? 0 : Math.max(0, s.spentAt + Powers.QUIET - n));
            t.putBoolean("curva", Bow.turning(sp));
            t.putInt("forma", s.form);
            t.putBoolean("memoria", s.memory != null);
            t.putInt("vestigio", s.relic);
        }
        PacketDistributor.sendToPlayer(sp, new Payloads.State("poder", t));
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && of(sp) != null) drop(sp);
        states.remove(event.getEntity().getUUID());
        cools.remove(event.getEntity().getUUID());
        sheets.remove(event.getEntity().getUUID());
        fights.remove(event.getEntity().getUUID());
        if (event.getEntity() instanceof ServerPlayer sp) Pact.gone(sp);
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { states.clear(); cools.clear(); sheets.clear(); fights.clear(); AethrTrail.clean(); OrunTrail.clean(); Orun.clean(null); Pact.clean(); }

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
