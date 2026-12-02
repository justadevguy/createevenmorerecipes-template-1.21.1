package com.more_recipes.even_more_recipes.advanced_gauge;

import java.util.Map;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockItem;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Places Create's factory gauge block (the panel it adds is marked advanced, see
 * {@link AdvancedFactoryGauge#placing}). Tuned to a logistics network like Create's gauge.
 */
public class AdvancedFactoryGaugeItem extends FactoryPanelBlockItem {

    public AdvancedFactoryGaugeItem(Block gaugeBlock, Properties properties) {
        super(gaugeBlock, properties);
    }

    /**
     * Don't claim Create's gauge block in the block-to-item map: Create's {@code AllBlocks.FACTORY_GAUGE.isIn} and
     * {@code asStack} resolve the gauge's item through it.
     */
    @Override
    public void registerBlocks(Map<Block, Item> blockToItemMap, Item item) {}

    /** Our own name, not the gauge block's. */
    @Override
    public String getDescriptionId() {
        return getOrCreateDescriptionId();
    }
}
