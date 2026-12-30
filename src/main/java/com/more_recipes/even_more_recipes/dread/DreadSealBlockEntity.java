package com.more_recipes.even_more_recipes.dread;

import com.more_recipes.even_more_recipes.ruins.WarDrumBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A war drum for the Spire's bosses: no War Ruins advancement. */
public class DreadSealBlockEntity extends WarDrumBlockEntity {
    public DreadSealBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected boolean champion() {
        return false;
    }
}
