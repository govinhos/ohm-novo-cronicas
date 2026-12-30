package com.ohm.combat;

import com.ohm.OhmMod;
import com.ohm.net.Payloads;
import com.ohm.progress.Arts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 0.10.4 (doc 026, Arsenal): o que cada arma física fez, dito pelo servidor. O desenho em malha é de
 * {@code client/render/WeaponMarks}, com o perfil de cada arma. A fita do golpe nasce da pose do corpo no cliente; daqui saem o
 * ramo e o preparo dela ({@link #SWING}), o contato decidido ({@link #HIT}) e as formas no chão e no ar. Nada aqui fere.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class WeaponFx {
    /** Dados de cada tipo, na ordem em que viajam. "tipo de golpe": 0 básico, 1 G, 2 F, 3 G com Energia. */
    public static final int
            SWING = 0,   // quem, tipo de golpe, ramo, cargas (0 a 3) ou lado, Aethr ativo
            HIT = 1,     // lugar xyz, direção xyz, força (0 a 2), quem bateu, quem levou, tick em que o golpe começou, matéria (creature/Matter), derrubou
            CUT = 2,     // olho xyz, direção xyz, alcance, amplificado
            SLAM = 3,    // chão xyz, raio do choque, raio do eco, ticks até o eco, quem bateu
            ECHO = 4,    // chão xyz, raio
            THRUST = 5,  // saída xyz, fim xyz, alcance cheio
            RAY = 6,     // saída xyz, fim xyz, central
            ARC = 7,     // centro xyz, frente xyz, raio, meio ângulo, ticks até voltar, ticks da volta
            CIRCLE = 8,  // centro xyz, raio, ticks de vida
            GUARD = 9,   // quem, ticks de vida
            BAND = 10,   // chão xyz, frente xyz, comprimento, meia largura, ticks de vida
            RING = 11,   // quem, frente xyz, raio, raio fraco
            PRESS = 12,  // lugar xyz, frente xyz, completo
            CONE = 13,   // centro xyz, frente xyz, raio, meio ângulo
            DOME = 14,   // chão xyz, raio, ticks de vida, uma só
            BLOCK = 15,  // lugar xyz, protegidos já gastos
            LINK = 16,   // a xyz, b xyz
            CROSS = 17,  // lugar xyz, frente xyz
            RIVET = 18,  // quem, ticks (0 apaga)
            STEP = 19,   // quem, direção xyz (recuo ou desvio do F)
            AXIS = 20,   // Aethr 1: quem, 0 preparo, 1 dobra; lugar xyz; ticks
            WEIGHT = 21, // Aethr 2: quem, 0 leve, 1 devolvido, 2 fim; ticks
            ANCHOR = 22, // Aethr 3: quem, lugar xyz, ticks
            RETURN = 23, // Aethr 3: a xyz, b xyz
            DRAW = 24,   // arco: quem, tensão 0 a 1, com G
            SHOT = 25,   // flecha solta: ponta xyz, direção xyz, tensão, com G
            SPLIT = 26,  // Fenda na Casca: lugar xyz, direção xyz, abriu
            NODE = 27,   // aperfeiçoamento: lugar xyz
            END = 28,    // apaga o desenho com este número
            FLY = 29,    // flecha: lugar xyz, velocidade xyz por tick, queda por tick, ticks de vida, tensão, com G, voando (0: cravada)
            // 0.10.5: Manifestações. "poder" é o ordinal de Powers.Power; o ramo da mensagem leva a habilidade
            FORM = 30,   // poder, forma (Powers.Shape), lugar xyz, frente xyz, a, b, ato, ticks
            BODY = 31,   // quem, poder, parte (PowerShapes.body), ticks, extra
            THREAD = 32, // poder, a xyz, b xyz, ticks
            FRONT = 33,  // chão xyz, frente xyz, meia largura, ticks
            SOURCE = 34, // 0 calor, 1 água; lugar xyz; ticks
            TRAIL = 35,  // 0.10.6: poder, habilidade, fase, quem, lugar xyz, outro xyz, medida, ticks (TrailShapes)
            PACT = 36,   // reação de grupo: qual, lugar xyz, frente xyz, ticks
            REPLY = 37,  // 0.10.8: a resposta do corpo atingido: lugar xyz, frente xyz, 1 cedeu só na postura, 2 postura quebrada, 3 imune
            ART = 38,    // 0.10.14: técnica no estilo novo: quem, lugar xyz, frente xyz, fase (0 preparo, 1 contato, 2 resposta), ticks, alcance, Energia
            LAND = 39,   // 0.10.15: fim da queda com a arma: chão xyz, frente xyz, força (0 a 1)
            REACT = 40,  // o corpo atingido cede: quem, direção do golpe xyz, força, 0 leve, 1 couraçado, 2 chefe, maneira (Aerial.manner), quem bateu ou −1
            SHUNPO = 41, // 0.10.16: deslocamento até o alvo no ar: quem, poder, origem xyz, destino xyz, alvo
            POWER = 42,  // 0.10.23: contato de um poder, só para quem o usou: quem, matéria (0 Aethr, 1 fogo, 2 água, 3 terra, 4 ar, 5 Nhar), peso (0 a 2), lugar xyz, frente xyz
            JAVELIN = 43, // 0.10.24: a lança arremessada: fase (combat/Javelin), quem, lugar xyz, direção ou velocidade xyz, queda por tick, alvo ou −1, ticks
            CLASH = 44,  // 0.10.25: aparo azul perfeito: quem, inimigo, lugar xyz, do inimigo para quem defendeu xyz, recuo x e z, peso (0 do meio, 1 cheio, 2 forte), lado, quantos seguidos, matéria do inimigo
            BOSS = 45,   // 0.10.26: cena de chefe: qual (client/vfx/BossScenes), lugar xyz, direção xyz, tamanho
            ENCORE = 46, // 0.10.33: o segundo tempo do G (combat/Encore): quem, lugar xyz, frente xyz, fase, ticks, alcance, ato, outro lugar xyz
            CHANT = 47,  // 0.10.35: forma grande dos golpes de catalisador (client/vfx/SpellScenes): quem, lugar xyz, frente xyz, qual, medida, quantos, outro lugar xyz
            SIP = 48,    // 0.10.36: alguém bebe a poção (client/render/Flask): quem, ticks do gole, 0 bebendo ou 1 interrompido
            SLIP = 49,   // 0.10.37: esquiva na hora certa (client/vfx/Grand, client/render/Shunpo): quem, lugar xyz, frente xyz
            BREACH = 50, // 0.10.51: brecha aberta (combat/Breach): quem, inimigo, lugar xyz, do jogador para o inimigo xyz, fase, matéria do inimigo
            LAST = BREACH;

    private static final double RANGE = 48;

    /** Último tick em que cada jogador fez soar um contato: um por batida, sem calar o golpe de quem luta ao lado (0.10.19). */
    private static final java.util.Map<ServerPlayer, Integer> heard = new java.util.WeakHashMap<>();

    private WeaponFx() {}

    static int look(Arms.Profile arm) { return arm == null ? -1 : Arms.ALL.indexOf(arm); }

    /** @param who arma de quem faz: o cliente escolhe matéria, cor e forma por ela */
    static int send(ServerLevel lvl, Vec3 at, int kind, Arms.Profile arm, int way, Object... data) {
        int id = SpellFx.next();
        mark(lvl, at, kind, arm, way, id, data);
        return id;
    }

    /** Com número próprio: o desenho novo substitui o anterior de quem o fez, ou se soma a outro já no mundo. */
    static void mark(ServerLevel lvl, Vec3 at, int kind, Arms.Profile arm, int way, int id, Object... data) {
        PacketDistributor.sendToPlayersNear(lvl, null, at.x, at.y, at.z, RANGE, pack(kind, arm, way, id, data));
    }

    /** Aviso que só interessa a um jogador. */
    static void tell(ServerPlayer sp, int kind, Arms.Profile arm, int way, Object... data) { PacketDistributor.sendToPlayer(sp, pack(kind, arm, way, SpellFx.next(), data)); }

    private static Payloads.State pack(int kind, Arms.Profile arm, int way, int id, Object... data) {
        CompoundTag t = new CompoundTag();
        t.putInt("k", kind);
        t.putInt("i", id);
        t.putInt("a", look(arm));
        t.putInt("w", way);
        t.putIntArray("v", SpellFx.bits(data));
        return new Payloads.State("arma", t);
    }

    /** O frasco na mão de quem bebe. Um por pessoa: o aviso de interrupção toma o lugar do gole. */
    public static void sip(ServerPlayer sp, int ticks, boolean dropped) { mark(sp.serverLevel(), sp.position(), SIP, null, 0, -2_000_000 - sp.getId(), sp.getId(), ticks, dropped ? 1 : 0); }

    static void end(ServerLevel lvl, Vec3 at, int id) { mark(lvl, at, END, null, 0, id); }

    /** 0.10.26: o que um chefe deixa no mundo; o aviso e a área continuam sendo do sinal. */
    public static void boss(ServerLevel lvl, int what, Vec3 at, Vec3 way, double size) { send(lvl, at, BOSS, null, 0, what, at, way, size); }

    /** Começo confirmado de um golpe: o corpo já toca a animação, e a fita precisa saber o ramo dela. */
    public static void swing(ServerPlayer sp, Arms.Profile arm, int act, int extra) {
        if (arm == null) return;
        if (act == 0) Manifest.swung(sp);
        send(sp.serverLevel(), sp.position(), SWING, arm, Arts.shape(sp, arm.family()), sp.getId(), act, Arts.shape(sp, arm.family()), extra, Manifest.shape(sp));
    }

    /** Rebite: moldura acesa na arma até o próximo golpe direto. */
    public static void rivet(ServerPlayer sp, int ticks) { mark(sp.serverLevel(), sp.position(), RIVET, Arms.of(sp.getMainHandItem()), 0, ticks > 0 ? -1 - sp.getId() : SpellFx.next(), sp.getId(), ticks); }

    public static void unrivet(ServerPlayer sp) { end(sp.serverLevel(), sp.position(), -1 - sp.getId()); }

    /** Aperfeiçoamento do fim do ramo: só quando o benefício aconteceu. */
    static void node(ServerPlayer sp, Vec3 at) { send(sp.serverLevel(), at, NODE, Arms.of(sp.getMainHandItem()), 0, at); }

    /** Um contato que feriu. A magia tem o próprio ({@link SpellFx}). */
    @SubscribeEvent
    public static void hurt(LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0 || !(event.getSource().getDirectEntity() instanceof ServerPlayer sp)) return;
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (arm == null || Spells.wields(arm) || Bow.landing()) return; // a flecha manda o próprio contato
        LivingEntity e = event.getEntity();
        Vec3 eye = sp.getEyePosition().add(0, -0.35, 0), mid = e.getBoundingBox().getCenter(), way = mid.subtract(eye);
        Vec3 at = e.getBoundingBox().clip(eye, mid).orElse(mid);
        way = way.lengthSqr() < 1e-6 ? sp.getLookAngle() : way.normalize();
        com.ohm.creature.Matter made = com.ohm.creature.Matter.of(e);
        boolean first = heard.getOrDefault(sp, -1) != sp.tickCount;
        String own = Sample.touch(sp);
        if (own != null) {
            if (first && !own.isEmpty() && made.voice != null) sp.serverLevel().playSound(null, at.x, at.y, at.z, com.ohm.registry.OhmSounds.extra(made.voice), net.minecraft.sounds.SoundSource.PLAYERS, (arm.great() ? 0.75f : 0.5f) * (made == com.ohm.creature.Matter.FLESH ? 0.7f : 1),
                    (made == com.ohm.creature.Matter.ARMOR ? 1.22f : 1) * (0.94f + sp.getRandom().nextFloat() * 0.12f));
            if (first && !own.isEmpty()) sp.serverLevel().playSound(null, at.x, at.y, at.z, com.ohm.registry.OhmSounds.extra(own), net.minecraft.sounds.SoundSource.PLAYERS, arm.great() ? 1f : 0.8f, 0.96f + sp.getRandom().nextFloat() * 0.08f);
            heard.put(sp, sp.tickCount);
        } else if (arm.great() && first) { // um corpo por batida, por mais inimigos que ela pegue
            heard.put(sp, sp.tickCount);
            sp.serverLevel().playSound(null, at.x, at.y, at.z, com.ohm.registry.OhmSounds.extra(arm.art() == Arms.Art.ANEL_MUDO ? "foice_prende" : "colosso_peso"), net.minecraft.sounds.SoundSource.PLAYERS, Technique.striking(sp) ? 1f : 0.75f, 1f); // a foice prende e puxa, não esmaga
        }
        send(sp.serverLevel(), at, HIT, arm, Arts.shape(sp, arm.family()), at, way, Technique.striking(sp) ? 2 : Vigor.finished(sp) ? 1 : 0, sp.getId(), e.getId(), Sample.owns(sp) ? Sample.struckAt(sp) : sp.tickCount, made.ordinal(), e.isDeadOrDying() ? 1 : 0);
    }
}
