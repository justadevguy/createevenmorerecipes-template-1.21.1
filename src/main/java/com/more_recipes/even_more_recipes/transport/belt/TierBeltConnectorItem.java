package com.more_recipes.even_more_recipes.transport.belt;

import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.simibubi.create.content.kinetics.belt.item.BeltConnectorItem;

import java.util.Map;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

/** A Belt Connector whose belts are of a metal tier: faster, and tinted. Its use is Create's own. */
public class TierBeltConnectorItem extends BeltConnectorItem {

    public final TransportTier tier;

    public TierBeltConnectorItem(Properties properties, TransportTier tier) {
        super(properties);
        this.tier = tier;
    }

    /**
     * A BlockItem registers itself as the item of its block (Item.BY_BLOCK), the last one winning. Every tier of
     * connector shares Create's Belt block, so the last tier registered (Blazesteel) became the item of Create's
     * Belt: Create's creative tab then listed it instead of Create's own Belt Connector (and a second time through
     * our own tab list, which made NeoForge throw and removed the whole tab from JEI). Never take the block over.
     */
    @Override
    public void registerBlocks(Map<Block, Item> blockToItemMap, Item item) {
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BeltTierContext.set(tier);
        try {
            return super.useOn(context);
        } finally {
            BeltTierContext.set(null);
        }
    }
}
