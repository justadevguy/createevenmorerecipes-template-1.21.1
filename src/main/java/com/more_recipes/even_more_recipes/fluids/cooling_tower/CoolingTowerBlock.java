package com.more_recipes.even_more_recipes.fluids.cooling_tower;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/** The Cooling Tower base block (see {@link CoolingTowerBlockEntity}). */
public class CoolingTowerBlock extends Block implements IBE<CoolingTowerBlockEntity>, IWrenchable {

    public CoolingTowerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, CoolingTowerBlockEntity::requestScan);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<CoolingTowerBlockEntity> getBlockEntityClass() {
        return CoolingTowerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CoolingTowerBlockEntity> getBlockEntityType() {
        return CoolingTowers.BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
