package com.more_recipes.even_more_recipes.advanced_logistics.links;

import com.more_recipes.even_more_recipes.advanced_logistics.AdvancedLogistics;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlock;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Display Link with its own block entity type (reach: {@link AdvancedDisplayLink#RANGE_MULTIPLIER}). */
public class AdvancedDisplayLinkBlock extends DisplayLinkBlock {

    public AdvancedDisplayLinkBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends DisplayLinkBlockEntity> getBlockEntityType() {
        return AdvancedLogistics.ADVANCED_DISPLAY_LINK_BE.get();
    }
}
