package com.more_recipes.even_more_recipes.industry2.castiron.flare;

import com.more_recipes.even_more_recipes.industry.flare.FlareStackBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A Flare Stack with a {@value #CAPACITY} mB tank that burns {@value #BURN} mB per tick. */
public class CastIronFlareStackBlockEntity extends FlareStackBlockEntity {

    public static final int CAPACITY = 2000;
    public static final int BURN = 25;

    public CastIronFlareStackBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected int capacity() {
        return CAPACITY;
    }

    @Override
    protected int burnPerTick() {
        return BURN;
    }
}
