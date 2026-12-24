package com.ohm.yard;

import com.ohm.campaign.Journey;
import com.ohm.combat.Arms;
import com.ohm.combat.Codex;
import com.ohm.combat.Manifest;
import com.ohm.combat.Powers.Power;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * "Experimentar" do Codex (0.10.7): deixa a habilidade pronta na mão, com alvo e terreno que a mostram. A sala só é montada de novo
 * quando o encontro muda, então passar de uma habilidade à próxima é imediato. O que o jogador usava antes volta quando ele pede, quando
 * equipa de propósito outra coisa por cima ou quando sai.
 */
public final class Vitrine {
    private record Before(Manifest.Kept power, long nodes, Arms.Profile arm) {}
    private static final Map<UUID, Before> before = new HashMap<>();

    private Vitrine() {}

    /** {@code arg}: índice no Codex · arma (posição em {@link Arms#ALL} + 1) &lt;&lt; 12, ou 0 para a que melhor a mostra. */
    public static void show(ServerPlayer sp, int arg) {
        Codex.Entry e = Codex.at(arg & 0xFFF);
        if (e == null) return;
        if (!Arena.creator(sp)) { Journey.say(sp, 1, "", "ohm.lab.so_criador"); return; }
        if (Lab.locked(sp)) { Journey.say(sp, 1, "", "ohm.lab.congelada"); return; }
        int a = (arg >> 12) - 1;
        Arms.Profile arm = e.arm() == null && a >= 0 && a < Arms.ALL.size() && Arms.PLAYABLE.contains(Arms.ALL.get(a)) ? Arms.ALL.get(a) : Codex.show(e);
        Yard.Session s = Yard.session(sp);
        boolean inside = s != null && s.spec.mode() == Yard.Mode.ARENA;
        if (!inside && s != null) Yard.leave(sp); // de um exercício para a Arena: a saída devolve o que era dele
        if (inside) before.computeIfAbsent(sp.getUUID(), x -> keep(sp));
        if (!stage(sp, e)) return;
        if (!inside) before.put(sp.getUUID(), keep(sp));
        Arsenal.give(sp, arm);
        if (e.node() != null) Lab.demonstrate(sp, e.node());
        int slot = -1;
        if (e.power() != Power.NENHUMA) slot = Manifest.show(sp, e.power(), e.kind() == Codex.Kind.GRUPO ? Codex.opener(e.k()) : e.k(), e.kind() == Codex.Kind.GRUPO ? Codex.partner(e.k()) : 0);
        Yard.Session at = Yard.session(sp);
        if (at != null && slot >= 0) at.report.altered |= Lab.RESERVE | Lab.COOL | (slot == com.ohm.progress.Elar.CROWN_SLOT ? Lab.SURGE : 0); // veio pronta de graça: não se compara
        Yard.show(sp);
        Journey.say(sp, 1, "", slot >= 0 ? "ohm.atlas.pronta." + (slot + 1) : "ohm.atlas.pronta." + e.kind().id());
    }

    private static Before keep(ServerPlayer sp) { return new Before(Manifest.kept(sp), Lab.nodes(sp), Arms.of(sp.getMainHandItem())); }

    /** Encontro certo para esta habilidade. O que já está de pé serve se for igual. */
    private static boolean stage(ServerPlayer sp, Codex.Entry e) {
        boolean foe = Codex.needsFoe(e);
        Arena.Terrain t = e.power() == Power.ORUN || e.secret() ? Arena.Terrain.FONTES : Arena.Terrain.PATIO;
        Arena.Setup want = new Arena.Setup(foe ? Arena.Creature.JAVALI : Arena.Creature.ALVO, foe ? 1 : 3, t, 0, false, false, 0);
        Yard.Session s = Yard.session(sp);
        int blow = foe ? 1 : 0; // o Javali repete a cabeçada, comum e aceita na guarda
        if (s != null && s.spec.mode() == Yard.Mode.ARENA && !s.over && !s.idle && s.setup().pack() == want.pack() && s.spec.repeat() == blow && (s.clock < 0 || s.foes.stream().anyMatch(net.minecraft.world.entity.LivingEntity::isAlive))) return true;
        String no = Arena.request(sp, new Yard.Spec(Yard.Mode.ARENA, 0, foe ? 0 : 1, blow, false, false, want.pack()), false);
        if (no == null && Yard.in(sp)) return true;
        Journey.say(sp, 1, "", no == null ? "ohm.patio.luta" : no);
        return false;
    }

    public static boolean showing(ServerPlayer sp) { return before.containsKey(sp.getUUID()); }

    /** A pessoa equipou por conta própria durante a demonstração: isso passa a ser a configuração dela. */
    public static void settle(ServerPlayer sp) { before.remove(sp.getUUID()); }

    /** Volta ao que a pessoa usava. */
    public static void back(ServerPlayer sp) {
        Before b = before.remove(sp.getUUID());
        if (b == null) return;
        Lab.nodes(sp, b.nodes);
        if (b.arm != null) Arsenal.give(sp, b.arm);
        Manifest.back(sp, b.power);
        Yard.show(sp);
    }

    static void gone(ServerPlayer sp) { before.remove(sp.getUUID()); }
}
