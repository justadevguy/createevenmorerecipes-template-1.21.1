package com.more_recipes.even_more_recipes.industry.forge;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Pressure Forge (see {@link PressureForgeBlockEntity}): turned by a shaft on its TOP, because the Extreme Blaze
 * Burner that heats it sits directly below.
 */
public class PressureForgeBlock extends WorkshopMachineBlock<PressureForgeBlockEntity> {

    public PressureForgeBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.UP;
    }

    /** The burner below may have changed its heat: look again on the next tick. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, PressureForgeBlockEntity::requestHeatScan);
    }

    @Override
    public Class<PressureForgeBlockEntity> getBlockEntityClass() {
        return PressureForgeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PressureForgeBlockEntity> getBlockEntityType() {
        return PressureForges.PRESSURE_FORGE.type().get();
    }
}
