package com.ohm.progress;

import com.ohm.OhmMod;
import com.ohm.campaign.Havenfall;
import com.ohm.campaign.Journey;
import com.ohm.campaign.JourneyData;
import com.ohm.campaign.Layout;
import com.ohm.campaign.Mirante;
import com.ohm.campaign.Rest;
import com.ohm.campaign.Tutorial;
import com.ohm.combat.Arms;
import com.ohm.combat.Strikes;
import com.ohm.entity.Devorador;
import com.ohm.entity.Rastejante;
import com.ohm.equip.Loadout;
import com.ohm.net.Payloads;
import com.ohm.registry.OhmAttachments;
import com.ohm.yard.Lab;
import com.ohm.yard.Yard;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Progressão do personagem (0.9.0, doc 019 §Progressão): maestria por família, nível da jornada e nós aprendidos.
 *
 * <p>A experiência vem do encontro resolvido, nunca do golpe. Cada encontro da campanha tem uma chave e paga uma vez por
 * personagem, então repetir, recarregar ou derrotar de novo no pátio não rende nada. Quem não tem chave não paga. A
 * parte de cada um é medida pelo que fez: dano causado e defesas acertadas, com a família que estava na mão.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Progress {
    public static final int COMMON = 10, ELITE = 25, BOSS = 50;

    /** Participação de um jogador num encontro: dano por família e defesas por família. */
    private static final class Share {
        final float[] damage = new float[Family.values().length];
        final int[] defence = new int[Family.values().length];
        float total() { float s = 0; for (float d : damage) s += d; return s; }
        int saves() { int s = 0; for (int d : defence) s += d; return s; }
        /** Uma defesa certa vale o mesmo que um corte: quem protege o grupo também aprende. */
        float weight(int f) { return damage[f] + defence[f] * 6f; }
    }

    private static final Map<UUID, Map<UUID, Share>> shares = new HashMap<>();

    private Progress() {}

    /** O que vale agora: a cópia de treino da Arena, se houver, ou o progresso da campanha. Só para ler. */
    public static Mastery of(ServerPlayer sp) { Mastery m = Lab.mastery(sp); return m == null ? saved(sp) : m; }

    /** O progresso da campanha. Tudo o que grava passa por aqui. */
    public static Mastery saved(ServerPlayer sp) { return new Mastery(sp.getData(OhmAttachments.MASTERY)); }

    /** O nó vale agora? Aprendido, fundamental, ou emprestado pelo "Experimentar" do pátio. */
    public static boolean has(ServerPlayer sp, Node n) { return Yard.preview(sp) == n || of(sp).has(n); }

    public static void sync(ServerPlayer sp) {
        PacketDistributor.sendToPlayer(sp, new Payloads.State("maestria", of(sp).tag().copy()));
    }

    // ------------------------------------------------------------------ participação
    private static Share share(LivingEntity foe, ServerPlayer sp) {
        return shares.computeIfAbsent(foe.getUUID(), k -> new HashMap<>()).computeIfAbsent(sp.getUUID(), k -> new Share());
    }

    /** Chave do encontro (paga uma vez por personagem) ou null se este inimigo não rende experiência. */
    private static String keyOf(LivingEntity foe) {
        if (Yard.owns(foe)) return null;
        if (foe instanceof Devorador) return "devorador";
        if (foe instanceof Rastejante r) {
            if (r.young()) { int l = Tutorial.lessonOf(r); return l == 0 ? null : "jovem:" + l; }
            if (r.blocker()) return "curva:" + r.style();
        }
        return null;
    }

    @SubscribeEvent
    public static void damage(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer sp) || event.getNewDamage() <= 0 || keyOf(event.getEntity()) == null) return;
        Arms.Profile arm = Arms.of(sp.getMainHandItem()); // no golpe de apoio a reserva está na mão: a conta sai certa sozinha
        if (arm != null) share(event.getEntity(), sp).damage[arm.family().ordinal()] += event.getNewDamage();
    }

    /** Aparo, bloqueio pago ou esquiva perfeita contra este inimigo. */
    public static void defended(ServerPlayer sp, LivingEntity foe, Strikes.Result r) {
        if (r != Strikes.Result.PARRIED && r != Strikes.Result.PERFECT_DODGE && r != Strikes.Result.BLOCKED || keyOf(foe) == null) return;
        Arms.Profile arm = Arms.of(sp.getMainHandItem());
        if (arm != null) share(foe, sp).defence[arm.family().ordinal()]++;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel lvl)) return;
        Map<UUID, Share> m = shares.remove(event.getEntity().getUUID());
        String key = m == null ? null : keyOf(event.getEntity());
        if (key == null) return;
        int worth = event.getEntity() instanceof Devorador ? BOSS : COMMON;
        float max = event.getEntity().getMaxHealth();
        m.forEach((id, s) -> {
            ServerPlayer sp = lvl.getServer().getPlayerList().getPlayer(id);
            if (sp == null || s.total() < max * 0.1f && s.saves() < 2) return; // só encostou: não conta
            if (saved(sp).mark(key)) award(sp, s, worth);
        });
    }

    /** Uma família leva tudo; com participação real de outra (15% ou mais), 3/5 para a predominante e 2/5 para a segunda. */
    private static void award(ServerPlayer sp, Share s, int worth) {
        int first = 0, second = -1;
        float all = 0;
        for (int f = 0; f < s.damage.length; f++) { all += s.weight(f); if (s.weight(f) > s.weight(first)) first = f; }
        for (int f = 0; f < s.damage.length; f++) if (f != first && s.weight(f) >= all * 0.15f && (second < 0 || s.weight(f) > s.weight(second))) second = f;
        int main = second < 0 ? worth : Math.round(worth * 0.6f);
        give(sp, Family.values()[first], main);
        if (second >= 0) give(sp, Family.values()[second], worth - main);
        sync(sp);
    }

    @SubscribeEvent
    public static void gone(EntityLeaveLevelEvent event) {
        // Descarregar não apaga a conta de quem continua vivo (o Devorador volta com o trecho); só o que foi removido de vez.
        var why = event.getEntity().getRemovalReason();
        if (!event.getLevel().isClientSide() && why != null && why.shouldDestroy() && event.getEntity() instanceof LivingEntity l && !l.isDeadOrDying())
            shares.remove(l.getUUID());
    }

    // ------------------------------------------------------------------ entrega
    private static void give(ServerPlayer sp, Family f, int xp) {
        Mastery m = saved(sp);
        int before = m.grade(f);
        m.addXp(f, xp);
        toast(sp, f.id, xp, m.grade(f) > before ? m.grade(f) : 0);
    }

    /** Marco da jornada: vale uma vez por personagem, mesmo se a condição já era verdadeira antes desta versão. */
    public static void milestone(ServerPlayer sp, String key, int xp) {
        Mastery m = saved(sp);
        if (!m.mark("marco:" + key)) return;
        int before = m.level();
        m.addJourney(xp);
        toast(sp, "jornada", xp, m.level() > before ? m.level() : 0);
        sync(sp);
    }

    /** Prova do Garrick: 40 na família que o personagem mais usou, uma vez, mesmo com arma emprestada. */
    public static void trial(ServerPlayer sp, Family f) {
        if (!saved(sp).mark("prova")) return;
        give(sp, f, 40);
        sync(sp);
    }

    private static void toast(ServerPlayer sp, String what, int xp, int up) {
        CompoundTag t = new CompoundTag();
        t.putString("de", what);
        t.putInt("xp", xp);
        t.putInt("sobe", up);
        PacketDistributor.sendToPlayer(sp, new Payloads.State("ganho", t));
        if (up > 0) sp.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1f, 0.8f);
    }

    // ------------------------------------------------------------------ marcos que já existiam na 0.8.0
    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        Mastery m = saved(sp);
        if (m.mark("migrado") && Journey.data(sp).has(JourneyData.F_BOSS_DEFEATED)) {
            m.mark("devorador"); // já venceu: recebe um crédito fixo e não volta a receber pelo mesmo chefe
            m.addXp(Family.ESPADA, 40);
        }
        if (!m.valid(m.nodes())) m.nodes(0); // árvore mudou de forma entre versões: os pontos voltam inteiros
        sync(sp);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 40 != 7 || sp.level().dimension() != Layout.ELDHOLLOW) return;
        JourneyData d = Journey.data(sp);
        if (d.has(JourneyData.F_CITY_DONE)) milestone(sp, "chamado", 50);
        if (d.has(JourneyData.F_CITY_DONE) && (d.has(JourneyData.F_RESCUED) || d.has(JourneyData.F_WRECK_MARKED))) milestone(sp, "ferido", 30);
        if (Mirante.seen(sp)) milestone(sp, "mirante", 20);
    }

    // ------------------------------------------------------------------ pedidos da ficha
    public static void learn(ServerPlayer sp, int id) {
        Node n = Node.byId(id);
        if (Lab.of(sp) != null) { Lab.toggle(sp, n); return; }
        Mastery m = saved(sp);
        if (n == null || !m.canLearn(n) || Yard.in(sp) || Rest.inCombat(sp)) return;
        if (m.swaps(n)) { // trocar de ramo não custa ponto, mas pede cidade ou fogueira
            if (!safe(sp)) { Journey.say(sp, 1, "", "ohm.arvore.inseguro"); return; }
            m.nodes(m.nodes() & ~n.rival().bit());
        }
        m.nodes(m.nodes() | n.bit());
        sp.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1f, 1.2f);
        sync(sp);
    }

    /** Lugar seguro para refazer a árvore: a cidade, o pátio ou uma fogueira da campanha, sem luta por perto. */
    public static boolean safe(ServerPlayer sp) {
        return !Rest.inCombat(sp) && (Havenfall.contains(sp.getX(), sp.getZ()) || Rest.nearFire(sp));
    }

    public static void respec(ServerPlayer sp, int tree) {
        if (Lab.of(sp) != null) { Lab.ask(sp, Lab.CLEAR + tree); return; }
        if (tree < 0 || tree >= Node.Tree.values().length || Yard.in(sp)) return;
        if (!safe(sp)) { Journey.say(sp, 1, "", "ohm.arvore.inseguro"); return; }
        Mastery m = saved(sp);
        long keep = m.nodes();
        for (Node n : Node.Tree.values()[tree].nodes()) keep &= ~n.bit();
        m.nodes(keep);
        sync(sp);
    }

    /** Conjunto = os nós, a família da principal e a da reserva. Nunca copia item: ao usar, procura na bolsa. */
    public static void saveSet(ServerPlayer sp, int i) {
        if (i < 0 || i >= Mastery.SETS || Yard.in(sp) && !Lab.usable(sp)) return;
        CompoundTag s = new CompoundTag();
        s.putLong("nos", of(sp).nodes());
        s.putString("p", idAt(sp, Loadout.Role.PRINCIPAL));
        s.putString("s", idAt(sp, Loadout.Role.SECUNDARIA));
        s.putBoolean("ok", true);
        of(sp).set(i, s);
        sync(sp);
    }

    private static String idAt(ServerPlayer sp, Loadout.Role r) {
        int slot = Loadout.slotOf(sp.getInventory(), r);
        Arms.Profile a = slot < 0 ? null : Arms.of(sp.getInventory().items.get(slot));
        return a == null ? "" : a.id();
    }

    public static void useSet(ServerPlayer sp, int i) {
        if (i < 0 || i >= Mastery.SETS || Yard.in(sp) && !Lab.usable(sp)) return;
        Mastery m = of(sp);
        CompoundTag s = m.set(i);
        if (!s.getBoolean("ok")) return;
        if (Lab.of(sp) == null && !safe(sp)) { Journey.say(sp, 1, "", "ohm.arvore.inseguro"); return; }
        if (m.valid(s.getLong("nos"))) m.nodes(s.getLong("nos"));
        boolean all = equip(sp, s.getString("p"), Loadout.Role.PRINCIPAL) & equip(sp, s.getString("s"), Loadout.Role.SECUNDARIA);
        Journey.say(sp, 1, "", all ? "ohm.arvore.conjunto.pronto" : "ohm.arvore.conjunto.falta");
        Lab.loaded(sp);
        sync(sp);
    }

    private static boolean equip(ServerPlayer sp, String id, Loadout.Role role) {
        if (id.isEmpty()) return true;
        var items = sp.getInventory().items;
        for (int k = 0; k < items.size(); k++) {
            ItemStack st = items.get(k);
            Arms.Profile a = Arms.of(st);
            if (a == null || !a.id().equals(id)) continue;
            Loadout.assign(sp, role.id << 8 | (k < 9 ? 36 + k : k));
            return true;
        }
        return false;
    }
}
