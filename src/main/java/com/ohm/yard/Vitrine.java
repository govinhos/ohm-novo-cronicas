package com.ohm.yard;

import com.ohm.campaign.Journey;
import com.ohm.combat.Arms;
import com.ohm.combat.Codex;
import com.ohm.combat.Fresh;
import com.ohm.combat.Manifest;
import com.ohm.combat.Powers.Power;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * "Experimentar" do Codex (0.10.7) e o modo Tudo livre (0.10.8, orientação 030 §2). Os dois mexem no que a pessoa carrega, então os
 * dois guardam antes um ponto de retorno só, com as pilhas inteiras: bolsa e componentes, mão, vida, efeitos, recursos, poder, teclas,
 * matérias, vestígio, Ímpeto, recargas, maestrias e relatório. Passar de uma ficha a outra não troca esse ponto. Ele volta quando a
 * pessoa pede, quando desliga o modo ou quando sai; na queda da conexão vale a cópia da campanha ({@link Yard}).
 */
public final class Vitrine {
    private static final class Before {
        final CompoundTag body;
        final Manifest.Kept power;
        final long nodes;
        final int flags;
        final Yard.Spec spec;
        final Report report;
        final CompoundTag last;
        final boolean idle;
        /** O encontro já não é o de antes: o relatório em curso não serve mais. */
        boolean moved;

        Before(ServerPlayer sp, Yard.Session s) {
            body = Yard.snapshot(sp);
            power = Manifest.kept(sp);
            nodes = Lab.nodes(sp);
            flags = s.lab == null ? 0 : s.lab.flags;
            spec = s.spec;
            report = s.report;
            last = s.before;
            idle = s.idle;
        }
    }
    private static final Map<UUID, Before> before = new HashMap<>();

    private Vitrine() {}

    /** O ponto de retorno: o primeiro vale até alguém voltar a ele. Verdadeiro se nasceu agora. */
    private static boolean mark(ServerPlayer sp) {
        Yard.Session s = Yard.session(sp);
        if (s == null || before.containsKey(sp.getUUID())) return false;
        com.ohm.combat.Support.cancel(sp); // um apoio em curso está com a arma da reserva na mão
        before.put(sp.getUUID(), new Before(sp, s));
        return true;
    }

    // ------------------------------------------------------------------ Tudo livre
    /** Liga ou desliga. De fora da Arena, entra nela primeiro; o servidor confere quem pede. */
    public static void free(ServerPlayer sp) {
        if (Yard.guest(sp) || !Arena.creator(sp)) { Journey.say(sp, 1, "", "ohm.lab.so_criador"); return; }
        if (Lab.free(sp)) { back(sp); Journey.say(sp, 1, "", "ohm.livre.desligou"); return; }
        if (Lab.locked(sp)) { Journey.say(sp, 1, "", "ohm.lab.congelada"); return; }
        if (Lab.of(sp) == null) {
            if (Yard.in(sp)) Yard.leave(sp);
            String no = Lab.of(sp) == null ? Arena.open(sp) : null;
            if (no != null || Lab.of(sp) == null) { Journey.say(sp, 1, "", no == null ? "ohm.patio.luta" : no); return; }
        }
        mark(sp);
        Lab.all(sp);
        Fresh.techniques(sp);
        Manifest.loosen(sp);
        Yard.Session s = Yard.session(sp);
        s.report.altered |= Lab.altered(sp);
        Yard.show(sp);
        Journey.say(sp, 1, "", "ohm.livre.ligou");
    }

    // ------------------------------------------------------------------ demonstração
    /** {@code arg}: índice no Codex · arma (posição em {@link Arms#ALL} + 1) &lt;&lt; 12, ou 0 para a que melhor a mostra. */
    public static void show(ServerPlayer sp, int arg) {
        Codex.Entry e = Codex.at(arg & 0xFFF);
        if (e == null) return;
        if (Yard.guest(sp) || !Arena.creator(sp)) { Journey.say(sp, 1, "", "ohm.lab.so_criador"); return; }
        if (Lab.locked(sp)) { Journey.say(sp, 1, "", "ohm.lab.congelada"); return; }
        int a = (arg >> 12) - 1;
        Arms.Profile arm = e.arm() == null && a >= 0 && a < Arms.ALL.size() && Arms.PLAYABLE.contains(Arms.ALL.get(a)) ? Arms.ALL.get(a) : Codex.show(e);
        Yard.Session s = Yard.session(sp);
        boolean inside = s != null && s.spec.mode() == Yard.Mode.ARENA;
        if (!inside && s != null) Yard.leave(sp); // de um exercício para a Arena: a saída devolve o que era dele
        boolean fresh = inside && mark(sp);
        if (!stage(sp, e)) { if (fresh) back(sp); return; } // não entrou: nada pode ter mudado
        if (!inside) mark(sp);
        Before b = before.get(sp.getUUID());
        Yard.Session at = Yard.session(sp);
        if (b != null && at.report != b.report) b.moved = true;
        Arsenal.give(sp, arm);
        if (e.node() != null) Lab.demonstrate(sp, e.node());
        int slot = -1;
        if (e.power() != Power.NENHUMA) slot = Manifest.show(sp, e.power(), e.kind() == Codex.Kind.GRUPO ? Codex.opener(e.k()) : e.k(), e.kind() == Codex.Kind.GRUPO ? Codex.partner(e.k()) : 0);
        if (slot >= 0) at.report.altered |= Lab.RESERVE | Lab.COOL | (slot == com.ohm.progress.Elar.CROWN_SLOT ? Lab.SURGE : 0); // veio pronta de graça: não se compara
        Yard.show(sp);
        Journey.say(sp, 1, "", slot >= 0 ? "ohm.atlas.pronta." + (slot + 1) : "ohm.atlas.pronta." + e.kind().id());
    }

    /** Encontro certo para esta habilidade. O que já está de pé serve se for igual. */
    private static boolean stage(ServerPlayer sp, Codex.Entry e) {
        boolean foe = Codex.needsFoe(e);
        Arena.Terrain t = e.power() == Power.ORUN || e.secret() ? Arena.Terrain.MOINHO : Arena.Terrain.PATIO;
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

    /** A pessoa equipou por conta própria durante a demonstração: isso passa a ser a configuração dela. No Tudo livre nada fica. */
    public static void settle(ServerPlayer sp) { if (!Lab.free(sp)) before.remove(sp.getUUID()); }

    /** Volta ao que a pessoa usava. */
    public static void back(ServerPlayer sp) { back(sp, true); }

    /** @param stay falso quando a sala vai fechar em seguida: só o que atravessa as salas (teclas e poder) precisa voltar */
    static void back(ServerPlayer sp, boolean stay) {
        Before b = before.remove(sp.getUUID());
        Yard.Session s = Yard.session(sp);
        if (b == null || s == null) return;
        com.ohm.combat.Support.cancel(sp);
        Manifest.drop(sp);
        if (s.lab != null) s.lab.flags = b.flags;
        if (stay && b.moved) {
            if (s.spec.pack() != b.spec.pack()) Yard.start(sp, b.spec, null); // o encontro de antes recomeça do início
            if (b.idle) Yard.empty(sp);
            s = Yard.session(sp);
            if (s == null) return;
        }
        Lab.nodes(sp, b.nodes);
        if (stay) Yard.dress(sp, b.body, !b.moved);
        Manifest.back(sp, b.power);
        s.before = b.last;
        if (!b.moved && s.report != b.report) s.report = b.report;
        Yard.show(sp);
    }

    static void gone(ServerPlayer sp) { before.remove(sp.getUUID()); }
}
