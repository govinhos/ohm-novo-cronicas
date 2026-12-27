package com.ohm.yard;

import com.ohm.campaign.Layout;
import com.ohm.entity.Badalo;
import com.ohm.entity.Fera;
import com.ohm.registry.OhmSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 0.10.31 (orientação 050): o campanário acompanha a luta. 0 é a sala de sempre; 1, sem teto e com o chão escuro, vem com a queda do Último Badalo; 2, em
 * verde de cobre velho, vem com o sino solto, e dali em diante os dois pilares mudam de lugar.
 *
 * <p>A mudança corre em anel a partir de quem a causou, uma faixa de colunas por tick. Uma marca sob o piso diz que a sala foi mexida: todo recomeço a desfaz,
 * mesmo depois de uma queda do jogo. Porta, manivela e teto invisível continuam onde estavam.</p>
 */
final class Campanario {
    private static final Arena.Terrain T = Arena.Terrain.CAMPANARIO;
    private static final int G = Layout.GROUND - 1, H = T.tall, HX = T.hx + 1, HZ = T.hz + 1, TALL = 7;
    private static final Block MARK = Blocks.CHISELED_DEEPSLATE;
    /** Blocos que o anel anda por tick; o desenho ({@code BossScene.WORLD}) usa o mesmo número. */
    private static final double SWEEP = 1.7;
    /** Os dois pilares em cada volta: x e z de um, x e z do outro. A primeira é a da sala comum. */
    private static final int[][] SPOTS = {{0, 12, 0, -12}, {10, 10, -10, -10}, {12, 0, -12, 0}, {-10, 10, 10, -10}};
    /** Descanso entre uma troca e outra, aviso aceso no chão, e ticks por bloco de subida ou descida. */
    private static final int REST = 300, WARN = 34, STEP = 3, GIVE_UP = 80;

    private int stage, spot, next = -1, clock, level;
    private double front = -1;
    private boolean sinking;
    private Vec3 from = Vec3.ZERO;

    // ------------------------------------------------------------------ recomeço
    void reset(ServerLevel lvl, Vec3 c, Arena.Terrain t) {
        stage = spot = clock = level = 0;
        next = -1;
        front = -1;
        sinking = false;
        if (t != T || !lvl.getBlockState(mark(c)).is(MARK)) return;
        for (int[] at : SPOTS) for (int i = 0; i < 4; i += 2) for (int k = 1; k <= TALL; k++) row(lvl, c, at[i], at[i + 1], k, false);
        for (int dx = -HX; dx <= HX; dx++) for (int dz = -HZ; dz <= HZ; dz++) column(lvl, c, dx, dz);
        for (int i = 0; i < 4; i += 2) for (int k = 1; k <= TALL; k++) row(lvl, c, SPOTS[0][i], SPOTS[0][i + 1], k, true);
        put(lvl, mark(c), Blocks.DEEPSLATE.defaultBlockState()); // por último: um recomeço interrompido se refaz
    }

    // ------------------------------------------------------------------ durante a luta
    void tick(ServerLevel lvl, Vec3 c, Badalo b) {
        if (b.state() == Fera.ENTERING && !b.landed() && b.stateAge(0) >= Badalo.RIFT) tear(lvl, c, b.position(), Math.min(1, (b.stateAge(0) - Badalo.RIFT) / 16));
        int want = !b.landed() ? 0 : b.late() ? 2 : 1;
        if (want > stage && front < 0) {
            stage = want;
            from = b.position();
            front = 0;
            put(lvl, mark(c), MARK.defaultBlockState());
        }
        if (front >= 0) sweep(lvl, c);
        else if (stage == 2 && b.isAlive()) pillars(lvl, c, b);
    }

    private void sweep(ServerLevel lvl, Vec3 c) {
        double lo = front, hi = front + SWEEP;
        for (int dx = -HX; dx <= HX; dx++) for (int dz = -HZ; dz <= HZ; dz++) {
            double r = Math.hypot(c.x + dx - from.x, c.z + dz - from.z);
            if (r >= lo && r < hi) column(lvl, c, dx, dz);
        }
        for (int i = 0; i < 10; i++) { // a poeira do próprio piso, na frente do anel
            double a = lvl.random.nextDouble() * Math.PI * 2, x = from.x + Math.cos(a) * hi, z = from.z + Math.sin(a) * hi;
            if (Math.abs(x - c.x) > T.hx || Math.abs(z - c.z) > T.hz) continue;
            lvl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, lvl.getBlockState(BlockPos.containing(x, G, z))), x, G + 1.2, z, 5, 0.4, 0.2, 0.4, 0.15);
        }
        front = hi > Math.hypot(HX, HZ) + 20 ? -1 : hi;
    }

    /** A fenda no teto, em folha: comprida de ombro a ombro dele. */
    private void tear(ServerLevel lvl, Vec3 c, Vec3 at, double k) {
        put(lvl, mark(c), MARK.defaultBlockState());
        for (int dx = -T.hx; dx <= T.hx; dx++) for (int dz = -T.hz; dz <= T.hz; dz++) {
            double x = (c.x + dx - at.x) / 5.5, z = (c.z + dz - at.z) / 9, jag = 0.16 * (hash(dx, dz) % 5) / 4;
            if (Math.sqrt(x * x + z * z) + jag > k) continue;
            BlockPos p = at(c, dx, H + 1, dz);
            BlockState was = lvl.getBlockState(p);
            if (was.is(Blocks.BARRIER)) continue;
            put(lvl, p, Blocks.BARRIER.defaultBlockState());
            if (lantern(dx, dz)) put(lvl, p.below(), Blocks.AIR.defaultBlockState());
            lvl.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, was), p.getX() + 0.5, p.getY() - 0.2, p.getZ() + 0.5, 2, 0.4, 0.1, 0.4, 0);
        }
    }

    // ------------------------------------------------------------------ pilares
    /** O novo par nasce antes de o velho descer: sempre há onde se abrigar. Ninguém é levantado nem preso, e o velho espera o golpe em curso acabar. */
    private void pillars(ServerLevel lvl, Vec3 c, Badalo b) {
        clock++;
        if (next < 0) {
            if (clock < REST) return;
            next = (spot + 1) % SPOTS.length;
            clock = level = 0;
            sinking = false;
            plate(lvl, c, true);
            sound(lvl, c, next, "badalo31_pilar", 1.3f);
            return;
        }
        if (sinking) {
            if (clock % STEP != 0 || b.state() == Fera.PREP || b.state() == Fera.ACTIVE) return;
            for (int i = 0; i < 4; i += 2) row(lvl, c, SPOTS[spot][i], SPOTS[spot][i + 1], level, false);
            if (--level > 0) return;
            spot = next;
            next = -1;
            clock = 0;
            return;
        }
        if (clock < WARN) return;
        for (int i = 0; i < 4; i += 2) if (busy(lvl, c, SPOTS[next][i], SPOTS[next][i + 1])) {
            if (level == 0 && clock > WARN + GIVE_UP) { plate(lvl, c, false); next = -1; clock = REST / 2; }
            return;
        }
        if (clock % STEP != 0) return;
        if (level == 0) sound(lvl, c, next, "badalo31_pilar", 0.9f);
        level++;
        for (int i = 0; i < 4; i += 2) {
            int x = SPOTS[next][i], z = SPOTS[next][i + 1];
            // a pedra sai do chão: a fileira nova entra por baixo do remate
            for (int k = 1; k <= level; k++) row(lvl, c, x, z, k, true);
            lvl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.POLISHED_BLACKSTONE.defaultBlockState()), c.x + x, G + 1.1, c.z + z, 18, 1.4, 0.1, 1.4, 0.1);
        }
        if (level < TALL) return;
        plate(lvl, c, false);
        sinking = true;
    }

    private static boolean busy(ServerLevel lvl, Vec3 c, int x, int z) {
        AABB box = new AABB(c.x + x - 1.5, G + 1, c.z + z - 1.5, c.x + x + 1.5, G + 1 + TALL, c.z + z + 1.5).inflate(0.4, 0, 0.4);
        return !lvl.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive).isEmpty();
    }

    private void plate(ServerLevel lvl, Vec3 c, boolean lit) {
        for (int i = 0; i < 4; i += 2) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            int dx = SPOTS[next][i] + x, dz = SPOTS[next][i + 1] + z;
            put(lvl, at(c, dx, 0, dz), lit ? Blocks.VERDANT_FROGLIGHT.defaultBlockState() : floor(dx, dz));
        }
    }

    /** Uma fileira de três por três, na altura {@code k}. */
    private void row(ServerLevel lvl, Vec3 c, int cx, int cz, int k, boolean stone) {
        int top = next >= 0 && !sinking ? level : TALL;
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++)
            put(lvl, at(c, cx + x, k, cz + z), stone ? shaft(k == top) : lantern(cx + x, cz + z) && k % 7 == 4 ? glow(k) : Blocks.AIR.defaultBlockState());
    }

    private BlockState shaft(boolean top) {
        return (stage == 0 ? top ? Blocks.CHISELED_STONE_BRICKS : Blocks.STONE_BRICKS : stage == 1 ? top ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS
                : top ? Blocks.WAXED_OXIDIZED_CHISELED_COPPER : Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState();
    }

    private static void sound(ServerLevel lvl, Vec3 c, int which, String name, float pitch) {
        for (int i = 0; i < 4; i += 2) lvl.playSound(null, at(c, SPOTS[which][i], 1, SPOTS[which][i + 1]), OhmSounds.extra(name), SoundSource.BLOCKS, 1.8f, pitch);
    }

    // ------------------------------------------------------------------ uma coluna da sala em cada estado
    private void column(ServerLevel lvl, Vec3 c, int dx, int dz) {
        boolean wall = Math.abs(dx) == HX || Math.abs(dz) == HZ, door = dx == -HX && Math.abs(dz) <= 2, rib = (dx + dz) % 6 == 0;
        if (!door) put(lvl, at(c, dx, 0, dz), floor(dx, dz));
        put(lvl, at(c, dx, H + 1, dz), stage > 0 ? Blocks.BARRIER.defaultBlockState() : (dx % 6 == 0 || dz % 6 == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.DEEPSLATE_TILES).defaultBlockState());
        if (wall) {
            int crown = rib ? H - 1 : 12 + hash(dx, dz) % 5; // sem teto a parede acaba rasgada; o que falta é invisível, mas ainda segura
            for (int k = door ? 5 : 1; k <= H; k++) put(lvl, at(c, dx, k, dz), side(k, rib, crown).defaultBlockState());
            return;
        }
        if (!lantern(dx, dz)) { recolour(lvl, c, dx, dz); return; }
        put(lvl, at(c, dx, H, dz), stage > 0 ? Blocks.AIR.defaultBlockState() : Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        for (int k = 4; k < H; k += 7) if (lvl.getBlockState(at(c, dx, k, dz)).is(Blocks.LIGHT)) put(lvl, at(c, dx, k, dz), glow(k));
        recolour(lvl, c, dx, dz);
    }

    /** O pilar que está de pé troca de pedra junto com o chão dele. */
    private void recolour(ServerLevel lvl, Vec3 c, int dx, int dz) {
        for (int i = 0; i < 4; i += 2) if (Math.abs(dx - SPOTS[spot][i]) <= 1 && Math.abs(dz - SPOTS[spot][i + 1]) <= 1) for (int k = 1; k <= TALL; k++) put(lvl, at(c, dx, k, dz), shaft(k == TALL));
    }

    private Block side(int k, boolean rib, int crown) {
        if (stage == 0) return k == 1 || k == H ? Blocks.POLISHED_DEEPSLATE : rib ? Blocks.DARK_OAK_LOG : Blocks.STONE_BRICKS;
        if (k > crown) return Blocks.BARRIER;
        if (rib) return stage == 1 ? Blocks.POLISHED_BASALT : Blocks.WAXED_OXIDIZED_CUT_COPPER;
        return k == 1 ? Blocks.CHISELED_POLISHED_BLACKSTONE : k > crown - 3 ? Blocks.BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS;
    }

    /** Chão escuro para o golpe aparecer sobre ele: grade de oito em oito, um ponto de luz em cada cruzamento, e os dois aros de cobre que já serviam de medida. */
    private BlockState floor(int dx, int dz) {
        if (stage == 0) return Arena.floor(T, dx, dz).defaultBlockState();
        double r = Math.hypot(dx, dz);
        boolean gx = dx % 8 == 0, gz = dz % 8 == 0;
        if (gx && gz) return stage == 1 ? Blocks.WAXED_WEATHERED_COPPER_BULB.defaultBlockState().setValue(BlockStateProperties.LIT, true) : Blocks.VERDANT_FROGLIGHT.defaultBlockState();
        if (Math.abs(r - 6) < 0.5 || Math.abs(r - 16) < 0.5) return (stage == 1 ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_OXIDIZED_CUT_COPPER).defaultBlockState();
        if (gx || gz) return (stage == 1 ? Blocks.POLISHED_DEEPSLATE : Blocks.DARK_PRISMARINE).defaultBlockState();
        int h = hash(dx, dz);
        return (stage == 1 ? h % 9 == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE : h % 3 == 0 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : h % 11 == 0 ? Blocks.BLACKSTONE : Blocks.POLISHED_BLACKSTONE).defaultBlockState();
    }

    /** Luz sem lâmpada: a mesma grade da sala, mais baixa quando o teto se vai. */
    private BlockState glow(int k) { return Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, stage == 0 ? 13 : k < 7 ? 10 : k < 14 ? 8 : 5); }

    private static boolean lantern(int dx, int dz) { return dx % 6 == 0 && dz % 6 == 0; }
    private static int hash(int x, int z) { int h = x * 73428767 ^ z * 912931; h ^= h >>> 13; h *= 0x5bd1e995; return (h ^ h >>> 15) & 0x7fffffff; }
    private static BlockPos at(Vec3 c, int dx, int k, int dz) { return new BlockPos((int) Math.floor(c.x) + dx, G + k, (int) Math.floor(c.z) + dz); }
    private static BlockPos mark(Vec3 c) { return at(c, 0, -1, 1); }
    private static void put(ServerLevel lvl, BlockPos p, BlockState b) { if (lvl.getBlockState(p) != b) lvl.setBlock(p, b, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); }
}
