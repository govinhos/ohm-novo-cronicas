package com.ohm.combat;

import com.ohm.equip.Fittings;
import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.compat.EpicFightServer;
import com.ohm.entity.Devorador;
import com.ohm.entity.Manso;
import com.ohm.entity.Morador;
import com.ohm.entity.Survivor;
import com.ohm.mount.Bruma;
import com.ohm.net.Payloads;
import com.ohm.progress.Arts;
import com.ohm.progress.Family;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Magias dos três instrumentos (doc 024, 02-Caminhos): cajado (Prisma), grimório (Entrelinhas) e foco (Abrigo). A forma do
 * feitiço é da inscrição do instrumento e o viajante só fornece a {@link Energy}; a Manifestação pessoal continua em Elar (Q06).
 *
 * <p><b>Ataque básico.</b> É a cadeia de golpes do próprio instrumento: o Epic Fight cuida do clique e do ritmo, a Energia paga
 * ({@link #BASIC}; o vigor do corpo não entra na conta, doc 025 §5), e
 * {@link #swing} é chamado quando a animação começa. O feitiço sai quando a animação chega ao contato ({@link #CONTACT}); se
 * ela for interrompida antes, nada sai. A batida do objeto em si não fere ({@link #mute}).</p>
 *
 * <p><b>G.</b> Prisma e Entrelinhas têm dois tempos: apertar começa a mirar e soltar conjura ({@link #key}). O Abrigo sai ao
 * apertar. A Energia é cobrada ao conjurar e volta se o gesto for desfeito antes do efeito.</p>
 *
 * <p>O que fica no mundo (folha em voo, selo, linha, círculo) é um {@link Mark}: some quando o dono morre, sai da sala, do
 * mundo ou do jogo. Cores: marfim, violeta e latão claro; azul, vermelho e âmbar são dos golpes inimigos.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Spells {
    // ------------------------------------------------------------------ números (valores de partida; ajuste depois do jogo)
    /** Cajado: faísca e Prisma. */
    public static final double SPARK_REACH = 10, PRISM_LENGTH = 14, PRISM_AT = 6;
    public static final float SPARK = 4f, PRISM = 9f;
    /** Tick da mira em que o prisma se fixa, e quanto tempo há depois disso antes de o raio sair sozinho. */
    public static final int PRISM_FIX = 4, PRISM_AIM = 12;
    /** Grimório: folha e Entrelinhas. */
    public static final double PAGE_REACH = 8, SEAL_REACH = 8;
    public static final float PAGE = 4f, SEAL = 5f, SEAL_POSTURE = 34f;
    public static final int SEAL_ARM = 8, SEAL_LIFE = 100, SEAL_HOLD = 20, SEAL_AIM = 60;
    /** Foco: toque de sino e Abrigo. */
    public static final double BELL_REACH = 4.5, BELL_CONE = 0.6, SHELTER_RADIUS = 3;
    public static final float BELL = 3.5f, SHELTER_KEEP = 0.7f, SHELTER_VIGOR = 5;
    public static final int SHELTER_LIFE = 80, WARD_LIFE = 60;
    /** Energia de cada ataque básico e do golpe de apoio. O G está em {@link Arms.Art#energy}. */
    public static final int BASIC = 3, AID = 6;
    /** Modelo B da Arena (027): vigor no lugar da Energia, só para cajado e grimório. Básico, apoio, Prisma e Entrelinhas. */
    public static final int BODY_BASIC = 4, BODY_AID = 7, BODY_PRISM = 20, BODY_SEAL = 18;
    /** Ticks entre as folhas do selo se erguerem e se encontrarem: é aí que ferem. */
    public static final int SEAL_SHUT = 3;

    /** Instante do contato de cada golpe básico, em segundos da animação. Mudou em tools/anim/feiticos.py, mude aqui. */
    private static final Map<String, Float> CONTACT = Map.ofEntries(
            Map.entry("cajado_vidro_1", 0.22f), Map.entry("cajado_vidro_2", 0.24f), Map.entry("cajado_vidro_3", 0.34f),
            Map.entry("cajado_vidro_corrida", 0.28f), Map.entry("cajado_vidro_ar", 0.26f),
            Map.entry("grimorio_margens_1", 0.20f), Map.entry("grimorio_margens_2", 0.22f), Map.entry("grimorio_margens_3", 0.32f),
            Map.entry("grimorio_margens_corrida", 0.26f), Map.entry("grimorio_margens_ar", 0.26f),
            Map.entry("foco_lanterna_1", 0.20f), Map.entry("foco_lanterna_2", 0.22f), Map.entry("foco_lanterna_3", 0.32f),
            Map.entry("foco_lanterna_corrida", 0.26f), Map.entry("foco_lanterna_ar", 0.26f));
    /** Ticks até o efeito e até o corpo ficar livre, contados do gesto que conjura (ligação + contato no gerador). */
    private static final int PRISM_HIT = 4, PRISM_FREE = 9, SEAL_HIT = 4, SEAL_FREE = 11, SHELTER_HIT = 10, SHELTER_FREE = 15;

    private static final DustParticleOptions BRASS = dust(0xE6D3A0, 1.1f);
    private static final ResourceLocation STEP = OhmMod.id("feitico_passo"), AIMING = OhmMod.id("feitico_mira");

    private static DustParticleOptions dust(int c, float size) {
        return new DustParticleOptions(new Vector3f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f), size);
    }

    /** Pedaço de folha. Criado na hora: esta classe carrega antes de os itens estarem prontos. */
    private static ParticleOptions leaf() { return new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.PAPER)); }

    private Spells() {}

    /** Esquece a recarga ({@link Fresh}). Verdadeiro se havia alguma guardada. */
    static boolean fresh(ServerPlayer sp) { return readyAt.remove(sp.getUUID()) != null; }

    // ------------------------------------------------------------------ o que um encaixe ou um nó pode mudar
    /** Energia do G deste instrumento (0: não é catalisador). */
    public static int cost(ItemStack s) { Arms.Profile p = Arms.of(s); return p == null ? 0 : p.art().energy() + (p.art().energy() > 0 && Fittings.has(s, Fittings.Fit.LENTE) ? 3 : 0); }
    /** Caminho total do Prisma, em blocos. */
    public static double prismLength(ItemStack s) { return PRISM_LENGTH; }
    public static double shelterRadius(ItemStack s) { return SHELTER_RADIUS + (Fittings.has(s, Fittings.Fit.BRONZE) ? 1 : 0); }
    public static int shelterTicks(ItemStack s) { return SHELTER_LIFE - (Fittings.has(s, Fittings.Fit.BRONZE) ? 20 : 0); }

    /** Este instrumento é pago com o corpo agora? O Foco segue a regra dele nos dois modelos. */
    static boolean body(ServerPlayer sp, Arms.Profile arm) { return arm != null && (arm.art() == Arms.Art.PRISMA || arm.art() == Arms.Art.ENTRELINHAS) && com.ohm.yard.Lab.bodyPays(sp); }
    private static int bodyCost(ServerPlayer sp, Arms.Profile arm) { return (arm.art() == Arms.Art.PRISMA ? BODY_PRISM : BODY_SEAL) + cost(sp.getMainHandItem()) - arm.art().energy(); }
    private static boolean has(ServerPlayer sp, Arms.Profile arm, int energy, int vigor) {
        if (!body(sp, arm)) return Energy.get(sp) >= energy;
        float v = EpicFightServer.stamina100(sp);
        return v < 0 || v >= vigor;
    }
    /** Cobra no recurso do modelo em vigor. Falso, sem cobrar, quando falta. */
    static boolean charge(ServerPlayer sp, Arms.Profile arm, int energy, int vigor) {
        if (!has(sp, arm, energy, vigor)) return false;
        if (!body(sp, arm)) return Energy.pay(sp, energy);
        Vigor.spend(sp, vigor);
        return true;
    }
    /** O G deste catalisador pode ser pago agora? E a cobrança dele sem o gesto (Página de Outro Fim). */
    static boolean affords(ServerPlayer sp, Arms.Profile arm) { return has(sp, arm, cost(sp.getMainHandItem()), arm.art() == Arms.Art.ABRIGO ? 0 : bodyCost(sp, arm)); }
    static void prepay(ServerPlayer sp, Arms.Profile arm) { charge(sp, arm, cost(sp.getMainHandItem()), arm.art() == Arms.Art.ABRIGO ? 0 : bodyCost(sp, arm)); }

    /** Diz qual recurso faltou. */
    static void lack(ServerPlayer sp, Arms.Profile arm) {
        Journey.say(sp, 1, "", body(sp, arm) ? "ohm.dica.sem_vigor" : "ohm.dica.feitico.sem_energia");
        com.ohm.yard.Report.refused(sp);
    }

    // Bifurcações da maestria (progress/Node): 1 é o ramo da esquerda, 2 o da direita.
    private static double sealRadius(ServerPlayer sp) { return Numbers.SEAL[Arts.way(sp, Family.GRIMORIO)]; }

    /** A arma conjura (cajado, grimório ou foco)? */
    public static boolean wields(Arms.Profile p) { return p != null && p.art().energy() > 0; }

    private static int now(ServerPlayer sp) { return sp.server.getTickCount(); }

    // ------------------------------------------------------------------ mira
    private static final Map<UUID, Vec3> aims = new HashMap<>();

    /**
     * Direção do olho ao ponto que está sob a mira da tela. A câmera fica no ombro, então o olhar do corpo passa ao lado do
     * alvo; só o cliente sabe onde a mira pousa. Vem em um inteiro: guinada nos 16 bits altos, inclinação nos baixos.
     */
    public static void aim(ServerPlayer sp, int packed) {
        aims.put(sp.getUUID(), Vec3.directionFromRotation((packed & 0xFFFF) * 180f / 65535f - 90f, (packed >>> 16) * 360f / 65536f - 180f));
    }

    /** O inverso de {@link #aim}, para o cliente. */
    public static int pack(Vec3 dir) {
        double yaw = Math.toDegrees(Math.atan2(-dir.x, dir.z)), pitch = -Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, dir.y))));
        return ((int) Math.round((yaw + 180) * 65536 / 360) & 0xFFFF) << 16 | (int) Math.round((pitch + 90) * 65535 / 180) & 0xFFFF;
    }

    /** A mira do cliente só vale perto do olhar que o servidor conhece. */
    static Vec3 dir(ServerPlayer sp) {
        Vec3 look = sp.getLookAngle(), a = aims.get(sp.getUUID());
        return a != null && a.dot(look) > 0.5 ? a : look;
    }

    private static Vec3 flat(Vec3 v) { return new Vec3(v.x, 0, v.z); }
    private static Vec3 heading(ServerPlayer sp) { return Vec3.directionFromRotation(0, sp.getYRot()); }
    static Vec3 right(Vec3 d) { Vec3 r = new Vec3(-d.z, 0, d.x); return r.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : r.normalize(); }
    /** De onde a luz sai: a ponta do instrumento, à frente e à direita dos olhos. */
    static Vec3 tip(ServerPlayer sp, Vec3 d) { return sp.getEyePosition().add(d.scale(0.9)).add(right(d).scale(0.3)).add(0, -0.2, 0); }

    // ------------------------------------------------------------------ ataque básico
    private record Swing(Object anim, int start, Arms.Profile arm, int idx, float contact) {}
    private static final Map<UUID, Swing> swings = new HashMap<>();

    /** Começou um golpe da cadeia. Sem Energia nada sai, e a batida do objeto também não fere. Chamado por {@link Vigor}. */
    static void swing(ServerPlayer sp, Object anim, int idx) {
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (!wields(arm)) return;
        Cast c = casts.get(sp.getUUID());
        if (c != null && c.fired >= 0) return; // o gesto do G já saiu: o clique não solta outro feitiço por cima
        if (c != null) drop(sp);               // atacar desfaz a mira, sem custo
        if (!has(sp, arm, BASIC, BODY_BASIC)) { empty(sp); return; }
        String name = String.valueOf(anim).toLowerCase(java.util.Locale.ROOT);
        for (var e : CONTACT.entrySet()) if (name.contains(e.getKey())) {
            if (SpellChain.owns(sp)) { swings.remove(sp.getUUID()); return; } // 0.10.35: no novo combate o clique chega direto a SpellChain
            SpellChain.forget(sp, false);
            swings.put(sp.getUUID(), new Swing(anim, now(sp), arm, idx, e.getValue()));
            return;
        }
    }

    /** Sem Energia: avisa e estala seco. Nada é gasto. */
    static void empty(ServerPlayer sp) {
        lack(sp, Arms.of(sp.getMainHandItem()));
        sound(sp.serverLevel(), sp.position(), SoundEvents.AMETHYST_BLOCK_HIT, 0.6f, 0.6f);
    }

    /** A batida do cajado, do livro ou do sino não é o ataque: quem fere é o feitiço. */
    static boolean mute(ServerPlayer sp) { if (!com.ohm.compat.Compat.epicFight() || !Field.allowed(sp)) return false; Arms.Profile p = Arms.of(sp.getMainHandItem()); return wields(p) || Bow.wields(p); }

    private static void swingTick(ServerPlayer sp) {
        Swing s = swings.get(sp.getUUID());
        if (s == null) return;
        if (EpicFightServer.animation(sp) != s.anim || !s.arm.is(sp.getMainHandItem()) || !sp.isAlive()) { swings.remove(sp.getUUID()); return; } // interrompido
        float at = EpicFightServer.elapsed(sp);
        if (at >= 0 ? at < s.contact : now(sp) - s.start < Math.round(s.contact * 20)) return;
        swings.remove(sp.getUUID());
        if (!charge(sp, s.arm, BASIC, BODY_BASIC)) { empty(sp); return; }
        com.ohm.yard.Report.cast(sp);
        if (Clash.take(sp)) { reply(sp, s.arm); return; } // 0.10.25: na abertura de um aparo o mesmo golpe responde
        switch (s.arm.art()) {
            case PRISMA -> spark(sp, s);
            case ENTRELINHAS -> page(sp, s);
            case ABRIGO -> toll(sp, s);
            default -> { }
        }
    }

    /** Há com que pagar um golpe comum? */
    static boolean pays(ServerPlayer sp, Arms.Profile arm) { return has(sp, arm, BASIC, BODY_BASIC); }

    /** O contato chegou: cobra o golpe comum. Falso se não há o que fazer: faltou Energia, ou o golpe virou resposta a um aparo. */
    static boolean pay(ServerPlayer sp, Arms.Profile arm) {
        if (!charge(sp, arm, BASIC, BODY_BASIC)) { empty(sp); return false; }
        com.ohm.yard.Report.cast(sp);
        if (!Clash.take(sp)) return true;
        reply(sp, arm);
        return false;
    }

    /** A troca trouxe o instrumento na abertura de um aparo: ele responde ao entrar, pelo preço de um golpe comum. */
    static boolean answer(ServerPlayer sp, Arms.Profile arm) {
        if (!charge(sp, arm, BASIC, BODY_BASIC)) { empty(sp); return false; }
        EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + (arm.art() == Arms.Art.PRISMA ? "cajado_vidro" : arm.art() == Arms.Art.ENTRELINHAS ? "grimorio_margens" : "foco_lanterna") + "_novo_resposta");
        return true;
    }

    /**
     * Resposta ao aparo (0.10.25). Cajado e sino soltam uma onda curta que afasta quem está à frente; o grimório devolve a pancada a quem a deu, numa margem só.
     * Vale mais do que o golpe comum em postura, não em alcance.
     */
    static void reply(ServerPlayer sp, Arms.Profile arm) {
        ServerLevel lvl = sp.serverLevel();
        Vec3 h = flat(dir(sp)).lengthSqr() < 1e-4 ? heading(sp) : flat(dir(sp)).normalize(), c = sp.position().add(0, 1.1, 0);
        if (arm.art() == Arms.Art.ENTRELINHAS) {
            LivingEntity own = Clash.foe(sp); // 0.10.27: a pancada volta para quem a deu, mesmo com outro inimigo mais perto
            LivingEntity e = own != null && own.distanceTo(sp) - own.getBbWidth() / 2 <= PAGE_REACH + 3 && sp.hasLineOfSight(own) ? own : near(sp, sp.position(), PAGE_REACH).stream().filter(x -> x.isAlive() && sp.hasLineOfSight(x) && flat(x.position().subtract(sp.position())).normalize().dot(h) > 0.5)
                    .min(Comparator.comparingDouble(x -> x.distanceToSqr(sp))).orElse(null);
            if (e == null) { sound(lvl, c, OhmSounds.spell("folha_solta"), 0.7f, 1); return; }
            Vec3 on = touch(e, sp.getEyePosition(), e.getBoundingBox().getCenter());
            SpellFx.send(lvl, on, SpellFx.CUT, SpellFx.next(), on, 1.25);
            sound(lvl, on, OhmSounds.spell("folha_corte"), 1f, 0.82f);
            wound(sp, e, PAGE * 1.7f, arm.posture() * 1.8f, h, 0.15);
            Manifest.touch(sp, on, e);
            return;
        }
        LivingEntity own = Clash.foe(sp);
        double reach = own == null ? 3.4 : net.minecraft.util.Mth.clamp(flat(own.position().subtract(sp.position())).length() - own.getBbWidth() / 2 + 0.4, 3.4, 6.5), half = 0.45; // o recuo maior não deixa a onda curta
        WeaponFx.send(lvl, c, WeaponFx.CONE, arm, Arts.way(sp, arm.family()), c, h, reach, Math.acos(half));
        sound(lvl, c, arm.art() == Arms.Art.PRISMA ? OhmSounds.spell("prisma_dissipa") : SoundEvents.BELL_BLOCK, 0.9f, arm.art() == Arms.Art.PRISMA ? 0.8f : 1.05f);
        for (LivingEntity e : near(sp, sp.position(), reach + 1)) {
            Vec3 to = flat(e.position().subtract(sp.position()));
            double gap = to.length() - e.getBbWidth() / 2;
            if (gap > reach || Math.abs(e.getY() - sp.getY()) > 2.5 || gap > 0.5 && to.normalize().dot(h) < half || !sp.hasLineOfSight(e)) continue;
            wound(sp, e, SPARK * 1.35f, arm.posture() * 1.9f, h, 0.55);
        }
    }

    /** Faísca de vidro: linha reta até o primeiro alvo ou a primeira parede. */
    private static void spark(ServerPlayer sp, Swing s) {
        ServerLevel lvl = sp.serverLevel();
        Vec3 d = dir(sp), eye = sp.getEyePosition(), end = wall(sp, eye, eye.add(d.scale(SPARK_REACH)));
        List<LivingEntity> hit = along(sp, eye, end, 0.3);
        LivingEntity second = hit.size() > 1 && Arts.way(sp, Family.CAJADO) == 2 ? hit.get(1) : null; // a faísca atravessa o primeiro
        if (second != null) end = eye.add(d.scale(Math.max(0.6, second.getBoundingBox().getCenter().subtract(eye).dot(d))));
        else if (!hit.isEmpty()) end = eye.add(d.scale(Math.max(0.6, hit.get(0).getBoundingBox().getCenter().subtract(eye).dot(d))));
        SpellFx.send(lvl, end, SpellFx.SPARK, SpellFx.next(), tip(sp, d), end, hit.isEmpty() ? 0 : 1);
        Aethr.beam(sp, end);
        sound(lvl, eye, OhmSounds.spell("faisca"), 0.9f, 0.94f + s.idx * 0.08f);
        if (hit.isEmpty()) { SpellFx.send(lvl, end, SpellFx.FADE, SpellFx.next(), end, 0); Manifest.touch(sp, end, null); return; }
        if (!Manifest.waits(sp)) {
            sound(lvl, end, OhmSounds.spell("faisca_contato"), 1f, 0.96f + s.idx * 0.06f);
            glass(lvl, hit.get(0), end, 0.7);
        }
        int bond = Bond.charge(sp);
        boolean in = wound(sp, hit.get(0), SPARK, s.arm.posture(), d, 0.12);
        if (second != null) { glass(lvl, second, second.getBoundingBox().getCenter(), 0.5); wound(sp, second, SPARK * 0.5f, s.arm.posture() * 0.5f, d, 0); }
        Manifest.touch(sp, touch(hit.get(0), eye, eye.add(d.scale(SPARK_REACH))), hit.get(0));
        if (in) Bond.hit(sp, hit.get(0), bond);
    }

    /** Ponto de Retorno com o cajado: o último feixe sai de novo, do lugar da volta até onde ele tinha parado. O gesto não tem som próprio. */
    static void again(ServerPlayer sp, Vec3 to) {
        Vec3 eye = sp.getEyePosition(), way = to.subtract(eye);
        if (way.lengthSqr() < 0.25) return;
        Vec3 d = way.normalize(), end = wall(sp, eye, eye.add(d.scale(Math.min(PRISM_LENGTH, way.length() + 0.5))));
        List<LivingEntity> hit = along(sp, eye, end, 0.3);
        SpellFx.send(sp.serverLevel(), end, SpellFx.SPARK, SpellFx.next(), tip(sp, d), end, hit.isEmpty() ? 0 : 1);
        for (LivingEntity e : hit) { glass(sp.serverLevel(), e, touch(e, eye, end), 0.7); wound(sp, e, SPARK, 8f, d, 0); }
    }

    /** Página cortante: a folha sai de um lado, faz um arco curto e volta à linha da mira no fim do alcance. */
    private static void page(ServerPlayer sp, Swing s) {
        Vec3 d = dir(sp), from = sp.getEyePosition().add(d.scale(0.5)).add(0, -0.25, 0), side = right(d).scale(s.idx % 2 == 0 ? -0.6 : 0.6);
        int id = SpellFx.next(), bond = Bond.charge(sp); // a folha leva a carga com que saiu
        sound(sp.serverLevel(), from, OhmSounds.spell("folha"), 0.9f, 0.96f + s.idx * 0.07f);
        SpellFx.send(sp.serverLevel(), from, SpellFx.PAGE, id, from, d, side, PAGE_REACH - 0.5, 6);
        marks.add(new Mark(sp, 6) {
            Vec3 at(double k) { return from.add(d.scale((PAGE_REACH - 0.5) * k)).add(side.scale(Math.sin(Math.PI * k))); }
            @Override boolean tick(ServerPlayer own, int age) {
                Vec3 a = at(age / 6.0), b = at((age + 1) / 6.0), c = wall(own, a, b);
                List<LivingEntity> hit = along(own, a, c, 0.45);
                if (!hit.isEmpty()) {
                    LivingEntity e = hit.get(0);
                    Vec3 on = touch(e, a, c);
                    SpellFx.send(level, on, SpellFx.END, id);
                    if (!Manifest.waits(own)) {
                        SpellFx.send(level, on, SpellFx.CUT, SpellFx.next(), on, 0.75);
                        sound(level, on, OhmSounds.spell("folha_corte"), 1f, 0.96f + s.idx * 0.06f);
                    }
                    boolean in = wound(own, e, PAGE, s.arm.posture(), d, 0.12);
                    Manifest.touch(own, on, e);
                    if (in) Bond.hit(own, e, bond);
                    return false;
                }
                if (c.distanceToSqr(b) < 1e-4 && age < 5) return true;
                SpellFx.send(level, c, SpellFx.END, id); // parede ou fim do alcance: a folha se desfaz
                SpellFx.send(level, c, SpellFx.FADE, SpellFx.next(), c, 1);
                sound(level, c, OhmSounds.spell("folha_solta"), 0.6f, 1f);
                Manifest.touch(own, c, null);
                return false;
            }
        });
    }

    /** Toque de sino: um cone curto que alcança todos à frente. Vale um acerto para a Energia, não importa quantos. */
    private static void toll(ServerPlayer sp, Swing s) {
        ServerLevel lvl = sp.serverLevel();
        Vec3 h = flat(dir(sp)).lengthSqr() < 1e-4 ? heading(sp) : flat(dir(sp)).normalize(), c = sp.position().add(0, 1.1, 0);
        WeaponFx.send(lvl, c, WeaponFx.CONE, s.arm, Arts.way(sp, Family.FOCO), c, h, BELL_REACH, Math.acos(BELL_CONE)); // só o desenho mudou: o sino é o mesmo
        sound(lvl, c, SoundEvents.BELL_BLOCK, 0.7f, 1.4f + s.idx * 0.12f);
        LivingEntity first = null, rang = null;
        int bond = Bond.charge(sp);
        for (LivingEntity e : near(sp, sp.position(), BELL_REACH + 1)) {
            Vec3 to = flat(e.position().subtract(sp.position()));
            double gap = to.length() - e.getBbWidth() / 2;
            if (gap > BELL_REACH || Math.abs(e.getY() - sp.getY()) > 2.5 || gap > 0.5 && to.normalize().dot(h) < BELL_CONE || !sp.hasLineOfSight(e)) continue;
            if (wound(sp, e, BELL, s.arm.posture(), h, 0.15) && rang == null) rang = e;
            if (first == null) first = e;
        }
        if (first != null) Manifest.touch(sp, first.getBoundingBox().getCenter(), first);
        if (rang != null) Bond.hit(sp, rang, bond);
    }

    // ------------------------------------------------------------------ G
    private static final class Cast {
        final Arms.Profile arm;
        final ResourceKey<Level> dim;
        final int start;
        /** Tick em que conjurou (−1: ainda mirando) e a Energia cobrada nesse instante. */
        int fired = -1, paid;
        /** Cobrado do vigor (Modelo B). */
        boolean body;
        /** Prisma no ar e a direção em que foi posto. */
        Vec3 prism, toPrism;
        /** Travados ao soltar: a direção do último trecho (Prisma) ou o lugar do selo (Entrelinhas). */
        Vec3 aim, place;

        Cast(ServerPlayer sp, Arms.Profile arm) {
            this.arm = arm;
            dim = sp.level().dimension();
            start = now(sp);
        }
        int hit() { return switch (arm.art()) { case PRISMA -> PRISM_HIT; case ENTRELINHAS -> SEAL_HIT; default -> SHELTER_HIT; }; }
        int free() { return switch (arm.art()) { case PRISMA -> PRISM_FREE; case ENTRELINHAS -> SEAL_FREE; default -> SHELTER_FREE; }; }
    }

    private static final Map<UUID, Cast> casts = new HashMap<>();
    private static final Map<UUID, Integer> readyAt = new HashMap<>();

    static boolean active(ServerPlayer sp) { return casts.containsKey(sp.getUUID()); }
    /** O corpo passa ao segundo tempo ({@link Encore}): o feitiço já saiu, o resto do gesto não. */
    static void rest(ServerPlayer sp) { if (casts.remove(sp.getUUID()) != null) slow(sp, false); }
    static boolean sealed(ServerPlayer sp) { return has(sp, "selo"); }
    static boolean sheltering(ServerPlayer sp) { return has(sp, "abrigo"); }
    static void unshelter(ServerPlayer sp) { clear(sp, "abrigo"); }
    private static boolean has(ServerPlayer sp, String kind) { for (Mark m : marks) if (m.owner.equals(sp.getUUID()) && m.kind().equals(kind)) return true; return false; }

    /** A tecla da técnica desceu ou subiu, com um catalisador na mão. */
    public static void key(ServerPlayer sp, boolean down) {
        Cast c = casts.get(sp.getUUID());
        if (!down) {
            if (c == null || c.fired >= 0) return;
            if (c.arm.is(sp.getMainHandItem())) conjure(sp, c); else drop(sp); // trocou de arma com a tecla apertada
            return;
        }
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (wields(arm) && Encore.take(sp, arm)) return;
        if (!wields(arm) || !sp.isAlive() || !Field.allowed(sp) || com.ohm.campaign.Talk.busy(sp) || Arms.scripted(sp)) return;
        if (now(sp) < readyAt.getOrDefault(sp.getUUID(), 0)) return;
        if (!has(sp, arm, cost(sp.getMainHandItem()), arm.art() == Arms.Art.ABRIGO ? 0 : bodyCost(sp, arm))) { empty(sp); return; } // recusado antes do gesto: nada é gasto
        swings.remove(sp.getUUID());
        SpellChain.forget(sp, false);
        c = new Cast(sp, arm);
        casts.put(sp.getUUID(), c);
        if (arm.art() == Arms.Art.ABRIGO) { conjure(sp, c); return; }
        EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + arm.id() + "_mira");
        sound(sp.serverLevel(), sp.position(), OhmSounds.spell(arm.art() == Arms.Art.PRISMA ? "prisma_preparo" : "selo_preparo"), 0.8f, 1f);
        slow(sp, true);
    }

    /** Soltou: trava a mira, cobra e toca o gesto. O efeito sai no contato. */
    private static void conjure(ServerPlayer sp, Cast c) {
        slow(sp, false);
        if (c.arm.art() == Arms.Art.ENTRELINHAS) {
            c.place = place(sp);
            if (c.place == null) { casts.remove(sp.getUUID()); Journey.say(sp, 1, "", "ohm.dica.feitico.sem_chao"); return; }
        }
        c.body = body(sp, c.arm);
        int cost = c.body ? bodyCost(sp, c.arm) : cost(sp.getMainHandItem());
        if (!(c.body ? charge(sp, c.arm, 0, cost) : Energy.spend(sp, cost))) { casts.remove(sp.getUUID()); lack(sp, c.arm); return; }
        if (c.body) com.ohm.equip.Suits.channelled(sp, false);
        com.ohm.yard.Report.cast(sp);
        c.paid = cost;
        c.fired = now(sp);
        c.aim = c.prism == null ? dir(sp) : second(sp, c);
        readyAt.put(sp.getUUID(), now(sp) + c.arm.costs().cool());
        PacketDistributor.sendToPlayer(sp, new Payloads.Cine("espera:" + c.arm.costs().cool()));
        EpicFightServer.playAnimation(sp, 0f, "ohm:biped/skill/" + c.arm.id() + "_g");
    }

    private static void castTick(ServerPlayer sp) {
        Cast c = casts.get(sp.getUUID());
        if (c == null) return;
        boolean lost = !sp.isAlive() || sp.level().dimension() != c.dim || !c.arm.is(sp.getMainHandItem()) || com.ohm.campaign.Talk.busy(sp);
        if (c.fired < 0) {
            // Mirar deixa exposto: um golpe recebido ou a esquiva desfaz o feitiço, sem custo.
            if (lost || EpicFightServer.dodging(sp) || sp.hurtTime >= 9) { drop(sp); return; }
            int t = now(sp) - c.start;
            if (c.arm.art() == Arms.Art.PRISMA) {
                aimPrism(sp, c, t);
                if (t >= PRISM_FIX + PRISM_AIM) conjure(sp, c);
            } else {
                if (t % 2 == 0) { Vec3 p = place(sp); if (p != null) SpellFx.send(sp.serverLevel(), p, SpellFx.PLACE, SpellFx.preview(sp), p, sealRadius(sp)); }
                if (t >= SEAL_AIM) conjure(sp, c);
            }
            return;
        }
        int t = now(sp) - c.fired;
        if (t < c.hit() && (lost || EpicFightServer.dodging(sp))) { drop(sp); return; }
        if (t < c.hit() && c.arm.art() == Arms.Art.ABRIGO) put(sp.serverLevel(), BRASS, sp.position().add(0, 0.6 + t * 0.17, 0), 3, 0.25);
        if (t == c.hit()) switch (c.arm.art()) {
            case PRISMA -> prism(sp, c);
            case ENTRELINHAS -> seal(sp, c.place);
            default -> shelter(sp);
        }
        if (t >= c.free() || lost) casts.remove(sp.getUUID());
    }

    /** Desfaz o gesto. O que já foi cobrado e não fez efeito volta. */
    private static void drop(ServerPlayer sp) {
        Cast c = casts.remove(sp.getUUID());
        slow(sp, false);
        if (c != null && c.fired < 0 && c.arm.art() != Arms.Art.ABRIGO) { // a mira se desfaz à vista de quem mirava
            Vec3 at = c.prism != null ? c.prism : tip(sp, dir(sp));
            SpellFx.send(sp.serverLevel(), at, SpellFx.END, SpellFx.preview(sp));
            SpellFx.send(sp.serverLevel(), at, SpellFx.FADE, SpellFx.next(), at, c.arm.art() == Arms.Art.PRISMA ? 0 : 1);
            sound(sp.serverLevel(), at, OhmSounds.spell(c.arm.art() == Arms.Art.PRISMA ? "prisma_dissipa" : "folha_solta"), 0.6f, 1.1f);
        }
        if (c == null || c.fired < 0 || now(sp) - c.fired >= c.hit()) return;
        if (c.body) Vigor.restore(sp, c.paid); else Energy.gain(sp, c.paid);
        com.ohm.equip.Suits.channelled(sp, true);
        readyAt.remove(sp.getUUID());
    }

    private static void slow(ServerPlayer sp, boolean on) {
        var a = sp.getAttribute(Attributes.MOVEMENT_SPEED);
        if (a == null) return;
        if (on) a.addOrUpdateTransientModifier(new AttributeModifier(AIMING, Arts.refined(sp, Family.CAJADO) && Arms.CAJADO.is(sp.getMainHandItem()) ? Numbers.AIM_SLOW_FINE : Numbers.AIM_SLOW, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        else a.removeModifier(AIMING);
    }

    // ------------------------------------------------------------------ Prisma
    /** Depois de quatro ticks o prisma se fixa onde a mira está; dali em diante os dois trechos aparecem como vão sair. */
    private static void aimPrism(ServerPlayer sp, Cast c, int t) {
        ServerLevel lvl = sp.serverLevel();
        Vec3 eye = sp.getEyePosition();
        if (t == PRISM_FIX) {
            Vec3 d = dir(sp), end = wall(sp, eye, eye.add(d.scale(PRISM_AT)));
            c.prism = end.subtract(d.scale(Math.min(0.4, end.distanceTo(eye) / 2)));
            c.toPrism = d;
            sound(lvl, c.prism, OhmSounds.spell("prisma_fixa"), 1f, 1f);
        }
        if (c.prism == null || t % 2 != 0) return;
        Vec3 d = second(sp, c);
        SpellFx.send(lvl, c.prism, SpellFx.PRISM, SpellFx.preview(sp), c.prism, tip(sp, c.toPrism), wall(sp, c.prism, c.prism.add(d.scale(rest(sp, c)))));
    }

    /** O que sobra do alcance total depois do primeiro trecho. */
    private static double rest(ServerPlayer sp, Cast c) {
        // A Lente alonga só este trecho: o raio reto do toque continua do tamanho dele.
        return (Arts.way(sp, Family.CAJADO) == 1 ? Numbers.PRISM_LONGER : 0) + Math.max(1, prismLength(sp.getMainHandItem()) - c.prism.distanceTo(sp.getEyePosition())) + (Fittings.has(sp.getMainHandItem(), Fittings.Fit.LENTE) ? 2 : 0);
    }

    /** Do prisma para o que está sob a mira agora. Sem virar o olhar, o raio segue reto. */
    private static Vec3 second(ServerPlayer sp, Cast c) {
        Vec3 d = dir(sp);
        if (d.dot(c.toPrism) > 0.9975) return c.toPrism; // menos de quatro graus: não virou
        Vec3 eye = sp.getEyePosition(), at = wall(sp, eye, eye.add(d.scale(20)));
        List<LivingEntity> seen = along(sp, eye, at, 0.3);
        if (!seen.isEmpty()) at = seen.get(0).getBoundingBox().getCenter();
        Vec3 way = at.subtract(c.prism);
        return way.lengthSqr() < 0.25 ? d : way.normalize();
    }

    private static void prism(ServerPlayer sp, Cast c) {
        ServerLevel lvl = sp.serverLevel();
        Vec3 eye = sp.getEyePosition(), first = c.prism == null ? c.aim : c.prism.subtract(eye).normalize();
        double length = prismLength(sp.getMainHandItem());
        Vec3 want = c.prism == null ? eye.add(first.scale(length)) : c.prism, end = wall(sp, eye, want);
        Set<Integer> struck = new java.util.LinkedHashSet<>(); // na ordem em que o raio os achou
        boolean bent = c.prism != null && end.distanceToSqr(want) < 0.01; // o caminho até o prisma está livre: a luz dobra nele
        Vec3 last = bent ? wall(sp, c.prism, c.prism.add(c.aim.scale(rest(sp, c)))) : end;
        SpellFx.send(lvl, eye, SpellFx.END, SpellFx.preview(sp));
        SpellFx.send(lvl, eye, SpellFx.BEAM, SpellFx.next(), tip(sp, first), bent ? c.prism : end, last, bent ? 1 : 0);
        sound(lvl, eye, OhmSounds.spell("prisma_feixe"), 1.1f, bent ? 1f : 1.12f);
        Aethr.beam(sp, last);
        ray(sp, eye, end, first, struck);
        if (bent) ray(sp, c.prism, last, c.aim, struck);
        if (struck.isEmpty()) { SpellFx.send(lvl, last, SpellFx.FADE, SpellFx.next(), last, 0); sound(lvl, last, OhmSounds.spell("prisma_dissipa"), 0.8f, 1f); }
        LivingEntity e = struck.isEmpty() || !(lvl.getEntity(struck.iterator().next()) instanceof LivingEntity l) ? null : l;
        Manifest.touch(sp, e == null ? last : e.getBoundingBox().getCenter(), e);
        Encore.open(sp, Arms.of(sp.getMainHandItem()), last, 6, -1);
    }

    private static void ray(ServerPlayer sp, Vec3 a, Vec3 b, Vec3 d, Set<Integer> struck) {
        for (LivingEntity e : along(sp, a, b, 0.4)) if (struck.add(e.getId())) {
            Vec3 on = touch(e, a, b);
            if (struck.size() <= 3) sound(sp.serverLevel(), on, OhmSounds.spell("prisma_contato"), 1.1f, 1.06f - struck.size() * 0.06f);
            glass(sp.serverLevel(), e, on, 1.2);
            wound(sp, e, PRISM, 18, d, 0.45);
        }
    }

    /** Onde a linha toca o corpo, para o desenho do contato. */
    static Vec3 touch(LivingEntity e, Vec3 a, Vec3 b) { return e.getBoundingBox().inflate(0.1).clip(a, b).orElse(e.getBoundingBox().getCenter()); }

    static void glass(ServerLevel lvl, LivingEntity e, Vec3 on, double size) { SpellFx.send(lvl, on, SpellFx.SHARD, SpellFx.next(), on, Math.min(1.8, size * (0.8 + 0.25 * e.getBbWidth()))); }

    // ------------------------------------------------------------------ Entrelinhas
    /** O chão sob a mira, a até oito blocos; null se ali não há chão. */
    private static Vec3 place(ServerPlayer sp) {
        Vec3 eye = sp.getEyePosition(), d = dir(sp), end = wall(sp, eye, eye.add(d.scale(SEAL_REACH + 1.5)));
        Vec3 out = flat(end.subtract(sp.position()));
        if (out.length() > SEAL_REACH) end = new Vec3(sp.getX(), end.y, sp.getZ()).add(out.normalize().scale(SEAL_REACH));
        Vec3 top = end.subtract(d.scale(0.2)).add(0, 0.4, 0);
        BlockHitResult hit = sp.level().clip(new ClipContext(top, top.add(0, -7, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, sp));
        return hit.getType() == HitResult.Type.MISS ? null : hit.getLocation().add(0, 0.06, 0);
    }

    /** Um selo por vez: o novo apaga o anterior. Antes de armar as letras fecham de fora para dentro e nada acontece a quem sai. */
    private static void seal(ServerPlayer sp, Vec3 at) {
        clear(sp, "selo");
        sound(sp.serverLevel(), at, OhmSounds.spell("selo_escreve"), 1f, 1f);
        int arm = Arts.way(sp, Family.GRIMORIO) == 1 ? SEAL_ARM / 2 : SEAL_ARM;
        double wide = sealRadius(sp);
        int life = arm + (Arts.refined(sp, Family.GRIMORIO) ? SEAL_LIFE + Numbers.SEAL_LONGER : SEAL_LIFE), id = SpellFx.next();
        Vec3 way = heading(sp);
        SpellFx.send(sp.serverLevel(), at, SpellFx.END, SpellFx.preview(sp));
        SpellFx.send(sp.serverLevel(), at, SpellFx.SEAL, id, at, wide, arm, life);
        Encore.open(sp, Arms.of(sp.getMainHandItem()), at, wide, -1);
        marks.add(new Mark(sp, life + SEAL_SHUT + 1) {
            /** Tick em que as folhas começaram a se erguer (−1: ninguém pisou ainda). */
            int up = -1;
            @Override String kind() { return "selo"; }
            @Override boolean tick(ServerPlayer own, int age) {
                if (age < arm) return true;
                if (age == arm) sound(level, at, OhmSounds.spell("selo_arma"), 0.8f, 1f);
                if (up < 0) {
                    if (age >= life) return false;
                    if (inside(own, at, wide).isEmpty()) return true;
                    up = age;
                    SpellFx.send(level, at, SpellFx.END, id);
                    SpellFx.send(level, at, SpellFx.FOLD, SpellFx.next(), at, wide, way.x, way.z, SEAL_SHUT);
                    sound(level, at, OhmSounds.spell("selo_fecha"), 1.3f, 1f); // o som ergue as folhas e bate no tick do contato
                    return true;
                }
                if (age - up < SEAL_SHUT) return true;
                fold(own, level, at, wide + 0.4); // quem estava na borda ao fechar ainda é pego
                up = Integer.MAX_VALUE;
                return false;
            }
            @Override void gone() {
                if (up >= 0) return;
                SpellFx.send(level, at, SpellFx.END, id);
                SpellFx.send(level, at, SpellFx.FADE, SpellFx.next(), at.add(0, 0.3, 0), 1);
                sound(level, at, OhmSounds.spell("folha_solta"), 0.8f, 0.8f);
            }
        });
    }

    /** As duas folhas se encontraram: fere quem ainda está entre elas. */
    private static void fold(ServerPlayer sp, ServerLevel lvl, Vec3 at, double wide) {
        put(lvl, leaf(), at.add(0, 0.6, 0), 14, 0.6);
        for (LivingEntity e : inside(sp, at, wide)) {
            boolean big = heavy(e);
            SpellFx.send(lvl, e.position(), SpellFx.CUT, SpellFx.next(), e.getBoundingBox().getCenter(), Math.min(1.8, 0.9 + 0.3 * e.getBbWidth()));
            wound(sp, e, SEAL, big ? SEAL_POSTURE : 12, Vec3.ZERO, 0);
            if (big) continue;
            if (e instanceof Poised p) p.interrupt(); // o vermelho não para
            bind(e, 1, SEAL_HOLD);
        }
        List<LivingEntity> in = inside(sp, at, wide);
        if (!in.isEmpty()) Manifest.touch(sp, in.get(0).getBoundingBox().getCenter(), in.get(0));
    }

    // ------------------------------------------------------------------ Abrigo
    private static final class Ward {
        final ServerLevel level;
        final int until;
        Ward(ServerPlayer p) { level = p.serverLevel(); until = now(p) + WARD_LIFE; }
    }
    /** Proteção curta do apoio, por protegido. */
    private static final Map<UUID, Ward> wards = new HashMap<>();
    /** Último golpe comum (nem azul, nem vermelho, nem de área) resolvido contra cada jogador. */
    private static final Map<UUID, Integer> plain = new HashMap<>();

    /** {@link Strikes#resolve} avisa se o golpe que acabou de decidir era comum. */
    static void resolved(ServerPlayer p, boolean common) { if (common) plain.put(p.getUUID(), now(p)); else plain.remove(p.getUUID()); }
    /** O golpe que acabou de ser decidido contra este jogador, neste tique, era comum. */
    static boolean common(ServerPlayer p) { return plain.getOrDefault(p.getUUID(), -1) == now(p); }

    private static abstract class Shelter extends Mark {
        final Vec3 at;
        final double radius;
        final Set<UUID> used = new HashSet<>();
        /** Um só: protege mais e acaba no primeiro golpe que segurar. */
        final boolean single;
        /** Número do desenho no cliente: cada proteção gasta apaga um arco dele. */
        final int id;
        Shelter(ServerPlayer own, Vec3 at, double radius, int life, boolean single, int id) { super(own, life); this.id = id; this.single = single; this.at = at; this.radius = radius; }
        @Override String kind() { return "abrigo"; }
        boolean covers(ServerPlayer p) { return p.level() == level && !used.contains(p.getUUID()) && flat(p.position().subtract(at)).length() <= radius && Math.abs(p.getY() - at.y) < 2.5; }
    }

    private static void shelter(ServerPlayer sp) {
        clear(sp, "abrigo");
        ItemStack held = sp.getMainHandItem();
        int life = shelterTicks(held) + (Arts.refined(sp, Family.FOCO) ? Numbers.SHELTER_LONGER : 0), way = Arts.way(sp, Family.FOCO);
        Vec3 at = sp.position().add(0, 0.06, 0);
        sound(sp.serverLevel(), at, SoundEvents.BELL_BLOCK, 1.2f, 0.7f);
        sound(sp.serverLevel(), at, SoundEvents.BELL_RESONATE, 0.7f, 1.2f);
        double wide = shelterRadius(held) + Numbers.SHELTER_MORE[way];
        int id = WeaponFx.send(sp.serverLevel(), at, WeaponFx.DOME, Arms.of(held), way, at, wide, life, way == 2 ? 1 : 0);
        marks.add(new Shelter(sp, at, wide, life, way == 2, id) {
            @Override void gone() { WeaponFx.end(level, at, id); }
            @Override boolean tick(ServerPlayer own, int age) {
                return true;
            }
        });
        Encore.open(sp, Arms.of(held), at, wide, -1);
    }

    /**
     * A primeira pancada comum em quem está dentro chega com 30% a menos e devolve vigor. Um golpe gasta uma proteção só,
     * mesmo com dois círculos sobrepostos. Azul, vermelho e área passam inteiros.
     */
    @SubscribeEvent
    public static void sheltered(LivingDamageEvent.Pre event) {
        if (wards.isEmpty() && marks.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp) || event.getNewDamage() <= 0) return;
        var src = event.getSource();
        if (!(src.getEntity() instanceof LivingEntity foe) || foe == sp || src.is(Strikes.AREA)) return;
        // Golpe de criatura do OHM chega já resolvido; o de outra criatura não passa por Strikes e conta como comum.
        if (src.is(Strikes.PIERCING) && !common(sp)) return;
        Ward w = wards.remove(sp.getUUID());
        float keep = SHELTER_KEEP;
        int shown = SpellFx.next();
        if (w == null || w.until < now(sp) || w.level != sp.level()) {
            Shelter in = null;
            for (Mark m : marks) if (m instanceof Shelter s && s.covers(sp)) { in = s; break; }
            if (in == null) return;
            in.used.add(sp.getUUID());
            shown = in.id;
            if (in.single) { keep = 0.5f; marks.remove(in); }
        }
        event.setNewDamage(event.getNewDamage() * keep);
        Vigor.restore(sp, SHELTER_VIGOR);
        WeaponFx.mark(sp.serverLevel(), sp.position(), WeaponFx.BLOCK, Arms.SINO, 0, shown, sp.position().add(0, 1, 0), 1);
        sound(sp.serverLevel(), sp.position(), SoundEvents.BELL_BLOCK, 0.8f, 1.7f);
    }

    // ------------------------------------------------------------------ F, com o instrumento na reserva
    /** O contato do golpe de apoio com um catalisador. Não gasta Energia nem solta o G. Chamado por {@link Support}. */
    static void support(ServerPlayer sp, Arms.Profile arm, Backup.Way way, LivingEntity own) {
        if (!Backup.cast(sp, arm, way, own)) switch (arm.art()) {
            case PRISMA -> cutOff(sp, arm);
            case ENTRELINHAS -> margin(sp);
            default -> ward(sp);
        }
        com.ohm.campaign.Guild.supported(sp);
        com.ohm.yard.Yard.supported(sp);
    }

    /** Pulso curto: dois traços de marfim e o leve que vinha perde a aproximação. */
    private static void cutOff(ServerPlayer sp, Arms.Profile arm) {
        ServerLevel lvl = sp.serverLevel();
        Vec3 d = dir(sp), eye = sp.getEyePosition(), end = wall(sp, eye, eye.add(d.scale(arm.aid().reach()))), off = right(d).scale(0.18), a = tip(sp, d);
        List<LivingEntity> hit = along(sp, eye, end, 0.5);
        for (int s = -1; s <= 1; s += 2) SpellFx.send(lvl, end, SpellFx.SPARK, SpellFx.next(), a.add(off.scale(s)), end.add(off.scale(s)), hit.isEmpty() ? 0 : 1);
        sound(lvl, eye, OhmSounds.spell("faisca"), 1f, 1.25f);
        if (hit.isEmpty()) return;
        LivingEntity e = hit.get(0);
        Vec3 on = touch(e, eye, end);
        glass(lvl, e, on, 0.9);
        sound(lvl, on, OhmSounds.spell("faisca_contato"), 1.1f, 0.85f);
        wound(sp, e, arm.aid().damage(), arm.aid().posture(), d, arm.aid().push());
        if (!heavy(e)) { if (e instanceof Poised p) p.interrupt(); bind(e, 0.6, 15); }
        com.ohm.progress.Arts.supported(sp, arm.family(), e);
    }

    /** Linha de atraso escrita à frente dos pés: quem a cruza fica lento, uma vez. */
    private static void margin(ServerPlayer sp) {
        clear(sp, "linha");
        Vec3 h = heading(sp), mid = sp.position().add(h.scale(1.4)).add(0, 0.08, 0), a = mid.add(right(h).scale(2.5)), b = mid.subtract(right(h).scale(2.5));
        sound(sp.serverLevel(), mid, OhmSounds.spell("selo_escreve"), 0.9f, 1.25f);
        int id = SpellFx.next();
        SpellFx.send(sp.serverLevel(), mid, SpellFx.LINE, id, a, b, 60);
        Set<Integer> crossed = new HashSet<>();
        marks.add(new Mark(sp, 60) {
            @Override String kind() { return "linha"; }
            @Override void gone() { SpellFx.send(level, mid, SpellFx.END, id); }
            @Override boolean tick(ServerPlayer own, int age) {
                for (LivingEntity e : near(own, mid, 4)) {
                    Vec3 to = e.position().subtract(mid);
                    if (Math.abs(to.dot(h)) > 0.5 + e.getBbWidth() / 2 || Math.abs(to.dot(right(h))) > 2.5 + e.getBbWidth() / 2 || Math.abs(to.y) > 1.6 || !crossed.add(e.getId())) continue;
                    SpellFx.send(level, e.position(), SpellFx.CUT, SpellFx.next(), e.position().add(0, 0.5, 0), 0.6);
                    sound(level, e.position(), OhmSounds.spell("folha_corte"), 0.8f, 0.85f);
                    if (e instanceof Poised p) p.addPosture(8);
                    if (!heavy(e)) bind(e, 0.6, 40);
                }
                return true;
            }
        });
    }

    /** Protege o aliado ferido mais perto; sem ninguém ferido, o próprio. */
    private static void ward(ServerPlayer sp) {
        ServerPlayer to = sp;
        double best = 8 * 8;
        for (var p : sp.serverLevel().players()) {
            if (p == sp || !p.isAlive() || p.isSpectator() || p.getHealth() >= p.getMaxHealth() || p.distanceToSqr(sp) > best) continue;
            best = p.distanceToSqr(sp);
            to = p;
        }
        wards.put(to.getUUID(), new Ward(to));
        sound(to.serverLevel(), to.position(), SoundEvents.BELL_BLOCK, 1f, 1.1f);
        WeaponFx.send(sp.serverLevel(), to.position(), WeaponFx.LINK, Arms.SINO, 0, sp.position().add(0, 1, 0), to.position().add(0, 1, 0));
    }

    // ------------------------------------------------------------------ o que fica no mundo
    static abstract class Mark {
        final UUID owner;
        final ServerLevel level;
        final int born, life;
        Mark(ServerPlayer own, int life) {
            owner = own.getUUID();
            level = own.serverLevel();
            born = now(own);
            this.life = life;
        }
        /** Só um por dono quando o tipo tem nome. */
        String kind() { return ""; }
        /** Falso: acabou antes da hora. */
        abstract boolean tick(ServerPlayer own, int age);
        /** Saiu do mundo: apaga o próprio desenho se ainda não o fez. */
        void gone() {}
    }

    private static final List<Mark> marks = new ArrayList<>();
    static void add(Mark m) { marks.add(m); }
    /** Criaturas com o passo preso ou atrasado, e até quando. Fica fora dos donos: quem saiu do jogo não deixa ninguém parado. */
    private static final Map<LivingEntity, Integer> bound = new HashMap<>();

    static void clear(ServerPlayer sp, String kind) { sweep(m -> m.owner.equals(sp.getUUID()) && m.kind().equals(kind)); }

    private static void sweep(java.util.function.Predicate<Mark> which) {
        for (Mark m : new ArrayList<>(marks)) if (which.test(m)) { marks.remove(m); m.gone(); }
    }

    /** Tira {@code part} do passo por alguns ticks (1 = parado). O mais forte vale enquanto durar. */
    static void bind(LivingEntity e, double part, int ticks) {
        var a = e.getAttribute(Attributes.MOVEMENT_SPEED);
        if (a == null) return;
        var had = a.getModifier(STEP);
        if (had == null || -had.amount() <= part) a.addOrUpdateTransientModifier(new AttributeModifier(STEP, -part, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        bound.merge(e, e.level().getServer().getTickCount() + ticks, Math::max);
        if (part >= 1 && e instanceof Mob m) m.getNavigation().stop();
    }

    @SubscribeEvent
    public static void world(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        int now = server.getTickCount();
        for (Iterator<Map.Entry<LivingEntity, Integer>> it = bound.entrySet().iterator(); it.hasNext(); ) {
            var b = it.next();
            if (b.getValue() > now && !b.getKey().isRemoved()) continue;
            var a = b.getKey().getAttribute(Attributes.MOVEMENT_SPEED);
            if (a != null) a.removeModifier(STEP);
            it.remove();
        }
        for (Iterator<Map.Entry<UUID, Ward>> it = wards.entrySet().iterator(); it.hasNext(); ) {
            var w = it.next();
            ServerPlayer p = server.getPlayerList().getPlayer(w.getKey());
            int left = w.getValue().until - now;
            if (p == null || !p.isAlive() || p.level() != w.getValue().level || left <= 0) it.remove();
            else if (left % 4 == 0) ring(p.serverLevel(), p.position().add(0, 0.1, 0), 0.9, left / (double) WARD_LIFE);
        }
        if (marks.isEmpty()) return;
        for (Mark m : new ArrayList<>(marks)) { // cópia: um efeito pode acrescentar ou apagar outro
            if (!marks.contains(m)) continue;
            ServerPlayer own = server.getPlayerList().getPlayer(m.owner);
            int age = now - m.born;
            if (own == null || !own.isAlive() || own.level() != m.level || age >= m.life || !m.tick(own, Math.max(0, age))) { marks.remove(m); m.gone(); }
        }
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        if (!swings.isEmpty()) swingTick(sp);
        SpellChain.tick(sp);
        if (!casts.isEmpty()) castTick(sp);
        if (sp.tickCount % 20 == 3) introduce(sp);
    }

    private static final Set<String> met = new HashSet<>();

    /** Primeira vez com cada instrumento na mão, por entrada no mundo: diz o que o clique e o G fazem. */
    private static void introduce(ServerPlayer sp) {
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (wields(arm) && Field.allowed(sp) && !com.ohm.campaign.Talk.busy(sp) && met.add(sp.getUUID() + arm.id())) Journey.say(sp, 1, "", "ohm.dica.magia." + arm.id());
    }

    /** Encerra tudo o que este jogador conjurou (fim do exercício, troca pela Arena, saída da sala). */
    public static void cancel(ServerPlayer sp) {
        drop(sp);
        swings.remove(sp.getUUID());
        SpellChain.forget(sp, true);
        wards.remove(sp.getUUID());
        sweep(m -> m.owner.equals(sp.getUUID()));
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        if (event.getEntity() instanceof ServerPlayer sp) cancel(sp);
        aims.remove(id);
        readyAt.remove(id);
        plain.remove(id);
        met.removeIf(k -> k.startsWith(id.toString()));
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        marks.clear();
        bound.clear();
        wards.clear();
        casts.clear();
        swings.clear();
        met.clear();
    }

    // ------------------------------------------------------------------ comum
    /** Chefe ou criatura que não sai do lugar: recebe postura no lugar de prisão e empurrão. */
    static boolean heavy(LivingEntity e) { return e instanceof Devorador || e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 0.95; }

    /** Inimigo que um feitiço pode ferir. Jogadores, moradores, montarias e mansos ficam de fora. */
    private static boolean foe(ServerPlayer sp, LivingEntity e) {
        return e instanceof Mob && e.isAlive() && !Juggle.spared(sp, e) && e != sp.getVehicle() && !(e instanceof Survivor) && !(e instanceof Morador) && !(e instanceof Manso) && !(e instanceof Bruma);
    }

    static List<LivingEntity> near(ServerPlayer sp, Vec3 c, double r) {
        return sp.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r, 3, r), e -> foe(sp, e));
    }

    static List<LivingEntity> inside(ServerPlayer sp, Vec3 at, double r) {
        List<LivingEntity> l = new ArrayList<>(near(sp, at, r + 1.5));
        l.removeIf(e -> flat(e.position().subtract(at)).length() > r + e.getBbWidth() / 2 || Math.abs(e.getY() - at.y) > 1.6);
        return l;
    }

    /** Inimigos que o segmento toca, do mais perto do começo ao mais longe. */
    static List<LivingEntity> along(ServerPlayer sp, Vec3 a, Vec3 b, double fat) {
        List<LivingEntity> l = new ArrayList<>(sp.level().getEntitiesOfClass(LivingEntity.class, new AABB(a, b).inflate(fat + 1), e -> {
            if (!foe(sp, e)) return false;
            AABB box = e.getBoundingBox().inflate(fat);
            return box.contains(a) || box.clip(a, b).isPresent();
        }));
        l.sort(Comparator.comparingDouble(e -> e.getBoundingBox().getCenter().distanceToSqr(a)));
        return l;
    }

    /** Nada sólido entre o ponto e o corpo da criatura? */
    static boolean clear(ServerPlayer sp, Vec3 from, LivingEntity e) {
        Vec3 to = e.getBoundingBox().getCenter();
        return wall(sp, from, to).distanceToSqr(to) < 0.05 || wall(sp, from.add(0, 0.8, 0), to).distanceToSqr(to) < 0.05;
    }

    /** Até onde a linha vai antes da primeira parede. */
    static Vec3 wall(ServerPlayer sp, Vec3 a, Vec3 b) {
        return sp.level().clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, sp)).getLocation();
    }

    /** Verdadeiro se o dano entrou (alvo invulnerável não conta). */
    static boolean wound(ServerPlayer sp, LivingEntity e, float damage, float posture, Vec3 way, double push) {
        if (Manifest.caught(sp, e, damage, posture, way, push)) return false; // 0.10.8: Aethr o parou antes de ferir
        Contacts.fresh(e); // cada feitiço já fere uma vez só; dois acertos próximos (folha lenta, selo) valem os dois
        boolean in = Technique.art(sp, e, damage);
        if (e instanceof Poised p && (in || !(e instanceof Cue.Source s) || s.targetable())) p.addPosture(posture); // entrando em cena ou em transição, nem a postura cede
        double k = push * (1 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        if (in && k > 0.01 && flat(way).lengthSqr() > 1e-6) {
            Vec3 v = flat(way).normalize().scale(k);
            e.setDeltaMovement(v.x, Math.max(e.getDeltaMovement().y, e.onGround() ? 0.1 : 0), v.z);
            e.hurtMarked = true;
        }
        if (in) put(sp.serverLevel(), ParticleTypes.CRIT, e.getBoundingBox().getCenter(), 6, 0.3);
        return in;
    }

    private static void sound(ServerLevel lvl, Vec3 at, SoundEvent s, float volume, float pitch) { lvl.playSound(null, at.x, at.y, at.z, s, SoundSource.PLAYERS, volume, pitch); }
    private static void put(ServerLevel lvl, ParticleOptions p, Vec3 at, int n, double spread) { lvl.sendParticles(p, at.x, at.y, at.z, n, spread, spread, spread, 0); }

    private static void line(ServerLevel lvl, ParticleOptions p, Vec3 a, Vec3 b, double step) {
        int n = Math.max(1, (int) Math.ceil(a.distanceTo(b) / step));
        for (int i = 0; i <= n; i++) put(lvl, p, a.lerp(b, i / (double) n), 1, 0.01);
    }

    private static void circle(ServerLevel lvl, ParticleOptions p, Vec3 c, double r, double part) {
        int all = Math.max(8, (int) Math.round(r * 10));
        for (int i = 0; i < all * part; i++) { double a = Math.PI * 2 * i / all; put(lvl, p, c.add(Math.cos(a) * r, 0, Math.sin(a) * r), 1, 0.01); }
    }

    /** Aro de latão que se apaga por setor conforme o tempo acaba. */
    private static void ring(ServerLevel lvl, Vec3 c, double r, double left) { circle(lvl, BRASS, c, r, left); }
}
