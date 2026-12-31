package com.ohm.client.vfx;

import com.ohm.client.vfx.Mats.Mode;
import com.ohm.entity.BossScene;
import com.ohm.entity.Palco;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * O que os chefes deixam no mundo. 0.10.54: cada cena é uma receita ({@code vfx/cenas}), com peças sólidas da matéria de cada um: o Badalo, bronze e pedra da torre;
 * o Quebra-Rodas, tábua e água do açude; o Dorso, cobre, zinabre e descarga; o Devorador, sílex e osso; o Iven, aço e pano. Só o que não cabe em receita segue em
 * código: o aparo que parte a onda e as duas cenas que andam no passo da sala. Nada aqui diz a área de um golpe: isso é de {@code client/render/Telegraph}.
 *
 * <p>Valores: cena, lugar, direção, tamanho (metros ou força, conforme a cena).</p>
 */
public final class BossScenes {
    private static final int IVORY = 0xF5ECD8, SOOT = 0x2A1E16, FLINT = 0x3A3630, BONE = 0xE6DAC6;
    /** O que vem antes e o que bate, por matéria: torre, açude, pedreira, sílex, cascalho. */
    private static final String[] OMENS = {"badalo_cai", "rodas_agua_cai", "dorso_cai", "eco_cai", "eco_cai"}, HITS = {"badalo_bate", "rodas_agua_bate", "dorso_bate", "eco_bate", "chefe_queda"};

    private BossScenes() {}

    /** Receita da cena, ou nulo se ela é desenhada aqui. */
    private static String recipe(int what, int matter) {
        return switch (what) {
            case BossScene.WALLS -> "chefe_muralha";
            case BossScene.SHADE -> "chefe_sombra";
            case BossScene.LOCK -> "badalo_ferragem";
            case BossScene.BELL_FREE -> "badalo_solta";
            case BossScene.PENDULUM -> "badalo_pendulo";
            case BossScene.BELL_LAND -> "badalo_pousa";
            case BossScene.MOUTH -> "badalo_boca";
            case BossScene.TOLL -> "badalo_dobre";
            case BossScene.WHEEL_OUT, BossScene.WHEEL_BACK -> "rodas_sulco";
            case BossScene.STEAM -> "rodas_vapor";
            case BossScene.AXLE -> "rodas_eixo";
            case BossScene.DOCK -> "rodas_encaixa";
            case BossScene.AXLE_FREE -> "rodas_parte";
            case BossScene.SHED -> "dorso_muda";
            case BossScene.PLATE -> "dorso_placa";
            case BossScene.ARC -> "dorso_arco";
            case BossScene.CHILL -> "dorso_esfria";
            case BossScene.BRAKE -> "dorso_freio";
            case BossScene.BROW -> "dorso_testa";
            case BossScene.GROUND_MOUTH -> "eco_boca";
            case BossScene.SEAM -> "eco_costura";
            case BossScene.SECOND_MOUTH -> "eco_segunda";
            case BossScene.FALL -> "chefe_queda";
            case BossScene.BURST -> "chefe_rompe";
            case BossScene.VEIL -> "iven_pano";
            case BossScene.CUT -> "iven_corte";
            case BossScene.STUCK -> "iven_crava";
            case BossScene.OMEN -> OMENS[Math.clamp(matter, 0, OMENS.length - 1)];
            case BossScene.HIT -> HITS[Math.clamp(matter, 0, HITS.length - 1)];
            default -> null;
        };
    }

    static void mark(Vfx.Mark m) {
        Vec3 at = m.at(1), d = m.at(4);
        double k = Math.max(0.2, m.v()[7]);
        int what = m.n(0), dust = Soil.dust(at);
        String name = recipe(what, (int) d.y);
        if (name != null) {
            boolean falls = what == BossScene.OMEN;
            Recipe.play(name, at, falls || what == BossScene.HIT ? turned(m.id()) : d, k, falls ? d.x : 48, m.id(), dust, IVORY);
            return;
        }
        if (what >= BossScene.ROBE) { EzranScenes.mark(m); return; }
        Stage c = Stage.at(at).id(m.id());
        switch (what) {
            case BossScene.SPLIT -> { // a frente bate em quem aparou e se abre em duas asas que passam ao lado; nada cobre o corpo
                Vec3 f = Geo.flat(d), s = Geo.side(f);
                for (int h = -1; h <= 1; h += 2) {
                    Vec3 wing = f.scale(0.75).add(s.scale(0.66 * h)).normalize();
                    c.sheet("lua_corpo", Mode.BODY, dust, 13, 0.4f, 24, 4, 1, 0, Geo.blade(s.scale(0.35 * h), wing, Geo.UP, 4.2 * k, 1.9 * k, 3));
                    c.sheet("corte_luz", Mode.GLOW, 0xBFE0F4, 8, 0.35f, 24, 2, 1, 0, Geo.blade(s.scale(0.3 * h).add(0, 0.9, 0), wing, Geo.UP, 3.4 * k, 0.5 * k, 3));
                    c.sheet("rachadura", Mode.VOID, 0x140E0C, 46, 0.7f, 20, 2, 1, 0, Geo.lane(s.scale(0.3 * h).add(0, 0.05, 0), wing, 3.4 * k, 0.5, 4, 0));
                    c.jet(Stage.chunks(at, 9).cone(wing.add(0, 0.5, 0).normalize(), 22, 0.4).speed(4, 9)).jet(Stage.smoke(dust, dust, 5).cone(wing, 20, 0.4).speed(2, 5));
                }
                c.sheet("onda", Mode.GLOW, 0xE2EDF4, 7, 0.35f, 30, 2, 2, 0, Geo.gate(new Vec3(0, 1.1, 0), f, 0.2, 1.7 * k, 0.4, 5)).sheet("dobra", Mode.WARP, 0xFFFFFF, 10, 0.4f, 30, 4, 3, 0, Geo.dome(new Vec3(0, 1, 0), 0.4, 2.4 * k, 6, -0.6, 1.4));
                c.jet(Stage.sparks(0xFFFFFF, 0x8FB8D6, 16).from(new Vec3(0, 1.1, 0)).cone(f.scale(-1).add(0, 0.7, 0).normalize(), 40, 0.2)).light(0xBFE0F4, 5, 6, 7);
            }
            case BossScene.RIFT -> { // o teto abre: um rasgo claro, fio de luz até o chão e o pó da pedra
                Vec3 up = new Vec3(0, k, 0), s = Geo.side(Geo.flat(d));
                c.rule();
                c.sheet("fio_quente", Mode.GLOW, IVORY, 48, 0.6f, 8, 1, 5, 0, Geo.lane(up.subtract(s.scale(8.5)), s, 17, 0.5, 12, 0));
                c.sheet("pressao", Mode.VEIL, IVORY, 46, 0.35f, 34, 3, 8, 4, Geo.tube(Vec3.ZERO, 3.4, 5.2, k, 6, 0.1));
                for (int i = 0; i < 3; i++) c.jet(Stage.smoke(SOOT, dust, 16).from(up.add(s.scale(5.0 * (i - 1)))).cone(new Vec3(0, -1, 0), 26, 1.6).speed(2, 5).delay(i * 6));
                c.jet(Stage.shards(FLINT, BONE, 18).from(up).cone(new Vec3(0, -1, 0), 50, 3)).light(IVORY, 9, 26, 8);
            }
            case BossScene.WORLD -> { // a borda do anel que troca a sala, na mesma velocidade dos blocos
                c.rule();
                c.sheet("coroa", Mode.BODY, SOOT, 34, 0.5f, 60, 3, 4, 0, Geo.sweep(0.06, 1.7, 1.6, 1.8));
                c.sheet("fio_quente", Mode.GLOW, IVORY, 34, 0.4f, 60, 1, 4, 0, Geo.sweep(0.1, 1.7, 0.3, 0.25));
            }
            default -> { return; }
        }
        c.play();
    }

    /** Pedras seguidas não caem todas com a mesma cara. */
    private static Vec3 turned(int id) { double a = Geo.rnd(id, 5) * Math.PI * 2; return new Vec3(Math.cos(a), 0, Math.sin(a)); }

    // ------------------------------------------------------------------ a carga
    /** Cena de preparo em curso, por corpo. */
    private static final java.util.Map<Entity, Integer> armed = new java.util.WeakHashMap<>();

    /** A matéria do chefe se junta em volta dele enquanto arma um golpe pesado. Nasce no cliente, dura o preparo e para se ele for interrompido. */
    public static void charge(Entity e) {
        if (!(e instanceof Palco k) || !e.isAlive()) return;
        if (e instanceof com.ohm.entity.Ezran z) { EzranScenes.charge(z, armed); return; }
        String name = switch (e) {
            case com.ohm.entity.Badalo q -> "badalo_carga";
            case com.ohm.entity.QuebraRodas q -> "rodas_carga";
            case com.ohm.entity.Dorso q -> "dorso_carga";
            case com.ohm.entity.Devorador q -> "eco_carga";
            default -> null; // o Iven começa golpes diferentes na mesma pose de propósito: nada em volta dele pode contar qual é
        };
        int t = name == null ? 0 : k.arming(), id = begins(armed, e, t);
        if (id != 0) Recipe.play(name, e.position(), Vec3.directionFromRotation(0, e.getYRot()), Math.max(2, e.getBbWidth()), t, id, Soil.dust(e.position()), IVORY, e);
    }

    /** Número da cena se o preparo começou agora; 0 se não há o que desenhar. Quem parou de armar perde a cena. */
    static int begins(java.util.Map<Entity, Integer> armed, Entity e, int prep) {
        Integer was = armed.get(e);
        if (prep == 0) { if (was != null) { Stage.end(was); armed.remove(e); } return 0; }
        if (was != null) return 0;
        int id = e.getId() * 1031 + e.tickCount * 7 + 1 & 0x3FFFFFFF;
        armed.put(e, id);
        return id;
    }
}
