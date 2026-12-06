package com.more_recipes.even_more_recipes.infrastructure.signals;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Carries nothing: it only exists so the lit beacon can have a renderer for its rotating lens. */
public class WarningBeaconBlockEntity extends BlockEntity {

    public WarningBeaconBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
