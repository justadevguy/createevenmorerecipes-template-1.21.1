package com.more_recipes.even_more_recipes.industry.chiller;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Cryo Chiller (see {@link ChillerBlockEntity}). */
public class ChillerBlock extends WorkshopMachineBlock<ChillerBlockEntity> {

    public ChillerBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<ChillerBlockEntity> getBlockEntityClass() {
        return ChillerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ChillerBlockEntity> getBlockEntityType() {
        return Chillers.CHILLER.type().get();
    }
}
