package com.more_recipes.even_more_recipes.industry.salvager;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Salvager and the Compressed Salvager (see {@link SalvagerBlockEntity}). */
public class SalvagerBlock extends WorkshopMachineBlock<SalvagerBlockEntity> {

    public SalvagerBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public Class<SalvagerBlockEntity> getBlockEntityClass() {
        return SalvagerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SalvagerBlockEntity> getBlockEntityType() {
        return isCompressed() ? Salvagers.COMPRESSED_SALVAGER.type().get() : Salvagers.SALVAGER.type().get();
    }
}
