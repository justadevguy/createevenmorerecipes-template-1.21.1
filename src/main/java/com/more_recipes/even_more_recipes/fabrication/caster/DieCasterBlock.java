package com.more_recipes.even_more_recipes.fabrication.caster;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Die Caster (see {@link DieCasterBlockEntity}): turned by a shaft on its TOP, like the Pressure Forge, because the
 * Extreme Blaze Burner that heats it sits directly below.
 */
public class DieCasterBlock extends WorkshopMachineBlock<DieCasterBlockEntity> {

    public DieCasterBlock(Properties properties) {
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
            withBlockEntityDo(level, pos, DieCasterBlockEntity::requestHeatScan);
    }

    @Override
    public Class<DieCasterBlockEntity> getBlockEntityClass() {
        return DieCasterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DieCasterBlockEntity> getBlockEntityType() {
        return DieCasters.DIE_CASTER.type().get();
    }
}
