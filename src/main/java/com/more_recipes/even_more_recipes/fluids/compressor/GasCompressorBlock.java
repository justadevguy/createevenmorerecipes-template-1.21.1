package com.more_recipes.even_more_recipes.fluids.compressor;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Gas Compressor: a Workshop machine (shaft from below). */
public class GasCompressorBlock extends WorkshopMachineBlock<GasCompressorBlockEntity> {

    public GasCompressorBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<GasCompressorBlockEntity> getBlockEntityClass() {
        return GasCompressorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GasCompressorBlockEntity> getBlockEntityType() {
        return GasCompressors.COMPRESSOR.type().get();
    }
}
