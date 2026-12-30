package com.ohm.client.vfx;

import com.ohm.OhmMod;
import com.ohm.client.ClientGuild;
import com.ohm.client.Graphics;
import com.ohm.combat.WeaponFx;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;

/**
 * Porta dos efeitos em Photon 2 (0.10.9, doc 031 e complemento). Só esta classe é chamada de fora, e ela não menciona nada do Photon:
 * sem o mod, {@link #on} é falso e quem chamou desenha a malha antiga. O servidor não sabe que isto existe; área, dano e tempo são os
 * mesmos em todos os perfis.
 *
 * <p>Camadas: {@link Mats} (matéria), {@link Geo} (forma), {@link Stage} (cena, limite e fim), {@link Blades} (fita presa à lâmina que o
 * Epic Fight move), {@link WeaponScenes} e {@link PowerScenes} (o que cada golpe mostra).</p>
 *
 * <p>0.10.10 (doc 032): uma falha desliga só o efeito que falhou ({@link #broke}); cena aceita que o jogo não desenha é percebida
 * ({@link #unseen}) e a campanha volta às malhas; a Arena compara os desenhos ({@link Look}) e mostra até onde o último golpe chegou.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Vfx {
    /** Um aviso do servidor, com os números na ordem de {@code combat/WeaponFx}. {@code matter}: ordinal de PowerShapes.Matter, ou −1. */
    public record Mark(int kind, int id, String arm, String style, boolean great, int core, int edge, int dust, int way, int matter, float[] v) {
        public Vec3 at(int i) { return new Vec3(v[i], v[i + 1], v[i + 2]); }
        public int n(int i) { return (int) v[i]; }
    }

    /** O golpe que acabou de começar num jogador: nome do golpe, matéria da arma e em quantos ticks a lâmina para de ferir. */
    public record Cut(int who, int track, boolean left, String clip, String style, boolean great, int core, int edge, int dust, int act, int way, int aethr, float shuts, float life) {
        /** O último pedaço do nome: 1, 2, 3, g, pivo, corrida, ar. */
        public String step() { return clip.substring(clip.lastIndexOf('_') + 1); }
    }

    /** O que a Arena compara. NORMAL é o jogo como ele é, com o perfil que o jogador escolheu. */
    public enum Look {
        NORMAL, ANTIGOS, PHOTON, CINEMA;
        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    /** Até onde um golpe chegou. Só se afirma a última etapa comprovada. */
    enum Step { AVISO, ACEITA, DESENHADA, RECUSADA, NAO_VISTA, ANTIGO, SEM_CENA, FALHOU }

    static final class Trace {
        final String what, key;
        final int born = ticks;
        Step step = Step.AVISO;
        String why = "";
        Trace(String what, String key) { this.what = what; this.key = key; }
        void at(Step s, String reason) { step = s; why = reason; }
        void at(Step s) { at(s, ""); }
    }

    private static Boolean ready;
    private static int ticks;
    /** Relógio dos efeitos, em ticks com fração; para na pausa. */
    static float time;

    private static Look look = Look.NORMAL;
    private static boolean panel;
    /** Muda quando tudo é desfeito: um desenho "tomado" por uma cena de outra geração volta à malha antiga. */
    private static int age;
    private static final Set<String> off = new HashSet<>();
    /** Cenas seguidas que o jogo recebeu e não desenhou; depois de três, a campanha volta às malhas e tenta de novo mais tarde. */
    private static int missed, blind;
    private static Trace blade, scene, shown;
    static Trace tracing;

    private Vfx() {}

    /** O Photon está instalado. */
    public static boolean installed() {
        if (ready == null) {
            ready = ModList.get().isLoaded("photon") && ModList.get().isLoaded("ldlib2");
            OhmMod.LOGGER.info("[OHM] efeitos: {}", ready ? "Photon 2, perfil " + Graphics.VFX[Graphics.vfx()] : "malhas do próprio OHM (Photon ausente)");
        }
        return ready;
    }

    /** As cenas do Photon valem agora. */
    public static boolean on() { return installed() && look != Look.ANTIGOS && (blind == 0 || look != Look.NORMAL); }

    /** 0 reduzido, 1 padrão, 2 cinematográfico. */
    static int tier() { return look == Look.PHOTON ? 1 : look == Look.CINEMA ? 2 : Graphics.vfx(); }

    // ------------------------------------------------------------------ comparação da Arena
    public static Look look() { return look; }
    /** Os enfeites antigos aparecem. Regras e avisos aparecem sempre. */
    public static boolean old() { return look == Look.NORMAL || look == Look.ANTIGOS; }
    /** Encerra as cenas que estão no mundo; a luta segue. */
    public static void look(Look to) { if (to != look) { look = to; clear(); missed = blind = 0; blade = scene = shown = null; } }
    public static boolean panel() { return panel; }
    public static void panel(boolean on) { panel = on; }
    public static int age() { return age; }

    /** Os recursos foram relidos: as receitas em arquivo podem ter mudado. */
    public static void reload() { if (ready == Boolean.TRUE) Recipe.forget(); }

    private static void clear() {
        age++;
        if (ready == Boolean.TRUE) try { Stage.clear(); Blades.clear(); } catch (Throwable t) { OhmMod.LOGGER.warn("[OHM] cenas do Photon não puderam ser desfeitas", t); }
    }

    /** Um arco de cobre parado no ar, a três passos de quem olha: o mesmo material e o mesmo caminho dos golpes, sem golpe nenhum. */
    public static boolean sample() {
        var p = Minecraft.getInstance().player;
        if (!installed() || p == null) return false;
        shown = tracing = new Trace("isolado", "isolado");
        try { WeaponScenes.sample(p); } catch (Throwable t) { broke("isolado", t); }
        tracing = null;
        return shown.step == Step.ACEITA;
    }

    /** Até duas linhas para o painel da Arena: a fita da lâmina e a cena do golpe. */
    public static List<Component> report() {
        List<Component> out = new java.util.ArrayList<>();
        Component mode = Component.translatable("ohm.efeitos.ver." + look.id());
        if (!installed()) { out.add(Component.translatable("ohm.efeitos.sem.desc")); return out; }
        for (Trace t : new Trace[] {shown != null && ticks - shown.born < 200 ? shown : blade, scene}) if (t != null)
            out.add(Component.translatable("ohm.diag.linha", name(t.what), mode, t.why.isEmpty() ? Component.translatable("ohm.diag." + t.step.name().toLowerCase(java.util.Locale.ROOT)) : Component.translatable("ohm.diag." + t.step.name().toLowerCase(java.util.Locale.ROOT) + ".por", Component.translatable("ohm.diag.motivo." + t.why))));
        if (out.isEmpty()) out.add(Component.translatable("ohm.diag.espera", mode));
        if (blind > 0) out.add(Component.translatable("ohm.diag.cego"));
        return out;
    }
    private static Component name(String what) { return what.startsWith("#") ? Component.translatable("ohm.diag.cena." + what.substring(1)) : what.equals("isolado") ? Component.translatable("ohm.diag.isolado") : Component.translatable("ohm.diag.fita", what.replace('_', ' ')); }

    // ------------------------------------------------------------------ falhas
    /** Só este efeito volta à malha, até o jogo fechar. Falta de classe é outra coisa: a dependência inteira não serve. */
    static void broke(String what, Throwable t) {
        if (t instanceof LinkageError) { ready = false; age++; }
        off.add(what);
        if (tracing != null) tracing.at(Step.FALHOU, "erro");
        OhmMod.LOGGER.warn("[OHM] Photon falhou em '{}': {} volta às malhas do OHM", what, t instanceof LinkageError ? "tudo" : "este efeito", t);
    }

    /** O jogo desenhou uma folha desta cena. */
    static void seen(Trace t) { missed = blind = 0; if (t != null) t.at(Step.DESENHADA); }

    /** A cena está no mundo há vários ticks e o jogo não a desenhou nem uma vez: outro mod a descartou, ou o shader não compilou. */
    static void unseen(Trace t) {
        if (t != null) t.at(Step.NAO_VISTA, Culling.refused() ? "corte" : Mats.compiled() ? "descarte" : "shader");
        if (++missed != 3) return;
        OhmMod.LOGGER.warn("[OHM] três cenas do Photon entraram no mundo e não foram desenhadas ({}); a campanha usa as malhas do OHM e tenta de novo em um minuto", Culling.state());
        if (look == Look.NORMAL) { blind = 1200; clear(); }
        missed = 0;
    }

    // ------------------------------------------------------------------ o que os golpes pedem
    /** Desenha a cena deste aviso. Verdadeiro se ela substitui a malha antiga. */
    public static boolean mark(Mark m) {
        String key = "#" + m.kind + (m.kind == WeaponFx.TRAIL ? "/" + m.n(0) + "/" + m.n(1) : m.matter >= 0 ? "/" + m.matter : "/" + m.style);
        Trace t = new Trace("#" + m.kind, key);
        if (m.kind != WeaponFx.REPLY && m.kind != WeaponFx.ART && m.kind != WeaponFx.ENCORE && m.kind != WeaponFx.CHANT && m.kind != WeaponFx.SLIP && m.kind != WeaponFx.BREACH && !(m.kind == WeaponFx.HIT && scene != null && ticks - scene.born < 10)) scene = t; // o contato não apaga a leitura do golpe que o causou
        if (!installed()) return false;
        if (look == Look.ANTIGOS) { t.at(Step.ANTIGO); return false; }
        if (blind > 0 && look == Look.NORMAL) { t.at(Step.ANTIGO, "descarte"); return false; }
        if (off.contains(key)) { t.at(Step.FALHOU, "erro"); return false; }
        tracing = t;
        try {
            if (m.id < 0) Stage.end(m.id); // um por dono: a fase nova toma o lugar da anterior
            boolean power = m.matter >= 0 || m.kind == WeaponFx.WEIGHT || m.kind == WeaponFx.AXIS || m.kind == WeaponFx.RETURN;
            boolean takes = power ? PowerScenes.mark(m, Math.max(0, m.matter)) : WeaponScenes.mark(m);
            if (t.step == Step.AVISO) t.at(Step.SEM_CENA);
            return takes && t.step == Step.ACEITA;
        } catch (Throwable e) {
            broke(key, e);
            try { Stage.end(m.id); } catch (Throwable ignored) { }
            return false;
        } finally { tracing = null; }
    }

    /** O servidor apagou o desenho com este número. */
    public static void end(int id) {
        com.ohm.client.render.Lente.end(id);
        if (ready != Boolean.TRUE) return;
        try { Stage.end(id); } catch (Throwable t) { broke("fim", t); }
    }

    /** Abre a fita deste corte. Falso se não coube ou não há Photon: a fita antiga desenha. */
    public static boolean cut(Cut c) {
        String key = "fita " + c.style;
        Trace t = blade = new Trace(c.clip, key);
        if (!installed()) return false;
        if (look == Look.ANTIGOS) { t.at(Step.ANTIGO); return false; }
        if (blind > 0 && look == Look.NORMAL) { t.at(Step.ANTIGO, "descarte"); return false; }
        if (off.contains(key)) { t.at(Step.FALHOU, "erro"); return false; }
        tracing = t;
        try { return Blades.open(c); } catch (Throwable e) { broke(key, e); return false; } finally { tracing = null; }
    }

    /** O corpo começou a preparar o golpe; faltam {@code wait} ticks para a janela. {@code held}: o golpe ainda é este. */
    public static void windup(Cut c, float wait, BooleanSupplier held) {
        if (!on() || off.contains("preparo " + c.style)) return;
        try { WeaponScenes.windup(c, wait, held); } catch (Throwable t) { broke("preparo " + c.style, t); }
    }

    /**
     * Golpe segurado (0.10.12): 0 começou a recolher, 1 a carga encheu, 2 soltou. {@code rank}: posto da raridade, que decide quantas camadas
     * aparecem. {@code held}: a carga ainda é esta.
     */
    public static void charge(int phase, net.minecraft.world.entity.player.Player who, boolean pair, Cut c, int rank, float full, double root, double tip, BooleanSupplier held) {
        if (!on() || off.contains("carga")) return;
        try { Charges.play(phase, who, pair, c, rank, full, root, tip, held); } catch (Throwable t) { broke("carga", t); }
    }

    /** Um membro a mais acabou de ser desenhado aqui ({@code part}: 0 direito, 1 esquerdo). */
    public static void limb(int who, int part, Vec3 root, Vec3 tip) {
        if (on() && !off.contains("membro")) try { Blades.limb(who, part, root, tip); } catch (Throwable t) { broke("membro", t); }
    }

    /** A lâmina passou por aqui ({@code at} no relógio das fitas). */
    public static void sample(int who, int track, boolean left, Vec3 root, Vec3 tip, float at) {
        if (ready == Boolean.TRUE) try { Blades.sample(who, track, left, root, tip, at); } catch (Throwable t) { broke("ponto", t); }
    }

    /** O rastro deste corpo acaba agora: trocou de arma, de lugar ou de mundo. */
    public static void drop(int who) { if (ready == Boolean.TRUE) Blades.drop(who); }

    /** Relógio usado por {@link #sample}, para quem mede a lâmina no mesmo tick. */
    public static int now() { return ticks; }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        ticks++;
        if (blind > 0) blind--;
        if (look != Look.NORMAL && !ClientGuild.inYard()) look(Look.NORMAL); // a escolha da Arena não sai dela
        if (ready == Boolean.TRUE) try { Stage.tick(); Blades.tick(); } catch (Throwable t) { broke("tick", t); clear(); }
    }

    @SubscribeEvent
    public static void frame(RenderFrameEvent.Pre event) { time = ticks + event.getPartialTick().getGameTimeDeltaPartialTick(false); }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) { look = Look.NORMAL; panel = false; blade = scene = shown = null; clear(); }
}
