package com.ohm.campaign;

import com.ohm.registry.OhmBlocks;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 0.7.2 (doc 017): crista de laje das três passagens do tutorial. O Sílex, ao sair do chão, ergue a pedra atrás dele;
 * ela desaba quando ele morre. Só nasce em ar ou mato rasteiro e só some o que ela mesma pôs (posições salvas): nada
 * construído pelo jogador é apagado. O caminho de volta fica sempre livre. Compartilhada: quem chega depois entra como
 * dono da mesma crista, e ela só cai quando o último deles vence.
 */
public final class Passage extends SavedData {
    private static final int HALF = 15, ROWS = 3;

    private static final class Ridge {
        int bit, x, rows;
        final Set<UUID> owners = new HashSet<>();
        final List<BlockPos> blocks = new ArrayList<>();
    }

    private final List<Ridge> ridges = new ArrayList<>();
    /**
     * 0.8.0 (doc 018 §7): lições cuja passagem já foi aberta por alguém. O progresso é de cada um, a pedra é de todos:
     * uma vez aberta, a estrada não volta a fechar por causa de quem chegou depois (a lição dele acontece sem crista).
     */
    private int opened;

    static Passage of(ServerLevel lvl) {
        return lvl.getDataStorage().computeIfAbsent(new Factory<>(Passage::new, Passage::load), "ohm_passagens");
    }

    private Ridge find(UUID owner, int bit) {
        for (Ridge r : ridges) if (r.bit == bit && r.owners.contains(owner)) return r;
        return null;
    }

    /** x da crista desta lição para este jogador, ou MIN_VALUE se não há. */
    static int xOf(ServerLevel lvl, ServerPlayer sp, int bit) {
        Ridge r = of(lvl).find(sp.getUUID(), bit);
        return r == null ? Integer.MIN_VALUE : r.x;
    }

    static void raise(ServerLevel lvl, ServerPlayer sp, int bit, int x) {
        Passage p = of(lvl);
        if (p.find(sp.getUUID(), bit) != null || (p.opened & bit) != 0) return;
        for (Ridge r : p.ridges) {
            if (r.bit == bit && r.x > sp.getX() + 4 && r.x < sp.getX() + 30) { r.owners.add(sp.getUUID()); p.setDirty(); return; }
        }
        Ridge r = new Ridge();
        r.bit = bit;
        r.x = x;
        r.owners.add(sp.getUUID());
        p.ridges.add(r);
        p.setDirty();
    }

    /** Fileiras sobem uma a uma enquanto ele sai do chão (chamado a cada 5 ticks). */
    static void tick(ServerLevel lvl) {
        Passage p = of(lvl);
        for (Ridge r : p.ridges) if (r.rows < ROWS && lvl.hasChunkAt(new BlockPos(r.x, Layout.GROUND, (int) Layout.roadZ(r.x)))) p.row(lvl, r);
    }

    private void row(ServerLevel lvl, Ridge r) {
        int cz = (int) Math.round(Layout.roadZ(r.x)), dy = r.rows++;
        for (int dz = -HALF; dz <= HALF; dz++) {
            // Linha quebrada e mais alta no meio; nas pontas ainda passa da altura de um pulo.
            int jag = (int) Math.round(Math.sin(dz * 0.9 + r.x) * 0.8);
            for (int dx = 0; dx <= (dy < 2 ? 1 : 0); dx++) {
                int x = r.x + jag + dx, z = cz + dz, y = Layout.GROUND;
                // Cada fileira pousa sobre o que já é sólido ali (barranco, raiz ou a fileira de baixo).
                while (y < Layout.GROUND + 8 && lvl.getBlockState(new BlockPos(x, y, z)).isSolid()) y++;
                BlockPos at = new BlockPos(x, y, z);
                BlockState cur = lvl.getBlockState(at);
                if (!cur.isAir() && !cur.canBeReplaced()) continue;
                if (!lvl.getEntitiesOfClass(LivingEntity.class, new AABB(at)).isEmpty()) continue; // ninguém fica preso na pedra
                int h = Math.floorMod(x * 31 + z * 17 + dy * 7, 9);
                Block b = h == 0 ? OhmBlocks.SILEX_VEIN.get() : h < 4 ? OhmBlocks.FISSURE_ROCK.get() : OhmBlocks.AEVYR_SLATE.get();
                lvl.setBlock(at, b.defaultBlockState(), 3);
                r.blocks.add(at);
                if ((dz & 3) == 0 && dx == 0) lvl.levelEvent(2001, at, Block.getId(b.defaultBlockState()));
            }
        }
        lvl.playSound(null, r.x, Layout.GROUND, cz, dy == 0 ? OhmSounds.QUAKE.get() : OhmSounds.GRAVEL_BURST.get(), SoundSource.BLOCKS, 1.4f, 0.8f + 0.1f * dy);
        setDirty();
    }

    private static boolean ours(BlockState s) {
        return s.is(OhmBlocks.SILEX_VEIN.get()) || s.is(OhmBlocks.FISSURE_ROCK.get()) || s.is(OhmBlocks.AEVYR_SLATE.get());
    }

    /** Este jogador venceu (ou o encontro mudou de lugar): sem mais donos, a pedra desaba. */
    static void release(ServerLevel lvl, ServerPlayer sp, int bit) {
        Passage p = of(lvl);
        if ((p.opened & bit) == 0 && (Tutorial.bits(sp) & bit) != 0) { p.opened |= bit; p.setDirty(); } // venceu de fato
        Ridge r = p.find(sp.getUUID(), bit);
        if (r == null) return;
        r.owners.remove(sp.getUUID());
        p.setDirty();
        if (!r.owners.isEmpty() && (p.opened & bit) == 0) return;
        p.ridges.remove(r);
        int n = 0;
        for (BlockPos at : r.blocks) {
            BlockState s = lvl.getBlockState(at);
            if (!ours(s)) continue; // já quebrado ou trocado pelo jogador
            lvl.setBlock(at, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            if (n++ % 4 == 0) lvl.levelEvent(2001, at, Block.getId(s));
        }
        lvl.playSound(null, r.x, Layout.GROUND, Layout.roadZ(r.x), OhmSounds.GRAVEL_BURST.get(), SoundSource.BLOCKS, 1.6f, 0.7f);
    }

    static Passage load(CompoundTag tag, HolderLookup.Provider prov) {
        Passage p = new Passage();
        p.opened = tag.getInt("opened");
        for (Tag t : tag.getList("ridges", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            Ridge r = new Ridge();
            r.bit = c.getInt("bit");
            r.x = c.getInt("x");
            r.rows = c.getInt("rows");
            for (Tag o : c.getList("owners", Tag.TAG_INT_ARRAY)) r.owners.add(NbtUtils.loadUUID(o));
            for (long l : c.getLongArray("blocks")) r.blocks.add(BlockPos.of(l));
            p.ridges.add(r);
        }
        return p;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider prov) {
        ListTag list = new ListTag();
        for (Ridge r : ridges) {
            CompoundTag c = new CompoundTag();
            c.putInt("bit", r.bit);
            c.putInt("x", r.x);
            c.putInt("rows", r.rows);
            ListTag o = new ListTag();
            for (UUID u : r.owners) o.add(NbtUtils.createUUID(u));
            c.put("owners", o);
            c.putLongArray("blocks", r.blocks.stream().mapToLong(BlockPos::asLong).toArray());
            list.add(c);
        }
        tag.put("ridges", list);
        tag.putInt("opened", opened);
        return tag;
    }
}
