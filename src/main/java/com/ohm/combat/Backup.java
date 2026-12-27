package com.ohm.combat;

import com.ohm.net.Payloads;
import com.ohm.progress.Family;
import com.ohm.registry.OhmSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;


import java.util.List;
import java.util.Map;


/**
 * 0.10.41 (orientação 060): o que o F faz. A arma da reserva dá a família do golpe e a defesa que abriu a janela decide o
 * comportamento: o aparo pressiona quem bateu, a esquiva cobre ou aproveita a saída. {@link Support} abre, cobra, traz a arma e a
 * devolve; daqui saem o gesto, o tempo, o alcance, o passo e o efeito. Dano e postura continuam nos números de {@link Arms.Aid}:
 * a tabela só os multiplica, e arma nova de família conhecida já nasce com os dois golpes.
 */
public final class Backup {
    public enum Way { PARRY, DODGE;
        /** Como o texto e o aviso ao cliente chamam esta defesa. */
        public String id() { return this == PARRY ? "aparo" : "esquiva"; }
        public static Way of(Strikes.Result r) { return r == Strikes.Result.PERFECT_DODGE ? DODGE : PARRY; }
    }

    /**
     * @param reach   blocos somados ao alcance do apoio da arma
     * @param cone    cosseno do meio-ângulo; −1 é a volta inteira
     * @param damage  parte do dano do apoio da arma
     * @param posture parte da postura do apoio da arma
     * @param push    empurrão; negativo não existe: quem puxa é o efeito
     * @param step    passo do corpo, em blocos: positivo entra, negativo recua
     * @param turn    ângulo do passo, em graus, para o lado com mais espaço
     * @param one     só a criatura desta abertura (ou a mais próxima da mira)
     */
    record Move(double reach, double cone, float damage, float posture, double push, double step, double turn, boolean one) {}

    private static final Map<Family, Move[]> MOVES = Map.of(
            Family.ESPADA, pair(new Move(0.6, 0.85, 1f, 1.5f, 0.2, 0, 0, true), new Move(0.2, 0.1, 1.1f, 0.8f, 0, 2.4, 28, false)),
            Family.LANCA, pair(new Move(0.4, 0.88, 1f, 1.2f, 0, 0, 0, true), new Move(0.2, -0.1, 0.7f, 0.8f, 1.4, -1.2, 0, false)),
            Family.ADAGA, pair(new Move(0.2, 0.35, 0.7f, 0.9f, 0, 0, 0, true), new Move(0.4, 0.0, 1f, 0.9f, 0, 2.4, 55, true)),
            Family.MARTELO, pair(new Move(0.2, 0.5, 1f, 1.6f, 0.2, 0, 0, true), new Move(0.8, -1, 0.7f, 0.6f, 1.3, -2, 0, false)),
            Family.CURVA, pair(new Move(0.2, 0.45, 0.8f, 0.9f, 0, 0, 0, true), new Move(0.2, -0.2, 1.1f, 0.8f, 0, 3, 18, false)),
            Family.MONTANTE, pair(new Move(0.3, 0.6, 1.1f, 1.5f, 0.3, 0, 0, true), new Move(0.6, -0.2, 0.9f, 0.8f, 1.2, -0.8, 0, false)),
            Family.FOICE, pair(new Move(0.6, 0.5, 1f, 1.2f, 0, 0, 0, true), new Move(0.2, -1, 0.8f, 0.8f, 0, 2.2, 80, false)),
            Family.MANOPLA, pair(new Move(0.2, 0.5, 1.1f, 1.4f, 0.2, 0, 0, true), new Move(0.4, 0.3, 1.2f, 0.9f, 0.5, 2.6, 0, false)));

    /** Tick do contato de cada gesto, contado do F: 1 de arma na mão, a ligação e dois quintos da janela do clipe (trilhas.json). */
    private static final Map<String, int[]> HIT = Map.ofEntries(
            Map.entry("costela_acude_colossal", new int[] {6, 6}), Map.entry("decima_batida_colossal", new int[] {7, 7}), Map.entry("dentes_vau", new int[] {4, 5}),
            Map.entry("espada_viagem", new int[] {5, 5}), Map.entry("farol_submerso", new int[] {5, 6}), Map.entry("fio_vigilia", new int[] {6, 5}),
            Map.entry("horizonte_partido", new int[] {5, 5}), Map.entry("lanca_patrulha", new int[] {5, 6}), Map.entry("lua_cobre_colossal", new int[] {6, 6}),
            Map.entry("punhos_fundidor", new int[] {8, 5}), Map.entry("sabre_veu", new int[] {6, 5}));

    /** Segundo tempo da Adaga e da Curva, em ticks depois do primeiro contato. */
    private static final int TWIN = 3, LATE = 8;
    private static final int SEAL_AFTER = 14, TRAP_LIFE = 100;
    private static final double TRAP = 1.9, WAVE = 4.2;

    private Backup() {}

    private static Move[] pair(Move parry, Move dodge) { return new Move[] {parry, dodge}; }

    /** Movimento físico desta arma nesta defesa, ou null: magia e arco têm caminho próprio. */
    static Move move(Arms.Profile arm, Way way) { Move[] m = MOVES.get(arm.family()); return m == null ? null : m[way.ordinal()]; }

    /** Chave do nome curto (HUD, lição e guia). */
    public static String key(Arms.Profile arm, Way way) { return "ohm.apoio." + arm.family().id + "." + way.id(); }

    /** De quem é o gesto: da própria arma ou, na de treino, da arma de origem da família. */
    private static String clip(Arms.Profile arm) {
        if (HIT.containsKey(arm.id())) return arm.id();
        return switch (arm.family()) {
            case ESPADA -> "espada_viagem"; case LANCA -> "lanca_patrulha"; case ADAGA -> "dentes_vau"; case MARTELO -> "decima_batida_colossal"; case CURVA -> "horizonte_partido";
            case MONTANTE -> "costela_acude_colossal"; case FOICE -> "lua_cobre_colossal"; case MANOPLA -> "punhos_fundidor"; default -> null;
        };
    }

    static int hit(Arms.Profile arm, Way way) {
        String c = clip(arm);
        return c != null ? HIT.get(c)[way.ordinal()] : Bow.wields(arm) && way == Way.DODGE ? 5 : arm.aid().hit();
    }

    /** O gesto preferido; os de antes ficam de reserva, para o corpo nunca deixar de se mexer. */
    static String[] clips(Arms.Profile arm, Way way) {
        String c = clip(arm), own = c != null ? "ohm:biped/combat/" + c + "_novo_" + way.id() : way == Way.PARRY ? null : switch (arm.family()) {
            case ARCO -> "ohm:biped/skill/arco_mata_novo_leque"; case CAJADO -> "ohm:biped/skill/cajado_vidro_novo_esquiva"; case GRIMORIO -> "ohm:biped/skill/grimorio_margens_novo_esquiva";
            case FOCO -> "ohm:biped/skill/foco_lanterna_novo_esquiva"; default -> null; };
        List<String> old = arm.aid().animations();
        return own == null ? old.toArray(String[]::new) : java.util.stream.Stream.concat(java.util.stream.Stream.of(own), old.stream()).toArray(String[]::new);
    }

    private static Vec3 flat(Vec3 v) { return new Vec3(v.x, 0, v.z); }
    private static Vec3 heading(ServerPlayer sp, LivingEntity own) {
        Vec3 to = own == null ? Vec3.ZERO : flat(own.position().subtract(sp.position()));
        return to.lengthSqr() < 0.04 ? Vec3.directionFromRotation(0, sp.getYRot()) : to.normalize();
    }

    /**
     * O corpo sai junto com a tecla. No aparo a entrada é a de sempre, até a arma alcançar quem bateu; na esquiva cada família tem o
     * seu passo. O servidor confere parede e beirada e o cliente só anda.
     */
    static void step(ServerPlayer sp, Arms.Profile arm, Way way, LivingEntity own) {
        Move m = move(arm, way);
        if (way == Way.PARRY) { Clash.lunge(sp, arm, own); return; }
        double step = m != null ? m.step : Bow.wields(arm) ? 0 : -1.8, turn = m == null ? 0 : m.turn; // o arco já salta para trás no contato
        if (step == 0 || !sp.onGround()) return;
        Vec3 f = heading(sp, own).scale(Math.signum(step));
        double far = Math.abs(step);
        if (step > 0 && turn == 0 && own != null) far = Math.min(far, flat(own.position().subtract(sp.position())).length() - own.getBbWidth() / 2 - 0.9);
        if (far < 0.3) return;
        Vec3 a = f.yRot((float) Math.toRadians(turn)), b = f.yRot((float) Math.toRadians(-turn));
        double ra = Clash.clear(sp, a, far), rb = turn == 0 ? ra : Clash.clear(sp, b, far);
        if (Math.abs(ra - rb) < 0.01 && turn != 0 && sp.getRandom().nextBoolean()) ra = -1;
        Vec3 go = ra >= rb ? a : b;
        far = Math.max(ra, rb);
        if (far > 0.1) PacketDistributor.sendToPlayer(sp, new Payloads.Cine("entra:" + (float) (go.x * far) + ":" + (float) (go.z * far)));
    }

    /** Depois do contato das armas físicas. {@code hit}: quem levou o golpe, com a criatura desta abertura primeiro, se levou. */
    static void after(ServerPlayer sp, Arms.Profile arm, Way way, List<LivingEntity> hit) {
        ServerLevel lvl = sp.serverLevel();
        Vec3 look = Vec3.directionFromRotation(0, sp.getYRot());
        boolean parry = way == Way.PARRY;
        LivingEntity first = hit.isEmpty() ? null : hit.get(0);
        switch (arm.family()) {
            case MARTELO -> {
                Vec3 at = parry && first != null ? first.position() : sp.position();
                WeaponFx.send(lvl, at, WeaponFx.SLAM, arm, 0, at.add(0, 0.05, 0), parry ? 1.4 : 1.8, parry ? 1.8 : WAVE, 3, sp.getId());
            }
            case MONTANTE -> { if (parry && first != null) WeaponFx.send(lvl, first.position(), WeaponFx.SLAM, arm, 0, first.position().add(0, 0.05, 0), 1.2, 1.4, 2, sp.getId()); }
            case FOICE -> {
                if (!parry) { WeaponFx.send(lvl, sp.position(), WeaponFx.RING, arm, 0, sp.getId(), look, arm.aid().reach(), 0); break; }
                for (LivingEntity e : hit) {
                    if (Spells.heavy(e)) continue;
                    Vec3 to = flat(sp.position().subtract(e.position()));
                    double pull = Math.min(1.15, Math.max(0, to.length() - 1.7) * 0.36);
                    if (pull < 0.05) continue;
                    Vec3 v = to.normalize().scale(pull);
                    e.setDeltaMovement(v.x, e.onGround() ? 0.12 : e.getDeltaMovement().y, v.z);
                    e.hurtMarked = true;
                }
            }
            case LANCA -> { if (parry) for (LivingEntity e : hit) if (!Spells.heavy(e)) { if (e instanceof Poised p) p.interrupt(); Spells.bind(e, 1, 30); } }
            case ADAGA -> { if (first != null) { if (parry) again(sp, arm, first, TWIN, arm.aid().damage() * 0.7f, arm.aid().posture() * 0.7f); else if (behind(sp, first)) Spells.wound(sp, first, arm.aid().damage() * 0.6f, arm.aid().posture() * 0.5f, Vec3.ZERO, 0); } }
            case CURVA -> { if (parry && first != null) again(sp, arm, first, LATE, arm.aid().damage() * 0.8f, arm.aid().posture() * 0.9f); }
            default -> { }
        }
    }

    /** Fora do meio círculo que a criatura está olhando. */
    private static boolean behind(ServerPlayer sp, LivingEntity e) {
        Vec3 to = flat(sp.position().subtract(e.position()));
        return to.lengthSqr() > 1e-4 && to.normalize().dot(Vec3.directionFromRotation(0, e.yBodyRot)) < 0.25;
    }

    /** O segundo corte: sai sozinho, no mesmo corpo, se ele ainda está ao alcance de um passo. */
    private static void again(ServerPlayer sp, Arms.Profile arm, LivingEntity e, int late, float damage, float posture) {
        Spells.add(new Spells.Mark(sp, late + 1) {
            @Override boolean tick(ServerPlayer own, int age) {
                if (age < late) return true;
                if (!e.isAlive() || e.level() != level || e.distanceTo(own) > arm.aid().reach() + e.getBbWidth() / 2 + 2.5) return false;
                Vec3 at = e.getBoundingBox().getCenter(), d = heading(own, e);
                WeaponFx.send(level, at, WeaponFx.CROSS, arm, 0, at, d);
                level.playSound(null, e.blockPosition(), OhmSounds.impact(arm.preset()), SoundSource.PLAYERS, 0.9f, 1.15f);
                Spells.wound(own, e, damage, posture, d, 0);
                return false;
            }
        });
    }

    // ------------------------------------------------------------------ catalisadores
    /** Quem recebe um feitiço de apoio: a criatura desta abertura ou, sem ela, a primeira na linha da mira. */
    private static LivingEntity aimed(ServerPlayer sp, LivingEntity own, double reach) {
        if (own != null && own.distanceTo(sp) <= reach + own.getBbWidth() / 2) return own;
        Vec3 eye = sp.getEyePosition();
        List<LivingEntity> l = Spells.along(sp, eye, Spells.wall(sp, eye, eye.add(Spells.dir(sp).scale(reach))), 0.6);
        return l.isEmpty() ? null : l.get(0);
    }

    /** Falso: não há em quem; {@link Spells} faz o apoio de sempre. */
    static boolean cast(ServerPlayer sp, Arms.Profile arm, Way way, LivingEntity own) {
        return switch (arm.family()) {
            case CAJADO -> way == Way.PARRY ? rupture(sp, arm, aimed(sp, own, 9)) : trap(sp, arm);
            case GRIMORIO -> way == Way.PARRY && bindSeal(sp, arm, aimed(sp, own, 9)); // na esquiva: a linha escrita diante dos pés
            case FOCO -> way == Way.PARRY && toll(sp, arm); // na esquiva: a proteção curta
            default -> false;
        };
    }

    /** Selo de ruptura: o vidro se prende em quem bateu e estala pouco depois. */
    private static boolean rupture(ServerPlayer sp, Arms.Profile arm, LivingEntity e) {
        if (e == null) return false;
        ServerLevel lvl = sp.serverLevel();
        Vec3 d = heading(sp, e);
        SpellFx.send(lvl, e.position(), SpellFx.SPARK, SpellFx.next(), Spells.tip(sp, d), e.getBoundingBox().getCenter(), 1);
        lvl.playSound(null, sp.blockPosition(), OhmSounds.spell("faisca"), SoundSource.PLAYERS, 1f, 0.9f);
        Spells.add(new Spells.Mark(sp, SEAL_AFTER + 1) {
            @Override boolean tick(ServerPlayer own, int age) {
                if (!e.isAlive() || e.level() != level) return false;
                Vec3 at = e.getBoundingBox().getCenter();
                if (age < SEAL_AFTER) {
                    if (age % 5 == 1) { Spells.glass(level, e, at, 0.5 + age * 0.03); level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8f, 1 + age * 0.05f); }
                    return true;
                }
                for (int i = 0; i < 3; i++) Spells.glass(level, e, at.add(Spells.right(d).scale((i - 1) * 0.5)), 1.5);
                level.playSound(null, at.x, at.y, at.z, OhmSounds.spell("prisma_contato"), SoundSource.PLAYERS, 1.3f, 0.85f);
                Spells.wound(own, e, arm.aid().damage() * 1.5f, arm.aid().posture() * 2.2f, d, 0.2);
                if (!Spells.heavy(e) && e instanceof Poised p) p.interrupt();
                com.ohm.progress.Arts.supported(own, arm.family(), e);
                return false;
            }
        });
        return true;
    }

    /** Armadilha: o círculo fica onde a pessoa estava antes do passo e prende o primeiro que entrar. */
    private static boolean trap(ServerPlayer sp, Arms.Profile arm) {
        Vec3 at = sp.position().add(heading(sp, null).scale(0.8)).add(0, 0.08, 0);
        int id = WeaponFx.send(sp.serverLevel(), at, WeaponFx.CIRCLE, arm, 0, at, TRAP, TRAP_LIFE);
        sp.serverLevel().playSound(null, sp.blockPosition(), OhmSounds.spell("faisca"), SoundSource.PLAYERS, 1f, 0.7f);
        Spells.clear(sp, "armadilha");
        Spells.add(new Spells.Mark(sp, TRAP_LIFE) {
            @Override String kind() { return "armadilha"; }
            @Override void gone() { WeaponFx.end(level, at, id); }
            @Override boolean tick(ServerPlayer own, int age) {
                if (age < 4) return true;
                List<LivingEntity> in = Spells.inside(own, at, TRAP);
                if (in.isEmpty()) return true;
                for (LivingEntity e : in) {
                    Spells.glass(level, e, e.position().add(0, 0.5, 0), 1.4);
                    Spells.wound(own, e, arm.aid().damage() * 1.2f, arm.aid().posture() * 1.6f, Vec3.ZERO, 0);
                    if (!Spells.heavy(e)) { if (e instanceof Poised p) p.interrupt(); Spells.bind(e, 1, 30); }
                }
                com.ohm.progress.Arts.supported(own, arm.family(), in.get(0));
                level.playSound(null, at.x, at.y, at.z, OhmSounds.spell("prisma_contato"), SoundSource.PLAYERS, 1.2f, 1.1f);
                return false;
            }
        });
        return true;
    }

    /** Selo na página: as folhas se fecham sobre quem bateu. */
    private static boolean bindSeal(ServerPlayer sp, Arms.Profile arm, LivingEntity e) {
        if (e == null) return false;
        Vec3 d = heading(sp, e), at = e.position().add(0, 0.06, 0);
        SpellFx.send(sp.serverLevel(), at, SpellFx.FOLD, SpellFx.next(), at, 0.8 + e.getBbWidth() / 2, d.x, d.z, Spells.SEAL_SHUT);
        sp.serverLevel().playSound(null, e.blockPosition(), OhmSounds.spell("selo_fecha"), SoundSource.PLAYERS, 1.1f, 1.1f);
        Spells.add(new Spells.Mark(sp, Spells.SEAL_SHUT + 1) {
            @Override boolean tick(ServerPlayer own, int age) {
                if (age < Spells.SEAL_SHUT) return true;
                if (!e.isAlive() || e.level() != level) return false;
                boolean big = Spells.heavy(e);
                SpellFx.send(level, e.position(), SpellFx.CUT, SpellFx.next(), e.getBoundingBox().getCenter(), Math.min(1.8, 0.9 + 0.3 * e.getBbWidth()));
                Spells.wound(own, e, 3.5f, big ? 18 : 10, Vec3.ZERO, 0);
                if (!big) { if (e instanceof Poised p) p.interrupt(); Spells.bind(e, 1, 26); }
                com.ohm.progress.Arts.supported(own, arm.family(), e);
                return false;
            }
        });
        return true;
    }

    /** Badalada: um pulso em volta que tira o equilíbrio de quem está perto e devolve um pouco de vigor aos aliados. */
    private static boolean toll(ServerPlayer sp, Arms.Profile arm) {
        ServerLevel lvl = sp.serverLevel();
        Vec3 at = sp.position().add(0, 0.06, 0);
        WeaponFx.send(lvl, at, WeaponFx.ECHO, arm, 0, at, 4.5);
        lvl.playSound(null, sp.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.3f, 0.85f);
        for (LivingEntity e : Spells.near(sp, at, 4.5)) {
            Spells.wound(sp, e, 1.5f, 14, e.position().subtract(at), 0.4);
            if (!Spells.heavy(e)) Spells.bind(e, 0.5, 30);
            com.ohm.progress.Arts.supported(sp, arm.family(), e);
        }
        for (var p : lvl.players()) if (p.isAlive() && p.distanceToSqr(at) < 8 * 8) Vigor.restore(p, 8);
        return true;
    }
}
