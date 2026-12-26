package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.compat.EpicFightServer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 0.10.15 (orientação 034): a luta no ar do novo combate. Aqui ficam o salto livre (até dois golpes, descer e continuar do
 * chão) e a resposta física de quem apanha. A sequência com alvo lançado é de {@link Juggle} (0.10.16). Quem escolhe quando golpear é
 * {@link Sample}. Os clipes de {@code tools/blender (gestos_marreta.py e gestos_foice.py)} não movem o corpo: quem move são estes arquivos.
 *
 * <p>Sem voo: um salto dá no máximo {@link #STRIKES} golpes e uma esquiva. Nada atravessa parede, teto ou borda sem chão.
 * Quem pode ser lançado é o papel da criatura que diz ({@link com.ohm.creature.Rank}); chefe sente o golpe na postura.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Aerial {
    private static final ResourceLocation LIGHT = ResourceLocation.fromNamespaceAndPath(OhmMod.MOD_ID, "combate_aereo");
    private static final int STRIKES = 2, EVADE = 8;
    private static final double LOW = 1.2, PIT = 24;

    /** Empurrão marcado para depois do recuo comum do jogo, que de outro modo o apagaria. */
    private record Shove(LivingEntity e, int at, Vec3 v, boolean whole) {}

    private static final class Air {
        boolean up, air, evaded, soft;
        int strikes, hits, preyUntil, softUntil, lowUntil = -1, dive = -1, fallAt = -1, evadeAt = -100, liftAt = -1;
        double y, vy, from;
        String last = "";
        LivingEntity prey;
        final Set<Integer> crushed = new HashSet<>();
        final List<Shove> shoves = new ArrayList<>();
        final Map<LivingEntity, Integer> lifted = new HashMap<>();
    }

    private static final Map<UUID, Air> all = new HashMap<>();

    private Aerial() {}

    private static Air of(ServerPlayer sp) { return all.computeIfAbsent(sp.getUUID(), k -> new Air()); }
    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }
    private static Vec3 heading(ServerPlayer sp) { return Vec3.directionFromRotation(0, sp.getYRot()); }

    /** Esta arma tem os clipes do ar? Primeiro as duas de referência; arma nova: os clipes e o nome aqui. */
    static boolean has(Sample.Style s) { return s != null && (s.clip().equals("decima_batida_colossal") || s.clip().equals("lua_cobre_colossal")); }
    private static boolean has(ServerPlayer sp) { return has(Sample.style(sp)); }

    // ------------------------------------------------------------------ o que Sample pergunta
    /** Golpe do ataque pedido com os pés fora do chão; null: nada sai. */
    static String air(ServerPlayer sp) {
        if (!has(sp)) return "ar";
        if (Juggle.in(sp)) return Juggle.next(sp);
        if (Juggle.pursue(sp)) { rest(sp, of(sp)); return null; }
        Air a = of(sp);
        if (a.dive >= 0 || a.fallAt >= 0) return null;
        boolean falls = sinks(sp);
        if (a.strikes >= STRIKES) return falls ? "mergulho" : null;
        if (a.strikes == 0 && a.vy < -0.25 && falls && height(sp, 2.6) >= 2.5) return "mergulho"; // já caindo de alto: a queda vira golpe
        String step = a.strikes == 0 ? a.vy > 0.08 || a.up ? "ar1" : "ar2" : a.last.equals("ar1") ? "ar2" : "ar1";
        a.strikes++;
        a.last = step;
        return step;
    }

    /** Ataque com os pés no chão: vazio se o corpo já foi até o alvo lançado, "baixo" logo depois de aterrissar, null para a sequência comum. */
    static String ground(ServerPlayer sp) {
        if (!has(sp)) return null;
        if (Juggle.in(sp)) return ""; // encostou num beiral durante a sequência: ela continua mandando
        if (Juggle.pursue(sp)) { rest(sp, of(sp)); return ""; }
        Air a = all.get(sp.getUUID());
        if (a == null) return null;
        if (now(sp) > a.lowUntil) return null;
        a.lowUntil = -1;
        return "baixo";
    }

    /** Botão mantido durante o golpe no ar: o corpo se compromete com a queda. */
    static boolean holds(ServerPlayer sp) {
        if (Juggle.in(sp)) return Juggle.holds(sp);
        Air a = all.get(sp.getUUID());
        return a != null && has(sp) && a.air && a.strikes > 0 && a.dive < 0 && a.fallAt < 0 && sinks(sp);
    }

    /** O golpe da queda: junto com o alvo suspenso, ou o mergulho do salto livre. */
    static String fall(ServerPlayer sp) { return Juggle.in(sp) ? "final" : "mergulho"; }

    /** A queda com o alvo acabou de bater no chão: o corpo sai dela baixo, pronto para continuar. */
    static void landed(ServerPlayer sp) { Air a = of(sp); rest(sp, a); a.y = sp.getY(); a.lowUntil = now(sp) + 30; }

    /** Um golpe começou no corpo. */
    static void began(ServerPlayer sp, String step) {
        if (!has(sp)) return;
        if (Juggle.in(sp)) { Juggle.began(sp, step); return; }
        Air a = of(sp);
        int n = now(sp);
        switch (step) {
            case "ar1", "ar2" -> { if (n <= a.preyUntil && a.prey != null) ease(a, n, 18); Manifest.sound(sp, heavy(sp) ? "ar8_arma_peso" : "ar8_arma_foice", 0.6f, 1); }
            case "mergulho" -> {
                a.dive = n;
                a.from = sp.getY();
                a.up = true;
                a.softUntil = 0;
                a.crushed.clear();
                move(sp, new Vec3(0, 0.12, 0));
                Manifest.sound(sp, heavy(sp) ? "ar8_desce_peso" : "ar8_desce_foice", 0.9f, 1);
            }
            case "lanca" -> Manifest.sound(sp, "ar5_lanca", 0.9f, heavy(sp) ? 0.9f : 1.15f);
            default -> { }
        }
    }

    /** Parte do dano: quem a queda já atingiu recebe menos do pouso. */
    static float worth(ServerPlayer sp, LivingEntity e, String step) {
        Air a = all.get(sp.getUUID());
        return a != null && step.startsWith("pouso") && a.crushed.contains(e.getId()) ? 0.45f : 1;
    }

    /** Ticks desde o começo da esquiva no ar, enquanto ela protege; −1 fora dela. */
    static int dodging(ServerPlayer sp) {
        Air a = all.get(sp.getUUID());
        int t = a == null ? -1 : now(sp) - a.evadeAt;
        return t >= 0 && t < EVADE ? t : -1;
    }

    // ------------------------------------------------------------------ esquivar, trocar
    /** Esquiva no ar: uma por salto, para um dos oito lados do corpo. Não vale durante a queda. */
    static void dodge(ServerPlayer sp, int octant) {
        if (!Sample.owns(sp) || !has(sp) || Arms.scripted(sp)) return;
        Air a = of(sp);
        int n = now(sp);
        if (Juggle.in(sp)) { if (Juggle.dodge(sp, octant)) a.evadeAt = n; return; }
        if (sp.onGround() || sp.isInWater() || a.evaded || a.dive >= 0 || a.fallAt >= 0 || !EpicFightServer.ready(sp) && !Sample.spent(sp, 9)) return;
        float cost = Vigor.quote(sp), v = EpicFightServer.stamina100(sp);
        if (v >= 0 && v < cost || !EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + Sample.style(sp).clip() + Sample.MARK + "giro")) return;
        Vigor.spend(sp, cost);
        Vigor.dodged(sp);
        a.evaded = true;
        a.evadeAt = n;
        a.up = true;
        a.softUntil = Math.min(a.softUntil, n + 6);
        move(sp, Vec3.directionFromRotation(0, sp.getYRot() + octant * 45).scale(0.5).add(0, Math.max(0.05, Math.min(0.14, a.vy)), 0));
        Manifest.sound(sp, "ar5_giro", 0.7f, 1.3f);
    }

    /** A Foice que já acertou no ar entrega o alvo à Marreta: a troca vale agora, e a queda sai com a arma nova. */
    public static boolean swaps(ServerPlayer sp, Arms.Profile to) {
        if (Juggle.in(sp)) return Sample.owns(sp) && Juggle.swaps(sp, to);
        Air a = all.get(sp.getUUID());
        Sample.Style s = Sample.style(sp);
        return a != null && to != null && Sample.owns(sp) && a.air && a.hits > 0 && a.dive < 0 && a.fallAt < 0 && s != null && s.clip().equals("lua_cobre_colossal")
                && (to == Arms.BATIDA_COLOSSAL || to == Arms.MALHO) && sinks(sp);
    }

    public static void swapped(ServerPlayer sp) {
        if (Juggle.in(sp)) { Juggle.swapped(sp); Sample.settle(sp); return; }
        Air a = of(sp);
        a.fallAt = now(sp) + 2;
        Sample.settle(sp); // carga e pedido da outra arma não passam para esta
    }

    // ------------------------------------------------------------------ andamento
    /** Chamado por {@link Sample} a cada tick em que o novo combate manda no ataque. */
    static void tick(ServerPlayer sp) {
        Air a = all.get(sp.getUUID());
        if (a == null) { if (!has(sp) || sp.onGround()) return; a = of(sp); a.y = sp.getY(); }
        int n = now(sp);
        a.vy = sp.getY() - a.y;
        a.y = sp.getY();
        shove(a, n);
        if (a.prey != null && (n > a.preyUntil || !a.prey.isAlive() || a.prey.level() != sp.level())) a.prey = null;
        if (!has(sp) || Juggle.in(sp)) { rest(sp, a); return; }
        boolean off = !sp.onGround() && !sp.isInWater() && !sp.onClimbable();
        if (off && !a.air && !a.up) { a.strikes = a.hits = 0; a.evaded = false; }
        if (a.up) sp.fallDistance = 0; // quem desce de propósito pousa em pé
        if (off) {
            if (a.fallAt >= 0 && n >= a.fallAt) { a.fallAt = -1; Sample.deal(sp, "mergulho"); }
            if (a.dive >= 0) dive(sp, a, n);
        } else if (a.air) land(sp, a, n);
        else if (a.up && n > a.dive + 5) { a.up = false; a.dive = a.fallAt = -1; } // o salto não saiu do chão
        a.air = off;
        boolean soft = off && a.dive < 0 && n < a.softUntil;
        if (soft != a.soft) { a.soft = soft; weigh(sp, soft ? -0.55 : 0); }
    }

    private static void dive(ServerPlayer sp, Air a, int n) {
        int t = n - a.dive;
        if (t > 3 && !Sample.step(sp).startsWith("mergulho") || t > 60) { a.dive = -1; return; } // um golpe inimigo desfez a queda
        if (t != 6) return;
        Vec3 way = heading(sp).scale(0.22);
        LivingEntity e = a.prey;
        if (e != null && e.distanceToSqr(sp) < 16) {
            Vec3 to = new Vec3(e.getX() - sp.getX(), 0, e.getZ() - sp.getZ());
            double d = Math.max(0, to.length() - 1.2);
            way = to.lengthSqr() < 1e-4 ? Vec3.ZERO : to.normalize().scale(Math.min(0.35, d / 5));
        }
        if (!floor(sp, sp.position().add(way.scale(6)), PIT)) way = Vec3.ZERO; // nunca além da borda
        move(sp, new Vec3(way.x, -1.25, way.z));
    }

    private static void land(ServerPlayer sp, Air a, int n) {
        boolean dove = a.dive >= 0;
        double fell = a.from - sp.getY();
        if (a.up) a.lowUntil = n + (dove ? 26 : 18);
        a.dive = a.fallAt = -1;
        a.up = a.evaded = false;
        a.strikes = a.hits = 0;
        a.prey = null;
        a.softUntil = 0;
        if (!dove || !sp.onGround()) return; // a água engole o golpe
        Sample.deal(sp, "pouso");
        float k = (float) Math.max(0.35, Math.min(1, fell / 6));
        Vec3 d = heading(sp), at = sp.position().add(d.scale(1.1));
        WeaponFx.send(sp.serverLevel(), at, WeaponFx.LAND, Arms.of(sp.getMainHandItem()), 0, at, d, k);
        Manifest.sound(sp, heavy(sp) ? "ar5_pouso_peso" : "ar5_pouso_foice", 0.8f + 0.4f * k, 1.1f - 0.2f * k);
    }

    // ------------------------------------------------------------------ o corpo atingido
    @SubscribeEvent
    public static void hurt(LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0 || !(event.getSource().getDirectEntity() instanceof ServerPlayer sp) || event.getEntity() == sp || !Sample.owns(sp)
                || Technique.striking(sp) || Forms.striking()) return;
        String step = Sample.step(sp);
        if (step.isEmpty()) return;
        LivingEntity e = event.getEntity();
        Air a = of(sp);
        int n = now(sp);
        double firm = Math.min(1, e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        int kind = com.ohm.creature.Rank.of(e).mass();
        String arm = Sample.style(sp).clip();
        Control.hit(sp, e, arm, step); // antes do lançamento: quem rompeu não sobe
        boolean held = Juggle.in(sp) && Juggle.hit(sp, e, step);
        Vec3 d = heading(sp), r = Spells.right(d), blow;
        float hard = 0.6f;
        String s = step.startsWith("lanca") ? "lanca" : step.startsWith("mergulho") ? "mergulho" : step.startsWith("pouso") ? "pouso" : step;
        switch (s) {
            case "lanca" -> { blow = new Vec3(0, 1, 0).add(d.scale(0.4)); hard = 1; launch(sp, e, d); }
            case "ar1", "ar2", "ar3", "ar4", "ar5" -> {
                // cada golpe do ar empurra para um lado: de través, por baixo, de volta, por cima
                blow = switch (s) { case "ar1" -> r.scale(-0.8).add(0, 0.5, 0); case "ar2" -> d.scale(0.4).add(0, 1, 0); case "ar3" -> r.add(0, 0.2, 0); case "ar4" -> d.scale(0.6).add(0, -0.8, 0); default -> r.scale(-1).add(0, 0.3, 0); };
                hard = 0.8f;
                if (!held) juggle(sp, a, e, kind, d, n);
            }
            case "final" -> { blow = new Vec3(0, -1, 0).add(d.scale(0.2)); hard = 1; }
            case "mergulho" -> {
                blow = new Vec3(0, -1, 0).add(d.scale(0.3));
                hard = 1;
                a.crushed.add(e.getId());
                if (kind == 0 && !e.onGround() && !Juggle.held(e)) { a.lifted.remove(e); weigh(e, 0); a.shoves.add(new Shove(e, n + 1, new Vec3(d.x * 0.1, -1.1, d.z * 0.1), true)); }
            }
            case "pouso" -> {
                Vec3 out = new Vec3(e.getX() - sp.getX(), 0, e.getZ() - sp.getZ());
                blow = out.lengthSqr() < 1e-4 ? d : out.normalize();
                hard = 1;
                a.shoves.add(new Shove(e, n + 1, blow.scale(0.34 * (1 - firm)).add(0, 0.12 * (1 - firm), 0), false));
            }
            case "baixo" -> { double way = arm.startsWith("lua") ? 1 : -1; blow = r.scale(way).add(d.scale(0.4)); a.shoves.add(new Shove(e, n + 1, r.scale(0.16 * way * (1 - firm)), false)); } // a Foice varre para o outro lado
            case "1", "3", "5", "corrida", "arremate" -> { blow = r.scale(-1).add(d.scale(0.4)); a.shoves.add(new Shove(e, n + 1, r.scale(-0.16 * (1 - firm)), false)); }
            case "2", "4", "esquiva" -> { blow = r.add(d.scale(0.4)); a.shoves.add(new Shove(e, n + 1, r.scale(0.16 * (1 - firm)), false)); }
            default -> blow = d;
        }
        if (s.equals("4") || s.equals("5") || s.equals("arremate") || s.equals("carregado")) hard = 1;
        blow = blow.normalize();
        hard *= 0.88f + Math.min(0.30f, event.getNewDamage() / Math.max(1, e.getMaxHealth()) * 1.5f); // a mesma pancada pesa mais em quem perde mais vida com ela (0.10.20)
        WeaponFx.send(sp.serverLevel(), e.position(), WeaponFx.REACT, Arms.of(sp.getMainHandItem()), 0, e.getId(), blow, hard, kind, manner(arm, step), sp.getId());
        if (e.isDeadOrDying()) Coda.felled(sp, e, step);
    }

    /** Como o corpo cede: 0 corte, 1 peso, 2 estocada; +4 no golpe que lança, +8 na queda. Quem desenha é {@code client/render/Joints}. */
    private static int manner(String arm, String step) {
        int m = arm.startsWith("decima") || arm.startsWith("costela") || arm.startsWith("punhos") ? 1 : arm.startsWith("lanca") || step.equals("aparo") ? 2 : 0;
        return m + (step.startsWith("lanca") ? 4 : step.equals("final") || step.startsWith("mergulho") || step.startsWith("pouso") ? 8 : 0);
    }

    /** Quem pode subir sobe, sem precisar da postura quebrada; o golpe em preparo dele se perde. Chefe fica no chão e sente na postura. */
    private static void launch(ServerPlayer sp, LivingEntity e, Vec3 d) {
        com.ohm.creature.Rank rank = com.ohm.creature.Rank.of(e);
        if (e instanceof Poised p) p.addPosture(rank == com.ohm.creature.Rank.BOSS ? 20 : 8);
        if (rank == com.ohm.creature.Rank.MINIBOSS && e instanceof com.ohm.creature.Rank.Bearer b && !(b.yields() && b.solid())) return; // 0.10.19: só na abertura dela, a mesma medida de Control
        if (rank.rises()) Juggle.struck(sp, e, Sample.power(sp), d);
    }

    /** Acerto no ar: os dois ganham um instante de altura, uma vez por golpe, e o alvo volta para a frente da arma. */
    private static void juggle(ServerPlayer sp, Air a, LivingEntity e, int kind, Vec3 d, int n) {
        a.hits++;
        int mine = Sample.struckAt(sp);
        if (a.liftAt != mine) {
            a.liftAt = mine;
            a.up = true;
            a.shoves.add(new Shove(sp, n + 1, new Vec3(0, 0.17, 0), true));
            ease(a, n, 14);
        }
        a.prey = e;
        a.preyUntil = n + 24;
        if (kind != 0 || Juggle.held(e) || e.onGround() && !a.lifted.containsKey(e)) return;
        Vec3 want = sp.position().add(d.scale(1.8)).subtract(e.position()).scale(0.3);
        if (want.horizontalDistance() > 0.45) want = want.scale(0.45 / want.horizontalDistance());
        lift(a, e, n + 20, new Vec3(want.x, 0.19, want.z), n);
    }

    private static void lift(Air a, LivingEntity e, int until, Vec3 v, int n) {
        a.lifted.put(e, until);
        weigh(e, -0.35);
        a.shoves.add(new Shove(e, n + 1, v, true));
    }

    private static void shove(Air a, int n) {
        if (!a.shoves.isEmpty()) {
            List<Shove> due = new ArrayList<>();
            a.shoves.removeIf(s -> n >= s.at && due.add(s));
            for (Shove s : due) if (s.e.isAlive()) {
                s.e.setDeltaMovement(s.whole ? s.v : s.e.getDeltaMovement().add(s.v));
                s.e.hurtMarked = true;
            }
        }
        a.lifted.entrySet().removeIf(l -> {
            LivingEntity e = l.getKey();
            e.fallDistance = 0; // o tombo já foi cobrado pelo golpe
            if (n < l.getValue() && e.isAlive()) return false;
            weigh(e, 0);
            return true;
        });
    }

    // ------------------------------------------------------------------ apoio
    private static boolean heavy(ServerPlayer sp) { Sample.Style s = Sample.style(sp); return s != null && s.clip().startsWith("decima"); }
    private static void ease(Air a, int n, int ticks) { a.softUntil = Math.max(a.softUntil, n + ticks); }
    private static void move(ServerPlayer sp, Vec3 v) { sp.setDeltaMovement(v); sp.hurtMarked = true; sp.fallDistance = 0; }

    private static void weigh(LivingEntity e, double by) {
        var g = e.getAttribute(Attributes.GRAVITY);
        if (g == null) return;
        if (by == 0) g.removeModifier(LIGHT);
        else g.addOrUpdateTransientModifier(new AttributeModifier(LIGHT, by, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    private static boolean floor(ServerPlayer sp, Vec3 from, double most) { return Spells.wall(sp, from.add(0, 0.1, 0), from.add(0, -most, 0)).y > from.y - most + 0.01; }
    /** Altura dos pés até o chão, medida até {@code most}. */
    private static double height(ServerPlayer sp, double most) { return sp.getY() - Spells.wall(sp, sp.position().add(0, 0.1, 0), sp.position().add(0, -most, 0)).y; }
    /** Há altura para uma queda, e chão no fim dela? */
    private static boolean sinks(ServerPlayer sp) { return height(sp, LOW + 0.1) >= LOW && floor(sp, sp.position(), PIT); }

    private static void rest(ServerPlayer sp, Air a) {
        a.dive = a.fallAt = a.lowUntil = -1;
        a.up = false;
        if (a.soft) { a.soft = false; weigh(sp, 0); }
    }

    /** Arena deixada, morte, J desligado: ninguém fica com a gravidade trocada. */
    static void stop(ServerPlayer sp) {
        Juggle.leave(sp);
        Air a = all.remove(sp.getUUID());
        if (a == null) return;
        weigh(sp, 0);
        for (LivingEntity e : a.lifted.keySet()) weigh(e, 0);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { if (event.getEntity() instanceof ServerPlayer sp) stop(sp); }

    @SubscribeEvent
    public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) { all.clear(); Juggle.stopped(); }
}
