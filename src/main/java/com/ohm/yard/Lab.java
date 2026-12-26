package com.ohm.yard;

import com.ohm.campaign.Journey;
import com.ohm.combat.Energy;
import com.ohm.combat.Vigor;
import com.ohm.progress.Mastery;
import com.ohm.progress.Node;
import com.ohm.progress.Progress;
import com.ohm.registry.OhmAttachments;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/**
 * Bancada de treino da Arena (0.10.5, orientação 027). Uma cópia da árvore inteira, por jogador e só em memória, com pontos à
 * vontade; e três controles que não dependem um do outro: pontos, recursos e recargas. {@link Progress#of} devolve esta cópia
 * enquanto a Arena dura, então o combate lê os nós de treino com as mesmas contas da campanha. Nada daqui vai para o save: a
 * cópia vive na {@link Yard.Session} e some com ela.
 */
public final class Lab {
    /** Interruptores (bits do pedido e do que a tela mostra). */
    public static final int MANA = 1, VIGOR = 2, RESERVE = 4, COOL = 8, MODEL_B = 16, SIM = 32, SURGE = 64;
    /** Tudo livre (0.10.8): nenhum custo, recarga ou condição de recurso. O alcance, a parede, o gesto e o golpe inimigo continuam. */
    public static final int FREE = 256;
    /** Amostra da reforma do combate (0.10.11), ao lado da versão atual. Não é vantagem: não entra no relatório nem some no Tudo livre. */
    public static final int SAMPLE = 512;
    private static final int ALL = MANA | VIGOR | RESERVE | COOL | SURGE;
    /** Só no relatório: o parceiro de treino respondeu nesta tentativa. */
    static final int ECHO = 128;
    /** Pedidos da tela: interruptor = bit; os demais somam a uma destas bases. */
    public static final int CLEAR = 100, CLEAR_ALL = 150, CAMPAIGN = 151, SAVE = 160, USE = 170;

    final Mastery build;
    int flags = SAMPLE;
    private boolean told;
    /** Tick do servidor em que a configuração mudou por último (−1: nada a reiniciar). */
    int dirty = -1;

    Lab(ServerPlayer sp) {
        build = new Mastery(new CompoundTag());
        CompoundTag t = build.tag();
        t.merge(sp.getData(OhmAttachments.MASTERY).copy());
        t.remove("conjuntos"); // A e B da bancada são outros
        t.putBoolean(Mastery.FREE, true);
    }

    /** A bancada deste jogador, se ela vale agora: Arena do criador, nunca numa lição, prova ou caminho em teste. */
    public static Lab of(ServerPlayer sp) {
        Yard.Session s = Yard.session(sp);
        return s == null || s.lab == null || s.spec.mode() != Yard.Mode.ARENA ? null : s.lab;
    }

    public static Mastery mastery(ServerPlayer sp) { Lab l = of(sp); return l == null ? null : l.build; }

    private static boolean on(ServerPlayer sp, int bit) { Lab l = of(sp); return l != null && (l.flags & SIM) == 0 && (l.flags & (bit | FREE)) != 0; }
    /** A pergunta única de quem cobra alguma coisa: antes de conferir o saldo e antes de debitar. */
    public static boolean free(ServerPlayer sp) { return on(sp, FREE); }
    public static boolean sample(ServerPlayer sp) { Lab l = of(sp); return l != null && (l.flags & SAMPLE) != 0; }
    /** O que a tela recebe: no Tudo livre todos os interruptores aparecem ligados. */
    int shown() { return (flags & FREE) != 0 ? flags | ALL : flags; }
    /** Liga o Tudo livre, com toda maestria que cabe junta (de dois ramos rivais fica o que já estava). */
    static void all(ServerPlayer sp) {
        Lab l = of(sp);
        if (l == null) return;
        l.flags = l.flags & ~SIM | FREE;
        for (Node n : Node.values()) if (!n.free() && !l.build.has(n) && (n.rival() == null || !l.build.has(n.rival()))) l.build.put(l.build.with(n));
        Progress.sync(sp);
    }
    public static boolean mana(ServerPlayer sp) { return on(sp, MANA); }
    public static boolean vigor(ServerPlayer sp) { return on(sp, VIGOR); }
    public static boolean reserve(ServerPlayer sp) { return on(sp, RESERVE); }
    /** Ímpeto sempre cheio para a suprema. */
    public static boolean surge(ServerPlayer sp) { return on(sp, SURGE); }
    /** Sem recargas. */
    public static boolean swift(ServerPlayer sp) { return on(sp, COOL); }
    /** Modelo B: cajado e grimório pagam com vigor. Vale também na simulação, que existe para comparar os dois. */
    public static boolean bodyPays(ServerPlayer sp) { Lab l = of(sp); return l != null && (l.flags & MODEL_B) != 0; }

    /** Na simulação a build não muda com o encontro em curso. */
    private boolean frozen(ServerPlayer sp) {
        Yard.Session s = Yard.session(sp);
        return (flags & SIM) != 0 && s != null && s.running() && !s.idle;
    }

    /** Há uma simulação em curso: nada do que se compara pode mudar no meio. */
    public static boolean locked(ServerPlayer sp) { Lab l = of(sp); return l != null && l.frozen(sp); }

    private void changed(ServerPlayer sp) {
        dirty = sp.server.getTickCount();
        Progress.sync(sp);
        Yard.show(sp);
    }

    /** Volta ao combate antigo, se o novo estiver ligado. */
    public static void old(ServerPlayer sp) { if (sample(sp)) ask(sp, SAMPLE); }
    /** Para mostrar uma técnica do novo combate, a Arena vai para ele. */
    public static void anew(ServerPlayer sp) { if (!sample(sp)) ask(sp, SAMPLE); }

    public static void ask(ServerPlayer sp, int arg) {
        Lab l = of(sp);
        if (l == null || !Arena.creator(sp)) { Journey.say(sp, 1, "", "ohm.lab.so_arena"); return; }
        if (arg == SAMPLE) {
            l.flags ^= SAMPLE;
            Journey.say(sp, 1, "", (l.flags & SAMPLE) != 0 ? "ohm.amostra.ligada" : "ohm.amostra.desligada");
            com.ohm.combat.Manifest.restyle(sp);
            Yard.show(sp);
            return;
        }
        if (arg > 0 && arg <= SURGE) {
            if (Integer.bitCount(arg) != 1 || (l.flags & FREE) != 0) return; // no Tudo livre quem manda é o botão dele
            l.flags ^= arg;
            if (arg == SIM || arg == MODEL_B) l.dirty = sp.server.getTickCount(); // outra comparação: recomeça igual
            Yard.show(sp);
            return;
        }
        if (l.frozen(sp)) { Journey.say(sp, 1, "", "ohm.lab.congelada"); return; }
        if (arg >= CLEAR && arg < CLEAR + Node.Tree.values().length) l.clear(Node.Tree.values()[arg - CLEAR]);
        else if (arg == CLEAR_ALL) l.build.put(0);
        else if (arg == CAMPAIGN) l.build.put(Progress.saved(sp).nodes());
        else return;
        l.changed(sp);
    }

    void clear(Node.Tree t) {
        long keep = build.nodes();
        for (Node n : t.nodes()) keep &= ~n.bit();
        build.put(keep);
    }

    static long nodes(ServerPlayer sp) { Lab l = of(sp); return l == null ? 0 : l.build.nodes(); }
    /** Troca os nós de uma vez, sem reiniciar a tentativa (demonstração do Atlas). */
    static void nodes(ServerPlayer sp, long bits) { Lab l = of(sp); if (l != null && l.build.nodes() != bits) { l.build.put(bits); Progress.sync(sp); } }
    static void demonstrate(ServerPlayer sp, Node n) { Lab l = of(sp); if (l != null && !l.build.has(n)) nodes(sp, l.build.with(n)); }

    /** Um clique põe o nó com tudo o que ele pede, tirando o ramo que não convive com ele; outro clique tira. */
    public static void toggle(ServerPlayer sp, Node n) {
        Lab l = of(sp);
        if (l == null || n == null || n.free()) return;
        if (l.frozen(sp)) { Journey.say(sp, 1, "", "ohm.lab.congelada"); return; }
        l.build.put(l.build.has(n) ? l.build.without(n) : l.build.with(n));
        l.changed(sp);
    }

    /** Conjunto da bancada: nós e as duas armas. Só em memória. */
    public static boolean usable(ServerPlayer sp) { Lab l = of(sp); return l != null && !l.frozen(sp); }

    public static void loaded(ServerPlayer sp) { Lab l = of(sp); if (l != null) l.changed(sp); }

    /** Andamento, uma vez por tick do jogador na sala. Mudou a configuração: a tentativa recomeça igual, com a tela já fechada. */
    static void tick(ServerPlayer sp, Yard.Session s) {
        Lab l = of(sp);
        if (l == null) return;
        if (l.dirty >= 0 && sp.server.getTickCount() - l.dirty > 12) {
            l.dirty = -1;
            if (!s.idle) { Yard.restart(sp); return; }
        }
        if (!s.idle) s.report.altered |= altered(sp); // vale o encontro inteiro: desligar antes do fim não apaga
        if (vigor(sp)) Vigor.fill(sp); // o Epic Fight desconta por conta própria no começo da esquiva e da guarda
        if (sp.tickCount % 5 != 0) return;
        if (!l.told && sample(sp) && sp.tickCount % 60 == 0) { l.told = true; Journey.say(sp, 1, "", "ohm.amostra.entrada"); }
        float breath = com.ohm.compat.EpicFightServer.stamina100(sp);
        if (!s.idle && breath >= 0 && breath < Vigor.DODGE) Report.winded(sp, 5);
        if (mana(sp)) Energy.fill(sp);
        if (swift(sp)) com.ohm.combat.Fresh.techniques(sp);
    }

    /** O que está fora do normal, para o relatório e para a HUD: resultado assim não se compara. */
    static int altered(ServerPlayer sp) { Lab l = of(sp); return l == null ? 0 : ((l.flags & SIM) != 0 ? 0 : l.shown() & (ALL | FREE)) | (com.ohm.combat.Pact.helped(sp) ? ECHO : 0); }
}
