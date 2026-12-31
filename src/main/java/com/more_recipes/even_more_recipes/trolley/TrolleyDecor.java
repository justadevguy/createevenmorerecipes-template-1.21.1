package com.more_recipes.even_more_recipes.trolley;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Decor for the Overhead Trolley line (chat 4): Gantry Support (frame that carries a rail), Platform Canopy (roof over a
 * station), Station Sign (wall plate) and Hanging Lantern (lit, hangs under a rail or ceiling). Plain blocks with no block
 * entity or behaviour; assets come from {@code tools/trolley/gen_trolley_chat4.py}.
 */
public final class TrolleyDecor {

    private static final VoxelShape GANTRY = Shapes.or(Block.box(0, 0, 0, 3, 16, 3), Block.box(13, 0, 0, 16, 16, 3),
        Block.box(0, 0, 13, 3, 16, 16), Block.box(13, 0, 13, 16, 16, 16), Block.box(0, 13, 0, 16, 16, 16));
    private static final VoxelShape CANOPY = Block.box(0, 12, 0, 16, 16, 16);
    private static final VoxelShape LANTERN = Shapes.or(Block.box(4, 3, 4, 12, 11, 12), Block.box(7, 11, 7, 9, 16, 9));
    private static final Map<Direction, VoxelShape> SIGN = new EnumMap<>(Direction.class);

    static {
        // The plate sits on the side opposite FACING (the sign faces out of the wall).
        SIGN.put(Direction.NORTH, Block.box(0, 4, 14, 16, 12, 16));
        SIGN.put(Direction.SOUTH, Block.box(0, 4, 0, 16, 12, 2));
        SIGN.put(Direction.WEST, Block.box(14, 4, 0, 16, 12, 16));
        SIGN.put(Direction.EAST, Block.box(0, 4, 0, 2, 12, 16));
    }

    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).sound(SoundType.COPPER).strength(2.0f, 6.0f)
            .noOcclusion().requiresCorrectToolForDrops();
    }

    /** A block with one fixed shape. */
    public static class ShapedBlock extends Block {
        private final VoxelShape shape;

        public ShapedBlock(Properties properties, VoxelShape shape) {
            super(properties);
            this.shape = shape;
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return shape;
        }
    }

    /** The wall plate: FACING is the side it faces. */
    public static class StationSignBlock extends HorizontalDirectionalBlock {
        public static final MapCodec<StationSignBlock> CODEC = simpleCodec(StationSignBlock::new);

        public StationSignBlock(Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
        }

        @Override
        protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return CODEC;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            Direction face = context.getClickedFace();
            return defaultBlockState().setValue(FACING, face.getAxis().isHorizontal() ? face : context.getHorizontalDirection().getOpposite());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return SIGN.get(state.getValue(FACING));
        }
    }

    public static final DeferredBlock<ShapedBlock> GANTRY_SUPPORT =
        BLOCKS.registerBlock("gantry_support", p -> new ShapedBlock(p, GANTRY), props());
    public static final DeferredBlock<ShapedBlock> PLATFORM_CANOPY =
        BLOCKS.registerBlock("platform_canopy", p -> new ShapedBlock(p, CANOPY), props());
    public static final DeferredBlock<StationSignBlock> STATION_SIGN =
        BLOCKS.registerBlock("station_sign", StationSignBlock::new, props());
    public static final DeferredBlock<ShapedBlock> HANGING_LANTERN =
        BLOCKS.registerBlock("hanging_lantern", p -> new ShapedBlock(p, LANTERN), props().lightLevel(s -> 15));

    public static final DeferredItem<BlockItem> GANTRY_SUPPORT_ITEM = ITEMS.registerSimpleBlockItem(GANTRY_SUPPORT);
    public static final DeferredItem<BlockItem> PLATFORM_CANOPY_ITEM = ITEMS.registerSimpleBlockItem(PLATFORM_CANOPY);
    public static final DeferredItem<BlockItem> STATION_SIGN_ITEM = ITEMS.registerSimpleBlockItem(STATION_SIGN);
    public static final DeferredItem<BlockItem> HANGING_LANTERN_ITEM = ITEMS.registerSimpleBlockItem(HANGING_LANTERN);

    private TrolleyDecor() {}

    /** Loading the class adds the blocks and items to our registers. */
    static void init() {}

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(GANTRY_SUPPORT_ITEM, PLATFORM_CANOPY_ITEM, STATION_SIGN_ITEM, HANGING_LANTERN_ITEM);
    }
}
