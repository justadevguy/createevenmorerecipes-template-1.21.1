package com.more_recipes.even_more_recipes.advanced_logistics.links;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Create's Display Link block entity under our own type; it never checks range itself. */
public class AdvancedDisplayLinkBlockEntity extends DisplayLinkBlockEntity {

    public AdvancedDisplayLinkBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
