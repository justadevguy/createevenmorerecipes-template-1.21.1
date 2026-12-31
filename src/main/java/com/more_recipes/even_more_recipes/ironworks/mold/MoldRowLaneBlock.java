package com.more_recipes.even_more_recipes.ironworks.mold;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * Side lane block of a Parallel or Routed Mold Row (no item, no loot).
 */
public class MoldRowLaneBlock extends Block implements IBE<MoldRowBlockEntity>, IWrenchable {

    public static final EnumProperty<Axis> HORIZONTAL_AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final BooleanProperty POSITIVE = BooleanProperty.create("positive");

    private final Supplier<BlockEntityType<MoldRowBlockEntity>> type;

    public MoldRowLaneBlock(Properties properties, Supplier<BlockEntityType<MoldRowBlockEntity>> type) {
        super(properties);
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(HORIZONTAL_AXIS, Axis.X).setValue(POSITIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(HORIZONTAL_AXIS, POSITIVE));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.lane(state, HORIZONTAL_AXIS, POSITIVE, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.lane(state, state.getValue(HORIZONTAL_AXIS), POSITIVE, mirror);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            Axis axis = state.getValue(HORIZONTAL_AXIS);
            Direction toMaster = Direction.fromAxisAndDirection(axis,
                state.getValue(POSITIVE) ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
            BlockPos masterPos = pos.relative(toMaster);
            if (level.getBlockState(masterPos).getBlock() instanceof MoldRowBlock)
                level.destroyBlock(masterPos, true);
        }
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<MoldRowBlockEntity> getBlockEntityClass() {
        return MoldRowBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MoldRowBlockEntity> getBlockEntityType() {
        return type.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
