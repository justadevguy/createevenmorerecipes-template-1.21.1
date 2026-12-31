package com.more_recipes.even_more_recipes.logistics2.tube;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Tube Booster: a package's range ({@value PackageTubes#RANGE} parts) starts again here. Powered by redstone it is
 * closed: no new route goes through it (packages already on their way still pass).
 */
public class TubeBoosterBlockEntity extends PackagePartBlockEntity {

    public TubeBoosterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected boolean resetsRange() {
        return true;
    }

    @Override
    protected boolean carries(ItemStack stack) {
        return super.carries(stack) && !getBlockState().getValue(PackagePartBlock.POWERED);
    }
}
