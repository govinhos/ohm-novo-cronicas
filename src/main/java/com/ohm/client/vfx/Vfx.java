package com.ohm.client.vfx;

import com.ohm.OhmMod;
import com.ohm.client.Graphics;
import com.ohm.combat.WeaponFx;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/**
 * Porta dos efeitos em Photon 2 (0.10.9, doc 031 e complemento). Só esta classe é chamada de fora, e ela não menciona nada do Photon:
 * sem o mod (ou se ele falhar), {@link #on} é falso e quem chamou desenha a malha antiga. O servidor não sabe que isto existe; área,
 * dano e tempo são os mesmos em todos os perfis.
 *
 * <p>Camadas: {@link Mats} (matéria), {@link Geo} (forma), {@link Stage} (cena, limite e fim), {@link Blades} (fita presa à lâmina que o
 * Epic Fight move), {@link WeaponScenes} e {@link PowerScenes} (o que cada golpe mostra).</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID, value = Dist.CLIENT)
public final class Vfx {
    /** Um aviso do servidor, com os números na ordem de {@code combat/WeaponFx}. {@code matter}: ordinal de PowerShapes.Matter, ou −1. */
    public record Mark(int kind, int id, String arm, String style, boolean great, int core, int edge, int dust, int way, int matter, float[] v) {
        public Vec3 at(int i) { return new Vec3(v[i], v[i + 1], v[i + 2]); }
        public int n(int i) { return (int) v[i]; }
    }

    /** O golpe que acabou de começar num jogador: matéria da arma e em quantos ticks a lâmina para de ferir. */
    public record Cut(int who, int track, boolean left, String style, boolean great, int core, int edge, int dust, int act, int way, int aethr, float shuts, float life) {}

    private static Boolean ready;
    private static int ticks;
    /** Relógio dos efeitos, em ticks com fração; para na pausa. */
    static float time;

    private Vfx() {}

    /** O Photon está instalado e ainda não falhou. */
    public static boolean on() {
        if (ready == null) {
            ready = ModList.get().isLoaded("photon") && ModList.get().isLoaded("ldlib2");
            OhmMod.LOGGER.info("[OHM] efeitos: {}", ready ? "Photon 2, perfil " + Graphics.VFX[Graphics.vfx()] : "malhas do próprio OHM (Photon ausente)");
        }
        return ready;
    }

    /** 0 reduzido, 1 padrão, 2 cinematográfico. */
    static int tier() { return Graphics.vfx(); }

    private static void broke(String where, Throwable t) {
        ready = false;
        OhmMod.LOGGER.warn("[OHM] Photon falhou em {}: os efeitos voltam às malhas do OHM", where, t);
    }

    /** Desenha a cena deste aviso. Verdadeiro se ela substitui a malha antiga. */
    public static boolean mark(Mark m) {
        if (!on()) return false;
        try {
            if (m.id < 0) Stage.end(m.id); // um por dono: a fase nova toma o lugar da anterior
            if (m.matter >= 0 || m.kind == WeaponFx.WEIGHT || m.kind == WeaponFx.AXIS || m.kind == WeaponFx.RETURN) { PowerScenes.mark(m, Math.max(0, m.matter)); return false; }
            return WeaponScenes.mark(m);
        } catch (Throwable t) { broke("cena " + m.kind, t); return false; }
    }

    /** O servidor apagou o desenho com este número. */
    public static void end(int id) {
        if (ready != Boolean.TRUE) return;
        try { Stage.end(id); } catch (Throwable t) { broke("fim", t); }
    }

    /** Abre a fita deste corte. Falso se não coube ou não há Photon: a fita antiga desenha. */
    public static boolean cut(Cut c) {
        if (!on()) return false;
        try { return Blades.open(c); } catch (Throwable t) { broke("fita", t); return false; }
    }

    /** Um membro a mais acabou de ser desenhado aqui ({@code part}: 0 direito, 1 esquerdo). */
    public static void limb(int who, int part, Vec3 root, Vec3 tip) {
        if (on()) try { Blades.limb(who, part, root, tip); } catch (Throwable t) { broke("membro", t); }
    }

    /** A lâmina passou por aqui ({@code at} no relógio das fitas). */
    public static void sample(int who, int track, boolean left, Vec3 root, Vec3 tip, float at) {
        if (ready == Boolean.TRUE) try { Blades.sample(who, track, left, root, tip, at); } catch (Throwable t) { broke("fita", t); }
    }

    /** Relógio usado por {@link #sample}, para quem mede a lâmina no mesmo tick. */
    public static int now() { return ticks; }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        ticks++;
        if (ready == Boolean.TRUE) try { Stage.tick(); Blades.tick(); } catch (Throwable t) { broke("tick", t); }
    }

    @SubscribeEvent
    public static void frame(RenderFrameEvent.Pre event) { time = ticks + event.getPartialTick().getGameTimeDeltaPartialTick(false); }

    @SubscribeEvent
    public static void left(ClientPlayerNetworkEvent.LoggingOut event) {
        if (ready == Boolean.TRUE) try { Stage.clear(); Blades.clear(); } catch (Throwable t) { broke("saída", t); }
    }
}
