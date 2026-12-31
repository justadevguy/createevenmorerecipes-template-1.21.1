package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The Trolley Buffer: a small Trolley Depot (holds {@value TrolleyBufferBlockEntity#BUFFER} trolleys) that takes loaded
 * trolleys too, as a fallback when no station takes them. A parking siding: Manual releases with a redstone pulse, Auto
 * keeps sending the trolleys on to any station that takes them.
 */
public class TrolleyBufferBlock extends TrolleyDepotBlock {

    public TrolleyBufferBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends TrolleyDepotBlockEntity> getBlockEntityType() {
        return Trolleys.BUFFER_BE.get();
    }
}
