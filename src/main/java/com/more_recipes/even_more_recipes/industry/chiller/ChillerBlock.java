package com.more_recipes.even_more_recipes.industry.chiller;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.quartz.frost.FrostMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Cryo Chiller and the Quartz update's Compressed Cryo Chiller (see {@link ChillerBlockEntity}). */
public class ChillerBlock extends WorkshopMachineBlock<ChillerBlockEntity> {

    public ChillerBlock(Properties properties) {
        this(properties, false);
    }

    public ChillerBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    /** A Cold Plate beside the chiller may have changed its level: look again on the next tick. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, ChillerBlockEntity::requestColdScan);
    }

    @Override
    public Class<ChillerBlockEntity> getBlockEntityClass() {
        return ChillerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ChillerBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, isCompressed() ? FrostMachines.COMPRESSED_CHILLER.type().get() : Chillers.CHILLER.type().get());
    }
}
