package com.more_recipes.even_more_recipes.revolution.power;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Steel-tier Compound Steam Turbine: multi-stage axial turbine generator scaling with Turbine Stage blocks behind it.
 */
public class CompoundTurbineBlock extends HorizontalKineticBlock implements IBE<CompoundTurbineBlockEntity> {

    public CompoundTurbineBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(HORIZONTAL_FACING);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide) {
            withBlockEntityDo(level, pos, CompoundTurbineBlockEntity::requestScan);
        }
    }

    @Override
    public Class<CompoundTurbineBlockEntity> getBlockEntityClass() {
        return CompoundTurbineBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CompoundTurbineBlockEntity> getBlockEntityType() {
        return SteelPower.COMPOUND_TURBINE.type().get();
    }
}
