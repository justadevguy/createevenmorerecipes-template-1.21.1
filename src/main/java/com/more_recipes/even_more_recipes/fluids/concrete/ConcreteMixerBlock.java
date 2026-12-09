package com.more_recipes.even_more_recipes.fluids.concrete;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Concrete Mixer: a Workshop machine (turned by a shaft from below) with a spinning drum. */
public class ConcreteMixerBlock extends WorkshopMachineBlock<ConcreteMixerBlockEntity> {

    public ConcreteMixerBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<ConcreteMixerBlockEntity> getBlockEntityClass() {
        return ConcreteMixerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ConcreteMixerBlockEntity> getBlockEntityType() {
        return ConcreteWorks.MIXER.type().get();
    }
}
