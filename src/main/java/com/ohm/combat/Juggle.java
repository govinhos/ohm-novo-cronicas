package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.compat.EpicFightServer;
import com.ohm.creature.Rank;
import com.ohm.net.Payloads;
import com.ohm.yard.Lab;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 0.10.16 (orientação 035): a sequência no ar, uma por alvo. Um golpe que lança a abre; pular e atacar leva o jogador até o alvo (Shunpo; no chão, atacar
 * continua no chão, 0.10.21); os
 * dois ficam suspensos enquanto os golpes acertam; o último joga o alvo no chão e desce com ele. Até dois jogadores dividem o mesmo alvo.
 *
 * <p>Quem manda é o servidor: posição do alvo, lugar de cada jogador em volta dele, Impulso, prazo e fim. O cliente só leva o próprio corpo ao
 * lugar recebido ({@code client/Airborne}), para não brigar com a previsão do jogo. O salto livre, sem alvo lançado, continua em {@link Aerial}.</p>
 *
 * <p>Arma nova: os clipes {@code ar1…}, {@code final} e {@code shunpo} e uma linha em {@link #KITS}.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Juggle {
    /** Tempo que uma arma leva no ar. {@code contact}: tick do contato de cada golpe na velocidade de sempre; {@code open}: segundo do clipe em que a janela dele abre; {@code flank}: quanto se gira em volta do alvo depois dele;
     * {@code voice}: fim do nome dos sons dela; {@code shake}: quanto o alvo cede a cada acerto; {@code posture}: postura que a queda tira. */
    private record Kit(String clip, int price, double gap, float lance, int[] contact, float[] open, int[] flank, double[] lift, String voice, float pitch, double shake, int posture) {}
    private static final Kit HAMMER = new Kit("decima_batida_colossal", 5, 1.4, 18, new int[] {7, 8}, new float[] {0.21f, 0.26f}, new int[] {55, -40}, new double[] {0.1, 0.5}, "peso", 0.85f, 0.45, 14),
            SCYTHE = new Kit("lua_cobre_colossal", 2, 1.55, 15, new int[] {6, 5, 6, 6, 5}, new float[] {0.15f, 0.14f, 0.14f, 0.14f, 0.13f}, new int[] {40, -75, 95, -50, 60}, new double[] {0, 0.35, -0.35, 0.3, 0.1}, "foice", 1.1f, 0.28, 9),
            SLAB = new Kit("costela_acude_colossal", 3, 1.45, 17, new int[] {7, 7, 7}, new float[] {0.18f, 0.19f, 0.20f}, new int[] {70, -35, 50}, new double[] {0.05, -0.25, 0.45}, "folha", 0.95f, 0.36, 12),
            HORIZON = new Kit("horizonte_partido", 2, 1.35, 13, new int[] {5, 5, 5, 7}, new float[] {0.14f, 0.14f, 0.14f, 0.22f}, new int[] {105, -105, 110, -50}, new double[] {0.15, -0.3, 0.3, 0.1}, "corte", 1.2f, 0.24, 8), // 0.10.22: cada corte troca de lado
            LANCE = new Kit("lanca_patrulha", 3, 1.9, 14, new int[] {5, 5, 7}, new float[] {0.13f, 0.14f, 0.22f}, new int[] {40, -60, 45}, new double[] {0.1, -0.8, 0.8}, "haste", 1.15f, 0.20, 8), // 0.10.24: longe do alvo; a segunda sobe por baixo, a terceira crava de cima
            FISTS = new Kit("punhos_fundidor", 2, 0.8, 12, new int[] {4, 4, 5, 5}, new float[] {0.11f, 0.11f, 0.15f, 0.14f}, new int[] {60, -80, 75, -45}, new double[] {0, 0.35, 0.05, -0.35}, "punho", 1.0f, 0.40, 10); // colado nele
    /** 0.10.33: costura. Cada corte anda um quinto de volta, sempre para o mesmo lado; o quinto fecha o círculo. */
    private static final Kit FANGS = new Kit("dentes_vau", 2, 0.95, 12, new int[] {4, 4, 5, 4, 4}, new float[] {0.09f, 0.09f, 0.12f, 0.09f, 0.12f}, new int[] {72, 72, 72, 72, 72}, new double[] {0, -0.3, 0.1, 0.4, 0}, "dente", 1.2f, 0.18, 7);
    /** 0.10.37. A Espada de Viagem caminha em volta do alvo, sempre em passos parecidos; a Vigília fica parada e responde com três golpes de peso; o Farol cerca dos dois lados, fura no cruzamento e fecha a volta. */
    private static final Kit ROAD = new Kit("espada_viagem", 2, 1.2, 13, new int[] {4, 4, 5, 6}, new float[] {0.10f, 0.10f, 0.11f, 0.17f}, new int[] {50, 50, 80, -60}, new double[] {0.05, 0.25, 0, 0.45}, "via", 1.1f, 0.24, 8),
            CANDLE = new Kit("fio_vigilia", 3, 1.4, 15, new int[] {5, 5, 7}, new float[] {0.13f, 0.13f, 0.22f}, new int[] {20, -25, 15}, new double[] {0.25, 0, 0.55}, "vela", 0.95f, 0.32, 10),
            BEACON = new Kit("farol_submerso", 2, 1.85, 15, new int[] {5, 5, 5, 6}, new float[] {0.12f, 0.12f, 0.12f, 0.14f}, new int[] {60, -95, 40, 75}, new double[] {0.3, -0.3, 0.1, 0}, "farol", 0.95f, 0.26, 9);
    /** 0.10.38: o Sabre abre de frente, fura de perfil, some por baixo e volta do outro lado. */
    private static final Kit SHROUD = new Kit("sabre_veu", 2, 1.3, 13, new int[] {5, 5, 5, 7}, new float[] {0.14f, 0.17f, 0.14f, 0.22f}, new int[] {-70, 30, 160, -90}, new double[] {0.2, 0.05, -0.4, 0.25}, "veu", 1.15f, 0.24, 8);
    private static final List<Kit> KITS = List.of(HAMMER, SCYTHE, SLAB, HORIZON, LANCE, FISTS, FANGS, ROAD, CANDLE, BEACON, SHROUD);

    /** Impulso de cada alvo e o vigor que o Shunpo pede de quem entra. */
    public static final int IMPULSE = 10;
    public static final float SHUNPO = 8;
    /** Prazo contado da primeira perseguição: sozinho e em dupla. Nada o reinicia. */
    private static final int SOLO = 80, DUO = 100;
    private static final int CLIMB = 11, APEX = 50, WARP = 7, IDLE = 14, DESCENT = 22, TIRED = 120, MOST = 2;
    private static final double PIT = 24, NEAR = 9, FAR = 14;

    private static final ResourceLocation LIGHT = ResourceLocation.fromNamespaceAndPath(OhmMod.MOD_ID, "combate_suspenso");
    /** Marca no corpo de quem está suspenso: se o mundo fechar nessa hora, ele volta a pensar ao ser lido. */
    private static final String HELD = "ohm_suspenso";

    private enum Phase { RISE, AIR, FINISH }

    private static final class Part {
        final ServerPlayer sp;
        double angle, goal, lift;
        int since, step, strikeAt = -100, contactAt = -1, lastAt, late, lost;
        boolean evaded, tried;
        float yaw = Float.NaN;
        Vec3 slot;
        Part(ServerPlayer sp, int n) { this.sp = sp; since = lastAt = n; slot = sp.position(); }
    }

    private static final class Session {
        final LivingEntity e;
        final ServerLevel level;
        final double floor, high;
        final Vec3 drift;
        final boolean mute;
        /** O golpe da queda já feriu o alvo. */
        boolean closed;
        final List<Part> parts = new ArrayList<>();
        ServerPlayer starter, diver;
        Phase phase = Phase.RISE;
        int at, begun = -1, limit = SOLO, balance = IMPULSE, hits, ownerAsks = -100;
        double fall;
        Vec3 hold, shake = Vec3.ZERO;
        Session(LivingEntity e, ServerPlayer sp, double high, Vec3 drift, int n) {
            this.e = e; level = (ServerLevel) e.level(); floor = e.getY(); this.high = high; this.drift = drift; starter = sp; at = n;
            mute = e instanceof Mob m && m.isNoAi();
            hold = e.position();
        }
    }

    private record Hit(ServerPlayer sp, LivingEntity e, float power, Vec3 dir, int at) {}

    private static final List<Session> all = new ArrayList<>();
    private static final List<Hit> struck = new ArrayList<>();
    /** Alvo que acabou de cair: não sobe outra vez até este tick, seja quem for que bata. */
    private static final Map<LivingEntity, Integer> tired = new WeakHashMap<>();
    /** Quem já saiu do ar, mas ainda desce por causa dela: pousa em pé. */
    private static final Map<ServerPlayer, Integer> soft = new WeakHashMap<>();
    /** Quem saiu do ar pelo fim normal da sequência: as habilidades esperam o pouso. É outra coisa que {@link #soft}, que só protege da altura (0.10.18). */
    private static final Map<ServerPlayer, Integer> locked = new WeakHashMap<>();

    private Juggle() {}

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }
    private static Kit kit(Sample.Style s) {
        if (s != null) for (Kit k : KITS) if (k.clip.equals(s.clip())) return k;
        return null;
    }
    private static Kit kit(ServerPlayer sp) { return kit(Sample.style(sp)); }

    /** Este estilo tem os clipes do ar? */
    static boolean carries(Sample.Style s) { return kit(s) != null; }
    /** Impulso de um golpe desta arma, para a barra de quem joga. */
    public static int price(Sample.Style s) { Kit k = kit(s); return k == null ? HAMMER.price : k.price; }
    /** Fim do nome dos sons da arma na mão, e a altura dos que ela divide com as outras. */
    static String voice(ServerPlayer sp) { Kit k = kit(sp); return k == null ? HAMMER.voice : k.voice; }
    static float pitch(ServerPlayer sp) { Kit k = kit(sp); return k == null ? 1 : k.pitch; }
    private static Session of(ServerPlayer sp) {
        for (Session s : all) for (Part p : s.parts) if (p.sp == sp) return s;
        return null;
    }
    private static Part part(Session s, ServerPlayer sp) {
        for (Part p : s.parts) if (p.sp == sp) return p;
        return null;
    }
    /** Este jogador está suspenso numa sequência? Nela o Impulso paga, o vigor não volta e a troca de arma não enche nada. */
    public static boolean in(ServerPlayer sp) { return !all.isEmpty() && of(sp) != null; }
    /** Há um alvo que ele lançou à espera dele no alto. */
    static boolean awaits(ServerPlayer sp) {
        for (Session s : all) if (s.phase == Phase.RISE && s.starter == sp) return true;
        return false;
    }

    /** O caminho até um alvo suspenso: a sequência e o lugar, ou por que não há um ({@code cause}, fim da chave do aviso; null quando nem há o que dizer). */
    private record Way(Session s, Part p, String cause) {}

    /**
     * Este jogador pode entrar agora numa sequência? Uma conta só para o aviso do cliente, para o salto que o servidor completa e para o Shunpo (0.10.24):
     * fase, vez de quem lançou, assento, Impulso, tempo que sobra, distância, mira, vigor e, com {@code room}, espaço.
     */
    private static Way way(ServerPlayer sp, boolean aimed, boolean room) {
        Kit k = all.isEmpty() ? null : kit(sp);
        if (k == null || of(sp) != null || sp.isInWater()) return new Way(null, null, null);
        int n = now(sp);
        String cause = null;
        Session best = null;
        LivingEntity lock = EpicFightServer.target(sp);
        for (Session s : all) {
            if (s.level != sp.level()) continue;
            boolean mine = s.starter == sp;
            if (!mine && s.begun < 0 && present(s, s.starter)) continue; // quem lançou tem a vez durante toda a espera; o amigo entra depois dele
            Vec3 to = s.e.getBoundingBox().getCenter().subtract(sp.getEyePosition());
            if (to.horizontalDistance() > (mine ? NEAR : FAR)) { if (mine) cause = "longe"; continue; }
            if (!mine && aimed && s.e != lock && to.normalize().dot(sp.getLookAngle()) < 0.97) continue;
            if (s.parts.size() >= MOST || late(s, k, n)) { cause = "tarde"; continue; }
            if (best == null || mine) best = s;
        }
        if (best == null) return new Way(null, null, cause);
        float v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < SHUNPO && !Lab.vigor(sp)) return new Way(null, null, "vigor");
        Part p = new Part(sp, n);
        Vec3 off = sp.position().subtract(best.e.position());
        p.angle = Math.toDegrees(Math.atan2(off.z, off.x));
        if (!best.parts.isEmpty()) p.angle = best.parts.get(0).goal + 180; // o segundo entra pelo outro lado
        return !room || place(best, p, k) ? new Way(best, p, null) : new Way(null, null, "lugar");
    }

    /** Chegaria sem nada a fazer: a queda já começou, o Impulso acabou, ou não cabem o Shunpo e um golpe antes de ela começar. Entrar a dois estica o prazo. */
    private static boolean late(Session s, Kit k, int n) {
        if (s.phase != Phase.RISE && s.phase != Phase.AIR) return true;
        int t = n - s.begun;
        return s.begun >= 0 && (s.balance < k.price || t >= s.limit - DESCENT || t + WARP + k.contact[0] > Math.max(s.limit, DUO) - DESCENT);
    }

    /** Há um aliado lutando no alto com lugar, tempo e Impulso para este jogador (0.10.23)? */
    static boolean joins(ServerPlayer sp) { Session s = way(sp, false, false).s; return s != null && s.starter != sp; }

    /** Pulo e ataque pedidos: vazio se o caminho até o alvo está aberto; senão a causa, ou null se não há alvo nenhum em questão. */
    static String entry(ServerPlayer sp) { Way w = way(sp, true, true); return w.s != null ? "" : w.cause; }

    /** Pedidos de habilidade, um por tecla do cliente. O ataque, a esquiva, a troca de arma e a queda não passam por aqui. */
    private static final java.util.Set<String> POWERS = java.util.Set.of("technique", "magia", "arco", "aethr", "apoio");
    /** O que o cliente de cada um já sabe: 1 habilidades presas, 2 há um alvo dele à espera no alto. */
    private static final Map<java.util.UUID, Integer> barred = new java.util.HashMap<>();

    /** Do Shunpo aceito até os pés tocarem o chão (0.10.22). Quem lançou e ficou embaixo usa tudo; o alvo no alto é que não é alcançado ({@link #spared}). */
    public static boolean bars(ServerPlayer sp) { return in(sp) || locked.containsKey(sp) && !lands(sp); }
    private static boolean lands(ServerPlayer sp) { return sp.onGround() || !sp.isAlive() || sp.isInWater() || sp.onClimbable() || sp.isPassenger() || sp.getAbilities().flying || sp.isFallFlying(); }

    /** Pode continuar dono de um alvo que lançou? Vale também para quem ainda espera no chão. */
    private static boolean present(Session s, ServerPlayer sp) { return !sp.hasDisconnected() && !sp.isRemoved() && sp.isAlive() && !sp.isSpectator() && sp.level() == s.level && Lab.sample(sp); }


    /** Recusa antes de qualquer custo ou recarga, também no Tudo livre. A guarda que desfaz o arco (2) passa: ela só cancela. */
    public static boolean refuses(ServerPlayer sp, String action, int arg) {
        return POWERS.contains(action) && !(action.equals("arco") && arg == 2) && bars(sp);
    }

    /** Avisa o cliente quando a trava abre ou fecha e, ao fechar, solta o que estava guardado. */
    private static void bar(net.minecraft.server.MinecraftServer server) {
        if (all.isEmpty() && locked.isEmpty() && barred.isEmpty()) return;
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            boolean now = bars(sp), waits = awaits(sp) || joins(sp);
            int knew = barred.getOrDefault(sp.getUUID(), 0), is = (now ? 1 : 0) | (waits ? 2 : 0);
            if (is == knew) continue;
            if (is == 0) barred.remove(sp.getUUID()); else barred.put(sp.getUUID(), is);
            if (now && (knew & 1) == 0) { Manifest.hush(sp); if (Bow.active(sp)) Bow.key(sp, 2); }
            net.minecraft.nbt.CompoundTag t = new net.minecraft.nbt.CompoundTag();
            t.putBoolean("preso", now);
            t.putBoolean("espera", waits);
            PacketDistributor.sendToPlayer(sp, new Payloads.State("ar_preso", t));
        }
        barred.keySet().removeIf(id -> server.getPlayerList().getPlayer(id) == null);
    }

    /** O custo deste golpe quando ele não segue a tabela da arma, ou −1. */
    static float price(ServerPlayer sp, String anim) {
        Kit k = anim.contains(Sample.MARK + "lanca") ? kit(sp) : null;
        return k != null ? k.lance : in(sp) || anim.contains(Sample.MARK + "final") ? 0 : -1;
    }

    // ------------------------------------------------------------------ lançar
    /** O golpe que lança acertou este alvo. Quem sobe, um só, se decide no tick seguinte, com todos os atingidos à vista. */
    static void struck(ServerPlayer sp, LivingEntity e, float power, Vec3 dir) { struck.add(new Hit(sp, e, power, dir, now(sp) + 1)); }

    private static void choose(int n) {
        List<Hit> due = new ArrayList<>();
        struck.removeIf(h -> n >= h.at && due.add(h));
        while (!due.isEmpty()) {
            ServerPlayer sp = due.get(0).sp;
            LivingEntity lock = EpicFightServer.target(sp);
            Hit best = null;
            for (Hit h : due) if (h.sp == sp && free(h.e, n) && (best == null || h.e == lock || best.e != lock && h.e.distanceToSqr(sp) < best.e.distanceToSqr(sp))) best = h;
            due.removeIf(h -> h.sp == sp);
            if (best != null && of(sp) == null) raise(best, n);
        }
    }

    private static boolean free(LivingEntity e, int n) {
        if (!e.isAlive() || !Rank.of(e).rises() || e.isPassenger() || e.isVehicle() || n < tired.getOrDefault(e, 0) || Control.resists(e)) return false;
        for (Session s : all) if (s.e == e) return false;
        return true;
    }

    private static void raise(Hit h, int n) {
        LivingEntity e = h.e;
        double want = switch (Rank.of(e)) { case HEAVY, MINIBOSS -> 6; case ELITE -> 7; default -> 8; } + h.power, high = 0;
        want = Math.min(9, want);
        AABB box = e.getBoundingBox().deflate(0.05, 0, 0.05);
        while (high < want && e.level().noCollision(e, box.move(0, high + 0.5, 0))) high += 0.5;
        if (high < 2.5 || e.isInWater()) { // sem altura: o golpe só o tira do chão, e a luta segue embaixo
            e.setDeltaMovement(h.dir.x * 0.25, 0.34, h.dir.z * 0.25);
            e.hurtMarked = true;
            tired.put(e, n + 40);
            return;
        }
        for (Session o : new ArrayList<>(all)) if (o.starter == h.sp && o.parts.isEmpty()) end(o, n, TIRED); // 0.10.22: um lançamento novo solta o alvo que esperava
        Session s = new Session(e, h.sp, Math.min(high, want), h.dir.scale(0.9), n);
        all.add(s);
        hang(s, true);
        Manifest.sound(h.sp, e.position(), "ar6_sobe", 0.9f, Rank.of(e).mass() > 0 ? 0.8f : 1.05f);
    }

    /** Tira o alvo das mãos da própria inteligência, da gravidade e da navegação, e os devolve. */
    private static void hang(Session s, boolean up) {
        LivingEntity e = s.e;
        if (up) {
            if (e instanceof Rank.Bearer b) b.aloft(true);
            if (e instanceof Mob m) { m.getNavigation().stop(); m.setNoAi(true); }
            if (!s.mute) e.getPersistentData().putBoolean(HELD, true);
        } else {
            if (e instanceof Mob m) m.setNoAi(s.mute);
            e.getPersistentData().remove(HELD);
            if (e instanceof Rank.Bearer b && e.isAlive()) b.aloft(false);
        }
        e.setDeltaMovement(Vec3.ZERO);
        e.hasImpulse = true;
        e.fallDistance = 0;
    }

    @SubscribeEvent
    public static void read(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof Mob m) || !m.getPersistentData().getBoolean(HELD)) return;
        for (Session s : all) if (s.e == m) return;
        m.setNoAi(false);
        m.getPersistentData().remove(HELD);
    }

    // ------------------------------------------------------------------ entrar: Shunpo
    /** O ataque pedido no ar leva este jogador até um alvo suspenso? O dele, ou o de um aliado para o qual ele está mirando. */
    static boolean pursue(ServerPlayer sp) {
        Kit k = kit(sp);
        if (k == null || all.isEmpty() || of(sp) != null || sp.isInWater() || !Sample.leapt(sp)) return false; // sem pulo pedido ninguém sobe (0.10.22)
        Way way = way(sp, true, true); // conferido de novo aqui, antes de gastar vigor ou mover alguém
        if (way.s == null) return way.cause != null && why(sp, way.cause);
        int n = now(sp);
        Session s = way.s;
        Part p = way.p;
        if (!EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + k.clip + Sample.MARK + "shunpo")) return false;
        Vigor.spend(sp, SHUNPO);
        Vec3 from = sp.position();
        p.goal = p.angle;
        s.parts.add(p);
        if (s.begun < 0) { s.begun = n; s.balance = IMPULSE; if (s.starter != sp) s.starter = sp; }
        if (s.parts.size() > 1) s.limit = DUO; // o prazo cresce uma vez, contado do mesmo começo
        weigh(sp, true);
        sp.setDeltaMovement(Vec3.ZERO);
        sp.fallDistance = 0;
        Manifest.State m = Manifest.of(sp);
        WeaponFx.send(s.level, from, WeaponFx.SHUNPO, Arms.of(sp.getMainHandItem()), 0, sp.getId(), m == null ? 0 : m.power.ordinal(), from, p.slot, s.e.getId());
        Manifest.sound(sp, from, "ar6_parte", 0.9f, k.pitch);
        String own = m == null ? null : switch (m.power) { case AETHR -> "ar6_fenda"; case ORUN -> "ar6_vento"; case NHAR -> "ar6_sombra"; default -> null; };
        if (own != null) Manifest.sound(sp, from, own, 0.8f, 1);
        return true;
    }

    /** O Shunpo pedido não saiu: diz por quê, numa linha. Sempre falso. */
    static boolean why(ServerPlayer sp, String cause) {
        sp.displayClientMessage(net.minecraft.network.chat.Component.translatable("ohm.dica.ar.nao." + cause), true);
        return false;
    }

    /** Acha um lugar livre em volta do alvo, com chão embaixo e caminho aberto. */
    private static boolean place(Session s, Part p, Kit k) {
        double first = p.angle;
        for (int turn : new int[] {0, 40, -40, 80, -80, 125, -125, 180}) {
            p.angle = first + turn;
            Vec3 at = around(s, p, k, s.phase == Phase.RISE ? new Vec3(s.e.getX(), Math.max(s.e.getY(), s.floor + s.high * 0.8), s.e.getZ()) : s.e.position());
            if (!fits(p.sp, at) || !floor(p.sp, at)) continue;
            Vec3 go = at.subtract(p.sp.position());
            int steps = Math.max(2, (int) Math.ceil(go.length() / 0.8));
            boolean open = true;
            for (int i = 1; i < steps && open; i++) open = fits(p.sp, p.sp.position().add(go.scale(i / (double) steps)).add(0, 0.05, 0));
            if (open) { p.slot = at; return true; }
        }
        p.angle = first;
        return false;
    }

    private static Vec3 around(Session s, Part p, Kit k, Vec3 e) {
        double r = Math.toRadians(p.angle), gap = s.e.getBbWidth() / 2 + k.gap;
        return new Vec3(e.x + Math.cos(r) * gap, e.y + Math.min(2, s.e.getBbHeight() * 0.5) - 0.9 + p.lift, e.z + Math.sin(r) * gap);
    }

    private static boolean fits(ServerPlayer sp, Vec3 at) { return sp.level().noCollision(sp, sp.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(at).deflate(0.04)); }
    private static boolean floor(ServerPlayer sp, Vec3 from) { return Spells.wall(sp, from.add(0, 0.1, 0), from.add(0, -PIT, 0)).y > from.y - PIT + 0.01; }

    // ------------------------------------------------------------------ golpear
    /** O próximo golpe deste jogador no ar; null: nada sai agora. Só vale depois de {@link #began}, que cobra o Impulso. */
    static String next(ServerPlayer sp) {
        Session s = of(sp);
        Part p = part(s, sp);
        Kit k = kit(sp);
        int n = now(sp);
        if (k == null || s.phase != Phase.AIR || n - p.since < WARP) return null;
        if (n - s.begun >= s.limit - DESCENT || s.balance < k.price) return s.hits > 0 && s.diver == null ? "final" : null;
        return "ar" + (p.step % k.contact.length + 1);
    }

    /** O botão ficou apertado depois de um acerto: o corpo se compromete com a queda. */
    static boolean holds(ServerPlayer sp) {
        Session s = of(sp);
        if (s == null || s.phase != Phase.AIR || s.hits == 0 || s.diver != null || kit(sp) == null) return false;
        int n = now(sp);
        if (s.starter == sp) { s.ownerAsks = n; return true; }
        return part(s, s.starter) == null || n - s.ownerAsks > 10 && !Sample.pressing(s.starter); // os dois pedem: vale quem lançou
    }

    /** O golpe começou no corpo: é aqui, e só aqui, que ele custa. */
    static void began(ServerPlayer sp, String step) {
        Session s = of(sp);
        Part p = part(s, sp);
        Kit k = kit(sp);
        int n = now(sp);
        if (step.equals("final")) {
            s.phase = Phase.FINISH;
            s.at = n;
            s.diver = sp;
            s.hold = s.e.position();
            Manifest.sound(sp, "ar8_desce_" + k.voice, 0.9f, 1);
            return;
        }
        if (k == null || !step.startsWith("ar") || step.length() != 3) return;
        int i = step.charAt(2) - '1';
        s.balance = Math.max(0, s.balance - k.price);
        p.step = i + 1;
        p.strikeAt = n;
        p.contactAt = -1;
        p.tried = false;
        p.lift = k.lift[i];
        Manifest.sound(sp, "ar8_arma_" + k.voice, 0.6f, 1 + 0.03f * i);
    }

    /** Dano confirmado de um participante no alvo da sequência. Verdadeiro se a sequência cuida do corpo dele. */
    static boolean hit(ServerPlayer sp, LivingEntity e, String step) {
        Session s = of(sp);
        if (s == null || s.e != e) return s != null;
        Part p = part(s, sp);
        Kit k = kit(sp);
        int n = now(sp);
        if (step.equals("final")) s.closed = true;
        if (k == null || !step.startsWith("ar") || step.length() != 3 || p.contactAt >= 0) return true;
        int i = step.charAt(2) - '1';
        p.contactAt = p.lastAt = n;
        s.hits++;
        double r = Math.toRadians(p.angle);
        s.shake = new Vec3(-Math.cos(r), 0.55, -Math.sin(r)).scale(k.shake); // cede ao golpe e volta
        double goal = p.angle + k.flank[Math.min(i, k.flank.length - 1)];
        Part o = s.parts.size() < 2 ? null : s.parts.get(s.parts.get(0) == p ? 1 : 0);
        if (o == null || Math.abs(turn(goal - o.goal)) > 70) p.goal = goal; // dois no ar nunca dividem o mesmo lado
        return true;
    }

    /** Esquiva no ar: uma por sequência, com o vigor de sempre. Passa para o outro flanco e protege enquanto dura. */
    static boolean dodge(ServerPlayer sp, int octant) {
        Session s = of(sp);
        Part p = part(s, sp);
        Kit k = kit(sp);
        int n = now(sp);
        if (k == null || p.evaded || s.phase != Phase.AIR || n - p.since < WARP || !EpicFightServer.ready(sp) && !Sample.spent(sp, 9)) return false;
        float cost = Vigor.quote(sp), v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < cost && !Lab.vigor(sp) || !EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + k.clip + Sample.MARK + "giro")) return false;
        Vigor.spend(sp, cost);
        Vigor.dodged(sp);
        p.evaded = true;
        p.lastAt = Math.max(p.lastAt, n - 4);
        p.goal = p.angle + (octant == 0 ? 150 : octant < 4 ? 75 : octant == 4 ? -150 : -75);
        Manifest.sound(sp, "ar5_giro", 0.7f, 1.3f);
        return true;
    }

    /** C no ar: vale entre duas armas que têm os golpes do ar. O Impulso e o prazo ficam como estão. */
    static boolean swaps(ServerPlayer sp, Arms.Profile to) {
        Session s = of(sp);
        return s != null && s.phase == Phase.AIR && s.diver == null && to != null && kit(Sample.style(to)) != null && com.ohm.equip.Pair.fits(sp, to);
    }
    static void swapped(ServerPlayer sp) { com.ohm.equip.Pair.fit(sp); Part p = part(of(sp), sp); p.step = 0; p.contactAt = -1; p.tried = false; p.strikeAt = -100; p.lastAt = now(sp); }

    // ------------------------------------------------------------------ andamento
    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        int n = event.getServer().getTickCount();
        if (!struck.isEmpty()) choose(n);
        if (!soft.isEmpty()) soft.entrySet().removeIf(x -> { x.getKey().fallDistance = 0; return n > x.getValue() || x.getKey().onGround(); });
        if (!locked.isEmpty()) locked.entrySet().removeIf(x -> n > x.getValue() || lands(x.getKey()));
        for (Session s : new ArrayList<>(all)) if (all.contains(s)) step(s, n);
        bar(event.getServer());
    }

    private static void step(Session s, int n) {
        LivingEntity e = s.e;
        for (Part p : new ArrayList<>(s.parts)) if (!valid(s, p)) out(s, p);
        boolean gone = e.isRemoved() || !e.isAlive() || e.level() != s.level;
        if (gone || e.isInWater() || s.parts.isEmpty() && !present(s, s.starter) || s.begun >= 0 && (s.parts.isEmpty() || n - s.begun > s.limit + 30)) { end(s, n, gone ? 0 : TIRED); return; }
        if (!s.parts.isEmpty() && part(s, s.starter) == null) { s.starter = s.parts.get(0).sp; s.ownerAsks = -100; } // quem fica assume: relógio, Impulso e finalização seguem como estavam
        if (s.phase == Phase.FINISH && n - s.at < WIND && part(s, s.diver) == null) { s.phase = Phase.AIR; s.diver = null; } // quem ia descer saiu antes do arremesso: o outro continua
        switch (s.phase) {
            case RISE -> {
                int t = n - s.at;
                double k = Math.min(1, t / (double) CLIMB), up = 1 - (1 - k) * (1 - k);
                s.hold = new Vec3(0, s.floor + s.high * up - Math.max(0, t - CLIMB) * 0.02, 0).add(e.getX(), 0, e.getZ());
                if (t <= CLIMB) s.hold = s.hold.add(s.drift.scale(1.0 / CLIMB));
                carry(e, s.hold);
                if (t >= CLIMB && !s.parts.isEmpty() && n - s.parts.get(0).since >= WARP) { s.phase = Phase.AIR; s.hold = e.position(); }
                else if (t > APEX && s.parts.isEmpty()) { end(s, n, TIRED); return; } // ninguém veio: ele cai sozinho
            }
            case AIR -> {
                s.shake = s.shake.scale(0.72);
                carry(e, s.hold.add(s.shake).add(0, Math.sin((n - s.begun) * 0.22) * 0.06, 0));
                if (!judge(s, n)) return;
            }
            case FINISH -> { if (!plunge(s, n)) return; }
        }
        for (Part p : s.parts) seat(s, p, n);
    }

    private static boolean valid(Session s, Part p) {
        ServerPlayer sp = p.sp;
        return !sp.hasDisconnected() && sp.isAlive() && !sp.isSpectator() && sp.level() == s.level && !sp.isInWater() && sp.getVehicle() == null && Sample.owns(sp) && !Arms.scripted(sp) && p.lost < 14;
    }

    /** Quem golpeou acertou? Quem parou? Já é hora de cair? Falso se a sequência acabou aqui. */
    private static boolean judge(Session s, int n) {
        boolean waiting = false, able = false, free = true;
        for (Part p : s.parts) {
            Kit k = kit(p.sp);
            if (k == null) { waiting = true; free = false; continue; } // trocando de arma: a janela de inatividade ainda decide
            int i = Math.max(0, Math.min(k.contact.length - 1, p.step - 1));
            // Suspenso, o alvo não tem como sair do arco. A lâmina tem o primeiro tick da janela para encontrá-lo; depois disso o servidor confirma, ainda
            // com a arma passando por ele. 0.10.20: quem diz a hora é o relógio do próprio golpe, que corre mais ou menos com pressa e lentidão; e uma vez
            // só: se o alvo recusar o dano, a arma encostou do mesmo jeito e a sequência segue.
            if (p.strikeAt > 0 && p.contactAt < 0 && !p.tried && meets(p, k, i, n) && reach(s, p, k)) {
                p.tried = true;
                land(s, p);
                if (!s.e.isAlive()) return true;
                if (p.contactAt < 0) hit(p.sp, s.e, "ar" + (i + 1));
            }
            boolean busy = n - p.since < WARP + 2 || n - p.strikeAt < k.contact[i] + 6 || !EpicFightServer.ready(p.sp) && n - Math.max(p.strikeAt, p.since) < 24;
            if (busy) free = false; else p.late++;
            if (busy) p.late = 0;
            waiting |= busy || p.late <= (p.contactAt < 0 && p.strikeAt > 0 ? IDLE - 6 : IDLE);
            able |= s.balance >= k.price;
        }
        boolean close = n - s.begun >= s.limit - DESCENT;
        if (s.hits > 0 && s.diver == null && (!able && free || close)) { // o último acerto se fecha sozinho
            Part d = part(s, s.starter);
            if (d == null || kit(d.sp) == null) for (Part p : s.parts) if (kit(p.sp) != null) d = p;
            if (d != null && kit(d.sp) != null && (EpicFightServer.ready(d.sp) || n - s.begun >= s.limit - DESCENT + 8)) { Sample.deal(d.sp, "final"); if (s.phase == Phase.FINISH) return true; }
        }
        if (close && s.hits == 0 || !waiting || n - s.begun > s.limit) { end(s, n, TIRED); return false; }
        return true;
    }

    /** A janela deste golpe já está aberta há um instante? Sem leitura do relógio dele, valem os ticks de sempre, com folga. */
    private static boolean meets(Part p, Kit k, int i, int n) {
        if (!Sample.step(p.sp).equals("ar" + (i + 1))) return false;
        float at = EpicFightServer.within(p.sp);
        int into = n - p.strikeAt - k.contact[i];
        return at < 0 ? into >= 4 && into <= 6 : at >= k.open[i] + 0.05f && at <= k.open[i] + 0.30f;
    }

    /** Fere o alvo com o golpe em curso e o tira da lista do Epic Fight, para a mesma passagem não valer duas vezes. */
    private static void land(Session s, Part p) {
        EpicFightServer.tried(p.sp, s.e);
        Contacts.fresh(s.e);
        s.e.hurt(p.sp.damageSources().playerAttack(p.sp), (float) p.sp.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5f);
    }

    private static boolean reach(Session s, Part p, Kit k) {
        return p.sp.position().distanceTo(s.e.position()) < s.e.getBbWidth() / 2 + s.e.getBbHeight() / 2 + k.gap + 1.6 && Spells.clear(p.sp, p.sp.getEyePosition(), s.e);
    }

    private static final int WIND = 7;

    /** O último golpe: um instante por cima do alvo, o arremesso, e os dois descem juntos. */
    private static boolean plunge(Session s, int n) {
        LivingEntity e = s.e;
        int t = n - s.at;
        Part d = part(s, s.diver);
        if (d == null) { end(s, n, TIRED); return false; }
        if (t < WIND) { carry(e, s.hold); return true; }
        if (t == WIND) {
            s.fall = 0.45;
            for (Part p : new ArrayList<>(s.parts)) if (p != d) out(s, p); // o outro desce em pé, por conta própria
        }
        s.fall = Math.min(1.55, s.fall + 0.2);
        double before = e.getY();
        carry(e, e.position().add(0, -s.fall, 0));
        boolean ground = e.getY() - before > -s.fall + 0.05;
        if (!ground) { // sem chão até aqui: os dois só caem. Pouso, dano e poeira são de quem encontrou o chão
            if (t < 60) return true;
            end(s, n, TIRED);
            return false;
        }
        Kit k = kit(d.sp) == null ? HAMMER : kit(d.sp);
        if (!s.closed && reach(s, d, k)) { // a queda inteira com a arma nele, e nenhum contato registrado
            land(s, d);
            if (!e.isAlive()) { end(s, n, 0); return false; }
        }
        // Um impacto só: chão, dano, som e cena saem daqui.
        float strength = (float) Math.max(0.55, Math.min(1, s.high / 7));
        Vec3 at = e.position(), dir = Vec3.directionFromRotation(0, d.sp.getYRot());
        out(s, d, 0.9f); // ainda por cima do alvo: termina de descer com o peso
        if (e instanceof Poised q) q.addPosture(k.posture);
        Sample.deal(d.sp, "pouso");
        WeaponFx.send(s.level, at, WeaponFx.LAND, Arms.of(d.sp.getMainHandItem()), 0, at, dir, 1 + strength);
        Manifest.sound(d.sp, at, "ar6_impacto_" + k.voice, 1.2f, 1);
        Aerial.landed(d.sp);
        end(s, n, TIRED);
        return false;
    }

    /** Leva o alvo por deslocamento simples: respeita parede e teto, e não soma velocidade. */
    private static void carry(LivingEntity e, Vec3 to) {
        Vec3 go = to.subtract(e.position());
        if (go.lengthSqr() > 2.6 * 2.6) go = go.normalize().scale(2.6);
        e.setDeltaMovement(Vec3.ZERO);
        e.fallDistance = 0; // antes de mover: tocar o chão cobraria a altura outra vez
        e.move(MoverType.SELF, go);
        e.fallDistance = 0;
        e.hasImpulse = true;
    }

    /** O lugar deste jogador agora, e o recado que o corpo dele segue. */
    private static void seat(Session s, Part p, int n) {
        Kit k = kit(p.sp);
        if (k == null) k = SCYTHE;
        p.sp.fallDistance = 0;
        int t = n - p.since;
        float pull = t < 2 ? 0 : t < WARP ? 1f / (WARP - t) : 0.55f;
        if (t == WARP - 2) Manifest.sound(p.sp, p.slot.add(0, 1, 0), "ar6_chega", 0.9f, k.pitch); // o arquivo freia duas batidas depois do começo
        if (s.phase == Phase.FINISH && p.sp == s.diver) {
            double r = Math.toRadians(p.angle), gap = s.e.getBbWidth() / 2 + 0.35;
            int u = n - s.at;
            double over = u < WIND ? s.e.getBbHeight() + 0.7 : s.e.getBbHeight() * 0.75 + 0.35;
            Vec3 to = new Vec3(s.e.getX() + Math.cos(r) * gap, s.e.getY() + over, s.e.getZ() + Math.sin(r) * gap);
            if (fits(p.sp, to)) p.slot = to;
            else p.slot = new Vec3(p.slot.x, Math.min(p.slot.y, to.y), p.slot.z);
            pull = u < WIND ? 0.4f : 0.95f;
        } else {
            boolean aims = p.strikeAt > 0 && p.contactAt < 0 && n - p.strikeAt <= k.contact[Math.max(0, Math.min(k.contact.length - 1, p.step - 1))] + 8;
            double way = aims ? 0 : turn(p.goal - p.angle), was = p.angle; // do preparo ao contato ninguém gira em volta: o flanco muda entre um golpe e outro
            p.angle += Math.max(-22, Math.min(22, way));
            Vec3 e = s.phase == Phase.RISE ? new Vec3(s.e.getX(), Math.max(s.e.getY(), s.floor + s.high * Math.min(1, (n - s.at + 2) / (double) CLIMB) * 0.95), s.e.getZ()) : s.phase == Phase.AIR ? s.hold : s.e.position();
            Vec3 to = around(s, p, k, e);
            if (fits(p.sp, to)) p.slot = to;
            else { p.angle = was; p.goal = was; } // parede no outro flanco: fica onde está
        }
        aim(s, p, s.phase == Phase.AIR || s.phase == Phase.FINISH);
        p.lost = t > WARP + 3 && p.sp.position().distanceToSqr(p.slot) > 16 ? p.lost + 1 : 0;
        int phase = t < WARP ? 1 : s.phase == Phase.FINISH ? 3 : 2;
        PacketDistributor.sendToPlayer(p.sp, new Payloads.Air(s.e.getId(), phase, s.balance, Math.max(0, s.limit - (n - s.begun)), pull,
                p.slot.toVector3f(), s.e.position().toVector3f()));
    }

    /** Trava de mira: todo golpe da sequência olha para o alvo, do preparo ao fim. */
    private static void aim(Session s, Part p, boolean on) {
        String step = on ? Sample.step(p.sp) : "";
        double x = s.e.getX() - p.sp.getX(), z = s.e.getZ() - p.sp.getZ();
        if (!step.startsWith("ar") && !step.equals("final")) { p.yaw = Float.NaN; return; }
        if (x * x + z * z < 0.04) return; // em cima dele: vale a direção que já tinha
        float yaw = (float) Math.toDegrees(Math.atan2(-x, z));
        boolean tell = Float.isNaN(p.yaw) || Math.abs(turn(yaw - p.yaw)) > 4;
        EpicFightServer.face(p.sp, yaw, tell);
        if (tell) p.yaw = yaw;
    }

    private static double turn(double a) { return net.minecraft.util.Mth.wrapDegrees(a); }

    // ------------------------------------------------------------------ sair
    private static void out(Session s, Part p) { out(s, p, 0); }
    /** @param down velocidade com que o corpo continua a descer */
    private static void out(Session s, Part p, float down) {
        s.parts.remove(p);
        weigh(p.sp, false);
        p.sp.fallDistance = 0;
        int n = p.sp.server.getTickCount();
        soft.put(p.sp, n + 60);
        if (present(s, p.sp)) locked.put(p.sp, n + 60); // cancelar de propósito (J, Arena, morte, outro mundo) devolve as teclas na hora
        if (!p.sp.hasDisconnected()) PacketDistributor.sendToPlayer(p.sp, new Payloads.Air(-1, 0, 0, 0, down, Vec3.ZERO.toVector3f(), Vec3.ZERO.toVector3f()));
    }

    private static void end(Session s, int n, int rest) {
        if (!all.remove(s)) return; // duas saídas no mesmo tick acabam uma vez
        for (Part p : new ArrayList<>(s.parts)) out(s, p);
        if (s.e.isRemoved()) return;
        hang(s, false);
        double left = s.e.getY() - s.floor;
        if (rest > 0) tired.put(s.e, n + rest + (int) Math.max(0, left * 2)); // conta do chão, mesmo quando ele ainda cai
        if (left > 1 && s.e.isAlive()) {
            falling.put(s.e, n + 60);
            s.e.setDeltaMovement(0, -0.42, 0); // cai com o próprio peso, não flutuando até ganhar velocidade
            s.e.hurtMarked = true;
        }
    }

    /** Alvo solto no alto: cai pelo próprio peso, sem que a altura do lançamento o fira de novo. */
    private static final Map<LivingEntity, Integer> falling = new WeakHashMap<>();
    @SubscribeEvent
    public static void fell(net.neoforged.neoforge.event.entity.living.LivingFallEvent event) {
        Integer until = falling.remove(event.getEntity());
        if (until != null && event.getEntity().level().getServer() != null && event.getEntity().level().getServer().getTickCount() <= until) {
            event.setCanceled(true);
            LivingEntity e = event.getEntity(); // sem ferir, o chão ainda se sente: o corpo dela dobra e levanta pó
            int mass = Rank.of(e).mass();
            if (e.level() instanceof ServerLevel lvl) {
                WeaponFx.send(lvl, e.position(), WeaponFx.REACT, null, 0, e.getId(), new Vec3(0, -1, 0), mass > 0 ? 1f : 0.8f, mass, 9, -1);
                lvl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, lvl.getBlockState(e.getOnPos())), e.getX(), e.getY() + 0.1, e.getZ(), 8 + 6 * mass, e.getBbWidth() * 0.4, 0.05, e.getBbWidth() * 0.4, 0.08);
                lvl.playSound(null, e.getX(), e.getY(), e.getZ(), com.ohm.registry.OhmSounds.extra("queda20_corpo"), net.minecraft.sounds.SoundSource.HOSTILE, mass > 0 ? 1 : 0.7f, mass > 0 ? 0.82f : 1.05f);
            }
        }
    }

    /** Arena deixada, J desligado, morte ou saída do mundo. */
    static void leave(ServerPlayer sp) {
        Session s = of(sp);
        if (s != null) out(s, part(s, sp));
        else weigh(sp, false);
        struck.removeIf(h -> h.sp == sp);
        for (Session o : new ArrayList<>(all)) if (o.parts.isEmpty() && o.starter == sp && !present(o, sp)) end(o, now(sp), TIRED); // o que esperava por ele cai agora
        if (!Lab.sample(sp)) locked.remove(sp);
    }

    private static void weigh(ServerPlayer sp, boolean none) {
        var g = sp.getAttribute(Attributes.GRAVITY);
        if (g == null) return;
        if (none) g.addOrUpdateTransientModifier(new AttributeModifier(LIGHT, -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        else g.removeModifier(LIGHT);
    }

    static void stopped() {
        for (Session s : new ArrayList<>(all)) { for (Part p : s.parts) weigh(p.sp, false); hang(s, false); }
        all.clear();
        struck.clear();
        tired.clear();
        soft.clear();
        locked.clear();
        falling.clear();
        barred.clear();
    }

    /** 0.10.22: o alvo suspenso só pertence a quem está no ar com ele. Habilidade, flecha ou golpe de quem está embaixo passa sem tocá-lo. */
    static boolean spared(ServerPlayer sp, Entity e) {
        for (Session s : all) if (s.e == e) return part(s, sp) == null;
        return false;
    }
    @SubscribeEvent
    public static void untouched(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (!all.isEmpty() && event.getSource().getEntity() instanceof ServerPlayer sp && spared(sp, event.getEntity())) event.setCanceled(true);
    }

    /** Está suspenso por uma sequência (para quem não deve mexer nele agora)? */
    public static boolean held(Entity e) { for (Session s : all) if (s.e == e) return true; return false; }
}
