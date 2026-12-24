package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.combat.Manifest.State;
import com.ohm.combat.Powers.Act;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Power;
import com.ohm.combat.Powers.Shape;
import com.ohm.yard.Lab;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Seis duplas e o trio (0.10.6, orientação 028). Um jogador deixa a marca no alvo, outro a confirma em até 4 s; o servidor gasta uma
 * marca por reação e espera 12 s por alvo e combinação. Sozinho, na Arena, o eco de treino responde no lugar do parceiro.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Pact {
    /** O que cada um deixa no alvo. */
    static final int AXIS = 0, WEIGHT = 1, STEAM = 2, EMBER = 3, ROOT = 4, CLAW = 5, HUNTER = 6, WALL = 7, SKIN = 8;
    private static final Power[] FROM = {Power.AETHR, Power.AETHR, Power.ORUN, Power.ORUN, Power.ORUN, Power.NHAR, Power.NHAR, Power.NHAR, Power.NHAR};

    /** A ordem viaja no desenho e nos textos (ohm.pacto.N). */
    static final int PRISM = 0, STOVE = 1, HOUND = 2, ASHES = 3, GRAFT = 4, GUARD = 5, TRIO = 6;
    private static final int LIFE = 80, WAIT = 240;
    /** Eco de treino: 1 a 3 um parceiro daquele poder, 4 os dois que faltam para o trio. */
    public static final int ECHOES = 5;

    private record Mark(UUID who, int what, int until) {}
    private static final class Board {
        final List<Mark> marks = new ArrayList<>();
        final int[] ready = new int[7];
        int step, stepUntil;
        final List<UUID> hands = new ArrayList<>();
        void loose() { step = 0; hands.clear(); }
    }
    /** Vapor e peso já se encontraram e a garra pode completar o trio: a dupla espera até {@code at} e só sai se ela não vier. */
    private record Held(UUID player, UUID other, LivingEntity foe, int at) {}
    private static final List<Held> held = new ArrayList<>();
    private record Late(UUID player, LivingEntity foe, int what, int at) {}

    private static final Map<LivingEntity, Board> boards = new WeakHashMap<>();
    private static final Map<UUID, Integer> echoes = new HashMap<>();
    private static final List<Late> late = new ArrayList<>();
    /** Quem faz o papel do parceiro que não existe: um por jogador, para o eco de um não completar a dupla de outro. */
    private static UUID ghost(ServerPlayer sp) { return ghost(sp.getUUID()); }
    private static UUID ghost(UUID who) { return new UUID(who.getMostSignificantBits() ^ 0x0E0C0L, ~who.getLeastSignificantBits()); }
    /** Esta mão pode reagir com a de {@code sp}: a dele, a do eco dele ou a de alguém do mesmo grupo, na mesma luta. */
    private static boolean mates(ServerPlayer sp, UUID who) {
        return who.equals(sp.getUUID()) || who.equals(ghost(sp)) || Manifest.together(sp, sp.server.getPlayerList().getPlayer(who));
    }

    private Pact() {}

    static int echo(ServerPlayer sp) { return Lab.of(sp) == null ? 0 : echoes.getOrDefault(sp.getUUID(), 0); }
    /** O parceiro de treino está ligado: o resultado não é só do jogador. */
    public static boolean helped(ServerPlayer sp) { return echo(sp) != 0; }
    /** Pedido da Arena: 0 desliga, 1 a 3 o poder do parceiro, 4 o trio. */
    public static void choose(ServerPlayer sp, int arg) {
        if (Lab.of(sp) == null) { Journey.say(sp, 1, "", "ohm.lab.so_arena"); return; }
        echoes.put(sp.getUUID(), Math.floorMod(arg, ECHOES));
        Manifest.sync(sp);
    }

    /** Troca o parceiro sem avisar a tela: quem chama sincroniza. */
    static void quietly(ServerPlayer sp, int echo) { echoes.put(sp.getUUID(), Math.floorMod(echo, ECHOES)); }

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }

    /** Qual dupla estas duas marcas formam (−1 nenhuma). */
    private static int pair(int a, int b) {
        if (a == AXIS && b == AXIS) return PRISM;
        if (a > b) { int t = a; a = b; b = t; }
        if (a == WEIGHT && b == STEAM) return STOVE;
        if (a == EMBER && b == ROOT) return ASHES;
        if (a == CLAW && b == WALL) return GUARD;
        return -1;
    }

    /** Uma técnica alcançou este alvo. */
    static void act(ServerPlayer sp, int what, LivingEntity e) {
        if (Manifest.of(sp) == null || !e.isAlive()) return;
        act(sp, sp.getUUID(), what, e);
        answer(sp, what, e);
    }

    private static void act(ServerPlayer sp, UUID hand, int what, LivingEntity e) {
        int n = now(sp);
        Board b = boards.computeIfAbsent(e, x -> new Board());
        b.marks.removeIf(m -> m.until < n);
        if (trio(sp, hand, b, what, e, n) || hand.equals(ghost(sp)) && echo(sp) == 4) return; // no trio o eco não abre dupla
        if (what == HUNTER && n >= b.ready[HOUND]) { // o caçador volta para a margem que outro abriu
            Vec3 to = hand.equals(ghost(sp)) ? null : AethrTrail.margin(sp, e);
            if (to != null) { fire(sp, hand, b, HOUND, e, n, to); return; }
        }
        for (Mark m : b.marks) {
            int p = pair(m.what, what);
            if (p < 0 || m.who.equals(hand) || n < b.ready[p] || !mates(sp, m.who)) continue;
            b.marks.remove(m);
            fire(sp, m.who, b, p, e, n, null);
            return;
        }
        b.marks.removeIf(m -> m.who.equals(hand) && m.what == what);
        b.marks.add(new Mark(hand, what, n + LIFE));
    }

    /** Casca de Enxerto: a casca de um segurou o golpe enquanto o outro fechava a pele. */
    static void bark(ServerPlayer orun, ServerPlayer nhar, LivingEntity foe) {
        State s = Manifest.of(nhar);
        if (orun == nhar || s == null || s.power != Power.NHAR || !s.open(1, now(nhar)) && now(nhar) - s.plateAt > LIFE) return;
        Board b = boards.computeIfAbsent(foe, x -> new Board());
        if (now(nhar) >= b.ready[GRAFT]) fire(nhar, orun.getUUID(), b, GRAFT, foe, now(nhar), null);
    }

    // ------------------------------------------------------------------ trio
    /** Calor e água, depois peso, depois garra, no mesmo alvo e por mãos diferentes. */
    private static boolean trio(ServerPlayer sp, UUID hand, Board b, int what, LivingEntity e, int n) {
        if (n < b.ready[TRIO]) return false;
        if (n > b.stepUntil) b.loose();
        if (what == STEAM && b.step == 0) { b.step = 1; b.hands.add(hand); b.stepUntil = n + LIFE; return false; }
        boolean next = b.step == 1 && what == WEIGHT || b.step == 2 && what == CLAW;
        if (!next || !hand.equals(ghost(sp)) && b.hands.contains(hand)) return false;
        for (UUID u : b.hands) if (!mates(sp, u)) return false; // outra sala ou outra luta: não completa
        b.hands.add(hand);
        b.stepUntil = n + LIFE;
        if (++b.step < 3) { // vapor e peso: cada marca serve a uma reação só
            UUID first = b.hands.get(0);
            if (!third(sp, b)) { b.loose(); return false; }
            b.marks.removeIf(m -> m.what == STEAM && m.who.equals(first));
            held.add(new Held(sp.getUUID(), first, e, n + LIFE));
            Journey.say(sp, 1, "", "ohm.pacto.janela");
            for (ServerPlayer o : Manifest.group(sp, 24)) Journey.say(o, 1, "", "ohm.pacto.janela");
            return true;
        }
        List<UUID> all = b.hands.stream().distinct().toList(); // cada mão recebe uma vez
        b.loose();
        held.removeIf(h -> h.foe == e);
        b.marks.clear();
        b.ready[TRIO] = n + WAIT;
        shape(sp, TRIO, e, null);
        if (e instanceof Poised p) { p.addPosture(Spells.heavy(e) ? 40 : p.maxPosture()); if (!Spells.heavy(e)) p.interrupt(); } // contra chefe ajuda a ajoelhar; a trava dele continua
        if (!Spells.heavy(e)) Spells.bind(e, 1, 40);
        for (UUID u : all) pay(sp, u);
        return true;
    }

    /** Existe alguém para dar a garra que falta? Sem essa pessoa a dupla sai na hora. */
    private static boolean third(ServerPlayer sp, Board b) {
        if (echo(sp) == 4) return true;
        for (ServerPlayer o : Manifest.group(sp, 24)) { State s = Manifest.of(o); if (s != null && s.power == Power.NHAR && !b.hands.contains(o.getUUID())) return true; }
        return false;
    }

    // ------------------------------------------------------------------ reação
    private static void fire(ServerPlayer sp, UUID other, Board b, int pair, LivingEntity e, int n, Vec3 back) {
        b.ready[pair] = n + WAIT;
        if (pair == STOVE) b.loose(); // o vapor desta dupla não conta de novo para o trio
        shape(sp, pair, e, back);
        pay(sp, sp.getUUID());
        if (!other.equals(sp.getUUID())) pay(sp, other);
    }

    private static void pay(ServerPlayer near, UUID who) {
        ServerPlayer o = near.server.getPlayerList().getPlayer(who);
        State s = o == null ? null : Manifest.of(o);
        if (s != null && o.isAlive() && Manifest.together(near, o)) Manifest.landed(o, s); // quem saiu ou caiu não recebe
    }

    private static Beat beat(Shape s, double a, double b, float dmg, float post, Act act, int delay, boolean self) { return new Beat(s, a, b, dmg, post, act, delay, self, 0); }

    private static void shape(ServerPlayer sp, int pair, LivingEntity e, Vec3 back) {
        Vec3 at = e.position(), d = Forms.flat(Spells.dir(sp)), away = Forms.flat(at.subtract(sp.position()));
        Power p = pair == HOUND || pair == GUARD ? Power.NHAR : pair == PRISM ? Power.AETHR : Power.ORUN;
        int k = pair == STOVE ? 2 : pair == ASHES ? 2 : pair == GRAFT ? 1 : 0;
        List<Beat> beats = switch (pair) {
            case PRISM -> List.of(beat(Shape.LINE, 12, 0.6, 6f, 16f, Act.NONE, 3, true)); // um projétil só, no alcance de um tiro
            case STOVE -> List.of(beat(Shape.ARC, 5.5, 1.1, 6f, 18f, Act.PUSH, 4, false));
            case HOUND -> List.of(beat(Shape.PILLAR, 1.4, 3, 4f, 16f, Act.PIN, 2, false));
            case ASHES -> List.of(new Beat(Shape.LINE, 7, 1.2, 4f, 14f, Act.PUSH, 4, false, -3));
            case GRAFT -> List.of(beat(Shape.PILLAR, 1.4, 3, 3f, 14f, Act.PIN, 10, false));
            case GUARD -> List.of(beat(Shape.CROSS, 3, 1.2, 6f, 14f, Act.BREAK, 3, false));
            default -> List.of(beat(Shape.RING, 3.4, 0, 6f, 0f, Act.NONE, 6, false));
        };
        Forms.run(sp, p, k, at, pair == ASHES ? Spells.right(away) : d, 1, beats).quiet = true;
        if (pair == GUARD) sp.removeEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN); // a fibra recolhe mais cedo
        if (back != null && sp.isCrouching()) Manifest.step(sp, back.subtract(sp.position()), 3); // agachado, aceita o recuo
        WeaponFx.send(sp.serverLevel(), at, WeaponFx.PACT, Arms.of(sp.getMainHandItem()), 0, pair, at, away, pair == TRIO ? 50 : 30);
        Manifest.sound(sp, at, pair == TRIO ? "pacto_trio" : "pacto", 1.1f, 0.85f + 0.06f * pair);
        Journey.say(sp, 1, "", "ohm.pacto." + pair);
        for (ServerPlayer o : Manifest.group(sp, 24)) Journey.say(o, 1, "", "ohm.pacto." + pair);
    }

    // ------------------------------------------------------------------ eco de treino
    /** O parceiro que falta responde um instante depois, com um gesto visível no mesmo alvo. */
    private static void answer(ServerPlayer sp, int what, LivingEntity e) {
        int echo = echo(sp);
        if (echo == 0) return;
        Board b = boards.get(e);
        int n = now(sp);
        if (b == null) return;
        if (echo == 4) {
            if (n < b.ready[TRIO]) return;
            int[] chain = {STEAM, WEIGHT, CLAW};
            int mine = what == STEAM ? 0 : what == WEIGHT ? 1 : what == CLAW ? 2 : -1;
            if (mine < 0 || late.stream().anyMatch(l -> l.foe == e)) return;
            if (mine > 0 && b.step < mine) for (int i = b.step; i < mine; i++) act(sp, ghost(sp), chain[i], e); // o eco já tinha feito a parte dele
            if (mine > 0) act(sp, sp.getUUID(), what, e);
            for (int i = mine + 1; i < 3; i++) late.add(new Late(sp.getUUID(), e, chain[i], n + 14 * (i - mine)));
            return;
        }
        Power p = Power.byId(echo);
        for (int w = 0; w < FROM.length; w++) {
            if (FROM[w] != p) continue;
            int pair = pair(w, what);
            if (pair >= 0 && n >= b.ready[pair]) { int own = w; if (late.stream().noneMatch(l -> l.foe == e && l.what == own)) late.add(new Late(sp.getUUID(), e, w, n + 14)); return; }
        }
        if (p == Power.AETHR && what == HUNTER && n >= b.ready[HOUND]) late.add(new Late(sp.getUUID(), e, 100 + HOUND, n + 10));
        if (p == Power.ORUN && what == SKIN && n >= b.ready[GRAFT]) late.add(new Late(sp.getUUID(), e, 100 + GRAFT, n + 10));
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        if (late.isEmpty() && held.isEmpty()) return;
        int n = event.getServer().getTickCount();
        for (Held h : new ArrayList<>(held)) {
            if (n < h.at || !held.remove(h)) continue;
            ServerPlayer sp = event.getServer().getPlayerList().getPlayer(h.player), o = event.getServer().getPlayerList().getPlayer(h.other);
            Board b = boards.get(h.foe);
            if (b != null) b.loose();
            if (b == null || sp == null || !h.foe.isAlive() || Manifest.of(sp) == null || h.foe.level() != sp.level() || n < b.ready[STOVE]) continue;
            if (!h.other.equals(ghost(sp)) && (o == null || !Manifest.together(sp, o))) continue;
            fire(sp, h.other, b, STOVE, h.foe, n, null);
        }
        for (Late l : new ArrayList<>(late)) {
            if (n < l.at || !late.remove(l)) continue;
            ServerPlayer sp = event.getServer().getPlayerList().getPlayer(l.player);
            if (sp == null || !l.foe.isAlive() || Manifest.of(sp) == null || l.foe.level() != sp.level()) continue;
            if (l.what >= 100) { fire(sp, ghost(sp), boards.computeIfAbsent(l.foe, x -> new Board()), l.what - 100, l.foe, n, l.what == 100 + HOUND ? sp.position().subtract(Spells.dir(sp)) : null); continue; }
            Vec3 mid = l.foe.getBoundingBox().getCenter(), from = mid.add(Spells.right(Forms.flat(Spells.dir(sp))).scale(2.2)).add(0, 0.8, 0);
            WeaponFx.send(sp.serverLevel(), mid, WeaponFx.THREAD, Arms.of(sp.getMainHandItem()), 0, FROM[l.what].ordinal(), from, mid, 16); // o gesto do eco
            act(sp, ghost(sp), l.what, l.foe);
        }
    }

    // ------------------------------------------------------------------ fim
    /** Desfaz o que este jogador deixou por marcar (morte, troca de arma, saída). */
    static void forget(ServerPlayer sp) {
        UUID me = sp.getUUID(), echo = ghost(me);
        for (Board b : boards.values()) { b.marks.removeIf(m -> m.who.equals(me) || m.who.equals(echo)); if (b.hands.contains(me) || b.hands.contains(echo)) b.loose(); }
        late.removeIf(l -> l.player.equals(me));
        held.removeIf(h -> h.player.equals(me) || h.other.equals(me));
    }
    static void gone(ServerPlayer sp) { forget(sp); echoes.remove(sp.getUUID()); }
    static void clean() { boards.clear(); echoes.clear(); late.clear(); held.clear(); }
}
