package com.more_recipes.even_more_recipes.redstone.infuser;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachines;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * A side lane of a {@link ParallelChargeInfuserBlock}: a whole Charge Infuser (own inventory) that takes no shaft and
 * turns at its master's speed. It has no item and drops nothing itself (its contents drop when it is removed);
 * breaking it breaks the master, and it disappears if its master goes. {@code axis} is the master's shaft axis (the
 * row runs across it).
 */
public class ChargeInfuserLaneBlock extends ChargeInfuserBlock {

    /** True when this lane is on the positive side of its master along the row. */
    public static final BooleanProperty POSITIVE = BooleanProperty.create("positive");

    public ChargeInfuserLaneBlock(Properties properties,
                                  Supplier<? extends BlockEntityType<? extends ChargeInfuserBlockEntity>> type) {
        super(properties, false, type);
        registerDefaultState(defaultBlockState().setValue(POSITIVE, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(POSITIVE));
    }

    /** A lane is only ever placed by its master. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return null;
    }

    public static BlockPos masterPos(BlockState state, BlockPos pos) {
        return pos.relative(ParallelChargeInfuserBlock.rowAxis(state), state.getValue(POSITIVE) ? -1 : 1);
    }

    /** The lane's index into the master's routes (0, 1 = the master, 2). */
    public static int laneIndex(BlockState state) {
        return state.getValue(POSITIVE) ? LaneBasins.LANES - 1 : 0;
    }

    private static boolean hasMaster(LevelReader level, BlockState state, BlockPos pos) {
        return level.getBlockState(masterPos(state, pos)).getBlock() instanceof ParallelChargeInfuserBlock;
    }

    /** No shaft: the master's turns the lane. */
    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return false;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        if (neighborPos.equals(masterPos(state, pos)) && !(neighborState.getBlock() instanceof ParallelChargeInfuserBlock))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && hasMaster(level, state, pos)) {
            BlockPos master = masterPos(state, pos);
            if (player.isCreative())
                level.removeBlock(master, false);
            else
                level.destroyBlock(master, true, player);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
        return originalState;
    }

    /** A turned structure turns the row with the shaft axis: the lane's side of the row follows the rotation. */
    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        Direction row = Direction.fromAxisAndDirection(ParallelChargeInfuserBlock.rowAxis(state),
            state.getValue(POSITIVE) ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE);
        Direction turned = rotation.rotate(row);
        Axis shaft = turned.getAxis() == Axis.X ? Axis.Z : Axis.X;
        return state.setValue(AXIS, shaft).setValue(POSITIVE, turned.getAxisDirection() == Direction.AxisDirection.POSITIVE);
    }

    /** Routed tiers: this lane's route screen. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (!hasMaster(context.getLevel(), state, context.getClickedPos()))
            return InteractionResult.PASS;
        return RoutedMachines.wrench(context, masterPos(state, context.getClickedPos()), laneIndex(state));
    }

    /** Picking up a lane alone would leave half a machine. */
    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(level.getBlockState(masterPos(state, pos)).getBlock());
    }
}
