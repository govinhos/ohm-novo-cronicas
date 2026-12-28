package com.ohm.yard;

import com.ohm.OhmMod;
import com.ohm.campaign.City;
import com.ohm.campaign.Guild;
import com.ohm.campaign.Journey;
import com.ohm.campaign.JourneyData;
import com.ohm.campaign.Layout;
import com.ohm.campaign.Rest;
import com.ohm.campaign.Talk;
import com.ohm.combat.Arms;
import com.ohm.combat.Lesson;
import com.ohm.entity.Devorador;
import com.ohm.entity.Rastejante;
import com.ohm.equip.Loadout;
import com.ohm.mount.Mounts;
import com.ohm.net.Payloads;
import com.ohm.profile.OhmProfile;
import com.ohm.progress.Family;
import com.ohm.progress.Node;
import com.ohm.registry.OhmAttachments;
import com.ohm.registry.OhmEntities;
import com.ohm.registry.OhmItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Pátio da Lanterna (0.9.0, doc 019 §Pátio). Uma sala isolada por jogador, na mesma dimensão, onde os inimigos da
 * campanha lutam com as regras da campanha: mesma criatura, mesmo {@code Cue}, mesma lição, mesma defesa.
 *
 * <p>Ao entrar, tudo o que o jogador tem é copiado para o anexo {@code ohm:patio_volta}; ao sair, cair a conexão ou o
 * servidor, a cópia volta inteira. Por isso nada do que acontece aqui (dose, durabilidade, carga, arma emprestada)
 * chega à campanha. Os inimigos são marcados, não rendem nada e não voltam com o mundo.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Yard {
    /** Só acrescente no fim: o ordinal viaja no pedido e no relatório. */
    public enum Mode {
        DUMMY, BLUE, RED, PAIR, BOSS_FULL, BOSS_P1, BOSS_P2, BOSS_P3, LANTERN, POSTURE, SURVIVE, TRIAL, TRIAL_SHORT, APOIO, ARENA;
        public boolean boss() { return this == BOSS_FULL || this == BOSS_P1 || this == BOSS_P2 || this == BOSS_P3; }
        public boolean trial() { return this == TRIAL || this == TRIAL_SHORT; }
        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    /** Pedido do cliente num inteiro: modo 4 · armadura 2 · ritmo 2 · golpe repetido 3 · arma emprestada 1 · lições 1 · encontro da Arena 15, mais 2 no fim (0.10.30): um pedido antigo tem esses dois em zero e continua valendo. */
    public record Spec(Mode mode, int plate, int pace, int repeat, boolean loan, boolean lessons, int extra) {
        public Spec(Mode mode, int plate, int pace, int repeat, boolean loan, boolean lessons) { this(mode, plate, pace, repeat, loan, lessons, 0); }
        public int pack() { return mode.ordinal() | plate << 4 | pace << 6 | (repeat & 7) << 8 | (repeat >> 3) << 28 | (loan ? 1 << 11 : 0) | (lessons ? 1 << 12 : 0) | (extra & 0x7FFF) << 13 | (extra >>> 15) << 30; }
        public Arena.Setup setup() { Arena.Setup a = mode == Mode.ARENA ? Arena.Setup.unpack(extra) : null; return a == null ? Arena.Setup.FIRST : a; }
        public static Spec unpack(int v) {
            int m = v & 15;
            return m >= Mode.values().length ? null : new Spec(Mode.values()[m], Math.min(2, v >> 4 & 3), Math.min(2, v >> 6 & 3),
                    v >> 8 & 7 | (v >>> 28 & 3) << 3, (v >> 11 & 1) != 0, (v >> 12 & 1) != 0, v >>> 13 & 0x7FFF | (v >>> 30) << 15);
        }
    }

    private static final String FOE = "ohm_patio";
    public static final int COUNTDOWN = 40, LANTERN_TICKS = 600;
    private static final int ROOM_X = 4000, ROOM_GAP = 256;
    /** Onde se entra na primeira sala. */
    static final double DOOR_X = ROOM_X + 0.5 - 7;

    static final class Session {
        final int slot;
        Spec spec;
        Report report = new Report();
        CompoundTag before;
        final List<LivingEntity> foes = new ArrayList<>();
        final Map<UUID, Integer> states = new HashMap<>();
        final Map<UUID, Float> postures = new HashMap<>();
        int clock = -COUNTDOWN, respawn, swordHits, lanceHits;
        float flame = 1;
        boolean over, flameStage;
        /** Corpo de teste em uso (0.9.8): o do personagem volta na saída. */
        boolean body;
        Node preview;
        /** Bancada de treino (0.10.5): só o criador a tem, e só enquanto está na sala. */
        Lab lab;
        /** A arma da mão foi escolhida pelo jogador: abrir um poder não a troca. */
        boolean kit;
        /** Caminho em teste antes da escolha (0.10.0): um boneco ou uma criatura que volta, sem fim nem relatório. */
        com.ohm.progress.Path path;
        /** Prova com as armas do próprio viajante: conta principal e reserva, sejam quais forem. */
        boolean own;
        /** Arena: sala vazia à espera de um encontro, volta da porteira e os últimos cinco contatos (atravessam as repetições). */
        boolean idle;
        int gateBack = -1;
        /** Salas dos chefes: volta de cada comporta, giro da manivela e espera até ela servir de novo. */
        final int[] sluiceBack = {-1, -1};
        int crank, crankBack;
        /** 0.10.31: a sala do Badalo muda durante a luta, e a entrada inteira só passa uma vez. */
        SalaViva live;
        /** 0.10.39: o que se quebra no santuário de Ezran; nulo nas outras salas. */
        Santuario ruin;
        /** 0.10.34: o chefe que está encerrando a luta, e há quantos ticks. */
        com.ohm.entity.Palco last;
        int lastAge;
        /** O clipe próprio da queda está tocando: ele já traz o contato e o chão. */
        boolean fated;
        boolean entered;
        /** Ticks desde que a ponte parou (0.10.32); −1 se ainda está inteira. */
        int bridge = -1;
        /** Convidado (0.10.16): de quem é a sala. A luta, os inimigos e o relógio são do anfitrião; a bolsa e a volta são de cada um. */
        UUID host;
        final java.util.ArrayDeque<String> contacts = new java.util.ArrayDeque<>();
        /** Lição do apoio: passo, abertura dada e ainda não usada, e a última defesa certa. */
        int step;
        boolean opened, dodged;

        Session(int slot, Spec spec) { this.slot = slot; this.spec = spec; }
        boolean running() { return clock >= 0 && !over; }
        Vec3 centre() { return new Vec3(ROOM_X + slot * ROOM_GAP + 0.5, Layout.GROUND, setup().terrain().z() + 0.5); }
        Arena.Setup setup() { return spec.setup(); }
    }

    private static final Map<UUID, Session> open = new HashMap<>();

    private Yard() {}

    static Session session(ServerPlayer sp) { return open.isEmpty() ? null : open.get(sp.getUUID()); }
    public static boolean in(ServerPlayer sp) { return session(sp) != null; }
    /** Está na sala de outro jogador? */
    public static boolean guest(ServerPlayer sp) { Session s = session(sp); return s != null && s.host != null; }
    /** Pode usar a bancada, o arsenal e os poderes de treino: o criador e quem ele convidou, só para si. */
    public static boolean lab(ServerPlayer sp) { return guest(sp) || Arena.creator(sp); }
    public static boolean owns(Entity e) { return e != null && e.getPersistentData().getBoolean(FOE); }
    /** Nó emprestado pelo "Experimentar" (null fora dele). */
    public static Node preview(ServerPlayer sp) { Session s = session(sp); return s == null ? null : s.preview; }

    /** O jogador escolheu a própria arma: os próximos encontros não a trocam pela emprestada. */
    static void ownArms(ServerPlayer sp) {
        Session s = session(sp);
        if (s == null || !s.spec.loan) return;
        Spec p = s.spec;
        s.spec = new Spec(p.mode, p.plate, p.pace, p.repeat, false, p.lessons, p.extra);
        hud(sp, s);
    }

    /**
     * Corpo de teste da aba Corpo (0.9.8). Na campanha é só aparência enviada aos clientes: o perfil salvo não muda, então nem
     * uma queda do jogo o altera. No mundo da Arena, que não tem personagem de campanha, a escolha fica gravada.
     */
    public static void body(ServerPlayer sp, OhmProfile p) {
        Session s = session(sp);
        if (s == null || !Arena.creator(sp)) return;
        OhmProfile look = p.sanitized().asConfirmed();
        if (TestWorld.is(sp.server)) sp.setData(OhmAttachments.PROFILE, look);
        else s.body = true;
        // Quem pediu já mostra o corpo novo; a resposta atrasada de um clique desfaria o seguinte.
        for (ServerPlayer o : sp.server.getPlayerList().getPlayers()) if (o != sp) PacketDistributor.sendToPlayer(o, new Payloads.ProfileSync(sp.getUUID(), look));
    }

    static void chose(ServerPlayer sp) { Session s = session(sp); if (s != null) s.kit = true; }

    /**
     * "Experimentar" uma Manifestação (0.10.5): entra na sala, traz a arma que melhor a apresenta e põe o alvo móvel no trilho.
     * Quem já escolheu a própria arma fica com ela. O poder só vale depois disso, e a tela só o mostra quando a resposta chega.
     */
    public static void tryPower(ServerPlayer sp, int id) {
        com.ohm.combat.Powers.Power p = com.ohm.combat.Powers.Power.byId(id);
        if (p == com.ohm.combat.Powers.Power.NENHUMA) return;
        if (guest(sp)) { // a luta é do anfitrião: vem só a arma e o poder
            if (!session(sp).kit) Arsenal.give(sp, p.show());
            com.ohm.combat.Manifest.take(sp, id);
            return;
        }
        if (!Arena.creator(sp)) { Journey.say(sp, 1, "", "ohm.lab.so_criador"); return; }
        Session was = session(sp);
        boolean inside = was != null && was.spec.mode == Mode.ARENA;
        Arena.Terrain t = p == com.ohm.combat.Powers.Power.ORUN || p.secret() ? Arena.Terrain.MOINHO : inside && was.setup().terrain().hx <= 20 ? was.setup().terrain() : Arena.Terrain.PATIO;
        // Nhar aprende com o golpe que recebe: um Javali que repete só a cabeçada, comum e aceita na guarda.
        boolean body = p == com.ohm.combat.Powers.Power.NHAR;
        Arena.Setup a = new Arena.Setup(body ? Arena.Creature.JAVALI : Arena.Creature.ALVO, body ? 1 : 3, t, 0, false, false, 0);
        String no = Arena.request(sp, new Spec(Mode.ARENA, 0, body ? 0 : 1, body ? 1 : 0, false, false, a.pack()), false);
        Session s = session(sp);
        if (no != null || s == null) { Journey.say(sp, 1, "", no == null ? "ohm.patio.luta" : no); return; }
        if (!s.kit) Arsenal.give(sp, p.show());
        com.ohm.combat.Manifest.take(sp, id);
        Journey.say(sp, 1, "", "ohm.lab.provar." + p.id());
    }

    /** O ponto está dentro da sala deste jogador, com folga de {@code edge} até a parede? */
    public static boolean within(ServerPlayer sp, Vec3 at, double edge) {
        Session s = session(sp);
        if (s == null) return true;
        Vec3 c = s.centre();
        return Math.abs(at.x - c.x) <= s.setup().terrain().hx - edge && Math.abs(at.z - c.z) <= s.setup().terrain().hz - edge && at.y >= c.y - 1.2 && at.y <= c.y + s.setup().terrain().tall;
    }

    static Spec spec(ServerPlayer sp) { Session s = session(sp); return s == null ? null : s.spec; }
    /** Sala em que esta criatura foi criada. */
    static Session hosting(LivingEntity e) {
        for (Session s : open.values()) if (s.foes.contains(e)) return s;
        return null;
    }

    /** Este chefe luta numa sala daqui: a queda dele vira cena. */
    public static boolean stages(LivingEntity e) { return hosting(e) != null; }

    /** Sala sem encontro (Arena): o jogador fica, os inimigos somem. */
    public static void empty(ServerPlayer sp) {
        Session s = session(sp);
        if (s == null || s.host != null) return;
        clear(s);
        Lesson.replay(sp, false);
        s.idle = true;
        s.over = false;
        hud(sp, s);
    }

    // ------------------------------------------------------------------ entrada
    /** Pedido da tela do pátio. Perto do Garrick para entrar; de dentro, troca de exercício. */
    public static void request(ServerPlayer sp, int packed) {
        Spec spec = Spec.unpack(packed);
        if (spec == null) return;
        if (guest(sp)) { Journey.say(sp, 1, "", "ohm.arena.convidado"); return; }
        if (spec.mode == Mode.ARENA) {
            String no = Arena.request(sp, spec, false);
            if (no != null) Journey.say(sp, 1, "", no);
            return;
        }
        if (spec.mode.trial() || Guild.q2(sp) < 2) return;
        if (spec.mode.boss() && !Journey.data(sp).has(JourneyData.F_BOSS_DEFEATED)) return;
        if (!in(sp) && !City.nearYard(sp)) { Journey.say(sp, 1, "", "ohm.patio.longe"); return; }
        start(sp, spec, null);
    }

    public static void enter(ServerPlayer sp, Mode mode) { start(sp, new Spec(mode, 0, 1, 0, mode != Mode.APOIO || !com.ohm.combat.Support.ready(sp), false), null); }

    /** Lição do apoio encerrada pelo jogador: segue para a prova, se ela ainda não foi feita, ou sai. */
    public static void proceed(ServerPlayer sp) {
        Session s = session(sp);
        if (s == null || s.spec.mode != Mode.APOIO) return;
        if (!Guild.learned(sp)) Guild.mark(sp, Guild.SKIPPED);
        if (Guild.q2(sp) == 0) enter(sp, Guild.basics(sp) ? Mode.TRIAL_SHORT : Mode.TRIAL);
        else leave(sp);
    }

    /** "Experimentar" na árvore: o nó vale só aqui dentro, com a arma da família na mão. */
    public static void tryNode(ServerPlayer sp, int id) {
        Node n = Node.byId(id);
        if (n == null || n.tree.family == null || Guild.q2(sp) < 2 && !(in(sp) && lab(sp))) return;
        if (in(sp) && lab(sp) && session(sp).spec.mode == Mode.ARENA) { adopt(sp, n); return; }
        if (!in(sp) && !City.nearYard(sp)) { Journey.say(sp, 1, "", "ohm.patio.longe"); return; }
        // Nó que depende da defesa certa se experimenta contra o golpe; os outros, no boneco.
        boolean needsFoe = n == Node.ESPADA_REPLICA || n == Node.ESPADA_CONTRA || n == Node.ESPADA_VOLTA || n == Node.ESPADA_RETORNO || n == Node.LANCA_CONTRA || n == Node.LANCA_ROTA || n == Node.LANCA_PASSO;
        start(sp, new Spec(n.tree == Node.Tree.FOCO ? Mode.SURVIVE : needsFoe ? Mode.BLUE : Mode.DUMMY, 0, 1, 0, true, false), n); // o Abrigo só segura golpe comum
    }

    /** Na Arena do Criador o ramo troca sem desfazer o encontro (0.10.4). A arma da família vem à mão se outra estiver nela; tudo sai com a cópia. */
    private static void adopt(ServerPlayer sp, Node n) {
        Session s = session(sp);
        com.ohm.combat.Support.cancel(sp);
        s.preview = null;
        if (s.lab != null && !n.free() && !s.lab.build.has(n)) Lab.toggle(sp, n);
        Arms.Profile held = Arms.of(sp.getMainHandItem());
        if (held == null || held.family() != n.tree.family) {
            com.ohm.progress.Path p = com.ohm.progress.Path.ALL.stream().filter(q -> q.family() == n.tree.family && q.available()).findFirst().orElse(null);
            int at = p == null ? -1 : put(sp, p.sample());
            if (at >= 0) {
                Loadout.assign(sp, Loadout.Role.PRINCIPAL.id << 8 | 36 + at);
                sp.getInventory().selected = at;
                sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(at));
            }
        }
        hud(sp, s);
    }

    public static boolean trying(ServerPlayer sp) { Session s = session(sp); return s != null && s.path != null; }

    /** Experimentar um caminho: a arma dele na mão, contra o boneco ou contra um inimigo da estrada. A saída devolve tudo. */
    public static void tryPath(ServerPlayer sp, com.ohm.progress.Path path, boolean foe) {
        start(sp, new Spec(!foe ? Mode.DUMMY : path.family() == Family.FOCO ? Mode.SURVIVE : Mode.BLUE, 0, 1, 0, false, false), null);
        Session s = session(sp);
        if (s == null) return;
        s.path = path;
        int own = path.own(sp.getInventory()), at = own >= 0 && own < 9 ? own : put(sp, path.sample());
        if (at >= 0) {
            Loadout.assign(sp, Loadout.Role.PRINCIPAL.id << 8 | 36 + at);
            sp.getInventory().selected = at;
            sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(at));
        }
        hud(sp, s);
    }

    public static void pathFoe(ServerPlayer sp, boolean foe) { if (trying(sp)) tryPath(sp, session(sp).path, foe); }

    static void start(ServerPlayer sp, Spec spec, Node preview) {
        if (!sp.isAlive() || sp.isSpectator() || sp.level().dimension() != Layout.ELDHOLLOW) return;
        Session s = session(sp);
        if (s != null && s.host != null) return;
        if (s == null) {
            if (Rest.inCombat(sp) || Talk.busy(sp)) { Journey.say(sp, 1, "", "ohm.patio.luta"); return; }
            Mounts.stow(sp);
            if (sp.isPassenger()) sp.stopRiding();
            sp.closeContainer();
            int slot = 0;
            while (taken(slot)) slot++;
            s = new Session(slot, spec);
            com.ohm.combat.Support.cancel(sp);
            sp.setData(OhmAttachments.YARD, snapshot(sp)); // primeiro a cópia, depois qualquer mudança
            open.put(sp.getUUID(), s);
            if (Arena.creator(sp)) s.lab = new Lab(sp);
        } else {
            clear(s);
            com.ohm.combat.Support.cancel(sp); // antes de mexer na bolsa: um golpe em curso está com a arma da reserva na mão
        }
        s.spec = spec;
        s.path = null;
        s.own = false;
        s.step = 0;
        Arena.room(sp.serverLevel(), s.centre(), s.setup().terrain());
        s.preview = preview;
        if ((spec.mode.trial() || spec.mode == Mode.APOIO && spec.loan) && com.ohm.campaign.Stand.chosen(Guild.tag(sp))) s.own = ownPair(sp);
        if (spec.loan && !s.own) loan(sp, preview == null ? null : preview.tree.family);
        restart(sp);
    }

    private static boolean taken(int slot) {
        for (Session s : open.values()) if (s.slot == slot) return true;
        return false;
    }

    private static void loan(ServerPlayer sp, Family first) {
        boolean lance = first == Family.LANCA;
        int a = put(sp, new ItemStack(OhmItems.ESPADA_VIAGEM.get())), b = put(sp, new ItemStack(OhmItems.LANCA_PATRULHA.get()));
        if (first != null && first != Family.ESPADA && !lance) for (com.ohm.progress.Path p : com.ohm.progress.Path.ALL) if (p.family() == first && p.available()) {
            int own = p.own(sp.getInventory()); // nó de outra família: a arma dela na principal, a espada na reserva
            b = own >= 0 && own < 9 ? own : put(sp, p.lend());
            lance = true;
        }
        if (a >= 0) Loadout.assign(sp, (lance ? Loadout.Role.SECUNDARIA : Loadout.Role.PRINCIPAL).id << 8 | (a < 9 ? 36 + a : a));
        if (b >= 0) Loadout.assign(sp, (lance ? Loadout.Role.PRINCIPAL : Loadout.Role.SECUNDARIA).id << 8 | (b < 9 ? 36 + b : b));
        int hand = Loadout.slotOf(sp.getInventory(), Loadout.Role.PRINCIPAL);
        if (hand >= 0 && hand < 9) {
            sp.getInventory().selected = hand;
            sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(hand));
        }
    }

    /** Prova com o caminho escolhido: a arma dele e a reserva do viajante; sem reserva, o suporte empresta uma. */
    private static boolean ownPair(ServerPlayer sp) {
        var inv = sp.getInventory();
        int main = Loadout.slotOf(inv, Loadout.Role.PRINCIPAL);
        if (main < 0) return false;
        if (Loadout.slotOf(inv, Loadout.Role.SECUNDARIA) >= 0) return true;
        Arms.Profile a = Arms.of(inv.items.get(main));
        int b = put(sp, new ItemStack(a != null && a.family() == Family.ESPADA ? OhmItems.LANCA_PATRULHA.get() : OhmItems.ESPADA_VIAGEM.get()));
        if (b < 0 || b == main) return false;
        Loadout.assign(sp, Loadout.Role.PRINCIPAL.id << 8 | (main < 9 ? 36 + main : main));
        Loadout.assign(sp, Loadout.Role.SECUNDARIA.id << 8 | 36 + b);
        return true;
    }

    /** Coloca a arma emprestada na barra. Sem espaço, ocupa o lugar de um item comum: a cópia devolve tudo na saída. */
    private static int put(ServerPlayer sp, ItemStack st) {
        var items = sp.getInventory().items;
        for (int i = 0; i < 9; i++) if (items.get(i).is(st.getItem()) && Arms.of(items.get(i)) != null) return i;
        for (int i = 0; i < 9; i++) if (items.get(i).isEmpty()) { items.set(i, st); return i; }
        for (int i = 8; i >= 0; i--) if (Arms.of(items.get(i)) == null) { items.set(i, st); return i; }
        return -1;
    }

    // ------------------------------------------------------------------ encontro
    /** Recomeça só o exercício: vida, doses e Energia cheias, inimigos novos, relatório limpo. */
    public static void restart(ServerPlayer sp) {
        Session s = session(sp);
        if (s == null || !sp.isAlive()) return;
        if (s.host != null) { ready(sp, s); return; }
        clear(s);
        s.report = new Report();
        s.clock = -COUNTDOWN;
        s.respawn = s.swordHits = s.lanceHits = 0;
        s.flame = 1;
        s.over = s.idle = s.opened = s.dodged = false;
        s.gateBack = -1;
        s.sluiceBack[0] = s.sluiceBack[1] = -1;
        s.crank = s.crankBack = 0;
        s.flameStage = s.spec.mode == Mode.LANTERN || s.spec.mode == Mode.TRIAL_SHORT;
        full(sp);
        Lesson.replay(sp, s.spec.lessons);
        if (s.spec.mode == Mode.APOIO && s.step == 0) Lesson.replay(sp, Lesson.SUPPORT_SEEN); // o cartão abre de novo no primeiro aparo
        Vec3 c = s.centre();
        sp.teleportTo(sp.serverLevel(), c.x - (s.spec.mode == Mode.ARENA && s.setup().creature() == Arena.Creature.EZRAN && s.setup().terrain() == Arena.Terrain.SANTUARIO ? 17 : 7), c.y, c.z, Set.of(), -90, 0);
        lamp(sp.serverLevel(), c, s.flameStage);
        Arena.gate(sp.serverLevel(), c, s.spec.mode == Mode.ARENA && s.setup().creature() == Arena.Creature.JAVALI);
        Arena.shut(sp.serverLevel(), c, s.setup().terrain());
        PonteParada.reset(sp.serverLevel(), c, s.setup().terrain());
        s.bridge = -1;
        s.last = null;
        s.live = SalaViva.of(s.setup().terrain());
        if (s.live != null) s.live.reset(sp.serverLevel(), c);
        s.ruin = s.setup().terrain() == Arena.Terrain.SANTUARIO ? new Santuario(sp.serverLevel(), c, s.live) : null;
        if (s.ruin != null) s.ruin.reset();
        Journey.sync(sp);
        com.ohm.progress.Progress.sync(sp);
        hud(sp, s);
    }

    private static void full(ServerPlayer sp) {
        com.ohm.combat.Support.cancel(sp);
        com.ohm.combat.Fresh.all(sp);
        sp.removeAllEffects();
        sp.clearFire();
        sp.setHealth(sp.getMaxHealth());
        sp.getFoodData().setFoodLevel(20);
        sp.setData(OhmAttachments.RESONANCE, 3);
        Rest.refill(sp);
        com.ohm.combat.Vigor.restore(sp, 100);
    }

    // ------------------------------------------------------------------ segundo jogador (0.10.16)
    /** Convidado → anfitrião. Vale enquanto o anfitrião estiver na sala. */
    private static final Map<UUID, UUID> invites = new HashMap<>();
    private static final int GUESTS = 3;

    private static List<ServerPlayer> guests(ServerPlayer host) {
        List<ServerPlayer> l = new ArrayList<>();
        for (ServerPlayer o : host.server.getPlayerList().getPlayers()) if (open.get(o.getUUID()) instanceof Session s && host.getUUID().equals(s.host)) l.add(o);
        return l;
    }

    /** Devolve o motivo da recusa, ou nulo. */
    static String invite(ServerPlayer host, ServerPlayer who) {
        Session s = session(host);
        if (s == null || s.host != null || s.spec.mode != Mode.ARENA) return "ohm.arena.nao_esta";
        if (who == host || in(who)) return "ohm.arena.convite.ocupado";
        if (guests(host).size() >= GUESTS) return "ohm.arena.lotada";
        invites.put(who.getUUID(), host.getUUID());
        who.sendSystemMessage(net.minecraft.network.chat.Component.translatable("ohm.arena.convite", host.getDisplayName()).append(" ")
                .append(net.minecraft.network.chat.Component.translatable("ohm.arena.convite.aceitar").withStyle(st -> st.withColor(0xC9A55A).withUnderlined(true)
                        .withClickEvent(new net.minecraft.network.chat.ClickEvent(net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND, "/ohm arena aceitar")))));
        return null;
    }

    /** Entra na sala de quem convidou, com cópia própria da bolsa, da vida e do lugar. Nada volta para a campanha dele. */
    static String accept(ServerPlayer sp) {
        UUID by = invites.get(sp.getUUID());
        ServerPlayer host = by == null ? null : sp.server.getPlayerList().getPlayer(by);
        Session h = host == null ? null : session(host);
        if (h == null || h.host != null || h.spec.mode != Mode.ARENA) { invites.remove(sp.getUUID()); return "ohm.arena.convite.vencido"; }
        if (!sp.isAlive() || sp.isSpectator() || in(sp)) return "ohm.arena.convite.ocupado";
        if (guests(host).size() >= GUESTS) return "ohm.arena.lotada";
        boolean test = TestWorld.is(sp.server);
        if (!test) { // na campanha, as mesmas portas de quem entra sozinho
            if (sp.level().dimension() != Layout.ELDHOLLOW) return "ohm.arena.fora";
            if (Journey.data(sp).stage() < JourneyData.FREE) return "ohm.arena.cedo";
            if (Rest.inCombat(sp) || Talk.busy(sp)) return "ohm.patio.luta";
        }
        Mounts.stow(sp);
        if (sp.isPassenger()) sp.stopRiding();
        sp.closeContainer();
        com.ohm.combat.Support.cancel(sp);
        if (test) TestWorld.prepare(sp);
        sp.setData(OhmAttachments.YARD, snapshot(sp));
        Session s = new Session(h.slot, h.spec);
        s.host = by;
        s.lab = new Lab(sp);
        open.put(sp.getUUID(), s);
        copy(s, h);
        ready(sp, s);
        com.ohm.campaign.Guild.sync(sp); // o painel abre com o arsenal
        return null;
    }

    private static void copy(Session s, Session h) { s.spec = h.spec; s.clock = h.clock; s.idle = h.idle; s.over = h.over; }

    /** Começo da luta para o convidado: inteiro e ao lado da entrada. */
    private static void ready(ServerPlayer sp, Session s) {
        full(sp);
        Vec3 c = s.centre();
        sp.teleportTo(sp.server.getLevel(Layout.ELDHOLLOW), c.x - 7, c.y, c.z + 2.5, Set.of(), -90, 0);
        Journey.sync(sp);
        com.ohm.progress.Progress.sync(sp);
        hud(sp, s);
    }

    /** O convidado segue a sala do anfitrião: terreno, começo e fim. Sem anfitrião, volta para onde estava. */
    private static void follow(ServerPlayer sp, Session s) {
        Session h = open.get(s.host);
        if (h == null || h.spec.mode != Mode.ARENA) { leave(sp); return; }
        boolean again = h.clock < s.clock || h.setup().terrain() != s.setup().terrain(), told = h.idle != s.idle || h.over != s.over || h.spec != s.spec;
        copy(s, h);
        if (again) { ready(sp, s); return; }
        Vec3 c = s.centre();
        if (sp.level().dimension() != Layout.ELDHOLLOW || Math.abs(sp.getX() - c.x) > s.setup().terrain().hx + 4 || Math.abs(sp.getZ() - c.z) > s.setup().terrain().hz + 3 || sp.getY() < c.y - 4
                || Arena.leaving(sp, c, s.setup().terrain())) { leave(sp); return; }
        Lab.tick(sp, s);
        if (told || sp.tickCount % 10 == 0) hud(sp, s);
    }

    private static void clear(Session s) {
        for (LivingEntity e : s.foes) if (!e.isRemoved()) e.discard();
        s.foes.clear();
        s.states.clear();
        s.postures.clear();
    }

    static <T extends Mob> T foe(Session s, T e, double dx, double dz) {
        if (e == null) return null;
        Vec3 c = s.centre();
        e.getPersistentData().putBoolean(FOE, true);
        e.moveTo(c.x + dx, c.y, c.z + dz, 90, 0);
        e.setYBodyRot(90);
        e.setYHeadRot(90);
        s.foes.add(e);
        return e;
    }

    private static void crawler(Session s, ServerLevel lvl, int style, double dx, double dz) {
        Rastejante r = foe(s, OhmEntities.RASTEJANTE.get().create(lvl), dx, dz);
        if (r == null) return;
        r.asTrial(style);
        lvl.addFreshEntity(r);
    }

    private static void spawn(ServerPlayer sp, Session s) {
        ServerLevel lvl = sp.serverLevel();
        switch (s.spec.mode) {
            case ARENA -> Arena.spawn(s, lvl);
            case APOIO -> crawler(s, lvl, s.step == 0 ? 1 : s.step == 1 ? 2 : 0, 6 + Math.min(1, s.step), 0);
            case DUMMY -> dummy(s, lvl, 0, 0, 0);
            case TRIAL -> { if (s.flameStage) crawler(s, lvl, 1, 9, 0); else dummy(s, lvl, 0, 0, 0); }
            case BLUE, SURVIVE -> crawler(s, lvl, s.spec.mode == Mode.BLUE ? 1 : 0, 6, 0);
            case RED -> crawler(s, lvl, 2, 7, 0);
            case PAIR -> { crawler(s, lvl, 1, 6, -5); crawler(s, lvl, 2, 7, 5); }
            case LANTERN, TRIAL_SHORT -> crawler(s, lvl, 1, 9, 0);
            case POSTURE -> crawler(s, lvl, 0, 6, 0);
            default -> {
                Devorador d = foe(s, OhmEntities.DEVORADOR.get().create(lvl), 8, 0);
                if (d == null) return;
                d.asMemory(BlockPos.containing(s.centre()), Math.max(0, s.spec.mode.ordinal() - Mode.BOSS_P1.ordinal()), s.spec.repeat, s.spec.pace);
                lvl.addFreshEntity(d);
            }
        }
    }

    /** @param rail meio curso do trilho, em blocos: 0 fica parado */
    static void dummy(Session s, ServerLevel lvl, double dx, double dz, double rail) {
        Boneco b = foe(s, OhmEntities.BONECO.get().create(lvl), dx, dz);
        if (b == null) return;
        b.plate(s.spec.plate);
        b.slide(rail);
        lvl.addFreshEntity(b);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        Session s = session(sp);
        if (s == null) return;
        if (s.host != null) { follow(sp, s); return; }
        Vec3 c = s.centre();
        if (sp.level().dimension() != Layout.ELDHOLLOW || Math.abs(sp.getX() - c.x) > s.setup().terrain().hx + 4 || Math.abs(sp.getZ() - c.z) > s.setup().terrain().hz + 3 || sp.getY() < c.y - 4) {
            // Fora da sala por qualquer motivo (comando, outro mod): encerra pelo caminho seguro.
            leave(sp);
            return;
        }
        if (Arena.leaving(sp, c, s.setup().terrain())) { leave(sp); return; } // atravessou a porta azul
        if (s.last != null && !s.over) { farewell(sp, s); return; }
        Lab.tick(sp, s);
        if (s.over || s.idle) return;
        // Um cartão de lição aberto para este exercício inteiro, inclusive o relógio.
        for (LivingEntity f : s.foes) if (Lesson.holds(f)) return;
        if (s.clock == -1 && Arena.dormant(sp, s, guests(sp))) { if (sp.tickCount % 20 == 0) hud(sp, s); return; } // o relógio espera quem ainda não chegou ao meio
        s.clock++;
        Arena.tick(sp.serverLevel(), s);
        if (s.clock == 0) spawn(sp, s);
        if (s.clock < 0) { if (s.clock % 10 == 0) hud(sp, s); return; }
        count(s);
        advance(sp, s);
        if (!s.over && s.clock % 10 == 0) hud(sp, s);
    }

    /** Golpes que chegaram ao fim, contados pelo estado da criatura: vale mesmo quando ninguém foi atingido. */
    private static void count(Session s) {
        for (LivingEntity f : s.foes) {
            if (f instanceof com.ohm.combat.Poised q) { // só o que subiu desde o tick anterior; a recuperação dele não desconta
                float v = q.posture(), old = s.postures.getOrDefault(f.getUUID(), 0f);
                if (v > old) s.report.posture += v - old;
                else if (q.broken() && s.states.getOrDefault(f.getUUID(), 6) != 6) s.report.posture += Math.max(0, q.maxPosture() - old); // quebrou: a barra zera no mesmo tick
                s.postures.put(f.getUUID(), v);
            }
            int now = f instanceof com.ohm.combat.Poised r ? r.state() : f instanceof Devorador d ? 100 + d.state() : -1;
            Integer was = s.states.put(f.getUUID(), now);
            if (was == null || was == now) continue;
            if (was == Rastejante.ACTIVE || was == 100 + Devorador.ACTIVE) s.report.attacks++;
            if (now == Rastejante.BROKEN || now == 100 + Devorador.STUNNED) {
                s.report.breaks++;
                if (s.report.firstBreak < 0) s.report.firstBreak = s.clock;
            }
        }
    }

    private static void advance(ServerPlayer sp, Session s) {
        ServerLevel lvl = sp.serverLevel();
        boolean alive = false;
        for (LivingEntity f : s.foes) alive |= f.isAlive();
        Mode m = s.spec.mode;
        if (s.path != null) { // sem vitória: cai um, vem outro
            if (!alive && ++s.respawn >= 40) { s.respawn = 0; clear(s); spawn(sp, s); }
            return;
        }
        if (m == Mode.TRIAL && !s.flameStage) {
            if (s.swordHits >= 3 && s.lanceHits >= 3) {
                clear(s);
                s.flameStage = true;
                s.clock = -COUNTDOWN;
                lamp(lvl, s.centre(), true);
                Journey.say(sp, 1, "", "ohm.patio.prova.chama");
            }
            return;
        }
        if (s.flameStage) {
            Vec3 c = s.centre();
            boolean near = false;
            for (LivingEntity f : s.foes) near |= f.isAlive() && f.position().distanceTo(c) < 3 && f instanceof Rastejante r && r.state() != Rastejante.BROKEN && r.state() != Rastejante.EMERGE;
            s.flame = Math.max(0, Math.min(1, s.flame + (near ? -1f / 100 : 1f / 400))); // 5 s com um inimigo em cima apagam a chama
            if (s.flame <= 0) { end(sp, false); return; }
            if (s.clock == LANTERN_TICKS / 2) crawler(s, lvl, 2, 9, s.clock % 2 == 0 ? 7 : -7);
            if (!alive && ++s.respawn >= 40) { s.respawn = 0; crawler(s, lvl, 1, 9, (s.clock % 13) - 6); }
            if (s.clock >= LANTERN_TICKS) end(sp, true);
            return;
        }
        switch (m) {
            case DUMMY -> { }
            case ARENA -> {
                String prize = Arena.prize(s);
                if (prize != null) for (LivingEntity f : s.foes) if (f instanceof com.ohm.entity.Palco k && f.deathTime == k.floored() + 14) {
                    com.ohm.equip.Trophies.rise(sp, prize, f);
                    for (ServerPlayer o : guests(sp)) com.ohm.equip.Trophies.rise(o, prize, f);
                }
                if (Arena.finished(s, alive)) end(sp, true);
            }
            case APOIO -> {
                if (s.opened && !com.ohm.combat.Support.waiting(sp) && !com.ohm.combat.Support.active(sp)) { // passou sem usar: outra chance no próximo golpe
                    s.opened = false;
                    if (s.step < 2) Journey.say(sp, 1, "", "ohm.patio.apoio.perdeu");
                }
                if (!alive && ++s.respawn >= 24) { s.respawn = 0; clear(s); spawn(sp, s); }
            }
            case POSTURE -> {
                if (s.report.breaks >= 3) end(sp, true);
                else if (s.clock >= 1200) end(sp, false);
                else if (!alive && ++s.respawn >= 20) { s.respawn = 0; crawler(s, lvl, 0, 6, (s.clock % 9) - 4); }
            }
            case SURVIVE -> {
                if (s.report.doses > 0) end(sp, false);
                else if (s.report.attacks >= 5) end(sp, true);
                else if (!alive && ++s.respawn >= 20) { s.respawn = 0; crawler(s, lvl, 0, 6, 0); }
            }
            case BOSS_P1, BOSS_P2 -> {
                if (!alive || s.foes.get(0) instanceof Devorador d && d.past(m == Mode.BOSS_P1 ? 1 : 2)) end(sp, true);
            }
            default -> { if (!alive && !hushed(s)) end(sp, true); }
        }
    }

    /** A abertura do apoio começou a contar. */
    public static void opened(ServerPlayer sp) { Session s = session(sp); if (s != null) s.opened = true; }

    /** Golpe de apoio acertado na lição: aparo no primeiro passo, esquiva perfeita no segundo, depois treino livre. */
    public static void supported(ServerPlayer sp) {
        Session s = session(sp);
        if (s == null || s.spec.mode != Mode.APOIO || !s.running()) return;
        s.opened = false;
        if (s.step > 1 || s.dodged != (s.step == 1)) return;
        s.step++;
        Journey.say(sp, 3, "ohm.npc.garrick", "ohm.fala.garrick.apoio.b" + s.step);
        if (s.step == 2) Guild.mark(sp, Guild.LEARNED);
        s.respawn = -30; // tempo de ouvir antes do próximo
        for (LivingEntity e : s.foes) e.discard();
        hud(sp, s);
    }

    /** Fecha o exercício e mostra o relatório; o jogador continua na sala para repetir, trocar ou sair. */
    private static void end(ServerPlayer sp, boolean won) {
        Session s = session(sp);
        if (s != null && s.host != null) { ready(sp, s); return; } // o convidado que cai volta à entrada; a luta segue
        if (s == null || s.over) return;
        s.over = true;
        clear(s);
        com.ohm.combat.Support.cancel(sp);
        sp.setHealth(sp.getMaxHealth());
        sp.clearFire();
        CompoundTag t = s.report.tag(s.spec.mode, Math.max(0, s.clock), won);
        t.putInt("pedido", s.spec.pack());
        if (s.before != null && s.before.getInt("modo") == s.spec.mode.ordinal()) t.put("anterior", s.before);
        if (s.report.altered != 0) t.putInt("alterado", s.report.altered);
        t.putInt("modelo", Lab.bodyPays(sp) ? 1 : 0);
        com.ohm.combat.Manifest.report(sp, t);
        CompoundTag keep = t.copy();
        keep.remove("anterior");
        s.before = keep;
        if (s.spec.mode == Mode.ARENA && s.setup().creature().species() != null) com.ohm.creature.Bestiary.trained(sp, s.setup().creature().species());
        PacketDistributor.sendToPlayer(sp, new Payloads.State("relatorio", t));
        if (won && s.spec.mode.trial()) Guild.trialDone(sp);
        String prize = won && s.spec.mode == Mode.ARENA ? Arena.prize(s) : null;
        if (prize != null) {
            com.ohm.equip.Trophies.won(sp, prize);
            for (ServerPlayer o : guests(sp)) com.ohm.equip.Trophies.won(o, prize);
        }
    }

    static void show(ServerPlayer sp) { Session s = session(sp); if (s != null) hud(sp, s); }

    private static void hud(ServerPlayer sp, Session s) {
        CompoundTag t = new CompoundTag();
        if (s.lab != null && s.spec.mode == Mode.ARENA) t.putInt("bancada", s.lab.shown());
        t.putInt("modo", s.spec.mode.ordinal());
        t.putInt("pedido", s.spec.pack());
        t.putInt("relogio", s.clock);
        if (s.flameStage) t.putFloat("chama", s.flame);
        if (s.spec.mode == Mode.TRIAL && !s.flameStage) { t.putInt("espada", Math.min(3, s.swordHits)); t.putInt("lanca", Math.min(3, s.lanceHits)); t.putBoolean("proprias", s.own); }
        if (s.path != null) t.putString("caminho", s.path.id());
        t.putInt("posturas", s.report.breaks);
        t.putInt("ataques", s.report.attacks);
        t.putFloat("dano", s.report.dealt);
        t.putFloat("postura", s.report.posture);
        t.putFloat("vigor", s.report.vigor);
        t.putInt("energia", s.report.energy);
        if (s.preview != null) t.putInt("no", s.preview.ordinal());
        if (s.idle) t.putBoolean("livre", true);
        if (s.clock == -1 && s.ruin != null) t.putBoolean("dorme", true);
        if (Vitrine.showing(sp)) t.putBoolean("vitrine", true);
        if (s.spec.mode == Mode.APOIO) t.putInt("passo", s.step);
        if (!s.contacts.isEmpty()) t.putString("contatos", String.join(";", s.contacts));
        PacketDistributor.sendToPlayer(sp, new Payloads.State("patio", t));
    }

    /** Imunidade do modo criador: o golpe é resolvido e medido, mas não fere. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void immune(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (open.isEmpty()) return;
        if (event.getSource().is(net.minecraft.world.damagesource.DamageTypes.HOT_FLOOR) && event.getEntity().getX() > ROOM_X - 64) { // 0.10.45: a caldeira é o chão da luta
            Session at = event.getEntity() instanceof ServerPlayer p ? session(p) : null;
            if (at == null || at.ruin != null && !at.ruin.burns(event.getEntity().getOnPos())) { event.setCanceled(true); return; }
        }
        if (!(event.getEntity() instanceof ServerPlayer sp) || !in(sp)) return;
        if (event.getSource().getEntity() instanceof ServerPlayer o && o != sp) { event.setCanceled(true); return; } // aqui dentro os dois são aliados
        if (hushed(session(sp)) && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) { event.setCanceled(true); return; }
        if (!session(sp).setup().immune()) return;
        if (!event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) event.setCanceled(true);
    }

    // ------------------------------------------------------------------ saída e proteção do progresso
    static CompoundTag snapshot(ServerPlayer sp) {
        CompoundTag t = new CompoundTag();
        t.put("bolsa", sp.getInventory().save(new ListTag()));
        t.putInt("mao", sp.getInventory().selected);
        t.putFloat("vida", sp.getHealth());
        t.putFloat("absorcao", sp.getAbsorptionAmount());
        t.putInt("fome", sp.getFoodData().getFoodLevel());
        t.putFloat("vigor", com.ohm.compat.EpicFightServer.stamina100(sp)); // −1 sem o Epic Fight
        t.putInt("doses", sp.getData(OhmAttachments.POTIONS));
        t.putInt("energia", sp.getData(OhmAttachments.ENERGY));
        t.putInt("carga", sp.getData(OhmAttachments.RESONANCE));
        ListTag fx = new ListTag();
        sp.getActiveEffects().forEach(e -> fx.add(e.save()));
        t.put("efeitos", fx);
        t.putDouble("x", sp.getX());
        t.putDouble("y", sp.getY());
        t.putDouble("z", sp.getZ());
        t.putFloat("giro", sp.getYRot());
        t.putString("mundo", sp.level().dimension().location().toString());
        return t;
    }

    private static void restore(ServerPlayer sp, boolean online) {
        CompoundTag t = sp.getData(OhmAttachments.YARD);
        if (t.isEmpty()) return;
        body(sp, t);
        if (t.contains("vigor")) {
            float vigor = t.getFloat("vigor");
            com.ohm.combat.Vigor.recall(sp, vigor);
            // Ao entrar no mundo o Epic Fight ainda está montando o jogador: repete um instante depois.
            if (online && !in(sp)) sp.server.tell(new net.minecraft.server.TickTask(sp.server.getTickCount(), () -> { if (!in(sp)) com.ohm.combat.Vigor.recall(sp, vigor); }));
        }
        double x = t.getDouble("x"), y = t.getDouble("y"), z = t.getDouble("z");
        float yaw = t.getFloat("giro");
        var from = t.contains("mundo") ? net.minecraft.resources.ResourceLocation.tryParse(t.getString("mundo")) : null;
        ServerLevel lvl = from == null ? null : sp.server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, from));
        if (lvl == null) lvl = sp.server.getLevel(Layout.ELDHOLLOW);
        if (!online && lvl != sp.level()) return; // desconectando de outra dimensão: a cópia fica no arquivo e volta na próxima entrada
        sp.setData(OhmAttachments.YARD, new CompoundTag());
        if (online && lvl != null) {
            sp.teleportTo(lvl, x, y, z, Set.of(), yaw, 0);
            shown(sp);
        } else sp.moveTo(x, y, z, yaw, 0); // desconectando: o arquivo é gravado logo depois, já com tudo de volta
    }

    /** Devolve uma cópia sem sair da sala (Vitrine). @param place volta também ao lugar */
    static void dress(ServerPlayer sp, CompoundTag t, boolean place) {
        body(sp, t);
        com.ohm.combat.Vigor.recall(sp, t.getFloat("vigor"));
        if (place) sp.teleportTo(sp.serverLevel(), t.getDouble("x"), t.getDouble("y"), t.getDouble("z"), Set.of(), t.getFloat("giro"), sp.getXRot());
        shown(sp);
    }

    private static void shown(ServerPlayer sp) {
        sp.inventoryMenu.broadcastFullState();
        sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(sp.getInventory().selected));
        Journey.sync(sp);
    }

    private static void body(ServerPlayer sp, CompoundTag t) {
        sp.getInventory().load(t.getList("bolsa", Tag.TAG_COMPOUND));
        sp.getInventory().selected = t.getInt("mao");
        sp.removeAllEffects();
        for (Tag e : t.getList("efeitos", Tag.TAG_COMPOUND)) {
            var fx = net.minecraft.world.effect.MobEffectInstance.load((CompoundTag) e);
            if (fx != null) sp.addEffect(fx);
        }
        sp.setHealth(Math.max(1, t.getFloat("vida")));
        sp.setAbsorptionAmount(t.getFloat("absorcao"));
        sp.getFoodData().setFoodLevel(t.getInt("fome"));
        sp.setData(OhmAttachments.POTIONS, t.getInt("doses"));
        sp.setData(OhmAttachments.ENERGY, t.getInt("energia"));
        sp.setData(OhmAttachments.RESONANCE, t.getInt("carga"));
    }

    public static void leave(ServerPlayer sp) {
        // No mundo da Arena não há para onde voltar: a porta leva ao meio da sala, vazia.
        if (in(sp) && !guest(sp) && TestWorld.is(sp.server) && Arena.creator(sp) && Arena.open(sp) == null) return;
        if (in(sp)) Vitrine.back(sp, false);
        Session s = open.remove(sp.getUUID());
        if (s == null) return;
        for (ServerPlayer o : guests(sp)) leave(o);
        invites.values().removeIf(sp.getUUID()::equals);
        clear(s);
        com.ohm.combat.Support.cancel(sp); // a arma emprestada ao apoio volta antes de a cópia ser devolvida
        Lesson.replay(sp, false);
        sp.closeContainer();
        restore(sp, true);
        if (s.body) PacketDistributor.sendToAllPlayers(new Payloads.ProfileSync(sp.getUUID(), sp.getData(OhmAttachments.PROFILE)));
        PacketDistributor.sendToPlayer(sp, new Payloads.State("patio", new CompoundTag()));
        if (s.host != null) com.ohm.campaign.Guild.sync(sp);
        com.ohm.progress.Progress.sync(sp); // a árvore da campanha volta a ser a que vale
        if (Guild.q2(sp) == 1) Journey.say(sp, 1, "", "ohm.dica.garrick.volta");
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        Vitrine.gone(sp);
        Session s = open.remove(sp.getUUID());
        invites.remove(sp.getUUID());
        if (s == null) return;
        for (ServerPlayer o : guests(sp)) leave(o);
        invites.values().removeIf(sp.getUUID()::equals);
        clear(s);
        com.ohm.combat.Support.cancel(sp); // a ordem importa: primeiro a arma volta, depois a cópia substitui a bolsa
        restore(sp, false);
    }

    /** O servidor caiu com alguém lá dentro: a cópia estava no arquivo do jogador e volta agora. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && !in(sp)) restore(sp, true);
    }

    /** Cair no pátio encerra o exercício. Não é morte: nada da campanha a vê. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void death(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || !in(sp)) return;
        event.setCanceled(true);
        Session s = session(sp);
        if (s.last != null) { sp.setHealth(1); return; }
        if (s.host == null && !s.over && !trying(sp) && slayer(s, event.getSource().getEntity()) instanceof com.ohm.entity.Palco k) { // 0.10.34: o golpe que mataria vira o golpe final
            s.last = k;
            s.lastAge = 0;
            sp.setHealth(1);
            sp.clearFire();
            return;
        }
        sp.setHealth(sp.getMaxHealth());
        if (trying(sp)) restart(sp); // experimentar não tem derrota
        else end(sp, false);
    }

    /** Quem deu o golpe é um chefe vivo desta sala? */
    private static Entity slayer(Session s, Entity by) {
        return by instanceof com.ohm.entity.Palco && by instanceof LivingEntity e && com.ohm.creature.Rank.of(e) == com.ohm.creature.Rank.BOSS && e.isAlive() && s.foes.contains(e) ? e : null;
    }

    /** Durante a queda do chefe e o golpe final ninguém se fere: a luta já se decidiu. */
    private static boolean hushed(Session s) {
        Session h = s.host == null ? s : open.get(s.host);
        if (h == null) return false;
        if (h.last != null) return true;
        for (LivingEntity f : h.foes) if (f instanceof com.ohm.entity.Palco && !f.isAlive() && !f.isRemoved()) return true;
        return false;
    }

    /** O golpe final, visto do jogador: o corpo cede, é atingido e fica no chão; só então vem o relatório. */
    private static void farewell(ServerPlayer sp, Session s) {
        LivingEntity e = (LivingEntity) s.last;
        int t = s.lastAge++;
        if (!e.isAlive() || e.isRemoved() || t >= com.ohm.entity.Palco.END) { s.last = null; sp.setHealth(sp.getMaxHealth()); end(sp, false); return; }
        if (t == 0) {
            com.ohm.combat.Support.cancel(sp);
            s.last.finish(sp);
            PacketDistributor.sendToPlayer(sp, new Payloads.Cine("golpe:" + e.getId() + ":" + com.ohm.entity.Palco.END));
            s.fated = false;
        }
        if (t == 1) { // 0.10.41: o corpo vira para o chefe e o clipe da queda dele cobre a cena inteira, do susto ao chão
            Vec3 to = e.position().subtract(sp.position());
            com.ohm.compat.EpicFightServer.face(sp, (float) Math.toDegrees(Math.atan2(-to.x, to.z)), true);
            s.fated = com.ohm.compat.EpicFightServer.playAnimation(sp, 0.1f, "ohm:biped/skill/final_" + s.last.fate());
            if (!s.fated) com.ohm.compat.EpicFightServer.playAnimation(sp, 0.1f, "BIPED_HIT_LONG", "BIPED_HIT_SHORT");
        }
        if (t != com.ohm.entity.Palco.HIT || s.fated) return;
        com.ohm.compat.EpicFightServer.playAnimation(sp, 0, "BIPED_KNOCKDOWN", "BIPED_HIT_LONG");
        Vec3 k = sp.position().subtract(e.position()).multiply(1, 0, 1);
        k = k.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : k.normalize();
        sp.setDeltaMovement(k.x * 0.7, 0.28, k.z * 0.7);
        sp.hurtMarked = true;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void stale(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        Entity e = event.getEntity();
        if (event.loadedFromDisk() && owns(e) || e instanceof ItemEntity && e.getX() > ROOM_X - 64) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void toss(ItemTossEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer sp) || !in(sp)) return;
        event.setCanceled(true); // o item some da mão, mas a cópia da entrada devolve a bolsa inteira
        sp.getInventory().add(event.getEntity().getItem());
    }

    /** Baús e bancadas de fora (outros mods) ficam fechados aqui: nada entra nem sai. */
    @SubscribeEvent
    public static void container(PlayerContainerEvent.Open event) {
        if (event.getEntity() instanceof ServerPlayer sp && in(sp)) sp.server.execute(() -> { if (in(sp) && sp.containerMenu != sp.inventoryMenu) sp.closeContainer(); });
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void drops(LivingDropsEvent event) { if (owns(event.getEntity())) event.setCanceled(true); }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void xp(LivingExperienceDropEvent event) { if (owns(event.getEntity())) event.setCanceled(true); }

    // ------------------------------------------------------------------ medida
    @SubscribeEvent
    public static void damage(LivingDamageEvent.Post event) {
        if (open.isEmpty() || event.getNewDamage() <= 0) return;
        if (event.getEntity() instanceof ServerPlayer hurt) {
            Session s = session(hurt);
            if (s != null && s.running()) s.report.taken += event.getNewDamage();
        } else if (owns(event.getEntity()) && event.getSource().getEntity() instanceof ServerPlayer sp) {
            Session s = session(sp);
            if (s == null || !s.running()) return;
            s.report.dealt += event.getNewDamage();
            s.report.hits++;
            Arms.Profile a = Arms.of(sp.getMainHandItem());
            if (s.own ? sp.getInventory().selected == Loadout.slotOf(sp.getInventory(), Loadout.Role.PRINCIPAL) : a != null && a.family() == Family.ESPADA) s.swordHits++;
            else if (a != null) s.lanceHits++;
        }
    }

    // ------------------------------------------------------------------ sala
    private static ServerLevel w;
    private static void set(int x, int y, int z, Block b) { set(x, y, z, b.defaultBlockState()); }
    private static void set(int x, int y, int z, BlockState b) { w.setBlock(new BlockPos(x, y, z), b, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); }

    /** A lanterna do meio existe só nos exercícios da chama; nos outros o centro fica livre. */
    private static void lamp(ServerLevel lvl, Vec3 c, boolean lit) {
        w = lvl;
        int x = (int) Math.floor(c.x), z = (int) Math.floor(c.z), y = Layout.GROUND;
        set(x, y, z, lit ? Blocks.POLISHED_DEEPSLATE_WALL : Blocks.AIR);
        set(x, y + 1, z, lit ? Blocks.LANTERN : Blocks.AIR);
        w = null;
    }
}
