package com.more_recipes.even_more_recipes.fluids.cryo_quench;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Cryo-Quench Chamber and Compressed Cryo-Quench Chamber. */
public class CryoQuenchBlock extends WorkshopMachineBlock<CryoQuenchBlockEntity> {

    public CryoQuenchBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, CryoQuenchBlockEntity::requestColdScan);
    }

    @Override
    public Class<CryoQuenchBlockEntity> getBlockEntityClass() {
        return CryoQuenchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CryoQuenchBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, isCompressed() ? CryoQuenches.COMPRESSED_CHAMBER.type().get() : CryoQuenches.CHAMBER.type().get());
    }
}
