package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.compat.EpicFightServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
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
 * 0.10.15 (orientação 034): a luta no ar do novo combate. Aqui ficam o salto livre (um golpe próprio, descer e continuar do
 * chão) e a resposta física de quem apanha. A sequência com alvo lançado é de {@link Juggle} (0.10.16). Quem escolhe quando golpear é
 * {@link Sample}. Os clipes de {@code tools/blender (gestos_marreta.py, gestos_foice.py e gestos_espada.py)} não movem o corpo: quem move são estes arquivos.
 *
 * <p>Sem voo: um salto comum dá um golpe e uma esquiva, e nunca toca os clipes da sequência (0.10.21). Nada atravessa parede, teto ou borda sem chão.
 * Quem pode ser lançado é o papel da criatura que diz ({@link com.ohm.creature.Rank}); chefe sente o golpe na postura.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Aerial {
    private static final int EVADE = 8;
    private static final double LOW = 1.2, PIT = 24;

    /** Empurrão marcado para depois do recuo comum do jogo, que de outro modo o apagaria. */
    private record Shove(LivingEntity e, int at, Vec3 v, boolean whole) {}

    private static final class Air {
        boolean up, air, evaded;
        int strikes, hits, preyUntil, lowUntil = -1, dive = -1, fallAt = -1, evadeAt = -100;
        double y, vy, from;
        LivingEntity prey;
        final Set<Integer> crushed = new HashSet<>();
        final List<Shove> shoves = new ArrayList<>();
    }

    private static final Map<UUID, Air> all = new HashMap<>();

    private Aerial() {}

    private static Air of(ServerPlayer sp) { return all.computeIfAbsent(sp.getUUID(), k -> new Air()); }
    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }
    private static Vec3 heading(ServerPlayer sp) { return Vec3.directionFromRotation(0, sp.getYRot()); }

    /** Esta arma tem os clipes do ar? A lista é a de {@link Juggle}. */
    static boolean has(Sample.Style s) { return Juggle.carries(s); }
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
        if (a.vy < -0.25 && falls && height(sp, 2.6) >= 2.5) return "mergulho"; // já caindo de alto: a queda vira golpe
        if (a.strikes > 0) return null;
        a.strikes++;
        return "ar"; // 0.10.21: sem alvo lançado, um golpe de salto; ar1 em diante são só da sequência
    }

    /** Ataque com os pés no chão: nunca leva ao alvo lançado (0.10.21, quem quer subir pula e ataca). "baixo" logo depois de aterrissar, null para a sequência comum. */
    static String ground(ServerPlayer sp) {
        if (!has(sp)) return null;
        if (Juggle.in(sp)) return ""; // encostou num beiral durante a sequência: ela continua mandando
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
            case "ar" -> Manifest.sound(sp, "ar8_arma_" + Juggle.voice(sp), 0.5f, 1.08f);
            case "mergulho" -> {
                a.dive = n;
                a.from = sp.getY();
                a.up = true;
                a.crushed.clear();
                move(sp, new Vec3(0, 0.12, 0));
                Manifest.sound(sp, "ar8_desce_" + Juggle.voice(sp), 0.9f, 1);
            }
            case "lanca" -> Manifest.sound(sp, "ar5_lanca", 0.9f, Juggle.pitch(sp));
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
        if (!dove || !sp.onGround()) return; // a água engole o golpe
        Sample.deal(sp, "pouso");
        float k = (float) Math.max(0.35, Math.min(1, fell / 6));
        Vec3 d = heading(sp), at = sp.position().add(d.scale(1.1));
        WeaponFx.send(sp.serverLevel(), at, WeaponFx.LAND, Arms.of(sp.getMainHandItem()), 0, at, d, k);
        Manifest.sound(sp, "ar5_pouso_" + Juggle.voice(sp), 0.8f + 0.4f * k, 1.1f - 0.2f * k);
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
        if (Juggle.in(sp)) Juggle.hit(sp, e, step);
        Vec3 d = heading(sp), r = Spells.right(d), blow;
        if (arm.startsWith("horizonte")) r = r.scale(-1); // saca do lado esquerdo: cada corte dela corre ao contrário dos das outras
        float hard = 0.6f;
        String s = step.startsWith("lanca") ? "lanca" : step.startsWith("mergulho") ? "mergulho" : step.startsWith("pouso") ? "pouso" : step;
        switch (s) {
            case "lanca" -> { blow = new Vec3(0, 1, 0).add(d.scale(0.4)); hard = 1; launch(sp, e, d); }
            case "ar" -> { blow = d.scale(0.7).add(0, -0.5, 0); hard = 0.75f; a.hits++; a.prey = e; a.preyUntil = n + 24; }
            case "ar1", "ar2", "ar3", "ar4", "ar5" -> {
                // cada golpe do ar empurra para um lado: de través, por baixo, de volta, por cima
                blow = switch (s) { case "ar1" -> r.scale(-0.8).add(0, 0.5, 0); case "ar2" -> d.scale(0.4).add(0, 1, 0); case "ar3" -> r.add(0, 0.2, 0); case "ar4" -> d.scale(0.6).add(0, -0.8, 0); default -> r.scale(-1).add(0, 0.3, 0); };
                hard = 0.8f;
            }
            case "final" -> { blow = new Vec3(0, -1, 0).add(d.scale(0.2)); hard = 1; }
            case "mergulho" -> {
                blow = new Vec3(0, -1, 0).add(d.scale(0.3));
                hard = 1;
                a.crushed.add(e.getId());
                if (kind == 0 && !e.onGround() && !Juggle.held(e)) a.shoves.add(new Shove(e, n + 1, new Vec3(d.x * 0.1, -1.1, d.z * 0.1), true));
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
        Vec3 own = arm.startsWith("lanca") ? pierced(s, d, r) : arm.startsWith("punhos") ? punched(s, d, r) : null;
        if (own != null) { // 0.10.24: o corpo cede para onde a ponta ou o punho foi, não de través como num corte
            blow = own;
            if (s.length() == 1 || s.equals("corrida") || s.equals("esquiva") || s.equals("arremate")) {
                a.shoves.removeIf(x -> x.e == e && x.at == n + 1);
                a.shoves.add(new Shove(e, n + 1, new Vec3(own.x, 0, own.z).scale((arm.startsWith("lanca") ? 0.20 : 0.12) * (1 - firm)), false));
            }
        }
        if (s.equals("4") || s.equals("5") || s.equals("arremate") || s.equals("carregado") || s.equals("ruptura") && Breach.closing(sp)) hard = 1;
        blow = blow.normalize();
        hard *= 0.88f + Math.min(0.30f, event.getNewDamage() / Math.max(1, e.getMaxHealth()) * 1.5f); // a mesma pancada pesa mais em quem perde mais vida com ela (0.10.20)
        WeaponFx.send(sp.serverLevel(), e.position(), WeaponFx.REACT, Arms.of(sp.getMainHandItem()), 0, e.getId(), blow, hard, kind, manner(arm, step), sp.getId());
        if (e.isDeadOrDying()) Coda.felled(sp, e, step);
    }

    /** Lança: todo golpe fura para a frente; muda a altura de onde a ponta vem. O quarto é a varrida da haste, que derruba de lado. Null: vale a direção comum. */
    private static Vec3 pierced(String s, Vec3 d, Vec3 r) {
        return switch (s) {
            case "1", "2", "3", "corrida", "esquiva", "aparo", "carregado", "ruptura", "ar1" -> d;
            case "4" -> r.scale(-0.8).add(d.scale(0.5));
            case "baixo" -> d.add(0, -0.25, 0);
            case "ar2" -> d.scale(0.5).add(0, 1, 0);
            case "ar3" -> d.scale(0.7).add(0, -0.8, 0);
            default -> null;
        };
    }

    /** Punhos: direto, cruzado, gancho e o golpe de baixo para cima movem a cabeça e o tronco para lados diferentes. */
    private static Vec3 punched(String s, Vec3 d, Vec3 r) {
        return switch (s) {
            case "1", "esquiva", "corrida", "carregado", "ruptura", "aparo", "ar1" -> d;
            case "2" -> d.scale(0.8).add(r.scale(-0.4));
            case "3" -> r.add(d.scale(0.3));
            case "4", "arremate" -> d.scale(0.8).add(0, -0.7, 0);
            case "baixo" -> d.scale(0.6).add(0, 0.6, 0);
            case "ar2" -> d.scale(0.5).add(r.scale(-0.5)).add(0, -0.3, 0);
            case "ar3" -> r.add(0, 0.1, 0);
            case "ar4" -> d.scale(0.2).add(0, 1, 0);
            default -> null;
        };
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

    private static void shove(Air a, int n) {
        if (!a.shoves.isEmpty()) {
            List<Shove> due = new ArrayList<>();
            a.shoves.removeIf(s -> n >= s.at && due.add(s));
            for (Shove s : due) if (s.e.isAlive()) {
                s.e.setDeltaMovement(s.whole ? s.v : s.e.getDeltaMovement().add(s.v));
                s.e.hurtMarked = true;
            }
        }
    }

    // ------------------------------------------------------------------ apoio
    private static void move(ServerPlayer sp, Vec3 v) { sp.setDeltaMovement(v); sp.hurtMarked = true; sp.fallDistance = 0; }

    private static boolean floor(ServerPlayer sp, Vec3 from, double most) { return Spells.wall(sp, from.add(0, 0.1, 0), from.add(0, -most, 0)).y > from.y - most + 0.01; }
    /** Altura dos pés até o chão, medida até {@code most}. */
    private static double height(ServerPlayer sp, double most) { return sp.getY() - Spells.wall(sp, sp.position().add(0, 0.1, 0), sp.position().add(0, -most, 0)).y; }
    /** Há altura para uma queda, e chão no fim dela? */
    private static boolean sinks(ServerPlayer sp) { return height(sp, LOW + 0.1) >= LOW && floor(sp, sp.position(), PIT); }

    private static void rest(ServerPlayer sp, Air a) {
        a.dive = a.fallAt = a.lowUntil = -1;
        a.up = false;
    }

    /** Arena deixada, morte, J desligado: ninguém fica com a gravidade trocada. */
    static void stop(ServerPlayer sp) {
        Juggle.leave(sp);
        Air a = all.remove(sp.getUUID());
        if (a == null) return;
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { if (event.getEntity() instanceof ServerPlayer sp) stop(sp); }

    @SubscribeEvent
    public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) { all.clear(); Juggle.stopped(); }
}
