package com.more_recipes.even_more_recipes.fluids.extractor;

import com.more_recipes.even_more_recipes.util.Rotations;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachines;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Side lane of a {@link ParallelSolventExtractorBlock}: turns at its master's speed with no shaft of its own. */
public class SolventExtractorLaneBlock extends SolventExtractorBlock {

    public static final EnumProperty<Direction.Axis> ROW = ParallelSolventExtractorBlock.ROW;
    public static final BooleanProperty POSITIVE = BooleanProperty.create("positive");

    private final Supplier<? extends BlockEntityType<? extends SolventExtractorBlockEntity>> type;

    public SolventExtractorLaneBlock(Properties properties,
                                     Supplier<? extends BlockEntityType<? extends SolventExtractorBlockEntity>> type) {
        super(properties, false);
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(ROW, Direction.Axis.X).setValue(POSITIVE, true));
    }

    @Override
    public BlockEntityType<? extends SolventExtractorBlockEntity> getBlockEntityType() {
        return type.get();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(ROW, POSITIVE));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.lane(state, ROW, POSITIVE, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.lane(state, state.getValue(ROW), POSITIVE, mirror);
    }

    public static BlockPos masterPos(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(ROW), state.getValue(POSITIVE) ? -1 : 1);
    }

    public static int laneIndex(BlockState state) {
        return state.getValue(POSITIVE) ? LaneBasins.LANES - 1 : 0;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return false;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        return level.getBlockState(masterPos(state, pos)).getBlock() instanceof ParallelSolventExtractorBlock
            ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockPos master = masterPos(state, pos);
            if (level.getBlockState(master).getBlock() instanceof ParallelSolventExtractorBlock)
                level.destroyBlock(master, true);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        BlockPos master = masterPos(state, context.getClickedPos());
        return RoutedMachines.wrench(context, master, laneIndex(state));
    }
}
