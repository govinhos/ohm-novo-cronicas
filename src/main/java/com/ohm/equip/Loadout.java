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
 * <p>0.10.41 (orientação 060): os dois papéis são os dois espaços fixos de combate, A (principal) e B (secundária). O par
 * não depende mais da ordem do cinto nem do que está na mão: com uma poção, uma ferramenta ou uma terceira arma na mão, os
 * espaços continuam os mesmos e o último usado fica lembrado ({@link #space}). Os valores salvos não mudaram.</p>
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

    private static final String SPACE = "ohm:espaco";

    /** O espaço em uso: o da arma na mão ou, com outra coisa na mão, o último que esteve nela. Vale nos dois lados. */
    public static Role space(net.minecraft.world.entity.player.Player p) {
        Inventory inv = p.getInventory();
        for (Role r : Role.values()) if (slotOf(inv, r) == inv.selected) return r;
        return p.getPersistentData().getInt(SPACE) == Role.SECUNDARIA.id ? Role.SECUNDARIA : Role.PRINCIPAL;
    }

    public static Role other(Role r) { return r == Role.PRINCIPAL ? Role.SECUNDARIA : Role.PRINCIPAL; }

    /** Lugar da arma do espaço que não está em uso; −1 se ele está vazio. */
    public static int reserveSlot(Inventory inv) {
        int at = slotOf(inv, other(space(inv.player)));
        return at == inv.selected ? -1 : at;
    }

    /** Inimigo atento a até 16 blocos: roda e números do cinto passam a obedecer aos dois espaços. A mesma conta nos dois lados. */
    public static boolean threatened(net.minecraft.world.entity.player.Player p) {
        return !p.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(16), e -> e.isAlive()
                && (e instanceof com.ohm.entity.Devorador || e instanceof com.ohm.combat.Poised q && q.state() != com.ohm.entity.Rastejante.FLEE)).isEmpty();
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

    /** Valor de espaço que quer dizer "a arma que está no cursor". */
    public static final int CARRIED = 0xFF;

    /**
     * 0.10.41: pedido da ficha. Põe a arma no espaço escolhido; a que estava nele fica no lugar de onde a nova saiu, e por isso
     * nada é criado, perdido ou largado. Se a arma já é do outro espaço, os dois trocam entre si. Lugar 0 esvazia o espaço.
     */
    public static void equip(ServerPlayer sp, int packed) {
        int id = packed >> 8, slot = packed & 0xFF;
        if (id != Role.PRINCIPAL.id && id != Role.SECUNDARIA.id || !sp.isAlive() || sp.isSpectator() || sp.containerMenu != sp.inventoryMenu || com.ohm.combat.Arms.scripted(sp)) return;
        Role role = id == Role.PRINCIPAL.id ? Role.PRINCIPAL : Role.SECUNDARIA;
        Inventory inv = sp.getInventory();
        int old = slotOf(inv, role);
        if (slot == 0) {
            if (old < 0) return;
            int free = old > 8 ? old : pocket(inv);
            if (free < 0) { com.ohm.campaign.Journey.say(sp, 1, "", "ohm.dica.sem_espaco"); return; }
            ItemStack s = inv.items.get(old);
            inv.items.set(old, ItemStack.EMPTY);
            inv.items.set(free, s);
            unmark(inv, role);
        } else if (slot == CARRIED) {
            ItemStack s = sp.inventoryMenu.getCarried();
            int to = old >= 0 ? old : belt(inv);
            if (!weapon(s) || to < 0) return;
            ItemStack back = inv.items.get(to);
            unmark(inv, role);
            if (!back.isEmpty()) back.remove(ROLE.get());
            s.set(ROLE.get(), role.id);
            inv.items.set(to, s);
            sp.inventoryMenu.setCarried(back);
        } else {
            if (slot < 9 || slot > 44) return;
            int from = slot > 35 ? slot - 36 : slot, twin = slotOf(inv, other(role));
            ItemStack s = inv.items.get(from);
            if (!weapon(s) || from == old) { if (from == old && old >= 0) { unmark(inv, role); s.set(ROLE.get(), role.id); } sp.inventoryMenu.broadcastChanges(); return; }
            ItemStack was = old < 0 ? ItemStack.EMPTY : inv.items.get(old);
            unmark(inv, role);
            if (from == twin) unmark(inv, other(role));
            s.set(ROLE.get(), role.id);
            if (from == twin) { if (!was.isEmpty()) was.set(ROLE.get(), other(role).id); }
            else {
                int to = old >= 0 ? old : from > 8 ? belt(inv) : from;
                if (to >= 0 && to != from) { inv.items.set(from, inv.items.get(to)); inv.items.set(to, s); }
            }
        }
        sp.inventoryMenu.broadcastChanges();
    }

    private static void unmark(Inventory inv, Role role) { for (ItemStack s : inv.items) if (roleOf(s) == role.id) s.remove(ROLE.get()); }
    private static int belt(Inventory inv) { for (int i = 0; i < 9; i++) if (inv.items.get(i).isEmpty()) return i; return -1; }
    private static int pocket(Inventory inv) { for (int i = 9; i < inv.items.size(); i++) if (inv.items.get(i).isEmpty()) return i; return -1; }

    /**
     * Mantém o par inteiro: marca repetida cai, espaço vazio recebe a próxima arma da campanha que estiver no cinto (era o que já
     * valia sem escolha) e a terceira em diante desce para a mochila, se houver lugar. Arma comum do jogo, ferramenta e
     * consumível ficam onde estão. Com algo no cursor, recipiente aberto ou gesto em curso, espera.
     */
    private static void settle(ServerPlayer sp) {
        if (!sp.isAlive() || sp.containerMenu != sp.inventoryMenu || !sp.inventoryMenu.getCarried().isEmpty() || !com.ohm.combat.Field.allowed(sp) || com.ohm.combat.Arms.scripted(sp)) return;
        Inventory inv = sp.getInventory();
        boolean changed = false;
        for (Role r : Role.values()) {
            int keep = roleOf(inv.getSelected()) == r.id ? inv.selected : -1;
            for (int i = 0; i < inv.items.size(); i++) {
                ItemStack s = inv.items.get(i);
                if (roleOf(s) != r.id) continue;
                if (weapon(s) && (keep < 0 || keep == i)) keep = i;
                else { s.remove(ROLE.get()); changed = true; }
            }
            for (int i = 0; i < 9 && keep < 0; i++) {
                ItemStack s = inv.items.get(i);
                if (roleOf(s) == 0 && com.ohm.combat.Arms.of(s) != null) { s.set(ROLE.get(), r.id); keep = i; changed = true; }
            }
        }
        for (int i = 0; i < 9; i++) {
            ItemStack s = inv.items.get(i);
            if (i == inv.selected || roleOf(s) != 0 || com.ohm.combat.Arms.of(s) == null) continue;
            int to = pocket(inv);
            if (to < 0) break;
            inv.items.set(to, s);
            inv.items.set(i, ItemStack.EMPTY);
            changed = true;
        }
        if (changed) sp.inventoryMenu.broadcastChanges();
    }

    /** Lembra o espaço em uso (nos dois lados) e confere o par duas vezes por segundo. */
    @SubscribeEvent
    public static void pair(PlayerTickEvent.Post event) {
        var p = event.getEntity();
        int r = roleOf(p.getMainHandItem());
        if (r == Role.PRINCIPAL.id || r == Role.SECUNDARIA.id) { if (p.getPersistentData().getInt(SPACE) != r && !(p instanceof ServerPlayer s && com.ohm.combat.Support.active(s))) p.getPersistentData().putInt(SPACE, r); }
        if (p instanceof ServerPlayer sp && sp.tickCount % 10 == 3) settle(sp);
    }

    /** Tecla C ou roda do mouse em combate: pede a troca A ↔ B. Um pedido por vez. */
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

    /** Lugar que C traria à mão agora, ou −1: do par na mão, o outro; de qualquer outra coisa, o último espaço usado. */
    public static int target(Inventory inv) {
        Role in = space(inv.player);
        int here = slotOf(inv, in), there = slotOf(inv, other(in));
        return here < 0 || here == inv.selected && there >= 0 ? there : here;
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
