package com.more_recipes.even_more_recipes.indlog.freight;

import com.more_recipes.even_more_recipes.indlog.IndLog;
import com.more_recipes.even_more_recipes.network.postbox.CargoPostboxBlock;
import com.simibubi.create.content.logistics.packagePort.postbox.PostboxBlockEntity;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** A Cargo Postbox that also holds freight: trains unload Freight Containers and Pallets here. */
public class FreightPostboxBlock extends CargoPostboxBlock {

    public FreightPostboxBlock(Properties properties) {
        super(properties, DyeColor.ORANGE);
    }

    @Override
    public BlockEntityType<? extends PostboxBlockEntity> getBlockEntityType() {
        return IndLog.FREIGHT_POSTBOX_BE.get();
    }
}
