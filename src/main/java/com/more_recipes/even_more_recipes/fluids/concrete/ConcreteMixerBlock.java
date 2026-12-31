package com.more_recipes.even_more_recipes.fluids.concrete;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Concrete Mixer: a Workshop machine (turned by a shaft from below) with a spinning drum. */
public class ConcreteMixerBlock extends WorkshopMachineBlock<ConcreteMixerBlockEntity> {

    public ConcreteMixerBlock(Properties properties) {
        super(properties, false);
    }

    /** The Supercompressed Mixer: a Compressed-flagged block (registered with {@code WorkshopMachines.registerSuper}). */
    public ConcreteMixerBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public Class<ConcreteMixerBlockEntity> getBlockEntityClass() {
        return ConcreteMixerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ConcreteMixerBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, ConcreteWorks.MIXER.type().get());
    }
}
