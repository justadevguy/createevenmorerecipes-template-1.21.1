package com.more_recipes.even_more_recipes.industry2.castiron.potstill;

import com.more_recipes.even_more_recipes.industry.distillation.DistillationColumnBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A Distillation Column with a {@value #CAPACITY} mB input tank and a tower of at most {@value #LEVELS} levels. */
public class PotStillBlockEntity extends DistillationColumnBlockEntity {

    public static final int CAPACITY = 2000;
    public static final int LEVELS = 3;

    public PotStillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACITY);
    }

    @Override
    protected int maxTowerLevels() {
        return LEVELS;
    }
}
