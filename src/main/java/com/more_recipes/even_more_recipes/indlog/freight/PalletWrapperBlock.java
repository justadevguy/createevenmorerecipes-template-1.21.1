package com.more_recipes.even_more_recipes.indlog.freight;

import com.more_recipes.even_more_recipes.indlog.IndLog;
import com.more_recipes.even_more_recipes.network.crate.CargoPackagerBlock;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** A Cargo Packager that wraps one item type at a time into a Pallet. */
public class PalletWrapperBlock extends CargoPackagerBlock {

    public PalletWrapperBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends PackagerBlockEntity> getBlockEntityType() {
        return IndLog.PALLET_WRAPPER_BE.get();
    }
}
