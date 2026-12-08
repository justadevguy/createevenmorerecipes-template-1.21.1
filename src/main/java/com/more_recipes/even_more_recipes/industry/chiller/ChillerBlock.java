package com.more_recipes.even_more_recipes.industry.chiller;

import com.more_recipes.even_more_recipes.quartz.frost.FrostMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Cryo Chiller and the Quartz update's Compressed Cryo Chiller (see {@link ChillerBlockEntity}). */
public class ChillerBlock extends WorkshopMachineBlock<ChillerBlockEntity> {

    public ChillerBlock(Properties properties) {
        this(properties, false);
    }

    public ChillerBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public Class<ChillerBlockEntity> getBlockEntityClass() {
        return ChillerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ChillerBlockEntity> getBlockEntityType() {
        return isCompressed() ? FrostMachines.COMPRESSED_CHILLER.type().get() : Chillers.CHILLER.type().get();
    }
}
