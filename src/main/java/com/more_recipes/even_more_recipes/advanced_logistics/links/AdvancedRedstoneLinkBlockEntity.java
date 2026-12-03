package com.more_recipes.even_more_recipes.advanced_logistics.links;

import com.simibubi.create.content.redstone.link.RedstoneLinkBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Create's Redstone Link block entity under our own type; {@link AdvancedRedstoneLink#isAdvanced} tests for it. */
public class AdvancedRedstoneLinkBlockEntity extends RedstoneLinkBlockEntity {

    public AdvancedRedstoneLinkBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
