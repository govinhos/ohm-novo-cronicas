package com.ohm.yard;

import com.ohm.campaign.Layout;
import com.ohm.entity.Palco;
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

import java.util.Map;

/**
 * A sala que acompanha a luta (0.10.31 no campanário; de todos os chefes desde a 0.10.34, orientações 050 e 053). 0 é a sala de sempre; 1, sem teto e com o
 * chão escuro, vem durante a entrada, antes do chefe, e desde a 0.10.46 troca as paredes pelo lugar aberto de {@link Paisagens}; cada fase seguinte traz outra matéria e muda os abrigos de lugar.
 *
 * <p>A mudança corre em anel a partir de quem a causou, uma faixa de colunas por tick. Uma marca sob o piso diz que a sala foi mexida: todo recomeço a desfaz,
 * mesmo depois de uma queda do jogo. Porta, manivela, comportas e teto invisível continuam onde estavam. Sala nova é uma linha em {@link #PLANS}.</p>
 */
final class SalaViva {
    private static final int G = Layout.GROUND - 1;
    private static final Block MARK = Blocks.CHISELED_DEEPSLATE;
    /** Blocos que o anel anda por tick; o desenho ({@code BossScene.WORLD}) usa o mesmo número. */
    private static final double SWEEP = 1.7;
    /** Aviso aceso no chão, ticks por bloco de subida ou descida, e quanto se espera por quem está em cima. */
    private static final int WARN = 34, STEP = 3, GIVE_UP = 80;

    /**
     * Matéria da sala num ato. Chão escuro para o golpe aparecer sobre ele: grade de oito em oito, um ponto de luz em cada cruzamento, dois aros de medida.
     * @param every uma pedra gasta a cada tantas; @param wall nulo mantém a parede de sempre; @param shaft e {@code cap}, corpo e remate dos abrigos
     */
    private record Tone(Block base, Block worn, int every, Block chip, Block grid, BlockState light, Block ring, Block wall, Block foot, Block crown, Block rib, Block shaft, Block cap) {}
    /**
     * @param spots centros dos abrigos em cada volta, x e z de cada um; a primeira volta é a da sala comum
     * @param lo e hi, cantos de cada abrigo em relação ao centro; @param tall altura
     * @param rest descanso entre uma troca e outra em cada ato; 0 não troca
     */
    private record Plan(int[][] spots, int lo, int hi, int tall, int[] rest, Block plate, Tone[] tones) {}

    private static BlockState lamp(Block b) { return b.defaultBlockState().setValue(BlockStateProperties.LIT, true); }
    private static Tone still(Block shaft, Block cap) { return new Tone(null, null, 1, null, null, null, null, null, null, null, null, shaft, cap); }

    private static final Map<Arena.Terrain, Plan> PLANS = Map.of(
            Arena.Terrain.CAMPANARIO, new Plan(new int[][] {{0, 12, 0, -12}, {10, 10, -10, -10}, {12, 0, -12, 0}, {-10, 10, 10, -10}}, -1, 1, 7, new int[] {0, 0, 300}, Blocks.VERDANT_FROGLIGHT, new Tone[] {
                    still(Blocks.STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS),
                    new Tone(Blocks.POLISHED_BLACKSTONE, Blocks.POLISHED_BLACKSTONE_BRICKS, 9, Blocks.POLISHED_BLACKSTONE, Blocks.POLISHED_DEEPSLATE, lamp(Blocks.WAXED_WEATHERED_COPPER_BULB), Blocks.WAXED_CUT_COPPER,
                            Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CHISELED_POLISHED_BLACKSTONE, Blocks.BLACKSTONE, Blocks.POLISHED_BASALT, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CHISELED_POLISHED_BLACKSTONE),
                    new Tone(Blocks.POLISHED_BLACKSTONE, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, 3, Blocks.BLACKSTONE, Blocks.DARK_PRISMARINE, Blocks.VERDANT_FROGLIGHT.defaultBlockState(), Blocks.WAXED_OXIDIZED_CUT_COPPER,
                            Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CHISELED_POLISHED_BLACKSTONE, Blocks.BLACKSTONE, Blocks.WAXED_OXIDIZED_CUT_COPPER, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.WAXED_OXIDIZED_CHISELED_COPPER)}),
            // As pedras secas do açude: com o eixo partido a água as troca de lugar, e a cheia não espera.
            Arena.Terrain.ACUDE, new Plan(new int[][] {{13, 9, -13, 9, 13, -9, -13, -9}, {5, 8, -17, 3, -5, -8, 17, -3}, {10, 14, -10, -14, 17, -10, -17, 10}}, -2, 1, 1, new int[] {0, 0, 280}, Blocks.SEA_LANTERN, new Tone[] {
                    still(Blocks.MOSSY_COBBLESTONE, Blocks.MOSSY_COBBLESTONE),
                    new Tone(Blocks.POLISHED_DEEPSLATE, Blocks.DEEPSLATE_TILES, 7, Blocks.DARK_PRISMARINE, Blocks.DARK_PRISMARINE, Blocks.SEA_LANTERN.defaultBlockState(), Blocks.WAXED_WEATHERED_CUT_COPPER,
                            Blocks.DEEPSLATE_BRICKS, Blocks.DARK_PRISMARINE, Blocks.MOSSY_COBBLESTONE, Blocks.DARK_PRISMARINE, Blocks.WAXED_OXIDIZED_CUT_COPPER, Blocks.WAXED_OXIDIZED_CUT_COPPER),
                    new Tone(Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES, 3, Blocks.DARK_PRISMARINE, Blocks.WARPED_PLANKS, Blocks.SEA_LANTERN.defaultBlockState(), Blocks.WAXED_OXIDIZED_CUT_COPPER,
                            Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.DARK_PRISMARINE, Blocks.COBBLED_DEEPSLATE, Blocks.STRIPPED_WARPED_STEM, Blocks.WAXED_OXIDIZED_CUT_COPPER, Blocks.WAXED_OXIDIZED_CUT_COPPER)}),
            // Pilares de cobre da mina: a bola bate neles, e um pilar derrubado volta na troca seguinte.
            Arena.Terrain.MINA, new Plan(new int[][] {{8, 8, -8, 8, 8, -8, -8, -8}, {12, 0, -12, 0, 0, 12, 0, -12}, {11, 11, -11, -11, 5, -10, -5, 10}}, -1, 1, 5, new int[] {0, 420, 260}, Blocks.OCHRE_FROGLIGHT, new Tone[] {
                    still(Blocks.WAXED_EXPOSED_CUT_COPPER, Blocks.WAXED_EXPOSED_CHISELED_COPPER),
                    new Tone(Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES, 6, Blocks.DEEPSLATE_COPPER_ORE, Blocks.POLISHED_DEEPSLATE, lamp(Blocks.WAXED_EXPOSED_COPPER_BULB), Blocks.WAXED_EXPOSED_CUT_COPPER,
                            Blocks.COBBLED_DEEPSLATE, Blocks.POLISHED_DEEPSLATE, Blocks.DEEPSLATE, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.WAXED_EXPOSED_CUT_COPPER, Blocks.WAXED_EXPOSED_CHISELED_COPPER),
                    new Tone(Blocks.BLACKSTONE, Blocks.DEEPSLATE_COPPER_ORE, 5, Blocks.CRACKED_DEEPSLATE_TILES, Blocks.WAXED_CUT_COPPER, lamp(Blocks.WAXED_COPPER_BULB), Blocks.WAXED_COPPER_BLOCK,
                            Blocks.BLACKSTONE, Blocks.WAXED_CUT_COPPER, Blocks.DEEPSLATE, Blocks.WAXED_CUT_COPPER, Blocks.WAXED_CUT_COPPER, Blocks.WAXED_CHISELED_COPPER)}),
            // As pedras da clareira são o abrigo do pulso. Trocam desde a primeira fase, cada vez mais depressa.
            Arena.Terrain.CLAREIRA, new Plan(new int[][] {{9, 8, -9, 8, 9, -8, -9, -8}, {13, 0, -3, 12, -3, -12, -13, 3}, {6, 13, -12, -6, 7, -11, -8, 11}}, -1, 1, 4, new int[] {0, 460, 320, 200}, Blocks.PEARLESCENT_FROGLIGHT, new Tone[] {
                    still(Blocks.MOSSY_STONE_BRICKS, Blocks.MOSSY_COBBLESTONE),
                    new Tone(Blocks.ROOTED_DIRT, Blocks.COARSE_DIRT, 5, Blocks.PACKED_MUD, Blocks.DEEPSLATE, Blocks.SHROOMLIGHT.defaultBlockState(), Blocks.COBBLED_DEEPSLATE,
                            Blocks.DARK_OAK_WOOD, Blocks.ROOTED_DIRT, Blocks.DARK_OAK_WOOD, Blocks.STRIPPED_DARK_OAK_WOOD, Blocks.COBBLED_DEEPSLATE, Blocks.CHISELED_DEEPSLATE),
                    new Tone(Blocks.SCULK, Blocks.COARSE_DIRT, 3, Blocks.DEEPSLATE, Blocks.DEEPSLATE, Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState(), Blocks.DEEPSLATE_TILES,
                            Blocks.SCULK, Blocks.DEEPSLATE, Blocks.DARK_OAK_WOOD, Blocks.DEEPSLATE, Blocks.DEEPSLATE_TILES, Blocks.CHISELED_DEEPSLATE),
                    new Tone(Blocks.BLACKSTONE, Blocks.CRIMSON_HYPHAE, 4, Blocks.SCULK, Blocks.SCULK, Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState(), Blocks.CRIMSON_HYPHAE,
                            Blocks.BLACKSTONE, Blocks.CRIMSON_HYPHAE, Blocks.SCULK, Blocks.CRIMSON_HYPHAE, Blocks.CRACKED_DEEPSLATE_TILES, Blocks.CHISELED_DEEPSLATE)}),
            // O santuário de Ezran: as quatro colunas e tudo o que se quebra são de Santuario; aqui só o chão, a parede e o céu.
            Arena.Terrain.SANTUARIO, new Plan(new int[0][], 0, 0, 0, new int[] {0, 0, 0}, null, new Tone[] {
                    still(null, null),
                    new Tone(Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES, 9, Blocks.POLISHED_DEEPSLATE, Blocks.POLISHED_BLACKSTONE, Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState(), Blocks.CALCITE,
                            Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CHISELED_POLISHED_BLACKSTONE, Blocks.DEEPSLATE_TILES, Blocks.POLISHED_BASALT, null, null),
                    new Tone(Blocks.POLISHED_BLACKSTONE, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, 3, Blocks.BLACKSTONE, Blocks.CALCITE, Blocks.SEA_LANTERN.defaultBlockState(), Blocks.AMETHYST_BLOCK,
                            Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, Blocks.CHISELED_POLISHED_BLACKSTONE, Blocks.BLACKSTONE, Blocks.CALCITE, null, null)}),
            // Na ponte nada barra o corpo a corpo: só o céu se abre e a laje escurece. As pedras paradas da segunda fase são de PonteParada.
            Arena.Terrain.PONTE, new Plan(new int[0][], 0, 0, 0, new int[] {0, 0, 0}, null, new Tone[] {
                    still(null, null),
                    new Tone(Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES, 8, Blocks.POLISHED_DEEPSLATE, Blocks.POLISHED_DEEPSLATE, lamp(Blocks.WAXED_WEATHERED_COPPER_BULB), Blocks.WAXED_CUT_COPPER, null, null, null, null, null, null),
                    new Tone(Blocks.POLISHED_BLACKSTONE, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, 3, Blocks.DEEPSLATE_TILES, Blocks.POLISHED_DEEPSLATE, Blocks.SEA_LANTERN.defaultBlockState(), Blocks.CHISELED_POLISHED_BLACKSTONE, null, null, null, null, null, null)}));

    private final Arena.Terrain t;
    private final Plan plan;
    private final int h, hx, hz;
    private int stage, spot, next = -1, clock, level, down;
    private double front = -1;
    private boolean sinking;
    private Vec3 from = Vec3.ZERO;
    /** 0.10.45: o reino que a sala veste, ou −1 enquanto ela é a de {@link #plan}. Matéria e forma em {@link Reinos}. */
    private int robe = -1;

    private SalaViva(Arena.Terrain t, Plan plan) {
        this.t = t;
        this.plan = plan;
        h = t.tall;
        hx = t.hx + 1;
        hz = t.hz + 1;
    }

    /** A sala viva deste terreno, ou nulo se ele não muda. */
    static SalaViva of(Arena.Terrain t) { Plan p = PLANS.get(t); return p == null ? null : new SalaViva(t, p); }

    // ------------------------------------------------------------------ montagem e recomeço
    /** Põe os abrigos da sala comum: quem monta a sala chama uma vez. */
    void build(ServerLevel lvl, Vec3 c) { pillars(lvl, c, 0, true); }

    /** O reino que a sala veste agora; o santuário, antes de alguém o tomar, é campo ({@link Reinos#FIELD}). */
    private int worn() { return robe < 0 && t == Arena.Terrain.SANTUARIO ? Reinos.FIELD : robe; }
    /** Marca de sala limpa. A do santuário é outra desde a 0.10.50: quem ainda tem a sala de pedra a refaz no primeiro recomeço. */
    private BlockState clean() { return (t == Arena.Terrain.SANTUARIO ? Blocks.MOSSY_COBBLESTONE : Blocks.DEEPSLATE).defaultBlockState(); }

    /** Só numa sala recém-criada por {@link #of}: desfaz o que a luta anterior deixou, se deixou. */
    void reset(ServerLevel lvl, Vec3 c) {
        robe = -1;
        if (!lvl.getBlockState(mark(c)).is(MARK) && (t != Arena.Terrain.SANTUARIO || lvl.getBlockState(mark(c)) == clean())) return;
        for (int i = 0; i < plan.spots.length; i++) pillars(lvl, c, i, false);
        for (int dx = -hx; dx <= hx; dx++) for (int dz = -hz; dz <= hz; dz++) column(lvl, c, dx, dz);
        if (t == Arena.Terrain.SANTUARIO || Paisagens.has(t)) around(dx -> dz -> outside(lvl, c, dx, dz));
        pillars(lvl, c, 0, true);
        put(lvl, mark(c), clean()); // por último: um recomeço interrompido se refaz
    }

    private void pillars(ServerLevel lvl, Vec3 c, int which, boolean stone) {
        if (plan.spots.length == 0) return;
        int[] at = plan.spots[which];
        for (int i = 0; i < at.length; i += 2) for (int k = 1; k <= plan.tall; k++) row(lvl, c, at[i], at[i + 1], k, stone);
    }

    // ------------------------------------------------------------------ durante a luta
    void tick(ServerLevel lvl, Vec3 c, LivingEntity e, Palco b) {
        float age = b.entryAge(0);
        boolean below = b.entrance() == Palco.Entrance.WAKE || b.entrance() == Palco.Entrance.CLAW;
        float torn = below ? b.sign() : b.marks().rift();
        if (b.entering() && !b.landed() && age >= torn) tear(lvl, c, e.position(), Math.min(1, (age - torn) / 16), b.entrance());
        int want = Math.min(Math.max(b.act(), b.entering() && age >= b.opens() ? 1 : 0), plan.tones.length - 1); // 0.10.46: o lugar se abre antes de ele chegar
        if (want > stage && front < 0) {
            stage = want;
            from = e.position();
            front = 0;
            put(lvl, mark(c), MARK.defaultBlockState());
        }
        if (front >= 0) sweep(lvl, c);
        else if (e.isAlive() && stage > 0 && plan.rest[stage] > 0) shift(lvl, c, b);
    }

    /**
     * 0.10.45: a arena inteira passa a ser de outro elemento, num anel que nasce em {@code who}. Vale até a próxima troca ou o recomeço.
     * @param robe o mesmo número do manto de Ezran: 0 a 3, um elemento; 4 a 7, dois; 8, os quatro
     */
    void wear(int robe, Vec3 who) {
        if (this.robe == robe) return;
        this.robe = robe;
        stage = Math.max(1, stage);
        from = who;
        front = 0;
    }

    private void around(java.util.function.IntFunction<java.util.function.IntConsumer> each) {
        int farX = hx + Reinos.WIDE, farZ = hz + Reinos.WIDE;
        for (int dx = -farX; dx <= farX; dx++) for (int dz = -farZ; dz <= farZ; dz++) if (Math.abs(dx) > hx || Math.abs(dz) > hz) each.apply(dx).accept(dz);
    }

    /** Uma coluna fora da parede: o mar e os montes do reino, ou o chão raso de sempre. */
    private void outside(ServerLevel lvl, Vec3 c, int dx, int dz) {
        if (Paisagens.has(t)) {
            put(lvl, at(c, dx, 0, dz), stage > 0 ? Paisagens.ground(t, dx, dz) : Blocks.DIRT.defaultBlockState());
            for (int k = 1, top = Math.max(1, Paisagens.top(t, dx, dz)); k <= top; k++) put(lvl, at(c, dx, k, dz), stage > 0 ? Paisagens.rise(t, dx, dz, k) : Blocks.AIR.defaultBlockState());
            return;
        }
        put(lvl, at(c, dx, 0, dz), worn() < 0 ? Blocks.DIRT.defaultBlockState() : Reinos.sea(worn(), dx, dz));
        double far = Reinos.mount(dx, dz);
        for (int k = 1, top = Math.max(Reinos.wild(dx, dz), far <= 0 ? 1 : (int) (far * 1.2) + 2); k <= top; k++) put(lvl, at(c, dx, k, dz), worn() < 0 ? Blocks.AIR.defaultBlockState() : Reinos.rise(worn(), dx, dz, k));
    }

    private void sweep(ServerLevel lvl, Vec3 c) {
        double lo = front, hi = front + SWEEP;
        put(lvl, mark(c), MARK.defaultBlockState());
        boolean open = robe >= 0 || stage == 1 && Paisagens.has(t); // o lugar de fora nasce uma vez e fica até o recomeço
        if (open) around(dx -> dz -> {
            double r = Math.hypot(c.x + dx - from.x, c.z + dz - from.z);
            if (r >= lo && r < hi) outside(lvl, c, dx, dz);
        });
        for (int dx = -hx; dx <= hx; dx++) for (int dz = -hz; dz <= hz; dz++) {
            double r = Math.hypot(c.x + dx - from.x, c.z + dz - from.z);
            if (r >= lo && r < hi) column(lvl, c, dx, dz);
        }
        for (int i = 0; i < 10; i++) { // a poeira do próprio piso, na frente do anel
            double a = lvl.random.nextDouble() * Math.PI * 2, x = from.x + Math.cos(a) * hi, z = from.z + Math.sin(a) * hi;
            if (Math.abs(x - c.x) > t.hx || Math.abs(z - c.z) > t.hz) continue;
            BlockState b = lvl.getBlockState(BlockPos.containing(x, G, z));
            if (!b.isAir()) lvl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, b), x, G + 1.2, z, 5, 0.4, 0.2, 0.4, 0.15);
        }
        front = hi > Math.hypot(hx, hz) + (open ? 20 + Reinos.WIDE * 1.5 : 20) ? -1 : hi;
    }

    /** Onde ele vai aparecer: uma fenda no teto, em folha, ou o chão que escurece e incha sob quem sobe. */
    private void tear(ServerLevel lvl, Vec3 c, Vec3 at, double k, Palco.Entrance how) {
        put(lvl, mark(c), MARK.defaultBlockState());
        boolean below = how == Palco.Entrance.WAKE || how == Palco.Entrance.CLAW;
        if (!below && how != Palco.Entrance.FALL) return; // quem chega andando, rolando ou se juntando no ar não abre nada: o teto cai com o anel
        for (int dx = -t.hx; dx <= t.hx; dx++) for (int dz = -t.hz; dz <= t.hz; dz++) {
            double x = (c.x + dx - at.x) / 5.5, z = (c.z + dz - at.z) / (below ? 5.5 : 9), jag = 0.16 * (hash(dx, dz) % 5) / 4;
            if (Math.sqrt(x * x + z * z) + jag > k) continue;
            if (below) { if (!fixed(dx, dz, 0)) put(lvl, at(c, dx, 0, dz), plan.tones[1].worn.defaultBlockState()); continue; }
            BlockPos p = at(c, dx, h + 1, dz);
            BlockState was = lvl.getBlockState(p);
            if (was.is(Blocks.BARRIER)) continue;
            put(lvl, p, Blocks.BARRIER.defaultBlockState());
            if (lantern(dx, dz)) put(lvl, p.below(), Blocks.AIR.defaultBlockState());
            lvl.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, was), p.getX() + 0.5, p.getY() - 0.2, p.getZ() + 0.5, 2, 0.4, 0.1, 0.4, 0);
        }
    }

    // ------------------------------------------------------------------ abrigos
    /** Os novos nascem antes de os velhos descerem: sempre há onde se abrigar. Ninguém é levantado nem preso, e os velhos esperam o golpe em curso acabar. */
    private void shift(ServerLevel lvl, Vec3 c, Palco b) {
        clock++;
        if (next < 0) {
            if (clock < plan.rest[stage]) return;
            next = (spot + 1) % plan.spots.length;
            clock = level = 0;
            sinking = false;
            plate(lvl, c, true);
            sound(lvl, c, 1.3f);
            return;
        }
        int[] to = plan.spots[next], old = plan.spots[spot];
        if (sinking) {
            if (clock % STEP != 0 || b.busy()) return;
            for (int i = 0; i < old.length; i += 2) row(lvl, c, old[i], old[i + 1], level, false);
            if (--level > 0) return;
            spot = next;
            next = -1;
            clock = down = 0;
            return;
        }
        if (clock < WARN) return;
        for (int i = 0; i < to.length; i += 2) if (busy(lvl, c, to[i], to[i + 1])) {
            if (level == 0 && clock > WARN + GIVE_UP) { plate(lvl, c, false); next = -1; clock = plan.rest[stage] / 2; }
            return;
        }
        if (clock % STEP != 0) return;
        if (level == 0) sound(lvl, c, 0.9f);
        level++;
        Tone n = plan.tones[stage];
        for (int i = 0; i < to.length; i += 2) {
            for (int k = 1; k <= level; k++) row(lvl, c, to[i], to[i + 1], k, true); // a pedra sai do chão: a fileira nova entra por baixo do remate
            lvl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, n.shaft.defaultBlockState()), c.x + to[i], G + 1.1, c.z + to[i + 1], 18, 1.4, 0.1, 1.4, 0.1);
        }
        if (level < plan.tall) return;
        plate(lvl, c, false);
        sinking = true;
    }

    /** Uma pancada pesada alcançou um abrigo em pé: ele cai e só volta na troca seguinte. Sempre sobram dois. */
    boolean shatter(ServerLevel lvl, Vec3 c, Vec3 at, double r) {
        if (stage == 0 || plan.spots.length == 0 || sinking || front >= 0) return false;
        int[] now = plan.spots[spot];
        for (int i = 0; i < now.length; i += 2) {
            double dx = Math.max(0, Math.abs(at.x - c.x - now[i]) - (plan.hi + 0.5)), dz = Math.max(0, Math.abs(at.z - c.z - now[i + 1]) - (plan.hi + 0.5));
            if ((down & 1 << i / 2) != 0 || Math.hypot(dx, dz) > r || Integer.bitCount(down) >= now.length / 2 - 2) continue;
            down |= 1 << i / 2;
            for (int k = 1; k <= plan.tall; k++) row(lvl, c, now[i], now[i + 1], k, false);
            lvl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, plan.tones[stage].shaft.defaultBlockState()), c.x + now[i], G + 1 + plan.tall / 2.0, c.z + now[i + 1], 120, 1.1, plan.tall / 3.0, 1.1, 0.25);
            return true;
        }
        return false;
    }

    private boolean busy(ServerLevel lvl, Vec3 c, int x, int z) {
        AABB box = new AABB(c.x + x + plan.lo - 0.5, G + 1, c.z + z + plan.lo - 0.5, c.x + x + plan.hi + 0.5, G + 1 + plan.tall, c.z + z + plan.hi + 0.5).inflate(0.4, 0, 0.4);
        return !lvl.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive).isEmpty();
    }

    private void plate(ServerLevel lvl, Vec3 c, boolean lit) {
        int[] to = plan.spots[next];
        for (int i = 0; i < to.length; i += 2) for (int x = plan.lo; x <= plan.hi; x++) for (int z = plan.lo; z <= plan.hi; z++) {
            int dx = to[i] + x, dz = to[i + 1] + z;
            put(lvl, at(c, dx, 0, dz), lit ? plan.plate.defaultBlockState() : floor(dx, dz));
        }
    }

    /** Uma fileira de um abrigo, na altura {@code k}. */
    private void row(ServerLevel lvl, Vec3 c, int cx, int cz, int k, boolean stone) {
        int top = next >= 0 && !sinking ? level : plan.tall;
        for (int x = plan.lo; x <= plan.hi; x++) for (int z = plan.lo; z <= plan.hi; z++)
            put(lvl, at(c, cx + x, k, cz + z), stone ? shaft(k == top) : lantern(cx + x, cz + z) && k % 7 == 4 ? glow(k) : Blocks.AIR.defaultBlockState());
    }

    private BlockState shaft(boolean top) { Tone n = plan.tones[stage]; return (top ? n.cap : n.shaft).defaultBlockState(); }

    private void sound(ServerLevel lvl, Vec3 c, float pitch) {
        int[] to = plan.spots[next];
        for (int i = 0; i < to.length; i += 2) lvl.playSound(null, at(c, to[i], 1, to[i + 1]), OhmSounds.extra("badalo31_pilar"), SoundSource.BLOCKS, 1.8f, pitch);
    }

    // ------------------------------------------------------------------ uma coluna da sala em cada ato
    /** Peças que têm dono próprio: comportas do açude e a água rasa da ponte. */
    private boolean fixed(int dx, int dz, int k) {
        return t == Arena.Terrain.ACUDE && Math.abs(dz) == hz && Math.abs(dx) <= 4 && k <= 7 || t == Arena.Terrain.PONTE && k == 0 && dx >= -11 && dx <= -8 && Math.abs(dz) >= 3 && Math.abs(dz) <= 7;
    }

    private void column(ServerLevel lvl, Vec3 c, int dx, int dz) {
        boolean wall = Math.abs(dx) == hx || Math.abs(dz) == hz, door = dx == -hx && Math.abs(dz) <= 2, rib = (dx + dz) % 6 == 0;
        if (!door && !fixed(dx, dz, 0)) put(lvl, at(c, dx, 0, dz), floor(dx, dz));
        put(lvl, at(c, dx, h + 1, dz), stage > 0 || worn() >= 0 ? Blocks.BARRIER.defaultBlockState() : (dx % 6 == 0 || dz % 6 == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.DEEPSLATE_TILES).defaultBlockState());
        if (wall) {
            int crown = rib ? h - 1 : h * 3 / 5 + hash(dx, dz) % 5; // sem teto a parede acaba rasgada; o que falta é invisível, mas ainda segura
            for (int k = door ? 5 : 1; k <= h; k++) if (!fixed(dx, dz, k)) put(lvl, at(c, dx, k, dz), worn() >= 0 ? Reinos.wall(worn(), dx, dz, k, door) : stage > 0 && Paisagens.has(t) ? Paisagens.wall(t, dx, dz, k, door, stump(), rubble()) : side(dx, dz, k, rib, crown).defaultBlockState());
            return;
        }
        if (t == Arena.Terrain.SANTUARIO && lvl.getBlockState(at(c, dx, 1, dz)).getBlock() instanceof net.minecraft.world.level.block.BushBlock) put(lvl, at(c, dx, 1, dz), Blocks.AIR.defaultBlockState()); // o capim arde com o campo
        if (lantern(dx, dz)) {
            put(lvl, at(c, dx, h, dz), stage > 0 || worn() >= 0 ? Blocks.AIR.defaultBlockState() : Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
            for (int k = 4; k < h; k += 7) if (lvl.getBlockState(at(c, dx, k, dz)).is(Blocks.LIGHT)) put(lvl, at(c, dx, k, dz), glow(k));
        }
        recolour(lvl, c, dx, dz);
    }

    /** O abrigo que está de pé troca de pedra junto com o chão dele. */
    private void recolour(ServerLevel lvl, Vec3 c, int dx, int dz) {
        if (plan.spots.length == 0) return;
        int[] now = plan.spots[spot];
        for (int i = 0; i < now.length; i += 2) if ((down & 1 << i / 2) == 0 && dx >= now[i] + plan.lo && dx <= now[i] + plan.hi && dz >= now[i + 1] + plan.lo && dz <= now[i + 1] + plan.hi)
            for (int k = 1; k <= plan.tall; k++) put(lvl, at(c, dx, k, dz), shaft(k == plan.tall));
    }

    private Block stump() { Tone n = plan.tones[stage]; return n.rib == null ? Blocks.CHISELED_STONE_BRICKS : n.rib; }
    private Block rubble() { Tone n = plan.tones[stage]; return n.wall == null ? Blocks.STONE_BRICKS : n.wall; }

    private Block side(int dx, int dz, int k, boolean rib, int crown) {
        Tone n = plan.tones[stage];
        if (n.wall == null) return Arena.wall(t, dx, dz, k);
        if (k > crown) return Blocks.BARRIER;
        return rib ? n.rib : k == 1 ? n.foot : k > crown - 3 ? n.crown : n.wall;
    }

    BlockState floor(int dx, int dz) {
        if (worn() >= 0) return Reinos.floor(worn(), dx, dz);
        if (stage == 0) return Arena.floor(t, dx, dz).defaultBlockState();
        Tone n = plan.tones[stage];
        double r = Math.hypot(dx, dz);
        boolean gx = dx % 8 == 0, gz = dz % 8 == 0;
        if (gx && gz) return n.light;
        if (Math.abs(r - 6) < 0.5 || Math.abs(r - 16) < 0.5) return n.ring.defaultBlockState();
        if (gx || gz) return n.grid.defaultBlockState();
        int q = hash(dx, dz);
        return (q % n.every == 0 ? n.worn : q % 11 == 0 ? n.chip : n.base).defaultBlockState();
    }

    /** Luz sem lâmpada: a mesma grade da sala, mais baixa quando o teto se vai. */
    private BlockState glow(int k) { return Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, stage == 0 ? 13 : k < 7 ? 10 : k < 14 ? 8 : 5); }

    private static boolean lantern(int dx, int dz) { return dx % 6 == 0 && dz % 6 == 0; }
    private static int hash(int x, int z) { int h = x * 73428767 ^ z * 912931; h ^= h >>> 13; h *= 0x5bd1e995; return (h ^ h >>> 15) & 0x7fffffff; }
    private static BlockPos at(Vec3 c, int dx, int k, int dz) { return new BlockPos((int) Math.floor(c.x) + dx, G + k, (int) Math.floor(c.z) + dz); }
    private static BlockPos mark(Vec3 c) { return at(c, 0, -1, 1); }
    private static void put(ServerLevel lvl, BlockPos p, BlockState b) { if (lvl.getBlockState(p) != b) lvl.setBlock(p, b, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); }
}
