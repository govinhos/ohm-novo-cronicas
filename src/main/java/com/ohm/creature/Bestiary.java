package com.ohm.creature;

import com.ohm.OhmMod;
import com.ohm.campaign.Guide;
import com.ohm.campaign.Guild;
import com.ohm.campaign.Journey;
import com.ohm.campaign.JourneyData;
import com.ohm.combat.Field;
import com.ohm.net.Payloads;
import com.ohm.registry.OhmAttachments;
import com.ohm.yard.Yard;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Set;

/**
 * Bestiário (0.9.2): o que cada personagem viu com os próprios olhos. Basta observar; matar só acrescenta uma linha. O
 * registro mora no anexo {@code ohm:bestiario}, uma entrada por espécie:
 *
 * <pre>golpes: bit n = golpe n visto · aberta: já viu a fraqueza · encontros · vencida · treinos · materiais: bit i = recompensa i</pre>
 *
 * <p>A Arena do Criador mostra espécies que o jogador ainda não viu; ela é um catálogo de trabalho e não escreve aqui sobre
 * criatura da campanha que ele não conhece.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Bestiary {
    public static final String BLOWS = "golpes", OPENED = "aberta", MET = "encontros", BEATEN = "vencida", TRAINED = "treinos", LOOT = "materiais";
    /** Ordem das páginas. */
    public static final List<String> PAGES = List.of(Creatures.SILEX, Creatures.DEVOURER, Creatures.BOAR, Creatures.HERON, Creatures.COPPER, Creatures.WHEEL, Creatures.BELL, Creatures.IVEN, Creatures.EZRAN);
    /** Espécies que por enquanto só existem no Pátio: treinar com elas é a única observação possível. */
    private static final Set<String> YARD_ONLY = Set.of(Creatures.BOAR, Creatures.HERON, Creatures.COPPER, Creatures.WHEEL, Creatures.BELL, Creatures.IVEN, Creatures.EZRAN);
    private static final double SIGHT = 20;
    private static final String SEEN = "ohm_vista_por";

    private Bestiary() {}

    private static CompoundTag tag(ServerPlayer sp) { return sp.getData(OhmAttachments.BESTIARY); }

    public static boolean knows(CompoundTag book, String page) { return book.contains(page); }

    /** O jogador comum pode treinar contra esta espécie? A mesma conta no painel e no servidor. */
    public static boolean trains(CompoundTag book, Species s) {
        return switch (s.access()) {
            case OPEN -> true;
            case SEEN -> knows(book, s.page());
            case BEATEN -> book.getCompound(s.page()).getInt(BEATEN) > 0;
        };
    }

    public static boolean trains(ServerPlayer sp, Species s) { return trains(tag(sp), s); }

    public static void sync(ServerPlayer sp) { PacketDistributor.sendToPlayer(sp, new Payloads.State("bestiario", tag(sp).copy())); }

    // ------------------------------------------------------------------ registro
    /** Entrada da espécie; cria a página na primeira vez e acende o ponto dourado do Guia. */
    private static CompoundTag page(ServerPlayer sp, String page, boolean tell) {
        CompoundTag book = tag(sp);
        if (book.contains(page)) return book.getCompound(page);
        CompoundTag t = new CompoundTag();
        book.put(page, t);
        CompoundTag g = Guild.tag(sp);
        g.putBoolean("bestiario", true);
        g.putInt("lidas", g.getInt("lidas") & ~(1 << Guide.Page.CRIATURAS.ordinal()));
        Guild.sync(sp);
        if (tell) Journey.say(sp, 1, "", "ohm.bestiario.nova");
        return t;
    }

    private static boolean raise(CompoundTag t, String key, int bits) {
        int old = t.getInt(key);
        if ((old | bits) == old) return false;
        t.putInt(key, old | bits);
        return true;
    }

    @SubscribeEvent
    public static void look(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 5 != 1 || !Field.allowed(sp) || sp.isSpectator() || !sp.isAlive()) return;
        if (Journey.data(sp).stage() < JourneyData.FREE) return;
        for (Mob m : sp.serverLevel().getEntitiesOfClass(Mob.class, sp.getBoundingBox().inflate(SIGHT, 8, SIGHT), e -> e instanceof Studied s && s.present() && e.isAlive())) {
            Studied s = (Studied) m;
            String page = s.species().page();
            boolean yard = Yard.owns(m);
            if (yard && !knows(tag(sp), page) || !sp.hasLineOfSight(m)) continue;
            CompoundTag t = page(sp, page, true);
            boolean news = false;
            if (!yard) {
                // A marca fica na criatura: recarregar o mundo não conta o mesmo encontro outra vez.
                CompoundTag by = m.getPersistentData().getCompound(SEEN);
                String me = sp.getStringUUID();
                if (!by.contains(me)) {
                    by.putBoolean(me, true);
                    m.getPersistentData().put(SEEN, by);
                    t.putInt(MET, t.getInt(MET) + 1);
                    news = true;
                }
            }
            if (s.showing() > 0) news |= raise(t, BLOWS, 1 << s.showing());
            if (s.opened()) news |= raise(t, OPENED, 1);
            if (news) sync(sp);
        }
    }

    /** Exercício terminado. Criatura da campanha ainda não vista não entra no livro por aqui. */
    public static void trained(ServerPlayer sp, Species s) {
        if (!knows(tag(sp), s.page()) && !YARD_ONLY.contains(s.page())) return;
        CompoundTag t = page(sp, s.page(), true);
        t.putInt(TRAINED, t.getInt(TRAINED) + 1);
        sync(sp);
    }

    /** Vencida na campanha: vale para quem a encontrou e estava por perto, não só para quem deu o último golpe. */
    @SubscribeEvent
    public static void fell(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Mob m) || !(m instanceof Studied s) || m.level().isClientSide() || Yard.owns(m)) return;
        CompoundTag by = m.getPersistentData().getCompound(SEEN);
        for (ServerPlayer sp : ((net.minecraft.server.level.ServerLevel) m.level()).players()) {
            if (!by.contains(sp.getStringUUID()) || sp.distanceToSqr(m) > 40 * 40) continue;
            CompoundTag t = page(sp, s.species().page(), true);
            t.putInt(BEATEN, t.getInt(BEATEN) + 1);
            sync(sp);
        }
    }

    /** Material na mão do viajante: a linha dele aparece na ficha de quem o deixa. */
    public static void material(ServerPlayer sp, ItemStack st) {
        if (st.isEmpty() || Yard.in(sp)) return;
        String id = BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
        for (String p : PAGES) {
            if (!knows(tag(sp), p)) continue;
            List<Species.Reward> l = Creatures.of(p).rewards();
            for (int i = 0; i < l.size(); i++) if (l.get(i).item().equals(id) && raise(tag(sp).getCompound(p), LOOT, 1 << i)) sync(sp);
        }
    }

    @SubscribeEvent
    public static void pickup(ItemEntityPickupEvent.Post event) { if (event.getPlayer() instanceof ServerPlayer sp) material(sp, event.getOriginalStack()); }

    /** Save anterior à 0.9.2 (ou vitória recebida de longe): o livro começa com o que a jornada já prova. */
    public static void settle(ServerPlayer sp) {
        JourneyData j = Journey.data(sp);
        if (j.crawlerResolved()) { CompoundTag t = page(sp, Creatures.SILEX, false); if (t.getInt(MET) == 0) t.putInt(MET, 1); }
        if (j.has(JourneyData.F_BOSS_DEFEATED)) {
            CompoundTag t = page(sp, Creatures.DEVOURER, false);
            if (t.getInt(MET) == 0) t.putInt(MET, 1);
            if (t.getInt(BEATEN) == 0) t.putInt(BEATEN, 1);
            raise(t, OPENED, 1);
        }
        if (Guild.tag(sp).getBoolean(Creatures.BOAR)) page(sp, Creatures.BOAR, false);
        for (ItemStack s : sp.getInventory().items) material(sp, s);
        sync(sp);
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) { if (event.getEntity() instanceof ServerPlayer sp) settle(sp); }
    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) { if (event.getEntity() instanceof ServerPlayer sp) sync(sp); }
}
