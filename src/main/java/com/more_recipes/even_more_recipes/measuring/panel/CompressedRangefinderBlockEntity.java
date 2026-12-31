package com.more_recipes.even_more_recipes.measuring.panel;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Rangefinder reaching four times as far; its comparator spans the whole range. */
public class CompressedRangefinderBlockEntity extends RangefinderBlockEntity {

    public static final int FAR = 256;

    public CompressedRangefinderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected int range() {
        return FAR;
    }
}
