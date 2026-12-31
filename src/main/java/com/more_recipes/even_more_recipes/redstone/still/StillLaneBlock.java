package com.more_recipes.even_more_recipes.redstone.still;

import com.more_recipes.even_more_recipes.util.Rotations;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.parallel.LaneRules;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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

/**
 * A side lane of a {@link ParallelStillBlock}: a whole Mercury Still (own tanks) that needs no heater of its own and uses
 * its master's heat level. No item; breaking it breaks the master, and it disappears if its master goes.
 */
public class StillLaneBlock extends MercuryStillBlock {

    public static final EnumProperty<Direction.Axis> ROW = ParallelStillBlock.ROW;
    /** True when this lane is on the positive side of its master along {@link #ROW}. */
    public static final BooleanProperty POSITIVE = BooleanProperty.create("positive");
    private static final LaneRules LANE = new LaneRules(ROW, POSITIVE, ParallelStillBlock.class);

    private final boolean routed;

    public StillLaneBlock(Properties properties, boolean routed, Supplier<BlockEntityType<? extends MercuryStillBlockEntity>> type) {
        super(properties, type);
        this.routed = routed;
        registerDefaultState(defaultBlockState().setValue(ROW, Direction.Axis.X).setValue(POSITIVE, true));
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
        return LANE.masterPos(state, pos);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        if (LANE.masterLost(state, pos, neighborPos, neighborState))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        LANE.removeMaster(level, pos, state, player);
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
        return originalState;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (routed && LANE.hasMaster(context.getLevel(), state, context.getClickedPos()))
            return ParallelStillBlockEntity.wrenchOutputSide(context, context.getClickedPos());
        return InteractionResult.PASS;
    }

    /** Picking up a lane alone would leave half a machine. */
    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return LANE.masterStack(level, pos, state);
    }
}
