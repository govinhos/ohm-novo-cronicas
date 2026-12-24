package com.ohm.campaign;

import com.ohm.progress.Elar;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Capítulos que a campanha ainda vai escrever (0.10.8, orientação 030): Q06 a Q10, as quatro provas de Elar e as três missões
 * opcionais que descobrem o Avesso. Aqui só existem o nome estável, do que cada um depende e onde a conclusão fica guardada.
 *
 * <p>Nenhum deles aparece no diário, abre poder ou paga marco enquanto {@link #written} for falso, e a Arena nunca chega em
 * {@link #complete}. Para escrever um capítulo: a {@link Quest.Def} em {@link Quest#ALL}, os textos {@code ohm.missao.<id>}, o nome
 * em {@code WRITTEN} e a chamada a {@link #complete} no fim real da missão. Os ids vão para o save: não mude nem reaproveite.</p>
 */
public enum Chapter {
    /** Elar e a escolha da Manifestação. Depende de Q03 a Q05, que também não existem. */
    Q06("q06", Elar.Marco.Q06),
    Q07("q07", Elar.Marco.Q07, Q06),
    /** Abre a suprema dos ramos ({@link Elar#lacks}) e a investigação do Avesso. */
    Q08("q08", Elar.Marco.Q08, Q07),
    Q09("q09", Elar.Marco.Q09, Q08),
    Q10("q10", Elar.Marco.Q10, Q09),
    // Provas de domínio: pagam ponto, não são obrigatórias para a história.
    PROVA_PASSAGEM("prova_passagem", Elar.Marco.PASSAGEM, Q06),
    PROVA_FAMILIAS("prova_familias", Elar.Marco.FAMILIAS, Q06),
    PROVA_RESPOSTA("prova_resposta", Elar.Marco.RESPOSTA, Q07),
    PROVA_REACAO("prova_reacao", Elar.Marco.REACAO, Q08),
    // Avesso (029, Quarta Via): opcionais, em ordem. Só a última o descobre; o segredo não aparece antes dela.
    AVESSO_PAGINA("avesso_pagina", null, Q08),
    AVESSO_SINO("avesso_sino", null, AVESSO_PAGINA),
    AVESSO_DIVIDA("avesso_divida", null, AVESSO_SINO);

    /** Capítulos que já têm missão jogável. Vazio de propósito na 0.10.8. */
    private static final Set<Chapter> WRITTEN = java.util.EnumSet.noneOf(Chapter.class);
    private static final String KEY = "capitulos", SECRET = "avesso";

    public final String id;
    private final Elar.Marco marco;
    public final List<Chapter> needs;

    Chapter(String id, Elar.Marco marco, Chapter... needs) {
        this.id = id;
        this.marco = marco;
        this.needs = List.of(needs);
    }

    /** Já existe como missão. */
    public boolean written() { return WRITTEN.contains(this); }

    private static Set<String> names(CompoundTag guild) {
        Set<String> out = new HashSet<>();
        for (Tag t : guild.getList(KEY, Tag.TAG_STRING)) out.add(t.getAsString());
        return out;
    }

    /** Este personagem concluiu? Serve ao servidor e à cópia do cliente. */
    public boolean done(CompoundTag guild) { return names(guild).contains(id); }

    /** Pode começar: existe, ainda não foi feito e tudo o que pede está feito. */
    public boolean eligible(CompoundTag guild) { return written() && !done(guild) && needs.stream().allMatch(c -> c.done(guild)); }

    /** Fim real da missão. Uma vez por personagem; falso se não podia ou já contava. */
    public static boolean complete(ServerPlayer sp, Chapter c) {
        if (com.ohm.yard.Yard.in(sp)) return false; // treino não é campanha
        CompoundTag g = Guild.tag(sp);
        if (!c.eligible(g)) return false;
        Set<String> all = names(g);
        all.add(c.id);
        ListTag l = new ListTag();
        all.stream().sorted().forEach(n -> l.add(StringTag.valueOf(n)));
        g.put(KEY, l);
        if (c.marco != null) Elar.grant(sp, c.marco);
        if (c == AVESSO_DIVIDA) g.putBoolean(SECRET, true); // o Atlas e o Guia passam a mostrar a quarta via
        Guild.sync(sp);
        return true;
    }
}
