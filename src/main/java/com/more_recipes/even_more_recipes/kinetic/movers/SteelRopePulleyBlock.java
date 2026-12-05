package com.more_recipes.even_more_recipes.kinetic.movers;

import com.simibubi.create.content.contraptions.pulley.PulleyBlock;
import com.simibubi.create.content.contraptions.pulley.PulleyBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Create's Rope Pulley in steel: it lowers and raises its contraption twice as fast and pays out twice as much rope.
 * It reuses Create's rope and magnet blocks; steel pulleys only mirror other steel pulleys (Create matches mirrors by
 * block entity type).
 */
public class SteelRopePulleyBlock extends PulleyBlock {

    public SteelRopePulleyBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends PulleyBlockEntity> getBlockEntityType() {
        return SteelMovers.STEEL_ROPE_PULLEY_BE.get();
    }
}
