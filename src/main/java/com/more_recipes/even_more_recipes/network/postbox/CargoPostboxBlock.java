package com.more_recipes.even_more_recipes.network.postbox;

import com.more_recipes.even_more_recipes.network.NetworkTier;
import com.simibubi.create.content.logistics.packagePort.postbox.PostboxBlock;
import com.simibubi.create.content.logistics.packagePort.postbox.PostboxBlockEntity;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's postbox with its own block entity type; it carries Cargo Crates (see {@link CargoPostboxes}). */
public class CargoPostboxBlock extends PostboxBlock {

    public CargoPostboxBlock(Properties properties) {
        this(properties, DyeColor.CYAN);
    }

    protected CargoPostboxBlock(Properties properties, DyeColor colour) {
        super(properties, colour);
    }

    @Override
    public BlockEntityType<? extends PostboxBlockEntity> getBlockEntityType() {
        return NetworkTier.CARGO_POSTBOX_BE.get();
    }
}
