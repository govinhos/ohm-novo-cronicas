package com.ohm.campaign;

import com.ohm.combat.Arms;
import com.ohm.equip.Loadout;
import com.ohm.item.LancaPatrulha;
import com.ohm.registry.OhmAttachments;
import com.ohm.registry.OhmItems;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

/**
 * Trilha do Mirante (0.8.0, doc 018 §7): primeiro desvio opcional. A geometria mora em {@link Layout}; aqui ficam os três
 * pontos de exame, a recompensa e a lança de treino da fogueira. O progresso é de cada jogador e não mexe no cenário:
 * a haste continua lá para os companheiros. Nada responde antes das três lições da estrada.
 */
public final class Mirante {
    /** Bits do anexo MIRANTE. */
    private static final int SIGN = 1, WAGON = 1 << 1, CAMP = 1 << 2, VIEW = 1 << 3, TIP = 1 << 4;

    private Mirante() {}

    private static BlockPos ground(int x, int z) { return new BlockPos(x, Layout.terrain(x, z) + 1, z); }

    public static BlockPos wagon() { return ground(231, -40); }
    public static BlockPos camp() { return ground(250, -40); }
    public static BlockPos spear() { return ground(267, -40); }

    /** 0 nada, 1 carroça, 2 acampamento, 3 haste da lança. Serve ao cliente (mira) e ao servidor (clique). */
    public static int spot(BlockPos p) {
        if (Layout.VERSION < 9) return 0;
        return in(p, wagon(), 3, 2) ? 1 : in(p, camp(), 2, 0) ? 2 : in(p, spear(), 1, 1) ? 3 : 0;
    }

    private static boolean in(BlockPos p, BlockPos c, int rx, int rz) {
        return Math.abs(p.getX() - c.getX()) <= rx && Math.abs(p.getZ() - c.getZ()) <= rz && p.getY() >= c.getY() && p.getY() <= c.getY() + 3;
    }

    private static boolean has(ServerPlayer sp, int b) { return (sp.getData(OhmAttachments.MIRANTE) & b) != 0; }
    /** A vista do Mirante já foi alcançada por este jogador. */
    public static boolean seen(ServerPlayer sp) { return has(sp, VIEW); }
    private static void mark(ServerPlayer sp, int b) { sp.setData(OhmAttachments.MIRANTE, sp.getData(OhmAttachments.MIRANTE) | b); }

    /** Chamado a cada 5 ticks com a etapa livre. */
    static void tick(ServerPlayer sp) {
        if (Layout.VERSION < 9 || has(sp, VIEW) || Talk.busy(sp) || !Tutorial.roadLearned(sp)) return;
        double x = sp.getX(), z = sp.getZ();
        if (!has(sp, SIGN) && Math.hypot(x - Layout.TRAIL[0][0], z - Layout.TRAIL[0][1]) < 9 && !Rest.inCombat(sp)) {
            mark(sp, SIGN);
            Journey.say(sp, 1, "", "ohm.mirante.entrada");
        }
        double[] end = Layout.TRAIL[Layout.TRAIL.length - 1];
        if (Math.hypot(x - end[0], z - end[1]) < 4.5 && sp.getY() >= Layout.OVERLOOK_Y) {
            mark(sp, VIEW);
            Journey.say(sp, 1, "", "ohm.mirante.vista");
            sp.playNotifySound(OhmSounds.HIGH_WIND.get(), SoundSource.AMBIENT, 0.7f, 1f);
        }
    }

    static void examine(ServerPlayer sp, int spot) {
        if (Talk.busy(sp)) return;
        if (!Tutorial.roadLearned(sp)) { Journey.say(sp, 1, "", "ohm.mirante.cedo"); return; }
        if (spot == 1) { mark(sp, WAGON); Journey.say(sp, 1, "", "ohm.mirante.carroca"); return; }
        if (spot == 2) { mark(sp, CAMP); Journey.say(sp, 1, "", "ohm.mirante.acampamento"); return; }
        if (has(sp, TIP)) { Journey.say(sp, 1, "", "ohm.mirante.haste"); return; }
        ItemStack tip = new ItemStack(OhmItems.PONTA_PATRULHA.get());
        if (!sp.getInventory().add(tip)) { Journey.say(sp, 1, "", "ohm.dica.sem_espaco"); return; } // fica onde está
        mark(sp, TIP);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.TRIDENT_HIT_GROUND, SoundSource.PLAYERS, 0.8f, 0.8f);
        Journey.say(sp, 1, "", "ohm.mirante.ponta");
    }

    // ------------------------------------------------------------------ lança de treino, na fogueira
    private static ItemStack lance(ServerPlayer sp) {
        for (ItemStack s : sp.getInventory().items) if (Arms.LANCE.is(s) && !com.ohm.equip.Kit.lent(s)) return s; // a emprestada não recebe a ponta
        ItemStack off = sp.getOffhandItem();
        return Arms.LANCE.is(off) ? off : ItemStack.EMPTY;
    }

    /** Opção extra da fogueira para este jogador, ou null. Vale também nos mundos antigos (não depende do desvio). */
    static String fireOption(ServerPlayer sp) {
        if (!Tutorial.roadLearned(sp)) return null;
        ItemStack l = lance(sp);
        if (l.isEmpty()) return "ohm.fogueira.lanca";
        return !LancaPatrulha.tipped(l) && sp.getInventory().contains(new ItemStack(OhmItems.PONTA_PATRULHA.get())) ? "ohm.fogueira.ponta" : null;
    }

    static void fireUse(ServerPlayer sp, String option) {
        if (!option.equals(fireOption(sp))) return; // mudou enquanto o menu estava aberto
        var inv = sp.getInventory();
        if (option.equals("ohm.fogueira.lanca")) {
            ItemStack l = new ItemStack(OhmItems.LANCA_PATRULHA.get());
            if (Loadout.slotOf(inv, Loadout.Role.SECUNDARIA) < 0) l.set(Loadout.ROLE.get(), Loadout.Role.SECUNDARIA.id);
            if (!inv.add(l)) { Journey.say(sp, 1, "", "ohm.dica.sem_espaco"); return; }
            Journey.say(sp, 2, "", "ohm.dica.lanca");
        } else {
            for (ItemStack s : inv.items) if (s.is(OhmItems.PONTA_PATRULHA.get())) { s.shrink(1); break; }
            LancaPatrulha.fitTip(lance(sp));
            Journey.say(sp, 1, "", "ohm.dica.ponta");
        }
        sp.inventoryMenu.broadcastChanges();
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 0.7f, 1.1f);
    }

    /** Clique em bloco: o exame só vale no traçado 9 e perto. */
    static boolean click(ServerPlayer sp, BlockPos p, ServerLevel lvl) {
        int s = spot(p);
        if (s == 0 || lvl.getBlockState(p).isAir()) return false;
        examine(sp, s);
        return true;
    }
}
