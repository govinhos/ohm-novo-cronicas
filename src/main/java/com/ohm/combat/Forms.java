package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.combat.Powers.Act;
import com.ohm.combat.Powers.Beat;
import com.ohm.combat.Powers.Power;
import com.ohm.registry.OhmSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Executa os golpes da tabela {@link Powers} (0.10.5): marca o tempo, acha quem está na forma, fere, prende, puxa. O desenho sai com
 * as mesmas medidas. É dano secundário: não conta como golpe da arma, então não arma outro poder, não devolve vigor e não vale
 * como aparo ({@link #striking}).
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Forms {
    /** Ticks entre as batidas de uma zona. */
    public static final int PULSE = 10;
    private static final int LIMIT = 48;

    /** Uma habilidade em curso: quem usou, de onde e o que já tocou. */
    static final class Cast {
        final UUID owner;
        final ServerLevel level;
        final Power power;
        final int k, start;
        final Vec3 contact, dir;
        final Arms.Profile arm;
        final double scale;
        /** Quantos toques feriram: a ação que erra custa mais (Tendão de Caça). */
        int hits;
        /** A habilidade ainda deve o Ímpeto: paga no primeiro golpe que ferir de verdade. */
        boolean owes;
        /** Rente ao chão: o primeiro degrau alto para o golpe (Linha Rasante). */
        boolean low;
        /** Reação de grupo: fere, mas não deixa outra marca. */
        boolean quiet;
        /** Tem cena própria: a forma da tabela não se desenha por cima (0.10.23). */
        boolean bare;
        /** Presa a este inimigo: as batidas o seguem e só ferem a ele; se ele cair, sumir ou se esconder, perdem-se (enlace, 0.10.24). */
        LivingEntity bound;
        Cast(ServerPlayer sp, Power power, int k, Vec3 contact, Vec3 dir, double scale) {
            owner = sp.getUUID(); level = sp.serverLevel(); start = now(sp); arm = Arms.of(sp.getMainHandItem());
            this.power = power; this.k = k; this.contact = contact; this.dir = dir;
            this.scale = scale * Powers.Grip.scale(arm);
        }
    }

    private record Task(Cast cast, Beat beat, int at) {}

    private static final List<Task> tasks = new ArrayList<>();
    private static boolean striking, crowning;

    private Forms() {}

    /** Os golpes que este jogador acabou de pedir (neste tick) ainda vão sair? Então a paga da habilidade espera o acerto. */
    static boolean owes(ServerPlayer sp) {
        int n = now(sp);
        for (int i = tasks.size() - 1; i >= 0; i--) {
            Cast c = tasks.get(i).cast;
            if (c.start != n || !c.owner.equals(sp.getUUID()) || c.quiet) continue;
            c.owes = true;
            return true;
        }
        return false;
    }

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }
    /** Um golpe de poder está ferindo agora. */
    static boolean striking() { return striking; }
    /** E é de uma suprema: os pulsos dela não rendem Ímpeto. */
    static boolean crowning() { return crowning; }

    static Vec3 flat(Vec3 d) { Vec3 f = new Vec3(d.x, 0, d.z); return f.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : f.normalize(); }

    static Cast run(ServerPlayer sp, Power p, int k, Vec3 contact, double scale) {
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        Cast c = new Cast(sp, p, k, contact, flat(Spells.dir(sp)), scale);
        if (arm == null) return c;
        queue(c, Powers.beats(p, k, arm));
        return c;
    }

    /** Golpe de medidas próprias (reações de grupo, trajetos), com o corpo e as regras dos demais. */
    static Cast run(ServerPlayer sp, Power p, int k, Vec3 contact, Vec3 dir, double scale, List<Beat> beats) {
        Cast c = new Cast(sp, p, k, contact, flat(dir), scale);
        queue(c, beats);
        return c;
    }

    private static void queue(Cast c, List<Beat> beats) {
        for (Beat b : beats) {
            if (tasks.size() >= LIMIT) break;
            tasks.add(new Task(c, b, c.start + b.delay()));
        }
    }

    static void cancel(ServerPlayer sp) { tasks.removeIf(t -> t.cast.owner.equals(sp.getUUID())); }

    @SubscribeEvent
    public static void world(ServerTickEvent.Post event) {
        if (tasks.isEmpty()) return;
        int now = event.getServer().getTickCount();
        for (Task t : new ArrayList<>(tasks)) {
            if (now < t.at || !tasks.contains(t)) continue;
            ServerPlayer sp = event.getServer().getPlayerList().getPlayer(t.cast.owner);
            boolean zone = t.beat.shape() == Powers.Shape.ZONE;
            if (sp == null || !sp.isAlive() || sp.level() != t.cast.level || !zone || now - t.at >= t.beat.b()) tasks.remove(t);
            if (sp == null || !sp.isAlive() || sp.level() != t.cast.level || zone && ((now - t.at) % PULSE != 0 || now - t.at >= t.beat.b())) continue;
            beat(sp, t.cast, t.beat, now == t.at);
        }
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { tasks.clear(); }

    // ------------------------------------------------------------------ um golpe
    private static void beat(ServerPlayer sp, Cast c, Beat b, boolean first) {
        if (c.bound != null) { follow(sp, c, b, first); return; }
        Vec3 base = b.self() ? sp.position() : ground(sp, c.contact), dir = b.self() && b.shape() != Powers.Shape.LINE ? flat(Spells.dir(sp)) : c.dir;
        Vec3 at = base.add(dir.scale(b.ahead()));
        double a = b.shape() == Powers.Shape.CHAIN ? b.a() : b.a() * c.scale, w = b.shape() == Powers.Shape.LINE || b.shape() == Powers.Shape.CROSS ? b.b() * c.scale : b.b();
        if (b.shape() == Powers.Shape.LINE) { // para na parede, na altura do peito
            Vec3 up = at.add(0, c.low ? 0.35 : 1, 0);
            a = Math.max(0.6, Spells.wall(sp, up, up.add(dir.scale(a))).distanceTo(up));
        }
        if (b.shape() == Powers.Shape.CHAIN) { chain(sp, c, b, b.self() ? at.add(0, 1.1, 0) : c.contact); return; }
        if (first) {
            if (!c.bare) WeaponFx.send(c.level, at, WeaponFx.FORM, c.arm, c.k, c.power.ordinal(), b.shape().ordinal(), at, dir, a, w, b.act().ordinal(), life(b));
            pass(c, at, b);
        }
        List<LivingEntity> in = new ArrayList<>(Spells.near(sp, at, a + 1.5));
        final double reach = a;
        in.removeIf(e -> !inside(b.shape(), at, dir, reach, w, e) || !Spells.clear(sp, at.add(0, 1, 0), e));
        int fed = 0;
        LivingEntity near = null;
        int said = SILENT;
        for (LivingEntity e : in) {
            if (hit(sp, c, b, e, at, dir)) fed++; else if (fed > 0) continue;
            if (near == null || weight(reply) > weight(said) || reply == said && e.distanceToSqr(at) < near.distanceToSqr(at)) { near = e; said = reply; } // a resposta mais forte fala por todos
        }
        if (near != null && (fed > 0 || first)) land(c, near.getBoundingBox().getCenter(), b, said, first); // uma voz por batida, no corpo atingido
    }

    /** A batida presa: no corpo dele, onde quer que o empurrão o tenha deixado, enquanto estiver perto do contato e à vista de quem bateu ou do lugar do golpe. */
    private static void follow(ServerPlayer sp, Cast c, Beat b, boolean first) {
        LivingEntity e = c.bound;
        if (!e.isAlive() || e.isRemoved() || e.level() != c.level || Juggle.spared(sp, e) || e.position().distanceTo(c.contact) > Bond.LEASH || !sp.hasLineOfSight(e) && !Spells.clear(sp, c.contact.add(0, 1, 0), e)) return;
        Vec3 at = e.position();
        if (first) pass(c, at, b);
        hit(sp, c, b, e, at, c.dir);
        land(c, e.getBoundingBox().getCenter(), b, reply, first);
    }

    static int life(Beat b) { return b.shape() == Powers.Shape.ZONE ? (int) b.b() : b.shape() == Powers.Shape.PILLAR ? 16 : 14; }

    /** Quanto de cada lado os dois cortes inclinados cobrem, em partes do comprimento (PowerShapes.cross). */
    public static final double CROSS_HALF = 0.425;

    /** A mesma conta para ferir e para o desenho da ficha: distância pela borda do corpo. */
    private static boolean inside(Powers.Shape s, Vec3 at, Vec3 dir, double a, double b, LivingEntity e) {
        Vec3 to = e.position().subtract(at);
        if (Math.abs(to.y) > 2.6) return false;
        Vec3 f = new Vec3(to.x, 0, to.z);
        double r = e.getBbWidth() / 2, along = f.dot(dir), off = Math.abs(f.dot(Spells.right(dir))), far = f.length();
        return switch (s) {
            case LINE -> along > -r && along < a + r && off < b + r;
            case CROSS -> Math.abs(along) < Math.max(0.9, b) + r && off < a * CROSS_HALF + r; // dois cortes de pé, um sobre o outro: larga e rasa como o desenho
            case ARC -> far < a + r && (b >= Math.PI - 0.01 || far < 0.6 + r || along / Math.max(0.01, far) > Math.cos(Math.min(Math.PI, b + r / Math.max(0.5, far))));
            default -> far < a + r;
        };
    }

    /** Verdadeiro se feriu. Imune, protegido ou em transição: nada de marca, Ímpeto, controle nem conta de acerto. */
    private static boolean hit(ServerPlayer sp, Cast c, Beat b, LivingEntity e, Vec3 at, Vec3 dir) {
        boolean crown = Powers.crown(c.power, c.k);
        reply = SILENT;
        if (crown && !crowned(c, e)) return false;
        boolean big = Spells.heavy(e);
        Vec3 out = e.position().subtract(at), way = b.act() == Act.PUSH && out.horizontalDistanceSqr() > 0.01 ? out : dir;
        striking = true;
        crowning = crown;
        float part = !crown ? 1 : big && c.k == Powers.CROWN + 1 && c.power == Power.ORUN && c.hits > 0 ? 0.3f : 1; // Bosque: o chefe só sente inteiro o primeiro pulso
        boolean in, was = e instanceof Poised q0 && q0.broken();
        float bar = e instanceof Poised q ? q.posture() : 0;
        try { in = Spells.wound(sp, e, b.damage(), part * b.posture() * (b.act() == Act.BREAK ? 1.3f : 1) + (big && b.act() != Act.NONE ? 3 : 0), way, b.act() == Act.PUSH ? 0.55 : 0.05); }
        finally { striking = false; }
        if (!in && !(e instanceof Poised q && (q.posture() > bar || q.broken()))) { crowning = false; reply = IMMUNE; return false; } // a casca que segura o dano mas cede na postura conta
        c.hits++;
        reply = !was && e instanceof Poised q && q.broken() ? BROKE : in ? HURT : HELD;
        if (!c.quiet) Manifest.marked(sp, c, e);
        crowning = false;
        if (c.owes) { c.owes = false; Manifest.paid(sp, c); }
        if (b.act() == Act.HOOK) hook(sp, c, e, big);
        if (big) { // 0.10.47: quem não se empurra ainda sente a hora: o golpe de Aethr que quebra ou prende atrasa o relógio dele
            if (c.power == Power.AETHR && (b.act() == Act.BREAK || b.act() == Act.PIN)) Lei.slow(e, 0.5, 14, Lei.INSTANT);
            return true;
        }
        switch (b.act()) {
            case PULL -> pull(e, at, 0.42);
            case PIN -> { if (e instanceof Poised p) p.interrupt(); Spells.bind(e, 1, b.shape() == Powers.Shape.ZONE ? PULSE + 2 : 26); }
            case LIFT -> { e.setDeltaMovement(0, 0.52 * (1 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)), 0); e.hurtMarked = true; if (e instanceof Poised p) p.interrupt(); }
            case BREAK -> { if (e instanceof Poised p) p.interrupt(); }
            default -> { }
        }
        return true;
    }

    /** Duas supremas ao mesmo tempo não se somam no mesmo alvo: vale a de quem chegou primeiro, por dois segundos. */
    private static final java.util.Map<LivingEntity, Object[]> crowns = new java.util.WeakHashMap<>();
    private static boolean crowned(Cast c, LivingEntity e) {
        int n = c.level.getServer().getTickCount();
        Object[] was = crowns.get(e);
        if (was != null && !was[0].equals(c.owner) && n - (int) was[1] < 40) return false;
        crowns.put(e, new Object[] {c.owner, n});
        return true;
    }

    static void pull(LivingEntity e, Vec3 to, double k) {
        Vec3 v = new Vec3(to.x - e.getX(), 0, to.z - e.getZ());
        double d = v.length();
        if (d < 0.5) return;
        v = v.scale(Math.min(k, d * 0.25) * (1 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)) / d);
        e.setDeltaMovement(v.x, 0.12, v.z);
        e.hurtMarked = true;
    }

    /** O fio prende: o leve vem, o pesado traz o jogador até ele, sem atravessar parede nem sair do chão. */
    private static void hook(ServerPlayer sp, Cast c, LivingEntity e, boolean big) {
        Vec3 mid = e.getBoundingBox().getCenter();
        WeaponFx.send(c.level, mid, WeaponFx.THREAD, c.arm, c.k, c.power.ordinal(), sp.position().add(0, 1.1, 0), mid, 10);
        if (!big) { pull(e, sp.position().add(c.dir.scale(1.6)), 0.75); return; }
        if (c.hits > 1) return;
        Vec3 way = flat(e.position().subtract(sp.position()));
        double gap = Math.min(3, sp.distanceTo(e) - e.getBbWidth() / 2 - 1.2), far = gap < 0.3 ? 0 : Bow.room(sp, way, gap);
        if (far < 0.3) return;
        sp.setDeltaMovement(way.x * far * 0.36, 0.1, way.z * far * 0.36);
        sp.hurtMarked = true;
    }

    /** Salta de alvo em alvo a partir do contato, sem repetir. */
    private static void chain(ServerPlayer sp, Cast c, Beat b, Vec3 from) {
        Set<Integer> seen = new HashSet<>();
        if (!b.self()) for (LivingEntity e : Spells.near(sp, c.contact, 0.9)) seen.add(e.getId()); // quem já levou o contato
        for (int i = 0; i < (int) b.b(); i++) {
            LivingEntity to = null;
            for (LivingEntity e : Spells.near(sp, from, b.a())) if (!seen.contains(e.getId()) && Spells.clear(sp, from, e) && (to == null || e.distanceToSqr(from) < to.distanceToSqr(from))) to = e;
            if (to == null) {
                if (i > 0) return;
                for (LivingEntity e : Spells.near(sp, from, 1.6)) to = e; // um alvo só: volta nele
                if (to == null) return;
            }
            seen.add(to.getId());
            Vec3 at = to.getBoundingBox().getCenter();
            WeaponFx.send(c.level, at, WeaponFx.THREAD, c.arm, c.k, c.power.ordinal(), from, at, 12);
            hit(sp, c, b, to, from, flat(at.subtract(from)));
            if (i < 2) land(c, at, b, reply, true);
            if (!b.self()) from = at;
        }
    }

    /** O piso logo abaixo, para o desenho não flutuar. */
    static Vec3 ground(ServerPlayer sp, Vec3 p) {
        Vec3 top = p.add(0, 0.3, 0), low = Spells.wall(sp, top, top.add(0, -5, 0));
        return low.y <= top.y - 4.99 ? p : low;
    }

    private static final String[][] VOICE = {{}, {"aethr_corte", "aethr_poco", "aethr_corte"}, {"orun_brasa", "orun_raiz", "orun_vapor"}, {"nhar_garra", "nhar_placa", "nhar_garra"}, {"avesso_papel", "avesso_tinta", "avesso_papel"}};
    private static String voice(Cast c) { return c.power == Power.ORUN && c.k > OrunNova.MEET ? OrunNova.voice(c.k) : VOICE[c.power.ordinal()][Powers.branch(c.k)]; }

    private static void play(Cast c, Vec3 at, net.minecraft.sounds.SoundEvent s, float volume, float pitch) { c.level.playSound(null, at.x, at.y, at.z, s, SoundSource.PLAYERS, volume, pitch); }
    private static float deep(Beat b) {
        double wide = b.shape() == Powers.Shape.RING || b.shape() == Powers.Shape.ARC ? b.a() : b.shape() == Powers.Shape.LINE ? 2 : 1;
        return (float) Math.max(0.75, 1.2 - 0.08 * wide);
    }

    /** O que o corpo respondeu ao último golpe: feriu, a casca segurou e a postura cedeu, a postura quebrou, não entrou. */
    private static final int SILENT = -1, HURT = 0, HELD = 1, BROKE = 2, IMMUNE = 3;
    private static int reply;
    private static int weight(int said) { return switch (said) { case BROKE -> 4; case HURT -> 3; case HELD -> 2; case IMMUNE -> 1; default -> 0; }; }

    /** O golpe passa: a matéria do poder no ar, fina e baixa. É tudo o que se ouve quando ele erra. */
    private static void pass(Cast c, Vec3 at, Beat b) {
        play(c, at, OhmSounds.extra(voice(c)), 0.42f, deep(b) * 1.18f);
    }

    /** 0.10.23: no novo combate quem usou o poder sente o contato (client/render/Impact.power), com o peso desta batida: 0 leve, 1 firme, 2 fecha. */
    private static void feel(Cast c, Vec3 at, Beat b) {
        ServerPlayer sp = c.level.getServer().getPlayerList().getPlayer(c.owner);
        int matter = switch (c.power) { case AETHR -> 0; case ORUN -> switch (c.k) { case OrunNova.FIRE -> 1; case OrunNova.WATER -> 2; case OrunNova.EARTH -> 3; case OrunNova.WIND -> 4; default -> -1; }; case NHAR -> 5; default -> -1; };
        if (sp == null || matter < 0 || !com.ohm.yard.Lab.sample(sp)) return;
        WeaponFx.tell(sp, WeaponFx.POWER, c.arm, c.k, sp.getId(), matter, c.bare ? 1 : b.act() == Act.BREAK || b.damage() >= 8 ? 2 : b.damage() < 3 ? 0 : 1, at, c.dir);
    }

    /**
     * E chega. Feriu: a voz inteira do poder com a matéria da arma por baixo. A casca segurou: raspa. Quebrou: estala por cima de
     * tudo. Não entrou: um toque morto, sem peso. O erro não passa por aqui; dele só se ouve {@link #pass}.
     */
    private static void land(Cast c, Vec3 at, Beat b, int said, boolean first) {
        if (said == SILENT) return;
        if (first && (said == HURT || said == BROKE)) feel(c, at, b);
        if (said != HURT && (first || said == BROKE)) WeaponFx.send(c.level, at, WeaponFx.REPLY, c.arm, c.k, at, c.dir, said);
        if (said == IMMUNE) { play(c, at, OhmSounds.extra("golpe_imune"), 0.55f, 1f); return; }
        if (said == HELD) { play(c, at, OhmSounds.extra("golpe_cede"), first ? 0.8f : 0.4f, 1f); return; }
        if (said == BROKE) play(c, at, OhmSounds.extra("golpe_quebra"), 1f, 1f);
        if (first && c.power == Power.ORUN) play(c, at, OhmSounds.extra("orun_choque"), 0.6f, deep(b));
        if (first && c.power == Power.AETHR) play(c, at, OhmSounds.extra("aethr_contato"), 0.6f, deep(b)); // o grave do Aethr só existe no contato
        float v = first ? 1 : 0.5f; // as batidas seguintes de uma zona não repetem o impacto cheio
        play(c, at, OhmSounds.extra(voice(c)), 0.9f * v, deep(b));
        if (c.arm != null && !Spells.wields(c.arm)) play(c, at, OhmSounds.impact(c.arm.preset()), 0.5f * v, Powers.crown(c.power, c.k) ? 0.7f : 0.85f);
    }
}
