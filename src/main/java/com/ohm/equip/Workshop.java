package com.ohm.equip;

import com.ohm.OhmMod;
import com.ohm.campaign.Journey;
import com.ohm.campaign.Rest;
import com.ohm.combat.Arms;
import com.ohm.combat.Field;
import com.ohm.entity.Rastejante;
import com.ohm.net.Payloads;
import com.ohm.registry.OhmItems;
import com.ohm.yard.Arena;
import com.ohm.yard.Yard;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Oficina (0.10.0, orientação 024): abre na bigorna da forja e na bancada do pátio. A tela pede; aqui se confere lugar, combate,
 * empréstimo e material antes de gastar qualquer coisa. Na Arena do criador os encaixes são de teste: nada é cobrado, nada volta
 * como material, e a saída devolve a bolsa de antes.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Workshop {
    /** Peça feita na bancada que vai para a bolsa. */
    public record Craft(String id, Supplier<? extends Item> item, List<Fittings.Part> cost) {
        public String key() { return "item.ohm." + id; }
    }
    public static final List<Craft> CRAFTS = List.of(
            new Craft("sola_abafada", OhmItems.SOLA_ABAFADA, List.of(Fittings.part(OhmItems.FLINT_PLATE, 2), Fittings.part(OhmItems.VIBRATIONAL_MEMBRANE, 1))),
            new Craft("isca_sonora", OhmItems.ISCA_SONORA, List.of(Fittings.part(OhmItems.VIBRATIONAL_MEMBRANE, 1))));
    public static final String REDO = "recuperar_sola";
    /** 0.10.8: martelo ou foice de treino antigos viram a versão grande, também de treino. Sem custo e sem perder nada. */
    public static final String CONVERT = "converter";
    public static final List<Fittings.Part> REDO_COST = List.of(Fittings.part(OhmItems.FLINT_PLATE, 1));

    private static final Map<UUID, BlockPos> bench = new HashMap<>();
    /** Onde cada um estava um segundo atrás: a sola só gasta com quem anda. */
    private static final Map<UUID, Vec3> steps = new HashMap<>();

    private Workshop() {}

    private static boolean bench(BlockState s) { return s.is(BlockTags.ANVIL) || s.is(Blocks.SMITHING_TABLE); }
    /** Arena do criador: tudo é simulado. */
    private static boolean trial(ServerPlayer sp) { return Yard.in(sp) && Arena.creator(sp); }

    // ------------------------------------------------------------------ abrir
    @SubscribeEvent
    public static void click(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || event.getHand() != InteractionHand.MAIN_HAND || !Field.allowed(sp) || Yard.in(sp)) return;
        if (!bench(sp.level().getBlockState(event.getPos()))) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        bench.put(sp.getUUID(), event.getPos().immutable());
        send(sp, true);
    }

    public static void open(ServerPlayer sp) { if (trial(sp)) send(sp, true); }

    private static void send(ServerPlayer sp, boolean open) {
        CompoundTag t = new CompoundTag();
        t.putBoolean("abrir", open);
        t.putBoolean("teste", trial(sp));
        t.put("deposito", Spoils.stock(sp));
        PacketDistributor.sendToPlayer(sp, new Payloads.State("oficina", t));
    }

    // ------------------------------------------------------------------ pedidos
    /** Peça em que este encaixe entraria: a arma na mão ou o peitoral vestido. A mesma escolha na tela. */
    public static ItemStack target(net.minecraft.world.entity.LivingEntity p, boolean suit) { return suit ? p.getItemBySlot(EquipmentSlot.CHEST) : p.getMainHandItem(); }

    /** @param what {@code oficina:} seguido do id do encaixe, da peça, "tirar" (arg 1: traje) ou "retirar" */
    public static void request(ServerPlayer sp, String what, int arg) {
        boolean trial = trial(sp);
        if (!sp.isAlive() || !trial && !here(sp)) return;
        if (Arms.scripted(sp) || !trial && Rest.inCombat(sp)) { Journey.say(sp, 1, "", "ohm.oficina.combate"); return; }
        String no = switch (what) {
            case "tirar" -> undo(sp, target(sp, arg == 1), trial);
            case "retirar" -> { if (!trial) Spoils.withdraw(sp); yield null; }
            case REDO -> trial ? null : redo(sp);
            case CONVERT -> Retired.convert(sp) ? null : "ohm.oficina.nao_serve";
            default -> make(sp, what, trial);
        };
        if (no != null) Journey.say(sp, 1, "", no);
        else if (!what.equals("retirar")) sp.serverLevel().playSound(null, sp.blockPosition(), net.minecraft.sounds.SoundEvents.SMITHING_TABLE_USE, net.minecraft.sounds.SoundSource.PLAYERS, 0.8f, 1f);
        sp.inventoryMenu.broadcastChanges();
        send(sp, false);
    }

    private static boolean here(ServerPlayer sp) {
        BlockPos at = bench.get(sp.getUUID());
        return !Yard.in(sp) && Field.allowed(sp) && at != null && sp.distanceToSqr(at.getCenter()) < 64 && bench(sp.level().getBlockState(at));
    }

    /** Null se deu certo, ou a chave do aviso. */
    private static String make(ServerPlayer sp, String id, boolean trial) {
        for (Craft c : CRAFTS) if (c.id.equals(id)) {
            if (trial) return null;
            if (sp.getInventory().getFreeSlot() < 0) return "ohm.oficina.cheia";
            if (!pay(sp, c.cost)) return "ohm.oficina.falta";
            sp.getInventory().add(new ItemStack(c.item.get()));
            return null;
        }
        for (Fittings.Fit f : Fittings.Fit.values()) if (f.id.equals(id)) {
            ItemStack s = target(sp, f == Fittings.Fit.OMBREIRA);
            if (!f.fits(s)) return "ohm.oficina.nao_serve";
            if (Kit.lent(s)) return "ohm.oficina.emprestada";
            if (Fittings.of(s) != null) return "ohm.oficina.ocupada";
            if (!trial) {
                if (f.proof() != null && !Spoils.received(sp, f.proof())) return "ohm.oficina.falta";
                if (!pay(sp, f.cost)) return "ohm.oficina.falta";
            }
            Fittings.put(s, f, trial);
            return null;
        }
        return "ohm.oficina.nao_serve";
    }

    /** Desfazer perde o material comum e devolve a peça única. */
    private static String undo(ServerPlayer sp, ItemStack s, boolean trial) {
        Fittings.Fit f = Fittings.of(s);
        if (f == null || Kit.lent(s)) return "ohm.oficina.nao_serve";
        boolean back = f.unique() != null && !trial && !Fittings.trial(s);
        Fittings.clear(s);
        if (back) Relics.give(sp, new ItemStack(f.unique()));
        return null;
    }

    private static String redo(ServerPlayer sp) {
        for (ItemStack s : sp.getInventory().items) if (s.is(OhmItems.SOLA_ABAFADA.get()) && s.isDamaged()) {
            if (!pay(sp, REDO_COST)) return "ohm.oficina.falta";
            s.setDamageValue(0);
            return null;
        }
        return "ohm.oficina.sola_inteira";
    }

    private static boolean pay(ServerPlayer sp, List<Fittings.Part> cost) {
        for (Fittings.Part c : cost) if (Spoils.count(sp, c.item().get()) < c.n()) return false;
        for (Fittings.Part c : cost) Spoils.take(sp, c.item().get(), c.n());
        return true;
    }

    // ------------------------------------------------------------------ sola abafada
    private static ItemStack sole(ServerPlayer sp) {
        for (ItemStack s : sp.getInventory().items) if (s.is(OhmItems.SOLA_ABAFADA.get()) && s.getDamageValue() < s.getMaxDamage() - 1) return s;
        return ItemStack.EMPTY;
    }

    /** O Rastejante ouve os passos deste jogador como se viessem de mais longe. */
    public static boolean muffled(ServerPlayer sp) { return !Yard.in(sp) && !sole(sp).isEmpty(); }

    /** Gasta só andando perto de um Rastejante que ainda não notou ninguém. */
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 20 != 7 || !Field.allowed(sp) || Yard.in(sp)) return;
        Vec3 was = steps.put(sp.getUUID(), sp.position());
        if (was == null || was.distanceToSqr(sp.position()) < 0.25) return;
        ItemStack s = sole(sp);
        if (s.isEmpty() || sp.level().getEntitiesOfClass(Rastejante.class, sp.getBoundingBox().inflate(20), r -> r.isAlive() && r.state() == Rastejante.IDLE).isEmpty()) return;
        s.setDamageValue(s.getDamageValue() + 1);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) { bench.remove(event.getEntity().getUUID()); steps.remove(event.getEntity().getUUID()); }
}
