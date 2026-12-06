package com.more_recipes.even_more_recipes.fabrication.extruder;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Extruder (see {@link ExtruderBlockEntity}): turned by a shaft on its TOP, because the heater it needs sits
 * directly below (as with the Pressure Forge).
 */
public class ExtruderBlock extends WorkshopMachineBlock<ExtruderBlockEntity> {

    public ExtruderBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.UP;
    }

    /** The heater below may have changed its heat: look again on the next tick. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, ExtruderBlockEntity::requestHeatScan);
    }

    @Override
    public Class<ExtruderBlockEntity> getBlockEntityClass() {
        return ExtruderBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ExtruderBlockEntity> getBlockEntityType() {
        return Extruders.EXTRUDER.type().get();
    }
}
