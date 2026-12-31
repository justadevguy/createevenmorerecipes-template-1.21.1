package com.more_recipes.even_more_recipes.trades.crafts;

import com.more_recipes.even_more_recipes.frontier.copper_tools.CopperTools;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.block.HayBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The Pitchfork: a Copper-tier shovel that forks hay, straw and silage bales (every {@link HayBlock}) quickly. */
public class PitchforkItem extends ShovelItem {

    public static final float HAY_SPEED = 10.0F;

    public PitchforkItem(Item.Properties properties) {
        super(CopperTools.TIER, properties.attributes(ShovelItem.createAttributes(CopperTools.TIER, 3.5F, -2.8F)));
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        float speed = super.getDestroySpeed(stack, state);
        return state.getBlock() instanceof HayBlock ? Math.max(speed, HAY_SPEED) : speed;
    }
}
