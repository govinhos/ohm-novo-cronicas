package com.ohm.creature;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.ohm.OhmMod;
import com.ohm.entity.Javali;
import com.ohm.net.Payloads;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Espécies do OHM (0.9.2). Os originais estão aqui, com os números que a campanha já usava; se faltar arquivo, ou se ele
 * vier errado, vale o original e o log diz o motivo. O servidor lê os arquivos e manda o resultado aos clientes, porque o
 * sinal e o corpo contam os mesmos ticks.
 *
 * <p>Chefe da campanha ({@code devorador}) e Sílex do prólogo ficam travados: a cena e o ensino dependem dos tempos deles.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Creatures {
    public static final String SILEX = "silex", SILEX_PROLOGUE = "silex_prologo", DEVOURER = "devorador", DEVOURER_YARD = "devorador_treino", BOAR = "javali", HERON = "garca",
            COPPER = "dorso", COPPER_CHIEF = "dorso_chefe", WHEEL = "roda", BELL = "badalo", IVEN = "iven", EZRAN = "ezran", ELEMENTAL = "elemental";

    /** O Bestiário grava a posição de cada recompensa: só acrescente no fim. Quanto e quando sai é com {@code equip/Spoils}. */
    private static final List<Species.Reward> FLINT = List.of(new Species.Reward("ohm:flint_plate", 1, 1, 1f),
            new Species.Reward("ohm:sensory_crystal", 1, 1, 0.35f), new Species.Reward("ohm:vibrational_membrane", 1, 1, 0.25f));

    private static final Map<String, Species> ORIGINAL = originals();
    /** Espécies que aceitam arquivo. */
    private static final java.util.Set<String> OPEN = java.util.Set.of(SILEX, DEVOURER_YARD, HERON, COPPER, WHEEL, BELL, IVEN, EZRAN);
    private static volatile Map<String, Species> live = ORIGINAL;

    private Creatures() {}

    private static Map<String, Species> originals() {
        Map<String, Species> m = new LinkedHashMap<>();
        // Rastejante de Sílex (cânone 09).
        put(m, new Species(SILEX, SILEX, 48, 80, 0.24, 28, List.of(), Species.Access.SEEN, FLINT, List.of(
                Blow.of("mordida", Blow.Sign.BLUE, 2.0, 5, 40, 9, 3, 13),
                Blow.of("investida", Blow.Sign.RED, 1.6, 9, 100, 17, 14, 24),
                Blow.of("fratura", Blow.Sign.RING, 3.6, 7, 140, 22, 4, 30))));
        // Os da estrada: aviso mais longo e dano menor (doc 006). A vida é dada por quem os põe em cena.
        put(m, new Species(SILEX_PROLOGUE, SILEX, 48, 80, 0.24, 28, List.of(), Species.Access.SEEN, FLINT, List.of(
                Blow.of("mordida", Blow.Sign.BLUE, 2.0, 3, 40, 18, 3, 13),
                Blow.of("investida", Blow.Sign.RED, 1.6, 4, 100, 24, 14, 24),
                Blow.of("fratura", Blow.Sign.RING, 3.6, 5, 140, 22, 4, 30))));
        // Devorador de Ecos (docs 03 e 20): segunda linha de tempos a partir da Pressão.
        Species boss = new Species(DEVOURER, DEVOURER, 230, 0, 0.24, 26, List.of(0.55f, 0.30f), Species.Access.BEATEN,
                List.of(new Species.Reward("ohm:nucleo_eco", 1, 1, 1f)), List.of(
                Blow.of("garra", Blow.Sign.COMMON, 5.2, 3, 0, 18, 6, 22, 18, 6, 14),
                Blow.of("investida", Blow.Sign.RED, 0.6, 4, 0, 32, 26, 30, 28, 26, 26),
                Blow.of("pulso", Blow.Sign.RING, 10, 5, 0, 54, 10, 20),
                Blow.of("eco", Blow.Sign.FAN, 9, 2.5f, 0, 24, 40, 24),
                Blow.of("gancho", Blow.Sign.BLUE, 5.2, 3.5f, 0, 20, 6, 24, 18, 6, 18),
                Blow.of("boca", Blow.Sign.RED, 1.7, 4, 0, 24, 8, 24),
                Blow.of("costura", Blow.Sign.BLUE, 9, 3.5f, 0, 34, 6, 24),
                Blow.of("salto", Blow.Sign.SPOT, 4.2, 5, 0, 22, 16, 22),
                Blow.of("cuspe", Blow.Sign.SPOT, 1.9, 4, 0, 18, 32, 18),
                Blow.of("chicote", Blow.Sign.RING, 6.5, 4, 0, 12, 7, 16),
                Blow.of("mergulho", Blow.Sign.SPOT, 4.0, 5.5f, 0, 20, 38, 24),
                Blow.of("coro", Blow.Sign.SPOT, 2.1, 4.5f, 0, 28, 26, 26)));
        put(m, boss);
        // Na Arena e no Pátio a vida e o dano são os de um chefe de verdade: ali se luta com o arsenal inteiro, não com a espada da viagem.
        List<Blow> fierce = new java.util.ArrayList<>();
        for (Blow b : boss.blows()) fierce.add(b.harder(1.8f));
        // A lembrança do Pátio: mesmos golpes, sem recompensa. É ela que os arquivos podem ajustar.
        put(m, new Species(DEVOURER_YARD, DEVOURER, 600, 0, 0.30, boss.territory(), boss.turns(), Species.Access.BEATEN, List.of(), List.copyOf(fierce)));
        // Javali do Sulco: os números continuam na própria classe, que o modelo também lê.
        put(m, new Species(BOAR, BOAR, Javali.HEALTH, Javali.MAX_POSTURE, 0.25, 34, List.of(), Species.Access.SEEN, List.of(new Species.Reward("ohm:presa_javali", 1, 1, 1f)), List.of(
                Blow.of("cabecada", Blow.Sign.COMMON, 1.3, Javali.DAMAGE[1], Javali.COOL[1], Javali.PREP_T[1], 4, Javali.OPENING[1]),
                Blow.of("arado", Blow.Sign.RED, 0.9, Javali.DAMAGE[2], Javali.COOL[2], Javali.PREP_T[2], 17, Javali.OPENING[2]))));
        // Garça-foice (021): vida, tempos e abertura do estudo; dano na mesma proporção em que o do Javali foi reduzido.
        put(m, new Species(HERON, HERON, 52, 70, 0.27, 24, List.of(), Species.Access.SEEN, List.of(new Species.Reward("ohm:pena_garca", 1, 1, 1f), new Species.Reward("ohm:lasca_bico", 1, 1, 1f)), List.of(
                Blow.of("bico", Blow.Sign.BLUE, 2.0, 8, 60, 20, 4, 12),
                Blow.of("asa", Blow.Sign.COMMON, 1.1, 5, 44, 16, 4, 14))));
        // Dorso de Cobre, Quebra-Rodas e Último Badalo (021): sinais, faixas e tempos do estudo; dano a 0,4 dele, como nos outros.
        // 0.10: corpos maiores, um golpe-chave por espécie e tempos diferentes entre si. O contato das investidas é o tempo máximo de corrida.
        // Os movimentos do Blockbench foram desenhados com estes ticks: mudou aqui, o corpo se estica junto.
        // 0.10.31: chefe não tem arquivo em data/ohm/criaturas. Os antigos venciam estes números em silêncio e deixavam o Badalo com 220 de vida.
        put(m, new Species(COPPER, COPPER, 96, 100, 0.2, 26, List.of(), Species.Access.SEEN, List.of(new Species.Reward("ohm:placa_cobre", 1, 1, 1f)), List.of(
                Blow.of("sino", Blow.Sign.RING, 9.5, 11, 150, 34, 11, 30),
                Blow.of("cinzel", Blow.Sign.FAN, 5.5, 8, 60, 22, 4, 20),
                Blow.of("bola", Blow.Sign.RED, 18, 11, 190, 32, 26, 24),
                Blow.of("ricochete", Blow.Sign.RED, 18, 11, 0, 17, 26, 24))));
        // 0.10.26 (045): o Dorso com papel de chefe. Mesma página e mesmos quatro golpes, mais os três da muda.
        put(m, new Species(COPPER_CHIEF, COPPER, 560, 330, 0.29, 34, List.of(0.5f), Species.Access.SEEN, List.of(), List.of(
                Blow.of("sino", Blow.Sign.RING, 9.5, 12, 130, 34, 11, 26),
                Blow.of("cinzel", Blow.Sign.FAN, 5.5, 10, 60, 22, 4, 20),
                Blow.of("bola", Blow.Sign.RED, 18, 12, 170, 32, 26, 24),
                Blow.of("ricochete", Blow.Sign.RED, 18, 12, 0, 17, 26, 24),
                Blow.of("forquilha", Blow.Sign.RED, 14, 14, 150, 30, 44, 12),
                Blow.of("descarga", Blow.Sign.FAN, 14, 11, 130, 20, 6, 20),
                Blow.of("testa", Blow.Sign.BLUE, 2.4, 13, 0, 24, 4, 24),
                // 0.10.27: todo chefe tem um salto, uma saraivada, uma resposta a quem insiste e um golpe só da segunda fase
                Blow.of("tombo", Blow.Sign.SPOT, 3.6, 14, 120, 14, 15, 16),
                Blow.of("lascas", Blow.Sign.SPOT, 1.8, 10, 170, 18, 40, 14),
                Blow.of("espinhos", Blow.Sign.RING, 5.2, 12, 110, 9, 5, 14),
                Blow.of("broca", Blow.Sign.SPOT, 3.8, 15, 210, 18, 34, 20))));
        put(m, new Species(WHEEL, WHEEL, 560, 340, 0.34, 34, List.of(0.5f), Species.Access.SEEN, List.of(new Species.Reward("ohm:eixo_acude", 1, 1, 1f)), List.of(
                Blow.of("pinca", Blow.Sign.BLUE, 2.6, 9, 60, 22, 4, 18),
                Blow.of("solta", Blow.Sign.RED, 14, 12, 150, 34, 27, 20),
                Blow.of("vazante", Blow.Sign.FAN, 9, 10, 110, 26, 5, 22),
                Blow.of("rebote", Blow.Sign.BLUE, 3.2, 10, 0, 31, 4, 24),
                Blow.of("arrancada", Blow.Sign.RED, 21, 14, 170, 36, 34, 26),
                Blow.of("cheia", Blow.Sign.RING, 20, 11, 260, 44, 16, 26),
                Blow.of("sulco", Blow.Sign.RED, 14, 15, 170, 30, 10, 12),
                Blow.of("eixo", Blow.Sign.BLUE, 3.4, 14, 0, 22, 4, 20),
                Blow.of("bote", Blow.Sign.SPOT, 4.4, 15, 130, 16, 13, 18),
                Blow.of("cascalho", Blow.Sign.SPOT, 2.0, 11, 170, 18, 36, 16),
                Blow.of("roda_viva", Blow.Sign.RING, 6.2, 13, 110, 10, 6, 14),
                Blow.of("ceifa", Blow.Sign.FAN, 8.5, 15, 150, 24, 10, 20))));
        put(m, new Species(BELL, BELL, 620, 360, 0.32, 34, List.of(0.55f), Species.Access.SEEN, List.of(new Species.Reward("ohm:bronze_afinado", 1, 1, 1f)), List.of(
                Blow.of("contrapeso", Blow.Sign.FAN, 10, 12, 110, 32, 10, 24),
                Blow.of("corda", Blow.Sign.BLUE, 3, 10, 60, 23, 4, 22),
                Blow.of("dobre", Blow.Sign.RING, 16, 11, 220, 32, 13, 12),
                Blow.of("pendulo", Blow.Sign.RED, 16, 14, 150, 22, 10, 12),
                Blow.of("badalada", Blow.Sign.RING, 5.4, 13, 90, 20, 5, 20),
                Blow.of("boca", Blow.Sign.BLUE, 3.2, 15, 110, 26, 4, 24),
                Blow.of("toque", Blow.Sign.RING, 16, 14, 170, 24, 30, 22),
                Blow.of("retorno", Blow.Sign.RED, 16, 14, 0, 16, 10, 24),
                Blow.of("passo", Blow.Sign.SPOT, 5.4, 17, 140, 20, 16, 22),
                Blow.of("estilhacos", Blow.Sign.SPOT, 2.2, 12, 180, 22, 42, 16),
                Blow.of("sacudida", Blow.Sign.RING, 7.5, 14, 120, 11, 7, 14),
                Blow.of("revoada", Blow.Sign.FAN, 11, 16, 170, 26, 14, 24))));
        // Iven, o Duelista do Véu (0.10.28; segunda fase na 0.10.32). Quem está com espera 0 só sai emendado ou em resposta. Movimentos do Blender desenhados com estes ticks.
        put(m, new Species(IVEN, IVEN, 620, 320, 0.36, 34, List.of(0.5f), Species.Access.SEEN, List.of(), List.of(
                Blow.of("rubrica", Blow.Sign.BLUE, 2.4, 9, 46, 12, 3, 8),
                Blow.of("reves", Blow.Sign.BLUE, 2.5, 9, 0, 9, 3, 14),
                Blow.of("terceira", Blow.Sign.BLUE, 2.6, 13, 0, 22, 3, 18),
                Blow.of("giro", Blow.Sign.BLUE, 2.4, 11, 0, 18, 3, 18),
                Blow.of("cobranca", Blow.Sign.RED, 10, 13, 120, 18, 10, 20),
                Blow.of("freia", Blow.Sign.RED, 5, 10, 130, 18, 5, 8),
                Blow.of("virada", Blow.Sign.BLUE, 2.6, 11, 0, 10, 3, 18),
                Blow.of("crava", Blow.Sign.SPOT, 1.9, 15, 170, 28, 12, 40),
                Blow.of("resvala", Blow.Sign.SPOT, 1.9, 11, 180, 28, 12, 6),
                Blow.of("rasteira", Blow.Sign.FAN, 3.4, 9, 0, 9, 4, 20),
                Blow.of("veu_lado", Blow.Sign.BLUE, 2.5, 12, 180, 24, 3, 18),
                Blow.of("veu_cima", Blow.Sign.SPOT, 2.1, 14, 200, 20, 14, 20),
                Blow.of("bilhetes", Blow.Sign.COMMON, 18, 6, 170, 16, 22, 14),
                Blow.of("guarda", Blow.Sign.COMMON, 3, 0, 220, 9, 36, 14),
                Blow.of("rebate", Blow.Sign.BLUE, 2.5, 10, 80, 9, 3, 16),
                Blow.of("travessia", Blow.Sign.RED, 24, 13, 110, 16, 20, 22),
                Blow.of("estocada", Blow.Sign.RED, 8, 11, 90, 11, 7, 18),
                // 0.10.32, segunda fase. A gaiola usa os tempos do giro e o fôlego os da travessia: são os mesmos movimentos.
                Blow.of("gaiola", Blow.Sign.COMMON, 6, 8, 230, 18, 3, 18),
                Blow.of("folego", Blow.Sign.RED, 24, 11, 0, 16, 20, 22))));
        // Ezran, o Manto de Orun (0.10.39). Três golpes por elemento, na ordem fogo, gelo, terra, raio; o empurrão que responde a quem insiste; as quatro junções; elementais
        // e a conjunção. Movimentos do Blender desenhados com estes ticks.
        put(m, new Species(EZRAN, EZRAN, 1050, 360, 0.3, 34, List.of(0.5f), Species.Access.SEEN, List.of(), List.of(
                Blow.of("lingua", Blow.Sign.FAN, 8, 11, 90, 24, 12, 20),
                Blow.of("brasas", Blow.Sign.SPOT, 1.9, 9, 160, 22, 30, 16),
                Blow.of("punho_brasa", Blow.Sign.BLUE, 2.6, 11, 60, 20, 4, 20),
                Blow.of("espinhal", Blow.Sign.RED, 16, 12, 110, 26, 8, 20),
                Blow.of("lancas", Blow.Sign.COMMON, 20, 7, 130, 20, 26, 16),
                Blow.of("geada", Blow.Sign.FAN, 9, 11, 120, 26, 5, 22),
                Blow.of("monolito", Blow.Sign.SPOT, 3.4, 14, 170, 26, 30, 22),
                Blow.of("sismo", Blow.Sign.RING, 16, 11, 190, 32, 14, 24),
                Blow.of("punho_pedra", Blow.Sign.BLUE, 2.8, 14, 80, 28, 4, 26),
                Blow.of("raios", Blow.Sign.SPOT, 1.7, 9, 150, 18, 40, 16),
                Blow.of("passo_vento", Blow.Sign.RED, 13, 11, 110, 20, 11, 14),
                Blow.of("palma", Blow.Sign.BLUE, 2.4, 11, 60, 16, 4, 18),
                Blow.of("repulsa", Blow.Sign.RING, 5.2, 10, 90, 10, 5, 16),
                Blow.of("vapor", Blow.Sign.BLUE, 2.6, 13, 130, 30, 4, 22),
                Blow.of("magma", Blow.Sign.RED, 16, 14, 150, 28, 8, 22),
                Blow.of("nevasca", Blow.Sign.SPOT, 2, 10, 230, 26, 56, 30),
                Blow.of("rochedos", Blow.Sign.COMMON, 22, 12, 200, 28, 44, 34),
                Blow.of("elementais", Blow.Sign.COMMON, 6, 0, 420, 26, 6, 20),
                Blow.of("conjuncao", Blow.Sign.SPOT, 17, 16, 0, 40, 170, 20),
                Blow.of("dominio", Blow.Sign.SPOT, 2.1, 10, 0, 40, 170, 20),
                Blow.of("compasso", Blow.Sign.SPOT, 15, 11, 260, 30, 54, 18),
                Blow.of("tabuleiro", Blow.Sign.SPOT, 3, 10, 280, 20, 48, 14),
                Blow.of("roda", Blow.Sign.SPOT, 15, 10, 300, 28, 84, 20)))); // 0.10.45: troca a arena de elemento; mesmos ticks da conjunção, porque usa o movimento dela
        // O que ele chama: fora do bestiário e do painel, porque não existe sem ele.
        put(m, new Species(ELEMENTAL, EZRAN, 34, 30, 0.27, 40, List.of(), Species.Access.SEEN, List.of(), List.of(Blow.of("bote", Blow.Sign.COMMON, 2.2, 5, 40, 16, 4, 20))));
        return Map.copyOf(m);
    }

    private static void put(Map<String, Species> m, Species s) { m.put(s.id(), s); }

    /** Perfil em vigor. Nome desconhecido é erro de código, então falha alto. */
    public static Species of(String id) {
        Species s = live.get(id);
        if (s == null) throw new IllegalArgumentException("espécie desconhecida: " + id);
        return s;
    }

    /** Como saiu do código, sem arquivo: é nos tempos daqui que os movimentos do Blockbench foram desenhados. */
    public static Species original(String id) { return ORIGINAL.get(id); }

    public static boolean exists(String id) { return ORIGINAL.containsKey(id); }

    // ------------------------------------------------------------------ arquivos
    /**
     * Aplica um arquivo sobre o original. Campos aceitos: vida, postura, velocidade, territorio, fases (frações de vida) e
     * golpes.&lt;id&gt;.{dano, alcance, espera, preparo[], recuperacao[]}. Valor fora do limite recusa o arquivo inteiro.
     */
    static Species read(Species base, JsonObject j) {
        List<Float> turns = base.turns();
        if (j.has("fases")) {
            JsonArray a = GsonHelper.getAsJsonArray(j, "fases");
            if (a.size() != turns.size()) throw new IllegalArgumentException("fases: esperadas " + turns.size());
            List<Float> l = new ArrayList<>();
            float last = 1;
            for (JsonElement e : a) {
                float v = e.getAsFloat();
                if (!(v > 0 && v < last)) throw new IllegalArgumentException("fases: use frações de vida em ordem decrescente");
                l.add(last = v);
            }
            turns = List.copyOf(l);
        }
        List<Blow> blows = new ArrayList<>(base.blows());
        if (j.has("golpes")) for (var e : GsonHelper.getAsJsonObject(j, "golpes").entrySet()) {
            int i = 0;
            while (i < blows.size() && !blows.get(i).id().equals(e.getKey())) i++;
            if (i == blows.size()) throw new IllegalArgumentException("golpe desconhecido: " + e.getKey());
            JsonObject g = GsonHelper.convertToJsonObject(e.getValue(), e.getKey());
            Blow b = blows.get(i);
            String at = b.id() + ".";
            int[] prep = beats(g, "preparo", b, true), rec = beats(g, "recuperacao", b, false);
            List<Blow.Beat> beats = new ArrayList<>();
            for (int k = 0; k < b.beats().size(); k++) beats.add(new Blow.Beat(prep[k], b.beats().get(k).active(), rec[k]));
            blows.set(i, new Blow(b.id(), b.sign(), num(g, "alcance", b.reach(), b.reach() * 0.8, b.reach() * 1.25, at), (float) num(g, "dano", b.damage(), 0, 20, at),
                    (int) num(g, "espera", b.cool(), 0, 600, at), List.copyOf(beats)));
        }
        return new Species(base.id(), base.page(), (float) num(j, "vida", base.health(), 1, 1000, ""),
                base.posture() == 0 ? 0 : (float) num(j, "postura", base.posture(), 1, 500, ""), num(j, "velocidade", base.speed(), 0.05, 0.6, ""),
                num(j, "territorio", base.territory(), 8, 48, ""), turns, base.access(), base.rewards(), List.copyOf(blows));
    }

    private static double num(JsonObject j, String key, double old, double min, double max, String at) {
        if (!j.has(key)) return old;
        double v = GsonHelper.getAsDouble(j, key);
        if (!(v >= min && v <= max)) throw new IllegalArgumentException(at + key + ": " + v + " fora de " + min + " a " + max);
        return v;
    }

    /** Um valor por fase. O preparo nunca cai abaixo de 60% do original: o aviso precisa caber, com a trava e a lição dentro dele. */
    private static int[] beats(JsonObject g, String key, Blow b, boolean prep) {
        int n = b.beats().size();
        int[] out = new int[n];
        JsonArray a = g.has(key) ? GsonHelper.getAsJsonArray(g, key) : null;
        if (a != null && a.size() != n) throw new IllegalArgumentException(b.id() + "." + key + ": esperados " + n + " valores");
        for (int i = 0; i < n; i++) {
            int old = prep ? b.beats().get(i).prep() : b.beats().get(i).recover();
            out[i] = a == null ? old : a.get(i).getAsInt();
            int min = prep ? (int) Math.ceil(old * 0.6) : 4;
            if (out[i] < min || out[i] > 200) throw new IllegalArgumentException(b.id() + "." + key + ": " + out[i] + " fora de " + min + " a 200");
        }
        return out;
    }

    private static final class Files extends SimpleJsonResourceReloadListener {
        Files() { super(new Gson(), "criaturas"); }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> found, ResourceManager rm, ProfilerFiller prof) {
            Map<String, Species> m = new LinkedHashMap<>(ORIGINAL);
            source.clear();
            found.forEach((id, e) -> {
                if (!id.getNamespace().equals(OhmMod.MOD_ID)) return;
                String k = id.getPath();
                try {
                    if (!OPEN.contains(k)) throw new IllegalArgumentException(ORIGINAL.containsKey(k) ? "espécie travada no código" : "espécie desconhecida");
                    JsonObject j = GsonHelper.convertToJsonObject(e, k);
                    m.put(k, read(ORIGINAL.get(k), j));
                    source.put(k, j.toString());
                } catch (RuntimeException ex) {
                    OhmMod.LOGGER.warn("[OHM] criaturas/{}.json ignorado, vale o original: {}", k, ex.getMessage());
                }
            });
            live = Map.copyOf(m);
            OhmMod.LOGGER.info("[OHM] criaturas com perfil em arquivo: {}", source.keySet());
        }
    }

    // ------------------------------------------------------------------ servidor → cliente
    /** Arquivos aceitos, como texto: o cliente aplica sobre os mesmos originais. */
    private static final Map<String, String> source = new java.util.concurrent.ConcurrentHashMap<>();

    @SubscribeEvent
    public static void listener(AddReloadListenerEvent event) { event.addListener(new Files()); }

    @SubscribeEvent
    public static void send(OnDatapackSyncEvent event) {
        CompoundTag t = new CompoundTag();
        source.forEach(t::putString);
        event.getRelevantPlayers().forEach(p -> PacketDistributor.sendToPlayer(p, new Payloads.State("especies", t)));
    }

    /** No cliente. Num mundo solo o servidor é o mesmo processo e já deixou tudo pronto; repetir dá no mesmo. */
    public static void receive(CompoundTag t) {
        Map<String, Species> m = new LinkedHashMap<>(ORIGINAL);
        for (String k : t.getAllKeys()) if (OPEN.contains(k)) try {
            m.put(k, read(ORIGINAL.get(k), GsonHelper.parse(t.getString(k))));
        } catch (RuntimeException ex) {
            OhmMod.LOGGER.warn("[OHM] perfil de {} recebido com erro: {}", k, ex.getMessage());
        }
        live = Map.copyOf(m);
    }
}
