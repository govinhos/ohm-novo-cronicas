package com.ohm.combat;

import com.ohm.campaign.Journey;
import com.ohm.campaign.JourneyData;
import com.ohm.entity.Survivor;
import com.ohm.registry.OhmAttachments;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Corte de Ressonância: três cargas acumuladas por golpes acertados com a espada de viagem;
 * ao liberar, uma lâmina de vibração atravessa 4,5 blocos à frente (bloqueada por terreno),
 * causa 6 de dano e 20 de postura em cada alvo. Validado inteiramente no servidor.
 */
@net.neoforged.fml.common.EventBusSubscriber(modid = com.ohm.OhmMod.MOD_ID)
public final class Technique {
    public static final int MAX_CHARGES = 3, COOLDOWN = 60;
    public static final double REACH = 4.5;
    private static final float DAMAGE = 6f, POSTURE = 20f;
    private static final Map<UUID, Long> lastUse = new HashMap<>();
    private static final DustParticleOptions AETHR = new DustParticleOptions(new Vector3f(0xA5 / 255f, 0x8A / 255f, 0xF0 / 255f), 1.4f);

    private Technique() {}

    /** Esquece a recarga ({@link Fresh}). Verdadeiro se havia alguma guardada. */
    static boolean fresh(ServerPlayer sp) { return lastUse.remove(sp.getUUID()) != null; }

    public static int charges(ServerPlayer sp) {
        return sp.getData(OhmAttachments.RESONANCE);
    }

    public static void onHit(ServerPlayer sp, LivingEntity target) {
        if (target instanceof Survivor || Arms.holding(sp, Arms.Art.RESSONANCIA) == null || !bound(sp, sp.getMainHandItem())) return;
        int c = charges(sp);
        if (c < MAX_CHARGES) {
            sp.setData(OhmAttachments.RESONANCE, c + 1);
            sp.level().playSound(null, sp.blockPosition(), OhmSounds.RESONANCE_CHARGE.get(), SoundSource.PLAYERS, 0.7f, 0.9f + c * 0.18f);
            Journey.sync(sp);
            if (c + 1 == MAX_CHARGES && !Journey.data(sp).has(JourneyData.F_USED_TECHNIQUE)) {
                Journey.say(sp, 2, "", "ohm.dica.tecnica");
            }
        }
    }

    public static void onKill(ServerPlayer sp) {
        Journey.sync(sp);
    }

    /** Golpes em andamento: um gesto = uma ação, uma carga, um impacto (doc 015 §3). */
    private record Cut(long start, boolean channeled, int charges, int energy,
                       net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim, boolean body) {}
    private static final Map<UUID, Cut> pending = new HashMap<>();
    /** Preparação: quadril e ombros recolhem, a lâmina recua e as runas acendem do punho à ponta. */
    private static final int WINDUP = 6, CHANNEL_POSTURE = 40, CHANNEL_EXPOSE = 22;
    private static final DustParticleOptions RUNE = new DustParticleOptions(new Vector3f(0.78f, 0.62f, 1f), 0.8f);
    private static final DustParticleOptions MINERAL = new DustParticleOptions(new Vector3f(0.62f, 0.58f, 0.66f), 1.1f);

    private static UUID striking;

    /** O dano em curso é o do Corte (não é corte comum de espada, não passa pela cobrança de vigor). */
    public static boolean striking(ServerPlayer sp) {
        return sp.getUUID().equals(striking);
    }

    static boolean active(ServerPlayer sp) { return pending.containsKey(sp.getUUID()); }
    /** O corpo passa ao segundo tempo ({@link Encore}): o que faltava deste gesto era só a volta. */
    static void rest(ServerPlayer sp) { pending.remove(sp.getUUID()); }

    /** Um golpe que sai depois do corpo: fere como {@link #art}, sem abrir o segundo tempo do G. */
    static boolean echo(ServerPlayer sp, LivingEntity e, float dmg) {
        striking = sp.getUUID();
        try { return e.hurt(sp.damageSources().playerAttack(sp), dmg); } finally { striking = null; }
    }

    /** Dano de um gesto dirigido (técnica, estocada, apoio): sai uma vez e não passa pela conta do corte comum. */
    static boolean art(ServerPlayer sp, LivingEntity e, float dmg) {
        striking = sp.getUUID();
        try {
            boolean in = e.hurt(sp.damageSources().playerAttack(sp), dmg);
            if (in) Encore.struck(sp, e);
            return in;
        } finally {
            striking = null;
        }
    }

    /**
     * 0.9.0 (doc 019): a carga é da inscrição de uma espada, não do corpo. A primeira que o personagem usa fica ligada
     * a ele e herda o saldo de antes; uma segunda espada não acumula enquanto a ligada estiver com ele, e só se liga
     * (vazia) quando a outra se perdeu.
     */
    private static boolean bound(ServerPlayer sp, net.minecraft.world.item.ItemStack s) {
        var c = com.ohm.equip.Loadout.BOND.get();
        if (sp.getUUID().equals(s.get(c))) return true;
        for (var o : sp.getInventory().items) if (sp.getUUID().equals(o.get(c))) return false;
        if (com.ohm.yard.Yard.in(sp)) return true; // arma emprestada no pátio: não altera o vínculo
        var g = sp.getData(OhmAttachments.GUILD);
        if (g.getBoolean("vinculo")) sp.setData(OhmAttachments.RESONANCE, 0);
        g.putBoolean("vinculo", true);
        s.set(c, sp.getUUID());
        return true;
    }

    // ------------------------------------------------------------------ técnica paga antes (0.10.8, Página de Outro Fim)
    /** O que falta para pagar agora a técnica desta arma (chave do aviso), ou null se há saldo. */
    static String lacks(ServerPlayer sp) {
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (arm == null) return "ohm.dica.avesso.sem_tecnica";
        if (com.ohm.yard.Lab.free(sp)) return null;
        if (Spells.wields(arm)) return Spells.affords(sp, arm) ? null : "ohm.dica.feitico.sem_energia";
        if (arm.art() == Arms.Art.RESSONANCIA) return charges(sp) < MAX_CHARGES ? "ohm.dica.sem_carga" : null;
        float v = com.ohm.compat.EpicFightServer.stamina100(sp);
        return v >= 0 && v < arm.costs().art() ? "ohm.dica.sem_vigor" : null;
    }

    /** Cobra a técnica sem executá-la. Só depois de {@link #lacks}. */
    static void prepay(ServerPlayer sp) {
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (com.ohm.yard.Lab.free(sp)) return;
        if (Spells.wields(arm)) Spells.prepay(sp, arm);
        else if (arm.art() == Arms.Art.RESSONANCIA) { sp.setData(OhmAttachments.RESONANCE, 0); Journey.sync(sp); }
        else Vigor.spend(sp, arm.costs().art());
    }

    /** Executa a técnica já paga, com o gesto e o tempo dela. Falso se o corpo ainda está ocupado: dá para tentar de novo. */
    static boolean redeem(ServerPlayer sp) {
        if (Arms.scripted(sp) || Spells.active(sp) || Bow.active(sp) || Support.active(sp) || com.ohm.campaign.Talk.busy(sp)) return false;
        float v = com.ohm.compat.EpicFightServer.stamina100(sp);
        int energy = Energy.get(sp), had = charges(sp);
        Encore.forget(sp);
        Fresh.techniques(sp); // a recarga é a da página
        if (v >= 0) com.ohm.compat.EpicFightServer.setStamina100(sp, 100, -1);
        sp.setData(OhmAttachments.ENERGY, Energy.MAX);
        sp.setData(OhmAttachments.RESONANCE, MAX_CHARGES);
        use(sp, false);
        Vigor.recall(sp, v); // o saldo volta ao que era: o preço saiu quando a página foi escrita
        sp.setData(OhmAttachments.ENERGY, energy);
        sp.setData(OhmAttachments.RESONANCE, had);
        Journey.sync(sp);
        return true;
    }

    /** G: a técnica é a da arma que está na mão; as cargas da espada só valem com a espada. */
    public static void use(ServerPlayer sp, boolean channel) { use(sp, channel, 0); }

    /** @param side flanco pedido pela tecla de movimento: −1 esquerda, 1 direita, 0 nenhum (só o Mergulho lê) */
    public static void use(ServerPlayer sp, boolean channel, int side) {
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (arm == null || !sp.isAlive()) return;
        if (Encore.take(sp, arm)) return;
        if (Spells.wields(arm)) { Spells.key(sp, true); Spells.key(sp, false); return; } // o cliente manda "magia" (descer e subir); aqui, um toque
        if (!channel && Counter.answers(sp, arm)) { Counter.use(sp, Arms.PRACTICE.costs()); return; } // maestria: logo depois do aparo, o toque é o pomo
        switch (arm.art()) {
            case RESSONANCIA -> cut(sp, channel);
            case ESTOCADA -> Thrust.use(sp, arm.costs());
            case CONTRAGOLPE -> Counter.use(sp, arm.costs());
            case FENDA -> Bow.prepare(sp);
            default -> Gestures.use(sp, arm, channel, side);
        }
    }

    private static void cut(ServerPlayer sp, boolean channel) {
        if (com.ohm.campaign.Talk.busy(sp) || Arms.scripted(sp)) return; // nada em diálogo; um gesto por vez
        if (!bound(sp, sp.getMainHandItem())) { Journey.say(sp, 1, "", "ohm.dica.inscricao.outra"); return; }
        long now = sp.level().getGameTime();
        Long last = lastUse.get(sp.getUUID());
        if (last != null && now - last < COOLDOWN) return;
        boolean free = com.ohm.yard.Lab.free(sp);
        if (!free && charges(sp) < MAX_CHARGES) {
            Journey.say(sp, 1, "", "ohm.dica.sem_carga");
            return;
        }
        boolean amp = channel && Energy.spend(sp, Energy.CHANNEL);
        if (channel && !amp) Journey.say(sp, 1, "", "ohm.dica.sem_energia"); // segue como corte básico, avisado
        lastUse.put(sp.getUUID(), now);
        int had = charges(sp);
        if (!free) sp.setData(OhmAttachments.RESONANCE, com.ohm.progress.Arts.keepCharges(sp)); // a carga sai no gesto confirmado, uma vez (devolvida se cancelar)
        Journey.sync(sp);
        // 0.7.1 (doc 016 P1·4): corpo inteiro pelo Epic Fight (quadril, ombros, passo, punho e lâmina). A golpe
        // ascendente da espada do EF é a base; o impacto do OHM continua no 6º tick, sincronizado com som e trilha.
        boolean body = com.ohm.compat.EpicFightServer.playAnimation(sp, 0.0f, "ohm:biped/skill/" + Sample.technique(sp, "espada_viagem_g"), "SWEEPING_EDGE", "SWORD_DASH", "SWORD_AUTO3");
        WeaponFx.swing(sp, Arms.of(sp.getMainHandItem()), amp ? 3 : 1, had);
        Sample.flair(sp, 0, WINDUP, REACH, amp, sp.getLookAngle());
        pending.put(sp.getUUID(), new Cut(now, amp, had, amp ? Energy.CHANNEL : 0, sp.level().dimension(), body));
        // corda tensionada
        sp.level().playSound(null, sp.blockPosition(), OhmSounds.RESONANCE_CHARGE.get(), SoundSource.PLAYERS, 0.9f, amp ? 0.55f : 0.7f);
    }

    @net.neoforged.bus.api.SubscribeEvent
    public static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        Cut c = pending.get(sp.getUUID());
        if (c == null) return;
        long t = sp.level().getGameTime() - c.start();
        if (t > WINDUP + 12) {
            pending.remove(sp.getUUID());
            return;
        }
        // Revalida antes do impacto: arma, mundo, vida e diálogo. Cancelado antes do 6º tick = carga e Energia de volta.
        if (t <= WINDUP && (!sp.isAlive() || Arms.holding(sp, Arms.Art.RESSONANCIA) == null
                || sp.level().dimension() != c.dim() || com.ohm.campaign.Talk.busy(sp))) {
            pending.remove(sp.getUUID());
            sp.setData(OhmAttachments.RESONANCE, Math.max(charges(sp), c.charges()));
            if (c.energy() > 0) sp.setData(OhmAttachments.ENERGY, Math.min(Energy.MAX, Energy.get(sp) + c.energy()));
            lastUse.remove(sp.getUUID());
            Journey.sync(sp);
            return;
        }
        // 0.10.1: o passo para dentro do corte já está na animação própria
        ServerLevel lvl = sp.serverLevel();
        Vec3 look = sp.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z).normalize();
        Vec3 right = new Vec3(-flat.z, 0, flat.x);
        Vec3 hand = sp.position().add(0, 1.0, 0).add(right.scale(0.45)).add(flat.scale(-0.15)); // lâmina recolhida atrás do quadril
        Arms.Profile held = Arms.of(sp.getMainHandItem());
        if (held != null) Sample.ring(sp, held, (int) (WINDUP - t));
        if (t < WINDUP) {
            // runas acendendo do punho à ponta: a cada tick um trecho a mais da lâmina brilha
            double reach = 0.2 + 0.9 * (t + 1) / WINDUP;
            for (double d = 0.15; d <= reach; d += 0.18) {
                Vec3 p = hand.add(flat.scale(-d * 0.6)).add(0, -d * 0.45, 0);
                lvl.sendParticles(c.channeled() ? AETHR : RUNE, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0);
            }
            return; // 0.10.4: a trilha nasce da lâmina no cliente (WeaponMarks)
        }
        if (t == WINDUP) strike(sp, lvl, c.channeled());
        else if (t > WINDUP && t <= WINDUP + 8) {
            // pós-imagem do arco se desfazendo em pó mineral
            Vec3 eye = sp.getEyePosition();
            for (int i = 0; i < 3; i++) {
                double a = sp.getRandom().nextDouble();
                Vec3 p = arc(eye, flat, right, a, 1.6);
                lvl.sendParticles(MINERAL, p.x, p.y - (t - WINDUP) * 0.06, p.z, 1, 0.05, 0.02, 0.05, 0);
            }
        }
    }

    /** Ponto do arco ascendente (baixo à direita → alto à esquerda), a uma distância dist à frente do olho. */
    private static Vec3 arc(Vec3 eye, Vec3 flat, Vec3 right, double a, double dist) {
        double ang = Math.PI * (0.15 + 0.7 * a);
        return eye.add(flat.scale(dist)).add(right.scale(Math.cos(ang) * 1.3)).add(0, -0.9 + 1.4 * a, 0);
    }

    private static void strike(ServerPlayer sp, ServerLevel lvl, boolean amp) {
        Vec3 eye = sp.getEyePosition();
        Vec3 look = sp.getLookAngle();
        Vec3 flat = new Vec3(look.x, Math.max(-0.35, Math.min(0.35, look.y)), look.z).normalize();
        Vec3 end = eye.add(flat.scale(REACH));
        var hit = lvl.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, sp));
        double len = hit.getLocation().distanceTo(eye); // o terreno interrompe a lâmina
        // estalo do contato + cauda breve
        lvl.playSound(null, sp.blockPosition(), OhmSounds.RESONANCE_CUT.get(), SoundSource.PLAYERS, 1.2f, amp ? 0.85f : 1.0f);
        lvl.playSound(null, sp.blockPosition(), net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.6f, 1.3f);
        if (amp) lvl.playSound(null, sp.blockPosition(), OhmSounds.HAMMER_ECHO.get(), SoundSource.PLAYERS, 0.5f, 1.6f); // cauda grave da forma com Energia
        WeaponFx.send(lvl, eye, WeaponFx.CUT, Arms.of(sp.getMainHandItem()), com.ohm.progress.Arts.shape(sp, com.ohm.progress.Family.ESPADA), eye, flat, len, amp ? 1 : 0);
        Sample.flair(sp, 1, 0, len, amp, flat);
        AABB sweep = new AABB(eye, eye.add(flat.scale(len))).inflate(1.1);
        for (LivingEntity e : lvl.getEntitiesOfClass(LivingEntity.class, sweep, e -> e != sp && e.isAlive() && !(e instanceof Survivor))) {
            Vec3 c = e.getBoundingBox().getCenter();
            double t = c.subtract(eye).dot(flat);
            if (t < 0 || t > len + e.getBbWidth() / 2) continue;
            double off = c.subtract(eye.add(flat.scale(t))).length();
            if (off > 1.1 + e.getBbWidth() / 2) continue;
            art(sp, e, DAMAGE);
            if (e instanceof Poised r) r.addPosture(amp ? CHANNEL_POSTURE : POSTURE);
            if (amp && e instanceof com.ohm.entity.Devorador d) d.breakPosture(CHANNEL_EXPOSE);
        }
        Journey.set(sp, Journey.data(sp).with(JourneyData.F_USED_TECHNIQUE));
    }
}
