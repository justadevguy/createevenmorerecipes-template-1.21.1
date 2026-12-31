package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;

/** The Cargo Dumper: empties a whole trolley in one round, whatever its address (a Trolley Lock still holds). */
public class CargoDumperBlockEntity extends LoadingStationBlockEntity {

    public CargoDumperBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected boolean addressAccepted(ItemStack trolley) {
        return true;
    }

    @Override
    protected int stacksPerRound() {
        return 64;
    }
}
