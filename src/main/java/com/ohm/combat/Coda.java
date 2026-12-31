package com.ohm.combat;

import com.ohm.compat.EpicFightServer;
import com.ohm.creature.Rank;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * 0.10.20 (orientação 039): o desfecho. Quando o último inimigo cai por um golpe que fecha, a arma termina o próprio movimento e o corpo relaxa.
 * É só um gesto: não fere, não protege e não prende. Atacar, andar, defender ou haver outro inimigo por perto o cancela, antes ou durante. A lente dele é de
 * {@code client/ShoulderCam}, que o reconhece pelo clipe.
 *
 * <p>Arma nova: o clipe {@code skill/<arma>_novo_desfecho}, uma linha em {@link #ARMS} e o som dela.</p>
 */
final class Coda {
    public static final String CLIP = "desfecho";
    private static final Map<String, String> ARMS = Map.ofEntries(Map.entry("decima_batida_colossal", "desfecho20_peso"), Map.entry("lua_cobre_colossal", "desfecho20_foice"), Map.entry("costela_acude_colossal", "desfecho21_folha"),
            Map.entry("horizonte_partido", "desfecho22_corte"), Map.entry("lanca_patrulha", "desfecho24_haste"), Map.entry("punhos_fundidor", "desfecho24_punho"),
            Map.entry("dentes_vau", "desfecho33_dente"), Map.entry("espada_viagem", "desfecho37_via"), Map.entry("fio_vigilia", "desfecho37_vela"),
            Map.entry("farol_submerso", "desfecho37_farol"), Map.entry("sabre_veu", "desfecho38_veu"));
    private static final double CLEAR = 10;

    private static final class Due {
        final int until;
        Vec3 last;
        Due(int until, Vec3 last) { this.until = until; this.last = last; }
    }
    private static final Map<ServerPlayer, Due> due = new WeakHashMap<>();

    private Coda() {}

    /** Este golpe derrubou alguém. Do ar, qualquer inimigo vale; no chão, só elite para cima e só o golpe que fecha a sequência. */
    static void felled(ServerPlayer sp, LivingEntity e, String step) {
        Sample.Style s = Sample.style(sp);
        if (s == null || !ARMS.containsKey(s.clip())) return;
        boolean air = switch (step) { case "final", "pouso", "mergulho" -> true; default -> false; };
        boolean closes = switch (step) { case "4", "5", "arremate", "carregado", "ruptura" -> true; default -> false; };
        if (air || closes && Rank.of(e).mass() > 0) due.put(sp, new Due(sp.server.getTickCount() + (air ? 70 : 40), sp.position()));
    }

    /** @param busy quem joga já pediu outra coisa */
    static void tick(ServerPlayer sp, boolean busy, int n) {
        Due d = due.get(sp);
        if (d == null) return;
        Vec3 at = sp.position(), went = at.subtract(d.last);
        d.last = at;
        if (busy || n > d.until) { due.remove(sp); return; }
        if (!sp.onGround() || Juggle.in(sp) || !EpicFightServer.ready(sp)) return; // o golpe que derrubou termina primeiro
        due.remove(sp);
        if (went.horizontalDistanceSqr() > 0.03 * 0.03 || Vigor.guarding(sp) || !sp.serverLevel().getEntitiesOfClass(Mob.class, sp.getBoundingBox().inflate(CLEAR),
                m -> m.isAlive() && (!m.isNoAi() || Juggle.held(m)) && Rank.of(m) != Rank.NONE && !(m instanceof com.ohm.yard.Boneco)).isEmpty()) return;
        String clip = Sample.style(sp).clip();
        if (ARMS.containsKey(clip) && EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + clip + Sample.MARK + CLIP)) Manifest.sound(sp, ARMS.get(clip), 0.8f, 1);
    }

    static void drop(ServerPlayer sp) { due.remove(sp); }
}
