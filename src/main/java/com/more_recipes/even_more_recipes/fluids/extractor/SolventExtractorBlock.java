package com.more_recipes.even_more_recipes.fluids.extractor;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Solvent Extractor and Compressed Solvent Extractor. */
public class SolventExtractorBlock extends WorkshopMachineBlock<SolventExtractorBlockEntity> {

    public SolventExtractorBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.UP;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, SolventExtractorBlockEntity::requestHeatScan);
    }

    @Override
    public Class<SolventExtractorBlockEntity> getBlockEntityClass() {
        return SolventExtractorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SolventExtractorBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, isCompressed() ? SolventExtractors.COMPRESSED_EXTRACTOR.type().get() : SolventExtractors.EXTRACTOR.type().get());
    }
}
