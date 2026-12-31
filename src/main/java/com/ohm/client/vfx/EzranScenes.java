package com.ohm.client.vfx;

import com.ohm.entity.BossScene;
import com.ohm.entity.Ezran;
import net.minecraft.world.phys.Vec3;

/**
 * Os golpes de Ezran (0.10.39). 0.10.45 (orientação 064): todos são receitas de {@code assets/ohm/vfx/cenas/ezran_*.json}; aqui fica só qual receita cada cena
 * pede, com que tamanho e em que cor. O fogo é laranja e ferrugem, longe do vermelho que diz "não apara". Junção é sempre a soma visível das duas matérias,
 * nunca uma cor nova. A área continua a ser só de {@code client/render/Telegraph}.
 *
 * <p>Valores, como em {@link BossScenes}: cena, lugar, direção (a altura dela pode levar o número do elemento) e tamanho.</p>
 */
public final class EzranScenes {
    /** @param name como a matéria se chama nas receitas @param edge gume claro @param body corpo da forma */
    private record Matter(String name, int edge, int body) {}
    private static final Matter FIRE = new Matter("fogo", 0xFFE2A8, 0xE07A2C), ICE = new Matter("gelo", 0xF2FCFF, 0x8FC6E8), EARTH = new Matter("terra", 0xF0DCA6, 0x94744A),
            STORM = new Matter("raio", 0xF6EEFF, 0xA68CF0), STEAM = new Matter("vapor", 0xEAF2F2, 0xA9BCC2);
    private static final Matter[] OF = {FIRE, ICE, EARTH, STORM, STEAM};
    /** As matérias de cada manto, na ordem de {@code Ezran}. */
    private static final Matter[][] ROBE = {{FIRE}, {ICE}, {EARTH}, {STORM}, {FIRE, ICE}, {EARTH, FIRE}, {ICE, STORM}, {STORM, EARTH}, {FIRE, ICE, EARTH, STORM}};

    private EzranScenes() {}

    private static Matter of(double y) { return OF[(int) Math.clamp(Math.round(y), 0, OF.length - 1)]; }
    private static Matter[] robe(double y) { return ROBE[(int) Math.clamp(Math.round(y), 0, ROBE.length - 1)]; }
    /** Uma das matérias do manto, sorteada pela cena. */
    private static Matter one(double y, int id) { Matter[] r = robe(y); return r[Math.floorMod(id, r.length)]; }
    private static Vec3 turned(double a) { return new Vec3(Math.cos(a), 0, Math.sin(a)); }
    private static void play(String name, Vec3 at, Vec3 front, double k, double t, int id, Matter m) { Recipe.play("ezran_" + name, at, front, k, t, id, m.body, m.edge); }
    /** Uma vez por matéria do manto, cada uma virada para um lado. */
    private static void each(String name, Matter[] of, Vec3 at, double k, int id) { for (int i = 0; i < of.length; i++) play(name, at, turned(i * Math.PI * 2 / of.length), k, 0, id + i * 13, of[i]); }

    static void mark(Vfx.Mark m) {
        Vec3 at = m.at(1), d = m.at(4), f = Geo.flat(d);
        double k = Math.max(0.2, m.v()[7]);
        int id = m.id();
        Matter q = of(d.y);
        switch (m.n(0)) {
            case BossScene.ROBE -> each("manto", robe(k - 1), at, 1, id);
            case BossScene.TONGUE -> play("lingua", at, f, k, 0, id, FIRE);
            case BossScene.EMBER -> { // o que vem do alto ou do chão enquanto a marca conta; o prazo é do servidor
                double fuse = d.x > 1 ? d.x : 25;
                switch ((int) Math.round(d.y)) {
                    case 0 -> play("brasa_queda", at, f, k, fuse, id, FIRE);
                    case 1 -> play("monolito_queda", at, f, k, fuse, id, EARTH);
                    case 2 -> play("raio_aviso", at, f, k, fuse, id, STORM);
                    case 3 -> play("nevasca_queda", at, f, k, fuse, id, ICE);
                    default -> play("brota", at, f, k, fuse, id, of(d.y - 4));
                }
            }
            case BossScene.EMBER_FIST -> play("punho_brasa", at, f, k, 0, id, FIRE);
            case BossScene.SPIKES -> { if (k < 1) play("lasca", at, f.scale(-1), 1, 0, id, ICE); else play("espinhal", at, f, k, 0, id, ICE); }
            case BossScene.FROST -> play("geada", at, f, k, 0, id, ICE);
            case BossScene.MONOLITH -> play("monolito", at, f, k, 0, id, EARTH);
            case BossScene.QUAKE -> play("sismo", at, f, k, 0, id, EARTH);
            case BossScene.STONE_FIST -> play("punho_pedra", at, f, k, 0, id, EARTH);
            case BossScene.BOLT -> play("raio", at, f, k, 0, id, STORM);
            case BossScene.WIND_STEP -> play("passo", at, f, k, 0, id, STORM);
            case BossScene.PALM -> play("palma", at, f, k, 0, id, q);
            case BossScene.REPULSE -> { Matter[] r = robe(d.y); for (int i = 0; i < r.length; i++) play(r[i] == FIRE ? "repulsa_fogo" : "repulsa", at, turned(i * Math.PI * 2 / r.length), k, 0, id + i * 13, r[i]); }
            case BossScene.STEAM_CLOAK -> play("vapor", at, f, k, 0, id, STEAM);
            // 0.10.42 (061): o servidor manda a cena no tick do dano
            case BossScene.MAGMA -> play("magma", at, f, k, 0, id, FIRE);
            case BossScene.BLIZZARD -> play("nevasca_impacto", at, f, k, 0, id, ICE);
            case BossScene.BOULDER -> { if (d.y < -0.9) play("brasa_impacto", at, f, k, 0, id, FIRE); else play("rochedo", at, f, k, 0, id, STORM); }
            case BossScene.SUMMON -> play("invoca", at, f, k, 0, id, q);
            case BossScene.SAFE -> play("conjuncao_abrigo", at, f, k, 0, id, q);
            case BossScene.PILLAR -> play("conjuncao_coluna", at, f, k, 0, id, q);
            case BossScene.UNION -> {
                if (d.horizontalDistanceSqr() < 0.01) for (int i = 0; i < 4; i++) play("uniao_chamado", at, turned(Math.toRadians(135 + 90 * i)), k, 0, id + i * 13, OF[i]); // na entrada e na virada: não é golpe
                else play("conjuncao_" + q.name, at, f, k, 0, id, q);
            }
            case BossScene.WINGS -> play("voo", at, f, k, 0, id, STEAM);
            case BossScene.ARENA -> { Matter[] r = robe(k - 1); for (int i = 0; i < r.length; i++) play("arena_" + r[i].name, at, turned(i * 1.7), 1, 0, id + i * 13, r[i]); }
            case BossScene.GUST_WARN -> play("rajada_aviso", at, f, k, 0, id, q);
            case BossScene.GUST -> play("rajada_" + q.name, at, f, k, 0, id, q);
            case BossScene.GEYSER -> play("geiser_" + q.name, at, f, k, 0, id, q);
            // 0.10.50 (068): o despertar dos monólitos e os golpes de ritmo
            case BossScene.WAKE -> { com.ohm.client.cinema.BossStage.omen((int) k); play("desperta_" + q.name, at, f, k, 0, id, q); }
            case BossScene.AURA -> { com.ohm.client.cinema.BossStage.omen((int) k); play("aura_" + q.name, at, f, k, 0, id, q); }
            case BossScene.STREAM -> { com.ohm.client.cinema.BossStage.omen(4); play("fio_" + q.name, at, f, k, 0, id, q); }
            case BossScene.CORE -> { com.ohm.client.cinema.BossStage.omen(4); if (k > 1.5) play("nasce", at, f, 1, 0, id, STEAM); else for (int i = 0; i < 4; i++) play("nucleo_" + OF[i].name, at, turned(i * Math.PI / 2), 1, 0, id + i * 13, OF[i]); }
            case BossScene.BEAT -> { Matter o = one(d.y, id); play((d.x > 1.5 ? "compasso_longe" : "compasso_perto") + (o == FIRE ? "_fogo" : ""), at, f, k, 0, id, o); }
            case BossScene.WHEEL -> { int w = (int) Math.round(d.y); Matter o = one(w % 10, id); play((w / 10 % 2 == 0 ? "roda" : "roda_volta") + (w >= 20 ? "_quatro" : "") + (o == FIRE ? "_fogo" : ""), at, f, k, 0, id, o); }
            case BossScene.RETURN -> play("volta_" + q.name, at, f, k, 0, id, q);
            default -> { }
        }
    }

    // ------------------------------------------------------------------ o que há em volta
    /** Ticks entre um sinal e outro no mar em volta, e a que distância do meio eles nascem: fora da parede, sobre o reino ({@code yard/Reinos}). */
    private static final int CALM = 17;
    private static final double NEAR = 25, FAR = 34;

    /** 0.10.52: número do último preparo já desenhado, por corpo; e o rumo com que cada projétil foi visto. */
    private static final java.util.Map<net.minecraft.world.entity.Entity, Integer> armed = new java.util.WeakHashMap<>();
    private static final java.util.Map<net.minecraft.world.entity.Entity, Vec3> flying = new java.util.WeakHashMap<>();

    /** 0.10.52: a matéria se junta em volta dele enquanto arma. Nasce no cliente: não há pacote novo. */
    private static void charge(Ezran e) {
        int t = e.arming(), n = e.armingId() * 31 + 7 & 0x7FFFFFFF;
        if (t == 0) { Integer was = armed.remove(e); if (was != null) Stage.end(was); return; } // bateu, ou foi interrompido: nada fica juntando
        if (Integer.valueOf(n).equals(armed.put(e, n))) return;
        Matter m = OF[Math.clamp(e.armed(), 0, 3)];
        Recipe.play("ezran_carga_" + m.name, e.position(), Vec3.directionFromRotation(0, e.getYRot()), 1, t, n, m.body, m.edge, e);
    }

    /** 0.10.52: o rastro do que ele atira. Se foi aparado e deu meia-volta, o rastro vira com ele. */
    public static void flight(com.ohm.entity.Orbe o) {
        Vec3 v = o.getDeltaMovement(), was = flying.get(o);
        if (v.horizontalDistanceSqr() < 1e-3 || was != null && was.dot(v) > 0) return;
        flying.put(o, v);
        int id = o.getId() * 197 + 7;
        if (was != null) Stage.end(id);
        Matter m = o.rock() ? STORM : ICE;
        Recipe.play(o.rock() ? "ezran_rochedo_voo" : "ezran_lanca_voo", o.position(), v, 1, 0, id, m.body, m.edge, o, o.getBbHeight() / 2);
    }

    /** 0.10.45: a cada tick, enquanto a arena é dele: o mar em volta continua vivo com a matéria do manto. Só desenho, nada fere. */
    public static void ambient(Ezran e) {
        if (e.isAlive()) charge(e);
        Vec3 c = e.hearth();
        if (c == null || !e.isAlive() || e.tickCount % CALM != 0) return;
        Matter[] r = robe(e.robe());
        int id = e.getId() * 31 + e.tickCount;
        double a = Geo.rnd(id, 1) * Math.PI * 2, far = NEAR + (FAR - NEAR) * Geo.rnd(id, 2);
        play("longe_" + r[(int) (Geo.rnd(id, 3) * r.length)].name, c.add(Math.cos(a) * far, 0, Math.sin(a) * far), turned(a), 1, 0, id, r[0]);
    }
}
