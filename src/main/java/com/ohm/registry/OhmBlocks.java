package com.ohm.registry;

import com.mojang.serialization.MapCodec;
import com.ohm.OhmMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;

/** Paleta de blocos autorais de Eldhollow (texturas geradas em tools/gen_assets.py). */
public final class OhmBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(OhmMod.MOD_ID);

    private static BlockBehaviour.Properties stone() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.8f, 6f).sound(SoundType.DEEPSLATE).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties wood() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2f, 3f).sound(SoundType.WOOD);
    }

    // Pedra e solo
    public static final DeferredBlock<Block> AEVYR_SLATE = BLOCKS.registerSimpleBlock("aevyr_slate", stone());
    public static final DeferredBlock<Block> AEVYR_SLATE_MOSSY = BLOCKS.registerSimpleBlock("aevyr_slate_mossy", stone());
    public static final DeferredBlock<Block> WORN_COBBLE = BLOCKS.registerSimpleBlock("worn_cobble", stone());
    public static final DeferredBlock<Block> FISSURE_ROCK = BLOCKS.registerSimpleBlock("fissure_rock", stone().mapColor(MapColor.COLOR_BLACK));
    /** Lajes da clareira: intacta → rachada → rompida (vira rocha de fenda). Só estas quebram na emergência. */
    public static final DeferredBlock<Block> ARENA_SLAB = BLOCKS.registerSimpleBlock("arena_slab", stone().mapColor(MapColor.COLOR_GRAY));
    public static final DeferredBlock<Block> ARENA_SLAB_CRACKED = BLOCKS.registerSimpleBlock("arena_slab_cracked", stone().mapColor(MapColor.COLOR_GRAY));
    public static final DeferredBlock<Block> SILEX_VEIN = BLOCKS.registerSimpleBlock("silex_vein", stone().lightLevel(s -> 4));
    public static final DeferredBlock<Block> RUT_EARTH = BLOCKS.registerSimpleBlock("rut_earth",
            BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.6f).sound(SoundType.ROOTED_DIRT));
    public static final DeferredBlock<Block> FOREST_LOAM = BLOCKS.registerSimpleBlock("forest_loam",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.6f).sound(SoundType.GRASS));

    // Floresta
    public static final DeferredBlock<RotatedPillarBlock> ANCIENT_BARK = BLOCKS.registerBlock("ancient_bark",
            RotatedPillarBlock::new, wood().mapColor(MapColor.COLOR_BROWN).strength(3f));
    public static final DeferredBlock<LeavesBlock> CANOPY_LEAVES = BLOCKS.registerBlock("canopy_leaves",
            LeavesBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2f).randomTicks()
                    .sound(SoundType.AZALEA_LEAVES).noOcclusion().isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)
                    .pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<LumeBloom> LUME_BLOOM = BLOCKS.registerBlock("lume_bloom", LumeBloom::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).noCollission().instabreak()
                    .sound(SoundType.GRASS).lightLevel(s -> 7).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));

    // Carroça
    public static final DeferredBlock<Block> WAGON_PLANK = BLOCKS.registerSimpleBlock("wagon_plank", wood());
    public static final DeferredBlock<Block> WAGON_CANVAS = BLOCKS.registerSimpleBlock("wagon_canvas",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.8f).sound(SoundType.WOOL));
    public static final DeferredBlock<Block> WAGON_CANVAS_EMBLEM = BLOCKS.registerSimpleBlock("wagon_canvas_emblem",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.8f).sound(SoundType.WOOL));
    /** Pano de vela cheio: fonte de vento de Orun (0.10.8, tag ohm:fonte_vento). */
    public static final DeferredBlock<Block> VELA_VENTO = BLOCKS.registerSimpleBlock("vela_vento",
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.8f).sound(SoundType.WOOL));
    public static final DeferredBlock<RotatedPillarBlock> WAGON_WHEEL = BLOCKS.registerBlock("wagon_wheel",
            RotatedPillarBlock::new, wood().noOcclusion());

    // Aethari — o marco
    public static final DeferredBlock<Block> AETHARI_STONE = BLOCKS.registerSimpleBlock("aethari_stone",
            BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(-1f, 3_600_000f).sound(SoundType.CALCITE));
    public static final DeferredBlock<Block> AETHARI_CARVED = BLOCKS.registerSimpleBlock("aethari_carved",
            BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(-1f, 3_600_000f).sound(SoundType.CALCITE).lightLevel(s -> 5));
    public static final DeferredBlock<Block> AETHARI_CORE = BLOCKS.registerSimpleBlock("aethari_core",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(-1f, 3_600_000f).sound(SoundType.AMETHYST).lightLevel(s -> 13));

    // 0.6.0 — Eldhollow: árvore-cobre, estrada e chão da mata (texturas em tools/gen_art.py)
    public static final DeferredBlock<RotatedPillarBlock> COPPER_BARK = BLOCKS.registerBlock("copper_bark",
            RotatedPillarBlock::new, wood().mapColor(MapColor.TERRACOTTA_BROWN).strength(3f));
    public static final DeferredBlock<LeavesBlock> COPPER_LEAVES = BLOCKS.registerBlock("copper_leaves",
            LeavesBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.2f).randomTicks()
                    .sound(SoundType.AZALEA_LEAVES).noOcclusion().isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)
                    .pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<Block> PACKED_EARTH = BLOCKS.registerSimpleBlock("packed_earth",
            BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.7f).sound(SoundType.ROOTED_DIRT));
    public static final DeferredBlock<Block> ROAD_GRAVEL = BLOCKS.registerSimpleBlock("road_gravel",
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.7f).sound(SoundType.GRAVEL));
    public static final DeferredBlock<LumeBloom> ELD_FLOWER = BLOCKS.registerBlock("eld_flower", LumeBloom::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).noCollission().instabreak()
                    .sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<LumeBloom> MOSS_MUSHROOM = BLOCKS.registerBlock("moss_mushroom", LumeBloom::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).noCollission().instabreak()
                    .sound(SoundType.FUNGUS).lightLevel(s -> 3).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<Flat> PUDDLE = BLOCKS.registerBlock("puddle", Flat::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WATER).noCollission().instabreak().sound(SoundType.MUD).noOcclusion()
                    .pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<Facing> TRADE_SIGN = BLOCKS.registerBlock("trade_sign", Facing::new,
            wood().noOcclusion());
    /** Placa dorsal do Devorador: cai do dorso na fase 2 e fica no chão da arena. */
    public static final DeferredBlock<Facing> DEVOURER_PLATE = BLOCKS.registerBlock("devourer_plate", Facing::new,
            stone().noOcclusion().noCollission().strength(-1f, 3_600_000f)); // 0.6.1: sem colisão (só sinal da fase 2)

    /** 0.10.50: uma fileira dos monólitos de Ezran ({@code tools/gen_monolitos.py}); quem monta, acende e quebra é {@code yard/Santuario}. */
    public static final DeferredBlock<Monolito> MONOLITO = BLOCKS.registerBlock("monolito", Monolito::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1f, 3_600_000f).sound(SoundType.DEEPSLATE).noOcclusion().noLootTable().lightLevel(s -> s.getValue(Monolito.ACESO) ? 11 : 0));

    private OhmBlocks() {}

    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
    }

    /** O desenho passa do bloco: três por três, centrado nele. A colisão das oito colunas em volta é de barreiras. */
    public static final class Monolito extends Block {
        public static final int ALTO = 9;
        public static final net.minecraft.world.level.block.state.properties.IntegerProperty ELEMENTO = net.minecraft.world.level.block.state.properties.IntegerProperty.create("elemento", 0, 3),
                FILA = net.minecraft.world.level.block.state.properties.IntegerProperty.create("fila", 1, ALTO);
        public static final net.minecraft.world.level.block.state.properties.BooleanProperty ACESO = net.minecraft.world.level.block.state.properties.BooleanProperty.create("aceso"),
                QUEBRADO = net.minecraft.world.level.block.state.properties.BooleanProperty.create("quebrado");

        public Monolito(BlockBehaviour.Properties p) {
            super(p);
            registerDefaultState(stateDefinition.any().setValue(ELEMENTO, 0).setValue(FILA, 1).setValue(ACESO, false).setValue(QUEBRADO, false));
        }

        @Override
        protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> b) { b.add(ELEMENTO, FILA, ACESO, QUEBRADO); }
    }

    /** Flor luminescente da mata de Eldhollow (lume). Planta baixa, sem colisão. */
    public static final class LumeBloom extends BushBlock {
        public static final MapCodec<LumeBloom> CODEC = simpleCodec(LumeBloom::new);
        private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 10, 13);

        public LumeBloom(BlockBehaviour.Properties p) {
            super(p);
        }

        @Override
        protected MapCodec<? extends BushBlock> codec() {
            return CODEC;
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return SHAPE.move(state.getOffset(level, pos).x, 0, state.getOffset(level, pos).z);
        }

        @Override
        protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
            return state.isSolid();
        }
    }

    /** Bloco fino sem colisão (poça). */
    public static final class Flat extends Block {
        private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 1, 16);

        public Flat(BlockBehaviour.Properties p) {
            super(p);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return SHAPE;
        }
    }

    /** Bloco decorativo voltado para um lado (placa comercial, placa do Devorador). */
    public static final class Facing extends net.minecraft.world.level.block.HorizontalDirectionalBlock {
        public static final MapCodec<Facing> CODEC = simpleCodec(Facing::new);
        private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 10, 15);

        public Facing(BlockBehaviour.Properties p) {
            super(p);
            registerDefaultState(stateDefinition.any().setValue(FACING, net.minecraft.core.Direction.NORTH));
        }

        @Override
        protected MapCodec<? extends net.minecraft.world.level.block.HorizontalDirectionalBlock> codec() {
            return CODEC;
        }

        @Override
        protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> b) {
            b.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext ctx) {
            return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return SHAPE;
        }
    }

    static Function<BlockBehaviour.Properties, Block> plain() {
        return Block::new;
    }
}
