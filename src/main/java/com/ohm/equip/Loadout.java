package com.ohm.equip;

import com.ohm.OhmMod;
import com.ohm.compat.EpicFightServer;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 0.7.2 (doc 017, Equipamentos): escolha explícita de arma principal e secundária. A escolha é uma marca no próprio
 * item (componente {@code ohm:papel}), por isso acompanha a arma se ela mudar de lugar, é salva com o inventário e o
 * mesmo exemplar nunca ocupa os dois papéis. O servidor confere tudo; a ficha só pede.
 *
 * <p>Os papéis seguintes (acessórios, consumível, mochila) entram como novos valores de {@link Role}: nenhum deles
 * cria espaço próprio no jogador, porque Curios e Backpacked já guardam os itens deles.</p>
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Loadout {
    public enum Role {
        PRINCIPAL(1), SECUNDARIA(2);
        public final int id;
        Role(int id) { this.id = id; }
    }

    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, OhmMod.MOD_ID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ROLE = COMPONENTS.registerComponentType("papel",
            b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** 0.8.0: a lança tem a ponta de ferro da Patrulha (sem ela é a lança de treino). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> TIP = COMPONENTS.registerComponentType("ponta",
            b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    /** 0.9.0: a inscrição desta espada responde a este personagem (as cargas são dela). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> BOND = COMPONENTS.registerComponentType("vinculo",
            b -> b.persistent(net.minecraft.core.UUIDUtil.CODEC).networkSynchronized(net.minecraft.core.UUIDUtil.STREAM_CODEC));

    /** 0.10.0: encaixe da oficina nesta arma ou neste peitoral ({@link Fittings}). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> FITTING = COMPONENTS.registerComponentType("encaixe",
            b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** 0.10.0: arma emprestada pela Guilda, com quem a levou e a série do empréstimo. Quem lê é {@link Kit}. */
    public record Lent(UUID owner, int serial) {
        static final Codec<Lent> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.create(i -> i.group(
                net.minecraft.core.UUIDUtil.CODEC.fieldOf("de").forGetter(Lent::owner), Codec.INT.fieldOf("serie").forGetter(Lent::serial)).apply(i, Lent::new));
        static final net.minecraft.network.codec.StreamCodec<io.netty.buffer.ByteBuf, Lent> STREAM = net.minecraft.network.codec.StreamCodec.composite(
                net.minecraft.core.UUIDUtil.STREAM_CODEC, Lent::owner, ByteBufCodecs.VAR_INT, Lent::serial, Lent::new);
    }
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Lent>> LENT = COMPONENTS.registerComponentType("emprestada",
            b -> b.persistent(Lent.CODEC).networkSynchronized(Lent.STREAM));

    /** Fora de golpe a troca leva 0,3 s; durante um golpe, uma troca só fica guardada até a recuperação. */
    private static final int SWAP_TICKS = 6, SWAP_LIMIT = 60;
    private static final Map<UUID, int[]> pending = new HashMap<>(); // {pedido em, golpe terminou em}

    private Loadout() {}

    public static void init(IEventBus bus) {
        COMPONENTS.register(bus);
    }

    public static boolean weapon(ItemStack s) {
        if (s.isEmpty()) return false;
        if (com.ohm.combat.Arms.of(s) != null) return true;
        var it = s.getItem();
        return it instanceof net.minecraft.world.item.SwordItem || it instanceof net.minecraft.world.item.AxeItem
                || it instanceof net.minecraft.world.item.TridentItem || it instanceof net.minecraft.world.item.ProjectileWeaponItem;
    }

    public static int roleOf(ItemStack s) {
        return s.isEmpty() ? 0 : s.getOrDefault(ROLE.get(), 0);
    }

    /** Lugar da arma deste papel na bolsa (0–8 cinto, 9–35 bolsa), ou −1. Sem escolha, vale a ordem do cinto. */
    public static int slotOf(Inventory inv, Role role) {
        for (int i = 0; i < inv.items.size(); i++) if (roleOf(inv.items.get(i)) == role.id && weapon(inv.items.get(i))) return i;
        int skip = role == Role.PRINCIPAL ? 0 : hasRole(inv, Role.PRINCIPAL) ? 0 : 1;
        for (int i = 0; i < Inventory.getSelectionSize(); i++) {
            ItemStack s = inv.items.get(i);
            if (weapon(s) && roleOf(s) == 0 && skip-- == 0) return i; // nunca a que já tem o outro papel
        }
        return -1;
    }

    /** Lugar da outra arma do par quando uma das duas está na mão; −1 sem par. */
    public static int reserveSlot(Inventory inv) {
        int first = slotOf(inv, Role.PRINCIPAL), second = slotOf(inv, Role.SECUNDARIA);
        return inv.selected == first ? second : inv.selected == second ? first : -1;
    }

    /** Arma trazida à mão por um instante (golpe de apoio): de onde saiu e o que deu lugar a ela. */
    public record Loan(int from, int to, ItemStack held) {}

    public static Loan lend(ServerPlayer sp, int to) {
        Inventory inv = sp.getInventory();
        Loan l = new Loan(inv.selected, to, inv.getSelected());
        bring(sp, to);
        return l;
    }

    /** Desfaz o empréstimo só se nada mudou de lugar no meio; senão fica como o jogador deixou. */
    public static void giveBack(ServerPlayer sp, Loan l) {
        Inventory inv = sp.getInventory();
        if (Inventory.isHotbarSlot(l.to)) {
            if (inv.selected == l.to) bring(sp, l.from);
        } else if (inv.selected == l.from && inv.items.get(l.to) == l.held) bring(sp, l.to);
    }

    private static boolean hasRole(Inventory inv, Role role) {
        for (ItemStack s : inv.items) if (roleOf(s) == role.id && weapon(s)) return true;
        return false;
    }

    /** Pedido da ficha: papel e espaço do contêiner do jogador (9–44); espaço 0 limpa o papel. */
    public static void assign(ServerPlayer sp, int packed) {
        int role = packed >> 8, slot = packed & 0xFF;
        if (role != Role.PRINCIPAL.id && role != Role.SECUNDARIA.id) return;
        ItemStack st = ItemStack.EMPTY;
        if (slot != 0) {
            if (slot < 9 || slot > 44) return;
            st = sp.inventoryMenu.getSlot(slot).getItem();
            if (!weapon(st)) return;
        }
        for (ItemStack s : sp.getInventory().items) if (roleOf(s) == role) s.remove(ROLE.get());
        if (!st.isEmpty()) st.set(ROLE.get(), role);
        sp.inventoryMenu.broadcastChanges();
    }

    /** Tecla C: pede a troca principal ↔ secundária. Um pedido por vez. */
    public static void requestSwap(ServerPlayer sp) {
        if (!sp.isAlive() || sp.isSpectator() || com.ohm.campaign.Talk.busy(sp) || com.ohm.combat.Manifest.barred(sp)) return;
        if (slotOf(sp.getInventory(), Role.PRINCIPAL) < 0 && weapon(sp.getOffhandItem())) { recover(sp); return; }
        if (resting(sp)) { refuse(sp); return; } // antes do Passo atrás: a espera não gasta a janela dele
        int to = target(sp.getInventory());
        if (to >= 0 && com.ohm.combat.Aerial.swaps(sp, com.ohm.combat.Arms.of(sp.getInventory().items.get(to)))) { pending.remove(sp.getUUID()); apply(sp); com.ohm.combat.Aerial.swapped(sp); return; } // 0.10.15: no ar, da Foice para a Marreta
        if (to >= 0 && to != sp.getInventory().selected && com.ohm.combat.Clash.swaps(sp, com.ohm.combat.Arms.of(sp.getInventory().items.get(to)))) { pending.remove(sp.getUUID()); apply(sp); com.ohm.combat.Clash.swapped(sp); return; } // 0.10.25: depois de um aparo azul, a outra arma entra golpeando
        if (!com.ohm.combat.Arms.scripted(sp) && com.ohm.progress.Arts.stepBack(sp)) { pending.remove(sp.getUUID()); apply(sp); return; } // Passo atrás
        pending.putIfAbsent(sp.getUUID(), new int[] {sp.server.getTickCount(), sp.server.getTickCount()});
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (pending.isEmpty() || !(event.getEntity() instanceof ServerPlayer sp)) return;
        int[] p = pending.get(sp.getUUID());
        if (p == null) return;
        int now = sp.server.getTickCount();
        if (EpicFightServer.isAttack(EpicFightServer.animation(sp))) p[1] = now - SWAP_TICKS + 1; // golpe: sai na recuperação
        if (now - p[0] > SWAP_LIMIT || !sp.isAlive()) { pending.remove(sp.getUUID()); return; }
        if (now - p[1] < SWAP_TICKS) return;
        pending.remove(sp.getUUID());
        apply(sp);
    }

    /** Na hora de trocar os itens são conferidos de novo: algo pode ter saído da bolsa durante a espera. */
    private static void apply(ServerPlayer sp) {
        Inventory inv = sp.getInventory();
        int to = target(inv);
        if (resting(sp)) { refuse(sp); return; }
        if (to < 0 || to == inv.selected || com.ohm.combat.Arms.scripted(sp)) return;
        var before = com.ohm.combat.Arms.of(sp.getMainHandItem());
        bring(sp, to);
        renew(sp, before, com.ohm.combat.Arms.of(sp.getMainHandItem()));
        sp.level().playSound(null, sp.blockPosition(), net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_CHAIN.value(), net.minecraft.sounds.SoundSource.PLAYERS, 0.5f, 1.2f);
    }

    /** 0.10.3 (doc 025 §3): trocar entre duas armas diferentes enche o vigor, uma vez a cada 12 s. */
    public static final int RENEW = 240;
    private static final java.util.Map<UUID, Integer> renewed = new java.util.HashMap<>();

    /** Só chega aqui a troca já feita pelo servidor, a pedido da tecla. Bolsa aberta, número do cinto e troca cancelada não passam. */
    private static void renew(ServerPlayer sp, com.ohm.combat.Arms.Profile from, com.ohm.combat.Arms.Profile to) {
        if (from == null || to == null || from == to || !com.ohm.combat.Field.allowed(sp)) return;
        if (restLeft(sp) > 0 || com.ohm.combat.Juggle.in(sp)) return; // no ar a troca não enche nada, nem gasta o fôlego guardado
        renewed.put(sp.getUUID(), sp.server.getTickCount() + RENEW);
        com.ohm.combat.Vigor.restore(sp, 100);
        tell(sp, "folego:", RENEW);
        sp.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, sp.getX(), sp.getY() + 1, sp.getZ(), 8, 0.35, 0.5, 0.35, 0.02);
    }

    private static void tell(ServerPlayer sp, String what, int left) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, new com.ohm.net.Payloads.Cine(what + left));
    }

    private static int restLeft(ServerPlayer sp) { return Math.max(0, renewed.getOrDefault(sp.getUUID(), 0) - sp.server.getTickCount()); }

    /** Lugar que C traria à mão agora, ou −1. */
    private static int target(Inventory inv) {
        int first = slotOf(inv, Role.PRINCIPAL), second = slotOf(inv, Role.SECUNDARIA);
        return inv.selected == first && second >= 0 ? second : first >= 0 ? first : second;
    }

    /** 0.10.4 (doc 026): na espera, C não troca entre duas armas. Voltar de uma poção ou da mão vazia para a arma continua livre, sem vigor. */
    private static boolean resting(ServerPlayer sp) {
        int to = target(sp.getInventory());
        return to >= 0 && restLeft(sp) > 0 && com.ohm.combat.Arms.of(sp.getMainHandItem()) != null && com.ohm.combat.Arms.of(sp.getInventory().items.get(to)) != null;
    }

    private static void refuse(ServerPlayer sp) {
        pending.remove(sp.getUUID());
        tell(sp, "folego_nega:", restLeft(sp));
    }

    /** Mão firme: adianta a espera em curso. Sem espera não guarda crédito. */
    public static void hasten(ServerPlayer sp, int ticks) {
        int left = restLeft(sp);
        if (left <= 0) return;
        renewed.merge(sp.getUUID(), -ticks, Integer::sum);
        tell(sp, "folego_pula:", Math.max(0, left - ticks));
    }

    /** Sair e voltar não zera a espera, e a HUD volta a mostrá-la. */
    @SubscribeEvent
    public static void back(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        if (restLeft(sp) > 0) tell(sp, "folego:", restLeft(sp));
    }

    @SubscribeEvent
    public static void closed(net.neoforged.neoforge.event.server.ServerStoppedEvent event) { renewed.clear(); }

    /** Põe na mão a arma deste lugar da bolsa. */
    static void bring(ServerPlayer sp, int to) {
        Inventory inv = sp.getInventory();
        if (Inventory.isHotbarSlot(to)) {
            inv.selected = to;
            sp.connection.send(new ClientboundSetCarriedItemPacket(to));
        } else { // está na bolsa: troca de lugar com o que está na mão (nada é criado nem perdido)
            ItemStack held = inv.items.get(inv.selected);
            inv.items.set(inv.selected, inv.items.get(to));
            inv.items.set(to, held);
            sp.inventoryMenu.broadcastChanges();
        }
    }

    // ------------------------------------------------------------------ mão secundária (0.8.0, doc 018 §5)
    /** Na campanha a arma não vai para a mão secundária, por nenhuma tecla: o F é do golpe de apoio. */
    @SubscribeEvent
    public static void swapHands(net.neoforged.neoforge.event.entity.living.LivingSwapItemsEvent.Hands event) {
        if (event.getEntity() instanceof ServerPlayer sp && com.ohm.combat.Field.allowed(sp)) event.setCanceled(true);
    }

    /**
     * Save antigo com a arma na mão secundária: só a pedido do jogador (ficha ou C). Com espaço livre ela vai para lá;
     * sem espaço, a troca é direta com o que está na mão principal. Nada é apagado, largado ou copiado.
     */
    public static void recover(ServerPlayer sp) {
        Inventory inv = sp.getInventory();
        ItemStack off = inv.offhand.get(0);
        if (!weapon(off)) return;
        int free = inv.getFreeSlot(), to = free >= 0 ? free : inv.selected;
        inv.offhand.set(0, free >= 0 ? ItemStack.EMPTY : inv.items.get(to));
        inv.items.set(to, off);
        if (Inventory.isHotbarSlot(to)) bring(sp, to);
        sp.inventoryMenu.broadcastChanges();
        com.ohm.campaign.Journey.say(sp, 1, "", "ohm.dica.mao.recuperada");
    }

    private static final java.util.Set<UUID> offered = new java.util.HashSet<>();

    /** Uma vez por entrada no mundo: avisa que a arma ficou na outra mão e como trazê-la. */
    public static void offerRecovery(ServerPlayer sp) {
        if (weapon(sp.getOffhandItem()) && offered.add(sp.getUUID())) com.ohm.campaign.Journey.say(sp, 1, "", "ohm.dica.mao.oferta");
    }

    /** Arma largada deixa de ser a principal ou a secundária de alguém. */
    @SubscribeEvent
    public static void toss(ItemTossEvent event) {
        ItemStack s = event.getEntity().getItem();
        if (roleOf(s) != 0) { s.remove(ROLE.get()); event.getEntity().setItem(s); }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        pending.remove(event.getEntity().getUUID());
        offered.remove(event.getEntity().getUUID());
    }
}
