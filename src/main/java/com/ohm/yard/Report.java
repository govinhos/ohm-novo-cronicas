package com.ohm.yard;

import com.ohm.combat.Strikes;
import com.ohm.combat.Vigor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/**
 * Relatório do pátio (0.9.0): soma só o que o combate da campanha já decidiu. Quem resolve golpe, vigor e poção avisa
 * aqui; fora do pátio cada chamada sai na primeira linha. Nada é estimado: o que não foi medido não aparece.
 */
public final class Report {
    float dealt, taken, vigor, posture;
    int energy;
    int casts, refusals, winded;
    /** Tudo o que esteve fora do normal nesta tentativa (bits de {@link Lab}). */
    int altered;
    int swings, hits, doses, parried, held, perfect, dodged, blocked, broken, struck, attacks, breaks, firstBreak = -1;
    /** Soma e quantidade de aparos medidos: ticks entre o toque da guarda e o contato. */
    int leadSum, leadCount, earlySum, earlyCount;

    private static Report of(ServerPlayer sp) {
        Yard.Session s = Yard.session(sp);
        return s == null || !s.running() ? null : s.report;
    }

    public static void vigor(ServerPlayer sp, float v) { Report r = of(sp); if (r != null) r.vigor += v; }
    public static void energy(ServerPlayer sp, int n) { Report r = of(sp); if (r != null) r.energy += n; }
    public static void swing(ServerPlayer sp) { Report r = of(sp); if (r != null) r.swings++; }
    /** Lançamento pago, recusa por falta de recurso e ticks sem vigor para uma esquiva: o que se compara entre os modelos A e B. */
    public static void cast(ServerPlayer sp) { Report r = of(sp); if (r != null) r.casts++; }
    public static void refused(ServerPlayer sp) { Report r = of(sp); if (r != null) r.refusals++; }
    static void winded(ServerPlayer sp, int ticks) { Report r = of(sp); if (r != null) r.winded += ticks; }
    public static void drank(ServerPlayer sp) { Report r = of(sp); if (r != null) r.doses++; }

    /** Resultado de um contato, já decidido por Strikes. */
    public static void defended(ServerPlayer sp, Strikes.Result res) {
        Report r = of(sp);
        if (r == null) return;
        int press = Vigor.sinceGuardPress(sp);
        Yard.Session s = Yard.session(sp);
        if (res == Strikes.Result.PARRIED || res == Strikes.Result.PERFECT_DODGE) s.dodged = res == Strikes.Result.PERFECT_DODGE;
        // Só o toque de guarda é medido em ticks; os outros contatos ficam sem tempo, em vez de um palpite.
        boolean timed = (res == Strikes.Result.PARRIED || res == Strikes.Result.HELD) && press >= 0 && press < 60;
        s.contacts.addFirst(res.name().toLowerCase(java.util.Locale.ROOT) + (timed ? ":" + press : ""));
        while (s.contacts.size() > 5) s.contacts.removeLast();
        switch (res) {
            case PARRIED -> { r.parried++; if (press >= 0 && press < 40) { r.leadSum += press; r.leadCount++; } }
            case HELD -> { r.held++; if (press >= 0 && press < 60) { r.earlySum += press; r.earlyCount++; } }
            case PERFECT_DODGE -> r.perfect++;
            case DODGED -> r.dodged++;
            case BLOCKED -> r.blocked++;
            case BROKEN -> r.broken++;
            default -> r.struck++;
        }
    }

    CompoundTag tag(Yard.Mode mode, int ticks, boolean won) {
        CompoundTag t = new CompoundTag();
        t.putInt("modo", mode.ordinal());
        t.putInt("tempo", ticks);
        t.putBoolean("venceu", won);
        t.putFloat("dano", dealt);
        t.putFloat("recebido", taken);
        t.putFloat("vigor", vigor);
        t.putFloat("postura", posture);
        t.putInt("energia", energy);
        t.putInt("lancados", casts);
        t.putInt("recusas", refusals);
        t.putInt("sem_esquiva", winded);
        t.putInt("golpes", swings);
        t.putInt("acertos", hits);
        t.putInt("doses", doses);
        t.putInt("aparos", parried);
        t.putInt("aparos_tentados", parried + held);
        t.putInt("perfeitas", perfect);
        t.putInt("esquivas", perfect + dodged);
        t.putInt("guardas", blocked);
        t.putInt("quebradas", broken);
        t.putInt("atingido", struck + held);
        t.putInt("ataques", attacks);
        t.putInt("posturas", breaks);
        t.putInt("primeira_quebra", firstBreak);
        if (leadCount > 0) t.putFloat("folga", leadSum / (float) leadCount);
        if (earlyCount > 0) t.putFloat("cedo", earlySum / (float) earlyCount);
        return t;
    }
}
