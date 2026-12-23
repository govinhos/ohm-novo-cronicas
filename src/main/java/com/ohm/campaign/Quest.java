package com.ohm.campaign;

import com.ohm.entity.Survivor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Fonte única dos objetivos (0.9.1, complemento da 021). O diário, o mapa, a HUD, o sinal sobre o NPC e a conversa leem
 * daqui; nenhum deles guarda a sua versão do que falta fazer. Tudo é derivado do estado que o servidor já grava
 * ({@link JourneyData} e o anexo da Guilda), então não há nada novo para corromper num save.
 *
 * <p>Missão nova (0.9.2, doc 022 §5): uma {@link Def} em {@link #ALL} e os textos {@code ohm.missao.<id>}. Mapa, HUD, sinal,
 * diário e a tecla de seguir leem a definição. O caminho completo, com um contrato de exemplo, está em docs/GUIAS/missao.md.</p>
 */
public final class Quest {
    public static final String Q00 = "q00", Q01 = "q01", Q02 = "q02", BRUMA = "bruma", CAMINHO = "caminho", ESTILO = "estilo";

    /** O que o sinal quer dizer. A forma muda junto com a cor, para não depender dela. Só acrescente no fim (mapa). */
    public enum Mark {
        NEW, NEXT, DELIVER, SIDE, TRAIN, STABLE, SMITH, APOTHECARY, GUILD, SQUARE, TEMPLE, GATE, ROAD, CAMP, PIN, STAR, SKULL, CHEST, FLAG;
        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
        public boolean quest() { return ordinal() <= SIDE.ordinal(); }
    }

    /**
     * Passo atual de uma missão.
     * @param action chave da ação curta da HUD; {@code action + ".detalhe"} é o texto do diário
     * @param who papel do NPC que recebe o sinal (null: o passo é um lugar)
     */
    public record Step(String quest, String action, Vec3 at, Survivor.Role who, Mark mark) {
        public String title() { return "ohm.missao." + quest; }
        public String id() { return quest + "/" + action; }
    }

    /** O que a missão é para o jogador. Só a campanha é seguida sem ele pedir. */
    public enum Kind {
        CAMPANHA, SECUNDARIA, CONTRATO, EXPLORACAO;
        public String key() { return "ohm.missao.tipo." + name().toLowerCase(java.util.Locale.ROOT); }
    }

    /** Estado do personagem, lido do que o servidor gravou. Uma definição só pergunta; nunca escreve. */
    public record State(JourneyData journey, CompoundTag guild) {
        int q1() { return guild.getInt(Guild.Q1); }
        int q2() { return guild.getInt(Guild.Q2); }
        boolean mare() { return guild.getBoolean(Guild.HALE); }
        /** O jeito de lutar já foi escolhido no suporte da praça (0.10.0). */
        boolean path() { return Stand.chosen(guild); }
        /** A escolha abre a chegada a Havenfall; adiada, ou com a Guilda já em curso, vira missão secundária. */
        boolean pathFirst() { return q1() < 2 && !guild.getBoolean(Stand.LATER); }
        boolean city() { return journey.has(JourneyData.F_CITY_DONE); }
    }

    /**
     * Etapa de uma missão.
     * @param open  a etapa é o que falta fazer agora
     * @param done  já foi feita (pista colhida antes da hora conta: só {@code done} é olhado); null = passo de ligação, fora do diário
     * @param who   quem recebe o sinal; null = o passo é o lugar {@code at}
     */
    public record Stage(String action, Predicate<State> open, Predicate<State> done, Supplier<Vec3> at, Survivor.Role who, Mark mark) {}

    /**
     * Missão.
     * @param id     estável: vai no save ("seguir") e nas chaves de texto
     * @param needs  requisito para ela existir no diário; o que vem depois não é antecipado
     * @param done   concluída
     * @param reward marco de {@link com.ohm.progress.Progress#milestone}, que paga uma vez por personagem; null = sem recompensa.
     *               O texto dela é {@code ohm.missao.<id>.recompensa}, e o que mudou no mundo, {@code ohm.missao.<id>.consequencia}
     */
    public record Def(String id, Kind kind, Predicate<State> needs, Predicate<State> done, String reward, List<Stage> stages) {
        public String title() { return "ohm.missao." + id; }
    }

    /** Uma linha do histórico: feita ou por fazer. */
    public record Line(String key, boolean done) {}
    public record Entry(Def def, boolean done, List<Line> lines) {
        public String quest() { return def.id; }
    }

    /** O prólogo tem os passos na jornada (a cena depende deles); a definição só o descreve para o diário. */
    private static final Def PROLOGUE = new Def(Q00, Kind.CAMPANHA, s -> true, State::city, null, List.of(
            past("ohm.obj.tessa", s -> s.journey.has(JourneyData.F_TALKED_TESSA)),
            past("ohm.obj.bau", s -> s.journey.has(JourneyData.F_GOT_SWORD)),
            past("ohm.obj.rastejante", s -> s.journey.crawlerResolved()),
            past("ohm.obj.tess", s -> s.journey.has(JourneyData.F_BOSS_INTRO)),
            past("ohm.obj.devorador", s -> s.journey.has(JourneyData.F_BOSS_DEFEATED)),
            past("ohm.obj.havenfall", State::city)));

    /** Na ordem em que a história as abre. */
    public static final List<Def> ALL = List.of(PROLOGUE,
            new Def(CAMINHO, Kind.CAMPANHA, s -> s.city() && (s.path() || s.pathFirst()), State::path, null, List.of(
                    new Stage("ohm.obj.caminho", s -> !s.path(), State::path, City::rack, null, Mark.NEW))),
            new Def(ESTILO, Kind.SECUNDARIA, s -> s.city() && !s.path() && !s.pathFirst(), s -> false, null, List.of(
                    new Stage("ohm.obj.caminho", s -> !s.path(), State::path, City::rack, null, Mark.SIDE))),
            new Def(Q01, Kind.CAMPANHA, State::city, s -> s.q1() >= 4, "q01", List.of(
                    new Stage("ohm.obj.q01.volta", s -> s.q1() == 0, null, Havenfall::plaza, null, Mark.NEXT),
                    new Stage("ohm.obj.q01.serah", s -> s.q1() == 2, s -> s.q1() >= 3, City::serah, Survivor.Role.SERAH, Mark.NEW),
                    new Stage("ohm.obj.q01.hale", s -> s.q1() == 3 && !s.mare(), State::mare, Quest::hale, Survivor.Role.HALE, Mark.NEXT),
                    new Stage("ohm.obj.q01.garrick", s -> s.q1() == 3 && s.mare(), s -> s.q1() >= 4, City::garrick, Survivor.Role.GARRICK, Mark.NEXT))),
            // Quem falou com Garrick antes não perde a égua: o caminho até Hale continua, agora como missão secundária.
            new Def(BRUMA, Kind.SECUNDARIA, s -> s.q1() >= 4, State::mare, "bruma", List.of(
                    new Stage("ohm.obj.bruma", s -> !s.mare(), State::mare, Quest::hale, Survivor.Role.HALE, Mark.SIDE))),
            new Def(Q02, Kind.CAMPANHA, s -> s.q1() >= 4, s -> s.q2() >= 2, "q02", List.of(
                    new Stage("ohm.obj.q02.prova", s -> s.q2() == 0, s -> s.q2() >= 1, City::garrick, Survivor.Role.GARRICK, Mark.NEW),
                    new Stage("ohm.obj.q02.volta", s -> s.q2() == 1, s -> s.q2() >= 2, City::garrick, Survivor.Role.GARRICK, Mark.DELIVER))));

    private static Stage past(String action, Predicate<State> done) { return new Stage(action, s -> false, done, () -> null, null, Mark.NEXT); }

    private Quest() {}

    /** Definição pelo id, ou null (texto do cliente, save de outra versão). */
    public static Def of(String id) {
        for (Def d : ALL) if (d.id.equals(id)) return d;
        return null;
    }

    /** Passos em aberto, da campanha para o resto. O primeiro é o que a HUD segue quando o jogador não escolhe. */
    public static List<Step> active(JourneyData d, CompoundTag guild) {
        List<Step> out = new ArrayList<>(2);
        if (d.stage() < JourneyData.FREE) return out;
        State s = new State(d, guild);
        if (!s.city()) {
            Step p = prologue(d);
            if (p != null) out.add(p);
            return out;
        }
        for (Kind k : Kind.values()) for (Def q : ALL) {
            if (q.kind != k || !q.needs.test(s) || q.done.test(s)) continue;
            for (Stage g : q.stages) if (g.open.test(s)) { out.add(new Step(q.id, g.action, g.at.get(), g.who, g.mark)); break; }
        }
        return out;
    }

    /** Onde Hale fica em Havenfall (o mesmo ponto em que {@link City} o coloca). */
    public static Vec3 hale() { return City.stable().add(-2, 0, 0); }

    private static Step prologue(JourneyData d) {
        String k = d.objectiveKey();
        return switch (k) {
            case "ohm.obj.tessa" -> new Step(Q00, k, Layout.TESSA, Survivor.Role.TESSA, Mark.NEW);
            case "ohm.obj.bau" -> new Step(Q00, k, Vec3.atBottomCenterOf(Layout.CHEST), null, Mark.NEXT);
            case "ohm.obj.luz", "ohm.obj.pistas", "ohm.obj.rastejante" -> new Step(Q00, k, Layout.road(Layout.BLOCK_X, Layout.GROUND), null, Mark.NEXT);
            case "ohm.obj.clareira", "ohm.obj.tess" -> new Step(Q00, k, Layout.TESS_CLEARING, Survivor.Role.TESS, Mark.NEXT);
            case "ohm.obj.devorador" -> new Step(Q00, k, Layout.BOSS_FISSURE, null, Mark.NEXT);
            case "ohm.obj.havenfall" -> new Step(Q00, k, new Vec3(Havenfall.gateX() + 0.5, Layout.GROUND, Havenfall.cz() + 0.5), null, Mark.NEXT);
            default -> null;
        };
    }

    /** O passo seguido: o escolhido no diário, se ainda estiver em aberto; senão o principal. */
    public static Step tracked(List<Step> steps, String follow) {
        if (steps.isEmpty() || follow.equals("-")) return null;
        for (Step s : steps) if (s.quest().equals(follow)) return s;
        return steps.get(0);
    }

    /** O sinal de missão de um papel, ou null. Missão vence serviço ({@link #service}). */
    public static Mark over(List<Step> steps, Survivor.Role role) {
        for (Step s : steps) if (s.who() == role) return s.mark();
        return null;
    }

    /** O que o NPC oferece quando não há missão com ele. */
    public static Mark service(Survivor.Role role, CompoundTag guild) {
        int q1 = guild.getInt(Guild.Q1);
        return switch (role) {
            case GARRICK -> q1 >= 3 ? Mark.TRAIN : null;
            case HALE -> guild.getBoolean(Guild.HALE) ? Mark.STABLE : null;
            default -> null;
        };
    }

    /**
     * Histórico para a ficha, da mais nova para a mais antiga: o que foi feito e só o primeiro passo em aberto. O que vem
     * depois não é antecipado.
     */
    public static List<Entry> diary(JourneyData d, CompoundTag guild) {
        List<Entry> out = new ArrayList<>(ALL.size());
        if (d.stage() < JourneyData.FREE) return out;
        State s = new State(d, guild);
        for (int i = ALL.size() - 1; i >= 0; i--) {
            Def q = ALL.get(i);
            if (!q.needs.test(s)) continue;
            boolean done = q.done.test(s), next = false;
            List<Line> l = new ArrayList<>(q.stages.size());
            for (Stage g : q.stages) {
                if (g.done == null) continue;
                if (g.done.test(s)) l.add(new Line(g.action, true));
                else if (!done && !next) { l.add(new Line(g.action, false)); next = true; }
            }
            out.add(new Entry(q, done, l));
        }
        return out;
    }
}
