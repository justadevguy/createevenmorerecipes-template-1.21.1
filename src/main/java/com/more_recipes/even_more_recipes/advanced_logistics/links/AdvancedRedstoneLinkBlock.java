package com.more_recipes.even_more_recipes.advanced_logistics.links;

import com.more_recipes.even_more_recipes.advanced_logistics.AdvancedLogistics;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlock;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Redstone Link with its own block entity type (range: see {@link AdvancedRedstoneLink}). */
public class AdvancedRedstoneLinkBlock extends RedstoneLinkBlock {

    public AdvancedRedstoneLinkBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends RedstoneLinkBlockEntity> getBlockEntityType() {
        return AdvancedLogistics.ADVANCED_REDSTONE_LINK_BE.get();
    }
}
