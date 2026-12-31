package com.more_recipes.even_more_recipes.measuring.panel;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Entity Radar with twice to four times the reach. */
public class CompressedEntityRadarBlockEntity extends EntityRadarBlockEntity {

    private static final int[] FAR = { 32, 48, 64 };

    public CompressedEntityRadarBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected int[] radii() {
        return FAR;
    }
}
