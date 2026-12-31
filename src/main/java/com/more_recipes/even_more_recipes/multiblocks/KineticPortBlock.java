package com.more_recipes.even_more_recipes.multiblocks;

import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.item.context.BlockPlaceContext;

/**
 * Shared Kinetic Input/Output Port for Grand Multiblocks. Accepts (or provides, for the Steam
 * Turbine Hall) Create shaft rotation and reports speed directly to its linked controller.
 */
public class KineticPortBlock extends KineticBlock implements IBE<KineticPortBlockEntity> {

    public static final EnumProperty<Axis> AXIS = BlockStateProperties.AXIS;
    public static final EnumProperty<HatchTier> TIER = MultiblockHatchBlock.TIER;

    public KineticPortBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AXIS, Axis.Z).setValue(TIER, HatchTier.CAST_IRON));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, TIER);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.axis(state, AXIS, rotation);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(AXIS, context.getNearestLookingDirection().getAxis());
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(AXIS);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof KineticPortBlockEntity port)
            port.notifyControllerDirty();
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public Class<KineticPortBlockEntity> getBlockEntityClass() {
        return KineticPortBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends KineticPortBlockEntity> getBlockEntityType() {
        return GrandMultiblocks.KINETIC_PORT_BE.get();
    }
}
