package com.ohm.campaign;

import com.ohm.OhmMod;
import com.ohm.entity.Rastejante;
import com.ohm.registry.OhmEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

import java.util.UUID;

/**
 * Bloqueio da curva (0.6.3, doc 009 P0): um encontro por mundo, salvo, com um Sílex por vez.
 * Só o primeiro existe no mundo; o segundo é uma etapa pendente (sem modelo, sombra, colisão ou alvo).
 * A morte confirmada do primeiro abre o sulco; só então o segundo é criado e sai do chão uma vez.
 * Sair da área ou descarregar o trecho não conta como morte: na volta, só o indivíduo que faltar é restaurado
 * (sem repetir a saída). Encontro compartilhado entre jogadores: nunca duas ondas.
 */
@EventBusSubscriber(modid = OhmMod.MOD_ID)
public final class Blockade extends SavedData {
    public static final int NONE = 0, FIRST = 1, FURROW = 2, SECOND = 3, DONE = 4;
    private static final int FURROW_TICKS = 40, RESTORE_AFTER = 60;

    int stage;
    UUID current;
    long pendingAt;
    private transient int missing;
    /** Sessão: troncos já conferidos neste carregamento (mundos de antes da 0.6.6 recebem os troncos ao voltar). */
    private transient boolean barrierChecked;

    static Blockade of(ServerLevel lvl) {
        return lvl.getDataStorage().computeIfAbsent(new Factory<>(Blockade::new, Blockade::load), "ohm_bloqueio");
    }

    public static boolean done(ServerLevel lvl) {
        return of(lvl).stage == DONE;
    }

    /** Abre o encontro (idempotente): cria só o primeiro, que sai do chão. */
    public static void start(ServerLevel lvl) {
        Blockade b = of(lvl);
        if (b.stage != NONE) return;
        b.stage = FIRST;
        b.spawn(lvl, 1, true);
        barrier(lvl, true);
        b.barrierChecked = true;
    }

    /**
     * 0.6.6 (doc 013 §2): troncos rachados caídos sobre a saída da curva, no lugar da parede invisível. Ficam além da
     * área da luta (fora do espaço de esquiva) e saem no último abate. Só mexe em ar (colocar) e nos próprios
     * troncos/folhas (tirar): nada construído pelo jogador é apagado.
     */
    public static void barrier(ServerLevel lvl, boolean place) {
        int x = (int) Math.floor(Layout.PASS_EXIT_X) + 1;
        int cz = (int) Math.round(Layout.roadZ(x));
        var log = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.Z);
        var bark = Blocks.SPRUCE_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.Z);
        var leaf = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
        for (int dz = -7; dz <= 7; dz++) {
            for (int dy = 0; dy <= 2; dy++) {
                for (int dx = 0; dx <= 1; dx++) {
                    BlockPos p = new BlockPos(x + dx, Layout.GROUND + dy, cz + dz);
                    var cur = lvl.getBlockState(p);
                    if (place) {
                        if (!cur.isAir()) continue;
                        // Dois troncos empilhados, o de cima rachado; galhos com folhas por cima, irregulares.
                        var st = dy == 2 ? ((dz * 7 + dx * 3) % 3 == 0 ? leaf : null) : dx == 0 ? bark : (dy == 1 ? log : bark);
                        if (st != null) lvl.setBlock(p, st, 3);
                    } else if (cur.is(Blocks.STRIPPED_SPRUCE_LOG) || cur.is(Blocks.SPRUCE_LOG) || cur.is(Blocks.SPRUCE_LEAVES)) {
                        lvl.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                        if (dy == 0 && (dz & 3) == 0) lvl.levelEvent(2001, p, net.minecraft.world.level.block.Block.getId(cur)); // estalo e lascas
                    }
                }
            }
        }
    }

    /** Chamado a cada 5 ticks para quem está no bloqueio. */
    public static void tick(ServerLevel lvl, ServerPlayer sp) {
        Blockade b = of(lvl);
        if (b.stage == NONE) start(lvl);
        if (!b.barrierChecked && b.stage != DONE) { b.barrierChecked = true; barrier(lvl, true); }
        long now = lvl.getGameTime();
        if (b.stage == FURROW) {
            // O sulco corre de fora da estrada até onde o segundo vai sair.
            double k = 1 - Math.max(0, b.pendingAt - now) / (double) FURROW_TICKS;
            Vec3 to = spot(2), from = to.add(0, 0, 9);
            Vec3 c = from.lerp(to, k);
            lvl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRAVEL.defaultBlockState()), c.x, Layout.GROUND + 0.05, c.z, 6, 0.25, 0, 0.25, 0.04);
            if (now >= b.pendingAt) {
                b.stage = SECOND;
                b.spawn(lvl, 2, true);
            }
            return;
        }
        if (b.stage == FIRST || b.stage == SECOND) {
            Entity e = b.current == null ? null : lvl.getEntity(b.current);
            if (e != null && e.isAlive()) { b.missing = 0; return; }
            // Sumiu sem morrer (saída da área, trecho descarregado): espera o trecho carregar antes de restaurar.
            if (sp.position().distanceTo(spot(b.stage == FIRST ? 1 : 2)) > 40) return;
            b.missing += 5;
            if (b.missing >= RESTORE_AFTER) {
                b.missing = 0;
                b.spawn(lvl, b.stage == FIRST ? 1 : 2, false);
                OhmMod.LOGGER.info("[OHM] bloqueio: indivíduo {} restaurado (não morreu)", b.stage == FIRST ? 1 : 2);
            }
        }
    }

    private static Vec3 spot(int which) {
        double x = which == 1 ? Layout.BLOCKER_A_X : Layout.BLOCKER_B_X;
        return new Vec3(x, Layout.GROUND, Layout.roadZ(x) + (which == 1 ? 1.5 : -1.5));
    }

    private void spawn(ServerLevel lvl, int which, boolean emerge) {
        Rastejante r = OhmEntities.RASTEJANTE.get().create(lvl);
        if (r == null) return;
        Vec3 p = spot(which);
        r.moveTo(p.x, p.y, p.z, 90, 0);
        r.setHome(BlockPos.containing(Layout.FISSURE));
        r.asBlocker(which, which == 1 ? 26 : 30, emerge);
        current = r.getUUID(); // antes de entrar no mundo: o filtro de entrada reconhece este
        setDirty();
        lvl.addFreshEntity(r);
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent event) {
        // 0.6.6: os jovens do tutorial também passam por aqui (morte confirmada fecha a lição do dono).
        if (event.getEntity() instanceof Rastejante y && y.young() && !y.level().isClientSide) Tutorial.youngDied(y);
        if (!(event.getEntity() instanceof Rastejante r) || !r.blocker() || !(r.level() instanceof ServerLevel lvl)) return;
        Blockade b = of(lvl);
        if (!r.getUUID().equals(b.current)) return;
        b.current = null;
        if (b.stage == FIRST) {
            b.stage = FURROW;
            b.pendingAt = lvl.getGameTime() + FURROW_TICKS;
        } else if (b.stage == SECOND) {
            b.stage = DONE;
        }
        b.setDirty();
    }

    /** Filtro de entrada: migra mundos antigos (o segundo "em espera" some) e impede duplicatas. */
    @SubscribeEvent
    public static void join(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Rastejante y && y.young() && event.getLevel() instanceof ServerLevel yl
                && Tutorial.staleYoung(y, yl)) {
            event.setCanceled(true); // cópia antiga de uma lição já trazida de volta: nunca dois
            return;
        }
        if (!(event.getEntity() instanceof Rastejante r) || !r.blocker() || !(event.getLevel() instanceof ServerLevel lvl)) return;
        if (lvl.dimension() != Layout.ELDHOLLOW) return;
        Blockade b = of(lvl);
        if (r.held()) { event.setCanceled(true); return; } // 0.6.2 e antes: o segundo esperava invisível no mundo
        if (b.stage == NONE && r.isAlive()) { // mundo antigo com o primeiro em pé: adota
            b.stage = FIRST;
            b.current = r.getUUID();
            b.setDirty();
            return;
        }
        if (!r.getUUID().equals(b.current)) event.setCanceled(true);
    }

    static Blockade load(CompoundTag tag, HolderLookup.Provider p) {
        Blockade b = new Blockade();
        b.stage = tag.getInt("stage");
        if (tag.hasUUID("current")) b.current = tag.getUUID("current");
        b.pendingAt = tag.getLong("pending");
        return b;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider p) {
        tag.putInt("stage", stage);
        if (current != null) tag.putUUID("current", current);
        tag.putLong("pending", pendingAt);
        return tag;
    }
}
