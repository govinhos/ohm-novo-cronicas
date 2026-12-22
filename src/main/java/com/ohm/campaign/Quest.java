package com.ohm.campaign;

import com.ohm.entity.Survivor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Fonte única dos objetivos (0.9.1, complemento da 021). O diário, o mapa, a HUD, o sinal sobre o NPC e a conversa leem
 * daqui; nenhum deles guarda a sua versão do que falta fazer. Tudo é derivado do estado que o servidor já grava
 * ({@link JourneyData} e o anexo da Guilda), então não há nada novo para corromper num save.
 *
 * <p>Missão nova: acrescente o título em {@code ohm.missao.<id>}, os passos em {@link #active} e a história em
 * {@link #diary}. O resto aparece sozinho.</p>
 */
public final class Quest {
    public static final String Q00 = "q00", Q01 = "q01", Q02 = "q02", BRUMA = "bruma";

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

    /** Uma linha do histórico: feita ou por fazer. */
    public record Line(String key, boolean done) {}
    public record Entry(String quest, boolean done, boolean side, List<Line> lines) {}

    private Quest() {}

    /** Passos em aberto, do principal para os secundários. O primeiro é o que a HUD segue quando o jogador não escolhe. */
    public static List<Step> active(JourneyData d, CompoundTag guild) {
        List<Step> out = new ArrayList<>(2);
        if (d.stage() < JourneyData.FREE) return out;
        if (!d.has(JourneyData.F_CITY_DONE)) {
            Step s = prologue(d);
            if (s != null) out.add(s);
            return out;
        }
        int q1 = guild.getInt(Guild.Q1), q2 = guild.getInt(Guild.Q2);
        boolean mare = guild.getBoolean(Guild.HALE);
        if (q1 == 0) out.add(new Step(Q01, "ohm.obj.q01.volta", Havenfall.plaza(), null, Mark.NEXT));
        else if (q1 == 2) out.add(new Step(Q01, "ohm.obj.q01.serah", City.serah(), Survivor.Role.SERAH, Mark.NEW));
        else if (q1 == 3) out.add(mare ? new Step(Q01, "ohm.obj.q01.garrick", City.garrick(), Survivor.Role.GARRICK, Mark.NEXT)
                : new Step(Q01, "ohm.obj.q01.hale", hale(), Survivor.Role.HALE, Mark.NEXT));
        else if (q1 >= 4 && q2 == 0) out.add(new Step(Q02, "ohm.obj.q02.prova", City.garrick(), Survivor.Role.GARRICK, Mark.NEW));
        else if (q1 >= 4 && q2 == 1) out.add(new Step(Q02, "ohm.obj.q02.volta", City.garrick(), Survivor.Role.GARRICK, Mark.DELIVER));
        // Quem falou com Garrick antes não perde a égua: o caminho até Hale continua, agora como missão secundária.
        if (q1 >= 4 && !mare) out.add(new Step(BRUMA, "ohm.obj.bruma", hale(), Survivor.Role.HALE, Mark.SIDE));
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

    /** Histórico para a ficha: o que já foi feito, na ordem, e o próximo passo de cada missão conhecida. */
    public static List<Entry> diary(JourneyData d, CompoundTag guild) {
        List<Entry> out = new ArrayList<>(4);
        if (d.stage() < JourneyData.FREE) return out;
        int q1 = guild.getInt(Guild.Q1), q2 = guild.getInt(Guild.Q2);
        boolean mare = guild.getBoolean(Guild.HALE), city = d.has(JourneyData.F_CITY_DONE);
        if (q1 >= 4) entry(out, Q02, q2 >= 2, false, "ohm.obj.q02.prova", q2 >= 1, "ohm.obj.q02.volta", q2 >= 2);
        if (q1 >= 4) entry(out, BRUMA, mare, true, "ohm.obj.bruma", mare);
        if (city) entry(out, Q01, q1 >= 4, false, "ohm.obj.q01.serah", q1 >= 3, "ohm.obj.q01.hale", mare, "ohm.obj.q01.garrick", q1 >= 4);
        entry(out, Q00, city, false, "ohm.obj.tessa", d.has(JourneyData.F_TALKED_TESSA), "ohm.obj.bau", d.has(JourneyData.F_GOT_SWORD),
                "ohm.obj.rastejante", d.crawlerResolved(), "ohm.obj.tess", d.has(JourneyData.F_BOSS_INTRO),
                "ohm.obj.devorador", d.has(JourneyData.F_BOSS_DEFEATED), "ohm.obj.havenfall", city);
        return out;
    }

    /** Mostra o que foi feito e só o primeiro passo em aberto: o que vem depois não é antecipado. */
    private static void entry(List<Entry> out, String quest, boolean done, boolean side, Object... kv) {
        List<Line> l = new ArrayList<>(kv.length / 2);
        boolean next = false;
        for (int i = 0; i < kv.length; i += 2) {
            boolean ok = (Boolean) kv[i + 1];
            if (ok) l.add(new Line((String) kv[i], true));
            else if (!done && !next) { l.add(new Line((String) kv[i], false)); next = true; }
        }
        out.add(new Entry(quest, done, side, l));
    }
}
