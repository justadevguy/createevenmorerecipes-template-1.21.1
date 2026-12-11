package com.more_recipes.even_more_recipes.revolution.bronze;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Bronze-tier Economizer: sits on a Smokestack or Heat Exchanger to preheat boiler feedwater.
 */
public class EconomizerBlock extends Block implements IBE<EconomizerBlockEntity>, IWrenchable {

    public EconomizerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide) {
            withBlockEntityDo(level, pos, EconomizerBlockEntity::requestHeatScan);
        }
    }

    @Override
    public Class<EconomizerBlockEntity> getBlockEntityClass() {
        return EconomizerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends EconomizerBlockEntity> getBlockEntityType() {
        return BronzeMachines.ECONOMIZER.type().get();
    }
}
