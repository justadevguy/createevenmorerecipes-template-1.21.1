package com.more_recipes.even_more_recipes.trades.crafts;

import com.more_recipes.even_more_recipes.frontier.copper_tools.CopperTools;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** The Billhook: a light Copper-tier axe that cuts leaves and vines fast (the hedge-trimming blade). */
public class BillhookItem extends AxeItem {

    public static final float HEDGE_SPEED = 8.0F;

    public BillhookItem(Item.Properties properties) {
        super(CopperTools.TIER, properties.attributes(AxeItem.createAttributes(CopperTools.TIER, 5.0F, -3.0F)));
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        float speed = super.getDestroySpeed(stack, state);
        return state.is(BlockTags.LEAVES) || state.is(Blocks.VINE) ? Math.max(speed, HEDGE_SPEED) : speed;
    }
}
